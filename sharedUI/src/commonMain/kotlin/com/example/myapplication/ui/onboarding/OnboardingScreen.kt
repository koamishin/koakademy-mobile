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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Star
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.example.myapplication.ui.components.BentoTone
import com.example.myapplication.ui.components.KoBentoTile
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.probeKoAkademyServer
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.BentoDotBackdrop
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.bento
import com.example.myapplication.ui.theme.onHero
import com.example.myapplication.ui.theme.pressScale
import kotlin.math.abs
import kotlinx.coroutines.launch
import myapplication.sharedui.generated.resources.Res
import myapplication.sharedui.generated.resources.koakademy_mark
import org.jetbrains.compose.resources.painterResource

/**
 * Playful Bento Studio Onboarding — proper, hyper-visual 3-beat interactive stage:
 * - Beat 1: Multi-color 3D Bento illustration grid (Isometric Timetable Stack + Offline Cloud
 *           Shield Canvas art + 18-Week Term Streak matrix + floating starburst sticker)
 * - Beat 2: Multi-color 3D Bento data-art stage (Animated rising grade spline/bars + 1.51 GWA
 *           Honors Starburst Medal + 71% 3D Donut Ring + upward grade delta stack)
 * - Beat 3: Interactive 3D QR Portal Gate + concentric domain bar + Butter/Mint quick-pick tiles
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
    val haptics = LocalHapticFeedback.current
    val platformActions = rememberPlatformActions()

    var serverInput by remember { mutableStateOf("") }
    var probing by remember { mutableStateOf(false) }
    var probedInstitution by remember { mutableStateOf<InstitutionBrandConfig?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    val isLastBeat = pagerState.currentPage == totalBeats - 1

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

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val activeBrand = probedInstitution
                if (activeBrand != null && !activeBrand.isDemo) {
                    InstitutionLogoBadge(
                        institution = activeBrand,
                        size = 36.dp,
                    )
                } else {
                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = SquircleShape,
                        color = colors.primaryContainer,
                        border = BorderStroke(1.5.dp, colors.primary.copy(alpha = 0.25f)),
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = probedInstitution?.name ?: fallbackBrand.appName,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Step ${pagerState.currentPage + 1} of $totalBeats",
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                    )
                }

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
                        color = colors.surfaceContainerLow,
                        contentColor = colors.onSurfaceVariant,
                        border = BorderStroke(1.5.dp, colors.outlineVariant.copy(alpha = 0.7f)),
                    ) {
                        Text(
                            text = "Skip",
                            style = MaterialTheme.typography.labelLarge,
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
                    .padding(top = 8.dp, bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                // Playful multi-color pill step indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val beatColors = listOf(
                        colors.primary,
                        MaterialTheme.bento.mintAccent,
                        MaterialTheme.bento.coralAccent,
                    )
                    for (index in 0 until totalBeats) {
                        val active = index == pagerState.currentPage
                        val width by animateDpAsState(
                            targetValue = if (active) 30.dp else 10.dp,
                            animationSpec = spring(dampingRatio = 0.70f, stiffness = 380f),
                            label = "beatPillW",
                        )
                        val fill by animateColorAsState(
                            targetValue = if (active) {
                                beatColors[index]
                            } else {
                                colors.outlineVariant.copy(alpha = 0.75f)
                            },
                            animationSpec = KoMotion.color,
                            label = "beatPillColor",
                        )
                        Box(
                            modifier = Modifier
                                .height(9.dp)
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
                    !isLastBeat -> "Next"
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Subtle studio dot-paper backdrop across the whole onboarding stage
            BentoDotBackdrop(
                modifier = Modifier.fillMaxSize(),
                color = colors.onBackground.copy(alpha = 0.045f),
                spacing = 24.dp,
                dotRadius = 1.4.dp,
            )

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1,
            ) { index ->
                val pageOffset = (pagerState.currentPage - index) + pagerState.currentPageOffsetFraction
                when (index) {
                    0 -> BentoScheduleStage(pageOffset = pageOffset)
                    1 -> BentoPulseStage(pageOffset = pageOffset)
                    else -> BentoCampusLinkStage(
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
// BEAT 1 — Multi-Color 3D Bento Timetable, Offline Cloud Shield & Term Streak Matrix
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun BentoScheduleStage(pageOffset: Float) {
    val colors = MaterialTheme.colorScheme
    val bento = MaterialTheme.bento
    val onHero = colors.onHero()

    val infinite = rememberInfiniteTransition(label = "beat1Motion")
    val floatY by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "beat1Float",
    )
    val pulseAlpha by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "beat1Pulse",
    )

    val stageScale = (1f - 0.04f * abs(pageOffset)).coerceIn(0.92f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Rich 2-column Asymmetrical 3D Bento Illustration Composition
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
                .graphicsLayer {
                    scaleX = stageScale
                    scaleY = stageScale
                },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // LEFT HERO COBALT TILE — 3D Animated Timetable Stack
                KoBentoTile(
                    tone = BentoTone.Hero,
                    shape = RoundedCornerShape(30.dp),
                    ledgeDepth = 5.dp,
                    showDotTexture = true,
                    modifier = Modifier
                        .weight(1.22f)
                        .fillMaxHeight()
                        .graphicsLayer { translationX = pageOffset * -36f },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "TODAY",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp,
                                ),
                                color = onHero.copy(alpha = 0.80f),
                            )
                            Surface(
                                shape = CircleShape,
                                color = bento.butterSurface,
                                contentColor = bento.butterContent,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .graphicsLayer { alpha = pulseAlpha }
                                            .clip(CircleShape)
                                            .background(bento.coralAccent),
                                    )
                                    Text(
                                        text = "LIVE",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    )
                                }
                            }
                        }

                        // Layered 3D Timetable Blocks Illustration
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { translationY = floatY },
                            verticalArrangement = Arrangement.spacedBy(9.dp),
                        ) {
                            MiniTimetableBlock(
                                time = "08:00",
                                code = "MATH 102",
                                room = "Rm 201",
                                bg = onHero.copy(alpha = 0.16f),
                                fg = onHero,
                                accent = bento.mintSurface,
                                highlighted = false,
                            )
                            MiniTimetableBlock(
                                time = "10:00",
                                code = "CS 201",
                                room = "Room 304 · Next",
                                bg = bento.butterSurface,
                                fg = bento.butterContent,
                                accent = bento.coralAccent,
                                highlighted = true,
                            )
                            MiniTimetableBlock(
                                time = "13:00",
                                code = "CS 210",
                                room = "Comp Lab 2",
                                bg = onHero.copy(alpha = 0.16f),
                                fg = onHero,
                                accent = bento.lavenderSurface,
                                highlighted = false,
                            )
                        }

                        Text(
                            text = "3 classes · 4h 30m",
                            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                            color = onHero.copy(alpha = 0.84f),
                        )
                    }
                }

                // RIGHT STACKED COLUMN — Mint Offline Cloud Shield + Butter 18-Week Matrix
                Column(
                    modifier = Modifier
                        .weight(0.86f)
                        .fillMaxHeight()
                        .graphicsLayer { translationX = pageOffset * -64f },
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // TOP RIGHT: Mint Cloud-Shield Canvas Illustration
                    KoBentoTile(
                        tone = BentoTone.Mint,
                        shape = RoundedCornerShape(28.dp),
                        ledgeDepth = 5.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1.05f),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .graphicsLayer { translationY = -floatY * 0.8f },
                            ) {
                                val cx = size.width * 0.50f
                                val cy = size.height * 0.54f
                                val r = size.minDimension * 0.25f

                                // Soft 3D cloud shadow base
                                drawRoundRect(
                                    color = bento.mintEdge,
                                    topLeft = Offset(cx - r * 1.45f, cy - r * 0.10f),
                                    size = Size(r * 2.9f, r * 1.25f),
                                    cornerRadius = CornerRadius(r * 0.65f, r * 0.65f),
                                )
                                // Fluffy 3D cloud lobes
                                drawCircle(color = Color.White, radius = r * 0.78f, center = Offset(cx - r * 0.72f, cy + r * 0.10f))
                                drawCircle(color = Color.White, radius = r * 1.02f, center = Offset(cx, cy - r * 0.24f))
                                drawCircle(color = Color.White, radius = r * 0.74f, center = Offset(cx + r * 0.76f, cy + r * 0.14f))
                                drawRoundRect(
                                    color = Color.White,
                                    topLeft = Offset(cx - r * 1.42f, cy - r * 0.05f),
                                    size = Size(r * 2.84f, r * 0.98f),
                                    cornerRadius = CornerRadius(r * 0.55f, r * 0.55f),
                                )
                                // Emerald verified check badge
                                val badgeCenter = Offset(cx + r * 0.85f, cy + r * 0.58f)
                                drawCircle(color = bento.mintAccent, radius = r * 0.54f, center = badgeCenter)
                                val checkPath = Path().apply {
                                    moveTo(badgeCenter.x - r * 0.22f, badgeCenter.y + r * 0.02f)
                                    lineTo(badgeCenter.x - r * 0.04f, badgeCenter.y + r * 0.20f)
                                    lineTo(badgeCenter.x + r * 0.26f, badgeCenter.y - r * 0.16f)
                                }
                                drawPath(
                                    path = checkPath,
                                    color = Color.White,
                                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                                )
                            }
                            Text(
                                text = "Offline-first",
                                style = MaterialTheme.typography.titleSmall,
                                color = bento.mintContent,
                                maxLines = 1,
                            )
                        }
                    }

                    // BOTTOM RIGHT: Butter 18-Week Streak Calendar Matrix
                    KoBentoTile(
                        tone = BentoTone.Butter,
                        shape = RoundedCornerShape(28.dp),
                        ledgeDepth = 5.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.95f),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "TERM",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp,
                                    ),
                                    color = bento.butterContent.copy(alpha = 0.72f),
                                )
                                Text(
                                    text = "Wk 12",
                                    style = MaterialTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                    color = bento.butterContent,
                                )
                            }

                            // 3x6 Week Progress Dot Grid
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                            ) {
                                val cols = 6
                                val rows = 3
                                val gapX = size.width / cols
                                val gapY = size.height / rows
                                val pillR = 5.2.dp.toPx()
                                var week = 1
                                for (r in 0 until rows) {
                                    for (c in 0 until cols) {
                                        val center = Offset(gapX * (c + 0.5f), gapY * (r + 0.5f))
                                        when {
                                            week == 12 -> {
                                                drawCircle(color = bento.coralAccent.copy(alpha = 0.25f), radius = pillR * 1.55f, center = center)
                                                drawCircle(color = bento.coralAccent, radius = pillR * 1.05f, center = center)
                                            }
                                            week < 12 -> {
                                                drawCircle(color = bento.butterAccent, radius = pillR, center = center)
                                            }
                                            else -> {
                                                drawCircle(color = bento.butterContent.copy(alpha = 0.16f), radius = pillR * 0.85f, center = center)
                                            }
                                        }
                                        week++
                                    }
                                }
                            }

                            Text(
                                text = "6 wks to finals",
                                style = MaterialTheme.typography.labelSmall,
                                color = bento.butterContent.copy(alpha = 0.78f),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Bottom Editorial Narrative Block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 22.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = bento.cobaltSurface,
                contentColor = bento.cobaltContent,
            ) {
                Text(
                    text = "CAMPUS STUDIO",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.3.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
            Text(
                text = "Your campus day,\nsculpted.",
                style = MaterialTheme.typography.displaySmall,
                color = colors.onBackground,
            )
            Text(
                text = "Live timetable blocks, room radar, and offline caching that works even when campus Wi-Fi drops.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MiniTimetableBlock(
    time: String,
    code: String,
    room: String,
    bg: Color,
    fg: Color,
    accent: Color,
    highlighted: Boolean,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = bg,
        contentColor = fg,
        shadowElevation = if (highlighted) 4.dp else 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(accent),
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = code,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                    )
                    Text(
                        text = time,
                        style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = fg.copy(alpha = 0.78f),
                    )
                }
                Text(
                    text = room,
                    style = MaterialTheme.typography.labelSmall,
                    color = fg.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// BEAT 2 — Multi-Color 3D Bento Trajectory Chart, Honors Starburst & Donut Ring
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun BentoPulseStage(pageOffset: Float) {
    val colors = MaterialTheme.colorScheme
    val bento = MaterialTheme.bento

    val infinite = rememberInfiniteTransition(label = "beat2Motion")
    val sealBob by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "beat2SealBob",
    )
    val stageScale = (1f - 0.04f * abs(pageOffset)).coerceIn(0.92f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Multi-Color 3D Bento Data-Art Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp)
                .graphicsLayer {
                    scaleX = stageScale
                    scaleY = stageScale
                },
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // TOP WIDE LAVENDER TILE — 3D Rising Grade Trajectory + 1.51 GWA + Floating Honors Seal
            KoBentoTile(
                tone = BentoTone.Lavender,
                shape = RoundedCornerShape(30.dp),
                ledgeDepth = 5.dp,
                showDotTexture = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .graphicsLayer { translationX = pageOffset * -34f },
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1.1f).fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = "TERM GWA",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp,
                                ),
                                color = bento.lavenderAccent,
                            )
                            Text(
                                text = "1.51",
                                style = MaterialTheme.typography.displayMedium.copy(fontFeatureSettings = "tnum"),
                                color = bento.lavenderContent,
                            )
                        }

                        // Illustrated 3D Rising Trajectory Bars
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                        ) {
                            val heights = listOf(0.45f, 0.58f, 0.72f, 0.84f, 1.0f)
                            val barColors = listOf(
                                bento.cobaltAccent.copy(alpha = 0.45f),
                                bento.cobaltAccent.copy(alpha = 0.65f),
                                bento.lavenderAccent.copy(alpha = 0.78f),
                                bento.mintAccent.copy(alpha = 0.85f),
                                bento.coralAccent,
                            )
                            val count = heights.size
                            val slotW = size.width / count
                            val barW = slotW * 0.58f
                            val points = mutableListOf<Offset>()

                            heights.forEachIndexed { i, h ->
                                val barH = size.height * h
                                val x = i * slotW + (slotW - barW) / 2f
                                val y = size.height - barH
                                drawRoundRect(
                                    color = barColors[i],
                                    topLeft = Offset(x, y),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                                )
                                points.add(Offset(x + barW / 2f, y + 6.dp.toPx()))
                            }

                            // Crisp white trajectory dots at bar crowns
                            points.forEach { pt ->
                                drawCircle(color = Color.White, radius = 3.dp.toPx(), center = pt)
                            }
                        }
                    }

                    // Floating 3D Golden Starburst Honors Medal
                    Box(
                        modifier = Modifier
                            .weight(0.75f)
                            .fillMaxHeight()
                            .graphicsLayer {
                                translationY = sealBob
                                rotationZ = -6f + pageOffset * -12f
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        // Subtle offset shadow starburst behind medal
                        Box(
                            modifier = Modifier
                                .offset(y = 6.dp)
                                .size(112.dp)
                                .clip(SoftStarburstShape(lobes = 10, depthFraction = 0.09f))
                                .background(bento.butterEdge),
                        )
                        Surface(
                            modifier = Modifier.size(112.dp),
                            shape = SoftStarburstShape(lobes = 10, depthFraction = 0.09f),
                            color = bento.butterSurface,
                            contentColor = bento.butterContent,
                            border = BorderStroke(2.dp, bento.butterAccent.copy(alpha = 0.45f)),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(10.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Star,
                                    contentDescription = null,
                                    tint = bento.coralAccent,
                                    modifier = Modifier.size(26.dp),
                                )
                                Text(
                                    text = "DEAN'S",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp,
                                    ),
                                )
                                Text(
                                    text = "LIST",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = bento.coralAccent,
                                )
                            }
                        }
                    }
                }
            }

            // BOTTOM 2-TILE ROW — Coral Tuition 3D Donut Ring + Mint Grade Delta Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .graphicsLayer { translationX = pageOffset * -58f },
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // LEFT: Coral 3D Donut Ring Tuition Tile
                KoBentoTile(
                    tone = BentoTone.Coral,
                    shape = RoundedCornerShape(28.dp),
                    ledgeDepth = 5.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(66.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(Modifier.fillMaxSize()) {
                                val stroke = 9.dp.toPx()
                                val inset = stroke / 2f
                                val arcSize = Size(size.width - stroke, size.height - stroke)
                                drawArc(
                                    color = bento.coralEdge,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = arcSize,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                                )
                                drawArc(
                                    color = bento.coralAccent,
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
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = bento.coralContent,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tuition",
                                style = MaterialTheme.typography.titleSmall,
                                color = bento.coralContent,
                            )
                            Text(
                                text = "₱12.4k",
                                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                                color = bento.coralAccent,
                            )
                            Text(
                                text = "Due Nov 15",
                                style = MaterialTheme.typography.labelSmall,
                                color = bento.coralContent.copy(alpha = 0.74f),
                                maxLines = 1,
                            )
                        }
                    }
                }

                // RIGHT: Mint Grade Momentum Tile
                KoBentoTile(
                    tone = BentoTone.Mint,
                    shape = RoundedCornerShape(28.dp),
                    ledgeDepth = 5.dp,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "CS 201",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = bento.mintContent,
                            )
                            Surface(
                                shape = CircleShape,
                                color = bento.mintAccent,
                                contentColor = Color.White,
                            ) {
                                Text(
                                    text = "↑ 0.25",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                        }
                        Text(
                            text = "1.25",
                            style = MaterialTheme.typography.headlineLarge.copy(fontFeatureSettings = "tnum"),
                            color = bento.mintContent,
                        )
                        Text(
                            text = "What-if ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = bento.mintContent.copy(alpha = 0.78f),
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        // Bottom Editorial Narrative Block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 22.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = bento.mintSurface,
                contentColor = bento.mintContent,
            ) {
                Text(
                    text = "ACADEMIC PULSE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.3.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
            Text(
                text = "Grades & tuition,\nin full color.",
                style = MaterialTheme.typography.displaySmall,
                color = colors.onBackground,
            )
            Text(
                text = "Track ratings as they post, simulate finals with What-If GWA, and keep every receipt in one calm feed.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// BEAT 3 — Visual 3D QR Portal Gate + Live Palette Morphing Campus Link
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun BentoCampusLinkStage(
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
    val bento = MaterialTheme.bento
    val cardParallax = pageOffset * -28f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        if (brand.isLocked) {
            KoBentoTile(
                tone = BentoTone.Cobalt,
                shape = RoundedCornerShape(30.dp),
                ledgeDepth = 5.dp,
                showDotTexture = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationX = cardParallax },
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(54.dp),
                        shape = SquircleShape,
                        color = colors.primary,
                        contentColor = colors.onPrimary,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.School, contentDescription = null, modifier = Modifier.size(26.dp))
                        }
                    }
                    Text(
                        text = brand.appName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = bento.cobaltContent,
                    )
                    Text(
                        text = "Pre-configured for your institution. Sign in with your registrar-issued credentials to open your portal.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = bento.cobaltContent.copy(alpha = 0.84f),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = colors.primary,
                        )
                        Text(
                            text = "Campus server verified",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary,
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier.graphicsLayer { translationX = cardParallax },
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = bento.coralSurface,
                        contentColor = bento.coralContent,
                    ) {
                        Text(
                            text = "CONNECT CAMPUS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.3.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                    Text(
                        text = "Link your school\nin one scan.",
                        style = MaterialTheme.typography.displaySmall,
                        color = colors.onBackground,
                    )
                }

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
    }
}

@Preview(name = "Playful Bento Studio Onboarding")
@Composable
private fun OnboardingPreview() {
    AppTheme {
        OnboardingScreen(onFinished = {})
    }
}
