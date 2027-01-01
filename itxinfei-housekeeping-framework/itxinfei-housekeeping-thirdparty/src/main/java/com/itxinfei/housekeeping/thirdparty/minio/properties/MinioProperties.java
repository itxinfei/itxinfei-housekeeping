package com.itxinfei.housekeeping.thirdparty.minio.properties;

import lombok.Data;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * MinIO 对象存储配置
 *
 * @author itxinfei（心飞为你飞）
 */
@Component
@ConfigurationProperties(prefix = "minio")
@ConditionalOnProperty(prefix = "minio", name = "enable", havingValue = "true")
@Data
public class MinioProperties {

    /**
     * MinIO 服务地址，如 http://192.168.20.88:9000
     */
    private String endpoint;

    /**
     * 访问密钥（对应 MINIO_ROOT_USER）
     */
    private String accessKey;

    /**
     * 访问密钥（对应 MINIO_ROOT_PASSWORD）
     */
    private String secretKey;

    /**
     * 桶名称
     */
    private String bucketName;
}
