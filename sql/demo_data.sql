-- 拾鲜 · 演示账号与新鲜库存（可选导入）
-- 先导入 schema.sql、data.sql，再导入本文件；单独重复执行本文件可刷新演示数据。
-- 演示账号：ceshi / ceshi123456（昵称：小满）。
--
-- 日期全部相对导入当天 CURDATE() 计算，并按食材默认保质期生成到期日：
--   14 批正常、5 批临期（2–3 天内到期）、1 批已过期（仅用于展示过期提醒）。
-- 库存共 20 批，覆盖蔬菜、肉禽、水产、蛋奶、豆制品、菌菇、主食和干货。

USE shixian;
SET NAMES utf8mb4;

START TRANSACTION;

-- 如旧版演示账号仍在，先沿用原用户及其全部关联数据，仅更新账号、密码与昵称
UPDATE app_user
SET username = 'ceshi',
    password_hash = '$2a$10$8G7JDYq/sQ9nWJB6Mq6MkeFE8/nxEnJKferYUdsBg0ZgRFF0eUjkq',
    nickname = '小满'
WHERE username IN ('ui_tester_710827', 'xiaoman');

INSERT INTO app_user (username, password_hash, nickname) VALUES
('ceshi', '$2a$10$8G7JDYq/sQ9nWJB6Mq6MkeFE8/nxEnJKferYUdsBg0ZgRFF0eUjkq', '小满')
ON DUPLICATE KEY UPDATE
  password_hash = VALUES(password_hash),
  nickname = VALUES(nickname);

SET @demo_user_id := (SELECT id FROM app_user WHERE username = 'ceshi');

-- 1. 冰箱库存：ingredient_id、数量、已购买天数；到期日 = 购买日 + 该食材默认保质期
DELETE FROM fridge_item WHERE user_id = @demo_user_id;

INSERT INTO fridge_item (user_id, ingredient_id, quantity, purchase_date, expire_date)
SELECT
  @demo_user_id,
  i.id,
  d.quantity,
  DATE_SUB(CURDATE(), INTERVAL d.age_days DAY),
  DATE_ADD(DATE_SUB(CURDATE(), INTERVAL d.age_days DAY), INTERVAL i.default_shelf_life_days DAY)
FROM (
  SELECT 1 AS ingredient_id, 5 AS quantity, 8 AS age_days UNION ALL      -- 土豆：正常
  SELECT 2, 6, 1 UNION ALL                                              -- 番茄：正常
  SELECT 3, 4, 2 UNION ALL                                              -- 青椒：正常
  SELECT 4, 3, 2 UNION ALL                                              -- 黄瓜：正常
  SELECT 6, 2, 1 UNION ALL                                              -- 西兰花：正常
  SELECT 7, 3, 3 UNION ALL                                              -- 胡萝卜：正常
  SELECT 9, 1, 2 UNION ALL                                              -- 大白菜：正常
  SELECT 11, 2, 4 UNION ALL                                             -- 洋葱：正常
  SELECT 12, 8, 1 UNION ALL                                             -- 香菇：正常
  SELECT 13, 600, 1 UNION ALL                                           -- 冬瓜：正常
  SELECT 15, 3, 1 UNION ALL                                             -- 玉米：正常
  SELECT 21, 10, 6 UNION ALL                                            -- 鸡蛋：正常
  SELECT 28, 10, 25 UNION ALL                                           -- 紫菜：正常
  SELECT 29, 2, 20 UNION ALL                                            -- 粉丝：正常
  SELECT 17, 300, 1 UNION ALL                                           -- 猪里脊：临期（剩 2 天）
  SELECT 19, 400, 0 UNION ALL                                           -- 鸡胸肉：临期（剩 3 天）
  SELECT 23, 300, 0 UNION ALL                                           -- 虾仁：临期（剩 2 天）
  SELECT 26, 2, 0 UNION ALL                                             -- 北豆腐：临期（剩 3 天）
  SELECT 30, 300, 0 UNION ALL                                           -- 面条：临期（剩 3 天）
  SELECT 10, 1, 4                                                    -- 菠菜：已过期 1 天（唯一的过期提醒样本）
) AS d
JOIN ingredient i ON i.id = d.ingredient_id;

-- 2. 口味与忌口：偏酸甜、咸鲜、清淡，忌茄子、鲫鱼
REPLACE INTO user_preference (user_id, taste_tags)
VALUES (@demo_user_id, JSON_ARRAY('酸甜', '咸鲜', '清淡'));

DELETE FROM user_avoid_ingredient WHERE user_id = @demo_user_id;
INSERT INTO user_avoid_ingredient (user_id, ingredient_id)
SELECT @demo_user_id, id FROM ingredient WHERE name IN ('茄子', '鲫鱼');

-- 3. 收藏：番茄炒蛋、番茄鸡蛋面、紫菜蛋花汤
DELETE FROM favorite WHERE user_id = @demo_user_id;
INSERT INTO favorite (user_id, recipe_id)
SELECT @demo_user_id, id FROM recipe WHERE name IN ('番茄炒蛋', '番茄鸡蛋面', '紫菜蛋花汤');

-- 4. 购物清单：与当前库存错开，保留“待采购 + 已勾选待入库”两种状态
DELETE FROM shopping_item WHERE user_id = @demo_user_id;
INSERT INTO shopping_item (user_id, ingredient_id, quantity, `checked`)
SELECT @demo_user_id, id, 500, 0 FROM ingredient WHERE name = '五花肉';
INSERT INTO shopping_item (user_id, ingredient_id, quantity, `checked`)
SELECT @demo_user_id, id, 1, 0 FROM ingredient WHERE name = '嫩豆腐';
INSERT INTO shopping_item (user_id, ingredient_id, quantity, `checked`)
SELECT @demo_user_id, id, 2, 1 FROM ingredient WHERE name = '鸡腿';

COMMIT;
