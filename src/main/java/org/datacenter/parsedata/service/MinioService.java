package org.datacenter.parsedata.service;

import io.minio.*;
import io.minio.errors.*;
import io.minio.http.Method;
import lombok.extern.slf4j.Slf4j;
import org.datacenter.parsedata.config.MinioConfig;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class MinioService {

    private final MinioClient minioClient;
    private final MinioConfig minioConfig;

    public MinioService(MinioClient minioClient, MinioConfig minioConfig) {
        this.minioClient = minioClient;
        this.minioConfig = minioConfig;
        
        // 确保存储桶存在
        if (minioConfig.isEnabled()) {
            try {
                boolean bucketExists = minioClient.bucketExists(
                        BucketExistsArgs.builder()
                                .bucket(minioConfig.getBucketName())
                                .build());
                if (!bucketExists) {
                    minioClient.makeBucket(
                            MakeBucketArgs.builder()
                                    .bucket(minioConfig.getBucketName())
                                    .build());
                    log.info("创建 MinIO 存储桶: {}", minioConfig.getBucketName());
                }
            } catch (Exception e) {
                log.error("MinIO 存储桶初始化失败: {}", e.getMessage(), e);
            }
        }
    }

    /**
     * 上传文件到 MinIO
     * @param objectName 对象名称（路径）
     * @param file 文件
     * @return 访问 URL
     */
    public String uploadFile(String objectName, File file) {
        if (!minioConfig.isEnabled()) {
            log.info("MinIO 存储未启用，跳过上传");
            return null;
        }
        
        try (InputStream inputStream = new FileInputStream(file)) {
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "video/mp4");
            
            // 上传文件
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .stream(inputStream, file.length(), -1)
                            .contentType("video/mp4")
                            .headers(headers)
                            .build());
            
            log.info("文件已上传到 MinIO: {}", objectName);
            
            // 生成访问URL (7天有效期)
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .method(Method.GET)
                            .expiry(7, TimeUnit.DAYS)
                            .build());
            
        } catch (Exception e) {
            log.error("上传文件到 MinIO 失败: {}", e.getMessage(), e);
            return null;
        }
    }
} 