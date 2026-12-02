#!/usr/bin/env python3
"""
Generate structured Markdown release notes for KoAkademy Mobile releases.

Resolution order:
1. Curated entry for the target version in CHANGELOG.md (if present and non-empty).
2. Auto-generated categorized notes parsed from git commits since the previous semver tag.

Also supports `--update-changelog` to prepend a generated version section into CHANGELOG.md
during release bumps.
"""

from __future__ import annotations

import argparse
import datetime
import re
import subprocess
import sys
from pathlib import Path

SEMVER_TAG_RE = re.compile(r"^[vV]?(\d+)(?:\.(\d+))?(?:\.(\d+))?(?:[-+].*)?$")
CONVENTIONAL_RE = re.compile(
    r"^(?P<type>feat|fix|perf|refactor|style|ci|build|docs|chore|test|revert)"
    r"(?:\((?P<scope>[^)]+)\))?(?P<breaking>!)?"
    r":\s*(?P<desc>.+)$",
    re.IGNORECASE,
)
RELEASE_BUMP_RE = re.compile(
    r"^(?:chore\(release\):\s*bump\s+version|release\s+v?\d+\.\d+|merge\s+branch\s+')",
    re.IGNORECASE,
)

CATEGORY_ORDER = [
    ("feat", "What's New"),
    ("fix", "Bug Fixes"),
    ("improve", "Improvements"),
    ("ci", "Build & CI"),
    ("other", "Other Changes"),
]


def run_git(args: list[str], cwd: Path) -> str:
    proc = subprocess.run(
        ["git", *args],
        cwd=str(cwd),
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
        check=False,
    )
    if proc.returncode != 0:
        return ""
    return proc.stdout.strip()


def parse_version_tuple(tag: str) -> tuple[int, int, int] | None:
    m = SEMVER_TAG_RE.match(tag.strip())
    if not m:
        return None
    return (
        int(m.group(1) or 0),
        int(m.group(2) or 0),
        int(m.group(3) or 0),
    )


def normalize_tag(tag: str) -> str:
    clean = tag.strip()
    if not clean:
        return "v0.1.0"
    if not clean.lower().startswith("v") and re.match(r"^\d", clean):
        return f"v{clean}"
    return clean


def find_previous_tag(current_tag: str, repo_root: Path) -> str | None:
    raw_tags = run_git(["tag", "--list"], repo_root)
    if not raw_tags:
        return None

    current_ver = parse_version_tuple(current_tag)
    candidates: list[tuple[tuple[int, int, int], str]] = []

    for line in raw_tags.splitlines():
        t = line.strip()
        if not t or t == current_tag:
            continue
        ver = parse_version_tuple(t)
        if ver is None:
            continue
        if current_ver is not None and ver >= current_ver:
            continue
        candidates.append((ver, t))

    if not candidates:
        return None
    candidates.sort(key=lambda item: item[0], reverse=True)
    return candidates[0][1]


def extract_changelog_section(changelog_path: Path, tag: str) -> str | None:
    if not changelog_path.is_file():
        return None

    text = changelog_path.read_text(encoding="utf-8", errors="replace")
    clean_ver = re.sub(r"^[vV]+", "", tag.strip())
    tag_variants = {tag.strip().lower(), f"v{clean_ver}".lower(), clean_ver.lower()}

    lines = text.splitlines()
    start_idx: int | None = None
    end_idx: int = len(lines)

    header_re = re.compile(r"^##\s+\[?([^\]\s]+)\]?(?:\s|$)")

    for i, line in enumerate(lines):
        m = header_re.match(line.strip())
        if not m:
            continue
        heading_token = m.group(1).strip().lower()
        if start_idx is None:
            if heading_token in tag_variants:
                start_idx = i + 1
        else:
            end_idx = i
            break

    if start_idx is None:
        return None

    section_lines = lines[start_idx:end_idx]
    # Trim trailing reference links if this was the last section in CHANGELOG.md
    cleaned_lines: list[str] = []
    for line in section_lines:
        if re.match(r"^\[[^\]]+\]:\s+https?://", line.strip()):
            break
        cleaned_lines.append(line)

    body = "\n".join(cleaned_lines).strip()
    if not body:
        return None

    # Promote `### Heading` -> `## Heading` for crisp GitHub Release formatting
    promoted = re.sub(r"(?m)^###\s+", "## ", body)
    return promoted


