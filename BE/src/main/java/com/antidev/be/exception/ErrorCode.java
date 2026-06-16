package com.antidev.be.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
public enum ErrorCode {

    // Authentication
    LOGIN_FAILED(1000, "Email or Password is invalid!", HttpStatus.BAD_REQUEST),
    UNAUTHENTICATED(1001, "Unauthenticated", HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(1002, "You do not have permission", HttpStatus.FORBIDDEN),
    FORBIDDEN(1002, "You do not have permission", HttpStatus.FORBIDDEN),
    REFRESH_TOKEN_NOT_FOUND(1003, "Refresh token not found", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_REVOKED(1004, "Refresh token has been revoked", HttpStatus.FORBIDDEN),
    INVALID_TOKEN_TYPE(1005, "Invalid token type", HttpStatus.BAD_REQUEST),
    LOGOUT_FAILED(1006, "Logout failed", HttpStatus.INTERNAL_SERVER_ERROR),
    REFRESH_TOKEN_EXPIRED(1007, "Refresh token expired", HttpStatus.UNAUTHORIZED),
    SOCIAL_ACCOUNT_REQUIRED(1008, "Social account required", HttpStatus.BAD_REQUEST),

    // User
    USER_EXISTED(2001, "Email existed", HttpStatus.BAD_REQUEST),
    USER_NOT_FOUND(2002, "User not found", HttpStatus.NOT_FOUND),
    USER_NOT_AUTHENTICATED(2003, "User not authenticated", HttpStatus.UNAUTHORIZED),
    EMAIL_NOT_FOUND(2004, "Email not found", HttpStatus.NOT_FOUND),
    EMAIL_NOT_VERIFIED(2005, "Email is not verified", HttpStatus.FORBIDDEN),
    VERIFICATION_FAILED(2006, "Verification failed. The link may have expired. Please register again.", HttpStatus.BAD_REQUEST),
    ACCOUNT_INACTIVE(2007, "Account is inactive", HttpStatus.FORBIDDEN),

    // Role
    ROLE_NOT_FOUND(3001, "Role not found", HttpStatus.NOT_FOUND),

    // Community
    POST_NOT_FOUND(4001, "Post not found", HttpStatus.NOT_FOUND),
    COMMENT_NOT_FOUND(4002, "Comment not found", HttpStatus.NOT_FOUND),
    CATEGORY_NOT_FOUND(4003, "Category not found", HttpStatus.NOT_FOUND),
    CATEGORY_ALREADY_EXISTS(4004, "Category already exists", HttpStatus.BAD_REQUEST),
    FOLDER_NOT_FOUND(4005, "Folder not found", HttpStatus.NOT_FOUND ),
    SAVED_POST_NOT_FOUND(4006, "Saved post not found", HttpStatus.NOT_FOUND),
    ALREADY_SAVED(4007, "Post already saved", HttpStatus.BAD_REQUEST),
    INVALID_REQUEST(4008, "Invalid request", HttpStatus.BAD_REQUEST),
    REPORT_NOT_FOUND(4009, "Report not found", HttpStatus.NOT_FOUND),
    REPORT_ALREADY_EXISTS(4010, "Report already exists", HttpStatus.BAD_REQUEST),
    REPORT_ALREADY_PROCESSED(4011, "Report has already been processed", HttpStatus.BAD_REQUEST),
    INVALID_REPORT_TARGET(4012, "Invalid report target", HttpStatus.BAD_REQUEST),
    ATTACHMENT_NOT_FOUND(4013, "Attachment not found", HttpStatus.NOT_FOUND),
    UNSUPPORTED_MEDIA_TYPE(4014, "Unsupported media type", HttpStatus.BAD_REQUEST),
    MEDIA_FILE_TOO_LARGE(4015, "Media file is too large", HttpStatus.CONTENT_TOO_LARGE),
    MEDIA_LIMIT_EXCEEDED(4016, "Media attachment limit exceeded", HttpStatus.BAD_REQUEST),
    MEDIA_UPLOAD_FAILED(4017, "Media upload failed", HttpStatus.INTERNAL_SERVER_ERROR),
    MEDIA_DELETE_FAILED(4018, "Media delete failed", HttpStatus.INTERNAL_SERVER_ERROR),
    STORAGE_PROVIDER_NOT_CONFIGURED(4019, "Storage provider is not configured", HttpStatus.INTERNAL_SERVER_ERROR),
    MEDIA_FILE_REQUIRED(4020, "Media file is required", HttpStatus.BAD_REQUEST),
    INVALID_MEDIA_FILE_NAME(4021, "Invalid media file name", HttpStatus.BAD_REQUEST),

    UNCATEGORIZED_EXCEPTION(9999, "Uncategorized error", HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_KEY(8888, "Invalid message key", HttpStatus.BAD_REQUEST),
    ;

    private final int code;
    private final String message;
    private final HttpStatusCode httpStatusCode;

    ErrorCode(int code, String message, HttpStatusCode httpStatusCode) {
        this.code = code;
        this.message = message;
        this.httpStatusCode = httpStatusCode;
    }
}
