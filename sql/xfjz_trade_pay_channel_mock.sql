-- 支付渠道：模拟支付（MOCK）
-- 用途：微信支付 v3 无沙箱时的全链路回归渠道。二维码指向 trade 服务自建收银台，
--      扫码确认后走与三方回调同段的验签、金额校验、幂等、MQ 逻辑，不产生真实扣款。
-- 依赖：order 侧 xinfei.trade.mock-enterprise-id（默认 1000002）与本行 enterprise_id 一致。
-- 幂等：已存在则跳过。

USE itxinfei_housekeeping_trade;

-- 1) 插入 MOCK 渠道
INSERT INTO `pay_channel`
(`id`, `channel_name`, `channel_label`, `domain`, `app_id`, `public_key`, `merchant_private_key`,
 `other_config`, `encrypt_key`, `remark`, `notify_url`, `enable_flag`, `enterprise_id`, `create_time`, `update_time`)
SELECT 1456996281682617002, '模拟支付', 'MOCK', NULL, 'MOCK', 'N/A', 'N/A',
       NULL, NULL, '自建模拟收银台，仅测试环境，不产生真实扣款',
       '/trade/open/notify/mock/1000002', 'YES', 1000002, NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_channel` WHERE `channel_label` = 'MOCK' AND `enable_flag` = 'YES'
);

-- 2) 校验
SELECT id, channel_label, channel_name, enterprise_id, enable_flag
FROM `pay_channel`
WHERE `channel_label` = 'MOCK';