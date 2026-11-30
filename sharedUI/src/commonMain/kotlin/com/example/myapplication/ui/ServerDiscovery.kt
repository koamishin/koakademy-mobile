package com.example.myapplication.ui

import com.example.myapplication.server.DEFAULT_DIRECTORY_URL
import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.SchoolDirectoryEntry
import com.example.myapplication.server.WhiteLabelBrand

sealed interface ServerProbeResult {
    data class Success(val config: InstitutionBrandConfig) : ServerProbeResult
    data class Failure(val reason: String) : ServerProbeResult
}

/**
 * Probes a self-hosted KoAkademy instance (`$baseUrl/api/v1/public/mobile-config` first,
 * falling back to `$baseUrl/api/v1/public/settings`) and resolves its runtime branding,
 * server icon, and capability flags.
 */
expect suspend fun probeKoAkademyServer(
    rawUrl: String,
    fallbackBrand: WhiteLabelBrand = WhiteLabelBrand(),
): ServerProbeResult

/**
 * Fetches an opt-in institutional `directory.json` index for zero-friction school search,
 * falling back cleanly to [com.example.myapplication.server.BundledSchoolDirectory] offline.
 */
expect suspend fun fetchSchoolDirectory(
    directoryUrl: String = DEFAULT_DIRECTORY_URL,
): List<SchoolDirectoryEntry>
