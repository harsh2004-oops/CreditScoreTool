package com.creditscore.common.exception;

public class ReportGenerationException extends RuntimeException {
    public ReportGenerationException() { super("Report generation failed"); }
    public ReportGenerationException(String message) { super(message); }
    public ReportGenerationException(String message, Throwable cause) { super(message, cause); }
}
