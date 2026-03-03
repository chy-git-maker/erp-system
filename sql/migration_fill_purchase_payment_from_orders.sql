-- 采购付款补录：根据采购订单中已付款的订单（不论付清或未付清）生成采购付款单记录，使采购付款模块与采购订单已付数据相呼应
-- 使用方式：在已建库且存在 biz_purchase_order、biz_purchase_payment 的前提下执行（如：source migration_fill_purchase_payment_from_orders.sql）
-- 仅对「已付金额 > 0」且尚未在任意付款单中关联的订单生成一条付款单，避免重复

INSERT INTO biz_purchase_payment (payment_no, supplier_id, payment_date, amount, fund_account_id, purchase_order_ids, status, remark, create_by, deleted)
SELECT
  CONCAT('PP_FILL_', o.id),
  o.supplier_id,
  COALESCE(o.order_date, CURDATE()),
  o.paid_amount,
  1,
  CAST(o.id AS CHAR),
  'confirmed',
  CONCAT('采购订单 ', o.order_no, ' 已付款（补录，', IF(o.paid_amount >= o.total_amount, '已付清', '部分付款'), '）'),
  1,
  0
FROM biz_purchase_order o
WHERE o.deleted = 0
  AND o.paid_amount IS NOT NULL
  AND o.paid_amount > 0
  AND NOT EXISTS (
    SELECT 1 FROM biz_purchase_payment p
    WHERE p.deleted = 0 AND FIND_IN_SET(o.id, p.purchase_order_ids) > 0
  );
