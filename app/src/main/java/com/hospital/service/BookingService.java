package com.hospital.service;

import com.hospital.exception.InvalidBookingException;
import com.hospital.exception.SlotUnavailableException;
import com.hospital.model.Appointment;
import com.hospital.model.Cardiologist;
import com.hospital.model.Department;
import com.hospital.model.Dermatologist;
import com.hospital.model.Doctor;
import com.hospital.model.EmergencyBay;
import com.hospital.model.GeneralPhysician;
import com.hospital.model.HospitalWard;
import com.hospital.model.OrthopedicDoctor;
import com.hospital.model.Patient;
import com.hospital.model.Pediatrician;
import com.hospital.model.PriorityEmergencyAppointment;
import com.hospital.model.SeverityLevel;
import com.hospital.model.StandardAppointment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Government Hospital booking orchestrator demonstrating:
 * 1. Polymorphic collections: List<Doctor> and Map<String, Doctor>
 * 2. Runtime polymorphism: calculateFee(Patient) with government subsidy waivers, canTreat(Patient)
 * 3. Method overloading: assignDoctor(...) and bookAppointment(...)
 * 4. Ward bed & emergency trauma bay tracking + custom validation exceptions
 */
public class BookingService {
    public static final List<String> STANDARD_SLOTS = Collections.unmodifiableList(
            Arrays.asList("09:00 AM", "10:30 AM", "12:00 PM", "02:30 PM", "04:00 PM", "05:30 PM")
    );

    private final DepartmentTriageService triageService;
    private final List<Doctor> doctorRoster;
    private final Map<String, Doctor> doctorDirectory;
    private final Map<Department, HospitalWard> departmentWards;
    private final List<EmergencyBay> emergencyBays;
    private final List<Appointment> appointments;
    private final List<PolymorphicDispatchLog> dispatchLogs;
    private int bookingSequence = 1001;
    private int queueTokenSequence = 101;

    public BookingService() {
        this(new DepartmentTriageService());
    }

    public BookingService(DepartmentTriageService triageService) {
        this.triageService = triageService;
        this.doctorRoster = new ArrayList<Doctor>();
        this.doctorDirectory = new LinkedHashMap<String, Doctor>();
        this.departmentWards = new LinkedHashMap<Department, HospitalWard>();
        this.emergencyBays = new ArrayList<EmergencyBay>();
        this.appointments = new ArrayList<Appointment>();
        this.dispatchLogs = new ArrayList<PolymorphicDispatchLog>();
        seedSampleDoctors();
        seedWardsAndBays();
    }

    private void seedSampleDoctors() {
        registerDoctor(new Cardiologist(
                "DOC-101", "Dr. Sunita Deshmukh", 150.0, 14,
                Arrays.asList("09:00 AM", "10:30 AM", "02:30 PM", "04:00 PM"),
                true, true, "Interventional & Arrhythmia"
        ));
        registerDoctor(new Cardiologist(
                "DOC-102", "Dr. Arjun Mehta", 120.0, 9,
                Arrays.asList("10:30 AM", "12:00 PM", "04:00 PM", "05:30 PM"),
                true, false, "Preventive Cardiology"
        ));
        registerDoctor(new OrthopedicDoctor(
                "DOC-201", "Dr. Rajesh Kulkarni", 120.0, 12,
                Arrays.asList("09:00 AM", "12:00 PM", "02:30 PM", "05:30 PM"),
                true, "Spine & Knee Trauma"
        ));
        registerDoctor(new OrthopedicDoctor(
                "DOC-202", "Dr. Priya Nair", 100.0, 8,
                Arrays.asList("10:30 AM", "02:30 PM", "04:00 PM"),
                true, "Sports Joint Mobility"
        ));
        registerDoctor(new GeneralPhysician(
                "DOC-301", "Dr. Kavita Iyer", 50.0, 11,
                Arrays.asList("09:00 AM", "10:30 AM", "12:00 PM", "02:30 PM", "04:00 PM"),
                true, true
        ));
        registerDoctor(new GeneralPhysician(
                "DOC-302", "Dr. Vivek Verma", 40.0, 6,
                Arrays.asList("12:00 PM", "02:30 PM", "04:00 PM", "05:30 PM"),
                true, false
        ));
        registerDoctor(new Pediatrician(
                "DOC-401", "Dr. Anjali Rao", 80.0, 10,
                Arrays.asList("09:00 AM", "10:30 AM", "12:00 PM", "04:00 PM"),
                17, true
        ));
        registerDoctor(new Dermatologist(
                "DOC-501", "Dr. Rohan Chatterjee", 100.0, 13,
                Arrays.asList("09:00 AM", "02:30 PM", "04:00 PM", "05:30 PM"),
                true, true
        ));
    }

