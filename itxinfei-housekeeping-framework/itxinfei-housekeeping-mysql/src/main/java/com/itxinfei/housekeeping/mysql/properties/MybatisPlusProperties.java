package com.itxinfei.housekeeping.mysql.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author itxinfei（心飞为你飞）
 */
@Configuration
@ConfigurationProperties(prefix = "mybatis-plus")
@Data
public class MybatisPlusProperties {
    private Page page = new Page();
    @Data
    public static class Page {
        /**
         * 默认最大分页200条
         */
        private Long maxLimit = 200L;
    }
}
