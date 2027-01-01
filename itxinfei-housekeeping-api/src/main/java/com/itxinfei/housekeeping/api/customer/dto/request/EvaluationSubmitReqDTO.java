package com.itxinfei.housekeeping.api.customer.dto.request;



import com.itxinfei.housekeeping.common.model.CurrentUserInfo;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 发表评价请求体

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/9/11 16:22

 **/

@Data

@Schema(description = "发表评价请求体")

public class EvaluationSubmitReqDTO {



    @Schema(description = "当前用户信息", hidden = true)

    private CurrentUserInfo currentUserInfo;



    /**

     * 用户类型

     */

    @Schema(description = "用户类型", hidden = true)

    private Integer userType;



    /**

     * 用户id

     */

    @Schema(description = "用户id", hidden = true)

    private Long userId;



    @Schema(description = "订单id")

    private Long ordersId;



    @Schema(description = "服务项评价内容")

    private String serveItemEvaluationContent;



    @Schema(description = "服务项评价图片列表")

    private String[] serveItemPictureArray;



    @Schema(description = "服务项评分项列表")

    private ScoreItem[] serveItemScoreItems;



    @Schema(description = "师傅评价内容")

    private String serveProviderEvaluationContent;



    @Schema(description = "师傅评分项列表")

    private ScoreItem[] serveProviderScoreItems;



    @Schema(description = "是否匿名,0为未匿名，1为匿名", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer isAnonymous;

}

