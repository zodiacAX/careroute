package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.CareCapacityBar
import com.example.ui.components.CareCard
import com.example.ui.components.CareChip
import com.example.ui.components.CareDivider
import com.example.ui.components.CarePrimaryButton
import com.example.ui.components.CareRouteWordmark
import com.example.ui.components.FeedbackCallout
import com.example.ui.components.SeverityBadge
import com.example.ui.components.SubclassBadge
import com.example.ui.components.SubsidyBadge
import com.example.ui.components.departmentIcon
import com.example.ui.theme.CareRouteTheme
import com.example.viewmodel.HospitalUiState
import com.hospital.model.Department
import com.hospital.model.Doctor
import com.hospital.model.Patient
import com.hospital.model.SeverityLevel
import com.hospital.model.SubsidyCategory
import com.hospital.service.BookingService
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TriageBookingScreen(
    uiState: HospitalUiState,
    previewPatient: Patient?,
    onPatientIdChange: (String) -> Unit,
    onPatientNameChange: (String) -> Unit,
    onAgeChange: (String) -> Unit,
    onGenderChange: (String) -> Unit,
    onSubsidyChange: (SubsidyCategory) -> Unit,
    onSymptomChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onSeverityChange: (SeverityLevel) -> Unit,
    onSlotChange: (String) -> Unit,
    onApplyQuickCase: (String, String, String, SubsidyCategory, String, String, SeverityLevel) -> Unit,
    onOverrideDepartment: (Department?) -> Unit,
    onAutoBook: () -> Unit,
    onBookDoctorSlot: (String, String) -> Unit,
    onDismissFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CareRouteTheme.colors
    val activeDepartment = uiState.activeDepartment
    val departmentDoctors = uiState.doctors.filter { it.department == activeDepartment }
    val activeWard = uiState.wards.firstOrNull { it.department == activeDepartment }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = colors.navy,
        unfocusedBorderColor = colors.border,
        focusedLabelColor = colors.navy,
        unfocusedLabelColor = colors.slate,
        focusedTextColor = colors.ink,
        unfocusedTextColor = colors.ink,
        cursorColor = colors.accent
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("triage_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // CareRoute Hero Card featuring the uploaded CareRoute Logo & Live Hospital Readiness
        item {
            CareCard(
                containerColor = colors.surface,
                borderColor = colors.border,
                cornerRadius = 22.dp,
                contentPadding = 16.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFFF8F9F1),
                        border = BorderStroke(1.dp, colors.marigold.copy(alpha = 0.45f)),
                        modifier = Modifier.size(104.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_careroute_full),
                            contentDescription = stringResource(R.string.triage_banner_desc),
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.accentSoft
                        ) {
                            Text(
                                text = "District Govt Hospital OPD",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.accent,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        CareRouteWordmark(style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "PM-JAY / BPL, Senior Citizen & CGHS OPD routing",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.slate
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.inset,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = "Ward Beds",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.slate
                            )
                            Text(
                                text = "${uiState.totalAvailableBeds}/${uiState.totalHospitalBeds} open",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.ink
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.emeraldContainer,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = "Casualty Bays",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onEmeraldContainer
                            )
                            Text(
                                text = "${uiState.readyTraumaBays}/${uiState.emergencyBays.size} ready",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.emerald
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.marigoldContainer,
                        modifier = Modifier.weight(0.75f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                            Text(
                                text = "Scheme",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onMarigoldContainer
                            )
                            Text(
                                text = uiState.subsidyCategory.shortCode,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.onMarigoldContainer
                            )
                        }
                    }
                }
            }
        }

        if (uiState.feedbackBanner != null) {
            item {
                FeedbackCallout(
                    banner = uiState.feedbackBanner,
                    onDismiss = onDismissFeedback
                )
            }
        }

        // Quick Indian OPD Cases
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Quick OPD Cases",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        PresetScenarioTile(
                            title = "BPL Cardiac",
                            subtitle = "Emergency • ₹0",
                            tag = "preset_cardiac"
                        ) {
                            onApplyQuickCase(
                                "Ramesh Yadav", "58", "Male", SubsidyCategory.BPL,
                                "Severe chest pain & ghabrahat", "Cardiac", SeverityLevel.EMERGENCY
                            )
                        }
                    }
                    item {
                        PresetScenarioTile(
                            title = "Senior OPD",
                            subtitle = "Age 69 • ₹0",
                            tag = "preset_senior"
                        ) {
                            onApplyQuickCase(
                                "Kamala Devi", "69", "Female", SubsidyCategory.SENIOR_CITIZEN,
                                "Mild fever & cough", "OPD", SeverityLevel.LOW
                            )
                        }
                    }
                    item {
                        PresetScenarioTile(
                            title = "Child Fever",
                            subtitle = "Age 7 • ₹0",
                            tag = "preset_pediatric"
                        ) {
                            onApplyQuickCase(
                                "Ananya Verma", "7", "Female", SubsidyCategory.BPL,
                                "High fever & ear ache", "Pediatric", SeverityLevel.MEDIUM
                            )
                        }
                    }
                    item {
                        PresetScenarioTile(
                            title = "CGHS Ortho",
                            subtitle = "80% Covered",
                            tag = "preset_ortho"
                        ) {
                            onApplyQuickCase(
                                "Suresh Nair", "34", "Male", SubsidyCategory.GOVT_STAFF,
                                "Twisted knee & joint swelling", "Ortho", SeverityLevel.MEDIUM
                            )
                        }
                    }
                }
            }
        }

        // Simple Patient Parchee Intake Card
        item {
            CareCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.accentSoft,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Patient Parchee",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.ink
                        )
                        Text(
                            text = "Citizen details & government subsidy scheme",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.slate
                        )
                    }
                }

                CareDivider()

                val fieldShape = RoundedCornerShape(14.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.patientId,
                        onValueChange = onPatientIdChange,
                        label = { Text("OPD No.") },
                        singleLine = true,
                        shape = fieldShape,
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(0.36f)
                            .testTag("patient_id_input")
                    )
                    OutlinedTextField(
                        value = uiState.patientName,
                        onValueChange = onPatientNameChange,
                        label = { Text("Patient Name") },
                        singleLine = true,
                        shape = fieldShape,
                        colors = fieldColors,
                        modifier = Modifier
                            .weight(0.64f)
                            .testTag("patient_name_input")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = uiState.ageText,
                        onValueChange = onAgeChange,
                        label = { Text("Age") },
                        singleLine = true,
                        shape = fieldShape,
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(0.32f)
                            .testTag("patient_age_input")
                    )
                    Row(
                        modifier = Modifier.weight(0.68f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Male", "Female", "Other").forEach { g ->
                            CareChip(
                                label = g,
                                selected = uiState.gender.equals(g, ignoreCase = true),
                                onClick = { onGenderChange(g) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("gender_chip_${g.lowercase(Locale.US)}")
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = uiState.primarySymptom,
                    onValueChange = onSymptomChange,
                    label = { Text("Primary Symptom (auto-picks dept)") },
                    singleLine = true,
                    shape = fieldShape,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("patient_symptom_input")
                )

                Text(
                    text = "Govt Scheme",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SubsidyCategory.values().forEach { tier ->
                        CareChip(
                            label = tier.displayName,
                            selected = uiState.subsidyCategory == tier,
                            onClick = { onSubsidyChange(tier) },
                            modifier = Modifier.testTag("subsidy_chip_${tier.name.lowercase(Locale.US)}")
                        )
                    }
                }
                Text(
                    text = uiState.subsidyCategory.policyDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.emerald
                )

                Text(
                    text = "Urgency Level",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SeverityLevel.values().forEach { level ->
                        val selected = uiState.severityLevel == level
                        val isEmerg = level == SeverityLevel.EMERGENCY
                        CareChip(
                            label = level.displayName,
                            selected = selected,
                            onClick = { onSeverityChange(level) },
                            selectedContainerColor = if (isEmerg) colors.emergency else colors.navy,
                            selectedContentColor = if (colors.isDark && !isEmerg) colors.background else Color.White,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("severity_chip_${level.name.lowercase(Locale.US)}")
                        )
                    }
                }

                Text(
                    text = "Preferred OPD Slot",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BookingService.STANDARD_SLOTS.forEach { slot ->
                        CareChip(
                            label = slot,
                            selected = uiState.preferredSlot == slot,
                            onClick = { onSlotChange(slot) },
                            selectedContainerColor = colors.accent,
                            selectedContentColor = Color.White,
                            modifier = Modifier.testTag("slot_chip_${slot.replace(" ", "_").replace(":", "")}")
                        )
                    }
                }
            }
        }

        // Assigned Department & Instant Token Dispatch Card
        item {
            val isEmergency = uiState.severityLevel == SeverityLevel.EMERGENCY
            CareCard(
                containerColor = if (isEmergency) colors.emergencyContainer.copy(alpha = 0.55f) else colors.surface,
                borderColor = if (isEmergency) colors.emergency.copy(alpha = 0.5f) else colors.marigold.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (isEmergency) colors.emergency else colors.accent
                        )
                        Text(
                            text = stringResource(R.string.auto_route_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink
                        )
                    }
                    SeverityBadge(severity = uiState.severityLevel)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.inset,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Icon(
                            imageVector = departmentIcon(uiState.recommendation.recommendedDepartment),
                            contentDescription = null,
                            tint = if (isEmergency) colors.emergency else colors.navy,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${uiState.recommendation.recommendedDepartment.displayName} (${uiState.recommendation.recommendedDepartment.wingCode})",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.ink
                        )
                        Text(
                            text = uiState.recommendation.rationale,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.slate
                        )
                    }
                }

                if (activeWard != null) {
                    val occupancyRatio = activeWard.occupiedBeds.toFloat() / activeWard.totalBeds.toFloat()
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.inset
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bed,
                                        contentDescription = null,
                                        tint = colors.emerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = activeWard.wardName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.ink
                                    )
                                }
                                Text(
                                    text = "${activeWard.availableBeds}/${activeWard.totalBeds} beds open",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.emerald
                                )
                            }
                            CareCapacityBar(
                                progress = occupancyRatio,
                                activeColor = if (occupancyRatio > 0.8f) colors.emergency else colors.emerald
                            )
                        }
                    }
                }

                CareDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            tint = colors.slate,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.manual_override_label),
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.ink
                        )
                    }
                    if (uiState.isManualOverrideActive) {
                        TextButton(onClick = { onOverrideDepartment(null) }) {
                            Text("Reset", color = colors.accent, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Department.values().forEach { dept ->
                        val isActive = activeDepartment == dept
                        CareChip(
                            label = dept.displayName,
                            selected = isActive,
                            onClick = {
                                if (dept == uiState.recommendation.recommendedDepartment) {
                                    onOverrideDepartment(null)
                                } else {
                                    onOverrideDepartment(dept)
                                }
                            },
                            modifier = Modifier.testTag("override_dept_${dept.name.lowercase(Locale.US)}")
                        )
                    }
                }

                CarePrimaryButton(
                    text = if (isEmergency) {
                        "Casualty Dispatch • ${activeDepartment.displayName}"
                    } else {
                        "Book OPD Token (${uiState.preferredSlot})"
                    },
                    onClick = onAutoBook,
                    containerColor = if (isEmergency) colors.emergency else colors.navy,
                    badgeColor = if (isEmergency) Color(0xFF991B1B) else colors.accent,
                    icon = if (isEmergency) Icons.Rounded.Bolt else Icons.AutoMirrored.Rounded.ArrowForward,
                    modifier = Modifier.testTag("auto_book_button")
                )
            }
        }

        // Eligible Doctors Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "Doctors in ${activeDepartment.displayName}",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                Text(
                    text = "Tap any slot to issue an OPD Parchee under ${uiState.subsidyCategory.displayName}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.slate
                )
            }
        }

        items(departmentDoctors, key = { it.doctorId }) { doctor ->
            PolymorphicDoctorCandidateCard(
                doctor = doctor,
                previewPatient = previewPatient,
                preferredSlot = uiState.preferredSlot,
                onBookSlot = { slot -> onBookDoctorSlot(doctor.doctorId, slot) }
            )
        }
    }
}

