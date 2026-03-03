-- ============================================================
-- 修正采购订单已付金额有误数据：已付不能为负数、不能高于总金额
-- 执行后：paid_amount = 限制在 [0, total_amount] 范围内
-- 使用方式：mysql -u用户名 -p erp < migration_fix_purchase_order_paid_amount.sql
--          或在 MySQL 客户端：use erp; source migration_fix_purchase_order_paid_amount.sql;
-- ============================================================
SET NAMES utf8mb4;

UPDATE biz_purchase_order
SET paid_amount = LEAST(GREATEST(COALESCE(paid_amount, 0), 0), COALESCE(total_amount, 0))
WHERE deleted = 0
  AND (COALESCE(paid_amount, 0) < 0 OR COALESCE(paid_amount, 0) > COALESCE(total_amount, 0));
