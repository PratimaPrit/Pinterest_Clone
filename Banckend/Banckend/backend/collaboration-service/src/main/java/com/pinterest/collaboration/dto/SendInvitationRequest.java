package com.pinterest.collaboration.dto;

import com.pinterest.collaboration.entity.Invitation;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for sending an invitation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendInvitationRequest {

    @NotNull(message = "Receiver ID is required")
    private Long receiverId;

    @NotNull(message = "Invitation type is required")
    private Invitation.InvitationType type;

    private Long boardId;  // Required for BOARD_COLLABORATION type

    private String message;
}
