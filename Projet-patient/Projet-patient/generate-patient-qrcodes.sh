#!/usr/bin/env bash
set -e

APP_DIR="$(cd "$(dirname "$0")" && pwd)"
export JAVA_HOME="/usr/lib/jvm/java-17-openjdk-amd64"
export PATH="$JAVA_HOME/bin:$PATH"

cd "$APP_DIR"

API_URL="${PATIENT_API_URL:-http://localhost:8080/api/patients}"
PATIENT_URL="${PATIENT_URL:-http://localhost/patient/fiche-patient.php}"
OUTPUT_ROOT="${PATIENT_CDN_ROOT:-$APP_DIR/generated-cdn/patient}"

exec ./mvnw -q compile exec:java \
    -Dexec.args="$API_URL $PATIENT_URL $OUTPUT_ROOT"
