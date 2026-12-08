#!/usr/bin/env python3
import sys
from pathlib import Path

try:
    from PIL import Image, ImageDraw
except ImportError:
    sys.exit("pillow is required: pip install pillow")

ROOT = Path(__file__).resolve().parent.parent
SRC = ROOT / "docs/screens/raw"
DST = ROOT / "fastlane/metadata/android/en-US/images/phoneScreenshots"

BACKGROUND = (14, 14, 18)
RADIUS_RATIO = 0.082
SCALE = 4

SCREENSHOTS = [
    ("home.png", "01-month.png"),
    ("year.png", "02-year.png"),
    ("day.png", "03-day-details.png"),
    ("events.png", "04-events.png"),
    ("widgets.png", "05-widgets.png"),
    ("notifications.png", "06-notification.png"),
]


def round_corners(im):
    width, height = im.size
    radius = round(width * RADIUS_RATIO)
    mask = Image.new("L", (width * SCALE, height * SCALE), 0)
    draw = ImageDraw.Draw(mask)
    draw.rounded_rectangle(
        (0, 0, width * SCALE - 1, height * SCALE - 1),
        radius * SCALE,
        fill=255,
    )
    mask = mask.resize((width, height), Image.LANCZOS)
    out = Image.new("RGB", (width, height), BACKGROUND)
    out.paste(im, (0, 0), mask)
    return out


def main():
    for src_name, dst_name in SCREENSHOTS:
        src = SRC / src_name
        if not src.is_file():
            sys.exit(f"missing {src}")

        im = Image.open(src).convert("RGB")
        out = round_corners(im)
        dst = DST / dst_name
        out.save(dst, "PNG", optimize=True)
        print(dst.relative_to(ROOT))


if __name__ == "__main__":
    main()
