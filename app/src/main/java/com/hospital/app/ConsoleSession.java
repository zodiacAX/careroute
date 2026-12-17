package com.hospital.app;

import com.hospital.exception.InvalidBookingException;
import com.hospital.exception.SlotUnavailableException;
import com.hospital.model.Appointment;
import com.hospital.model.Department;
import com.hospital.model.Doctor;
import com.hospital.model.EmergencyBay;
import com.hospital.model.HospitalWard;
import com.hospital.model.Patient;
import com.hospital.model.SeverityLevel;
import com.hospital.model.SubsidyCategory;
import com.hospital.service.BookingService;
import com.hospital.service.TriageRecommendation;

import java.util.List;
import java.util.Locale;

/**
 * Pure Java stateful CLI session engine shared by Main.java (stdin/stdout)
 * and the slide-over Developer Drawer terminal.
 */
public class ConsoleSession {
    public enum Step {
        MENU,
        PATIENT_ID,
        PATIENT_NAME,
        PATIENT_AGE,
        PATIENT_GENDER,
        PATIENT_SUBSIDY,
        PATIENT_SYMPTOM,
        PATIENT_CATEGORY,
        PATIENT_SEVERITY,
        PATIENT_SLOT,
        OVERRIDE_CONFIRM,
        OVERRIDE_DEPARTMENT,
        CHOOSE_BOOKING_MODE,
        CHOOSE_DOCTOR_ID,
        CHOOSE_DOCTOR_SLOT,
        CANCEL_BOOKING_ID,
        POLYMORPHISM_AGE,
        POLYMORPHISM_SEVERITY
    }

    private final BookingService bookingService;
    private Step currentStep = Step.MENU;
    private boolean exitRequested = false;

    private String draftId;
    private String draftName;
    private int draftAge;
    private String draftGender;
    private SubsidyCategory draftSubsidy;
    private String draftSymptom;
    private String draftCategory;
    private SeverityLevel draftSeverity;
    private String draftSlot;
    private String draftDoctorId;
    private Department selectedDepartment;
    private Patient draftPatient;
    private int autoPatientCounter = 201;

