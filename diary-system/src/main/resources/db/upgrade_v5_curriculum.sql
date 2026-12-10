-- =============================================
-- v5 增量升级：家庭学习工作台 - 教材域
-- 适用：语文（统编版）+ 数学（苏教版）二年级上下册
-- 执行：mysql -u root -p diary_system < upgrade_v5_curriculum.sql
-- 说明：本脚本可重复执行，字典类数据使用 INSERT IGNORE 去重
-- 注意：教材目录按通用版本整理，若学校实际版本有差异，直接改本文件后重跑即可
-- =============================================

-- =============================================
-- 1. 教材表：一本教材一行
-- =============================================
CREATE TABLE IF NOT EXISTS biz_textbook (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    subject_code VARCHAR(20)  NOT NULL COMMENT '学科编码：chinese/math',
    subject_id   BIGINT       DEFAULT NULL COMMENT '关联学科字典ID',
    grade        VARCHAR(20)  NOT NULL COMMENT '年级，如 二年级',
    semester     VARCHAR(10)  NOT NULL COMMENT '学期：上册/下册',
    publisher    VARCHAR(50)  NOT NULL COMMENT '版本：统编版/苏教版',
    edition      VARCHAR(20)  DEFAULT NULL COMMENT '教材年份版本',
    title        VARCHAR(100) NOT NULL COMMENT '教材名称',
    cover        VARCHAR(255) DEFAULT NULL COMMENT '封面地址',
    sort         INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted      TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_textbook (subject_code, grade, semester, publisher),
    KEY idx_subject_grade (subject_code, grade, semester)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教材表';

-- =============================================
-- 2. 单元表
-- =============================================
CREATE TABLE IF NOT EXISTS biz_textbook_unit (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    textbook_id BIGINT       NOT NULL COMMENT '教材ID',
    unit_no     INT          NOT NULL COMMENT '单元序号',
    title       VARCHAR(100) NOT NULL COMMENT '单元名称',
    theme       VARCHAR(200) DEFAULT NULL COMMENT '单元主题',
    objectives  VARCHAR(1000) DEFAULT NULL COMMENT '单元目标',
    sort        INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_unit (textbook_id, unit_no),
    KEY idx_textbook (textbook_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教材单元表';

-- =============================================
-- 3. 课时表：课文/识字/口语交际/语文园地/数学课时
-- =============================================
CREATE TABLE IF NOT EXISTS biz_textbook_lesson (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    unit_id     BIGINT        NOT NULL COMMENT '单元ID',
    lesson_no   VARCHAR(20)   NOT NULL COMMENT '课时序号，如 1 / 识字1',
    title       VARCHAR(100)  NOT NULL COMMENT '课时名称',
    lesson_type VARCHAR(20)   DEFAULT NULL COMMENT '类型：阅读/识字/口语交际/语文园地/计算/图形/综合',
    page_range  VARCHAR(30)   DEFAULT NULL COMMENT '页码区间',
    key_words   VARCHAR(1000) DEFAULT NULL COMMENT '重点字词/公式概念',
    key_points  VARCHAR(2000) DEFAULT NULL COMMENT '学习要点',
    difficulty  TINYINT       NOT NULL DEFAULT 2 COMMENT '难度：1-易 2-中 3-难',
    sort        INT           NOT NULL DEFAULT 0 COMMENT '排序号',
    create_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_lesson (unit_id, lesson_no),
    KEY idx_unit (unit_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='教材课时表';

-- =============================================
-- 4. 口算题库
-- =============================================
CREATE TABLE IF NOT EXISTS biz_oral_calc (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    textbook_id BIGINT       NOT NULL COMMENT '教材ID',
    unit_id     BIGINT       DEFAULT NULL COMMENT '单元ID',
    lesson_id   BIGINT       DEFAULT NULL COMMENT '课时ID',
    expression  VARCHAR(50)  NOT NULL COMMENT '算式，如 2×3',
    answer      VARCHAR(20)  NOT NULL COMMENT '答案，如 6 / 3余2',
    difficulty  TINYINT      NOT NULL DEFAULT 1 COMMENT '难度：1-易 2-中 3-难',
    sort        INT          NOT NULL DEFAULT 0 COMMENT '排序号',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除 1-已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_calc (textbook_id, expression),
    KEY idx_lesson (lesson_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='口算题库表';

-- =============================================
-- 5. 学生学习进度表：学生 × 课时
-- =============================================
CREATE TABLE IF NOT EXISTS biz_study_progress (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id         BIGINT       NOT NULL COMMENT '学生用户ID',
    textbook_id     BIGINT       NOT NULL COMMENT '教材ID',
    unit_id         BIGINT       NOT NULL COMMENT '单元ID',
    lesson_id       BIGINT       NOT NULL COMMENT '课时ID',
    status          TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0-未学 1-在学 2-已学 3-已掌握',
    mastery         VARCHAR(5)   DEFAULT NULL COMMENT '掌握度：A/B/C',
    study_minutes   INT          NOT NULL DEFAULT 0 COMMENT '累计学习分钟',
    last_study_date DATE         DEFAULT NULL COMMENT '最近学习日期',
    note            VARCHAR(500) DEFAULT NULL COMMENT '备注',
    operator_id     BIGINT       DEFAULT NULL COMMENT '最后操作人（家长代操作时记录）',
    create_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_lesson (user_id, lesson_id),
    KEY idx_user_textbook (user_id, textbook_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='学生学习进度表';

-- =============================================
-- 6. 口算练习记录表
-- =============================================
CREATE TABLE IF NOT EXISTS biz_oral_calc_record (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id          BIGINT       NOT NULL COMMENT '学生用户ID',
    textbook_id      BIGINT       DEFAULT NULL COMMENT '教材ID',
    unit_id          BIGINT       DEFAULT NULL COMMENT '单元ID',
    lesson_id        BIGINT       DEFAULT NULL COMMENT '课时ID',
    total            INT          NOT NULL DEFAULT 0 COMMENT '总题数',
    correct          INT          NOT NULL DEFAULT 0 COMMENT '正确题数',
    duration_seconds INT          NOT NULL DEFAULT 0 COMMENT '用时（秒）',
    wrong_list       VARCHAR(500) DEFAULT NULL COMMENT '错题，多个用英文逗号分隔',
    practice_date    DATE         NOT NULL COMMENT '练习日期',
    operator_id      BIGINT       DEFAULT NULL COMMENT '操作人',
    create_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_user_date (user_id, practice_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='口算练习记录表';

-- =============================================
-- 7. 教材初始化：二年级 语文统编版 / 数学苏教版 上下册
-- =============================================
SET @chinese_id = (SELECT id FROM biz_subject WHERE name = '语文' LIMIT 1);
SET @math_id    = (SELECT id FROM biz_subject WHERE name = '数学' LIMIT 1);

INSERT IGNORE INTO biz_textbook
(subject_code, subject_id, grade, semester, publisher, edition, title, sort) VALUES
('chinese', @chinese_id, '二年级', '上册', '统编版', '2024版', '语文 二年级上册（统编版）', 10),
('chinese', @chinese_id, '二年级', '下册', '统编版', '2024版', '语文 二年级下册（统编版）', 20),
('math',    @math_id,    '二年级', '上册', '苏教版', '2024版', '数学 二年级上册（苏教版）', 30),
('math',    @math_id,    '二年级', '下册', '苏教版', '2024版', '数学 二年级下册（苏教版）', 40);

SET @tb_cu = (SELECT id FROM biz_textbook WHERE subject_code='chinese' AND grade='二年级' AND semester='上册' LIMIT 1);
SET @tb_cd = (SELECT id FROM biz_textbook WHERE subject_code='chinese' AND grade='二年级' AND semester='下册' LIMIT 1);
SET @tb_mu = (SELECT id FROM biz_textbook WHERE subject_code='math' AND grade='二年级' AND semester='上册' LIMIT 1);
SET @tb_md = (SELECT id FROM biz_textbook WHERE subject_code='math' AND grade='二年级' AND semester='下册' LIMIT 1);

-- ---------------------------------------------
-- 7.1 语文上册 单元
-- ---------------------------------------------
INSERT IGNORE INTO biz_textbook_unit (textbook_id, unit_no, title, theme, objectives, sort) VALUES
(@tb_cu, 1, '第一单元', '大自然的秘密', '阅读课文，了解自然常识；学习生字新词；分角色朗读', 10),
(@tb_cu, 2, '第二单元', '识字', '在情境中识字，掌握数量词、树木与动物名称；背诵韵文', 20),
(@tb_cu, 3, '第三单元', '儿童生活', '学习讲述故事，体会人物情感；掌握生字词', 30),
(@tb_cu, 4, '第四单元', '家乡美景', '感受祖国山河之美；学习按顺序观察和介绍', 40),
(@tb_cu, 5, '第五单元', '思维方法', '读懂寓言，明白道理；分角色朗读', 50),
(@tb_cu, 6, '第六单元', '伟人故事', '了解革命传统与伟人故事；体会人物品质', 60),
(@tb_cu, 7, '第七单元', '想象', '展开想象，感受自然与童话之美', 70),
(@tb_cu, 8, '第八单元', '相处', '读懂故事，明白与人相处的道理', 80);

-- ---------------------------------------------
-- 7.2 语文下册 单元
-- ---------------------------------------------
INSERT IGNORE INTO biz_textbook_unit (textbook_id, unit_no, title, theme, objectives, sort) VALUES
(@tb_cd, 1, '第一单元', '春天', '感受春天的美景；学习生字新词；有感情朗读', 10),
(@tb_cd, 2, '第二单元', '关爱', '体会关爱之情；学习默读与想象', 20),
(@tb_cd, 3, '第三单元', '传统文化', '识字与传统文化；了解节日与汉字故事', 30),
(@tb_cd, 4, '第四单元', '童心', '展开想象，体会童真童趣', 40),
(@tb_cd, 5, '第五单元', '道理', '读懂寓言与故事，明白道理', 50),
(@tb_cd, 6, '第六单元', '自然', '了解自然与科学常识；积累词语', 60),
(@tb_cd, 7, '第七单元', '改变', '读懂童话，体会成长与改变', 70),
(@tb_cd, 8, '第八单元', '世界', '展开想象，了解神话与世界', 80);

-- ---------------------------------------------
-- 7.3 数学上册 单元
-- ---------------------------------------------
INSERT IGNORE INTO biz_textbook_unit (textbook_id, unit_no, title, theme, objectives, sort) VALUES
(@tb_mu, 1, '第一单元', '100以内的加法和减法（三）', '掌握连加、连减与加减混合运算', 10),
(@tb_mu, 2, '第二单元', '平行四边形的初步认识', '直观认识平行四边形与多边形', 20),
(@tb_mu, 3, '第三单元', '表内乘法（一）', '理解乘法意义，熟记2~6的乘法口诀', 30),
(@tb_mu, 4, '第四单元', '表内除法（一）', '理解除法意义，会用口诀求商', 40),
(@tb_mu, 5, '第五单元', '厘米和米', '认识长度单位，会测量线段', 50),
(@tb_mu, 6, '第六单元', '表内乘法和表内除法（二）', '熟记7~9的乘法口诀并求商', 60),
(@tb_mu, 7, '第七单元', '观察物体', '从不同位置观察物体', 70),
(@tb_mu, 8, '第八单元', '期末复习', '复习数与代数、图形与几何', 80);

-- ---------------------------------------------
-- 7.4 数学下册 单元
-- ---------------------------------------------
INSERT IGNORE INTO biz_textbook_unit (textbook_id, unit_no, title, theme, objectives, sort) VALUES
(@tb_md, 1, '第一单元', '有余数的除法', '理解余数，掌握有余数除法的计算', 10),
(@tb_md, 2, '第二单元', '时、分、秒', '认识时间单位，会计算经过的时间', 20),
(@tb_md, 3, '第三单元', '认识方向', '认识东南西北，会看平面图方向', 30),
(@tb_md, 4, '第四单元', '认识万以内的数', '认识千与万，会读写和比较数', 40),
(@tb_md, 5, '第五单元', '分米和毫米', '认识分米毫米，掌握单位换算', 50),
(@tb_md, 6, '第六单元', '两、三位数的加法和减法', '掌握两三位数加减法的笔算', 60),
(@tb_md, 7, '第七单元', '角的初步认识', '认识角、直角、锐角和钝角', 70),
(@tb_md, 8, '第八单元', '数据的收集和整理（一）', '会收集整理数据，认识统计表', 80),
(@tb_md, 9, '第九单元', '期末复习', '综合复习本学期内容', 90);

-- =============================================
-- 8. 语文上册 课时
-- =============================================
SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_cu AND unit_no=1);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '小蝌蚪找妈妈', '阅读', '生字：塘 脑 袋 灰 迎 阿 姨 宽 龟 顶 披 鼓；词语：池塘 脑袋 捕食 迎上去 阿姨 宽嘴巴 乌龟 头顶 披着 鼓着', '按“长出后腿—长出前腿—尾巴变短—变成青蛙”的顺序复述；分角色朗读；了解青蛙的生长过程', 2, 10),
(@u, '2', '我是什么', '阅读', '生字：晒 极 傍 越 滴 溪 奔 洋 冲 毁 屋 猜；词语：晒太阳 极小 傍晚 越来越 水滴 小溪 奔跑 海洋 冲毁 房屋', '了解水的三态变化；体会“我”的拟人写法；读好疑问句', 2, 20),
(@u, '3', '植物妈妈有办法', '阅读', '生字：法 如 脚 它 娃 毛 更 知 识 旅 备 纷；词语：办法 如果 脚丫 娃娃 皮毛 更加 知识 旅行 准备 纷纷', '了解蒲公英、苍耳、豌豆传播种子的方法；背诵课文；仿说句式', 2, 30),
(@u, '4', '口语交际：有趣的动物', '口语交际', '词语：有趣 动物 样子 习性', '说清楚动物的样子和习性；认真听别人说，不随意打断', 1, 40),
(@u, '5', '语文园地一', '语文园地', '词语：识字加油站 字词句运用', '积累词语；学习识字方法；练习写字', 1, 50),
(@u, '6', '快乐读书吧', '综合', '词语：童话 阅读 记录', '阅读《小鲤鱼跳龙门》等童话，做简单的阅读记录', 1, 60);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_cu AND unit_no=2);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '识字1', '场景歌', '识字', '生字：帆 艘 军 舰 稻 园 翠 队 铜 号；词语：帆船 一艘 军舰 稻田 花园 翠竹 队旗 铜号', '学习数量词搭配；朗读韵文；想象场景', 1, 10),
(@u, '识字2', '树之歌', '识字', '生字：梧 桐 枫 松 柏 装 桦 耐 守 疆 银 杉 化；词语：梧桐 枫树 松柏 木棉 桦树 耐寒 守卫 边疆 银杏 水杉 化石', '认识常见树木的特点；发现形声字规律；背诵儿歌', 2, 20),
(@u, '识字3', '拍手歌', '识字', '生字：雀 锦 雄 鹰 翔 雁 丛 深 猛 灵 休；词语：孔雀 锦鸡 雄鹰 飞翔 大雁 丛林 深处 猛虎 灵活 休息', '认识动物及特点；树立保护动物意识；按节奏拍手朗读', 1, 30),
(@u, '识字4', '田家四季歌', '识字', '生字：季 蝴 蝶 麦 苗 桑 肥 农 忙 归 戴 场 谷 粒；词语：四季 蝴蝶 麦苗 桑叶 肥壮 农事 忙碌 归来 戴斗笠 场院 谷粒', '了解四季农事；感受劳动之美；背诵课文', 2, 40),
(@u, '5', '语文园地二', '语文园地', '词语：部首 查字典', '学习部首查字法；积累词语', 2, 50);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_cu AND unit_no=3);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '4', '曹冲称象', '阅读', '生字：称 柱 底 杆 秤 砍 线 止 量 岁 船 然；词语：称象 柱子 到底 秤杆 砍树 画线 停止 重量 岁数 船舷 果然', '按“官员议论—曹冲说办法—称象过程”复述；体会曹冲的聪明；读好“到底”的语气', 2, 10),
(@u, '5', '玲玲的画', '阅读', '生字：玲 详 幅 评 奖 催 脏 报 纸 另 及 懒 糟；词语：详细 一幅画 评比 评奖 催促 弄脏 报纸 另外 来不及 懒洋洋 糟糕', '明白“只要肯动脑筋，坏事也能变成好事”；读好人物对话', 2, 20),
(@u, '6', '一封信', '阅读', '生字：封 削 锅 修 拾 件 圆 灯 珠 笔 结 束 期；词语：一封信 削土豆 锅子 修理 拾起 圆珠笔 台灯 结束 期待', '了解书信格式；体会露西思念爸爸的情感；分角色朗读', 2, 30),
(@u, '7', '妈妈睡了', '阅读', '生字：睡 梦 先 闭 脸 吸 发 觉 额 汗 透 弯；词语：睡梦 闭上 脸颊 呼吸 头发 发觉 额头 汗珠 透过 弯弯', '学习观察和描写；体会母子之情；读好长句子', 2, 40),
(@u, '8', '口语交际：做手工', '口语交际', '词语：手工 顺序 步骤', '按顺序说清楚手工的制作过程', 1, 50),
(@u, '9', '语文园地三', '语文园地', '词语：积累 表达', '积累词语；练习口语表达', 1, 60);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_cu AND unit_no=4);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '8', '古诗二首（登鹳雀楼、望庐山瀑布）', '阅读', '生字：楼 依 尽 层 瀑 布 炉 烟 遥 川；词语：高楼 依靠 尽头 一层 瀑布 香炉 烟雾 遥远 山川', '背诵《登鹳雀楼》《望庐山瀑布》；理解“站得高看得远”；想象画面', 2, 10),
(@u, '9', '黄山奇石', '阅读', '生字：区 尤 其 仙 巨 位 每 升 闪 狗 著 形 状；词语：风景区 尤其 其中 仙桃 巨石 一位 每当 升起 闪闪 小狗 著名 形状', '抓住“奇”字；学习比喻句；介绍一处奇石', 2, 20),
(@u, '10', '日月潭', '阅读', '生字：名 胜 央 丽 华 纱 童 境 围 建 周 岛；词语：名胜 中央 美丽 轻纱 童话 环境 周围 建筑 小岛', '了解日月潭的景色；按方位顺序介绍；积累词语', 2, 30),
(@u, '11', '葡萄沟', '阅读', '生字：沟 产 份 梯 搭 淡 客 收 干 留 钉 味；词语：葡萄沟 出产 一份 梯田 搭起 淡绿 客人 收下 葡萄干 留下 钉子 味道', '抓住“好地方”；了解葡萄干的制作；感受老乡的热情', 2, 40),
(@u, '12', '语文园地四', '语文园地', '词语：积累 写话', '积累词语；练习写话', 1, 50);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_cu AND unit_no=5);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '12', '坐井观天', '阅读', '生字：井 观 沿 答 抬 际 信 蛙 错 弄；词语：井沿 回答 抬头 无边无际 不信 青蛙 弄错', '分角色朗读；理解“目光短浅”的寓意', 2, 10),
(@u, '13', '寒号鸟', '阅读', '生字：号 堵 缝 朗 劝 趁 糊 漫 枯 迟 将 且 狂 吼 复 哀 豪；词语：寒号鸟 堵住 缝隙 晴朗 劝告 趁早 糊涂 枯草 迟到 将来 得过且过 狂风 吼叫 哀号 自豪', '对比喜鹊和寒号鸟；懂得勤劳的道理', 2, 20),
(@u, '14', '我要的是葫芦', '阅读', '生字：葫 芦 藤 谢 蚜 盯 赛 感 慢 怪；词语：葫芦 藤 蚜虫 盯着 比赛 感到 慢慢 奇怪', '懂得事物之间的联系；读好反问句', 2, 30),
(@u, '15', '口语交际：商量', '口语交际', '词语：商量 语气', '用商量的语气与人交流', 1, 40),
(@u, '16', '语文园地五', '语文园地', '词语：积累', '积累词语；复习本单元生字', 1, 50);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_cu AND unit_no=6);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '15', '大禹治水', '阅读', '生字：洪 灾 难 道 认 被 业 产 制 伟 姓；词语：洪水 灾难 知道 认为 农业 生产 伟大 百姓', '了解大禹用疏导的方法治水；体会“三过家门而不入”；复述故事', 2, 10),
(@u, '16', '朱德的扁担', '阅读', '生字：朱 德 扁 担 志 伍 师 军 战 士 抽 疼 料 敬；词语：朱德 扁担 同志 队伍 会师 战士 料想 敬爱', '了解革命传统故事；理解“朱德的扁担”的含义；感受人物品质', 2, 20),
(@u, '17', '难忘的泼水节', '阅读', '生字：忘 泼 度 龙 炮 穿 向 令 敬 驶 容 踩 铺 盛 碗 祝 福 寿；词语：难忘 泼水节 龙船 花炮 敬爱 笑容 铺 盛满 祝福 健康长寿', '学习场面描写；体会周总理与人民的情谊；有感情朗读', 3, 30),
(@u, '18', '口语交际：看图讲故事', '口语交际', '词语：顺序 图意', '按顺序讲清图意', 1, 40),
(@u, '19', '语文园地六', '语文园地', '词语：积累', '积累词语；复习本单元', 1, 50);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_cu AND unit_no=7);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '18', '古诗二首（夜宿山寺、敕勒歌）', '阅读', '生字：宿 寺 危 辰 恐 惊 似 庐 敢 敕 勒 阴 野 苍 茫；词语：夜宿 山寺 危楼 星辰 恐怕 惊人 好似 庐山 敕勒 阴山 原野 苍苍 茫茫', '背诵《夜宿山寺》《敕勒歌》；体会夸张的手法；想象画面', 2, 10),
(@u, '19', '雾在哪里', '阅读', '生字：于 论 岸 屋 切 久 散 失 街 梁 甚 至 蒙 暗；词语：于是 无论 海岸 房屋 一切 许久 散步 消失 街道 桥梁 甚至 蒙蒙 变暗', '体会雾的淘气；学习拟人写法；读好语气', 2, 20),
(@u, '20', '雪孩子', '阅读', '生字：添 柴 旺 渐 冒 烫 浑 淋 灭 救 终 激；词语：添柴 旺 渐渐 冒烟 烫 浑身 淋湿 灭火 终于 激动', '学习默读；感受雪孩子的勇敢善良；想象续编故事', 2, 30),
(@u, '21', '语文园地七', '语文园地', '词语：积累 写话', '积累词语；练习写话', 1, 40);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_cu AND unit_no=8);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '21', '狐假虎威', '阅读', '生字：食 物 爷 爪 神 活 猪 差 管 狸 骨 碌 转；词语：食物 老天爷 爪子 神气活现 摇头摆尾 半信半疑 东张西望 大摇大摆 狐狸 骨碌', '理解成语“狐假虎威”；分角色朗读；明白寓意', 2, 10),
(@u, '22', '狐狸分奶酪', '阅读', '生字：始 帮 仔 细 公 平 剩 整 咬 嚷 匀；词语：开始 帮助 仔细 公平 剩下 整块 咬 嚷 均匀', '读好对话；懂得不要轻信狡猾的人', 2, 20),
(@u, '23', '纸船和风筝', '阅读', '生字：折 张 吵 但 扎 抓 莓 幸 福 飘 漂；词语：折纸船 吵架 扎风筝 抓住 草莓 幸福 飘荡 漂流', '学习默读；体会友谊的珍贵；感受心情变化', 2, 30),
(@u, '24', '风娃娃', '阅读', '生字：助 抽 断 续 帆 极 伤 责 怪 决 定 意 筝；词语：帮助 抽水 断断续续 帆船 伤心 责怪 决定 意思 风筝', '懂得做好事要有意义；复述故事', 2, 40),
(@u, '25', '语文园地八', '语文园地', '词语：积累 写话', '积累词语；练习写话', 1, 50);

