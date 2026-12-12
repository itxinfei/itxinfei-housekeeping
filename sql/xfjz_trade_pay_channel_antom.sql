-- 支付渠道：Antom 跨境收单（CKP Hosted 托管收银台）
-- 用途：Antom 沙箱联调，验证"下单→跳/扫 Antom 收银台→异步通知→改单→退款"整条链路。
-- 密钥：merchant-private-key / antom-public-key 只放环境变量或 Nacos（xinfei.antom），不进本表、不进仓库。
-- 依赖：order 侧 xinfei.trade.antom-enterprise-id（默认 1000003）与本行 enterprise_id 一致；
--       trade 侧 xinfei.antom.enterprise-id 同理。
-- 幂等：已存在则跳过。

USE itxinfei_housekeeping_trade;

-- 1) 插入 ANTOM 渠道（app_id 填 Antom clientId，真实值按沙箱返回填写，此处占位）
INSERT INTO `pay_channel`
(`id`, `channel_name`, `channel_label`, `domain`, `app_id`, `public_key`, `merchant_private_key`,
 `other_config`, `encrypt_key`, `remark`, `notify_url`, `enable_flag`, `enterprise_id`, `create_time`, `update_time`)
SELECT 1456996281682617003, 'Antom跨境收单', 'ANTOM', 'open-sea-global.alipay.com', 'SANDBOX_XXXX',
       'SEE_ENV_ANTOM_PUBLIC_KEY', 'SEE_ENV_ANTOM_MERCHANT_PRIVATE_KEY',
       '{"currency":"USD","productCode":"CASHIER_PAYMENT","productScene":"CHECKOUT_PAYMENT"}', NULL,
       'Antom 沙箱，托管收银台；密钥仅在环境变量/Nacos，不落表',
       NULL, 'YES', 1000003, NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_channel` WHERE `channel_label` = 'ANTOM'
);

-- 2) 校验
SELECT id, channel_label, channel_name, app_id, enterprise_id, enable_flag
FROM `pay_channel`
WHERE `channel_label` = 'ANTOM';