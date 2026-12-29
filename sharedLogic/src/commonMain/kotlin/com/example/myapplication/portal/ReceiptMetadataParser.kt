package com.example.myapplication.portal

/**
 * Extracted payment receipt metadata produced from pasted SMS/email confirmations,
 * OCR text, or scanned GCash / Maya / InstaPay / bank deposit QR payloads.
 */
data class ParsedReceiptMetadata(
    val referenceNumber: String? = null,
    val amount: Double? = null,
    val paymentDate: String? = null,
    val channel: String? = null,
) {
    val hasAnyField: Boolean
        get() = referenceNumber != null || amount != null || paymentDate != null || channel != null
}

/**
 * Pure Kotlin payment receipt extractor supporting Philippine e-wallets (GCash, Maya, GrabPay),
 * bank transfer confirmations (BDO, BPI, UnionBank, LandBank, InstaPay, PESONet), and Official Receipts.
 */
object ReceiptMetadataParser {
    private val refPatterns = listOf(
        // GCash 13-digit spaced ref (e.g. "Ref No. 9012 456 789012" or standalone)
        Regex("""\b([0-9]{4}[ \t]+[0-9]{3}[ \t]+[0-9]{6})\b"""),
        // Labeled reference / OR / transaction / trace number on the same line, requiring at least one digit
        Regex("""(?:ref(?:erence)?[ \t]*(?:no\.?|num(?:ber)?|#)?|or[ \t]*(?:no\.?|#)|trans(?:action)?[ \t]*(?:id|no\.?|#)|trace[ \t]*(?:no\.?|#))[ \t]*[:\-]?[ \t]*([A-Z0-9][A-Z0-9\-]{3,28})""", RegexOption.IGNORE_CASE),
    )

    private val amountPatterns = listOf(
        Regex("""(?:₱|PHP|Php|PhP)[ \t]*((?:[0-9]{1,3}(?:,[0-9]{3})+|[0-9]+)(?:\.[0-9]{1,2})?)(?!\d)"""),
        Regex("""(?:amount|paid|total)[ \t]*[:\-]?[ \t]*(?:₱|PHP)?[ \t]*((?:[0-9]{1,3}(?:,[0-9]{3})+|[0-9]+)(?:\.[0-9]{1,2})?)(?!\d)""", RegexOption.IGNORE_CASE),
    )

    private val isoDatePattern = Regex("""\b(20[0-9]{2})[-/](0?[1-9]|1[0-2])[-/](0?[1-9]|[12][0-9]|3[01])\b""")
    private val mdyDatePattern = Regex("""\b(0?[1-9]|1[0-2])/(0?[1-9]|[12][0-9]|3[01])/(20[0-9]{2})\b""")
    private val namedDatePattern = Regex(
        """\b(Jan(?:uary)?|Feb(?:ruary)?|Mar(?:ch)?|Apr(?:il)?|May|Jun(?:e)?|Jul(?:y)?|Aug(?:ust)?|Sep(?:t(?:ember)?)?|Oct(?:ober)?|Nov(?:ember)?|Dec(?:ember)?)\s+(0?[1-9]|[12][0-9]|3[01]),?\s+(20[0-9]{2})\b""",
        RegexOption.IGNORE_CASE,
    )

    fun parse(rawText: String): ParsedReceiptMetadata {
        val text = rawText.trim()
        if (text.isEmpty()) return ParsedReceiptMetadata()

        val reference = refPatterns.firstNotNullOfOrNull { regex ->
            regex.findAll(text)
                .mapNotNull { it.groupValues.getOrNull(1)?.replace(Regex("\\s+"), "")?.trim() }
                .firstOrNull { candidate -> candidate.length >= 5 && candidate.any(Char::isDigit) }
        }

        val amount = amountPatterns.firstNotNullOfOrNull { regex ->
            regex.find(text)?.groupValues?.getOrNull(1)
                ?.replace(",", "")
                ?.toDoubleOrNull()
                ?.takeIf { it > 0.0 }
        }

        val date = parseIsoDate(text)

        val lower = text.lowercase()
        val channel = when {
            lower.contains("gcash") -> "GCash"
            lower.contains("maya") || lower.contains("paymaya") -> "Maya"
            lower.contains("instapay") -> "InstaPay"
            lower.contains("pesonet") -> "PESONet"
            lower.contains("bdo") -> "BDO"
            lower.contains("bpi") -> "BPI"
            lower.contains("unionbank") -> "UnionBank"
            lower.contains("landbank") -> "LandBank"
            lower.contains("metrobank") -> "Metrobank"
            lower.contains("cashier") || lower.contains("official receipt") -> "Cashier"
            else -> null
        }

        return ParsedReceiptMetadata(
            referenceNumber = reference,
            amount = amount,
            paymentDate = date,
            channel = channel,
        )
    }

    private fun parseIsoDate(text: String): String? {
        isoDatePattern.find(text)?.let { m ->
            val y = m.groupValues[1]
            val mo = m.groupValues[2].padStart(2, '0')
            val d = m.groupValues[3].padStart(2, '0')
            return "$y-$mo-$d"
        }
        mdyDatePattern.find(text)?.let { m ->
            val mo = m.groupValues[1].padStart(2, '0')
            val d = m.groupValues[2].padStart(2, '0')
            val y = m.groupValues[3]
            return "$y-$mo-$d"
        }
        namedDatePattern.find(text)?.let { m ->
            val mo = when (m.groupValues[1].lowercase().take(3)) {
                "jan" -> "01"
                "feb" -> "02"
                "mar" -> "03"
                "apr" -> "04"
                "may" -> "05"
                "jun" -> "06"
                "jul" -> "07"
                "aug" -> "08"
                "sep" -> "09"
                "oct" -> "10"
                "nov" -> "11"
                "dec" -> "12"
                else -> return null
            }
            val d = m.groupValues[2].padStart(2, '0')
            val y = m.groupValues[3]
            return "$y-$mo-$d"
        }
        return null
    }
}
