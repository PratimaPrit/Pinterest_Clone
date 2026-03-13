package com.pinterest.content.service;

import com.pinterest.common.dto.BoardDTO;
import com.pinterest.common.exception.ResourceNotFoundException;
import com.pinterest.content.dto.CreateBoardRequest;
import com.pinterest.content.entity.Board;
import com.pinterest.content.repository.BoardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BoardServiceTest {

    @Mock
    private BoardRepository boardRepository;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private BoardService boardService;

    private Board testBoard;
    private CreateBoardRequest createRequest;

    @BeforeEach
    void setUp() {
        testBoard = Board.builder()
                .id(1L)
                .userId(1L)
                .name("Test Board")
                .description("Test Description")
                .isPrivate(false)
                .pinsCount(0)
                .build();

        createRequest = CreateBoardRequest.builder()
                .name("New Board")
                .description("New Description")
                .isPrivate(false)
                .build();
    }

    @Test
    void createBoard_Success() {
       
        when(boardRepository.existsByUserIdAndName(anyLong(), anyString())).thenReturn(false);
        when(boardRepository.findMaxDisplayOrderByUserId(anyLong())).thenReturn(null);
        when(boardRepository.save(any(Board.class))).thenReturn(testBoard);
        when(modelMapper.map(any(Board.class), eq(BoardDTO.class))).thenReturn(new BoardDTO());

       
        BoardDTO result = boardService.createBoard(1L, createRequest);

       
        assertNotNull(result);
        verify(boardRepository).save(any(Board.class));
    }

    @Test
    void createBoard_DuplicateName_ThrowsException() {
        
        when(boardRepository.existsByUserIdAndName(anyLong(), anyString())).thenReturn(true);

        
        assertThrows(IllegalArgumentException.class, () -> boardService.createBoard(1L, createRequest));
    }

    @Test
    void getBoardById_Success() {
       
        when(boardRepository.findById(1L)).thenReturn(Optional.of(testBoard));
        when(modelMapper.map(testBoard, BoardDTO.class)).thenReturn(new BoardDTO());

        
        BoardDTO result = boardService.getBoardById(1L);

       
        assertNotNull(result);
    }

    @Test
    void getBoardById_NotFound_ThrowsException() {
        
        when(boardRepository.findById(999L)).thenReturn(Optional.empty());

        
        assertThrows(ResourceNotFoundException.class, () -> boardService.getBoardById(999L));
    }

    @Test
    void deleteBoard_Success() {
        
        when(boardRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(testBoard));

        
        boardService.deleteBoard(1L, 1L);

        
        verify(boardRepository).delete(testBoard);
    }
}
