import cors from "cors";
import dotenv from "dotenv";
import express from "express";
import crypto from "node:crypto";
import fs from "node:fs/promises";
import path from "node:path";
import { fileURLToPath } from "node:url";
import pg from "pg";
import sharp from "sharp";

dotenv.config();

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const { Pool } = pg;
const app = express();
const port = Number(process.env.PORT || 3008);
const publicDir = path.join(__dirname, "..", "public");
const watermarkConfig = {
  enabled: process.env.IMAGE_WATERMARK_ENABLED !== "false",
  imagePath: process.env.IMAGE_WATERMARK_PATH || path.join(publicDir, "assets", "watermarks", "ozon-watermark.png"),
  outputDir: process.env.IMAGE_WATERMARK_OUTPUT_DIR || path.join(publicDir, "generated", "watermarked"),
  publicPath: process.env.IMAGE_WATERMARK_PUBLIC_PATH || "/generated/watermarked",
  scale: Number(process.env.IMAGE_WATERMARK_SCALE || 0.18),
  marginRatio: Number(process.env.IMAGE_WATERMARK_MARGIN_RATIO || 0.025)
};
const imageProviderConfig = {
  chatgpt2api: {
    baseUrl: process.env.CHATGPT2API_BASE_URL || "http://localhost:8000/v1",
    apiKey: process.env.CHATGPT2API_KEY || "chatgpt2api",
    imageModel: process.env.CHATGPT2API_IMAGE_MODEL || "gpt-image-2",
    textModel: process.env.CHATGPT2API_TEXT_MODEL || "gpt-5-5",
    timeoutMs: Number(process.env.CHATGPT2API_TIMEOUT_MS || 200000)
  },
  sub2api: {
    baseUrl: process.env.SUB2API_BASE_URL || "http://127.0.0.1:18033",
    apiKey: process.env.SUB2API_KEY || "",
    imageModel: process.env.SUB2API_IMAGE_MODEL || "gpt-image-2",
    imageSize: process.env.SUB2API_IMAGE_SIZE || "1024x1536",
    timeoutMs: Number(process.env.SUB2API_TIMEOUT_MS || 240000)
  }
};
const baiduTranslateConfig = {
  appId: process.env.BAIDU_TRANSLATE_APP_ID || "",
  secret: process.env.BAIDU_TRANSLATE_SECRET || "",
  timeoutMs: Number(process.env.BAIDU_TRANSLATE_TIMEOUT_MS || 15000)
};
const pool = new Pool({
  connectionString:
    process.env.DATABASE_URL || "postgres://1688_user:1688_password@localhost:54328/1688_collector"
});
const activeGenerationTaskRuns = new Set();
const defaultPromptTemplates = [
  {
    key: "product_facts",
    type: "analysis",
    name: "商品事实卡",
    variables: ["collected_product_info"],
    content: `你是一名跨境电商商品信息整理助手。请只根据下面的 1688 采集信息，总结一份“商品事实卡”。
严格输出格式：
尺寸：
重量：
功能：
特点：
材质：

要求：
1. 只输出上述字段，不要寒暄，不要解释，不要写“以下是”
2. 使用中文
3. 只写客观事实，不要营销夸大
4. 不要生成 Ozon 标题或简介
5. 功能和特点必须来自标题、SKU、属性或用户选择的信息，不能推测不存在的卖点
6. 没有的信息写“未采集到”

采集信息：
{{collected_product_info}}`
  },
  {
    key: "ozon_title",
    type: "title",
    name: "Ozon 俄文标题",
    variables: ["ozon_category", "ozon_category_requirements", "ozon_examples", "product_facts"],
    content: `我们现在需要生成一个 Ozon 的产品标题，
该标题需要符合平台的命名方式。
我现在要做的一个类目是：【{{ozon_category}}】
该类目的要求是：【{{ozon_category_requirements}}】
举例：【{{ozon_examples}}】
要求是俄语。
该产品的特征是：【{{product_facts}}】`
  },
  {
    key: "ozon_description",
    type: "description",
    name: "Ozon 富内容简介",
    variables: ["generated_title"],
    content: `你是一名熟悉 Ozon 平台规则的俄语电商运营专家。
我将提供商品的俄文标题，请根据标题内容，分析商品类型和用途，
并生成可用于 Ozon JSON 富内容的商品描述文本。
严格要求：
1. 仅使用俄文输出
2. 不使用营销词（如 лучший, супер, премиум, №1 等）
3. 不使用功效承诺或医疗用语
4. 内容必须符合俄罗斯本地电商表达习惯
5. 内容必须客观、真实、信息化
6. 不添加标题中不存在的虚假参数
7. 不使用特殊符号或表情
8. 适合 Ozon 富内容模块使用
内容结构必须包含：
1. 商品概述（2–3句）
2. 主要特点（4–6条）
3. 使用场景（2–4条）
4. 商品优势说明（2–3句）
5. 适用人群
输出为纯文本段落，不要 JSON，不要解释。
商品标题：
【{{generated_title}}】`
  },
  {
    key: "ozon_main_image",
    type: "image_main",
    name: "Ozon 主图",
    variables: [
      "product_title_cn",
      "usage_scene",
      "target_audience",
      "product_facts"
    ],
    content: `这是我的商品图片。
请帮我生成一张【Ozon / 俄罗斯电商】商品主图，
风格参考俄罗斯电商爆款。
产品类型：【{{product_title_cn}}】
使用场景：【{{usage_scene}}】
目标人群：【{{target_audience}}】
画面要求：
- 产品居中，占画面 50% 左右
- 背景为简洁渐变或虚化场景
- 整体偏“电商卖货图”，不是品牌海报
文案要求（俄文）：
- 顶部大标题：产品名称（大字、粗体）
- 副标题：用途或使用场景
- 明确参数（数字 + 单位）
- 3–5 个图标卖点（安全 / 亮度高 / 容量 / 便携性等）
- 可加入“保证 / 全新 / 适用率”等标签
设计风格：
- 高对比配色
- 信息清晰
- 适合 Ozon 主图审核
- 偏中端偏实用，不走廉价风
- 不用太多文字
- 如果原图片存在水印，去掉原图片水印
- 如果用户未要求，不要自作主张在图片上添加商品信息
- 去掉原图品牌信息（可能在图片中的左上、左下、右上、右下角）
- 不要擅自添加尺寸信息
- 合理搜索产品信息，不要夸大商品
- 图片比例 3:4
商品事实：【{{product_facts}}】`
  },
  {
    key: "ozon_secondary_image",
    type: "image_secondary",
    name: "Ozon 副图",
    variables: ["product_facts", "image_note"],
    content: `你是一名专业的 Ozon 俄罗斯电商视觉设计师。
我是 Ozon 卖家，我将提供一张商品原图，请基于该图片生成一张新的 Ozon 商品附图。
严格要求：
1. 保持产品本身完全不变（形状、颜色、结构、比例、颜色不可修改）
2. 图片中的所有中文必须替换为俄文
3. 俄文表达必须符合俄罗斯本地电商语言习惯
4. 保持原有信息结构与表达逻辑
5. 可优化排版，使其更符合 Ozon / Wildberries 电商附图风格
6. 图片整体风格精致、专业、电商化
7. 图片比例必须为 3:4
8. 图片文件大小必须小于 2.0 MB
9. 分辨率适合 Ozon（建议 900×1200 或 1200×1600）
10. 不添加不存在的功能或参数
11. 一张原图只生成一张对应的新图片
12. 最终结果直接以图片形式输出
用途：Ozon 商品详情附图
商品事实：【{{product_facts}}】
本图补充说明：【{{image_note}}】
请基于我接下来上传的图片生成。`
  },
  {
    key: "ozon_size_weight_image",
    type: "image_package",
    name: "Ozon 尺寸 / 重量图",
    variables: ["product_facts", "image_role", "image_note"],
    content: `你是一名专业的 Ozon 俄罗斯电商视觉设计师。
请生成一张【尺寸 / 重量说明图】，图片比例 3:4。
只允许使用已确认商品事实中的尺寸、重量、件数、包装尺寸或包装重量。
如果商品事实中没有尺寸或重量，不要自行添加任何数字参数。
画面要求：
- 保持商品主体不变
- 重点表达尺寸、重量或包装参数
- 参数使用俄文，数字和单位清晰
- 版式清爽，适合 Ozon 商品附图
- 不添加不存在的功能、材质、容量、承重或功效
商品事实：【{{product_facts}}】
本图补充说明：【{{image_note}}】
请基于参考图生成；如果没有参考图，则按商品事实生成一张客观参数说明图。`
  },
  {
    key: "ozon_material_image",
    type: "image_package",
    name: "Ozon 材质 / 工艺图",
    variables: ["product_facts", "image_role", "image_note"],
    content: `你是一名专业的 Ozon 俄罗斯电商视觉设计师。
请生成一张【材质 / 工艺说明图】，图片比例 3:4。
只表达商品事实中已确认的材质、工艺、表面细节或结构特点。
画面要求：
- 保持商品形状、颜色、结构不变
- 可以做局部放大、细节标注、质感展示
- 所有文字使用俄文
- 不夸大耐用、防水、防摔、环保等未确认卖点
- 不添加不存在的材质或工艺
商品事实：【{{product_facts}}】
本图补充说明：【{{image_note}}】
请基于参考图生成；如果没有参考图，则生成客观材质说明图。`
  },
  {
    key: "ozon_usage_scene_image",
    type: "image_package",
    name: "Ozon 使用场景图",
    variables: ["product_facts", "image_role", "image_note"],
    content: `你是一名专业的 Ozon 俄罗斯电商视觉设计师。
请生成一张【使用场景图】，图片比例 3:4。
只使用商品事实中已确认的使用场景、目标人群和用途。
画面要求：
- 产品主体清晰，场景真实自然
- 场景不要超过已确认范围
- 文字使用俄文，简洁说明用途
- 不添加不存在的人群、用途、功能或使用环境
- 电商附图风格，清晰、实用、不廉价
商品事实：【{{product_facts}}】
本图补充说明：【{{image_note}}】
请基于参考图生成；如果没有参考图，则根据已确认场景生成。`
  },
  {
    key: "ozon_detail_closeup_image",
    type: "image_package",
    name: "Ozon 细节特写图",
    variables: ["product_facts", "image_role", "image_note"],
    content: `你是一名专业的 Ozon 俄罗斯电商视觉设计师。
请生成一张【细节特写图】，图片比例 3:4。
用于展示商品局部、纹理、结构、边缘、接口或已确认卖点。
画面要求：
- 保持产品本身不变
- 可以加入局部放大镜、箭头或俄文标注
- 标注必须来自已确认商品事实
- 不添加虚假参数或未确认功能
- 画面干净，适合作为 Ozon 附图
商品事实：【{{product_facts}}】
本图补充说明：【{{image_note}}】
请基于参考图生成；如果没有参考图，则生成客观细节展示图。`
  },
  {
    key: "ozon_sku_color_image",
    type: "image_package",
    name: "Ozon SKU / 颜色图",
    variables: ["product_facts", "image_role", "image_note"],
    content: `你是一名专业的 Ozon 俄罗斯电商视觉设计师。
请生成一张【SKU / 颜色 / 款式图】，图片比例 3:4。
只展示已确认的当前 SKU、颜色、款式、规格或套装内容。
画面要求：
- 保持各 SKU 外观真实
- 俄文标注颜色、款式或规格
- 不添加不存在的颜色、件数或型号
- 如果只有一个 SKU，则做成当前款式展示图
- 信息层级清晰，适合 Ozon 买家快速理解
商品事实：【{{product_facts}}】
本图补充说明：【{{image_note}}】
请基于参考图生成；如果没有参考图，则根据已确认 SKU 信息生成。`
  },
  {
    key: "ozon_package_image",
    type: "image_package",
    name: "Ozon 包装 / 套装图",
    variables: ["product_facts", "image_role", "image_note"],
    content: `你是一名专业的 Ozon 俄罗斯电商视觉设计师。
请生成一张【包装 / 套装内容图】，图片比例 3:4。
只展示已确认的包装方式、件数、套装内容、包装尺寸或包装重量。
画面要求：
- 清楚表达买家收到什么
- 所有文字使用俄文
- 没有确认件数时，不写“X 件套”
- 没有确认包装信息时，不编造包装
- 画面真实、规整、适合 Ozon 附图
商品事实：【{{product_facts}}】
本图补充说明：【{{image_note}}】
请基于参考图生成；如果没有参考图，则生成客观包装/套装说明图。`
  },
  {
    key: "ozon_quality_check_image",
    type: "image_package",
    name: "Ozon 细节 / 备用图",
    variables: ["product_facts", "image_role", "image_note"],
    content: `你是一名专业的 Ozon 俄罗斯电商视觉设计师。
请生成一张【细节 / 备用补充图】，图片比例 3:4。
这张图用于补充展示商品外观、局部、背面、使用角度或替换图。
画面要求：
- 不强行添加参数
- 不添加未确认功能、材质、尺寸或卖点
- 可以做干净背景、局部特写、组合展示
- 文字尽量少，若有文字必须为俄文
- 保持商品本身真实不变
商品事实：【{{product_facts}}】
本图补充说明：【{{image_note}}】
请基于参考图生成；如果没有参考图，则生成一张客观补充展示图。`
  }
];

