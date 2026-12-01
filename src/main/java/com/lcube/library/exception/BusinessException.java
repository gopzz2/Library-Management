package com.lcube.library.exception;

// Used for rule violations, e.g. "No copies available"
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
