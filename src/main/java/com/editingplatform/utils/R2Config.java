package com.editingplatform.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.checksums.RequestChecksumCalculation;
import software.amazon.awssdk.core.checksums.ResponseChecksumValidation;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;

// R2 is the CloudFlare cloud object storage
@Configuration
public class R2Config {
    private final URI endpoint;
    private final StaticCredentialsProvider credentials;

    public R2Config(@Value("${cloudflare.r2.endpoint}") String endpoint,
                    @Value("${cloudflare.r2.access-key-id}") String accessKeyId,
                    @Value("${cloudflare.r2.secret-access-key}") String secretKey) {
        this.endpoint = URI.create(endpoint);
        this.credentials = StaticCredentialsProvider.create(
                AwsBasicCredentials.create(accessKeyId, secretKey));
    }

    // Honestly fulgte bare ca. den her guide
    // https://sngermiyanoglu.medium.com/how-to-upload-file-in-cloudflare-r2-through-spring-boot-3b497dbe0265
    @Bean
    public S3Client s3Client() {
        S3Configuration serviceConfig = S3Configuration.builder()
                .pathStyleAccessEnabled(true)
                .chunkedEncodingEnabled(false)
                .build();

        return S3Client.builder()
                .endpointOverride(endpoint)
                .region(Region.of("auto"))
                .credentialsProvider(credentials)
                .serviceConfiguration(serviceConfig)
                .requestChecksumCalculation(RequestChecksumCalculation.WHEN_REQUIRED)
                .responseChecksumValidation(ResponseChecksumValidation.WHEN_REQUIRED)
                .build();
    }

    /**
     * Presigned URLs are an S3 concept for granting temporary access to objects
     * without exposing your API credentials. A presigned URL includes signature parameters
     * in the URL itself, authorizing anyone with the URL to perform a specific operation
     * (like GetObject or PutObject) on a specific object until the URL expires.
     * They are ideal for granting temporary access to specific objects,
     * such as allowing users to upload files directly to R2 or providing time-limited download links.
     */
    @Bean
    public S3Presigner s3Presigner() {
        return S3Presigner.builder()
                .endpointOverride(endpoint)
                .region(Region.of("auto"))
                .credentialsProvider(credentials)
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
                .build();
    }
}
