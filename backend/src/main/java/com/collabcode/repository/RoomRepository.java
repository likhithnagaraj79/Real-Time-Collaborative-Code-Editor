package com.collabcode.repository;

import com.collabcode.model.Room;
import com.collabcode.model.RoomVisibility;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoomRepository extends JpaRepository<Room, UUID> {

    Page<Room> findByVisibility(RoomVisibility visibility, Pageable pageable);

    @Query("SELECT r FROM Room r JOIN r.members m WHERE m.user.id = :userId")
    List<Room> findRoomsByMemberId(@Param("userId") UUID userId);

    @Query("SELECT r FROM Room r WHERE r.owner.id = :ownerId")
    List<Room> findByOwnerId(@Param("ownerId") UUID ownerId);

    @Query("SELECT r FROM Room r JOIN FETCH r.owner WHERE r.id = :id")
    Optional<Room> findByIdWithOwner(@Param("id") UUID id);
}
