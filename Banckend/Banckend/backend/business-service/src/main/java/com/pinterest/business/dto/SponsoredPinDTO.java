package com.pinterest.business.dto;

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
public class SponsoredPinDTO {
    private Long id;
    private Long campaignId;
    private Long pinId;
    private String destinationUrl;
    private String status;
    private BigDecimal bidAmount;
    private Long impressions;
    private Long clicks;
    private Long saves;
    private BigDecimal totalSpent;
    private Double clickThroughRate;
    private LocalDateTime createdAt;
}
