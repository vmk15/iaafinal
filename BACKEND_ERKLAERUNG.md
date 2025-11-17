# Technische Erläuterung Backend

## Einordnung
Das Backend bildet eine monolithische Spring-Boot-Anwendung (Java 21) mit Maven-Build, die unter `de.nordakademie.iaa.library` in klar voneinander getrennte Domänenpakete gegliedert ist. Ziel ist eine nachvollziehbare Architektur, die Studierenden vollständige CRUD-Funktionalitäten, Ausleihprozesse und Mahnwesen liefert und sich gleichzeitig leicht testen und erweitern lässt.

## A. Architekturentscheidungen
### Warum Spring Boot?
* Die Starter in `backend/pom.xml` kombinieren Web, Validation und Data JPA, wodurch HTTP-Endpunkte, Bean Validation und Persistenz konsistent vorkonfiguriert sind. Damit entfallen manuelle Servlet- oder Transaktionskonfigurationen, was im Studienkontext die Produktivität erhöht.
* Der eingebaute Tomcat (provided) ermöglicht lokale Tests per `spring-boot:run`, während die WAR-Verpackung die spätere Bereitstellung auf Application Servern zulässt.

### Warum REST statt GraphQL o. ä.?
* Die Controller im Paket `web` (z. B. `BorrowerController`, `PublicationController`, `ReminderController`) folgen dem CRUD-Mapping auf `/api/...` und transportieren DTOs per JSON. Diese Requests lassen sich aus jedem Frontend oder Testtool ohne Schema-Verhandlung konsumieren.
* GraphQL oder gRPC würden zusätzliche Gateways und Schema-Definitionen erzwingen, ohne dass hier komplexe Aggregationen nötig wären. Die Aufgabenstellung verlangt vor allem stabile Formular-Workflows, die mit REST/JSON ausreichend bedient sind.

### Warum JPA/Hibernate statt MyBatis oder JDBC-only?
* Die Entities (`Publication`, `Borrowing`, `Reminder`, `Borrower`, `Tag`, `PublicationType`) beschreiben Relationen (Many-to-One, Many-to-Many) deklarativ per JPA-Annotationen. Dadurch entstehen weniger Boilerplate-SQLs als bei JDBC-only und Validierungslogik bleibt in den Domänenobjekten (z. B. `Publication.applyDraft`).
* Hibernate sorgt für Dirty-Checking und Kaskaden, sodass Methoden wie `BorrowingService.markReturned` ausschließlich mit Domainobjekten arbeiten müssen. MyBatis würde für jede Operation ein dediziertes Mapping und SQL benötigen, was den Umfang der Hausarbeit deutlich vergrößern würde.

### Warum eine Controller–Service–Repository-Struktur?
* Die Controller beschränken sich auf Transportlogik (DTO-Mapping, HTTP-Status). Alle Geschäftsregeln (Verfügbarkeitsprüfung, Mahnlogik, Sortierung) befinden sich in Services (`BorrowingService`, `ReminderService`, `BorrowerService`, `PublicationService`, `TagService`, `PublicationTypeService`).
* Repositories erweitern `JpaRepository` und kapseln Abfragen wie `BorrowerRepository.findByMatriculationNumberIgnoreCase` oder `BorrowingRepository.findAllActive`. Dadurch bleibt die Service-Schicht testbar und entkoppelt von konkreten Datenbank-Implementierungen.

### Warum diese Entitäten und Modellierung?
* `Publication` aggregiert Autorenlisten (Konverter `StringListAttributeConverter`), Bestand, Tags und Publikationstyp – eine Normalform, die `schema.sql` in separate Tabellen (z. B. `publication_tags`) überführt. Die Entität stellt Methoden wie `borrowCopy`, `returnCopy`, `removeLostCopy` bereit, damit Bestandspflege nicht direkt in Services manipuliert werden muss.
* `Borrowing` verbindet `Publication` und `Borrower`, ergänzt Fälligkeitslogik (`getDueDate`, `isOverdue`) und dokumentiert Rückgaben/Verluste. `ReminderCase` aggregiert Mahnstufen als Value-Objekt für den Web-Layer.
* Stammdaten (`Borrower`, `PublicationType`, `Tag`) besitzen separate Services und Validierungen, wodurch Inkonsistenzen in den Arbeitsprozessen vermieden werden.

## B. Entscheidungsbegründungen
### Service-Layer
* `BorrowingService` illustriert, wie fachliche Regeln gekapselt werden: Die Methode `create` orchestriert Repositories, prüft Bestand (`Publication.hasCopiesAvailable`) und erzeugt bei Bedarf Fehlermeldungen. Ein Alternativdesign ohne Service-Layer würde Controller aufblähen, Wiederverwendung (z. B. gleiche Prüfungen im Mahnwesen) erschweren und Transaktionen schwerer steuerbar machen.
* `ReminderService` bündelt Abstände, Maximalstufen und Verlustmarkierung. Gegenentwurf wäre ein Event-gesteuertes Mahnsystem; im Studienprojekt überwiegt jedoch die Lesbarkeit einer synchronen Service-Klasse.

