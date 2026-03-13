package com.pinterest.collaboration.dto;

import com.pinterest.collaboration.entity.CollaboratorRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for board collaborator response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardCollaboratorDTO {

    private Long id;
    private Long boardId;
    private Long userId;
    private String username;
    private String profileImageUrl;
    private CollaboratorRole role;
    private Long addedById;
    private LocalDateTime createdAt;
}
