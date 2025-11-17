# Technische Erläuterung Frontend

## Einordnung
Das Frontend ist eine Angular-18-Anwendung, die über die Angular-CLI erzeugt wurde und ausschließlich Standalone-Komponenten nutzt. Ziel ist ein fokussierter Katalog-Workflow: Publikationen lassen sich erfassen, anzeigen und bei Fehlern nachvollziehbar korrigieren. Die Architektur priorisiert Verständlichkeit vor Funktionsfülle.

## A. Architekturentscheidungen
### Warum Angular?
* Die Aufgabenstellung verlangt ein komponentenbasiertes UI mit Formularvalidierung und enger Integration eines REST-Backends. Angular bringt DI, Routing, Formulare und HTTP-Client ohne zusätzliche Bibliotheken mit.
* Durch TypeScript und strenge Template-Prüfungen lassen sich Fehler bereits beim Build auffangen, was Prüfenden Sicherheit über Codequalität gibt.

### Warum diese Komponentenstruktur?
* Es existiert eine zentrale Standalone-Komponente `AppComponent` (`app.component.ts`). Sie kapselt Formular, Ergebnisliste und Statusmeldungen. Eine zusätzliche Modul- oder Routenstruktur wäre für den Umfang überdimensioniert und würde die Einstiegshürde erhöhen.
* Styles (`app.component.css`) sind komponentenlokal gehalten, damit Layoutänderungen nachvollziehbar bleiben und keine globalen Seiteneffekte erzeugen.

### Warum Services für Backendkommunikation?
* Der `HttpClient` wird via Dependency Injection in `AppComponent` genutzt. Ein externer Service wäre bei nur zwei Endpunkten (GET/POST `/api/publications`) überflüssig; stattdessen erfolgt die Kapselung durch klar benannte Methoden `reloadCatalog` und `submit`.
* Die Proxy-Konfiguration (`proxy.conf.json`) entkoppelt API-Aufrufe von festen Basis-URLs, wodurch lokale Entwicklungs- und Deployment-Setups identisch bleiben.

### Warum Routing in dieser Form?
* Es gibt bewusst kein Routing. Die Anwendung besteht aus einer Seite, deshalb würde Angular Router nur zusätzliche Bundles erzeugen. Sollte später eine Ausleihe- oder Mahnansicht hinzukommen, lässt sich das Routing schrittweise ergänzen, ohne die jetzige Struktur zu ändern.

### Warum Reactive Forms?
* `AppComponent` verwendet `FormBuilder.nonNullable.group` und Validators (`Validators.required`, `Validators.minLength`, `Validators.min`). Reactive Forms erleichtern die zentrale Validierung und das Auslesen eines transportfertigen Payloads (`form.getRawValue()`), wohingegen Template Forms Validierungsregeln über das HTML verteilen würden.

### Warum dieses UI-Design?
* Das Template (`app.component.html`) kombiniert zwei Cards (Formular, Katalog) und Statusanzeigen (`loading`, `errorMessage`, `lastCreatedTitle`). Die CSS-Datei nutzt dezente Farben und Komponenten-internes Styling für gute Lesbarkeit. Für eine Prüfungsleistung zählt vor allem Konsistenz statt Corporate Design, daher wurde auf zusätzliche UI-Frameworks verzichtet.

## B. Begründung von Patterns
### Observables
* HTTP-Aufrufe liefern Observables. `reloadCatalog` und `submit` speichern die `Subscription`, um sie in `ngOnDestroy` aufzulösen. `finalize` schaltet den Ladeindikator unabhängig vom Erfolg aus. Promises wurden verworfen, weil Observables Abbruch und Zusammensetzung (z. B. spätere Erweiterungen mit `switchMap`) eleganter unterstützen.

### Dependency Injection
* Angulars DI injiziert `HttpClient` und `FormBuilder`. Das fördert Testbarkeit: Für Unit-Tests könnten Mocks bereitgestellt werden, ohne den Komponenten-Konstruktor anzupassen. Ein Service-Locator-Muster wäre untypisch und schwerer zu prüfen.

