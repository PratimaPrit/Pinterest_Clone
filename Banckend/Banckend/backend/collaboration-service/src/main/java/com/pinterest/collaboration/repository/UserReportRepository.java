package com.pinterest.collaboration.repository;

import com.pinterest.collaboration.entity.UserReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserReportRepository extends JpaRepository<UserReport, Long> {

    Page<UserReport> findByReporterId(Long reporterId, Pageable pageable);

    Page<UserReport> findByReportedUserId(Long reportedUserId, Pageable pageable);

    Page<UserReport> findByStatus(UserReport.ReportStatus status, Pageable pageable);

    boolean existsByReporterIdAndReportedUserId(Long reporterId, Long reportedUserId);

    long countByReportedUserIdAndStatus(Long reportedUserId, UserReport.ReportStatus status);
}
