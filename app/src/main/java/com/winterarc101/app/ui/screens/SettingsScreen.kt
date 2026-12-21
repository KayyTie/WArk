package com.winterarc101.app.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.winterarc101.app.data.local.entity.CustomGoalEntity
import androidx.health.connect.client.PermissionController
import com.winterarc101.app.health.HealthConnectAvailability
import com.winterarc101.app.health.HealthConnectManager
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.winterarc101.app.data.model.WinterArcConstants
import com.winterarc101.app.domain.ArcTimeUtils
import com.winterarc101.app.ui.MainViewModel
import com.winterarc101.app.ui.WinterArcUiState
import com.winterarc101.app.ui.components.ArcCard
import com.winterarc101.app.ui.theme.WinterArcColors
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale

private enum class EditingTimeTarget {
    EVENING_LOG,
    PRE_BED,
    SUNDAY_WEIGH_IN,
    MEDS_LUNCH,
    MEDS_DINNER
}

private sealed interface PendingGoalAction {
    data object Add : PendingGoalAction
    data class Edit(val goal: CustomGoalEntity) : PendingGoalAction
    data class Delete(val goal: CustomGoalEntity) : PendingGoalAction
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: WinterArcUiState,
    viewModel: MainViewModel,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = state.settings

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted
    }

    val healthConnectPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (granted.isNotEmpty()) {
            viewModel.syncHealthConnect(force = false, showFeedback = true)
        } else {
            viewModel.refreshHealthConnectStatus()
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = viewModel.exportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val raw = context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader().readText()
                }
                if (raw != null) {
                    viewModel.importBackupJson(raw)
                }
            }
        }
    }

    var showNotificationSettings by remember { mutableStateOf(false) }
    var viewingJsonText by remember { mutableStateOf<String?>(null) }
    var pendingGoalAction by remember { mutableStateOf<PendingGoalAction?>(null) }
    var editingCustomGoal by remember { mutableStateOf<CustomGoalEntity?>(null) }
    var showCustomGoalEditor by remember { mutableStateOf(false) }
    var showWidgetCustomizer by remember { mutableStateOf(false) }

    if (showNotificationSettings) {
        NotificationSettingsScreen(
            settings = settings,
            contentPadding = contentPadding,
            onUpdateSettings = { viewModel.updateSettings(it) },
            onBack = { showNotificationSettings = false }
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WinterArcColors.AppBackgroundBrush),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Settings & Notifications",
                color = WinterArcColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Static Profile Summary
        item {
            ArcCard {
                Text(
                    text = "Profile & Timeline",
                    color = WinterArcColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Age ${WinterArcConstants.PROFILE_AGE} • ${WinterArcConstants.PROFILE_HEIGHT_CM.toInt()} cm • ${WinterArcConstants.PROFILE_SEX}",
                    color = WinterArcColors.IceBlue,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Dec 7, 2026 (Day 1) → Mar 18, 2027 (Day 101)",
                    color = WinterArcColors.TextMuted,
                    fontSize = 12.sp
                )
            }
        }

        // Notification Permission Card on Android 13+
        if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                ArcCard(
                    borderColor = WinterArcColors.PureWhite.copy(alpha = 0.65f),
                    dashedBorder = true
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ENABLE NOTIFICATIONS",
                                color = WinterArcColors.PureWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 1.2.sp
                            )
                            Text(
                                text = "Allow local reminders for evening logs, wind-down, and checkpoints.",
                                color = WinterArcColors.TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WinterArcColors.PureWhite,
                                contentColor = WinterArcColors.PureBlack
                            )
                        ) {
                            Text("Allow", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Connect Health Connect Card
        item {
            HealthConnectSettingsCard(
                availability = state.healthConnectAvailability,
                connected = state.healthConnectConnected,
                isSyncing = state.isHealthConnectSyncing,
                lastSyncMillis = settings.healthConnectLastSyncMillis,
                lastSyncDebug = settings.healthConnectLastSyncDebug,
                onConnectClick = {
                    when (state.healthConnectAvailability) {
                        HealthConnectAvailability.AVAILABLE -> {
                            healthConnectPermissionLauncher.launch(HealthConnectManager.REQUIRED_PERMISSIONS)
                        }
                        HealthConnectAvailability.UPDATE_REQUIRED,
                        HealthConnectAvailability.UNAVAILABLE -> {
                            runCatching {
                                context.startActivity(HealthConnectManager.buildInstallOrUpdateIntent())
                            }
                        }
                    }
                },
                onSyncNowClick = {
                    viewModel.syncHealthConnect(force = true, showFeedback = true)
                },
                onResyncAllWorkoutsClick = {
                    viewModel.resyncAllWorkouts()
                }
            )
        }

        // Notification Settings Navigation Row
        item {
            ArcCard(
                modifier = Modifier.clickable { showNotificationSettings = true }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = null,
                            tint = WinterArcColors.IceBlue
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Notification Settings",
                                color = WinterArcColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Reminders, check-ins, and medication alerts",
                                color = WinterArcColors.TextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Open Notification Settings",
                        tint = WinterArcColors.TextSecondary
                    )
                }
            }
        }

        // Manage Goals & Tasks (Settings-only, with confirmation)
        item {
            ArcCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Flag,
                            contentDescription = null,
                            tint = WinterArcColors.IceBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Goals & Tasks",
                                color = WinterArcColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Add, edit, or remove custom goals",
                                color = WinterArcColors.TextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Button(
                        onClick = { pendingGoalAction = PendingGoalAction.Add },
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF5BA4FF),
                            contentColor = Color(0xFF001C3A)
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                if (state.customGoals.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.customGoals.forEach { goal ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF0F1930),
                                border = BorderStroke(1.dp, Color(0xFF243558))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = goal.title,
                                            color = WinterArcColors.TextPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        )
                                        val freqLabel = when (goal.frequency) {
                                            "DAILY" -> "Daily"
                                            "WEEKLY" -> "Weekly"
                                            "MONTHLY" -> "Monthly"
                                            else -> "Custom days"
                                        }
                                        val typeLabel = when (goal.goalType) {
                                            "COUNTDOWN" -> "Countdown"
                                            "COUNTUP" -> "Countup"
                                            "COUNTER" -> "Counter"
                                            else -> "Task"
                                        }
                                        val prioLabel = if (goal.priority == "MANDATORY") "Mandatory" else "Optional"
                                        Text(
                                            text = "$freqLabel • $typeLabel • $prioLabel",
                                            color = if (goal.priority == "MANDATORY") Color(0xFF5BA4FF) else WinterArcColors.TextMuted,
                                            fontSize = 11.sp
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        TextButton(
                                            onClick = { pendingGoalAction = PendingGoalAction.Edit(goal) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Edit goal",
                                                tint = Color(0xFF5BA4FF)
                                            )
                                        }
                                        TextButton(
                                            onClick = { pendingGoalAction = PendingGoalAction.Delete(goal) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Delete goal",
                                                tint = Color(0xFFF87171)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No custom goals yet. Core 4 goals stay locked for consistency.",
                        color = WinterArcColors.TextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Widget Customization (compact launcher card -> opens popup with preview)
        item {
            val activeWidgetGoals = settings.widgetGoalKeys
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .size
                .coerceAtLeast(1)
            ArcCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Widgets,
                            contentDescription = null,
                            tint = WinterArcColors.IceBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Home Screen Widget",
                                color = WinterArcColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "$activeWidgetGoals goals • ${settings.widgetBorderWidthDp}dp border",
                                color = WinterArcColors.TextMuted,
                                fontSize = 12.sp
                            )
                        }
                    }
                    Button(
                        onClick = { showWidgetCustomizer = true },
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF5BA4FF),
                            contentColor = Color(0xFF001C3A)
                        )
                    ) {
                        Text("Customize", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // JSON Backup / Restore
        item {
            ArcCard {
                Text(
                    text = "Local Data Backup (JSON)",
                    color = WinterArcColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                Text(
                    text = "100% offline. Export or restore all daily logs, measurements, and settings.",
                    color = WinterArcColors.TextMuted,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            exportLauncher.launch("winter_arc_101_backup_${ArcTimeUtils.logicalToday()}.json")
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WinterArcColors.IceBlue,
                            contentColor = WinterArcColors.Background
                        )
                    ) {
                        Icon(Icons.Default.Upload, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export JSON", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = {
                            importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, WinterArcColors.Border),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WinterArcColors.TextPrimary)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Import JSON", fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                viewingJsonText = viewModel.exportBackupJson()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, WinterArcColors.Border),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WinterArcColors.TextPrimary)
                    ) {
                        Icon(Icons.Default.Code, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("View JSON", fontWeight = FontWeight.SemiBold)
                    }

                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                val json = viewModel.exportBackupJson()
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("WinterArc101Backup", json))
                                Toast.makeText(context, "JSON copied to clipboard", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, WinterArcColors.Border),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WinterArcColors.TextPrimary)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy JSON", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    viewingJsonText?.let { jsonText ->
        AlertDialog(
            onDismissRequest = { viewingJsonText = null },
            containerColor = WinterArcColors.SurfaceContainer,
            title = {
                Text(
                    text = "BACKUP JSON",
                    color = WinterArcColors.TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp
                )
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .background(WinterArcColors.SurfaceLowest, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .verticalScroll(rememberScrollState())
                        .horizontalScroll(rememberScrollState())
                ) {
                    Text(
                        text = jsonText,
                        color = WinterArcColors.TextSecondary,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("WinterArc101Backup", jsonText))
                        Toast.makeText(context, "JSON copied to clipboard", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("COPY", color = WinterArcColors.Primary, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewingJsonText = null }) {
                    Text("CLOSE", color = WinterArcColors.TextMuted)
                }
            }
        )
    }

    if (pendingGoalAction != null) {
        val action = pendingGoalAction!!
        val (title, body, confirmText) = when (action) {
            PendingGoalAction.Add -> Triple(
                "Add a New Goal?",
                "Are you sure you want to add a new goal? Keeping your plan focused helps protect consistency.",
                "Continue"
            )
            is PendingGoalAction.Edit -> Triple(
                "Modify \"${action.goal.title}\"?",
                "Are you sure you really want to edit this goal? Changing targets mid-arc affects your daily score.",
                "Edit Goal"
            )
            is PendingGoalAction.Delete -> Triple(
                "Remove \"${action.goal.title}\"?",
                "Are you sure you want to permanently remove this goal and its logs?",
                "Remove"
            )
        }
        AlertDialog(
            onDismissRequest = { pendingGoalAction = null },
            containerColor = Color(0xFF0D1730),
            titleContentColor = WinterArcColors.TextPrimary,
            textContentColor = WinterArcColors.TextSecondary,
            title = { Text(title, fontWeight = FontWeight.Bold) },
            text = { Text(body, fontSize = 13.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        when (action) {
                            PendingGoalAction.Add -> {
                                editingCustomGoal = null
                                showCustomGoalEditor = true
                            }
                            is PendingGoalAction.Edit -> {
                                editingCustomGoal = action.goal
                                showCustomGoalEditor = true
                            }
                            is PendingGoalAction.Delete -> {
                                viewModel.deleteCustomGoal(action.goal.id)
                            }
                        }
                        pendingGoalAction = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (action is PendingGoalAction.Delete) Color(0xFFF87171) else Color(0xFF5BA4FF),
                        contentColor = Color(0xFF001C3A)
                    )
                ) {
                    Text(confirmText, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingGoalAction = null }) {
                    Text("Cancel", color = WinterArcColors.TextMuted)
                }
            }
        )
    }

    if (showCustomGoalEditor) {
        CustomGoalEditorDialog(
            initialGoal = editingCustomGoal,
            onDismiss = {
                showCustomGoalEditor = false
                editingCustomGoal = null
            },
            onSave = { goal ->
                viewModel.upsertCustomGoal(goal)
                showCustomGoalEditor = false
                editingCustomGoal = null
            }
        )
    }

    if (showWidgetCustomizer) {
        WidgetCustomizationDialog(
            initialSettings = settings,
            customGoals = state.customGoals,
            dayNumber = state.currentDayNumber,
            streakDays = state.streakDays,
            onDismiss = { showWidgetCustomizer = false },
            onApply = { updated ->
                viewModel.updateSettings(updated)
                showWidgetCustomizer = false
            }
        )
    }
}

