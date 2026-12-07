package com.example.myapplication.ui.student

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardMembership
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.FolderShared
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.Course
import com.example.myapplication.portal.StudentEnrollmentBlocker
import com.example.myapplication.portal.StudentEnrollmentJourney
import com.example.myapplication.portal.StudentEnrollmentState
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.theme.isDarkSurface

/**
 * Minimalist Material 3 Expressive hero surface for students who are NOT enrolled
 * in the current semester. Adapts cleanly across all 6 non-enrolled states:
 * Eligible, InProgress (4-step stepper), Blocked (structured checklist), Closed,
 * OnLeave, and Former (alumni / academic archive).
 */
@Composable
internal fun StudentEnrollmentStatusHero(
    data: StudentPortalData,
    onStartEnrollment: (() -> Unit)? = null,
    onOpenFinance: () -> Unit = {},
    onOpenFinanceRequests: () -> Unit = {},
    onOpenDocuments: (() -> Unit)? = null,
    onOpenHelpDesk: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.isDarkSurface()
    val status = data.enrollmentStatus
    val state = status.state

    val accentColor = when (state) {
        StudentEnrollmentState.Blocked -> colors.error
        StudentEnrollmentState.InProgress -> colors.primary
        StudentEnrollmentState.Eligible -> colors.primary
        StudentEnrollmentState.Graduated -> colors.primary
        StudentEnrollmentState.Closed,
        StudentEnrollmentState.OnLeave,
        StudentEnrollmentState.Former,
        -> colors.onSurfaceVariant
        StudentEnrollmentState.Enrolled -> colors.primary
    }

    val eyebrow = when (state) {
        StudentEnrollmentState.InProgress -> "ENROLLMENT IN PROGRESS"
        StudentEnrollmentState.Blocked -> "ACTION REQUIRED BEFORE ENROLLMENT"
        StudentEnrollmentState.Closed -> "REGISTRATION CLOSED"
        StudentEnrollmentState.OnLeave -> "ON LEAVE OF ABSENCE"
        StudentEnrollmentState.Graduated -> {
            val year = data.effectiveAlumniProfile?.yearGraduated
            if (year != null) "ALUMNI · CLASS OF $year" else "ALUMNI · GRADUATED"
        }
        StudentEnrollmentState.Former -> "${status.studentStatusLabel.uppercase()} · ARCHIVE"
        StudentEnrollmentState.Eligible -> "CURRENT TERM · NOT ENROLLED"
        StudentEnrollmentState.Enrolled -> "CURRENT TERM"
    }

    val containerColor = when (state) {
        StudentEnrollmentState.Blocked -> if (dark) {
            colors.errorContainer.copy(alpha = 0.28f)
        } else {
            colors.errorContainer.copy(alpha = 0.36f)
        }
        StudentEnrollmentState.InProgress,
        StudentEnrollmentState.Eligible,
        StudentEnrollmentState.Graduated,
        -> colors.surfaceContainerLow
        else -> colors.surfaceContainerLowest
    }

    val borderColor = when (state) {
        StudentEnrollmentState.Blocked -> colors.error.copy(alpha = 0.28f)
        else -> colors.outlineVariant.copy(alpha = 0.55f)
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Top eyebrow + crisp status dot
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accentColor),
                    )
                    Text(
                        text = eyebrow,
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.9.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                status.period.daysRemaining?.takeIf { state == StudentEnrollmentState.Eligible && status.period.isOpen }?.let { days ->
                    Text(
                        text = if (days == 0) "Closes today" else "${days}d left",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.Medium,
                        ),
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            // Headline + concise message
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val fallbackHeadline = when (state) {
                    StudentEnrollmentState.Eligible -> if (status.canSelfEnroll) {
                        "Ready to enroll for ${data.termShort}"
                    } else {
                        "Not yet enrolled for ${data.termShort}"
                    }
                    StudentEnrollmentState.Closed -> "Enrollment closed for ${data.termShort}"
                    else -> "Not yet enrolled · ${data.termShort}"
                }
                Text(
                    text = status.headline.ifBlank { fallbackHeadline },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.onSurface,
                )
                if (status.message.isNotBlank()) {
                    Text(
                        text = status.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            // State-specific minimalist content
            when (state) {
                StudentEnrollmentState.InProgress -> {
                    status.journey?.let { journey ->
                        EnrollmentJourneyStepper(journey = journey)
                        if (journey.downpaymentRemaining > 0.009) {
                            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Downpayment due",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                    Text(
                                        text = journey.downpaymentFormatted ?: "${data.currencySymbol}${journey.downpaymentRemaining}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = colors.onSurface,
                                    )
                                }
                                KoButton(
                                    text = "Settle in Finance",
                                    onClick = onOpenFinanceRequests,
                                    variant = KoButtonVariant.Primary,
                                    size = KoButtonSize.Small,
                                )
                            }
                        }
                    }
                }

                StudentEnrollmentState.Blocked -> {
                    if (status.blockers.isNotEmpty()) {
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                        EnrollmentBlockersList(
                            blockers = status.blockers,
                            onAction = { target ->
                                when (target) {
                                    "finance" -> onOpenFinance()
                                    "documents" -> onOpenDocuments?.invoke()
                                    else -> onOpenHelpDesk?.invoke()
                                }
                            },
                        )
                    }
                }

                StudentEnrollmentState.Eligible -> {
                    if (status.blockers.isNotEmpty()) {
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                        EnrollmentBlockersList(
                            blockers = status.blockers,
                            onAction = { target ->
                                when (target) {
                                    "finance" -> onOpenFinance()
                                    "documents" -> onOpenDocuments?.invoke()
                                    else -> onOpenHelpDesk?.invoke()
                                }
                            },
                        )
                    }
                    if (status.canSelfEnroll && onStartEnrollment != null) {
                        KoButton(
                            text = "Enroll for ${data.termShort}",
                            onClick = onStartEnrollment,
                            variant = KoButtonVariant.Primary,
                            size = KoButtonSize.Medium,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else if (onOpenHelpDesk != null) {
                        KoButton(
                            text = "Contact Registrar",
                            onClick = onOpenHelpDesk,
                            variant = KoButtonVariant.Tonal,
                            size = KoButtonSize.Medium,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                StudentEnrollmentState.Closed,
                StudentEnrollmentState.OnLeave,
                StudentEnrollmentState.Graduated,
                StudentEnrollmentState.Former,
                -> {
                    status.lastCompletedTerm?.let { lastTerm ->
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "LAST COMPLETED TERM",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                                    color = colors.onSurfaceVariant,
                                )
                                Text(
                                    text = lastTerm.termLabel,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                text = "${lastTerm.subjectsCount} subj · ${lastTerm.units}u",
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                    if (state == StudentEnrollmentState.Closed && onOpenHelpDesk != null) {
                        KoButton(
                            text = "Message Registrar",
                            onClick = onOpenHelpDesk,
                            variant = KoButtonVariant.Tonal,
                            size = KoButtonSize.Small,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                StudentEnrollmentState.Enrolled -> Unit
            }
        }
    }
}

@Composable
private fun EnrollmentJourneyStepper(
    journey: StudentEnrollmentJourney,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val steps = journey.steps.ifEmpty {
        listOf(
            com.example.myapplication.portal.StudentEnrollmentStep("submitted", "Submitted", true, false),
            com.example.myapplication.portal.StudentEnrollmentStep("advising", "Advising", journey.currentStep >= 3, journey.currentStep == 2),
            com.example.myapplication.portal.StudentEnrollmentStep("cashier", "Cashier", journey.currentStep >= 4, journey.currentStep == 3),
            com.example.myapplication.portal.StudentEnrollmentStep("enrolled", "Enrolled", journey.currentStep >= 4, journey.currentStep == 4),
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Equal-width step columns so every dot and label is mathematically centered
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            steps.forEachIndexed { idx, step ->
                val nodeColor = when {
                    step.completed -> colors.primary
                    step.current -> colors.primary
                    else -> colors.outlineVariant
                }
                val leftDone = idx > 0 && steps[idx - 1].completed && (step.completed || step.current)
                val rightDone = idx < steps.lastIndex && step.completed && (steps[idx + 1].completed || steps[idx + 1].current)
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.5.dp)
                                .background(
                                    when {
                                        idx == 0 -> Color.Transparent
                                        leftDone -> colors.primary.copy(alpha = 0.65f)
                                        else -> colors.outlineVariant.copy(alpha = 0.5f)
                                    },
                                ),
                        )
                        Box(
                            modifier = Modifier
                                .size(if (step.current) 20.dp else 18.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        step.completed -> colors.primary
                                        step.current -> colors.primaryContainer
                                        else -> colors.surfaceContainerHigh
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (step.completed) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = colors.onPrimary,
                                    modifier = Modifier.size(12.dp),
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (step.current) nodeColor else colors.outline.copy(alpha = 0.5f)),
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.5.dp)
                                .background(
                                    when {
                                        idx == steps.lastIndex -> Color.Transparent
                                        rightDone -> colors.primary.copy(alpha = 0.65f)
                                        else -> colors.outlineVariant.copy(alpha = 0.5f)
                                    },
                                ),
                        )
                    }
                    Text(
                        text = step.label.replace("Dept ", "").replace(" Payment", ""),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (step.current) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = when {
                            step.current -> colors.primary
                            step.completed -> colors.onSurface
                            else -> colors.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Subtle metadata line
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Step ${journey.currentStep} of ${journey.totalSteps} · ${journey.subjectsCount} subject${if (journey.subjectsCount == 1) "" else "s"}",
                style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = colors.onSurfaceVariant,
            )
            Text(
                text = "Submitted ${journey.submittedLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EnrollmentBlockersList(
    blockers: List<StudentEnrollmentBlocker>,
    onAction: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = Modifier.fillMaxWidth()) {
        blockers.forEachIndexed { idx, blocker ->
            if (idx > 0) {
                HorizontalDivider(
                    color = colors.outlineVariant.copy(alpha = 0.35f),
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onAction(blocker.actionTarget) }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (blocker.blocking) colors.error else colors.tertiary),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = blocker.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (blocker.detail.isNotBlank()) {
                        Text(
                            text = blocker.detail,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Text(
                    text = blocker.actionLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (blocker.blocking) colors.error else colors.primary,
                )
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/**
 * Minimalist hairline-divided records & office links shown on Home in place of an empty
 * "Today's timeline" when the student is not currently enrolled this semester.
 */
@Composable
internal fun StudentUnenrolledQuickLinks(
    canViewGrades: Boolean,
    canViewFinance: Boolean,
    onOpenGrades: () -> Unit,
    onOpenFinance: () -> Unit,
    onOpenDocuments: (() -> Unit)?,
    onOpenHelpDesk: (() -> Unit)?,
    onOpenPastSchedule: (() -> Unit)? = null,
    pastTermSubtitle: String? = null,
    includeGradesAndFinance: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val items = buildList {
        if (onOpenPastSchedule != null) {
            add(
                Triple(
                    "Past Term Schedule",
                    pastTermSubtitle?.takeIf { it.isNotBlank() } ?: "View previous subjects & instructors",
                    Icons.Outlined.History to onOpenPastSchedule,
                ),
            )
        }
        if (includeGradesAndFinance && canViewGrades) {
            add(Triple("Curriculum & Grades", "Review completed subjects & GWA", Icons.Outlined.School to onOpenGrades))
        }
        if (includeGradesAndFinance && canViewFinance) {
            add(Triple("Billing & Official SOAs", "View balances, receipts & payment history", Icons.Outlined.AccountBalanceWallet to onOpenFinance))
        }
        if (onOpenDocuments != null) {
            add(Triple("Registrar Documents", "Upload PSA, Form 138 & track clearances", Icons.Outlined.FolderShared to onOpenDocuments))
        }
        if (onOpenHelpDesk != null) {
            add(Triple("Student Help Desk", "Message Registrar, Advising, or Finance", Icons.Outlined.SupportAgent to onOpenHelpDesk))
        }
    }
    if (items.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "RECORDS & SERVICES",
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 0.9.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
        items.forEachIndexed { idx, (title, subtitle, iconAndAction) ->
            val (icon, action) = iconAndAction
            if (idx > 0) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
            }
            QuickLinkRow(
                icon = icon,
                title = title,
                subtitle = subtitle,
                onClick = action,
            )
        }
        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
    }
}

@Composable
private fun QuickLinkRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurface,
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
        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = colors.outline,
            modifier = Modifier.size(18.dp),
        )
    }
}

/**
 * Minimalist Finance strip surfaced when a student's continuing enrollment is awaiting
 * Cashier downpayment verification.
 */
@Composable
internal fun StudentEnrollmentDownpaymentBanner(
    journey: StudentEnrollmentJourney,
    currencySymbol: String,
    onUploadReceipt: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val amountText = journey.downpaymentFormatted
        ?: "$currencySymbol${journey.downpaymentRemaining}"
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = colors.primaryContainer.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ENROLLMENT DOWNPAYMENT DUE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 0.8.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = colors.primary,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "$amountText remaining · ${journey.statusLabel}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = colors.onSurface,
                )
                Text(
                    text = "Pay at the Cashier or upload your receipt to finalize official enrollment.",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            KoButton(
                text = "Upload",
                onClick = onUploadReceipt,
                variant = KoButtonVariant.Primary,
                size = KoButtonSize.Small,
            )
        }
    }
}

/**
 * Read-only minimalist list of courses from the student's last completed semester.
 */
@Composable
internal fun StudentPastTermArchiveList(
    termLabel: String?,
    courses: List<Course>,
    onSelectCourse: (Course) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.History,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = "ARCHIVE · ${(termLabel ?: "PAST TERM").uppercase()}",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = colors.onSurfaceVariant,
            )
        }
        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
        courses.forEachIndexed { idx, course ->
            if (idx > 0) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectCourse(course) }
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${course.code} · ${course.units}u",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.primary,
                    )
                    Text(
                        text = course.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val scheduleSummary = course.sessions.joinToString(" · ") { s ->
                        "${s.day.short} ${s.start}–${s.end}"
                    }.ifBlank { course.instructor }
                    Text(
                        text = scheduleSummary,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (course.finalGrade != "—") {
                    Text(
                        text = course.finalGrade,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = colors.onSurface,
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = colors.outline,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
    }
}

/**
 * Dignified Material 3 Expressive hero surface dedicated to Graduated / Alumni accounts.
 */
@Composable
internal fun StudentAlumniHero(
    data: StudentPortalData,
    onRequestCredentials: () -> Unit,
    onOpenCareer: () -> Unit,
    onOpenFinance: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val alumni = data.effectiveAlumniProfile
    val year = alumni?.yearGraduated
    val hasClearanceAlert = (alumni?.hasUnpaidBalance == true) || (alumni?.hasActiveHolds == true) || data.activeHolds.isNotEmpty()
    val unitsSummary = when {
        !data.checklist.isEmpty && data.checklist.summary.totalUnits > 0 ->
            "${data.checklist.summary.completedUnits}/${data.checklist.summary.totalUnits}u"
        !data.checklist.isEmpty && data.checklist.summary.completedUnits > 0 ->
            "${data.checklist.summary.completedUnits}u"
        else -> "Completed"
    }
    val clearanceText = when {
        alumni?.hasUnpaidBalance == true -> "Balance due"
        alumni?.hasActiveHolds == true || data.activeHolds.isNotEmpty() -> "Hold active"
        else -> "Cleared"
    }
    val careerText = alumni?.employmentStatusLabel?.takeIf { it.isNotBlank() } ?: "Add update"

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(colors.primary),
                    )
                    Text(
                        text = "DEGREE CONFERRED",
                        style = MaterialTheme.typography.labelSmall.copy(
                            letterSpacing = 0.9.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colors.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (hasClearanceAlert) {
                    Surface(
                        shape = CircleShape,
                        color = colors.errorContainer,
                        contentColor = colors.onErrorContainer,
                    ) {
                        Text(
                            text = clearanceText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                } else if (year != null) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryContainer,
                        contentColor = colors.onPrimaryContainer,
                    ) {
                        Text(
                            text = "Class of $year",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = data.program.ifBlank { "Graduated Alumni" },
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = alumni?.graduationTermLabel?.let { "Graduated $it" }
                        ?: "Permanent academic archive & official alumni services.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AlumniHeroMetric(
                    label = "UNITS",
                    value = unitsSummary,
                    modifier = Modifier.weight(1f),
                )
                AlumniHeroMetric(
                    label = "CLEARANCE",
                    value = clearanceText,
                    accent = hasClearanceAlert,
                    onClick = if (hasClearanceAlert) onOpenFinance else null,
                    modifier = Modifier.weight(1f),
                )
                AlumniHeroMetric(
                    label = "CAREER",
                    value = careerText,
                    accent = alumni?.careerProfileComplete != true,
                    onClick = onOpenCareer,
                    modifier = Modifier.weight(1f),
                )
            }

            KoButton(
                text = "Request official credentials",
                onClick = onRequestCredentials,
                variant = KoButtonVariant.Primary,
                size = KoButtonSize.Medium,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AlumniHeroMetric(
    label: String,
    value: String,
    accent: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
            color = colors.onSurfaceVariant,
            maxLines = 1,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = if (accent) colors.primary else colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Minimalist hairline-divided alumni services shortcuts on Alumni Home.
 */
@Composable
internal fun StudentAlumniQuickLinks(
    alumniCareerSummary: String?,
    upcomingEventsCount: Int,
    onOpenServices: () -> Unit,
    onOpenHelpDesk: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val items = buildList {
        if (upcomingEventsCount > 0) {
            add(
                Triple(
                    "Campus & Alumni Events",
                    "$upcomingEventsCount upcoming event${if (upcomingEventsCount == 1) "" else "s"} · Tap to RSVP",
                    Icons.Outlined.Event to onOpenServices,
                ),
            )
        }
        add(
            Triple(
                "Career & Graduate Tracer",
                alumniCareerSummary?.takeIf { it.isNotBlank() } ?: "Update your post-graduation employment status",
                Icons.Outlined.WorkOutline to onOpenServices,
            ),
        )
        if (onOpenHelpDesk != null) {
            add(
                Triple(
                    "Student Help Desk",
                    "Track Registrar replies & support inquiries",
                    Icons.Outlined.SupportAgent to onOpenHelpDesk,
                ),
            )
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "ALUMNI SERVICES",
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 0.9.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
        items.forEachIndexed { idx, (title, subtitle, iconAndAction) ->
            val (icon, action) = iconAndAction
            if (idx > 0) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
            }
            QuickLinkRow(
                icon = icon,
                title = title,
                subtitle = subtitle,
                onClick = action,
            )
        }
        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
    }
}
