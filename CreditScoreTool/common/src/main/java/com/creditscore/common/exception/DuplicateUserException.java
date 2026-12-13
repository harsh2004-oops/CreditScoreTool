package com.creditscore.common.exception;

public class DuplicateUserException extends RuntimeException {
    public DuplicateUserException() { super("User already exists"); }
    public DuplicateUserException(String message) { super(message); }
    public DuplicateUserException(String message, Throwable cause) { super(message, cause); }
}
