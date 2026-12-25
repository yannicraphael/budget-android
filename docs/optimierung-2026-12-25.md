# Optimierung SpendSense, 25. Dezember 2026

Auftrag von Yannic: Was macht die App im Alltag spürbar besser? Geprüft wurden Bedienung, Bewegung, Zustände, Technik und neue Funktionen. App-Code wurde nicht geändert.

Stand: `main` nach Pull Request 122 (Datenbank-Version 20).

**Grundlage:** Code, `CLAUDE.md`, `docs/`, Backlog-Dokument, 62 Bilder der echten App aus dem Testbau (S25-Breite 384 dp, hell, dunkel, 130 % Schrift, Querformat, erfundene Zahlen) und eine Zeitmessung im Testbau mit knapp 180 Buchungen. Nicht fotografiert wurden Ersteinrichtung, Filterseite sowie Suche im Dunkelmodus, diese habe ich nur im Code gelesen. **Nicht geprüft:** das Handy selbst, der Internet-Kurs und Bitpanda.

**Kennzeichnung:** **[M]** = Mangel, im Code oder Bild nachgewiesen. **[E]** = fachliche Einschätzung. **[G]** = Geschmack.

**Annahmen:**
- Es gibt noch keine Datei `docs/entscheidungen.md`. Als Ausschlüsse gelten «Nicht gewünscht» in `CLAUDE.md`, «Von dir gestrichen» und «Zurückgestellt» im Backlog-Dokument sowie dein Entscheid vom 25. Dezember («alles sparen»).
- Häufigkeiten der Aufgaben sind geschätzt. Die App zählt nicht mit, was du benutzt.
- Zwei Lücken bei geteilten Fixkosten (Anteil beim Erfassen über «+» und ältere Buchungen ohne Anteil) werden bereits in einem anderen Auftrag behoben und fehlen darum hier.

---

## 1. Gesamturteil und Top 5

Die App ist für ihren Zweck vollständig, und Aufbau, Dunkelmodus und Rechenwege sind auf hohem Stand. Grosse Lücken gibt es nicht, darum enthält dieser Bericht kein einziges «Muss» bei den neuen Funktionen. Der grösste Gewinn liegt beim täglichen Erfassen: Die Kategorie-Kacheln zeigen wegen eines Fehlers oft die falschen Kategorien zuerst, und die App nutzt nicht, dass sie «Migros» längst kennt. Meine letzten Prüfungen haben das übersehen, weil sie Aussehen und Rechnungen geprüft haben, nicht die Reihenfolge der Kacheln. Weitere grosse Umbauten empfehle ich nicht.

| Rang | Nr. | Was | Nutzen | Aufwand |
|---|---|---|---|---|
| 1 | 1 | Kategorie-Kacheln: vorerfasste Zahlungen verdrängen die wirklich zuletzt benutzten | gross | klein |
| 2 | 2 | Kategorie wählt sich selbst, wenn die Bezeichnung bekannt ist | gross | klein |
| 3 | 10 | Alle fälligen Fixkosten mit einem Tipp buchen | mittel | klein |
| 4 | 3 | «Rückgängig» länger stehen lassen | mittel | klein |
| 5 | 4 | Übersicht meldet, wenn die automatische Sicherung scheitert | mittel | klein |

---

## Bestand: Was die App kann

| Bereich | Funktionen |
|---|---|
| Übersicht | Frei bis zum Lohn mit Rechnung, Warnzeile, Fällig, Monats- und Jahresrückblick, Konten, Rückzahlungen, letzte Bewegungen, Beträge verbergen |
| Buchungen | Kontoauszug nach Tagen, Vorerfasstes, Suche und Filter über alle Monate, Wischen zum Löschen und Kopieren |
| Erfassen | Ausgabe, Einnahme, Bitcoin, Übertrag, Rechnen im Betrag, Favoriten, Vorschläge für Bezeichnungen, Kosten teilen, aus Sparziel bezahlen, Fremdwährung, «Und nächste» |
| Monat | Gespart von Lohn zu Lohn, Monats- und Jahresbudgets, Fixkosten-Abhakliste, Anlässe, Auswertung |
| Vermögen | Verlauf, Sparkonto, Sparziele, Bitcoin mit Gewinn, Mein Plan, Jahresübersicht, Sparprojektion mit Szenarien und Vermögensziel |
| Rundherum | App-Sperre, Mitteilungen, Verknüpfungen auf dem App-Symbol, Sicherung (von Hand, automatisch, mit Passwort), Hell und Dunkel, drei Sprachen, Ersteinrichtung |

