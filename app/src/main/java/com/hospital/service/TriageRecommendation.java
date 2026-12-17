package com.hospital.service;

import com.hospital.model.Department;

/**
 * Result of automated clinical triage routing.
 */
public class TriageRecommendation {
    private final Department recommendedDepartment;
    private final String rationale;
    private final String urgencyNote;

    public TriageRecommendation(Department recommendedDepartment, String rationale, String urgencyNote) {
        this.recommendedDepartment = recommendedDepartment;
        this.rationale = rationale;
        this.urgencyNote = urgencyNote;
    }

    public Department getRecommendedDepartment() {
        return recommendedDepartment;
    }

    public String getRationale() {
        return rationale;
    }

    public String getUrgencyNote() {
        return urgencyNote;
    }
}
