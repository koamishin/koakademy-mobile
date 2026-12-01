package com.example.myapplication.ui

import com.example.myapplication.server.InstitutionBrandConfig
import com.example.myapplication.server.WhiteLabelBrand

sealed interface ServerProbeResult {
    data class Success(val config: InstitutionBrandConfig) : ServerProbeResult
    data class Failure(
        val reason: String,
        val error: KoApiError? = null,
    ) : ServerProbeResult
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