app.use(cors({ origin: process.env.CORS_ORIGIN || "*" }));
app.use(express.json({ limit: "25mb" }));
app.use(express.static(publicDir));

app.get("/", (_req, res) => {
  res.sendFile(path.join(publicDir, "index.html"));
});

app.get("/health", async (_req, res) => {
  const result = await pool.query("SELECT NOW() AS now");
  res.json({ ok: true, dbTime: result.rows[0].now });
});

app.post("/api/products/import/1688", async (req, res, next) => {
  const client = await pool.connect();

  try {
    const product = normalizeProduct(req.body);
    await client.query("BEGIN");
    const productId = await upsertProduct(client, product);

    await client.query("DELETE FROM product_images WHERE product_id = $1", [productId]);
    await client.query("DELETE FROM product_skus WHERE product_id = $1", [productId]);
    await client.query("DELETE FROM product_attributes WHERE product_id = $1", [productId]);

    await insertImages(client, productId, product.images);
    await insertSkus(client, productId, product.skus);
    await insertAttributes(client, productId, product.attributes);

    await client.query("COMMIT");
    res.json({
      ok: true,
      productId,
      sourceProductId: product.platformProductId
    });
  } catch (error) {
    await client.query("ROLLBACK");
    next(error);
  } finally {
    client.release();
  }
});

app.get("/api/products", async (req, res, next) => {
  try {
    const limit = clampNumber(req.query.limit, 1, 100, 30);
    const offset = clampNumber(req.query.offset, 0, 100000, 0);
    const result = await pool.query(
      `SELECT
        p.id,
        p.source,
        p.source_product_id AS "sourceProductId",
        p.source_url AS "sourceUrl",
        p.canonical_url AS "canonicalUrl",
        p.title_cn AS title,
        p.shop_name AS "shopName",
        p.display_price AS "displayPrice",
        p.price_min AS "priceMin",
        p.sold_count_text AS "soldCountText",
        p.created_at AS "createdAt",
        p.updated_at AS "updatedAt",
        COALESCE(img.main_image, '') AS "mainImage",
        COALESCE(sku.sku_count, 0)::int AS "skuCount",
        COALESCE(image_count.image_count, 0)::int AS "imageCount",
        (workspace.product_id IS NOT NULL) AS "hasWorkspace",
        COALESCE(selection.selected_count, 0)::int AS "selectedImageCount"
      FROM products p
      LEFT JOIN LATERAL (
        SELECT image_url AS main_image
        FROM product_images
        WHERE product_id = p.id AND image_type = 'main'
        ORDER BY sort_order ASC, id ASC
        LIMIT 1
      ) img ON TRUE
      LEFT JOIN LATERAL (
        SELECT COUNT(*) AS sku_count
        FROM product_skus
        WHERE product_id = p.id
      ) sku ON TRUE
      LEFT JOIN LATERAL (
        SELECT COUNT(*) AS image_count
        FROM product_images
        WHERE product_id = p.id
      ) image_count ON TRUE
      LEFT JOIN product_workspaces workspace ON workspace.product_id = p.id
      LEFT JOIN LATERAL (
        SELECT COUNT(*) AS selected_count
        FROM product_image_selections
        WHERE product_id = p.id AND is_selected = TRUE
      ) selection ON TRUE
      ORDER BY p.updated_at DESC
      LIMIT $1 OFFSET $2`,
      [limit, offset]
    );
    res.json({ ok: true, items: result.rows });
  } catch (error) {
    next(error);
  }
});

app.get("/api/prompt-templates", async (_req, res, next) => {
  try {
    const result = await pool.query(
      `SELECT template_key AS key, template_type AS type, name, content, variables, is_enabled AS "isEnabled",
        updated_at AS "updatedAt"
       FROM prompt_templates
       ORDER BY id`
    );
    res.json({ ok: true, items: result.rows });
  } catch (error) {
    next(error);
  }
});

app.put("/api/prompt-templates/:key", async (req, res, next) => {
  try {
    const key = String(req.params.key || "").trim();
    const template = req.body || {};
    if (!key) throw new Error("Missing template key");
    if (!template.name) throw new Error("Missing template name");
    if (!template.content) throw new Error("Missing template content");

    const result = await pool.query(
      `UPDATE prompt_templates
       SET name = $2, content = $3, variables = $4, is_enabled = $5, updated_at = NOW()
       WHERE template_key = $1
       RETURNING template_key AS key, template_type AS type, name, content, variables, is_enabled AS "isEnabled",
        updated_at AS "updatedAt"`,
      [key, template.name, template.content, JSON.stringify(template.variables || []), template.isEnabled !== false]
    );

    if (!result.rows[0]) {
      res.status(404).json({ ok: false, error: "Template not found" });
      return;
    }

    res.json({ ok: true, item: result.rows[0] });
  } catch (error) {
    next(error);
  }
});

app.get("/api/ozon-categories", async (req, res, next) => {
  try {
    const query = String(req.query.q || "").trim();
    const params = [];
    let where = "";
    if (query) {
      params.push(`%${query}%`);
      where = "WHERE category_name ILIKE $1";
    }

    const result = await pool.query(
      `SELECT id, category_name AS "categoryName", title_requirements AS "titleRequirements",
        correct_examples AS "correctExamples", incorrect_examples AS "incorrectExamples",
        updated_at AS "updatedAt"
       FROM ozon_categories
       ${where}
       ORDER BY category_name
       LIMIT 50`,
      params
    );
    res.json({ ok: true, items: result.rows });
  } catch (error) {
    next(error);
  }
});

app.post("/api/ozon-categories", async (req, res, next) => {
  try {
    const category = req.body || {};
    const categoryName = String(category.categoryName || "").trim();
    if (!categoryName) throw new Error("Missing categoryName");

    const result = await pool.query(
      `INSERT INTO ozon_categories (
        category_name, title_requirements, correct_examples, incorrect_examples
      )
      VALUES ($1, $2, $3, $4)
      ON CONFLICT (category_name)
      DO UPDATE SET
        title_requirements = EXCLUDED.title_requirements,
        correct_examples = EXCLUDED.correct_examples,
        incorrect_examples = EXCLUDED.incorrect_examples,
        updated_at = NOW()
      RETURNING id, category_name AS "categoryName", title_requirements AS "titleRequirements",
        correct_examples AS "correctExamples", incorrect_examples AS "incorrectExamples",
        updated_at AS "updatedAt"`,
      [
        categoryName,
        category.titleRequirements || "",
        category.correctExamples || "",
        category.incorrectExamples || ""
      ]
    );
    res.json({ ok: true, item: result.rows[0] });
  } catch (error) {
    next(error);
  }
});

app.put("/api/ozon-categories/:id", async (req, res, next) => {
  try {
    const id = Number(req.params.id);
    const category = req.body || {};
    const categoryName = String(category.categoryName || "").trim();
    if (!id) throw new Error("Missing category id");
    if (!categoryName) throw new Error("Missing categoryName");

    const result = await pool.query(
      `UPDATE ozon_categories
       SET category_name = $2,
         title_requirements = $3,
         correct_examples = $4,
         incorrect_examples = $5,
         updated_at = NOW()
       WHERE id = $1
       RETURNING id, category_name AS "categoryName", title_requirements AS "titleRequirements",
        correct_examples AS "correctExamples", incorrect_examples AS "incorrectExamples",
        updated_at AS "updatedAt"`,
      [
        id,
        categoryName,
        category.titleRequirements || "",
        category.correctExamples || "",
        category.incorrectExamples || ""
      ]
    );

    if (!result.rows[0]) {
      res.status(404).json({ ok: false, error: "Category not found" });
      return;
    }

    res.json({ ok: true, item: result.rows[0] });
  } catch (error) {
    if (error.code === "23505") {
      res.status(409).json({ ok: false, error: "类目名称已存在" });
      return;
    }
    next(error);
  }
});