-- =============================================
-- 9. 语文下册 课时
-- =============================================
SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_cd AND unit_no=1);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '古诗二首（村居、咏柳）', '阅读', '生字：莺 拂 堤 柳 醉 咏 妆 丝 绦 裁 剪；词语：莺歌 拂堤 杨柳 醉 咏柳 妆扮 丝绦 裁剪', '背诵《村居》《咏柳》；感受春天的美；想象画面', 2, 10),
(@u, '2', '找春天', '阅读', '生字：脱 袄 寻 羞 姑 遮 掩 探 解 触 杜 鹃；词语：脱掉 棉袄 寻找 害羞 姑娘 遮遮掩掩 探出 解冻 触到 杜鹃', '体会春天的变化；学习比喻和拟人；有感情朗读', 2, 20),
(@u, '3', '开满鲜花的小路', '阅读', '生字：邮 递 员 原 局 堆 礼 认 寄；词语：邮递员 原来 邮局 一堆 礼物 认识 寄', '了解故事内容；体会分享的快乐；分角色朗读', 2, 30),
(@u, '4', '邓小平爷爷植树', '阅读', '生字：邓 植 格 引 注 满 休 息 栽；词语：邓小平 植树 格外 引人注目 满意 休息 栽树', '了解植树的意义；学习人物动作描写', 2, 40),
(@u, '5', '口语交际：注意说话的语气', '口语交际', '词语：语气 礼貌', '用合适的语气与人交流', 1, 50),
(@u, '6', '语文园地一', '语文园地', '词语：积累 识字', '积累词语；学习识字方法', 1, 60);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_cd AND unit_no=2);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '5', '雷锋叔叔，你在哪里', '阅读', '生字：锋 叔 曾 泞 窝 迈 荆 棘 瓣 莹 觅 需 献；词语：雷锋 叔叔 曾经 泥泞 鸟窝 迈着 荆棘 花瓣 晶莹 寻觅 需要 献出', '有感情朗读诗歌；学习雷锋精神；理解诗歌语言', 2, 10),
(@u, '6', '千人糕', '阅读', '生字：糕 特 嘛 买 糖 桌 甜 菜 劳；词语：千人糕 特别 买 糖 桌子 甜菜 劳动', '懂得珍惜劳动成果；了解事物的制作过程', 2, 20),
(@u, '7', '一匹出色的马', '阅读', '生字：匹 妹 波 纹 像 景 恋 舍 求；词语：一匹马 妹妹 波纹 好像 景色 恋恋不舍 要求', '体会家人的爱；学习边读边想象', 2, 30),
(@u, '8', '语文园地二', '语文园地', '词语：积累', '积累词语；复习本单元', 1, 40);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_cd AND unit_no=3);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '识字1', '神州谣', '识字', '生字：州 涌 峰 耸 湾 隔 峡 与 陆 谊 浓 齐 奋 繁 荣；词语：神州 汹涌 山峰 耸立 台湾 海峡 大陆 情谊 浓厚 齐心 奋发 繁荣', '了解祖国山河；感受民族团结；朗读韵文', 2, 10),
(@u, '识字2', '传统节日', '识字', '生字：传 统 贴 宵 巷 祭 舟 艾 堂 乞 巧 饼 赏 菊；词语：传统 元宵 街巷 祭扫 龙舟 艾草 乞巧 月饼 赏月 菊花', '了解传统节日和习俗；背诵课文', 2, 20),
(@u, '识字3', '“贝”的故事', '识字', '生字：贝 壳 甲 骨 币 钱 购 贫 珍 饰 品；词语：贝壳 甲骨文 钱币 购买 贫穷 珍贵 饰品 物品', '了解汉字的演变；发现形声字规律', 2, 30),
(@u, '识字4', '中国美食', '识字', '生字：菠 煎 腐 炖 蘑 菇 蒸 饺 炸 酱 粥 蛋；词语：菠菜 煎 豆腐 炖 蘑菇 蒸 饺子 炸 酱油 粥 蛋', '了解中国美食和烹饪方法；积累词语', 1, 40),
(@u, '5', '口语交际：长大以后做什么', '口语交际', '词语：愿望 理由', '清楚表达自己的愿望和理由', 1, 50),
(@u, '6', '语文园地三', '语文园地', '词语：积累 识字', '积累词语；复习本单元生字', 1, 60);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_cd AND unit_no=4);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '8', '彩色的梦', '阅读', '生字：彩 梦 森 拉 结 苹 般 精 灵 叮 咛；词语：彩色 梦 森林 拉手 结果 苹果 一般 精灵 叮咛', '想象彩色梦境；学习诗歌语言', 2, 10),
(@u, '9', '枫树上的喜鹊', '阅读', '生字：枫 渡 荫 蔽 撑 拼 母 冈 懂 案；词语：枫树 渡口 树荫 遮蔽 撑船 拼音 字母 山冈 懂得 答案', '体会童真童趣；学习默读', 2, 20),
(@u, '10', '沙滩上的童话', '阅读', '生字：堡 插 凶 狠 攻 商 驾 轰 驳 赞；词语：城堡 插上 凶狠 攻打 商量 驾驶 轰炸 反驳 赞美', '展开想象编故事；体会童趣', 2, 30),
(@u, '11', '我是一只小虫子', '阅读', '生字：屁 股 净 幸 使 劲 尿 撞 伤 免 费 昏；词语：屁股 干净 幸运 使劲 尿 撞伤 免费 昏头昏脑', '体会小虫子的生活；学习默读', 2, 40),
(@u, '12', '语文园地四', '语文园地', '词语：积累 写话', '积累词语；练习写话', 1, 50);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_cd AND unit_no=5);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '12', '寓言二则（亡羊补牢、揠苗助长）', '阅读', '生字：亡 牢 钻 叼 坊 悔 截 劝 揠 苗 助 长 焦 疲 累；词语：亡羊补牢 钻 叼走 街坊 后悔 劝告 揠苗助长 焦急 疲惫', '理解两则寓言的寓意；读好对话', 2, 10),
(@u, '13', '画杨桃', '阅读', '生字：图 课 摆 座 交 哈 页 抢 嘻 肃 审 晌 愉 悦 教 诲；词语：图画课 摆放 座位 哈哈大笑 页码 抢 嘻嘻 严肃 审视 半晌 愉悦 教诲', '懂得实事求是；学习人物对话', 2, 20),
(@u, '14', '小马过河', '阅读', '生字：愿 意 麦 坊 挡 伯 浅 刻 突 然 既 蹄；词语：愿意 麦子 磨坊 挡住 伯伯 浅 立刻 突然 既然 蹄子', '懂得遇事要动脑；分角色朗读', 2, 30),
(@u, '15', '口语交际：图书借阅公约', '口语交际', '词语：公约 借阅', '讨论并制定图书借阅公约', 1, 40),
(@u, '16', '语文园地五', '语文园地', '词语：积累', '积累词语；复习本单元', 1, 50);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_cd AND unit_no=6);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '15', '古诗二首（晓出净慈寺送林子方、绝句）', '阅读', '生字：晓 慈 毕 竟 映 绝 鹂 鸣 鹭；词语：晓出 慈 毕竟 映 绝句 黄鹂 鸣叫 白鹭', '背诵两首古诗；想象画面；感受自然之美', 2, 10),
(@u, '16', '雷雨', '阅读', '生字：雷 乌 黑 压 垂 蝉 逃 网 扑 蛛；词语：雷雨 乌云 黑沉沉 压下来 垂下来 蝉 逃走 蜘蛛', '按雷雨前、中、后的顺序学习；积累词语', 2, 20),
(@u, '17', '要是你在野外迷了路', '阅读', '生字：慌 辨 忠 实 导 盏 永 闯 稠 稀 沟 渠；词语：慌张 辨别 忠实 向导 一盏 永远 闯 稠密 稀疏 沟渠', '了解辨别方向的方法；学习诗歌语言', 2, 30),
(@u, '18', '太空生活趣事多', '阅读', '生字：杯 失 澡 容 易 浴 桶 喷 通 密 固 件；词语：杯子 失去 洗澡 容易 浴室 水桶 喷头 普通 密封 固定 一件', '了解太空生活趣事；激发科学兴趣', 2, 40),
(@u, '19', '语文园地六', '语文园地', '词语：积累', '积累词语；复习本单元', 1, 50);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_cd AND unit_no=7);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '19', '大象的耳朵', '阅读', '生字：耷 竖 竿 舞 痛 烦 扇 慢 遇 兔 安 根；词语：耷拉 竖着 竹竿 跳舞 头痛 烦恼 扇子 慢慢 遇到 兔子 安心 根本', '懂得人家是人家，我是我；读好问句', 2, 10),
(@u, '20', '蜘蛛开店', '阅读', '生字：店 蹲 寂 寞 罩 编 织 终 完 顾 夫 换 袜 匆 蜈 蚣；词语：开店 蹲 寂寞 口罩 编织 终于 完成 顾客 工夫 交换 袜子 匆忙 蜈蚣', '了解反复结构的故事；续编故事', 2, 20),
(@u, '21', '青蛙卖泥塘', '阅读', '生字：卖 烂 牌 坑 挺 舒 服 集 播 喝 泳 愣；词语：卖 烂泥塘 牌子 坑 挺 舒服 采集 播撒 喝 游泳 愣住', '了解青蛙为卖泥塘做的事；分角色朗读', 2, 30),
(@u, '22', '小毛虫', '阅读', '生字：昆 怜 挪 佛 尽 任 何 纺 竭 规 律 待 挣 愉 绒；词语：昆虫 可怜 挪动 仿佛 尽心 任何 纺织 竭力 规律 等待 挣 愉快 绒毛', '体会小毛虫的成长；明白尽心尽力的道理', 2, 40),
(@u, '23', '语文园地七', '语文园地', '词语：积累 写话', '积累词语；练习写话', 1, 50);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_cd AND unit_no=8);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '23', '祖先的摇篮', '阅读', '生字：祖 掏 逗 薇 蔷 逮 蝈 蚱 帽 匾 组 篮 赛；词语：祖先 摇篮 掏 逗 蔷薇 逮 蝈蝈 蚱蜢 帽子 匾 组 竹篮 赛', '想象祖先的生活；学习诗歌语言', 2, 10),
(@u, '24', '当世界年纪还小的时候', '阅读', '生字：世 界 功 反 复 式 简 弄 由 纪 必 须 秩 序 哦；词语：世界 年纪 成功 反复 方式 简单 弄 自由 必须 秩序 哦', '感受想象的奇妙；理解文章内容', 2, 20),
(@u, '25', '羿射九日', '阅读', '生字：射 值 熔 艰 箭 裂 窜 炎 庄 稼 滋 腾 泽；词语：射 值 熔化 艰难 弓箭 裂开 窜 炎热 庄稼 滋润 奔腾 恩泽', '了解神话故事；感受神话的神奇', 2, 30),
(@u, '26', '口语交际：推荐一部动画片', '口语交际', '词语：推荐 理由', '清楚推荐并说明理由', 1, 40),
(@u, '27', '语文园地八', '语文园地', '词语：积累 写话', '积累词语；练习写话', 1, 50);

