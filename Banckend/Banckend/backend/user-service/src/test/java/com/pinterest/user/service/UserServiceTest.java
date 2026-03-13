package com.pinterest.user.service;

import com.pinterest.common.dto.PageResponse;
import com.pinterest.common.dto.UserDTO;
import com.pinterest.common.exception.ResourceNotFoundException;
import com.pinterest.user.entity.User;
import com.pinterest.user.entity.UserFollow;
import com.pinterest.user.repository.InvitationRepository;
import com.pinterest.user.repository.UserFollowRepository;
import com.pinterest.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    // @Mock
    // private UserRepository userRepository;

    // @Mock
    // private UserFollowRepository userFollowRepository;

    // @Mock
    // private InvitationRepository invitationRepository;

    // @Mock
    // private ModelMapper modelMapper;

    // @InjectMocks
    // private UserService userService;

    // private User testUser;
    // private User anotherUser;

    // @BeforeEach
    // void setUp() {
    //     testUser = User.builder()
    //             .id(1L)
    //             .username("testuser")
    //             .email("test@example.com")
    //             .followersCount(0)
    //             .followingCount(0)
    //             .build();

    //     anotherUser = User.builder()
    //             .id(2L)
    //             .username("anotheruser")
    //             .email("another@example.com")
    //             .followersCount(0)
    //             .followingCount(0)
    //             .build();
    // }

    // @Test
    // void getUserById_Success() {
    //     // Given
    //     when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
    //     when(modelMapper.map(testUser, UserDTO.class)).thenReturn(new UserDTO());

    //     // When
    //     UserDTO result = userService.getUserById(1L);

    //     // Then
    //     assertNotNull(result);
    //     verify(userRepository).findById(1L);
    // }

    // @Test
    // void getUserById_NotFound_ThrowsException() {
    //     // Given
    //     when(userRepository.findById(999L)).thenReturn(Optional.empty());

    //     // When/Then
    //     assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(999L));
    // }

    // @Test
    // void followUser_Success() {
    //     // Given
    //     when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
    //     when(userRepository.findById(2L)).thenReturn(Optional.of(anotherUser));
    //     when(userFollowRepository.existsByFollowerAndFollowing(testUser, anotherUser)).thenReturn(false);
    //     when(userFollowRepository.save(any(UserFollow.class))).thenReturn(new UserFollow());

    //     // When
    //     userService.followUser(1L, 2L);

    //     // Then
    //     verify(userFollowRepository).save(any(UserFollow.class));
    //     verify(userRepository, times(2)).save(any(User.class));
    // }

    // @Test
    // void followUser_AlreadyFollowing_ThrowsException() {
    //     // Given
    //     when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
    //     when(userRepository.findById(2L)).thenReturn(Optional.of(anotherUser));
    //     when(userFollowRepository.existsByFollowerAndFollowing(testUser, anotherUser)).thenReturn(true);

    //     // When/Then
    //     assertThrows(IllegalArgumentException.class, () -> userService.followUser(1L, 2L));
    // }

    // @Test
    // void followUser_Self_ThrowsException() {
    //     // When/Then
    //     assertThrows(IllegalArgumentException.class, () -> userService.followUser(1L, 1L));
    // }

    // @Test
    // void unfollowUser_Success() {
    //     // Given
    //     UserFollow follow = UserFollow.builder()
    //             .id(1L)
    //             .follower(testUser)
    //             .following(anotherUser)
    //             .build();

    //     when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
    //     when(userRepository.findById(2L)).thenReturn(Optional.of(anotherUser));
    //     when(userFollowRepository.findByFollowerAndFollowing(testUser, anotherUser)).thenReturn(Optional.of(follow));

    //     // When
    //     userService.unfollowUser(1L, 2L);

    //     // Then
    //     verify(userFollowRepository).delete(follow);
    // }

    // @Test
    // void getFollowers_Success() {
    //     // Given
    //     Page<User> followersPage = new PageImpl<>(List.of(anotherUser));
    //     when(userFollowRepository.findFollowersByUserId(eq(1L), any(Pageable.class))).thenReturn(followersPage);
    //     when(modelMapper.map(any(User.class), eq(UserDTO.class))).thenReturn(new UserDTO());

    //     // When
    //     PageResponse<UserDTO> result = userService.getFollowers(1L, 0, 10);

    //     // Then
    //     assertNotNull(result);
    //     assertEquals(1, result.getContent().size());
    // }
}