app.get("/api/products/:id/workspace", async (req, res, next) => {
  try {
    const productId = Number(req.params.id);
    const [workspace, imageSelections] = await Promise.all([
      pool.query(
        `SELECT selected_sku_id AS "selectedSkuId", ozon_category_id AS "ozonCategoryId",
          translated_title_ru AS "translatedTitleRu",
          ozon_category AS "ozonCategory",
          ozon_category_requirements AS "ozonCategoryRequirements", ozon_examples AS "ozonExamples",
          ozon_bad_examples AS "ozonBadExamples",
          usage_scene AS "usageScene", target_audience AS "targetAudience", product_facts AS "productFacts",
          fact_fields AS "factFields",
          extra_details AS "extraDetails", generated_title AS "generatedTitle",
          generated_description AS "generatedDescription", updated_at AS "updatedAt"
         FROM product_workspaces WHERE product_id = $1`,
        [productId]
      ),
      pool.query(
        `SELECT image_url AS "imageUrl", is_selected AS "isSelected", image_role AS "imageRole",
          template_key AS "templateKey", user_note AS "userNote", prompt_text AS "promptText",
          sort_order AS "sortOrder", updated_at AS "updatedAt"
         FROM product_image_selections WHERE product_id = $1 ORDER BY sort_order, id`,
        [productId]
      )
    ]);

    res.json({
      ok: true,
      item: workspace.rows[0] || defaultWorkspace(),
      imageSelections: imageSelections.rows
    });
  } catch (error) {
    next(error);
  }
});

app.post("/api/products/:id/translate-title", async (req, res, next) => {
  try {
    const productId = Number(req.params.id);
    const force = Boolean(req.body?.force);
    const productResult = await pool.query(
      `SELECT p.title_cn AS title,
        workspace.translated_title_ru AS "translatedTitleRu"
       FROM products p
       LEFT JOIN product_workspaces workspace ON workspace.product_id = p.id
       WHERE p.id = $1`,
      [productId]
    );
    const product = productResult.rows[0];
    if (!product) {
      res.status(404).json({ ok: false, error: "Product not found" });
      return;
    }

    if (!force && product.translatedTitleRu) {
      res.json({ ok: true, text: product.translatedTitleRu, cached: true });
      return;
    }

    const translatedTitle = await translateWithBaidu(product.title);
    await pool.query(
      `INSERT INTO product_workspaces (product_id, translated_title_ru)
       VALUES ($1, $2)
       ON CONFLICT (product_id)
       DO UPDATE SET translated_title_ru = EXCLUDED.translated_title_ru, updated_at = NOW()`,
      [productId, translatedTitle]
    );

    res.json({ ok: true, text: translatedTitle, cached: false });
  } catch (error) {
    next(error);
  }
});

app.post("/api/translate", async (req, res, next) => {
  try {
    const text = String(req.body?.text || "").trim();
    const from = String(req.body?.from || "auto").trim() || "auto";
    const to = String(req.body?.to || "zh").trim() || "zh";
    if (!text) throw new Error("Missing text");
    const translatedText = await translateWithBaidu(text, { from, to });
    res.json({ ok: true, text: translatedText });
  } catch (error) {
    next(error);
  }
});

app.put("/api/products/:id/workspace", async (req, res, next) => {
  const client = await pool.connect();
  try {
    const productId = Number(req.params.id);
    const workspace = req.body?.workspace || {};
    const imageSelections = Array.isArray(req.body?.imageSelections) ? req.body.imageSelections : [];

    await client.query("BEGIN");
    await client.query(
      `INSERT INTO product_workspaces (
        product_id, selected_sku_id, ozon_category_id, translated_title_ru,
        ozon_category, ozon_category_requirements, ozon_examples,
        ozon_bad_examples,
        usage_scene, target_audience, product_facts, fact_fields, extra_details, generated_title, generated_description
      )
      VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11, $12::jsonb, $13, $14, $15)
      ON CONFLICT (product_id)
      DO UPDATE SET
        selected_sku_id = EXCLUDED.selected_sku_id,
        ozon_category_id = EXCLUDED.ozon_category_id,
        translated_title_ru = EXCLUDED.translated_title_ru,
        ozon_category = EXCLUDED.ozon_category,
        ozon_category_requirements = EXCLUDED.ozon_category_requirements,
        ozon_examples = EXCLUDED.ozon_examples,
        ozon_bad_examples = EXCLUDED.ozon_bad_examples,
        usage_scene = EXCLUDED.usage_scene,
        target_audience = EXCLUDED.target_audience,
        product_facts = EXCLUDED.product_facts,
        fact_fields = EXCLUDED.fact_fields,
        extra_details = EXCLUDED.extra_details,
        generated_title = EXCLUDED.generated_title,
        generated_description = EXCLUDED.generated_description,
        updated_at = NOW()`,
      [
        productId,
        workspace.selectedSkuId || "",
        nullableInteger(workspace.ozonCategoryId),
        workspace.translatedTitleRu || "",
        workspace.ozonCategory || "",
        workspace.ozonCategoryRequirements || "",
        workspace.ozonExamples || "",
        workspace.ozonBadExamples || "",
        workspace.usageScene || "",
        workspace.targetAudience || "",
        workspace.productFacts || "",
        JSON.stringify(Array.isArray(workspace.factFields) ? workspace.factFields : []),
        workspace.extraDetails || "",
        workspace.generatedTitle || "",
        workspace.generatedDescription || ""
      ]
    );

    await client.query("DELETE FROM product_image_selections WHERE product_id = $1", [productId]);

    for (const [index, image] of imageSelections.entries()) {
      if (!image.imageUrl) continue;
      await client.query(
        `INSERT INTO product_image_selections (
          product_id, image_url, is_selected, image_role, template_key, user_note, prompt_text, sort_order
        )
        VALUES ($1, $2, $3, $4, $5, $6, $7, $8)`,
        [
          productId,
          image.imageUrl,
          Boolean(image.isSelected),
          image.imageRole || "secondary",
          image.templateKey || "ozon_secondary_image",
          image.userNote || "",
          image.promptText || "",
          nullableInteger(image.sortOrder) ?? index
        ]
      );
    }

    const [savedWorkspace, savedSelections] = await Promise.all([
      client.query(
        `SELECT selected_sku_id AS "selectedSkuId", ozon_category_id AS "ozonCategoryId",
          translated_title_ru AS "translatedTitleRu",
          ozon_category AS "ozonCategory",
          ozon_category_requirements AS "ozonCategoryRequirements", ozon_examples AS "ozonExamples",
          ozon_bad_examples AS "ozonBadExamples",
          usage_scene AS "usageScene", target_audience AS "targetAudience", product_facts AS "productFacts",
          fact_fields AS "factFields",
          extra_details AS "extraDetails", generated_title AS "generatedTitle",
          generated_description AS "generatedDescription", updated_at AS "updatedAt"
         FROM product_workspaces WHERE product_id = $1`,
        [productId]
      ),
      client.query(
        `SELECT image_url AS "imageUrl", is_selected AS "isSelected", image_role AS "imageRole",
          template_key AS "templateKey", user_note AS "userNote", prompt_text AS "promptText",
          sort_order AS "sortOrder", updated_at AS "updatedAt"
         FROM product_image_selections WHERE product_id = $1 ORDER BY sort_order, id`,
        [productId]
      )
    ]);

    await client.query("COMMIT");
    res.json({
      ok: true,
      item: savedWorkspace.rows[0] || defaultWorkspace(),
      imageSelections: savedSelections.rows
    });
  } catch (error) {
    await client.query("ROLLBACK");
    next(error);
  } finally {
    client.release();
  }
});

app.post("/api/products/:id/ai-summary", async (req, res, next) => {
  try {
    const productId = Number(req.params.id);
    const summaryType = String(req.body?.type || "").trim();
    if (!productId) throw new Error("Missing product id");
    if (!["product_facts", "ozon_title", "ozon_description"].includes(summaryType)) {
      throw new Error("Invalid summary type");
    }

    const [productResult, skuResult, attributeResult, workspaceResult] = await Promise.all([
      pool.query(
        `SELECT id, title_cn AS title, display_price AS "displayPrice", min_order_quantity AS "minOrderQuantity",
          sold_count_text AS "soldCountText", repurchase_rate_text AS "repurchaseRateText",
          shop_name AS "shopName", shop_location AS "shopLocation"
         FROM products WHERE id = $1`,
        [productId]
      ),
      pool.query(
        `SELECT source_sku_id AS "sourceSkuId", sku_name AS "skuName", attributes, price, stock,
          weight_gram AS "weightGram", length_cm AS "lengthCm", width_cm AS "widthCm", height_cm AS "heightCm"
         FROM product_skus WHERE product_id = $1 ORDER BY id LIMIT 30`,
        [productId]
      ),
      pool.query(
        `SELECT attr_name AS name, attr_value AS value
         FROM product_attributes WHERE product_id = $1 ORDER BY id LIMIT 40`,
        [productId]
      ),
      pool.query(
        `SELECT selected_sku_id AS "selectedSkuId", usage_scene AS "usageScene",
          target_audience AS "targetAudience", ozon_category AS "ozonCategory",
          ozon_category_requirements AS "ozonCategoryRequirements", ozon_examples AS "ozonExamples",
          ozon_bad_examples AS "ozonBadExamples", product_facts AS "productFacts",
          fact_fields AS "factFields",
          generated_title AS "generatedTitle", generated_description AS "generatedDescription"
         FROM product_workspaces WHERE product_id = $1`,
        [productId]
      )
    ]);

    const product = productResult.rows[0];
    if (!product) throw new Error("Product not found");

    const collectedProductInfo = buildCollectedProductInfo({
      product,
      skus: skuResult.rows,
      attributes: attributeResult.rows,
      workspace: workspaceResult.rows[0] || {}
    });
    const prompt = await buildAiTemplatePrompt(summaryType, {
      product,
      workspace: workspaceResult.rows[0] || {},
      collectedProductInfo
    });
    const text = await executeChatgpt2apiText(prompt);
    res.json({ ok: true, text });
  } catch (error) {
    next(error);
  }
});

app.get("/api/products/:id/generation-tasks", async (req, res, next) => {
  try {
    const productId = Number(req.params.id);
    const tasks = await getGenerationTasks(productId);
    res.json({ ok: true, items: tasks });
  } catch (error) {
    next(error);
  }
});

