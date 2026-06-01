package com.collabcode.service;

import com.collabcode.dto.SnapshotDto;
import com.collabcode.model.RoomFile;
import com.collabcode.ot.DocumentState;
import com.collabcode.repository.RoomFileRepository;
import com.collabcode.repository.RoomMemberRepository;
import com.collabcode.security.UserPrincipal;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SnapshotService {

    private final StorageService storageService;
    private final RoomFileRepository fileRepository;
    private final RoomMemberRepository memberRepository;
    private final OperationService operationService;

    public List<SnapshotDto> listSnapshots(UUID roomId, UUID fileId, UserPrincipal principal) {
        assertMember(roomId, principal);
        return storageService.listSnapshots(roomId, fileId);
    }

    public SnapshotDto takeSnapshot(UUID roomId, UUID fileId, UserPrincipal principal) {
        assertMember(roomId, principal);
        RoomFile file = fileRepository.findByIdAndRoomId(fileId, roomId)
                .orElseThrow(() -> new EntityNotFoundException("File not found"));

        // Get latest content from Redis (source of truth during active session)
        DocumentState state = operationService.loadOrInitState(fileId);
        String content = state.getContent();

        storageService.saveSnapshot(roomId, fileId, file.getName(), content);
        log.info("Manual snapshot taken for file {} by {}", fileId, principal.getUsername());

        return storageService.listSnapshots(roomId, fileId).stream()
                .max((a, b) -> a.getCreatedAt().compareTo(b.getCreatedAt()))
                .orElseThrow();
    }

    @Transactional
    public void restoreSnapshot(UUID roomId, UUID fileId, String objectKey, UserPrincipal principal) {
        assertMember(roomId, principal);
        String content = storageService.getSnapshotContent(roomId, fileId, objectKey);
        RoomFile file = fileRepository.findByIdAndRoomId(fileId, roomId)
                .orElseThrow(() -> new EntityNotFoundException("File not found"));
        long newRevision = file.getRevision() + 1;
        fileRepository.updateContentAndRevision(fileId, content, newRevision);
        log.info("Snapshot {} restored for file {} by {}", objectKey, fileId, principal.getUsername());
    }

    public void deleteSnapshot(UUID roomId, UUID fileId, String objectKey, UserPrincipal principal) {
        assertMember(roomId, principal);
        storageService.deleteSnapshot(roomId, fileId, objectKey);
    }

    /** Called by OperationPersistenceService every AUTO_SNAPSHOT_INTERVAL operations. */
    @Async("persistenceExecutor")
    public void autoSnapshot(UUID roomId, UUID fileId, String filename, String content) {
        try {
            storageService.saveSnapshot(roomId, fileId, filename, content);
            log.debug("Auto-snapshot taken for file {}", fileId);
        } catch (Exception e) {
            log.warn("Auto-snapshot failed for file {}: {}", fileId, e.getMessage());
        }
    }

    private void assertMember(UUID roomId, UserPrincipal principal) {
        if (!memberRepository.existsByRoomIdAndUserId(roomId, principal.getId())) {
            throw new AccessDeniedException("Not a member of room " + roomId);
        }
    }
}
