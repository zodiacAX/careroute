package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.CareCapacityBar
import com.example.ui.components.CareCard
import com.example.ui.components.CareChip
import com.example.ui.components.CareDivider
import com.example.ui.components.SubclassBadge
import com.example.ui.components.departmentIcon
import com.example.ui.theme.CareRouteTheme
import com.example.viewmodel.HospitalUiState
import com.hospital.model.Cardiologist
import com.hospital.model.Department
import com.hospital.model.Dermatologist
import com.hospital.model.Doctor
import com.hospital.model.EmergencyBay
import com.hospital.model.GeneralPhysician
import com.hospital.model.HospitalWard
import com.hospital.model.OrthopedicDoctor
import com.hospital.model.Pediatrician
import java.util.Locale

@Composable
fun DoctorsRosterScreen(
    uiState: HospitalUiState,
    onSelectDepartment: (Department?) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CareRouteTheme.colors
    val filteredDoctors = if (uiState.selectedDepartmentFilter == null) {
        uiState.doctors
    } else {
        uiState.doctors.filter { it.department == uiState.selectedDepartmentFilter }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("doctors_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Wards & Doctors",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.ink
                )
                Text(
                    text = "Live ward bed capacity, casualty bay status, and specialist OPD roster.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.slate
                )
            }
        }

        // Emergency Casualty Bays Status
        item {
            CareCard {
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
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = colors.accent
                        )
                        Text(
                            text = "Casualty Bays",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink
                        )
                    }
                    Text(
                        text = "${uiState.readyTraumaBays}/${uiState.emergencyBays.size} Ready",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (uiState.readyTraumaBays > 0) colors.emerald else colors.emergency
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.emergencyBays, key = { it.bayId }) { bay ->
                        EmergencyBayTile(bay)
                    }
                }
            }
        }

        // Ward Bed Availability Strip
        item {
            CareCard {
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
                            imageVector = Icons.Rounded.Bed,
                            contentDescription = null,
                            tint = colors.navy
                        )
                        Text(
                            text = "Department Ward Beds",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink
                        )
                    }
                    Text(
                        text = "${uiState.totalAvailableBeds}/${uiState.totalHospitalBeds} Open",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.emerald
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.wards, key = { it.wardId }) { ward ->
                        WardBedTile(ward)
                    }
                }
            }
        }

        // Department Filter
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    CareChip(
                        label = "All (${uiState.doctors.size})",
                        selected = uiState.selectedDepartmentFilter == null,
                        onClick = { onSelectDepartment(null) },
                        modifier = Modifier.testTag("filter_dept_all")
                    )
                }
                items(Department.values()) { dept ->
                    val count = uiState.doctors.count { it.department == dept }
                    CareChip(
                        label = "${dept.displayName} ($count)",
                        selected = uiState.selectedDepartmentFilter == dept,
                        onClick = { onSelectDepartment(dept) },
                        modifier = Modifier.testTag("filter_dept_${dept.name.lowercase(Locale.US)}")
                    )
                }
            }
        }

        items(filteredDoctors, key = { it.doctorId }) { doctor ->
            DoctorRosterCard(doctor = doctor)
        }
    }
}

@Composable
private fun EmergencyBayTile(bay: EmergencyBay) {
    val colors = CareRouteTheme.colors
    val occupied = bay.isOccupied
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (occupied) colors.emergencyContainer else colors.emeraldContainer,
        border = BorderStroke(
            1.dp,
            if (occupied) colors.emergency.copy(alpha = 0.4f) else colors.emerald.copy(alpha = 0.35f)
        ),
        modifier = Modifier.width(172.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = bay.bayId,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (occupied) colors.onEmergencyContainer else colors.onEmeraldContainer
            )
            Text(
                text = bay.bayName,
                style = MaterialTheme.typography.bodySmall,
                color = colors.ink
            )
            Text(
                text = if (occupied) "OCCUPIED (${bay.assignedBookingId})" else "STANDBY READY",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (occupied) colors.emergency else colors.emerald
            )
        }
    }
}

@Composable
private fun WardBedTile(ward: HospitalWard) {
    val colors = CareRouteTheme.colors
    val occupancyRatio = ward.occupiedBeds.toFloat() / ward.totalBeds.toFloat()
    val barColor = when {
        occupancyRatio >= 0.85f -> colors.emergency
        occupancyRatio >= 0.65f -> colors.marigold
        else -> colors.emerald
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.inset,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.width(182.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = ward.wardId,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.slate
                )
                if (ward.isIcuEquipped) {
                    Text(
                        text = "ICU",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.emerald
                    )
                }
            }
            Text(
                text = ward.wardName,
                style = MaterialTheme.typography.titleSmall,
                color = colors.ink
            )
            CareCapacityBar(
                progress = occupancyRatio,
                activeColor = barColor
            )
            Text(
                text = "${ward.availableBeds} open / ${ward.totalBeds} beds",
                style = MaterialTheme.typography.labelSmall,
                color = colors.slate
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DoctorRosterCard(doctor: Doctor) {
    val colors = CareRouteTheme.colors
    CareCard(
        modifier = Modifier.testTag("doctor_card_${doctor.doctorId}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.accentSoft,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = departmentIcon(doctor.department),
                        contentDescription = doctor.department.displayName,
                        tint = colors.accent,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = doctor.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SubclassBadge(doctor.javaClass.simpleName)
                        Text(
                            text = "${doctor.doctorId} • ${doctor.yearsExperience}y",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.muted
                        )
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = String.format(Locale.US, "₹%.0f", doctor.consultationFee),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                Text(
                    text = "OPD Tariff",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.muted
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.inset
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Badge,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = colors.navy
                    )
                    Text(
                        text = "Subclass Attributes (${doctor.javaClass.simpleName})",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.ink
                    )
                }
                Text(
                    text = subclassMetadataSummary(doctor),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.ink
                )
                Text(
                    text = "Protocol: ${doctor.consultationProtocol}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.slate
                )
            }
        }

        CareDivider()

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = colors.slate
            )
            Text(
                text = "OPD Slots (${doctor.availableSlots.size}/${doctor.allSlots.size} open)",
                style = MaterialTheme.typography.titleSmall,
                color = colors.ink
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            doctor.allSlots.forEach { slot ->
                val available = doctor.isSlotAvailable(slot)
                Surface(
                    shape = CircleShape,
                    color = if (available) colors.emeraldContainer else colors.emergencyContainer
                ) {
                    Text(
                        text = if (available) "$slot • Open" else "$slot • Booked",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (available) colors.onEmeraldContainer else colors.onEmergencyContainer,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

private fun subclassMetadataSummary(doctor: Doctor): String = when (doctor) {
    is Cardiologist -> "Sub-specialty: ${doctor.subSpecialty} | 12-Lead ECG: ${doctor.isEcgSupported} | Stress Lab: ${doctor.isStressTestSupported}"
    is OrthopedicDoctor -> "Mobility Focus: ${doctor.jointMobilityFocus} | On-site X-Ray Lab: ${doctor.hasXrayLabAccess()}"
    is GeneralPhysician -> "Tele-Follow-up: ${doctor.isTeleConsultAvailable} | Chronic Care Certified: ${doctor.isChronicCareCertified}"
    is Pediatrician -> "Max Patient Age: <= ${doctor.maxPatientAge} yrs | Neonatal Certified: ${doctor.isNeonatalCertified}"
    is Dermatologist -> "Digital Dermoscopy: ${doctor.isDermoscopyEnabled} | Allergy Patch Lab: ${doctor.hasAllergyPatchTesting()}"
    else -> doctor.specialtyCapabilities
}
