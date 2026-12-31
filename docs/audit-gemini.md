# UX/UI-Audit: SpendSense (`budget-android-main`)

## Pflicht-Output 1: Kompaktes UI/UX-Audit

### Stärken
* **Ruhiges, klares Mental Model:** Die Trennung in vier klare Bereiche (Übersicht, Buchungen, Lohnmonat, Vermögen) mit durchgängigem nachtblauem Kopf und hellem Blatt (`TabHeader`, `SubPage`, `FormPage`) wirkt wie eine moderne Schweizer Banking-App und hält die Orientierung auf jeder Ebene hoch.
* **Konsequente Privatsphäre & System-Chrome:** Das visuelle Privacy-Masking («Beträge verbergen») greift sauber auf allen geprüften Bildschirmen im Hell- und Dunkelmodus; Status- und Navigationsleiste passen sich zuverlässig an.
* **Durchdachte Mikro-Interaktionen:** Sanftes Ausblenden beim Hell-/Dunkel-Wechsel (`ThemeFade`), prädiktive Zurück-Geste, Wisch-Aktionen mit «Rückgängig» statt nerviger Bestätigungs-Dialoge und einheitliche Bottom-Sheets (`InputSheet`, `AskSheet`, `DateSheet`).

### Mängel & Reibung (Verweise auf Backlog-IDs)

* **Layout & Geometrie**
  * **Major:** Zu kleine Touch-Targets (< 48 dp) bei direkt untereinander liegenden antippbaren Zeilen (`UG-018`, `UG-019`, `UG-020`, `UG-021`, `UG-022`, `UG-023`, `UG-024`, `UG-025`), Abschneiden von Beträgen und Beschriftungen bei grosser Schrift oder schmalen Slots (`UG-029`, `UG-030`, `UG-031`, `UG-032`, `UG-033`), fehlender Abstand vor Schaltern in den Einstellungen (`UG-034`) sowie Verdeckung der untersten Zeile durch den goldenen «+»-Knopf im ungescrollten Zustand (`UG-035`).
  * **Minor:** Weitere zu kleine Tippflächen bei einzelnen Bedienelementen (`UG-026`, `UG-027`), starre Button-Höhen mit Risiko für Text-Clipping bei 200 %-Schrift (`UG-028`) sowie inkonsistente Komponenten-Nutzung statt zentraler Bausteine (`UG-001`, `UG-002`, `UG-003`, `UG-004`, `UG-005`, `UG-006`, `UG-007`, `UG-008`).

* **Karten-Symmetrie & Hierarchie**
  * **Major:** Aktionen neben Abschnittstiteln wirken wie eine zweite Überschrift (`UG-038`), fehlende Klapp- und Navigations-Pfeile in der Jahresübersicht (`UG-039`) sowie asymmetrische Slot-Belegung in den Kontokacheln auf der Übersicht (`UG-036`).
  * **Minor:** Antippbare Zeilen und Kopfzahlen ohne Pfeil-Signal (`UG-040`), springende Grösse der Hauptzahl beim Tab-Wechsel (`UG-054`), uneinheitliche Schriftstufen für gleichrangige Navigationszeilen (`UG-055`), wechselnde Farbrolle für «Gespartes» (`UG-056`) sowie abweichende Linienarten in der Projektions-Legende (`UG-037`).

* **Kontrast & Accessibility (WCAG 2.2)**
  * **Major:** Warnungen und negative Werte im Kopf nutzen Gold statt der Minusfarbe (`UG-009`, `UG-011`).
  * **Minor:** Hartcodierte Farben ausserhalb der Tokens (`UG-010`, `UG-013`), goldener Text-Container statt echtem Button auf dem Sperrbildschirm (`UG-012`), zu prüfende Kontrastpaare im Hellmodus (`UG-014`, `UG-015`, `UG-016`, `UG-017`) sowie fehlende Screenreader-/WCAG-Semantik bei Diagramm-Ziehgesten, Tageskreisen, Symbol-Kacheln und Live-Fehlern (`UG-045`, `UG-046`, `UG-047`, `UG-048`).

* **Tastatur/IME & States**
  * **Minor:** Fehlende `Next`/`Done`-Tastaturverkettung in mehreren Formularen (`UG-041`, `UG-042`, `UG-043`, `UG-044`), still deaktivierte «Speichern»-Knöpfe ohne Erklärung (`UG-049`, `UG-050`, `UG-051`), eckiger Ripple auf dem Sperrbildschirm (`UG-052`) und feste 1.9-Sekunden-Wartezeit trotz deaktivierter System-Animationen (`UG-053`).

* **Onboarding & Flow**
  * **Minor:** Unnötiger Leerraum bei leeren `EmptyState`-Untertiteln (`UG-057`), fehlende Aufteil-Funktion beim Bearbeiten bestehender Buchungen (`UG-063`), unklarer Knopftext «Und nächste» (`UG-064`) und Verlust der gewählten Kategorie beim versehentlichen Wechsel zwischen Ausgabe und Einnahme (`UG-065`).

* **Visuelle Typografie**
  * **Minor:** Zu breite Bindestriche im Fliesstext durch pauschales `tnum` (`UG-058`) und Verwendung des Trennzeichens `·` ausserhalb von Buchungszeilen (`UG-059`, `UG-060`, `UG-061`, `UG-062`).

### Explizit entkräftet / Bewusst so lassen
* **System-Chrome & prädiktive Zurück-Geste:** Status- und Navigationsleisten-Kontraste sowie das Zurück-Wischen in `BudgetApp.kt`, `LockScreen.kt` und `InputSheet.kt` sind sauber umgesetzt.
* **Privacy-Masking («Beträge verbergen»):** Gemäss Entscheid vom 30.12.2026 (`docs/entscheidungen.md`) bleiben Prozente, Balken, Kurse und vorausgefüllte Eingabefelder bewusst sichtbar; alle geprüften fertigen Betragstexte sind korrekt maskiert.
* **Navigationsleiste bei grosser Schrift:** Die Deckelung der Tab-Schriftgrösse auf 115 % (`BudgetApp.kt`) ist ein bewusster Schutz gegen abgeschnittene Tab-Namen.
* **Kein eigenes Querformat:** Gemäss `docs/entscheidungen.md` («Nicht umsetzen») bewusst nicht vorgesehen.

### Blinde Flecken & Abdeckung
* `audit-config.json` fehlt im Export-Bundle.
* Keine Screenshots bei 130 %–200 % System-Schriftzoom oder 360 dp Breite.
* Keine Live-Prüfung mit echter Bildschirmtastatur (IME-Verhalten in langen `InputSheet`-Dialogen wie `SalaryDialog` oder `CategoryDialog`).
* Keine Live-Ausführung von TalkBack / Switch Access.
* Keine Python-Ausführung im Chat-Modus: Die Kontrast-Funde `UG-014` bis `UG-017` sind als `[Wahrscheinlich]` markiert und müssen in Pass 5 per Skript exakt berechnet werden.

---

## Pflicht-Output 2: Challenge-Punkte

1. **Touch-Targets (48 dp) vs. Kompaktheit in Listen (`UG-018`–`UG-025`):**
   Auf der Jahresübersicht, in den Rechnungen («Frei bis zum Lohn», «Gespart») und in der Vermögensaufteilung liegen antippbare Zeilen nur 26–40 dp hoch direkt untereinander. Soll überall strikt auf 48 dp erhöht werden (deutlich treffsicherer, aber längere Seiten), oder nur dort, wo Zeilen direkt ohne Trennlinie aneinanderstossen?
2. **Goldener «+»-Knopf verdeckt Inhalte im Ruhezustand (`UG-035`):**
   Der FAB blendet beim Scrollen bereits sauber aus, überlappt aber im ungescrollten Zustand auf «Vermögen» und «Lohnmonat» genau die rechten Beträge/Prozente der untersten sichtbaren Zeile. Soll der FAB so bleiben (weil er beim Scrollen weicht) oder z. B. leicht kompakter/höher sitzen bzw. in die obere Leiste wandern?
3. **Farbrolle für «Gespartes»: Gold vs. Grün (`UG-056`):**
   Im Kopf der Übersicht ist «Gespart» Gold, im Monats-/Jahresrückblick und in der Jahresübersicht dagegen Grün. Soll «Gespartes» überall einheitlich Gold (`GoldInk`) sein, oder bleibt Grün in Tabellen/Rückblicken als bewusstes Signal für «im Plus»?
4. **Einheitliche Grösse der Hauptzahl über alle 4 Bereiche (`UG-054`):**
   «Übersicht» und «Vermögen» nutzen 38 sp (`displayMedium`), «Buchungen» und «Lohnmonat» 32 sp (`displaySmall`), sodass die Hauptzahl beim Tab-Wechsel springt. Sollen alle vier Hauptbereiche dieselbe Grösse erhalten oder bleibt der Unterschied als bewusste Gewichtung (Bestand grösser als Monatsfluss)?
5. **Umgang mit `tnum` bei Bindestrichen (`UG-058`):**
   Durch `tnum` auf allen Textstilen wirken Bindestriche in *Inter* («Bitcoin-Kauf», «App-Sperre») auffällig breit. Lohnt sich die saubere Trennung (nur Beträge/Zahlen mit `tnum`, normaler Text ohne), oder ist der visuelle Effekt im Alltag vernachlässigbar?

---

