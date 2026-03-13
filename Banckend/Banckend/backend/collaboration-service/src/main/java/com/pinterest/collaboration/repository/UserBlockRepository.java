package com.pinterest.collaboration.repository;

import com.pinterest.collaboration.entity.UserBlock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserBlockRepository extends JpaRepository<UserBlock, Long> {

    Optional<UserBlock> findByBlockerIdAndBlockedUserId(Long blockerId, Long blockedUserId);

    boolean existsByBlockerIdAndBlockedUserId(Long blockerId, Long blockedUserId);

    Page<UserBlock> findByBlockerId(Long blockerId, Pageable pageable);

    void deleteByBlockerIdAndBlockedUserId(Long blockerId, Long blockedUserId);

    long countByBlockerId(Long blockerId);
}
