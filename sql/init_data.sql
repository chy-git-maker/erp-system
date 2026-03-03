-- 初始化：管理员账号与基础角色、菜单（执行 schema.sql 后再执行本脚本）
SET NAMES utf8mb4;

-- 部门（树形：总公司 -> 一级部门 -> 二级部门，含负责人、电话便于部门管理展示）
INSERT INTO sys_dept (id, parent_id, dept_name, sort_order, leader, phone, status, deleted) VALUES
(1, 0, '总公司', 0, NULL, NULL, 1, 0),
(2, 1, '销售部', 1, '张经理', '13800001001', 1, 0),
(3, 1, '采购部', 2, '李经理', '13800001002', 1, 0),
(4, 1, '财务部', 3, '王经理', '13800001003', 1, 0),
(5, 1, '仓储部', 4, '赵经理', '13800001004', 1, 0);
-- 二级部门（销售/采购/财务/仓储下属）
INSERT INTO sys_dept (parent_id, dept_name, sort_order, leader, phone, status, deleted) VALUES
(2, '华东销售组', 1, NULL, NULL, 1, 0),
(2, '华南销售组', 2, NULL, NULL, 1, 0),
(3, '采购一组', 1, NULL, NULL, 1, 0),
(3, '采购二组', 2, NULL, NULL, 1, 0),
(4, '会计科', 1, NULL, NULL, 1, 0),
(4, '出纳科', 2, NULL, NULL, 1, 0),
(5, '成品库管理组', 1, NULL, NULL, 1, 0),
(5, '原料库管理组', 2, NULL, NULL, 1, 0);

-- 数据字典类型（系统管理-数据字典模块）
INSERT INTO sys_dict_type (dict_type, dict_name, status, remark, deleted) VALUES
('user_status', '用户状态', 1, '系统用户启用/禁用', 0),
('gender', '性别', 1, '用户性别', 0),
('yes_no', '是否', 1, '通用是否', 0),
('order_status', '订单状态', 1, '采购/销售订单状态', 0),
('inbound_status', '入库单状态', 1, '采购入库状态', 0),
('outbound_status', '出库单状态', 1, '销售出库状态', 0),
('account_type', '资金账户类型', 1, '银行/现金/支付宝等', 0),
('unit_type', '计量单位', 1, '商品单位', 0),
('payment_status', '付款/收款状态', 1, '草稿/已确认', 0),
('reconciliation_status', '对账状态', 1, '待对账/已匹配/未匹配', 0),
('transfer_status', '调拨单状态', 1, '调拨单状态', 0),
('menu_type', '菜单类型', 1, '目录/菜单/按钮', 0),
('data_scope', '数据权限范围', 1, '角色数据权限', 0),
('cost_method', '成本核算方式', 1, '商品成本核算', 0),
('log_status', '操作结果', 1, '操作日志成功/失败', 0),
('notice_type', '通知类型', 1, '系统通知分类', 0),
('invoice_type', '发票类型', 1, '供应商/客户发票', 0),
('currency', '币种', 1, '结算币种', 0),
('audit_status', '审核状态', 1, '通用审核', 0);

-- 数据字典项（系统管理-数据字典-字典项）
INSERT INTO sys_dict_data (dict_type, dict_label, dict_value, sort_order, status, remark, deleted) VALUES
('user_status', '正常', '1', 1, 1, NULL, 0),
('user_status', '禁用', '0', 2, 1, NULL, 0),
('gender', '未知', '0', 0, 1, NULL, 0),
('gender', '男', '1', 1, 1, NULL, 0),
('gender', '女', '2', 2, 1, NULL, 0),
('yes_no', '否', '0', 0, 1, NULL, 0),
('yes_no', '是', '1', 1, 1, NULL, 0),
('order_status', '草稿', 'draft', 1, 1, NULL, 0),
('order_status', '已确认', 'confirmed', 2, 1, NULL, 0),
('order_status', '部分入库', 'partial_inbound', 3, 1, NULL, 0),
('order_status', '入库完成', 'inbound_done', 4, 1, NULL, 0),
('order_status', '已关闭', 'closed', 5, 1, NULL, 0),
('order_status', '部分出库', 'partial_outbound', 6, 1, NULL, 0),
('order_status', '出库完成', 'outbound_done', 7, 1, NULL, 0),
('order_status', '已取消', 'cancelled', 8, 1, NULL, 0),
('inbound_status', '草稿', 'draft', 1, 1, NULL, 0),
('inbound_status', '已确认', 'confirmed', 2, 1, NULL, 0),
('inbound_status', '已取消', 'cancelled', 3, 1, NULL, 0),
('outbound_status', '草稿', 'draft', 1, 1, NULL, 0),
('outbound_status', '已确认', 'confirmed', 2, 1, NULL, 0),
('outbound_status', '已取消', 'cancelled', 3, 1, NULL, 0),
('account_type', '银行', 'bank', 1, 1, NULL, 0),
('account_type', '现金', 'cash', 2, 1, NULL, 0),
('account_type', '支付宝', 'alipay', 3, 1, NULL, 0),
('account_type', '微信', 'wechat', 4, 1, NULL, 0),
('account_type', '其他', 'other', 5, 1, NULL, 0),
('unit_type', '个', '个', 1, 1, NULL, 0),
('unit_type', '台', '台', 2, 1, NULL, 0),
('unit_type', '件', '件', 3, 1, NULL, 0),
('unit_type', '箱', '箱', 4, 1, NULL, 0),
('unit_type', '千克', '千克', 5, 1, NULL, 0),
('unit_type', '米', '米', 6, 1, NULL, 0),
('unit_type', '支', '支', 7, 1, NULL, 0),
('unit_type', '瓶', '瓶', 8, 1, NULL, 0),
('unit_type', '盒', '盒', 9, 1, NULL, 0),
('unit_type', '包', '包', 10, 1, NULL, 0),
('unit_type', '套', '套', 11, 1, NULL, 0),
('unit_type', '升', '升', 12, 1, NULL, 0),
('unit_type', '吨', '吨', 13, 1, NULL, 0),
('payment_status', '草稿', 'draft', 1, 1, NULL, 0),
('payment_status', '已确认', 'confirmed', 2, 1, NULL, 0),
('reconciliation_status', '待对账', 'pending', 1, 1, NULL, 0),
('reconciliation_status', '已匹配', 'matched', 2, 1, NULL, 0),
('reconciliation_status', '未匹配', 'unmatched', 3, 1, NULL, 0),
('transfer_status', '草稿', 'draft', 1, 1, NULL, 0),
('transfer_status', '已确认', 'confirmed', 2, 1, NULL, 0),
('menu_type', '目录', '1', 1, 1, '一级菜单目录', 0),
('menu_type', '菜单', '2', 2, 1, '二级菜单页', 0),
('menu_type', '按钮', '3', 3, 1, '功能按钮权限', 0),
('data_scope', '全部数据', '1', 1, 1, '无数据权限限制', 0),
('data_scope', '本部门', '2', 2, 1, '仅本部门', 0),
('data_scope', '本部门及子部门', '3', 3, 1, '本部门及下级', 0),
('data_scope', '仅本人', '4', 4, 1, '仅自己创建/负责', 0),
('data_scope', '自定义', '5', 5, 1, '指定部门', 0),
('cost_method', '先进先出', 'FIFO', 1, 1, '先入库先出库', 0),
('cost_method', '加权平均', 'WEIGHTED_AVG', 2, 1, '按加权平均单价', 0),
('log_status', '成功', '1', 1, 1, NULL, 0),
('log_status', '失败', '0', 2, 1, NULL, 0),
('notice_type', '系统通知', 'system', 1, 1, NULL, 0),
('notice_type', '审批通知', 'approval', 2, 1, NULL, 0),
('notice_type', '业务提醒', 'business', 3, 1, NULL, 0),
('invoice_type', '增值税专用发票', 'special', 1, 1, '13%或9%等', 0),
('invoice_type', '增值税普通发票', 'normal', 2, 1, NULL, 0),
('invoice_type', '电子普通发票', 'electronic', 3, 1, NULL, 0),
('invoice_type', '不开票', 'none', 4, 1, NULL, 0),
('currency', '人民币', 'CNY', 1, 1, NULL, 0),
('currency', '美元', 'USD', 2, 1, NULL, 0),
('currency', '欧元', 'EUR', 3, 1, NULL, 0),
('currency', '港币', 'HKD', 4, 1, NULL, 0),
('audit_status', '待审核', 'pending', 1, 1, NULL, 0),
('audit_status', '已通过', 'approved', 2, 1, NULL, 0),
('audit_status', '已驳回', 'rejected', 3, 1, NULL, 0);

