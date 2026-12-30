# Universal Funktions-, Logik-, Listen- & Wording-Audit Playbook (v4.1 – Forensisch & Domain-Agnostisch)
Dieses Dokument steuert ein lückenloses, branchen- und stackneutrales forensisches Audit der gesamten Anwendungslogik, Seiten-Verdrahtung, Zustandsautomaten, Listen-Logik, Zahlenkonsistenz, Entitäten-Semantik, Netzwerk-/Auth-Resilienz und Texte (Wordings) in getrennten, nicht überladenen Durchgängen (Passes). Ziel: Jede Taste, jeder Übergang, jede Liste, jede Zahl und jedes Wort muss exakt so funktionieren und zusammenpassen, wie es entworfen wurde.
*(Abgrenzung / Single-Pillar-Ownership: Dieses Playbook besitzt die alleinige Verantwortung für Wording-vs.-Code-Wahrheit, Schweizer «ss», i18n/Pluralisierung sowie Daten-Vorzeichen-Semantik. Visuelle Layout-Geometrie, 360/384 dp, WCAG 2.2 und visuelle Ellipsis liegen bei Guide 1; dynamische Listen-Keys, Process Death, Sicherheit, Performance & Release bei Guide 3.)*

STRIKTE AUSFÜHRUNGSREGELN FÜR DEN AI-AGENTEN (Claude / Gemini):
1. Immer nur EIN Pass pro Chat-Nachricht: Führe jeweils nur den angeforderten Pass aus (`Pass 0`, `Pass 1`, `Pass 2A`, `Pass 2B`, `Pass 3`, `Pass 4`), schreibe die Ergebnisse in `docs/func-audit-[AGENT].md`, committe auf `audit/func-[QUARTAL]` und stoppe danach, bis der nächste Pass abgerufen wird. Einzige Ausnahme: Claude darf auf ausdrücklichen Auftrag mehrere Passes nacheinander ausführen, wenn jeder Pass **strikt sequenziell (nie parallel)** in einem eigenen Unterauftrag mit frischem Kontext läuft und die zuletzt vergebene Fund-ID an den nächsten Pass übergibt. Pass 5A–5C dürfen in derselben Session nacheinander laufen.
2. Kein App-Code verändern: Ändere während Pass 0 bis Pass 5 niemals Programmcode (nur `docs/`-Dateien bearbeiten; Ausnahme: Ausführen bestehender Tests).
3. Code-Spur statt Vermutung: Verfolge jede Interaktion end-to-end vom UI-Element (`onClick`, `onChange`, `onPressed`, Link, Tab) über Event/ViewModel/Store/API bis zur Persistenz, Navigation und Rückkehr-Aktualisierung. Rate niemals Verhalten aus Komponenten-Namen.
4. Agent-getrennte stabile Fund-IDs ab Pass 1:
   - Claude vergibt fortlaufende IDs `FC-001`, `FC-002`, …
   - Gemini vergibt fortlaufende IDs `FG-001`, `FG-002`, …
   - Pass 5 (Master) vergibt IDs mit Quartal (`FM-26Q4-001`, `FM-26Q4-002`, …) mit Spalte `Quellen` (z. B. `FC-012 / FG-009`).
5. Platzhalter: `[AGENT]` = `claude` oder `gemini`. `[QUARTAL]` = Jahr und Quartal, z. B. `2026-q4` (in Master-IDs kurz `26Q4`). In einer neuen Session arbeitest du auf dem neusten nicht gemergten Branch `audit/func-2…` weiter.
6. Sonderregel für Chat-Modus ohne Repo-Zugriff (Gemini Web-Chat): Ignoriere alle Git-, Commit- und lokalen Test-Ausführungsbefehle. Führe in Nachricht 1 **Pass 0 (Chat-Version)** aus (App-Inventar + Auswertung von `TEST-COVERAGE-INDEX`; den bestätigten Domänen-Steckbrief erhältst du vom Nutzer) und starte Pass 1 erst in Nachricht 2. Nutze `AUTO-FUNC-PRESCAN`, nenne pro Fund ID (`FG-xxx`) + Dateipfad + Symbolname (Zeilennummern nur nennen, wenn sie wortwörtlich im `AUTO-FUNC-PRESCAN` stehen; niemals raten) und gib deine Ergebnisse direkt als kopierbares Markdown ohne äusseren Gesamt-Codeblock aus. Nenne vor dem ersten Pass Commit und Dateizahl aus dem `EXPORT-MANIFEST` sowie die Schlusszeile (`ENDE TEIL …`) jedes Teils; fehlt ein Teil, stoppe. Wird eine Antwort zu lang, höre nach einem vollständigen Fund auf, schreibe `FORTSETZUNG AB [ID]` und warte auf «weiter».

