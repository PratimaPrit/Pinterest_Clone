package com.pinterest.collaboration.dto;

import com.pinterest.collaboration.entity.Invitation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for invitation response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvitationDTO {

    private Long id;
    private Long senderId;
    private String senderUsername;
    private String senderProfileImageUrl;
    private Long receiverId;
    private String receiverUsername;
    private Invitation.InvitationType type;
    private Long boardId;
    private String boardName;
    private String message;
    private Invitation.InvitationStatus status;
    private LocalDateTime createdAt;
}
