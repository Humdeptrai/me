package com.antidev.be.controller;

import com.antidev.be.base.ApiResponse;
import com.antidev.be.base.PageResponse;
import com.antidev.be.constant.ReportStatus;
import com.antidev.be.dto.request.community.RejectReportRequest;
import com.antidev.be.dto.request.community.ResolveReportRequest;
import com.antidev.be.dto.response.community.ReportResponse;
import com.antidev.be.service.ReportService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/admin/reports")
@Tag(name = "Admin - Reports")
@PreAuthorize("hasRole('ADMIN')")
public class AdminReportController {

    ReportService reportService;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ReportResponse>>> getReports(
            @RequestParam(required = false) ReportStatus status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<ReportResponse> response = reportService.getAdminReports(status, page, size);
        return ResponseEntity.ok(ApiResponse.<PageResponse<ReportResponse>>builder()
                .message("Reports fetched successfully")
                .result(response)
                .build());
    }

    @PostMapping("/{reportId}/resolve")
    public ResponseEntity<ApiResponse<ReportResponse>> resolveReport(
            @PathVariable UUID reportId,
            @Valid @RequestBody ResolveReportRequest request) {
        ReportResponse response = reportService.resolveReport(reportId, request);
        return ResponseEntity.ok(ApiResponse.<ReportResponse>builder()
                .message("Report resolved successfully")
                .result(response)
                .build());
    }

    @PostMapping("/{reportId}/reject")
    public ResponseEntity<ApiResponse<ReportResponse>> rejectReport(
            @PathVariable UUID reportId,
            @Valid @RequestBody RejectReportRequest request) {
        ReportResponse response = reportService.rejectReport(reportId, request);
        return ResponseEntity.ok(ApiResponse.<ReportResponse>builder()
                .message("Report rejected successfully")
                .result(response)
                .build());
    }
}
