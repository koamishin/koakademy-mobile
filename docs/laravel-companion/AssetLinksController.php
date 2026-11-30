<?php

declare(strict_types=1);

namespace App\Http\Controllers;

use Illuminate\Http\JsonResponse;
use Illuminate\Routing\Controller;

/**
 * Serves `/.well-known/assetlinks.json` for Google Passkeys (`marcelweidum/filament-passkeys`)
 * and verified Android App Links (`https://portal.school.edu/mobile/connect`).
 *
 * Pre-populated with the official KoAkademy Mobile package & SHA-256 fingerprint, plus
 * optional `.env` overrides (`MOBILE_WHITE_LABEL_PACKAGE`, `MOBILE_WHITE_LABEL_SHA256`)
 * for Tier 2 white-label institutions.
 */
final class AssetLinksController extends Controller
{
    public function __invoke(): JsonResponse
    {
        $officialSha = env(
            'KOAKADEMY_OFFICIAL_ANDROID_SHA256',
            'YOUR:OFFICIAL:KOAKADEMY:RELEASE:SHA256:FINGERPRINT'
        );

        $entries = [
            [
                'relation' => [
                    'delegate_permission/common.handle_all_urls',
                    'delegate_permission/common.get_login_creds',
                ],
                'target' => [
                    'namespace' => 'android_app',
                    'package_name' => 'com.example.myapplication',
                    'sha256_cert_fingerprints' => [$officialSha],
                ],
            ],
        ];

        $whiteLabelPackage = env('MOBILE_WHITE_LABEL_PACKAGE');
        $whiteLabelSha = env('MOBILE_WHITE_LABEL_SHA256');
        if (is_string($whiteLabelPackage) && $whiteLabelPackage !== '' && is_string($whiteLabelSha) && $whiteLabelSha !== '') {
            $entries[] = [
                'relation' => [
                    'delegate_permission/common.handle_all_urls',
                    'delegate_permission/common.get_login_creds',
                ],
                'target' => [
                    'namespace' => 'android_app',
                    'package_name' => $whiteLabelPackage,
                    'sha256_cert_fingerprints' => array_map('trim', explode(',', $whiteLabelSha)),
                ],
            ];
        }

        return response()
            ->json($entries, 200, ['Content-Type' => 'application/json'], JSON_UNESCAPED_SLASHES | JSON_PRETTY_PRINT);
    }
}
