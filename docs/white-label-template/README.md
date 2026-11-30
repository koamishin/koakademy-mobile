# White-Label Institution Template (Tier 2)

Use the turnkey GitHub Template repository **[koamishin/koakademy-mobile-whitelabel](https://github.com/koamishin/koakademy-mobile-whitelabel)** (click **Use this template** or **Fork**) or copy these starter files into your own tiny config repo — **you never fork KoAkademy Mobile**:

```text
my-school-mobile-config/
├── .github/workflows/release.yml   <- copy release-mobile.yml here
├── school-brand.properties         <- edit your school name, package ID, server URL & color
└── res-overlay/                    <- optional custom ic_koakademy_launcher_fg.xml / mipmaps
```

## Updating When KoAkademy Mobile Ships a New Version
When a new release tag (for example `v1.4.0`) is published on `koamishin/koakademy-mobile`, update `upstream_ref: v1.4.0` in `.github/workflows/release.yml` and trigger **Run workflow**. GitHub Actions builds your freshly updated APK and Play Store AAB automatically with zero merge conflicts.
