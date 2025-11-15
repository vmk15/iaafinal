# Team-Worklog

### Wochenübersicht
| Woche | Tag | Verantwortlich  | Aufwand |
|-------|-----|-----------------|---------|
| 1     |     | Viktoria        |         |
|       |     | Philip          |         |
|       |     | Georgina        |         |
|       |     | Levin           |         |
| 2     |     | Viktoria        |         |
|       |     | Philip          |         |
|       |     | Georgina        |         |
|       |     | Levin           |         |
| 3     |     | Viktoria        |         |
|       |     | Philip          |         |
|       |     | Georgina        |         |
|       |     | Levin           |         |
| 4     |     | Viktoria        |         |
|       |     | Philip          |         |
|       |     | Georgina        |         |
|       |     | Levin           |         |

### Review-Matrix
| Aktive Person | Reviewer 1 | Reviewer 2 |
|---------------|------------|------------|
| Viktoria      | Philip     | Levin      |
| Philip        | Georgina   | Viktoria   |
| Georgina      | Levin      | Philip     |
| Levin         | Viktoria   | Georgina   |

## grober Wochenplan

### Woche 1 – Festlegung Prüfungsaufgabe & RepoRevisit
- Gemeinsame Besprechung und Festlegung der Prüfungsaufgabe.
- Eigenständige Einarbeitung in die Aufgabenstellung und Bewertung der Anforderungen.
- Analysierung der Vorlesungs- bzw Referenzmodule:
  - **(Philip)**: Spring-hibernate, spring-roomamanagement
  - **(Viktoria)**: angular-rep, angular-roomanagement
  - **(Levin)**: spring-roommanagement, legacy-roomamangement
  - **(Georgina)**: java-serialisation, angular-roomanagement
- Aufstellung der Analysen und Referenzen.

### Woche 2 – Projekt aufsetzen & Verantwortlichkeiten
- Verzeichnisstruktur säubern, README mit Projektplan ergänzen (evtl `.editorconfig`).
- Struktur-Review, offene Punkte für Backend.
- Spring Boot Grundprojekt erzeugen (`mvn -q -DskipTests package`), Healthcheck-Endpoint.
- Angular Projekt lauffähig, Proxy auf Backend, Basiskomponenten pushen.
- `scripts/dev.sh` & `scripts/verify.sh` schreiben, CI-Konfiguration prüfen.
- Gemeinsames Retro-Meeting, Update offenen Punkte.

### Woche 3 – Publications Feature fertigstellen
- Entity/DTO/Service + Tests implementieren, API-Doku ergänzen.
- Frontend Liste & Formulare, UI-Validierung, Verbindung zu Backend.
- Validierungsregeln, Änderungsprotokoll, Screenshots aktualisieren.
- H2-Testdaten, Smoke-Tests, CI-Status melden.
- Gruppen-QA-Session, Woche 3 vorbereiten.

### Woche 4 – Loans, finale Doku & Release
- UI für Ausleihe/Rückgabe, E2E-Testskript skizzieren.
- Loan-Service & Controller fertigstellen.
- Abschlussdokumente (`docs/INSTALL.md` etc)
- Release-Branch erzeugen, Tag setzen, Abgabe-Checkliste durchgehen.
- **(Reserve):** Buffer für Bugfixes, nur Hotfix-Branches.

## Laufende ToDos
- [ ] Review-Response-Zeit < 12h einhalten.
- [ ] Angular Tests für Loan-Workflow ergänzen.
- [ ] Backup-Plan, falls jemand krank wird (Buddy-System pro Feature).

## Lessons Learned???
