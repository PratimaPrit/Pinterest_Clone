package com.pinterest.collaboration.service;

import com.pinterest.collaboration.dto.AddCollaboratorRequest;
import com.pinterest.collaboration.dto.BoardCollaboratorDTO;
import com.pinterest.collaboration.entity.BoardCollaborator;
import com.pinterest.collaboration.entity.CollaboratorRole;
import com.pinterest.collaboration.entity.Invitation;
import com.pinterest.collaboration.repository.BoardCollaboratorRepository;
import com.pinterest.collaboration.repository.InvitationRepository;
import com.pinterest.common.exception.ResourceNotFoundException;
import com.pinterest.common.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BoardCollaborationService {

    private final BoardCollaboratorRepository collaboratorRepository;
    private final InvitationRepository invitationRepository;

    /**
     * Add board owner as the first collaborator when a board is created.
     */
    @Transactional
    public BoardCollaboratorDTO addBoardOwner(Long boardId, Long ownerId) {
        if (collaboratorRepository.existsByBoardIdAndUserId(boardId, ownerId)) {
            throw new IllegalArgumentException("User is already a collaborator on this board");
        }

        BoardCollaborator collaborator = BoardCollaborator.builder()
                .boardId(boardId)
                .userId(ownerId)
                .role(CollaboratorRole.OWNER)
                .addedById(ownerId)
                .build();

        BoardCollaborator saved = collaboratorRepository.save(collaborator);
        log.info("Board {} owner {} added as collaborator", boardId, ownerId);

        return mapToDTO(saved);
    }

    /**
     * Add a collaborator to a board (requires OWNER permission).
     */
    @Transactional
    public BoardCollaboratorDTO addCollaborator(Long boardId, AddCollaboratorRequest request, Long requesterId) {
        // Check if requester has edit permissions (Owner or Editor)
        if (!canEdit(boardId, requesterId)) {
            throw UnauthorizedException.accessDenied();
        }

        if (collaboratorRepository.existsByBoardIdAndUserId(boardId, request.getUserId())) {
            throw new IllegalArgumentException("User is already a collaborator on this board");
        }

        // Don't allow adding someone as OWNER
        CollaboratorRole role = request.getRole();
        if (role == CollaboratorRole.OWNER) {
            throw new IllegalArgumentException("Cannot add another owner. Use transfer ownership instead.");
        }

        BoardCollaborator collaborator = BoardCollaborator.builder()
                .boardId(boardId)
                .userId(request.getUserId())
                .role(role)
                .addedById(requesterId)
                .build();

        BoardCollaborator saved = collaboratorRepository.save(collaborator);
        log.info("Collaborator {} added to board {} by {}", request.getUserId(), boardId, requesterId);

        return mapToDTO(saved);
    }

    /**
     * Remove a collaborator from a board (requires OWNER permission or
     * self-removal).
     */
    @Transactional
    public void removeCollaborator(Long boardId, Long userId, Long requesterId) {
        BoardCollaborator collaborator = collaboratorRepository.findByBoardIdAndUserId(boardId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Collaborator", userId));

        // Can remove if owner OR removing yourself (except owner can't remove
        // themselves)
        boolean isOwner = isOwner(boardId, requesterId);
        boolean isSelfRemoval = userId.equals(requesterId);

        if (!isOwner && !isSelfRemoval) {
            throw UnauthorizedException.accessDenied();
        }

        if (collaborator.getRole() == CollaboratorRole.OWNER && isSelfRemoval) {
            throw new IllegalArgumentException("Owner cannot remove themselves. Transfer ownership first.");
        }

        collaboratorRepository.delete(collaborator);
        log.info("Collaborator {} removed from board {} by {}", userId, boardId, requesterId);
    }

    /**
     * Update a collaborator's role (requires OWNER permission).
     */
    @Transactional
    public BoardCollaboratorDTO updateCollaboratorRole(Long boardId, Long userId, CollaboratorRole newRole,
            Long requesterId) {
        if (!isOwner(boardId, requesterId)) {
            throw UnauthorizedException.accessDenied();
        }

        BoardCollaborator collaborator = collaboratorRepository.findByBoardIdAndUserId(boardId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Collaborator", userId));

        if (collaborator.getRole() == CollaboratorRole.OWNER) {
            throw new IllegalArgumentException("Cannot change owner's role. Use transfer ownership instead.");
        }

        if (newRole == CollaboratorRole.OWNER) {
            throw new IllegalArgumentException("Cannot promote to owner. Use transfer ownership instead.");
        }

        collaborator.setRole(newRole);
        BoardCollaborator saved = collaboratorRepository.save(collaborator);
        log.info("Collaborator {} role updated to {} on board {}", userId, newRole, boardId);

        return mapToDTO(saved);
    }

    /**
     * Get all collaborators of a board.
     */
    public List<BoardCollaboratorDTO> getCollaborators(Long boardId) {
        List<BoardCollaborator> collaborators = collaboratorRepository.findByBoardId(boardId);
        return collaborators.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get boards the user is collaborating on.
     */
    public List<Long> getCollaboratingBoardIds(Long userId) {
        return collaboratorRepository.findCollaboratingBoardIdsByUserId(userId);
    }

    /**
     * Check if user is a collaborator on the board.
     */
    public boolean isCollaborator(Long boardId, Long userId) {
        return collaboratorRepository.existsByBoardIdAndUserId(boardId, userId);
    }

    /**
     * Check if user is the owner of the board.
     */
    public boolean isOwner(Long boardId, Long userId) {
        return collaboratorRepository.findByBoardIdAndUserId(boardId, userId)
                .map(c -> c.getRole() == CollaboratorRole.OWNER)
                .orElse(false);
    }

    /**
     * Check if user can edit the board (OWNER or EDITOR role).
     */
    public boolean canEdit(Long boardId, Long userId) {
        return collaboratorRepository.findByBoardIdAndUserId(boardId, userId)
                .map(c -> c.getRole() == CollaboratorRole.OWNER || c.getRole() == CollaboratorRole.EDITOR)
                .orElse(false);
    }

    /**
     * Get user's role on a board.
     */
    public CollaboratorRole getRole(Long boardId, Long userId) {
        return collaboratorRepository.findByBoardIdAndUserId(boardId, userId)
                .map(BoardCollaborator::getRole)
                .orElse(null);
    }

    /**
     * Accept a board collaboration invitation.
     */
    @Transactional
    public BoardCollaboratorDTO acceptBoardInvitation(Long invitationId, Long userId) {
        Invitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation", invitationId));

        if (!invitation.getReceiverId().equals(userId)) {
            throw new IllegalArgumentException("Not authorized to accept this invitation");
        }

        if (invitation.getType() != Invitation.InvitationType.BOARD_COLLABORATION) {
            throw new IllegalArgumentException("Invalid invitation type");
        }

        if (invitation.getStatus() != Invitation.InvitationStatus.PENDING) {
            throw new IllegalArgumentException("Invitation is no longer pending");
        }

        // Add as collaborator with EDITOR role by default
        BoardCollaborator collaborator = BoardCollaborator.builder()
                .boardId(invitation.getBoardId())
                .userId(userId)
                .role(CollaboratorRole.EDITOR)
                .addedById(invitation.getSenderId())
                .build();

        BoardCollaborator saved = collaboratorRepository.save(collaborator);

        // Update invitation status
        invitation.setStatus(Invitation.InvitationStatus.ACCEPTED);
        invitationRepository.save(invitation);

        log.info("User {} accepted board collaboration invitation {} for board {}",
                userId, invitationId, invitation.getBoardId());

        return mapToDTO(saved);
    }

    private BoardCollaboratorDTO mapToDTO(BoardCollaborator collaborator) {
        return BoardCollaboratorDTO.builder()
                .id(collaborator.getId())
                .boardId(collaborator.getBoardId())
                .userId(collaborator.getUserId())
                .role(collaborator.getRole())
                .addedById(collaborator.getAddedById())
                .createdAt(collaborator.getCreatedAt())
                .build();
    }
}
