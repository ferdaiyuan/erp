import { http } from "./http";
import type { ApiResult } from "./products";

export interface EnumItem {
  id: number;
  itemCode: string;
  itemName: string;
  itemValue: string;
  sortOrder: number;
  isEnabled: number;
  remark?: string;
}

export interface EnumGroup {
  id: number;
  groupCode: string;
  groupName: string;
  description?: string;
  sortOrder: number;
  isEnabled: number;
  items?: EnumItem[];
}

export interface AiProvider {
  id: number;
  providerCode: string;
  providerName: string;
  baseUrl: string;
  apiKey?: string;
  providerType?: string;
  timeoutSeconds: number;
  isEnabled: number;
  remark?: string;
}

export interface SaveEnumGroupRequest {
  enumGroupCode: string;
  enumGroupName: string;
  description: string;
  isEnabled: number;
  sortOrder: number;
}

export interface SaveEnumItemRequest {
  enumGroupId: number;
  itemCode: string;
  itemName: string;
  itemValue: string;
  sortOrder: number;
  isEnabled: number;
  remark: string;
}

export interface SaveAiProviderRequest {
  providerCode: string;
  providerName: string;
  baseUrl: string;
  apiKey: string;
  providerType: string;
  timeoutSeconds: number;
  isEnabled: number;
  remark: string;
}

export interface AiModel {
  id: number;
  providerId: number;
  modelCode: string;
  modelName: string;
  modelType: string;
  capabilityType?: string;
  inputMode?: string;
  outputMode?: string;
  isEnabled: number;
  sortOrder?: number;
  remark?: string;
}

export interface SaveAiModelRequest {
  providerId: number | null;
  modelCode: string;
  modelName: string;
  capabilityType: string;
  inputMode: string;
  outputMode: string;
  isEnabled: number;
  sortOrder: number;
  remark: string;
}

export interface AiActionDefinition {
  id: number;
  actionCode: string;
  actionName: string;
  targetObjectType: string;
  inputScopeJson: string;
  outputTargetType: string;
  defaultPromptTemplateId: number | null;
  defaultModelId: number | null;
  allowMultiCandidate: number;
  requireManualConfirm: number;
  isEnabled: number;
  sortOrder: number;
  remark: string;
}

export interface SaveAiActionDefinitionRequest {
  actionCode: string;
  actionName: string;
  targetObjectType: string;
  inputScopeJson: string;
  outputTargetType: string;
  defaultPromptTemplateId: number | null;
  defaultModelId: number | null;
  allowMultiCandidate: number;
  requireManualConfirm: number;
  isEnabled: number;
  sortOrder: number;
  remark: string;
}

export interface SystemSetting {
  id: number;
  settingGroup: string;
  settingKey: string;
  settingName: string;
  settingValue: string;
  valueType: string;
  isEnabled: number;
  remark: string;
}

export interface SaveSystemSettingRequest {
  settingGroup: string;
  settingKey: string;
  settingName: string;
  settingValue: string;
  valueType: string;
  isEnabled: number;
  remark: string;
}

export interface FieldOption {
  id: number;
  optionCode: string;
  optionName: string;
  optionNameEn: string;
  optionNameRu: string;
  sortOrder: number;
  isEnabled: number;
  isRecommendedForTitle: number;
  isRecommendedForImage: number;
  remark: string;
}

export interface FieldDefinition {
  id: number;
  groupId: number;
  fieldCode: string;
  fieldName: string;
  fieldType: string;
  isRequired: number;
  isEnabled: number;
  allowAiGenerate: number;
  allowManualEdit: number;
  allowMultiple: number;
  allowFreeText: number;
  useStandardOptions: number;
  showInWorkspace: number;
  participateInTitle: number;
  participateInDescription: number;
  participateInImagePrompt: number;
  sortOrder: number;
  helpText: string;
  remark: string;
  options?: FieldOption[];
}

export interface FieldDefinitionGroup {
  id: number;
  groupCode: string;
  groupName: string;
  sortOrder: number;
  isEnabled: number;
  remark: string;
  fields?: FieldDefinition[];
}

export interface SaveFieldDefinitionGroupRequest {
  groupCode: string;
  groupName: string;
  sortOrder: number;
  isEnabled: number;
  remark: string;
}

