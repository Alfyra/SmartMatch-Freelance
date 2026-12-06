package com.smartmatch.exception;

/** Dilempar saat data input atau aturan bisnis dilanggar (unchecked). */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
