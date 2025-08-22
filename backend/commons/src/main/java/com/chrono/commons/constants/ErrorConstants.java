package com.chrono.commons.constants;

/**
 * Error Constants for the Chrono application
 */
public final class ErrorConstants {
    
    private ErrorConstants() {
        // Private constructor to prevent instantiation
    }
    
    // Common Error Codes
    public static final String INTERNAL_SERVER_ERROR = "CHRONO-500";
    public static final String BAD_REQUEST = "CHRONO-400";
    public static final String UNAUTHORIZED = "CHRONO-401";
    public static final String FORBIDDEN = "CHRONO-403";
    public static final String NOT_FOUND = "CHRONO-404";
    public static final String CONFLICT = "CHRONO-409";
    public static final String VALIDATION_ERROR = "CHRONO-422";
    public static final String SERVICE_UNAVAILABLE = "CHRONO-503";
    
    // Authentication Error Codes
    public static final String AUTH_INVALID_CREDENTIALS = "AUTH-001";
    public static final String AUTH_TOKEN_EXPIRED = "AUTH-002";
    public static final String AUTH_TOKEN_INVALID = "AUTH-003";
    public static final String AUTH_TOKEN_MISSING = "AUTH-004";
    public static final String AUTH_INSUFFICIENT_PERMISSIONS = "AUTH-005";
    public static final String AUTH_ACCOUNT_LOCKED = "AUTH-006";
    public static final String AUTH_ACCOUNT_DISABLED = "AUTH-007";
    public static final String AUTH_PASSWORD_EXPIRED = "AUTH-008";
    
    // User Error Codes
    public static final String USER_NOT_FOUND = "USER-001";
    public static final String USER_ALREADY_EXISTS = "USER-002";
    public static final String USER_EMAIL_EXISTS = "USER-003";
    public static final String USER_USERNAME_EXISTS = "USER-004";
    public static final String USER_INVALID_PASSWORD = "USER-005";
    public static final String USER_PROFILE_NOT_FOUND = "USER-006";
    
    // Validation Error Codes
    public static final String VALIDATION_REQUIRED_FIELD = "VAL-001";
    public static final String VALIDATION_INVALID_EMAIL = "VAL-002";
    public static final String VALIDATION_INVALID_PASSWORD = "VAL-003";
    public static final String VALIDATION_INVALID_PHONE = "VAL-004";
    public static final String VALIDATION_INVALID_DATE = "VAL-005";
    public static final String VALIDATION_INVALID_FORMAT = "VAL-006";
    public static final String VALIDATION_MIN_LENGTH = "VAL-007";
    public static final String VALIDATION_MAX_LENGTH = "VAL-008";
    public static final String VALIDATION_MIN_VALUE = "VAL-009";
    public static final String VALIDATION_MAX_VALUE = "VAL-010";
    
    // Database Error Codes
    public static final String DB_CONNECTION_ERROR = "DB-001";
    public static final String DB_QUERY_ERROR = "DB-002";
    public static final String DB_CONSTRAINT_VIOLATION = "DB-003";
    public static final String DB_DEADLOCK = "DB-004";
    public static final String DB_TIMEOUT = "DB-005";
    
    // File Error Codes
    public static final String FILE_NOT_FOUND = "FILE-001";
    public static final String FILE_TOO_LARGE = "FILE-002";
    public static final String FILE_INVALID_TYPE = "FILE-003";
    public static final String FILE_UPLOAD_ERROR = "FILE-004";
    public static final String FILE_DOWNLOAD_ERROR = "FILE-005";
    public static final String FILE_PROCESSING_ERROR = "FILE-006";
    
    // Service Error Codes
    public static final String SERVICE_COMMUNICATION_ERROR = "SVC-001";
    public static final String SERVICE_TIMEOUT = "SVC-002";
    public static final String SERVICE_UNAVAILABLE_ERROR = "SVC-003";
    public static final String SERVICE_CONFIGURATION_ERROR = "SVC-004";
    
    // Business Logic Error Codes
    public static final String BUSINESS_RULE_VIOLATION = "BUS-001";
    public static final String BUSINESS_INVALID_STATE = "BUS-002";
    public static final String BUSINESS_DUPLICATE_ENTRY = "BUS-003";
    public static final String BUSINESS_INSUFFICIENT_DATA = "BUS-004";
    
    // Common Error Messages
    public static final String MSG_INTERNAL_SERVER_ERROR = "An internal server error occurred. Please try again later.";
    public static final String MSG_BAD_REQUEST = "The request is invalid or malformed.";
    public static final String MSG_UNAUTHORIZED = "Authentication is required to access this resource.";
    public static final String MSG_FORBIDDEN = "You do not have permission to access this resource.";
    public static final String MSG_NOT_FOUND = "The requested resource was not found.";
    public static final String MSG_CONFLICT = "The request conflicts with the current state of the resource.";
    public static final String MSG_VALIDATION_ERROR = "The request contains validation errors.";
    public static final String MSG_SERVICE_UNAVAILABLE = "The service is temporarily unavailable.";
    