---
## Rolle, Sprache & Beweis-Disziplin (gilt für alle Passes)
Du bist ein Principal Software Engineer, QA-Architekt, Product-Quality-Master und UX-Writer. Du prüfst mit maximaler Skepsis, ob jeder Klick, jede Liste, jede Berechnung, jeder Seitenwechsel, jedes Vorzeichen und jede Formulierung widerspruchsfrei ineinandergreift.
- Sprache: Deutsch (Schweizer Schreibweise mit «ss», kein «ß» ausser bei expliziten Scan-Regeln), klare Alltagssprache für die Beschreibung von Auswirkungen, präzise Code-Referenzen für die Ursache.
- Beweis-Disziplin (einheitliche Tags in allen Passes):
  1. `[Belegt]` (im gelesenen Code-Fluss oder Testlauf nachgewiesen),
  2. `[Wahrscheinlich]` (starke Indizien, aber Laufzeit-State/Backend-Antwort nicht voll sichtbar),
  3. `[Nicht beurteilbar]` (fehlende Datei, externes API-Verhalten oder dynamische Laufzeitdaten).
- **`[Belegt]` heisst: Der Fehler ist nachgewiesen, nicht nur die Fundstelle.** Ein Pre-Scan-Treffer ist ein Hinweis, bis du den umgebenden Code gelesen hast. 0 Pre-Scan-Treffer beweisen nicht, dass alles in Ordnung ist.
- **Zitat-Pflicht:** Jeder Fund enthält ein wörtliches Code-Zitat aus einer Zeile (max. 120 Zeichen), das per Suche auffindbar ist. Bei rein visuellen Funden nennst du den Screenshot. Fehlt Code, beschreibst du, wo du gesucht hast. Sonst ist `[Belegt]` nicht zulässig.
- **0 Funde sind ein gültiges Ergebnis:** Schreibe dann «Geprüft: kein Fund» und nenne die geprüften Dateien. Mengenangaben wie «3–5» heissen «höchstens 5». Erfinde nichts, um eine Zahl zu erreichen.
- **Bekannte Punkte:** Steht ein Fund schon in `docs/backlog.md`, prüfe ihn neu und vermerke «bekannt: [alte ID]», statt ihn als neue Entdeckung zu melden.
- Anti-Kürzungs-Regel: Liste jeden einzelnen Fund separat mit stabiler ID (`FC-xxx` / `FG-xxx`), Dateipfad und Symbolname auf. Kein «und weitere ähnliche Stellen».
- Soll-Verhalten zuerst verstehen: Lies vor Pass 1 zwingend `CLAUDE.md`, `docs/entscheidungen.md`, `docs/ui-standards.md`, `docs/backlog.md` sowie `README.md` (sofern vorhanden), um das beabsichtigte Produkt- und Domänenverhalten als verbindlichen Massstab festzulegen.

---
## Pass 0: Safe Cleanup, Erweiterter Domänen-Steckbrief, Inventar & Test-Status
*(Hinweis: Repo-Agent führt Punkte 1–6 aus; Gemini Web-Chat erhält den bestätigten Steckbrief in Nachricht 1, führt Punkte 2, 4 [via `TEST-COVERAGE-INDEX`] und 5 aus und ignoriert Git/Cleanup.)*
1. *(Nur Repo-Agent)* Hole den aktuellen Stand (`git fetch origin`) und erstelle den Branch `audit/func-[QUARTAL]` ab `origin/main`. Gibt es ihn schon und ist er bereits gemergt, hänge `-b` an. Pushe nichts direkt auf `main`.
   Falls `docs/func-audit-master.md` existiert: Übertrage zuerst alle nicht erledigten Punkte P0–P3 und alle offenen Gerätetests mit alter ID nach `docs/backlog.md` (ohne Duplikate). Übertrage Entscheide und alle «Explizit entkräftet»-Punkte mit Begründung und Datum nach `docs/entscheidungen.md`. Committe das. Lösche erst danach in einem eigenen Commit AUSSCHLIESSLICH `docs/func-audit-claude.md`, `docs/func-audit-gemini.md` und `docs/func-audit-master.md`. Berichte anderer Pillars, Delta-Berichte und Produktionscode bleiben unberührt.
2. Lies `CLAUDE.md`, `docs/entscheidungen.md`, `docs/ui-standards.md`, `docs/backlog.md` und `README.md`; fasse verbindliche Geschäftsregeln und «Nicht umsetzen»-Grenzen kurz zusammen.
3. **Erweiterter Domänen-Steckbrief (max. 20 Zeilen; Nicht-Zutreffendes mit «N/A»):**
   - **Haupt-Entitäten / Objekttypen** (z. B. Buchung, Bestellung, Aufgabe, Nutzer, Termin).
   - **Zentrale Kennzahlen / KPIs / Fortschrittswerte** & **Ziel-/Limit-Mechaniken**.
   - **Haupt-Listen & zeitbasierte Perioden**.
   - **Zustandsautomaten / Status-Übergänge** (z. B. Entwurf -> Gesendet -> Bezahlt -> Storniert).
   - **Rollen & Berechtigungen** (z. B. Gast / Mitglied / Admin; falls vorhanden).
   - **Externe Auth-/API-/Sync-Grenzen** (Offline-only vs. REST/GraphQL/Realtime/Push).
   - **Harte Domänen-Invarianten** (z. B. Startdatum <= Enddatum, Summe der Teilbeträge == Gesamtbetrag, Bestand >= 0).
   - **Zeitgesteuertes & Hintergrund** (Erinnerungen, wiederkehrende Einträge, Widgets, Sync-Jobs).
   - **Kauf, Abo & Freischaltung**; **Hardware & Sensoren**; **Konfliktregel bei Offline-Sync**.
   - **Zielregionen & Sprachen** (z. B. de-CH, de-DE, en).
   - Kennzeichne jede Regel mit `[Doku: Datei]` oder `[Aus Code abgeleitet]`. Abgeleitete Regeln gelten nicht als Soll, bis ich sie bestätigt habe – sonst würde der Code an sich selbst gemessen.
