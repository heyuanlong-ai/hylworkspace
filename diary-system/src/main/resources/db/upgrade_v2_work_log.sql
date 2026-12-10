-- =============================================
-- 升级脚本：为已有库补充"工作日志"字段（v1 -> v2）
--
-- 适用场景：数据库已按旧版 schema.sql 创建过，且已有数据
-- 执行方式：mysql -u root -p diary_system < upgrade_v2_work_log.sql
--
-- 注意：schema.sql 开头是 DROP TABLE，重跑会清空数据。
--       已有库请只执行本脚本，不要重跑 schema.sql。
-- =============================================

USE diary_system;

-- 今日完成的工作
ALTER TABLE biz_diary
    ADD COLUMN work_done TEXT DEFAULT NULL COMMENT '今日完成的工作' AFTER weather;

-- 明日计划
ALTER TABLE biz_diary
    ADD COLUMN plan_next TEXT DEFAULT NULL COMMENT '明日计划' AFTER work_done;

-- 投入工时（小时）
ALTER TABLE biz_diary
    ADD COLUMN hours DECIMAL(4, 1) DEFAULT NULL COMMENT '投入工时（小时）' AFTER plan_next;

-- 标签，多个用英文逗号分隔
ALTER TABLE biz_diary
    ADD COLUMN tags VARCHAR(100) DEFAULT NULL COMMENT '标签，多个用英文逗号分隔' AFTER hours;

-- 校验字段是否已补充成功
SHOW COLUMNS FROM biz_diary;