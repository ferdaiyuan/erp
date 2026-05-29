-- Ozon AI 图文运营平台：数据库迁移脚本 v1 -> v2
-- 文件说明：
-- 1. 为标题和简介候选表增加 prompt_context 字段，用于追溯生成上下文。

ALTER TABLE `product_title_candidates`
ADD COLUMN `prompt_context` MEDIUMTEXT NULL COMMENT '生成时使用的完整提示词上下文' AFTER `model_id`;

ALTER TABLE `product_description_candidates`
ADD COLUMN `prompt_context` MEDIUMTEXT NULL COMMENT '生成时使用的完整提示词上下文' AFTER `model_id`;
