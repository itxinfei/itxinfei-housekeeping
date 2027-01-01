package com.itxinfei.housekeeping.customer.model.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * @author itxinfei（心飞为你飞）

 */

@Data

@Schema(description = "点赞请求")

public class LikeOrCancelReqDTO {



    @Schema(description = "点赞目标类型，1：评论点赞，2：回复点赞")

    private Integer likeTargetType = 1;



    /**

     * 点赞目标id

     */

    @Schema(description = "点赞目标id,评论id或回复id")

    private String id;



    /**

     * 点赞状态，0：取消点赞，1：点赞

     */

    @Schema(description = "点赞状态，0：取消点赞，1：点赞")

    private Integer state;

}