package com.pinterest.collaboration.repository;

import com.pinterest.collaboration.entity.UserFollow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserFollowRepository extends JpaRepository<UserFollow, Long> {

    Optional<UserFollow> findByFollowerIdAndFollowingId(Long followerId, Long followingId);

    boolean existsByFollowerIdAndFollowingId(Long followerId, Long followingId);

    @Query("SELECT uf.followingId FROM UserFollow uf WHERE uf.followerId = :userId")
    Page<Long> findFollowingIdsByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT uf.followerId FROM UserFollow uf WHERE uf.followingId = :userId")
    Page<Long> findFollowerIdsByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT COUNT(uf) FROM UserFollow uf WHERE uf.followerId = :userId")
    long countFollowing(@Param("userId") Long userId);

    @Query("SELECT COUNT(uf) FROM UserFollow uf WHERE uf.followingId = :userId")
    long countFollowers(@Param("userId") Long userId);

    void deleteByFollowerIdAndFollowingId(Long followerId, Long followingId);
}
