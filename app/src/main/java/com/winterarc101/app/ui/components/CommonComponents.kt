package com.winterarc101.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.winterarc101.app.ui.theme.WinterArcColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class LitCardVariant {
    DEFAULT,
    COMPLETE,
    CORAL,
    ORANGE,
    YELLOW,
    GREEN,
    EXAM_COMPLETE
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ArcCard(
    modifier: Modifier = Modifier,
    borderColor: Color = WinterArcColors.Border,
    borderWidth: Dp = 1.dp,
    containerColor: Color? = null,
    litVariant: LitCardVariant = LitCardVariant.DEFAULT,
    isCompletedState: Boolean = false,
    dashedBorder: Boolean = false,
    contentPadding: Dp = 16.dp,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && (onClick != null || onLongClick != null)) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "cardPressScale"
    )

    // Bezier 3D card flip + scale-up + color flood -> border sweep when transitioning to completed
    val smoothBezier = remember { CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f) }
    var wasCompleted by remember { mutableStateOf(isCompletedState) }
    val flipAnim = remember { Animatable(if (isCompletedState) 1f else 0f) }
    val flipScaleAnim = remember { Animatable(1f) }
    val floodRadiusAnim = remember { Animatable(0f) }
    val floodAlphaAnim = remember { Animatable(0f) }
    val borderSurgeAnim = remember { Animatable(0f) }

    LaunchedEffect(isCompletedState) {
        if (!wasCompleted && isCompletedState) {
            wasCompleted = true
            flipAnim.snapTo(0f)
            floodRadiusAnim.snapTo(0f)
            floodAlphaAnim.snapTo(0f)
            borderSurgeAnim.snapTo(0f)

            // 1. Scale up & flip 0 -> 180 deg with Bezier easing
            launch {
                flipScaleAnim.animateTo(1.055f, tween(260, easing = smoothBezier))
                flipScaleAnim.animateTo(1.0f, tween(420, easing = smoothBezier))
            }
            launch {
                flipAnim.animateTo(1f, tween(560, easing = smoothBezier))
            }
            // 2. Color floods inside card as it lands, then sweeps into the border
            launch {
                delay(200)
                floodAlphaAnim.animateTo(0.42f, tween(220, easing = smoothBezier))
                floodAlphaAnim.animateTo(0f, tween(440, easing = smoothBezier))
            }
            launch {
                delay(180)
                floodRadiusAnim.animateTo(1.3f, tween(480, easing = smoothBezier))
            }
            launch {
                delay(380)
                borderSurgeAnim.animateTo(1f, tween(240, easing = smoothBezier))
                borderSurgeAnim.animateTo(0f, tween(420, easing = smoothBezier))
            }
        } else if (wasCompleted && !isCompletedState) {
            wasCompleted = false
            launch { flipAnim.animateTo(0f, tween(420, easing = smoothBezier)) }
            launch { floodAlphaAnim.snapTo(0f) }
            launch { borderSurgeAnim.snapTo(0f) }
        }
    }

    val rawAngle = flipAnim.value * 180f
    val displayRotationY = if (rawAngle <= 90f) rawAngle else rawAngle - 180f

    val shape = RoundedCornerShape(cornerRadius)
    val (targetTop, targetMid, targetBottom) = when (litVariant) {
        LitCardVariant.COMPLETE -> Triple(Color(0xFF1E3668), Color(0xFF101E3E), Color(0xFF070E20))
        LitCardVariant.EXAM_COMPLETE -> Triple(Color(0xFF3E1826), Color(0xFF211022), Color(0xFF0A0814))
        LitCardVariant.CORAL -> Triple(Color(0xFF212648), Color(0xFF111832), Color(0xFF080E1E))
        LitCardVariant.ORANGE -> Triple(Color(0xFF26203E), Color(0xFF141830), Color(0xFF080E1E))
        LitCardVariant.YELLOW -> Triple(Color(0xFF23253A), Color(0xFF13192E), Color(0xFF080E1E))
        LitCardVariant.GREEN -> Triple(Color(0xFF142E3F), Color(0xFF0E1F34), Color(0xFF070E20))
        LitCardVariant.DEFAULT -> Triple(Color(0xFF17284E), Color(0xFF0D1730), Color(0xFF070D1C))
    }
    val targetGlow = when (litVariant) {
        LitCardVariant.COMPLETE -> Color(0x5238BDF8)
        LitCardVariant.EXAM_COMPLETE -> Color(0x52F87171)
        LitCardVariant.CORAL -> Color(0x3DF87171)
        LitCardVariant.ORANGE -> Color(0x3DFB923C)
        LitCardVariant.YELLOW -> Color(0x36EAB308)
        LitCardVariant.GREEN -> Color(0x4D22C55E)
        LitCardVariant.DEFAULT -> Color(0x215BA4FF)
    }
    val targetSecondaryGlow = when (litVariant) {
        LitCardVariant.COMPLETE -> Color(0x425BA4FF)
        LitCardVariant.EXAM_COMPLETE -> Color(0x3DEF4444)
        LitCardVariant.GREEN -> Color(0x3838BDF8)
        else -> Color.Transparent
    }
    val targetHighlight = when (litVariant) {
        LitCardVariant.COMPLETE -> Color(0x73BEDCFF)
        LitCardVariant.EXAM_COMPLETE -> Color(0x66FCA5A5)
        LitCardVariant.CORAL -> Color(0x4DF87171)
        LitCardVariant.ORANGE -> Color(0x4DFB923C)
        LitCardVariant.YELLOW -> Color(0x45EAB308)
        LitCardVariant.GREEN -> Color(0x5222C55E)
        LitCardVariant.DEFAULT -> Color(0x2EA5C8FF)
    }

    val animSpec = tween<Color>(durationMillis = 450)
    val animTop by animateColorAsState(targetTop, animSpec, label = "cardTop")
    val animMid by animateColorAsState(targetMid, animSpec, label = "cardMid")
    val animBottom by animateColorAsState(targetBottom, animSpec, label = "cardBottom")
    val animGlow by animateColorAsState(targetGlow, animSpec, label = "cardGlow")
    val animSecondaryGlow by animateColorAsState(targetSecondaryGlow, animSpec, label = "cardGlow2")
    val animHighlight by animateColorAsState(targetHighlight, animSpec, label = "cardHighlight")
    val animBorderColor by animateColorAsState(borderColor, animSpec, label = "cardBorder")

    val infiniteTransition = rememberInfiniteTransition(label = "blobGradientMotion")
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.80f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulseAlpha"
    )
    val blobPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "blobPhase"
    )
    val blobSquish by infiniteTransition.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blobSquish"
    )

    val hasMovingBlobs = litVariant == LitCardVariant.COMPLETE ||
        litVariant == LitCardVariant.EXAM_COMPLETE ||
        litVariant == LitCardVariant.GREEN

    val bgModifier = if (containerColor != null) {
        Modifier.background(containerColor, shape)
    } else {
        Modifier
            .background(
                brush = Brush.linearGradient(colors = listOf(animTop, animMid, animBottom)),
                shape = shape
            )
            .drawBehind {
                if (hasMovingBlobs) {
                    // Seamless integer-harmonic drifting morphing blob 1
                    val b1x = size.width * (0.5f + 0.34f * kotlin.math.cos(blobPhase.toDouble()).toFloat())
                    val b1y = size.height * (0.46f + 0.30f * kotlin.math.sin(blobPhase.toDouble()).toFloat())
                    val b1Radius = size.maxDimension * 0.56f
                    val pulsed1 = animGlow.copy(alpha = animGlow.alpha * glowPulse)
                    scale(scaleX = blobSquish, scaleY = 2.02f - blobSquish, pivot = Offset(b1x, b1y)) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(pulsed1, Color.Transparent),
                                center = Offset(b1x, b1y),
                                radius = b1Radius
                            ),
                            center = Offset(b1x, b1y),
                            radius = b1Radius
                        )
                    }

                    // Seamless integer-harmonic counter-orbiting blob 2 (2x frequency for figure-8 drift)
                    val b2x = size.width * (0.5f - 0.32f * kotlin.math.sin((blobPhase * 2.0).toDouble()).toFloat())
                    val b2y = size.height * (0.54f - 0.28f * kotlin.math.cos(blobPhase.toDouble()).toFloat())
                    val b2Radius = size.maxDimension * 0.50f
                    val pulsed2 = animSecondaryGlow.copy(alpha = animSecondaryGlow.alpha * glowPulse)
                    scale(scaleX = 2.02f - blobSquish, scaleY = blobSquish, pivot = Offset(b2x, b2y)) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(pulsed2, Color.Transparent),
                                center = Offset(b2x, b2y),
                                radius = b2Radius
                            ),
                            center = Offset(b2x, b2y),
                            radius = b2Radius
                        )
                    }
                } else {
                    val pulsedGlow = animGlow.copy(alpha = animGlow.alpha * glowPulse)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(pulsedGlow, Color.Transparent),
                            center = Offset(size.width * 0.86f, size.height * 0.14f),
                            radius = size.maxDimension * 0.58f
                        ),
                        center = Offset(size.width * 0.86f, size.height * 0.14f),
                        radius = size.maxDimension * 0.58f
                    )
                }
                // Completion color flood wave expanding from center
                if (floodAlphaAnim.value > 0.005f) {
                    val floodColor = animBorderColor.copy(alpha = floodAlphaAnim.value)
                    val radius = (size.maxDimension * floodRadiusAnim.value).coerceAtLeast(1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(floodColor, floodColor.copy(alpha = floodAlphaAnim.value * 0.45f), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.5f),
                            radius = radius
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.5f),
                        radius = radius
                    )
                }
                drawLine(
                    color = animHighlight,
                    start = Offset(cornerRadius.toPx(), 1f),
                    end = Offset(size.width - cornerRadius.toPx(), 1f),
                    strokeWidth = 1.dp.toPx()
                )
            }
    }

    val effectiveBorderWidth = borderWidth + (1.5.dp * borderSurgeAnim.value)
    val effectiveBorderColor = if (borderSurgeAnim.value > 0.01f) {
        animBorderColor.copy(alpha = (animBorderColor.alpha + borderSurgeAnim.value * 0.4f).coerceAtMost(1f))
    } else {
        animBorderColor
    }

    val borderModifier = if (dashedBorder) {
        Modifier.drawBehind {
            drawRoundRect(
                color = effectiveBorderColor,
                cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
                style = Stroke(
                    width = effectiveBorderWidth.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
            )
        }
    } else {
        Modifier.border(BorderStroke(effectiveBorderWidth, effectiveBorderColor), shape)
    }

    val clickModifier = if (onClick != null || onLongClick != null) {
        Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = { onClick?.invoke() },
            onLongClick = onLongClick?.let { longAction ->
                {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    longAction()
                }
            }
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val combinedScale = scale * flipScaleAnim.value
                scaleX = combinedScale
                scaleY = combinedScale
                rotationY = displayRotationY
                cameraDistance = 14f * density.density
            }
            .clip(shape)
            .then(bgModifier)
            .then(borderModifier)
            .then(clickModifier)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

fun Modifier.tactilePress(onClick: () -> Unit): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
        label = "tactilePress"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}