-- 系统参数配置（系统管理-参数配置模块，重复执行时更新）
INSERT INTO sys_config (config_key, config_value, config_name, remark, deleted) VALUES
('sys.name', '企业资源管理系统', '系统名称', '登录页、浏览器标题等展示', 0),
('sys.copyright', '© 2024 企业资源管理系统', '版权信息', '页脚版权', 0),
('sys.version', '1.0.0', '系统版本', '关于页版本号', 0),
('sys.company', '示例科技有限公司', '公司名称', '用于单据、报表抬头', 0),
('sys.default.page.size', '10', '默认分页条数', '列表每页条数', 0),
('sys.upload.max.size', '10485760', '上传文件大小限制(字节)', '默认10MB', 0),
('sys.token.expire.minutes', '120', 'Token 过期时间(分钟)', '登录态有效期', 0),
('sys.password.min.length', '6', '密码最小长度', '用户密码规则', 0),
('sys.log.retention.days', '90', '操作日志保留天数', '超过自动清理，0表示不限制', 0)
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value), config_name = VALUES(config_name), remark = VALUES(remark);

-- 操作日志示例（系统管理-操作日志模块，便于列表有数据展示）
INSERT INTO sys_operation_log (user_id, username, module, operation, method, request_url, request_method, request_param, response_result, ip, status, error_msg, cost_time, create_time) VALUES
(1, 'admin', '认证模块', '登录', 'com.erp.controller.AuthController.login', '/api/auth/login', 'POST', '{"username":"admin"}', '{"code":200}', '127.0.0.1', 1, NULL, 125, DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(1, 'admin', '用户管理', '查询列表', 'com.erp.controller.SysUserController.list', '/api/system/user/list', 'GET', '{"pageNum":1,"pageSize":10}', '{"code":200,"data":{}}', '127.0.0.1', 1, NULL, 45, DATE_SUB(NOW(), INTERVAL 1 HOUR)),
(1, 'admin', '角色管理', '查询列表', 'com.erp.controller.SysRoleController.list', '/api/system/role/list', 'GET', '{"pageNum":1,"pageSize":10}', '{"code":200}', '127.0.0.1', 1, NULL, 38, DATE_SUB(NOW(), INTERVAL 50 MINUTE)),
(1, 'admin', '部门管理', '查询树', 'com.erp.controller.SysDeptController.tree', '/api/system/dept/tree', 'GET', NULL, '{"code":200}', '127.0.0.1', 1, NULL, 22, DATE_SUB(NOW(), INTERVAL 40 MINUTE)),
(1, 'admin', '数据字典', '按类型查字典项', 'com.erp.controller.SysDictDataController.listByType', '/api/system/dict/data/order_status', 'GET', NULL, '{"code":200}', '127.0.0.1', 1, NULL, 15, DATE_SUB(NOW(), INTERVAL 30 MINUTE)),
(1, 'admin', '参数配置', '查询列表', 'com.erp.controller.SysConfigController.list', '/api/system/config/list', 'GET', '{"pageNum":1,"pageSize":10}', '{"code":200}', '127.0.0.1', 1, NULL, 28, DATE_SUB(NOW(), INTERVAL 20 MINUTE)),
(1, 'admin', '参数配置', '修改', 'com.erp.controller.SysConfigController.update', '/api/system/config/update', 'PUT', '{"id":1,"configKey":"sys.name","configValue":"企业资源管理系统"}', '{"code":200}', '127.0.0.1', 1, NULL, 52, DATE_SUB(NOW(), INTERVAL 15 MINUTE)),
(1, 'admin', '供应商', '查询列表', 'com.erp.controller.BizSupplierController.list', '/api/base/supplier/list', 'GET', '{"pageNum":1,"pageSize":10}', '{"code":200}', '127.0.0.1', 1, NULL, 68, DATE_SUB(NOW(), INTERVAL 10 MINUTE)),
(1, 'admin', '认证模块', '登出', 'com.erp.controller.AuthController.logout', '/api/auth/logout', 'POST', NULL, '{"code":200}', '127.0.0.1', 1, NULL, 8, DATE_SUB(NOW(), INTERVAL 5 MINUTE));

-- 角色
INSERT INTO sys_role (id, role_code, role_name, data_scope, sort_order, status, deleted) VALUES
(1, 'super_admin', '超级管理员', 1, 0, 1, 0),
(2, 'admin', '管理员', 1, 1, 1, 0),
(3, 'finance', '财务', 1, 2, 1, 0),
(4, 'purchase', '采购', 1, 3, 1, 0),
(5, 'sales', '销售', 4, 4, 1, 0),
(6, 'warehouse', '仓管', 1, 5, 1, 0),
(7, 'normal_user', '普通用户', 4, 6, 1, 0);

-- 管理员用户由应用首次启动时自动创建（DataInitRunner），用户名 admin 与 user（普通用户）。
-- 若需预先插入：执行应用一次后，用 API 或直接插入并加密密码。

-- 菜单（一级目录 + 二级菜单）
INSERT INTO sys_menu (id, parent_id, menu_name, menu_type, path, component, perms, icon, sort_order, visible, status, deleted) VALUES
(1, 0, '数据大屏', 1, '/dashboard', null, null, 'DataLine', 0, 1, 1, 0),
(2, 0, '系统管理', 1, '/system', null, null, 'Setting', 100, 1, 1, 0),
(3, 2, '用户管理', 2, '/system/user', 'system/user/index', 'system:user:list', 'User', 1, 1, 1, 0),
(4, 2, '角色管理', 2, '/system/role', 'system/role/index', 'system:role:list', 'UserFilled', 2, 1, 1, 0),
(5, 2, '菜单管理', 2, '/system/menu', 'system/menu/index', 'system:menu:list', 'Menu', 3, 1, 1, 0),
(6, 2, '部门管理', 2, '/system/dept', 'system/dept/index', 'system:dept:list', 'OfficeBuilding', 4, 1, 1, 0),
(7, 2, '数据字典', 2, '/system/dict', 'system/dict/index', 'system:dict:list', 'Notebook', 5, 1, 1, 0),
(8, 2, '参数配置', 2, '/system/config', 'system/config/index', 'system:config:list', 'Tools', 6, 1, 1, 0),
(9, 2, '操作日志', 2, '/system/log', 'system/log/index', 'system:log:list', 'Document', 7, 1, 1, 0),
(10, 0, '基础数据', 1, '/base', null, null, 'Box', 10, 1, 1, 0),
(11, 10, '供应商', 2, '/base/supplier', 'base/supplier/index', 'base:supplier:list', 'Postcard', 1, 1, 1, 0),
(12, 10, '客户', 2, '/base/customer', 'base/customer/index', 'base:customer:list', 'User', 2, 1, 1, 0),
(13, 10, '商品分类', 2, '/base/category', 'base/category/index', 'base:category:list', 'Folder', 3, 1, 1, 0),
(14, 10, '商品管理', 2, '/base/product', 'base/product/index', 'base:product:list', 'Goods', 4, 1, 1, 0),
(15, 10, '仓库', 2, '/base/warehouse', 'base/warehouse/index', 'base:warehouse:list', 'House', 5, 1, 1, 0),
(20, 0, '采购管理', 1, '/purchase', null, null, 'ShoppingCart', 20, 1, 1, 0),
(21, 20, '采购订单', 2, '/purchase/order', 'purchase/order/index', 'purchase:order:list', 'List', 1, 1, 1, 0),
(22, 20, '采购入库', 2, '/purchase/inbound', 'purchase/inbound/index', 'purchase:inbound:list', 'Upload', 2, 1, 1, 0),
(23, 20, '采购付款', 2, '/purchase/payment', 'purchase/payment/index', 'purchase:payment:list', 'Money', 3, 1, 1, 0),
(30, 0, '销售管理', 1, '/sales', null, null, 'Sell', 30, 1, 1, 0),
(31, 30, '销售订单', 2, '/sales/order', 'sales/order/index', 'sales:order:list', 'List', 1, 1, 1, 0),
(32, 30, '销售出库', 2, '/sales/outbound', 'sales/outbound/index', 'sales:outbound:list', 'Download', 2, 1, 1, 0),
(33, 30, '销售收款', 2, '/sales/receipt', 'sales/receipt/index', 'sales:receipt:list', 'Money', 3, 1, 1, 0),
(40, 0, '库存管理', 1, '/inventory', null, null, 'Box', 40, 1, 1, 0),
(41, 40, '库存查询', 2, '/inventory/list', 'inventory/list/index', 'inventory:list', 'Grid', 1, 1, 1, 0),
(42, 40, '商品流水', 2, '/inventory/log', 'inventory/log/index', 'inventory:log:list', 'Document', 2, 1, 1, 0),
(43, 40, '调拨单', 2, '/inventory/transfer', 'inventory/transfer/index', 'inventory:transfer:list', 'Sort', 3, 1, 1, 0),
(44, 40, '货品追踪', 2, '/inventory/tracking', 'inventory/tracking/index', 'inventory:tracking:list', 'List', 4, 1, 1, 0),
(50, 0, '资金管理', 1, '/fund', null, null, 'Wallet', 50, 1, 1, 0),
(51, 50, '资金账户', 2, '/fund/account', 'fund/account/index', 'fund:account:list', 'CreditCard', 1, 1, 1, 0),
(52, 50, '资金流水', 2, '/fund/flow', 'fund/flow/index', 'fund:flow:list', 'List', 2, 1, 1, 0),
(53, 50, '转账', 2, '/fund/transfer', 'fund/transfer/index', 'fund:transfer:list', 'Switch', 3, 1, 1, 0),
(54, 50, '对账单', 2, '/fund/reconciliation', 'fund/reconciliation/index', 'fund:reconciliation:list', 'Tickets', 4, 1, 1, 0),
(100, 3, '用户新增', 3, null, null, 'system:user:add', null, 1, 1, 1, 0),
(101, 3, '用户编辑', 3, null, null, 'system:user:edit', null, 2, 1, 1, 0),
(102, 3, '用户删除', 3, null, null, 'system:user:delete', null, 3, 1, 1, 0);

-- 超级管理员拥有所有菜单
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 1, id FROM sys_menu WHERE deleted = 0;

-- 管理员拥有所有菜单（与超级管理员一致，便于切换演示）
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 2, id FROM sys_menu WHERE deleted = 0;

-- 普通用户：仅业务与基础数据，不含系统管理及系统下所有子菜单（含按钮权限）
INSERT INTO sys_role_menu (role_id, menu_id)
SELECT 7, id FROM sys_menu WHERE deleted = 0 AND id != 2 AND (parent_id != 2 AND id NOT IN (100, 101, 102));

-- ===================== 基础数据（供应商、客户、商品分类、商品、仓库）=====================

-- 供应商
INSERT INTO biz_supplier (supplier_code, supplier_name, short_name, contact, phone, address, tax_no, bank_name, bank_account, status, remark, create_by, deleted) VALUES
('SUP001', '华东原料有限公司', '华东原料', '张经理', '13800138001', '上海市浦东新区XX路1号', '91310000MA1FL01X0A', '中国工商银行上海浦东支行', '6222021234567890', 1, '主要原料供应商', 1, 0),
('SUP002', '华南设备供应商', '华南设备', '李经理', '13800138002', '广州市天河区XX大道2号', '91440100MA5CL02X0B', '中国建设银行广州天河支行', '6227001234567890', 1, '设备及配件', 1, 0),
('SUP003', '北方办公用品批发', '北方办公', '王经理', '13800138003', '北京市朝阳区XX街3号', '91110105MA01C03X0C', '中国农业银行北京朝阳支行', '6228481234567890', 1, '办公用品', 1, 0),
('SUP004', '江浙包装材料厂', '江浙包装', '陈经理', '13800138004', '苏州市吴中区XX工业园', '91320506MA1MN04X0D', '中国银行苏州吴中支行', '6216611234567890', 1, '包装材料', 1, 0),
('SUP005', '西南五金供应商', '西南五金', '刘经理', '13800138005', '成都市武侯区XX路5号', '91510100MA61Q05X0E', '交通银行成都武侯支行', '6222601234567890', 1, '五金配件', 1, 0);

-- 客户
INSERT INTO biz_customer (customer_code, customer_name, short_name, contact, phone, address, tax_no, bank_name, bank_account, salesman_id, status, remark, create_by, deleted) VALUES
('CUS001', '某某科技有限公司', '某某科技', '赵经理', '13900139001', '深圳市南山区XX路10号', '91440300MA5D1234X0', '招商银行深圳南山支行', '6226091234567890', 1, 1, '重点客户', 1, 0),
('CUS002', '某某贸易公司', '某某贸易', '钱经理', '13900139002', '杭州市西湖区XX街20号', '91330100MA27B234X0', '中国工商银行杭州西湖支行', '6222022345678901', 1, 1, NULL, 1, 0),
('CUS003', '某某制造厂', '某某制造', '孙经理', '13900139003', '苏州市工业园区XX大道30号', '91320594MA1MC345X0', '中国建设银行苏州工业园支行', '6227002345678901', 1, 1, NULL, 1, 0),
('CUS004', '华东零售连锁', '华东零售', '周经理', '13900139004', '南京市鼓楼区XX路40号', '91320100MA1N456X0', '中国农业银行南京鼓楼支行', '6228482345678901', 1, 1, '零售渠道', 1, 0),
('CUS005', '北方电商公司', '北方电商', '吴经理', '13900139005', '天津市滨海新区XX大道50号', '91120116MA06K567X0', '中国银行天津滨海支行', '6216612345678901', 1, 1, NULL, 1, 0),
('CUS006', '华南商贸有限公司', '华南商贸', '郑经理', '13900139006', '广州市越秀区XX路60号', '91440100MA5D1678X0', '中国工商银行广州越秀支行', '6222023456789012', 1, 1, NULL, 1, 0),
('CUS007', '中部工业集团', '中部工业', '王经理', '13900139007', '武汉市武昌区XX街70号', '91420100MA4K2789X0', '中国建设银行武汉武昌支行', '6227003456789012', 1, 1, NULL, 1, 0),
('CUS008', '西部供应链公司', '西部供应链', '冯经理', '13900139008', '西安市雁塔区XX大道80号', '91610100MA6T3890X0', '中国农业银行西安雁塔支行', '6228483456789012', 1, 1, NULL, 1, 0);

-- 商品分类（一级指定 id 便于商品引用；二级为子分类）
INSERT INTO biz_product_category (id, parent_id, category_name, sort_order, status, deleted) VALUES
(1, 0, '电子设备', 1, 1, 0),
(2, 0, '办公用品', 2, 1, 0),
(3, 0, '原材料', 3, 1, 0);
INSERT INTO biz_product_category (parent_id, category_name, sort_order, status, deleted) VALUES
(1, '电脑及配件', 1, 1, 0),
(1, '外设', 2, 1, 0),
(2, '纸品', 1, 1, 0),
(2, '文具', 2, 1, 0),
(3, '金属材料', 1, 1, 0),
(3, '化工原料', 2, 1, 0);

-- 商品（category_id 1=电子设备 2=办公用品 3=原材料；子分类约 4-9）
INSERT INTO biz_product (product_code, product_name, category_id, spec, unit, is_serial, purchase_price, sale_price, cost_method, status, remark, create_by, deleted) VALUES
('P001', '笔记本电脑', 1, '14寸标准版', '台', 1, 4500.0000, 5200.0000, 'FIFO', 1, '办公用笔记本', 1, 0),
('P002', '无线鼠标', 1, '标准', '个', 0, 45.0000, 68.0000, 'FIFO', 1, NULL, 1, 0),
('P003', 'A4复印纸', 2, '70g/包', '箱', 0, 120.0000, 158.0000, 'FIFO', 1, '500张/包 5包/箱', 1, 0),
('P004', '签字笔', 2, '0.5mm黑色', '支', 0, 2.5000, 4.0000, 'FIFO', 1, NULL, 1, 0),
('P005', '钢材', 3, 'Q235', '千克', 0, 4.2000, 5.5000, 'FIFO', 1, '原材料', 1, 0),
('P006', '键盘', 1, '有线标准', '个', 0, 85.0000, 120.0000, 'FIFO', 1, NULL, 1, 0),
('P007', '文件夹', 2, 'A4 5孔', '个', 0, 3.0000, 5.0000, 'FIFO', 1, NULL, 1, 0),
('P008', '铜线', 3, '2.5mm²', '千克', 0, 58.0000, 72.0000, 'FIFO', 1, '电线电缆', 1, 0);

-- 仓库
INSERT INTO biz_warehouse (warehouse_code, warehouse_name, address, keeper_id, status, remark, create_by, deleted) VALUES
('WH01', '主仓库', '公司园区A栋1层', NULL, 1, '主仓', 1, 0),
('WH02', '成品仓', '公司园区B栋1层', NULL, 1, '成品存放', 1, 0),
('WH03', '原料仓', '公司园区A栋2层', NULL, 1, '原材料', 1, 0),
('WH04', '次品/退货仓', '公司园区C栋1层', NULL, 1, '次品与退货', 1, 0);

-- ===================== 采购订单、销售订单、库存查询、资金账户 展示数据 =====================
-- 依赖：供应商 id 1-5、客户 1-5、商品 1-8、仓库 1-4（见上）

-- 资金账户（资金管理-资金账户）
INSERT INTO biz_fund_account (account_code, account_name, account_type, bank_name, bank_account, balance, status, remark, create_by, deleted) VALUES
('ACC01', '公司基本户', 'bank', '中国工商银行XX支行', '6222021234567890', 0.00, 1, '对公主账户', 1, 0),
('ACC02', '现金账户', 'cash', NULL, NULL, 0.00, 1, '现金', 1, 0),
('ACC03', '支付宝企业号', 'alipay', NULL, '企业支付宝', 0.00, 1, NULL, 1, 0);

-- 采购订单（采购管理-采购订单）订单1 + 明细（与后续采购入库关联，日期一致）
INSERT INTO biz_purchase_order (order_no, supplier_id, warehouse_id, order_date, total_amount, paid_amount, status, remark, create_by, deleted) VALUES
('PO202401001', 1, 1, '2024-01-15', 9690.00, 0.00, 'confirmed', '年初采购办公设备', 1, 0);
SET @po1_id = LAST_INSERT_ID();
INSERT INTO biz_purchase_order_detail (order_id, product_id, quantity, inbound_quantity, price, amount, deleted) VALUES
(@po1_id, 1, 2, 0, 4500.0000, 9000.00, 0),
(@po1_id, 2, 15, 0, 46.0000, 690.00, 0);
-- 采购订单2 + 明细
INSERT INTO biz_purchase_order (order_no, supplier_id, warehouse_id, order_date, total_amount, paid_amount, status, remark, create_by, deleted) VALUES
('PO202402001', 2, 1, '2024-02-01', 3085.00, 0.00, 'draft', '办公用品补货', 1, 0);
SET @po2_id = LAST_INSERT_ID();
INSERT INTO biz_purchase_order_detail (order_id, product_id, quantity, inbound_quantity, price, amount, deleted) VALUES
(@po2_id, 6, 10, 0, 85.0000, 850.00, 0),
(@po2_id, 3, 10, 0, 120.0000, 1200.00, 0),
(@po2_id, 4, 100, 0, 2.5000, 250.00, 0);

-- 销售订单（已收货款不全为0；出库仓库分散：1主仓/2成品仓/3原料仓 随机分配，不单一仓库）
INSERT INTO biz_sales_order (order_no, customer_id, warehouse_id, order_date, total_amount, received_amount, status, remark, create_by, deleted) VALUES
('SO202401001', 1, 1, '2024-01-20', 11236.00, 11236.00, 'confirmed', '某某科技办公采购（已全付）', 1, 0);
SET @so1_id = LAST_INSERT_ID();
INSERT INTO biz_sales_order_detail (order_id, product_id, quantity, outbound_quantity, price, amount, deleted) VALUES
(@so1_id, 1, 1, 0, 5200.0000, 5200.00, 0),
(@so1_id, 2, 50, 0, 68.0000, 3400.00, 0),
(@so1_id, 3, 2, 0, 158.0000, 316.00, 0),
(@so1_id, 4, 80, 0, 4.0000, 320.00, 0);
-- 销售订单2（未全付，仓库2）
INSERT INTO biz_sales_order (order_no, customer_id, warehouse_id, order_date, total_amount, received_amount, status, remark, create_by, deleted) VALUES
('SO202402001', 2, 2, '2024-02-10', 2400.00, 1200.00, 'confirmed', '某某贸易文具订单（部分收款）', 1, 0);
SET @so2_id = LAST_INSERT_ID();
INSERT INTO biz_sales_order_detail (order_id, product_id, quantity, outbound_quantity, price, amount, deleted) VALUES
(@so2_id, 4, 200, 0, 4.0000, 800.00, 0),
(@so2_id, 7, 320, 0, 5.0000, 1600.00, 0);
-- 销售订单3：某某制造厂（已全付，仓库1）
INSERT INTO biz_sales_order (order_no, customer_id, warehouse_id, order_date, total_amount, received_amount, status, remark, create_by, deleted) VALUES
('SO202403001', 3, 1, '2024-03-05', 15840.00, 15840.00, 'confirmed', '某某制造厂原料及设备（已全付）', 1, 0);
SET @so3_id = LAST_INSERT_ID();
INSERT INTO biz_sales_order_detail (order_id, product_id, quantity, outbound_quantity, price, amount, deleted) VALUES
(@so3_id, 5, 1000, 0, 5.5000, 5500.00, 0),
(@so3_id, 8, 100, 0, 72.0000, 7200.00, 0),
(@so3_id, 6, 15, 0, 120.0000, 1800.00, 0),
(@so3_id, 3, 2, 0, 158.0000, 316.00, 0);
-- 销售订单4（未全付，仓库2）
INSERT INTO biz_sales_order (order_no, customer_id, warehouse_id, order_date, total_amount, received_amount, status, remark, create_by, deleted) VALUES
('SO202403002', 4, 2, '2024-03-12', 6850.00, 3500.00, 'confirmed', '华东零售办公及耗材（部分收款）', 1, 0);
SET @so4_id = LAST_INSERT_ID();
INSERT INTO biz_sales_order_detail (order_id, product_id, quantity, outbound_quantity, price, amount, deleted) VALUES
(@so4_id, 2, 30, 0, 68.0000, 2040.00, 0),
(@so4_id, 3, 15, 0, 158.0000, 2370.00, 0),
(@so4_id, 4, 200, 0, 4.0000, 800.00, 0),
(@so4_id, 7, 328, 0, 5.0000, 1640.00, 0);
-- 销售订单5（未付，仓库3）
INSERT INTO biz_sales_order (order_no, customer_id, warehouse_id, order_date, total_amount, received_amount, status, remark, create_by, deleted) VALUES
('SO202403003', 5, 3, '2024-03-18', 10620.00, 0.00, 'confirmed', '北方电商电子产品订单（未收款）', 1, 0);
SET @so5_id = LAST_INSERT_ID();
INSERT INTO biz_sales_order_detail (order_id, product_id, quantity, outbound_quantity, price, amount, deleted) VALUES
(@so5_id, 1, 2, 0, 5200.0000, 10400.00, 0),
(@so5_id, 2, 20, 0, 68.0000, 1360.00, 0),
(@so5_id, 6, 2, 0, 120.0000, 240.00, 0);

-- 库存（库存管理-库存查询）主仓/成品仓/原料仓 部分商品有结存
INSERT INTO biz_inventory (warehouse_id, product_id, quantity, cost_price, amount, lock_quantity) VALUES
(1, 1, 5, 4500.0000, 22500.00, 0),
(1, 2, 100, 45.0000, 4500.00, 0),
(1, 3, 30, 120.0000, 3600.00, 0),
(1, 4, 500, 2.5000, 1250.00, 0),
(1, 5, 2000, 4.2000, 8400.00, 0),
(1, 6, 20, 85.0000, 1700.00, 0),
(1, 7, 100, 3.0000, 300.00, 0),
(1, 8, 500, 58.0000, 29000.00, 0),
(2, 1, 3, 4500.0000, 13500.00, 0),
(2, 2, 50, 45.0000, 2250.00, 0),
(2, 3, 20, 120.0000, 2400.00, 0),
(3, 5, 5000, 4.2000, 21000.00, 0),
(3, 8, 1000, 58.0000, 58000.00, 0);

-- 数据大屏与采购/销售订单一致：入库/出库关联订单、日期与金额与订单模块一致
-- 采购入库（关联 PO202401001/PO202402001，日期与采购订单一致，金额一致）
INSERT INTO biz_purchase_inbound (inbound_no, purchase_order_id, supplier_id, warehouse_id, inbound_date, total_amount, status, remark, create_by, deleted) VALUES
('PI202401001', @po1_id, 1, 1, '2024-01-15', 9690.00, 'confirmed', '关联PO202401001', 1, 0);
SET @pi_id = LAST_INSERT_ID();
INSERT INTO biz_purchase_inbound_detail (inbound_id, purchase_order_detail_id, product_id, quantity, price, amount, deleted) VALUES
(@pi_id, (SELECT id FROM biz_purchase_order_detail WHERE order_id = @po1_id AND product_id = 1 AND deleted = 0 LIMIT 1), 1, 2, 4500.0000, 9000.00, 0),
(@pi_id, (SELECT id FROM biz_purchase_order_detail WHERE order_id = @po1_id AND product_id = 2 AND deleted = 0 LIMIT 1), 2, 15, 46.0000, 690.00, 0);
-- 仅已付款订单可有关联入库：PO2 未付款，不做入库；PO1 已付 5000 保留入库 PI202401001

-- 销售出库（仓库与对应销售订单一致；仅货款付清的订单出库状态为已确认，未付清为草稿）
INSERT INTO biz_sales_outbound (outbound_no, sales_order_id, customer_id, warehouse_id, outbound_date, total_amount, status, remark, create_by, deleted) VALUES
('OB202401001', @so1_id, 1, 1, '2024-01-20', 11236.00, 'confirmed', '关联SO202401001-某某科技（已付清）', 1, 0);
SET @ob_id = LAST_INSERT_ID();
INSERT INTO biz_sales_outbound_detail (outbound_id, sales_order_detail_id, product_id, quantity, price, amount, deleted) VALUES
(@ob_id, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so1_id AND product_id = 1 AND deleted = 0 LIMIT 1), 1, 1, 5200.0000, 5200.00, 0),
(@ob_id, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so1_id AND product_id = 2 AND deleted = 0 LIMIT 1), 2, 50, 68.0000, 3400.00, 0),
(@ob_id, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so1_id AND product_id = 3 AND deleted = 0 LIMIT 1), 3, 2, 158.0000, 316.00, 0),
(@ob_id, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so1_id AND product_id = 4 AND deleted = 0 LIMIT 1), 4, 80, 4.0000, 320.00, 0);
INSERT INTO biz_sales_outbound (outbound_no, sales_order_id, customer_id, warehouse_id, outbound_date, total_amount, status, remark, create_by, deleted) VALUES
('OB202402001', @so2_id, 2, 2, '2024-02-10', 2400.00, 'draft', '关联SO202402001-某某贸易（未付清仅草稿）', 1, 0);
SET @ob_id2 = LAST_INSERT_ID();
INSERT INTO biz_sales_outbound_detail (outbound_id, sales_order_detail_id, product_id, quantity, price, amount, deleted) VALUES
(@ob_id2, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so2_id AND product_id = 4 AND deleted = 0 LIMIT 1), 4, 200, 4.0000, 800.00, 0),
(@ob_id2, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so2_id AND product_id = 7 AND deleted = 0 LIMIT 1), 7, 320, 5.0000, 1600.00, 0);
INSERT INTO biz_sales_outbound (outbound_no, sales_order_id, customer_id, warehouse_id, outbound_date, total_amount, status, remark, create_by, deleted) VALUES
('OB202403001', @so3_id, 3, 1, '2024-03-05', 15840.00, 'confirmed', '关联SO202403001-某某制造厂（已付清）', 1, 0);
SET @ob_id3 = LAST_INSERT_ID();
INSERT INTO biz_sales_outbound_detail (outbound_id, sales_order_detail_id, product_id, quantity, price, amount, deleted) VALUES
(@ob_id3, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so3_id AND product_id = 5 AND deleted = 0 LIMIT 1), 5, 1000, 5.5000, 5500.00, 0),
(@ob_id3, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so3_id AND product_id = 8 AND deleted = 0 LIMIT 1), 8, 100, 72.0000, 7200.00, 0),
(@ob_id3, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so3_id AND product_id = 6 AND deleted = 0 LIMIT 1), 6, 15, 120.0000, 1800.00, 0),
(@ob_id3, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so3_id AND product_id = 3 AND deleted = 0 LIMIT 1), 3, 2, 158.0000, 316.00, 0);
INSERT INTO biz_sales_outbound (outbound_no, sales_order_id, customer_id, warehouse_id, outbound_date, total_amount, status, remark, create_by, deleted) VALUES
('OB202403002', @so4_id, 4, 2, '2024-03-12', 6850.00, 'draft', '关联SO202403002-华东零售连锁（未付清仅草稿）', 1, 0);
SET @ob_id4 = LAST_INSERT_ID();
INSERT INTO biz_sales_outbound_detail (outbound_id, sales_order_detail_id, product_id, quantity, price, amount, deleted) VALUES
(@ob_id4, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so4_id AND product_id = 2 AND deleted = 0 LIMIT 1), 2, 30, 68.0000, 2040.00, 0),
(@ob_id4, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so4_id AND product_id = 3 AND deleted = 0 LIMIT 1), 3, 15, 158.0000, 2370.00, 0),
(@ob_id4, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so4_id AND product_id = 4 AND deleted = 0 LIMIT 1), 4, 200, 4.0000, 800.00, 0),
(@ob_id4, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so4_id AND product_id = 7 AND deleted = 0 LIMIT 1), 7, 328, 5.0000, 1640.00, 0);
INSERT INTO biz_sales_outbound (outbound_no, sales_order_id, customer_id, warehouse_id, outbound_date, total_amount, status, remark, create_by, deleted) VALUES
('OB202403003', @so5_id, 5, 3, '2024-03-18', 10620.00, 'draft', '关联SO202403003-北方电商（未付清仅草稿）', 1, 0);
SET @ob_id5 = LAST_INSERT_ID();
INSERT INTO biz_sales_outbound_detail (outbound_id, sales_order_detail_id, product_id, quantity, price, amount, deleted) VALUES
(@ob_id5, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so5_id AND product_id = 1 AND deleted = 0 LIMIT 1), 1, 2, 5200.0000, 10400.00, 0),
(@ob_id5, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so5_id AND product_id = 2 AND deleted = 0 LIMIT 1), 2, 20, 68.0000, 1360.00, 0),
(@ob_id5, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so5_id AND product_id = 6 AND deleted = 0 LIMIT 1), 6, 2, 120.0000, 240.00, 0);

