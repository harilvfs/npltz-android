#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")/.."

SRC="docs/screens/raw"
DST="fastlane/metadata/android/en-US/images/phoneScreenshots"

copy() {
    local src="$SRC/$1"
    local dst="$DST/$2"
    [[ -f "$src" ]] || { echo "missing $src" >&2; exit 1; }
    cp "$src" "$dst"
    echo "$dst"
}

copy home.png 01-month.png
copy year.png 02-year.png
copy day.png 03-day-details.png
copy events.png 04-events.png
copy widgets.png 05-widgets.png
copy notifications.png 06-notification.png
