package com.pinterest.business.controller;

import com.pinterest.common.dto.ApiResponse;
import com.pinterest.common.dto.PageResponse;
import com.pinterest.business.dto.SponsoredPinDTO;
import com.pinterest.business.service.BusinessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ads")
@RequiredArgsConstructor
@Tag(name = "Ads", description = "Advertising and sponsored content APIs")
public class AdsController {

    private final BusinessService businessService;

    @GetMapping("/sponsored-pins")
    @Operation(summary = "Get sponsored pins")
    public ResponseEntity<ApiResponse<PageResponse<SponsoredPinDTO>>> getSponsoredPins(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<SponsoredPinDTO> pins = businessService.getSponsoredPins(page, size);
        return ResponseEntity.ok(ApiResponse.success(pins));
    }

    @GetMapping("/targeted")
    @Operation(summary = "Get targeted sponsored pins")
    public ResponseEntity<ApiResponse<PageResponse<SponsoredPinDTO>>> getTargetedSponsoredPins(
            @RequestParam String audience,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<SponsoredPinDTO> pins = businessService.getTargetedSponsoredPins(audience, page, size);
        return ResponseEntity.ok(ApiResponse.success(pins));
    }

    @PostMapping("/{id}/interact")
    @Operation(summary = "Record ad interaction")
    public ResponseEntity<ApiResponse<Void>> recordInteraction(
            @PathVariable Long id,
            @RequestParam String type) {
        businessService.recordAdInteraction(id, type);
        return ResponseEntity.ok(ApiResponse.success("Interaction recorded", null));
    }
}
