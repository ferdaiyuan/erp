<template>
  <div class="view">
    <section class="panel panel--accent">
      <div class="panel__head">
        <div>
          <div class="panel__title">{{ product?.titleCn || "商品工作台" }}</div>
          <div class="panel__desc">这里开始承接单个商品的工作台流程。当前页面已经接入真实工作台详情接口，可直接看到事实字段、标题简介候选和图位状态概览。</div>
        </div>
        <div class="toolbar">
          <el-button @click="openExportPreviewDialog">导出预览</el-button>
          <el-button @click="goBack">返回商品列表</el-button>
        </div>
      </div>

      <div class="stats-grid">
        <div class="stat-card stat-card--blue">
          <div class="stat-card__label">来源编号</div>
          <div class="stat-card__value stat-card__value--small">{{ product?.sourceProductId || "-" }}</div>
        </div>
        <div class="stat-card stat-card--green">
          <div class="stat-card__label">SKU 数量</div>
          <div class="stat-card__value">{{ workspaceDetail?.skus?.length || product?.skus?.length || 0 }}</div>
        </div>
        <div class="stat-card stat-card--amber">
          <div class="stat-card__label">图位数量</div>
          <div class="stat-card__value">{{ workspaceDetail?.imageSlots?.length || 0 }}</div>
        </div>
        <div class="stat-card stat-card--purple">
          <div class="stat-card__label">事实完成率</div>
          <div class="stat-card__value">{{ factRateText }}</div>
        </div>
      </div>
    </section>

    <div class="workspace-grid">
      <section class="panel panel--soft">
        <div class="panel__title panel__title--minor">工作台状态</div>
        <div class="badge-grid">
          <div class="badge-item">
            <span class="badge-item__label">工作台状态</span>
            <el-tag :type="resolveWorkspaceStatusTagType(workspace?.workspaceStatus)">
              {{ resolveWorkspaceStatusText(workspace?.workspaceStatus) }}
            </el-tag>
          </div>
          <div class="badge-item">
            <span class="badge-item__label">标题状态</span>
            <el-tag :type="resolveContentStatusTagType(workspace?.titleStatus)">
              {{ resolveContentStatusText(workspace?.titleStatus) }}
            </el-tag>
          </div>
          <div class="badge-item">
            <span class="badge-item__label">简介状态</span>
            <el-tag :type="resolveContentStatusTagType(workspace?.descriptionStatus)">
              {{ resolveContentStatusText(workspace?.descriptionStatus) }}
            </el-tag>
          </div>
          <div class="badge-item">
            <span class="badge-item__label">图片状态</span>
            <el-tag :type="resolveImageStatusTagType(workspace?.imageStatus)">
              {{ resolveImageStatusText(workspace?.imageStatus) }}
            </el-tag>
          </div>
          <div class="badge-item">
            <span class="badge-item__label">最近 AI 运行</span>
            <span class="badge-item__value">{{ formatDateTime(workspace?.lastAiRunAt) }}</span>
          </div>
        </div>
      </section>

      <section class="panel panel--soft">
        <div class="panel__head panel__head--compact">
          <div>
            <div class="panel__title panel__title--minor">当前选择</div>
            <div class="panel__desc">先把当前 SKU 和图片方案定下来，后面的字段确认、标题简介和图位都会围绕这个选择继续展开。</div>
          </div>
          <div class="toolbar">
            <el-button type="primary" :loading="selectionSaving" @click="saveSelections">保存当前选择</el-button>
          </div>
        </div>
        <div class="selection-grid">
          <div class="selection-item">
            <div class="selection-item__label">当前 SKU</div>
            <el-select
              v-model="selectionForm.selectedSkuId"
              clearable
              filterable
              placeholder="请选择当前 SKU"
            >
              <el-option
                v-for="sku in workspaceDetail?.skus || product?.skus || []"
                :key="sku.id"
                :label="sku.skuName"
                :value="sku.id"
              />
            </el-select>
          </div>
          <div class="selection-item">
            <div class="selection-item__label">Ozon 类目</div>
            <el-select
              v-model="selectionForm.selectedOzonCategoryId"
              clearable
              filterable
              remote
              reserve-keyword
              placeholder="请输入关键词搜索类目"
              :remote-method="searchCategories"
              :loading="categorySearching"
            >
              <el-option
                v-for="category in categoryOptions"
                :key="category.id"
                :label="category.fullPathName || category.categoryName"
                :value="category.id"
              />
            </el-select>
            <div v-if="selectedCategoryLabel" class="selection-item__hint">
              当前类目：{{ selectedCategoryLabel }}
            </div>
          </div>
          <div class="selection-item">
            <div class="selection-item__label">图片方案</div>
            <el-select
              v-model="selectionForm.currentSchemeId"
              clearable
              filterable
              placeholder="请选择图片方案"
            >
              <el-option
                v-for="scheme in imageSchemes"
                :key="scheme.id"
                :label="scheme.schemeName"
                :value="scheme.id"
              />
            </el-select>
          </div>
        </div>
      </section>

      <section class="panel panel--soft">
        <div class="panel__head panel__head--compact">
          <div>
            <div class="panel__title panel__title--minor">文案候选概览</div>
            <div class="panel__desc">这里先把手动候选链打通。后面接入 AI 生成时，也会落到同一套候选选择机制里。</div>
          </div>
        </div>
        <div class="candidate-grid">
          <div class="candidate-box">
            <div class="candidate-box__head">
              <div class="candidate-box__title">标题候选</div>
              <div class="candidate-item__actions">
                <el-button type="primary" link @click="openTitleAiDialog()">AI 生成</el-button>
                <el-button type="primary" link @click="openTitleCandidateDialog()">手动新增</el-button>
              </div>
            </div>
            <div v-for="item in workspaceDetail?.titleCandidates || []" :key="item.id" class="candidate-item">
              <div class="candidate-item__top">
                <el-tag size="small" :type="item.isSelected === 1 ? 'success' : 'info'">{{ item.isSelected === 1 ? "已选中" : "候选" }}</el-tag>
                <div class="candidate-item__actions">
                  <el-button
                    v-if="item.isSelected !== 1"
                    type="primary"
                    link
                    :loading="titleActionLoadingId === item.id"
                    @click="handleSelectTitleCandidate(item.id)"
                  >
                    选中
                  </el-button>
                  <el-button
                    type="danger"
                    link
                    :loading="titleActionLoadingId === item.id"
                    @click="handleDeleteTitleCandidate(item.id)"
                  >
                    删除
                  </el-button>
                </div>
              </div>
              <div class="candidate-item__text">{{ item.titleText }}</div>
              <div class="candidate-item__sub">{{ item.titleTextTranslated || "暂无中文译文" }}</div>
            </div>
            <div v-if="(workspaceDetail?.titleCandidates || []).length === 0" class="candidate-empty">还没有标题候选。</div>
          </div>

          <div class="candidate-box">
            <div class="candidate-box__head">
              <div class="candidate-box__title">简介候选</div>
              <div class="candidate-item__actions">
                <el-button type="primary" link @click="openDescriptionAiDialog()">AI 生成</el-button>
                <el-button type="primary" link @click="openDescriptionCandidateDialog()">手动新增</el-button>
              </div>
            </div>
            <div v-for="item in workspaceDetail?.descriptionCandidates || []" :key="item.id" class="candidate-item">
              <div class="candidate-item__top">
                <el-tag size="small" :type="item.isSelected === 1 ? 'success' : 'info'">{{ item.isSelected === 1 ? "已选中" : "候选" }}</el-tag>
                <div class="candidate-item__actions">
                  <el-button
                    v-if="item.isSelected !== 1"
                    type="primary"
                    link
                    :loading="descriptionActionLoadingId === item.id"
                    @click="handleSelectDescriptionCandidate(item.id)"
                  >
                    选中
                  </el-button>
                  <el-button
                    type="danger"
                    link
                    :loading="descriptionActionLoadingId === item.id"
                    @click="handleDeleteDescriptionCandidate(item.id)"
                  >
                    删除
                  </el-button>
                </div>
              </div>
              <div class="candidate-item__text candidate-item__text--multiline">{{ item.descriptionText }}</div>
              <div v-if="item.descriptionTextTranslated" class="candidate-item__sub candidate-item__sub--multiline">{{ item.descriptionTextTranslated }}</div>
            </div>
            <div v-if="(workspaceDetail?.descriptionCandidates || []).length === 0" class="candidate-empty">还没有简介候选。</div>
          </div>
        </div>
      </section>
    </div>

    <section class="workspace-grid">
      <section class="panel panel--soft">
        <div class="panel__head panel__head--compact">
          <div>
            <div class="panel__title panel__title--minor">商品事实字段</div>
            <div class="panel__desc">字段会按照后台配置自动展示。这里先把人工确认链打通，后面再继续接 AI 建议和候选流。</div>
          </div>
          <div class="toolbar">
            <el-button type="primary" :loading="fieldSaving" @click="saveFieldValues">保存事实字段</el-button>
          </div>
        </div>
        <div class="field-group-list">
          <div v-for="group in workspaceDetail?.fieldGroups || []" :key="group.id" class="field-group">
            <div class="field-group__title">
              <span>{{ group.groupName }}</span>
              <span class="field-group__completion">{{ getFieldGroupCompletion(group) }}</span>
            </div>
            <div class="field-group__fields">
              <div v-for="field in group.fields || []" :key="field.id" class="field-row" :class="{ 'is-required-pending': field.isRequired === 1 && (!field.value || field.value.confirmStatus !== 'confirmed') }">
                <div class="field-row__head">
                  <span class="field-row__name">{{ field.fieldName }}</span>
                  <el-tag v-if="field.isRequired === 1" size="small" type="danger" effect="plain" class="field-row__tag">必填</el-tag>
                  <el-tag v-if="field.value?.confirmStatus" size="small" :type="field.value.confirmStatus === 'confirmed' ? 'success' : 'warning'" class="field-row__tag">{{ field.value.confirmStatus === 'confirmed' ? '已确认' : '待确认' }}</el-tag>
                </div>
                <div class="field-row__editor">
                  <template v-if="resolveFieldEditor(field) === 'single-select'">
                    <el-select
                      :model-value="getFieldModelValue(field)"
                      clearable
                      filterable
                      placeholder="请选择"
                      @update:model-value="updateFieldModelValue(field, $event)"
                    >
                      <el-option
                        v-for="option in field.options || []"
                        :key="option.id"
                        :label="option.optionName"
                        :value="String(option.id)"
                      />
                    </el-select>
                  </template>
                  <template v-else-if="resolveFieldEditor(field) === 'multi-select'">
                    <el-select
                      :model-value="getFieldModelValue(field)"
                      clearable
                      filterable
                      multiple
                      collapse-tags
                      collapse-tags-tooltip
                      placeholder="请选择"
                      @update:model-value="updateFieldModelValue(field, $event)"
                    >
                      <el-option
                        v-for="option in field.options || []"
                        :key="option.id"
                        :label="option.optionName"
                        :value="String(option.id)"
                      />
                    </el-select>
                  </template>
                  <template v-else-if="resolveFieldEditor(field) === 'number'">
                    <el-input-number
                      :model-value="getFieldModelValue(field)"
                      :controls="false"
                      @update:model-value="updateFieldModelValue(field, $event)"
                    />
                  </template>
                  <template v-else-if="resolveFieldEditor(field) === 'boolean'">
                    <el-switch
                      :model-value="Boolean(getFieldModelValue(field))"
                      @update:model-value="updateFieldModelValue(field, $event)"
                    />
                  </template>
                  <template v-else-if="resolveFieldEditor(field) === 'textarea'">
                    <el-input
                      :model-value="getFieldModelValue(field)"
                      type="textarea"
                      :rows="3"
                      @update:model-value="updateFieldModelValue(field, $event)"
                    />
                  </template>
                  <template v-else>
                    <el-input
                      :model-value="getFieldModelValue(field)"
                      @update:model-value="updateFieldModelValue(field, $event)"
                    />
                  </template>
                </div>
                <div v-if="field.helpText" class="field-row__help">{{ field.helpText }}</div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <section class="panel panel--soft">
        <div class="panel__title panel__title--minor">SKU 概览</div>
        <el-table :data="workspaceDetail?.skus || product?.skus || []" max-height="420">
          <el-table-column prop="skuName" label="SKU 名称" min-width="220" show-overflow-tooltip />
          <el-table-column prop="price" label="价格" width="120" />
          <el-table-column prop="stock" label="库存" width="100" />
        </el-table>
      </section>
    </section>

    <section class="workspace-grid">
      <section class="panel panel--soft">
        <div class="panel__title panel__title--minor">图位状态</div>
        <div class="slot-grid">
          <div v-for="slot in workspaceDetail?.imageSlots || []" :key="slot.id" class="slot-card">
            <div class="slot-card__head">
              <span class="slot-card__title">{{ slot.slotName }}</span>
              <el-tag size="small" :type="resolveSlotStatusTagType(slot.slotStatus, slot.finalSelectedResultId)">
                {{ resolveSlotStatusText(slot.slotStatus, slot.finalSelectedResultId) }}
              </el-tag>
            </div>
            <div class="slot-card__desc">{{ slot.slotDescription || "暂无图位说明" }}</div>
            <div class="slot-card__meta">
              <span>参考图 {{ slot.references?.length || 0 }}</span>
              <span>结果图 {{ slot.results?.length || 0 }}</span>
              <span>比例 {{ slot.defaultRatio || "-" }}</span>
              <span>{{ slot.finalSelectedResultId ? "最终图已确定" : "最终图未确定" }}</span>
            </div>
            <div class="slot-card__actions">
              <el-button type="primary" link @click="openSlotDialog(slot.id)">编辑图位</el-button>
            </div>
          </div>
        </div>
      </section>

      <section class="panel panel--soft">
        <div class="panel__title panel__title--minor">图片预览</div>
        <div class="image-grid">
          <div v-for="image in previewImages" :key="image.id" class="image-card">
            <img :src="image.storageUrl || image.sourceImageUrl" :alt="image.imageType || 'image'" class="image-card__img" />
            <div class="image-card__meta">
              <el-tag size="small" :type="resolveProductImageTypeTag(image.imageType)">
                {{ resolveProductImageTypeText(image.imageType) }}
              </el-tag>
              <span>{{ resolveProductImageSourceText(image.sourceTag) }}</span>
            </div>
          </div>
        </div>
      </section>
    </section>

    <el-dialog v-model="titleCandidateDialogVisible" title="新增标题候选" width="720px">
      <el-form label-width="120px">
        <el-form-item label="俄文标题" required>
          <el-input v-model="titleCandidateForm.titleText" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="中文译文">
          <el-input v-model="titleCandidateForm.titleTextTranslated" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="语言编码">
          <el-input v-model="titleCandidateForm.languageCode" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="titleCandidateDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="titleCandidateSubmitting" @click="submitTitleCandidate">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="descriptionCandidateDialogVisible" title="新增简介候选" width="760px">
      <el-form label-width="120px">
        <el-form-item label="俄文简介" required>
          <el-input v-model="descriptionCandidateForm.descriptionText" type="textarea" :rows="6" />
        </el-form-item>
        <el-form-item label="中文译文">
          <el-input v-model="descriptionCandidateForm.descriptionTextTranslated" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="语言编码">
          <el-input v-model="descriptionCandidateForm.languageCode" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="descriptionCandidateDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="descriptionCandidateSubmitting" @click="submitDescriptionCandidate">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="contentAiDialogVisible" :title="contentAiDialogMode === 'title' ? 'AI 生成标题候选' : 'AI 生成简介候选'" width="760px">
      <el-form label-width="120px">
        <el-form-item label="语言编码">
          <el-input v-model="contentAiForm.languageCode" />
        </el-form-item>
        <el-form-item label="提示词模板" required>
          <el-select v-model="contentAiForm.promptTemplateId" clearable filterable placeholder="请选择模板" @change="handleContentTemplateChange">
            <el-option
              v-for="template in contentAiDialogMode === 'title' ? availableTitlePromptTemplates : availableDescriptionPromptTemplates"
              :key="template.id"
              :label="template.templateName"
              :value="template.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="AI 服务商">
          <el-select v-model="contentAiForm.providerId" clearable filterable placeholder="可选">
            <el-option v-for="provider in availableTextAiProviders" :key="provider.id" :label="provider.providerName" :value="provider.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="AI 模型" required>
          <el-select v-model="contentAiForm.modelId" clearable filterable placeholder="请选择模型" @change="handleContentModelChange">
            <el-option v-for="model in availableTextAiModels" :key="model.id" :label="model.modelName" :value="model.id" />
          </el-select>
        </el-form-item>
        <el-form-item
          v-for="variable in selectedPromptTemplateVariables"
          :key="variable.name"
          :label="variable.description || variable.name"
          :required="variable.type !== 'boolean'"
        >
          <el-input
            v-if="variable.type === 'string' || variable.type === 'number'"
            v-model="contentAiForm.dynamicVariables[variable.name]"
            :placeholder="variable.description || variable.name"
          />
          <el-switch
            v-else-if="variable.type === 'boolean'"
            v-model="contentAiForm.dynamicVariables[variable.name]"
          />
          <el-select
            v-else-if="variable.type === 'enum' && variable.options"
            v-model="contentAiForm.dynamicVariables[variable.name]"
            :placeholder="variable.description || variable.name"
            clearable
            filterable
          >
            <el-option
              v-for="option in variable.options"
              :key="option"
              :label="option"
              :value="option"
            />
          </el-select>
          <span v-else>不支持的变量类型: {{ variable.type }}</span>
        </el-form-item>
        <el-form-item label="补充要求">
          <el-input v-model="contentAiForm.extraInstruction" type="textarea" :rows="5" />
          <div class="selection-item__hint">这里适合放这一轮的额外要求，比如“更偏俄区用户表达”“避免夸大参数”“更强调材料和场景”。</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="contentAiDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="contentAiSubmitting" @click="submitContentAiGeneration">创建并执行</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="slotDialogVisible" title="编辑图位" width="980px">
      <template v-if="activeSlotDetail">
        <div class="slot-dialog">
          <div class="slot-dialog__title">{{ activeSlotDetail.slotName }}</div>
          <div class="slot-dialog__desc">{{ activeSlotDetail.slotDescription || "暂无图位说明" }}</div>

          <el-form label-width="110px">
            <el-form-item label="自定义提示词">
              <el-input v-model="slotForm.customPromptText" type="textarea" :rows="6" />
            </el-form-item>
            <el-form-item label="参考图片">
              <el-checkbox-group v-model="slotForm.referenceImageIds" class="slot-image-picker">
                <label
                  v-for="image in workspaceDetail?.images || product?.images || []"
                  :key="image.id"
                  class="slot-image-picker__item"
                >
                  <img
                    :src="image.storageUrl || image.sourceImageUrl"
                    :alt="image.imageType || 'image'"
                    class="slot-image-picker__img"
                  />
                  <div class="slot-image-picker__meta">
                    <el-checkbox :value="image.id">参考图</el-checkbox>
                    <el-tag size="small" :type="resolveProductImageTypeTag(image.imageType)">
                      {{ resolveProductImageTypeText(image.imageType) }}
                    </el-tag>
                  </div>
                </label>
              </el-checkbox-group>
            </el-form-item>
          </el-form>

          <div class="slot-generation-section">
            <div class="slot-result-section__title">生成任务</div>
            <el-form label-width="110px">
              <el-form-item label="生成模式">
                <el-select v-model="generationForm.generationMode">
                  <el-option label="文生图" value="text_to_image" />
                  <el-option label="图生图" value="image_to_image" />
                </el-select>
              </el-form-item>
              <el-form-item label="提示词正文">
                <el-input v-model="generationForm.promptText" type="textarea" :rows="5" />
                <div class="selection-item__hint">默认会优先使用当前图位的自定义提示词，你也可以在这里临时调整本次执行内容。</div>
              </el-form-item>
              <el-form-item label="AI 服务商">
                <el-select v-model="generationForm.providerId" clearable filterable placeholder="可选">
                  <el-option
                    v-for="provider in availableAiProviders"
                    :key="provider.id"
                    :label="provider.providerName"
                    :value="provider.id"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="AI 模型">
                <el-select v-model="generationForm.modelId" clearable filterable placeholder="可选" @change="handleGenerationModelChange">
                  <el-option
                    v-for="model in availableAiModels"
                    :key="model.id"
                    :label="model.modelName"
                    :value="model.id"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="模板">
                <el-select v-model="generationForm.promptTemplateId" clearable filterable placeholder="可选">
                  <el-option
                    v-for="template in availablePromptTemplates"
                    :key="template.id"
                    :label="template.templateName"
                    :value="template.id"
                  />
                </el-select>
              </el-form-item>
              <el-form-item label="原始请求 JSON">
                <el-input v-model="generationForm.requestPayloadJson" type="textarea" :rows="3" />
              </el-form-item>
              <el-form-item v-if="generationForm.generationMode === 'image_to_image' && !hasSlotReferenceSelection" label="执行提醒">
                <div class="candidate-empty candidate-empty--warning">当前是图生图模式，但还没有勾选参考图。至少选择一张参考图后再执行。</div>
              </el-form-item>
              <el-form-item v-if="availableAiModels.length === 0" label="模型状态">
                <div class="candidate-empty candidate-empty--warning">当前没有可用的图片模型。请先到后台管理里启用支持图片能力的 AI 模型。</div>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" :loading="generationSubmitting" :disabled="!canExecuteGeneration" @click="createSlotGenerationJob">创建并执行</el-button>
                <span v-if="currentGenerationJob" class="selection-item__hint">
                  当前任务 ID：{{ currentGenerationJob.id }} · 状态：{{ resolveJobStatusText(currentGenerationJob.status) }}
                  <template v-if="currentGenerationJob.startedAt"> · 开始于：{{ formatDateTime(currentGenerationJob.startedAt) }}</template>
                  <template v-if="currentGenerationJob.completedAt"> · 完成于：{{ formatDateTime(currentGenerationJob.completedAt) }}</template>
                </span>
              </el-form-item>
              <el-form-item v-if="currentGenerationJob?.errorMessage" label="失败原因">
                <div class="candidate-empty candidate-empty--error">{{ currentGenerationJob.errorMessage }}</div>
              </el-form-item>
            </el-form>
          </div>

          <div class="slot-result-section">
            <div v-if="activeSlotDetail?.results?.length" class="slot-result-overview">
              <div class="slot-result-overview__item">
                <span class="slot-result-overview__label">结果池数量</span>
                <span class="slot-result-overview__value">{{ activeSlotDetail.results.length }}</span>
              </div>
              <div class="slot-result-overview__item">
                <span class="slot-result-overview__label">当前最终图</span>
                <span class="slot-result-overview__value">{{ activeSlotDetail.finalSelectedResultId ? `候选 #${resolveSelectedResultCandidateNo(activeSlotDetail.finalSelectedResultId)}` : '未设置' }}</span>
              </div>
            </div>
            <div class="candidate-box__head">
              <div class="slot-result-section__title">手动补录结果图</div>
              <el-button type="primary" link @click="addGenerationResultItem">新增结果项</el-button>
            </div>
            <div class="selection-item__hint slot-result-section__hint">如果上游自动执行已经把结果写回来了，这里通常只在你需要补录外部成图结果时使用。</div>
            <div class="slot-manual-result-list">
              <div v-for="(item, index) in generationResultForm.results" :key="index" class="slot-manual-result-card">
                <div class="candidate-box__head">
                  <div class="slot-manual-result-card__title">结果项 {{ index + 1 }}</div>
                  <el-button
                    v-if="generationResultForm.results.length > 1"
                    type="danger"
                    link
                    @click="removeGenerationResultItem(index)"
                  >
                    删除
                  </el-button>
                </div>
                <el-form label-width="110px">
                  <el-form-item label="结果图地址">
                    <el-input v-model="item.resultImageUrl" />
                  </el-form-item>
                  <el-form-item label="存储地址">
                    <el-input v-model="item.resultStorageUrl" />
                  </el-form-item>
                  <el-form-item label="水印图地址">
                    <el-input v-model="item.watermarkedImageUrl" />
                  </el-form-item>
                  <el-form-item label="修订提示词">
                    <el-input v-model="item.revisedPrompt" type="textarea" :rows="2" />
                  </el-form-item>
                  <el-form-item label="宽 / 高 / 大小">
                    <div class="slot-result-dimensions">
                      <el-input-number v-model="item.width" :min="0" />
                      <el-input-number v-model="item.height" :min="0" />
                      <el-input-number v-model="item.fileSize" :min="0" />
                    </div>
                  </el-form-item>
                  <el-form-item label="设为最终图">
                    <el-switch v-model="item.isSelectedBoolean" />
                  </el-form-item>
                </el-form>
              </div>
            </div>
            <div class="slot-result-section__actions">
              <el-button type="primary" :loading="generationResultSubmitting" @click="submitGenerationResults">保存结果图</el-button>
            </div>
          </div>

          <div class="slot-result-section">
            <div class="slot-result-section__title">结果图候选</div>
            <div v-if="(activeSlotDetail.results || []).length > 0" class="slot-result-grid">
              <div
                v-for="result in activeSlotDetail.results"
                :key="result.id"
                class="slot-result-card"
                :class="{ 'is-selected': result.id === activeSlotDetail.finalSelectedResultId }"
              >
                <img
                  :src="result.watermarkedImageUrl || result.resultStorageUrl || result.resultImageUrl"
                  :alt="`result-${result.id}`"
                  class="slot-result-card__img"
                />
                <div class="slot-result-card__footer">
                  <span>候选 #{{ result.candidateNo }}</span>
                  <el-button
                    size="small"
                    type="primary"
                    :plain="result.id !== activeSlotDetail.finalSelectedResultId"
                    :loading="slotResultSelectingId === result.id"
                    @click="handleSelectSlotResult(activeSlotDetail.id, result.id)"
                  >
                    {{ result.id === activeSlotDetail.finalSelectedResultId ? "当前最终图" : "设为最终图" }}
                  </el-button>
                </div>
              </div>
            </div>
            <div v-else class="candidate-empty">当前图位还没有结果图候选。</div>
          </div>
        </div>
      </template>
      <template #footer>
        <el-button @click="slotDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="slotSaving" @click="saveSlotConfig">保存图位配置</el-button>
      </template>
    </el-dialog>
    <el-dialog v-model="exportPreviewDialogVisible" title="导出预览" width="80%">
      <pre>{{ JSON.stringify(exportPreviewData, null, 2) }}</pre>
      <template #footer>
        <el-button @click="exportPreviewDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage, ElMessageBox } from "element-plus";
