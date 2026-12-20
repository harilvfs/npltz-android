# Regenerating screenshots

Keep these outputs in sync for each changed screen:

- `docs/screens/raw/<name>.png`: raw device capture, `720x1600`
- `docs/screens/device/<name>.png`: transparent Pixel 9 Pro mockup, `1182x2263`
- `docs/screens/web/<name>.webp`: website preview, `700x1340`, quality `90`
- `fastlane/metadata/android/en-US/images/phoneScreenshots/*.png`: run `python3 tools/sync-store-screenshots.py`

## 1. Capture raw screenshots

Use the dark theme at `720x1600`.

Save the current system-bar setting, then hide the status and navigation bars while capturing home-screen widgets:

```sh
adb shell settings get global policy_control
adb shell settings put global policy_control immersive.full=*
# capture home screen
adb shell settings put global policy_control "<saved-value>"   # e.g. immersive.preconfirms=*
```

Restore the saved value for `policy_control` after capturing. Open the target screen or bottom sheet (for example, Settings > Events & notes) and capture it as PNG into `docs/screens/raw/<name>.png`.

## 2. Render the Pixel 9 Pro mockup with boxmock

Use [boxmock](https://github.com/boxcreate/boxmock) 2D renderer commit `113959e11c13e5951d74cd4bfea0433349bab2d0`, with:

- Pixel 9 Pro, Obsidian finish
- Studio lighting, glass glare `0.35`, camera optics on
- Transparent background
- Shadow on: opacity `0.65`, blur `60`, offset Y `30`, offset X `0`, spread `5`
- Screenshot fit `cover`, centered, no status bar or navigation pill

Match the existing mockup geometry: output `1182x2263`, device scale `0.996729`, phone top `15`, horizontally centered. The screenshot screen area is `x=118.57`, `y=41.06`, `944.90x2063.23`, radius `89.71`. Save as `docs/screens/device/<name>.png`.

## 3. Generate website previews

From each device mockup, resize to `700x1340` and save as WebP quality `90`:

```sh
python3 - <<'EOF'
from PIL import Image
for name in ("widgets", "events"):
    im = Image.open(f"docs/screens/device/{name}.png").convert("RGBA")
    im.resize((700, 1340), Image.LANCZOS).save(
        f"docs/screens/web/{name}.webp", "WEBP", quality=90, method=6
    )
EOF
```

Then update the Play Store screenshots:

```sh
python3 tools/sync-store-screenshots.py
```
