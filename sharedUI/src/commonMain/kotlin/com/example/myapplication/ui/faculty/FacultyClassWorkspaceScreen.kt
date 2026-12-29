package com.example.myapplication.ui.faculty

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.Comment
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Grade
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Sync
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.myapplication.portal.ClassAttachment
import com.example.myapplication.portal.ClassComment
import com.example.myapplication.portal.ClassGradingCategory
import com.example.myapplication.portal.ClassGradingConfig
import com.example.myapplication.portal.ClassGradingScoreMode
import com.example.myapplication.portal.ClassPostType
import com.example.myapplication.portal.ClassTopic
import com.example.myapplication.portal.ClassworkGradebookMatrix
import com.example.myapplication.portal.FacultyClassPost
import com.example.myapplication.portal.FacultyPostSubmissionsPayload
import com.example.myapplication.portal.FacultyPostUpsertRequest
import com.example.myapplication.portal.FacultySection
import com.example.myapplication.portal.FacultySubmissionItem
import com.example.myapplication.portal.GradeSyncPreview
import com.example.myapplication.portal.OfflineMutationKind
import com.example.myapplication.portal.RosterStudent
import com.example.myapplication.portal.StudentGradingPolicy
import com.example.myapplication.portal.StudentSubmissionStatus
import com.example.myapplication.portal.ClassRubricCriterion
import com.example.myapplication.portal.ClassRubricLevel
import com.example.myapplication.portal.QuizQuestionSpec
import com.example.myapplication.portal.SubmissionRubricScore
import com.example.myapplication.ui.cloneFacultyClassBlueprint
import com.example.myapplication.portal.collegeStandardPresetCategories
import com.example.myapplication.portal.depedShsPresetCategories
import com.example.myapplication.portal.facultySubmissionGradeMutationPayload
import com.example.myapplication.portal.formatClassworkDueLabel
import com.example.myapplication.portal.formatCompactIsoTimestamp
import com.example.myapplication.portal.formatDecimalPlaces
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.ui.KO_MAX_UPLOAD_BYTES
import com.example.myapplication.ui.KoApiError
import com.example.myapplication.ui.KoApiResult
import com.example.myapplication.ui.KoErrorCategory
import com.example.myapplication.ui.LocalOfflineMutationQueue
import com.example.myapplication.ui.PickedMediaFile
import com.example.myapplication.ui.PlatformBackHandler
import com.example.myapplication.ui.commitFacultyGradeSync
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
import com.example.myapplication.ui.components.KoSwitchRow
import com.example.myapplication.ui.components.KoTextField
import com.example.myapplication.ui.createFacultyClassPost
import com.example.myapplication.ui.createFacultyClassTopic
import com.example.myapplication.ui.deleteFacultyClassPost
import com.example.myapplication.ui.deleteFacultyClassTopic
import com.example.myapplication.ui.deleteFacultyComment
import com.example.myapplication.ui.downloadFacultyClassAttachment
import com.example.myapplication.ui.fetchFacultyClassPosts
import com.example.myapplication.ui.fetchFacultyClassTopics
import com.example.myapplication.ui.fetchFacultyClassworkGradebook
import com.example.myapplication.ui.fetchFacultyComments
import com.example.myapplication.ui.fetchFacultyGradingSetup
import com.example.myapplication.ui.fetchFacultyPostSubmissions
import com.example.myapplication.ui.gradeFacultySubmission
import com.example.myapplication.ui.portal.AppAvatar
import com.example.myapplication.ui.portal.GroupedCard
import com.example.myapplication.ui.portal.HeroCard
import com.example.myapplication.ui.portal.IconBadge
import com.example.myapplication.ui.portal.InfoNote
import com.example.myapplication.ui.portal.StatTile
import com.example.myapplication.ui.portal.StatusPill
import com.example.myapplication.ui.portal.StatusTone
import com.example.myapplication.ui.postFacultyComment
import com.example.myapplication.ui.previewFacultyGradeSync
import com.example.myapplication.ui.rememberDocumentOpener
import com.example.myapplication.ui.rememberMediaPicker
import com.example.myapplication.ui.rememberPlatformActions
import com.example.myapplication.ui.reorderFacultyClassTopics
import com.example.myapplication.ui.submitFacultyClassGrades
import com.example.myapplication.ui.theme.SquircleShape
import com.example.myapplication.ui.updateFacultyClassPost
import com.example.myapplication.ui.updateFacultyClassTopic
import com.example.myapplication.ui.updateFacultyGradingSetup
import kotlinx.coroutines.launch
import kotlin.math.abs

private enum class FacultyWorkspaceTab(val label: String) {
    Stream("Stream"),
    Classwork("Classwork"),
    Grades("Grades"),
}

