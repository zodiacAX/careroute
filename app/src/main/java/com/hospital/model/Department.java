package com.hospital.model;

/**
 * Supported hospital departments for triage routing and specialist assignment.
 */
public enum Department {
    CARDIOLOGY("Cardiology", "CARD-W2", "Heart rhythm, chest pain, and vascular care"),
    ORTHOPEDICS("Orthopedics", "ORTH-B1", "Bones, joints, fractures, and mobility"),
    GENERAL_MEDICINE("General Medicine", "GENM-A1", "Primary care, fever, respiratory & chronic triage"),
    DERMATOLOGY("Dermatology", "DERM-C3", "Skin lesions, rashes, allergies, and dermoscopy"),
    PEDIATRICS("Pediatrics", "PEDI-N1", "Infant, child, and adolescent care (ages 0-17)");

    private final String displayName;
    private final String wingCode;
    private final String clinicalScope;

    Department(String displayName, String wingCode, String clinicalScope) {
        this.displayName = displayName;
        this.wingCode = wingCode;
        this.clinicalScope = clinicalScope;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getWingCode() {
        return wingCode;
    }

    public String getClinicalScope() {
        return clinicalScope;
    }

    public static Department fromInput(String input) {
        if (input == null || input.trim().isEmpty()) {
            throw new IllegalArgumentException("Department cannot be empty.");
        }
        String normalized = input.trim().toUpperCase().replace(" ", "_").replace("-", "_");
        for (Department dept : values()) {
            if (dept.name().equals(normalized) || dept.displayName.toUpperCase().replace(" ", "_").equals(normalized)) {
                return dept;
            }
        }
        throw new IllegalArgumentException("Unknown department: " + input);
    }
}