@Composable
private fun NotificationRow(
    title: String,
    description: String,
    hour: Int,
    minute: Int,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onPickTime: () -> Unit
) {
    Surface(
        color = WinterArcColors.CardElevated,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, WinterArcColors.Border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = WinterArcColors.TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(description, color = WinterArcColors.TextMuted, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = WinterArcColors.CardSurface,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, WinterArcColors.Border),
                    modifier = Modifier.clickable(onClick = onPickTime)
                ) {
                    Text(
                        text = formatTime12h(hour, minute),
                        color = WinterArcColors.IceBlue,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = WinterArcColors.Background,
                    checkedTrackColor = WinterArcColors.IceBlue
                )
            )
        }
    }
}

@Composable
private fun HealthConnectSettingsCard(
    availability: HealthConnectAvailability,
    connected: Boolean,
    isSyncing: Boolean,
    lastSyncMillis: Long,
    lastSyncDebug: String,
    onConnectClick: () -> Unit,
    onSyncNowClick: () -> Unit,
    onResyncAllWorkoutsClick: () -> Unit
) {
    val lastSyncLabel = remember(lastSyncMillis) {
        if (lastSyncMillis <= 0L) {
            "Never"
        } else {
            val formatter = DateTimeFormatter.ofPattern("MMM d, h:mm a", Locale.US)
            Instant.ofEpochMilli(lastSyncMillis).atZone(ZoneId.systemDefault()).format(formatter)
        }
    }

    val statusText = when {
        availability == HealthConnectAvailability.UNAVAILABLE -> "Not available on this device"
        availability == HealthConnectAvailability.UPDATE_REQUIRED -> "Health Connect update required"
        connected -> "Connected (Steps, Nutrition, Sleep & Workouts)"
        else -> "Permissions required"
    }

    val statusColor = when {
        connected -> WinterArcColors.PureWhite
        availability == HealthConnectAvailability.AVAILABLE -> WinterArcColors.TextSecondary
        else -> WinterArcColors.TextMuted
    }

    ArcCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = WinterArcColors.IceBlue
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Connect Health Connect",
                        color = WinterArcColors.TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = statusText,
                        color = statusColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Auto-syncs Steps, Calories, Protein, Sleep, and Workouts (e.g. Google Fit / HealthifyMe / Lyfta). Last synced: $lastSyncLabel",
            color = WinterArcColors.TextMuted,
            fontSize = 12.sp
        )
        if (lastSyncDebug.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = lastSyncDebug,
                color = WinterArcColors.TextSecondary,
                fontSize = 11.sp
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!connected) {
                Button(
                    onClick = onConnectClick,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WinterArcColors.IceBlue,
                        contentColor = WinterArcColors.Background
                    )
                ) {
                    Text(
                        text = if (availability == HealthConnectAvailability.AVAILABLE) {
                            "Grant Permissions"
                        } else {
                            "Install / Update"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Button(
                    onClick = onSyncNowClick,
                    enabled = !isSyncing,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = WinterArcColors.Emerald,
                        contentColor = WinterArcColors.Background
                    )
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isSyncing) "Syncing..." else "Sync Now", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onResyncAllWorkoutsClick,
                    enabled = !isSyncing,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, WinterArcColors.Border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = WinterArcColors.TextPrimary
                    )
                ) {
                    Text(
                        text = "Re-sync Workouts",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomGoalEditorDialog(
    initialGoal: CustomGoalEntity?,
    onDismiss: () -> Unit,
    onSave: (CustomGoalEntity) -> Unit
) {
    var title by remember(initialGoal) { mutableStateOf(initialGoal?.title ?: "") }
    var frequency by remember(initialGoal) { mutableStateOf(initialGoal?.frequency ?: "DAILY") }
    var frequencyMenuOpen by remember { mutableStateOf(false) }
    var customDays by remember(initialGoal) {
        mutableStateOf(
            initialGoal?.customDaysMask
                ?.split(",")
                ?.mapNotNull { it.trim().toIntOrNull() }
                ?.toSet()
                ?: setOf(1, 3, 5)
        )
    }
    var goalType by remember(initialGoal) { mutableStateOf(initialGoal?.goalType ?: "TASK") }
    var targetText by remember(initialGoal) {
        mutableStateOf(
            if (initialGoal == null) "1"
            else if (initialGoal.targetValue % 1.0 == 0.0) initialGoal.targetValue.toInt().toString()
            else initialGoal.targetValue.toString()
        )
    }
    var unit by remember(initialGoal) { mutableStateOf(initialGoal?.unit ?: "") }
    var priority by remember(initialGoal) { mutableStateOf(initialGoal?.priority ?: "MANDATORY") }
    var checkboxItems by remember(initialGoal) {
        mutableStateOf(
            initialGoal?.checkboxLabels
                ?.split("|")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?: emptyList()
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = WinterArcColors.TextPrimary,
        unfocusedTextColor = WinterArcColors.TextPrimary,
        focusedBorderColor = Color(0xFF5BA4FF),
        unfocusedBorderColor = Color(0xFF243558),
        focusedContainerColor = Color(0xFF0F1930),
        unfocusedContainerColor = Color(0xFF0F1930),
        focusedLabelColor = Color(0xFF5BA4FF),
        unfocusedLabelColor = Color(0xFF94A3B8)
    )

    val frequencyOptions = listOf(
        "DAILY" to "Daily",
        "WEEKLY" to "Weekly",
        "MONTHLY" to "Monthly",
        "CUSTOM" to "Custom"
    )
    val typeOptions = listOf(
        "COUNTDOWN" to "Countdown",
        "COUNTUP" to "Countup",
        "TASK" to "Task",
        "COUNTER" to "Counter"
    )
    val dayLabels = listOf(1 to "M", 2 to "T", 3 to "W", 4 to "T", 5 to "F", 6 to "S", 7 to "S")

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val formScrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .heightIn(max = 680.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF080F1E),
                border = BorderStroke(1.dp, Color(0xFF243558)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Text(
                        text = if (initialGoal == null) "New Goal" else "Edit Goal",
                        color = WinterArcColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(formScrollState),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    placeholder = { Text("e.g., Water 3L, Creatine, Reading", color = Color(0xFF64748B)) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Frequency Dropdown
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "FREQUENCY",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Box {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF13203C),
                            border = BorderStroke(1.dp, Color(0xFF243558)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { frequencyMenuOpen = true }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = frequencyOptions.firstOrNull { it.first == frequency }?.second ?: "Daily",
                                    color = WinterArcColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = Color(0xFF5BA4FF)
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = frequencyMenuOpen,
                            onDismissRequest = { frequencyMenuOpen = false },
                            containerColor = Color(0xFF13203C)
                        ) {
                            frequencyOptions.forEach { (key, label) ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = label,
                                            color = if (frequency == key) Color(0xFF5BA4FF) else WinterArcColors.TextPrimary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    onClick = {
                                        frequency = key
                                        frequencyMenuOpen = false
                                    }
                                )
                            }
                        }
                    }

                    if (frequency == "CUSTOM") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            dayLabels.forEach { (dayInt, dayChar) ->
                                val selected = customDays.contains(dayInt)
                                Surface(
                                    shape = CircleShape,
                                    color = if (selected) Color(0xFF5BA4FF) else Color(0xFF13203C),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) Color(0xFF5BA4FF) else Color(0xFF243558)
                                    ),
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            customDays = if (selected) {
                                                if (customDays.size > 1) customDays - dayInt else customDays
                                            } else {
                                                customDays + dayInt
                                            }
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayChar,
                                            color = if (selected) Color(0xFF001C3A) else WinterArcColors.TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Type Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "TYPE",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        typeOptions.forEach { (key, label) ->
                            val selected = goalType == key
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) Color(0xFF5BA4FF) else Color(0xFF13203C),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) Color(0xFF5BA4FF) else Color(0xFF243558)
                                ),
                                modifier = Modifier.clickable { goalType = key }
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) Color(0xFF001C3A) else WinterArcColors.TextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                if (goalType == "TASK") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "CHECKBOXES (OPTIONAL)",
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFF162C52),
                                border = BorderStroke(1.dp, Color(0xFF5BA4FF).copy(alpha = 0.6f)),
                                modifier = Modifier.clickable {
                                    if (checkboxItems.size < 6) {
                                        checkboxItems = checkboxItems + "Step ${checkboxItems.size + 1}"
                                    }
                                }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Add,
                                        contentDescription = null,
                                        tint = Color(0xFF5BA4FF)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Add",
                                        color = Color(0xFF5BA4FF),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        checkboxItems.forEachIndexed { idx, label ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedTextField(
                                    value = label,
                                    onValueChange = { updated ->
                                        checkboxItems = checkboxItems.toMutableList().also { it[idx] = updated }
                                    },
                                    label = { Text("Checkbox ${idx + 1}") },
                                    singleLine = true,
                                    colors = fieldColors,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(
                                    onClick = {
                                        checkboxItems = checkboxItems.toMutableList().also { it.removeAt(idx) }
                                    },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove checkbox", tint = Color(0xFFF87171))
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = targetText,
                            onValueChange = { input ->
                                if (input.matches(Regex("^\\d*(\\.\\d?)?$"))) {
                                    targetText = input
                                }
                            },
                            label = { Text("Target") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = unit,
                            onValueChange = { unit = it },
                            label = { Text("Unit") },
                            placeholder = { Text("e.g. ml, sets", color = Color(0xFF64748B)) },
                            singleLine = true,
                            colors = fieldColors,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Priority Selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "PRIORITY",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("MANDATORY" to "Mandatory", "OPTIONAL" to "Optional").forEach { (key, label) ->
                            val selected = priority == key
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) Color(0xFF162C52) else Color(0xFF13203C),
                                border = BorderStroke(
                                    1.5.dp,
                                    if (selected) Color(0xFF5BA4FF) else Color(0xFF243558)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { priority = key }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (selected) Color(0xFF5BA4FF) else WinterArcColors.TextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
                        if (formScrollState.canScrollForward) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(34.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0xFF080F1E))
                                        )
                                    )
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0F1930),
                border = BorderStroke(1.dp, Color(0xFF243558)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = WinterArcColors.TextMuted, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = {
                            val cleanTitle = title.trim()
                            if (cleanTitle.isEmpty()) return@Button
                            val parsedTarget = if (goalType == "TASK") 1.0 else (targetText.toDoubleOrNull()?.coerceAtLeast(0.5) ?: 1.0)
                            val mask = if (frequency == "CUSTOM") customDays.sorted().joinToString(",") else ""
                            val serializedCheckboxes = if (goalType == "TASK") {
                                checkboxItems.map { it.replace("|", "").trim() }.filter { it.isNotEmpty() }.joinToString("|")
                            } else ""
                            val effectiveStartDate = initialGoal?.startDate ?: ArcTimeUtils.logicalToday().toString()
                            onSave(
                                CustomGoalEntity(
                                    id = initialGoal?.id ?: 0L,
                                    title = cleanTitle,
                                    frequency = frequency,
                                    customDaysMask = mask,
                                    goalType = goalType,
                                    targetValue = parsedTarget,
                                    unit = unit.trim(),
                                    priority = priority,
                                    checkboxLabels = serializedCheckboxes,
                                    startDate = effectiveStartDate,
                                    isActive = true,
                                    createdAtEpochMillis = initialGoal?.createdAtEpochMillis ?: System.currentTimeMillis()
                                )
                            )
                        },
                        enabled = title.trim().isNotEmpty(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF5BA4FF),
                            contentColor = Color(0xFF001C3A)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Save Goal", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WidgetCustomizationDialog(
    initialSettings: com.winterarc101.app.data.local.entity.AppSettingsEntity,
    customGoals: List<CustomGoalEntity>,
    dayNumber: Int,
    streakDays: Int,
    onDismiss: () -> Unit,
    onApply: (com.winterarc101.app.data.local.entity.AppSettingsEntity) -> Unit
) {
    var draft by remember(initialSettings) { mutableStateOf(initialSettings) }
    var previewSize by remember { mutableStateOf("4x2") }
    val scrollState = rememberScrollState()

    val selectedKeys = remember(draft.widgetGoalKeys) {
        draft.widgetGoalKeys.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }
    val builtInOptions = listOf(
        "CALORIES" to "Calories",
        "PROTEIN" to "Protein",
        "STEPS" to "Steps",
        "SLEEP" to "Sleep",
        "CORE" to "Direct Core",
        "WORKOUTS" to "Workouts",
        "MEDS" to "Meds"
    )
    val allOptions = builtInOptions + customGoals.map { "CUSTOM_${it.id}" to it.title }

    // Matching Background & Border Color Pairs (plus extra bright borders)
    val colorPairs = listOf(
        Triple("#080F1E", "#243558", "Navy"),
        Triple("#000000", "#262626", "OLED"),
        Triple("#0F172A", "#334155", "Slate"),
        Triple("#141418", "#3F3F46", "Charcoal"),
        Triple("#0C1F3D", "#5BA4FF", "Ice Blue"),
        Triple("#081C15", "#10B981", "Emerald"),
        Triple("#061A21", "#06B6D4", "Teal"),
        Triple("#11102B", "#6366F1", "Indigo"),
        Triple("#190B24", "#A855F7", "Purple"),
        Triple("#1C1206", "#F59E0B", "Amber"),
        Triple("#1F0A10", "#EF4444", "Crimson"),
        Triple("#1E293B", "#E2E8F0", "White")
    )

    val bgColor = runCatching { Color(android.graphics.Color.parseColor(draft.widgetBgColorHex)) }
        .getOrElse { Color(0xFF080F1E) }
    val borderColor = runCatching { Color(android.graphics.Color.parseColor(draft.widgetBorderColorHex)) }
        .getOrElse { Color(0xFF243558) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .heightIn(max = 700.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF080F1E),
                border = BorderStroke(1.dp, Color(0xFF243558)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Widget Studio",
                            color = WinterArcColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("2x1", "2x2", "4x1", "4x2", "4x3").forEach { sz ->
                                val active = previewSize == sz
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (active) Color(0xFF5BA4FF) else Color(0xFF13203C),
                                    border = BorderStroke(1.dp, if (active) Color(0xFF5BA4FF) else Color(0xFF243558)),
                                    modifier = Modifier.clickable { previewSize = sz }
                                ) {
                                    Text(
                                        text = sz,
                                        color = if (active) Color(0xFF001C3A) else WinterArcColors.TextMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Live Widget Preview
                    WidgetLivePreviewBox(
                        previewSize = previewSize,
                        selectedKeys = selectedKeys,
                        allOptions = allOptions,
                        bgHex = draft.widgetBgColorHex,
                        bgColor = bgColor,
                        borderColor = borderColor,
                        borderWidthDp = draft.widgetBorderWidthDp,
                        dayNumber = dayNumber,
                        streakDays = streakDays
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(scrollState),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "GOALS SHOWN (${selectedKeys.size}/8)",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = "2×1: 2 • 2×2/4×1/4×2: 4 • 2×3+/4×3+: up to 8",
                                    color = Color(0xFF64748B),
                                    fontSize = 10.sp
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    allOptions.forEach { (key, label) ->
                                        val isSelected = selectedKeys.contains(key)
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (isSelected) Color(0xFF5BA4FF) else Color(0xFF13203C),
                                            border = BorderStroke(1.dp, if (isSelected) Color(0xFF5BA4FF) else Color(0xFF243558)),
                                            modifier = Modifier.clickable {
                                                val next = if (isSelected) {
                                                    if (selectedKeys.size > 1) selectedKeys - key else selectedKeys
                                                } else {
                                                    if (selectedKeys.size < 8) selectedKeys + key else selectedKeys
                                                }
                                                draft = draft.copy(widgetGoalKeys = next.joinToString(","))
                                            }
                                        ) {
                                            Text(
                                                text = label,
                                                color = if (isSelected) Color(0xFF001C3A) else WinterArcColors.TextPrimary,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "BACKGROUND COLOR",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp
                                    )
                                    val matchingBorder = colorPairs.firstOrNull {
                                        it.first.equals(draft.widgetBgColorHex, ignoreCase = true)
                                    }?.second
                                    if (matchingBorder != null && !draft.widgetBorderColorHex.equals(matchingBorder, ignoreCase = true)) {
                                        Text(
                                            text = "Match Border",
                                            color = Color(0xFF5BA4FF),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.clickable {
                                                draft = draft.copy(widgetBorderColorHex = matchingBorder)
                                            }
                                        )
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    colorPairs.forEach { (bgHex, borderPairHex, _) ->
                                        val selected = draft.widgetBgColorHex.equals(bgHex, ignoreCase = true)
                                        val swatchColor = Color(android.graphics.Color.parseColor(bgHex))
                                        Surface(
                                            shape = CircleShape,
                                            color = swatchColor,
                                            border = BorderStroke(
                                                width = if (selected) 2.5.dp else 1.dp,
                                                color = if (selected) Color(0xFF5BA4FF) else Color(0xFF475569)
                                            ),
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .clickable {
                                                    draft = draft.copy(
                                                        widgetBgColorHex = bgHex,
                                                        widgetBorderColorHex = borderPairHex
                                                    )
                                                }
                                        ) {
                                            if (selected) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = "Selected",
                                                        tint = Color(0xFF5BA4FF),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "BORDER COLOR",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    colorPairs.forEach { (_, borderHex, _) ->
                                        val selected = draft.widgetBorderColorHex.equals(borderHex, ignoreCase = true)
                                        val swatchColor = Color(android.graphics.Color.parseColor(borderHex))
                                        Surface(
                                            shape = CircleShape,
                                            color = swatchColor,
                                            border = BorderStroke(
                                                width = if (selected) 2.5.dp else 1.dp,
                                                color = if (selected) Color.White else Color(0xFF475569)
                                            ),
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .clickable { draft = draft.copy(widgetBorderColorHex = borderHex) }
                                        ) {
                                            if (selected) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = "Selected",
                                                        tint = if (borderHex == "#E2E8F0") Color.Black else Color.White,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "BORDER THICKNESS",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(0 to "None", 1 to "1dp", 2 to "2dp", 3 to "3dp").forEach { (dpVal, label) ->
                                        val selected = draft.widgetBorderWidthDp == dpVal
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (selected) Color(0xFF5BA4FF) else Color(0xFF13203C),
                                            border = BorderStroke(1.dp, if (selected) Color(0xFF5BA4FF) else Color(0xFF243558)),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { draft = draft.copy(widgetBorderWidthDp = dpVal) }
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label,
                                                    color = if (selected) Color(0xFF001C3A) else WinterArcColors.TextPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (scrollState.canScrollForward) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(32.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Color(0xFF080F1E))
                                        )
                                    )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0F1930),
                border = BorderStroke(1.dp, Color(0xFF243558)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = WinterArcColors.TextMuted, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = { onApply(draft) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF5BA4FF),
                            contentColor = Color(0xFF001C3A)
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Apply", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetLivePreviewBox(
    previewSize: String,
    selectedKeys: List<String>,
    allOptions: List<Pair<String, String>>,
    bgHex: String,
    bgColor: Color,
    borderColor: Color,
    borderWidthDp: Int,
    dayNumber: Int,
    streakDays: Int
) {
    val (heroPanelBg, trackGray, accentPrimary) = when (bgHex.uppercase(Locale.US)) {
        "#081C15" -> Triple(Color(0xFF0E2F23), Color(0xFF164232), Color(0xFF10B981))
        "#061A21" -> Triple(Color(0xFF0B2B36), Color(0xFF134152), Color(0xFF06B6D4))
        "#190B24" -> Triple(Color(0xFF29133B), Color(0xFF3E1E59), Color(0xFFA855F7))
        "#1C1206" -> Triple(Color(0xFF2E1E0B), Color(0xFF452E12), Color(0xFFF59E0B))
        "#1F0A10" -> Triple(Color(0xFF33121C), Color(0xFF4D1B2A), Color(0xFFF87171))
        "#11102B" -> Triple(Color(0xFF1D1B47), Color(0xFF2D2A6B), Color(0xFF818CF8))
        "#000000" -> Triple(Color(0xFF141418), Color(0xFF26262B), Color(0xFFE2E8F0))
        "#141418" -> Triple(Color(0xFF222228), Color(0xFF35353E), Color(0xFFE2E8F0))
        "#0F172A" -> Triple(Color(0xFF1E293B), Color(0xFF334155), Color(0xFF38BDF8))
        "#1E293B" -> Triple(Color(0xFF2B3A52), Color(0xFF3F5270), Color(0xFFE2E8F0))
        "#0C1F3D" -> Triple(Color(0xFF163363), Color(0xFF224B8F), Color(0xFF60A5FA))
        else -> Triple(Color(0xFF13203C), Color(0xFF1E2E4E), Color(0xFF5BA4FF))
    }
    val maxGoals = when (previewSize) {
        "2x1" -> 2
        "2x2", "4x1" -> 4
        "4x3" -> 8
        else -> 4
    }
    val previewHeight = when (previewSize) {
        "2x1", "4x1" -> 76.dp
        "4x3" -> 168.dp
        else -> 126.dp
    }
    val isNarrow = previewSize == "2x1" || previewSize == "2x2"
    val showHero = previewSize == "4x2" || previewSize == "4x3"
    val visible = selectedKeys.take(maxGoals)
    val labelMap = remember(allOptions) { allOptions.toMap() }
    val borderStroke = if (borderWidthDp > 0) BorderStroke(borderWidthDp.dp, borderColor) else null

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = bgColor,
            border = borderStroke,
            modifier = Modifier
                .fillMaxWidth(if (isNarrow) 0.62f else 1f)
                .height(previewHeight)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showHero) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = heroPanelBg,
                        modifier = Modifier
                            .width(70.dp)
                            .fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(7.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "DAY $dayNumber",
                                    color = Color(0xFFF1F5F9),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    maxLines = 1
                                )
                                Text(
                                    text = "/ 101",
                                    color = Color(0xFF64748B),
                                    fontSize = 9.sp,
                                    maxLines = 1
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = Color(0xFFFB923C),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "${streakDays}d",
                                    color = Color(0xFFF1F5F9),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    val rows = if (previewSize == "2x1" || previewSize == "4x1") listOf(visible) else visible.chunked(2)
                    rows.forEach { rowKeys ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            rowKeys.forEach { key ->
                                val title = (labelMap[key] ?: key).uppercase(Locale.US)
                                val ringClr = when (key) {
                                    "PROTEIN" -> Color(0xFF22C55E)
                                    else -> accentPrimary
                                }
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Canvas(modifier = Modifier.size(22.dp)) {
                                        drawArc(
                                            color = trackGray,
                                            startAngle = 0f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                        drawArc(
                                            color = ringClr,
                                            startAngle = -90f,
                                            sweepAngle = 250f,
                                            useCenter = false,
                                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                    Text(
                                        text = title,
                                        color = Color(0xFFF1F5F9),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (previewSize != "2x1" && previewSize != "4x1" && rowKeys.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatTime12h(hour24: Int, minute: Int): String {
    val amPm = if (hour24 < 12) "AM" else "PM"
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return String.format(Locale.US, "%d:%02d %s", hour12, minute, amPm)
}
