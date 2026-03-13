package com.pinterest.content.service;

import com.pinterest.common.dto.ReportPinRequest;
import com.pinterest.common.exception.ResourceNotFoundException;
import com.pinterest.content.entity.PinReport;
import com.pinterest.content.repository.PinReportRepository;
import com.pinterest.content.repository.PinRepository;

import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final PinReportRepository repo;

    public ReportService(PinReportRepository repo) {
        this.repo = repo;
    }

    public Long reportPin(Long pinId, Long reportingUserId, ReportPinRequest request) {
        PinReport report = new PinReport();
        report.setPinId(pinId);
        report.setReportingUserId(reportingUserId);
        report.setReason(request.getReason());
        report.setComments(request.getComments());

        PinReport saved = repo.save(report);
        return saved.getId();
    }
}

