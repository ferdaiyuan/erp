const elements = {
  pageStatus: document.querySelector("#pageStatus"),
  collectButton: document.querySelector("#collectButton"),
  copyButton: document.querySelector("#copyButton"),
  downloadButton: document.querySelector("#downloadButton"),
  downloadImagesButton: document.querySelector("#downloadImagesButton"),
  saveDbButton: document.querySelector("#saveDbButton"),
  debugButton: document.querySelector("#debugButton"),
  summary: document.querySelector("#summary"),
  infoPanel: document.querySelector("#infoPanel"),
  imagesPanel: document.querySelector("#imagesPanel"),
  jsonOutput: document.querySelector("#jsonOutput"),
  tabs: [...document.querySelectorAll(".tab")]
};

const PRODUCT_IMPORT_ENDPOINT_PATH = "/api/products/import/1688";
const DEFAULT_API_BASE_URLS = [
  "http://localhost:9081",
  "http://127.0.0.1:9081",
  "http://localhost:8081",
  "http://127.0.0.1:8081",
  "http://localhost:3008",
  "http://127.0.0.1:3008"
];

let currentProduct = null;
const launchParams = new URLSearchParams(location.search);
const initialTargetTabId = Number(launchParams.get("targetTabId") || 0);

init();

function init() {
  elements.collectButton.addEventListener("click", collectCurrentPage);
  elements.copyButton.addEventListener("click", copyJson);
  elements.downloadButton.addEventListener("click", downloadJson);
  elements.downloadImagesButton.addEventListener("click", downloadImages);
  elements.saveDbButton.addEventListener("click", saveToDatabase);
  elements.debugButton.addEventListener("click", downloadDebugPackage);
  elements.tabs.forEach((tab) => tab.addEventListener("click", () => switchTab(tab.dataset.tab)));
  chrome.storage.local.remove("lastProduct");
}

async function collectCurrentPage() {
  elements.collectButton.disabled = true;
  setStatus("正在采集当前页面...");
  const tab = await getTarget1688Tab();
  if (!tab?.id || !is1688Url(tab.url)) {
    setStatus("请先打开 1688 商品详情页。", true);
    elements.collectButton.disabled = false;
    return;
  }

  try {
    setStatus(`正在采集：${new URL(tab.url).pathname}`);
    const response = await collectFromTab(tab.id);
    if (!response?.ok) throw new Error(response?.error || "页面脚本没有返回结果");
    currentProduct = response.data;
    renderProduct(currentProduct);
    await saveLightweightHistory(currentProduct);
    setStatus("采集完成");
  } catch (error) {
    setStatus(`采集失败：${error.message}`, true);
  } finally {
    elements.collectButton.disabled = false;
  }
}

async function getTarget1688Tab() {
  if (initialTargetTabId) {
    try {
      const targetTab = await chrome.tabs.get(initialTargetTabId);
      if (targetTab?.id && is1688Url(targetTab.url)) return targetTab;
    } catch (error) {
      // The original tab may have been closed or replaced; fall back to scanning open tabs.
    }
  }

  const [activeTab] = await chrome.tabs.query({ active: true, currentWindow: true });
  if (activeTab?.id && is1688Url(activeTab.url)) return activeTab;

  const tabs = await chrome.tabs.query({});
  return tabs
    .filter((tab) => tab.id && is1688Url(tab.url))
    .sort((a, b) => (b.lastAccessed || 0) - (a.lastAccessed || 0))[0];
}

async function collectFromTab(tabId) {
  await waitForTabReady(tabId);
  await ensureCollectorInjected(tabId);
  return sendCollectorMessage(tabId, { type: "COLLECT_1688_PRODUCT" }, { retry: true, timeoutMs: 25000 });
}

async function collectDebugFromTab(tabId) {
  await waitForTabReady(tabId);
  await ensureCollectorInjected(tabId);
  return sendCollectorMessage(tabId, { type: "COLLECT_1688_DEBUG" }, { retry: true, timeoutMs: 18000 });
}

async function waitForTabReady(tabId) {
  for (let attempt = 0; attempt < 20; attempt += 1) {
    const tab = await chrome.tabs.get(tabId);
    if (tab.status === "complete") return;
    setStatus("页面正在加载，稍等一下...");
    await sleep(300);
  }
}

