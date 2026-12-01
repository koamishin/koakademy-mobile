package com.example.myapplication.ui.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Terminal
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.WhiteLabelBrand
import com.example.myapplication.ui.InstitutionLogoBadge
import com.example.myapplication.ui.ServerProbeResult
import com.example.myapplication.ui.components.BentoTone
import com.example.myapplication.ui.components.KoBentoTile
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.probeKoAkademyServer
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.bento
import com.example.myapplication.ui.theme.onHero
import kotlinx.coroutines.launch
import myapplication.sharedui.generated.resources.Res
import myapplication.sharedui.generated.resources.koakademy_mark
import org.jetbrains.compose.resources.painterResource

/**
 * Playful Bento Studio Campus Link stage shared by Beat 3 of [OnboardingScreen] and standalone
 * [FindSchoolScreen]. Features a 3D illustrated QR Portal Gate tile, concentric [KoTextField],
 * and multi-color Butter/Mint quick-pick studio tiles.
 */
@Composable
internal fun CampusLinkStage(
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
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val bento = MaterialTheme.bento

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Hero 3D Bento QR Portal Gate
        BentoQrPortalGate(
            probing = probing,
            probedInstitution = probedInstitution,
            onClick = onScanQr,
        )

        // Live-probed campus confirmation tile (theme already live-tinted!)
        AnimatedVisibility(
            visible = probedInstitution != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            probedInstitution?.let { campus ->
                KoBentoTile(
                    tone = BentoTone.Mint,
                    shape = RoundedCornerShape(20.dp),
                    ledgeDepth = 3.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        InstitutionLogoBadge(
                            institution = campus,
                            size = 38.dp,
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = campus.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = bento.mintContent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (campus.isDemo) {
                                    "Built-in preview campus ready"
                                } else {
                                    "${campus.subtitle} · Palette synced"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = bento.mintContent.copy(alpha = 0.80f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Connected",
                            tint = bento.mintAccent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Clean KoTextField domain bar
        KoTextField(
            value = serverInput,
            onValueChange = onServerInputChange,
            label = "Or enter campus domain",
            placeholder = "portal.myschool.edu.ph",
            leadingIcon = Icons.Outlined.Dns,
            trailing = if (serverInput.isNotBlank()) {
                {
                    KoButton(
                        text = "Check",
                        onClick = { onProbeUrl(serverInput) },
                        variant = KoButtonVariant.Tonal,
                        size = KoButtonSize.Small,
                        loading = probing,
                    )
                }
            } else {
                null
            },
            supportingText = feedback,
            isError = isError,
            singleLine = true,
            cornerRadius = 14.dp,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Go,
            ),
            keyboardActions = KeyboardActions(onGo = { onProbeUrl(serverInput) }),
        )

        // Multi-color Bento Quick-Pick Tiles (Butter + Mint)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            KoBentoTile(
                tone = if (probedInstitution?.isDemo == true) BentoTone.Cobalt else BentoTone.Butter,
                shape = RoundedCornerShape(18.dp),
                ledgeDepth = 3.5.dp,
                onClick = if (!probing) onUsePreview else null,
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = SquircleShape,
                        color = bento.butterAccent.copy(alpha = 0.22f),
                        contentColor = bento.butterContent,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Preview",
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                        )
                        Text(
                            text = "Demo campus",
                            style = MaterialTheme.typography.labelSmall,
                            color = bento.butterContent.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            KoBentoTile(
                tone = if (probedInstitution?.serverUrl?.contains("10.0.2.2") == true) BentoTone.Cobalt else BentoTone.Mint,
                shape = RoundedCornerShape(18.dp),
                ledgeDepth = 3.5.dp,
                onClick = if (!probing) onUseLocalDev else null,
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = SquircleShape,
                        color = bento.mintAccent.copy(alpha = 0.22f),
                        contentColor = bento.mintContent,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Terminal, contentDescription = null, modifier = Modifier.size(17.dp))
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Dev Host",
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                        )
                        Text(
                            text = "10.0.2.2:8000",
                            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = bento.mintContent.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BentoQrPortalGate(
    probing: Boolean,
    probedInstitution: InstitutionBrandConfig?,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val bento = MaterialTheme.bento
    val onHero = colors.onHero()

    val transition = rememberInfiniteTransition(label = "bentoQrSweep")
    val scanLineY by transition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.82f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bentoQrScanLine",
    )

    KoBentoTile(
        tone = BentoTone.Hero,
        shape = RoundedCornerShape(28.dp),
        ledgeDepth = 5.dp,
        showDotTexture = true,
        onClick = if (!probing) onClick else null,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Illustrated 3D Viewfinder Lens + Animated Scan Laser + School Swatch Orbs
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(onHero.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                    val bracketLen = size.minDimension * 0.28f
                    val bracketStroke = Stroke(
                        width = 2.8.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    )
                    val bracketColor = onHero.copy(alpha = 0.90f)

                    drawPath(
                        Path().apply {
                            moveTo(0f, bracketLen); lineTo(0f, 0f); lineTo(bracketLen, 0f)
                        },
                        color = bracketColor,
                        style = bracketStroke,
                    )
                    drawPath(
                        Path().apply {
                            moveTo(size.width - bracketLen, 0f); lineTo(size.width, 0f); lineTo(size.width, bracketLen)
                        },
                        color = bracketColor,
                        style = bracketStroke,
                    )
                    drawPath(
                        Path().apply {
                            moveTo(0f, size.height - bracketLen); lineTo(0f, size.height); lineTo(bracketLen, size.height)
                        },
                        color = bracketColor,
                        style = bracketStroke,
                    )
                    drawPath(
                        Path().apply {
                            moveTo(size.width - bracketLen, size.height); lineTo(size.width, size.height); lineTo(size.width, size.height - bracketLen)
                        },
                        color = bracketColor,
                        style = bracketStroke,
                    )

                    // Playful mini QR matrix squares behind icon
                    val cell = 5.dp.toPx()
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    drawRoundRect(
                        color = bento.butterAccent.copy(alpha = 0.65f),
                        topLeft = Offset(cx - 18.dp.toPx(), cy - 18.dp.toPx()),
                        size = Size(cell, cell),
                        cornerRadius = CornerRadius(2f, 2f),
                    )
                    drawRoundRect(
                        color = bento.mintAccent.copy(alpha = 0.70f),
                        topLeft = Offset(cx + 13.dp.toPx(), cy + 12.dp.toPx()),
                        size = Size(cell, cell),
                        cornerRadius = CornerRadius(2f, 2f),
                    )

                    // Glowing scan beam
                    val beamY = size.height * scanLineY
                    drawLine(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color.Transparent, bento.butterSurface, Color.Transparent),
                        ),
                        start = Offset(4.dp.toPx(), beamY),
                        end = Offset(size.width - 4.dp.toPx(), beamY),
                        strokeWidth = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }

                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = SquircleShape,
                    color = onHero.copy(alpha = 0.22f),
                    contentColor = onHero,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.QrCodeScanner,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = bento.butterSurface,
                    contentColor = bento.butterContent,
                ) {
                    Text(
                        text = if (probedInstitution != null) "SCAN ANOTHER" else "1-TAP QR GATE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                        ),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
                Text(
                    text = "Scan Campus QR",
                    style = MaterialTheme.typography.titleLarge,
                    color = onHero,
                )
                Text(
                    text = "Auto-tunes your school's colors, crest & portal link.",
                    style = MaterialTheme.typography.bodySmall,
                    color = onHero.copy(alpha = 0.86f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Standalone Campus Link screen using the same Playful Bento Studio layout.
 */
@Composable
fun FindSchoolScreen(
    fallbackBrand: WhiteLabelBrand = WhiteLabelBrand(),
    onPrepareInstitution: suspend (InstitutionBrandConfig) -> InstitutionBrandConfig = { it },
    onPreviewInstitution: (InstitutionBrandConfig) -> Unit = {},
    onSelectInstitution: (InstitutionBrandConfig) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val platformActions = rememberPlatformActions()

    var serverInput by remember { mutableStateOf("") }
    var probing by remember { mutableStateOf(false) }
    var probedInstitution by remember { mutableStateOf<InstitutionBrandConfig?>(null) }
    var feedback by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    fun probeUrl(rawUrl: String, autoContinue: Boolean = false) {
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
                    if (autoContinue) {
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
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            ) {
                val chosen = probedInstitution
                KoButton(
                    text = when {
                        chosen != null -> "Enter ${chosen.shortCode}"
                        serverInput.isNotBlank() -> "Connect & continue"
                        else -> "Continue with Preview"
                    },
                    onClick = {
                        when {
                            chosen != null -> onSelectInstitution(chosen)
                            serverInput.isNotBlank() -> probeUrl(serverInput, autoContinue = true)
                            else -> onSelectInstitution(InstitutionDirectory.defaultPreview(fallbackBrand))
                        }
                    },
                    loading = probing,
                    loadingText = "Connecting…",
                    trailingIcon = Icons.AutoMirrored.Outlined.ArrowForward,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(36.dp),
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
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "KoAkademy",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onBackground,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.bento.coralSurface,
                    contentColor = MaterialTheme.bento.coralContent,
                ) {
                    Text(
                        text = "CONNECT CAMPUS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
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
                            probeUrl(scanned, autoContinue = false)
                        },
                        onInfo = { info ->
                            feedback = info
                            isError = false
                        },
                    )
                },
                onProbeUrl = { probeUrl(it, autoContinue = false) },
                onUsePreview = {
                    val preview = InstitutionDirectory.defaultPreview(fallbackBrand)
                    probedInstitution = preview
                    feedback = null
                    isError = false
                    onPreviewInstitution(preview)
                },
                onUseLocalDev = {
                    serverInput = "http://10.0.2.2:8000"
                    probeUrl("http://10.0.2.2:8000", autoContinue = false)
                },
            )
        }
    }
}
