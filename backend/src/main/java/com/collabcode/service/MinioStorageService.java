package com.collabcode.service;

import com.collabcode.dto.SnapshotDto;
import io.minio.*;
import io.minio.messages.Item;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class MinioStorageService implements StorageService {

    private final MinioClient client;
    private final String bucket;

    public MinioStorageService(
            @Value("${minio.endpoint}")   String endpoint,
            @Value("${minio.access-key}") String accessKey,
            @Value("${minio.secret-key}") String secretKey,
            @Value("${minio.bucket}")     String bucket) {

        this.client = MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
        this.bucket = bucket;
        ensureBucket();
    }

    @Override
    public void saveSnapshot(UUID roomId, UUID fileId, String filename, String content) {
        String key = buildKey(roomId, fileId, filename);
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        try {
            client.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(key)
                    .stream(new ByteArrayInputStream(bytes), bytes.length, -1)
                    .contentType("text/plain")
                    .build());
            log.debug("Snapshot saved: {}", key);
        } catch (Exception e) {
            log.error("Failed to save snapshot {}", key, e);
            throw new RuntimeException("Snapshot save failed", e);
        }
    }

    @Override
    public List<SnapshotDto> listSnapshots(UUID roomId, UUID fileId) {
        String prefix = "rooms/" + roomId + "/files/" + fileId + "/";
        List<SnapshotDto> result = new ArrayList<>();
        try {
            Iterable<Result<Item>> objects = client.listObjects(
                    ListObjectsArgs.builder().bucket(bucket).prefix(prefix).recursive(true).build());

            for (Result<Item> r : objects) {
                Item item = r.get();
                Instant createdAt = item.lastModified() != null
                        ? item.lastModified().toInstant()
                        : Instant.now();
                result.add(SnapshotDto.builder()
                        .key(item.objectName())
                        .filename(item.objectName().substring(prefix.length()))
                        .sizeBytes(item.size())
                        .createdAt(createdAt)
                        .build());
            }
        } catch (Exception e) {
            log.error("Failed to list snapshots for file {}", fileId, e);
        }
        return result;
    }

    @Override
    public String getSnapshotContent(UUID roomId, UUID fileId, String objectKey) {
        try (InputStream is = client.getObject(
                GetObjectArgs.builder().bucket(bucket).object(objectKey).build())) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            log.error("Failed to retrieve snapshot {}", objectKey, e);
            throw new RuntimeException("Snapshot retrieval failed", e);
        }
    }

    @Override
    public void deleteSnapshot(UUID roomId, UUID fileId, String objectKey) {
        try {
            client.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(objectKey).build());
        } catch (Exception e) {
            log.error("Failed to delete snapshot {}", objectKey, e);
            throw new RuntimeException("Snapshot deletion failed", e);
        }
    }

    private String buildKey(UUID roomId, UUID fileId, String filename) {
        // rooms/{roomId}/files/{fileId}/{epochMillis}_{filename}
        return "rooms/" + roomId + "/files/" + fileId + "/"
                + Instant.now().toEpochMilli() + "_" + filename;
    }

    private void ensureBucket() {
        try {
            boolean exists = client.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
            if (!exists) {
                client.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
                log.info("Created MinIO bucket: {}", bucket);
            }
        } catch (Exception e) {
            log.warn("Could not verify/create MinIO bucket '{}': {} — snapshots may not work until MinIO is reachable",
                    bucket, e.getMessage());
        }
    }
}
