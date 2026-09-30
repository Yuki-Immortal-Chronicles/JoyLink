-- AI 辅助：本地目录联调 fixture 经 Codex 协助整理。
-- 仅用于本地开发验证，不由应用启动自动执行，也不删除或覆盖非 fixture 数据。
-- 可重复执行：固定名称/代码使用 INSERT IGNORE；已存在的库存不会被重置。

USE `joylink`;

START TRANSACTION;

-- 两个分类：用于分类筛选和启用状态可见性验证。
INSERT IGNORE INTO `category` (`name`, `description`, `sort_order`, `is_enabled`)
VALUES
  ('JoyLink Demo · 动作冒险', '本地目录联调数据，不代表正式商品。', 900, TRUE),
  ('JoyLink Demo · 家庭派对', '本地目录联调数据，不代表正式商品。', 901, TRUE);

-- 两种语言：用于语言筛选和多语言关系验证。
INSERT IGNORE INTO `supported_language` (`code`, `name`, `is_enabled`)
VALUES
  ('zh-CN', '简体中文', TRUE),
  ('en-US', 'English', TRUE);

SET @demo_action_category_id := (
  SELECT `id` FROM `category`
  WHERE `name` = 'JoyLink Demo · 动作冒险'
  LIMIT 1
);
SET @demo_party_category_id := (
  SELECT `id` FROM `category`
  WHERE `name` = 'JoyLink Demo · 家庭派对'
  LIMIT 1
);
SET @demo_zh_language_id := (
  SELECT `id` FROM `supported_language`
  WHERE `code` = 'zh-CN'
  LIMIT 1
);
SET @demo_en_language_id := (
  SELECT `id` FROM `supported_language`
  WHERE `code` = 'en-US'
  LIMIT 1
);

-- 游戏 1：在架、有库存、支持双语，用于默认列表、关键词和语言筛选。
INSERT INTO `game`
  (`category_id`, `name`, `description`, `cover_url`, `min_players`, `max_players`,
   `daily_rent`, `deposit`, `shelf_status`)
SELECT
  @demo_action_category_id,
  'JoyLink Demo · 星海远征',
  '本地联调用动作冒险卡带。',
  NULL,
  1,
  4,
  12.00,
  80.00,
  'ON_SHELF'
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM `game`
  WHERE `name` = 'JoyLink Demo · 星海远征'
    AND `category_id` = @demo_action_category_id
    AND `deleted_at` IS NULL
);

-- 游戏 2：在架、无库存、只支持中文，用于人数和 availableOnly 筛选。
INSERT INTO `game`
  (`category_id`, `name`, `description`, `cover_url`, `min_players`, `max_players`,
   `daily_rent`, `deposit`, `shelf_status`)
SELECT
  @demo_party_category_id,
  'JoyLink Demo · 迷你派对',
  '本地联调用家庭派对卡带。',
  NULL,
  2,
  4,
  8.00,
  60.00,
  'ON_SHELF'
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM `game`
  WHERE `name` = 'JoyLink Demo · 迷你派对'
    AND `category_id` = @demo_party_category_id
    AND `deleted_at` IS NULL
);

-- 游戏 3：下架样例，用于确认公开目录不会展示 OFF_SHELF 数据。
INSERT INTO `game`
  (`category_id`, `name`, `description`, `cover_url`, `min_players`, `max_players`,
   `daily_rent`, `deposit`, `shelf_status`)
SELECT
  @demo_action_category_id,
  'JoyLink Demo · 下架样例',
  '本地联调用下架卡带，不应出现在公开目录。',
  NULL,
  1,
  2,
  5.00,
  40.00,
  'OFF_SHELF'
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM `game`
  WHERE `name` = 'JoyLink Demo · 下架样例'
    AND `category_id` = @demo_action_category_id
    AND `deleted_at` IS NULL
);

SET @demo_action_game_id := (
  SELECT `id` FROM `game`
  WHERE `name` = 'JoyLink Demo · 星海远征'
    AND `category_id` = @demo_action_category_id
    AND `deleted_at` IS NULL
  ORDER BY `id`
  LIMIT 1
);
SET @demo_party_game_id := (
  SELECT `id` FROM `game`
  WHERE `name` = 'JoyLink Demo · 迷你派对'
    AND `category_id` = @demo_party_category_id
    AND `deleted_at` IS NULL
  ORDER BY `id`
  LIMIT 1
);
SET @demo_off_shelf_game_id := (
  SELECT `id` FROM `game`
  WHERE `name` = 'JoyLink Demo · 下架样例'
    AND `category_id` = @demo_action_category_id
    AND `deleted_at` IS NULL
  ORDER BY `id`
  LIMIT 1
);

-- 库存只在缺失时插入，重复运行不会把后续业务造成的库存变化重置。
INSERT IGNORE INTO `game_inventory`
  (`game_id`, `total_quantity`, `available_quantity`, `version`)
VALUES
  (@demo_action_game_id, 2, 2, 0),
  (@demo_party_game_id, 1, 0, 0),
  (@demo_off_shelf_game_id, 1, 1, 0);

-- 语言关系使用联合主键保证幂等。
INSERT IGNORE INTO `game_language` (`game_id`, `language_id`)
VALUES
  (@demo_action_game_id, @demo_zh_language_id),
  (@demo_action_game_id, @demo_en_language_id),
  (@demo_party_game_id, @demo_zh_language_id),
  (@demo_off_shelf_game_id, @demo_en_language_id);

COMMIT;

-- 只输出 fixture 核对结果，不输出账户或密码信息。
SELECT
  g.`id`,
  g.`name`,
  g.`shelf_status`,
  COALESCE(gi.`total_quantity`, 0) AS `total_quantity`,
  COALESCE(gi.`available_quantity`, 0) AS `available_quantity`
FROM `game` g
LEFT JOIN `game_inventory` gi ON gi.`game_id` = g.`id`
WHERE g.`name` LIKE 'JoyLink Demo ·%'
ORDER BY g.`id`;
