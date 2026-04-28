package com.atm.exception;

/**
 * Custom exception for ATM operations
 */
public class AtmException extends RuntimeException {

    public AtmException(String message) {
        super(message);
    }

    public AtmException(String message, Throwable cause) {
        super(message, cause);
    }
}