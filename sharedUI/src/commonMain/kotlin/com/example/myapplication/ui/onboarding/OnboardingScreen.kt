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
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.myapplication.ui.ensureLocalNetworkAccess
import com.example.myapplication.ui.probeKoAkademyServer
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.KoMotion
import kotlin.math.abs
import kotlinx.coroutines.launch
import myapplication.sharedui.generated.resources.Res
import myapplication.sharedui.generated.resources.koakademy_mark
import org.jetbrains.compose.resources.painterResource

/**
 * Pure Material 3 Expressive Onboarding — minimal, clean tonal surfaces paired with bold,
 * iconic [MaterialShapes] visuals customized for KoAkademy Portal Access:
 * - Beat 1: Sculptural Arch + SoftBurst live schedule visual with [LinearWavyProgressIndicator]
 * - Beat 2: Sculptural Cookie9Sided GWA medallion + Clover4Leaf [CircularWavyProgressIndicator]
 * - Beat 3: Dedicated Portal Access Campus Link stage (QR crest + domain + connected toggle group)
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
            if (!platformActions.ensureLocalNetworkAccess(clean)) {
                probing = false
                feedback = "Local network access is required to connect to $clean. Allow Nearby devices permission in Android Settings and try again."
                isError = true
                return@launch
            }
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
        containerColor = colors.surface,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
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
                        shape = MaterialShapes.Cookie9Sided.toShape(),
                        color = colors.primaryContainer,
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.koakademy_mark),
                            contentDescription = "KoAkademy",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().padding(4.dp),
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = probedInstitution?.name ?: fallbackBrand.appName,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )

                if (!isLastBeat) {
                    TextButton(
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            if (fallbackBrand.isLocked) {
                                onFinished()
                            } else {
                                scope.launch { pagerState.animateScrollToPage(totalBeats - 1) }
                            }
                        },
                        shapes = ButtonDefaults.shapes(),
                    ) {
                        Text(
                            text = "Skip",
                            style = MaterialTheme.typography.labelLarge,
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
                    .padding(horizontal = 24.dp)
                    .padding(top = 8.dp, bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (index in 0 until totalBeats) {
                        val active = index == pagerState.currentPage
                        val width by animateDpAsState(
                            targetValue = if (active) 32.dp else 8.dp,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                            label = "m3BeatPillW",
                        )
                        val fill by animateColorAsState(
                            targetValue = if (active) colors.primary else colors.surfaceContainerHighest,
                            animationSpec = KoMotion.color,
                            label = "m3BeatPillColor",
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
                0 -> ExpressiveScheduleBeat(pageOffset = pageOffset)
                1 -> ExpressiveStandingBeat(pageOffset = pageOffset)
                else -> ExpressivePortalAccessBeat(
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

// ─────────────────────────────────────────────────────────────────────────────
// BEAT 1 — Minimal, Sculptural M3 Expressive Schedule Visual (Arch + SoftBurst)
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveScheduleBeat(pageOffset: Float) {
    val colors = MaterialTheme.colorScheme
    val infinite = rememberInfiniteTransition(label = "m3Beat1Spin")
    val slowSpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "softBurstSpin",
    )
    val stageScale = (1f - 0.05f * abs(pageOffset)).coerceIn(0.90f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Centered sculptural M3 Expressive composition with generous negative space
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .graphicsLayer {
                    scaleX = stageScale
                    scaleY = stageScale
                },
            contentAlignment = Alignment.Center,
        ) {
            // Iconic M3 Arch container housing the live class focus
            Surface(
                modifier = Modifier
                    .size(width = 236.dp, height = 264.dp)
                    .graphicsLayer { translationX = pageOffset * -28f },
                shape = MaterialShapes.Arch.toShape(),
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Spacer(Modifier.height(6.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "UP NEXT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 1.6.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = colors.primary,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "10:00",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            color = colors.onPrimaryContainer,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "CS 201 · Room 304",
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onPrimaryContainer.copy(alpha = 0.85f),
                        )
                    }

                    LinearWavyProgressIndicator(
                        progress = { 0.66f },
                        modifier = Modifier.fillMaxWidth(0.84f),
                        color = colors.primary,
                        trackColor = colors.onPrimaryContainer.copy(alpha = 0.14f),
                    )
                }
            }

            // Rotating M3 SoftBurst emblem anchored at top-right
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-18).dp, y = 20.dp)
                    .size(76.dp)
                    .graphicsLayer { translationX = pageOffset * -56f },
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationZ = slowSpin },
                    shape = MaterialShapes.SoftBurst.toShape(),
                    color = colors.tertiaryContainer,
                ) {}
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = colors.onTertiaryContainer,
                    modifier = Modifier.size(28.dp),
                )
            }

            // Clean M3 tonal Offline pill anchored at bottom-left
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 12.dp, y = (-12).dp)
                    .graphicsLayer { translationX = pageOffset * -44f },
                shape = CircleShape,
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CloudDone,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Offline ready",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "TIMETABLE",
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = colors.primary,
            )
            Text(
                text = "Every class,\nright on time.",
                style = MaterialTheme.typography.displaySmall,
                color = colors.onSurface,
            )
            Text(
                text = "Your rooms, breaks, and weekly timetable stay synced on your device — ready even without campus Wi-Fi.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// BEAT 2 — Minimal Sculptural Standing Visual (Cookie9Sided + Clover4Leaf Wavy)
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressiveStandingBeat(pageOffset: Float) {
    val colors = MaterialTheme.colorScheme
    val stageScale = (1f - 0.05f * abs(pageOffset)).coerceIn(0.90f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .graphicsLayer {
                    scaleX = stageScale
                    scaleY = stageScale
                },
            contentAlignment = Alignment.Center,
        ) {
            // Large sculptural M3 Cookie9Sided Standing Medallion
            Surface(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(x = 8.dp, y = (-10).dp)
                    .size(204.dp)
                    .graphicsLayer { translationX = pageOffset * -28f },
                shape = MaterialShapes.Cookie9Sided.toShape(),
                color = colors.tertiaryContainer,
                contentColor = colors.onTertiaryContainer,
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "GWA",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.5.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = colors.onTertiaryContainer.copy(alpha = 0.72f),
                    )
                    Text(
                        text = "1.51",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.onTertiaryContainer,
                    )
                    Text(
                        text = "Dean's list",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.tertiary,
                    )
                }
            }

            // Sculptural M3 Clover4Leaf Tuition Wavy Progress Badge
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-10).dp, y = (-12).dp)
                    .size(144.dp)
                    .graphicsLayer { translationX = pageOffset * -56f },
                shape = MaterialShapes.Clover4Leaf.toShape(),
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CircularWavyProgressIndicator(
                        progress = { 0.71f },
                        modifier = Modifier.size(86.dp),
                        color = colors.secondary,
                        trackColor = colors.onSecondaryContainer.copy(alpha = 0.14f),
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "71%",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFeatureSettings = "tnum",
                                fontWeight = FontWeight.Bold,
                            ),
                            color = colors.onSecondaryContainer,
                        )
                        Text(
                            text = "Paid",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSecondaryContainer.copy(alpha = 0.74f),
                        )
                    }
                }
            }

            // Minimal M3 delta pill anchored top-right
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-14).dp, y = 26.dp)
                    .graphicsLayer { translationX = pageOffset * -42f },
                shape = CircleShape,
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.TrendingUp,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "+0.18 term",
                        style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "ACADEMIC CLARITY",
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = colors.tertiary,
            )
            Text(
                text = "Standing & tuition,\nin one view.",
                style = MaterialTheme.typography.displaySmall,
                color = colors.onSurface,
            )
            Text(
                text = "See every grade update, GWA shift, and tuition receipt clearly without digging through menus.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// BEAT 3 — Dedicated M3 Expressive Portal Access Stage
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ExpressivePortalAccessBeat(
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
    val stageScale = (1f - 0.04f * abs(pageOffset)).coerceIn(0.92f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .graphicsLayer {
                scaleX = stageScale
                scaleY = stageScale
            },
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(
            modifier = Modifier.padding(top = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = if (brand.isLocked) "VERIFIED PORTAL" else "PORTAL ACCESS",
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 1.6.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = colors.primary,
            )
            Text(
                text = if (brand.isLocked) {
                    "Ready for\n${brand.appName}."
                } else {
                    "Connect your\ncampus portal."
                },
                style = MaterialTheme.typography.displaySmall,
                color = colors.onSurface,
            )
            Text(
                text = if (brand.isLocked) {
                    "Your institution's official portal is locked in for direct sign-in."
                } else {
                    "Scan your school's QR code or enter its domain to adapt the app to your campus."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
        }

        if (brand.isLocked) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = MaterialShapes.Cookie7Sided.toShape(),
                        color = colors.primary,
                        contentColor = colors.onPrimary,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(24.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = brand.appName,
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = brand.lockedServerUrl.orEmpty().ifBlank { "Official Campus Portal" },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onPrimaryContainer.copy(alpha = 0.78f),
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

        Spacer(Modifier.height(12.dp))
    }
}

@Preview(showBackground = true)
@Composable
private fun OnboardingScreenPreview() {
    AppTheme(darkTheme = false) {
        OnboardingScreen(onFinished = {})
    }
}
