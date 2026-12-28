package com.example.myapplication.portal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GradingScaleLogicTest {

    private fun percentagePolicy(decimalPlaces: Int = 2) = StudentGradingPolicy(
        name = "DepEd 0–100%",
        inputType = "numeric",
        numericMin = 0.0,
        numericMax = 100.0,
        direction = "higher_is_better",
        decimalPlaces = decimalPlaces,
        passingThreshold = 75.0,
        bands = listOf(
            GradingPolicyBand(symbol = "90–100", min = 90.0, max = 100.0, outcome = "pass", sortOrder = 0),
            GradingPolicyBand(symbol = "75–89", min = 75.0, max = 89.9999, outcome = "pass", sortOrder = 1),
            GradingPolicyBand(symbol = "0–74", min = 0.0, max = 74.9999, outcome = "fail", sortOrder = 2),
        ),
    )

    private fun phPointPolicy(decimalPlaces: Int = 2) = StudentGradingPolicy(
        name = "Philippine 1.00–5.00",
        inputType = "numeric",
        numericMin = 1.0,
        numericMax = 5.0,
        direction = "lower_is_better",
        decimalPlaces = decimalPlaces,
        passingThreshold = 3.0,
        bands = listOf(
            GradingPolicyBand(symbol = "1.00", min = 1.0, max = 1.0, outcome = "pass", sortOrder = 0),
            GradingPolicyBand(symbol = "1.25–3.00", min = 1.0001, max = 3.0, outcome = "pass", sortOrder = 1),
            GradingPolicyBand(symbol = "5.00", min = 3.0001, max = 5.0, outcome = "fail", sortOrder = 2),
        ),
    )

    private fun gpaFourPointPolicy(decimalPlaces: Int = 3) = StudentGradingPolicy(
        name = "4.000 GPA Scale",
        inputType = "numeric",
        numericMin = 0.0,
        numericMax = 4.0,
        direction = "higher_is_better",
        decimalPlaces = decimalPlaces,
        passingThreshold = 2.0,
        bands = listOf(
            GradingPolicyBand(symbol = "3.5–4.0", min = 3.5, max = 4.0, outcome = "pass", sortOrder = 0),
            GradingPolicyBand(symbol = "2.0–3.499", min = 2.0, max = 3.4999, outcome = "pass", sortOrder = 1),
            GradingPolicyBand(symbol = "0.0–1.999", min = 0.0, max = 1.9999, outcome = "fail", sortOrder = 2),
        ),
    )

    private fun symbolicWithQualityPointsPolicy() = StudentGradingPolicy(
        name = "Letter A–F",
        inputType = "symbol",
        bands = listOf(
            GradingPolicyBand(symbol = "A", label = "Excellent", outcome = "pass", qualityPoints = 4.0, sortOrder = 0),
            GradingPolicyBand(symbol = "B", label = "Good", outcome = "pass", qualityPoints = 3.0, sortOrder = 1),
            GradingPolicyBand(symbol = "C", label = "Pass", outcome = "pass", qualityPoints = 2.0, sortOrder = 2),
            GradingPolicyBand(symbol = "F", label = "Fail", outcome = "fail", qualityPoints = 0.0, sortOrder = 3),
        ),
    )

    private fun symbolicNullQualityPointsPolicy() = StudentGradingPolicy(
        name = "Competency D/M/P/R",
        inputType = "symbol",
        bands = listOf(
            GradingPolicyBand(symbol = "D", label = "Distinction", outcome = "pass", qualityPoints = null, sortOrder = 0),
            GradingPolicyBand(symbol = "M", label = "Merit", outcome = "pass", qualityPoints = null, sortOrder = 1),
            GradingPolicyBand(symbol = "P", label = "Pass", outcome = "pass", qualityPoints = null, sortOrder = 2),
            GradingPolicyBand(symbol = "R", label = "Refer", outcome = "fail", qualityPoints = null, sortOrder = 3),
        ),
    )

    @Test
    fun formatDecimalPlacesSupportsZeroToFourDecimalsAndEdgeCases() {
        assertEquals("92", formatDecimalPlaces(92.4, 0))
        assertEquals("92.5", formatDecimalPlaces(92.46, 1))
        assertEquals("1.75", formatDecimalPlaces(1.75, 2))
        assertEquals("3.875", formatDecimalPlaces(3.875, 3))
        assertEquals("1.7525", formatDecimalPlaces(1.7525, 4))
        assertEquals("1.7525", formatDecimalPlaces(1.75254, 7))
        assertEquals("-2.500", formatDecimalPlaces(-2.5, 3))
        assertEquals("0", formatDecimalPlaces(Double.NaN, 2))
        assertEquals("0", formatDecimalPlaces(Double.POSITIVE_INFINITY, 3))
    }

    @Test
    fun gradingPoliciesNormalizeProgressAndEvaluateStandingAcrossAllScales() {
        val pct = percentagePolicy()
        assertTrue(pct.isHigherBetter)
        assertEquals(1.0f, pct.normalizedProgress("100.00")!!, 0.001f)
        assertEquals(0.75f, pct.normalizedProgress("75.00")!!, 0.001f)
        assertEquals(0.0f, pct.normalizedProgress("0")!!, 0.001f)
        assertEquals("Dean's list", pct.evaluateStanding("95.00"))
        assertEquals("Good standing", pct.evaluateStanding("78.50"))
        assertEquals("Academic watch", pct.evaluateStanding("74.99"))
        assertEquals("In progress", pct.evaluateStanding(null))

        val ph = phPointPolicy(decimalPlaces = 4)
        assertFalse(ph.isHigherBetter)
        assertEquals("1.0000–5.0000", ph.formatDisplayScale())
        assertEquals(1.0f, ph.normalizedProgress("1.0000")!!, 0.001f)
        assertEquals(0.5f, ph.normalizedProgress("3.0000")!!, 0.001f)
        assertEquals(0.0f, ph.normalizedProgress("5.0000")!!, 0.001f)
        assertEquals("Dean's list", ph.evaluateStanding("1.2500"))
        assertEquals("Good standing", ph.evaluateStanding("2.5000"))
        assertEquals("Academic watch", ph.evaluateStanding("3.0001"))

        // 0.00-4.00 GPA scale: must NOT be misclassified as 1.00-5.00 lower_is_better!
        val gpa4 = gpaFourPointPolicy(decimalPlaces = 3)
        assertTrue(gpa4.isHigherBetter)
        assertEquals(1.0f, gpa4.normalizedProgress("4.000")!!, 0.001f)
        assertEquals(0.5f, gpa4.normalizedProgress("2.000")!!, 0.001f)
        assertEquals(0.0f, gpa4.normalizedProgress("0.000")!!, 0.001f)
        assertEquals("Dean's list", gpa4.evaluateStanding("3.750"))
        assertEquals("Good standing", gpa4.evaluateStanding("2.250"))
        assertEquals("Academic watch", gpa4.evaluateStanding("1.950"))

        val portal4 = SampleStudentPortal.copy(
            gradingPolicy = gpa4,
            serverTermGwa = null,
            courses = listOf(
                Course("CS 1", "A", 3, "Prof", emptyList(), "3.500", "3.750", "3.750", 98),
                Course("CS 2", "B", 3, "Prof", emptyList(), "3.000", "3.250", "3.250", 96),
            ),
        )
        assertTrue(portal4.isHigherBetterGrading)
        assertEquals("0.000–4.000", portal4.gradingScaleLabel)
        assertEquals(3, portal4.activeDecimalPlaces)
        assertEquals("3.500", portal4.formattedTermGwa)
        assertEquals("Dean's list", portal4.academicStanding)
    }

    @Test
    fun symbolicScaleHandlesQualityPointsAndNullQualityPointsSortOrderFallback() {
        val qpScale = symbolicWithQualityPointsPolicy()
        assertTrue(qpScale.isSymbolScale)
        assertEquals("A · B · C · F", qpScale.formatDisplayScale())
        assertEquals(1.0f, qpScale.normalizedProgress("A")!!, 0.001f)
        assertEquals(0.5f, qpScale.normalizedProgress("C")!!, 0.001f)
        assertEquals(0.05f, qpScale.normalizedProgress("F")!!, 0.001f)
        assertEquals("Dean's list", qpScale.evaluateStanding("A"))
        assertEquals("Good standing", qpScale.evaluateStanding("C"))
        assertEquals("Academic watch", qpScale.evaluateStanding("F"))

        val nullQp = symbolicNullQualityPointsPolicy()
        val pD = assertNotNull(nullQp.normalizedProgress("D"))
        val pM = assertNotNull(nullQp.normalizedProgress("M"))
        val pP = assertNotNull(nullQp.normalizedProgress("P"))
        val pR = assertNotNull(nullQp.normalizedProgress("R"))
        assertTrue(pD > pM && pM > pP && pP >= 0.5f)
        assertEquals(0.2f, pR, 0.001f)
        assertEquals("Dean's list", nullQp.evaluateStanding("D"))
        assertEquals("Good standing", nullQp.evaluateStanding("M"))
        assertEquals("Good standing", nullQp.evaluateStanding("P"))
        assertEquals("Academic watch", nullQp.evaluateStanding("R"))
        assertNull(nullQp.normalizedProgress("UNKNOWN"))
    }

    @Test
    fun percentageToPolicyScaleMapsAllFourScalesWithDecimalPrecision() {
        val pct100 = percentageToPolicyScale(91.25, percentagePolicy(2))
        val num100 = assertIs<PolicyScaleResult.Numeric>(pct100)
        assertEquals(91.25, num100.value, 0.001)
        assertEquals("91.25", num100.formatted)

        val phMax = assertIs<PolicyScaleResult.Numeric>(percentageToPolicyScale(100.0, phPointPolicy(2)))
        assertEquals(1.0, phMax.value, 0.001)
        val phPass = assertIs<PolicyScaleResult.Numeric>(percentageToPolicyScale(75.0, phPointPolicy(2)))
        assertEquals(3.0, phPass.value, 0.001)
        val phMidPass = assertIs<PolicyScaleResult.Numeric>(percentageToPolicyScale(87.5, phPointPolicy(4)))
        assertEquals(2.0, phMidPass.value, 0.0001)
        assertEquals("2.0000", phMidPass.formatted)
        val phFail = assertIs<PolicyScaleResult.Numeric>(percentageToPolicyScale(0.0, phPointPolicy(2)))
        assertEquals(5.0, phFail.value, 0.001)

        val gpaPass = assertIs<PolicyScaleResult.Numeric>(percentageToPolicyScale(75.0, gpaFourPointPolicy(3)))
        assertEquals(2.0, gpaPass.value, 0.001)
        val gpaTop = assertIs<PolicyScaleResult.Numeric>(percentageToPolicyScale(100.0, gpaFourPointPolicy(3)))
        assertEquals(4.0, gpaTop.value, 0.001)
        val gpaMid = assertIs<PolicyScaleResult.Numeric>(percentageToPolicyScale(87.5, gpaFourPointPolicy(3)))
        assertEquals(3.0, gpaMid.value, 0.001)
        assertEquals("3.000", gpaMid.formatted)

        val symFail = assertIs<PolicyScaleResult.Symbolic>(percentageToPolicyScale(70.0, symbolicWithQualityPointsPolicy()))
        assertEquals("F", symFail.symbol)
        val symTop = assertIs<PolicyScaleResult.Symbolic>(percentageToPolicyScale(99.0, symbolicWithQualityPointsPolicy()))
        assertEquals("A", symTop.symbol)
        val symLowPass = assertIs<PolicyScaleResult.Symbolic>(percentageToPolicyScale(76.0, symbolicWithQualityPointsPolicy()))
        assertEquals("C", symLowPass.symbol)
    }

    @Test
    fun normalizeScoreToPercentageHandlesRawPointsPercentageAndSchoolScales() {
        assertEquals(90.0, normalizeScoreToPercentage(45.0, 50, ClassGradingScoreMode.RawPoints)!!, 0.001)
        assertNull(normalizeScoreToPercentage(45.0, null, ClassGradingScoreMode.RawPoints))
        assertNull(normalizeScoreToPercentage(45.0, 0, ClassGradingScoreMode.RawPoints))
        assertNull(normalizeScoreToPercentage(null, 100, ClassGradingScoreMode.RawPoints))

        assertEquals(87.5, normalizeScoreToPercentage(87.5, null, ClassGradingScoreMode.Percentage)!!, 0.001)
        assertEquals(80.0, normalizeScoreToPercentage(40.0, 50, ClassGradingScoreMode.Percentage)!!, 0.001)

        val ph = phPointPolicy()
        assertEquals(100.0, normalizeScoreToPercentage(1.0, null, ClassGradingScoreMode.SchoolScale, ph)!!, 0.001)
        assertEquals(50.0, normalizeScoreToPercentage(3.0, null, ClassGradingScoreMode.SchoolScale, ph)!!, 0.001)
        assertEquals(0.0, normalizeScoreToPercentage(5.0, null, ClassGradingScoreMode.SchoolScale, ph)!!, 0.001)

        val gpa4 = gpaFourPointPolicy()
        assertEquals(75.0, normalizeScoreToPercentage(3.0, null, ClassGradingScoreMode.SchoolScale, gpa4)!!, 0.001)
    }

    @Test
    fun computeClassworkOverallPercentageAppliesMissingBeforeDropLowestExcusedAndZeroWeightGuard() {
        val categories = listOf(
            ClassGradingCategory(key = "quizzes", label = "Quizzes", weight = 40.0, dropLowestCount = 1),
            ClassGradingCategory(key = "labs", label = "Labs", weight = 60.0, dropLowestCount = 0),
        )

        // Zero-weight / all-ungraded guard must return null rather than NaN/0
        val emptyConfig = ClassGradingConfig(categories = categories, treatMissingAsZero = false)
        assertNull(computeClassworkOverallPercentage(emptyConfig, emptyMap()))

        val zeroWeightConfig = ClassGradingConfig(
            categories = listOf(ClassGradingCategory(key = "quizzes", label = "Quizzes", weight = 0.0)),
        )
        assertNull(
            computeClassworkOverallPercentage(
                zeroWeightConfig,
                mapOf("quizzes" to listOf(ClassworkCategoryScoreEntry(percentage = 90.0))),
            ),
        )

        // Missing=0 applied BEFORE drop-lowest:
        // Quizzes has [90.0, 80.0] + 1 missing eligible -> [90.0, 80.0, 0.0] -> drop lowest 1 drops 0.0 -> avg 85.0
        // Labs has 1 excused (ignored even when treatMissingAsZero=true) and 1 graded 100.0 -> avg 100.0
        // Overall = (85.0 * 40 + 100.0 * 60) / 100 = 94.0
        val config = ClassGradingConfig(
            categories = categories,
            dropLowestEnabled = true,
            treatMissingAsZero = true,
            allowExcused = true,
        )
        val entries = mapOf(
            "quizzes" to listOf(
                ClassworkCategoryScoreEntry(percentage = 90.0),
                ClassworkCategoryScoreEntry(percentage = 80.0),
                ClassworkCategoryScoreEntry(percentage = null, isExcused = false, isMissingEligible = true),
            ),
            "labs" to listOf(
                ClassworkCategoryScoreEntry(percentage = 100.0),
                ClassworkCategoryScoreEntry(percentage = null, isExcused = true, isMissingEligible = true),
            ),
        )
        assertEquals(94.0, computeClassworkOverallPercentage(config, entries)!!, 0.001)

        // Weight re-normalization when "labs" has no counted entries: overall = quizzes avg = 85.0
        val quizzesOnly = computeClassworkOverallPercentage(
            config,
            mapOf(
                "quizzes" to listOf(
                    ClassworkCategoryScoreEntry(percentage = 90.0),
                    ClassworkCategoryScoreEntry(percentage = 80.0),
                    ClassworkCategoryScoreEntry(percentage = null, isMissingEligible = true),
                ),
            ),
        )
        assertEquals(85.0, quizzesOnly!!, 0.001)

        assertTrue(ClassGradingConfig(categories = depedShsPresetCategories()).isWeightValid)
        assertTrue(ClassGradingConfig(categories = collegeStandardPresetCategories()).isWeightValid)
        assertFalse(ClassGradingConfig(categories = emptyList()).isWeightValid)
        assertFalse(
            ClassGradingConfig(
                categories = listOf(ClassGradingCategory(key = "only", label = "Only", weight = 80.0)),
            ).isWeightValid,
        )
    }
}
