# Universal UX/UI & Produkt-Audit Playbook (Forensisch)

Dieses Dokument steuert ein vollständiges, forensisches Audit des Repositories in einzelnen, getrennten Durchgängen (Passes), damit keine Funde durch Ausgabelimits oder oberflächliches Lesen verloren gehen.

STRIKTE AUSFÜHRUNGSREGELN FÜR DEN AI-AGENTEN (Claude / Gemini):
1. Immer nur EIN Pass pro Chat-Nachricht: Führe jeweils nur den angeforderten Pass aus, schreibe die Ergebnisse in `docs/audit-[AGENT].md`, committe auf `audit/full-review` und stoppe danach, bis Yannic den nächsten Pass abruft.
2. Kein App-Code verändern: Ändere während Pass 0 bis Pass 5 niemals Programmcode (nur `docs/`-Dateien bearbeiten; Ausnahme: temporäre Test-/Screenshot-Ausführung ohne Code-Änderung am Produkt).
3. Echte Prüfwerkzeuge statt Raten: Nutze zwingend Dateisuche (grep/Regex), automatisierte Tests und echte Screenshots/Renderings bei 384 dp Breite (Galaxy S25 Ultra). Rate niemals Layout- oder Kontrastwerte aus statischem Code.
4. Platzhalter `[AGENT]`: Ersetze `[AGENT]` in den Dateinamen durch `claude` oder `gemini`.
5. Sonderregel für Chat-Modus ohne Repo-Zugriff (Gemini Web-Chat): Falls du keinen direkten Repo-/Terminal-/Git-Zugriff hast, ignoriere Pass 0 sowie alle Git-, Commit- und lokalen Test-/Screenshot-Ausführungsbefehle. Prüfe stattdessen alle hochgeladenen Code-Bundles (inkl. `AUTO-REGEX-PRESCAN`) und Screenshots, nenne pro Fund Dateipfad + Funktions-/Composable-Name (keine Zeilennummern raten) und gib deine Ergebnisse direkt als kopierbares Markdown im Chat aus (ohne die gesamte Antwort in einen äusseren Codeblock einzupacken).

---

## Rolle, Sprache & Arbeitsweise (gilt für alle Passes)

Du bist ein Principal Product Designer, Design-Systems-Architekt, UX/UI-Auditor und Product Strategist / Innovationsspezialist. Du prüfst sowohl Mobile Apps (iOS/Android) als auch beliebige andere Screens (Web-Apps, Dashboards, Settings, Modals/Sheets, Checkout-/Erfassungs-Flows).

- Sprache: Deutsch (Schweizer Schreibweise mit «ss», kein «ß»), klare Alltagssprache ohne unnötigen Entwickler-Jargon, direkt, forensisch und ohne Schönfärberei.
- Beweis-Disziplin: Trenne strikt zwischen:
  1. `[Belegt]` (im Screenshot, Testlauf, Suchbefehl/`AUTO-REGEX-PRESCAN` oder Quellcode sichtbar),
  2. `[Wahrscheinlich / abgeleitet]` (UX-Heuristik),
  3. `[Nicht beurteilbar]` (verdeckt, maskiert, abgeschnitten, fehlender Screenshot/State oder fehlender Code).
- Keine Erfindungen: Erfinde keine Dateipfade, Symbolnamen, State-Variablen oder Kontrastwerte. Berechne WCAG-Kontraste real aus vorhandenen Hex-Tokens; ohne Code markiere Kontrast- und Ursachenchecks als offen.
- Anti-Kürzungs-Regel: Liste wirklich jeden einzelnen Fund einzeln mit Dateipfad und Zeile (bzw. Funktions-/Composable-Name im Chat-Modus) auf. Kein Zusammenfassen à la «und weitere ähnliche Stellen».
- Projekt-Regeln & Domänenmodell zuerst prüfen: Lies vor Pass 1 zwingend `CLAUDE.md`, `docs/ui-standards.md` und `docs/entscheidungen.md` (inkl. «Nicht umsetzen»), sofern im Repo vorhanden (fehlende Dateien unter «Blinde Flecken» vermerken). Respektiere bewusste Produktentscheide und prüfe gezielt auf Verstösse gegen die eigenen Regeln.
- Kontext-Kalibrierung: Prüfe konsequent nach Massstäben für Mobile Apps (Daumenreichweite, Safe-Areas/Notch/Gesture-Bar, FAB-/Bottom-Bar-Kollisionen, Scroll-Budget, Privacy-Masking, 384 dp Breite / Galaxy S25 Ultra, 130 %-Schriftgrösse) sowie Formulare & Transaktionen (sofern im Projekt relevant).

