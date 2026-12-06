package com.example.myapplication.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.TonalToggleButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.InstitutionLogoBadge
import com.example.myapplication.ui.KoPickedImagePreview
import com.example.myapplication.ui.KoRemotePhoto
import com.example.myapplication.ui.PortalSyncState
import com.example.myapplication.ui.hasSyncFailure
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.theme.bento
import com.example.myapplication.ui.theme.glassBorder
import com.example.myapplication.ui.theme.glassRimBrush
import com.example.myapplication.ui.theme.heroGradient
import com.example.myapplication.ui.theme.isDarkSurface
import com.example.myapplication.ui.theme.onHero
import com.example.myapplication.ui.theme.pressScale
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.Brush
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ─────────────────────────────────────────────────────────────────────────────
// KoBentoTile — Pure Material 3 Expressive tonal container surface
// ─────────────────────────────────────────────────────────────────────────────

enum class BentoTone { Canvas, Cobalt, Mint, Coral, Butter, Lavender, Hero }

@Composable
fun KoBentoTile(
    modifier: Modifier = Modifier,
    tone: BentoTone = BentoTone.Canvas,
    shape: Shape = RoundedCornerShape(24.dp),
    ledgeDepth: Dp = 0.dp,
    showDotTexture: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = if (onClick != null) pressScale(interactionSource, pressedScale = 0.98f) else 1f

    val (surfaceColor, contentColor) = when (tone) {
        BentoTone.Canvas -> colors.surfaceContainerLow to colors.onSurface
        BentoTone.Cobalt -> colors.primaryContainer to colors.onPrimaryContainer
        BentoTone.Mint -> colors.tertiaryContainer to colors.onTertiaryContainer
        BentoTone.Coral -> colors.secondaryContainer to colors.onSecondaryContainer
        BentoTone.Butter -> colors.surfaceContainerHigh to colors.onSurface
        BentoTone.Lavender -> colors.secondaryContainer to colors.onSecondaryContainer
        BentoTone.Hero -> colors.primary to colors.onPrimary
    }

    val panelModifier = modifier.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }

    val faceBody: @Composable () -> Unit = {
        Box(content = content)
    }

    if (onClick != null) {
        Surface(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
            interactionSource = interactionSource,
            modifier = panelModifier,
            shape = shape,
            color = surfaceColor,
            contentColor = contentColor,
            content = faceBody,
        )
    } else {
        Surface(
            modifier = panelModifier,
            shape = shape,
            color = surfaceColor,
            contentColor = contentColor,
            content = faceBody,
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// KoButton — Pure Material 3 Expressive morphing Button with M3 LoadingIndicator
// ─────────────────────────────────────────────────────────────────────────────

enum class KoButtonVariant { Primary, Tonal, Subtle, Danger }

enum class KoButtonSize(
    val height: Dp,
    val horizontalPadding: Dp,
    val restCorner: Dp,
    val iconSize: Dp,
) {
    Large(height = 56.dp, horizontalPadding = 24.dp, restCorner = 28.dp, iconSize = 20.dp),
    Medium(height = 48.dp, horizontalPadding = 20.dp, restCorner = 24.dp, iconSize = 18.dp),
    Small(height = 40.dp, horizontalPadding = 16.dp, restCorner = 20.dp, iconSize = 16.dp),
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun KoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: KoButtonVariant = KoButtonVariant.Primary,
    size: KoButtonSize = KoButtonSize.Large,
    enabled: Boolean = true,
    loading: Boolean = false,
    loadingText: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    hapticOnClick: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val effectiveEnabled = enabled && !loading
    val shapes = ButtonDefaults.shapesFor(size.height)
    val contentPadding = PaddingValues(horizontal = size.horizontalPadding, vertical = 10.dp)
    val textStyle = when (size) {
        KoButtonSize.Large -> MaterialTheme.typography.titleSmall
        KoButtonSize.Medium -> MaterialTheme.typography.labelLarge
        KoButtonSize.Small -> MaterialTheme.typography.labelMedium
    }

    val idleAlpha by animateFloatAsState(
        targetValue = if (loading) 0f else 1f,
        animationSpec = KoMotion.fast,
        label = "koButtonIdleAlpha",
    )
    val loadingAlpha by animateFloatAsState(
        targetValue = if (loading) 1f else 0f,
        animationSpec = KoMotion.fast,
        label = "koButtonLoadAlpha",
    )

    val handleClick = {
        if (hapticOnClick) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onClick()
    }

    val buttonContent: @Composable RowScope.() -> Unit = {
        Box(contentAlignment = Alignment.Center) {
            Row(
                modifier = Modifier.graphicsLayer { alpha = idleAlpha },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(size.iconSize),
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = textStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (trailingIcon != null) {
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        modifier = Modifier.size(size.iconSize),
                    )
                }
            }

            if (loadingAlpha > 0.01f) {
                Row(
                    modifier = Modifier.graphicsLayer { alpha = loadingAlpha },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    LoadingIndicator(
                        modifier = Modifier.size(size.iconSize + 4.dp),
                        color = LocalContentColor.current,
                    )
                    if (!loadingText.isNullOrBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = loadingText,
                            style = textStyle,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }

    val sizedModifier = modifier.defaultMinSize(minHeight = size.height)

    when (variant) {
        KoButtonVariant.Primary -> Button(
            onClick = handleClick,
            shapes = shapes,
            modifier = sizedModifier,
            enabled = effectiveEnabled,
            contentPadding = contentPadding,
            content = buttonContent,
        )
        KoButtonVariant.Tonal -> FilledTonalButton(
            onClick = handleClick,
            shapes = shapes,
            modifier = sizedModifier,
            enabled = effectiveEnabled,
            contentPadding = contentPadding,
            content = buttonContent,
        )
        KoButtonVariant.Subtle -> OutlinedButton(
            onClick = handleClick,
            shapes = shapes,
            modifier = sizedModifier,
            enabled = effectiveEnabled,
            border = BorderStroke(1.dp, colors.outlineVariant),
            contentPadding = contentPadding,
            content = buttonContent,
        )
        KoButtonVariant.Danger -> FilledTonalButton(
            onClick = handleClick,
            shapes = shapes,
            modifier = sizedModifier,
            enabled = effectiveEnabled,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = colors.errorContainer,
                contentColor = colors.onErrorContainer,
            ),
            contentPadding = contentPadding,
            content = buttonContent,
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// KoTextField — Concentric filled input with static micro-eyebrow, focus ring & 8% halo
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun KoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    labelTrailing: (@Composable () -> Unit)? = null,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    cornerRadius: Dp = 14.dp,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    tabularFigures: Boolean = false,
    focusRequester: FocusRequester? = null,
) {
    val colors = MaterialTheme.colorScheme
    var isFocused by remember { mutableStateOf(false) }

    val haloColor by animateColorAsState(
        targetValue = Color.Transparent,
        animationSpec = KoMotion.color,
        label = "koFieldHalo",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> colors.error
            isFocused -> colors.primary
            else -> Color.Transparent
        },
        animationSpec = KoMotion.color,
        label = "koFieldBorder",
    )
    val borderWidth by animateDpAsState(
        targetValue = if (isFocused || isError) 1.75.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 600f),
        label = "koFieldBorderWidth",
    )
    val fillColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.surfaceContainer.copy(alpha = 0.6f)
            isError -> lerp(colors.surfaceContainerHigh, colors.errorContainer, 0.35f)
            isFocused -> colors.surfaceContainerHighest
            else -> colors.surfaceContainerHigh
        },
        animationSpec = KoMotion.color,
        label = "koFieldFill",
    )
    val labelColor by animateColorAsState(
        targetValue = when {
            isError -> colors.error
            isFocused -> colors.primary
            else -> colors.onSurfaceVariant
        },
        animationSpec = KoMotion.color,
        label = "koFieldLabel",
    )
    val leadingTint by animateColorAsState(
        targetValue = when {
            isError -> colors.error
            isFocused -> colors.primary
            else -> colors.onSurfaceVariant
        },
        animationSpec = KoMotion.color,
        label = "koFieldLeading",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        if (label != null || labelTrailing != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (label != null) {
                    Text(
                        text = label.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 1.1.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = labelColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                if (labelTrailing != null) {
                    labelTrailing()
                }
            }
            Spacer(Modifier.height(5.dp))
        }

        val innerShape = RoundedCornerShape(cornerRadius)
        val haloShape = RoundedCornerShape(cornerRadius + 3.dp)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(haloShape)
                .background(haloColor)
                .padding(3.dp),
        ) {
            val baseTextStyle = MaterialTheme.typography.bodyLarge.copy(
                color = if (enabled) colors.onSurface else colors.onSurface.copy(alpha = 0.48f),
                fontFeatureSettings = if (tabularFigures) "tnum" else null,
            )

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                readOnly = readOnly,
                singleLine = singleLine,
                minLines = minLines,
                maxLines = maxLines,
                textStyle = baseTextStyle,
                cursorBrush = SolidColor(if (isError) colors.error else colors.primary),
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                    .onFocusChanged { isFocused = it.isFocused },
                decorationBox = { innerTextField ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(innerShape)
                            .background(fillColor)
                            .border(borderWidth, borderColor, innerShape)
                            .padding(
                                start = if (leading != null) 8.dp else 14.dp,
                                end = if (trailing != null) 8.dp else 14.dp,
                                top = if (singleLine) 10.dp else 13.dp,
                                bottom = if (singleLine) 10.dp else 13.dp,
                            ),
                        verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                    ) {
                        if (leading != null) {
                            CompositionLocalProvider(LocalContentColor provides leadingTint) {
                                leading()
                            }
                            Spacer(Modifier.width(10.dp))
                        } else if (leadingIcon != null) {
                            Icon(
                                imageVector = leadingIcon,
                                contentDescription = null,
                                tint = leadingTint,
                                modifier = Modifier
                                    .padding(top = if (singleLine) 0.dp else 2.dp)
                                    .size(20.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                        }

                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (value.isEmpty() && placeholder.isNotEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.onSurfaceVariant.copy(alpha = 0.60f),
                                    maxLines = if (singleLine) 1 else maxLines,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            innerTextField()
                        }

                        if (trailing != null) {
                            Spacer(Modifier.width(6.dp))
                            CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) {
                                trailing()
                            }
                        }
                    }
                },
            )
        }

        AnimatedVisibility(
            visible = !supportingText.isNullOrBlank(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Text(
                text = supportingText.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) colors.error else colors.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp, top = 4.dp, end = 6.dp),
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// KoOtpField — 6-cell tactile squircle OTP input with tabular numerals & auto-paste
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun KoOtpField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    label: String? = "6-digit code",
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    onComplete: ((String) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    var isFocused by remember { mutableStateOf(false) }

    val pulseTransition = rememberInfiniteTransition(label = "otpCaret")
    val caretAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 550),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "otpCaretAlpha",
    )

    Column(modifier = modifier.fillMaxWidth()) {
        if (label != null) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.1.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = when {
                    isError -> colors.error
                    isFocused -> colors.primary
                    else -> colors.onSurfaceVariant
                },
                modifier = Modifier.padding(start = 2.dp, bottom = 8.dp),
            )
        }

        BasicTextField(
            value = value,
            onValueChange = { raw ->
                val filtered = raw.filter(Char::isDigit).take(length)
                if (filtered.length > value.length) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                onValueChange(filtered)
                if (filtered.length == length && filtered != value) {
                    onComplete?.invoke(filtered)
                }
            },
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (value.length == length) onComplete?.invoke(value)
                },
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused },
            decorationBox = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val activeIndex = value.length.coerceAtMost(length - 1)
                    for (i in 0 until length) {
                        val char = value.getOrNull(i)?.toString()
                        val isActive = isFocused && i == activeIndex && enabled
                        val isFilled = char != null

                        val cellScale by animateFloatAsState(
                            targetValue = if (isFilled) 1f else if (isActive) 1.03f else 0.98f,
                            animationSpec = KoMotion.spatial,
                            label = "otpCellScale",
                        )
                        val cellBorderColor by animateColorAsState(
                            targetValue = when {
                                isError -> colors.error
                                isActive -> colors.primary
                                isFilled -> colors.primary.copy(alpha = 0.45f)
                                else -> colors.outlineVariant.copy(alpha = 0.6f)
                            },
                            animationSpec = KoMotion.color,
                            label = "otpCellBorder",
                        )
                        val cellFillColor by animateColorAsState(
                            targetValue = when {
                                isError -> lerp(colors.surfaceContainerHigh, colors.errorContainer, 0.3f)
                                isFilled -> lerp(colors.surfaceContainerHigh, colors.primaryContainer, 0.42f)
                                isActive -> lerp(colors.surfaceContainerHigh, colors.primary, 0.06f)
                                else -> colors.surfaceContainerHigh
                            },
                            animationSpec = KoMotion.color,
                            label = "otpCellFill",
                        )
                        val cellHalo by animateColorAsState(
                            targetValue = when {
                                isError && isActive -> colors.error.copy(alpha = 0.14f)
                                isActive -> colors.primary.copy(alpha = 0.09f)
                                else -> Color.Transparent
                            },
                            animationSpec = KoMotion.color,
                            label = "otpCellHalo",
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer {
                                    scaleX = cellScale
                                    scaleY = cellScale
                                }
                                .clip(SquircleShape)
                                .background(cellHalo)
                                .padding(2.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .clip(SquircleShape)
                                    .background(cellFillColor)
                                    .border(
                                        width = if (isActive || isError) 1.5.dp else 1.dp,
                                        color = cellBorderColor,
                                        shape = SquircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (char != null) {
                                    Text(
                                        text = char,
                                        style = MaterialTheme.typography.headlineSmall.copy(
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = if (isError) colors.error else colors.onSurface,
                                    )
                                } else if (isActive) {
                                    Box(
                                        modifier = Modifier
                                            .width(2.dp)
                                            .height(22.dp)
                                            .graphicsLayer { alpha = caretAlpha }
                                            .clip(CircleShape)
                                            .background(colors.primary),
                                    )
                                }
                            }
                        }
                    }
                }
            },
        )

        AnimatedVisibility(
            visible = !supportingText.isNullOrBlank(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Text(
                text = supportingText.orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = if (isError) colors.error else colors.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, top = 6.dp),
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// KoSegmentedTrack — Pure Material 3 Expressive Connected ToggleButton Group
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> KoSegmentedTrack(
    items: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    icon: ((T) -> ImageVector)? = null,
) {
    if (items.isEmpty()) return
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, item ->
            val isSelected = item == selected
            val shapes = when {
                items.size == 1 -> ToggleButtonDefaults.shapes()
                index == 0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                index == items.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
            }
            TonalToggleButton(
                checked = isSelected,
                onCheckedChange = {
                    if (!isSelected) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(item)
                    }
                },
                shapes = shapes,
                colors = ToggleButtonDefaults.tonalToggleButtonColors(
                    containerColor = colors.surfaceContainerHigh,
                    contentColor = colors.onSurfaceVariant,
                    checkedContainerColor = colors.primary,
                    checkedContentColor = colors.onPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
            ) {
                val itemIcon = icon?.invoke(item)
                if (itemIcon != null) {
                    Icon(
                        imageVector = itemIcon,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = label(item),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// KoMorphChip — Shape-morphing selection chip (14.dp → 50% pill) with tabular count badge
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun KoMorphChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    count: Int? = null,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = if (enabled) pressScale(interactionSource, pressedScale = 0.97f) else 1f

    val corner by animateDpAsState(
        targetValue = if (selected) 22.dp else 14.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
        label = "koChipCorner",
    )
    val bg by animateColorAsState(
        targetValue = if (selected) colors.primaryContainer else colors.surfaceContainerHigh,
        animationSpec = KoMotion.color,
        label = "koChipBg",
    )
    val fg by animateColorAsState(
        targetValue = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
        animationSpec = KoMotion.color,
        label = "koChipFg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            colors.primary.copy(alpha = 0.36f)
        } else {
            colors.outlineVariant.copy(alpha = 0.50f)
        },
        animationSpec = KoMotion.color,
        label = "koChipBorder",
    )

    val chipContentDescription = buildString {
        append(label)
        if (count != null) append(", $count")
    }

    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Tab
                this.selected = selected
                contentDescription = chipContentDescription
                stateDescription = if (selected) "Selected" else "Not selected"
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(corner),
        color = bg,
        contentColor = fg,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(7.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (count != null) {
                Spacer(Modifier.width(7.dp))
                Surface(
                    shape = CircleShape,
                    color = if (selected) {
                        colors.primary.copy(alpha = 0.18f)
                    } else {
                        colors.surfaceContainerHighest
                    },
                    contentColor = fg,
                ) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.SemiBold,
                        ),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// KoSwitch & KoSwitchRow — Spring-expanding thumb switch with haptic tick & 48.dp+ tap row
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun KoSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val trackWidth = 52.dp
    val trackHeight = 32.dp
    val baseThumbSize = if (checked) 24.dp else 18.dp
    val thumbHeight by animateDpAsState(
        targetValue = if (pressed && enabled) 26.dp else baseThumbSize,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "koSwitchThumbH",
    )
    val thumbWidth by animateDpAsState(
        targetValue = if (pressed && enabled) 30.dp else baseThumbSize,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
        label = "koSwitchThumbW",
    )
    val thumbBias by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = KoMotion.spatial,
        label = "koSwitchBias",
    )
    val trackColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.surfaceContainerHighest.copy(alpha = 0.55f)
            checked -> colors.primary
            else -> colors.surfaceContainerHighest
        },
        animationSpec = KoMotion.color,
        label = "koSwitchTrack",
    )
    val trackBorder by animateColorAsState(
        targetValue = when {
            checked -> Color.Transparent
            !enabled -> colors.outlineVariant.copy(alpha = 0.45f)
            else -> colors.outline.copy(alpha = 0.65f)
        },
        animationSpec = KoMotion.color,
        label = "koSwitchBorder",
    )
    val thumbColor by animateColorAsState(
        targetValue = when {
            !enabled -> colors.onSurface.copy(alpha = 0.36f)
            checked -> colors.onPrimary
            else -> colors.outline
        },
        animationSpec = KoMotion.color,
        label = "koSwitchThumb",
    )

    val startPadding = 4.dp
    val availableTravel = (trackWidth - startPadding * 2 - thumbWidth).coerceAtLeast(0.dp)
    val thumbOffsetX = startPadding + availableTravel * thumbBias

    Box(
        modifier = modifier
            .size(width = trackWidth, height = trackHeight)
            .clip(CircleShape)
            .background(trackColor)
            .border(1.5.dp, trackBorder, CircleShape)
            .semantics(mergeDescendants = true) {
                role = Role.Switch
                toggleableState = ToggleableState(checked)
                stateDescription = if (checked) "On" else "Off"
                if (!contentDescription.isNullOrBlank()) {
                    this.contentDescription = contentDescription
                }
            }
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onValueChange = { next ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(next)
                },
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffsetX)
                .size(width = thumbWidth, height = thumbHeight)
                .clip(CircleShape)
                .background(thumbColor),
        )
    }
}

