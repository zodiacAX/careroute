package com.hospital.model;

/**
 * Government hospital subsidized fee tiers applied polymorphically by Doctor subclasses.
 */
public enum SubsidyCategory {
    GENERAL("General OPD", "GEN", "Standard Govt OPD Parchee (Rs. 40–150 tariff)"),
    BPL("BPL Welfare (PM-JAY)", "BPL", "BPL / Ayushman Bharat — 100% free OPD & emergency care"),
    SENIOR_CITIZEN("Senior Citizen", "SNR", "50% specialist subsidy; free routine General OPD"),
    GOVT_STAFF("CGHS / Govt Staff", "CGHS", "80% CGHS & state govt medical coverage");

    private final String displayName;
    private final String shortCode;
    private final String policyDescription;

    SubsidyCategory(String displayName, String shortCode, String policyDescription) {
        this.displayName = displayName;
        this.shortCode = shortCode;
        this.policyDescription = policyDescription;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getPolicyDescription() {
        return policyDescription;
    }

    public static SubsidyCategory fromInput(String input) {
        if (input == null || input.trim().isEmpty()) {
            return GENERAL;
        }
        String norm = input.trim().toUpperCase().replace(" ", "_").replace("-", "_");
        if ("1".equals(norm) || "GENERAL".equals(norm) || "GEN".equals(norm)) {
            return GENERAL;
        }
        if ("2".equals(norm) || "BPL".equals(norm) || "PMJAY".equals(norm) || "AYUSHMAN".equals(norm)) {
            return BPL;
        }
        if ("3".equals(norm) || "SENIOR".equals(norm) || "SENIOR_CITIZEN".equals(norm) || "SNR".equals(norm)) {
            return SENIOR_CITIZEN;
        }
        if ("4".equals(norm) || "STAFF".equals(norm) || "GOVT_STAFF".equals(norm) || "STF".equals(norm) || "CGHS".equals(norm)) {
            return GOVT_STAFF;
        }
        throw new IllegalArgumentException("Unknown subsidy tier: " + input);
    }
}
