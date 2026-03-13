package com.pinterest.common.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Pin Data Transfer Object.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PinDTO {

    private Long id;

    @NotNull(message = "Please provide a valid user ID")
    private Long userId;

    @NotNull(message = "Please provide a valid board ID")
    private Long boardId;

    @NotBlank(message = "Please provide a valid title")
    @Size(max = 255, message = "Title cannot exceed 255 characters")
    private String title;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    private String imageUrl;

    private String videoUrl;

    private String sourceUrl;

    private String altText;

    private List<String> keywords;

    private String attribution;

    private Boolean isDraft;

    private Boolean isSponsored;

    private Boolean isPrivate;

    private Integer likesCount;

    private Integer savesCount;

    private Integer commentsCount;

    private Integer viewsCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    // Board info for display
    private String boardName;

    // User info for display
    private String userName;
    private String userProfileImageUrl;
}