@Composable
fun KoSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Switch
                toggleableState = ToggleableState(checked)
                stateDescription = if (checked) "On" else "Off"
                contentDescription = if (subtitle.isNullOrBlank()) title else "$title, $subtitle"
            }
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = { next ->
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(next)
                },
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = SquircleShape,
                color = colors.surfaceContainerHigh,
                contentColor = colors.primary,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (enabled) colors.onSurface else colors.onSurface.copy(alpha = 0.5f),
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        KoSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// KoBottomSheet & KoModalSheet — Custom handle + rim border / Floating thumb-zone modal card
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KoBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.isDarkSurface()
    val sheetShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = sheetShape,
        containerColor = colors.surfaceContainerLow,
        contentColor = colors.onSurface,
        dragHandle = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (dark) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.outlineVariant.copy(alpha = 0.45f)),
                    )
                }
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 10.dp)
                        .size(width = 36.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(colors.onSurfaceVariant.copy(alpha = 0.36f)),
                )
            }
        },
        content = content,
    )
}

@Composable
fun KoModalSheet(
    onDismissRequest: () -> Unit,
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    body: String? = null,
    iconContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    iconContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    dismissOnClickOutside: Boolean = true,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    confirmVariant: KoButtonVariant = KoButtonVariant.Primary,
    confirmEnabled: Boolean = true,
    confirmLoading: Boolean = false,
    dismissText: String? = null,
    onDismissClick: (() -> Unit)? = onDismissRequest,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.isDarkSurface()

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = dismissOnClickOutside,
            dismissOnClickOutside = dismissOnClickOutside,
            usePlatformDefaultWidth = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = dismissOnClickOutside,
                    onClick = onDismissRequest,
                )
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                modifier = modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
                shape = RoundedCornerShape(32.dp),
                color = colors.surfaceContainerLow,
                contentColor = colors.onSurface,
                border = BorderStroke(
                    width = 1.dp,
                    color = colors.outlineVariant.copy(alpha = if (dark) 0.50f else 0.30f),
                ),
                shadowElevation = 12.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = SquircleShape,
                            color = iconContainerColor,
                            contentColor = iconContentColor,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            if (!eyebrow.isNullOrBlank()) {
                                Text(
                                    text = eyebrow.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        letterSpacing = 1.2.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    ),
                                    color = colors.primary,
                                )
                            }
                            Text(
                                text = title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = colors.onSurface,
                            )
                        }
                    }

                    if (!body.isNullOrBlank()) {
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                        )
                    }

                    if (content != null) {
                        content()
                    }

                    if (dismissText != null || (confirmText != null && onConfirm != null)) {
                        Spacer(Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (dismissText != null && onDismissClick != null) {
                                KoButton(
                                    text = dismissText,
                                    onClick = onDismissClick,
                                    variant = KoButtonVariant.Subtle,
                                    size = KoButtonSize.Medium,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (confirmText != null && onConfirm != null) {
                                KoButton(
                                    text = confirmText,
                                    onClick = onConfirm,
                                    variant = confirmVariant,
                                    size = KoButtonSize.Medium,
                                    enabled = confirmEnabled,
                                    loading = confirmLoading,
                                    modifier = Modifier.weight(if (dismissText != null) 1.25f else 1f),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// KoProgressTrack — Determinate spring track & smooth indeterminate orbital capsule
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun KoProgressTrack(
    progress: Float?,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    label: String? = null,
    valueLabel: String? = null,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label != null || valueLabel != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (valueLabel != null) {
                    Text(
                        text = valueLabel,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.onSurface,
                    )
                }
            }
        }

        if (progress != null) {
            val clamped = progress.coerceIn(0f, 1f)
            val animated by animateFloatAsState(
                targetValue = clamped,
                animationSpec = KoMotion.gentle,
                label = "koProgress",
            )
            @OptIn(ExperimentalMaterial3ExpressiveApi::class)
            LinearWavyProgressIndicator(
                progress = { animated },
                modifier = Modifier.fillMaxWidth(),
                color = color,
                trackColor = trackColor,
            )
        } else {
            @OptIn(ExperimentalMaterial3ExpressiveApi::class)
            LinearWavyProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = color,
                trackColor = trackColor,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// KoPortalHeader & KoSubScreenHeader — Minimal edge-to-edge headers replacing TopAppBar
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun KoPortalHeader(
    institution: InstitutionBrandConfig,
    subtitle: String,
    avatarLabel: String,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
    avatarUrl: String? = null,
    localAvatarBytes: ByteArray? = null,
    syncState: PortalSyncState = PortalSyncState.Demo,
    offlineOnlyMode: Boolean = false,
    onToggleOfflineMode: ((Boolean) -> Unit)? = null,
    onRetrySync: (() -> Unit)? = null,
    onOpenCampusId: (() -> Unit)? = null,
    onOpenSearch: (() -> Unit)? = null,
    unreadNotificationCount: Int = 0,
    onOpenNotifications: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val showLivePill = !institution.isDemo && institution.serverUrl.isNotBlank()

    val dark = colors.isDarkSurface()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(if (dark) colors.background.copy(alpha = 0.86f) else colors.background.copy(alpha = 0.92f))
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        InstitutionLogoBadge(
            institution = institution,
            size = 38.dp,
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = institution.name,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        val isSyncing = syncState is PortalSyncState.Syncing
        val isError = syncState.hasSyncFailure
        val isOffline = !isError && (offlineOnlyMode || syncState is PortalSyncState.OfflineCached)

        if (showLivePill && onToggleOfflineMode != null && (isError || isOffline || isSyncing)) {
            val pillBg by animateColorAsState(
                targetValue = when {
                    isError -> colors.errorContainer
                    isOffline -> colors.tertiaryContainer
                    else -> colors.secondaryContainer
                },
                animationSpec = KoMotion.color,
                label = "headerPillBg",
            )
            val pillFg by animateColorAsState(
                targetValue = when {
                    isError -> colors.onErrorContainer
                    isOffline -> colors.onTertiaryContainer
                    else -> colors.onSecondaryContainer
                },
                animationSpec = KoMotion.color,
                label = "headerPillFg",
            )
            val pillInteraction = remember { MutableInteractionSource() }
            val pillScale = pressScale(pillInteraction)

            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (isError) {
                        onRetrySync?.invoke()
                    } else {
                        onToggleOfflineMode(!offlineOnlyMode)
                    }
                },
                interactionSource = pillInteraction,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = pillScale
                        scaleY = pillScale
                    }
                    .semantics {
                        contentDescription = when {
                            isError -> "Sync failed. Tap to retry"
                            isOffline -> "Offline mode active. Tap to go live"
                            else -> "Syncing campus data"
                        }
                    },
                shape = CircleShape,
                color = pillBg,
                contentColor = pillFg,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f)),
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = if (onOpenSearch != null) 8.dp else 10.dp,
                        vertical = 6.dp,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    when {
                        isSyncing -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(11.dp),
                                strokeWidth = 1.6.dp,
                                color = pillFg,
                            )
                        }
                        isOffline -> {
                            Icon(
                                imageVector = Icons.Outlined.CloudOff,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(colors.error),
                            )
                        }
                    }
                    Text(
                        text = when {
                            isError -> "Retry"
                            isSyncing -> "Sync"
                            else -> "Offline"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                    )
                }
            }
        }

        if (onOpenSearch != null) {
            val searchInteraction = remember { MutableInteractionSource() }
            val searchScale = pressScale(searchInteraction)
            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenSearch()
                },
                interactionSource = searchInteraction,
                modifier = Modifier
                    .size(38.dp)
                    .graphicsLayer {
                        scaleX = searchScale
                        scaleY = searchScale
                    }
                    .semantics { contentDescription = "Search portal" },
                shape = SquircleShape,
                color = colors.surfaceContainerHigh,
                contentColor = colors.onSurfaceVariant,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.42f)),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }

        if (onOpenNotifications != null) {
            val notifInteraction = remember { MutableInteractionSource() }
            val notifScale = pressScale(notifInteraction)
            Box {
                Surface(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenNotifications()
                    },
                    interactionSource = notifInteraction,
                    modifier = Modifier
                        .size(38.dp)
                        .graphicsLayer {
                            scaleX = notifScale
                            scaleY = notifScale
                        }
                        .semantics {
                            contentDescription = if (unreadNotificationCount > 0) {
                                "Open notifications ($unreadNotificationCount unread)"
                            } else {
                                "Open notifications"
                            }
                        },
                    shape = SquircleShape,
                    color = if (unreadNotificationCount > 0) colors.primaryContainer else colors.surfaceContainerHigh,
                    contentColor = if (unreadNotificationCount > 0) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.42f)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
                if (unreadNotificationCount > 0) {
                    Surface(
                        shape = CircleShape,
                        color = colors.error,
                        contentColor = colors.onError,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 4.dp, y = (-4).dp),
                    ) {
                        Text(
                            text = if (unreadNotificationCount > 9) "9+" else unreadNotificationCount.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                        )
                    }
                }
            }
        }

        if (onOpenCampusId != null) {
            val idInteraction = remember { MutableInteractionSource() }
            val idScale = pressScale(idInteraction)
            Surface(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenCampusId()
                },
                interactionSource = idInteraction,
                modifier = Modifier
                    .size(38.dp)
                    .graphicsLayer {
                        scaleX = idScale
                        scaleY = idScale
                    }
                    .semantics { contentDescription = "Open digital campus ID" },
                shape = SquircleShape,
                color = colors.surfaceContainerHigh,
                contentColor = colors.onSurfaceVariant,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.42f)),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Badge,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
        }

        val avatarInteraction = remember { MutableInteractionSource() }
        val avatarScale = pressScale(avatarInteraction)
        Surface(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpenProfile()
            },
            interactionSource = avatarInteraction,
            modifier = Modifier
                .size(38.dp)
                .graphicsLayer {
                    scaleX = avatarScale
                    scaleY = avatarScale
                }
                .semantics { contentDescription = "Open profile and settings" },
            shape = SquircleShape,
            color = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
        ) {
            when {
                localAvatarBytes != null -> {
                    KoPickedImagePreview(
                        bytes = localAvatarBytes,
                        contentDescription = "Profile photo",
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                !avatarUrl.isNullOrBlank() -> {
                    KoRemotePhoto(
                        url = avatarUrl,
                        contentDescription = "Profile photo",
                        modifier = Modifier.fillMaxSize(),
                        fallback = {
                            Text(
                                text = avatarLabel,
                                style = MaterialTheme.typography.titleSmall,
                            )
                        },
                    )
                }

                else -> {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = avatarLabel,
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KoSubScreenHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val scale = pressScale(interactionSource)

    val dark = colors.isDarkSurface()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(if (dark) colors.background.copy(alpha = 0.86f) else colors.background.copy(alpha = 0.92f))
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onBack()
            },
            interactionSource = interactionSource,
            modifier = Modifier
                .size(40.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .semantics { contentDescription = "Back" },
            shape = SquircleShape,
            color = colors.surfaceContainerHigh,
            contentColor = colors.onSurface,
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.42f)),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (trailing != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                content = trailing,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// KoOrbitRefreshIndicator — Pure Material 3 Expressive ContainedLoadingIndicator
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BoxScope.KoOrbitRefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val pullFraction = state.distanceFraction.coerceIn(0f, 1.4f)
    val visible = isRefreshing || pullFraction > 0.04f

    val targetScale = when {
        isRefreshing -> 1f
        visible -> pullFraction.coerceIn(0f, 1f)
        else -> 0f
    }
    val animatedScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = KoMotion.spatial,
        label = "orbitScale",
    )
    val offsetY by animateDpAsState(
        targetValue = if (isRefreshing) 14.dp else (pullFraction.coerceAtMost(1f) * 20f).dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f),
        label = "orbitOffset",
    )

    if (animatedScale > 0.02f) {
        Box(
            modifier = modifier
                .align(Alignment.TopCenter)
                .offset(y = offsetY)
                .graphicsLayer {
                    scaleX = animatedScale
                    scaleY = animatedScale
                    alpha = animatedScale.coerceIn(0f, 1f)
                },
        ) {
            if (isRefreshing) {
                ContainedLoadingIndicator(
                    containerColor = colors.primaryContainer,
                    indicatorColor = colors.onPrimaryContainer,
                )
            } else {
                ContainedLoadingIndicator(
                    progress = { pullFraction.coerceIn(0f, 1f) },
                    containerColor = colors.primaryContainer,
                    indicatorColor = colors.onPrimaryContainer,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// KoShimmerBox, KoRecordSkeletonList & KoEmptyStateCard — M3 tonal loading polish
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun KoShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(14.dp),
) {
    val colors = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "koShimmer")
    val phase by transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "koShimmerPhase",
    )
    val base = colors.surfaceContainerHigh
    val highlight = colors.surfaceContainerHighest
    val brush = Brush.linearGradient(
        colors = listOf(base, highlight, base),
        start = Offset(phase * 420f, 0f),
        end = Offset((phase + 1f) * 420f, 120f),
    )
    Box(
        modifier = modifier
            .clip(shape)
            .background(brush),
    )
}

@Composable
fun KoRecordSkeletonList(
    count: Int = 4,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Loading campus records" },
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        repeat(count) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = colors.surfaceContainerLow,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KoShimmerBox(
                        modifier = Modifier.size(44.dp),
                        shape = SquircleShape,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        KoShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth(0.62f)
                                .height(14.dp),
                            shape = CircleShape,
                        )
                        KoShimmerBox(
                            modifier = Modifier
                                .fillMaxWidth(0.86f)
                                .height(11.dp),
                            shape = CircleShape,
                        )
                    }
                    KoShimmerBox(
                        modifier = Modifier
                            .width(64.dp)
                            .height(24.dp),
                        shape = CircleShape,
                    )
                }
            }
        }
    }
}

