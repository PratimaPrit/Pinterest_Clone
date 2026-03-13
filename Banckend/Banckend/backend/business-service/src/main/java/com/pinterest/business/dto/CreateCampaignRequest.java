package com.pinterest.business.dto;

import com.pinterest.business.entity.Campaign;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCampaignRequest {

    @NotBlank(message = "Please provide a valid campaign name")
    private String name;

    private String description;

    @NotNull(message = "Please provide a valid objective")
    private Campaign.CampaignObjective objective;

    private BigDecimal budget;
    private BigDecimal dailyBudget;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String targetAudience;

    private String ctaText;
    private String destinationUrl;

    private java.util.List<Long> sponsoredPinIds;
}
