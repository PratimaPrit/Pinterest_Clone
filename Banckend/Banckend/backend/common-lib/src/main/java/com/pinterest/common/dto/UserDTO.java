package com.pinterest.common.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * User Data Transfer Object.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private Long id;

    @NotBlank(message = "Please provide a valid username")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    @NotBlank(message = "Please provide a valid email")
    @Email(message = "Please provide a valid email format")
    private String email;

    @Size(max = 255, message = "Full name cannot exceed 255 characters")
    private String fullName;

    private String profileImageUrl;

    private String bio;

    private String location;

    private String website;

    private Boolean isBusinessAccount;

    private Integer followersCount;

    private Integer followingCount;

    private Integer pinsCount;

    private Integer boardsCount;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
