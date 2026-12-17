package com.hospital.model;

/**
 * Represents clinical triage severity levels for patient routing and fee/priority calculation.
 */
public enum SeverityLevel {
    LOW("Low", 1, "Routine outpatient consultation"),
    MEDIUM("Medium", 2, "Priority same-day assessment"),
    EMERGENCY("Emergency", 3, "Immediate critical triage dispatch");

    private final String displayName;
    private final int priorityRank;
    private final String description;

    SeverityLevel(String displayName, int priorityRank, String description) {
        this.displayName = displayName;
        this.priorityRank = priorityRank;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getPriorityRank() {
        return priorityRank;
    }

    public String getDescription() {
        return description;
    }

    public static SeverityLevel fromInput(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Severity level cannot be empty.");
        }
        String normalized = input.trim().toUpperCase();
        if ("1".equals(normalized) || "LOW".equals(normalized)) {
            return LOW;
        }
        if ("2".equals(normalized) || "MEDIUM".equals(normalized) || "MED".equals(normalized)) {
            return MEDIUM;
        }
        if ("3".equals(normalized) || "EMERGENCY".equals(normalized) || "HIGH".equals(normalized)) {
            return EMERGENCY;
        }
        throw new IllegalArgumentException("Unsupported severity level: " + input);
    }
}