app.get("/api/generation-tasks/:id/download-image", async (req, res, next) => {
  try {
    const id = Number(req.params.id);
    if (!id) throw new Error("Missing task id");

    const result = await pool.query(
      `SELECT t.id, t.result_image_url AS "resultImageUrl", t.image_role AS "imageRole",
        t.selected_sku_name AS "selectedSkuName", p.source_product_id AS "sourceProductId"
       FROM image_generation_tasks t
       JOIN products p ON p.id = t.product_id
       WHERE t.id = $1
         AND t.status = 'succeeded'
         AND t.result_image_url IS NOT NULL
         AND t.result_image_url <> ''`,
      [id]
    );
    const task = result.rows[0];
    if (!task) {
      res.status(404).json({ ok: false, error: "没有找到已生成图片" });
      return;
    }

    const image = await readGeneratedImage(task.resultImageUrl);
    const filename = buildGeneratedImageFilename(task, image.extension);
    res.setHeader("Content-Type", image.mimeType || "application/octet-stream");
    res.setHeader(
      "Content-Disposition",
      `attachment; filename="${filename}"; filename*=UTF-8''${encodeURIComponent(filename)}`
    );
    res.send(image.buffer);
  } catch (error) {
    next(error);
  }
});

app.delete("/api/products/:id/generation-tasks", async (req, res, next) => {
  try {
    const productId = Number(req.params.id);
    if (!productId) throw new Error("Missing product id");

    const result = await pool.query("DELETE FROM image_generation_tasks WHERE product_id = $1", [productId]);
    res.json({ ok: true, deletedCount: result.rowCount || 0, items: [] });
  } catch (error) {
    next(error);
  }
});

app.post("/api/products/:id/generation-tasks/from-selections", async (req, res, next) => {
  const client = await pool.connect();
  try {
    const productId = Number(req.params.id);
    if (!productId) throw new Error("Missing product id");

    const [workspaceResult, skuResult, selectionsResult] = await Promise.all([
      client.query(
        `SELECT selected_sku_id AS "selectedSkuId", ozon_category AS "ozonCategory",
          usage_scene AS "usageScene", target_audience AS "targetAudience",
          product_facts AS "productFacts", fact_fields AS "factFields", extra_details AS "extraDetails",
          generated_title AS "generatedTitle", generated_description AS "generatedDescription"
         FROM product_workspaces WHERE product_id = $1`,
        [productId]
      ),
      client.query(
        `SELECT source_sku_id AS "sourceSkuId", sku_name AS "skuName", attributes, price, stock,
          image_url AS "imageUrl", weight_gram AS "weightGram", length_cm AS "lengthCm",
          width_cm AS "widthCm", height_cm AS "heightCm", volume_cm3 AS "volumeCm3"
         FROM product_skus WHERE product_id = $1 ORDER BY id`,
        [productId]
      ),
      client.query(
        `SELECT image_url AS "imageUrl", image_role AS "imageRole", template_key AS "templateKey",
          user_note AS "userNote", prompt_text AS "promptText", sort_order AS "sortOrder"
         FROM product_image_selections
         WHERE product_id = $1 AND is_selected = TRUE
         ORDER BY sort_order, id`,
        [productId]
      )
    ]);

    const workspace = workspaceResult.rows[0];
    if (!workspace) throw new Error("请先保存工作台");
    if (!selectionsResult.rows.length) throw new Error("请先选择要生成的图片");

    const missingPrompt = selectionsResult.rows.find((item) => !String(item.promptText || "").trim());
    if (missingPrompt) {
      throw new Error("存在选中图片没有最终提示词，请先点击“生成提示词草稿”并保存工作台");
    }

    const selectedSku = skuResult.rows.find(
      (sku) => String(sku.sourceSkuId || sku.skuName || "") === String(workspace.selectedSkuId || "")
    );

    await client.query("BEGIN");
    for (const selection of selectionsResult.rows) {
      await client.query(
        `INSERT INTO image_generation_tasks (
          product_id, selected_sku_id, selected_sku_name, source_image_url, image_role, template_key,
          prompt_text, status, provider, request_payload
        )
        VALUES ($1, $2, $3, $4, $5, $6, $7, 'pending', $8, $9)`,
        [
          productId,
          workspace.selectedSkuId || "",
          selectedSku?.skuName || "",
          selection.imageUrl,
          selection.imageRole || "secondary",
          selection.templateKey || "",
          selection.promptText,
          req.body?.provider || "",
          JSON.stringify({
            source: "workspace_selection",
            workspace,
            selectedSku: selectedSku || null,
            image: selection
          })
        ]
      );
    }

    const tasks = await getGenerationTasks(productId, client);
    await client.query("COMMIT");
    res.json({ ok: true, count: selectionsResult.rows.length, items: tasks });
  } catch (error) {
    await client.query("ROLLBACK").catch(() => {});
    next(error);
  } finally {
    client.release();
  }
});

app.post("/api/products/:id/generation-tasks/from-role", async (req, res, next) => {
  const client = await pool.connect();
  try {
    const productId = Number(req.params.id);
    const role = String(req.body?.imageRole || "").trim();
    if (!productId) throw new Error("Missing product id");
    if (!role) throw new Error("请选择图包位");

    const [workspaceResult, skuResult, selectionsResult] = await Promise.all([
      client.query(
        `SELECT selected_sku_id AS "selectedSkuId", ozon_category AS "ozonCategory",
          usage_scene AS "usageScene", target_audience AS "targetAudience",
          product_facts AS "productFacts", fact_fields AS "factFields", extra_details AS "extraDetails",
          generated_title AS "generatedTitle", generated_description AS "generatedDescription"
         FROM product_workspaces WHERE product_id = $1`,
        [productId]
      ),
      client.query(
        `SELECT source_sku_id AS "sourceSkuId", sku_name AS "skuName", attributes, price, stock,
          image_url AS "imageUrl", weight_gram AS "weightGram", length_cm AS "lengthCm",
          width_cm AS "widthCm", height_cm AS "heightCm", volume_cm3 AS "volumeCm3"
         FROM product_skus WHERE product_id = $1 ORDER BY id`,
        [productId]
      ),
      client.query(
        `SELECT image_url AS "imageUrl", image_role AS "imageRole", template_key AS "templateKey",
          user_note AS "userNote", prompt_text AS "promptText", sort_order AS "sortOrder"
         FROM product_image_selections
         WHERE product_id = $1 AND is_selected = TRUE AND image_role = $2
         ORDER BY sort_order, id`,
        [productId, role]
      )
    ]);

    const workspace = workspaceResult.rows[0];
    if (!workspace) throw new Error("请先保存工作台");
    if (!selectionsResult.rows.length) throw new Error("请先为当前图包位选择参考图");

    const missingPrompt = selectionsResult.rows.find((item) => !String(item.promptText || "").trim());
    if (missingPrompt) throw new Error("当前图包位存在空提示词，请先检查模板和补充说明");

    const selectedSku = skuResult.rows.find(
      (sku) => String(sku.sourceSkuId || sku.skuName || "") === String(workspace.selectedSkuId || "")
    );

    const sourceImageUrls = selectionsResult.rows.map((selection) => selection.imageUrl).filter(Boolean);
    const firstSelection = selectionsResult.rows[0];
    await client.query("BEGIN");
    const result = await client.query(
      `INSERT INTO image_generation_tasks (
        product_id, selected_sku_id, selected_sku_name, source_image_url, image_role, template_key,
        prompt_text, status, provider, request_payload
      )
      VALUES ($1, $2, $3, $4, $5, $6, $7, 'pending', $8, $9)
      RETURNING ${generationTaskSelectFields()}`,
      [
        productId,
        workspace.selectedSkuId || "",
        selectedSku?.skuName || "",
        sourceImageUrls[0],
        role,
        firstSelection.templateKey || "",
        firstSelection.promptText,
        req.body?.provider || "",
        JSON.stringify({
          source: "package_role_selection",
          workspace,
          selectedSku: selectedSku || null,
          image: firstSelection,
          images: selectionsResult.rows,
          sourceImageUrls
        })
      ]
    );
    await client.query("COMMIT");
    const tasks = await getGenerationTasks(productId);
    res.json({ ok: true, count: 1, created: [result.rows[0]], items: tasks });
  } catch (error) {
    await client.query("ROLLBACK").catch(() => {});
    next(error);
  } finally {
    client.release();
  }
});

app.post("/api/products/:id/generation-tasks/manual", async (req, res, next) => {
  try {
    const productId = Number(req.params.id);
    if (!productId) throw new Error("Missing product id");

    const mode = req.body?.mode === "generate" ? "generate" : "edit";
    const promptText = String(req.body?.promptText || "").trim();
    const sourceImageUrls = Array.isArray(req.body?.sourceImageUrls)
      ? req.body.sourceImageUrls.map((url) => String(url || "").trim()).filter(Boolean)
      : [];
    const legacySourceImageUrl = String(req.body?.sourceImageUrl || "").trim();
    if (!sourceImageUrls.length && legacySourceImageUrl) sourceImageUrls.push(legacySourceImageUrl);
    const sourceImageUrl = sourceImageUrls[0] || "";
    const imageRole = sanitizeImageRole(req.body?.imageRole, mode);
    if (!promptText) throw new Error("请填写自由创作提示词");
    if (mode === "edit" && !sourceImageUrl) throw new Error("图生图需要选择参考图");

    const result = await pool.query(
      `INSERT INTO image_generation_tasks (
        product_id, selected_sku_id, selected_sku_name, source_image_url, image_role, template_key,
        prompt_text, status, provider, request_payload
      )
      VALUES ($1, '', $2, $3, $4, $5, $6, 'pending', $7, $8)
      RETURNING ${generationTaskSelectFields()}`,
      [
        productId,
        renderManualTaskSkuName(mode, imageRole),
        sourceImageUrl,
        imageRole,
        mode === "generate" ? "manual_text_to_image" : "manual_image_to_image",
        promptText,
        req.body?.provider || "",
        JSON.stringify({
          source: "manual_creation",
          mode,
          sourceImageUrl,
          sourceImageUrls
        })
      ]
    );

    const tasks = await getGenerationTasks(productId);
    res.json({ ok: true, count: 1, createdTask: result.rows[0], items: tasks });
  } catch (error) {
    next(error);
  }
});

function sanitizeImageRole(role, mode) {
  const value = String(role || "").trim();
  const allowedRoles = new Set([
    "main",
    "secondary",
    "size_weight",
    "material",
    "usage_scene",
    "detail_closeup",
    "sku_color",
    "package",
    "quality_check"
  ]);
  if (allowedRoles.has(value)) return value;
  return mode === "generate" ? "manual_generate" : "manual_edit";
}

