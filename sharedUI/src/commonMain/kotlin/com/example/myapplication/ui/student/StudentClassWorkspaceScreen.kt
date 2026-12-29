package com.example.myapplication.ui.student

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.Comment
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Undo
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.myapplication.portal.ClassAttachment
import com.example.myapplication.portal.ClassComment
import com.example.myapplication.portal.ClassPostType
import com.example.myapplication.portal.ClassTopic
import com.example.myapplication.portal.Course
import com.example.myapplication.portal.SampleStudentClasswork
import com.example.myapplication.portal.StudentClassPost
import com.example.myapplication.portal.StudentClassWorkspace
import com.example.myapplication.portal.StudentClassworkGradesSummary
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.portal.StudentSubmission
import com.example.myapplication.portal.StudentSubmissionStatus
import com.example.myapplication.portal.SubmissionAttempt
import com.example.myapplication.portal.formatClassworkDueLabel
import com.example.myapplication.portal.formatCompactIsoTimestamp
import com.example.myapplication.portal.formatDecimalPlaces
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.KO_MAX_UPLOAD_BYTES
import com.example.myapplication.ui.KoApiError
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.PickedMediaFile
import com.example.myapplication.ui.PlatformBackHandler
import com.example.myapplication.ui.components.KoBottomSheet
import com.example.myapplication.ui.components.KoButton
import com.example.myapplication.ui.components.KoButtonSize
import com.example.myapplication.ui.components.KoButtonVariant
import com.example.myapplication.ui.components.KoErrorBanner
import com.example.myapplication.ui.components.KoErrorDiagnosticsSheet
import com.example.myapplication.ui.components.KoMorphChip
import com.example.myapplication.ui.components.KoOrbitRefreshIndicator
import com.example.myapplication.ui.components.KoSegmentedTrack
import com.example.myapplication.ui.components.KoSubScreenHeader
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.LocalAppPreferences
import com.example.myapplication.ui.StudentClassAttendanceLog
import com.example.myapplication.ui.StudentQuizAttemptResult
import com.example.myapplication.ui.deleteComment
import com.example.myapplication.ui.downloadStudentClassAttachment
import com.example.myapplication.ui.fetchComments
import com.example.myapplication.ui.fetchStudentClassAttendance
import com.example.myapplication.ui.fetchStudentClassWorkspace
import com.example.myapplication.ui.portal.GroupedCard
import com.example.myapplication.ui.portal.HeroCard
import com.example.myapplication.ui.portal.IconBadge
import com.example.myapplication.ui.portal.InfoNote
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.portal.SubmissionDraftStore
import com.example.myapplication.ui.postComment
import com.example.myapplication.ui.rememberDocumentOpener
import com.example.myapplication.ui.rememberMediaPicker
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.submitStudentAssignment
import com.example.myapplication.ui.submitStudentAttendanceExcuse
import com.example.myapplication.ui.submitStudentQrCheckIn
import com.example.myapplication.ui.submitStudentQuizAttempt
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.unsubmitSubmission
import kotlinx.coroutines.launch
import kotlin.math.round

private const val MAX_SUBMISSION_FILES = 5
private const val MAX_SUBMISSION_TOTAL_BYTES: Long = 25L * 1024L * 1024L

private enum class StudentWorkspaceTab(val label: String) {
    Stream("Stream"),
    Classwork("Classwork"),
    Grades("Grades"),
    Attendance("Attendance"),
}

