package com.creditscore.common.exception;

public class CreditScoreNotFoundException extends RuntimeException {
    public CreditScoreNotFoundException() { super("Credit score not found"); }
    public CreditScoreNotFoundException(String message) { super(message); }
    public CreditScoreNotFoundException(String message, Throwable cause) { super(message, cause); }
}
