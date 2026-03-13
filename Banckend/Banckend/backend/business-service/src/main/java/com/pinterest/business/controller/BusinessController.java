package com.pinterest.business.controller;

import com.pinterest.common.dto.ApiResponse;
import com.pinterest.common.dto.BusinessProfileDTO;
import com.pinterest.common.dto.PageResponse;
import com.pinterest.business.dto.*;
import com.pinterest.business.entity.Campaign;
import com.pinterest.business.service.BusinessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/business")
@RequiredArgsConstructor
@Tag(name = "Business", description = "Business profile and campaign APIs")
public class BusinessController {

    private final BusinessService businessService;

   

    @PostMapping("/profile")
    @Operation(summary = "Create a business profile")
    public ResponseEntity<ApiResponse<BusinessProfileDTO>> createProfile(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreateBusinessProfileRequest request) {
        BusinessProfileDTO profile = businessService.createProfile(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Business profile created successfully", profile));
    }

    @GetMapping("/profile/{id}")
    @Operation(summary = "Get business profile by ID")
    public ResponseEntity<ApiResponse<BusinessProfileDTO>> getProfileById(@PathVariable Long id) {
        BusinessProfileDTO profile = businessService.getProfileById(id);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @GetMapping("/profile/user/{userId}")
    @Operation(summary = "Get business profile by user ID")
    public ResponseEntity<ApiResponse<BusinessProfileDTO>> getProfileByUserId(@PathVariable Long userId) {
        BusinessProfileDTO profile = businessService.getProfileByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(profile));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update business profile")
    public ResponseEntity<ApiResponse<BusinessProfileDTO>> updateProfile(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreateBusinessProfileRequest request) {
        BusinessProfileDTO profile = businessService.updateProfile(userId, request);
        return ResponseEntity.ok(ApiResponse.success("Profile updated successfully", profile));
    }

    @GetMapping("/search")
    @Operation(summary = "Search business profiles")
    public ResponseEntity<ApiResponse<PageResponse<BusinessProfileDTO>>> searchBusinesses(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<BusinessProfileDTO> results = businessService.searchBusinesses(query, page, size);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping("/all")
    @Operation(summary = "Get all business profiles")
    public ResponseEntity<ApiResponse<PageResponse<BusinessProfileDTO>>> getAllBusinesses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<BusinessProfileDTO> results = businessService.getAllBusinesses(page, size);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping("/verified")
    @Operation(summary = "Get verified business profiles only")
    public ResponseEntity<ApiResponse<PageResponse<BusinessProfileDTO>>> getVerifiedBusinesses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<BusinessProfileDTO> results = businessService.getVerifiedBusinesses(page, size);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping("/type/{businessType}")
    @Operation(summary = "Get businesses by type")
    public ResponseEntity<ApiResponse<PageResponse<BusinessProfileDTO>>> getBusinessesByType(
            @PathVariable String businessType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<BusinessProfileDTO> results = businessService.getBusinessesByType(businessType, page, size);
        return ResponseEntity.ok(ApiResponse.success(results));
    }

    @GetMapping("/{id}/is-following")
    @Operation(summary = "Check if user is following a business")
    public ResponseEntity<ApiResponse<Boolean>> isFollowing(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        boolean following = businessService.isFollowing(userId, id);
        return ResponseEntity.ok(ApiResponse.success(following));
    }

    @PostMapping("/{id}/follow")
    @Operation(summary = "Follow a business")
    public ResponseEntity<ApiResponse<Void>> followBusiness(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        businessService.followBusiness(userId, id);
        return ResponseEntity.ok(ApiResponse.success("Followed successfully", null));
    }

    @DeleteMapping("/{id}/follow")
    @Operation(summary = "Unfollow a business")
    public ResponseEntity<ApiResponse<Void>> unfollowBusiness(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        businessService.unfollowBusiness(userId, id);
        return ResponseEntity.ok(ApiResponse.success("Unfollowed successfully", null));
    }

    @GetMapping("/{id}/followers")
    @Operation(summary = "Get business followers")
    public ResponseEntity<ApiResponse<PageResponse<Long>>> getBusinessFollowers(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<Long> followers = businessService.getBusinessFollowers(id, page, size);
        return ResponseEntity.ok(ApiResponse.success(followers));
    }

    
    @PostMapping("/campaign")
    @Operation(summary = "Create a campaign")
    public ResponseEntity<ApiResponse<CampaignDTO>> createCampaign(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreateCampaignRequest request) {
        CampaignDTO campaign = businessService.createCampaign(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Campaign created successfully", campaign));
    }

    @GetMapping("/campaigns")
    @Operation(summary = "Get user's campaigns")
    public ResponseEntity<ApiResponse<PageResponse<CampaignDTO>>> getCampaigns(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<CampaignDTO> campaigns = businessService.getCampaigns(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(campaigns));
    }

    @GetMapping("/campaign/{id}")
    @Operation(summary = "Get campaign by ID")
    public ResponseEntity<ApiResponse<CampaignDTO>> getCampaignById(@PathVariable Long id) {
        CampaignDTO campaign = businessService.getCampaignById(id);
        return ResponseEntity.ok(ApiResponse.success(campaign));
    }

    @PutMapping("/campaign/{id}/status")
    @Operation(summary = "Update campaign status")
    public ResponseEntity<ApiResponse<CampaignDTO>> updateCampaignStatus(
            @PathVariable Long id,
            @RequestParam Campaign.CampaignStatus status) {
        CampaignDTO campaign = businessService.updateCampaignStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("Campaign status updated", campaign));
    }

    @GetMapping("/campaign/{id}/pins")
    @Operation(summary = "Get sponsored pins for a campaign")
    public ResponseEntity<ApiResponse<PageResponse<SponsoredPinDTO>>> getSponsoredPinsByCampaign(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<SponsoredPinDTO> pins = businessService.getSponsoredPinsByCampaign(id, page, size);
        return ResponseEntity.ok(ApiResponse.success(pins));
    }
}
