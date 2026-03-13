package com.pinterest.collaboration.controller;

import com.pinterest.collaboration.dto.InvitationDTO;
import com.pinterest.collaboration.dto.SendInvitationRequest;
import com.pinterest.collaboration.entity.Invitation;
import com.pinterest.collaboration.service.InvitationService;
import com.pinterest.common.dto.ApiResponse;
import com.pinterest.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/collaboration/invitations")
@RequiredArgsConstructor
@Tag(name = "Invitations", description = "Invitation management APIs")
public class InvitationController {

    private final InvitationService invitationService;

    @PostMapping
    @Operation(summary = "Send an invitation")
    public ResponseEntity<ApiResponse<InvitationDTO>> sendInvitation(
            @RequestHeader("X-User-Id") Long senderId,
            @Valid @RequestBody SendInvitationRequest request) {
        InvitationDTO invitation = invitationService.sendInvitation(senderId, request);
        return ResponseEntity.ok(ApiResponse.success("Invitation sent", invitation));
    }

    @GetMapping
    @Operation(summary = "Get pending invitations for current user")
    public ResponseEntity<ApiResponse<PageResponse<InvitationDTO>>> getPendingInvitations(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<InvitationDTO> invitations = invitationService.getPendingInvitations(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(invitations));
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Get pending invitations by type")
    public ResponseEntity<ApiResponse<PageResponse<InvitationDTO>>> getPendingInvitationsByType(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Invitation.InvitationType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<InvitationDTO> invitations = invitationService.getPendingInvitationsByType(userId, type, page, size);
        return ResponseEntity.ok(ApiResponse.success(invitations));
    }

    @GetMapping("/sent")
    @Operation(summary = "Get sent invitations")
    public ResponseEntity<ApiResponse<PageResponse<InvitationDTO>>> getSentInvitations(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<InvitationDTO> invitations = invitationService.getSentInvitations(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(invitations));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get invitation by ID")
    public ResponseEntity<ApiResponse<InvitationDTO>> getInvitationById(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        InvitationDTO invitation = invitationService.getInvitationById(id, userId);
        return ResponseEntity.ok(ApiResponse.success(invitation));
    }

    @PostMapping("/{id}/accept")
    @Operation(summary = "Accept an invitation")
    public ResponseEntity<ApiResponse<InvitationDTO>> acceptInvitation(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        InvitationDTO invitation = invitationService.acceptInvitation(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Invitation accepted", invitation));
    }

    @PostMapping("/{id}/decline")
    @Operation(summary = "Decline an invitation")
    public ResponseEntity<ApiResponse<InvitationDTO>> declineInvitation(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        InvitationDTO invitation = invitationService.declineInvitation(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Invitation declined", invitation));
    }

    @PostMapping("/{id}/ignore")
    @Operation(summary = "Ignore an invitation (no notification to sender)")
    public ResponseEntity<ApiResponse<InvitationDTO>> ignoreInvitation(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        InvitationDTO invitation = invitationService.ignoreInvitation(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Invitation ignored", invitation));
    }
}
