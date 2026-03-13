package com.pinterest.collaboration.controller;

import com.pinterest.collaboration.dto.AddCollaboratorRequest;
import com.pinterest.collaboration.dto.BoardCollaboratorDTO;
import com.pinterest.collaboration.entity.CollaboratorRole;
import com.pinterest.collaboration.service.BoardCollaborationService;
import com.pinterest.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/collaboration/boards")
@RequiredArgsConstructor
@Tag(name = "Board Collaboration", description = "Board collaboration management APIs")
public class BoardCollaborationController {

    private final BoardCollaborationService collaborationService;

    @PostMapping("/{boardId}/owner")
    @Operation(summary = "Add board owner (called when board is created)")
    public ResponseEntity<ApiResponse<BoardCollaboratorDTO>> addBoardOwner(
            @PathVariable Long boardId,
            @RequestHeader("X-User-Id") Long ownerId) {
        BoardCollaboratorDTO collaborator = collaborationService.addBoardOwner(boardId, ownerId);
        return ResponseEntity.ok(ApiResponse.success("Board owner added", collaborator));
    }

    @PostMapping("/{boardId}/collaborators")
    @Operation(summary = "Add a collaborator to a board")
    public ResponseEntity<ApiResponse<BoardCollaboratorDTO>> addCollaborator(
            @PathVariable Long boardId,
            @Valid @RequestBody AddCollaboratorRequest request,
            @RequestHeader("X-User-Id") Long requesterId) {
        BoardCollaboratorDTO collaborator = collaborationService.addCollaborator(boardId, request, requesterId);
        return ResponseEntity.ok(ApiResponse.success("Collaborator added", collaborator));
    }

    @DeleteMapping("/{boardId}/collaborators/{userId}")
    @Operation(summary = "Remove a collaborator from a board")
    public ResponseEntity<ApiResponse<Void>> removeCollaborator(
            @PathVariable Long boardId,
            @PathVariable Long userId,
            @RequestHeader("X-User-Id") Long requesterId) {
        collaborationService.removeCollaborator(boardId, userId, requesterId);
        return ResponseEntity.ok(ApiResponse.success("Collaborator removed", null));
    }

    @PutMapping("/{boardId}/collaborators/{userId}")
    @Operation(summary = "Update a collaborator's role")
    public ResponseEntity<ApiResponse<BoardCollaboratorDTO>> updateCollaboratorRole(
            @PathVariable Long boardId,
            @PathVariable Long userId,
            @RequestParam CollaboratorRole role,
            @RequestHeader("X-User-Id") Long requesterId) {
        BoardCollaboratorDTO collaborator = collaborationService.updateCollaboratorRole(boardId, userId, role, requesterId);
        return ResponseEntity.ok(ApiResponse.success("Collaborator role updated", collaborator));
    }

    @GetMapping("/{boardId}/collaborators")
    @Operation(summary = "Get all collaborators of a board")
    public ResponseEntity<ApiResponse<List<BoardCollaboratorDTO>>> getCollaborators(
            @PathVariable Long boardId) {
        List<BoardCollaboratorDTO> collaborators = collaborationService.getCollaborators(boardId);
        return ResponseEntity.ok(ApiResponse.success(collaborators));
    }

    @GetMapping("/{boardId}/access")
    @Operation(summary = "Check if current user has access to board")
    public ResponseEntity<ApiResponse<Boolean>> checkAccess(
            @PathVariable Long boardId,
            @RequestHeader("X-User-Id") Long userId) {
        boolean hasAccess = collaborationService.isCollaborator(boardId, userId);
        return ResponseEntity.ok(ApiResponse.success(hasAccess));
    }

    @GetMapping("/{boardId}/can-edit")
    @Operation(summary = "Check if current user can edit board")
    public ResponseEntity<ApiResponse<Boolean>> checkCanEdit(
            @PathVariable Long boardId,
            @RequestHeader("X-User-Id") Long userId) {
        boolean canEdit = collaborationService.canEdit(boardId, userId);
        return ResponseEntity.ok(ApiResponse.success(canEdit));
    }

    @GetMapping("/{boardId}/role")
    @Operation(summary = "Get current user's role on board")
    public ResponseEntity<ApiResponse<CollaboratorRole>> getRole(
            @PathVariable Long boardId,
            @RequestHeader("X-User-Id") Long userId) {
        CollaboratorRole role = collaborationService.getRole(boardId, userId);
        return ResponseEntity.ok(ApiResponse.success(role));
    }

    @GetMapping("/collaborating")
    @Operation(summary = "Get boards the user is collaborating on")
    public ResponseEntity<ApiResponse<List<Long>>> getCollaboratingBoards(
            @RequestHeader("X-User-Id") Long userId) {
        List<Long> boardIds = collaborationService.getCollaboratingBoardIds(userId);
        return ResponseEntity.ok(ApiResponse.success(boardIds));
    }

    @PostMapping("/invitations/{invitationId}/accept")
    @Operation(summary = "Accept a board collaboration invitation")
    public ResponseEntity<ApiResponse<BoardCollaboratorDTO>> acceptBoardInvitation(
            @PathVariable Long invitationId,
            @RequestHeader("X-User-Id") Long userId) {
        BoardCollaboratorDTO collaborator = collaborationService.acceptBoardInvitation(invitationId, userId);
        return ResponseEntity.ok(ApiResponse.success("Board invitation accepted", collaborator));
    }
}
