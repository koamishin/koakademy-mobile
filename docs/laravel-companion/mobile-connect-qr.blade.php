@php
    use Endroid\QrCode\Builder\Builder;

    $connectUri = $connectUri ?? ('koakademy://connect?server=' . urlencode((string) config('app.url')));
    $qrResult = Builder::create()
        ->data($connectUri)
        ->size(320)
        ->margin(12)
        ->build();
@endphp

<div style="max-width: 380px; padding: 20px; border: 1px solid #e5e7eb; border-radius: 16px; text-align: center;">
    <h3 style="margin: 0 0 8px;">Connect KoAkademy Mobile</h3>
    <p style="margin: 0 0 14px; font-size: 14px; color: #4b5563;">
        Scan with your phone camera or tap Open in App — no manual URL typing needed.
    </p>
    <img
        src="{{ $qrResult->getDataUri() }}"
        alt="KoAkademy Mobile connect QR code"
        style="width: 240px; height: 240px; margin: 0 auto 14px; border-radius: 12px;"
    />
    <div>
        <a
            href="{{ $connectUri }}"
            style="display: inline-block; padding: 10px 18px; border-radius: 999px; background: #9C4128; color: #fff; text-decoration: none; font-weight: 600;"
        >
            Open in KoAkademy App
        </a>
    </div>
</div>