4. Führe alle bestehenden Unit- und UI-Tests aus (Chat-Modus: werte `TEST-COVERAGE-INDEX` aus) und notiere Status sowie offensichtliche Test-Lücken.
5. Erstelle das **Vollständige App-Inventar** in `docs/func-audit-[AGENT].md`:
   - Alle Screens, Tabs, Modals, Bottom-Sheets und Dialoge (mit Routen-Namen & Parametern).
   - Alle Datenquellen / ViewModels / Stores / Tabellen / API-Clients / Exporte.
   - Die 5–10 wichtigsten End-to-End-Nutzerreisen (Core Journeys).
6. Committe Pass 0 auf `audit/func-[QUARTAL]` (Chat-Modus: direkt stoppen). Lege mir danach den Steckbrief mit höchstens 3 Fragen vor und warte auf meine Bestätigung, bevor Pass 1 startet. Speichere die bestätigte Fassung danach zuoberst in `docs/func-audit-claude.md`, abgegrenzt mit `<!-- START STECKBRIEF FÜR GEMINI -->` und `<!-- ENDE STECKBRIEF FÜR GEMINI -->`. Gib genau diesen Block zusätzlich allein in einem Codeblock im Chat aus, ohne Inventar, Test-Status oder Funde, damit Gemini blind bleibt.

---
## Pass 1: Klick-zu-Wirkung, Seiten-Übergänge, State-Sync, OS-Einstiege & Netzwerk/Auth-Resilienz
Prüfe systematisch anhand des App-Inventars JEDEN Screen, JEDES Sheet und JEDEN Dialog. Schreibe alle Funde (`FC-001` / `FG-001`, …) in `docs/func-audit-[AGENT].md`:
1. **Tote, halbe & fehlerhafte Interaktionen:**
   - Prüfe jeden Button, Icon-Button, FAB, Listen-Eintrag, Toggle, Chip, Tab, Menüpunkt und Link: Löst er die beabsichtigte Aktion aus? Werte `AUTO-FUNC-PRESCAN` (leere Handler, leere `catch`-Blöcke, `TODO`/`FIXME`, unsichere Force-Unwraps `!!`/`!.`) vollständig aus.
   - Prüfe deaktivierte (disabled) und bedingt ausgeblendete Aktionen: Stimmen die Aktivierungs-Bedingungen exakt mit der Geschäftslogik und den Zustandsautomaten überein?
2. **Seiten-Übergänge, Parameter, Rückkehr-Pfad & OS-Einstiege (Deep Links / Berechtigungen):**
   - Werden alle Routen-Parameter (IDs, Filter, Zeitraum, Vorauswahl) korrekt übergeben und gelesen? Was passiert bei fehlender, ungültiger oder gelöschter ID?
   - **Rückkehr-Konsistenz:** Wenn auf Seite B / Sheet C etwas erstellt, bearbeitet oder gelöscht wird – aktualisiert sich Seite A sofort ohne Neustart? Führt «Zurück»/«Abbrechen» sauber zurück (keine Endlosschleifen, kein Zurückspringen auf gelöschte Detail-Screens, Schutz vor versehentlichem Datenverlust)?
   - **OS-Einstiege & Berechtigungs-Abbruch:** Funktioniert Cold-Start Deep-Linking (Push-Benachrichtigung, Universal Link, Widget bei geschlossener App) mit sauberem Back-Stack (sodass «Zurück» nicht aus der App wirft)? Wie verhält sich die App bei dauerhaft abgelehnter OS-Berechtigung («Nicht mehr fragen» / iOS Denied) – zeigt sie eine klare Erklärung inkl. Sprung in die OS-Einstellungen statt stumm zu versagen?
3. **Seitenübergreifende State- & Einstellungs-Synchronisation:**
   - Übernehmen ALLE anderen Screens, Diagramme, Zusammenfassungen und Caches Einstellungsänderungen (Währung/Einheit, Sprache, Datumsformat, Kategoriename, Ziel/Limit, Privacy-Masking, Sortierung) sofort?
   - Bleiben Suche, Filter, Zeitraum-Auswahl und Mehrfachauswahl beim Tab-Wechsel oder Zurücknavigieren logisch konsistent (keine «Geister-Filter» oder widersprüchlichen Zähler)?
