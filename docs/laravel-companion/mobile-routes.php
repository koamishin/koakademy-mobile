<?php

declare(strict_types=1);

use App\Http\Controllers\Api\V1\PublicMobileConfigController;
use App\Http\Controllers\AssetLinksController;
use Illuminate\Support\Facades\Route;

// 1. Add inside routes/api.php:
Route::prefix('v1/public')->name('api.v1.public.')->group(function (): void {
    Route::get('/mobile-config', PublicMobileConfigController::class)->name('mobile-config');
});

// 2. Add inside routes/web.php:
Route::get('/.well-known/assetlinks.json', AssetLinksController::class)->name('well-known.assetlinks');
Route::get('/mobile/connect', fn () => view('mobile-connect-qr', [
    'connectUri' => 'koakademy://connect?server=' . urlencode((string) config('app.url')),
]))->name('mobile.connect');