def extract_unreleased_bullets(changelog_path: Path) -> str:
    if not changelog_path.is_file():
        return ""
    text = changelog_path.read_text(encoding="utf-8", errors="replace")
    lines = text.splitlines()
    start_idx: int | None = None
    end_idx = len(lines)
    header_re = re.compile(r"^##\s+")
    for i, line in enumerate(lines):
        if start_idx is None:
            if re.match(r"^##\s+\[?Unreleased\]?", line.strip(), re.IGNORECASE):
                start_idx = i + 1
        elif header_re.match(line.strip()):
            end_idx = i
            break
    if start_idx is None:
        return ""
    return "\n".join(lines[start_idx:end_idx]).strip()


def classify_commit(subject: str) -> tuple[str, str]:
    clean = subject.strip()
    m = CONVENTIONAL_RE.match(clean)
    if not m:
        text = clean[:1].upper() + clean[1:] if clean else clean
        return ("other", text)

    ctype = m.group("type").lower()
    scope = (m.group("scope") or "").strip()
    desc = m.group("desc").strip()
    if desc:
        desc = desc[0].upper() + desc[1:]

    formatted = f"**{scope}**: {desc}" if scope else desc
    if ctype == "feat":
        return ("feat", formatted)
    if ctype == "fix":
        return ("fix", formatted)
    if ctype in ("perf", "refactor", "style"):
        return ("improve", formatted)
    if ctype in ("ci", "build", "docs", "chore", "test"):
        return ("ci", formatted)
    return ("other", formatted)


def generate_notes_from_git(
    target_ref: str,
    prev_tag: str | None,
    repo_root: Path,
    heading_level: str = "##",
) -> str:
    rev_range = f"{prev_tag}..{target_ref}" if prev_tag else target_ref
    sep_commit = "\x1e"
    sep_field = "\x1f"
    raw = run_git(
        ["log", "--no-merges", f"--format=%h{sep_field}%s{sep_field}%b{sep_commit}", rev_range],
        repo_root,
    )

    grouped: dict[str, list[str]] = {key: [] for key, _ in CATEGORY_ORDER}
    seen_lines: set[str] = set()

    for record in raw.split(sep_commit):
        record = record.strip()
        if not record:
            continue
        parts = record.split(sep_field)
        if len(parts) < 2:
            continue
        sha = parts[0].strip()
        subject = parts[1].strip()
        body = parts[2].strip() if len(parts) > 2 else ""

        if not subject or RELEASE_BUMP_RE.match(subject):
            continue

        cat, formatted = classify_commit(subject)
        bullet_key = formatted.lower()
        if bullet_key not in seen_lines:
            seen_lines.add(bullet_key)
            grouped[cat].append(f"- {formatted} (`{sha}`)")

        # Include clean sub-bullets from commit body when present
        for body_line in body.splitlines():
            bl = body_line.strip()
            if bl.startswith(("- ", "* ")):
                detail = bl[2:].strip()
                if detail and detail.lower() not in seen_lines:
                    seen_lines.add(detail.lower())
                    grouped[cat].append(f"  - {detail}")

    sections: list[str] = []
    for key, title in CATEGORY_ORDER:
        items = grouped[key]
        if items:
            sections.append(f"{heading_level} {title}\n" + "\n".join(items))

    if not sections:
        sections.append(f"{heading_level} Improvements\n- Maintenance updates and stability improvements.")

    return "\n\n".join(sections)


def update_changelog_file(
    changelog_path: Path,
    tag: str,
    repo: str,
    prev_tag: str | None,
    body_markdown: str,
) -> bool:
    """Insert a new release section under `## [Unreleased]` if not already present."""
    if extract_changelog_section(changelog_path, tag) is not None:
        return False

    today = datetime.date.today().isoformat()
    # Demote `## Heading` -> `### Heading` inside CHANGELOG.md
    demoted = re.sub(r"(?m)^##\s+", "### ", body_markdown.strip())
    unreleased_existing = extract_unreleased_bullets(changelog_path)
    if unreleased_existing:
        section_content = unreleased_existing
    else:
        section_content = demoted

    new_section = f"## [{tag}] - {today}\n\n{section_content}\n"

    if not changelog_path.is_file():
        initial = (
            "# Changelog\n\n"
            "All notable changes to **KoAkademy Mobile** are documented in this file.\n\n"
            "## [Unreleased]\n\n"
            f"{new_section}\n"
            f"[Unreleased]: https://github.com/{repo}/compare/{tag}...HEAD\n"
            + (
                f"[{tag}]: https://github.com/{repo}/compare/{prev_tag}...{tag}\n"
                if prev_tag
                else f"[{tag}]: https://github.com/{repo}/releases/tag/{tag}\n"
            )
        )
        changelog_path.write_text(initial, encoding="utf-8")
        return True

    original = changelog_path.read_text(encoding="utf-8", errors="replace")

    # Replace everything between `## [Unreleased]` and next `## ` with clean Unreleased + new section
    unreleased_pattern = re.compile(
        r"(?ms)^##\s+\[?Unreleased\]?.*?(?=^##\s+|\Z)",
    )
    if unreleased_pattern.search(original):
        updated = unreleased_pattern.sub(
            f"## [Unreleased]\n\n{new_section}\n",
            original,
            count=1,
        )
    else:
        updated = f"## [Unreleased]\n\n{new_section}\n" + original

    # Update or insert comparison links at the bottom
    unreleased_link = f"[Unreleased]: https://github.com/{repo}/compare/{tag}...HEAD"
    tag_link = (
        f"[{tag}]: https://github.com/{repo}/compare/{prev_tag}...{tag}"
        if prev_tag
        else f"[{tag}]: https://github.com/{repo}/releases/tag/{tag}"
    )

    if re.search(r"(?m)^\[Unreleased\]:\s+", updated):
        updated = re.sub(
            r"(?m)^\[Unreleased\]:\s+.*$",
            f"{unreleased_link}\n{tag_link}",
            updated,
            count=1,
        )
    else:
        updated = updated.rstrip() + f"\n\n{unreleased_link}\n{tag_link}\n"

    changelog_path.write_text(updated, encoding="utf-8")
    return True


