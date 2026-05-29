const state = {
  items: [],
  selected: null,
  selectedId: null,
  query: "",
  templates: [],
  categories: [],
  categoryModalMode: "create",
  editingCategoryId: "",
  workspace: null,
  imageSelections: [],
  generationTasks: [],
  currentSkus: [],
  currentAttributes: [],
  manualGenerationMode: "edit",
  manualPackageRole: "",
  manualReferenceImageUrls: [],
  baseImageRows: [],
  activeImagePackageRole: "",
  packageComposerPrompts: {},
  packageComposerScrollTops: {},
  generatingPackageRoles: new Set(),
  isSavingWorkspace: false,
  isWorkspaceDirty: false,
  translatingTitleProductId: null
};
const factFieldDefinitions = [
  { key: "product_type", label: "商品类型", source: "title", uses: ["title", "description", "main"] },
  { key: "sku_name", label: "当前 SKU / 款式", source: "sku", uses: ["title", "sku_color"] },
  { key: "brand", label: "品牌 / 无品牌", source: "attribute", attributeNames: ["品牌"], uses: ["title", "main"] },
  { key: "material", label: "材质", source: "attribute", attributeNames: ["材质", "核心材质", "填充物"], uses: ["title", "description", "material", "detail_closeup"] },
  { key: "color", label: "颜色 / 款式", source: "attribute", attributeNames: ["颜色", "规格"], uses: ["title", "sku_color", "main"] },
  { key: "product_size", label: "商品尺寸", source: "mixed", attributeNames: ["尺寸", "规格"], uses: ["title", "size_weight"] },
  { key: "product_weight", label: "商品重量", source: "sku", uses: ["size_weight"] },
  { key: "package_size", label: "包装尺寸", source: "attribute", attributeNames: ["包装尺寸"], uses: ["size_weight", "package"] },
  { key: "package_weight", label: "包装重量", source: "attribute", attributeNames: ["包装重量", "重量", "OPP袋装"], uses: ["size_weight", "package"] },
  { key: "piece_count", label: "件数 / 套装内容", source: "attribute", attributeNames: ["件数", "套装内容", "规格"], uses: ["title", "sku_color", "package"] },
  { key: "function", label: "功能 / 用途", source: "title", uses: ["description", "usage_scene", "detail_closeup"] },
  { key: "selling_points", label: "可上图卖点", source: "attribute", attributeNames: ["特点", "风格", "工艺"], uses: ["description", "main", "detail_closeup"] },
  { key: "usage_scene", label: "使用场景", source: "workspace", uses: ["description", "main", "usage_scene"] },
  { key: "target_audience", label: "目标人群", source: "workspace", uses: ["description", "main", "usage_scene"] },
  { key: "do_not_claim", label: "禁止夸大 / 不要添加", source: "manual", uses: ["title", "description", "main", "detail_closeup"] }
];
const factPurposeDefinitions = [
  {
    key: "title",
    title: "标题必需事实",
    description: "只把已确认字段交给 Ozon 俄文标题，避免标题出现虚假参数。",
    fields: ["product_type", "brand", "sku_name", "material", "color", "product_size", "piece_count", "do_not_claim"]
  },
  {
    key: "description",
    title: "简介必需事实",
    description: "用于 Ozon 富内容简介，强调用途、场景、特点和限制。",
    fields: ["product_type", "function", "material", "usage_scene", "target_audience", "selling_points", "do_not_claim"]
  },
  {
    key: "main",
    title: "主图可用事实",
    description: "主图只放少量核心信息，产品外观和核心卖点优先。",
    fields: ["product_type", "brand", "color", "usage_scene", "target_audience", "selling_points", "do_not_claim"]
  },
  {
    key: "size_weight",
    title: "尺寸 / 重量图事实",
    description: "未确认尺寸或重量时，不生成参数图。",
    fields: ["product_size", "product_weight", "package_size", "package_weight", "piece_count"]
  },
  {
    key: "material",
    title: "材质 / 工艺 / 细节图事实",
    description: "用于材质图和细节特写图，不编造材质或工艺。",
    fields: ["material", "function", "selling_points", "do_not_claim"]
  },
  {
    key: "usage_scene",
    title: "场景 / 人群图事实",
    description: "只有确认过的场景和人群才能进入场景图。",
    fields: ["usage_scene", "target_audience", "function"]
  },
  {
    key: "sku_package",
    title: "SKU / 包装图事实",
    description: "用于 SKU、颜色、款式、包装和套装内容展示。",
    fields: ["sku_name", "color", "piece_count", "package_size", "package_weight"]
  }
];
const factPurposeLabels = {
  title: "标题",
  description: "简介",
  main: "主图",
  size_weight: "尺寸/重量图",
  material: "材质图",
  usage_scene: "场景图",
  detail_closeup: "细节图",
  sku_color: "SKU图",
  package: "包装图"
};
const factStatusLabels = {
  missing: "未采集",
  suggested: "AI/采集建议",
  confirmed: "用户已确认",
  edited: "用户已修改",
  not_applicable: "不适用"
};
const imagePackageDefinitions = [
  {
    role: "main",
    order: "01",
    title: "Ozon 主图",
    description: "商品居中、信息克制，优先突出商品类型和核心外观。",
    requiredFacts: ["product_type"],
    optionalFacts: ["material", "color", "brand"]
  },
  {
    role: "size_weight",
    order: "02",
    title: "尺寸 / 重量图",
    description: "只在尺寸或重量已确认时生成，避免错误参数上图。",
    requiredFacts: ["product_size", "product_weight"],
    optionalFacts: ["package_size", "package_weight"]
  },
  {
    role: "material",
    order: "03",
    title: "材质图",
    description: "展示材质、表面细节或结构，不编造未确认材质。",
    requiredFacts: ["material"],
    optionalFacts: ["selling_points"]
  },
  {
    role: "usage_scene",
    order: "04",
    title: "使用场景图",
    description: "基于已确认场景和目标人群生成场景化附图。",
    requiredFacts: ["usage_scene"],
    optionalFacts: ["target_audience", "function"]
  },
  {
    role: "detail_closeup",
    order: "05",
    title: "细节特写图",
    description: "展示纹理、工艺、结构或局部卖点。",
    requiredFacts: ["selling_points"],
    optionalFacts: ["material", "function"]
  },
  {
    role: "sku_color",
    order: "06",
    title: "SKU / 颜色图",
    description: "展示当前 SKU、颜色、款式或套装内容。",
    requiredFacts: ["sku_name", "color"],
    optionalFacts: ["piece_count"]
  },
  {
    role: "package",
    order: "07",
    title: "包装 / 套装图",
    description: "只有包装方式、套装内容或件数已确认时生成。",
    requiredFacts: ["piece_count"],
    optionalFacts: ["package_size", "package_weight"]
  },
  {
    role: "quality_check",
    order: "08",
    title: "质检备用图",
    description: "用于人工检查、替换或补充，不强制生成。",
    requiredFacts: [],
    optionalFacts: ["product_type", "material", "selling_points"]
  }
];
const imageRoleOptions = [
  ["main", "01 主图"],
  ["secondary", "通用副图"],
  ["size_weight", "02 尺寸 / 重量图"],
  ["material", "03 材质图"],
  ["usage_scene", "04 使用场景图"],
  ["detail_closeup", "05 细节特写图"],
  ["sku_color", "06 SKU / 颜色图"],
  ["package", "07 包装 / 套装图"],
  ["quality_check", "08 质检备用图"]
];
const imageRoleTemplateKeys = {
  main: "ozon_main_image",
  size_weight: "ozon_size_weight_image",
  material: "ozon_material_image",
  usage_scene: "ozon_usage_scene_image",
  detail_closeup: "ozon_detail_closeup_image",
  sku_color: "ozon_sku_color_image",
  package: "ozon_package_image",
  quality_check: "ozon_quality_check_image"
};
const usageSceneOptions = ["居家", "户外", "办公室", "汽车", "厨房", "卧室", "客厅", "旅行", "运动", "商用场所"];
const targetAudienceOptions = ["成人", "男性", "女性", "儿童", "学生", "老人", "上班族", "车主", "家庭用户"];
const templateVariableSources = {
  collected_product_info: "1688 采集信息汇总",
  product_title_cn: "采集商品标题",
  ozon_category: "Ozon 类目下拉框",
  ozon_category_requirements: "Ozon 类目要求",
  ozon_examples: "Ozon 标题正确例子",
  ozon_bad_examples: "Ozon 标题错误例子",
  usage_scene: "使用场景多选",
  target_audience: "目标人群多选",
  product_facts: "图文生产事实",
  generated_title: "Ozon 俄文标题",
  generated_description: "Ozon 简介",
  image_note: "单张图片补充说明",
  image_role: "图片角色"
};

const elements = {
  statusText: document.querySelector("#statusText"),
  refreshButton: document.querySelector("#refreshButton"),
  emptyRefreshButton: document.querySelector("#emptyRefreshButton"),
  searchInput: document.querySelector("#searchInput"),
  productCount: document.querySelector("#productCount"),
  productList: document.querySelector("#productList"),
  emptyState: document.querySelector("#emptyState"),
  detailView: document.querySelector("#detailView"),
  productSourceId: document.querySelector("#productSourceId"),
  productTitle: document.querySelector("#productTitle"),
  manualTitleTranslateInput: document.querySelector("#manualTitleTranslateInput"),
  manualTitleTranslateButton: document.querySelector("#manualTitleTranslateButton"),
  manualTitleTranslateResult: document.querySelector("#manualTitleTranslateResult"),
  productTags: document.querySelector("#productTags"),
  sourceLink: document.querySelector("#sourceLink"),
  copyJsonButton: document.querySelector("#copyJsonButton"),
  summaryPrice: document.querySelector("#summaryPrice"),
  summarySku: document.querySelector("#summarySku"),
  summaryImages: document.querySelector("#summaryImages"),
  summaryAttributes: document.querySelector("#summaryAttributes"),
  factList: document.querySelector("#factList"),
  imageGroupMeta: document.querySelector("#imageGroupMeta"),
  imageGroups: document.querySelector("#imageGroups"),
  skuMeta: document.querySelector("#skuMeta"),
  skuTableWrap: document.querySelector("#skuTableWrap"),
  attributeMeta: document.querySelector("#attributeMeta"),
  attributeGrid: document.querySelector("#attributeGrid"),
  rawJson: document.querySelector("#rawJson"),
  imagePreview: document.querySelector("#imagePreview"),
  imagePreviewImg: document.querySelector("#imagePreviewImg"),
  imagePreviewCaption: document.querySelector("#imagePreviewCaption"),
  imagePreviewClose: document.querySelector("#imagePreviewClose"),
  saveWorkspaceButton: document.querySelector("#saveWorkspaceButton"),
  selectedSkuSelect: document.querySelector("#selectedSkuSelect"),
  usageSceneGroup: document.querySelector("#usageSceneGroup"),
  targetAudienceGroup: document.querySelector("#targetAudienceGroup"),
  translatedTitleButton: document.querySelector("#translatedTitleButton"),
  translatedTitleText: document.querySelector("#translatedTitleText"),
  translatedTitleHint: document.querySelector("#translatedTitleHint"),
  workspaceTabs: [...document.querySelectorAll("[data-workspace-tab]")],
  workspacePanels: [...document.querySelectorAll("[data-tab-panel]")],
  factFieldMeta: document.querySelector("#factFieldMeta"),
  factFieldGrid: document.querySelector("#factFieldGrid"),
  confirmedFactsPreview: document.querySelector("#confirmedFactsPreview"),
  confirmAllFactFieldsButton: document.querySelector("#confirmAllFactFieldsButton"),
  resetFactFieldsButton: document.querySelector("#resetFactFieldsButton"),
  ozonCategoryInput: document.querySelector("#ozonCategoryInput"),
  ozonCategoryIdInput: document.querySelector("#ozonCategoryIdInput"),
  addCategoryButton: document.querySelector("#addCategoryButton"),
  editCategoryButton: document.querySelector("#editCategoryButton"),
  categoryDropdown: document.querySelector("#categoryDropdown"),
  ozonRequirementsInput: document.querySelector("#ozonRequirementsInput"),
  ozonExamplesInput: document.querySelector("#ozonExamplesInput"),
  ozonBadExamplesInput: document.querySelector("#ozonBadExamplesInput"),
  productFactsInput: document.querySelector("#productFactsInput"),
  aiFactsButton: document.querySelector("#aiFactsButton"),
  aiTitleButton: document.querySelector("#aiTitleButton"),
  aiDescriptionButton: document.querySelector("#aiDescriptionButton"),
  generatedTitleInput: document.querySelector("#generatedTitleInput"),
  titleCandidateList: document.querySelector("#titleCandidateList"),
  generatedDescriptionInput: document.querySelector("#generatedDescriptionInput"),
  descriptionTranslationBox: document.querySelector("#descriptionTranslationBox"),
  descriptionTranslationStatus: document.querySelector("#descriptionTranslationStatus"),
  descriptionTranslationText: document.querySelector("#descriptionTranslationText"),
  imageSelectionMeta: document.querySelector("#imageSelectionMeta"),
  imagePackagePlanMeta: document.querySelector("#imagePackagePlanMeta"),
  imagePackagePlanList: document.querySelector("#imagePackagePlanList"),
  openImageSelectionModalButton: document.querySelector("#openImageSelectionModalButton"),
  imageSelectionModal: document.querySelector("#imageSelectionModal"),
  imageSelectionModalHint: document.querySelector("#imageSelectionModalHint"),
  closeImageSelectionModalButton: document.querySelector("#closeImageSelectionModalButton"),
  imageSelectionList: document.querySelector("#imageSelectionList"),
  manualImageModeButton: document.querySelector("#manualImageModeButton"),
  manualTextModeButton: document.querySelector("#manualTextModeButton"),
  manualReferenceWrap: document.querySelector("#manualReferenceWrap"),
  manualReferenceMeta: document.querySelector("#manualReferenceMeta"),
  manualReferenceGrid: document.querySelector("#manualReferenceGrid"),
  manualGenerationPromptInput: document.querySelector("#manualGenerationPromptInput"),
  manualGenerationHint: document.querySelector("#manualGenerationHint"),
  addManualGenerationTaskButton: document.querySelector("#addManualGenerationTaskButton"),
  generationTaskMeta: document.querySelector("#generationTaskMeta"),
  generationTaskList: document.querySelector("#generationTaskList"),
  createGenerationTasksButton: document.querySelector("#createGenerationTasksButton"),
  runAllGenerationTasksButton: document.querySelector("#runAllGenerationTasksButton"),
  downloadGeneratedImagesButton: document.querySelector("#downloadGeneratedImagesButton"),
  clearGenerationTasksButton: document.querySelector("#clearGenerationTasksButton"),
  refreshGenerationTasksButton: document.querySelector("#refreshGenerationTasksButton"),
  templateList: document.querySelector("#templateList"),
  titlePromptOutput: document.querySelector("#titlePromptOutput"),
  descriptionPromptOutput: document.querySelector("#descriptionPromptOutput"),
  categoryModal: document.querySelector("#categoryModal"),
  categoryModalTitle: document.querySelector("#categoryModalTitle"),
  closeCategoryModalButton: document.querySelector("#closeCategoryModalButton"),
  cancelCategoryButton: document.querySelector("#cancelCategoryButton"),
  saveCategoryButton: document.querySelector("#saveCategoryButton"),
  newCategoryNameInput: document.querySelector("#newCategoryNameInput"),
  newCategoryRequirementsInput: document.querySelector("#newCategoryRequirementsInput"),
  newCategoryCorrectInput: document.querySelector("#newCategoryCorrectInput"),
  newCategoryIncorrectInput: document.querySelector("#newCategoryIncorrectInput")
};

init();

