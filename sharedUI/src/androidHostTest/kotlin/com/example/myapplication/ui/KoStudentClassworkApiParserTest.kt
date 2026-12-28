package com.example.myapplication.ui

import com.example.myapplication.portal.ClassPostType
import com.example.myapplication.portal.PortalRole
import com.example.myapplication.portal.StudentSubmissionStatus
import com.example.myapplication.server.DEFAULT_CAPABILITIES
import com.example.myapplication.server.InstitutionDirectory
import com.example.myapplication.server.KoCapabilities
import com.example.myapplication.ui.portal.PortalTab
import com.example.myapplication.ui.portal.tabsFor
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

class KoStudentClassworkApiParserTest {

    @BeforeTest
    fun resetDiagnostics() {
        KoErrorDiagnosticsStore.clear()
    }

    private fun withMockServer(
        handler: (method: String, path: String) -> Pair<Int, String>,
        block: suspend (baseUrl: String) -> Unit,
    ) {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { exchange ->
            val (code, body) = handler(exchange.requestMethod, exchange.requestURI.path)
            exchange.responseHeaders.add("Content-Type", "application/json")
            val bytes = body.toByteArray(Charsets.UTF_8)
            exchange.sendResponseHeaders(code, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()
        try {
            runBlocking {
                block("http://127.0.0.1:${server.address.port}")
            }
        } finally {
            server.stop(0)
        }
    }

    @Test
    fun studentTabsRemainStrictlyFourWhetherLmsClassroomIsEnabledOrDisabled() {
        val expected = listOf(
            PortalTab.StudentHome,
            PortalTab.StudentSchedule,
            PortalTab.StudentGrades,
            PortalTab.StudentFinance,
        )

        val lmsEnabled = InstitutionDirectory.defaultPreview().copy(
            capabilities = DEFAULT_CAPABILITIES + KoCapabilities.LMS_CLASSROOM,
        )
        val lmsDisabled = InstitutionDirectory.defaultPreview().copy(
            capabilities = DEFAULT_CAPABILITIES - KoCapabilities.LMS_CLASSROOM,
        )

        assertTrue(lmsEnabled.supports(KoCapabilities.LMS_CLASSROOM))
        assertFalse(lmsDisabled.supports(KoCapabilities.LMS_CLASSROOM))
        assertEquals(expected, tabsFor(PortalRole.Student, lmsEnabled))
        assertEquals(expected, tabsFor(PortalRole.Student, lmsDisabled))
    }

    @Test
    fun parseStudentPortalFromObjParsesCourseIdsAndHandlesMissingOrZeroIds() {
        val json = """
            {
              "data": {
                "student": {
                  "id": 1,
                  "student_id": "2026-0001",
                  "full_name": "John Student",
                  "program": "BSCS",
                  "year_level": "2nd Year",
                  "section": "CS-2A"
                },
                "term": "First Semester · A.Y. 2026-2027",
                "courses": [
                  {
                    "id": 12,
                    "code": "CS 201",
                    "title": "Data Structures",
                    "units": 3,
                    "instructor": "Prof. Marisol Cruz",
                    "sessions": []
                  },
                  {
                    "id": "44",
                    "code": "CS 210",
                    "title": "OOP",
                    "units": 3,
                    "instructor": "Prof. Marisol Cruz",
                    "sessions": []
                  },
                  {
                    "id": 0,
                    "code": "PE 102",
                    "title": "Physical Fitness",
                    "units": 2,
                    "instructor": "Coach Joel",
                    "sessions": []
                  },
                  {
                    "code": "NSTP 1",
                    "title": "Civic Welfare",
                    "units": 3,
                    "instructor": "TBA",
                    "sessions": []
                  }
                ],
                "finance": { "tuition_total": 0.0, "tuition_paid": 0.0, "tuition_balance": "₱0.00" },
                "announcements": []
              }
            }
        """.trimIndent()

        val parsed = assertNotNull(parseCachedStudentPortal(json))
        assertEquals(4, parsed.courses.size)
        assertEquals(12L, parsed.courses[0].id)
        assertEquals(44L, parsed.courses[1].id)
        assertNull(parsed.courses[2].id)
        assertNull(parsed.courses[3].id)
    }

    @Test
    fun parsesStudentClassesOverviewWithDueSoonAndNullOptionalFields() {
        val json = """
            {
              "data": [
                {
                  "id": 12,
                  "subject_code": "CS 201",
                  "subject_title": "Data Structures",
                  "section": "CS-2A",
                  "school_year": "2026 - 2027",
                  "semester": 1,
                  "instructor": "Prof. Marisol Cruz",
                  "room": "Room 304",
                  "posts_count": 4,
                  "pending_assignments_count": 2,
                  "next_due_at": "2026-12-30T23:59:59+08:00"
                },
                {
                  "id": 15,
                  "code": "GE 105",
                  "title": "Ethics",
                  "posts_count": -1,
                  "pending_assignments_count": 0,
                  "next_due_at": null
                }
              ],
              "due_soon": [
                {
                  "post_id": 45,
                  "class_id": 12,
                  "subject_code": "CS 201",
                  "section": "CS-2A",
                  "title": "Tree Traversal Lab",
                  "type": "assignment",
                  "due_date": "2026-12-30",
                  "due_at": "2026-12-30T23:59:59+08:00",
                  "late_policy": "mark_late",
                  "total_points": 100,
                  "is_overdue": false
                },
                {
                  "id": 46,
                  "class_id": 12,
                  "title": "Ungraded Reflection",
                  "type": "activity",
                  "due_date": "2026-12-27",
                  "due_at": null,
                  "late_policy": null,
                  "total_points": null,
                  "is_overdue": true
                }
              ]
            }
        """.trimIndent()

        val overview = assertNotNull(parseStudentClassesOverview(json))
        assertEquals(2, overview.classes.size)
        val firstClass = overview.classes[0]
        assertEquals(12L, firstClass.id)
        assertEquals("CS 201", firstClass.subjectCode)
        assertEquals("Data Structures", firstClass.subjectTitle)
        assertEquals("CS-2A", firstClass.section)
        assertEquals(4, firstClass.postsCount)
        assertEquals(2, firstClass.pendingAssignmentsCount)
        assertEquals("2026-12-30T23:59:59+08:00", firstClass.nextDueAt)

        val secondClass = overview.classes[1]
        assertEquals(15L, secondClass.id)
        assertEquals("GE 105", secondClass.subjectCode)
        assertEquals(0, secondClass.postsCount)
        assertNull(secondClass.nextDueAt)

        assertEquals(2, overview.dueSoon.size)
        assertEquals(45L, overview.dueSoon[0].postId)
        assertEquals(100, overview.dueSoon[0].totalPoints)
        assertFalse(overview.dueSoon[0].isOverdue)

        assertEquals(46L, overview.dueSoon[1].postId)
        assertEquals(ClassPostType.Activity, overview.dueSoon[1].type)
        assertNull(overview.dueSoon[1].totalPoints)
        assertTrue(overview.dueSoon[1].isOverdue)

        assertNull(parseStudentClassesOverview("not valid json"))
        assertNull(parseStudentClassesOverview("[]"))
    }

    @Test
    fun parsesStudentClassWorkspaceWithRubricAttachmentsLatePolicyAndNullTotalPointsGrade() {
        val json = """
            {
              "data": {
                "class": {
                  "id": 12,
                  "subject_code": "CS 201",
                  "subject_title": "Data Structures",
                  "section": "CS-2A",
                  "school_year": "2026 - 2027",
                  "semester": 1,
                  "instructor": "Prof. Marisol Cruz",
                  "room": "Room 304",
                  "allow_late_submissions": true
                },
                "posts": [
                  {
                    "id": 45,
                    "class_id": 12,
                    "title": "Tree Traversal Lab",
                    "content": "Implement BFS and DFS.",
                    "type": "assignment",
                    "publication_status": "published",
                    "published_at": "2026-12-27T08:00:00+08:00",
                    "status": "in_progress",
                    "priority": "high",
                    "start_date": "2026-12-27",
                    "due_date": "2026-12-26",
                    "due_at": "2026-12-26T23:59:59+08:00",
                    "late_policy": "mark_late",
                    "effective_late_policy": "mark_late",
                    "is_overdue": true,
                    "can_submit": false,
                    "total_points": 100,
                    "attachments": [
                      {
                        "name": "spec.pdf",
                        "path": "class-post-attachments/abc.pdf",
                        "url": "/api/v1/student/classes/12/posts/attachments/abc.pdf",
                        "kind": "file"
                      },
                      {
                        "name": "Reference Slides",
                        "path": null,
                        "url": "https://example.com/slides",
                        "kind": "link"
                      }
                    ],
                    "assignment": {
                      "instruction": "Upload PDF or code zip.",
                      "audience_mode": "specific_students",
                      "assigned_student_ids": [7, 9],
                      "rubric": [
                        {
                          "title": "Correctness",
                          "points": 60,
                          "description": "Edge case coverage",
                          "levels": [
                            { "title": "Exemplary", "points": 60, "description": "All tests pass" },
                            { "title": "Developing", "points": 30, "description": "Partial pass" }
                          ]
                        }
                      ]
                    },
                    "my_submission": {
                      "id": 9,
                      "content": "Attached solution",
                      "status": "graded",
                      "is_late": true,
                      "points": 88,
                      "feedback": "Late penalty applied; traversal logic is solid.",
                      "submitted_at": "2026-12-27T10:15:00+08:00",
                      "graded_at": "2026-12-28T14:00:00+08:00",
                      "attachments": [
                        {
                          "name": "solution.pdf",
                          "path": "class-post-submissions/xyz.pdf",
                          "url": "/api/v1/student/classes/12/posts/45/submissions/attachments/xyz.pdf",
                          "kind": "file"
                        }
                      ]
                    },
                    "created_at": "2026-12-25T08:00:00+08:00"
                  },
                  {
                    "id": 46,
                    "class_id": 12,
                    "title": "Formative Reflection",
                    "content": "Write 2 paragraphs.",
                    "type": "activity",
                    "publication_status": "published",
                    "due_at": "2026-12-30T17:00:00+08:00",
                    "late_policy": null,
                    "effective_late_policy": "mark_late",
                    "is_overdue": false,
                    "can_submit": false,
                    "total_points": null,
                    "attachments": [],
                    "my_submission": {
                      "id": 10,
                      "content": "My reflection text",
                      "status": "graded",
                      "is_late": false,
                      "points": 15,
                      "feedback": "Great insights without a fixed cap.",
                      "submitted_at": "2026-12-28T09:00:00+08:00",
                      "graded_at": "2026-12-28T11:00:00+08:00",
                      "attachments": []
                    }
                  },
                  {
                    "id": 47,
                    "title": "Closed Quiz",
                    "type": "quiz",
                    "is_overdue": true,
                    "effective_late_policy": "block"
                  }
                ]
              }
            }
        """.trimIndent()

        val workspace = assertNotNull(parseStudentClassWorkspace(json))
        assertEquals(12L, workspace.classInfo.id)
        assertTrue(workspace.classInfo.allowLateSubmissions)
        assertEquals(3, workspace.classInfo.postsCount)
        assertEquals(1, workspace.classInfo.pendingAssignmentsCount)
        assertEquals(3, workspace.posts.size)

        val lab = workspace.posts[0]
        assertEquals(45L, lab.id)
        assertEquals(ClassPostType.Assignment, lab.type)
        assertEquals("in_progress", lab.workflowStatus)
        assertEquals("2026-12-26T23:59:59+08:00", lab.dueAt)
        assertEquals("mark_late", lab.latePolicy)
        assertEquals("mark_late", lab.effectiveLatePolicy)
        assertTrue(lab.isOverdue)
        assertFalse(lab.canSubmit)
        assertEquals("Upload PDF or code zip.", lab.instruction)
        assertEquals("specific_students", lab.audienceMode)

        assertEquals(2, lab.attachments.size)
        assertEquals("spec.pdf", lab.attachments[0].name)
        assertEquals("class-post-attachments/abc.pdf", lab.attachments[0].path)
        assertFalse(lab.attachments[0].isLink)
        assertEquals("Reference Slides", lab.attachments[1].name)
        assertNull(lab.attachments[1].path)
        assertTrue(lab.attachments[1].isLink)

        assertEquals(1, lab.rubric.size)
        assertEquals("Correctness", lab.rubric[0].title)
        assertEquals(60, lab.rubric[0].points)
        assertEquals(2, lab.rubric[0].levels.size)
        assertEquals("Exemplary", lab.rubric[0].levels[0].title)

        val sub1 = assertNotNull(lab.mySubmission)
        assertEquals(9L, sub1.id)
        assertEquals(StudentSubmissionStatus.Graded, sub1.status)
        assertTrue(sub1.isLate)
        assertEquals(88, sub1.points)
        assertEquals("88 / 100", lab.scoreLabel())
        assertEquals("Late penalty applied; traversal logic is solid.", sub1.feedback)
        assertEquals(1, sub1.attachments.size)
        assertEquals("solution.pdf", sub1.attachments[0].name)
        assertEquals("class-post-submissions/xyz.pdf", sub1.attachments[0].path)

        val reflection = workspace.posts[1]
        assertEquals(ClassPostType.Activity, reflection.type)
        assertNull(reflection.totalPoints)
        assertNull(reflection.latePolicy)
        assertEquals("mark_late", reflection.effectiveLatePolicy)
        val sub2 = assertNotNull(reflection.mySubmission)
        assertEquals(15, sub2.points)
        assertTrue(sub2.isGraded)
        assertEquals("15 pts", reflection.scoreLabel())
        assertEquals("Great insights without a fixed cap.", sub2.feedback)

        val closedQuiz = workspace.posts[2]
        assertEquals(12L, closedQuiz.classId)
        assertEquals(ClassPostType.Quiz, closedQuiz.type)
        assertFalse(closedQuiz.canSubmit)
        assertTrue(closedQuiz.isSubmissionBlockedByDeadline)

        assertNull(parseStudentClassWorkspace("""{"data":{}}"""))
        assertNull(parseStudentClassWorkspace("bad-json"))
    }

    @Test
    fun parsesSubmissionResponseAndHandlesMissingFields() {
        val successJson = """
            {
              "message": "Assignment submitted successfully.",
              "data": {
                "id": 77,
                "content": "Final writeup",
                "status": "submitted",
                "is_late": true,
                "points": null,
                "feedback": null,
                "submitted_at": "2026-12-28T16:00:00+08:00",
                "graded_at": null,
                "attachments": [
                  {
                    "name": "writeup.pdf",
                    "path": "class-post-submissions/writeup.pdf",
                    "url": "/api/v1/student/classes/12/posts/45/submissions/attachments/writeup.pdf",
                    "kind": "file"
                  }
                ]
              }
            }
        """.trimIndent()

        val result = assertNotNull(parseStudentSubmissionResponse(successJson))
        assertEquals("Assignment submitted successfully.", result.message)
        assertEquals(77L, result.submission.id)
        assertEquals(StudentSubmissionStatus.Submitted, result.submission.status)
        assertTrue(result.submission.isLate)
        assertNull(result.submission.points)
        assertNull(result.submission.feedback)
        assertEquals(1, result.submission.attachments.size)
        assertEquals("writeup.pdf", result.submission.attachments[0].name)

        assertNull(parseStudentSubmissionResponse("""{"message":"Missing data"}"""))
        assertNull(parseStudentSubmissionResponse("""{"data":{"content":"no id"}}"""))
        assertNull(parseStudentSubmissionResponse("not-json"))
    }

    @Test
    fun attachmentUrlResolverRebasesLocalApiUrlsAndGuardsBearerTokenOrigin() {
        assertEquals(
            "http://10.0.2.2:8000/api/v1/student/classes/12/posts/attachments/abc.pdf",
            resolveClassworkAttachmentUrl(
                "http://10.0.2.2:8000",
                "http://127.0.0.1:8000/api/v1/student/classes/12/posts/attachments/abc.pdf",
            ),
        )
        assertEquals(
            "https://portal.school.edu.ph/api/v1/student/classes/12/posts/attachments/abc.pdf",
            resolveClassworkAttachmentUrl(
                "https://portal.school.edu.ph",
                "/api/v1/student/classes/12/posts/attachments/abc.pdf",
            ),
        )
        // Cross-origin HTTPS /api/ URLs must NOT be rewritten to baseUrl
        assertEquals(
            "https://cdn.other-host.test/api/v1/files/abc.pdf",
            resolveClassworkAttachmentUrl(
                "https://portal.school.edu.ph",
                "https://cdn.other-host.test/api/v1/files/abc.pdf",
            ),
        )
        assertNull(
            resolveClassworkAttachmentUrl(
                "https://portal.school.edu.ph",
                "http://insecure.example.com/files/abc.pdf",
            ),
        )
        assertNull(resolveClassworkAttachmentUrl("", "/api/v1/test"))

        // Bearer token only sent for same-origin (scheme, host, port) + /api/ prefix
        assertTrue(
            shouldSendClassworkBearerToken(
                "https://portal.school.edu.ph/api/v1/student/classes/12/posts/attachments/abc.pdf",
                "https://portal.school.edu.ph",
            ),
        )
        assertTrue(
            shouldSendClassworkBearerToken(
                "http://10.0.2.2:8000/api/v1/student/classes/12/posts/attachments/abc.pdf",
                "http://10.0.2.2:8000/",
            ),
        )
        assertFalse(
            shouldSendClassworkBearerToken(
                "https://cdn.other-host.test/api/v1/files/abc.pdf",
                "https://portal.school.edu.ph",
            ),
        )
        assertFalse(
            shouldSendClassworkBearerToken(
                "https://portal.school.edu.ph:8443/api/v1/files/abc.pdf",
                "https://portal.school.edu.ph",
            ),
        )
        assertFalse(
            shouldSendClassworkBearerToken(
                "http://portal.school.edu.ph/api/v1/files/abc.pdf",
                "https://portal.school.edu.ph",
            ),
        )
        assertFalse(
            shouldSendClassworkBearerToken(
                "https://portal.school.edu.ph/storage/public/abc.pdf",
                "https://portal.school.edu.ph",
            ),
        )
    }

    @Test
    fun clientHandlesCapabilityDisabledNotFoundValidationAndMalformedResponses() {
        withMockServer(
            handler = { method, path ->
                when {
                    method == "GET" && path == "/api/v1/student/classes" ->
                        403 to """{"code":"CAPABILITY_DISABLED","message":"LMS classroom disabled."}"""
                    method == "GET" && path == "/api/v1/student/classes/12" ->
                        200 to "{broken-json"
                    method == "POST" && path == "/api/v1/student/classes/12/posts/45/submit" ->
                        422 to """{"message":"The submission deadline for this assignment has passed.","errors":{"due_at":["The submission deadline for this assignment has passed."]}}"""
                    else ->
                        404 to """{"message":"Not found"}"""
                }
            },
        ) { baseUrl ->
            val overviewRes = fetchStudentClassesOverview(baseUrl, "test-token")
            val overviewFail = assertIs<KoApiResult.Failure>(overviewRes)
            assertTrue(overviewFail.unsupported)

            val workspaceRes = fetchStudentClassWorkspace(baseUrl, "test-token", 12L)
            val workspaceFail = assertIs<KoApiResult.Failure>(workspaceRes)
            assertFalse(workspaceFail.unsupported)
            assertEquals(KoErrorCategory.DecodeError, workspaceFail.error?.category)

            val submitRes = submitStudentAssignment(
                serverUrl = baseUrl,
                bearerToken = "test-token",
                classId = 12L,
                postId = 45L,
                content = "Late answer",
            )
            val submitFail = assertIs<KoApiResult.Failure>(submitRes)
            assertFalse(submitFail.unsupported)
            assertEquals(422, submitFail.error?.httpStatus)
            assertTrue(submitFail.message.contains("deadline", ignoreCase = true))
        }
    }
}
