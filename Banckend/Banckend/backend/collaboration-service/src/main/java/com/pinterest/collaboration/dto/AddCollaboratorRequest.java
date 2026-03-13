package com.pinterest.collaboration.dto;

import com.pinterest.collaboration.entity.CollaboratorRole;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for adding a collaborator to a board.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddCollaboratorRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @Builder.Default
    private CollaboratorRole role = CollaboratorRole.VIEWER;

    private String message;  // Optional invitation message
}