export interface SaveFieldDefinitionRequest {
  groupId: number | null;
  fieldCode: string;
  fieldName: string;
  fieldType: string;
  isRequired: number;
  isEnabled: number;
  allowAiGenerate: number;
  allowManualEdit: number;
  allowMultiple: number;
  allowFreeText: number;
  useStandardOptions: number;
  showInWorkspace: number;
  participateInTitle: number;
  participateInDescription: number;
  participateInImagePrompt: number;
  sortOrder: number;
  helpText: string;
  remark: string;
}

export interface SaveFieldOptionRequest {
  fieldDefinitionId: number;
  optionCode: string;
  optionName: string;
  optionNameEn: string;
  optionNameRu: string;
  sortOrder: number;
  isEnabled: number;
  isRecommendedForTitle: number;
  isRecommendedForImage: number;
  remark: string;
}

export interface ImageSlotDefinition {
  id: number;
  schemeId: number;
  slotCode: string;
  slotName: string;
  slotDescription: string;
  sortOrder: number;
  isRequired: number;
  allowTextToImage: number;
  allowImageToImage: number;
  allowMultiReference: number;
  defaultPromptTemplateId: number | null;
  defaultModelId: number | null;
  defaultRatio: string;
  isEnabled: number;
}

export interface ImageScheme {
  id: number;
  schemeCode: string;
  schemeName: string;
  platformCode: string;
  description: string;
  isDefault: number;
  isEnabled: number;
  sortOrder: number;
  slots?: ImageSlotDefinition[];
}

export interface SaveImageSchemeRequest {
  schemeCode: string;
  schemeName: string;
  platformCode: string;
  description: string;
  isDefault: number;
  isEnabled: number;
  sortOrder: number;
}

export interface SaveImageSlotDefinitionRequest {
  schemeId: number;
  slotCode: string;
  slotName: string;
  slotDescription: string;
  sortOrder: number;
  isRequired: number;
  allowTextToImage: number;
  allowImageToImage: number;
  allowMultiReference: number;
  defaultPromptTemplateId: number | null;
  defaultModelId: number | null;
  defaultRatio: string;
  isEnabled: number;
}

export interface PromptTemplateVersion {
  id: number;
  templateId: number;
  versionNo: number;
  contentText: string;
  variablesJson: string;
  defaultModelId: number | null;
  isCurrent: number;
  createdAt: string;
}

export interface PromptTemplate {
  id: number;
  templateCode: string;
  templateName: string;
  templateType: string;
  targetObjectType: string;
  description: string;
  isEnabled: number;
  currentVersion?: PromptTemplateVersion | null;
}

export interface SavePromptTemplateRequest {
  templateCode: string;
  templateName: string;
  templateType: string;
  targetObjectType: string;
  description: string;
  isEnabled: number;
  contentText: string;
  variablesJson: string;
  defaultModelId: number | null;
}

export function fetchEnumGroups() {
  return http.get<ApiResult<EnumGroup[]>>("/admin/config/enum-groups", { params: { withItems: true } });
}

export function fetchEnumGroupDetail(groupId: number) {
  return http.get<ApiResult<EnumGroup>>(`/admin/config/enum-groups/${groupId}`, { params: { withItems: true } });
}

export function createEnumGroup(payload: SaveEnumGroupRequest) {
  return http.post<ApiResult<EnumGroup>>("/admin/config/enum-groups", payload);
}

export function updateEnumGroup(groupId: number, payload: SaveEnumGroupRequest) {
  return http.put<ApiResult<EnumGroup>>(`/admin/config/enum-groups/${groupId}`, payload);
}

export function deleteEnumGroup(groupId: number) {
  return http.delete<ApiResult<null>>(`/admin/config/enum-groups/${groupId}`);
}

export function createEnumItem(payload: SaveEnumItemRequest) {
  return http.post<ApiResult<EnumItem>>("/admin/config/enum-items", payload);
}

export function updateEnumItem(itemId: number, payload: SaveEnumItemRequest) {
  return http.put<ApiResult<EnumItem>>(`/admin/config/enum-items/${itemId}`, payload);
}

export function deleteEnumItem(itemId: number) {
  return http.delete<ApiResult<null>>(`/admin/config/enum-items/${itemId}`);
}

