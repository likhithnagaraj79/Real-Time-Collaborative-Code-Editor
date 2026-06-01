package com.collabcode.service;

import com.collabcode.dto.SnapshotDto;

import java.util.List;
import java.util.UUID;

public interface StorageService {

    void saveSnapshot(UUID roomId, UUID fileId, String filename, String content);

    List<SnapshotDto> listSnapshots(UUID roomId, UUID fileId);

    String getSnapshotContent(UUID roomId, UUID fileId, String objectKey);

    void deleteSnapshot(UUID roomId, UUID fileId, String objectKey);
}
