package com.pinterest.collaboration.service;

import com.pinterest.collaboration.entity.UserFollow;
import com.pinterest.collaboration.repository.UserFollowRepository;
import com.pinterest.common.dto.PageResponse;
import com.pinterest.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FollowService {

    private final UserFollowRepository userFollowRepository;

    @Transactional
    public void followUser(Long followerId, Long followingId) {
        if (followerId.equals(followingId)) {
            throw new IllegalArgumentException("Cannot follow yourself");
        }

        if (userFollowRepository.existsByFollowerIdAndFollowingId(followerId, followingId)) {
            throw new IllegalArgumentException("Already following this user");
        }

        UserFollow userFollow = UserFollow.builder()
                .followerId(followerId)
                .followingId(followingId)
                .build();
        userFollowRepository.save(userFollow);

        log.info("User {} followed user {}", followerId, followingId);
    }

    @Transactional
    public void unfollowUser(Long followerId, Long followingId) {
        UserFollow userFollow = userFollowRepository.findByFollowerIdAndFollowingId(followerId, followingId)
                .orElseThrow(() -> new IllegalArgumentException("Not following this user"));

        userFollowRepository.delete(userFollow);

        log.info("User {} unfollowed user {}", followerId, followingId);
    }

    public PageResponse<Long> getFollowers(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Long> followerIds = userFollowRepository.findFollowerIdsByUserId(userId, pageable);

        return PageResponse.of(followerIds.getContent(), page, size, followerIds.getTotalElements());
    }

    public PageResponse<Long> getFollowing(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Long> followingIds = userFollowRepository.findFollowingIdsByUserId(userId, pageable);

        return PageResponse.of(followingIds.getContent(), page, size, followingIds.getTotalElements());
    }

    public boolean isFollowing(Long followerId, Long followingId) {
        return userFollowRepository.existsByFollowerIdAndFollowingId(followerId, followingId);
    }

    public long getFollowersCount(Long userId) {
        return userFollowRepository.countFollowers(userId);
    }

    public long getFollowingCount(Long userId) {
        return userFollowRepository.countFollowing(userId);
    }
}
