package com.hospital.exception;

/**
 * Thrown when booking validation fails (e.g., ineligible age/department, missing patient, or duplicate cancellation).
 */
public class InvalidBookingException extends Exception {
    public InvalidBookingException(String message) {
        super(message);
    }

    public InvalidBookingException(String message, Throwable cause) {
        super(message, cause);
    }
}
