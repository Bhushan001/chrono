package com.chrono.commons.exceptions;

import com.chrono.commons.constants.ErrorConstants;

/**
 * Exception thrown when a requested resource is not found
 */
public class ResourceNotFoundException extends ChronoException {
    
    public ResourceNotFoundException(String message) {
        super(ErrorConstants.NOT_FOUND, message, 404);
    }
    
    public ResourceNotFoundException(String resourceType, String identifier) {
        super(ErrorConstants.NOT_FOUND, 
              String.format("%s with identifier '%s' not found", resourceType, identifier), 
              404);
    }
    
    public ResourceNotFoundException(String resourceType, String identifier, String tenantId) {
        super(ErrorConstants.NOT_FOUND, 
              String.format("%s with identifier '%s' not found for tenant '%s'", resourceType, identifier, tenantId), 
              404);
    }
    
    public ResourceNotFoundException(String message, Throwable cause) {
        super(ErrorConstants.NOT_FOUND, message, 404, cause);
    }
}
