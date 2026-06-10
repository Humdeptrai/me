package com.antidev.be.serviceImpl;

import com.antidev.be.base.PageResponse;
import com.antidev.be.constant.CommentStatus;
import com.antidev.be.constant.ModerationAction;
import com.antidev.be.constant.PostStatus;
import com.antidev.be.constant.ReportStatus;
import com.antidev.be.constant.ReportTargetType;
import com.antidev.be.dto.request.community.CreateReportRequest;
import com.antidev.be.dto.request.community.RejectReportRequest;
import com.antidev.be.dto.request.community.ResolveReportRequest;
import com.antidev.be.dto.response.community.ReportResponse;
import com.antidev.be.dto.response.community.UserSummaryResponse;
import com.antidev.be.entity.Comment;
import com.antidev.be.entity.Post;
import com.antidev.be.entity.Report;
import com.antidev.be.entity.User;
import com.antidev.be.exception.AppException;
import com.antidev.be.exception.ErrorCode;
import com.antidev.be.repository.CommentRepository;
import com.antidev.be.repository.PostRepository;
import com.antidev.be.repository.ReportRepository;
import com.antidev.be.repository.UserRepository;
import com.antidev.be.security.CustomUserDetails;
import com.antidev.be.security.SecurityUtils;
import com.antidev.be.service.NotificationService;
import com.antidev.be.service.ReportService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ReportServiceImpl implements ReportService {

    ReportRepository reportRepository;
    PostRepository postRepository;
    CommentRepository commentRepository;
    UserRepository userRepository;
    NotificationService notificationService;

    @Override
    @Transactional
    public ReportResponse createReport(CreateReportRequest request) {
        User reporter = requireActiveCurrentUser();
        validateReportRequest(request);
        validateTargetExistsAndReportable(request.getTargetType(), request.getTargetId());

        boolean alreadyExists = reportRepository.existsByReporterAndTargetTypeAndTargetIdAndStatusIn(
                reporter,
                request.getTargetType(),
                request.getTargetId(),
                List.of(ReportStatus.OPEN, ReportStatus.UNDER_REVIEW)
        );
        if (alreadyExists) {
            throw new AppException(ErrorCode.REPORT_ALREADY_EXISTS);
        }

        Report report = Report.builder()
                .reporter(reporter)
                .targetType(request.getTargetType())
                .targetId(request.getTargetId())
                .reason(request.getReason().trim())
                .description(normalizeOptionalText(request.getDescription()))
                .status(ReportStatus.OPEN)
                .action(ModerationAction.NONE)
                .build();

        Report savedReport = reportRepository.save(report);
        notificationService.notifyReportCreated(savedReport, reporter);
        return toReportResponse(savedReport);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReportResponse> getMyReports(int page, int size) {
        User reporter = requireActiveCurrentUser();
        Pageable pageable = buildPageable(page, size);
        return toPageResponse(reportRepository.findByReporter(reporter, pageable));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ReportResponse> getAdminReports(ReportStatus status, int page, int size) {
        requireActiveAdmin();
        Pageable pageable = buildPageable(page, size);
        Page<Report> reports = status == null
                ? reportRepository.findAll(pageable)
                : reportRepository.findByStatus(status, pageable);
        return toPageResponse(reports);
    }

    @Override
    @Transactional
    public ReportResponse resolveReport(UUID reportId, ResolveReportRequest request) {
        User admin = requireActiveAdmin();
        Report report = getProcessableReport(reportId);

        ModerationAction action = request.getAction();
        if (action == null) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }

        applyModerationAction(report.getTargetType(), report.getTargetId(), action);

        report.setStatus(ReportStatus.RESOLVED);
        report.setAdmin(admin);
        report.setAction(action);
        report.setResolutionNote(normalizeOptionalText(request.getResolutionNote()));

        Report savedReport = reportRepository.save(report);
        notificationService.notifyReportResolved(savedReport, admin);
        return toReportResponse(savedReport);
    }

    @Override
    @Transactional
    public ReportResponse rejectReport(UUID reportId, RejectReportRequest request) {
        User admin = requireActiveAdmin();
        Report report = getProcessableReport(reportId);

        report.setStatus(ReportStatus.REJECTED);
        report.setAdmin(admin);
        report.setAction(ModerationAction.NONE);
        report.setResolutionNote(request == null ? null : normalizeOptionalText(request.getResolutionNote()));

        Report savedReport = reportRepository.save(report);
        notificationService.notifyReportRejected(savedReport, admin);
        return toReportResponse(savedReport);
    }

    private void validateReportRequest(CreateReportRequest request) {
        if (request.getTargetType() == null || request.getTargetId() == null || !StringUtils.hasText(request.getReason())) {
            throw new AppException(ErrorCode.INVALID_REQUEST);
        }
    }

    private void validateTargetExistsAndReportable(ReportTargetType targetType, UUID targetId) {
        if (targetType == ReportTargetType.POST) {
            Post post = postRepository.findById(targetId)
                    .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));
            if (post.getStatus() == PostStatus.DELETED) {
                throw new AppException(ErrorCode.INVALID_REPORT_TARGET);
            }
            return;
        }

        if (targetType == ReportTargetType.COMMENT) {
            Comment comment = commentRepository.findById(targetId)
                    .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_FOUND));
            if (comment.getStatus() == CommentStatus.DELETED) {
                throw new AppException(ErrorCode.INVALID_REPORT_TARGET);
            }
            return;
        }

        throw new AppException(ErrorCode.INVALID_REPORT_TARGET);
    }

    private Report getProcessableReport(UUID reportId) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new AppException(ErrorCode.REPORT_NOT_FOUND));

        if (report.getStatus() == ReportStatus.RESOLVED || report.getStatus() == ReportStatus.REJECTED) {
            throw new AppException(ErrorCode.REPORT_ALREADY_PROCESSED);
        }
        return report;
    }

    private void applyModerationAction(ReportTargetType targetType, UUID targetId, ModerationAction action) {
        if (action == ModerationAction.NONE) {
            return;
        }

        if (targetType == ReportTargetType.POST) {
            Post post = postRepository.findById(targetId)
                    .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));
            post.setStatus(action == ModerationAction.HIDE_TARGET ? PostStatus.HIDDEN : PostStatus.DELETED);
            postRepository.save(post);
            return;
        }

        if (targetType == ReportTargetType.COMMENT) {
            Comment comment = commentRepository.findById(targetId)
                    .orElseThrow(() -> new AppException(ErrorCode.COMMENT_NOT_FOUND));
            comment.setStatus(action == ModerationAction.HIDE_TARGET ? CommentStatus.HIDDEN : CommentStatus.DELETED);
            commentRepository.save(comment);
            return;
        }

        throw new AppException(ErrorCode.INVALID_REPORT_TARGET);
    }

    private PageResponse<ReportResponse> toPageResponse(Page<Report> reportPage) {
        List<ReportResponse> responses = reportPage.getContent().stream()
                .map(this::toReportResponse)
                .toList();

        return PageResponse.<ReportResponse>builder()
                .currentPage(reportPage.getNumber() + 1)
                .totalPages(reportPage.getTotalPages())
                .pageSize(reportPage.getSize())
                .totalElements(reportPage.getTotalElements())
                .data(responses)
                .build();
    }

    private ReportResponse toReportResponse(Report report) {
        if (report == null) {
            return null;
        }

        return ReportResponse.builder()
                .reportId(report.getReportId())
                .reporter(toUserSummaryResponse(report.getReporter()))
                .targetType(report.getTargetType())
                .targetId(report.getTargetId())
                .reason(report.getReason())
                .description(report.getDescription())
                .status(report.getStatus())
                .admin(toUserSummaryResponse(report.getAdmin()))
                .action(report.getAction())
                .resolutionNote(report.getResolutionNote())
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt())
                .build();
    }

    private UserSummaryResponse toUserSummaryResponse(User user) {
        if (user == null) {
            return null;
        }

        return UserSummaryResponse.builder()
                .userId(user.getUserId())
                .userName(user.getUserName())
                .email(user.getEmail())
                .build();
    }

    private User requireActiveCurrentUser() {
        CustomUserDetails currentUserDetails = SecurityUtils.requireCurrentUser();
        User currentUser = userRepository.findByUserId(currentUserDetails.getUserId());

        if (currentUser == null) {
            throw new AppException(ErrorCode.USER_NOT_FOUND);
        }
        if (!currentUser.isActive()) {
            throw new AppException(ErrorCode.ACCOUNT_INACTIVE);
        }
        return currentUser;
    }

    private User requireActiveAdmin() {
        User currentUser = requireActiveCurrentUser();
        if (currentUser.getRole() == null
                || !"ADMIN".equalsIgnoreCase(currentUser.getRole().getRoleName())) {
            throw new AppException(ErrorCode.FORBIDDEN);
        }
        return currentUser;
    }

    private Pageable buildPageable(int page, int size) {
        return PageRequest.of(normalizePage(page), normalizeSize(size), Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    private int normalizePage(int page) {
        return Math.max(page, 1) - 1;
    }

    private int normalizeSize(int size) {
        return size <= 0 ? 10 : size;
    }

    private String normalizeOptionalText(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