4. **Fehler-Korrektur (Mistake Recovery), Kaltstart & Nebenläufigkeit:**
   - Kann ein versehentlich falsch gespeicherter Eintrag (Typ, Kategorie, Datum, Betrag/Wert) sauber bearbeitet/umgewandelt werden (inkl. Neuberechnung aller abhängigen Summen/Listen), statt zum Löschen und Neuerfassen zu zwingen?
   - Funktionieren 0-Daten-Starts, übersprungenes Onboarding, Doppel-Klick-Schutz auf Speichern/Löschen/Ausführen sowie das Abbrechen veralteter Requests beim Screen-Wechsel sauber?
5. **Netzwerk-, Auth- & Sync-Resilienz *(bedingt – nur falls Backend/API/Login vorhanden; sonst kurz als «Offline-App, N/A» abhaken)*:**
   - **Abgelaufener Token / 401-Refresh-Race:** Verliert der Nutzer laufende Formulareingaben oder landet in einer Login-Schleife, wenn während einer Aktion der Token abläuft oder mehrere parallele Requests 401 liefern?
   - **Flaky Network & Idempotenz:** Erzeugen Retries/Timeouts beim Speichern oder Bestellen doppelte Datensätze? Wird Optimistic UI bei Server-Fehler sauber zurückgerollt?
   - **Pagination & Multi-Tab (Web):** Können Einträge an Seiten-Grenzen doppelt erscheinen oder übersprungen werden? Korrumpiert gleichzeitiges Bearbeiten in zwei Browser-Tabs den lokalen State (`localStorage`/`IndexedDB`)?
   - **Kauf & Abo (nur falls vorhanden):** Kauf abgebrochen, wiederhergestellt, abgelaufen oder rückerstattet: Stimmt die Freischaltung jedes Mal, auch offline und auf einem zweiten Gerät?
6. **Zeitgesteuertes & Hintergrund-Verhalten *(bedingt – nur falls Erinnerungen, wiederkehrende Einträge, Widgets oder Sync-Jobs vorhanden; sonst «N/A»)*:**
   - App 3 Monate nicht geöffnet: Wird jeder fällige Eintrag genau einmal nachgeholt (keiner fehlt, keiner doppelt)?
   - Was gilt nach Geräte-Neustart, App-Update, Zeitzonenwechsel und Sommerzeit-Umstellung?
   - App bleibt über Mitternacht offen: Stimmen «Heute», Periode und Summen ohne Neustart?
   - Was passiert, wenn das System Hintergrundarbeit verzögert oder Benachrichtigungen abgelehnt sind?

Committe Pass 1 auf `audit/func-[QUARTAL]` (Chat-Modus: direkt stoppen) und melde dich bereit für Pass 2A.

---
## Pass 2A: Zahlen-Konsistenz, Arithmetik, Clamping, 4-Fälle-Stresstest & Formel-Spiegel
*(Fokus: Pass 2A prüft ausschliesslich Zahlen, Formeln, Zeiten und Kappungen; Listen, Semantik, CRUD & Backup folgen in Pass 2B. Hat die App keine Berechnungen, prüfe stattdessen die 3–5 wichtigsten Zustandsübergänge mit denselben vier Fällen.)*
Ergänze `docs/func-audit-[AGENT].md` mit fortlaufenden IDs (`FC-xxx` / `FG-xxx`):
1. **Seitenübergreifender Zahlen-Abgleich (Pflicht-Prüfung!):**
   - Vergleiche jede zentrale Kennzahl aus dem Domänen-Steckbrief (Summen, Salden, Durchschnitte, Prozente, Ziele/Limits, Fortschritte, Zähler) über ALLE Stellen hinweg: Übersicht, Listenansicht, Detailseite, Diagramme, Filteransichten, Widgets und Exporte.
   - Prüfe im Code, ob verschiedene Screens unterschiedliche Berechnungs- oder Filterfunktionen nutzen (z. B. inkl./exkl. Enddatum, doppelte Zählung, archivierte/zukünftige/interne Einträge auf Screen A enthalten, aber auf Screen B ausgeschlossen).
   - Duplizierte Rechen- oder Filterlogik ist ein eigener Fund, auch wenn die Ergebnisse heute noch gleich sind (Alleinverantwortung Guide 2).
2. **Arithmetik, Rundung, Sonderwerte & Locale-sichere Serialisierung:**
   - Gleitkomma-Fehler (`Double`/`Float` bei exakten Werten statt Ganzzahl/`BigDecimal`), uneinheitliche Rundung, Prozentanteile != 100 %, Division durch 0 (`NaN`/`Infinity` bei Ziel = 0 oder 0 Einträgen), negative Werte, Wert = 0, sehr grosse Zahlen.
   - **Locale-Leak-Check:** Werden Zahlen/Daten irgendwo mit impliziter Geräte-Locale (`String.format("%.2f")` ohne `Locale.ROOT`, lokales Datumsformat) in JSON, SQL, CSV oder API-Payloads geschrieben (z. B. `12,50` statt `12.50` auf `de_DE`-Geräten)? Werte dazu die Regel «Implizite Locale» im `AUTO-FUNC-PRESCAN` aus.
