package com.chrono.commons.utils;

import com.chrono.commons.constants.ErrorConstants;
import com.chrono.commons.dto.ErrorResponse;
import com.chrono.commons.exceptions.ValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Utility class for validation operations
 */
public final class ValidationUtils {
    
    private ValidationUtils() {
        // Private constructor to prevent instantiation
    }
    
    // Email validation pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );
    
    // Phone number validation pattern (basic)
    private static final Pattern PHONE_PATTERN = Pattern.compile(
        "^[+]?[0-9]{10,15}$"
    );
    
    // Password validation pattern (at least 8 chars, 1 uppercase, 1 lowercase, 1 number, 1 special char)
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
        "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$"
    );
    
    /**
     * Validate email format
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }
    
    /**
     * Validate phone number format
     */
    public static boolean isValidPhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }
    
    /**
     * Validate password strength
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return false;
        }
        return PASSWORD_PATTERN.matcher(password).matches();
    }
    
    /**
     * Validate required field
     */
    public static void validateRequired(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(
                String.format("Field '%s' is required", fieldName)
            );
        }
    }
    
    /**
     * Validate required field with custom message
     */
    public static void validateRequired(String value, String fieldName, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(message);
        }
    }
    
    /**
     * Validate email field
     */
    public static void validateEmail(String email, String fieldName) {
        if (email != null && !email.trim().isEmpty() && !isValidEmail(email)) {
            throw new ValidationException(
                String.format("Field '%s' must be a valid email address", fieldName)
            );
        }
    }
    
    /**
     * Validate phone field
     */
    public static void validatePhone(String phone, String fieldName) {
        if (phone != null && !phone.trim().isEmpty() && !isValidPhone(phone)) {
            throw new ValidationException(
                String.format("Field '%s' must be a valid phone number", fieldName)
            );
        }
    }
    
    /**
     * Validate password field
     */
    public static void validatePassword(String password, String fieldName) {
        if (password != null && !password.trim().isEmpty() && !isValidPassword(password)) {
            throw new ValidationException(
                String.format("Field '%s' must be at least 8 characters long and contain uppercase, lowercase, number, and special character", fieldName)
            );
        }
    }
    
    /**
     * Validate minimum length
     */
    public static void validateMinLength(String value, String fieldName, int minLength) {
        if (value != null && value.length() < minLength) {
            throw new ValidationException(
                String.format("Field '%s' must be at least %d characters long", fieldName, minLength)
            );
        }
    }
    
    /**
     * Validate maximum length
     */
    public static void validateMaxLength(String value, String fieldName, int maxLength) {
        if (value != null && value.length() > maxLength) {
            throw new ValidationException(
                String.format("Field '%s' must not exceed %d characters", fieldName, maxLength)
            );
        }
    }
    
    /**
     * Validate length range
     */
    public static void validateLength(String value, String fieldName, int minLength, int maxLength) {
        if (value != null) {
            if (value.length() < minLength) {
                throw new ValidationException(
                    String.format("Field '%s' must be at least %d characters long", fieldName, minLength)
                );
            }
            if (value.length() > maxLength) {
                throw new ValidationException(
                    String.format("Field '%s' must not exceed %d characters", fieldName, maxLength)
                );
            }
        }
    }
    
    /**
     * Validate minimum value
     */
    public static void validateMinValue(Number value, String fieldName, Number minValue) {
        if (value != null && value.doubleValue() < minValue.doubleValue()) {
            throw new ValidationException(
                String.format("Field '%s' must be at least %s", fieldName, minValue)
            );
        }
    }
    
    /**
     * Validate maximum value
     */
    public static void validateMaxValue(Number value, String fieldName, Number maxValue) {
        if (value != null && value.doubleValue() > maxValue.doubleValue()) {
            throw new ValidationException(
                String.format("Field '%s' must not exceed %s", fieldName, maxValue)
            );
        }
    }
    
    /**
     * Validate value range
     */
    public static void validateRange(Number value, String fieldName, Number minValue, Number maxValue) {
        if (value != null) {
            if (value.doubleValue() < minValue.doubleValue()) {
                throw new ValidationException(
                    String.format("Field '%s' must be at least %s", fieldName, minValue)
                );
            }
            if (value.doubleValue() > maxValue.doubleValue()) {
                throw new ValidationException(
                    String.format("Field '%s' must not exceed %s", fieldName, maxValue)
                );
            }
        }
    }
    
    /**
     * Validate that value is not null
     */
    public static void validateNotNull(Object value, String fieldName) {
        if (value == null) {
            throw new ValidationException(
                String.format("Field '%s' cannot be null", fieldName)
            );
        }
    }
    
    /**
     * Validate that value is null
     */
    public static void validateNull(Object value, String fieldName) {
        if (value != null) {
            throw new ValidationException(
                String.format("Field '%s' must be null", fieldName)
            );
        }
    }
    
    /**
     * Validate that condition is true
     */
    public static void validateTrue(boolean condition, String message) {
        if (!condition) {
            throw new ValidationException(message);
        }
    }
    
    /**
     * Validate that condition is false
     */
    public static void validateFalse(boolean condition, String message) {
        if (condition) {
            throw new ValidationException(message);
        }
    }
    
    /**
     * Create field error
     */
    public static ErrorResponse.FieldError createFieldError(String field, String message) {
        return ErrorResponse.FieldError.of(field, message);
    }
    
    /**
     * Create field error with rejected value
     */
    public static ErrorResponse.FieldError createFieldError(String field, String message, Object rejectedValue) {
        return ErrorResponse.FieldError.of(field, message, rejectedValue);
    }
    
    /**
     * Create field error with error code
     */
    public static ErrorResponse.FieldError createFieldError(String field, String message, String code) {
        return ErrorResponse.FieldError.of(field, message, code);
    }
    
    /**
     * Validate multiple fields and collect all errors
     */
    public static List<ErrorResponse.FieldError> validateFields(ValidationRule... rules) {
        List<ErrorResponse.FieldError> errors = new ArrayList<>();
        
        for (ValidationRule rule : rules) {
            try {
                rule.validate();
            } catch (ValidationException e) {
                errors.add(createFieldError(rule.getFieldName(), e.getMessage()));
            }
        }
        
        return errors;
    }
    
    /**
     * Validation rule interface
     */
    @FunctionalInterface
    public interface ValidationRule {
        void validate();
        default String getFieldName() {
            return "unknown";
        }
    }
}
