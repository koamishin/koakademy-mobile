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
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.myapplication.server.BundledSchoolDirectory
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.WhiteLabelBrand
import com.example.myapplication.server.filterSchoolDirectory
import com.example.myapplication.server.matchLauncherIconVariant
import com.example.myapplication.server.parseHexColorToHsl
import com.example.myapplication.ui.InstitutionLogoBadge
import com.example.myapplication.ui.ServerProbeResult
import com.example.myapplication.ui.fetchSchoolDirectory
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
    var directoryQuery by remember { mutableStateOf("") }
    var directoryEntries by remember { mutableStateOf(BundledSchoolDirectory.entries) }
    var setAsDefault by remember { mutableStateOf(true) }
    var probing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        directoryEntries = fetchSchoolDirectory()
    }
    val visibleEntries = remember(directoryEntries, directoryQuery) {
        filterSchoolDirectory(directoryEntries, directoryQuery)
    }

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
        statusMessage = null
        scope.launch {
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
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainerLow,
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
                            FilledTonalButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    applyChosen(currentInstitution, true)
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            ) {
                                Icon(Icons.Outlined.PushPin, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Set as default", maxLines = 1)
                            }
                        }
                        FilledTonalButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onPinInstitutionIcon(currentInstitution) { msg ->
                                    statusMessage = msg
                                }
                            },
                            modifier = if (isCurrentDefault) Modifier.fillMaxWidth() else Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Icon(Icons.Outlined.AddHome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Pin \"${currentInstitution.name}\" to Home",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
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

            OutlinedTextField(
                value = urlInput,
                onValueChange = {
                    urlInput = it
                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                label = { Text("KoAkademy server URL") },
                placeholder = { Text("https://portal.myschool.edu.ph") },
                leadingIcon = {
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
                    ) {
                        Icon(Icons.Outlined.QrCodeScanner, contentDescription = "Scan or paste QR link")
                    }
                },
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
                    Switch(
                        checked = setAsDefault,
                        onCheckedChange = { setAsDefault = it },
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.errorContainer,
                    contentColor = colors.onErrorContainer,
                ) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }

            Button(
                onClick = { connectToServer(urlInput) },
                enabled = !probing && urlInput.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = CircleShape,
            ) {
                if (probing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = colors.onPrimary,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Checking server…")
                } else {
                    Text(if (setAsDefault) "Connect & set as default" else "Connect for this session")
                }
            }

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
                text = "SCHOOL DIRECTORY & PRESETS",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
            OutlinedTextField(
                value = directoryQuery,
                onValueChange = { directoryQuery = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                label = { Text("Search school by name") },
                placeholder = { Text("Baguio, St. Jude, Northbridge…") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                visibleEntries.forEach { entry ->
                    val preset = entry.toInstitutionConfig()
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
                            if (!entry.isPreviewPreset && preset.serverUrl.isNotBlank()) {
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
                                    text = "${entry.location} · ${iconVariant.label} icon",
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
}