## Pflicht-Output 3: Priorisiertes UX/UI-Backlog («Heute vs. Neu»)

| ID | Prio | Nachweis | Wo (Screen & Datei) | Heute | Neu | Aufwand |
|---|---|---|---|---|---|---|
| UG-009 | P1 | `[Belegt]` | Übersicht, Kopf (`OverviewScreen.kt:372`) | Warnzeile im Kopf nutzt ein eigenes Hellgold und sieht damit aus wie das Gesparte direkt darunter (bekannt: BL-024). | Warnungen im Kopf in der hellen Minusfarbe aus dem Design-System darstellen; Gold bleibt für Gespartes. | Klein |
| UG-011 | P1 | `[Belegt]` | Sparprojektion, Kopf (`ProjectionScreen.kt`) | Auch ein negatives Monatsergebnis («Du gibst … mehr aus») steht in Gold (bekannt: BL-025). | Negative Werte im Kopf in der hellen Minusfarbe darstellen. | Klein |
| UG-018 | P1 | `[Belegt]` | Jahresübersicht, Details (`YearScreen.kt`) | Antippbare Zeilen im aufgeklappten Monat sind nur ca. 26 dp hoch und liegen dicht untereinander (bekannt: BL-022). | Mindestens 48 dp Höhe pro antippbarer Zeile. | Mittel |
| UG-019 | P1 | `[Belegt]` | Kategorien und Budgets (`CategoriesScreen.kt`) | Antippbare Fixkosten-Zeilen unter «So setzt es sich zusammen» haben nur 3 dp vertikalen Abstand und sind unter 32 dp hoch (bekannt: BL-023). | Mindestens 48 dp Höhe pro antippbarer Zeile. | Klein |
| UG-020 | P1 | `[Belegt]` | Vermögen, Kopf (`SavingsScreen.kt`) | Die antippbaren Zeilen der Vermögensaufteilung sind nur 36 dp hoch direkt untereinander (bekannt: BL-023). | Mindestens 48 dp Höhe pro Zeile. | Klein |
| UG-021 | P1 | `[Belegt]` | Übersicht, Rückblicke (`OverviewScreen.kt`) | Antippbare Zeilen im Monats- und Jahresrückblick sind nur 36 dp hoch direkt untereinander (bekannt: BL-023). | Mindestens 48 dp Höhe pro Zeile. | Klein |
| UG-022 | P1 | `[Belegt]` | Rechnungen & Detailzeilen (`Common.kt`) | Antippbare Rechnungs- und Wertzeilen («Frei bis zum Lohn», «Gespart», Sparkonto) sind nur 40 dp hoch (bekannt: BL-023). | Mindestens 48 dp Höhe für antippbare Zeilen. | Mittel |
| UG-023 | P1 | `[Belegt]` | Auswertung, Legende (`Charts.kt`) | Antippbare Legenden-Einträge über den Säulen sind nur ca. 32 dp hoch (bekannt: BL-023). | Mindestens 48 dp Höhe als Tippfläche. | Klein |
| UG-024 | P1 | `[Belegt]` | Buchungen, Kopf (`BookingsScreen.kt`) | Antippbare Kopf-Links («Einnahmen», «in Bitcoin») sind nur ca. 32 dp hoch, direkt unter der antippbaren Hauptzahl (bekannt: BL-023). | Mindestens 48 dp Höhe als Tippfläche. | Klein |
| UG-025 | P1 | `[Belegt]` | Übersicht, Kopf (`OverviewScreen.kt`) | Warnzeile (32 dp) und «Vermögen»-Link (40 dp) liegen eng beieinander unter 48 dp (bekannt: BL-023 / BL-066). | Mindestens 48 dp Höhe für beide antippbaren Zeilen. | Klein |
| UG-029 | P1 | `[Belegt]` | Übersicht, Kontokacheln (`OverviewScreen.kt`) | Beträge in den 2-spaltigen Kontokacheln können bei langen Zahlen oder grosser Schrift rechts abgeschnitten werden (bekannt: BL-012). | Betrag bei Platzmangel automatisch verkleinern (`FitText`) statt abschneiden. | Klein |
| UG-030 | P1 | `[Belegt]` | Alle Umschalter (`Form.kt`) | Segment-Beschriftungen schneiden bei grosser Schrift ohne Hinweis ab (bekannt: BL-014). | Schriftgrösse bei Platzmangel automatisch verkleinern. | Klein |
| UG-031 | P1 | `[Belegt]` | Auswahlzeilen (`Form.kt`) | Beschriftung und Wert stehen starr in einer Zeile; bei grosser Schrift wird der Wert stark gekürzt (bekannt: BL-015). | Wert bei Platzmangel sauber auf eine zweite Zeile umbrechen lassen. | Klein |
| UG-032 | P1 | `[Belegt]` | Vermögen, Aufteilung (`SavingsScreen.kt`) | Die Prozentspalte ist fest 52 dp breit; bei grosser Schrift kleben Betrag und Prozentwert aneinander (bekannt: BL-017). | Mindestbreite statt fester Breite und klarer Abstand zum Betrag. | Klein |
| UG-033 | P1 | `[Belegt]` | Einkauf aufteilen (`EditBookingScreen.kt`) | Der Kategoriename in der Aufteil-Zeile wird zu früh abgeschnitten, weil ein leerer Abstandshalter die halbe Breite beansprucht (bekannt: BL-020). | Überflüssigen Abstandshalter entfernen, damit der Name die volle Breite nutzt. | Klein |
| UG-034 | P1 | `[Belegt]` | Einstellungen (`SettingsScreen.kt`) | Bei «App-Sperre» und «Mit Passwort schützen» stösst der Erklärtext direkt an den Schalter (bekannt: BL-021). | 16 dp Abstand zwischen Text und Schalter einfügen. | Klein |
| UG-035 | P1 | `[Belegt]` | Hauptbereiche (`BudgetApp.kt`) | Im ungescrollten Zustand verdeckt der goldene «+»-Knopf Beträge/Prozente der untersten sichtbaren Zeile (z. B. Bitcoin auf «Vermögen», Lebensmittel im «Lohnmonat»). | Position oder Verhalten des «+»-Knopfs prüfen, damit rechtsbündige Werte im Ruhezustand frei bleiben. | Mittel |
| UG-036 | P1 | `[Belegt]` | Übersicht, Kontokacheln (`OverviewScreen.kt`) | Bei Bitcoin konkurriert das dynamische Prozent-Delta (`-21.5 %`) in derselben schmalen Zeile mit dem Titel, während die anderen Kacheln nur den Titel zeigen. | Titel und dynamisches Prozent-Delta klar auf getrennte Slots verteilen, damit alle Kacheln symmetrisch bleiben. | Klein |
| UG-038 | P1 | `[Belegt]` | Alle Abschnittstitel (`Common.kt`) | Aktionen rechts neben Titeln («Alle», «Bearbeiten», «Neues Ziel») sehen aus wie eine zweite Überschrift (bekannt: BL-026). | Mit kleinem Pfeil oder als dezenter Knopf klar als Aktion kennzeichnen. | Mittel |
| UG-039 | P1 | `[Belegt]` | Jahresübersicht (`YearScreen.kt`) | Aufklappbare Monate haben keinen Klapp-Pfeil und antippbare Detailzeilen keinen Pfeil (bekannt: BL-022). | Klapp-Pfeil für Monate und Pfeil für antippbare Detailzeilen ergänzen. | Mittel |
| UG-012 | P2 | `[Belegt]` | Sperrbildschirm (`LockScreen.kt`) | «Entsperren» ist ein goldener Text-Container statt eines echten Knopfs (bekannt: BL-071). | Als normalen weissen Knopf (52 dp) umsetzen; Gold bleibt für «+», Gespartes und Bitcoin. | Klein |
| UG-014 | P2 | `[Wahrscheinlich]` | Eingabefenster (`Theme.kt`, `Color.kt`) | Rote Feldbeschriftung auf hellgrauem Feld liegt vermutlich knapp unter WCAG AA 4.5:1. **In Pass 5 per Skript prüfen** (bekannt: BL-074). | Fehlerfarbe minimal abdunkeln, damit 4.5:1 sicher erreicht wird. | Klein |
| UG-015 | P2 | `[Wahrscheinlich]` | Sparziele (`Goals.kt`) | Goldener Fortschrittsbalken auf hellgrauer Spur ist im Hellmodus schwach sichtbar (< 3:1). **In Pass 5 per Skript prüfen** (bekannt: BL-073). | Spur abdunkeln oder Balken mit höherem Kontrast absetzen. | Klein |
| UG-016 | P2 | `[Wahrscheinlich]` | Diagramme (`Charts.kt`, `MonthBookings.kt`) | Nicht gewählte Säulen mit 45 % Deckkraft haben vermutlich zu schwachen Kontrast (< 3:1). **In Pass 5 per Skript prüfen** (bekannt: BL-073). | Deckkraft auf ca. 60 % erhöhen. | Klein |
| UG-017 | P2 | `[Wahrscheinlich]` | Einstellungen, Bitcoin-Tage (`SettingsScreen.kt`) | Rand der 7 Tageskreise ist im Hellmodus kaum sichtbar (< 3:1). **In Pass 5 per Skript prüfen** (bekannt: BL-069). | Deutlicheren Rand oder dezente graue Füllung verwenden. | Klein |
| UG-026 | P2 | `[Belegt]` | Formulare (`Form.kt`) | Segmente (42 dp), «Alle/Weniger» (32 dp) und Währungsauswahl im Kopf (32 dp) sind unter 48 dp (bekannt: BL-066). | Tippfläche auf mindestens 48 dp vergrössern. | Klein |
| UG-027 | P2 | `[Belegt]` | Einstellungen & Kategorien (`SettingsScreen.kt`, `CategoriesScreen.kt`) | Tageskreise und Symbol-Kacheln sind 40 × 40 dp gross (bekannt: BL-066). | Auf 48 × 48 dp vergrössern. | Klein |
| UG-028 | P2 | `[Wahrscheinlich]` | Mehrere Seiten (`FixedDetailScreen.kt`, `RepaymentsScreen.kt`, `SettingsScreen.kt`, `SetupScreen.kt`) | Starre Button-Höhen (`48.dp`/`52.dp`) können bei 130 %–200 % System-Schrift Text vertikal abschneiden (teils bekannt: BL-089). | Überall Mindesthöhe (`heightIn(min = 52.dp)`) statt starrer Höhe verwenden. | Klein |
| UG-037 | P2 | `[Belegt]` | Sparprojektion, Legende (`ProjectionScreen.kt`) | «wie heute» und «Ziel» sind in der Legende durchgezogen, im Diagramm aber gestrichelt bzw. gepunktet (bekannt: BL-070). | Legenden-Linien exakt an die Darstellung im Diagramm angleichen. | Klein |
| UG-040 | P2 | `[Belegt]` | Lohnmonat, Vermögen, Buchungen (`SavingsScreen.kt`, `BookingsScreen.kt`) | Antippbare Budgetzeilen, Kopf-Statistiken und Aufteilungszeilen tragen keinen Pfeil (bekannt: BL-067). | Einheitlichen kleinen Pfeil als Antipp-Signal ergänzen. | Mittel |
| UG-041 | P2 | `[Belegt]` | Fixkost erfassen (`ProjectionScreen.kt`) | Textfelder «Zahlung an» und «Wofür» haben keine Tastatur-Verkettung (`Next`/`Done`). | Tastatur-Aktionen für flüssiges Weiterspringen ergänzen. | Klein |
| UG-042 | P2 | `[Belegt]` | Passwort-Dialog (`BackupPassword.kt`) | Passwortfelder haben keine `Next`/`Done`-Verkettung. | Erstes Feld mit «Weiter», zweites mit «Fertig» belegen. | Klein |
| UG-043 | P2 | `[Belegt]` | Ersteinrichtung (`SetupScreen.kt`) | Eingabefelder haben keine `Next`/`Done`-Aktionen. | Tastatur-Aktionen ergänzen, um direkt weiterzuspringen. | Klein |
| UG-044 | P2 | `[Belegt]` | Buchungsfilter (`BookingFilter.kt`) | Betragsfelder «Ab CHF» und «Bis CHF» haben keine `Next`/`Done`-Verkettung. | Von «Ab CHF» per Tastatur direkt nach «Bis CHF» springen und dort schliessen. | Klein |
| UG-045 | P2 | `[Belegt]` | Verlaufs-Diagramme (`ProjectionScreen.kt`, `Charts.kt`) | Monatsauswahl im Linien-Diagramm funktioniert nur per Tippen/Ziehen auf der Zeichenfläche (WCAG 2.5.7). | Alternative Tipp-Bedienung (z. B. Vor/Zurück oder Screenreader-Aktionen) ergänzen. | Mittel |
| UG-046 | P2 | `[Belegt]` | Einstellungen, Bitcoin-Tage (`SettingsScreen.kt`) | Tageskreise melden Assistenztechnologien nicht, welcher Wochentag aktiv ist. | Auswahl-Semantik (`toggleable`) ergänzen. | Klein |
| UG-047 | P2 | `[Belegt]` | Kategorie bearbeiten (`CategoriesScreen.kt`) | Symbol-Kacheln melden den gewählten Zustand nur optisch über den Rand. | Auswahl-Semantik (`selectable`) ergänzen. | Klein |
| UG-048 | P2 | `[Belegt]` | Betragsfeld im Kopf (`Form.kt`) | Dynamische Fehler unter dem Betrag werden von Screenreadern nicht automatisch angesagt. | Live-Region-Semantik für Fehlertexte ergänzen. | Klein |
| UG-049 | P2 | `[Belegt]` | Sparziel-Dialog (`Goals.kt`) | «Speichern» ist bei fehlendem Namen still deaktiviert; die Fehler-Markierung am Feld wird dadurch nie ausgelöst. | Knopf antippbar lassen und fehlende Felder klar markieren (oder kurzen Hinweis zeigen). | Klein |
| UG-050 | P2 | `[Belegt]` | Bitcoin-Startbestand (`BtcOpeningDialog.kt`) | «Speichern» ist bei leerer BTC-Menge still deaktiviert, ohne Erklärung am Feld. | Kurzen Hinweis oder Fehler-Markierung beim Speichern-Versuch ergänzen. | Klein |
| UG-051 | P2 | `[Belegt]` | Anlass-Dialog (`OccasionScreens.kt`) | «Speichern» ist bei leerem Namen still deaktiviert, ohne Erklärung am Feld. | Kurzen Hinweis oder Fehler-Markierung beim Speichern-Versuch ergänzen. | Klein |
| UG-052 | P2 | `[Belegt]` | Sperrbildschirm (`LockScreen.kt`) | Der Tipp-Effekt (Ripple) auf «Entsperren» ist eckig statt abgerundet (bekannt: BL-071). | Durch echten `Button` ersetzen (siehe UG-012) oder vor `.clickable` abrunden. | Klein |
| UG-053 | P2 | `[Belegt]` | Sperrbildschirm (`BudgetApp.kt`, `LockScreen.kt`) | Feste 1.9-Sekunden-Wartezeit vor der Fingerabdruck-Abfrage, auch wenn im System Animationen abgeschaltet sind. | Bei deaktivierten System-Animationen die Abfrage sofort ohne Verzögerung zeigen. | Klein |
| UG-057 | P2 | `[Belegt]` | Leerzustände (`Common.kt`, `RepaymentsScreen.kt`, `SavingsAccountScreen.kt`, `BitpandaScreen.kt`, `FixedDetailScreen.kt`, `Goals.kt`, `OccasionScreens.kt`) | Leere Seiten übergeben `""` als Untertitel und erzeugen unnötigen Leerraum ohne erklärenden Satz (bekannt: BL-045). | `EmptyState` ohne zweite Zeile erlauben oder kurzen, hilfreichen Satz ergänzen. | Klein |
| UG-063 | P2 | `[Belegt]` | Buchung bearbeiten (`EditBookingScreen.kt`) | «Auf zweite Kategorie aufteilen» gibt es nur bei neuen Buchungen (bekannt: BL-060). | Aufteilen auch beim nachträglichen Bearbeiten einer bestehenden Ausgabe anbieten. | Mittel |
| UG-064 | P2 | `[Belegt]` | Buchung erfassen (`EditBookingScreen.kt`) | Der Zweitknopf «Und nächste» macht nicht sofort klar, dass er zuerst speichert (bekannt: BL-082). | Klarer beschriften, z. B. «Speichern & nächste». | Klein |
| UG-065 | P2 | `[Belegt]` | Buchung erfassen (`EditBookingScreen.kt`) | Ein versehentlicher Wechsel zwischen Ausgabe und Einnahme löscht die gewählte Kategorie (bekannt: BL-055). | Gewählte Kategorie pro Buchungsart während der Eingabe merken. | Klein |
| UG-001 | P3 | `[Belegt]` | Kategorien und Budgets (`CategoriesScreen.kt`) | Kategorienliste nutzt rohe Material-`Card` statt `AppCard` (bekannt: BL-091). | Auf den gemeinsamen Baustein `AppCard` umstellen. | Klein |
| UG-002 | P3 | `[Belegt]` | Einstellungen (`SettingsScreen.kt`) | «Datensicherung» und «Über die App» nutzen rohe `Card` statt `AppCard` (bekannt: BL-091). | Auf `AppCard` umstellen. | Klein |
| UG-003 | P3 | `[Belegt]` | Lohnmonat & Vermögen (`SavingsScreen.kt`) | Budget-, Diagramm- und Fixkosten-Karten nutzen rohe `Card` statt `AppCard` (bekannt: BL-091). | Auf `AppCard` umstellen. | Klein |
| UG-004 | P3 | `[Belegt]` | Sparziel-Seite (`Goals.kt`) | «Bezahlen» und «Abheben» nutzen direkt `FilledTonalButton` statt `SecondaryButton` (bekannt: BL-089). | Über `SecondaryButton` vereinheitlichen. | Klein |
| UG-005 | P3 | `[Belegt]` | Übersicht, Fällig (`OverviewScreen.kt`) | Aktionsknöpfe unter «Fällig» nutzen direkt `FilledTonalButton` statt `SecondaryButton` (bekannt: BL-089). | Über eine kompakte Variante von `SecondaryButton` vereinheitlichen. | Klein |
| UG-006 | P3 | `[Belegt]` | Lohnmonat, Fixkosten (`SavingsScreen.kt`) | «Buchen», «Betrag übernehmen» und «Nein» nutzen direkt `FilledTonalButton` statt `SecondaryButton` (bekannt: BL-089). | Über `SecondaryButton` vereinheitlichen. | Klein |
| UG-007 | P3 | `[Belegt]` | Einstellungen, Mitteilungen (`SettingsScreen.kt`) | Uhrzeit-Auswahl nutzt als einzige Stelle ein Aufklappmenü (`DropdownMenu`) statt eines Fensters von unten (bekannt: BL-089). | Als `InputSheet` von unten umsetzen wie alle anderen Auswahlen. | Klein |
| UG-008 | P3 | `[Belegt]` | Auswahl-Fenster (`Common.kt`, `SettingsScreen.kt`) | «Schliessen» ist in vier Fenstern als kräftiger Hauptknopf gestaltet statt als heller Zweitknopf (bekannt: BL-089). | «Schliessen» überall einheitlich als hellen Zweitknopf (`FormDismiss`) darstellen. | Klein |
| UG-010 | P3 | `[Belegt]` | Diagramme (`Charts.kt:58`, `:60`) | Diagrammfarben sind als Hex-Werte direkt in der Datei definiert, inkl. ungenutztem Gold (bekannt: BL-093). | Benötigte Diagrammfarben zentral in `Tokens.kt` ablegen. | Klein |
| UG-013 | P3 | `[Belegt]` | Lohnmonat & Vermögen (`SavingsScreen.kt`) | Nutzt festes `Color.White` mit verschiedenen Deckkräften im Kopf statt der Kopf-Tokens (bekannt: BL-093). | Einheitlich `Brand.colors.onHeader` und `onHeaderMuted` verwenden. | Klein |
| UG-054 | P3 | `[Belegt]` | Hauptbereiche (`OverviewScreen.kt`, `SavingsScreen.kt`, `BookingsScreen.kt`) | Hauptzahl im Kopf wechselt zwischen 38 sp und 32 sp je nach Tab (bekannt: BL-087). | Einheitliche Grösse über alle vier Bereiche oder bewusst als Gewichtung belassen (Challenge-Punkt 4). | Klein |
| UG-055 | P3 | `[Belegt]` | Einstellungen & Vermögen (`SettingsScreen.kt`, `SavingsScreen.kt`) | Gleichrangige Zeilen nutzen teils `titleMedium`, teils `bodyLarge` (bekannt: BL-087). | Einheitliche Schriftstufe für alle Navigations- und Einstellungszeilen. | Klein |
| UG-056 | P3 | `[Belegt]` | Übersicht & Jahresübersicht (`OverviewScreen.kt`, `YearScreen.kt`) | «Gespart» ist im Kopf Gold, in Rückblicken und der Jahresübersicht aber Grün (bekannt: BL-072). | Einheitliche Farbrolle festlegen (Challenge-Punkt 3). | Klein |
| UG-058 | P3 | `[Belegt]` | Typografie (`Type.kt`) | Pauschales `tnum` macht Bindestriche im normalen Text («Bitcoin-Kauf») auffällig breit (bekannt: BL-087). | `tnum` gezielt nur für Beträge und Zahlen anwenden (Challenge-Punkt 5). | Mittel |
| UG-059 | P3 | `[Belegt]` | Lohnmonat, Fixkosten (`SavingsScreen.kt`) | Datum und «Wofür» werden mit `·` auf einer Zeile verbunden (bekannt: BL-084). | Auf eigene Zeilen setzen gemäss Design-Regel. | Klein |
| UG-060 | P3 | `[Belegt]` | Kategorie-Seite (`MonthBookings.kt`) | Rhythmus und «Wofür» bei Fixkosten werden mit `·` verbunden (bekannt: BL-084). | Auf eigene Zeilen setzen. | Klein |
| UG-061 | P3 | `[Belegt]` | Buchungen, Suche (`BookingFilter.kt`) | Aktiver Filter-Chip zeigt `Filter · 2` mit Mittelpunkt (bekannt: BL-084). | Als `Filter (2)` schreiben. | Klein |
| UG-062 | P3 | `[Belegt]` | Übersicht, Fällig (`OverviewScreen.kt`) | Datum und «Wofür» werden unter «Fällig» mit `·` verbunden (bekannt: BL-084). | Auf eigene Zeilen setzen oder bewusst als Ausnahme wie Buchungszeilen belassen. | Klein |

