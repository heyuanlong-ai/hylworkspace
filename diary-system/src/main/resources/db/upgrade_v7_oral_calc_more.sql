-- =============================================
-- 增量升级 v7：口算题库补充
-- 说明：为苏教版二年级数学中原本没有口算题的单元补充口算 / 单位换算题
-- 特性：可重复执行（INSERT IGNORE 依赖 uk_calc 唯一键去重）
-- 执行：mysql --default-character-set=utf8mb4 diary_system < upgrade_v7_oral_calc_more.sql
-- =============================================

SET @tb_mu = (SELECT id FROM biz_textbook WHERE subject_code='math' AND grade='二年级' AND semester='上册' LIMIT 1);
SET @tb_md = (SELECT id FROM biz_textbook WHERE subject_code='math' AND grade='二年级' AND semester='下册' LIMIT 1);

-- =============================================
-- 1. 数学上册 · 第五单元（厘米和米）单位换算
-- =============================================
SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_mu AND unit_no=5);

INSERT IGNORE INTO biz_oral_calc (textbook_id, unit_id, expression, answer, difficulty, sort) VALUES
(@tb_mu, @u, '1米=( )厘米', '100', 1, 1),
(@tb_mu, @u, '2米=( )厘米', '200', 1, 2),
(@tb_mu, @u, '3米=( )厘米', '300', 1, 3),
(@tb_mu, @u, '7米=( )厘米', '700', 1, 4),
(@tb_mu, @u, '400厘米=( )米', '4', 2, 5),
(@tb_mu, @u, '500厘米=( )米', '5', 2, 6),
(@tb_mu, @u, '60厘米+40厘米=( )厘米', '100', 2, 7),
(@tb_mu, @u, '1米-30厘米=( )厘米', '70', 2, 8),
(@tb_mu, @u, '1米+50厘米=( )厘米', '150', 3, 9),
(@tb_mu, @u, '1米-20厘米=( )厘米', '80', 3, 10);

-- =============================================
-- 2. 数学上册 · 第八单元（期末复习）综合口算
-- =============================================
SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_mu AND unit_no=8);

INSERT IGNORE INTO biz_oral_calc (textbook_id, unit_id, expression, answer, difficulty, sort) VALUES
(@tb_mu, @u, '7×8=', '56', 1, 1),
(@tb_mu, @u, '9×6=', '54', 1, 2),
(@tb_mu, @u, '6×7=', '42', 1, 3),
(@tb_mu, @u, '8×9=', '72', 1, 4),
(@tb_mu, @u, '4×6=', '24', 1, 5),
(@tb_mu, @u, '72÷9=', '8', 2, 6),
(@tb_mu, @u, '45÷5=', '9', 2, 7),
(@tb_mu, @u, '63÷7=', '9', 2, 8),
(@tb_mu, @u, '100-37=', '63', 2, 9),
(@tb_mu, @u, '58+26=', '84', 2, 10);

-- =============================================
-- 3. 数学下册 · 第二单元（时、分、秒）时间换算
-- =============================================
SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_md AND unit_no=2);

INSERT IGNORE INTO biz_oral_calc (textbook_id, unit_id, expression, answer, difficulty, sort) VALUES
(@tb_md, @u, '1时=( )分', '60', 1, 1),
(@tb_md, @u, '2时=( )分', '120', 1, 2),
(@tb_md, @u, '4时=( )分', '240', 2, 3),
(@tb_md, @u, '1分=( )秒', '60', 1, 4),
(@tb_md, @u, '2分=( )秒', '120', 1, 5),
(@tb_md, @u, '3分=( )秒', '180', 2, 6),
(@tb_md, @u, '5分=( )秒', '300', 2, 7),
(@tb_md, @u, '60分=( )时', '1', 2, 8),
(@tb_md, @u, '120分=( )时', '2', 2, 9),
(@tb_md, @u, '180秒=( )分', '3', 2, 10);

-- =============================================
-- 4. 数学下册 · 第四单元（认识万以内的数）整百整千加减
-- =============================================
SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_md AND unit_no=4);

INSERT IGNORE INTO biz_oral_calc (textbook_id, unit_id, expression, answer, difficulty, sort) VALUES
(@tb_md, @u, '400+500=', '900', 1, 1),
(@tb_md, @u, '300+700=', '1000', 1, 2),
(@tb_md, @u, '600+400=', '1000', 1, 3),
(@tb_md, @u, '500+500=', '1000', 1, 4),
(@tb_md, @u, '1000-600=', '400', 2, 5),
(@tb_md, @u, '1000-300=', '700', 2, 6),
(@tb_md, @u, '900-500=', '400', 2, 7),
(@tb_md, @u, '800+200=', '1000', 2, 8),
(@tb_md, @u, '1200-200=', '1000', 2, 9),
(@tb_md, @u, '2500-500=', '2000', 3, 10);

-- =============================================
-- 5. 数学下册 · 第五单元（分米和毫米）单位换算
-- =============================================
SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_md AND unit_no=5);

INSERT IGNORE INTO biz_oral_calc (textbook_id, unit_id, expression, answer, difficulty, sort) VALUES
(@tb_md, @u, '1分米=( )厘米', '10', 1, 1),
(@tb_md, @u, '1厘米=( )毫米', '10', 1, 2),
(@tb_md, @u, '1米=( )分米', '10', 1, 3),
(@tb_md, @u, '5分米=( )厘米', '50', 1, 4),
(@tb_md, @u, '7分米=( )厘米', '70', 2, 5),
(@tb_md, @u, '30毫米=( )厘米', '3', 2, 6),
(@tb_md, @u, '40毫米=( )厘米', '4', 2, 7),
(@tb_md, @u, '80厘米=( )分米', '8', 2, 8),
(@tb_md, @u, '60厘米=( )分米', '6', 2, 9),
(@tb_md, @u, '1分米=( )毫米', '100', 3, 10);

-- =============================================
-- 6. 数学下册 · 第九单元（期末复习）综合口算
-- =============================================
SET @u = (SELECT id FROM biz_textbook_unit WHERE textbook_id=@tb_md AND unit_no=9);

INSERT IGNORE INTO biz_oral_calc (textbook_id, unit_id, expression, answer, difficulty, sort) VALUES
(@tb_md, @u, '38÷5=', '7余3', 2, 1),
(@tb_md, @u, '47÷6=', '7余5', 2, 2),
(@tb_md, @u, '29÷4=', '7余1', 2, 3),
(@tb_md, @u, '56÷8=', '7', 1, 4),
(@tb_md, @u, '63÷9=', '7', 1, 5),
(@tb_md, @u, '8×7=', '56', 1, 6),
(@tb_md, @u, '54÷6=', '9', 1, 7),
(@tb_md, @u, '1时30分=( )分', '90', 2, 8),
(@tb_md, @u, '325+175=', '500', 3, 9),
(@tb_md, @u, '700-268=', '432', 3, 10);