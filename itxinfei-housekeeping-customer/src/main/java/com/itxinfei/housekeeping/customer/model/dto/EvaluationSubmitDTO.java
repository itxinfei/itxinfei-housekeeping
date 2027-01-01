package com.itxinfei.housekeeping.customer.model.dto;



import com.itxinfei.housekeeping.api.customer.dto.request.ScoreItem;

import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



/**

 * 评价提交对象

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/4/22 10:32

 **/

@Data

@Schema(description = "评价提交对象")

public class EvaluationSubmitDTO {

    /**

     * 评价对象id

     */

    @Schema(description = "评价对象id", requiredMode = Schema.RequiredMode.REQUIRED)

    private String targetId;



    /**

     * 关联id（如订单id）

     */

    @Schema(description = "关联id（如订单id）")

    private String relationId;



    /**

     * 评价对象名称

     */

    @Schema(description = "评价对象名称")

    private String targetName;



    /**

     * 所属人id

     */

    @Schema(description = "所属人id")

    private String ownerId;



    /**

     * 是否匿名

     */

    @Schema(description = "是否匿名,0为未匿名，1为匿名", requiredMode = Schema.RequiredMode.REQUIRED)

    private Integer isAnonymous;



    /**

     * 评价分数

     */

    @Schema(description = "评价分数")

    private ScoreItem[] scoreArray;



    /**

     * 评价内容

     */

    @Schema(description = "评价内容")

    private String content;



    /**

     * 评价图片列表

     */

    @Schema(description = "评价图片列表")

    private String[] pictureArray;



    /**

     * 非前端传入，在controller层设置

     */

    private String ip;

}

