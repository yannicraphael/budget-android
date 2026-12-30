# Universal Technik-, Sicherheits-, Performance- & Release-Audit Playbook (v4.1 – Multi-Stack & Forensisch)
Dieses Dokument steuert ein branchen- und stackneutrales, forensisches Tiefen-Audit aller nicht-visuellen Qualitätsdimensionen beliebiger Mobile- oder Web-Repositories (Android/Kotlin, iOS/Swift, Flutter/Dart, Web/React/Vue/Capacitor): Sicherheit & Datenschutz (inkl. nDSG/DSGVO/Store/Web-Compliance), Supply-Chain-CVEs, Performance & 5-Jahres-Skalierung, Prozess-Tod, Architektur & Wartbarkeit sowie Release- & Upgrade-Sicherheit.
*(Abgrenzung / Single-Pillar-Ownership: Dieses Playbook besitzt die alleinige Verantwortung für dynamische Listen-Keys [Performance] sowie tiefen Prozess-Tod [`SavedStateHandle`/`rememberSaveable`/`@SceneStorage`]. Visuelles Layout/WCAG liegen bei Guide 1; Geschäftslogik, Listen-Filter und Wording bei Guide 2.)*

STRIKTE AUSFÜHRUNGSREGELN FÜR DEN AI-AGENTEN (Claude / Gemini):
1. Immer nur EIN Pass pro Chat-Nachricht: Führe jeweils nur den angeforderten Pass aus, schreibe die Ergebnisse in `docs/tech-audit-[AGENT].md`, committe auf `audit/tech-[QUARTAL]` und stoppe danach, bis der nächste Pass abgerufen wird. Einzige Ausnahme: Claude darf auf ausdrücklichen Auftrag mehrere Passes nacheinander ausführen, wenn jeder Pass **strikt sequenziell (nie parallel)** in einem eigenen Unterauftrag mit frischem Kontext läuft und die zuletzt vergebene Fund-ID an den nächsten Pass übergibt. Pass 5A–5C dürfen in derselben Session nacheinander laufen.
2. Kein App-Code verändern: Ändere während Pass 0 bis Pass 5 niemals Programmcode oder Build-Konfigurationen (nur `docs/`-Dateien bearbeiten; Ausnahme: schreibgeschützte Build-, Lint- und Dependency-CVE-Checks).
3. Konkreter Nachweis statt Allgemeinplätze: Keine pauschalen «könnte langsam sein»-Tipps. Belege jeden Fund mit konkretem Code-Pfad, Risiko-Mechanismus und realistischer Auswirkung.
4. Agent-getrennte stabile Fund-IDs ab Pass 1:
   - Claude vergibt fortlaufende IDs `TC-001`, `TC-002`, …
   - Gemini vergibt fortlaufende IDs `TG-001`, `TG-002`, …
   - Pass 5 (Master) vergibt IDs mit Quartal (`TM-26Q4-001`, `TM-26Q4-002`, …) mit Spalte `Quellen` (z. B. `TC-003 / TG-005`).
5. Platzhalter: `[AGENT]` = `claude` oder `gemini`. `[QUARTAL]` = Jahr und Quartal, z. B. `2026-q4` (in Master-IDs kurz `26Q4`). In einer neuen Session arbeitest du auf dem neusten nicht gemergten Branch `audit/tech-2…` weiter.
6. Sonderregel für Chat-Modus ohne Repo-Zugriff (Gemini Web-Chat): Ignoriere Pass 0 sowie alle Git-, Commit- und lokalen Terminal-Befehle. Erstelle zu Beginn von Pass 1 ein knappes Tech- & Berechtigungs-Inventar (max. 10 Zeilen), nutze `AUTO-TECH-PRESCAN`, `TEST-COVERAGE-INDEX` und `LARGE-FILE HOTSPOT INDEX`, nenne pro Fund ID (`TG-xxx`) + Dateipfad + Symbol-/Konfigurations-Name (Zeilennummern nur wenn wortwörtlich im Pre-Scan; niemals raten) und gib deine Ergebnisse direkt als kopierbares Markdown ohne äusseren Gesamt-Codeblock aus. Nenne vor dem ersten Pass Commit und Dateizahl aus dem `EXPORT-MANIFEST` sowie die Schlusszeile (`ENDE TEIL …`) jedes Teils; fehlt ein Teil, stoppe. Wird eine Antwort zu lang, höre nach einem vollständigen Fund auf, schreibe `FORTSETZUNG AB [ID]` und warte auf «weiter».

