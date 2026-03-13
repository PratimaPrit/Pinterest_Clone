package com.pinterest.content.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pinterest.common.dto.BoardDTO;
import com.pinterest.common.dto.PageResponse;
import com.pinterest.common.exception.ResourceNotFoundException;
import com.pinterest.content.dto.CreateBoardRequest;
import com.pinterest.content.service.BoardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BoardController.class)
@DisplayName("Board Controller API Tests")
class BoardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private BoardService boardService;

    private BoardDTO testBoardDTO;
    private CreateBoardRequest createBoardRequest;
    private static final Long USER_ID = 1L;
    private static final Long BOARD_ID = 1L;

    @BeforeEach
    void setUp() {
        testBoardDTO = BoardDTO.builder()
                .id(BOARD_ID)
                .userId(USER_ID)
                .name("Test Board")
                .description("Test Description")
                .coverImageUrl("https://example.com/cover.jpg")
                .isPrivate(false)
                .isCollaborative(false)
                .displayOrder(0)
                .pinsCount(10)
                .followersCount(5)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .userName("testuser")
                .userProfileImageUrl("https://example.com/profile.jpg")
                .build();

        createBoardRequest = CreateBoardRequest.builder()
                .name("New Board")
                .description("New Description")
                .coverImageUrl("https://example.com/new-cover.jpg")
                .isPrivate(false)
                .isCollaborative(false)
                .build();
    }

    @Nested
    @DisplayName("POST /boards - Create Board")
    class CreateBoardTests {

        @Test
        @DisplayName("Should create board successfully with valid request")
        void createBoard_Success() throws Exception {
            // Given
            when(boardService.createBoard(eq(USER_ID), any(CreateBoardRequest.class)))
                    .thenReturn(testBoardDTO);

            // When
            ResultActions result = mockMvc.perform(post("/boards")
                    .header("X-User-Id", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(createBoardRequest)));

            // Then
            result.andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success", is(true)))
                    .andExpect(jsonPath("$.message", is("Board created successfully")))
                    .andExpect(jsonPath("$.data.id", is(BOARD_ID.intValue())))
                    .andExpect(jsonPath("$.data.name", is("Test Board")))
                    .andExpect(jsonPath("$.data.userId", is(USER_ID.intValue())));

            verify(boardService).createBoard(eq(USER_ID), any(CreateBoardRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when board name is blank")
        void createBoard_BlankName_ReturnsBadRequest() throws Exception {
            // Given
            CreateBoardRequest invalidRequest = CreateBoardRequest.builder()
                    .name("")
                    .description("Description")
                    .build();

            // When
            ResultActions result = mockMvc.perform(post("/boards")
                    .header("X-User-Id", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(invalidRequest)));

            // Then
            result.andExpect(status().isBadRequest());
            verify(boardService, never()).createBoard(anyLong(), any(CreateBoardRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when board name is null")
        void createBoard_NullName_ReturnsBadRequest() throws Exception {
            // Given
            CreateBoardRequest invalidRequest = CreateBoardRequest.builder()
                    .description("Description")
                    .build();

            // When
            ResultActions result = mockMvc.perform(post("/boards")
                    .header("X-User-Id", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(invalidRequest)));

            // Then
            result.andExpect(status().isBadRequest());
            verify(boardService, never()).createBoard(anyLong(), any(CreateBoardRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when board name exceeds max length")
        void createBoard_NameTooLong_ReturnsBadRequest() throws Exception {
            // Given
            String longName = "a".repeat(256);
            CreateBoardRequest invalidRequest = CreateBoardRequest.builder()
                    .name(longName)
                    .build();

            // When
            ResultActions result = mockMvc.perform(post("/boards")
                    .header("X-User-Id", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(invalidRequest)));

            // Then
            result.andExpect(status().isBadRequest());
            verify(boardService, never()).createBoard(anyLong(), any(CreateBoardRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when description exceeds max length")
        void createBoard_DescriptionTooLong_ReturnsBadRequest() throws Exception {
            // Given
            String longDescription = "a".repeat(1001);
            CreateBoardRequest invalidRequest = CreateBoardRequest.builder()
                    .name("Valid Name")
                    .description(longDescription)
                    .build();

            // When
            ResultActions result = mockMvc.perform(post("/boards")
                    .header("X-User-Id", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(invalidRequest)));

            // Then
            result.andExpect(status().isBadRequest());
            verify(boardService, never()).createBoard(anyLong(), any(CreateBoardRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when X-User-Id header is missing")
        void createBoard_MissingUserIdHeader_ReturnsBadRequest() throws Exception {
            // When
            ResultActions result = mockMvc.perform(post("/boards")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(createBoardRequest)));

            // Then
            result.andExpect(status().isBadRequest());
            verify(boardService, never()).createBoard(anyLong(), any(CreateBoardRequest.class));
        }

        @Test
        @DisplayName("Should return 400 when duplicate board name exists")
        void createBoard_DuplicateName_ReturnsBadRequest() throws Exception {
            // Given
            when(boardService.createBoard(eq(USER_ID), any(CreateBoardRequest.class)))
                    .thenThrow(new IllegalArgumentException("Board with this name already exists"));

            // When
            ResultActions result = mockMvc.perform(post("/boards")
                    .header("X-User-Id", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(createBoardRequest)));

            // Then
            result.andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("Should create private board successfully")
        void createBoard_PrivateBoard_Success() throws Exception {
            // Given
            CreateBoardRequest privateRequest = CreateBoardRequest.builder()
                    .name("Private Board")
                    .description("Private Description")
                    .isPrivate(true)
                    .build();

            BoardDTO privateBoardDTO = BoardDTO.builder()
                    .id(2L)
                    .userId(USER_ID)
                    .name("Private Board")
                    .isPrivate(true)
                    .build();

            when(boardService.createBoard(eq(USER_ID), any(CreateBoardRequest.class)))
                    .thenReturn(privateBoardDTO);

            // When
            ResultActions result = mockMvc.perform(post("/boards")
                    .header("X-User-Id", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(privateRequest)));

            // Then
            result.andExpect(status().isCreated())
                    .andExpect(jsonPath("$.success", is(true)))
                    .andExpect(jsonPath("$.data.isPrivate", is(true)));
        }
    }

    @Nested
    @DisplayName("GET /boards/{id} - Get Board By ID")
    class GetBoardByIdTests {

        @Test
        @DisplayName("Should return board successfully when exists")
        void getBoardById_Success() throws Exception {
            // Given
            when(boardService.getBoardById(BOARD_ID)).thenReturn(testBoardDTO);

            // When
            ResultActions result = mockMvc.perform(get("/boards/{id}", BOARD_ID)
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andExpect(status().isOk())
                    .andExpect(jsonPath("$.success", is(true)))
                    .andExpect(jsonPath("$.data.id", is(BOARD_ID.intValue())))
                    .andExpect(jsonPath("$.data.name", is("Test Board")))
                    .andExpect(jsonPath("$.data.description", is("Test Description")));

            verify(boardService).getBoardById(BOARD_ID);
        }

        @Test
        @DisplayName("Should return 404 when board not found")
        void getBoardById_NotFound() throws Exception {
            // Given
            Long nonExistentId = 999L;
            when(boardService.getBoardById(nonExistentId))
                    .thenThrow(new ResourceNotFoundException("Board", nonExistentId));

            // When
            ResultActions result = mockMvc.perform(get("/boards/{id}", nonExistentId)
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Should return 400 for invalid board ID format")
        void getBoardById_InvalidIdFormat() throws Exception {
            // When
            ResultActions result = mockMvc.perform(get("/boards/{id}", "invalid")
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("GET /boards/user/{userId} - Get Boards By User ID")
    class GetBoardsByUserIdTests {

        @Test
        @DisplayName("Should return paginated boards for user")
        void getBoardsByUserId_Success() throws Exception {
            // Given
            List<BoardDTO> boards = Arrays.asList(testBoardDTO);
            PageResponse<BoardDTO> pageResponse = PageResponse.of(boards, 0, 20, 1L);

            when(boardService.getBoardsByUserId(USER_ID, 0, 20)).thenReturn(pageResponse);

            // When
            ResultActions result = mockMvc.perform(get("/boards/user/{userId}", USER_ID)
                    .param("page", "0")
                    .param("size", "20")
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andExpect(status().isOk())
                    .andExpect(jsonPath("$.success", is(true)))
                    .andExpect(jsonPath("$.data.content", hasSize(1)))
                    .andExpect(jsonPath("$.data.content[0].id", is(BOARD_ID.intValue())));

            verify(boardService).getBoardsByUserId(USER_ID, 0, 20);
        }

        @Test
        @DisplayName("Should return empty list when user has no boards")
        void getBoardsByUserId_EmptyList() throws Exception {
            // Given
            PageResponse<BoardDTO> emptyPageResponse = PageResponse.of(
                    Collections.emptyList(), 0, 20, 0L);

            when(boardService.getBoardsByUserId(USER_ID, 0, 20)).thenReturn(emptyPageResponse);

            // When
            ResultActions result = mockMvc.perform(get("/boards/user/{userId}", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andExpect(status().isOk())
                    .andExpect(jsonPath("$.success", is(true)))
                    .andExpect(jsonPath("$.data.content", hasSize(0)));
        }

        @Test
        @DisplayName("Should use default pagination when not specified")
        void getBoardsByUserId_DefaultPagination() throws Exception {
            // Given
            PageResponse<BoardDTO> pageResponse = PageResponse.of(
                    Arrays.asList(testBoardDTO), 0, 20, 1L);

            when(boardService.getBoardsByUserId(USER_ID, 0, 20)).thenReturn(pageResponse);

            // When
            ResultActions result = mockMvc.perform(get("/boards/user/{userId}", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andExpect(status().isOk());
            verify(boardService).getBoardsByUserId(USER_ID, 0, 20);
        }

        @Test
        @DisplayName("Should return boards with custom pagination")
        void getBoardsByUserId_CustomPagination() throws Exception {
            // Given
            PageResponse<BoardDTO> pageResponse = PageResponse.of(
                    Arrays.asList(testBoardDTO), 2, 10, 25L);

            when(boardService.getBoardsByUserId(USER_ID, 2, 10)).thenReturn(pageResponse);

            // When
            ResultActions result = mockMvc.perform(get("/boards/user/{userId}", USER_ID)
                    .param("page", "2")
                    .param("size", "10")
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.page", is(2)))
                    .andExpect(jsonPath("$.data.size", is(10)));

            verify(boardService).getBoardsByUserId(USER_ID, 2, 10);
        }
    }

    @Nested
    @DisplayName("GET /boards/user/{userId}/public - Get Public Boards By User ID")
    class GetPublicBoardsByUserIdTests {

        @Test
        @DisplayName("Should return public boards for user")
        void getPublicBoardsByUserId_Success() throws Exception {
            // Given
            testBoardDTO.setIsPrivate(false);
            List<BoardDTO> publicBoards = Arrays.asList(testBoardDTO);

            when(boardService.getPublicBoardsByUserId(USER_ID)).thenReturn(publicBoards);

            // When
            ResultActions result = mockMvc.perform(get("/boards/user/{userId}/public", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andExpect(status().isOk())
                    .andExpect(jsonPath("$.success", is(true)))
                    .andExpect(jsonPath("$.data", hasSize(1)))
                    .andExpect(jsonPath("$.data[0].isPrivate", is(false)));

            verify(boardService).getPublicBoardsByUserId(USER_ID);
        }

        @Test
        @DisplayName("Should return empty list when user has no public boards")
        void getPublicBoardsByUserId_EmptyList() throws Exception {
            // Given
            when(boardService.getPublicBoardsByUserId(USER_ID))
                    .thenReturn(Collections.emptyList());

            // When
            ResultActions result = mockMvc.perform(get("/boards/user/{userId}/public", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andExpect(status().isOk())
                    .andExpect(jsonPath("$.success", is(true)))
                    .andExpect(jsonPath("$.data", hasSize(0)));
        }
    }

    @Nested
    @DisplayName("PUT /boards/{id} - Update Board")
    class UpdateBoardTests {

        @Test
        @DisplayName("Should update board successfully")
        void updateBoard_Success() throws Exception {
            // Given
            CreateBoardRequest updateRequest = CreateBoardRequest.builder()
                    .name("Updated Board Name")
                    .description("Updated Description")
                    .isPrivate(true)
                    .build();

            BoardDTO updatedBoard = BoardDTO.builder()
                    .id(BOARD_ID)
                    .userId(USER_ID)
                    .name("Updated Board Name")
                    .description("Updated Description")
                    .isPrivate(true)
                    .build();

            when(boardService.updateBoard(eq(BOARD_ID), eq(USER_ID), any(CreateBoardRequest.class)))
                    .thenReturn(updatedBoard);

            // When
            ResultActions result = mockMvc.perform(put("/boards/{id}", BOARD_ID)
                    .header("X-User-Id", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(updateRequest)));

            // Then
            result.andExpect(status().isOk())
                    .andExpect(jsonPath("$.success", is(true)))
                    .andExpect(jsonPath("$.message", is("Board updated successfully")))
                    .andExpect(jsonPath("$.data.name", is("Updated Board Name")))
                    .andExpect(jsonPath("$.data.isPrivate", is(true)));

            verify(boardService).updateBoard(eq(BOARD_ID), eq(USER_ID), any(CreateBoardRequest.class));
        }

        @Test
        @DisplayName("Should return 404 when updating non-existent board")
        void updateBoard_NotFound() throws Exception {
            // Given
            Long nonExistentId = 999L;
            when(boardService.updateBoard(eq(nonExistentId), eq(USER_ID), any(CreateBoardRequest.class)))
                    .thenThrow(new ResourceNotFoundException("Board", nonExistentId));

            // When
            ResultActions result = mockMvc.perform(put("/boards/{id}", nonExistentId)
                    .header("X-User-Id", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(createBoardRequest)));

            // Then
            result.andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Should return 400 when X-User-Id header is missing for update")
        void updateBoard_MissingUserIdHeader() throws Exception {
            // When
            ResultActions result = mockMvc.perform(put("/boards/{id}", BOARD_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(createBoardRequest)));

            // Then
            result.andExpect(status().isBadRequest());
            verify(boardService, never()).updateBoard(anyLong(), anyLong(), any(CreateBoardRequest.class));
        }

        @Test
        @DisplayName("Should return 400 for invalid update request")
        void updateBoard_InvalidRequest() throws Exception {
            // Given
            CreateBoardRequest invalidRequest = CreateBoardRequest.builder()
                    .name("")
                    .build();

            // When
            ResultActions result = mockMvc.perform(put("/boards/{id}", BOARD_ID)
                    .header("X-User-Id", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(invalidRequest)));

            // Then
            result.andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("DELETE /boards/{id} - Delete Board")
    class DeleteBoardTests {

        @Test
        @DisplayName("Should delete board successfully")
        void deleteBoard_Success() throws Exception {
            // Given
            doNothing().when(boardService).deleteBoard(BOARD_ID, USER_ID);

            // When
            ResultActions result = mockMvc.perform(delete("/boards/{id}", BOARD_ID)
                    .header("X-User-Id", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andExpect(status().isOk())
                    .andExpect(jsonPath("$.success", is(true)))
                    .andExpect(jsonPath("$.message", is("Board deleted successfully")));

            verify(boardService).deleteBoard(BOARD_ID, USER_ID);
        }

        @Test
        @DisplayName("Should return 404 when deleting non-existent board")
        void deleteBoard_NotFound() throws Exception {
            // Given
            Long nonExistentId = 999L;
            doThrow(new ResourceNotFoundException("Board", nonExistentId))
                    .when(boardService).deleteBoard(nonExistentId, USER_ID);

            // When
            ResultActions result = mockMvc.perform(delete("/boards/{id}", nonExistentId)
                    .header("X-User-Id", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Should return 400 when X-User-Id header is missing for delete")
        void deleteBoard_MissingUserIdHeader() throws Exception {
            // When
            ResultActions result = mockMvc.perform(delete("/boards/{id}", BOARD_ID)
                    .contentType(MediaType.APPLICATION_JSON));

            // Then
            result.andExpect(status().isBadRequest());
            verify(boardService, never()).deleteBoard(anyLong(), anyLong());
        }
    }

    @Nested
    @DisplayName("POST /boards/reorder - Reorder Boards")
    class ReorderBoardsTests {

        @Test
        @DisplayName("Should reorder boards successfully")
        void reorderBoards_Success() throws Exception {
            // Given
            List<Long> boardIds = Arrays.asList(3L, 1L, 2L);
            doNothing().when(boardService).reorderBoards(eq(USER_ID), anyList());

            // When
            ResultActions result = mockMvc.perform(post("/boards/reorder")
                    .header("X-User-Id", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(boardIds)));

            // Then
            result.andExpect(status().isOk())
                    .andExpect(jsonPath("$.success", is(true)))
                    .andExpect(jsonPath("$.message", is("Boards reordered successfully")));

            verify(boardService).reorderBoards(eq(USER_ID), anyList());
        }

        @Test
        @DisplayName("Should return 400 when X-User-Id header is missing for reorder")
        void reorderBoards_MissingUserIdHeader() throws Exception {
            // Given
            List<Long> boardIds = Arrays.asList(3L, 1L, 2L);

            // When
            ResultActions result = mockMvc.perform(post("/boards/reorder")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(boardIds)));

            // Then
            result.andExpect(status().isBadRequest());
            verify(boardService, never()).reorderBoards(anyLong(), anyList());
        }

        @Test
        @DisplayName("Should return 404 when reordering with non-existent board ID")
        void reorderBoards_BoardNotFound() throws Exception {
            // Given
            List<Long> boardIds = Arrays.asList(999L, 1L, 2L);
            doThrow(new ResourceNotFoundException("Board", 999L))
                    .when(boardService).reorderBoards(eq(USER_ID), anyList());

            // When
            ResultActions result = mockMvc.perform(post("/boards/reorder")
                    .header("X-User-Id", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(boardIds)));

            // Then
            result.andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("Should handle empty board list")
        void reorderBoards_EmptyList() throws Exception {
            // Given
            List<Long> emptyBoardIds = Collections.emptyList();
            doNothing().when(boardService).reorderBoards(eq(USER_ID), anyList());

            // When
            ResultActions result = mockMvc.perform(post("/boards/reorder")
                    .header("X-User-Id", USER_ID)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(emptyBoardIds)));

            // Then
            result.andExpect(status().isOk());
            verify(boardService).reorderBoards(eq(USER_ID), anyList());
        }
    }
}
