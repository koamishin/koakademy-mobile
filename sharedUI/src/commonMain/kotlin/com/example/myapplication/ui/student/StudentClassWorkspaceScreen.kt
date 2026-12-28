package com.example.myapplication.ui.student

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.TaskAlt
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myapplication.portal.ClassAttachment
import com.example.myapplication.portal.ClassPostType
import com.example.myapplication.portal.Course
import com.example.myapplication.portal.SampleStudentClasswork
import com.example.myapplication.portal.StudentClassPost
import com.example.myapplication.portal.StudentClassWorkspace
import com.example.myapplication.portal.StudentPortalData
import com.example.myapplication.portal.StudentSubmission
import com.example.myapplication.portal.StudentSubmissionStatus
import com.example.myapplication.portal.formatClassworkDueLabel
import com.example.myapplication.portal.formatCompactIsoTimestamp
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
import com.example.myapplication.ui.components.KoSubScreenHeader
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.downloadStudentClassAttachment
import com.example.myapplication.ui.fetchStudentClassWorkspace
import com.example.myapplication.ui.formatFileSizeLabel
import com.example.myapplication.ui.portal.GroupedCard
import com.example.myapplication.ui.portal.HeroCard
import com.example.myapplication.ui.portal.IconBadge
import com.example.myapplication.ui.portal.InfoNote
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.rememberDocumentOpener
import com.example.myapplication.ui.rememberMediaPicker
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.submitStudentAssignment
import com.example.myapplication.ui.theme.SquircleShape
import kotlinx.coroutines.launch

private const val MAX_SUBMISSION_FILES = 5
private const val MAX_SUBMISSION_TOTAL_BYTES: Long = 25L * 1024L * 1024L

private enum class ClassworkFilter(val label: String, val type: ClassPostType?) {
    All("All", null),
    Assignments("Assignments", ClassPostType.Assignment),
    Announcements("Announcements", ClassPostType.Announcement),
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
    var filterName by rememberSaveable(classId) { mutableStateOf(ClassworkFilter.All.name) }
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
            is KoApiResult.Success -> {
                workspace = res.value
            }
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
        if (loaded.posts.any { it.id == targetId }) {
            selectedPostId = targetId
            onConsumeInitialPostId()
        }
    }

    val activeFilter = ClassworkFilter.entries.firstOrNull { it.name == filterName } ?: ClassworkFilter.All
    val posts = workspace?.posts.orEmpty()
    val filteredPosts = remember(posts, activeFilter) {
        if (activeFilter.type == null) posts else posts.filter { it.type == activeFilter.type }
    }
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
                        val pending = posts.count { it.type.isSubmittable && it.mySubmission == null }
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
                                text = "Loading class stream…",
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

                // Filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ClassworkFilter.entries.forEach { filter ->
                        val count = if (filter.type == null) {
                            posts.size
                        } else {
                            posts.count { it.type == filter.type }
                        }
                        KoMorphChip(
                            label = filter.label,
                            selected = filter == activeFilter,
                            count = count,
                            onClick = { filterName = filter.name },
                        )
                    }
                }

                if (!loading && filteredPosts.isEmpty()) {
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
                                text = if (posts.isEmpty()) "No classwork posted yet" else "No ${activeFilter.label.lowercase()} yet",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "New announcements, assignments, activities, and quizzes from your instructor will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        filteredPosts.forEach { post ->
                            ClassworkPostCard(
                                post = post,
                                onClick = { selectedPostId = post.id },
                            )
                        }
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
            onSubmitted = { submitted ->
                if (!isLive) {
                    val current = workspace
                    if (current != null) {
                        val updatedPosts = current.posts.map { p ->
                            if (p.id == post.id) {
                                p.copy(canSubmit = false, mySubmission = submitted)
                            } else {
                                p
                            }
                        }
                        workspace = current.copy(
                            classInfo = current.classInfo.copy(
                                pendingAssignmentsCount = updatedPosts.count { it.type.isSubmittable && it.mySubmission == null },
                            ),
                            posts = updatedPosts,
                        )
                    }
                } else {
                    refreshNonce++
                }
                onSubmissionSuccess()
                scope.launch { snackbarHostState.showSnackbar("Assignment submitted") }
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

@Composable
private fun ClassworkPostCard(
    post: StudentClassPost,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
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
                        text = post.type.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primary,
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (post.dueAt != null || post.dueDate != null) {
                    val dueText = formatClassworkDueLabel(post.dueAt, post.dueDate, post.isOverdue)
                    StatusPill(
                        text = dueText,
                        tone = if (post.isOverdue && post.mySubmission == null) StatusTone.Error else StatusTone.Neutral,
                        icon = Icons.Outlined.Schedule,
                    )
                }
                post.totalPoints?.let { pts ->
                    StatusPill(
                        text = "$pts pts",
                        tone = StatusTone.Neutral,
                    )
                }
                if (post.type.isSubmittable) {
                    val (label, tone) = submissionStatusBadge(post)
                    StatusPill(text = label, tone = tone)
                }
            }
        }
    }
}