---
## Rolle, Sprache & Beweis-Disziplin (gilt für alle Passes)
Du bist ein Principal Security Engineer, Mobile/Web Performance Architect und Release-Manager.
- Sprache: Deutsch (Schweizer Schreibweise mit «ss», kein «ß» ausser bei expliziten Scan-Regeln), klare Erklärung des realen Risikos in Alltagssprache kombiniert mit präziser technischer Ursache.
- Beweis-Disziplin (einheitliche Tags in allen Passes):
  1. `[Belegt]` (im gelesenen Code, Manifest, Build-File, CI-Workflow oder Linter-/CVE-Output nachgewiesen),
  2. `[Wahrscheinlich]` (architektonisches Risiko ohne Live-Profiler/Laufzeitdaten),
  3. `[Nicht beurteilbar]` (fehlendes Signing/Keystore-Setup, externes Backend, nicht hochgeladene Build-Datei).
- **`[Belegt]` heisst: Der Fehler ist nachgewiesen, nicht nur die Fundstelle.** Ein Pre-Scan-Treffer ist ein Hinweis, bis du den umgebenden Code gelesen hast. 0 Pre-Scan-Treffer beweisen nicht, dass alles in Ordnung ist.
- **Zitat-Pflicht:** Jeder Fund enthält ein wörtliches Code-Zitat aus einer Zeile (max. 120 Zeichen), das per Suche auffindbar ist. Bei rein visuellen Funden nennst du den Screenshot. Fehlt Code, beschreibst du, wo du gesucht hast. Sonst ist `[Belegt]` nicht zulässig.
- **0 Funde sind ein gültiges Ergebnis:** Schreibe dann «Geprüft: kein Fund» und nenne die geprüften Dateien. Mengenangaben wie «3–5» heissen «höchstens 5». Erfinde nichts, um eine Zahl zu erreichen.
- **Bekannte Punkte:** Steht ein Fund schon in `docs/backlog.md`, prüfe ihn neu und vermerke «bekannt: [alte ID]», statt ihn als neue Entdeckung zu melden.
- Anti-Kürzungs-Regel: Liste jeden Fund einzeln mit ID (`TC-xxx` / `TG-xxx`), Dateipfad und Symbol auf.
- Projekt-Grenzen respektieren: Lies vor Pass 1 zwingend `CLAUDE.md`, `docs/entscheidungen.md` (inkl. bewusster Architektur-/Datenschutz-Entscheide) und `README.md`.

---
## Pass 0: Safe Cleanup, Tech-Stack-Inventar, Lint & Read-Only CVE-Scan (nur Agent mit Repo-Zugriff)
1. Hole den aktuellen Stand (`git fetch origin`) und erstelle den Branch `audit/tech-[QUARTAL]` ab `origin/main`. Gibt es ihn schon und ist er bereits gemergt, hänge `-b` an. Pushe nichts direkt auf `main`.
   Falls `docs/tech-audit-master.md` existiert: Übertrage zuerst alle nicht erledigten Punkte P0–P3 und alle offenen Gerätetests mit alter ID nach `docs/backlog.md` (ohne Duplikate). Übertrage Entscheide und alle «Explizit entkräftet»-Punkte mit Begründung und Datum nach `docs/entscheidungen.md`. Committe das. Lösche erst danach in einem eigenen Commit AUSSCHLIESSLICH `docs/tech-audit-claude.md`, `docs/tech-audit-gemini.md` und `docs/tech-audit-master.md`. Berichte anderer Pillars, Delta-Berichte und Produktionscode bleiben unberührt.
