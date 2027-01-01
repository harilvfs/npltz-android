#!/usr/bin/env python3
# build phone mockups and rounded previews from images or urls.

from __future__ import annotations

import argparse
import os
import re
import shutil
import sys
import tempfile
from pathlib import Path
from urllib.parse import urlparse

try:
    from PIL import Image, ImageChops, ImageDraw, ImageOps
except ImportError:
    sys.exit("pillow is required. install it with: python3 -m pip install pillow")


ROOT = Path(__file__).resolve().parent.parent
RAW = ROOT / "docs/screens/raw"
DEVICE = ROOT / "docs/screens/device"
WEB = ROOT / "docs/screens/web"
SCREENS = ROOT / "docs/screens"
STORE = ROOT / "fastlane/metadata/android/en-US/images/phoneScreenshots"

# screen aperture in the cropped phone frame.
DEFAULT_SCREEN_AREA = (119, 41, 944, 2063)
DEFAULT_CAMERA = (591, 79, 17)
DEFAULT_PREVIEWS = (
    "about",
    "day",
    "events",
    "home",
    "intro",
    "notifications",
    "settings",
    "widgets",
    "year",
)
STORE_MAP = (
    ("home", "01-month.png"),
    ("year", "02-year.png"),
    ("day", "03-day-details.png"),
    ("events", "04-events.png"),
    ("widgets", "05-widgets.png"),
    ("notifications", "06-notification.png"),
)
COMPOSITE_NAMES = ("home", "year", "day")


def parse_size(value: str) -> tuple[int, int]:
    match = re.fullmatch(r"\s*(\d+)[xX,](\d+)\s*", value)
    if not match:
        raise argparse.ArgumentTypeError("size must be widthxheight, for example 720x1600")
    width, height = map(int, match.groups())
    if width < 1 or height < 1:
        raise argparse.ArgumentTypeError("size dimensions must be positive")
    return width, height


def parse_numbers(value: str, count: int, label: str) -> tuple[float, ...]:
    try:
        parts = tuple(float(part.strip()) for part in value.split(","))
    except ValueError as exc:
        raise argparse.ArgumentTypeError(f"{label} must be comma-separated numbers") from exc
    if len(parts) != count:
        raise argparse.ArgumentTypeError(f"{label} needs {count} comma-separated numbers")
    return parts


def atomic_save(image: Image.Image, path: Path, quality: int = 90) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    suffix = path.suffix.lower()
    formats = {".png": "PNG", ".webp": "WEBP", ".jpg": "JPEG", ".jpeg": "JPEG"}
    fmt = formats.get(suffix)
    if fmt is None:
        raise ValueError(f"unsupported output extension for {path}; use png, webp, or jpeg")

    output = image
    if fmt == "JPEG":
        if output.mode == "RGBA":
            background = Image.new("RGB", output.size, (14, 14, 18))
            background.paste(output, mask=output.getchannel("A"))
            output = background
        else:
            output = output.convert("RGB")

    fd, temp_name = tempfile.mkstemp(prefix=f".{path.stem}.", suffix=suffix, dir=path.parent)
    os.close(fd)
    temp_path = Path(temp_name)
    try:
        if fmt == "PNG":
            output.save(temp_path, format=fmt, optimize=True)
        elif fmt == "WEBP":
            output.save(temp_path, format=fmt, quality=quality, method=6)
        else:
            output.save(temp_path, format=fmt, quality=quality, optimize=True)
        os.replace(temp_path, path)
    finally:
        temp_path.unlink(missing_ok=True)


def load_source(source: str, viewport: tuple[int, int], full_page: bool) -> Image.Image:
    parsed = urlparse(source)
    if parsed.scheme in ("http", "https"):
        try:
            from playwright.sync_api import sync_playwright
        except ImportError as exc:
            raise RuntimeError(
                "url input needs playwright. install it with `python3 -m pip install playwright` "
                "and `python3 -m playwright install chromium`, or pass a saved screenshot file."
            ) from exc

        with sync_playwright() as playwright:
            try:
                browser = playwright.chromium.launch(headless=True)
            except Exception as exc:
                raise RuntimeError(
                    "playwright chromium is missing. run `python3 -m playwright install chromium`."
                ) from exc
            page = browser.new_page(viewport={"width": viewport[0], "height": viewport[1]}, device_scale_factor=1)
            try:
                page.goto(source, wait_until="domcontentloaded", timeout=45_000)
                try:
                    page.wait_for_load_state("networkidle", timeout=6_000)
                except Exception:
                    pass
                data = page.screenshot(full_page=full_page, type="png")
            except Exception as exc:
                raise RuntimeError(f"could not capture webpage {source}: {exc}") from exc
            finally:
                browser.close()
        from io import BytesIO

        return Image.open(BytesIO(data)).convert("RGBA")

    source_path = Path(source).expanduser()
    if not source_path.is_file():
        raise FileNotFoundError(f"input image does not exist: {source_path}")
    with Image.open(source_path) as opened:
        opened.load()
        return opened.convert("RGBA")