function init() {
  elements.refreshButton.addEventListener("click", () => loadProducts({ keepSelection: true }));
  elements.emptyRefreshButton.addEventListener("click", () => loadProducts({ keepSelection: true }));
  elements.searchInput.addEventListener("input", (event) => {
    state.query = event.target.value.trim().toLowerCase();
    renderList();
  });
  elements.copyJsonButton.addEventListener("click", copySelectedJson);
  elements.manualTitleTranslateButton.addEventListener("click", translateManualTitleToRussian);
  elements.manualTitleTranslateResult.addEventListener("click", copyManualTitleTranslation);
  elements.saveWorkspaceButton.addEventListener("click", saveWorkspace);
  elements.createGenerationTasksButton.addEventListener("click", createGenerationTasks);
  elements.openImageSelectionModalButton?.addEventListener("click", () => openImageSelectionModal());
  elements.closeImageSelectionModalButton.addEventListener("click", closeImageSelectionModal);
  elements.imageSelectionModal.addEventListener("click", (event) => {
    if (event.target === elements.imageSelectionModal) closeImageSelectionModal();
  });
  elements.manualImageModeButton?.addEventListener("click", () => {
    state.manualPackageRole = "";
    setManualGenerationMode("edit");
  });
  elements.manualTextModeButton?.addEventListener("click", () => {
    state.manualPackageRole = "";
    setManualGenerationMode("generate");
  });
  elements.addManualGenerationTaskButton?.addEventListener("click", addManualGenerationTask);
  elements.runAllGenerationTasksButton.addEventListener("click", runAllGenerationTasks);
  elements.downloadGeneratedImagesButton.addEventListener("click", downloadGeneratedImages);
  elements.clearGenerationTasksButton.addEventListener("click", clearGenerationTasks);
  elements.translatedTitleButton.addEventListener("click", copyTranslatedTitle);
  elements.workspaceTabs.forEach((button) => {
    button.addEventListener("click", () => setWorkspaceTab(button.dataset.workspaceTab));
  });
  elements.confirmAllFactFieldsButton.addEventListener("click", confirmAllFactFields);
  elements.resetFactFieldsButton.addEventListener("click", resetFactFieldsFromCollectedData);
  elements.refreshGenerationTasksButton.addEventListener("click", async () => {
    try {
      await loadGenerationTasks(state.selected?.id);
      setStatus("任务队列已刷新");
    } catch (error) {
      setStatus(`任务队列刷新失败：${error.message}`, true);
    }
  });
  elements.ozonCategoryInput.addEventListener("input", handleCategorySearch);
  elements.ozonCategoryInput.addEventListener("focus", () => renderCategoryDropdown());
  elements.addCategoryButton.addEventListener("click", openCategoryModal);
  elements.editCategoryButton.addEventListener("click", openEditCategoryModal);
  elements.closeCategoryModalButton.addEventListener("click", closeCategoryModal);
  elements.cancelCategoryButton.addEventListener("click", closeCategoryModal);
  elements.saveCategoryButton.addEventListener("click", saveNewCategory);
  elements.aiFactsButton.addEventListener("click", () => generateAiSummary("product_facts"));
  elements.aiTitleButton.addEventListener("click", () => generateAiSummary("ozon_title"));
  elements.aiDescriptionButton.addEventListener("click", () => generateAiSummary("ozon_description"));
  bindWorkspaceInputSync();
  elements.imagePreview.addEventListener("click", (event) => {
    if (event.target === elements.imagePreview) closeImagePreview();
  });
  elements.imagePreviewClose.addEventListener("click", closeImagePreview);
  document.addEventListener("click", handleImagePreviewClick);
  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && !elements.imagePreview.hidden) closeImagePreview();
    if (event.key === "Escape" && !elements.imageSelectionModal.hidden) closeImageSelectionModal();
    if (event.key === "Escape" && !elements.categoryModal.hidden) closeCategoryModal();
  });
  document.addEventListener("input", (event) => {
    if (event.target?.tagName === "TEXTAREA") {
      autoResizeTextarea(event.target);
    }
  });
  window.addEventListener("beforeunload", handleBeforeUnload);
  initCopyButtonsForPromptTextareas();
  autoResizeTextareas();
  Promise.all([loadTemplates(), loadCategories()]).then(() => loadProducts());
}

async function loadTemplates() {
  const response = await fetch("/api/prompt-templates");
  const payload = await response.json();
  if (!response.ok || !payload.ok) {
    throw new Error(payload.error || `HTTP ${response.status}`);
  }
  state.templates = payload.items || [];
}

async function loadCategories(query = "") {
  const response = await fetch(`/api/ozon-categories?q=${encodeURIComponent(query)}`);
  const payload = await response.json();
  if (!response.ok || !payload.ok) {
    throw new Error(payload.error || `HTTP ${response.status}`);
  }
  state.categories = payload.items || [];
}

async function loadProducts(options = {}) {
  setStatus("正在读取商品库...");

  try {
    const response = await fetch("/api/products?limit=100");
    const payload = await response.json();
    if (!response.ok || !payload.ok) {
      throw new Error(payload.error || `HTTP ${response.status}`);
    }

    state.items = payload.items || [];
    renderList();
    setStatus(`已加载 ${state.items.length} 个商品`);

    const stillExists = state.items.some((item) => item.id === state.selectedId);
    const nextId = options.keepSelection && stillExists ? state.selectedId : state.items[0]?.id;

    if (nextId) {
      await selectProduct(nextId);
    } else {
      state.selected = null;
      state.selectedId = null;
      renderEmpty();
    }
  } catch (error) {
    setStatus(`读取失败：${error.message}`, true);
    renderList();
    renderEmpty("读取商品库失败，请确认 Docker 数据库和后端服务正在运行。");
  }
}

async function selectProduct(id) {
  if (state.isWorkspaceDirty && state.selectedId && state.selectedId !== id) {
    const shouldLeave = window.confirm("当前工作台有未保存修改，切换商品会丢失这些修改。确定继续吗？");
    if (!shouldLeave) return;
    setWorkspaceDirty(false);
  }
  state.selectedId = id;
  renderList();
  setStatus("正在读取商品详情...");

  try {
    const response = await fetch(`/api/products/${id}`);
    const payload = await response.json();
    if (!response.ok || !payload.ok) {
      throw new Error(payload.error || `HTTP ${response.status}`);
    }
    state.selected = payload.item;
    await loadWorkspace(id);
    await loadGenerationTasks(id);
    renderDetail(payload.item);
    setWorkspaceDirty(false);
    setStatus("商品详情已更新");
  } catch (error) {
    setStatus(`详情读取失败：${error.message}`, true);
  }
}

async function loadGenerationTasks(productId) {
  if (!productId) {
    state.generationTasks = [];
    return;
  }
  const response = await fetch(`/api/products/${productId}/generation-tasks`);
  const payload = await response.json();
  if (!response.ok || !payload.ok) {
    throw new Error(payload.error || `HTTP ${response.status}`);
  }
  state.generationTasks = payload.items || [];
  renderGenerationTasks();
  if (state.baseImageRows.length) {
    renderImageSelections(getAvailableImageRows());
  }
}

async function loadWorkspace(productId) {
  const response = await fetch(`/api/products/${productId}/workspace`);
  const payload = await response.json();
  if (!response.ok || !payload.ok) {
    throw new Error(payload.error || `HTTP ${response.status}`);
  }
  state.workspace = payload.item || {};
  state.imageSelections = payload.imageSelections || [];
}

function renderTranslatedTitle(text, status = "idle") {
  const value = String(text || "").trim();
  elements.translatedTitleText.textContent = value || (status === "loading" ? "正在翻译..." : "待翻译");
  elements.translatedTitleButton.disabled = status === "loading" || !value;
  elements.translatedTitleButton.dataset.value = value;
  elements.translatedTitleButton.classList.toggle("is-empty", !value);

  if (status === "loading") {
    elements.translatedTitleHint.textContent = "正在调用百度翻译，完成后会自动保存。";
  } else if (status === "error") {
    elements.translatedTitleHint.textContent = "翻译失败，请检查后端百度翻译配置或稍后刷新重试。";
  } else if (value) {
    elements.translatedTitleHint.textContent = "已保存到数据库，点击译文可复制。";
  } else {
    elements.translatedTitleHint.textContent = "打开商品后自动调用百度翻译并保存，点击译文可复制。";
  }
}

async function ensureTranslatedTitle(product) {
  if (!product?.id || !state.workspace) return;
  if (String(state.workspace.translatedTitleRu || "").trim()) return;
  if (state.translatingTitleProductId === product.id) return;

  state.translatingTitleProductId = product.id;
  renderTranslatedTitle("", "loading");
  try {
    const response = await fetch(`/api/products/${product.id}/translate-title`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ force: false })
    });
    const payload = await response.json().catch(() => ({}));
    if (!response.ok || !payload.ok) throw new Error(payload.error || `HTTP ${response.status}`);
    if (state.selected?.id !== product.id) return;
    state.workspace = {
      ...(state.workspace || {}),
      translatedTitleRu: payload.text || ""
    };
    renderTranslatedTitle(payload.text || "", "idle");
  } catch (error) {
    if (state.selected?.id === product.id) {
      renderTranslatedTitle("", "error");
      setStatus(`标题俄语翻译失败：${error.message}`, true);
    }
  } finally {
    if (state.translatingTitleProductId === product.id) {
      state.translatingTitleProductId = null;
    }
  }
}

async function copyTranslatedTitle() {
  const text = elements.translatedTitleButton.dataset.value || state.workspace?.translatedTitleRu || "";
  if (!text) return;
  await writeClipboardText(text);
  setStatus("标题俄语翻译已复制");
}

function renderManualTitleTranslation(text, status = "idle") {
  const value = String(text || "").trim();
  elements.manualTitleTranslateResult.textContent = value || (status === "loading" ? "正在翻译..." : "等待翻译");
  elements.manualTitleTranslateResult.dataset.value = value;
  elements.manualTitleTranslateResult.disabled = status === "loading" || !value;
  elements.manualTitleTranslateResult.classList.toggle("is-empty", !value);
  elements.manualTitleTranslateButton.disabled = status === "loading";
}

async function translateManualTitleToRussian() {
  const text = elements.manualTitleTranslateInput.value.trim();
  if (!text) {
    setStatus("请先输入要翻译的中文", true);
    return;
  }

  renderManualTitleTranslation("", "loading");
  try {
    const response = await fetch("/api/translate", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ text, from: "zh", to: "ru" })
    });
    const payload = await response.json().catch(() => ({}));
    if (!response.ok || !payload.ok) throw new Error(payload.error || `HTTP ${response.status}`);
    renderManualTitleTranslation(payload.text || "");
    setStatus("中文已翻译为俄语");
  } catch (error) {
    renderManualTitleTranslation("");
    setStatus(`中文转俄语失败：${error.message}`, true);
  }
}

async function copyManualTitleTranslation() {
  const text = elements.manualTitleTranslateResult.dataset.value || "";
  if (!text) return;
  await writeClipboardText(text);
  setStatus("俄语译文已复制");
}

function renderList() {
  const filtered = getFilteredItems();
  elements.productCount.textContent = `${filtered.length} / ${state.items.length} 个商品`;

  if (!filtered.length) {
    elements.productList.innerHTML = `<p class="muted" style="padding: 12px 8px;">没有匹配的商品。</p>`;
    return;
  }

  elements.productList.innerHTML = filtered
    .map(
      (item) => `
        <article class="product-row ${item.id === state.selectedId ? "active" : ""}" data-id="${escapeAttr(item.id)}">
          <div class="thumb">${item.mainImage ? `<img src="${escapeAttr(item.mainImage)}" alt="">` : ""}</div>
          <div>
            <p class="row-title">${escapeHtml(item.title || "未命名商品")}</p>
            <div class="row-meta">
              <span>${escapeHtml(item.sourceProductId || "-")}</span>
              <span>${escapeHtml(item.shopName || "未识别店铺")}</span>
            </div>
            <div class="row-stats">
              <span>${formatPrice(item.displayPrice || item.priceMin)}</span>
              <span>${Number(item.skuCount || 0)} SKU</span>
              <span>${Number(item.imageCount || 0)} 图</span>
              <span>${item.hasWorkspace ? "已建工作台" : "未建工作台"}</span>
              <span>${Number(item.selectedImageCount || 0)} 图已选</span>
            </div>
          </div>
        </article>`
    )
    .join("");

  elements.productList.querySelectorAll(".product-row").forEach((row) => {
    row.addEventListener("click", () => selectProduct(Number(row.dataset.id)));
  });
}

function renderEmpty(message) {
  elements.emptyState.hidden = false;
  elements.detailView.hidden = true;
  if (message) {
    elements.emptyState.querySelector("p").textContent = message;
  }
}

function renderDetail(product) {
  const imagesByType = groupImages(product.images || []);
  const mainImages = imagesByType.main || [];
  const detailImages = imagesByType.detail || [];
  const skuImages = imagesByType.sku || [];
  const rawImages = imagesByType.raw || [];
  const allImages = dedupeImageRows([...mainImages, ...detailImages, ...skuImages, ...rawImages]);
  const allImageRows = dedupeImageRows([
    ...mainImages.map((image) => ({ ...image, groupType: "main" })),
    ...detailImages.map((image) => ({ ...image, groupType: "detail" })),
    ...skuImages.map((image) => ({ ...image, groupType: "sku" })),
    ...rawImages.map((image) => ({ ...image, groupType: "raw" }))
  ]);
  state.baseImageRows = allImageRows;
  const attributes = product.attributes || [];
  const skus = product.skus || [];
  const sourceUrl = product.sourceUrl || product.canonicalUrl || "#";
  state.currentSkus = skus;
  state.currentAttributes = attributes;

  elements.emptyState.hidden = true;
  elements.detailView.hidden = false;
  elements.productSourceId.textContent = `1688 / ${product.sourceProductId || product.id}`;
  elements.productTitle.textContent = product.title || "未命名商品";
  elements.manualTitleTranslateInput.value = product.title || "";
  renderManualTitleTranslation("");
  elements.sourceLink.href = sourceUrl;
  elements.summaryPrice.textContent = formatPrice(product.displayPrice || product.priceMin);
  elements.summarySku.textContent = String(skus.length);
  elements.summaryImages.textContent = String(allImages.length);
  elements.summaryAttributes.textContent = String(attributes.length);
  elements.productTags.innerHTML = renderTags(product, skus, allImages, attributes);
  renderWorkbench(product, getAvailableImageRows(), skus, attributes);
  elements.factList.innerHTML = renderFacts(product);
  elements.imageGroupMeta.textContent = `${allImages.length} 张`;
  elements.imageGroups.innerHTML = [
    renderImageGroup("主图", mainImages),
    renderImageGroup("详情图", detailImages),
    renderImageGroup("SKU 图", skuImages),
    renderImageGroup("原始图", rawImages)
  ].join("");
  elements.skuMeta.textContent = `${skus.length} 个 SKU`;
  elements.skuTableWrap.innerHTML = renderSkuTable(skus);
  elements.attributeMeta.textContent = `${attributes.length} 个属性`;
  elements.attributeGrid.innerHTML = renderAttributes(attributes);
  elements.rawJson.textContent = JSON.stringify(product.rawJson || product, null, 2);
  setWorkspaceTab("facts");
  requestAnimationFrame(() => autoResizeTextareas(elements.detailView));
}

function getAvailableImageRows() {
  return dedupeImageRows([...state.baseImageRows, ...getGeneratedImageRows()]);
}

function getGeneratedImageRows() {
  return (state.generationTasks || [])
    .filter((task) => task.status === "succeeded" && task.resultImageUrl)
    .map((task) => ({
      imageUrl: task.resultImageUrl,
      skuValue: task.selectedSkuName || renderTaskName(task),
      groupType: "generated",
      imageType: "generated",
      imageRole: task.imageRole === "manual_generate" ? "generated_text" : "generated_image"
    }));
}

function renderWorkbench(product, imageRows, skus, attributes) {
  const workspace = {
    ...state.workspace,
    factFields: normalizeFactFields(state.workspace?.factFields, product, skus, attributes)
  };
  workspace.productFacts = buildConfirmedProductFacts(workspace.factFields) || "";
  state.workspace = workspace;
  elements.selectedSkuSelect.innerHTML = [`<option value="">请选择 SKU</option>`]
    .concat(
      skus.map(
        (sku) =>
          `<option value="${escapeAttr(sku.sourceSkuId || sku.skuName)}" ${
            String(workspace.selectedSkuId || "") === String(sku.sourceSkuId || sku.skuName) ? "selected" : ""
          }>${escapeHtml(sku.skuName || sku.sourceSkuId || "未命名 SKU")}</option>`
      )
    )
    .join("");
  renderMultiSelect(elements.usageSceneGroup, usageSceneOptions, parseMultiValue(workspace.usageScene), "usageScene");
  renderMultiSelect(
    elements.targetAudienceGroup,
    targetAudienceOptions,
    parseMultiValue(workspace.targetAudience),
    "targetAudience"
  );
  elements.ozonCategoryIdInput.value = workspace.ozonCategoryId || "";
  renderTranslatedTitle(workspace.translatedTitleRu || "", "idle");
  elements.ozonCategoryInput.value = workspace.ozonCategory || "";
  elements.editCategoryButton.disabled = !workspace.ozonCategoryId;
  elements.ozonRequirementsInput.value = workspace.ozonCategoryRequirements || "";
  elements.ozonExamplesInput.value = workspace.ozonExamples || "";
  elements.ozonBadExamplesInput.value = workspace.ozonBadExamples || "";
  elements.productFactsInput.value = workspace.productFacts || "";
  elements.generatedTitleInput.value = workspace.generatedTitle || "";
  renderTitleCandidates([]);
  elements.generatedDescriptionInput.value = workspace.generatedDescription || "";
  renderDescriptionTranslation("", "idle");
  renderImageSelections(imageRows);
  renderFactFields();
  renderImagePackagePlan();
  refreshSelectedImagePrompts({ updateDom: true });
  renderGenerationTasks();
  renderTemplates();
  renderPromptOutputs();
  ensureTranslatedTitle(product);
  setManualGenerationMode(state.manualGenerationMode || "edit");
}