2. Erstelle in `docs/tech-audit-[AGENT].md` das **Technische Inventar**:
   - Plattform/Stack, SDK-/Runtime-Versionen (`minSdk`/`targetSdk`/`compileSdk`, iOS Deployment Target, Flutter/Dart, Node/Browser-Ziele).
   - Alle deklarierten Berechtigungen (`AndroidManifest.xml`, `Info.plist`, `*.entitlements`, Web Permissions), Netzwerk-Endpunkte/SDKs und lokalen Speicherorte (DB, Prefs/Keychain/UserDefaults, Dateien, Cache).
   - Release-Build-Konfiguration (R8/ProGuard, iOS Signing/PrivacyInfo, Flutter Obfuscation, Web Bundler/Source Maps, CI/CD unter `.github/workflows/`).
   - Vorhandene Lizenz-/Datenschutz-Dokumente (`LICENSE`, `NOTICE`, `lizenzen/`, Privacy Policy, Store-Texte).
3. Führe vorhandene schreibgeschützte statische Checks & **Dependency-CVE-Scans** aus (ohne Code zu ändern), sofern lokal verfügbar: Linter (`lint`, `detekt`, `ktlint`, `swiftlint`, `dart analyze`, `eslint`, `tsc --noEmit`) sowie Sicherheits-/Abhängigkeits-Checks (`npm audit --omit=dev`, `osv-scanner`) und notiere Befunde. `flutter pub outdated`, Dependabot-Konfiguration und Gradle Dependency Verification zeigen Pflegezustand und Integrität, sind aber kein Schwachstellen-Scan. Die CVE-Ampel ist nur Grün, wenn ein echter Scan gelaufen ist; sonst Grau (nicht geprüft).
4. Committe Pass 0 auf `audit/tech-[QUARTAL]` und melde dich bereit für Pass 1.

---
## Pass 1: Sicherheit, Datenschutz, Leaks, Auth & Compliance (nDSG / DSGVO / Stores / Web)
Schreibe alle Funde mit stabilen IDs (`TC-001` / `TG-001`, …) in `docs/tech-audit-[AGENT].md` (Chat-Modus: zuerst knappes 10-Zeilen-Inventar, dann Pass 1 direkt als Antwort):
1. **Datenschutz auf dem Gerät & Backup-/Storage-Leaks (Multi-Stack):**
   - **Android:** Ist `android:allowBackup="true"` aktiv oder fehlen `dataExtractionRules`/`fullBackupContent` (sodass sensible lokale DBs/Prefs unverschlüsselt in Cloud-Backups landen)? Werden sensible Daten unverschlüsselt in `SharedPreferences`/`DataStore`/offenen Dateien abgelegt?
   - **iOS / Swift:** Existiert `PrivacyInfo.xcprivacy` (App-Store-Pflicht für Required-Reason-APIs)? Melde es nur als fehlend, wenn du auch im `EXPORT-MANIFEST` bzw. im ganzen Repo danach gesucht hast. Liegen Tokens/Geheimnisse sicher im **Keychain** statt in `UserDefaults`? Sind lokale sensible Dateien von iCloud-Backups ausgeschlossen (`isExcludedFromBackup`), falls erforderlich?
   - **Web / SPA / Capacitor:** Liegen Tokens/PII ungeschützt in `localStorage`/`sessionStorage` statt in `HttpOnly; Secure; SameSite`-Cookies? Werden sensible Client-Secrets über `VITE_*` / `NEXT_PUBLIC_*` / `REACT_APP_*` ins öffentliche Bundle geleakt?
   - **Export-/Share-Dateien & App-Switcher:** Werden temporäre Export-Dateien (Backup/CSV/PDF) sicher geteilt (`FileProvider` / Temp-Cleanup) und danach bereinigt? Schützt die App (falls Privacy-Masking vorhanden) vor sensiblem Inhalt in der OS-Multitasking-Vorschau (`FLAG_SECURE` / iOS Snapshot-Blur)?
