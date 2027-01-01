package com.itxinfei.housekeeping.thirdparty.minio;

import com.itxinfei.housekeeping.thirdparty.core.storage.StorageService;
import com.itxinfei.housekeeping.thirdparty.minio.properties.MinioProperties;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.UUID;

/**
 * MinIO 对象存储实现（S3 兼容协议）
 *
 * @author itxinfei（心飞为你飞）
 */
@Slf4j
@Service
@ConditionalOnBean(MinioProperties.class)
public class MinioStorageServiceImpl implements StorageService {

    @Autowired
    private MinioProperties minioProperties;

    /**
     * 文件上传
     *
     * @param extension   文件拓展名
     * @param inputStream 文件流
     * @return 文件访问路径（http://endpoint/bucket/objectName）
     */
    @Override
    public String upload(String extension, InputStream inputStream) {
        String fileName = UUID.randomUUID() + extension;
        try {
            MinioClient minioClient = MinioClient.builder()
                    .endpoint(minioProperties.getEndpoint())
                    .credentials(minioProperties.getAccessKey(), minioProperties.getSecretKey())
                    .build();

            // 桶不存在则自动创建
            boolean bucketExists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(minioProperties.getBucketName()).build());
            if (!bucketExists) {
                minioClient.makeBucket(
                        MakeBucketArgs.builder().bucket(minioProperties.getBucketName()).build());
            }

            // 上传对象（objectSize=-1 表示未知长度，由 SDK 缓冲后上传）
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(minioProperties.getBucketName())
                    .object(fileName)
                    .stream(inputStream, -1, 10485760)
                    .build());

            // 文件访问路径规则 http://endpoint/bucket/objectName
            return minioProperties.getEndpoint() + "/" + minioProperties.getBucketName() + "/" + fileName;
        } catch (Exception e) {
            log.error("MinIO 上传异常，Error Message:{}", e.getMessage(), e);
            return null;
        }
    }
}