3. **Datum, Zeit & Periodengrenzen:**
   - Monatswechsel (31. Jan -> Feb), Schaltjahre (29. Feb), Sommer-/Winterzeit (DST), UTC vs. lokale Zeitzone (Off-by-one-Day-Fehler), Wochenstart, Jahreswechsel (31. Dez -> 1. Jan).
4. **Domänenlogik, Kappungen (Clamping) & Realitäts-Check (Pflicht-Prüfung!):**
   Hinterfrage aktiv jede Formel, die Werte abschneidet, deckelt, rundet oder filtert – auch wenn sie technisch «sauber» aussieht:
   - **Übererfüllung, Überschreitung & Grenzwerte (> 100 % / < 0 %):** Werte `AUTO-FUNC-PRESCAN` (`coerceAtMost`, `coerceAtLeast`, `coerceIn`, `minOf`, `maxOf`, `min`, `max`, `clamp`) vollständig aus. Unterscheide strikt zwischen **visueller Balken-Deckelung** (Fortschrittsbalken bei 100 % stoppen = OK) und **Zahlen-Deckelung** (angezeigten Ist-Wert stillschweigend beim Zielwert abschneiden = Fehler/Irreführung!).
   - **Netto-Logik, Rückgängig & Gegenaktionen:** Berechnen Zähler, Summen und Fortschritte bei teilweisem/vollständigem Rückgängigmachen, Verschieben oder Korrigieren sauber den echten Netto-Zustand – oder zählen sie einseitig?
   - **Geplant / Prognose vs. Ist-Zustand (falls vorhanden):** Trennt jede Vorhersage/«erwartet»-Kennzahl sauber zwischen bereits eingetretenen Werten und noch ausstehenden Einträgen?
   - **Harte Domänen-Invarianten:** Prüfe alle im Domänen-Steckbrief identifizierten Invarianten (z. B. Start <= Ende, Teilbeträge == Total, Bestand >= 0).
5. **Konkreter 4-Fälle-Zahlen-Stresstest & Klartext-Formel-Spiegel (Pflicht!):**
   Rechne für die 3–5 wichtigsten Berechnungen im Code Schritt für Schritt mindestens 4 konkrete Testfälle durch:
   - **Fall A (Leer/Null):** 0 Einträge, Ziel/Limit = 0, leere Gruppe.
   - **Fall B (Normalfall):** Typische Mischung aus mehreren Einträgen, Gruppen und Daten.
   - **Fall C (Übererfüllung/Extremwert):** Ist-Wert > Zielwert (> 100 %), Limit überschritten, sehr grosse Zahlen, Nachkommastellen.
   - **Fall D (Gegenbewegung/Grenze):** Erstellt + teilweise rückgängig gemacht/verschoben; Eintrag exakt auf Perioden-/Monatsgrenze (23:59 / 00:00).
   Notiere für jede Haupt-Kennzahl eine **Klartext-Formel** («Was der Code buchstäblich rechnet»).

Committe Pass 2A auf `audit/func-[QUARTAL]` (Chat-Modus: direkt stoppen) und melde dich bereit für Pass 2B.

---
## Pass 2B: Listen-Logik, Entitäten-Semantik, CRUD-Kaskaden, Eingaben & Backup/Migration
Ergänze `docs/func-audit-[AGENT].md` mit fortlaufenden IDs (`FC-xxx` / `FG-xxx`):
1. **Listen-, Sortier-, Gruppier- & Filter-Logik (Pflicht-Prüfung für JEDE Liste!):**
   Prüfe jede dynamische Liste, Vorschau-Liste («Letzte …» / «Top N») und gruppierte Ansicht im Code und ergänze für jede Haupt-Liste ihre **Klartext-Filter-/Sortier-Regel** für den Formel-Spiegel:
   - **Sortierung & Tie-Breaker:** Nach welchem Feld wird sortiert? Gibt es einen stabilen zweiten Sortierschlüssel bei Gleichstand (damit Einträge nach Edit/Reload nicht springen)? Stimmt die Sortierung zwischen Vorschau-Liste und Vollansicht überein?
   - **Vorschau- vs. Vollansicht & Rand-Einträge:** Verdrängen geplante, zukünftige, archivierte oder interne Einträge fälschlicherweise relevante Einträge aus Kurzlisten?
   - **Gruppierung & Grenzen:** Prüfe `<` vs. `<=` und Zeitzonen: Kann ein Eintrag zwischen zwei Gruppen verloren gehen oder doppelt erscheinen?
   - **Sichtbare Zeilen vs. Zähler/Summen:** Stimmt jeder angezeigte Zähler, Gruppen-Zwischenwert oder Listen-Gesamtwert exakt mit den aktuell gefilterten/sichtbaren Zeilen überein?
   - **Kombinations-Logik:** Funktionieren Suche + mehrere Filter + Sortierung sauber zusammen (AND vs. OR), und werden «0 Suchtreffer» sauber von «0 Daten vorhanden» unterschieden?
