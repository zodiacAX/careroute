package com.hospital.model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Abstract base class in the Appointment inheritance hierarchy.
 * Subclassed by StandardAppointment and PriorityEmergencyAppointment to demonstrate
 * polymorphic booking receipts, subsidy reporting, and bay/ward dispatch behavior.
 */
public abstract class Appointment {
    public enum Status {
        CONFIRMED,
        CANCELLED
    }

    private final String bookingId;
    private final Patient patient;
    private final Doctor doctor;
    private final Department department;
    private final String timeSlot;
    private final double grossFee;
    private final double finalFee;
    private final String bookedAtTimestamp;
    private final boolean manualOverrideUsed;
    private Status status;

    protected Appointment(
            String bookingId,
            Patient patient,
            Doctor doctor,
            Department department,
            String timeSlot,
            double grossFee,
            double finalFee,
            boolean manualOverrideUsed
    ) {
        this.bookingId = bookingId;
        this.patient = patient;
        this.doctor = doctor;
        this.department = department;
        this.timeSlot = timeSlot;
        this.grossFee = grossFee;
        this.finalFee = finalFee;
        this.manualOverrideUsed = manualOverrideUsed;
        this.status = Status.CONFIRMED;
        this.bookedAtTimestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date());
    }

    public String getBookingId() {
        return bookingId;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public Department getDepartment() {
        return department;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public double getGrossFee() {
        return grossFee;
    }

    public double getFinalFee() {
        return finalFee;
    }

    public double getSubsidySavings() {
        return Math.max(0.0, grossFee - finalFee);
    }

    public String getBookedAtTimestamp() {
        return bookedAtTimestamp;
    }

    public boolean isManualOverrideUsed() {
        return manualOverrideUsed;
    }

    public Status getStatus() {
        return status;
    }

    public void markCancelled() {
        this.status = Status.CANCELLED;
    }

    public abstract boolean isPriority();

    public abstract String getAppointmentTypeLabel();

    public abstract String getCheckInInstructions();

    public String generateReceipt() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== GOVT HOSPITAL OPD RECEIPT [").append(bookingId).append("] ===\n");
        sb.append("Type       : ").append(getAppointmentTypeLabel()).append("\n");
        sb.append("Status     : ").append(status.name()).append("\n");
        sb.append("Patient    : ").append(patient.getName())
          .append(" (ID: ").append(patient.getPatientId())
          .append(", Age ").append(patient.getAge()).append(")\n");
        sb.append("Subsidy    : ").append(patient.getSubsidyCategory().getDisplayName())
          .append(" [").append(patient.getSubsidyCategory().getShortCode()).append("]\n");
        sb.append("Symptom    : ").append(patient.getPrimarySymptom())
          .append(" [").append(patient.getSeverityLevel().getDisplayName()).append("]\n");
        sb.append("Department : ").append(department.getDisplayName())
          .append(" (").append(department.getWingCode()).append(")")
          .append(manualOverrideUsed ? " [Manual Override]" : " [Auto-Routed]").append("\n");
        sb.append("Doctor     : ").append(doctor.getName())
          .append(" (").append(doctor.getClass().getSimpleName()).append(")\n");
        sb.append("Time Slot  : ").append(timeSlot).append("\n");
        sb.append("Protocol   : ").append(doctor.getConsultationProtocol()).append("\n");
        sb.append("Check-In   : ").append(getCheckInInstructions()).append("\n");
        sb.append(String.format(Locale.US, "Tariff     : Gross Rs.%.0f | Waiver -Rs.%.0f | Payable Rs.%.0f",
                grossFee, getSubsidySavings(), finalFee));
        return sb.toString();
    }
}
