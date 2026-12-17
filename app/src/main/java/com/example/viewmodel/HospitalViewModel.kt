package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.hospital.app.ConsoleSession
import com.hospital.exception.InvalidBookingException
import com.hospital.exception.SlotUnavailableException
import com.hospital.model.Appointment
import com.hospital.model.Department
import com.hospital.model.Doctor
import com.hospital.model.EmergencyBay
import com.hospital.model.HospitalWard
import com.hospital.model.Patient
import com.hospital.model.SeverityLevel
import com.hospital.model.SubsidyCategory
import com.hospital.service.BookingService
import com.hospital.service.PolymorphicDispatchLog
import com.hospital.service.TriageRecommendation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppTab {
    TRIAGE,
    WARDS_DOCTORS,
    BOOKINGS
}

data class FeedbackBanner(
    val title: String,
    val message: String,
    val isError: Boolean
)

data class TerminalEntry(
    val id: Long,
    val text: String,
    val isInput: Boolean = false
)

data class HospitalUiState(
    val patientId: String = "OPD-101",
    val patientName: String = "Aarav Sharma",
    val ageText: String = "42",
    val gender: String = "Male",
    val subsidyCategory: SubsidyCategory = SubsidyCategory.BPL,
    val primarySymptom: String = "Chest pain & dizziness",
    val conditionCategory: String = "Cardiovascular",
    val severityLevel: SeverityLevel = SeverityLevel.MEDIUM,
    val preferredSlot: String = "09:00 AM",
    val manualOverrideDepartment: Department? = null,
    val recommendation: TriageRecommendation = TriageRecommendation(
        Department.CARDIOLOGY,
        "Cardiac/vascular symptom keywords detected.",
        "PRIORITY: Same-day specialist evaluation recommended."
    ),
    val selectedDepartmentFilter: Department? = null,
    val doctors: List<Doctor> = emptyList(),
    val wards: List<HospitalWard> = emptyList(),
    val emergencyBays: List<EmergencyBay> = emptyList(),
    val appointments: List<Appointment> = emptyList(),
    val dispatchLogs: List<PolymorphicDispatchLog> = emptyList(),
    val latestReceipt: Appointment? = null,
    val feedbackBanner: FeedbackBanner? = null,
    val terminalEntries: List<TerminalEntry> = emptyList(),
    val terminalPrompt: String = "Select option [1-7]: ",
    val showcaseLines: List<String> = emptyList(),
    val probeAgeText: String = "8",
    val probeSeverity: SeverityLevel = SeverityLevel.EMERGENCY,
    val probeSubsidy: SubsidyCategory = SubsidyCategory.BPL
) {
    val activeDepartment: Department
        get() = manualOverrideDepartment ?: recommendation.recommendedDepartment

    val isManualOverrideActive: Boolean
        get() = manualOverrideDepartment != null &&
            manualOverrideDepartment != recommendation.recommendedDepartment

    val totalAvailableBeds: Int
        get() = wards.sumOf { it.availableBeds }

    val totalHospitalBeds: Int
        get() = wards.sumOf { it.totalBeds }

    val readyTraumaBays: Int
        get() = emergencyBays.count { !it.isOccupied }
}

class HospitalViewModel : ViewModel() {
    private val bookingService = BookingService()
    private var consoleSession = ConsoleSession(bookingService)
    private var patientSeq = 102
    private var terminalEntrySeq = 1L

    private val _uiState = MutableStateFlow(HospitalUiState())
    val uiState: StateFlow<HospitalUiState> = _uiState.asStateFlow()

    init {
        val initialRec = computeRecommendation(
            symptom = _uiState.value.primarySymptom,
            category = _uiState.value.conditionCategory,
            ageText = _uiState.value.ageText,
            severity = _uiState.value.severityLevel
        )
        val probe = Patient(
            "PROBE-01",
            "Probe Citizen",
            8,
            "Other",
            "chest pain & rash",
            "Diagnostic Probe",
            SeverityLevel.EMERGENCY,
            "09:00 AM",
            SubsidyCategory.BPL
        )
        val initialShowcase = bookingService.runPolymorphicShowcase(probe)
        _uiState.update { state ->
            state.copy(
                recommendation = initialRec,
                doctors = bookingService.allDoctors.toList(),
                wards = bookingService.hospitalWards.toList(),
                emergencyBays = bookingService.emergencyBays.toList(),
                appointments = bookingService.allAppointments.toList(),
                dispatchLogs = bookingService.dispatchLogs.toList(),
                showcaseLines = initialShowcase,
                terminalEntries = listOf(
                    TerminalEntry(terminalEntrySeq++, consoleSession.welcomeBanner, isInput = false)
                ),
                terminalPrompt = consoleSession.promptText
            )
        }
    }

