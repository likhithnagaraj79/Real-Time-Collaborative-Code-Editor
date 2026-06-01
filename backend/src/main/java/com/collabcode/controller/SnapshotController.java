package com.collabcode.controller;

import com.collabcode.dto.ApiResponse;
import com.collabcode.dto.SnapshotDto;
import com.collabcode.security.UserPrincipal;
import com.collabcode.service.SnapshotService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rooms/{roomId}/files/{fileId}/snapshots")
@RequiredArgsConstructor
public class SnapshotController {

    private final SnapshotService snapshotService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<SnapshotDto>>> listSnapshots(
            @PathVariable UUID roomId,
            @PathVariable UUID fileId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                snapshotService.listSnapshots(roomId, fileId, principal)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SnapshotDto>> takeSnapshot(
            @PathVariable UUID roomId,
            @PathVariable UUID fileId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                snapshotService.takeSnapshot(roomId, fileId, principal)));
    }

    @PostMapping("/{objectKey}/restore")
    public ResponseEntity<ApiResponse<Void>> restoreSnapshot(
            @PathVariable UUID roomId,
            @PathVariable UUID fileId,
            @PathVariable String objectKey,
            @AuthenticationPrincipal UserPrincipal principal) {
        snapshotService.restoreSnapshot(roomId, fileId, objectKey, principal);
        return ResponseEntity.ok(ApiResponse.ok("Snapshot restored", null));
    }

    @DeleteMapping("/{objectKey}")
    public ResponseEntity<ApiResponse<Void>> deleteSnapshot(
            @PathVariable UUID roomId,
            @PathVariable UUID fileId,
            @PathVariable String objectKey,
            @AuthenticationPrincipal UserPrincipal principal) {
        snapshotService.deleteSnapshot(roomId, fileId, objectKey, principal);
        return ResponseEntity.ok(ApiResponse.ok("Snapshot deleted", null));
    }
}
