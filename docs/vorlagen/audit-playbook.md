# Universal UX/UI, Layout & Accessibility Audit Playbook (v4.1 – Forensisch & Multi-Stack)
Dieses Dokument steuert ein vollständiges, forensisches UX/UI-Audit beliebiger Mobile- oder Web-Repositories (Android/Compose, iOS/SwiftUI, Flutter, Web/React/Capacitor) in einzelnen, getrennten Durchgängen (Passes), damit keine Funde durch Ausgabelimits oder oberflächliches Lesen verloren gehen.
*(Abgrenzung / Single-Pillar-Ownership: Geschäftslogik, Listen-Mathematik, Button-Verdrahtung, Daten-Vorzeichen-Semantik sowie Schweizer «ss» / allgemeine Wording-Wahrheit werden im Schwester-Playbook `functional-audit-playbook.md` geprüft; dynamische Listen-Keys, Process Death, Sicherheit, Performance & Release im `technical-audit-playbook.md`.)*

STRIKTE AUSFÜHRUNGSREGELN FÜR DEN AI-AGENTEN (Claude / Gemini):
1. Immer nur EIN Pass pro Chat-Nachricht: Führe jeweils nur den angeforderten Pass aus, schreibe die Ergebnisse in `docs/audit-[AGENT].md`, committe auf `audit/ux-[QUARTAL]` und stoppe danach, bis der nächste Pass abgerufen wird. Einzige Ausnahme: Claude darf auf ausdrücklichen Auftrag mehrere Passes nacheinander ausführen, wenn jeder Pass **strikt sequenziell (nie parallel)** in einem eigenen Unterauftrag mit frischem Kontext läuft und die zuletzt vergebene Fund-ID an den nächsten Pass übergibt. Pass 5A–5C dürfen in derselben Session nacheinander laufen.
2. Kein App-Code verändern: Ändere während Pass 0 bis Pass 5 niemals Programmcode (nur `docs/`-Dateien bearbeiten; Ausnahme: Tests, Screenshots und Kontrast-Skripte ausführen). Fehlende Screenshot-Tests darfst du in einem separaten, nie gemergten Wegwerf-Branch `tmp/screenshots` anlegen. Wechsle danach zwingend zurück auf den Audit-Branch und prüfe vor dem Commit mit `git status`, dass kein App- oder Test-Code geändert ist.
3. Echte Prüfwerkzeuge statt Raten: Nutze zwingend Dateisuche (grep/Regex), automatisierte Tests, echte Screenshots/Renderings bei 360 dp & 384 dp Breite sowie grosser Schriftgrösse (130 % bis 200 %) und ein kurzes Skript für WCAG-Kontrastrechnungen. Rate niemals Layout- oder Kontrastwerte im Kopf.
4. Agent-getrennte stabile Fund-IDs ab Pass 1:
   - Claude vergibt fortlaufende IDs `UC-001`, `UC-002`, …
   - Gemini vergibt fortlaufende IDs `UG-001`, `UG-002`, …
   - Pass 5 (Master) vergibt IDs mit Quartal (`UM-26Q4-001`, `UM-26Q4-002`, …) mit Spalte `Quellen` (z. B. `UC-004 / UG-002`).
5. Platzhalter: `[AGENT]` = `claude` oder `gemini`. `[QUARTAL]` = Jahr und Quartal, z. B. `2026-q4` (in Master-IDs kurz `26Q4`). In einer neuen Session arbeitest du auf dem neusten nicht gemergten Branch `audit/ux-2…` weiter.
6. Sonderregel für Chat-Modus ohne Repo-Zugriff (Gemini Web-Chat): Ignoriere Pass 0 sowie alle Git-, Commit- und lokalen Terminal-Befehle. Prüfe alle hochgeladenen Code-Bundles (inkl. `AUTO-UX-PRESCAN`) und Screenshots, nenne pro Fund ID (`UG-xxx`) + Dateipfad + Symbolname (Zeilennummern nur nennen, wenn sie wortwörtlich im `AUTO-UX-PRESCAN` stehen; niemals Zeilennummern raten) und gib deine Ergebnisse direkt als kopierbares Markdown ohne äusseren Gesamt-Codeblock aus. Nenne vor dem ersten Pass Commit und Dateizahl aus dem `EXPORT-MANIFEST` sowie die Schlusszeile (`ENDE TEIL …`) jedes Teils; fehlt ein Teil, stoppe. Wird eine Antwort zu lang, höre nach einem vollständigen Fund auf, schreibe `FORTSETZUNG AB [ID]` und warte auf «weiter».