-- =============================================
-- 10. 数学上册 课时（苏教版）
-- =============================================
SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_mu AND unit_no=1);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '连加、连减', '计算', '重点：连加 连减；竖式写法；如 28+34+23、85-40-26', '掌握连加连减的竖式计算；能正确进位与退位', 2, 10),
(@u, '2', '加减混合', '计算', '重点：加减混合 运算顺序；如 45+28-37', '按从左到右顺序计算；竖式书写规范', 2, 20),
(@u, '3', '单元复习：100以内的加减法', '综合', '重点：进位加 退位减 连加连减 加减混合', '综合运用；提高计算正确率', 2, 30);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_mu AND unit_no=2);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '认识多边形', '图形', '重点：三角形 四边形 五边形 六边形 边数', '按边的条数给多边形命名；会数边', 1, 10),
(@u, '2', '认识平行四边形', '图形', '重点：平行四边形 对边相等 易变形', '直观认识平行四边形；感受其不稳定性', 2, 20);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_mu AND unit_no=3);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '乘法的初步认识', '计算', '重点：乘法 乘号 × 因数 相同加数；如 3+3+3+3=3×4', '理解乘法是相同加数相加的简便算法；会读写乘法算式', 2, 10),
(@u, '2', '2~6的乘法口诀', '计算', '口诀：一二得二 二三得六 三四十二 四五二十 五六三十 六六三十六', '熟记2~6的乘法口诀；会用口诀算乘法', 2, 20),
(@u, '3', '乘加、乘减', '计算', '重点：先乘后加减；如 4×3+2、5×5-3', '掌握乘加乘减的运算顺序', 2, 30),
(@u, '4', '单元复习：表内乘法（一）', '综合', '重点：乘法意义 2~6的口诀 乘加乘减', '综合练习；提高口诀熟练度', 2, 40);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_mu AND unit_no=4);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '除法的初步认识', '计算', '重点：平均分 除法 除号 ÷ 被除数 除数 商；如 12÷3=4', '理解平均分与除法意义；会读写除法算式', 2, 10),
(@u, '2', '用乘法口诀求商', '计算', '重点：想口诀求商；如 18÷3 想“三六十八”', '用一句口诀写出两道乘法两道除法算式', 2, 20),
(@u, '3', '单元复习：表内除法（一）', '综合', '重点：平均分 除法意义 用口诀求商', '综合练习；区分乘除法', 2, 30);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_mu AND unit_no=5);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '认识厘米', '图形', '重点：厘米 cm 1厘米长度 尺子的用法', '建立1厘米的长度观念；会用尺子量长度', 2, 10),
(@u, '2', '认识米', '图形', '重点：米 m 1米=100厘米', '建立1米的长度观念；掌握米与厘米的换算', 2, 20),
(@u, '3', '认识线段', '图形', '重点：线段 两个端点 直 可测量', '认识线段特征；会画线段并量长度', 2, 30),
(@u, '4', '单元复习：厘米和米', '综合', '重点：厘米 米 换算 线段', '综合测量与换算', 2, 40);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_mu AND unit_no=6);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '7的乘法口诀', '计算', '口诀：一七得七 二七十四 三七二十一 四七二十八 五七三十五 六七四十二 七七四十九', '熟记7的乘法口诀；会用口诀求积', 2, 10),
(@u, '2', '8的乘法口诀', '计算', '口诀：一八得八 二八十六 三八二十四 四八三十二 五八四十 六八四十八 七八五十六 八八六十四', '熟记8的乘法口诀；会用口诀求积', 2, 20),
(@u, '3', '9的乘法口诀', '计算', '口诀：一九得九 二九十八 三九二十七 四九三十六 五九四十五 六九五十四 七九六十三 八九七十二 九九八十一', '熟记9的乘法口诀；发现口诀规律', 3, 30),
(@u, '4', '用7、8、9的口诀求商', '计算', '重点：想口诀求商；如 56÷7 想“七八五十六”', '熟练用口诀求商；理解乘除关系', 2, 40),
(@u, '5', '单元复习：表内乘除法（二）', '综合', '重点：7~9的口诀 求商 乘除混合', '综合练习；提高速度与正确率', 2, 50);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_mu AND unit_no=7);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '观察物体', '图形', '重点：前面 后面 左面 右面 看到的形状', '从不同位置观察同一物体；发展空间观念', 2, 10),
(@u, '2', '单元复习：观察物体', '综合', '重点：不同位置看到的图形', '能判断观察位置与视图的对应关系', 2, 20);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_mu AND unit_no=8);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '期末复习：数与代数', '综合', '重点：100以内加减法 表内乘除法 口诀', '查漏补缺；提高计算准确率', 2, 10),
(@u, '2', '期末复习：图形与几何', '综合', '重点：多边形 平行四边形 厘米和米 观察物体', '复习图形知识；联系生活实际', 2, 20);

