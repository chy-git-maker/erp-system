-- 商品流水补录：将销售管理模块中已确认的销售出库单写入商品流水（biz_inventory_log），使销售出库在商品流水中可查
-- 使用方式：在已建库且存在 biz_sales_outbound、biz_sales_outbound_detail、biz_inventory_log 的前提下执行
-- 仅对 status='confirmed' 且尚未在商品流水中存在记录的出库单，按明细写入销售出库流水（数量为负、成本取自当前库存）

INSERT INTO biz_inventory_log (warehouse_id, product_id, biz_type, biz_no, biz_detail_id, quantity_change, quantity_after, cost_price, amount_change, amount_after, biz_date)
SELECT
  o.warehouse_id,
  d.product_id,
  'sales_outbound',
  o.outbound_no,
  d.id,
  -d.quantity,
  NULL,
  (SELECT COALESCE(inv.cost_price, 0) FROM biz_inventory inv WHERE inv.warehouse_id = o.warehouse_id AND inv.product_id = d.product_id LIMIT 1),
  -ROUND((SELECT COALESCE(inv.cost_price, 0) FROM biz_inventory inv WHERE inv.warehouse_id = o.warehouse_id AND inv.product_id = d.product_id LIMIT 1) * d.quantity, 2),
  NULL,
  COALESCE(o.outbound_date, CURDATE())
FROM biz_sales_outbound o
INNER JOIN biz_sales_outbound_detail d ON d.outbound_id = o.id AND d.deleted = 0
WHERE o.deleted = 0 AND o.status = 'confirmed'
  AND NOT EXISTS (SELECT 1 FROM biz_inventory_log l WHERE l.biz_type = 'sales_outbound' AND l.biz_no = o.outbound_no LIMIT 1);