function setWorkspaceTab(tab) {
  const target = tab || "facts";
  elements.workspaceTabs.forEach((button) => {
    button.classList.toggle("active", button.dataset.workspaceTab === target);
  });
  elements.workspacePanels.forEach((panel) => {
    panel.hidden = panel.dataset.tabPanel !== target;
  });
  requestAnimationFrame(() => autoResizeTextareas(elements.detailView));
}

function bindWorkspaceInputSync() {
  [
    elements.selectedSkuSelect,
    elements.ozonRequirementsInput,
    elements.ozonExamplesInput,
    elements.ozonBadExamplesInput,
    elements.generatedTitleInput,
    elements.generatedDescriptionInput
  ].forEach((control) => {
    control.addEventListener("input", handleWorkspaceControlChange);
    control.addEventListener("change", handleWorkspaceControlChange);
  });
}

function handleWorkspaceControlChange() {
  syncWorkspaceFromInputs();
  refreshSuggestedFactFields();
  refreshSelectedImagePrompts({ updateDom: true });
  refreshTemplatePreviews();
  renderPromptOutputs();
  markWorkspaceDirty();
}

function refreshSuggestedFactFields() {
  if (!state.selected || !Array.isArray(state.workspace?.factFields)) return;
  const freshFields = normalizeFactFields([], state.selected, state.currentSkus || [], state.currentAttributes || []);
  const freshMap = new Map(freshFields.map((field) => [field.key, field]));
  state.workspace.factFields = state.workspace.factFields.map((field) => {
    if (["confirmed", "edited", "not_applicable"].includes(field.status)) return field;
    const fresh = freshMap.get(field.key);
    return fresh ? { ...field, value: fresh.value, status: fresh.status, source: fresh.source } : field;
  });
  renderFactFields();
}

function renderMultiSelect(container, options, selectedValues, name) {
  const selectedSet = new Set(selectedValues);
  container.innerHTML = options
    .map(
      (option) => `
        <label class="choice-chip">
          <input type="checkbox" name="${escapeAttr(name)}" value="${escapeAttr(option)}" ${
            selectedSet.has(option) ? "checked" : ""
          }>
          <span>${escapeHtml(option)}</span>
        </label>`
    )
    .join("");
  container.querySelectorAll("input").forEach((input) => {
    input.addEventListener("change", () => {
      syncWorkspaceFromInputs();
      renderPromptOutputs();
      markWorkspaceDirty();
    });
  });
}

function normalizeFactFields(savedFields, product, skus, attributes) {
  const savedByKey = new Map((Array.isArray(savedFields) ? savedFields : []).map((field) => [field.key, field]));
  return factFieldDefinitions.map((definition) => {
    const saved = savedByKey.get(definition.key) || {};
    const suggestedValue = inferFactFieldValue(definition, product, skus, attributes);
    const value = saved.value !== undefined ? saved.value : suggestedValue;
    const status =
      saved.status ||
      (String(value || "").trim() ? "suggested" : definition.key === "usage_scene" || definition.key === "target_audience" ? "suggested" : "missing");
    return {
      key: definition.key,
      label: definition.label,
      uses: definition.uses || [],
      value: value || "",
      status,
      source: saved.source || definition.source || "collected",
      updatedAt: saved.updatedAt || ""
    };
  });
}

function inferFactFieldValue(definition, product, skus, attributes) {
  const selectedSku =
    skus.find((sku) => String(sku.sourceSkuId || sku.skuName || "") === String(state.workspace?.selectedSkuId || "")) ||
    skus[0] ||
    {};
  const attrMap = new Map((attributes || []).map((item) => [String(item.name || "").trim(), String(item.value || "").trim()]));
  const attrValue = (names = []) => names.map((name) => attrMap.get(name)).find((value) => value);

  if (definition.key === "product_type") return inferProductType(product.title || "");
  if (definition.key === "sku_name") return selectedSku.skuName || selectedSku.sourceSkuId || "";
  if (definition.key === "product_weight") return selectedSku.weightGram ? `${selectedSku.weightGram}g` : "";
  if (definition.key === "product_size") {
    if (selectedSku.lengthCm || selectedSku.widthCm || selectedSku.heightCm) {
      return `${selectedSku.lengthCm || 0} x ${selectedSku.widthCm || 0} x ${selectedSku.heightCm || 0} cm`;
    }
    return attrValue(definition.attributeNames) || "";
  }
  if (definition.key === "usage_scene") return state.workspace?.usageScene || "";
  if (definition.key === "target_audience") return state.workspace?.targetAudience || "";
  if (definition.key === "function") return inferProductFunction(product.title || "");
  return attrValue(definition.attributeNames) || "";
}

function inferProductType(title) {
  const text = String(title || "");
  const matches = text.match(/([\u4e00-\u9fa5A-Za-z0-9]+(?:钥匙扣|挂件|坐垫|靠垫|笔筒|书挡|冰箱贴|贴纸|相册|项链|手链|玩具|摆件|杯|盒|架|垫))/);
  return matches ? matches[1] : text.slice(0, 28);
}

function inferProductFunction(title) {
  const text = String(title || "");
  const keywords = ["装饰", "收纳", "支撑", "防滑", "解压", "挂饰", "礼品", "定制", "防窥", "照明", "保护"];
  return keywords.filter((keyword) => text.includes(keyword)).join("、");
}

function renderFactFields() {
  const fields = state.workspace?.factFields || [];
  const fieldByKey = new Map(fields.map((field) => [field.key, field]));
  updateFactFieldMeta();
  elements.factFieldGrid.innerHTML = factPurposeDefinitions
    .map(
      (group) => `
        <section class="fact-purpose-card" data-purpose="${escapeAttr(group.key)}">
          <div class="fact-purpose-head">
            <div>
              <strong>${escapeHtml(group.title)}</strong>
              <p>${escapeHtml(group.description)}</p>
            </div>
            <span>${escapeHtml(getPurposeConfirmedMeta(group.fields, fieldByKey))}</span>
          </div>
          <div class="fact-purpose-fields">
            ${group.fields
              .map((key) => renderFactFieldCard(fieldByKey.get(key)))
              .filter(Boolean)
              .join("")}
          </div>
        </section>`
    )
    .join("");
  elements.factFieldGrid.querySelectorAll("[data-fact-field]").forEach((control) => {
    control.addEventListener("input", updateFactFieldFromControl);
    control.addEventListener("change", updateFactFieldFromControl);
  });
  elements.factFieldGrid.querySelectorAll("[data-action='confirm-fact-field']").forEach((button) => {
    button.addEventListener("click", () => confirmFactField(button.dataset.key));
  });
  syncConfirmedFactsToTextarea();
}

function getPurposeConfirmedMeta(keys, fieldByKey) {
  const relevantFields = keys.map((key) => fieldByKey.get(key)).filter(Boolean);
  const confirmedCount = relevantFields.filter((field) => ["confirmed", "edited"].includes(field.status)).length;
  const suggestedCount = relevantFields.filter((field) => field.status === "suggested").length;
  return `${confirmedCount} 已确认 · ${suggestedCount} 待确认`;
}

function renderFactFieldCard(field) {
  if (!field) return "";
  return `
    <article class="fact-field-card ${escapeAttr(field.status)}" data-key="${escapeAttr(field.key)}">
      <div class="fact-field-head">
        <strong>${escapeHtml(field.label)}</strong>
        <span>${escapeHtml(factStatusLabels[field.status] || field.status || "未采集")}</span>
      </div>
      <div class="fact-field-uses">
        ${(field.uses || []).map((use) => `<em>${escapeHtml(factPurposeLabels[use] || use)}</em>`).join("")}
      </div>
      <textarea data-fact-field="value" rows="2" placeholder="未采集到">${escapeHtml(field.value || "")}</textarea>
      <div class="fact-field-actions">
        <select data-fact-field="status">
          ${renderOptions(
            Object.entries(factStatusLabels).map(([value, label]) => [value, label]),
            field.status
          )}
        </select>
        <button type="button" data-action="confirm-fact-field" data-key="${escapeAttr(field.key)}">确认</button>
      </div>
    </article>`;
}

function updateFactFieldFromControl(event) {
  const card = event.target.closest(".fact-field-card");
  const key = card?.dataset.key;
  const field = event.target.dataset.factField;
  const index = getFactFieldIndexByKey(key);
  if (index < 0 || !field) return;
  const nextStatus = field === "value" ? "edited" : event.target.value;
  state.workspace.factFields[index] = {
    ...state.workspace.factFields[index],
    [field]: event.target.value,
    status: nextStatus,
    updatedAt: new Date().toISOString()
  };
  syncConfirmedFactsToTextarea();
  updateFactFieldCardState(key, state.workspace.factFields[index]);
  refreshSelectedImagePrompts({ updateDom: true });
  renderPromptOutputs();
  markWorkspaceDirty();
}

function updateFactFieldCardState(key, field) {
  if (!key || !field) return;
  elements.factFieldGrid.querySelectorAll(`.fact-field-card[data-key="${cssEscape(key)}"]`).forEach((card) => {
    card.className = `fact-field-card ${field.status || "missing"}`;
    const statusLabel = card.querySelector(".fact-field-head span");
    if (statusLabel) statusLabel.textContent = factStatusLabels[field.status] || field.status || "未采集";
    const textarea = card.querySelector("[data-fact-field='value']");
    if (textarea && textarea !== document.activeElement && textarea.value !== String(field.value || "")) {
      textarea.value = field.value || "";
    }
    const select = card.querySelector("[data-fact-field='status']");
    if (select && select.value !== field.status) select.value = field.status || "missing";
  });
  updateFactFieldMeta();
  renderImagePackagePlan();
}

function updateFactFieldMeta() {
  const fields = state.workspace?.factFields || [];
  const confirmedCount = fields.filter((field) => ["confirmed", "edited"].includes(field.status)).length;
  const missingCount = fields.filter((field) => field.status === "missing").length;
  elements.factFieldMeta.textContent = `${confirmedCount} 个已确认 · ${missingCount} 个未采集`;
}

function confirmFactField(key) {
  const index = getFactFieldIndexByKey(key);
  const field = state.workspace?.factFields?.[index];
  if (!field) return;
  state.workspace.factFields[index] = {
    ...field,
    status: String(field.value || "").trim() ? "confirmed" : "missing",
    updatedAt: new Date().toISOString()
  };
  syncConfirmedFactsToTextarea();
  renderFactFields();
  renderImagePackagePlan();
  refreshSelectedImagePrompts({ updateDom: true });
  renderPromptOutputs();
  markWorkspaceDirty();
}

function getFactFieldIndexByKey(key) {
  return (state.workspace?.factFields || []).findIndex((field) => field.key === key);
}

function confirmAllFactFields() {
  if (!state.workspace?.factFields) return;
  state.workspace.factFields = state.workspace.factFields.map((field) => ({
    ...field,
    status: String(field.value || "").trim() ? "confirmed" : field.status,
    updatedAt: String(field.value || "").trim() ? new Date().toISOString() : field.updatedAt
  }));
  syncConfirmedFactsToTextarea();
  renderFactFields();
  renderImagePackagePlan();
  refreshSelectedImagePrompts({ updateDom: true });
  renderPromptOutputs();
  markWorkspaceDirty();
}

function resetFactFieldsFromCollectedData() {
  if (!state.selected) return;
  state.workspace.factFields = normalizeFactFields([], state.selected, state.currentSkus || [], state.currentAttributes || []);
  syncConfirmedFactsToTextarea();
  renderFactFields();
  refreshSelectedImagePrompts({ updateDom: true });
  renderPromptOutputs();
  markWorkspaceDirty();
}

function syncConfirmedFactsToTextarea() {
  const text = buildConfirmedProductFacts(state.workspace?.factFields || []);
  state.workspace.productFacts = text;
  state.workspace.extraDetails = text;
  if (elements.productFactsInput) elements.productFactsInput.value = text;
  if (elements.confirmedFactsPreview) {
    elements.confirmedFactsPreview.textContent = text || "暂无已确认事实";
  }
}

function buildConfirmedProductFacts(fields = []) {
  return (fields || [])
    .filter((field) => ["confirmed", "edited"].includes(field.status))
    .filter((field) => String(field.value || "").trim())
    .map((field) => `${field.label}：${String(field.value || "").trim()}`)
    .join("\n");
}

function getConfirmedFactMap() {
  const fields = state.workspace?.factFields || [];
  return new Map(
    fields
      .filter((field) => ["confirmed", "edited"].includes(field.status))
      .filter((field) => String(field.value || "").trim())
      .map((field) => [field.key, field])
  );
}

function buildImagePackagePlan() {
  const confirmedMap = getConfirmedFactMap();
  const tasksByRole = (state.generationTasks || []).reduce((acc, task) => {
    const role = task.imageRole || "secondary";
    acc[role] = acc[role] || [];
    acc[role].push(task);
    return acc;
  }, {});
  const selectedByRole = (state.imageSelections || []).reduce((acc, image) => {
    if (!image.isSelected) return acc;
    const role = image.imageRole || "secondary";
    acc[role] = acc[role] || [];
    acc[role].push(image);
    return acc;
  }, {});

  return imagePackageDefinitions.map((item) => {
    const missingRequired = item.requiredFacts.filter((key) => !confirmedMap.has(key));
    const availableFacts = [...item.requiredFacts, ...item.optionalFacts].filter((key) => confirmedMap.has(key));
    const selectedImages = selectedByRole[item.role] || [];
    const status = missingRequired.length
      ? "blocked"
      : selectedImages.length
        ? "ready"
        : item.requiredFacts.length
          ? "suggested"
          : "optional";
    return {
      ...item,
      status,
      selectedCount: selectedImages.length,
      selectedImages,
      tasks: tasksByRole[item.role] || [],
      finalTask: (tasksByRole[item.role] || []).find((task) => task.isFinal),
      availableFacts,
      missingRequired
    };
  });
}

function renderImagePackagePlan() {
  if (!elements.imagePackagePlanList) return;
  const plan = buildImagePackagePlan();
  const readyCount = plan.filter((item) => item.status === "ready").length;
  const blockedCount = plan.filter((item) => item.status === "blocked").length;
  elements.imagePackagePlanMeta.textContent = `${readyCount} 项已选图 · ${blockedCount} 项缺确认事实`;
  elements.imagePackagePlanList.innerHTML = plan
    .map(
      (item) => `
        <article class="package-plan-card ${escapeAttr(item.status)}">
          <div class="package-plan-head">
            <strong>${escapeHtml(item.order)} ${escapeHtml(item.title)}</strong>
            <span>${escapeHtml(renderPackagePlanStatus(item))}</span>
          </div>
          <p>${escapeHtml(item.description)}</p>
          <div class="package-plan-facts">
            ${
              item.availableFacts.length
                ? item.availableFacts
                    .map((key) => `<em class="ok">${escapeHtml(renderFactLabel(key))}</em>`)
                    .join("")
                : `<em>暂无可用确认事实</em>`
            }
            ${item.missingRequired
              .map((key) => `<em class="missing">缺 ${escapeHtml(renderFactLabel(key))}</em>`)
              .join("")}
          </div>
          ${renderPackageSelectedImages(item)}
          ${renderPackageGenerationResults(item)}
          <div class="package-plan-actions">
            <button type="button" data-action="create-package-image" data-role="${escapeAttr(item.role)}">创作</button>
            <button type="button" data-action="download-package-images" data-role="${escapeAttr(item.role)}" ${
              item.tasks.some((task) => task.status === "succeeded" && task.resultImageUrl) ? "" : "disabled"
            }>下载图片</button>
          </div>
        </article>`
    )
    .join("");

  elements.imagePackagePlanList.querySelectorAll("[data-action='create-package-image']").forEach((button) => {
    button.addEventListener("click", () => openImageSelectionModal(button.dataset.role));
  });
  elements.imagePackagePlanList.querySelectorAll("[data-action='download-package-images']").forEach((button) => {
    button.addEventListener("click", () => downloadPackageImages(button.dataset.role));
  });
}

function renderPackageSelectedImages(item) {
  if (!item.selectedImages.length) return `<div class="package-plan-empty">还没有参考图。点击“创作”后可选参考图，也可不选直接文生图。</div>`;

  return `
    <div class="package-plan-thumbs">
      ${item.selectedImages
        .slice(0, 6)
        .map(
          (image) => `
            <button type="button" data-preview-url="${escapeAttr(image.imageUrl)}" data-preview-caption="${escapeAttr(
              `${item.title}参考图`
            )}">
              <img src="${escapeAttr(image.imageUrl)}" alt="">
            </button>`
        )
        .join("")}
      ${item.selectedImages.length > 6 ? `<span>+${item.selectedImages.length - 6}</span>` : ""}
    </div>`;
}

