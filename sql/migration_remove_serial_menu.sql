-- 移除「序列号追踪」菜单（删除序列号功能后执行，使侧栏不再显示该菜单）
-- 若库中菜单 ID 与 init_data 不一致，可改为：DELETE FROM sys_role_menu WHERE menu_id IN (SELECT id FROM (SELECT id FROM sys_menu WHERE path = '/inventory/serial') t); DELETE FROM sys_menu WHERE path = '/inventory/serial';

DELETE FROM sys_role_menu WHERE menu_id IN (SELECT id FROM (SELECT id FROM sys_menu WHERE path = '/inventory/serial') t);
DELETE FROM sys_menu WHERE path = '/inventory/serial';
