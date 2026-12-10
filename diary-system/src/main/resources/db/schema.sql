-- =============================================
-- 小学生学习工作台（家庭版）+ 教资备考 数据库初始化脚本 v4
-- 数据库：MySQL 8.0+
-- 字符集：utf8mb4
-- 说明：本脚本为全量初始化，开头会 DROP TABLE。
--       已有数据的库请勿执行本脚本，
--       改用同目录下的 upgrade_v3_study.sql / upgrade_v4_exam.sql 做增量升级。
-- =============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS diary_system
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE diary_system;

-- =============================================
-- 用户表
-- =============================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    username    VARCHAR(50)  NOT NULL COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT '密码（BCrypt加密）',
    nickname    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    email       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    avatar      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    role        VARCHAR(20)  NOT NULL DEFAULT 'student' COMMENT '角色：student-学生 parent-家长',
    grade       VARCHAR(20)  DEFAULT NULL COMMENT '年级，如 二年级/三年级',
    parent_id   BIGINT       DEFAULT NULL COMMENT '所属家长ID（学生账号填写）',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    KEY idx_email (email),
    KEY idx_parent_id (parent_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =============================================
-- 学科字典表
-- =============================================
DROP TABLE IF EXISTS biz_subject;
CREATE TABLE biz_subject (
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
-- 学习日志表（由原日记表演化，原字段全部保留）
-- =============================================
DROP TABLE IF EXISTS biz_diary;
CREATE TABLE biz_diary (
    id            BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id       BIGINT        NOT NULL COMMENT '用户ID',
    title         VARCHAR(100)  NOT NULL COMMENT '日志标题',
    content       TEXT          NOT NULL COMMENT '日志内容',
    mood          TINYINT       DEFAULT NULL COMMENT '心情标签：1-开心 2-平静 3-难过 4-愤怒 5-其他',
    weather       VARCHAR(20)   DEFAULT NULL COMMENT '天气',
    work_done     TEXT          DEFAULT NULL COMMENT '今日完成',
    plan_next     TEXT          DEFAULT NULL COMMENT '明日计划',
    hours         DECIMAL(4,1)  DEFAULT NULL COMMENT '投入工时（小时）',
    tags          VARCHAR(100)  DEFAULT NULL COMMENT '标签，多个用英文逗号分隔',
    is_top        TINYINT       NOT NULL DEFAULT 0 COMMENT '是否置顶：0-否 1-是',
    log_date      DATE          DEFAULT NULL COMMENT '学习日期（为空则按创建时间计算）',
    subject_id    BIGINT        DEFAULT NULL COMMENT '学科ID',
    study_minutes INT           DEFAULT NULL COMMENT '学习时长（分钟）',
    create_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted       TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_user_create_time (user_id, create_time),
    KEY idx_user_log_date (user_id, log_date),
    KEY idx_user_subject (user_id, subject_id),
    KEY idx_user_mood (user_id, mood),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学习日志表';

-- =============================================
-- 学习任务表（作业清单）
-- =============================================
DROP TABLE IF EXISTS biz_task;
CREATE TABLE biz_task (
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
-- 学科字典初始化
-- =============================================
INSERT INTO biz_subject (name, color, icon, sort) VALUES
('语文',       '#ff7a45', '📖', 10),
('数学',       '#4f8cff', '🔢', 20),
('英语',       '#52c41a', '🔤', 30),
('科学',       '#13c2c2', '🔬', 40),
('道德与法治', '#9254de', '🤝', 50),
('体育',       '#fa8c16', '⚽', 60),
('美术',       '#eb2f96', '🎨', 70),
('音乐',       '#2f54eb', '🎵', 80),
('劳动',       '#a0d911', '🧹', 90),
('阅读',       '#d48806', '📚', 100);

-- =============================================
-- 初始化测试数据
-- 密码：123456（BCrypt加密）
-- 家庭版示例：parent 为家长，xiaoming/xiaohong 为二、三年级学生
-- =============================================
INSERT INTO sys_user (username, password, nickname, email, role, grade, parent_id, status) VALUES
('parent',   '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '家长', 'parent@example.com', 'parent',  NULL, NULL, 1),
('xiaoming', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '小明', 'xm@example.com',     'student', '二年级', 1, 1),
('xiaohong', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '小红', 'xh@example.com',     'student', '三年级', 1, 1);

-- 示例学习日志（user_id=2 为小明，user_id=3 为小红）
INSERT INTO biz_diary (user_id, title, content, mood, weather, work_done, plan_next, study_minutes, log_date, subject_id, tags, is_top) VALUES
(2, '今天的数学课', '今天学了两位数加法，老师夸我算得快。', 1, '晴', '完成数学练习册第 12 页', '复习进位加法', 40, CURDATE(), 2, '数学,口算', 1),
(2, '背古诗', '背会了《静夜思》，还知道了李白是唐朝诗人。', 2, '多云', '背诵古诗一首', '再背一首《春晓》', 25, CURDATE(), 1, '语文,背诵', 0),
(3, '英语单词打卡', '今天记住了 8 个新单词，apple、banana 都会读了。', 1, '晴', '默写 8 个单词', '预习下一单元', 30, CURDATE(), 3, '英语,单词', 0);

-- 示例任务（user_id=2 小明，user_id=3 小红）
INSERT INTO biz_task (user_id, subject_id, title, detail, due_date, status, priority, reward_star) VALUES
(2, 2, '数学练习册 P12', '两位数加法，共 20 题', CURDATE(), 1, 1, 2),
(2, 1, '背诵《静夜思》', '会背并默写', CURDATE(), 1, 2, 1),
(2, 10, '亲子阅读 20 分钟', '和爸爸一起读绘本', CURDATE(), 0, 2, 1),
(3, 3, '默写 8 个英语单词', 'apple / banana / cat ...', CURDATE(), 1, 1, 2),
(3, 2, '口算 50 题', '限时 10 分钟', CURDATE(), 0, 1, 2),
(3, 1, '写一篇日记', '不少于 100 字', CURDATE(), 0, 2, 1);

-- =============================================
-- 教资备考模块（v4）
-- 对应 Excel 01_总览 / 02_每日打卡 / 04_背诵追踪 / 05_模考记录 / 06_资料清单
-- 表：biz_exam_plan / biz_exam_recall / biz_exam_mock / biz_exam_material
-- =============================================

DROP TABLE IF EXISTS biz_exam_plan;
CREATE TABLE biz_exam_plan (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id      BIGINT       NOT NULL COMMENT '用户ID（备考人）',
    seq          INT          NOT NULL COMMENT '序号（第几天，从1开始）',
    plan_date    DATE         NOT NULL COMMENT '计划日期',
    weekday      VARCHAR(10)  DEFAULT NULL COMMENT '星期',
    stage        VARCHAR(30)  DEFAULT NULL COMMENT '阶段，如 阶段1 基础筑基',
    subject      VARCHAR(20)  DEFAULT NULL COMMENT '科目：科一/科二/复盘·模考/笔试',
    content      VARCHAR(1000) DEFAULT NULL COMMENT '当日任务（按此执行）',
    plan_hours   DECIMAL(4,1) NOT NULL DEFAULT 1.5 COMMENT '计划时长（小时）',
    done         TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0-未开始 1-完成 2-未完成',
    actual_hours DECIMAL(4,1) DEFAULT NULL COMMENT '实际时长（小时）',
    note         VARCHAR(500) DEFAULT NULL COMMENT '复盘笔记/卡点',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_seq (user_id, seq),
    KEY idx_user_plan_date (user_id, plan_date),
    KEY idx_user_stage (user_id, stage)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教资备考计划表';

-- =============================================
-- 2. 背诵追踪表（对应 Excel 04_背诵追踪，40 条）
--    第 1-2-4-7 天滚动复盘，掌握度 A/B/C
-- =============================================
DROP TABLE IF EXISTS biz_exam_recall;
CREATE TABLE biz_exam_recall (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id      BIGINT       NOT NULL COMMENT '用户ID（备考人）',
    seq          INT          NOT NULL COMMENT '序号',
    module       VARCHAR(50)  DEFAULT NULL COMMENT '模块，如 教育基础',
    content      VARCHAR(300) DEFAULT NULL COMMENT '背诵要点',
    suggest_week VARCHAR(20)  DEFAULT NULL COMMENT '建议首背周',
    first_date   DATE         DEFAULT NULL COMMENT '首背日期',
    review2_date DATE         DEFAULT NULL COMMENT '第2天复盘日期',
    review4_date DATE         DEFAULT NULL COMMENT '第4天复盘日期',
    review7_date DATE         DEFAULT NULL COMMENT '第7天复盘日期',
    mastery      VARCHAR(5)   DEFAULT NULL COMMENT '掌握度：A/B/C',
    note         VARCHAR(300) DEFAULT NULL COMMENT '备注',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_seq (user_id, seq)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教资背诵追踪表';

-- =============================================
-- 3. 模考记录表（对应 Excel 05_模考记录，10 条）
-- =============================================
DROP TABLE IF EXISTS biz_exam_mock;
CREATE TABLE biz_exam_mock (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id      BIGINT       NOT NULL COMMENT '用户ID（备考人）',
    seq          INT          NOT NULL COMMENT '序号',
    mock_type    VARCHAR(10)  DEFAULT NULL COMMENT '类型：真题/模考',
    paper        VARCHAR(100) DEFAULT NULL COMMENT '卷别 / 内容',
    exam_date    DATE         DEFAULT NULL COMMENT '考试日期',
    score1       DECIMAL(5,1) DEFAULT NULL COMMENT '科一得分',
    score2       DECIMAL(5,1) DEFAULT NULL COMMENT '科二得分',
    handwritten  TINYINT      NOT NULL DEFAULT 0 COMMENT '大题是否手写：0-否 1-是',
    problem      VARCHAR(500) DEFAULT NULL COMMENT '主要问题（丢分点）',
    next_action  VARCHAR(500) DEFAULT NULL COMMENT '下一步动作',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_seq (user_id, seq)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教资模考记录表';

-- =============================================
-- 4. 备考资料清单表（对应 Excel 06_资料清单，15 条）
--    类别：免费/必买/可选/不买
-- =============================================
DROP TABLE IF EXISTS biz_exam_material;
CREATE TABLE biz_exam_material (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id      BIGINT       NOT NULL COMMENT '用户ID（备考人）',
    seq          INT          NOT NULL COMMENT '序号',
    category     VARCHAR(10)  DEFAULT NULL COMMENT '类别：免费/必买/可选/不买',
    name         VARCHAR(100) DEFAULT NULL COMMENT '资料名称',
    purpose      VARCHAR(200) DEFAULT NULL COMMENT '用途',
    channel      VARCHAR(500) DEFAULT NULL COMMENT '获取渠道（网址/搜索词）',
    price_min    DECIMAL(6,2) DEFAULT NULL COMMENT '参考价下限（元）',
    price_max    DECIMAL(6,2) DEFAULT NULL COMMENT '参考价上限（元）',
    status       VARCHAR(10)  DEFAULT NULL COMMENT '状态：待办/已办',
    note         VARCHAR(300) DEFAULT NULL COMMENT '备注',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_seq (user_id, seq)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教资备考资料清单表';

-- =============================================
-- 5. 种子数据：备考计划 102 条（user_id 动态取 parent 账号，避免硬编码）
--    使用 INSERT IGNORE，重复执行不会覆盖已打过的卡
--    先解析家长账号 ID：parent 不一定是 id=1，不能硬编码
-- =============================================
SET @parent_id = (SELECT id FROM sys_user WHERE username = 'parent' ORDER BY id LIMIT 1);
SET @parent_id = IFNULL(@parent_id, (SELECT id FROM sys_user WHERE role = 'parent' ORDER BY id LIMIT 1));

INSERT IGNORE INTO biz_exam_plan
(user_id, seq, plan_date, weekday, stage, subject, content, plan_hours) VALUES
(@parent_id, 1, '2026-12-02', '周三', '阶段1 基础筑基', '科一', '【科一】职业理念·教育观（材料题必考）｜讲义精读+标记考点 45min → 章节选择题 30min → 模板/素材 15min', 1.5),
(@parent_id, 2, '2026-12-03', '周四', '阶段1 基础筑基', '科二', '【科二】教育基础·教育的产生与发展｜理解原理 45min → 简答关键词 30min → 滚动复盘 15min', 1.5),
(@parent_id, 3, '2026-12-04', '周五', '阶段1 基础筑基', '科一', '【科一】职业理念·学生观｜讲义精读+标记考点 45min → 章节选择题 30min → 模板/素材 15min', 1.5),
(@parent_id, 4, '2026-12-05', '周六', '阶段1 基础筑基', '科二', '【科二】教育基础·教育学代表人物与著作｜理解原理 45min → 简答关键词 30min → 滚动复盘 15min', 1.5),
(@parent_id, 5, '2026-12-06', '周日', '阶段1 基础筑基', '复盘/模考', '【复盘】本周复盘：错题整理 + 科二简答1-5 首背（关键词版）', 1.5),
(@parent_id, 6, '2026-12-07', '周一', '阶段1 基础筑基', '科一', '【科一】教师职业道德规范（三爱两人一终身）｜讲义精读+标记考点 45min → 章节选择题 30min → 模板/素材 15min', 1.5),
(@parent_id, 7, '2026-12-08', '周二', '阶段1 基础筑基', '科二', '【科二】学生指导·小学生身心发展规律｜理解原理 45min → 简答关键词 30min → 滚动复盘 15min', 1.5),
(@parent_id, 8, '2026-12-09', '周三', '阶段1 基础筑基', '科一', '【科一】教育法律法规·教育法与义务教育法｜讲义精读+标记考点 45min → 章节选择题 30min → 模板/素材 15min', 1.5),
(@parent_id, 9, '2026-12-10', '周四', '阶段1 基础筑基', '科二', '【科二】学生指导·认知发展（注意/记忆/思维）｜理解原理 45min → 简答关键词 30min → 滚动复盘 15min', 1.5),
(@parent_id, 10, '2026-12-11', '周五', '阶段1 基础筑基', '科一', '【科一】教育法律法规·教师法与未成年人保护法｜讲义精读+标记考点 45min → 章节选择题 30min → 模板/素材 15min', 1.5),
(@parent_id, 11, '2026-12-12', '周六', '阶段1 基础筑基', '科二', '【科二】学生指导·学习心理与学习动机｜理解原理 45min → 简答关键词 30min → 滚动复盘 15min', 1.5),
(@parent_id, 12, '2026-12-13', '周日', '阶段1 基础筑基', '复盘/模考', '【复盘】阶段小测：科一+科二选择题各 50 题限时刷 + 错题登记', 1.5),
(@parent_id, 13, '2026-12-14', '周一', '阶段1 基础筑基', '科一', '【科一】教育法律法规·学生伤害事故处理｜讲义精读+标记考点 45min → 章节选择题 30min → 模板/素材 15min', 1.5),
(@parent_id, 14, '2026-12-15', '周二', '阶段1 基础筑基', '科二', '【科二】学生指导·心理健康与个别差异｜理解原理 45min → 简答关键词 30min → 滚动复盘 15min', 1.5),
(@parent_id, 15, '2026-12-16', '周三', '阶段1 基础筑基', '科一', '【科一】教师基本能力·逻辑推理｜讲义精读+标记考点 45min → 章节选择题 30min → 模板/素材 15min', 1.5),
(@parent_id, 16, '2026-12-17', '周四', '阶段1 基础筑基', '科二', '【科二】班级管理·班主任工作与班队活动｜理解原理 45min → 简答关键词 30min → 滚动复盘 15min', 1.5),
(@parent_id, 17, '2026-12-18', '周五', '阶段1 基础筑基', '科一', '【科一】教师基本能力·信息处理｜讲义精读+标记考点 45min → 章节选择题 30min → 模板/素材 15min', 1.5),
(@parent_id, 18, '2026-12-19', '周六', '阶段1 基础筑基', '科二', '【科二】德育·德育原则（材料题高频）｜理解原理 45min → 简答关键词 30min → 滚动复盘 15min', 1.5),
(@parent_id, 19, '2026-12-20', '周日', '阶段1 基础筑基', '复盘/模考', '【复盘】本周复盘：法条错题重刷 + 简答6-12 首背', 1.5),
(@parent_id, 20, '2026-12-21', '周一', '阶段1 基础筑基', '科一', '【科一】文化素养·历史与传统文化（快速过，不死背）｜讲义精读+标记考点 45min → 章节选择题 30min → 模板/素材 15min', 1.5),
(@parent_id, 21, '2026-12-22', '周二', '阶段1 基础筑基', '科二', '【科二】德育·德育方法与途径｜理解原理 45min → 简答关键词 30min → 滚动复盘 15min', 1.5),
(@parent_id, 22, '2026-12-23', '周三', '阶段1 基础筑基', '科一', '【科一】文化素养·科技与文学（快速过）｜讲义精读+标记考点 45min → 章节选择题 30min → 模板/素材 15min', 1.5),
(@parent_id, 23, '2026-12-24', '周四', '阶段1 基础筑基', '科二', '【科二】教学实施·教学原则（材料题高频）｜理解原理 45min → 简答关键词 30min → 滚动复盘 15min', 1.5),
(@parent_id, 24, '2026-12-25', '周五', '阶段1 基础筑基', '科一', '【科一】写作·议论文结构与本论写法｜讲义精读+标记考点 45min → 章节选择题 30min → 模板/素材 15min', 1.5),
(@parent_id, 25, '2026-12-26', '周六', '阶段1 基础筑基', '科二', '【科二】教学实施·教学方法与课堂组织｜理解原理 45min → 简答关键词 30min → 滚动复盘 15min', 1.5),
(@parent_id, 26, '2026-12-27', '周日', '阶段1 基础筑基', '复盘/模考', '【复盘】阶段1收尾：整理三观+师德+德育+教学原则四张模板，写进模板本', 1.5),
(@parent_id, 27, '2026-12-28', '周一', '阶段1 基础筑基', '科一', '【科一】写作·教育素材积累（因材施教/数学思维/学困生）｜讲义精读+标记考点 45min → 章节选择题 30min → 模板/素材 15min', 1.5),
(@parent_id, 28, '2026-12-29', '周二', '阶段1 基础筑基', '科二', '【科二】教学设计·教案模板抄写（目标/重难点/过程/板书）｜理解原理 45min → 简答关键词 30min → 滚动复盘 15min', 1.5),
(@parent_id, 29, '2026-12-30', '周三', '阶段1 基础筑基', '科一', '【科一】材料分析·三观模板默写｜讲义精读+标记考点 45min → 章节选择题 30min → 模板/素材 15min', 1.5),
(@parent_id, 30, '2026-12-31', '周四', '阶段1 基础筑基', '科二', '【科二】教学设计·教案1《认识长方形和正方形》｜理解原理 45min → 简答关键词 30min → 滚动复盘 15min', 1.5),
(@parent_id, 31, '2027-01-01', '周五', '阶段1 基础筑基', '科一', '【科一】材料分析·师德模板默写｜讲义精读+标记考点 45min → 章节选择题 30min → 模板/素材 15min', 1.5),
(@parent_id, 32, '2027-01-02', '周六', '阶段1 基础筑基', '科二', '【科二】教案1复盘修改｜理解原理 45min → 简答关键词 30min → 滚动复盘 15min', 1.5),
(@parent_id, 33, '2027-01-03', '周日', '阶段1 基础筑基', '复盘/模考', '【复盘】元旦：科一真题单选第1套试水 + 错题登记（不计时）', 1.5),
(@parent_id, 34, '2027-01-04', '周一', '阶段2 强化刷题', '科一', '【科一】真题单选第1套 + 错题复盘｜主体任务 45min → 真题/练习 30min → 复盘补模板 15min', 1.5),
(@parent_id, 35, '2027-01-05', '周二', '阶段2 强化刷题', '科二', '【科二】真题单选第1套 + 错题复盘｜主体任务 45min → 真题/简答 30min → 复盘 15min', 1.5),
(@parent_id, 36, '2027-01-06', '周三', '阶段2 强化刷题', '科一', '【科一】真题材料分析第1套（手写，套模板）｜主体任务 45min → 真题/练习 30min → 复盘补模板 15min', 1.5),
(@parent_id, 37, '2027-01-07', '周四', '阶段2 强化刷题', '科二', '【科二】简答高频 1-10 首背｜主体任务 45min → 真题/简答 30min → 复盘 15min', 1.5),
(@parent_id, 38, '2027-01-08', '周五', '阶段2 强化刷题', '科一', '【科一】作文限时第1篇（800字，手写）｜主体任务 45min → 真题/练习 30min → 复盘补模板 15min', 1.5),
(@parent_id, 39, '2027-01-09', '周六', '阶段2 强化刷题', '科二', '【科二】简答高频 11-20 首背｜主体任务 45min → 真题/简答 30min → 复盘 15min', 1.5),
(@parent_id, 40, '2027-01-10', '周日', '阶段2 强化刷题', '复盘/模考', '【复盘】科二整套真题限时模考（90min，简答+材料+教案全部手写）', 1.5),
(@parent_id, 41, '2027-01-11', '周一', '阶段2 强化刷题', '科一', '【科一】真题单选第2套 + 错题复盘｜主体任务 45min → 真题/练习 30min → 复盘补模板 15min', 1.5),
(@parent_id, 42, '2027-01-12', '周二', '阶段2 强化刷题', '科二', '【科二】教学设计·教案2《分数的初步认识》｜主体任务 45min → 真题/简答 30min → 复盘 15min', 1.5),
(@parent_id, 43, '2027-01-13', '周三', '阶段2 强化刷题', '科一', '【科一】真题材料分析第2套（手写）｜主体任务 45min → 真题/练习 30min → 复盘补模板 15min', 1.5),
(@parent_id, 44, '2027-01-14', '周四', '阶段2 强化刷题', '科二', '【科二】德育材料分析专练｜主体任务 45min → 真题/简答 30min → 复盘 15min', 1.5),
(@parent_id, 45, '2027-01-15', '周五', '阶段2 强化刷题', '科一', '【科一】文化素养错题补漏（只刷题不看书）｜主体任务 45min → 真题/练习 30min → 复盘补模板 15min', 1.5),
(@parent_id, 46, '2027-01-16', '周六', '阶段2 强化刷题', '科二', '【科二】教学原则材料分析专练｜主体任务 45min → 真题/简答 30min → 复盘 15min', 1.5),
(@parent_id, 47, '2027-01-17', '周日', '阶段2 强化刷题', '复盘/模考', '【复盘】简答滚动复盘（1-20回顾）+ 错题本二次整理', 1.5),
(@parent_id, 48, '2027-01-18', '周一', '阶段2 强化刷题', '科一', '【科一】作文限时第2篇（手写）｜主体任务 45min → 真题/练习 30min → 复盘补模板 15min', 1.5),
(@parent_id, 49, '2027-01-19', '周二', '阶段2 强化刷题', '科二', '【科二】简答高频 21-30 首背｜主体任务 45min → 真题/简答 30min → 复盘 15min', 1.5),
(@parent_id, 50, '2027-01-20', '周三', '阶段2 强化刷题', '科一', '【科一】真题单选第3套 + 错题｜主体任务 45min → 真题/练习 30min → 复盘补模板 15min', 1.5),
(@parent_id, 51, '2027-01-21', '周四', '阶段2 强化刷题', '科二', '【科二】真题简答+材料第2套｜主体任务 45min → 真题/简答 30min → 复盘 15min', 1.5),
(@parent_id, 52, '2027-01-22', '周五', '阶段2 强化刷题', '科一', '【科一】真题材料分析第3套｜主体任务 45min → 真题/练习 30min → 复盘补模板 15min', 1.5),
(@parent_id, 53, '2027-01-23', '周六', '阶段2 强化刷题', '科二', '【科二】教学设计·教案3《两位数乘一位数》｜主体任务 45min → 真题/简答 30min → 复盘 15min', 1.5),
(@parent_id, 54, '2027-01-24', '周日', '阶段2 强化刷题', '复盘/模考', '【复盘】科一整套真题限时模考（含作文计时）', 1.5),
(@parent_id, 55, '2027-01-25', '周一', '阶段3 冲刺模考', '科一', '【科一】三观+师德模板限时默写（15分钟）｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 56, '2027-01-26', '周二', '阶段3 冲刺模考', '科二', '【科二】简答高频 31-40 首背｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 57, '2027-01-27', '周三', '阶段3 冲刺模考', '科一', '【科一】真题单选第4套 + 错题｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 58, '2027-01-28', '周四', '阶段3 冲刺模考', '科二', '【科二】教学实施材料分析专练｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 59, '2027-01-29', '周五', '阶段3 冲刺模考', '科一', '【科一】作文素材成句训练｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 60, '2027-01-30', '周六', '阶段3 冲刺模考', '科二', '【科二】教案模板5分钟搭框架训练｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 61, '2027-01-31', '周日', '阶段3 冲刺模考', '复盘/模考', '【复盘】科二整套真题限时模考（预留40min写教案）', 1.5),
(@parent_id, 62, '2027-02-01', '周一', '阶段3 冲刺模考', '科一', '【科一】真题单选第5套 + 错题｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 63, '2027-02-02', '周二', '阶段3 冲刺模考', '科二', '【科二】简答二轮复习 1-20｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 64, '2027-02-03', '周三', '阶段3 冲刺模考', '科一', '【科一】真题材料分析第4套｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 65, '2027-02-04', '周四', '阶段3 冲刺模考', '科二', '【科二】简答二轮复习 21-40｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 66, '2027-02-05', '周五', '阶段3 冲刺模考', '科一', '【科一】高频法条复盘（义务教育法/教师法/未保法）｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 67, '2027-02-06', '周六', '阶段3 冲刺模考', '科二', '【科二】真题材料分析第3套｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 68, '2027-02-07', '周日', '阶段3 冲刺模考', '复盘/模考', '【复盘】简答+模板默写抽查（闭卷，限时）', 1.5),
(@parent_id, 69, '2027-02-08', '周一', '阶段3 冲刺模考', '科一', '【科一】作文限时第3篇（手写）｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 70, '2027-02-09', '周二', '阶段3 冲刺模考', '科二', '【科二】教学设计三篇教案复习（重写导入与提问）｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 71, '2027-02-10', '周三', '阶段3 冲刺模考', '科一', '【科一】真题错题重刷｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 72, '2027-02-11', '周四', '阶段3 冲刺模考', '科二', '【科二】小学生心理易错点复盘｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 73, '2027-02-12', '周五', '阶段3 冲刺模考', '科一', '【科一】打磨作文万能开头结尾各2套｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 74, '2027-02-13', '周六', '阶段3 冲刺模考', '科二', '【科二】真题简答第3套｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 75, '2027-02-14', '周日', '阶段3 冲刺模考', '复盘/模考', '【复盘】整套限时模考：科一+科二分时段完成，严格计时', 1.5),
(@parent_id, 76, '2027-02-15', '周一', '阶段3 冲刺模考', '科一', '【科一】真题材料分析第5套｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 77, '2027-02-16', '周二', '阶段3 冲刺模考', '科二', '【科二】简答三轮抽查｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 78, '2027-02-17', '周三', '阶段3 冲刺模考', '科一', '【科一】文化素养刷题（只刷不背）｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 79, '2027-02-18', '周四', '阶段3 冲刺模考', '科二', '【科二】德育+教学原则大题模板默写｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 80, '2027-02-19', '周五', '阶段3 冲刺模考', '科一', '【科一】真题整套重做错题｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 81, '2027-02-20', '周六', '阶段3 冲刺模考', '科二', '【科二】真题整套重做错题｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 82, '2027-02-21', '周日', '阶段3 冲刺模考', '复盘/模考', '【复盘】整套限时模考（第3次）', 1.5),
(@parent_id, 83, '2027-02-22', '周一', '阶段3 冲刺模考', '科一', '【科一】作文限时第4篇（手写）｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 84, '2027-02-23', '周二', '阶段3 冲刺模考', '科二', '【科二】教学设计·教案4《角的初步认识》｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 85, '2027-02-24', '周三', '阶段3 冲刺模考', '科一', '【科一】真题单选第6套 + 错题｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 86, '2027-02-25', '周四', '阶段3 冲刺模考', '科二', '【科二】简答抗遗忘抽查｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 87, '2027-02-26', '周五', '阶段3 冲刺模考', '科一', '【科一】模板本通读一遍｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 88, '2027-02-27', '周六', '阶段3 冲刺模考', '科二', '【科二】材料分析答题话术打磨｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 89, '2027-02-28', '周日', '阶段3 冲刺模考', '复盘/模考', '【复盘】整套限时模考（第4次）', 1.5),
(@parent_id, 90, '2027-03-01', '周一', '阶段3 冲刺模考', '科一', '【科一】错题本通读｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 91, '2027-03-02', '周二', '阶段3 冲刺模考', '科二', '【科二】简答四轮抽查｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 92, '2027-03-03', '周三', '阶段3 冲刺模考', '科一', '【科一】作文提纲速写3个（各10分钟）｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 93, '2027-03-04', '周四', '阶段3 冲刺模考', '科二', '【科二】教案模板默写（不看原件）｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 94, '2027-03-05', '周五', '阶段3 冲刺模考', '科一', '【科一】考前清单核对（证件/文具/考场）｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 95, '2027-03-06', '周六', '阶段3 冲刺模考', '科二', '【科二】易混点对比表（德育原则vs教学原则）｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 96, '2027-03-07', '周日', '阶段3 冲刺模考', '复盘/模考', '【复盘】最后一次整套模考（严格按考试时间）', 1.5),
(@parent_id, 97, '2027-03-08', '周一', '考前调整', '科一', '【科一】只看模板本+作文素材，不刷新题｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 98, '2027-03-09', '周二', '考前调整', '科二', '【科二】简答关键词速过（只看关键词）｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 99, '2027-03-10', '周三', '考前调整', '科一', '【科一】轻量刷题保持手感｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 100, '2027-03-11', '周四', '考前调整', '科二', '【科二】教案框架默写一遍｜限时训练 45min → 抽查/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 101, '2027-03-12', '周五', '考前调整', '科一', '【科一】考前状态调整，早睡｜限时训练 45min → 背诵/默写 30min → 错题与模板 15min', 1.5),
(@parent_id, 102, '2027-03-13', '周六', '考试', '笔试', '【考试日】上午科一 9:00-11:00｜下午科二 13:00-15:00，提前到场、证件齐全', 0);

-- =============================================
-- 6. 种子数据：背诵追踪 40 条
-- =============================================
INSERT IGNORE INTO biz_exam_recall
(user_id, seq, module, content, suggest_week) VALUES
(@parent_id, 1, '教育基础', '教育的产生与发展（起源学说）', '第1周'),
(@parent_id, 2, '教育基础', '教育学代表人物与核心观点', '第1周'),
(@parent_id, 3, '教育基础', '我国学制与课程类型', '第1周'),
(@parent_id, 4, '学生指导', '小学生身心发展规律与阶段特征', '第2周'),
(@parent_id, 5, '学生指导', '认知发展：注意、记忆、思维的特点', '第2周'),
(@parent_id, 6, '学生指导', '学习动机理论（内外动机、激发方法）', '第2周'),
(@parent_id, 7, '学生指导', '心理健康与个别差异（因材施教）', '第3周'),
(@parent_id, 8, '班级管理', '班主任工作内容与方法', '第3周'),
(@parent_id, 9, '德育', '德育原则（导向/疏导/知行统一/因材施教等）', '第3周'),
(@parent_id, 10, '德育', '德育方法与途径', '第4周'),
(@parent_id, 11, '教学实施', '教学原则（直观/启发性/循序渐进/因材施教等）', '第4周'),
(@parent_id, 12, '教学实施', '教学方法与课堂组织', '第4周'),
(@parent_id, 13, '教学设计', '教案结构：目标/重难点/过程/板书/作业', '第5周'),
(@parent_id, 14, '教学设计', '小学数学教案模板（认识类课型）', '第5周'),
(@parent_id, 15, '教学设计', '小学数学教案模板（计算类课型）', '第6周'),
(@parent_id, 16, '待补充', '按你的精简讲义补齐第 16 条高频简答', '自定'),
(@parent_id, 17, '待补充', '按你的精简讲义补齐第 17 条高频简答', '自定'),
(@parent_id, 18, '待补充', '按你的精简讲义补齐第 18 条高频简答', '自定'),
(@parent_id, 19, '待补充', '按你的精简讲义补齐第 19 条高频简答', '自定'),
(@parent_id, 20, '待补充', '按你的精简讲义补齐第 20 条高频简答', '自定'),
(@parent_id, 21, '待补充', '按你的精简讲义补齐第 21 条高频简答', '自定'),
(@parent_id, 22, '待补充', '按你的精简讲义补齐第 22 条高频简答', '自定'),
(@parent_id, 23, '待补充', '按你的精简讲义补齐第 23 条高频简答', '自定'),
(@parent_id, 24, '待补充', '按你的精简讲义补齐第 24 条高频简答', '自定'),
(@parent_id, 25, '待补充', '按你的精简讲义补齐第 25 条高频简答', '自定'),
(@parent_id, 26, '待补充', '按你的精简讲义补齐第 26 条高频简答', '自定'),
(@parent_id, 27, '待补充', '按你的精简讲义补齐第 27 条高频简答', '自定'),
(@parent_id, 28, '待补充', '按你的精简讲义补齐第 28 条高频简答', '自定'),
(@parent_id, 29, '待补充', '按你的精简讲义补齐第 29 条高频简答', '自定'),
(@parent_id, 30, '待补充', '按你的精简讲义补齐第 30 条高频简答', '自定'),
(@parent_id, 31, '待补充', '按你的精简讲义补齐第 31 条高频简答', '自定'),
(@parent_id, 32, '待补充', '按你的精简讲义补齐第 32 条高频简答', '自定'),
(@parent_id, 33, '待补充', '按你的精简讲义补齐第 33 条高频简答', '自定'),
(@parent_id, 34, '待补充', '按你的精简讲义补齐第 34 条高频简答', '自定'),
(@parent_id, 35, '待补充', '按你的精简讲义补齐第 35 条高频简答', '自定'),
(@parent_id, 36, '待补充', '按你的精简讲义补齐第 36 条高频简答', '自定'),
(@parent_id, 37, '待补充', '按你的精简讲义补齐第 37 条高频简答', '自定'),
(@parent_id, 38, '待补充', '按你的精简讲义补齐第 38 条高频简答', '自定'),
(@parent_id, 39, '待补充', '按你的精简讲义补齐第 39 条高频简答', '自定'),
(@parent_id, 40, '待补充', '按你的精简讲义补齐第 40 条高频简答', '自定');

-- =============================================
-- 7. 种子数据：模考记录 10 条
-- =============================================
INSERT IGNORE INTO biz_exam_mock
(user_id, seq, mock_type, paper) VALUES
(@parent_id, 1, '真题', '近5年真题·科一 第1套'),
(@parent_id, 2, '真题', '近5年真题·科二 第1套'),
(@parent_id, 3, '真题', '近5年真题·科一 第2套'),
(@parent_id, 4, '真题', '近5年真题·科二 第2套'),
(@parent_id, 5, '真题', '近5年真题·科一 第3套'),
(@parent_id, 6, '真题', '近5年真题·科二 第3套'),
(@parent_id, 7, '模考', '整套限时模考 第1次'),
(@parent_id, 8, '模考', '整套限时模考 第2次'),
(@parent_id, 9, '模考', '整套限时模考 第3次'),
(@parent_id, 10, '模考', '整套限时模考 第4次');

-- =============================================
-- 8. 种子数据：资料清单 15 条
-- =============================================
INSERT IGNORE INTO biz_exam_material
(user_id, seq, category, name, purpose, channel, price_min, price_max, status, note) VALUES
(@parent_id, 1, '免费', '考试大纲（科一+科二）', '核对讲义是否过时、确认考什么', '中小学教师资格考试官网 ntce.neea.edu.cn → 资料下载', NULL, NULL, '待办', '今天就下；先看大纲再买讲义'),
(@parent_id, 2, '免费', '人教版小学数学 1-6 年级教材 PDF', '教学设计题 + 面试试讲', '国家中小学智慧教育平台 basic.smartedu.cn → 电子教材 → 数学', NULL, NULL, '待办', '三、四、五年级优先'),
(@parent_id, 3, '免费', '刷题 APP（粉笔教师 / 一起考教师）', '通勤、午休刷选择题', '手机应用商店搜索，选“小学”学段', NULL, NULL, '待办', '只用免费题库，不买付费包'),
(@parent_id, 4, '免费', '学历证书电子备案表', '1 月笔试报名要上传', '学信网 chsi.com.cn → 学信档案 → 申请备案表 PDF', NULL, NULL, '待办', '12 月内办好，手机+网盘各存一份'),
(@parent_id, 5, '免费', '普通话报名信息', '认定前要拿到二乙证书', '搜“江苏 普通话水平测试 报名”，看所在市测试站场次', NULL, NULL, '待办', '12 月中旬留意，测试费另计约 50 元'),
(@parent_id, 6, '必买', '科一+科二 精简高频讲义', '每天 1.5h 的主书', '京东/淘宝/拼多多搜“小学教师资格证 重点笔记 精简版”，选 2026下 或 2027上 版本', 20, 50, '待办', '不要厚官方教材'),
(@parent_id, 7, '必买', '近 5 年小学教资笔试真题卷（纸质）', '周末模考、大题手写', '同上，搜“小学教师资格证 真题 试卷”，要带详细解析', 20, 40, '待办', '真题 > 一切模拟题'),
(@parent_id, 8, '必买', '科二简答高频汇总（关键词版）', '背诵主力，配 04 表', '同上，常与讲义打包出售', 10, 25, '待办', '只背关键词，不背全文'),
(@parent_id, 9, '必买', '本子 3 个', '模板本 / 错题本 / 教案作文本', '任意文具店', 10, 20, '待办', '模板本是考前唯一要看的本子'),
(@parent_id, 10, '可选', '教资标准答题卡（A3）', '冲刺模考练手，防作文写超', '淘宝搜“教师资格证 答题卡”', 10, 15, NULL, '1 月再买'),
(@parent_id, 11, '可选', '教育类作文素材册', '科一作文 50 分', '同上；也可用 APP 内免费素材替代', 10, 15, NULL, '可不买'),
(@parent_id, 12, '可选', '白底证件照（电子版）', '报名用', '自拍或照相馆，尺寸按公告像素要求', 0, 30, NULL, '不要用生活照裁'),
(@parent_id, 13, '不买', '厚官方教材全套', '—', '—', NULL, NULL, NULL, '内容杂，1.5h 啃不完'),
(@parent_id, 14, '不买', '同步练习册 / 模拟卷 / 押题卷', '—', '—', NULL, NULL, NULL, '真题足够，押题是智商税'),
(@parent_id, 15, '不买', '几千元笔试网课 / 面试保过班', '—', '—', NULL, NULL, NULL, '通过率靠真题+背诵，不靠保过');

-- =============================================
-- 注意：本脚本开头会 DROP TABLE，重跑会清空已有数据。
-- 如果数据库已经按旧版本创建过，请勿重跑本脚本，
-- 改用同目录下的 upgrade_v3_study.sql / upgrade_v4_exam.sql 做增量升级。
-- =============================================