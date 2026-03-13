package com.pinterest.collaboration.service;

import com.pinterest.collaboration.dto.InvitationDTO;
import com.pinterest.collaboration.dto.SendInvitationRequest;
import com.pinterest.collaboration.entity.BoardCollaborator;
import com.pinterest.collaboration.entity.CollaboratorRole;
import com.pinterest.collaboration.entity.Invitation;
import com.pinterest.collaboration.repository.BoardCollaboratorRepository;
import com.pinterest.collaboration.repository.InvitationRepository;
import com.pinterest.common.dto.PageResponse;
import com.pinterest.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvitationService {

    private final InvitationRepository invitationRepository;
    private final FollowService followService;
    private final BoardCollaboratorRepository boardCollaboratorRepository;

    @Transactional
    public InvitationDTO sendInvitation(Long senderId, SendInvitationRequest request) {
        if (senderId.equals(request.getReceiverId())) {
            throw new IllegalArgumentException("Cannot send invitation to yourself");
        }

        // Validate board collaboration requires boardId
        if (request.getType() == Invitation.InvitationType.BOARD_COLLABORATION
                && request.getBoardId() == null) {
            throw new IllegalArgumentException("Board ID is required for board collaboration invitations");
        }

        // Check for existing pending invitation
        boolean existingInvitation;
        if (request.getType() == Invitation.InvitationType.BOARD_COLLABORATION) {
            // For board collaboration, check by sender, receiver, type, AND boardId
            existingInvitation = invitationRepository.existsBySenderIdAndReceiverIdAndTypeAndBoardIdAndStatus(
                    senderId, request.getReceiverId(), request.getType(), request.getBoardId(),
                    Invitation.InvitationStatus.PENDING);
        } else {
            // For other types (like CONNECTION), check without boardId
            existingInvitation = invitationRepository.existsBySenderIdAndReceiverIdAndTypeAndStatus(
                    senderId, request.getReceiverId(), request.getType(), Invitation.InvitationStatus.PENDING);
        }

        if (existingInvitation) {
            throw new IllegalArgumentException("Invitation already pending");
        }

        Invitation invitation = Invitation.builder()
                .senderId(senderId)
                .receiverId(request.getReceiverId())
                .type(request.getType())
                .boardId(request.getBoardId())
                .message(request.getMessage())
                .build();

        Invitation saved = invitationRepository.save(invitation);
        log.info("Invitation sent from {} to {} of type {}", senderId, request.getReceiverId(), request.getType());

        return mapToDTO(saved);
    }

    public PageResponse<InvitationDTO> getPendingInvitations(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Invitation> invitations = invitationRepository.findPendingInvitationsByReceiverId(userId, pageable);

        List<InvitationDTO> dtos = invitations.getContent().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, invitations.getTotalElements());
    }

    public PageResponse<InvitationDTO> getPendingInvitationsByType(Long userId, Invitation.InvitationType type,
            int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Invitation> invitations = invitationRepository.findPendingInvitationsByReceiverIdAndType(userId, type,
                pageable);

        List<InvitationDTO> dtos = invitations.getContent().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, invitations.getTotalElements());
    }

    public PageResponse<InvitationDTO> getSentInvitations(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Invitation> invitations = invitationRepository.findSentInvitationsByUserId(userId, pageable);

        List<InvitationDTO> dtos = invitations.getContent().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, invitations.getTotalElements());
    }

    public InvitationDTO getInvitationById(Long invitationId, Long userId) {
        Invitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation", invitationId));

        // Only sender or receiver can view the invitation
        if (!invitation.getSenderId().equals(userId) && !invitation.getReceiverId().equals(userId)) {
            throw new IllegalArgumentException("Not authorized to view this invitation");
        }

        return mapToDTO(invitation);
    }

    @Transactional
    public InvitationDTO acceptInvitation(Long invitationId, Long userId) {
        Invitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation", invitationId));

        if (!invitation.getReceiverId().equals(userId)) {
            throw new IllegalArgumentException("Not authorized to accept this invitation");
        }

        if (invitation.getStatus() != Invitation.InvitationStatus.PENDING) {
            throw new IllegalArgumentException("Invitation is no longer pending");
        }

        invitation.setStatus(Invitation.InvitationStatus.ACCEPTED);
        invitation.setRespondedAt(LocalDateTime.now());
        Invitation saved = invitationRepository.save(invitation);

        // If it's a connection invitation, create follow relationship
        if (invitation.getType() == Invitation.InvitationType.CONNECTION) {
            try {
                followService.followUser(invitation.getReceiverId(), invitation.getSenderId());
            } catch (Exception e) {
                log.warn("Could not create follow relationship: {}", e.getMessage());
            }
        }

        // If it's a board collaboration invitation, add as collaborator
        if (invitation.getType() == Invitation.InvitationType.BOARD_COLLABORATION) {
            try {
                if (invitation.getBoardId() != null) {
                    BoardCollaborator collaborator = BoardCollaborator.builder()
                            .boardId(invitation.getBoardId())
                            .userId(userId)
                            .addedById(invitation.getSenderId())
                            .role(CollaboratorRole.EDITOR)
                            .build();
                    boardCollaboratorRepository.save(collaborator);
                }
            } catch (Exception e) {
                log.warn("Could not create board collaborator relationship: {}", e.getMessage());
            }
        }

        log.info("Invitation {} accepted by user {}", invitationId, userId);
        return mapToDTO(saved);
    }

    @Transactional
    public InvitationDTO declineInvitation(Long invitationId, Long userId) {
        Invitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation", invitationId));

        if (!invitation.getReceiverId().equals(userId)) {
            throw new IllegalArgumentException("Not authorized to decline this invitation");
        }

        if (invitation.getStatus() != Invitation.InvitationStatus.PENDING) {
            throw new IllegalArgumentException("Invitation is no longer pending");
        }

        invitation.setStatus(Invitation.InvitationStatus.DECLINED);
        invitation.setRespondedAt(LocalDateTime.now());
        Invitation saved = invitationRepository.save(invitation);

        log.info("Invitation {} declined by user {}", invitationId, userId);
        return mapToDTO(saved);
    }

    @Transactional
    public InvitationDTO ignoreInvitation(Long invitationId, Long userId) {
        Invitation invitation = invitationRepository.findById(invitationId)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation", invitationId));

        if (!invitation.getReceiverId().equals(userId)) {
            throw new IllegalArgumentException("Not authorized to ignore this invitation");
        }

        if (invitation.getStatus() != Invitation.InvitationStatus.PENDING) {
            throw new IllegalArgumentException("Invitation is no longer pending");
        }

        invitation.setStatus(Invitation.InvitationStatus.IGNORED);
        invitation.setRespondedAt(LocalDateTime.now());
        Invitation saved = invitationRepository.save(invitation);

        log.info("Invitation {} ignored by user {}", invitationId, userId);
        return mapToDTO(saved);
    }

    private InvitationDTO mapToDTO(Invitation invitation) {
        return InvitationDTO.builder()
                .id(invitation.getId())
                .senderId(invitation.getSenderId())
                .receiverId(invitation.getReceiverId())
                .type(invitation.getType())
                .boardId(invitation.getBoardId())
                .message(invitation.getMessage())
                .status(invitation.getStatus())
                .createdAt(invitation.getCreatedAt())
                .build();
    }
}