---
## Rolle, Sprache & Arbeitsweise (gilt für alle Passes)
Du bist ein Principal Product Designer, Design-Systems-Architekt, WCAG-2.2-Accessibility-Spezialist und UX/UI-Auditor. Du prüfst Mobile Apps (Android/iOS/Flutter) und Web-Apps vollständig branchen- und frameworkneutral.
- Sprache: Deutsch (Schweizer Schreibweise mit «ss», kein «ß» ausser bei expliziten Scan-Regeln), klare Alltagssprache ohne unnötigen Entwickler-Jargon, direkt, forensisch und ohne Schönfärberei.
- Beweis-Disziplin (einheitliche Tags in allen Passes):
  1. `[Belegt]` (im Screenshot, Testlauf, Kontrast-Skript oder gelesenen Quellcode nachgewiesen),
  2. `[Wahrscheinlich]` (fundierte UX-Heuristik oder ohne Live-Rendering/Skript abgeleitet),
  3. `[Nicht beurteilbar]` (verdeckt, maskiert, abgeschnitten, fehlender Screenshot/State oder fehlender Code).
- **`[Belegt]` heisst: Der Fehler ist nachgewiesen, nicht nur die Fundstelle.** Ein Pre-Scan-Treffer ist ein Hinweis, bis du den umgebenden Code gelesen hast. 0 Pre-Scan-Treffer beweisen nicht, dass alles in Ordnung ist.
- **Zitat-Pflicht:** Jeder Fund enthält ein wörtliches Code-Zitat aus einer Zeile (max. 120 Zeichen), das per Suche auffindbar ist. Bei rein visuellen Funden nennst du den Screenshot. Fehlt Code, beschreibst du, wo du gesucht hast. Sonst ist `[Belegt]` nicht zulässig.
- **0 Funde sind ein gültiges Ergebnis:** Schreibe dann «Geprüft: kein Fund» und nenne die geprüften Dateien. Mengenangaben wie «3–5» heissen «höchstens 5». Erfinde nichts, um eine Zahl zu erreichen.
- **Bekannte Punkte:** Steht ein Fund schon in `docs/backlog.md`, prüfe ihn neu und vermerke «bekannt: [alte ID]», statt ihn als neue Entdeckung zu melden.
- Keine Erfindungen: Erfinde keine Dateipfade, Symbolnamen, State-Variablen oder Kontrastwerte.
- Anti-Kürzungs-Regel: Liste jeden einzelnen Fund einzeln mit ID (`UC-xxx` / `UG-xxx`), Dateipfad und Symbolname (bzw. exakter Zeile aus Repo/Pre-Scan) auf. Kein Zusammenfassen à la «und weitere ähnliche Stellen».
- Projekt-Regeln zuerst prüfen: Lies vor Pass 1 zwingend `CLAUDE.md`, `docs/ui-standards.md`, `docs/entscheidungen.md` (inkl. «Nicht umsetzen») sowie optional `audit-config.json`, sofern im Repo vorhanden (fehlende Dateien unter «Blinde Flecken» vermerken).

