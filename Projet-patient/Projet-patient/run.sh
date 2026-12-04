#!/usr/bin/env bash
set -e

APP_DIR="$(cd "$(dirname "$0")" && pwd)"
export JAVA_HOME="/usr/lib/jvm/java-17-openjdk-amd64"
export PATH="$JAVA_HOME/bin:$PATH"

cd "$APP_DIR"

printf 'Patient - demarrage Spring Boot\n'
printf 'Java: %s\n' "$(java -version 2>&1 | head -n 1)"

if ! mariadb-admin ping --silent 2>/dev/null; then
    printf 'Attention: MariaDB n est pas accessible sur localhost.\n'
fi

exec ./mvnw spring-boot:run