import { fetchOzonCategories, type OzonCategoryListItem } from "../api/categories";
import {
  fetchAiModels,
  fetchAiProviders,
  fetchImageSchemes,
  fetchPromptTemplates,
  type AiModel,
  type AiProvider,
  type ImageScheme,
  type PromptTemplate
} from "../api/configCenter";
import {
  batchSaveWorkspaceFieldValues,
  createImageGenerationJob,
  createDescriptionCandidate,
  createTitleCandidate,
  discardDescriptionCandidate,
  discardTitleCandidate,
  executeImageGenerationJob,
  fetchProductDetail,
  fetchWorkspaceDetail,
  generateDescriptionCandidateByAi,
  generateTitleCandidateByAi,
  saveImageSlotReferences,
  saveImageGenerationResults,
  selectDescriptionCandidate,
  selectImageSlotResult,
  selectTitleCandidate,
  updateImageSlot,
  updateWorkspaceSelections,
  type CreateImageGenerationJobRequest,
  type CreateDescriptionCandidateRequest,
  type CreateTitleCandidateRequest,
  type DescriptionCandidate,
  type FieldDefinition,
  type GenerateContentCandidateRequest,
  type ImageGenerationJob,
  type ProductDetail,
  type ProductFieldValue,
  type ProductFieldValueSaveItem,
  type SaveImageGenerationResultItem,
  type TitleCandidate,
  type WorkspaceDetail,
  type WorkspaceSummary
} from "../api/products";