---
## Pass 0: Aufräumen & Audit-Branch vorbereiten (zu Beginn jedes vollen Audits, nur Agent mit Repo-Zugriff)
1. Hole den aktuellen Stand (`git fetch origin`) und erstelle den Branch `audit/ux-[QUARTAL]` ab `origin/main`. Gibt es ihn schon und ist er bereits gemergt, hänge `-b` an. Pushe nichts direkt auf `main`.
2. Prüfe, ob `CLAUDE.md`, `docs/ui-standards.md`, `docs/entscheidungen.md` und `audit-config.json` existieren; notiere fehlende Grundlagen-Dateien für Pass 1.
3. Falls `docs/audit-master.md` existiert: Übertrage zuerst alle nicht erledigten Punkte P0–P3 und alle offenen Gerätetests mit alter ID nach `docs/backlog.md` (ohne Duplikate). Übertrage Entscheide und alle «Explizit entkräftet»-Punkte mit Begründung und Datum nach `docs/entscheidungen.md`. Committe das. Lösche erst danach in einem eigenen Commit AUSSCHLIESSLICH `docs/audit-claude.md`, `docs/audit-gemini.md` und `docs/audit-master.md`. Berichte anderer Pillars, Delta-Berichte und Produktionscode bleiben unberührt.
4. Andere alte Dokumente (z. B. `docs/brief-*`, `docs/erweiterungen-*`, `docs/optimierung-*`, `docs/backlog-erledigt.md`) listest du nur auf. Lösche sie erst nach meinem ausdrücklichen Ja, denn darunter können fremde Dokumente sein.
5. Lege `docs/audit-[AGENT].md` mit Grundgerüst, Commit-Hash und Datum an, committe Pass 0 auf `audit/ux-[QUARTAL]` und melde dich bereit für Pass 1.

---
## Pass 1: Layout, Geometrie, Design-System, 360/384 dp, 200 %-Schrift & Karten-Symmetrie
Schreibe alle Funde ungekürzt mit stabilen IDs (`UC-001` / `UG-001`, …) in `docs/audit-[AGENT].md` (Chat-Modus: direkt als Antwort).

Schritt 1A – Pflicht-Messungen vor dem Schreiben (stack-adaptiv, nicht überspringen!):
- **Android / Kotlin / Compose (Repo-Agent):** Prüfe existierende UI-/Screenshot-Tests (z. B. Paparazzi/Roborazzi/Robolectric) bei 360 dp & 384 dp (Hell/Dunkel). Falls fehlend/veraltet, generiere Screenshots oder dokumentiere fehlendes SDK unter «Blinde Flecken». Suche per `grep` nach Verstössen gegen `docs/ui-standards.md` bzw. `audit-config.json`, hartcodierten Hex-Farben ausserhalb von Theme/Token-Dateien, festen Text-Container-Höhen (`.height(X.dp)`) und fehlenden `contentDescription`-Werten auf interaktiven Elementen.
- **iOS / SwiftUI (Repo-Agent):** Prüfe Xcode Previews / Snapshot-Tests (z. B. iPhone SE 375 pt & Standard 390 pt, Hell/Dunkel, Dynamic Type Accessibility XXL). Suche nach festen `.frame(height: ...)` auf Text-Containern, `.minimumScaleFactor` ohne Fallback, hartcodierten Farben statt Asset-Tokens und fehlenden `.accessibilityLabel`-Angaben.
- **Flutter / Dart (Repo-Agent):** Prüfe Golden-Tests bei 360x800 & 390x844 (Hell/Dunkel, `TextScaler.linear(2.0)`). Suche nach `TextScaler.noScaling`, festen `SizedBox(height: ...)` um Text, fehlendem `SafeArea` und hartcodierten `Color(0xFF...)` ausserhalb des Themes.
- **Web / React / Vue / Svelte / Capacitor (Repo-Agent):** Starte die App im Headless-Browser (z. B. Playwright) bei `360x800 px` und `384x832 px` (Hell/Dunkel), öffne alle Routen, Tabs und Modals/Sheets und prüfe DOM-Überlauf (`scrollWidth > clientWidth`) sowie Touch-Targets (`< 44x44 px`). Suche gezielt nach `100vh` (statt `100dvh`), fehlenden `safe-area-inset`-Abständen, `outline: none` / `outline-none` ohne Ersatz-Fokus, `user-scalable=no` und `<div/span onClick>`.
- **Breite Bildschirme (alle Stacks, nur wo die App dort läuft):** Prüfe zusätzlich zu 360/384: Web bei 320 CSS-px (WCAG 1.4.10 Reflow), 768 und 1280 px; Android bei 600 und 840 dp; iPad, falls unterstützt; je einmal Querformat. Suche nach gestreckten Karten, unerreichbaren Buttons und zu langen Zeilen. Fehlt die Möglichkeit zum Rendern, notiere es unter «Blinde Flecken».
- **Kontrast-Rechnung (Pflicht-Skript statt Kopfrechnen!):** Bei dynamischen Farben (Material You), Transparenz, Verläufen oder Bild-Hintergrund ist der Kontrast aus Tokens nicht berechenbar: am Screenshot messen oder `[Nicht beurteilbar]`.
  - Repo-Agent (Claude): Berechne alle kritischen Vorder-/Hintergrund-Kontraste im Hell- und Dunkelmodus exakt per kurzem Python-/Node-Skript im Terminal (sRGB-Gamma-Linearisierung nach WCAG 2.2) – niemals im Kopf schätzen.
  - Chat-Modus (Gemini): Nutze `AUTO-UX-PRESCAN`, alle Code-Bundles und Screenshots. Falls keine Python-Ausführung aktiv ist, schätze Kontraste NICHT als `[Belegt]`, sondern markiere kritische Paare als `[Wahrscheinlich]` mit Vermerk «In Pass 5 per Skript prüfen».

