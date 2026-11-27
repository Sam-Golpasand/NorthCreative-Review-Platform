package com.editingplatform.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.UUID;

@Service
public class CloudFileStorageService implements FileStorageService {
    private final S3Client s3;
    private final S3Presigner presigner;
    private final String bucket;
    private final Duration presignDuration;

    public CloudFileStorageService(S3Client s3, S3Presigner presigner,
                                   @Value("${cloudflare.r2.bucket}") String bucket,
                                   @Value("${cloudflare.r2.presign-minutes}") long presignMinutes) {
        this.s3 = s3;
        this.presigner = presigner;
        this.bucket = bucket;
        this.presignDuration = Duration.ofMinutes(presignMinutes);
    }

    // Uploads video file to the bucket in cloudflare
    // s3.putObject is not resumable and allows only up to 5GB
    // for larger files/resumable upload multipart upload needs implementation
    @Override
    public String store(MultipartFile file) throws IOException {
        String storageKey = UUID.randomUUID().toString();

        try (InputStream in = file.getInputStream()) {
            s3.putObject(b -> b.bucket(bucket).key(storageKey).contentType("video/mp4"),
                    RequestBody.fromInputStream(in, file.getSize()));
        } catch (SdkException e) {
            throw new IOException("Could not upload video to R2", e);
        }
        return storageKey;
    }

    // Creates a presigned url for the video streaming
    @Override
    public String getPlaybackUrl(String storageKey) {
        GetObjectRequest get = GetObjectRequest.builder().bucket(bucket).key(storageKey).build();
        GetObjectPresignRequest presign = GetObjectPresignRequest.builder()
                .signatureDuration(presignDuration)
                .getObjectRequest(get).build();

        return presigner.presignGetObject(presign).url().toString();
    }

    @Override
    public void delete(String storageKey) throws IOException {
        try {
            s3.deleteObject(b -> b.bucket(bucket).key(storageKey));
        } catch (SdkException e) {
            throw new IOException("Could not delete " + storageKey + " from R2", e);
        }
    }
}