-- 补充 2024-04～06 采购/销售数据，供数据大屏趋势图填满展示（采购用供应商3/4/5、销售用客户6/7/8，避免与前期订单重复）
INSERT INTO biz_purchase_order (order_no, supplier_id, warehouse_id, order_date, total_amount, paid_amount, status, remark, create_by, deleted) VALUES
('PO202404001', 3, 1, '2024-04-10', 5200.00, 0.00, 'confirmed', '四月采购-北方办公', 1, 0);
SET @po_apr = LAST_INSERT_ID();
INSERT INTO biz_purchase_order_detail (order_id, product_id, quantity, inbound_quantity, price, amount, deleted) VALUES
(@po_apr, 1, 1, 1, 5200.0000, 5200.00, 0);
INSERT INTO biz_purchase_inbound (inbound_no, purchase_order_id, supplier_id, warehouse_id, inbound_date, total_amount, status, remark, create_by, deleted) VALUES
('PI202404001', @po_apr, 3, 1, '2024-04-10', 5200.00, 'confirmed', '关联PO202404001', 1, 0);
SET @pi_apr = LAST_INSERT_ID();
INSERT INTO biz_purchase_inbound_detail (inbound_id, purchase_order_detail_id, product_id, quantity, price, amount, deleted) VALUES
(@pi_apr, (SELECT id FROM biz_purchase_order_detail WHERE order_id = @po_apr AND deleted = 0 LIMIT 1), 1, 1, 5200.0000, 5200.00, 0);