    fun updatePatientId(value: String) = updateDraft { copy(patientId = value) }
    fun updatePatientName(value: String) = updateDraft { copy(patientName = value) }
    fun updateAgeText(value: String) = updateDraft { copy(ageText = value.filter { it.isDigit() }.take(3)) }
    fun updateGender(value: String) = updateDraft { copy(gender = value) }
    fun updateSubsidyCategory(category: SubsidyCategory) = updateDraft { copy(subsidyCategory = category) }
    fun updateSymptom(value: String) = updateDraft { copy(primarySymptom = value) }
    fun updateCategory(value: String) = updateDraft { copy(conditionCategory = value) }
    fun updateSeverity(level: SeverityLevel) = updateDraft { copy(severityLevel = level) }
    fun updatePreferredSlot(slot: String) = updateDraft { copy(preferredSlot = slot) }

    fun applyQuickCase(
        name: String,
        age: String,
        gender: String,
        subsidy: SubsidyCategory,
        symptom: String,
        category: String,
        severity: SeverityLevel
    ) {
        updateDraft {
            copy(
                patientName = name,
                ageText = age,
                gender = gender,
                subsidyCategory = subsidy,
                primarySymptom = symptom,
                conditionCategory = category,
                severityLevel = severity,
                manualOverrideDepartment = null,
                feedbackBanner = null
            )
        }
    }

    fun setManualOverride(department: Department?) {
        _uiState.update { state ->
            state.copy(
                manualOverrideDepartment = department,
                feedbackBanner = null
            )
        }
    }

    fun setDoctorDepartmentFilter(department: Department?) {
        _uiState.update { it.copy(selectedDepartmentFilter = department) }
    }

    fun dismissReceipt() {
        _uiState.update { it.copy(latestReceipt = null) }
    }

    fun dismissFeedback() {
        _uiState.update { it.copy(feedbackBanner = null) }
    }

    fun buildPreviewPatientOrNull(): Patient? {
        val s = _uiState.value
        val age = s.ageText.toIntOrNull() ?: return null
        if (age !in 0..120 || s.patientName.isBlank() || s.primarySymptom.isBlank() || s.patientId.isBlank()) {
            return null
        }
        return runCatching {
            Patient(
                s.patientId,
                s.patientName,
                age,
                s.gender.ifBlank { "Unspecified" },
                s.primarySymptom,
                s.conditionCategory.ifBlank { "General" },
                s.severityLevel,
                s.preferredSlot,
                s.subsidyCategory
            )
        }.getOrNull()
    }

    fun bookAutoAssigned() {
        val patient = buildValidatedPatient() ?: return
        val targetDept = _uiState.value.activeDepartment
        try {
            val appointment = bookingService.bookAppointment(patient, targetDept)
            onBookingSuccess(appointment)
        } catch (ex: SlotUnavailableException) {
            onBookingError("Slot Unavailable", ex.message ?: "Requested slot is not available.")
        } catch (ex: InvalidBookingException) {
            onBookingError("Booking Rejected", ex.message ?: "Validation failed for this patient.")
        }
    }

    fun bookSpecificDoctor(doctorId: String, slot: String) {
        val patient = buildValidatedPatient() ?: return
        val targetDept = _uiState.value.activeDepartment
        try {
            val appointment = bookingService.bookAppointment(patient, targetDept, doctorId, slot)
            onBookingSuccess(appointment)
        } catch (ex: SlotUnavailableException) {
            onBookingError("Double-Booking Prevented", ex.message ?: "Slot already booked.")
        } catch (ex: InvalidBookingException) {
            onBookingError("Eligibility / Validation Error", ex.message ?: "Invalid booking request.")
        }
    }

    fun cancelAppointment(bookingId: String) {
        try {
            val cancelled = bookingService.cancelAppointment(bookingId)
            refreshServiceState(
                feedback = FeedbackBanner(
                    title = "Booking Cancelled",
                    message = "${cancelled.bookingId} cancelled. Slot ${cancelled.timeSlot} and assigned bay/bed restored.",
                    isError = false
                )
            )
        } catch (ex: InvalidBookingException) {
            onBookingError("Cancellation Failed", ex.message ?: "Unable to cancel booking.")
        }
    }

    fun updateProbeAge(ageText: String) {
        _uiState.update { it.copy(probeAgeText = ageText.filter { ch -> ch.isDigit() }.take(3)) }
    }

    fun updateProbeSeverity(severity: SeverityLevel) {
        _uiState.update { it.copy(probeSeverity = severity) }
    }

    fun updateProbeSubsidy(subsidy: SubsidyCategory) {
        _uiState.update { it.copy(probeSubsidy = subsidy) }
    }

    fun runPolymorphicShowcase() {
        val age = _uiState.value.probeAgeText.toIntOrNull()?.coerceIn(0, 120) ?: 30
        val severity = _uiState.value.probeSeverity
        val subsidy = _uiState.value.probeSubsidy
        val probe = Patient(
            "PROBE-01",
            "Probe Citizen",
            age,
            "Other",
            "chest pain & rash",
            "Diagnostic Probe",
            severity,
            "09:00 AM",
            subsidy
        )
        val lines = bookingService.runPolymorphicShowcase(probe)
        _uiState.update {
            it.copy(
                showcaseLines = lines,
                dispatchLogs = bookingService.dispatchLogs.toList()
            )
        }
    }

