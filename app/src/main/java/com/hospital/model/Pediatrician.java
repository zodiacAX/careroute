package com.hospital.model;

import java.util.List;

/**
 * Specialized Doctor subclass for Pediatrics with strict age-group eligibility rules
 * and child-welfare subsidy coverage.
 */
public class Pediatrician extends Doctor {
    private final int maxPatientAge;
    private final boolean neonatalCertified;

    public Pediatrician(
            String doctorId,
            String name,
            double consultationFee,
            int yearsExperience,
            List<String> initialSlots,
            int maxPatientAge,
            boolean neonatalCertified
    ) {
        super(doctorId, name, Department.PEDIATRICS, consultationFee, yearsExperience, initialSlots);
        this.maxPatientAge = maxPatientAge;
        this.neonatalCertified = neonatalCertified;
    }

    public int getMaxPatientAge() {
        return maxPatientAge;
    }

    public boolean isNeonatalCertified() {
        return neonatalCertified;
    }

    @Override
    public double calculateGrossFee(Patient patient) {
        double fee = getConsultationFee();
        if (patient.getAge() <= 2 && neonatalCertified) {
            fee += 20.0; // Infant developmental & neonatal monitoring
        }
        if (patient.getSeverityLevel() == SeverityLevel.EMERGENCY) {
            fee += 55.0; // Pediatric emergency airway & hydration bay
        }
        return fee;
    }

    @Override
    protected double applySubsidy(double grossFee, Patient patient) {
        // Government maternal/infant welfare waiver for infants under 2 years
        if (patient.getAge() <= 2 && patient.getSubsidyCategory() == SubsidyCategory.BPL) {
            return 0.0;
        }
        return super.applySubsidy(grossFee, patient);
    }

    @Override
    public boolean canTreat(Patient patient) {
        if (patient.getAge() > maxPatientAge) {
            return false;
        }
        if (patient.getAge() < 1 && !neonatalCertified) {
            return false;
        }
        return true;
    }

    @Override
    public String getEligibilityReason(Patient patient) {
        if (patient.getAge() > maxPatientAge) {
            return "Ineligible: Patient age (" + patient.getAge() + ") exceeds pediatric limit (" + maxPatientAge + ").";
        }
        if (patient.getAge() < 1 && !neonatalCertified) {
            return "Ineligible: Infant under 1 requires neonatal-certified pediatrician.";
        }
        return "Eligible under pediatric age rule (<= " + maxPatientAge + " yrs).";
    }

    @Override
    public String getConsultationProtocol() {
        return "Pediatric Growth & Immunization Review -> Age-Calibrated Vitals"
                + (neonatalCertified ? " -> Neonatal Reflex & Hydration Check" : "")
                + " -> Guardian Care Plan.";
    }

    @Override
    public String getSpecialtyCapabilities() {
        return "Age Limit: <= " + maxPatientAge + " yrs | Neonatal Certified: "
                + (neonatalCertified ? "Yes" : "No");
    }

    @Override
    public String displayDetails() {
        return super.displayDetails()
                + "\n  Age Eligibility: 0 - " + maxPatientAge + " years"
                + " | Neonatal Certified: " + (neonatalCertified ? "Yes" : "No");
    }
}