INSERT INTO biz_purchase_order (order_no, supplier_id, warehouse_id, order_date, total_amount, paid_amount, status, remark, create_by, deleted) VALUES
('PO202405001', 4, 1, '2024-05-15', 3600.00, 0.00, 'confirmed', '五月采购-江浙包装', 1, 0);
SET @po_may = LAST_INSERT_ID();
INSERT INTO biz_purchase_order_detail (order_id, product_id, quantity, inbound_quantity, price, amount, deleted) VALUES
(@po_may, 3, 30, 30, 120.0000, 3600.00, 0);
INSERT INTO biz_purchase_inbound (inbound_no, purchase_order_id, supplier_id, warehouse_id, inbound_date, total_amount, status, remark, create_by, deleted) VALUES
('PI202405001', @po_may, 4, 1, '2024-05-15', 3600.00, 'confirmed', '关联PO202405001', 1, 0);
SET @pi_may = LAST_INSERT_ID();
INSERT INTO biz_purchase_inbound_detail (inbound_id, purchase_order_detail_id, product_id, quantity, price, amount, deleted) VALUES
(@pi_may, (SELECT id FROM biz_purchase_order_detail WHERE order_id = @po_may AND deleted = 0 LIMIT 1), 3, 30, 120.0000, 3600.00, 0);

