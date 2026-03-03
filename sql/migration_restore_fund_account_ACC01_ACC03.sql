-- ============================================================
-- 恢复资金账户 ACC01、ACC02、ACC03 三条数据
-- 适用于：这三条曾被逻辑删除(deleted=1)或物理删除后需要补回的场景
-- 使用方式：mysql -u用户名 -p erp < migration_restore_fund_account_ACC01_ACC03.sql
--          或在 MySQL 客户端中：use erp; source migration_restore_fund_account_ACC01_ACC03.sql;
-- ============================================================
SET NAMES utf8mb4;

-- 一、若为逻辑删除：将 ACC01/02/03 恢复为未删除、正常状态
UPDATE biz_fund_account
SET deleted = 0, status = 1
WHERE account_code IN ('ACC01', 'ACC02', 'ACC03');

-- 二、若已被物理删除：重新插入这三条（已存在同编码则 IGNORE 跳过）
INSERT IGNORE INTO biz_fund_account (account_code, account_name, account_type, bank_name, bank_account, balance, status, remark, create_by, deleted) VALUES
('ACC01', '公司基本户', 'bank', '中国工商银行XX支行', '6222021234567890', 0.00, 1, '对公主账户，用于采购付款、销售收款、资金流水、转账、对账', 1, 0),
('ACC02', '现金账户', 'cash', NULL, NULL, 0.00, 1, '现金，可与基本户互转、资金流水、转账、对账', 1, 0),
('ACC03', '支付宝企业号', 'alipay', NULL, '企业支付宝', 0.00, 1, '线上收款、资金流水', 1, 0);

-- 三、若有资金流水，按流水回写这三类账户的余额（可选）
UPDATE biz_fund_account a
SET a.balance = (
  SELECT f.balance_after
  FROM biz_fund_flow f
  WHERE f.fund_account_id = a.id
  ORDER BY f.flow_date DESC, f.id DESC
  LIMIT 1
)
WHERE a.deleted = 0
  AND a.account_code IN ('ACC01', 'ACC02', 'ACC03')
  AND EXISTS (SELECT 1 FROM biz_fund_flow f WHERE f.fund_account_id = a.id);