---

### ID-Prüfung (Gemini)
* **Alle vergebenen IDs:** `UG-001`, `UG-002`, `UG-003`, `UG-004`, `UG-005`, `UG-006`, `UG-007`, `UG-008`, `UG-009`, `UG-010`, `UG-011`, `UG-012`, `UG-013`, `UG-014`, `UG-015`, `UG-016`, `UG-017`, `UG-018`, `UG-019`, `UG-020`, `UG-021`, `UG-022`, `UG-023`, `UG-024`, `UG-025`, `UG-026`, `UG-027`, `UG-028`, `UG-029`, `UG-030`, `UG-031`, `UG-032`, `UG-033`, `UG-034`, `UG-035`, `UG-036`, `UG-037`, `UG-038`, `UG-039`, `UG-040`, `UG-041`, `UG-042`, `UG-043`, `UG-044`, `UG-045`, `UG-046`, `UG-047`, `UG-048`, `UG-049`, `UG-050`, `UG-051`, `UG-052`, `UG-053`, `UG-054`, `UG-055`, `UG-056`, `UG-057`, `UG-058`, `UG-059`, `UG-060`, `UG-061`, `UG-062`, `UG-063`, `UG-064`, `UG-065`.
* **IDs weder im Backlog noch unter «Explizit entkräftet»:** Keine.