INSERT INTO biz_purchase_order (order_no, supplier_id, warehouse_id, order_date, total_amount, paid_amount, status, remark, create_by, deleted) VALUES
('PO202406001', 5, 1, '2024-06-01', 8500.00, 0.00, 'confirmed', '六月采购-西南五金', 1, 0);
SET @po_jun = LAST_INSERT_ID();
INSERT INTO biz_purchase_order_detail (order_id, product_id, quantity, inbound_quantity, price, amount, deleted) VALUES
(@po_jun, 2, 50, 50, 46.0000, 2300.00, 0),
(@po_jun, 8, 100, 100, 62.0000, 6200.00, 0);
INSERT INTO biz_purchase_inbound (inbound_no, purchase_order_id, supplier_id, warehouse_id, inbound_date, total_amount, status, remark, create_by, deleted) VALUES
('PI202406001', @po_jun, 5, 1, '2024-06-01', 8500.00, 'confirmed', '关联PO202406001', 1, 0);
SET @pi_jun = LAST_INSERT_ID();
INSERT INTO biz_purchase_inbound_detail (inbound_id, purchase_order_detail_id, product_id, quantity, price, amount, deleted) VALUES
(@pi_jun, (SELECT id FROM biz_purchase_order_detail WHERE order_id = @po_jun AND product_id = 2 AND deleted = 0 LIMIT 1), 2, 50, 46.0000, 2300.00, 0),
(@pi_jun, (SELECT id FROM biz_purchase_order_detail WHERE order_id = @po_jun AND product_id = 8 AND deleted = 0 LIMIT 1), 8, 100, 62.0000, 6200.00, 0);