function renderManualTaskSkuName(mode, imageRole) {
  const names = {
    main: "自由创作 · 主图",
    secondary: "自由创作 · 通用副图",
    size_weight: "自由创作 · 尺寸/重量图",
    material: "自由创作 · 材质图",
    usage_scene: "自由创作 · 使用场景图",
    detail_closeup: "自由创作 · 细节特写图",
    sku_color: "自由创作 · SKU/颜色图",
    package: "自由创作 · 包装/套装图",
    quality_check: "自由创作 · 质检备用图"
  };
  return names[imageRole] || (mode === "generate" ? "自由文生图" : "自由图生图");
}

app.patch("/api/generation-tasks/:id", async (req, res, next) => {
  try {
    const id = Number(req.params.id);
    const body = req.body || {};
    const allowedStatuses = new Set(["pending", "generating", "succeeded", "failed", "canceled"]);
    const status = body.status ? String(body.status) : "";
    if (!id) throw new Error("Missing task id");
    if (status && !allowedStatuses.has(status)) throw new Error("Invalid task status");

    const result = await pool.query(
      `UPDATE image_generation_tasks
       SET status = COALESCE($2, status),
         provider = COALESCE($3, provider),
         result_image_url = COALESCE($4, result_image_url),
         error_message = COALESCE($5, error_message),
         started_at = CASE WHEN $2 = 'generating' THEN NOW() ELSE started_at END,
         completed_at = CASE WHEN $2 IN ('succeeded', 'failed', 'canceled') THEN NOW() ELSE completed_at END,
         updated_at = NOW()
       WHERE id = $1
       RETURNING ${generationTaskSelectFields()}`,
      [
        id,
        status || null,
        body.provider ?? null,
        body.resultImageUrl ?? null,
        body.errorMessage ?? null
      ]
    );

    if (!result.rows[0]) {
      res.status(404).json({ ok: false, error: "Task not found" });
      return;
    }

    res.json({ ok: true, item: result.rows[0] });
  } catch (error) {
    next(error);
  }
});

app.post("/api/generation-tasks/:id/final", async (req, res, next) => {
  const client = await pool.connect();
  try {
    const id = Number(req.params.id);
    if (!id) throw new Error("Missing task id");

    await client.query("BEGIN");
    const taskResult = await client.query(
      `SELECT id, product_id, image_role, status, result_image_url
       FROM image_generation_tasks
       WHERE id = $1
       FOR UPDATE`,
      [id]
    );
    const task = taskResult.rows[0];
    if (!task) throw new Error("Task not found");
    if (task.status !== "succeeded" || !task.result_image_url) throw new Error("只能选择已生成成功的图片");

    await client.query(
      `UPDATE image_generation_tasks
       SET is_final = FALSE, updated_at = NOW()
       WHERE product_id = $1 AND image_role = $2`,
      [task.product_id, task.image_role]
    );
    const updated = await client.query(
      `UPDATE image_generation_tasks
       SET is_final = TRUE, updated_at = NOW()
       WHERE id = $1
       RETURNING ${generationTaskSelectFields()}`,
      [id]
    );
    await client.query("COMMIT");
    res.json({ ok: true, item: updated.rows[0], items: await getGenerationTasks(task.product_id) });
  } catch (error) {
    await client.query("ROLLBACK").catch(() => {});
    next(error);
  } finally {
    client.release();
  }
});

app.post("/api/generation-tasks/:id/run", async (req, res, next) => {
  try {
    const id = Number(req.params.id);
    if (!id) throw new Error("Missing task id");

    const task = await startGenerationTask(id, req.body?.provider || "chatgpt2api");
    res.json({ ok: true, item: task, started: task?.status === "generating" });
  } catch (error) {
    next(error);
  }
});

app.post("/api/products/:id/generation-tasks/run-next", async (req, res, next) => {
  try {
    const productId = Number(req.params.id);
    if (!productId) throw new Error("Missing product id");

    const nextTask = await pool.query(
      `SELECT id
       FROM image_generation_tasks
       WHERE product_id = $1 AND status = 'pending'
       ORDER BY created_at ASC, id ASC
       LIMIT 1`,
      [productId]
    );

    if (!nextTask.rows[0]) {
      const tasks = await getGenerationTasks(productId);
      res.json({ ok: true, item: null, items: tasks, message: "没有等待中的任务" });
      return;
    }

    const task = await startGenerationTask(nextTask.rows[0].id, req.body?.provider || "chatgpt2api");
    const tasks = await getGenerationTasks(productId);
    res.json({ ok: true, item: task, items: tasks });
  } catch (error) {
    next(error);
  }
});

app.get("/api/products/:id", async (req, res, next) => {
  try {
    const id = Number(req.params.id);
    const product = await pool.query(
      `SELECT
        id,
        source,
        source_product_id AS "sourceProductId",
        source_url AS "sourceUrl",
        canonical_url AS "canonicalUrl",
        title_cn AS title,
        shop_name AS "shopName",
        shop_login_id AS "shopLoginId",
        shop_company_name AS "shopCompanyName",
        shop_location AS "shopLocation",
        shop_years AS "shopYears",
        price_min AS "priceMin",
        price_max AS "priceMax",
        display_price AS "displayPrice",
        currency,
        min_order_quantity AS "minOrderQuantity",
        sold_count_text AS "soldCountText",
        repurchase_rate_text AS "repurchaseRateText",
        raw_json AS "rawJson",
        created_at AS "createdAt",
        updated_at AS "updatedAt"
      FROM products
      WHERE id = $1`,
      [id]
    );

    if (!product.rows[0]) {
      res.status(404).json({ ok: false, error: "Product not found" });
      return;
    }

    const [images, skus, attributes] = await Promise.all([
      pool.query(
        `SELECT image_url AS "imageUrl", image_type AS "imageType", sku_value AS "skuValue", sort_order AS "sortOrder"
         FROM product_images WHERE product_id = $1 ORDER BY image_type, sort_order, id`,
        [id]
      ),
      pool.query(
        `SELECT source_sku_id AS "sourceSkuId", sku_name AS "skuName", attributes, price, stock,
          image_url AS "imageUrl", weight_gram AS "weightGram", length_cm AS "lengthCm",
          width_cm AS "widthCm", height_cm AS "heightCm", volume_cm3 AS "volumeCm3"
         FROM product_skus WHERE product_id = $1 ORDER BY id`,
        [id]
      ),
      pool.query(
        `SELECT attr_name AS name, attr_value AS value
         FROM product_attributes WHERE product_id = $1 ORDER BY id`,
        [id]
      )
    ]);

    res.json({
      ok: true,
      item: {
        ...product.rows[0],
        images: images.rows,
        skus: skus.rows,
        attributes: attributes.rows
      }
    });
  } catch (error) {
    next(error);
  }
});

app.use((error, _req, res, _next) => {
  console.error(error);
  res.status(500).json({ ok: false, error: error.message || "Internal server error" });
});

await initDatabase();

app.listen(port, () => {
  console.log(`1688 collector backend listening on http://localhost:${port}`);
});

async function initDatabase() {
  await pool.query(`
    CREATE TABLE IF NOT EXISTS prompt_templates (
      id BIGSERIAL PRIMARY KEY,
      template_key VARCHAR(100) NOT NULL UNIQUE,
      template_type VARCHAR(50) NOT NULL,
      name VARCHAR(255) NOT NULL,
      content TEXT NOT NULL,
      variables JSONB DEFAULT '[]'::jsonb,
      is_enabled BOOLEAN DEFAULT TRUE,
      created_at TIMESTAMPTZ DEFAULT NOW(),
      updated_at TIMESTAMPTZ DEFAULT NOW()
    );

    CREATE INDEX IF NOT EXISTS idx_prompt_templates_type ON prompt_templates(template_type);

    CREATE TABLE IF NOT EXISTS ozon_categories (
      id BIGSERIAL PRIMARY KEY,
      category_name TEXT NOT NULL UNIQUE,
      title_requirements TEXT,
      correct_examples TEXT,
      incorrect_examples TEXT,
      created_at TIMESTAMPTZ DEFAULT NOW(),
      updated_at TIMESTAMPTZ DEFAULT NOW()
    );

    CREATE INDEX IF NOT EXISTS idx_ozon_categories_name
      ON ozon_categories USING gin (to_tsvector('simple', category_name));

    CREATE TABLE IF NOT EXISTS product_workspaces (
      id BIGSERIAL PRIMARY KEY,
      product_id BIGINT REFERENCES products(id) ON DELETE CASCADE,
      selected_sku_id VARCHAR(100),
      ozon_category_id BIGINT REFERENCES ozon_categories(id) ON DELETE SET NULL,
      translated_title_ru TEXT,
      ozon_category TEXT,
      ozon_category_requirements TEXT,
      ozon_examples TEXT,
      ozon_bad_examples TEXT,
      usage_scene TEXT,
      target_audience TEXT,
      product_facts TEXT,
      fact_fields JSONB DEFAULT '[]'::jsonb,
      extra_details TEXT,
      generated_title TEXT,
      generated_description TEXT,
      created_at TIMESTAMPTZ DEFAULT NOW(),
      updated_at TIMESTAMPTZ DEFAULT NOW(),
      UNIQUE(product_id)
    );

    CREATE TABLE IF NOT EXISTS product_image_selections (
      id BIGSERIAL PRIMARY KEY,
      product_id BIGINT REFERENCES products(id) ON DELETE CASCADE,
      image_url TEXT NOT NULL,
      is_selected BOOLEAN DEFAULT FALSE,
      image_role VARCHAR(50) DEFAULT 'secondary',
      template_key VARCHAR(100) DEFAULT 'ozon_secondary_image',
      user_note TEXT,
      prompt_text TEXT,
      sort_order INT DEFAULT 0,
      created_at TIMESTAMPTZ DEFAULT NOW(),
      updated_at TIMESTAMPTZ DEFAULT NOW(),
      UNIQUE(product_id, image_url)
    );

    CREATE INDEX IF NOT EXISTS idx_product_image_selections_product_id ON product_image_selections(product_id);

    CREATE TABLE IF NOT EXISTS image_generation_tasks (
      id BIGSERIAL PRIMARY KEY,
      product_id BIGINT REFERENCES products(id) ON DELETE CASCADE,
      selected_sku_id VARCHAR(100),
      selected_sku_name TEXT,
      source_image_url TEXT NOT NULL,
      image_role VARCHAR(50) NOT NULL DEFAULT 'secondary',
      template_key VARCHAR(100),
      prompt_text TEXT NOT NULL,
      status VARCHAR(30) NOT NULL DEFAULT 'pending',
      provider VARCHAR(80),
      result_image_url TEXT,
      is_final BOOLEAN DEFAULT FALSE,
      error_message TEXT,
      request_payload JSONB DEFAULT '{}'::jsonb,
      created_at TIMESTAMPTZ DEFAULT NOW(),
      updated_at TIMESTAMPTZ DEFAULT NOW(),
      started_at TIMESTAMPTZ,
      completed_at TIMESTAMPTZ,
      CONSTRAINT image_generation_tasks_status_check CHECK (
        status IN ('pending', 'generating', 'succeeded', 'failed', 'canceled')
      )
    );

    CREATE INDEX IF NOT EXISTS idx_image_generation_tasks_product_id ON image_generation_tasks(product_id);
    CREATE INDEX IF NOT EXISTS idx_image_generation_tasks_status ON image_generation_tasks(status);
  `);

  await pool.query(`
    ALTER TABLE product_workspaces
    ADD COLUMN IF NOT EXISTS ozon_category_id BIGINT REFERENCES ozon_categories(id) ON DELETE SET NULL;
    ALTER TABLE product_workspaces
    ADD COLUMN IF NOT EXISTS ozon_bad_examples TEXT;
    ALTER TABLE product_workspaces
    ADD COLUMN IF NOT EXISTS translated_title_ru TEXT;
    ALTER TABLE product_workspaces
    ADD COLUMN IF NOT EXISTS fact_fields JSONB DEFAULT '[]'::jsonb;
    ALTER TABLE image_generation_tasks
    ADD COLUMN IF NOT EXISTS is_final BOOLEAN DEFAULT FALSE;
  `);

  for (const template of defaultPromptTemplates) {
    await pool.query(
      `INSERT INTO prompt_templates (template_key, template_type, name, content, variables)
       VALUES ($1, $2, $3, $4, $5)
       ON CONFLICT (template_key) DO NOTHING`,
      [template.key, template.type, template.name, template.content, JSON.stringify(template.variables)]
    );
  }

  const refreshTemplateKeys = [
    "product_facts",
    "ozon_main_image",
    "ozon_secondary_image",
    "ozon_size_weight_image",
    "ozon_material_image",
    "ozon_usage_scene_image",
    "ozon_detail_closeup_image",
    "ozon_sku_color_image",
    "ozon_package_image",
    "ozon_quality_check_image",
    "ozon_title"
  ];
  for (const template of defaultPromptTemplates.filter((item) => refreshTemplateKeys.includes(item.key))) {
    await pool.query(
      `UPDATE prompt_templates
       SET content = $1, variables = $2, updated_at = NOW()
       WHERE template_key = $3
        AND (
          content LIKE '%{{extra_details}}%'
          OR variables::text LIKE '%extra_details%'
          OR content LIKE '%{{selected_sku_name}}%'
          OR variables::text LIKE '%selected_sku_name%'
          OR (template_key = 'ozon_title' AND content LIKE '%错误示例%')
        )`,
      [template.content, JSON.stringify(template.variables), template.key]
    );
  }
}