const route = useRoute();
const router = useRouter();

const product = ref<ProductDetail | null>(null);
const exportPreviewDialogVisible = ref(false);
const exportPreviewData = ref<any>(null);
const workspace = ref<WorkspaceSummary | null>(null);
const workspaceDetail = ref<WorkspaceDetail | null>(null);
const fieldSaving = ref(false);
const selectionSaving = ref(false);
const categorySearching = ref(false);
const imageSchemes = ref<ImageScheme[]>([]);
const aiProviders = ref<AiProvider[]>([]);
const aiModels = ref<AiModel[]>([]);
const promptTemplates = ref<PromptTemplate[]>([]);
const categoryOptions = ref<OzonCategoryListItem[]>([]);
const titleCandidateDialogVisible = ref(false);
const descriptionCandidateDialogVisible = ref(false);
const contentAiDialogVisible = ref(false);
const contentAiDialogMode = ref<"title" | "description">("title");
const titleCandidateSubmitting = ref(false);
const descriptionCandidateSubmitting = ref(false);
const contentAiSubmitting = ref(false);
const titleActionLoadingId = ref<number | null>(null);
const descriptionActionLoadingId = ref<number | null>(null);
const slotDialogVisible = ref(false);
const slotSaving = ref(false);
const activeSlotId = ref<number | null>(null);
const slotResultSelectingId = ref<number | null>(null);
const generationSubmitting = ref(false);
const generationResultSubmitting = ref(false);
const currentGenerationJob = ref<ImageGenerationJob | null>(null);
const fieldDrafts = reactive<Record<number, unknown>>({});
const selectionForm = reactive({
  selectedSkuId: null as number | null,
  selectedOzonCategoryId: null as number | null,
  currentSchemeId: null as number | null
});
const titleCandidateForm = reactive({
  titleText: "",
  titleTextTranslated: "",
  languageCode: "ru"
});
const descriptionCandidateForm = reactive({
  descriptionText: "",
  descriptionTextTranslated: "",
  languageCode: "ru"
});
const contentAiForm = reactive({
  languageCode: "ru",
  promptTemplateId: null as number | null,
  providerId: null as number | null,
  modelId: null as number | null,
  extraInstruction: "",
  dynamicVariables: reactive({}) as Record<string, any> // 添加这个
});
const selectedPromptTemplateVariables = ref<any[]>([]); // 添加这个