function renderPackageGenerationResults(item) {
  const tasks = item.tasks || [];
  if (!tasks.length) return `<div class="package-result-empty">还没有生成记录。</div>`;
  return `
    <div class="package-result-strip">
      ${tasks
        .slice(0, 8)
        .map((task) => {
          const canPreview = task.resultImageUrl && task.status === "succeeded";
          return `
            <div class="package-result ${task.isFinal ? "final" : ""} ${escapeAttr(task.status || "")}">
              ${
                canPreview
                  ? `<button type="button" data-preview-url="${escapeAttr(task.resultImageUrl)}" data-preview-caption="${escapeAttr(
                      `${item.title}生成结果`
                    )}"><img src="${escapeAttr(task.resultImageUrl)}" alt=""></button>`
                  : `<div class="package-result-placeholder">${escapeHtml(renderTaskStatus(task.status))}</div>`
              }
              <div>
                <span>${escapeHtml(renderTaskStatus(task.status))}</span>
                ${
                  canPreview
                    ? `<a href="/api/generation-tasks/${escapeAttr(task.id)}/download-image">下载</a>`
                    : ""
                }
              </div>
            </div>`;
        })
        .join("")}
    </div>`;
}

function downloadPackageImages(role) {
  const tasks = (state.generationTasks || []).filter(
    (task) => task.imageRole === role && task.status === "succeeded" && task.resultImageUrl
  );
  if (!tasks.length) {
    setStatus("这个图位还没有可下载图片", true);
    return;
  }
  tasks.forEach((task, index) => {
    setTimeout(() => {
      window.open(`/api/generation-tasks/${task.id}/download-image`, "_blank", "noopener,noreferrer");
    }, index * 180);
  });
  setStatus(`开始下载 ${tasks.length} 张图片`);
}

function renderPackagePlanStatus(item) {
  if (item.status === "ready") return `${item.selectedCount} 张已选`;
  if (item.status === "blocked") return "缺确认事实";
  if (item.status === "optional") return "可选";
  return "建议生成";
}

function renderFactLabel(key) {
  return factFieldDefinitions.find((item) => item.key === key)?.label || key;
}

function renderImageSelections(imageRows) {
  const selectionMap = new Map(state.imageSelections.map((item) => [item.imageUrl, item]));
  const rows = imageRows.map((image, index) => {
    const saved = selectionMap.get(image.imageUrl) || {};
    const imageRole = saved.imageRole || (image.groupType === "main" ? "main" : "secondary");
    const templateKey = saved.templateKey || getDefaultTemplateKeyForImageRole(imageRole);
    return {
      imageUrl: image.imageUrl,
      skuValue: image.skuValue || "",
      groupType: image.groupType || image.imageType || "raw",
      isSelected: Boolean(saved.isSelected),
      imageRole,
      templateKey,
      userNote: saved.userNote || "",
      promptText: saved.promptText || "",
      sortOrder: saved.sortOrder ?? index
    };
  });
  state.imageSelections = rows;
  state.manualReferenceImageUrls = state.manualReferenceImageUrls.filter((url) => rows.some((row) => row.imageUrl === url));
  updateImageSelectionSummary();

  if (!rows.length) {
    elements.imageSelectionList.innerHTML = `<p class="muted">暂无可选图片。</p>`;
    renderManualReferenceGrid(rows);
    return;
  }

  const activeRole = state.activeImagePackageRole || "";
  const activeDefinition = imagePackageDefinitions.find((item) => item.role === activeRole);
  const activeSelectedRows = activeRole
    ? rows.filter((row) => row.isSelected && row.imageRole === activeRole)
    : rows.filter((row) => row.isSelected);

  elements.imageSelectionList.innerHTML = `
    ${activeDefinition ? renderPackageModalComposer(activeDefinition) : ""}
    <section class="image-pick-section">
      <div class="section-title compact">
        <div>
          <h4>${escapeHtml(activeDefinition ? `${activeDefinition.order} ${activeDefinition.title}` : "统一图片素材库")}</h4>
          <span data-secondary-count>${
            activeDefinition
              ? `${activeSelectedRows.length} 张参考图已选`
              : `${rows.filter((row) => row.isSelected && row.imageRole !== "main").length} 张附图已选`
          }</span>
        </div>
        <div class="mini-actions">
          <button type="button" data-action="clear-active-role">${activeDefinition ? "清空本图位" : "取消所有已选择"}</button>
        </div>
      </div>
      <div class="image-pick-grid">
        ${rows.map((row, index) => renderImagePickCard(row, index)).join("")}
      </div>
    </section>`;

  elements.imageSelectionList.querySelectorAll("[data-action='assign-package-reference']").forEach((button) => {
    button.addEventListener("click", () => assignImageToPackageRole(Number(button.dataset.index), button.dataset.role));
  });
  elements.imageSelectionList.querySelector("[data-action='generate-package-composer']")?.addEventListener("click", () => {
    generatePackageFromComposer(activeRole);
  });
  elements.imageSelectionList.querySelectorAll("[data-action='toggle-reference']").forEach((button) => {
    button.addEventListener("click", () => toggleManualReferenceImage(Number(button.dataset.index)));
  });
  elements.imageSelectionList.querySelector("[data-action='clear-active-role']")?.addEventListener("click", clearActivePackageRoleImages);

  elements.imageSelectionList.querySelectorAll("[data-field]:not([data-field='packageComposerPrompt'])").forEach((input) => {
    input.addEventListener("input", updateImageSelectionFromControl);
    input.addEventListener("change", updateImageSelectionFromControl);
  });
  const composerTextarea = elements.imageSelectionList.querySelector("[data-field='packageComposerPrompt']");
  if (composerTextarea && activeRole) {
    composerTextarea.addEventListener("input", (event) => {
      event.stopPropagation();
      state.packageComposerPrompts[activeRole] = composerTextarea.value;
      state.packageComposerScrollTops[activeRole] = composerTextarea.scrollTop || 0;
    });
    composerTextarea.addEventListener("keydown", (event) => {
      event.stopPropagation();
    });
    requestAnimationFrame(() => {
      composerTextarea.scrollTop = state.packageComposerScrollTops[activeRole] || 0;
    });
    composerTextarea.addEventListener("scroll", () => {
      state.packageComposerScrollTops[activeRole] = composerTextarea.scrollTop;
    });
    composerTextarea.addEventListener(
      "wheel",
      (event) => {
        event.stopPropagation();
      },
      { passive: true }
    );
  }

  initCopyButtonsForPromptTextareas(elements.imageSelectionList);
  renderManualReferenceGrid(rows);
}

function renderPackageModalComposer(definition) {
  const prompt = renderTemplateByKey(getDefaultTemplateKeyForImageRole(definition.role), {
    ...buildTemplateValues(),
    image_note: "",
    image_role: renderImageRole(definition.role)
  });
  const value = state.packageComposerPrompts[definition.role] || prompt;
  const isGenerating = state.generatingPackageRoles.has(definition.role);
  return `
    <section class="package-modal-free-create">
      <div>
        <strong>${escapeHtml(definition.title)}创作</strong>
        <p>上方可以选择参考图。选择参考图后是图生图；不选择参考图就是文生图。提示词可直接改。</p>
      </div>
      <textarea rows="8" data-no-auto-resize="true" data-role="${escapeAttr(
        definition.role
      )}" data-field="packageComposerPrompt" placeholder="当前图位提示词">${escapeHtml(value)}</textarea>
      <button type="button" data-action="generate-package-composer" ${isGenerating ? "disabled" : ""}>${
        isGenerating ? "正在生成中..." : "开始创作"
      }</button>
    </section>`;
}

function updateImageSelectionSummary() {
  const selectedCount = state.imageSelections.filter((row) => row.isSelected).length;
  const readyPackageCount = buildImagePackagePlan().filter((item) => item.status === "ready").length;
  elements.imageSelectionMeta.textContent = `${readyPackageCount} 个图包位已配置 · ${selectedCount} 张参考图`;
  const secondaryCounter = elements.imageSelectionList.querySelector("[data-secondary-count]");
  if (secondaryCounter) {
    const activeRole = state.activeImagePackageRole || "";
    const activeCount = state.imageSelections.filter((row) => row.isSelected && row.imageRole === activeRole).length;
    secondaryCounter.textContent = activeRole ? `${activeCount} 张参考图已选` : `${selectedCount} 张已选`;
  }
  renderManualReferenceGrid();
  renderImagePackagePlan();
}

function openImageSelectionModal(role = "") {
  state.activeImagePackageRole = role || "";
  const definition = imagePackageDefinitions.find((item) => item.role === state.activeImagePackageRole);
  if (elements.imageSelectionModalHint) {
    elements.imageSelectionModalHint.textContent = definition
      ? `正在为「${definition.order} ${definition.title}」选择参考图。可多选，选中后会自动生成该图位提示词。`
      : "选择参考图；已选图片的提示词也在这里编辑。";
  }
  renderImageSelections(getAvailableImageRows());
  elements.imageSelectionModal.hidden = false;
}

function closeImageSelectionModal() {
  state.activeImagePackageRole = "";
  elements.imageSelectionModal.hidden = true;
  renderImagePackagePlan();
}

function renderImagePickCard(row, index) {
  const activeRole = state.activeImagePackageRole || "";
  const activeDefinition = imagePackageDefinitions.find((item) => item.role === activeRole);
  const isActiveSelected = Boolean(activeRole && row.isSelected && row.imageRole === activeRole);
  const isMain = row.isSelected && row.imageRole === "main";
  const isSecondary = row.isSelected && row.imageRole !== "main";
  const isReference = activeDefinition ? isActiveSelected : state.manualReferenceImageUrls.includes(row.imageUrl);
  return `
    <div class="image-pick-card ${row.isSelected ? "selected" : ""} ${isActiveSelected ? "active-package-selected" : ""} ${isMain ? "as-main" : ""} ${
      isReference ? "as-reference" : ""
    }" data-index="${index}">
      <button type="button" data-preview-url="${escapeAttr(row.imageUrl)}" data-preview-caption="${escapeAttr(
        row.skuValue || row.groupType
      )}">
        <img src="${escapeAttr(row.imageUrl)}" alt="">
      </button>
      <div class="image-pick-card-actions">
        ${
          activeDefinition
            ? ""
            : `<button class="pick-action primary-pick-action" type="button" data-action="assign-package-reference" data-index="${index}" data-role="${escapeAttr(
                row.groupType === "main" ? "main" : "secondary"
              )}">
                ${isMain ? "当前主图" : isSecondary ? "已选附图" : "选为参考图"}
              </button>`
        }
        <button class="pick-action reference-action" type="button" data-action="toggle-reference" data-index="${index}">
          ${isReference ? "已选参考" : activeDefinition ? `选为${activeDefinition.title}` : "选为参考"}
        </button>
      </div>
    </div>`;
}

function setManualGenerationMode(mode) {
  state.manualGenerationMode = mode === "generate" ? "generate" : "edit";
  if (state.manualGenerationMode !== "generate") state.manualPackageRole = "";
  if (!elements.manualImageModeButton || !elements.manualTextModeButton) return;
  elements.manualImageModeButton.classList.toggle("active", state.manualGenerationMode === "edit");
  elements.manualTextModeButton.classList.toggle("active", state.manualGenerationMode === "generate");
  elements.manualReferenceWrap.hidden = state.manualGenerationMode === "generate";
  elements.manualGenerationHint.textContent =
    state.manualGenerationMode === "generate"
      ? "当前模式：文生图，只使用你手写的提示词。"
      : "当前模式：图生图，需要至少选择 1 张参考图，可多选。";
}

function renderManualReferenceGrid(rows = state.imageSelections) {
  if (!elements.manualReferenceGrid || !elements.manualReferenceMeta) return;
  const imageRows = (rows || []).filter((row) => row.imageUrl);
  const selectedRows = state.manualReferenceImageUrls
    .map((url) => imageRows.find((row) => row.imageUrl === url))
    .filter(Boolean);
  if (!imageRows.length) {
    elements.manualReferenceGrid.innerHTML = `<button class="button secondary" type="button" disabled>暂无参考图</button>`;
    elements.manualReferenceMeta.textContent = "无参考图";
    return;
  }

  elements.manualReferenceMeta.textContent = selectedRows.length ? `已选择 ${selectedRows.length} 张参考图` : "请选择参考图";
  elements.manualReferenceGrid.innerHTML = `
    <div class="manual-reference-summary">
      ${
        selectedRows.length
          ? `<div class="manual-reference-thumbs">
              ${selectedRows
                .slice(0, 5)
                .map(
                  (row) => `
                    <button type="button" data-preview-url="${escapeAttr(row.imageUrl)}" data-preview-caption="${escapeAttr(
                      row.skuValue || "自由创作参考图"
                    )}">
                      <img src="${escapeAttr(row.imageUrl)}" alt="">
                    </button>`
                )
                .join("")}
            </div>
            <div>
              <strong>当前参考图 ${selectedRows.length} 张</strong>
              <p>${escapeHtml(
                selectedRows
                  .slice(0, 3)
                  .map((row) => row.skuValue || renderImageRole(row.imageRole || row.groupType || "raw"))
                  .join(" / ")
              )}${selectedRows.length > 3 ? "..." : ""}</p>
            </div>`
          : `<div><strong>还没有选择参考图</strong><p>点击右侧按钮，从统一图片素材库中选择。</p></div>`
      }
      <button class="button secondary" type="button" data-action="open-reference-picker">选择参考图</button>
    </div>`;

  elements.manualReferenceGrid
    .querySelector("[data-action='open-reference-picker']")
    ?.addEventListener("click", openImageSelectionModal);
}

function renderSelectedPromptEditor(row, index) {
  return `
    <details class="image-choice compact-choice prompt-accordion" data-index="${index}">
      <summary>
        <span class="prompt-summary-thumb"><img src="${escapeAttr(row.imageUrl)}" alt=""></span>
        <span class="prompt-summary-copy">
          <strong>${escapeHtml(renderImageRole(row.imageRole))}</strong>
          <em>${escapeHtml(row.skuValue || row.groupType || "已选图片")}</em>
        </span>
      </summary>
      <div class="image-choice-body">
        <button class="image-choice-preview" type="button" data-preview-url="${escapeAttr(row.imageUrl)}" data-preview-caption="${escapeAttr(
          row.skuValue || row.groupType
        )}">查看原图</button>
        <div class="mini-grid">
          <label>
            <span>用途</span>
            <select data-field="imageRole">
              ${renderOptions(imageRoleOptions, row.imageRole)}
            </select>
          </label>
          <label>
            <span>模板</span>
            <select data-field="templateKey">
              ${renderOptions(
                state.templates
                  .filter((template) => template.type.startsWith("image"))
                  .map((template) => [template.key, template.name]),
                row.templateKey
              )}
            </select>
          </label>
        </div>
        <label>
          <span>本图补充说明</span>
          <textarea data-field="userNote" rows="2" placeholder="例如：强调尺寸图、使用场景、不要改颜色">${escapeHtml(
            row.userNote
          )}</textarea>
        </label>
        <label>
          <span>图片提示词</span>
          <textarea data-field="promptText" rows="5">${escapeHtml(row.promptText)}</textarea>
        </label>
      </div>
    </details>`;
}

function renderTemplates() {
  elements.templateList.innerHTML = sortPromptTemplatesForWorkbench(state.templates)
    .map(
      (template) => `
        <div id="template-${escapeAttr(template.key)}" class="template-editor" data-key="${escapeAttr(template.key)}">
          <div class="template-head">
            <strong>${escapeHtml(template.name)}</strong>
            <span>${escapeHtml(renderTemplateTypeLabel(template))}</span>
            <button type="button" data-action="save-template">保存模板</button>
          </div>
          ${renderTemplateVariableStatus(template)}
          <label class="template-block">
            <span>模板内容</span>
            <textarea rows="10" data-field="content">${escapeHtml(template.content)}</textarea>
          </label>
          <label class="template-block">
            <span>当前商品预览</span>
            <textarea rows="8" data-field="preview" readonly>${escapeHtml(renderTemplate(template.content, buildTemplateValues()))}</textarea>
          </label>
        </div>`
    )
    .join("");

  elements.templateList.querySelectorAll("[data-action='save-template']").forEach((button) => {
    button.addEventListener("click", saveTemplate);
  });
  elements.templateList.querySelectorAll("[data-field='content']").forEach((textarea) => {
    textarea.addEventListener("input", updateTemplatePreviewFromEditor);
  });
  initCopyButtonsForPromptTextareas(elements.templateList);
}

