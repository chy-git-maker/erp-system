-- 将库存管理下 path=/inventory/tracking 的菜单名称改为「货品追踪」（避免乱码：使用 utf8mb4 字符集）
UPDATE sys_menu SET menu_name = _utf8mb4'货品追踪' WHERE path = '/inventory/tracking' AND deleted = 0;