---

## Anhang: Rohfunde Pass 1–3

### Export-Prüfung (Regel 6: Chat-Modus)

* **EXPORT-MANIFEST:** Projekt `budget-android-main` | Säule `ux` | Quelle `Arbeitsordner` | Commit: `unbekannt` | Datum: `2026-12-31 11:05` | Skript: `v4.1` | Dateien im Export: `120` (NUR TEIL-EXPORT: `app/src/main`).
* **Schlusszeilen aller Teile (vollständig, 120 Dateien):**
  * Teil 01: `// ===== ENDE TEIL 01 (17 Dateien) =====`
  * Teil 02: `// ===== ENDE TEIL 02 (1 Dateien) =====`
  * Teil 03: `// ===== ENDE TEIL 03 (1 Dateien) =====`
  * Teil 04: `// ===== ENDE TEIL 04 (13 Dateien) =====`
  * Teil 05: `// ===== ENDE TEIL 05 (11 Dateien) =====`
  * Teil 06: `// ===== ENDE TEIL 06 (8 Dateien) =====`
  * Teil 07: `// ===== ENDE TEIL 07 (5 Dateien) =====`
  * Teil 08: `// ===== ENDE TEIL 08 (12 Dateien) =====`
  * Teil 09: `// ===== ENDE TEIL 09 (26 Dateien) =====`
  * Teil 10: `// ===== ENDE TEIL 10 (18 Dateien) =====`
  * Teil 11: `// ===== ENDE TEIL 11 (1 Dateien) =====`
  * Teil 12: `// ===== ENDE TEIL 12 (1 Dateien) =====`
  * Teil 13: `// ===== ENDE TEIL 13 (6 Dateien) =====`
* **Grundlagen-Dateien:** `CLAUDE.md`, `docs/ui-standards.md`, `docs/entscheidungen.md`, `docs/backlog.md` und `docs/vorlagen/audit-playbook.md` sind vorhanden. `audit-config.json` ist nicht im Bundle enthalten (Blinder Fleck).
* **Screenshots:** 19 Screenshots (Hell- und Dunkelmodus, Beträge verborgen) liegen vor.

---

## Pass 1: Layout, Geometrie, Design-System, 360/384 dp, 200 %-Schrift & Karten-Symmetrie

### 1. Komponenten & Struktur

* **UG-001** `[Belegt]` (bekannt: BL-091 / B-01) | `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt` (`CategoryCard`)
  * **Fund:** Nutzt rohe Material-`Card` statt des gemeinsamen Bausteins `AppCard` (Regel in `CLAUDE.md`).
  * **Zitat:** `Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = CardShape,`

* **UG-002** `[Belegt]` (bekannt: BL-091 / B-02, B-03) | `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt` (`SettingsScreen`)
  * **Fund:** Die Abschnitte «Datensicherung» und «Über die App» nutzen rohe `Card` statt `AppCard`, direkt neben `AppCard`-Abschnitten.
  * **Zitat:** `Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = CardShape,`

* **UG-003** `[Belegt]` (bekannt: BL-091 / B-04, B-05, B-06) | `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt` (`SavingsScreen`, `ChartCard`, `FixedMonthCard`)
  * **Fund:** `budgetCard`, `ChartCard` und `FixedMonthCard` nutzen rohe `Card` statt `AppCard`.
  * **Zitat:** `Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), shape = CardShape,`

* **UG-004** `[Belegt]` (bekannt: BL-089 / B-07, B-08) | `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt` (`GoalScreen`)
  * **Fund:** «Bezahlen» und «Abheben» nutzen direkt `FilledTonalButton` statt `SecondaryButton` (Regel in `CLAUDE.md`).
  * **Zitat:** `FilledTonalButton(onClick = { onPay(goal.id) }, enabled = goal.saved > 0, contentPadding = pad,`