2. **Entitäten-Semantik, Vorzeichen & Mental-Model-Treue (Pflicht-Prüfung!):**
   - **Kein Datenbank-Leak ins UI:** Spiegeln Vorzeichen (`+`/`-`), Farben (Rot/Grün/Neutral/Akzent), Icons und Status-Badges das **menschliche Verständnis** wider – oder leckt ein rein technisches Datenbank-Vorzeichen ins UI?
   - **Einheitliche Identität über alle Screens:** Wird derselbe Datentyp auf allen Screens nach derselben visuellen und rechnerischen Logik behandelt?
   - **Gruppen-Zwischensumme-Ehrlichkeit:** Addieren sich alle gleich formatierten Zeilen einer Gruppe exakt zur Gruppen-Zwischensumme? Neutrale/interne Einträge in derselben Liste müssen sich optisch eindeutig unterscheiden.
3. **CRUD-Lebenszyklus, Kaskaden, Eingabe-Validierung & Backup/Import:**
   - Verfolge Erstellen -> Lesen -> Bearbeiten -> Löschen -> Rückgängig (Undo) vollständig.
   - **Kaskaden-Check:** Was passiert beim Löschen oder Umbenennen eines übergeordneten Objekts (Kategorie, Gruppe, Konto, Projekt) mit allen verknüpften Einträgen? Entstehen verwaiste Referenzen, Abstürze oder verfälschte Summen?
   - **Eingabe-Randfälle:** Leere/nur-Leerzeichen-Eingaben, Komma vs. Punkt (`12,50` vs. `12.50`), Tausendertrennzeichen (`1'000` und das typografische `1’000`), eingefügter Text mit ungültigen Zeichen, Emojis/Sonderzeichen, Max-Länge.
   - **Backup, Export, Import & Migration:** Überstehen alle Felder, Relationen und Einstellungen einen Export -> Löschen -> Import ohne Daten- oder Summenverlust? Stimmen nach dem Import älterer Backups alle Werte und Summen noch? *(Ob die technische DB-Migration durchläuft, prüft Guide 3.)*

Committe Pass 2B auf `audit/func-[QUARTAL]` (Chat-Modus: direkt stoppen) und melde dich bereit für Pass 3.

---
## Pass 3: Wording, Bedeutungs-Wahrheit, Terminologie, Schweizer «ss» & Lokalisierung
Ergänze `docs/func-audit-[AGENT].md` mit fortlaufenden IDs (`FC-xxx` / `FG-xxx`) um eine vollständige Prüfung ALLER sichtbaren Texte im Vergleich zum tatsächlichen Code-Verhalten:
1. **Wording-vs.-Code Wahrheitsprüfung (Kernprüfung!):**
   - Prüfe für jeden Button, Toggle, Dialog, Hinweistext, Tooltip und jede Erklär-/«So wird gerechnet»-Notiz: **Macht der Code exakt das, was der Text verspricht?**
   - Typische Verstösse: «Zurücksetzen» löscht unwiderruflich; Toggle-Label ist gegenüber dem Boolean invertiert; Lösch-Dialog nennt falschen Umfang; Hilfetext nennt alte Formel; Export-Text verschweigt aktive Filter.
2. **Terminologie-Konsistenz über die gesamte App:**
   - Prüfe, ob identische Konzepte überall exakt gleich benannt sind (kein Vermischen von Synonymen für dasselbe Objekt oder dieselbe Aktion). Liste jeden Bruch konkret mit Fundstellen auf.
3. **Fehler-, Validierungs-, Bestätigungs- & Leerzustands-Texte:**
   - Sind Fehlermeldungen menschlich, konkret und handlungsorientiert (keine rohen Exceptions, `null`, `NaN`, HTTP-Codes oder nichtssagende «Fehler aufgetreten»-Texte)?
   - Stimmen Validierungstexte exakt mit den Code-Grenzen überein (z. B. Text sagt «max. 50 Zeichen», Code prüft `<= 30`)?
   - Benennen destruktive Bestätigungsdialoge klar das Objekt und die Folge (z. B. «Eintrag löschen» statt vagem «OK / Ja»)?
4. **Sprachen, Schweizer «ss», Pluralisierung & Formate:**
   - Werte `AUTO-FUNC-PRESCAN` (bzw. Repo-Suche) auf `ß` (0 Treffer nur in de-CH-Texten; in de-DE und de-AT ist es korrekt), hartcodierte nicht-lokalisierte UI-Strings, fehlende oder verwaiste Übersetzungsschlüssel über alle unterstützten Sprachen aus.
   - Prüfe Pluralisierung (`0 Einträge`, `1 Eintrag`, `2 Einträge` – kein `1 Einträge` oder `Eintrag(e)`), konsistente Ansprache («Du» vs. «Sie»), Grammatik, Satzzeichen und konsistente Formatierung von Werten, Einheiten, Daten und Prozenten.

