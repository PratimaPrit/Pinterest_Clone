package com.pinterest.business.service;

import com.pinterest.common.dto.BusinessProfileDTO;
import com.pinterest.common.dto.PageResponse;
import com.pinterest.common.exception.DuplicateResourceException;
import com.pinterest.common.exception.ResourceNotFoundException;
import com.pinterest.business.dto.*;
import com.pinterest.business.entity.*;
import com.pinterest.business.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BusinessService {

    private final BusinessProfileRepository profileRepository;

    private final CampaignRepository campaignRepository;

    private final SponsoredPinRepository sponsoredPinRepository;

    private final BusinessFollowerRepository followerRepository;

    private final ModelMapper modelMapper;

    

    @Transactional
    public BusinessProfileDTO createProfile(Long userId, CreateBusinessProfileRequest request) {
        if (profileRepository.existsByUserId(userId)) {
            throw new DuplicateResourceException("Business profile already exists for this user");
        }

        BusinessProfile profile = BusinessProfile.builder()
                .userId(userId)
                .businessName(request.getBusinessName())
                .businessType(request.getBusinessType())
                .description(request.getDescription())
                .websiteUrl(request.getWebsiteUrl())
                .contactEmail(request.getContactEmail())
                .contactPhone(request.getContactPhone())
                .logoUrl(request.getLogoUrl())
                .coverImageUrl(request.getCoverImageUrl())
                .showcaseBoardIds(request.getShowcaseBoardIds())
                .build();

        BusinessProfile saved = profileRepository.save(profile);
        log.info("Business profile created: {} for user {}", saved.getId(), userId);

        return modelMapper.map(saved, BusinessProfileDTO.class);
    }

    public BusinessProfileDTO getProfileById(Long id) {
        BusinessProfile profile = profileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Business Profile", id));
        return modelMapper.map(profile, BusinessProfileDTO.class);
    }

    public BusinessProfileDTO getProfileByUserId(Long userId) {
        BusinessProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Business Profile for user", userId));
        return modelMapper.map(profile, BusinessProfileDTO.class);
    }

    @Transactional
    public BusinessProfileDTO updateProfile(Long userId, CreateBusinessProfileRequest request) {
        BusinessProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Business Profile for user", userId));

        if (request.getBusinessName() != null)
            profile.setBusinessName(request.getBusinessName());
        if (request.getBusinessType() != null)
            profile.setBusinessType(request.getBusinessType());
        if (request.getDescription() != null)
            profile.setDescription(request.getDescription());
        if (request.getWebsiteUrl() != null)
            profile.setWebsiteUrl(request.getWebsiteUrl());
        if (request.getContactEmail() != null)
            profile.setContactEmail(request.getContactEmail());
        if (request.getContactPhone() != null)
            profile.setContactPhone(request.getContactPhone());
        if (request.getLogoUrl() != null)
            profile.setLogoUrl(request.getLogoUrl());
        if (request.getCoverImageUrl() != null)
            profile.setCoverImageUrl(request.getCoverImageUrl());
        if (request.getShowcaseBoardIds() != null)
            profile.setShowcaseBoardIds(request.getShowcaseBoardIds());

        BusinessProfile updated = profileRepository.save(profile);
        return modelMapper.map(updated, BusinessProfileDTO.class);
    }

    public PageResponse<BusinessProfileDTO> searchBusinesses(String query, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BusinessProfile> profiles = profileRepository.findByBusinessNameContainingIgnoreCase(query, pageable);

        List<BusinessProfileDTO> dtos = profiles.getContent().stream()
                .map(p -> modelMapper.map(p, BusinessProfileDTO.class))
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, profiles.getTotalElements());
    }

    public PageResponse<BusinessProfileDTO> getAllBusinesses(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BusinessProfile> profiles = profileRepository.findAll(pageable);

        List<BusinessProfileDTO> dtos = profiles.getContent().stream()
                .map(p -> modelMapper.map(p, BusinessProfileDTO.class))
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, profiles.getTotalElements());
    }

    public PageResponse<BusinessProfileDTO> getVerifiedBusinesses(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BusinessProfile> profiles = profileRepository.findByIsVerifiedTrue(pageable);

        List<BusinessProfileDTO> dtos = profiles.getContent().stream()
                .map(p -> modelMapper.map(p, BusinessProfileDTO.class))
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, profiles.getTotalElements());
    }

    public PageResponse<BusinessProfileDTO> getBusinessesByType(String businessType, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BusinessProfile> profiles = profileRepository.findByBusinessType(businessType, pageable);

        List<BusinessProfileDTO> dtos = profiles.getContent().stream()
                .map(p -> modelMapper.map(p, BusinessProfileDTO.class))
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, profiles.getTotalElements());
    }

    public boolean isFollowing(Long userId, Long profileId) {
        return followerRepository.existsByBusinessProfileIdAndFollowerUserId(profileId, userId);
    }

    @Transactional
    public void followBusiness(Long userId, Long profileId) {
        if (followerRepository.existsByBusinessProfileIdAndFollowerUserId(profileId, userId)) {
            return;
        }

        BusinessProfile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Business Profile", profileId));

        BusinessFollower follower = BusinessFollower.builder()
                .businessProfile(profile)
                .followerUserId(userId)
                .build();

        followerRepository.save(follower);
    }

    @Transactional
    public void unfollowBusiness(Long userId, Long profileId) {
        BusinessFollower follower = followerRepository.findByBusinessProfileIdAndFollowerUserId(profileId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Follow relation", profileId));

        followerRepository.delete(follower);
    }

    public PageResponse<Long> getBusinessFollowers(Long profileId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<BusinessFollower> followers = followerRepository.findByBusinessProfileId(profileId, pageable);

        List<Long> followerIds = followers.getContent().stream()
                .map(BusinessFollower::getFollowerUserId)
                .collect(Collectors.toList());

        return PageResponse.of(followerIds, page, size, followers.getTotalElements());
    }



    @Transactional
    public CampaignDTO createCampaign(Long userId, CreateCampaignRequest request) {
        BusinessProfile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Business Profile for user", userId));

        Campaign campaign = Campaign.builder()
                .businessProfile(profile)
                .name(request.getName())
                .description(request.getDescription())
                .objective(request.getObjective())
                .budget(request.getBudget())
                .dailyBudget(request.getDailyBudget())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .targetAudience(request.getTargetAudience())
                .ctaText(request.getCtaText())
                .status(Campaign.CampaignStatus.ACTIVE)
                .build();

        Campaign saved = campaignRepository.save(campaign);
        log.info("Campaign created: {} for user {}", saved.getId(), userId);

        
        if (request.getSponsoredPinIds() != null && !request.getSponsoredPinIds().isEmpty()) {
            List<SponsoredPin> sponsoredPins = request.getSponsoredPinIds().stream()
                    .map(pinId -> SponsoredPin.builder()
                            .campaign(saved)
                            .pinId(pinId)
                            .destinationUrl(request.getDestinationUrl())
                            .status(SponsoredPin.SponsoredPinStatus.ACTIVE)
                            .build())
                    .collect(Collectors.toList());
            sponsoredPinRepository.saveAll(sponsoredPins);
        }

        return mapToCampaignDTO(saved);
    }

    public PageResponse<CampaignDTO> getCampaigns(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Campaign> campaigns = campaignRepository.findByUserId(userId, pageable);

        List<CampaignDTO> dtos = campaigns.getContent().stream()
                .map(this::mapToCampaignDTO)
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, campaigns.getTotalElements());
    }

    public CampaignDTO getCampaignById(Long id) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", id));
        return mapToCampaignDTO(campaign);
    }

    @Transactional
    public CampaignDTO updateCampaignStatus(Long id, Campaign.CampaignStatus status) {
        Campaign campaign = campaignRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", id));

        campaign.setStatus(status);
        Campaign updated = campaignRepository.save(campaign);
        return mapToCampaignDTO(updated);
    }

   

    public PageResponse<SponsoredPinDTO> getSponsoredPinsByCampaign(Long campaignId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<SponsoredPin> pins = sponsoredPinRepository.findByCampaignId(campaignId, pageable);

        List<SponsoredPinDTO> dtos = pins.getContent().stream()
                .map(this::mapToSponsoredPinDTO)
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, pins.getTotalElements());
    }

    public PageResponse<SponsoredPinDTO> getSponsoredPins(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<SponsoredPin> pins = sponsoredPinRepository.findByStatusOrderByBidAmountDesc(
                SponsoredPin.SponsoredPinStatus.ACTIVE, pageable);

        List<SponsoredPinDTO> dtos = pins.getContent().stream()
                .map(this::mapToSponsoredPinDTO)
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, pins.getTotalElements());
    }

    public PageResponse<SponsoredPinDTO> getTargetedSponsoredPins(String audience, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<SponsoredPin> pins = sponsoredPinRepository.findByStatusAndAudience(
                SponsoredPin.SponsoredPinStatus.ACTIVE, audience, pageable);

        List<SponsoredPinDTO> dtos = pins.getContent().stream()
                .map(this::mapToSponsoredPinDTO)
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, pins.getTotalElements());
    }

    @Transactional
    public void recordAdInteraction(Long pinId, String type) {
        SponsoredPin pin = sponsoredPinRepository.findById(pinId)
                .orElseThrow(() -> new ResourceNotFoundException("Sponsored Pin", pinId));

        if ("CLICK".equalsIgnoreCase(type)) {
            pin.setClicks(pin.getClicks() + 1);
            // In a real system, we would also update the spend
        } else if ("SAVE".equalsIgnoreCase(type)) {
            pin.setSaves(pin.getSaves() + 1);
        }

        sponsoredPinRepository.save(pin);
    }

    private CampaignDTO mapToCampaignDTO(Campaign campaign) {
        double ctr = campaign.getTotalImpressions() > 0
                ? (double) campaign.getTotalClicks() / campaign.getTotalImpressions() * 100
                : 0.0;

        double engagement = campaign.getTotalImpressions() > 0
                ? (double) (campaign.getTotalClicks() + campaign.getTotalSaves()) / campaign.getTotalImpressions() * 100
                : 0.0;

        return CampaignDTO.builder()
                .id(campaign.getId())
                .businessProfileId(campaign.getBusinessProfile().getId())
                .name(campaign.getName())
                .description(campaign.getDescription())
                .status(campaign.getStatus().name())
                .objective(campaign.getObjective() != null ? campaign.getObjective().name() : null)
                .budget(campaign.getBudget())
                .dailyBudget(campaign.getDailyBudget())
                .spentAmount(campaign.getSpentAmount())
                .startDate(campaign.getStartDate())
                .endDate(campaign.getEndDate())
                .targetAudience(campaign.getTargetAudience())
                .ctaText(campaign.getCtaText())
                .totalImpressions(campaign.getTotalImpressions())
                .totalClicks(campaign.getTotalClicks())
                .totalConversions(campaign.getTotalConversions())
                .clickThroughRate(ctr)
                .engagementRate(engagement)
                .createdAt(campaign.getCreatedAt())
                .build();
    }

    private SponsoredPinDTO mapToSponsoredPinDTO(SponsoredPin pin) {
        return SponsoredPinDTO.builder()
                .id(pin.getId())
                .campaignId(pin.getCampaign().getId())
                .pinId(pin.getPinId())
                .destinationUrl(pin.getDestinationUrl())
                .status(pin.getStatus().name())
                .bidAmount(pin.getBidAmount())
                .impressions(pin.getImpressions())
                .clicks(pin.getClicks())
                .saves(pin.getSaves())
                .totalSpent(pin.getTotalSpent())
                .clickThroughRate(pin.getClickThroughRate())
                .createdAt(pin.getCreatedAt())
                .build();
    }
}
