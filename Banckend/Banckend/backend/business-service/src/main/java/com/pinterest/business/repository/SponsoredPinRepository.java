package com.pinterest.business.repository;

import com.pinterest.business.entity.SponsoredPin;
import com.pinterest.business.entity.SponsoredPin.SponsoredPinStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SponsoredPinRepository extends JpaRepository<SponsoredPin, Long> {

    Page<SponsoredPin> findByCampaignId(Long campaignId, Pageable pageable);

    Page<SponsoredPin> findByStatusOrderByBidAmountDesc(SponsoredPinStatus status, Pageable pageable);

    List<SponsoredPin> findByStatus(SponsoredPinStatus status);

    @Query("SELECT sp FROM SponsoredPin sp JOIN sp.campaign c WHERE sp.status = :status AND c.targetAudience LIKE %:audience% ORDER BY sp.bidAmount DESC")
    Page<SponsoredPin> findByStatusAndAudience(@Param("status") SponsoredPinStatus status, @Param("audience") String audience, Pageable pageable);
}
