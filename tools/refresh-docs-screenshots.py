#!/usr/bin/env python3
import shutil
import sys
from pathlib import Path

try:
    from PIL import Image, ImageDraw
except ImportError:
    sys.exit("pillow is required: pip install pillow")

ROOT = Path(__file__).resolve().parent.parent
RAW = ROOT / "docs/screens/raw"
DEVICE = ROOT / "docs/screens/device"
WEB = ROOT / "docs/screens/web"
SCREENS = ROOT / "docs/screens"
DOCS = ROOT / "docs"

PREVIEW_NAMES = (
    "about",
    "day",
    "events",
    "home",
    "notifications",
    "settings",
    "year",
)
COMPOSITE_NAMES = ("home", "year", "day")


def save_webp(im, path, size):
    im.resize(size, Image.LANCZOS).save(path, "WEBP", quality=90, method=6)


def save_preview(name):
    src = RAW / f"{name}.png"
    if not src.is_file():
        sys.exit(f"missing {src}")

    im = Image.open(src).convert("RGBA").resize((756, 1636), Image.LANCZOS)
    mask = Image.new("L", im.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        (0, 0, im.width - 1, im.height - 1), 70, fill=255
    )
    out = Image.new("RGBA", im.size, (0, 0, 0, 0))
    out.paste(im, (0, 0), mask)
    out.save(SCREENS / f"{name}.png", "PNG", optimize=True)


def save_composite():
    canvas = Image.new("RGBA", (2324, 1447), (0, 0, 0, 0))
    images = []
    for name in COMPOSITE_NAMES:
        src = DEVICE / f"{name}.png"
        if not src.is_file():
            sys.exit(f"missing {src}")
        im = Image.open(src).convert("RGBA")
        height = 1350
        width = round(im.width * height / im.height)
        images.append(im.resize((width, height), Image.LANCZOS))

    gap = (canvas.width - sum(im.width for im in images)) // 4
    x = gap
    for im in images:
        canvas.alpha_composite(im, (x, 15))
        x += im.width + gap
    canvas.save(DOCS / "screens-1.png", "PNG", optimize=True)


def main():
    DEVICE.mkdir(parents=True, exist_ok=True)
    WEB.mkdir(parents=True, exist_ok=True)

    for name in PREVIEW_NAMES:
        save_preview(name)
        print(f"docs/screens/{name}.png")

    devices = sorted(DEVICE.glob("*.png"))
    if not devices:
        sys.exit(f"no device mockups in {DEVICE}")

    for src in devices:
        im = Image.open(src).convert("RGBA")
        dst = WEB / f"{src.stem}.webp"
        save_webp(im, dst, (700, 1340))
        print(dst.relative_to(ROOT))

    home = DEVICE / "home.png"
    if not home.is_file():
        sys.exit(f"missing {home}")
    save_webp(Image.open(home).convert("RGBA"), WEB / "home-hero.webp", (900, 1723))
    print("docs/screens/web/home-hero.webp")

    save_composite()
    print("docs/screens-1.png")
    shutil.copyfile(DEVICE / "events.png", DOCS / "screens-2.png")
    print("docs/screens-2.png")
    shutil.copyfile(DEVICE / "widgets.png", DOCS / "widgets.png")
    print("docs/widgets.png")


if __name__ == "__main__":
    main()
