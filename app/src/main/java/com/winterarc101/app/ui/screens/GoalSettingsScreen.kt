package com.winterarc101.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winterarc101.app.data.local.entity.CustomGoalEntity
import com.winterarc101.app.data.model.WinterArcConstants
import com.winterarc101.app.ui.MainViewModel
import com.winterarc101.app.ui.WinterArcUiState
import com.winterarc101.app.ui.components.ArcCard
import com.winterarc101.app.ui.theme.WinterArcColors

private sealed interface GoalActionConfirm {
    data object Add : GoalActionConfirm
    data class Edit(val goal: CustomGoalEntity) : GoalActionConfirm
    data class Delete(val goal: CustomGoalEntity) : GoalActionConfirm
}

@Composable
fun GoalSettingsScreen(
    state: WinterArcUiState,
    viewModel: MainViewModel,
    contentPadding: PaddingValues,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val settings = state.settings
    var pendingGoalAction by remember { mutableStateOf<GoalActionConfirm?>(null) }
    var editingCustomGoal by remember { mutableStateOf<CustomGoalEntity?>(null) }
    var showCustomGoalEditor by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(WinterArcColors.AppBackgroundBrush),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Settings",
                        tint = WinterArcColors.TextPrimary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "SETTINGS",
                        color = WinterArcColors.Primary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = "Goals & Targets",
                        color = WinterArcColors.TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Daily Targets & Exam Mode Card
        item {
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
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (settings.examModeEnabled) Color(0xFFF87171) else WinterArcColors.IceBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Exam Mode",
                                color = WinterArcColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = if (settings.examModeEnabled) {
                                    "Active: ≤1,800 kcal • 60g+ protein • 8k steps • 6.0h sleep"
                                } else {
                                    "Normal: ≤${WinterArcConstants.NORMAL_CALORIES_MAX} kcal • 80g+ protein • 10k steps • 7.5h sleep"
                                },
                                color = WinterArcColors.TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = settings.examModeEnabled,
                        onCheckedChange = { viewModel.toggleExamMode(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = WinterArcColors.Background,
                            checkedTrackColor = Color(0xFFF87171)
                        )
                    )
                }
            }
        }

        // Custom Goals & Tasks Card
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
                                text = "Custom Goals & Tasks",
                                color = WinterArcColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Add, edit, or remove custom tasks",
                                color = WinterArcColors.TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Button(
                        onClick = { pendingGoalAction = GoalActionConfirm.Add },
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF5BA4FF),
                            contentColor = Color(0xFF001C3A)
                        )
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Goal", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                if (state.customGoals.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.customGoals.forEach { goal ->
                            Surface(
                                color = Color(0xFF0F1930),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFF243558)),
                                modifier = Modifier.fillMaxWidth()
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
                                            onClick = { pendingGoalAction = GoalActionConfirm.Edit(goal) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit goal", tint = Color(0xFF5BA4FF))
                                        }
                                        TextButton(
                                            onClick = { pendingGoalAction = GoalActionConfirm.Delete(goal) },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete goal", tint = Color(0xFFF87171))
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
    }

    pendingGoalAction?.let { action ->
        val (title, body, confirmText) = when (action) {
            GoalActionConfirm.Add -> Triple(
                "Add a New Goal?",
                "Are you sure you want to add a new goal to your Winter Arc? Keep your daily commitments realistic and consistent.",
                "Continue"
            )
            is GoalActionConfirm.Edit -> Triple(
                "Modify \"${action.goal.title}\"?",
                "Are you sure you really want to edit this goal? Changing targets mid-arc affects your daily score.",
                "Edit Goal"
            )
            is GoalActionConfirm.Delete -> Triple(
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
                            GoalActionConfirm.Add -> {
                                editingCustomGoal = null
                                showCustomGoalEditor = true
                            }
                            is GoalActionConfirm.Edit -> {
                                editingCustomGoal = action.goal
                                showCustomGoalEditor = true
                            }
                            is GoalActionConfirm.Delete -> {
                                viewModel.deleteCustomGoal(action.goal.id)
                            }
                        }
                        pendingGoalAction = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (action is GoalActionConfirm.Delete) Color(0xFFF87171) else Color(0xFF5BA4FF),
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
}
