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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.probeKoAkademyServer
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.AuroraMeshBackdrop
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.glassBorder
import com.example.myapplication.ui.theme.isDarkSurface
import com.example.myapplication.ui.theme.pressScale
import kotlinx.coroutines.launch
import myapplication.sharedui.generated.resources.Res
import myapplication.sharedui.generated.resources.koakademy_mark
import org.jetbrains.compose.resources.painterResource

/**
 * Obsidian Aurora & Architectural Glass Campus Link stage shared by Beat 3 of [OnboardingScreen]
 * and standalone [FindSchoolScreen]. Features a Luminous Glass Optical QR Aperture, recessed
 * smoked-glass [KoTextField], and hairline architectural quick-select glass pills.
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
    val dark = colors.isDarkSurface()
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Hero Luminous Glass Optical QR Aperture
        OpticalQrApertureCard(
            probing = probing,
            probedInstitution = probedInstitution,
            onClick = onScanQr,
        )

        // Live-probed campus confirmation glass card
        AnimatedVisibility(
            visible = probedInstitution != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            probedInstitution?.let { campus ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = if (dark) colors.surfaceContainerLow.copy(alpha = 0.84f) else colors.surfaceContainerLowest.copy(alpha = 0.94f),
                    border = colors.glassBorder(tint = colors.tertiary),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        colors.tertiary.copy(alpha = if (dark) 0.14f else 0.08f),
                                        Color.Transparent,
                                    ),
                                ),
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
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
                                color = colors.onSurface,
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
                                color = colors.tertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Connected",
                            tint = colors.tertiary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Recessed smoked-glass domain input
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

        // Sleek Hairline Smoked-Glass Quick-Pick Pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            val previewSelected = probedInstitution?.isDemo == true
            val devSelected = probedInstitution?.serverUrl?.contains("10.0.2.2") == true

            val previewInteraction = remember { MutableInteractionSource() }
            val previewScale = pressScale(previewInteraction, pressedScale = 0.975f)
            Surface(
                onClick = {
                    if (!probing) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUsePreview()
                    }
                },
                enabled = !probing,
                interactionSource = previewInteraction,
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = previewScale
                        scaleY = previewScale
                    },
                shape = RoundedCornerShape(18.dp),
                color = if (previewSelected) {
                    colors.primary.copy(alpha = if (dark) 0.16f else 0.10f)
                } else {
                    if (dark) colors.surfaceContainerLow.copy(alpha = 0.78f) else colors.surfaceContainerLowest.copy(alpha = 0.90f)
                },
                contentColor = colors.onSurface,
                border = colors.glassBorder(tint = if (previewSelected) colors.primary else null),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = SquircleShape,
                        color = colors.primary.copy(alpha = if (dark) 0.16f else 0.12f),
                        contentColor = colors.primary,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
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
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            val devInteraction = remember { MutableInteractionSource() }
            val devScale = pressScale(devInteraction, pressedScale = 0.975f)
            Surface(
                onClick = {
                    if (!probing) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUseLocalDev()
                    }
                },
                enabled = !probing,
                interactionSource = devInteraction,
                modifier = Modifier
                    .weight(1f)
                    .graphicsLayer {
                        scaleX = devScale
                        scaleY = devScale
                    },
                shape = RoundedCornerShape(18.dp),
                color = if (devSelected) {
                    colors.secondary.copy(alpha = if (dark) 0.16f else 0.10f)
                } else {
                    if (dark) colors.surfaceContainerLow.copy(alpha = 0.78f) else colors.surfaceContainerLowest.copy(alpha = 0.90f)
                },
                contentColor = colors.onSurface,
                border = colors.glassBorder(tint = if (devSelected) colors.secondary else null),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = SquircleShape,
                        color = colors.secondary.copy(alpha = if (dark) 0.16f else 0.12f),
                        contentColor = colors.secondary,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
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
                            color = colors.onSurfaceVariant,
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
private fun OpticalQrApertureCard(
    probing: Boolean,
    probedInstitution: InstitutionBrandConfig?,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.isDarkSurface()
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = pressScale(interactionSource, pressedScale = 0.98f)

    val transition = rememberInfiniteTransition(label = "opticalQrSweep")
    val scanLineY by transition.animateFloat(
        initialValue = 0.16f,
        targetValue = 0.84f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "opticalQrScanLine",
    )

    Surface(
        onClick = {
            if (!probing) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
        },
        enabled = !probing,
        interactionSource = interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(26.dp),
        color = if (dark) colors.surfaceContainerLow.copy(alpha = 0.78f) else colors.surfaceContainerLowest.copy(alpha = 0.92f),
        border = colors.glassBorder(tint = colors.primary),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            colors.primary.copy(alpha = if (dark) 0.16f else 0.08f),
                            colors.secondary.copy(alpha = if (dark) 0.10f else 0.05f),
                            Color.Transparent,
                        ),
                    ),
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Precision Optical Reticle Lens with Luminous Cyan Laser Beam
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (dark) colors.background.copy(alpha = 0.72f) else colors.primary.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                        val bracketLen = size.minDimension * 0.28f
                        val bracketStroke = Stroke(
                            width = 2.2.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        )
                        val bracketColor = colors.primary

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

                        // Luminous scan beam + subtle halo
                        val beamY = size.height * scanLineY
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, colors.primary.copy(alpha = 0.45f), Color.Transparent),
                            ),
                            start = Offset(2.dp.toPx(), beamY),
                            end = Offset(size.width - 2.dp.toPx(), beamY),
                            strokeWidth = 6.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            brush = Brush.horizontalGradient(
                                colors = listOf(Color.Transparent, colors.primary, Color.Transparent),
                            ),
                            start = Offset(4.dp.toPx(), beamY),
                            end = Offset(size.width - 4.dp.toPx(), beamY),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }

                    Surface(
                        modifier = Modifier.size(38.dp),
                        shape = SquircleShape,
                        color = colors.primary.copy(alpha = if (dark) 0.18f else 0.14f),
                        contentColor = colors.primary,
                        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.32f)),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.QrCodeScanner,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = if (probedInstitution != null) "RESCAN QR" else "OPTICAL LINK",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.4.sp,
                        ),
                        color = colors.primary,
                    )
                    Text(
                        text = "Scan Campus QR",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface,
                    )
                    Text(
                        text = "Auto-tunes your school's crest, theme palette & portal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Standalone Campus Link screen in the Obsidian Aurora & Architectural Glass design language.
 */
@Composable
fun FindSchoolScreen(
    fallbackBrand: WhiteLabelBrand = WhiteLabelBrand(),
    onPrepareInstitution: suspend (InstitutionBrandConfig) -> InstitutionBrandConfig = { it },
    onPreviewInstitution: (InstitutionBrandConfig) -> Unit = {},
    onSelectInstitution: (InstitutionBrandConfig) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.isDarkSurface()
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        AuroraMeshBackdrop(
            modifier = Modifier.fillMaxSize(),
            primaryGlow = colors.primary,
            secondaryGlow = colors.secondary,
            intensity = if (dark) 0.95f else 0.65f,
        )

        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 22.dp, vertical = 18.dp),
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
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = fallbackBrand.appName,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onBackground,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "CONNECT CAMPUS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.8.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.primary,
                    )
                    Text(
                        text = "Link your school\nin one scan.",
                        style = MaterialTheme.typography.displaySmall,
                        color = colors.onBackground,
                    )
                    Text(
                        text = "Scan your school's KoAkademy QR code or type its server domain to sign in.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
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

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}