private enum class ClassworkFilter(val label: String, val type: ClassPostType?) {
    All("All", null),
    Assignments("Assignments", ClassPostType.Assignment),
    Activities("Activities", ClassPostType.Activity),
    Quizzes("Quizzes", ClassPostType.Quiz),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StudentClassWorkspaceScreen(
    classId: Long,
    institution: InstitutionBrandConfig,
    authToken: String?,
    studentData: StudentPortalData,
    initialPostId: Long? = null,
    onConsumeInitialPostId: () -> Unit = {},
    onSubmissionSuccess: () -> Unit = {},
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshState = rememberPullToRefreshState()

    val fallbackCourse: Course? = remember(studentData.courses, classId) {
        studentData.courses.firstOrNull { it.id == classId }
    }

    val isDemo = institution.isDemo
    val isLive = !isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    var workspace by remember(classId, isDemo) {
        mutableStateOf(
            if (isDemo) SampleStudentClasswork.sampleWorkspace(classId, studentData) else null,
        )
    }
    var loading by remember(classId, isDemo) { mutableStateOf(isLive) }
    var errorMessage by remember(classId, isDemo) { mutableStateOf<String?>(null) }
    var apiError by remember(classId, isDemo) { mutableStateOf<KoApiError?>(null) }
    var inspectedError by remember { mutableStateOf<KoApiError?>(null) }
    var refreshNonce by remember { mutableIntStateOf(0) }

    var activeTabName by rememberSaveable(classId) { mutableStateOf(StudentWorkspaceTab.Classwork.name) }
    var filterName by rememberSaveable(classId) { mutableStateOf(ClassworkFilter.All.name) }
    var collapsedTopicIds by rememberSaveable(classId) { mutableStateOf<Set<Long>>(emptySet()) }
    var selectedPostId by rememberSaveable(classId) { mutableStateOf<Long?>(null) }

    PlatformBackHandler(enabled = true) {
        if (selectedPostId != null) {
            selectedPostId = null
        } else {
            onBack()
        }
    }

    LaunchedEffect(classId, isDemo, authToken, institution.serverUrl, refreshNonce) {
        if (isDemo) {
            if (workspace == null) {
                workspace = SampleStudentClasswork.sampleWorkspace(classId, studentData)
            }
            loading = false
            errorMessage = null
            apiError = null
            return@LaunchedEffect
        }
        val token = authToken?.takeIf { it.isNotBlank() }
        if (institution.serverUrl.isBlank() || token == null) {
            workspace = null
            loading = false
            errorMessage = "Sign in to your campus account to view classwork and submit assignments."
            apiError = null
            return@LaunchedEffect
        }
        loading = true
        errorMessage = null
        apiError = null
        when (val res = fetchStudentClassWorkspace(institution.serverUrl, token, classId)) {
            is KoApiResult.Success -> workspace = res.value
            is KoApiResult.Failure -> {
                errorMessage = res.message
                apiError = res.error
            }
        }
        loading = false
    }

    LaunchedEffect(initialPostId, workspace) {
        val targetId = initialPostId ?: return@LaunchedEffect
        val loaded = workspace ?: return@LaunchedEffect
        val target = loaded.posts.firstOrNull { it.id == targetId }
        if (target != null) {
            activeTabName = if (target.type == ClassPostType.Announcement) {
                StudentWorkspaceTab.Stream.name
            } else {
                StudentWorkspaceTab.Classwork.name
            }
            selectedPostId = targetId
            onConsumeInitialPostId()
        }
    }

    val activeTab = StudentWorkspaceTab.entries.firstOrNull { it.name == activeTabName } ?: StudentWorkspaceTab.Classwork
    val activeFilter = ClassworkFilter.entries.firstOrNull { it.name == filterName } ?: ClassworkFilter.All
    val posts = workspace?.posts.orEmpty()
    val topics = workspace?.topics.orEmpty().sortedBy { it.sortOrder }
    val selectedPost = posts.firstOrNull { it.id == selectedPostId }

    val headerTitle = workspace?.classInfo?.subjectCode
        ?: fallbackCourse?.code
        ?: "Classwork"
    val headerSubtitle = buildString {
        val title = workspace?.classInfo?.subjectTitle ?: fallbackCourse?.title
        val instructor = workspace?.classInfo?.instructor ?: fallbackCourse?.instructor
        if (!title.isNullOrBlank()) append(title)
        if (!instructor.isNullOrBlank() && instructor != "TBA") {
            if (isNotEmpty()) append(" · ")
            append(instructor)
        }
    }.ifEmpty { null }

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            KoSubScreenHeader(
                title = headerTitle,
                subtitle = headerSubtitle,
                onBack = onBack,
                trailing = {
                    if (isLive) {
                        IconButton(
                            onClick = { if (!loading) refreshNonce++ },
                            enabled = !loading,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Refresh classwork",
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = loading,
            state = refreshState,
            indicator = {
                KoOrbitRefreshIndicator(state = refreshState, isRefreshing = loading)
            },
            onRefresh = {
                if (isLive && !loading) {
                    refreshNonce++
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                val info = workspace?.classInfo
                HeroCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = info?.subjectTitle ?: fallbackCourse?.title ?: "Class Workspace",
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            val metaParts = listOfNotNull(
                                info?.section?.takeIf { it.isNotBlank() },
                                info?.room?.takeIf { it.isNotBlank() && it != "TBA" },
                                info?.instructor?.takeIf { it.isNotBlank() && it != "TBA" } ?: fallbackCourse?.instructor,
                            )
                            if (metaParts.isNotEmpty()) {
                                Text(
                                    text = metaParts.joinToString(" · "),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        val pending = posts.count { it.type.isSubmittable && it.mySubmission?.isActiveTurnedIn != true }
                        StatusPill(
                            text = if (pending == 0) "All caught up" else "$pending to do",
                            tone = StatusTone.OnHero,
                        )
                    }
                }

                if (loading && workspace == null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = colors.surfaceContainerLow,
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Loading class workspace…",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                    }
                }

                if (!errorMessage.isNullOrBlank()) {
                    KoErrorBanner(
                        message = errorMessage!!,
                        apiError = apiError,
                        onInspectDetails = apiError?.let { err -> { inspectedError = err } },
                        onRetry = { refreshNonce++ },
                    )
                }

                KoSegmentedTrack(
                    items = StudentWorkspaceTab.entries,
                    selected = activeTab,
                    onSelect = { activeTabName = it.name },
                    label = { it.label },
                )

                when (activeTab) {
                    StudentWorkspaceTab.Stream -> {
                        if (!loading && posts.isEmpty()) {
                            EmptyClassworkCard("No posts in this class yet", "Announcements, assignments, activities, and quizzes from your instructor will appear here.")
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                posts.forEach { post ->
                                    ClassworkPostCard(
                                        post = post,
                                        onClick = { selectedPostId = post.id },
                                    )
                                }
                            }
                        }
                    }

                    StudentWorkspaceTab.Classwork -> {
                        val submittablePosts = remember(posts) { posts.filter { it.type.isSubmittable } }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ClassworkFilter.entries.forEach { filter ->
                                val count = if (filter.type == null) {
                                    submittablePosts.size
                                } else {
                                    submittablePosts.count { it.type == filter.type }
                                }
                                KoMorphChip(
                                    label = filter.label,
                                    selected = filter == activeFilter,
                                    count = count,
                                    onClick = { filterName = filter.name },
                                )
                            }
                        }

                        val filteredPosts = remember(submittablePosts, activeFilter) {
                            if (activeFilter.type == null) submittablePosts else submittablePosts.filter { it.type == activeFilter.type }
                        }

                        if (!loading && filteredPosts.isEmpty()) {
                            EmptyClassworkCard(
                                title = if (submittablePosts.isEmpty()) "No classwork assigned yet" else "No ${activeFilter.label.lowercase()} yet",
                                body = "Assignments, activities, and quizzes posted by your instructor will appear grouped by module here.",
                            )
                        } else if (topics.isEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                filteredPosts.forEach { post ->
                                    ClassworkPostCard(
                                        post = post,
                                        onClick = { selectedPostId = post.id },
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                topics.forEach { topic ->
                                    val topicPosts = filteredPosts.filter { it.topicId == topic.id }
                                    if (topicPosts.isNotEmpty()) {
                                        TopicModuleSection(
                                            topic = topic,
                                            posts = topicPosts,
                                            collapsed = topic.id in collapsedTopicIds,
                                            onToggle = {
                                                collapsedTopicIds = if (topic.id in collapsedTopicIds) {
                                                    collapsedTopicIds - topic.id
                                                } else {
                                                    collapsedTopicIds + topic.id
                                                }
                                            },
                                            onOpenPost = { selectedPostId = it.id },
                                        )
                                    }
                                }
                                val ungrouped = filteredPosts.filter { p ->
                                    p.topicId == null || topics.none { it.id == p.topicId }
                                }
                                if (ungrouped.isNotEmpty()) {
                                    Text(
                                        text = "Other Classwork",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.onSurfaceVariant,
                                    )
                                    ungrouped.forEach { post ->
                                        ClassworkPostCard(
                                            post = post,
                                            onClick = { selectedPostId = post.id },
                                        )
                                    }
                                }
                            }
                        }
                    }

                    StudentWorkspaceTab.Grades -> {
                        StudentWorkspaceGradesTab(
                            classworkGrades = workspace?.classworkGrades,
                            posts = posts,
                            course = fallbackCourse,
                            onOpenPost = { postId -> selectedPostId = postId },
                        )
                    }

                    StudentWorkspaceTab.Attendance -> {
                        StudentClassAttendanceTab(
                            classId = classId,
                            institution = institution,
                            authToken = authToken,
                            isLive = isLive,
                            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        )
                    }
                }
            }
        }
    }

    selectedPost?.let { post ->
        AssignmentDetailSheet(
            post = post,
            institution = institution,
            authToken = authToken,
            isLive = isLive,
            onDismiss = { selectedPostId = null },
            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            onInspectError = { err -> inspectedError = err },
            onSubmissionChanged = { updatedSub, feedbackBanner ->
                if (!isLive) {
                    val current = workspace
                    if (current != null) {
                        val updatedPosts = current.posts.map { p ->
                            if (p.id == post.id) {
                                p.copy(
                                    canSubmit = updatedSub.status == StudentSubmissionStatus.Unsubmitted,
                                    mySubmission = updatedSub,
                                )
                            } else {
                                p
                            }
                        }
                        workspace = current.copy(
                            classInfo = current.classInfo.copy(
                                pendingAssignmentsCount = updatedPosts.count { it.type.isSubmittable && it.mySubmission?.isActiveTurnedIn != true },
                            ),
                            posts = updatedPosts,
                        )
                    }
                } else {
                    refreshNonce++
                }
                onSubmissionSuccess()
                scope.launch { snackbarHostState.showSnackbar(feedbackBanner) }
            },
        )
    }

    inspectedError?.let { err ->
        KoErrorDiagnosticsSheet(
            error = err,
            onDismiss = { inspectedError = null },
            onRetry = {
                inspectedError = null
                refreshNonce++
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudentClassAttendanceTab(
    classId: Long,
    institution: InstitutionBrandConfig,
    authToken: String?,
    isLive: Boolean,
    onShowMessage: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val platformActions = rememberPlatformActions()
    val scope = rememberCoroutineScope()
    var log by remember(classId) { mutableStateOf<StudentClassAttendanceLog?>(null) }
    var loading by remember(classId) { mutableStateOf(isLive) }
    var errorMsg by remember(classId) { mutableStateOf<String?>(null) }
    var reloadNonce by remember(classId) { mutableIntStateOf(0) }
    var codeInput by rememberSaveable(classId) { mutableStateOf("") }
    var checkInBusy by remember { mutableStateOf(false) }

    LaunchedEffect(classId, isLive, authToken, reloadNonce) {
        if (!isLive || authToken.isNullOrBlank()) {
            loading = false
            return@LaunchedEffect
        }
        loading = true
        errorMsg = null
        when (val res = fetchStudentClassAttendance(institution.serverUrl, authToken, classId)) {
            is KoApiResult.Success -> log = res.value
            is KoApiResult.Failure -> errorMsg = res.message
        }
        loading = false
    }

    fun submitCheckIn(token: String? = null, code: String? = null) {
        val bearer = authToken?.takeIf { it.isNotBlank() }
        if (!isLive || bearer == null) {
            onShowMessage("Checked in (demo mode).")
            return
        }
        scope.launch {
            checkInBusy = true
            when (val res = submitStudentQrCheckIn(institution.serverUrl, bearer, classId, token = token, code = code)) {
                is KoApiResult.Success -> {
                    codeInput = ""
                    onShowMessage(res.value)
                    reloadNonce++
                }
                is KoApiResult.Failure -> onShowMessage(res.message)
            }
            checkInBusy = false
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GroupedCard {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Roll-Call Check-In", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "Enter the 6-digit code shared by your instructor or scan the classroom QR code.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    KoTextField(
                        value = codeInput,
                        onValueChange = { codeInput = it.filter(Char::isDigit).take(6) },
                        placeholder = "6-digit code",
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    KoButton(
                        text = "Check In",
                        loading = checkInBusy,
                        enabled = !checkInBusy && codeInput.length == 6,
                        onClick = { submitCheckIn(code = codeInput) },
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Medium,
                    )
                    IconButton(
                        onClick = {
                            platformActions.scanStudentCode(
                                title = "Scan Roll-Call QR",
                                subtitle = "Scan your instructor's rotating classroom attendance QR",
                                onScanned = { scan ->
                                    val raw = scan.rawValue.trim()
                                    val tokenMatch = Regex("[?&]token=([^&]+)").find(raw)?.groupValues?.getOrNull(1)
                                    val codeMatch = Regex("[?&]code=([0-9]{6})").find(raw)?.groupValues?.getOrNull(1)
                                    when {
                                        !tokenMatch.isNullOrBlank() -> submitCheckIn(token = tokenMatch)
                                        !codeMatch.isNullOrBlank() -> submitCheckIn(code = codeMatch)
                                        raw.length == 6 && raw.all(Char::isDigit) -> submitCheckIn(code = raw)
                                        else -> submitCheckIn(token = raw)
                                    }
                                },
                                onInfo = onShowMessage,
                            )
                        },
                        enabled = !checkInBusy,
                    ) {
                        Icon(Icons.Outlined.QrCodeScanner, contentDescription = "Scan attendance QR", tint = colors.primary)
                    }
                }
            }
        }

        if (loading) {
            InfoNote("Loading session attendance log…")
        } else if (!errorMsg.isNullOrBlank()) {
            KoErrorBanner(message = errorMsg!!, onRetry = { reloadNonce++ })
        } else if (log == null) {
            EmptyClassworkCard("Session Attendance", "Connect to a live campus account to view dated session attendance records.")
        } else {
            val data = log!!
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                data.attendancePercent?.let { pct ->
                    StatusPill(
                        text = "$pct% attendance",
                        tone = if (pct >= 80) StatusTone.Success else StatusTone.Warning,
                    )
                }
                StatusPill(text = "${data.present} Present", tone = StatusTone.Success)
                StatusPill(text = "${data.late} Late", tone = StatusTone.Warning)
                StatusPill(text = "${data.absent} Absent", tone = StatusTone.Error)
                if (data.excused > 0) {
                    StatusPill(text = "${data.excused} Excused", tone = StatusTone.Primary)
                }
            }

            if (data.sessions.isEmpty()) {
                EmptyClassworkCard("No attendance sessions yet", "Sessions logged by your instructor will appear here.")
            } else {
                var excuseTargetSessionId by remember(classId) { mutableStateOf<Long?>(null) }
                var excuseReason by remember(classId) { mutableStateOf("") }
                var excuseFile by remember(classId) { mutableStateOf<PickedMediaFile?>(null) }
                var excuseBusy by remember(classId) { mutableStateOf(false) }
                val excusePicker = rememberMediaPicker()

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    data.sessions.forEach { sess ->
                        val tone = when (sess.status.lowercase()) {
                            "present" -> StatusTone.Success
                            "late" -> StatusTone.Warning
                            "absent" -> StatusTone.Error
                            "excused" -> StatusTone.Primary
                            else -> StatusTone.Neutral
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceContainerLow,
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = sess.sessionDate,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        val detail = listOfNotNull(
                                            sess.topic?.takeIf { it.isNotBlank() },
                                            sess.remarks?.takeIf { it.isNotBlank() },
                                        ).joinToString(" · ")
                                        if (detail.isNotBlank()) {
                                            Text(
                                                text = detail,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.onSurfaceVariant,
                                            )
                                        }
                                        if (sess.excuseStatus != "none") {
                                            Text(
                                                text = "Excuse slip: ${sess.excuseStatus.replaceFirstChar { it.uppercaseChar() }}${sess.excuseReviewNote?.let { " · $it" } ?: ""}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.primary,
                                            )
                                        }
                                    }
                                    StatusPill(
                                        text = sess.status.replace('_', ' ').replaceFirstChar { it.uppercaseChar() },
                                        tone = tone,
                                    )
                                }

                                val canExcuse = sess.status.lowercase() in setOf("absent", "late") &&
                                    sess.excuseStatus != "approved" &&
                                    isLive &&
                                    !authToken.isNullOrBlank()
                                if (canExcuse) {
                                    if (excuseTargetSessionId == sess.sessionId) {
                                        KoTextField(
                                            value = excuseReason,
                                            onValueChange = { excuseReason = it },
                                            label = "Excuse reason",
                                            placeholder = "e.g., Medical consultation with doctor slip",
                                            minLines = 2,
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            KoButton(
                                                text = excuseFile?.fileName?.take(18) ?: "Attach proof",
                                                onClick = {
                                                    excusePicker.pickDocument(
                                                        imageOnly = false,
                                                        onResult = { f -> excuseFile = f },
                                                        onError = { msg -> onShowMessage(msg) },
                                                    )
                                                },
                                                variant = KoButtonVariant.Subtle,
                                                size = KoButtonSize.Small,
                                            )
                                            KoButton(
                                                text = "Send Excuse",
                                                loadingText = "Sending…",
                                                loading = excuseBusy,
                                                enabled = !excuseBusy && excuseReason.trim().length >= 5,
                                                onClick = {
                                                    excuseBusy = true
                                                    scope.launch {
                                                        when (
                                                            val res = submitStudentAttendanceExcuse(
                                                                serverUrl = institution.serverUrl,
                                                                bearerToken = authToken,
                                                                classId = classId,
                                                                sessionId = sess.sessionId,
                                                                reason = excuseReason,
                                                                attachment = excuseFile,
                                                            )
                                                        ) {
                                                            is KoApiResult.Success -> {
                                                                onShowMessage(res.value)
                                                                excuseTargetSessionId = null
                                                                excuseReason = ""
                                                                excuseFile = null
                                                                reloadNonce++
                                                            }
                                                            is KoApiResult.Failure -> onShowMessage(res.message)
                                                        }
                                                        excuseBusy = false
                                                    }
                                                },
                                                variant = KoButtonVariant.Primary,
                                                size = KoButtonSize.Small,
                                            )
                                            TextButton(onClick = { excuseTargetSessionId = null }) { Text("Cancel") }
                                        }
                                    } else {
                                        TextButton(
                                            onClick = {
                                                excuseTargetSessionId = sess.sessionId
                                                excuseReason = sess.excuseReason.orEmpty()
                                                excuseFile = null
                                            },
                                        ) {
                                            Text(if (sess.excuseStatus == "pending") "Update Excuse Slip" else "Submit Excuse Slip")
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

@Composable
private fun EmptyClassworkCard(
    title: String,
    body: String,
) {
    val colors = MaterialTheme.colorScheme
    GroupedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconBadge(
                icon = Icons.AutoMirrored.Outlined.Assignment,
                size = 44.dp,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TopicModuleSection(
    topic: ClassTopic,
    posts: List<StudentClassPost>,
    collapsed: Boolean,
    onToggle: () -> Unit,
    onOpenPost: (StudentClassPost) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            onClick = onToggle,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = colors.surfaceContainerHigh,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Folder,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = topic.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    topic.description?.takeIf { it.isNotBlank() }?.let { desc ->
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                StatusPill(text = "${posts.size}", tone = StatusTone.Neutral)
                Icon(
                    imageVector = if (collapsed) Icons.Outlined.ExpandMore else Icons.Outlined.ExpandLess,
                    contentDescription = if (collapsed) "Expand topic" else "Collapse topic",
                    tint = colors.onSurfaceVariant,
                )
            }
        }

        AnimatedVisibility(visible = !collapsed) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                posts.forEach { post ->
                    ClassworkPostCard(
                        post = post,
                        onClick = { onOpenPost(post) },
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentWorkspaceGradesTab(
    classworkGrades: StudentClassworkGradesSummary?,
    posts: List<StudentClassPost>,
    course: Course?,
    onOpenPost: (Long) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (course != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "OFFICIAL TERM GRADE (REGISTRAR)",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = course.gradeSymbol ?: course.finalGrade,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.primary,
                        )
                        course.remarks?.takeIf { it.isNotBlank() }?.let { rem ->
                            Text(
                                text = rem,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                    course.gradeOutcome?.takeIf { it.isNotBlank() }?.let { outcome ->
                        StatusPill(
                            text = outcome.replaceFirstChar { it.uppercaseChar() },
                            tone = if (outcome.equals("fail", ignoreCase = true)) StatusTone.Error else StatusTone.Success,
                        )
                    }
                }
            }
        }

        if (classworkGrades != null && !classworkGrades.enabled) {
            InfoNote("Classwork grade visibility is disabled by your instructor for this class.")
            return
        }

        if (classworkGrades != null) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = colors.primaryContainer.copy(alpha = 0.55f),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CLASSWORK STANDING (FORMATIVE)",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = classworkGrades.overallPercentage?.let { "${formatDecimalPlaces(it, 1)}%" } ?: "—",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimaryContainer,
                        )
                    }
                    classworkGrades.proposedGrade?.takeIf { it.isNotBlank() }?.let { proposed ->
                        StatusPill(text = "Est. $proposed", tone = StatusTone.Primary)
                    }
                }
            }

            if (classworkGrades.categories.isNotEmpty()) {
                GroupedCard {
                    classworkGrades.categories.forEachIndexed { idx, cat ->
                        if (idx > 0) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = cat.label, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "Weight ${formatDecimalPlaces(cat.weight, 0)}% · ${cat.gradedCount}/${cat.totalCount} graded",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = cat.percentage?.let { "${formatDecimalPlaces(it, 1)}%" } ?: "—",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primary,
                            )
                        }
                    }
                }
            }

            if (classworkGrades.items.isNotEmpty()) {
                Text(
                    text = "Graded & Pending Items",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                GroupedCard {
                    classworkGrades.items.forEachIndexed { idx, item ->
                        if (idx > 0) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenPost(item.postId) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val sub = buildString {
                                    append(item.type.label)
                                    item.categoryLabel?.takeIf { it.isNotBlank() }?.let { append(" · $it") }
                                    if (item.isExcused) append(" · Excused")
                                    else if (item.isLate) append(" · Late")
                                }
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            val itemPoints = item.points
                            val itemTotalPoints = item.totalPoints
                            val scoreText = when {
                                item.isExcused -> "Excused"
                                itemPoints != null && itemTotalPoints != null && itemTotalPoints > 0.0 -> {
                                    val pct = item.percentage ?: ((itemPoints / itemTotalPoints) * 100.0)
                                    "${formatDecimalPlaces(itemPoints, 1).removeSuffix(".0")} / ${formatDecimalPlaces(itemTotalPoints, 0)} · ${round(pct).toInt()}%"
                                }
                                itemPoints != null -> "${formatDecimalPlaces(itemPoints, 1).removeSuffix(".0")} pts"
                                else -> item.status.replaceFirstChar { it.uppercaseChar() }
                            }
                            Text(
                                text = scoreText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primary,
                            )
                        }
                    }
                }
            }
        } else {
            val gradedOrSubmittable = posts.filter { it.type.isSubmittable }
            if (gradedOrSubmittable.isEmpty()) {
                InfoNote("No classwork items yet for this class.")
            } else {
                GroupedCard {
                    gradedOrSubmittable.forEachIndexed { idx, post ->
                        if (idx > 0) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenPost(post.id) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = post.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = post.plainStatusLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = post.scoreAndPercentLabel() ?: (post.totalPoints?.let { "— / $it" } ?: "Ungraded"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ClassworkPostCard(
    post: StudentClassPost,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val subtitleAnnotated = remember(post.type, post.gradingCategoryLabel, colors.primary, colors.onSurfaceVariant) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = colors.primary)) {
                append(post.type.label)
            }
            post.gradingCategoryLabel?.takeIf { it.isNotBlank() }?.let { cat ->
                withStyle(SpanStyle(color = colors.onSurfaceVariant)) {
                    append(" · $cat")
                }
            }
        }
    }
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                IconBadge(
                    icon = post.type.icon(),
                    size = 36.dp,
                    containerColor = when (post.type) {
                        ClassPostType.Announcement -> colors.secondaryContainer
                        ClassPostType.Quiz -> colors.tertiaryContainer
                        else -> colors.primaryContainer
                    },
                    contentColor = when (post.type) {
                        ClassPostType.Announcement -> colors.onSecondaryContainer
                        ClassPostType.Quiz -> colors.onTertiaryContainer
                        else -> colors.onPrimaryContainer
                    },
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = subtitleAnnotated,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = post.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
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

            if (post.content.isNotBlank()) {
                Text(
                    text = post.content,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Surface teacher feedback directly on graded cards
            post.mySubmission?.feedback?.takeIf { it.isNotBlank() }?.let { fb ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.tertiaryContainer.copy(alpha = 0.55f),
                    contentColor = colors.onTertiaryContainer,
                ) {
                    Text(
                        text = "Feedback: \"$fb\"",
                        style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    )
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (post.dueAt != null || post.dueDate != null) {
                    val dueText = formatClassworkDueLabel(post.dueAt, post.dueDate, post.isOverdue)
                    StatusPill(
                        text = dueText,
                        tone = if (post.isOverdue && post.mySubmission?.isActiveTurnedIn != true) StatusTone.Error else StatusTone.Neutral,
                        icon = Icons.Outlined.Schedule,
                    )
                }
                StatusPill(
                    text = post.totalPoints?.let { "$it pts" } ?: "Ungraded",
                    tone = StatusTone.Neutral,
                )
                if (post.type.isSubmittable) {
                    val (label, tone) = submissionStatusBadge(post)
                    StatusPill(text = label, tone = tone)
                }
                if (post.commentsCount > 0) {
                    StatusPill(
                        text = "${post.commentsCount}",
                        tone = StatusTone.Neutral,
                        icon = Icons.AutoMirrored.Outlined.Comment,
                    )
                }
            }
        }
    }
}

private fun submissionStatusBadge(post: StudentClassPost): Pair<String, StatusTone> {
    val sub = post.mySubmission
    val label = post.plainStatusLabel
    return when {
        sub?.isExcused == true -> "Excused" to StatusTone.Primary
        sub?.isGraded == true -> {
            val score = post.scoreAndPercentLabel()
            (if (score != null) "Graded · $score" else "Graded") to StatusTone.Success
        }
        sub?.status == StudentSubmissionStatus.Returned -> "Returned" to StatusTone.Primary
        sub?.status == StudentSubmissionStatus.Submitted && sub.isLate -> "Late" to StatusTone.Warning
        sub?.status == StudentSubmissionStatus.Submitted -> "Turned in" to StatusTone.Success
        post.isSubmissionBlockedByDeadline -> "Missing (Closed)" to StatusTone.Error
        post.isOverdue -> "Missing" to StatusTone.Error
        else -> label to StatusTone.Warning
    }
}

private fun ClassPostType.icon(): ImageVector = when (this) {
    ClassPostType.Announcement -> Icons.Outlined.Campaign
    ClassPostType.Assignment -> Icons.AutoMirrored.Outlined.Assignment
    ClassPostType.Activity -> Icons.Outlined.TaskAlt
    ClassPostType.Quiz -> Icons.Outlined.Quiz
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AssignmentDetailSheet(
    post: StudentClassPost,
    institution: InstitutionBrandConfig,
    authToken: String?,
    isLive: Boolean,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit,
    onInspectError: (KoApiError) -> Unit,
    onSubmissionChanged: (StudentSubmission, String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val mediaPicker = rememberMediaPicker()
    val openDocument = rememberDocumentOpener()
    val platformActions = rememberPlatformActions()
    val appPreferences = LocalAppPreferences.current

    val existingSub = post.mySubmission
    val isUnsubmitted = existingSub?.status == StudentSubmissionStatus.Unsubmitted
    var answerText by rememberSaveable(post.id, isUnsubmitted) {
        val savedDraft = SubmissionDraftStore.getDraft(appPreferences, post.classId, post.id)
        mutableStateOf(
            when {
                savedDraft.isNotBlank() -> savedDraft
                isUnsubmitted -> existingSub?.content.orEmpty()
                else -> ""
            },
        )
    }
    var pinnedUrls by remember(post.id) { mutableStateOf(SubmissionDraftStore.getPinnedUrls(appPreferences)) }
    var quizAnswers by remember(post.id) { mutableStateOf<Map<String, String>>(emptyMap()) }
    var quizSubmitting by remember(post.id) { mutableStateOf(false) }
    var quizResult by remember(post.id) { mutableStateOf<StudentQuizAttemptResult?>(null) }
    var pickedFiles by remember(post.id) { mutableStateOf<List<PickedMediaFile>>(emptyList()) }
    var localError by remember(post.id) { mutableStateOf<String?>(null) }
    var localApiError by remember(post.id) { mutableStateOf<KoApiError?>(null) }
    var submitting by remember(post.id) { mutableStateOf(false) }
    var unsubmitting by remember(post.id) { mutableStateOf(false) }
    var showAttempts by remember(post.id) { mutableStateOf(false) }
    var downloadingUrl by remember(post.id) { mutableStateOf<String?>(null) }

    // Comments state
    var comments by remember(post.id) { mutableStateOf<List<ClassComment>>(emptyList()) }
    var commentsLoading by remember(post.id) { mutableStateOf(false) }
    var commentTab by remember(post.id) { mutableStateOf("class") }
    var commentDraft by remember(post.id) { mutableStateOf("") }
    var postingComment by remember(post.id) { mutableStateOf(false) }

    LaunchedEffect(post.id, isLive, authToken) {
        val token = authToken?.takeIf { isLive && it.isNotBlank() } ?: return@LaunchedEffect
        commentsLoading = true
        when (val res = fetchComments(institution.serverUrl, token, post.classId, post.id)) {
            is KoApiResult.Success -> comments = res.value
            is KoApiResult.Failure -> Unit
        }
        commentsLoading = false
    }

    fun addPickedFile(file: PickedMediaFile?) {
        if (file == null) return
        localError = null
        if (pickedFiles.size >= MAX_SUBMISSION_FILES) {
            localError = "You can attach up to $MAX_SUBMISSION_FILES files per submission."
            return
        }
        if (file.sizeBytes > KO_MAX_UPLOAD_BYTES) {
            localError = "\"${file.fileName}\" exceeds the 5 MB per-file limit."
            return
        }
        val nextTotal = pickedFiles.sumOf { it.sizeBytes } + file.sizeBytes
        if (nextTotal > MAX_SUBMISSION_TOTAL_BYTES) {
            localError = "Total attachments cannot exceed 25 MB."
            return
        }
        if (pickedFiles.any { it.fileName == file.fileName && it.sizeBytes == file.sizeBytes }) {
            return
        }
        pickedFiles = pickedFiles + file
    }

    fun handleAttachmentOpen(att: ClassAttachment) {
        if (att.isLink) {
            if (!platformActions.openExternalUri(att.url)) {
                onShowMessage("Could not open link: ${att.url}")
            }
            return
        }
        if (institution.isDemo) {
            onShowMessage("Attachment preview is available when connected to a live server.")
            return
        }
        val token = authToken?.takeIf { isLive && it.isNotBlank() }
        if (token == null) {
            onShowMessage("Sign in to your campus account to download attachments.")
            return
        }
        downloadingUrl = att.url
        scope.launch {
            when (val res = downloadStudentClassAttachment(institution.serverUrl, token, att.url, att.name)) {
                is KoApiResult.Success -> {
                    openDocument(res.value.fileName, res.value.mimeType, res.value.bytes) { err ->
                        onShowMessage(err)
                    }
                }
                is KoApiResult.Failure -> {
                    localError = res.message
                    localApiError = res.error
                }
            }
            downloadingUrl = null
        }
    }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusPill(text = post.type.label, tone = StatusTone.Primary)
                StatusPill(
                    text = post.totalPoints?.let { "$it pts" } ?: "Ungraded",
                    tone = StatusTone.Neutral,
                )
                if (post.type.isSubmittable) {
                    val (label, tone) = submissionStatusBadge(post)
                    StatusPill(text = label, tone = tone)
                }
            }

            Text(
                text = post.title,
                style = MaterialTheme.typography.headlineSmall,
            )

            if (post.topicTitle != null || post.gradingCategoryLabel != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    post.topicTitle?.let { StatusPill(text = it, tone = StatusTone.Neutral, icon = Icons.Outlined.Folder) }
                    post.gradingCategoryLabel?.let { StatusPill(text = it, tone = StatusTone.Neutral) }
                }
            }

            if (post.dueAt != null || post.dueDate != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = if (post.isOverdue && existingSub?.isActiveTurnedIn != true) colors.error else colors.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = formatClassworkDueLabel(post.dueAt, post.dueDate, post.isOverdue),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (post.isOverdue && existingSub?.isActiveTurnedIn != true) colors.error else colors.onSurfaceVariant,
                    )
                }
            }

            if (post.content.isNotBlank() || !post.instruction.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surfaceContainer,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (post.content.isNotBlank()) {
                            Text(
                                text = post.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurface,
                            )
                        }
                        post.instruction?.takeIf { it.isNotBlank() }?.let { instr ->
                            if (post.content.isNotBlank()) {
                                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                            }
                            Text(
                                text = "Instructions",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primary,
                            )
                            Text(
                                text = instr,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Rubric (read-only metadata)
            if (post.rubric.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Rubric",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    GroupedCard {
                        post.rubric.forEachIndexed { idx, criterion ->
                            if (idx > 0) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = criterion.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f),
                                    )
                                    criterion.points?.let { pts ->
                                        StatusPill(text = "$pts pts", tone = StatusTone.Neutral)
                                    }
                                }
                                criterion.description?.takeIf { it.isNotBlank() }?.let { desc ->
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                                criterion.levels.forEach { lvl ->
                                    Text(
                                        text = "• ${lvl.title}${lvl.points?.let { " ($it pts)" } ?: ""}${lvl.description?.let { " — $it" } ?: ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Post attachments (with offline Pin toggle)
            if (post.attachments.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Materials & attachments",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    post.attachments.forEach { att ->
                        val isPinned = att.url in pinnedUrls
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            AttachmentRowCard(
                                attachment = att,
                                downloading = downloadingUrl == att.url,
                                onClick = { handleAttachmentOpen(att) },
                            )
                            if (att.url.isNotBlank()) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    TextButton(
                                        onClick = {
                                            val nowPinned = SubmissionDraftStore.togglePinned(appPreferences, att.url)
                                            pinnedUrls = SubmissionDraftStore.getPinnedUrls(appPreferences)
                                            onShowMessage(if (nowPinned) "Pinned ${att.name} for offline quick access" else "Unpinned ${att.name}")
                                        },
                                    ) {
                                        Text(if (isPinned) "Pinned offline ✓" else "Pin for offline")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Interactive Auto-Graded Quiz Taker (when post contains structured quiz questions)
            if (post.quizQuestions.isNotEmpty() && (existingSub?.isActiveTurnedIn != true || quizResult != null)) {
                Surface(shape = RoundedCornerShape(18.dp), color = colors.secondaryContainer.copy(alpha = 0.4f)) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Interactive Auto-Graded Quiz (${post.quizQuestions.size} questions)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        if (quizResult == null) {
                            post.quizQuestions.forEachIndexed { idx, q ->
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("${idx + 1}. ${q.prompt} (${q.points} pt${if (q.points == 1) "" else "s"})", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    if (q.choices.isNotEmpty()) {
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            q.choices.forEach { choice ->
                                                KoMorphChip(
                                                    label = choice,
                                                    selected = quizAnswers[q.id] == choice,
                                                    onClick = { quizAnswers = quizAnswers + (q.id to choice) },
                                                )
                                            }
                                        }
                                    } else {
                                        KoTextField(
                                            value = quizAnswers[q.id].orEmpty(),
                                            onValueChange = { quizAnswers = quizAnswers + (q.id to it) },
                                            placeholder = "Type your short answer…",
                                        )
                                    }
                                }
                            }
                        }
                        quizResult?.let { res ->
                            Surface(shape = RoundedCornerShape(12.dp), color = colors.primaryContainer) {
                                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Score: ${res.earnedPoints}/${res.maxPoints} (${res.percent}%)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${res.correctCount} of ${res.totalQuestions} questions correct", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        if (isLive && !authToken.isNullOrBlank() && quizResult == null && !post.isSubmissionBlockedByDeadline) {
                            KoButton(
                                text = "Submit Quiz for Instant Grading",
                                loadingText = "Grading…",
                                loading = quizSubmitting,
                                enabled = !quizSubmitting && quizAnswers.isNotEmpty(),
                                onClick = {
                                    quizSubmitting = true
                                    scope.launch {
                                        when (val res = submitStudentQuizAttempt(institution.serverUrl, authToken, post.classId, post.id, quizAnswers)) {
                                            is KoApiResult.Success -> {
                                                quizResult = res.value
                                                val sub = res.value.submission
                                                if (sub != null) {
                                                    onSubmissionChanged(sub, res.value.message)
                                                } else {
                                                    onShowMessage(res.value.message)
                                                }
                                            }
                                            is KoApiResult.Failure -> localError = res.message
                                        }
                                        quizSubmitting = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            // Submission & Grade section for submittable posts
            if (post.type.isSubmittable) {
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))

                if (existingSub != null && existingSub.isActiveTurnedIn) {
                    SubmittedWorkSection(
                        post = post,
                        submission = existingSub,
                        downloadingUrl = downloadingUrl,
                        onOpenAttachment = ::handleAttachmentOpen,
                        canUnsubmit = post.canUnsubmitNow,
                        unsubmitting = unsubmitting,
                        onUnsubmit = {
                            localError = null
                            if (institution.isDemo) {
                                val nextAttempts = existingSub.attempts.ifEmpty {
                                    listOf(
                                        SubmissionAttempt(
                                            attemptNumber = existingSub.attemptNumber,
                                            content = existingSub.content,
                                            attachments = existingSub.attachments,
                                            status = StudentSubmissionStatus.Unsubmitted,
                                            submittedAt = existingSub.submittedAt,
                                            unsubmittedAt = "Just now",
                                        ),
                                    )
                                }
                                onSubmissionChanged(
                                    existingSub.copy(
                                        status = StudentSubmissionStatus.Unsubmitted,
                                        unsubmittedAt = "Just now",
                                        attempts = nextAttempts,
                                    ),
                                    "Submission unsubmitted — you can now edit and resubmit.",
                                )
                                return@SubmittedWorkSection
                            }
                            val token = authToken?.takeIf { isLive && it.isNotBlank() } ?: return@SubmittedWorkSection
                            unsubmitting = true
                            scope.launch {
                                when (val res = unsubmitSubmission(institution.serverUrl, token, post.classId, post.id)) {
                                    is KoApiResult.Success -> {
                                        unsubmitting = false
                                        onSubmissionChanged(res.value.submission, res.value.message)
                                    }
                                    is KoApiResult.Failure -> {
                                        unsubmitting = false
                                        localError = res.message
                                        localApiError = res.error
                                    }
                                }
                            }
                        },
                    )
                } else {
                    if (isUnsubmitted) {
                        InfoNote("Your previous submission (Attempt #${existingSub?.attemptNumber ?: 1}) was unsubmitted. Edit your work below and resubmit.")
                    }

                    if (post.isSubmissionBlockedByDeadline) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.errorContainer,
                            contentColor = colors.onErrorContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Outlined.ErrorOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "Submissions closed — the deadline for this assignment has passed.",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    } else if (post.canSubmit || isUnsubmitted) {
                        if (post.willMarkLateOnSubmit) {
                            InfoNote(
                                text = "This work is past its due date. Submitting now will be marked as late.",
                            )
                        }

                        Text(
                            text = if (isUnsubmitted) "Resubmit your work" else "Your submission",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )

                        KoTextField(
                            value = answerText,
                            onValueChange = {
                                answerText = it
                                localError = null
                                SubmissionDraftStore.saveDraft(appPreferences, post.classId, post.id, it)
                            },
                            label = "Answer or notes (auto-saved draft)",
                            placeholder = "Type your response or notes for your instructor…",
                            singleLine = false,
                            minLines = 3,
                            maxLines = 8,
                            enabled = !submitting,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            KoButton(
                                text = "Attach file",
                                onClick = {
                                    mediaPicker.pickDocument(
                                        imageOnly = false,
                                        onResult = ::addPickedFile,
                                        onError = { msg -> localError = msg },
                                    )
                                },
                                variant = KoButtonVariant.Tonal,
                                size = KoButtonSize.Small,
                                leadingIcon = Icons.Outlined.UploadFile,
                                enabled = !submitting && pickedFiles.size < MAX_SUBMISSION_FILES,
                                modifier = Modifier.weight(1f),
                            )
                            KoButton(
                                text = "Gallery",
                                onClick = {
                                    mediaPicker.pickPhotoFromGallery(
                                        onResult = ::addPickedFile,
                                        onError = { msg -> localError = msg },
                                    )
                                },
                                variant = KoButtonVariant.Subtle,
                                size = KoButtonSize.Small,
                                leadingIcon = Icons.Outlined.PhotoLibrary,
                                enabled = !submitting && pickedFiles.size < MAX_SUBMISSION_FILES,
                            )
                            KoButton(
                                text = "Camera",
                                onClick = {
                                    mediaPicker.capturePhotoWithCamera(
                                        onResult = ::addPickedFile,
                                        onError = { msg -> localError = msg },
                                    )
                                },
                                variant = KoButtonVariant.Subtle,
                                size = KoButtonSize.Small,
                                leadingIcon = Icons.Outlined.PhotoCamera,
                                enabled = !submitting && pickedFiles.size < MAX_SUBMISSION_FILES,
                            )
                        }

                        Text(
                            text = "Up to $MAX_SUBMISSION_FILES files · 5 MB max per file · 25 MB total",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )

                        AnimatedVisibility(visible = pickedFiles.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                pickedFiles.forEachIndexed { idx, file ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(14.dp),
                                        color = colors.surfaceContainerHigh,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.AttachFile,
                                                contentDescription = null,
                                                tint = colors.primary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = file.fileName,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = file.formattedSize,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.onSurfaceVariant,
                                                )
                                            }
                                            IconButton(
                                                onClick = {
                                                    pickedFiles = pickedFiles.filterIndexed { i, _ -> i != idx }
                                                },
                                                enabled = !submitting,
                                                modifier = Modifier.size(28.dp),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Close,
                                                    contentDescription = "Remove ${file.fileName}",
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (!localError.isNullOrBlank()) {
                            KoErrorBanner(
                                message = localError!!,
                                apiError = localApiError,
                                onInspectDetails = localApiError?.let { err -> { onInspectError(err) } },
                            )
                        }

                        KoButton(
                            text = if (isUnsubmitted) "Resubmit work" else "Turn in work",
                            loadingText = "Submitting…",
                            loading = submitting,
                            enabled = !submitting,
                            onClick = {
                                val trimmedContent = answerText.trim()
                                if (trimmedContent.isEmpty() && pickedFiles.isEmpty()) {
                                    localError = "Enter an answer or attach at least one file before submitting."
                                    localApiError = null
                                    return@KoButton
                                }
                                localError = null
                                localApiError = null
                                if (institution.isDemo) {
                                    val nextNum = (existingSub?.attemptNumber ?: 0) + 1
                                    val newAtts = pickedFiles.map { f ->
                                        ClassAttachment(name = f.fileName, url = "", kind = "file")
                                    }
                                    val demoSub = StudentSubmission(
                                        id = existingSub?.id ?: (post.id * 10L + 1L),
                                        content = trimmedContent.ifEmpty { null },
                                        status = StudentSubmissionStatus.Submitted,
                                        isLate = post.willMarkLateOnSubmit,
                                        submittedAt = "Just now",
                                        attachments = newAtts,
                                        attemptNumber = nextNum,
                                        attempts = listOf(
                                            SubmissionAttempt(
                                                attemptNumber = nextNum,
                                                content = trimmedContent.ifEmpty { null },
                                                attachments = newAtts,
                                                status = StudentSubmissionStatus.Submitted,
                                                isLate = post.willMarkLateOnSubmit,
                                                submittedAt = "Just now",
                                            ),
                                        ) + existingSub?.attempts.orEmpty(),
                                    )
                                    onSubmissionChanged(demoSub, "Work turned in")
                                    return@KoButton
                                }
                                val token = authToken?.takeIf { isLive && it.isNotBlank() }
                                if (token == null) {
                                    localError = "Sign in to your campus account before submitting."
                                    return@KoButton
                                }
                                submitting = true
                                scope.launch {
                                    when (
                                        val res = submitStudentAssignment(
                                            serverUrl = institution.serverUrl,
                                            bearerToken = token,
                                            classId = post.classId,
                                            postId = post.id,
                                            content = trimmedContent.ifEmpty { null },
                                            attachments = pickedFiles,
                                        )
                                    ) {
                                        is KoApiResult.Success -> {
                                            submitting = false
                                            SubmissionDraftStore.clearDraft(appPreferences, post.classId, post.id)
                                            onSubmissionChanged(res.value.submission, res.value.message)
                                        }
                                        is KoApiResult.Failure -> {
                                            submitting = false
                                            localError = res.message
                                            localApiError = res.error
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                if (!localError.isNullOrBlank() && existingSub?.isActiveTurnedIn == true) {
                    KoErrorBanner(
                        message = localError!!,
                        apiError = localApiError,
                        onInspectDetails = localApiError?.let { err -> { onInspectError(err) } },
                    )
                }

                // Attempt History
                val attempts = existingSub?.attempts.orEmpty()
                if (attempts.isNotEmpty()) {
                    Surface(
                        onClick = { showAttempts = !showAttempts },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceContainerHigh,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(18.dp), tint = colors.primary)
                            Text(
                                text = "Attempt history (${attempts.size})",
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                imageVector = if (showAttempts) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = null,
                            )
                        }
                    }
                    AnimatedVisibility(visible = showAttempts) {
                        GroupedCard {
                            attempts.forEachIndexed { idx, att ->
                                if (idx > 0) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                                Column(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "Attempt #${att.attemptNumber} · ${att.status.label}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        att.points?.let { pts ->
                                            StatusPill(text = "${formatDecimalPlaces(pts, 1).removeSuffix(".0")} pts", tone = StatusTone.Success)
                                        }
                                    }
                                    att.submittedAt?.let {
                                        Text(
                                            text = "Submitted ${formatCompactIsoTimestamp(it)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                    att.content?.takeIf { it.isNotBlank() }?.let {
                                        Text(text = it, style = MaterialTheme.typography.bodySmall)
                                    }
                                    att.feedback?.takeIf { it.isNotBlank() }?.let {
                                        Text(
                                            text = "Feedback: $it",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Class & Private Comments
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
            StudentPostCommentsSection(
                post = post,
                comments = comments,
                loading = commentsLoading,
                selectedTab = commentTab,
                onSelectTab = { commentTab = it },
                draft = commentDraft,
                onDraftChange = { commentDraft = it },
                posting = postingComment,
                onSend = {
                    val body = commentDraft.trim()
                    if (body.isEmpty() || postingComment) return@StudentPostCommentsSection
                    if (institution.isDemo) {
                        val nextId = (comments.maxOfOrNull { it.id } ?: 0L) + 1L
                        comments = comments + ClassComment(
                            id = nextId,
                            classId = post.classId,
                            classPostId = post.id,
                            authorName = "You",
                            authorRole = "student",
                            visibility = commentTab,
                            body = body,
                            canDelete = true,
                            createdAt = "Just now",
                        )
                        commentDraft = ""
                        return@StudentPostCommentsSection
                    }
                    val token = authToken?.takeIf { isLive && it.isNotBlank() } ?: return@StudentPostCommentsSection
                    postingComment = true
                    scope.launch {
                        when (val res = postComment(institution.serverUrl, token, post.classId, post.id, body, visibility = commentTab)) {
                            is KoApiResult.Success -> {
                                comments = comments + res.value
                                commentDraft = ""
                            }
                            is KoApiResult.Failure -> {
                                localError = res.message
                                localApiError = res.error
                            }
                        }
                        postingComment = false
                    }
                },
                onDelete = { comment ->
                    if (institution.isDemo) {
                        comments = comments.filterNot { it.id == comment.id }
                        return@StudentPostCommentsSection
                    }
                    val token = authToken?.takeIf { isLive && it.isNotBlank() } ?: return@StudentPostCommentsSection
                    scope.launch {
                        when (val res = deleteComment(institution.serverUrl, token, post.classId, post.id, comment.id)) {
                            is KoApiResult.Success -> comments = comments.filterNot { it.id == comment.id }
                            is KoApiResult.Failure -> onShowMessage(res.message)
                        }
                    }
                },
            )
        }
    }
}

@Composable
private fun SubmittedWorkSection(
    post: StudentClassPost,
    submission: StudentSubmission,
    downloadingUrl: String?,
    onOpenAttachment: (ClassAttachment) -> Unit,
    canUnsubmit: Boolean,
    unsubmitting: Boolean,
    onUnsubmit: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Your submission · Attempt #${submission.attemptNumber}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            StatusPill(
                text = if (submission.isExcused) "Excused" else submission.status.label,
                tone = if (submission.isGraded) StatusTone.Success else StatusTone.Primary,
                icon = Icons.Outlined.CheckCircle,
            )
            if (submission.isLate) {
                StatusPill(text = "Late", tone = StatusTone.Warning)
            }
        }

        if (submission.isGraded || !submission.feedback.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.tertiaryContainer,
                contentColor = colors.onTertiaryContainer,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Grade,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Grade & feedback",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        post.scoreAndPercentLabel()?.let { score ->
                            Text(
                                text = score,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum",
                                ),
                            )
                        }
                    }
                    submission.gradedAt?.takeIf { it.isNotBlank() }?.let { gradedAt ->
                        Text(
                            text = "Graded ${formatCompactIsoTimestamp(gradedAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onTertiaryContainer.copy(alpha = 0.8f),
                        )
                    }
                    submission.feedback?.takeIf { it.isNotBlank() }?.let { fb ->
                        Text(
                            text = fb,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    if (submission.rubricScores.isNotEmpty()) {
                        HorizontalDivider(color = colors.onTertiaryContainer.copy(alpha = 0.15f))
                        submission.rubricScores.forEach { rs ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = buildString {
                                        append(rs.title.ifBlank { "Criterion #${rs.criterionIndex + 1}" })
                                        rs.levelTitle?.takeIf { it.isNotBlank() }?.let { append(" ($it)") }
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = rs.maxPoints?.let { "${formatDecimalPlaces(rs.points, 1).removeSuffix(".0")} / ${formatDecimalPlaces(it, 0)}" }
                                        ?: formatDecimalPlaces(rs.points, 1).removeSuffix(".0"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = colors.surfaceContainer,
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                submission.submittedAt?.takeIf { it.isNotBlank() }?.let { ts ->
                    Text(
                        text = "Turned in ${formatCompactIsoTimestamp(ts)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                submission.content?.takeIf { it.isNotBlank() }?.let { text ->
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                if (submission.attachments.isNotEmpty()) {
                    submission.attachments.forEach { att ->
                        AttachmentRowCard(
                            attachment = att,
                            downloading = downloadingUrl == att.url,
                            onClick = { onOpenAttachment(att) },
                        )
                    }
                }
                if (canUnsubmit) {
                    Spacer(Modifier.height(4.dp))
                    KoButton(
                        text = "Unsubmit to edit",
                        loadingText = "Unsubmitting…",
                        loading = unsubmitting,
                        enabled = !unsubmitting,
                        onClick = onUnsubmit,
                        variant = KoButtonVariant.Tonal,
                        size = KoButtonSize.Small,
                        leadingIcon = Icons.Outlined.Undo,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun StudentPostCommentsSection(
    post: StudentClassPost,
    comments: List<ClassComment>,
    loading: Boolean,
    selectedTab: String,
    onSelectTab: (String) -> Unit,
    draft: String,
    onDraftChange: (String) -> Unit,
    posting: Boolean,
    onSend: () -> Unit,
    onDelete: (ClassComment) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val visibleComments = remember(comments, selectedTab) {
        comments.filter { it.visibility.equals(selectedTab, ignoreCase = true) }
    }
    val classCount = comments.count { !it.isPrivate }
    val privateCount = comments.count { it.isPrivate }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Comments",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KoMorphChip(
                label = "Class comments",
                selected = selectedTab == "class",
                count = classCount,
                onClick = { onSelectTab("class") },
            )
            if (post.type.isSubmittable) {
                KoMorphChip(
                    label = "Private to teacher",
                    selected = selectedTab == "private",
                    count = privateCount,
                    icon = Icons.Outlined.Lock,
                    onClick = { onSelectTab("private") },
                )
            }
        }

        if (loading && comments.isEmpty()) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        } else if (visibleComments.isEmpty()) {
            Text(
                text = if (selectedTab == "private") {
                    "No private messages with your instructor yet."
                } else {
                    "No class comments yet."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                visibleComments.forEach { comment ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (comment.isPrivate) colors.secondaryContainer.copy(alpha = 0.5f) else colors.surfaceContainer,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = comment.authorName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    if (comment.authorRole.equals("faculty", ignoreCase = true) ||
                                        comment.authorRole.equals("teacher", ignoreCase = true)
                                    ) {
                                        StatusPill(text = "Instructor", tone = StatusTone.Primary)
                                    }
                                    comment.createdAt?.takeIf { it.isNotBlank() }?.let { ts ->
                                        Text(
                                            text = formatCompactIsoTimestamp(ts),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                }
                                Text(
                                    text = comment.body,
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            if (comment.canDelete) {
                                IconButton(
                                    onClick = { onDelete(comment) },
                                    modifier = Modifier.size(28.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Delete comment",
                                        modifier = Modifier.size(16.dp),
                                        tint = colors.error,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            KoTextField(
                value = draft,
                onValueChange = onDraftChange,
                placeholder = if (selectedTab == "private") "Private note to instructor…" else "Add a class comment…",
                singleLine = true,
                enabled = !posting,
                modifier = Modifier.weight(1f),
            )
            IconButton(
                onClick = onSend,
                enabled = !posting && draft.isNotBlank(),
            ) {
                if (posting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.Send,
                        contentDescription = "Send comment",
                        tint = if (draft.isNotBlank()) colors.primary else colors.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun AttachmentRowCard(
    attachment: ClassAttachment,
    downloading: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        enabled = !downloading,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerHigh,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = SquircleShape,
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (attachment.isLink) Icons.Outlined.Link else Icons.Outlined.Description,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = attachment.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (attachment.isLink) "Open external link" else "Tap to download & open",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                )
            }
            if (downloading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Icon(
                    imageVector = if (attachment.isLink) Icons.AutoMirrored.Outlined.OpenInNew else Icons.Outlined.Download,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