    // Authentication Error Messages
    public static final String MSG_AUTH_INVALID_CREDENTIALS = "Invalid username or password.";
    public static final String MSG_AUTH_TOKEN_EXPIRED = "Authentication token has expired.";
    public static final String MSG_AUTH_TOKEN_INVALID = "Authentication token is invalid.";
    public static final String MSG_AUTH_TOKEN_MISSING = "Authentication token is required.";
    public static final String MSG_AUTH_INSUFFICIENT_PERMISSIONS = "Insufficient permissions to perform this action.";
    public static final String MSG_AUTH_ACCOUNT_LOCKED = "Account is locked due to multiple failed login attempts.";
    public static final String MSG_AUTH_ACCOUNT_DISABLED = "Account is disabled.";
    public static final String MSG_AUTH_PASSWORD_EXPIRED = "Password has expired and needs to be changed.";
    
    // User Error Messages
    public static final String MSG_USER_NOT_FOUND = "User not found.";
    public static final String MSG_USER_ALREADY_EXISTS = "User already exists.";
    public static final String MSG_USER_EMAIL_EXISTS = "Email address is already registered.";
    public static final String MSG_USER_USERNAME_EXISTS = "Username is already taken.";
    public static final String MSG_USER_INVALID_PASSWORD = "Password does not meet security requirements.";
    public static final String MSG_USER_PROFILE_NOT_FOUND = "User profile not found.";
    
    // Validation Error Messages
    public static final String MSG_VALIDATION_REQUIRED_FIELD = "This field is required.";
    public static final String MSG_VALIDATION_INVALID_EMAIL = "Please enter a valid email address.";
    public static final String MSG_VALIDATION_INVALID_PASSWORD = "Password must be at least 8 characters long and contain uppercase, lowercase, number, and special character.";
    public static final String MSG_VALIDATION_INVALID_PHONE = "Please enter a valid phone number.";
    public static final String MSG_VALIDATION_INVALID_DATE = "Please enter a valid date.";
    public static final String MSG_VALIDATION_INVALID_FORMAT = "Invalid format.";
    public static final String MSG_VALIDATION_MIN_LENGTH = "Minimum length is {min} characters.";
    public static final String MSG_VALIDATION_MAX_LENGTH = "Maximum length is {max} characters.";
    public static final String MSG_VALIDATION_MIN_VALUE = "Minimum value is {min}.";
    public static final String MSG_VALIDATION_MAX_VALUE = "Maximum value is {max}.";
    
    // Database Error Messages
    public static final String MSG_DB_CONNECTION_ERROR = "Database connection error occurred.";
    public static final String MSG_DB_QUERY_ERROR = "Database query error occurred.";
    public static final String MSG_DB_CONSTRAINT_VIOLATION = "Database constraint violation occurred.";
    public static final String MSG_DB_DEADLOCK = "Database deadlock occurred.";
    public static final String MSG_DB_TIMEOUT = "Database operation timed out.";
    
    // File Error Messages
    public static final String MSG_FILE_NOT_FOUND = "File not found.";
    public static final String MSG_FILE_TOO_LARGE = "File size exceeds the maximum allowed limit.";
    public static final String MSG_FILE_INVALID_TYPE = "File type is not allowed.";
    public static final String MSG_FILE_UPLOAD_ERROR = "Error occurred during file upload.";
    public static final String MSG_FILE_DOWNLOAD_ERROR = "Error occurred during file download.";
    public static final String MSG_FILE_PROCESSING_ERROR = "Error occurred during file processing.";
    
    // Service Error Messages
    public static final String MSG_SERVICE_COMMUNICATION_ERROR = "Error communicating with the service.";
    public static final String MSG_SERVICE_TIMEOUT = "Service request timed out.";
    public static final String MSG_SERVICE_UNAVAILABLE_ERROR = "Service is currently unavailable.";
    public static final String MSG_SERVICE_CONFIGURATION_ERROR = "Service configuration error.";
    
    // Business Logic Error Messages
    public static final String MSG_BUSINESS_RULE_VIOLATION = "Business rule violation occurred.";
    public static final String MSG_BUSINESS_INVALID_STATE = "Invalid state for this operation.";
    public static final String MSG_BUSINESS_DUPLICATE_ENTRY = "Duplicate entry found.";
    public static final String MSG_BUSINESS_INSUFFICIENT_DATA = "Insufficient data provided for this operation.";
}