function sortPromptTemplatesForWorkbench(templates) {
  const imageOrder = Object.values(imageRoleTemplateKeys);
  const score = (template) => {
    const imageIndex = imageOrder.indexOf(template.key);
    if (imageIndex >= 0) return 100 + imageIndex;
    if (template.key === "product_facts") return 10;
    if (template.key === "ozon_title") return 20;
    if (template.key === "ozon_description") return 30;
    return 1000;
  };
  return [...(templates || [])].sort((a, b) => score(a) - score(b) || String(a.name).localeCompare(String(b.name)));
}

function renderTemplateTypeLabel(template) {
  const role = Object.entries(imageRoleTemplateKeys).find(([, key]) => key === template.key)?.[0];
  const definition = imagePackageDefinitions.find((item) => item.role === role);
  if (definition) return `${definition.order} ${definition.title}`;
  return template.type || "template";
}

function renderPromptOutputs() {
  const values = buildTemplateValues();
  elements.titlePromptOutput.value = renderTemplateByKey("ozon_title", values);
  elements.descriptionPromptOutput.value = renderTemplateByKey("ozon_description", values);
}

function renderTemplateVariableStatus(template) {
  const variables = extractTemplateVariables(template.content);
  const declaredVariables = template.variables || [];
  const allVariables = [...new Set([...declaredVariables, ...variables])];
  if (!allVariables.length) {
    return `<div class="template-vars muted">无变量</div>`;
  }

  return `<div class="template-vars">${allVariables
    .map((key) => {
      const source = templateVariableSources[key];
      const className = source ? "" : "invalid";
      const helpText = source || "无效变量，页面没有对应数据来源";
      return `<span class="${className}" title="${escapeAttr(helpText)}">{{${escapeHtml(key)}}}<em>${escapeHtml(helpText)}</em></span>`;
    })
    .join("")}</div>`;
}

function updateTemplatePreviewFromEditor(event) {
  const editor = event.target.closest(".template-editor");
  if (!editor) return;
  const preview = editor.querySelector("[data-field='preview']");
  if (preview) preview.value = renderTemplate(event.target.value, buildTemplateValues());
}

function refreshTemplatePreviews() {
  const values = buildTemplateValues();
  elements.templateList.querySelectorAll(".template-editor").forEach((editor) => {
    const content = editor.querySelector("[data-field='content']");
    const preview = editor.querySelector("[data-field='preview']");
    if (content && preview) preview.value = renderTemplate(content.value, values);
  });
}

function renderTags(product, skus, images, attributes) {
  const tags = [
    { text: product.shopLocation || "未知地区", good: Boolean(product.shopLocation) },
    { text: product.soldCountText ? `销量 ${product.soldCountText}` : "未识别销量", good: Boolean(product.soldCountText) },
    { text: skus.length ? `有 SKU` : "缺 SKU", good: skus.length > 0 },
    { text: images.length ? `有图片` : "缺图片", good: images.length > 0 },
    { text: attributes.length ? `有属性` : "缺属性", good: attributes.length > 0 }
  ];

  return tags
    .map((tag) => `<span class="tag ${tag.good ? "good" : ""}">${escapeHtml(tag.text)}</span>`)
    .join("");
}

function renderFacts(product) {
  const facts = [
    ["商品 ID", product.sourceProductId],
    ["页面链接", product.sourceUrl],
    ["规范链接", product.canonicalUrl],
    ["店铺", product.shopName || product.shopCompanyName || product.shopLoginId],
    ["店铺账号", product.shopLoginId],
    ["地点", product.shopLocation],
    ["店龄", product.shopYears],
    ["起批量", product.minOrderQuantity],
    ["销量", product.soldCountText],
    ["复购率", product.repurchaseRateText],
    ["更新时间", formatDate(product.updatedAt)]
  ];

  return facts
    .filter(([, value]) => value !== undefined && value !== null && value !== "")
    .map(([label, value]) => {
      const text = String(value);
      const content = /^https?:\/\//.test(text)
        ? `<a href="${escapeAttr(text)}" target="_blank" rel="noreferrer">${escapeHtml(text)}</a>`
        : escapeHtml(text);
      return `<div class="fact"><span>${escapeHtml(label)}</span><p>${content}</p></div>`;
    })
    .join("");
}

function renderImageGroup(title, rows) {
  const uniqueRows = dedupeImageRows(rows);
  if (!uniqueRows.length) {
    return `
      <div class="image-group">
        <h4>${escapeHtml(title)} 0</h4>
        <p class="muted">暂无图片。</p>
      </div>`;
  }

  return `
    <div class="image-group">
      <h4>${escapeHtml(title)} ${uniqueRows.length}</h4>
      <div class="image-grid">
        ${uniqueRows
          .map(
            (image) => `
              <button type="button" data-preview-url="${escapeAttr(image.imageUrl)}" data-preview-caption="${escapeAttr(
                image.skuValue || title
              )}" title="${escapeAttr(
                image.skuValue || image.imageUrl
              )}">
                <img src="${escapeAttr(image.imageUrl)}" alt="">
              </button>`
          )
          .join("")}
      </div>
    </div>`;
}

function renderSkuTable(skus) {
  if (!skus.length) return `<p class="muted">暂无 SKU 数据。</p>`;

  return `
    <table>
      <thead>
        <tr>
          <th>图片</th>
          <th>SKU</th>
          <th>属性</th>
          <th>价格</th>
          <th>库存</th>
          <th>重量</th>
          <th>尺寸</th>
          <th>源 SKU</th>
        </tr>
      </thead>
      <tbody>
        ${skus
          .map(
            (sku) => `
              <tr>
                <td>${
                  sku.imageUrl
                    ? `<button class="sku-image-button" type="button" data-preview-url="${escapeAttr(
                        sku.imageUrl
                      )}" data-preview-caption="${escapeAttr(sku.skuName || sku.sourceSkuId || "SKU 图片")}">
                          <img class="sku-image" src="${escapeAttr(sku.imageUrl)}" alt="">
                        </button>`
                    : `<span class="muted">无</span>`
                }</td>
                <td><strong>${escapeHtml(sku.skuName || "-")}</strong></td>
                <td>${renderSkuAttributes(sku.attributes)}</td>
                <td>${formatPrice(sku.price)}</td>
                <td>${sku.stock ?? "-"}</td>
                <td>${sku.weightGram ? `${escapeHtml(sku.weightGram)}g` : "-"}</td>
                <td>${formatDimensions(sku)}</td>
                <td>${escapeHtml(sku.sourceSkuId || "-")}</td>
              </tr>`
          )
          .join("")}
      </tbody>
    </table>`;
}

function renderSkuAttributes(attributes) {
  if (!attributes || typeof attributes !== "object") return "-";
  const pairs = Object.entries(attributes);
  if (!pairs.length) return "-";
  return pairs.map(([key, value]) => `${escapeHtml(key)}：${escapeHtml(value)}`).join("<br>");
}

function renderAttributes(attributes) {
  if (!attributes.length) return `<p class="muted">暂无商品属性。</p>`;
  return attributes
    .map(
      (item) => `
        <div class="attribute">
          <span>${escapeHtml(item.name || "-")}</span>
          <p>${escapeHtml(item.value || "-")}</p>
        </div>`
    )
    .join("");
}

function updateImageSelectionFromControl(event) {
  if (event.target.dataset.field === "packageComposerPrompt") {
    const role = state.activeImagePackageRole || "";
    if (role) state.packageComposerPrompts[role] = event.target.value;
    if (role) state.packageComposerScrollTops[role] = event.target.scrollTop || 0;
    return;
  }

  const row = event.target.closest(".image-choice");
  if (!row) return;
  const index = Number(row.dataset.index);
  const field = event.target.dataset.field;
  if (!state.imageSelections[index] || !field) return;
  state.imageSelections[index][field] =
    event.target.type === "checkbox" ? event.target.checked : event.target.value;

  if (field === "imageRole" && event.target.value === "main") {
    state.imageSelections = state.imageSelections.map((image, currentIndex) =>
      currentIndex === index
        ? image
        : image.imageRole === "main"
          ? {
              ...image,
              isSelected: false,
              imageRole: "secondary",
              templateKey: "ozon_secondary_image",
              promptText: ""
            }
          : image
    );
    state.imageSelections[index].isSelected = true;
    state.imageSelections[index].templateKey = "ozon_main_image";
    const templateSelect = row.querySelector("[data-field='templateKey']");
    if (templateSelect) templateSelect.value = "ozon_main_image";
  }
  if (field === "imageRole" && event.target.value !== "main") {
    state.imageSelections[index].templateKey = getDefaultTemplateKeyForImageRole(event.target.value);
    const templateSelect = row.querySelector("[data-field='templateKey']");
    if (templateSelect) templateSelect.value = state.imageSelections[index].templateKey;
  }

  if (field !== "promptText") {
    state.imageSelections[index].promptText = renderPromptForImage(state.imageSelections[index]);
    const promptInput = row.querySelector("[data-field='promptText']");
    if (promptInput) promptInput.value = state.imageSelections[index].promptText;
  }

  updateImageSelectionSummary();
  renderImagePackagePlan();
  markWorkspaceDirty();
}

function assignImageToPackageRole(index, role) {
  const image = state.imageSelections[index];
  const targetRole = role || "secondary";
  if (!image) return;
  const composerPrompt = getPackageComposerPrompt();
  if (targetRole) state.packageComposerPrompts[targetRole] = composerPrompt;

  state.imageSelections = state.imageSelections.map((item, currentIndex) => {
    if (targetRole === "main" && currentIndex !== index && item.imageRole === "main") {
      return {
        ...item,
        isSelected: false,
        imageRole: "secondary",
        templateKey: getDefaultTemplateKeyForImageRole("secondary"),
        promptText: ""
      };
    }
    if (currentIndex !== index) return item;
    const next = {
      ...item,
      isSelected: true,
      imageRole: targetRole,
      templateKey: getDefaultTemplateKeyForImageRole(targetRole),
      promptText: composerPrompt || item.promptText
    };
    return {
      ...next,
      promptText: next.promptText || renderPromptForImage(next)
    };
  });

  rerenderImageSelectionsPreservingScroll();
  renderImagePackagePlan();
  markWorkspaceDirty();
}

function getPackageComposerPrompt() {
  return String(elements.imageSelectionList.querySelector("[data-field='packageComposerPrompt']")?.value || "").trim();
}

function clearActivePackageRoleImages() {
  const activeRole = state.activeImagePackageRole || "";
  if (!activeRole) {
    clearSecondaryImages();
    return;
  }

  state.imageSelections = state.imageSelections.map((image) => {
    if (image.imageRole !== activeRole) return image;
    return {
      ...image,
      isSelected: false,
      promptText: ""
    };
  });
  rerenderImageSelectionsPreservingScroll();
  renderImagePackagePlan();
  markWorkspaceDirty();
}

function startFreeCreationForPackage(role) {
  const definition = imagePackageDefinitions.find((item) => item.role === role);
  if (!definition) return;
  state.manualPackageRole = role;
  setManualGenerationMode("generate");
  state.manualPackageRole = role;
  elements.manualGenerationPromptInput.placeholder = `自由创作：${definition.order} ${definition.title}。请写清画面、风格、俄文文案和不要添加的内容。`;
  const prompt = renderTemplateByKey(getDefaultTemplateKeyForImageRole(role), {
    ...buildTemplateValues(),
    image_note: `自由创作 ${definition.title}`,
    image_role: renderImageRole(role)
  });
  if (!elements.manualGenerationPromptInput.value.trim()) {
    elements.manualGenerationPromptInput.value = prompt;
    autoResizeTextarea(elements.manualGenerationPromptInput);
  }
  elements.manualGenerationPromptInput.focus();
  elements.manualGenerationPromptInput.scrollIntoView({ behavior: "smooth", block: "center" });
  setStatus(`已切到自由创作：${definition.title}`);
}

function selectMainImage(index) {
  if (!state.imageSelections[index]) return;
  state.imageSelections = state.imageSelections.map((image, currentIndex) => {
    if (currentIndex === index) {
      return {
        ...image,
        isSelected: true,
        imageRole: "main",
        templateKey: "ozon_main_image",
        promptText: renderPromptForImage({ ...image, imageRole: "main", templateKey: "ozon_main_image" })
      };
    }
    if (image.imageRole === "main") {
      return {
        ...image,
        isSelected: false,
        imageRole: "secondary",
        templateKey: getDefaultTemplateKeyForImageRole("secondary"),
        promptText: ""
      };
    }
    return image;
  });
  renderImageSelections(state.imageSelections.map((item) => ({ ...item, groupType: item.groupType || item.imageRole })));
  markWorkspaceDirty();
}

function toggleSecondaryImage(index, checked) {
  const image = state.imageSelections[index];
  if (!image) return;
  if (image.imageRole === "main") return;
  state.imageSelections[index] = {
    ...image,
    isSelected: checked,
    imageRole: "secondary",
    templateKey: checked ? getDefaultTemplateKeyForImageRole("secondary") : image.templateKey,
    promptText: checked
      ? renderPromptForImage({ ...image, imageRole: "secondary", templateKey: getDefaultTemplateKeyForImageRole("secondary") })
      : image.promptText
  };
  updateSecondaryImagePickCard(index);
  updateImageSelectionSummary();
  markWorkspaceDirty();
}

function toggleManualReferenceImage(index) {
  const image = state.imageSelections[index];
  if (!image?.imageUrl) return;
  const activeRole = state.activeImagePackageRole || "";
  if (activeRole) {
    const isSelectedForRole = image.isSelected && image.imageRole === activeRole;
    const nextImage = {
      ...image,
      isSelected: !isSelectedForRole,
      imageRole: activeRole,
      templateKey: getDefaultTemplateKeyForImageRole(activeRole),
      promptText: !isSelectedForRole ? getPackageComposerPrompt() || image.promptText || renderPromptForImage({ ...image, imageRole: activeRole }) : ""
    };
    state.imageSelections[index] = nextImage;
    rerenderImageSelectionsPreservingScroll();
    renderImagePackagePlan();
    markWorkspaceDirty();
    return;
  }
  const exists = state.manualReferenceImageUrls.includes(image.imageUrl);
  state.manualReferenceImageUrls = exists
    ? state.manualReferenceImageUrls.filter((url) => url !== image.imageUrl)
    : [...state.manualReferenceImageUrls, image.imageUrl];
  elements.imageSelectionList.querySelectorAll(".image-pick-card").forEach((card) => {
    const row = state.imageSelections[Number(card.dataset.index)];
    const isReference = row?.imageUrl && state.manualReferenceImageUrls.includes(row.imageUrl);
    card.classList.toggle("as-reference", isReference);
    const button = card.querySelector("[data-action='toggle-reference']");
    if (button) button.textContent = isReference ? "已选参考" : "选为参考";
  });
  updateImageSelectionSummary();
  markWorkspaceDirty();
}

function selectAllSecondaryImages() {
  state.imageSelections = state.imageSelections.map((image) => {
    if (image.imageRole === "main") return image;
    return {
      ...image,
      isSelected: true,
      imageRole: "secondary",
      templateKey: getDefaultTemplateKeyForImageRole("secondary"),
      promptText: renderPromptForImage({
        ...image,
        imageRole: "secondary",
        templateKey: getDefaultTemplateKeyForImageRole("secondary")
      })
    };
  });
  rerenderImageSelectionsPreservingScroll();
  markWorkspaceDirty();
}

function clearSecondaryImages() {
  state.imageSelections = state.imageSelections.map((image) => {
    if (image.imageRole === "main") return image;
    return {
      ...image,
      isSelected: false,
      imageRole: "secondary",
      templateKey: getDefaultTemplateKeyForImageRole("secondary"),
      promptText: ""
    };
  });
  rerenderImageSelectionsPreservingScroll();
  markWorkspaceDirty();
}

function updateSecondaryImagePickCard(index) {
  const image = state.imageSelections[index];
  const card = elements.imageSelectionList.querySelector(`.image-pick-card[data-index="${index}"]`);
  if (!image || !card) return;
  const isSelected = Boolean(image.isSelected && image.imageRole !== "main");
  card.classList.toggle("selected", isSelected);
  const input = card.querySelector("[data-action='toggle-secondary']");
  const label = card.querySelector(".pick-check span");
  if (input) input.checked = isSelected;
  if (label) label.textContent = isSelected ? "已选附图" : "选为附图";
}