    private void seedWardsAndBays() {
        departmentWards.put(Department.CARDIOLOGY,
                new HospitalWard("WARD-CARD", "Cardiology CCU", Department.CARDIOLOGY, 18, 13, true));
        departmentWards.put(Department.ORTHOPEDICS,
                new HospitalWard("WARD-ORTH", "Ortho & Plaster Ward", Department.ORTHOPEDICS, 24, 15, false));
        departmentWards.put(Department.GENERAL_MEDICINE,
                new HospitalWard("WARD-GENM", "General Medicine Ward", Department.GENERAL_MEDICINE, 40, 26, false));
        departmentWards.put(Department.DERMATOLOGY,
                new HospitalWard("WARD-DERM", "Skin & Isolation Ward", Department.DERMATOLOGY, 12, 5, false));
        departmentWards.put(Department.PEDIATRICS,
                new HospitalWard("WARD-PEDI", "Pediatric & NICU Ward", Department.PEDIATRICS, 16, 10, true));

        emergencyBays.add(new EmergencyBay("TRAUMA-BAY-1", "Casualty Bay 1 (Cardiac)"));
        emergencyBays.add(new EmergencyBay("TRAUMA-BAY-2", "Casualty Bay 2 (Trauma)"));
        emergencyBays.add(new EmergencyBay("TRAUMA-BAY-3", "Casualty Bay 3 (Acute)"));
    }

