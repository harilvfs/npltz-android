#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")"

usage() {
    cat <<'EOF'
usage: ./zap-publish.sh [--overwrite] [zsp publish flags...]

  --overwrite  republish the current version and refresh app metadata/images
  --help, -h   show this help

other flags are passed through to zsp publish.
EOF
}

overwrite=0
publish_args=()
for arg in "$@"; do
    case "$arg" in
        --overwrite)
            overwrite=1
            ;;
        --help | -h)
            usage
            exit 0
            ;;
        *)
            publish_args+=("$arg")
            ;;
    esac
done

ZSP="$(command -v zsp || true)"
if [[ -z "$ZSP" && -x "$HOME/go/bin/zsp" ]]; then
    ZSP="$HOME/go/bin/zsp"
fi
if [[ -z "$ZSP" ]]; then
    echo "zsp not found. install it first." >&2
    exit 1
fi

if [[ -z "${SIGN_WITH:-}" && -f .env ]]; then
    set -a
    # shellcheck disable=SC1091
    . ./.env
    set +a
fi

if [[ -z "${SIGN_WITH:-}" ]]; then
    if [[ ! -t 0 ]]; then
        echo "SIGN_WITH is not set (nsec1... or bunker://...)." >&2
        exit 1
    fi
    read -rsp "SIGN_WITH (nsec1... or bunker://...): " SIGN_WITH
    echo
fi
if [[ -z "$SIGN_WITH" ]]; then
    echo "SIGN_WITH is empty." >&2
    exit 1
fi
export SIGN_WITH

if [[ -z "${GITHUB_TOKEN:-}" ]] && command -v gh >/dev/null 2>&1; then
    GITHUB_TOKEN="$(gh auth token 2>/dev/null || true)"
    if [[ -n "$GITHUB_TOKEN" ]]; then
        export GITHUB_TOKEN
    fi
fi

echo "==> syncing store screenshots"
./tools/sync-store-screenshots.sh

echo "==> checking release"
"$ZSP" check --no-color

echo "==> publishing"
publish_flags=(--skip-preview --no-color)
if ((overwrite)); then
    publish_flags+=(--overwrite-release --overwrite-app-event)
fi
if ((${#publish_args[@]})); then
    "$ZSP" publish "${publish_flags[@]}" "${publish_args[@]}"
else
    "$ZSP" publish "${publish_flags[@]}"
fi