INSERT INTO biz_sales_order (order_no, customer_id, warehouse_id, order_date, total_amount, received_amount, status, remark, create_by, deleted) VALUES
('SO202404001', 6, 2, '2024-04-12', 8800.00, 8800.00, 'confirmed', '四月销售-华南商贸（已全付）', 1, 0);
SET @so_apr = LAST_INSERT_ID();
INSERT INTO biz_sales_order_detail (order_id, product_id, quantity, outbound_quantity, price, amount, deleted) VALUES
(@so_apr, 1, 1, 1, 5200.0000, 5200.00, 0),
(@so_apr, 3, 20, 20, 180.0000, 3600.00, 0);
INSERT INTO biz_sales_outbound (outbound_no, sales_order_id, customer_id, warehouse_id, outbound_date, total_amount, status, remark, create_by, deleted) VALUES
('OB202404001', @so_apr, 6, 2, '2024-04-12', 8800.00, 'confirmed', '关联SO202404001（已付清）', 1, 0);
SET @ob_apr = LAST_INSERT_ID();
INSERT INTO biz_sales_outbound_detail (outbound_id, sales_order_detail_id, product_id, quantity, price, amount, deleted) VALUES
(@ob_apr, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so_apr AND product_id = 1 AND deleted = 0 LIMIT 1), 1, 1, 5200.0000, 5200.00, 0),
(@ob_apr, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so_apr AND product_id = 3 AND deleted = 0 LIMIT 1), 3, 20, 180.0000, 3600.00, 0);

