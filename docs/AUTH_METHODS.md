# Mobile sign-in methods (server contract)

The app mirrors the web portal's sign-in options natively. Every method ends in the same Sanctum
bearer-token response as `POST /api/v1/auth/login`:

```json
{ "data": { "token": "…", "user": { "name": "…", "email": "…", "role": "student", "department": "…" } } }
```

Errors use `{ "message": "…" }`. A `404/405/501` on an optional endpoint makes the app hide or
gracefully degrade that method (e.g. password reset falls back to "contact your registrar").

| Feature | App behaviour | Endpoint(s) |
|---|---|---|
| Discovery | Shown once per login screen visit | `GET /api/v1/auth/methods` |
| Forgot password | Email → emailed code → new password, all in-app | `POST /api/v1/auth/forgot-password`, `POST /api/v1/auth/reset-password` |
| Magic link | Tap the emailed link; opens the app via deep link | `POST /api/v1/auth/email/request`, `POST /api/v1/auth/magic-link/verify` |
| Email one-time code | Same email also carries a 6-digit code | `POST /api/v1/auth/email/verify` |
| Passkeys | System Credential Manager sheet | `POST /api/v1/auth/passkeys/options`, `POST /api/v1/auth/passkeys/verify` |
| Google sign-in | System "Sign in with Google" sheet (Credential Manager) | `POST /api/v1/auth/social/google` |

## Payloads

`GET /api/v1/auth/methods`
```json
{ "data": { "password_reset": true, "magic_link": true, "email_otp": true, "passkeys": true,
            "social": { "google": { "client_id": "<web OAuth client id>.apps.googleusercontent.com" } } } }
```
Capabilities `auth.password_reset`, `auth.magic_link`, `auth.email_otp`, `auth.passkeys` in
`/api/v1/public/mobile-config` are also honoured. Google needs `social.google.client_id`.

- `forgot-password` `{ "email" }` → 200 (always, to avoid account enumeration).
- `reset-password` `{ "email", "token", "password", "password_confirmation" }` → 200; `token` is the code the user typed.
- `email/request` `{ "email", "device_name" }` → 200. The email should contain a link
  `https://<host>/mobile/magic-link?token=<token>` (or `koakademy://auth/magic?token=<token>&server=<url>`)
  and optionally a 6-digit code.
- `magic-link/verify` `{ "token", "device_name" }`; `email/verify` `{ "email", "code", "device_name" }` → token response.
- `passkeys/options` `{ "email"? }` (omit `email` for usernameless/discoverable credentials) →
  `{ "data": { "challenge_id": "…", "options": <WebAuthn PublicKeyCredentialRequestOptions JSON> } }`
  (`rpId` must be the portal domain).
- `passkeys/verify` `{ "challenge_id", "credential": <AuthenticationResponseJSON>, "device_name" }` → token response.
- `social/google` `{ "id_token", "device_name" }` → verify the ID token (`aud` = the client id above) and match the user by verified email.

## Platform setup

- **Passkeys** require the domain's `/.well-known/assetlinks.json` to list the app with
  `delegate_permission/common.get_login_creds` (see `laravel-companion/AssetLinksController.php`).
  Passkeys are *created* on the web portal; the app signs in with them.
- **Magic-link App Links** reuse the same verified host (`brandAppLinkHost`) under `/mobile/magic-link`.
- **Google** needs an Android OAuth client (package + SHA-256) and a *web* client id in the server's `methods` response.