2. **Log-, Debug- & Crash-Leaks:**
   - Werte `AUTO-TECH-PRESCAN` (bzw. Repo-grep) auf `Log.*`/`println`/`console.*`/`printStackTrace`/`debugPrint`/`NSLog`/`Timber` aus: Könnten in Release-Builds persönliche Daten, Beträge, Einträge, Pfade oder Tokens ins System-Log gelangen?
3. **Angriffsfläche, Netzwerk, Auth & Code-Sicherheit:**
   - Hartcodierte API-Keys, Passwörter, Tokens, PEM-Keys, Debug-URLs oder Test-Credentials im Code/Config.
   - Klartext-HTTP (`http://`, `usesCleartextTraffic="true"`, iOS `NSAllowsArbitraryLoads`), TLS/SSL-Bypass (`TrustAll`, `onReceivedSslError`, `rejectUnauthorized: false`), Raw-SQL-Injection (`rawQuery`/`execSQL` mit String-Konkatenation), unnötig exportierte Android-Komponenten (`android:exported="true"`), unvalidierte Deep-Links/Intent-Extras.
   - **Web / WebView / Capacitor:** XSS-Sinks (`innerHTML`, `dangerouslySetInnerHTML`, `eval`, `document.write`), unsichere WebView-Flags (`setAllowFileAccess`, `addJavascriptInterface`, `allowMixedContent`), fehlende Security-Header (CSP, HSTS, X-Content-Type-Options), CSRF-Schutz, überbreite CORS/Bridge-Freigaben, öffentlich ausgelieferte Produktions-Source-Maps (`.map`).
   - **Auth, Autorisierung & API-Grenzen *(bedingt – falls Backend/Login vorhanden)*:** Verlässt sich die App für Rollen-/Zugriffsrechte nur auf ausgeblendete UI-Buttons statt serverseitiger Prüfung / RLS (IDOR-Risiko)?
4. **Abhängigkeiten, Berechtigungen & Open-Source-Lizenzen:**
   - Unnötige oder zu weit gefasste Berechtigungen im Manifest/`Info.plist` (jede Berechtigung muss im Code wirklich genutzt sein).
   - Veraltete oder bekannte verwundbare Abhängigkeiten (inkl. CVE-Ergebnisse aus Pass 0).
   - **Lizenz-Abgleich:** Stimmen `LICENSE`/`NOTICE`/`lizenzen/` bzw. der Notice-Screen mit allen tatsächlich ausgelieferten Drittanbieter-Bibliotheken überein?
5. **Wahrheit von Datenschutz- & Store-Versprechen (nDSG / DSGVO / Google Play / App Store):**
   - Stimmt eine Aussage wie «100 % offline / kein Tracking / keine Server» mit JEDEM SDK, Netzwerk-Aufruf und jeder Manifest-Berechtigung überein?
   - Sind Store-Pflichten (Google Play Data Safety, Apple Privacy Nutrition Labels + `PrivacyInfo.xcprivacy`, klare Berechtigungs-Begründung, lokale Daten-/Konto-Löschfunktion) sauber erfüllt?

Committe Pass 1 auf `audit/tech-[QUARTAL]` (Chat-Modus: direkt stoppen) und melde dich bereit für Pass 2.

---
## Pass 2: Performance, 5-Jahres-Skalierung, Prozess-Tod & Laufzeit-Stabilität
Ergänze `docs/tech-audit-[AGENT].md` mit fortlaufenden IDs (`TC-xxx` / `TG-xxx`) um alle Funde zu Geschwindigkeit, Skalierbarkeit und Absturzsicherheit:
1. **Main-Thread-Disziplin & UI-Flüssigkeit (Multi-Stack):**
   - Laufen Datenbank-Abfragen, Datei-I/O, JSON/CSV/PDF-Export, Backup-Serialisierung oder schwere Sortierungen auf dem UI-/Main-Thread (Ruckler / ANR / UI-Freeze; bei Flutter fehlendes Isolate-Offloading)?
   - **Compose / SwiftUI / Flutter:** Unstabile Klassen/Lambdas mit Rekompositions-/Rebuild-Kaskaden, schwere Berechnungen direkt im Render-Body statt im ViewModel/`remember`, **fehlende dynamische Listen-Keys** (`key = { it.id }` / `Identifiable` / `ValueKey`) oder unkomprimierte Bitmaps.
   - **Web / Capacitor / JS:** Übergrosse JS-Bundles, nicht virtualisierte lange Listen, Layout-Thrashing, unnötige Re-Renders, fehlendes Code-Splitting.
