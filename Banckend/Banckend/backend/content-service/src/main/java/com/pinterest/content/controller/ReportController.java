package com.pinterest.content.controller;

import com.pinterest.common.dto.ReportPinRequest;
import com.pinterest.common.dto.ReportPinResponse;
import com.pinterest.content.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pins")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/{pinId}/report")
    public ResponseEntity<ReportPinResponse> reportPin(
            @PathVariable Long pinId,
            @RequestHeader("X-USER-ID") Long userId,
            @RequestBody ReportPinRequest request
    ) {
        Long reportId = reportService.reportPin(pinId, userId, request);

        return ResponseEntity.ok(
                new ReportPinResponse(reportId, "Your report has been submitted for review.")
        );
    }
}