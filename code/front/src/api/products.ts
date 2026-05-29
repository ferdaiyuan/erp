import { http } from "./http";

export interface ApiResult<T> {
  success: boolean;
  message: string;
  data: T;
}

export interface PageResult<T> {
  total: number;
  pageNo: number;
  pageSize: number;
  records: T[];
}

export interface ProductListItem {
  id: number;
  sourcePlatform: string;
  sourceProductId: string;
  titleCn: string;
  displayPrice: string;
  priceMin: number;
  priceMax: number;
  currency: string;
  shopName: string;
  collectStatus: string;
  qualityStatus: string;
  skuCount: number;
  imageCount: number;
  attributeCount: number;
  updatedAt: string;
}

export interface WorkspaceSummary {
  id: number;
  productId: number;
  selectedSkuId: number | null;
  selectedOzonCategoryId: number | null;
  currentSchemeId: number | null;
  workspaceStatus: string;
  factCompletionRate: number;
  titleStatus: string;
  descriptionStatus: string;
  imageStatus: string;
  lastAiRunAt: string | null;
}

export interface ProductFieldValue {
  id: number;
  fieldDefinitionId: number;
  valueType: string;
  rawTextValue: string;
  normalizedTextValue: string;
  numberValue: number | null;
  booleanValue: number | null;
  jsonValue: string;
  selectedOptionIdsJson: string;
  sourceType: string;
  confirmStatus: string;
  confirmedBy: string;
  confirmedAt: string | null;
}

export interface ProductFieldValueSaveItem {
  fieldDefinitionId: number;
  valueType: string;
  rawTextValue: string;
  normalizedTextValue: string;
  numberValue: number | null;
  booleanValue: number | null;
  jsonValue: string;
  selectedOptionIdsJson: string;
  sourceType: string;
  confirmStatus: string;
}

export interface FieldOption {
  id: number;
  optionCode: string;
  optionName: string;
  itemValue?: string;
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
  value?: ProductFieldValue | null;
  options?: FieldOption[];
}

export interface FieldDefinitionGroup {
  id: number;
  groupCode: string;
  groupName: string;
  sortOrder: number;
  isEnabled: number;
  fields: FieldDefinition[];
}

export interface TitleCandidate {
  id: number;
  languageCode: string;
  titleText: string;
  titleTextTranslated: string;
  candidateNo: number;
  sourceType: string;
  promptTemplateId: number | null;
  providerId: number | null;
  modelId: number | null;
  isSelected: number;
  status: string;
  createdAt: string;
}

export interface DescriptionCandidate {
  id: number;
  languageCode: string;
  descriptionText: string;
  descriptionTextTranslated: string;
  candidateNo: number;
  sourceType: string;
  promptTemplateId: number | null;
  providerId: number | null;
  modelId: number | null;
  isSelected: number;
  status: string;
  createdAt: string;
}

export interface ProductImageSlotReference {
  id: number;
  productImageSlotId: number;
  productImageId: number;
  referenceType: string;
  sortOrder: number;
}

export interface ImageGenerationResult {
  id: number;
  jobId: number;
  productId: number;
  workspaceId: number;
  productImageSlotId: number;
  resultImageUrl: string;
  resultStorageUrl: string;
  watermarkedImageUrl: string;
  revisedPrompt: string;
  candidateNo: number;
  isSelected: number;
  width: number | null;
  height: number | null;
  fileSize: number | null;
  createdAt: string;
}

export interface ProductImageSlotDetail {
  id: number;
  productId: number;
  workspaceId: number;
  schemeId: number;
  slotDefinitionId: number;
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
  customPromptText: string;
  finalSelectedResultId: number | null;
  slotStatus: string;
  references: ProductImageSlotReference[];
  results: ImageGenerationResult[];
}

export interface WorkspaceDetail {
  workspace: WorkspaceSummary;
  skus: ProductSku[];
  fieldGroups: FieldDefinitionGroup[];
  titleCandidates: TitleCandidate[];
  descriptionCandidates: DescriptionCandidate[];
  images: ProductImage[];
  imageSlots: ProductImageSlotDetail[];
}

