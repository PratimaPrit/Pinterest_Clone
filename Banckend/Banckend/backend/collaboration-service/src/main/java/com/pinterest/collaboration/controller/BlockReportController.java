package com.pinterest.collaboration.controller;

import com.pinterest.collaboration.dto.UserBlockDTO;
import com.pinterest.collaboration.dto.UserReportDTO;
import com.pinterest.collaboration.dto.UserReportRequest;
import com.pinterest.collaboration.service.BlockReportService;
import com.pinterest.common.dto.ApiResponse;
import com.pinterest.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/collaboration")
@RequiredArgsConstructor
@Tag(name = "Block & Report", description = "User blocking and reporting APIs")
public class BlockReportController {

    private final BlockReportService blockReportService;

    // ==================== BLOCK ENDPOINTS ====================

    @PostMapping("/users/{userId}/block")
    @Operation(summary = "Block a user")
    public ResponseEntity<ApiResponse<Void>> blockUser(
            @PathVariable Long userId,
            @RequestHeader("X-User-Id") Long currentUserId) {
        blockReportService.blockUser(currentUserId, userId);
        return ResponseEntity.ok(ApiResponse.success("User blocked", null));
    }

    @DeleteMapping("/users/{userId}/block")
    @Operation(summary = "Unblock a user")
    public ResponseEntity<ApiResponse<Void>> unblockUser(
            @PathVariable Long userId,
            @RequestHeader("X-User-Id") Long currentUserId) {
        blockReportService.unblockUser(currentUserId, userId);
        return ResponseEntity.ok(ApiResponse.success("User unblocked", null));
    }

    @GetMapping("/users/{userId}/is-blocked")
    @Operation(summary = "Check if a user is blocked")
    public ResponseEntity<ApiResponse<Boolean>> isBlocked(
            @PathVariable Long userId,
            @RequestHeader("X-User-Id") Long currentUserId) {
        boolean blocked = blockReportService.isBlocked(currentUserId, userId);
        return ResponseEntity.ok(ApiResponse.success(blocked));
    }

    @GetMapping("/blocked")
    @Operation(summary = "Get list of blocked users")
    public ResponseEntity<ApiResponse<PageResponse<UserBlockDTO>>> getBlockedUsers(
            @RequestHeader("X-User-Id") Long currentUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<UserBlockDTO> blockedUsers = blockReportService.getBlockedUsers(currentUserId, page, size);
        return ResponseEntity.ok(ApiResponse.success(blockedUsers));
    }

    // ==================== REPORT ENDPOINTS ====================

    @PostMapping("/users/{userId}/report")
    @Operation(summary = "Report a user")
    public ResponseEntity<ApiResponse<UserReportDTO>> reportUser(
            @PathVariable Long userId,
            @RequestHeader("X-User-Id") Long currentUserId,
            @Valid @RequestBody UserReportRequest request) {
        UserReportDTO report = blockReportService.reportUser(currentUserId, userId, request);
        return ResponseEntity.ok(ApiResponse.success("User reported", report));
    }

    @GetMapping("/reports")
    @Operation(summary = "Get reports made by current user")
    public ResponseEntity<ApiResponse<PageResponse<UserReportDTO>>> getMyReports(
            @RequestHeader("X-User-Id") Long currentUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<UserReportDTO> reports = blockReportService.getReportsByReporter(currentUserId, page, size);
        return ResponseEntity.ok(ApiResponse.success(reports));
    }
}
