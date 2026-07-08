package ru.bauman.orbitamarket.payments.exception;

import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AccountAlreadyExistsException.class)
    public ResponseEntity<Map<String, Object>> handleAccountAlreadyExists(
        AccountAlreadyExistsException ex
    ) {
        return buildResponse(
            HttpStatus.CONFLICT,
            "ACCOUNT_ALREADY_EXISTS",
            ex.getMessage()
        );
    }

    @ExceptionHandler(InvalidAmountException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidAmount(
        InvalidAmountException ex
    ) {
        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "INVALID_AMOUNT",
            ex.getMessage()
        );
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleAccountNotFound(
        AccountNotFoundException ex
    ) {
        return buildResponse(
            HttpStatus.NOT_FOUND,
            "ACCOUNT_NOT_FOUND",
            ex.getMessage()
        );
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<Map<String, Object>> handleInsufficientFunds(
        InsufficientFundsException ex
    ) {
        return buildResponse(
            HttpStatus.CONFLICT,
            "INSUFFICIENT_FUNDS",
            ex.getMessage()
        );
    }

    @ExceptionHandler(MissingUserIdException.class)
    public ResponseEntity<Map<String, Object>> handleMissingUserId(
        MissingUserIdException ex
    ) {
        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "MISSING_USER_ID",
            ex.getMessage()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralException(
        Exception ex
    ) {
        return buildResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "INTERNAL_ERROR",
            "An unexpected error occurred"
        );
    }

    private ResponseEntity<Map<String, Object>> buildResponse(
        HttpStatus status,
        String error,
        String message
    ) {
        return ResponseEntity.status(status).body(
            Map.of(
                "error",
                error,
                "message",
                message,
                "timestamp",
                Instant.now().toString()
            )
        );
    }
}
