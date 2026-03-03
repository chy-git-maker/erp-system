-- 库存管理下新增「货品追踪」子菜单（通过采购订单、销售订单追踪商品）
-- 使用方式：在已建库且存在 sys_menu、sys_role_menu 的前提下执行；若 init_data 已包含本菜单则无需执行

INSERT INTO sys_menu (parent_id, menu_name, menu_type, path, component, perms, icon, sort_order, status, visible, deleted)
SELECT m.id, _utf8mb4'货品追踪', 2, '/inventory/tracking', 'inventory/tracking/index', 'inventory:tracking:list', 'List', 4, 1, 1, 0
FROM sys_menu m
WHERE m.path = '/inventory' AND (m.parent_id = 0 OR m.parent_id IS NULL) AND m.deleted = 0
  AND NOT EXISTS (SELECT 1 FROM sys_menu t WHERE t.path = '/inventory/tracking' AND t.deleted = 0)
LIMIT 1;

-- 为超级管理员(1)、管理员(2)分配新菜单（若已存在则忽略）
INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu WHERE path = '/inventory/tracking' AND deleted = 0 LIMIT 1;
INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT 2, id FROM sys_menu WHERE path = '/inventory/tracking' AND deleted = 0 LIMIT 1;
