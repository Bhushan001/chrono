package com.chrono.commons.exceptions;

import lombok.Getter;

/**
 * Base exception class for all Chrono application exceptions
 */
@Getter
public class ChronoException extends RuntimeException {
    
    private final String errorCode;
    private final int httpStatus;
    
    public ChronoException(String message) {
        super(message);
        this.errorCode = "CHRONO-500";
        this.httpStatus = 500;
    }
    
    public ChronoException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "CHRONO-500";
        this.httpStatus = 500;
    }
    
    public ChronoException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = 500;
    }
    
    public ChronoException(String errorCode, String message, int httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }
    
    public ChronoException(String errorCode, String message, int httpStatus, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }
}
