package com.creditscore.common.exception;

public class ExternalApiIntegrationException extends RuntimeException {
    public ExternalApiIntegrationException() { super("External API integration failed"); }
    public ExternalApiIntegrationException(String message) { super(message); }
    public ExternalApiIntegrationException(String message, Throwable cause) { super(message, cause); }
}