async function ensureCollectorInjected(tabId) {
  const ping = await pingCollector(tabId);
  if (ping?.ok) return;

  setStatus("正在注入采集脚本...");
  await chrome.scripting.executeScript({
    target: { tabId },
    files: ["content.js"]
  });

  const injectedPing = await pingCollector(tabId);
  if (!injectedPing?.ok) {
    throw new Error("采集脚本注入后仍未响应，请刷新商品页后重试");
  }
}

async function pingCollector(tabId) {
  try {
    return await sendCollectorMessage(tabId, { type: "PING_1688_COLLECTOR" }, { timeoutMs: 1500 });
  } catch (error) {
    return null;
  }
}

async function sendCollectorMessage(tabId, message, options = {}) {
  const timeoutMs = options.timeoutMs || 8000;

  try {
    return await withTimeout(chrome.tabs.sendMessage(tabId, message), timeoutMs);
  } catch (error) {
    const shouldRetry =
      options.retry &&
      /Receiving end does not exist|message channel closed|Extension context invalidated|Could not establish connection/i.test(
        error.message || ""
      );

    if (!shouldRetry) throw error;

    setStatus("页面脚本连接断开，正在重新注入...");
    await chrome.scripting.executeScript({
      target: { tabId },
      files: ["content.js"]
    });
    await sleep(250);
    return withTimeout(chrome.tabs.sendMessage(tabId, message), timeoutMs);
  }
}

function withTimeout(promise, timeoutMs) {
  return new Promise((resolve, reject) => {
    const timer = setTimeout(() => reject(new Error(`页面脚本响应超时（${timeoutMs}ms）`)), timeoutMs);
    Promise.resolve(promise)
      .then((value) => {
        clearTimeout(timer);
        resolve(value);
      })
      .catch((error) => {
        clearTimeout(timer);
        reject(error);
      });
  });
}

function renderProduct(product) {
  const allImages = getAllImages(product);
  const attributes = product.attributes || {};
  const skus = product.skus || [];
  elements.copyButton.disabled = false;
  elements.downloadButton.disabled = false;
  elements.downloadImagesButton.disabled = !allImages.length;
  elements.saveDbButton.disabled = false;
  elements.summary.classList.remove("empty");
  elements.summary.innerHTML = `
    <strong>${escapeHtml(product.title || "未识别标题")}</strong>
    <span>${escapeHtml(product.price?.displayPrice || "未识别价格")}</span>
    <small>${allImages.length} 张图片 · ${skus.length} 个 SKU · ${Object.keys(attributes).length} 个属性</small>
  `;

  elements.infoPanel.innerHTML = `
    ${renderField("商品 ID", product.platformProductId)}
    ${renderField("页面链接", product.url)}
    ${renderField("规范链接", product.canonicalUrl)}
    ${renderField("价格", product.price?.displayPrice)}
    ${renderField("店铺", product.shop?.name)}
    ${renderField("店铺账号", product.shop?.loginId)}
    ${renderField("地点", product.shop?.location)}
    ${renderField("起批量", product.trade?.minOrderQuantity)}
    ${renderField("销量", product.trade?.soldCountText)}
    ${renderField("复购率", product.trade?.repurchaseRateText)}
    <h2>质量报告</h2>
    ${renderQuality(product.quality)}
    <h2>商品属性</h2>
    ${renderAttributes(attributes)}
    <h2>SKU</h2>
    ${renderSkus(skus)}
  `;

  elements.imagesPanel.innerHTML = `
    <h2>主图 ${product.images?.main?.length || 0}</h2>
    ${renderImages(product.images?.main || [])}
    <h2>详情图 ${product.images?.detail?.length || 0}</h2>
    ${renderImages(product.images?.detail || [])}
    <h2>SKU 图 ${product.images?.sku?.length || 0}</h2>
    ${renderImages((product.images?.sku || []).map((item) => item.imageUrl))}
    <h2>全部原始商品图 ${allImages.length}</h2>
    ${renderImages(allImages)}
  `;

  elements.jsonOutput.textContent = JSON.stringify(product, null, 2);
}

