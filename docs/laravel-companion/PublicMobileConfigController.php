<?php

declare(strict_types=1);

namespace App\Http\Controllers\Api\V1;

use Illuminate\Http\JsonResponse;
use Illuminate\Routing\Controller;
use Joaopaulolndev\FilamentGeneralSettings\Models\GeneralSetting;

/**
 * Public bootstrap endpoint consumed by KoAkademy Mobile (`GET /api/v1/public/mobile-config`).
 * Drop into `app/Http/Controllers/Api/V1/PublicMobileConfigController.php`.
 */
final class PublicMobileConfigController extends Controller
{
    public function __invoke(): JsonResponse
    {
        $settings = GeneralSetting::query()->first();
        $more = is_array($settings?->more_configs) ? $settings->more_configs : [];

        return response()->json([
            'api_version' => 1,
            'server_version' => (string) config('app.version', '1.0.0'),
            'min_mobile_version' => (string) config('mobile.min_version', '1.0.0'),
            'institution' => [
                'name' => $settings?->school_portal_title ?: ($settings?->site_name ?: config('app.name', 'KoAkademy')),
                'short_name' => $more['short_name'] ?? null,
                'logo_url' => $settings?->school_portal_logo ?: $more['school_portal_logo'] ?? null,
                'primary_color' => $settings?->theme_color ?: '#9C4128',
                'support_email' => $settings?->support_email ?: 'registrar@school.edu',
                'support_phone' => $settings?->support_phone ?: '',
                'currency' => $more['currency'] ?? 'PHP',
            ],
            'capabilities' => array_values(array_filter([
                'auth.sanctum',
                config('mobile.email_otp_enabled', false) ? 'auth.email_otp' : null,
                class_exists(\Marcelweidum\FilamentPasskeys\FilamentPasskeysPlugin::class) ? 'auth.passkeys' : null,
                'student.schedule',
                'student.grades',
                'student.finance',
                'faculty.attendance',
                'faculty.grading',
                'module.announcements',
                ($settings?->library_module_enabled ?? ($more['library_module_enabled'] ?? false)) ? 'module.library' : null,
                ($settings?->enable_clearance_check ?? ($more['enable_clearance_check'] ?? false)) ? 'module.clearance' : null,
                ($settings?->online_enrollment_enabled ?? ($more['online_enrollment_enabled'] ?? false)) ? 'module.enrollment' : null,
            ])),
        ]);
    }
}
