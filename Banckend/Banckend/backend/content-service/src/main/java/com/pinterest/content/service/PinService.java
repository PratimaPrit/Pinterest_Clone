package com.pinterest.content.service;

import com.pinterest.common.dto.PageResponse;
import com.pinterest.common.dto.PinDTO;
import com.pinterest.common.exception.ResourceNotFoundException;
import com.pinterest.content.dto.CreatePinRequest;
import com.pinterest.content.entity.Board;
import com.pinterest.content.entity.Pin;
import com.pinterest.content.repository.BoardRepository;
import com.pinterest.content.repository.PinRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PinService {

    private final PinRepository pinRepository;
    private final BoardRepository boardRepository;
    private final ModelMapper modelMapper;

    @Transactional
    public PinDTO createPin(Long userId, CreatePinRequest request) {
        Board board = boardRepository.findById(request.getBoardId())
                .orElseThrow(() -> new ResourceNotFoundException("Board", request.getBoardId()));

        // Verify user owns the board or is a collaborator
        if (!board.getUserId().equals(userId) && !board.getIsCollaborative()) {
            throw new IllegalArgumentException("Cannot add pins to this board");
        }

        Pin pin = Pin.builder()
                .userId(userId)
                .board(board)
                .title(request.getTitle())
                .description(request.getDescription())
                .imageUrl(request.getImageUrl())
                .videoUrl(request.getVideoUrl())
                .sourceUrl(request.getSourceUrl())
                .altText(request.getAltText())
                .attribution(request.getAttribution())
                .isDraft(request.getIsDraft() != null ? request.getIsDraft() : false)
                .isPrivate(request.getIsPrivate() != null ? request.getIsPrivate() : false)
                .keywords(request.getKeywords())
                .build();

        Pin saved = pinRepository.save(pin);

        // Update board pin count if not a draft
        if (!saved.getIsDraft()) {
            board.setPinsCount(board.getPinsCount() + 1);
            boardRepository.save(board);
        }

        log.info("Pin created: {} by user {}", saved.getId(), userId);

        return mapToPinDTO(saved);
    }

    @CircuitBreaker(name = "contentService", fallbackMethod = "getPinByIdFallback")
    public PinDTO getPinById(Long id) {
        Pin pin = pinRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pin", id));

        // Increment view count
        pin.setViewsCount(pin.getViewsCount() + 1);
        pinRepository.save(pin);

        return mapToPinDTO(pin);
    }

    public PinDTO getPinByIdFallback(Long id, Throwable t) {
        log.error("Circuit breaker fallback for getPinById: {}", t.getMessage());
        throw new RuntimeException("Pin service is temporarily unavailable");
    }

    public PageResponse<PinDTO> getPinsByUserId(Long userId, int page, int size, String sortBy) {
        Pageable pageable = createPageable(page, size, sortBy);
        Page<Pin> pins = pinRepository.findByUserIdAndIsDraftFalse(userId, pageable);

        List<PinDTO> dtos = pins.getContent().stream()
                .map(this::mapToPinDTO)
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, pins.getTotalElements());
    }

    public PageResponse<PinDTO> getPinsByBoardId(Long boardId, int page, int size, String sortBy) {
        Pageable pageable = createPageable(page, size, sortBy);
        Page<Pin> pins = pinRepository.findByBoardIdAndIsDraftFalse(boardId, pageable);

        List<PinDTO> dtos = pins.getContent().stream()
                .map(this::mapToPinDTO)
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, pins.getTotalElements());
    }

    private Pageable createPageable(int page, int size, String sortBy) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt"); // Default: Recency

        if ("alphabetical".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.ASC, "title");
        } else if ("oldest".equalsIgnoreCase(sortBy)) {
            sort = Sort.by(Sort.Direction.ASC, "createdAt");
        }

        return PageRequest.of(page, size, sort);
    }

    public List<PinDTO> getDraftPins(Long userId) {
        List<Pin> drafts = pinRepository.findByUserIdAndIsDraftTrue(userId);
        return drafts.stream()
                .map(this::mapToPinDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public PinDTO updatePin(Long id, Long userId, CreatePinRequest request) {
        Pin pin = pinRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Pin", id));

        boolean wasDraft = pin.getIsDraft();

        if (request.getTitle() != null)
            pin.setTitle(request.getTitle());
        if (request.getDescription() != null)
            pin.setDescription(request.getDescription());
        if (request.getImageUrl() != null)
            pin.setImageUrl(request.getImageUrl());
        if (request.getVideoUrl() != null)
            pin.setVideoUrl(request.getVideoUrl());
        if (request.getSourceUrl() != null)
            pin.setSourceUrl(request.getSourceUrl());
        if (request.getAltText() != null)
            pin.setAltText(request.getAltText());
        if (request.getAttribution() != null)
            pin.setAttribution(request.getAttribution());
        if (request.getKeywords() != null)
            pin.setKeywords(request.getKeywords());
        if (request.getIsDraft() != null)
            pin.setIsDraft(request.getIsDraft());
        if (request.getIsPrivate() != null)
            pin.setIsPrivate(request.getIsPrivate());

        // Handle board change
        if (request.getBoardId() != null && !request.getBoardId().equals(pin.getBoard().getId())) {
            Board newBoard = boardRepository.findById(request.getBoardId())
                    .orElseThrow(() -> new ResourceNotFoundException("Board", request.getBoardId()));

            // Update old board count
            Board oldBoard = pin.getBoard();
            if (!wasDraft) {
                oldBoard.setPinsCount(Math.max(0, oldBoard.getPinsCount() - 1));
                boardRepository.save(oldBoard);
            }

            pin.setBoard(newBoard);

            // Update new board count
            if (!pin.getIsDraft()) {
                newBoard.setPinsCount(newBoard.getPinsCount() + 1);
                boardRepository.save(newBoard);
            }
        }

        // Handle draft -> published transition
        if (wasDraft && !pin.getIsDraft()) {
            Board board = pin.getBoard();
            board.setPinsCount(board.getPinsCount() + 1);
            boardRepository.save(board);
        }

        Pin updated = pinRepository.save(pin);
        log.info("Pin updated: {}", id);

        return mapToPinDTO(updated);
    }

    @Transactional
    public void deletePin(Long id, Long userId) {
        Pin pin = pinRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Pin", id));

        // Update board count
        if (!pin.getIsDraft()) {
            Board board = pin.getBoard();
            board.setPinsCount(Math.max(0, board.getPinsCount() - 1));
            boardRepository.save(board);
        }

        pinRepository.delete(pin);
        log.info("Pin deleted: {} by user {}", id, userId);
    }

    public PageResponse<PinDTO> getPublicFeed(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Pin> pins = pinRepository.findPublicPins(pageable);

        List<PinDTO> dtos = pins.getContent().stream()
                .map(this::mapToPinDTO)
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, pins.getTotalElements());
    }

    private PinDTO mapToPinDTO(Pin pin) {
        PinDTO dto = modelMapper.map(pin, PinDTO.class);
        dto.setBoardId(pin.getBoard().getId());
        dto.setBoardName(pin.getBoard().getName());
        return dto;
    }
}