### Module
* Statt klassischer `AppModule`-Struktur nutzt das Projekt `bootstrapApplication` in `main.ts` und `appConfig` für Provider (Zone-Coalescing, `provideHttpClient(withFetch())`). Das reduziert Boilerplate und folgt den Best Practices von Angular 18.

### Guards, Pipes, Direktiven
* Eigene Guards oder Direktiven werden nicht benötigt, da nur eine Seite existiert. Für Transformationen reichen eingebaute Pipes (`ngFor`, `ngIf`). Eine Einführung zusätzlicher Bausteine ohne klaren Nutzen würde die Prüfungskriterien (geringe Komplexität, hohe Lesbarkeit) verletzen.

## C. Entscheidungen gegen Alternativen
### Warum nicht React oder Vue?
* Beide Frameworks benötigen zusätzliche Bibliotheken für Formularvalidierung und HTTP-Handling. Angular liefert dies „out of the box“, sodass das Team sich auf Geschäftslogik konzentrieren kann. Außerdem existieren im Kurs Materialen zu Angular, wodurch die Lernkurve planbarer ist.

### Warum keine andere Code-Struktur?
* Eine Feature-Ordnerstruktur oder ein globaler Zustand (z. B. NgRx) lohnt sich erst mit mehreren Seiten oder tiefen Komponentenbäumen. Hier würde das zu Overengineering führen.

### Warum Angular-CLI-Projektstruktur beibehalten?
* Die CLI generiert Build-Konfiguration, Tests (Karma/Jasmine) und TypeScript-Konfiguration. Anpassungen hätten Wartungsaufwand ohne Nutzen verursacht. Die Struktur erleichtert Dozierenden die Navigation, weil sie vertraut ist.

## D. Technische Details & Trade-offs
### State-Management
* Zustände (`publications`, `loading`, `errorMessage`, `lastCreatedTitle`) leben in der Komponente. Das reicht, da keine parallelen Ansichten synchronisiert werden müssen. Eine Store-Lösung würde zusätzliche Konzepte einführen und Tests komplexer machen.

### HTTP-Kommunikation
* Alle Requests laufen zentral über `HttpClient` mit einem Proxy auf `/api`. Fehler werden in `handleError` protokolliert und führen zu einer UI-Meldung. Eine zentralisierte Fehler-Interceptor-Kette wäre für zwei Endpunkte unverhältnismäßig, bleibt aber als Erweiterung denkbar.

### Fehlerbehandlung
* Clientseitig deaktiviert das Formular bei ungültigen Eingaben den Speichern-Button und zeigt kontextbezogene Hinweise an (`hasError`). Serverseitig gemeldete Fehler setzen `errorMessage`. Diese Aufteilung entspricht der Backend-Validierungsstrategie und vermeidet doppelte Logik.

### Performance
* Die Komponente sortiert den Katalog nach jedem GET/POST lokal (`localeCompare`). Das ist bei den erwarteten Datenmengen effizienter als zusätzliche API-Parameter einzuführen. Sollte der Datenbestand wachsen, kann die Sortierung serverseitig erweitert werden, ohne die API zu brechen.

## E. Grenzen & Weiterentwicklungen
* **Funktionsumfang:** Es gibt nur eine Ansicht für Publikationen. Für ein vollständiges Produkt wären weitere Features (Ausleihen, Mahnungen, Stammdaten) mit Routing und Lazy Loading umzusetzen.
* **UX:** Die Darstellung ist responsiv, aber es fehlen Tabellenfunktionen wie Suche oder Pagination. UI-Bibliotheken (z. B. Angular Material) könnten später konsistente Komponenten liefern.
* **Internationalisierung:** Texte sind fest in Deutsch hinterlegt. Angular i18n oder Transloco würden Mehrsprachigkeit ermöglichen.
* **Tests:** Obwohl Karma/Jasmine konfiguriert sind, fehlen konkrete Komponententests. Unit-Tests für Formularlogik und HTTP-Aufrufe wären der nächste Schritt, um Regressionssicherheit herzustellen.
