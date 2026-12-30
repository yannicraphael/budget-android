# Audit SpendSense (Claude)

Grundlage: `docs/vorlagen/audit-playbook.md`. Branch `audit/full-review`, App-Stand `main` bei Commit `04ec297` (Pull Request 141). Während Pass 0 bis 5 wird kein App-Code geändert.

Kennzeichen: `[Belegt]`, `[Wahrscheinlich / abgeleitet]`, `[Nicht beurteilbar]`.

## Stand

| Pass | Inhalt | Stand |
|---|---|---|
| 0 | Aufräumen, Branch vorbereiten | erledigt am 30.12.2026 |
| 1 | Layout, Geometrie, Design-System, 384 dp und 130 % Schrift | erledigt am 30.12.2026 |
| 2 | Daten, Rechenlogik, States, Privacy-Masking | erledigt am 30.12.2026 |
| 3 | Typografie, Copy, Sprachen, Alltags-Flows | erledigt am 30.12.2026 |
| 4 | Konsolidierte Pflicht-Outputs 1 bis 5 | erledigt am 30.12.2026 |

## Grundlagen-Dateien (Pass 0)

| Datei | Stand |
|---|---|
| `CLAUDE.md` | vorhanden |
| `docs/ui-standards.md` | vorhanden, aber nur allgemeine Standards |
| `docs/entscheidungen.md` | vorhanden, am 30.12.2026 ergänzt |
| `docs/backlog.md` | vorhanden |
| `docs/quellen.md`, `docs/icon.svg`, `docs/backlog-erledigt.md` | gibt es in diesem Repo nicht |
| Ordner `assets/`, `lizenzen/` | gibt es in diesem Repo nicht; Lizenztexte liegen unter `app/src/main/assets/` |

Hinweis für Pass 1: Die verbotenen Bausteine (`OutlinedTextField`, `AlertDialog`, `DatePickerDialog`, `composable(…)`, «›» im Text), die Farbregeln und die Schrift Inter stehen in `CLAUDE.md`, nicht in `docs/ui-standards.md`. Geprüft wird darum gegen beide Dateien.

---

**Inhalt:** Pflicht-Output 1 Audit, 2 priorisiertes Backlog, 3 Entwürfe, 4 Ideen, 5 offene Fragen an Yannic.

---

# Pflicht-Output 1: UI/UX-Audit

**Gesamturteil:** SpendSense ist aufgeräumt, rechnet im Normalfall richtig und ist im Alltag schnell. Alle drei Durchgänge zusammen ergeben **546 Einzelstellen: 0 Blocker, 59 Major, 487 Minor**. Viele Minor-Zeilen sind dieselbe Ursache an mehreren Orten. Vier Dinge gehören zuerst behoben: zwei Lücken in der App-Sperre, lesbare Beträge trotz «Beträge verbergen» und der rückwirkende Bitcoin-Sparplan. Das vollständige Backlog steht in Pflicht-Output 2.

**Pass 1 in Kürze:** 250 Einzelstellen, davon 0 Blocker, 30 Major und 220 Minor. Viele Minor-Zeilen sind dieselbe Ursache an mehreren Orten, wegen der Anti-Kürzungs-Regel ist jeder Ort einzeln aufgeführt. Alle Zeilennummern wurden gegen den Code dieses Branches geprüft.

**Pass 2 in Kürze:** 196 Einzelstellen, davon 0 Blocker, 25 Major und 171 Minor (Tabellen N, S, V, U, D). Die wichtigsten Funde: der Bitcoin-Sparplan rechnet einen neuen Betrag rückwirkend, Lohn und Kontostand sind trotz «Beträge verbergen» in mehreren Fenstern lesbar, und eine beschädigte Sicherung kann die App lahmlegen.

**Pass 3 in Kürze:** 100 Einzelstellen, davon 0 Blocker, 4 Major und 96 Minor (Tabelle C ab C-25, Tabellen Q, J, F). Die wichtigsten Funde: die App-Sperre lässt sich in zwei Fällen umgehen (offenes Eingabefenster, Neuaufbau durch Android), das Feld für den Bitpanda-Schlüssel heisst auf Englisch «Spanner», und «Heute nochmals» verwirft ungespeicherte Änderungen ohne Rückfrage.

Pfade ohne Anfang gelten ab `app/src/main/java/ch/privat/budget/ui/`. Beispiel: `screens/OverviewScreen.kt:435` ist `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`, Zeile 435.

**So wurde gemessen:** Test-Suite des Projekts auf GitHub Actions (Lauf 52701886285, grün) samt Layout-Bericht. Dazu 276 echte App-Bilder aus Robolectric mit erfundenen Beträgen (Läufe 52703211930 und 52705274153): alle Seiten und 41 Eingabefenster bei 384 dp hell, dunkel und mit 130 % Schrift. Der Bild-Test lag nur auf einem vorübergehenden Zweig, App-Code wurde nicht geändert.

**So wurde in Pass 2 geprüft:** Jede Rechen-, Daten- und Anzeigedatei gelesen, dazu ein vorübergehender Test auf GitHub Actions (Lauf 52707395387, grün), der Verdachtsfälle mit erfundenen Beträgen nachrechnet. «Test» in den Tabellen meint diesen Lauf. Er lag nur auf dem Testzweig und ist dort wieder entfernt.

**So wurde in Pass 3 geprüft:** Ein Skript hat das ganze Repository nach dem Eszett durchsucht und alle 1050 Texte in drei Sprachen verglichen (fehlend, ungenutzt, doppelt, Platzhalter, Satzzeichen). Danach wurden alle Texte einzeln gelesen und die Alltags-Abläufe im Code durchgespielt. Ein vorübergehender Test auf GitHub Actions (Lauf 52714213675, grün) prüfte die Verdachtsfälle zur Übersetzung und zur App-Sperre, er ist wieder entfernt.

## Stärken

- **Klares Denkmodell:** vier Bereiche, eine Hauptzahl je Bereich, überall derselbe nachtblaue Kopf mit hellem Blatt. «Frei bis zum Lohn» beantwortet die wichtigste Alltagsfrage auf den ersten Blick. [Belegt]
- **Ruhige kleine Reaktionen:** kurze Bewegungen ohne Federn (`theme/Tokens.kt`, `Motion`), Vibration beim Speichern, «Rückgängig» statt Rückfragen. [Belegt]
- **Einheitliches Gerüst:** Alle Unterseiten laufen über `page(…)`, `SubPage`/`SubListPage` und `FormPage`, alle 41 Eingabefenster über dieselbe Form. [Belegt]
- **Keine verbotenen Bausteine:** `OutlinedTextField`, `AlertDialog` und `DatePickerDialog` kommen null Mal vor, `composable(…)` nur in `page(…)` selbst (`BudgetApp.kt:695`), «›» nur in Kommentaren. [Belegt]
- **384 dp bei normaler Schrift:** Der Layout-Bericht meldet bei Yannics Handybreite kein Problem, in den Bildern bleiben wenige Stellen (Tabelle L). [Belegt]
- **Gut lesbar:** Schrift und Nebentext erreichen auf Weiss und Blattgrau mindestens 4.5, auf Nachtblau mindestens 6.2. [Belegt]
- **Dunkelmodus:** gleiche Ordnung wie im Hellmodus, keine hellen Flecken, keine unlesbaren Stellen in den Bildern. [Belegt]
- **Beträge bündig:** gleich breite Ziffern, Beträge stehen in Listen sauber untereinander. [Belegt]
- **Rückerstattungen grau, eigener Anteil gross:** in allen Bildern nach Regel. [Belegt]
- **Keine verschachtelten Scroll-Bereiche:** alle Scroll-Stellen im Code geprüft, keine Absturzgefahr gefunden. [Belegt]
- **Beträge ohne Rundungsfehler:** gespeichert und summiert wird in ganzen Rappen und Satoshi, Kommazahlen kommen nur bei Kursen und Prozenten vor. [Belegt]
- **Aufteilungen ergeben immer 100 %** (`app/src/main/java/ch/privat/budget/util/Shares.kt`). [Belegt]
- **Sicherung vollständig:** alle 11 Tabellen mit allen Spalten, zuerst gelesen und geprüft, dann in einem Schritt ersetzt. Scheitert das Einlesen, bleiben die alten Daten. [Belegt]
- **Alte Datenbanken bleiben lesbar:** Schemas 1 bis 22 liegen vollständig vor, `MigrationTest` prüft jede. [Belegt]
- **Unlesbare Monate bei Sparzielen und Fixkosten** aus einer beschädigten Sicherung werden überlesen, ohne Absturz (Test). [Belegt]
- **«Rückgängig» beim Löschen** von Buchung, Bitcoin-Kauf, Übertrag, Sparziel, Anlass, Favorit und Fixkost. [Belegt]
- **«Neue Buchung» gegen Doppeltippen geschützt** (`screens/EditBookingScreen.kt:419`) und behält Eingaben bei einem Neuaufbau. [Belegt]
- **Leere Seiten erklärt:** Buchungen, Suche, Budgets, Anlässe, Fixkosten, Rückzahlungen und Auswertung haben einen passenden Text. [Belegt]
- **Mitteilungen ohne Beträge und Namen**, Meldungen nach dem Speichern verbergen Beträge. [Belegt]
- **Kein Eszett in App-Code und Texten:** 0 Treffer. Ausserhalb der App kommt es nur dort vor, wo die Regel selbst beschrieben ist (`CLAUDE.md`, `docs/entscheidungen.md:134`, Playbook, `LangTest`). [Belegt]
- **Übersetzungen vollständig:** 1050 Texte in Deutsch, Englisch und Spanisch, keiner fehlt, keiner ist ungenutzt oder doppelt, alle Platzhalter stimmen überein. `LangTest` sichert das bei jedem Bau. [Belegt]
- **Spanisch durchgehend mit «tú»** und mexikanischen Wörtern, Englisch britisch. [Belegt]
- **Texte knapp:** in der App selbst keine «Tippe …»-Anleitung (Ausnahme: eine Mitteilung, Tabelle C). [Belegt]
- **«So wird gerechnet»** steht bei Budgets, Jahresübersicht, Projektion und Mein Plan, «Frei bis zum Lohn» und «Gespart» lassen sich aufklappen. [Belegt]
- **Kurze Wege:** siehe Tabelle der Tipps unter «Flow und Interaktion». [Belegt]
- **Zurück ohne Datenverlust:** Buchung und Fixkost fragen nach, wenn etwas geändert wurde. Gewählter Monat und Suche bleiben nach dem Bearbeiten stehen. [Belegt]
- **Jahreswechsel stimmig:** Der Dezember läuft bis zum Tag vor dem Januarlohn, alle Seiten rechnen mit demselben Zeitraum. [Belegt]

## Mängel und Reibung

Jeder Fund einzeln, mit Einstufung (Blocker, Major, Minor), Kennzeichen, Dateipfad und Zeile.

### Pro Seite

Zugeordnet nach der Datei, in der der Fund liegt. Fett sind die Major-Funde. Jede Nummer steht unten in den Tabellen mit Zeile und Vorschlag.

| Seite | Kurzurteil | Major | Minor | Funde |
|---|---|---|---|---|
| Übersicht | Stärkste Seite der App. Schwach sind der Kopf bei grosser Schrift und die goldene Warnzeile. | 8 | 57 | **G-01**, **G-02**, G-18, G-19, **T-04**, **T-10**, T-11, T-12, T-13, R-01, R-02, R-03, R-04, P-01, P-02, P-03, P-04, P-05, P-06, P-07, B-09, B-32, C-05, C-06, C-17, C-26, C-43, C-60, Q-03, Q-05, Q-09, J-01, J-02, J-03, J-04, J-05, J-06, **H-01**, **H-02**, **H-03**, H-04, H-10, H-11, X-02, X-03, X-04, X-05, X-06, X-07, N-17, S-06, V-58, V-62, V-63, V-64, V-65, V-66, U-44, A-14, A-19, F-11, F-12, F-13, N-07, **S-02** |
| Buchungen, Suche und Filter | Übersichtlich. Der Filter schweigt bei ungültigen Eingaben. | 2 | 20 | **T-09**, T-23, R-11, R-12, P-10, C-09, C-24, C-31, X-16, X-17, V-32, A-10, A-11, **G-06**, C-16, Q-06, K-11, S-12, S-13, V-29, V-30, V-31 |
| Lohnmonat und Vermögen | Inhaltlich dicht, aber geordnet. Vieles ist antippbar, ohne es zu zeigen. | 5 | 60 | **G-07**, **G-08**, **G-09**, G-14, G-20, G-21, **T-03**, T-14, T-15, T-16, **T-17**, T-18, T-19, T-20, R-05, R-06, R-07, R-08, R-23, P-08, P-09, B-04, B-05, B-06, B-10, B-11, B-12, B-31, B-35, B-36, B-37, C-04, C-07, C-08, C-11, C-14, C-44, C-54, J-28, J-29, J-30, J-31, J-32, X-08, X-09, X-10, X-11, X-12, X-13, X-14, X-15, N-19, N-20, V-68, V-69, V-70, V-73, V-74, V-75, A-04, A-05, A-06, A-07, A-08, A-09 |
| Kategorie-Seite | Gut, nur Kleinigkeiten. | 0 | 5 | C-15, C-18, C-35, J-20, K-06 |
| Auswertung und Diagramme | Klar. Legende und blasse Säulen verbessern. | 1 | 15 | P-12, C-34, C-50, **T-08**, P-14, P-15, B-39, J-18, K-05, H-08, H-09, N-22, V-79, V-80, V-81, A-20 |
| Erfassen und Bearbeiten | Schnell und gut geschützt. «Heute nochmals» und «Überspringen» sind die Ausnahmen. | 5 | 47 | **L-01**, L-05, G-12, T-27, T-28, R-14, R-15, R-16, B-15, B-34, C-10, C-36, Q-07, Q-08, K-08, K-09, N-09, N-16, S-09, S-11, **V-09**, **V-10**, **V-11**, V-20, V-21, V-22, V-23, V-24, V-25, V-26, V-33, V-34, V-35, V-36, V-37, V-38, V-39, V-40, V-41, U-08, U-24, U-25, U-47, U-49, A-15, E-01, E-02, **F-02**, F-07, F-10, V-61, U-45 |
| Kategorien und Budgets | Funktioniert gut, Zeilen teils zu niedrig. | 1 | 28 | L-10, **T-02**, T-30, T-31, R-13, R-17, R-18, R-19, R-20, R-21, R-22, P-16, P-17, B-01, C-42, C-51, C-52, C-53, J-16, J-17, V-28, V-42, V-43, V-76, U-19, U-26, U-32, A-13, A-16 |
| Mein Plan | Ruhig und verständlich, kleine Wortunterschiede. | 0 | 16 | L-09, G-23, C-13, C-41, C-45, C-46, C-55, J-21, J-22, J-23, J-24, X-20, V-47, V-71, U-21, U-36 |
| Sparprojektion, Fixkost, Lohn, Sparplan | Viele Fenster in einer Datei. Hier liegen die meisten lesbaren Beträge und die verlorenen Eingaben. | 9 | 50 | L-11, **G-04**, P-21, P-22, B-13, B-25, B-30, C-12, C-25, J-25, J-26, J-27, K-10, **H-05**, H-06, X-18, X-19, **N-02**, N-23, N-24, N-25, **V-05**, **V-06**, **V-07**, **V-08**, V-16, V-17, V-18, V-19, V-48, V-49, V-50, V-51, V-52, V-53, V-54, V-55, V-56, V-57, V-82, **U-01**, **U-05**, U-18, U-22, U-23, U-37, U-38, U-39, U-40, U-41, U-42, U-43, A-18, E-03, E-06, E-07, B-19, J-19, S-08 |
| Jahresübersicht | Gute Zahlen, aber die kleinsten Tippflächen der App. | 2 | 15 | G-16, **T-01**, T-21, T-22, P-11, B-40, C-27, C-56, C-57, C-58, C-59, Q-11, Q-12, J-34, H-12, **A-02**, A-03 |
| Sparziele | Gut, Begriffe und «Rückgängig» uneinheitlich. | 1 | 16 | L-08, G-22, B-07, B-08, C-37, C-38, C-39, K-04, S-07, **V-12**, V-27, V-44, V-45, V-77, U-20, U-33, U-34 |
| Anlässe | Gut, alte Feldnamen im Text. | 0 | 7 | P-20, C-23, C-32, C-33, V-46, V-78, U-35 |
| Offene Rückzahlungen | Gut. | 0 | 1 | C-21 |
| Konten abgleichen, Sparkonto | Kontostand trotz «Beträge verbergen» lesbar. | 4 | 13 | L-06, L-07, C-48, J-13, J-14, **V-01**, **V-02**, V-14, V-15, U-27, U-28, C-22, C-49, **V-03**, **V-04**, U-29, U-30 |
| Bitcoin | Klar. Schlüsselfeld falsch übersetzt. | 2 | 10 | C-63, J-15, N-18, V-67, N-29, S-15, **V-13**, V-59, V-60, U-31, **Q-01**, U-46 |
| Einstellungen | Vollständig, aber lang. Knöpfe und Abstände uneinheitlich. | 2 | 24 | **L-02**, **L-03**, G-13, G-15, T-29, P-19, B-02, B-03, B-14, B-18, B-20, B-21, B-22, B-23, B-29, C-02, C-03, C-62, J-33, K-07, A-17, E-04, F-05, C-19, C-20, S-14 |
| Ersteinrichtung | Nur im Code beurteilt. | 0 | 10 | B-16, B-17, B-24, C-29, C-47, N-26, N-27, N-28, S-16, E-05 |
| Sperrbildschirm | Schön, liegt aber nicht über allem. | 0 | 6 | R-24, R-25, H-07, X-21, E-08, F-06 |
| Mitteilungen | Ohne Beträge und Namen, gut. | 0 | 2 | C-30, J-07 |
| Gemeinsame Bausteine | Eine Korrektur hier wirkt auf vielen Seiten. | 9 | 30 | C-28, **F-01**, **F-03**, Q-02, L-04, **G-03**, **G-05**, G-10, G-11, **G-17**, T-24, T-25, T-26, P-18, Q-04, K-13, X-01, U-09, U-48, F-04, A-12, **T-05**, **T-06**, **T-07**, R-09, R-10, P-13, B-26, B-27, B-28, B-33, B-38, Q-10, **A-01**, K-02, K-01, K-03, K-12, C-01 |
| Rechnen, Daten, Kurse, Sicherung | Im Normalfall richtig, Fehler nur in Sonderfällen und beim Sparplan. | 8 | 55 | C-40, C-61, J-08, J-09, J-10, J-11, J-12, **N-04**, N-05, N-06, N-12, N-21, **S-01**, S-03, S-04, S-05, S-17, V-72, **U-02**, **U-03**, **U-04**, U-06, U-07, U-10, U-11, U-12, U-13, U-14, U-15, U-16, U-17, D-09, D-10, D-12, D-13, D-14, F-08, F-09, F-14, **D-01**, D-02, D-03, D-04, D-05, D-06, D-07, D-08, D-11, S-10, S-18, S-19, N-15, N-31, **N-01**, N-10, N-11, N-30, Q-13, **N-03**, N-13, N-14, N-08, D-15 |

### Layout und Geometrie

#### Bilder bei 384 dp, normale Schrift

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| L-01 | Major | [Belegt] | `screens/EditBookingScreen.kt:862` | Aufgeteilte Buchung: «Zweite Kategorie» steht als «Zweite Ka…» da, obwohl rechts davon die halbe Zeile leer ist. Text und Leerraum (Zeile 865) teilen sich den Platz je zur Hälfte. | Leerraum weglassen, Text darf die ganze freie Breite nutzen. |
| L-02 | Major | [Belegt] | `screens/SettingsScreen.kt:102` | «App-Sperre»: Der Erklärtext läuft ohne Abstand bis an den Schalter. | 16 dp Abstand vor dem Schalter. |
| L-03 | Major | [Belegt] | `screens/SettingsScreen.kt:242` | «Mit Passwort schützen»: Der Erklärtext stösst an den Schalter, bei 130 % berühren sich beide. | 16 dp Abstand vor dem Schalter. |
| L-04 | Minor | [Belegt] | `components/Form.kt:285` | «Alle/Weniger» in der Kategorie-Karte endet 8 dp vor dem Rand, an dem die Kacheln darunter enden: wirkt versetzt. | Rechts bündig mit den Kacheln, Tippfläche nach links und oben vergrössern. |
| L-05 | Minor | [Belegt] | `screens/EditBookingScreen.kt:668` | «Nicht aufteilen» endet 8 dp vor dem Rand der Zeilen darunter: wirkt versetzt. | Rechts bündig setzen. |
| L-06 | Minor | [Belegt] | `screens/BalanceDialog.kt:52` | Kontostand anpassen: Die Hilfszeile unter dem Feld ist immer reserviert, auch wenn nichts darin steht. Dadurch ist der Abstand unter dem Feld grösser als in anderen Fenstern. | Hilfszeile nur anlegen, wenn sie Text hat (`null` übergeben). |
| L-07 | Minor | [Belegt] | `screens/BalanceDialog.kt:98` | Zweites Betragsfenster in derselben Datei: gleiche leere Hilfszeile, zu grosser Abstand. | Wie oben. |
| L-08 | Minor | [Belegt] | `screens/Goals.kt:337` | Sparziel «Einzahlen»: gleiche leere Hilfszeile, zu grosser Abstand. | Wie oben. |
| L-09 | Minor | [Belegt] | `screens/PlanScreen.kt:266` | Sparziel pro Monat: gleiche leere Hilfszeile, zu grosser Abstand. | Wie oben. |
| L-10 | Minor | [Belegt] | `screens/CategoriesScreen.kt:438` | Kategorie bearbeiten, Feld Budget: gleiche leere Hilfszeile, zu grosser Abstand. | Wie oben. |
| L-11 | Minor | [Belegt] | `screens/ProjectionScreen.kt:624` | Sparprojektion: Die Achsenbeschriftung («0») liegt mit ihrem hellen Feld über dem Anfang der Kurven. | Beschriftung links neben die Kurven setzen, wie im Diagramm der Auswertung (`Charts.kt:163`). |