@Composable
fun StaggeredEntrance(
    index: Int,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val initialOffsetPx = with(density) { 20.dp.toPx() }
    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(initialOffsetPx) }

    LaunchedEffect(Unit) {
        delay((index.coerceAtMost(10) * 40).toLong())
        launch {
            alpha.animateTo(1f, animationSpec = tween(durationMillis = 240))
        }
        launch {
            offsetY.animateTo(
                0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }

    Box(
        modifier = Modifier.graphicsLayer {
            this.alpha = alpha.value
            this.translationY = offsetY.value
        }
    ) {
        content()
    }
}

@Composable
fun RollingCounterText(
    text: String,
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight = FontWeight.Bold,
    letterSpacing: TextUnit = (-0.5).sp,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            (slideInVertically(animationSpec = tween(200)) { it / 2 } + fadeIn(tween(180)))
                .togetherWith(slideOutVertically(animationSpec = tween(200)) { -it / 2 } + fadeOut(tween(140)))
        },
        label = "rollingCounter",
        modifier = modifier
    ) { target ->
        Text(
            text = target,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            letterSpacing = letterSpacing,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}

@Composable
fun MonochromeProgressLine(
    progress: Float,
    trackColor: Color = WinterArcColors.SurfaceLowest,
    fillColor: Color? = WinterArcColors.Primary,
    height: Dp = 2.dp,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "progressLine"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        drawRoundRect(
            color = trackColor,
            cornerRadius = CornerRadius(height.toPx(), height.toPx())
        )
        val fillW = size.width * animatedProgress
        if (fillW > 0f) {
            if (fillColor != null) {
                drawRoundRect(
                    color = fillColor,
                    size = size.copy(width = fillW),
                    cornerRadius = CornerRadius(height.toPx(), height.toPx())
                )
            } else {
                drawRoundRect(
                    brush = WinterArcColors.AccentGradientBrush,
                    size = size.copy(width = fillW),
                    cornerRadius = CornerRadius(height.toPx(), height.toPx())
                )
            }
        }
    }
}