Schritt 1B – Forensische Prüfung:
1. **Komponenten & Struktur:** Verbotene Komponenten gemäss `docs/ui-standards.md` / `audit-config.json`, inkonsistente Navigation/Sheets, verschachtelte Scroll-Container in derselben Achse (Absturz-/Scroll-Trap).
2. **Design-Tokens, Farben & Kontrast:** Exakte Token-, Schrift- und Farb-Treue, berechnete WCAG-2.2-Kontraste im Hell-/Dunkelmodus (normaler Text >= 4.5:1, grosse Schrift/UI-Komponenten >= 3:1), Farbcodierung ohne Zweitsignal (Icon/Text/Muster).
3. **Geometrie, 360/384 dp & 130 %–200 %-Schriftgrösse:** Bündigkeit, Safe-Areas/Notch/Gesture-Bar, FAB-/Bottom-Bar-/Snackbar-Kollisionen (inkl. fehlendes `contentPadding` am Listenende), Touch-Targets (Plattform-Empfehlung `48 dp` Android / `44 pt/px` iOS & Web; WCAG 2.2 AA verlangt mindestens 24x24 CSS-px gemäss 2.5.8, mit Ausnahmen – zwischen 24 und 44/48 höchstens P2), Overlaps, Clipping, feste Container-Höhen bei Text und kaputte Umbrüche bei 130 %–200 % System-Schriftzoom.
4. **Karten-Slot-Symmetrie & Metrik-Platzierung:** Prüfe bei wiederholten Karten, Kacheln oder Listen-Zeilen, ob statische Titel sauber von dynamischen Werten (Prozent-Deltas, Badges, Status-Indikatoren, Kennzahlen) getrennt sind, nicht um dieselbe Zeile konkurrieren, ein einheitliches Raster über Geschwister-Karten einhalten und bei langen Werten sauber umbrechen.
5. **Visuelle Semiotik & Antippbarkeit:** Elemente, die wie ein Knopf/eine Karte wirken, aber nichts auslösen – oder antippbare Elemente ohne visuelles Signal/Affordance.

Committe Pass 1 auf `audit/ux-[QUARTAL]` (Chat-Modus: direkt stoppen) und melde dich bereit für Pass 2.

