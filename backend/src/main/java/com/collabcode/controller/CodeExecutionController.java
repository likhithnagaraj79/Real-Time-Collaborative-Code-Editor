package com.collabcode.controller;

import com.collabcode.dto.ApiResponse;
import com.collabcode.dto.ExecutionRequest;
import com.collabcode.dto.ExecutionResult;
import com.collabcode.model.MemberRole;
import com.collabcode.repository.RoomMemberRepository;
import com.collabcode.security.UserPrincipal;
import com.collabcode.service.CodeExecutionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rooms/{roomId}/files/{fileId}/execute")
@RequiredArgsConstructor
public class CodeExecutionController {

    private final CodeExecutionService executionService;
    private final RoomMemberRepository memberRepository;

    @PostMapping
    public ResponseEntity<ApiResponse<ExecutionResult>> execute(
            @PathVariable UUID roomId,
            @PathVariable UUID fileId,
            @Valid @RequestBody ExecutionRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {

        assertMember(roomId, principal);
        ExecutionResult result = executionService.execute(request);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/languages")
    public ResponseEntity<ApiResponse<List<String>>> supportedLanguages() {
        return ResponseEntity.ok(ApiResponse.ok(executionService.supportedLanguages()));
    }

    private void assertMember(UUID roomId, UserPrincipal principal) {
        if (!memberRepository.existsByRoomIdAndUserIdAndRoleIn(
                roomId, principal.getId(), List.of(MemberRole.OWNER, MemberRole.EDITOR))) {
            throw new AccessDeniedException("Only editors can execute code");
        }
    }
}
