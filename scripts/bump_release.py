#!/usr/bin/env python3
"""
Bump KoAkademy Mobile version in androidApp/brand.properties and androidApp/build.gradle.kts,
and automatically prepend the new release section into CHANGELOG.md from git commits since
the previous tag (or any curated bullets under `## [Unreleased]`).

Examples:
    python3 scripts/bump_release.py 0.5.3
    python3 scripts/bump_release.py --patch
    python3 scripts/bump_release.py --minor --commit --tag
"""

from __future__ import annotations

import argparse
import re
import subprocess
import sys
from pathlib import Path

SCRIPT_DIR = Path(__file__).resolve().parent
REPO_ROOT = SCRIPT_DIR.parent
sys.path.insert(0, str(SCRIPT_DIR / "ci"))

from generate_release_notes import (  # noqa: E402
    build_release_notes,
    normalize_tag,
    update_changelog_file,
)


def read_current_version(brand_props: Path) -> tuple[int, int, int]:
    text = brand_props.read_text(encoding="utf-8")
    m = re.search(r"^brand\.versionName\s*=\s*(\d+)\.(\d+)\.(\d+)", text, re.MULTILINE)
    if not m:
        raise SystemExit(f"Could not read brand.versionName from {brand_props}")
    return int(m.group(1)), int(m.group(2)), int(m.group(3))


def update_brand_properties(path: Path, version_name: str, version_code: int) -> None:
    text = path.read_text(encoding="utf-8")
    text = re.sub(r"(?m)^brand\.versionCode=.*$", f"brand.versionCode={version_code}", text)
    text = re.sub(r"(?m)^brand\.versionName=.*$", f"brand.versionName={version_name}", text)
    path.write_text(text, encoding="utf-8")


def update_build_gradle(path: Path, version_name: str, version_code: int) -> None:
    text = path.read_text(encoding="utf-8")
    text = re.sub(
        r'brandProp\("brand\.versionCode",\s*"\d+"\)\.toIntOrNull\(\)\s*\n\s*\?:\s*\d+',
        f'brandProp("brand.versionCode", "{version_code}").toIntOrNull()\n        ?: {version_code}',
        text,
    )
    text = re.sub(
        r'brandProp\("brand\.versionName",\s*"[^"]+"\)',
        f'brandProp("brand.versionName", "{version_name}")',
        text,
    )
    path.write_text(text, encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser(description="Bump KoAkademy Mobile release version and update CHANGELOG.md.")
    parser.add_argument("version", nargs="?", help="Explicit semantic version (e.g. 0.5.3)")
    bump_group = parser.add_mutually_exclusive_group()
    bump_group.add_argument("--patch", action="store_true", help="Increment patch version (x.y.Z+1)")
    bump_group.add_argument("--minor", action="store_true", help="Increment minor version (x.Y+1.0)")
    bump_group.add_argument("--major", action="store_true", help="Increment major version (X+1.0.0)")
    parser.add_argument("--repo", default="koamishin/koakademy-mobile", help="GitHub repository slug")
    parser.add_argument("--commit", action="store_true", help="Create the release bump git commit")
    parser.add_argument("--tag", action="store_true", help="Create annotated git tag vX.Y.Z (requires --commit)")
    args = parser.parse_args()

    brand_props = REPO_ROOT / "androidApp" / "brand.properties"
    build_gradle = REPO_ROOT / "androidApp" / "build.gradle.kts"
    changelog_path = REPO_ROOT / "CHANGELOG.md"

    cur_major, cur_minor, cur_patch = read_current_version(brand_props)

    if args.version:
        clean = args.version.strip().lstrip("vV")
        m = re.match(r"^(\d+)\.(\d+)\.(\d+)$", clean)
        if not m:
            raise SystemExit(f"Invalid version '{args.version}'; expected MAJOR.MINOR.PATCH (e.g. 0.5.3).")
        major, minor, patch = int(m.group(1)), int(m.group(2)), int(m.group(3))
    elif args.major:
        major, minor, patch = cur_major + 1, 0, 0
    elif args.minor:
        major, minor, patch = cur_major, cur_minor + 1, 0
    else:
        major, minor, patch = cur_major, cur_minor, cur_patch + 1

    version_name = f"{major}.{minor}.{patch}"
    version_code = max(1, major * 10000 + minor * 100 + patch)
    tag = normalize_tag(version_name)

    update_brand_properties(brand_props, version_name, version_code)
    update_build_gradle(build_gradle, version_name, version_code)

    notes, prev_tag, _ = build_release_notes(
        tag=tag,
        repo=args.repo,
        repo_root=REPO_ROOT,
        changelog_path=changelog_path,
        ref="HEAD",
        prefer_changelog=False,
    )
    raw_body = notes.rsplit("\n\n**Full Changelog**:", 1)[0].rsplit("\n\n**Release Tag**:", 1)[0]
    changelog_updated = update_changelog_file(changelog_path, tag, args.repo, prev_tag, raw_body)

    print(f"Bumped version: {cur_major}.{cur_minor}.{cur_patch} -> {version_name} ({version_code})")
    print(f"Updated: {brand_props.relative_to(REPO_ROOT)}, {build_gradle.relative_to(REPO_ROOT)}")
    print(f"CHANGELOG.md: {'prepended ' + tag if changelog_updated else tag + ' already exists'}")

    if args.commit:
        subprocess.run(
            ["git", "add", "androidApp/brand.properties", "androidApp/build.gradle.kts", "CHANGELOG.md"],
            cwd=str(REPO_ROOT),
            check=True,
        )
        subprocess.run(
            ["git", "commit", "-m", f"chore(release): bump version to {version_name} ({version_code})"],
            cwd=str(REPO_ROOT),
            check=True,
        )
        if args.tag:
            subprocess.run(
                ["git", "tag", "-a", tag, "-m", f"Release {tag} ({version_code})"],
                cwd=str(REPO_ROOT),
                check=True,
            )
            print(f"Created commit & annotated tag {tag}. Push with: git push origin main {tag}")
    else:
        print(f"Next steps:\n  git add androidApp/brand.properties androidApp/build.gradle.kts CHANGELOG.md")
        print(f'  git commit -m "chore(release): bump version to {version_name} ({version_code})"')
        print(f'  git tag -a {tag} -m "Release {tag} ({version_code})"')
        print(f"  git push origin main {tag}")

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