async function saveLightweightHistory(product) {
  const item = {
    platformProductId: product.platformProductId,
    title: product.title,
    url: product.url,
    price: product.price,
    imageCount: getAllImages(product).length,
    skuCount: product.skus?.length || 0,
    attributeCount: Object.keys(product.attributes || {}).length,
    collectedAt: product.raw?.extractedAt || new Date().toISOString()
  };
  const { collectedProductHistory = [] } = await chrome.storage.local.get("collectedProductHistory");
  await chrome.storage.local.set({
    collectedProductHistory: [item, ...collectedProductHistory].slice(0, 50)
  });
}

function renderField(label, value) {
  if (!value) return "";
  const displayValue = String(value);
  const content = /^https?:\/\//.test(displayValue)
    ? `<a href="${escapeHtml(displayValue)}" target="_blank">${escapeHtml(displayValue)}</a>`
    : escapeHtml(displayValue);
  return `<div class="field"><span>${label}</span><p>${content}</p></div>`;
}

function renderAttributes(attributes) {
  const entries = Object.entries(attributes || {});
  if (!entries.length) return `<p class="muted">未识别到属性表。</p>`;
  return `<div class="attrs">${entries
    .map(([name, value]) => `<div><span>${escapeHtml(name)}</span><p>${escapeHtml(value)}</p></div>`)
    .join("")}</div>`;
}

function renderSkus(skus) {
  if (!skus.length) return `<p class="muted">未识别到 SKU。</p>`;
  return `<div class="sku-list">${skus
    .map(
      (sku) => `
        <div class="sku-card">
          <strong>${escapeHtml(sku.skuName || sku.skuId || "未命名 SKU")}</strong>
          <p>${escapeHtml(Object.entries(sku.attributes || {}).map(([key, value]) => `${key}:${value}`).join(" / "))}</p>
          <small>
            ${sku.price ? `¥${escapeHtml(sku.price)}` : "未识别价格"}
            ${sku.stock !== undefined ? ` · 库存 ${escapeHtml(sku.stock)}` : ""}
            ${sku.weightGram ? ` · ${escapeHtml(sku.weightGram)}g` : ""}
            ${
              sku.lengthCm || sku.widthCm || sku.heightCm
                ? ` · ${escapeHtml(sku.lengthCm || 0)}×${escapeHtml(sku.widthCm || 0)}×${escapeHtml(sku.heightCm || 0)}cm`
                : ""
            }
          </small>
        </div>`
    )
    .join("")}</div>`;
}

function renderQuality(quality) {
  if (!quality) return `<p class="muted">暂无质量报告。</p>`;
  const warnings = quality.warnings || [];
  return `
    <div class="tags">
      <span>${quality.hasTitle ? "有标题" : "缺标题"}</span>
      <span>${quality.hasMainImages ? "有主图" : "缺主图"}</span>
      <span>${quality.hasSkus ? "有 SKU" : "缺 SKU"}</span>
      <span>${quality.hasAttributes ? "有属性" : "缺属性"}</span>
      <span>${quality.hasDetailImages ? "有详情图" : "缺详情图"}</span>
    </div>
    ${warnings.length ? `<div class="warnings">${warnings.map((item) => `<p>${escapeHtml(item)}</p>`).join("")}</div>` : ""}
  `;
}

function renderImages(urls) {
  const safeUrls = [...new Set((urls || []).filter(Boolean))];
  if (!safeUrls.length) return `<p class="muted">未识别到图片。</p>`;
  return `<div class="grid">${safeUrls
    .map(
      (url) => `
        <a href="${escapeHtml(url)}" target="_blank" title="打开原图">
          <img src="${escapeHtml(url)}" alt="商品图片" loading="lazy">
        </a>`
    )
    .join("")}</div>`;
}

async function copyJson() {
  if (!currentProduct) return;
  await navigator.clipboard.writeText(JSON.stringify(currentProduct, null, 2));
  setStatus("JSON 已复制");
}

async function downloadJson() {
  if (!currentProduct) return;
  const filename = currentProduct.title || currentProduct.platformProductId || "1688-product";
  try {
    const response = await chrome.runtime.sendMessage({
      type: "DOWNLOAD_JSON",
      filename,
      payload: currentProduct
    });
    setStatus(response?.ok ? "已开始导出 JSON" : `导出失败：${response?.error || "未知错误"}`, !response?.ok);
  } catch (error) {
    setStatus(`导出失败：${error.message}`, true);
  }
}

