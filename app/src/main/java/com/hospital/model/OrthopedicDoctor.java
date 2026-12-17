package com.hospital.model;

import java.util.List;

/**
 * Specialized Doctor subclass for Orthopedics with digital X-ray & joint mobility protocols.
 */
public class OrthopedicDoctor extends Doctor {
    private final boolean xrayLabAccess;
    private final String jointMobilityFocus;

    public OrthopedicDoctor(
            String doctorId,
            String name,
            double consultationFee,
            int yearsExperience,
            List<String> initialSlots,
            boolean xrayLabAccess,
            String jointMobilityFocus
    ) {
        super(doctorId, name, Department.ORTHOPEDICS, consultationFee, yearsExperience, initialSlots);
        this.xrayLabAccess = xrayLabAccess;
        this.jointMobilityFocus = jointMobilityFocus;
    }

    public boolean hasXrayLabAccess() {
        return xrayLabAccess;
    }

    public String getJointMobilityFocus() {
        return jointMobilityFocus;
    }

    @Override
    public double calculateGrossFee(Patient patient) {
        double fee = getConsultationFee();
        if (xrayLabAccess && (patient.getSeverityLevel() == SeverityLevel.MEDIUM
                || patient.getSeverityLevel() == SeverityLevel.EMERGENCY)) {
            fee += 40.0; // Digital musculoskeletal X-ray & immobilization kit
        }
        if (patient.getSeverityLevel() == SeverityLevel.EMERGENCY) {
            fee += 65.0; // Acute trauma splinting surcharge
        }
        return fee;
    }

    @Override
    public boolean canTreat(Patient patient) {
        return true;
    }

    @Override
    public String getEligibilityReason(Patient patient) {
        return "Eligible for orthopedic & joint mobility assessment (" + jointMobilityFocus + ").";
    }

    @Override
    public String getConsultationProtocol() {
        return "Range-of-Motion Screening"
                + (xrayLabAccess ? " -> Digital X-Ray Imaging" : "")
                + " -> Fracture/Ligament Stabilization & Rehab Plan.";
    }

    @Override
    public String getSpecialtyCapabilities() {
        return "Focus: " + jointMobilityFocus + " | X-Ray Lab: " + (xrayLabAccess ? "On-site" : "Referral");
    }

    @Override
    public String displayDetails() {
        return super.displayDetails()
                + "\n  Joint Mobility Focus: " + jointMobilityFocus
                + " | Digital X-Ray Suite: " + (xrayLabAccess ? "Yes" : "No");
    }
}
