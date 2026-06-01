package com.collabcode.controller;

import com.collabcode.dto.ApiResponse;
import com.collabcode.dto.FileRequest;
import com.collabcode.dto.FileResponse;
import com.collabcode.security.UserPrincipal;
import com.collabcode.service.FileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rooms/{roomId}/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<FileResponse>>> listFiles(
            @PathVariable UUID roomId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(fileService.listFiles(roomId, principal)));
    }

    @GetMapping("/{fileId}")
    public ResponseEntity<ApiResponse<FileResponse>> getFile(
            @PathVariable UUID roomId,
            @PathVariable UUID fileId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(fileService.getFile(roomId, fileId, principal)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<FileResponse>> createFile(
            @PathVariable UUID roomId,
            @Valid @RequestBody FileRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(fileService.createFile(roomId, req, principal)));
    }

    @PatchMapping("/{fileId}")
    public ResponseEntity<ApiResponse<FileResponse>> renameFile(
            @PathVariable UUID roomId,
            @PathVariable UUID fileId,
            @Valid @RequestBody FileRequest req,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(fileService.renameFile(roomId, fileId, req, principal)));
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<ApiResponse<Void>> deleteFile(
            @PathVariable UUID roomId,
            @PathVariable UUID fileId,
            @AuthenticationPrincipal UserPrincipal principal) {
        fileService.deleteFile(roomId, fileId, principal);
        return ResponseEntity.ok(ApiResponse.ok("File deleted", null));
    }
}
