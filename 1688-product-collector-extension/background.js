chrome.runtime.onMessage.addListener((message, _sender, sendResponse) => {
  handleMessage(message)
    .then((result) => sendResponse({ ok: true, ...result }))
    .catch((error) => sendResponse({ ok: false, error: error.message || String(error) }));
  return true;
});

async function handleMessage(message) {
  if (message.type === "FETCH_TEXT") {
    return fetchText(message.url);
  }

  if (message.type === "DOWNLOAD_IMAGES") {
    return downloadImages(message.payload || {});
  }

  if (message.type === "DOWNLOAD_JSON") {
    return downloadJson(message.filename, message.payload);
  }

  if (message.type === "SAVE_1688_PRODUCT") {
    return saveProduct(message.payload);
  }

  throw new Error(`Unknown message type: ${message.type}`);
}

const PRODUCT_IMPORT_ENDPOINT_PATH = "/api/products/import/1688";
const DEFAULT_API_BASE_URLS = [
  "http://localhost:9081",
  "http://127.0.0.1:9081",
  "http://localhost:8081",
  "http://127.0.0.1:8081",
  "http://localhost:3008",
  "http://127.0.0.1:3008"
];

async function fetchText(url) {
  const response = await fetch(url, { credentials: "include" });
  if (!response.ok) throw new Error(`HTTP ${response.status}`);
  return { text: await response.text() };
}

async function downloadJson(filename, payload) {
  const json = JSON.stringify(payload || {}, null, 2);
  const url = `data:application/json;charset=utf-8,${encodeURIComponent(json)}`;
  const downloadId = await downloadOne({
    url,
    filename: `1688-products/${sanitizeFilename(filename || "1688-product")}.json`,
    saveAs: true,
    conflictAction: "uniquify"
  });
  return { downloadId };
}

async function downloadImages(payload) {
  const productTitle = sanitizeFilename(payload.title || payload.offerId || "1688-product");
  const urls = Array.isArray(payload.urls) ? [...new Set(payload.urls)] : [];
  let started = 0;
  const errors = [];

  for (const [index, url] of urls.entries()) {
    if (!/^https?:\/\//.test(url)) continue;
    const extension = imageExtension(url) || "jpg";

    try {
      await downloadOne({
        url,
        filename: `1688-products/${productTitle}/image-${String(index + 1).padStart(3, "0")}.${extension}`,
        saveAs: false,
        conflictAction: "uniquify"
      });
      started += 1;
    } catch (error) {
      errors.push(`${index + 1}: ${error.message}`);
    }
  }

  return { count: started, errors };
}

async function saveProduct(product) {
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

  throw new Error(lastError?.message || "保存失败：未找到可用后端地址");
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

function downloadOne(options) {
  return new Promise((resolve, reject) => {
    chrome.downloads.download(options, (downloadId) => {
      if (chrome.runtime.lastError) {
        reject(new Error(chrome.runtime.lastError.message));
        return;
      }
      resolve(downloadId);
    });
  });
}

function sanitizeFilename(value) {
  return String(value || "1688-product")
    .trim()
    .replace(/[^\w\u4e00-\u9fa5.-]+/g, "-")
    .replace(/^-+|-+$/g, "")
    .slice(0, 90) || "1688-product";
}

function imageExtension(url) {
  try {
    const pathname = new URL(url).pathname;
    const match = pathname.match(/\.([a-zA-Z0-9]+)$/);
    const extension = match?.[1]?.toLowerCase();
    return ["jpg", "jpeg", "png", "webp", "gif"].includes(extension) ? extension : "";
  } catch {
    return "";
  }
}
