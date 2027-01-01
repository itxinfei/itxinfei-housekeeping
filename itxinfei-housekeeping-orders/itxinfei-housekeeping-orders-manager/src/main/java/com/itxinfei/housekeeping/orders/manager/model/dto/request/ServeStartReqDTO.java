package com.itxinfei.housekeeping.orders.manager.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.util.List;



/**

 * @author itxinfei（心飞为你飞）

 */

@Data

@Schema(description = "服务完成模型")

public class ServeStartReqDTO {

    @Schema(description = "服务开始id")

    private Long id;



    @Schema(description = "服务图片")

    private List<String> serveBeforeImgs;



    @Schema(description = "服务前说明")

    private String serveBeforeIllustrate;

    @Schema(description = "迟到原因，1客户改约 2地址错误找不到 3不可抗力；不填按迟到计（需求文档 26 §4.3）")
    private Integer lateReason;

    @Schema(description = "迟到举证图，选择免责原因时必填，1-3张")
    private List<String> lateProofImgs;

}

