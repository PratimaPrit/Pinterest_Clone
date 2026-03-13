package com.pinterest.content.service;

import com.pinterest.common.dto.BoardDTO;
import com.pinterest.common.dto.PageResponse;
import com.pinterest.common.exception.ResourceNotFoundException;
import com.pinterest.common.exception.UnauthorizedException;
import com.pinterest.content.dto.CreateBoardRequest;
import com.pinterest.content.entity.Board;
import com.pinterest.content.repository.BoardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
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
public class BoardService {

    private final BoardRepository boardRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public BoardDTO createBoard(Long userId, CreateBoardRequest request) {
        if (boardRepository.existsByUserIdAndName(userId, request.getName())) {
            throw new IllegalArgumentException("Board with this name already exists");
        }

        Integer maxOrder = boardRepository.findMaxDisplayOrderByUserId(userId);
        int displayOrder = (maxOrder == null) ? 0 : maxOrder + 1;

        Board board = Board.builder()
                .userId(userId)
                .name(request.getName())
                .description(request.getDescription())
                .coverImageUrl(request.getCoverImageUrl())
                .isPrivate(request.getIsPrivate() != null ? request.getIsPrivate() : false)
                .isCollaborative(request.getIsCollaborative() != null ? request.getIsCollaborative() : false)
                .displayOrder(displayOrder)
                .build();

        Board saved = boardRepository.save(board);
        log.info("Board created: {} by user {}", saved.getId(), userId);

        return modelMapper.map(saved, BoardDTO.class);
    }

    public BoardDTO getBoardById(Long id) {
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Board", id));
        return modelMapper.map(board, BoardDTO.class);
    }

    public PageResponse<BoardDTO> getBoardsByUserId(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Board> boards = boardRepository.findByUserIdOrderByDisplayOrderAsc(userId, pageable);

        List<BoardDTO> dtos = boards.getContent().stream()
                .map(b -> modelMapper.map(b, BoardDTO.class))
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, boards.getTotalElements());
    }

    public List<BoardDTO> getPublicBoardsByUserId(Long userId) {
        List<Board> boards = boardRepository.findByUserIdAndIsPrivateFalseOrderByDisplayOrderAsc(userId);
        return boards.stream()
                .map(b -> modelMapper.map(b, BoardDTO.class))
                .collect(Collectors.toList());
    }

    @Transactional
    public BoardDTO updateBoard(Long id, Long userId, CreateBoardRequest request) {
        Board board = boardRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Board", id));

        if (request.getName() != null) board.setName(request.getName());
        if (request.getDescription() != null) board.setDescription(request.getDescription());
        if (request.getCoverImageUrl() != null) board.setCoverImageUrl(request.getCoverImageUrl());
        if (request.getIsPrivate() != null) board.setIsPrivate(request.getIsPrivate());
        if (request.getIsCollaborative() != null) board.setIsCollaborative(request.getIsCollaborative());

        Board updated = boardRepository.save(board);
        log.info("Board updated: {}", id);

        return modelMapper.map(updated, BoardDTO.class);
    }

    @Transactional
    public void deleteBoard(Long id, Long userId) {
        Board board = boardRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Board", id));

        boardRepository.delete(board);
        log.info("Board deleted: {} by user {}", id, userId);
    }

    @Transactional
    public void reorderBoards(Long userId, List<Long> boardIds) {
        for (int i = 0; i < boardIds.size(); i++) {
            final int index = i;
            Board board = boardRepository.findByIdAndUserId(boardIds.get(index), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Board", boardIds.get(index)));
            board.setDisplayOrder(index);
            boardRepository.save(board);
        }
        log.info("Boards reordered for user {}", userId);
    }

    public void checkBoardAccess(Long boardId, Long userId) {
        Board board = boardRepository.findById(boardId)
                .orElseThrow(() -> new ResourceNotFoundException("Board", boardId));

        if (board.getIsPrivate() && !board.getUserId().equals(userId)) {
            throw UnauthorizedException.accessDenied();
        }
    }
}
