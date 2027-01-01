package com.itxinfei.housekeeping.api.customer.dto.request;



import io.swagger.v3.oas.annotations.media.Schema;


import lombok.AllArgsConstructor;

import lombok.Data;

import lombok.NoArgsConstructor;



/**

 * 评分项

 *

 * @author itxinfei（心飞为你飞）

 */

@Data

@NoArgsConstructor

@AllArgsConstructor

@Schema(description = "评价发表评分")

public class ScoreItem {

    /**

     * 评分项id

     */

    @Schema(description = "评分项id", requiredMode = Schema.RequiredMode.REQUIRED)

    private String itemId;



    /**

     * 评分项名称

     */

    @Schema(description = "评分项名称", requiredMode = Schema.RequiredMode.REQUIRED)

    private String itemName;



    /**

     * 分数

     */

    @Schema(description = "分数", requiredMode = Schema.RequiredMode.REQUIRED)

    private Double score;



    /**

     * 获取默认评分项

     *

     * @param itemId   评分项id

     * @param itemName 评分项名称

     * @return 评分项

     */

    public static ScoreItem defaultScoreItem(String itemId, String itemName) {

        return new ScoreItem(itemId, itemName, 5.0);

    }

}