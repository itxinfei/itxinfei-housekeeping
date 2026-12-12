package com.itxinfei.housekeeping.trade.model.dto;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Builder;

import lombok.Data;

import lombok.NoArgsConstructor;



import java.time.LocalDateTime;



/**

 * @ClassName PayChannelVo.java

 * @Description 支付通道

 */

@Data

@Builder

@NoArgsConstructor

@AllArgsConstructor

@Schema(description = "支付通道对象")

public class PayChannelDTO {



    @Schema(description = "主键")

    private Long id;

    @Schema(description = "通道名称")

    private String channelName;

    @Schema(description = "通道唯一标记")

    private String channelLabel;

    @Schema(description = "域名")

    private String domain;

    @Schema(description = "商户appid")

    private String appId;

    @Schema(description = "公钥")

    private String publicKey;

    @Schema(description = "商户私钥")

    private String merchantPrivateKey;

    @Schema(description = "其他配置")

    private String otherConfig;

    @Schema(description = "AES混淆密钥")

    private String encryptKey;

    @Schema(description = "说明")

    private String remark;

    @Schema(description = "选中节点")

    private String[] checkedIds;

    @Schema(description = "回调地址")

    private String notifyUrl;

    @Schema(description = "是否有效")

    protected String enableFlag;

    @Schema(description = "商户号")

    private Long enterpriseId;

    @Schema(description = "创建时间")

    protected LocalDateTime createdTime;

    @Schema(description = "更新时间")

    protected LocalDateTime updatedTime;

}

