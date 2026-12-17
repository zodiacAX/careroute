package com.hospital.model;

import java.util.List;

/**
 * Specialized Doctor subclass for General Medicine handling primary OPD triage and chronic care.
 * Routine Low-severity visits for Senior Citizens are 100% waived under public health policy.
 */
public class GeneralPhysician extends Doctor {
    private final boolean teleConsultAvailable;
    private final boolean chronicCareCertified;

    public GeneralPhysician(
            String doctorId,
            String name,
            double consultationFee,
            int yearsExperience,
            List<String> initialSlots,
            boolean teleConsultAvailable,
            boolean chronicCareCertified
    ) {
        super(doctorId, name, Department.GENERAL_MEDICINE, consultationFee, yearsExperience, initialSlots);
        this.teleConsultAvailable = teleConsultAvailable;
        this.chronicCareCertified = chronicCareCertified;
    }

    public boolean isTeleConsultAvailable() {
        return teleConsultAvailable;
    }

    public boolean isChronicCareCertified() {
        return chronicCareCertified;
    }

    @Override
    public double calculateGrossFee(Patient patient) {
        double fee = getConsultationFee();
        if (patient.getSeverityLevel() == SeverityLevel.EMERGENCY) {
            fee += 45.0; // Immediate stabilization & rapid lab panel
        } else if (patient.getSeverityLevel() == SeverityLevel.MEDIUM) {
            fee += 15.0;
        }
        return fee;
    }

    @Override
    protected double applySubsidy(double grossFee, Patient patient) {
        if (patient.getSubsidyCategory() == SubsidyCategory.SENIOR_CITIZEN
                && patient.getSeverityLevel() == SeverityLevel.LOW) {
            return 0.0; // Free routine General OPD for senior citizens
        }
        return super.applySubsidy(grossFee, patient);
    }

    @Override
    public boolean canTreat(Patient patient) {
        return true;
    }

    @Override
    public String getEligibilityReason(Patient patient) {
        if (patient.getSubsidyCategory() == SubsidyCategory.SENIOR_CITIZEN
                && patient.getSeverityLevel() == SeverityLevel.LOW) {
            return "Eligible — Routine Senior General OPD fee waived (Rs. 0).";
        }
        return "Eligible for primary public internal medicine evaluation.";
    }

    @Override
    public String getConsultationProtocol() {
        return "Comprehensive Vitals & Fever/Infection Screen -> Metabolic Baseline"
                + (chronicCareCertified ? " -> Chronic Care Reconciliation" : "")
                + (teleConsultAvailable ? " (Tele-follow-up enabled)" : "") + ".";
    }

    @Override
    public String getSpecialtyCapabilities() {
        return "Tele-Consult: " + (teleConsultAvailable ? "Yes" : "No")
                + " | Chronic Care: " + (chronicCareCertified ? "Certified" : "Standard");
    }

    @Override
    public String displayDetails() {
        return super.displayDetails()
                + "\n  Tele-Follow-up: " + (teleConsultAvailable ? "Enabled" : "In-person only")
                + " | Chronic Care Certified: " + (chronicCareCertified ? "Yes" : "No");
    }
}
