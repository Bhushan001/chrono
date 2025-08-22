package com.chrono.commons.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Standard API Response DTO for all Chrono services
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    
    /**
     * Indicates if the request was successful
     */
    @JsonProperty("success")
    private boolean success;
    
    /**
     * HTTP status code
     */
    @JsonProperty("status")
    private int status;
    
    /**
     * Response message
     */
    @JsonProperty("message")
    private String message;
    
    /**
     * Response data (generic)
     */
    @JsonProperty("data")
    private T data;
    
    /**
     * Error details if any
     */
    @JsonProperty("errors")
    private List<ErrorResponse> errors;
    
    /**
     * Timestamp of the response
     */
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
    
    /**
     * Correlation ID for request tracking
     */
    @JsonProperty("correlationId")
    private String correlationId;
    
    /**
     * Pagination information if applicable
     */
    @JsonProperty("pagination")
    private PaginationInfo pagination;
    
    /**
     * Create a successful response
     */
    public static <T> ApiResponse<T> success(T data) {
        return ApiResponse.<T>builder()
                .success(true)
                .status(200)
                .message("Success")
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * Create a successful response with custom message
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        return ApiResponse.<T>builder()
                .success(true)
                .status(200)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * Create a successful response with pagination
     */
    public static <T> ApiResponse<T> success(T data, PaginationInfo pagination) {
        return ApiResponse.<T>builder()
                .success(true)
                .status(200)
                .message("Success")
                .data(data)
                .pagination(pagination)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * Create an error response
     */
    public static <T> ApiResponse<T> error(int status, String message) {
        return ApiResponse.<T>builder()
                .success(false)
                .status(status)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * Create an error response with error details
     */
    public static <T> ApiResponse<T> error(int status, String message, List<ErrorResponse> errors) {
        return ApiResponse.<T>builder()
                .success(false)
                .status(status)
                .message(message)
                .errors(errors)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    /**
     * Create a not found response
     */
    public static <T> ApiResponse<T> notFound(String message) {
        return error(404, message);
    }
    
    /**
     * Create a bad request response
     */
    public static <T> ApiResponse<T> badRequest(String message) {
        return error(400, message);
    }
    
    /**
     * Create an unauthorized response
     */
    public static <T> ApiResponse<T> unauthorized(String message) {
        return error(401, message);
    }
    
    /**
     * Create a forbidden response
     */
    public static <T> ApiResponse<T> forbidden(String message) {
        return error(403, message);
    }
    
    /**
     * Create an internal server error response
     */
    public static <T> ApiResponse<T> internalServerError(String message) {
        return error(500, message);
    }
    
    /**
     * Set correlation ID
     */
    public ApiResponse<T> withCorrelationId(String correlationId) {
        this.correlationId = correlationId;
        return this;
    }
    
    /**
     * Set pagination info
     */
    public ApiResponse<T> withPagination(PaginationInfo pagination) {
        this.pagination = pagination;
        return this;
    }
}
