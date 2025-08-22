package com.chrono.commons.base;

import com.chrono.commons.constants.ApiConstants;
import com.chrono.commons.dto.ApiResponse;
import com.chrono.commons.dto.ErrorResponse;
import com.chrono.commons.dto.PaginationInfo;
import com.chrono.commons.exceptions.ChronoException;
import com.chrono.commons.exceptions.ResourceNotFoundException;
import com.chrono.commons.exceptions.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Base controller class with common functionality for all controllers
 */
@Slf4j
public abstract class BaseController {
    
    /**
     * Create a successful response
     */
    protected <T> ResponseEntity<ApiResponse<T>> success(T data) {
        return ResponseEntity.ok(ApiResponse.success(data));
    }
    
    /**
     * Create a successful response with custom message
     */
    protected <T> ResponseEntity<ApiResponse<T>> success(T data, String message) {
        return ResponseEntity.ok(ApiResponse.success(data, message));
    }
    
    /**
     * Create a successful response with pagination
     */
    protected <T> ResponseEntity<ApiResponse<List<T>>> success(Page<T> page) {
        PaginationInfo pagination = PaginationInfo.from(page);
        return ResponseEntity.ok(ApiResponse.success(page.getContent(), pagination));
    }
    
    /**
     * Create a created response
     */
    protected <T> ResponseEntity<ApiResponse<T>> created(T data) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(data, "Resource created successfully"));
    }
    
    /**
     * Create a no content response
     */
    protected ResponseEntity<ApiResponse<Void>> noContent() {
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.success(null, "Resource deleted successfully"));
    }
    
    /**
     * Create an error response
     */
    protected <T> ResponseEntity<ApiResponse<T>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(ApiResponse.error(status.value(), message));
    }
    
    /**
     * Create a bad request response
     */
    protected <T> ResponseEntity<ApiResponse<T>> badRequest(String message) {
        return error(HttpStatus.BAD_REQUEST, message);
    }
    
    /**
     * Create an unauthorized response
     */
    protected <T> ResponseEntity<ApiResponse<T>> unauthorized(String message) {
        return error(HttpStatus.UNAUTHORIZED, message);
    }
    
    /**
     * Create a forbidden response
     */
    protected <T> ResponseEntity<ApiResponse<T>> forbidden(String message) {
        return error(HttpStatus.FORBIDDEN, message);
    }
    
    /**
     * Create a not found response
     */
    protected <T> ResponseEntity<ApiResponse<T>> notFound(String message) {
        return error(HttpStatus.NOT_FOUND, message);
    }
    
    /**
     * Create a conflict response
     */
    protected <T> ResponseEntity<ApiResponse<T>> conflict(String message) {
        return error(HttpStatus.CONFLICT, message);
    }
    
    /**
     * Create an internal server error response
     */
    protected <T> ResponseEntity<ApiResponse<T>> internalServerError(String message) {
        return error(HttpStatus.INTERNAL_SERVER_ERROR, message);
    }
    
    /**
     * Get correlation ID from request
     */
    protected String getCorrelationId() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            return request.getHeader(ApiConstants.CORRELATION_ID_HEADER);
        }
        return null;
    }
    
    /**
     * Get tenant ID from request
     */
    protected String getTenantId() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            return request.getHeader(ApiConstants.TENANT_ID_HEADER);
        }
        return null;
    }
    
    /**
     * Handle validation exceptions
     */
    @ExceptionHandler(ValidationException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(ValidationException ex) {
        log.warn("Validation error: {}", ex.getMessage());
        
        List<ErrorResponse> errors = List.of(
            ErrorResponse.validationError(ex.getMessage(), ex.getFieldErrors())
        );
        
        ApiResponse<Void> response = ApiResponse.<Void>error(422, ex.getMessage(), errors)
                .withCorrelationId(getCorrelationId());
        
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
    }
    
    /**
     * Handle resource not found exceptions
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFoundException(ResourceNotFoundException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        
        ApiResponse<Void> response = ApiResponse.<Void>notFound(ex.getMessage())
                .withCorrelationId(getCorrelationId());
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }
    
    /**
     * Handle Chrono exceptions
     */
    @ExceptionHandler(ChronoException.class)
    public ResponseEntity<ApiResponse<Void>> handleChronoException(ChronoException ex) {
        log.error("Chrono exception: {}", ex.getMessage(), ex);
        
        ApiResponse<Void> response = ApiResponse.<Void>error(ex.getHttpStatus(), ex.getMessage())
                .withCorrelationId(getCorrelationId());
        
        return ResponseEntity.status(ex.getHttpStatus()).body(response);
    }
    
    /**
     * Handle method argument not valid exceptions (Spring validation)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ApiResponse<Void>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        log.warn("Method argument not valid: {}", ex.getMessage());
        
        List<ErrorResponse.FieldError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(this::mapFieldError)
                .collect(Collectors.toList());
        
        List<ErrorResponse> errors = List.of(
            ErrorResponse.validationError("Validation failed", fieldErrors)
        );
        
        ApiResponse<Void> response = ApiResponse.<Void>error(400, "Validation failed", errors)
                .withCorrelationId(getCorrelationId());
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
    
    /**
     * Handle general exceptions
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception ex) {
        log.error("Unexpected error: {}", ex.getMessage(), ex);
        
        ApiResponse<Void> response = ApiResponse.<Void>internalServerError("An unexpected error occurred")
                .withCorrelationId(getCorrelationId());
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
    
    /**
     * Map Spring FieldError to our FieldError
     */
    private ErrorResponse.FieldError mapFieldError(FieldError fieldError) {
        return ErrorResponse.FieldError.builder()
                .field(fieldError.getField())
                .message(fieldError.getDefaultMessage())
                .rejectedValue(fieldError.getRejectedValue())
                .code(fieldError.getCode())
                .build();
    }
}
