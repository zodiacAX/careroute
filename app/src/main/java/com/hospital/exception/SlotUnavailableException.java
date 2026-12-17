package com.hospital.exception;

/**
 * Thrown when a requested doctor time slot is missing, already booked, or invalid.
 */
public class SlotUnavailableException extends Exception {
    private final String doctorId;
    private final String requestedSlot;

    public SlotUnavailableException(String doctorId, String requestedSlot, String message) {
        super(message);
        this.doctorId = doctorId;
        this.requestedSlot = requestedSlot;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getRequestedSlot() {
        return requestedSlot;
    }
}
