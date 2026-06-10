package com.antidev.be.repository;

import com.antidev.be.constant.ReportStatus;
import com.antidev.be.constant.ReportTargetType;
import com.antidev.be.entity.Report;
import com.antidev.be.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.UUID;

@Repository
public interface ReportRepository extends JpaRepository<Report, UUID> {

    Page<Report> findByReporter(User reporter, Pageable pageable);

    Page<Report> findByStatus(ReportStatus status, Pageable pageable);

    boolean existsByReporterAndTargetTypeAndTargetIdAndStatusIn(
            User reporter,
            ReportTargetType targetType,
            UUID targetId,
            Collection<ReportStatus> statuses
    );
}