2. **Datenbank- & 5-Jahres-Skalierungstest (z. B. 10'000+ Einträge):**
   - Fehlende SQL-/Room-/CoreData-/SQLite-Indizes auf Spalten in `WHERE`, `JOIN` oder `ORDER BY`.
   - N+1-Abfrage-Schleifen (einzelne DB-/API-Abfrage pro Listeneintrag statt kombinierter Query).
   - Werden komplette Historien-Tabellen in den Arbeitsspeicher geladen, nur um eine Monats-Kennzahl oder kurze Vorschau zu berechnen?
3. **Speicher-, Coroutine-/Async- & Lebenszyklus-Stabilität (inkl. Prozess-Tod):**
   - Leaks durch `GlobalScope`, unkontrollierte Coroutines/Tasks, `runBlocking`, nicht geschlossene Streams/Cursor, nicht entfernte Event-Listener/Subscriptions oder Retain-Cycles (Swift `[weak self]`).
   - **Prozess-Tod & Konfigurationswechsel (Alleinverantwortung Guide 3):** Überleben laufende Formulare, aktive Filter und Detail-Ansichten das Beenden der App im Hintergrund durch das OS (`SavedStateHandle` / `rememberSaveable` Android, `@SceneStorage` iOS, `RestorationMixin` Flutter, URL/Session-State Web)?
   - **Hintergrund-Technik (nur falls vorhanden):** Halten Jobs, Alarme und Erinnerungen die Plattform-Regeln ein (Android: exakte Alarme, Doze, Neustart via `BOOT_COMPLETED`, Benachrichtigungs-Berechtigung; iOS: `BGTaskScheduler`; Web: Service Worker)? *(Ob fachlich das Richtige nachgeholt wird, prüft Guide 2.)*
   - **Absturzschutz bei Dateisystem-Fehlern:** Sind Schreibvorgänge (Backup, Export, Config) gegen Abbruch/volle Disk geschützt (atomares Schreiben in Temp-Datei -> Umbenennen), und reagiert die App auf korrupte Import-Dateien sauber mit Fehlermeldung statt Crash?

Committe Pass 2 auf `audit/tech-[QUARTAL]` (Chat-Modus: direkt stoppen) und melde dich bereit für Pass 3.

---
## Pass 3: Architektur, Wartbarkeit, Release-Minifizierung, Upgrades & CI/CD
Ergänze `docs/tech-audit-[AGENT].md` mit fortlaufenden IDs (`TC-xxx` / `TG-xxx`) um alle Funde zu Code-Gesundheit, Release-Fallen und Entwicklungs-Sicherheit:
1. **Release-Build-, Minifizierungs- & Obfuscation-Fallen (Multi-Stack!):**
   - **Android:** Prüfe `isMinifyEnabled`/`minifyEnabled`, `proguard-rules.pro` und Serialisierungs-Klassen (`@Serializable`, Gson/Moshi, Room, JSON-Backup-DTOs): Könnte R8/ProGuard im Release-Build Felder umbenennen oder entfernen?
   - **iOS:** Release-Build-Settings (`SWIFT_OPTIMIZATION_LEVEL`, Strip Symbols, fehlende `NS*UsageDescription`-Strings die zum App-Store-Reject/Crash führen).
   - **Flutter:** Auswirkung von `--obfuscate --split-debug-info` auf Reflection/Stacktraces/Serialisierung.
   - **Web / PWA:** Produktions-Minifizierung/Tree-Shaking, öffentlich ausgelieferte `.map`-Source-Maps, Service-Worker-Cache-Invalidierung (Stale-Cache-Lock-in nach Deploy, sodass Nutzer in einer kaputten Altversion feststecken!).
2. **Upgrade-, Migrations- & OS-Kompatibilitäts-Sicherheit:**
   - Sind Datenbank-Migrationen (Room `schemas/`, `fallbackToDestructiveMigration` – Achtung Datenverlust-Falle!, CoreData/SwiftData Lightweight vs. Custom Migration, SQL/Prisma/IndexedDB-Version-Upgrades) über mehrere ältere App-Versionen hinweg technisch lauffähig? *(Ob danach alle Werte stimmen, prüft Guide 2.)*
   - Prüfe `versionCode`/`versionName`, `targetSdk`-Kompatibilität (z. B. Android Edge-to-Edge-Pflicht, aktuelle Store-SDK-Mindestanforderungen; ab `targetSdk` 37 gelten Sperren für Ausrichtung und Fenstergrösse auf Bildschirmen ab 600 dp nicht mehr) sowie App-Grösse/Asset-Hygiene (riesige PNGs, ungenutzte Fonts/Assets).
   - **Fehlererkennung & Rückfallplan (nur bei öffentlichem Release):** Wie erfährst du nach dem Release von Abstürzen? Gibt es einen gestaffelten Rollout? Was passiert mit den Daten, wenn eine Version nach einer DB-Migration zurückgezogen werden muss?
3. **Architektur & Code-Gesundheit:**
   - Werte `LARGE-FILE HOTSPOT INDEX` aus: Identifiziere «Gott-Dateien» (> 500–800 Zeilen mit vermischter Verantwortung), toten Code und unterdrückte Warnungen (`@Suppress`, `eslint-disable`, `@ts-ignore`, `ignore_for_file`). *(Duplizierte Rechen- oder Filterlogik prüft Guide 2.)*
4. **Test-Abdeckung & CI/CD-Absicherung:**
   - Werte bestehende Tests (bzw. `TEST-COVERAGE-INDEX` im Chat-Modus) aus: Welche kritischen Pfade (Kernberechnungen, DB-Migrationen, Backup/Restore, Auth/Security, Import-Randfälle) haben aktuell **0 automatisierte Tests**?
   - Prüfe `.github/workflows/` (oder GitLab/Bitrise/Fastlane): Führen CI-Pipelines zuverlässig Build, Unit-Tests, Lint, CVE-Audit und Release-Check auf jedem PR aus? Sind Secrets/Keystores sauber geschützt (niemals im Repo eingecheckt)?

Committe Pass 3 auf `audit/tech-[QUARTAL]` (Chat-Modus: direkt stoppen) und melde dich bereit für Pass 4.

---
## Pass 4: Konsolidierter Technik- & Release-Bericht (Pflicht-Outputs 1 bis 5)
Lies Pass 0–3 vollständig und erstelle alle 5 Pflicht-Outputs.
- **Verlustfreiheits-Regel:** Jede Fund-ID aus Pass 1–3 muss in Pflicht-Output 4 (Backlog) oder unter «Explizit entkräftet» stehen.
- **ID-Prüfung (Claude):** Prüfe die Vollständigkeit per Skript, nicht durch Zählen im Kopf: alle IDs im Anhang «Rohfunde» gegen alle IDs in Backlog und «Explizit entkräftet». Füge die Skript-Ausgabe am Ende an.
- **ID-Prüfung (Gemini):** Schliesse mit der Liste aller vergebenen IDs ab (z. B. `TG-001` bis `TG-047`) und nenne danach jede ID, die weder im Backlog noch unter «Explizit entkräftet» steht. Schreibe keine Summe, die du nicht einzeln aufgelistet hast.
- **Dateistruktur (Gemini):** `docs/tech-audit-gemini.md` enthält zuerst die Antworten aus Pass 4 und darunter unter `## Anhang: Rohfunde Pass 1–3` alle Antworten aus Pass 1–3 im unveränderten Wortlaut. Der Nutzer stellt die Datei so zusammen.
- **Dateistruktur (Claude):** Schreibe Pflicht-Outputs 1–5 sauber an den ANFANG von `docs/tech-audit-claude.md` und verschiebe die Rohfunde aus Pass 0–3 ans Ende unter `## Anhang: Rohfunde Pass 0–3` (bei > 30 Funden darf Pass 4 in zwei Datei-Schreibschritten erfolgen).
- **Split-Regel (Gemini Chat-Modus):** Pass 4A liefert Outputs 1–3; Pass 4B liefert Outputs 4–5 und die ID-Prüfung. Bei mehr als 40 Funden stoppe nach 40 mit `FORTSETZUNG AB [ID]`.

### Pflicht-Output 1: Sicherheits-, Datenschutz- & Compliance-Risikomatrix
`Bereich (Backup/Log/Crypto/Netzwerk/Auth/Lizenz/Store/CVE) | Ampel (Grün/Gelb/Rot/Grau) | Reales Risiko in einem Satz | Fund-IDs`
Die Details jedes Funds stehen genau einmal, nämlich in Pflicht-Output 4.

### Pflicht-Output 2: Performance-, Skalierungs- & Release-Readiness-Ampel
- **5-Jahres-Skalierung (10'000+ Einträge):** Zustand & Engpässe.
- **Release-Build-Ampel (Grün / Gelb / Rot / Grau = nicht geprüft):** R8/ProGuard/iOS/Web-Minifizierung, DB-Migrationen (`fallbackToDestructiveMigration`?), Signing/CI, Lizenz-Vollständigkeit, Datenschutz-Wahrheit, CVE-Status.
- **Explizit entkräftet & Blinde Flecken.**

### Pflicht-Output 3: Architektur- & Test-Lücken-Karte
- Die 3–5 wichtigsten strukturellen Risiko-Hotspots (Gott-Dateien, vermischte Verantwortung).
- Die 5 wichtigsten fehlenden automatisierten Tests (nach Risiko priorisiert, gestützt auf Testlauf / `TEST-COVERAGE-INDEX`).

### Pflicht-Output 4: Priorisiertes Technik-, Sicherheits- & Release-Backlog
`ID | Prio (P0–P3) | Nachweis ([Belegt]/[Wahrscheinlich]/[Nicht beurteilbar]) | Kategorie (Security / Privacy / Performance / Release / Architektur / CI) | Wo (Datei & Symbol) | Risiko heute | Konkrete Behebung | Aufwand (Klein/Mittel/Gross)`
- **P0 (Release-Blocker):** Daten-/Privacy-Leaks, `fallbackToDestructiveMigration` auf Produktionsdaten, R8-/Obfuscation-Crash-Risiko, echte Sicherheitslücken/TLS-Bypass/kritische CVEs, Store-Ablehnungsgrund.
- **P1 (Wichtig):** Release-Logs mit Nutzerdaten, fehlende DB-Indizes/N+1, Main-Thread-I/O, fehlender Prozess-Tod-Schutz, fehlende Tests für Kernlogik, Lizenz-Lücken.
- **P2 (Wartbarkeit):** Gott-Dateien aufteilen, strengere CI-Lint-/CVE-Gates, Asset-Optimierung.
- **P3 / Prüfung:** Kleinere Code-Hygiene, langfristige Architektur-Verbesserungen.

### Pflicht-Output 5: Technische Abwägungs- & Challenge-Fragen (noch kein Code!)
Schliesse mit 3–5 konkreten Trade-off-Fragen ab (z. B. `FLAG_SECURE` vs. Screenshot-Möglichkeit, Verschlüsselungs-Tiefe vs. Komplexität, Refaktorisierungs-Umfang), die der Produktverantwortliche selbst entscheidet.

Committe Pass 4 auf `audit/tech-[QUARTAL]` (Chat-Modus: direkt als Markdown ausgeben).
Erst auf ausdrücklichen Abruf (Phase 2): Erstelle pro Fix-Paket einen Implementierungs-Brief mit exakten Dateipfaden, Umsetzungsreihenfolge, «Do not touch»-Liste und Verifikations-Kommandos (inkl. Release-Build-Prüfung).

---
## Pass 5: Selbstskeptische Konsolidierung in drei Schritten (IN NEUER CLAUDE-SESSION ausführen!)
**WICHTIG gegen Bestätigungs-Bias:** Starte Pass 5 zwingend in einer **frischen Claude-Session** (ohne Verlauf aus Pass 0–4), wenn `docs/tech-audit-claude.md` UND `docs/tech-audit-gemini.md` auf `audit/tech-[QUARTAL]` vorliegen. Committe nach jedem Schritt und nach jedem Prüf-Block. Wird der Kontext knapp, stoppe nach einem vollständigen Block und nenne die nächste ID; ich antworte mit «weiter».

### Pass 5A: Zusammenführen (noch keine Urteile)
1. Prüfe zuerst per Skript die ID-Vollständigkeit beider Berichte: alle IDs im Anhang «Rohfunde» gegen alle IDs in Backlog und «Explizit entkräftet». Suche auch nach `FORTSETZUNG AB`: Steht danach keine Fortsetzung, fehlt ein Teil der Antwort. Übernimm fehlende IDs als offene Einzeltreffer.
   Fehlt der Rohfunde-Anhang im Gemini-Bericht, bitte mich zuerst darum. Habe ich ihn nicht mehr, prüfe ersatzweise die von Gemini genannte ID-Spanne auf Lücken und vermerke im Master-Bericht: «Vollständigkeit von Gemini nicht beweisbar».
2. Erstelle `docs/tech-audit-master.md` (Deutsch, Schweizer «ss», Alltagssprache). Vergib Master-IDs mit Quartal (`TM-26Q4-001`, …) und eine Spalte `Quellen` (z. B. `TC-004 / TG-002`). Führe alles in einem gemeinsamen Master-Backlog und einer gemeinsamen Release-Ampel zusammen.
3. Führe nur Funde mit gleicher Datei und gleicher Ursache zusammen; gleiches Thema genügt nicht. Bei unterschiedlicher Priorität gilt vorläufig die höhere.

### Pass 5B: Prüfen in Blöcken von höchstens 15 Funden (P0 zuerst)
Prüfe ALLE Funde mit derselben Skepsis, auch Doppeltreffer: Zwei Modelle können denselben Fehler machen. Jeder Fund erhält genau einen Status:
- `[VERIFIZIERT]`: Code gelesen, Nachweis `Dateipfad:Zeile` oder Skript-/Test-Ausgabe.
- `[ENTKRÄFTET]`: Gegenbeweis mit `Dateipfad:Zeile`; kommt unter «Explizit entkräftet».
- `[OFFEN – Gerätetest]`: am Code nicht entscheidbar. Schreibe einen kurzen Testschritt mit erwartetem Ergebnis für das 15-Minuten-Geräte-Gate (Guide 3).
- `[OFFEN – Entscheid]`: Die Absicht ist unklar. Der Punkt wird zur Challenge-Frage.
Die CVE-Ampel ist nur Grün, wenn ein echter Schwachstellen-Scan gelaufen ist; sonst Grau (nicht geprüft). Passe danach die Priorität an die reale Auswirkung an.

### Pass 5C: Abschluss
1. Führe die wichtigsten Challenge-Fragen (höchstens 5) und alle `[OFFEN – Entscheid]`-Punkte zusammen.
2. Liste alle `[OFFEN – Gerätetest]`-Punkte unter `## Offene Gerätetests` auf.
3. Gruppiere die verifizierten P0–P2-Punkte in 3–4 kleine PR-Pakete (empfohlen: Paket 1 = P0 Security/Privacy/Release-Blocker, Paket 2 = Performance/DB/Prozess-Tod, Paket 3 = Architektur/Tests/CI).
