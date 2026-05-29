<template>
  <div class="view">
    <section class="panel panel--accent">
      <div class="panel__head">
        <div>
          <div class="panel__title">后台配置中心</div>
          <div class="panel__desc">这里集中管理枚举、字段定义、图片方案、提示词模板以及 AI 服务商和模型配置。当前先把核心读取能力接上。</div>
        </div>
      </div>
    </section>

    <section class="panel panel--soft">
      <el-tabs v-model="activeTab" @tab-change="loadActiveTab">
        <el-tab-pane label="枚举管理" name="enum">
          <div class="toolbar">
            <el-button type="primary" @click="openEnumGroupDialog()">新增枚举组</el-button>
          </div>
          <el-table :data="enumGroups" stripe>
            <el-table-column prop="groupCode" label="分组编码" min-width="180" />
            <el-table-column prop="groupName" label="分组名称" min-width="180" />
            <el-table-column prop="sortOrder" label="排序" width="90" />
            <el-table-column label="枚举项数量" width="120">
              <template #default="{ row }">{{ row.items?.length || 0 }}</template>
            </el-table-column>
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.isEnabled ? 'success' : 'info'">{{ row.isEnabled ? "启用" : "停用" }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleEnumGroupDetail(row.id)">查看</el-button>
                <el-button link type="primary" @click="openEnumGroupDialog(row)">编辑</el-button>
                <el-button link type="primary" @click="openEnumItemsDialog(row)">枚举项</el-button>
                <el-button link type="danger" @click="handleDeleteEnumGroup(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="AI 服务" name="ai">
          <div class="toolbar">
            <el-button type="primary" @click="openAiProviderDialog()">新增服务商</el-button>
            <el-button type="primary" plain @click="openAiModelDialog()">新增模型</el-button>
            <el-button type="primary" plain @click="openAiActionDialog()">新增动作</el-button>
          </div>
          <div class="stacked-panels">
            <div class="sub-panel">
              <div class="sub-panel__title">AI 服务商</div>
              <el-table :data="aiProviders" stripe>
                <el-table-column prop="providerCode" label="服务商编码" min-width="160" />
                <el-table-column prop="providerName" label="服务商名称" min-width="160" />
                <el-table-column prop="baseUrl" label="接口地址" min-width="280" show-overflow-tooltip />
                <el-table-column prop="timeoutSeconds" label="超时（秒）" width="120" />
                <el-table-column label="状态" width="90">
                  <template #default="{ row }">
                    <el-tag :type="row.isEnabled ? 'success' : 'info'">{{ row.isEnabled ? "启用" : "停用" }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="180" fixed="right">
                  <template #default="{ row }">
                    <el-button link type="primary" @click="handleAiProviderDetail(row.id)">查看</el-button>
                    <el-button link type="primary" @click="openAiProviderDialog(row)">编辑</el-button>
                    <el-button link type="danger" @click="handleDeleteAiProvider(row.id)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="sub-panel">
              <div class="sub-panel__title">AI 模型</div>
              <el-table :data="aiModels" stripe>
                <el-table-column prop="modelCode" label="模型编码" min-width="180" />
                <el-table-column prop="modelName" label="模型名称" min-width="180" />
                <el-table-column prop="modelType" label="能力类型" width="140" />
                <el-table-column prop="providerId" label="服务商主键" width="120" />
                <el-table-column label="状态" width="90">
                  <template #default="{ row }">
                    <el-tag :type="row.isEnabled ? 'success' : 'info'">{{ row.isEnabled ? "启用" : "停用" }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="180" fixed="right">
                  <template #default="{ row }">
                    <el-button link type="primary" @click="handleAiModelDetail(row.id)">查看</el-button>
                    <el-button link type="primary" @click="openAiModelDialog(row)">编辑</el-button>
                    <el-button link type="danger" @click="handleDeleteAiModel(row.id)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>

            <div class="sub-panel">
              <div class="sub-panel__title">AI 动作定义</div>
              <el-table :data="aiActions" stripe>
                <el-table-column prop="actionCode" label="动作编码" min-width="160" />
                <el-table-column prop="actionName" label="动作名称" min-width="180" />
                <el-table-column prop="targetObjectType" label="作用对象" width="160" />
                <el-table-column prop="outputTargetType" label="输出目标" width="140" />
                <el-table-column label="状态" width="90">
                  <template #default="{ row }">
                    <el-tag :type="row.isEnabled ? 'success' : 'info'">{{ row.isEnabled ? "启用" : "停用" }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="180" fixed="right">
                  <template #default="{ row }">
                    <el-button link type="primary" @click="handleAiActionDetail(row.id)">查看</el-button>
                    <el-button link type="primary" @click="openAiActionDialog(row)">编辑</el-button>
                    <el-button link type="danger" @click="handleDeleteAiAction(row.id)">删除</el-button>
                  </template>
                </el-table-column>
              </el-table>
            </div>
          </div>
        </el-tab-pane>

        <el-tab-pane label="字段定义" name="field">
          <div class="toolbar">
            <el-button type="primary" @click="openFieldGroupDialog()">新增字段分组</el-button>
          </div>
          <el-table :data="fieldGroups" stripe>
            <el-table-column prop="groupCode" label="分组编码" min-width="180" />
            <el-table-column prop="groupName" label="分组名称" min-width="180" />
            <el-table-column label="字段数量" width="120">
              <template #default="{ row }">{{ row.fields?.length || 0 }}</template>
            </el-table-column>
            <el-table-column prop="sortOrder" label="排序" width="90" />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.isEnabled ? 'success' : 'info'">{{ row.isEnabled ? "启用" : "停用" }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="说明" min-width="220" show-overflow-tooltip />
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleFieldGroupDetail(row.id)">查看</el-button>
                <el-button link type="primary" @click="openFieldGroupDialog(row)">编辑</el-button>
                <el-button link type="primary" @click="openFieldDefinitionsDialog(row)">字段</el-button>
                <el-button link type="danger" @click="handleDeleteFieldGroup(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="图片方案" name="image">
          <div class="toolbar">
            <el-button type="primary" @click="openImageSchemeDialog()">新增图片方案</el-button>
          </div>
          <el-table :data="imageSchemes" stripe>
            <el-table-column prop="schemeCode" label="方案编码" min-width="160" />
            <el-table-column prop="schemeName" label="方案名称" min-width="180" />
            <el-table-column prop="platformCode" label="平台编码" width="120" />
            <el-table-column label="图位数量" width="120">
              <template #default="{ row }">{{ row.slots?.length || 0 }}</template>
            </el-table-column>
            <el-table-column prop="sortOrder" label="排序" width="90" />
            <el-table-column label="默认" width="90">
              <template #default="{ row }">
                <el-tag :type="row.isDefault ? 'warning' : 'info'">{{ row.isDefault ? "默认" : "普通" }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.isEnabled ? 'success' : 'info'">{{ row.isEnabled ? "启用" : "停用" }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="说明" min-width="220" show-overflow-tooltip />
            <el-table-column label="操作" width="220" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleImageSchemeDetail(row.id)">查看</el-button>
                <el-button link type="primary" @click="openImageSchemeDialog(row)">编辑</el-button>
                <el-button link type="primary" @click="openImageSlotsDialog(row)">图位</el-button>
                <el-button link type="danger" @click="handleDeleteImageScheme(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="提示词模板" name="prompt">
          <div class="toolbar">
            <el-button type="primary" @click="openPromptTemplateDialog()">新增提示词模板</el-button>
          </div>
          <el-table :data="promptTemplates" stripe>
            <el-table-column prop="templateCode" label="模板编码" min-width="180" />
            <el-table-column prop="templateName" label="模板名称" min-width="180" />
            <el-table-column prop="templateType" label="模板类型" width="140" />
            <el-table-column prop="targetObjectType" label="作用对象" width="140" />
            <el-table-column prop="description" label="说明" min-width="220" show-overflow-tooltip />
            <el-table-column label="当前版本" width="120">
              <template #default="{ row }">{{ row.currentVersion?.versionNo || "-" }}</template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handlePromptTemplateDetail(row.id)">查看</el-button>
                <el-button link type="primary" @click="openPromptTemplateDialog(row)">编辑</el-button>
                <el-button link type="danger" @click="handleDeletePromptTemplate(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="系统参数" name="setting">
          <div class="toolbar">
            <el-button type="primary" @click="openSystemSettingDialog()">新增系统参数</el-button>
          </div>
          <el-table :data="systemSettings" stripe>
            <el-table-column prop="settingGroup" label="参数分组" min-width="140" />
            <el-table-column prop="settingKey" label="参数键" min-width="180" />
            <el-table-column prop="settingName" label="参数名称" min-width="180" />
            <el-table-column prop="valueType" label="值类型" width="120" />
            <el-table-column prop="settingValue" label="参数值" min-width="240" show-overflow-tooltip />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.isEnabled ? 'success' : 'info'">{{ row.isEnabled ? "启用" : "停用" }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="180" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="handleSystemSettingDetail(row.id)">查看</el-button>
                <el-button link type="primary" @click="openSystemSettingDialog(row)">编辑</el-button>
                <el-button link type="danger" @click="handleDeleteSystemSetting(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>
      </el-tabs>
    </section>

    <el-drawer v-model="detailVisible" :title="detailTitle" size="520px">
      <el-skeleton v-if="detailLoading" :rows="10" animated />
      <pre class="detail-json">{{ detailText }}</pre>
    </el-drawer>

    <el-dialog v-model="enumGroupDialogVisible" :title="enumGroupEditingId ? '编辑枚举组' : '新增枚举组'" width="520px">
      <el-form label-width="100px">
        <el-form-item label="分组编码" required>
          <el-input v-model="enumGroupForm.enumGroupCode" :disabled="true" />
        </el-form-item>
        <el-form-item label="分组名称" required>
          <el-input v-model="enumGroupForm.enumGroupName" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="enumGroupForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="enumGroupForm.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="enumGroupForm.isEnabledBoolean" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="enumGroupDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="enumGroupSubmitting" @click="submitEnumGroup">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="enumItemsDialogVisible" :title="enumItemsDialogTitle" width="920px">
      <div class="toolbar">
        <el-button type="primary" @click="openEnumItemDialog()">新增枚举项</el-button>
      </div>
      <el-table :data="currentEnumItems" stripe>
        <el-table-column prop="itemCode" label="枚举项编码" min-width="160" />
        <el-table-column prop="itemName" label="枚举项名称" min-width="160" />
        <el-table-column prop="itemValue" label="枚举项值" min-width="180" />
        <el-table-column prop="sortOrder" label="排序" width="90" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.isEnabled ? 'success' : 'info'">{{ row.isEnabled ? "启用" : "停用" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEnumItemDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDeleteEnumItem(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="enumItemDialogVisible" :title="enumItemEditingId ? '编辑枚举项' : '新增枚举项'" width="520px">
      <el-form label-width="100px">
        <el-form-item label="枚举项编码" required>
          <el-input v-model="enumItemForm.itemCode" :disabled="true" />
        </el-form-item>
        <el-form-item label="枚举项名称" required>
          <el-input v-model="enumItemForm.itemName" />
        </el-form-item>
        <el-form-item label="枚举项值" required>
          <el-input v-model="enumItemForm.itemValue" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="enumItemForm.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="enumItemForm.isEnabledBoolean" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="enumItemForm.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="enumItemDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="enumItemSubmitting" @click="submitEnumItem">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="aiProviderDialogVisible" :title="aiProviderEditingId ? '编辑 AI 服务商' : '新增 AI 服务商'" width="560px">
      <el-form label-width="110px">
        <el-form-item label="服务商编码" required>
          <el-input v-model="aiProviderForm.providerCode" :disabled="true" />
        </el-form-item>
        <el-form-item label="服务商名称" required>
          <el-input v-model="aiProviderForm.providerName" />
        </el-form-item>
        <el-form-item label="接口地址" required>
          <el-input v-model="aiProviderForm.baseUrl" />
        </el-form-item>
        <el-form-item label="接口密钥">
          <el-input v-model="aiProviderForm.apiKey" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="服务商类型">
          <el-input v-model="aiProviderForm.providerType" />
        </el-form-item>
        <el-form-item label="超时（秒）">
          <el-input-number v-model="aiProviderForm.timeoutSeconds" :min="1" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="aiProviderForm.isEnabledBoolean" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="aiProviderForm.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="aiProviderDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="aiProviderSubmitting" @click="submitAiProvider">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="aiModelDialogVisible" :title="aiModelEditingId ? '编辑 AI 模型' : '新增 AI 模型'" width="620px">
      <el-form label-width="120px">
        <el-form-item label="所属服务商" required>
          <el-select v-model="aiModelForm.providerId" placeholder="请选择服务商">
            <el-option
              v-for="provider in aiProviders"
              :key="provider.id"
              :label="provider.providerName"
              :value="provider.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="模型编码" required>
          <el-input v-model="aiModelForm.modelCode" :disabled="true" />
        </el-form-item>
        <el-form-item label="模型名称" required>
          <el-input v-model="aiModelForm.modelName" />
        </el-form-item>
        <el-form-item label="能力类型" required>
          <el-input v-model="aiModelForm.capabilityType" placeholder="如 text / image / vision" />
        </el-form-item>
        <el-form-item label="输入模式">
          <el-input v-model="aiModelForm.inputMode" placeholder="如 text / image / mixed" />
        </el-form-item>
        <el-form-item label="输出模式">
          <el-input v-model="aiModelForm.outputMode" placeholder="如 text / image / json" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="aiModelForm.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="aiModelForm.remark" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="aiModelForm.isEnabledBoolean" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="aiModelDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="aiModelSubmitting" @click="submitAiModel">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="aiActionDialogVisible" :title="aiActionEditingId ? '编辑 AI 动作' : '新增 AI 动作'" width="720px">
      <el-form label-width="140px">
        <el-form-item label="动作编码" required>
          <el-input v-model="aiActionForm.actionCode" :disabled="true" />
        </el-form-item>
        <el-form-item label="动作名称" required>
          <el-input v-model="aiActionForm.actionName" />
        </el-form-item>
        <el-form-item label="作用对象" required>
          <el-input v-model="aiActionForm.targetObjectType" placeholder="如 product_field / product_title / image_slot" />
        </el-form-item>
        <el-form-item label="输出目标" required>
          <el-input v-model="aiActionForm.outputTargetType" placeholder="如 field_value / title_candidate / image_prompt" />
        </el-form-item>
        <el-form-item label="默认提示词模板 ID">
          <el-input-number v-model="aiActionForm.defaultPromptTemplateId" :min="1" />
        </el-form-item>
        <el-form-item label="默认模型 ID">
          <el-input-number v-model="aiActionForm.defaultModelId" :min="1" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="aiActionForm.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="输入范围 JSON">
          <el-input v-model="aiActionForm.inputScopeJson" type="textarea" :rows="5" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="aiActionForm.remark" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="配置开关">
          <div class="switch-grid">
            <el-switch v-model="aiActionForm.allowMultiCandidateBoolean" active-text="允许多候选" />
            <el-switch v-model="aiActionForm.requireManualConfirmBoolean" active-text="要求人工确认" />
            <el-switch v-model="aiActionForm.isEnabledBoolean" active-text="启用" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="aiActionDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="aiActionSubmitting" @click="submitAiAction">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="fieldGroupDialogVisible" :title="fieldGroupEditingId ? '编辑字段分组' : '新增字段分组'" width="520px">
      <el-form label-width="100px">
        <el-form-item label="分组编码" required>
          <el-input v-model="fieldGroupForm.groupCode" :disabled="true" />
        </el-form-item>
        <el-form-item label="分组名称" required>
          <el-input v-model="fieldGroupForm.groupName" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="fieldGroupForm.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="fieldGroupForm.isEnabledBoolean" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="fieldGroupForm.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="fieldGroupDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="fieldGroupSubmitting" @click="submitFieldGroup">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="fieldDefinitionsDialogVisible" :title="fieldDefinitionsDialogTitle" width="1080px">
      <div class="toolbar">
        <el-button type="primary" @click="openFieldDefinitionDialog()">新增字段</el-button>
      </div>
      <el-table :data="currentFieldDefinitions" stripe>
        <el-table-column prop="fieldCode" label="字段编码" min-width="180" />
        <el-table-column prop="fieldName" label="字段名称" min-width="180" />
        <el-table-column prop="fieldType" label="字段类型" width="120" />
        <el-table-column label="AI" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="row.allowAiGenerate ? 'success' : 'info'">{{ row.allowAiGenerate ? "允许" : "关闭" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="标题" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="row.participateInTitle ? 'success' : 'info'">{{ row.participateInTitle ? "参与" : "不参与" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="简介" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="row.participateInDescription ? 'success' : 'info'">{{ row.participateInDescription ? "参与" : "不参与" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="提示词" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.participateInImagePrompt ? 'success' : 'info'">{{ row.participateInImagePrompt ? "参与" : "不参与" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="标准选项" width="100">
          <template #default="{ row }">{{ row.options?.length || 0 }}</template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="90" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.isEnabled ? 'success' : 'info'">{{ row.isEnabled ? "启用" : "停用" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleFieldDetail(row.id)">查看</el-button>
            <el-button link type="primary" @click="openFieldDefinitionDialog(row)">编辑</el-button>
            <el-button link type="primary" @click="openFieldOptionsDialog(row)">选项</el-button>
            <el-button link type="danger" @click="handleDeleteFieldDefinition(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="fieldDefinitionDialogVisible" :title="fieldDefinitionEditingId ? '编辑字段定义' : '新增字段定义'" width="720px">
      <el-form label-width="130px">
        <el-form-item label="字段编码" required>
          <el-input v-model="fieldDefinitionForm.fieldCode" :disabled="true" />
        </el-form-item>
        <el-form-item label="字段名称" required>
          <el-input v-model="fieldDefinitionForm.fieldName" />
        </el-form-item>
        <el-form-item label="字段类型" required>
          <el-select v-model="fieldDefinitionForm.fieldType" placeholder="请选择字段类型">
            <el-option
              v-for="type in FIELD_TYPES"
              :key="type"
              :label="type"
              :value="type"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="fieldDefinitionForm.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="帮助说明">
          <el-input v-model="fieldDefinitionForm.helpText" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="fieldDefinitionForm.remark" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="配置开关">
          <div class="switch-grid">
            <el-switch v-model="fieldDefinitionForm.isRequiredBoolean" active-text="必填" />
            <el-switch v-model="fieldDefinitionForm.isEnabledBoolean" active-text="启用" />
            <el-switch v-model="fieldDefinitionForm.allowAiGenerateBoolean" active-text="允许 AI" />
            <el-switch v-model="fieldDefinitionForm.allowManualEditBoolean" active-text="允许人工编辑" />
            <el-switch v-model="fieldDefinitionForm.allowMultipleBoolean" active-text="允许多选" />
            <el-switch v-model="fieldDefinitionForm.allowFreeTextBoolean" active-text="允许自由输入" />
            <el-switch v-model="fieldDefinitionForm.useStandardOptionsBoolean" active-text="使用标准选项" />
            <el-switch v-model="fieldDefinitionForm.showInWorkspaceBoolean" active-text="工作台展示" />
            <el-switch v-model="fieldDefinitionForm.participateInTitleBoolean" active-text="参与标题" />
            <el-switch v-model="fieldDefinitionForm.participateInDescriptionBoolean" active-text="参与简介" />
            <el-switch v-model="fieldDefinitionForm.participateInImagePromptBoolean" active-text="参与提示词" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="fieldDefinitionDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="fieldDefinitionSubmitting" @click="submitFieldDefinition">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="fieldOptionsDialogVisible" :title="fieldOptionsDialogTitle" width="1080px">
      <div class="toolbar">
        <el-button type="primary" @click="openFieldOptionDialog()">新增标准选项</el-button>
      </div>
      <el-table :data="currentFieldOptions" stripe>
        <el-table-column prop="optionCode" label="选项编码" min-width="140" />
        <el-table-column prop="optionName" label="中文名称" min-width="160" />
        <el-table-column prop="optionNameEn" label="英文名称" min-width="160" />
        <el-table-column prop="optionNameRu" label="俄文名称" min-width="160" />
        <el-table-column label="标题推荐" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.isRecommendedForTitle ? 'success' : 'info'">{{ row.isRecommendedForTitle ? "是" : "否" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="图片推荐" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.isRecommendedForImage ? 'success' : 'info'">{{ row.isRecommendedForImage ? "是" : "否" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="90" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.isEnabled ? 'success' : 'info'">{{ row.isEnabled ? "启用" : "停用" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleFieldOptionDetail(row.id)">查看</el-button>
            <el-button link type="primary" @click="openFieldOptionDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDeleteFieldOption(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="fieldOptionDialogVisible" :title="fieldOptionEditingId ? '编辑标准选项' : '新增标准选项'" width="620px">
      <el-form label-width="120px">
        <el-form-item label="选项编码" required>
          <el-input v-model="fieldOptionForm.optionCode" :disabled="true" />
        </el-form-item>
        <el-form-item label="中文名称" required>
          <el-input v-model="fieldOptionForm.optionName" />
        </el-form-item>
        <el-form-item label="英文名称">
          <el-input v-model="fieldOptionForm.optionNameEn" />
        </el-form-item>
        <el-form-item label="俄文名称">
          <el-input v-model="fieldOptionForm.optionNameRu" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="fieldOptionForm.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="fieldOptionForm.remark" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="配置开关">
          <div class="switch-grid">
            <el-switch v-model="fieldOptionForm.isEnabledBoolean" active-text="启用" />
            <el-switch v-model="fieldOptionForm.isRecommendedForTitleBoolean" active-text="标题推荐" />
            <el-switch v-model="fieldOptionForm.isRecommendedForImageBoolean" active-text="图片推荐" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="fieldOptionDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="fieldOptionSubmitting" @click="submitFieldOption">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="imageSchemeDialogVisible" :title="imageSchemeEditingId ? '编辑图片方案' : '新增图片方案'" width="560px">
      <el-form label-width="110px">
        <el-form-item label="方案编码" required>
          <el-input v-model="imageSchemeForm.schemeCode" :disabled="true" />
        </el-form-item>
        <el-form-item label="方案名称" required>
          <el-input v-model="imageSchemeForm.schemeName" />
        </el-form-item>
        <el-form-item label="平台编码">
          <el-input v-model="imageSchemeForm.platformCode" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="imageSchemeForm.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="imageSchemeForm.description" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="配置开关">
          <div class="switch-grid">
            <el-switch v-model="imageSchemeForm.isDefaultBoolean" active-text="默认方案" />
            <el-switch v-model="imageSchemeForm.isEnabledBoolean" active-text="启用" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="imageSchemeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="imageSchemeSubmitting" @click="submitImageScheme">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="imageSlotsDialogVisible" :title="imageSlotsDialogTitle" width="1120px">
      <div class="toolbar">
        <el-button type="primary" @click="openImageSlotDialog()">新增图位</el-button>
      </div>
      <el-table :data="currentImageSlots" stripe>
        <el-table-column prop="slotCode" label="图位编码" min-width="140" />
        <el-table-column prop="slotName" label="图位名称" min-width="160" />
        <el-table-column prop="defaultRatio" label="默认比例" width="120" />
        <el-table-column label="文生图" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.allowTextToImage ? 'success' : 'info'">{{ row.allowTextToImage ? "允许" : "关闭" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="图生图" width="90">
          <template #default="{ row }">
            <el-tag size="small" :type="row.allowImageToImage ? 'success' : 'info'">{{ row.allowImageToImage ? "允许" : "关闭" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="多参考图" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="row.allowMultiReference ? 'success' : 'info'">{{ row.allowMultiReference ? "允许" : "关闭" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="必填" width="80">
          <template #default="{ row }">
            <el-tag size="small" :type="row.isRequired ? 'warning' : 'info'">{{ row.isRequired ? "是" : "否" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sortOrder" label="排序" width="90" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.isEnabled ? 'success' : 'info'">{{ row.isEnabled ? "启用" : "停用" }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleImageSlotDetail(row.id)">查看</el-button>
            <el-button link type="primary" @click="openImageSlotDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDeleteImageSlot(row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="imageSlotDialogVisible" :title="imageSlotEditingId ? '编辑图位定义' : '新增图位定义'" width="700px">
      <el-form label-width="140px">
        <el-form-item label="图位编码" required>
          <el-input v-model="imageSlotForm.slotCode" :disabled="true" />
        </el-form-item>
        <el-form-item label="图位名称" required>
          <el-input v-model="imageSlotForm.slotName" />
        </el-form-item>
        <el-form-item label="默认比例">
          <el-input v-model="imageSlotForm.defaultRatio" placeholder="如 1:1 / 3:4 / 4:5" />
        </el-form-item>
        <el-form-item label="默认提示词模板 ID">
          <el-input-number v-model="imageSlotForm.defaultPromptTemplateId" :min="1" />
        </el-form-item>
        <el-form-item label="默认模型 ID">
          <el-input-number v-model="imageSlotForm.defaultModelId" :min="1" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="imageSlotForm.sortOrder" :min="0" />
        </el-form-item>
        <el-form-item label="图位说明">
          <el-input v-model="imageSlotForm.slotDescription" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="配置开关">
          <div class="switch-grid">
            <el-switch v-model="imageSlotForm.isRequiredBoolean" active-text="必填" />
            <el-switch v-model="imageSlotForm.allowTextToImageBoolean" active-text="允许文生图" />
            <el-switch v-model="imageSlotForm.allowImageToImageBoolean" active-text="允许图生图" />
            <el-switch v-model="imageSlotForm.allowMultiReferenceBoolean" active-text="允许多参考图" />
            <el-switch v-model="imageSlotForm.isEnabledBoolean" active-text="启用" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="imageSlotDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="imageSlotSubmitting" @click="submitImageSlot">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="promptTemplateDialogVisible" :title="promptTemplateEditingId ? '编辑提示词模板' : '新增提示词模板'" width="820px">
      <el-form label-width="130px">
        <el-form-item label="模板编码" required>
          <el-input v-model="promptTemplateForm.templateCode" :disabled="true" />
        </el-form-item>
        <el-form-item label="模板名称" required>
          <el-input v-model="promptTemplateForm.templateName" />
        </el-form-item>
        <el-form-item label="模板类型" required>
          <el-select v-model="promptTemplateForm.templateType" placeholder="请选择模板类型" clearable filterable>
            <el-option
              v-for="type in TEMPLATE_TYPES"
              :key="type.value"
              :label="type.label"
              :value="type.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="作用对象" required>
          <el-select v-model="promptTemplateForm.targetObjectType" placeholder="请选择作用对象" clearable filterable>
            <el-option
              v-for="objectType in TARGET_OBJECT_TYPES"
              :key="objectType.value"
              :label="objectType.label"
              :value="objectType.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="默认模型 ID">
          <el-input-number v-model="promptTemplateForm.defaultModelId" :min="1" />
        </el-form-item>
        <el-form-item label="当前版本" v-if="promptTemplateEditingId">
          <el-tag size="large">版本号: {{ promptTemplateForm.currentVersionNo || '-' }}</el-tag>
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="promptTemplateForm.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="模板正文" required>
          <el-input v-model="promptTemplateForm.contentText" type="textarea" :rows="10" />
        </el-form-item>
        <el-form-item label="变量列表">
          <div class="variable-list">
            <div v-for="(variable, index) in promptTemplateForm.variables" :key="index" class="variable-item">
              <el-input v-model="variable.name" placeholder="变量名" style="width: 120px;" />
              <el-select v-model="variable.type" placeholder="类型" style="width: 100px;">
                <el-option v-for="type in VARIABLE_TYPES" :key="type.value" :label="type.label" :value="type.value" />
              </el-select>
              <el-input v-model="variable.defaultValue" placeholder="默认值" style="width: 120px;" />
              <el-input v-model="variable.description" placeholder="描述" class="flex-grow" />
              <el-button type="danger" link @click="removeVariable(index)">删除</el-button>
            </div>
            <el-button type="primary" link @click="addVariable">添加变量</el-button>
          </div>
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="promptTemplateForm.isEnabledBoolean" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="promptTemplateDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="promptTemplateSubmitting" @click="submitPromptTemplate">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="systemSettingDialogVisible" :title="systemSettingEditingId ? '编辑系统参数' : '新增系统参数'" width="620px">
      <el-form label-width="120px">
        <el-form-item label="参数分组" required>
          <el-input v-model="systemSettingForm.settingGroup" />
        </el-form-item>
        <el-form-item label="参数键" required>
          <el-input v-model="systemSettingForm.settingKey" />
        </el-form-item>
        <el-form-item label="参数名称" required>
          <el-input v-model="systemSettingForm.settingName" />
        </el-form-item>
        <el-form-item label="值类型">
          <el-input v-model="systemSettingForm.valueType" placeholder="如 string / number / boolean / json" />
        </el-form-item>
        <el-form-item label="参数值" required>
          <el-input v-model="systemSettingForm.settingValue" type="textarea" :rows="5" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="systemSettingForm.remark" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="systemSettingForm.isEnabledBoolean" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="systemSettingDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="systemSettingSubmitting" @click="submitSystemSetting">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import {
  createAiAction,
  createAiModel,
  createAiProvider,
  createEnumGroup,
  createEnumItem,
  createFieldDefinition,
  createFieldDefinitionGroup,
  createFieldOption,
  createImageScheme,
  createImageSlotDefinition,
  createPromptTemplate,
  createSystemSetting,
  deleteAiAction,
  deleteAiModel,
  deleteAiProvider,
  deleteEnumGroup,
  deleteEnumItem,
  deleteFieldDefinition,
  deleteFieldDefinitionGroup,
  deleteFieldOption,
  deleteImageScheme,
  deleteImageSlotDefinition,
  deletePromptTemplate,
  deleteSystemSetting,
  fetchAiActionDetail,
  fetchAiActions,
  fetchAiModelDetail,
  fetchAiModels,
  fetchAiProviderDetail,
  fetchAiProviders,
  fetchEnumGroupDetail,
  fetchEnumGroups,
  fetchFieldDefinitionDetail,
  fetchFieldDefinitionGroupDetail,
  fetchFieldDefinitionGroups,
  fetchFieldOptionDetail,
  fetchImageSchemeDetail,
  fetchImageSchemes,
  fetchImageSlotDefinitionDetail,
  fetchPromptTemplateDetail,
  fetchPromptTemplates,
  fetchSystemSettingDetail,
  fetchSystemSettings,
  updateAiAction,
  updateAiModel,
  updateAiProvider,
  updateEnumGroup,
  updateEnumItem,
  updateFieldDefinition,
  updateFieldDefinitionGroup,
  updateFieldOption,
  updateImageScheme,
  updateImageSlotDefinition,
  updatePromptTemplate,
  updateSystemSetting,
  type AiActionDefinition,
  type AiModel,
  type AiProvider,
  type EnumGroup,
  type EnumItem,
  type FieldDefinition,
  type FieldDefinitionGroup,
  type FieldOption,
  type ImageScheme,
  type ImageSlotDefinition,
  type PromptTemplate,
  type SaveAiActionDefinitionRequest,
  type SaveAiModelRequest,
  type SavePromptTemplateRequest,
  type SaveAiProviderRequest,
  type SaveEnumGroupRequest,
  type SaveEnumItemRequest,
  type SaveFieldDefinitionGroupRequest,
  type SaveFieldDefinitionRequest,
  type SaveFieldOptionRequest,
  type SaveImageSchemeRequest,
  type SaveImageSlotDefinitionRequest,
  type SaveSystemSettingRequest,
  type SystemSetting
} from "../api/configCenter";

const FIELD_TYPES = ["TEXT", "NUMBER", "ENUM", "BOOLEAN", "DATE", "DATETIME", "IMAGE", "MULTI_TEXT"];
const TEMPLATE_TYPES = [
  { label: "字段", value: "field" },
  { label: "内容", value: "content" },
  { label: "图片图位", value: "image_slot" },
  { label: "分析", value: "analysis" }
];
const TARGET_OBJECT_TYPES = [
  { label: "商品字段", value: "product_field" },
  { label: "商品标题", value: "product_title" },
  { label: "商品简介", value: "product_description" },
  { label: "图片图位", value: "image_slot" }
];

const VARIABLE_TYPES = [
  { label: "字符串", value: "string" },
  { label: "数字", value: "number" },
  { label: "布尔", value: "boolean" },
  { label: "枚举", value: "enum" }
];

function generateUuid(): string {
  return "xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx".replace(/[xy]/g, function (c) {
    const r = (Math.random() * 16) | 0,
      v = c == "x" ? r : (r & 0x3) | 0x8;
    return v.toString(16).toUpperCase();
  });
}

const activeTab = ref("enum");
const detailVisible = ref(false);
const detailLoading = ref(false);
const detailTitle = ref("");
const detailText = ref("");
const enumGroupDialogVisible = ref(false);
const enumGroupSubmitting = ref(false);
const enumGroupEditingId = ref<number | null>(null);
const enumItemsDialogVisible = ref(false);
const enumItemDialogVisible = ref(false);
const enumItemSubmitting = ref(false);
const enumItemEditingId = ref<number | null>(null);
const currentEnumGroupId = ref<number | null>(null);
const currentEnumGroupName = ref("");
const aiProviderDialogVisible = ref(false);
const aiProviderSubmitting = ref(false);
const aiProviderEditingId = ref<number | null>(null);
const aiModelDialogVisible = ref(false);
const aiModelSubmitting = ref(false);
const aiModelEditingId = ref<number | null>(null);
const aiActionDialogVisible = ref(false);
const aiActionSubmitting = ref(false);
const aiActionEditingId = ref<number | null>(null);
const fieldGroupDialogVisible = ref(false);
const fieldGroupSubmitting = ref(false);
const fieldGroupEditingId = ref<number | null>(null);
const fieldDefinitionsDialogVisible = ref(false);
const fieldDefinitionDialogVisible = ref(false);
const fieldDefinitionSubmitting = ref(false);
const fieldDefinitionEditingId = ref<number | null>(null);
const currentFieldGroupId = ref<number | null>(null);
const currentFieldGroupName = ref("");
const fieldOptionsDialogVisible = ref(false);
const fieldOptionDialogVisible = ref(false);
const fieldOptionSubmitting = ref(false);
const fieldOptionEditingId = ref<number | null>(null);
const currentFieldDefinitionId = ref<number | null>(null);
const currentFieldDefinitionName = ref("");
const imageSchemeDialogVisible = ref(false);
const imageSchemeSubmitting = ref(false);
const imageSchemeEditingId = ref<number | null>(null);
const imageSlotsDialogVisible = ref(false);
const imageSlotDialogVisible = ref(false);
const imageSlotSubmitting = ref(false);
const imageSlotEditingId = ref<number | null>(null);
const currentImageSchemeId = ref<number | null>(null);
const currentImageSchemeName = ref("");
const promptTemplateDialogVisible = ref(false);
const promptTemplateSubmitting = ref(false);
const promptTemplateEditingId = ref<number | null>(null);
const systemSettingDialogVisible = ref(false);
const systemSettingSubmitting = ref(false);
const systemSettingEditingId = ref<number | null>(null);

const enumGroups = ref<EnumGroup[]>([]);
const aiProviders = ref<AiProvider[]>([]);
const aiModels = ref<AiModel[]>([]);
const aiActions = ref<AiActionDefinition[]>([]);
const fieldGroups = ref<FieldDefinitionGroup[]>([]);
const imageSchemes = ref<ImageScheme[]>([]);
const promptTemplates = ref<PromptTemplate[]>([]);
const systemSettings = ref<SystemSetting[]>([]);

const enumGroupForm = reactive({
  enumGroupCode: generateUuid(),
  enumGroupName: "",
  description: "",
  sortOrder: 0,
  isEnabledBoolean: true
});

const enumItemForm = reactive({
  itemCode: generateUuid(),
  itemName: "",
  itemValue: "",
  sortOrder: 0,
  isEnabledBoolean: true,
  remark: ""
});

const aiProviderForm = reactive({
  providerCode: generateUuid(),
  providerName: "",
  baseUrl: "",
  apiKey: "",
  providerType: "",
  timeoutSeconds: 120,
  isEnabledBoolean: true,
  remark: ""
});
const aiModelForm = reactive({
  providerId: null as number | null,
  modelCode: generateUuid(),
  modelName: "",
  capabilityType: "",
  inputMode: "",
  outputMode: "",
  sortOrder: 0,
  isEnabledBoolean: true,
  remark: ""
});
const aiActionForm = reactive({
  actionCode: generateUuid(),
  actionName: "",
  targetObjectType: "",
  inputScopeJson: "",
  outputTargetType: "",
  defaultPromptTemplateId: null as number | null,
  defaultModelId: null as number | null,
  sortOrder: 0,
  allowMultiCandidateBoolean: true,
  requireManualConfirmBoolean: true,
  isEnabledBoolean: true,
  remark: ""
});

const fieldGroupForm = reactive({
  groupCode: generateUuid(),
  groupName: "",
  sortOrder: 0,
  isEnabledBoolean: true,
  remark: ""
});

const fieldDefinitionForm = reactive({
  fieldCode: generateUuid(),
  fieldName: "",
  fieldType: "",
  sortOrder: 0,
  helpText: "",
  remark: "",
  isRequiredBoolean: false,
  isEnabledBoolean: true,
  allowAiGenerateBoolean: true,
  allowManualEditBoolean: true,
  allowMultipleBoolean: false,
  allowFreeTextBoolean: false,
  useStandardOptionsBoolean: false,
  showInWorkspaceBoolean: true,
  participateInTitleBoolean: false,
  participateInDescriptionBoolean: false,
  participateInImagePromptBoolean: false
});

const fieldOptionForm = reactive({
  optionCode: generateUuid(),
  optionName: "",
  optionNameEn: "",
  optionNameRu: "",
  sortOrder: 0,
  isEnabledBoolean: true,
  isRecommendedForTitleBoolean: false,
  isRecommendedForImageBoolean: false,
  remark: ""
});

const imageSchemeForm = reactive({
  schemeCode: generateUuid(),
  schemeName: "",
  platformCode: "",
  description: "",
  sortOrder: 0,
  isDefaultBoolean: false,
  isEnabledBoolean: true
});

const imageSlotForm = reactive({
  slotCode: generateUuid(),
  slotName: "",
  slotDescription: "",
  sortOrder: 0,
  defaultPromptTemplateId: null as number | null,
  defaultModelId: null as number | null,
  defaultRatio: "",
  isRequiredBoolean: false,
  allowTextToImageBoolean: true,
  allowImageToImageBoolean: true,
  allowMultiReferenceBoolean: true,
  isEnabledBoolean: true
});

const promptTemplateForm = reactive({
  templateCode: generateUuid(),
  templateName: "",
  templateType: "",
  targetObjectType: "",
  description: "",
  variables: reactive([]) as { name: string; type: string; defaultValue: string; description: string }[],
  contentText: "",
  defaultModelId: null as number | null,
  isEnabledBoolean: true,
  currentVersionNo: null as number | null
});

const systemSettingForm = reactive({
  settingGroup: "",
  settingKey: "",
  settingName: "",
  settingValue: "",
  valueType: "string",
  remark: "",
  isEnabledBoolean: true
});

const currentEnumItems = computed(() => {
  if (!currentEnumGroupId.value) {
    return [];
  }
  return enumGroups.value.find((item) => item.id === currentEnumGroupId.value)?.items ?? [];
});

const enumItemsDialogTitle = computed(() => `${currentEnumGroupName.value || "枚举组"} · 枚举项管理`);
const currentFieldDefinitions = computed(() => {
  if (!currentFieldGroupId.value) {
    return [];
  }
  return fieldGroups.value.find((item) => item.id === currentFieldGroupId.value)?.fields ?? [];
});
const fieldDefinitionsDialogTitle = computed(() => `${currentFieldGroupName.value || "字段分组"} · 字段定义管理`);
const currentFieldOptions = computed(() => {
  if (!currentFieldDefinitionId.value) {
    return [];
  }
  return currentFieldDefinitions.value.find((item) => item.id === currentFieldDefinitionId.value)?.options ?? [];
});
const fieldOptionsDialogTitle = computed(() => `${currentFieldDefinitionName.value || "字段"} · 标准选项管理`);
const currentImageSlots = computed(() => {
  if (!currentImageSchemeId.value) {
    return [];
  }
  return imageSchemes.value.find((item) => item.id === currentImageSchemeId.value)?.slots ?? [];
});
const imageSlotsDialogTitle = computed(() => `${currentImageSchemeName.value || "图片方案"} · 图位定义管理`);

function showDetail(title: string, value: unknown) {
  detailTitle.value = title;
  detailText.value = JSON.stringify(value, null, 2);
  detailVisible.value = true;
}

async function openRemoteDetail(title: string, loader: () => Promise<unknown>) {
  try {
    detailTitle.value = title;
    detailText.value = "";
    detailVisible.value = true;
    detailLoading.value = true;
    const value = await loader();
    detailText.value = JSON.stringify(value, null, 2);
  } catch (error) {
    ElMessage.error(`${title}加载失败，请稍后重试`);
    console.error(error);
  } finally {
    detailLoading.value = false;
  }
}

async function loadEnumGroups() {
  const { data } = await fetchEnumGroups();
  enumGroups.value = data.data;
}

async function loadAiConfigs() {
  const [providersRes, modelsRes, actionsRes] = await Promise.all([
    fetchAiProviders(),
    fetchAiModels(),
    fetchAiActions()
  ]);
  aiProviders.value = providersRes.data.data;
  aiModels.value = modelsRes.data.data;
  aiActions.value = actionsRes.data.data;
}

async function loadFieldGroups() {
  const { data } = await fetchFieldDefinitionGroups();
  fieldGroups.value = data.data;
}

async function loadImageSchemesData() {
  const { data } = await fetchImageSchemes();
  imageSchemes.value = data.data;
}

async function loadPromptTemplatesData() {
  const { data } = await fetchPromptTemplates();
  promptTemplates.value = data.data;
}

async function loadSystemSettingsData() {
  const { data } = await fetchSystemSettings();
  systemSettings.value = data.data;
}

function handleEnumGroupDetail(groupId: number) {
  void openRemoteDetail("枚举分组详情", async () => {
    const { data } = await fetchEnumGroupDetail(groupId);
    return data.data;
  });
}

function handleAiProviderDetail(providerId: number) {
  void openRemoteDetail("AI 服务商详情", async () => {
    const { data } = await fetchAiProviderDetail(providerId);
    return data.data;
  });
}

function handleAiModelDetail(modelId: number) {
  void openRemoteDetail("AI 模型详情", async () => {
    const { data } = await fetchAiModelDetail(modelId);
    return data.data;
  });
}

function handleAiActionDetail(actionId: number) {
  void openRemoteDetail("AI 动作定义详情", async () => {
    const { data } = await fetchAiActionDetail(actionId);
    return data.data;
  });
}

function handleFieldGroupDetail(groupId: number) {
  void openRemoteDetail("字段分组详情", async () => {
    const { data } = await fetchFieldDefinitionGroupDetail(groupId);
    return data.data;
  });
}

function handleFieldDetail(fieldId: number) {
  void openRemoteDetail("字段定义详情", async () => {
    const { data } = await fetchFieldDefinitionDetail(fieldId);
    return data.data;
  });
}

function handleFieldOptionDetail(optionId: number) {
  void openRemoteDetail("字段标准选项详情", async () => {
    const { data } = await fetchFieldOptionDetail(optionId);
    return data.data;
  });
}

function handleImageSchemeDetail(schemeId: number) {
  void openRemoteDetail("图片方案详情", async () => {
    const { data } = await fetchImageSchemeDetail(schemeId);
    return data.data;
  });
}

function handleImageSlotDetail(slotId: number) {
  void openRemoteDetail("图位定义详情", async () => {
    const { data } = await fetchImageSlotDefinitionDetail(slotId);
    return data.data;
  });
}

function handlePromptTemplateDetail(templateId: number) {
  void openRemoteDetail("提示词模板详情", async () => {
    const { data } = await fetchPromptTemplateDetail(templateId);
    return data.data;
  });
}

function handleSystemSettingDetail(settingId: number) {
  void openRemoteDetail("系统参数详情", async () => {
    const { data } = await fetchSystemSettingDetail(settingId);
    return data.data;
  });
}

function resetEnumGroupForm() {
  enumGroupForm.enumGroupCode = generateUuid();
  enumGroupForm.enumGroupName = "";
  enumGroupForm.description = "";
  enumGroupForm.sortOrder = 0;
  enumGroupForm.isEnabledBoolean = true;
}

function openEnumGroupDialog(row?: EnumGroup) {
  enumGroupEditingId.value = row?.id ?? null;
  resetEnumGroupForm();
  if (row) {
    enumGroupForm.enumGroupCode = row.groupCode;
    enumGroupForm.enumGroupName = row.groupName;
    enumGroupForm.description = row.description ?? "";
    enumGroupForm.sortOrder = row.sortOrder ?? 0;
    enumGroupForm.isEnabledBoolean = row.isEnabled === 1;
  }
  enumGroupDialogVisible.value = true;
}

async function submitEnumGroup() {
  if (!enumGroupForm.enumGroupCode.trim() || !enumGroupForm.enumGroupName.trim()) {
    ElMessage.warning("请先填写完整的枚举组编码和名称");
    return;
  }
  const payload: SaveEnumGroupRequest = {
    enumGroupCode: enumGroupForm.enumGroupCode.trim(),
    enumGroupName: enumGroupForm.enumGroupName.trim(),
    description: enumGroupForm.description.trim(),
    sortOrder: enumGroupForm.sortOrder ?? 0,
    isEnabled: enumGroupForm.isEnabledBoolean ? 1 : 0
  };
  try {
    enumGroupSubmitting.value = true;
    if (enumGroupEditingId.value) {
      await updateEnumGroup(enumGroupEditingId.value, payload);
      ElMessage.success("枚举组已更新");
    } else {
      await createEnumGroup(payload);
      ElMessage.success("枚举组已创建");
    }
    enumGroupDialogVisible.value = false;
    await loadEnumGroups();
  } catch (error) {
    ElMessage.error("保存枚举组失败");
    console.error(error);
  } finally {
    enumGroupSubmitting.value = false;
  }
}

async function handleDeleteEnumGroup(groupId: number) {
  try {
    await ElMessageBox.confirm("删除后不可恢复，确认删除这个枚举组吗？", "删除枚举组", {
      type: "warning"
    });
    await deleteEnumGroup(groupId);
    ElMessage.success("枚举组已删除");
    await loadEnumGroups();
  } catch (error) {
    if (error !== "cancel" && error !== "close") {
      ElMessage.error("删除枚举组失败");
      console.error(error);
    }
  }
}

function resetEnumItemForm() {
  enumItemForm.itemCode = generateUuid();
  enumItemForm.itemName = "";
  enumItemForm.itemValue = "";
  enumItemForm.sortOrder = 0;
  enumItemForm.isEnabledBoolean = true;
  enumItemForm.remark = "";
}

function openEnumItemsDialog(row: EnumGroup) {
  currentEnumGroupId.value = row.id;
  currentEnumGroupName.value = row.groupName;
  enumItemsDialogVisible.value = true;
}

function openEnumItemDialog(row?: EnumItem) {
  enumItemEditingId.value = row?.id ?? null;
  resetEnumItemForm();
  if (row) {
    enumItemForm.itemCode = row.itemCode;
    enumItemForm.itemName = row.itemName;
    enumItemForm.itemValue = row.itemValue;
    enumItemForm.sortOrder = row.sortOrder ?? 0;
    enumItemForm.isEnabledBoolean = row.isEnabled === 1;
  }
  enumItemDialogVisible.value = true;
}

async function submitEnumItem() {
  if (!currentEnumGroupId.value) {
    ElMessage.warning("请先选择枚举组");
    return;
  }
  if (!enumItemForm.itemCode.trim() || !enumItemForm.itemName.trim() || !enumItemForm.itemValue.trim()) {
    ElMessage.warning("请先填写完整的枚举项编码、名称和值");
    return;
  }
  const payload: SaveEnumItemRequest = {
    enumGroupId: currentEnumGroupId.value,
    itemCode: enumItemForm.itemCode.trim(),
    itemName: enumItemForm.itemName.trim(),
    itemValue: enumItemForm.itemValue.trim(),
    sortOrder: enumItemForm.sortOrder ?? 0,
    isEnabled: enumItemForm.isEnabledBoolean ? 1 : 0,
    remark: enumItemForm.remark.trim()
  };
  try {
    enumItemSubmitting.value = true;
    if (enumItemEditingId.value) {
      await updateEnumItem(enumItemEditingId.value, payload);
      ElMessage.success("枚举项已更新");
    } else {
      await createEnumItem(payload);
      ElMessage.success("枚举项已创建");
    }
    enumItemDialogVisible.value = false;
    await loadEnumGroups();
  } catch (error) {
    ElMessage.error("保存枚举项失败");
    console.error(error);
  } finally {
    enumItemSubmitting.value = false;
  }
}

async function handleDeleteEnumItem(itemId: number) {
  try {
    await ElMessageBox.confirm("删除后不可恢复，确认删除这个枚举项吗？", "删除枚举项", {
      type: "warning"
    });
    await deleteEnumItem(itemId);
    ElMessage.success("枚举项已删除");
    await loadEnumGroups();
  } catch (error) {
    if (error !== "cancel" && error !== "close") {
      ElMessage.error("删除枚举项失败");
      console.error(error);
    }
  }
}

function resetAiProviderForm() {
  aiProviderForm.providerCode = generateUuid();
  aiProviderForm.providerName = "";
  aiProviderForm.baseUrl = "";
  aiProviderForm.apiKey = "";
  aiProviderForm.providerType = "";
  aiProviderForm.timeoutSeconds = 120;
  aiProviderForm.isEnabledBoolean = true;
  aiProviderForm.remark = "";
}

function resetAiModelForm() {
  aiModelForm.providerId = null;
  aiModelForm.modelCode = generateUuid();
  aiModelForm.modelName = "";
  aiModelForm.capabilityType = "";
  aiModelForm.inputMode = "";
  aiModelForm.outputMode = "";
  aiModelForm.sortOrder = 0;
  aiModelForm.isEnabledBoolean = true;
  aiModelForm.remark = "";
}

function resetAiActionForm() {
  aiActionForm.actionCode = generateUuid();
  aiActionForm.actionName = "";
  aiActionForm.targetObjectType = "";
  aiActionForm.inputScopeJson = "";
  aiActionForm.outputTargetType = "";
  aiActionForm.defaultPromptTemplateId = null;
  aiActionForm.defaultModelId = null;
  aiActionForm.sortOrder = 0;
  aiActionForm.allowMultiCandidateBoolean = true;
  aiActionForm.requireManualConfirmBoolean = true;
  aiActionForm.isEnabledBoolean = true;
  aiActionForm.remark = "";
}

function resetFieldGroupForm() {
  fieldGroupForm.groupCode = generateUuid();
  fieldGroupForm.groupName = "";
  fieldGroupForm.sortOrder = 0;
  fieldGroupForm.isEnabledBoolean = true;
  fieldGroupForm.remark = "";
}

function openFieldGroupDialog(row?: FieldDefinitionGroup) {
  fieldGroupEditingId.value = row?.id ?? null;
  resetFieldGroupForm();
  if (row) {
    fieldGroupForm.groupCode = row.groupCode;
    fieldGroupForm.groupName = row.groupName;
    fieldGroupForm.sortOrder = row.sortOrder ?? 0;
    fieldGroupForm.isEnabledBoolean = row.isEnabled === 1;
    fieldGroupForm.remark = row.remark ?? "";
  }
  fieldGroupDialogVisible.value = true;
}

async function submitFieldGroup() {
  if (!fieldGroupForm.groupCode.trim() || !fieldGroupForm.groupName.trim()) {
    ElMessage.warning("请先填写完整的字段分组编码和名称");
    return;
  }
  const payload: SaveFieldDefinitionGroupRequest = {
    groupCode: fieldGroupForm.groupCode.trim(),
    groupName: fieldGroupForm.groupName.trim(),
    sortOrder: fieldGroupForm.sortOrder ?? 0,
    isEnabled: fieldGroupForm.isEnabledBoolean ? 1 : 0,
    remark: fieldGroupForm.remark.trim()
  };
  try {
    fieldGroupSubmitting.value = true;
    if (fieldGroupEditingId.value) {
      await updateFieldDefinitionGroup(fieldGroupEditingId.value, payload);
      ElMessage.success("字段分组已更新");
    } else {
      await createFieldDefinitionGroup(payload);
      ElMessage.success("字段分组已创建");
    }
    fieldGroupDialogVisible.value = false;
    await loadFieldGroups();
  } catch (error) {
    ElMessage.error("保存字段分组失败");
    console.error(error);
  } finally {
    fieldGroupSubmitting.value = false;
  }
}

async function handleDeleteFieldGroup(groupId: number) {
  try {
    await ElMessageBox.confirm("删除后不可恢复，确认删除这个字段分组吗？", "删除字段分组", {
      type: "warning"
    });
    await deleteFieldDefinitionGroup(groupId);
    ElMessage.success("字段分组已删除");
    await loadFieldGroups();
  } catch (error) {
    if (error !== "cancel" && error !== "close") {
      ElMessage.error("删除字段分组失败");
      console.error(error);
    }
  }
}

function openFieldDefinitionsDialog(row: FieldDefinitionGroup) {
  currentFieldGroupId.value = row.id;
  currentFieldGroupName.value = row.groupName;
  fieldDefinitionsDialogVisible.value = true;
}

function resetFieldDefinitionForm() {
  fieldDefinitionForm.fieldCode = generateUuid();
  fieldDefinitionForm.fieldName = "";
  fieldDefinitionForm.fieldType = "";
  fieldDefinitionForm.sortOrder = 0;
  fieldDefinitionForm.helpText = "";
  fieldDefinitionForm.remark = "";
  fieldDefinitionForm.isRequiredBoolean = false;
  fieldDefinitionForm.isEnabledBoolean = true;
  fieldDefinitionForm.allowAiGenerateBoolean = true;
  fieldDefinitionForm.allowManualEditBoolean = true;
  fieldDefinitionForm.allowMultipleBoolean = false;
  fieldDefinitionForm.allowFreeTextBoolean = false;
  fieldDefinitionForm.useStandardOptionsBoolean = false;
  fieldDefinitionForm.showInWorkspaceBoolean = true;
  fieldDefinitionForm.participateInTitleBoolean = false;
  fieldDefinitionForm.participateInDescriptionBoolean = false;
  fieldDefinitionForm.participateInImagePromptBoolean = false
}

function openFieldDefinitionDialog(row?: FieldDefinition) {
  fieldDefinitionEditingId.value = row?.id ?? null;
  resetFieldDefinitionForm();
  if (row) {
    fieldDefinitionForm.fieldCode = row.fieldCode;
    fieldDefinitionForm.fieldName = row.fieldName;
    fieldDefinitionForm.fieldType = row.fieldType;
    fieldDefinitionForm.sortOrder = row.sortOrder ?? 0;
    fieldDefinitionForm.helpText = row.helpText ?? "";
    fieldDefinitionForm.remark = row.remark ?? "";
    fieldDefinitionForm.isRequiredBoolean = row.isRequired === 1;
    fieldDefinitionForm.isEnabledBoolean = row.isEnabled === 1;
    fieldDefinitionForm.allowAiGenerateBoolean = row.allowAiGenerate === 1;
    fieldDefinitionForm.allowManualEditBoolean = row.allowManualEdit === 1;
    fieldDefinitionForm.allowMultipleBoolean = row.allowMultiple === 1;
    fieldDefinitionForm.allowFreeTextBoolean = row.allowFreeText === 1;
    fieldDefinitionForm.useStandardOptionsBoolean = row.useStandardOptions === 1;
    fieldDefinitionForm.showInWorkspaceBoolean = row.showInWorkspace === 1;
    fieldDefinitionForm.participateInTitleBoolean = row.participateInTitle === 1;
    fieldDefinitionForm.participateInDescriptionBoolean = row.participateInDescription === 1;
    fieldDefinitionForm.participateInImagePromptBoolean = row.participateInImagePrompt === 1;
  }
  fieldDefinitionDialogVisible.value = true;
}

async function submitFieldDefinition() {
  if (!currentFieldGroupId.value) {
    ElMessage.warning("请先选择字段分组");
    return;
  }
  if (!fieldDefinitionForm.fieldCode.trim() || !fieldDefinitionForm.fieldName.trim() || !fieldDefinitionForm.fieldType.trim()) {
    ElMessage.warning("请先填写完整的字段编码、名称和类型");
    return;
  }
  const payload: SaveFieldDefinitionRequest = {
    groupId: currentFieldGroupId.value,
    fieldCode: fieldDefinitionForm.fieldCode.trim(),
    fieldName: fieldDefinitionForm.fieldName.trim(),
    fieldType: fieldDefinitionForm.fieldType.trim(),
    isRequired: fieldDefinitionForm.isRequiredBoolean ? 1 : 0,
    isEnabled: fieldDefinitionForm.isEnabledBoolean ? 1 : 0,
    allowAiGenerate: fieldDefinitionForm.allowAiGenerateBoolean ? 1 : 0,
    allowManualEdit: fieldDefinitionForm.allowManualEditBoolean ? 1 : 0,
    allowMultiple: fieldDefinitionForm.allowMultipleBoolean ? 1 : 0,
    allowFreeText: fieldDefinitionForm.allowFreeTextBoolean ? 1 : 0,
    useStandardOptions: fieldDefinitionForm.useStandardOptionsBoolean ? 1 : 0,
    showInWorkspace: fieldDefinitionForm.showInWorkspaceBoolean ? 1 : 0,
    participateInTitle: fieldDefinitionForm.participateInTitleBoolean ? 1 : 0,
    participateInDescription: fieldDefinitionForm.participateInDescriptionBoolean ? 1 : 0,
    participateInImagePrompt: fieldDefinitionForm.participateInImagePromptBoolean ? 1 : 0,
    sortOrder: fieldDefinitionForm.sortOrder ?? 0,
    helpText: fieldDefinitionForm.helpText.trim(),
    remark: fieldDefinitionForm.remark.trim()
  };
  try {
    fieldDefinitionSubmitting.value = true;
    if (fieldDefinitionEditingId.value) {
      await updateFieldDefinition(fieldDefinitionEditingId.value, payload);
      ElMessage.success("字段定义已更新");
    } else {
      await createFieldDefinition(payload);
      ElMessage.success("字段定义已创建");
    }
    fieldDefinitionDialogVisible.value = false;
    await loadFieldGroups();
  } catch (error) {
    ElMessage.error("保存字段定义失败");
    console.error(error);
  } finally {
    fieldDefinitionSubmitting.value = false;
  }
}

async function handleDeleteFieldDefinition(fieldId: number) {
  try {
    await ElMessageBox.confirm("删除后不可恢复，确认删除这个字段定义吗？", "删除字段定义", {
      type: "warning"
    });
    await deleteFieldDefinition(fieldId);
    ElMessage.success("字段定义已删除");
    await loadFieldGroups();
  } catch (error) {
    if (error !== "cancel" && error !== "close") {
      ElMessage.error("删除字段定义失败");
      console.error(error);
    }
  }
}

function openFieldOptionsDialog(row: FieldDefinition) {
  currentFieldDefinitionId.value = row.id;
  currentFieldDefinitionName.value = row.fieldName;
  fieldOptionsDialogVisible.value = true;
}

function resetFieldOptionForm() {
  fieldOptionForm.optionCode = generateUuid();
  fieldOptionForm.optionName = "";
  fieldOptionForm.optionNameEn = "";
  fieldOptionForm.optionNameRu = "";
  fieldOptionForm.sortOrder = 0;
  fieldOptionForm.isEnabledBoolean = true;
  fieldOptionForm.isRecommendedForTitleBoolean = false;
  fieldOptionForm.isRecommendedForImageBoolean = false;
  fieldOptionForm.remark = "";
}

function resetImageSchemeForm() {
  imageSchemeForm.schemeCode = generateUuid();
  imageSchemeForm.schemeName = "";
  imageSchemeForm.platformCode = "";
  imageSchemeForm.description = "";
  imageSchemeForm.sortOrder = 0;
  imageSchemeForm.isDefaultBoolean = false;
  imageSchemeForm.isEnabledBoolean = true;
}

function openImageSchemeDialog(row?: ImageScheme) {
  imageSchemeEditingId.value = row?.id ?? null;
  resetImageSchemeForm();
  if (row) {
    imageSchemeForm.schemeCode = row.schemeCode;
    imageSchemeForm.schemeName = row.schemeName;
    imageSchemeForm.platformCode = row.platformCode ?? "";
    imageSchemeForm.description = row.description ?? "";
    imageSchemeForm.sortOrder = row.sortOrder ?? 0;
    imageSchemeForm.isDefaultBoolean = row.isDefault === 1;
    imageSchemeForm.isEnabledBoolean = row.isEnabled === 1;
  }
  imageSchemeDialogVisible.value = true;
}

async function submitImageScheme() {
  if (!imageSchemeForm.schemeCode.trim() || !imageSchemeForm.schemeName.trim()) {
    ElMessage.warning("请先填写完整的图片方案编码和名称");
    return;
  }
  const payload: SaveImageSchemeRequest = {
    schemeCode: imageSchemeForm.schemeCode.trim(),
    schemeName: imageSchemeForm.schemeName.trim(),
    platformCode: imageSchemeForm.platformCode.trim(),
    description: imageSchemeForm.description.trim(),
    isDefault: imageSchemeForm.isDefaultBoolean ? 1 : 0,
    isEnabled: imageSchemeForm.isEnabledBoolean ? 1 : 0,
    sortOrder: imageSchemeForm.sortOrder ?? 0
  };
  try {
    imageSchemeSubmitting.value = true;
    if (imageSchemeEditingId.value) {
      await updateImageScheme(imageSchemeEditingId.value, payload);
      ElMessage.success("图片方案已更新");
    } else {
      await createImageScheme(payload);
      ElMessage.success("图片方案已创建");
    }
    imageSchemeDialogVisible.value = false;
    await loadImageSchemesData();
  } catch (error) {
    ElMessage.error("保存图片方案失败");
    console.error(error);
  } finally {
    imageSchemeSubmitting.value = false;
  }
}

async function handleDeleteImageScheme(schemeId: number) {
  try {
    await ElMessageBox.confirm("删除后不可恢复，确认删除这个图片方案吗？", "删除图片方案", {
      type: "warning"
    });
    await deleteImageScheme(schemeId);
    ElMessage.success("图片方案已删除");
    await loadImageSchemesData();
  } catch (error) {
    if (error !== "cancel" && error !== "close") {
      ElMessage.error("删除图片方案失败");
      console.error(error);
    }
  }
}

function openImageSlotsDialog(row: ImageScheme) {
  currentImageSchemeId.value = row.id;
  currentImageSchemeName.value = row.schemeName;
  imageSlotsDialogVisible.value = true;
}

function resetImageSlotForm() {
  imageSlotForm.slotCode = generateUuid();
  imageSlotForm.slotName = "";
  imageSlotForm.slotDescription = "";
  imageSlotForm.sortOrder = 0;
  imageSlotForm.defaultPromptTemplateId = null;
  imageSlotForm.defaultModelId = null;
  imageSlotForm.defaultRatio = "";
  imageSlotForm.isRequiredBoolean = false;
  imageSlotForm.allowTextToImageBoolean = true;
  imageSlotForm.allowImageToImageBoolean = true;
  imageSlotForm.allowMultiReferenceBoolean = true;
  imageSlotForm.isEnabledBoolean = true;
}

function resetPromptTemplateForm() {
  promptTemplateForm.templateCode = generateUuid();
  promptTemplateForm.templateName = "";
  promptTemplateForm.templateType = "";
  promptTemplateForm.targetObjectType = "";
  promptTemplateForm.description = "";
  promptTemplateForm.variables = [];
  promptTemplateForm.contentText = "";
  promptTemplateForm.defaultModelId = null;
  promptTemplateForm.isEnabledBoolean = true;
  promptTemplateForm.currentVersionNo = null;
}

function resetSystemSettingForm() {
  systemSettingForm.settingGroup = "";
  systemSettingForm.settingKey = "";
  systemSettingForm.settingName = "";
  systemSettingForm.settingValue = "";
  systemSettingForm.valueType = "string";
  systemSettingForm.remark = "";
  systemSettingForm.isEnabledBoolean = true;
}

function openPromptTemplateDialog(row?: PromptTemplate) {
  promptTemplateEditingId.value = row?.id ?? null;
  resetPromptTemplateForm();
  if (row) {
    promptTemplateForm.templateCode = row.templateCode;
    promptTemplateForm.templateName = row.templateName;
    promptTemplateForm.templateType = row.templateType;
    promptTemplateForm.targetObjectType = row.targetObjectType;
    promptTemplateForm.description = row.description ?? "";
    try {
      const parsedVariables = row.currentVersion?.variablesJson ? JSON.parse(row.currentVersion.variablesJson) : [];
      promptTemplateForm.variables = Array.isArray(parsedVariables) ? parsedVariables : [];
    } catch (e) {
      console.error("Failed to parse variablesJson", e);
      promptTemplateForm.variables = [];
    }
    if (promptTemplateForm.variables.length === 0) {
      promptTemplateForm.variables.push({ name: "", type: "string", defaultValue: "", description: "" });
    }
    promptTemplateForm.contentText = row.currentVersion?.contentText ?? "";
    promptTemplateForm.defaultModelId = row.currentVersion?.defaultModelId ?? null;
    promptTemplateForm.isEnabledBoolean = row.isEnabled === 1;
    promptTemplateForm.currentVersionNo = row.currentVersion?.versionNo ?? null;
  } else {
    // 新增时自动带一个空的变量项
    promptTemplateForm.variables.push({ name: "", type: "string", defaultValue: "", description: "" });
  }
  promptTemplateDialogVisible.value = true;
}

function openSystemSettingDialog(row?: SystemSetting) {
  systemSettingEditingId.value = row?.id ?? null;
  resetSystemSettingForm();
  if (row) {
    systemSettingForm.settingGroup = row.settingGroup;
    systemSettingForm.settingKey = row.settingKey;
    systemSettingForm.settingName = row.settingName;
    systemSettingForm.settingValue = row.settingValue;
    systemSettingForm.valueType = row.valueType ?? "string";
    systemSettingForm.remark = row.remark ?? "";
    systemSettingForm.isEnabledBoolean = row.isEnabled === 1;
  }
  systemSettingDialogVisible.value = true;
}

function addVariable() {
  promptTemplateForm.variables.push({ name: "", type: "string", defaultValue: "", description: "" });
}

function removeVariable(index: number) {
  promptTemplateForm.variables.splice(index, 1);
}

async function submitPromptTemplate() {
  if (
    !promptTemplateForm.templateCode.trim()
    || !promptTemplateForm.templateName.trim()
    || !promptTemplateForm.templateType.trim()
    || !promptTemplateForm.targetObjectType.trim()
    || !promptTemplateForm.contentText.trim()
  ) {
    ElMessage.warning("请先填写完整的模板编码、名称、类型、作用对象和模板正文");
    return;
  }
  const payload: SavePromptTemplateRequest = {
    templateCode: promptTemplateForm.templateCode.trim(),
    templateName: promptTemplateForm.templateName.trim(),
    templateType: promptTemplateForm.templateType.trim(),
    targetObjectType: promptTemplateForm.targetObjectType.trim(),
    description: promptTemplateForm.description.trim(),
    isEnabled: promptTemplateForm.isEnabledBoolean ? 1 : 0,
    contentText: promptTemplateForm.contentText,
    variablesJson: JSON.stringify(promptTemplateForm.variables.filter(v => v.name.trim() !== "")),
    defaultModelId: promptTemplateForm.defaultModelId
  };
  try {
    promptTemplateSubmitting.value = true;
    if (promptTemplateEditingId.value) {
      await updatePromptTemplate(promptTemplateEditingId.value, payload);
      ElMessage.success("提示词模板已更新");
    } else {
      await createPromptTemplate(payload);
      ElMessage.success("提示词模板已创建");
    }
    promptTemplateDialogVisible.value = false;
    await loadPromptTemplatesData();
  } catch (error) {
    ElMessage.error("保存提示词模板失败");
    console.error(error);
  } finally {
    promptTemplateSubmitting.value = false;
  }
}

async function submitSystemSetting() {
  if (
    !systemSettingForm.settingGroup.trim()
    || !systemSettingForm.settingKey.trim()
    || !systemSettingForm.settingName.trim()
    || !systemSettingForm.settingValue.trim()
  ) {
    ElMessage.warning("请先填写完整的参数分组、参数键、参数名称和参数值");
    return;
  }
  const payload: SaveSystemSettingRequest = {
    settingGroup: systemSettingForm.settingGroup.trim(),
    settingKey: systemSettingForm.settingKey.trim(),
    settingName: systemSettingForm.settingName.trim(),
    settingValue: systemSettingForm.settingValue,
    valueType: systemSettingForm.valueType.trim() || "string",
    isEnabled: systemSettingForm.isEnabledBoolean ? 1 : 0,
    remark: systemSettingForm.remark.trim()
  };
  try {
    systemSettingSubmitting.value = true;
    if (systemSettingEditingId.value) {
      await updateSystemSetting(systemSettingEditingId.value, payload);
      ElMessage.success("系统参数已更新");
    } else {
      await createSystemSetting(payload);
      ElMessage.success("系统参数已创建");
    }
    systemSettingDialogVisible.value = false;
    await loadSystemSettingsData();
  } catch (error) {
    ElMessage.error("保存系统参数失败");
    console.error(error);
  } finally {
    systemSettingSubmitting.value = false;
  }
}

async function handleDeletePromptTemplate(templateId: number) {
  try {
    await ElMessageBox.confirm("删除后不可恢复，确认删除这个提示词模板吗？", "删除提示词模板", {
      type: "warning"
    });
    await deletePromptTemplate(templateId);
    ElMessage.success("提示词模板已删除");
    await loadPromptTemplatesData();
  } catch (error) {
    if (error !== "cancel" && error !== "close") {
      ElMessage.error("删除提示词模板失败");
      console.error(error);
    }
  }
}

async function handleDeleteSystemSetting(settingId: number) {
  try {
    await ElMessageBox.confirm("删除后不可恢复，确认删除这个系统参数吗？", "删除系统参数", {
      type: "warning"
    });
    await deleteSystemSetting(settingId);
    ElMessage.success("系统参数已删除");
    await loadSystemSettingsData();
  } catch (error) {
    if (error !== "cancel" && error !== "close") {
      ElMessage.error("删除系统参数失败");
      console.error(error);
    }
  }
}

function openImageSlotDialog(row?: ImageSlotDefinition) {
  imageSlotEditingId.value = row?.id ?? null;
  resetImageSlotForm();
  if (row) {
    imageSlotForm.slotCode = row.slotCode;
    imageSlotForm.slotName = row.slotName;
    imageSlotForm.slotDescription = row.slotDescription ?? "";
    imageSlotForm.sortOrder = row.sortOrder ?? 0;
    imageSlotForm.defaultPromptTemplateId = row.defaultPromptTemplateId ?? null;
    imageSlotForm.defaultModelId = row.defaultModelId ?? null;
    imageSlotForm.defaultRatio = row.defaultRatio ?? "";
    imageSlotForm.isRequiredBoolean = row.isRequired === 1;
    imageSlotForm.allowTextToImageBoolean = row.allowTextToImage === 1;
    imageSlotForm.allowImageToImageBoolean = row.allowImageToImage === 1;
    imageSlotForm.allowMultiReferenceBoolean = row.allowMultiReference === 1;
    imageSlotForm.isEnabledBoolean = row.isEnabled === 1;
  }
  imageSlotDialogVisible.value = true;
}

async function submitImageSlot() {
  if (!currentImageSchemeId.value) {
    ElMessage.warning("请先选择图片方案");
    return;
  }
  if (!imageSlotForm.slotCode.trim() || !imageSlotForm.slotName.trim()) {
    ElMessage.warning("请先填写完整的图位编码和名称");
    return;
  }
  const payload: SaveImageSlotDefinitionRequest = {
    schemeId: currentImageSchemeId.value,
    slotCode: imageSlotForm.slotCode.trim(),
    slotName: imageSlotForm.slotName.trim(),
    slotDescription: imageSlotForm.slotDescription.trim(),
    sortOrder: imageSlotForm.sortOrder ?? 0,
    isRequired: imageSlotForm.isRequiredBoolean ? 1 : 0,
    allowTextToImage: imageSlotForm.allowTextToImageBoolean ? 1 : 0,
    allowImageToImage: imageSlotForm.allowImageToImageBoolean ? 1 : 0,
    allowMultiReference: imageSlotForm.allowMultiReferenceBoolean ? 1 : 0,
    defaultPromptTemplateId: imageSlotForm.defaultPromptTemplateId,
    defaultModelId: imageSlotForm.defaultModelId,
    defaultRatio: imageSlotForm.defaultRatio.trim(),
    isEnabled: imageSlotForm.isEnabledBoolean ? 1 : 0
  };
  try {
    imageSlotSubmitting.value = true;
    if (imageSlotEditingId.value) {
      await updateImageSlotDefinition(imageSlotEditingId.value, payload);
      ElMessage.success("图位定义已更新");
    } else {
      await createImageSlotDefinition(payload);
      ElMessage.success("图位定义已创建");
    }
    imageSlotDialogVisible.value = false;
    await loadImageSchemesData();
  } catch (error) {
    ElMessage.error("保存图位定义失败");
    console.error(error);
  } finally {
    imageSlotSubmitting.value = false;
  }
}

async function handleDeleteImageSlot(slotId: number) {
  try {
    await ElMessageBox.confirm("删除后不可恢复，确认删除这个图位定义吗？", "删除图位定义", {
      type: "warning"
    });
    await deleteImageSlotDefinition(slotId);
    ElMessage.success("图位定义已删除");
    await loadImageSchemesData();
  } catch (error) {
    if (error !== "cancel" && error !== "close") {
      ElMessage.error("删除图位定义失败");
      console.error(error);
    }
  }
}

function openFieldOptionDialog(row?: FieldOption) {
  fieldOptionEditingId.value = row?.id ?? null;
  resetFieldOptionForm();
  if (row) {
    fieldOptionForm.optionCode = row.optionCode;
    fieldOptionForm.optionName = row.optionName;
    fieldOptionForm.optionNameEn = row.optionNameEn ?? "";
    fieldOptionForm.optionNameRu = row.optionNameRu ?? "";
    fieldOptionForm.sortOrder = row.sortOrder ?? 0;
    fieldOptionForm.isEnabledBoolean = row.isEnabled === 1;
    fieldOptionForm.isRecommendedForTitleBoolean = row.isRecommendedForTitle === 1;
    fieldOptionForm.isRecommendedForImageBoolean = row.isRecommendedForImage === 1;
    fieldOptionForm.remark = row.remark ?? "";
  }
  fieldOptionDialogVisible.value = true;
}

async function submitFieldOption() {
  if (!currentFieldDefinitionId.value) {
    ElMessage.warning("请先选择字段定义");
    return;
  }
  if (!fieldOptionForm.optionCode.trim() || !fieldOptionForm.optionName.trim()) {
    ElMessage.warning("请先填写完整的选项编码和中文名称");
    return;
  }
  const payload: SaveFieldOptionRequest = {
    fieldDefinitionId: currentFieldDefinitionId.value,
    optionCode: fieldOptionForm.optionCode.trim(),
    optionName: fieldOptionForm.optionName.trim(),
    optionNameEn: fieldOptionForm.optionNameEn.trim(),
    optionNameRu: fieldOptionForm.optionNameRu.trim(),
    sortOrder: fieldOptionForm.sortOrder ?? 0,
    isEnabled: fieldOptionForm.isEnabledBoolean ? 1 : 0,
    isRecommendedForTitle: fieldOptionForm.isRecommendedForTitleBoolean ? 1 : 0,
    isRecommendedForImage: fieldOptionForm.isRecommendedForImageBoolean ? 1 : 0,
    remark: fieldOptionForm.remark.trim()
  };
  try {
    fieldOptionSubmitting.value = true;
    if (fieldOptionEditingId.value) {
      await updateFieldOption(fieldOptionEditingId.value, payload);
      ElMessage.success("标准选项已更新");
    } else {
      await createFieldOption(payload);
      ElMessage.success("标准选项已创建");
    }
    fieldOptionDialogVisible.value = false;
    await loadFieldGroups();
  } catch (error) {
    ElMessage.error("保存标准选项失败");
    console.error(error);
  } finally {
    fieldOptionSubmitting.value = false;
  }
}

async function handleDeleteFieldOption(optionId: number) {
  try {
    await ElMessageBox.confirm("删除后不可恢复，确认删除这个标准选项吗？", "删除标准选项", {
      type: "warning"
    });
    await deleteFieldOption(optionId);
    ElMessage.success("标准选项已删除");
    await loadFieldGroups();
  } catch (error) {
    if (error !== "cancel" && error !== "close") {
      ElMessage.error("删除标准选项失败");
      console.error(error);
    }
  }
}

function openAiProviderDialog(row?: AiProvider) {
  aiProviderEditingId.value = row?.id ?? null;
  resetAiProviderForm();
  if (row) {
    aiProviderForm.providerCode = row.providerCode;
    aiProviderForm.providerName = row.providerName;
    aiProviderForm.baseUrl = row.baseUrl;
    aiProviderForm.apiKey = row.apiKey ?? "";
    aiProviderForm.providerType = row.providerType ?? "";
    aiProviderForm.timeoutSeconds = row.timeoutSeconds ?? 120;
    aiProviderForm.isEnabledBoolean = row.isEnabled === 1;
    aiProviderForm.remark = row.remark ?? "";
  }
  aiProviderDialogVisible.value = true;
}

function openAiModelDialog(row?: AiModel) {
  aiModelEditingId.value = row?.id ?? null;
  resetAiModelForm();
  if (row) {
    aiModelForm.providerId = row.providerId;
    aiModelForm.modelCode = row.modelCode;
    aiModelForm.modelName = row.modelName;
    aiModelForm.capabilityType = row.capabilityType || row.modelType || "";
    aiModelForm.inputMode = row.inputMode || "";
    aiModelForm.outputMode = row.outputMode || "";
    aiModelForm.sortOrder = row.sortOrder ?? 0;
    aiModelForm.isEnabledBoolean = row.isEnabled === 1;
    aiModelForm.remark = row.remark ?? "";
  }
  aiModelDialogVisible.value = true;
}

function openAiActionDialog(row?: AiActionDefinition) {
  aiActionEditingId.value = row?.id ?? null;
  resetAiActionForm();
  if (row) {
    aiActionForm.actionCode = row.actionCode;
    aiActionForm.actionName = row.actionName;
    aiActionForm.targetObjectType = row.targetObjectType;
    aiActionForm.inputScopeJson = row.inputScopeJson ?? "";
    aiActionForm.outputTargetType = row.outputTargetType;
    aiActionForm.defaultPromptTemplateId = row.defaultPromptTemplateId ?? null;
    aiActionForm.defaultModelId = row.defaultModelId ?? null;
    aiActionForm.sortOrder = row.sortOrder ?? 0;
    aiActionForm.allowMultiCandidateBoolean = row.allowMultiCandidate === 1;
    aiActionForm.requireManualConfirmBoolean = row.requireManualConfirm === 1;
    aiActionForm.isEnabledBoolean = row.isEnabled === 1;
    aiActionForm.remark = row.remark ?? "";
  }
  aiActionDialogVisible.value = true;
}

async function submitAiProvider() {
  if (!aiProviderForm.providerCode.trim() || !aiProviderForm.providerName.trim() || !aiProviderForm.baseUrl.trim()) {
    ElMessage.warning("请先填写完整的服务商编码、名称和接口地址");
    return;
  }
  const payload: SaveAiProviderRequest = {
    providerCode: aiProviderForm.providerCode.trim(),
    providerName: aiProviderForm.providerName.trim(),
    baseUrl: aiProviderForm.baseUrl.trim(),
    apiKey: aiProviderForm.apiKey.trim(),
    providerType: aiProviderForm.providerType.trim(),
    timeoutSeconds: aiProviderForm.timeoutSeconds ?? 120,
    isEnabled: aiProviderForm.isEnabledBoolean ? 1 : 0,
    remark: aiProviderForm.remark.trim()
  };
  try {
    aiProviderSubmitting.value = true;
    if (aiProviderEditingId.value) {
      await updateAiProvider(aiProviderEditingId.value, payload);
      ElMessage.success("AI 服务商已更新");
    } else {
      await createAiProvider(payload);
      ElMessage.success("AI 服务商已创建");
    }
    aiProviderDialogVisible.value = false;
    await loadAiConfigs();
  } catch (error) {
    ElMessage.error("保存 AI 服务商失败");
    console.error(error);
  } finally {
    aiProviderSubmitting.value = false;
  }
}

async function submitAiModel() {
  if (!aiModelForm.providerId || !aiModelForm.modelCode.trim() || !aiModelForm.modelName.trim() || !aiModelForm.capabilityType.trim()) {
    ElMessage.warning("请先填写完整的服务商、模型编码、模型名称和能力类型");
    return;
  }
  const payload: SaveAiModelRequest = {
    providerId: aiModelForm.providerId,
    modelCode: aiModelForm.modelCode.trim(),
    modelName: aiModelForm.modelName.trim(),
    capabilityType: aiModelForm.capabilityType.trim(),
    inputMode: aiModelForm.inputMode.trim(),
    outputMode: aiModelForm.outputMode.trim(),
    isEnabled: aiModelForm.isEnabledBoolean ? 1 : 0,
    sortOrder: aiModelForm.sortOrder ?? 0,
    remark: aiModelForm.remark.trim()
  };
  try {
    aiModelSubmitting.value = true;
    if (aiModelEditingId.value) {
      await updateAiModel(aiModelEditingId.value, payload);
      ElMessage.success("AI 模型已更新");
    } else {
      await createAiModel(payload);
      ElMessage.success("AI 模型已创建");
    }
    aiModelDialogVisible.value = false;
    await loadAiConfigs();
  } catch (error) {
    ElMessage.error("保存 AI 模型失败");
    console.error(error);
  } finally {
    aiModelSubmitting.value = false;
  }
}

async function submitAiAction() {
  if (
    !aiActionForm.actionCode.trim()
    || !aiActionForm.actionName.trim()
    || !aiActionForm.targetObjectType.trim()
    || !aiActionForm.outputTargetType.trim()
  ) {
    ElMessage.warning("请先填写完整的动作编码、动作名称、作用对象和输出目标");
    return;
  }
  const payload: SaveAiActionDefinitionRequest = {
    actionCode: aiActionForm.actionCode.trim(),
    actionName: aiActionForm.actionName.trim(),
    targetObjectType: aiActionForm.targetObjectType.trim(),
    inputScopeJson: aiActionForm.inputScopeJson.trim(),
    outputTargetType: aiActionForm.outputTargetType.trim(),
    defaultPromptTemplateId: aiActionForm.defaultPromptTemplateId,
    defaultModelId: aiActionForm.defaultModelId,
    allowMultiCandidate: aiActionForm.allowMultiCandidateBoolean ? 1 : 0,
    requireManualConfirm: aiActionForm.requireManualConfirmBoolean ? 1 : 0,
    isEnabled: aiActionForm.isEnabledBoolean ? 1 : 0,
    sortOrder: aiActionForm.sortOrder ?? 0,
    remark: aiActionForm.remark.trim()
  };
  try {
    aiActionSubmitting.value = true;
    if (aiActionEditingId.value) {
      await updateAiAction(aiActionEditingId.value, payload);
      ElMessage.success("AI 动作已更新");
    } else {
      await createAiAction(payload);
      ElMessage.success("AI 动作已创建");
    }
    aiActionDialogVisible.value = false;
    await loadAiConfigs();
  } catch (error) {
    ElMessage.error("保存 AI 动作失败");
    console.error(error);
  } finally {
    aiActionSubmitting.value = false;
  }
}

async function handleDeleteAiProvider(providerId: number) {
  try {
    await ElMessageBox.confirm("删除后不可恢复，确认删除这个 AI 服务商吗？", "删除 AI 服务商", {
      type: "warning"
    });
    await deleteAiProvider(providerId);
    ElMessage.success("AI 服务商已删除");
    await loadAiConfigs();
  } catch (error) {
    if (error !== "cancel" && error !== "close") {
      ElMessage.error("删除 AI 服务商失败");
      console.error(error);
    }
  }
}

async function handleDeleteAiModel(modelId: number) {
  try {
    await ElMessageBox.confirm("删除后不可恢复，确认删除这个 AI 模型吗？", "删除 AI 模型", {
      type: "warning"
    });
    await deleteAiModel(modelId);
    ElMessage.success("AI 模型已删除");
    await loadAiConfigs();
  } catch (error) {
    if (error !== "cancel" && error !== "close") {
      ElMessage.error("删除 AI 模型失败");
      console.error(error);
    }
  }
}

async function handleDeleteAiAction(actionId: number) {
  try {
    await ElMessageBox.confirm("删除后不可恢复，确认删除这个 AI 动作吗？", "删除 AI 动作", {
      type: "warning"
    });
    await deleteAiAction(actionId);
    ElMessage.success("AI 动作已删除");
    await loadAiConfigs();
  } catch (error) {
    if (error !== "cancel" && error !== "close") {
      ElMessage.error("删除 AI 动作失败");
      console.error(error);
    }
  }
}

async function loadActiveTab() {
  try {
    if (activeTab.value === "enum" && enumGroups.value.length === 0) {
      await loadEnumGroups();
      return;
    }
    if (activeTab.value === "ai" && aiProviders.value.length === 0) {
      await loadAiConfigs();
      return;
    }
    if (activeTab.value === "field" && fieldGroups.value.length === 0) {
      await loadFieldGroups();
      return;
    }
    if (activeTab.value === "image" && imageSchemes.value.length === 0) {
      await loadImageSchemesData();
      return;
    }
    if (activeTab.value === "prompt" && promptTemplates.value.length === 0) {
      await loadPromptTemplatesData();
      return;
    }
    if (activeTab.value === "setting" && systemSettings.value.length === 0) {
      await loadSystemSettingsData();
    }
  } catch (error) {
    ElMessage.error("配置中心数据加载失败，请稍后重试");
    console.error(error);
  }
}

onMounted(loadActiveTab);
</script>

<style scoped>
.stacked-panels {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.sub-panel {
  border: 1px solid var(--el-border-color-light);
  border-radius: var(--el-border-radius-base);
  padding: 15px;
  background-color: var(--el-fill-color-light);
}

.sub-panel__title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 15px;
  color: var(--el-text-color-primary);
}

.switch-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  width: 100%;
}
</style>