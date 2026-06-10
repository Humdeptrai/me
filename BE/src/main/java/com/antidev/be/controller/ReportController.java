package com.antidev.be.controller;

import com.antidev.be.base.ApiResponse;
import com.antidev.be.base.PageResponse;
import com.antidev.be.dto.request.community.CreateReportRequest;
import com.antidev.be.dto.response.community.ReportResponse;
import com.antidev.be.service.ReportService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/reports")
@Tag(name = "Community - Reports")
public class ReportController {

    ReportService reportService;

    @PostMapping
    public ResponseEntity<ApiResponse<ReportResponse>> createReport(
            @Valid @RequestBody CreateReportRequest request) {
        ReportResponse response = reportService.createReport(request);
        return ResponseEntity.ok(ApiResponse.<ReportResponse>builder()
                .message("Report created successfully")
                .result(response)
                .build());
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<PageResponse<ReportResponse>>> getMyReports(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<ReportResponse> response = reportService.getMyReports(page, size);
        return ResponseEntity.ok(ApiResponse.<PageResponse<ReportResponse>>builder()
                .message("My reports fetched successfully")
                .result(response)
                .build());
    }
}
