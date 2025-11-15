#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

for cmd in mvn npm; do
  if ! command -v "$cmd" >/dev/null 2>&1; then
    echo "Fehler: '$cmd' wurde nicht gefunden. Bitte installiere $cmd und versuche es erneut." >&2
    exit 1
  fi
done

BACKEND_PID=""
FRONTEND_PID=""

cleanup() {
  trap - INT TERM EXIT
  if [[ -n "$FRONTEND_PID" ]] && kill -0 "$FRONTEND_PID" 2>/dev/null; then
    echo "\nStoppe Frontend (PID $FRONTEND_PID)..."
    kill "$FRONTEND_PID" 2>/dev/null || true
  fi
  if [[ -n "$BACKEND_PID" ]] && kill -0 "$BACKEND_PID" 2>/dev/null; then
    echo "Stoppe Backend (PID $BACKEND_PID)..."
    kill "$BACKEND_PID" 2>/dev/null || true
  fi
  wait || true
}

trap cleanup INT TERM EXIT

echo "Starte Backend (Spring Boot)..."
(
  cd "$ROOT_DIR/backend"
  mvn spring-boot:run
) &
BACKEND_PID=$!

echo "Stelle sicher, dass Frontend-Abhängigkeiten installiert sind..."
(
  cd "$ROOT_DIR/frontend"
  if [[ ! -d node_modules ]]; then
    npm install --prefer-offline
  else
    npm install --prefer-offline >/dev/null 2>&1 || npm install
  fi
)

echo "Starte Frontend (Angular Dev-Server)..."
(
  cd "$ROOT_DIR/frontend"
  npm start
) &
FRONTEND_PID=$!

cat <<INFO

Backend läuft auf http://localhost:8080
Frontend läuft auf http://localhost:4200

Drücke Strg+C, um beide Prozesse zu beenden.
INFO

wait "$BACKEND_PID"
wait "$FRONTEND_PID"
