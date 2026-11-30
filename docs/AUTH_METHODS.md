# Mobile sign-in methods (KoAkademy server contract)

KoAkademy Mobile mirrors the KoAkademy web portal's authentication methods using native Android
platform APIs (**Credential Manager** for Passkeys & Sign in with Google, **App Links / deep links**
for Magic Links & Social OAuth callbacks, and **Material 3 Expressive** sheets for 2FA, password
reset, and passkey management).

Every sign-in method terminates in the same Sanctum response as `POST /api/v1/auth/login`:

```json
{ "data": { "token": "…", "user": { "name": "…", "email": "…", "role": "student", "department": "…" } } }
```

If 2FA is enabled on the account, any login endpoint may return HTTP `202`:

```json
{
  "message": "Additional authentication is required.",
  "data": { "challenge_id": "<64-char>", "methods": ["authenticator", "recovery_code", "email"], "expires_at": "…" }
}
```

Errors use `{ "message": "…" }`. A `404/405/501` on an optional endpoint makes the app hide or
gracefully degrade that method.

## 1. Already live in KoAkademy (`AuthTokenController`)

These endpoints already ship in `routes/api.php` on the KoAkademy Laravel portal and work out of the box:

| Feature | Endpoint | Payload |
|---|---|---|
| Email + password sign-in | `POST /api/v1/auth/login` | `{ "email", "password", "device_name" }` |
| 2FA email OTP send | `POST /api/v1/auth/challenge/email` | `{ "challenge_id" }` |
| 2FA verify (TOTP / email / recovery) | `POST /api/v1/auth/challenge/verify` | `{ "challenge_id", "code" \| "recovery_code", "device_name" }` |
| Forgot password | `POST /api/v1/auth/forgot-password` | `{ "email" }` |
| Reset password | `POST /api/v1/auth/reset-password` | `{ "email", "token", "password", "password_confirmation" }` |
| Change password (signed in) | `PUT /api/v1/auth/password` | `{ "current_password", "password", "password_confirmation" }` |

## 2. Optional mobile bridge endpoints (mirroring existing web controllers)

KoAkademy's web portal already implements Passkeys (`PasskeyAuthController` / `PasskeyController`
via `Laravel\Passkeys`), Magic Links (`MagicLinkAuthController` / `MagicLinkTokenService`), and
Social Sign-in (`SocialAuthController` / `SocialiteProviderService`). To expose them as stateless
Sanctum JSON endpoints for the mobile app, add these routes under `/api/v1/auth`:

| Feature | Endpoint(s) | Notes |
|---|---|---|
| Discovery | `GET /api/v1/auth/methods` | Returns enabled flags + `social.google.client_id` + `social.providers[]` |
| Passkey sign-in | `POST /api/v1/auth/passkeys/options`, `POST /api/v1/auth/passkeys/verify` | Cache `PublicKeyCredentialRequestOptions` by `challenge_id` (instead of web session) and delegate to `GenerateVerificationOptions` / `VerifyPasskey` |
| Passkey management *(auth:sanctum)* | `GET /api/v1/auth/passkeys`, `POST /api/v1/auth/passkeys/register/options`, `POST /api/v1/auth/passkeys/register`, `DELETE /api/v1/auth/passkeys/{id}` | Mirrors `PasskeyController` using `GenerateRegistrationOptions`, `StorePasskey`, `DeletePasskey` |
| Magic link / email OTP | `POST /api/v1/auth/email/request`, `POST /api/v1/auth/magic-link/verify`, `POST /api/v1/auth/email/verify` | Reuses `MagicLinkTokenService`; link targets `https://<host>/mobile/magic-link?token=…` or `koakademy://auth/magic?token=…&server=…` |
| Native Google sign-in | `POST /api/v1/auth/social/google` | Verifies `{ "id_token" }` against `social.google.client_id`, matches verified email, returns Sanctum token |
| Other Socialite providers | `GET /api/v1/auth/social/{provider}/redirect`, `POST /api/v1/auth/social/exchange` | Redirects back to `koakademy://auth/social?code=…&server=…` (or `https://<host>/mobile/social-callback?code=…`) |

### `GET /api/v1/auth/methods` response shape

```json
{
  "data": {
    "password_reset": true,
    "magic_link": true,
    "email_otp": true,
    "passkeys": true,
    "social": {
      "google": { "client_id": "<web OAuth client id>.apps.googleusercontent.com" },
      "providers": [
        { "key": "google", "label": "Google" },
        { "key": "github", "label": "GitHub" }
      ]
    }
  }
}
```

## Platform setup

- **Passkeys** require `/.well-known/assetlinks.json` on the portal domain to list the app with
  `delegate_permission/common.get_login_creds` (see `laravel-companion/AssetLinksController.php`).
- **Magic-link & Social App Links** reuse the same verified host (`brandAppLinkHost`) under
  `/mobile/magic-link` and `/mobile/social-callback`.
- **Google Sign-in** needs an Android OAuth client (package + SHA-256) and a *Web* OAuth client id
  returned in `social.google.client_id`.
