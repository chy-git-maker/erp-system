-- ============================================================
-- 企业资源管理系统 - 数据库建表脚本
-- 基于 Spring Boot + Vue 前后端分离架构
-- 数据库: MySQL 5.7+ / 8.0+
-- 字符集: utf8mb4
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ------------------------------------------------------------
-- 一、系统与权限 (RBAC)
-- ------------------------------------------------------------

-- 部门表（用于数据权限：如销售员仅看本部门/自身客户）
DROP TABLE IF EXISTS `sys_dept`;
CREATE TABLE `sys_dept` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `parent_id` bigint DEFAULT 0 COMMENT '父部门ID，0为根',
  `dept_name` varchar(64) NOT NULL COMMENT '部门名称',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `leader` varchar(64) DEFAULT NULL COMMENT '负责人',
  `phone` varchar(32) DEFAULT NULL COMMENT '联系电话',
  `status` tinyint DEFAULT 1 COMMENT '状态 0禁用 1正常',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='部门表';

-- 用户表
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(64) NOT NULL COMMENT '登录名',
  `password` varchar(128) NOT NULL COMMENT '密码(加密)',
  `real_name` varchar(64) DEFAULT NULL COMMENT '真实姓名',
  `dept_id` bigint DEFAULT NULL COMMENT '部门ID',
  `phone` varchar(32) DEFAULT NULL COMMENT '手机号',
  `email` varchar(128) DEFAULT NULL COMMENT '邮箱',
  `avatar` varchar(256) DEFAULT NULL COMMENT '头像URL',
  `status` tinyint DEFAULT 1 COMMENT '状态 0禁用 1正常',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_dept_id` (`dept_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 角色表（超级管理员、管理员、财务、采购、销售、仓管等）
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_code` varchar(64) NOT NULL COMMENT '角色编码',
  `role_name` varchar(64) NOT NULL COMMENT '角色名称',
  `data_scope` tinyint DEFAULT 1 COMMENT '数据权限 1全部 2本部门 3本部门及子部门 4仅本人 5自定义',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `status` tinyint DEFAULT 1 COMMENT '状态 0禁用 1正常',
  `remark` varchar(256) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 菜单/权限表（动态菜单、功能按钮）
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `parent_id` bigint DEFAULT 0 COMMENT '父菜单ID，0为根',
  `menu_name` varchar(64) NOT NULL COMMENT '菜单名称',
  `menu_type` tinyint NOT NULL COMMENT '类型 1目录 2菜单 3按钮',
  `path` varchar(128) DEFAULT NULL COMMENT '路由路径',
  `component` varchar(128) DEFAULT NULL COMMENT '前端组件',
  `perms` varchar(128) DEFAULT NULL COMMENT '权限标识(如 system:user:add)',
  `icon` varchar(64) DEFAULT NULL COMMENT '图标',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `visible` tinyint DEFAULT 1 COMMENT '是否可见 0否 1是',
  `status` tinyint DEFAULT 1 COMMENT '状态 0禁用 1正常',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除 0否 1是',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜单权限表';

-- 用户-角色关联
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_role` (`user_id`,`role_id`),
  KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 角色-菜单关联
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_menu` (`role_id`,`menu_id`),
  KEY `idx_menu_id` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色菜单关联表';

-- 角色-数据权限（自定义数据范围时关联部门等）
DROP TABLE IF EXISTS `sys_role_dept`;
CREATE TABLE `sys_role_dept` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `dept_id` bigint NOT NULL COMMENT '部门ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_dept` (`role_id`,`dept_id`),
  KEY `idx_dept_id` (`dept_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色数据权限(部门)';

-- ------------------------------------------------------------
-- 系统配置与日志
-- ------------------------------------------------------------

-- 数据字典类型
DROP TABLE IF EXISTS `sys_dict_type`;
CREATE TABLE `sys_dict_type` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `dict_type` varchar(64) NOT NULL COMMENT '字典类型编码',
  `dict_name` varchar(64) NOT NULL COMMENT '字典名称',
  `status` tinyint DEFAULT 1 COMMENT '状态 0禁用 1正常',
  `remark` varchar(256) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dict_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='数据字典类型';

-- 数据字典项
DROP TABLE IF EXISTS `sys_dict_data`;
CREATE TABLE `sys_dict_data` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `dict_type` varchar(64) NOT NULL COMMENT '字典类型',
  `dict_label` varchar(64) NOT NULL COMMENT '字典标签',
  `dict_value` varchar(128) NOT NULL COMMENT '字典值',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `status` tinyint DEFAULT 1 COMMENT '状态 0禁用 1正常',
  `remark` varchar(256) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_dict_type` (`dict_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='数据字典项';

-- 参数配置
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `config_key` varchar(64) NOT NULL COMMENT '参数键',
  `config_value` text COMMENT '参数值',
  `config_name` varchar(128) DEFAULT NULL COMMENT '参数名称',
  `remark` varchar(256) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统参数配置';

-- 操作日志
DROP TABLE IF EXISTS `sys_operation_log`;
CREATE TABLE `sys_operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint DEFAULT NULL COMMENT '操作用户ID',
  `username` varchar(64) DEFAULT NULL COMMENT '操作用户名',
  `module` varchar(64) DEFAULT NULL COMMENT '模块',
  `operation` varchar(64) DEFAULT NULL COMMENT '操作类型',
  `method` varchar(256) DEFAULT NULL COMMENT '请求方法',
  `request_url` varchar(512) DEFAULT NULL COMMENT '请求URL',
  `request_method` varchar(16) DEFAULT NULL COMMENT 'HTTP方法',
  `request_param` text COMMENT '请求参数',
  `response_result` text COMMENT '响应结果',
  `ip` varchar(64) DEFAULT NULL COMMENT 'IP',
  `status` tinyint DEFAULT 1 COMMENT '状态 0失败 1成功',
  `error_msg` text COMMENT '错误信息',
  `cost_time` bigint DEFAULT NULL COMMENT '耗时(ms)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_module` (`module`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='操作日志';

-- 消息通知
DROP TABLE IF EXISTS `sys_notification`;
CREATE TABLE `sys_notification` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint NOT NULL COMMENT '接收用户ID',
  `title` varchar(128) NOT NULL COMMENT '标题',
  `content` text COMMENT '内容',
  `type` varchar(32) DEFAULT NULL COMMENT '类型：系统/审批/业务等',
  `biz_type` varchar(32) DEFAULT NULL COMMENT '业务类型',
  `biz_id` varchar(64) DEFAULT NULL COMMENT '业务ID',
  `is_read` tinyint DEFAULT 0 COMMENT '是否已读 0未读 1已读',
  `read_time` datetime DEFAULT NULL COMMENT '阅读时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_is_read` (`is_read`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息通知';

-- ------------------------------------------------------------
-- 二、基础业务（供应商、客户、商品、仓库）
-- ------------------------------------------------------------

-- 供应商
DROP TABLE IF EXISTS `biz_supplier`;
CREATE TABLE `biz_supplier` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `supplier_code` varchar(64) NOT NULL COMMENT '供应商编码',
  `supplier_name` varchar(128) NOT NULL COMMENT '供应商名称',
  `short_name` varchar(64) DEFAULT NULL COMMENT '简称',
  `contact` varchar(64) DEFAULT NULL COMMENT '联系人',
  `phone` varchar(32) DEFAULT NULL COMMENT '电话',
  `address` varchar(256) DEFAULT NULL COMMENT '地址',
  `tax_no` varchar(64) DEFAULT NULL COMMENT '税号',
  `bank_name` varchar(128) DEFAULT NULL COMMENT '开户行',
  `bank_account` varchar(64) DEFAULT NULL COMMENT '银行账号',
  `status` tinyint DEFAULT 1 COMMENT '状态 0禁用 1正常',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_supplier_code` (`supplier_code`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='供应商';

-- 客户（支持数据权限：销售员仅查看自身客户可通过 creator_id 或 dept 控制）
DROP TABLE IF EXISTS `biz_customer`;
CREATE TABLE `biz_customer` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `customer_code` varchar(64) NOT NULL COMMENT '客户编码',
  `customer_name` varchar(128) NOT NULL COMMENT '客户名称',
  `short_name` varchar(64) DEFAULT NULL COMMENT '简称',
  `contact` varchar(64) DEFAULT NULL COMMENT '联系人',
  `phone` varchar(32) DEFAULT NULL COMMENT '电话',
  `address` varchar(256) DEFAULT NULL COMMENT '地址',
  `tax_no` varchar(64) DEFAULT NULL COMMENT '税号',
  `bank_name` varchar(128) DEFAULT NULL COMMENT '开户行',
  `bank_account` varchar(64) DEFAULT NULL COMMENT '银行账号',
  `salesman_id` bigint DEFAULT NULL COMMENT '负责销售员(用户ID)，用于数据权限',
  `status` tinyint DEFAULT 1 COMMENT '状态 0禁用 1正常',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_customer_code` (`customer_code`),
  KEY `idx_salesman_id` (`salesman_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客户';

-- 商品分类
DROP TABLE IF EXISTS `biz_product_category`;
CREATE TABLE `biz_product_category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `parent_id` bigint DEFAULT 0 COMMENT '父分类ID',
  `category_name` varchar(64) NOT NULL COMMENT '分类名称',
  `sort_order` int DEFAULT 0 COMMENT '排序',
  `status` tinyint DEFAULT 1 COMMENT '状态 0禁用 1正常',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_parent_name` (`parent_id`,`category_name`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品分类';

-- 商品（支持后续SN管理：is_serial=1 表示需序列号管理）
DROP TABLE IF EXISTS `biz_product`;
CREATE TABLE `biz_product` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `product_code` varchar(64) NOT NULL COMMENT '商品编码',
  `product_name` varchar(128) NOT NULL COMMENT '商品名称',
  `category_id` bigint DEFAULT NULL COMMENT '分类ID',
  `spec` varchar(128) DEFAULT NULL COMMENT '规格型号',
  `unit` varchar(16) DEFAULT '个' COMMENT '单位',
  `is_serial` tinyint DEFAULT 0 COMMENT '是否序列号管理 0否 1是',
  `purchase_price` decimal(16,4) DEFAULT NULL COMMENT '参考采购价',
  `sale_price` decimal(16,4) DEFAULT NULL COMMENT '参考销售价',
  `cost_method` varchar(16) DEFAULT 'FIFO' COMMENT '成本核算方式 FIFO/加权平均',
  `status` tinyint DEFAULT 1 COMMENT '状态 0禁用 1正常',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_code` (`product_code`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_is_serial` (`is_serial`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品';

-- 仓库
DROP TABLE IF EXISTS `biz_warehouse`;
CREATE TABLE `biz_warehouse` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `warehouse_code` varchar(64) NOT NULL COMMENT '仓库编码',
  `warehouse_name` varchar(128) NOT NULL COMMENT '仓库名称',
  `address` varchar(256) DEFAULT NULL COMMENT '地址',
  `keeper_id` bigint DEFAULT NULL COMMENT '仓管员(用户ID)',
  `status` tinyint DEFAULT 1 COMMENT '状态 0禁用 1正常',
  `remark` varchar(256) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_warehouse_code` (`warehouse_code`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='仓库';

-- ------------------------------------------------------------
-- 三、采购业务
-- ------------------------------------------------------------

-- 采购订单
DROP TABLE IF EXISTS `biz_purchase_order`;
CREATE TABLE `biz_purchase_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_no` varchar(64) NOT NULL COMMENT '采购单号',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `warehouse_id` bigint NOT NULL COMMENT '入库仓库ID',
  `order_date` date NOT NULL COMMENT '订单日期',
  `total_amount` decimal(16,2) DEFAULT 0.00 COMMENT '订单总金额',
  `paid_amount` decimal(16,2) DEFAULT 0.00 COMMENT '已付金额',
  `status` varchar(32) DEFAULT 'draft' COMMENT '状态 draft/confirmed/partial_inbound/inbound_done/closed',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_warehouse_id` (`warehouse_id`),
  KEY `idx_order_date` (`order_date`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='采购订单';

-- 采购订单明细
DROP TABLE IF EXISTS `biz_purchase_order_detail`;
CREATE TABLE `biz_purchase_order_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_id` bigint NOT NULL COMMENT '采购订单ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `quantity` decimal(14,4) NOT NULL COMMENT '数量',
  `inbound_quantity` decimal(14,4) DEFAULT 0.00 COMMENT '已入库数量',
  `price` decimal(16,4) NOT NULL COMMENT '单价',
  `amount` decimal(16,2) NOT NULL COMMENT '金额',
  `remark` varchar(256) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='采购订单明细';

-- 采购入库单
DROP TABLE IF EXISTS `biz_purchase_inbound`;
CREATE TABLE `biz_purchase_inbound` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `inbound_no` varchar(64) NOT NULL COMMENT '入库单号',
  `purchase_order_id` bigint DEFAULT NULL COMMENT '关联采购订单ID(可为空，直接入库)',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID',
  `inbound_date` date NOT NULL COMMENT '入库日期',
  `total_amount` decimal(16,2) DEFAULT 0.00 COMMENT '入库总金额',
  `status` varchar(32) DEFAULT 'draft' COMMENT '状态 draft/confirmed',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_inbound_no` (`inbound_no`),
  KEY `idx_purchase_order_id` (`purchase_order_id`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_warehouse_id` (`warehouse_id`),
  KEY `idx_inbound_date` (`inbound_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='采购入库单';

-- 采购入库明细
DROP TABLE IF EXISTS `biz_purchase_inbound_detail`;
CREATE TABLE `biz_purchase_inbound_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `inbound_id` bigint NOT NULL COMMENT '入库单ID',
  `purchase_order_detail_id` bigint DEFAULT NULL COMMENT '关联采购订单明细ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `quantity` decimal(14,4) NOT NULL COMMENT '数量',
  `price` decimal(16,4) NOT NULL COMMENT '单价',
  `amount` decimal(16,2) NOT NULL COMMENT '金额',
  `remark` varchar(256) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_inbound_id` (`inbound_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='采购入库明细';

-- 采购付款单（采购付款、资金与业务同步）
DROP TABLE IF EXISTS `biz_purchase_payment`;
CREATE TABLE `biz_purchase_payment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `payment_no` varchar(64) NOT NULL COMMENT '付款单号',
  `supplier_id` bigint NOT NULL COMMENT '供应商ID',
  `payment_date` date NOT NULL COMMENT '付款日期',
  `amount` decimal(16,2) NOT NULL COMMENT '付款金额',
  `fund_account_id` bigint NOT NULL COMMENT '付款账户ID',
  `purchase_order_ids` varchar(512) DEFAULT NULL COMMENT '关联采购单ID，逗号分隔(核销用)',
  `status` varchar(32) DEFAULT 'confirmed' COMMENT '状态 draft/confirmed',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_payment_no` (`payment_no`),
  KEY `idx_supplier_id` (`supplier_id`),
  KEY `idx_payment_date` (`payment_date`),
  KEY `idx_fund_account_id` (`fund_account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='采购付款单';

-- ------------------------------------------------------------
-- 四、销售业务
-- ------------------------------------------------------------

-- 销售订单
DROP TABLE IF EXISTS `biz_sales_order`;
CREATE TABLE `biz_sales_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_no` varchar(64) NOT NULL COMMENT '销售单号',
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `warehouse_id` bigint NOT NULL COMMENT '出库仓库ID',
  `order_date` date NOT NULL COMMENT '订单日期',
  `total_amount` decimal(16,2) DEFAULT 0.00 COMMENT '订单总金额',
  `received_amount` decimal(16,2) DEFAULT 0.00 COMMENT '已收金额',
  `status` varchar(32) DEFAULT 'draft' COMMENT '状态 draft/confirmed/partial_outbound/outbound_done/closed',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人(销售员)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_customer_id` (`customer_id`),
  KEY `idx_warehouse_id` (`warehouse_id`),
  KEY `idx_order_date` (`order_date`),
  KEY `idx_create_by` (`create_by`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='销售订单';

-- 销售订单明细
DROP TABLE IF EXISTS `biz_sales_order_detail`;
CREATE TABLE `biz_sales_order_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_id` bigint NOT NULL COMMENT '销售订单ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `quantity` decimal(14,4) NOT NULL COMMENT '数量',
  `outbound_quantity` decimal(14,4) DEFAULT 0.00 COMMENT '已出库数量',
  `price` decimal(16,4) NOT NULL COMMENT '单价',
  `amount` decimal(16,2) NOT NULL COMMENT '金额',
  `remark` varchar(256) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_order_id` (`order_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='销售订单明细';

-- 销售出库单
DROP TABLE IF EXISTS `biz_sales_outbound`;
CREATE TABLE `biz_sales_outbound` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `outbound_no` varchar(64) NOT NULL COMMENT '出库单号',
  `sales_order_id` bigint DEFAULT NULL COMMENT '关联销售订单ID',
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID',
  `outbound_date` date NOT NULL COMMENT '出库日期',
  `total_amount` decimal(16,2) DEFAULT 0.00 COMMENT '出库总金额',
  `status` varchar(32) DEFAULT 'draft' COMMENT '状态 draft/confirmed',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_outbound_no` (`outbound_no`),
  KEY `idx_sales_order_id` (`sales_order_id`),
  KEY `idx_customer_id` (`customer_id`),
  KEY `idx_warehouse_id` (`warehouse_id`),
  KEY `idx_outbound_date` (`outbound_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='销售出库单';

-- 销售出库明细
DROP TABLE IF EXISTS `biz_sales_outbound_detail`;
CREATE TABLE `biz_sales_outbound_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `outbound_id` bigint NOT NULL COMMENT '出库单ID',
  `sales_order_detail_id` bigint DEFAULT NULL COMMENT '关联销售订单明细ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `quantity` decimal(14,4) NOT NULL COMMENT '数量',
  `price` decimal(16,4) NOT NULL COMMENT '单价',
  `amount` decimal(16,2) NOT NULL COMMENT '金额',
  `remark` varchar(256) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_outbound_id` (`outbound_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='销售出库明细';

-- 销售收款单
DROP TABLE IF EXISTS `biz_sales_receipt`;
CREATE TABLE `biz_sales_receipt` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `receipt_no` varchar(64) NOT NULL COMMENT '收款单号',
  `customer_id` bigint NOT NULL COMMENT '客户ID',
  `receipt_date` date NOT NULL COMMENT '收款日期',
  `amount` decimal(16,2) NOT NULL COMMENT '收款金额',
  `fund_account_id` bigint NOT NULL COMMENT '收款账户ID',
  `sales_order_ids` varchar(512) DEFAULT NULL COMMENT '关联销售单ID，逗号分隔(核销用)',
  `status` varchar(32) DEFAULT 'confirmed' COMMENT '状态 draft/confirmed',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_receipt_no` (`receipt_no`),
  KEY `idx_customer_id` (`customer_id`),
  KEY `idx_receipt_date` (`receipt_date`),
  KEY `idx_fund_account_id` (`fund_account_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='销售收款单';

-- ------------------------------------------------------------
-- 五、库存与调拨
-- ------------------------------------------------------------

-- 库存表（按仓库+商品维度，支持多仓库）
DROP TABLE IF EXISTS `biz_inventory`;
CREATE TABLE `biz_inventory` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `quantity` decimal(14,4) DEFAULT 0.00 COMMENT '库存数量',
  `cost_price` decimal(16,4) DEFAULT NULL COMMENT '成本单价(加权)',
  `amount` decimal(16,2) DEFAULT 0.00 COMMENT '库存金额',
  `lock_quantity` decimal(14,4) DEFAULT 0.00 COMMENT '锁定数量',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_warehouse_product` (`warehouse_id`,`product_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='库存';

-- 商品流水/库存变动记录（用于对账、统计、分页查询）
DROP TABLE IF EXISTS `biz_inventory_log`;
CREATE TABLE `biz_inventory_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `warehouse_id` bigint NOT NULL COMMENT '仓库ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `biz_type` varchar(32) NOT NULL COMMENT '业务类型: purchase_inbound/sales_outbound/transfer_in/transfer_out/adjust',
  `biz_no` varchar(64) NOT NULL COMMENT '业务单号',
  `biz_detail_id` bigint DEFAULT NULL COMMENT '业务明细ID',
  `quantity_change` decimal(14,4) NOT NULL COMMENT '数量变动(+入库 -出库)',
  `quantity_after` decimal(14,4) DEFAULT NULL COMMENT '变动后结存数量',
  `cost_price` decimal(16,4) DEFAULT NULL COMMENT '成本单价',
  `amount_change` decimal(16,2) DEFAULT NULL COMMENT '金额变动',
  `amount_after` decimal(16,2) DEFAULT NULL COMMENT '变动后结存金额',
  `biz_date` date NOT NULL COMMENT '业务日期',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_warehouse_product` (`warehouse_id`,`product_id`),
  KEY `idx_biz_type_no` (`biz_type`,`biz_no`),
  KEY `idx_biz_date` (`biz_date`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品流水/库存变动';

-- 调拨单（多仓库调拨、资金与物流一致性）
DROP TABLE IF EXISTS `biz_transfer_order`;
CREATE TABLE `biz_transfer_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `transfer_no` varchar(64) NOT NULL COMMENT '调拨单号',
  `out_warehouse_id` bigint NOT NULL COMMENT '调出仓库ID',
  `in_warehouse_id` bigint NOT NULL COMMENT '调入仓库ID',
  `transfer_date` date NOT NULL COMMENT '调拨日期',
  `status` varchar(32) DEFAULT 'draft' COMMENT '状态 draft/confirmed',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_transfer_no` (`transfer_no`),
  KEY `idx_out_warehouse` (`out_warehouse_id`),
  KEY `idx_in_warehouse` (`in_warehouse_id`),
  KEY `idx_transfer_date` (`transfer_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='调拨单';

-- 调拨单明细
DROP TABLE IF EXISTS `biz_transfer_order_detail`;
CREATE TABLE `biz_transfer_order_detail` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `transfer_id` bigint NOT NULL COMMENT '调拨单ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `quantity` decimal(14,4) NOT NULL COMMENT '数量',
  `remark` varchar(256) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_transfer_id` (`transfer_id`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='调拨单明细';

-- 序列号(SN)全程追踪：从采购到销售
DROP TABLE IF EXISTS `biz_product_serial`;
CREATE TABLE `biz_product_serial` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `serial_no` varchar(128) NOT NULL COMMENT '序列号',
  `warehouse_id` bigint DEFAULT NULL COMMENT '当前所在仓库ID，NULL表示已出库',
  `source_type` varchar(32) NOT NULL COMMENT '来源类型: purchase_inbound/transfer_in',
  `source_no` varchar(64) NOT NULL COMMENT '来源单号',
  `source_detail_id` bigint DEFAULT NULL COMMENT '来源明细ID',
  `inbound_time` datetime DEFAULT NULL COMMENT '入库时间',
  `outbound_type` varchar(32) DEFAULT NULL COMMENT '出库类型: sales_outbound/transfer_out',
  `outbound_no` varchar(64) DEFAULT NULL COMMENT '出库单号',
  `outbound_time` datetime DEFAULT NULL COMMENT '出库时间',
  `customer_id` bigint DEFAULT NULL COMMENT '销售出库时客户ID',
  `status` varchar(32) DEFAULT 'in_stock' COMMENT '状态 in_stock/out_stock',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_product_serial` (`product_id`,`serial_no`),
  KEY `idx_warehouse_id` (`warehouse_id`),
  KEY `idx_serial_no` (`serial_no`),
  KEY `idx_status` (`status`),
  KEY `idx_source` (`source_type`,`source_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品序列号追踪';

-- ------------------------------------------------------------
-- 六、多账户资金管理（银行/现金/支付宝等）
-- ------------------------------------------------------------

-- 资金账户
DROP TABLE IF EXISTS `biz_fund_account`;
CREATE TABLE `biz_fund_account` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `account_code` varchar(64) NOT NULL COMMENT '账户编码',
  `account_name` varchar(128) NOT NULL COMMENT '账户名称',
  `account_type` varchar(32) NOT NULL COMMENT '类型: bank/cash/alipay/wechat/other',
  `bank_name` varchar(128) DEFAULT NULL COMMENT '开户行(银行时)',
  `bank_account` varchar(64) DEFAULT NULL COMMENT '账号',
  `balance` decimal(16,2) DEFAULT 0.00 COMMENT '当前余额',
  `status` tinyint DEFAULT 1 COMMENT '状态 0禁用 1正常',
  `remark` varchar(256) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_by` bigint DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_account_code` (`account_code`),
  KEY `idx_account_type` (`account_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资金账户';

-- 资金流水（收付款、转账、对账）
DROP TABLE IF EXISTS `biz_fund_flow`;
CREATE TABLE `biz_fund_flow` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `flow_no` varchar(64) NOT NULL COMMENT '流水号',
  `fund_account_id` bigint NOT NULL COMMENT '资金账户ID',
  `flow_type` varchar(32) NOT NULL COMMENT '类型: purchase_payment/sales_receipt/transfer_in/transfer_out/adjust',
  `amount` decimal(16,2) NOT NULL COMMENT '金额(正收入 负支出)',
  `balance_after` decimal(16,2) DEFAULT NULL COMMENT '变动后余额',
  `biz_type` varchar(32) DEFAULT NULL COMMENT '业务类型',
  `biz_no` varchar(64) DEFAULT NULL COMMENT '业务单号',
  `biz_id` bigint DEFAULT NULL COMMENT '业务主表ID',
  `opposite_account_id` bigint DEFAULT NULL COMMENT '对方账户(转账时)',
  `flow_date` date NOT NULL COMMENT '业务日期',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_flow_no` (`flow_no`),
  KEY `idx_fund_account_id` (`fund_account_id`),
  KEY `idx_flow_type` (`flow_type`),
  KEY `idx_flow_date` (`flow_date`),
  KEY `idx_biz` (`biz_type`,`biz_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资金流水';

-- 转账单（账户间转账，生成两条资金流水）
DROP TABLE IF EXISTS `biz_fund_transfer`;
CREATE TABLE `biz_fund_transfer` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `transfer_no` varchar(64) NOT NULL COMMENT '转账单号',
  `out_account_id` bigint NOT NULL COMMENT '转出账户ID',
  `in_account_id` bigint NOT NULL COMMENT '转入账户ID',
  `amount` decimal(16,2) NOT NULL COMMENT '金额',
  `transfer_date` date NOT NULL COMMENT '转账日期',
  `status` varchar(32) DEFAULT 'confirmed' COMMENT '状态 draft/confirmed',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_transfer_no` (`transfer_no`),
  KEY `idx_out_account` (`out_account_id`),
  KEY `idx_in_account` (`in_account_id`),
  KEY `idx_transfer_date` (`transfer_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资金转账单';

-- 对账单（可选：与银行/第三方对账记录）
DROP TABLE IF EXISTS `biz_reconciliation`;
CREATE TABLE `biz_reconciliation` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `reconciliation_no` varchar(64) NOT NULL COMMENT '对账单号',
  `fund_account_id` bigint NOT NULL COMMENT '资金账户ID',
  `reconciliation_date` date NOT NULL COMMENT '对账日期',
  `system_balance` decimal(16,2) DEFAULT NULL COMMENT '系统余额',
  `actual_balance` decimal(16,2) DEFAULT NULL COMMENT '实际/第三方余额',
  `diff_amount` decimal(16,2) DEFAULT NULL COMMENT '差异金额',
  `status` varchar(32) DEFAULT 'pending' COMMENT '状态 pending/matched/unmatched',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `create_by` bigint DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_reconciliation_no` (`reconciliation_no`),
  KEY `idx_fund_account_id` (`fund_account_id`),
  KEY `idx_reconciliation_date` (`reconciliation_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='对账单';

-- ------------------------------------------------------------
-- 七、经营分析看板（可基于视图或直接查业务表；此处预留汇总表可选）
-- ------------------------------------------------------------

-- 经营日报/统计缓存表（可选，用于看板加速）
DROP TABLE IF EXISTS `biz_dashboard_stats`;
CREATE TABLE `biz_dashboard_stats` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键',
  `stat_date` date NOT NULL COMMENT '统计日期',
  `stat_type` varchar(32) NOT NULL COMMENT '类型: daily_sales/daily_purchase/inventory_cost/customer_rank 等',
  `stat_key` varchar(128) DEFAULT NULL COMMENT '维度键(如客户ID、商品ID)',
  `stat_value` decimal(20,4) DEFAULT NULL COMMENT '数值',
  `extra_json` text COMMENT '扩展JSON',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_date_type_key` (`stat_date`,`stat_type`,`stat_key`),
  KEY `idx_stat_date` (`stat_date`),
  KEY `idx_stat_type` (`stat_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='经营看板统计(可选)';

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- 说明：
-- 1. 所有业务表均含 create_by/update_by/create_time/update_time 便于审计与权限
-- 2. 采购付款：biz_purchase_payment + biz_fund_flow 实现资金与业务同步
-- 3. 销售收款：biz_sales_receipt + biz_fund_flow 同上
-- 4. 数据权限：sys_role.data_scope + sys_role_dept + biz_customer.salesman_id 实现“销售仅看自身客户”
-- 5. 序列号：biz_product.is_serial=1 时，入库出库需维护 biz_product_serial
-- 6. 商品流水 biz_inventory_log 用于复杂关联与分页统计，建议对账、报表均基于此表与业务表
-- ============================================================