## Die häufigsten Abläufe

Gezählt ab der entsperrten App, ohne das Tippen von Zahlen und Buchstaben. Aus dem Code abgeleitet, auf dem Handy nicht nachgestellt.

| Ablauf | Taps heute | Reibung | Nach Umsetzung |
|---|---|---|---|
| Ausgabe erfassen, Bezeichnung ganz getippt | 6: «+», Weiter, Fertig, Kachel, Speichern, dazu oft «Alle» | Kategorie steht nicht vorne (Nr. 1) und muss trotz bekanntem Laden gewählt werden (Nr. 2) | 3 bis 4 |
| Ausgabe über Vorschlag (ab 3 Verwendungen) | 4: «+», Weiter, Vorschlag, Speichern | gut | 4 |
| Ausgabe über Favorit | 3: «+», Favorit, Speichern | gut, gilt nur bei festem Betrag | 3 |
| Darf ich das ausgeben? | 0 | gut, steht zuoberst | 0 |
| 5 fällige Zahlungen nach dem Lohntag buchen | 6: «Alle 5 anzeigen», 5 × «Buchen» | gleiche Handlung mehrmals (Nr. 10) | 1 |
| Bitcoin-Kauf am Kauftag | 2: «Erfassen», Speichern (Betrag steht schon) | Menge muss man abtippen, bleibt so | 2 |
| Buchung korrigieren | 3: Buchungen, Zeile, Speichern | gut | 3 |

**Fehlerquellen:** falsche Kategorie, weil die passende nicht sichtbar ist. Versehentliches Wischen, dessen «Rückgängig» rasch verschwindet (Nr. 3).

---

## 2. Stand früherer Befunde

| Quelle | Befund | Stand |
|---|---|---|
| Audit 1 | Vier Bereiche, «+» überall, Frei bis zum Lohn als Hauptzahl, Dunkelmodus, bündige Ziffern | erledigt |
| Audit 1 | Berührungsflächen mindestens 48 dp | teilweise: einzelne Zeilen sind 32 bis 42 dp hoch, siehe Abschnitt 5 |
| Audit 1 | Wartezeit von 1.9 s vor dem Fingerabdruck kürzen | bewusst so gelassen (dein Entscheid) |
| Audit 1 | Feste Farben im Code (rund 150 Stellen) | teilweise: noch 57 direkte Verweise auf `Navy`, `Gold`, `Color.White` in `ui/` |
| Audit 2 | Eingabefenster von unten, Fixkost als eigene Seite, Kopf in allen Bereichen | erledigt |
| Audit 3 | Vibration, Zurück-Geste, Wischen, Rechnen im Betrag, Mitteilungen, App-Verknüpfungen | erledigt |
| Audit 4 | Kurze Texte, Gold nur für «+», Gespartes und Bitcoin, ganze Franken bei Schätzungen | erledigt |
| Audit 4 | Andere Symbole statt Lucide (B54) | offen, wartet auf deinen Eindruck |
| Audit 4 | Abstands-Raster `Space` verwenden | offen: im Code nirgends benutzt. Von aussen unsichtbar, kein eigener Schritt wert |
| Audit 5 | Jahresübersicht ohne falsches Minus, Monat gekürzt, Auswertung | erledigt. Mit deinen echten Zahlen noch nicht bestätigt |
| Audit 5 | Vorlesefunktion | nicht gewünscht |
| Audit 6 | Laufender Monat beim Wechsel, Datum zuerst, Beträge überall verborgen | erledigt |
| Backlog | F30 Kurs mit Bitpanda-Schlüssel (alte Schnittstelle endet am 31.1.2027) | erledigt |
| Backlog | F22 Abnahme auf dem Handy | offen |
| Backlog | B60 weitere Anlagen | offen, auf dein Zeichen vor dem ersten Kauf |
| Backlog | B61 Kartenaufschlag, B62 Symbol-Vorschlag auf Englisch und Spanisch | offen, wenig dringend |
| Backlog | B40, B41, B42, B51, B55 bis B59 | zurückgestellt, hier nicht neu vorgeschlagen |

