package com.collabcode.service;

import com.collabcode.model.OperationLog;
import com.collabcode.model.RoomFile;
import com.collabcode.ot.OTOperation;
import com.collabcode.repository.OperationLogRepository;
import com.collabcode.repository.RoomFileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Handles async PostgreSQL writes so the OT hot path (Redis + WebSocket) is never blocked by JPA.
 * Must be a separate Spring bean — @Async self-invocation within the same class bypasses the proxy.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OperationPersistenceService {

    private static final int AUTO_SNAPSHOT_EVERY = 100;

    private final RoomFileRepository fileRepository;
    private final OperationLogRepository opLogRepository;
    private final SnapshotService snapshotService;

    @Async("persistenceExecutor")
    @Transactional
    public void persistOperationAsync(UUID roomId, UUID fileId, String newContent,
                                      OTOperation op, long revision, UUID userId) {
        try {
            fileRepository.updateContentAndRevision(fileId, newContent, revision);

            opLogRepository.save(OperationLog.builder()
                    .fileId(fileId)
                    .userId(userId)
                    .type(op.getType())
                    .position(op.getPosition())
                    .content(op.getContent())
                    .length(op.getLength())
                    .revision(revision)
                    .clientId(op.getClientId())
                    .build());

            // Auto-snapshot every N operations
            if (revision % AUTO_SNAPSHOT_EVERY == 0) {
                fileRepository.findById(fileId).ifPresent(file ->
                    snapshotService.autoSnapshot(roomId, fileId, file.getName(), newContent)
                );
            }
        } catch (Exception e) {
            log.error("Failed to persist operation for file {} at revision {}", fileId, revision, e);
        }
    }
}