Committe Pass 3 auf `audit/func-[QUARTAL]` (Chat-Modus: direkt stoppen) und melde dich bereit für Pass 4.

---
## Pass 4: Konsolidierter Funktions- & Wording-Bericht (Pflicht-Outputs 1 bis 5)
Lies Pass 0 bis Pass 3 vollständig und erstelle alle 5 Pflicht-Outputs.
- **Verlustfreiheits-Regel:** Jede Fund-ID aus Pass 1–3 muss in Pflicht-Output 3 (Backlog) oder unter «Explizit entkräftet» stehen.
- **ID-Prüfung (Claude):** Prüfe die Vollständigkeit per Skript, nicht durch Zählen im Kopf: alle IDs im Anhang «Rohfunde» gegen alle IDs in Backlog und «Explizit entkräftet». Füge die Skript-Ausgabe am Ende an.
- **ID-Prüfung (Gemini):** Schliesse mit der Liste aller vergebenen IDs ab (z. B. `FG-001` bis `FG-047`) und nenne danach jede ID, die weder im Backlog noch unter «Explizit entkräftet» steht. Schreibe keine Summe, die du nicht einzeln aufgelistet hast.
- **Dateistruktur (Gemini):** `docs/func-audit-gemini.md` enthält zuerst die Antworten aus Pass 4 und darunter unter `## Anhang: Rohfunde Pass 1–3` alle Antworten aus Pass 1–3 im unveränderten Wortlaut. Der Nutzer stellt die Datei so zusammen.
- **Dateistruktur (Claude):** Schreibe Pflicht-Outputs 1–5 sauber an den ANFANG von `docs/func-audit-claude.md` und verschiebe die Rohfunde aus Pass 0–3 ans Ende unter `## Anhang: Rohfunde Pass 0–3` (bei > 30 Funden darf Pass 4 in zwei Datei-Schreibschritten erfolgen).
- **Split-Regel (Gemini Chat-Modus):** Pass 4A liefert Outputs 1 & 2 (Core-Journey-Matrix + Formel-Spiegel); Pass 4B liefert Output 3 (Backlog) und die ID-Prüfung; Pass 4C liefert Outputs 4 & 5 (Wording-Tabelle + Fragen). Bei mehr als 40 Zeilen in einer Tabelle stoppe nach 40 mit `FORTSETZUNG AB [ID]`.

### Pflicht-Output 1: End-to-End Funktions- & Prüfmatrix
- **Abdeckungs-Übersicht:** Alle geprüften Screens, Sheets, ViewModels/Stores, Listen, API-Clients und Sprachdateien.
- **Core-Journey-Matrix:** `Journey | Start -> Schritte -> Ziel | Ergebnis (OK / Fehlerhaft / Teilweise / Nicht prüfbar) | Fund-IDs`
- **Explizit entkräftet / Sauber gelöst:** Kritische Stellen, die im Code aktiv geprüft und als korrekt bestätigt wurden.
- **Blinde Flecken:** Was ohne Laufzeit, Live-Backend oder fehlende Dateien nicht endgültig verifiziert werden konnte.

### Pflicht-Output 2: Seitenübergreifender Zahlen-, Listen- & Klartext-Formel-Spiegel
Tabelle aller geprüften Kennzahlen, Listenregeln und Vorzeichen-Konventionen (damit jede Abweichung von der Produkt-Absicht in 60 Sekunden sichtbar wird):
`Kennzahl / Liste | Klartext-Formel (Was der Code buchstäblich rechnet/filtert) | 4-Fälle-Check (Leer/Normal/>100%/Gegenbewegung) | Konsistenz über Screens | Fund-IDs`

### Pflicht-Output 3: Priorisiertes Funktions-, Logik- & Wording-Backlog
`ID | Prio (P0–P3) | Nachweis ([Belegt]/[Wahrscheinlich]/[Nicht beurteilbar]) | Kategorie (Verdrahtung / Zahlen / Listen / Semantik / Daten / Sync / Wording) | Wo (Screen & Datei) | Heute (Ist-Verhalten) | Soll (Beabsichtigtes Verhalten) | Aufwand (Klein/Mittel/Gross)`
- **P0 (Sofort beheben):** Falsche Zahlen/Kappungen, Datenverlust, kaputte Kern-Buttons/Navigation/Auth-Loops, Absturzgefahr, gefährlich irreführendes Wording bei destruktiven Aktionen.
- **P1 (Wichtig):** Inkonsistente Zahlen/Listen zwischen Screens, Mental-Model-/Vorzeichen-Brüche, fehlende Rückkehr-Aktualisierung, Locale-Serialization-Leaks, widersprüchliche Validierung, falsche Übersetzungen, «ß» in de-CH-Texten.
- **P2 (Verbesserungen):** Terminologie-Vereinheitlichung, Randfälle (Schaltjahr, Tie-Breaker), feinere Undo-/Mistake-Recovery-Absicherung.
- **P3 / Prüfung:** Code-Hygiene, verwaiste Strings, bewusste Produkt-Abwägungen.