const slotForm = reactive({
  customPromptText: "",
  referenceImageIds: [] as number[]
});
const generationForm = reactive({
  generationMode: "text_to_image",
  promptText: "",
  providerId: null as number | null,
  modelId: null as number | null,
  promptTemplateId: null as number | null,
  requestPayloadJson: ""
});
const generationResultForm = reactive({
  results: [
    {
      resultImageUrl: "",
      resultStorageUrl: "",
      watermarkedImageUrl: "",
      revisedPrompt: "",
      width: null as number | null,
      height: null as number | null,
      fileSize: null as number | null,
      isSelectedBoolean: true
    }
  ]
});

const previewImages = computed(() => (workspaceDetail.value?.images || product.value?.images || []).slice(0, 12));
const selectedTitleCandidates = computed<TitleCandidate[]>(() =>
  (workspaceDetail.value?.titleCandidates || []).filter((item) => item.isSelected === 1)
);
const selectedDescriptionCandidates = computed<DescriptionCandidate[]>(() =>
  (workspaceDetail.value?.descriptionCandidates || []).filter((item) => item.isSelected === 1)
);
const selectedCategoryLabel = computed(() => {
  if (!selectionForm.selectedOzonCategoryId) {
    return "";
  }
  const matched = categoryOptions.value.find((item) => item.id === selectionForm.selectedOzonCategoryId);
  return matched?.fullPathName || matched?.categoryName || "";
});
const activeSlotDetail = computed(() =>
  (workspaceDetail.value?.imageSlots || []).find((item) => item.id === activeSlotId.value) || null
);
const availableAiModels = computed(() =>
  aiModels.value.filter((item) => {
    const capability = (item.capabilityType || item.modelType || "").toLowerCase();
    const inputMode = (item.inputMode || "").toLowerCase();
    const outputMode = (item.outputMode || "").toLowerCase();
    const matchesCapability = capability.includes("image") || outputMode.includes("image");
    const matchesMode = generationForm.generationMode === "image_to_image"
      ? inputMode.includes("image") || inputMode.includes("multi")
      : true;
    const matchesProvider = generationForm.providerId ? item.providerId === generationForm.providerId : true;
    return item.isEnabled === 1 && matchesCapability && matchesMode && matchesProvider;
  })
);
const availableAiProviders = computed(() => {
  const providerIds = new Set(availableAiModels.value.map((item) => item.providerId));
  return aiProviders.value.filter((item) => item.isEnabled === 1 && (providerIds.size === 0 || providerIds.has(item.id)));
});
const availablePromptTemplates = computed(() =>
  promptTemplates.value.filter((item) => {
    const templateType = (item.templateType || "").toLowerCase();
    const targetType = (item.targetObjectType || "").toLowerCase();
    return item.isEnabled === 1 && templateType.includes("image") && targetType.includes("image_slot");
  })
);
const availableTitlePromptTemplates = computed(() =>
  promptTemplates.value.filter((item) => {
    const templateType = (item.templateType || "").toLowerCase();
    const targetType = (item.targetObjectType || "").toLowerCase();
    return item.isEnabled === 1 && templateType.includes("content") && targetType.includes("product_title");
  })
);
const availableDescriptionPromptTemplates = computed(() =>
  promptTemplates.value.filter((item) => {
    const templateType = (item.templateType || "").toLowerCase();
    const targetType = (item.targetObjectType || "").toLowerCase();
    return item.isEnabled === 1 && templateType.includes("content") && targetType.includes("product_description");
  })
);
const availableTextAiModels = computed(() =>
  aiModels.value.filter((item) => {
    const capability = (item.capabilityType || item.modelType || "").toLowerCase();
    const outputMode = (item.outputMode || "").toLowerCase();
    const matchesCapability = capability.includes("text") || outputMode.includes("text");
    const matchesProvider = contentAiForm.providerId ? item.providerId === contentAiForm.providerId : true;
    return item.isEnabled === 1 && matchesCapability && matchesProvider;
  })
);
const availableTextAiProviders = computed(() => {
  const providerIds = new Set(availableTextAiModels.value.map((item) => item.providerId));
  return aiProviders.value.filter((item) => item.isEnabled === 1 && (providerIds.size === 0 || providerIds.has(item.id)));
});
const hasSlotReferenceSelection = computed(() => slotForm.referenceImageIds.length > 0);
const canExecuteGeneration = computed(() => {
  if (!generationForm.promptText.trim()) {
    return false;
  }
  if (!generationForm.modelId || !generationForm.providerId) {
    return false;
  }
  if (generationForm.generationMode === "image_to_image" && !hasSlotReferenceSelection.value) {
    return false;
  }
  return true;
});

