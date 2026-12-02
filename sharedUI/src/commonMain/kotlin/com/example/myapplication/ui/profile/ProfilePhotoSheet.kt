package com.example.myapplication.ui.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.avatarLabel
import com.example.myapplication.ui.KoApiError
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoPickedImagePreview
import com.example.myapplication.ui.KoRemotePhoto
import com.example.myapplication.ui.PickedMediaFile
import com.example.myapplication.ui.UserProfileSnapshot
import com.example.myapplication.ui.components.BentoTone
import com.example.myapplication.ui.components.KoBentoTile
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoErrorBanner
import com.example.myapplication.ui.components.KoErrorDiagnosticsSheet
import com.example.myapplication.ui.portal.IconBadge
import com.example.myapplication.ui.rememberMediaPicker
import com.example.myapplication.ui.removeUserAvatar
import com.example.myapplication.ui.theme.HeroOrbits
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.uploadUserAvatar
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun expressiveAvatarShapeFor(role: PortalRole): Shape = when (role) {
    PortalRole.Student -> MaterialShapes.Cookie9Sided.toShape()
    PortalRole.Faculty -> MaterialShapes.Clover4Leaf.toShape()
    PortalRole.Admin -> MaterialShapes.SoftBurst.toShape()
}

/**
 * Pure Material 3 Expressive Profile Photo Studio bottom sheet:
 * - Sculptural organic portrait preview (`Cookie9Sided` / `Clover4Leaf` / `SoftBurst`)
 * - Live crossfade between initials, remote avatar, and staged camera/gallery pick
 * - Expressive side-by-side Bento tiles for Photo Library and Camera capture
 * - Wavy progress indicator, morphing primary CTA, and guarded photo removal
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ProfilePhotoSheet(
    account: PortalAccount,
    profile: UserProfileSnapshot,
    localDemoAvatarBytes: ByteArray?,
    isLive: Boolean,
    serverUrl: String,
    bearerToken: String?,
    onAvatarSaved: (updatedProfile: UserProfileSnapshot, localBytes: ByteArray?, message: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val mediaPicker = rememberMediaPicker()
    val avatarShape = expressiveAvatarShapeFor(account.role)
    val displayName = profile.name.ifBlank { account.name ?: "Institutional account" }
    val initials = account.copy(name = displayName).avatarLabel()

    var stagedFile by remember { mutableStateOf<PickedMediaFile?>(null) }
    var busy by remember { mutableStateOf(false) }
    var busyLabel by remember { mutableStateOf("Uploading photo…") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var errorDetails by remember { mutableStateOf<KoApiError?>(null) }
    var inspectedError by remember { mutableStateOf<KoApiError?>(null) }
    var confirmRemove by remember { mutableStateOf(false) }

    val hasExistingPhoto = !profile.avatarUrl.isNullOrBlank() || localDemoAvatarBytes != null
    val stageScale by animateFloatAsState(
        targetValue = if (stagedFile != null) 1.03f else 1f,
        animationSpec = KoMotion.spatial,
        label = "avatarStageScale",
    )

    KoBottomSheet(
        onDismissRequest = { if (!busy) onDismiss() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Profile photo",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                    )
                    Text(
                        text = "Shown across your portal header, profile, and digital campus ID.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = { if (!busy) onDismiss() },
                    enabled = !busy,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Close",
                    )
                }
            }

            // Sculptural M3 Expressive Portrait Preview Stage
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = colors.surfaceContainerLow,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp, horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    HeroOrbits(
                        modifier = Modifier.matchParentSize(),
                        color = colors.primary,
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(164.dp)
                                .graphicsLayer {
                                    scaleX = stageScale
                                    scaleY = stageScale
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                modifier = Modifier.size(162.dp),
                                shape = avatarShape,
                                color = colors.primaryContainer.copy(alpha = 0.36f),
                            ) {}

                            Surface(
                                modifier = Modifier.size(144.dp),
                                shape = avatarShape,
                                color = colors.primaryContainer,
                                contentColor = colors.onPrimaryContainer,
                            ) {
                                val previewKey = when {
                                    stagedFile != null -> "staged:${stagedFile?.fileName}:${stagedFile?.bytes?.size}"
                                    localDemoAvatarBytes != null -> "demo:${localDemoAvatarBytes.size}"
                                    !profile.avatarUrl.isNullOrBlank() -> "remote:${profile.avatarUrl}"
                                    else -> "initials:$initials"
                                }
                                AnimatedContent(
                                    targetState = previewKey,
                                    transitionSpec = {
                                        (fadeIn() + scaleIn(initialScale = 0.92f)) togetherWith
                                            (fadeOut() + scaleOut(targetScale = 0.95f))
                                    },
                                    label = "profilePhotoPreview",
                                ) { _ ->
                                    when {
                                        stagedFile != null -> {
                                            KoPickedImagePreview(
                                                bytes = stagedFile!!.bytes,
                                                contentDescription = "Selected profile photo preview",
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }

                                        localDemoAvatarBytes != null -> {
                                            KoPickedImagePreview(
                                                bytes = localDemoAvatarBytes,
                                                contentDescription = "Current profile photo",
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }

                                        !profile.avatarUrl.isNullOrBlank() -> {
                                            KoRemotePhoto(
                                                url = profile.avatarUrl,
                                                contentDescription = "$displayName profile photo",
                                                modifier = Modifier.fillMaxSize(),
                                                fallback = {
                                                    Text(
                                                        text = initials,
                                                        style = MaterialTheme.typography.displaySmall,
                                                        fontWeight = FontWeight.Bold,
                                                    )
                                                },
                                            )
                                        }

                                        else -> {
                                            Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Text(
                                                    text = initials,
                                                    style = MaterialTheme.typography.displaySmall,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (stagedFile != null) {
                                Surface(
                                    modifier = Modifier.align(Alignment.TopEnd),
                                    shape = CircleShape,
                                    color = colors.tertiary,
                                    contentColor = colors.onTertiary,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            text = "Preview",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }

                        Text(
                            text = when {
                                stagedFile != null -> "Ready to update your portrait"
                                hasExistingPhoto -> "Tap below to choose a fresh photo"
                                else -> "Add a clear headshot (JPG, PNG, or WebP · max 5 MB)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = busy,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                LinearWavyProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = colors.primary,
                    trackColor = colors.surfaceContainerHighest,
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                KoErrorBanner(
                    message = errorMessage!!,
                    apiError = errorDetails,
                    onInspectDetails = errorDetails?.let { err -> { inspectedError = err } },
                )
            }

            // Expressive Dual Source Tiles: Photo Library & Camera
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                KoBentoTile(
                    tone = BentoTone.Cobalt,
                    shape = RoundedCornerShape(24.dp),
                    onClick = if (busy) null else {
                        {
                            errorMessage = null
                            errorDetails = null
                            confirmRemove = false
                            mediaPicker.pickPhotoFromGallery(
                                onResult = { picked -> if (picked != null) stagedFile = picked },
                                onError = { msg -> errorMessage = msg },
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        IconBadge(
                            icon = Icons.Outlined.PhotoLibrary,
                            size = 40.dp,
                            containerColor = colors.primary.copy(alpha = 0.14f),
                            contentColor = colors.primary,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Photo library",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onPrimaryContainer,
                            )
                            Text(
                                text = "Pick from gallery",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                            )
                        }
                    }
                }

                KoBentoTile(
                    tone = BentoTone.Mint,
                    shape = RoundedCornerShape(24.dp),
                    onClick = if (busy) null else {
                        {
                            errorMessage = null
                            errorDetails = null
                            confirmRemove = false
                            mediaPicker.capturePhotoWithCamera(
                                onResult = { picked -> if (picked != null) stagedFile = picked },
                                onError = { msg -> errorMessage = msg },
                            )
                        }
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        IconBadge(
                            icon = Icons.Outlined.PhotoCamera,
                            size = 40.dp,
                            containerColor = colors.tertiary.copy(alpha = 0.14f),
                            contentColor = colors.tertiary,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Take photo",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onTertiaryContainer,
                            )
                            Text(
                                text = "Use device camera",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onTertiaryContainer.copy(alpha = 0.78f),
                            )
                        }
                    }
                }
            }

            // Staged File Chip
            AnimatedVisibility(
                visible = stagedFile != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                stagedFile?.let { file ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = colors.surfaceContainerHigh,
                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = file.fileName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${file.formattedSize} · Ready to upload",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            IconButton(
                                onClick = { if (!busy) stagedFile = null },
                                enabled = !busy,
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Clear selected photo",
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Primary Morphing Save CTA
            AnimatedVisibility(
                visible = stagedFile != null,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                KoButton(
                    text = "Save profile photo",
                    onClick = {
                        val file = stagedFile ?: return@KoButton
                        errorMessage = null
                        errorDetails = null
                        if (!isLive || bearerToken.isNullOrBlank()) {
                            onAvatarSaved(
                                profile,
                                file.bytes,
                                "Profile photo updated (Preview Mode).",
                            )
                            onDismiss()
                            return@KoButton
                        }
                        busy = true
                        busyLabel = "Uploading photo…"
                        scope.launch {
                            when (val res = uploadUserAvatar(serverUrl, bearerToken, file)) {
                                is KoApiResult.Success -> {
                                    busy = false
                                    onAvatarSaved(res.value, null, "Profile photo updated.")
                                    onDismiss()
                                }

                                is KoApiResult.Failure -> {
                                    busy = false
                                    errorMessage = res.message
                                    errorDetails = res.error
                                }
                            }
                        }
                    },
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Large,
                    leadingIcon = Icons.Outlined.Upload,
                    loading = busy,
                    loadingText = busyLabel,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Guarded Remove Current Photo Action
            if (hasExistingPhoto) {
                if (!confirmRemove) {
                    KoButton(
                        text = "Remove current photo",
                        onClick = { confirmRemove = true },
                        variant = KoButtonVariant.Subtle,
                        size = KoButtonSize.Medium,
                        leadingIcon = Icons.Outlined.DeleteOutline,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = colors.errorContainer.copy(alpha = 0.65f),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Remove your profile photo and return to monogram initials?",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onErrorContainer,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                KoButton(
                                    text = "Cancel",
                                    onClick = { confirmRemove = false },
                                    variant = KoButtonVariant.Subtle,
                                    size = KoButtonSize.Small,
                                    enabled = !busy,
                                    modifier = Modifier.weight(1f),
                                )
                                KoButton(
                                    text = "Remove",
                                    onClick = {
                                        errorMessage = null
                                        errorDetails = null
                                        if (!isLive || bearerToken.isNullOrBlank()) {
                                            onAvatarSaved(
                                                profile.copy(avatarUrl = null),
                                                null,
                                                "Profile photo removed (Preview Mode).",
                                            )
                                            onDismiss()
                                            return@KoButton
                                        }
                                        busy = true
                                        busyLabel = "Removing photo…"
                                        scope.launch {
                                            when (val res = removeUserAvatar(serverUrl, bearerToken)) {
                                                is KoApiResult.Success -> {
                                                    busy = false
                                                    onAvatarSaved(res.value, null, "Profile photo removed.")
                                                    onDismiss()
                                                }

                                                is KoApiResult.Failure -> {
                                                    busy = false
                                                    confirmRemove = false
                                                    errorMessage = res.message
                                                    errorDetails = res.error
                                                }
                                            }
                                        }
                                    },
                                    variant = KoButtonVariant.Danger,
                                    size = KoButtonSize.Small,
                                    loading = busy,
                                    loadingText = "Removing…",
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    inspectedError?.let { err ->
        KoErrorDiagnosticsSheet(
            error = err,
            onDismiss = { inspectedError = null },
        )
    }
}
