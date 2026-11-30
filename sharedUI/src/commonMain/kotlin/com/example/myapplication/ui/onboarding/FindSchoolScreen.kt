package com.example.myapplication.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.SchoolDirectoryEntry
import com.example.myapplication.server.WhiteLabelBrand
import com.example.myapplication.server.filterSchoolDirectory
import com.example.myapplication.server.parseHexColorToHsl
import com.example.myapplication.ui.InstitutionLogoBadge
import com.example.myapplication.ui.ServerProbeResult
import com.example.myapplication.ui.fetchSchoolDirectory
import com.example.myapplication.ui.probeKoAkademyServer
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.HeroOrbits
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.heroGradient
import com.example.myapplication.ui.theme.onHero
import kotlinx.coroutines.launch

/**
 * First-launch school discovery screen shown right after onboarding on unlocked Tier 1 builds.
 * Lets students or faculty search their school directory by name, paste or scan a `koakademy://connect`
 * link, or continue with the built-in preview campus.
 */
@Composable
fun FindSchoolScreen(
    fallbackBrand: WhiteLabelBrand = WhiteLabelBrand(),
    onPrepareInstitution: suspend (InstitutionBrandConfig) -> InstitutionBrandConfig = { it },
    onSelectInstitution: (InstitutionBrandConfig) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val onHero = colors.onHero()
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val platformActions = rememberPlatformActions()

    var directory by remember { mutableStateOf(BundledSchoolDirectory.entries) }
    var searchQuery by remember { mutableStateOf("") }
    var serverInput by remember { mutableStateOf("") }
    var probing by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        directory = fetchSchoolDirectory()
    }

    val filteredSchools = remember(directory, searchQuery) {
        filterSchoolDirectory(directory, searchQuery)
    }

    fun connectAndContinue(rawUrl: String) {
        if (probing || rawUrl.isBlank()) return
        probing = true
        feedback = null
        scope.launch {
            when (val result = probeKoAkademyServer(rawUrl, fallbackBrand)) {
                is ServerProbeResult.Success -> {
                    val prepared = onPrepareInstitution(result.config)
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    probing = false
                    onSelectInstitution(prepared)
                }

                is ServerProbeResult.Failure -> {
                    probing = false
                    feedback = result.reason
                }
            }
        }
    }

    Scaffold(containerColor = colors.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 40.dp, bottomEnd = 40.dp),
                color = Color.Transparent,
                contentColor = onHero,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.heroGradient()),
                ) {
                    HeroOrbits(modifier = Modifier.matchParentSize(), color = onHero)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 22.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = SquircleShape,
                                color = onHero.copy(alpha = 0.18f),
                                contentColor = onHero,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Outlined.Dns, contentDescription = null)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "KOAKADEMY · CONNECT",
                                style = MaterialTheme.typography.labelLarge,
                                color = onHero.copy(alpha = 0.85f),
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = "Find your\nschool portal.",
                            style = MaterialTheme.typography.displaySmall,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Search the campus directory, scan a portal QR, or enter your school's URL.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = onHero.copy(alpha = 0.86f),
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                OutlinedTextField(
                    value = serverInput,
                    onValueChange = {
                        serverInput = it
                        feedback = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    label = { Text("School URL or koakademy:// link") },
                    placeholder = { Text("https://portal.myschool.edu.ph") },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                platformActions.openQrConnect(
                                    onLinkFound = { scanned ->
                                        serverInput = scanned
                                        connectAndContinue(scanned)
                                    },
                                    onInfo = { info -> feedback = info },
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
                    keyboardActions = KeyboardActions(onGo = { connectAndContinue(serverInput) }),
                )

                if (!feedback.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.secondaryContainer,
                        contentColor = colors.onSecondaryContainer,
                    ) {
                        Text(
                            text = feedback!!,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }

                Button(
                    onClick = { connectAndContinue(serverInput) },
                    enabled = !probing && serverInput.isNotBlank(),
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
                        Text("Connecting to campus…")
                    } else {
                        Text("Connect & continue")
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    label = { Text("Search school directory") },
                    placeholder = { Text("City, school name, or domain…") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filteredSchools.filter { !it.serverUrl.isBlank() }.forEach { entry ->
                        DirectorySchoolRow(
                            entry = entry,
                            onClick = {
                                if (entry.isPreviewPreset) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onSelectInstitution(entry.toInstitutionConfig())
                                } else {
                                    serverInput = entry.serverUrl
                                    connectAndContinue(entry.serverUrl)
                                }
                            },
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectInstitution(InstitutionDirectory.defaultPreview(fallbackBrand))
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                ) {
                    Text("Continue with built-in preview campus")
                }
            }
        }
    }
}

@Composable
private fun DirectorySchoolRow(
    entry: SchoolDirectoryEntry,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val swatchColor = entry.primaryColorHex
        ?.let(::parseHexColorToHsl)
        ?.let { (hue, sat) -> Color.hsl(hue, sat.coerceIn(0.32f, 0.78f), 0.42f) }
        ?: colors.primary

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InstitutionLogoBadge(
                institution = entry.toInstitutionConfig(),
                size = 42.dp,
                containerColor = swatchColor,
                contentColor = Color.White,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${entry.location} · ${entry.serverUrl.removePrefix("https://").removePrefix("http://")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
