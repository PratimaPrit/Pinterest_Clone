package com.pinterest.collaboration.dto;

import com.pinterest.collaboration.entity.UserReport;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for reporting a user.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserReportRequest {

    @NotNull(message = "Report reason is required")
    private UserReport.ReportReason reason;

    private String description;
}
