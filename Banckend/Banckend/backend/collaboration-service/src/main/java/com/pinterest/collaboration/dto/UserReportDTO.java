package com.pinterest.collaboration.dto;

import com.pinterest.collaboration.entity.UserReport;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for user report response.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserReportDTO {

    private Long id;
    private Long reporterId;
    private Long reportedUserId;
    private String reportedUsername;
    private UserReport.ReportReason reason;
    private String description;
    private UserReport.ReportStatus status;
    private LocalDateTime createdAt;
}
