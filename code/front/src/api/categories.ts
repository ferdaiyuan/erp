import { http } from "./http";

/**
 * 通用接口返回体。
 */
export interface ApiResult<T> {
  success: boolean;
  message: string;
  data: T;
}

/**
 * Ozon 类目列表项。
 */
export interface OzonCategoryListItem {
  id: number;
  categoryCode: string;
  categoryName: string;
  fullPathName: string;
  platformCode: string;
  isEnabled: number;
  sortOrder: number;
}

/**
 * Ozon 类目查询参数。
 */
export interface OzonCategoryQuery {
  keyword?: string;
  platformCode?: string;
  enabledOnly?: number;
}

/**
 * 查询 Ozon 类目列表。
 *
 * @param params 类目查询参数
 * @returns 类目列表
 */
export function fetchOzonCategories(params: OzonCategoryQuery = {}) {
  return http.get<ApiResult<OzonCategoryListItem[]>>("/ozon/categories", { params });
}
