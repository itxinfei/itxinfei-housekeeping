package com.itxinfei.housekeeping.customer.properties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 评价对象配置
 *
 * @author itxinfei（心飞为你飞）
 * @create 2023/9/11 17:03
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationTargetProperties {

    /**
     * 评价对象类型id，6：服务评价，7：师傅评价
     */
    private String targetTypeId;
}