function generationTaskSelectFields(alias = "") {
  const prefix = alias ? `${alias}.` : "";
  return `
    ${prefix}id,
    ${prefix}product_id AS "productId",
    ${prefix}selected_sku_id AS "selectedSkuId",
    ${prefix}selected_sku_name AS "selectedSkuName",
    ${prefix}source_image_url AS "sourceImageUrl",
    ${prefix}image_role AS "imageRole",
    ${prefix}template_key AS "templateKey",
    ${prefix}prompt_text AS "promptText",
    ${prefix}status,
    ${prefix}provider,
    ${prefix}result_image_url AS "resultImageUrl",
    ${prefix}is_final AS "isFinal",
    ${prefix}error_message AS "errorMessage",
    ${prefix}request_payload AS "requestPayload",
    ${prefix}created_at AS "createdAt",
    ${prefix}updated_at AS "updatedAt",
    ${prefix}started_at AS "startedAt",
    ${prefix}completed_at AS "completedAt"
  `;
}

async function getGenerationTasks(productId, client = pool) {
  const result = await client.query(
    `SELECT ${generationTaskSelectFields()}
     FROM image_generation_tasks
     WHERE product_id = $1
     ORDER BY created_at DESC, id DESC`,
    [productId]
  );
  return result.rows;
}

async function startGenerationTask(id, provider = "mock") {
  if (activeGenerationTaskRuns.has(String(id))) {
    return getGenerationTaskById(id);
  }

  const task = await markGenerationTaskStarted(id, provider);
  if (!task) throw new Error("Task not found");
  if (task.status !== "generating") return task;

  activeGenerationTaskRuns.add(String(id));
  setImmediate(() => {
    runGenerationTask(id, provider, { assumeStarted: true })
      .catch((error) => {
        console.error(`Image generation task ${id} failed:`, error);
      })
      .finally(() => {
        activeGenerationTaskRuns.delete(String(id));
      });
  });

  return task;
}

async function getGenerationTaskById(id, client = pool) {
  const result = await client.query(
    `SELECT ${generationTaskSelectFields()}
     FROM image_generation_tasks
     WHERE id = $1`,
    [id]
  );
  return result.rows[0] || null;
}

async function markGenerationTaskStarted(id, provider) {
  const updated = await pool.query(
    `UPDATE image_generation_tasks
     SET status = 'generating',
       provider = $2,
       error_message = '',
       started_at = NOW(),
       completed_at = NULL,
       updated_at = NOW()
     WHERE id = $1 AND status IN ('pending', 'failed')
     RETURNING ${generationTaskSelectFields()}`,
    [id, provider]
  );
  if (updated.rows[0]) return updated.rows[0];
  return getGenerationTaskById(id);
}

async function runGenerationTask(id, provider = "mock", options = {}) {
  const client = await pool.connect();
  let shouldMarkFailed = false;
  try {
    await client.query("BEGIN");
    const locked = await client.query(
      `SELECT ${generationTaskSelectFields()}
       FROM image_generation_tasks
       WHERE id = $1
       FOR UPDATE`,
      [id]
    );
    const task = locked.rows[0];
    if (!task) throw new Error("Task not found");
    const canStart = ["pending", "failed"].includes(task.status);
    const wasStartedByRequest = options.assumeStarted && task.status === "generating";
    if (!canStart && !wasStartedByRequest) {
      throw new Error(`任务当前状态为 ${task.status}，不能执行`);
    }
    shouldMarkFailed = true;

    if (canStart) {
      await client.query(
        `UPDATE image_generation_tasks
         SET status = 'generating',
           provider = $2,
           error_message = '',
           started_at = NOW(),
           completed_at = NULL,
           updated_at = NOW()
         WHERE id = $1`,
        [id, provider]
      );
    }

    const result = await executeImageGenerationTask(task, provider);
    const resultImageUrl = await applyWatermarkToGeneratedImage(result.resultImageUrl, task).catch((error) => {
      console.error(`Image generation task ${id} watermark failed:`, error);
      return result.resultImageUrl;
    });
    const updated = await client.query(
      `UPDATE image_generation_tasks
       SET status = 'succeeded',
         provider = $2,
         result_image_url = $3,
         error_message = '',
         request_payload = COALESCE(request_payload, '{}'::jsonb) || $4::jsonb,
         completed_at = NOW(),
         updated_at = NOW()
       WHERE id = $1
       RETURNING ${generationTaskSelectFields()}`,
      [
        id,
        provider,
        resultImageUrl,
        JSON.stringify({
          providerResponse: result.raw || null,
          executedProvider: provider,
          originalResultImageUrl: result.resultImageUrl,
          watermarkedResultImageUrl: resultImageUrl
        })
      ]
    );

    await client.query("COMMIT");
    return updated.rows[0];
  } catch (error) {
    await client.query("ROLLBACK").catch(() => {});
    if (shouldMarkFailed) {
      await pool.query(
        `UPDATE image_generation_tasks
         SET status = 'failed',
           error_message = $2,
           completed_at = NOW(),
           updated_at = NOW()
         WHERE id = $1`,
        [id, error.message || "任务执行失败"]
      ).catch(() => {});
    }
    throw error;
  } finally {
    client.release();
  }
}

async function executeImageGenerationTask(task, provider) {
  if (provider === "mock") {
    return {
      resultImageUrl: task.sourceImageUrl
    };
  }

  if (provider === "chatgpt2api") {
    return executeChatgpt2apiImageTask(task);
  }

  if (provider === "sub2api") {
    return executeSub2apiImageTask(task);
  }

  throw new Error(`暂未配置 ${provider} 生图执行器`);
}

async function executeSub2apiImageTask(task) {
  const config = imageProviderConfig.sub2api;
  if (!config.apiKey) {
    throw new Error("未配置 SUB2API_KEY");
  }
  const endpoint = `${config.baseUrl.replace(/\/$/, "")}/v1/images/edits`;
  const image = await readGeneratedImage(task.sourceImageUrl);
  if (!image.mimeType.startsWith("image/")) {
    throw new Error(`参考图不是图片类型：${image.mimeType}`);
  }

  const formData = new FormData();
  formData.append(
    "image",
    new Blob([image.buffer], { type: image.mimeType }),
    `source.${image.extension || "jpg"}`
  );
  formData.append("prompt", task.promptText || "");
  formData.append("model", config.imageModel);
  formData.append("n", "1");
  formData.append("size", config.imageSize);

  const response = await fetchWithTimeout(
    endpoint,
    {
      method: "POST",
      headers: {
        Accept: "application/json, text/plain, */*",
        Authorization: `Bearer ${config.apiKey}`
      },
      body: formData
    },
    config.timeoutMs
  );
  const data = await response.json().catch(async () => ({ raw: await response.text().catch(() => "") }));

  if (!response.ok) {
    throw new Error(extractProviderError(data) || `sub2api HTTP ${response.status}`);
  }

  const resultImageUrl = extractImageUrlFromProviderResponse(data);
  if (!resultImageUrl) {
    throw new Error("sub2api 未返回图片 URL");
  }

  return {
    resultImageUrl,
    raw: data
  };
}

