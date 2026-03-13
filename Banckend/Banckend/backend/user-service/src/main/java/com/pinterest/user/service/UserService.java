package com.pinterest.user.service;

import com.pinterest.common.dto.UserDTO;
import com.pinterest.common.exception.ResourceNotFoundException;
import com.pinterest.user.entity.User;
import com.pinterest.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        return modelMapper.map(user, UserDTO.class);
    }

    public UserDTO getUserByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User", username));
        return modelMapper.map(user, UserDTO.class);
    }

    @Transactional
    public UserDTO updateUser(Long id, UserDTO userDTO) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        if (userDTO.getFullName() != null)
            user.setFullName(userDTO.getFullName());
        if (userDTO.getBio() != null)
            user.setBio(userDTO.getBio());
        if (userDTO.getLocation() != null)
            user.setLocation(userDTO.getLocation());
        if (userDTO.getWebsite() != null)
            user.setWebsite(userDTO.getWebsite());
        if (userDTO.getProfileImageUrl() != null)
            user.setProfileImageUrl(userDTO.getProfileImageUrl());

        User updatedUser = userRepository.save(user);
        return modelMapper.map(updatedUser, UserDTO.class);
    }

    /**
     * Update follower/following counts (called by collaboration-service via REST or
     * events).
     */
    @Transactional
    public void updateFollowCounts(Long userId, int followersDelta, int followingDelta) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (followersDelta != 0) {
            user.setFollowersCount(Math.max(0, user.getFollowersCount() + followersDelta));
        }
        if (followingDelta != 0) {
            user.setFollowingCount(Math.max(0, user.getFollowingCount() + followingDelta));
        }

        userRepository.save(user);
        log.info("Updated follow counts for user {}: followers={}, following={}",
                userId, followersDelta, followingDelta);
    }
}
