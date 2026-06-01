package com.collabcode.model;

import com.collabcode.ot.OTOperationType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "operation_logs", indexes = {
        @Index(name = "idx_op_file_revision", columnList = "file_id, revision"),
        @Index(name = "idx_op_file_applied", columnList = "file_id, applied_at")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "file_id", nullable = false)
    private UUID fileId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OTOperationType type;

    @Column(nullable = false)
    private int position;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column
    private int length;

    @Column(nullable = false)
    private long revision;

    @Column(name = "client_id", nullable = false)
    private String clientId;

    @CreationTimestamp
    @Column(name = "applied_at", updatable = false)
    private Instant appliedAt;
}