async function executeChatgpt2apiImageTask(task) {
  const config = imageProviderConfig.chatgpt2api;
  const mode = task.requestPayload?.mode === "generate" ? "generate" : "edit";
  const endpointPath = mode === "generate" ? "generations" : "edits";
  const endpoint = `${chatgpt2apiRootUrl(config)}/api/image-tasks/${endpointPath}`;
  const clientTaskId = `1688-${task.id}-${Date.now()}`;
  const payload = {
    client_task_id: clientTaskId,
    model: config.imageModel,
    prompt: task.promptText,
    size: "3:4"
  };
  if (mode === "edit") {
    const sourceImageUrls = Array.isArray(task.requestPayload?.sourceImageUrls)
      ? task.requestPayload.sourceImageUrls.map((url) => String(url || "").trim()).filter(Boolean)
      : [];
    if (!sourceImageUrls.length && task.sourceImageUrl) sourceImageUrls.push(task.sourceImageUrl);
    payload.images = sourceImageUrls.map((url) => ({ image_url: url }));
  }

  const response = await fetchWithTimeout(endpoint, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${config.apiKey}`
    },
    body: JSON.stringify(payload)
  }, config.timeoutMs);
  const data = await response.json().catch(async () => ({ raw: await response.text().catch(() => "") }));

  if (!response.ok) {
    throw new Error(extractProviderError(data) || `chatgpt2api HTTP ${response.status}`);
  }

  const taskResult = await pollChatgpt2apiImageTask(clientTaskId, config);
  const resultImageUrl = extractImageUrlFromProviderResponse(taskResult);
  if (!resultImageUrl) {
    throw new Error("chatgpt2api 未返回图片 URL");
  }

  return {
    resultImageUrl,
    raw: {
      submittedTask: data,
      finalTask: taskResult
    }
  };
}

async function pollChatgpt2apiImageTask(clientTaskId, config) {
  const startedAt = Date.now();
  const pollIntervalMs = 2000;
  const endpoint = `${chatgpt2apiRootUrl(config)}/api/image-tasks?ids=${encodeURIComponent(clientTaskId)}`;

  while (Date.now() - startedAt < config.timeoutMs) {
    await sleep(pollIntervalMs);
    const response = await fetchWithTimeout(endpoint, {
      headers: {
        Authorization: `Bearer ${config.apiKey}`
      }
    }, Math.min(30000, config.timeoutMs));
    const data = await response.json().catch(async () => ({ raw: await response.text().catch(() => "") }));
    if (!response.ok) {
      throw new Error(extractProviderError(data) || `chatgpt2api 任务轮询 HTTP ${response.status}`);
    }

    const task = Array.isArray(data.items) ? data.items.find((item) => item.id === clientTaskId) : null;
    if (!task) continue;
    if (task.status === "success") return task;
    if (task.status === "error") {
      throw new Error(task.error || "chatgpt2api 图片任务失败");
    }
  }

  throw new Error(`chatgpt2api 图片任务超时，已等待 ${Math.round(config.timeoutMs / 1000)} 秒`);
}

function chatgpt2apiRootUrl(config) {
  return config.baseUrl.replace(/\/$/, "").replace(/\/v1$/, "");
}

async function executeChatgpt2apiText(prompt) {
  const config = imageProviderConfig.chatgpt2api;
  const endpoint = `${config.baseUrl.replace(/\/$/, "")}/chat/completions`;
  const response = await fetchWithTimeout(endpoint, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${config.apiKey}`
    },
    body: JSON.stringify({
      model: config.textModel,
      messages: [
        {
          role: "user",
          content: prompt
        }
      ],
      stream: false
    })
  }, config.timeoutMs);
  const data = await response.json().catch(async () => ({ raw: await response.text().catch(() => "") }));

  if (!response.ok) {
    throw new Error(extractProviderError(data) || `chatgpt2api HTTP ${response.status}`);
  }

  const text = extractTextFromChatResponse(data);
  if (!text) throw new Error("chatgpt2api 未返回文本内容");
  return text.trim();
}

function buildCollectedProductInfo({ product, skus, attributes, workspace }) {
  const selectedSku =
    skus.find((sku) => String(sku.sourceSkuId || sku.skuName || "") === String(workspace.selectedSkuId || "")) ||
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
  const attrText = attributes.map((item) => `${item.name}: ${item.value}`).join("\n");
  return `商品标题：${product.title || ""}
店铺：${product.shopName || ""}
地区：${product.shopLocation || ""}
价格：${product.displayPrice || ""}
起批量：${product.minOrderQuantity || ""}
销量：${product.soldCountText || ""}
复购率：${product.repurchaseRateText || ""}
选中 SKU：${selectedSku.skuName || selectedSku.sourceSkuId || ""}
使用场景：${workspace.usageScene || ""}
目标人群：${workspace.targetAudience || ""}
Ozon 类目：${workspace.ozonCategory || ""}

SKU 信息：
${skuText}

商品属性：
${attrText}`;
}

function buildConfirmedFactsText(factFields) {
  const fields = Array.isArray(factFields) ? factFields : [];
  return fields
    .filter((field) => ["confirmed", "edited"].includes(field.status))
    .filter((field) => String(field.value || "").trim())
    .map((field) => `${field.label || field.key}：${String(field.value || "").trim()}`)
    .join("\n");
}

async function buildAiTemplatePrompt(type, { product, workspace, collectedProductInfo = "" }) {
  const result = await pool.query("SELECT content FROM prompt_templates WHERE template_key = $1", [type]);
  const template = result.rows[0];
  if (!template) throw new Error(`Prompt template not found: ${type}`);

  const values = {
    product_title_cn: product.title || "",
    ozon_category: workspace.ozonCategory || "",
    ozon_category_requirements: workspace.ozonCategoryRequirements || "",
    ozon_examples: workspace.ozonExamples || "",
    ozon_bad_examples: workspace.ozonBadExamples || "",
    usage_scene: workspace.usageScene || "",
    target_audience: workspace.targetAudience || "",
    product_facts: buildConfirmedFactsText(workspace.factFields) || "",
    generated_title: workspace.generatedTitle || "",
    generated_description: workspace.generatedDescription || "",
    collected_product_info: collectedProductInfo,
    image_note: ""
  };

  return renderPromptTemplate(template.content, values);
}

function renderPromptTemplate(content, values) {
  return String(content || "").replace(/\{\{\s*([a-zA-Z0-9_]+)\s*\}\}/g, (_match, key) => {
    const value = values[key];
    if (value === undefined || value === null || String(value).trim() === "") {
      return `【未填写：${key}】`;
    }
    return value;
  });
}

function extractTextFromChatResponse(data) {
  if (data?.choices?.[0]?.message?.content) return data.choices[0].message.content;
  if (data?.choices?.[0]?.text) return data.choices[0].text;
  if (data?.content) return data.content;
  if (data?.text) return data.text;
  return "";
}

async function fetchWithTimeout(url, options, timeoutMs) {
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);

  try {
    return await fetch(url, {
      ...options,
      signal: controller.signal
    });
  } catch (error) {
    if (error.name === "AbortError") {
      throw new Error(`请求超时，已等待 ${Math.round(timeoutMs / 1000)} 秒`);
    }
    throw error;
  } finally {
    clearTimeout(timer);
  }
}

async function readGeneratedImage(imageUrl) {
  const url = String(imageUrl || "");
  if (url.startsWith("/")) {
    const relativePath = decodeURIComponent(url.split("?")[0].replace(/^\/+/, ""));
    const filePath = path.resolve(publicDir, relativePath);
    if (!filePath.startsWith(publicDir + path.sep)) throw new Error("本地图片路径无效");
    const buffer = await fs.readFile(filePath);
    const extension = extensionFromUrl(filePath);
    return {
      buffer,
      mimeType: mimeTypeFromExtension(extension) || "application/octet-stream",
      extension
    };
  }

  if (url.startsWith("data:")) {
    const match = url.match(/^data:([^;,]+)?(;base64)?,(.*)$/);
    if (!match) throw new Error("图片 data URL 格式无效");
    const mimeType = match[1] || "image/png";
    const raw = match[3] || "";
    const buffer = match[2] ? Buffer.from(raw, "base64") : Buffer.from(decodeURIComponent(raw));
    return { buffer, mimeType, extension: extensionFromMimeType(mimeType) };
  }

  const response = await fetchWithTimeout(url, {}, 30000);
  if (!response.ok) throw new Error(`图片下载失败：HTTP ${response.status}`);
  const contentType = response.headers.get("content-type") || "application/octet-stream";
  const buffer = Buffer.from(await response.arrayBuffer());
  return {
    buffer,
    mimeType: contentType,
    extension: extensionFromMimeType(contentType) || extensionFromUrl(url)
  };
}

async function applyWatermarkToGeneratedImage(imageUrl, task) {
  if (!watermarkConfig.enabled) return imageUrl;
  if (!imageUrl) return imageUrl;

  const source = await readGeneratedImage(imageUrl);
  if (!source.mimeType.startsWith("image/")) return imageUrl;

  const base = sharp(source.buffer, { failOn: "none" });
  const metadata = await base.metadata();
  const width = Number(metadata.width || 0);
  const height = Number(metadata.height || 0);
  if (!width || !height) return imageUrl;

  const scale = Number.isFinite(watermarkConfig.scale) && watermarkConfig.scale > 0 ? watermarkConfig.scale : 0.18;
  const marginRatio =
    Number.isFinite(watermarkConfig.marginRatio) && watermarkConfig.marginRatio >= 0
      ? watermarkConfig.marginRatio
      : 0.025;
  const watermarkWidth = Math.max(32, Math.round(width * scale));
  const margin = Math.max(8, Math.round(width * marginRatio));
  const watermark = await sharp(watermarkConfig.imagePath, { failOn: "none" })
    .resize({ width: watermarkWidth, withoutEnlargement: true })
    .png()
    .toBuffer();
  const watermarkMeta = await sharp(watermark).metadata();
  const left = Math.max(0, width - Number(watermarkMeta.width || watermarkWidth) - margin);
  const top = Math.max(0, height - Number(watermarkMeta.height || 0) - margin);

  const outputBuffer = await base
    .rotate()
    .composite([{ input: watermark, left, top, blend: "over" }])
    .png({ compressionLevel: 9 })
    .toBuffer();

  await fs.mkdir(watermarkConfig.outputDir, { recursive: true });
  const filename = buildWatermarkedImageFilename(task);
  const outputPath = path.join(watermarkConfig.outputDir, filename);
  await fs.writeFile(outputPath, outputBuffer);
  return `${watermarkConfig.publicPath.replace(/\/$/, "")}/${filename}`;
}

function buildWatermarkedImageFilename(task) {
  const productId = task.sourceProductId || task.productId || "product";
  const role = String(task.imageRole || "image").replace(/[^a-zA-Z0-9_-]+/g, "-");
  const fingerprint = crypto
    .createHash("sha1")
    .update(`${task.id}-${task.promptText || ""}-${Date.now()}`)
    .digest("hex")
    .slice(0, 10);
  return `ozon-${productId}-${role}-task-${task.id}-${fingerprint}.png`;
}

function buildGeneratedImageFilename(task, extension) {
  const role = task.imageRole === "main" ? "main" : "secondary";
  const productId = task.sourceProductId || "product";
  return `ozon-${productId}-${role}-task-${task.id}.${extension || "png"}`;
}

