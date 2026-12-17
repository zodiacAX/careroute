package com.hospital.model;

/**
 * Encapsulated domain model representing a government hospital patient undergoing triage and booking.
 */
public class Patient {
    private String patientId;
    private String name;
    private int age;
    private String gender;
    private String primarySymptom;
    private String conditionCategory;
    private SeverityLevel severityLevel;
    private String preferredSlot;
    private SubsidyCategory subsidyCategory;

    public Patient(
            String patientId,
            String name,
            int age,
            String gender,
            String primarySymptom,
            String conditionCategory,
            SeverityLevel severityLevel,
            String preferredSlot
    ) {
        this(
                patientId,
                name,
                age,
                gender,
                primarySymptom,
                conditionCategory,
                severityLevel,
                preferredSlot,
                age >= 60 ? SubsidyCategory.SENIOR_CITIZEN : SubsidyCategory.GENERAL
        );
    }

    public Patient(
            String patientId,
            String name,
            int age,
            String gender,
            String primarySymptom,
            String conditionCategory,
            SeverityLevel severityLevel,
            String preferredSlot,
            SubsidyCategory subsidyCategory
    ) {
        setPatientId(patientId);
        setName(name);
        setAge(age);
        setGender(gender);
        setPrimarySymptom(primarySymptom);
        setConditionCategory(conditionCategory);
        setSeverityLevel(severityLevel);
        setPreferredSlot(preferredSlot);
        setSubsidyCategory(subsidyCategory);
    }

    public String getPatientId() {
        return patientId;
    }

    public final void setPatientId(String patientId) {
        if (patientId == null || patientId.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient ID cannot be blank.");
        }
        this.patientId = patientId.trim();
    }

    public String getName() {
        return name;
    }

    public final void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient name cannot be blank.");
        }
        this.name = name.trim();
    }

    public int getAge() {
        return age;
    }

    public final void setAge(int age) {
        if (age < 0 || age > 120) {
            throw new IllegalArgumentException("Patient age must be between 0 and 120.");
        }
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public final void setGender(String gender) {
        if (gender == null || gender.trim().isEmpty()) {
            throw new IllegalArgumentException("Patient gender cannot be blank.");
        }
        this.gender = gender.trim();
    }

    public String getPrimarySymptom() {
        return primarySymptom;
    }

    public final void setPrimarySymptom(String primarySymptom) {
        if (primarySymptom == null || primarySymptom.trim().isEmpty()) {
            throw new IllegalArgumentException("Primary symptom cannot be blank.");
        }
        this.primarySymptom = primarySymptom.trim();
    }

    public String getConditionCategory() {
        return conditionCategory;
    }

    public final void setConditionCategory(String conditionCategory) {
        this.conditionCategory = (conditionCategory == null || conditionCategory.trim().isEmpty())
                ? "General"
                : conditionCategory.trim();
    }

    public SeverityLevel getSeverityLevel() {
        return severityLevel;
    }

    public final void setSeverityLevel(SeverityLevel severityLevel) {
        if (severityLevel == null) {
            throw new IllegalArgumentException("Severity level is required.");
        }
        this.severityLevel = severityLevel;
    }

    public String getPreferredSlot() {
        return preferredSlot;
    }

    public final void setPreferredSlot(String preferredSlot) {
        if (preferredSlot == null || preferredSlot.trim().isEmpty()) {
            throw new IllegalArgumentException("Preferred slot cannot be blank.");
        }
        this.preferredSlot = preferredSlot.trim();
    }

    public SubsidyCategory getSubsidyCategory() {
        return subsidyCategory;
    }

    public final void setSubsidyCategory(SubsidyCategory subsidyCategory) {
        this.subsidyCategory = subsidyCategory == null ? SubsidyCategory.GENERAL : subsidyCategory;
    }

    @Override
    public String toString() {
        return String.format("%s (%s, %dy, %s, %s) | Symptom: %s [%s] | Slot: %s",
                name, patientId, age, gender, subsidyCategory.getShortCode(),
                primarySymptom, severityLevel.getDisplayName(), preferredSlot);
    }
}
