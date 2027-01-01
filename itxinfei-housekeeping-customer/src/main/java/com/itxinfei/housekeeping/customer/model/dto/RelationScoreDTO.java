package com.itxinfei.housekeeping.customer.model.dto;

import lombok.Data;

/**
 * 关联id对应评分数据
 *
 * @author itxinfei（心飞为你飞）
 * @create 2023/9/16 10:28
 **/
@Data
public class RelationScoreDTO {
    /**
     * 关联id
     */
    private String relationId;
    
    /**
     * 评分
     */
    private Double score;
}