function rerenderImageSelectionsPreservingScroll() {
  const listScrollTop = elements.imageSelectionList?.scrollTop || 0;
  const sectionScrollTops = [...elements.imageSelectionList.querySelectorAll(".image-pick-grid")].map((grid) => grid.scrollTop || 0);
  const composer = elements.imageSelectionList.querySelector("[data-field='packageComposerPrompt']");
  const composerScrollTop = composer?.scrollTop || 0;
  const composerSelectionStart = composer?.selectionStart ?? null;
  const composerSelectionEnd = composer?.selectionEnd ?? null;
  const pageScrollY = window.scrollY;
  if (state.activeImagePackageRole) {
    state.packageComposerScrollTops[state.activeImagePackageRole] = composerScrollTop;
  }
  renderImageSelections(state.imageSelections.map((item) => ({ ...item, groupType: item.groupType || item.imageRole })));
  if (elements.imageSelectionList) elements.imageSelectionList.scrollTop = listScrollTop;
  elements.imageSelectionList.querySelectorAll(".image-pick-grid").forEach((grid, index) => {
    grid.scrollTop = sectionScrollTops[index] || 0;
  });
  const nextComposer = elements.imageSelectionList.querySelector("[data-field='packageComposerPrompt']");
  if (nextComposer) {
    nextComposer.scrollTop = composerScrollTop;
    if (composerSelectionStart !== null && composerSelectionEnd !== null) {
      nextComposer.setSelectionRange(composerSelectionStart, composerSelectionEnd);
    }
  }
  window.scrollTo({ top: pageScrollY, left: window.scrollX });
}

async function saveTemplate(event) {
  const editor = event.target.closest(".template-editor");
  const key = editor?.dataset.key;
  const template = state.templates.find((item) => item.key === key);
  if (!editor || !template) return;

  const content = editor.querySelector("[data-field='content']").value;
  const variables = extractTemplateVariables(content);
  const response = await fetch(`/api/prompt-templates/${encodeURIComponent(key)}`, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ ...template, content, variables })
  });
  const payload = await response.json().catch(() => ({}));
  if (!response.ok || !payload.ok) {
    setStatus(`模板保存失败：${payload.error || `HTTP ${response.status}`}`, true);
    return;
  }

  state.templates = state.templates.map((item) => (item.key === key ? payload.item : item));
  setStatus(`模板已保存：${payload.item.name}`);
  renderTemplates();
  refreshSelectedImagePrompts({ updateDom: true });
  renderPromptOutputs();
}

async function saveWorkspace() {
  if (!state.selected || state.isSavingWorkspace) return false;
  syncWorkspaceFromInputs();
  syncImageSelectionsFromDom();
  state.isSavingWorkspace = true;
  elements.saveWorkspaceButton.disabled = true;
  elements.saveWorkspaceButton.textContent = "保存中...";
  setStatus("正在保存工作台...");

  try {
    const response = await fetch(`/api/products/${state.selected.id}/workspace`, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        workspace: state.workspace,
        imageSelections: state.imageSelections
      })
    });
    const payload = await response.json().catch(() => ({}));
    if (!response.ok || !payload.ok) {
      setStatus(`工作台保存失败：${payload.error || `HTTP ${response.status}`}`, true);
      return false;
    }
    state.workspace = payload.item || state.workspace;
    state.imageSelections = payload.imageSelections || state.imageSelections;
    renderListWorkspaceStatus(state.selected.id);
    setWorkspaceDirty(false);
    setStatus("工作台已保存到数据库");
    return true;
  } catch (error) {
    setStatus(`工作台保存失败：${error.message}`, true);
    return false;
  } finally {
    state.isSavingWorkspace = false;
    elements.saveWorkspaceButton.disabled = false;
    updateSaveWorkspaceButton();
  }
}

async function generateAiSummary(type) {
  if (!state.selected) return;
  syncWorkspaceFromInputs();
  const prerequisiteError = validateAiStep(type);
  if (prerequisiteError) {
    setStatus(prerequisiteError, true);
    return;
  }
  const configs = {
    product_facts: {
      input: elements.productFactsInput,
      button: elements.aiFactsButton,
      pending: "正在从采集信息提取可确认事实...",
      done: "AI 已提取事实建议，请逐项确认"
    },
    ozon_title: {
      input: elements.generatedTitleInput,
      button: elements.aiTitleButton,
      pending: "正在生成 Ozon 俄文标题...",
      done: "Ozon 俄文标题已生成"
    },
    ozon_description: {
      input: elements.generatedDescriptionInput,
      button: elements.aiDescriptionButton,
      pending: "正在生成 Ozon 简介...",
      done: "Ozon 简介已生成"
    }
  };
  const config = configs[type];
  if (!config) return;
  const targetInput = config.input;
  const button = config.button;
  const oldText = button.textContent;
  button.disabled = true;
  button.textContent = "生成中...";
  setStatus(config.pending);

  try {
    await saveWorkspace();
    const response = await fetch(`/api/products/${state.selected.id}/ai-summary`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ type })
    });
    const payload = await response.json().catch(() => ({}));
    if (!response.ok || !payload.ok) {
      setStatus(`AI 总结失败：${payload.error || `HTTP ${response.status}`}`, true);
      return;
    }
    if (type === "ozon_title") {
      const candidates = parseTitleCandidates(payload.text || "");
      renderTitleCandidates(candidates, payload.text || "");
      targetInput.value = candidates[0]?.ru || payload.text || "";
      setStatus(candidates.length ? `已生成 ${candidates.length} 个标题候选，请选择一个` : "标题已生成，但没有解析到候选数组");
    } else {
      targetInput.value = payload.text || "";
      if (type === "product_facts") {
        applyAiFactsToStructuredFields(payload.text || "");
        renderFactFields();
      }
      setStatus(config.done);
      if (type === "ozon_description") {
        translateGeneratedDescription(payload.text || "");
      }
    }
    syncWorkspaceFromInputs();
    refreshSelectedImagePrompts({ updateDom: true });
    renderImageSelections(state.imageSelections.map((item) => ({ ...item, groupType: item.groupType || item.imageRole })));
    refreshTemplatePreviews();
    renderPromptOutputs();
    markWorkspaceDirty();
  } catch (error) {
    setStatus(`AI 总结失败：${error.message}`, true);
  } finally {
    button.disabled = false;
    button.textContent = oldText;
  }
}

function applyAiFactsToStructuredFields(text) {
  const parsed = parseAiFactText(text);
  if (!Object.keys(parsed).length || !state.workspace?.factFields) return;
  const mapping = {
    product_size: ["尺寸", "商品尺寸"],
    product_weight: ["重量", "商品重量"],
    function: ["功能"],
    selling_points: ["特点", "卖点"],
    material: ["材质", "核心材质"]
  };

  state.workspace.factFields = state.workspace.factFields.map((field) => {
    if (["confirmed", "edited"].includes(field.status)) return field;
    const keys = mapping[field.key] || [];
    const value = keys.map((key) => parsed[key]).find(Boolean);
    if (!value) return field;
    return {
      ...field,
      value,
      status: "suggested",
      source: "ai",
      updatedAt: new Date().toISOString()
    };
  });
}

function parseAiFactText(text) {
  const result = {};
  String(text || "")
    .split(/\n+/)
    .map((line) => line.trim())
    .filter(Boolean)
    .forEach((line) => {
      const match = line.match(/^([^:：]{1,20})[:：]\s*(.+)$/);
      if (!match) return;
      result[match[1].trim()] = match[2].trim();
    });
  return result;
}

function parseTitleCandidates(text) {
  const raw = String(text || "").trim();
  if (!raw) return [];

  const normalized = raw
    .replace(/^```(?:json)?/i, "")
    .replace(/```$/i, "")
    .trim();
  const jsonText = normalized.match(/\[[\s\S]*\]/)?.[0] || normalized;

  try {
    const parsed = JSON.parse(jsonText);
    if (!Array.isArray(parsed)) return [];
    return parsed
      .map((item, index) => ({
        id: index,
        ru: String(item["俄文"] || item.ru || item.russian || "").trim(),
        zh: String(item["中文"] || item.zh || item.chinese || "").trim()
      }))
      .filter((item) => item.ru);
  } catch (_error) {
    return [];
  }
}

function renderTitleCandidates(candidates, rawText = "") {
  if (!elements.titleCandidateList) return;
  if (!candidates.length) {
    if (String(rawText || "").trim()) {
      elements.titleCandidateList.hidden = false;
      elements.titleCandidateList.innerHTML = `
        <div class="candidate-heading">
          <strong>标题候选</strong>
          <span>未识别到结构化数组</span>
        </div>
        <div class="title-candidate-empty">
          <p>AI 返回内容没有解析成 [{ "俄文": "...", "中文": "..." }] 格式。已先写入上方标题框，你可以手动调整。</p>
        </div>
      `;
      return;
    }
    elements.titleCandidateList.hidden = true;
    elements.titleCandidateList.innerHTML = "";
    return;
  }

  const selectedTitle = String(elements.generatedTitleInput.value || "").trim();
  elements.titleCandidateList.hidden = false;
  elements.titleCandidateList.innerHTML = `
    <div class="candidate-heading">
      <strong>选择一个标题</strong>
      <span>${candidates.length} 个候选</span>
    </div>
    ${candidates
      .map(
        (item, index) => `
          <button class="title-candidate ${selectedTitle === item.ru ? "selected" : ""}" type="button" data-index="${index}">
            <strong>${escapeHtml(item.ru)}</strong>
            ${item.zh ? `<span>${escapeHtml(item.zh)}</span>` : ""}
          </button>`
      )
      .join("")}
  `;

  elements.titleCandidateList.querySelectorAll("[data-index]").forEach((button) => {
    button.addEventListener("click", () => selectTitleCandidate(candidates[Number(button.dataset.index)]));
  });
}

function selectTitleCandidate(candidate) {
  if (!candidate?.ru) return;
  elements.generatedTitleInput.value = candidate.ru;
  syncWorkspaceFromInputs();
  refreshSelectedImagePrompts({ updateDom: true });
  refreshTemplatePreviews();
  renderPromptOutputs();
  markWorkspaceDirty();
  elements.titleCandidateList.querySelectorAll(".title-candidate").forEach((button) => {
    button.classList.toggle("selected", button.querySelector("strong")?.textContent === candidate.ru);
  });
  setStatus("已选择 Ozon 俄文标题");
}

function renderDescriptionTranslation(text, status = "idle") {
  if (!elements.descriptionTranslationBox) return;
  const value = String(text || "").trim();
  elements.descriptionTranslationBox.hidden = status === "idle" && !value;
  elements.descriptionTranslationBox.open = Boolean(value) || status === "loading" || status === "error";
  elements.descriptionTranslationStatus.textContent =
    status === "loading" ? "正在翻译..." : status === "error" ? "翻译失败" : value ? "已翻译" : "等待翻译";
  elements.descriptionTranslationText.textContent =
    value || (status === "loading" ? "百度翻译处理中，稍等一下。" : status === "error" ? "请稍后重试或检查百度翻译配置。" : "");
}

async function translateGeneratedDescription(text) {
  const source = String(text || "").trim();
  if (!source) {
    renderDescriptionTranslation("", "idle");
    return;
  }

  renderDescriptionTranslation("", "loading");
  try {
    const response = await fetch("/api/translate", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ text: source, from: "ru", to: "zh" })
    });
    const payload = await response.json().catch(() => ({}));
    if (!response.ok || !payload.ok) throw new Error(payload.error || `HTTP ${response.status}`);
    renderDescriptionTranslation(payload.text || "", "done");
  } catch (error) {
    renderDescriptionTranslation("", "error");
    setStatus(`简介中文翻译失败：${error.message}`, true);
  }
}

function validateAiStep(type) {
  if (type === "product_facts") {
    if (!elements.selectedSkuSelect.value) return "请先选择 SKU，再进行 AI 分析";
  }

  if (type === "ozon_title") {
    if (!String(state.workspace?.ozonCategory || "").trim()) return "请先选择 Ozon 类目，再生成标题";
    if (!buildConfirmedProductFacts(state.workspace?.factFields || [])) return "请先确认至少一个商品事实字段，再生成标题";
  }

  if (type === "ozon_description") {
    if (!String(state.workspace?.generatedTitle || "").trim()) return "请先生成或填写 Ozon 俄文标题，再生成简介";
  }

  return "";
}

async function createGenerationTasks() {
  if (!state.selected) return;
  syncWorkspaceFromInputs();
  syncImageSelectionsFromDom();
  refreshSelectedImagePrompts();

  const selectedImages = state.imageSelections.filter((image) => image.isSelected);
  if (!buildConfirmedProductFacts(state.workspace?.factFields || [])) {
    setStatus("请先确认商品事实字段，再创建生图任务", true);
    setWorkspaceTab("facts");
    return;
  }
  if (!selectedImages.length) {
    setStatus("请先选择要生成的图片", true);
    return;
  }

  const missingPrompt = selectedImages.some((image) => !String(image.promptText || "").trim());
  if (missingPrompt) {
    setStatus("存在选中图片没有最终提示词，请先检查商品事实卡、模板和图片补充说明", true);
    return;
  }

  elements.createGenerationTasksButton.disabled = true;
  elements.createGenerationTasksButton.textContent = "创建中...";
  const saved = await saveWorkspace();
  if (!saved) {
    elements.createGenerationTasksButton.disabled = false;
    elements.createGenerationTasksButton.textContent = "从图包创建任务";
    return;
  }

  try {
    const response = await fetch(`/api/products/${state.selected.id}/generation-tasks/from-selections`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ provider: "" })
    });
    const payload = await response.json().catch(() => ({}));
    if (!response.ok || !payload.ok) {
      setStatus(`任务创建失败：${payload.error || `HTTP ${response.status}`}`, true);
      return;
    }
    state.generationTasks = payload.items || [];
    renderGenerationTasks();
    setStatus(`已创建 ${payload.count || 0} 个待生图任务`);
  } catch (error) {
    setStatus(`任务创建失败：${error.message}`, true);
  } finally {
    elements.createGenerationTasksButton.disabled = false;
    elements.createGenerationTasksButton.textContent = "从图包创建任务";
  }
}

async function generatePackageRole(role) {
  if (!state.selected) return;
  syncWorkspaceFromInputs();
  syncImageSelectionsFromDom();
  refreshSelectedImagePrompts();

  const definition = imagePackageDefinitions.find((item) => item.role === role);
  const selectedImages = state.imageSelections.filter((image) => image.isSelected && image.imageRole === role);
  if (!definition) return;
  if (!buildConfirmedProductFacts(state.workspace?.factFields || [])) {
    setStatus("请先确认商品事实字段，再生成图片", true);
    setWorkspaceTab("facts");
    return;
  }
  if (!selectedImages.length) {
    setStatus(`请先为「${definition.title}」选择参考图`, true);
    return;
  }
  if (selectedImages.some((image) => !String(image.promptText || "").trim())) {
    setStatus(`「${definition.title}」存在空提示词，请先检查模板和补充说明`, true);
    return;
  }

  const saved = await saveWorkspace();
  if (!saved) return;

  try {
    setStatus(`正在创建并执行：${definition.title}`);
    const response = await fetch(`/api/products/${state.selected.id}/generation-tasks/from-role`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ imageRole: role, provider: "" })
    });
    const payload = await response.json().catch(() => ({}));
    if (!response.ok || !payload.ok) throw new Error(payload.error || `HTTP ${response.status}`);
    state.generationTasks = payload.items || [];
    renderImagePackagePlan();

    const created = payload.created || [];
    for (let index = 0; index < created.length; index += 1) {
      await runGenerationTask(created[index].id, {
        statusPrefix: `${definition.title} ${index + 1} / ${created.length}`,
        silentSuccess: true
      });
    }
    await loadGenerationTasks(state.selected.id);
    renderImagePackagePlan();
    setStatus(`${definition.title} 生成完成`);
  } catch (error) {
    setStatus(`${definition.title} 生成失败：${error.message}`, true);
  }
}

async function setFinalGeneratedImage(taskId) {
  if (!taskId) return;
  try {
    const response = await fetch(`/api/generation-tasks/${taskId}/final`, { method: "POST" });
    const payload = await response.json().catch(() => ({}));
    if (!response.ok || !payload.ok) throw new Error(payload.error || `HTTP ${response.status}`);
    state.generationTasks = payload.items || state.generationTasks;
    renderImagePackagePlan();
    setStatus("已设为当前图位最终使用图");
  } catch (error) {
    setStatus(`设置最终图失败：${error.message}`, true);
  }
}

