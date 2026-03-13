package com.pinterest.collaboration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for blocked user response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserBlockDTO {

    private Long id;
    private Long blockedUserId;
    private String blockedUsername;
    private String blockedUserProfileImageUrl;
    private LocalDateTime createdAt;
}
