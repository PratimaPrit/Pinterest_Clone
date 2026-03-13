package com.pinterest.business.repository;

import com.pinterest.business.entity.BusinessProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BusinessProfileRepository extends JpaRepository<BusinessProfile, Long> {

    Optional<BusinessProfile> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    Page<BusinessProfile> findByBusinessNameContainingIgnoreCase(String name, Pageable pageable);

   
    Page<BusinessProfile> findAll(Pageable pageable);

    
    Page<BusinessProfile> findByIsVerifiedTrue(Pageable pageable);

  
    Page<BusinessProfile> findByBusinessType(String businessType, Pageable pageable);

   
    Page<BusinessProfile> findByBusinessNameContainingIgnoreCaseAndBusinessType(String name, String businessType,
            Pageable pageable);
}