@Composable
private fun PresetScenarioTile(
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    val colors = CareRouteTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier
            .heightIn(min = 56.dp)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.ink
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colors.accent
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PolymorphicDoctorCandidateCard(
    doctor: Doctor,
    previewPatient: Patient?,
    preferredSlot: String,
    onBookSlot: (String) -> Unit
) {
    val colors = CareRouteTheme.colors
    val eligible = previewPatient?.let { doctor.canTreat(it) } ?: true
    val grossFee = previewPatient?.let { doctor.calculateGrossFee(it) } ?: doctor.consultationFee
    val netFee = previewPatient?.let { doctor.calculateFee(it) } ?: doctor.consultationFee
    val eligibilityReason = previewPatient?.let { doctor.getEligibilityReason(it) } ?: doctor.specialtyCapabilities

    CareCard(
        borderColor = if (eligible) colors.border else colors.emergency.copy(alpha = 0.5f),
        modifier = Modifier.testTag("candidate_doctor_${doctor.doctorId}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = doctor.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink
                    )
                    SubclassBadge(doctor.javaClass.simpleName)
                }
                Text(
                    text = "${doctor.doctorId} • ${doctor.yearsExperience}y exp • ${doctor.specialtyCapabilities}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.slate
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (netFee == 0.0) "FREE" else String.format(Locale.US, "₹%.0f", netFee),
                    style = MaterialTheme.typography.titleLarge,
                    color = if (eligible) colors.emerald else colors.emergency
                )
                if (grossFee > netFee) {
                    Text(
                        text = String.format(Locale.US, "₹%.0f", grossFee),
                        style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                        color = colors.muted
                    )
                } else {
                    Text(
                        text = String.format(Locale.US, "Tariff ₹%.0f", doctor.consultationFee),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.muted
                    )
                }
            }
        }

        if (previewPatient != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SubsidyBadge(previewPatient.subsidyCategory)
                Text(
                    text = doctor.getFeeBreakdown(previewPatient).replace("Rs.", "₹"),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.info
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (eligible) colors.emeraldContainer else colors.emergencyContainer
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(11.dp)) {
                Text(
                    text = eligibilityReason.replace("Rs. ", "₹"),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = if (eligible) colors.onEmeraldContainer else colors.onEmergencyContainer
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Protocol: ${doctor.consultationProtocol}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.slate
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            doctor.allSlots.forEach { slot ->
                val available = doctor.isSlotAvailable(slot)
                val isPreferred = slot == preferredSlot
                val activeFg = if (colors.isDark) colors.background else Color.White
                OutlinedButton(
                    onClick = { onBookSlot(slot) },
                    shape = CircleShape,
                    border = BorderStroke(
                        width = 1.dp,
                        color = when {
                            !available -> colors.border
                            isPreferred -> colors.navy
                            else -> colors.border
                        }
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = when {
                            !available -> colors.inset
                            isPreferred -> colors.navy
                            else -> colors.surface
                        },
                        contentColor = when {
                            !available -> colors.muted
                            isPreferred -> activeFg
                            else -> colors.ink
                        }
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("book_${doctor.doctorId}_${slot.replace(" ", "_")}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MedicalServices,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (available) slot else "$slot (Full)",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