@Composable
fun CircularIconGauge(
    progress: Float,
    icon: ImageVector,
    iconTint: Color,
    ringColor: Color = WinterArcColors.Primary,
    trackColor: Color = Color(0x2494ADD3),
    size: Dp = 80.dp,
    strokeWidth: Dp = 8.5.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "iconGauge"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
fun AnimatedCompletionTick(
    completed: Boolean,
    tint: Color,
    size: Dp = 12.dp
) {
    val progress by animateFloatAsState(
        targetValue = if (completed) 1f else 0f,
        animationSpec = tween(durationMillis = 380, delayMillis = 180, easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)),
        label = "tickDraw"
    )
    Canvas(modifier = Modifier.size(size)) {
        if (progress > 0f) {
            val w = this.size.width
            val h = this.size.height
            val p1 = Offset(w * 0.16f, h * 0.52f)
            val p2 = Offset(w * 0.42f, h * 0.78f)
            val p3 = Offset(w * 0.86f, h * 0.24f)

            val path = Path().apply {
                moveTo(p1.x, p1.y)
                val seg1 = (progress * 2f).coerceIn(0f, 1f)
                lineTo(
                    p1.x + (p2.x - p1.x) * seg1,
                    p1.y + (p2.y - p1.y) * seg1
                )
                if (progress > 0.5f) {
                    val seg2 = ((progress - 0.5f) * 2f).coerceIn(0f, 1f)
                    lineTo(
                        p2.x + (p3.x - p2.x) * seg2,
                        p2.y + (p3.y - p2.y) * seg2
                    )
                }
            }
            drawPath(
                path = path,
                color = tint,
                style = Stroke(width = 1.9.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

@Composable
fun AnimatedStreakFlame(
    lit: Boolean,
    size: Dp = 40.dp
) {
    val transition = rememberInfiniteTransition(label = "realFireLoop")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "firePhase"
    )

    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        if (!lit) {
            val mutedPath = Path().apply {
                moveTo(w * 0.50f, h * 0.10f)
                cubicTo(w * 0.70f, h * 0.34f, w * 0.84f, h * 0.52f, w * 0.80f, h * 0.72f)
                cubicTo(w * 0.77f, h * 0.88f, w * 0.64f, h * 0.94f, w * 0.50f, h * 0.94f)
                cubicTo(w * 0.32f, h * 0.94f, w * 0.18f, h * 0.84f, w * 0.20f, h * 0.66f)
                cubicTo(w * 0.22f, h * 0.48f, w * 0.36f, h * 0.34f, w * 0.50f, h * 0.10f)
                close()
            }
            drawPath(mutedPath, color = Color(0xFF475569))
            return@Canvas
        }

        val s1 = kotlin.math.sin(phase.toDouble()).toFloat()
        val c1 = kotlin.math.cos(phase.toDouble()).toFloat()
        val s2 = kotlin.math.sin((phase * 2.0).toDouble()).toFloat()

        // Warm ambient fire halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x4DF97316), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.62f),
                radius = w * 0.62f
            ),
            center = Offset(w * 0.5f, h * 0.62f),
            radius = w * 0.62f
        )

        // Outer licking flame body (deep orange -> crimson)
        val tipX = w * (0.50f + 0.06f * s1)
        val tipY = h * (0.08f + 0.04f * s2)
        val outerPath = Path().apply {
            moveTo(tipX, tipY)
            cubicTo(
                w * (0.64f + 0.04f * c1), h * 0.28f,
                w * (0.86f + 0.03f * s1), h * 0.48f,
                w * 0.81f, h * 0.70f
            )
            cubicTo(w * 0.78f, h * 0.88f, w * 0.65f, h * 0.95f, w * 0.50f, h * 0.95f)
            cubicTo(w * 0.33f, h * 0.95f, w * 0.19f, h * 0.84f, w * 0.19f, h * 0.65f)
            cubicTo(
                w * (0.19f - 0.03f * c1), h * 0.46f,
                w * (0.36f + 0.04f * s2), h * 0.30f,
                tipX, tipY
            )
            close()
        }
        drawPath(
            path = outerPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFEA580C))
            )
        )

        // Inner bright flame core (golden yellow -> amber)
        val innerTipX = w * (0.50f - 0.04f * s2)
        val innerTipY = h * (0.32f + 0.04f * c1)
        val innerPath = Path().apply {
            moveTo(innerTipX, innerTipY)
            cubicTo(
                w * 0.62f, h * 0.48f,
                w * (0.70f + 0.02f * s1), h * 0.64f,
                w * 0.66f, h * 0.78f
            )
            cubicTo(w * 0.63f, h * 0.88f, w * 0.56f, h * 0.92f, w * 0.50f, h * 0.92f)
            cubicTo(w * 0.42f, h * 0.92f, w * 0.33f, h * 0.85f, w * 0.34f, h * 0.72f)
            cubicTo(
                w * 0.35f, h * 0.58f,
                w * (0.42f + 0.02f * c1), h * 0.46f,
                innerTipX, innerTipY
            )
            close()
        }
        drawPath(
            path = innerPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFEF08A), Color(0xFFFACC15), Color(0xFFFB923C))
            )
        )

        // Rising glowing ember sparks (2 seamless looping sparks)
        val spark1T = (phase / (2.0 * Math.PI)).toFloat()
        val spark2T = ((phase / (2.0 * Math.PI)).toFloat() + 0.5f) % 1.0f
        listOf(spark1T to 0.36f, spark2T to 0.64f).forEach { (t, baseX) ->
            val sy = h * (0.40f - 0.36f * t)
            val sx = w * (baseX + 0.06f * kotlin.math.sin((t * 2.0 * Math.PI).toDouble()).toFloat())
            val alpha = (1f - t).coerceIn(0f, 1f) * 0.9f
            drawCircle(
                color = Color(0xFFFDE047).copy(alpha = alpha),
                radius = w * 0.045f * (1f - 0.4f * t),
                center = Offset(sx, sy)
            )
        }
    }
}

@Composable
fun DailyCompletionRing(
    completed: Int,
    total: Int = 4,
    size: Dp = 48.dp,
    ringColor: Color = WinterArcColors.Primary
) {
    val targetFraction = if (total > 0) completed.toFloat() / total.toFloat() else 0f
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction.coerceIn(0f, 1f),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "completionRing"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size)
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokeWidth = 4.dp.toPx()
            drawArc(
                color = WinterArcColors.RingTrack,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            if (animatedFraction > 0f) {
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedFraction,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }
        RollingCounterText(
            text = "$completed/$total",
            color = WinterArcColors.TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
