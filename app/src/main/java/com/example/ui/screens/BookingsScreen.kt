package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.ui.components.CareCard
import com.example.ui.components.CareDivider
import com.example.ui.components.FeedbackCallout
import com.example.ui.components.ReceiptDialog
import com.example.ui.components.SeverityBadge
import com.example.ui.components.SubclassBadge
import com.example.ui.components.SubsidyBadge
import com.example.ui.theme.CareRouteTheme
import com.example.viewmodel.HospitalUiState
import com.hospital.model.Appointment
import java.util.Locale

@Composable
fun BookingsScreen(
    uiState: HospitalUiState,
    onCancelBooking: (String) -> Unit,
    onDismissFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CareRouteTheme.colors
    var inspectedReceipt by remember { mutableStateOf<Appointment?>(null) }

    if (inspectedReceipt != null) {
        ReceiptDialog(
            appointment = inspectedReceipt!!,
            onDismiss = { inspectedReceipt = null }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("bookings_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "OPD Tokens",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.ink
                )
                Text(
                    text = "Issued CareRoute OPD Parchees and Priority Casualty Dispatches.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.slate
                )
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

        if (uiState.appointments.isEmpty()) {
            item {
                CareCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EventNote,
                            contentDescription = null,
                            tint = colors.accent,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "No Active OPD Tokens",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink
                        )
                        Text(
                            text = "Register a patient in OPD Triage or open the CLI drawer to book a doctor.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.slate
                        )
                    }
                }
            }
        } else {
            items(uiState.appointments, key = { it.bookingId }) { appointment ->
                AppointmentCard(
                    appointment = appointment,
                    onViewReceipt = { inspectedReceipt = appointment },
                    onCancel = { onCancelBooking(appointment.bookingId) }
                )
            }
        }
    }
}

@Composable
private fun AppointmentCard(
    appointment: Appointment,
    onViewReceipt: () -> Unit,
    onCancel: () -> Unit
) {
    val colors = CareRouteTheme.colors
    val isCancelled = appointment.status == Appointment.Status.CANCELLED
    val isPriority = appointment.isPriority

    CareCard(
        borderColor = if (isPriority && !isCancelled) colors.emergency.copy(alpha = 0.5f) else colors.border,
        modifier = Modifier.testTag("appointment_card_${appointment.bookingId}")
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
                Text(
                    text = appointment.bookingId,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.ink
                )
                SubclassBadge(appointment.javaClass.simpleName)
            }

            Surface(
                shape = CircleShape,
                color = if (isCancelled) colors.emergencyContainer else colors.emeraldContainer
            ) {
                Text(
                    text = appointment.status.name,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isCancelled) colors.onEmergencyContainer else colors.onEmeraldContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        if (isPriority && !isCancelled) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.emergencyContainer
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = colors.emergency,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = appointment.appointmentTypeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onEmergencyContainer
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = "${appointment.patient.name} (${appointment.patient.age}y, ${appointment.patient.gender})",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.ink
                )
                SubsidyBadge(appointment.patient.subsidyCategory)
                Text(
                    text = "Symptom: ${appointment.patient.primarySymptom}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.slate
                )
                Text(
                    text = "${appointment.doctor.name} • ${appointment.department.displayName} • ${appointment.timeSlot}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = colors.ink
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (appointment.finalFee == 0.0) "FREE" else String.format(Locale.US, "₹%.0f", appointment.finalFee),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.emerald
                )
                if (appointment.subsidySavings > 0.0) {
                    Text(
                        text = String.format(Locale.US, "Gross ₹%.0f", appointment.grossFee),
                        style = MaterialTheme.typography.labelSmall.copy(textDecoration = TextDecoration.LineThrough),
                        color = colors.muted
                    )
                }
                SeverityBadge(appointment.patient.severityLevel)
            }
        }

        Text(
            text = appointment.checkInInstructions,
            style = MaterialTheme.typography.bodySmall,
            color = colors.slate
        )

        CareDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onViewReceipt,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("view_receipt_${appointment.bookingId}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ReceiptLong,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text("OPD Parchee", color = colors.ink, fontWeight = FontWeight.SemiBold)
            }

            if (!isCancelled) {
                OutlinedButton(
                    onClick = onCancel,
                    shape = CircleShape,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.emergency),
                    border = BorderStroke(1.dp, colors.emergency.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("cancel_booking_${appointment.bookingId}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cancel,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Cancel & Free Slot")
                }
            }
        }
    }
}
