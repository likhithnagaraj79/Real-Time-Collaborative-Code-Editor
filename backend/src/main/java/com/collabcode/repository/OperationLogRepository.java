package com.collabcode.repository;

import com.collabcode.model.OperationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, UUID> {

    @Query("SELECT o FROM OperationLog o WHERE o.fileId = :fileId AND o.revision > :sinceRevision ORDER BY o.revision ASC")
    List<OperationLog> findByFileIdAndRevisionGreaterThan(@Param("fileId") UUID fileId,
                                                          @Param("sinceRevision") long sinceRevision);

    List<OperationLog> findTop100ByFileIdOrderByRevisionDesc(UUID fileId);
}