export function fetchAiProviders() {
  return http.get<ApiResult<AiProvider[]>>("/admin/config/ai/providers");
}

export function fetchAiProviderDetail(providerId: number) {
  return http.get<ApiResult<AiProvider>>(`/admin/config/ai/providers/${providerId}`);
}

export function createAiProvider(payload: SaveAiProviderRequest) {
  return http.post<ApiResult<AiProvider>>("/admin/config/ai/providers", payload);
}

export function updateAiProvider(providerId: number, payload: SaveAiProviderRequest) {
  return http.put<ApiResult<AiProvider>>(`/admin/config/ai/providers/${providerId}`, payload);
}

export function deleteAiProvider(providerId: number) {
  return http.delete<ApiResult<null>>(`/admin/config/ai/providers/${providerId}`);
}

export function fetchAiModels() {
  return http.get<ApiResult<AiModel[]>>("/admin/config/ai/models");
}

export function fetchAiModelDetail(modelId: number) {
  return http.get<ApiResult<AiModel>>(`/admin/config/ai/models/${modelId}`);
}

export function createAiModel(payload: SaveAiModelRequest) {
  return http.post<ApiResult<AiModel>>("/admin/config/ai/models", payload);
}

export function updateAiModel(modelId: number, payload: SaveAiModelRequest) {
  return http.put<ApiResult<AiModel>>(`/admin/config/ai/models/${modelId}`, payload);
}

export function deleteAiModel(modelId: number) {
  return http.delete<ApiResult<null>>(`/admin/config/ai/models/${modelId}`);
}

export function fetchAiActions() {
  return http.get<ApiResult<AiActionDefinition[]>>("/admin/config/ai/actions");
}

export function fetchAiActionDetail(actionId: number) {
  return http.get<ApiResult<AiActionDefinition>>(`/admin/config/ai/actions/${actionId}`);
}

export function createAiAction(payload: SaveAiActionDefinitionRequest) {
  return http.post<ApiResult<AiActionDefinition>>("/admin/config/ai/actions", payload);
}

export function updateAiAction(actionId: number, payload: SaveAiActionDefinitionRequest) {
  return http.put<ApiResult<AiActionDefinition>>(`/admin/config/ai/actions/${actionId}`, payload);
}

export function deleteAiAction(actionId: number) {
  return http.delete<ApiResult<null>>(`/admin/config/ai/actions/${actionId}`);
}

export function fetchSystemSettings() {
  return http.get<ApiResult<SystemSetting[]>>("/admin/config/system-settings");
}

export function fetchSystemSettingDetail(settingId: number) {
  return http.get<ApiResult<SystemSetting>>(`/admin/config/system-settings/${settingId}`);
}

export function createSystemSetting(payload: SaveSystemSettingRequest) {
  return http.post<ApiResult<SystemSetting>>("/admin/config/system-settings", payload);
}

export function updateSystemSetting(settingId: number, payload: SaveSystemSettingRequest) {
  return http.put<ApiResult<SystemSetting>>(`/admin/config/system-settings/${settingId}`, payload);
}

export function deleteSystemSetting(settingId: number) {
  return http.delete<ApiResult<null>>(`/admin/config/system-settings/${settingId}`);
}

export function fetchFieldDefinitionGroups() {
  return http.get<ApiResult<FieldDefinitionGroup[]>>("/admin/config/field-definition-groups", {
    params: { withFields: true, withOptions: true }
  });
}

export function fetchFieldDefinitionGroupDetail(groupId: number) {
  return http.get<ApiResult<FieldDefinitionGroup>>(`/admin/config/field-definition-groups/${groupId}`, {
    params: { withFields: true, withOptions: true }
  });
}

export function fetchFieldDefinitionDetail(fieldId: number) {
  return http.get<ApiResult<FieldDefinition>>(`/admin/config/field-definitions/${fieldId}`, {
    params: { withOptions: true }
  });
}

export function createFieldDefinitionGroup(payload: SaveFieldDefinitionGroupRequest) {
  return http.post<ApiResult<FieldDefinitionGroup>>("/admin/config/field-definition-groups", payload);
}