async function generatePackageFromComposer(role) {
  if (!state.selected) return;
  const definition = imagePackageDefinitions.find((item) => item.role === role);
  const promptInput = elements.imageSelectionList.querySelector("[data-field='packageComposerPrompt']");
  const submitButton = elements.imageSelectionList.querySelector("[data-action='generate-package-composer']");
  const promptText = String(promptInput?.value || "").trim();
  const selectedImages = state.imageSelections.filter((image) => image.isSelected && image.imageRole === role);
  if (!definition) return;
  if (state.generatingPackageRoles.has(role)) return;
  if (!promptText) {
    setStatus(`请先填写「${definition.title}」提示词`, true);
    promptInput?.focus();
    return;
  }

  state.generatingPackageRoles.add(role);
  if (submitButton) {
    submitButton.disabled = true;
    submitButton.textContent = "正在生成中...";
  }

  try {
    setStatus(`正在创作：${definition.title}`);
    let response;
    if (selectedImages.length) {
      const sourceImageUrls = selectedImages.map((image) => image.imageUrl).filter(Boolean);
      response = await fetch(`/api/products/${state.selected.id}/generation-tasks/manual`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          mode: "edit",
          promptText,
          sourceImageUrl: sourceImageUrls[0] || "",
          sourceImageUrls,
          imageRole: role
        })
      });
    } else {
      response = await fetch(`/api/products/${state.selected.id}/generation-tasks/manual`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          mode: "generate",
          promptText,
          imageRole: role
        })
      });
    }
    const payload = await response.json().catch(() => ({}));
    if (!response.ok || !payload.ok) throw new Error(payload.error || `HTTP ${response.status}`);
    state.generationTasks = payload.items || [];
    const createdTasks = payload.created || (payload.createdTask ? [payload.createdTask] : state.generationTasks[0] ? [state.generationTasks[0]] : []);
    for (let index = 0; index < createdTasks.length; index += 1) {
      await runGenerationTask(createdTasks[index].id, {
        statusPrefix: `${definition.title} ${index + 1} / ${createdTasks.length}`,
        silentSuccess: true
      });
      await loadGenerationTasks(state.selected.id);
    }
    renderImagePackagePlan();
    renderImageSelections(getAvailableImageRows());
    setStatus(`${definition.title} 创作完成`);
  } catch (error) {
    setStatus(`${definition.title} 创作失败：${error.message}`, true);
  } finally {
    state.generatingPackageRoles.delete(role);
    const latestButton = elements.imageSelectionList.querySelector("[data-action='generate-package-composer']");
    if (latestButton && state.activeImagePackageRole === role) {
      latestButton.disabled = false;
      latestButton.textContent = "开始创作";
    }
  }
}

async function addManualGenerationTask() {
  if (!state.selected) return;
  const mode = state.manualGenerationMode === "generate" ? "generate" : "edit";
  const promptText = elements.manualGenerationPromptInput.value.trim();
  const sourceImageUrls = state.manualReferenceImageUrls.filter(Boolean);
  const sourceImageUrl = sourceImageUrls[0] || "";

  if (!promptText) {
    setStatus("请先填写自由创作提示词", true);
    return;
  }
  if (mode === "edit" && !sourceImageUrl) {
    setStatus("图生图需要至少选择 1 张参考图", true);
    return;
  }

  elements.addManualGenerationTaskButton.disabled = true;
  elements.addManualGenerationTaskButton.textContent = "生成中...";
  try {
    const response = await fetch(`/api/products/${state.selected.id}/generation-tasks/manual`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        mode,
        promptText,
        sourceImageUrl,
        sourceImageUrls,
        imageRole: state.manualPackageRole || ""
      })
    });
    const payload = await response.json().catch(() => ({}));
    if (!response.ok || !payload.ok) {
      setStatus(`自由创作入队失败：${payload.error || `HTTP ${response.status}`}`, true);
      return;
    }
    state.generationTasks = payload.items || [];
    const createdTask = state.generationTasks[0];
    if (createdTask?.id) {
      await runGenerationTask(createdTask.id, {
        statusPrefix: renderImageRole(createdTask.imageRole),
        silentSuccess: true
      });
      await loadGenerationTasks(state.selected.id);
    }
    renderImagePackagePlan();
    elements.manualGenerationPromptInput.value = "";
    state.manualPackageRole = "";
    autoResizeTextarea(elements.manualGenerationPromptInput);
    setStatus(`自由创作生成完成：${mode === "generate" ? "文生图" : "图生图"}`);
  } catch (error) {
    setStatus(`自由创作入队失败：${error.message}`, true);
  } finally {
    elements.addManualGenerationTaskButton.disabled = false;
    elements.addManualGenerationTaskButton.textContent = "生成图片";
  }
}

async function runAllGenerationTasks() {
  if (!state.selected) return;
  let pendingCount = getPendingGenerationTasks().length;
  if (!pendingCount) {
    setStatus("没有等待中的生图任务");
    return;
  }

  elements.runAllGenerationTasksButton.disabled = true;
  elements.runAllGenerationTasksButton.textContent = "连续执行中...";

  try {
    let started = 0;
    while (getPendingGenerationTasks().length > 0) {
      const pendingTask = getPendingGenerationTasks()[0];
      setStatus(`正在启动生图任务：${started + 1} / ${started + pendingCount}`);
      started += 1;
      await runGenerationTask(pendingTask.id, {
        statusPrefix: `连续生图 ${started} / ${started + getPendingGenerationTasks().length}`
      });
      pendingCount = getPendingGenerationTasks().length;
    }
    setStatus(`连续生图完成：已启动并等待 ${started} 个任务`);
  } catch (error) {
    setStatus(`连续执行失败：${error.message}`, true);
  } finally {
    elements.runAllGenerationTasksButton.disabled = false;
    elements.runAllGenerationTasksButton.textContent = "执行全部等待任务";
  }
}

async function clearGenerationTasks() {
  if (!state.selected) return;
  const taskCount = state.generationTasks.length;
  if (!taskCount) {
    setStatus("队列已经是空的");
    return;
  }
  if (!confirm(`确定清空当前商品的 ${taskCount} 个生图任务吗？`)) return;

  elements.clearGenerationTasksButton.disabled = true;
  elements.clearGenerationTasksButton.textContent = "清空中...";
  try {
    const response = await fetch(`/api/products/${state.selected.id}/generation-tasks`, {
      method: "DELETE"
    });
    const payload = await response.json().catch(() => ({}));
    if (!response.ok || !payload.ok) {
      setStatus(`清空队列失败：${payload.error || `HTTP ${response.status}`}`, true);
      return;
    }
    state.generationTasks = payload.items || [];
    renderGenerationTasks();
    setStatus(`已清空 ${payload.deletedCount || taskCount} 个生图任务`);
  } catch (error) {
    setStatus(`清空队列失败：${error.message}`, true);
  } finally {
    elements.clearGenerationTasksButton.disabled = false;
    elements.clearGenerationTasksButton.textContent = "清空队列";
  }
}

async function downloadGeneratedImages() {
  if (!state.selected) return;
  const succeededCount = state.generationTasks.filter((task) => task.status === "succeeded" && task.resultImageUrl).length;
  if (!succeededCount) {
    setStatus("还没有可下载的已生成图片", true);
    return;
  }

  elements.downloadGeneratedImagesButton.disabled = true;
  elements.downloadGeneratedImagesButton.textContent = "下载中...";
  setStatus(`正在下载 ${succeededCount} 张已生成图片...`);

  try {
    const tasks = state.generationTasks.filter((task) => task.status === "succeeded" && task.resultImageUrl);
    for (const [index, task] of tasks.entries()) {
      const link = document.createElement("a");
      link.href = `/api/generation-tasks/${task.id}/download-image`;
      link.download = "";
      link.style.display = "none";
      document.body.appendChild(link);
      link.click();
      link.remove();
      if (index < tasks.length - 1) await sleep(180);
    }
    setStatus(`已开始下载 ${succeededCount} 张已生成图片`);
  } catch (error) {
    setStatus(`下载失败：${error.message}`, true);
  } finally {
    elements.downloadGeneratedImagesButton.disabled = false;
    elements.downloadGeneratedImagesButton.textContent = "下载已生成图片";
    renderGenerationTasks();
  }
}

async function runGenerationTask(taskId, options = {}) {
  if (!state.selected || !taskId) return;
  const task = state.generationTasks.find((item) => String(item.id) === String(taskId));
  if (!task) {
    setStatus(`任务 #${taskId} 不存在`, true);
    return null;
  }

  setStatus(`正在启动任务 #${taskId}...`);

  try {
    const response = await fetch(`/api/generation-tasks/${taskId}/run`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ provider: "chatgpt2api" })
    });
    const payload = await response.json().catch(() => ({}));
    if (!response.ok || !payload.ok) {
      throw new Error(payload.error || `任务启动失败：HTTP ${response.status}`);
    }
    if (payload.item) applyGenerationTaskUpdate(payload.item);

    setStatus(`${options.statusPrefix || `任务 #${taskId}`} 已提交到后端，正在调用 chatgpt2api...`);
    const completedTask = await pollGenerationTaskUntilSettled(taskId, {
      statusPrefix: options.statusPrefix || `任务 #${taskId}`
    });
    if (!options.statusPrefix && !options.silentSuccess) {
      setStatus(
        completedTask?.status === "succeeded"
          ? `任务 #${taskId} 生成完成`
          : `任务 #${taskId} 执行结束：${completedTask?.status || "未知状态"}`,
        completedTask?.status === "failed"
      );
    }
    return completedTask;
  } catch (error) {
    applyLocalGenerationTaskFailure(taskId, error.message);
    setStatus(`任务执行失败：${error.message}`, true);
    return null;
  }
}

function getPendingGenerationTasks() {
  return state.generationTasks.filter((task) => task.status === "pending");
}

async function pollGenerationTaskUntilSettled(taskId, options = {}) {
  const startedAt = Date.now();
  const timeoutMs = 260000;
  const terminalStatuses = ["succeeded", "failed", "canceled"];

  while (Date.now() - startedAt < timeoutMs) {
    await sleep(2000);
    await loadGenerationTasks(state.selected.id);
    const latest = state.generationTasks.find((item) => String(item.id) === String(taskId));
    if (!latest) throw new Error(`任务 #${taskId} 已不存在`);
    if (terminalStatuses.includes(latest.status)) return latest;
    setStatus(`${options.statusPrefix || `任务 #${taskId}`} 正在生成中...`);
  }

  throw new Error("生图任务等待超时，请刷新任务队列查看最终状态");
}

async function updateGenerationTask(taskId, patch) {
  const response = await fetch(`/api/generation-tasks/${taskId}`, {
    method: "PATCH",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(patch)
  });
  const payload = await response.json().catch(() => ({}));
  if (!response.ok || !payload.ok) {
    throw new Error(payload.error || `任务状态保存失败：HTTP ${response.status}`);
  }
  return payload.item;
}

function applyGenerationTaskUpdate(updatedTask) {
  state.generationTasks = state.generationTasks.map((task) =>
    String(task.id) === String(updatedTask.id) ? updatedTask : task
  );
  renderGenerationTasks();
  renderImagePackagePlan();
}

function applyLocalGenerationTaskFailure(taskId, message) {
  state.generationTasks = state.generationTasks.map((task) =>
    String(task.id) === String(taskId)
      ? {
          ...task,
          status: "failed",
          errorMessage: message || "任务执行失败"
        }
      : task
  );
  renderGenerationTasks();
  renderImagePackagePlan();
}

function refreshSelectedImagePrompts(options = {}) {
  state.imageSelections = state.imageSelections.map((image) => {
    if (!image.isSelected) return image;
    return {
      ...image,
      promptText: renderPromptForImage(image)
    };
  });
  if (options.updateDom) updatePromptTextareasFromState();
}

function updatePromptTextareasFromState() {
  elements.imageSelectionList.querySelectorAll(".image-choice").forEach((row) => {
    const index = Number(row.dataset.index);
    const image = state.imageSelections[index];
    const promptInput = row.querySelector("[data-field='promptText']");
    if (image && promptInput && promptInput.value !== (image.promptText || "")) {
      promptInput.value = image.promptText || "";
    }
  });
}

function renderPromptForImage(image) {
  return renderTemplateByKey(image.templateKey, {
    ...buildTemplateValues(),
    image_note: image.userNote || "",
    image_role: renderImageRole(image.imageRole)
  });
}

function syncWorkspaceFromInputs() {
  const confirmedFacts = buildConfirmedProductFacts(state.workspace?.factFields || []);
  state.workspace = {
    ...(state.workspace || {}),
    selectedSkuId: elements.selectedSkuSelect.value,
    usageScene: getCheckedValues(elements.usageSceneGroup).join("、"),
    targetAudience: getCheckedValues(elements.targetAudienceGroup).join("、"),
    ozonCategoryId: elements.ozonCategoryIdInput.value,
    ozonCategory: elements.ozonCategoryInput.value,
    ozonCategoryRequirements: elements.ozonRequirementsInput.value,
    ozonExamples: elements.ozonExamplesInput.value,
    ozonBadExamples: elements.ozonBadExamplesInput.value,
    factFields: state.workspace?.factFields || [],
    productFacts: confirmedFacts,
    extraDetails: confirmedFacts,
    generatedTitle: elements.generatedTitleInput.value,
    generatedDescription: elements.generatedDescriptionInput.value
  };
  if (elements.productFactsInput && elements.productFactsInput.value !== confirmedFacts) {
    elements.productFactsInput.value = confirmedFacts;
  }
}

function renderListWorkspaceStatus(productId) {
  const selectedCount = state.imageSelections.filter((item) => item.isSelected).length;
  state.items = state.items.map((item) =>
    item.id === productId
      ? {
          ...item,
          hasWorkspace: true,
          selectedImageCount: selectedCount
        }
      : item
  );
  renderList();
}

function markWorkspaceDirty() {
  setWorkspaceDirty(true);
}

function setWorkspaceDirty(isDirty) {
  if (!state.selected) return;
  if (state.isSavingWorkspace && isDirty) return;
  state.isWorkspaceDirty = Boolean(isDirty);
  updateSaveWorkspaceButton();
}

function updateSaveWorkspaceButton() {
  elements.saveWorkspaceButton.textContent = state.isWorkspaceDirty ? "保存工作台 *" : "保存工作台";
  elements.saveWorkspaceButton.classList.toggle("dirty", state.isWorkspaceDirty);
  elements.saveWorkspaceButton.title = state.isWorkspaceDirty ? "有未保存修改" : "工作台已保存";
}

function handleBeforeUnload(event) {
  if (!state.isWorkspaceDirty) return;
  event.preventDefault();
  event.returnValue = "";
}

function renderGenerationTasks() {
  const tasks = state.generationTasks || [];
  if (!elements.generationTaskList) return;
  const stats = tasks.reduce((acc, task) => {
    acc[task.status] = (acc[task.status] || 0) + 1;
    return acc;
  }, {});
  elements.generationTaskMeta.textContent = tasks.length
    ? `${tasks.length} 个任务 · 等待 ${stats.pending || 0} · 生成中 ${stats.generating || 0} · 成功 ${
        stats.succeeded || 0
      } · 失败 ${stats.failed || 0}`
    : "还没有任务";
  if (elements.downloadGeneratedImagesButton) {
    elements.downloadGeneratedImagesButton.disabled = !tasks.some(
      (task) => task.status === "succeeded" && task.resultImageUrl
    );
  }

  if (!tasks.length) {
    elements.generationTaskList.innerHTML = `<p class="muted">从图包创建任务后，会在这里排队等待接入生图 API。</p>`;
    return;
  }

  elements.generationTaskList.innerHTML = tasks
    .map(
      (task) => `
        <article class="task-card">
          ${
            task.sourceImageUrl
              ? `<button class="task-thumb" type="button" data-preview-url="${escapeAttr(
                  task.sourceImageUrl
                )}" data-preview-caption="${escapeAttr(task.selectedSkuName || task.imageRole || "任务原图")}">
                  <img src="${escapeAttr(task.sourceImageUrl)}" alt="">
                </button>`
              : `<div class="task-thumb text-task-thumb"><span>文生图</span></div>`
          }
          <div class="task-body">
            <div class="task-head">
              <strong>${escapeHtml(task.selectedSkuName || task.selectedSkuId || renderTaskName(task))}</strong>
              <span class="status-pill ${escapeAttr(task.status)}">${escapeHtml(renderTaskStatus(task.status))}</span>
            </div>
            ${task.status === "generating" ? `<div class="task-progress"><span></span></div>` : ""}
            <div class="row-stats">
              <span>${escapeHtml(renderImageRole(task.imageRole))}</span>
              <span>${escapeHtml(task.templateKey || "-")}</span>
              <span>${escapeHtml(formatDate(task.createdAt))}</span>
            </div>
            <textarea rows="4" readonly>${escapeHtml(task.promptText || "")}</textarea>
            ${
              task.resultImageUrl
                ? `<button type="button" data-preview-url="${escapeAttr(task.resultImageUrl)}" data-preview-caption="生成结果">查看生成结果</button>`
                : ""
            }
            <div class="task-actions">
              ${
                ["pending", "failed"].includes(task.status)
                  ? `<button type="button" data-action="run-task" data-task-id="${escapeAttr(task.id)}">执行生图</button>`
                  : ""
              }
            </div>
            ${task.errorMessage ? `<p class="task-error">${escapeHtml(task.errorMessage)}</p>` : ""}
          </div>
        </article>`
    )
    .join("");

  elements.generationTaskList.querySelectorAll("[data-action='run-task']").forEach((button) => {
    button.addEventListener("click", () => runGenerationTask(button.dataset.taskId));
  });
  initCopyButtonsForPromptTextareas(elements.generationTaskList);
}

