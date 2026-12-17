package com.hospital.service;

import com.hospital.model.Department;
import com.hospital.model.Patient;
import com.hospital.model.SeverityLevel;

import java.util.Locale;

/**
 * Automated clinical triage router that assigns/recommends a Department
 * based on patient age, symptom keywords, condition category, and severity level.
 */
public class DepartmentTriageService {

    /**
     * Recommends a department using the full Patient object.
     */
    public TriageRecommendation recommendDepartment(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null.");
        }
        return recommendDepartment(
                patient.getPrimarySymptom(),
                patient.getConditionCategory(),
                patient.getAge(),
                patient.getSeverityLevel()
        );
    }

    /**
     * Overloaded triage recommendation method accepting raw symptom, age, and severity inputs.
     */
    public TriageRecommendation recommendDepartment(
            String primarySymptom,
            int age,
            SeverityLevel severityLevel
    ) {
        return recommendDepartment(primarySymptom, "", age, severityLevel);
    }

    /**
     * Overloaded triage recommendation method accepting symptom, category, age, and severity.
     */
    public TriageRecommendation recommendDepartment(
            String primarySymptom,
            String conditionCategory,
            int age,
            SeverityLevel severityLevel
    ) {
        String combined = ((primarySymptom == null ? "" : primarySymptom) + " "
                + (conditionCategory == null ? "" : conditionCategory)).toLowerCase(Locale.US);

        String urgencyNote = severityLevel == SeverityLevel.EMERGENCY
                ? "CRITICAL: Immediate priority triage bay escalation recommended."
                : (severityLevel == SeverityLevel.MEDIUM
                ? "PRIORITY: Same-day specialist evaluation recommended."
                : "ROUTINE: Standard outpatient queue assignment.");

        // 1. Acute cardiac indicators override age-based defaults
        if (containsAny(combined, "chest pain", "palpitation", "heart", "cardiac",
                "shortness of breath", "hypertension", "bp", "arrhythmia", "angina", "ghabrahat", "seene")) {
            return new TriageRecommendation(
                    Department.CARDIOLOGY,
                    "Cardiac/vascular symptom keywords detected (\"" + safeText(primarySymptom) + "\").",
                    urgencyNote
            );
        }

        // 2. Musculoskeletal / orthopedic indicators
        if (containsAny(combined, "fracture", "bone", "joint", "knee", "ankle", "back pain",
                "sprain", "shoulder", "spine", "dislocation", "swelling", "mobility", "ortho", "haddi", "ghutna", "kamar")) {
            return new TriageRecommendation(
                    Department.ORTHOPEDICS,
                    "Musculoskeletal/joint symptom keywords detected (\"" + safeText(primarySymptom) + "\").",
                    urgencyNote
            );
        }

        // 3. Dermatological indicators
        if (containsAny(combined, "rash", "skin", "itch", "eczema", "acne", "mole",
                "lesion", "hives", "allergy", "psoriasis", "burn", "derma", "khujli", "daane")) {
            return new TriageRecommendation(
                    Department.DERMATOLOGY,
                    "Cutaneous/dermatology symptom keywords detected (\"" + safeText(primarySymptom) + "\").",
                    urgencyNote
            );
        }

        // 4. Pediatric age-based routing (under 18 without adult-specific trauma/cardiac override)
        if (age < 18) {
            return new TriageRecommendation(
                    Department.PEDIATRICS,
                    "Patient age (" + age + " yrs) meets pediatric routing rule (< 18 years).",
                    urgencyNote
            );
        }

        // 5. Fallback to General Medicine for systemic, respiratory, fever, or unclassified symptoms
        String reason = severityLevel == SeverityLevel.EMERGENCY
                ? "Unclassified emergency symptom routed to General Medicine acute stabilization."
                : "Primary care & internal medicine triage match for \"" + safeText(primarySymptom) + "\".";
        return new TriageRecommendation(
                Department.GENERAL_MEDICINE,
                reason,
                urgencyNote
        );
    }

    private boolean containsAny(String source, String... keywords) {
        for (String keyword : keywords) {
            if (source.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private String safeText(String text) {
        return text == null ? "" : text.trim();
    }
}
