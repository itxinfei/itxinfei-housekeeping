package com.itxinfei.housekeeping.customer.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 评价配置
 *
 * @author itxinfei（心飞为你飞）
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "xinfei.evaluation")
public class EvaluationProperties {

    /**
     * 服务项评价配置，默认评价类型id为6
     */
    private EvaluationTargetProperties serveItem = new EvaluationTargetProperties("6");

    /**
     * 师傅/机构评价配置，默认评价类型id为7
     */
    private EvaluationTargetProperties serveProvider = new EvaluationTargetProperties("7");

    /**
     * 完成后可评价天数，超过窗口不可再评价（决策 B：500 完成态 + 时间窗）
     */
    private Integer evaluationWindowDays = 15;
}
