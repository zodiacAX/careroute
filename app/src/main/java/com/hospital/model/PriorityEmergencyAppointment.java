package com.hospital.model;

/**
 * Priority emergency appointment subclass for EMERGENCY severity patients requiring fast-track trauma bay dispatch.
 */
public class PriorityEmergencyAppointment extends Appointment {
    private final String triageBayCode;
    private final String escalationCode;
    private final String wardId;

    public PriorityEmergencyAppointment(
            String bookingId,
            Patient patient,
            Doctor doctor,
            Department department,
            String timeSlot,
            double grossFee,
            double finalFee,
            boolean manualOverrideUsed,
            String triageBayCode,
            String escalationCode,
            String wardId
    ) {
        super(bookingId, patient, doctor, department, timeSlot, grossFee, finalFee, manualOverrideUsed);
        this.triageBayCode = triageBayCode;
        this.escalationCode = escalationCode;
        this.wardId = wardId;
    }

    public String getTriageBayCode() {
        return triageBayCode;
    }

    public String getEscalationCode() {
        return escalationCode;
    }

    public String getWardId() {
        return wardId;
    }

    @Override
    public boolean isPriority() {
        return true;
    }

    @Override
    public String getAppointmentTypeLabel() {
        return "PRIORITY EMERGENCY DISPATCH (" + escalationCode + ")";
    }

    @Override
    public String getCheckInInstructions() {
        return "IMMEDIATE FAST-TRACK: Proceed directly to " + triageBayCode
                + " (" + getDepartment().getWingCode() + ", Ward " + wardId + "). Duty officer alerted.";
    }
}