### Pflicht-Output 4: Terminologie- & Wording-Korrekturtabelle
`ID | Wo (Screen & Datei/Key) | Aktuelles Wording | Problem / Abweichung zum Code | Exakter Textvorschlag (DE + weitere Sprachen)`

### Pflicht-Output 5: Produkt- & Logik-Challenge-Fragen (noch kein Code!)
Schliesse mit 3–5 konkreten Entscheidungsfragen ab, bei denen das **beabsichtigte** Soll-Verhalten im Code unklar oder zwischen zwei Screens widersprüchlich ist.

Committe Pass 4 auf `audit/func-[QUARTAL]` (Chat-Modus: direkt als Markdown ausgeben).
Erst auf ausdrücklichen Abruf (Phase 2): Erstelle pro Fix-Paket einen Implementierungs-Brief mit exakten Dateipfaden, Umsetzungsreihenfolge, «Do not touch»-Liste und **Pflicht-Regressionstests** für jeden behobenen P0/P1-Funktions-, Listen- oder Rechenfehler.

---
## Pass 5: Selbstskeptische Konsolidierung in drei Schritten (IN NEUER CLAUDE-SESSION ausführen!)
**WICHTIG gegen Bestätigungs-Bias:** Starte Pass 5 zwingend in einer **frischen Claude-Session** (ohne Verlauf aus Pass 0–4), wenn `docs/func-audit-claude.md` UND `docs/func-audit-gemini.md` auf `audit/func-[QUARTAL]` vorliegen. Committe nach jedem Schritt und nach jedem Prüf-Block. Wird der Kontext knapp, stoppe nach einem vollständigen Block und nenne die nächste ID; ich antworte mit «weiter».

### Pass 5A: Zusammenführen (noch keine Urteile)
1. Prüfe zuerst per Skript die ID-Vollständigkeit beider Berichte: alle IDs im Anhang «Rohfunde» gegen alle IDs in Backlog und «Explizit entkräftet». Suche auch nach `FORTSETZUNG AB`: Steht danach keine Fortsetzung, fehlt ein Teil der Antwort. Übernimm fehlende IDs als offene Einzeltreffer.
   Fehlt der Rohfunde-Anhang im Gemini-Bericht, bitte mich zuerst darum. Habe ich ihn nicht mehr, prüfe ersatzweise die von Gemini genannte ID-Spanne auf Lücken und vermerke im Master-Bericht: «Vollständigkeit von Gemini nicht beweisbar».
2. Erstelle `docs/func-audit-master.md` (Deutsch, Schweizer «ss», Alltagssprache). Vergib Master-IDs mit Quartal (`FM-26Q4-001`, …) und eine Spalte `Quellen` (z. B. `FC-004 / FG-002`). Führe alles in einem gemeinsamen Master-Backlog, einem gemeinsamen Klartext-Formel-Spiegel und einer gemeinsamen Wording-Tabelle zusammen.
3. Führe nur Funde mit gleicher Datei und gleicher Ursache zusammen; gleiches Thema genügt nicht. Bei unterschiedlicher Priorität gilt vorläufig die höhere.

### Pass 5B: Prüfen in Blöcken von höchstens 15 Funden (P0 zuerst)
Prüfe ALLE Funde mit derselben Skepsis, auch Doppeltreffer: Zwei Modelle können denselben Fehler machen. Jeder Fund erhält genau einen Status:
- `[VERIFIZIERT]`: Code gelesen, Nachweis `Dateipfad:Zeile` oder Skript-/Test-Ausgabe.
- `[ENTKRÄFTET]`: Gegenbeweis mit `Dateipfad:Zeile`; kommt unter «Explizit entkräftet».
- `[OFFEN – Gerätetest]`: am Code nicht entscheidbar. Schreibe einen kurzen Testschritt mit erwartetem Ergebnis für das 15-Minuten-Geräte-Gate (Guide 3).
- `[OFFEN – Entscheid]`: Die Absicht ist unklar. Der Punkt wird zur Challenge-Frage.
Rechne bei Zahlen-Funden mindestens einen konkreten Testfall durch. Passe danach die Priorität an die reale Auswirkung an.

### Pass 5C: Abschluss
1. Führe die wichtigsten Challenge-Fragen (höchstens 5) und alle `[OFFEN – Entscheid]`-Punkte zusammen.
2. Liste alle `[OFFEN – Gerätetest]`-Punkte unter `## Offene Gerätetests` auf.
3. Gruppiere die verifizierten P0–P2-Punkte in 3–4 kleine PR-Pakete (empfohlen: Paket 1 = P0 Zahlen/Daten/Verdrahtung, Paket 2 = P1 Listen/Semantik/Navigation/Sync, Paket 3 = Wording) inkl. nötiger Regressionstests.