* **UG-005** `[Belegt]` (bekannt: BL-089 / B-09) | `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt` (`DueRowLayout`)
  * **Fund:** Fällige Posten nutzen direkt `FilledTonalButton` statt `SecondaryButton`.
  * **Zitat:** `androidx.compose.material3.FilledTonalButton(onClick = onPrimary,`

* **UG-006** `[Belegt]` (bekannt: BL-089 / B-10, B-11, B-12) | `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt` (`FixedMonthCard`)
  * **Fund:** «Buchen», «Betrag übernehmen» und «Nein» nutzen direkt `FilledTonalButton` statt `SecondaryButton`.
  * **Zitat:** `androidx.compose.material3.FilledTonalButton(onClick = { onBookDue(dueItem) },`

* **UG-007** `[Belegt]` (bekannt: BL-089 / B-18) | `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt` (`ReminderCard`)
  * **Fund:** Die Uhrzeit-Auswahl bei Mitteilungen ist das einzige `DropdownMenu` in der App; alle anderen Auswahlen öffnen ein `InputSheet` von unten.
  * **Zitat:** `androidx.compose.material3.DropdownMenu(expanded = hourMenu, onDismissRequest = { hourMenu = false }) {`

* **UG-008** `[Belegt]` (bekannt: BL-089 / B-26, B-27, B-28, B-29) | `app/src/main/java/ch/privat/budget/ui/screens/Common.kt` (`MonthPickerSheet`, `YearMonthSheet`, `DayOfMonthSheet`) & `SettingsScreen.kt` (`StartValuesSheet`)
  * **Fund:** «Schliessen» wird als kräftiger Hauptknopf (`FormConfirm`) dargestellt, obwohl nichts bestätigt wird (im Gegensatz zu `CurrencySheet` und `FixedPickSheet`, die `FormDismiss` nutzen).
  * **Zitat:** `confirmButton = { FormConfirm(onClick = onDismiss) { Text(tr("Schliessen")) } },`

---

### 2. Design-Tokens, Farben & Kontrast

* **UG-009** `[Belegt]` (bekannt: BL-024 / H-01 bis H-04) | `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:372` (`HeaderWarning`, `GoldOnNavy`)
  * **Fund:** Hartcodierter Hex-Wert `GoldOnNavy` mitten in der Screen-Datei. Zudem Verstoss gegen die Gold-Regel (`CLAUDE.md`: Gold nur für «+», Gespartes und Bitcoin), da Warnungen im Kopf optisch wie die goldene Gespart-Zeile direkt darunter wirken.
  * **Zitat:** `private val GoldOnNavy = Color(0xFFE8C96A)`

* **UG-010** `[Belegt]` (bekannt: BL-093 / H-08, H-09, B-39) | `app/src/main/java/ch/privat/budget/ui/screens/Charts.kt:58` & `:60` (`chartPalette`)
  * **Fund:** Hartcodierte Hex-Farben für Diagramme ausserhalb von `ui/theme/Tokens.kt`, inklusive eines ungenutzten `Gold`-Eintrags in der Liste.
  * **Zitat:** `listOf(Color(0xFFB9C6E4), Gold, Color(0xFF7FA6C9), Color(0xFFE3CF8E), Color(0xFF8E9BB5), Color(0xFF6E8CB0), Color(0xFF5A6478))`

* **UG-011** `[Belegt]` (bekannt: BL-025 / H-05, H-06) | `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt` (`ProjectionScreen`)
  * **Fund:** Im Kopf der Sparprojektion steht auch ein negatives Ergebnis («Du gibst … mehr aus, als du verdienst») in `Gold` statt in `Brand.colors.onHeaderNegative`.
  * **Zitat:** `else tr("Du gibst {0} pro Monat mehr aus, als du verdienst", ch.privat.budget.ui.moneyWhole(-plan.savedPerMonth)), Gold,`

* **UG-012** `[Belegt]` (bekannt: BL-071 / H-07, E-08) | `app/src/main/java/ch/privat/budget/ui/screens/LockScreen.kt` (`LockScreen`)
  * **Fund:** «Entsperren» ist ein goldener Text-Container statt eines echten `Button` (Verstoss gegen die Gold-Regel und keine einheitliche Button-Geometrie/Ripple-Form).
  * **Zitat:** `modifier = Modifier.background(Gold, RoundedCornerShape(50)).clickable(onClick = onUnlock)`

* **UG-013** `[Belegt]` (bekannt: BL-093 / X-01 ff.) | `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt` (`SavingsScreen`, `MiniStat`)
  * **Fund:** Nutzt hartcodiertes `Color.White` sowie `Color.White.copy(alpha = 0.8f)` und `0.7f` im Kopf statt `Brand.colors.onHeader` und `Brand.colors.onHeaderMuted`.
  * **Zitat:** `color = Color.White.copy(alpha = 0.8f),`

* **UG-014** `[Wahrscheinlich]` (bekannt: BL-074 / K-01) | `app/src/main/java/ch/privat/budget/ui/theme/Theme.kt` (`LightColors`) & `Color.kt` (`Negative`)
  * **Fund:** Fehlerfarbe `Negative` (`#B4533A`) auf grauem Eingabefeld `surfaceVariant` (`#EEF0F3`) in `InputSheet` liegt vermutlich knapp unter WCAG AA 4.5:1 für normalen Text. **In Pass 5 per Skript prüfen.**
  * **Zitat:** `val Negative = Color(0xFFB4533A)`

* **UG-015** `[Wahrscheinlich]` (bekannt: BL-073 / K-04) | `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt` (`GoalProgress`)
  * **Fund:** Goldener Fortschrittsbalken (`Gold`, `#D4AF37`) auf `surfaceVariant` (`#EEF0F3`) im Hellmodus hat sehr schwachen Non-Text-Kontrast (< 3:1), auch visuell schwach erkennbar in `Screenshot_20261231_110609_SpendSense.jpg` (Sparziel «Hochzeit»). **In Pass 5 per Skript prüfen.**
  * **Zitat:** `color = if (p.reached) Positive else Gold, trackColor = MaterialTheme.colorScheme.surfaceVariant,`

* **UG-016** `[Wahrscheinlich]` (bekannt: BL-073 / K-05, K-06) | `app/src/main/java/ch/privat/budget/ui/screens/Charts.kt` (`MonthBars`) & `MonthBookings.kt` (`CategoryScreen`)
  * **Fund:** Nicht gewählte Säulen mit `alpha = 0.45f` unterschreiten vermutlich den 3:1-Kontrast für grafische Elemente. **In Pass 5 per Skript prüfen.**
  * **Zitat:** `val alpha = if (i == selected) 1f else 0.45f`

* **UG-017** `[Wahrscheinlich]` (bekannt: BL-069 / K-07) | `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt` (`SettingsScreen`)
  * **Fund:** Die 7 Tageskreise der Bitcoin-Erinnerung nutzen `outlineVariant` als Rand auf `surface`, was im Hellmodus kaum sichtbar ist (< 3:1). **In Pass 5 per Skript prüfen.**
  * **Zitat:** `.border(1.dp, if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,`

---

### 3. Geometrie, 360/384 dp & 130 %–200 %-Schriftgrösse

* **UG-018** `[Belegt]` (bekannt: BL-022 / T-01, T-21, T-22) | `app/src/main/java/ch/privat/budget/ui/screens/YearScreen.kt` (`DetailLine`)
  * **Fund:** Antippbare Detailzeilen in der Jahresübersicht haben nur `.padding(vertical = 5.dp)` (ca. 26 dp Höhe) und liegen dicht untereinander – deutlicher Verstoss gegen `48.dp` Touch-Target (`docs/ui-standards.md`).
  * **Zitat:** `Row(Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(vertical = 5.dp))`

* **UG-019** `[Belegt]` (bekannt: BL-023 / T-02) | `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt` (`PlanLine`)
  * **Fund:** Antippbare Fixkosten-Zeilen unter «So setzt es sich zusammen» haben nur `.padding(vertical = 3.dp)` (unter 32 dp Höhe), direkt untereinander.
  * **Zitat:** `.padding(vertical = 3.dp),`

* **UG-020** `[Belegt]` (bekannt: BL-023 / T-03) | `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt` (`SplitRow`)
  * **Fund:** Die antippbaren Zeilen der Vermögensaufteilung im Kopf haben nur `.heightIn(min = 36.dp)` und liegen direkt untereinander (sichtbar in `Screenshot_20261231_110550_SpendSense.jpg`).
  * **Zitat:** `Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).heightIn(min = 36.dp),`

* **UG-021** `[Belegt]` (bekannt: BL-023 / T-04) | `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt` (`YearLine`)
  * **Fund:** Antippbare Zeilen im Monats- und Jahresrückblick haben nur `.heightIn(min = 36.dp)` direkt untereinander.
  * **Zitat:** `Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).heightIn(min = 36.dp),`

* **UG-022** `[Belegt]` (bekannt: BL-023 / T-05, T-06, T-07) | `app/src/main/java/ch/privat/budget/ui/screens/Common.kt` (`CalcLine`, `DetailRow`)
  * **Fund:** Antippbare Rechnungs- und Detailzeilen haben nur `.heightIn(min = 40.dp)` direkt untereinander (unter `48.dp`).
  * **Zitat:** `Modifier.fillMaxWidth().then(if (action != null) Modifier.clickable(onClick = action) else Modifier).heightIn(min = 40.dp)`