-- =============================================
-- 11. 数学下册 课时（苏教版）
-- =============================================
SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_md AND unit_no=1);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '有余数除法的认识', '计算', '重点：余数 余号 … 被除数÷除数=商…余数；如 7÷2=3…1', '理解余数的含义；会读写有余数除法算式', 2, 10),
(@u, '2', '余数与除数的关系', '计算', '重点：余数一定比除数小；如 10÷3=3…1', '理解并运用“余数小于除数”判断对错', 3, 20),
(@u, '3', '有余数除法的练习', '计算', '重点：竖式 试商 余数检验', '熟练竖式计算；用“商×除数+余数=被除数”验算', 2, 30),
(@u, '4', '单元复习：有余数的除法', '综合', '重点：余数意义 余数与除数 竖式计算', '综合练习；解决简单实际问题', 2, 40);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_md AND unit_no=2);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '认识时和分', '计算', '重点：时针 分针 1时=60分 钟面', '会读几时几分；理解1时=60分', 2, 10),
(@u, '2', '认识秒', '计算', '重点：秒针 1分=60秒', '认识时间单位秒；掌握分与秒的关系', 2, 20),
(@u, '3', '计算经过的时间', '计算', '重点：经过时间=结束时刻-开始时刻', '会计算简单的经过时间', 3, 30);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_md AND unit_no=3);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '认识东南西北', '图形', '重点：东 南 西 北 相对方向 上北下南', '能在生活中辨认方向；会用方向描述位置', 2, 10),
(@u, '2', '看平面图上的方向', '图形', '重点：上北下南 左西右东 东北 东南 西北 西南', '会看平面图并描述路线', 2, 20);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_md AND unit_no=4);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '认识千', '计算', '重点：千 10个一百是一千 数位 计数器', '认识计数单位千；会数1000以内的数', 2, 10),
(@u, '2', '认识万', '计算', '重点：万 10个一千是一万 数位顺序表', '认识计数单位万；建立数位概念', 2, 20),
(@u, '3', '万以内数的读写与比较', '计算', '重点：读数 写数 位数比较 大小比较', '会读写万以内的数；会比较大小', 2, 30),
(@u, '4', '单元复习：认识万以内的数', '综合', '重点：千 万 数位 读写 比较', '综合练习；联系生活大数', 2, 40);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_md AND unit_no=5);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '认识分米和毫米', '图形', '重点：分米 dm 毫米 mm 1分米=10厘米 1厘米=10毫米', '建立分米、毫米的长度观念；会用尺子量', 2, 10),
(@u, '2', '长度单位换算', '图形', '重点：1米=10分米=100厘米 1厘米=10毫米', '掌握米、分米、厘米、毫米之间的换算', 3, 20);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_md AND unit_no=6);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '两、三位数的笔算加法', '计算', '重点：相同数位对齐 从个位加起 满十进一；如 246+357', '掌握两三位数进位加法笔算', 2, 10),
(@u, '2', '两、三位数的笔算减法', '计算', '重点：相同数位对齐 从个位减起 不够减向前一位借一', '掌握两三位数退位减法笔算', 3, 20),
(@u, '3', '加减法的验算', '计算', '重点：加法用减法验算 减法用加法验算', '养成验算习惯；提高计算正确率', 2, 30),
(@u, '4', '单元复习：两三位数加减法', '综合', '重点：进位加 退位减 验算 估算', '综合练习；解决实际问题', 2, 40);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_md AND unit_no=7);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '认识角', '图形', '重点：角 顶点 两条边 角的大小与边长短无关', '认识角的各部分名称；会比较角的大小', 2, 10),
(@u, '2', '直角、锐角和钝角', '图形', '重点：直角 锐角 钝角 三角尺', '会用三角尺判断直角；辨认锐角与钝角', 2, 20);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_md AND unit_no=8);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '数据的收集和整理', '综合', '重点：调查 分类 计数 划记法', '会用简单方法收集整理数据', 2, 10),
(@u, '2', '认识统计表', '综合', '重点：统计表 合计 数据比较', '会填写简单统计表并回答问题', 2, 20);

SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_md AND unit_no=9);
INSERT IGNORE INTO biz_textbook_lesson (unit_id, lesson_no, title, lesson_type, key_words, key_points, difficulty, sort) VALUES
(@u, '1', '期末复习：数与代数', '综合', '重点：有余数除法 万以内数 两三位数加减法 时间', '查漏补缺；提高计算正确率', 2, 10),
(@u, '2', '期末复习：图形与几何', '综合', '重点：方向 分米毫米 角 统计', '复习图形与统计知识；联系生活', 2, 20);

-- =============================================
-- 12. 口算题库（数学 苏教版二年级）
-- 说明：uk_calc 为 (textbook_id, expression)，重复执行不会产生脏数据
-- =============================================
SET @mu_u1 = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_mu AND unit_no=1);
SET @mu_u3 = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_mu AND unit_no=3);
SET @mu_u4 = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_mu AND unit_no=4);
SET @mu_u6 = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_mu AND unit_no=6);
SET @md_u1 = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_md AND unit_no=1);
SET @md_u6 = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_md AND unit_no=6);

-- 12.1 上册 100以内的加法和减法（三）
INSERT IGNORE INTO biz_oral_calc (textbook_id, unit_id, expression, answer, difficulty, sort) VALUES
(@tb_mu, @mu_u1, '45+28', '73', 2, 10),
(@tb_mu, @mu_u1, '36+29', '65', 2, 20),
(@tb_mu, @mu_u1, '26+47', '73', 2, 30),
(@tb_mu, @mu_u1, '52-27', '25', 2, 40),
(@tb_mu, @mu_u1, '70-35', '35', 2, 50),
(@tb_mu, @mu_u1, '91-56', '35', 2, 60),
(@tb_mu, @mu_u1, '28+34+23', '85', 2, 70),
(@tb_mu, @mu_u1, '85-40-26', '19', 2, 80),
(@tb_mu, @mu_u1, '45+28-37', '36', 2, 90),
(@tb_mu, @mu_u1, '63-28+19', '54', 2, 100);

