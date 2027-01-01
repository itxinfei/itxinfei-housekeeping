package com.itxinfei.housekeeping.trade.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Antom（蚂蚁国际）跨境收单配置。
 * <p>
 * 沙箱凭据由 {@code antom sandbox create} 生成，只允许放环境变量或 Nacos，
 * 仓库内的 application.yml 只保留占位符，禁止把私钥写进代码或提交历史。
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Component
@ConfigurationProperties(prefix = "xinfei.antom")
public class AntomPayProperties {

    /**
     * 平台内部商户标识，与 pay_channel 的 ANTOM 行 enterprise_id 对齐。
     * Antom 的 clientId 是字符串（形如 SANDBOX_xxxx），存在 pay_channel.app_id；
     * enterprise_id 仍用内部数字标识，保持与订单侧 findByEnterpriseId 的 Long 契约一致。
     */
    private Long enterpriseId = 1000003L;

    /**
     * Antom 分配的应用 clientId。
     */
    private String clientId;

    /**
     * 商户私钥（PKCS#8，不带 BEGIN/END 头尾）。仅用于服务端签名。
     */
    private String merchantPrivateKey;

    /**
     * Antom 公钥，用于校验异步通知签名。与应用公钥不是同一把。
     */
    private String antomPublicKey;

    /**
     * 网关地址。沙箱 Asia 节点为 https://open-sea-global.alipay.com。
     */
    private String gatewayUrl = "https://open-sea-global.alipay.com";

    /**
     * 异步通知地址，需公网可达。
     */
    private String notifyUrl;

    /**
     * 支付完成后买家被跳回的商户地址。
     */
    private String redirectUrl;

    /**
     * 结算币种。沙箱联调用 USD：项目内部金额是人民币元，这里按"元→最小单位"直接乘 100 送出，
     * 仅验证链路，不做汇率换算；真实上线必须按结算币种与实时汇率重算。
     */
    private String currency = "USD";

    /**
     * 是否把请求/响应落到 antom_debug.log（开发调试用，上线前关掉）。
     */
    private Boolean debugLog = Boolean.TRUE;

    /**
     * 调试日志文件名，落在项目根目录。
     */
    private String debugLogPath = "antom_debug.log";
}
