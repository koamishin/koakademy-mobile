#!/usr/bin/env python3
"""Fetch the KoAkademy server logo (GET /api/v1/public/mobile-config -> institution.logo_url)
and generate Android launcher icon resources into --out-dir. Never fails the build: exits 0 on any problem."""
import argparse, io, json, sys, urllib.parse, urllib.request
from pathlib import Path

def fetch(url, timeout=20):
    req = urllib.request.Request(url, headers={"User-Agent": "koakademy-icon-sync", "Accept": "*/*"})
    with urllib.request.urlopen(req, timeout=timeout) as r:
        return r.read()

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--server-url", required=True)
    ap.add_argument("--out-dir", required=True)
    a = ap.parse_args()
    try:
        from PIL import Image, ImageDraw
    except ImportError:
        print("Pillow missing; skipping server icon."); return
    base = a.server_url.rstrip("/")
    try:
        cfg = json.loads(fetch(base + "/api/v1/public/mobile-config"))
        node = cfg.get("data", cfg) if isinstance(cfg, dict) else {}
        logo = (node.get("institution") or {}).get("logo_url") or ""
        if not logo:
            print("Server config has no institution.logo_url; keeping default icon."); return
        logo = urllib.parse.urljoin(base + "/", logo)
        img = Image.open(io.BytesIO(fetch(logo))).convert("RGBA")
    except Exception as exc:
        print(f"Could not fetch server icon ({exc}); keeping default icon."); return

    out = Path(a.out_dir)
    def fit(im, size):
        im = im.copy(); im.thumbnail((size, size), Image.LANCZOS)
        canvas = Image.new("RGBA", (size, size), (0, 0, 0, 0))
        canvas.paste(im, ((size - im.width) // 2, (size - im.height) // 2), im)
        return canvas

    nodpi = out / "drawable-nodpi"; nodpi.mkdir(parents=True, exist_ok=True)
    fg = Image.new("RGBA", (432, 432), (0, 0, 0, 0))
    logo_fg = fit(img, 260); fg.paste(logo_fg, (86, 86), logo_fg)
    fg.save(nodpi / "ic_brand_foreground.png")

    v = out / "values"; v.mkdir(parents=True, exist_ok=True)
    (v / "ic_brand_colors.xml").write_text(
        '<?xml version="1.0" encoding="utf-8"?>\n<resources>\n    <color name="ic_brand_launcher_bg">#FFFFFFFF</color>\n</resources>\n', encoding="utf-8")
    adaptive = ('<?xml version="1.0" encoding="utf-8"?>\n<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
                '    <background android:drawable="@color/ic_brand_launcher_bg"/>\n'
                '    <foreground android:drawable="@drawable/ic_brand_foreground"/>\n</adaptive-icon>\n')
    any26 = out / "mipmap-anydpi-v26"; any26.mkdir(parents=True, exist_ok=True)
    for n in ("ic_launcher.xml", "ic_launcher_round.xml"):
        (any26 / n).write_text(adaptive, encoding="utf-8")

    for dens, size in {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}.items():
        d = out / f"mipmap-{dens}"; d.mkdir(parents=True, exist_ok=True)
        sq = Image.new("RGBA", (size, size), (255, 255, 255, 255))
        inner = fit(img, int(size * 0.78)); sq.paste(inner, ((size - inner.width) // 2, (size - inner.height) // 2), inner)
        sq.save(d / "ic_launcher.png")
        mask = Image.new("L", (size, size), 0); ImageDraw.Draw(mask).ellipse((0, 0, size - 1, size - 1), fill=255)
        rd = Image.new("RGBA", (size, size), (0, 0, 0, 0)); rd.paste(sq, (0, 0), mask)
        rd.save(d / "ic_launcher_round.png")
    print(f"Generated launcher icons from {logo}")

if __name__ == "__main__":
    main()
