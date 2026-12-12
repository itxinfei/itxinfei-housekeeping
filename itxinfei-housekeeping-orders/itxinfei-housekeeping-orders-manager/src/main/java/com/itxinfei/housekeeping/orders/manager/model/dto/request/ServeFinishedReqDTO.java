package com.itxinfei.housekeeping.orders.manager.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import jakarta.validation.constraints.NotNull;

import jakarta.validation.constraints.Size;

import java.util.List;



@Data

@Schema(description = "服务开始模型")

public class ServeFinishedReqDTO {

    @Schema(description = "服务id")

    private Long id;



    @Schema(description = "服务完成图片")

    @NotNull(message = "请上传服务完成图片")

    @Size(min = 1, max = 3, message = "上传1-3张照片")

    private List<String> serveAfterImgs;



    @Schema(description = "服务完成说明")

    private String serveAfterIllustrate;

}

