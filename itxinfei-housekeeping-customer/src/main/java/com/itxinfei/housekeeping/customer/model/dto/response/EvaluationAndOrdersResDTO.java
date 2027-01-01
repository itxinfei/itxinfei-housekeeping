package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.time.LocalDateTime;

import java.util.Date;



/**

 * 评价和订单响应数据

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/4/22 16:34

 **/

@Data

@Schema(description = "评价和订单响应数据")

public class EvaluationAndOrdersResDTO {



    @Schema(description = "评价id")

    private String id;



    @Schema(description = "评价对象id")

    private String targetId;



    @Schema(description = "关联id（如订单id）")

    private String relationId;



    @Schema(description = "评价对象名称")

    private String targetName;



    @Schema(description = "评价人id")

    private String evaluatorId;



    @Schema(description = "评价人信息")

    private Person evaluatorInfo;



    @Schema(description = "总分")

    private Double totalScore;



    @Schema(description = "评价等级，1差评，2中评，3好评")

    private Integer scoreLevel;

    @Schema(description = "审核状态，0待审，1通过，2驳回")
    private Integer auditStatus;

    @Schema(description = "审核备注/驳回原因")
    private String auditRemark;



    @Schema(description = "评价内容")

    private String content;



    @Schema(description = "评价图片列表")

    private String[] pictureArray;

    @Schema(description = "追评内容（CU-EVL-002）")

    private String appendContent;

    @Schema(description = "追评图片列表（CU-EVL-002）")

    private String[] appendPictureArray;

    @Schema(description = "追评时间（CU-EVL-002）")

    private Date appendTime;



    @Schema(description = "创建时间")

    private Date createTime;



    @Schema(description = "更新时间")

    private Date updateTime;



    @Schema(description = "是否点赞")

    private Boolean isLiked;



    @Schema(description = "服务预约时间")

    private LocalDateTime serveStartTime;



    @Schema(description = "服务地址")

    private String serveAddress;



    @Schema(description = "服务项图片")

    private String serveItemImg;





    /**

     * 人物信息

     */

    @Data

    @Schema(description = "人物信息")

    public static class Person {

        /**

         * 昵称

         */

        @Schema(description = "昵称")

        private String nickName;



        /**

         * 头像

         */

        @Schema(description = "头像")

        private String avatar;



        /**

         * 是否匿名

         */

        @Schema(description = "是否匿名,0为未匿名，1为匿名")

        private Integer isAnonymous;

    }

}

