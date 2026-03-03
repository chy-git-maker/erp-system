-- 为已存在的 biz_product_category 表增加「同级分类名称不重复」唯一约束
-- 若报 Duplicate entry，本脚本会先合并重复分类再添加约束
-- 执行前请先：USE erp;

SET NAMES utf8mb4;

-- 1. 把引用「重复分类」的商品改到保留的那条分类上（每组同父级同名保留 id 最小的）
UPDATE biz_product p
INNER JOIN biz_product_category c ON p.category_id = c.id AND c.deleted = 0
INNER JOIN (
  SELECT parent_id, category_name, MIN(id) AS keep_id
  FROM biz_product_category
  WHERE deleted = 0
  GROUP BY parent_id, category_name
  HAVING COUNT(*) > 1
) g ON c.parent_id = g.parent_id AND c.category_name = g.category_name AND c.id != g.keep_id
SET p.category_id = g.keep_id;

-- 2. 物理删除重复的分类行（只保留每组中 id 最小的），否则唯一约束会与 deleted=1 行冲突
DELETE c FROM biz_product_category c
INNER JOIN (
  SELECT parent_id, category_name, MIN(id) AS keep_id
  FROM biz_product_category
  WHERE deleted = 0
  GROUP BY parent_id, category_name
  HAVING COUNT(*) > 1
) g ON c.parent_id = g.parent_id AND c.category_name = g.category_name AND c.deleted = 0 AND c.id != g.keep_id;

-- 3. 若唯一键已存在会报错，可先删除再添加（按需执行）
-- ALTER TABLE biz_product_category DROP INDEX uk_parent_name;
ALTER TABLE biz_product_category
  ADD UNIQUE KEY uk_parent_name (parent_id, category_name);