-- 12.2 上册 表内乘法（一）2~6的口诀
INSERT IGNORE INTO biz_oral_calc (textbook_id, unit_id, expression, answer, difficulty, sort) VALUES
(@tb_mu, @mu_u3, '2×3', '6', 1, 10),
(@tb_mu, @mu_u3, '3×4', '12', 1, 20),
(@tb_mu, @mu_u3, '4×5', '20', 1, 30),
(@tb_mu, @mu_u3, '5×6', '30', 1, 40),
(@tb_mu, @mu_u3, '6×6', '36', 1, 50),
(@tb_mu, @mu_u3, '2×7', '14', 1, 60),
(@tb_mu, @mu_u3, '3×7', '21', 1, 70),
(@tb_mu, @mu_u3, '4×8', '32', 1, 80),
(@tb_mu, @mu_u3, '5×5', '25', 1, 90),
(@tb_mu, @mu_u3, '6×7', '42', 1, 100),
(@tb_mu, @mu_u3, '4×3+2', '14', 2, 110),
(@tb_mu, @mu_u3, '5×5-3', '22', 2, 120);

-- 12.3 上册 表内除法（一）
INSERT IGNORE INTO biz_oral_calc (textbook_id, unit_id, expression, answer, difficulty, sort) VALUES
(@tb_mu, @mu_u4, '12÷3', '4', 1, 10),
(@tb_mu, @mu_u4, '18÷3', '6', 1, 20),
(@tb_mu, @mu_u4, '20÷4', '5', 1, 30),
(@tb_mu, @mu_u4, '24÷4', '6', 1, 40),
(@tb_mu, @mu_u4, '30÷5', '6', 1, 50),
(@tb_mu, @mu_u4, '36÷6', '6', 1, 60),
(@tb_mu, @mu_u4, '18÷2', '9', 1, 70),
(@tb_mu, @mu_u4, '24÷3', '8', 1, 80),
(@tb_mu, @mu_u4, '25÷5', '5', 1, 90),
(@tb_mu, @mu_u4, '16÷4', '4', 1, 100);

