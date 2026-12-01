package com.example.myapplication.ui.onboarding

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Verified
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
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
import com.example.myapplication.ui.components.KoProgressTrack
import com.example.myapplication.ui.probeKoAkademyServer
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.HeroOrbits
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.TicketCutoutShape
import com.example.myapplication.ui.theme.heroBorder
import com.example.myapplication.ui.theme.heroGradient
import com.example.myapplication.ui.theme.onHero
import com.example.myapplication.ui.theme.pressScale
import kotlin.math.abs
import kotlinx.coroutines.launch
import myapplication.sharedui.generated.resources.Res
import myapplication.sharedui.generated.resources.koakademy_mark
import org.jetbrains.compose.resources.painterResource

/**
 * "The Living Campus Pass" — Unified 3-beat interactive onboarding & campus link stage:
 * - Beat 1: Miniature perforated Class Pass (TicketCutoutShape) with pager-offset parallax.
 * - Beat 2: Editorial 64sp GWA figure + SoftStarburstShape seal + tuition progress track.
 * - Beat 3: Tactile QR Viewfinder Pass + clean KoTextField domain bar that live-morphs
 *           the app palette on probe (or ready-to-enter card for locked white-label builds).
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
            // Minimal edge-to-edge brand row (zero TopAppBar chrome)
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
                        size = 34.dp,
                    )
                } else {
                    Surface(
                        modifier = Modifier.size(34.dp),
                        shape = SquircleShape,
                        color = colors.primaryContainer,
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
                        color = colors.surfaceContainerHigh,
                        contentColor = colors.onSurfaceVariant,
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
            // Thumb-zone spring-morphing capsule indicators + shape-morphing KoButton
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp)
                    .padding(top = 8.dp, bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (index in 0 until totalBeats) {
                        val active = index == pagerState.currentPage
                        val width by animateDpAsState(
                            targetValue = if (active) 28.dp else 8.dp,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
                            label = "beatIndicatorW",
                        )
                        val fill by animateColorAsState(
                            targetValue = if (active) {
                                colors.primary
                            } else {
                                colors.outlineVariant.copy(alpha = 0.75f)
                            },
                            animationSpec = KoMotion.color,
                            label = "beatIndicatorColor",
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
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
                    else -> "Use preview"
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
                0 -> BeatScheduleArtifact(pageOffset = pageOffset)
                1 -> BeatStandingArtifact(pageOffset = pageOffset)
                else -> BeatCampusLink(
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

@Composable
private fun BeatScheduleArtifact(pageOffset: Float) {
    val colors = MaterialTheme.colorScheme
    val onHero = colors.onHero()
    val pulse = rememberInfiniteTransition(label = "liveDot")
    val dotAlpha by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "liveDotAlpha",
    )

    val cardScale = (1f - 0.05f * abs(pageOffset)).coerceIn(0.92f, 1f)
    val heroParallax = pageOffset * -48f
    val secondaryParallax = pageOffset * -84f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        // Living miniature Perforated Class Pass with pager-offset parallax
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 30.dp),
        ) {
            val ticketShape = TicketCutoutShape(cutoutFraction = 0.66f, cornerRadius = 26.dp, notchRadius = 9.dp)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationX = heroParallax
                        scaleX = cardScale
                        scaleY = cardScale
                    },
                shape = ticketShape,
                color = Color.Transparent,
                contentColor = onHero,
                border = colors.heroBorder(),
            ) {
                Box(modifier = Modifier.background(colors.heroGradient(), ticketShape)) {
                    HeroOrbits(modifier = Modifier.matchParentSize(), color = onHero)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "UP NEXT · 10:00 AM",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        letterSpacing = 1.1.sp,
                                        fontFeatureSettings = "tnum",
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = onHero.copy(alpha = 0.80f),
                                    modifier = Modifier.weight(1f),
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = onHero.copy(alpha = 0.18f),
                                    contentColor = onHero,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .graphicsLayer { alpha = dotAlpha }
                                                .clip(CircleShape)
                                                .background(onHero),
                                        )
                                        Text(
                                            text = "LIVE",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.8.sp,
                                            ),
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "CS 201 · Data Structures",
                                style = MaterialTheme.typography.headlineSmall,
                                color = onHero,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Prof. M. Cruz · 1h 30m lecture",
                                style = MaterialTheme.typography.bodySmall,
                                color = onHero.copy(alpha = 0.82f),
                            )
                        }

                        // Dashed perforation tear line
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                                .height(1.dp),
                        ) {
                            drawLine(
                                color = onHero.copy(alpha = 0.30f),
                                start = Offset.Zero,
                                end = Offset(size.width, 0f),
                                strokeWidth = 1.2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f), 0f),
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "Room 304  ·  BSCS 2A",
                                style = MaterialTheme.typography.labelLarge,
                                color = onHero.copy(alpha = 0.92f),
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CloudOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = onHero.copy(alpha = 0.85f),
                                )
                                Text(
                                    text = "Offline-ready",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = onHero.copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                }
            }

            // Secondary floating next-session chip with deeper spring parallax
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(y = 26.dp)
                    .padding(end = 12.dp)
                    .graphicsLayer {
                        translationX = secondaryParallax
                    },
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceContainerHigh,
                contentColor = colors.onSurface,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f)),
                shadowElevation = 4.dp,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "1:00 PM",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.Bold,
                        ),
                        color = colors.primary,
                    )
                    Text(
                        text = "CS 210 · Lab 2",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        Text(
            text = "CAMPUS PORTAL",
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = colors.primary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Your term,\nin your pocket.",
            style = MaterialTheme.typography.displaySmall,
            color = colors.onBackground,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Schedules, grades & tuition—even when campus Wi-Fi drops.",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun BeatStandingArtifact(pageOffset: Float) {
    val colors = MaterialTheme.colorScheme
    val cardScale = (1f - 0.05f * abs(pageOffset)).coerceIn(0.92f, 1f)
    val cardParallax = pageOffset * -44f
    val sealParallax = pageOffset * -96f
    val sealRotation = pageOffset * -14f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        // Living miniature 64sp GWA + Starburst Seal + Tuition Bar artifact
        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationX = cardParallax
                        scaleX = cardScale
                        scaleY = cardScale
                    },
                shape = NotchShape,
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.50f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "FIRST SEMESTER GWA",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    letterSpacing = 1.2.sp,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = colors.primary,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "1.51",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                color = colors.onSurface,
                            )
                            Text(
                                text = "17 units · Dean's list standing",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }

                        // SoftStarburstShape celebration seal with differential parallax & rotation
                        Surface(
                            modifier = Modifier
                                .size(82.dp)
                                .graphicsLayer {
                                    translationX = sealParallax * 0.25f
                                    rotationZ = sealRotation
                                },
                            shape = SoftStarburstShape(lobes = 10, depthFraction = 0.085f),
                            color = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer,
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(8.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Verified,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = colors.primary,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "HONORS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.6.sp,
                                    ),
                                    color = colors.onPrimaryContainer,
                                )
                            }
                        }
                    }

                    // Concentric inset tuition card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceContainerHigh,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            KoProgressTrack(
                                progress = 0.71f,
                                label = "Tuition settled",
                                valueLabel = "71% · ₱12,450 due",
                                color = colors.tertiary,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        Text(
            text = "ACADEMIC STANDING",
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = colors.primary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Grades and tuition,\ntogether.",
            style = MaterialTheme.typography.displaySmall,
            color = colors.onBackground,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Ratings as they post, what-if GWA projections, and every receipt in one calm feed.",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun BeatCampusLink(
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
    val cardParallax = pageOffset * -32f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        if (brand.isLocked) {
            // Locked white-label builds skip URL input and show a crisp ready-to-sign-in pass
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { translationX = cardParallax },
                shape = RoundedCornerShape(28.dp),
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.28f)),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(52.dp),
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
                    )
                    Text(
                        text = "Pre-configured for your institution. Sign in with your registrar-issued credentials to open your portal.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onPrimaryContainer.copy(alpha = 0.84f),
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
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "LINK YOUR CAMPUS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.primary,
                    )
                    Text(
                        text = "Connect your\nschool portal.",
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

@Preview(name = "Living Campus Pass Onboarding")
@Composable
private fun OnboardingPreview() {
    AppTheme {
        OnboardingScreen(onFinished = {})
    }
}
