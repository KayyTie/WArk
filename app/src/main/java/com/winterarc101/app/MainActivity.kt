package com.winterarc101.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.ViewModelProvider
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.winterarc101.app.ui.MainViewModel
import com.winterarc101.app.ui.screens.AnalyticsScreen
import com.winterarc101.app.ui.screens.DashboardScreen
import com.winterarc101.app.ui.screens.GoalDetailScreen
import com.winterarc101.app.ui.screens.GoalDetailType
import com.winterarc101.app.ui.screens.MeasurementsScreen
import com.winterarc101.app.ui.screens.SettingsScreen
import com.winterarc101.app.ui.theme.WinterArcColors
import com.winterarc101.app.ui.theme.WinterArcTheme
import java.time.LocalDate

private enum class WinterArcTab(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Default.Home),
    ANALYTICS("Progress", Icons.Default.BarChart),
    MEASUREMENTS("Body", Icons.Default.Straighten),
    SETTINGS("Settings", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {
    companion object {
        const val EXTRA_SELECTED_DATE = "extra_selected_date"
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    private val mainViewModel: MainViewModel by lazy {
        ViewModelProvider(this)[MainViewModel::class.java]
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationsIfNeeded()
        handleSelectedDateIntent(intent)

        setContent {
            WinterArcTheme {
                WinterArcRoot(viewModel = mainViewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleSelectedDateIntent(intent)
    }

    private fun handleSelectedDateIntent(intent: Intent?) {
        val dateStr = intent?.getStringExtra(EXTRA_SELECTED_DATE) ?: return
        val parsed = runCatching { LocalDate.parse(dateStr) }.getOrNull() ?: return
        mainViewModel.selectDate(parsed)
    }

    private fun requestNotificationsIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

@Composable
private fun WinterArcRoot(viewModel: MainViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableStateOf(WinterArcTab.TODAY) }
    var activeGoalOverlay by remember { mutableStateOf<Pair<GoalDetailType, Rect>?>(null) }
    var overlaySessionId by remember { mutableIntStateOf(0) }
    var isClosingOverlay by remember { mutableStateOf(false) }
    val goalCardBounds = remember { mutableStateMapOf<GoalDetailType, Rect>() }
    var showSplash by remember { mutableStateOf(true) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        delay(650)
        showSplash = false
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.syncHealthConnect(force = false, showFeedback = false)
    }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val rootWidthPx = with(density) { maxWidth.toPx() }
        val rootHeightPx = with(density) { maxHeight.toPx() }

        Scaffold(
            containerColor = WinterArcColors.Background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                Column {
                    HorizontalDivider(thickness = 1.dp, color = WinterArcColors.Border.copy(alpha = 0.6f))
                    NavigationBar(
                        containerColor = WinterArcColors.SurfaceLowest
                    ) {
                        WinterArcTab.entries.forEach { tab ->
                            val isSelected = selectedTab == tab
                            val activeColor = if (state.settings.examModeEnabled) Color(0xFFEF4444) else WinterArcColors.Primary
                            val activePillBg = if (state.settings.examModeEnabled) Color(0xFF3E1826) else WinterArcColors.PrimaryContainer
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Box(
                                        modifier = Modifier
                                            .width(48.dp)
                                            .height(28.dp)
                                            .then(
                                                if (isSelected) {
                                                    Modifier
                                                        .background(
                                                            activePillBg,
                                                            RoundedCornerShape(999.dp)
                                                        )
                                                        .border(
                                                            BorderStroke(1.dp, activeColor.copy(alpha = 0.45f)),
                                                            RoundedCornerShape(999.dp)
                                                        )
                                                } else {
                                                    Modifier
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = tab.icon,
                                            contentDescription = tab.label,
                                            modifier = Modifier.height(18.dp)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = tab.label.uppercase(),
                                        fontSize = 10.sp,
                                        letterSpacing = 0.8.sp
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = activeColor,
                                    selectedTextColor = activeColor,
                                    unselectedIconColor = WinterArcColors.TextSecondary,
                                    unselectedTextColor = WinterArcColors.TextSecondary,
                                    indicatorColor = Color.Transparent
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Crossfade(
                targetState = selectedTab,
                animationSpec = tween(durationMillis = 220),
                label = "tabCrossfade"
            ) { tab ->
                when (tab) {
                    WinterArcTab.TODAY -> DashboardScreen(
                        state = state,
                        viewModel = viewModel,
                        contentPadding = innerPadding,
                        hiddenGoalCard = activeGoalOverlay?.first,
                        sharedCardBounds = goalCardBounds,
                        onOpenGoalDetail = { type, bounds ->
                            val fallbackRect = Rect(
                                left = rootWidthPx * 0.1f,
                                top = rootHeightPx * 0.35f,
                                right = rootWidthPx * 0.9f,
                                bottom = rootHeightPx * 0.65f
                            )
                            isClosingOverlay = false
                            overlaySessionId++
                            activeGoalOverlay = type to (bounds ?: goalCardBounds[type] ?: fallbackRect)
                        }
                    )
                    WinterArcTab.ANALYTICS -> AnalyticsScreen(state, viewModel, innerPadding)
                    WinterArcTab.MEASUREMENTS -> MeasurementsScreen(state, viewModel, innerPadding)
                    WinterArcTab.SETTINGS -> SettingsScreen(state, viewModel, innerPadding)
                }
            }
        }

        val overlay = activeGoalOverlay
        if (overlay != null) {
            val fallbackRect = Rect(
                left = rootWidthPx * 0.1f,
                top = rootHeightPx * 0.35f,
                right = rootWidthPx * 0.9f,
                bottom = rootHeightPx * 0.65f
            )
            GoalDetailTransitionOverlay(
                sessionKey = overlaySessionId,
                goalType = overlay.first,
                sourceBounds = overlay.second,
                rootWidthPx = rootWidthPx,
                rootHeightPx = rootHeightPx,
                isClosing = isClosingOverlay,
                onCloseFinished = {
                    activeGoalOverlay = null
                    isClosingOverlay = false
                }
            ) {
                GoalDetailScreen(
                    goalType = overlay.first,
                    state = state,
                    viewModel = viewModel,
                    onActiveGoalChanged = { newGoal ->
                        activeGoalOverlay = newGoal to (goalCardBounds[newGoal] ?: fallbackRect)
                    },
                    onBack = { isClosingOverlay = true }
                )
            }
        }

        AnimatedVisibility(
            visible = showSplash,
            exit = fadeOut(tween(durationMillis = 320, easing = FastOutSlowInEasing))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WinterArcColors.AppBackgroundBrush),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(id = R.drawable.wark_logo),
                        contentDescription = "WArk",
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "WINTER ARC 101",
                        color = WinterArcColors.Primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun GoalDetailTransitionOverlay(
    sessionKey: Int,
    goalType: GoalDetailType,
    sourceBounds: Rect,
    rootWidthPx: Float,
    rootHeightPx: Float,
    isClosing: Boolean,
    onCloseFinished: () -> Unit,
    detailContent: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val centerAnim = remember(sessionKey) { Animatable(0f) }
    val flipAnim = remember(sessionKey) { Animatable(0f) }
    val expandAnim = remember(sessionKey) { Animatable(0f) }
    val contentReveal = remember(sessionKey) { Animatable(0f) }

    LaunchedEffect(sessionKey) {
        // Phase 1: Lift to screen center + 3D Y-axis flip (0 -> 180 deg)
        val centerJob = launch {
            centerAnim.animateTo(1f, tween(durationMillis = 450, easing = FastOutSlowInEasing))
        }
        val flipJob = launch {
            flipAnim.animateTo(1f, tween(durationMillis = 450, easing = FastOutSlowInEasing))
        }
        centerJob.join()
        flipJob.join()
        // Phase 2: Expand centered flipped card to full screen
        expandAnim.animateTo(1f, tween(durationMillis = 340, easing = FastOutSlowInEasing))
        // Phase 3: Reveal detail UI
        contentReveal.animateTo(1f, tween(durationMillis = 200, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(isClosing) {
        if (isClosing) {
            contentReveal.animateTo(0f, tween(durationMillis = 140, easing = FastOutSlowInEasing))
            expandAnim.animateTo(0f, tween(durationMillis = 320, easing = FastOutSlowInEasing))
            val flipJob = launch {
                flipAnim.animateTo(0f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
            }
            val centerJob = launch {
                centerAnim.animateTo(0f, tween(durationMillis = 420, easing = FastOutSlowInEasing))
            }
            flipJob.join()
            centerJob.join()
            onCloseFinished()
        }
    }

    val centerLeft = (rootWidthPx - sourceBounds.width) / 2f
    val centerTop = (rootHeightPx - sourceBounds.height) / 2f
    val midLeft = lerp(sourceBounds.left, centerLeft, centerAnim.value)
    val midTop = lerp(sourceBounds.top, centerTop, centerAnim.value)

    val exp = expandAnim.value
    val curLeft = lerp(midLeft, 0f, exp)
    val curTop = lerp(midTop, 0f, exp)
    val curWidthPx = lerp(sourceBounds.width, rootWidthPx, exp)
    val curHeightPx = lerp(sourceBounds.height, rootHeightPx, exp)
    val cornerDp = lerp(24.dp, 0.dp, exp)
    val curWidthDp = with(density) { curWidthPx.toDp() }
    val curHeightDp = with(density) { curHeightPx.toDp() }
    val flipDeg = flipAnim.value * 180f

    val cardBackBrush = remember {
        Brush.linearGradient(
            colors = listOf(Color(0xFF17284E), Color(0xFF0D1730), Color(0xFF070D1C))
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.52f * maxOf(centerAnim.value * 0.6f, exp)))
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(curLeft.toInt(), curTop.toInt()) }
                .size(curWidthDp, curHeightDp)
                .graphicsLayer {
                    rotationY = flipDeg
                    cameraDistance = 12f * density.density
                    shape = RoundedCornerShape(cornerDp)
                    clip = true
                    shadowElevation = (18f * (1f - exp)).coerceAtLeast(0f)
                }
                .background(cardBackBrush)
                .border(
                    width = 1.5.dp,
                    color = WinterArcColors.Primary.copy(alpha = 0.55f * (1f - exp).coerceAtLeast(0f)),
                    shape = RoundedCornerShape(cornerDp)
                )
        ) {
            if (flipAnim.value < 0.5f) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = goalType.icon,
                            contentDescription = null,
                            tint = WinterArcColors.Primary,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = goalType.title.uppercase(),
                            color = WinterArcColors.TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f }
                ) {
                    // Consistent card back face visible after 90-deg swap until expand reveals details
                    val backFaceAlpha = (1f - exp * 2.5f).coerceIn(0f, 1f)
                    if (backFaceAlpha > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { alpha = backFaceAlpha },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .background(
                                            WinterArcColors.Primary.copy(alpha = 0.16f),
                                            RoundedCornerShape(16.dp)
                                        )
                                        .border(
                                            1.dp,
                                            WinterArcColors.Primary.copy(alpha = 0.5f),
                                            RoundedCornerShape(16.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = goalType.icon,
                                        contentDescription = null,
                                        tint = WinterArcColors.Primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = goalType.title.uppercase(),
                                    color = WinterArcColors.TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                alpha = contentReveal.value
                                translationY = (1f - contentReveal.value) * with(density) { 20.dp.toPx() }
                            }
                    ) {
                        detailContent()
                    }
                }
            }
        }
    }
}