@Composable
fun KoEmptyStateCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        color = colors.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (icon != null) {
                Surface(
                    shape = SquircleShape,
                    color = colors.surfaceContainerHigh,
                    contentColor = colors.primary,
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
                    }
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            if (!actionLabel.isNullOrBlank() && onAction != null) {
                Spacer(Modifier.height(4.dp))
                KoButton(
                    text = actionLabel,
                    onClick = onAction,
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Small,
                    leadingIcon = Icons.Outlined.Refresh,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// KoFullScreenPageDialog — Full-screen M3 page with TopAppBar & clean IME handling
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KoFullScreenPageDialog(
    title: String,
    onDismiss: () -> Unit,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            containerColor = colors.background,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = colors.background,
                        titleContentColor = colors.onBackground,
                    ),
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = "Back",
                            )
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (!subtitle.isNullOrBlank()) {
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    },
                    actions = actions,
                )
            },
            bottomBar = bottomBar,
            content = content,
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// KoDestructiveConfirmDialog — Consistent safeguard modal for high-impact actions
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun KoDestructiveConfirmDialog(
    title: String,
    body: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    eyebrow: String = "Confirm Action",
    confirmLoading: Boolean = false,
    requireBiometricOption: Boolean = false,
    biometricEnabled: Boolean = true,
    onBiometricEnabledChange: ((Boolean) -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    KoModalSheet(
        onDismissRequest = onDismiss,
        eyebrow = eyebrow,
        title = title,
        body = body,
        icon = Icons.Outlined.WarningAmber,
        iconContainerColor = colors.errorContainer,
        iconContentColor = colors.onErrorContainer,
        confirmText = confirmText,
        confirmVariant = KoButtonVariant.Danger,
        confirmLoading = confirmLoading,
        onConfirm = onConfirm,
        dismissText = "Cancel",
        onDismissClick = onDismiss,
        content = if (requireBiometricOption && onBiometricEnabledChange != null) {
            {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surfaceContainerHigh,
                ) {
                    KoSwitchRow(
                        title = "Verify with Biometrics / PIN",
                        subtitle = "Require device authentication before applying",
                        icon = Icons.Outlined.Fingerprint,
                        checked = biometricEnabled,
                        onCheckedChange = onBiometricEnabledChange,
                    )
                }
            }
        } else {
            null
        },
    )
}
