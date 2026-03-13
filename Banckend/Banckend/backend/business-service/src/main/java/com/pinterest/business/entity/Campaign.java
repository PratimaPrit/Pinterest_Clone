package com.pinterest.business.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "campaigns")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Campaign {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_profile_id", nullable = false)
    private BusinessProfile businessProfile;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private CampaignStatus status = CampaignStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    private CampaignObjective objective;

    @Column(precision = 10, scale = 2)
    private BigDecimal budget;

    @Column(name = "daily_budget", precision = 10, scale = 2)
    private BigDecimal dailyBudget;

    @Column(name = "spent_amount", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal spentAmount = BigDecimal.ZERO;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @Column(name = "target_audience")
    private String targetAudience;

    @Column(name = "cta_text")
    private String ctaText;

    @Column(name = "total_impressions")
    @Builder.Default
    private Long totalImpressions = 0L;

    @Column(name = "total_clicks")
    @Builder.Default
    private Long totalClicks = 0L;

    @Column(name = "total_saves")
    @Builder.Default
    private Long totalSaves = 0L;

    @Column(name = "total_conversions")
    @Builder.Default
    private Long totalConversions = 0L;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum CampaignStatus {
        DRAFT, PENDING_REVIEW, ACTIVE, PAUSED, COMPLETED, REJECTED
    }

    public enum CampaignObjective {
        BRAND_AWARENESS, TRAFFIC, CONVERSIONS, CATALOG_SALES, VIDEO_VIEWS
    }
}
