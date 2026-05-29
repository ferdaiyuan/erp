<template>
  <div class="view">
    <section class="panel panel--accent">
      <div class="panel__head">
        <div>
          <div class="panel__title">商品工作台</div>
          <div class="panel__desc">从商品库进入单个商品的运营工作区，快速判断采集结果是否可继续进入事实确认、标题简介和图片图位创作。</div>
        </div>
        <div class="toolbar toolbar--wrap">
          <el-button type="primary" :disabled="selectedProductIds.length === 0" @click="handleBatchExport">批量导出 ({{ selectedProductIds.length }})</el-button>
          <el-input
            v-model="filters.keyword"
            placeholder="搜索商品标题、来源编号、店铺"
            clearable
            class="toolbar__search"
            @keyup.enter="searchProducts"
            @clear="searchProducts"
          />
          <el-select v-model="filters.sourcePlatform" clearable placeholder="来源" class="toolbar__select" @change="searchProducts">
            <el-option label="1688" value="1688" />
          </el-select>
          <el-select v-model="filters.collectStatus" clearable placeholder="采集状态" class="toolbar__select" @change="searchProducts">
            <el-option v-for="item in collectStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <el-select v-model="filters.qualityStatus" clearable placeholder="质量状态" class="toolbar__select" @change="searchProducts">
            <el-option v-for="item in qualityStatusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
          <el-button type="primary" :loading="loading" @click="searchProducts">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </div>
      </div>

      <div class="stats-grid">
        <div class="stat-card stat-card--blue">
          <div class="stat-card__label">商品总数</div>
          <div class="stat-card__value">{{ page.total }}</div>
        </div>
        <div class="stat-card stat-card--green">
          <div class="stat-card__label">采集成功</div>
          <div class="stat-card__value">{{ successCount }}</div>
        </div>
        <div class="stat-card stat-card--amber">
          <div class="stat-card__label">质量待处理</div>
          <div class="stat-card__value">{{ riskCount }}</div>
        </div>
        <div class="stat-card stat-card--purple">
          <div class="stat-card__label">当前页资源</div>
          <div class="stat-card__value stat-card__value--small">SKU {{ totalSkuCount }} · 图 {{ totalImageCount }}</div>
        </div>
      </div>
    </section>

    <section class="panel panel--soft">
      <el-table v-loading="loading" :data="page.records" stripe @selection-change="handleSelectionChange">
        <template #empty>
          <el-empty description="暂无商品数据" />
        </template>
        <el-table-column type="selection" width="55" />
        <el-table-column prop="sourceProductId" label="来源编号" min-width="140">
          <template #default="{ row }">
            <div class="source-cell">
              <span class="source-cell__platform">{{ row.sourcePlatform || "未知" }}</span>
              <span class="source-cell__id">{{ row.sourceProductId || "-" }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="titleCn" label="商品标题" min-width="340" show-overflow-tooltip />
        <el-table-column prop="shopName" label="店铺" min-width="180" show-overflow-tooltip />
        <el-table-column prop="displayPrice" label="价格" width="120" />
        <el-table-column prop="collectStatus" label="采集状态" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="resolveCollectStatus(row.collectStatus).tagType">
              {{ resolveCollectStatus(row.collectStatus).label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="qualityStatus" label="质量状态" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="resolveQualityStatus(row.qualityStatus).tagType">
              {{ resolveQualityStatus(row.qualityStatus).label }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="资源统计" width="170">
          <template #default="{ row }">
            <div class="count-stack">
              <span>SKU {{ row.skuCount }}</span>
              <span>图 {{ row.imageCount }}</span>
              <span>属性 {{ row.attributeCount }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="updatedAt" label="最近更新" width="180">
          <template #default="{ row }">
            <span class="muted-text">{{ formatDateTime(row.updatedAt) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="goWorkspace(row.id)">进入工作台</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <el-pagination
          v-model:current-page="filters.pageNo"
          v-model:page-size="filters.pageSize"
          :total="page.total"
          :page-sizes="[20, 50, 100]"
          background
          layout="total, sizes, prev, pager, next"
          @change="loadProducts"
        />
      </div>
    </section>
    <el-dialog v-model="exportTaskDialogVisible" title="导出任务状态" width="600px" :close-on-click-modal="false" :close-on-press-escape="false" :show-close="false">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="任务名称">{{ currentExportTask?.taskName }}</el-descriptions-item>
        <el-descriptions-item label="文件类型">{{ currentExportTask?.fileType }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="resolveExportStatusTagType(currentExportTask?.status || '')">
            {{ resolveExportStatusText(currentExportTask?.status || '') }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item v-if="currentExportTask?.storageUrl" label="下载链接">
          <div v-for="(url, index) in currentExportTask.storageUrl.split(',')" :key="index">
            <el-link type="primary" :href="url" target="_blank">{{ url.substring(url.lastIndexOf('/') + 1) }}</el-link>
          </div>
        </el-descriptions-item>
        <el-descriptions-item v-if="currentExportTask?.errorMessage" label="错误信息">
          <el-tag type="danger">{{ currentExportTask?.errorMessage }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button v-if="currentExportTask?.status === 'completed' || currentExportTask?.status === 'failed'" type="primary" @click="exportTaskDialogVisible = false">关闭</el-button>
        <el-button v-else type="primary" disabled>处理中...</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { fetchProducts, type PageResult, type ProductListItem } from "../api/products";
import { startExportTask, fetchExportRecord, type ExportRecord } from "../api/export";

const router = useRouter();
const loading = ref(false);
const selectedProductIds = ref<number[]>([]);
const exportTaskDialogVisible = ref(false);
const currentExportTask = ref<ExportRecord | null>(null);
const exportTaskPollingInterval = ref<any>(null);

const filters = reactive({
  pageNo: 1,
  pageSize: 20,
  keyword: "",
  sourcePlatform: "",
  collectStatus: "",
  qualityStatus: ""
});

const page = reactive<PageResult<ProductListItem>>({
  total: 0,
  pageNo: 1,
  pageSize: 20,
  records: []
});

const collectStatusOptions = [
  { value: "success", label: "采集成功", tagType: "success" },
  { value: "pending", label: "待采集", tagType: "info" },
  { value: "failed", label: "采集失败", tagType: "danger" }
] as const;

const qualityStatusOptions = [
  { value: "ok", label: "可进入工作台", tagType: "success" },
  { value: "warn", label: "需复核", tagType: "warning" },
  { value: "fix_needed", label: "需修正", tagType: "danger" },
  { value: "pending", label: "待判断", tagType: "info" }
] as const;

const totalSkuCount = computed(() => page.records.reduce((sum, item) => sum + (item.skuCount || 0), 0));
const totalImageCount = computed(() => page.records.reduce((sum, item) => sum + (item.imageCount || 0), 0));
const successCount = computed(() => page.records.filter((item) => item.collectStatus === "success").length);
const riskCount = computed(() => page.records.filter((item) => ["warn", "fix_needed", "pending", ""].includes(item.qualityStatus || "")).length);

async function loadProducts() {
  loading.value = true;
  try {
    const { data } = await fetchProducts({ ...filters });
    page.total = data.data.total;
    page.pageNo = data.data.pageNo;
    page.pageSize = data.data.pageSize;
    page.records = data.data.records;
  } catch (error) {
    ElMessage.error("商品列表加载失败，请稍后重试");
    console.error(error);
  } finally {
    loading.value = false;
  }
}

function searchProducts() {
  filters.pageNo = 1;
  loadProducts();
}

function resetFilters() {
  filters.pageNo = 1;
  filters.keyword = "";
  filters.sourcePlatform = "";
  filters.collectStatus = "";
  filters.qualityStatus = "";
  loadProducts();
}

function goWorkspace(productId: number) {
  router.push(`/workbench/products/${productId}`);
}

function resolveCollectStatus(status: string) {
  return collectStatusOptions.find((item) => item.value === status) || { label: status || "未标记", tagType: "info" };
}

function resolveQualityStatus(status: string) {
  return qualityStatusOptions.find((item) => item.value === status) || { label: status || "待判断", tagType: "info" };
}

function formatDateTime(value: string) {
  if (!value) return "-";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  return date.toLocaleString("zh-CN", {
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
    hour12: false
  });
}

function handleSelectionChange(selection: ProductListItem[]) {
  selectedProductIds.value = selection.map((item) => item.id);
}

async function handleBatchExport() {
  if (selectedProductIds.value.length === 0) {
    ElMessage.warning("请至少选择一个商品进行导出");
    return;
  }
  try {
    const { data } = await startExportTask(selectedProductIds.value);
    const exportTaskId = data.data;
    ElMessage.success("导出任务已创建，正在后台进行");
    exportTaskDialogVisible.value = true;
    void pollExportTaskStatus(exportTaskId);
  } catch (error) {
    ElMessage.error("创建导出任务失败，请稍后重试");
    console.error(error);
  }
}

async function pollExportTaskStatus(taskId: number) {
  if (exportTaskPollingInterval.value) {
    clearInterval(exportTaskPollingInterval.value);
  }
  exportTaskPollingInterval.value = setInterval(async () => {
    try {
      const { data } = await fetchExportRecord(taskId);
      currentExportTask.value = data.data;
      if (data.data.status === "completed" || data.data.status === "failed") {
        clearInterval(exportTaskPollingInterval.value);
        exportTaskPollingInterval.value = null;
        if (data.data.status === "completed") {
          ElMessage.success("导出任务已完成！");
        } else {
          ElMessage.error(`导出任务失败: ${data.data.errorMessage}`);
        }
      }
    } catch (error) {
      clearInterval(exportTaskPollingInterval.value);
      exportTaskPollingInterval.value = null;
      ElMessage.error("查询导出任务状态失败");
      console.error(error);
    }
  }, 5000); // 每 5 秒轮询一次
}

function resolveExportStatusTagType(status: string) {
  const mapping: Record<string, "" | "success" | "warning" | "info" | "danger"> = {
    pending: "info",
    processing: "warning",
    completed: "success",
    failed: "danger"
  };
  return mapping[status || ""] || "info";
}

function resolveExportStatusText(status: string) {
  const mapping: Record<string, string> = {
    pending: "待处理",
    processing: "处理中",
    completed: "已完成",
    failed: "失败"
  };
  return mapping[status || ""] || "未知";
}

onMounted(loadProducts);
</script>
