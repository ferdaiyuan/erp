# SQL

数据库使用 MySQL 8。

建议迁移顺序：

1. `001_workbench_schema_v1.sql`：第一阶段正式建表 SQL（全新初始化版，带中文注释）。
2. 后续增量迁移再按 `002_xxx.sql`、`003_xxx.sql` 递增。

说明：

1. `001_workbench_schema_v1.sql` 是面向新平台的首期正式表结构方案。
2. 如果已有旧测试数据，不建议直接覆盖执行 `001_workbench_schema_v1.sql`，应后续单独补迁移脚本。
