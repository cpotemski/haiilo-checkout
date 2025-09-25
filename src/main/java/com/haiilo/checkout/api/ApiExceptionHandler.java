package com.haiilo.checkout.api;

import com.haiilo.checkout.api.generated.model.ErrorResponse;
import com.haiilo.checkout.cart.ProductNotInCartException;
import com.haiilo.checkout.product.UnknownProductException;
import com.haiilo.checkout.session.SessionNotFoundException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Optional;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final String CODE_INVALID_QUANTITY = "INVALID_QUANTITY";
    private static final String CODE_INVALID_REQUEST = "INVALID_REQUEST";
    private static final String CODE_UNKNOWN_PRODUCT = "UNKNOWN_PRODUCT";
    private static final String CODE_SESSION_NOT_FOUND = "SESSION_NOT_FOUND";
    private static final String CODE_PRODUCT_NOT_IN_CART = "PRODUCT_NOT_IN_CART";
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        Optional<FieldError> quantityError = ex.getBindingResult().getFieldErrors().stream()
                .filter(error -> "qty".equals(error.getField()))
                .findFirst();

        if (quantityError.isPresent()) {
            return build(HttpStatus.BAD_REQUEST, CODE_INVALID_QUANTITY, quantityError.get().getDefaultMessage());
        }

        FieldError first = ex.getBindingResult().getFieldErrors().stream().findFirst().orElse(null);
        String message = first != null ? first.getDefaultMessage() : "Request payload validation failed";
        return build(HttpStatus.BAD_REQUEST, CODE_INVALID_REQUEST, message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        Optional<ConstraintViolation<?>> quantityViolation = ex.getConstraintViolations().stream()
                .filter(violation -> violation.getPropertyPath().toString().endsWith("qty"))
                .findFirst();

        if (quantityViolation.isPresent()) {
            return build(HttpStatus.BAD_REQUEST, CODE_INVALID_QUANTITY, quantityViolation.get().getMessage());
        }

        ConstraintViolation<?> first = ex.getConstraintViolations().stream().findFirst().orElse(null);
        String message = first != null ? first.getMessage() : "Constraint violation";
        return build(HttpStatus.BAD_REQUEST, CODE_INVALID_REQUEST, message);
    }

    @ExceptionHandler(UnknownProductException.class)
    public ResponseEntity<ErrorResponse> handleUnknownProduct(UnknownProductException ex) {
        return build(HttpStatus.NOT_FOUND, CODE_UNKNOWN_PRODUCT, ex.getMessage());
    }

    @ExceptionHandler(ProductNotInCartException.class)
    public ResponseEntity<ErrorResponse> handleProductNotInCart(ProductNotInCartException ex) {
        return build(HttpStatus.NOT_FOUND, CODE_PRODUCT_NOT_IN_CART, ex.getMessage());
    }

    @ExceptionHandler(SessionNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleSessionNotFound(SessionNotFoundException ex) {
        return build(HttpStatus.UNAUTHORIZED, CODE_SESSION_NOT_FOUND, ex.getMessage());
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
