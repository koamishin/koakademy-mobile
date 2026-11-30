package com.example.myapplication.server

const val DEFAULT_DIRECTORY_URL = "https://raw.githubusercontent.com/koamishin/koakademy-mobile/main/docs/directory.json"

/** Searchable opt-in directory item shown on Find Your School & Server Connect screens. */
data class SchoolDirectoryEntry(
    val name: String,
    val shortName: String,
    val serverUrl: String,
    val location: String,
    val primaryColorHex: String? = null,
    val iconUrl: String? = null,
    val isPreviewPreset: Boolean = false,
) {
    fun toInstitutionConfig(): InstitutionBrandConfig {
        val presetMatch = InstitutionDirectory.sampleInstitutions.firstOrNull {
            it.serverUrl == serverUrl
        }
        if (presetMatch != null) return presetMatch
        return InstitutionBrandConfig(
            serverUrl = serverUrl,
            name = name,
            shortCode = shortName.ifBlank { deriveShortCode(name) },
            subtitle = serverUrl.removePrefix("https://").removePrefix("http://"),
            primaryColorHex = primaryColorHex,
            iconUrl = iconUrl,
            supportEmail = "registrar@school.edu",
            supportPhone = "",
            isDemo = isPreviewPreset,
        )
    }
}

object BundledSchoolDirectory {
    val entries: List<SchoolDirectoryEntry> = listOf(
        SchoolDirectoryEntry(
            name = "KoAkademy",
            shortName = "K",
            serverUrl = "",
            location = "Built-in preview campus",
            primaryColorHex = "#9C4128",
            isPreviewPreset = true,
        ),
        SchoolDirectoryEntry(
            name = "Data Center College of the Philippines of Baguio City, Inc.",
            shortName = "DCC",
            serverUrl = "https://portal.dccp.edu.ph",
            location = "Baguio City · Live server",
            primaryColorHex = "#493EC2",
            iconUrl = "https://r2.dccp.edu.ph/branding/MyXacIIDtGWhM2enciFTN2tPYc8J1NdQe7P887HB.png",
        ),
        SchoolDirectoryEntry(
            name = "St. Jude College",
            shortName = "SJC",
            serverUrl = "https://portal.stjude.edu.ph",
            location = "Sample campus · Emerald",
            primaryColorHex = "#1B6B4A",
            isPreviewPreset = true,
        ),
        SchoolDirectoryEntry(
            name = "Northbridge Institute",
            shortName = "NI",
            serverUrl = "https://my.northbridge.edu.ph",
            location = "Sample campus · Cobalt",
            primaryColorHex = "#1D5FA7",
            isPreviewPreset = true,
        ),
        SchoolDirectoryEntry(
            name = "Local Laravel Dev",
            shortName = "KO",
            serverUrl = "http://10.0.2.2:8000",
            location = "Emulator localhost · composer dev",
            primaryColorHex = "#9C4128",
        ),
    )
}

fun filterSchoolDirectory(
    entries: List<SchoolDirectoryEntry>,
    query: String,
): List<SchoolDirectoryEntry> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return entries
    return entries.filter { entry ->
        q in entry.name.lowercase() ||
            q in entry.shortName.lowercase() ||
            q in entry.serverUrl.lowercase() ||
            q in entry.location.lowercase()
    }
}

/** Parses an opt-in `directory.json` catalog without reflection dependencies. */
fun parseSchoolDirectoryJson(json: String): List<SchoolDirectoryEntry> {
    val schoolsArray = Regex(""""schools"\s*:\s*\[(.*)]""", RegexOption.DOT_MATCHES_ALL)
        .find(json)
        ?.groupValues
        ?.get(1)
        ?: return emptyList()

    val objectRegex = Regex("""\{([^{}]*)}""")
    return objectRegex.findAll(schoolsArray).mapNotNull { match ->
        val obj = match.value
        val name = dirJsonString(obj, "name") ?: return@mapNotNull null
        val rawUrl = dirJsonString(obj, "server_url") ?: ""
        val cleanUrl = if (rawUrl.isBlank()) "" else (normalizeServerUrl(rawUrl) ?: return@mapNotNull null)
        val shortName = dirJsonString(obj, "short_name")?.takeIf { it.isNotBlank() }
            ?: deriveShortCode(name)
        val location = dirJsonString(obj, "location")
            ?: cleanUrl.removePrefix("https://").removePrefix("http://")
        val primaryColor = dirJsonString(obj, "primary_color")
        val iconUrl = dirJsonString(obj, "icon_url")?.let { resolveAssetUrl(cleanUrl, it) }
        SchoolDirectoryEntry(
            name = name,
            shortName = shortName,
            serverUrl = cleanUrl,
            location = location,
            primaryColorHex = primaryColor,
            iconUrl = iconUrl,
        )
    }.toList()
}

private fun dirJsonString(obj: String, key: String): String? {
    val pattern = Regex(""""${Regex.escape(key)}"\s*:\s*"((?:\\.|[^"\\])*)"""")
    val raw = pattern.find(obj)?.groupValues?.get(1) ?: return null
    return raw.replace("\\/", "/").replace("\\\"", "\"").replace("\\\\", "\\")
}
