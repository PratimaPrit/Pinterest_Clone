package com.pinterest.content.entity;

import com.pinterest.common.dto.ReportReason;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;


@Data
@NoArgsConstructor
@Getter
@Setter
@AllArgsConstructor
@Entity
@Table(name = "pin_reports")
public class PinReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reporting_user_id", nullable = false)
    private Long reportingUserId;

    @Column(name = "pin_id", nullable = false)
    private Long pinId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportReason reason;

    @Column(length = 300)
    private String comments;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

//    public long getId() { return id; }
//
//    public Long getReportingUserId() { return reportingUserId; }
//    public void setReportingUserId(Long reportingUserId) { this.reportingUserId = reportingUserId; }
//
//    public Long getPinId() { return pinId; }
//    public void setPinId(Long pinId) { this.pinId = pinId; }
//
//    public ReportReason getReason() { return reason; }
//    public void setReason(ReportReason reason) { this.reason = reason; }
//
//    public String getComments() { return comments; }
//    public void setComments(String comments) { this.comments = comments; }
//
//    public LocalDateTime getCreatedAt() { return createdAt; }
//    public LocalDateTime getUpdatedAt() { return updatedAt; }
}


