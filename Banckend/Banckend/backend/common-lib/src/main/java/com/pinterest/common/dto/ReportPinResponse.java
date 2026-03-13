package com.pinterest.common.dto;

import java.util.UUID;

public class ReportPinResponse {

    private Long reportId;
    private String message;

    public ReportPinResponse(Long reportId, String message) {
        this.reportId = reportId;
        this.message = message;
    }

    public Long getReportId() {
        return reportId;
    }

    public String getMessage() {
        return message;
    }
}