export interface ProductSku {
  id: number;
  sourceSkuId: string;
  skuName: string;
  attributesJson: string;
  price: number | null;
  stock: number | null;
  imageUrl: string;
  weightGram: number | null;
  lengthCm: number | null;
  widthCm: number | null;
  heightCm: number | null;
  volumeCm3: number | null;
}

export interface ProductImage {
  id: number;
  sourceImageUrl: string;
  storageUrl: string;
  imageType: string;
  sourceTag: string;
  width: number | null;
  height: number | null;
  sortOrder: number;
}

export interface ProductAttribute {
  id: number;
  attrName: string;
  attrValue: string;
  attrGroup: string;
  sortOrder: number;
}

export interface ProductDetail {
  id: number;
  sourcePlatform: string;
  sourceProductId: string;
  titleCn: string;
  displayPrice: string;
  currency: string;
  shopName: string;
  collectStatus: string;
  qualityStatus: string;
  workspace: WorkspaceSummary | null;
  skus: ProductSku[];
  images: ProductImage[];
  attributes: ProductAttribute[];
}

export interface WorkspaceSelectionUpdateRequest {
  selectedSkuId: number | null;
  selectedOzonCategoryId: number | null;
  currentSchemeId: number | null;
}

export interface UpdateImageSlotRequest {
  customPromptText: string;
}

export interface SaveImageSlotReferenceItem {
  productImageId: number;
  referenceType: string;
  sortOrder: number;
}

export interface SaveImageSlotReferencesRequest {
  references: SaveImageSlotReferenceItem[];
}

export interface CreateImageGenerationJobRequest {
  generationMode: string;
  promptText: string;
  providerId: number | null;
  modelId: number | null;
  promptTemplateId: number | null;
  requestPayloadJson: string;
}

export interface ImageGenerationJob {
  id: number;
  productId: number;
  workspaceId: number;
  productImageSlotId: number;
  generationMode: string;
  providerId: number | null;
  modelId: number | null;
  promptTemplateId: number | null;
  promptText: string;
  status: string;
  errorMessage: string;
  startedAt: string | null;
  completedAt: string | null;
  createdAt: string | null;
}

export interface SaveImageGenerationResultItem {
  resultImageUrl: string;
  resultStorageUrl: string;
  watermarkedImageUrl: string;
  revisedPrompt: string;
  width: number | null;
  height: number | null;
  fileSize: number | null;
  isSelected: number;
}

export interface SaveImageGenerationResultsRequest {
  results: SaveImageGenerationResultItem[];
}

export interface CreateTitleCandidateRequest {
  titleText: string;
  titleTextTranslated: string;
  languageCode: string;
  sourceType: string;
  promptTemplateId: number | null;
  providerId: number | null;
  modelId: number | null;
}

export interface CreateDescriptionCandidateRequest {
  descriptionText: string;
  descriptionTextTranslated: string;
  languageCode: string;
  sourceType: string;
  promptTemplateId: number | null;
  providerId: number | null;
  modelId: number | null;
}

export interface GenerateContentCandidateRequest {
  languageCode: string;
  promptTemplateId: number | null;
  providerId: number | null;
  modelId: number | null;
  extraInstruction: string;
}

export function fetchProducts(params: Record<string, unknown>) {
  return http.get<ApiResult<PageResult<ProductListItem>>>("/products", { params });
}

export function fetchProductDetail(productId: number | string) {
  return http.get<ApiResult<ProductDetail>>(`/products/${productId}`);
}

export function fetchProductWorkspaceSummary(productId: number | string) {
  return http.get<ApiResult<WorkspaceSummary>>(`/products/${productId}/workspace`);
}

export function fetchWorkspaceDetail(productId: number | string) {
  return http.get<ApiResult<WorkspaceDetail>>(`/workspaces/products/${productId}`);
}

