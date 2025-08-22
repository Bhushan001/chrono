package com.chrono.commons.enums;

/**
 * Processing status for various operations in the Chrono application
 */
public enum ProcessingStatus {
    
    /**
     * Pending - Operation is queued but not started
     */
    PENDING("PENDING", "Pending", "Operation is queued but not started"),
    
    /**
     * Processing - Operation is currently being executed
     */
    PROCESSING("PROCESSING", "Processing", "Operation is currently being executed"),
    
    /**
     * Completed - Operation completed successfully
     */
    COMPLETED("COMPLETED", "Completed", "Operation completed successfully"),
    
    /**
     * Failed - Operation failed with an error
     */
    FAILED("FAILED", "Failed", "Operation failed with an error"),
    
    /**
     * Cancelled - Operation was cancelled by user or system
     */
    CANCELLED("CANCELLED", "Cancelled", "Operation was cancelled by user or system"),
    
    /**
     * Paused - Operation is temporarily paused
     */
    PAUSED("PAUSED", "Paused", "Operation is temporarily paused"),
    
    /**
     * Retrying - Operation is being retried after a failure
     */
    RETRYING("RETRYING", "Retrying", "Operation is being retried after a failure"),
    
    /**
     * Validating - Operation is in validation phase
     */
    VALIDATING("VALIDATING", "Validating", "Operation is in validation phase"),
    
    /**
     * Approved - Operation has been approved
     */
    APPROVED("APPROVED", "Approved", "Operation has been approved"),
    
    /**
     * Rejected - Operation has been rejected
     */
    REJECTED("REJECTED", "Rejected", "Operation has been rejected"),
    
    /**
     * Scheduled - Operation is scheduled for future execution
     */
    SCHEDULED("SCHEDULED", "Scheduled", "Operation is scheduled for future execution"),
    
    /**
     * Timeout - Operation timed out
     */
    TIMEOUT("TIMEOUT", "Timeout", "Operation timed out");
    
    private final String code;
    private final String displayName;
    private final String description;
    
    ProcessingStatus(String code, String displayName, String description) {
        this.code = code;
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getCode() {
        return code;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Get ProcessingStatus by code
     */
    public static ProcessingStatus fromCode(String code) {
        for (ProcessingStatus status : values()) {
            if (status.code.equals(code)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown processing status code: " + code);
    }
    
    /**
     * Check if status indicates a final state
     */
    public boolean isFinal() {
        return this == COMPLETED || this == FAILED || this == CANCELLED || 
               this == APPROVED || this == REJECTED || this == TIMEOUT;
    }
    
    /**
     * Check if status indicates an active state
     */
    public boolean isActive() {
        return this == PROCESSING || this == VALIDATING || this == RETRYING;
    }
    
    /**
     * Check if status indicates a waiting state
     */
    public boolean isWaiting() {
        return this == PENDING || this == PAUSED || this == SCHEDULED;
    }
    
    /**
     * Check if status indicates success
     */
    public boolean isSuccess() {
        return this == COMPLETED || this == APPROVED;
    }
    
    /**
     * Check if status indicates failure
     */
    public boolean isFailure() {
        return this == FAILED || this == REJECTED || this == TIMEOUT;
    }
    
    /**
     * Check if status can be retried
     */
    public boolean canRetry() {
        return this == FAILED || this == TIMEOUT;
    }
    
    /**
     * Check if status can be cancelled
     */
    public boolean canCancel() {
        return this == PENDING || this == PROCESSING || this == VALIDATING || 
               this == PAUSED || this == SCHEDULED;
    }
    
    @Override
    public String toString() {
        return code;
    }
}
