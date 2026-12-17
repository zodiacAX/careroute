package com.hospital;

import com.hospital.app.ConsoleSession;
import com.hospital.exception.InvalidBookingException;
import com.hospital.exception.SlotUnavailableException;
import com.hospital.model.Appointment;
import com.hospital.model.Department;
import com.hospital.model.Doctor;
import com.hospital.model.HospitalWard;
import com.hospital.model.Patient;
import com.hospital.model.PriorityEmergencyAppointment;
import com.hospital.model.SeverityLevel;
import com.hospital.model.StandardAppointment;
import com.hospital.model.SubsidyCategory;
import com.hospital.service.BookingService;
import com.hospital.service.DepartmentTriageService;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class HospitalOopSystemTest {

    @Test
    public void triageRoutesBySymptomAndAge() {
        DepartmentTriageService triage = new DepartmentTriageService();

        Patient cardiac = new Patient("P-1", "Vikram", 55, "Male",
                "chest pain", "Cardiac", SeverityLevel.EMERGENCY, "09:00 AM");
        assertEquals(Department.CARDIOLOGY, triage.recommendDepartment(cardiac).getRecommendedDepartment());

        Patient ortho = new Patient("P-2", "Liam", 30, "Male",
                "knee fracture", "Trauma", SeverityLevel.MEDIUM, "12:00 PM");
        assertEquals(Department.ORTHOPEDICS, triage.recommendDepartment(ortho).getRecommendedDepartment());

        Patient derm = new Patient("P-3", "Nora", 28, "Female",
                "skin rash & mole", "Skin", SeverityLevel.LOW, "02:30 PM");
        assertEquals(Department.DERMATOLOGY, triage.recommendDepartment(derm).getRecommendedDepartment());

        Patient child = new Patient("P-4", "Ananya", 7, "Female",
                "high fever", "Viral", SeverityLevel.MEDIUM, "10:30 AM");
        assertEquals(Department.PEDIATRICS, triage.recommendDepartment(child).getRecommendedDepartment());

        Patient adultGeneral = new Patient("P-5", "Arthur", 68, "Male",
                "mild cough", "General", SeverityLevel.LOW, "09:00 AM");
        assertEquals(Department.GENERAL_MEDICINE, triage.recommendDepartment(adultGeneral).getRecommendedDepartment());
    }

    @Test
    public void polymorphicSubsidiesAndEligibilityBehavePerSubclass() {
        BookingService service = new BookingService();
        Patient bplChild = new Patient("P-10", "Mia", 2, "Female",
                "fever", "General", SeverityLevel.LOW, "09:00 AM", SubsidyCategory.BPL);
        Patient seniorRoutine = new Patient("P-11", "Kamala", 69, "Female",
                "mild fever", "General", SeverityLevel.LOW, "09:00 AM", SubsidyCategory.SENIOR_CITIZEN);
        Patient generalAdult = new Patient("P-12", "John", 40, "Male",
                "chest pain", "Cardiac", SeverityLevel.EMERGENCY, "09:00 AM", SubsidyCategory.GENERAL);

        Doctor pediatrician = service.findDoctorById("DOC-401");
        assertTrue(pediatrician.canTreat(bplChild));
        assertEquals(0.0, pediatrician.calculateFee(bplChild), 0.01);
        assertFalse(pediatrician.canTreat(generalAdult));

        Doctor gp = service.findDoctorById("DOC-301");
        assertEquals(0.0, gp.calculateFee(seniorRoutine), 0.01);

        Doctor cardiologist = service.findDoctorById("DOC-101");
        assertTrue(cardiologist.canTreat(generalAdult));
        assertTrue(cardiologist.calculateFee(generalAdult) > cardiologist.getConsultationFee());
    }

    @Test
    public void preventsDoubleBookingAndRestoresSlotWardAndBayOnCancel() throws Exception {
        BookingService service = new BookingService();
        HospitalWard cardWard = service.getWardForDepartment(Department.CARDIOLOGY);
        int initialBeds = cardWard.getAvailableBeds();
        int initialBays = service.getAvailableEmergencyBayCount();

        Patient p1 = new Patient("P-20", "Aarav", 42, "Male",
                "chest pain", "Cardiac", SeverityLevel.EMERGENCY, "09:00 AM", SubsidyCategory.BPL);
        Patient p2 = new Patient("P-21", "Meera", 39, "Female",
                "palpitations", "Cardiac", SeverityLevel.MEDIUM, "09:00 AM", SubsidyCategory.GENERAL);

        Appointment appt = service.bookAppointment(p1, Department.CARDIOLOGY, "DOC-101", "09:00 AM");
        assertTrue(appt instanceof PriorityEmergencyAppointment);
        assertTrue(appt.isPriority());
        assertEquals(0.0, appt.getFinalFee(), 0.01);
        assertEquals(initialBeds - 1, cardWard.getAvailableBeds());
        assertEquals(initialBays - 1, service.getAvailableEmergencyBayCount());

        try {
            service.bookAppointment(p2, Department.CARDIOLOGY, "DOC-101", "09:00 AM");
            fail("Expected SlotUnavailableException on double booking");
        } catch (SlotUnavailableException expected) {
            assertEquals("DOC-101", expected.getDoctorId());
        }

        service.cancelAppointment(appt.getBookingId());
        assertEquals(Appointment.Status.CANCELLED, appt.getStatus());
        assertEquals(initialBeds, cardWard.getAvailableBeds());
        assertEquals(initialBays, service.getAvailableEmergencyBayCount());

        Appointment rebooked = service.bookAppointment(p2, Department.CARDIOLOGY, "DOC-101", "09:00 AM");
        assertTrue(rebooked instanceof StandardAppointment);
        assertFalse(rebooked.isPriority());
    }

    @Test
    public void rejectsIneligibleAdultBookingWithPediatrician() throws Exception {
        BookingService service = new BookingService();
        Patient adult = new Patient("P-30", "Devon", 32, "Male",
                "fever", "General", SeverityLevel.LOW, "09:00 AM", SubsidyCategory.GENERAL);

        try {
            service.bookAppointment(adult, Department.PEDIATRICS, "DOC-401", "09:00 AM");
            fail("Expected InvalidBookingException for adult booking a Pediatrician");
        } catch (InvalidBookingException expected) {
            assertTrue(expected.getMessage().contains("exceeds pediatric limit"));
        }
    }

    @Test
    public void consoleSessionHandlesSubsidyBookingAndWardStatusFlow() {
        BookingService service = new BookingService();
        ConsoleSession session = new ConsoleSession(service);

        session.handleInput("1"); // Option 1: Triage & Book
        session.handleInput("OPD-500");
        session.handleInput("Elena");
        session.handleInput("34");
        session.handleInput("F");
        session.handleInput("2"); // BPL Subsidy
        session.handleInput("skin rash");
        session.handleInput("Derm");
        session.handleInput("1"); // LOW
        session.handleInput("09:00 AM");
        session.handleInput("Y"); // Accept Dermatology
        String bookingOut = session.handleInput("1"); // Auto-assign

        assertTrue(bookingOut.contains("GOVT HOSPITAL OPD RECEIPT"));
        assertTrue(bookingOut.contains("BPL Welfare"));
        assertEquals(1, service.getActiveAppointments().size());

        String wardOut = session.handleInput("6"); // View Ward Beds & Bays
        assertTrue(wardOut.contains("WARD-CARD"));
        assertTrue(wardOut.contains("TRAUMA-BAY-1"));

        List<Doctor> roster = service.getAllDoctors();
        assertEquals(8, roster.size());
    }
}
