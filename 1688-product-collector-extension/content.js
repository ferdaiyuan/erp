(() => {
  if (window.__COLLECT_1688_PRODUCT_CONTENT_READY__) return;

  const COLLECTOR_VERSION = "2026-05-25-sku-v4";
  const CONTENT_INSTANCE_ID = `${chrome.runtime.id}:${Date.now()}:${Math.random()
    .toString(16)
    .slice(2)}`;
  window.__COLLECT_1688_PRODUCT_CONTENT_READY__ = CONTENT_INSTANCE_ID;
  let currentCollectedProduct = null;

  createInPageControls();

  chrome.runtime.onMessage.addListener((message, _sender, sendResponse) => {
    if (message.type === "PING_1688_COLLECTOR") {
      sendResponse({ ok: true, instanceId: CONTENT_INSTANCE_ID, url: location.href });
      return false;
    }

    if (message.type === "COLLECT_1688_DEBUG") {
      collectDebugPackage()
        .then((data) => sendResponse({ ok: true, data }))
        .catch((error) => sendResponse({ ok: false, error: error.message, stack: error.stack }));
      return true;
    }

    if (message.type !== "COLLECT_1688_PRODUCT") return false;

    collect1688Product()
      .then((data) => sendResponse({ ok: true, success: true, data }))
      .catch((error) =>
        sendResponse({
          ok: false,
          success: false,
          error: error.message,
          stack: error.stack
        })
      );

    return true;
  });

  function createInPageControls() {
    if (document.getElementById("collect-1688-inline-panel")) return;

    const panel = document.createElement("div");
    panel.id = "collect-1688-inline-panel";
    panel.innerHTML = `
      <style>
        #collect-1688-inline-panel {
          position: fixed;
          top: 96px;
          right: 18px;
          z-index: 2147483647;
          width: 174px;
          padding: 10px;
          border: 1px solid rgba(15, 23, 42, 0.1);
          border-radius: 16px;
          background: rgba(255, 255, 255, 0.94);
          box-shadow: 0 18px 45px rgba(15, 23, 42, 0.16);
          backdrop-filter: blur(14px);
          font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Microsoft YaHei", sans-serif;
          color: #111827;
        }
        #collect-1688-inline-panel .collect-1688-title {
          margin: 0 0 8px;
          color: #5b6472;
          font-size: 12px;
          line-height: 1.35;
          text-align: center;
        }
        #collect-1688-inline-panel button {
          display: flex;
          align-items: center;
          justify-content: center;
          width: 100%;
          height: 46px;
          margin: 0 0 8px;
          border: 1px solid #d8e0ea;
          border-radius: 12px;
          background: #fff;
          color: #111827;
          cursor: pointer;
          font-size: 15px;
          font-weight: 700;
          letter-spacing: 0;
          box-sizing: border-box;
        }
        #collect-1688-inline-panel button:last-of-type {
          margin-bottom: 0;
        }
        #collect-1688-inline-panel button.primary {
          border-color: #1267e8;
          background: #1267e8;
          color: #fff;
        }
        #collect-1688-inline-panel button:disabled {
          cursor: not-allowed;
          opacity: 0.58;
        }
        #collect-1688-inline-panel .collect-1688-status {
          margin-top: 8px;
          min-height: 32px;
          color: #5b6472;
          font-size: 12px;
          line-height: 1.35;
          text-align: center;
          word-break: break-word;
        }
        #collect-1688-inline-panel .collect-1688-status.error {
          color: #b42318;
        }
        #collect-1688-inline-panel .collect-1688-status.ok {
          color: #087443;
        }
        @media (max-width: 900px) {
          #collect-1688-inline-panel {
            top: auto;
            right: 12px;
            bottom: 18px;
            width: 160px;
          }
        }
      </style>
      <p class="collect-1688-title">1688 商品采集</p>
      <button class="primary" type="button" data-action="collect">采集商品</button>
      <button type="button" data-action="save" disabled>保存到数据库</button>
      <div class="collect-1688-status">等待操作</div>
    `;

    const collectButton = panel.querySelector('[data-action="collect"]');
    const saveButton = panel.querySelector('[data-action="save"]');
    const status = panel.querySelector(".collect-1688-status");

    collectButton.addEventListener("click", async () => {
      collectButton.disabled = true;
      saveButton.disabled = true;
      setInlineStatus(status, "正在采集...");
      try {
        currentCollectedProduct = await collect1688Product();
        saveButton.disabled = false;
        const imageCount = currentCollectedProduct.images?.raw?.length || 0;
        const skuCount = currentCollectedProduct.skus?.length || 0;
        setInlineStatus(status, `采集完成：${imageCount} 图 / ${skuCount} SKU · ${COLLECTOR_VERSION}`, "ok");
      } catch (error) {
        if (isExtensionContextInvalidated(error)) {
          setInlineStatus(status, "插件已更新，请刷新页面", "error");
        } else {
          setInlineStatus(status, `采集失败：${error.message}`, "error");
        }
      } finally {
        collectButton.disabled = false;
      }
    });

    saveButton.addEventListener("click", async () => {
      if (!currentCollectedProduct) {
        setInlineStatus(status, "请先采集商品", "error");
        return;
      }

      saveButton.disabled = true;
      setInlineStatus(status, "正在保存...");
      try {
        const response = await chrome.runtime.sendMessage({
          type: "SAVE_1688_PRODUCT",
          payload: currentCollectedProduct
        });
        if (!response?.ok) throw new Error(response?.error || "保存失败");
        setInlineStatus(status, `已保存：ID ${response.productId}`, "ok");
      } catch (error) {
        saveButton.disabled = false;
        if (isExtensionContextInvalidated(error)) {
          setInlineStatus(status, "插件已更新，请刷新页面", "error");
        } else {
          setInlineStatus(status, `保存失败：${error.message}`, "error");
        }
      }
    });

    document.documentElement.appendChild(panel);
  }

  function setInlineStatus(element, message, type = "") {
    element.textContent = message;
    element.classList.toggle("error", type === "error");
    element.classList.toggle("ok", type === "ok");
  }

  async function collect1688Product() {
    const warnings = [];
    const context = await readPageContext({
      waitMs: 3500,
      requireAny: ["gallery", "description"]
    }).catch((error) => {
      warnings.push(`读取 window.context 失败：${error.message}`);
      return null;
    });
    const data = context?.result?.data || {};
    const bodyText = document.body?.innerText || "";

    const basic = parseBasicInfo(data, bodyText);
    const packageInfo = parseProductPackInfo(data);
    const gallery = parseGallery(data);
    const description = await parseDescription(data, warnings);
    const domDetailImages = scanDomDetailImages();
    const skuImages = deriveSkuImages(gallery, packageInfo);
    const domSkuRows = parseSkuRowsFromDom();
    const domSkuImages = parseSkuImagesFromDom();
    const finalSkuImages = skuImages.length
      ? skuImages
      : domSkuImages.length
        ? domSkuImages
        : domSkuRows.map((row) => ({ skuValue: row.name, imageUrl: row.imageUrl }));
    // 去重 SKU 图片，避免重复的 SKU
    const uniqueSkuImages = dedupeSkuImagesByName(finalSkuImages);
    const attributes = parseAttributes(data, bodyText);
    const skus = parseSkuList(packageInfo, uniqueSkuImages, bodyText, attributes, domSkuRows, basic.title);
    const detailCandidates = dedupe([
      ...gallery.detail,
      ...description.imageUrls,
      ...domDetailImages
    ]).filter(isProductImage);
    const detailImages = detailCandidates.length
      ? detailCandidates
      : inferDetailImagesFromRaw(gallery.raw, gallery.main, skuImages);
    const rawImages = dedupe([
      ...gallery.raw,
      ...gallery.main,
      ...detailImages,
      ...finalSkuImages.map((item) => item.imageUrl)
    ]).filter(isProductImage);

    buildWarning(basic.title, "未解析到商品标题", warnings);
    buildWarning(gallery.main.length > 0, "未解析到商品主图", warnings);
    buildWarning(skus.length > 0, "未解析到 SKU", warnings);
    buildWarning(Object.keys(attributes).length > 0, "未解析到商品属性", warnings);
    buildWarning(detailImages.length > 0, "未解析到详情图", warnings);
    if (!finalSkuImages.length) warnings.push("SKU 暂未绑定图片，已保留 SKU 文本和包装信息");

    const product = {
      source: "1688",
      platformProductId: basic.offerId,
      url: location.href,
      canonicalUrl: basic.offerId ? `https://detail.1688.com/offer/${basic.offerId}.html` : location.href,
      title: basic.title,
      shop: {
        name: basic.shopName,
        loginId: basic.offerLoginId || "",
        companyName: basic.shopName,
        location: basic.location,
        years: basic.shopYears
      },
      price: {
        currency: "CNY",
        min: basic.priceNumber,
        max: basic.priceNumber,
        displayPrice: basic.priceText,
        ladderPrices: []
      },
      trade: {
        minOrderQuantity: basic.minOrderQuantity,
        soldCountText: basic.soldCountText,
        repurchaseRateText: basic.repurchaseRateText
      },
      images: {
        main: gallery.main,
        detail: detailImages,
        sku: finalSkuImages,
        raw: rawImages,
        all: rawImages
      },
      skus,
      attributes,
      packageInfo,
      description: {
        detailUrl: description.detailUrl,
        html: "",
        htmlLength: description.htmlLength || 0,
        imageUrls: description.imageUrls
      },
      quality: {
        hasTitle: Boolean(basic.title),
        hasMainImages: gallery.main.length > 0,
        hasSkus: skus.length > 0,
        hasAttributes: Object.keys(attributes).length > 0,
        hasDetailImages: detailImages.length > 0,
        warnings
      },
      raw: {
        collectorVersion: COLLECTOR_VERSION,
        contextKeys: Object.keys(data),
        parseWarnings: warnings,
        debugModules: debugContextModules(data),
        extractedAt: new Date().toISOString()
      }
    };

    return product;
  }

  async function collectDebugPackage() {
    const context = await readPageContext({
      waitMs: 3500,
      requireAny: ["gallery", "description"]
    }).catch((error) => ({ __readError: error.message }));
    const data = context?.result?.data || {};
    const attributeContainers = Array.from(document.querySelectorAll("div, section"))
      .filter((el) => el.innerText?.includes("商品属性") && el.innerText?.includes("包装信息"))
      .slice(0, 3)
      .map((el) => trimLong(el.outerHTML, 6000));
    const galleryContainers = Array.from(document.querySelectorAll("div, section"))
      .filter((el) => el.innerText?.includes("商品评价") || el.innerHTML?.includes("mainImage"))
      .slice(0, 5)
      .map((el) => trimLong(el.outerHTML, 6000));
    const images = Array.from(document.images)
      .map((img) => ({
        src: img.src,
        dataSrc: img.getAttribute("data-src"),
        dataOriginal: img.getAttribute("data-original"),
        className: String(img.className || ""),
        width: img.naturalWidth,
        height: img.naturalHeight
      }))
      .filter((item) => /alicdn|cbu01/.test(item.src || item.dataSrc || item.dataOriginal || ""))
      .slice(0, 160);

    return {
      url: location.href,
      offerId: parseOfferId(location.href),
      title: document.title,
      readError: context?.__readError || "",
      context: {
        keys: Object.keys(data),
        gallery: data.gallery || null,
        description: data.description || null,
        productPackInfo: data.productPackInfo || null,
        debugModules: debugContextModules(data)
      },
      dom: {
        bodyTextPreview: trimLong(document.body?.innerText || "", 8000),
        attributeContainers,
        galleryContainers,
        images
      },
      exportedAt: new Date().toISOString()
    };
  }

  function readPageContext(options = {}) {
    return new Promise((resolve, reject) => {
      const requestId = `READ_1688_CONTEXT_${Date.now()}_${Math.random().toString(16).slice(2)}`;
      const timer = setTimeout(() => {
        window.removeEventListener("message", handleMessage);
        reject(new Error("读取 window.context 超时"));
      }, (options.waitMs || 3000) + 1200);

      function handleMessage(event) {
        if (event.source !== window) return;
        if (!event.data || event.data.requestId !== requestId) return;
        clearTimeout(timer);
        window.removeEventListener("message", handleMessage);

        if (event.data.error) reject(new Error(event.data.error));
        else resolve(event.data.payload);
      }

      window.addEventListener("message", handleMessage);

      const script = document.createElement("script");
      script.src = chrome.runtime.getURL("page-reader.js");
      script.dataset.requestId = requestId;
      script.dataset.waitMs = String(options.waitMs || 3000);
      script.dataset.requireAny = (options.requireAny || []).join(",");
      script.onload = () => script.remove();
      script.onerror = () => {
        clearTimeout(timer);
        window.removeEventListener("message", handleMessage);
        script.remove();
        reject(new Error("页面读取脚本注入失败"));
      };
      document.documentElement.appendChild(script);
    });
  }

  function parseBasicInfo(data, bodyText) {
    const offerId = parseOfferId(location.href) || String(getByPath(windowLikeGlobals(data), ["offerId"]) || "");
    const title =
      getByPath(data, ["title", "fields", "title"]) ||
      getByPath(data, ["title", "fields", "subject"]) ||
      getByPath(data, ["globalData", "fields", "subject"]) ||
      cleanTitle(document.title);
    const shopName =
      getByPath(data, ["productTitle", "fields", "shopInfo", "authCompanyName"]) ||
      getByPath(data, ["productTitle", "fields", "shopInfo", "companyName"]) ||
      getByPath(data, ["productTitle", "fields", "shopInfo", "sellerLoginId"]) ||
      getByPath(data, ["company", "fields", "companyName"]) ||
      getByPath(data, ["seller", "fields", "companyName"]) ||
      extractCompanyName(bodyText);
    const priceText = extractBestPrice(bodyText);
    const minOrderQuantity = extractMinOrderQuantity(bodyText);

    return {
      offerId,
      title,
      shopName,
      offerLoginId:
        getByPath(data, ["productTitle", "fields", "shopInfo", "sellerLoginId"]) ||
        extractFromScripts(/offerLoginId:\s*"([^"]+)"/),
      location: extractLocation(bodyText),
      shopYears: extractShopYears(bodyText),
      priceText,
      priceNumber: parseNumber(priceText),
      minOrderQuantity,
      soldCountText: extractSoldCount(bodyText),
      repurchaseRateText: extractRepurchaseRate(bodyText)
    };
  }

  function parseGallery(data) {
    const galleryModule = data?.gallery || findFirstObject(data, (value) => {
      const fields = value?.fields || value;
      return Array.isArray(fields?.mainImage) || Array.isArray(fields?.offerImgList);
    });
    const fields = galleryModule?.fields || galleryModule || {};
    const mainImage = Array.isArray(fields.mainImage) ? fields.mainImage : [];
    const offerImgList = Array.isArray(fields.offerImgList) ? fields.offerImgList : [];
    const domImages = scanDomProductImages();
    const contextMain = dedupe(mainImage.map(normalizeImageUrl).filter(isProductImage));
    const fallbackMain = contextMain.length ? [] : inferMainImagesFromDom(domImages);
    const main = contextMain.length ? contextMain : fallbackMain;
    const offerImages = dedupe(offerImgList.map(normalizeImageUrl).filter(isProductImage));

    return {
      main,
      detail: [],
      sku: [],
      offer: offerImages,
      raw: dedupe([...main, ...offerImages, ...domImages])
    };
  }

  function deriveSkuImages(gallery, packageInfo) {
    const mainSet = new Set(gallery.main || []);
    const skuCandidates = (gallery.offer || []).filter((url) => !mainSet.has(url));
    return packageInfo
      .map((item, index) => {
        const imageUrl = skuCandidates[index] || "";
        return imageUrl
          ? {
              skuValue: item.skuName || item.sku1 || String(item.skuId || ""),
              imageUrl
            }
          : null;
      })
      .filter(Boolean);
  }

  function parseProductPackInfo(data) {
    const packModule = data?.productPackInfo || findFirstObject(data, (value) =>
      Array.isArray(value?.fields?.pieceWeightScale?.pieceWeightScaleInfo)
    );
    const pieceWeightScale = packModule?.fields?.pieceWeightScale || {};
    const rows = Array.isArray(pieceWeightScale.pieceWeightScaleInfo)
      ? pieceWeightScale.pieceWeightScaleInfo
      : [];
    const columns = Array.isArray(pieceWeightScale.columnList) ? pieceWeightScale.columnList : [];
    const columnMap = Object.fromEntries(columns.map((column) => [column.name, column.label]));

    return rows.map((row) => {
      const item = {
        skuId: row.skuId || "",
        sku1: row.sku1 ? String(row.sku1) : "",
        sku2: row.sku2 ? String(row.sku2) : "",
        attributes: {}
      };

      Object.keys(row).forEach((key) => {
        if (key === "skuId") return;
        const label = columnMap[key] || key;
        const value = row[key];

        if (key === "weight") item.weightGram = Number(value) || undefined;
        else if (key === "length") item.lengthCm = Number(value) || undefined;
        else if (key === "width") item.widthCm = Number(value) || undefined;
        else if (key === "height") item.heightCm = Number(value) || undefined;
        else if (key === "volume") item.volumeCm3 = Number(value) || undefined;
        else if (key.startsWith("sku")) item.attributes[label] = String(value);
        else item[label] = value;
      });

      item.skuName = Object.values(item.attributes).filter(Boolean).join(" / ");
      return item;
    });
  }

  function parseSkuList(packageInfo, skuImages, bodyText, attributes = {}, domSkuRows = [], productTitle = "") {
    const fallbackPrice = parseNumber(extractBestPrice(bodyText));
    const fallbackStock = extractFirstStock(bodyText);

    // 如果 packageInfo 有数据，使用结构化数据
    if (packageInfo.length > 0) {
      return packageInfo.map((item) => {
        const imageUrl = findSkuImage(item, skuImages);
        return {
          skuId: item.skuId,
          skuName: item.skuName,
          attributes: item.attributes,
          price: fallbackPrice,
          stock: fallbackStock,
          imageUrl,
          weightGram: item.weightGram,
          lengthCm: item.lengthCm,
          widthCm: item.widthCm,
          heightCm: item.heightCm,
          volumeCm3: item.volumeCm3
        };
      });
    }

    // 兜底 1：从商品属性的颜色/规格生成 SKU。对单 SKU 页面，这比 DOM 扫描可靠。
    const rowsFromAttributes = parseSkuRowsFromAttributes(attributes);
    if (rowsFromAttributes.length) {
      return rowsFromAttributes.map((row, index) => ({
        skuId: `attr_sku_${index + 1}`,
        skuName: row.name,
        attributes: { [row.label]: row.name },
        price: fallbackPrice,
        stock: fallbackStock,
        imageUrl: findImageForSkuName(row.name, skuImages),
        weightGram: undefined,
        lengthCm: undefined,
        widthCm: undefined,
        heightCm: undefined,
        volumeCm3: undefined
      }));
    }

    // 兜底 2：按 SKU 行解析。1688 经常把规格、价格、库存拆在同一行的不同节点里。
    if (domSkuRows.length) {
      return domSkuRows.map((row, index) => ({
        skuId: row.skuId || `dom_sku_${index + 1}`,
        skuName: row.name,
        attributes: { [row.label || "规格"]: row.name },
        price: row.price || fallbackPrice,
        stock: row.stock || fallbackStock,
        imageUrl: row.imageUrl || findImageForSkuName(row.name, skuImages),
        weightGram: undefined,
        lengthCm: undefined,
        widthCm: undefined,
        heightCm: undefined,
        volumeCm3: undefined
      }));
    }

    // 兜底 3：从 DOM 图片节点里提取 SKU 信息。
    const skusFromImages = skuImages
      .filter((item) => item.skuValue && item.imageUrl)
      .map((item, index) => {
        const parsed = parseSkuValueText(item.skuValue);
        return {
          skuId: `sku_${index + 1}`,
          skuName: parsed.name,
          attributes: { 规格: parsed.name },
          price: parsed.price || fallbackPrice,
          stock: parsed.stock || fallbackStock,
          imageUrl: item.imageUrl,
          weightGram: undefined,
          lengthCm: undefined,
          widthCm: undefined,
          heightCm: undefined,
          volumeCm3: undefined
        };
    });
    if (skusFromImages.length) return skusFromImages;

    // 兜底 4：有些页面正文里保留了规格、价格、库存行，直接从正文行解析。
    const rowsFromText = parseSkuRowsFromBodyText(bodyText);
    if (rowsFromText.length) {
      return rowsFromText.map((row, index) => ({
        skuId: `sku_${index + 1}`,
        skuName: row.name,
        attributes: { 规格: row.name },
        price: row.price || fallbackPrice,
        stock: row.stock || fallbackStock,
        imageUrl: findImageForSkuName(row.name, skuImages),
        weightGram: undefined,
        lengthCm: undefined,
        widthCm: undefined,
        heightCm: undefined,
        volumeCm3: undefined
      }));
    }

    const singleSkuName = inferSingleSkuFallback(productTitle, attributes, bodyText);
    if (singleSkuName) {
      return [
        {
          skuId: "single_sku_1",
          skuName: singleSkuName,
          attributes: { 规格: singleSkuName },
          price: fallbackPrice,
          stock: fallbackStock,
          imageUrl: findImageForSkuName(singleSkuName, skuImages) || skuImages[0]?.imageUrl || "",
          weightGram: undefined,
          lengthCm: undefined,
          widthCm: undefined,
          heightCm: undefined,
          volumeCm3: undefined
        }
      ];
    }

    return [];
  }

  function parseSkuRowsFromAttributes(attributes = {}) {
    const candidates = [
      ["颜色", attributes["颜色"]],
      ["规格", attributes["规格"]],
      ["尺寸", attributes["尺寸"]],
      ["款式", attributes["款式"]],
      ["型号", attributes["型号"]]
    ];
    const rows = [];

    candidates.forEach(([label, value]) => {
      splitAttributeSkuValues(value).forEach((name) => {
        if (!name || isNoisySkuName(name) || rows.some((row) => row.name === name)) return;
        rows.push({ label, name });
      });
    });

    return rows;
  }

  function splitAttributeSkuValues(value) {
    return String(value || "")
      .split(/[,，;；、]/)
      .map((item) => normalizeText(item))
      .filter((item) => item && item.length <= 120)
      .filter((item) => !/^(--|无|否|是|其他|见详情|不可以)$/i.test(item));
  }

  function parseSkuValueText(text) {
    const sourceText = String(text || "");
    // 解析类似 "方形【约36*30*1.2cm】 ¥3.1 库存998221个" 或 "CT177 5.00元 18897套可售" 的文本。
    const priceMatch = sourceText.match(/[¥￥]\s*(\d+(?:\.\d+)?)/) || sourceText.match(/\b(\d+(?:\.\d+)?)\s*元/);
    const stockMatch = sourceText.match(/库存\s*(\d+)/) || sourceText.match(/(\d+)\s*(?:个|件|只|套)?\s*可售/);
    const name = sourceText
      .replace(/[¥￥]\s*\d+(?:\.\d+)?/g, "")
      .replace(/\b\d+(?:\.\d+)?\s*元/g, "")
      .replace(/库存\s*\d+个?/g, "")
      .replace(/\d+\s*(?:个|件|只|套)?\s*可售/g, "")
      .replace(/[−\-－]\s*0\s*\+/g, "")
      .trim();

    return {
      name: name || sourceText,
      price: priceMatch ? Number(priceMatch[1]) : undefined,
      stock: stockMatch ? Number(stockMatch[1]) : undefined
    };
  }

  function parseSkuRowsFromBodyText(text) {
    const normalized = String(text || "")
      .replace(/\r/g, "\n")
      .replace(/[ \t]+/g, " ")
      .replace(/\n{2,}/g, "\n");
    const rows = [];
    const patterns = [
      /(^|\n)\s*([A-Za-z]{1,12}\s*\d{1,12}|[\u4e00-\u9fa5A-Za-z0-9【】()（）+\-*/.,，。#]{2,60})\s*\n\s*(?:[¥￥]\s*)?(\d+(?:\.\d+)?)\s*元\s*\n\s*(\d+)\s*(?:个|件|只|套|张|份)?\s*可售/g,
      /(^|\n)\s*([A-Za-z]{1,12}\s*\d{1,12}|[\u4e00-\u9fa5A-Za-z0-9【】()（）+\-*/.,，。#]{2,60})\s+(?:[¥￥]\s*)?(\d+(?:\.\d+)?)\s*元\s+(\d+)\s*(?:个|件|只|套|张|份)?\s*可售/g
    ];

    patterns.forEach((pattern) => {
      let match = pattern.exec(normalized);
      while (match) {
        const name = normalizeText(match[2]);
        if (name && !isNoisySkuName(name) && !rows.some((row) => row.name === name)) {
          rows.push({
            name,
            price: Number(match[3]),
            stock: Number(match[4])
          });
        }
        match = pattern.exec(normalized);
      }
    });

    return rows;
  }

  function parseSkuRowsFromDom() {
    const scopes = findSkuScopeNodes();
    const roots = scopes.length ? scopes : [document.body];
    const rows = [];

    roots.forEach((scope) => {
      Array.from(scope.querySelectorAll("img")).forEach((image) => {
        const rowNode = findCompactSkuRowNode(image, scope);
        if (!rowNode) return;

        const rowText = normalizeText(rowNode.innerText || rowNode.textContent || "");
        const parsed = parseSkuValueText(rowText);
        const name = pickSkuNameFromRowText(rowText, parsed.name);
        const imageUrl = normalizeImageUrl(
          image.getAttribute("src") ||
            image.getAttribute("data-src") ||
            image.getAttribute("data-original") ||
            image.getAttribute("data-lazy-src") ||
            image.src ||
            ""
        );

        if (!name || isNoisySkuName(name) || !isProductImage(imageUrl)) return;
        if (rows.some((row) => row.name === name)) return;

        rows.push({
          name,
          label: inferSkuLabel(scope),
          price: parsed.price,
          stock: parsed.stock,
          imageUrl
        });
      });
    });

    if (rows.length) return rows;
    return parseSkuRowsFromSelectionDom();
  }

  function parseSkuRowsFromSelectionDom() {
    const rows = [];
    const candidates = Array.from(document.querySelectorAll("div, li, tr"))
      .map((node) => {
        const text = normalizeText(node.innerText || node.textContent || "");
        return { node, text };
      })
      .filter(({ node, text }) => {
        if (!text || text.length > 220 || isNoisySkuName(text)) return false;
        if (isSkuMetaText(text)) return false;
        if (/已售\s*\d+|商品描述|价格说明|店铺推荐|热门推荐|搭配组货/.test(text)) return false;
        if (!node.querySelector("img")) return false;
        return /[A-Za-z]{1,12}\s*\d{1,12}|[\u4e00-\u9fa5]{2,}|【[^】]+】/.test(text);
      });

    candidates.forEach(({ node, text }) => {
      const image = node.querySelector("img");
      const imageUrl = normalizeImageUrl(
        image?.getAttribute("src") ||
          image?.getAttribute("data-src") ||
          image?.getAttribute("data-original") ||
          image?.src ||
          ""
      );
      const parsed = parseSkuValueText(text);
      const name = pickSkuNameFromRowText(text, parsed.name);
      if (!name || isNoisySkuName(name) || !isProductImage(imageUrl)) return;
      if (rows.some((row) => row.name === name)) return;
      rows.push({ name, label: "规格", price: parsed.price, stock: parsed.stock, imageUrl });
    });

    return rows.slice(0, 80);
  }

  function findCompactSkuRowNode(image, scope) {
    let node = image;
    for (let depth = 0; depth < 8 && node && node !== scope.parentElement; depth += 1) {
      const text = normalizeText(node.innerText || node.textContent || "");
      if (isCompactSkuRowText(text)) return node;
      node = node.parentElement;
    }
    return null;
  }

  function isCompactSkuRowText(text) {
    if (!text || text.length > 240) return false;
    if (isNoisySkuName(text)) return false;
    if (/已售\s*\d+|商品评价|查看全部评价|搭配组货|热门推荐|主图视频|start Play/i.test(text)) return false;
    const hasSkuName = /[A-Za-z]{1,12}\s*\d{1,12}|[\u4e00-\u9fa5]{2,}|【[^】]+】/.test(text);
    const hasTradeOrShortOption =
      /库存\s*\d+|\d+\s*(?:个|件|只|套|PCS)?\s*可售|[¥￥]\s*\d|\b\d+(?:\.\d+)?\s*元|^[A-Za-z]{1,12}\s*\d{1,12}$/.test(
        text
      );
    return hasSkuName && hasTradeOrShortOption;
  }

  function pickSkuNameFromRowText(text, fallbackName) {
    const lines = String(text || "")
      .replace(/[−－-]\s*\d+\s*\+/g, "\n")
      .split(/\n| {2,}/)
      .map((line) => parseSkuValueText(normalizeText(line)).name)
      .map((line) =>
        line
          .replace(/^(颜色|规格|尺寸|尺码|款式|型号)\s*[:：]?/, "")
          .replace(/^\d+\s*$/, "")
          .trim()
      )
      .filter(Boolean);

    const first = lines.find((line) => {
      if (line.length > 90 || isNoisySkuName(line)) return false;
      if (/价格|优惠|权益|服务|物流|发货地|起批|可售|库存|采购|客服|咨询/.test(line)) return false;
      if (isSkuMetaText(line)) return false;
      return /[A-Za-z]{1,12}\s*\d{1,12}|[\u4e00-\u9fa5]{2,}|【[^】]+】/.test(line);
    });

    return normalizeText(first || fallbackName || "");
  }

  function inferSingleSkuFallback(productTitle, attributes = {}, bodyText = "") {
    const directCandidates = [
      attributes["规格"],
      attributes["型号"],
      attributes["款式"],
      attributes["颜色"],
      attributes["尺寸"]
    ]
      .flatMap((value) => splitAttributeSkuValues(value))
      .filter((value) => value && !isNoisySkuName(value));

    if (directCandidates.length === 1) return normalizeText(directCandidates[0]);

    const modelCandidates = [
      extractModelToken(attributes["商品描述"]),
      extractModelToken(attributes["型号"]),
      extractModelToken(productTitle),
      extractModelToken(bodyText)
    ].filter(Boolean);

    if (modelCandidates.length) return normalizeText(modelCandidates[0]);

    const cleanTitle = normalizeText(String(productTitle || ""))
      .replace(/\s+/g, " ")
      .trim();
    if (cleanTitle && cleanTitle.length <= 80 && !isNoisySkuName(cleanTitle) && !isSkuMetaText(cleanTitle)) {
      return cleanTitle;
    }

    return "";
  }

  function extractModelToken(text) {
    const source = normalizeText(String(text || ""));
    if (!source || isNoisySkuName(source) || isSkuMetaText(source)) return "";
    const modelMatch =
      source.match(/\b[A-Za-z]{1,10}[-]?\d{2,}[A-Za-z0-9-]*\b/) ||
      source.match(/\b\d{2,}[A-Za-z]{1,10}[A-Za-z0-9-]*\b/);
    return normalizeText(modelMatch?.[0] || "");
  }

  function inferSkuLabel(scope) {
    const text = normalizeText(scope?.innerText || "");
    const match = text.match(/(颜色|规格|尺寸|尺码|款式|型号)/);
    return match ? match[1] : "规格";
  }

  function parseAttributes(data, bodyText) {
    const fromContext = parseAttributesFromContext(data);
    const fromBody = parseAttributesFromBodyText(bodyText);
    return { ...fromBody, ...fromContext };
  }

  function parseAttributesFromContext(data) {
    const result = {};
    const json = safeStringify(data);
    const regexes = [
      /"name"\s*:\s*"([^"]{1,40})"\s*,\s*"value"\s*:\s*"([^"]{1,200})"/g,
      /"key"\s*:\s*"([^"]{1,40})"\s*,\s*"value"\s*:\s*"([^"]{1,200})"/g,
      /"attrName"\s*:\s*"([^"]{1,40})"\s*,\s*"value"\s*:\s*"([^"]{1,200})"/g
    ];

    for (const regex of regexes) {
      let match = regex.exec(json);
      while (match) {
        const key = decodeText(match[1]);
        const value = decodeText(match[2]);
        if (isUsefulAttribute(key, value)) result[key] = value;
        match = regex.exec(json);
      }
    }
    return result;
  }

  function parseAttributesFromBodyText(text) {
    const result = {};
    const start = text.lastIndexOf("商品属性");
    const endCandidates = ["包装信息", "商品详情", "热门推荐"]
      .map((keyword) => text.indexOf(keyword, start + 4))
      .filter((index) => index > start);
    const end = endCandidates.length ? Math.min(...endCandidates) : -1;
    if (start === -1 || end === -1 || end <= start) return result;

    const lines = text
      .slice(start, end)
      .split("\n")
      .map((line) => line.trim())
      .filter(Boolean)
      .filter((line) => !["商品属性", "商品详情"].includes(line));

    for (let index = 0; index < lines.length - 1; index += 2) {
      const key = lines[index];
      const value = lines[index + 1];
      if (isUsefulAttribute(key, value)) result[key] = value;
    }

    return result;
  }

  async function parseDescription(data, warnings) {
    const descriptionModule = data?.description || findFirstObject(data, (value) => Boolean(value?.fields?.detailUrl));
    const detailUrl = descriptionModule?.fields?.detailUrl || "";
    if (!detailUrl) return { detailUrl: "", html: "", htmlLength: 0, imageUrls: [] };

    try {
      const html = await fetchText(detailUrl);
      return {
        detailUrl,
        html: "",
        htmlLength: html.length,
        imageUrls: extractImagesFromHtml(html).filter(isProductImage)
      };
    } catch (error) {
      warnings.push(`详情 URL 请求失败：${error.message}`);
      return { detailUrl, html: "", htmlLength: 0, imageUrls: [] };
    }
  }

  async function fetchText(url) {
    try {
      const response = await fetch(url, { credentials: "include" });
      if (!response.ok) throw new Error(`HTTP ${response.status}`);
      return await response.text();
    } catch (error) {
      const response = await chrome.runtime.sendMessage({ type: "FETCH_TEXT", url });
      if (!response?.ok) throw new Error(response?.error || error.message);
      return response.text || "";
    }
  }

  function parseSkuImagesFromDom() {
    const result = [];
    const scopedNodes = findSkuScopeNodes();
    const nodes = scopedNodes.length
      ? scopedNodes.flatMap((scope) => Array.from(scope.querySelectorAll("div, li, button, tr")))
      : Array.from(document.querySelectorAll("div, li, button, tr"));

    nodes.forEach((node) => {
      const text = normalizeText(node.innerText || node.textContent || "");
      if (!isLikelySkuRowText(text)) return;

      const image = node.querySelector("img");
      if (!image) return;
      const imageUrl = normalizeImageUrl(
        image.getAttribute("src") ||
          image.getAttribute("data-src") ||
          image.getAttribute("data-original") ||
          ""
      );
      if (isProductImage(imageUrl)) result.push({ skuValue: text, imageUrl });
    });

    return dedupeSkuImages(result).filter((item) => {
      const parsed = parseSkuValueText(item.skuValue);
      return parsed.name && !isNoisySkuName(parsed.name);
    });
  }

  function findSkuScopeNodes() {
    const blocks = Array.from(document.querySelectorAll("div, section, table, tbody"));
    return blocks
      .filter((node) => {
        const text = normalizeText(node.innerText || "");
        if (!text || text.length < 8 || text.length > 2500) return false;
        const hasSkuLabel = /颜色|规格|尺寸|尺码|款式|型号/.test(text);
        const hasTradeInfo = /库存|可售|[¥￥]\s*\d|\d+(?:\.\d+)?\s*元/.test(text);
        const hasImage = Boolean(node.querySelector("img"));
        return hasSkuLabel && hasTradeInfo && hasImage && !/热门推荐|搭配组货|商品评价|找货源|找工厂/.test(text);
      })
      .sort((a, b) => {
        const aLen = normalizeText(a.innerText || "").length;
        const bLen = normalizeText(b.innerText || "").length;
        return aLen - bLen;
      })
      .slice(0, 4);
  }

  function isLikelySkuRowText(text) {
    if (!text || text.length > 160) return false;
    if (isNoisySkuName(text)) return false;
    if (isSkuMetaText(text)) return false;
    if (/已售\s*\d+|主图视频|商品评价|查看全部评价|预览|回头客|匿名购买|start Play/i.test(text)) return false;
    const hasTradeInfo = /库存\s*\d+|\d+\s*(?:个|件|只|套)?\s*可售|[¥￥]\s*\d|\b\d+(?:\.\d+)?\s*元/.test(text);
    const hasSkuName = /[A-Za-z]{1,8}\s*\d{1,8}|[\u4e00-\u9fa5]{2,}|【[^】]+】/.test(text);
    return hasTradeInfo && hasSkuName;
  }

  function isSkuMetaText(text) {
    return /采购量|起批量|起订量|订购量|购买数量|数量|单价|金额|运费|物流|发货地|服务|权益|优惠|总价|阶梯价|混批|成交|销量/.test(
      String(text || "")
    );
  }

  function isNoisySkuName(text) {
    return (
      isSkuMetaText(text) ||
      /综合服务|卖家态度|质量一级棒|图案很好看|样式新颖|关注|TOP\d*销量|本店|找货源|找工厂|搜索|咨询|客服|采购车|问题|反馈|热门推荐|搭配组货|商品评价/.test(
        text
      )
    );
  }

  function scanDomProductImages() {
    return dedupe(
      Array.from(document.images)
        .flatMap((img) => imageCandidates(img))
        .map(normalizeImageUrl)
        .filter(isProductImage)
    );
  }

  function scanDomDetailImages() {
    const selectors = [
      '[class*="detail"] img',
      '[class*="desc"] img',
      '[id*="detail"] img',
      '[id*="description"] img',
      'img[data-lazyload-src]',
      'img[data-src]'
    ];
    const urls = [];
    selectors.forEach((selector) => {
      document.querySelectorAll(selector).forEach((img) => urls.push(...imageCandidates(img)));
    });
    return dedupe(urls.map(normalizeImageUrl).filter(isProductImage));
  }

  function inferDetailImagesFromRaw(rawImages, mainImages, skuImages) {
    const mainSet = new Set(mainImages || []);
    const skuSet = new Set((skuImages || []).map((item) => item.imageUrl));
    return dedupe(rawImages || [])
      .filter((url) => !mainSet.has(url))
      .filter((url) => !skuSet.has(url))
      .filter(isLikelyDetailImage);
  }

  function inferMainImagesFromDom(domImages) {
    return dedupe(domImages || [])
      .filter((url) => !/\.230x230\./i.test(url))
      .filter((url) => !/\/cms\/upload\//i.test(url))
      .slice(0, 8);
  }

  function isLikelyDetailImage(url) {
    if (!isProductImage(url)) return false;
    if (/\/ibank\//.test(url)) return true;
    return !/_\d+x\d+/.test(url);
  }

  function imageCandidates(img) {
    const attrs = ["src", "data-src", "data-lazy-src", "data-lazyload-src", "data-original"];
    const urls = attrs.map((attr) => img.getAttribute(attr)).filter(Boolean);
    if (img.srcset) urls.push(...img.srcset.split(",").map((part) => part.trim().split(/\s+/)[0]));
    return urls;
  }

  function extractImagesFromHtml(html) {
    const urls = new Set();
    const text = String(html || "").replace(/\\\//g, "/");
    const regex = /<img[^>]+(?:src|data-src|data-original)=["']([^"']+)["']/gi;
    let match = regex.exec(text);
    while (match) {
      const url = normalizeImageUrl(match[1]);
      if (isProductImage(url)) urls.add(url);
      match = regex.exec(text);
    }
    extractImageUrls(text).forEach((url) => {
      if (isProductImage(url)) urls.add(url);
    });
    return [...urls];
  }

  function findFirstObject(root, predicate) {
    const seen = new WeakSet();
    const queue = [root];
    while (queue.length) {
      const value = queue.shift();
      if (!value || typeof value !== "object") continue;
      if (seen.has(value)) continue;
      seen.add(value);
      if (predicate(value)) return value;
      Object.values(value).forEach((child) => {
        if (child && typeof child === "object") queue.push(child);
      });
    }
    return null;
  }

  function extractImageUrls(value) {
    const urls = [];
    const text = String(value || "").replace(/\\\//g, "/");
    const regex = /(?:https?:)?\/\/[^"'()\s<>]+?\.(?:jpg|jpeg|png|webp|gif)(?:_[^"'()\s<>]*)?/gi;
    let match = regex.exec(text);
    while (match) {
      urls.push(normalizeImageUrl(match[0]));
      match = regex.exec(text);
    }
    return urls;
  }

  function normalizeImageUrl(url) {
    if (!url) return "";
    let result = String(url).trim().replace(/&amp;/g, "&");
    if (result.startsWith("//")) result = `https:${result}`;
    if (result.startsWith("http://")) result = result.replace("http://", "https://");

    result = result
      .replace(/\.jpg\.jpg(?:$|\?)/, ".jpg")
      .replace(/\.jpeg\.jpeg(?:$|\?)/, ".jpeg")
      .replace(/\.png\.png(?:$|\?)/, ".png")
      .replace(/\.webp\.webp(?:$|\?)/, ".webp")
      .replace(/\.jpg_\.webp(?:$|\?)/, ".jpg")
      .replace(/\.png_\.webp(?:$|\?)/, ".png")
      .replace(/_sum\.jpg(?:$|\?)/, ".jpg")
      .replace(/_b\.jpg(?:$|\?)/, ".jpg")
      .replace(/_\d+x\d+[^./?]*(?=\.(?:jpg|jpeg|png|webp|gif)|$)/i, "");

    return result;
  }

  function isProductImage(url) {
    if (!url) return false;
    if (!/alicdn\.com|alicdn\.com\.cn/.test(url)) return false;
    if (/\.svg(?:$|\?)/i.test(url)) return false;
    if (/tps-\d+-\d+|gg_dtc|rate\.jpg|avatar|logo|sprite|icon|loading|lazyload|blank|tbvideo|overseas_pic/i.test(url)) return false;
    if (/!!600000000/i.test(url)) return false;
    return /\.(jpg|jpeg|png|webp|gif)(?:$|[_.?])/i.test(url);
  }

  function findSkuImage(item, skuImages) {
    const values = Object.values(item.attributes || {}).map(String);
    const match = skuImages.find((entry) => {
      const skuValue = String(entry.skuValue || entry.name || "");
      return values.some((value) => skuValue.includes(value));
    });
    return match?.imageUrl || "";
  }

  function findImageForSkuName(name, skuImages) {
    const target = String(name || "");
    const match = skuImages.find((entry) => String(entry.skuValue || entry.name || "").includes(target));
    return match?.imageUrl || "";
  }

  function debugContextModules(data) {
    return Object.keys(data).map((key) => {
      const preview = safeStringify(data[key]);
      return {
        key,
        length: preview.length,
        hasPrice: /price|Price|价格|¥/.test(preview),
        hasStock: /stock|库存|quantity|amount/.test(preview),
        hasSku: /sku|SKU|颜色|尺寸/.test(preview),
        hasImage: /image|Image|img|alicdn/.test(preview),
        preview: preview.slice(0, 180)
      };
    });
  }

  function buildWarning(condition, message, warnings) {
    if (!condition) warnings.push(message);
  }

  function parseOfferId(url) {
    const match = String(url).match(/offer\/(\d+)\.html/) || String(url).match(/[?&]offerId=(\d+)/);
    return match ? match[1] : "";
  }

  function cleanTitle(title) {
    return String(title || "").replace(/\s*-\s*阿里巴巴\s*$/, "").trim();
  }

  function extractCompanyName(text) {
    const match = text.match(/([\u4e00-\u9fa5A-Za-z0-9（）()]+有限公司)/);
    return match ? match[1] : "";
  }

  function extractBestPrice(text) {
    const estimate = text.match(/首件预估到手价\s*¥\s*(\d+(?:\.\d+)?)/);
    if (estimate) return estimate[1];
    const onePiece = text.match(/1件价格\s*[￥¥]\s*(\d+(?:\.\d+)?)/);
    if (onePiece) return onePiece[1];
    const matches = [...text.matchAll(/[￥¥]\s*(\d+(?:\.\d+)?)/g)].map((match) => match[1]);
    return matches[0] || "";
  }

  function extractMinOrderQuantity(text) {
    const match = text.match(/(\d+)\s*(?:个|件|只|套)?\s*起批/);
    return match ? Number(match[1]) : undefined;
  }

  function extractSoldCount(text) {
    const match = text.match(/已售\s*([^\n\s]+(?:个|件|只|套)?)/);
    return match ? match[1].trim() : "";
  }

  function extractRepurchaseRate(text) {
    const match = text.match(/商品复购率\s*([0-9.]+%)/);
    return match ? match[1] : "";
  }

  function extractFirstStock(text) {
    const match = text.match(/库存\s*(\d+)\s*(?:个|件|只|套)?/);
    return match ? Number(match[1]) : undefined;
  }

  function extractLocation(text) {
    const match = text.match(/(?:发货地|所在地)?\s*(江苏|浙江|广东|山东|福建|河北|河南|上海|北京|天津|重庆|安徽|湖北|湖南|江西|广西|四川|辽宁|吉林|黑龙江|山西|陕西|云南|贵州|海南|内蒙古|新疆|甘肃|青海|宁夏|西藏)[\u4e00-\u9fa5]{0,8}/);
    return match ? match[0].trim() : "";
  }

  function extractShopYears(text) {
    const match = text.match(/入驻\s*(\d+年)/);
    return match ? match[1] : "";
  }

  function extractFromScripts(regex) {
    for (const script of document.scripts) {
      const match = (script.textContent || "").match(regex);
      if (match) return match[1];
    }
    return "";
  }

  function parseNumber(value) {
    const match = String(value || "").match(/\d+(?:\.\d+)?/);
    return match ? Number(match[0]) : undefined;
  }

  function getByPath(obj, path) {
    return path.reduce((acc, key) => (acc ? acc[key] : undefined), obj);
  }

  function windowLikeGlobals(data) {
    return data || {};
  }

  function safeStringify(value) {
    try {
      return JSON.stringify(value) || "";
    } catch {
      return "";
    }
  }

  function isUsefulAttribute(key, value) {
    return (
      key &&
      value &&
      key.length <= 30 &&
      value.length <= 300 &&
      !/商品属性|包装信息|商品详情|评价|价格|库存/.test(key)
    );
  }

  function decodeText(value) {
    try {
      return JSON.parse(`"${String(value).replace(/"/g, '\\"')}"`).trim();
    } catch {
      return normalizeText(value);
    }
  }

  function normalizeText(value) {
    return String(value || "").replace(/\s+/g, " ").trim();
  }

  function trimLong(value, maxLength) {
    const text = String(value || "");
    return text.length > maxLength ? `${text.slice(0, maxLength)}\n...TRUNCATED(${text.length})` : text;
  }

  function dedupe(values) {
    return [...new Set(values.filter(Boolean))];
  }

  function dedupeSkuImages(values) {
    const seen = new Set();
    return values.filter((item) => {
      const key = `${item.skuValue}:${item.imageUrl}`;
      if (seen.has(key)) return false;
      seen.add(key);
      return true;
    });
  }

  function dedupeSkuImagesByName(values) {
    const seen = new Map();
    return values.filter((item) => {
      // 提取 SKU 名称（去除价格和库存信息）
      const name = String(item.skuValue || item.name || "")
        .replace(/[¥￥]\s*\d+(?:\.\d+)?/g, "")
        .replace(/库存\s*\d+个?/g, "")
        .trim();

      if (seen.has(name)) return false;
      seen.set(name, item);
      return true;
    });
  }

  function isExtensionContextInvalidated(error) {
    const message = String(error?.message || error || "");
    return /Extension context invalidated|message port closed|Could not establish connection/i.test(message);
  }
})();
