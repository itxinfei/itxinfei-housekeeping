package com.itxinfei.housekeeping.knife4j.config;

import com.itxinfei.housekeeping.knife4j.filter.SwaggerFilter;
import com.itxinfei.housekeeping.knife4j.properties.SwaggerProperties;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import jakarta.annotation.Resource;

/**
 * Knife4j Next（springdoc 3 / OpenAPI3）配置
 *
 * @Author itxinfei
 */
@Configuration
@EnableConfigurationProperties({SwaggerProperties.class})
@Import(SwaggerFilter.class)
@ConditionalOnProperty(prefix = "swagger", name = "enable", havingValue = "true")
public class Knife4jConfiguration {

    @Resource
    private SwaggerProperties swaggerProperties;

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI()
                .info(new Info()
                        .title(swaggerProperties.getTitle())
                        .description(swaggerProperties.getDescription())
                        .version(swaggerProperties.getVersion())
                        .contact(new Contact()
                                .name(swaggerProperties.getContactName())
                                .url(swaggerProperties.getContactUrl())
                                .email(swaggerProperties.getContactEmail())));
    }

    @Bean
    public GroupedOpenApi publicApi() {
        return GroupedOpenApi.builder()
                .group("default")
                .packagesToScan(swaggerProperties.getPackagePath())
                .pathsToMatch("/**")
                .build();
    }
}
