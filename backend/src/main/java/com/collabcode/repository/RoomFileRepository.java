package com.collabcode.repository;

import com.collabcode.model.RoomFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoomFileRepository extends JpaRepository<RoomFile, UUID> {

    List<RoomFile> findByRoomId(UUID roomId);

    Optional<RoomFile> findByIdAndRoomId(UUID id, UUID roomId);

    @Modifying
    @Transactional
    @Query("UPDATE RoomFile f SET f.content = :content, f.revision = :revision WHERE f.id = :fileId")
    void updateContentAndRevision(@Param("fileId") UUID fileId,
                                  @Param("content") String content,
                                  @Param("revision") long revision);
}