private fun submissionStatusBadge(post: StudentClassPost): Pair<String, StatusTone> {
    val sub = post.mySubmission
    return when {
        sub == null && post.isSubmissionBlockedByDeadline -> "Closed" to StatusTone.Error
        sub == null -> "Not submitted" to StatusTone.Warning
        sub.isGraded -> {
            val score = post.scoreLabel()
            (if (score != null) "Graded · $score" else "Graded") to StatusTone.Success
        }
        sub.isLate -> "Submitted late" to StatusTone.Warning
        sub.status == StudentSubmissionStatus.Returned -> "Returned" to StatusTone.Primary
        else -> "Submitted" to StatusTone.Success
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
    onSubmitted: (StudentSubmission) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val mediaPicker = rememberMediaPicker()
    val openDocument = rememberDocumentOpener()
    val platformActions = rememberPlatformActions()

    var answerText by rememberSaveable(post.id) { mutableStateOf("") }
    var pickedFiles by remember(post.id) { mutableStateOf<List<PickedMediaFile>>(emptyList()) }
    var localError by remember(post.id) { mutableStateOf<String?>(null) }
    var localApiError by remember(post.id) { mutableStateOf<KoApiError?>(null) }
    var submitting by remember(post.id) { mutableStateOf(false) }
    var downloadingUrl by remember(post.id) { mutableStateOf<String?>(null) }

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
                post.totalPoints?.let { pts ->
                    StatusPill(text = "$pts pts", tone = StatusTone.Neutral)
                }
                if (post.type.isSubmittable) {
                    val (label, tone) = submissionStatusBadge(post)
                    StatusPill(text = label, tone = tone)
                }
            }

            Text(
                text = post.title,
                style = MaterialTheme.typography.headlineSmall,
            )

            if (post.dueAt != null || post.dueDate != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = if (post.isOverdue && post.mySubmission == null) colors.error else colors.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = formatClassworkDueLabel(post.dueAt, post.dueDate, post.isOverdue),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (post.isOverdue && post.mySubmission == null) colors.error else colors.onSurfaceVariant,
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

            // Post attachments
            if (post.attachments.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Materials & attachments",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    post.attachments.forEach { att ->
                        AttachmentRowCard(
                            attachment = att,
                            downloading = downloadingUrl == att.url,
                            onClick = { handleAttachmentOpen(att) },
                        )
                    }
                }
            }

            // Submission & Grade section for submittable posts
            if (post.type.isSubmittable) {
                val submission = post.mySubmission
                if (submission != null) {
                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                    SubmittedWorkSection(
                        post = post,
                        submission = submission,
                        downloadingUrl = downloadingUrl,
                        onOpenAttachment = ::handleAttachmentOpen,
                    )
                } else {
                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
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
                    } else if (post.canSubmit) {
                        if (post.willMarkLateOnSubmit) {
                            InfoNote(
                                text = "This assignment is past its due date. Submitting now will be marked as late.",
                            )
                        }

                        Text(
                            text = "Your submission",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )

                        KoTextField(
                            value = answerText,
                            onValueChange = {
                                answerText = it
                                localError = null
                            },
                            label = "Answer or notes",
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
                            text = "Submit assignment",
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
                                    val demoSub = StudentSubmission(
                                        id = post.id * 10L + 1L,
                                        content = trimmedContent.ifEmpty { null },
                                        status = StudentSubmissionStatus.Submitted,
                                        isLate = post.willMarkLateOnSubmit,
                                        submittedAt = "Just now",
                                        attachments = pickedFiles.map { f ->
                                            ClassAttachment(
                                                name = f.fileName,
                                                url = "",
                                                kind = "file",
                                            )
                                        },
                                    )
                                    onSubmitted(demoSub)
                                    return@KoButton
                                }
                                val token = authToken?.takeIf { isLive && it.isNotBlank() }
                                if (token == null) {
                                    localError = "Sign in to your campus account before submitting assignments."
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
                                            onSubmitted(res.value.submission)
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
            }
        }
    }
}

@Composable
private fun SubmittedWorkSection(
    post: StudentClassPost,
    submission: StudentSubmission,
    downloadingUrl: String?,
    onOpenAttachment: (ClassAttachment) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Your submission",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            StatusPill(
                text = submission.status.label,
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
                        post.scoreLabel()?.let { score ->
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
                        text = "Submitted ${formatCompactIsoTimestamp(ts)}",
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