function renderTaskStatus(status) {
  return (
    {
      pending: "等待中",
      generating: "生成中",
      succeeded: "成功",
      failed: "失败",
      canceled: "已取消"
    }[status] || status || "-"
  );
}

function renderTaskName(task) {
  if (task?.templateKey === "manual_text_to_image") return "自由文生图";
  if (task?.templateKey === "manual_image_to_image") return "自由图生图";
  return "未选择 SKU";
}

function renderImageRole(role) {
  return (
    {
      main: "主图",
      secondary: "通用副图",
      detail: "详情图",
      size: "尺寸图",
      scene: "场景图",
      size_weight: "尺寸 / 重量图",
      material: "材质图",
      usage_scene: "使用场景图",
      detail_closeup: "细节特写图",
      sku_color: "SKU / 颜色图",
      package: "包装 / 套装图",
      quality_check: "质检备用图",
      generated_image: "生成参考图",
      generated_text: "文生图结果",
      manual_generate: "自由文生图",
      manual_edit: "自由图生图"
    }[role] || role || "-"
  );
}

function getDefaultTemplateKeyForImageRole(role) {
  return imageRoleTemplateKeys[role] || "ozon_secondary_image";
}

function syncImageSelectionsFromDom() {
  elements.imageSelectionList.querySelectorAll(".image-choice").forEach((row) => {
    const index = Number(row.dataset.index);
    const image = state.imageSelections[index];
    if (!image) return;
    row.querySelectorAll("[data-field]").forEach((input) => {
      image[input.dataset.field] = input.type === "checkbox" ? input.checked : input.value;
    });
  });
}

function buildTemplateValues() {
  syncWorkspaceFromInputs();
  const confirmedFacts = buildConfirmedProductFacts(state.workspace?.factFields || []);
  return {
    product_title_cn: state.selected?.title || "",
    ozon_category: state.workspace?.ozonCategory || "",
    ozon_category_requirements: state.workspace?.ozonCategoryRequirements || "",
    ozon_examples: state.workspace?.ozonExamples || "",
    ozon_bad_examples: state.workspace?.ozonBadExamples || "",
    usage_scene: state.workspace?.usageScene || "",
    target_audience: state.workspace?.targetAudience || "",
    product_facts: confirmedFacts,
    generated_title: state.workspace?.generatedTitle || "",
    generated_description: state.workspace?.generatedDescription || "",
    collected_product_info: buildCollectedProductInfoPreview(),
    image_note: ""
  };
}

function buildCollectedProductInfoPreview() {
  const product = state.selected || {};
  const skus = state.currentSkus || product.skus || [];
  const attributes = state.currentAttributes || product.attributes || [];
  const selectedSku =
    skus.find((sku) => String(sku.sourceSkuId || sku.skuName || "") === String(state.workspace?.selectedSkuId || "")) ||
    skus[0] ||
    {};
  const skuText = skus
    .slice(0, 20)
    .map((sku) =>
      [
        sku.skuName || sku.sourceSkuId || "未命名 SKU",
        sku.price ? `价格 ${sku.price}` : "",
        sku.stock !== null && sku.stock !== undefined ? `库存 ${sku.stock}` : "",
        sku.weightGram ? `重量 ${sku.weightGram}g` : "",
        sku.lengthCm || sku.widthCm || sku.heightCm
          ? `尺寸 ${sku.lengthCm || 0}x${sku.widthCm || 0}x${sku.heightCm || 0}cm`
          : ""
      ]
        .filter(Boolean)
        .join("，")
    )
    .join("\n");
  const attrText = attributes
    .slice(0, 40)
    .map((item) => `${item.name}: ${item.value}`)
    .join("\n");

  return `商品标题：${product.title || ""}
店铺：${product.shopName || ""}
地区：${product.shopLocation || ""}
价格：${product.displayPrice || ""}
起批量：${product.minOrderQuantity || ""}
销量：${product.soldCountText || ""}
复购率：${product.repurchaseRateText || ""}
选中 SKU：${selectedSku.skuName || selectedSku.sourceSkuId || ""}
使用场景：${state.workspace?.usageScene || ""}
目标人群：${state.workspace?.targetAudience || ""}
Ozon 类目：${state.workspace?.ozonCategory || ""}

SKU 信息：
${skuText}

商品属性：
${attrText}`;
}

function renderTemplateByKey(key, values) {
  const template = state.templates.find((item) => item.key === key);
  if (!template) return "";
  return renderTemplate(template.content, values);
}

function renderTemplate(content, values) {
  return String(content || "").replace(/\{\{\s*([a-zA-Z0-9_]+)\s*\}\}/g, (_match, key) => {
    if (!Object.prototype.hasOwnProperty.call(templateVariableSources, key)) {
      return `【无效变量：${key}】`;
    }
    const value = values[key];
    if (value === undefined || value === null || String(value).trim() === "") {
      return `【未填写：${templateVariableSources[key]}】`;
    }
    return value;
  });
}

function extractTemplateVariables(content) {
  const keys = new Set();
  String(content || "").replace(/\{\{\s*([a-zA-Z0-9_]+)\s*\}\}/g, (_match, key) => {
    keys.add(key);
    return "";
  });
  return [...keys];
}

function getSelectedSku() {
  const selectedSkuId = state.workspace?.selectedSkuId || elements.selectedSkuSelect.value;
  return (state.selected?.skus || []).find(
    (sku) => String(sku.sourceSkuId || sku.skuName) === String(selectedSkuId)
  );
}

function buildProductFacts(product, skus, attributes) {
  const firstSku = skus[0] || {};
  const attrText = attributes
    .slice(0, 12)
    .map((item) => `${item.name}: ${item.value}`)
    .join("\n");
  const skuText = [
    firstSku.skuName ? `默认 SKU: ${firstSku.skuName}` : "",
    firstSku.weightGram ? `重量: ${firstSku.weightGram}g` : "",
    firstSku.lengthCm || firstSku.widthCm || firstSku.heightCm
      ? `尺寸: ${firstSku.lengthCm || 0} x ${firstSku.widthCm || 0} x ${firstSku.heightCm || 0} cm`
      : ""
  ]
    .filter(Boolean)
    .join("\n");
  return [`商品标题: ${product.title || ""}`, skuText, attrText].filter(Boolean).join("\n");
}

function renderOptions(options, selectedValue) {
  return options
    .map(
      ([value, label]) =>
        `<option value="${escapeAttr(value)}" ${String(value) === String(selectedValue) ? "selected" : ""}>${escapeHtml(
          label
        )}</option>`
    )
    .join("");
}

function cssEscape(value) {
  if (window.CSS?.escape) return CSS.escape(String(value || ""));
  return String(value || "").replace(/["\\]/g, "\\$&");
}

async function handleCategorySearch() {
  elements.ozonCategoryIdInput.value = "";
  await loadCategories(elements.ozonCategoryInput.value.trim());
  syncWorkspaceFromInputs();
  renderPromptOutputs();
  markWorkspaceDirty();
  renderCategoryDropdown();
}

function renderCategoryDropdown() {
  if (!state.categories.length) {
    elements.categoryDropdown.innerHTML = `<div class="category-empty">没有匹配类目，可以点击“添加类目”。</div>`;
    elements.categoryDropdown.hidden = false;
    return;
  }

  elements.categoryDropdown.innerHTML = state.categories
    .map(
      (category) => `
        <button type="button" data-category-id="${escapeAttr(category.id)}">
          <strong>${escapeHtml(category.categoryName)}</strong>
          <span>${escapeHtml((category.titleRequirements || "").slice(0, 80))}</span>
        </button>`
    )
    .join("");
  elements.categoryDropdown.hidden = false;
  elements.categoryDropdown.querySelectorAll("[data-category-id]").forEach((button) => {
    button.addEventListener("click", () => {
      const category = state.categories.find((item) => String(item.id) === String(button.dataset.categoryId));
      if (category) selectCategory(category);
    });
  });
}

function selectCategory(category) {
  elements.ozonCategoryIdInput.value = category.id || "";
  elements.ozonCategoryInput.value = category.categoryName || "";
  elements.ozonRequirementsInput.value = category.titleRequirements || "";
  elements.ozonExamplesInput.value = category.correctExamples || "";
  elements.ozonBadExamplesInput.value = category.incorrectExamples || "";
  elements.categoryDropdown.hidden = true;
  elements.editCategoryButton.disabled = false;
  syncWorkspaceFromInputs();
  renderPromptOutputs();
  markWorkspaceDirty();
}

function openCategoryModal() {
  state.categoryModalMode = "create";
  state.editingCategoryId = "";
  elements.categoryModalTitle.textContent = "添加 Ozon 类目";
  elements.newCategoryNameInput.value = elements.ozonCategoryInput.value || "";
  elements.newCategoryRequirementsInput.value = "";
  elements.newCategoryCorrectInput.value = "";
  elements.newCategoryIncorrectInput.value = "";
  elements.categoryModal.hidden = false;
  elements.newCategoryNameInput.focus();
}

function openEditCategoryModal() {
  const id = elements.ozonCategoryIdInput.value;
  if (!id) {
    setStatus("请先选择一个 Ozon 类目再修改", true);
    return;
  }
  state.categoryModalMode = "edit";
  state.editingCategoryId = id;
  elements.categoryModalTitle.textContent = "修改 Ozon 类目";
  elements.newCategoryNameInput.value = elements.ozonCategoryInput.value || "";
  elements.newCategoryRequirementsInput.value = elements.ozonRequirementsInput.value || "";
  elements.newCategoryCorrectInput.value = elements.ozonExamplesInput.value || "";
  elements.newCategoryIncorrectInput.value = elements.ozonBadExamplesInput.value || "";
  elements.categoryModal.hidden = false;
  elements.newCategoryNameInput.focus();
}

function closeCategoryModal() {
  elements.categoryModal.hidden = true;
}

async function saveNewCategory() {
  const payload = {
    categoryName: elements.newCategoryNameInput.value.trim(),
    titleRequirements: elements.newCategoryRequirementsInput.value,
    correctExamples: elements.newCategoryCorrectInput.value,
    incorrectExamples: elements.newCategoryIncorrectInput.value
  };
  if (!payload.categoryName) {
    setStatus("请填写类目名称", true);
    return;
  }

  const isEdit = state.categoryModalMode === "edit" && state.editingCategoryId;
  const response = await fetch(isEdit ? `/api/ozon-categories/${state.editingCategoryId}` : "/api/ozon-categories", {
    method: isEdit ? "PUT" : "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });
  const data = await response.json().catch(() => ({}));
  if (!response.ok || !data.ok) {
    setStatus(`类目保存失败：${data.error || `HTTP ${response.status}`}`, true);
    return;
  }

  await loadCategories("");
  selectCategory(data.item);
  closeCategoryModal();
  markWorkspaceDirty();
  setStatus(isEdit ? "类目已修改并选中" : "类目已添加并选中");
}

function getCheckedValues(container) {
  return [...container.querySelectorAll("input:checked")].map((input) => input.value);
}

function parseMultiValue(value) {
  return String(value || "")
    .split(/[,，/、\n]/)
    .map((item) => item.trim())
    .filter(Boolean);
}

async function copySelectedJson() {
  if (!state.selected) return;
  await writeClipboardText(JSON.stringify(state.selected.rawJson || state.selected, null, 2));
  setStatus("原始 JSON 已复制");
}

async function writeClipboardText(text) {
  try {
    await navigator.clipboard.writeText(text);
    return;
  } catch (_error) {
    const textarea = document.createElement("textarea");
    textarea.value = text;
    textarea.setAttribute("readonly", "");
    textarea.style.position = "fixed";
    textarea.style.left = "-9999px";
    textarea.style.top = "0";
    document.body.appendChild(textarea);
    textarea.select();
    document.execCommand("copy");
    textarea.remove();
  }
}

function addCopyButtonToTextarea(textarea) {
  if (!textarea || textarea.closest(".textarea-with-copy")) return;
  if (textarea.hidden || textarea.type === "hidden") return;

  const wrapper = document.createElement("div");
  wrapper.className = "textarea-with-copy";
  textarea.parentNode.insertBefore(wrapper, textarea);
  wrapper.appendChild(textarea);

  const copyButton = document.createElement("button");
  copyButton.className = "textarea-copy-button";
  copyButton.textContent = "复制";
  copyButton.type = "button";
  copyButton.setAttribute("aria-label", "复制内容");

  copyButton.addEventListener("click", async (e) => {
    e.preventDefault();
    e.stopPropagation();
    const text = textarea.value;
    if (!text.trim()) return;

    await writeClipboardText(text);
    copyButton.textContent = "已复制";
    copyButton.classList.add("copied");

    setTimeout(() => {
      copyButton.textContent = "复制";
      copyButton.classList.remove("copied");
    }, 1500);
  });

  wrapper.appendChild(copyButton);
}

function initCopyButtonsForPromptTextareas(root = document) {
  const staticTextareas = [
    elements.ozonRequirementsInput,
    elements.ozonExamplesInput,
    elements.ozonBadExamplesInput,
    elements.productFactsInput,
    elements.generatedTitleInput,
    elements.generatedDescriptionInput,
    elements.titlePromptOutput,
    elements.descriptionPromptOutput
  ].filter(Boolean);

  const dynamicTextareas = Array.from(
    root.querySelectorAll(
      [
        ".template-editor textarea",
        ".selected-prompt-list textarea",
        ".task-card textarea",
        "#titlePromptOutput",
        "#descriptionPromptOutput"
      ].join(",")
    )
  );

  [...staticTextareas, ...dynamicTextareas].forEach((textarea) => {
    addCopyButtonToTextarea(textarea);
    autoResizeTextarea(textarea);
  });
}

function autoResizeTextareas(root = document) {
  root.querySelectorAll("textarea").forEach((textarea) => autoResizeTextarea(textarea));
}

function autoResizeTextarea(textarea) {
  if (!textarea || textarea.dataset.noAutoResize === "true") return;
  const minHeight = parseFloat(getComputedStyle(textarea).minHeight) || 0;
  textarea.style.height = "auto";
  textarea.style.height = `${Math.max(textarea.scrollHeight + 2, minHeight)}px`;
}

function handleImagePreviewClick(event) {
  const trigger = event.target.closest("[data-preview-url]");
  if (!trigger) return;
  event.preventDefault();
  openImagePreview(trigger.dataset.previewUrl, trigger.dataset.previewCaption || "");
}

function openImagePreview(url, caption) {
  if (!url) return;
  elements.imagePreviewImg.src = url;
  elements.imagePreviewCaption.textContent = caption || url;
  elements.imagePreview.hidden = false;
  document.body.classList.add("preview-open");
}

function closeImagePreview() {
  elements.imagePreview.hidden = true;
  elements.imagePreviewImg.removeAttribute("src");
  elements.imagePreviewCaption.textContent = "";
  document.body.classList.remove("preview-open");
}

function getFilteredItems() {
  if (!state.query) return state.items;
  return state.items.filter((item) => {
    const haystack = [item.title, item.shopName, item.sourceProductId, item.displayPrice]
      .filter(Boolean)
      .join(" ")
      .toLowerCase();
    return haystack.includes(state.query);
  });
}

function groupImages(rows) {
  return rows.reduce((acc, row) => {
    const key = row.imageType || "raw";
    acc[key] ||= [];
    acc[key].push(row);
    return acc;
  }, {});
}

function dedupeImageRows(rows) {
  const seen = new Set();
  return (rows || []).filter((row) => {
    if (!row?.imageUrl || seen.has(row.imageUrl)) return false;
    seen.add(row.imageUrl);
    return true;
  });
}

function formatPrice(value) {
  if (value === undefined || value === null || value === "") return "-";
  const number = Number(value);
  if (Number.isFinite(number)) return `¥${number.toFixed(number % 1 === 0 ? 0 : 2)}`;
  return String(value).startsWith("¥") ? String(value) : `¥${value}`;
}

function formatDimensions(sku) {
  const parts = [sku.lengthCm, sku.widthCm, sku.heightCm].filter(
    (value) => value !== undefined && value !== null && value !== "" && Number(value) !== 0
  );
  return parts.length ? `${parts.join(" x ")} cm` : "-";
}

function formatDate(value) {
  if (!value) return "";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return String(value);
  return date.toLocaleString("zh-CN", { hour12: false });
}

function setStatus(message, isError = false) {
  elements.statusText.textContent = message;
  elements.statusText.className = isError ? "warning" : "";
}

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

function escapeHtml(value) {
  return String(value ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#039;");
}

function escapeAttr(value) {
  return escapeHtml(value);
}
