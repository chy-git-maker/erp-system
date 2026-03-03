-- 采购付款与采购订单已付金额同步：当付款单仅关联一个采购订单时，将付款单金额修正为该订单的已付金额
-- 解决「采购订单显示已付 9690、采购付款显示 5000」等不一致问题
-- 使用方式：mysql -u用户名 -p erp < migration_sync_payment_amount_with_order.sql
--          或在 MySQL 客户端：use erp; source migration_sync_payment_amount_with_order.sql;

-- 1) 将「仅关联一个订单」的付款单金额更新为该订单的已付金额
UPDATE biz_purchase_payment pp
INNER JOIN (
  SELECT pp2.id AS payment_id, MAX(o2.paid_amount) AS paid_amount
  FROM biz_purchase_payment pp2
  INNER JOIN biz_purchase_order o2 ON o2.deleted = 0 AND FIND_IN_SET(o2.id, REPLACE(IFNULL(pp2.purchase_order_ids,''), ' ', '')) > 0
  WHERE pp2.deleted = 0
  GROUP BY pp2.id
  HAVING COUNT(*) = 1
) single ON single.payment_id = pp.id
SET pp.amount = single.paid_amount
WHERE pp.deleted = 0 AND (pp.amount IS NULL OR pp.amount != single.paid_amount);

-- 2) 同步资金流水：采购付款对应的流水金额 = -付款单金额
UPDATE biz_fund_flow f
INNER JOIN biz_purchase_payment pp ON pp.payment_no = f.biz_no AND f.biz_type = 'purchase_payment' AND pp.deleted = 0
SET f.amount = -pp.amount
WHERE f.amount != -pp.amount;

-- 3) 按账户、按时间顺序重算每条流水的「变动后余额」
UPDATE biz_fund_flow f
INNER JOIN (
  SELECT f2.id,
    (SELECT SUM(f3.amount) FROM biz_fund_flow f3 WHERE f3.fund_account_id = f2.fund_account_id AND (f3.flow_date < f2.flow_date OR (f3.flow_date = f2.flow_date AND f3.id <= f2.id))) AS bal
  FROM biz_fund_flow f2
) t ON t.id = f.id
SET f.balance_after = t.bal;

-- 4) 按流水重新汇总各资金账户余额
UPDATE biz_fund_account a
INNER JOIN (
  SELECT fund_account_id, COALESCE(SUM(amount), 0) AS bal
  FROM biz_fund_flow
  GROUP BY fund_account_id
) t ON t.fund_account_id = a.id
SET a.balance = t.bal
WHERE a.deleted = 0;
