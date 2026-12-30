"""Prepare the F-Droid source tree before the official source scanner.

This removes only unused Google-distribution dependency declarations and the
alternate Maven Central mirror. It never disables or ignores scanner findings.
Run only in the disposable F-Droid build checkout, not a development checkout.
"""
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]


def remove_exact(path, block, expected):
    contents = path.read_text(encoding="utf-8")
    count = contents.count(block)
    if count != expected:
        raise SystemExit(f"{path.name}: expected {expected} matching blocks, found {count}; review the recipe")
    path.write_text(contents.replace(block, ""), encoding="utf-8")


remove_exact(
    ROOT / "settings.gradle.kts",
    """        // High-availability Maven Central mirror to avoid HTTP 429 rate-limits on CI runners.
        maven {
            name = "GoogleMavenCentralMirror"
            url = uri("https://maven-central.storage-download.googleapis.com/maven2")
        }
""",
    2,
)
remove_exact(
    ROOT / "sharedUI/build.gradle.kts",
    """                if (!fdroidBuild) {
                    implementation(libs.androidx.credentials.playServicesAuth)
                    implementation(libs.googleid)
                }
""",
    1,
)
remove_exact(
    ROOT / "sharedUI/build.gradle.kts",
    "                else implementation(libs.mlkit.barcode.scanning)\n",
    1,
)
