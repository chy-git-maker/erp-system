-- ============================================================
-- 企业资源管理系统 - 演示/种子数据（可选，执行 init_data.sql 后执行）
-- 包含：管理员账号、数据字典、系统参数、基础业务示例数据
-- ============================================================
SET NAMES utf8mb4;

-- ---------- 1. 管理员用户（若 DataInitRunner 已创建则跳过；密码 admin123 的 BCrypt 密文）----------
INSERT IGNORE INTO sys_user (id, username, password, real_name, dept_id, status, deleted)
VALUES (1, 'admin', '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQbL4sGx8cJj.HMGP/6nJxP8nN8xK2', '系统管理员', 1, 1, 0);

-- 若管理员已绑定角色则跳过（uk_user_role 防重复）
INSERT IGNORE INTO sys_user_role (user_id, role_id) VALUES (1, 1);

-- 部门、数据字典已移至 init_data.sql，此处不再重复插入

-- 参数配置、操作日志已移至 init_data.sql，此处不再重复插入
-- 供应商、客户、商品分类、商品、仓库已移至 init_data.sql，此处不再重复插入

-- ---------- 5. 资金账户（按编码防重复）----------
INSERT IGNORE INTO biz_fund_account (account_code, account_name, account_type, bank_name, bank_account, balance, status, remark, create_by, deleted) VALUES
('ACC01', '公司基本户', 'bank', '中国工商银行XX支行', '6222****0001', 0.00, 1, '对公主账户', 1, 0),
('ACC02', '现金账户', 'cash', NULL, NULL, 0.00, 1, '现金', 1, 0),
('ACC03', '支付宝企业号', 'alipay', NULL, '企业支付宝', 0.00, 1, NULL, 1, 0);

-- ===================== 以下为业务演示数据（采购/销售/库存/资金），便于各接口有数据展示 =====================

-- ---------- 10. 采购订单 + 明细 ----------
INSERT IGNORE INTO biz_purchase_order (order_no, supplier_id, warehouse_id, order_date, total_amount, paid_amount, status, remark, create_by, deleted)
SELECT 'PO202403001',
  (SELECT id FROM biz_supplier WHERE supplier_code = 'SUP001' AND deleted = 0 LIMIT 1),
  (SELECT id FROM biz_warehouse WHERE warehouse_code = 'WH01' AND deleted = 0 LIMIT 1),
  '2024-03-01', 6900.00, 0.00, 'confirmed', '演示采购单', 1, 0
FROM DUAL WHERE EXISTS (SELECT 1 FROM biz_supplier WHERE supplier_code = 'SUP001' AND deleted = 0 LIMIT 1);

SET @po_id = (SELECT id FROM biz_purchase_order WHERE order_no = 'PO202403001' AND deleted = 0 LIMIT 1);
INSERT IGNORE INTO biz_purchase_order_detail (order_id, product_id, quantity, inbound_quantity, price, amount, deleted)
SELECT @po_id, p.id, 100, 0, 45.0000, 4500.00, 0 FROM biz_product p WHERE p.product_code = 'P002' AND p.deleted = 0 LIMIT 1
UNION ALL
SELECT @po_id, p.id, 20, 0, 120.0000, 2400.00, 0 FROM biz_product p WHERE p.product_code = 'P003' AND p.deleted = 0 LIMIT 1;

-- ---------- 11. 采购入库单 + 明细 ----------
INSERT IGNORE INTO biz_purchase_inbound (inbound_no, purchase_order_id, supplier_id, warehouse_id, inbound_date, total_amount, status, remark, create_by, deleted)
SELECT 'PI202403001', @po_id,
  (SELECT id FROM biz_supplier WHERE supplier_code = 'SUP001' AND deleted = 0 LIMIT 1),
  (SELECT id FROM biz_warehouse WHERE warehouse_code = 'WH01' AND deleted = 0 LIMIT 1),
  '2024-03-05', 6900.00, 'confirmed', '关联PO202403001', 1, 0
FROM DUAL WHERE @po_id IS NOT NULL;

