package com.pinterest.content.controller;

import com.pinterest.common.dto.ApiResponse;
import com.pinterest.common.dto.PageResponse;
import com.pinterest.common.dto.PinDTO;
import com.pinterest.content.dto.CreatePinRequest;
import com.pinterest.content.service.PinService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pins")
@RequiredArgsConstructor
@Tag(name = "Pins", description = "Pin management APIs")
public class PinController {

    private final PinService pinService;

    @PostMapping
    @Operation(summary = "Create a new pin")
    public ResponseEntity<ApiResponse<PinDTO>> createPin(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreatePinRequest request) {
        PinDTO pin = pinService.createPin(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Pin created successfully", pin));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get pin by ID")
    public ResponseEntity<ApiResponse<PinDTO>> getPinById(@PathVariable Long id) {
        PinDTO pin = pinService.getPinById(id);
        return ResponseEntity.ok(ApiResponse.success(pin));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get pins by user ID")
    public ResponseEntity<ApiResponse<PageResponse<PinDTO>>> getPinsByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "recency") String sortBy) {
        PageResponse<PinDTO> pins = pinService.getPinsByUserId(userId, page, size, sortBy);
        return ResponseEntity.ok(ApiResponse.success(pins));
    }

    @GetMapping("/board/{boardId}")
    @Operation(summary = "Get pins by board ID")
    public ResponseEntity<ApiResponse<PageResponse<PinDTO>>> getPinsByBoardId(
            @PathVariable Long boardId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "recency") String sortBy) {
        PageResponse<PinDTO> pins = pinService.getPinsByBoardId(boardId, page, size, sortBy);
        return ResponseEntity.ok(ApiResponse.success(pins));
    }

    @GetMapping("/drafts")
    @Operation(summary = "Get user's draft pins")
    public ResponseEntity<ApiResponse<List<PinDTO>>> getDraftPins(
            @RequestHeader("X-User-Id") Long userId) {
        List<PinDTO> drafts = pinService.getDraftPins(userId);
        return ResponseEntity.ok(ApiResponse.success(drafts));
    }

    @GetMapping("/feed")
    @Operation(summary = "Get public pin feed")
    public ResponseEntity<ApiResponse<PageResponse<PinDTO>>> getPublicFeed(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<PinDTO> pins = pinService.getPublicFeed(page, size);
        return ResponseEntity.ok(ApiResponse.success(pins));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a pin")
    public ResponseEntity<ApiResponse<PinDTO>> updatePin(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreatePinRequest request) {
        PinDTO pin = pinService.updatePin(id, userId, request);
        return ResponseEntity.ok(ApiResponse.success("Pin updated successfully", pin));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a pin")
    public ResponseEntity<ApiResponse<Void>> deletePin(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        pinService.deletePin(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Pin deleted successfully", null));
    }
}
