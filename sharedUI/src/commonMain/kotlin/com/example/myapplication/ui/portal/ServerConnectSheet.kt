package com.example.myapplication.ui.portal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddHome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoErrorBanner
import com.example.myapplication.ui.components.KoErrorDiagnosticsSheet
import com.example.myapplication.ui.components.KoSwitch
import com.example.myapplication.ui.components.KoTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.WhiteLabelBrand
import com.example.myapplication.server.matchLauncherIconVariant
import com.example.myapplication.server.parseHexColorToHsl
import com.example.myapplication.ui.InstitutionLogoBadge
import com.example.myapplication.ui.KoApiError
import com.example.myapplication.ui.ServerProbeResult
import com.example.myapplication.ui.ensureLocalNetworkAccess
import com.example.myapplication.ui.probeKoAkademyServer
import com.example.myapplication.ui.rememberPlatformActions
import kotlinx.coroutines.launch

/**
 * Tier 1 institution switcher & live KoAkademy server discovery sheet.
 * Lets users connect via self-hosted URL or `koakademy://connect` QR deep link,
 * set a server as default (syncing app theme, Recents title, drawer icon variant, and Glance widget),
 * and optionally pin a custom-named campus icon directly to the Home screen.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ServerConnectSheet(
    currentInstitution: InstitutionBrandConfig,
    defaultInstitution: InstitutionBrandConfig,
    fallbackBrand: WhiteLabelBrand = WhiteLabelBrand(),
    initialServerInput: String = currentInstitution.serverUrl,
    onPrepareInstitution: suspend (InstitutionBrandConfig) -> InstitutionBrandConfig = { it },
    onSelectInstitution: (config: InstitutionBrandConfig, setAsDefault: Boolean, onStatus: (String) -> Unit) -> Unit,
    onPinInstitutionIcon: (config: InstitutionBrandConfig, onStatus: (String) -> Unit) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val platformActions = rememberPlatformActions()

    var urlInput by remember(initialServerInput) { mutableStateOf(initialServerInput) }
    var setAsDefault by remember { mutableStateOf(true) }
    var probing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var probeApiError by remember { mutableStateOf<KoApiError?>(null) }
    var inspectedProbeError by remember { mutableStateOf<KoApiError?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val currentVariant = remember(currentInstitution.primaryColorHex) {
        matchLauncherIconVariant(currentInstitution.primaryColorHex)
    }
    val isCurrentDefault = currentInstitution.serverUrl == defaultInstitution.serverUrl &&
        currentInstitution.name == defaultInstitution.name

    fun applyChosen(chosen: InstitutionBrandConfig, persistAsDefault: Boolean) {
        onSelectInstitution(chosen, persistAsDefault) { feedback ->
            statusMessage = feedback
        }
    }

    fun connectToServer(targetUrl: String) {
        if (probing) return
        probing = true
        errorMessage = null
        probeApiError = null
        statusMessage = null
        scope.launch {
            if (!platformActions.ensureLocalNetworkAccess(targetUrl)) {
                probing = false
                errorMessage = "Local network access is required to connect to $targetUrl. Allow Nearby devices permission in Android Settings and try again."
                return@launch
            }
            when (val result = probeKoAkademyServer(targetUrl, fallbackBrand)) {
                is ServerProbeResult.Success -> {
                    val prepared = onPrepareInstitution(result.config)
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    probing = false
                    applyChosen(prepared, setAsDefault)
                }

                is ServerProbeResult.Failure -> {
                    probing = false
                    errorMessage = result.reason
                    probeApiError = result.error
                }
            }
        }
    }

    KoBottomSheet(
        onDismissRequest = onDismiss,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(icon = Icons.Outlined.Dns, size = 46.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Connect to your school", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Sync school branding or set a default KoAkademy campus server.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                TextButton(onClick = onDismiss) {
                    Text("Done")
                }
            }

            // Active server identity + quick "Set as default" / "Pin to Home" actions
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = colors.primaryContainer.copy(alpha = 0.72f),
                contentColor = colors.onPrimaryContainer,
                border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.28f)),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InstitutionLogoBadge(
                            institution = currentInstitution,
                            size = 44.dp,
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentInstitution.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = currentInstitution.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StatusPill(
                            text = if (isCurrentDefault) "Default campus" else "Session preview",
                            tone = if (isCurrentDefault) StatusTone.Success else StatusTone.Warning,
                        )
                        StatusPill(
                            text = "${currentVariant.label} drawer icon",
                            tone = StatusTone.Primary,
                        )
                        if (!currentInstitution.iconUrl.isNullOrBlank()) {
                            StatusPill(
                                text = "Server logo synced",
                                tone = StatusTone.Success,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (!isCurrentDefault) {
                            KoButton(
                                text = "Set default",
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    applyChosen(currentInstitution, true)
                                },
                                variant = KoButtonVariant.Tonal,
                                size = KoButtonSize.Small,
                                leadingIcon = Icons.Outlined.PushPin,
                            )
                        }
                        KoButton(
                            text = "Pin \"${currentInstitution.name}\"",
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onPinInstitutionIcon(currentInstitution) { msg ->
                                    statusMessage = msg
                                }
                            },
                            variant = KoButtonVariant.Tonal,
                            size = KoButtonSize.Small,
                            leadingIcon = Icons.Outlined.AddHome,
                            modifier = if (isCurrentDefault) Modifier.fillMaxWidth() else Modifier.weight(1f),
                        )
                    }

                    Text(
                        text = "Tip: Setting a default updates Recents, widget headers, and the drawer icon tint. Pin creates a Home screen icon with \"${currentInstitution.name}\" as its label.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                    )
                }
            }

            if (!statusMessage.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                ) {
                    Text(
                        text = statusMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }

            KoTextField(
                value = urlInput,
                onValueChange = {
                    urlInput = it
                    errorMessage = null
                    probeApiError = null
                },
                label = "KoAkademy server URL",
                placeholder = "https://portal.myschool.edu.ph",
                leading = {
                    IconButton(
                        onClick = {
                            platformActions.openQrConnect(
                                onLinkFound = { scanned ->
                                    urlInput = scanned
                                    connectToServer(scanned)
                                },
                                onInfo = { msg -> statusMessage = msg },
                            )
                        },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            Icons.Outlined.QrCodeScanner,
                            contentDescription = "Scan or paste QR link",
                            modifier = Modifier.size(20.dp),
                        )
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Go,
                ),
                keyboardActions = KeyboardActions(onGo = { connectToServer(urlInput) }),
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.surfaceContainer,
                onClick = { setAsDefault = !setAsDefault },
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Set as default & update app icon",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "Saves this campus across launches and updates the app icon & Recents title.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    KoSwitch(
                        checked = setAsDefault,
                        onCheckedChange = { setAsDefault = it },
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                KoErrorBanner(
                    message = errorMessage!!,
                    apiError = probeApiError,
                    onInspectDetails = probeApiError?.let { err -> { inspectedProbeError = err } },
                    onRetry = { connectToServer(urlInput) },
                )
            }

            KoButton(
                text = if (setAsDefault) "Connect & set as default" else "Connect for this session",
                onClick = { connectToServer(urlInput) },
                enabled = urlInput.isNotBlank(),
                loading = probing,
                loadingText = "Checking server…",
                size = KoButtonSize.Medium,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = "ACTIVE CAPABILITIES (${currentInstitution.capabilities.size})",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                currentInstitution.capabilities.sorted().forEach { cap ->
                    StatusPill(text = cap, tone = StatusTone.Neutral)
                }
            }

            Text(
                text = "CAMPUS PRESETS & LOCAL DEV",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                InstitutionDirectory.sampleInstitutions.forEach { preset ->
                    val selected = currentInstitution.serverUrl == preset.serverUrl &&
                        currentInstitution.name == preset.name
                    val isPresetDefault = defaultInstitution.serverUrl == preset.serverUrl &&
                        defaultInstitution.name == preset.name
                    val iconVariant = matchLauncherIconVariant(preset.primaryColorHex)
                    val swatchColor = preset.primaryColorHex
                        ?.let(::parseHexColorToHsl)
                        ?.let { (hue, sat) -> Color.hsl(hue, sat.coerceIn(0.32f, 0.78f), 0.42f) }
                        ?: colors.primary

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) colors.primaryContainer else colors.surfaceContainer,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) colors.primary else colors.outlineVariant.copy(alpha = 0.45f),
                        ),
                        onClick = {
                            if (preset.serverUrl == "http://10.0.2.2:8000") {
                                urlInput = preset.serverUrl
                                connectToServer(preset.serverUrl)
                            } else {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                applyChosen(preset, setAsDefault)
                            }
                        },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            InstitutionLogoBadge(
                                institution = preset,
                                size = 42.dp,
                                containerColor = swatchColor,
                                contentColor = Color.White,
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${preset.subtitle} · ${iconVariant.label} icon",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (isPresetDefault) {
                                StatusPill(text = "Default", tone = StatusTone.Success)
                                Spacer(Modifier.width(6.dp))
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = "Active",
                                    tint = colors.primary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    inspectedProbeError?.let { err ->
        KoErrorDiagnosticsSheet(
            error = err,
            onDismiss = { inspectedProbeError = null },
            onRetry = { connectToServer(urlInput) },
        )
    }
}
