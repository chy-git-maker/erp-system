-- 新增「普通用户」角色及菜单权限（用于切换用户功能）
-- 执行前请先：USE erp;
-- 若 init_data.sql 已包含角色 7 可跳过本脚本

SET NAMES utf8mb4;

-- 插入普通用户角色（若 id=7 已存在则跳过）
INSERT INTO sys_role (id, role_code, role_name, data_scope, sort_order, status, deleted)
SELECT 7, 'normal_user', '普通用户', 4, 6, 1, 0 FROM (SELECT 1) t
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE id = 7 AND deleted = 0);

-- 普通用户菜单：仅业务与基础数据，不含系统管理（已存在则忽略）
INSERT IGNORE INTO sys_role_menu (role_id, menu_id)
SELECT 7, id FROM sys_menu
WHERE deleted = 0 AND id != 2 AND (parent_id != 2 AND id NOT IN (100, 101, 102));
