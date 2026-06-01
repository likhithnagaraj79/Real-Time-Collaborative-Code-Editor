package com.collabcode.repository;

import com.collabcode.model.MemberRole;
import com.collabcode.model.RoomMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoomMemberRepository extends JpaRepository<RoomMember, UUID> {

    Optional<RoomMember> findByRoomIdAndUserId(UUID roomId, UUID userId);

    boolean existsByRoomIdAndUserId(UUID roomId, UUID userId);

    List<RoomMember> findByRoomId(UUID roomId);

    @Query("SELECT m FROM RoomMember m JOIN FETCH m.user WHERE m.room.id = :roomId")
    List<RoomMember> findByRoomIdWithUser(@Param("roomId") UUID roomId);

    int countByRoomId(UUID roomId);

    boolean existsByRoomIdAndUserIdAndRoleIn(UUID roomId, UUID userId, List<MemberRole> roles);
}
