-- =============================================
-- 学习工作台升级脚本 v3（家庭版）
-- 适用场景：数据库已按 v2 创建过，且已有日记数据
-- 特性：纯增量，不 DROP、不清空，可安全重复执行
-- 数据库：MySQL 8.0+
-- =============================================

USE diary_system;

-- =============================================
-- 1. 用户表扩展：角色、年级、家长绑定
-- =============================================

-- 角色：student-学生 parent-家长
SET @sql = (SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = 'diary_system' AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'role') > 0,
    'SELECT 1',
    'ALTER TABLE sys_user ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT ''student'' COMMENT ''角色：student-学生 parent-家长'' AFTER avatar'
));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 年级：如 二年级、三年级
SET @sql = (SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = 'diary_system' AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'grade') > 0,
    'SELECT 1',
    'ALTER TABLE sys_user ADD COLUMN grade VARCHAR(20) DEFAULT NULL COMMENT ''年级，如 二年级/三年级'' AFTER role'
));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 家长绑定的孩子ID（学生表记录所属家长）
SET @sql = (SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = 'diary_system' AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'parent_id') > 0,
    'SELECT 1',
    'ALTER TABLE sys_user ADD COLUMN parent_id BIGINT DEFAULT NULL COMMENT ''所属家长ID（学生账号填写）'' AFTER grade'
));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- =============================================
-- 2. 日记表扩展：学习日期、学科、学习时长
--    原有字段（标题/内容/心情/天气/今日完成/明日计划/工时/标签）全部保留
-- =============================================

-- 学习日期（用于按天归档与打卡统计，为空时回退到创建时间）
SET @sql = (SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = 'diary_system' AND TABLE_NAME = 'biz_diary' AND COLUMN_NAME = 'log_date') > 0,
    'SELECT 1',
    'ALTER TABLE biz_diary ADD COLUMN log_date DATE DEFAULT NULL COMMENT ''学习日期（为空则按创建时间计算）'' AFTER is_top'
));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 学科ID
SET @sql = (SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = 'diary_system' AND TABLE_NAME = 'biz_diary' AND COLUMN_NAME = 'subject_id') > 0,
    'SELECT 1',
    'ALTER TABLE biz_diary ADD COLUMN subject_id BIGINT DEFAULT NULL COMMENT ''学科ID'' AFTER log_date'
));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 学习时长（分钟），与原有 hours（小时）并存，便于小学生按分钟记录
SET @sql = (SELECT IF(
    (SELECT COUNT(*) FROM information_schema.COLUMNS
     WHERE TABLE_SCHEMA = 'diary_system' AND TABLE_NAME = 'biz_diary' AND COLUMN_NAME = 'study_minutes') > 0,
    'SELECT 1',
    'ALTER TABLE biz_diary ADD COLUMN study_minutes INT DEFAULT NULL COMMENT ''学习时长（分钟）'' AFTER subject_id'
));
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 补充索引（重复执行会报 Duplicate key name，用存储过程判断规避）
DROP PROCEDURE IF EXISTS add_index_if_absent;
DELIMITER $$
CREATE PROCEDURE add_index_if_absent(IN p_table VARCHAR(64), IN p_index VARCHAR(64), IN p_ddl TEXT)
BEGIN
    IF (SELECT COUNT(*) FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = 'diary_system' AND TABLE_NAME = p_table AND INDEX_NAME = p_index) = 0 THEN
        SET @ddl = p_ddl;
        PREPARE s FROM @ddl; EXECUTE s; DEALLOCATE PREPARE s;
    END IF;
END$$
DELIMITER ;

CALL add_index_if_absent('biz_diary', 'idx_user_log_date',
    'ALTER TABLE biz_diary ADD INDEX idx_user_log_date (user_id, log_date)');
CALL add_index_if_absent('biz_diary', 'idx_user_subject',
    'ALTER TABLE biz_diary ADD INDEX idx_user_subject (user_id, subject_id)');
CALL add_index_if_absent('sys_user', 'idx_parent_id',
    'ALTER TABLE sys_user ADD INDEX idx_parent_id (parent_id)');

DROP PROCEDURE IF EXISTS add_index_if_absent;

-- =============================================
-- 3. 学科字典表
-- =============================================
CREATE TABLE IF NOT EXISTS biz_subject (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    name        VARCHAR(30) NOT NULL COMMENT '学科名称',
    color       VARCHAR(20) NOT NULL DEFAULT '#4f8cff' COMMENT '主题色（前端直接使用）',
    icon        VARCHAR(20) DEFAULT NULL COMMENT '图标（emoji 或图标名）',
    sort        INT         NOT NULL DEFAULT 0 COMMENT '排序号，越小越靠前',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT     NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_subject_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学科字典表';

-- =============================================
-- 4. 今日任务表（作业清单）
-- =============================================
CREATE TABLE IF NOT EXISTS biz_task (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id     BIGINT       NOT NULL COMMENT '用户ID（学生）',
    subject_id  BIGINT       DEFAULT NULL COMMENT '学科ID',
    title       VARCHAR(100) NOT NULL COMMENT '任务标题',
    detail      VARCHAR(500) DEFAULT NULL COMMENT '任务说明',
    due_date    DATE         NOT NULL COMMENT '截止日期（通常为当天）',
    status      TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0-待办 1-已完成',
    priority    TINYINT      NOT NULL DEFAULT 2 COMMENT '优先级：1-高 2-中 3-低',
    finish_time DATETIME     DEFAULT NULL COMMENT '完成时间',
    reward_star INT          NOT NULL DEFAULT 1 COMMENT '完成可获得星星数',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (id),
    KEY idx_user_due_date (user_id, due_date),
    KEY idx_user_status (user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习任务表';

-- =============================================
-- 5. 学科字典初始化（小学低年级常用学科）
--    用 INSERT ... ON DUPLICATE KEY UPDATE 保证可重复执行
-- =============================================
INSERT INTO biz_subject (name, color, icon, sort) VALUES
('语文',   '#ff7a45', '📖', 10),
('数学',   '#4f8cff', '🔢', 20),
('英语',   '#52c41a', '🔤', 30),
('科学',   '#13c2c2', '🔬', 40),
('道德与法治', '#9254de', '🤝', 50),
('体育',   '#fa8c16', '⚽', 60),
('美术',   '#eb2f96', '🎨', 70),
('音乐',   '#2f54eb', '🎵', 80),
('劳动',   '#a0d911', '🧹', 90),
('阅读',   '#d48806', '📚', 100)
ON DUPLICATE KEY UPDATE color = VALUES(color), icon = VALUES(icon), sort = VALUES(sort);

-- =============================================
-- 6. 存量数据回填
-- =============================================

-- 日记表回填学习日期（历史数据用创建日期）
UPDATE biz_diary SET log_date = DATE(create_time) WHERE log_date IS NULL AND deleted = 0;

-- 存量用户默认为学生角色
UPDATE sys_user SET role = 'student' WHERE role IS NULL OR role = '';

-- =============================================
-- 说明：本脚本只做增量，不删除任何表和数据。
-- 新建库请使用同目录下的 schema.sql（v3 全量脚本）。
-- =============================================