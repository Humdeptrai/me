package com.antidev.be.entity;

import com.antidev.be.base.BaseEntity;
import com.antidev.be.constant.ModerationAction;
import com.antidev.be.constant.ReportStatus;
import com.antidev.be.constant.ReportTargetType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Report extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "report_id")
    UUID reportId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_id", nullable = false)
    User reporter;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 30)
    ReportTargetType targetType;

    @Column(name = "target_id", nullable = false)
    UUID targetId;

    @Column(nullable = false, length = 255)
    String reason;

    @Column(columnDefinition = "TEXT")
    String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    ReportStatus status = ReportStatus.OPEN;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    User admin;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    @Builder.Default
    ModerationAction action = ModerationAction.NONE;

    @Column(name = "resolution_note", columnDefinition = "TEXT")
    String resolutionNote;
}