SET @pi_id = (SELECT id FROM biz_purchase_inbound WHERE inbound_no = 'PI202403001' AND deleted = 0 LIMIT 1);
SET @pod1 = (SELECT id FROM biz_purchase_order_detail WHERE order_id = @po_id AND deleted = 0 ORDER BY id LIMIT 1);
SET @pod2 = (SELECT id FROM biz_purchase_order_detail WHERE order_id = @po_id AND deleted = 0 ORDER BY id LIMIT 1, 1);
INSERT IGNORE INTO biz_purchase_inbound_detail (inbound_id, purchase_order_detail_id, product_id, quantity, price, amount, deleted)
SELECT @pi_id, @pod1, (SELECT id FROM biz_product WHERE product_code = 'P002' AND deleted = 0 LIMIT 1), 100, 45.0000, 4500.00, 0
UNION ALL
SELECT @pi_id, @pod2, (SELECT id FROM biz_product WHERE product_code = 'P003' AND deleted = 0 LIMIT 1), 20, 120.0000, 2400.00, 0;

-- ---------- 12. 采购付款 ----------
INSERT IGNORE INTO biz_purchase_payment (payment_no, supplier_id, payment_date, amount, fund_account_id, purchase_order_ids, status, remark, create_by, deleted)
SELECT 'PP202403001',
  (SELECT id FROM biz_supplier WHERE supplier_code = 'SUP001' AND deleted = 0 LIMIT 1),
  '2024-03-06', 5000.00,
  (SELECT id FROM biz_fund_account WHERE account_code = 'ACC01' AND deleted = 0 LIMIT 1),
  CONCAT(IFNULL(@po_id, '')), 'confirmed', '部分付款', 1, 0
FROM DUAL WHERE EXISTS (SELECT 1 FROM biz_fund_account WHERE account_code = 'ACC01' AND deleted = 0 LIMIT 1);

-- ---------- 13. 销售订单 + 明细 ----------
INSERT IGNORE INTO biz_sales_order (order_no, customer_id, warehouse_id, order_date, total_amount, received_amount, status, remark, create_by, deleted)
SELECT 'SO202403001',
  (SELECT id FROM biz_customer WHERE customer_code = 'CUS001' AND deleted = 0 LIMIT 1),
  (SELECT id FROM biz_warehouse WHERE warehouse_code = 'WH01' AND deleted = 0 LIMIT 1),
  '2024-03-10', 10680.00, 0.00, 'confirmed', '演示销售单', 1, 0
FROM DUAL WHERE EXISTS (SELECT 1 FROM biz_customer WHERE customer_code = 'CUS001' AND deleted = 0 LIMIT 1);

SET @so_id = (SELECT id FROM biz_sales_order WHERE order_no = 'SO202403001' AND deleted = 0 LIMIT 1);
INSERT IGNORE INTO biz_sales_order_detail (order_id, product_id, quantity, outbound_quantity, price, amount, deleted)
SELECT @so_id, p.id, 2, 0, 5200.0000, 10400.00, 0 FROM biz_product p WHERE p.product_code = 'P001' AND p.deleted = 0 LIMIT 1
UNION ALL
SELECT @so_id, p.id, 50, 0, 68.0000, 3400.00, 0 FROM biz_product p WHERE p.product_code = 'P002' AND p.deleted = 0 LIMIT 1;

-- ---------- 14. 销售出库单 + 明细 ----------
INSERT IGNORE INTO biz_sales_outbound (outbound_no, sales_order_id, customer_id, warehouse_id, outbound_date, total_amount, status, remark, create_by, deleted)
SELECT 'OB202403001', @so_id,
  (SELECT id FROM biz_customer WHERE customer_code = 'CUS001' AND deleted = 0 LIMIT 1),
  (SELECT id FROM biz_warehouse WHERE warehouse_code = 'WH01' AND deleted = 0 LIMIT 1),
  '2024-03-12', 10400.00, 'confirmed', '关联SO202403001 部分出库', 1, 0
FROM DUAL WHERE @so_id IS NOT NULL;

SET @ob_id = (SELECT id FROM biz_sales_outbound WHERE outbound_no = 'OB202403001' AND deleted = 0 LIMIT 1);
INSERT IGNORE INTO biz_sales_outbound_detail (outbound_id, product_id, quantity, price, amount, deleted)
SELECT @ob_id, (SELECT id FROM biz_product WHERE product_code = 'P001' AND deleted = 0 LIMIT 1), 1, 5200.0000, 5200.00, 0
UNION ALL
SELECT @ob_id, (SELECT id FROM biz_product WHERE product_code = 'P002' AND deleted = 0 LIMIT 1), 30, 68.0000, 2040.00, 0;

