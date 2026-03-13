package com.pinterest.collaboration.controller;

import com.pinterest.collaboration.service.FollowService;
import com.pinterest.common.dto.ApiResponse;
import com.pinterest.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/collaboration")
@RequiredArgsConstructor
@Tag(name = "Follow", description = "User follow/unfollow APIs")
public class FollowController {

    private final FollowService followService;

    @PostMapping("/users/{userId}/follow")
    @Operation(summary = "Follow a user")
    public ResponseEntity<ApiResponse<Void>> followUser(
            @PathVariable Long userId,
            @RequestHeader("X-User-Id") Long currentUserId) {
        followService.followUser(currentUserId, userId);
        return ResponseEntity.ok(ApiResponse.success("Followed user successfully", null));
    }

    @DeleteMapping("/users/{userId}/follow")
    @Operation(summary = "Unfollow a user")
    public ResponseEntity<ApiResponse<Void>> unfollowUser(
            @PathVariable Long userId,
            @RequestHeader("X-User-Id") Long currentUserId) {
        followService.unfollowUser(currentUserId, userId);
        return ResponseEntity.ok(ApiResponse.success("Unfollowed user successfully", null));
    }

    @GetMapping("/users/{userId}/followers")
    @Operation(summary = "Get user's followers (returns user IDs)")
    public ResponseEntity<ApiResponse<PageResponse<Long>>> getFollowers(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<Long> followers = followService.getFollowers(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(followers));
    }

    @GetMapping("/users/{userId}/following")
    @Operation(summary = "Get users the user is following (returns user IDs)")
    public ResponseEntity<ApiResponse<PageResponse<Long>>> getFollowing(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<Long> following = followService.getFollowing(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(following));
    }

    @GetMapping("/users/{userId}/is-following/{targetId}")
    @Operation(summary = "Check if user is following another user")
    public ResponseEntity<ApiResponse<Boolean>> isFollowing(
            @PathVariable Long userId,
            @PathVariable Long targetId) {
        boolean following = followService.isFollowing(userId, targetId);
        return ResponseEntity.ok(ApiResponse.success(following));
    }

    @GetMapping("/users/{userId}/followers/count")
    @Operation(summary = "Get followers count")
    public ResponseEntity<ApiResponse<Long>> getFollowersCount(@PathVariable Long userId) {
        long count = followService.getFollowersCount(userId);
        return ResponseEntity.ok(ApiResponse.success(count));
    }

    @GetMapping("/users/{userId}/following/count")
    @Operation(summary = "Get following count")
    public ResponseEntity<ApiResponse<Long>> getFollowingCount(@PathVariable Long userId) {
        long count = followService.getFollowingCount(userId);
        return ResponseEntity.ok(ApiResponse.success(count));
    }
}
