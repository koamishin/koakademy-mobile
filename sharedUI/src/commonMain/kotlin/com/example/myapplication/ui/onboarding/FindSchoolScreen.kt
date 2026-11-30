package com.example.myapplication.ui.onboarding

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
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.WhiteLabelBrand
import com.example.myapplication.ui.ServerProbeResult
import com.example.myapplication.ui.probeKoAkademyServer
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.HeroOrbits
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.heroGradient
import com.example.myapplication.ui.theme.onHero
import kotlinx.coroutines.launch

/**
 * First-launch server connection screen shown right after onboarding on unlocked Tier 1 builds.
 * Users connect directly via their institution's QR link (`koakademy://connect?server=...`),
 * portal URL, local development host, or the built-in preview campus.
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

    var serverInput by remember { mutableStateOf("") }
    var probing by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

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
                            text = "Connect your\nschool portal.",
                            style = MaterialTheme.typography.displaySmall,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Scan your portal's QR code or enter your school's KoAkademy URL.",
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

                FilledTonalButton(
                    onClick = {
                        serverInput = "http://10.0.2.2:8000"
                        connectAndContinue("http://10.0.2.2:8000")
                    },
                    enabled = !probing,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                ) {
                    Icon(Icons.Outlined.Terminal, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Local Laravel Dev (10.0.2.2:8000)")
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