### Repository-Layer
* Der Einsatz von Spring Data JPA reduziert die benötigten Klassen auf Interface-Definitionen und methodische Namenskonventionen. Individuelle DAO-Implementierungen oder MyBatis-Mapper wären aufwendiger und würden die Lernziele (Architektur statt SQL-Tuning) verfehlen.

### DTOs und Requests
* DTOs (`BorrowerDto`, `PublicationDto`, `ReminderCaseDto`) und Request-Records (`BorrowerRequest`, `PublicationRequest`, `BorrowingRequest`) vermeiden, dass Entitäten direkt serialisiert werden. Das schützt Lazy-Loading-Beziehungen, verhindert versehentliche Änderungen an Managed Entities und schafft klare Verträge fürs Frontend.
* Alternative – direkte Entity-Serialisierung – würde die API an JPA-Annotationen koppeln und sensible Felder wie `Borrower.matriculationNumber` unkontrolliert freigeben.

### Datenhaltung
* H2-In-Memory (`application.properties`) erlaubt reproduzierbare Demos ohne externe Infrastruktur. `schema.sql` definiert konsistente Tabellen, `data.sql` liefert einen realistischen Datenstand für automatische Tests. Eine produktive Installation würde auf PostgreSQL/MySQL wechseln, das Setup wäre für die Hausarbeit jedoch zu schwergewichtig.

## C. Technische Abwägungen
### Fehlerbehandlung
* `RestErrorHandler` mappt Validierungs- und NotFound-Exceptions (`PublicationValidationException`, `BorrowerNotFoundException` usw.) auf HTTP-Statuscodes und liefert konsistente JSON-Payloads. Damit bleiben Controller schlank und Frontend-Fehlertexte einheitlich. Globales Exception-Handling über einen Servlet-Filter wurde verworfen, weil Spring `@RestControllerAdvice` bereits konventionell genutzt wird.

### Validierung
* Bean Validation (z. B. `@Valid` auf `BorrowerRequest`) stellt sicher, dass Pflichtfelder im Transportobjekt vorhanden sind. Ergänzend erzwingen Services domänenspezifische Regeln wie eindeutige Matrikelnummern oder ISBN-Formate. Ausschließlich serverseitige Validierung wäre riskant; ausschließlich clientseitige Validierung wiederum unsicher. Die Kombination deckt beide Seiten ab.

### Transaktionen
* Alle Services sind mit `@Transactional` versehen. Leseoperationen markieren `readOnly = true`, um unnötige Flushs zu vermeiden, während Schreibmethoden Konsistenz zwischen Entität und Datenbank sicherstellen (z. B. Verringerung des Bestands beim Anlegen einer Ausleihe). Eine alternative manuelle Transaktionsverwaltung via `EntityManager` wäre fehleranfälliger.

### DTO-Einsatz
* Mapper-Methoden in den Controllern (z. B. `BorrowerController.toDto`, `PublicationController.toDto`) halten die Transformation lokal, sodass keine zusätzliche Abhängigkeit (MapStruct) nötig ist. Für komplexere Projekte könnte eine dedizierte Mapping-Schicht sinnvoll sein, hier reicht die explizite Umwandlung.

### Maven-Abhängigkeiten
* Der Aufbau beschränkt sich bewusst auf Spring-Starter, H2 und Test-Starter. Bibliotheken für Sicherheit, Messaging oder Batch-Verarbeitung wurden bewusst ausgelassen, um den Fokus auf REST und Persistenz zu legen und das Deployment (auch in Prüfungsumgebungen) leichtgewichtig zu halten.

## D. Grenzen und Verbesserungsmöglichkeiten
* **Sicherheit:** Es existiert keine Authentifizierung oder Rollenverwaltung. In produktiven Umgebungen wären Spring Security, Auditing und Verschlüsselung zwingend.
* **Skalierung:** Als monolithischer Dienst eignet sich die Anwendung für Lehrzwecke, nicht für hochskalierte Nutzung. Eine spätere Aufteilung in getrennte Services (z. B. Mahnwesen als eigener Prozess) wäre möglich, aber aktuell unverhältnismäßig.
* **Validierungsfeedback:** Fehlermeldungen sind sprachlich knapp gehalten. Ein i18n-fähiges Fehlerkonzept könnte die Nutzerfreundlichkeit erhöhen.
* **Persistenz:** H2-In-Memory verliert Daten beim Neustart. Für reale Installationen wäre eine relationale Produktionsdatenbank inkl. Migrationswerkzeug (Flyway/Liquibase) zu integrieren.
* **Tests:** Der Code ist strukturiert testbar, dennoch fehlen aktuell umfassende Unit- und Integrationstests pro Service. Eine Erweiterung um MockMvc- und Repository-Tests würde die Wartbarkeit steigern.
