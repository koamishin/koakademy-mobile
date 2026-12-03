package com.example.myapplication.ui.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Class
import androidx.compose.material.icons.outlined.ContactEmergency
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.FamilyRestroom
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.portal.AdminClassDetail
import com.example.myapplication.portal.AdminCourseRecord
import com.example.myapplication.portal.AdminStudentDetail
import com.example.myapplication.portal.AdminStudentUpdatePayload
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoFullScreenPageDialog
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.theme.CloverShape
import com.example.myapplication.ui.theme.NotchShape
import com.example.myapplication.ui.theme.ScheduleBlockShape
import com.example.myapplication.ui.theme.SoftStarburstShape
import com.example.myapplication.ui.theme.SquircleShape

private enum class StudentRecordTab(val label: String) {
    Profile("Profile"),
    Family("Family & Contact"),
    Education("Education"),
    Academic("Classes & Docs"),
}

private enum class StudentEditSection(val label: String) {
    Academic("Academic"),
    Personal("Personal"),
    Family("Family & Emergency"),
    Education("Education"),
}

private val StudentStatusOptions = listOf(
    "enrolled" to "Enrolled",
    "applicant" to "Applicant",
    "on_leave" to "On Leave",
    "graduated" to "Graduated",
    "transferred" to "Transferred",
    "withdrawn" to "Withdrawn",
    "dropped" to "Dropped Out",
)

private val StudentTypeOptions = listOf(
    "college" to "College",
    "shs" to "SHS",
    "tesda" to "TESDA",
    "dhrt" to "DHRT",
)

private val StudentYearOptions = listOf(1, 2, 3, 4, 5, 11, 12)
private val GenderOptions = listOf("Male", "Female", "Other")
private val CivilStatusOptions = listOf("Single", "Married", "Widowed", "Separated")

