package com.chrono.commons.exceptions;

import com.chrono.commons.constants.ErrorConstants;
import com.chrono.commons.dto.ErrorResponse;

import java.util.List;

/**
 * Exception thrown when validation fails
 */
public class ValidationException extends ChronoException {
    
    private final List<ErrorResponse.FieldError> fieldErrors;
    
    public ValidationException(String message) {
        super(ErrorConstants.VALIDATION_ERROR, message, 422);
        this.fieldErrors = null;
    }
    
    public ValidationException(String message, List<ErrorResponse.FieldError> fieldErrors) {
        super(ErrorConstants.VALIDATION_ERROR, message, 422);
        this.fieldErrors = fieldErrors;
    }
    
    public ValidationException(String message, Throwable cause) {
        super(ErrorConstants.VALIDATION_ERROR, message, 422, cause);
        this.fieldErrors = null;
    }
    
    public ValidationException(String message, List<ErrorResponse.FieldError> fieldErrors, Throwable cause) {
        super(ErrorConstants.VALIDATION_ERROR, message, 422, cause);
        this.fieldErrors = fieldErrors;
    }
    
    public List<ErrorResponse.FieldError> getFieldErrors() {
        return fieldErrors;
    }
    
    public boolean hasFieldErrors() {
        return fieldErrors != null && !fieldErrors.isEmpty();
    }
}
