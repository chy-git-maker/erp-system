-- ============================================================
-- 资金账户种子数据：按资金流水中的账户名称填写资金账户，并将资金流水统计后回写到资金账户余额
--
-- 1) 按资金流水中的账户填写：资金流水(biz_fund_flow) 使用的 fund_account_id / opposite_account_id
--    对应账户名称（如 公司基本户、现金账户），本脚本插入与流水一致的账户名称及编码（ACC01/02/03/04/05）。
-- 2) 资金流水统计回写：按账户统计资金流水，将每个账户的「流水金额合计 SUM(amount)」回写到 biz_fund_account.balance。
--    金额正为收入、负为支出，合计即为该账户当前应有余额。
--
-- 执行顺序：先 INSERT 资金账户（若已存在同编码则 IGNORE），再按流水金额总计更新各账户余额。
-- 使用方式：在已建库、已执行 schema.sql 且已有 biz_fund_flow 数据的前提下执行本文件。
-- ============================================================
SET NAMES utf8mb4;

-- ---------- 一、按资金流水中的账户名称填写资金账户（与流水中出现的账户名称一致）----------
INSERT IGNORE INTO biz_fund_account (account_code, account_name, account_type, bank_name, bank_account, balance, status, remark, create_by, deleted) VALUES
('ACC01', '公司基本户', 'bank', '中国工商银行XX支行', '6222021234567890', 0.00, 1, '对公主账户，用于采购付款、销售收款、资金流水、转账、对账', 1, 0),
('ACC02', '现金账户', 'cash', NULL, NULL, 0.00, 1, '现金，可与基本户互转、资金流水、转账、对账', 1, 0),
('ACC03', '支付宝企业号', 'alipay', NULL, '企业支付宝', 0.00, 1, '线上收款、资金流水', 1, 0),
('ACC04', '微信企业号', 'wechat', NULL, '企业微信支付', 0.00, 1, '微信收款、资金流水', 1, 0),
('ACC05', '备用账户', 'other', NULL, NULL, 0.00, 1, '其他/备用', 1, 0);

-- ---------- 二、按资金流水模块中金额的总计更新资金账户余额（balance = 该账户流水 SUM(amount)）----------
-- 仅更新在 biz_fund_flow 中有流水的账户：余额 = 该账户所有流水金额之和（正收入负支出）
UPDATE biz_fund_account a
SET a.balance = (
  SELECT COALESCE(SUM(f.amount), 0)
  FROM biz_fund_flow f
  WHERE f.fund_account_id = a.id
)
WHERE a.deleted = 0
  AND EXISTS (SELECT 1 FROM biz_fund_flow f WHERE f.fund_account_id = a.id);
