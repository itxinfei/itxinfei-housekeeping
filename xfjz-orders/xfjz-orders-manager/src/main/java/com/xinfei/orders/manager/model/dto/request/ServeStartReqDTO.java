package com.xinfei.orders.manager.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.util.List;



/**

 * @author itxinfei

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

}