export function batchSaveWorkspaceFieldValues(productId: number | string, items: ProductFieldValueSaveItem[]) {
  return http.put<ApiResult<null>>(`/workspaces/products/${productId}/field-values`, { items });
}

export function updateWorkspaceSelections(productId: number | string, payload: WorkspaceSelectionUpdateRequest) {
  return http.put<ApiResult<WorkspaceSummary>>(`/workspaces/products/${productId}/selections`, payload);
}

export function createTitleCandidate(productId: number | string, payload: CreateTitleCandidateRequest) {
  return http.post<ApiResult<TitleCandidate>>(`/workspaces/products/${productId}/title-candidates`, payload);
}

export function generateTitleCandidateByAi(productId: number | string, payload: GenerateContentCandidateRequest) {
  return http.post<ApiResult<TitleCandidate>>(`/workspaces/products/${productId}/title-candidates/ai-generate`, payload);
}

export function selectTitleCandidate(productId: number | string, candidateId: number | string) {
  return http.put<ApiResult<WorkspaceDetail>>(`/workspaces/products/${productId}/title-candidates/${candidateId}/select`);
}

export function discardTitleCandidate(productId: number | string, candidateId: number | string) {
  return http.delete<ApiResult<null>>(`/workspaces/products/${productId}/title-candidates/${candidateId}`);
}

export function createDescriptionCandidate(productId: number | string, payload: CreateDescriptionCandidateRequest) {
  return http.post<ApiResult<DescriptionCandidate>>(`/workspaces/products/${productId}/description-candidates`, payload);
}

export function generateDescriptionCandidateByAi(productId: number | string, payload: GenerateContentCandidateRequest) {
  return http.post<ApiResult<DescriptionCandidate>>(`/workspaces/products/${productId}/description-candidates/ai-generate`, payload);
}

export function selectDescriptionCandidate(productId: number | string, candidateId: number | string) {
  return http.put<ApiResult<WorkspaceDetail>>(`/workspaces/products/${productId}/description-candidates/${candidateId}/select`);
}

export function discardDescriptionCandidate(productId: number | string, candidateId: number | string) {
  return http.delete<ApiResult<null>>(`/workspaces/products/${productId}/description-candidates/${candidateId}`);
}

export function updateImageSlot(productId: number | string, slotId: number | string, payload: UpdateImageSlotRequest) {
  return http.put<ApiResult<WorkspaceDetail>>(`/workspaces/products/${productId}/image-slots/${slotId}`, payload);
}

export function saveImageSlotReferences(
  productId: number | string,
  slotId: number | string,
  payload: SaveImageSlotReferencesRequest
) {
  return http.put<ApiResult<WorkspaceDetail>>(`/workspaces/products/${productId}/image-slots/${slotId}/references`, payload);
}

export function selectImageSlotResult(
  productId: number | string,
  slotId: number | string,
  resultId: number | string
) {
  return http.put<ApiResult<WorkspaceDetail>>(`/workspaces/products/${productId}/image-slots/${slotId}/results/${resultId}/select`);
}

export function createImageGenerationJob(
  productId: number | string,
  slotId: number | string,
  payload: CreateImageGenerationJobRequest
) {
  return http.post<ApiResult<ImageGenerationJob>>(`/workspaces/products/${productId}/image-slots/${slotId}/generation-jobs`, payload);
}

export function executeImageGenerationJob(
  productId: number | string,
  slotId: number | string,
  jobId: number | string
) {
  return http.post<ApiResult<WorkspaceDetail>>(
    `/workspaces/products/${productId}/image-slots/${slotId}/generation-jobs/${jobId}/execute`
  );
}

export function saveImageGenerationResults(
  productId: number | string,
  slotId: number | string,
  jobId: number | string,
  payload: SaveImageGenerationResultsRequest
) {
  return http.post<ApiResult<WorkspaceDetail>>(
    `/workspaces/products/${productId}/image-slots/${slotId}/generation-jobs/${jobId}/results`,
    payload
  );
}