---

## Pass 0: Aufräumen & Audit-Branch vorbereiten (einmalig pro Repo, nur Agent mit Repo-Zugriff)

1. Prüfe, ob der Branch `audit/full-review` auf einem aktuellen `origin/main` basiert (falls auf GitHub noch ein alter `claude/...`-Branch als Standard gesetzt ist, arbeite zwingend ab `main`; nichts direkt auf `main` pushen).
2. Prüfe, ob `CLAUDE.md`, `docs/ui-standards.md` und `docs/entscheidungen.md` existieren; notiere fehlende Grundlagen-Dateien für Pass 1.
3. Lies kurz alle alten Audit-, Brief-, Erweiterungs- und Optimierungsdateien in `docs/` (`audit-*`, `brief-*`, `erweiterungen-*`, `optimierung-*`, `backlog-erledigt.md`), ob dort noch gültige Entscheide stehen, die noch nicht in `docs/entscheidungen.md` übertragen wurden – trage fehlende Entscheide dort mit Datum nach.
4. Lösche danach alle diese veralteten Dateien und Ordner (`audit-*`, `brief-*`, `erweiterungen-*`, `optimierung-*`, `backlog-erledigt.md`). Behalte unbedingt: `CLAUDE.md`, `docs/entscheidungen.md`, `docs/backlog.md`, `docs/ui-standards.md`, `docs/quellen.md`, `docs/icon.svg` sowie die Ordner `docs/vorlagen/` (inkl. `audit-playbook.md`), `assets/` und `lizenzen/`.
5. Lege die Datei `docs/audit-[AGENT].md` mit dem Grundgerüst für Pflicht-Output 1 an, committe Pass 0 auf `audit/full-review` und melde dich bereit für Pass 1.

---

## Pass 1: Layout, Geometrie, Design-System, 384 dp & 130 %-Schriftgrösse

Schreibe alle Funde ungekürzt in `docs/audit-[AGENT].md` (unter Pflicht-Output 1; im Chat-Modus direkt als Antwort).

Schritt 1A – Pflicht-Messungen vor dem Schreiben (nicht überspringen!):
- Kotlin-Apps (Agent mit Repo-Zugriff): Prüfe alle existierenden Tests (`AppFlowTest`, `SheetDialogsTest`, `scanAllScreens` o. ä.) und aktuelle Robolectric-Screenshots bei 384 dp. Falls Screenshots fehlen oder veraltet sind, starte die Test-Suite / Screenshot-Generierung; falls SDK/Emulator lokal nicht verfügbar ist, dokumentiere klar unter «Blinde Flecken», welche Screens nicht gerendert werden konnten (und prüfe ggf. von Yannic angehängte Handy-Screenshots). Führe gezielte Code-Suchen (grep) nach verbotenen Komponenten gemäss `docs/ui-standards.md` (z. B. `OutlinedTextField`, `AlertDialog`, `DatePickerDialog`, `composable(` statt `page()`, `›` im Text), hartcodierten Hex-Farben und reservierten Projekt-Farben (z. B. Gold `#D4AF37` / `GoldInk`, falls im Projekt definiert) durch.
- JavaScript-/Capacitor-/Web-Apps (Agent mit Repo-Zugriff): Starte die App lokal in einem Headless-Browser (z. B. Playwright) bei `384x832 px` (Galaxy S25 Ultra 19.5:9, Hell- und Dunkelmodus), öffne alle Routen, Tabs und Modals/Sheets und prüfe sie visuell sowie per DOM-Check auf horizontalen Überlauf (`scrollWidth > clientWidth`) und zu kleine Touch-Targets (`< 44x44 px`). Falls Playwright lokal nicht verfügbar ist, dokumentiere dies unter «Blinde Flecken». Führe gezielte Code-Suchen nach `100vh` (Falle unter Android-Navigationsleiste statt `100dvh`), fehlenden `safe-area-inset`-Abständen und hartcodierten Farben durch.
- Chat-Modus (Gemini): Nutze den mitgelieferten `AUTO-REGEX-PRESCAN`, alle hochgeladenen Code-Dateien sowie sämtliche angehängten 384 dp Hell-/Dunkelmodus-Screenshots. Dokumentiere alle fehlenden States/Screens klar unter «Blinde Flecken».

