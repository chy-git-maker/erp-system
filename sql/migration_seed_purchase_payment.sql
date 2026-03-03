-- 采购付款模块：填入示例数据（与采购订单、采购入库数据一致；可单独执行）
-- 依赖：biz_supplier、biz_fund_account、biz_purchase_order 已有数据（与 init_data 中采购订单/入库对应）
SET NAMES utf8mb4;

-- 若已存在相同单号则跳过，避免重复执行报错
-- 仅已付款采购订单可出现在采购付款模块：不插入未付款订单 PO202402001 的付款单
INSERT IGNORE INTO biz_purchase_payment (payment_no, supplier_id, payment_date, amount, fund_account_id, purchase_order_ids, status, remark, create_by, deleted) VALUES
('PP202401001', 1, '2024-01-18', 5000.00, 1, (SELECT CONCAT(id) FROM biz_purchase_order WHERE order_no = 'PO202401001' AND deleted = 0 LIMIT 1), 'confirmed', 'PO202401001 部分付款', 1, 0),
('PP202403001', 3, '2024-03-10', 5200.00, 1, (SELECT CONCAT(id) FROM biz_purchase_order WHERE order_no = 'PO202404001' AND deleted = 0 LIMIT 1), 'confirmed', 'PO202404001 北方办公', 1, 0),
('PP202404001', 4, '2024-04-20', 3600.00, 1, (SELECT CONCAT(id) FROM biz_purchase_order WHERE order_no = 'PO202405001' AND deleted = 0 LIMIT 1), 'confirmed', 'PO202405001 江浙包装', 1, 0),
('PP202405001', 5, '2024-05-25', 8500.00, 1, (SELECT CONCAT(id) FROM biz_purchase_order WHERE order_no = 'PO202406001' AND deleted = 0 LIMIT 1), 'confirmed', 'PO202406001 西南五金', 1, 0);

-- 更新采购订单已付金额（与上述付款单一致；未付款订单 PO202402001 不更新）
UPDATE biz_purchase_order SET paid_amount = 5000.00 WHERE order_no = 'PO202401001' AND deleted = 0;
UPDATE biz_purchase_order SET paid_amount = 5200.00 WHERE order_no = 'PO202404001' AND deleted = 0;
UPDATE biz_purchase_order SET paid_amount = 3600.00 WHERE order_no = 'PO202405001' AND deleted = 0;
UPDATE biz_purchase_order SET paid_amount = 8500.00 WHERE order_no = 'PO202406001' AND deleted = 0;
