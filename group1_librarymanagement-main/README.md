# Bibliotheksverwaltung – Installationsanleitung

Diese Anleitung beschreibt, wie du das Projekt lokal startest. Das Repository besteht aus einem Spring-Boot-Backend (`backend`) und einer Angular-Anwendung (`frontend`).

## Voraussetzungen
- Java 21 und Maven
- Node.js 20+ und npm 10+
- Bash (für das optionale Startskript)

## Schnellstart (Backend + Frontend gemeinsam)
Das Skript `scripts/dev.sh` startet sowohl das Backend als auch den Angular-Dev-Server inklusive Proxy auf `/api`.

```bash
# Aus dem Projektwurzelverzeichnis
chmod +x scripts/dev.sh
./scripts/dev.sh
```

- Backend erreichbar unter http://localhost:8080
- Frontend erreichbar unter http://localhost:4200
- Beende beide Prozesse mit `Strg+C`.

## Backend (Spring Boot)
1. In das Backend-Verzeichnis wechseln:
   ```bash
   cd backend
   ```
2. Anwendung starten:
   ```bash
   mvn spring-boot:run
   ```
   Das Backend läuft auf Port `8080` und nutzt eine H2-In-Memory-Datenbank.

Optionaler Build als WAR/JAR:
```bash
mvn clean package
```
Das resultierende Artefakt findest du unter `backend/target/`.

## Frontend (Angular)
1. In das Frontend-Verzeichnis wechseln:
   ```bash
   cd frontend
   ```
2. Abhängigkeiten installieren:
   ```bash
   npm install
   ```
3. Dev-Server starten:
   ```bash
   npm start
   ```
   Der Dev-Server läuft unter http://localhost:4200 und proxyt REST-Aufrufe an `http://localhost:8080/api`.

Build für die Auslieferung:
```bash
npm run build
```
Das gebaute Frontend liegt unter `frontend/dist/`.
