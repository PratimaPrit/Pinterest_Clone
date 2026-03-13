package com.pinterest.business.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sponsored_pins")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SponsoredPin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private Campaign campaign;

    @Column(name = "pin_id", nullable = false)
    private Long pinId;

    @Column(name = "destination_url")
    private String destinationUrl;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private SponsoredPinStatus status = SponsoredPinStatus.PENDING_REVIEW;

    @Column(name = "bid_amount", precision = 10, scale = 2)
    private BigDecimal bidAmount;

    @Column(name = "impressions")
    @Builder.Default
    private Long impressions = 0L;

    @Column(name = "clicks")
    @Builder.Default
    private Long clicks = 0L;

    @Column(name = "saves")
    @Builder.Default
    private Long saves = 0L;

    @Column(name = "total_spent", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal totalSpent = BigDecimal.ZERO;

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

    public enum SponsoredPinStatus {
        PENDING_REVIEW, APPROVED, REJECTED, ACTIVE, PAUSED
    }

    public double getClickThroughRate() {
        if (impressions == null || impressions == 0) return 0.0;
        long clickCount = clicks != null ? clicks : 0L;
        return (double) clickCount / impressions * 100;
    }
}
