package com.nexo_chain.shared.exceptions;

public enum ErrorMessage {
    // ==================== 400 BAD REQUEST ====================

    // ==================== 401 UNAUTHORIZED ====================
    INVALID_CREDENTIALS(401, "INVALID_CREDENTIALS", "Invalid credentials"),

    JWT_EXPIRED(401, "JWT_EXPIRED", "Session has expired"),
    JWT_MALFORMED(401, "JWT_MALFORMED", "Invalid token"),
    JWT_UNSUPPORTED(401, "JWT_UNSUPPORTED", "Unsupported token"),
    JWT_INVALID_SIGNATURE(401, "JWT_INVALID_SIGNATURE", "Untrusted token"),
    JWT_EMPTY(401, "JWT_EMPTY", "No token provided"),
    JWT_INVALID_TYPE(401, "JWT_INVALID_TYPE", "Invalid token type"),

    UNAUTHORIZED(401, "UNAUTHORIZED", "Unauthorized access"),
    REFRESH_TOKEN_REVOKED(401, "REFRESH_TOKEN_REVOKED", "Invalid session, please log in again"),

    // ==================== 403 FORBIDDEN ====================
    USER_INACTIVE(403, "USER_INACTIVE", "User is not activated"),

    // ==================== 404 NOT FOUND ====================
    USER_NOT_FOUND_ID(404, "USER_NOT_FOUND_ID", "User with id not found"),
    USER_NOT_FOUND_EMAIL(404, "USER_NOT_FOUND_EMAIL", "User with email not found"),
    USER_NOT_FOUND_USERNAME(404, "USER_NOT_FOUND_USERNAME", "User with username not found"),

    // ==================== 409 CONFLICT ====================
    EMAIL_CONFLICT(409, "EMAIL_CONFLICT", "Email is already registered"),
    USERNAME_CONFLICT(409, "USERNAME_CONFLICT", "Username is already in use"),

    // ==================== 500 INTERNAL SERVER ERROR ====================
    INTERNAL_ERROR(500, "INTERNAL_ERROR", "Internal server error"),

    // ==================== 503 SERVICE UNAVAILABLE ====================
    ;


    private final String message;
    private final String type;
    private final int status;

    ErrorMessage() {
        this.status = 409;
        this.type = "APPLICATION_EXCEPTION";
        this.message = "Invalid or poorly formatted data.";
    }

    ErrorMessage(int status, String type, String message) {
        this.status = status;
        this.type = type;
        this.message = message;
    }

    public String getMessage() { return message; }
    public String getType() { return type; }
    public int getStatus() { return status; }

}
