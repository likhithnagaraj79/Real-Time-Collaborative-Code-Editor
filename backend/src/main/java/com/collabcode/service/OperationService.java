package com.collabcode.service;

import com.collabcode.dto.OperationMessage;
import com.collabcode.model.RoomFile;
import com.collabcode.ot.DocumentState;
import com.collabcode.ot.OTEngine;
import com.collabcode.ot.OTOperation;
import com.collabcode.repository.RoomFileRepository;
import com.collabcode.security.UserPrincipal;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OperationService {

    private static final String DOC_STATE_PREFIX = "doc:state:";
    private static final String DOC_OPS_PREFIX   = "doc:ops:";
    private static final int    OPS_HISTORY_CAP  = DocumentState.MAX_OPS;

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper redisObjectMapper;
    private final RoomFileRepository fileRepository;
    private final OperationPersistenceService persistenceService;
    private final RedisPublisherService publisher;

    /**
     * Core OT pipeline — runs synchronised per JVM to serialise concurrent ops on the same document.
     * Redis Pub/Sub handles cross-instance serialisation.
     *
     * 1. Load document state from Redis (falls back to PostgreSQL on cold start).
     * 2. Transform the incoming operation against all concurrent ops since client revision.
     * 3. Apply to get new document content.
     * 4. Write new state to Redis + append to op history.
     * 5. Enqueue async PostgreSQL write (separate bean → actual async via Spring AOP proxy).
     * 6. Publish to Redis Pub/Sub → RedisSubscriberService broadcasts to all WebSocket clients.
     */
    public synchronized OperationMessage applyOperation(UUID roomId,
                                                        OperationMessage incoming,
                                                        UserPrincipal principal) {
        UUID fileId = UUID.fromString(incoming.getFileId());
        DocumentState state = loadOrInitState(fileId);

        OTOperation op = toOTOperation(incoming);

        if (incoming.getRevision() < state.getRevision()) {
            List<OTOperation> concurrent = loadOpsSince(fileId, incoming.getRevision());
            op = OTEngine.transformAgainst(op, concurrent);
        }

        if (!op.isNoop()) {
            String newContent = OTEngine.apply(state.getContent(), op);
            long newRevision  = state.getRevision() + 1;

            state.setContent(newContent);
            state.setRevision(newRevision);
            saveState(fileId, state);
            appendOp(fileId, op);

            // Fire-and-forget DB write — goes through Spring proxy → actually async
            persistenceService.persistOperationAsync(roomId, fileId, newContent, op, newRevision, principal.getId());

            OperationMessage broadcast = buildBroadcast(op, newRevision, principal);
            publisher.publishOperation(fileId.toString(), broadcast);
            return broadcast;
        }

        return null;
    }

    public DocumentState loadOrInitState(UUID fileId) {
        String key = DOC_STATE_PREFIX + fileId;
        Object raw = redisTemplate.opsForValue().get(key);
        if (raw != null) {
            return toDocumentState(raw);
        }
        RoomFile file = fileRepository.findById(fileId)
                .orElseThrow(() -> new IllegalArgumentException("File not found: " + fileId));
        DocumentState state = DocumentState.builder()
                .fileId(fileId.toString())
                .content(file.getContent())
                .revision(file.getRevision())
                .build();
        saveState(fileId, state);
        return state;
    }

    private void saveState(UUID fileId, DocumentState state) {
        redisTemplate.opsForValue().set(DOC_STATE_PREFIX + fileId, state, Duration.ofHours(24));
    }

    private void appendOp(UUID fileId, OTOperation op) {
        String key = DOC_OPS_PREFIX + fileId;
        try {
            redisTemplate.opsForList().rightPush(key, redisObjectMapper.writeValueAsString(op));
            redisTemplate.opsForList().trim(key, -OPS_HISTORY_CAP, -1);
            redisTemplate.expire(key, Duration.ofHours(24));
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize operation for Redis ops list", e);
        }
    }

    private List<OTOperation> loadOpsSince(UUID fileId, long sinceRevision) {
        String key = DOC_OPS_PREFIX + fileId;
        List<Object> raw = redisTemplate.opsForList().range(key, 0, -1);
        List<OTOperation> result = new ArrayList<>();
        if (raw == null) return result;
        for (Object item : raw) {
            try {
                OTOperation op = redisObjectMapper.readValue(item.toString(), OTOperation.class);
                if (op.getRevision() > sinceRevision) {
                    result.add(op);
                }
            } catch (Exception e) {
                log.warn("Failed to deserialize op from Redis history", e);
            }
        }
        return result;
    }

    private OTOperation toOTOperation(OperationMessage msg) {
        return OTOperation.builder()
                .fileId(msg.getFileId())
                .type(msg.getType())
                .position(msg.getPosition())
                .content(msg.getContent())
                .length(msg.getLength())
                .revision(msg.getRevision())
                .clientId(msg.getClientId())
                .noop(false)
                .build();
    }

    private OperationMessage buildBroadcast(OTOperation op, long newRevision, UserPrincipal principal) {
        return OperationMessage.builder()
                .fileId(op.getFileId())
                .type(op.getType())
                .position(op.getPosition())
                .content(op.getContent())
                .length(op.getLength())
                .revision(op.getRevision())
                .clientId(op.getClientId())
                .userId(principal.getId())
                .username(principal.getUsername())
                .serverRevision(newRevision)
                .build();
    }

    private DocumentState toDocumentState(Object raw) {
        try {
            return redisObjectMapper.convertValue(raw, DocumentState.class);
        } catch (Exception e) {
            log.error("Failed to convert Redis value to DocumentState", e);
            throw new IllegalStateException("Corrupt document state in Redis", e);
        }
    }
}
