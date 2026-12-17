package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.components.CareCard
import com.example.ui.components.CareChip
import com.example.ui.components.CarePrimaryButton
import com.example.ui.theme.CareRouteTheme
import com.example.ui.theme.CareSaffron
import com.example.ui.theme.TerminalBg
import com.example.ui.theme.TerminalBorder
import com.example.ui.theme.TerminalMint
import com.example.ui.theme.TerminalMuted
import com.example.ui.theme.TerminalSurface
import com.example.ui.theme.TerminalText
import com.example.viewmodel.HospitalUiState
import com.hospital.model.SeverityLevel
import com.hospital.model.SubsidyCategory

@Composable
fun ConsoleOopDrawerContent(
    uiState: HospitalUiState,
    onSendCommand: (String) -> Unit,
    onResetTerminal: () -> Unit,
    onProbeAgeChange: (String) -> Unit,
    onProbeSeverityChange: (SeverityLevel) -> Unit,
    onProbeSubsidyChange: (SubsidyCategory) -> Unit,
    onRunShowcase: () -> Unit,
    onCloseDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CareRouteTheme.colors
    var selectedSection by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("console_oop_drawer"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Developer Console",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.ink
                )
                Text(
                    text = "Pure Java CLI & Live OOP Dispatch",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.slate
                )
            }
            IconButton(
                onClick = onCloseDrawer,
                modifier = Modifier.testTag("close_dev_drawer_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close developer drawer",
                    tint = colors.ink
                )
            }
        }

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = selectedSection == 0,
                onClick = { selectedSection = 0 },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Terminal,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.testTag("segment_cli_console")
            ) {
                Text("Java CLI")
            }
            SegmentedButton(
                selected = selectedSection == 1,
                onClick = { selectedSection = 1 },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.AccountTree,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.testTag("segment_oop_inspector")
            ) {
                Text("OOP Trace")
            }
        }

        if (selectedSection == 0) {
            InteractiveCliPanel(
                uiState = uiState,
                onSendCommand = onSendCommand,
                onResetTerminal = onResetTerminal,
                modifier = Modifier.weight(1f)
            )
        } else {
            OopInspectorPanel(
                uiState = uiState,
                onProbeAgeChange = onProbeAgeChange,
                onProbeSeverityChange = onProbeSeverityChange,
                onProbeSubsidyChange = onProbeSubsidyChange,
                onRunShowcase = onRunShowcase,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InteractiveCliPanel(
    uiState: HospitalUiState,
    onSendCommand: (String) -> Unit,
    onResetTerminal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CareRouteTheme.colors
    var commandText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(uiState.terminalEntries.size) {
        if (uiState.terminalEntries.isNotEmpty()) {
            listState.animateScrollToItem(uiState.terminalEntries.lastIndex)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "com.hospital.app.Main",
                style = MaterialTheme.typography.labelMedium,
                color = colors.slate
            )
            IconButton(
                onClick = onResetTerminal,
                modifier = Modifier.testTag("reset_terminal_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Reset CLI session",
                    tint = colors.ink
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                "1" to "1: Book",
                "2" to "2: Doctors",
                "3" to "3: Tokens",
                "4" to "4: Cancel",
                "5" to "5: OOP",
                "6" to "6: Wards",
                "menu" to "Menu"
            ).forEach { (cmd, label) ->
                FilledTonalButton(
                    onClick = { onSendCommand(cmd) },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colors.inset,
                        contentColor = colors.ink
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("cli_quick_$cmd")
                ) {
                    Text(label, style = MaterialTheme.typography.labelSmall)
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = TerminalBg,
            border = BorderStroke(1.dp, TerminalBorder),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.terminalEntries, key = { it.id }) { entry ->
                    Text(
                        text = entry.text,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (entry.isInput) CareSaffron else TerminalText
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = TerminalSurface,
            border = BorderStroke(1.dp, TerminalBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = uiState.terminalPrompt,
                    style = MaterialTheme.typography.labelSmall,
                    color = TerminalMint
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = commandText,
                        onValueChange = { commandText = it },
                        placeholder = {
                            Text(
                                text = "Type option or value...",
                                style = MaterialTheme.typography.labelMedium,
                                color = TerminalMuted
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        textStyle = MaterialTheme.typography.labelMedium.copy(color = Color.White),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CareSaffron,
                            unfocusedBorderColor = TerminalBorder,
                            cursorColor = CareSaffron
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                onSendCommand(commandText)
                                commandText = ""
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cli_command_input")
                    )
                    IconButton(
                        onClick = {
                            onSendCommand(commandText)
                            commandText = ""
                        },
                        modifier = Modifier.testTag("cli_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send CLI input",
                            tint = CareSaffron
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OopInspectorPanel(
    uiState: HospitalUiState,
    onProbeAgeChange: (String) -> Unit,
    onProbeSeverityChange: (SeverityLevel) -> Unit,
    onProbeSubsidyChange: (SubsidyCategory) -> Unit,
    onRunShowcase: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CareRouteTheme.colors
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item {
            CareCard {
                Text(
                    text = "Java OOP Hierarchy",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Text(
                    text = """
                    Doctor (abstract, polymorphic subsidies)
                      ├── Cardiologist (ECG & stress lab)
                      ├── OrthopedicDoctor (X-ray & trauma)
                      ├── GeneralPhysician (Senior OPD waiver)
                      ├── Pediatrician (Age <= 17 & NICU)
                      └── Dermatologist (Dermoscopy & patch lab)

                    Appointment (abstract)
                      ├── StandardAppointment (Govt OPD Token)
                      └── PriorityEmergencyAppointment (Casualty Bay)
                    """.trimIndent(),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.slate,
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                )
            }
        }

        item {
            CareCard {
                Text(
                    text = "Polymorphic List<Doctor> Probe",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Text(
                    text = "Run dynamic dispatch across all Doctor subclasses with age, urgency, and scheme:",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.slate
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = uiState.probeAgeText,
                        onValueChange = onProbeAgeChange,
                        label = { Text("Age") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.navy,
                            unfocusedBorderColor = colors.border,
                            focusedTextColor = colors.ink,
                            unfocusedTextColor = colors.ink
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .width(84.dp)
                            .testTag("probe_age_input")
                    )
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SeverityLevel.values().forEach { sev ->
                            CareChip(
                                label = sev.name.take(3),
                                selected = uiState.probeSeverity == sev,
                                onClick = { onProbeSeverityChange(sev) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SubsidyCategory.values().forEach { tier ->
                        CareChip(
                            label = tier.shortCode,
                            selected = uiState.probeSubsidy == tier,
                            onClick = { onProbeSubsidyChange(tier) }
                        )
                    }
                }

                CarePrimaryButton(
                    text = "Run Dynamic Dispatch Probe",
                    onClick = onRunShowcase,
                    icon = Icons.Rounded.PlayArrow,
                    modifier = Modifier.testTag("run_polymorphic_probe_button")
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = TerminalBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .padding(12.dp)
                            .horizontalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        uiState.showcaseLines.forEach { line ->
                            Text(
                                text = line.replace("Rs.", "₹"),
                                style = MaterialTheme.typography.labelSmall,
                                color = TerminalText
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Live Dispatch Trace (${uiState.dispatchLogs.size})",
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink
            )
        }

        items(uiState.dispatchLogs) { log ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = TerminalSurface,
                border = BorderStroke(1.dp, TerminalBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "${log.timestamp}  |  ${log.referenceType} -> ${log.runtimeClass}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CareSaffron
                    )
                    Text(
                        text = "${log.methodSignature} => ${log.outcome.replace("Rs.", "₹")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TerminalText
                    )
                }
            }
        }
    }
}
