package com.haiilo.checkout.api;

import com.haiilo.checkout.api.generated.model.ErrorResponse;
import com.haiilo.checkout.common.error.CheckoutDomainException;
import com.haiilo.checkout.common.error.CheckoutErrorCode;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MissingRequestCookieException;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final String CODE_INVALID_REQUEST = "INVALID_REQUEST";
    private static final Map<String, ValidationMapping> VALIDATION_MAPPINGS = Map.of(
            "qty", new ValidationMapping(CheckoutErrorCode.INVALID_QUANTITY, "Quantity must be greater than zero")
    );

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        return handleValidationErrors(ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new ValidationFailure(error.getField(), error.getDefaultMessage())));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        return handleValidationErrors(ex.getConstraintViolations().stream()
                .map(violation -> new ValidationFailure(normalizeFieldName(violation.getPropertyPath().toString()),
                        violation.getMessage())));
    }

    @ExceptionHandler(CheckoutDomainException.class)
    public ResponseEntity<ErrorResponse> handleDomainException(CheckoutDomainException ex) {
        return build(ex.errorCode().status(), ex.code(), ex.getMessage());
    }

    @ExceptionHandler(MissingRequestCookieException.class)
    public ResponseEntity<ErrorResponse> handleMissingCookie(MissingRequestCookieException ex) {
        return build(CheckoutErrorCode.SESSION_NOT_FOUND.status(),
                CheckoutErrorCode.SESSION_NOT_FOUND.code(),
                "Session cookie '%s' is required".formatted(ex.getCookieName()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        String message = Optional.ofNullable(ex.getMessage()).orElse("Invalid request");
        return build(HttpStatus.BAD_REQUEST, CODE_INVALID_REQUEST, message);
    }

    private ResponseEntity<ErrorResponse> build(HttpStatus status, String code, String message) {
        ErrorResponse body = new ErrorResponse();
        body.setCode(code);
        body.setMessage(message);
        return ResponseEntity.status(status).body(body);
    }

    private ResponseEntity<ErrorResponse> handleValidationErrors(Stream<ValidationFailure> failures) {
        ValidationFailure first = failures.findFirst().orElse(null);
        if (first == null) {
            return build(HttpStatus.BAD_REQUEST, CODE_INVALID_REQUEST, "Request validation failed");
        }

        String field = normalizeFieldName(first.field());
        ValidationMapping mapping = VALIDATION_MAPPINGS.get(field);
        if (mapping != null) {
            String message = mapping.message() != null
                    ? mapping.message()
                    : defaultValidationMessage(field, first.message());
            return build(mapping.errorCode().status(), mapping.errorCode().code(), message);
        }

        String message = defaultValidationMessage(field, first.message());
        return build(HttpStatus.BAD_REQUEST, CODE_INVALID_REQUEST, message);
    }

    private String defaultValidationMessage(String field, String violationMessage) {
        if (violationMessage == null || violationMessage.isBlank()) {
            return "Request payload validation failed";
        }
        if (field == null || field.isBlank()) {
            return violationMessage;
        }
        return "Field '%s' %s".formatted(field, violationMessage);
    }

    private static String normalizeFieldName(String rawField) {
        if (rawField == null || rawField.isBlank()) {
            return rawField;
        }
        int lastDot = rawField.lastIndexOf('.');
        if (lastDot >= 0 && lastDot + 1 < rawField.length()) {
            return rawField.substring(lastDot + 1);
        }
        return rawField;
    }

    private record ValidationFailure(String field, String message) { }

    private record ValidationMapping(CheckoutErrorCode errorCode, String message) { }
}