function extensionFromMimeType(mimeType) {
  const normalized = String(mimeType || "").split(";")[0].trim().toLowerCase();
  return (
    {
      "image/jpeg": "jpg",
      "image/jpg": "jpg",
      "image/png": "png",
      "image/webp": "webp",
      "image/gif": "gif"
    }[normalized] || ""
  );
}

function extensionFromUrl(url) {
  const cleanUrl = String(url || "").split("?")[0].split("#")[0];
  const match = cleanUrl.match(/\.([a-zA-Z0-9]{2,5})$/);
  return match ? match[1].toLowerCase().replace("jpeg", "jpg") : "png";
}

function mimeTypeFromExtension(extension) {
  return (
    {
      jpg: "image/jpeg",
      jpeg: "image/jpeg",
      png: "image/png",
      webp: "image/webp",
      gif: "image/gif"
    }[String(extension || "").toLowerCase()] || ""
  );
}

async function translateWithBaidu(text, options = {}) {
  const q = String(text || "").trim();
  if (!q) throw new Error("商品标题为空，无法翻译");
  if (!baiduTranslateConfig.appId || !baiduTranslateConfig.secret) {
    throw new Error("未配置百度翻译 APPID/密钥");
  }
  const from = options.from || "zh";
  const to = options.to || "ru";

  const salt = `${Date.now()}${Math.random().toString(16).slice(2, 8)}`;
  const sign = crypto
    .createHash("md5")
    .update(`${baiduTranslateConfig.appId}${q}${salt}${baiduTranslateConfig.secret}`, "utf8")
    .digest("hex");
  const body = new URLSearchParams({
    q,
    from,
    to,
    appid: baiduTranslateConfig.appId,
    salt,
    sign
  });

  const response = await fetchWithTimeout(
    "https://fanyi-api.baidu.com/api/trans/vip/translate",
    {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body
    },
    baiduTranslateConfig.timeoutMs
  );
  const data = await response.json().catch(() => ({}));

  if (!response.ok) {
    throw new Error(`百度翻译请求失败：HTTP ${response.status}`);
  }
  if (data.error_code) {
    throw new Error(`百度翻译失败：${data.error_code} ${data.error_msg || ""}`.trim());
  }

  const translatedText = (data.trans_result || [])
    .map((item) => item.dst)
    .filter(Boolean)
    .join("\n")
    .trim();
  if (!translatedText) throw new Error("百度翻译未返回译文");
  return translatedText;
}

function extractImageUrlFromProviderResponse(data) {
  if (Array.isArray(data?.data) && data.data[0]?.url) return data.data[0].url;
  if (Array.isArray(data?.data) && data.data[0]?.b64_json) return `data:image/png;base64,${data.data[0].b64_json}`;
  if (data?.url) return data.url;
  if (data?.image_url) return data.image_url;
  if (data?.result?.url) return data.result.url;
  return "";
}

function extractProviderError(data) {
  if (!data) return "";
  if (typeof data.error === "string") return data.error;
  if (data.error?.message) return data.error.message;
  if (data.message) return data.message;
  if (data.raw) return data.raw;
  return "";
}

function defaultWorkspace() {
  return {
    selectedSkuId: "",
    ozonCategoryId: "",
    translatedTitleRu: "",
    ozonCategory: "",
    ozonCategoryRequirements: "",
    ozonExamples: "",
    ozonBadExamples: "",
    usageScene: "",
    targetAudience: "",
    productFacts: "",
    factFields: [],
    extraDetails: "",
    generatedTitle: "",
    generatedDescription: ""
  };
}

function normalizeProduct(body) {
  if (!body || typeof body !== "object") {
    throw new Error("Request body must be a product object");
  }

  const platformProductId = String(body.platformProductId || body.offerId || "").trim();
  if (!platformProductId) throw new Error("Missing platformProductId");
  if (!body.title) throw new Error("Missing title");

  const product = {
    ...body,
    source: body.source || "1688",
    platformProductId
  };
  product.attributes = product.attributes || {};
  product.skus = Array.isArray(product.skus) ? product.skus : [];

  if (!product.skus.length) {
    const fallbackSkus = buildFallbackSkusFromAttributes(product);
    if (fallbackSkus.length) {
      product.skus = fallbackSkus;
      product.raw = product.raw || {};
      product.raw.parseWarnings = Array.from(
        new Set([...(product.raw.parseWarnings || []), "后端已根据商品属性生成兜底 SKU"])
      );
      product.quality = product.quality || {};
      product.quality.hasSkus = true;
      product.quality.warnings = (product.quality.warnings || []).filter((warning) => warning !== "未解析到 SKU");
    }
  }

  return product;
}

function buildFallbackSkusFromAttributes(product) {
  const attributes = product.attributes || {};
  const price = nullableNumber(product.price?.min) ?? nullableNumber(product.price?.max);
  const candidates = [
    ["颜色", attributes["颜色"]],
    ["规格", attributes["规格"]],
    ["尺寸", attributes["尺寸"]],
    ["款式", attributes["款式"]],
    ["型号", attributes["型号"]]
  ];
  const rows = [];

  candidates.forEach(([label, value]) => {
    splitSkuAttributeValues(value).forEach((name) => {
      if (rows.some((row) => row.skuName === name)) return;
      rows.push({
        skuId: `attr_sku_${rows.length + 1}`,
        skuName: name,
        attributes: { [label]: name },
        price,
        stock: undefined,
        imageUrl: "",
        weightGram: undefined,
        lengthCm: undefined,
        widthCm: undefined,
        heightCm: undefined,
        volumeCm3: undefined
      });
    });
  });

  return rows;
}

function splitSkuAttributeValues(value) {
  return String(value || "")
    .split(/[,，;；、]/)
    .map((item) => item.trim().replace(/\s+/g, " "))
    .filter((item) => item && item.length <= 120)
    .filter((item) => !/^(--|无|否|是|其他|见详情|不可以)$/i.test(item));
}

async function upsertProduct(client, product) {
  const result = await client.query(
    `INSERT INTO products (
      source,
      source_product_id,
      source_url,
      canonical_url,
      title_cn,
      shop_name,
      shop_login_id,
      shop_company_name,
      shop_location,
      shop_years,
      price_min,
      price_max,
      display_price,
      currency,
      min_order_quantity,
      sold_count_text,
      repurchase_rate_text,
      raw_json
    )
    VALUES (
      $1, $2, $3, $4, $5, $6, $7, $8,
      $9, $10, $11, $12, $13, $14, $15, $16, $17, $18
    )
    ON CONFLICT (source, source_product_id)
    DO UPDATE SET
      source_url = EXCLUDED.source_url,
      canonical_url = EXCLUDED.canonical_url,
      title_cn = EXCLUDED.title_cn,
      shop_name = EXCLUDED.shop_name,
      shop_login_id = EXCLUDED.shop_login_id,
      shop_company_name = EXCLUDED.shop_company_name,
      shop_location = EXCLUDED.shop_location,
      shop_years = EXCLUDED.shop_years,
      price_min = EXCLUDED.price_min,
      price_max = EXCLUDED.price_max,
      display_price = EXCLUDED.display_price,
      currency = EXCLUDED.currency,
      min_order_quantity = EXCLUDED.min_order_quantity,
      sold_count_text = EXCLUDED.sold_count_text,
      repurchase_rate_text = EXCLUDED.repurchase_rate_text,
      raw_json = EXCLUDED.raw_json,
      updated_at = NOW()
    RETURNING id`,
    [
      product.source,
      product.platformProductId,
      product.url || "",
      product.canonicalUrl || "",
      product.title || "",
      product.shop?.name || "",
      product.shop?.loginId || "",
      product.shop?.companyName || "",
      product.shop?.location || "",
      product.shop?.years || "",
      nullableNumber(product.price?.min),
      nullableNumber(product.price?.max),
      product.price?.displayPrice || "",
      product.price?.currency || "CNY",
      nullableInteger(product.trade?.minOrderQuantity),
      product.trade?.soldCountText || "",
      product.trade?.repurchaseRateText || "",
      product
    ]
  );
  return result.rows[0].id;
}

async function insertImages(client, productId, images) {
  const rows = [];
  pushImageRows(rows, "main", images?.main || []);
  pushImageRows(rows, "detail", images?.detail || []);
  pushImageRows(
    rows,
    "sku",
    (images?.sku || []).map((item) => ({ url: item.imageUrl, skuValue: item.skuValue }))
  );
  pushImageRows(rows, "raw", images?.raw || images?.all || []);

  for (const row of rows) {
    await client.query(
      `INSERT INTO product_images (product_id, image_url, image_type, sku_value, sort_order)
       VALUES ($1, $2, $3, $4, $5)`,
      [productId, row.url, row.type, row.skuValue || "", row.sortOrder]
    );
  }
}

function pushImageRows(rows, type, values) {
  values.forEach((value, index) => {
    const url = typeof value === "string" ? value : value?.url;
    if (!url) return;
    rows.push({
      type,
      url,
      skuValue: typeof value === "object" ? value.skuValue : "",
      sortOrder: index
    });
  });
}

async function insertSkus(client, productId, skus = []) {
  for (const sku of skus) {
    await client.query(
      `INSERT INTO product_skus (
        product_id, source_sku_id, sku_name, attributes, price, stock, image_url,
        weight_gram, length_cm, width_cm, height_cm, volume_cm3
      )
      VALUES ($1, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11, $12)`,
      [
        productId,
        sku.skuId ? String(sku.skuId) : "",
        sku.skuName || "",
        sku.attributes || {},
        nullableNumber(sku.price),
        nullableInteger(sku.stock),
        sku.imageUrl || "",
        nullableInteger(sku.weightGram),
        nullableNumber(sku.lengthCm),
        nullableNumber(sku.widthCm),
        nullableNumber(sku.heightCm),
        nullableNumber(sku.volumeCm3)
      ]
    );
  }
}

async function insertAttributes(client, productId, attributes = {}) {
  for (const [name, value] of Object.entries(attributes)) {
    await client.query(
      `INSERT INTO product_attributes (product_id, attr_name, attr_value)
       VALUES ($1, $2, $3)`,
      [productId, name, String(value)]
    );
  }
}

function nullableNumber(value) {
  if (value === undefined || value === null || value === "") return null;
  const number = Number(value);
  return Number.isFinite(number) ? number : null;
}

function nullableInteger(value) {
  const number = nullableNumber(value);
  return number === null ? null : Math.trunc(number);
}

function clampNumber(value, min, max, fallback) {
  const number = Number(value);
  if (!Number.isFinite(number)) return fallback;
  return Math.max(min, Math.min(max, Math.trunc(number)));
}

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}
