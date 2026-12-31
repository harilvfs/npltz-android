# Regenerating screenshots

Keep these outputs in sync for each changed screen:

- `docs/screens/raw/<name>.png`: raw device capture, `720x1600`
- `docs/screens/device/<name>.png`: transparent Pixel 9 Pro mockup, `1182x2263`
- `docs/screens/web/<name>.webp`: website preview, `700x1340`, quality `90`
- `docs/screens/<name>.png`: rounded raw preview, `756x1636` (about, day, events, home, notifications, settings, year)
- `docs/screens-1.png`: home, year and day mockups in phone frames, `2324x1447`
- `docs/screens-2.png`: copy of `docs/screens/device/events.png`
- `docs/widgets.png`: copy of `docs/screens/device/widgets.png`
- `fastlane/metadata/android/en-US/images/phoneScreenshots/*.png`

Do not try to match old PNG pixels. Regenerate every derived file from the current captures.

## 1. Capture raw screenshots

Use the dark theme at `720x1600`. Captures must have no status bar or navigation bar.

Save the current system-bar setting, then hide the status and navigation bars:

```sh
adb shell settings get global policy_control
adb shell settings put global policy_control immersive.full=*
# capture screens
adb shell settings put global policy_control "<saved-value>"   # e.g. immersive.preconfirms=*
```

Restore the saved value for `policy_control` after capturing. Save each screen as `docs/screens/raw/<name>.png`.

## 2. Render device mockups with boxmock

Use [boxmock](https://github.com/boxcreate/boxmock) commit `113959e11c13e5951d74cd4bfea0433349bab2d0` and its 2D renderer (`renderMockup(canvas, image, options, 1)`).

Settings:

- Pixel 9 Pro, Obsidian finish
- Studio lighting, glass glare `0.35`, camera optics on
- Transparent background, `padding: 0`, freeform canvas
- Shadow on: opacity `0.65`, blur `60`, offset Y `30`, offset X `0`, spread `5`, contact `0.65`
- Screenshot fit `cover`, centered, no status bar or navigation pill
- Device scale `0.996729`, offsets and rotations `0`

The renderer output is `1220x2289`. Crop `(19, 0)` to `1182x2263` so the phone stays horizontally centered with its top at `15px`. Save as RGBA PNG to `docs/screens/device/<name>.png`.

Reference geometry: screenshot area `x=118.57`, `y=41.06`, `944.90x2063.23`, radius `89.71`.

## 3. Regenerate docs previews and website WebPs

Run:

```sh
python3 tools/refresh-docs-screenshots.py
```

The script creates the WebPs, rounded previews, composite images and copies from the files in `docs/screens/raw` and `docs/screens/device`. Add or rename screens in the script lists when the screenshot set changes.

Then update the fastlane store screenshots:

```sh
python3 tools/sync-store-screenshots.py
```
