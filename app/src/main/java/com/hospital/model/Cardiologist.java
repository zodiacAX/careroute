package com.hospital.model;

import java.util.List;

/**
 * Specialized Doctor subclass for Cardiology with ECG & stress-test diagnostic capabilities.
 */
public class Cardiologist extends Doctor {
    private final boolean ecgSupported;
    private final boolean stressTestSupported;
    private final String subSpecialty;

    public Cardiologist(
            String doctorId,
            String name,
            double consultationFee,
            int yearsExperience,
            List<String> initialSlots,
            boolean ecgSupported,
            boolean stressTestSupported,
            String subSpecialty
    ) {
        super(doctorId, name, Department.CARDIOLOGY, consultationFee, yearsExperience, initialSlots);
        this.ecgSupported = ecgSupported;
        this.stressTestSupported = stressTestSupported;
        this.subSpecialty = subSpecialty;
    }

    public boolean isEcgSupported() {
        return ecgSupported;
    }

    public boolean isStressTestSupported() {
        return stressTestSupported;
    }

    public String getSubSpecialty() {
        return subSpecialty;
    }

    @Override
    public double calculateGrossFee(Patient patient) {
        double fee = getConsultationFee();
        if (ecgSupported && patient.getSeverityLevel() != SeverityLevel.LOW) {
            fee += 45.0; // On-site 12-lead ECG screening
        }
        if (patient.getSeverityLevel() == SeverityLevel.EMERGENCY) {
            fee += 85.0; // Rapid cardiac telemetry readiness
        } else if (patient.getSeverityLevel() == SeverityLevel.MEDIUM) {
            fee += 25.0;
        }
        return fee;
    }

    @Override
    public boolean canTreat(Patient patient) {
        if (patient.getAge() < 10 && patient.getSeverityLevel() != SeverityLevel.EMERGENCY) {
            return false;
        }
        return true;
    }

    @Override
    public String getEligibilityReason(Patient patient) {
        if (!canTreat(patient)) {
            return "Patients under 10 (non-emergency) require Pediatric Cardiology review.";
        }
        return "Cleared for cardiac consultation" + (ecgSupported ? " with 12-lead ECG." : ".");
    }

    @Override
    public String getConsultationProtocol() {
        return "Vitals + BP Bilateral Check"
                + (ecgSupported ? " -> 12-Lead ECG" : "")
                + (stressTestSupported ? " -> Exercise Stress Evaluation" : "")
                + " -> Lipid & Troponin Panel.";
    }

    @Override
    public String getSpecialtyCapabilities() {
        return subSpecialty
                + " | ECG: " + (ecgSupported ? "Yes" : "No")
                + " | Stress Test: " + (stressTestSupported ? "Yes" : "No");
    }

    @Override
    public String displayDetails() {
        return super.displayDetails()
                + "\n  Sub-specialty: " + subSpecialty
                + " | ECG Support: " + (ecgSupported ? "Available" : "Unavailable")
                + " | Stress Lab: " + (stressTestSupported ? "Available" : "Unavailable");
    }
}
