-- 支付渠道：线下收款（现金/对公转账）
-- 用途：家政订单服务完成后当面收款、对公转账等场景，不经过任何第三方，
--      仍生成 trading 交易单，由运营在后台「确认收款」后置为已付款。
-- 依赖：pay_channel 表（itxinfei_housekeeping_trade 库）；enterprise_id 与
--      orders 侧 xinfei.trade.offline-enterprise-id 默认值 1000001 保持一致。
-- 幂等：重复执行前先按 channel_label 判断，已有则跳过。

USE itxinfei_housekeeping_trade;

INSERT INTO `pay_channel`
(`id`, `channel_name`, `channel_label`, `domain`, `app_id`, `public_key`, `merchant_private_key`,
 `other_config`, `encrypt_key`, `remark`, `notify_url`, `enable_flag`, `enterprise_id`, `create_time`, `update_time`)
SELECT 1456996281682616999, '线下收款', 'OFFLINE', NULL, 'OFFLINE', 'N/A', 'N/A',
       NULL, NULL, '现金/对公转账，运营确认到账后置为已付款', NULL, 'YES', 1000001, NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_channel` WHERE `channel_label` = 'OFFLINE' AND `enable_flag` = 'YES'
);

-- 校验：应查到 1 条 OFFLINE 记录
SELECT id, channel_label, channel_name, enterprise_id, enable_flag
FROM `pay_channel`
WHERE `channel_label` = 'OFFLINE';