def rounded_mask(size: tuple[int, int], radius: float, supersample: int = 4) -> Image.Image:
    width, height = size
    scale = max(1, supersample)
    mask = Image.new("L", (width * scale, height * scale), 0)
    radius_px = min(max(0, round(radius * scale)), min(width, height) * scale // 2)
    ImageDraw.Draw(mask).rounded_rectangle(
        (0, 0, width * scale - 1, height * scale - 1),
        radius=radius_px,
        fill=255,
    )
    if scale > 1:
        mask = mask.resize(size, Image.Resampling.LANCZOS)
    return mask


def fit_image(
    source: Image.Image,
    size: tuple[int, int],
    fit: str,
    background: str = "#000000",
) -> Image.Image:
    if fit == "cover":
        return ImageOps.fit(source, size, method=Image.Resampling.LANCZOS, centering=(0.5, 0.5))
    if fit == "stretch":
        return source.resize(size, Image.Resampling.LANCZOS)

    canvas = Image.new("RGBA", size, background)
    source.thumbnail(size, Image.Resampling.LANCZOS)
    canvas.alpha_composite(source, ((size[0] - source.width) // 2, (size[1] - source.height) // 2))
    return canvas


def render_phone(
    source: Image.Image,
    template_path: Path,
    screen_area: tuple[float, float, float, float] = DEFAULT_SCREEN_AREA,
    corner_radius: float = 90,
    camera: tuple[float, float, float] | None = DEFAULT_CAMERA,
    fit: str = "cover",
    screen_background: str = "#000000",
) -> Image.Image:
    if not template_path.is_file():
        raise FileNotFoundError(f"boxmock frame template does not exist: {template_path}")
    with Image.open(template_path) as opened:
        frame = opened.convert("RGBA")
        opened.load()
    x, y, width, height = screen_area
    x0, y0 = round(x), round(y)
    w, h = round(width), round(height)
    if x0 < 0 or y0 < 0 or w < 1 or h < 1 or x0 + w > frame.width or y0 + h > frame.height:
        raise ValueError(
            f"screen area {(x0, y0, w, h)} does not fit template {frame.size}; "
            "adjust --screen-area"
        )

    screen = fit_image(source.convert("RGBA"), (w, h), fit, screen_background)
    mask = rounded_mask((w, h), corner_radius)
    frame.paste(screen, (x0, y0), mask)

    if camera is not None:
        cx, cy, radius = camera
        lens_mask = Image.new("L", frame.size, 0)
        scale = 4
        ImageDraw.Draw(lens_mask).ellipse(
            (
                round((cx - radius) * scale),
                round((cy - radius) * scale),
                round((cx + radius) * scale),
                round((cy + radius) * scale),
            ),
            fill=255,
        )
        lens_mask = lens_mask.resize(frame.size, Image.Resampling.LANCZOS)
        with Image.open(template_path) as opened:
            original_frame = opened.convert("RGBA")
        frame.paste(original_frame, (0, 0), lens_mask)
    return frame


def render_rounded(
    source: Image.Image,
    size: tuple[int, int] | None,
    radius: float,
    background: str | None,
) -> Image.Image:
    image = source.convert("RGBA")
    if size:
        image = ImageOps.fit(image, size, method=Image.Resampling.LANCZOS, centering=(0.5, 0.5))
    mask = rounded_mask(image.size, radius)
    image.putalpha(ImageChops.multiply(image.getchannel("A"), mask))
    if background is None or background.lower() == "transparent":
        return image
    canvas = Image.new("RGBA", image.size, background)
    canvas.alpha_composite(image)
    return canvas


def save_webp(source: Image.Image, output: Path, size: tuple[int, int], quality: int) -> None:
    preview = ImageOps.fit(source.convert("RGBA"), size, method=Image.Resampling.LANCZOS, centering=(0.5, 0.5))
    atomic_save(preview, output, quality)


def refresh_store() -> None:
    for source_name, target_name in STORE_MAP:
        source_path = RAW / f"{source_name}.png"
        if not source_path.is_file():
            raise FileNotFoundError(f"missing store source: {source_path}")
        with Image.open(source_path) as opened:
            image = opened.convert("RGBA")
        image = render_rounded(image, None, round(image.width * 0.082), "#0e0e12")
        target = STORE / target_name
        atomic_save(image, target)
        print(target.relative_to(ROOT), flush=True)


def refresh_project(
    quality: int = 90,
    with_store: bool = True,
    names: list[str] | None = None,
) -> None:
    DEVICE.mkdir(parents=True, exist_ok=True)
    WEB.mkdir(parents=True, exist_ok=True)
    default_template = DEVICE / "home.png"
    if not default_template.is_file():
        raise FileNotFoundError(f"missing default boxmock frame template: {default_template}")

    all_raw = {path.stem: path for path in RAW.glob("*.png")}
    selected = set(names) if names else None
    if selected:
        missing = sorted(selected - all_raw.keys())
        if missing:
            raise FileNotFoundError(f"raw screenshots not found: {', '.join(missing)}")
    raw_screens = [all_raw[name] for name in sorted(selected)] if selected else sorted(all_raw.values())
    if not raw_screens:
        raise FileNotFoundError(f"no raw screenshots found in {RAW}")

    for raw_path in raw_screens:
        name = raw_path.stem
        device_path = DEVICE / f"{name}.png"
        template = device_path if device_path.is_file() else default_template
        with Image.open(raw_path) as opened:
            source = opened.convert("RGBA")
        mockup = render_phone(source, template)
        atomic_save(mockup, device_path)
        save_webp(mockup, WEB / f"{name}.webp", (700, 1340), quality)
        print(
            f"updated {device_path.relative_to(ROOT)} and {(WEB / f'{name}.webp').relative_to(ROOT)}",
            flush=True,
        )

    for name in DEFAULT_PREVIEWS:
        if selected is not None and name not in selected:
            continue
        source_path = RAW / f"{name}.png"
        if not source_path.is_file():
            continue
        with Image.open(source_path) as opened:
            source = opened.convert("RGBA")
        preview = render_rounded(source, (756, 1636), 70, "transparent")
        target = SCREENS / f"{name}.png"
        atomic_save(preview, target)
        print(f"updated {target.relative_to(ROOT)}", flush=True)

    if selected is None or "home" in selected:
        with Image.open(DEVICE / "home.png") as opened:
            save_webp(opened.convert("RGBA"), WEB / "home-hero.webp", (900, 1723), quality)

    if selected is None or selected.intersection(COMPOSITE_NAMES):
        canvas = Image.new("RGBA", (2324, 1447), (0, 0, 0, 0))
        images = []
        for name in COMPOSITE_NAMES:
            image_path = DEVICE / f"{name}.png"
            if not image_path.is_file():
                raise FileNotFoundError(f"missing composite image: {image_path}")
            with Image.open(image_path) as opened:
                image = opened.convert("RGBA")
            height = 1350
            width = round(image.width * height / image.height)
            images.append(image.resize((width, height), Image.Resampling.LANCZOS))
        gap = (canvas.width - sum(image.width for image in images)) // 4
        x = gap
        for image in images:
            canvas.alpha_composite(image, (x, 15))
            x += image.width + gap
        atomic_save(canvas, ROOT / "docs/screens-1.png")
        print("updated docs/screens-1.png", flush=True)

    if selected is None or "events" in selected:
        shutil.copyfile(DEVICE / "events.png", ROOT / "docs/screens-2.png")
        print("updated docs/screens-2.png", flush=True)
    if selected is None or "widgets" in selected:
        shutil.copyfile(DEVICE / "widgets.png", ROOT / "docs/widgets.png")
        print("updated docs/widgets.png", flush=True)

    store_names = {name for name, _ in STORE_MAP}
    if with_store and (selected is None or selected.intersection(store_names)):
        refresh_store()


def command_make(args: argparse.Namespace) -> None:
    source = load_source(args.source, args.viewport, args.full_page)
    template = Path(args.template).expanduser()
    output = Path(args.output).expanduser()
    if args.source.startswith(("http://", "https://")) is False:
        source_path = Path(args.source).expanduser()
        if source_path.resolve() == output.resolve():
            raise ValueError("input and device output must be different paths")
    phone = render_phone(
        source,
        template,
        args.screen_area,
        args.radius,
        None if args.no_camera else args.camera,
        args.fit,
        args.screen_background,
    )
    atomic_save(phone, output, args.quality)
    print(output)
    if args.rounded_output:
        rounded = render_rounded(source, args.rounded_size, args.rounded_radius, args.rounded_background)
        atomic_save(rounded, Path(args.rounded_output).expanduser(), args.quality)
        print(args.rounded_output)
    if args.web_output:
        size = args.web_size or (700, 1340)
        save_webp(phone, Path(args.web_output).expanduser(), size, args.quality)
        print(args.web_output)


def command_round(args: argparse.Namespace) -> None:
    source = load_source(args.source, args.viewport, args.full_page)
    output = Path(args.output).expanduser()
    rounded = render_rounded(source, args.size, args.radius, args.background)
    atomic_save(rounded, output, args.quality)
    print(output)


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        description="create phone renders, rounded previews, or refresh project screenshot assets."
    )
    subparsers = parser.add_subparsers(dest="command", required=True)

    make = subparsers.add_parser("make", help="make a device mockup and optional rounded/webp previews")
    make.add_argument("source", help="image path or webpage url; urls need optional playwright chromium")
    make.add_argument("output", help="device png output path")
    make.add_argument("--template", default=str(DEVICE / "home.png"), help="boxmock-rendered pixel frame png")
    make.add_argument("--fit", choices=("cover", "contain", "stretch"), default="cover")
    make.add_argument("--radius", type=float, default=90, help="screen-corner radius in template pixels")
    make.add_argument("--screen-area", type=lambda v: parse_numbers(v, 4, "screen area"), default=DEFAULT_SCREEN_AREA,
                      metavar="x,y,width,height", help="screen rectangle in template pixels")
    make.add_argument("--camera", type=lambda v: parse_numbers(v, 3, "camera"), default=DEFAULT_CAMERA,
                      metavar="x,y,radius", help="camera lens overlay to preserve; use --no-camera to disable")
    make.add_argument("--no-camera", action="store_true", help="do not preserve the template camera optics")
    make.add_argument("--screen-background", default="#000000", help="letterbox color for --fit contain")
    make.add_argument("--rounded-output", help="also write a rounded preview of the source image")
    make.add_argument("--rounded-size", type=parse_size, default=(756, 1636))
    make.add_argument("--rounded-radius", type=float, default=70)
    make.add_argument("--rounded-background", default="transparent")
    make.add_argument("--web-output", help="also write a webp of the device mockup")
    make.add_argument("--web-size", type=parse_size, default=(700, 1340))
    make.add_argument("--viewport", type=parse_size, default=(720, 1600), help="url capture viewport")
    make.add_argument("--full-page", action="store_true", help="capture the whole page for URL sources")
    make.add_argument("--quality", type=int, default=90)
    make.set_defaults(run=command_make)

    rounded = subparsers.add_parser("round", help="make a rounded-corner image from an image or url")
    rounded.add_argument("source", help="image path or webpage url")
    rounded.add_argument("output", help="png, webp, or jpeg output path")
    rounded.add_argument("--size", type=parse_size, help="optional output size, e.g. 756x1636")
    rounded.add_argument("--radius", type=float, default=70)
    rounded.add_argument("--background", default="transparent", help="transparent or a color like #0e0e12")
    rounded.add_argument("--viewport", type=parse_size, default=(720, 1600))
    rounded.add_argument("--full-page", action="store_true")
    rounded.add_argument("--quality", type=int, default=90)
    rounded.set_defaults(run=command_round)

    refresh = subparsers.add_parser("refresh", help="rebuild every raw screenshot's phone frame and previews")
    refresh.add_argument("names", nargs="*", help="optional raw screenshot names to refresh")
    refresh.add_argument("--quality", type=int, default=90)
    refresh.add_argument("--no-store", action="store_true", help="leave store screenshot copies untouched")
    refresh.set_defaults(run=lambda args: refresh_project(args.quality, not args.no_store, args.names))
    return parser


def main() -> int:
    parser = build_parser()
    args = parser.parse_args()
    if hasattr(args, "quality") and not 1 <= args.quality <= 100:
        parser.error("--quality must be between 1 and 100")
    try:
        args.run(args)
    except (FileNotFoundError, RuntimeError, ValueError) as exc:
        parser.exit(2, f"error: {exc}\n")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