/**
 * Student Information & Related Records Bottom Sheet launched from Admin Records.
 * Focuses on student identity, academic standing, personal details, family/emergency contacts,
 * educational background, enrolled classes, documents, and direct inline/modal editing.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AdminStudentDetailSheet(
    detail: AdminStudentDetail,
    courses: List<AdminCourseRecord>,
    loading: Boolean,
    savingEdit: Boolean,
    editError: String?,
    onDismiss: () -> Unit,
    onOpenClass: (String) -> Unit,
    onSaveStudent: (AdminStudentUpdatePayload, onSaved: () -> Unit) -> Unit,
    onPlaceHold: (office: String, title: String, reason: String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val hasHolds = detail.activeHolds.isNotEmpty()
    val initials = detail.fullName.split(' ').filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().uppercase() }.ifEmpty { "S" }

    var activeTab by remember(detail.id) { mutableStateOf(StudentRecordTab.Profile) }
    var showEditSheet by remember(detail.id) { mutableStateOf(false) }
    var showHoldComposer by remember(detail.id) { mutableStateOf(false) }
    var holdOffice by remember { mutableStateOf("registrar") }
    var holdTitle by remember { mutableStateOf("") }
    var holdReason by remember { mutableStateOf("") }

    val statusTone = when (detail.statusKey.lowercase()) {
        "enrolled", "active" -> StatusTone.Success
        "graduated" -> StatusTone.Primary
        "on_leave", "applicant" -> StatusTone.Warning
        "withdrawn", "dropped", "rejected" -> StatusTone.Error
        else -> StatusTone.Neutral
    }

    KoFullScreenPageDialog(
        title = detail.fullName,
        subtitle = listOf(detail.studentId, detail.program, detail.yearLevel).filter { it.isNotBlank() }.joinToString(" · "),
        onDismiss = onDismiss,
        actions = {
            IconButton(onClick = { showEditSheet = true }) {
                Icon(Icons.Outlined.Edit, contentDescription = "Edit student record")
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .padding(bottom = 24.dp)
                .animateContentSize(spring(dampingRatio = 0.8f, stiffness = 340f)),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Identity Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = SquircleShape,
                    color = if (hasHolds) colors.errorContainer else colors.primaryContainer,
                    modifier = Modifier.size(54.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (hasHolds) colors.onErrorContainer else colors.onPrimaryContainer,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = detail.fullName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = listOf(detail.studentId, detail.program, detail.yearLevel).filter { it.isNotBlank() }.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(text = detail.status, tone = statusTone)
                        if (detail.lrn.isNotBlank()) {
                            StatusPill(text = "LRN ${detail.lrn}", tone = StatusTone.Neutral)
                        }
                    }
                }
                Surface(
                    shape = if (hasHolds) CloverShape(0.14f) else SoftStarburstShape(10),
                    color = if (hasHolds) colors.errorContainer else colors.tertiaryContainer,
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (hasHolds) Icons.Outlined.WarningAmber else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = if (hasHolds) colors.onErrorContainer else colors.onTertiaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            if (loading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Loading full student record…", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }

            // Primary Actions Strip: Direct Edit + Hold + Quick Contact
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KoButton(
                    text = "Edit Record",
                    leadingIcon = Icons.Outlined.Edit,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Small,
                    modifier = Modifier.weight(1f),
                    onClick = { showEditSheet = true },
                )
                KoButton(
                    text = if (showHoldComposer) "Cancel Hold" else "Place Hold",
                    leadingIcon = Icons.Outlined.Block,
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Small,
                    modifier = Modifier.weight(1f),
                    onClick = { showHoldComposer = !showHoldComposer },
                )
            }

            if (detail.email.isNotBlank() || detail.phone.isNotBlank()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (detail.email.isNotBlank()) {
                        KoMorphChip(
                            label = detail.email,
                            icon = Icons.Outlined.Email,
                            selected = false,
                            modifier = Modifier.weight(1f),
                            onClick = { platformActions.openEmail(detail.email, subject = "KoAkademy Student Notice") },
                        )
                    }
                    if (detail.phone.isNotBlank()) {
                        KoMorphChip(
                            label = "Call",
                            icon = Icons.Outlined.Phone,
                            selected = false,
                            onClick = { platformActions.openDialer(detail.phone) },
                        )
                    }
                }
            }

            // Inline Place Hold Composer
            AnimatedVisibility(
                visible = showHoldComposer,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.errorContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("PLACE STUDENT HOLD", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.error, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("registrar" to "Registrar", "accounting" to "Bursar", "library" to "Library").forEach { (key, label) ->
                                KoMorphChip(label = label, selected = holdOffice == key, onClick = { holdOffice = key })
                            }
                        }
                        KoTextField(value = holdTitle, onValueChange = { holdTitle = it }, label = "Hold title *", placeholder = "e.g., Missing Form 137", singleLine = true)
                        KoTextField(value = holdReason, onValueChange = { holdReason = it }, label = "Notes", placeholder = "Optional details for student", singleLine = true)
                        KoButton(
                            text = "Confirm Hold",
                            variant = KoButtonVariant.Danger,
                            size = KoButtonSize.Small,
                            enabled = holdTitle.trim().length >= 2,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                onPlaceHold(holdOffice, holdTitle.trim(), holdReason.trim())
                                holdTitle = ""
                                holdReason = ""
                                showHoldComposer = false
                            },
                        )
                    }
                }
            }

            // Expressive Section Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StudentRecordTab.entries.forEach { tab ->
                    KoMorphChip(
                        label = tab.label,
                        selected = activeTab == tab,
                        onClick = { activeTab = tab },
                    )
                }
            }

            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(110)) },
                label = "studentRecordSection",
            ) { tab ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    when (tab) {
                        StudentRecordTab.Profile -> {
                            StudentInfoSectionCard(
                                title = "ACADEMIC PROFILE",
                                icon = Icons.Outlined.School,
                                rows = buildList {
                                    add("Student ID" to detail.studentId)
                                    if (detail.lrn.isNotBlank()) add("LRN" to detail.lrn)
                                    add("Student Type" to detail.studentTypeLabel)
                                    add("Program" to listOf(detail.program, detail.programTitle).distinct().filter { it.isNotBlank() }.joinToString(" · "))
                                    add("Year Level" to detail.yearLevel.ifBlank { "—" })
                                    add("Status" to detail.status)
                                    if (detail.shsTrack.isNotBlank() || detail.shsStrand.isNotBlank()) {
                                        add("SHS Track / Strand" to listOf(detail.shsTrack, detail.shsStrand).filter { it.isNotBlank() }.joinToString(" · "))
                                    }
                                    if (detail.scholarshipType.isNotBlank() || detail.scholarshipDetails.isNotBlank()) {
                                        add("Scholarship" to listOf(detail.scholarshipType, detail.scholarshipDetails).filter { it.isNotBlank() }.joinToString(" — "))
                                    }
                                    if (detail.remarks.isNotBlank()) {
                                        add("Remarks" to detail.remarks)
                                    }
                                },
                            )

                            StudentInfoSectionCard(
                                title = "PERSONAL INFORMATION",
                                icon = Icons.Outlined.Person,
                                rows = buildList {
                                    val fullBreakdown = listOf(detail.firstName, detail.middleName, detail.lastName, detail.suffix)
                                        .filter { it.isNotBlank() }
                                        .joinToString(" ")
                                    if (fullBreakdown.isNotBlank()) add("Full Legal Name" to fullBreakdown)
                                    val dobDisplay = listOf(
                                        detail.birthDateLabel.ifBlank { detail.birthDate },
                                        if (detail.age > 0) "${detail.age} yrs" else "",
                                    ).filter { it.isNotBlank() }.joinToString(" · ")
                                    add("Date of Birth" to dobDisplay.ifBlank { "Not recorded" })
                                    add("Gender" to detail.gender.ifBlank { "Not recorded" })
                                    add("Civil Status" to detail.civilStatus.ifBlank { "Not recorded" })
                                    add("Nationality" to detail.nationality.ifBlank { "Not recorded" })
                                    if (detail.religion.isNotBlank()) add("Religion" to detail.religion)
                                    if (detail.birthplace.isNotBlank()) add("Birthplace" to detail.birthplace)
                                    if (detail.bloodType.isNotBlank()) add("Blood Type" to detail.bloodType)
                                    val origin = listOf(detail.cityOfOrigin, detail.provinceOfOrigin).filter { it.isNotBlank() }.joinToString(", ")
                                    if (origin.isNotBlank()) add("Place of Origin" to origin)
                                    val primaryAddress = detail.currentAddress.ifBlank { detail.address }
                                    add("Current Address" to primaryAddress.ifBlank { "Not recorded" })
                                    if (detail.permanentAddress.isNotBlank() && detail.permanentAddress != primaryAddress) {
                                        add("Permanent Address" to detail.permanentAddress)
                                    }
                                    if (detail.hobbies.isNotBlank()) add("Hobbies" to detail.hobbies)
                                    if (detail.specialSkills.isNotBlank()) add("Special Skills" to detail.specialSkills)
                                },
                            )

                            detail.linkedUser?.let { linked ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    color = colors.surfaceContainerLow,
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(shape = SquircleShape, color = colors.secondaryContainer, modifier = Modifier.size(38.dp)) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = colors.onSecondaryContainer, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text("PORTAL USER ACCOUNT", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                                            Text(linked.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            Text(linked.email, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        StatusPill(
                                            text = if (linked.isSuspended) "Suspended" else if (linked.emailVerified) "Verified" else "Unverified",
                                            tone = if (linked.isSuspended) StatusTone.Error else if (linked.emailVerified) StatusTone.Success else StatusTone.Warning,
                                        )
                                    }
                                }
                            }
                        }

                        StudentRecordTab.Family -> {
                            StudentInfoSectionCard(
                                title = "DIRECT CONTACT",
                                icon = Icons.Outlined.Badge,
                                rows = buildList {
                                    add("Email" to detail.email.ifBlank { "Not recorded" })
                                    add("Phone" to detail.phone.ifBlank { "Not recorded" })
                                    if (detail.facebook.isNotBlank()) add("Facebook" to detail.facebook)
                                },
                            )

                            StudentInfoSectionCard(
                                title = "EMERGENCY CONTACT",
                                icon = Icons.Outlined.ContactEmergency,
                                rows = buildList {
                                    add("Contact Name" to detail.emergencyContactName.ifBlank { "Not recorded" })
                                    add("Relationship" to detail.emergencyContactRelationship.ifBlank { "Not recorded" })
                                    add("Phone" to detail.emergencyContactPhone.ifBlank { "Not recorded" })
                                    if (detail.emergencyContactAddress.isNotBlank()) add("Address" to detail.emergencyContactAddress)
                                },
                                trailingAction = detail.emergencyContactPhone.takeIf { it.isNotBlank() }?.let { phone ->
                                    "Call" to { platformActions.openDialer(phone) }
                                },
                            )

                            StudentInfoSectionCard(
                                title = "PARENTS & GUARDIAN",
                                icon = Icons.Outlined.FamilyRestroom,
                                rows = buildList {
                                    add("Father" to detail.fatherName.ifBlank { "Not recorded" })
                                    if (detail.fatherOccupation.isNotBlank()) add("Father's Occupation" to detail.fatherOccupation)
                                    if (detail.fatherContact.isNotBlank()) add("Father's Contact" to detail.fatherContact)
                                    if (detail.fatherEmail.isNotBlank()) add("Father's Email" to detail.fatherEmail)
                                    add("Mother" to detail.motherName.ifBlank { "Not recorded" })
                                    if (detail.motherOccupation.isNotBlank()) add("Mother's Occupation" to detail.motherOccupation)
                                    if (detail.motherContact.isNotBlank()) add("Mother's Contact" to detail.motherContact)
                                    if (detail.motherEmail.isNotBlank()) add("Mother's Email" to detail.motherEmail)
                                    if (detail.guardianName.isNotBlank()) {
                                        val gLabel = listOf(detail.guardianName, detail.guardianRelationship).filter { it.isNotBlank() }.joinToString(" · ")
                                        add("Guardian" to gLabel)
                                    }
                                    if (detail.guardianContact.isNotBlank()) add("Guardian Contact" to detail.guardianContact)
                                    if (detail.guardianEmail.isNotBlank()) add("Guardian Email" to detail.guardianEmail)
                                    if (detail.familyAddress.isNotBlank()) add("Family Address" to detail.familyAddress)
                                },
                            )
                        }

                        StudentRecordTab.Education -> {
                            StudentInfoSectionCard(
                                title = "EDUCATIONAL BACKGROUND",
                                icon = Icons.Outlined.School,
                                rows = buildList {
                                    add(
                                        "Elementary" to listOf(detail.elementarySchool, detail.elementaryYearGraduated)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" · ")
                                            .ifBlank { "Not recorded" },
                                    )
                                    add(
                                        "Junior High School" to listOf(detail.juniorHighSchool, detail.juniorHighYearGraduated)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" · ")
                                            .ifBlank { "Not recorded" },
                                    )
                                    add(
                                        "Senior High School" to listOf(detail.seniorHighSchool, detail.seniorHighYearGraduated)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" · ")
                                            .ifBlank { "Not recorded" },
                                    )
                                    if (detail.collegeSchool.isNotBlank() || detail.collegeCourse.isNotBlank()) {
                                        add(
                                            "Previous College" to listOf(detail.collegeSchool, detail.collegeCourse, detail.collegeYearGraduated)
                                                .filter { it.isNotBlank() }
                                                .joinToString(" · "),
                                        )
                                    }
                                },
                            )
                        }

                        StudentRecordTab.Academic -> {
                            // Active Holds
                            if (detail.activeHolds.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("ACTIVE HOLDS (${detail.activeHolds.size})", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.error, fontWeight = FontWeight.Bold)
                                    detail.activeHolds.forEach { h ->
                                        Surface(shape = RoundedCornerShape(16.dp), color = colors.errorContainer.copy(alpha = 0.65f), modifier = Modifier.fillMaxWidth()) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(h.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.onErrorContainer)
                                                    Text(h.office, style = MaterialTheme.typography.labelSmall, color = colors.onErrorContainer.copy(alpha = 0.85f))
                                                }
                                                StatusPill(text = h.severity.replaceFirstChar { it.uppercase() }, tone = StatusTone.Error)
                                            }
                                        }
                                    }
                                }
                            }

                            // Enrolled Classes & Schedule
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "ENROLLED CLASSES (${detail.enrolledClasses.size})",
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                    color = colors.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (detail.enrolledClasses.isEmpty()) {
                                    Text("No enrolled classes recorded for the current term.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                } else {
                                    detail.enrolledClasses.forEach { cls ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(ScheduleBlockShape)
                                                .clickable { if (cls.classId.isNotBlank()) onOpenClass(cls.classId) },
                                            shape = ScheduleBlockShape,
                                            color = colors.surfaceContainerLow,
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Surface(shape = SquircleShape, color = colors.primaryContainer, modifier = Modifier.size(38.dp)) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(Icons.Outlined.Class, contentDescription = null, tint = colors.onPrimaryContainer, modifier = Modifier.size(18.dp))
                                                    }
                                                }
                                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Text("${cls.subjectCode} · ${cls.section}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(cls.subjectTitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text("${cls.scheduleSummary} · ${cls.roomName}", style = MaterialTheme.typography.labelSmall, color = colors.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                                Icon(Icons.Outlined.ChevronRight, contentDescription = "View class", tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            // Documents Status
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("SUBMITTED DOCUMENTS (${detail.documents.size})", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                                if (detail.documents.isEmpty()) {
                                    Text("No student documents uploaded yet.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                } else {
                                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = colors.surfaceContainerLow) {
                                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            detail.documents.forEachIndexed { idx, doc ->
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Text(doc.label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                                                    StatusPill(
                                                        text = when (doc.status) {
                                                            "verified" -> "Verified"
                                                            "rejected" -> "Returned"
                                                            else -> "Pending"
                                                        },
                                                        tone = when (doc.status) {
                                                            "verified" -> StatusTone.Success
                                                            "rejected" -> StatusTone.Error
                                                            else -> StatusTone.Warning
                                                        },
                                                    )
                                                }
                                                if (idx < detail.documents.lastIndex) {
                                                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditSheet) {
        AdminEditStudentSheet(
            detail = detail,
            courses = courses,
            saving = savingEdit,
            error = editError,
            onDismiss = { showEditSheet = false },
            onSave = { payload ->
                onSaveStudent(payload) {
                    showEditSheet = false
                }
            },
        )
    }
}

@Composable
private fun StudentInfoSectionCard(
    title: String,
    icon: ImageVector,
    rows: List<Pair<String, String>>,
    trailingAction: Pair<String, () -> Unit>? = null,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = NotchShape,
        color = colors.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                        color = colors.primary,
                        fontWeight = FontWeight.Bold,
                    )
                }
                trailingAction?.let { (label, onClick) ->
                    KoMorphChip(label = label, icon = Icons.Outlined.Phone, selected = false, onClick = onClick)
                }
            }
            rows.forEachIndexed { idx, (label, value) ->
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurface,
                    )
                }
                if (idx < rows.lastIndex) {
                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.3f))
                }
            }
        }
    }
}

/**
 * Direct Student Information Editor Bottom Sheet supporting Academic, Personal,
 * Family/Emergency, and Educational Background updates.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun AdminEditStudentSheet(
    detail: AdminStudentDetail,
    courses: List<AdminCourseRecord>,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (AdminStudentUpdatePayload) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var section by remember { mutableStateOf(StudentEditSection.Academic) }

    // Academic & Identity
    var firstName by remember(detail.id) { mutableStateOf(detail.firstName.ifBlank { detail.fullName.substringBefore(' ') }) }
    var middleName by remember(detail.id) { mutableStateOf(detail.middleName) }
    var lastName by remember(detail.id) { mutableStateOf(detail.lastName.ifBlank { detail.fullName.substringAfterLast(' ', "") }) }
    var suffix by remember(detail.id) { mutableStateOf(detail.suffix) }
    var studentId by remember(detail.id) { mutableStateOf(detail.studentId) }
    var lrn by remember(detail.id) { mutableStateOf(detail.lrn) }
    var studentType by remember(detail.id) { mutableStateOf(detail.studentType.ifBlank { "college" }) }
    var status by remember(detail.id) { mutableStateOf(detail.statusKey.ifBlank { "enrolled" }) }
    var courseId by remember(detail.id) { mutableStateOf(detail.courseId) }
    var academicYear by remember(detail.id) { mutableStateOf(detail.academicYear.takeIf { it > 0 } ?: 1) }
    var scholarshipType by remember(detail.id) { mutableStateOf(detail.scholarshipType) }
    var scholarshipDetails by remember(detail.id) { mutableStateOf(detail.scholarshipDetails) }
    var remarks by remember(detail.id) { mutableStateOf(detail.remarks) }

    // Personal & Contact
    var email by remember(detail.id) { mutableStateOf(detail.email) }
    var phone by remember(detail.id) { mutableStateOf(detail.phone) }
    var birthDate by remember(detail.id) { mutableStateOf(detail.birthDate) }
    var gender by remember(detail.id) { mutableStateOf(detail.gender) }
    var civilStatus by remember(detail.id) { mutableStateOf(detail.civilStatus) }
    var nationality by remember(detail.id) { mutableStateOf(detail.nationality) }
    var religion by remember(detail.id) { mutableStateOf(detail.religion) }
    var birthplace by remember(detail.id) { mutableStateOf(detail.birthplace) }
    var bloodType by remember(detail.id) { mutableStateOf(detail.bloodType) }
    var address by remember(detail.id) { mutableStateOf(detail.currentAddress.ifBlank { detail.address }) }
    var permanentAddress by remember(detail.id) { mutableStateOf(detail.permanentAddress.ifBlank { detail.address }) }
    var cityOfOrigin by remember(detail.id) { mutableStateOf(detail.cityOfOrigin) }
    var provinceOfOrigin by remember(detail.id) { mutableStateOf(detail.provinceOfOrigin) }
    var facebook by remember(detail.id) { mutableStateOf(detail.facebook) }

    // Family & Emergency
    var emergencyName by remember(detail.id) { mutableStateOf(detail.emergencyContactName) }
    var emergencyRelationship by remember(detail.id) { mutableStateOf(detail.emergencyContactRelationship) }
    var emergencyPhone by remember(detail.id) { mutableStateOf(detail.emergencyContactPhone) }
    var emergencyAddress by remember(detail.id) { mutableStateOf(detail.emergencyContactAddress) }
    var fatherName by remember(detail.id) { mutableStateOf(detail.fatherName) }
    var fatherOccupation by remember(detail.id) { mutableStateOf(detail.fatherOccupation) }
    var fatherContact by remember(detail.id) { mutableStateOf(detail.fatherContact) }
    var motherName by remember(detail.id) { mutableStateOf(detail.motherName) }
    var motherOccupation by remember(detail.id) { mutableStateOf(detail.motherOccupation) }
    var motherContact by remember(detail.id) { mutableStateOf(detail.motherContact) }
    var guardianName by remember(detail.id) { mutableStateOf(detail.guardianName) }
    var guardianRelationship by remember(detail.id) { mutableStateOf(detail.guardianRelationship) }
    var guardianContact by remember(detail.id) { mutableStateOf(detail.guardianContact) }
    var familyAddress by remember(detail.id) { mutableStateOf(detail.familyAddress) }

    // Education
    var elementarySchool by remember(detail.id) { mutableStateOf(detail.elementarySchool) }
    var elementaryYear by remember(detail.id) { mutableStateOf(detail.elementaryYearGraduated) }
    var juniorHighSchool by remember(detail.id) { mutableStateOf(detail.juniorHighSchool) }
    var juniorHighYear by remember(detail.id) { mutableStateOf(detail.juniorHighYearGraduated) }
    var seniorHighSchool by remember(detail.id) { mutableStateOf(detail.seniorHighSchool) }
    var seniorHighYear by remember(detail.id) { mutableStateOf(detail.seniorHighYearGraduated) }
    var collegeSchool by remember(detail.id) { mutableStateOf(detail.collegeSchool) }
    var collegeCourse by remember(detail.id) { mutableStateOf(detail.collegeCourse) }
    var collegeYear by remember(detail.id) { mutableStateOf(detail.collegeYearGraduated) }

    val canSave = firstName.trim().isNotEmpty() && lastName.trim().isNotEmpty() && !saving

    KoFullScreenPageDialog(
        title = "Edit Student Record",
        subtitle = detail.fullName,
        onDismiss = onDismiss,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("EDIT STUDENT RECORD", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                Text(detail.fullName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StudentEditSection.entries.forEach { tab ->
                    KoMorphChip(label = tab.label, selected = section == tab, onClick = { section = tab })
                }
            }

            if (!error.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            when (section) {
                StudentEditSection.Academic -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoTextField(value = firstName, onValueChange = { firstName = it }, label = "First name *", singleLine = true, modifier = Modifier.weight(1f))
                        KoTextField(value = lastName, onValueChange = { lastName = it }, label = "Last name *", singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoTextField(value = middleName, onValueChange = { middleName = it }, label = "Middle name", singleLine = true, modifier = Modifier.weight(1f))
                        KoTextField(value = suffix, onValueChange = { suffix = it }, label = "Suffix", placeholder = "Jr., III", singleLine = true, modifier = Modifier.width(108.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoTextField(value = studentId, onValueChange = { studentId = it }, label = "Student ID", singleLine = true, modifier = Modifier.weight(1f))
                        KoTextField(value = lrn, onValueChange = { lrn = it }, label = "LRN", singleLine = true, modifier = Modifier.weight(1f))
                    }

                    Text("ENROLLMENT STATUS", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StudentStatusOptions.forEach { (key, label) ->
                            KoMorphChip(label = label, selected = status.equals(key, true), onClick = { status = key })
                        }
                    }

                    Text("STUDENT TYPE", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        StudentTypeOptions.forEach { (key, label) ->
                            KoMorphChip(label = label, selected = studentType.equals(key, true), onClick = { studentType = key })
                        }
                    }

                    if (courses.isNotEmpty()) {
                        Text("PROGRAM / COURSE", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            courses.forEach { course ->
                                KoMorphChip(
                                    label = course.code,
                                    selected = courseId == course.id,
                                    onClick = { courseId = course.id },
                                )
                            }
                        }
                    }

                    Text("YEAR / GRADE LEVEL", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StudentYearOptions.forEach { yr ->
                            val lbl = if (yr >= 11) "Grade $yr" else "Year $yr"
                            KoMorphChip(label = lbl, selected = academicYear == yr, onClick = { academicYear = yr })
                        }
                    }

                    KoTextField(value = scholarshipType, onValueChange = { scholarshipType = it }, label = "Scholarship type", placeholder = "e.g., Academic, CHED, None", singleLine = true)
                    KoTextField(value = scholarshipDetails, onValueChange = { scholarshipDetails = it }, label = "Scholarship details", singleLine = true)
                    KoTextField(value = remarks, onValueChange = { remarks = it }, label = "Registrar remarks", placeholder = "Notes on standing, transfer, or advising")
                }

                StudentEditSection.Personal -> {
                    KoTextField(value = email, onValueChange = { email = it }, label = "Email address", singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoTextField(value = phone, onValueChange = { phone = it }, label = "Mobile / Phone", singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.weight(1f))
                        KoTextField(value = birthDate, onValueChange = { birthDate = it }, label = "Birth date", placeholder = "YYYY-MM-DD", singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Text("GENDER", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GenderOptions.forEach { opt ->
                            KoMorphChip(label = opt, selected = gender.equals(opt, true), onClick = { gender = opt })
                        }
                    }
                    Text("CIVIL STATUS", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CivilStatusOptions.forEach { opt ->
                            KoMorphChip(label = opt, selected = civilStatus.equals(opt, true), onClick = { civilStatus = opt })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoTextField(value = nationality, onValueChange = { nationality = it }, label = "Nationality", singleLine = true, modifier = Modifier.weight(1f))
                        KoTextField(value = religion, onValueChange = { religion = it }, label = "Religion", singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoTextField(value = birthplace, onValueChange = { birthplace = it }, label = "Birthplace", singleLine = true, modifier = Modifier.weight(1f))
                        KoTextField(value = bloodType, onValueChange = { bloodType = it }, label = "Blood type", placeholder = "O+", singleLine = true, modifier = Modifier.width(108.dp))
                    }
                    KoTextField(value = address, onValueChange = { address = it }, label = "Current address")
                    KoTextField(value = permanentAddress, onValueChange = { permanentAddress = it }, label = "Permanent address")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoTextField(value = cityOfOrigin, onValueChange = { cityOfOrigin = it }, label = "City of origin", singleLine = true, modifier = Modifier.weight(1f))
                        KoTextField(value = provinceOfOrigin, onValueChange = { provinceOfOrigin = it }, label = "Province", singleLine = true, modifier = Modifier.weight(1f))
                    }
                    KoTextField(value = facebook, onValueChange = { facebook = it }, label = "Facebook profile / handle", singleLine = true)
                }

                StudentEditSection.Family -> {
                    Text("EMERGENCY CONTACT", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                    KoTextField(value = emergencyName, onValueChange = { emergencyName = it }, label = "Emergency contact name", singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoTextField(value = emergencyRelationship, onValueChange = { emergencyRelationship = it }, label = "Relationship", singleLine = true, modifier = Modifier.weight(1f))
                        KoTextField(value = emergencyPhone, onValueChange = { emergencyPhone = it }, label = "Phone", singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.weight(1f))
                    }
                    KoTextField(value = emergencyAddress, onValueChange = { emergencyAddress = it }, label = "Emergency address")

                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.35f))
                    Text("PARENTS & GUARDIAN", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                    KoTextField(value = fatherName, onValueChange = { fatherName = it }, label = "Father's full name", singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoTextField(value = fatherOccupation, onValueChange = { fatherOccupation = it }, label = "Occupation", singleLine = true, modifier = Modifier.weight(1f))
                        KoTextField(value = fatherContact, onValueChange = { fatherContact = it }, label = "Contact #", singleLine = true, modifier = Modifier.weight(1f))
                    }
                    KoTextField(value = motherName, onValueChange = { motherName = it }, label = "Mother's full name", singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoTextField(value = motherOccupation, onValueChange = { motherOccupation = it }, label = "Occupation", singleLine = true, modifier = Modifier.weight(1f))
                        KoTextField(value = motherContact, onValueChange = { motherContact = it }, label = "Contact #", singleLine = true, modifier = Modifier.weight(1f))
                    }
                    KoTextField(value = guardianName, onValueChange = { guardianName = it }, label = "Guardian's name", singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoTextField(value = guardianRelationship, onValueChange = { guardianRelationship = it }, label = "Relationship", singleLine = true, modifier = Modifier.weight(1f))
                        KoTextField(value = guardianContact, onValueChange = { guardianContact = it }, label = "Contact #", singleLine = true, modifier = Modifier.weight(1f))
                    }
                    KoTextField(value = familyAddress, onValueChange = { familyAddress = it }, label = "Family address")
                }

                StudentEditSection.Education -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoTextField(value = elementarySchool, onValueChange = { elementarySchool = it }, label = "Elementary school", singleLine = true, modifier = Modifier.weight(1f))
                        KoTextField(value = elementaryYear, onValueChange = { elementaryYear = it }, label = "Year", placeholder = "2017", singleLine = true, modifier = Modifier.width(96.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoTextField(value = juniorHighSchool, onValueChange = { juniorHighSchool = it }, label = "Junior High School", singleLine = true, modifier = Modifier.weight(1f))
                        KoTextField(value = juniorHighYear, onValueChange = { juniorHighYear = it }, label = "Year", placeholder = "2021", singleLine = true, modifier = Modifier.width(96.dp))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoTextField(value = seniorHighSchool, onValueChange = { seniorHighSchool = it }, label = "Senior High School", singleLine = true, modifier = Modifier.weight(1f))
                        KoTextField(value = seniorHighYear, onValueChange = { seniorHighYear = it }, label = "Year", placeholder = "2023", singleLine = true, modifier = Modifier.width(96.dp))
                    }
                    KoTextField(value = collegeSchool, onValueChange = { collegeSchool = it }, label = "Previous college / university", singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoTextField(value = collegeCourse, onValueChange = { collegeCourse = it }, label = "Previous course", singleLine = true, modifier = Modifier.weight(1f))
                        KoTextField(value = collegeYear, onValueChange = { collegeYear = it }, label = "Year", singleLine = true, modifier = Modifier.width(96.dp))
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            KoButton(
                text = "Save Student Record",
                variant = KoButtonVariant.Primary,
                size = KoButtonSize.Large,
                enabled = canSave,
                loading = saving,
                loadingText = "Saving record…",
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    onSave(
                        AdminStudentUpdatePayload(
                            studentId = studentId.trim(),
                            lrn = lrn.trim(),
                            firstName = firstName.trim(),
                            middleName = middleName.trim(),
                            lastName = lastName.trim(),
                            suffix = suffix.trim(),
                            studentType = studentType,
                            status = status,
                            courseId = courseId,
                            academicYear = academicYear,
                            scholarshipType = scholarshipType.trim(),
                            scholarshipDetails = scholarshipDetails.trim(),
                            remarks = remarks.trim(),
                            email = email.trim(),
                            phone = phone.trim(),
                            birthDate = birthDate.trim(),
                            gender = gender.trim(),
                            civilStatus = civilStatus.trim(),
                            nationality = nationality.trim(),
                            religion = religion.trim(),
                            address = address.trim(),
                            cityOfOrigin = cityOfOrigin.trim(),
                            provinceOfOrigin = provinceOfOrigin.trim(),
                            birthplace = birthplace.trim(),
                            bloodType = bloodType.trim(),
                            currentAddress = address.trim(),
                            permanentAddress = permanentAddress.trim(),
                            emergencyContactName = emergencyName.trim(),
                            emergencyContactPhone = emergencyPhone.trim(),
                            emergencyContactRelationship = emergencyRelationship.trim(),
                            emergencyContactAddress = emergencyAddress.trim(),
                            facebook = facebook.trim(),
                            fatherName = fatherName.trim(),
                            fatherOccupation = fatherOccupation.trim(),
                            fatherContact = fatherContact.trim(),
                            motherName = motherName.trim(),
                            motherOccupation = motherOccupation.trim(),
                            motherContact = motherContact.trim(),
                            guardianName = guardianName.trim(),
                            guardianRelationship = guardianRelationship.trim(),
                            guardianContact = guardianContact.trim(),
                            familyAddress = familyAddress.trim(),
                            elementarySchool = elementarySchool.trim(),
                            elementaryYearGraduated = elementaryYear.trim(),
                            juniorHighSchool = juniorHighSchool.trim(),
                            juniorHighYearGraduated = juniorHighYear.trim(),
                            seniorHighSchool = seniorHighSchool.trim(),
                            seniorHighYearGraduated = seniorHighYear.trim(),
                            collegeSchool = collegeSchool.trim(),
                            collegeCourse = collegeCourse.trim(),
                            collegeYearGraduated = collegeYear.trim(),
                        ),
                    )
                },
            )
        }
    }
}

/**
 * Rich Material 3 Expressive Class & Schedule Detail Bottom Sheet launched from Classes or Schedules search.
 * Shows subject, section, instructor, room, delivery mode, seat capacity wavy progress, full weekly schedule slots,
 * and tappable enrolled student roster.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AdminClassDetailSheet(
    detail: AdminClassDetail,
    loading: Boolean,
    onDismiss: () -> Unit,
    onOpenStudent: (studentRecordId: String, fallbackName: String, fallbackStudentId: String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val fillAnim by animateFloatAsState(
        targetValue = (detail.fillPercent / 100f).coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 240f),
        label = "classCapacityWave",
    )

    KoFullScreenPageDialog(
        title = "${detail.subjectCode} · ${detail.section}",
        subtitle = detail.subjectTitle,
        onDismiss = onDismiss,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Class Header
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(shape = CircleShape, color = colors.primaryContainer, contentColor = colors.onPrimaryContainer) {
                        Text(
                            text = "${detail.subjectCode} · ${detail.section}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                    StatusPill(
                        text = detail.deliveryMode,
                        tone = if (detail.deliveryMode.contains("Online", true)) StatusTone.Primary else StatusTone.Neutral,
                    )
                }
                Text(
                    text = detail.subjectTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                if (detail.schoolYear.isNotBlank()) {
                    Text(
                        text = "SY ${detail.schoolYear} · Semester ${detail.semester}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            if (loading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Loading class roster & slots…", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }
            }

            // Instructor + Room Quick Tiles
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(modifier = Modifier.weight(1f), shape = SquircleShape, color = colors.surfaceContainerLow) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Person, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Instructor", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                            Text(detail.facultyName, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                Surface(modifier = Modifier.weight(1f), shape = SquircleShape, color = colors.surfaceContainerLow) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.MeetingRoom, contentDescription = null, tint = colors.tertiary, modifier = Modifier.size(18.dp))
                        Column {
                            Text("Room", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                            Text(
                                text = listOf(detail.roomName, detail.building).filter { it.isNotBlank() }.joinToString(" · "),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Capacity Wavy Progress Card
            Surface(modifier = Modifier.fillMaxWidth(), shape = NotchShape, color = colors.surfaceContainerLow) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("ENROLLMENT CAPACITY", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${detail.enrolledCount} / ${detail.capacity} seats (${detail.fillPercent}%)",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold, fontFeatureSettings = "tnum"),
                            color = if (detail.fillPercent >= 95) colors.error else colors.primary,
                        )
                    }
                    LinearWavyProgressIndicator(
                        progress = { fillAnim },
                        modifier = Modifier.fillMaxWidth(),
                        color = if (detail.fillPercent >= 95) colors.error else colors.primary,
                        trackColor = colors.surfaceContainerHighest,
                    )
                }
            }

            // Weekly Schedule Slots
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("WEEKLY SCHEDULE (${detail.schedules.size})", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                if (detail.schedules.isEmpty()) {
                    Text(detail.scheduleSummary, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                } else {
                    detail.schedules.forEach { slot ->
                        Surface(modifier = Modifier.fillMaxWidth(), shape = ScheduleBlockShape, color = colors.surfaceContainerLow) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(shape = SquircleShape, color = colors.secondaryContainer, modifier = Modifier.width(52.dp).height(40.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(slot.day.take(3).uppercase(), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold, color = colors.onSecondaryContainer)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(slot.timeRange, style = MaterialTheme.typography.titleSmall.copy(fontFeatureSettings = "tnum"), fontWeight = FontWeight.Bold)
                                    Text(
                                        text = listOf(slot.roomName, slot.building, slot.deliveryMode).filter { it.isNotBlank() }.joinToString(" · "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Enrolled Roster
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ENROLLED ROSTER (${detail.roster.size})", style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp), color = colors.primary, fontWeight = FontWeight.Bold)
                if (detail.roster.isEmpty()) {
                    Text("No enrolled students found in this section.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                } else {
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = colors.surfaceContainerLow) {
                        Column {
                            detail.roster.forEachIndexed { idx, st ->
                                val stInit = st.fullName.split(' ').filter { it.isNotBlank() }.take(2)
                                    .joinToString("") { it.first().uppercase() }.ifEmpty { "S" }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenStudent(st.id, st.fullName, st.studentId) }
                                        .padding(horizontal = 14.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(shape = SquircleShape, color = colors.primaryContainer, modifier = Modifier.size(34.dp)) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(stInit, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.onPrimaryContainer)
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(st.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${st.studentId} · ${st.program}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                    }
                                    Icon(Icons.Outlined.ChevronRight, contentDescription = "View student", tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
                                }
                                if (idx < detail.roster.lastIndex) {
                                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.4f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
