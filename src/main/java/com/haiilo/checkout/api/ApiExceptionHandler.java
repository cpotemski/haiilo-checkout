package com.haiilo.checkout.api;

import com.haiilo.checkout.api.generated.model.ErrorResponse;
import com.haiilo.checkout.common.error.CheckoutDomainException;
import com.haiilo.checkout.common.error.CheckoutErrorCode;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MissingRequestCookieException;

import java.util.Optional;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final String CODE_INVALID_REQUEST = "INVALID_REQUEST";

    //TODO: not really happy with this part
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        FieldError first = ex.getBindingResult().getFieldErrors().stream().findFirst().orElse(null);
        if (first != null && "qty".equals(first.getField())) {
            return build(CheckoutErrorCode.INVALID_QUANTITY.status(), CheckoutErrorCode.INVALID_QUANTITY.code(),
                    "Quantity must be greater than zero");
        }
        String message = first != null
                ? "Field '%s' %s".formatted(first.getField(), first.getDefaultMessage())
                : "Request payload validation failed";
        return build(HttpStatus.BAD_REQUEST, CODE_INVALID_REQUEST, message);
    }

    //TODO: not really happy with this part
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        Optional<ConstraintViolation<?>> quantityViolation = ex.getConstraintViolations().stream()
                .filter(violation -> violation.getPropertyPath().toString().endsWith("qty"))
                .findFirst();
        if (quantityViolation.isPresent()) {
            return build(CheckoutErrorCode.INVALID_QUANTITY.status(), CheckoutErrorCode.INVALID_QUANTITY.code(),
                    "Quantity must be greater than zero");
        }

        ConstraintViolation<?> first = ex.getConstraintViolations().stream().findFirst().orElse(null);
        String message = first != null
                ? "%s %s".formatted(first.getPropertyPath(), first.getMessage())
                : "Constraint violation";
        return build(HttpStatus.BAD_REQUEST, CODE_INVALID_REQUEST, message);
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
}