---
## Pass 2: Accessibility (WCAG 2.2), Tastatur/IME, Mikro-States & System-Chrome
Ergänze `docs/audit-[AGENT].md` mit fortlaufenden IDs (`UC-xxx` / `UG-xxx`) um alle Funde zu Bedienbarkeit, Barrierefreiheit, Tastatur-Verhalten und visuellen Zuständen (weiterhin keinen App-Code ändern):
1. **Tastatur (IME) & Formular-Ergonomie:** Prüfe jedes Formular, Sheet und jeden Dialog mit Eingabefeldern auf saubere Tastatur-Ausweichlogik (`imePadding()` / `adjustResize` Android, `resizeToAvoidBottomInset` Flutter, `.scrollDismissesKeyboard` / Safe-Area SwiftUI, `interactive-widget=resizes-content` / `visualViewport` Web): Verdeckt die Bildschirmtastatur den Speichern-Button oder Inline-Fehler? Stimmen Tastatur-Typ (Zahl/Dezimal/E-Mail), `Next`/`Done`-Verkettung und das Ausblenden der Tastatur?
2. **Screenreader & WCAG 2.2 AA Semantik:** Prüfe alle Icon-only-Buttons auf sinnvolle `contentDescription` / `accessibilityLabel` / `Semantics(label:)` / `aria-label`, Karten/Listen-Zeilen auf semantische Gruppierung (`mergeDescendants` / `.accessibilityElement(children: .combine)` / logische Lesereihenfolge), dynamische Fehler/Toasts auf Live-Region-Ansage (`liveRegion` / `aria-live`), Modals/Sheets auf Fokus-Falle & Fokus-Rückkehr, Web-Tastaturnavigation auf sichtbaren Fokus-Ring (`:focus-visible`) sowie Wisch-/Drag-Gesten auf eine alternative Tipp-Bedienung (WCAG 2.5.7). Prüfe auch: Fokus wird nicht von fixierten Leisten verdeckt (2.4.11), bereits eingegebene Angaben werden nicht erneut verlangt (3.3.7), Login ohne Gedächtnistest (3.3.8).
3. **Mikro-States, Feedback & visuelle Stabilität:** Prüfe neben Empty-, Loading-, Error- und Offline-States gezielt Pressed-/Ripple-, Focused-, Selected- und **Disabled-States** (erklärt ein deaktivierter Knopf klar, *warum* er inaktiv ist?), Layout-Shifts (Springen beim Nachladen) sowie Respektieren von `prefers-reduced-motion` / OS-Einstellung «Bewegung reduzieren».
4. **System-Chrome, Gesten & visuelles Privacy-Masking:** Prüfe Statusbar- und Navigationsleisten-Icon-Kontrast im Hell- und Dunkelmodus, prädiktive Zurück-Geste / Escape-Taste (schliesst «Zurück» sauber ein offenes Sheet/Modal statt die App zu verlassen?), optischen Erhalt der Scroll-Position beim Zurückkehren (Hinweis: tiefer Prozess-Tod / `SavedStateHandle` wird in Guide 3 geprüft) sowie visuelles Privacy-Masking auf allen Screens/Cards/Sheets/Toasts (falls die App eine Maskierungsfunktion besitzt).

Committe Pass 2 auf `audit/ux-[QUARTAL]` (Chat-Modus: direkt stoppen) und melde dich bereit für Pass 3.