def build_release_notes(
    tag: str,
    repo: str,
    repo_root: Path,
    changelog_path: Path,
    ref: str | None = None,
    prefer_changelog: bool = True,
) -> tuple[str, str | None, str]:
    """Return (full_markdown_notes, prev_tag, source_kind)."""
    norm_tag = normalize_tag(tag)
    prev_tag = find_previous_tag(norm_tag, repo_root)

    # Resolve target git ref (tag if it exists, otherwise HEAD)
    target_ref = ref
    if not target_ref:
        tag_exists = bool(run_git(["rev-parse", "--verify", f"refs/tags/{norm_tag}"], repo_root))
        target_ref = norm_tag if tag_exists else "HEAD"

    body: str | None = None
    source = "git"

    if prefer_changelog:
        body = extract_changelog_section(changelog_path, norm_tag)
        if body:
            source = "changelog"

    if not body:
        body = generate_notes_from_git(target_ref, prev_tag, repo_root, heading_level="##")
        source = "git"

    footer = (
        f"**Full Changelog**: https://github.com/{repo}/compare/{prev_tag}...{norm_tag}"
        if prev_tag
        else f"**Release Tag**: https://github.com/{repo}/releases/tag/{norm_tag}"
    )

    full_notes = f"{body.strip()}\n\n{footer}\n"
    return full_notes, prev_tag, source


def main() -> int:
    parser = argparse.ArgumentParser(description="Generate release notes for KoAkademy Mobile.")
    parser.add_argument("--tag", required=True, help="Release tag (e.g. v0.5.2)")
    parser.add_argument("--repo", default="koamishin/koakademy-mobile", help="GitHub owner/repo slug")
    parser.add_argument("--changelog", default="CHANGELOG.md", help="Path to CHANGELOG.md")
    parser.add_argument("--ref", default=None, help="Git ref to scan when falling back to commit log")
    parser.add_argument("--output", default=None, help="Write generated release notes to this file")
    parser.add_argument(
        "--from-git-only",
        action="store_true",
        help="Ignore CHANGELOG.md and generate purely from git history",
    )
    parser.add_argument(
        "--update-changelog",
        action="store_true",
        help="Insert generated notes into CHANGELOG.md if the tag section does not yet exist",
    )
    args = parser.parse_args()

    repo_root = Path.cwd()
    changelog_path = Path(args.changelog)
    if not changelog_path.is_absolute():
        changelog_path = repo_root / changelog_path

    norm_tag = normalize_tag(args.tag)
    notes, prev_tag, source = build_release_notes(
        tag=norm_tag,
        repo=args.repo,
        repo_root=repo_root,
        changelog_path=changelog_path,
        ref=args.ref,
        prefer_changelog=not args.from_git_only,
    )

    if args.update_changelog:
        raw_body = notes.rsplit("\n\n**Full Changelog**:", 1)[0].rsplit("\n\n**Release Tag**:", 1)[0]
        changed = update_changelog_file(changelog_path, norm_tag, args.repo, prev_tag, raw_body)
        status = "updated" if changed else "already has section"
        print(f"CHANGELOG.md {status} for {norm_tag} (prev={prev_tag or 'none'}).", file=sys.stderr)

    if args.output:
        out_path = Path(args.output)
        out_path.parent.mkdir(parents=True, exist_ok=True)
        out_path.write_text(notes, encoding="utf-8")
        print(
            f"Generated release notes for {norm_tag} from {source} (prev={prev_tag or 'none'}) -> {out_path}",
            file=sys.stderr,
        )
    else:
        sys.stdout.write(notes)

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
