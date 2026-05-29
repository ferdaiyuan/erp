-- Ozon AI 图文运营平台：数据库迁移脚本 v2 -> v3
-- 文件说明：
-- 1. 创建导出记录表，用于跟踪异步导出任务的状态。

CREATE TABLE IF NOT EXISTS export_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键 ID',
  task_name VARCHAR(255) NOT NULL COMMENT '任务名称',
  file_type VARCHAR(32) NOT NULL COMMENT '文件类型：excel/zip/all',
  status VARCHAR(32) NOT NULL DEFAULT 'pending' COMMENT '状态：pending/processing/completed/failed',
  storage_url TEXT NULL COMMENT '最终文件在对象存储中的地址',
  error_message TEXT NULL COMMENT '失败原因',
  product_ids_json JSON NULL COMMENT '本次导出的商品ID列表',
  created_by VARCHAR(64) NOT NULL DEFAULT 'system' COMMENT '创建人',
  is_deleted TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否逻辑删除',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY idx_export_records_status (status),
  KEY idx_export_records_created_by (created_by)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='导出记录表';