-- 12.4 上册 表内乘法和表内除法（二）7~9的口诀
INSERT IGNORE INTO biz_oral_calc (textbook_id, unit_id, expression, answer, difficulty, sort) VALUES
(@tb_mu, @mu_u6, '7×7', '49', 2, 10),
(@tb_mu, @mu_u6, '7×8', '56', 2, 20),
(@tb_mu, @mu_u6, '8×9', '72', 2, 30),
(@tb_mu, @mu_u6, '9×9', '81', 2, 40),
(@tb_mu, @mu_u6, '9×6', '54', 2, 50),
(@tb_mu, @mu_u6, '56÷7', '8', 2, 60),
(@tb_mu, @mu_u6, '72÷8', '9', 2, 70),
(@tb_mu, @mu_u6, '63÷9', '7', 2, 80),
(@tb_mu, @mu_u6, '48÷6', '8', 2, 90),
(@tb_mu, @mu_u6, '42÷7', '6', 2, 100),
(@tb_mu, @mu_u6, '54÷6', '9', 2, 110),
(@tb_mu, @mu_u6, '45÷5', '9', 2, 120);

-- 12.5 下册 有余数的除法
INSERT IGNORE INTO biz_oral_calc (textbook_id, unit_id, expression, answer, difficulty, sort) VALUES
(@tb_md, @md_u1, '7÷2', '3…1', 2, 10),
(@tb_md, @md_u1, '10÷3', '3…1', 2, 20),
(@tb_md, @md_u1, '13÷4', '3…1', 2, 30),
(@tb_md, @md_u1, '17÷5', '3…2', 2, 40),
(@tb_md, @md_u1, '23÷6', '3…5', 2, 50),
(@tb_md, @md_u1, '25÷7', '3…4', 2, 60),
(@tb_md, @md_u1, '29÷4', '7…1', 2, 70),
(@tb_md, @md_u1, '38÷9', '4…2', 2, 80),
(@tb_md, @md_u1, '40÷6', '6…4', 2, 90),
(@tb_md, @md_u1, '50÷8', '6…2', 2, 100);

