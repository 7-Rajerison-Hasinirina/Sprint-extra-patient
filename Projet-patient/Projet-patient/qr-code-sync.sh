#!/usr/bin/env bash
set -euo pipefail

# Répertoire source des QR codes générés
APP_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SOURCE_DIR="${PATIENT_QR_SOURCE:-${PATIENT_CDN_ROOT:-$APP_DIR/generated-cdn/patient}}"
# Répertoire de destination dans le CDN
DESTINATION_DIR="${PATIENT_CDN_PUBLISH_ROOT:-/usr/local/cdn/patient}"

mkdir -p "$DESTINATION_DIR"
rsync --archive --delete --human-readable --itemize-changes "$SOURCE_DIR/" "$DESTINATION_DIR/"
printf 'Synchronisation terminée : %s -> %s\n' "$SOURCE_DIR" "$DESTINATION_DIR"