    public ConsoleSession(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    public boolean isExitRequested() {
        return exitRequested;
    }

    public Step getCurrentStep() {
        return currentStep;
    }

    public String getPromptText() {
        switch (currentStep) {
            case MENU:
                return "Select option [1-7]: ";
            case PATIENT_ID:
                return "Enter Patient ID (or press Enter for P-" + autoPatientCounter + "): ";
            case PATIENT_NAME:
                return "Enter Patient Name: ";
            case PATIENT_AGE:
                return "Enter Patient Age (0-120): ";
            case PATIENT_GENDER:
                return "Enter Gender (M/F/Other): ";
            case PATIENT_SUBSIDY:
                return "Govt Subsidy [1=General, 2=BPL, 3=Senior, 4=Govt Staff]: ";
            case PATIENT_SYMPTOM:
                return "Enter Primary Symptom (e.g., chest pain, knee fracture, rash, fever): ";
            case PATIENT_CATEGORY:
                return "Enter Condition Category (or press Enter for General): ";
            case PATIENT_SEVERITY:
                return "Select Severity [1=LOW, 2=MEDIUM, 3=EMERGENCY]: ";
            case PATIENT_SLOT:
                return "Preferred Slot " + BookingService.STANDARD_SLOTS + ": ";
            case OVERRIDE_CONFIRM:
                return "Accept recommended department? (Y to accept / N to override): ";
            case OVERRIDE_DEPARTMENT:
                return "Choose Department [1=Cardiology, 2=Orthopedics, 3=General Medicine, 4=Dermatology, 5=Pediatrics]: ";
            case CHOOSE_BOOKING_MODE:
                return "Booking Mode [1=Auto-Assign Eligible Doctor, 2=Pick Doctor ID Manually]: ";
            case CHOOSE_DOCTOR_ID:
                return "Enter Doctor ID (e.g., DOC-101): ";
            case CHOOSE_DOCTOR_SLOT:
                return "Enter Time Slot (or press Enter for " + draftSlot + "): ";
            case CANCEL_BOOKING_ID:
                return "Enter Booking ID to cancel (e.g., BK-1001, or 'back'): ";
            case POLYMORPHISM_AGE:
                return "Enter Probe Patient Age for Polymorphic Showcase (e.g., 8 or 45): ";
            case POLYMORPHISM_SEVERITY:
                return "Enter Probe Severity [1=LOW, 2=MEDIUM, 3=EMERGENCY]: ";
            default:
                return "> ";
        }
    }

    public String getWelcomeBanner() {
        return "============================================================\n"
                + "  CAREROUTE - GOVT HOSPITAL OPD & WARD BOOKING CLI          \n"
                + "  Patient Department Assignment & Subsidized Doctor Booking \n"
                + "============================================================\n"
                + formatMainMenu();
    }

    public String formatMainMenu() {
        return "\n--- GOVT HOSPITAL CLI MENU ---\n"
                + "1. Patient Triage & Subsidized Booking\n"
                + "2. View All Doctors (Polymorphic Roster)\n"
                + "3. View Bookings (OPD Tokens & Trauma Bays)\n"
                + "4. Cancel Booking by ID\n"
                + "5. Run Runtime Polymorphism Showcase\n"
                + "6. View Ward Beds & Emergency Bay Status\n"
                + "7. Exit\n";
    }

    public String handleInput(String rawInput) {
        String input = rawInput == null ? "" : rawInput.trim();
        StringBuilder out = new StringBuilder();

        if ("menu".equalsIgnoreCase(input) && currentStep != Step.MENU) {
            currentStep = Step.MENU;
            out.append("Returned to main menu.\n").append(formatMainMenu());
            return out.toString();
        }

        try {
            switch (currentStep) {
                case MENU:
                    handleMenuChoice(input, out);
                    break;
                case PATIENT_ID:
                    draftId = input.isEmpty() ? "P-" + (autoPatientCounter++) : input;
                    currentStep = Step.PATIENT_NAME;
                    break;
                case PATIENT_NAME:
                    if (input.isEmpty()) {
                        out.append("[Validation] Patient name cannot be blank.\n");
                    } else {
                        draftName = input;
                        currentStep = Step.PATIENT_AGE;
                    }
                    break;
                case PATIENT_AGE:
                    int parsedAge = Integer.parseInt(input);
                    if (parsedAge < 0 || parsedAge > 120) {
                        out.append("[Validation] Age must be between 0 and 120.\n");
                    } else {
                        draftAge = parsedAge;
                        currentStep = Step.PATIENT_GENDER;
                    }
                    break;
                case PATIENT_GENDER:
                    draftGender = input.isEmpty() ? "Unspecified" : input;
                    currentStep = Step.PATIENT_SUBSIDY;
                    break;
                case PATIENT_SUBSIDY:
                    draftSubsidy = SubsidyCategory.fromInput(input);
                    currentStep = Step.PATIENT_SYMPTOM;
                    break;
                case PATIENT_SYMPTOM:
                    if (input.isEmpty()) {
                        out.append("[Validation] Primary symptom cannot be blank.\n");
                    } else {
                        draftSymptom = input;
                        currentStep = Step.PATIENT_CATEGORY;
                    }
                    break;
                case PATIENT_CATEGORY:
                    draftCategory = input.isEmpty() ? "General" : input;
                    currentStep = Step.PATIENT_SEVERITY;
                    break;
                case PATIENT_SEVERITY:
                    draftSeverity = SeverityLevel.fromInput(input);
                    currentStep = Step.PATIENT_SLOT;
                    break;
                case PATIENT_SLOT:
                    draftSlot = input.isEmpty() ? "09:00 AM" : input;
                    draftPatient = new Patient(
                            draftId, draftName, draftAge, draftGender,
                            draftSymptom, draftCategory, draftSeverity, draftSlot, draftSubsidy
                    );
                    TriageRecommendation rec = bookingService.getTriageService().recommendDepartment(draftPatient);
                    selectedDepartment = rec.getRecommendedDepartment();
                    out.append("\n[AUTO-TRIAGE RESULT]\n");
                    out.append("Recommended Department: ").append(selectedDepartment.getDisplayName())
                       .append(" (").append(selectedDepartment.getWingCode()).append(")\n");
                    out.append("Subsidy Tier : ").append(draftSubsidy.getDisplayName()).append("\n");
                    out.append("Reason       : ").append(rec.getRationale()).append("\n");
                    out.append("Urgency      : ").append(rec.getUrgencyNote()).append("\n");
                    currentStep = Step.OVERRIDE_CONFIRM;
                    break;
                case OVERRIDE_CONFIRM:
                    if (input.equalsIgnoreCase("N") || input.equalsIgnoreCase("NO")) {
                        currentStep = Step.OVERRIDE_DEPARTMENT;
                    } else {
                        showEligibleDoctorsInDepartment(selectedDepartment, out);
                        currentStep = Step.CHOOSE_BOOKING_MODE;
                    }
                    break;
                case OVERRIDE_DEPARTMENT:
                    selectedDepartment = parseDepartmentSelection(input);
                    out.append("Department manually set to: ").append(selectedDepartment.getDisplayName()).append("\n");
                    showEligibleDoctorsInDepartment(selectedDepartment, out);
                    currentStep = Step.CHOOSE_BOOKING_MODE;
                    break;
                case CHOOSE_BOOKING_MODE:
                    if ("2".equals(input)) {
                        currentStep = Step.CHOOSE_DOCTOR_ID;
                    } else {
                        Appointment booked = bookingService.bookAppointment(draftPatient, selectedDepartment);
                        out.append("\n").append(booked.generateReceipt()).append("\n");
                        currentStep = Step.MENU;
                        out.append(formatMainMenu());
                    }
                    break;
                case CHOOSE_DOCTOR_ID:
                    draftDoctorId = input.toUpperCase(Locale.US);
                    currentStep = Step.CHOOSE_DOCTOR_SLOT;
                    break;
                case CHOOSE_DOCTOR_SLOT:
                    String chosenSlot = input.isEmpty() ? draftSlot : input;
                    Appointment booked = bookingService.bookAppointment(
                            draftPatient, selectedDepartment, draftDoctorId, chosenSlot
                    );
                    out.append("\n").append(booked.generateReceipt()).append("\n");
                    currentStep = Step.MENU;
                    out.append(formatMainMenu());
                    break;
                case CANCEL_BOOKING_ID:
                    if ("back".equalsIgnoreCase(input)) {
                        currentStep = Step.MENU;
                        out.append(formatMainMenu());
                    } else {
                        Appointment cancelled = bookingService.cancelAppointment(input);
                        out.append("Cancelled ").append(cancelled.getBookingId())
                           .append(". Slot ").append(cancelled.getTimeSlot())
                           .append(" restored to ").append(cancelled.getDoctor().getName()).append(".\n");
                        currentStep = Step.MENU;
                        out.append(formatMainMenu());
                    }
                    break;
                case POLYMORPHISM_AGE:
                    draftAge = Integer.parseInt(input);
                    currentStep = Step.POLYMORPHISM_SEVERITY;
                    break;
                case POLYMORPHISM_SEVERITY:
                    SeverityLevel sev = SeverityLevel.fromInput(input);
                    Patient probe = new Patient(
                            "PROBE-01", "Demo Patient", draftAge, "Other",
                            "chest pain & rash", "Diagnostic Probe", sev, "09:00 AM", SubsidyCategory.BPL
                    );
                    List<String> lines = bookingService.runPolymorphicShowcase(probe);
                    out.append("\n");
                    for (String line : lines) {
                        out.append(line).append("\n");
                    }
                    currentStep = Step.MENU;
                    out.append(formatMainMenu());
                    break;
            }
        } catch (NumberFormatException ex) {
            out.append("[Input Error] Please enter a valid integer.\n");
        } catch (SlotUnavailableException | InvalidBookingException | IllegalArgumentException ex) {
            out.append("[Booking/Validation Error] ").append(ex.getMessage()).append("\n");
            if (currentStep == Step.CHOOSE_DOCTOR_SLOT || currentStep == Step.CHOOSE_BOOKING_MODE) {
                out.append("Returning to Main Menu.\n");
                currentStep = Step.MENU;
                out.append(formatMainMenu());
            }
        }
        return out.toString();
    }

    private void handleMenuChoice(String input, StringBuilder out) {
        switch (input) {
            case "1":
                currentStep = Step.PATIENT_ID;
                break;
            case "2":
                out.append("\n=== POLYMORPHIC DOCTOR ROSTER (List<Doctor>) ===\n");
                for (Doctor doc : bookingService.getAllDoctors()) {
                    out.append("\n[").append(doc.getClass().getSimpleName()).append("]\n");
                    out.append(doc.displayDetails()).append("\n");
                }
                out.append(formatMainMenu());
                break;
            case "3":
                List<Appointment> all = bookingService.getAllAppointments();
                if (all.isEmpty()) {
                    out.append("\nNo appointments booked yet.\n");
                } else {
                    out.append("\n=== APPOINTMENTS (").append(all.size()).append(") ===\n");
                    for (Appointment appt : all) {
                        out.append("\n").append(appt.generateReceipt()).append("\n");
                    }
                }
                out.append(formatMainMenu());
                break;
            case "4":
                if (bookingService.getActiveAppointments().isEmpty()) {
                    out.append("\nNo active bookings available to cancel.\n");
                    out.append(formatMainMenu());
                } else {
                    out.append("\nActive Bookings:\n");
                    for (Appointment appt : bookingService.getActiveAppointments()) {
                        out.append(" - ").append(appt.getBookingId()).append(": ")
                           .append(appt.getPatient().getName()).append(" with ")
                           .append(appt.getDoctor().getName()).append(" @ ")
                           .append(appt.getTimeSlot()).append("\n");
                    }
                    currentStep = Step.CANCEL_BOOKING_ID;
                }
                break;
            case "5":
                currentStep = Step.POLYMORPHISM_AGE;
                break;
            case "6":
                out.append("\n=== GOVT HOSPITAL WARDS & EMERGENCY BAYS ===\n");
                for (HospitalWard ward : bookingService.getHospitalWards()) {
                    out.append(String.format(Locale.US, " - %-10s | %-15s | Open Beds: %2d/%2d | ICU: %s\n",
                            ward.getWardId(), ward.getWardName(),
                            ward.getAvailableBeds(), ward.getTotalBeds(),
                            ward.isIcuEquipped() ? "YES" : "NO"));
                }
                out.append("\nEmergency Trauma Bays:\n");
                for (EmergencyBay bay : bookingService.getEmergencyBays()) {
                    out.append(" - ").append(bay.getBayId()).append(" (").append(bay.getBayName()).append("): ")
                       .append(bay.isOccupied() ? "OCCUPIED [" + bay.getAssignedBookingId() + "]" : "READY")
                       .append("\n");
                }
                out.append(formatMainMenu());
                break;
            case "7":
                exitRequested = true;
                out.append("Closing Govt Hospital MedTriage CLI session.\n");
                break;
            default:
                out.append("[Invalid Choice] Enter a number from 1 to 7.\n");
                out.append(formatMainMenu());
                break;
        }
    }

    private void showEligibleDoctorsInDepartment(Department dept, StringBuilder out) {
        List<Doctor> doctors = bookingService.getDoctorsByDepartment(dept);
        out.append("\nDoctors in ").append(dept.getDisplayName()).append(":\n");
        for (Doctor doc : doctors) {
            boolean eligible = doc.canTreat(draftPatient);
            out.append(String.format(Locale.US,
                    " - %s (%s) | Eligible: %s | %s | Slots: %s\n   Note: %s\n",
                    doc.getDoctorId(),
                    doc.getName(),
                    eligible ? "YES" : "NO",
                    doc.getFeeBreakdown(draftPatient),
                    doc.getAvailableSlots(),
                    doc.getEligibilityReason(draftPatient)));
        }
    }

    private Department parseDepartmentSelection(String input) {
        switch (input.trim()) {
            case "1":
                return Department.CARDIOLOGY;
            case "2":
                return Department.ORTHOPEDICS;
            case "3":
                return Department.GENERAL_MEDICINE;
            case "4":
                return Department.DERMATOLOGY;
            case "5":
                return Department.PEDIATRICS;
            default:
                return Department.fromInput(input);
        }
    }
}
