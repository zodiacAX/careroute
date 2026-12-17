package com.hospital.model;

import com.hospital.exception.SlotUnavailableException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Abstract base class in the Doctor inheritance hierarchy.
 * Encapsulates common doctor attributes and slot management while defining polymorphic hooks
 * overridden by specialized government hospital medical subclasses.
 */
public abstract class Doctor {
    private final String doctorId;
    private final String name;
    private final Department department;
    private double consultationFee;
    private final int yearsExperience;
    private final List<String> allSlots;
    private final Set<String> availableSlots;
    private final Set<String> bookedSlots;

    protected Doctor(
            String doctorId,
            String name,
            Department department,
            double consultationFee,
            int yearsExperience,
            List<String> initialSlots
    ) {
        if (doctorId == null || doctorId.trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor ID cannot be blank.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Doctor name cannot be blank.");
        }
        if (department == null) {
            throw new IllegalArgumentException("Department is required.");
        }
        if (consultationFee < 0) {
            throw new IllegalArgumentException("Consultation fee cannot be negative.");
        }
        this.doctorId = doctorId.trim();
        this.name = name.trim();
        this.department = department;
        this.consultationFee = consultationFee;
        this.yearsExperience = Math.max(1, yearsExperience);
        this.allSlots = new ArrayList<String>();
        this.availableSlots = new LinkedHashSet<String>();
        this.bookedSlots = new LinkedHashSet<String>();
        if (initialSlots != null) {
            for (String slot : initialSlots) {
                if (slot != null && !slot.trim().isEmpty()) {
                    String trimmed = slot.trim();
                    this.allSlots.add(trimmed);
                    this.availableSlots.add(trimmed);
                }
            }
        }
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getName() {
        return name;
    }

    public Department getDepartment() {
        return department;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        if (consultationFee < 0) {
            throw new IllegalArgumentException("Consultation fee cannot be negative.");
        }
        this.consultationFee = consultationFee;
    }

    public int getYearsExperience() {
        return yearsExperience;
    }

    public List<String> getAllSlots() {
        return Collections.unmodifiableList(allSlots);
    }

    public List<String> getAvailableSlots() {
        return Collections.unmodifiableList(new ArrayList<String>(availableSlots));
    }

    public List<String> getBookedSlots() {
        return Collections.unmodifiableList(new ArrayList<String>(bookedSlots));
    }

    public boolean isSlotAvailable(String slot) {
        if (slot == null) {
            return false;
        }
        return availableSlots.contains(slot.trim());
    }

    public synchronized void bookSlot(String slot) throws SlotUnavailableException {
        if (slot == null || slot.trim().isEmpty()) {
            throw new SlotUnavailableException(doctorId, String.valueOf(slot), "Time slot cannot be empty.");
        }
        String normalized = slot.trim();
        if (!allSlots.contains(normalized)) {
            throw new SlotUnavailableException(
                    doctorId,
                    normalized,
                    name + " does not offer slot " + normalized + ". Available: " + availableSlots
            );
        }
        if (!availableSlots.contains(normalized)) {
            throw new SlotUnavailableException(
                    doctorId,
                    normalized,
                    "Slot " + normalized + " is already booked for " + name + "."
            );
        }
        availableSlots.remove(normalized);
        bookedSlots.add(normalized);
    }

    public synchronized boolean releaseSlot(String slot) {
        if (slot == null) {
            return false;
        }
        String normalized = slot.trim();
        if (bookedSlots.remove(normalized)) {
            availableSlots.add(normalized);
            return true;
        }
        return false;
    }

    /**
     * Gross clinical fee before government hospital subsidy waivers.
     */
    public abstract double calculateGrossFee(Patient patient);

    /**
     * Final payable fee after applying government hospital subsidy rules polymorphically.
     */
    public double calculateFee(Patient patient) {
        double gross = calculateGrossFee(patient);
        return applySubsidy(gross, patient);
    }

    /**
     * Hook allowing subclasses to customize government hospital subsidy waivers.
     */
    protected double applySubsidy(double grossFee, Patient patient) {
        SubsidyCategory tier = patient.getSubsidyCategory();
        switch (tier) {
            case BPL:
                return 0.0; // Public welfare waiver
            case GOVT_STAFF:
                return Math.round(grossFee * 0.20 * 100.0) / 100.0; // 80% covered
            case SENIOR_CITIZEN:
                return Math.round(grossFee * 0.50 * 100.0) / 100.0; // 50% senior concession
            case GENERAL:
            default:
                return grossFee;
        }
    }

    public String getFeeBreakdown(Patient patient) {
        double gross = calculateGrossFee(patient);
        double net = calculateFee(patient);
        double saved = Math.max(0.0, gross - net);
        if (saved <= 0.0) {
            return String.format(Locale.US, "Govt OPD Tariff: Rs.%.0f", net);
        }
        return String.format(Locale.US, "Gross Rs.%.0f - %s (Rs.%.0f) = Rs.%.0f",
                gross, patient.getSubsidyCategory().getShortCode(), saved, net);
    }

    public abstract boolean canTreat(Patient patient);

    public abstract String getEligibilityReason(Patient patient);

    public abstract String getConsultationProtocol();

    public abstract String getSpecialtyCapabilities();

    public String displayProfile() {
        return String.format(Locale.US, "[%s] %s | %s (%dy exp) | Tariff: Rs.%.0f | Open Slots: %d/%d",
                doctorId, name, department.getDisplayName(), yearsExperience,
                consultationFee, availableSlots.size(), allSlots.size());
    }

    public String displayDetails() {
        return displayProfile()
                + "\n  Protocol: " + getConsultationProtocol()
                + "\n  Capabilities: " + getSpecialtyCapabilities()
                + "\n  Available Slots: " + (availableSlots.isEmpty() ? "None" : availableSlots);
    }
}