-- ---------- 15. 销售收款 ----------
INSERT IGNORE INTO biz_sales_receipt (receipt_no, customer_id, receipt_date, amount, fund_account_id, sales_order_ids, status, remark, create_by, deleted)
SELECT 'SR202403001',
  (SELECT id FROM biz_customer WHERE customer_code = 'CUS001' AND deleted = 0 LIMIT 1),
  '2024-03-13', 7000.00,
  (SELECT id FROM biz_fund_account WHERE account_code = 'ACC01' AND deleted = 0 LIMIT 1),
  CONCAT(IFNULL(@so_id, '')), 'confirmed', '部分收款', 1, 0
FROM DUAL WHERE EXISTS (SELECT 1 FROM biz_fund_account WHERE account_code = 'ACC01' AND deleted = 0 LIMIT 1);

-- ---------- 16. 库存（与入库/出库一致：主仓 P002 余70、P003 余20；P001 演示 5 台）----------
INSERT INTO biz_inventory (warehouse_id, product_id, quantity, cost_price, amount, lock_quantity)
SELECT w.id, p.id, 70, 45.0000, 3150.00, 0
FROM biz_warehouse w, biz_product p WHERE w.warehouse_code = 'WH01' AND p.product_code = 'P002' AND w.deleted = 0 AND p.deleted = 0
ON DUPLICATE KEY UPDATE quantity = VALUES(quantity), cost_price = VALUES(cost_price), amount = VALUES(amount);
INSERT INTO biz_inventory (warehouse_id, product_id, quantity, cost_price, amount, lock_quantity)
SELECT w.id, p.id, 20, 120.0000, 2400.00, 0
FROM biz_warehouse w, biz_product p WHERE w.warehouse_code = 'WH01' AND p.product_code = 'P003' AND w.deleted = 0 AND p.deleted = 0
ON DUPLICATE KEY UPDATE quantity = VALUES(quantity), cost_price = VALUES(cost_price), amount = VALUES(amount);
INSERT INTO biz_inventory (warehouse_id, product_id, quantity, cost_price, amount, lock_quantity)
SELECT w.id, p.id, 5, 4500.0000, 22500.00, 0
FROM biz_warehouse w, biz_product p WHERE w.warehouse_code = 'WH01' AND p.product_code = 'P001' AND w.deleted = 0 AND p.deleted = 0
ON DUPLICATE KEY UPDATE quantity = VALUES(quantity), cost_price = VALUES(cost_price), amount = VALUES(amount);

-- ---------- 17. 商品流水（示例：采购入库、销售出库）----------
INSERT IGNORE INTO biz_inventory_log (warehouse_id, product_id, biz_type, biz_no, quantity_change, quantity_after, cost_price, amount_change, amount_after, biz_date)
SELECT w.id, p.id, 'purchase_inbound', 'PI202403001', 100, 100, 45.0000, 4500.00, 4500.00, '2024-03-05'
FROM biz_warehouse w, biz_product p WHERE w.warehouse_code = 'WH01' AND p.product_code = 'P002' AND w.deleted = 0 AND p.deleted = 0
UNION ALL
SELECT w.id, p.id, 'purchase_inbound', 'PI202403001', 20, 20, 120.0000, 2400.00, 2400.00, '2024-03-05'
FROM biz_warehouse w, biz_product p WHERE w.warehouse_code = 'WH01' AND p.product_code = 'P003' AND w.deleted = 0 AND p.deleted = 0
UNION ALL
SELECT w.id, p.id, 'sales_outbound', 'OB202403001', -30, 70, 45.0000, -1350.00, 3150.00, '2024-03-12'
FROM biz_warehouse w, biz_product p WHERE w.warehouse_code = 'WH01' AND p.product_code = 'P002' AND w.deleted = 0 AND p.deleted = 0
UNION ALL
SELECT w.id, p.id, 'sales_outbound', 'OB202403001', -1, 4, 4500.0000, -4500.00, 18000.00, '2024-03-12'
FROM biz_warehouse w, biz_product p WHERE w.warehouse_code = 'WH01' AND p.product_code = 'P001' AND w.deleted = 0 AND p.deleted = 0;

