package com.pinterest.business.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CampaignDTO {

    private Long id;
    private Long businessProfileId;
    private String name;
    private String description;
    private String status;
    private String objective;
    private BigDecimal budget;
    private BigDecimal dailyBudget;
    private BigDecimal spentAmount;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String targetAudience;
    private String ctaText;
    private Long totalImpressions;
    private Long totalClicks;
    private Long totalConversions;
    private Double engagementRate;
    private Double clickThroughRate;
    private LocalDateTime createdAt;
}
