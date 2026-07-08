package ru.bauman.orbitamarket.payments.exception;

public class MissingUserIdException extends RuntimeException {
    public MissingUserIdException(String message) {
        super(message);
    }
}
