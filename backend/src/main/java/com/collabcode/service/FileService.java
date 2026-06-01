package com.collabcode.service;

import com.collabcode.dto.FileRequest;
import com.collabcode.dto.FileResponse;
import com.collabcode.model.Room;
import com.collabcode.model.RoomFile;
import com.collabcode.repository.RoomFileRepository;
import com.collabcode.repository.RoomMemberRepository;
import com.collabcode.repository.RoomRepository;
import com.collabcode.security.UserPrincipal;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FileService {

    private final RoomFileRepository fileRepository;
    private final RoomRepository roomRepository;
    private final RoomMemberRepository memberRepository;

    public List<FileResponse> listFiles(UUID roomId, UserPrincipal principal) {
        assertMember(roomId, principal);
        return fileRepository.findByRoomId(roomId).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    public FileResponse getFile(UUID roomId, UUID fileId, UserPrincipal principal) {
        assertMember(roomId, principal);
        RoomFile file = fileRepository.findByIdAndRoomId(fileId, roomId)
                .orElseThrow(() -> new EntityNotFoundException("File not found: " + fileId));
        return toResponse(file);
    }

    @Transactional
    public FileResponse createFile(UUID roomId, FileRequest req, UserPrincipal principal) {
        assertMember(roomId, principal);
        Room room = roomRepository.getReferenceById(roomId);
        RoomFile file = fileRepository.save(RoomFile.builder()
                .name(req.getName())
                .language(req.getLanguage())
                .content(req.getContent())
                .room(room)
                .build());
        return toResponse(file);
    }

    @Transactional
    public FileResponse renameFile(UUID roomId, UUID fileId, FileRequest req, UserPrincipal principal) {
        assertMember(roomId, principal);
        RoomFile file = fileRepository.findByIdAndRoomId(fileId, roomId)
                .orElseThrow(() -> new EntityNotFoundException("File not found"));
        file.setName(req.getName());
        file.setLanguage(req.getLanguage());
        return toResponse(fileRepository.save(file));
    }

    @Transactional
    public void deleteFile(UUID roomId, UUID fileId, UserPrincipal principal) {
        assertMember(roomId, principal);
        RoomFile file = fileRepository.findByIdAndRoomId(fileId, roomId)
                .orElseThrow(() -> new EntityNotFoundException("File not found"));
        fileRepository.delete(file);
    }

    private void assertMember(UUID roomId, UserPrincipal principal) {
        if (!memberRepository.existsByRoomIdAndUserId(roomId, principal.getId())) {
            throw new AccessDeniedException("Not a member of room " + roomId);
        }
    }

    private FileResponse toResponse(RoomFile f) {
        return FileResponse.builder()
                .id(f.getId()).name(f.getName()).language(f.getLanguage())
                .content(f.getContent()).revision(f.getRevision())
                .roomId(f.getRoom().getId()).updatedAt(f.getUpdatedAt()).build();
    }
}