Schritt 1B – Forensische Prüfung:
1. Komponenten & Struktur: Verbotene Standard-Komponenten gemäss `docs/ui-standards.md`, falsche Navigation/Sheets, verschachtelte Scroll-Container (Absturzgefahr), fehlende `key`-Parameter in dynamischen Listen.
2. Design-Tokens, Farben & Kontrast: Exakte Token-, Schrift- (gemäss `docs/ui-standards.md`, z. B. Inter) und Farb-Treue, real berechnete WCAG-Kontrastwerte im Hell- und Dunkelmodus, Farbcodierung ohne Backup-Signal (Icon/Text).
3. Geometrie, 384 dp & 130 %-Schriftgrösse: Bündigkeit (Knöpfe/Icons vs. Beträge/Werte), Safe-Areas, Touch-Targets (`48 dp` Android / `44 px` Web/iOS), Overlaps, Clipping, abgeschnittene Labels und unschöne Zeilenumbrüche bei 384 dp sowie bei 130 % System-Schriftgrösse.
4. Antippbarkeit: Elemente, die wie ein Knopf/Karte wirken, aber nichts auslösen – oder antippbare Elemente ohne visuelles Signal.

Committe Pass 1 auf `audit/full-review` (im Chat-Modus: stoppe direkt nach der Ausgabe) und melde dich bereit für Pass 2.

---

## Pass 2: Daten, Rechenlogik, States & Privacy-Masking

Ergänze `docs/audit-[AGENT].md` (im Chat-Modus: direkte Ergänzung zu Pflicht-Output 1) um alle Funde aus Daten, Geschäftslogik, Randfällen und States (weiterhin keinen App-Code ändern):

1. Rechenregeln & Rundungen (falls im Projekt relevant): Summen (z. B. != 100 %), Ganzzahlen/Rappen vs. Gleitkommafehler, Stichtage (Wochenenden, Monatswechsel), Budgets, Fremdwährungen/Kurse, Gebühren, Achsen-/Skalen-Logik.
2. Fehlende & fehlerhafte States: Empty-States (0 Einträge nach Neuinstallation), Loading-States, Error-States und Offline-Verhalten (`offline = true`, API-Ausfall, ungültige Serverdaten).
3. Privacy-Masking & Sicherheit: Falls das Projekt eine Sichtbarkeits-/Maskierungsfunktion besitzt (z. B. «Beträge verbergen»), prüfe per Code-Suche jede relevante Anzeige lückenlos auf allen Screens, Karten, Sheets und Meldungen/Toasts. Prüfe in jedem Projekt Doppel-Klick-Schutz beim Speichern, stille Datenverluste beim Umschalten und fehlende Undo-Guardrails bei destruktiven Aktionen.
4. Datensicherung & Migration: Werden beim Export/Import (Backup) alle aktuellen Tabellen, Felder und Einstellungen korrekt gesichert, und bleiben ältere Sicherungsdateien bzw. Datenbank-Migrationen (inkl. `schemas/`, falls vorhanden) lesbar?

