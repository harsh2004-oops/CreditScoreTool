package com.creditscore.common.exception;

public class UnauthorizedAccessException extends RuntimeException {
    public UnauthorizedAccessException() { super("Access denied"); }
    public UnauthorizedAccessException(String message) { super(message); }
    public UnauthorizedAccessException(String message, Throwable cause) { super(message, cause); }
}