#### Bilder bei 130 % Schrift

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| G-01 | Major | [Belegt] | `screens/OverviewScreen.kt:435` | Übersicht, Karte Konten: Beim Lohnkonto ist die letzte Ziffer des Betrags abgeschnitten («21'035.0»). Ein Betrag, der falsch gelesen werden kann. | Betrag mit `FitText` verkleinern statt abschneiden. |
| G-02 | Major | [Belegt] | `screens/OverviewScreen.kt:209` | Übersicht, goldene Zeile «… gespart im Dezember erwartet»: Der Text nimmt die ganze Breite, der Pfeil schrumpft zu einem Punkt. | Text mit `weight(1f, fill = false)`, Pfeil behält seine Grösse. |
| G-03 | Major | [Belegt] | `components/Form.kt:174` | Umschalter schneiden ab, ohne Auslassungszeichen. Sichtbar im Filter («Ausgabe», «Einnahm»), Aufruf `BookingFilter.kt:222`. | Schrift im Umschalter bei Bedarf verkleinern (`FitText`). |
| G-04 | Major | [Belegt] | `screens/ProjectionScreen.kt:911` | Fixkost bearbeiten: Umschalter zeigt «Karte / Lastschri» (Ursache wie eben, `Form.kt:174`). | Wie oben, oder kürzer «Karte / LSV». |
| G-05 | Major | [Belegt] | `components/Form.kt:323` | Fixkost, Kategorie und Monatslohn: Der Wert bei «Gilt ab» ist abgeschnitten («Ja…», «Jan…»). Man sieht nicht, ab wann der Betrag gilt. | Wert bei Platzmangel auf eine zweite Zeile. |
| G-06 | Major | [Belegt] | `screens/BookingFilter.kt:125` | Filter: Kopf- und Zeilenwerte verlieren Text, «Zeitraum» zeigt «30. Dez. – 12. Jan. 20…» (gekürzt in `Form.kt:324`). | Wert zweizeilig, wie oben. |
| G-07 | Major | [Belegt] | `screens/SavingsScreen.kt:717` | Lohnmonat, Fixkosten: «Bezahlt 429.00 statt …» lässt genau den geplanten Betrag weg, über den man entscheiden soll. | Diese Zeile darf zweizeilig werden. |
| G-08 | Major | [Belegt] | `screens/SavingsScreen.kt:645` | Vermögen, Aufteilung im Kopf: Betrag und Prozent kleben zusammen («21'235.03 89 %»), weil die Prozentspalte (Zeile 648) fest 52 dp breit ist. | Spalte so breit wie der Inhalt, mindestens 52 dp, plus 12 dp Abstand. |
| G-09 | Major | [Belegt] | `screens/SavingsScreen.kt:529` | Lohnmonat, Kopf: «Bitcoin gekauft» wird zu «Bitcoin», das zweite Wort fehlt ohne Hinweis. | Zwei Zeilen erlauben. |
| G-10 | Minor | [Belegt] | `components/Form.kt:253` | Kategorie-Kachel: «Kranken / kasse & Ge…» bricht mitten im Wort ohne Trennstrich. | Trennung mit Strich erlauben oder Schrift verkleinern. |
| G-11 | Minor | [Belegt] | `components/Form.kt:484` | Fenster «Einzahlen»: Zweitknopf bricht als «Übersprin-gen». | Text einzeilig, Schrift bei Bedarf verkleinern. |
| G-12 | Minor | [Belegt] | `screens/EditBookingScreen.kt:861` | Aufgeteilte Buchung: auch gewählte Kategorien werden unlesbar kurz («Lebensmit…», «Zweite …»). | Mit L-01 gelöst. |
| G-13 | Minor | [Belegt] | `screens/SettingsScreen.kt:226` | Einstellungen: «Letzte Sicherung von Hand: noch / nie» bricht im Wert. | Wert auf eigene Zeile. |
| G-14 | Minor | [Belegt] | `screens/SavingsScreen.kt:307` | Lohnmonat: «Alle Monats-budgets» wird getrennt, weil der Betrag daneben viel Platz braucht. | «Alle zusammen» oder Betrag darunter. |
| G-15 | Minor | [Belegt] | `screens/SettingsScreen.kt:400` | Einstellungen: Der Pfeil berührt den Untertitel («Monats- oder ›»), es fehlt der Abstand von 6 dp. | `padding(start = 6.dp)` wie in den anderen Zeilen. |
| G-16 | Minor | [Belegt] | `screens/YearScreen.kt:196` | Jahresübersicht, Kopf: «Bis Ende November gebucht: CHF / 5'560.53» bricht zwischen Währung und Betrag. | Geschütztes Leerzeichen zwischen «CHF» und Betrag, wie in `OverviewScreen.kt:429`. |
| G-17 | Major | [Belegt] | `components/Form.kt:253` | Einnahme erfassen: Kacheln brechen als «Rückerstattu / ng» und «Nebeneinkü / nfte», ohne Trennstrich. | Trennstriche erlauben (`Hyphens.Auto`) oder Schrift bei Bedarf verkleinern. |
| G-18 | Minor | [Belegt] | `screens/OverviewScreen.kt:729` | Layout-Bericht: «Vorerfasste Buchungen (1)» auf zwei Zeilen, der Betrag bleibt einzeilig. | Lesbar, so lassen oder «Vorerfasst». |
| G-19 | Minor | [Belegt] | `screens/OverviewScreen.kt:724` | Im Bild: «Fixkosten bis dahin (2)» auf zwei Zeilen. | Lesbar, so lassen. |
| G-20 | Minor | [Belegt] | `screens/SavingsScreen.kt:813` | Layout-Bericht: «Fixkosten, noch offen (1)» auf zwei Zeilen. | Lesbar, so lassen. |
| G-21 | Minor | [Belegt] | `screens/SavingsScreen.kt:846` | Layout-Bericht: «Am 21. Jan. 2027, erwartet» auf zwei Zeilen. | Lesbar, so lassen. |
| G-22 | Minor | [Belegt] | `screens/Goals.kt:227` | Layout-Bericht: «Liegt auf dem Sparkonto» auf zwei Zeilen. | «Auf dem Sparkonto». |
| G-23 | Minor | [Belegt] | `screens/PlanScreen.kt:185` | Layout-Bericht: «Summe deiner Budgets pro Monat» auf zwei Zeilen. | «Budgets pro Monat». |

#### Tippflächen unter 48 dp

Gemessen in echten Bildern bei 384 dp und normaler Schrift (Breite × Höhe). Masstab ist die eigene Regel in `docs/ui-standards.md`: mindestens 48 × 48 dp. Android vergrössert kleine Flächen unsichtbar auf 48 dp, aber nur dort, wo nichts anderes Antippbares direkt daneben liegt. Deshalb zählen vor allem gestapelte Zeilen (Major) und einzeln stehende weniger (Minor).

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| T-01 | Major | [Belegt] | `screens/YearScreen.kt:374` | Jahresübersicht, Einzelheiten eines Monats: 272 × 26 dp, bis zu elf Zeilen direkt untereinander. Kleinste Tippfläche der App, Danebentippen ist wahrscheinlich. | 48 dp hoch. |
| T-02 | Major | [Belegt] | `screens/CategoriesScreen.kt:228` | Kategorien und Budgets, «Noch zu verteilen» aufgeklappt: antippbare Fixkosten-Zeilen mit nur 3 dp Luft oben und unten, direkt untereinander. | 48 dp hoch. |
| T-03 | Major | [Belegt] | `screens/SavingsScreen.kt:642` | Vermögen, Aufteilung im Kopf: drei Zeilen 336 × 36 dp direkt untereinander. | 48 dp hoch. |
| T-04 | Major | [Belegt] | `screens/OverviewScreen.kt:701` | Übersicht, Monats- und Jahresrückblick: Zeilen 320 × 36 dp direkt untereinander. | 48 dp hoch. |
| T-05 | Major | [Belegt] | `screens/Common.kt:375` | Rechnungen «Frei bis zum Lohn» und «Gespart»: Zeilen 352 × 40 dp direkt untereinander. | 48 dp hoch. |
| T-06 | Major | [Belegt] | `screens/Common.kt:386` | Aufgeklappte Einzelposten derselben Rechnungen: 40 dp hoch, direkt untereinander. | 48 dp hoch. |
| T-07 | Major | [Belegt] | `screens/Common.kt:418` | Sparkonto, Sparziel, Fixkost: Zeilen «Bezeichnung … Wert» 320 × 40 dp, auf dem Sparkonto drei direkt untereinander. | 48 dp hoch. |
| T-08 | Major | [Belegt] | `screens/Charts.kt:262` | Auswertung, Legende über den Balken: «Einnahmen …» 169 × 32 dp und «Ausgaben …» 155 × 32 dp, 4 dp auseinander. | 48 dp hoch, dafür Abstand 0. |
| T-09 | Major | [Belegt] | `screens/BookingsScreen.kt:195` | Buchungen, Kopf: «+… Einnahmen» 145 × 32 dp und «… in Bitcoin» 104 × 32 dp, direkt unter der ebenfalls antippbaren Hauptzahl. | 48 dp hoch. |
| T-10 | Major | [Belegt] | `screens/OverviewScreen.kt:340` | Übersicht, Kopf: Warnzeile «2 Fixkosten ohne Termin» 190 × 32 dp, eingeklemmt zwischen zwei antippbaren Zeilen. | 48 dp hoch. |
| T-11 | Minor | [Belegt] | `screens/OverviewScreen.kt:353` | Übersicht, Kopf: «Vermögen» 192 × 40 dp. | 48 dp hoch. |
| T-12 | Minor | [Belegt] | `screens/OverviewScreen.kt:628` | Übersicht, «Fällig»: Knöpfe «Buchen», «Zurücklegen», «Alle buchen» sichtbar nur 36 dp hoch (120 × 36). | 40 dp wie die anderen Tonknöpfe. |
| T-13 | Minor | [Belegt] | `screens/OverviewScreen.kt:746` | Rechnung «Frei»: «Fixkosten ohne Termin fehlen» 352 × 40 dp. | 48 dp hoch. |
| T-14 | Minor | [Belegt] | `screens/SavingsScreen.kt:226` | Lohnmonat, Kopf: «Aus Sparzielen bezahlt» 256 × 36 dp. | 48 dp hoch. |
| T-15 | Minor | [Belegt] | `screens/SavingsScreen.kt:301` | Lohnmonat: «… mehr verteilt als verfügbar» rund 40 dp hoch (aus dem Code: 10 dp Rand plus eine Textzeile). | 48 dp hoch. |
| T-16 | Minor | [Belegt] | `screens/SavingsScreen.kt:461` | Lohnmonat: «1 Budget überschritten» 352 × 40 dp. | 48 dp hoch. |
| T-17 | Major | [Wahrscheinlich / abgeleitet] | `screens/SavingsScreen.kt:464` | Lohnmonat, mehrere überschrittene Budgets aufgeklappt: Zeilen rund 40 dp hoch und direkt untereinander (im Code gleich gebaut wie die gemessene Zeile 461). | 48 dp hoch. |
| T-18 | Minor | [Belegt] | `screens/SavingsScreen.kt:743` | Lohnmonat, Fixkosten: «Buchen» 120 × 36 dp. | 40 dp. |
| T-19 | Minor | [Belegt] | `screens/SavingsScreen.kt:755` | Lohnmonat, Fixkosten: «Betrag übernehmen» 159 × 36 dp, direkt neben «Nein». | 40 dp. |
| T-20 | Minor | [Belegt] | `screens/SavingsScreen.kt:758` | Lohnmonat, Fixkosten: «Nein» 58 × 36 dp. | 40 dp. |
| T-21 | Minor | [Belegt] | `screens/YearScreen.kt:340` | Jahresübersicht: «Buchungen ansehen» 272 × 40 dp, direkt unter den 26-dp-Zeilen. | 48 dp hoch. |
| T-22 | Minor | [Belegt] | `screens/YearScreen.kt:284` | Jahresübersicht, Monatszeilen: 352 × 44 dp, zwölf untereinander. | 48 dp hoch. |
| T-23 | Minor | [Belegt] | `screens/BookingsScreen.kt:221` | Buchungen, kommende Monate: Monatszeile «Januar 2027» 384 × 40 dp. | 48 dp hoch. |
| T-24 | Minor | [Belegt] | `components/Form.kt:168` | Alle Umschalter: Felder nur 42 dp hoch (mit Rahmen 48 dp, der Rahmen selbst reagiert nicht). | Innere Höhe 48 dp oder Rand in die Tippfläche nehmen. |
| T-25 | Minor | [Belegt] | `components/Form.kt:285` | «Alle/Weniger» in der Kategorie-Karte 42 × 32 dp, direkt über den Kacheln. | 48 dp hoch. |
| T-26 | Minor | [Belegt] | `components/Form.kt:393` | Betragsfeld: Währung «CHF» 72 × 32 dp. | 48 dp hoch. |
| T-27 | Minor | [Belegt] | `screens/EditBookingScreen.kt:668` | «Nicht aufteilen» 115 × 32 dp. | 48 dp hoch. |
| T-28 | Minor | [Belegt] | `screens/EditBookingScreen.kt:654` | «Auf zweite Kategorie aufteilen» 320 × 44 dp. | 48 dp hoch. |
| T-29 | Minor | [Belegt] | `screens/SettingsScreen.kt:189` | Einstellungen, Bitcoin-Erinnerung: sieben Tageskreise je 40 × 40 dp nebeneinander. | 48 dp (7 × 48 = 336 passt gerade in 352). |
| T-30 | Minor | [Belegt] | `screens/CategoriesScreen.kt:532` | Kategorie, Symbolauswahl: Felder 40 × 40 dp mit 8 dp Abstand (Antippen in Zeile 507). | 48 dp grosse Felder. |
| T-31 | Minor | [Wahrscheinlich / abgeleitet] | `screens/CategoriesScreen.kt:492` | Kategorie: Zeile «Symbol … Ändern» genau 48 dp hoch, aber nur dank des Symbolfelds; Höhe nicht festgelegt. | `heightIn(min = 48.dp)` setzen. |

#### Ecken nicht aus `ui/theme/Tokens.kt`

Regel in `CLAUDE.md`: «Farben, Abstände und Ecken aus `ui/theme/Tokens.kt`». Sichtbar ist kein Unterschied (ausser beim Wert 6 dp), aber eine spätere Änderung würde diese Stellen verpassen.

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| R-01 | Minor | [Belegt] | `screens/OverviewScreen.kt:154` | Übersicht, Hauptzahl: Ecke fest als `8.dp`. | `Radius.chip`. |
| R-02 | Minor | [Belegt] | `screens/OverviewScreen.kt:199` | Übersicht, goldene Zeile: Ecke fest als `8.dp`. | `Radius.chip`. |
| R-03 | Minor | [Belegt] | `screens/OverviewScreen.kt:340` | Übersicht, Warnzeile: Ecke fest als `8.dp`. | `Radius.chip`. |
| R-04 | Minor | [Belegt] | `screens/OverviewScreen.kt:353` | Übersicht, Vermögen: Ecke fest als `8.dp`. | `Radius.chip`. |
| R-05 | Minor | [Belegt] | `screens/SavingsScreen.kt:177` | Lohnmonat, Hauptzahl: Ecke fest als `8.dp`. | `Radius.chip`. |
| R-06 | Minor | [Belegt] | `screens/SavingsScreen.kt:226` | Lohnmonat, aus Sparzielen: Ecke fest als `8.dp`. | `Radius.chip`. |
| R-07 | Minor | [Belegt] | `screens/SavingsScreen.kt:528` | Lohnmonat, kleine Zahlen: Ecke fest als `8.dp`. | `Radius.chip`. |
| R-08 | Minor | [Belegt] | `screens/SavingsScreen.kt:642` | Vermögen, Aufteilung: Ecke fest als `8.dp`. | `Radius.chip`. |
| R-09 | Minor | [Belegt] | `screens/Common.kt:209` | Monatswechsel: Ecke fest als `8.dp`. | `Radius.chip`. |
| R-10 | Minor | [Belegt] | `screens/Common.kt:270` | Monatsauswahl: Ecke fest als `8.dp`. | `Radius.chip`. |
| R-11 | Minor | [Belegt] | `screens/BookingsScreen.kt:190` | Buchungen, Hauptzahl: Ecke fest als `8.dp`. | `Radius.chip`. |
| R-12 | Minor | [Belegt] | `screens/BookingsScreen.kt:195` | Buchungen, Einnahmen/Bitcoin: Ecke fest als `8.dp`. | `Radius.chip`. |
| R-13 | Minor | [Belegt] | `screens/CategoriesScreen.kt:271` | Budgets vorschlagen: Ecke fest als `8.dp`. | `Radius.chip`. |
| R-14 | Minor | [Belegt] | `screens/EditBookingScreen.kt:535` | Favorit, Form: Ecke fest als `12.dp`. | `Radius.field`. |
| R-15 | Minor | [Belegt] | `screens/EditBookingScreen.kt:537` | Favorit, Rand: Ecke fest als `12.dp`. | `Radius.field`. |
| R-16 | Minor | [Belegt] | `screens/EditBookingScreen.kt:852` | Aufgeteilte Buchung: Ecke fest als `12.dp`. | `Radius.field`. |
| R-17 | Minor | [Belegt] | `screens/CategoriesScreen.kt:419` | Kategorie, Schalterzeile: Ecke fest als `12.dp`. | `Radius.field`. |
| R-18 | Minor | [Belegt] | `screens/CategoriesScreen.kt:492` | Kategorie, Symbolzeile: Ecke fest als `12.dp`. | `Radius.field`. |
| R-19 | Minor | [Belegt] | `screens/CategoriesScreen.kt:507` | Symbolauswahl, Tippfläche: Ecke fest als `12.dp`. | `Radius.field`. |
| R-20 | Minor | [Belegt] | `screens/CategoriesScreen.kt:532` | Symbolfeld: Ecke fest als `12.dp`. | `Radius.field`. |
| R-21 | Minor | [Belegt] | `screens/CategoriesScreen.kt:533` | Symbolfeld, Rand: Ecke fest als `12.dp`. | `Radius.field`. |
| R-22 | Minor | [Belegt] | `screens/CategoriesScreen.kt:227` | Zeile unter «Noch zu verteilen»: Ecke 6 dp, diesen Wert gibt es im Design-System nicht. | `Radius.chip`. |
| R-23 | Minor | [Belegt] | `screens/SavingsScreen.kt:631` | Vermögen, geteilter Balken: Ecke 4 dp fest (halbe Balkenhöhe). | `CircleShape`, wie der Balken in `Charts.kt:89`. |
| R-24 | Minor | [Belegt] | `screens/LockScreen.kt:82` | Sperrbildschirm, Strich: Ecke 1 dp fest. | `CircleShape`. |
| R-25 | Minor | [Belegt] | `screens/LockScreen.kt:102` | Sperrbildschirm, Knopf: Ecke in Prozent fest. | Normaler `Button`, siehe E-08. |

#### Pfeile in verschiedenen Grössen und Abständen

Die meisten Zeilen haben einen Pfeil von 16 dp mit 6 dp Abstand (z. B. `Form.kt:326`, `MonthBookings.kt:342`, `SavingsScreen.kt:482`). Abweichend sind diese Stellen. Vorschlag für alle: ein gemeinsamer Baustein, 16 dp / 6 dp in Zeilen, 14 dp / 4 dp neben kleiner Schrift.

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| P-01 | Minor | [Belegt] | `screens/OverviewScreen.kt:158` | Übersicht, «Frei bis zum Lohn»: 14 dp gross, 2 dp Abstand. | Gemeinsamer Baustein. |
| P-02 | Minor | [Belegt] | `screens/OverviewScreen.kt:209` | Übersicht, goldene Zeile: 14 dp gross, 2 dp Abstand. | Gemeinsamer Baustein. |
| P-03 | Minor | [Belegt] | `screens/OverviewScreen.kt:345` | Übersicht, Warnzeile: 14 dp gross, 2 dp Abstand. | Gemeinsamer Baustein. |
| P-04 | Minor | [Belegt] | `screens/OverviewScreen.kt:359` | Übersicht, Vermögen: 14 dp gross, 2 dp Abstand. | Gemeinsamer Baustein. |
| P-05 | Minor | [Belegt] | `screens/OverviewScreen.kt:708` | Jahresrückblick: 14 dp gross, 6 dp Abstand. | Gemeinsamer Baustein. |
| P-06 | Minor | [Belegt] | `screens/OverviewScreen.kt:749` | Fixkosten ohne Termin fehlen: 14 dp gross, 6 dp Abstand. | Gemeinsamer Baustein. |
| P-07 | Minor | [Belegt] | `screens/OverviewScreen.kt:437` | Karte Konten, einzelne Kachel: 16 dp gross, 0 dp Abstand. | Gemeinsamer Baustein. |
| P-08 | Minor | [Belegt] | `screens/SavingsScreen.kt:181` | Lohnmonat, Hauptzahl: 14 dp gross, 2 dp Abstand. | Gemeinsamer Baustein. |
| P-09 | Minor | [Belegt] | `screens/SavingsScreen.kt:228` | Aus Sparzielen bezahlt: 14 dp gross, 6 dp Abstand. | Gemeinsamer Baustein. |
| P-10 | Minor | [Belegt] | `screens/BookingsScreen.kt:225` | Buchungen, kommende Monate: 14 dp gross, 2 dp Abstand. | Gemeinsamer Baustein. |
| P-11 | Minor | [Belegt] | `screens/YearScreen.kt:342` | Buchungen ansehen: 14 dp gross, 6 dp Abstand. | Gemeinsamer Baustein. |
| P-12 | Minor | [Belegt] | `screens/AnalysisScreen.kt:140` | Auswertung, Vergleich: 14 dp gross, 6 dp Abstand. | Gemeinsamer Baustein. |
| P-13 | Minor | [Belegt] | `screens/Common.kt:403` | Rechnungen und Wertzeilen: 14 dp gross, 6 dp Abstand. | Gemeinsamer Baustein. |
| P-14 | Minor | [Belegt] | `screens/Charts.kt:95` | Auswertung, Rangliste: 14 dp gross, 10 dp Abstand. | Gemeinsamer Baustein. |
| P-15 | Minor | [Belegt] | `screens/Charts.kt:266` | Auswertung, Legende: 12 dp gross, 4 dp Abstand. | Gemeinsamer Baustein. |
| P-16 | Minor | [Belegt] | `screens/CategoriesScreen.kt:349` | Kategorien, Zeile: 14 dp gross, 8 dp Abstand. | Gemeinsamer Baustein. |
| P-17 | Minor | [Belegt] | `screens/CategoriesScreen.kt:217` | Budgets vorschlagen: 16 dp gross, 0 dp Abstand. | Gemeinsamer Baustein. |
| P-18 | Minor | [Belegt] | `components/Form.kt:398` | Betragsfeld, Währung: 12 dp gross, 6 dp Abstand. | Gemeinsamer Baustein. |
| P-19 | Minor | [Belegt] | `screens/SettingsScreen.kt:400` | Einstellungen, Zeilen: 16 dp gross, 0 dp Abstand. | Gemeinsamer Baustein. |
| P-20 | Minor | [Belegt] | `screens/OccasionScreens.kt:162` | Anlass: 16 dp gross, 0 dp Abstand. | Gemeinsamer Baustein. |
| P-21 | Minor | [Belegt] | `screens/ProjectionScreen.kt:221` | In «Mein Plan» ändern: 16 dp gross, 0 dp Abstand. | Gemeinsamer Baustein. |
| P-22 | Minor | [Belegt] | `screens/ProjectionScreen.kt:181` | Sparprojektion, Jahre: 16 dp gross, 8 dp Abstand. | Gemeinsamer Baustein. |

#### Karten, Knöpfe und Bausteine

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| B-01 | Minor | [Belegt] | `screens/CategoriesScreen.kt:318` | Kategorienliste nutzt eine rohe `Card` statt `AppCard`. | `AppCard`. |
| B-02 | Minor | [Belegt] | `screens/SettingsScreen.kt:214` | Einstellungen, Datensicherung: rohe `Card`, direkt darunter (Zeile 261) `AppCard`. | `AppCard`. |
| B-03 | Minor | [Belegt] | `screens/SettingsScreen.kt:293` | Einstellungen, Über die App: rohe `Card`. | `AppCard`. |
| B-04 | Minor | [Belegt] | `screens/SavingsScreen.kt:271` | Lohnmonat, Budgetkarte: rohe `Card`. | `AppCard`. |
| B-05 | Minor | [Belegt] | `screens/SavingsScreen.kt:491` | Diagrammkarte (`ChartCard`): rohe `Card`. | `AppCard`. |
| B-06 | Minor | [Belegt] | `screens/SavingsScreen.kt:672` | Lohnmonat, Fixkosten: rohe `Card`. | `AppCard`. |
| B-07 | Minor | [Belegt] | `screens/Goals.kt:222` | Sparziel, «Bezahlen»: `FilledTonalButton` statt `SecondaryButton`. | `SecondaryButton`. |
| B-08 | Minor | [Belegt] | `screens/Goals.kt:223` | Sparziel, «Abheben»: ebenso. | `SecondaryButton`. |
| B-09 | Minor | [Belegt] | `screens/OverviewScreen.kt:625` | Übersicht, «Buchen» unter «Fällig»: ebenso. | `SecondaryButton` mit kleiner Variante. |
| B-10 | Minor | [Belegt] | `screens/SavingsScreen.kt:740` | Lohnmonat, «Buchen»: ebenso. | Kleine Variante von `SecondaryButton`. |
| B-11 | Minor | [Belegt] | `screens/SavingsScreen.kt:754` | Lohnmonat, «Betrag übernehmen»: ebenso. | Kleine Variante von `SecondaryButton`. |
| B-12 | Minor | [Belegt] | `screens/SavingsScreen.kt:757` | Lohnmonat, «Nein»: ebenso. | Kleine Variante von `SecondaryButton`. |
| B-13 | Minor | [Belegt] | `screens/ProjectionScreen.kt:405` | Sparprojektion, «Zurücksetzen auf «wie heute»»: roher `TextButton` als Aktion am Ende einer Karte. | `FormAction`. |
| B-14 | Minor | [Belegt] | `screens/SettingsScreen.kt:445` | Einstellungen, Mitteilungen: roher `TextButton`. | `SecondaryButton` oder `FormAction`. |
| B-15 | Minor | [Belegt] | `screens/EditBookingScreen.kt:586` | Bitcoin-Kauf, Menge aus Kurs übernehmen: roher `TextButton`. | `FormAction`. |
| B-16 | Minor | [Belegt] | `screens/SetupScreen.kt:201` | Einrichtung, «Zurück»: roher `TextButton`. | `FormDismiss` neben «Weiter», wie in den Masken. |
| B-17 | Minor | [Belegt] | `screens/SetupScreen.kt:202` | Einrichtung, «Überspringen»: roher `TextButton`. | Wie eben. |
| B-18 | Minor | [Belegt] | `screens/SettingsScreen.kt:478` | Mitteilungen, «Uhrzeit»: einziges Android-Aufklappmenü der App. Sonst öffnet jede Auswahl ein Fenster von unten. | `InputSheet` mit den acht Uhrzeiten. |
| B-19 | Minor | [Belegt] | `screens/FixedDetailScreen.kt:94` | Fixkost, «Buchen» unten: 48 dp hoch, die Hauptknöpfe in Masken 52 dp (`Form.kt:478`). | 52 dp. |
| B-20 | Minor | [Belegt] | `screens/SettingsScreen.kt:231` | Einstellungen, «Daten sichern»: 48 statt 52 dp. | 52 dp. |
| B-21 | Minor | [Belegt] | `screens/SettingsScreen.kt:235` | Einstellungen, «Sicherung wiederherstellen»: 48 statt 52 dp. | 52 dp. |
| B-22 | Minor | [Belegt] | `screens/SettingsScreen.kt:256` | Einstellungen, «Passwort ändern»: 40 dp, die Knöpfe derselben Karte 48 dp. | Gleiche Höhe. |
| B-23 | Minor | [Belegt] | `screens/SettingsScreen.kt:269` | Einstellungen, «Ordner wählen»: 48 statt 52 dp. | 52 dp. |
| B-24 | Minor | [Belegt] | `screens/SetupScreen.kt:179` | Einrichtung, «Ordner wählen»: 48 dp, die Knöpfe darunter 52 dp. | 52 dp. |
| B-25 | Minor | [Belegt] | `screens/ProjectionScreen.kt:115` | Sparprojektion, «Monatslohn eintragen»: 48 statt 52 dp. | 52 dp. |
| B-26 | Minor | [Belegt] | `screens/Common.kt:259` | «Monat wählen»: «Schliessen» ist der kräftige Hauptknopf, obwohl er nichts bestätigt. | Überall der helle Zweitknopf (`FormDismiss`). |
| B-27 | Minor | [Belegt] | `screens/Common.kt:292` | Monat ohne Jahr wählen: ebenso. | `FormDismiss`. |
| B-28 | Minor | [Belegt] | `screens/Common.kt:311` | Tag wählen (Lohntag): ebenso. | `FormDismiss`. |
| B-29 | Minor | [Belegt] | `screens/SettingsScreen.kt:385` | «Stand vor SpendSense»: ebenso. In der Währungsauswahl (`CurrencySheets.kt:54`) und Fixkost-Auswahl (`EditBookingScreen.kt:906`) ist «Schliessen» dagegen hell. | `FormDismiss`. |
| B-30 | Minor | [Belegt] | `screens/ProjectionScreen.kt:179` | Sparprojektion, Jahre: eigener drehender Pfeil statt `FoldChevron`. | `FoldChevron`. |
| B-31 | Minor | [Belegt] | `screens/SavingsScreen.kt:182` | Lohnmonat, Hauptzahl: eigener drehender Pfeil statt `FoldChevron`. | `FoldChevron` mit Farbe für den Kopf. |
| B-32 | Minor | [Belegt] | `screens/OverviewScreen.kt:159` | Übersicht, Hauptzahl: ebenso. | `FoldChevron` mit Farbe für den Kopf. |
| B-33 | Minor | [Belegt] | `screens/Common.kt:380` | Rechnungszeilen: eigener Klapp-Pfeil (`CalcChevron`) statt `FoldChevron`. | `FoldChevron`. |
| B-34 | Minor | [Belegt] | `screens/EditBookingScreen.kt:531` | Favoriten: dynamische Liste ohne `key`. Beim Entfernen eines Favoriten kann der falsche kurz aufleuchten. | `items(favorites, key = { it.id })` oder gleichwertig. |
| B-35 | Minor | [Belegt] | `screens/SavingsScreen.kt:310` | Monatsbudgets: Zeilen mit eigenem Zustand (wachsender Balken) ohne `key`. Regel in `CLAUDE.md`: «Listen mit Zustand pro Zeile immer mit `key`». | `key(c.id) { … }`. |
| B-36 | Minor | [Belegt] | `screens/SavingsScreen.kt:323` | Jahresbudgets: ebenso ohne `key`. | `key(c.id) { … }`. |
| B-37 | Minor | [Belegt] | `screens/SavingsScreen.kt:346` | Anlässe mit Budgetbalken: ebenso ohne `key`. | `key(o.id) { … }`. |
| B-38 | Minor | [Belegt] | `screens/Common.kt:41` | `ScreenTitle` wird nirgends mehr benutzt. | Entfernen. |
| B-39 | Minor | [Belegt] | `screens/Charts.kt:58` | Farbliste mit sieben Farben, benutzt werden nur Nr. 1 und 3 (Zeilen 119, 120, 185). Darin steckt auch ein ungenutztes Gold, das gegen die Goldregel wäre. | Zwei benannte Farben in die Tokens, Rest entfernen. |
| B-40 | Minor | [Belegt] | `screens/YearScreen.kt:277` | Kommentar spricht von einem goldenen Strich, den es nicht mehr gibt. | Kommentar anpassen. |

### Typografie und Copy

C-01 bis C-24 stammen aus Pass 1 (Bilder und Code-Suche), ab C-25 aus Pass 3 (alle Texte einzeln gelesen).

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| C-01 | Minor | [Belegt] | `theme/Type.kt:27` | Gleich breite Ziffern gelten für jeden Text. In Inter wird dadurch auch der Bindestrich breit: «Bitcoin - Kauf», «App - Sperre», «Bank - App», «US - Dollar» sehen aus wie mit Leerschlägen. | `tnum` nur für Beträge. |
| C-02 | Minor | [Belegt] | `screens/SettingsScreen.kt:103` | Einstellungen: «App-Sperre» in der grösseren, fetten Schrift, «Stand vor SpendSense» und «Mein Plan» (Zeile 396) in der normalen. | Eine Schrift für alle Zeilentitel. |
| C-03 | Minor | [Belegt] | `screens/SettingsScreen.kt:500` | Einstellungen: «Mitteilungen» fett, die Schalter darunter normal. | Wie eben. |
| C-04 | Minor | [Belegt] | `screens/SavingsScreen.kt:476` | Dieselben Links «Mein Plan» und «Kategorien und Budgets» sind unter Vermögen fett, in den Einstellungen normal. | Eine Schrift. |
| C-05 | Minor | [Belegt] | `screens/OverviewScreen.kt:165` | Hauptzahl auf der Übersicht in der grössten Stufe, … | Eine Grösse für alle vier Bereiche oder bewusst festhalten. |
| C-06 | Minor | [Belegt] | `screens/OverviewScreen.kt:192` | … ebenso ohne Lohntag, … | Wie eben. |
| C-07 | Minor | [Belegt] | `screens/SavingsScreen.kt:381` | … ebenso unter Vermögen, … | Wie eben. |
| C-08 | Minor | [Belegt] | `screens/SavingsScreen.kt:186` | … im Lohnmonat aber eine Stufe kleiner, … | Wie eben. |
| C-09 | Minor | [Belegt] | `screens/BookingsScreen.kt:193` | … ebenso unter Buchungen. Beim Wechsel zwischen den Bereichen springt die Zahl. | Wie eben. |
| C-10 | Minor | [Belegt] | `screens/EditBookingScreen.kt:500` | Steht im Betragsfeld etwas Unlesbares, meldet die App «Betrag fehlt», obwohl etwas dasteht. | «Ungültiger Betrag», wie in den anderen Fenstern. |
| C-11 | Minor | [Belegt] | `screens/SavingsScreen.kt:369` | Der Link sagt «Geschäft», der Umschalter auf der Seite «Zahlung an» (`AnalysisScreen.kt:113`). | Überall «Zahlung an». |
| C-12 | Minor | [Belegt] | `screens/ProjectionScreen.kt:107` | «Trage zuerst deinen Monatslohn ein» hier, … | Eine Form. |
| C-13 | Minor | [Belegt] | `screens/PlanScreen.kt:78` | … «Trag zuerst deinen Monatslohn ein» dort. | Eine Form. |
| C-14 | Minor | [Belegt] | `screens/SavingsScreen.kt:716` | Fixkosten im Lohnmonat: «Bezahlt am … · Details» mit Punkt aneinandergereiht. Erlaubt ist das nur in der zweiten Zeile einer Buchung. | Eigene Zeile. |
| C-15 | Minor | [Belegt] | `screens/MonthBookings.kt:352` | Kategorie, Fixkosten: «Monatlich · Details» mit Punkt aneinandergereiht. | Eigene Zeile. |
| C-16 | Minor | [Belegt] | `screens/BookingFilter.kt:166` | Suche: «Filter · 2» mit Punkt. | «Filter (2)». |
| C-17 | Minor | [Wahrscheinlich / abgeleitet] | `screens/OverviewScreen.kt:563` | Übersicht, «Fällig»: Datum und Details auf einer Zeile verbunden. Grenzfall, weil die Zeile wie eine Buchung aussieht. | Als Ausnahme festhalten oder trennen. |
| C-18 | Minor | [Belegt] | `screens/MonthBookings.kt:339` | Kategorie, Monatsliste: Beträge mit «CHF», in allen anderen Listen ohne. | Ohne «CHF». |
| C-19 | Minor | [Belegt] | `screens/BackupPassword.kt:42` | Passwort setzen: Einleitung in der Hauptfarbe, in allen anderen Fenstern grau. | Grau (`onSurfaceVariant`). |
| C-20 | Minor | [Belegt] | `screens/BackupPassword.kt:72` | Passwort eingeben: ebenso. | Grau. |
| C-21 | Minor | [Belegt] | `screens/RepaymentsScreen.kt:67` | Leere Seite ohne Erklärzeile, nur ein Titel. Der Baustein lässt trotzdem Platz für die zweite Zeile. | `EmptyState` ohne zweiten Text erlauben. |
| C-22 | Minor | [Belegt] | `screens/SavingsAccountScreen.kt:59` | «Kein Sparkonto»: ebenso. | Wie eben. |
| C-23 | Minor | [Belegt] | `screens/OccasionScreens.kt:115` | «Anlass gelöscht»: ebenso. | Wie eben. |
| C-24 | Minor | [Belegt] | `screens/BookingsScreen.kt:157` | Suche und Filter: Die Summe steht als «+CHF 12'362.53», im Minus als «CHF -1'721.20». Das Vorzeichen wechselt den Platz, in Listen steht es direkt vor der Zahl. | Immer direkt vor der Zahl: «CHF +12'362.53». |
| C-25 | Minor | [Belegt] | `screens/ProjectionScreen.kt:131` | Komma fehlt: «mehr aus als du verdienst». | «mehr aus, als du verdienst». |
| C-26 | Minor | [Belegt] | `screens/OverviewScreen.kt:669` | «Gespart in 2026» und «Mehr ausgegeben in 2026» sind Englisch gedacht. Auf der Jahresübersicht steht richtig «Gespart im Jahr 2026». | «im Jahr 2026» oder ohne «in». |
| C-27 | Minor | [Belegt] | `screens/YearScreen.kt:192` | Dieselbe Zahl heisst je nach Lage «Gespart im Jahr 2026», «Bisher gespart 2026» und «Gespart 2026, voraussichtlich». | Eine Bauart. |
| C-28 | Minor | [Belegt] | `BudgetApp.kt:679` | Meldung nach einer missglückten Sicherung aus der Ersteinrichtung: «Die Einrichtung findest du danach unter Zahnrad → Sicherung wiederherstellen.» Dort liegt nicht die Einrichtung, sondern nur das Einlesen. | «Eine Sicherung kannst du später in den Einstellungen einlesen.». |
| C-29 | Minor | [Belegt] | `screens/SetupScreen.kt:182` | Pfeil im Text als Wegbeschreibung. | «Fixkosten später in «Mein Plan» eintragen.». |
| C-30 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/notify/Reminders.kt:60` | Mitteilung: «Zum Erfassen antippen.» ist eine Tipp-Anleitung, gegen die Regel. Es ist die einzige in der App. | «Bereit zum Erfassen.» oder weglassen. |
| C-31 | Minor | [Belegt] | `screens/BookingsScreen.kt:311` | Suchfeld «Bezeichnung oder Betrag»: Die Felder heissen seit dem 28.12.2026 «Zahlung an» und «Wofür», eine «Bezeichnung» gibt es bei Ausgaben nicht mehr. | «Text oder Betrag». |
| C-32 | Minor | [Belegt] | `screens/OccasionScreens.kt:79` | Anlass: ebenso «mit diesem Wort in der Bezeichnung». | «mit diesem Wort in «Zahlung an» oder «Wofür»». |
| C-33 | Minor | [Belegt] | `screens/OccasionScreens.kt:139` | Leerer Anlass: «Bezeichnung mit «…» im Zeitraum» ist zudem kein verständlicher Satz. | «Keine Buchung mit «…» in diesem Zeitraum». |
| C-34 | Minor | [Belegt] | `screens/AnalysisScreen.kt:88` | Auswertung nach «Zahlung an»: Rest heisst «Ohne Bezeichnung». | «Ohne «Zahlung an»». |
| C-35 | Minor | [Belegt] | `screens/MonthBookings.kt:92` | Titel der Liste dazu: ebenso. | Wie eben. |
| C-36 | Minor | [Wahrscheinlich / abgeleitet] | `screens/EditBookingScreen.kt:524` | Zweitknopf «Und nächste» sagt nicht, dass er speichert. Englisch steht «Save and next». | «Speichern, nächste» oder «Noch eine». |
| C-37 | Minor | [Belegt] | `screens/Goals.kt:109` | Drei Wörter für dasselbe Ende eines Sparziels: «eingelöst» in der Liste, … | Ein Wort, z. B. «abgeschlossen». |
| C-38 | Minor | [Belegt] | `screens/Goals.kt:144` | … «Eingelöst» als Stand, … | Wie eben. |
| C-39 | Minor | [Belegt] | `screens/Goals.kt:300` | … «Ziel abschliessen» als Knopf … | Wie eben. |
| C-40 | Minor | [Belegt] | `BudgetViewModel.kt:1595` | … und «abgeschlossen» in der Meldung. Auf Spanisch gemischt «cumplida» und «cerrada». | Wie eben. |
| C-41 | Minor | [Belegt] | `screens/PlanScreen.kt:206` | Der Zielbetrag pro Monat heisst in Mein Plan «Sparziel pro Monat», … | Überall «Sparziel pro Monat», damit es sich von den Sparzielen (Ferien usw.) abhebt. |
| C-42 | Minor | [Belegt] | `screens/CategoriesScreen.kt:200` | … unter Kategorien und Budgets «Monats-Sparziel», … | Wie eben. |
| C-43 | Minor | [Belegt] | `screens/OverviewScreen.kt:728` | … in «Frei bis zum Lohn» «Monats-Sparziel, noch offen», … | Wie eben. |
| C-44 | Minor | [Belegt] | `screens/SavingsScreen.kt:207` | … im Lohnmonat nur «Ziel». | Wie eben. |
| C-45 | Minor | [Belegt] | `screens/PlanScreen.kt:96` | «13. Lohn» in der Zeile, sonst überall «13. Monatslohn» (auch die Kategorie). | Einheitlich «13. Monatslohn», falls die Breite reicht. |
| C-46 | Minor | [Belegt] | `screens/PlanScreen.kt:97` | Ebenso bei der Änderung ab einem Monat. | Wie eben. |
| C-47 | Minor | [Belegt] | `screens/SetupScreen.kt:139` | Derselbe Kontostand: «laut E-Banking» bei der Einrichtung, … | Ein Ausdruck, z. B. «laut Bank». |
| C-48 | Minor | [Belegt] | `screens/BalanceDialog.kt:87` | … «laut Bank-App» beim Abgleichen, … | Wie eben. |
| C-49 | Minor | [Belegt] | `screens/SavingsAccountScreen.kt:126` | … «laut Bank» beim Sparkonto. | Wie eben. |
| C-50 | Minor | [Belegt] | `screens/AnalysisScreen.kt:84` | «ohne Budget» hier, «kein Budget» unter Kategorien (`screens/CategoriesScreen.kt:314`). | Ein Ausdruck. |
| C-51 | Minor | [Belegt] | `screens/CategoriesScreen.kt:314` | Kategorien: «/ Mt.» neben dem Budget. Daneben steht auf anderen Zeilen ausgeschrieben «pro Monat», «/ Jahr» ist nicht gekürzt. | «/ Monat», falls die Breite reicht. |
| C-52 | Minor | [Belegt] | `screens/CategoriesScreen.kt:342` | Kategorien: «Fixkosten … / Mt.». Daneben steht auf anderen Zeilen ausgeschrieben «pro Monat», «/ Jahr» ist nicht gekürzt. | «/ Monat», falls die Breite reicht. |
| C-53 | Minor | [Belegt] | `screens/CategoriesScreen.kt:487` | Budget ändern: «/ Mt.» beim bisherigen Betrag. Daneben steht auf anderen Zeilen ausgeschrieben «pro Monat», «/ Jahr» ist nicht gekürzt. | «/ Monat», falls die Breite reicht. |
| C-54 | Minor | [Belegt] | `screens/SavingsScreen.kt:416` | Vermögen, «Mein Plan»: «/ Mt.». Daneben steht auf anderen Zeilen ausgeschrieben «pro Monat», «/ Jahr» ist nicht gekürzt. | «/ Monat», falls die Breite reicht. |
| C-55 | Minor | [Belegt] | `screens/PlanScreen.kt:196` | Mein Plan, Sparplan: «/ Mt.». Daneben steht auf anderen Zeilen ausgeschrieben «pro Monat», «/ Jahr» ist nicht gekürzt. | «/ Monat», falls die Breite reicht. |
| C-56 | Minor | [Belegt] | `screens/YearScreen.kt:218` | Warnkarte: «Gleichmässig verteilt. Termin in Mein Plan eintragen» endet ohne Punkt, der erste Satz hat einen. | Punkt oder zweite Zeile als Knopf. |
| C-57 | Minor | [Belegt] | `screens/YearScreen.kt:227` | Warnkarte: «… Budget entfernen» ohne Punkt, wirkt wie ein abgebrochener Satz. | Wie eben. |
| C-58 | Minor | [Belegt] | `screens/YearScreen.kt:228` | Dieselbe Karte bei mehreren Kategorien. | Wie eben. |
| C-59 | Minor | [Belegt] | `screens/YearScreen.kt:236` | Warnkarte: «… Mein Plan öffnen» ohne Punkt. | Wie eben. |
| C-60 | Minor | [Belegt] | `screens/OverviewScreen.kt:193` | «Lohntag in Mein Plan eintragen»: Mein Plan ohne «», in anderen Hinweisen mit. | Einheitlich mit «». |
| C-61 | Minor | [Belegt] | `BudgetViewModel.kt:1233` | «Sicherungs-Passwort» mit Bindestrich, im Deutschen ein Wort. | «Passwort der Sicherung». |
| C-62 | Minor | [Belegt] | `screens/SettingsScreen.kt:339` | «Passwort-Schutz» ebenso. | «Passwortschutz». |
| C-63 | Minor | [Wahrscheinlich / abgeleitet] | `screens/BitcoinScreen.kt:113` | Die Bitcoin-Seite zeigt Gewinn und Durchschnittspreis, sagt aber nirgends, dass Gebühren nicht eingerechnet sind. Mein Plan, Projektion, Jahresübersicht und Budgets haben dafür «So wird gerechnet». | «So wird gerechnet» am Seitenende. |

#### Tabelle Q: Sprachen, Grammatik, Datum

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| Q-01 | Major | [Belegt] | `screens/BitpandaKeyDialog.kt:56` | Das Feld für den Bitpanda-Schlüssel heisst auf Englisch «Spanner» und auf Spanisch «Llave de tuercas», also Schraubenschlüssel. Das Feld und das Kategorie-Symbol teilen sich denselben Eintrag (`app/src/main/java/ch/privat/budget/util/Texts.kt:218`). | Eigener Text, z. B. «Bitpanda-Schlüssel» / «API key» / «Clave API». |
| Q-02 | Minor | [Belegt] | `CategoryIcons.kt:42` | Gegenstück dazu: Das Symbol heisst «Schlüssel», gezeigt wird ein Schraubenschlüssel. Auf Deutsch ist das zweideutig. | Beschriftung «Schraubenschlüssel». |
| Q-03 | Minor | [Belegt] | `screens/OverviewScreen.kt:171` | Spanisch am Tag vor dem Lohn: «faltan 1 día». Richtig ist «falta 1 día», das Verb steht fest im ersten Satzteil. | Zwei ganze Sätze, für 1 Tag und für mehrere. |
| Q-04 | Minor | [Belegt] | `components/Form.kt:284` | Spanisch: «Todo» für alle Kategorien. Richtig ist «Todas». | Eigener Eintrag je Stelle. |
| Q-05 | Minor | [Belegt] | `screens/OverviewScreen.kt:317` | Spanisch: «Todo» neben «Letzte Bewegungen». Richtig ist «Todos». | Eigener Eintrag je Stelle. |
| Q-06 | Minor | [Belegt] | `screens/BookingFilter.kt:58` | Spanisch: Filter «Todo» neben «Gastos» und «Ingresos». Verständlich, aber «Todos» passt zur Reihe. | Eigener Eintrag je Stelle. |
| Q-07 | Minor | [Belegt] | `screens/EditBookingScreen.kt:713` | Spanisch: Bei «Gasto fijo» steht «Ninguna». Das Wort ist männlich, richtig ist «Ninguno». | Eigener Eintrag für die Fixkost. |
| Q-08 | Minor | [Belegt] | `screens/EditBookingScreen.kt:896` | Dasselbe in der Auswahlliste der Fixkosten. | Eigener Eintrag für die Fixkost. |
| Q-09 | Minor | [Belegt] | `screens/OverviewScreen.kt:209` | Alter Name des Bereichs in allen drei Sprachen («Zum Monat», «Go to Month», «Ir a Mes»). Der Bereich heisst «Lohnmonat». Nur als Vorlesetext vorhanden. | «Zum Lohnmonat». |
| Q-10 | Minor | [Belegt] | `screens/Common.kt:352` | Einzelne Posten in «Frei bis zum Lohn» und anderen Rechnungen zeigen das Datum immer ohne Jahr. Ende Dezember steht «21. Jan.» statt «21. Jan. 2027», auf derselben Seite schreibt die App das Jahr sonst dazu. | `Dates.dayMonth` benutzen. |
| Q-11 | Minor | [Belegt] | `screens/YearScreen.kt:153` | Jahresübersicht: «Voraussichtlich am 21. Jan.» beim Dezember, obwohl das Datum im nächsten Jahr liegt. | `Dates.dayMonth` benutzen. |
| Q-12 | Minor | [Belegt] | `screens/YearScreen.kt:160` | Jahresübersicht: «Stand am …» ebenso ohne Jahr, auch wenn ein vergangenes Jahr offen ist. | `Dates.dayMonth` benutzen. |
| Q-13 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/util/PayPeriod.kt:53` | Zeitraum des Lohnmonats immer ohne Jahr («22. Dez. – 21. Jan.»). Der Monat mit Jahr steht darüber, darum nur ein Grenzfall. | Als Ausnahme festhalten oder Jahr am Ende ergänzen. |

#### Tabelle J: Aus Satzstücken zusammengesetzte Texte

Regel in `CLAUDE.md`: «ganze Sätze mit Platzhaltern». Diese Stellen kleben Satzstücke aneinander. Heute liest sich das in allen drei Sprachen richtig (Ausnahme: Tabelle Q, `screens/OverviewScreen.kt:171`), bei Änderungen entstehen dort aber leicht Fehler.

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| J-01 | Minor | [Belegt] | `screens/OverviewScreen.kt:171` | «bis …, noch 5» + « Tage» + «etwa … pro Tag». | Ganze Sätze mit Platzhaltern je Fall. |
| J-02 | Minor | [Belegt] | `screens/OverviewScreen.kt:182` | Betrag + « unter deinen Rücklagen» / « fehlen bis zum Lohn». | Ganze Sätze mit Platzhaltern je Fall. |
| J-03 | Minor | [Belegt] | `screens/OverviewScreen.kt:504` | «Kurs …» + « (USD …)». | Ganze Sätze mit Platzhaltern je Fall. |
| J-04 | Minor | [Belegt] | `screens/OverviewScreen.kt:515` | Kurszeile + « (offline)». | Ganze Sätze mit Platzhaltern je Fall. |
| J-05 | Minor | [Belegt] | `screens/OverviewScreen.kt:563` | Datum + «Danach noch … weitere». | Ganze Sätze mit Platzhaltern je Fall. |
| J-06 | Minor | [Belegt] | `screens/OverviewScreen.kt:783` | «Sparquote … %» + « (im November … %)». | Ganze Sätze mit Platzhaltern je Fall. |
| J-07 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/notify/Reminders.kt:52` | «Lohn, 2 Zahlungen» + « und » + «fällig». | Ganze Sätze mit Platzhaltern je Fall. |
| J-08 | Minor | [Belegt] | `BudgetViewModel.kt:1421` | Betrag + « als Einnahme gebucht». | Ganze Sätze mit Platzhaltern je Fall. |
| J-09 | Minor | [Belegt] | `BudgetViewModel.kt:1421` | Betrag + « als Ausgabe gebucht». | Ganze Sätze mit Platzhaltern je Fall. |
| J-10 | Minor | [Belegt] | `BudgetViewModel.kt:1595` | «Sparziel «…» » + «abgeschlossen» / «wieder offen». | Ganze Sätze mit Platzhaltern je Fall. |
| J-11 | Minor | [Belegt] | `BudgetViewModel.kt:1844` | Betrag + « aufs Sparkonto übertragen». | Ganze Sätze mit Platzhaltern je Fall. |
| J-12 | Minor | [Belegt] | `BudgetViewModel.kt:1844` | Betrag + « aufs Lohnkonto übertragen». | Ganze Sätze mit Platzhaltern je Fall. |
| J-13 | Minor | [Belegt] | `screens/BalanceDialog.kt:85` | drei Sätze + «Stand laut Bank-App heute.». | Ganze Sätze mit Platzhaltern je Fall. |
| J-14 | Minor | [Belegt] | `screens/BalanceDialog.kt:86` | «SpendSense zeigt … » + «Stand laut Bank-App heute.». | Ganze Sätze mit Platzhaltern je Fall. |
| J-15 | Minor | [Belegt] | `screens/BitcoinScreen.kt:127` | Titel + «, Verkauf». | Ganze Sätze mit Platzhaltern je Fall. |
| J-16 | Minor | [Belegt] | `screens/CategoriesScreen.kt:314` | Betrag + « / Jahr» / « / Mt.». | Ganze Sätze mit Platzhaltern je Fall. |
| J-17 | Minor | [Belegt] | `screens/CategoriesScreen.kt:487` | Betrag + « / Jahr» / « / Mt.». | Ganze Sätze mit Platzhaltern je Fall. |
| J-18 | Minor | [Belegt] | `screens/Charts.kt:139` | «Bisher gespart » / «Gespart » + Betrag. | Ganze Sätze mit Platzhaltern je Fall. |
| J-19 | Minor | [Belegt] | `screens/FixedDetailScreen.kt:74` | «Mein Anteil, » + Rhythmus. | Ganze Sätze mit Platzhaltern je Fall. |
| J-20 | Minor | [Belegt] | `screens/MonthBookings.kt:297` | Vorlesetext aus drei Teilen. | Ganze Sätze mit Platzhaltern je Fall. |
| J-21 | Minor | [Belegt] | `screens/PlanScreen.kt:84` | «Lohn» + « mit 13. Monatslohn» + « und Bonus». | Ganze Sätze mit Platzhaltern je Fall. |
| J-22 | Minor | [Belegt] | `screens/PlanScreen.kt:96` | «13. Lohn im …» + «, wie Monatslohn». | Ganze Sätze mit Platzhaltern je Fall. |
| J-23 | Minor | [Belegt] | `screens/PlanScreen.kt:158` | «Ab …: …» + « von …». | Ganze Sätze mit Platzhaltern je Fall. |
| J-24 | Minor | [Belegt] | `screens/PlanScreen.kt:194` | «Dauerauftrag am Lohntag» + «Ab …». | Ganze Sätze mit Platzhaltern je Fall. |
| J-25 | Minor | [Belegt] | `screens/ProjectionScreen.kt:120` | «Vermögen …» + «, mit deinen Annahmen». | Ganze Sätze mit Platzhaltern je Fall. |
| J-26 | Minor | [Belegt] | `screens/ProjectionScreen.kt:384` | «Im … . » / «In 5 Jahren. » + Betrag. | Ganze Sätze mit Platzhaltern je Fall. |
| J-27 | Minor | [Belegt] | `screens/ProjectionScreen.kt:915` | «Am Wochenende: Freitag davor.» + « Diesmal …». | Ganze Sätze mit Platzhaltern je Fall. |
| J-28 | Minor | [Belegt] | `screens/SavingsScreen.kt:179` | «Gespart im …» + «, erwartet». | Ganze Sätze mit Platzhaltern je Fall. |
| J-29 | Minor | [Belegt] | `screens/SavingsScreen.kt:207` | «Ziel …» + « voraussichtlich erreicht» / « erreicht». | Ganze Sätze mit Platzhaltern je Fall. |
| J-30 | Minor | [Belegt] | `screens/SavingsScreen.kt:590` | «Noch …» + « übrig» / « übrig bis Ende Jahr». | Ganze Sätze mit Platzhaltern je Fall. |
| J-31 | Minor | [Belegt] | `screens/SavingsScreen.kt:591` | Zeile darüber + «Fixkosten aus Mein Plan». | Ganze Sätze mit Platzhaltern je Fall. |
| J-32 | Minor | [Belegt] | `screens/SavingsScreen.kt:711` | «Bezahlt » / «Vorerfasst » + «… statt …». | Ganze Sätze mit Platzhaltern je Fall. |
| J-33 | Minor | [Belegt] | `screens/SettingsScreen.kt:202` | «Jeden » + Wochentag. | Ganze Sätze mit Platzhaltern je Fall. |
| J-34 | Minor | [Belegt] | `screens/YearScreen.kt:351` | Name + « (verteilt)». | Ganze Sätze mit Platzhaltern je Fall. |

### Kontrast und Accessibility

#### Kontraste unter dem Richtwert

Gerechnet nach WCAG 2.2 aus den Farbwerten in `ui/theme/Color.kt`, `Theme.kt` und `Tokens.kt`. Richtwert: Text 4.5, grosse Schrift und Bedienelemente 3.0. Die vollständige Tabelle steht unten.

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| K-01 | Minor | [Belegt] | `theme/Theme.kt:27` | Fehlerfall in Eingabefenstern: Die Feldbeschriftung wird rot auf hellgrauem Feld, 4.34 (hell). Die eigentliche Meldung darunter steht auf Weiss und ist mit 4.95 gut. | Rot minimal dunkler, z. B. `#A94B33` (4.92 auf dem Feld, 5.61 auf Weiss). |
| K-02 | Minor | [Belegt] | `theme/Color.kt:15` | Goldschrift auf hellgrauem Feld 4.43 (hell), auf Weiss 5.06 und Blattgrau 4.68 gut. | Goldschrift nur auf Weiss oder Blattgrau. |
| K-03 | Minor | [Belegt] | `theme/Theme.kt:58` | Dunkel: Nebentext auf Tonknopf-Fläche 4.49, praktisch am Richtwert. | Nur beobachten. |
| K-04 | Minor | [Belegt] | `screens/Goals.kt:171` | Sparziel: goldener Balken 2.10 auf Weiss und 1.84 auf seiner Spur (hell). Wie weit man ist, erkennt man am Balken schlecht. Der Betrag steht daneben, darum Minor. | Spur etwas dunkler oder feine Kontur in `GoldInk`. |
| K-05 | Minor | [Belegt] | `screens/Charts.kt:172` | Auswertung, nicht gewählte Monate mit 45 % Deckkraft: 2.79 hell, 2.97 dunkel. | 60 % Deckkraft. |
| K-06 | Minor | [Belegt] | `screens/MonthBookings.kt:314` | Kategorie, nicht gewählte Monate: ebenso 2.79 / 2.97. | 60 % Deckkraft. |
| K-07 | Minor | [Belegt] | `screens/SettingsScreen.kt:192` | Einstellungen, Tageskreise: Rand 1.14 auf Weiss, praktisch unsichtbar. Die Tage sehen aus wie loser Text. | Rand `outline` oder graue Füllung. |
| K-08 | Minor | [Belegt] | `screens/EditBookingScreen.kt:620` | Erfassen, Vorschläge: Rand der Chips 1.05 auf dem Blatt, praktisch unsichtbar. | Gleiche Form wie die Favoriten darüber. |
| K-09 | Minor | [Belegt] | `screens/EditBookingScreen.kt:630` | Erfassen, «Anlass: …»: ebenso. | Wie eben. |
| K-10 | Minor | [Belegt] | `screens/ProjectionScreen.kt:903` | Fixkost, Rhythmus: Rand nicht gewählter Chips 1.14 auf Weiss. | Graue Füllung wie die Kategorie-Kacheln. |
| K-11 | Minor | [Belegt] | `screens/BookingFilter.kt:241` | Filter, Zeitraum: ebenso 1.14. | Wie eben. |
| K-12 | Minor | [Belegt] | `theme/Theme.kt:33` | Allgemeine Randfarbe 1.37 auf Weiss (Favoriten, `EditBookingScreen.kt:537`). Die Schrift darin ist gut lesbar, nur die Form ist schwach. | Graue Füllung statt Rand. |
| K-13 | Minor | [Wahrscheinlich / abgeleitet] | `components/Form.kt:411` | Leeres Betragsfeld «0.00»: 3.80 hell, 3.53 dunkel. Für grosse Schrift genügend, der Platzhalter ist aber bewusst schwach. | So lassen. |

#### Gold und Hex-Farben gegen die eigene Regel

Regel in `CLAUDE.md`: Gold nur für «+», Gespartes und Bitcoin; Farben aus `ui/theme/Tokens.kt`.

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| H-01 | Major | [Belegt] | `screens/OverviewScreen.kt:343` | Übersicht, Warnzeile: Warnsymbol in Hellgold. Eine Warnung sieht damit aus wie Gespartes, direkt darunter steht «… gespart» ebenfalls in Gold. | Eigene Warnfarbe in den Tokens, z. B. `onHeaderNegative` (7.00). |
| H-02 | Major | [Belegt] | `screens/OverviewScreen.kt:344` | Dieselbe Zeile: Warntext in Hellgold. | Wie eben. |
| H-03 | Major | [Belegt] | `screens/OverviewScreen.kt:345` | Dieselbe Zeile: Pfeil in Hellgold. | Wie eben. |
| H-04 | Minor | [Belegt] | `screens/OverviewScreen.kt:363` | Dieses Hellgold ist als Hex-Wert mitten in der Seite festgelegt. | Entfernen oder in die Tokens. |
| H-05 | Major | [Belegt] | `screens/ProjectionScreen.kt:132` | Sparprojektion: Auch «Du gibst … pro Monat mehr aus als du verdienst» steht in Gold. Minus sieht aus wie Gespartes. | Bei Minus `onHeaderNegative`. |
| H-06 | Minor | [Wahrscheinlich / abgeleitet] | `screens/ProjectionScreen.kt:134` | Sparprojektion: Zeile «Ab … : …» steht immer in Gold, auch wenn der Betrag negativ ist (aus dem Code, nicht im Bild). | Bei Minus `onHeaderNegative`. |
| H-07 | Minor | [Belegt] | `screens/LockScreen.kt:102` | Sperrbildschirm: «Entsperren» als goldener Knopf. Gold ist sonst nur für «+». | Weisser Knopf wie `ProjectionScreen.kt:114`. |
| H-08 | Minor | [Belegt] | `screens/Charts.kt:59` | Diagrammfarben dunkel als Hex-Werte in der Seite. | In die Tokens. |
| H-09 | Minor | [Belegt] | `screens/Charts.kt:61` | Diagrammfarben hell als Hex-Werte in der Seite. | In die Tokens. |
| H-10 | Minor | [Belegt] | `screens/OverviewScreen.kt:673` | Jahresrückblick: «Gespart» in Grün, im Kopf derselben Seite ist Gespartes Gold. | `GoldInk`. |
| H-11 | Minor | [Belegt] | `screens/OverviewScreen.kt:777` | Monatsrückblick: ebenso. | `GoldInk`. |
| H-12 | Minor | [Belegt] | `screens/YearScreen.kt:303` | Jahresübersicht, Spalte «Gespart»: Grün. | `GoldInk`, oder Grün als Ausnahme festhalten. |

#### Festes Weiss statt `Brand.colors.onHeader`

Sichtbar ist heute kein Unterschied (gleicher Farbwert). Bei 70 und 80 % Weiss gibt es aber drei verschiedene Grautöne im Kopf neben `onHeaderMuted`.

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| X-01 | Minor | [Belegt] | `components/Form.kt:169` | Umschalter im Kopf. | `Brand.colors.onHeader`. |
| X-02 | Minor | [Belegt] | `screens/OverviewScreen.kt:135` | Titel. | `Brand.colors.onHeader`. |
| X-03 | Minor | [Belegt] | `screens/OverviewScreen.kt:143` | Auge-Symbol. | `Brand.colors.onHeader`. |
| X-04 | Minor | [Belegt] | `screens/OverviewScreen.kt:147` | Einstellungen-Symbol. | `Brand.colors.onHeader`. |
| X-05 | Minor | [Belegt] | `screens/OverviewScreen.kt:166` | Hauptzahl. | `Brand.colors.onHeader`. |
| X-06 | Minor | [Belegt] | `screens/OverviewScreen.kt:192` | Hauptzahl ohne Lohntag. | `Brand.colors.onHeader`. |
| X-07 | Minor | [Belegt] | `screens/OverviewScreen.kt:358` | Vermögen. | `Brand.colors.onHeader`. |
| X-08 | Minor | [Belegt] | `screens/SavingsScreen.kt:186` | Lohnmonat, Hauptzahl. | `Brand.colors.onHeader`. |
| X-09 | Minor | [Belegt] | `screens/SavingsScreen.kt:193` | Sparquote, 80 % Weiss. | `onHeaderMuted`. |
| X-10 | Minor | [Belegt] | `screens/SavingsScreen.kt:213` | Sparziel, 80 % Weiss. | `onHeaderMuted`. |
| X-11 | Minor | [Belegt] | `screens/SavingsScreen.kt:227` | Aus Sparzielen, 80 % Weiss. | `onHeaderMuted`. |
| X-12 | Minor | [Belegt] | `screens/SavingsScreen.kt:228` | Pfeil dazu, 80 % Weiss. | `onHeaderMuted`. |
| X-13 | Minor | [Belegt] | `screens/SavingsScreen.kt:381` | Vermögen, Hauptzahl. | `Brand.colors.onHeader`. |
| X-14 | Minor | [Belegt] | `screens/SavingsScreen.kt:529` | Kleine Zahlen, Titel in 70 % Weiss. | `onHeaderMuted`. |
| X-15 | Minor | [Belegt] | `screens/SavingsScreen.kt:530` | Kleine Zahlen. | `Brand.colors.onHeader`. |
| X-16 | Minor | [Belegt] | `screens/BookingsScreen.kt:176` | Suchsymbol. | `Brand.colors.onHeader`. |
| X-17 | Minor | [Belegt] | `screens/BookingsScreen.kt:193` | Hauptzahl. | `Brand.colors.onHeader`. |
| X-18 | Minor | [Belegt] | `screens/ProjectionScreen.kt:107` | Hinweis im Kopf. | `Brand.colors.onHeader`. |
| X-19 | Minor | [Belegt] | `screens/ProjectionScreen.kt:114` | Knopf im Kopf. | `Brand.colors.onHeader`. |
| X-20 | Minor | [Belegt] | `screens/PlanScreen.kt:78` | Hinweis im Kopf. | `Brand.colors.onHeader`. |
| X-21 | Minor | [Belegt] | `screens/LockScreen.kt:77` | Name. | `Brand.colors.onHeader`. |

#### Gerechnete Kontraste (Auswahl, alle aus den Hex-Werten)

| Paar | Hell | Dunkel |
|---|---|---|
| Haupttext auf Karte | 15.97 | 12.77 |
| Nebentext auf Karte | 5.93 | 6.86 |
| Nebentext auf Tonknopf-Fläche | 4.83 | 4.49 |
| Goldschrift auf Karte | 5.06 | 7.44 |
| Grün auf Karte | 5.32 | 7.94 |
| Rot auf Karte | 4.95 | 6.92 |
| Rot auf Tonknopf-Fläche | 4.03 | 4.53 |
| Weiss auf Kopf | 15.97 | 14.22 |
| Nebentext auf Kopf | 8.01 | 7.13 |
| Gold auf Kopf | 7.60 | 6.76 |
| Hellgold der Warnzeile auf Kopf | 9.88 | 8.80 |
| Minus auf Kopf | 7.00 | 6.23 |
| Einnahmen auf Kopf | 9.20 | 8.19 |
| Nebentext auf Suchfeld im Kopf | 5.54 | 4.89 |
| Balkenspur auf Karte | 1.14 | 1.19 |
| Randfarbe auf Karte | 1.37 | 1.52 |

**Farbe als einziges Signal:** nicht gefunden. Minus und Plus haben Vorzeichen, überschrittene Budgets den Text «überschritten», fehlende Termine den Text «Termin fehlt». [Belegt]

### Daten, Logik und States

#### Tabelle N: Rechenregeln, Rundung, Stichtage, Kurse

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| N-01 | Major | [Belegt] | `app/src/main/java/ch/privat/budget/util/BtcStanding.kt:25` | Der Rest bei Bitpanda ist «Anzahl Überweisungen × heutiger Betrag». Wird der Sparplan geändert und «Ab» bleibt stehen, gilt der neue Betrag rückwirkend für alle Monate. Im Test (7 Überweisungen à CHF 500, alles gekauft) springt der Rest nach Erhöhung auf CHF 600 von 0 auf CHF 700. Um so viel sinken «Lohnkonto» und «Frei bis zum Lohn». | Frühere Beträge wie bei Lohn und Fixkosten merken (`AmountSteps`). Regel: neue Beträge gelten erst ab ihrem Monat. |
| N-02 | Major | [Belegt] | `screens/ProjectionScreen.kt:272` | Das Fenster «Bitcoin-Sparplan» füllt «Ab» mit dem alten Startmonat aus und sagt nicht, dass ein neuer Betrag rückwirkend gilt. Wählt man stattdessen den neuen Monat, vergisst die App den noch nicht gekauften Rest davor (Test: CHF 500 fehlen, angezeigt werden 0). | «Gilt ab» wie beim Lohn, alter Rest bleibt. |
| N-03 | Major | [Belegt] | `app/src/main/java/ch/privat/budget/util/PayPeriod.kt:35` | Lohntag 1. oder 2. und der Tag fällt aufs Wochenende: Der Lohn kommt am Freitag im Vormonat, die App ordnet diese Tage aber noch dem alten Lohnmonat zu. Test Lohntag 1, August 2027: Beginn 30.7., `of(30.7.)` und `of(31.7.)` liefern trotzdem Juli. Lohntage ab dem 3. sind nicht betroffen. | Auch den nächsten Lohnmonat prüfen (`d >= start(m + 1)`). |
| N-04 | Major | [Belegt] | `BudgetViewModel.kt:970` | Gleicher Fall: «Überspringen» merkt den Monat des Zahltags (Juli) statt den Lohnmonat (August). Test: «Lohn» ist am 1.8. wieder fällig, obwohl Juli als erledigt gilt, und lässt sich so nicht abhaken. | Lohnmonat im `DueItem` mitgeben statt aus dem Datum ableiten. |
| N-05 | Minor | [Belegt] | `BudgetViewModel.kt:865` | Speichert nur einen Betrag und einen Startmonat, der frühere Betrag geht verloren (Ursache der zwei Funde oben). | Früheren Betrag mitspeichern. |
| N-06 | Minor | [Wahrscheinlich / abgeleitet] | `BudgetViewModel.kt:971` | Gleicher Fall beim 13. Monatslohn im Januar mit Lohntag 1 oder 2: gemerkt wird das Vorjahr, die Erinnerung kommt wieder. | Jahr des Lohnmonats merken. |
| N-07 | Minor | [Belegt] | `DueList.kt:91` | Der Vorschlag fürs Sparziel nimmt den Kalendermonat des Lohns statt den Lohnmonat. Kommt der Lohn am Wochenende im Vormonat, gilt der Vorschlag als schon erledigt oder zählt zum falschen Monat. | `PayPeriods.of` verwenden. |
| N-08 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/util/Recurring.kt:47` | Gleicher Fall: Am Freitag vor dem 1. ist der Lohn noch nicht «Fällig», weil nur der laufende Kalendermonat geprüft wird (Test 30.7.2027: leer). Er erscheint erst am 1. | Nächsten Monat mitprüfen. |
| N-09 | Minor | [Belegt] | `screens/EditBookingScreen.kt:291` | Betrag in EUR oder MXN eingetippt, danach oben auf «Bitcoin» gewechselt: Die Währung fällt still weg, aus «MXN 500» wird «CHF 500». Nur die Beschriftung des Feldes ändert sich. | Beim Wechsel den Betrag umrechnen oder leeren. |
| N-10 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/util/Fx.kt:30` | Buchung vor dem ältesten bekannten Tag (Liste der EZB: 90 Tage): Es gilt still der älteste Kurs, egal wie weit weg. Sichtbar nur am Datum «Kurs vom …». | Ab einigen Tagen Abstand als «ungefähr» kennzeichnen. |
| N-11 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/util/Fx.kt:30` | Umgekehrt gilt ohne Internet auch ein sehr alter Kurs für heute (Test: Kurs vom 1.1.2025 für den 30.12.2026) ohne Warnung. | Hinweis, wenn der Kurs älter als eine Woche ist. |
| N-12 | Minor | [Belegt] | `BudgetViewModel.kt:1633` | «Heute nochmals» bei einer Fremdwährung ohne bekannten Kurs übernimmt den alten CHF-Betrag, die Meldung sagt nur «Kopie für heute erstellt». | In der Meldung erwähnen. |
| N-13 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/util/PriceCheck.kt:36` | Springt der Bitcoin-Kurs um mehr als 30 % und nur eine Quelle antwortet, bleibt der alte Kurs beliebig lange stehen (Test bestätigt). Angezeigt wird «(offline)», obwohl ein Kurs geliefert wurde. | Eigener Text «neuer Kurs nicht bestätigt». |
| N-14 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/util/PriceCheck.kt:29` | Der allererste Kurs wird ungeprüft übernommen (Test: 1 Rappen pro Bitcoin wird akzeptiert). | Erstkurs mit zweiter Quelle vergleichen. |
| N-15 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/util/Btc.kt:70` | Ein Verkauf mit einem Datum vor dem Startbestand oder vor dem ersten Kauf wird im Bestand ganz ignoriert (Test: Bestand bleibt 0.01 statt 0.006), auf dem Lohnkonto zählt der Erlös aber. | Beim Speichern prüfen, ob es an diesem Datum genug Bestand gab. |
| N-16 | Minor | [Belegt] | `screens/EditBookingScreen.kt:377` | «Du hast …» beim Verkauf prüft den Bestand von heute, nicht den am gewählten Datum (Ursache des Funds oben). | Bestand am Datum rechnen. |
| N-17 | Minor | [Belegt] | `screens/OverviewScreen.kt:397` | Gewinn in Prozent wird abgeschnitten statt gerundet: 9.99 % erscheinen als 9.9 %. Sparquoten werden dagegen gerundet. | Überall runden. |
| N-18 | Minor | [Belegt] | `screens/BitcoinScreen.kt:111` | Gleiches Abschneiden auf der Bitcoin-Seite. | Überall runden. |
| N-19 | Minor | [Belegt] | `screens/SavingsScreen.kt:626` | Ist ein Konto im Minus, fehlt es in der Aufteilung des Vermögens. Die Prozente ergeben 100, die Beträge daneben aber nicht das Gesamtvermögen darüber. | Minus-Konto als eigene Zeile ohne Prozent zeigen. |
| N-20 | Minor | [Belegt] | `screens/SavingsScreen.kt:516` | Vermögenskurve: Es gibt nur Punkte für Monate, in denen die App einen Kurs geladen hat. Fehlt ein Monat, rücken die Nachbarn zusammen, als läge kein Monat dazwischen. | Lücken auf der Zeitachse stehen lassen. |
| N-21 | Minor | [Belegt] | `BudgetViewModel.kt:1375` | Der «Monatsendkurs» der Kurve ist der letzte Kurs, der im Monat beim Öffnen geladen wurde. Wer die App zuletzt am 5. öffnet, sieht unter «Ende <Monat>» den Kurs vom 5. | «Ende …» weglassen oder Datum des Kurses nennen. |
| N-22 | Minor | [Belegt] | `screens/Charts.kt:217` | Die Vermögenskurve beginnt nicht bei null, kleine Schwankungen wirken gross. Mit sichtbaren Beträgen erklärt das die Beschriftung, bei verborgenen Beträgen fehlt sie. | So lassen oder Nulllinie nur bei verborgenen Beträgen. |
| N-23 | Minor | [Belegt] | `screens/ProjectionScreen.kt:757` | Beim Monatslohn lässt sich ein Minusbetrag speichern (Test: −5000 landet in den Einstellungen). Danach gilt der Lohn als fehlend. | Nur Beträge über 0 zulassen. |
| N-24 | Minor | [Belegt] | `screens/ProjectionScreen.kt:694` | Ebenso beim Betrag des 13. Monatslohns: Minus wird angenommen und dann still wie «leer» behandelt. | Nur Beträge über 0 zulassen. |
| N-25 | Minor | [Belegt] | `screens/ProjectionScreen.kt:786` | Ebenso bei «Übrige Ausgaben»: Eine Reserve von −100 wird gespeichert und erhöht das geplante Sparen. | Nur Beträge ab 0 zulassen. |
| N-26 | Minor | [Belegt] | `screens/SetupScreen.kt:90` | Ebenso in der Ersteinrichtung beim Lohn. | Nur Beträge über 0 zulassen. |
| N-27 | Minor | [Belegt] | `screens/SetupScreen.kt:98` | Ebenso beim bezahlten Betrag für Bitcoin: Minus wird angenommen. | Nur Beträge ab 0 zulassen. |
| N-28 | Minor | [Belegt] | `screens/SetupScreen.kt:98` | «Dafür bezahlt» leer gelassen: Hier wird 0 gespeichert (zählt nicht beim Gewinn), im Fenster «Bitcoin-Startbestand» zählt dagegen der heutige Wert. Zwei Regeln für dieselbe Angabe. | Eine Regel für beide Stellen. |
| N-29 | Minor | [Belegt] | `screens/BtcOpeningDialog.kt:36` | Ein ohne Kaufbetrag gespeicherter Bestand öffnet mit «0.00» statt leer; der Hinweis «Leer lassen: Es zählt der heutige Wert» erscheint darum nicht. | Bei 0 leer anzeigen. |
| N-30 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/util/Money.kt:42` | Keine Obergrenze: Eine überlange Zahl läuft über und wird zu einem falschen Betrag (Test mit 17 Neunen). Nur bei Tippfehlern oder Einfügen möglich. | Höchstens z. B. 9 Stellen zulassen. |
| N-31 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/util/Btc.kt:29` | Dasselbe bei der Bitcoin-Menge. | Höchstens 21 Millionen zulassen. |

#### Tabelle S: Leere, ladende und fehlerhafte Zustände, Offline

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| S-01 | Major | [Belegt] | `BudgetViewModel.kt:581` | Ein unlesbarer Monat im Kursverlauf (aus einer beschädigten Sicherung) wird beim Einlesen angenommen und wirft danach bei jeder Abfrage einen Fehler (Test: `DateTimeParseException`). Die App würde ab dann beim Öffnen abstürzen. | Unlesbare Monate überspringen, wie es `Entities.kt` bei Fixkosten und Zielen tut. |
| S-02 | Major | [Belegt] | `DueList.kt:73` | Ein ungültiger Kauftag in den Einstellungen (z. B. 8, aus einer beschädigten Sicherung) wirft beim Rechnen von «Fällig» einen Fehler (Test: `DateTimeException`), auch im täglichen Erinnerungslauf. | Nur 1 bis 7 übernehmen, wie beim Monat des 13. Lohns. |
| S-03 | Minor | [Wahrscheinlich / abgeleitet] | `BudgetViewModel.kt:602` | Bleibt die App über Mitternacht offen, rechnen Kontostand und «Vorerfasst» weiter mit gestern, bis sich etwas ändert. Der Tag wird nur beim Zurückkehren neu gesetzt (`BudgetApp.kt:222`). | `today` in die Berechnung aufnehmen und um Mitternacht erneuern. |
| S-04 | Minor | [Wahrscheinlich / abgeleitet] | `BudgetViewModel.kt:611` | Ebenso der laufende Lohnmonat am Lohntag. | Wie oben. |
| S-05 | Minor | [Wahrscheinlich / abgeleitet] | `BudgetViewModel.kt:689` | Ebenso der Plan am Monatswechsel. | Wie oben. |
| S-06 | Minor | [Wahrscheinlich / abgeleitet] | `screens/OverviewScreen.kt:193` | Der Kopf zeigt «Lohntag in Mein Plan eintragen», solange «Frei bis zum Lohn» noch nicht gerechnet ist. Beim Öffnen kann das kurz aufblitzen, obwohl der Lohntag eingetragen ist. | Eigenen Zustand «wird gerechnet» unterscheiden. |
| S-07 | Minor | [Belegt] | `screens/Goals.kt:204` | Gibt es das Ziel nicht (mehr), erscheint eine leere Seite ohne Text. Bei Anlass und Sparkonto steht dort ein Satz. | `EmptyState` wie bei `OccasionScreens.kt:115`. |
| S-08 | Minor | [Belegt] | `screens/FixedDetailScreen.kt:60` | Ebenso bei einer gelöschten Fixkost. | `EmptyState`. |
| S-09 | Minor | [Belegt] | `screens/EditBookingScreen.kt:514` | Fremdwährung ohne Internet: Es steht «Noch kein Kurs geladen», ob gerade geladen wird, ob die Verbindung fehlt oder ob es fehlschlug, ist nicht erkennbar. | «Kurs wird geladen …» und «Kein Kurs (keine Verbindung)» wie beim Bitcoin. |
| S-10 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/data/FxService.kt:21` | Ursache: «noch frisch» und «keine Verbindung» liefern dieselbe Antwort. | Ergebnis unterscheiden. |
| S-11 | Minor | [Belegt] | `screens/EditBookingScreen.kt:292` | Schlägt das Laden fehl, gibt es keinen Knopf für einen zweiten Versuch. Man muss die Währung wechseln oder den Betrag von Hand eintragen. | Antippen der Kurszeile lädt neu. |
| S-12 | Minor | [Belegt] | `screens/BookingFilter.kt:210` | Ungültiger Betrag im Filter («abc», «12.345») wird still ignoriert, die Treffer sehen wie ungefiltert aus. | Feld rot mit «Ungültiger Betrag». |
| S-13 | Minor | [Belegt] | `screens/BookingFilter.kt:104` | «Ab» grösser als «Bis» ergibt einfach 0 Treffer ohne Erklärung. Beim Datum wird die andere Grenze angepasst. | Gleich lösen wie beim Datum. |
| S-14 | Minor | [Belegt] | `screens/BackupPassword.kt:76` | «Wiederherstellen» ohne Passwort macht nichts und sagt nichts. | Knopf erst mit Eingabe aktiv. |
| S-15 | Minor | [Belegt] | `screens/BtcOpeningDialog.kt:84` | Ohne Kurs und ohne Kaufbetrag bleibt «Speichern» grau; die Ersteinrichtung erlaubt dasselbe. | Eine Regel für beide. |
| S-16 | Minor | [Belegt] | `screens/SetupScreen.kt:74` | Wiederherstellen in der Ersteinrichtung beendet diese sofort. Schlägt das Einlesen fehl oder bricht man beim Passwort ab, steht man in der leeren App ohne Einrichtung. | Erst nach erfolgreichem Einlesen beenden. |
| S-17 | Minor | [Belegt] | `BudgetViewModel.kt:1332` | Jeder Fehler der automatischen Sicherung meldet «Ordner nicht mehr erreichbar», auch voller Speicher. | Speicherplatz und Ordner unterscheiden. |
| S-18 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/data/PriceService.kt:136` | Ein gesperrter Bitpanda-Schlüssel mit Antwort 403 löst keinen Hinweis aus, die App nimmt still die Ersatzquelle. Beim Prüfen gelten 401 und 403 als abgelehnt (`PriceService.kt:108`). | 403 gleich behandeln. |
| S-19 | Minor | [Wahrscheinlich / abgeleitet] | `app/src/main/java/ch/privat/budget/data/PriceService.kt:103` | «Abbrechen» während «Wird geprüft …»: Die laufende Prüfung kann den Schlüssel trotzdem noch speichern. | Vor dem Speichern prüfen, ob abgebrochen wurde. |

#### Tabelle V: «Beträge verbergen»

Geprüft wurde jede Stelle im Code, die einen Betrag, eine Bitcoin-Menge oder einen Prozentwert anzeigt. Regel in `CLAUDE.md`: «gilt überall, auch in Meldungen».

**Entscheidfrage für Yannic (gehört zu allen Zeilen mit diesem Hinweis):** Sollen bei verborgenen Beträgen auch Prozentwerte, Balken, Kurven und vorausgefüllte Eingabefelder verschwinden? Festgehalten ist dazu nichts. Vorschlag: Fertige Texte immer verbergen. Prozentwerte, Balken und Kurven zeigen lassen, weil sie keinen Betrag verraten. Eingabefelder zeigen, weil man dort bewusst etwas ändert.

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| V-01 | Major | [Belegt] | `screens/BalanceDialog.kt:85` | Kontostand abgleichen: Kontostand, Rest bei Bitpanda und Banksaldo stehen im Klartext. | `money()`. |
| V-02 | Major | [Belegt] | `screens/BalanceDialog.kt:86` | Ebenso ohne Sparplan: Kontostand im Klartext. | `money()`. |
| V-03 | Major | [Belegt] | `screens/SavingsAccountScreen.kt:160` | «Laut SpendSense: …» zeigt den Stand des Sparkontos. | `money()`. |
| V-04 | Major | [Belegt] | `screens/SavingsAccountScreen.kt:153` | Stand des Sparkontos zusätzlich vorausgefüllt im Feld. Beim Lohnkonto ist dasselbe Feld leer (`BalanceDialog.kt:74`). | Feld leer lassen wie beim Lohnkonto. |
| V-05 | Major | [Belegt] | `screens/ProjectionScreen.kt:746` | Schnitt der letzten Löhne im Klartext. | `money()`. |
| V-06 | Major | [Belegt] | `screens/ProjectionScreen.kt:721` | «Bis …»: bisheriger Lohn im Klartext. | `money()`. |
| V-07 | Major | [Belegt] | `screens/ProjectionScreen.kt:739` | Bisheriger 13. Monatslohn im Klartext. | `money()`. |
| V-08 | Major | [Belegt] | `screens/ProjectionScreen.kt:333` | Schnitt der Boni im Klartext. | `money()`. |
| V-09 | Major | [Belegt] | `screens/EditBookingScreen.kt:577` | Verkauf: ganzer Bitcoin-Bestand im Klartext. | «•••• BTC». |
| V-10 | Major | [Belegt] | `screens/EditBookingScreen.kt:578` | Ebenso der Hinweis «Du hast …». | «•••• BTC». |
| V-11 | Major | [Belegt] | `screens/EditBookingScreen.kt:738` | Stand des Sparziels («Verfügbar in …») im Klartext. | `money()` in `ShareLine`. |
| V-12 | Major | [Belegt] | `screens/Goals.kt:338` | «Höchstens …» nennt den ganzen Stand des Sparziels. | `money()`. |
| V-13 | Major | [Belegt] | `screens/BtcOpeningDialog.kt:72` | Heutiger Wert des Bestands im Klartext. | `money()`. |
| V-14 | Minor | [Belegt] | `screens/BalanceDialog.kt:101` | Unterschied zur Bank im Klartext. | `money()`. |
| V-15 | Minor | [Belegt] | `screens/BalanceDialog.kt:33` | Startsaldo als vorausgefülltes Feld. | Siehe Entscheidfrage über der Tabelle. |
| V-16 | Minor | [Belegt] | `screens/ProjectionScreen.kt:886` | Bisheriger Betrag einer Fixkost im Klartext. | `money()`. |
| V-17 | Minor | [Belegt] | `screens/ProjectionScreen.kt:141` | Sparprojektion: Bitcoin-Menge am Ende («≈ … BTC») bleibt im Kopf sichtbar, während der Betrag daneben verborgen ist. | «•••• BTC» wie auf der Bitcoin-Seite. |
| V-18 | Minor | [Belegt] | `screens/ProjectionScreen.kt:397` | Einmalige Ausgabe der Annahme im Klartext. | `moneyWhole()`. |
| V-19 | Minor | [Belegt] | `screens/ProjectionScreen.kt:389` | Selbst angenommener Bitcoin-Kurs im Klartext (Annahme, kein eigenes Geld). | So lassen oder verbergen. |
| V-20 | Minor | [Belegt] | `screens/EditBookingScreen.kt:551` | Favoriten zeigen beim Öffnen von «Neue Buchung» ihre Beträge. | `money()`. |
| V-21 | Minor | [Belegt] | `screens/EditBookingScreen.kt:784` | «Es fehlen …» im Klartext. | `money()`. |
| V-22 | Minor | [Belegt] | `screens/EditBookingScreen.kt:875` | Gemeinsamer Baustein `ShareLine`: «Mein Anteil», «Rückzahlung», «Aus dem Sparziel», «Zählt als Ausgabe». | `money()`. |
| V-23 | Minor | [Belegt] | `screens/EditBookingScreen.kt:674` | Aufteilen: Restbetrag im Klartext. | `money()`. |
| V-24 | Minor | [Belegt] | `screens/EditBookingScreen.kt:688` | Aufteilen: «Zusammen …» im Klartext. | `money()`. |
| V-25 | Minor | [Belegt] | `screens/EditBookingScreen.kt:512` | Umgerechneter CHF-Betrag im Kopf. | Siehe Entscheidfrage über der Tabelle. |
| V-26 | Minor | [Belegt] | `screens/EditBookingScreen.kt:831` | Titel des Fensters nennt den Originalbetrag. | Siehe Entscheidfrage über der Tabelle. |
| V-27 | Minor | [Belegt] | `screens/Goals.kt:343` | Monatsbetrag des Sparziels im Klartext. | `money()`. |
| V-28 | Minor | [Belegt] | `screens/CategoriesScreen.kt:487` | Bisheriges Budget im Klartext. | `money()`. |
| V-29 | Minor | [Belegt] | `screens/BookingFilter.kt:125` | Chip «von – bis» im Kopf der Suche: selbst eingetippte Grenze. | Siehe Entscheidfrage über der Tabelle. |
| V-30 | Minor | [Belegt] | `screens/BookingFilter.kt:126` | Chip «ab …», wie oben. | Siehe Entscheidfrage über der Tabelle. |
| V-31 | Minor | [Belegt] | `screens/BookingFilter.kt:127` | Chip «bis …», wie oben. | Siehe Entscheidfrage über der Tabelle. |
| V-32 | Minor | [Belegt] | `screens/BookingsScreen.kt:72` | Suche nach Betrag funktioniert auch bei verborgenen Beträgen: Wer «5200» sucht, sieht am Treffer den Betrag. | So lassen oder Betragssuche dann ausschalten. |
| V-33 | Minor | [Belegt] | `screens/EditBookingScreen.kt:177` | Übertrag bearbeiten: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-34 | Minor | [Belegt] | `screens/EditBookingScreen.kt:185` | Buchung bearbeiten: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-35 | Minor | [Belegt] | `screens/EditBookingScreen.kt:194` | Buchung in Fremdwährung bearbeiten: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-36 | Minor | [Belegt] | `screens/EditBookingScreen.kt:212` | Bitcoin-Kauf bearbeiten: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-37 | Minor | [Belegt] | `screens/EditBookingScreen.kt:213` | Bitcoin-Menge bearbeiten: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-38 | Minor | [Belegt] | `screens/EditBookingScreen.kt:238` | «Erhalten»: Summe der offenen Rückzahlungen: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-39 | Minor | [Belegt] | `screens/EditBookingScreen.kt:250` | «Fällig» ändern: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-40 | Minor | [Belegt] | `screens/EditBookingScreen.kt:264` | Neuer Bitcoin-Kauf: Betrag des letzten Kaufs, ohne dass man etwas eingetippt hat: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-41 | Minor | [Belegt] | `screens/EditBookingScreen.kt:160` | Fester Anteil: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-42 | Minor | [Belegt] | `screens/CategoriesScreen.kt:375` | Budget: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-43 | Minor | [Belegt] | `screens/CategoriesScreen.kt:379` | «Rechne mit»: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-44 | Minor | [Belegt] | `screens/Goals.kt:258` | Zielbetrag: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-45 | Minor | [Belegt] | `screens/Goals.kt:259` | «Schon zurückgelegt»: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-46 | Minor | [Belegt] | `screens/OccasionScreens.kt:66` | Budget eines Anlasses: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-47 | Minor | [Belegt] | `screens/PlanScreen.kt:244` | Sparziel pro Monat: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-48 | Minor | [Belegt] | `screens/ProjectionScreen.kt:269` | Bitcoin-Sparplan: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-49 | Minor | [Belegt] | `screens/ProjectionScreen.kt:319` | Bonus: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-50 | Minor | [Belegt] | `screens/ProjectionScreen.kt:410` | Angenommener Kurs: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-51 | Minor | [Belegt] | `screens/ProjectionScreen.kt:441` | Einmalige Ausgabe: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-52 | Minor | [Belegt] | `screens/ProjectionScreen.kt:501` | Vermögensziel: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-53 | Minor | [Belegt] | `screens/ProjectionScreen.kt:688` | Monatslohn: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-54 | Minor | [Belegt] | `screens/ProjectionScreen.kt:690` | 13. Monatslohn: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-55 | Minor | [Belegt] | `screens/ProjectionScreen.kt:769` | Übrige Ausgaben: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-56 | Minor | [Belegt] | `screens/ProjectionScreen.kt:819` | Betrag der Fixkost: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-57 | Minor | [Belegt] | `screens/ProjectionScreen.kt:827` | Anteil an der Fixkost: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-58 | Minor | [Belegt] | `screens/OverviewScreen.kt:636` | Betrag fürs Sparziel unter «Fällig»: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-59 | Minor | [Belegt] | `screens/BtcOpeningDialog.kt:35` | Bitcoin-Startbestand: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-60 | Minor | [Belegt] | `screens/BtcOpeningDialog.kt:36` | Kaufbetrag des Startbestands: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-61 | Minor | [Belegt] | `screens/CurrencySheets.kt:61` | CHF-Betrag laut Karte: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. |
| V-62 | Minor | [Belegt] | `screens/OverviewScreen.kt:398` | Gewinn oder Verlust von Bitcoin in % (Karte Konten) bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. |
| V-63 | Minor | [Belegt] | `screens/OverviewScreen.kt:677` | Sparquote im Jahresrückblick bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. |
| V-64 | Minor | [Belegt] | `screens/OverviewScreen.kt:678` | Sparquote des Vorjahrs bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. |
| V-65 | Minor | [Belegt] | `screens/OverviewScreen.kt:783` | Sparquote im Monatsrückblick, mit Vormonat bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. |
| V-66 | Minor | [Belegt] | `screens/OverviewScreen.kt:788` | Sparziel in % bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. |
| V-67 | Minor | [Belegt] | `screens/BitcoinScreen.kt:114` | Gewinn oder Verlust seit Start in % bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. |
| V-68 | Minor | [Belegt] | `screens/SavingsScreen.kt:191` | Sparquote im Kopf des Lohnmonats bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. |
| V-69 | Minor | [Belegt] | `screens/SavingsScreen.kt:197` | Sparziel in % bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. |
| V-70 | Minor | [Belegt] | `screens/SavingsScreen.kt:647` | Aufteilung des Vermögens in % bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. |
| V-71 | Minor | [Belegt] | `screens/PlanScreen.kt:215` | Sparziel in % bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. |
| V-72 | Minor | [Belegt] | `BudgetViewModel.kt:1705` | Meldung nach dem Speichern: «… % vom Budget gebraucht» (offenbar so gewollt, als Ersatz für den Betrag) bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. |
| V-73 | Minor | [Belegt] | `screens/SavingsScreen.kt:566` | Budgetbalken: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. |
| V-74 | Minor | [Belegt] | `screens/SavingsScreen.kt:632` | Balken der Vermögensaufteilung: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. |
| V-75 | Minor | [Belegt] | `screens/SavingsScreen.kt:688` | Balken der bezahlten Fixkosten: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. |
| V-76 | Minor | [Belegt] | `screens/CategoriesScreen.kt:107` | Balken «Noch zu verteilen»: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. |
| V-77 | Minor | [Belegt] | `screens/Goals.kt:136` | Balken der Sparziele: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. |
| V-78 | Minor | [Belegt] | `screens/OccasionScreens.kt:130` | Balken des Anlasses: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. |
| V-79 | Minor | [Belegt] | `screens/Charts.kt:90` | Balken der Rangliste: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. |
| V-80 | Minor | [Belegt] | `screens/Charts.kt:173` | Säulen Einnahmen und Ausgaben: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. |
| V-81 | Minor | [Belegt] | `screens/Charts.kt:247` | Vermögenskurve: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. |
| V-82 | Minor | [Belegt] | `screens/ProjectionScreen.kt:610` | Kurve der Sparprojektion: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. |

#### Tabelle U: Doppeltippen, Datenverlust, «Rückgängig»

Zum Doppeltippen: Die Tests haben die Funktionen hinter den Knöpfen zweimal direkt nacheinander aufgerufen. Ob ein echter schneller Doppeltipp auf dem Handy durchkommt, ist damit nicht bewiesen, darum `[Wahrscheinlich / abgeleitet]`. Bei Eingabefenstern ist es kaum möglich, weil sie nach dem ersten Tipp sofort verschwinden.

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| U-01 | Major | [Wahrscheinlich / abgeleitet] | `screens/ProjectionScreen.kt:878` | Neue Fixkost: kein Schutz vor zweimaligem Antippen. Im Test legen zwei schnelle Aufrufe zwei gleiche Fixkosten an, beide zählen in jeder Planung. Beim Verlassen bleibt die Seite während der Animation (220 bis 260 ms, `BudgetApp.kt:320`) noch antippbar. Der zweite Tipp schliesst zudem noch eine Seite. | `saving`-Sperre wie in `EditBookingScreen.kt:419`. |
| U-02 | Major | [Wahrscheinlich / abgeleitet] | `BudgetViewModel.kt:932` | «Zurücklegen» unter «Fällig»: Kein Schutz vor zweimaligem Antippen, nur Fixkosten haben ihn (Zeile 976). Mit Sparkonto legt laut Code jeder Aufruf einen eigenen Übertrag an, «Rückgängig» nimmt nur den letzten zurück. Getestet ist nur der Weg ohne Sparkonto, dort blieb es bei einer Einzahlung. | Marke prüfen, bevor gebucht wird. |
| U-03 | Major | [Wahrscheinlich / abgeleitet] | `BudgetViewModel.kt:1436` | Sparkonto einrichten: Die Prüfung schaut auf die Anzeige statt in die Datenbank, zwei schnelle Aufrufe legen zwei Sparkonten an (Test). Das zweite wäre in der App unsichtbar und nicht löschbar. | In der Datenbank prüfen, alles in einer Transaktion. |
| U-04 | Major | [Belegt] | `BudgetViewModel.kt:1455` | Sparkonto abgleichen mit «Startsaldo anpassen» überschreibt den alten Wert ohne «Rückgängig» und ohne Meldung. Den alten Startsaldo zeigt die App nirgends. | «Rückgängig» wie beim Buchen des Unterschieds. |
| U-05 | Major | [Belegt] | `screens/ProjectionScreen.kt:816` | Fixkost erfassen: Alle Felder überleben einen Neuaufbau der Seite nicht (Wechsel Hell/Dunkel mit «System», andere Schriftgrösse, Android beendet die App im Hintergrund). Das Formular ist danach still leer. `EditBookingScreen` und der Filter merken sich alles (`rememberSaveable`). | `rememberSaveable` für alle Felder. |
| U-06 | Minor | [Wahrscheinlich / abgeleitet] | `BudgetViewModel.kt:1409` | Kontostand abgleichen: zwei schnelle Aufrufe buchen den Unterschied zweimal (Test). | Sperre bis gespeichert. |
| U-07 | Minor | [Wahrscheinlich / abgeleitet] | `BudgetViewModel.kt:1836` | Einzahlen ins Sparziel: Mit Sparkonto legt laut Code jeder Aufruf einen eigenen Übertrag an. Ohne Sparkonto blieb es im Test bei einer Einzahlung. | Sperre bis gespeichert. |
| U-08 | Minor | [Wahrscheinlich / abgeleitet] | `screens/EditBookingScreen.kt:812` | «Heute nochmals»: ohne Sperre, zwei schnelle Tipps ergeben zwei Kopien (Test des Modells). Beim Verlassen bleibt die Seite während der Animation (220 bis 260 ms, `BudgetApp.kt:320`) noch antippbar. | `saving` setzen. |
| U-09 | Minor | [Belegt] | `components/Form.kt:476` | Der gemeinsame Speichern-Knopf hat selbst keinen Schutz. Die Eingabefenster verlassen sich darauf, dass sie nach dem ersten Tipp sofort verschwinden. | Schutz einmal hier einbauen. |
| U-10 | Minor | [Wahrscheinlich / abgeleitet] | `BudgetViewModel.kt:1319` | «Jetzt sichern» (`SettingsScreen.kt:279`) startet bei zweimaligem Antippen zwei Sicherungen gleichzeitig und meldet Erfolg nur über das geänderte Datum. | Sperre und kurze Meldung. |
| U-11 | Minor | [Belegt] | `BudgetViewModel.kt:964` | «Rückgängig» nach «Zurücklegen» (ohne Sparkonto) löscht die Marke des Vormonats, statt sie wiederherzustellen (Test). Die zwei anderen Wege machen es richtig (Zeilen 938 und 950). | `oldDone ?: ""` einsetzen. |
| U-12 | Minor | [Belegt] | `BudgetViewModel.kt:962` | Gleiche Stelle: Wurde inzwischen etwas aus dem Ziel entnommen, stimmt der Stand nach «Rückgängig» nicht genau. | Alten Stand wiederherstellen. |
| U-13 | Minor | [Belegt] | `BudgetViewModel.kt:1402` | Ebenso der Startsaldo des Lohnkontos. | «Rückgängig». |
| U-14 | Minor | [Belegt] | `BudgetViewModel.kt:1743` | Bitcoin-Startbestand «Entfernen» löscht ohne «Rückgängig» (Käufe haben es, Zeile 1783). Regel: Löschen immer mit «Rückgängig». | «Rückgängig». |
| U-15 | Minor | [Belegt] | `BudgetViewModel.kt:1747` | Startbestand ändern: alter Wert ohne «Rückgängig» weg. | «Rückgängig». |
| U-16 | Minor | [Belegt] | `BudgetViewModel.kt:1775` | Kategorie ausblenden: keine Meldung, kein «Rückgängig». Umkehrbar über «Ausgeblendet», aber ihr Budget fällt sofort aus dem Plan. | Meldung mit «Rückgängig». |
| U-17 | Minor | [Belegt] | `BudgetViewModel.kt:1850` | Einzahlen und Abheben ohne Sparkonto: keine Meldung, kein «Rückgängig». Mit Sparkonto gibt es beides (Zeile 1843). | Gleich behandeln. |
| U-18 | Minor | [Belegt] | `screens/ProjectionScreen.kt:405` | «Zurücksetzen auf «wie heute»» verwirft alle Annahmen ohne «Rückgängig». | «Rückgängig». |
| U-19 | Minor | [Belegt] | `screens/CategoriesScreen.kt:514` | «Kategorie ausblenden» im Bearbeiten-Fenster verwirft still, was man darin schon geändert hat (Name, Budget). | Änderungen mitspeichern. |
| U-20 | Minor | [Belegt] | `screens/Goals.kt:300` | «Ziel abschliessen» verwirft ebenso still Änderungen an Name, Betrag und Termin. | Änderungen mitspeichern. |
| U-21 | Minor | [Belegt] | `screens/PlanScreen.kt:258` | Sparziel: Umschalten zwischen «In Prozent» und «In CHF» löscht die Eingabe, auch beim Zurückschalten. | Beide Werte merken. |
| U-22 | Minor | [Belegt] | `screens/ProjectionScreen.kt:932` | Anteil einer Fixkost: von % auf CHF und zurück ergibt immer 50 %, auch wenn vorher 30 % stand. | Prozentwert merken. |
| U-23 | Minor | [Belegt] | `screens/ProjectionScreen.kt:927` | «Kosten teilen» aus und wieder ein: Der eigene Anteil ist weg. | Letzten Wert merken. |
| U-24 | Minor | [Belegt] | `screens/EditBookingScreen.kt:721` | Dasselbe beim Erfassen einer Ausgabe. | Prozentwert merken. |
| U-25 | Minor | [Belegt] | `screens/EditBookingScreen.kt:490` | Ausgabe, Einnahme und zurück: Die gewählte Kategorie ist weg (nötig, weil jede Art eigene Kategorien hat). | Kategorie pro Art merken. |
| U-26 | Minor | [Belegt] | `screens/CategoriesScreen.kt:431` | «Pro Monat» auf «Pro Jahr» umgeschaltet behält die Zahl: Aus 500 im Monat werden 500 im Jahr. | Betrag mal oder durch 12 vorschlagen. |
| U-27 | Minor | [Belegt] | `screens/BalanceDialog.kt:74` | Kontostand abgleichen (gerade hier wechselt man zur Bank-App): Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-28 | Minor | [Belegt] | `screens/BalanceDialog.kt:33` | Startsaldo: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-29 | Minor | [Belegt] | `screens/SavingsAccountScreen.kt:153` | Sparkonto abgleichen: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-30 | Minor | [Belegt] | `screens/SavingsAccountScreen.kt:118` | Sparkonto einrichten: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-31 | Minor | [Belegt] | `screens/BtcOpeningDialog.kt:35` | Bitcoin-Startbestand: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-32 | Minor | [Belegt] | `screens/CategoriesScreen.kt:374` | Kategorie bearbeiten: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-33 | Minor | [Belegt] | `screens/Goals.kt:257` | Sparziel bearbeiten: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-34 | Minor | [Belegt] | `screens/Goals.kt:317` | Einzahlen und Abheben: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-35 | Minor | [Belegt] | `screens/OccasionScreens.kt:63` | Anlass: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-36 | Minor | [Belegt] | `screens/PlanScreen.kt:243` | Sparziel pro Monat: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-37 | Minor | [Belegt] | `screens/ProjectionScreen.kt:688` | Monatslohn: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-38 | Minor | [Belegt] | `screens/ProjectionScreen.kt:319` | Bonus: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-39 | Minor | [Belegt] | `screens/ProjectionScreen.kt:269` | Bitcoin-Sparplan: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-40 | Minor | [Belegt] | `screens/ProjectionScreen.kt:769` | Übrige Ausgaben: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-41 | Minor | [Belegt] | `screens/ProjectionScreen.kt:501` | Vermögensziel: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-42 | Minor | [Belegt] | `screens/ProjectionScreen.kt:441` | Einmalige Ausgabe: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-43 | Minor | [Belegt] | `screens/ProjectionScreen.kt:410` | Angenommener Bitcoin-Kurs: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-44 | Minor | [Belegt] | `screens/OverviewScreen.kt:636` | Betrag fürs Sparziel: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-45 | Minor | [Belegt] | `screens/CurrencySheets.kt:61` | CHF-Betrag laut Karte: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-46 | Minor | [Belegt] | `screens/BitpandaKeyDialog.kt:34` | Bitpanda-Schlüssel (aus der Bitpanda-App kopiert): Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. |
| U-47 | Minor | [Belegt] | `screens/EditBookingScreen.kt:171` | Fälliger Posten beim Erfassen: Die Felder bleiben, aber die Verbindung zu «Fällig» geht verloren, der Posten wird nach dem Speichern nicht direkt abgehakt. | `rememberSaveable`. |
| U-48 | Minor | [Belegt] | `components/InputSheet.kt:45` | Hinunterwischen oder daneben tippen schliesst jedes Eingabefenster ohne Rückfrage, auch mit Eingaben. Ganze Seiten fragen nach («Änderungen verwerfen?»). | Bei geänderten Feldern nachfragen, mindestens bei Kategorie, Lohn und Sparziel. |
| U-49 | Minor | [Belegt] | `screens/EditBookingScreen.kt:439` | Aufgeteilter Einkauf: Die zwei Buchungen entstehen in zwei getrennten Schritten. Wird die App dazwischen beendet, fehlt eine Hälfte. | Beide in einer Transaktion. |

#### Tabelle D: Datensicherung und Umstellung der Datenbank

Alle Funde setzen eine beschädigte oder von Hand veränderte Datei voraus, ausser wo es anders steht. Mit Sicherungen, die SpendSense selbst schreibt, trat kein Fehler auf.

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| D-01 | Major | [Belegt] | `app/src/main/java/ch/privat/budget/data/Backup.kt:155` | Monate im Kursverlauf werden nicht geprüft: Eine Sicherung mit «2026-13» wird angenommen und macht die App danach unbrauchbar (siehe Zustände, `BudgetViewModel.kt:581`). | Beim Einlesen prüfen und Unlesbares weglassen. |
| D-02 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/data/Backup.kt:173` | Einstellungen werden ungeprüft übernommen (Test: Kauftag 8). | Bekannte Werte prüfen. |
| D-03 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/data/Backup.kt:122` | Unbekannte Art einer Buchung wird angenommen (Test: «XYZ»). Sie zählt dann weder als Einnahme noch als Ausgabe. | Ablehnen mit klarer Meldung. |
| D-04 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/data/Backup.kt:122` | Negative Beträge werden angenommen (Test: −5 Rappen), aus einer Ausgabe wird rechnerisch eine Einnahme. | Ablehnen. |
| D-05 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/data/Backup.kt:128` | Verweis auf ein Sparziel, das es in der Datei nicht gibt, wird übernommen (Test: 999). Kategorien und Rückzahlungen werden dagegen bereinigt. | Wie `categoryId` bereinigen. |
| D-06 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/data/Backup.kt:134` | Ebenso der Verweis auf eine Fixkost. | Bereinigen. |
| D-07 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/data/Backup.kt:196` | Ebenso der Verweis eines Übertrags auf eine Buchung. | Bereinigen. |
| D-08 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/data/Backup.kt:94` | Fehlt der Teil «accounts» ganz, erscheint eine englische Fachmeldung statt «Die Sicherung enthält kein Konto.» (Test). | `optJSONArray` wie bei den anderen. |
| D-09 | Minor | [Belegt] | `BudgetViewModel.kt:1358` | Andere Fehler zeigen den englischen Text von Android oder der Datenbank (Test: doppelte Nummer). | Verständlicher Satz, Fachtext klein darunter. |
| D-10 | Minor | [Belegt] | `BudgetViewModel.kt:1255` | Dasselbe beim Einlesen mit Passwort, z. B. bei einer unvollständigen geschützten Datei (Test: «No value for salt»). | Wie oben. |
| D-11 | Minor | [Belegt] | `app/src/main/java/ch/privat/budget/data/Backup.kt:228` | Nach dem Einlesen nennt die App nur Buchungen und Bitcoin. Ob Fixkosten, Sparziele und Überträge dabei waren, sieht man nicht. | Zahlen ergänzen. |
| D-12 | Minor | [Belegt] | `BudgetViewModel.kt:1229` | Neues Passwort: Es entsteht eine geschützte Sicherung, die älteren ungeschützten (bis 7) bleiben im Ordner liegen. Das Fenster sagt «Alle Sicherungen werden verschlüsselt». | Hinweis oder alte Dateien nach der ersten geschützten Sicherung löschen. |
| D-13 | Minor | [Wahrscheinlich / abgeleitet] | `BudgetViewModel.kt:1227` | Schlägt das Ändern eines bestehenden Passworts fehl, gilt der Schutz bis zum Neustart als aus. Eine Sicherung in dieser Zeit wäre unverschlüsselt. | Alten Zustand behalten. |
| D-14 | Minor | [Wahrscheinlich / abgeleitet] | `BudgetViewModel.kt:1306` | Gibt Android den Ordner nicht dauerhaft frei, wird der Fehler verschluckt. Die erste Sicherung klappt, spätere scheitern (dann mit Hinweis auf der Übersicht). | Fehler gleich melden. |
| D-15 | Minor | [Belegt] | `app/src/test/java/ch/privat/budget/flows/BackupRoundTripTest.kt:37` | Kein Test liest eine beschädigte oder eine echte alte Sicherungsdatei ein. Ältere Fassungen sind nur durch die `has`- und `isNull`-Abfragen im Code gedeckt. | Je eine alte und eine beschädigte Datei als Test ablegen. |

### Flow und Interaktion

#### Antippbar, aber nicht erkennbar

Regel: «Was als antippbar wahrgenommen werden könnte, ist antippbar.» Umgekehrt fehlt an diesen Stellen ein Zeichen (Pfeil), dass man tippen kann.

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| A-01 | Major | [Belegt] | `screens/Common.kt:71` | Aktionen neben Titeln («Alle», «Bearbeiten», «Mein Plan», «Neues Ziel», «Hinzufügen», «Neu», «Schliessen»): gleiche Farbe und fast gleiche Schrift wie der Titel links. Man liest zwei Überschriften nebeneinander. | Aktion mit Pfeil oder als kleiner Tonknopf; Varianten siehe Entwurf 2. |
| A-02 | Major | [Belegt] | `screens/YearScreen.kt:374` | Jahresübersicht, Einzelheiten: antippbare Zeilen sehen genau gleich aus wie die nicht antippbaren darüber (Zeile 325). | Pfeil an antippbaren Zeilen. |
| A-03 | Minor | [Belegt] | `screens/YearScreen.kt:284` | Jahresübersicht, Monatszeilen klappen auf, zeigen das aber nicht. | `FoldChevron`. |
| A-04 | Minor | [Belegt] | `screens/SavingsScreen.kt:540` | Budgetzeilen im Lohnmonat, auf der Kategorie-Seite (`MonthBookings.kt:247`, `:251`) und bei Anlässen öffnen eine Seite, ohne Pfeil. | Pfeil neben dem Namen. |
| A-05 | Minor | [Belegt] | `screens/SavingsScreen.kt:353` | Anlass ohne Budget: Zeile ohne Pfeil. | Pfeil. |
| A-06 | Minor | [Belegt] | `screens/SavingsScreen.kt:301` | «… mehr verteilt als verfügbar»: roter Text ohne Pfeil. | Pfeil. |
| A-07 | Minor | [Belegt] | `screens/SavingsScreen.kt:461` | «1 Budget überschritten» öffnet die Kategorie, bei mehreren klappt es auf: beides ohne Zeichen. | Pfeil oder `FoldChevron`. |
| A-08 | Minor | [Belegt] | `screens/SavingsScreen.kt:528` | Lohnmonat, Kopf: Einnahmen, Ausgaben und Bitcoin sind antippbar, sehen aber aus wie reine Zahlen. | Kleiner Pfeil. |
| A-09 | Minor | [Belegt] | `screens/SavingsScreen.kt:642` | Vermögen, Kopf: Aufteilung antippbar ohne Pfeil. | Kleiner Pfeil. |
| A-10 | Minor | [Belegt] | `screens/BookingsScreen.kt:190` | Buchungen, Kopf: «Ausgaben bisher» öffnet die Liste, ohne Pfeil. Auf der Übersicht hat die Hauptzahl einen. | Kleiner Pfeil. |
| A-11 | Minor | [Belegt] | `screens/BookingsScreen.kt:195` | Buchungen, Kopf: «Einnahmen» und «in Bitcoin» ohne Pfeil. | Kleiner Pfeil. |
| A-12 | Minor | [Belegt] | `components/SubPage.kt:163` | Unterseiten: Hauptzahl kann antippbar sein, ohne Zeichen. | Kleiner Pfeil, wenn antippbar. |
| A-13 | Minor | [Belegt] | `screens/CategoriesScreen.kt:195` | Kategorien und Budgets: Fixkosten-Zeilen öffnen die Fixkost, ohne Pfeil. | Pfeil. |
| A-14 | Minor | [Belegt] | `screens/OverviewScreen.kt:437` | Karte Konten: Nur eine allein stehende Kachel hat einen Pfeil, die Kacheln zu zweit nicht. | Alle oder keine. Empfehlung: keine, die Kachelform genügt. |
| A-15 | Minor | [Belegt] | `screens/EditBookingScreen.kt:801` | Einnahme, «Entlastet Kategorie … Keine»: klappt auf, ohne Zeichen. | `FormRow`. |
| A-16 | Minor | [Belegt] | `screens/CategoriesScreen.kt:497` | Kategorie, «Symbol … Ändern»: Wort statt Pfeil, einzige Zeile dieser Art. | `FoldChevron`. |
| A-17 | Minor | [Belegt] | `screens/SettingsScreen.kt:472` | Mitteilungen, «Uhrzeit … 18:00»: antippbar ohne Pfeil. | `FormRow`. |
| A-18 | Minor | [Belegt] | `screens/ProjectionScreen.kt:212` | Sparprojektion, «Gerechnet wird mit»: Die ganze Karte ist antippbar, der Pfeil steht nur in der letzten Zeile. | Nur die letzte Zeile antippbar machen. |
| A-19 | Minor | [Belegt] | `screens/OverviewScreen.kt:265` | «Fällig»: «Alle 5 anzeigen» mit «+2» rechts, ohne Klapp-Pfeil. | Ein gemeinsamer Baustein mit `FoldChevron`. |
| A-20 | Minor | [Belegt] | `screens/Charts.kt:105` | Auswertung: «Alle 20 anzeigen» ohne Zahl rechts und ohne Pfeil, also andere Machart als «Fällig». | Wie eben. |

#### Uneinheitliche Auswahl und Diagramme

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| E-01 | Minor | [Belegt] | `screens/EditBookingScreen.kt:534` | Erfassen: Favoriten sind weisse Felder mit 12 dp Ecken und 48 dp Höhe, … | Eine Form für alle Vorschläge. |
| E-02 | Minor | [Belegt] | `screens/EditBookingScreen.kt:620` | … Vorschläge aus früheren Buchungen Android-Chips mit 32 dp Höhe, … | Wie eben. |
| E-03 | Minor | [Belegt] | `screens/ProjectionScreen.kt:903` | … Rhythmus bei Fixkosten Filter-Chips mit Haarlinie, … | Eine Form für «eines aus wenigen». |
| E-04 | Minor | [Belegt] | `screens/SettingsScreen.kt:188` | … Wochentage in den Einstellungen runde Kreise, … | Wie eben. |
| E-05 | Minor | [Belegt] | `screens/SetupScreen.kt:169` | … dieselben Wochentage in der Einrichtung aber Filter-Chips. | Gleicher Baustein an beiden Orten. |
| E-06 | Minor | [Belegt] | `screens/ProjectionScreen.kt:635` | Sparprojektion: «Ziel» ist in der Legende eine durchgezogene Linie, im Diagramm (Zeile 593) eine gepunktete. | Legende gepunktet. |
| E-07 | Minor | [Belegt] | `screens/ProjectionScreen.kt:634` | Sparprojektion: «wie heute» ist in der Legende durchgezogen, im Diagramm (Zeile 608) gestrichelt. | Legende gestrichelt. |
| E-08 | Minor | [Belegt] | `screens/LockScreen.kt:102` | Sperrbildschirm: «Entsperren» ist ein Text mit Farbfläche statt eines echten Knopfs, die Fläche beim Drücken ist eckig statt rund, Höhe nicht festgelegt. | Normaler `Button`, 52 dp. |

#### Tabelle F: Alltags-Abläufe

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| F-01 | Major | [Belegt] | `BudgetApp.kt:685` | Ein offenes Eingabefenster bleibt trotz App-Sperre bedienbar. Im Test war «Kontostand abgleichen» offen, die App lag gut 2 Minuten im Hintergrund: Der Sperrbildschirm erscheint, das Fenster mit dem Kontostand liegt aber darüber und nimmt weiter Eingaben an. | Beim Sperren offene Fenster verdecken: Sperrbildschirm in ein eigenes Fenster darüber legen oder Eingabefenster beim Sperren schliessen. |
| F-02 | Major | [Belegt] | `screens/EditBookingScreen.kt:812` | «Heute nochmals» in der Bearbeitung: Wer vorher etwas geändert hat, verliert die Änderung ohne Rückfrage, und kopiert wird die alte gespeicherte Buchung. Sonst fragt die Maske bei jedem Verlassen nach. | Bei Änderungen zuerst nachfragen oder die geänderten Werte kopieren. |
| F-03 | Major | [Belegt] | `BudgetApp.kt:116` | App-Sperre wird nach einem Neuaufbau übergangen: «entsperrt» wird gemerkt, die Zeit im Hintergrund (Zeile 118) nicht. Im Test ist die Sperre eingeschaltet, nach dem Neuaufbau aber offen, ohne Fingerabdruck. Derselbe Weg gilt laut Code, wenn Android die App im Hintergrund beendet und man sie über den App-Wechsler wieder öffnet, auch nach Stunden (auf dem Handy nicht nachgestellt). | Beim Neuaufbau immer gesperrt beginnen oder den Zeitpunkt mitspeichern. |
| F-04 | Minor | [Belegt] | `components/InputSheet.kt:44` | Ursache dazu: Alle Eingabefenster (auch `AskSheet`, `DateSheet`) liegen in einem eigenen Fenster über dem App-Inhalt, der Sperrbildschirm liegt im App-Inhalt. | Eine Lösung hier wirkt für alle Fenster. |
| F-05 | Minor | [Wahrscheinlich / abgeleitet] | `screens/SettingsScreen.kt:478` | Auswahl der Uhrzeit für Mitteilungen: liegt ebenfalls in einem eigenen Fenster über der Sperre. Zeigt nur Uhrzeiten, nichts Privates. | Wie eben. |
| F-06 | Minor | [Wahrscheinlich / abgeleitet] | `screens/LockScreen.kt:41` | Der Sperrbildschirm fängt «Zurück» nicht ab. Beim erneuten Sperren wirkt die Geste auf die Seite darunter: Sie wird verlassen, oder «Eingaben verwerfen?» geht über der Sperre auf. | «Zurück» bei gesperrter App abfangen. |
| F-07 | Minor | [Belegt] | `screens/EditBookingScreen.kt:522` | Fälliger Posten, «Überspringen»: Schon eingetippte Änderungen gehen ohne Rückfrage verloren. «Rückgängig» holt nur den Posten zurück. | Bei Änderungen nachfragen. |
| F-08 | Minor | [Belegt] | `BudgetViewModel.kt:1683` | Alte Ausgabe ohne Kategorie bearbeiten: Nach dem Speichern kommt keine Bestätigung (neue Ausgaben brauchen eine Kategorie). | Kurze Meldung «Gespeichert». |
| F-09 | Minor | [Belegt] | `BudgetViewModel.kt:1684` | Ausgabe in einer Kategorie ohne Budget: ebenso keine Bestätigung. Mit «Und nächste» leeren sich nur die Felder, man sieht nicht, ob gespeichert wurde. | Wie eben, vor allem bei «Und nächste». |
| F-10 | Minor | [Belegt] | `screens/EditBookingScreen.kt:371` | Aufteilen geht nur beim Erfassen. Eine gespeicherte Buchung aufzuteilen heisst: Betrag verkleinern, zweite Buchung von Hand anlegen, Zahlung an, Datum und Betrag nochmals tippen. | Aufteilen auch beim Bearbeiten anbieten (ergibt weiterhin zwei Buchungen). |
| F-11 | Minor | [Belegt] | `screens/OverviewScreen.kt:238` | «Sicherung fehlgeschlagen», Knopf «Beheben»: öffnet die Einstellungen ganz oben. Die Datensicherung ist der siebte Abschnitt (`screens/SettingsScreen.kt:213`), man muss suchen. | Direkt zum Abschnitt springen. |
| F-12 | Minor | [Belegt] | `screens/OverviewScreen.kt:249` | «Daten sichern»: ebenso. Der Knopf sagt «Sichern», sichert aber nicht. | Direkt die Sicherung starten oder zum Abschnitt springen. |
| F-13 | Minor | [Belegt] | `screens/OverviewScreen.kt:185` | Hinweis zum Bitpanda-Schlüssel: ebenso, der Abschnitt «Bitcoin-Kurs» liegt weiter unten. | Direkt zum Abschnitt springen. |
| F-14 | Minor | [Belegt] | `BudgetViewModel.kt:1524` | Einnahme gespeichert: keine Bestätigung, weder neu noch geändert. | Kurze Meldung «Gespeichert». |

#### Tipps pro Alltags-Aufgabe (aus dem Code gezählt)

| Aufgabe | Weg | Tipps |
|---|---|---|
| Ausgabe mit Favorit | «+», Favorit, Speichern | 3 |
| Ausgabe, neues Geschäft | «+», Betrag, Weiter, «Zahlung an», Kategorie, Speichern | 4 plus Tippen |
| Ausgabe, bekanntes Geschäft | wie eben, die Kategorie kommt von selbst | 3 plus Tippen |
| Fällige Fixkost buchen | «Buchen» auf der Übersicht | 1 |
| Alles Fällige am Lohntag | «Alle buchen» | 1 |
| Buchung löschen | wischen, bei Bedarf «Rückgängig» | 1 |
| Rückzahlung erfassen | Kachel, «Erhalten», Speichern | 3 |
| Datensicherung von Hand | Zahnrad, weit nach unten scrollen, sichern, Ort wählen | 3 plus Scrollen |

## Explizit entkräftet / Bewusst so lassen

- **Runde Symbol-Knöpfe 40 × 40 dp** (Zurück, Auge, Einstellungen, Monatspfeile), Knöpfe mit 40 dp und Chips mit 32 dp messen sich klein, Android reserviert für diese Bausteine aber selbst 48 dp Tippfläche. Kein Fund. [Belegt]
- **Kästchen 24 × 24 dp bei «Offene Rückzahlungen»** (`screens/RepaymentsScreen.kt:87`): ebenso, Android reserviert 48 dp. [Belegt]
- **Der «+»-Knopf liegt im Ruhezustand über Beträgen**, verschwindet aber beim Hinunterscrollen (`BudgetApp.kt:233`). Mehr Abstand wurde ausdrücklich nicht umgesetzt (`docs/entscheidungen.md:169`).
- **Beschriftung der Navigationsleiste wächst nur bis 115 %:** Absicht, sonst bricht sie um.
- **«Buchen», «Zurücklegen», «Alle buchen» gleich breit** mit Leerraum: Absicht, die Knöpfe stehen bündig.
- **Strich «Heute» auf den Budgetbalken:** bleibt, Entscheid von Yannic.
- **Fehlende Vorlesetexte:** kein Fund, Ausbau der Vorlesefunktion steht unter «Nicht umsetzen».
- **Goldener Text auf Nachtblau für Gespartes, Sparziel und Bitcoin:** entspricht der Goldregel und ist mit 7.60 gut lesbar.
- **Umschalter und Balken in `chartPalette` mit Gold:** Das Gold der Liste wird nirgends gezeichnet (nur als Aufräumpunkt aufgeführt).
- **Englischer Kalender mit Wochenbeginn Sonntag in den Testbildern:** nur im Test, in der App setzt `MainActivity.kt:27` die Sprache.
- **Lange Namen auf zwei Zeilen** («Krankenkasse & Gesundheit», «Restaurant & Ausgang», «Bonus & 13. Monatslohn», «Rückzahlungen, 1 offen»): vorgesehen, sauber zwischen Wörtern umgebrochen.
- **Englisch «Current account»/«Savings account» und Spanisch «Cuenta de nómina»/«Cuenta de ahorro» auf der Karte Konten auf zwei Zeilen:** laut Layout-Bericht, die Kachel ist dafür gebaut (`screens/OverviewScreen.kt:433`, zwei Zeilen erlaubt).

**Aus Pass 2:**

- **Beschriftung der Diagramm-Achsen:** wird mit «Beträge verbergen» ausgeblendet (`screens/Charts.kt:149`, `screens/ProjectionScreen.kt:619`). Kein Fund.
- **Bitcoin-Kurs bleibt sichtbar, wenn Beträge verborgen sind:** öffentlicher Kurs, kein eigenes Geld.
- **Bildschirmfotos nur mit App-Sperre blockiert:** Absicht.
- **Summen in ganzen Franken können um 1 von den Zeilen abweichen:** Folge der Regel «Schätzungen in ganzen Franken».
- **Anteil wird auf den Rappen abgerundet:** höchstens 1 Rappen, der Rest zählt zur Rückzahlung, nichts geht verloren.
- **Feiertage zählen nicht, verpasste Mitteilungen kommen nicht nach, 4 Sekunden «Rückgängig», «Frei bis zum Lohn» ohne Budgets und Bonus:** alles entschieden.
- **Einstellungen des Geräts, Sicherungsordner und Passwort nicht in der Sicherung:** Absicht.
- **Kopie vor dem Einlesen, «Zuletzt gelöscht», stärkere Verschlüsselung:** abgelehnt am 25.12.2026.
- **Drehen des Handys verwirft Eingaben:** nein, die App bleibt hochkant.
- **`Projection.extrapolateMonth` und `averageVariable`:** werden nirgends benutzt, es gibt also keine Hochrechnung in der App (nur aufzuräumen).

**Aus Pass 3:**

- **«…» am Ende von Texten:** Gekürzt werden nur eigene, lange Namen, keine Beschriftungen der App. Ausnahme ist L-01.
- **`BookingRow.kt` mit «·»:** in der zweiten Zeile einer Buchung ausdrücklich erlaubt.
- **«Bezeichnung (freiwillig)» bei Überträgen und Bitcoin:** entspricht der Regel.
- **«+» unter Vermögen öffnet den Bitcoin-Kauf:** Entscheid von Yannic.
- **Kein Wechsel zwischen Buchung und Bitcoin beim Bearbeiten, Aufteilen nicht zusammen mit Anteil, Sparziel oder Fremdwährung:** Absicht.
- **Neue Buchung mit geändertem Datum oder geänderter Kategorie allein fragt beim Verlassen nicht nach:** Absicht, es ist noch nichts Eigenes eingetippt.
- **Spanisch «Coche», «Lunch», Englisch «Pay month», verschiedene Anführungszeichen je Sprache:** richtig für die jeweilige Sprache.
- **Meldung mit «Rückgängig» verschwindet beim Öffnen einer Unterseite** (`BudgetApp.kt:146`): Absicht, sonst läge sie über «Speichern».

## Blinde Flecken und Abdeckung

- **Ersteinrichtung** (`screens/SetupScreen.kt`): Alle Schritte konnten in zwei Anläufen nicht gerendert werden, nur im Code gelesen. [Nicht beurteilbar] im Bild.
- **Sperrbildschirm** (`screens/LockScreen.kt`): nur im Code gelesen.
- **Zustände mit geladenem Bitcoin-Kurs:** Im Test gibt es kein Internet, überall steht «ohne Kurs». Vermögenskurve, Gewinn und Kurszeilen fehlen darum in den Bildern.
- **Mitteilungen** und die Bildschirme von Android (Dateiauswahl, Fingerabdruck): nicht prüfbar.
- **Echtes Handy:** Statusleiste, Gestenleiste, Kameraloch, echte Tastatur und Daumenreichweite sind nur am Galaxy S25 Ultra beurteilbar.
- **130 % Schrift im Dunkelmodus** und **Englisch/Spanisch als Bild:** nicht gerendert. Für die Sprachen liegt nur der Layout-Bericht vor.
- **Tippflächen bei 130 %:** nur bei normaler Schrift ausgewertet, grössere Schrift macht sie eher höher.
- **Fehlende Grundlagen-Dateien:** `docs/quellen.md`, `docs/icon.svg`, `docs/backlog-erledigt.md` gibt es nicht, für Pass 1 ohne Folgen.
- **Hilfreich wären Handy-Bilder von:** Ersteinrichtung, Sperrbildschirm, Vermögen mit Kurs, Erfassen mit offener Tastatur.
- **Pass 2, echte Doppeltipps:** nur die Funktionen dahinter getestet, nicht der Finger auf dem Handy. [Nicht beurteilbar]
- **Pass 2, Neuaufbau und Mitternacht:** aus dem Code abgeleitet, nicht auf einem Gerät nachgestellt.
- **Pass 2, Kurse mit Internet:** Bitpanda, CoinGecko, Kraken und Europäische Zentralbank wurden nicht echt abgefragt, geprüft sind Code und nachgestellte Kurse.
- **Pass 2, Sicherungsordner:** Verhalten von Android bei vollem Speicher, gelöschtem Ordner oder Cloud-Ordnern nicht prüfbar.
- **Pass 2, echte Sicherungsdatei von Yannic:** nicht vorhanden und nicht nötig, geprüft mit erfundenen Daten.
- **Pass 3, Englisch und Spanisch:** im Text gelesen, nicht als Bilder angeschaut. Ob ein übersetzter Text knapp wirkt, stammt aus dem Layout-Bericht.
- **Pass 3, Spanisch aus Mexiko:** geprüft nach Sprachregeln, nicht von einer Person aus Mexiko gegengelesen.
- **Pass 3, Tipps:** aus dem Code gezählt. Wischen, echte Tastatur und Tempo sind nur auf dem Handy beurteilbar. [Nicht beurteilbar]
- **Pass 3, App-Sperre:** Fingerabdruck und Verhalten nach 2 Minuten auf dem echten Handy nicht geprüft, nur im Test nachgestellt.
- **Pass 3, Mitteilungen:** Text im Code gelesen, Aussehen auf dem Handy nicht geprüft.

---

# Pflicht-Output 2: UX/UI-Backlog («Heute / Neu»)

103 Punkte in Alltagssprache: 4 P0, 29 P1, 56 P2, 14 P3. Funde mit derselben Lösung stehen in einer Zeile, jede Fundnummer ist einzeln genannt. Ein Skript hat geprüft, dass alle 546 Funde genau einmal vorkommen. Neue Funktionen stehen getrennt in Pflicht-Output 4.

Pfade ohne Anfang gelten wie oben ab `app/src/main/java/ch/privat/budget/ui/`. Aufwand ist eine Schätzung.

## P0: Sofort beheben

| ID | Prio | Wo (Seite und Datei) | Heute | Neu | Aufwand | Funde |
|---|---|---|---|---|---|---|
| BL-001 | P0 | App-Sperre: `BudgetApp.kt`, `components/InputSheet.kt`, `screens/SettingsScreen.kt`, `screens/LockScreen.kt` | Ist beim Sperren ein Eingabefenster offen, bleibt es vor dem Sperrbildschirm sichtbar und bedienbar. Die Zurück-Geste wirkt ausserdem auf die Seite darunter. | Die Sperre liegt über allem, auch über Fenstern und Menüs, und fängt «Zurück» ab. Siehe Entwurf 1. | Mittel | F-01, F-04, F-05, F-06 |
| BL-002 | P0 | App-Sperre: `BudgetApp.kt` | Baut Android die App neu auf, öffnet sie ohne Fingerabdruck. Sehr wahrscheinlich auch, wenn Android sie im Hintergrund beendet hat. | Nach jedem Neuaufbau beginnt die App gesperrt, falls die Sperre eingeschaltet ist. | Klein | F-03 |
| BL-003 | P0 | Kontostand, Sparkonto, Lohn, Bitcoin, Sparziel: `screens/BalanceDialog.kt`, `screens/SavingsAccountScreen.kt`, `screens/ProjectionScreen.kt`, `screens/EditBookingScreen.kt`, `screens/Goals.kt`, `screens/BtcOpeningDialog.kt` | Trotz «Beträge verbergen» stehen Kontostand, Lohn, Bitcoin-Bestand und Zielstände in mehreren Fenstern lesbar da. | Fertige Texte zeigen überall «••••». Der Stand des Sparkontos wird nicht mehr vorausgefüllt. | Mittel | V-01, V-02, V-03, V-04, V-05, V-06, V-07, V-08, V-09, V-10, V-11, V-12, V-13 |
| BL-004 | P0 | Bitcoin-Sparplan: `../util/BtcStanding.kt`, `screens/ProjectionScreen.kt`, `BudgetViewModel.kt` | Ein neuer Betrag gilt rückwirkend für alle früheren Monate. Dadurch stimmen «Lohnkonto» und «Frei bis zum Lohn» nicht mehr. | «Gilt ab» wie beim Lohn. Frühere Monate behalten ihren Betrag, der noch nicht gekaufte Rest bleibt stehen. | Mittel | N-01, N-02, N-05 |

## P1: Wichtig

| ID | Prio | Wo (Seite und Datei) | Heute | Neu | Aufwand | Funde |
|---|---|---|---|---|---|---|
| BL-005 | P1 | Lohnmonat, Fällig: `../util/PayPeriod.kt`, `BudgetViewModel.kt`, `DueList.kt`, `../util/Recurring.kt` | Fällt ein Lohntag am 1. oder 2. aufs Wochenende, ordnet die App die Tage davor dem falschen Lohnmonat zu, und «Überspringen» wirkt nicht. Andere Lohntage sind nicht betroffen. | Lohnmonat und «Fällig» stimmen auch, wenn der Lohn schon Ende des Vormonats kommt. | Mittel | N-03, N-04, N-06, N-07, N-08 |
| BL-006 | P1 | Datensicherung einlesen: `BudgetViewModel.kt`, `DueList.kt`, `../data/Backup.kt` | Eine beschädigte Sicherung mit einem ungültigen Monat oder Kauftag wird angenommen, danach stürzt die App beim Öffnen ab. | Unlesbare Werte werden beim Einlesen weggelassen, und die App hält sie auch sonst aus. | Klein | S-01, S-02, D-01, D-02 |
| BL-007 | P1 | Buchung bearbeiten: `screens/EditBookingScreen.kt` | «Heute nochmals» verwirft ungespeicherte Änderungen ohne Rückfrage und kopiert die alte Buchung. | Bei Änderungen fragt die App zuerst nach. | Klein | F-02 |
| BL-008 | P1 | Fällig: `screens/EditBookingScreen.kt` | «Überspringen» verwirft schon Eingetipptes ohne Rückfrage. | Bei Änderungen fragt die App zuerst nach. | Klein | F-07 |
| BL-009 | P1 | Fixkost, Sparziel, Sparkonto, Einstellungen: `screens/ProjectionScreen.kt`, `BudgetViewModel.kt`, `screens/EditBookingScreen.kt`, `components/Form.kt` | Zwei schnelle Tipps können doppelt speichern: zwei Fixkosten, zwei Überträge, zwei Sparkonten, zwei Kopien. | Der Speichern-Knopf reagiert nur einmal, die Prüfung sitzt an einer gemeinsamen Stelle. | Mittel | U-01, U-02, U-03, U-06, U-07, U-08, U-09, U-10 |
| BL-010 | P1 | Kontostand und Sparkonto abgleichen: `BudgetViewModel.kt` | «Startsaldo anpassen» überschreibt den alten Wert ohne «Rückgängig». | Meldung mit «Rückgängig», wie beim Buchen des Unterschieds. | Klein | U-04, U-13 |
| BL-011 | P1 | Fixkost erfassen: `screens/ProjectionScreen.kt` | Baut Android die Seite neu auf (z. B. Wechsel auf Dunkel), ist das halb ausgefüllte Formular still leer. | Alle Eingaben bleiben stehen, wie bei Buchungen. | Klein | U-05 |
| BL-012 | P1 | Übersicht, Karte Konten: `screens/OverviewScreen.kt` | Bei grosser Schrift ist die letzte Ziffer des Betrags abgeschnitten. | Der Betrag wird kleiner statt abgeschnitten. | Klein | G-01 |
| BL-013 | P1 | Übersicht, Kopf: `screens/OverviewScreen.kt` | Bei grosser Schrift schrumpft der Pfeil neben «… gespart» zu einem Punkt. | Der Text bricht um, der Pfeil behält seine Grösse. | Klein | G-02 |
| BL-014 | P1 | Filter, Fixkost: `components/Form.kt`, `screens/ProjectionScreen.kt` | Umschalter schneiden bei grosser Schrift Wörter ab («Einnahm», «Karte / Lastschri»). | Die Schrift im Umschalter wird bei Platzmangel kleiner. | Klein | G-03, G-04 |
| BL-015 | P1 | Fixkost, Kategorie, Lohn, Filter: `components/Form.kt`, `screens/BookingFilter.kt` | Bei grosser Schrift ist der Wert rechts abgeschnitten, man sieht nicht, ab wann ein Betrag gilt. | Bei Platzmangel steht der Wert auf einer zweiten Zeile. | Klein | G-05, G-06 |
| BL-016 | P1 | Lohnmonat, Fixkosten: `screens/SavingsScreen.kt` | «Bezahlt 429.00 statt …»: Bei grosser Schrift fehlt der geplante Betrag, über den man entscheiden soll. | Die Zeile darf zweizeilig werden. | Klein | G-07 |
| BL-017 | P1 | Vermögen, Kopf: `screens/SavingsScreen.kt` | Bei grosser Schrift kleben Betrag und Prozent zusammen. | Prozentspalte passt sich an und hat Abstand. | Klein | G-08 |
| BL-018 | P1 | Lohnmonat, Kopf: `screens/SavingsScreen.kt` | Bei grosser Schrift wird «Bitcoin gekauft» zu «Bitcoin». | Zwei Zeilen erlaubt. | Klein | G-09 |
| BL-019 | P1 | Kategorie-Kacheln: `components/Form.kt` | Bei grosser Schrift brechen Namen mitten im Wort ohne Trennstrich («Rückerstattu / ng»). | Trennstrich oder etwas kleinere Schrift. | Klein | G-10, G-17 |
| BL-020 | P1 | Einkauf aufteilen: `screens/EditBookingScreen.kt` | «Zweite Kategorie» ist abgeschnitten, obwohl daneben Platz leer ist. | Der Text nutzt die ganze freie Breite. | Klein | L-01, G-12 |
| BL-021 | P1 | Einstellungen: `screens/SettingsScreen.kt` | Erklärtexte stossen direkt an den Schalter. | 16 dp Abstand. | Klein | L-02, L-03 |
| BL-022 | P1 | Jahresübersicht, Einzelheiten: `screens/YearScreen.kt` | Antippbare Zeilen sind 26 dp hoch, liegen dicht aufeinander und sehen aus wie reiner Text. | 48 dp hoch und mit Pfeil, der Monat zeigt seinen Klapp-Pfeil. Siehe Entwurf 3. | Mittel | T-01, T-21, T-22, A-02, A-03 |
| BL-023 | P1 | Übersicht, Vermögen, Buchungen, Auswertung, Sparkonto, Budgets: `screens/CategoriesScreen.kt`, `screens/SavingsScreen.kt`, `screens/OverviewScreen.kt`, `screens/Common.kt`, `screens/Charts.kt`, `screens/BookingsScreen.kt` | Zeilen, die direkt untereinander liegen, sind zu niedrig. Man tippt leicht daneben. | Jede antippbare Zeile 48 dp hoch. | Mittel | T-02, T-03, T-04, T-05, T-06, T-07, T-08, T-09, T-10, T-17 |
| BL-024 | P1 | Übersicht, Kopf: `screens/OverviewScreen.kt` | Die Warnzeile ist golden wie das Gesparte direkt darunter. | Warnungen in der hellen Minusfarbe. Gold bleibt für Gespartes. Siehe Entwurf 2. | Klein | H-01, H-02, H-03, H-04 |
| BL-025 | P1 | Sparprojektion: `screens/ProjectionScreen.kt` | Auch «Du gibst … mehr aus» steht in Gold. | Minus in der hellen Minusfarbe. | Klein | H-05, H-06 |
| BL-026 | P1 | Alle Seiten mit Titelaktionen: `screens/Common.kt` | «Alle», «Bearbeiten», «Neues Ziel» sehen aus wie eine zweite Überschrift. | Mit Pfeil (Variante A) oder als kleiner Knopf (Variante B). Siehe Entwurf 2. | Mittel | A-01 |
| BL-027 | P1 | Bitpanda-Schlüssel: `screens/BitpandaKeyDialog.kt`, `CategoryIcons.kt` | Das Feld heisst auf Englisch «Spanner» und auf Spanisch «Llave de tuercas». | Eigener Text für das Feld. Das Symbol heisst «Schraubenschlüssel». | Klein | Q-01, Q-02 |
| BL-028 | P1 | Mehrere Seiten, Spanisch: `screens/OverviewScreen.kt`, `components/Form.kt`, `screens/BookingFilter.kt`, `screens/EditBookingScreen.kt` | Falsche Formen: «faltan 1 día», «Todo» statt «Todas/Todos», «Ninguna» statt «Ninguno». | Richtige Form an jeder Stelle. | Klein | Q-03, Q-04, Q-05, Q-06, Q-07, Q-08 |
| BL-029 | P1 | Mehrere Fenster: `screens/BalanceDialog.kt`, `screens/ProjectionScreen.kt`, `screens/EditBookingScreen.kt`, `screens/Goals.kt`, `screens/CategoriesScreen.kt` | Kleinere Beträge bleiben trotz «Beträge verbergen» lesbar: Unterschied zur Bank, Favoriten, Anteile, bisheriges Budget, Annahmen. | Fertige Texte zeigen «••••». | Mittel | V-14, V-16, V-17, V-18, V-20, V-21, V-22, V-23, V-24, V-27, V-28 |
| BL-030 | P1 | Buchung speichern: `BudgetViewModel.kt` | Nach dem Speichern kommt oft keine Bestätigung (Einnahme, Kategorie ohne Budget). Bei «Und nächste» leeren sich nur die Felder. | Kurze Meldung «Gespeichert». | Klein | F-08, F-09, F-14 |
| BL-031 | P1 | Übersicht: `screens/OverviewScreen.kt` | «Beheben», «Sichern» und der Hinweis zum Schlüssel öffnen die Einstellungen ganz oben. Man muss den Abschnitt suchen. | Die Seite springt direkt zum passenden Abschnitt. | Klein | F-11, F-12, F-13 |
| BL-032 | P1 | Mehrere Seiten: `screens/SavingsScreen.kt`, `screens/BookingsScreen.kt`, `screens/OccasionScreens.kt`, `screens/AnalysisScreen.kt`, `screens/MonthBookings.kt` | Texte nennen noch die alte «Bezeichnung», obwohl die Felder «Zahlung an» und «Wofür» heissen. Der Link sagt «Geschäft». | Überall die heutigen Feldnamen. | Klein | C-11, C-31, C-32, C-33, C-34, C-35 |
| BL-033 | P1 | Buchung, Fremdwährung: `screens/EditBookingScreen.kt` | Wechselt man nach «MXN 500» auf Bitcoin, wird daraus still «CHF 500». | Betrag umrechnen oder leeren. | Klein | N-09 |

## P2: Verbesserungen

| ID | Prio | Wo (Seite und Datei) | Heute | Neu | Aufwand | Funde |
|---|---|---|---|---|---|---|
| BL-034 | P2 | Bitcoin verkaufen: `../util/Btc.kt`, `screens/EditBookingScreen.kt` | Ein Verkauf vor dem ersten Kauf wird im Bestand ignoriert, zählt aber auf dem Lohnkonto. Geprüft wird nur der Bestand von heute. | Beim Speichern zählt der Bestand am gewählten Datum. | Mittel | N-15, N-16 |
| BL-035 | P2 | Fremdwährung: `../util/Fx.kt`, `BudgetViewModel.kt` | Sehr alte oder weit entfernte Kurse gelten ohne Warnung, auch bei «Heute nochmals». | Alter Kurs wird als «ungefähr» gekennzeichnet. | Klein | N-10, N-11, N-12 |
| BL-036 | P2 | Bitcoin-Kurs: `../util/PriceCheck.kt` | Springt der Kurs stark und antwortet nur eine Quelle, steht «offline». Der allererste Kurs wird nie geprüft. | Eigener Text «neuer Kurs nicht bestätigt», Erstkurs mit zweiter Quelle vergleichen. | Mittel | N-13, N-14 |
| BL-037 | P2 | Bitcoin: `screens/OverviewScreen.kt`, `screens/BitcoinScreen.kt` | Gewinn in Prozent wird abgeschnitten statt gerundet. | Überall gleich runden. | Klein | N-17, N-18 |
| BL-038 | P2 | Vermögen: `screens/SavingsScreen.kt` | Ein Konto im Minus fehlt in der Aufteilung, die Summe passt dann nicht. | Eigene Zeile ohne Prozent. | Klein | N-19 |
| BL-039 | P2 | Vermögenskurve: `screens/SavingsScreen.kt`, `BudgetViewModel.kt` | Fehlende Monate rücken zusammen, «Ende November» kann ein Kurs vom 5. sein. | Lücken stehen lassen, Datum des Kurses nennen. | Mittel | N-20, N-21 |
| BL-040 | P2 | Lohn, Übrige Ausgaben, Einrichtung: `screens/ProjectionScreen.kt`, `screens/SetupScreen.kt` | Minusbeträge lassen sich speichern. | Nur sinnvolle Beträge zulassen. | Klein | N-23, N-24, N-25, N-26, N-27 |
| BL-041 | P2 | Bitcoin-Startbestand: `screens/SetupScreen.kt`, `screens/BtcOpeningDialog.kt` | Ohne Kaufbetrag gelten an zwei Orten zwei Regeln, und das Feld zeigt «0.00» statt leer. | Eine Regel für beide Orte. | Klein | N-28, N-29, S-15 |
| BL-042 | P2 | Betragsfelder: `../util/Money.kt`, `../util/Btc.kt` | Überlange Zahlen ergeben still einen falschen Betrag. | Obergrenze mit Hinweis. | Klein | N-30, N-31 |
| BL-043 | P2 | Ganze App: `BudgetViewModel.kt` | Bleibt die App über Mitternacht offen, rechnet sie bis zur nächsten Änderung mit gestern. | Um Mitternacht rechnet sie neu. | Mittel | S-03, S-04, S-05 |
| BL-044 | P2 | Übersicht: `screens/OverviewScreen.kt` | Beim Öffnen kann kurz «Lohntag eintragen» aufblitzen, obwohl er eingetragen ist. | Hinweis erst, wenn fertig gerechnet ist. | Klein | S-06 |
| BL-045 | P2 | Sparziel, Fixkost, Rückzahlungen, Sparkonto, Anlass: `screens/Goals.kt`, `screens/FixedDetailScreen.kt`, `screens/RepaymentsScreen.kt`, `screens/SavingsAccountScreen.kt`, `screens/OccasionScreens.kt` | Leere Seiten zeigen nichts oder nur einen Titel mit unnötigem Leerraum. | Kurzer Satz, wie auf den anderen Seiten. | Klein | S-07, S-08, C-21, C-22, C-23 |
| BL-046 | P2 | Fremdwährung ohne Internet: `screens/EditBookingScreen.kt`, `../data/FxService.kt` | Man sieht nicht, ob der Kurs lädt oder die Verbindung fehlt. Ein zweiter Versuch ist nicht möglich. | «Kurs wird geladen» oder «Keine Verbindung», Antippen lädt neu. | Mittel | S-09, S-10, S-11 |
| BL-047 | P2 | Filter: `screens/BookingFilter.kt` | Ungültige Beträge werden still ignoriert, «ab» grösser als «bis» ergibt 0 Treffer. | Fehler am Feld zeigen, Grenzen anpassen wie beim Datum. | Klein | S-12, S-13 |
| BL-048 | P2 | Sicherung mit Passwort: `screens/BackupPassword.kt` | «Wiederherstellen» ohne Passwort macht nichts. | Knopf erst mit Eingabe aktiv. | Klein | S-14 |
| BL-049 | P2 | Ersteinrichtung: `screens/SetupScreen.kt`, `BudgetApp.kt` | Wiederherstellen beendet die Einrichtung sofort. Klappt es nicht, steht man in der leeren App, und die Meldung verweist auf den falschen Ort. | Erst nach Erfolg beenden, Meldung berichtigen. | Klein | S-16, C-28 |
| BL-050 | P2 | Automatische Sicherung: `BudgetViewModel.kt` | Jeder Fehler heisst «Ordner nicht mehr erreichbar», ein nicht dauerhaft freigegebener Ordner fällt erst später auf. | Ursache nennen und gleich melden. | Klein | S-17, D-14 |
| BL-051 | P2 | Bitpanda-Schlüssel: `../data/PriceService.kt` | Ein gesperrter Schlüssel fällt nicht auf. Nach «Abbrechen» kann er trotzdem gespeichert werden. | Hinweis zeigen, Abbrechen gilt. | Klein | S-18, S-19 |
| BL-052 | P2 | Sparziel unter «Fällig»: `BudgetViewModel.kt` | «Rückgängig» stellt Marke und Stand nicht genau wieder her. | Genau der alte Zustand. | Klein | U-11, U-12 |
| BL-053 | P2 | Bitcoin, Kategorie, Sparziel, Sparprojektion: `BudgetViewModel.kt`, `screens/ProjectionScreen.kt` | Einige Änderungen haben kein «Rückgängig»: Startbestand, Kategorie ausblenden, Einzahlen ohne Sparkonto, Annahmen zurücksetzen. | Überall Meldung mit «Rückgängig». | Mittel | U-14, U-15, U-16, U-17, U-18 |
| BL-054 | P2 | Kategorie, Sparziel: `screens/CategoriesScreen.kt`, `screens/Goals.kt` | «Ausblenden» und «Ziel abschliessen» verwerfen still, was man im Fenster schon geändert hat. | Änderungen werden mitgespeichert. | Klein | U-19, U-20 |
| BL-055 | P2 | Masken mit Umschalter: `screens/PlanScreen.kt`, `screens/ProjectionScreen.kt`, `screens/EditBookingScreen.kt` | Hin- und Herschalten löscht die Eingabe (Prozent/CHF, Kosten teilen, Ausgabe/Einnahme). | Die App merkt sich beide Werte. | Mittel | U-21, U-22, U-23, U-24, U-25 |
| BL-056 | P2 | Budget: `screens/CategoriesScreen.kt` | Aus 500 pro Monat werden beim Umschalten 500 pro Jahr. | Betrag mal oder durch 12 vorschlagen. | Klein | U-26 |
| BL-057 | P2 | Alle Eingabefenster: `screens/BalanceDialog.kt`, `screens/SavingsAccountScreen.kt`, `screens/BtcOpeningDialog.kt`, `screens/CategoriesScreen.kt`, `screens/Goals.kt`, `screens/OccasionScreens.kt`, `screens/PlanScreen.kt`, `screens/ProjectionScreen.kt`, `screens/OverviewScreen.kt`, `screens/CurrencySheets.kt`, `screens/BitpandaKeyDialog.kt`, `screens/EditBookingScreen.kt` | Baut Android die Seite neu auf, ist die Eingabe weg. | Eingaben bleiben stehen. | Mittel | U-27, U-28, U-29, U-30, U-31, U-32, U-33, U-34, U-35, U-36, U-37, U-38, U-39, U-40, U-41, U-42, U-43, U-44, U-45, U-46, U-47 |
| BL-058 | P2 | Alle Eingabefenster: `components/InputSheet.kt` | Hinunterwischen verwirft Eingaben ohne Rückfrage. | Bei geänderten Feldern nachfragen. | Mittel | U-48 |
| BL-059 | P2 | Einkauf aufteilen: `screens/EditBookingScreen.kt` | Die zwei Buchungen entstehen in zwei Schritten. | In einem Schritt, ganz oder gar nicht. | Klein | U-49 |
| BL-060 | P2 | Buchung bearbeiten: `screens/EditBookingScreen.kt` | Aufteilen geht nur beim Erfassen. | Auch beim Bearbeiten möglich. | Mittel | F-10 |
| BL-061 | P2 | Datensicherung einlesen: `../data/Backup.kt` | Ungültige Buchungen, Minusbeträge und Verweise ins Leere werden übernommen. | Prüfen, bereinigen oder mit klarer Meldung ablehnen. | Mittel | D-03, D-04, D-05, D-06, D-07 |
| BL-062 | P2 | Datensicherung einlesen: `../data/Backup.kt`, `BudgetViewModel.kt` | Fehler erscheinen teils auf Englisch in Fachsprache. | Verständlicher Satz. | Klein | D-08, D-09, D-10 |
| BL-063 | P2 | Datensicherung einlesen: `../data/Backup.kt` | Nach dem Einlesen fehlen in der Meldung Fixkosten, Sparziele und Überträge. | Zahlen ergänzen. | Klein | D-11 |
| BL-064 | P2 | Sicherung mit Passwort: `BudgetViewModel.kt` | Alte ungeschützte Sicherungen bleiben im Ordner. Schlägt eine Passwort-Änderung fehl, ist der Schutz bis zum Neustart aus. | Hinweis auf alte Dateien, alter Schutz bleibt bestehen. | Klein | D-12, D-13 |
| BL-065 | P2 | Tests: `app/src/test/java/ch/privat/budget/flows/BackupRoundTripTest.kt` | Kein Test liest eine alte oder beschädigte Sicherung ein. | Zwei Beispieldateien als Test. | Klein | D-15 |
| BL-066 | P2 | Mehrere Seiten: `screens/OverviewScreen.kt`, `screens/SavingsScreen.kt`, `screens/BookingsScreen.kt`, `components/Form.kt`, `screens/EditBookingScreen.kt`, `screens/SettingsScreen.kt`, `screens/CategoriesScreen.kt` | Einzeln stehende Tippflächen und kleine Knöpfe unter 48 dp. | 48 dp Tippfläche, kleine Knöpfe 40 dp hoch. | Mittel | T-11, T-12, T-13, T-14, T-15, T-16, T-18, T-19, T-20, T-23, T-24, T-25, T-26, T-27, T-28, T-29, T-30, T-31 |
| BL-067 | P2 | Mehrere Seiten: `screens/SavingsScreen.kt`, `screens/BookingsScreen.kt`, `components/SubPage.kt`, `screens/CategoriesScreen.kt`, `screens/OverviewScreen.kt`, `screens/EditBookingScreen.kt`, `screens/SettingsScreen.kt`, `screens/ProjectionScreen.kt`, `screens/Charts.kt` | Antippbare Zeilen ohne Zeichen: Budgets, Aufteilung, Kopfzahlen, Symbol, Uhrzeit und weitere. | Kleiner Pfeil oder Klapp-Pfeil, überall gleich. | Mittel | A-04, A-05, A-06, A-07, A-08, A-09, A-10, A-11, A-12, A-13, A-14, A-15, A-16, A-17, A-18, A-19, A-20 |
| BL-068 | P2 | Erfassen, Fixkost, Einstellungen, Einrichtung: `screens/EditBookingScreen.kt`, `screens/ProjectionScreen.kt`, `screens/SettingsScreen.kt`, `screens/SetupScreen.kt` | Mehrere Formen, um eines aus wenigen zu wählen (Felder, Chips, Kreise). | Eine Form. | Mittel | E-01, E-02, E-03, E-04, E-05 |
| BL-069 | P2 | Erfassen, Fixkost, Filter, Einstellungen: `screens/SettingsScreen.kt`, `screens/EditBookingScreen.kt`, `screens/ProjectionScreen.kt`, `screens/BookingFilter.kt`, `theme/Theme.kt` | Ränder von Chips und Tageskreisen sind kaum sichtbar. | Graue Füllung statt Haarlinie. | Klein | K-07, K-08, K-09, K-10, K-11, K-12 |
| BL-070 | P2 | Sparprojektion: `screens/ProjectionScreen.kt` | Linien in der Legende sehen anders aus als im Diagramm, die «0» liegt auf der Kurve. | Legende wie im Diagramm, Beschriftung daneben. | Klein | E-06, E-07, L-11 |
| BL-071 | P2 | Sperrbildschirm: `screens/LockScreen.kt` | «Entsperren» ist goldener Text statt eines Knopfs. | Weisser Knopf, 52 dp. Siehe Entwurf 1. | Klein | E-08, H-07, R-25 |
| BL-072 | P2 | Rückblick, Jahresübersicht: `screens/OverviewScreen.kt`, `screens/YearScreen.kt` | «Gespart» steht in Grün, im Kopf in Gold. | Eine Farbe. Frage 5. | Klein | H-10, H-11, H-12 |
| BL-073 | P2 | Sparziel, Auswertung, Kategorie: `screens/Goals.kt`, `screens/Charts.kt`, `screens/MonthBookings.kt` | Goldener Balken und blasse Säulen sind schwach sichtbar. | Etwas mehr Kontrast. | Klein | K-04, K-05, K-06 |
| BL-074 | P2 | Eingabefenster: `theme/Theme.kt`, `theme/Color.kt` | Rote Beschriftung und Goldschrift auf Grau liegen knapp unter dem Richtwert. | Rot minimal dunkler, Goldschrift nur auf Weiss. | Klein | K-01, K-02 |
| BL-075 | P2 | Mehrere Seiten: `components/Form.kt`, `screens/EditBookingScreen.kt`, `screens/BalanceDialog.kt`, `screens/Goals.kt`, `screens/PlanScreen.kt`, `screens/CategoriesScreen.kt` | Beschriftungen und Knöpfe enden 8 dp neben dem Rand, manche Fenster haben zu viel Leerraum unter dem Feld. | Bündig und gleiche Abstände. | Klein | L-04, L-05, L-06, L-07, L-08, L-09, L-10 |
| BL-076 | P2 | Einstellungen, Einzahlen, Lohnmonat, Jahresübersicht: `components/Form.kt`, `screens/SettingsScreen.kt`, `screens/SavingsScreen.kt`, `screens/YearScreen.kt` | Bei grosser Schrift unschöne Umbrüche. | Wert auf eigene Zeile, Währung und Betrag bleiben zusammen. | Klein | G-11, G-13, G-14, G-15, G-16 |
| BL-077 | P2 | Sparziele: `screens/Goals.kt`, `BudgetViewModel.kt` | Drei Wörter fürs Ende eines Ziels: eingelöst, abschliessen, abgeschlossen. | Ein Wort. | Klein | C-37, C-38, C-39, C-40 |
| BL-078 | P2 | Mein Plan, Budgets, Übersicht, Lohnmonat: `screens/PlanScreen.kt`, `screens/CategoriesScreen.kt`, `screens/OverviewScreen.kt`, `screens/SavingsScreen.kt` | Der Sparbetrag pro Monat hat drei Namen. | Überall «Sparziel pro Monat». | Klein | C-41, C-42, C-43, C-44 |
| BL-079 | P2 | Mehrere Seiten: `screens/ProjectionScreen.kt`, `screens/PlanScreen.kt`, `screens/SetupScreen.kt`, `screens/BalanceDialog.kt`, `screens/SavingsAccountScreen.kt`, `screens/AnalysisScreen.kt`, `screens/CategoriesScreen.kt`, `screens/SavingsScreen.kt` | Verschiedene Wörter für dasselbe: 13. Lohn, laut Bank-App, kein/ohne Budget, «/ Mt.», Trag/Trage. | Je ein Ausdruck. | Klein | C-12, C-13, C-45, C-46, C-47, C-48, C-49, C-50, C-51, C-52, C-53, C-54, C-55 |
| BL-080 | P2 | Übersicht, Sparprojektion, Einrichtung, Jahresübersicht: `screens/ProjectionScreen.kt`, `screens/OverviewScreen.kt`, `screens/YearScreen.kt`, `screens/SetupScreen.kt`, `BudgetViewModel.kt`, `screens/SettingsScreen.kt` | Kommafehler, «Gespart in 2026», Pfeile im Text, Sätze ohne Punkt, unnötige Bindestriche. | Berichtigen. | Klein | C-25, C-26, C-27, C-29, C-56, C-57, C-58, C-59, C-60, C-61, C-62 |
| BL-081 | P2 | Mitteilung: `../notify/Reminders.kt` | «Zum Erfassen antippen.» ist eine Tipp-Anleitung. | Weglassen oder «Bereit zum Erfassen.» | Klein | C-30 |
| BL-082 | P2 | Erfassen: `screens/EditBookingScreen.kt` | «Und nächste» sagt nicht, dass gespeichert wird. Unlesbares im Betrag heisst «Betrag fehlt». | Klarer Knopftext, «Ungültiger Betrag». | Klein | C-10, C-36 |
| BL-083 | P2 | Bitcoin: `screens/BitcoinScreen.kt` | Die Seite sagt nicht, dass der Gewinn ohne Gebühren gerechnet ist. | «So wird gerechnet» am Seitenende. | Klein | C-63 |
| BL-084 | P2 | Lohnmonat, Kategorie, Filter, Fällig: `screens/SavingsScreen.kt`, `screens/MonthBookings.kt`, `screens/BookingFilter.kt`, `screens/OverviewScreen.kt` | Infos mit «·» aneinandergereiht. | Eigene Zeile, «Filter (2)». | Klein | C-14, C-15, C-16, C-17 |
| BL-085 | P2 | Kategorie, Suche: `screens/MonthBookings.kt`, `screens/BookingsScreen.kt` | «CHF» und Vorzeichen stehen nicht überall am selben Ort. | Eine Schreibweise. | Klein | C-18, C-24 |
| BL-086 | P2 | Übersicht, Jahresübersicht, Lohnmonat: `screens/OverviewScreen.kt`, `screens/Common.kt`, `screens/YearScreen.kt`, `../util/PayPeriod.kt` | Daten im nächsten Jahr stehen ohne Jahr. Der Vorlesetext sagt noch «Zum Monat». | Jahr dazu, «Zum Lohnmonat». | Klein | Q-09, Q-10, Q-11, Q-12, Q-13 |
| BL-087 | P2 | Alle Hauptbereiche, Einstellungen: `theme/Type.kt`, `screens/SettingsScreen.kt`, `screens/SavingsScreen.kt`, `screens/OverviewScreen.kt`, `screens/BookingsScreen.kt` | Hauptzahlen in zwei Grössen, gleiche Zeilentitel mal fett, mal normal, Bindestriche zu breit. | Eine Grösse, eine Schrift, schmale Bindestriche. | Klein | C-01, C-02, C-03, C-04, C-05, C-06, C-07, C-08, C-09 |
| BL-088 | P2 | Passwort-Fenster: `screens/BackupPassword.kt` | Einleitung in der Hauptfarbe statt grau. | Grau. | Klein | C-19, C-20 |
| BL-089 | P2 | Mehrere Seiten: `screens/Goals.kt`, `screens/OverviewScreen.kt`, `screens/SavingsScreen.kt`, `screens/ProjectionScreen.kt`, `screens/SettingsScreen.kt`, `screens/EditBookingScreen.kt`, `screens/SetupScreen.kt`, `screens/FixedDetailScreen.kt`, `screens/Common.kt` | Knöpfe für dasselbe sind verschieden hoch oder verschieden gebaut. «Schliessen» ist teils der kräftige Hauptknopf. | Gleiche Bausteine und Höhen, «Schliessen» immer hell. | Mittel | B-07, B-08, B-09, B-10, B-11, B-12, B-13, B-14, B-15, B-16, B-17, B-18, B-19, B-20, B-21, B-22, B-23, B-24, B-25, B-26, B-27, B-28, B-29 |

## P3: Feinschliff und Prüfung

| ID | Prio | Wo (Seite und Datei) | Heute | Neu | Aufwand | Funde |
|---|---|---|---|---|---|---|
| BL-090 | P3 | Mehrere Seiten: `screens/OverviewScreen.kt`, `screens/SavingsScreen.kt`, `screens/BookingsScreen.kt`, `screens/YearScreen.kt`, `screens/AnalysisScreen.kt`, `screens/Common.kt`, `screens/Charts.kt`, `screens/CategoriesScreen.kt`, `components/Form.kt`, `screens/SettingsScreen.kt`, `screens/OccasionScreens.kt`, `screens/ProjectionScreen.kt` | Pfeile haben verschiedene Grössen und Abstände. | Ein gemeinsamer Baustein. | Klein | P-01, P-02, P-03, P-04, P-05, P-06, P-07, P-08, P-09, P-10, P-11, P-12, P-13, P-14, P-15, P-16, P-17, P-18, P-19, P-20, P-21, P-22, B-30, B-31, B-32, B-33 |
| BL-091 | P3 | Mehrere Seiten: `screens/CategoriesScreen.kt`, `screens/SettingsScreen.kt`, `screens/SavingsScreen.kt` | Karten teils mit dem Android-Baustein statt dem eigenen. | Überall `AppCard`. | Klein | B-01, B-02, B-03, B-04, B-05, B-06 |
| BL-092 | P3 | Code: `screens/OverviewScreen.kt`, `screens/SavingsScreen.kt`, `screens/Common.kt`, `screens/BookingsScreen.kt`, `screens/CategoriesScreen.kt`, `screens/EditBookingScreen.kt`, `screens/LockScreen.kt` | Ecken als feste Werte statt aus dem Design-System. | Werte aus `Tokens.kt`. | Klein | R-01, R-02, R-03, R-04, R-05, R-06, R-07, R-08, R-09, R-10, R-11, R-12, R-13, R-14, R-15, R-16, R-17, R-18, R-19, R-20, R-21, R-22, R-23, R-24 |
| BL-093 | P3 | Code: `components/Form.kt`, `screens/OverviewScreen.kt`, `screens/SavingsScreen.kt`, `screens/BookingsScreen.kt`, `screens/ProjectionScreen.kt`, `screens/PlanScreen.kt`, `screens/LockScreen.kt`, `screens/Charts.kt` | Weiss und Diagrammfarben fest eingetragen, drei Grautöne im Kopf. | Farben aus dem Design-System. | Klein | X-01, X-02, X-03, X-04, X-05, X-06, X-07, X-08, X-09, X-10, X-11, X-12, X-13, X-14, X-15, X-16, X-17, X-18, X-19, X-20, X-21, H-08, H-09, B-39 |
| BL-094 | P3 | Code: `screens/EditBookingScreen.kt`, `screens/SavingsScreen.kt` | Vier Listen ohne feste Zuordnung pro Zeile. Beim Entfernen kann kurz die falsche Zeile aufleuchten. | `key` pro Zeile. | Klein | B-34, B-35, B-36, B-37 |
| BL-095 | P3 | Code: `screens/Common.kt`, `screens/YearScreen.kt` | Unbenutzter Titel-Baustein, veralteter Kommentar. | Entfernen. | Klein | B-38, B-40 |
| BL-096 | P3 | Code, Sprachen: `screens/OverviewScreen.kt`, `../notify/Reminders.kt`, `BudgetViewModel.kt`, `screens/BalanceDialog.kt`, `screens/BitcoinScreen.kt`, `screens/CategoriesScreen.kt`, `screens/Charts.kt`, `screens/FixedDetailScreen.kt`, `screens/MonthBookings.kt`, `screens/PlanScreen.kt`, `screens/ProjectionScreen.kt`, `screens/SavingsScreen.kt`, `screens/SettingsScreen.kt`, `screens/YearScreen.kt` | Texte aus Satzstücken zusammengesetzt. Heute richtig, bei Änderungen fehleranfällig. | Ganze Sätze, wenn man die Stelle ohnehin anfasst. | Mittel | J-01, J-02, J-03, J-04, J-05, J-06, J-07, J-08, J-09, J-10, J-11, J-12, J-13, J-14, J-15, J-16, J-17, J-18, J-19, J-20, J-21, J-22, J-23, J-24, J-25, J-26, J-27, J-28, J-29, J-30, J-31, J-32, J-33, J-34 |
| BL-097 | P3 | Mehrere Fenster: `screens/BalanceDialog.kt`, `screens/EditBookingScreen.kt`, `screens/BookingFilter.kt`, `screens/CategoriesScreen.kt`, `screens/Goals.kt`, `screens/OccasionScreens.kt`, `screens/PlanScreen.kt`, `screens/ProjectionScreen.kt`, `screens/OverviewScreen.kt`, `screens/BtcOpeningDialog.kt`, `screens/CurrencySheets.kt` | Vorausgefüllte Felder und selbst Eingetipptes bleiben bei «Beträge verbergen» lesbar. | Vorschlag: so lassen. Frage 2. | Mittel | V-15, V-25, V-26, V-29, V-30, V-31, V-33, V-34, V-35, V-36, V-37, V-38, V-39, V-40, V-41, V-42, V-43, V-44, V-45, V-46, V-47, V-48, V-49, V-50, V-51, V-52, V-53, V-54, V-55, V-56, V-57, V-58, V-59, V-60, V-61 |
| BL-098 | P3 | Übersicht, Lohnmonat, Vermögen, Mein Plan, Bitcoin: `screens/OverviewScreen.kt`, `screens/BitcoinScreen.kt`, `screens/SavingsScreen.kt`, `screens/PlanScreen.kt`, `BudgetViewModel.kt` | Prozentwerte bleiben bei «Beträge verbergen» sichtbar. | Vorschlag: so lassen. Frage 2. | Klein | V-62, V-63, V-64, V-65, V-66, V-67, V-68, V-69, V-70, V-71, V-72 |
| BL-099 | P3 | Alle Diagramme und Balken: `screens/SavingsScreen.kt`, `screens/CategoriesScreen.kt`, `screens/Goals.kt`, `screens/OccasionScreens.kt`, `screens/Charts.kt`, `screens/ProjectionScreen.kt` | Balken und Kurven bleiben sichtbar. | Vorschlag: so lassen. Frage 2. | Klein | V-73, V-74, V-75, V-76, V-77, V-78, V-79, V-80, V-81, V-82 |
| BL-100 | P3 | Sparprojektion, Suche: `screens/ProjectionScreen.kt`, `screens/BookingsScreen.kt` | Angenommener Kurs sichtbar, Suche nach Betrag findet auch bei verborgenen Beträgen. | Vorschlag: so lassen. | Klein | V-19, V-32 |
| BL-101 | P3 | Vermögenskurve: `screens/Charts.kt` | Beginnt nicht bei null, kleine Schwankungen wirken gross. | Vorschlag: so lassen. | Klein | N-22 |
| BL-102 | P3 | Mehrere Seiten: `screens/OverviewScreen.kt`, `screens/SavingsScreen.kt`, `screens/Goals.kt`, `screens/PlanScreen.kt` | Bei grosser Schrift zweizeilige Zeilen, gut lesbar. | Vorschlag: so lassen, zwei Texte allenfalls kürzen. | Klein | G-18, G-19, G-20, G-21, G-22, G-23 |
| BL-103 | P3 | Dunkelmodus, Betragsfeld: `theme/Theme.kt`, `components/Form.kt` | Zwei Kontraste knapp am Richtwert. | Nur beobachten. | Klein | K-03, K-13 |

`../` steht für `app/src/main/java/ch/privat/budget/`.

---

# Pflicht-Output 3: Entwürfe

Drei Entwürfe zu den wichtigsten sichtbaren Punkten. Farben, Schrift Inter, Aufbau, Währung und Sprache sind aus der App übernommen, alle Beträge erfunden. Die Bilder sind in Originalgrösse (384 dp Breite) nachgebaut, keine Aufnahmen der App. Es wurde kein Bildgenerator benutzt.

## Entwurf 1: Die App-Sperre liegt über allem (BL-001, BL-002, Sperrknopf aus P2)

![Entwurf 1](audit-claude-entwuerfe/entwurf-1-app-sperre.png)

Geändert: Reihenfolge der Ebenen, Knopf «Entsperren». Gleich bleiben: Zeichen, Name, goldene Linie, Ablauf der Fingerabdruck-Abfrage.

| Teil | Spezifikation |
|---|---|
| Ebene | eigenes Fenster über Seiten, Eingabefenstern, Menüs und Tastatur; ganze Fläche nimmt Berührungen und «Zurück» entgegen |
| Aufbau | senkrecht, mittig, Rand 32 dp, freier Platz oben zu unten 0.6 zu 1.4 |
| Zeichen | 152 × 152 dp, Gold `#D4AF37`, danach 20 dp Abstand |
| Name | `titleLarge`, Weiss, danach 10 dp, Linie 56 × 1.5 dp, danach 10 dp |
| Hinweis | `bodySmall`, `#AEB8CC`, 8.01 zu 1 auf `#14213D` |
| Knopf | 32 dp Abstand, 52 dp hoch, seitlich 28 dp, Fläche Weiss, Schrift `#14213D`, ohne Rand |
| Zustände | wartet auf Fingerabdruck: ohne Knopf; abgebrochen oder fehlgeschlagen: Meldung statt «Gesperrt» und Knopf; entsperrt: Fenster darunter unverändert |

```
┌──────────────────────────────┐  384 dp, #14213D
│                              │
│             [S]              │  152 × 152
│          SpendSense          │  titleLarge
│            ──────            │  56 × 1.5
│           Gesperrt           │  oder Meldung
│                              │
│        ( Entsperren )        │  52 hoch, nur nach Abbruch
│                              │
│                              │
└──────────────────────────────┘
   darunter, verdeckt: offenes Fenster samt Eingabe
```

## Entwurf 2: Kopf der Übersicht und Titelaktionen (Warnfarbe, Zeilenhöhe, A-01)

![Entwurf 2](audit-claude-entwuerfe/entwurf-2-uebersicht.png)

Geändert: Farbe der Warnzeile, Höhe der Zeilen, Aussehen von «Alle». Gleich bleiben: Reihenfolge, Texte, Hauptzahl. **Empfehlung: Variante A**, weil der Pfeil in der App schon überall «führt weiter» bedeutet. Der Kopf wird dadurch 10 dp höher. Führt eine Aktion nicht weiter, sondern klappt auf oder zu («Schliessen»), bekommt sie den Klapp-Pfeil.

| Teil | Spezifikation |
|---|---|
| Kopf | senkrecht, Rand links 24, rechts 12, unten 36 dp, Fläche `Brand.colors.header` |
| Warnzeile | 48 dp hoch, Symbol 16 dp, 6 dp Abstand, `bodySmall` mittel, `onHeaderNegative` `#FF8A80` (7.00 zu 1 hell, 6.23 dunkel) |
| Vermögen | 48 dp hoch, Beschriftung `onHeaderMuted`, Betrag Weiss `bodyMedium`, 8 dp Abstand |
| Gespart | mindestens 48 dp hoch, `#D4AF37`, Text bricht um, Pfeil behält 14 dp |
| Pfeile | 14 dp, 4 dp Abstand, gleiche Farbe wie der Text der Zeile |
| Titelaktion A | 48 dp hoch, `labelLarge` in `primary`, Pfeil 14 dp in `onSurfaceVariant`, rechts bündig mit der Karte |
| Titelaktion B | 36 dp hoch (Tippfläche 48), seitlich 16 dp, Fläche `secondaryContainer`, Ecken rund |
| Beträge verborgen | «CHF ••••» an denselben Stellen, Warntext ohne Betrag bleibt |

```
│ S SpendSense          (o) (*)│
│ Frei bis zum Lohn v          │
│ CHF 1'234.50                 │  displayMedium
│ bis 21. Jan. 2027, noch 22 … │
│ /!\ 2 Fixkosten ohne Termin >│  48, #FF8A80
│ Vermögen CHF 12'345.00      >│  48
│ CHF 640 gespart im Dezember >│  48, Gold
├──────────────────────────────┤  helles Blatt
│ Letzte Bewegungen     Alle > │  48
│ ┌──────────────────────────┐ │
│ │ Migros            -45.20 │ │
```

## Entwurf 3: Einzelheiten in der Jahresübersicht (T-01, T-21, T-22, A-02, A-03, Q-13)

![Entwurf 3](audit-claude-entwuerfe/entwurf-3-jahresuebersicht.png)

Geändert: Zeilenhöhe, Pfeile, Jahreszahl beim Enddatum. Gleich bleiben: Spalten, Reihenfolge, Farben, Strich beim laufenden Monat. Preis dafür: Ein aufgeklappter Monat mit elf antippbaren Zeilen wird rund 240 dp länger (Frage 4).

| Teil | Spezifikation |
|---|---|
| Monatszeile | waagrecht, 48 dp hoch, Name 48 dp breit, drei gleich breite Spalten rechtsbündig, `FoldChevron` 14 dp mit 6 dp Abstand |
| Laufender Monat | Strich links 4 dp in `primary` über die ganze Höhe |
| Einzelheiten | Einzug links 48 dp, `bodySmall`, Betrag rechtsbündig unter der Spalte «Gespart» |
| Antippbare Zeile | 48 dp hoch, Pfeil 14 dp mit 6 dp Abstand |
| Nicht antippbare Zeile | Höhe wie heute, kein Pfeil, Platz des Pfeils bleibt frei, damit die Beträge bündig stehen |
| Zustände | zu: Pfeil nach unten; offen: Pfeil nach oben; Monat ohne Buchung: «–», nicht aufklappbar |

```
│ Nov.    5'200   4'310    890 v│  48
├───────────────────────────────┤
▌ Dez.    5'200   4'560    640 ^│  48
▌    22. Dez. – 21. Jan. 2027   │
▌    Bisher gebucht             │
▌    Einnahmen       +5'200.00 >│  48
▌    Ausgaben        -3'180.40 >│  48
▌    Buchungen ansehen >        │  48
▌    Noch offen                 │
▌    Miete                -980 >│  48
```

---

# Pflicht-Output 4: Ideen für den Alltag

Geprüft gegen «Nicht umsetzen» und «Zurückgestellt» in `docs/entscheidungen.md`. Keine Idee braucht Internet, ein Konto oder eine Mitteilung mehr. Ob es sie schon gibt, wurde im Code nachgesehen. Ein «Game-Changer» ist ehrlicherweise nicht dabei: Der Kern der App steht, was fehlt, sind kürzere Wege.

| ID | Typ | Alltags-Situation heute | Feature-Idee (Neu) | Wo es organisch hinpasst | Aufwand und Risiko |
|---|---|---|---|---|---|
| I-1 | Alltags-Booster | Der Kontostand weicht um CHF 45.20 von der Bank ab. Die App kann den Unterschied nur buchen oder am Startsaldo anpassen, suchen muss man selbst. | Die App zeigt mögliche Gründe: eine Buchung mit genau diesem Betrag, zwei gleiche Buchungen kurz nacheinander, eine fällige Fixkost, die noch nicht gebucht ist. Antippen öffnet sie. | Im Fenster «Kontostand abgleichen» unter dem Unterschied, nur wenn etwas gefunden wurde. | Mittel. Keine Änderung an den Daten. Risiko: ein zufällig gleicher Betrag, darum nur als Vorschlag. |
| I-2 | Quick Win | Ein Geschäft war mehrmals in der falschen Kategorie. Man muss jede Buchung einzeln öffnen und ändern. | Nach dem Ändern der Kategorie: «Auch 4 frühere von Migros ändern» mit «Rückgängig». | In der Meldung nach dem Speichern, keine neue Seite. | Klein. Risiko: frühere Monate und Budgets ändern sich, darum nur auf Antippen und nur für Buchungen mit der alten Kategorie. |
| I-3 | Alltags-Booster | In den Ferien wählt man bei jeder Ausgabe die Währung, oder stellt die Startwährung in den Einstellungen um und danach wieder zurück. | Ein Anlass kann eine Währung haben. Während seines Zeitraums beginnt «+» mit ihr, danach von selbst wieder mit CHF. | Eine Zeile «Währung» in der Maske des Anlasses. Beim Erfassen bleibt alles, wie es ist. | Klein bis mittel. Muss in die Sicherung, ältere Sicherungen bleiben lesbar. Risiko: Ausgaben zu Hause während der Ferien, ein Tipp auf CHF genügt. |
| I-4 | Quick Win | Etwas wird zurückgebracht: «+», Einnahme, Betrag, Kategorie «Rückerstattung» und die entlastete Kategorie wählen, obwohl die Ausgabe schon in der App steht. | «Geld zurück» bei einer gespeicherten Ausgabe öffnet die Einnahme fertig ausgefüllt: Geschäft, Betrag, Kategorie. Man passt nur noch den Betrag an. | Unten in der Buchung, neben «Heute nochmals». | Klein. Benutzt die bestehende Rückerstattung. Risiko: Verwechslung mit Rückzahlungen von Personen, darum nur bei nicht geteilten Ausgaben. |
| I-5 | Alltags-Booster | Vor einem grösseren Kauf rechnet man im Kopf, was danach von «Frei bis zum Lohn» übrig bleibt. | Betrag eintippen und sehen: «Danach frei: CHF 834, etwa CHF 38 pro Tag». Nichts wird gespeichert, «Als Buchung erfassen» übernimmt den Betrag. | In der aufgeklappten Rechnung zu «Frei bis zum Lohn», als letzte Zeile. | Klein. Bewusst ohne Budget-Hinweis. Risiko: eine Zeile mehr auf der Übersicht, aber nur aufgeklappt. |

**Empfohlene Reihenfolge:** I-4 und I-2 zuerst (klein, im Alltag oft nützlich), dann I-1. I-3 lohnt sich vor den nächsten Ferien im Ausland. I-5 nur, wenn du diese Rechnung wirklich oft machst.

---

# Pflicht-Output 5: Fragen an Yannic

1. **App-Sperre und offene Fenster:** Soll ein offenes Fenster samt Eingabe nach dem Entsperren wieder dastehen oder beim Sperren geschlossen werden? Schliessen ist einfacher, aber Eingetipptes geht verloren. *Empfehlung: verdecken und behalten.*
2. **«Beträge verbergen»:** Sollen auch Prozentwerte, Balken, Kurven und vorausgefüllte Eingabefelder verschwinden? Prozent und Balken verraten keinen Betrag. Ein vorausgefülltes Feld schon, dort will man aber bewusst etwas ändern. *Empfehlung: nur fertige Texte mit Beträgen verbergen, dazu das vorausgefüllte Feld beim Sparkonto leeren.*
3. **Aktionen neben Titeln («Alle», «Bearbeiten»):** Mit Pfeil oder als kleiner Knopf? Siehe Entwurf 2. *Empfehlung: Pfeil (Variante A).*
4. **Grössere Tippflächen gegen kürzere Seiten:** 48 dp pro Zeile verhindert Danebentippen, macht Rechnungen und die Jahresübersicht aber deutlich länger. *Empfehlung: 48 dp, wo Zeilen direkt untereinander antippbar sind, sonst nichts ändern.*
5. **Gold oder Grün für Gespartes:** Im Kopf ist es Gold, in Rückblick und Jahresübersicht Grün. Gold überall hält die Regel ein. Grün zeigt in Tabellen klarer, ob ein Monat im Plus war. *Empfehlung: Gold, und Minus weiterhin Rot.*

**Wie weiter:** Kein Punkt wird umgesetzt, bevor Yannic ihn auswählt. Danach entsteht auf Abruf ein Umsetzungs-Brief nur für die gewählten Punkte.
