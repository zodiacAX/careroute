package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bed
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.MedicalInformation
import androidx.compose.material.icons.rounded.Bed
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MedicalInformation
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.CareRouteEmblemBadge
import com.example.ui.components.CareRouteWordmark
import com.example.ui.components.ReceiptDialog
import com.example.ui.screens.BookingsScreen
import com.example.ui.screens.ConsoleOopDrawerContent
import com.example.ui.screens.DoctorsRosterScreen
import com.example.ui.screens.TriageBookingScreen
import com.example.ui.theme.CareRouteAppTheme
import com.example.ui.theme.CareRouteTheme
import com.example.viewmodel.AppTab
import com.example.viewmodel.HospitalViewModel
import com.hospital.model.Appointment

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isDarkTheme by rememberSaveable { mutableStateOf(false) }
            CareRouteAppTheme(darkTheme = isDarkTheme) {
                CareRouteApp(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { isDarkTheme = !isDarkTheme }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareRouteApp(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    viewModel: HospitalViewModel = viewModel()
) {
    val colors = CareRouteTheme.colors
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by rememberSaveable { mutableStateOf(AppTab.TRIAGE) }
    var isDevDrawerOpen by rememberSaveable { mutableStateOf(false) }
    val activeBookingsCount = uiState.appointments.count { it.status == Appointment.Status.CONFIRMED }

    if (uiState.latestReceipt != null) {
        ReceiptDialog(
            appointment = uiState.latestReceipt!!,
            onDismiss = viewModel::dismissReceipt
        )
    }

    if (isDevDrawerOpen) {
        BackHandler { isDevDrawerOpen = false }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 640.dp

        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = colors.background,
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = colors.background,
                            titleContentColor = colors.ink
                        ),
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CareRouteEmblemBadge(size = 38.dp)
                                CareRouteWordmark(style = MaterialTheme.typography.titleLarge)
                            }
                        },
                        actions = {
                            Surface(
                                onClick = onToggleTheme,
                                shape = CircleShape,
                                color = colors.surface,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .size(48.dp)
                                    .testTag("theme_toggle_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                        contentDescription = stringResource(R.string.theme_toggle_desc),
                                        tint = colors.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Surface(
                                onClick = { isDevDrawerOpen = true },
                                shape = CircleShape,
                                color = colors.surface,
                                border = BorderStroke(1.dp, colors.border),
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .heightIn(min = 48.dp)
                                    .testTag("open_dev_drawer_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Terminal,
                                        contentDescription = stringResource(R.string.dev_drawer_trigger),
                                        tint = colors.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.dev_drawer_trigger),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.ink
                                    )
                                }
                            }
                        }
                    )
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = colors.background
                        ) {
                            AppTab.values().forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = Color.White,
                                        selectedTextColor = colors.navy,
                                        indicatorColor = colors.navy,
                                        unselectedIconColor = colors.slate,
                                        unselectedTextColor = colors.slate
                                    ),
                                    icon = {
                                        TabIcon(
                                            tab = tab,
                                            selected = selected,
                                            activeBookingsCount = activeBookingsCount,
                                            tint = if (selected) {
                                                if (colors.isDark) colors.background else Color.White
                                            } else {
                                                colors.slate
                                            }
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(tabLabelRes(tab)),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_rail_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        val contentModifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 780.dp)

                        when (currentTab) {
                            AppTab.TRIAGE -> TriageBookingScreen(
                                uiState = uiState,
                                previewPatient = viewModel.buildPreviewPatientOrNull(),
                                onPatientIdChange = viewModel::updatePatientId,
                                onPatientNameChange = viewModel::updatePatientName,
                                onAgeChange = viewModel::updateAgeText,
                                onGenderChange = viewModel::updateGender,
                                onSubsidyChange = viewModel::updateSubsidyCategory,
                                onSymptomChange = viewModel::updateSymptom,
                                onCategoryChange = viewModel::updateCategory,
                                onSeverityChange = viewModel::updateSeverity,
                                onSlotChange = viewModel::updatePreferredSlot,
                                onApplyQuickCase = viewModel::applyQuickCase,
                                onOverrideDepartment = viewModel::setManualOverride,
                                onAutoBook = viewModel::bookAutoAssigned,
                                onBookDoctorSlot = viewModel::bookSpecificDoctor,
                                onDismissFeedback = viewModel::dismissFeedback,
                                modifier = contentModifier
                            )

                            AppTab.WARDS_DOCTORS -> DoctorsRosterScreen(
                                uiState = uiState,
                                onSelectDepartment = viewModel::setDoctorDepartmentFilter,
                                modifier = contentModifier
                            )

                            AppTab.BOOKINGS -> BookingsScreen(
                                uiState = uiState,
                                onCancelBooking = viewModel::cancelAppointment,
                                onDismissFeedback = viewModel::dismissFeedback,
                                modifier = contentModifier
                            )
                        }
                    }
                }
            }

            // Bottom Clean Pill Navigation Dock
            if (!useRail) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.border),
                        shadowElevation = 6.dp,
                        modifier = Modifier.widthIn(max = 440.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppTab.values().forEach { tab ->
                                val selected = currentTab == tab
                                val activeFg = if (colors.isDark) colors.background else Color.White
                                Surface(
                                    onClick = { currentTab = tab },
                                    shape = CircleShape,
                                    color = if (selected) colors.navy else Color.Transparent,
                                    contentColor = if (selected) activeFg else colors.slate,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("nav_tab_${tab.name.lowercase()}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TabIcon(
                                            tab = tab,
                                            selected = selected,
                                            activeBookingsCount = activeBookingsCount,
                                            tint = if (selected) activeFg else colors.slate
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(tabLabelRes(tab)),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Slide-over Developer Drawer
        AnimatedVisibility(
            visible = isDevDrawerOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { isDevDrawerOpen = false }
                    )
            )
        }

        AnimatedVisibility(
            visible = isDevDrawerOpen,
            enter = slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            ),
            exit = slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = spring(stiffness = Spring.StiffnessMedium)
            ),
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.border),
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = 420.dp)
                    .padding(start = 24.dp)
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                ConsoleOopDrawerContent(
                    uiState = uiState,
                    onSendCommand = viewModel::sendTerminalCommand,
                    onResetTerminal = viewModel::resetTerminal,
                    onProbeAgeChange = viewModel::updateProbeAge,
                    onProbeSeverityChange = viewModel::updateProbeSeverity,
                    onProbeSubsidyChange = viewModel::updateProbeSubsidy,
                    onRunShowcase = viewModel::runPolymorphicShowcase,
                    onCloseDrawer = { isDevDrawerOpen = false }
                )
            }
        }
    }
}

@Composable
private fun TabIcon(
    tab: AppTab,
    selected: Boolean,
    activeBookingsCount: Int,
    tint: Color
) {
    val colors = CareRouteTheme.colors
    val icon = when (tab) {
        AppTab.TRIAGE -> if (selected) Icons.Rounded.MedicalInformation else Icons.Outlined.MedicalInformation
        AppTab.WARDS_DOCTORS -> if (selected) Icons.Rounded.Bed else Icons.Outlined.Bed
        AppTab.BOOKINGS -> if (selected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
    }
    val label = stringResource(tabLabelRes(tab))

    if (tab == AppTab.BOOKINGS && activeBookingsCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = colors.accent,
                    contentColor = Color.White
                ) { Text(activeBookingsCount.toString()) }
            }
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
        }
    } else {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
    }
}

private fun tabLabelRes(tab: AppTab): Int = when (tab) {
    AppTab.TRIAGE -> R.string.nav_triage
    AppTab.WARDS_DOCTORS -> R.string.nav_wards_doctors
    AppTab.BOOKINGS -> R.string.nav_bookings
}