const factRateText = computed(() => {
  const value = workspace.value?.factCompletionRate;
  if (value === null || value === undefined) {
    return "0%";
  }
  return `${Number(value).toFixed(0)}%`;
});

function getErrorMessage(error: unknown, fallback: string) {
  if (error instanceof Error && error.message) {
    return error.message;
  }
  return fallback;
}

function formatDateTime(value?: string | null) {
  if (!value) {
    return "-";
  }
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) {
    return value;
  }
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}-${String(date.getDate()).padStart(2, "0")} ${String(date.getHours()).padStart(2, "0")}:${String(date.getMinutes()).padStart(2, "0")}`;
}

function resolveWorkspaceStatusText(status?: string | null) {
  const mapping: Record<string, string> = {
    draft: "草稿",
    in_progress: "进行中",
    completed: "已完成",
    archived: "已归档"
  };
  return mapping[status || ""] || "未初始化";
}

function resolveWorkspaceStatusTagType(status?: string | null) {
  const mapping: Record<string, "" | "success" | "warning" | "info" | "danger"> = {
    draft: "info",
    in_progress: "warning",
    completed: "success",
    archived: ""
  };
  return mapping[status || ""] || "info";
}

function resolveContentStatusText(status?: string | null) {
  const mapping: Record<string, string> = {
    pending: "待开始",
    generated: "已生成",
    confirmed: "已确认"
  };
  return mapping[status || ""] || "未开始";
}

function resolveContentStatusTagType(status?: string | null) {
  const mapping: Record<string, "" | "success" | "warning" | "info" | "danger"> = {
    pending: "info",
    generated: "warning",
    confirmed: "success"
  };
  return mapping[status || ""] || "info";
}

function resolveImageStatusText(status?: string | null) {
  const mapping: Record<string, string> = {
    pending: "待开始",
    in_progress: "进行中",
    confirmed: "已完成"
  };
  return mapping[status || ""] || "未开始";
}

function resolveImageStatusTagType(status?: string | null) {
  const mapping: Record<string, "" | "success" | "warning" | "info" | "danger"> = {
    pending: "info",
    in_progress: "warning",
    confirmed: "success"
  };
  return mapping[status || ""] || "info";
}

function resolveSlotStatusText(status?: string | null, finalSelectedResultId?: number | null) {
  if (finalSelectedResultId) {
    return "已选最终图";
  }
  const mapping: Record<string, string> = {
    pending: "待处理",
    in_progress: "已配置",
    generating: "生成中",
    selected: "已选结果图",
    failed: "执行失败"
  };
  return mapping[status || ""] || "待处理";
}

function resolveSlotStatusTagType(status?: string | null, finalSelectedResultId?: number | null) {
  if (finalSelectedResultId) {
    return "success";
  }
  const mapping: Record<string, "" | "success" | "warning" | "info" | "danger"> = {
    pending: "info",
    in_progress: "warning",
    generating: "warning",
    selected: "success",
    failed: "danger"
  };
  return mapping[status || ""] || "info";
}

function resolveJobStatusText(status?: string | null) {
  const mapping: Record<string, string> = {
    running: "执行中",
    success: "已完成",
    failed: "执行失败",
    pending: "待执行"
  };
  return mapping[status || ""] || "未知";
}

function resolveSelectedResultCandidateNo(resultId: number) {
  const matched = activeSlotDetail.value?.results?.find((item) => item.id === resultId);
  return matched?.candidateNo ?? "-";
}

function formatFieldValue(value?: ProductFieldValue | null) {
  if (!value) {
    return "未填写";
  }
  if (value.normalizedTextValue) {
    return value.normalizedTextValue;
  }
  if (value.rawTextValue) {
    return value.rawTextValue;
  }
  if (value.numberValue !== null && value.numberValue !== undefined) {
    return String(value.numberValue);
  }
  if (value.booleanValue !== null && value.booleanValue !== undefined) {
    return value.booleanValue === 1 ? "是" : "否";
  }
  if (value.selectedOptionIdsJson) {
    return value.selectedOptionIdsJson;
  }
  if (value.jsonValue) {
    return value.jsonValue;
  }
  return "未填写";
}

function parseSelectedOptionIds(value?: ProductFieldValue | null): string[] {
  if (!value?.selectedOptionIdsJson) {
    return [];
  }
  try {
    const parsed = JSON.parse(value.selectedOptionIdsJson);
    return Array.isArray(parsed) ? parsed.map((item) => String(item)) : [];
  } catch {
    return [];
  }
}

function resolveFieldEditor(field: FieldDefinition) {
  const fieldType = (field.fieldType || "").toLowerCase();
  if (field.useStandardOptions === 1 && field.allowMultiple === 1) {
    return "multi-select";
  }
  if (field.useStandardOptions === 1) {
    return "single-select";
  }
  if (fieldType.includes("boolean") || fieldType.includes("switch")) {
    return "boolean";
  }
  if (fieldType.includes("number") || fieldType.includes("decimal") || fieldType.includes("integer")) {
    return "number";
  }
  if (fieldType.includes("textarea") || fieldType.includes("json") || fieldType.includes("long_text")) {
    return "textarea";
  }
  return "text";
}

function getInitialFieldValue(field: FieldDefinition) {
  const editor = resolveFieldEditor(field);
  if (editor === "multi-select") {
    return parseSelectedOptionIds(field.value);
  }
  if (editor === "single-select") {
    return parseSelectedOptionIds(field.value)[0] ?? "";
  }
  if (editor === "number") {
    return field.value?.numberValue ?? null;
  }
  if (editor === "boolean") {
    return field.value?.booleanValue === 1;
  }
  if (editor === "textarea") {
    return field.value?.jsonValue || field.value?.normalizedTextValue || field.value?.rawTextValue || "";
  }
  return field.value?.normalizedTextValue || field.value?.rawTextValue || "";
}

function initFieldDrafts() {
  Object.keys(fieldDrafts).forEach((key) => delete fieldDrafts[Number(key)]);
  for (const group of workspaceDetail.value?.fieldGroups || []) {
    for (const field of group.fields || []) {
      fieldDrafts[field.id] = getInitialFieldValue(field);
    }
  }
}

function initSelections() {
  selectionForm.selectedSkuId = workspace.value?.selectedSkuId ?? null;
  selectionForm.selectedOzonCategoryId = workspace.value?.selectedOzonCategoryId ?? null;
  selectionForm.currentSchemeId = workspace.value?.currentSchemeId ?? null;
}

function resetTitleCandidateForm() {
  titleCandidateForm.titleText = "";
  titleCandidateForm.titleTextTranslated = "";
  titleCandidateForm.languageCode = "ru";
}

function resetDescriptionCandidateForm() {
  descriptionCandidateForm.descriptionText = "";
  descriptionCandidateForm.descriptionTextTranslated = "";
  descriptionCandidateForm.languageCode = "ru";
}

function resetContentAiForm() {
  contentAiForm.languageCode = "ru";
  contentAiForm.promptTemplateId = null;
  contentAiForm.providerId = null;
  contentAiForm.modelId = null;
  contentAiForm.extraInstruction = "";
  contentAiForm.dynamicVariables = reactive({}); // 清空 dynamicVariables
  selectedPromptTemplateVariables.value = []; // 清空变量定义
}

function openTitleCandidateDialog() {
  resetTitleCandidateForm();
  titleCandidateDialogVisible.value = true;
}

function openDescriptionCandidateDialog() {
  resetDescriptionCandidateForm();
  descriptionCandidateDialogVisible.value = true;
}

function openTitleAiDialog() {
  contentAiDialogMode.value = "title";
  resetContentAiForm();
  pickDefaultContentPromptTemplate();
  contentAiDialogVisible.value = true;
}

function openDescriptionAiDialog() {
  contentAiDialogMode.value = "description";
  resetContentAiForm();
  pickDefaultContentPromptTemplate();
  contentAiDialogVisible.value = true;
}

function handleContentModelChange(modelId: number | null) {
  if (!modelId) {
    return;
  }
  const matchedModel = aiModels.value.find((item) => item.id === modelId);
  if (matchedModel?.providerId) {
    contentAiForm.providerId = matchedModel.providerId;
  }
}

function handleContentTemplateChange(templateId: number | null) {
  selectedPromptTemplateVariables.value = [];
  contentAiForm.dynamicVariables = reactive({});

  if (!templateId) {
    return;
  }
  const template = promptTemplates.value.find((item) => item.id === templateId);
  const defaultModelId = template?.currentVersion?.defaultModelId ?? null;

  try {
    const parsedVariables = template?.currentVersion?.variablesJson ? JSON.parse(template.currentVersion.variablesJson) : [];
    selectedPromptTemplateVariables.value = Array.isArray(parsedVariables) ? parsedVariables : [];
  } catch (e) {
    console.error("Failed to parse variablesJson for prompt template", templateId, e);
    selectedPromptTemplateVariables.value = [];
  }

  // 初始化 dynamicVariables
  selectedPromptTemplateVariables.value.forEach(variable => {
    contentAiForm.dynamicVariables[variable.name] = variable.defaultValue ?? "";
  });

  if (defaultModelId) {
    contentAiForm.modelId = defaultModelId;
    handleContentModelChange(defaultModelId);
  }
}

function pickDefaultContentPromptTemplate() {
  const availableTemplates = contentAiDialogMode.value === "title"
    ? availableTitlePromptTemplates.value
    : availableDescriptionPromptTemplates.value;
  contentAiForm.promptTemplateId = availableTemplates[0]?.id ?? null;
  handleContentTemplateChange(contentAiForm.promptTemplateId);
}

function handleGenerationModelChange(modelId: number | null) {
  if (!modelId) {
    return;
  }
  const matchedModel = aiModels.value.find((item) => item.id === modelId);
  if (matchedModel?.providerId) {
    generationForm.providerId = matchedModel.providerId;
  }
}

function pickDefaultGenerationModel() {
  if (generationForm.modelId && availableAiModels.value.some((item) => item.id === generationForm.modelId)) {
    handleGenerationModelChange(generationForm.modelId);
    return;
  }
  const preferredModel = availableAiModels.value[0];
  generationForm.modelId = preferredModel?.id ?? null;
  handleGenerationModelChange(generationForm.modelId);
}

function pickDefaultPromptTemplate() {
  if (generationForm.promptTemplateId && availablePromptTemplates.value.some((item) => item.id === generationForm.promptTemplateId)) {
    return;
  }
  generationForm.promptTemplateId = availablePromptTemplates.value[0]?.id ?? null;
}

function openSlotDialog(slotId: number) {
  activeSlotId.value = slotId;
  const slot = (workspaceDetail.value?.imageSlots || []).find((item) => item.id === slotId);
  slotForm.customPromptText = slot?.customPromptText || "";
  slotForm.referenceImageIds = (slot?.references || []).map((item) => item.productImageId);
  generationForm.generationMode = slot?.allowImageToImage === 1 && (slot?.references?.length || 0) > 0 ? "image_to_image" : "text_to_image";
  generationForm.promptText = slot?.customPromptText || "";
  generationForm.providerId = null;
  generationForm.modelId = slot?.defaultModelId ?? null;
  handleGenerationModelChange(generationForm.modelId);
  generationForm.promptTemplateId = slot?.defaultPromptTemplateId ?? null;
  generationForm.requestPayloadJson = "";
  pickDefaultGenerationModel();
  pickDefaultPromptTemplate();
  currentGenerationJob.value = null;
  resetGenerationResults();
  slotDialogVisible.value = true;
}

function resetGenerationResults() {
  generationResultForm.results = [
    {
      resultImageUrl: "",
      resultStorageUrl: "",
      watermarkedImageUrl: "",
      revisedPrompt: "",
      width: null,
      height: null,
      fileSize: null,
      isSelectedBoolean: true
    }
  ];
}

function addGenerationResultItem() {
  generationResultForm.results.push({
    resultImageUrl: "",
    resultStorageUrl: "",
    watermarkedImageUrl: "",
    revisedPrompt: "",
    width: null,
    height: null,
    fileSize: null,
    isSelectedBoolean: false
  });
}

function removeGenerationResultItem(index: number) {
  if (generationResultForm.results.length <= 1) {
    return;
  }
  generationResultForm.results.splice(index, 1);
}

function getFieldModelValue(field: FieldDefinition) {
  return fieldDrafts[field.id];
}

function updateFieldModelValue(field: FieldDefinition, value: unknown) {
  fieldDrafts[field.id] = value;
}

function toFieldSaveItem(field: FieldDefinition): ProductFieldValueSaveItem {
  const editor = resolveFieldEditor(field);
  const draftValue = fieldDrafts[field.id];
  const base: ProductFieldValueSaveItem = {
    fieldDefinitionId: field.id,
    valueType: field.fieldType || editor,
    rawTextValue: "",
    normalizedTextValue: "",
    numberValue: null,
    booleanValue: null,
    jsonValue: "",
    selectedOptionIdsJson: "",
    sourceType: "manual",
    confirmStatus: "confirmed"
  };

  if (editor === "multi-select") {
    const values = Array.isArray(draftValue) ? draftValue : [];
    base.selectedOptionIdsJson = values.length > 0 ? JSON.stringify(values.map((item) => Number(item))) : null;
    return base;
  }
  if (editor === "single-select") {
    const optionId = draftValue ? [Number(draftValue)] : [];
    base.selectedOptionIdsJson = optionId.length > 0 ? JSON.stringify(optionId) : null;
    return base;
  }
  if (editor === "number") {
    base.numberValue = draftValue === "" || draftValue === undefined ? null : Number(draftValue);
    return base;
  }
  if (editor === "boolean") {
    base.booleanValue = draftValue ? 1 : 0;
    return base;
  }
  if (editor === "textarea") {
    const text = String(draftValue ?? "");
    base.rawTextValue = text;
    base.normalizedTextValue = text;
    if ((field.fieldType || "").toLowerCase().includes("json")) {
      base.jsonValue = text;
    } else {
      base.jsonValue = "";
    }
    return base;
  }
  const text = String(draftValue ?? "");
  base.rawTextValue = text;
  base.normalizedTextValue = text;
  return base;
}

async function saveFieldValues() {
  const productId = route.params.id;
  const items: ProductFieldValueSaveItem[] = [];
  for (const group of workspaceDetail.value?.fieldGroups || []) {
    for (const field of group.fields || []) {
      items.push(toFieldSaveItem(field));
    }
  }
  if (items.length === 0) {
    ElMessage.warning("当前没有可保存的事实字段");
    return;
  }
  try {
    fieldSaving.value = true;
    await batchSaveWorkspaceFieldValues(productId as string, items);
    ElMessage.success("事实字段已保存");
    await loadDetail();
  } catch (error) {
    ElMessage.error("保存事实字段失败，请稍后重试");
    console.error(error);
  } finally {
    fieldSaving.value = false;
  }
}

async function loadImageSchemes() {
  try {
    const { data } = await fetchImageSchemes();
    imageSchemes.value = data.data;
  } catch (error) {
    ElMessage.error("图片方案加载失败，请稍后重试");
    console.error(error);
  }
}

async function loadGenerationSupports() {
  try {
    const [providersRes, modelsRes, templatesRes] = await Promise.all([
      fetchAiProviders(),
      fetchAiModels(),
      fetchPromptTemplates()
    ]);
    aiProviders.value = providersRes.data.data;
    aiModels.value = modelsRes.data.data;
    promptTemplates.value = templatesRes.data.data;
  } catch (error) {
    ElMessage.error("AI 配置加载失败，请稍后重试");
    console.error(error);
  }
}

async function searchCategories(keyword = "") {
  try {
    categorySearching.value = true;
    const { data } = await fetchOzonCategories({
      keyword: keyword.trim() || undefined,
      platformCode: "ozon",
      enabledOnly: 1
    });
    categoryOptions.value = data.data;
  } catch (error) {
    ElMessage.error("Ozon 类目加载失败，请稍后重试");
    console.error(error);
  } finally {
    categorySearching.value = false;
  }
}

async function saveSelections() {
  const productId = route.params.id;
  try {
    selectionSaving.value = true;
    await updateWorkspaceSelections(productId as string, {
      selectedSkuId: selectionForm.selectedSkuId,
      selectedOzonCategoryId: selectionForm.selectedOzonCategoryId,
      currentSchemeId: selectionForm.currentSchemeId
    });
    ElMessage.success("当前选择已保存");
    await loadDetail();
  } catch (error) {
    ElMessage.error("保存当前选择失败，请稍后重试");
    console.error(error);
  } finally {
    selectionSaving.value = false;
  }
}

async function submitTitleCandidate() {
  const productId = route.params.id;
  if (!titleCandidateForm.titleText.trim()) {
    ElMessage.warning("请先填写俄文标题");
    return;
  }
  const payload: CreateTitleCandidateRequest = {
    titleText: titleCandidateForm.titleText.trim(),
    titleTextTranslated: titleCandidateForm.titleTextTranslated.trim(),
    languageCode: titleCandidateForm.languageCode.trim() || "ru",
    sourceType: "manual",
    promptTemplateId: null,
    providerId: null,
    modelId: null
  };
  try {
    titleCandidateSubmitting.value = true;
    await createTitleCandidate(productId as string, payload);
    ElMessage.success("标题候选已新增");
    titleCandidateDialogVisible.value = false;
    await loadDetail();
  } catch (error) {
    ElMessage.error("新增标题候选失败");
    console.error(error);
  } finally {
    titleCandidateSubmitting.value = false;
  }
}

async function submitDescriptionCandidate() {
  const productId = route.params.id;
  if (!descriptionCandidateForm.descriptionText.trim()) {
    ElMessage.warning("请先填写俄文简介");
    return;
  }
  const payload: CreateDescriptionCandidateRequest = {
    descriptionText: descriptionCandidateForm.descriptionText.trim(),
    descriptionTextTranslated: descriptionCandidateForm.descriptionTextTranslated.trim(),
    languageCode: descriptionCandidateForm.languageCode.trim() || "ru",
    sourceType: "manual",
    promptTemplateId: null,
    providerId: null,
    modelId: null
  };
  try {
    descriptionCandidateSubmitting.value = true;
    await createDescriptionCandidate(productId as string, payload);
    ElMessage.success("简介候选已新增");
    descriptionCandidateDialogVisible.value = false;
    await loadDetail();
  } catch (error) {
    ElMessage.error("新增简介候选失败");
    console.error(error);
  } finally {
    descriptionCandidateSubmitting.value = false;
  }
}

async function submitContentAiGeneration() {
  const productId = route.params.id;
  if (!contentAiForm.promptTemplateId) {
    ElMessage.warning("请先选择提示词模板");
    return;
  }
  if (!contentAiForm.modelId) {
    ElMessage.warning("请先选择 AI 模型");
    return;
  }
  const payload: GenerateContentCandidateRequest = {
    languageCode: contentAiForm.languageCode.trim() || "ru",
    promptTemplateId: contentAiForm.promptTemplateId,
    providerId: contentAiForm.providerId,
    modelId: contentAiForm.modelId,
    extraInstruction: contentAiForm.extraInstruction.trim()
  };
  try {
    contentAiSubmitting.value = true;
    if (contentAiDialogMode.value === "title") {
      await generateTitleCandidateByAi(productId as string, payload);
      ElMessage.success("AI 标题候选已生成");
    } else {
      await generateDescriptionCandidateByAi(productId as string, payload);
      ElMessage.success("AI 简介候选已生成");
    }
    contentAiDialogVisible.value = false;
    await loadDetail();
  } catch (error) {
    ElMessage.error(getErrorMessage(error, "AI 文案生成失败"));
    console.error(error);
  } finally {
    contentAiSubmitting.value = false;
  }
}

async function saveSlotConfig() {
  const productId = route.params.id;
  if (!activeSlotId.value) {
    return;
  }
  try {
    slotSaving.value = true;
    await updateImageSlot(productId as string, activeSlotId.value, {
      customPromptText: slotForm.customPromptText
    });
    await saveImageSlotReferences(productId as string, activeSlotId.value, {
      references: slotForm.referenceImageIds.map((imageId, index) => ({
        productImageId: imageId,
        referenceType: "reference",
        sortOrder: index + 1
      }))
    });
    ElMessage.success("图位配置已保存");
    slotDialogVisible.value = false;
    await loadDetail();
  } catch (error) {
    ElMessage.error("保存图位配置失败");
    console.error(error);
  } finally {
    slotSaving.value = false;
  }
}

async function createSlotGenerationJob() {
  const productId = route.params.id;
  if (!activeSlotId.value) {
    return;
  }
  if (!generationForm.promptText.trim()) {
    ElMessage.warning("请先填写本次生成提示词");
    return;
  }
  if (generationForm.generationMode === "image_to_image" && !hasSlotReferenceSelection.value) {
    ElMessage.warning("图生图模式至少需要选择一张参考图");
    return;
  }
  const payload: CreateImageGenerationJobRequest = {
    generationMode: generationForm.generationMode,
    promptText: generationForm.promptText.trim(),
    providerId: generationForm.providerId,
    modelId: generationForm.modelId,
    promptTemplateId: generationForm.promptTemplateId,
    requestPayloadJson: generationForm.requestPayloadJson.trim()
  };
  try {
    generationSubmitting.value = true;
    const { data } = await createImageGenerationJob(productId as string, activeSlotId.value, payload);
    currentGenerationJob.value = data.data;
    currentGenerationJob.value.status = "running";
    currentGenerationJob.value.errorMessage = "";
    await executeImageGenerationJob(productId as string, activeSlotId.value, currentGenerationJob.value.id);
    currentGenerationJob.value.status = "success";
    ElMessage.success("生成任务已执行完成");
    resetGenerationResults();
    await loadDetail();
  } catch (error) {
    if (currentGenerationJob.value) {
      currentGenerationJob.value.status = "failed";
      currentGenerationJob.value.errorMessage = getErrorMessage(error, "生成任务执行失败");
    }
    ElMessage.error(getErrorMessage(error, "生成任务执行失败"));
    console.error(error);
  } finally {
    generationSubmitting.value = false;
  }
}

async function submitGenerationResults() {
  const productId = route.params.id;
  if (!activeSlotId.value || !currentGenerationJob.value) {
    ElMessage.warning("请先创建生成任务");
    return;
  }
  const validItems = generationResultForm.results.filter((item) => item.resultImageUrl.trim());
  if (validItems.length === 0) {
    ElMessage.warning("请至少填写一张结果图地址");
    return;
  }
  const payload = {
    results: validItems.map<SaveImageGenerationResultItem>((item) => ({
      resultImageUrl: item.resultImageUrl.trim(),
      resultStorageUrl: item.resultStorageUrl.trim(),
      watermarkedImageUrl: item.watermarkedImageUrl.trim(),
      revisedPrompt: item.revisedPrompt.trim(),
      width: item.width,
      height: item.height,
      fileSize: item.fileSize,
      isSelected: item.isSelectedBoolean ? 1 : 0
    }))
  };
  try {
    generationResultSubmitting.value = true;
    await saveImageGenerationResults(productId as string, activeSlotId.value, currentGenerationJob.value.id, payload);
    ElMessage.success("结果图已登记");
    currentGenerationJob.value = null;
    resetGenerationResults();
    await loadDetail();
  } catch (error) {
    ElMessage.error("登记结果图失败");
    console.error(error);
  } finally {
    generationResultSubmitting.value = false;
  }
}

async function handleSelectTitleCandidate(candidateId: number) {
  const productId = route.params.id;
  try {
    titleActionLoadingId.value = candidateId;
    await selectTitleCandidate(productId as string, candidateId);
    ElMessage.success("标题候选已选中");
    await loadDetail();
  } catch (error) {
    ElMessage.error("选中标题候选失败");
    console.error(error);
  } finally {
    titleActionLoadingId.value = null;
  }
}

async function handleSelectDescriptionCandidate(candidateId: number) {
  const productId = route.params.id;
  try {
    descriptionActionLoadingId.value = candidateId;
    await selectDescriptionCandidate(productId as string, candidateId);
    ElMessage.success("简介候选已选中");
    await loadDetail();
  } catch (error) {
    ElMessage.error("选中简介候选失败");
    console.error(error);
  } finally {
    descriptionActionLoadingId.value = null;
  }
}

async function handleDeleteTitleCandidate(candidateId: number) {
  const productId = route.params.id;
  try {
    await ElMessageBox.confirm("删除后不可恢复，确认删除这个标题候选吗？", "删除标题候选", { type: "warning" });
    titleActionLoadingId.value = candidateId;
    await discardTitleCandidate(productId as string, candidateId);
    ElMessage.success("标题候选已删除");
    await loadDetail();
  } catch (error) {
    if (error !== "cancel" && error !== "close") {
      ElMessage.error("删除标题候选失败");
      console.error(error);
    }
  } finally {
    titleActionLoadingId.value = null;
  }
}

async function handleDeleteDescriptionCandidate(candidateId: number) {
  const productId = route.params.id;
  try {
    await ElMessageBox.confirm("删除后不可恢复，确认删除这个简介候选吗？", "删除简介候选", { type: "warning" });
    descriptionActionLoadingId.value = candidateId;
    await discardDescriptionCandidate(productId as string, candidateId);
    ElMessage.success("简介候选已删除");
    await loadDetail();
  } catch (error) {
    if (error !== "cancel" && error !== "close") {
      ElMessage.error("删除简介候选失败");
      console.error(error);
    }
  } finally {
    descriptionActionLoadingId.value = null;
  }
}

async function handleSelectSlotResult(slotId: number, resultId: number) {
  const productId = route.params.id;
  try {
    slotResultSelectingId.value = resultId;
    await selectImageSlotResult(productId as string, slotId, resultId);
    ElMessage.success("已设置为当前图位最终图");
    await loadDetail();
  } catch (error) {
    ElMessage.error("设置最终图失败");
    console.error(error);
  } finally {
    slotResultSelectingId.value = null;
  }
}

async function loadDetail() {
  const productId = route.params.id;
  try {
    const [detailRes, workspaceDetailRes] = await Promise.all([
      fetchProductDetail(productId as string),
      fetchWorkspaceDetail(productId as string)
    ]);
    product.value = detailRes.data.data;
    workspaceDetail.value = workspaceDetailRes.data.data;
    workspace.value = workspaceDetailRes.data.data.workspace;
    initSelections();
    initFieldDrafts();
  } catch (error) {
    ElMessage.error("商品工作台加载失败，请稍后重试");
    console.error(error);
  }
}

async function openExportPreviewDialog() {
  const productId = route.params.id;
  if (!productId) {
    ElMessage.error("商品 ID 未知，无法进行导出预览。");
    return;
  }
  try {
    // 这里需要调用后端API来获取导出预览数据
    // 假设后端有一个 API: fetchExportPreview(productId)
    const { data } = await fetchExportPreview(productId as string);
    exportPreviewData.value = data.data;
    exportPreviewDialogVisible.value = true;
  } catch (error) {
    ElMessage.error("获取导出预览失败，请稍后重试。");
    console.error(error);
  }
}

function goBack() {
  router.push("/workbench/products");
}

function getFieldGroupCompletion(group: any) {
  const fields = group.fields || [];
  const requiredFields = fields.filter((f: any) => f.isRequired === 1);
  if (requiredFields.length === 0) {
    return "";
  }
  const confirmedCount = requiredFields.filter((f: any) => f.value && f.value.confirmStatus === 'confirmed').length;
  return `${confirmedCount} / ${requiredFields.length}`;
}

function resolveProductImageTypeTag(imageType?: string | null) {
  const mapping: Record<string, "" | "success" | "warning" | "info" | "danger"> = {
    main: "success",
    detail: "",
    sku: "warning",
    generated: "danger",
    raw: "info"
  };
  return mapping[imageType || ""] || "info";
}

function resolveProductImageTypeText(imageType?: string | null) {
  const mapping: Record<string, string> = {
    main: "主图",
    detail: "详情图",
    sku: "SKU 图",
    generated: "AI 生成",
    raw: "原始"
  };
  return mapping[imageType || ""] || "未知";
}

function resolveProductImageSourceText(sourceTag?: string | null) {
  const mapping: Record<string, string> = {
    collector: "采集",
    manual: "手动",
    ai_generated: "AI生成"
  };
  return mapping[sourceTag || ""] || "";
}

onMounted(async () => {
  await Promise.all([loadImageSchemes(), loadGenerationSupports(), searchCategories(), loadDetail()]);
});
</script>

<style scoped>
.field-row {
  border-left: 3px solid transparent;
  padding-left: 12px;
  margin-left: -15px;
  transition: all 0.2s ease-in-out;
}

.field-row.is-required-pending {
  border-left-color: var(--el-color-danger);
  background-color: var(--el-color-danger-light-9);
}

.field-row__tag {
  margin-left: 8px;
}

.field-group__title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.field-group__completion {
  font-size: 14px;
  font-weight: normal;
  color: var(--el-text-color-secondary);
}
</style>

