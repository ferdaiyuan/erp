import axios from "axios";

export const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "/api",
  timeout: 30000
});

/**
 * 统一处理后端返回的业务失败结果。
 * 当前后端大量接口会返回 200 + success=false，因此这里将其转换为 Promise reject，
 * 这样页面层可以像处理普通请求异常一样处理业务异常。
 */
http.interceptors.response.use((response) => {
  const payload = response.data;
  if (payload && typeof payload === "object" && "success" in payload && payload.success === false) {
    return Promise.reject(new Error(payload.message || "请求失败"));
  }
  return response;
});
