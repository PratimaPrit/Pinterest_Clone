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
 * Business Profile Data Transfer Object.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusinessProfileDTO {

    private Long id;

    @NotNull(message = "Please provide a valid user ID")
    private Long userId;

    @NotBlank(message = "Please provide a valid business name")
    @Size(max = 255, message = "Business name cannot exceed 255 characters")
    private String businessName;

    private String businessType;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    private String websiteUrl;

    private String contactEmail;

    private String contactPhone;

    private String logoUrl;

    private String coverImageUrl;

    private Boolean isVerified;

    private List<Long> showcaseBoardIds;

    private Integer totalViews;

    private Integer totalClicks;

    private Integer totalImpressions;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
