#!/usr/bin/env bash
set -euo pipefail
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
OUT_DIR="${1:-./reconstructed_assets}"
python3 "$SCRIPT_DIR/reassemble.py" --root "$SCRIPT_DIR" --out "$OUT_DIR"
