package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CareRouteTheme
import com.example.viewmodel.FeedbackBanner
import com.hospital.model.Appointment
import com.hospital.model.Department
import com.hospital.model.SeverityLevel
import com.hospital.model.SubsidyCategory
import java.util.Locale

@Composable
fun SeverityBadge(severity: SeverityLevel, modifier: Modifier = Modifier) {
    val colors = CareRouteTheme.colors
    val (bg, fg, icon) = when (severity) {
        SeverityLevel.LOW -> Triple(colors.emeraldContainer, colors.onEmeraldContainer, Icons.Rounded.CheckCircle)
        SeverityLevel.MEDIUM -> Triple(colors.marigoldContainer, colors.onMarigoldContainer, Icons.Rounded.WarningAmber)
        SeverityLevel.EMERGENCY -> Triple(colors.emergencyContainer, colors.onEmergencyContainer, Icons.Rounded.Bolt)
    }
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = severity.displayName.uppercase(Locale.US),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = fg
            )
        }
    }
}

@Composable
fun SubsidyBadge(subsidy: SubsidyCategory, modifier: Modifier = Modifier) {
    val colors = CareRouteTheme.colors
    val isFullWaiver = subsidy == SubsidyCategory.BPL
    val bg = if (isFullWaiver) colors.emeraldContainer else colors.infoContainer
    val fg = if (isFullWaiver) colors.onEmeraldContainer else colors.onInfoContainer

    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.22f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = subsidy.displayName,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = fg
            )
        }
    }
}

fun departmentIcon(department: Department): ImageVector = when (department) {
    Department.CARDIOLOGY -> Icons.Rounded.Favorite
    Department.ORTHOPEDICS -> Icons.Rounded.Healing
    Department.GENERAL_MEDICINE -> Icons.Rounded.MedicalServices
    Department.DERMATOLOGY -> Icons.Rounded.LocalHospital
    Department.PEDIATRICS -> Icons.Rounded.ChildCare
}

@Composable
fun SubclassBadge(className: String, modifier: Modifier = Modifier) {
    val colors = CareRouteTheme.colors
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = colors.inset,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Text(
            text = className,
            style = MaterialTheme.typography.labelSmall,
            color = colors.slate,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun FeedbackCallout(
    banner: FeedbackBanner,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CareRouteTheme.colors
    val containerColor = if (banner.isError) colors.emergencyContainer else colors.emeraldContainer
    val contentColor = if (banner.isError) colors.onEmergencyContainer else colors.onEmeraldContainer
    val accentColor = if (banner.isError) colors.emergency else colors.emerald

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("feedback_banner"),
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (banner.isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                contentDescription = banner.title,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = banner.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = contentColor
                )
                Text(
                    text = banner.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentColor
                )
            }
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_feedback_button")
            ) {
                Text("OK", color = accentColor, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ReceiptDialog(
    appointment: Appointment,
    onDismiss: () -> Unit
) {
    val colors = CareRouteTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = colors.surface,
        icon = {
            CareRouteEmblemBadge(size = 54.dp)
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CareRouteWordmark(style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (appointment.isPriority) {
                        "Casualty Bay Dispatched"
                    } else {
                        "OPD Parchee Confirmed"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (appointment.isPriority) colors.emergencyContainer else colors.emeraldContainer,
                    border = BorderStroke(
                        1.dp,
                        if (appointment.isPriority) colors.emergency.copy(alpha = 0.35f) else colors.emerald.copy(alpha = 0.35f)
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "${appointment.bookingId} • ${appointment.appointmentTypeLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (appointment.isPriority) colors.onEmergencyContainer else colors.onEmeraldContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = appointment.checkInInstructions,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (appointment.isPriority) colors.onEmergencyContainer else colors.onEmeraldContainer
                        )
                    }
                }
                ReceiptRow("Patient", "${appointment.patient.name} (${appointment.patient.age}y)")
                ReceiptRow("Scheme", appointment.patient.subsidyCategory.displayName)
                ReceiptRow("Department", "${appointment.department.displayName} (${appointment.department.wingCode})")
                ReceiptRow("Doctor", "${appointment.doctor.name} [${appointment.doctor.javaClass.simpleName}]")
                ReceiptRow("Time Slot", appointment.timeSlot)
                ReceiptRow("Protocol", appointment.doctor.consultationProtocol)
                if (appointment.subsidySavings > 0.0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Gross Tariff",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.slate
                        )
                        Text(
                            text = String.format(Locale.US, "₹%.0f", appointment.grossFee),
                            style = MaterialTheme.typography.labelMedium.copy(textDecoration = TextDecoration.LineThrough),
                            color = colors.slate
                        )
                    }
                }
                ReceiptRow(
                    "Payable Fee",
                    if (appointment.finalFee == 0.0) "₹0 (Free)" else String.format(Locale.US, "₹%.0f", appointment.finalFee),
                    highlight = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.navy,
                    contentColor = if (colors.isDark) colors.background else androidx.compose.ui.graphics.Color.White
                ),
                modifier = Modifier.testTag("close_receipt_button")
            ) {
                Text("Done", style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}

@Composable
private fun ReceiptRow(label: String, value: String, highlight: Boolean = false) {
    val colors = CareRouteTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = colors.slate,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = value,
            style = if (highlight) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodySmall,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
            color = if (highlight) colors.emerald else colors.ink
        )
    }
}
