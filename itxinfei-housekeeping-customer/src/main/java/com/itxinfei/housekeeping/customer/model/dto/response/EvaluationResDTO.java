package com.itxinfei.housekeeping.customer.model.dto.response;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.Data;



import java.util.Date;



/**

 * 评价完整信息

 * 连带了评价的回复

 *

 * @author itxinfei（心飞为你飞）

 * @create 2023/4/22 16:34

 **/

@Data

@Schema(description = "评价完整信息")

public class EvaluationResDTO {



    @Schema(description = "评价id")

    private String id;



    @Schema(description = "评价对象id")

    private String targetId;



    @Schema(description = "关联id（如订单id）")

    private String relationId;



    @Schema(description = "评价对象名称")

    private String targetName;



    @Schema(description = "所属人id")

    private String ownerId;



    @Schema(description = "评价人id")

    private String evaluatorId;



    @Schema(description = "评价人信息")

    private Person evaluatorInfo;



    @Schema(description = "评价分数")

    private ScoreItem[] scoreArray;



    @Schema(description = "总分")

    private Double totalScore;



    @Schema(description = "评价等级，1差评，2中评，3好评")

    private Integer scoreLevel;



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



    @Schema(description = "运营/商家回复内容")

    private String replyContent;



    @Schema(description = "回复时间")

    private Date replyTime;



    @Schema(description = "回复人")

    private String replyBy;

    @Schema(description = "审核状态，0：待审，1：通过，2：驳回")
    private Integer auditStatus;

    @Schema(description = "审核人")
    private String auditBy;

    @Schema(description = "审核时间")
    private Date auditTime;

    @Schema(description = "审核备注/驳回原因")
    private String auditRemark;



    @Schema(description = "是否置顶，0为取消置顶，1为置顶")

    private Integer isTop;



    @Schema(description = "热度指标统计")

    private HotIndexStatistics statistics;



    @Schema(description = "热度值")

    private Integer hotScore;



    @Schema(description = "省份")

    private String province;



    @Schema(description = "创建时间")

    private Date createTime;



    @Schema(description = "更新时间")

    private Date updateTime;



    @Schema(description = "是否点赞")

    private Boolean isLiked;



    /**

     * 评分项

     */

    @Data

    @Schema(description = "评分项信息")

    public static class ScoreItem {

        /**

         * 评分项名称

         */

        @Schema(description = "评分项名称")

        private String itemName;



        /**

         * 分数

         */

        @Schema(description = "分数", requiredMode = Schema.RequiredMode.REQUIRED)

        private Double score;

    }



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



    /**

     * 热度指标统计

     */

    @Data

    @Schema(description = "热度指标统计")

    public static class HotIndexStatistics {

        /**

         * 点赞数

         */

        @Schema(description = "点赞数")

        private Integer likeNumber;



        /**

         * 回复数

         */

        @Schema(description = "回复数")

        private Integer replyNumber;



        /**

         * 内容质量分数

         */

        @Schema(description = "内容质量分数")

        private Integer qualityScore;

    }

}