-- ---------- 18. 调拨单 + 明细（WH01 -> WH02，P003 调 5 箱）----------
INSERT IGNORE INTO biz_transfer_order (transfer_no, out_warehouse_id, in_warehouse_id, transfer_date, status, remark, create_by, deleted)
SELECT 'TR202403001',
  (SELECT id FROM biz_warehouse WHERE warehouse_code = 'WH01' AND deleted = 0 LIMIT 1),
  (SELECT id FROM biz_warehouse WHERE warehouse_code = 'WH02' AND deleted = 0 LIMIT 1),
  '2024-03-15', 'confirmed', '主仓调成品仓', 1, 0
FROM DUAL WHERE EXISTS (SELECT 1 FROM biz_warehouse WHERE warehouse_code = 'WH01' AND deleted = 0 LIMIT 1);

SET @tr_id = (SELECT id FROM biz_transfer_order WHERE transfer_no = 'TR202403001' AND deleted = 0 LIMIT 1);
INSERT IGNORE INTO biz_transfer_order_detail (transfer_id, product_id, quantity, deleted)
SELECT @tr_id, (SELECT id FROM biz_product WHERE product_code = 'P003' AND deleted = 0 LIMIT 1), 5, 0
FROM DUAL WHERE @tr_id IS NOT NULL;

-- ---------- 19. 资金流水（付款、收款示例）----------
INSERT IGNORE INTO biz_fund_flow (flow_no, fund_account_id, flow_type, amount, balance_after, biz_type, biz_no, flow_date, remark, create_by)
SELECT 'FL202403001', (SELECT id FROM biz_fund_account WHERE account_code = 'ACC01' AND deleted = 0 LIMIT 1),
  'purchase_payment', -5000.00, -5000.00, 'purchase_payment', 'PP202403001', '2024-03-06', '采购付款', 1
FROM DUAL WHERE EXISTS (SELECT 1 FROM biz_fund_account WHERE account_code = 'ACC01' AND deleted = 0 LIMIT 1);
INSERT IGNORE INTO biz_fund_flow (flow_no, fund_account_id, flow_type, amount, balance_after, biz_type, biz_no, flow_date, remark, create_by)
SELECT 'FL202403002', (SELECT id FROM biz_fund_account WHERE account_code = 'ACC01' AND deleted = 0 LIMIT 1),
  'sales_receipt', 7000.00, 2000.00, 'sales_receipt', 'SR202403001', '2024-03-13', '销售收款', 1
FROM DUAL WHERE EXISTS (SELECT 1 FROM biz_fund_account WHERE account_code = 'ACC01' AND deleted = 0 LIMIT 1);

-- ---------- 20. 资金转账 ----------
INSERT IGNORE INTO biz_fund_transfer (transfer_no, out_account_id, in_account_id, amount, transfer_date, status, remark, create_by, deleted)
SELECT 'FT202403001',
  (SELECT id FROM biz_fund_account WHERE account_code = 'ACC01' AND deleted = 0 LIMIT 1),
  (SELECT id FROM biz_fund_account WHERE account_code = 'ACC02' AND deleted = 0 LIMIT 1),
  1000.00, '2024-03-20', 'confirmed', '银行转现金', 1, 0
FROM DUAL WHERE EXISTS (SELECT 1 FROM biz_fund_account WHERE account_code = 'ACC01' AND deleted = 0 LIMIT 1);

-- ---------- 21. 对账单 ----------
INSERT IGNORE INTO biz_reconciliation (reconciliation_no, fund_account_id, reconciliation_date, system_balance, actual_balance, diff_amount, status, remark, create_by, deleted)
SELECT 'RC202403001', (SELECT id FROM biz_fund_account WHERE account_code = 'ACC01' AND deleted = 0 LIMIT 1),
  '2024-03-31', 2000.00, 2000.00, 0.00, 'matched', '3月末对账', 1, 0
FROM DUAL WHERE EXISTS (SELECT 1 FROM biz_fund_account WHERE account_code = 'ACC01' AND deleted = 0 LIMIT 1);

-- ---------- 22. 看板统计（可选）----------
INSERT IGNORE INTO biz_dashboard_stats (stat_date, stat_type, stat_key, stat_value, extra_json) VALUES
('2024-03-01', 'daily_sales', '', 0, NULL),
('2024-03-01', 'daily_purchase', '', 6900.00, NULL),
('2024-03-12', 'daily_sales', '', 7240.00, NULL),
('2024-03-31', 'inventory_cost', '', 27600.00, NULL);
