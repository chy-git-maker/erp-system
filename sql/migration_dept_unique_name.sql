-- 部门管理：解决同级下部门名称重复问题
-- 1. 删除重复部门（同一上级下同名只保留 id 最小的一条）
-- 2. 增加唯一约束：同一 parent_id 下 dept_name 不可重复
SET NAMES utf8mb4;

-- 用临时表避免 DELETE 与子查询同表报错
DROP TEMPORARY TABLE IF EXISTS _dept_keep;
CREATE TEMPORARY TABLE _dept_keep AS
SELECT parent_id, dept_name, MIN(id) AS keep_id
FROM sys_dept
WHERE deleted = 0
GROUP BY parent_id, dept_name
HAVING COUNT(*) > 1;

-- 删除重复记录（保留 keep_id，其余物理删除）
DELETE d FROM sys_dept d
INNER JOIN _dept_keep t ON d.parent_id = t.parent_id AND d.dept_name = t.dept_name AND d.deleted = 0 AND d.id <> t.keep_id;

DROP TEMPORARY TABLE IF EXISTS _dept_keep;

-- 添加唯一约束：同一上级部门下部门名称不可重复
-- MySQL 8.0+ 支持 DROP INDEX IF EXISTS；低版本若报错可先手工删除已存在的 uk_parent_dept_name
ALTER TABLE sys_dept DROP INDEX IF EXISTS uk_parent_dept_name;
ALTER TABLE sys_dept ADD UNIQUE KEY uk_parent_dept_name (parent_id, dept_name);
