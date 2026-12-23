-- 支付宝沙箱渠道切换（联调用，不要当生产脚本跑）
--
-- 原理：itxinfei-housekeeping-trade 的 AlipayConfig 用 pay_channel.domain 作为 easysdk 的 gatewayHost，
--      路径 /gateway.do 由 SDK 自动拼接。因此把 domain 换成沙箱网关、密钥换成沙箱应用的，
--      代码零改动即可切到支付宝沙箱。
--
-- 执行前必须准备（开放平台 => 沙箱 => 沙箱应用）：
--   1. 沙箱 APPID           —— 形如 2021xxxxxxxxxx
--   2. 沙箱应用私钥          —— 公钥模式下的应用私钥（RSA2）
--   3. 沙箱支付宝公钥        —— 注意是"支付宝公钥"，不是你自己的应用公钥
--   4. 沙箱卖家 PID          —— 沙箱账号里的商家账号，形如 2088xxxxxxxxxxxx
--   5. 公网可访问的回调地址   —— 内网需 cpolar/ngrok 暴露 trade 服务
--
-- 对应还要改订单侧配置（Nacos itxinfei-housekeeping 命名空间——实体待随统一治理切换，itxinfei-housekeeping-orders-manager 的专属 yaml）：
--   xinfei.trade.ali-enterprise-id = <沙箱卖家 PID>
--   否则订单侧拿正式商户号去查 pay_channel 会查不到记录（findByEnterpriseId 精确匹配）。
--
-- 回滚：把下面第 2 步插入的行 enable_flag 置 NO，把第 1 步禁用行置回 YES，
--      并把 xinfei.trade.ali-enterprise-id 改回正式值。

USE itxinfei_housekeeping_trade;

-- 1) 先禁用现有正式支付宝渠道（保留记录，便于回滚，不删除）
UPDATE `pay_channel`
SET `enable_flag` = 'NO', `update_time` = NOW()
WHERE `channel_label` = 'ALI_PAY'
  AND `domain` NOT LIKE '%alipaydev%'
  AND `enable_flag` = 'YES';

-- 2) 插入沙箱渠道（尖括号全部替换后再执行）
INSERT INTO `pay_channel`
(`id`, `channel_name`, `channel_label`, `domain`, `app_id`, `public_key`, `merchant_private_key`,
 `other_config`, `encrypt_key`, `remark`, `notify_url`, `enable_flag`, `enterprise_id`, `create_time`, `update_time`)
VALUES
(1456996281682617001, '支付宝沙箱', 'ALI_PAY', 'openapi-sandbox.dl.alipaydev.com',
 '<沙箱APPID>',
 '<沙箱支付宝公钥>',
 '<沙箱应用私钥>',
 NULL, NULL,
 '支付宝沙箱联调，非生产',
 'https://<公网域名>/trade/open/notify/alipay/<沙箱卖家PID>',
 'YES', <沙箱卖家PID>, NOW(), NOW());

-- 3) 校验：沙箱行 1 条、enable_flag=YES，且 enterprise_id 与订单侧配置一致
SELECT id, channel_name, channel_label, domain, app_id, enterprise_id, notify_url, enable_flag
FROM `pay_channel`
WHERE `channel_label` = 'ALI_PAY';

-- 4) 校验：同一 enterprise_id + 渠道 不能有两条启用记录（否则 findByEnterpriseId 会抛 TooManyResults）
SELECT enterprise_id, channel_label, COUNT(*) AS enabled_cnt
FROM `pay_channel`
WHERE `enable_flag` = 'YES'
GROUP BY enterprise_id, channel_label
HAVING enabled_cnt > 1;