package com.antidev.be.service;

import com.antidev.be.base.PageResponse;
import com.antidev.be.constant.ReportStatus;
import com.antidev.be.dto.request.community.CreateReportRequest;
import com.antidev.be.dto.request.community.RejectReportRequest;
import com.antidev.be.dto.request.community.ResolveReportRequest;
import com.antidev.be.dto.response.community.ReportResponse;

import java.util.UUID;

public interface ReportService {

    ReportResponse createReport(CreateReportRequest request);

    PageResponse<ReportResponse> getMyReports(int page, int size);

    PageResponse<ReportResponse> getAdminReports(ReportStatus status, int page, int size);

    ReportResponse resolveReport(UUID reportId, ResolveReportRequest request);

    ReportResponse rejectReport(UUID reportId, RejectReportRequest request);
}