* **UG-023** `[Belegt]` (bekannt: BL-023 / T-08) | `app/src/main/java/ch/privat/budget/ui/screens/Charts.kt` (`Legend`)
  * **Fund:** Antippbare Legenden-Einträge («Einnahmen …», «Ausgaben …») haben nur `.padding(vertical = 8.dp)` (ca. 32 dp hoch).
  * **Zitat:** `Row(Modifier.clickable(onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically)`

* **UG-024** `[Belegt]` (bekannt: BL-023 / T-09) | `app/src/main/java/ch/privat/budget/ui/screens/BookingsScreen.kt` (`BookingsScreen`)
  * **Fund:** Antippbare Kopf-Links («Einnahmen», «in Bitcoin») haben nur `.padding(vertical = 8.dp)` (ca. 32 dp hoch), direkt unter der ebenfalls antippbaren Hauptzahl.
  * **Zitat:** `val part = { p: String -> Modifier.clip(RoundedCornerShape(8.dp)).clickable { openPart(p) }.padding(vertical = 8.dp) }`

* **UG-025** `[Belegt]` (bekannt: BL-023 / T-10, BL-066 / T-11) | `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt` (`HeaderWarning`, `HeaderLink`)
  * **Fund:** `HeaderWarning` hat `.heightIn(min = 32.dp)`, `HeaderLink` («Vermögen») hat `.heightIn(min = 40.dp)` – beide unter `48.dp`.
  * **Zitat:** `Modifier.padding(top = 6.dp).clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick).heightIn(min = 32.dp),`

* **UG-026** `[Belegt]` (bekannt: BL-066 / T-24, T-25, T-26) | `app/src/main/java/ch/privat/budget/ui/components/Form.kt` (`FormSegments`, `ShowAll`, `HeaderAmountField`)
  * **Fund:** `FormSegments`-Segmente sind `.heightIn(min = 42.dp)`, «Alle/Weniger» (`ShowAll`) und die Währungsauswahl im Kopf haben nur `.padding(vertical = 6.dp)` (ca. 32 dp).
  * **Zitat:** `Modifier.weight(1f).heightIn(min = 42.dp).clip(RoundedCornerShape(Radius.field - 2.dp))`

* **UG-027** `[Belegt]` (bekannt: BL-066 / T-29, T-30) | `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt` (`SettingsScreen`) & `CategoriesScreen.kt` (`CategoryIconBox`)
  * **Fund:** Die 7 Tageskreise und die Symbol-Kacheln sind fest `.size(40.dp)` statt `48.dp`.
  * **Zitat:** `Modifier.size(40.dp).clip(androidx.compose.foundation.shape.CircleShape)`

* **UG-028** `[Wahrscheinlich]` (teils bekannt: BL-089 / B-19 bis B-25) | `app/src/main/java/ch/privat/budget/ui/screens/FixedDetailScreen.kt:94`, `RepaymentsScreen.kt:62`, `SettingsScreen.kt:249,253,287`, `SetupScreen.kt:179,191,194,197`
  * **Fund:** Mehrere Buttons nutzen starres `.height(48.dp)` oder `.height(52.dp)` statt `.heightIn(min = 52.dp)`. Bei 130 %–200 % System-Schriftzoom kann der Button-Text vertikal abgeschnitten werden.
  * **Zitat:** `Button(onClick = { folderLauncher.launch(null) }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text(tr("Ordner wählen")) }`

* **UG-029** `[Belegt]` (bekannt: BL-012 / G-01) | `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt` (`AccountGrid`)
  * **Fund:** Beträge in den 2-spaltigen Kontokacheln nutzen `Text(..., softWrap = false)` ohne `FitText` – bei langen Beträgen oder grosser Schrift werden Ziffern rechts abgeschnitten.
  * **Zitat:** `Text(fmt(t.amount, withCurrency = false), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, softWrap = false)`

* **UG-030** `[Belegt]` (bekannt: BL-014 / G-03, G-04) | `app/src/main/java/ch/privat/budget/ui/components/Form.kt` (`FormSegments`)
  * **Fund:** Segmente nutzen `maxLines = 1, softWrap = false` ohne `FitText`; bei 130 %–200 % Schrift werden Beschriftungen wie «Einnahmen» oder «Karte / Lastschrift» abgeschnitten.
  * **Zitat:** `Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false,`

* **UG-031** `[Belegt]` (bekannt: BL-015 / G-05, G-06) | `app/src/main/java/ch/privat/budget/ui/components/Form.kt` (`FormRow`)
  * **Fund:** Beschriftung (`maxLines = 1, softWrap = false`) und Wert (`maxLines = 1, Ellipsis`) stehen starr in einer Zeile; bei grosser Schrift wird der Wert stark gekürzt.
  * **Zitat:** `Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, maxLines = 1,`

* **UG-032** `[Belegt]` (bekannt: BL-017 / G-08) | `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt` (`SplitRow`)
  * **Fund:** Die Prozentspalte in der Vermögensaufteilung hat eine feste Breite `.width(52.dp)`; bei grosser Schrift kleben Betrag und Prozentwert aneinander.
  * **Zitat:** `modifier = Modifier.width(52.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)`

* **UG-033** `[Belegt]` (bekannt: BL-020 / L-01) | `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt` (`SplitRow`)
  * **Fund:** Ein `Spacer(Modifier.weight(1f))` konkurriert mit `Text(..., Modifier.weight(1f, fill = false))` und halbiert die verfügbare Breite für den Kategorienamen.
  * **Zitat:** `color = if (category == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f, fill = false),`

* **UG-034** `[Belegt]` (bekannt: BL-021 / L-02, L-03) | `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt` (`SettingsScreen`)
  * **Fund:** Bei «App-Sperre» und «Mit Passwort schützen» fehlt ein rechter Abstand (`padding(end = 16.dp)`) zwischen der Text-`Column` und dem `Switch`.
  * **Zitat:** `Column(Modifier.weight(1f)) { Text(tr("App-Sperre"), style = MaterialTheme.typography.titleMedium)`

* **UG-035** `[Belegt]` | `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt` (`BudgetApp`, FAB)
  * **Fund:** Im ungescrollten Initialzustand verdeckt der goldene FAB («+») den Betrag bzw. Prozentwert der untersten sichtbaren Zeile (z. B. `-21.5 %` bei Bitcoin auf «Vermögen» in `Screenshot_20261231_110550_SpendSense.jpg` / `Screenshot_20261231_110723_SpendSense.jpg` sowie den Budgetbetrag bei «Lebensmittel» im «Lohnmonat» in `Screenshot_20261231_110548_SpendSense.jpg`).
  * **Zitat:** Visuell belegt in `Screenshot_20261231_110550_SpendSense.jpg`, `Screenshot_20261231_110723_SpendSense.jpg` und `Screenshot_20261231_110548_SpendSense.jpg`.

---

### 4. Karten-Slot-Symmetrie & Metrik-Platzierung

* **UG-036** `[Belegt]` | `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt` (`AccountGrid`)
  * **Fund:** In den 2-spaltigen Kontokacheln auf der Übersicht steht bei Bitcoin das dynamische Prozent-Delta (`-21.5 %`) per `AnnotatedString` direkt neben dem Titel (`Bitcoin -21.5 %`), während die anderen 3 Kacheln nur den Titel zeigen (sichtbar in `Screenshot_20261231_110543_SpendSense.jpg` und `Screenshot_20261231_110705_SpendSense.jpg`). Titel und dynamische Metrik konkurrieren um dieselbe schmale Slot-Zeile.
  * **Zitat:** `append(if (t.extraColor != null) " " else if (pair.size == 2) "\n" else ", ")`

* **UG-037** `[Belegt]` (bekannt: BL-070 / E-06, E-07) | `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt` (`ProjectionChart`)
  * **Fund:** In der Legende der Sparprojektion werden «wie heute» (im Diagramm gestrichelt) und «Ziel» (im Diagramm gepunktet) als durchgezogene Linien gezeichnet (sichtbar in `Screenshot_20261231_110658_SpendSense.jpg`).
  * **Zitat:** `if (baseline.isNotEmpty()) LegendItem({ Box(Modifier.size(width = 14.dp, height = 2.dp).background(muted)) }, tr("wie heute"), muted)`

---

### 5. Visuelle Semiotik & Antippbarkeit

* **UG-038** `[Belegt]` (bekannt: BL-026 / A-01) | `app/src/main/java/ch/privat/budget/ui/screens/Common.kt` (`SectionHeader`)
  * **Fund:** Aktionen rechts neben Abschnittstiteln («Alle», «Bearbeiten», «Neues Ziel», «Hinzufügen») sind schmucklose `TextButton`s ohne Pfeil oder Fläche und wirken optisch wie eine zweite Überschrift (sichtbar in `Screenshot_20261231_110543_SpendSense.jpg`, `Screenshot_20261231_110548_SpendSense.jpg`, `Screenshot_20261231_110609_SpendSense.jpg`, `Screenshot_20261231_110641_SpendSense.jpg`).
  * **Zitat:** `androidx.compose.material3.TextButton(onClick = onAction, modifier = Modifier.alignByBaseline()) {`

