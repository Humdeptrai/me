package com.antidev.be.entity;

import com.antidev.be.base.BaseEntity;
import com.antidev.be.constant.AttachmentType;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "comment_attachments", indexes = {
        @Index(name = "idx_comment_attachment_comment", columnList = "comment_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CommentAttachment extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "attachment_id")
    UUID attachmentId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comment_id", nullable = false)
    Comment comment;

    @Enumerated(EnumType.STRING)
    @Column(name = "attachment_type", nullable = false, length = 20)
    AttachmentType attachmentType;

    @Column(name = "url", nullable = false, length = 1000)
    String url;

    @Column(name = "public_id", length = 500)
    String publicId;

    @Column(name = "original_file_name", length = 255)
    String originalFileName;

    @Column(name = "stored_file_name", length = 255)
    String storedFileName;

    @Column(name = "content_type", length = 100)
    String contentType;

    @Column(name = "file_size")
    Long fileSize;

    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    Integer sortOrder = 0;
}
