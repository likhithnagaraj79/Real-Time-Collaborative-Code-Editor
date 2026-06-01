package com.collabcode.service;

import com.collabcode.dto.*;
import com.collabcode.model.*;
import com.collabcode.repository.*;
import com.collabcode.security.UserPrincipal;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomFileRepository fileRepository;
    private final RoomMemberRepository memberRepository;
    private final UserRepository userRepository;

    public Page<RoomResponse> listPublicRooms(Pageable pageable) {
        return roomRepository.findByVisibility(RoomVisibility.PUBLIC, pageable)
                .map(this::toResponse);
    }

    public List<RoomResponse> listMyRooms(UserPrincipal principal) {
        return roomRepository.findRoomsByMemberId(principal.getId())
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public RoomResponse getRoom(UUID roomId, UserPrincipal principal) {
        Room room = findRoom(roomId);
        assertCanRead(room, principal);
        return toResponseWithFiles(room, principal);
    }

    @Transactional
    public RoomResponse createRoom(RoomRequest req, UserPrincipal principal) {
        User owner = userRepository.findById(principal.getId())
                .orElseThrow(() -> new EntityNotFoundException("User not found"));

        Room room = roomRepository.save(Room.builder()
                .name(req.getName())
                .description(req.getDescription())
                .visibility(req.getVisibility())
                .defaultLanguage(req.getDefaultLanguage())
                .owner(owner)
                .build());

        // Auto-add owner as OWNER member
        memberRepository.save(RoomMember.builder()
                .room(room).user(owner).role(MemberRole.OWNER).build());

        // Create a default main file
        fileRepository.save(RoomFile.builder()
                .name("main." + extensionFor(req.getDefaultLanguage()))
                .language(req.getDefaultLanguage())
                .room(room)
                .build());

        return toResponse(room);
    }

    @Transactional
    public RoomResponse updateRoom(UUID roomId, RoomRequest req, UserPrincipal principal) {
        Room room = findRoom(roomId);
        assertOwnerOrEditor(room, principal);
        room.setName(req.getName());
        room.setDescription(req.getDescription());
        room.setVisibility(req.getVisibility());
        return toResponse(roomRepository.save(room));
    }

    @Transactional
    public void deleteRoom(UUID roomId, UserPrincipal principal) {
        Room room = findRoom(roomId);
        assertOwner(room, principal);
        roomRepository.delete(room);
    }

    @Transactional
    public void joinRoom(UUID roomId, UserPrincipal principal) {
        Room room = findRoom(roomId);
        if (room.getVisibility() != RoomVisibility.PUBLIC) {
            throw new AccessDeniedException("Cannot join a private room without an invite");
        }
        if (!memberRepository.existsByRoomIdAndUserId(roomId, principal.getId())) {
            User user = userRepository.getReferenceById(principal.getId());
            memberRepository.save(RoomMember.builder()
                    .room(room).user(user).role(MemberRole.EDITOR).build());
        }
    }

    // --- Helpers ---

    private Room findRoom(UUID id) {
        return roomRepository.findByIdWithOwner(id)
                .orElseThrow(() -> new EntityNotFoundException("Room not found: " + id));
    }

    private void assertCanRead(Room room, UserPrincipal principal) {
        if (room.getVisibility() == RoomVisibility.PUBLIC) return;
        if (!memberRepository.existsByRoomIdAndUserId(room.getId(), principal.getId())) {
            throw new AccessDeniedException("Access denied to room " + room.getId());
        }
    }

    private void assertOwnerOrEditor(Room room, UserPrincipal principal) {
        boolean ok = memberRepository.existsByRoomIdAndUserIdAndRoleIn(
                room.getId(), principal.getId(), List.of(MemberRole.OWNER, MemberRole.EDITOR));
        if (!ok) throw new AccessDeniedException("You do not have edit access to this room");
    }

    private void assertOwner(Room room, UserPrincipal principal) {
        if (!room.getOwner().getId().equals(principal.getId())) {
            throw new AccessDeniedException("Only the room owner can delete it");
        }
    }

    private RoomResponse toResponse(Room room) {
        return RoomResponse.builder()
                .id(room.getId())
                .name(room.getName())
                .description(room.getDescription())
                .visibility(room.getVisibility())
                .defaultLanguage(room.getDefaultLanguage())
                .owner(toUserDto(room.getOwner()))
                .memberCount(memberRepository.countByRoomId(room.getId()))
                .createdAt(room.getCreatedAt())
                .build();
    }

    private RoomResponse toResponseWithFiles(Room room, UserPrincipal principal) {
        List<FileResponse> files = fileRepository.findByRoomId(room.getId())
                .stream().map(this::toFileResponse).collect(Collectors.toList());

        MemberRole role = memberRepository.findByRoomIdAndUserId(room.getId(), principal.getId())
                .map(RoomMember::getRole).orElse(null);

        return RoomResponse.builder()
                .id(room.getId())
                .name(room.getName())
                .description(room.getDescription())
                .visibility(room.getVisibility())
                .defaultLanguage(room.getDefaultLanguage())
                .owner(toUserDto(room.getOwner()))
                .currentUserRole(role)
                .files(files)
                .memberCount(memberRepository.countByRoomId(room.getId()))
                .createdAt(room.getCreatedAt())
                .build();
    }

    private FileResponse toFileResponse(RoomFile f) {
        return FileResponse.builder()
                .id(f.getId()).name(f.getName()).language(f.getLanguage())
                .content(f.getContent()).revision(f.getRevision())
                .roomId(f.getRoom().getId()).updatedAt(f.getUpdatedAt()).build();
    }

    private UserDto toUserDto(User u) {
        return UserDto.builder().id(u.getId()).username(u.getUsername())
                .name(u.getName()).email(u.getEmail()).avatarUrl(u.getAvatarUrl()).build();
    }

    private String extensionFor(String language) {
        return switch (language.toLowerCase()) {
            case "python"     -> "py";
            case "java"       -> "java";
            case "typescript" -> "ts";
            case "go"         -> "go";
            case "rust"       -> "rs";
            case "cpp", "c++" -> "cpp";
            case "c"          -> "c";
            default           -> "js";
        };
    }
}