* **UG-039** `[Belegt]` (bekannt: BL-022 / A-02, A-03) | `app/src/main/java/ch/privat/budget/ui/screens/YearScreen.kt` (`MonthLine`, `DetailLine`)
  * **Fund:** In der Jahresübersicht (`Screenshot_20261231_110654_SpendSense.jpg`) haben die aufklappbaren Monatszeilen keinen `FoldChevron`, und aufgeklappte antippbare `DetailLine`-Zeilen haben keinen Pfeil, sodass sie wie reiner Text aussehen.
  * **Zitat:** `Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).clickable(onClick = onClick)) {`

* **UG-040** `[Belegt]` (bekannt: BL-067 / A-04, A-08, A-09, A-10, A-11) | `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt` (`BudgetRow`, `MiniStat`, `SplitRow`) & `BookingsScreen.kt` (`BookingsScreen`)
  * **Fund:** Antippbare Budgetzeilen, Kopf-Statistiken («Einnahmen», «Ausgaben», «Bitcoin gekauft») und die Vermögensaufteilung tragen keinen Pfeil-Indikator (sichtbar in `Screenshot_20261231_110548_SpendSense.jpg` und `Screenshot_20261231_110550_SpendSense.jpg`).
  * **Zitat:** `Column(Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(horizontal = 16.dp, vertical = 12.dp))`

---

### Blinde Flecken (Pass 1)
* `audit-config.json` fehlt im Export-Bundle.
* Keine Screenshots bei 130 %–200 % System-Schriftzoom, bei 360 dp Breite oder im Querformat (600/840 dp).
* Keine aktive Python-Ausführung für exakte WCAG-2.2-Kontrastrechnungen (kritische Paare sind als `[Wahrscheinlich]` mit Vermerk «In Pass 5 per Skript prüfen» markiert).

---

## Pass 2: Accessibility (WCAG 2.2), Tastatur/IME, Mikro-States & System-Chrome

### 1. Tastatur (IME) & Formular-Ergonomie

* **UG-041** `[Belegt]` | `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt` (`FixedCostScreen`)
  * **Fund:** Die Textfelder «Zahlung an» (`shop`) und «Wofür» (`what`) definieren weder `imeAction = ImeAction.Next` / `Done` noch eine Fokus-Verkettung, sodass die Tastatur nicht flüssig von Feld zu Feld weiterspringt (im Gegensatz zu `EditBookingScreen`).
  * **Zitat:** `keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),`

* **UG-042** `[Belegt]` | `app/src/main/java/ch/privat/budget/ui/screens/BackupPassword.kt` (`PasswordField`)
  * **Fund:** Im Passwort-Dialog (`SetBackupPasswordDialog`) haben beide Passwortfelder nur `keyboardType = KeyboardType.Password` ohne `ImeAction.Next` beim ersten und `ImeAction.Done` beim zweiten Feld.
  * **Zitat:** `keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),`

* **UG-043** `[Belegt]` | `app/src/main/java/ch/privat/budget/ui/screens/SetupScreen.kt` (`SetupScreen`, `MoneyField`)
  * **Fund:** Die Eingabefelder in der Ersteinrichtung (Kontostand, Lohn, Lohntag, BTC-Bestand, bezahlter Betrag) definieren keine `imeAction` und keine `KeyboardActions`, um per Tastatur zum nächsten Feld oder nächsten Schritt zu springen.
  * **Zitat:** `keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),`

* **UG-044** `[Belegt]` | `app/src/main/java/ch/privat/budget/ui/screens/BookingFilter.kt` (`BookingFilterPage`)
  * **Fund:** Die beiden Betragsfelder «Ab CHF» und «Bis CHF» haben keine `ImeAction.Next` / `Done`-Verkettung, um direkt von «Ab» nach «Bis» zu wechseln und die Tastatur zu schliessen.
  * **Zitat:** `keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))`

---

### 2. Screenreader & WCAG 2.2 AA Semantik

*(Hinweis: Laut `docs/entscheidungen.md` ist ein allgemeiner Ausbau der Vorlesefunktion aktuell nicht gewünscht; die folgenden Punkte sind dennoch reale WCAG-2.2-AA-Lücken.)*

* **UG-045** `[Belegt]` | `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt` (`ProjectionChart`) & `Charts.kt` (`NetWorthLine`)
  * **Fund:** Die zeitliche Auswahl auf dem Verlauf-Diagramm funktioniert nur per Tippen oder horizontalem Ziehen auf dem `Canvas` (`detectTapGestures` / `detectHorizontalDragGestures`). Es fehlt eine alternative Bedienung per Tipp-Knöpfen oder `customActions` (WCAG 2.5.7 Dragging Movements).
  * **Zitat:** `.pointerInput(points.size) { detectHorizontalDragGestures { c, _ -> pick(c.position.x, size.width.toFloat()) } }`

* **UG-046** `[Belegt]` | `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt` (`SettingsScreen`)
  * **Fund:** Die 7 Tageskreise für die Bitcoin-Erinnerung («Mo» bis «So») nutzen `.clickable` statt `.toggleable(..., role = Role.Checkbox)` oder `selectable`. Für Assistenztechnologien ist nicht erkennbar, welcher Wochentag aktiv ist.
  * **Zitat:** `.clickable { vm.setBtcReminder(if (on) null else d) },`

* **UG-047** `[Belegt]` | `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt` (`CategoryDialog`)
  * **Fund:** Die Symbol-Auswahlkacheln nutzen `.clickable { iconKey = item.key }` ohne `selectable(selected = ...)`-Semantik, sodass der ausgewählte Zustand nur visuell über den Rand kommuniziert wird.
  * **Zitat:** `Box(Modifier.clip(RoundedCornerShape(12.dp)).clickable { iconKey = item.key }) {`

* **UG-048** `[Belegt]` | `app/src/main/java/ch/privat/budget/ui/components/Form.kt` (`HeaderAmountField`)
  * **Fund:** Dynamische Fehlermeldungen unter dem Betragsfeld («Betrag fehlt», «Ungültiger Betrag») haben keine `liveRegion`-Semantik (`LiveRegionMode.Polite`), sodass Screenreader nach dem Tippen auf «Speichern» den Fehler nicht automatisch ansagen.
  * **Zitat:** `Text(error ?: hint.orEmpty(), style = MaterialTheme.typography.bodySmall, color = if (error != null) colors.onHeaderNegative`

---

### 3. Mikro-States, Feedback & visuelle Stabilität

* **UG-049** `[Belegt]` | `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt` (`GoalDialog`)
  * **Fund:** Der «Speichern»-Knopf ist bei fehlendem Namen oder ungültigem Zielbetrag deaktiviert (`enabled = ok`), ohne dass ein Hilfetext erklärt, was fehlt. Da der Knopf nicht antippbar ist, wird `tried` nie `true` und die Fehler-Markierung am Namensfeld (`isError = tried && name.isBlank()`) wird im normalen Fluss nie ausgelöst.
  * **Zitat:** `FormConfirm(enabled = ok, onClick = { onSave(current?.id, name, target ?: 0, saved ?: 0, month); onDismiss() })`

* **UG-050** `[Belegt]` | `app/src/main/java/ch/privat/budget/ui/screens/BtcOpeningDialog.kt` (`BtcOpeningDialog`)
  * **Fund:** Bei leerem Feld «Menge in BTC» ist «Speichern» still deaktiviert (`enabled = canSave`), ohne dass das Feld oder ein kurzer Hinweis erklärt, dass die Menge Pflicht ist.
  * **Zitat:** `FormConfirm(enabled = canSave, onClick = {`

* **UG-051** `[Belegt]` | `app/src/main/java/ch/privat/budget/ui/screens/OccasionScreens.kt` (`OccasionSheet`)
  * **Fund:** Bei leerem Anlass-Namen ist «Speichern» still deaktiviert (`enabled = canSave`), ohne Erklärung am Feld.
  * **Zitat:** `FormConfirm(enabled = canSave, onClick = {`

* **UG-052** `[Belegt]` (bekannt: BL-071 / E-08) | `app/src/main/java/ch/privat/budget/ui/screens/LockScreen.kt` (`LockScreen`)
  * **Fund:** Der «Entsperren»-Text hat `.clickable(onClick = onUnlock)` ohne vorheriges `.clip(RoundedCornerShape(50))`, sodass der Pressed-/Ripple-Effekt eckig über die abgerundete Pille hinausragt.
  * **Zitat:** `modifier = Modifier.background(Gold, RoundedCornerShape(50)).clickable(onClick = onUnlock)`

* **UG-053** `[Belegt]` | `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt` (`BudgetApp`) & `LockScreen.kt` (`LOCK_PROMPT_DELAY_MS`)
  * **Fund:** Die feste Wartezeit `kotlinx.coroutines.delay(LOCK_PROMPT_DELAY_MS)` (1.9 s) vor der Fingerabdruck-Abfrage ignoriert die Android-Systemeinstellung «Animationen entfernen» (`ANIMATOR_DURATION_SCALE == 0f`). Wer Animationen im System abschaltet, wartet dennoch fast 2 Sekunden vor dem Entsperren.
  * **Zitat:** `kotlinx.coroutines.delay(ch.privat.budget.ui.screens.LOCK_PROMPT_DELAY_MS)`

---

### 4. System-Chrome, Gesten & visuelles Privacy-Masking

