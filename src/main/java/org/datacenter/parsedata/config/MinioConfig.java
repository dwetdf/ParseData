package org.datacenter.parsedata.config;

import io.minio.MinioClient;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Data
public class MinioConfig {

    @Value("${minio.endpoint:http://10.9.1.7:9001}")
    private String endpoint;

    @Value("${minio.accessKeyId:20xUMFarDwEau73nSkwm}")
    private String accessKeyId;

    @Value("${minio.accessKeySecret:oVBe40qf0kO5SHwEIFzC1fhu8Ry9oe9fbNNzdP7e}")
    private String accessKeySecret;

    @Value("${minio.bucketName:video-storage}")
    private String bucketName;

    @Value("${minio.enabled:false}")
    private boolean enabled;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKeyId, accessKeySecret)
                .build();
    }
}
