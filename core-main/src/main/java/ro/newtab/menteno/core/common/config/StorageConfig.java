package ro.newtab.menteno.core.common.config;

import io.minio.MinioClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StorageConfig {
    @Value("${storage.credentials.secretKey}")
    String secretKey;
    @Value("${storage.endpoint}")
    String endpoint;
    @Value("${storage.port}")
    String port;
    @Value("${storage.credentials.accessKey}")
    private String accessKey;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder().endpoint(endpoint + ":" + port)
                .credentials(accessKey, secretKey)
                .build();
    }
}