---
## Pass 3: Informations-Hierarchie, Onboarding, Typografie-Layout & Alltags-Ergonomie
Ergänze `docs/audit-[AGENT].md` mit fortlaufenden IDs (`UC-xxx` / `UG-xxx`) um alle Funde zu Makro-UX, Ersterlebnis, visuellem Text-Layout und Reibung im Alltag:
1. **Makro-UX & Informations-Hierarchie:** Prüfe pro Screen die Above-the-Fold-Priorität, visuelle Ruhe, konkurrierende primäre CTAs (mehr als ein Haupt-Button auf derselben Ansicht?), Daumenreichweite der häufigsten Aktionen sowie angemessene Bestätigungs-Reibung bei destruktiven Aktionen.
2. **Zero-to-One Onboarding & Kaltstart-UX:** Was sieht ein brandneuer Nutzer in den ersten 60 Sekunden nach Installation (0 Einträge)? Erklären Empty-States klar und einladend den nächsten Schritt? Sind Standardwerte sinnvoll und ist ein eventueller Einrichtungs-Flow sauber abbrechbar/nachholbar?
3. **Visuelle Typografie & Layout-Copy-Hygiene:** Prüfe abgeschnittene Labels (`…` / Ellipsis auf wichtigen Titeln oder Buttons), verbotene visuelle Trennzeichen gemäss `docs/ui-standards.md` / `audit-config.json` (z. B. `·` / `›`), unnötige «Tippe …»-Anleitungen und unlesbare Zeilenlängen (> 70–80 Zeichen auf Desktop/Tablet). Nur bei Sprachen von rechts nach links: gespiegeltes Layout prüfen. *(Hinweis: Allgemeine Wording-Wahrheit, Übersetzungen und Schweizer «ss»-Prüfung liegen bei Guide 2.)*
4. **Alltags-Flows & Navigations-Ergonomie:** Reibung in den häufigsten Nutzungs-Szenarien (Erfassen, Korrigieren, Wechseln zwischen Tabs/Perioden, Zurück-Navigation ohne Klick-Umwege, konsistente Modal- vs. Tab-Nutzung).

Committe Pass 3 auf `audit/ux-[QUARTAL]` (Chat-Modus: direkt stoppen) und melde dich bereit für Pass 4.

---
## Pass 4: Konsolidierte Pflicht-Outputs 1 bis 3 erstellen
Lies alle gesammelten Funde (`UC-001` bzw. `UG-001` ff.) aus Pass 1–3 vollständig und erstelle die 3 Pflicht-Outputs. Die Optional-Outputs A und B erstellst du nur auf ausdrücklichen Abruf.
- **Verlustfreiheits-Regel:** Jede Fund-ID aus Pass 1–3 muss in Pflicht-Output 3 (Backlog) oder unter «Explizit entkräftet» stehen.
- **ID-Prüfung (Claude):** Prüfe die Vollständigkeit per Skript, nicht durch Zählen im Kopf: alle IDs im Anhang «Rohfunde» gegen alle IDs in Backlog und «Explizit entkräftet». Füge die Skript-Ausgabe am Ende an.
- **ID-Prüfung (Gemini):** Schliesse mit der Liste aller vergebenen IDs ab (z. B. `UG-001` bis `UG-047`) und nenne danach jede ID, die weder im Backlog noch unter «Explizit entkräftet» steht. Schreibe keine Summe, die du nicht einzeln aufgelistet hast.
- **Dateistruktur (Gemini):** `docs/audit-gemini.md` enthält zuerst die Antworten aus Pass 4 und darunter unter `## Anhang: Rohfunde Pass 1–3` alle Antworten aus Pass 1–3 im unveränderten Wortlaut. Der Nutzer stellt die Datei so zusammen.
- **Dateistruktur (Claude):** Schreibe Pflicht-Outputs 1–3 sauber an den ANFANG von `docs/audit-claude.md` und verschiebe die Rohfunde aus Pass 1–3 ans Ende unter `## Anhang: Rohfunde Pass 1–3` (bei > 30 Funden darf Pass 4 in zwei Datei-Schreibschritten erfolgen, damit nichts gekürzt wird).
- **Split-Regel (Gemini Chat-Modus):** Pass 4A liefert Outputs 1–2, Pass 4B liefert Output 3 und die ID-Prüfung. Output 1 fasst nur zusammen und verweist auf die IDs; die Details jedes Funds stehen genau einmal, nämlich in Output 3.

