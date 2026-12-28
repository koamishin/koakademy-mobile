package com.example.myapplication.ui

import com.example.myapplication.auth.InMemoryAppPreferences
import com.example.myapplication.portal.ClassGradingCategory
import com.example.myapplication.portal.ClassGradingConfig
import com.example.myapplication.portal.ClassGradingScoreMode
import com.example.myapplication.portal.ClassPostType
import com.example.myapplication.portal.FacultyPostUpsertRequest
import com.example.myapplication.portal.OfflineMutationKind
import com.example.myapplication.portal.PortalAccount
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.RosterStanding
import com.example.myapplication.portal.StudentSubmissionStatus
import com.example.myapplication.portal.SubmissionRubricScore
import com.example.myapplication.portal.facultyGradeMutationPayload
import com.example.myapplication.portal.facultySubmissionGradeMutationPayload
import com.example.myapplication.portal.parsePendingMutations
import com.example.myapplication.portal.serializePendingMutations
import com.example.myapplication.ui.faculty.formatGradeSyncSkipReason
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class KoFacultyApiParserTest {

    @BeforeTest
    fun resetDiagnostics() {
        KoErrorDiagnosticsStore.clear()
    }

    private data class CapturedHttpRequest(
        val method: String,
        val path: String,
        val query: String?,
        val body: String,
    )

    private fun withMockServer(
        handler: (CapturedHttpRequest) -> Pair<Int, String>,
        block: suspend (baseUrl: String, requests: MutableList<CapturedHttpRequest>) -> Unit,
    ) {
        val requests = mutableListOf<CapturedHttpRequest>()
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val bodyBytes = exchange.requestBody.use { it.readBytes() }
            val overrideMethod = exchange.requestHeaders.getFirst("X-HTTP-Method-Override")?.trim()?.uppercase()
            val effectiveMethod = if (exchange.requestMethod.equals("POST", ignoreCase = true) && !overrideMethod.isNullOrEmpty()) {
                overrideMethod
            } else {
                exchange.requestMethod.uppercase()
            }
            val captured = CapturedHttpRequest(
                method = effectiveMethod,
                path = exchange.requestURI.path,
                query = exchange.requestURI.rawQuery,
                body = bodyBytes.toString(Charsets.UTF_8),
            )
            requests += captured
            val (code, responseBody) = handler(captured)
            exchange.responseHeaders.add("Content-Type", "application/json")
            val bytes = responseBody.toByteArray(Charsets.UTF_8)
            exchange.sendResponseHeaders(code, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        try {
            runBlocking {
                block("http://127.0.0.1:${server.address.port}", requests)
            }
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun studentPortalPreservesRawGradesHighDecimalPrecisionGradingPolicyAndDueSoon() {
        val json = """
            {
              "data": {
                "student": {
                  "id": 1,
                  "student_id": "2026-0001",
                  "full_name": "Ada Santos",
                  "program": "BSCS",
                  "year_level": "2nd Year",
                  "section": "CS-2A"
                },
                "term": "First Semester · A.Y. 2026-2027",
                "term_gwa": "91.6250",
                "grading_policy": {
                  "name": "0–100% Four Decimals",
                  "input_type": "numeric",
                  "numeric_min": 0,
                  "numeric_max": 100,
                  "direction": "higher_is_better",
                  "decimal_places": 4,
                  "passing_threshold": 75,
                  "scale_label": "0.0000–100.0000",
                  "bands": [
                    { "symbol": "90–100", "min": 90, "max": 100, "outcome": "pass", "sort_order": 0 },
                    { "symbol": "75–89", "min": 75, "max": 89.9999, "outcome": "pass", "sort_order": 1 },
                    { "symbol": "0–74", "min": 0, "max": 74.9999, "outcome": "fail", "sort_order": 2 }
                  ],
                  "components": [
                    { "key": "prelim", "label": "Prelim", "weight": 30, "required": false, "sort_order": 0 },
                    { "key": "midterm", "label": "Midterm", "weight": 30, "required": true, "sort_order": 1 },
                    { "key": "final", "label": "Final", "weight": 40, "required": true, "sort_order": 2 }
                  ]
                },
                "courses": [
                  {
                    "id": 12,
                    "code": "CS 201",
                    "title": "Data Structures",
                    "units": 3,
                    "instructor": "Prof. Cruz",
                    "sessions": [],
                    "midterm_rating": "88.00",
                    "final_rating": "94.1250",
                    "final_grade": "91.6250",
                    "grade_symbol": "91.6250",
                    "grade_outcome": "pass",
                    "grade_quality_points": 3.75,
                    "components": { "prelim": null, "midterm": "88.00", "final": "94.1250" }
                  }
                ],
                "due_soon": [
                  {
                    "post_id": 70,
                    "class_id": 12,
                    "subject_code": "CS 201",
                    "section": "CS-2A",
                    "title": "BST Lab",
                    "type": "assignment",
                    "due_at": "2026-12-30T23:59:00+08:00",
                    "total_points": 100,
                    "is_overdue": false
                  }
                ],
                "finance": { "tuition_total": 0.0, "tuition_paid": 0.0, "tuition_balance": "₱0.00" },
                "announcements": []
              }
            }
        """.trimIndent()

        val parsed = assertNotNull(parseCachedStudentPortal(json))
        // Raw grades must NOT be coerced via hardcoded 1.00-5.00 lookup!
        val course = parsed.courses.first()
        assertEquals("88.00", course.midtermRating)
        assertEquals("94.1250", course.finalRating)
        assertEquals("91.6250", course.finalGrade)
        assertEquals("pass", course.gradeOutcome)
        assertEquals(3.75, course.gradeQualityPoints)
        assertNull(course.components["prelim"])
        assertEquals("94.1250", course.components["final"])

        val policy = assertNotNull(parsed.gradingPolicy)
        assertEquals(4, policy.decimalPlaces)
        assertEquals(100.0, policy.numericMax)
        assertEquals(3, policy.components.size)
        assertTrue(parsed.isHigherBetterGrading)
        assertEquals("91.6250", parsed.formattedTermGwa)
        assertEquals("Dean's list", parsed.academicStanding)

        assertEquals(1, parsed.dueSoon.size)
        assertEquals(70L, parsed.dueSoon[0].postId)
        assertEquals("BST Lab", parsed.dueSoon[0].title)
    }

    @Test
    fun fetchFacultyPortalFromServerLoadsMoreThanTenClassesWithPoliciesAndLockStates() {
        val classListJson = (1..12).joinToString(",") { id ->
            """{"id":$id,"subject_code":"CS-$id","subject_title":"Course $id","section":"S$id","classification":${if (id == 12) "\"shs\"" else "\"college\""},"enrolled_count":1,"schedules":[]}"""
        }
        withMockServer(
            handler = { req ->
                when {
                    req.method == "GET" && req.path == "/api/faculty/classes" ->
                        200 to """{"data":[$classListJson],"meta":{"faculty_name":"Prof. Ada"}}"""
                    req.method == "GET" && req.path == "/api/faculty/profile" ->
                        200 to """{"data":{"full_name":"Prof. Ada","department":"Computer Science","faculty_id_number":"FAC-01"}}"""
                    req.method == "GET" && req.path.startsWith("/api/faculty/classes/") -> {
                        val cid = req.path.substringAfterLast('/').toInt()
                        val isShs = cid == 12
                        200 to """
                            {
                              "data": {
                                "is_shs": $isShs,
                                "auto_average": true,
                                "grades_finalized": { "total": 1, "finalized": 1, "all_finalized": true, "any_finalized": true },
                                "grading_policy": {
                                  "name": "0–100%",
                                  "input_type": "numeric",
                                  "numeric_min": 0,
                                  "numeric_max": 100,
                                  "direction": "higher_is_better",
                                  "decimal_places": 2,
                                  "bands": [
                                    { "symbol": "75–100", "min": 75, "max": 100, "outcome": "pass", "sort_order": 0 },
                                    { "symbol": "0–74", "min": 0, "max": 74.99, "outcome": "fail", "sort_order": 1 }
                                  ],
                                  "components": [
                                    { "key": "midterm", "label": "Midterm", "weight": 50, "required": true },
                                    { "key": "final", "label": "Final", "weight": 50, "required": true }
                                  ]
                                },
                                "students": [
                                  {
                                    "enrollment_id": ${100 + cid},
                                    "student_id": "2026-00$cid",
                                    "full_name": "Student $cid",
                                    "grades": {
                                      "total_average": ${if (cid == 1) 70.0 else 90.0},
                                      "is_finalized": true,
                                      "is_verified": ${cid == 1},
                                      "symbol": "${if (cid == 1) "70.00" else "90.00"}",
                                      "outcome": "${if (cid == 1) "fail" else "pass"}",
                                      "quality_points": ${if (cid == 1) 1.0 else 3.5},
                                      "components": { "midterm": 88.0, "final": 92.0 }
                                    }
                                  }
                                ]
                              }
                            }
                        """.trimIndent()
                    }
                    else -> 404 to "{}"
                }
            },
        ) { baseUrl, _ ->
            val result = fetchFacultyPortalFromServer(
                serverUrl = baseUrl,
                token = "tok",
                fallbackAccount = PortalAccount(id = "fac", name = null, role = PortalRole.Faculty, affiliation = "Faculty"),
            )
            val ok = assertIs<KoPortalSyncResult.Success<com.example.myapplication.portal.FacultyPortalData>>(result)
            assertEquals(12, ok.data.sections.size)
            assertEquals(12L, ok.data.sections.last().classId)
            assertTrue(ok.data.sections.last().isShs)
            assertFalse(ok.data.sections.first().isShs)

            val firstSection = ok.data.sections.first()
            assertNotNull(firstSection.gradingPolicy)
            assertTrue(firstSection.allGradesFinalized)
            val student1 = firstSection.roster.first()
            assertEquals(101L, student1.enrollmentId)
            assertTrue(student1.isFinalized)
            assertTrue(student1.isVerified)
            assertTrue(student1.isGradeLocked)
            assertEquals(RosterStanding.AtRisk, student1.standing)
            assertEquals(88.0, student1.components["midterm"])
        }
    }

    @Test
    fun facultyGradeAndLmsClassworkApisParseAndSendExpectedPayloads() {
        withMockServer(
            handler = { req ->
                when {
                    req.method == "PATCH" && req.path == "/api/faculty/classes/12/enrollments/101/grades" ->
                        200 to """
                            {
                              "message": "Grades saved.",
                              "data": {
                                "enrollment_id": 101,
                                "prelim_grade": 88.5,
                                "midterm_grade": 90.25,
                                "finals_grade": 92.75,
                                "total_average": 90.75,
                                "grade_symbol": "A-",
                                "grade_outcome": "pass",
                                "grade_quality_points": 3.7,
                                "grading_components": { "prelim": 88.5, "midterm": 90.25, "final": 92.75 },
                                "is_finalized": false,
                                "is_verified": false
                              }
                            }
                        """.trimIndent()
                    req.method == "POST" && req.path == "/api/v1/faculty/classes/12/posts/45" ->
                        200 to """{"data":{"id":45,"class_id":12,"title":"Updated Lab","type":"assignment","topic_id":3,"grading_category_id":8,"term_period_key":"midterm","allow_unsubmit":false,"total_points":100}}"""
                    req.method == "GET" && req.path == "/api/v1/faculty/classes/12/posts/45/submissions" ->
                        200 to """
                            {
                              "data": {
                                "post": { "id": 45, "class_id": 12, "title": "Lab 1", "type": "assignment", "total_points": 50 },
                                "submissions": [
                                  {
                                    "id": 9,
                                    "class_post_id": 45,
                                    "student_id": 7,
                                    "student_number": "2026-0007",
                                    "student_name": "Ada Santos",
                                    "status": "graded",
                                    "points": 46.75,
                                    "attempt_number": 2,
                                    "rubric_scores": [
                                      { "criterion_index": 0, "title": "Correctness", "points": 46.75, "max_points": 50.0, "level_title": "Exemplary" }
                                    ],
                                    "attempts": [
                                      { "attempt_number": 2, "status": "graded", "points": 46.75 },
                                      { "attempt_number": 1, "status": "unsubmitted" }
                                    ]
                                  }
                                ],
                                "missing_students": [
                                  { "student_id": 8, "student_number": "2026-0008", "student_name": "Miguel Reyes", "enrollment_id": 102 }
                                ]
                              }
                            }
                        """.trimIndent()
                    req.method == "POST" && req.path == "/api/v1/faculty/classes/12/posts/45/submissions/excuse" ->
                        200 to """{"data":{"id":10,"class_post_id":45,"student_id":8,"student_name":"Miguel Reyes","status":"submitted","is_excused":true,"points":null}}"""
                    req.method == "GET" && req.path == "/api/v1/faculty/classes/12/topics" ->
                        200 to """{"data":[{"id":3,"class_id":12,"title":"Module 1","sort_order":1}]}"""
                    req.method == "POST" && req.path == "/api/v1/faculty/classes/12/topics/reorder" ->
                        200 to """{"data":[{"id":4,"class_id":12,"title":"Module 2","sort_order":0},{"id":3,"class_id":12,"title":"Module 1","sort_order":1}]}"""
                    req.method == "POST" && req.path == "/api/v1/faculty/classes/12/posts/45/comments" ->
                        201 to """{"data":{"id":20,"class_id":12,"class_post_id":45,"author_name":"Prof. Ada","author_role":"faculty","student_id":7,"visibility":"private","body":"Nice fix","can_delete":true}}"""
                    req.method == "PUT" && req.path == "/api/v1/faculty/classes/12/grading-setup" ->
                        200 to """{"data":{"preset_key":"deped_shs","score_entry_mode":"raw_points","transmutation_enabled":true,"drop_lowest_enabled":false,"treat_missing_as_zero":false,"allow_excused":true,"categories":[{"id":1,"key":"written_work","label":"Written Work","weight":25,"sort_order":0},{"id":2,"key":"performance_task","label":"Performance Task","weight":50,"sort_order":1},{"id":3,"key":"quarterly_assessment","label":"Quarterly Assessment","weight":25,"sort_order":2}]}}"""
                    req.method == "GET" && req.path == "/api/v1/faculty/classes/12/classwork-gradebook" ->
                        200 to """
                            {
                              "data": {
                                "class_id": 12,
                                "config": { "preset_key": "deped_shs", "score_entry_mode": "raw_points", "categories": [{"key":"written_work","label":"Written Work","weight":100}] },
                                "posts": [{ "id": 45, "title": "Lab 1", "type": "assignment", "total_points": 50 }],
                                "students": [
                                  {
                                    "enrollment_id": 101,
                                    "student_id": 7,
                                    "student_name": "Ada Santos",
                                    "cells": { "45": { "score": 46.75, "percentage": 93.5, "status": "graded", "is_late": false, "is_excused": false } },
                                    "category_averages": { "written_work": 93.5 },
                                    "overall_percentage": 93.5,
                                    "proposed_grade": "1.25",
                                    "proposed_numeric": 1.25,
                                    "proposed_outcome": "pass"
                                  }
                                ]
                              }
                            }
                        """.trimIndent()
                    req.method == "GET" && req.path == "/api/v1/faculty/classes/12/grades/sync-preview" ->
                        200 to """
                            {
                              "data": {
                                "term_period_key": "midterm",
                                "term_label": "Midterm",
                                "is_shs": false,
                                "can_sync": true,
                                "rows": [
                                  { "enrollment_id": 101, "student_id": "2026-0007", "student_name": "Ada Santos", "current_term_score": "88.00", "proposed_term_score": "93.50", "proposed_outcome": "pass", "delta": 5.5, "is_finalized": false, "is_verified": false, "will_update": true },
                                  { "enrollment_id": 102, "student_id": "2026-0008", "student_name": "Miguel Reyes", "current_term_score": "90.00", "proposed_term_score": "91.00", "is_finalized": true, "is_verified": false, "will_update": false, "skip_reason": "Finalized" }
                                ],
                                "summary": { "total": 2, "will_update": 1, "skipped_locked": 1, "unchanged": 0 }
                              }
                            }
                        """.trimIndent()
                    req.method == "POST" && req.path == "/api/v1/faculty/classes/12/grades/sync-from-classwork" ->
                        200 to """{"message":"Synced 1 grade.","data":{"updated_count":1,"skipped_locked_count":1}}"""
                    else -> 404 to "{}"
                }
            },
        ) { baseUrl, requests ->
            val savedGrade = assertIs<KoApiResult.Success<com.example.myapplication.portal.FacultyGradeSaveResult>>(
                saveFacultyEnrollmentGrade(
                    serverUrl = baseUrl,
                    bearerToken = "tok",
                    classId = 12L,
                    enrollmentId = 101L,
                    components = mapOf("prelim" to 88.5, "midterm" to 90.25, "final" to 92.75),
                    average = 90.75,
                    gradeSymbol = "A-",
                ),
            )
            assertEquals(90.75, savedGrade.value.totalAverage)
            assertEquals("A-", savedGrade.value.gradeSymbol)
            assertEquals(92.75, savedGrade.value.components["final"])

            val updatedPost = assertIs<KoApiResult.Success<com.example.myapplication.portal.FacultyClassPost>>(
                updateFacultyClassPost(
                    serverUrl = baseUrl,
                    bearerToken = "tok",
                    classId = 12L,
                    postId = 45L,
                    request = FacultyPostUpsertRequest(
                        title = "Updated Lab",
                        topicId = 3L,
                        gradingCategoryId = 8L,
                        termPeriodKey = "midterm",
                        allowUnsubmit = false,
                        totalPoints = 100,
                    ),
                    attachments = emptyList(),
                    existingAttachments = emptyList(),
                    attachmentsPresent = true,
                ),
            )
            assertFalse(updatedPost.value.allowUnsubmit)
            val multipartBody = requests.last().body
            assertTrue(multipartBody.contains("name=\"_method\"") && multipartBody.contains("PUT"))
            assertTrue(multipartBody.contains("name=\"attachments_present\"") && multipartBody.contains("1"))

            val subsPayload = assertIs<KoApiResult.Success<com.example.myapplication.portal.FacultyPostSubmissionsPayload>>(
                fetchFacultyPostSubmissions(baseUrl, "tok", 12L, 45L),
            )
            assertEquals(1, subsPayload.value.submissions.size)
            assertEquals(46.75, subsPayload.value.submissions[0].points)
            assertEquals(2, subsPayload.value.submissions[0].attempts.size)
            assertEquals(1, subsPayload.value.missingStudents.size)
            assertEquals("Miguel Reyes", subsPayload.value.missingStudents[0].studentName)

            val excused = assertIs<KoApiResult.Success<com.example.myapplication.portal.FacultySubmissionItem>>(
                gradeFacultySubmission(
                    serverUrl = baseUrl,
                    bearerToken = "tok",
                    classId = 12L,
                    postId = 45L,
                    submissionId = null,
                    studentId = 8L,
                    points = null,
                    isExcused = true,
                ),
            )
            assertTrue(excused.value.isExcused)

            val topics = assertIs<KoApiResult.Success<List<com.example.myapplication.portal.ClassTopic>>>(
                fetchFacultyClassTopics(baseUrl, "tok", 12L),
            )
            assertEquals(1, topics.value.size)

            val reordered = assertIs<KoApiResult.Success<List<com.example.myapplication.portal.ClassTopic>>>(
                reorderFacultyClassTopics(baseUrl, "tok", 12L, listOf(4L, 3L)),
            )
            assertEquals(listOf(4L, 3L), reordered.value.map { it.id })

            val privateReply = assertIs<KoApiResult.Success<com.example.myapplication.portal.ClassComment>>(
                postFacultyComment(baseUrl, "tok", 12L, 45L, body = "Nice fix", visibility = "private", studentId = 7L),
            )
            assertTrue(privateReply.value.isPrivate)
            assertEquals(7L, privateReply.value.studentId)

            val setup = assertIs<KoApiResult.Success<ClassGradingConfig>>(
                updateFacultyGradingSetup(
                    baseUrl,
                    "tok",
                    12L,
                    ClassGradingConfig(
                        presetKey = "deped_shs",
                        scoreEntryMode = ClassGradingScoreMode.RawPoints,
                        transmutationEnabled = true,
                        categories = listOf(
                            ClassGradingCategory(key = "written_work", label = "Written Work", weight = 25.0),
                            ClassGradingCategory(key = "performance_task", label = "Performance Task", weight = 50.0),
                            ClassGradingCategory(key = "quarterly_assessment", label = "Quarterly Assessment", weight = 25.0),
                        ),
                    ),
                ),
            )
            assertTrue(setup.value.transmutationEnabled)
            assertEquals(3, setup.value.categories.size)

            val matrix = assertIs<KoApiResult.Success<com.example.myapplication.portal.ClassworkGradebookMatrix>>(
                fetchFacultyClassworkGradebook(baseUrl, "tok", 12L),
            )
            assertEquals(1, matrix.value.students.size)
            assertEquals(46.75, matrix.value.students[0].cells[45L]?.score)
            assertEquals("1.25", matrix.value.students[0].proposedGrade)

            val preview = assertIs<KoApiResult.Success<com.example.myapplication.portal.GradeSyncPreview>>(
                previewFacultyGradeSync(baseUrl, "tok", 12L, "midterm"),
            )
            assertEquals(1, preview.value.willUpdateCount)
            assertEquals(1, preview.value.skippedLockedCount)
            assertTrue(preview.value.rows[0].willUpdate)
            assertFalse(preview.value.rows[1].willUpdate)
            assertTrue(preview.value.rows[1].isLocked)

            val commit = assertIs<KoApiResult.Success<com.example.myapplication.portal.GradeSyncCommitResult>>(
                commitFacultyGradeSync(baseUrl, "tok", 12L, "midterm", listOf(101L)),
            )
            assertEquals(1, commit.value.updatedCount)
            assertEquals(1, commit.value.skippedLockedCount)
        }
    }

    @Test
    fun offlineFacultyGradeAndSubmissionMutationsRoundTripAndDropPermanent403And422Failures() {
        val gradePayload = facultyGradeMutationPayload(
            classId = 12L,
            enrollmentId = 101L,
            componentsJson = """{"midterm":90.5,"final":93.0}""",
            average = 91.75,
            gradeSymbol = "A",
            remarks = "Offline update",
        )
        val subPayload = facultySubmissionGradeMutationPayload(
            classId = 12L,
            postId = 45L,
            submissionId = 9L,
            studentId = 7L,
            points = 46.5,
            feedback = "Good work",
            isExcused = false,
            rubricScoresJson = """[{"criterion_index":0,"title":"Correctness","points":46.5,"max_points":50}]""",
        )

        val prefs = InMemoryAppPreferences()
        val controller = OfflineMutationQueueController(prefs)
        controller.enqueue(OfflineMutationKind.FacultyGrade, "Locked enrollment", gradePayload, dedupeKey = "g-101")
        controller.enqueue(OfflineMutationKind.FacultySubmissionGrade, "Invalid points", subPayload, dedupeKey = "s-9")
        controller.enqueue(OfflineMutationKind.FacultyGrade, "Valid enrollment", gradePayload + ("enrollment_id" to "102"), dedupeKey = "g-102")

        // Persistence round-trip check
        val roundTripped = parsePendingMutations(serializePendingMutations(controller.pending))
        assertEquals(3, roundTripped.size)
        assertEquals(OfflineMutationKind.FacultyGrade, roundTripped[0].kind)
        assertEquals(OfflineMutationKind.FacultySubmissionGrade, roundTripped[1].kind)
        assertEquals("91.75", roundTripped[0].payload["average"])

        withMockServer(
            handler = { req ->
                when {
                    req.method == "PATCH" && req.path == "/api/faculty/classes/12/enrollments/101/grades" ->
                        403 to """{"code":"GRADES_FINALIZED","message":"Grades are already finalized."}"""
                    req.method == "POST" && req.path == "/api/v1/faculty/classes/12/posts/45/submissions/9/grade" ->
                        422 to """{"message":"Points cannot exceed total_points.","errors":{"points":["Points cannot exceed total_points."]}}"""
                    req.method == "PATCH" && req.path == "/api/faculty/classes/12/enrollments/102/grades" ->
                        200 to """{"message":"Saved","data":{"enrollment_id":102,"total_average":91.75}}"""
                    else -> 503 to """{"message":"Service unavailable"}"""
                }
            },
        ) { baseUrl, _ ->
            val synced = controller.flush(
                serverUrl = baseUrl,
                token = "tok",
                isNetworkAvailable = { true },
            )
            // 1 synced cleanly; 403 and 422 dropped as permanent errors (no infinite retry loop!)
            assertEquals(1, synced)
            assertTrue(controller.pending.isEmpty())
            val err = assertNotNull(controller.lastPermanentError)
            assertTrue(err.contains("Locked enrollment"))
            assertTrue(err.contains("Invalid points"))
        }

        // Transient 503 must remain queued with attempts incremented
        controller.enqueue(OfflineMutationKind.FacultyGrade, "Retryable enrollment", gradePayload + ("enrollment_id" to "103"))
        withMockServer(
            handler = { 503 to """{"message":"Service temporarily unavailable"}""" },
        ) { baseUrl, _ ->
            val synced = controller.flush(baseUrl, "tok", isNetworkAvailable = { true })
            assertEquals(0, synced)
            assertEquals(1, controller.pending.size)
            assertEquals(1, controller.pending[0].attempts)
        }
    }

    @Test
    fun formatGradeSyncSkipReasonMapsRawApiCodesToReadableLabels() {
        assertEquals("No scores yet", formatGradeSyncSkipReason("no_classwork_scores"))
        assertEquals("Up to date", formatGradeSyncSkipReason("unchanged"))
        assertEquals("Finalized · Locked", formatGradeSyncSkipReason("finalized"))
        assertEquals("Verified · Locked", formatGradeSyncSkipReason("verified"))
        assertEquals("Pending review", formatGradeSyncSkipReason("pending_review"))
    }
}
