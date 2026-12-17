package com.hospital.model;

/**
 * Standard government hospital outpatient appointment subclass for LOW and MEDIUM severity visits.
 */
public class StandardAppointment extends Appointment {
    private final int queueTokenNumber;

    public StandardAppointment(
            String bookingId,
            Patient patient,
            Doctor doctor,
            Department department,
            String timeSlot,
            double grossFee,
            double finalFee,
            boolean manualOverrideUsed,
            int queueTokenNumber
    ) {
        super(bookingId, patient, doctor, department, timeSlot, grossFee, finalFee, manualOverrideUsed);
        this.queueTokenNumber = queueTokenNumber;
    }

    public int getQueueTokenNumber() {
        return queueTokenNumber;
    }

    @Override
    public boolean isPriority() {
        return false;
    }

    @Override
    public String getAppointmentTypeLabel() {
        return "Govt OPD Token #" + queueTokenNumber;
    }

    @Override
    public String getCheckInInstructions() {
        return "Report to Wing " + getDepartment().getWingCode()
                + " OPD Counter 15 mins prior. Queue Token #" + queueTokenNumber + ".";
    }
}