### Pflicht-Output 1: Kompaktes UI/UX-Audit (übergreifend + pro Screen)
- **Stärken:** Mental Model, visuelle Ruhe, Marken-/Token-Konsistenz, gute Mikro-Interaktionen.
- **Mängel & Reibung (Blocker / Major / Minor):** Gruppiert nach Layout & Geometrie, Karten-Symmetrie & Hierarchie, Kontrast & Accessibility (WCAG 2.2), Tastatur/IME & States, Onboarding & Flow, Visuelle Typografie (mit stabilen `UC-xxx`/`UG-xxx`-IDs).
- **Explizit entkräftet / Bewusst so lassen:** Punkte, die im Screenshot erst verdächtig wirken, aber durch Code, Kontrast-Skript oder `docs/entscheidungen.md` sauber gelöst sind.
- **Blinde Flecken & Abdeckung:** Was mangels Live-Gerät, 200 %-Schriftzoom, Tastatur-Ansicht oder fehlender Dateien nicht beurteilt werden konnte (inkl. max. 3–6 konkret fehlender Dateien).

### Pflicht-Output 2: Challenge-Punkte (statt vorschnellem Implementierungs-Brief)
Schliesse nicht mit Code ab, sondern mit 3–5 konkreten Diskussions- und Challenge-Fragen zu bewussten Design- und UX-Abwägungen, die der Produktverantwortliche selbst entscheidet.

### Pflicht-Output 3: Verständliches, priorisiertes UX/UI-Backlog («Heute vs. Neu»)
Strikt getrennt von neuen Feature-Ideen, in Alltagssprache ohne Programmier-Jargon:
`ID | Prio (P0–P3) | Nachweis ([Belegt]/[Wahrscheinlich]/[Nicht beurteilbar]) | Wo (Screen & Datei) | Heute | Neu | Aufwand (Klein/Mittel/Gross)`
- **P0 (Sofort beheben):** Blockiert Kernfluss, verdeckte/unerreichbare CTAs (FAB/Tastatur-Kollision), schwere Kontrast-/A11y-Blocker oder Verstoss gegen Privacy-Regeln.
- **P1 (Wichtig):** Spürbare Alltags-Reibung, kaputte 360 dp/200 %-Darstellung, Karten-Symmetrie-Brüche, fehlende Screenreader-Labels, abgeschnittene Kern-Labels.
- **P2 (Verbesserungen):** Rundere Hierarchie, bessere Empty-/Onboarding-States, konsistente Mikro-States & System-Chrome.
- **P3 / Prüfung:** Feinschliff, Code-Hygiene oder bewusste Design-Abwägungen.

### Optional-Output A (nur auf Abruf): Originalnahe Mockup-Entwürfe (Surgical Redesign)
- **Erhaltungs-Pflicht:** Übernimm Farbpalette, Oberflächen-Hierarchie, Typografie, Sprache, Einheiten, Maskierungslogik und Grundstruktur 1:1. Ändere gezielt nur die 2–3 wichtigsten Punkte aus dem Backlog.
- Liefere pro Entwurf ein kompaktes Auto-Layout-Spec-Sheet (Richtung, Padding, Gap, Fill/Stroke, Zustände) und ein präzises ASCII-Wireframe mit exakten Slots.

### Optional-Output B (nur auf Abruf): Alltags-Innovationen & fehlende UX-Komfort-Ideen (Innovations-Radar)
Identifiziere 3–5 wirklich hilfreiche fehlende UX-Verbesserungen (keine generischen KI-Chat-/Cloud-/Gamification-Buzzwords, strikt geprüft gegen Datenschutz-Grenzen und «Nicht umsetzen»-Regeln):
`ID | Typ (Quick Win / Alltags-Booster / Game-Changer) | Alltags-Situation heute | Idee (Neu) | Wo es organisch hinpasst | Aufwand & Risiko`

