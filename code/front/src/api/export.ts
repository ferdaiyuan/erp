import { http } from "./http";
import { ApiResult } from "./products";

export interface ExportRecord {
  id: number;
  taskName: string;
  fileType: string;
  status: string; // pending, processing, completed, failed
  storageUrl: string; // 逗号分隔的 MinIO URL
  errorMessage: string | null;
  productIdsJson: string; // JSON string of product IDs
  createdAt: string;
  updatedAt: string;
}

export function startExportTask(productIds: number[]) {
  return http.post<ApiResult<number>>("/export/ozon-package", { productIds });
}

export function fetchExportRecord(recordId: number) {
  return http.get<ApiResult<ExportRecord>>(`/export/records/${recordId}`);
}
