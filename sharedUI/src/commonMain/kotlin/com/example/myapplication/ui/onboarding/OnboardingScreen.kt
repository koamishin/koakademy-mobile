package com.example.myapplication.ui.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.WhiteLabelBrand
import com.example.myapplication.ui.InstitutionLogoBadge
import com.example.myapplication.ui.PlatformBackHandler
import com.example.myapplication.ui.ServerProbeResult
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.probeKoAkademyServer
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.AuroraMeshBackdrop
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.glassBorder
import com.example.myapplication.ui.theme.isDarkSurface
import com.example.myapplication.ui.theme.pressScale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.launch
import myapplication.sharedui.generated.resources.Res
import myapplication.sharedui.generated.resources.koakademy_mark
import org.jetbrains.compose.resources.painterResource

/**
 * Obsidian Aurora & Architectural Glass Onboarding — atmospheric 3-beat interactive stage:
 * - Beat 1: Concentric Orbital Timepiece Canvas + frosted-glass live class telemetry dock
 * - Beat 2: Luminous Bezier Performance Curve + tabular GWA & glowing tuition arc HUD
 * - Beat 3: Luminous Glass Optical QR Aperture + smoked-glass campus domain bar & quick links
 */
@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    fallbackBrand: WhiteLabelBrand = WhiteLabelBrand(),
    onPrepareInstitution: suspend (InstitutionBrandConfig) -> InstitutionBrandConfig = { it },
    onPreviewInstitution: (InstitutionBrandConfig) -> Unit = {},
    onSelectInstitution: (InstitutionBrandConfig) -> Unit = { onFinished() },
) {
    val totalBeats = 3
    val pagerState = rememberPagerState(pageCount = { totalBeats })
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val dark = colors.isDarkSurface()
    val haptics = LocalHapticFeedback.current
    val platformActions = rememberPlatformActions()

    var serverInput by remember { mutableStateOf("") }
    var probing by remember { mutableStateOf(false) }
    var probedInstitution by remember { mutableStateOf<InstitutionBrandConfig?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val isLastBeat = pagerState.currentPage == totalBeats - 1

    val auroraPrimary by animateColorAsState(
        targetValue = when (pagerState.currentPage) {
            0 -> colors.primary
            1 -> colors.tertiary
            else -> colors.secondary
        },
        animationSpec = KoMotion.color,
        label = "onboardAuroraPrimary",
    )
    val auroraSecondary by animateColorAsState(
        targetValue = when (pagerState.currentPage) {
            0 -> colors.secondary
            1 -> colors.primary
            else -> colors.primary
        },
        animationSpec = KoMotion.color,
        label = "onboardAuroraSecondary",
    )

    PlatformBackHandler(enabled = pagerState.currentPage > 0) {
        scope.launch {
            pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
        }
    }

    fun probeUrl(rawUrl: String, autoFinish: Boolean = false) {
        val clean = rawUrl.trim()
        if (probing || clean.isBlank()) return
        probing = true
        feedback = null
        isError = false
        scope.launch {
            when (val result = probeKoAkademyServer(clean, fallbackBrand)) {
                is ServerProbeResult.Success -> {
                    val prepared = onPrepareInstitution(result.config)
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    probing = false
                    probedInstitution = prepared
                    onPreviewInstitution(prepared)
                    if (autoFinish) {
                        onSelectInstitution(prepared)
                    }
                }

                is ServerProbeResult.Failure -> {
                    probing = false
                    feedback = result.reason
                    isError = true
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        AuroraMeshBackdrop(
            modifier = Modifier.fillMaxSize(),
            primaryGlow = auroraPrimary,
            secondaryGlow = auroraSecondary,
            intensity = if (dark) 1.05f else 0.72f,
            shiftFraction = pagerState.currentPage + pagerState.currentPageOffsetFraction,
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 22.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val activeBrand = probedInstitution
                    if (activeBrand != null && !activeBrand.isDemo) {
                        InstitutionLogoBadge(
                            institution = activeBrand,
                            size = 34.dp,
                        )
                    } else {
                        Surface(
                            modifier = Modifier.size(34.dp),
                            shape = SquircleShape,
                            color = colors.primary,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.koakademy_mark),
                                contentDescription = "KoAkademy",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = probedInstitution?.name ?: fallbackBrand.appName,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )

                    if (!isLastBeat) {
                        val skipInteraction = remember { MutableInteractionSource() }
                        val skipScale = pressScale(skipInteraction)
                        Surface(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (fallbackBrand.isLocked) {
                                    onFinished()
                                } else {
                                    scope.launch { pagerState.animateScrollToPage(totalBeats - 1) }
                                }
                            },
                            interactionSource = skipInteraction,
                            modifier = Modifier.graphicsLayer {
                                scaleX = skipScale
                                scaleY = skipScale
                            },
                            shape = CircleShape,
                            color = colors.surfaceContainerLow.copy(alpha = if (dark) 0.65f else 0.84f),
                            contentColor = colors.onSurfaceVariant,
                            border = colors.glassBorder(),
                        ) {
                            Text(
                                text = "Skip",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            },
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 22.dp)
                        .padding(top = 8.dp, bottom = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    // Razor-thin architectural progress tracks
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (index in 0 until totalBeats) {
                            val active = index == pagerState.currentPage
                            val width by animateDpAsState(
                                targetValue = if (active) 34.dp else 10.dp,
                                animationSpec = spring(dampingRatio = 0.74f, stiffness = 420f),
                                label = "auroraTrackW",
                            )
                            val fill by animateColorAsState(
                                targetValue = if (active) {
                                    auroraPrimary
                                } else {
                                    colors.onBackground.copy(alpha = if (dark) 0.22f else 0.20f)
                                },
                                animationSpec = KoMotion.color,
                                label = "auroraTrackFill",
                            )
                            Box(
                                modifier = Modifier
                                    .height(4.dp)
                                    .width(width)
                                    .clip(CircleShape)
                                    .background(fill)
                                    .clickable {
                                        scope.launch { pagerState.animateScrollToPage(index) }
                                    },
                            )
                        }
                    }

                    val primaryLabel = when {
                        !isLastBeat -> "Continue"
                        fallbackBrand.isLocked -> "Sign in"
                        probedInstitution != null -> "Enter ${probedInstitution!!.shortCode}"
                        serverInput.isNotBlank() -> "Connect"
                        else -> "Try preview"
                    }

                    KoButton(
                        text = primaryLabel,
                        onClick = {
                            when {
                                !isLastBeat -> {
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                }

                                fallbackBrand.isLocked -> onFinished()

                                probedInstitution != null -> onSelectInstitution(probedInstitution!!)

                                serverInput.isNotBlank() -> probeUrl(serverInput, autoFinish = true)

                                else -> onSelectInstitution(InstitutionDirectory.defaultPreview(fallbackBrand))
                            }
                        },
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Large,
                        loading = probing && isLastBeat,
                        loadingText = "Linking…",
                        trailingIcon = Icons.AutoMirrored.Outlined.ArrowForward,
                    )
                }
            },
        ) { innerPadding ->
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                beyondViewportPageCount = 1,
            ) { index ->
                val pageOffset = (pagerState.currentPage - index) + pagerState.currentPageOffsetFraction
                when (index) {
                    0 -> OrbitalScheduleStage(pageOffset = pageOffset)
                    1 -> TelemetryCurveStage(pageOffset = pageOffset)
                    else -> AuroraCampusLinkStage(
                        pageOffset = pageOffset,
                        brand = fallbackBrand,
                        serverInput = serverInput,
                        onServerInputChange = {
                            serverInput = it
                            feedback = null
                            isError = false
                            if (probedInstitution != null && !probedInstitution!!.isDemo) {
                                probedInstitution = null
                            }
                        },
                        probing = probing,
                        probedInstitution = probedInstitution,
                        feedback = feedback,
                        isError = isError,
                        onScanQr = {
                            platformActions.openQrConnect(
                                onLinkFound = { scanned ->
                                    serverInput = scanned
                                    probeUrl(scanned, autoFinish = false)
                                },
                                onInfo = { info ->
                                    feedback = info
                                    isError = false
                                },
                            )
                        },
                        onProbeUrl = { probeUrl(it, autoFinish = false) },
                        onUsePreview = {
                            val preview = InstitutionDirectory.defaultPreview(fallbackBrand)
                            probedInstitution = preview
                            feedback = null
                            isError = false
                            onPreviewInstitution(preview)
                        },
                        onUseLocalDev = {
                            serverInput = "http://10.0.2.2:8000"
                            probeUrl("http://10.0.2.2:8000", autoFinish = false)
                        },
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// BEAT 1 — Luminous Concentric Orbital Timepiece & Frosted Live Telemetry Dock
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun OrbitalScheduleStage(pageOffset: Float) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.isDarkSurface()

    val infinite = rememberInfiniteTransition(label = "orbitalMotion")
    val radarAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "orbitalRadar",
    )
    val beaconPulse by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "orbitalBeacon",
    )

    val stageScale = (1f - 0.04f * abs(pageOffset)).coerceIn(0.92f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Expansive Architectural Glass Viewport housing the Orbital Timepiece
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(344.dp)
                .graphicsLayer {
                    scaleX = stageScale
                    scaleY = stageScale
                    translationX = pageOffset * -28f
                },
            shape = RoundedCornerShape(30.dp),
            color = if (dark) colors.surfaceContainerLow.copy(alpha = 0.72f) else colors.surfaceContainerLowest.copy(alpha = 0.86f),
            border = colors.glassBorder(tint = colors.primary),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Atmospheric inner radial glow
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    colors.primary.copy(alpha = if (dark) 0.14f else 0.09f),
                                    Color.Transparent,
                                ),
                                radius = 560f,
                            ),
                        ),
                )

                // Top status telemetry bar inside the glass
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .graphicsLayer { alpha = beaconPulse }
                                .clip(CircleShape)
                                .background(colors.primary),
                        )
                        Text(
                            text = "MON · TERM ORBIT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = colors.tertiary.copy(alpha = if (dark) 0.14f else 0.12f),
                        border = BorderStroke(1.dp, colors.tertiary.copy(alpha = 0.32f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudDone,
                                contentDescription = null,
                                tint = colors.tertiary,
                                modifier = Modifier.size(12.dp),
                            )
                            Text(
                                text = "Offline Ready",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.tertiary,
                            )
                        }
                    }
                }

                // Concentric Orbital Timepiece Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .align(Alignment.Center)
                        .padding(bottom = 26.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(204.dp)) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val rOuter = size.minDimension * 0.46f
                        val rMid = size.minDimension * 0.34f
                        val rInner = size.minDimension * 0.22f

                        // Precision hairline rings
                        val ringColor = if (dark) Color.White.copy(alpha = 0.10f) else colors.onSurface.copy(alpha = 0.10f)
                        drawCircle(color = ringColor, radius = rOuter, center = center, style = Stroke(width = 1.dp.toPx()))
                        drawCircle(color = ringColor, radius = rMid, center = center, style = Stroke(width = 1.dp.toPx()))
                        drawCircle(color = colors.primary.copy(alpha = 0.22f), radius = rInner, center = center, style = Stroke(width = 1.2.dp.toPx()))

                        // Fine bezel ticks (24 ticks around outer ring)
                        for (i in 0 until 24) {
                            val angleRad = (i * 15.0 * PI / 180.0)
                            val major = i % 6 == 0
                            val innerTick = rOuter - (if (major) 7.dp.toPx() else 3.5.dp.toPx())
                            drawLine(
                                color = if (major) colors.primary.copy(alpha = 0.55f) else ringColor,
                                start = Offset(
                                    center.x + (innerTick * cos(angleRad)).toFloat(),
                                    center.y + (innerTick * sin(angleRad)).toFloat(),
                                ),
                                end = Offset(
                                    center.x + (rOuter * cos(angleRad)).toFloat(),
                                    center.y + (rOuter * sin(angleRad)).toFloat(),
                                ),
                                strokeWidth = if (major) 1.5.dp.toPx() else 1.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }

                        // Slowly sweeping luminous radar arc
                        rotate(degrees = radarAngle, pivot = center) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    0.0f to Color.Transparent,
                                    0.72f to Color.Transparent,
                                    0.96f to colors.primary.copy(alpha = 0.42f),
                                    1.0f to colors.primary.copy(alpha = 0.85f),
                                    center = center,
                                ),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(center.x - rMid, center.y - rMid),
                                size = Size(rMid * 2f, rMid * 2f),
                                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
                            )
                        }

                        // Active luminous class arc segment (08:00 -> 13:00)
                        drawArc(
                            brush = Brush.linearGradient(listOf(colors.tertiary, colors.primary, colors.secondary)),
                            startAngle = -140f,
                            sweepAngle = 155f,
                            useCenter = false,
                            topLeft = Offset(center.x - rOuter, center.y - rOuter),
                            size = Size(rOuter * 2f, rOuter * 2f),
                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                        )

                        // Class satellite nodes along the outer orbit
                        val nodes = listOf(
                            Triple(-140.0, colors.tertiary, false),
                            Triple(-58.0, colors.primary, true),
                            Triple(15.0, colors.secondary, false),
                        )
                        nodes.forEach { (deg, color, isNext) ->
                            val rad = deg * PI / 180.0
                            val nx = center.x + (rOuter * cos(rad)).toFloat()
                            val ny = center.y + (rOuter * sin(rad)).toFloat()
                            if (isNext) {
                                drawCircle(
                                    color = color.copy(alpha = 0.24f * beaconPulse),
                                    radius = 13.dp.toPx(),
                                    center = Offset(nx, ny),
                                )
                            }
                            drawCircle(color = colors.background, radius = 6.dp.toPx(), center = Offset(nx, ny))
                            drawCircle(color = color, radius = 4.dp.toPx(), center = Offset(nx, ny))
                        }
                    }

                    // Center readout inside the orbital core
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "10:00",
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.Bold,
                            ),
                            color = colors.onSurface,
                        )
                        Text(
                            text = "UP NEXT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.primary,
                        )
                    }
                }

                // Floating Frosted-Glass Live Class Telemetry Dock
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(14.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = if (dark) colors.surfaceContainer.copy(alpha = 0.88f) else colors.surfaceContainerLowest.copy(alpha = 0.94f),
                    border = colors.glassBorder(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .height(30.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(listOf(colors.primary, colors.secondary)),
                                ),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CS 201 · Algorithms",
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Room 304 · 3 classes today · 4h 30m",
                                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = colors.primary.copy(alpha = if (dark) 0.16f else 0.12f),
                        ) {
                            Text(
                                text = "12m",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = colors.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }
        }

        // Crisp Editorial Copy Block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "01 · LIVE TIMETABLE",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.8.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.primary,
            )
            Text(
                text = "Your term,\nin sharp focus.",
                style = MaterialTheme.typography.displaySmall,
                color = colors.onBackground,
            )
            Text(
                text = "Every lecture, room shift, and schedule block synced quietly to your device — instant even with zero campus signal.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// BEAT 2 — Luminous Bezier Performance Curve & Academic Telemetry HUD
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun TelemetryCurveStage(pageOffset: Float) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.isDarkSurface()

    val infinite = rememberInfiniteTransition(label = "telemetryPulse")
    val glowPulse by infinite.animateFloat(
        initialValue = 0.40f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "telemetryGlow",
    )

    val stageScale = (1f - 0.04f * abs(pageOffset)).coerceIn(0.92f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(344.dp)
                .graphicsLayer {
                    scaleX = stageScale
                    scaleY = stageScale
                    translationX = pageOffset * -28f
                },
            shape = RoundedCornerShape(30.dp),
            color = if (dark) colors.surfaceContainerLow.copy(alpha = 0.72f) else colors.surfaceContainerLowest.copy(alpha = 0.86f),
            border = colors.glassBorder(tint = colors.tertiary),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Header telemetry bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "PERFORMANCE CURVE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = colors.onSurfaceVariant,
                        )
                        Text(
                            text = "1st Semester · 2025–2026",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onSurface,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = colors.tertiary.copy(alpha = if (dark) 0.16f else 0.12f),
                        border = BorderStroke(1.dp, colors.tertiary.copy(alpha = 0.34f)),
                    ) {
                        Text(
                            text = "+0.18 DELTA",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                            ),
                            color = colors.tertiary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }
                }

                // Glowing Smooth Bezier Spline Canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp),
                ) {
                    val w = size.width
                    val h = size.height
                    val padX = 12.dp.toPx()
                    val padTop = 14.dp.toPx()
                    val padBottom = 14.dp.toPx()
                    val usableW = w - padX * 2f
                    val usableH = h - padTop - padBottom

                    val gridColor = if (dark) Color.White.copy(alpha = 0.07f) else colors.onSurface.copy(alpha = 0.07f)
                    for (row in 0..3) {
                        val gy = padTop + usableH * (row / 3f)
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, gy),
                            end = Offset(w, gy),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }

                    val fractions = listOf(0.32f, 0.44f, 0.39f, 0.66f, 0.78f, 0.92f)
                    val pts = fractions.mapIndexed { i, v ->
                        val px = padX + usableW * (i.toFloat() / (fractions.lastIndex))
                        val py = padTop + usableH * (1f - v)
                        Offset(px, py)
                    }

                    val curvePath = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        for (i in 0 until pts.lastIndex) {
                            val p0 = pts[i]
                            val p1 = pts[i + 1]
                            val cx = (p0.x + p1.x) / 2f
                            cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                        }
                    }

                    val areaPath = Path().apply {
                        addPath(curvePath)
                        lineTo(pts.last().x, h)
                        lineTo(pts.first().x, h)
                        close()
                    }

                    drawPath(
                        path = areaPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                colors.tertiary.copy(alpha = if (dark) 0.30f else 0.22f),
                                colors.primary.copy(alpha = if (dark) 0.08f else 0.05f),
                                Color.Transparent,
                            ),
                            startY = padTop,
                            endY = h,
                        ),
                    )

                    // Outer soft neon stroke glow
                    drawPath(
                        path = curvePath,
                        brush = Brush.horizontalGradient(listOf(colors.primary, colors.tertiary)),
                        style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        alpha = if (dark) 0.22f else 0.14f,
                    )

                    // Crisp main luminous curve
                    drawPath(
                        path = curvePath,
                        brush = Brush.horizontalGradient(listOf(colors.primary, colors.tertiary)),
                        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )

                    // Node markers along the curve
                    pts.forEachIndexed { idx, p ->
                        val isLast = idx == pts.lastIndex
                        if (isLast) {
                            drawCircle(
                                color = colors.tertiary.copy(alpha = 0.28f * glowPulse),
                                radius = 14.dp.toPx(),
                                center = p,
                            )
                        }
                        drawCircle(color = colors.surfaceContainerLow, radius = if (isLast) 5.5.dp.toPx() else 4.dp.toPx(), center = p)
                        drawCircle(
                            color = if (isLast) colors.tertiary else colors.primary,
                            radius = if (isLast) 3.8.dp.toPx() else 2.5.dp.toPx(),
                            center = p,
                        )
                    }
                }

                // Bottom Split Telemetry HUD (GWA + Tuition Progress Arc)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        shape = RoundedCornerShape(18.dp),
                        color = if (dark) colors.surfaceContainer.copy(alpha = 0.85f) else colors.surfaceContainerLow,
                        border = colors.glassBorder(),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "STANDING",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                                color = colors.onSurfaceVariant,
                            )
                            Text(
                                text = "1.51",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = colors.onSurface,
                            )
                            Text(
                                text = "Dean's List",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.tertiary,
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        shape = RoundedCornerShape(18.dp),
                        color = if (dark) colors.surfaceContainer.copy(alpha = 0.85f) else colors.surfaceContainerLow,
                        border = colors.glassBorder(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier.size(48.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val stroke = 4.5.dp.toPx()
                                    val inset = stroke / 2f
                                    val arcSize = Size(size.width - stroke, size.height - stroke)
                                    drawArc(
                                        color = colors.onSurface.copy(alpha = 0.12f),
                                        startAngle = 0f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        topLeft = Offset(inset, inset),
                                        size = arcSize,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                                    )
                                    drawArc(
                                        brush = Brush.linearGradient(listOf(colors.primary, colors.tertiary)),
                                        startAngle = -90f,
                                        sweepAngle = 360f * 0.71f,
                                        useCenter = false,
                                        topLeft = Offset(inset, inset),
                                        size = arcSize,
                                        style = Stroke(width = stroke, cap = StrokeCap.Round),
                                    )
                                }
                                Text(
                                    text = "71%",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFeatureSettings = "tnum",
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = colors.onSurface,
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "TUITION",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                                    color = colors.onSurfaceVariant,
                                )
                                Text(
                                    text = "Settled",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.onSurface,
                                )
                                Text(
                                    text = "₱11.2k left",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = colors.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Crisp Editorial Copy Block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "02 · REAL-TIME INSIGHT",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.8.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.tertiary,
            )
            Text(
                text = "Clarity across\ngrades & balance.",
                style = MaterialTheme.typography.displaySmall,
                color = colors.onBackground,
            )
            Text(
                text = "Track your GWA momentum, subject standings, and tuition receipts in one crisp obsidian ledger.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// BEAT 3 — Luminous Glass Optical QR Aperture & Campus Domain Link
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun AuroraCampusLinkStage(
    pageOffset: Float,
    brand: WhiteLabelBrand,
    serverInput: String,
    onServerInputChange: (String) -> Unit,
    probing: Boolean,
    probedInstitution: InstitutionBrandConfig?,
    feedback: String?,
    isError: Boolean,
    onScanQr: () -> Unit,
    onProbeUrl: (String) -> Unit,
    onUsePreview: () -> Unit,
    onUseLocalDev: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.isDarkSurface()
    val stageScale = (1f - 0.04f * abs(pageOffset)).coerceIn(0.92f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
                .graphicsLayer {
                    scaleX = stageScale
                    scaleY = stageScale
                    translationX = pageOffset * -24f
                },
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (brand.isLocked) "03 · VERIFIED CAMPUS" else "03 · INSTANT LINK",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.8.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.secondary,
                )
                Text(
                    text = if (brand.isLocked) {
                        "Ready for\n${brand.appName}."
                    } else {
                        "Connect your\nschool once."
                    },
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.onBackground,
                )
                Text(
                    text = if (brand.isLocked) {
                        "Your school's official portal is pre-configured for direct sign-in."
                    } else {
                        "Scan your school's KoAkademy QR or enter its domain — the entire palette adapts automatically."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }

            if (brand.isLocked) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = if (dark) colors.surfaceContainerLow.copy(alpha = 0.78f) else colors.surfaceContainerLowest.copy(alpha = 0.90f),
                    border = colors.glassBorder(tint = colors.primary),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = SquircleShape,
                            color = colors.primary.copy(alpha = 0.16f),
                            contentColor = colors.primary,
                            border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.34f)),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(22.dp))
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = brand.appName,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface,
                            )
                            Text(
                                text = brand.lockedServerUrl.orEmpty().ifBlank { "Official Campus Server" },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            } else {
                CampusLinkStage(
                    serverInput = serverInput,
                    onServerInputChange = onServerInputChange,
                    probing = probing,
                    probedInstitution = probedInstitution,
                    feedback = feedback,
                    isError = isError,
                    onScanQr = onScanQr,
                    onProbeUrl = onProbeUrl,
                    onUsePreview = onUsePreview,
                    onUseLocalDev = onUseLocalDev,
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun OnboardingScreenPreview() {
    AppTheme(darkTheme = true) {
        OnboardingScreen(onFinished = {})
    }
}