INSERT INTO biz_sales_order (order_no, customer_id, warehouse_id, order_date, total_amount, received_amount, status, remark, create_by, deleted) VALUES
('SO202405001', 7, 1, '2024-05-20', 5500.00, 5500.00, 'confirmed', '五月销售-中部工业（已全付）', 1, 0);
SET @so_may = LAST_INSERT_ID();
INSERT INTO biz_sales_order_detail (order_id, product_id, quantity, outbound_quantity, price, amount, deleted) VALUES
(@so_may, 5, 1000, 1000, 5.5000, 5500.00, 0);
INSERT INTO biz_sales_outbound (outbound_no, sales_order_id, customer_id, warehouse_id, outbound_date, total_amount, status, remark, create_by, deleted) VALUES
('OB202405001', @so_may, 7, 1, '2024-05-20', 5500.00, 'confirmed', '关联SO202405001（已付清）', 1, 0);
SET @ob_may = LAST_INSERT_ID();
INSERT INTO biz_sales_outbound_detail (outbound_id, sales_order_detail_id, product_id, quantity, price, amount, deleted) VALUES
(@ob_may, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so_may AND deleted = 0 LIMIT 1), 5, 1000, 5.5000, 5500.00, 0);

INSERT INTO biz_sales_order (order_no, customer_id, warehouse_id, order_date, total_amount, received_amount, status, remark, create_by, deleted) VALUES
('SO202406001', 8, 3, '2024-06-10', 12400.00, 6000.00, 'confirmed', '六月销售-西部供应链（未全付）', 1, 0);
SET @so_jun = LAST_INSERT_ID();
INSERT INTO biz_sales_order_detail (order_id, product_id, quantity, outbound_quantity, price, amount, deleted) VALUES
(@so_jun, 8, 100, 100, 72.0000, 7200.00, 0),
(@so_jun, 6, 40, 40, 130.0000, 5200.00, 0);
INSERT INTO biz_sales_outbound (outbound_no, sales_order_id, customer_id, warehouse_id, outbound_date, total_amount, status, remark, create_by, deleted) VALUES
('OB202406001', @so_jun, 8, 3, '2024-06-10', 12400.00, 'draft', '关联SO202406001（未付清仅草稿）', 1, 0);
SET @ob_jun = LAST_INSERT_ID();
INSERT INTO biz_sales_outbound_detail (outbound_id, sales_order_detail_id, product_id, quantity, price, amount, deleted) VALUES
(@ob_jun, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so_jun AND product_id = 8 AND deleted = 0 LIMIT 1), 8, 100, 72.0000, 7200.00, 0),
(@ob_jun, (SELECT id FROM biz_sales_order_detail WHERE order_id = @so_jun AND product_id = 6 AND deleted = 0 LIMIT 1), 6, 40, 130.0000, 5200.00, 0);

