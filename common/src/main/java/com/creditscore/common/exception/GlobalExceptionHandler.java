package com.creditscore.common.exception;

import com.creditscore.common.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/** Centralised exception handling: one place that turns exceptions into consistent JSON errors. */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorResponse(status.value(), status.getReasonPhrase(), message));
    }

    @ExceptionHandler({UserNotFoundException.class, CreditScoreNotFoundException.class})
    public ResponseEntity<ErrorResponse> notFound(RuntimeException ex) { return build(HttpStatus.NOT_FOUND, ex.getMessage()); }

    @ExceptionHandler({UnauthorizedAccessException.class, AccessDeniedException.class})
    public ResponseEntity<ErrorResponse> forbidden(RuntimeException ex) { return build(HttpStatus.FORBIDDEN, ex.getMessage()); }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> badCredentials(BadCredentialsException ex) { return build(HttpStatus.UNAUTHORIZED, ex.getMessage()); }

    @ExceptionHandler(DuplicateUserException.class)
    public ResponseEntity<ErrorResponse> duplicate(DuplicateUserException ex) { return build(HttpStatus.CONFLICT, ex.getMessage()); }

    @ExceptionHandler(ExternalApiIntegrationException.class)
    public ResponseEntity<ErrorResponse> externalApi(ExternalApiIntegrationException ex) { return build(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage()); }

    @ExceptionHandler(ReportGenerationException.class)
    public ResponseEntity<ErrorResponse> report(ReportGenerationException ex) { return build(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage()); }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + " " + e.getDefaultMessage()).collect(Collectors.joining("; "));
        return build(HttpStatus.BAD_REQUEST, msg);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> unreadable(HttpMessageNotReadableException ex) { return build(HttpStatus.BAD_REQUEST, "Malformed request body"); }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> unexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error");
    }
}