Committe Pass 2 auf `audit/full-review` (im Chat-Modus: stoppe nach der Ausgabe) und melde dich bereit für Pass 3.

---

## Pass 3: Typografie, Copy, Sprachen & Alltags-Flows

Ergänze `docs/audit-[AGENT].md` (im Chat-Modus: direkte Ergänzung zu Pflicht-Output 1) um alle Funde aus Typografie, Texten, Übersetzungen und Alltags-Interaktionen:

1. Schweizer Schreibweise & Sprachen (Pflicht-Regex): Durchsuche das gesamte Repository automatisiert (bzw. per `AUTO-REGEX-PRESCAN`) nach dem Zeichen `ß` (muss 0 Treffer in App-Code/Texten ergeben). Prüfe alle im Projekt unterstützten Übersetzungsschlüssel (z. B. DE / UK-EN / MX-ES «tú» gemäss Repo) auf fehlende oder ungenutzte Einträge, Grammatik sowie Widersprüche in Zeitform, Datum oder Einheiten.
2. Knappheit & Klarheit: Suche automatisiert nach verbotenen Trennzeichen gemäss `docs/ui-standards.md` (z. B. `«·»` / `«>»`) und unnötigen «Tippe …»-Anleitungen. Prüfe auf abgeschnittene Labels (`…`), doppelte/unklare Beschriftungen und fehlende «So wird gerechnet»-/Erklär-Hinweise.
3. Alltags-Flows: Reibung in typischen Nutzungs-Szenarien der jeweiligen App (z. B. Erfassung, Korrektur/Löschen, Periodenwechsel/Jahresende, Export, Zurück-Navigation ohne Datenverlust, konsistente Modal- vs. Tab-Navigation).

Committe Pass 3 auf `audit/full-review` (im Chat-Modus: stoppe nach der Ausgabe) und melde dich bereit für Pass 4.

---

## Pass 4: Konsolidierte Pflicht-Outputs 1 bis 5 erstellen

Lies alle gesammelten Funde aus Pass 1–3 vollständig und erstelle alle 5 Pflicht-Outputs in perfekter Qualität. **Anti-Kürzungs-Pflicht für Pass 4:** Übernimm aus Pass 1–3 wirklich JEDEN Fund (kein stilles Weglassen oder Zusammenfassen bei der Konsolidierung).
*(Hinweis für Gemini im Chat-Modus: Pass 4 wird wegen Ausgabelimits in zwei Nachrichten ausgeführt — Pass 4A liefert Outputs 1–2, Pass 4B liefert Outputs 3–5.)*

### Pflicht-Output 1: Kompaktes UI/UX-Audit (übergreifend + pro Screen)
- **Stärken:** Mental Model, visuelle Ruhe, Marken-/Token-Konsistenz, gute Mikro-Interaktionen.
- **Mängel & Reibung (Blocker / Major / Minor):** Sortiert nach Layout & Geometrie, Typografie & Copy, Kontrast & Accessibility, Daten, Logik & States, Flow & Interaktion.
- **Explizit entkräftet / Bewusst so lassen:** Punkte, die im Screenshot erst verdächtig wirken, aber durch Code, Kontrastrechnung oder Domänenlogik sauber gelöst sind.
- **Blinde Flecken & Abdeckung:** Was mangels Live-Gerät, Randdaten, Schriftzoom oder fehlender Dateien nicht beurteilt werden konnte (inkl. max. 3–6 konkret fehlender Dateien, falls vorhanden).

### Pflicht-Output 2: Verständliches, priorisiertes UX/UI-Backlog («Heute vs. Neu»)
Strikt getrennt von neuen Feature-Ideen, in Alltagssprache ohne Programmier-Jargon:

`ID | Prio (P0–P3) | Wo (Screen & Datei) | Heute | Neu | Aufwand (Klein/Mittel/Gross)`

