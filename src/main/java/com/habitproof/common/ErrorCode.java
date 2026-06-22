package com.habitproof.common;

/**
 * Application-level error codes for all failure scenarios.
 * These are returned in API error responses so the frontend can handle errors programmatically.
 */
public final class ErrorCode {

    private ErrorCode() {}

    // Auth
    public static final String AUTH_INVALID_CREDENTIALS = "AUTH_INVALID_CREDENTIALS";
    public static final String AUTH_TOKEN_INVALID        = "AUTH_TOKEN_INVALID";
    public static final String AUTH_TOKEN_EXPIRED        = "AUTH_TOKEN_EXPIRED";

    // User
    public static final String USER_EMAIL_EXISTS  = "USER_EMAIL_EXISTS";
    public static final String USER_NOT_FOUND     = "USER_NOT_FOUND";

    // Face
    public static final String FACE_ALREADY_ENROLLED    = "FACE_ALREADY_ENROLLED";
    public static final String FACE_NOT_ENROLLED        = "FACE_NOT_ENROLLED";
    public static final String FACE_SERVICE_UNAVAILABLE = "FACE_SERVICE_UNAVAILABLE";
    public static final String FACE_VERIFICATION_FAILED = "FACE_VERIFICATION_FAILED";
    public static final String FACE_ENROLLMENT_FAILED   = "FACE_ENROLLMENT_FAILED";

    // Habit
    public static final String HABIT_NOT_FOUND          = "HABIT_NOT_FOUND";
    public static final String HABIT_NOT_ACTIVE         = "HABIT_NOT_ACTIVE";

    // Check-in
    public static final String CHECKIN_ALREADY_EXISTS = "CHECKIN_ALREADY_EXISTS";

    // File / Storage
    public static final String INVALID_FILE    = "INVALID_FILE";
    public static final String STORAGE_ERROR   = "STORAGE_ERROR";

    // Generic
    public static final String INTERNAL_ERROR  = "INTERNAL_ERROR";
    public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
    public static final String ACCESS_DENIED    = "ACCESS_DENIED";
}
