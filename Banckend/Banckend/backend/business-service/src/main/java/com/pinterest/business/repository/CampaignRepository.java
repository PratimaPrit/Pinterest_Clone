package com.pinterest.business.repository;

import com.pinterest.business.entity.Campaign;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CampaignRepository extends JpaRepository<Campaign, Long> {

    Page<Campaign> findByBusinessProfileId(Long profileId, Pageable pageable);

    List<Campaign> findByBusinessProfileIdAndStatus(Long profileId, Campaign.CampaignStatus status);

    @Query("SELECT c FROM Campaign c WHERE c.businessProfile.userId = :userId")
    Page<Campaign> findByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT c FROM Campaign c WHERE c.status = 'ACTIVE'")
    List<Campaign> findActiveCampaigns();
}