    fun sendTerminalCommand(command: String) {
        val promptBefore = consoleSession.promptText
        val response = consoleSession.handleInput(command)
        val appended = mutableListOf<TerminalEntry>()
        appended.add(TerminalEntry(terminalEntrySeq++, "$promptBefore$command", isInput = true))
        if (response.isNotEmpty()) {
            appended.add(TerminalEntry(terminalEntrySeq++, response.trimEnd(), isInput = false))
        }

        if (consoleSession.isExitRequested) {
            consoleSession = ConsoleSession(bookingService)
            appended.add(
                TerminalEntry(
                    terminalEntrySeq++,
                    "[Session restarted — live BookingService preserved]\n" + consoleSession.formatMainMenu(),
                    isInput = false
                )
            )
        }

        _uiState.update { state ->
            state.copy(
                terminalEntries = (state.terminalEntries + appended).takeLast(60),
                terminalPrompt = consoleSession.promptText,
                doctors = bookingService.allDoctors.toList(),
                wards = bookingService.hospitalWards.toList(),
                emergencyBays = bookingService.emergencyBays.toList(),
                appointments = bookingService.allAppointments.toList(),
                dispatchLogs = bookingService.dispatchLogs.toList()
            )
        }
    }

    fun resetTerminal() {
        consoleSession = ConsoleSession(bookingService)
        _uiState.update { state ->
            state.copy(
                terminalEntries = listOf(
                    TerminalEntry(terminalEntrySeq++, consoleSession.welcomeBanner, isInput = false)
                ),
                terminalPrompt = consoleSession.promptText
            )
        }
    }

    private fun buildValidatedPatient(): Patient? {
        val s = _uiState.value
        val age = s.ageText.toIntOrNull()
        if (age == null) {
            onBookingError("Invalid Age", "Please enter a numeric age between 0 and 120.")
            return null
        }
        return try {
            Patient(
                s.patientId,
                s.patientName,
                age,
                s.gender.ifBlank { "Unspecified" },
                s.primarySymptom,
                s.conditionCategory,
                s.severityLevel,
                s.preferredSlot,
                s.subsidyCategory
            )
        } catch (ex: IllegalArgumentException) {
            onBookingError("Invalid Patient Details", ex.message ?: "Please check input fields.")
            null
        }
    }

    private fun onBookingSuccess(appointment: Appointment) {
        val nextId = "OPD-${patientSeq++}"
        _uiState.update { state ->
            state.copy(
                patientId = nextId,
                latestReceipt = appointment,
                feedbackBanner = FeedbackBanner(
                    title = "Confirmed ${appointment.bookingId}",
                    message = "${appointment.patient.name} booked with ${appointment.doctor.name} (${appointment.timeSlot}).",
                    isError = false
                ),
                doctors = bookingService.allDoctors.toList(),
                wards = bookingService.hospitalWards.toList(),
                emergencyBays = bookingService.emergencyBays.toList(),
                appointments = bookingService.allAppointments.toList(),
                dispatchLogs = bookingService.dispatchLogs.toList()
            )
        }
    }

    private fun onBookingError(title: String, message: String) {
        _uiState.update { state ->
            state.copy(
                feedbackBanner = FeedbackBanner(title = title, message = message, isError = true),
                dispatchLogs = bookingService.dispatchLogs.toList()
            )
        }
    }

    private fun refreshServiceState(feedback: FeedbackBanner? = null) {
        _uiState.update { state ->
            state.copy(
                doctors = bookingService.allDoctors.toList(),
                wards = bookingService.hospitalWards.toList(),
                emergencyBays = bookingService.emergencyBays.toList(),
                appointments = bookingService.allAppointments.toList(),
                dispatchLogs = bookingService.dispatchLogs.toList(),
                feedbackBanner = feedback
            )
        }
    }

    private inline fun updateDraft(transform: HospitalUiState.() -> HospitalUiState) {
        _uiState.update { current ->
            val updated = current.transform()
            val rec = computeRecommendation(
                symptom = updated.primarySymptom,
                category = updated.conditionCategory,
                ageText = updated.ageText,
                severity = updated.severityLevel
            )
            updated.copy(recommendation = rec)
        }
    }

    private fun computeRecommendation(
        symptom: String,
        category: String,
        ageText: String,
        severity: SeverityLevel
    ): TriageRecommendation {
        val age = ageText.toIntOrNull()?.coerceIn(0, 120) ?: 30
        return bookingService.triageService.recommendDepartment(
            symptom.ifBlank { "general checkup" },
            category,
            age,
            severity
        )
    }
}