* **Geprüft: kein Fund** bei System-Chrome (`BudgetApp.kt`, `MainActivity.kt`, Screenshots Hell/Dunkel: Statusbar-Icons weiss auf Nachtblau, Navigationsleiste passt sich Hell/Dunkel an), prädiktiver Zurück-Geste (`AndroidManifest.xml`, `BudgetApp.kt`, `LockScreen.kt`, `InputSheet.kt`) und visuellem Privacy-Masking (alle 19 Screenshots sowie `ui/Privacy.kt`, `BalanceDialog.kt`, `SavingsAccountScreen.kt`, `BitpandaScreen.kt`, `OverviewScreen.kt`, `SavingsScreen.kt`, `BookingsScreen.kt`, `YearScreen.kt`, `ProjectionScreen.kt` maskieren fertige Betragstexte konsistent gemäss Entscheid vom 30.12.2026).

---

### Blinde Flecken (Pass 2)
* Kein Live-Gerät zum Testen der echten Bildschirmtastatur (IME-Überlappung in langen `InputSheet`-Dialogen wie `SalaryDialog` oder `CategoryDialog` bei kleinen Bildschirmen).
* Keine Live-Prüfung mit TalkBack oder Switch Access.

---

## Pass 3: Informations-Hierarchie, Onboarding, Typografie-Layout & Alltags-Ergonomie

### 1. Makro-UX & Informations-Hierarchie

* **UG-054** `[Belegt]` (bekannt: BL-087 / C-05 bis C-09) | `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt` (`OverviewScreen`), `SavingsScreen.kt` (`SavingsScreen`) & `BookingsScreen.kt` (`BookingsScreen`)
  * **Fund:** Die Hauptzahl im nachtblauen Kopf nutzt auf «Übersicht» und «Vermögen» `displayMedium` (38 sp), auf «Buchungen» und «Lohnmonat» dagegen `displaySmall` (32 sp). Beim Wechseln zwischen den vier Hauptbereichen springt die Grösse der primären Kennzahl (sichtbar im Vergleich `Screenshot_20261231_110543_SpendSense.jpg` vs. `Screenshot_20261231_110545_SpendSense.jpg` / `Screenshot_20261231_110548_SpendSense.jpg`).
  * **Zitat:** `HeaderAmount(ch.privat.budget.ui.amountText(hide, exp), exp, style = MaterialTheme.typography.displaySmall, color = Color.White)`

* **UG-055** `[Belegt]` (bekannt: BL-087 / C-02, C-03, C-04) | `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt` (`SettingsScreen`, `ReminderSwitch`, `StartRow`) & `SavingsScreen.kt` (`PlanLink`)
  * **Fund:** Gleichrangige Navigations- und Einstellungszeilen nutzen unterschiedliche Typografie-Stufen: «Mein Plan» und «Kategorien und Budgets» sind unter «Vermögen» `titleMedium` (16 sp Medium), in den «Einstellungen» aber `bodyLarge` (15 sp Normal), während «App-Sperre» und «Mitteilungen» dort wiederum `titleMedium` sind.
  * **Zitat:** `Text(title, style = MaterialTheme.typography.titleMedium)`

* **UG-056** `[Belegt]` (bekannt: BL-072 / H-10, H-11, H-12) | `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt` (`YearReviewCard`, `ReviewCard`) & `YearScreen.kt` (`MonthLine`)
  * **Fund:** «Gespart» wird im Kopf der Übersicht in `Gold` dargestellt, im Monats-/Jahresrückblick und in der Jahresübersicht dagegen in `Positive` (Grün). Die Farbrolle für «Gespartes» wechselt damit zwischen den Ansichten.
  * **Zitat:** `color = if (saved < 0) MaterialTheme.colorScheme.error else if (future) muted else Positive,`

---

### 2. Zero-to-One Onboarding & Kaltstart-UX

* **UG-057** `[Belegt]` (bekannt: BL-045 / C-21, C-22, C-23) | `app/src/main/java/ch/privat/budget/ui/screens/Common.kt` (`EmptyState`), `RepaymentsScreen.kt`, `SavingsAccountScreen.kt`, `BitpandaScreen.kt`, `FixedDetailScreen.kt`, `Goals.kt` & `OccasionScreens.kt`
  * **Fund:** Mehrere Leerzustände übergeben einen leeren String `""` als zweiten Parameter an `EmptyState`. Da `EmptyState` die zweite `Text`-Zeile trotzdem mit `padding(top = 8.dp)` rendert, entsteht unnötiger vertikaler Leerraum ohne erklärenden Folgeschritt.
  * **Zitat:** `if (open.isEmpty()) EmptyState(tr("Keine offenen Rückzahlungen"), "")`

---

### 3. Visuelle Typografie & Layout-Copy-Hygiene

* **UG-058** `[Belegt]` (bekannt: BL-087 / C-01) | `app/src/main/java/ch/privat/budget/ui/theme/Type.kt` (`inter`)
  * **Fund:** `fontFeatureSettings = "tnum"` wird pauschal auf alle Textstile (inkl. Fliesstext und Titel) angewendet. In der Schriftart *Inter* verbreitert `tnum` auch den Bindestrich, sodass Begriffe wie «Bitcoin-Kauf» optisch auseinanderfallen (sichtbar in `Screenshot_20261231_110558_SpendSense.jpg`).
  * **Zitat:** `fontFeatureSettings = "tnum",`

* **UG-059** `[Belegt]` (bekannt: BL-084 / C-14) | `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt` (`FixedMonthCard`)
  * **Fund:** Bei den Fixkosten im Lohnmonat werden Status/Datum und «Wofür» mit `·` auf einer Zeile aneinandergereiht. Laut `CLAUDE.md` ist `·` nur in der zweiten Zeile einer Buchung zulässig.
  * **Zitat:** `+ ch.privat.budget.util.BookingName.detail(it.cost.name).let { w -> if (w.isEmpty()) "" else " · $w" },`

* **UG-060** `[Belegt]` (bekannt: BL-084 / C-15) | `app/src/main/java/ch/privat/budget/ui/screens/MonthBookings.kt` (`CategoryScreen`)
  * **Fund:** Im Abschnitt «Fixkosten in dieser Kategorie» werden Rhythmus und «Wofür» mit `·` verbunden statt auf eigene Zeilen gesetzt.
  * **Zitat:** `listOf(intervalName(f.intervalMonths), ch.privat.budget.util.BookingName.detail(f.name)).filter { it.isNotEmpty() }.joinToString(" · "),`

* **UG-061** `[Belegt]` (bekannt: BL-084 / C-16) | `app/src/main/java/ch/privat/budget/ui/screens/BookingFilter.kt` (`ActiveFilterChips`)
  * **Fund:** Der aktive Filter-Chip nutzt `·` als Trenner (`Filter · 2`) statt Klammern oder eines Badges.
  * **Zitat:** `label = { Text(if (on) tr("Filter · {0}", filter.activeCount) else tr("Filter"), softWrap = false) },`

* **UG-062** `[Belegt]` (bekannt: BL-084 / C-17) | `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt` (`DueRow`)
  * **Fund:** Unter «Fällig» werden Datum und «Wofür» mit `·` auf einer Zeile verbunden.
  * **Zitat:** `listOf(Dates.dayMonth(d.date), if (income) "" else ch.privat.budget.util.BookingName.detail(d.title)).filter { it.isNotEmpty() }.joinToString(" · ")`

---

### 4. Alltags-Flows & Navigations-Ergonomie

* **UG-063** `[Belegt]` (bekannt: BL-060 / F-10) | `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt` (`EditBookingScreen`)
  * **Fund:** «Auf zweite Kategorie aufteilen» ist auf neue Buchungen beschränkt (`isNew`). Wer einen Einkauf nachträglich aufteilen will, muss den Betrag von Hand verkleinern und eine zweite Buchung komplett neu erfassen.
  * **Zitat:** `val canSplit = isNew && kind == BookingKind.EXPENSE && !foreign && !sharing && paying == null && fromDue == null`

* **UG-064** `[Belegt]` (bekannt: BL-082 / C-36) | `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt` (`EditBookingScreen`)
  * **Fund:** Der Zweitknopf «Und nächste» (sichtbar in `Screenshot_20261231_110619_SpendSense.jpg`) macht im Deutschen nicht sofort klar, dass er die aktuelle Buchung zuerst speichert (im Englischen heisst er «Save and next»).
  * **Zitat:** `else if (isNew && plain) FormDismiss(onClick = { save(true) }, modifier = Modifier.weight(1f)) { Text(tr("Und nächste"), maxLines = 1, softWrap = false) }`

* **UG-065** `[Belegt]` (bekannt: BL-055 / U-25) | `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt` (`EditBookingScreen`)
  * **Fund:** Beim Umschalten zwischen «Ausgabe» und «Einnahme» wird `categoryId = null` gesetzt, ohne die zuvor gewählte Kategorie pro Art zu merken. Ein versehentlicher Tipp auf den anderen Tab löscht die Auswahl.
  * **Zitat:** `kind = k; categoryId = null; categoryAuto = false; categoryTouched = false`

---

### Blinde Flecken (Pass 3)
* Kein Live-Test des Zero-to-One-Onboardings (`SetupScreen`) mit echten Eingaben und Abbruch-/Wiederaufnahme-Szenarien.
* Keine Prüfung von Tablet-/Querformat-Zeilenlängen (> 70–80 Zeichen), da keine 600/840-dp-Renderings vorliegen (Querformat ist laut `docs/entscheidungen.md` allerdings ohnehin nicht vorgesehen).