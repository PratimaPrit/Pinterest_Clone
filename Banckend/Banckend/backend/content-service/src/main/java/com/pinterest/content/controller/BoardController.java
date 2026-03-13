package com.pinterest.content.controller;

import com.pinterest.common.dto.ApiResponse;
import com.pinterest.common.dto.BoardDTO;
import com.pinterest.common.dto.PageResponse;
import com.pinterest.content.dto.CreateBoardRequest;
import com.pinterest.content.service.BoardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/boards")
@RequiredArgsConstructor
@Tag(name = "Boards", description = "Board management APIs")
public class BoardController {

    private final BoardService boardService;

    @PostMapping
    @Operation(summary = "Create a new board")
    public ResponseEntity<ApiResponse<BoardDTO>> createBoard(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreateBoardRequest request) {
        BoardDTO board = boardService.createBoard(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Board created successfully", board));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get board by ID")
    public ResponseEntity<ApiResponse<BoardDTO>> getBoardById(@PathVariable Long id) {
        BoardDTO board = boardService.getBoardById(id);
        return ResponseEntity.ok(ApiResponse.success(board));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get boards by user ID")
    public ResponseEntity<ApiResponse<PageResponse<BoardDTO>>> getBoardsByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageResponse<BoardDTO> boards = boardService.getBoardsByUserId(userId, page, size);
        return ResponseEntity.ok(ApiResponse.success(boards));
    }

    @GetMapping("/user/{userId}/public")
    @Operation(summary = "Get public boards by user ID")
    public ResponseEntity<ApiResponse<List<BoardDTO>>> getPublicBoardsByUserId(@PathVariable Long userId) {
        List<BoardDTO> boards = boardService.getPublicBoardsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(boards));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a board")
    public ResponseEntity<ApiResponse<BoardDTO>> updateBoard(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CreateBoardRequest request) {
        BoardDTO board = boardService.updateBoard(id, userId, request);
        return ResponseEntity.ok(ApiResponse.success("Board updated successfully", board));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a board")
    public ResponseEntity<ApiResponse<Void>> deleteBoard(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long userId) {
        boardService.deleteBoard(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Board deleted successfully", null));
    }

    @PostMapping("/reorder")
    @Operation(summary = "Reorder boards")
    public ResponseEntity<ApiResponse<Void>> reorderBoards(
            @RequestHeader("X-User-Id") Long userId,
            @RequestBody List<Long> boardIds) {
        boardService.reorderBoards(userId, boardIds);
        return ResponseEntity.ok(ApiResponse.success("Boards reordered successfully", null));
    }
}


