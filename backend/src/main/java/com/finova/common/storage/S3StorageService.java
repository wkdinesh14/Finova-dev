package com.finova.common.storage;

import com.finova.common.config.StorageProperties;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.InputStream;
import java.net.URI;

/**
 * Unified object storage adapter supporting both AWS S3 (SaaS) and MinIO (local/on-prem).
 */
@Service
public class S3StorageService implements StorageService {

    private final StorageProperties properties;
    private final S3Client s3Client;

    public S3StorageService(StorageProperties properties) {
        this.properties = properties;
        this.s3Client = buildClient(properties);
    }

    private S3Client buildClient(StorageProperties props) {
        S3ClientBuilder builder = S3Client.builder()
            .region(Region.of(props.region()))
            .serviceConfiguration(S3Configuration.builder()
                .pathStyleAccessEnabled(props.pathStyleAccess())
                .build());

        if (props.endpoint() != null && !props.endpoint().isBlank()) {
            builder.endpointOverride(URI.create(props.endpoint()));
        }

        if (props.accessKey() != null && !props.accessKey().isBlank()
            && props.secretKey() != null && !props.secretKey().isBlank()) {
            builder.credentialsProvider(StaticCredentialsProvider.create(
                AwsBasicCredentials.create(props.accessKey(), props.secretKey())
            ));
        } else {
            builder.credentialsProvider(DefaultCredentialsProvider.create());
        }

        return builder.build();
    }

    @Override
    public String upload(String key, InputStream content, long contentLength, String contentType) {
        PutObjectRequest request = PutObjectRequest.builder()
            .bucket(properties.bucket())
            .key(key)
            .contentType(contentType)
            .build();
        s3Client.putObject(request, RequestBody.fromInputStream(content, contentLength));
        return key;
    }

    @Override
    public byte[] download(String key) {
        GetObjectRequest request = GetObjectRequest.builder()
            .bucket(properties.bucket())
            .key(key)
            .build();
        return s3Client.getObjectAsBytes(request).asByteArray();
    }

    @Override
    public void delete(String key) {
        DeleteObjectRequest request = DeleteObjectRequest.builder()
            .bucket(properties.bucket())
            .key(key)
            .build();
        s3Client.deleteObject(request);
    }
}