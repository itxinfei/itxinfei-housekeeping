package com.itxinfei.housekeeping.customer.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @author itxinfei（心飞为你飞）
 */
@ConfigurationProperties(prefix = "xinfei")
@Configuration
@Data
public class ApplicationProperties {

    private String jwtKey;
}
