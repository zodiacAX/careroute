package com.hospital.model;

import java.util.List;

/**
 * Specialized Doctor subclass for Dermatology with dermoscopy & allergy patch-testing.
 */
public class Dermatologist extends Doctor {
    private final boolean dermoscopyEnabled;
    private final boolean allergyPatchTesting;

    public Dermatologist(
            String doctorId,
            String name,
            double consultationFee,
            int yearsExperience,
            List<String> initialSlots,
            boolean dermoscopyEnabled,
            boolean allergyPatchTesting
    ) {
        super(doctorId, name, Department.DERMATOLOGY, consultationFee, yearsExperience, initialSlots);
        this.dermoscopyEnabled = dermoscopyEnabled;
        this.allergyPatchTesting = allergyPatchTesting;
    }

    public boolean isDermoscopyEnabled() {
        return dermoscopyEnabled;
    }

    public boolean hasAllergyPatchTesting() {
        return allergyPatchTesting;
    }

    @Override
    public double calculateGrossFee(Patient patient) {
        double fee = getConsultationFee();
        String symptom = patient.getPrimarySymptom().toLowerCase();
        if (dermoscopyEnabled && (symptom.contains("mole") || symptom.contains("lesion") || symptom.contains("spot"))) {
            fee += 30.0; // Digital dermoscopy imaging
        }
        if (patient.getSeverityLevel() == SeverityLevel.EMERGENCY) {
            fee += 50.0; // Acute anaphylaxis / severe reaction triage
        }
        return fee;
    }

    @Override
    public boolean canTreat(Patient patient) {
        return true;
    }

    @Override
    public String getEligibilityReason(Patient patient) {
        return "Eligible for dermatological evaluation"
                + (dermoscopyEnabled ? " with digital dermoscopy." : ".");
    }

    @Override
    public String getConsultationProtocol() {
        return "Cutaneous Lesion Mapping"
                + (dermoscopyEnabled ? " -> High-Res Dermoscopy" : "")
                + (allergyPatchTesting ? " -> Allergy Patch Screening" : "")
                + " -> Topical/Systemic Regimen.";
    }

    @Override
    public String getSpecialtyCapabilities() {
        return "Dermoscopy: " + (dermoscopyEnabled ? "Yes" : "No")
                + " | Patch Testing: " + (allergyPatchTesting ? "Yes" : "No");
    }

    @Override
    public String displayDetails() {
        return super.displayDetails()
                + "\n  Digital Dermoscopy: " + (dermoscopyEnabled ? "Available" : "No")
                + " | Allergy Patch Lab: " + (allergyPatchTesting ? "Available" : "No");
    }
}