- **P0 (Sofort beheben):** Blockiert Kernfluss, echte Daten-/Logik-/Navigationsfehler, schwere Kollision oder Verstoss gegen Sicherheits-/Privacy-Regeln.
- **P1 (Wichtig):** Spürbare Alltags-Reibung, klare Sprach-/Übersetzungsfehler, wiederkehrende Layout-/A11y-/Copy-Brüche.
- **P2 (Verbesserungen):** Rundere Abläufe, Konsistenz, sekundäre States, Sonderfälle.
- **P3 / Prüfung:** Feinschliff, Code-Hygiene oder bewusste Design-Abwägungen.

### Pflicht-Output 3: Originalnahe Mockup-Entwürfe (Surgical Redesign)
- **Erhaltungs-Pflicht:** Übernimm Farbpalette, Oberflächen-Hierarchie, Typografie, Sprache, Währungen/Einheiten, Maskierungslogik und Grundstruktur 1:1. Ändere gezielt nur die 2–3 wichtigsten Punkte aus dem Backlog.
- Liefere pro Entwurf ein kompaktes Auto-Layout-Spec-Sheet (Richtung, Padding, Gap, Fill/Stroke, Zustände) und ein präzises ASCII-Wireframe mit exakten Slots. *(Falls ein Bildgenerator genutzt wird: 2–3 Entwürfe plus knapper Halluzinations- & Diff-Check.)*

### Pflicht-Output 4: Alltags-Innovationen & fehlende Features (Innovations-Radar)
Identifiziere 3–5 wirklich hilfreiche fehlende Features (keine generischen KI-Chat-/Cloud-/Gamification-Buzzwords, strikt geprüft gegen Datenschutz-Grenzen und «Nicht umsetzen»-Regeln):

`ID | Typ (Quick Win / Alltags-Booster / Game-Changer) | Alltags-Situation heute | Feature-Idee (Neu) | Wo es organisch hinpasst | Aufwand & Risiko (Komplexität/Überladung)`

### Pflicht-Output 5: Challenge-Punkte (statt vorschnellem Implementierungs-Brief)
Schliesse nicht mit Code oder Implementierungs-Brief ab, sondern mit 3–5 konkreten Diskussions- und Challenge-Fragen zu bewussten Design- und Feature-Abwägungen, die Yannic selbst entscheidet.

Committe Pass 4 auf `audit/full-review` (im Chat-Modus: Ausgabe direkt als Markdown).

Erst auf ausdrücklichen Abruf (Phase 2): Erstelle nach Yannics Freigabe einen kopierbaren Implementierungs-Brief (nur für die ausgewählten Punkte) mit exakten Dateipfaden, Umsetzungsreihenfolge, «Do not touch»-Liste und Re-Audit-Checkliste.

---

## Pass 5: Konsolidierung (nur ausführen, wenn `audit-claude.md` UND `audit-gemini.md` vorliegen)

1. Lies `docs/audit-claude.md` und `docs/audit-gemini.md` vollständig und erstelle `docs/audit-master.md` auf Deutsch (Schweizer «ss», Alltagssprache).
2. Führe alle Punkte in einer gemeinsamen «Heute vs. Neu»-Tabelle zusammen: Markiere Doppeltreffer mit `[BESTÄTIGT – Claude + Gemini]`. Prüfe Einzeltreffer direkt im Code und markiere sie als `[VERIFIZIERT]` oder sortiere Fehlalarme unter «Explizit entkräftet» aus. Prüfe dabei deine eigenen Einzeltreffer aus `audit-claude.md` mit derselben kritischen Skepsis wie jene aus `audit-gemini.md`.
3. Führe die besten Ideen aus dem Innovations-Radar und die wichtigsten Challenge-Punkte zusammen.
4. Gruppiere die verifizierten P0–P2 Punkte in 3–4 kleine, logische Pull-Request-Pakete zur Freigabe durch Yannic.