    public final void registerDoctor(Doctor doctor) {
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor cannot be null.");
        }
        doctorRoster.add(doctor);
        doctorDirectory.put(doctor.getDoctorId().toUpperCase(Locale.US), doctor);
    }

    public DepartmentTriageService getTriageService() {
        return triageService;
    }

    public List<Doctor> getAllDoctors() {
        return Collections.unmodifiableList(doctorRoster);
    }

    public Map<String, Doctor> getDoctorDirectory() {
        return Collections.unmodifiableMap(doctorDirectory);
    }

    public List<HospitalWard> getHospitalWards() {
        return Collections.unmodifiableList(new ArrayList<HospitalWard>(departmentWards.values()));
    }

    public HospitalWard getWardForDepartment(Department department) {
        return departmentWards.get(department);
    }

    public List<EmergencyBay> getEmergencyBays() {
        return Collections.unmodifiableList(emergencyBays);
    }

    public int getAvailableEmergencyBayCount() {
        int count = 0;
        for (EmergencyBay bay : emergencyBays) {
            if (!bay.isOccupied()) {
                count++;
            }
        }
        return count;
    }

    public Doctor findDoctorById(String doctorId) {
        if (doctorId == null) {
            return null;
        }
        return doctorDirectory.get(doctorId.trim().toUpperCase(Locale.US));
    }

    public List<Doctor> getDoctorsByDepartment(Department department) {
        List<Doctor> matches = new ArrayList<Doctor>();
        for (Doctor doctor : doctorRoster) {
            if (department == null || doctor.getDepartment() == department) {
                matches.add(doctor);
            }
        }
        return matches;
    }

    public List<Appointment> getAllAppointments() {
        return Collections.unmodifiableList(appointments);
    }

    public List<Appointment> getActiveAppointments() {
        List<Appointment> active = new ArrayList<Appointment>();
        for (Appointment appt : appointments) {
            if (appt.getStatus() == Appointment.Status.CONFIRMED) {
                active.add(appt);
            }
        }
        return active;
    }

    public List<PolymorphicDispatchLog> getDispatchLogs() {
        return Collections.unmodifiableList(dispatchLogs);
    }

    // -------------------------------------------------------------------------
    // OVERLOADED assignDoctor(...) METHODS
    // -------------------------------------------------------------------------

    public Doctor assignDoctor(Patient patient) throws InvalidBookingException {
        TriageRecommendation rec = triageService.recommendDepartment(patient);
        return assignDoctor(patient, rec.getRecommendedDepartment(), patient.getPreferredSlot());
    }

    public Doctor assignDoctor(Patient patient, Department department) throws InvalidBookingException {
        return assignDoctor(patient, department, null);
    }

    public Doctor assignDoctor(Patient patient, Department department, String preferredSlot)
            throws InvalidBookingException {
        if (patient == null) {
            throw new InvalidBookingException("Patient details are required for doctor assignment.");
        }
        if (department == null) {
            throw new InvalidBookingException("Target department cannot be null.");
        }

        Doctor fallbackEligible = null;
        String lastIneligibleReason = null;

        for (Doctor doctor : doctorRoster) {
            if (doctor.getDepartment() != department) {
                continue;
            }
            boolean eligible = doctor.canTreat(patient);
            recordDispatch(
                    "Doctor ref (" + doctor.getDoctorId() + ")",
                    doctor.getClass().getSimpleName(),
                    "canTreat(" + patient.getName() + ")",
                    String.valueOf(eligible)
            );

            if (!eligible) {
                lastIneligibleReason = doctor.getEligibilityReason(patient);
                continue;
            }

            if (preferredSlot != null && doctor.isSlotAvailable(preferredSlot)) {
                return doctor;
            }
            if (fallbackEligible == null && !doctor.getAvailableSlots().isEmpty()) {
                fallbackEligible = doctor;
            }
        }

        if (fallbackEligible != null) {
            return fallbackEligible;
        }
        if (lastIneligibleReason != null) {
            throw new InvalidBookingException(lastIneligibleReason);
        }
        throw new InvalidBookingException(
                "No eligible doctors with open slots available in " + department.getDisplayName() + "."
        );
    }

    // -------------------------------------------------------------------------
    // OVERLOADED bookAppointment(...) METHODS
    // -------------------------------------------------------------------------

    public Appointment bookAppointment(Patient patient)
            throws InvalidBookingException, SlotUnavailableException {
        TriageRecommendation rec = triageService.recommendDepartment(patient);
        Doctor assigned = assignDoctor(patient, rec.getRecommendedDepartment(), patient.getPreferredSlot());
        return createBookingInternal(
                patient,
                rec.getRecommendedDepartment(),
                assigned,
                patient.getPreferredSlot(),
                false
        );
    }

    public Appointment bookAppointment(Patient patient, Department overrideDepartment)
            throws InvalidBookingException, SlotUnavailableException {
        TriageRecommendation rec = triageService.recommendDepartment(patient);
        boolean overrideUsed = overrideDepartment != rec.getRecommendedDepartment();
        Doctor assigned = assignDoctor(patient, overrideDepartment, patient.getPreferredSlot());
        return createBookingInternal(
                patient,
                overrideDepartment,
                assigned,
                patient.getPreferredSlot(),
                overrideUsed
        );
    }

    public Appointment bookAppointment(
            Patient patient,
            Department targetDepartment,
            String doctorId,
            String timeSlot
    ) throws InvalidBookingException, SlotUnavailableException {
        if (patient == null) {
            throw new InvalidBookingException("Patient cannot be null.");
        }
        Doctor doctor = findDoctorById(doctorId);
        if (doctor == null) {
            throw new InvalidBookingException("No doctor found with ID: " + doctorId);
        }
        if (targetDepartment != null && doctor.getDepartment() != targetDepartment) {
            throw new InvalidBookingException(
                    doctor.getName() + " belongs to " + doctor.getDepartment().getDisplayName()
                            + ", not " + targetDepartment.getDisplayName() + "."
            );
        }

        TriageRecommendation rec = triageService.recommendDepartment(patient);
        boolean overrideUsed = doctor.getDepartment() != rec.getRecommendedDepartment();

        return createBookingInternal(
                patient,
                doctor.getDepartment(),
                doctor,
                timeSlot,
                overrideUsed
        );
    }

    private Appointment createBookingInternal(
            Patient patient,
            Department department,
            Doctor doctor,
            String timeSlot,
            boolean manualOverrideUsed
    ) throws InvalidBookingException, SlotUnavailableException {
        boolean eligible = doctor.canTreat(patient);
        recordDispatch(
                "Doctor ref (" + doctor.getDoctorId() + ")",
                doctor.getClass().getSimpleName(),
                "canTreat(Patient)",
                eligible + " (" + doctor.getEligibilityReason(patient) + ")"
        );
        if (!eligible) {
            throw new InvalidBookingException(doctor.getEligibilityReason(patient));
        }

        doctor.bookSlot(timeSlot);

        double grossFee = doctor.calculateGrossFee(patient);
        double finalFee = doctor.calculateFee(patient);
        recordDispatch(
                "Doctor ref (" + doctor.getDoctorId() + ")",
                doctor.getClass().getSimpleName(),
                "calculateFee(" + patient.getSubsidyCategory().getShortCode() + ", " + patient.getSeverityLevel().name() + ")",
                String.format(Locale.US, "Gross Rs.%.0f -> Payable Rs.%.0f", grossFee, finalFee)
        );

        String protocol = doctor.getConsultationProtocol();
        recordDispatch(
                "Doctor ref (" + doctor.getDoctorId() + ")",
                doctor.getClass().getSimpleName(),
                "getConsultationProtocol()",
                protocol
        );

        String bookingId = "BK-" + (bookingSequence++);
        Appointment appointment;
        if (patient.getSeverityLevel() == SeverityLevel.EMERGENCY) {
            String bayId = allocateEmergencyBay(bookingId);
            HospitalWard ward = departmentWards.get(department);
            String wardId = ward != null ? ward.getWardId() : department.getWingCode();
            if (ward != null) {
                ward.reserveBed();
            }
            appointment = new PriorityEmergencyAppointment(
                    bookingId,
                    patient,
                    doctor,
                    department,
                    timeSlot,
                    grossFee,
                    finalFee,
                    manualOverrideUsed,
                    bayId,
                    "CODE-RED",
                    wardId
            );
        } else {
            appointment = new StandardAppointment(
                    bookingId,
                    patient,
                    doctor,
                    department,
                    timeSlot,
                    grossFee,
                    finalFee,
                    manualOverrideUsed,
                    queueTokenSequence++
            );
        }

        recordDispatch(
                "Appointment ref (" + bookingId + ")",
                appointment.getClass().getSimpleName(),
                "getAppointmentTypeLabel()",
                appointment.getAppointmentTypeLabel()
        );

        appointments.add(0, appointment);
        return appointment;
    }

    private String allocateEmergencyBay(String bookingId) {
        for (EmergencyBay bay : emergencyBays) {
            if (!bay.isOccupied() && bay.occupy(bookingId)) {
                return bay.getBayId();
            }
        }
        return "TRAUMA-OVERFLOW";
    }

    public Appointment cancelAppointment(String bookingId) throws InvalidBookingException {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new InvalidBookingException("Booking ID is required to cancel.");
        }
        String normalized = bookingId.trim().toUpperCase(Locale.US);
        for (Appointment appt : appointments) {
            if (appt.getBookingId().equalsIgnoreCase(normalized)) {
                if (appt.getStatus() == Appointment.Status.CANCELLED) {
                    throw new InvalidBookingException("Booking " + normalized + " is already cancelled.");
                }
                appt.markCancelled();
                appt.getDoctor().releaseSlot(appt.getTimeSlot());

                if (appt instanceof PriorityEmergencyAppointment) {
                    PriorityEmergencyAppointment emergency = (PriorityEmergencyAppointment) appt;
                    for (EmergencyBay bay : emergencyBays) {
                        if (bay.getBayId().equals(emergency.getTriageBayCode())
                                && normalized.equalsIgnoreCase(bay.getAssignedBookingId())) {
                            bay.release();
                        }
                    }
                    HospitalWard ward = departmentWards.get(appt.getDepartment());
                    if (ward != null) {
                        ward.releaseBed();
                    }
                }

                recordDispatch(
                        "Doctor ref (" + appt.getDoctor().getDoctorId() + ")",
                        appt.getDoctor().getClass().getSimpleName(),
                        "releaseSlot(" + appt.getTimeSlot() + ")",
                        "Slot & resources restored"
                );
                return appt;
            }
        }
        throw new InvalidBookingException("Booking ID not found: " + bookingId);
    }

    public List<String> runPolymorphicShowcase(Patient samplePatient) {
        List<String> output = new ArrayList<String>();
        output.add("Polymorphic Iteration over List<Doctor> (" + doctorRoster.size() + " instances)");
        output.add("Probe Patient: " + samplePatient.toString());
        output.add("---------------------------------------------------------------------------");
        for (Doctor docRef : doctorRoster) {
            double dynamicFee = docRef.calculateFee(samplePatient);
            boolean canTreat = docRef.canTreat(samplePatient);
            String line = String.format(Locale.US,
                    "%-18s | %-20s | canTreat=%-5s | payable=Rs.%-6.0f | %s",
                    docRef.getClass().getSimpleName(),
                    docRef.getName(),
                    canTreat,
                    dynamicFee,
                    docRef.getEligibilityReason(samplePatient));
            output.add(line);
            recordDispatch(
                    "List<Doctor> element",
                    docRef.getClass().getSimpleName(),
                    "calculateFee & canTreat",
                    String.format(Locale.US, "canTreat=%s, payable=Rs.%.0f", canTreat, dynamicFee)
            );
        }
        return output;
    }

    private void recordDispatch(String refType, String runtimeClass, String signature, String outcome) {
        dispatchLogs.add(0, new PolymorphicDispatchLog(refType, runtimeClass, signature, outcome));
        if (dispatchLogs.size() > 40) {
            dispatchLogs.remove(dispatchLogs.size() - 1);
        }
    }
}
