-- 销售收款补录：根据销售订单中已收款的订单（不论付清或未付清）生成销售收款单记录
-- 使用方式：在已建库且存在 biz_sales_order、biz_sales_receipt 的前提下执行本脚本（如：source migration_fill_sales_receipt_from_orders.sql）
-- 仅对「已收款金额 > 0」且尚未在任意收款单中关联的订单生成一条收款单，避免重复

INSERT INTO biz_sales_receipt (receipt_no, customer_id, receipt_date, amount, fund_account_id, sales_order_ids, status, remark, create_by, deleted)
SELECT
  CONCAT('SR_FILL_', o.id),
  o.customer_id,
  COALESCE(o.order_date, CURDATE()),
  o.received_amount,
  1,
  CAST(o.id AS CHAR),
  'confirmed',
  CONCAT('销售订单 ', o.order_no, ' 已收款（补录，', IF(o.received_amount >= o.total_amount, '已付清', '部分收款'), '）'),
  1,
  0
FROM biz_sales_order o
WHERE o.deleted = 0
  AND o.received_amount IS NOT NULL
  AND o.received_amount > 0
  AND NOT EXISTS (
    SELECT 1 FROM biz_sales_receipt r
    WHERE r.deleted = 0 AND FIND_IN_SET(o.id, r.sales_order_ids) > 0
  );
