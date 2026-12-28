package com.example.myapplication.ui.onboarding

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TonalToggleButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.myapplication.ui.ensureLocalNetworkAccess
import com.example.myapplication.ui.probeKoAkademyServer
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.pressScale
import kotlinx.coroutines.launch
import myapplication.sharedui.generated.resources.Res
import myapplication.sharedui.generated.resources.koakademy_mark
import org.jetbrains.compose.resources.painterResource

/**
 * Pure Material 3 Expressive Portal Access Campus Link stage shared by Beat 3 of
 * [OnboardingScreen] and standalone [FindSchoolScreen]. Built with genuine M3 Expressive
 * [MaterialShapes], [ContainedLoadingIndicator], tonal cards, and Connected [TonalToggleButton]s.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Iconic M3 Expressive QR Portal Access Card
        PortalAccessQrCard(
            probing = probing,
            probedInstitution = probedInstitution,
            onClick = onScanQr,
        )

        // Live-probed campus confirmation tonal banner (whole app palette already morphed!)
        AnimatedVisibility(
            visible = probedInstitution != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            probedInstitution?.let { campus ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = colors.tertiaryContainer,
                    contentColor = colors.onTertiaryContainer,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        InstitutionLogoBadge(
                            institution = campus,
                            size = 40.dp,
                            containerColor = colors.tertiary,
                            contentColor = colors.onTertiary,
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = campus.name,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (campus.isDemo) {
                                    "Preview campus ready"
                                } else {
                                    "${campus.subtitle} · Theme synced"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onTertiaryContainer.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Connected",
                            tint = colors.tertiary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }

        // Clean M3 Expressive rounded tonal domain field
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
            cornerRadius = 18.dp,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Go,
            ),
            keyboardActions = KeyboardActions(onGo = { onProbeUrl(serverInput) }),
        )

        // Pure M3 Expressive Connected Toggle Button Group for instant campus presets
        val previewSelected = probedInstitution?.isDemo == true
        val devSelected = probedInstitution?.serverUrl?.contains("10.0.2.2") == true

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        ) {
            TonalToggleButton(
                checked = previewSelected,
                onCheckedChange = {
                    if (!probing) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUsePreview()
                    }
                },
                enabled = !probing,
                shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                colors = ToggleButtonDefaults.tonalToggleButtonColors(
                    containerColor = colors.surfaceContainerHigh,
                    contentColor = colors.onSurfaceVariant,
                    checkedContainerColor = colors.primaryContainer,
                    checkedContentColor = colors.onPrimaryContainer,
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier.weight(1f).height(48.dp),
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "Preview",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }

            TonalToggleButton(
                checked = devSelected,
                onCheckedChange = {
                    if (!probing) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUseLocalDev()
                    }
                },
                enabled = !probing,
                shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                colors = ToggleButtonDefaults.tonalToggleButtonColors(
                    containerColor = colors.surfaceContainerHigh,
                    contentColor = colors.onSurfaceVariant,
                    checkedContainerColor = colors.secondaryContainer,
                    checkedContentColor = colors.onSecondaryContainer,
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                modifier = Modifier.weight(1f).height(48.dp),
            ) {
                Icon(Icons.Outlined.Terminal, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "10.0.2.2",
                    style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                    maxLines = 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PortalAccessQrCard(
    probing: Boolean,
    probedInstitution: InstitutionBrandConfig?,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = pressScale(interactionSource, pressedScale = 0.98f)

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
        shape = RoundedCornerShape(30.dp),
        color = colors.primaryContainer,
        contentColor = colors.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (probing) {
                ContainedLoadingIndicator(
                    modifier = Modifier.size(68.dp),
                    containerColor = colors.primary,
                    indicatorColor = colors.onPrimary,
                )
            } else {
                Surface(
                    modifier = Modifier.size(68.dp),
                    shape = MaterialShapes.Cookie7Sided.toShape(),
                    color = colors.primary,
                    contentColor = colors.onPrimary,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.QrCodeScanner,
                            contentDescription = null,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = if (probedInstitution != null) "RESCAN QR" else "1-TAP ACCESS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.4.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colors.primary,
                )
                Text(
                    text = "Scan campus QR",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "Links your school crest, theme & portal.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Surface(
                modifier = Modifier.size(36.dp),
                shape = CircleShape,
                color = colors.onPrimaryContainer.copy(alpha = 0.10f),
                contentColor = colors.onPrimaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

/**
 * Standalone Portal Access Campus Link screen built with pure Material 3 Expressive components.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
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
        containerColor = colors.surface,
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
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
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                Spacer(Modifier.width(12.dp))
                Text(
                    text = fallbackBrand.appName,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "PORTAL ACCESS",
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 1.6.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = colors.primary,
                )
                Text(
                    text = "Connect your\ncampus portal.",
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.onSurface,
                )
                Text(
                    text = "Scan your school's QR code or enter its domain to sign in.",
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
