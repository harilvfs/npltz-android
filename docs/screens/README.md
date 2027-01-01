# screenshots

run `python3 tools/screenshot_assets.py refresh` after changing files in `docs/screens/raw/`. pass names to refresh only selected screens, for example `refresh theme-dracula theme-nord --no-store`.

the script rebuilds device frames, website webps, rounded previews, composites, and store screenshots.

- website images: `docs/screens/web/`
- readme image: `docs/screens-1.png`
- widget image: `docs/widgets.png`
- store images: `fastlane/metadata/android/en-US/images/phoneScreenshots/`

## frame setup

the frame template uses boxmock at commit `113959e11c13e5951d74cd4bfea0433349bab2d0`: pixel 9 pro, obsidian, studio lighting, glare `0.35`, transparent freeform canvas, padding `0`, shadow `0.65/60/0/30/5/0.65`, scale `0.996729`, cover fit, and no system bars or rotation.

export at `1x`, crop `(19, 0)` to `1182x2263`, and save as a template in `docs/screens/device/`. the script fits each raw screenshot into that frame.

## one-off images

```sh
python3 tools/screenshot_assets.py make screenshot.png docs/screens/device/custom.png \
  --template docs/screens/device/home.png \
  --rounded-output docs/screens/custom.png \
  --web-output docs/screens/web/custom.webp

python3 tools/screenshot_assets.py round screenshot.png docs/screens/custom-rounded.png \
  --size 756x1636 --radius 70
```

`make` also accepts a webpage url. url capture needs playwright and chromium; local images need pillow only.
