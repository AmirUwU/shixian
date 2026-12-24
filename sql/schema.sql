-- 拾鲜 · 智能冰箱食材管家
-- 数据库结构脚本（MySQL 8.0+）
-- 导入顺序：先 schema.sql，再 data.sql

CREATE DATABASE IF NOT EXISTS shixian
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE shixian;
SET NAMES utf8mb4;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS shopping_item;
DROP TABLE IF EXISTS favorite;
DROP TABLE IF EXISTS recipe_step;
DROP TABLE IF EXISTS recipe_ingredient;
DROP TABLE IF EXISTS recipe;
DROP TABLE IF EXISTS fridge_item;
DROP TABLE IF EXISTS user_avoid_ingredient;
DROP TABLE IF EXISTS user_preference;
DROP TABLE IF EXISTS ingredient;
DROP TABLE IF EXISTS app_user;
SET FOREIGN_KEY_CHECKS = 1;

-- 1. 用户
CREATE TABLE app_user (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  username      VARCHAR(30)  NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  nickname      VARCHAR(50)  NOT NULL,
  created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_app_user_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户';

-- 2. 用户口味偏好（一人一条）
CREATE TABLE user_preference (
  user_id     BIGINT   NOT NULL,
  taste_tags  JSON     NOT NULL,
  updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id),
  CONSTRAINT fk_preference_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户口味偏好';

-- 3. 食材字典（系统预置 + 用户自定义）
CREATE TABLE ingredient (
  id                       BIGINT       NOT NULL AUTO_INCREMENT,
  name                     VARCHAR(50)  NOT NULL,
  category                 VARCHAR(20)  NOT NULL,
  default_unit             VARCHAR(10)  NOT NULL,
  default_shelf_life_days  INT          NOT NULL,
  is_system                TINYINT(1)   NOT NULL DEFAULT 0,
  created_by               BIGINT       NULL,
  created_at               DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at               DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_ingredient_name (name),
  KEY idx_ingredient_category (category),
  CONSTRAINT fk_ingredient_creator FOREIGN KEY (created_by) REFERENCES app_user (id) ON DELETE SET NULL,
  CONSTRAINT ck_ingredient_shelf_life CHECK (default_shelf_life_days BETWEEN 1 AND 3650)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '食材字典';

-- 4. 用户忌口/过敏食材（多对多，放在食材字典之后创建）
CREATE TABLE user_avoid_ingredient (
  user_id       BIGINT   NOT NULL,
  ingredient_id BIGINT   NOT NULL,
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (user_id, ingredient_id),
  CONSTRAINT fk_avoid_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE CASCADE,
  CONSTRAINT fk_avoid_ingredient FOREIGN KEY (ingredient_id) REFERENCES ingredient (id) ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户忌口食材';

-- 5. 冰箱库存：一行是一批食材，同一食材可有不同批次/到期日
CREATE TABLE fridge_item (
  id            BIGINT        NOT NULL AUTO_INCREMENT,
  user_id       BIGINT        NOT NULL,
  ingredient_id BIGINT        NOT NULL,
  quantity      DECIMAL(10,2) NOT NULL,
  purchase_date DATE          NOT NULL,
  expire_date   DATE          NOT NULL,
  created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_fridge_user_expire (user_id, expire_date),
  KEY idx_fridge_ingredient (ingredient_id),
  CONSTRAINT fk_fridge_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE CASCADE,
  CONSTRAINT fk_fridge_ingredient FOREIGN KEY (ingredient_id) REFERENCES ingredient (id) ON DELETE RESTRICT,
  CONSTRAINT ck_fridge_quantity CHECK (quantity > 0),
  CONSTRAINT ck_fridge_dates CHECK (expire_date >= purchase_date)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '冰箱库存批次';

-- 6. 菜谱
CREATE TABLE recipe (
  id                BIGINT       NOT NULL AUTO_INCREMENT,
  name              VARCHAR(80)  NOT NULL,
  category          VARCHAR(20)  NOT NULL,
  taste_tags        JSON         NOT NULL,
  difficulty        VARCHAR(10)  NOT NULL,
  cook_time_minutes INT          NOT NULL,
  servings          INT          NOT NULL DEFAULT 1,
  description       VARCHAR(300) NOT NULL,
  tips              VARCHAR(500) NULL,
  created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_recipe_name (name),
  KEY idx_recipe_category (category),
  CONSTRAINT ck_recipe_difficulty CHECK (difficulty IN ('简单', '适中', '稍难')),
  CONSTRAINT ck_recipe_time CHECK (cook_time_minutes > 0),
  CONSTRAINT ck_recipe_servings CHECK (servings > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '菜谱';

-- 7. 菜谱食材（含用量、是否主料）
CREATE TABLE recipe_ingredient (
  id            BIGINT        NOT NULL AUTO_INCREMENT,
  recipe_id     BIGINT        NOT NULL,
  ingredient_id BIGINT        NOT NULL,
  amount        DECIMAL(10,2) NOT NULL,
  is_main       TINYINT(1)    NOT NULL DEFAULT 0,
  sort_order    INT           NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_recipe_ingredient (recipe_id, ingredient_id),
  KEY idx_recipe_ingredient_ing (ingredient_id),
  CONSTRAINT fk_recipe_ing_recipe FOREIGN KEY (recipe_id) REFERENCES recipe (id) ON DELETE CASCADE,
  CONSTRAINT fk_recipe_ing_ingredient FOREIGN KEY (ingredient_id) REFERENCES ingredient (id) ON DELETE RESTRICT,
  CONSTRAINT ck_recipe_ingredient_amount CHECK (amount > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '菜谱食材';

-- 8. 菜谱步骤
CREATE TABLE recipe_step (
  id        BIGINT       NOT NULL AUTO_INCREMENT,
  recipe_id BIGINT       NOT NULL,
  step_no   INT          NOT NULL,
  content   VARCHAR(500) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_recipe_step (recipe_id, step_no),
  CONSTRAINT fk_step_recipe FOREIGN KEY (recipe_id) REFERENCES recipe (id) ON DELETE CASCADE,
  CONSTRAINT ck_recipe_step_no CHECK (step_no > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '菜谱步骤';

-- 9. 收藏
CREATE TABLE favorite (
  id         BIGINT   NOT NULL AUTO_INCREMENT,
  user_id    BIGINT   NOT NULL,
  recipe_id  BIGINT   NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_favorite_user_recipe (user_id, recipe_id),
  KEY idx_favorite_recipe (recipe_id),
  CONSTRAINT fk_favorite_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE CASCADE,
  CONSTRAINT fk_favorite_recipe FOREIGN KEY (recipe_id) REFERENCES recipe (id) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '菜谱收藏';

-- 10. 购物清单（同用户同食材一行，追加时累加数量）
CREATE TABLE shopping_item (
  id            BIGINT        NOT NULL AUTO_INCREMENT,
  user_id       BIGINT        NOT NULL,
  ingredient_id BIGINT        NOT NULL,
  quantity      DECIMAL(10,2) NOT NULL,
  `checked`     TINYINT(1)    NOT NULL DEFAULT 0,
  created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_shopping_user_ingredient (user_id, ingredient_id),
  KEY idx_shopping_ingredient (ingredient_id),
  CONSTRAINT fk_shopping_user FOREIGN KEY (user_id) REFERENCES app_user (id) ON DELETE CASCADE,
  CONSTRAINT fk_shopping_ingredient FOREIGN KEY (ingredient_id) REFERENCES ingredient (id) ON DELETE RESTRICT,
  CONSTRAINT ck_shopping_quantity CHECK (quantity > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '购物清单';
