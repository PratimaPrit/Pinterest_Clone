package com.pinterest.content.service;

import com.pinterest.common.dto.BoardDTO;
import com.pinterest.common.dto.PageResponse;
import com.pinterest.common.dto.PinDTO;
import com.pinterest.content.entity.Board;
import com.pinterest.content.entity.Pin;
import com.pinterest.content.repository.BoardRepository;
import com.pinterest.content.repository.PinRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SearchService {

    private final PinRepository pinRepository;
    private final BoardRepository boardRepository;
    private final ModelMapper modelMapper;

    public PageResponse<PinDTO> searchPins(String query, int page, int size, String sortBy) {
        log.info("Searching pins with query: {}, page: {}, size: {}, sortBy: {}", query, page, size, sortBy);

        Sort sort = createSort(sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Pin> pins = pinRepository.searchPins(query, pageable);

        List<PinDTO> dtos = pins.getContent().stream()
                .map(this::mapToPinDTO)
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, pins.getTotalElements());
    }

    public PageResponse<BoardDTO> searchBoards(String query, int page, int size) {
        log.info("Searching boards with query: {}", query);

        Pageable pageable = PageRequest.of(page, size);
        Page<Board> boards = boardRepository.searchPublicBoards(query, pageable);

        List<BoardDTO> dtos = boards.getContent().stream()
                .map(b -> modelMapper.map(b, BoardDTO.class))
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, boards.getTotalElements());
    }

    public List<String> getSuggestions(String query) {
        log.info("Getting suggestions for query: {}", query);

        // Get suggestions from pin titles and board names
        List<String> suggestions = new ArrayList<>();

        Pageable pageable = PageRequest.of(0, 5);
        Page<Pin> pins = pinRepository.searchPins(query, pageable);
        pins.getContent().forEach(pin -> {
            if (pin.getTitle() != null && !suggestions.contains(pin.getTitle())) {
                suggestions.add(pin.getTitle());
            }
        });

        Page<Board> boards = boardRepository.searchPublicBoards(query, pageable);
        boards.getContent().forEach(board -> {
            if (board.getName() != null && !suggestions.contains(board.getName())) {
                suggestions.add(board.getName());
            }
        });

        return suggestions.stream().limit(10).collect(Collectors.toList());
    }

    public PageResponse<PinDTO> getPopularPins(int page, int size) {
        log.info("Getting popular pins");

        Pageable pageable = PageRequest.of(page, size);
        LocalDateTime fromDate = LocalDateTime.now().minusDays(30);
        Page<Pin> pins = pinRepository.findPopularPins(fromDate, pageable);

        List<PinDTO> dtos = pins.getContent().stream()
                .map(this::mapToPinDTO)
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, pins.getTotalElements());
    }

    public PageResponse<PinDTO> getRecentPins(int page, int size) {
        log.info("Getting recent pins");

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Pin> pins = pinRepository.findPublicPins(pageable);

        List<PinDTO> dtos = pins.getContent().stream()
                .map(this::mapToPinDTO)
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, pins.getTotalElements());
    }

    private Sort createSort(String sortBy) {
        if ("alphabetical".equalsIgnoreCase(sortBy)) {
            return Sort.by(Sort.Direction.ASC, "title");
        } else if ("oldest".equalsIgnoreCase(sortBy)) {
            return Sort.by(Sort.Direction.ASC, "createdAt");
        } else if ("popular".equalsIgnoreCase(sortBy)) {
            return Sort.by(Sort.Direction.DESC, "likesCount");
        }
        // Default: relevance/recency
        return Sort.by(Sort.Direction.DESC, "createdAt");
    }

    private PinDTO mapToPinDTO(Pin pin) {
        PinDTO dto = modelMapper.map(pin, PinDTO.class);
        if (pin.getBoard() != null) {
            dto.setBoardId(pin.getBoard().getId());
            dto.setBoardName(pin.getBoard().getName());
        }
        return dto;
    }
}