private enum class FacultyGradesSubTab(val label: String) {
    Official("Official Term"),
    Gradebook("Classwork Gradebook"),
    Setup("Grading Setup"),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FacultyClassWorkspaceScreen(
    section: FacultySection,
    siblingSections: List<FacultySection> = emptyList(),
    institution: InstitutionBrandConfig,
    authToken: String?,
    initialPostId: Long? = null,
    onConsumeInitialPostId: () -> Unit = {},
    onSaveEnrollmentGrade: ((section: FacultySection, student: RosterStudent, components: Map<String, Double?>, average: Double?, gradeSymbol: String?, remarks: String?, onResult: (Result<String>) -> Unit) -> Unit)? = null,
    onPortalDataChanged: () -> Unit = {},
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshState = rememberPullToRefreshState()
    val platformActions = rememberPlatformActions()

    val classId = section.classId ?: 0L
    val isDemo = institution.isDemo || classId <= 0L
    val isLive = !isDemo && institution.serverUrl.isNotBlank() && !authToken.isNullOrBlank()

    var activeTabName by rememberSaveable(classId) { mutableStateOf(FacultyWorkspaceTab.Classwork.name) }
    var gradesSubTabName by rememberSaveable(classId) {
        mutableStateOf(
            if (section.isShs) FacultyGradesSubTab.Gradebook.name else FacultyGradesSubTab.Official.name,
        )
    }

    var posts by remember(classId) { mutableStateOf<List<FacultyClassPost>>(emptyList()) }
    var topics by remember(classId) { mutableStateOf<List<ClassTopic>>(emptyList()) }
    var gradingConfig by remember(classId, section.isShs) {
        mutableStateOf(
            ClassGradingConfig(
                presetKey = if (section.isShs) "deped_shs" else "college_standard",
                categories = if (section.isShs) depedShsPresetCategories() else collegeStandardPresetCategories(),
            ),
        )
    }
    var gradebook by remember(classId) { mutableStateOf<ClassworkGradebookMatrix?>(null) }

    var loading by remember(classId) { mutableStateOf(isLive) }
    var errorMessage by remember(classId) { mutableStateOf<String?>(null) }
    var apiError by remember(classId) { mutableStateOf<KoApiError?>(null) }
    var inspectedError by remember { mutableStateOf<KoApiError?>(null) }
    var refreshNonce by remember { mutableIntStateOf(0) }

    // Active sheets
    var composerPost by remember { mutableStateOf<FacultyClassPost?>(null) }
    var showCreateComposer by remember { mutableStateOf(false) }
    var showTopicManager by remember { mutableStateOf(false) }
    var reviewPost by remember { mutableStateOf<FacultyClassPost?>(null) }
    var commentsPost by remember { mutableStateOf<FacultyClassPost?>(null) }
    var showSyncSheet by remember { mutableStateOf(false) }
    var showCloneBlueprintSheet by remember { mutableStateOf(false) }
    var editingStudent by remember { mutableStateOf<RosterStudent?>(null) }

    PlatformBackHandler(enabled = true) {
        when {
            showSyncSheet -> showSyncSheet = false
            commentsPost != null -> commentsPost = null
            reviewPost != null -> reviewPost = null
            showTopicManager -> showTopicManager = false
            showCreateComposer || composerPost != null -> {
                showCreateComposer = false
                composerPost = null
            }
            else -> onBack()
        }
    }

    LaunchedEffect(classId, isLive, authToken, institution.serverUrl, refreshNonce) {
        if (!isLive) {
            loading = false
            return@LaunchedEffect
        }
        val token = authToken!!
        loading = true
        errorMessage = null
        apiError = null

        when (val res = fetchFacultyClassPosts(institution.serverUrl, token, classId)) {
            is KoApiResult.Success -> posts = res.value
            is KoApiResult.Failure -> {
                errorMessage = res.message
                apiError = res.error
            }
        }
        when (val res = fetchFacultyClassTopics(institution.serverUrl, token, classId)) {
            is KoApiResult.Success -> topics = res.value.sortedBy { it.sortOrder }
            is KoApiResult.Failure -> Unit
        }
        when (val res = fetchFacultyGradingSetup(institution.serverUrl, token, classId)) {
            is KoApiResult.Success -> gradingConfig = res.value
            is KoApiResult.Failure -> Unit
        }
        when (val res = fetchFacultyClassworkGradebook(institution.serverUrl, token, classId)) {
            is KoApiResult.Success -> gradebook = res.value
            is KoApiResult.Failure -> Unit
        }
        loading = false
    }

    LaunchedEffect(initialPostId, posts) {
        val targetId = initialPostId ?: return@LaunchedEffect
        val found = posts.firstOrNull { it.id == targetId } ?: return@LaunchedEffect
        if (found.type.isSubmittable) {
            reviewPost = found
        } else {
            commentsPost = found
        }
        onConsumeInitialPostId()
    }

    val activeTab = FacultyWorkspaceTab.entries.firstOrNull { it.name == activeTabName } ?: FacultyWorkspaceTab.Classwork
    val activeGradesSubTab = FacultyGradesSubTab.entries.firstOrNull { it.name == gradesSubTabName }
        ?: FacultyGradesSubTab.Official

    Scaffold(
        containerColor = colors.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            KoSubScreenHeader(
                title = section.code,
                subtitle = section.title,
                onBack = onBack,
                trailing = {
                    if (isLive) {
                        IconButton(
                            onClick = {
                                if (!loading) {
                                    refreshNonce++
                                    onPortalDataChanged()
                                }
                            },
                            enabled = !loading,
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = "Refresh class workspace")
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = loading,
            state = refreshState,
            indicator = { KoOrbitRefreshIndicator(state = refreshState, isRefreshing = loading) },
            onRefresh = {
                if (isLive && !loading) {
                    refreshNonce++
                    onPortalDataChanged()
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
                HeroCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = section.title,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${section.enrolled} students · ${section.schedule}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            StatusPill(text = "${posts.size} posts", tone = StatusTone.OnHero)
                            if (section.isShs) {
                                StatusPill(text = "SHS", tone = StatusTone.OnHero)
                            }
                            if (isLive && siblingSections.any { it.classId != null }) {
                                TextButton(onClick = { showCloneBlueprintSheet = true }) {
                                    Text("Clone blueprint", color = colors.onPrimaryContainer)
                                }
                            }
                        }
                    }
                }

                if (loading && posts.isEmpty()) {
                    LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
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
                    items = FacultyWorkspaceTab.entries,
                    selected = activeTab,
                    onSelect = { activeTabName = it.name },
                    label = { it.label },
                )

                when (activeTab) {
                    FacultyWorkspaceTab.Stream -> {
                        KoButton(
                            text = "Create announcement or post",
                            onClick = { showCreateComposer = true },
                            variant = KoButtonVariant.Primary,
                            size = KoButtonSize.Medium,
                            leadingIcon = Icons.Outlined.Add,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        if (posts.isEmpty() && !loading) {
                            InfoNote("No class stream posts yet. Create an announcement, assignment, activity, or quiz above.")
                        } else {
                            posts.forEach { post ->
                                FacultyPostCard(
                                    post = post,
                                    onEdit = { composerPost = post },
                                    onDelete = {
                                        if (!isLive) {
                                            posts = posts.filterNot { it.id == post.id }
                                            scope.launch { snackbarHostState.showSnackbar("Post deleted") }
                                        } else {
                                            scope.launch {
                                                when (val res = deleteFacultyClassPost(institution.serverUrl, authToken!!, classId, post.id)) {
                                                    is KoApiResult.Success -> {
                                                        snackbarHostState.showSnackbar(res.value)
                                                        refreshNonce++
                                                    }
                                                    is KoApiResult.Failure -> {
                                                        errorMessage = res.message
                                                        apiError = res.error
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    onReviewSubmissions = { reviewPost = post },
                                    onOpenComments = { commentsPost = post },
                                )
                            }
                        }
                    }

                    FacultyWorkspaceTab.Classwork -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            KoButton(
                                text = "New assignment",
                                onClick = { showCreateComposer = true },
                                variant = KoButtonVariant.Primary,
                                size = KoButtonSize.Small,
                                leadingIcon = Icons.Outlined.Add,
                                modifier = Modifier.weight(1f),
                            )
                            KoButton(
                                text = "Topics (${topics.size})",
                                onClick = { showTopicManager = true },
                                variant = KoButtonVariant.Tonal,
                                size = KoButtonSize.Small,
                                leadingIcon = Icons.Outlined.Folder,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        val submittable = posts.filter { it.type.isSubmittable }
                        if (submittable.isEmpty() && !loading) {
                            InfoNote("No assignments, activities, or quizzes yet. Tap New assignment to create one.")
                        } else if (topics.isEmpty()) {
                            submittable.forEach { post ->
                                FacultyPostCard(
                                    post = post,
                                    onEdit = { composerPost = post },
                                    onDelete = {
                                        if (!isLive) {
                                            posts = posts.filterNot { it.id == post.id }
                                        } else {
                                            scope.launch {
                                                when (val res = deleteFacultyClassPost(institution.serverUrl, authToken!!, classId, post.id)) {
                                                    is KoApiResult.Success -> {
                                                        snackbarHostState.showSnackbar(res.value)
                                                        refreshNonce++
                                                    }
                                                    is KoApiResult.Failure -> {
                                                        errorMessage = res.message
                                                        apiError = res.error
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    onReviewSubmissions = { reviewPost = post },
                                    onOpenComments = { commentsPost = post },
                                )
                            }
                        } else {
                            topics.forEach { topic ->
                                val topicPosts = submittable.filter { it.topicId == topic.id }
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = colors.surfaceContainerHigh,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(Icons.Outlined.Folder, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = topic.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                            topic.description?.takeIf { it.isNotBlank() }?.let {
                                                Text(text = it, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                            }
                                        }
                                        StatusPill(text = "${topicPosts.size}", tone = StatusTone.Neutral)
                                    }
                                }
                                topicPosts.forEach { post ->
                                    FacultyPostCard(
                                        post = post,
                                        onEdit = { composerPost = post },
                                        onDelete = {
                                            if (!isLive) {
                                                posts = posts.filterNot { it.id == post.id }
                                            } else {
                                                scope.launch {
                                                    when (val res = deleteFacultyClassPost(institution.serverUrl, authToken!!, classId, post.id)) {
                                                        is KoApiResult.Success -> {
                                                            snackbarHostState.showSnackbar(res.value)
                                                            refreshNonce++
                                                        }
                                                        is KoApiResult.Failure -> {
                                                            errorMessage = res.message
                                                            apiError = res.error
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                        onReviewSubmissions = { reviewPost = post },
                                        onOpenComments = { commentsPost = post },
                                    )
                                }
                            }
                            val ungrouped = submittable.filter { p -> p.topicId == null || topics.none { it.id == p.topicId } }
                            if (ungrouped.isNotEmpty()) {
                                Text(
                                    text = "General / Unassigned",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.onSurfaceVariant,
                                )
                                ungrouped.forEach { post ->
                                    FacultyPostCard(
                                        post = post,
                                        onEdit = { composerPost = post },
                                        onDelete = {
                                            if (!isLive) {
                                                posts = posts.filterNot { it.id == post.id }
                                            } else {
                                                scope.launch {
                                                    when (val res = deleteFacultyClassPost(institution.serverUrl, authToken!!, classId, post.id)) {
                                                        is KoApiResult.Success -> {
                                                            snackbarHostState.showSnackbar(res.value)
                                                            refreshNonce++
                                                        }
                                                        is KoApiResult.Failure -> {
                                                            errorMessage = res.message
                                                            apiError = res.error
                                                        }
                                                    }
                                                }
                                            }
                                        },
                                        onReviewSubmissions = { reviewPost = post },
                                        onOpenComments = { commentsPost = post },
                                    )
                                }
                            }
                        }
                    }

                    FacultyWorkspaceTab.Grades -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FacultyGradesSubTab.entries.forEach { subTab ->
                                KoMorphChip(
                                    label = subTab.label,
                                    selected = subTab == activeGradesSubTab,
                                    onClick = { gradesSubTabName = subTab.name },
                                )
                            }
                        }

                        when (activeGradesSubTab) {
                            FacultyGradesSubTab.Official -> {
                                FacultyOfficialGradesTab(
                                    section = section,
                                    isLive = isLive,
                                    onOpenSync = {
                                        if (isLive) onPortalDataChanged()
                                        showSyncSheet = true
                                    },
                                    onSubmitFinalGrades = {
                                        if (!isLive) return@FacultyOfficialGradesTab
                                        scope.launch {
                                            when (val res = submitFacultyClassGrades(institution.serverUrl, authToken!!, classId)) {
                                                is KoApiResult.Success -> {
                                                    snackbarHostState.showSnackbar(res.value)
                                                    onPortalDataChanged()
                                                }
                                                is KoApiResult.Failure -> {
                                                    errorMessage = res.message
                                                    apiError = res.error
                                                }
                                            }
                                        }
                                    },
                                    onEditStudent = { editingStudent = it },
                                )
                            }

                            FacultyGradesSubTab.Gradebook -> {
                                FacultyClassworkGradebookTab(
                                    section = section,
                                    gradebook = gradebook,
                                    onOpenSync = {
                                        if (isLive) onPortalDataChanged()
                                        showSyncSheet = true
                                    },
                                    onExportCsv = {
                                        val matrix = gradebook ?: return@FacultyClassworkGradebookTab
                                        val csv = buildClassworkGradebookCsv(matrix)
                                        val slug = section.code.lowercase().replace(" ", "-")
                                        platformActions.exportCsv(
                                            fileName = "classwork-gradebook-$slug.csv",
                                            csvContent = csv,
                                            shareTitle = "Export ${section.code} Classwork Gradebook",
                                        )
                                    },
                                )
                            }

                            FacultyGradesSubTab.Setup -> {
                                FacultyGradingSetupTab(
                                    initialConfig = gradingConfig,
                                    isLive = isLive,
                                    onSave = { updated ->
                                        if (!isLive) {
                                            gradingConfig = updated
                                            scope.launch { snackbarHostState.showSnackbar("Grading setup updated (demo)") }
                                        } else {
                                            scope.launch {
                                                when (val res = updateFacultyGradingSetup(institution.serverUrl, authToken!!, classId, updated)) {
                                                    is KoApiResult.Success -> {
                                                        gradingConfig = res.value
                                                        snackbarHostState.showSnackbar("Grading setup saved")
                                                        refreshNonce++
                                                    }
                                                    is KoApiResult.Failure -> {
                                                        errorMessage = res.message
                                                        apiError = res.error
                                                    }
                                                }
                                            }
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateComposer || composerPost != null) {
        FacultyPostComposerSheet(
            classId = classId,
            siblingSections = siblingSections,
            existingPost = composerPost,
            topics = topics,
            categories = gradingConfig.categories,
            policy = section.gradingPolicy,
            institution = institution,
            authToken = authToken,
            isLive = isLive,
            onDismiss = {
                showCreateComposer = false
                composerPost = null
            },
            onSaved = { savedPost, message ->
                if (!isLive) {
                    posts = if (composerPost != null) {
                        posts.map { if (it.id == savedPost.id) savedPost else it }
                    } else {
                        listOf(savedPost) + posts
                    }
                } else {
                    refreshNonce++
                }
                showCreateComposer = false
                composerPost = null
                scope.launch { snackbarHostState.showSnackbar(message) }
            },
        )
    }

    if (showTopicManager) {
        FacultyTopicManagerSheet(
            classId = classId,
            topics = topics,
            institution = institution,
            authToken = authToken,
            isLive = isLive,
            onTopicsChanged = { updated ->
                topics = updated
                if (isLive) refreshNonce++
            },
            onDismiss = { showTopicManager = false },
        )
    }

    reviewPost?.let { targetPost ->
        FacultySubmissionReviewSheet(
            classId = classId,
            post = targetPost,
            section = section,
            scoreEntryMode = gradingConfig.scoreEntryMode,
            institution = institution,
            authToken = authToken,
            isLive = isLive,
            onDismiss = { reviewPost = null },
            onGraded = {
                if (isLive) refreshNonce++
            },
            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
        )
    }

    commentsPost?.let { targetPost ->
        FacultyPostCommentsSheet(
            classId = classId,
            post = targetPost,
            section = section,
            institution = institution,
            authToken = authToken,
            isLive = isLive,
            onDismiss = { commentsPost = null },
        )
    }

    if (showCloneBlueprintSheet) {
        var cloningTargetId by remember { mutableStateOf<Long?>(null) }
        KoBottomSheet(onDismissRequest = { showCloneBlueprintSheet = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Clone Term Blueprint", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "Copies all modules/topics and posts from ${section.code} as drafts into another section you teach.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                siblingSections.filter { it.classId != null }.forEach { target ->
                    val tid = target.classId!!
                    Surface(
                        onClick = {
                            if (cloningTargetId != null || authToken.isNullOrBlank()) return@Surface
                            cloningTargetId = tid
                            scope.launch {
                                when (val res = cloneFacultyClassBlueprint(institution.serverUrl, authToken, classId, tid)) {
                                    is KoApiResult.Success -> {
                                        showCloneBlueprintSheet = false
                                        snackbarHostState.showSnackbar(res.value)
                                    }
                                    is KoApiResult.Failure -> {
                                        snackbarHostState.showSnackbar(res.message)
                                    }
                                }
                                cloningTargetId = null
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceContainerLow,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(target.code, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("${target.title} · ${target.schedule}", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                            }
                            Text(if (cloningTargetId == tid) "Cloning…" else "Clone →", style = MaterialTheme.typography.labelLarge, color = colors.primary)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showSyncSheet) {
        FacultyGradeSyncSheet(
            classId = classId,
            section = section,
            institution = institution,
            authToken = authToken,
            isLive = isLive,
            onSynced = { msg ->
                showSyncSheet = false
                onPortalDataChanged()
                if (isLive) refreshNonce++
                scope.launch { snackbarHostState.showSnackbar(msg) }
            },
            onDismiss = { showSyncSheet = false },
        )
    }

    editingStudent?.let { student ->
        StudentRosterSheet(
            section = section,
            student = student,
            onSaveGrade = onSaveEnrollmentGrade,
            onClose = { editingStudent = null },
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
private fun FacultyPostCard(
    post: FacultyClassPost,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onReviewSubmissions: () -> Unit,
    onOpenComments: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val subtitleAnnotated = remember(post.type, post.gradingCategoryLabel, post.termPeriodKey, colors.primary, colors.onSurfaceVariant) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = colors.primary)) {
                append(post.type.label)
            }
            post.gradingCategoryLabel?.takeIf { it.isNotBlank() }?.let { cat ->
                withStyle(SpanStyle(color = colors.onSurfaceVariant)) {
                    append(" · $cat")
                }
            }
            post.termPeriodKey?.takeIf { it.isNotBlank() }?.let { term ->
                withStyle(SpanStyle(color = colors.onSurfaceVariant)) {
                    append(" · $term")
                }
            }
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f)),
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
                    icon = when (post.type) {
                        ClassPostType.Announcement -> Icons.Outlined.Campaign
                        ClassPostType.Quiz -> Icons.Outlined.Quiz
                        ClassPostType.Activity -> Icons.Outlined.TaskAlt
                        ClassPostType.Assignment -> Icons.AutoMirrored.Outlined.Assignment
                    },
                    size = 36.dp,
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
                StatusPill(
                    text = post.publicationStatus.replaceFirstChar { it.uppercaseChar() },
                    tone = when (post.publicationStatus.lowercase()) {
                        "draft" -> StatusTone.Neutral
                        "scheduled" -> StatusTone.Warning
                        else -> StatusTone.Success
                    },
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

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (post.dueAt != null || post.dueDate != null) {
                    StatusPill(
                        text = formatClassworkDueLabel(post.dueAt, post.dueDate),
                        tone = StatusTone.Neutral,
                        icon = Icons.Outlined.Schedule,
                    )
                }
                if (post.type.isSubmittable) {
                    StatusPill(
                        text = post.totalPoints?.let { "$it pts" } ?: "Ungraded",
                        tone = StatusTone.Neutral,
                    )
                    StatusPill(
                        text = "${post.submissionsCount} turned in · ${post.gradedCount} graded",
                        tone = StatusTone.Primary,
                    )
                }
                if (post.attachments.isNotEmpty()) {
                    StatusPill(text = "${post.attachments.size} files", tone = StatusTone.Neutral, icon = Icons.Outlined.AttachFile)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (post.type.isSubmittable) {
                    KoButton(
                        text = "Submissions",
                        onClick = onReviewSubmissions,
                        variant = KoButtonVariant.Primary,
                        size = KoButtonSize.Small,
                        modifier = Modifier.weight(1f),
                    )
                }
                KoButton(
                    text = "Comments (${post.commentsCount})",
                    onClick = onOpenComments,
                    variant = KoButtonVariant.Tonal,
                    size = KoButtonSize.Small,
                    leadingIcon = Icons.AutoMirrored.Outlined.Comment,
                )
                IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Edit post", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete post", modifier = Modifier.size(18.dp), tint = colors.error)
                }
            }
        }
    }
}

@Composable
private fun FacultyOfficialGradesTab(
    section: FacultySection,
    isLive: Boolean,
    onOpenSync: () -> Unit,
    onSubmitFinalGrades: () -> Unit,
    onEditStudent: (RosterStudent) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (section.isShs) {
            InfoNote(
                "Official SHS term grades are managed through LIS. Use the Classwork Gradebook and Grading Setup tabs for formative tracking and CSV export.",
            )
        } else {
            section.gradingPolicy?.let { pol ->
                StatusPill(
                    text = "${pol.name} · ${pol.formatDisplayScale()} (${pol.decimalPlaces} dec.)",
                    tone = StatusTone.Primary,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KoButton(
                    text = "Sync from Classwork",
                    onClick = onOpenSync,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Small,
                    leadingIcon = Icons.Outlined.Sync,
                    modifier = Modifier.weight(1f),
                )
                if (!section.allGradesFinalized && isLive) {
                    KoButton(
                        text = "Finalize",
                        onClick = onSubmitFinalGrades,
                        variant = KoButtonVariant.Tonal,
                        size = KoButtonSize.Small,
                    )
                }
            }
        }

        GroupedCard {
            section.roster.forEachIndexed { idx, student ->
                if (idx > 0) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEditStudent(student) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppAvatar(
                        label = initialsOf(student.name),
                        size = 38.dp,
                        containerColor = colors.surfaceContainerHigh,
                        contentColor = colors.onSurfaceVariant,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(text = student.name, style = MaterialTheme.typography.titleSmall)
                            if (student.isGradeLocked) {
                                Icon(Icons.Outlined.Lock, contentDescription = "Locked", modifier = Modifier.size(14.dp), tint = colors.onSurfaceVariant)
                            }
                        }
                        Text(
                            text = buildString {
                                append(student.id)
                                student.gradeOutcome?.takeIf { it.isNotBlank() }?.let { append(" · $it") }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = student.gradeSymbol ?: student.rating,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun FacultyClassworkGradebookTab(
    section: FacultySection,
    gradebook: ClassworkGradebookMatrix?,
    onOpenSync: () -> Unit,
    onExportCsv: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var expandedStudentId by remember { mutableStateOf<Long?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (section.isShs) {
            InfoNote(
                "SHS Classwork Gradebook is active for formative tracking. Official LIS grades remain protected.",
            )
        }

        if (gradebook == null) {
            InfoNote("No classwork gradebook data available yet. Create graded classwork posts or configure Grading Setup first.")
            return
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!section.isShs) {
                KoButton(
                    text = "Sync to Official",
                    onClick = onOpenSync,
                    variant = KoButtonVariant.Primary,
                    size = KoButtonSize.Small,
                    leadingIcon = Icons.Outlined.Sync,
                    modifier = Modifier.weight(1f),
                )
            }
            KoButton(
                text = "Export CSV",
                onClick = onExportCsv,
                variant = KoButtonVariant.Tonal,
                size = KoButtonSize.Small,
                leadingIcon = Icons.Outlined.Download,
                modifier = Modifier.weight(1f),
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(label = "Students", value = gradebook.students.size.toString(), modifier = Modifier.weight(1f))
            StatTile(label = "Posts", value = gradebook.posts.size.toString(), modifier = Modifier.weight(1f))
            StatTile(label = "Mode", value = gradebook.config.scoreEntryMode.label.substringBefore(' '), modifier = Modifier.weight(1f))
        }

        if (gradebook.students.isEmpty()) {
            InfoNote("No enrolled students found in this classwork matrix.")
        } else {
            gradebook.students.forEach { row ->
                val expanded = expandedStudentId == row.studentId
                Surface(
                    onClick = { expandedStudentId = if (expanded) null else row.studentId },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = row.studentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = row.studentNumber.ifBlank { "#${row.studentId}" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = row.proposedGrade ?: row.proposedSymbol ?: "—",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primary,
                                )
                                row.overallPercentage?.let {
                                    Text(
                                        text = "${formatDecimalPlaces(it, 1)}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                            )
                        }

                        if (row.categoryAverages.isNotEmpty()) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                gradebook.config.categories.forEach { cat ->
                                    val avg = row.categoryAverages[cat.key]
                                    StatusPill(
                                        text = "${cat.label}: ${avg?.let { "${formatDecimalPlaces(it, 1)}%" } ?: "—"}",
                                        tone = StatusTone.Neutral,
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = expanded) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                                gradebook.posts.forEach { p ->
                                    val cell = row.cells[p.id]
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = p.title,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        val cellScore = cell?.score
                                        val cellPct = cell?.percentage
                                        Text(
                                            text = when {
                                                cell == null -> "Missing"
                                                cell.isExcused -> "Excused"
                                                cellScore != null -> buildString {
                                                    append(formatDecimalPlaces(cellScore, 1).removeSuffix(".0"))
                                                    p.totalPoints?.let { append("/$it") }
                                                    cellPct?.let { append(" (${formatDecimalPlaces(it, 0)}%)") }
                                                }
                                                else -> cell.status.replaceFirstChar { it.uppercaseChar() }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (cell?.isExcused == true) colors.primary else colors.onSurface,
                                        )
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

private fun buildClassworkGradebookCsv(matrix: ClassworkGradebookMatrix): String = buildString {
    val postHeaders = matrix.posts.joinToString(",") { "\"${it.title.replace("\"", "\"\"")}\"" }
    appendLine("Student ID,Student Name,Overall %,Proposed Grade${if (postHeaders.isNotEmpty()) ",$postHeaders" else ""}")
    matrix.students.forEach { row ->
        val cellsStr = matrix.posts.joinToString(",") { p ->
            val c = row.cells[p.id]
            val cScore = c?.score
            when {
                c == null -> "Missing"
                c.isExcused -> "Excused"
                cScore != null -> formatDecimalPlaces(cScore, 2)
                else -> c.status
            }
        }
        val base = "\"${row.studentNumber}\",\"${row.studentName.replace("\"", "\"\"")}\",${row.overallPercentage?.let { formatDecimalPlaces(it, 2) } ?: ""},\"${row.proposedGrade ?: ""}\""
        appendLine(if (cellsStr.isNotEmpty()) "$base,$cellsStr" else base)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FacultyGradingSetupTab(
    initialConfig: ClassGradingConfig,
    isLive: Boolean,
    onSave: (ClassGradingConfig) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var presetKey by remember(initialConfig) { mutableStateOf(initialConfig.presetKey ?: "custom") }
    var scoreEntryMode by remember(initialConfig) { mutableStateOf(initialConfig.scoreEntryMode) }
    var transmutationEnabled by remember(initialConfig) { mutableStateOf(initialConfig.transmutationEnabled) }
    var dropLowestEnabled by remember(initialConfig) { mutableStateOf(initialConfig.dropLowestEnabled) }
    var treatMissingAsZero by remember(initialConfig) { mutableStateOf(initialConfig.treatMissingAsZero) }
    var allowExcused by remember(initialConfig) { mutableStateOf(initialConfig.allowExcused) }
    val categories = remember(initialConfig) {
        mutableStateListOf<ClassGradingCategory>().apply {
            addAll(initialConfig.categories.ifEmpty { collegeStandardPresetCategories() })
        }
    }

    val totalWeight = categories.sumOf { it.weight }
    val weightValid = categories.isNotEmpty() && abs(totalWeight - 100.0) <= 0.01

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = "Grading Preset", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                "deped_shs" to "DepEd SHS (25/50/25)",
                "college_standard" to "College (20/30/50)",
                "custom" to "Custom",
            ).forEach { (key, label) ->
                KoMorphChip(
                    label = label,
                    selected = presetKey == key,
                    onClick = {
                        presetKey = key
                        when (key) {
                            "deped_shs" -> {
                                categories.clear()
                                categories.addAll(depedShsPresetCategories())
                            }
                            "college_standard" -> {
                                categories.clear()
                                categories.addAll(collegeStandardPresetCategories())
                            }
                        }
                    },
                )
            }
        }

        Text(text = "Score Entry Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ClassGradingScoreMode.entries.forEach { mode ->
                KoMorphChip(
                    label = mode.label,
                    selected = scoreEntryMode == mode,
                    onClick = { scoreEntryMode = mode },
                )
            }
        }

        GroupedCard {
            KoSwitchRow(
                title = "Transmutation",
                subtitle = "Apply institutional transmutation curve before scale conversion",
                checked = transmutationEnabled,
                onCheckedChange = { transmutationEnabled = it },
            )
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
            KoSwitchRow(
                title = "Drop lowest score",
                subtitle = "Drop lowest eligible scores per category count",
                checked = dropLowestEnabled,
                onCheckedChange = { dropLowestEnabled = it },
            )
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
            KoSwitchRow(
                title = "Treat missing as zero",
                subtitle = "Include past-due unsubmitted items as 0%",
                checked = treatMissingAsZero,
                onCheckedChange = { treatMissingAsZero = it },
            )
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
            KoSwitchRow(
                title = "Allow excused items",
                subtitle = "Exclude excused items from weighted calculation",
                checked = allowExcused,
                onCheckedChange = { allowExcused = it },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Categories · Total ${formatDecimalPlaces(totalWeight, 1).removeSuffix(".0")}%",
                style = MaterialTheme.typography.titleSmall,
                color = if (weightValid) colors.primary else colors.error,
                fontWeight = FontWeight.SemiBold,
            )
            TextButton(
                onClick = {
                    presetKey = "custom"
                    val n = categories.size + 1
                    categories.add(
                        ClassGradingCategory(
                            key = "category_$n",
                            label = "Category $n",
                            weight = 0.0,
                            sortOrder = categories.size,
                        ),
                    )
                },
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add category")
            }
        }

        categories.forEachIndexed { idx, cat ->
            var weightDraft by remember(idx, cat.key, cat.weight) {
                mutableStateOf(formatDecimalPlaces(cat.weight, 1).removeSuffix(".0"))
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.4f)),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoTextField(
                            value = cat.label,
                            onValueChange = { nextLabel ->
                                presetKey = "custom"
                                val nextKey = nextLabel.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
                                    .ifEmpty { "cat_$idx" }
                                categories[idx] = cat.copy(label = nextLabel, key = if (cat.id == null) nextKey else cat.key)
                            },
                            label = "Category label",
                            singleLine = true,
                            modifier = Modifier.weight(1.4f),
                        )
                        KoTextField(
                            value = weightDraft,
                            onValueChange = { raw ->
                                weightDraft = raw
                                presetKey = "custom"
                                val parsed = raw.trim().toDoubleOrNull()
                                if (parsed != null) {
                                    categories[idx] = cat.copy(weight = parsed.coerceIn(0.0, 100.0))
                                }
                            },
                            label = "Weight %",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        if (categories.size > 1) {
                            IconButton(onClick = { categories.removeAt(idx) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove category", tint = colors.error)
                            }
                        }
                    }
                    if (dropLowestEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Drop lowest count", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(
                                    onClick = {
                                        categories[idx] = cat.copy(dropLowestCount = (cat.dropLowestCount - 1).coerceAtLeast(0))
                                    },
                                    enabled = cat.dropLowestCount > 0,
                                ) { Text("−") }
                                Text("${cat.dropLowestCount}", style = MaterialTheme.typography.titleSmall)
                                TextButton(
                                    onClick = {
                                        categories[idx] = cat.copy(dropLowestCount = (cat.dropLowestCount + 1).coerceAtMost(5))
                                    },
                                ) { Text("+") }
                            }
                        }
                    }
                }
            }
        }

        if (!weightValid) {
            KoErrorBanner(message = "Category weights must total 100% (currently ${formatDecimalPlaces(totalWeight, 1)}%).")
        }

        KoButton(
            text = if (isLive) "Save Grading Setup" else "Apply Grading Setup (Demo)",
            enabled = weightValid,
            onClick = {
                onSave(
                    ClassGradingConfig(
                        presetKey = presetKey,
                        scoreEntryMode = scoreEntryMode,
                        transmutationEnabled = transmutationEnabled,
                        dropLowestEnabled = dropLowestEnabled,
                        treatMissingAsZero = treatMissingAsZero,
                        allowExcused = allowExcused,
                        categories = categories.mapIndexed { i, c -> c.copy(sortOrder = i) },
                    ),
                )
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FacultyPostComposerSheet(
    classId: Long,
    siblingSections: List<FacultySection> = emptyList(),
    existingPost: FacultyClassPost?,
    topics: List<ClassTopic>,
    categories: List<ClassGradingCategory>,
    policy: StudentGradingPolicy?,
    institution: InstitutionBrandConfig,
    authToken: String?,
    isLive: Boolean,
    onDismiss: () -> Unit,
    onSaved: (FacultyClassPost, String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val mediaPicker = rememberMediaPicker()

    var postType by remember(existingPost) { mutableStateOf(existingPost?.type ?: ClassPostType.Assignment) }
    var title by remember(existingPost) { mutableStateOf(existingPost?.title.orEmpty()) }
    var content by remember(existingPost) { mutableStateOf(existingPost?.content.orEmpty()) }
    var instruction by remember(existingPost) { mutableStateOf(existingPost?.instruction.orEmpty()) }
    var topicId by remember(existingPost) { mutableStateOf(existingPost?.topicId) }
    var publicationStatus by remember(existingPost) { mutableStateOf(existingPost?.publicationStatus ?: "published") }
    var scheduledAt by remember(existingPost) { mutableStateOf(existingPost?.publishedAt.orEmpty()) }
    var selectedCrossPublishIds by remember(existingPost) { mutableStateOf<Set<Long>>(emptySet()) }
    var rubricCriteria by remember(existingPost) { mutableStateOf(existingPost?.rubric.orEmpty()) }
    var quizQuestions by remember(existingPost) { mutableStateOf(existingPost?.quizQuestions.orEmpty()) }
    var newQuizPrompt by remember { mutableStateOf("") }
    var newQuizChoices by remember { mutableStateOf("") }
    var newQuizAnswer by remember { mutableStateOf("") }
    var newQuizPoints by remember { mutableStateOf("2") }

    val initialDueParts = remember(existingPost) {
        val raw = existingPost?.dueAt ?: existingPost?.dueDate.orEmpty()
        val datePart = raw.take(10)
        val timePart = if (raw.length >= 16 && (raw[10] == 'T' || raw[10] == ' ')) raw.substring(11, 16) else "23:59"
        datePart to timePart
    }
    var dueDateText by remember(existingPost) { mutableStateOf(initialDueParts.first) }
    var dueTimeText by remember(existingPost) { mutableStateOf(initialDueParts.second) }
    var isUngraded by remember(existingPost) { mutableStateOf(existingPost != null && existingPost.totalPoints == null) }
    var totalPointsText by remember(existingPost) { mutableStateOf(existingPost?.totalPoints?.toString() ?: "100") }
    var categoryId by remember(existingPost) { mutableStateOf(existingPost?.gradingCategoryId) }
    var termPeriodKey by remember(existingPost) { mutableStateOf(existingPost?.termPeriodKey) }
    var latePolicy by remember(existingPost) { mutableStateOf(existingPost?.latePolicy ?: "mark_late") }
    var allowUnsubmit by remember(existingPost) { mutableStateOf(existingPost?.allowUnsubmit ?: true) }

    var existingAttachments by remember(existingPost) { mutableStateOf(existingPost?.attachments.orEmpty()) }
    var newAttachments by remember(existingPost) { mutableStateOf<List<PickedMediaFile>>(emptyList()) }
    var saving by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    KoBottomSheet(onDismissRequest = { if (!saving) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (existingPost != null) "Edit class post" else "New class post",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )

            Text(text = "Type", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ClassPostType.entries.forEach { t ->
                    KoMorphChip(
                        label = t.label,
                        selected = postType == t,
                        enabled = !saving,
                        onClick = { postType = t },
                    )
                }
            }

            KoTextField(
                value = title,
                onValueChange = { title = it; errorMsg = null },
                label = "Title",
                placeholder = "e.g., Tree Traversal Lab",
                enabled = !saving,
                singleLine = true,
            )

            KoTextField(
                value = content,
                onValueChange = { content = it },
                label = "Description",
                placeholder = "Overview or prompt for students…",
                enabled = !saving,
                singleLine = false,
                minLines = 2,
                maxLines = 5,
            )

            if (postType.isSubmittable) {
                KoTextField(
                    value = instruction,
                    onValueChange = { instruction = it },
                    label = "Submission instructions (optional)",
                    placeholder = "Accepted file formats or notes…",
                    enabled = !saving,
                    singleLine = false,
                    maxLines = 4,
                )
            }

            if (topics.isNotEmpty()) {
                Text(text = "Topic / Module", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KoMorphChip(label = "None", selected = topicId == null, onClick = { topicId = null })
                    topics.forEach { t ->
                        KoMorphChip(label = t.title, selected = topicId == t.id, onClick = { topicId = t.id })
                    }
                }
            }

            Text(text = "Publication", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("published" to "Publish Now", "scheduled" to "Schedule", "draft" to "Draft").forEach { (wire, lbl) ->
                    KoMorphChip(
                        label = lbl,
                        selected = publicationStatus == wire,
                        onClick = { publicationStatus = wire },
                    )
                }
            }

            if (publicationStatus == "scheduled") {
                KoTextField(
                    value = scheduledAt,
                    onValueChange = { scheduledAt = it },
                    label = "Publish at (YYYY-MM-DDTHH:MM)",
                    placeholder = "2026-12-30T08:00",
                    singleLine = true,
                )
            }

            if (postType.isSubmittable) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    KoTextField(
                        value = dueDateText,
                        onValueChange = { dueDateText = it },
                        label = "Due date (YYYY-MM-DD)",
                        placeholder = "2026-12-31",
                        singleLine = true,
                        modifier = Modifier.weight(1.3f),
                    )
                    KoTextField(
                        value = dueTimeText,
                        onValueChange = { dueTimeText = it },
                        label = "Time (HH:MM)",
                        placeholder = "23:59",
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                KoSwitchRow(
                    title = "Ungraded",
                    subtitle = "No point cap (formative check-in)",
                    checked = isUngraded,
                    onCheckedChange = { isUngraded = it },
                )

                if (!isUngraded) {
                    KoTextField(
                        value = totalPointsText,
                        onValueChange = { totalPointsText = it },
                        label = "Total points",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                    )
                }

                if (categories.isNotEmpty()) {
                    Text(text = "Grading Category", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoMorphChip(label = "None", selected = categoryId == null, onClick = { categoryId = null })
                        categories.forEach { cat ->
                            if (cat.id != null) {
                                KoMorphChip(
                                    label = "${cat.label} (${formatDecimalPlaces(cat.weight, 0)}%)",
                                    selected = categoryId == cat.id,
                                    onClick = { categoryId = cat.id },
                                )
                            }
                        }
                    }
                }

                val components = policy?.components.orEmpty()
                if (components.isNotEmpty()) {
                    Text(text = "Term Period", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        KoMorphChip(label = "None", selected = termPeriodKey == null, onClick = { termPeriodKey = null })
                        components.forEach { comp ->
                            KoMorphChip(
                                label = comp.label,
                                selected = termPeriodKey == comp.key,
                                onClick = { termPeriodKey = comp.key },
                            )
                        }
                    }
                }

                Text(text = "Late Policy", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("allow" to "Allow", "mark_late" to "Mark Late", "block" to "Close after due").forEach { (wire, lbl) ->
                        KoMorphChip(label = lbl, selected = latePolicy == wire, onClick = { latePolicy = wire })
                    }
                }

                KoSwitchRow(
                    title = "Allow unsubmit",
                    subtitle = "Students may unsubmit & resubmit before grading",
                    checked = allowUnsubmit,
                    onCheckedChange = { allowUnsubmit = it },
                )
            }

            // Attachments
            Text(text = "Attachments", style = MaterialTheme.typography.labelLarge, color = colors.onSurfaceVariant)
            existingAttachments.forEachIndexed { idx, att ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.surfaceContainerHigh,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(att.name, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        IconButton(
                            onClick = { existingAttachments = existingAttachments.filterIndexed { i, _ -> i != idx } },
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(Icons.Outlined.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
            newAttachments.forEachIndexed { idx, file ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.primaryContainer.copy(alpha = 0.45f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("${file.fileName} (${file.formattedSize})", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        IconButton(
                            onClick = { newAttachments = newAttachments.filterIndexed { i, _ -> i != idx } },
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(Icons.Outlined.Close, contentDescription = "Remove", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
            KoButton(
                text = "Attach file",
                onClick = {
                    mediaPicker.pickDocument(
                        imageOnly = false,
                        onResult = { f ->
                            if (f != null) {
                                if (f.sizeBytes > KO_MAX_UPLOAD_BYTES) {
                                    errorMsg = "${f.fileName} exceeds the 5 MB per-file limit."
                                } else {
                                    newAttachments = newAttachments + f
                                }
                            }
                        },
                        onError = { errorMsg = it },
                    )
                },
                variant = KoButtonVariant.Tonal,
                size = KoButtonSize.Small,
                leadingIcon = Icons.Outlined.UploadFile,
            )

            // Cross-Section Publishing (only when creating a new post with sibling sections)
            if (existingPost == null && siblingSections.any { it.classId != null }) {
                Text("Cross-publish to other sections", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    siblingSections.filter { it.classId != null }.forEach { sib ->
                        val sid = sib.classId!!
                        val chosen = sid in selectedCrossPublishIds
                        KoMorphChip(
                            label = sib.code,
                            selected = chosen,
                            onClick = {
                                selectedCrossPublishIds = if (chosen) selectedCrossPublishIds - sid else selectedCrossPublishIds + sid
                            },
                        )
                    }
                }
            }

            // Reusable Rubric Library presets
            if (postType.isSubmittable) {
                Text("Rubric Library Presets (${rubricCriteria.size} criteria)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    KoMorphChip(
                        label = "Essay Rubric (100)",
                        selected = false,
                        onClick = {
                            rubricCriteria = listOf(
                                ClassRubricCriterion("Thesis & Analysis", 40, "Depth of argument", listOf(ClassRubricLevel("Excellent", 40), ClassRubricLevel("Proficient", 30), ClassRubricLevel("Developing", 20))),
                                ClassRubricCriterion("Evidence & Citations", 35, "Supporting sources", listOf(ClassRubricLevel("Excellent", 35), ClassRubricLevel("Proficient", 25), ClassRubricLevel("Developing", 15))),
                                ClassRubricCriterion("Clarity & Mechanics", 25, "Structure and grammar", listOf(ClassRubricLevel("Excellent", 25), ClassRubricLevel("Proficient", 18), ClassRubricLevel("Developing", 10))),
                            )
                            totalPointsText = "100"
                            isUngraded = false
                        },
                    )
                    KoMorphChip(
                        label = "Lab / Code (50)",
                        selected = false,
                        onClick = {
                            rubricCriteria = listOf(
                                ClassRubricCriterion("Correctness & Tests", 30, "Passes all cases", listOf(ClassRubricLevel("Full", 30), ClassRubricLevel("Partial", 20), ClassRubricLevel("Needs work", 10))),
                                ClassRubricCriterion("Code Quality", 20, "Readability & edge cases", listOf(ClassRubricLevel("Clean", 20), ClassRubricLevel("Fair", 14), ClassRubricLevel("Basic", 8))),
                            )
                            totalPointsText = "50"
                            isUngraded = false
                        },
                    )
                    if (rubricCriteria.isNotEmpty()) {
                        KoMorphChip(label = "Clear Rubric", selected = false, onClick = { rubricCriteria = emptyList() })
                    }
                }
            }

            // Interactive Auto-Graded Quiz Builder
            if (postType == ClassPostType.Quiz) {
                Surface(shape = RoundedCornerShape(14.dp), color = colors.surfaceContainerLow) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Auto-Graded Quiz Questions (${quizQuestions.size})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        quizQuestions.forEachIndexed { idx, q ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("${idx + 1}. ${q.prompt} (${q.points}pt · Ans: ${q.correctAnswer.orEmpty()})", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                TextButton(onClick = { quizQuestions = quizQuestions.filterIndexed { i, _ -> i != idx } }) { Text("Remove") }
                            }
                        }
                        KoTextField(value = newQuizPrompt, onValueChange = { newQuizPrompt = it }, label = "Question prompt", placeholder = "e.g., What does HTTP 304 indicate?")
                        KoTextField(value = newQuizChoices, onValueChange = { newQuizChoices = it }, label = "Choices (comma-separated, blank for short answer)", placeholder = "OK, Not Modified, Forbidden")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KoTextField(value = newQuizAnswer, onValueChange = { newQuizAnswer = it }, label = "Correct answer", modifier = Modifier.weight(1f))
                            KoTextField(value = newQuizPoints, onValueChange = { newQuizPoints = it }, label = "Pts", modifier = Modifier.width(72.dp))
                        }
                        TextButton(
                            enabled = newQuizPrompt.isNotBlank() && newQuizAnswer.isNotBlank(),
                            onClick = {
                                val choices = newQuizChoices.split(',').map { it.trim() }.filter { it.isNotEmpty() }
                                val kind = when {
                                    choices.size == 2 && choices.map { it.lowercase() }.toSet() == setOf("true", "false") -> "true_false"
                                    choices.isNotEmpty() -> "multiple_choice"
                                    else -> "short_answer"
                                }
                                val pts = (newQuizPoints.trim().toIntOrNull() ?: 1).coerceAtLeast(1)
                                quizQuestions = quizQuestions + QuizQuestionSpec(
                                    id = "q${quizQuestions.size + 1}",
                                    kind = kind,
                                    prompt = newQuizPrompt.trim(),
                                    choices = choices,
                                    points = pts,
                                    correctAnswer = newQuizAnswer.trim(),
                                )
                                totalPointsText = quizQuestions.sumOf { it.points }.toString()
                                isUngraded = false
                                newQuizPrompt = ""
                                newQuizChoices = ""
                                newQuizAnswer = ""
                            },
                        ) { Text("+ Add auto-graded question") }
                    }
                }
            }

            errorMsg?.let { KoErrorBanner(message = it) }

            KoButton(
                text = if (existingPost != null) "Save changes" else "Publish post",
                loadingText = "Saving…",
                loading = saving,
                enabled = !saving,
                onClick = {
                    val cleanTitle = title.trim()
                    if (cleanTitle.isEmpty()) {
                        errorMsg = "Title is required."
                        return@KoButton
                    }
                    val pts = if (!postType.isSubmittable || isUngraded) null else totalPointsText.trim().toIntOrNull()
                    if (postType.isSubmittable && !isUngraded && (pts == null || pts <= 0)) {
                        errorMsg = "Enter valid positive points or toggle Ungraded."
                        return@KoButton
                    }
                    val cleanDate = dueDateText.trim().takeIf { it.isNotEmpty() }
                    val cleanTime = dueTimeText.trim().takeIf { it.isNotEmpty() } ?: "23:59"
                    val dueAtIso = if (postType.isSubmittable && cleanDate != null) "${cleanDate}T${cleanTime}:00" else null

                    val req = FacultyPostUpsertRequest(
                        title = cleanTitle,
                        content = content.trim(),
                        instruction = instruction.trim().takeIf { it.isNotEmpty() },
                        type = postType,
                        publicationStatus = publicationStatus,
                        publishedAt = if (publicationStatus == "scheduled") scheduledAt.trim().takeIf { it.isNotEmpty() } else null,
                        dueDate = if (postType.isSubmittable) cleanDate else null,
                        dueAt = dueAtIso,
                        latePolicy = if (postType.isSubmittable) latePolicy else null,
                        allowUnsubmit = allowUnsubmit,
                        totalPoints = pts,
                        topicId = topicId,
                        gradingCategoryId = if (postType.isSubmittable) categoryId else null,
                        termPeriodKey = if (postType.isSubmittable) termPeriodKey else null,
                        rubric = rubricCriteria,
                        quizQuestions = if (postType == ClassPostType.Quiz) quizQuestions else emptyList(),
                        targetClassIds = if (existingPost == null) selectedCrossPublishIds.toList() else emptyList(),
                    )

                    if (!isLive) {
                        val demoSaved = FacultyClassPost(
                            id = existingPost?.id ?: (1000L + cleanTitle.hashCode().toLong()),
                            classId = classId,
                            title = req.title,
                            content = req.content,
                            instruction = req.instruction,
                            type = req.type,
                            publicationStatus = req.publicationStatus,
                            publishedAt = req.publishedAt,
                            dueDate = req.dueDate,
                            dueAt = req.dueAt,
                            latePolicy = req.latePolicy,
                            effectiveLatePolicy = req.latePolicy ?: "block",
                            allowUnsubmit = req.allowUnsubmit,
                            totalPoints = req.totalPoints,
                            topicId = req.topicId,
                            topicTitle = topics.firstOrNull { it.id == req.topicId }?.title,
                            gradingCategoryId = req.gradingCategoryId,
                            gradingCategoryLabel = categories.firstOrNull { it.id == req.gradingCategoryId }?.label,
                            termPeriodKey = req.termPeriodKey,
                            attachments = existingAttachments + newAttachments.map { ClassAttachment(it.fileName, "", "file") },
                        )
                        onSaved(demoSaved, if (existingPost != null) "Post updated (demo)" else "Post created (demo)")
                        return@KoButton
                    }

                    saving = true
                    errorMsg = null
                    scope.launch {
                        val res = if (existingPost != null) {
                            updateFacultyClassPost(
                                serverUrl = institution.serverUrl,
                                bearerToken = authToken!!,
                                classId = classId,
                                postId = existingPost.id,
                                request = req,
                                attachments = newAttachments,
                                existingAttachments = existingAttachments,
                                attachmentsPresent = true,
                            )
                        } else {
                            createFacultyClassPost(
                                serverUrl = institution.serverUrl,
                                bearerToken = authToken!!,
                                classId = classId,
                                request = req,
                                attachments = newAttachments,
                            )
                        }
                        saving = false
                        when (res) {
                            is KoApiResult.Success -> onSaved(
                                res.value,
                                if (existingPost != null) "Post updated" else "Post created",
                            )
                            is KoApiResult.Failure -> errorMsg = res.message
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FacultyTopicManagerSheet(
    classId: Long,
    topics: List<ClassTopic>,
    institution: InstitutionBrandConfig,
    authToken: String?,
    isLive: Boolean,
    onTopicsChanged: (List<ClassTopic>) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var newTitle by remember { mutableStateOf("") }
    var newDesc by remember { mutableStateOf("") }
    var editingTopic by remember { mutableStateOf<ClassTopic?>(null) }
    var busy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    KoBottomSheet(onDismissRequest = { if (!busy) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = "Topics & Modules", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

            KoTextField(
                value = newTitle,
                onValueChange = { newTitle = it; errorMsg = null },
                label = if (editingTopic != null) "Edit topic title" else "New topic title",
                placeholder = "e.g., Week 4 · Trees & Graphs",
                singleLine = true,
            )
            KoTextField(
                value = newDesc,
                onValueChange = { newDesc = it },
                label = "Description (optional)",
                singleLine = true,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (editingTopic != null) {
                    KoButton(
                        text = "Cancel",
                        onClick = {
                            editingTopic = null
                            newTitle = ""
                            newDesc = ""
                        },
                        variant = KoButtonVariant.Subtle,
                        size = KoButtonSize.Small,
                    )
                }
                KoButton(
                    text = if (editingTopic != null) "Update topic" else "Add topic",
                    loading = busy,
                    enabled = !busy && newTitle.isNotBlank(),
                    onClick = {
                        val clean = newTitle.trim()
                        val desc = newDesc.trim().takeIf { it.isNotEmpty() }
                        val targetEdit = editingTopic
                        if (!isLive) {
                            val next = if (targetEdit != null) {
                                topics.map { if (it.id == targetEdit.id) it.copy(title = clean, description = desc) else it }
                            } else {
                                topics + ClassTopic(id = (topics.maxOfOrNull { it.id } ?: 0L) + 1L, classId = classId, title = clean, description = desc, sortOrder = topics.size)
                            }
                            onTopicsChanged(next)
                            editingTopic = null
                            newTitle = ""
                            newDesc = ""
                            return@KoButton
                        }
                        busy = true
                        scope.launch {
                            val res = if (targetEdit != null) {
                                updateFacultyClassTopic(institution.serverUrl, authToken!!, classId, targetEdit.id, clean, desc)
                            } else {
                                createFacultyClassTopic(institution.serverUrl, authToken!!, classId, clean, desc)
                            }
                            busy = false
                            when (res) {
                                is KoApiResult.Success -> {
                                    val next = if (targetEdit != null) {
                                        topics.map { if (it.id == targetEdit.id) res.value else it }
                                    } else {
                                        topics + res.value
                                    }
                                    onTopicsChanged(next)
                                    editingTopic = null
                                    newTitle = ""
                                    newDesc = ""
                                }
                                is KoApiResult.Failure -> errorMsg = res.message
                            }
                        }
                    },
                    size = KoButtonSize.Small,
                    modifier = Modifier.weight(1f),
                )
            }

            errorMsg?.let { KoErrorBanner(message = it) }

            topics.forEachIndexed { idx, topic ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surfaceContainerLow,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(topic.title, style = MaterialTheme.typography.titleSmall)
                            topic.description?.takeIf { it.isNotBlank() }?.let {
                                Text(it, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                            }
                        }
                        IconButton(
                            onClick = {
                                if (idx > 0) {
                                    val reordered = topics.toMutableList().apply {
                                        val item = removeAt(idx)
                                        add(idx - 1, item)
                                    }.mapIndexed { i, t -> t.copy(sortOrder = i) }
                                    onTopicsChanged(reordered)
                                    if (isLive) {
                                        scope.launch { reorderFacultyClassTopics(institution.serverUrl, authToken!!, classId, reordered.map { it.id }) }
                                    }
                                }
                            },
                            enabled = idx > 0 && !busy,
                            modifier = Modifier.size(30.dp),
                        ) { Icon(Icons.Outlined.ArrowUpward, contentDescription = "Move up", modifier = Modifier.size(16.dp)) }
                        IconButton(
                            onClick = {
                                if (idx < topics.lastIndex) {
                                    val reordered = topics.toMutableList().apply {
                                        val item = removeAt(idx)
                                        add(idx + 1, item)
                                    }.mapIndexed { i, t -> t.copy(sortOrder = i) }
                                    onTopicsChanged(reordered)
                                    if (isLive) {
                                        scope.launch { reorderFacultyClassTopics(institution.serverUrl, authToken!!, classId, reordered.map { it.id }) }
                                    }
                                }
                            },
                            enabled = idx < topics.lastIndex && !busy,
                            modifier = Modifier.size(30.dp),
                        ) { Icon(Icons.Outlined.ArrowDownward, contentDescription = "Move down", modifier = Modifier.size(16.dp)) }
                        IconButton(
                            onClick = {
                                editingTopic = topic
                                newTitle = topic.title
                                newDesc = topic.description.orEmpty()
                            },
                            modifier = Modifier.size(30.dp),
                        ) { Icon(Icons.Outlined.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp)) }
                        IconButton(
                            onClick = {
                                if (!isLive) {
                                    onTopicsChanged(topics.filterNot { it.id == topic.id })
                                } else {
                                    scope.launch {
                                        when (val res = deleteFacultyClassTopic(institution.serverUrl, authToken!!, classId, topic.id)) {
                                            is KoApiResult.Success -> onTopicsChanged(topics.filterNot { it.id == topic.id })
                                            is KoApiResult.Failure -> errorMsg = res.message
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.size(30.dp),
                        ) { Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(16.dp), tint = colors.error) }
                    }
                }
            }
        }
    }
}

private enum class SubmissionReviewTab(val label: String) {
    Submitted("Submitted"),
    Missing("Missing"),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FacultySubmissionReviewSheet(
    classId: Long,
    post: FacultyClassPost,
    section: FacultySection,
    scoreEntryMode: ClassGradingScoreMode = ClassGradingScoreMode.RawPoints,
    institution: InstitutionBrandConfig,
    authToken: String?,
    isLive: Boolean,
    onDismiss: () -> Unit,
    onGraded: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val openDocument = rememberDocumentOpener()
    val platformActions = rememberPlatformActions()
    val mutationQueue = LocalOfflineMutationQueue.current

    var payload by remember(post.id) { mutableStateOf<FacultyPostSubmissionsPayload?>(null) }
    var loading by remember(post.id) { mutableStateOf(isLive) }
    var errorMsg by remember(post.id) { mutableStateOf<String?>(null) }
    var tab by remember(post.id) { mutableStateOf(SubmissionReviewTab.Submitted) }
    var currentIndex by remember(post.id) { mutableIntStateOf(0) }
    var downloadingUrl by remember(post.id) { mutableStateOf<String?>(null) }

    // Comments for selected student
    var comments by remember(post.id) { mutableStateOf<List<ClassComment>>(emptyList()) }
    var privateDraft by remember(post.id) { mutableStateOf("") }
    var showAttempts by remember(post.id) { mutableStateOf(false) }

    fun loadAll() {
        if (!isLive) {
            payload = FacultyPostSubmissionsPayload(post = post)
            loading = false
            return
        }
        val token = authToken!!
        loading = true
        scope.launch {
            when (val res = fetchFacultyPostSubmissions(institution.serverUrl, token, classId, post.id)) {
                is KoApiResult.Success -> payload = res.value
                is KoApiResult.Failure -> errorMsg = res.message
            }
            when (val res = fetchFacultyComments(institution.serverUrl, token, classId, post.id)) {
                is KoApiResult.Success -> comments = res.value
                is KoApiResult.Failure -> Unit
            }
            loading = false
        }
    }

    LaunchedEffect(post.id, isLive) {
        loadAll()
    }

    val submissions = payload?.submissions.orEmpty()
    val missingStudents = payload?.missingStudents.orEmpty()
    val safeIndex = if (submissions.isEmpty()) 0 else currentIndex.coerceIn(0, submissions.lastIndex)
    val activeSub = submissions.getOrNull(safeIndex)

    var pointsInput by remember(activeSub?.id) {
        mutableStateOf(activeSub?.points?.let { formatDecimalPlaces(it, 2).removeSuffix(".00").removeSuffix(".0") }.orEmpty())
    }
    var isExcused by remember(activeSub?.id) { mutableStateOf(activeSub?.isExcused ?: false) }
    var feedbackInput by remember(activeSub?.id) { mutableStateOf(activeSub?.feedback.orEmpty()) }
    val selectedRubricScores = remember(activeSub?.id) {
        mutableStateMapOf<Int, SubmissionRubricScore>().apply {
            activeSub?.rubricScores?.forEach { put(it.criterionIndex, it) }
        }
    }
    var saving by remember(activeSub?.id) { mutableStateOf(false) }

    KoBottomSheet(onDismissRequest = { if (!saving) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = post.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                text = "${section.code} · ${post.totalPoints?.let { "$it pts max" } ?: "Ungraded"}",
                style = MaterialTheme.typography.labelMedium,
                color = colors.primary,
            )

            KoSegmentedTrack(
                items = SubmissionReviewTab.entries,
                selected = tab,
                onSelect = { tab = it },
                label = {
                    when (it) {
                        SubmissionReviewTab.Submitted -> "Submitted (${submissions.size})"
                        SubmissionReviewTab.Missing -> "Missing (${missingStudents.size})"
                    }
                },
            )

            if (loading && payload == null) {
                LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            errorMsg?.let { KoErrorBanner(message = it) }

            when (tab) {
                SubmissionReviewTab.Submitted -> {
                    if (activeSub == null) {
                        InfoNote("No student submissions received yet.")
                    } else {
                        // Student stepper
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceContainerHigh,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                TextButton(
                                    onClick = { currentIndex = (safeIndex - 1 + submissions.size) % submissions.size },
                                    enabled = submissions.size > 1,
                                ) { Text("Previous") }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(activeSub.studentName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "${safeIndex + 1} / ${submissions.size} · Attempt #${activeSub.attemptNumber}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                                TextButton(
                                    onClick = { currentIndex = (safeIndex + 1) % submissions.size },
                                    enabled = submissions.size > 1,
                                ) { Text("Next") }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(
                                text = if (activeSub.isExcused) "Excused" else activeSub.status.label,
                                tone = if (activeSub.status == StudentSubmissionStatus.Graded) StatusTone.Success else StatusTone.Primary,
                            )
                            if (activeSub.isLate) StatusPill(text = "Late", tone = StatusTone.Warning)
                            activeSub.submittedAt?.takeIf { it.isNotBlank() }?.let {
                                StatusPill(text = formatCompactIsoTimestamp(it), tone = StatusTone.Neutral)
                            }
                        }

                        activeSub.content?.takeIf { it.isNotBlank() }?.let { body ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = colors.surfaceContainer,
                            ) {
                                Text(text = body, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                            }
                        }

                        if (activeSub.attachments.isNotEmpty()) {
                            activeSub.attachments.forEach { att ->
                                Surface(
                                    onClick = {
                                        if (att.isLink) {
                                            platformActions.openExternalUri(att.url)
                                        } else if (isLive) {
                                            downloadingUrl = att.url
                                            scope.launch {
                                                when (val res = downloadFacultyClassAttachment(institution.serverUrl, authToken!!, att.url, att.name)) {
                                                    is KoApiResult.Success -> openDocument(res.value.fileName, res.value.mimeType, res.value.bytes) { onShowMessage(it) }
                                                    is KoApiResult.Failure -> errorMsg = res.message
                                                }
                                                downloadingUrl = null
                                            }
                                        }
                                    },
                                    enabled = downloadingUrl != att.url,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.surfaceContainerHigh,
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (att.isLink) Icons.Outlined.Link else Icons.Outlined.Description,
                                            contentDescription = null,
                                            tint = colors.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(att.name, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        if (downloadingUrl == att.url) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        } else {
                                            Icon(
                                                imageVector = if (att.isLink) Icons.AutoMirrored.Outlined.OpenInNew else Icons.Outlined.Download,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Rubric click-to-score
                        if (post.rubric.isNotEmpty()) {
                            Text("Rubric click-to-score", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            post.rubric.forEachIndexed { idx, criterion ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.surfaceContainerLow,
                                    border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.35f)),
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = "${criterion.title}${criterion.points?.let { " ($it pts)" } ?: ""}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            criterion.levels.forEach { lvl ->
                                                val isChosen = selectedRubricScores[idx]?.levelTitle == lvl.title
                                                KoMorphChip(
                                                    label = "${lvl.title}${lvl.points?.let { " ($it)" } ?: ""}",
                                                    selected = isChosen,
                                                    onClick = {
                                                        val pts = (lvl.points ?: criterion.points ?: 0).toDouble()
                                                        selectedRubricScores[idx] = SubmissionRubricScore(
                                                            criterionIndex = idx,
                                                            title = criterion.title,
                                                            points = pts,
                                                            maxPoints = criterion.points?.toDouble(),
                                                            levelTitle = lvl.title,
                                                        )
                                                        val totalRubric = selectedRubricScores.values.sumOf { it.points }
                                                        pointsInput = formatDecimalPlaces(totalRubric, 1).removeSuffix(".0")
                                                    },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        KoSwitchRow(
                            title = "Mark Excused",
                            subtitle = "Exclude this submission from classwork grade calculation",
                            checked = isExcused,
                            onCheckedChange = { isExcused = it },
                            enabled = !saving,
                        )

                        val activePolicy = section.gradingPolicy
                        val scoreLabel = when (scoreEntryMode) {
                            ClassGradingScoreMode.Percentage -> "Score (0–100%)"
                            ClassGradingScoreMode.SchoolScale -> if (activePolicy != null && !activePolicy.isSymbolScale) {
                                "Score (${activePolicy.formatNumber(activePolicy.numericMin)}–${activePolicy.formatNumber(activePolicy.numericMax)})"
                            } else {
                                "Score"
                            }
                            ClassGradingScoreMode.RawPoints -> "Score${post.totalPoints?.let { " (max $it)" } ?: ""}"
                        }
                        val scorePlaceholder = when (scoreEntryMode) {
                            ClassGradingScoreMode.Percentage -> "Enter 0–100…"
                            ClassGradingScoreMode.SchoolScale -> "Enter scale score…"
                            ClassGradingScoreMode.RawPoints -> "Enter points…"
                        }

                        if (!isExcused) {
                            KoTextField(
                                value = pointsInput,
                                onValueChange = { pointsInput = it; errorMsg = null },
                                label = scoreLabel,
                                placeholder = scorePlaceholder,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                enabled = !saving,
                            )
                        }

                        KoTextField(
                            value = feedbackInput,
                            onValueChange = { feedbackInput = it },
                            label = "Feedback",
                            placeholder = "Write feedback for ${activeSub.studentName}…",
                            singleLine = false,
                            minLines = 2,
                            maxLines = 4,
                            enabled = !saving,
                        )

                        KoButton(
                            text = "Save grade",
                            loadingText = "Saving…",
                            loading = saving,
                            enabled = !saving,
                            onClick = {
                                val pts = if (isExcused) null else pointsInput.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                                if (!isExcused && pointsInput.isNotBlank() && pts == null) {
                                    errorMsg = "Enter a valid numeric score."
                                    return@KoButton
                                }
                                if (!isExcused && pts != null) {
                                    when (scoreEntryMode) {
                                        ClassGradingScoreMode.Percentage -> if (pts < 0.0 || pts > 100.0) {
                                            errorMsg = "Percentage score must be between 0 and 100."
                                            return@KoButton
                                        }
                                        ClassGradingScoreMode.SchoolScale -> if (activePolicy != null && !activePolicy.isSymbolScale) {
                                            if (pts < activePolicy.numericMin || pts > activePolicy.numericMax) {
                                                errorMsg = "Score must be between ${activePolicy.formatNumber(activePolicy.numericMin)} and ${activePolicy.formatNumber(activePolicy.numericMax)}."
                                                return@KoButton
                                            }
                                        }
                                        ClassGradingScoreMode.RawPoints -> {
                                            if (pts < 0.0) {
                                                errorMsg = "Points must be at least 0."
                                                return@KoButton
                                            }
                                            val cap = post.totalPoints
                                            if (cap != null && pts > cap.toDouble()) {
                                                errorMsg = "Points cannot exceed $cap."
                                                return@KoButton
                                            }
                                        }
                                    }
                                }
                                val rubricList = selectedRubricScores.values.sortedBy { it.criterionIndex }
                                if (!isLive) {
                                    onShowMessage("Grade saved (demo)")
                                    return@KoButton
                                }
                                saving = true
                                errorMsg = null
                                scope.launch {
                                    val res = gradeFacultySubmission(
                                        serverUrl = institution.serverUrl,
                                        bearerToken = authToken!!,
                                        classId = classId,
                                        postId = post.id,
                                        submissionId = activeSub.id,
                                        studentId = activeSub.studentId,
                                        points = pts,
                                        feedback = feedbackInput.trim().takeIf { it.isNotEmpty() },
                                        isExcused = isExcused,
                                        rubricScores = rubricList,
                                    )
                                    saving = false
                                    when (res) {
                                        is KoApiResult.Success -> {
                                            loadAll()
                                            onGraded()
                                            onShowMessage("Saved grade for ${activeSub.studentName}")
                                        }
                                        is KoApiResult.Failure -> {
                                            val err = res.error
                                            val isPermanent = err?.httpStatus == 403 || err?.httpStatus == 422
                                            val isTransient = !isPermanent && (
                                                !platformActions.isNetworkAvailable() ||
                                                    err?.category in setOf(
                                                        KoErrorCategory.NoInternet,
                                                        KoErrorCategory.Timeout,
                                                        KoErrorCategory.ConnectionRefused,
                                                        KoErrorCategory.DnsError,
                                                    )
                                                )
                                            if (isTransient && mutationQueue != null) {
                                                mutationQueue.enqueue(
                                                    kind = OfflineMutationKind.FacultySubmissionGrade,
                                                    summary = "${section.code} · ${activeSub.studentName} (${post.title})",
                                                    payload = facultySubmissionGradeMutationPayload(
                                                        classId = classId,
                                                        postId = post.id,
                                                        submissionId = activeSub.id,
                                                        studentId = activeSub.studentId,
                                                        points = pts,
                                                        feedback = feedbackInput.trim().takeIf { it.isNotEmpty() },
                                                        isExcused = isExcused,
                                                    ),
                                                    dedupeKey = "fsg|$classId|${post.id}|${activeSub.id}",
                                                )
                                                onShowMessage("Offline — queued grade for ${activeSub.studentName}")
                                            } else {
                                                errorMsg = res.message
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )

                        // Attempt history
                        if (activeSub.attempts.isNotEmpty()) {
                            Surface(
                                onClick = { showAttempts = !showAttempts },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = colors.surfaceContainerHigh,
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Text("Attempt history (${activeSub.attempts.size})", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    Icon(if (showAttempts) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, contentDescription = null)
                                }
                            }
                            AnimatedVisibility(visible = showAttempts) {
                                GroupedCard {
                                    activeSub.attempts.forEachIndexed { i, att ->
                                        if (i > 0) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text("Attempt #${att.attemptNumber} · ${att.status.label}", style = MaterialTheme.typography.labelLarge)
                                            att.submittedAt?.let { Text("Submitted ${formatCompactIsoTimestamp(it)}", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant) }
                                            att.points?.let { Text("Score: ${formatDecimalPlaces(it, 1).removeSuffix(".0")}", style = MaterialTheme.typography.bodySmall) }
                                        }
                                    }
                                }
                            }
                        }

                        // Private comments thread for this student
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                        Text("Private comments with ${activeSub.studentName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        val studentPrivates = comments.filter { it.isPrivate && it.studentId == activeSub.studentId }
                        studentPrivates.forEach { c ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = colors.secondaryContainer.copy(alpha = 0.45f),
                            ) {
                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(c.authorName, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                                        Text(c.body, style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (c.canDelete && isLive) {
                                        IconButton(
                                            onClick = {
                                                scope.launch {
                                                    if (deleteFacultyComment(institution.serverUrl, authToken!!, classId, post.id, c.id) is KoApiResult.Success) {
                                                        comments = comments.filterNot { it.id == c.id }
                                                    }
                                                }
                                            },
                                            modifier = Modifier.size(28.dp),
                                        ) { Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(16.dp), tint = colors.error) }
                                    }
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            KoTextField(
                                value = privateDraft,
                                onValueChange = { privateDraft = it },
                                placeholder = "Private reply…",
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(
                                enabled = privateDraft.isNotBlank() && isLive,
                                onClick = {
                                    val body = privateDraft.trim()
                                    scope.launch {
                                        when (val res = postFacultyComment(institution.serverUrl, authToken!!, classId, post.id, body, visibility = "private", studentId = activeSub.studentId)) {
                                            is KoApiResult.Success -> {
                                                comments = comments + res.value
                                                privateDraft = ""
                                            }
                                            is KoApiResult.Failure -> errorMsg = res.message
                                        }
                                    }
                                },
                            ) { Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Send private comment") }
                        }
                    }
                }

                SubmissionReviewTab.Missing -> {
                    if (missingStudents.isEmpty()) {
                        InfoNote("All assigned students have submitted.")
                    } else {
                        missingStudents.forEach { missing ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = colors.surfaceContainerLow,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(missing.studentName, style = MaterialTheme.typography.titleSmall)
                                        Text(missing.studentNumber, style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                    }
                                    KoButton(
                                        text = "Excuse",
                                        enabled = isLive,
                                        onClick = {
                                            scope.launch {
                                                when (
                                                    val res = gradeFacultySubmission(
                                                        serverUrl = institution.serverUrl,
                                                        bearerToken = authToken!!,
                                                        classId = classId,
                                                        postId = post.id,
                                                        submissionId = null,
                                                        studentId = missing.studentId,
                                                        points = null,
                                                        feedback = "Excused",
                                                        isExcused = true,
                                                    )
                                                ) {
                                                    is KoApiResult.Success -> {
                                                        loadAll()
                                                        onGraded()
                                                        onShowMessage("${missing.studentName} marked excused")
                                                    }
                                                    is KoApiResult.Failure -> errorMsg = res.message
                                                }
                                            }
                                        },
                                        variant = KoButtonVariant.Tonal,
                                        size = KoButtonSize.Small,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FacultyPostCommentsSheet(
    classId: Long,
    post: FacultyClassPost,
    section: FacultySection,
    institution: InstitutionBrandConfig,
    authToken: String?,
    isLive: Boolean,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    var comments by remember(post.id) { mutableStateOf<List<ClassComment>>(emptyList()) }
    var loading by remember(post.id) { mutableStateOf(isLive) }
    var draft by remember(post.id) { mutableStateOf("") }
    var visibility by remember(post.id) { mutableStateOf("class") }
    var selectedStudentId by remember(post.id) { mutableStateOf<Long?>(null) }
    var errorMsg by remember(post.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(post.id, isLive) {
        if (!isLive) {
            loading = false
            return@LaunchedEffect
        }
        loading = true
        when (val res = fetchFacultyComments(institution.serverUrl, authToken!!, classId, post.id)) {
            is KoApiResult.Success -> comments = res.value
            is KoApiResult.Failure -> errorMsg = res.message
        }
        loading = false
    }

    KoBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = "Comments · ${post.title}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KoMorphChip(
                    label = "Class (${comments.count { !it.isPrivate }})",
                    selected = visibility == "class",
                    onClick = { visibility = "class" },
                )
                KoMorphChip(
                    label = "Private (${comments.count { it.isPrivate }})",
                    selected = visibility == "private",
                    icon = Icons.Outlined.Lock,
                    onClick = { visibility = "private" },
                )
            }

            if (visibility == "private" && section.roster.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    section.roster.forEach { st ->
                        val sid = st.enrollmentId ?: return@forEach
                        KoMorphChip(
                            label = st.name,
                            selected = selectedStudentId == sid,
                            onClick = { selectedStudentId = sid },
                        )
                    }
                }
            }

            if (loading) LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
            errorMsg?.let { KoErrorBanner(message = it) }

            val visible = comments.filter { it.visibility.equals(visibility, ignoreCase = true) }
            if (visible.isEmpty() && !loading) {
                Text("No $visibility comments yet.", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            } else {
                visible.forEach { c ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceContainer,
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(c.authorName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                Text(c.body, style = MaterialTheme.typography.bodySmall)
                            }
                            if (c.canDelete && isLive) {
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            if (deleteFacultyComment(institution.serverUrl, authToken!!, classId, post.id, c.id) is KoApiResult.Success) {
                                                comments = comments.filterNot { it.id == c.id }
                                            }
                                        }
                                    },
                                    modifier = Modifier.size(28.dp),
                                ) { Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", modifier = Modifier.size(16.dp), tint = colors.error) }
                            }
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                KoTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = if (visibility == "private") "Private comment…" else "Class comment…",
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    enabled = draft.isNotBlank() && isLive && (visibility == "class" || selectedStudentId != null),
                    onClick = {
                        val body = draft.trim()
                        scope.launch {
                            when (val res = postFacultyComment(institution.serverUrl, authToken!!, classId, post.id, body, visibility = visibility, studentId = if (visibility == "private") selectedStudentId else null)) {
                                is KoApiResult.Success -> {
                                    comments = comments + res.value
                                    draft = ""
                                }
                                is KoApiResult.Failure -> errorMsg = res.message
                            }
                        }
                    },
                ) { Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Send") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FacultyGradeSyncSheet(
    classId: Long,
    section: FacultySection,
    institution: InstitutionBrandConfig,
    authToken: String?,
    isLive: Boolean,
    onSynced: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val termOptions = remember(section.gradingPolicy) {
        val comps = section.gradingPolicy?.components.orEmpty()
        if (comps.isNotEmpty()) comps.map { it.key to it.label }
        else listOf("final" to "Final / Overall")
    }
    var selectedTermKey by remember(termOptions) { mutableStateOf(termOptions.last().first) }
    var preview by remember(selectedTermKey) { mutableStateOf<GradeSyncPreview?>(null) }
    var loading by remember(selectedTermKey) { mutableStateOf(isLive) }
    var committing by remember { mutableStateOf(false) }
    var errorMsg by remember(selectedTermKey) { mutableStateOf<String?>(null) }

    LaunchedEffect(selectedTermKey, isLive) {
        if (!isLive) {
            loading = false
            return@LaunchedEffect
        }
        loading = true
        errorMsg = null
        when (val res = previewFacultyGradeSync(institution.serverUrl, authToken!!, classId, selectedTermKey)) {
            is KoApiResult.Success -> preview = res.value
            is KoApiResult.Failure -> errorMsg = res.message
        }
        loading = false
    }

    KoBottomSheet(onDismissRequest = { if (!committing) onDismiss() }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = "Sync Classwork to Official Grades", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                text = "Review proposed term scores before updating unlocked enrollments. Finalized and registrar-verified rows are never overwritten.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                termOptions.forEach { (key, label) ->
                    KoMorphChip(label = label, selected = selectedTermKey == key, onClick = { selectedTermKey = key })
                }
            }

            if (loading) LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())
            errorMsg?.let { KoErrorBanner(message = it) }

            preview?.let { p ->
                if (p.isShs) {
                    InfoNote("Official SHS grades are managed through LIS and cannot be overwritten from classwork sync.")
                } else if (!p.canSync) {
                    InfoNote("No unlocked grade changes to sync.")
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile(label = "Will update", value = p.willUpdateCount.toString(), modifier = Modifier.weight(1f))
                    StatTile(label = "Locked", value = p.skippedLockedCount.toString(), modifier = Modifier.weight(1f))
                    StatTile(label = "Unchanged", value = p.unchangedCount.toString(), modifier = Modifier.weight(1f))
                }

                GroupedCard {
                    p.rows.forEachIndexed { idx, row ->
                        if (idx > 0) HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(row.studentName, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = "${row.currentTermScore ?: "—"} → ${row.proposedSymbol ?: row.proposedTermScore ?: "—"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (row.willUpdate) colors.primary else colors.onSurfaceVariant,
                                )
                                row.skipReason?.takeIf { it.isNotBlank() }?.let { rawReason ->
                                    Text(
                                        text = formatGradeSyncSkipReason(rawReason),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                }
                            }
                            StatusPill(
                                text = when {
                                    row.isLocked -> "Locked"
                                    row.willUpdate -> "Update"
                                    else -> "Skip"
                                },
                                tone = when {
                                    row.isLocked -> StatusTone.Warning
                                    row.willUpdate -> StatusTone.Success
                                    else -> StatusTone.Neutral
                                },
                            )
                        }
                    }
                }

                KoButton(
                    text = "Confirm & Sync (${p.willUpdateCount})",
                    loadingText = "Syncing…",
                    loading = committing,
                    enabled = !committing && p.canSync && !p.isShs && p.willUpdateCount > 0,
                    onClick = {
                        committing = true
                        errorMsg = null
                        scope.launch {
                            val res = commitFacultyGradeSync(institution.serverUrl, authToken!!, classId, selectedTermKey)
                            committing = false
                            when (res) {
                                is KoApiResult.Success -> onSynced(res.value.message)
                                is KoApiResult.Failure -> errorMsg = res.message
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

internal fun formatGradeSyncSkipReason(raw: String): String = when (raw.trim().lowercase()) {
    "no_classwork_scores" -> "No scores yet"
    "unchanged" -> "Up to date"
    "finalized" -> "Finalized · Locked"
    "verified" -> "Verified · Locked"
    else -> raw.trim().replace('_', ' ').replaceFirstChar { it.uppercaseChar() }
}
