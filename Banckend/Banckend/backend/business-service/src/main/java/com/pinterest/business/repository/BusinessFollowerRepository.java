package com.pinterest.business.repository;

import com.pinterest.business.entity.BusinessFollower;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BusinessFollowerRepository extends JpaRepository<BusinessFollower, Long> {

    boolean existsByBusinessProfileIdAndFollowerUserId(Long businessProfileId, Long followerUserId);

    Optional<BusinessFollower> findByBusinessProfileIdAndFollowerUserId(Long businessProfileId, Long followerUserId);

    Page<BusinessFollower> findByBusinessProfileId(Long businessProfileId, Pageable pageable);

    long countByBusinessProfileId(Long businessProfileId);
}
