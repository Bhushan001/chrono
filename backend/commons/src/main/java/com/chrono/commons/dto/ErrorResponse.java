package com.chrono.commons.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Error Response DTO for detailed error information
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    
    /**
     * Error code
     */
    @JsonProperty("code")
    private String code;
    
    /**
     * Error message
     */
    @JsonProperty("message")
    private String message;
    
    /**
     * Field-specific errors
     */
    @JsonProperty("fieldErrors")
    private List<FieldError> fieldErrors;
    
    /**
     * Additional error details
     */
    @JsonProperty("details")
    private Map<String, Object> details;
    
    /**
     * Timestamp when error occurred
     */
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
    
    /**
     * Error severity level
     */
    @JsonProperty("severity")
    private ErrorSeverity severity;
    
    /**
     * Error category
     */
    @JsonProperty("category")
    private ErrorCategory category;
    
    /**
     * Create a simple error response
     */
    public static ErrorResponse of(String code, String message) {
        return ErrorResponse.builder()
                .code(code)
                .message(message)
                .timestamp(LocalDateTime.now())
                .severity(ErrorSeverity.ERROR)
                .build();
    }
    
    /**
     * Create an error response with field errors
     */
    public static ErrorResponse of(String code, String message, List<FieldError> fieldErrors) {
        return ErrorResponse.builder()
                .code(code)
                .message(message)
                .fieldErrors(fieldErrors)
                .timestamp(LocalDateTime.now())
                .severity(ErrorSeverity.ERROR)
                .build();
    }
    
    /**
     * Create a validation error response
     */
    public static ErrorResponse validationError(String message, List<FieldError> fieldErrors) {
        return ErrorResponse.builder()
                .code("VALIDATION_ERROR")
                .message(message)
                .fieldErrors(fieldErrors)
                .timestamp(LocalDateTime.now())
                .severity(ErrorSeverity.WARNING)
                .category(ErrorCategory.VALIDATION)
                .build();
    }
    
    /**
     * Create an authentication error response
     */
    public static ErrorResponse authenticationError(String code, String message) {
        return ErrorResponse.builder()
                .code(code)
                .message(message)
                .timestamp(LocalDateTime.now())
                .severity(ErrorSeverity.ERROR)
                .category(ErrorCategory.AUTHENTICATION)
                .build();
    }
    
    /**
     * Create an authorization error response
     */
    public static ErrorResponse authorizationError(String code, String message) {
        return ErrorResponse.builder()
                .code(code)
                .message(message)
                .timestamp(LocalDateTime.now())
                .severity(ErrorSeverity.ERROR)
                .category(ErrorCategory.AUTHORIZATION)
                .build();
    }
    
    /**
     * Create a business logic error response
     */
    public static ErrorResponse businessError(String code, String message) {
        return ErrorResponse.builder()
                .code(code)
                .message(message)
                .timestamp(LocalDateTime.now())
                .severity(ErrorSeverity.ERROR)
                .category(ErrorCategory.BUSINESS_LOGIC)
                .build();
    }
    
    /**
     * Create a system error response
     */
    public static ErrorResponse systemError(String code, String message) {
        return ErrorResponse.builder()
                .code(code)
                .message(message)
                .timestamp(LocalDateTime.now())
                .severity(ErrorSeverity.CRITICAL)
                .category(ErrorCategory.SYSTEM)
                .build();
    }
    
    /**
     * Add field error
     */
    public ErrorResponse addFieldError(String field, String message) {
        if (this.fieldErrors == null) {
            this.fieldErrors = new java.util.ArrayList<>();
        }
        this.fieldErrors.add(FieldError.of(field, message));
        return this;
    }
    
    /**
     * Add detail
     */
    public ErrorResponse addDetail(String key, Object value) {
        if (this.details == null) {
            this.details = new java.util.HashMap<>();
        }
        this.details.put(key, value);
        return this;
    }
    
    /**
     * Error Severity Enum
     */
    public enum ErrorSeverity {
        INFO, WARNING, ERROR, CRITICAL
    }
    
    /**
     * Error Category Enum
     */
    public enum ErrorCategory {
        VALIDATION, AUTHENTICATION, AUTHORIZATION, BUSINESS_LOGIC, SYSTEM, DATABASE, NETWORK
    }
    
    /**
     * Field Error DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class FieldError {
        
        @JsonProperty("field")
        private String field;
        
        @JsonProperty("message")
        private String message;
        
        @JsonProperty("rejectedValue")
        private Object rejectedValue;
        
        @JsonProperty("code")
        private String code;
        
        public static FieldError of(String field, String message) {
            return FieldError.builder()
                    .field(field)
                    .message(message)
                    .build();
        }
        
        public static FieldError of(String field, String message, Object rejectedValue) {
            return FieldError.builder()
                    .field(field)
                    .message(message)
                    .rejectedValue(rejectedValue)
                    .build();
        }
        
        public static FieldError of(String field, String message, String code) {
            return FieldError.builder()
                    .field(field)
                    .message(message)
                    .code(code)
                    .build();
        }
    }
}
