package com.pinterest.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Board Data Transfer Object.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BoardDTO {

    private Long id;

    @NotNull(message = "Please provide a valid user ID")
    private Long userId;

    @NotBlank(message = "Please provide a valid board name")
    @Size(max = 255, message = "Board name cannot exceed 255 characters")
    private String name;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    private String coverImageUrl;

    private Boolean isPrivate;

    private Boolean isCollaborative;

    private Integer displayOrder;

    private Integer pinsCount;

    private Integer followersCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // User info for display
    private String userName;
    private String userProfileImageUrl;
}
