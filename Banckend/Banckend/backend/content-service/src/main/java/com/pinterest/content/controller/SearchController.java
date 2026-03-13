package com.pinterest.content.controller;

import com.pinterest.common.dto.ApiResponse;
import com.pinterest.common.dto.PageResponse;
import com.pinterest.common.dto.PinDTO;
import com.pinterest.common.dto.BoardDTO;
import com.pinterest.content.service.SearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/search")
@RequiredArgsConstructor
@Tag(name = "Search", description = "Search APIs for pins and boards")
public class SearchController {

    private final SearchService searchService;

    @GetMapping("/pins")
    @Operation(summary = "Search pins by query")
    public ResponseEntity<ApiResponse<PageResponse<PinDTO>>> searchPins(
            @RequestParam("q") String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "relevance") String sortBy) {
        PageResponse<PinDTO> pins = searchService.searchPins(query, page, size, sortBy);
        return ResponseEntity.ok(ApiResponse.success(pins));
    }

    @GetMapping("/boards")
    @Operation(summary = "Search boards by query")
    public ResponseEntity<ApiResponse<PageResponse<BoardDTO>>> searchBoards(
            @RequestParam("q") String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<BoardDTO> boards = searchService.searchBoards(query, page, size);
        return ResponseEntity.ok(ApiResponse.success(boards));
    }

    @GetMapping("/suggestions")
    @Operation(summary = "Get search suggestions")
    public ResponseEntity<ApiResponse<List<String>>> getSuggestions(
            @RequestParam("q") String query) {
        List<String> suggestions = searchService.getSuggestions(query);
        return ResponseEntity.ok(ApiResponse.success(suggestions));
    }

    @GetMapping("/pins/popular")
    @Operation(summary = "Get popular pins")
    public ResponseEntity<ApiResponse<PageResponse<PinDTO>>> getPopularPins(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<PinDTO> pins = searchService.getPopularPins(page, size);
        return ResponseEntity.ok(ApiResponse.success(pins));
    }

    @GetMapping("/pins/recent")
    @Operation(summary = "Get recent pins")
    public ResponseEntity<ApiResponse<PageResponse<PinDTO>>> getRecentPins(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<PinDTO> pins = searchService.getRecentPins(page, size);
        return ResponseEntity.ok(ApiResponse.success(pins));
    }
}
