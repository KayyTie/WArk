package com.winterarc101.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winterarc101.app.ui.MainViewModel
import com.winterarc101.app.ui.WinterArcUiState
import com.winterarc101.app.ui.components.ArcCard
import com.winterarc101.app.ui.theme.WinterArcColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WidgetSettingsScreen(
    state: WinterArcUiState,
    viewModel: MainViewModel,
    contentPadding: PaddingValues,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val settings = state.settings
    var previewSize by remember { mutableStateOf("4x2") }

    val selectedKeys = remember(settings.widgetGoalKeys) {
        settings.widgetGoalKeys.split(",").map { it.trim() }.filter { it.isNotEmpty() }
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
    val allOptions = builtInOptions + state.customGoals.map { "CUSTOM_${it.id}" to it.title }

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

    val bgColor = runCatching { Color(android.graphics.Color.parseColor(settings.widgetBgColorHex)) }
        .getOrElse { Color(0xFF080F1E) }
    val borderColor = runCatching { Color(android.graphics.Color.parseColor(settings.widgetBorderColorHex)) }
        .getOrElse { Color(0xFF243558) }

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
                        text = "Widget Settings",
                        color = WinterArcColors.TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Live Preview Card
        item {
            ArcCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PREVIEW",
                        color = WinterArcColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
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
                WidgetLivePreviewBox(
                    previewSize = previewSize,
                    selectedKeys = selectedKeys,
                    allOptions = allOptions,
                    bgHex = settings.widgetBgColorHex,
                    bgColor = bgColor,
                    borderColor = borderColor,
                    borderWidthDp = settings.widgetBorderWidthDp,
                    dayNumber = state.currentDayNumber,
                    streakDays = state.streakDays
                )
            }
        }

        // Goals Shown
        item {
            ArcCard {
                Text(
                    text = "GOALS SHOWN (${selectedKeys.size}/8)",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "2×1: 2 • 2×2/4×1/4×2: 4 • 2×3+/4×3+: up to 8",
                    color = Color(0xFF64748B),
                    fontSize = 10.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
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
                                viewModel.updateSettings(settings.copy(widgetGoalKeys = next.joinToString(",")))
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
        }

        // Background Color, Border Color & Border Thickness
        item {
            ArcCard {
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
                        it.first.equals(settings.widgetBgColorHex, ignoreCase = true)
                    }?.second
                    if (matchingBorder != null && !settings.widgetBorderColorHex.equals(matchingBorder, ignoreCase = true)) {
                        Text(
                            text = "Match Border",
                            color = Color(0xFF5BA4FF),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                viewModel.updateSettings(settings.copy(widgetBorderColorHex = matchingBorder))
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    colorPairs.forEach { (bgHex, borderPairHex, _) ->
                        val selected = settings.widgetBgColorHex.equals(bgHex, ignoreCase = true)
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
                                    viewModel.updateSettings(
                                        settings.copy(
                                            widgetBgColorHex = bgHex,
                                            widgetBorderColorHex = borderPairHex
                                        )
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

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "BORDER COLOR",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    colorPairs.forEach { (_, borderHex, _) ->
                        val selected = settings.widgetBorderColorHex.equals(borderHex, ignoreCase = true)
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
                                .clickable {
                                    viewModel.updateSettings(settings.copy(widgetBorderColorHex = borderHex))
                                }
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

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "BORDER THICKNESS",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0 to "None", 1 to "1dp", 2 to "2dp", 3 to "3dp").forEach { (dpVal, label) ->
                        val selected = settings.widgetBorderWidthDp == dpVal
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) Color(0xFF5BA4FF) else Color(0xFF13203C),
                            border = BorderStroke(1.dp, if (selected) Color(0xFF5BA4FF) else Color(0xFF243558)),
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    viewModel.updateSettings(settings.copy(widgetBorderWidthDp = dpVal))
                                }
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
    }
}