-- 12.6 下册 两、三位数的加法和减法
INSERT IGNORE INTO biz_oral_calc (textbook_id, unit_id, expression, answer, difficulty, sort) VALUES
(@tb_md, @md_u6, '246+357', '603', 2, 10),
(@tb_md, @md_u6, '508+293', '801', 2, 20),
(@tb_md, @md_u6, '156+378', '534', 2, 30),
(@tb_md, @md_u6, '435+289', '724', 2, 40),
(@tb_md, @md_u6, '267+498', '765', 3, 50),
(@tb_md, @md_u6, '624-238', '386', 2, 60),
(@tb_md, @md_u6, '700-356', '344', 2, 70),
(@tb_md, @md_u6, '812-467', '345', 2, 80),
(@tb_md, @md_u6, '903-548', '355', 3, 90),
(@tb_md, @md_u6, '1000-486', '514', 3, 100);

-- =============================================
-- 13. 任务表扩展：关联教材/课时（家长按教材布置任务）
-- 说明：MySQL 不支持 ADD COLUMN IF NOT EXISTS，这里用 information_schema 做幂等判断
-- =============================================
SET @exist_textbook_id := (SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'biz_task' AND column_name = 'textbook_id');
SET @sql_textbook_id := IF(@exist_textbook_id = 0,
    'ALTER TABLE biz_task ADD COLUMN textbook_id BIGINT DEFAULT NULL COMMENT ''关联教材ID'' AFTER subject_id',
    'SELECT 1');
PREPARE stmt_textbook_id FROM @sql_textbook_id;
EXECUTE stmt_textbook_id;
DEALLOCATE PREPARE stmt_textbook_id;

SET @exist_lesson_id := (SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'biz_task' AND column_name = 'lesson_id');
SET @sql_lesson_id := IF(@exist_lesson_id = 0,
    'ALTER TABLE biz_task ADD COLUMN lesson_id BIGINT DEFAULT NULL COMMENT ''关联课时ID'' AFTER textbook_id',
    'SELECT 1');
PREPARE stmt_lesson_id FROM @sql_lesson_id;
EXECUTE stmt_lesson_id;
DEALLOCATE PREPARE stmt_lesson_id;

-- =============================================
-- 执行完毕
-- 校验建议：
--   SELECT COUNT(*) FROM biz_textbook;        -- 期望 4
--   SELECT COUNT(*) FROM biz_textbook_unit;   -- 期望 33
--   SELECT COUNT(*) FROM biz_textbook_lesson; -- 期望约 150
--   SELECT COUNT(*) FROM biz_oral_calc;       -- 期望 64
--   SHOW COLUMNS FROM biz_task LIKE 'textbook_id'; -- 期望存在
-- =============================================