async function downloadImages() {
  if (!currentProduct) return;
  try {
    const response = await chrome.runtime.sendMessage({
      type: "DOWNLOAD_IMAGES",
      payload: {
        title: currentProduct.title,
        offerId: currentProduct.platformProductId,
        urls: getAllImages(currentProduct)
      }
    });
    const suffix = response?.errors?.length ? `，${response.errors.length} 张失败` : "";
    setStatus(
      response?.ok ? `已开始下载 ${response.count} 张图片${suffix}` : `下载失败：${response?.error || "未知错误"}`,
      !response?.ok
    );
  } catch (error) {
    setStatus(`下载失败：${error.message}`, true);
  }
}

async function saveToDatabase() {
  if (!currentProduct) return;

  elements.saveDbButton.disabled = true;
  setStatus("正在保存到数据库...");

  try {
    const data = await saveProductViaAvailableApi(currentProduct);
    const hostLabel = data.apiBaseUrl ? `（${data.apiBaseUrl}）` : "";
    setStatus(`已保存到数据库，ID：${data.productId}${hostLabel}`);
  } catch (error) {
    setStatus(`保存数据库失败：${error.message}`, true);
  } finally {
    elements.saveDbButton.disabled = false;
  }
}

async function saveProductViaAvailableApi(product) {
  const baseUrls = await resolveApiBaseUrls();
  let lastError = null;

  for (const baseUrl of baseUrls) {
    const endpoint = `${baseUrl}${PRODUCT_IMPORT_ENDPOINT_PATH}`;
    try {
      const response = await fetch(endpoint, {
        method: "POST",
        headers: {
          "Content-Type": "application/json"
        },
        body: JSON.stringify(product || {})
      });
      const data = await response.json().catch(() => ({}));
      if (!response.ok || !data.ok) {
        throw new Error(data.error || `HTTP ${response.status}`);
      }
      return { ...data, apiBaseUrl: baseUrl };
    } catch (error) {
      lastError = error;
    }
  }

  throw new Error(lastError?.message || "未找到可用后端地址");
}

async function resolveApiBaseUrls() {
  const { apiBaseUrl = "" } = await chrome.storage.local.get("apiBaseUrl");
  const normalized = normalizeBaseUrl(apiBaseUrl);
  return normalized ? [normalized, ...DEFAULT_API_BASE_URLS.filter((url) => url !== normalized)] : DEFAULT_API_BASE_URLS;
}

function normalizeBaseUrl(value) {
  const text = String(value || "").trim();
  return text ? text.replace(/\/+$/, "") : "";
}

async function downloadDebugPackage() {
  elements.debugButton.disabled = true;
  setStatus("正在导出调试包...");

  try {
    const tab = await getTarget1688Tab();
    if (!tab?.id || !is1688Url(tab.url)) {
      setStatus("请先打开 1688 商品详情页。", true);
      return;
    }

    const response = await collectDebugFromTab(tab.id);
    if (!response?.ok) throw new Error(response?.error || "调试包采集失败");

    const filename = `debug-${response.data?.offerId || Date.now()}`;
    const downloadResponse = await chrome.runtime.sendMessage({
      type: "DOWNLOAD_JSON",
      filename,
      payload: response.data
    });

    setStatus(
      downloadResponse?.ok ? "调试包已导出" : `调试包导出失败：${downloadResponse?.error || "未知错误"}`,
      !downloadResponse?.ok
    );
  } catch (error) {
    setStatus(`调试包导出失败：${error.message}`, true);
  } finally {
    elements.debugButton.disabled = false;
  }
}

function getAllImages(product) {
  return product?.images?.raw || product?.images?.all || product?.images || [];
}

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

function switchTab(name) {
  elements.tabs.forEach((tab) => tab.classList.toggle("active", tab.dataset.tab === name));
  document.querySelector("#infoPanel").classList.toggle("hidden", name !== "info");
  document.querySelector("#imagesPanel").classList.toggle("hidden", name !== "images");
  document.querySelector("#jsonPanel").classList.toggle("hidden", name !== "json");
}

function setStatus(message, isError = false) {
  elements.pageStatus.textContent = message;
  elements.pageStatus.classList.toggle("error", isError);
}

function is1688Url(url) {
  return /^https?:\/\/([^/]+\.)?1688\.com\//.test(url || "");
}

function escapeHtml(value) {
  return String(value || "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#039;");
}
