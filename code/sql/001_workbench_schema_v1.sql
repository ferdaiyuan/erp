-- =========================================================
-- Ozon AI 图文运营平台：第一阶段正式建表 SQL v1.0
-- 文件说明：
-- 1. 本文件用于“全新环境”的数据库初始化。
-- 2. 本文件就是新系统的正式起始建表脚本，
--    用于代替之前的轻量骨架方案。
-- 3. 如果数据库中已经存在同名旧表，请先评估数据是否需要保留，
--    不要在有生产数据的环境中直接覆盖执行。
-- =========================================================

CREATE DATABASE IF NOT EXISTS ozon_workbench
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE ozon_workbench;

-- =========================================================
-- 一、商品采集域
-- 这一组表负责保存从 1688 采集进入系统的原始商品信息。
-- =========================================================

-- 商品主表：保存商品主信息、价格区间、店铺信息以及完整原始 JSON
CREATE TABLE IF NOT EXISTS source_products (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  source_platform VARCHAR(32) NOT NULL COMMENT '来源平台，例如 1688',
  source_product_id VARCHAR(128) NOT NULL COMMENT '来源平台商品 ID',
  source_url TEXT NOT NULL COMMENT '采集时使用的商品链接',
  canonical_url TEXT NULL COMMENT '规范化商品链接',
  title_cn VARCHAR(512) NOT NULL DEFAULT '' COMMENT '商品中文标题',
  shop_name VARCHAR(255) NOT NULL DEFAULT '' COMMENT '店铺名称',
  shop_login_id VARCHAR(255) NOT NULL DEFAULT '' COMMENT '店铺登录 ID / 旺旺 ID',
  shop_company_name VARCHAR(255) NOT NULL DEFAULT '' COMMENT '公司名称',
  shop_location VARCHAR(255) NOT NULL DEFAULT '' COMMENT '店铺所在地',
  shop_years VARCHAR(64) NOT NULL DEFAULT '' COMMENT '店铺年限文本，例如 2年',
  price_min DECIMAL(12, 2) NULL COMMENT '最低价格',
  price_max DECIMAL(12, 2) NULL COMMENT '最高价格',
  display_price VARCHAR(128) NOT NULL DEFAULT '' COMMENT '展示价格原文',
  currency VARCHAR(16) NOT NULL DEFAULT 'CNY' COMMENT '币种',
  min_order_quantity INT NULL COMMENT '最小起订量',
  sold_count_text VARCHAR(128) NOT NULL DEFAULT '' COMMENT '销量文本',
  repurchase_rate_text VARCHAR(128) NOT NULL DEFAULT '' COMMENT '复购率文本',
  collect_status VARCHAR(32) NOT NULL DEFAULT 'pending' COMMENT '采集状态：pending/success/failed',
  quality_status VARCHAR(32) NOT NULL DEFAULT 'pending' COMMENT '数据质量状态：pending/ok/warn/fix_needed',
  raw_json JSON NULL COMMENT '完整原始采集结果 JSON',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_source_products_platform_product (source_platform, source_product_id),
  KEY idx_source_products_collect_status (collect_status),
  KEY idx_source_products_quality_status (quality_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='来源商品主表';

-- 商品 SKU 表：保存当前商品下的 SKU、库存、价格、重量和尺寸信息
CREATE TABLE IF NOT EXISTS product_skus (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  product_id BIGINT NOT NULL COMMENT '关联商品 ID，对应 source_products.id',
  source_sku_id VARCHAR(128) NOT NULL DEFAULT '' COMMENT '来源平台 SKU ID',
  sku_name VARCHAR(512) NOT NULL DEFAULT '' COMMENT 'SKU 名称',
  attributes_json JSON NULL COMMENT 'SKU 属性 JSON，例如 颜色、规格',
  price DECIMAL(12, 2) NULL COMMENT 'SKU 价格',
  stock INT NULL COMMENT 'SKU 库存',
  image_url TEXT NULL COMMENT 'SKU 图片地址',
  weight_gram DECIMAL(12, 3) NULL COMMENT '重量（克）',
  length_cm DECIMAL(12, 3) NULL COMMENT '长度（厘米）',
  width_cm DECIMAL(12, 3) NULL COMMENT '宽度（厘米）',
  height_cm DECIMAL(12, 3) NULL COMMENT '高度（厘米）',
  volume_cm3 DECIMAL(12, 3) NULL COMMENT '体积（立方厘米）',
  raw_json JSON NULL COMMENT 'SKU 原始 JSON',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY idx_product_skus_product_id (product_id),
  KEY idx_product_skus_source_sku_id (source_sku_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品 SKU 表';

-- 商品图片表：保存商品原始图片池，包括主图、详情图、SKU 图和 AI 生成图
CREATE TABLE IF NOT EXISTS product_images (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  product_id BIGINT NOT NULL COMMENT '关联商品 ID',
  source_image_url TEXT NOT NULL COMMENT '原始图片地址',
  storage_url TEXT NULL COMMENT '下载或上传后的存储地址，例如 MinIO 地址',
  image_type VARCHAR(32) NOT NULL DEFAULT 'raw' COMMENT '图片类型：main/detail/sku/raw/generated',
  source_tag VARCHAR(64) NOT NULL DEFAULT '' COMMENT '来源标签，例如 collector/manual/generated',
  width INT NULL COMMENT '图片宽度',
  height INT NULL COMMENT '图片高度',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  is_valid TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否有效',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除',
  raw_meta_json JSON NULL COMMENT '图片附加元信息 JSON',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY idx_product_images_product_id (product_id),
  KEY idx_product_images_image_type (image_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品图片池';

-- 商品属性表：保存从 1688 采集的原始属性，不代表最终确认值
CREATE TABLE IF NOT EXISTS product_attributes (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  product_id BIGINT NOT NULL COMMENT '关联商品 ID',
  attr_name VARCHAR(255) NOT NULL COMMENT '属性名',
  attr_value TEXT NOT NULL COMMENT '属性值',
  attr_group VARCHAR(128) NOT NULL DEFAULT '' COMMENT '属性分组',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY idx_product_attributes_product_id (product_id),
  KEY idx_product_attributes_attr_name (attr_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品原始属性表';

-- =========================================================
-- 二、运营工作台域
-- 这一组表负责保存商品进入工作台后的状态、字段确认值、
-- 标题候选、简介候选等。
-- =========================================================

-- 商品工作台主表：只保存聚合状态和当前选择，不堆积正文内容
CREATE TABLE IF NOT EXISTS product_workspaces (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  product_id BIGINT NOT NULL COMMENT '关联商品 ID',
  selected_sku_id BIGINT NULL COMMENT '当前选中的 SKU ID',
  selected_ozon_category_id BIGINT NULL COMMENT '当前选中的 Ozon 类目 ID',
  current_scheme_id BIGINT NULL COMMENT '当前使用的图片方案 ID',
  workspace_status VARCHAR(32) NOT NULL DEFAULT 'draft' COMMENT '工作台状态：draft/in_progress/done',
  fact_completion_rate DECIMAL(5, 2) NOT NULL DEFAULT 0 COMMENT '商品事实完成率，百分比',
  title_status VARCHAR(32) NOT NULL DEFAULT 'pending' COMMENT '标题状态：pending/generated/selected',
  description_status VARCHAR(32) NOT NULL DEFAULT 'pending' COMMENT '简介状态：pending/generated/selected',
  image_status VARCHAR(32) NOT NULL DEFAULT 'pending' COMMENT '图片状态：pending/generating/selected',
  last_ai_run_at DATETIME NULL COMMENT '最近一次 AI 执行时间',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_product_workspaces_product_id (product_id),
  KEY idx_product_workspaces_selected_sku_id (selected_sku_id),
  KEY idx_product_workspaces_selected_ozon_category_id (selected_ozon_category_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品工作台主表';

-- 商品字段确认值表：保存每个商品在每个字段上的最终值、原始值和确认状态
CREATE TABLE IF NOT EXISTS product_field_values (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  product_id BIGINT NOT NULL COMMENT '关联商品 ID',
  workspace_id BIGINT NOT NULL COMMENT '关联工作台 ID',
  field_definition_id BIGINT NOT NULL COMMENT '字段定义 ID',
  value_type VARCHAR(32) NOT NULL COMMENT '值类型：text/long_text/number/boolean/single_enum/multi_enum/json',
  raw_text_value TEXT NULL COMMENT '原始文本值',
  normalized_text_value TEXT NULL COMMENT '标准化后的文本值',
  number_value DECIMAL(18, 6) NULL COMMENT '数值型值',
  boolean_value TINYINT(1) NULL COMMENT '布尔型值，1 是，0 否',
  json_value JSON NULL COMMENT '复合型 JSON 值',
  selected_option_ids_json JSON NULL COMMENT '枚举型值，保存选中的标准项 ID 列表',
  source_type VARCHAR(32) NOT NULL DEFAULT 'manual' COMMENT '值来源：collected/ai_generated/manual/mixed',
  confirm_status VARCHAR(32) NOT NULL DEFAULT 'pending' COMMENT '确认状态：pending/confirmed/rejected',
  confirmed_by VARCHAR(64) NOT NULL DEFAULT '' COMMENT '确认人标识，当前阶段可先存用户名或固定值',
  confirmed_at DATETIME NULL COMMENT '确认时间',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_product_field_values_workspace_field (workspace_id, field_definition_id),
  KEY idx_product_field_values_product_id (product_id),
  KEY idx_product_field_values_field_definition_id (field_definition_id),
  KEY idx_product_field_values_confirm_status (confirm_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品字段确认值表';

-- 标题候选表：保存俄文标题和中文回译等多候选结果
CREATE TABLE IF NOT EXISTS product_title_candidates (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  product_id BIGINT NOT NULL COMMENT '关联商品 ID',
  workspace_id BIGINT NOT NULL COMMENT '关联工作台 ID',
  language_code VARCHAR(16) NOT NULL DEFAULT 'ru' COMMENT '标题语言代码，默认俄语',
  title_text VARCHAR(1024) NOT NULL COMMENT '标题正文',
  title_text_translated VARCHAR(1024) NOT NULL DEFAULT '' COMMENT '标题中文回译或辅助翻译',
  candidate_no INT NOT NULL DEFAULT 1 COMMENT '候选序号，从 1 开始',
  source_type VARCHAR(32) NOT NULL DEFAULT 'ai_generated' COMMENT '来源类型：ai_generated/manual/imported',
  prompt_template_id BIGINT NULL COMMENT '使用的提示词模板 ID',
  provider_id BIGINT NULL COMMENT 'AI 服务提供商 ID',
  model_id BIGINT NULL COMMENT 'AI 模型 ID',
  prompt_context MEDIUMTEXT NULL COMMENT '生成时使用的完整提示词上下文',
  is_selected TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否被选为最终标题',
  status VARCHAR(32) NOT NULL DEFAULT 'active' COMMENT '状态：active/discarded',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY idx_product_title_candidates_workspace_id (workspace_id),
  KEY idx_product_title_candidates_selected (is_selected)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品标题候选表';

-- 简介候选表：保存俄文简介和中文回译等多候选结果
CREATE TABLE IF NOT EXISTS product_description_candidates (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  product_id BIGINT NOT NULL COMMENT '关联商品 ID',
  workspace_id BIGINT NOT NULL COMMENT '关联工作台 ID',
  language_code VARCHAR(16) NOT NULL DEFAULT 'ru' COMMENT '简介语言代码，默认俄语',
  description_text MEDIUMTEXT NOT NULL COMMENT '简介正文',
  description_text_translated MEDIUMTEXT NULL COMMENT '简介中文回译',
  candidate_no INT NOT NULL DEFAULT 1 COMMENT '候选序号',
  source_type VARCHAR(32) NOT NULL DEFAULT 'ai_generated' COMMENT '来源类型：ai_generated/manual/imported',
  prompt_template_id BIGINT NULL COMMENT '使用的提示词模板 ID',
  provider_id BIGINT NULL COMMENT 'AI 服务提供商 ID',
  model_id BIGINT NULL COMMENT 'AI 模型 ID',
  prompt_context MEDIUMTEXT NULL COMMENT '生成时使用的完整提示词上下文',
  is_selected TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否被选为最终简介',
  status VARCHAR(32) NOT NULL DEFAULT 'active' COMMENT '状态：active/discarded',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY idx_product_description_candidates_workspace_id (workspace_id),
  KEY idx_product_description_candidates_selected (is_selected)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品简介候选表';

-- =========================================================
-- 三、配置中心域
-- 这一组表负责定义字段、枚举、标准词库、模板、模型等平台能力。
-- =========================================================

-- 字段分组表：用于给商品事实字段做分组显示
CREATE TABLE IF NOT EXISTS field_definition_groups (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  group_code VARCHAR(64) NOT NULL COMMENT '分组编码',
  group_name VARCHAR(128) NOT NULL COMMENT '分组名称',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  is_enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  remark VARCHAR(512) NOT NULL DEFAULT '' COMMENT '备注',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_field_definition_groups_code (group_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字段分组表';

-- 字段定义表：系统中有哪些字段，以及每个字段如何工作
CREATE TABLE IF NOT EXISTS field_definitions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  group_id BIGINT NULL COMMENT '字段分组 ID',
  field_code VARCHAR(64) NOT NULL COMMENT '字段编码',
  field_name VARCHAR(128) NOT NULL COMMENT '字段名称',
  field_type VARCHAR(32) NOT NULL COMMENT '字段类型：text/long_text/number/boolean/single_enum/multi_enum/mixed',
  is_required TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否必填',
  is_enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  allow_ai_generate TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否允许 AI 生成候选值',
  allow_manual_edit TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否允许人工编辑',
  allow_multiple TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否允许多值',
  allow_free_text TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否允许自由补充文本',
  use_standard_options TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否使用标准选项库',
  show_in_workspace TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否在运营工作台显示',
  participate_in_title TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否参与标题生成',
  participate_in_description TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否参与简介生成',
  participate_in_image_prompt TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否参与图片提示词生成',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  help_text VARCHAR(1024) NOT NULL DEFAULT '' COMMENT '字段帮助说明',
  remark VARCHAR(512) NOT NULL DEFAULT '' COMMENT '备注',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_field_definitions_code (field_code),
  KEY idx_field_definitions_group_id (group_id),
  KEY idx_field_definitions_enabled (is_enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字段定义表';

-- 字段标准选项表：用于材质、颜色、功能等受控值
CREATE TABLE IF NOT EXISTS field_options (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  field_definition_id BIGINT NOT NULL COMMENT '字段定义 ID',
  option_code VARCHAR(64) NOT NULL COMMENT '选项编码',
  option_name VARCHAR(128) NOT NULL COMMENT '标准中文名称',
  option_name_en VARCHAR(128) NOT NULL DEFAULT '' COMMENT '英文名称',
  option_name_ru VARCHAR(128) NOT NULL DEFAULT '' COMMENT '俄文名称',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  is_enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  is_recommended_for_title TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否推荐用于标题',
  is_recommended_for_image TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否推荐用于图片提示词',
  remark VARCHAR(512) NOT NULL DEFAULT '' COMMENT '备注',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_field_options_field_code (field_definition_id, option_code),
  KEY idx_field_options_field_definition_id (field_definition_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字段标准选项表';

-- 枚举分组表：保存系统级通用枚举分组，例如状态、平台、能力类型等
CREATE TABLE IF NOT EXISTS enum_groups (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  enum_group_code VARCHAR(64) NOT NULL COMMENT '枚举组编码',
  enum_group_name VARCHAR(128) NOT NULL COMMENT '枚举组名称',
  description VARCHAR(512) NOT NULL DEFAULT '' COMMENT '说明',
  is_enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_enum_groups_code (enum_group_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通用枚举分组表';

-- 枚举项表：保存通用枚举项
CREATE TABLE IF NOT EXISTS enum_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  enum_group_id BIGINT NOT NULL COMMENT '枚举组 ID',
  item_code VARCHAR(64) NOT NULL COMMENT '枚举项编码',
  item_name VARCHAR(128) NOT NULL COMMENT '枚举项名称',
  item_value VARCHAR(128) NOT NULL COMMENT '枚举项值',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  is_enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  remark VARCHAR(512) NOT NULL DEFAULT '' COMMENT '备注',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_enum_items_group_code (enum_group_id, item_code),
  KEY idx_enum_items_enum_group_id (enum_group_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通用枚举项表';

-- 提示词模板主表：保存模板的主记录和用途分类
CREATE TABLE IF NOT EXISTS prompt_templates (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  template_code VARCHAR(64) NOT NULL COMMENT '模板编码',
  template_name VARCHAR(128) NOT NULL COMMENT '模板名称',
  template_type VARCHAR(32) NOT NULL COMMENT '模板类型：field/title/description/image_slot/analysis',
  target_object_type VARCHAR(32) NOT NULL COMMENT '作用对象类型：field/title/description/slot',
  description VARCHAR(512) NOT NULL DEFAULT '' COMMENT '模板说明',
  is_enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_prompt_templates_code (template_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='提示词模板主表';

-- 提示词模板版本表：保存模板正文和变量定义
CREATE TABLE IF NOT EXISTS prompt_template_versions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  template_id BIGINT NOT NULL COMMENT '模板主表 ID',
  version_no INT NOT NULL COMMENT '版本号，从 1 开始递增',
  content_text MEDIUMTEXT NOT NULL COMMENT '模板正文',
  variables_json JSON NULL COMMENT '模板变量定义 JSON',
  default_model_id BIGINT NULL COMMENT '默认模型 ID',
  is_current TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否当前版本',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY uk_prompt_template_versions_template_version (template_id, version_no),
  KEY idx_prompt_template_versions_template_id (template_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='提示词模板版本表';

-- AI 服务提供商表：保存模型接口地址、API Key、超时等配置
CREATE TABLE IF NOT EXISTS ai_providers (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  provider_code VARCHAR(64) NOT NULL COMMENT '提供商编码',
  provider_name VARCHAR(128) NOT NULL COMMENT '提供商名称',
  base_url VARCHAR(512) NOT NULL COMMENT '接口基础地址',
  api_key VARCHAR(1024) NOT NULL DEFAULT '' COMMENT '接口密钥，首期先明文保存，后续可做加密',
  provider_type VARCHAR(32) NOT NULL COMMENT '提供商类型：openai_compatible/translation/internal',
  timeout_seconds INT NOT NULL DEFAULT 120 COMMENT '超时时间（秒）',
  is_enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  remark VARCHAR(512) NOT NULL DEFAULT '' COMMENT '备注',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_ai_providers_code (provider_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI 服务提供商表';

-- AI 模型表：保存模型能力和所属提供商
CREATE TABLE IF NOT EXISTS ai_models (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  provider_id BIGINT NOT NULL COMMENT '服务提供商 ID',
  model_code VARCHAR(128) NOT NULL COMMENT '模型编码',
  model_name VARCHAR(128) NOT NULL COMMENT '模型显示名称',
  capability_type VARCHAR(32) NOT NULL COMMENT '能力类型：text_generation/image_generation/image_edit/translation',
  input_mode VARCHAR(32) NOT NULL DEFAULT 'text' COMMENT '输入模式：text/image/mixed',
  output_mode VARCHAR(32) NOT NULL DEFAULT 'text' COMMENT '输出模式：text/image/json',
  is_enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  remark VARCHAR(512) NOT NULL DEFAULT '' COMMENT '备注',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_ai_models_provider_code (provider_id, model_code),
  KEY idx_ai_models_provider_id (provider_id),
  KEY idx_ai_models_capability_type (capability_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI 模型表';

-- =========================================================
-- 四、类目规则域
-- 这一组表负责保存 Ozon 类目及该类目下的运营规则。
-- =========================================================

-- Ozon 类目主表：保存类目名称和完整路径
CREATE TABLE IF NOT EXISTS ozon_categories (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  category_code VARCHAR(128) NOT NULL COMMENT '类目编码，可自定义或后续对接平台类目编码',
  category_name VARCHAR(255) NOT NULL COMMENT '类目名称',
  full_path_name VARCHAR(512) NOT NULL DEFAULT '' COMMENT '完整路径名称，例如 一级>二级>三级',
  platform_code VARCHAR(32) NOT NULL DEFAULT 'ozon' COMMENT '平台编码，当前默认 ozon',
  is_enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_ozon_categories_code (category_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Ozon 类目主表';

-- Ozon 类目规则表：保存标题要求、图片要求、简介要求等
CREATE TABLE IF NOT EXISTS ozon_category_rules (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  category_id BIGINT NOT NULL COMMENT '类目 ID',
  rule_type VARCHAR(32) NOT NULL COMMENT '规则类型：title_requirement/description_requirement/image_requirement/general_note',
  rule_title VARCHAR(128) NOT NULL DEFAULT '' COMMENT '规则标题',
  rule_content MEDIUMTEXT NOT NULL COMMENT '规则正文',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  is_enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY idx_ozon_category_rules_category_id (category_id),
  KEY idx_ozon_category_rules_rule_type (rule_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Ozon 类目规则表';

-- Ozon 类目示例表：保存正确示例和错误示例
CREATE TABLE IF NOT EXISTS ozon_category_examples (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  category_id BIGINT NOT NULL COMMENT '类目 ID',
  example_type VARCHAR(32) NOT NULL COMMENT '示例类型：correct/incorrect',
  content_text MEDIUMTEXT NOT NULL COMMENT '示例正文',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  is_enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY idx_ozon_category_examples_category_id (category_id),
  KEY idx_ozon_category_examples_example_type (example_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Ozon 类目示例表';

-- =========================================================
-- 五、图片生产域
-- 这一组表负责保存图片方案、图位、参考图、生成任务和结果图。
-- =========================================================

-- 图片方案表：用于定义某个平台或某类商品的图包方案
CREATE TABLE IF NOT EXISTS image_schemes (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  scheme_code VARCHAR(64) NOT NULL COMMENT '方案编码',
  scheme_name VARCHAR(128) NOT NULL COMMENT '方案名称',
  platform_code VARCHAR(32) NOT NULL DEFAULT 'ozon' COMMENT '平台编码',
  description VARCHAR(512) NOT NULL DEFAULT '' COMMENT '方案说明',
  is_default TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否默认方案',
  is_enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_image_schemes_code (scheme_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图片方案表';

-- 图位定义表：定义某个方案下有哪些图位，不再把图位数量写死在代码里
CREATE TABLE IF NOT EXISTS image_slot_definitions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  scheme_id BIGINT NOT NULL COMMENT '图片方案 ID',
  slot_code VARCHAR(64) NOT NULL COMMENT '图位编码',
  slot_name VARCHAR(128) NOT NULL COMMENT '图位名称',
  slot_description VARCHAR(1024) NOT NULL DEFAULT '' COMMENT '图位说明',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  is_required TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否必出图位',
  allow_text_to_image TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否允许文生图',
  allow_image_to_image TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否允许图生图',
  allow_multi_reference TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否允许多参考图',
  default_prompt_template_id BIGINT NULL COMMENT '默认提示词模板 ID',
  default_model_id BIGINT NULL COMMENT '默认模型 ID',
  default_ratio VARCHAR(32) NOT NULL DEFAULT '3:4' COMMENT '默认图片比例',
  is_enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_image_slot_definitions_scheme_code (scheme_id, slot_code),
  KEY idx_image_slot_definitions_scheme_id (scheme_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图位定义表';

-- 商品图位实例表：表示某个商品在某个图位上的具体工作对象
CREATE TABLE IF NOT EXISTS product_image_slots (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  product_id BIGINT NOT NULL COMMENT '关联商品 ID',
  workspace_id BIGINT NOT NULL COMMENT '关联工作台 ID',
  scheme_id BIGINT NOT NULL COMMENT '图片方案 ID',
  slot_definition_id BIGINT NOT NULL COMMENT '图位定义 ID',
  custom_prompt_text MEDIUMTEXT NULL COMMENT '当前商品在该图位上的自定义提示词',
  final_selected_result_id BIGINT NULL COMMENT '最终采用的结果图 ID',
  slot_status VARCHAR(32) NOT NULL DEFAULT 'pending' COMMENT '图位状态：pending/generating/selected',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_product_image_slots_workspace_slot (workspace_id, slot_definition_id),
  KEY idx_product_image_slots_product_id (product_id),
  KEY idx_product_image_slots_scheme_id (scheme_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品图位实例表';

-- 图位参考图表：保存某个图位选择了哪些参考图，支持多参考图
CREATE TABLE IF NOT EXISTS product_image_slot_references (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  product_image_slot_id BIGINT NOT NULL COMMENT '商品图位实例 ID',
  product_image_id BIGINT NOT NULL COMMENT '商品图片 ID',
  reference_type VARCHAR(32) NOT NULL DEFAULT 'source' COMMENT '参考图类型：source/generated',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY uk_product_image_slot_references_slot_image (product_image_slot_id, product_image_id),
  KEY idx_product_image_slot_references_product_image_id (product_image_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图位参考图表';

-- 图片生成任务表：记录一次文生图或图生图请求
CREATE TABLE IF NOT EXISTS image_generation_jobs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  product_id BIGINT NOT NULL COMMENT '关联商品 ID',
  workspace_id BIGINT NOT NULL COMMENT '关联工作台 ID',
  product_image_slot_id BIGINT NOT NULL COMMENT '关联商品图位实例 ID',
  generation_mode VARCHAR(32) NOT NULL COMMENT '生成模式：text_to_image/image_to_image',
  provider_id BIGINT NULL COMMENT '使用的 AI 提供商 ID',
  model_id BIGINT NULL COMMENT '使用的 AI 模型 ID',
  prompt_template_id BIGINT NULL COMMENT '使用的提示词模板 ID',
  prompt_text MEDIUMTEXT NOT NULL COMMENT '本次生成实际使用的提示词',
  request_payload_json JSON NULL COMMENT '请求原始参数 JSON',
  status VARCHAR(32) NOT NULL DEFAULT 'pending' COMMENT '任务状态：pending/running/success/failed',
  error_message TEXT NULL COMMENT '失败原因',
  started_at DATETIME NULL COMMENT '开始时间',
  completed_at DATETIME NULL COMMENT '完成时间',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY idx_image_generation_jobs_workspace_id (workspace_id),
  KEY idx_image_generation_jobs_slot_id (product_image_slot_id),
  KEY idx_image_generation_jobs_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图片生成任务表';

-- 图片生成结果表：保存任务产出的每张结果图
CREATE TABLE IF NOT EXISTS image_generation_results (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  job_id BIGINT NOT NULL COMMENT '生成任务 ID',
  product_id BIGINT NOT NULL COMMENT '关联商品 ID',
  workspace_id BIGINT NOT NULL COMMENT '关联工作台 ID',
  product_image_slot_id BIGINT NOT NULL COMMENT '关联商品图位实例 ID',
  result_image_url TEXT NOT NULL COMMENT '原始结果图地址',
  result_storage_url TEXT NULL COMMENT '存储后的结果图地址',
  watermarked_image_url TEXT NULL COMMENT '加水印后的图片地址',
  revised_prompt MEDIUMTEXT NULL COMMENT '服务端返回的修订提示词',
  candidate_no INT NOT NULL DEFAULT 1 COMMENT '候选序号',
  is_selected TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否被选为图位最终采用图',
  width INT NULL COMMENT '图片宽度',
  height INT NULL COMMENT '图片高度',
  file_size BIGINT NULL COMMENT '文件大小，单位字节',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY idx_image_generation_results_job_id (job_id),
  KEY idx_image_generation_results_slot_id (product_image_slot_id),
  KEY idx_image_generation_results_selected (is_selected)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='图片生成结果表';

-- =========================================================
-- 六、系统级辅助表
-- 这一组表负责保存系统参数和 AI 动作定义。
-- =========================================================

-- AI 动作定义表：定义系统中哪些对象可以触发 AI 能力
CREATE TABLE IF NOT EXISTS ai_action_definitions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  action_code VARCHAR(64) NOT NULL COMMENT '动作编码',
  action_name VARCHAR(128) NOT NULL COMMENT '动作名称',
  target_object_type VARCHAR(32) NOT NULL COMMENT '作用对象类型：field/title/description/image_slot/image_generation',
  input_scope_json JSON NULL COMMENT '输入范围定义 JSON，例如取哪些字段、哪些上下文',
  output_target_type VARCHAR(32) NOT NULL COMMENT '输出目标类型：field_value/title_candidate/description_candidate/prompt/image',
  default_prompt_template_id BIGINT NULL COMMENT '默认提示词模板 ID',
  default_model_id BIGINT NULL COMMENT '默认模型 ID',
  allow_multi_candidate TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否允许多个候选结果',
  require_manual_confirm TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否要求人工确认',
  is_enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序值',
  remark VARCHAR(512) NOT NULL DEFAULT '' COMMENT '备注',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_ai_action_definitions_code (action_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI 动作定义表';

-- 系统参数表：保存水印、默认比例、命名规则等系统参数
CREATE TABLE IF NOT EXISTS system_settings (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  setting_group VARCHAR(64) NOT NULL COMMENT '参数分组，例如 image/ai/download',
  setting_key VARCHAR(128) NOT NULL COMMENT '参数键',
  setting_name VARCHAR(128) NOT NULL COMMENT '参数中文名称',
  setting_value TEXT NOT NULL COMMENT '参数值',
  value_type VARCHAR(32) NOT NULL DEFAULT 'string' COMMENT '值类型：string/number/boolean/json',
  is_enabled TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  remark VARCHAR(512) NOT NULL DEFAULT '' COMMENT '备注',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除，0 否，1 是',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  UNIQUE KEY uk_system_settings_group_key (setting_group, setting_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统参数表';

-- =========================================================
-- 八、初始化基础枚举数据
-- 说明：
-- 1. 图片类型属于跨模块使用的受控值，建议进入通用枚举体系管理。
-- 2. 这里先初始化商品图片类型枚举，后续后台管理可继续维护。
-- =========================================================

INSERT INTO enum_groups (
  enum_group_code, enum_group_name, description, is_enabled, sort_order, is_deleted, created_at, updated_at
) VALUES (
  'product_image_type', '商品图片类型', '用于约束商品图片池中的 image_type 字段', 1, 10, 0, NOW(), NOW()
)
ON DUPLICATE KEY UPDATE
  enum_group_name = VALUES(enum_group_name),
  description = VALUES(description),
  is_enabled = VALUES(is_enabled),
  sort_order = VALUES(sort_order),
  is_deleted = VALUES(is_deleted),
  updated_at = NOW();

INSERT INTO enum_items (
  enum_group_id, item_code, item_name, item_value, sort_order, is_enabled, is_deleted, remark, created_at, updated_at
)
SELECT g.id, t.item_code, t.item_name, t.item_value, t.sort_order, 1, 0, t.remark, NOW(), NOW()
FROM enum_groups g
JOIN (
  SELECT 'main' AS item_code, '主图' AS item_name, 'main' AS item_value, 10 AS sort_order, '商品主图' AS remark
  UNION ALL SELECT 'detail', '详情图', 'detail', 20, '商品详情图'
  UNION ALL SELECT 'sku', 'SKU图', 'sku', 30, 'SKU 对应图片'
  UNION ALL SELECT 'raw', '原始图', 'raw', 40, '未分类原始图片'
  UNION ALL SELECT 'generated', '生成图', 'generated', 50, 'AI 生成图片'
) t
WHERE g.enum_group_code = 'product_image_type'
  AND NOT EXISTS (
    SELECT 1
    FROM enum_items ei
    WHERE ei.enum_group_id = g.id
      AND ei.item_code = t.item_code
  );

-- =========================================================
-- 九、添加模拟数据 (用于开发和测试)
-- =========================================================

INSERT INTO `source_products` (`id`, `source_platform`, `source_product_id`, `source_url`, `title_cn`, `shop_name`, `collect_status`, `quality_status`) VALUES
(1, '1688', '751515286283', 'https://detail.1688.com/offer/751515286283.html', '创意桌面宇航员摆件家居装饰品', '义乌市创艺工艺品有限公司', 'success', 'ok'),
(2, '1688', '729631980895', 'https://detail.1688.com/offer/729631980895.html', '新款智能保温杯带温度显示', '永康市智能家居厂', 'success', 'ok');

INSERT INTO `product_skus` (`product_id`, `source_sku_id`, `sku_name`, `price`, `stock`) VALUES
(1, 'sku_astronaut_gold', '宇航员金色', 25.50, 100),
(1, 'sku_astronaut_silver', '宇航员银色', 25.50, 150),
(2, 'sku_cup_black', '智能保温杯黑色500ml', 35.00, 200),
(2, 'sku_cup_white', '智能保温杯白色500ml', 35.00, 250);

INSERT INTO `product_images` (`product_id`, `source_image_url`, `image_type`, `source_tag`, `sort_order`) VALUES
(1, 'https://cbu01.alicdn.com/img/ibank/O1CN01qJqKb21XIy3uQJ6oJ_!!2200538354891-0-cib.jpg', 'main', 'collector', 1),
(1, 'https://cbu01.alicdn.com/img/ibank/O1CN01mCj9tq1XIy3v3gS2y_!!2200538354891-0-cib.jpg', 'detail', 'collector', 2),
(2, 'https://cbu01.alicdn.com/img/ibank/O1CN017yA3kI1XIy3rX8V4R_!!2200538354891-0-cib.jpg', 'main', 'collector', 1),
(2, 'https://cbu01.alicdn.com/img/ibank/O1CN019y2r2g1XIy3uQKZ8b_!!2200538354891-0-cib.jpg', 'sku', 'collector', 2);

INSERT INTO `product_attributes` (`product_id`, `attr_name`, `attr_value`) VALUES
(1, '材质', '树脂'),
(1, '风格', '现代简约'),
(2, '材质', '304不锈钢'),
(2, '功能', '温度显示');


-- =========================================================
-- 七、补充索引说明
-- 说明：
-- 1. 首期主要围绕查询和工作台操作建立索引。
-- 2. 如果后续数据量继续扩大，再结合实际慢 SQL 增补复合索引。
-- =========================================================