-- ===================== 采购付款、销售收款、资金流水、转账、对账单（与其他模块关联）=====================
-- 采购付款单（仅已付款订单可出现在本模块：只保留关联已付款订单的付款单）
INSERT INTO biz_purchase_payment (payment_no, supplier_id, payment_date, amount, fund_account_id, purchase_order_ids, status, remark, create_by, deleted) VALUES
('PP202401001', 1, '2024-01-18', 5000.00, 1, (SELECT CONCAT(id) FROM biz_purchase_order WHERE order_no = 'PO202401001' AND deleted = 0 LIMIT 1), 'confirmed', 'PO202401001 部分付款', 1, 0);
UPDATE biz_purchase_order SET paid_amount = 5000.00 WHERE order_no = 'PO202401001' AND deleted = 0;
-- 四月/五月/六月采购订单设为已付款，以便其入库与付款记录可出现在本模块（付款记录由 migration 或后续业务产生）
UPDATE biz_purchase_order SET paid_amount = 5200.00 WHERE order_no = 'PO202404001' AND deleted = 0;
UPDATE biz_purchase_order SET paid_amount = 3600.00 WHERE order_no = 'PO202405001' AND deleted = 0;
UPDATE biz_purchase_order SET paid_amount = 8500.00 WHERE order_no = 'PO202406001' AND deleted = 0;
-- 销售收款单：与销售出库已确认的订单对应（出库确认时自动写入；此处为初始化数据中已确认出库补充收款记录）
INSERT INTO biz_sales_receipt (receipt_no, customer_id, receipt_date, amount, fund_account_id, sales_order_ids, status, remark, create_by, deleted) VALUES
('SR202401001', 1, '2024-01-22', 11236.00, 1, (SELECT CONCAT(id) FROM biz_sales_order WHERE order_no = 'SO202401001' AND deleted = 0 LIMIT 1), 'confirmed', '出库单 OB202401001 确认自动生成', 1, 0),
('SR202402001', 2, '2024-02-12', 2400.00, 1, (SELECT CONCAT(id) FROM biz_sales_order WHERE order_no = 'SO202402001' AND deleted = 0 LIMIT 1), 'draft', 'SO202402001 待收（该订单出库为草稿，收款可后续关联）', 1, 0),
('SR202403001', 3, '2024-03-05', 15840.00, 1, (SELECT CONCAT(id) FROM biz_sales_order WHERE order_no = 'SO202403001' AND deleted = 0 LIMIT 1), 'draft', '出库单 OB202403001 确认自动生成', 1, 0),
('SR202404001', 6, '2024-04-12', 8800.00, 1, (SELECT CONCAT(id) FROM biz_sales_order WHERE order_no = 'SO202404001' AND deleted = 0 LIMIT 1), 'draft', '出库单 OB202404001 确认自动生成', 1, 0),
('SR202405001', 7, '2024-05-20', 5500.00, 1, (SELECT CONCAT(id) FROM biz_sales_order WHERE order_no = 'SO202405001' AND deleted = 0 LIMIT 1), 'draft', '出库单 OB202405001 确认自动生成', 1, 0);
-- 销售订单已收金额已在 INSERT 中体现；销售收款仅保留与「出库已确认」订单的关联，新建/确认出库时由后端自动生成草稿收款
-- 资金流水（与采购付款、销售收款、转账对应；账户1 收款+11236 付款-5000 转出-5000；账户2 转入+5000）
INSERT INTO biz_fund_flow (flow_no, fund_account_id, flow_type, amount, balance_after, biz_type, biz_no, biz_id, flow_date, remark, create_by) VALUES
('FF202401001', 1, 'sales_receipt', 11236.00, 11236.00, 'sales_receipt', 'SR202401001', (SELECT id FROM biz_sales_receipt WHERE receipt_no = 'SR202401001' LIMIT 1), '2024-01-22', '销售收款', 1),
('FF202401002', 1, 'purchase_payment', -5000.00, 6236.00, 'purchase_payment', 'PP202401001', (SELECT id FROM biz_purchase_payment WHERE payment_no = 'PP202401001' LIMIT 1), '2024-01-18', '采购付款', 1);
-- 转账单（账户1→账户2，确认后产生两条流水）
INSERT INTO biz_fund_transfer (transfer_no, out_account_id, in_account_id, amount, transfer_date, status, remark, create_by, deleted) VALUES
('FT202403001', 1, 2, 3000.00, '2024-03-01', 'confirmed', '基本户转现金', 1, 0);
SET @ft_id = LAST_INSERT_ID();
INSERT INTO biz_fund_flow (flow_no, fund_account_id, flow_type, amount, balance_after, biz_type, biz_no, biz_id, opposite_account_id, flow_date, remark, create_by) VALUES
('FF202403001', 1, 'transfer_out', -3000.00, 3236.00, 'fund_transfer', 'FT202403001', @ft_id, 2, '2024-03-01', '转账转出', 1),
('FF202403002', 2, 'transfer_in', 3000.00, 3000.00, 'fund_transfer', 'FT202403001', @ft_id, 1, '2024-03-01', '转账转入', 1);
UPDATE biz_fund_account SET balance = 3236.00 WHERE id = 1;
UPDATE biz_fund_account SET balance = 3000.00 WHERE id = 2;
-- 对账单（关联资金账户，系统余额与实际余额、差异）
INSERT INTO biz_reconciliation (reconciliation_no, fund_account_id, reconciliation_date, system_balance, actual_balance, diff_amount, status, remark, create_by, deleted) VALUES
('RC202403001', 1, '2024-03-01', 3236.00, 3236.00, 0.00, 'matched', '公司基本户月末对账', 1, 0),
('RC202403002', 2, '2024-03-01', 3000.00, 2998.50, -1.50, 'unmatched', '现金账户盘点差异', 1, 0);
-- 调拨单（库存管理-调拨单，关联调出仓/调入仓）
INSERT INTO biz_transfer_order (transfer_no, out_warehouse_id, in_warehouse_id, transfer_date, status, remark, create_by, deleted) VALUES
('TO202403001', 1, 2, '2024-03-08', 'confirmed', '主仓调成品仓', 1, 0);
SET @to_id = LAST_INSERT_ID();
INSERT INTO biz_transfer_order_detail (transfer_id, product_id, quantity, deleted) VALUES
(@to_id, 1, 2, 0),
(@to_id, 2, 20, 0);

-- 数据大屏缓存表（可选，与实时统计互补）
INSERT IGNORE INTO biz_dashboard_stats (stat_date, stat_type, stat_key, stat_value, extra_json) VALUES
(CURDATE(), 'daily_sales', '', 0, NULL),
(CURDATE(), 'daily_purchase', '', 0, NULL),
(DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'inventory_cost', '', (SELECT COALESCE(SUM(amount), 0) FROM biz_inventory), NULL);