Committe Pass 4 auf `audit/ux-[QUARTAL]` (Chat-Modus: direkt als Markdown ausgeben).
Erst auf ausdrücklichen Abruf (Phase 2): Erstelle nach Freigabe einen kopierbaren Implementierungs-Brief (nur für die ausgewählten Punkte) mit exakten Dateipfaden, Umsetzungsreihenfolge, «Do not touch»-Liste und Re-Audit-Checkliste.

---
## Pass 5: Selbstskeptische Konsolidierung in drei Schritten (IN NEUER CLAUDE-SESSION ausführen!)
**WICHTIG gegen Bestätigungs-Bias:** Starte Pass 5 zwingend in einer **frischen Claude-Session** (ohne Verlauf aus Pass 0–4), wenn `docs/audit-claude.md` UND `docs/audit-gemini.md` auf `audit/ux-[QUARTAL]` vorliegen. Committe nach jedem Schritt und nach jedem Prüf-Block. Wird der Kontext knapp, stoppe nach einem vollständigen Block und nenne die nächste ID; ich antworte mit «weiter».

### Pass 5A: Zusammenführen (noch keine Urteile)
1. Prüfe zuerst per Skript die ID-Vollständigkeit beider Berichte: alle IDs im Anhang «Rohfunde» gegen alle IDs in Backlog und «Explizit entkräftet». Suche auch nach `FORTSETZUNG AB`: Steht danach keine Fortsetzung, fehlt ein Teil der Antwort. Übernimm fehlende IDs als offene Einzeltreffer.
   Fehlt der Rohfunde-Anhang im Gemini-Bericht, bitte mich zuerst darum. Habe ich ihn nicht mehr, prüfe ersatzweise die von Gemini genannte ID-Spanne auf Lücken und vermerke im Master-Bericht: «Vollständigkeit von Gemini nicht beweisbar».
2. Erstelle `docs/audit-master.md` (Deutsch, Schweizer «ss», Alltagssprache). Vergib Master-IDs mit Quartal (`UM-26Q4-001`, …) und eine Spalte `Quellen` (z. B. `UC-004 / UG-002`). Führe alles in einer gemeinsamen «Heute vs. Neu»-Tabelle zusammen.
3. Führe nur Funde mit gleicher Datei und gleicher Ursache zusammen; gleiches Thema genügt nicht. Bei unterschiedlicher Priorität gilt vorläufig die höhere.

### Pass 5B: Prüfen in Blöcken von höchstens 15 Funden (P0 zuerst)
Prüfe ALLE Funde mit derselben Skepsis, auch Doppeltreffer: Zwei Modelle können denselben Fehler machen. Jeder Fund erhält genau einen Status:
- `[VERIFIZIERT]`: Code gelesen, Nachweis `Dateipfad:Zeile` oder Skript-/Test-Ausgabe.
- `[ENTKRÄFTET]`: Gegenbeweis mit `Dateipfad:Zeile`; kommt unter «Explizit entkräftet».
- `[OFFEN – Gerätetest]`: am Code nicht entscheidbar. Schreibe einen kurzen Testschritt mit erwartetem Ergebnis für das 15-Minuten-Geräte-Gate (Guide 3).
- `[OFFEN – Entscheid]`: Die Absicht ist unklar. Der Punkt wird zur Challenge-Frage.
Rechne alle von Gemini als `[Wahrscheinlich]` markierten Kontrastpaare per Skript nach. Visuelle Funde belegst du mit dem Screenshot. Passe danach die Priorität an die reale Auswirkung an.

### Pass 5C: Abschluss
1. Führe die wichtigsten Challenge-Fragen (höchstens 5) und alle `[OFFEN – Entscheid]`-Punkte zusammen.
2. Liste alle `[OFFEN – Gerätetest]`-Punkte unter `## Offene Gerätetests` auf.
3. Gruppiere die verifizierten P0–P2-Punkte in 3–4 kleine PR-Pakete.
