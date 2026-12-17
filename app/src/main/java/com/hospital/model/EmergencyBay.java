package com.hospital.model;

/**
 * Represents a rapid-response emergency trauma bay in the government hospital triage wing.
 */
public class EmergencyBay {
    private final String bayId;
    private final String bayName;
    private boolean occupied;
    private String assignedBookingId;

    public EmergencyBay(String bayId, String bayName) {
        this.bayId = bayId;
        this.bayName = bayName;
        this.occupied = false;
        this.assignedBookingId = null;
    }

    public String getBayId() {
        return bayId;
    }

    public String getBayName() {
        return bayName;
    }

    public boolean isOccupied() {
        return occupied;
    }

    public String getAssignedBookingId() {
        return assignedBookingId;
    }

    public synchronized boolean occupy(String bookingId) {
        if (occupied) {
            return false;
        }
        this.occupied = true;
        this.assignedBookingId = bookingId;
        return true;
    }

    public synchronized void release() {
        this.occupied = false;
        this.assignedBookingId = null;
    }
}
