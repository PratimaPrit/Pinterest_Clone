package com.pinterest.collaboration.service;

import com.pinterest.collaboration.dto.UserBlockDTO;
import com.pinterest.collaboration.dto.UserReportDTO;
import com.pinterest.collaboration.dto.UserReportRequest;
import com.pinterest.collaboration.entity.UserBlock;
import com.pinterest.collaboration.entity.UserReport;
import com.pinterest.collaboration.repository.UserBlockRepository;
import com.pinterest.collaboration.repository.UserReportRepository;
import com.pinterest.common.dto.PageResponse;
import com.pinterest.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
public class BlockReportService {

    private final UserBlockRepository blockRepository;
    private final UserReportRepository reportRepository;

    // ==================== BLOCK FUNCTIONALITY ====================

    @Transactional
    public void blockUser(Long blockerId, Long blockedUserId) {
        if (blockerId.equals(blockedUserId)) {
            throw new IllegalArgumentException("Cannot block yourself");
        }

        if (blockRepository.existsByBlockerIdAndBlockedUserId(blockerId, blockedUserId)) {
            throw new IllegalArgumentException("User is already blocked");
        }

        UserBlock block = UserBlock.builder()
                .blockerId(blockerId)
                .blockedUserId(blockedUserId)
                .build();

        blockRepository.save(block);
        log.info("User {} blocked user {}", blockerId, blockedUserId);
    }

    @Transactional
    public void unblockUser(Long blockerId, Long blockedUserId) {
        UserBlock block = blockRepository.findByBlockerIdAndBlockedUserId(blockerId, blockedUserId)
                .orElseThrow(() -> new IllegalArgumentException("User is not blocked"));

        blockRepository.delete(block);
        log.info("User {} unblocked user {}", blockerId, blockedUserId);
    }

    public boolean isBlocked(Long blockerId, Long blockedUserId) {
        return blockRepository.existsByBlockerIdAndBlockedUserId(blockerId, blockedUserId);
    }

    /**
     * Check if either user has blocked the other (bidirectional check).
     */
    public boolean isBlockedEitherWay(Long userId1, Long userId2) {
        return blockRepository.existsByBlockerIdAndBlockedUserId(userId1, userId2) ||
               blockRepository.existsByBlockerIdAndBlockedUserId(userId2, userId1);
    }

    public PageResponse<UserBlockDTO> getBlockedUsers(Long blockerId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<UserBlock> blocks = blockRepository.findByBlockerId(blockerId, pageable);

        List<UserBlockDTO> dtos = blocks.getContent().stream()
                .map(this::mapToBlockDTO)
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, blocks.getTotalElements());
    }

    public long getBlockedUsersCount(Long blockerId) {
        return blockRepository.countByBlockerId(blockerId);
    }

    // ==================== REPORT FUNCTIONALITY ====================

    @Transactional
    public UserReportDTO reportUser(Long reporterId, Long reportedUserId, UserReportRequest request) {
        if (reporterId.equals(reportedUserId)) {
            throw new IllegalArgumentException("Cannot report yourself");
        }

        UserReport report = UserReport.builder()
                .reporterId(reporterId)
                .reportedUserId(reportedUserId)
                .reason(request.getReason())
                .description(request.getDescription())
                .build();

        UserReport saved = reportRepository.save(report);
        log.info("User {} reported user {} for {}", reporterId, reportedUserId, request.getReason());

        return mapToReportDTO(saved);
    }

    public PageResponse<UserReportDTO> getReportsByReporter(Long reporterId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<UserReport> reports = reportRepository.findByReporterId(reporterId, pageable);

        List<UserReportDTO> dtos = reports.getContent().stream()
                .map(this::mapToReportDTO)
                .collect(Collectors.toList());

        return PageResponse.of(dtos, page, size, reports.getTotalElements());
    }

    public long getPendingReportsCount(Long reportedUserId) {
        return reportRepository.countByReportedUserIdAndStatus(reportedUserId, UserReport.ReportStatus.PENDING);
    }

    private UserBlockDTO mapToBlockDTO(UserBlock block) {
        return UserBlockDTO.builder()
                .id(block.getId())
                .blockedUserId(block.getBlockedUserId())
                .createdAt(block.getCreatedAt())
                .build();
    }

    private UserReportDTO mapToReportDTO(UserReport report) {
        return UserReportDTO.builder()
                .id(report.getId())
                .reporterId(report.getReporterId())
                .reportedUserId(report.getReportedUserId())
                .reason(report.getReason())
                .description(report.getDescription())
                .status(report.getStatus())
                .createdAt(report.getCreatedAt())
                .build();
    }
}