export function updateFieldDefinitionGroup(groupId: number, payload: SaveFieldDefinitionGroupRequest) {
  return http.put<ApiResult<FieldDefinitionGroup>>(`/admin/config/field-definition-groups/${groupId}`, payload);
}

export function deleteFieldDefinitionGroup(groupId: number) {
  return http.delete<ApiResult<null>>(`/admin/config/field-definition-groups/${groupId}`);
}

export function createFieldDefinition(payload: SaveFieldDefinitionRequest) {
  return http.post<ApiResult<FieldDefinition>>("/admin/config/field-definitions", payload);
}

export function updateFieldDefinition(fieldId: number, payload: SaveFieldDefinitionRequest) {
  return http.put<ApiResult<FieldDefinition>>(`/admin/config/field-definitions/${fieldId}`, payload);
}

export function deleteFieldDefinition(fieldId: number) {
  return http.delete<ApiResult<null>>(`/admin/config/field-definitions/${fieldId}`);
}

export function createFieldOption(payload: SaveFieldOptionRequest) {
  return http.post<ApiResult<FieldOption>>("/admin/config/field-options", payload);
}

export function updateFieldOption(optionId: number, payload: SaveFieldOptionRequest) {
  return http.put<ApiResult<FieldOption>>(`/admin/config/field-options/${optionId}`, payload);
}

export function deleteFieldOption(optionId: number) {
  return http.delete<ApiResult<null>>(`/admin/config/field-options/${optionId}`);
}

export function fetchFieldOptionDetail(optionId: number) {
  return http.get<ApiResult<FieldOption>>(`/admin/config/field-options/${optionId}`);
}

export function fetchImageSchemes() {
  return http.get<ApiResult<ImageScheme[]>>("/admin/config/image-schemes", {
    params: { withSlots: true }
  });
}

export function fetchImageSchemeDetail(schemeId: number) {
  return http.get<ApiResult<ImageScheme>>(`/admin/config/image-schemes/${schemeId}`, {
    params: { withSlots: true }
  });
}

export function createImageScheme(payload: SaveImageSchemeRequest) {
  return http.post<ApiResult<ImageScheme>>("/admin/config/image-schemes", payload);
}

export function updateImageScheme(schemeId: number, payload: SaveImageSchemeRequest) {
  return http.put<ApiResult<ImageScheme>>(`/admin/config/image-schemes/${schemeId}`, payload);
}

export function deleteImageScheme(schemeId: number) {
  return http.delete<ApiResult<null>>(`/admin/config/image-schemes/${schemeId}`);
}

export function createImageSlotDefinition(payload: SaveImageSlotDefinitionRequest) {
  return http.post<ApiResult<ImageSlotDefinition>>("/admin/config/image-slot-definitions", payload);
}

export function updateImageSlotDefinition(slotId: number, payload: SaveImageSlotDefinitionRequest) {
  return http.put<ApiResult<ImageSlotDefinition>>(`/admin/config/image-slot-definitions/${slotId}`, payload);
}

export function deleteImageSlotDefinition(slotId: number) {
  return http.delete<ApiResult<null>>(`/admin/config/image-slot-definitions/${slotId}`);
}

export function fetchImageSlotDefinitionDetail(slotId: number) {
  return http.get<ApiResult<ImageSlotDefinition>>(`/admin/config/image-slot-definitions/${slotId}`);
}

export function fetchPromptTemplates() {
  return http.get<ApiResult<PromptTemplate[]>>("/admin/config/prompt-templates", {
    params: { withCurrentVersion: true }
  });
}

export function fetchPromptTemplateDetail(templateId: number) {
  return http.get<ApiResult<PromptTemplate>>(`/admin/config/prompt-templates/${templateId}`);
}

export function createPromptTemplate(payload: SavePromptTemplateRequest) {
  return http.post<ApiResult<PromptTemplate>>("/admin/config/prompt-templates", payload);
}

export function updatePromptTemplate(templateId: number, payload: SavePromptTemplateRequest) {
  return http.put<ApiResult<PromptTemplate>>(`/admin/config/prompt-templates/${templateId}`, payload);
}

export function deletePromptTemplate(templateId: number) {
  return http.delete<ApiResult<null>>(`/admin/config/prompt-templates/${templateId}`);
}