---

## 3. Optimierungen

Dateien liegen unter `app/src/main/java/ch/privat/budget/`.

| Nr. | Ort | Problem | Lösung | Nutzen | Aufwand |
|---|---|---|---|---|---|
| 1 | `ui/screens/EditBookingScreen.kt`, `recentIds` (Zeile 304) | **[M]** «Zuletzt benutzt» sortiert nach Buchungsdatum und schliesst die Zukunft ein. Wer Steuern bis September vorerfasst, sieht sie dauerhaft zuvorderst. Im Testbild stehen Steuern, Ferien und Versicherungen vor Lebensmittel | Nur Buchungen bis heute zählen. Test dazu | gross | klein |
| 2 | `util/NoteSuggest.kt`, `EditBookingScreen.kt` | **[M]** Vorschläge kommen erst ab 3 Verwendungen und verschwinden, sobald das Wort ganz dasteht (`k != t`). Wer «Migros» ausschreibt, muss die Kategorie immer selbst wählen | Ist noch keine Kategorie gewählt, wählt die App jene der letzten Buchung mit gleicher Bezeichnung. Eigene Wahl geht immer vor. Deine Regel «Vorschläge erst ab 3» bleibt | gross | klein |
| 3 | `ui/BudgetApp.kt`, Zeilen 93–97 und 146 | **[M]** Jede Meldung läuft mit der kurzen Anzeigedauer und verschwindet zusätzlich, sobald man eine Unterseite öffnet. Nach falschem Wischen ist die Buchung danach weg. **[E]** Die kurze Dauer liegt bei etwa 4 Sekunden, das ist knapp | Meldungen mit «Rückgängig» auf die lange Dauer stellen, etwa 10 Sekunden. Auf der Erfassen-Seite weiterhin ausblenden, sonst verdeckt sie «Speichern» | mittel | klein |
| 4 | `ui/BudgetViewModel.kt`, `autoBackupIfDue` (1178), `OverviewScreen.kt` (230) | **[M]** Scheitert die automatische Sicherung, steht das nur in den Einstellungen. Die Übersicht prüft nur die Kopie von Hand. Man kann wochenlang ohne neue Sicherung sein | Band auf der Übersicht: «Automatische Sicherung fehlgeschlagen», Knopf «Ordner wählen». Dazu zuerst die neue Datei schreiben, erst dann die alte vom gleichen Tag löschen (heute umgekehrt) | mittel | klein |
| 5 | `util/MonthReview.kt`, `compute`; `MonthBookings.kt`, `completedAverage` | **[M]** Rückblick, Auswertung und «Ø pro Monat» vergleichen auch mit dem ersten, angebrochenen Lohnmonat. Beginnt man mitten im Monat, sieht der nächste fälschlich teurer aus. **Annahme:** Du hast frühere Ausgaben nicht nachgetragen | Den ersten Lohnmonat nur vergleichen, wenn er von Anfang an Buchungen hat | mittel | klein |
| 6 | `AndroidManifest.xml`; Testbilder Querformat | **[M]** Im Querformat bleibt beim Erfassen unter dem Betrag nur ein schmaler Streifen, der Kopf füllt die Bereiche fast ganz. Beim Drehen verliert das Formular ausserdem den Bezug zum fälligen Posten (`fromDue` ist nicht gesichert) | Hochformat fest einstellen. Ein eigenes Querformat lohnt sich für eine Person mit einem Handy nicht. Android beachtet das auf [normalen Handys weiterhin](https://developer.android.com/develop/adaptive-apps/guides/app-orientation-aspect-ratio-resizability) | klein | klein |
| 7 | `ui/theme/Theme.kt`; Testbild «Als Favorit gespeichert» | **[M]** Die Farbe der Meldungen ist nicht gesetzt. Sie erscheinen im braun-violetten Grau von Google statt in Nachtblau | `inverseSurface`, `inverseOnSurface` und `inversePrimary` passend setzen, hell und dunkel | klein | klein |
| 8 | `notify/ReminderWorker.kt`, `Reminders.forToday` | **[E]** Gemeldet werden nur Posten von heute. Verschiebt Android den täglichen Lauf aus Akku-Gründen über Mitternacht, fällt die Mitteilung ganz aus | Posten seit dem letzten Lauf melden statt nur jene von heute | mittel | klein |
| 9 | `app/src/test` | **[M]** Rund 240 Tests decken die Rechnungen gut ab. Ohne eigenen Test sind der Mitteilungs-Lauf, die Ordner-Sicherung samt Aufräumen alter Dateien und die Reihenfolge der Kursquellen | Je ein gezielter Test, zusammen mit Nr. 4 und 8 | mittel | mittel |

**Bewegung und Haptik:** Übergänge, Vibration, Zurück-Geste und Zahlenwechsel sind einheitlich und ruhig (`Motion`, `rememberFeedback`). Ausser Nr. 3 kein Handlungsbedarf.

**Dunkelmodus und grosse Schrift:** In den Bildern keine abgeschnittenen Beträge und keine unlesbaren Farben. Bei 130 % Schrift gibt es einzelne zweizeilige Beschriftungen, die gut lesbar bleiben.

**Tempo:** Im Testbau brauchte die Rechnung nach dem Speichern bei knapp 180 Buchungen nur wenige Millisekunden pro Buchung (grobe Stichproben auf dem Bau-Rechner, nicht auf dem Handy). Alle Rechnungen laufen auf dem Haupt-Thread, also dort, wo auch gezeichnet wird. Ob das nach mehreren Jahren noch flüssig ist, konnte ich nicht messen: Der geplante Versuch mit rund vier Jahren Buchungen hat die Testdaten nicht übernommen. Heute besteht kein Handlungsbedarf.

**Akku:** Kein Internet und keine Ortung im Hintergrund, höchstens ein kurzer Lauf pro Tag für Mitteilungen. Kein Handlungsbedarf.

---

## 4. Neue Funktionen

| Nr. | Funktion | Alltagssituation | Vorbild | Aufwand | Datenmodell, Berechtigung, Dependency | Urteil |
|---|---|---|---|---|---|---|
| 10 | **«Alle buchen» unter Fällig:** Bei mindestens zwei Fixkosten mit festem Betrag ein Knopf «3 Fixkosten buchen, CHF …», ein gemeinsames «Rückgängig». Lohn und Bitcoin bleiben einzeln | Nach dem Lohntag sind mehrere Daueraufträge gleichzeitig fällig | [YNAB: mehrere Buchungen auswählen und zusammen bestätigen](https://www.ynab.com/whats-new/a-simpler-way-to-approve-and-edit-transactions) | klein | nein | **Lohnt sich** |
| 11 | **Auswertung nach Bezeichnung:** Umschalter «Kategorie / Bezeichnung», z. B. «Migros, 12 Mal, CHF …» | «Wie viel lasse ich pro Monat in der Migros oder in der Kantine?» Heute geht das nur einzeln über die Suche. Möglich, weil die Bezeichnung jetzt Pflicht ist | [Monarch: Berichte nach Kategorie oder Händler](https://help.monarch.com/hc/en-us/articles/21846787088916-Using-Reports) | klein | nein | **Lohnt sich** |
| 12 | **Erinnerung bei Lücken:** freiwillig, nur wenn seit 3 Tagen nichts erfasst ist | Nach einem vollen Wochenende gehen Ausgaben vergessen, «Frei bis zum Lohn» ist dann zu hoch | [Money Manager: tägliche Erinnerung ans Erfassen](https://play.google.com/store/apps/details?id=expense.tracker) | klein | nein, nutzt die bestehenden Mitteilungen | **Später**: erst, wenn dir wirklich etwas durchrutscht |
| 13 | **Zeitraum in der Auswertung:** Lohnmonat oder ganzes Jahr | «Was haben Restaurants dieses Jahr gekostet?» über alle Kategorien. Pro Kategorie gibt es die letzten 12 Monate schon | [Monarch: Zeitraum wählbar bis zum Jahr](https://help.monarch.com/hc/en-us/articles/21846787088916-Using-Reports) | klein | nein | **Später**: aussagekräftig ab etwa Frühling 2027 |
| 14 | **Fehlerbericht auf dem Handy:** Nach einem Absturz fragt die App, ob du den technischen Bericht teilen willst | Heute kannst du einen Absturz nur beschreiben, die Ursache muss ich raten | [Android speichert die Gründe eines App-Endes selbst](https://developer.android.com/reference/kotlin/android/app/ApplicationExitInfo) | klein | nein. **Verlässt das Handy nur, wenn du selbst auf «Teilen» tippst**, ohne Beträge und Bezeichnungen | **Später**: nützlich, sobald wieder ein Absturz vorkommt |

**Vergleich mit anderen Apps**

- **YNAB** merkt sich pro Händler die Kategorie. Seit August 2026 wechselt sie erst, wenn [zwei der letzten drei Buchungen](https://www.ynab.com/whats-new/categorization-that-matches-your-habits) übereinstimmen. Das stützt Nr. 2.
- **Actual Budget** legt nach mehrmaligem Zuordnen [selbst eine Regel](https://actualbudget.org/docs/budgeting/rules/) pro Händler an. Stützt ebenfalls Nr. 2.
- **Cashew** ordnet Buchungen mit gleichem Titel [automatisch einer Kategorie](https://github.com/Droyder7/Cashew) zu. Gelesen in einer Kopie des Projekts.
- **Monarch** wertet nach Händler und Zeitraum aus (Nr. 11 und 13). Braucht ein Konto und eine Bankverbindung, das passt nicht zu SpendSense.
- **UBS**, dein Vorbild, bietet mit [key4 insights](https://www.ubs.com/ch/de/services/digital-banking/mobile-banking/key4-insights.html) eine Vorschau auf den Kontostand und einen Vergleich der Monatsausgaben. Beides hat SpendSense schon.

**Android-Möglichkeiten:** App-Verknüpfungen und Mitteilungen sind da. Widget und Schnelleinstellungs-Kachel hast du abgelehnt. Eine Mitteilung, die direkt den Posten öffnet (B56), ist zurückgestellt. Weitere sinnvolle Möglichkeiten sehe ich nicht.

---

## 5. Geprüft und verworfen

| Idee | Grund |
|---|---|
| Rechnungen in den Hintergrund verlegen | Der Code rechnet alles auf dem Haupt-Thread. Die Messung (Abschnitt 3, Tempo) zeigt bei heutiger Datenmenge kein spürbares Problem. Wieder prüfen, wenn sich das Speichern träge anfühlt |
| Berührungsflächen auf 48 dp vergrössern | Warnzeile, Umschalter und Wochentage sind 32 bis 42 dp hoch, eigener Standard und [Android-Empfehlung](https://support.google.com/accessibility/android/answer/7101858) nennen 48 dp. Compose vergrössert die Tippfläche aber meist unsichtbar. Nur ändern, wenn du oft daneben tippst |
| Eigenes Layout fürs Querformat | Aufwand mittel bis gross, kaum Nutzen. Hochformat festlegen genügt (Nr. 6) |
| «Buchen» direkt in der Mitteilung | Würde mit App-Sperre Zahlungen ohne Blick in die App buchen |
| Standardkategorien fest pro Laden verwalten | Eine Verwaltungsseite mehr. Nr. 2 löst es ohne Einstellung |
| «+» kleiner oder an anderer Stelle | **[G]** Er verdeckt im Stillstand Beträge am rechten Rand, verschwindet aber beim Scrollen |
| KI-Auswertung oder Chat | Deine Buchungen müssten an einen Dienst im Internet gehen |
| Bankverbindung, gemeinsame Nutzung mit Abgleich | Braucht einen Server oder Zugangsdaten. Widerspricht «Daten nur auf dem Handy» |
| Durchschnitte, Teuerung, Hochrechnungen | Von dir abgelehnt |
| Widget, Kachel, Belegfoto, QR-Rechnung, Zuletzt gelöscht, Kündigungsfrist, Preisverlauf der Fixkosten | Von dir abgelehnt, nicht neu geprüft |

---

## 6. Vereinfachungen

| Nr. | Was | Warum | Aufwand |
|---|---|---|---|
| 15 | «Buchungen ansehen ›» im Kopf von Monat weglassen (`SavingsScreen.kt`, 237) | **[E]** Einnahmen, Ausgaben und Bitcoin direkt darüber öffnen dieselben Buchungen. Der Kopf belegt im Testbild rund die Hälfte des Bildschirms, die Budgets rücken etwa 60 dp nach oben | klein |
| 16 | «Ausgaben ohne Budget» mit der Rangliste zusammenlegen (`AnalysisScreen.kt`) | **[M]** Dieselben Kategorien stehen zweimal untereinander, oft mit gleichem Betrag. Der Vermerk «ohne Budget» in der Rangliste genügt | klein |
| 17 | «Kontostand abgleichen» aus «Startwerte» herausnehmen und unter «Planung» stellen, die zwei einmaligen Startwerte hinter eine Zeile legen (`SettingsScreen.kt`) | **[E]** Abgleichen ist eine wiederkehrende Aufgabe und liegt zwischen Angaben, die man einmal macht | klein |
| 18 | Web-Vorschau nicht mehr nachführen (`preview/index.html`, 244 KB) | **[E]** Sie weicht von der App ab und kostet bei jeder Änderung Zeit. Du testest inzwischen auf dem Handy. Neue Entwürfe zeige ich dir weiterhin als Bild | klein |
| 19 | Entscheide aus `CLAUDE.md` (69 KB) in `docs/entscheidungen.md` verschieben, in `CLAUDE.md` nur die gültigen Regeln lassen | **[E]** Vieles ist überholt und widerspricht sich, etwa «Schnellaktionen» und «4 Bereiche». Das erhöht das Risiko, dass ich etwas Altes umsetze | mittel |

---

## 7. Fahrplan

Jeder Schritt ist ein eigener Pull Request. Kein Schritt braucht eine Datenbank-Umstellung.

| Schritt | Inhalt | Nummern |
|---|---|---|
| 1 | Schneller erfassen: richtige Kacheln, Kategorie von selbst | 1, 2 |
| 2 | Kleine Mängel: Rückgängig, Farbe der Meldungen, Hochformat | 3, 6, 7 |
| 3 | Sicherung und Mitteilungen verlässlicher, mit Tests | 4, 8, 9 |
| 4 | Alle Fixkosten auf einmal buchen | 10 |
| 5 | Auswertung: nach Bezeichnung, ohne Doppelliste, fairer Vergleich | 5, 11, 16 |
| 6 | Aufräumen: Monat-Kopf, Einstellungen | 15, 17 |
| 7 | Dokumente: Entscheide auslagern, Web-Vorschau beenden | 18, 19 |

Nummern 12, 13 und 14 kommen ins Backlog, ohne Termin.

---

## Testliste für dein Handy

1. Neue Ausgabe öffnen: Welche sechs Kategorien stehen zuerst? Sind es Steuern oder andere vorerfasste Zahlungen, bestätigt das Nr. 1.
2. Eine Buchung nach links wischen und auf «Rückgängig» warten: Reicht dir die Zeit?
3. Beim Erfassen die Bezeichnung tippen: Siehst du die Kategorie-Kacheln, ohne die Tastatur zu schliessen?
4. Handy drehen, während eine Ausgabe offen ist: Stört dich etwas, oder nutzt du das nie?
5. Kommt die Mitteilung am nächsten Bitcoin-Freitag zur eingestellten Zeit, auch wenn das Handy lange liegt?
6. Einstellungen, «Automatisch sichern»: Welches Datum steht dort? Es sollte höchstens eine gute Woche alt sein.
7. Jahresübersicht 2027 mit deinen echten Zahlen: Stimmen die Monate ungefähr?
8. Fühlen sich Öffnen und Speichern flüssig an, auch direkt nach dem Entsperren?
