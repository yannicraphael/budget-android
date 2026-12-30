# Audit SpendSense (Claude)

Grundlage: `docs/vorlagen/audit-playbook.md`. Branch `audit/full-review`, App-Stand `main` bei Commit `04ec297` (Pull Request 141). Während Pass 0 bis 5 wird kein App-Code geändert.

Kennzeichen: `[Belegt]`, `[Wahrscheinlich / abgeleitet]`, `[Nicht beurteilbar]`.

## Stand

| Pass | Inhalt | Stand |
|---|---|---|
| 0 | Aufräumen, Branch vorbereiten | erledigt am 30.12.2026 |
| 1 | Layout, Geometrie, Design-System, 384 dp und 130 % Schrift | erledigt am 30.12.2026 |
| 2 | Daten, Rechenlogik, States, Privacy-Masking | offen |
| 3 | Typografie, Copy, Sprachen, Alltags-Flows | offen |
| 4 | Konsolidierte Pflicht-Outputs 1 bis 5 | offen |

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

# Pflicht-Output 1: UI/UX-Audit

**Pass 1 in Kürze:** 250 Einzelstellen, davon 0 Blocker, 30 Major und 220 Minor. Viele Minor-Zeilen sind dieselbe Ursache an mehreren Orten, wegen der Anti-Kürzungs-Regel ist jeder Ort einzeln aufgeführt. Alle Zeilennummern wurden gegen den Code dieses Branches geprüft.

Pfade ohne Anfang gelten ab `app/src/main/java/ch/privat/budget/ui/`. Beispiel: `screens/OverviewScreen.kt:435` ist `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`, Zeile 435.

**So wurde gemessen:** Test-Suite des Projekts auf GitHub Actions (Lauf 52701886285, grün) samt Layout-Bericht. Dazu 276 echte App-Bilder aus Robolectric mit erfundenen Beträgen (Läufe 52703211930 und 52705274153): alle Seiten und 41 Eingabefenster bei 384 dp hell, dunkel und mit 130 % Schrift. Der Bild-Test lag nur auf einem vorübergehenden Zweig, App-Code wurde nicht geändert.

## Stärken

- **Einheitliches Gerüst:** Alle Unterseiten laufen über `page(…)`, `SubPage`/`SubListPage` und `FormPage`, alle 41 Eingabefenster über dieselbe Form. [Belegt]
- **Keine verbotenen Bausteine:** `OutlinedTextField`, `AlertDialog` und `DatePickerDialog` kommen null Mal vor, `composable(…)` nur in `page(…)` selbst (`BudgetApp.kt:695`), «›» nur in Kommentaren. [Belegt]
- **384 dp bei normaler Schrift:** Der Layout-Bericht meldet bei Yannics Handybreite kein Problem, in den Bildern bleiben wenige Stellen (Tabelle L). [Belegt]
- **Gut lesbar:** Schrift und Nebentext erreichen auf Weiss und Blattgrau mindestens 4.5, auf Nachtblau mindestens 6.2. [Belegt]
- **Dunkelmodus:** gleiche Ordnung wie im Hellmodus, keine hellen Flecken, keine unlesbaren Stellen in den Bildern. [Belegt]
- **Beträge bündig:** gleich breite Ziffern, Beträge stehen in Listen sauber untereinander. [Belegt]
- **Rückerstattungen grau, eigener Anteil gross:** in allen Bildern nach Regel. [Belegt]
- **Keine verschachtelten Scroll-Bereiche:** alle Scroll-Stellen im Code geprüft, keine Absturzgefahr gefunden. [Belegt]

## Mängel und Reibung

Jeder Fund einzeln, mit Einstufung (Blocker, Major, Minor), Kennzeichen, Dateipfad und Zeile.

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
| R-25 | Minor | [Belegt] | `screens/LockScreen.kt:102` | Sperrbildschirm, Knopf: Ecke in Prozent fest. | Normaler `Button`, siehe F-Tabelle. |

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

Copy, Sprachen und Alltagstexte folgen vertieft in Pass 3. Hier steht, was in den Bildern und bei der Code-Suche auffiel.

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

_Offen (Pass 2)._ Dafür vorgemerkt: Bei «Beträge verbergen» bleiben Prozentwerte sichtbar (Vermögen: Aufteilung «89 %», Lohnmonat: Sparquote) sowie die Länge der Balken. In Pass 2 prüfen, ob das gewollt ist.

### Flow und Interaktion

#### Antippbar, aber nicht erkennbar

Regel: «Was als antippbar wahrgenommen werden könnte, ist antippbar.» Umgekehrt fehlt an diesen Stellen ein Zeichen (Pfeil), dass man tippen kann.

| ID | Stufe | Beleg | Ort | Fund | Vorschlag |
|---|---|---|---|---|---|
| A-01 | Major | [Belegt] | `screens/Common.kt:71` | Aktionen neben Titeln («Alle», «Bearbeiten», «Mein Plan», «Neues Ziel», «Hinzufügen», «Neu», «Schliessen»): gleiche Farbe und fast gleiche Schrift wie der Titel links. Man liest zwei Überschriften nebeneinander. | Aktion mit Pfeil oder als kleiner Tonknopf; Varianten in Pass 4 zeigen. |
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

_Alltags-Abläufe folgen in Pass 3._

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
