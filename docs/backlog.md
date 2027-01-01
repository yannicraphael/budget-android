# Backlog

Gewählte und offene Punkte aus dem Optimierungsbericht vom 25. Dezember 2026 (gelöscht, liegt im Git-Verlauf, Commit `04ec297`). Stand: 31. Dezember 2026. Ältere Ideen stehen im Claude Doc «SpendSense Backlog». Abgelehntes steht in `docs/entscheidungen.md`.

## Design-Audit 2027-q1 (31. Dezember 2026)

Alle Funde: `docs/audit-master.md` (am 1.1.2027 gelöscht, letzter Stand im Git-Verlauf, Commit `a393250`). Yannic hat alles gemäss Empfehlung freigegeben. Je Paket ein Pull Request.

| Paket | Inhalt | Stand |
|---|---|---|
| 3 | Erfassen, Eingabefenster, Rückmeldungen | umgesetzt |
| 1 und 2 | Grosse Schrift | entfällt (Yannic 31.12.2026). Offen bleibt nur, was auch bei normaler Schrift auftritt |
| 4 | Antippen und Farben, dazu UM-007, 013, 014, 047, 069 (normale Schrift) und 051, 052, 076, 077, 082, 103-108, 117, 118 | umgesetzt |
| P3 | Bestätigter Feinschliff und Aufteilen beim Bearbeiten (UM-085) | umgesetzt. Offen: UM-062, 073, 074 (am Handy prüfen), UM-136 (Bindestrich, siehe unten) |

UM-136: Der breite Bindestrich kommt von den gleich breiten Ziffern (`tnum`). Er bleibt, bis Yannic es anders will: die Ziffern sollen untereinander stehen.

### Offene Gerätetests aus dem Design-Audit 2027-q1

Übertragen am 1. Januar 2027. UM-27Q1-033 (grosse Schrift) entfällt gemäss Entscheid vom 31.12.2026.

| ID | Prio | So testen | Erwartet |
|---|---|---|---|
| UM-27Q1-074 | P2 | Helle Darstellung. Ein Eingabefenster öffnen, z. B. «Kontostand abgleichen», und oben auf die Uhr schauen. | Uhr und Symbole bleiben lesbar. |
| UM-27Q1-062 | P3 | Ersteinrichtung, Fixkost, Passwort und Filter: in ein Feld tippen und die Taste unten rechts der Tastatur ansehen. | «Weiter» bis zum vorletzten Feld, «Fertig» beim letzten. |
| UM-27Q1-073 | P3 | Animationen im Handy ausschalten. App mit App-Sperre öffnen, dann den Bitcoin-Kurs aktualisieren. | Fingerabdruck kommt ohne spürbare Pause, beim Laden ist etwas zu sehen. |
| UM-27Q1-153 | P3 | Kategorie «Krankenkasse & Gesundheit» mit Budget öffnen. | Titel steht ganz neben «Budget ändern», ohne «…». |

## Gewählt von Yannic

| Nr. | Was | Vorgabe von Yannic | Aufwand |
|---|---|---|---|
| 1 | Kategorie-Kacheln: nur Buchungen bis heute zählen als «zuletzt benutzt» | «Alltag zuerst» wie im Entwurf | klein |
| 2 | Kategorie wählt sich selbst, wenn die Bezeichnung bekannt ist | mit dem Entwurf zu Nr. 1 gutgeheissen | klein |
| 4 | Übersicht meldet eine gescheiterte automatische Sicherung, neue Datei zuerst schreiben, dann alte löschen | wie im Entwurf | klein |
| 5 | Monatsvergleich, Rückblick und Durchschnitt nur mit ganzen Lohnmonaten | wie empfohlen | klein |
| 7 | Meldungen in Nachtblau, hell und dunkel | «unbedingt», Dauer bleibt bei etwa 4 Sekunden | klein |
| 9 | Tests für Mitteilungs-Lauf, Ordner-Sicherung und Reihenfolge der Kursquellen | wie empfohlen | mittel |
| 10 | Alle fälligen Fixkosten auf einmal buchen, gemeinsames «Rückgängig» | **Knopf unterhalb der Liste**, ruhiger als im ersten Entwurf und klar getrennt von der untersten Fixkost | klein |
| 11 | Auswertung nach Bezeichnung | genau wie im Entwurf | klein |
| 13 | Auswertung übers ganze Jahr, Umschalter Monat / Jahr | gewählt, obwohl als «Später» eingestuft | klein |
| 15 | «Buchungen ansehen» im Kopf von Monat entfernen | wie im Entwurf | klein |
| 16 | «Ausgaben ohne Budget» als Vermerk in der Rangliste | genau wie im Entwurf | klein |
| 17 | «Kontostand abgleichen» unter Planung, einmalige Startwerte hinter eine Zeile | wie im Entwurf | klein |
| 18 | Web-Vorschau beenden (`preview/`, Regeln in `CLAUDE.md`) | «brauche ich wirklich nicht» | klein |
| 19 | Entscheide aus `CLAUDE.md` nach `docs/entscheidungen.md` verschieben, in `CLAUDE.md` nur gültige Regeln | «unbedingt» | mittel |
| 20 | Bezeichnung in zwei Felder teilen: «Bezeichnung» (Pflicht) und «Details» (freiwillig) | wie im Entwurf | mittel |
| 21 | Einkauf auf eine zweite Kategorie aufteilen, ergibt zwei Buchungen | wie im Entwurf | mittel |
| 22 | Symbole auch auf der Seite Kategorien und Budgets | wie im Entwurf | klein |
| 23 | Zweitknöpfe überall gleich: hellblau statt teils mit Rand | wie im Entwurf | klein |
| 24 | Umschalter in den Einstellungen wie auf den anderen Seiten (`FormSegments`) | wie im Entwurf | klein |
| 25 | Ränder und Abstände angleichen, Textpfeile «›» durch das Pfeil-Symbol ersetzen | wie im Entwurf | mittel |

**Zu Nr. 20:** Gespeichert wird weiterhin ein Text in `note` («Bezeichnung - Details»), getrennt am ersten « - ». Keine Datenbank-Änderung, Sicherung und Suche bleiben gleich, bestehende Buchungen in dieser Form funktionieren sofort. Vorschläge, Kategorie-Vorwahl (Nr. 2) und Auswertung (Nr. 11) rechnen mit dem Geschäft. Heute vergleicht `NoteSuggest` den ganzen Text, darum gilt «Migros - Brot» als etwas anderes als «Migros - Kuchen». Beim Umsetzen prüfen: Abgleich der Fixkosten über den Namen, Anlässe, Rückzahlungen, Favoriten, Bezeichnungen, die selbst « - » enthalten.

**Zu Nr. 21:** Zwei Buchungen mit gleichem Geschäft und Datum, keine zweite Kategorie an derselben Buchung (sonst zählt der Betrag doppelt). Keine Datenbank-Änderung. Vorerst nicht kombinierbar mit Kosten teilen, Sparziel und Fremdwährung.

**Zu Nr. 25:** Aktionen neben Titeln («Bearbeiten», «Neues Ziel») stehen zu weit rechts und nicht auf der Höhe des Titels. Karten haben innen teils 16, teils 20 dp Rand. Im aufgeklappten Monat der Jahresübersicht sind die Zeilenabstände ungleich.

**Umgesetzt am 31. Dezember 2026 ausserhalb der Liste:** Bitpanda als eigenes Konto mit Ein- und Auszahlungen, «… weggelegt, Sparziel …» unter Lohnmonat (siehe `docs/entscheidungen.md`).

## Vorerst nicht

| Nr. | Was | Wieder ansehen |
|---|---|---|
| 12 | Erinnerung, wenn 3 Tage nichts erfasst ist | falls Ausgaben vergessen gehen |
| 14 | Fehlerbericht nach einem Absturz | falls wieder ein Absturz vorkommt |

## Reihenfolge und Stand

1. Kleine Mängel und Design: 1, 4, 5, 7, 9, 15, 17, 22 bis 25 (**umgesetzt**)
2. Erfassen: 2, 20, 21 (**umgesetzt**)
3. Fixkosten zusammen buchen: 10 (**umgesetzt**, ohne die drei Punkte; «Überspringen» steht beim Erfassen)
4. Auswertung: 11, 13, 16 (**umgesetzt**)
5. Dokumente: 18, 19 (**umgesetzt**)
6. Nachtrag vom 26. Dezember 2026: Strich auf den Budgetbalken mit «Heute» beschriftet, Zeile «Über Plan» entfernt (**umgesetzt**)

## Abschliessendes Audit (27. Dezember 2026)

Alle 25 Punkte sind von Yannic freigegeben, je Paket ein Pull Request. Nummern wie im Claude Doc https://claude.ai/artifact/J4yjC9UuMUR8vSWvDVdA6a.

1. Rechnungen: 1 bis 11 (**umgesetzt**)
2. Beträge ab einem Monat: 12 Budgets und 13. Monatslohn «ab Monat», 13 «Fixkost beenden» (**umgesetzt**)
3. Darstellung: 14 bis 25 (**umgesetzt**)

## Rückmeldungen vom Handy

1. Suche und Filter unter Buchungen schliessen beim Wechsel des Bereichs (28. Dezember 2026, **umgesetzt**)
2. «Zahlung an» und «Wofür» statt «Bezeichnung» und «Details» bei Ausgaben und Fixkosten, eines der Felder genügt, «Zahlung von» bei Einnahmen (28. Dezember 2026, **umgesetzt**)
3. Fixkosten in «Mein Plan»: «Wofür» und Datum je auf einer Zeile, der ganze Betrag klein unter dem eigenen Anteil (28. Dezember 2026, **umgesetzt**)
4. «Wofür» auch bei Einnahmen, bei Rückzahlungen aus der angekreuzten Ausgabe ausgefüllt, in der Liste «Anteil» statt der Kategorie (28. Dezember 2026, **umgesetzt**)
5. Rechnung zu «Gespart»: Karte «Lohnkonto» vom Stand vor dem Lohn bis zum nächsten Lohn samt Rückzahlungen, Bitcoin, Sparkonto und Lohnkonto öffnen ihre Seite (28. Dezember 2026, **umgesetzt**)
6. Der Bereich «Monat» heisst «Lohnmonat», unten und als Seitentitel (28. Dezember 2026, **umgesetzt**)
7. «Kategorien und Budgets» auch unter Vermögen → Planen, direkt unter «Mein Plan» (28. Dezember 2026, **umgesetzt**)
8. Aus dem externen Audit: Prozente ergeben 100, Buchungszeile ohne abgeschnittene Kategorie, «kein Budget» nur ohne Fixkosten, «Fixkosten im Lohnmonat», Rechnen im Betragsfeld entfernt, Konten mit Symbolen, auf der Übersicht als Raster 2×2 (28. Dezember 2026, **umgesetzt**)

## Funktions-Audit 2027-q1 (30. Dezember 2026)

Alle Funde mit Beispielen: `docs/func-audit-master.md` (am 31.12.2026 gelöscht, letzter Stand im Git-Verlauf, Commit `4ace55c`). Je Paket ein Pull Request, Start auf Auftrag von Yannic.

| Paket | Inhalt | Stand |
|---|---|---|
| 1 | App-Sperre, «Frei bis zum Lohn», Sparkonto, Bitcoin-Sparplan, Bitcoin-Verkauf, Verlust von Eingaben und Ständen (FM-27Q1-001, 002, 003, 013, 014, 015, 018, 022, 026, 027, 030, 039, 040, 072, 073, 084, 098, 099, 100, 101, 105, 106, 165, 170) | umgesetzt |
| 2 | «Beträge verbergen», Listen und Summen, Wege und Rückmeldungen (FM-27Q1-004 bis 012, 017, 023, 033 bis 038, 042, 066, 067, 068, 085, 086, 089, 120, 121, 142, 143, 167, 173, 186) | umgesetzt |
| 3 | Eingaben behalten, Sicherung, Lohntag am Monatsanfang, Lohn-Kategorie, ungültige Beträge, übrige Rechnungen (FM-27Q1-020, 021, 024, 029, 031, 041, 062, 063, 064, 069, 071, 075, 076, 079, 081, 082, 094, 102, 107 bis 111, 114 bis 119, 122, 193, 195) | umgesetzt |
| 4 | Texte (FM-27Q1-043, 044, 045, 051, 052, 123, 124, 132, 134) | umgesetzt |
| 5 | Zahlen, Zuordnung und Reihenfolge (FM-27Q1-087, 103, 104, 169, 171, 172, 174, 175, 176, 181, 182, 184, 185, 187, 188, 198, 199, 202) | umgesetzt |
| 6 | Eingaben behalten und «Rückgängig» (FM-27Q1-070, 074, 077, 080, 083, 090, 137, 138, 139, 140, 144, 163, 164, 189, 190, 191, 192, 194) | umgesetzt |
| 7 | Sicherung, Mitteilungen, Suche, Kurse (FM-27Q1-032, 091, 092, 093, 095, 096, 097, 112, 113, 146, 158, 159, 166, 183, 200, 203, 205, 206, 211) | umgesetzt |
| 8 | Deutsche Texte (FM-27Q1-049, 050, 125 bis 131, 133, 135, 136, 148, 150 bis 153, 155, 156, 157, 196, 201, 207 bis 210) | umgesetzt |
| 9 | Englisch und Spanisch (FM-27Q1-053 bis 058, 154, 212 bis 217) | umgesetzt |
| 10 | Nur im Code, in der App nicht sichtbar (FM-27Q1-168, 177 bis 180): doppelte Rechnungen zusammenfassen, tote Aktionen auf der Übersicht entfernen. Yannic 31.12.2026: nicht als eigenes Paket, sondern jeweils mitmachen, wenn an der Stelle ohnehin gearbeitet wird | zurückgestellt |

### Offene Gerätetests aus dem Funktions-Audit 2027-q1

Übertragen am 31. Dezember 2026. Am besten mit erfundenen Einträgen, die danach gelöscht werden.

| ID | Testschritt | Erwartet |
|---|---|---|
| FM-27Q1-016 | App-Sperre ein. App öffnen und noch während der Animation mit dem «S» zum Startbildschirm wechseln. Dann zurück in die App. | Die Fingerabdruck-Abfrage oder der Knopf «Entsperren» erscheint. |
| FM-27Q1-019 | Buchung öffnen und «Heute nochmals» zweimal ganz schnell antippen. | Es entsteht genau eine Kopie. |
| FM-27Q1-025 | Neue Fixkost ausfüllen und «Speichern» zweimal ganz schnell antippen. | Die Fixkost steht einmal in Mein Plan. |
| FM-27Q1-028 | Unter «Fällig» bei einem Sparziel «Zurücklegen» zweimal ganz schnell antippen. | Es entsteht genau ein Übertrag. |
| FM-27Q1-065 | Eine Unterseite aus einer Unterseite öffnen und den Zurück-Pfeil zweimal ganz schnell antippen. | Die App bleibt bedienbar und zeigt nie eine leere Fläche. Zwei Seiten zurück wäre der Fehler. |
| FM-27Q1-088 | App ganz schliessen und neu öffnen, dabei auf den Kopf der Übersicht achten. Lohntag ist eingetragen. | «Lohntag in Mein Plan eintragen» blitzt nicht auf. |

## Folgeaudit 2027-q1 (1. Januar 2027)

Alle Funde: `docs/func-audit-master.md`. Zweitprüfung durch Gemini fehlt. Je Paket ein Pull Request, Start auf Auftrag von Yannic.

| Paket | Inhalt | Stand |
|---|---|---|
| 1 | Guthaben bei Bitpanda nie unter 0 (FM-27Q1-218 bis 221) | umgesetzt |
| 2 | Offene Einzahlung an Bitpanda überall gleich (FM-27Q1-222 bis 224, 227, 230, 231, 233, 238) | umgesetzt |
| 3 | Abgleich, Kontostände, kleine Rechenfehler (FM-27Q1-225, 226, 228, 229, 232, 234 bis 237, 241) | umgesetzt |
| 4 | Texte und Darstellung (FM-27Q1-239, 240, 242 bis 246, 248, 249) | umgesetzt |

## Aus dem alten Audit, unbestätigt (30. Dezember 2026)

Yannic hat das Audit am 30. Dezember 2026 abgebrochen, bevor die Funde gegengeprüft waren. **Nichts davon ist gewählt oder umgesetzt.** Die neuen Audits nach `docs/vorlagen/` bestätigen oder verwerfen die Funde und nennen die alte Nummer («bekannt: BL-001» oder «bekannt: F-01»).

- App-Stand der Funde: Commit `04ec297` (Pull Request 141). Zeilennummern können sich seither verschoben haben.
- Pfade ohne Anfang gelten ab `app/src/main/java/ch/privat/budget/ui/`.
- 103 Punkte (BL-Nummern) fassen 546 Einzelfunde zusammen. Die Einzelfunde stehen am Ende dieser Datei.
- «Entwurf 1 bis 3» sind Bilder in der Projektablage unter `audit-claude/`.

### P0: Sofort beheben

| ID | Wo | Heute | Neu | Aufwand | Einzelfunde | Vermerk |
|---|---|---|---|---|---|---|
| BL-001 | App-Sperre: `BudgetApp.kt`, `components/InputSheet.kt`, `screens/SettingsScreen.kt`, `screens/LockScreen.kt` | Ist beim Sperren ein Eingabefenster offen, bleibt es vor dem Sperrbildschirm sichtbar und bedienbar. Die Zurück-Geste wirkt ausserdem auf die Seite darunter. | Die Sperre liegt über allem, auch über Fenstern und Menüs, und fängt «Zurück» ab. Siehe Entwurf 1. | Mittel | F-01, F-04, F-05, F-06 | aus altem Audit, unbestätigt |
| BL-002 | App-Sperre: `BudgetApp.kt` | Baut Android die App neu auf, öffnet sie ohne Fingerabdruck. Sehr wahrscheinlich auch, wenn Android sie im Hintergrund beendet hat. | Nach jedem Neuaufbau beginnt die App gesperrt, falls die Sperre eingeschaltet ist. | Klein | F-03 | aus altem Audit, unbestätigt |
| BL-003 | Kontostand, Sparkonto, Lohn, Bitcoin, Sparziel: `screens/BalanceDialog.kt`, `screens/SavingsAccountScreen.kt`, `screens/ProjectionScreen.kt`, `screens/EditBookingScreen.kt`, `screens/Goals.kt`, `screens/BtcOpeningDialog.kt` | Trotz «Beträge verbergen» stehen Kontostand, Lohn, Bitcoin-Bestand und Zielstände in mehreren Fenstern lesbar da. | Fertige Texte zeigen überall «••••». Der Stand des Sparkontos wird nicht mehr vorausgefüllt. | Mittel | V-01, V-02, V-03, V-04, V-05, V-06, V-07, V-08, V-09, V-10, V-11, V-12, V-13 | aus altem Audit, unbestätigt |
| BL-004 | Bitcoin-Sparplan: `../util/BtcStanding.kt`, `screens/ProjectionScreen.kt`, `BudgetViewModel.kt` | Ein neuer Betrag gilt rückwirkend für alle früheren Monate. Dadurch stimmen «Lohnkonto» und «Frei bis zum Lohn» nicht mehr. | «Gilt ab» wie beim Lohn. Frühere Monate behalten ihren Betrag, der noch nicht gekaufte Rest bleibt stehen. | Mittel | N-01, N-02, N-05 | aus altem Audit, unbestätigt |

### P1: Wichtig

| ID | Wo | Heute | Neu | Aufwand | Einzelfunde | Vermerk |
|---|---|---|---|---|---|---|
| BL-005 | Lohnmonat, Fällig: `../util/PayPeriod.kt`, `BudgetViewModel.kt`, `DueList.kt`, `../util/Recurring.kt` | Fällt ein Lohntag am 1. oder 2. aufs Wochenende, ordnet die App die Tage davor dem falschen Lohnmonat zu, und «Überspringen» wirkt nicht. Andere Lohntage sind nicht betroffen. | Lohnmonat und «Fällig» stimmen auch, wenn der Lohn schon Ende des Vormonats kommt. | Mittel | N-03, N-04, N-06, N-07, N-08 | aus altem Audit, unbestätigt |
| BL-006 | Datensicherung einlesen: `BudgetViewModel.kt`, `DueList.kt`, `../data/Backup.kt` | Eine beschädigte Sicherung mit einem ungültigen Monat oder Kauftag wird angenommen, danach stürzt die App beim Öffnen ab. | Unlesbare Werte werden beim Einlesen weggelassen, und die App hält sie auch sonst aus. | Klein | S-01, S-02, D-01, D-02 | aus altem Audit, unbestätigt |
| BL-007 | Buchung bearbeiten: `screens/EditBookingScreen.kt` | «Heute nochmals» verwirft ungespeicherte Änderungen ohne Rückfrage und kopiert die alte Buchung. | Bei Änderungen fragt die App zuerst nach. | Klein | F-02 | aus altem Audit, unbestätigt |
| BL-008 | Fällig: `screens/EditBookingScreen.kt` | «Überspringen» verwirft schon Eingetipptes ohne Rückfrage. | Bei Änderungen fragt die App zuerst nach. | Klein | F-07 | aus altem Audit, unbestätigt |
| BL-009 | Fixkost, Sparziel, Sparkonto, Einstellungen: `screens/ProjectionScreen.kt`, `BudgetViewModel.kt`, `screens/EditBookingScreen.kt`, `components/Form.kt` | Zwei schnelle Tipps können doppelt speichern: zwei Fixkosten, zwei Überträge, zwei Sparkonten, zwei Kopien. | Der Speichern-Knopf reagiert nur einmal, die Prüfung sitzt an einer gemeinsamen Stelle. | Mittel | U-01, U-02, U-03, U-06, U-07, U-08, U-09, U-10 | aus altem Audit, unbestätigt |
| BL-010 | Kontostand und Sparkonto abgleichen: `BudgetViewModel.kt` | «Startsaldo anpassen» überschreibt den alten Wert ohne «Rückgängig». | Meldung mit «Rückgängig», wie beim Buchen des Unterschieds. | Klein | U-04, U-13 | aus altem Audit, unbestätigt |
| BL-011 | Fixkost erfassen: `screens/ProjectionScreen.kt` | Baut Android die Seite neu auf (z. B. Wechsel auf Dunkel), ist das halb ausgefüllte Formular still leer. | Alle Eingaben bleiben stehen, wie bei Buchungen. | Klein | U-05 | aus altem Audit, unbestätigt |
| BL-012 | Übersicht, Karte Konten: `screens/OverviewScreen.kt` | Bei grosser Schrift ist die letzte Ziffer des Betrags abgeschnitten. | Der Betrag wird kleiner statt abgeschnitten. | Klein | G-01 | aus altem Audit, unbestätigt |
| BL-013 | Übersicht, Kopf: `screens/OverviewScreen.kt` | Bei grosser Schrift schrumpft der Pfeil neben «… gespart» zu einem Punkt. | Der Text bricht um, der Pfeil behält seine Grösse. | Klein | G-02 | aus altem Audit, unbestätigt |
| BL-014 | Filter, Fixkost: `components/Form.kt`, `screens/ProjectionScreen.kt` | Umschalter schneiden bei grosser Schrift Wörter ab («Einnahm», «Karte / Lastschri»). | Die Schrift im Umschalter wird bei Platzmangel kleiner. | Klein | G-03, G-04 | aus altem Audit, unbestätigt |
| BL-015 | Fixkost, Kategorie, Lohn, Filter: `components/Form.kt`, `screens/BookingFilter.kt` | Bei grosser Schrift ist der Wert rechts abgeschnitten, man sieht nicht, ab wann ein Betrag gilt. | Bei Platzmangel steht der Wert auf einer zweiten Zeile. | Klein | G-05, G-06 | aus altem Audit, unbestätigt |
| BL-016 | Lohnmonat, Fixkosten: `screens/SavingsScreen.kt` | «Bezahlt 429.00 statt …»: Bei grosser Schrift fehlt der geplante Betrag, über den man entscheiden soll. | Die Zeile darf zweizeilig werden. | Klein | G-07 | aus altem Audit, unbestätigt |
| BL-017 | Vermögen, Kopf: `screens/SavingsScreen.kt` | Bei grosser Schrift kleben Betrag und Prozent zusammen. | Prozentspalte passt sich an und hat Abstand. | Klein | G-08 | aus altem Audit, unbestätigt |
| BL-018 | Lohnmonat, Kopf: `screens/SavingsScreen.kt` | Bei grosser Schrift wird «Bitcoin gekauft» zu «Bitcoin». | Zwei Zeilen erlaubt. | Klein | G-09 | aus altem Audit, unbestätigt |
| BL-019 | Kategorie-Kacheln: `components/Form.kt` | Bei grosser Schrift brechen Namen mitten im Wort ohne Trennstrich («Rückerstattu / ng»). | Trennstrich oder etwas kleinere Schrift. | Klein | G-10, G-17 | aus altem Audit, unbestätigt |
| BL-020 | Einkauf aufteilen: `screens/EditBookingScreen.kt` | «Zweite Kategorie» ist abgeschnitten, obwohl daneben Platz leer ist. | Der Text nutzt die ganze freie Breite. | Klein | L-01, G-12 | aus altem Audit, unbestätigt |
| BL-021 | Einstellungen: `screens/SettingsScreen.kt` | Erklärtexte stossen direkt an den Schalter. | 16 dp Abstand. | Klein | L-02, L-03 | aus altem Audit, unbestätigt |
| BL-022 | Jahresübersicht, Einzelheiten: `screens/YearScreen.kt` | Antippbare Zeilen sind 26 dp hoch, liegen dicht aufeinander und sehen aus wie reiner Text. | 48 dp hoch und mit Pfeil, der Monat zeigt seinen Klapp-Pfeil. Siehe Entwurf 3. | Mittel | T-01, T-21, T-22, A-02, A-03 | aus altem Audit, unbestätigt |
| BL-023 | Übersicht, Vermögen, Buchungen, Auswertung, Sparkonto, Budgets: `screens/CategoriesScreen.kt`, `screens/SavingsScreen.kt`, `screens/OverviewScreen.kt`, `screens/Common.kt`, `screens/Charts.kt`, `screens/BookingsScreen.kt` | Zeilen, die direkt untereinander liegen, sind zu niedrig. Man tippt leicht daneben. | Jede antippbare Zeile 48 dp hoch. | Mittel | T-02, T-03, T-04, T-05, T-06, T-07, T-08, T-09, T-10, T-17 | aus altem Audit, unbestätigt |
| BL-024 | Übersicht, Kopf: `screens/OverviewScreen.kt` | Die Warnzeile ist golden wie das Gesparte direkt darunter. | Warnungen in der hellen Minusfarbe. Gold bleibt für Gespartes. Siehe Entwurf 2. | Klein | H-01, H-02, H-03, H-04 | aus altem Audit, unbestätigt |
| BL-025 | Sparprojektion: `screens/ProjectionScreen.kt` | Auch «Du gibst … mehr aus» steht in Gold. | Minus in der hellen Minusfarbe. | Klein | H-05, H-06 | aus altem Audit, unbestätigt |
| BL-026 | Alle Seiten mit Titelaktionen: `screens/Common.kt` | «Alle», «Bearbeiten», «Neues Ziel» sehen aus wie eine zweite Überschrift. | Mit Pfeil (Variante A) oder als kleiner Knopf (Variante B). Siehe Entwurf 2. | Mittel | A-01 | aus altem Audit, unbestätigt |
| BL-027 | Bitpanda-Schlüssel: `screens/BitpandaKeyDialog.kt`, `CategoryIcons.kt` | Das Feld heisst auf Englisch «Spanner» und auf Spanisch «Llave de tuercas». | Eigener Text für das Feld. Das Symbol heisst «Schraubenschlüssel». | Klein | Q-01, Q-02 | aus altem Audit, unbestätigt |
| BL-028 | Mehrere Seiten, Spanisch: `screens/OverviewScreen.kt`, `components/Form.kt`, `screens/BookingFilter.kt`, `screens/EditBookingScreen.kt` | Falsche Formen: «faltan 1 día», «Todo» statt «Todas/Todos», «Ninguna» statt «Ninguno». | Richtige Form an jeder Stelle. | Klein | Q-03, Q-04, Q-05, Q-06, Q-07, Q-08 | aus altem Audit, unbestätigt |
| BL-029 | Mehrere Fenster: `screens/BalanceDialog.kt`, `screens/ProjectionScreen.kt`, `screens/EditBookingScreen.kt`, `screens/Goals.kt`, `screens/CategoriesScreen.kt` | Kleinere Beträge bleiben trotz «Beträge verbergen» lesbar: Unterschied zur Bank, Favoriten, Anteile, bisheriges Budget, Annahmen. | Fertige Texte zeigen «••••». | Mittel | V-14, V-16, V-17, V-18, V-20, V-21, V-22, V-23, V-24, V-27, V-28 | aus altem Audit, unbestätigt |
| BL-030 | Buchung speichern: `BudgetViewModel.kt` | Nach dem Speichern kommt oft keine Bestätigung (Einnahme, Kategorie ohne Budget). Bei «Und nächste» leeren sich nur die Felder. | Kurze Meldung «Gespeichert». | Klein | F-08, F-09, F-14 | aus altem Audit, unbestätigt |
| BL-031 | Übersicht: `screens/OverviewScreen.kt` | «Beheben», «Sichern» und der Hinweis zum Schlüssel öffnen die Einstellungen ganz oben. Man muss den Abschnitt suchen. | Die Seite springt direkt zum passenden Abschnitt. | Klein | F-11, F-12, F-13 | aus altem Audit, unbestätigt |
| BL-032 | Mehrere Seiten: `screens/SavingsScreen.kt`, `screens/BookingsScreen.kt`, `screens/OccasionScreens.kt`, `screens/AnalysisScreen.kt`, `screens/MonthBookings.kt` | Texte nennen noch die alte «Bezeichnung», obwohl die Felder «Zahlung an» und «Wofür» heissen. Der Link sagt «Geschäft». | Überall die heutigen Feldnamen. | Klein | C-11, C-31, C-32, C-33, C-34, C-35 | aus altem Audit, unbestätigt |
| BL-033 | Buchung, Fremdwährung: `screens/EditBookingScreen.kt` | Wechselt man nach «MXN 500» auf Bitcoin, wird daraus still «CHF 500». | Betrag umrechnen oder leeren. | Klein | N-09 | aus altem Audit, unbestätigt |

### P2: Verbesserungen

| ID | Wo | Heute | Neu | Aufwand | Einzelfunde | Vermerk |
|---|---|---|---|---|---|---|
| BL-034 | Bitcoin verkaufen: `../util/Btc.kt`, `screens/EditBookingScreen.kt` | Ein Verkauf vor dem ersten Kauf wird im Bestand ignoriert, zählt aber auf dem Lohnkonto. Geprüft wird nur der Bestand von heute. | Beim Speichern zählt der Bestand am gewählten Datum. | Mittel | N-15, N-16 | aus altem Audit, unbestätigt |
| BL-035 | Fremdwährung: `../util/Fx.kt`, `BudgetViewModel.kt` | Sehr alte oder weit entfernte Kurse gelten ohne Warnung, auch bei «Heute nochmals». | Alter Kurs wird als «ungefähr» gekennzeichnet. | Klein | N-10, N-11, N-12 | aus altem Audit, unbestätigt |
| BL-036 | Bitcoin-Kurs: `../util/PriceCheck.kt` | Springt der Kurs stark und antwortet nur eine Quelle, steht «offline». Der allererste Kurs wird nie geprüft. | Eigener Text «neuer Kurs nicht bestätigt», Erstkurs mit zweiter Quelle vergleichen. | Mittel | N-13, N-14 | aus altem Audit, unbestätigt |
| BL-037 | Bitcoin: `screens/OverviewScreen.kt`, `screens/BitcoinScreen.kt` | Gewinn in Prozent wird abgeschnitten statt gerundet. | Überall gleich runden. | Klein | N-17, N-18 | aus altem Audit, unbestätigt |
| BL-038 | Vermögen: `screens/SavingsScreen.kt` | Ein Konto im Minus fehlt in der Aufteilung, die Summe passt dann nicht. | Eigene Zeile ohne Prozent. | Klein | N-19 | aus altem Audit, unbestätigt |
| BL-039 | Vermögenskurve: `screens/SavingsScreen.kt`, `BudgetViewModel.kt` | Fehlende Monate rücken zusammen, «Ende November» kann ein Kurs vom 5. sein. | Lücken stehen lassen, Datum des Kurses nennen. | Mittel | N-20, N-21 | aus altem Audit, unbestätigt |
| BL-040 | Lohn, Übrige Ausgaben, Einrichtung: `screens/ProjectionScreen.kt`, `screens/SetupScreen.kt` | Minusbeträge lassen sich speichern. | Nur sinnvolle Beträge zulassen. | Klein | N-23, N-24, N-25, N-26, N-27 | aus altem Audit, unbestätigt |
| BL-041 | Bitcoin-Startbestand: `screens/SetupScreen.kt`, `screens/BtcOpeningDialog.kt` | Ohne Kaufbetrag gelten an zwei Orten zwei Regeln, und das Feld zeigt «0.00» statt leer. | Eine Regel für beide Orte. | Klein | N-28, N-29, S-15 | aus altem Audit, unbestätigt |
| BL-042 | Betragsfelder: `../util/Money.kt`, `../util/Btc.kt` | Überlange Zahlen ergeben still einen falschen Betrag. | Obergrenze mit Hinweis. | Klein | N-30, N-31 | aus altem Audit, unbestätigt |
| BL-043 | Ganze App: `BudgetViewModel.kt` | Bleibt die App über Mitternacht offen, rechnet sie bis zur nächsten Änderung mit gestern. | Um Mitternacht rechnet sie neu. | Mittel | S-03, S-04, S-05 | aus altem Audit, unbestätigt |
| BL-044 | Übersicht: `screens/OverviewScreen.kt` | Beim Öffnen kann kurz «Lohntag eintragen» aufblitzen, obwohl er eingetragen ist. | Hinweis erst, wenn fertig gerechnet ist. | Klein | S-06 | aus altem Audit, unbestätigt |
| BL-045 | Sparziel, Fixkost, Rückzahlungen, Sparkonto, Anlass: `screens/Goals.kt`, `screens/FixedDetailScreen.kt`, `screens/RepaymentsScreen.kt`, `screens/SavingsAccountScreen.kt`, `screens/OccasionScreens.kt` | Leere Seiten zeigen nichts oder nur einen Titel mit unnötigem Leerraum. | Kurzer Satz, wie auf den anderen Seiten. | Klein | S-07, S-08, C-21, C-22, C-23 | aus altem Audit, unbestätigt |
| BL-046 | Fremdwährung ohne Internet: `screens/EditBookingScreen.kt`, `../data/FxService.kt` | Man sieht nicht, ob der Kurs lädt oder die Verbindung fehlt. Ein zweiter Versuch ist nicht möglich. | «Kurs wird geladen» oder «Keine Verbindung», Antippen lädt neu. | Mittel | S-09, S-10, S-11 | aus altem Audit, unbestätigt |
| BL-047 | Filter: `screens/BookingFilter.kt` | Ungültige Beträge werden still ignoriert, «ab» grösser als «bis» ergibt 0 Treffer. | Fehler am Feld zeigen, Grenzen anpassen wie beim Datum. | Klein | S-12, S-13 | aus altem Audit, unbestätigt |
| BL-048 | Sicherung mit Passwort: `screens/BackupPassword.kt` | «Wiederherstellen» ohne Passwort macht nichts. | Knopf erst mit Eingabe aktiv. | Klein | S-14 | aus altem Audit, unbestätigt |
| BL-049 | Ersteinrichtung: `screens/SetupScreen.kt`, `BudgetApp.kt` | Wiederherstellen beendet die Einrichtung sofort. Klappt es nicht, steht man in der leeren App, und die Meldung verweist auf den falschen Ort. | Erst nach Erfolg beenden, Meldung berichtigen. | Klein | S-16, C-28 | aus altem Audit, unbestätigt |
| BL-050 | Automatische Sicherung: `BudgetViewModel.kt` | Jeder Fehler heisst «Ordner nicht mehr erreichbar», ein nicht dauerhaft freigegebener Ordner fällt erst später auf. | Ursache nennen und gleich melden. | Klein | S-17, D-14 | aus altem Audit, unbestätigt |
| BL-051 | Bitpanda-Schlüssel: `../data/PriceService.kt` | Ein gesperrter Schlüssel fällt nicht auf. Nach «Abbrechen» kann er trotzdem gespeichert werden. | Hinweis zeigen, Abbrechen gilt. | Klein | S-18, S-19 | aus altem Audit, unbestätigt |
| BL-052 | Sparziel unter «Fällig»: `BudgetViewModel.kt` | «Rückgängig» stellt Marke und Stand nicht genau wieder her. | Genau der alte Zustand. | Klein | U-11, U-12 | aus altem Audit, unbestätigt |
| BL-053 | Bitcoin, Kategorie, Sparziel, Sparprojektion: `BudgetViewModel.kt`, `screens/ProjectionScreen.kt` | Einige Änderungen haben kein «Rückgängig»: Startbestand, Kategorie ausblenden, Einzahlen ohne Sparkonto, Annahmen zurücksetzen. | Überall Meldung mit «Rückgängig». | Mittel | U-14, U-15, U-16, U-17, U-18 | aus altem Audit, unbestätigt |
| BL-054 | Kategorie, Sparziel: `screens/CategoriesScreen.kt`, `screens/Goals.kt` | «Ausblenden» und «Ziel abschliessen» verwerfen still, was man im Fenster schon geändert hat. | Änderungen werden mitgespeichert. | Klein | U-19, U-20 | aus altem Audit, unbestätigt |
| BL-055 | Masken mit Umschalter: `screens/PlanScreen.kt`, `screens/ProjectionScreen.kt`, `screens/EditBookingScreen.kt` | Hin- und Herschalten löscht die Eingabe (Prozent/CHF, Kosten teilen, Ausgabe/Einnahme). | Die App merkt sich beide Werte. | Mittel | U-21, U-22, U-23, U-24, U-25 | aus altem Audit, unbestätigt |
| BL-056 | Budget: `screens/CategoriesScreen.kt` | Aus 500 pro Monat werden beim Umschalten 500 pro Jahr. | Betrag mal oder durch 12 vorschlagen. | Klein | U-26 | aus altem Audit, unbestätigt |
| BL-057 | Alle Eingabefenster: `screens/BalanceDialog.kt`, `screens/SavingsAccountScreen.kt`, `screens/BtcOpeningDialog.kt`, `screens/CategoriesScreen.kt`, `screens/Goals.kt`, `screens/OccasionScreens.kt`, `screens/PlanScreen.kt`, `screens/ProjectionScreen.kt`, `screens/OverviewScreen.kt`, `screens/CurrencySheets.kt`, `screens/BitpandaKeyDialog.kt`, `screens/EditBookingScreen.kt` | Baut Android die Seite neu auf, ist die Eingabe weg. | Eingaben bleiben stehen. | Mittel | U-27, U-28, U-29, U-30, U-31, U-32, U-33, U-34, U-35, U-36, U-37, U-38, U-39, U-40, U-41, U-42, U-43, U-44, U-45, U-46, U-47 | aus altem Audit, unbestätigt |
| BL-058 | Alle Eingabefenster: `components/InputSheet.kt` | Hinunterwischen verwirft Eingaben ohne Rückfrage. | Bei geänderten Feldern nachfragen. | Mittel | U-48 | aus altem Audit, unbestätigt |
| BL-059 | Einkauf aufteilen: `screens/EditBookingScreen.kt` | Die zwei Buchungen entstehen in zwei Schritten. | In einem Schritt, ganz oder gar nicht. | Klein | U-49 | aus altem Audit, unbestätigt |
| BL-060 | Buchung bearbeiten: `screens/EditBookingScreen.kt` | Aufteilen geht nur beim Erfassen. | Auch beim Bearbeiten möglich. | Mittel | F-10 | aus altem Audit, unbestätigt |
| BL-061 | Datensicherung einlesen: `../data/Backup.kt` | Ungültige Buchungen, Minusbeträge und Verweise ins Leere werden übernommen. | Prüfen, bereinigen oder mit klarer Meldung ablehnen. | Mittel | D-03, D-04, D-05, D-06, D-07 | aus altem Audit, unbestätigt |
| BL-062 | Datensicherung einlesen: `../data/Backup.kt`, `BudgetViewModel.kt` | Fehler erscheinen teils auf Englisch in Fachsprache. | Verständlicher Satz. | Klein | D-08, D-09, D-10 | aus altem Audit, unbestätigt |
| BL-063 | Datensicherung einlesen: `../data/Backup.kt` | Nach dem Einlesen fehlen in der Meldung Fixkosten, Sparziele und Überträge. | Zahlen ergänzen. | Klein | D-11 | aus altem Audit, unbestätigt |
| BL-064 | Sicherung mit Passwort: `BudgetViewModel.kt` | Alte ungeschützte Sicherungen bleiben im Ordner. Schlägt eine Passwort-Änderung fehl, ist der Schutz bis zum Neustart aus. | Hinweis auf alte Dateien, alter Schutz bleibt bestehen. | Klein | D-12, D-13 | aus altem Audit, unbestätigt |
| BL-065 | Tests: `app/src/test/java/ch/privat/budget/flows/BackupRoundTripTest.kt` | Kein Test liest eine alte oder beschädigte Sicherung ein. | Zwei Beispieldateien als Test. | Klein | D-15 | aus altem Audit, unbestätigt |
| BL-066 | Mehrere Seiten: `screens/OverviewScreen.kt`, `screens/SavingsScreen.kt`, `screens/BookingsScreen.kt`, `components/Form.kt`, `screens/EditBookingScreen.kt`, `screens/SettingsScreen.kt`, `screens/CategoriesScreen.kt` | Einzeln stehende Tippflächen und kleine Knöpfe unter 48 dp. | 48 dp Tippfläche, kleine Knöpfe 40 dp hoch. | Mittel | T-11, T-12, T-13, T-14, T-15, T-16, T-18, T-19, T-20, T-23, T-24, T-25, T-26, T-27, T-28, T-29, T-30, T-31 | aus altem Audit, unbestätigt |
| BL-067 | Mehrere Seiten: `screens/SavingsScreen.kt`, `screens/BookingsScreen.kt`, `components/SubPage.kt`, `screens/CategoriesScreen.kt`, `screens/OverviewScreen.kt`, `screens/EditBookingScreen.kt`, `screens/SettingsScreen.kt`, `screens/ProjectionScreen.kt`, `screens/Charts.kt` | Antippbare Zeilen ohne Zeichen: Budgets, Aufteilung, Kopfzahlen, Symbol, Uhrzeit und weitere. | Kleiner Pfeil oder Klapp-Pfeil, überall gleich. | Mittel | A-04, A-05, A-06, A-07, A-08, A-09, A-10, A-11, A-12, A-13, A-14, A-15, A-16, A-17, A-18, A-19, A-20 | aus altem Audit, unbestätigt |
| BL-068 | Erfassen, Fixkost, Einstellungen, Einrichtung: `screens/EditBookingScreen.kt`, `screens/ProjectionScreen.kt`, `screens/SettingsScreen.kt`, `screens/SetupScreen.kt` | Mehrere Formen, um eines aus wenigen zu wählen (Felder, Chips, Kreise). | Eine Form. | Mittel | E-01, E-02, E-03, E-04, E-05 | aus altem Audit, unbestätigt |
| BL-069 | Erfassen, Fixkost, Filter, Einstellungen: `screens/SettingsScreen.kt`, `screens/EditBookingScreen.kt`, `screens/ProjectionScreen.kt`, `screens/BookingFilter.kt`, `theme/Theme.kt` | Ränder von Chips und Tageskreisen sind kaum sichtbar. | Graue Füllung statt Haarlinie. | Klein | K-07, K-08, K-09, K-10, K-11, K-12 | aus altem Audit, unbestätigt |
| BL-070 | Sparprojektion: `screens/ProjectionScreen.kt` | Linien in der Legende sehen anders aus als im Diagramm, die «0» liegt auf der Kurve. | Legende wie im Diagramm, Beschriftung daneben. | Klein | E-06, E-07, L-11 | aus altem Audit, unbestätigt |
| BL-071 | Sperrbildschirm: `screens/LockScreen.kt` | «Entsperren» ist goldener Text statt eines Knopfs. | Weisser Knopf, 52 dp. Siehe Entwurf 1. | Klein | E-08, H-07, R-25 | aus altem Audit, unbestätigt |
| BL-072 | Rückblick, Jahresübersicht: `screens/OverviewScreen.kt`, `screens/YearScreen.kt` | «Gespart» steht in Grün, im Kopf in Gold. | Eine Farbe. Frage 5. | Klein | H-10, H-11, H-12 | aus altem Audit, unbestätigt |
| BL-073 | Sparziel, Auswertung, Kategorie: `screens/Goals.kt`, `screens/Charts.kt`, `screens/MonthBookings.kt` | Goldener Balken und blasse Säulen sind schwach sichtbar. | Etwas mehr Kontrast. | Klein | K-04, K-05, K-06 | aus altem Audit, unbestätigt |
| BL-074 | Eingabefenster: `theme/Theme.kt`, `theme/Color.kt` | Rote Beschriftung und Goldschrift auf Grau liegen knapp unter dem Richtwert. | Rot minimal dunkler, Goldschrift nur auf Weiss. | Klein | K-01, K-02 | aus altem Audit, unbestätigt |
| BL-075 | Mehrere Seiten: `components/Form.kt`, `screens/EditBookingScreen.kt`, `screens/BalanceDialog.kt`, `screens/Goals.kt`, `screens/PlanScreen.kt`, `screens/CategoriesScreen.kt` | Beschriftungen und Knöpfe enden 8 dp neben dem Rand, manche Fenster haben zu viel Leerraum unter dem Feld. | Bündig und gleiche Abstände. | Klein | L-04, L-05, L-06, L-07, L-08, L-09, L-10 | aus altem Audit, unbestätigt |
| BL-076 | Einstellungen, Einzahlen, Lohnmonat, Jahresübersicht: `components/Form.kt`, `screens/SettingsScreen.kt`, `screens/SavingsScreen.kt`, `screens/YearScreen.kt` | Bei grosser Schrift unschöne Umbrüche. | Wert auf eigene Zeile, Währung und Betrag bleiben zusammen. | Klein | G-11, G-13, G-14, G-15, G-16 | aus altem Audit, unbestätigt |
| BL-077 | Sparziele: `screens/Goals.kt`, `BudgetViewModel.kt` | Drei Wörter fürs Ende eines Ziels: eingelöst, abschliessen, abgeschlossen. | Ein Wort. | Klein | C-37, C-38, C-39, C-40 | aus altem Audit, unbestätigt |
| BL-078 | Mein Plan, Budgets, Übersicht, Lohnmonat: `screens/PlanScreen.kt`, `screens/CategoriesScreen.kt`, `screens/OverviewScreen.kt`, `screens/SavingsScreen.kt` | Der Sparbetrag pro Monat hat drei Namen. | Überall «Sparziel pro Monat». | Klein | C-41, C-42, C-43, C-44 | aus altem Audit, unbestätigt |
| BL-079 | Mehrere Seiten: `screens/ProjectionScreen.kt`, `screens/PlanScreen.kt`, `screens/SetupScreen.kt`, `screens/BalanceDialog.kt`, `screens/SavingsAccountScreen.kt`, `screens/AnalysisScreen.kt`, `screens/CategoriesScreen.kt`, `screens/SavingsScreen.kt` | Verschiedene Wörter für dasselbe: 13. Lohn, laut Bank-App, kein/ohne Budget, «/ Mt.», Trag/Trage. | Je ein Ausdruck. | Klein | C-12, C-13, C-45, C-46, C-47, C-48, C-49, C-50, C-51, C-52, C-53, C-54, C-55 | aus altem Audit, unbestätigt |
| BL-080 | Übersicht, Sparprojektion, Einrichtung, Jahresübersicht: `screens/ProjectionScreen.kt`, `screens/OverviewScreen.kt`, `screens/YearScreen.kt`, `screens/SetupScreen.kt`, `BudgetViewModel.kt`, `screens/SettingsScreen.kt` | Kommafehler, «Gespart in 2026», Pfeile im Text, Sätze ohne Punkt, unnötige Bindestriche. | Berichtigen. | Klein | C-25, C-26, C-27, C-29, C-56, C-57, C-58, C-59, C-60, C-61, C-62 | aus altem Audit, unbestätigt |
| BL-081 | Mitteilung: `../notify/Reminders.kt` | «Zum Erfassen antippen.» ist eine Tipp-Anleitung. | Weglassen oder «Bereit zum Erfassen.» | Klein | C-30 | aus altem Audit, unbestätigt |
| BL-082 | Erfassen: `screens/EditBookingScreen.kt` | «Und nächste» sagt nicht, dass gespeichert wird. Unlesbares im Betrag heisst «Betrag fehlt». | Klarer Knopftext, «Ungültiger Betrag». | Klein | C-10, C-36 | aus altem Audit, unbestätigt |
| BL-083 | Bitcoin: `screens/BitcoinScreen.kt` | Die Seite sagt nicht, dass der Gewinn ohne Gebühren gerechnet ist. | «So wird gerechnet» am Seitenende. | Klein | C-63 | aus altem Audit, unbestätigt |
| BL-084 | Lohnmonat, Kategorie, Filter, Fällig: `screens/SavingsScreen.kt`, `screens/MonthBookings.kt`, `screens/BookingFilter.kt`, `screens/OverviewScreen.kt` | Infos mit «·» aneinandergereiht. | Eigene Zeile, «Filter (2)». | Klein | C-14, C-15, C-16, C-17 | aus altem Audit, unbestätigt |
| BL-085 | Kategorie, Suche: `screens/MonthBookings.kt`, `screens/BookingsScreen.kt` | «CHF» und Vorzeichen stehen nicht überall am selben Ort. | Eine Schreibweise. | Klein | C-18, C-24 | aus altem Audit, unbestätigt |
| BL-086 | Übersicht, Jahresübersicht, Lohnmonat: `screens/OverviewScreen.kt`, `screens/Common.kt`, `screens/YearScreen.kt`, `../util/PayPeriod.kt` | Daten im nächsten Jahr stehen ohne Jahr. Der Vorlesetext sagt noch «Zum Monat». | Jahr dazu, «Zum Lohnmonat». | Klein | Q-09, Q-10, Q-11, Q-12, Q-13 | aus altem Audit, unbestätigt |
| BL-087 | Alle Hauptbereiche, Einstellungen: `theme/Type.kt`, `screens/SettingsScreen.kt`, `screens/SavingsScreen.kt`, `screens/OverviewScreen.kt`, `screens/BookingsScreen.kt` | Hauptzahlen in zwei Grössen, gleiche Zeilentitel mal fett, mal normal, Bindestriche zu breit. | Eine Grösse, eine Schrift, schmale Bindestriche. | Klein | C-01, C-02, C-03, C-04, C-05, C-06, C-07, C-08, C-09 | aus altem Audit, unbestätigt |
| BL-088 | Passwort-Fenster: `screens/BackupPassword.kt` | Einleitung in der Hauptfarbe statt grau. | Grau. | Klein | C-19, C-20 | aus altem Audit, unbestätigt |
| BL-089 | Mehrere Seiten: `screens/Goals.kt`, `screens/OverviewScreen.kt`, `screens/SavingsScreen.kt`, `screens/ProjectionScreen.kt`, `screens/SettingsScreen.kt`, `screens/EditBookingScreen.kt`, `screens/SetupScreen.kt`, `screens/FixedDetailScreen.kt`, `screens/Common.kt` | Knöpfe für dasselbe sind verschieden hoch oder verschieden gebaut. «Schliessen» ist teils der kräftige Hauptknopf. | Gleiche Bausteine und Höhen, «Schliessen» immer hell. | Mittel | B-07, B-08, B-09, B-10, B-11, B-12, B-13, B-14, B-15, B-16, B-17, B-18, B-19, B-20, B-21, B-22, B-23, B-24, B-25, B-26, B-27, B-28, B-29 | aus altem Audit, unbestätigt |

### P3: Feinschliff und Prüfung

| ID | Wo | Heute | Neu | Aufwand | Einzelfunde | Vermerk |
|---|---|---|---|---|---|---|
| BL-090 | Mehrere Seiten: `screens/OverviewScreen.kt`, `screens/SavingsScreen.kt`, `screens/BookingsScreen.kt`, `screens/YearScreen.kt`, `screens/AnalysisScreen.kt`, `screens/Common.kt`, `screens/Charts.kt`, `screens/CategoriesScreen.kt`, `components/Form.kt`, `screens/SettingsScreen.kt`, `screens/OccasionScreens.kt`, `screens/ProjectionScreen.kt` | Pfeile haben verschiedene Grössen und Abstände. | Ein gemeinsamer Baustein. | Klein | P-01, P-02, P-03, P-04, P-05, P-06, P-07, P-08, P-09, P-10, P-11, P-12, P-13, P-14, P-15, P-16, P-17, P-18, P-19, P-20, P-21, P-22, B-30, B-31, B-32, B-33 | aus altem Audit, unbestätigt |
| BL-091 | Mehrere Seiten: `screens/CategoriesScreen.kt`, `screens/SettingsScreen.kt`, `screens/SavingsScreen.kt` | Karten teils mit dem Android-Baustein statt dem eigenen. | Überall `AppCard`. | Klein | B-01, B-02, B-03, B-04, B-05, B-06 | aus altem Audit, unbestätigt |
| BL-092 | Code: `screens/OverviewScreen.kt`, `screens/SavingsScreen.kt`, `screens/Common.kt`, `screens/BookingsScreen.kt`, `screens/CategoriesScreen.kt`, `screens/EditBookingScreen.kt`, `screens/LockScreen.kt` | Ecken als feste Werte statt aus dem Design-System. | Werte aus `Tokens.kt`. | Klein | R-01, R-02, R-03, R-04, R-05, R-06, R-07, R-08, R-09, R-10, R-11, R-12, R-13, R-14, R-15, R-16, R-17, R-18, R-19, R-20, R-21, R-22, R-23, R-24 | aus altem Audit, unbestätigt |
| BL-093 | Code: `components/Form.kt`, `screens/OverviewScreen.kt`, `screens/SavingsScreen.kt`, `screens/BookingsScreen.kt`, `screens/ProjectionScreen.kt`, `screens/PlanScreen.kt`, `screens/LockScreen.kt`, `screens/Charts.kt` | Weiss und Diagrammfarben fest eingetragen, drei Grautöne im Kopf. | Farben aus dem Design-System. | Klein | X-01, X-02, X-03, X-04, X-05, X-06, X-07, X-08, X-09, X-10, X-11, X-12, X-13, X-14, X-15, X-16, X-17, X-18, X-19, X-20, X-21, H-08, H-09, B-39 | aus altem Audit, unbestätigt |
| BL-094 | Code: `screens/EditBookingScreen.kt`, `screens/SavingsScreen.kt` | Vier Listen ohne feste Zuordnung pro Zeile. Beim Entfernen kann kurz die falsche Zeile aufleuchten. | `key` pro Zeile. | Klein | B-34, B-35, B-36, B-37 | aus altem Audit, unbestätigt |
| BL-095 | Code: `screens/Common.kt`, `screens/YearScreen.kt` | Unbenutzter Titel-Baustein, veralteter Kommentar. | Entfernen. | Klein | B-38, B-40 | aus altem Audit, unbestätigt |
| BL-096 | Code, Sprachen: `screens/OverviewScreen.kt`, `../notify/Reminders.kt`, `BudgetViewModel.kt`, `screens/BalanceDialog.kt`, `screens/BitcoinScreen.kt`, `screens/CategoriesScreen.kt`, `screens/Charts.kt`, `screens/FixedDetailScreen.kt`, `screens/MonthBookings.kt`, `screens/PlanScreen.kt`, `screens/ProjectionScreen.kt`, `screens/SavingsScreen.kt`, `screens/SettingsScreen.kt`, `screens/YearScreen.kt` | Texte aus Satzstücken zusammengesetzt. Heute richtig, bei Änderungen fehleranfällig. | Ganze Sätze, wenn man die Stelle ohnehin anfasst. | Mittel | J-01, J-02, J-03, J-04, J-05, J-06, J-07, J-08, J-09, J-10, J-11, J-12, J-13, J-14, J-15, J-16, J-17, J-18, J-19, J-20, J-21, J-22, J-23, J-24, J-25, J-26, J-27, J-28, J-29, J-30, J-31, J-32, J-33, J-34 | aus altem Audit, unbestätigt |
| BL-097 | Mehrere Fenster: `screens/BalanceDialog.kt`, `screens/EditBookingScreen.kt`, `screens/BookingFilter.kt`, `screens/CategoriesScreen.kt`, `screens/Goals.kt`, `screens/OccasionScreens.kt`, `screens/PlanScreen.kt`, `screens/ProjectionScreen.kt`, `screens/OverviewScreen.kt`, `screens/BtcOpeningDialog.kt`, `screens/CurrencySheets.kt` | Vorausgefüllte Felder und selbst Eingetipptes bleiben bei «Beträge verbergen» lesbar. | Vorschlag: so lassen. Frage 2. | Mittel | V-15, V-25, V-26, V-29, V-30, V-31, V-33, V-34, V-35, V-36, V-37, V-38, V-39, V-40, V-41, V-42, V-43, V-44, V-45, V-46, V-47, V-48, V-49, V-50, V-51, V-52, V-53, V-54, V-55, V-56, V-57, V-58, V-59, V-60, V-61 | aus altem Audit, unbestätigt |
| BL-098 | Übersicht, Lohnmonat, Vermögen, Mein Plan, Bitcoin: `screens/OverviewScreen.kt`, `screens/BitcoinScreen.kt`, `screens/SavingsScreen.kt`, `screens/PlanScreen.kt`, `BudgetViewModel.kt` | Prozentwerte bleiben bei «Beträge verbergen» sichtbar. | Vorschlag: so lassen. Frage 2. | Klein | V-62, V-63, V-64, V-65, V-66, V-67, V-68, V-69, V-70, V-71, V-72 | aus altem Audit, unbestätigt |
| BL-099 | Alle Diagramme und Balken: `screens/SavingsScreen.kt`, `screens/CategoriesScreen.kt`, `screens/Goals.kt`, `screens/OccasionScreens.kt`, `screens/Charts.kt`, `screens/ProjectionScreen.kt` | Balken und Kurven bleiben sichtbar. | Vorschlag: so lassen. Frage 2. | Klein | V-73, V-74, V-75, V-76, V-77, V-78, V-79, V-80, V-81, V-82 | aus altem Audit, unbestätigt |
| BL-100 | Sparprojektion, Suche: `screens/ProjectionScreen.kt`, `screens/BookingsScreen.kt` | Angenommener Kurs sichtbar, Suche nach Betrag findet auch bei verborgenen Beträgen. | Vorschlag: so lassen. | Klein | V-19, V-32 | aus altem Audit, unbestätigt |
| BL-101 | Vermögenskurve: `screens/Charts.kt` | Beginnt nicht bei null, kleine Schwankungen wirken gross. | Vorschlag: so lassen. | Klein | N-22 | aus altem Audit, unbestätigt |
| BL-102 | Mehrere Seiten: `screens/OverviewScreen.kt`, `screens/SavingsScreen.kt`, `screens/Goals.kt`, `screens/PlanScreen.kt` | Bei grosser Schrift zweizeilige Zeilen, gut lesbar. | Vorschlag: so lassen, zwei Texte allenfalls kürzen. | Klein | G-18, G-19, G-20, G-21, G-22, G-23 | aus altem Audit, unbestätigt |
| BL-103 | Dunkelmodus, Betragsfeld: `theme/Theme.kt`, `components/Form.kt` | Zwei Kontraste knapp am Richtwert. | Nur beobachten. | Klein | K-03, K-13 | aus altem Audit, unbestätigt |

### Offene Fragen an Yannic

Nur Frage 2 ist beantwortet, die übrigen sind keine Entscheide.

1. **App-Sperre und offene Fenster:** Soll ein offenes Fenster samt Eingabe nach dem Entsperren wieder dastehen oder beim Sperren geschlossen werden? Schliessen ist einfacher, aber Eingetipptes geht verloren. *Empfehlung: verdecken und behalten.*
2. **«Beträge verbergen»:** Sollen auch Prozentwerte, Balken, Kurven und vorausgefüllte Eingabefelder verschwinden? Prozent und Balken verraten keinen Betrag. Ein vorausgefülltes Feld schon, dort will man aber bewusst etwas ändern. *Empfehlung: nur fertige Texte mit Beträgen verbergen, dazu das vorausgefüllte Feld beim Sparkonto leeren.* **Beantwortet am 30.12.2026: gemäss Empfehlung.**
3. **Aktionen neben Titeln («Alle», «Bearbeiten»):** Mit Pfeil oder als kleiner Knopf? Siehe Entwurf 2. *Empfehlung: Pfeil (Variante A).*
4. **Grössere Tippflächen gegen kürzere Seiten:** 48 dp pro Zeile verhindert Danebentippen, macht Rechnungen und die Jahresübersicht aber deutlich länger. *Empfehlung: 48 dp, wo Zeilen direkt untereinander antippbar sind, sonst nichts ändern.*
5. **Gold oder Grün für Gespartes:** Im Kopf ist es Gold, in Rückblick und Jahresübersicht Grün. Gold überall hält die Regel ein. Grün zeigt in Tabellen klarer, ob ein Monat im Plus war. *Empfehlung: Gold, und Minus weiterhin Rot.*

### Ideen, nicht gewählt

- **I-1** (aus altem Audit, unbestätigt): Die App zeigt mögliche Gründe: eine Buchung mit genau diesem Betrag, zwei gleiche Buchungen kurz nacheinander, eine fällige Fixkost, die noch nicht gebucht ist. Antippen öffnet sie. *Ort:* Im Fenster «Kontostand abgleichen» unter dem Unterschied, nur wenn etwas gefunden wurde.
- **I-2** (aus altem Audit, unbestätigt): Nach dem Ändern der Kategorie: «Auch 4 frühere von Migros ändern» mit «Rückgängig». *Ort:* In der Meldung nach dem Speichern, keine neue Seite.
- **I-3** (aus altem Audit, unbestätigt): Ein Anlass kann eine Währung haben. Während seines Zeitraums beginnt «+» mit ihr, danach von selbst wieder mit CHF. *Ort:* Eine Zeile «Währung» in der Maske des Anlasses. Beim Erfassen bleibt alles, wie es ist.
- **I-4** (aus altem Audit, unbestätigt): «Geld zurück» bei einer gespeicherten Ausgabe öffnet die Einnahme fertig ausgefüllt: Geschäft, Betrag, Kategorie. Man passt nur noch den Betrag an. *Ort:* Unten in der Buchung, neben «Heute nochmals».
- **I-5** (aus altem Audit, unbestätigt): Betrag eintippen und sehen: «Danach frei: CHF 834, etwa CHF 38 pro Tag». Nichts wird gespeichert, «Als Buchung erfassen» übernimmt den Betrag. *Ort:* In der aufgeklappten Rechnung zu «Frei bis zum Lohn», als letzte Zeile.

### Alle Einzelfunde

| ID | Stufe | Ort | Fund | Vorschlag | Punkt | Vermerk |
|---|---|---|---|---|---|---|
| L-01 | Major | `screens/EditBookingScreen.kt:862` | Aufgeteilte Buchung: «Zweite Kategorie» steht als «Zweite Ka…» da, obwohl rechts davon die halbe Zeile leer ist. Text und Leerraum (Zeile 865) teilen sich den Platz je zur Hälfte. | Leerraum weglassen, Text darf die ganze freie Breite nutzen. | BL-020 | aus altem Audit, unbestätigt |
| L-02 | Major | `screens/SettingsScreen.kt:102` | «App-Sperre»: Der Erklärtext läuft ohne Abstand bis an den Schalter. | 16 dp Abstand vor dem Schalter. | BL-021 | aus altem Audit, unbestätigt |
| L-03 | Major | `screens/SettingsScreen.kt:242` | «Mit Passwort schützen»: Der Erklärtext stösst an den Schalter, bei 130 % berühren sich beide. | 16 dp Abstand vor dem Schalter. | BL-021 | aus altem Audit, unbestätigt |
| L-04 | Minor | `components/Form.kt:285` | «Alle/Weniger» in der Kategorie-Karte endet 8 dp vor dem Rand, an dem die Kacheln darunter enden: wirkt versetzt. | Rechts bündig mit den Kacheln, Tippfläche nach links und oben vergrössern. | BL-075 | aus altem Audit, unbestätigt |
| L-05 | Minor | `screens/EditBookingScreen.kt:668` | «Nicht aufteilen» endet 8 dp vor dem Rand der Zeilen darunter: wirkt versetzt. | Rechts bündig setzen. | BL-075 | aus altem Audit, unbestätigt |
| L-06 | Minor | `screens/BalanceDialog.kt:52` | Kontostand anpassen: Die Hilfszeile unter dem Feld ist immer reserviert, auch wenn nichts darin steht. Dadurch ist der Abstand unter dem Feld grösser als in anderen Fenstern. | Hilfszeile nur anlegen, wenn sie Text hat (`null` übergeben). | BL-075 | aus altem Audit, unbestätigt |
| L-07 | Minor | `screens/BalanceDialog.kt:98` | Zweites Betragsfenster in derselben Datei: gleiche leere Hilfszeile, zu grosser Abstand. | Wie oben. | BL-075 | aus altem Audit, unbestätigt |
| L-08 | Minor | `screens/Goals.kt:337` | Sparziel «Einzahlen»: gleiche leere Hilfszeile, zu grosser Abstand. | Wie oben. | BL-075 | aus altem Audit, unbestätigt |
| L-09 | Minor | `screens/PlanScreen.kt:266` | Sparziel pro Monat: gleiche leere Hilfszeile, zu grosser Abstand. | Wie oben. | BL-075 | aus altem Audit, unbestätigt |
| L-10 | Minor | `screens/CategoriesScreen.kt:438` | Kategorie bearbeiten, Feld Budget: gleiche leere Hilfszeile, zu grosser Abstand. | Wie oben. | BL-075 | aus altem Audit, unbestätigt |
| L-11 | Minor | `screens/ProjectionScreen.kt:624` | Sparprojektion: Die Achsenbeschriftung («0») liegt mit ihrem hellen Feld über dem Anfang der Kurven. | Beschriftung links neben die Kurven setzen, wie im Diagramm der Auswertung (`Charts.kt:163`). | BL-070 | aus altem Audit, unbestätigt |
| G-01 | Major | `screens/OverviewScreen.kt:435` | Übersicht, Karte Konten: Beim Lohnkonto ist die letzte Ziffer des Betrags abgeschnitten («21'035.0»). Ein Betrag, der falsch gelesen werden kann. | Betrag mit `FitText` verkleinern statt abschneiden. | BL-012 | aus altem Audit, unbestätigt |
| G-02 | Major | `screens/OverviewScreen.kt:209` | Übersicht, goldene Zeile «… gespart im Dezember erwartet»: Der Text nimmt die ganze Breite, der Pfeil schrumpft zu einem Punkt. | Text mit `weight(1f, fill = false)`, Pfeil behält seine Grösse. | BL-013 | aus altem Audit, unbestätigt |
| G-03 | Major | `components/Form.kt:174` | Umschalter schneiden ab, ohne Auslassungszeichen. Sichtbar im Filter («Ausgabe», «Einnahm»), Aufruf `BookingFilter.kt:222`. | Schrift im Umschalter bei Bedarf verkleinern (`FitText`). | BL-014 | aus altem Audit, unbestätigt |
| G-04 | Major | `screens/ProjectionScreen.kt:911` | Fixkost bearbeiten: Umschalter zeigt «Karte / Lastschri» (Ursache wie eben, `Form.kt:174`). | Wie oben, oder kürzer «Karte / LSV». | BL-014 | aus altem Audit, unbestätigt |
| G-05 | Major | `components/Form.kt:323` | Fixkost, Kategorie und Monatslohn: Der Wert bei «Gilt ab» ist abgeschnitten («Ja…», «Jan…»). Man sieht nicht, ab wann der Betrag gilt. | Wert bei Platzmangel auf eine zweite Zeile. | BL-015 | aus altem Audit, unbestätigt |
| G-06 | Major | `screens/BookingFilter.kt:125` | Filter: Kopf- und Zeilenwerte verlieren Text, «Zeitraum» zeigt «30. Dez. – 12. Jan. 20…» (gekürzt in `Form.kt:324`). | Wert zweizeilig, wie oben. | BL-015 | aus altem Audit, unbestätigt |
| G-07 | Major | `screens/SavingsScreen.kt:717` | Lohnmonat, Fixkosten: «Bezahlt 429.00 statt …» lässt genau den geplanten Betrag weg, über den man entscheiden soll. | Diese Zeile darf zweizeilig werden. | BL-016 | aus altem Audit, unbestätigt |
| G-08 | Major | `screens/SavingsScreen.kt:645` | Vermögen, Aufteilung im Kopf: Betrag und Prozent kleben zusammen («21'235.03 89 %»), weil die Prozentspalte (Zeile 648) fest 52 dp breit ist. | Spalte so breit wie der Inhalt, mindestens 52 dp, plus 12 dp Abstand. | BL-017 | aus altem Audit, unbestätigt |
| G-09 | Major | `screens/SavingsScreen.kt:529` | Lohnmonat, Kopf: «Bitcoin gekauft» wird zu «Bitcoin», das zweite Wort fehlt ohne Hinweis. | Zwei Zeilen erlauben. | BL-018 | aus altem Audit, unbestätigt |
| G-10 | Minor | `components/Form.kt:253` | Kategorie-Kachel: «Kranken / kasse & Ge…» bricht mitten im Wort ohne Trennstrich. | Trennung mit Strich erlauben oder Schrift verkleinern. | BL-019 | aus altem Audit, unbestätigt |
| G-11 | Minor | `components/Form.kt:484` | Fenster «Einzahlen»: Zweitknopf bricht als «Übersprin-gen». | Text einzeilig, Schrift bei Bedarf verkleinern. | BL-076 | aus altem Audit, unbestätigt |
| G-12 | Minor | `screens/EditBookingScreen.kt:861` | Aufgeteilte Buchung: auch gewählte Kategorien werden unlesbar kurz («Lebensmit…», «Zweite …»). | Mit L-01 gelöst. | BL-020 | aus altem Audit, unbestätigt |
| G-13 | Minor | `screens/SettingsScreen.kt:226` | Einstellungen: «Letzte Sicherung von Hand: noch / nie» bricht im Wert. | Wert auf eigene Zeile. | BL-076 | aus altem Audit, unbestätigt |
| G-14 | Minor | `screens/SavingsScreen.kt:307` | Lohnmonat: «Alle Monats-budgets» wird getrennt, weil der Betrag daneben viel Platz braucht. | «Alle zusammen» oder Betrag darunter. | BL-076 | aus altem Audit, unbestätigt |
| G-15 | Minor | `screens/SettingsScreen.kt:400` | Einstellungen: Der Pfeil berührt den Untertitel («Monats- oder ›»), es fehlt der Abstand von 6 dp. | `padding(start = 6.dp)` wie in den anderen Zeilen. | BL-076 | aus altem Audit, unbestätigt |
| G-16 | Minor | `screens/YearScreen.kt:196` | Jahresübersicht, Kopf: «Bis Ende November gebucht: CHF / 5'560.53» bricht zwischen Währung und Betrag. | Geschütztes Leerzeichen zwischen «CHF» und Betrag, wie in `OverviewScreen.kt:429`. | BL-076 | aus altem Audit, unbestätigt |
| G-17 | Major | `components/Form.kt:253` | Einnahme erfassen: Kacheln brechen als «Rückerstattu / ng» und «Nebeneinkü / nfte», ohne Trennstrich. | Trennstriche erlauben (`Hyphens.Auto`) oder Schrift bei Bedarf verkleinern. | BL-019 | aus altem Audit, unbestätigt |
| G-18 | Minor | `screens/OverviewScreen.kt:729` | Layout-Bericht: «Vorerfasste Buchungen (1)» auf zwei Zeilen, der Betrag bleibt einzeilig. | Lesbar, so lassen oder «Vorerfasst». | BL-102 | aus altem Audit, unbestätigt |
| G-19 | Minor | `screens/OverviewScreen.kt:724` | Im Bild: «Fixkosten bis dahin (2)» auf zwei Zeilen. | Lesbar, so lassen. | BL-102 | aus altem Audit, unbestätigt |
| G-20 | Minor | `screens/SavingsScreen.kt:813` | Layout-Bericht: «Fixkosten, noch offen (1)» auf zwei Zeilen. | Lesbar, so lassen. | BL-102 | aus altem Audit, unbestätigt |
| G-21 | Minor | `screens/SavingsScreen.kt:846` | Layout-Bericht: «Am 21. Jan. 2027, erwartet» auf zwei Zeilen. | Lesbar, so lassen. | BL-102 | aus altem Audit, unbestätigt |
| G-22 | Minor | `screens/Goals.kt:227` | Layout-Bericht: «Liegt auf dem Sparkonto» auf zwei Zeilen. | «Auf dem Sparkonto». | BL-102 | aus altem Audit, unbestätigt |
| G-23 | Minor | `screens/PlanScreen.kt:185` | Layout-Bericht: «Summe deiner Budgets pro Monat» auf zwei Zeilen. | «Budgets pro Monat». | BL-102 | aus altem Audit, unbestätigt |
| T-01 | Major | `screens/YearScreen.kt:374` | Jahresübersicht, Einzelheiten eines Monats: 272 × 26 dp, bis zu elf Zeilen direkt untereinander. Kleinste Tippfläche der App, Danebentippen ist wahrscheinlich. | 48 dp hoch. | BL-022 | aus altem Audit, unbestätigt |
| T-02 | Major | `screens/CategoriesScreen.kt:228` | Kategorien und Budgets, «Noch zu verteilen» aufgeklappt: antippbare Fixkosten-Zeilen mit nur 3 dp Luft oben und unten, direkt untereinander. | 48 dp hoch. | BL-023 | aus altem Audit, unbestätigt |
| T-03 | Major | `screens/SavingsScreen.kt:642` | Vermögen, Aufteilung im Kopf: drei Zeilen 336 × 36 dp direkt untereinander. | 48 dp hoch. | BL-023 | aus altem Audit, unbestätigt |
| T-04 | Major | `screens/OverviewScreen.kt:701` | Übersicht, Monats- und Jahresrückblick: Zeilen 320 × 36 dp direkt untereinander. | 48 dp hoch. | BL-023 | aus altem Audit, unbestätigt |
| T-05 | Major | `screens/Common.kt:375` | Rechnungen «Frei bis zum Lohn» und «Gespart»: Zeilen 352 × 40 dp direkt untereinander. | 48 dp hoch. | BL-023 | aus altem Audit, unbestätigt |
| T-06 | Major | `screens/Common.kt:386` | Aufgeklappte Einzelposten derselben Rechnungen: 40 dp hoch, direkt untereinander. | 48 dp hoch. | BL-023 | aus altem Audit, unbestätigt |
| T-07 | Major | `screens/Common.kt:418` | Sparkonto, Sparziel, Fixkost: Zeilen «Bezeichnung … Wert» 320 × 40 dp, auf dem Sparkonto drei direkt untereinander. | 48 dp hoch. | BL-023 | aus altem Audit, unbestätigt |
| T-08 | Major | `screens/Charts.kt:262` | Auswertung, Legende über den Balken: «Einnahmen …» 169 × 32 dp und «Ausgaben …» 155 × 32 dp, 4 dp auseinander. | 48 dp hoch, dafür Abstand 0. | BL-023 | aus altem Audit, unbestätigt |
| T-09 | Major | `screens/BookingsScreen.kt:195` | Buchungen, Kopf: «+… Einnahmen» 145 × 32 dp und «… in Bitcoin» 104 × 32 dp, direkt unter der ebenfalls antippbaren Hauptzahl. | 48 dp hoch. | BL-023 | aus altem Audit, unbestätigt |
| T-10 | Major | `screens/OverviewScreen.kt:340` | Übersicht, Kopf: Warnzeile «2 Fixkosten ohne Termin» 190 × 32 dp, eingeklemmt zwischen zwei antippbaren Zeilen. | 48 dp hoch. | BL-023 | aus altem Audit, unbestätigt |
| T-11 | Minor | `screens/OverviewScreen.kt:353` | Übersicht, Kopf: «Vermögen» 192 × 40 dp. | 48 dp hoch. | BL-066 | aus altem Audit, unbestätigt |
| T-12 | Minor | `screens/OverviewScreen.kt:628` | Übersicht, «Fällig»: Knöpfe «Buchen», «Zurücklegen», «Alle buchen» sichtbar nur 36 dp hoch (120 × 36). | 40 dp wie die anderen Tonknöpfe. | BL-066 | aus altem Audit, unbestätigt |
| T-13 | Minor | `screens/OverviewScreen.kt:746` | Rechnung «Frei»: «Fixkosten ohne Termin fehlen» 352 × 40 dp. | 48 dp hoch. | BL-066 | aus altem Audit, unbestätigt |
| T-14 | Minor | `screens/SavingsScreen.kt:226` | Lohnmonat, Kopf: «Aus Sparzielen bezahlt» 256 × 36 dp. | 48 dp hoch. | BL-066 | aus altem Audit, unbestätigt |
| T-15 | Minor | `screens/SavingsScreen.kt:301` | Lohnmonat: «… mehr verteilt als verfügbar» rund 40 dp hoch (aus dem Code: 10 dp Rand plus eine Textzeile). | 48 dp hoch. | BL-066 | aus altem Audit, unbestätigt |
| T-16 | Minor | `screens/SavingsScreen.kt:461` | Lohnmonat: «1 Budget überschritten» 352 × 40 dp. | 48 dp hoch. | BL-066 | aus altem Audit, unbestätigt |
| T-17 | Major | `screens/SavingsScreen.kt:464` | Lohnmonat, mehrere überschrittene Budgets aufgeklappt: Zeilen rund 40 dp hoch und direkt untereinander (im Code gleich gebaut wie die gemessene Zeile 461). | 48 dp hoch. | BL-023 | aus altem Audit, unbestätigt |
| T-18 | Minor | `screens/SavingsScreen.kt:743` | Lohnmonat, Fixkosten: «Buchen» 120 × 36 dp. | 40 dp. | BL-066 | aus altem Audit, unbestätigt |
| T-19 | Minor | `screens/SavingsScreen.kt:755` | Lohnmonat, Fixkosten: «Betrag übernehmen» 159 × 36 dp, direkt neben «Nein». | 40 dp. | BL-066 | aus altem Audit, unbestätigt |
| T-20 | Minor | `screens/SavingsScreen.kt:758` | Lohnmonat, Fixkosten: «Nein» 58 × 36 dp. | 40 dp. | BL-066 | aus altem Audit, unbestätigt |
| T-21 | Minor | `screens/YearScreen.kt:340` | Jahresübersicht: «Buchungen ansehen» 272 × 40 dp, direkt unter den 26-dp-Zeilen. | 48 dp hoch. | BL-022 | aus altem Audit, unbestätigt |
| T-22 | Minor | `screens/YearScreen.kt:284` | Jahresübersicht, Monatszeilen: 352 × 44 dp, zwölf untereinander. | 48 dp hoch. | BL-022 | aus altem Audit, unbestätigt |
| T-23 | Minor | `screens/BookingsScreen.kt:221` | Buchungen, kommende Monate: Monatszeile «Januar 2027» 384 × 40 dp. | 48 dp hoch. | BL-066 | aus altem Audit, unbestätigt |
| T-24 | Minor | `components/Form.kt:168` | Alle Umschalter: Felder nur 42 dp hoch (mit Rahmen 48 dp, der Rahmen selbst reagiert nicht). | Innere Höhe 48 dp oder Rand in die Tippfläche nehmen. | BL-066 | aus altem Audit, unbestätigt |
| T-25 | Minor | `components/Form.kt:285` | «Alle/Weniger» in der Kategorie-Karte 42 × 32 dp, direkt über den Kacheln. | 48 dp hoch. | BL-066 | aus altem Audit, unbestätigt |
| T-26 | Minor | `components/Form.kt:393` | Betragsfeld: Währung «CHF» 72 × 32 dp. | 48 dp hoch. | BL-066 | aus altem Audit, unbestätigt |
| T-27 | Minor | `screens/EditBookingScreen.kt:668` | «Nicht aufteilen» 115 × 32 dp. | 48 dp hoch. | BL-066 | aus altem Audit, unbestätigt |
| T-28 | Minor | `screens/EditBookingScreen.kt:654` | «Auf zweite Kategorie aufteilen» 320 × 44 dp. | 48 dp hoch. | BL-066 | aus altem Audit, unbestätigt |
| T-29 | Minor | `screens/SettingsScreen.kt:189` | Einstellungen, Bitcoin-Erinnerung: sieben Tageskreise je 40 × 40 dp nebeneinander. | 48 dp (7 × 48 = 336 passt gerade in 352). | BL-066 | aus altem Audit, unbestätigt |
| T-30 | Minor | `screens/CategoriesScreen.kt:532` | Kategorie, Symbolauswahl: Felder 40 × 40 dp mit 8 dp Abstand (Antippen in Zeile 507). | 48 dp grosse Felder. | BL-066 | aus altem Audit, unbestätigt |
| T-31 | Minor | `screens/CategoriesScreen.kt:492` | Kategorie: Zeile «Symbol … Ändern» genau 48 dp hoch, aber nur dank des Symbolfelds; Höhe nicht festgelegt. | `heightIn(min = 48.dp)` setzen. | BL-066 | aus altem Audit, unbestätigt |
| R-01 | Minor | `screens/OverviewScreen.kt:154` | Übersicht, Hauptzahl: Ecke fest als `8.dp`. | `Radius.chip`. | BL-092 | aus altem Audit, unbestätigt |
| R-02 | Minor | `screens/OverviewScreen.kt:199` | Übersicht, goldene Zeile: Ecke fest als `8.dp`. | `Radius.chip`. | BL-092 | aus altem Audit, unbestätigt |
| R-03 | Minor | `screens/OverviewScreen.kt:340` | Übersicht, Warnzeile: Ecke fest als `8.dp`. | `Radius.chip`. | BL-092 | aus altem Audit, unbestätigt |
| R-04 | Minor | `screens/OverviewScreen.kt:353` | Übersicht, Vermögen: Ecke fest als `8.dp`. | `Radius.chip`. | BL-092 | aus altem Audit, unbestätigt |
| R-05 | Minor | `screens/SavingsScreen.kt:177` | Lohnmonat, Hauptzahl: Ecke fest als `8.dp`. | `Radius.chip`. | BL-092 | aus altem Audit, unbestätigt |
| R-06 | Minor | `screens/SavingsScreen.kt:226` | Lohnmonat, aus Sparzielen: Ecke fest als `8.dp`. | `Radius.chip`. | BL-092 | aus altem Audit, unbestätigt |
| R-07 | Minor | `screens/SavingsScreen.kt:528` | Lohnmonat, kleine Zahlen: Ecke fest als `8.dp`. | `Radius.chip`. | BL-092 | aus altem Audit, unbestätigt |
| R-08 | Minor | `screens/SavingsScreen.kt:642` | Vermögen, Aufteilung: Ecke fest als `8.dp`. | `Radius.chip`. | BL-092 | aus altem Audit, unbestätigt |
| R-09 | Minor | `screens/Common.kt:209` | Monatswechsel: Ecke fest als `8.dp`. | `Radius.chip`. | BL-092 | aus altem Audit, unbestätigt |
| R-10 | Minor | `screens/Common.kt:270` | Monatsauswahl: Ecke fest als `8.dp`. | `Radius.chip`. | BL-092 | aus altem Audit, unbestätigt |
| R-11 | Minor | `screens/BookingsScreen.kt:190` | Buchungen, Hauptzahl: Ecke fest als `8.dp`. | `Radius.chip`. | BL-092 | aus altem Audit, unbestätigt |
| R-12 | Minor | `screens/BookingsScreen.kt:195` | Buchungen, Einnahmen/Bitcoin: Ecke fest als `8.dp`. | `Radius.chip`. | BL-092 | aus altem Audit, unbestätigt |
| R-13 | Minor | `screens/CategoriesScreen.kt:271` | Budgets vorschlagen: Ecke fest als `8.dp`. | `Radius.chip`. | BL-092 | aus altem Audit, unbestätigt |
| R-14 | Minor | `screens/EditBookingScreen.kt:535` | Favorit, Form: Ecke fest als `12.dp`. | `Radius.field`. | BL-092 | aus altem Audit, unbestätigt |
| R-15 | Minor | `screens/EditBookingScreen.kt:537` | Favorit, Rand: Ecke fest als `12.dp`. | `Radius.field`. | BL-092 | aus altem Audit, unbestätigt |
| R-16 | Minor | `screens/EditBookingScreen.kt:852` | Aufgeteilte Buchung: Ecke fest als `12.dp`. | `Radius.field`. | BL-092 | aus altem Audit, unbestätigt |
| R-17 | Minor | `screens/CategoriesScreen.kt:419` | Kategorie, Schalterzeile: Ecke fest als `12.dp`. | `Radius.field`. | BL-092 | aus altem Audit, unbestätigt |
| R-18 | Minor | `screens/CategoriesScreen.kt:492` | Kategorie, Symbolzeile: Ecke fest als `12.dp`. | `Radius.field`. | BL-092 | aus altem Audit, unbestätigt |
| R-19 | Minor | `screens/CategoriesScreen.kt:507` | Symbolauswahl, Tippfläche: Ecke fest als `12.dp`. | `Radius.field`. | BL-092 | aus altem Audit, unbestätigt |
| R-20 | Minor | `screens/CategoriesScreen.kt:532` | Symbolfeld: Ecke fest als `12.dp`. | `Radius.field`. | BL-092 | aus altem Audit, unbestätigt |
| R-21 | Minor | `screens/CategoriesScreen.kt:533` | Symbolfeld, Rand: Ecke fest als `12.dp`. | `Radius.field`. | BL-092 | aus altem Audit, unbestätigt |
| R-22 | Minor | `screens/CategoriesScreen.kt:227` | Zeile unter «Noch zu verteilen»: Ecke 6 dp, diesen Wert gibt es im Design-System nicht. | `Radius.chip`. | BL-092 | aus altem Audit, unbestätigt |
| R-23 | Minor | `screens/SavingsScreen.kt:631` | Vermögen, geteilter Balken: Ecke 4 dp fest (halbe Balkenhöhe). | `CircleShape`, wie der Balken in `Charts.kt:89`. | BL-092 | aus altem Audit, unbestätigt |
| R-24 | Minor | `screens/LockScreen.kt:82` | Sperrbildschirm, Strich: Ecke 1 dp fest. | `CircleShape`. | BL-092 | aus altem Audit, unbestätigt |
| R-25 | Minor | `screens/LockScreen.kt:102` | Sperrbildschirm, Knopf: Ecke in Prozent fest. | Normaler `Button`, siehe E-08. | BL-071 | aus altem Audit, unbestätigt |
| P-01 | Minor | `screens/OverviewScreen.kt:158` | Übersicht, «Frei bis zum Lohn»: 14 dp gross, 2 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-02 | Minor | `screens/OverviewScreen.kt:209` | Übersicht, goldene Zeile: 14 dp gross, 2 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-03 | Minor | `screens/OverviewScreen.kt:345` | Übersicht, Warnzeile: 14 dp gross, 2 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-04 | Minor | `screens/OverviewScreen.kt:359` | Übersicht, Vermögen: 14 dp gross, 2 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-05 | Minor | `screens/OverviewScreen.kt:708` | Jahresrückblick: 14 dp gross, 6 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-06 | Minor | `screens/OverviewScreen.kt:749` | Fixkosten ohne Termin fehlen: 14 dp gross, 6 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-07 | Minor | `screens/OverviewScreen.kt:437` | Karte Konten, einzelne Kachel: 16 dp gross, 0 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-08 | Minor | `screens/SavingsScreen.kt:181` | Lohnmonat, Hauptzahl: 14 dp gross, 2 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-09 | Minor | `screens/SavingsScreen.kt:228` | Aus Sparzielen bezahlt: 14 dp gross, 6 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-10 | Minor | `screens/BookingsScreen.kt:225` | Buchungen, kommende Monate: 14 dp gross, 2 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-11 | Minor | `screens/YearScreen.kt:342` | Buchungen ansehen: 14 dp gross, 6 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-12 | Minor | `screens/AnalysisScreen.kt:140` | Auswertung, Vergleich: 14 dp gross, 6 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-13 | Minor | `screens/Common.kt:403` | Rechnungen und Wertzeilen: 14 dp gross, 6 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-14 | Minor | `screens/Charts.kt:95` | Auswertung, Rangliste: 14 dp gross, 10 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-15 | Minor | `screens/Charts.kt:266` | Auswertung, Legende: 12 dp gross, 4 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-16 | Minor | `screens/CategoriesScreen.kt:349` | Kategorien, Zeile: 14 dp gross, 8 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-17 | Minor | `screens/CategoriesScreen.kt:217` | Budgets vorschlagen: 16 dp gross, 0 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-18 | Minor | `components/Form.kt:398` | Betragsfeld, Währung: 12 dp gross, 6 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-19 | Minor | `screens/SettingsScreen.kt:400` | Einstellungen, Zeilen: 16 dp gross, 0 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-20 | Minor | `screens/OccasionScreens.kt:162` | Anlass: 16 dp gross, 0 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-21 | Minor | `screens/ProjectionScreen.kt:221` | In «Mein Plan» ändern: 16 dp gross, 0 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| P-22 | Minor | `screens/ProjectionScreen.kt:181` | Sparprojektion, Jahre: 16 dp gross, 8 dp Abstand. | Gemeinsamer Baustein. | BL-090 | aus altem Audit, unbestätigt |
| B-01 | Minor | `screens/CategoriesScreen.kt:318` | Kategorienliste nutzt eine rohe `Card` statt `AppCard`. | `AppCard`. | BL-091 | aus altem Audit, unbestätigt |
| B-02 | Minor | `screens/SettingsScreen.kt:214` | Einstellungen, Datensicherung: rohe `Card`, direkt darunter (Zeile 261) `AppCard`. | `AppCard`. | BL-091 | aus altem Audit, unbestätigt |
| B-03 | Minor | `screens/SettingsScreen.kt:293` | Einstellungen, Über die App: rohe `Card`. | `AppCard`. | BL-091 | aus altem Audit, unbestätigt |
| B-04 | Minor | `screens/SavingsScreen.kt:271` | Lohnmonat, Budgetkarte: rohe `Card`. | `AppCard`. | BL-091 | aus altem Audit, unbestätigt |
| B-05 | Minor | `screens/SavingsScreen.kt:491` | Diagrammkarte (`ChartCard`): rohe `Card`. | `AppCard`. | BL-091 | aus altem Audit, unbestätigt |
| B-06 | Minor | `screens/SavingsScreen.kt:672` | Lohnmonat, Fixkosten: rohe `Card`. | `AppCard`. | BL-091 | aus altem Audit, unbestätigt |
| B-07 | Minor | `screens/Goals.kt:222` | Sparziel, «Bezahlen»: `FilledTonalButton` statt `SecondaryButton`. | `SecondaryButton`. | BL-089 | aus altem Audit, unbestätigt |
| B-08 | Minor | `screens/Goals.kt:223` | Sparziel, «Abheben»: ebenso. | `SecondaryButton`. | BL-089 | aus altem Audit, unbestätigt |
| B-09 | Minor | `screens/OverviewScreen.kt:625` | Übersicht, «Buchen» unter «Fällig»: ebenso. | `SecondaryButton` mit kleiner Variante. | BL-089 | aus altem Audit, unbestätigt |
| B-10 | Minor | `screens/SavingsScreen.kt:740` | Lohnmonat, «Buchen»: ebenso. | Kleine Variante von `SecondaryButton`. | BL-089 | aus altem Audit, unbestätigt |
| B-11 | Minor | `screens/SavingsScreen.kt:754` | Lohnmonat, «Betrag übernehmen»: ebenso. | Kleine Variante von `SecondaryButton`. | BL-089 | aus altem Audit, unbestätigt |
| B-12 | Minor | `screens/SavingsScreen.kt:757` | Lohnmonat, «Nein»: ebenso. | Kleine Variante von `SecondaryButton`. | BL-089 | aus altem Audit, unbestätigt |
| B-13 | Minor | `screens/ProjectionScreen.kt:405` | Sparprojektion, «Zurücksetzen auf «wie heute»»: roher `TextButton` als Aktion am Ende einer Karte. | `FormAction`. | BL-089 | aus altem Audit, unbestätigt |
| B-14 | Minor | `screens/SettingsScreen.kt:445` | Einstellungen, Mitteilungen: roher `TextButton`. | `SecondaryButton` oder `FormAction`. | BL-089 | aus altem Audit, unbestätigt |
| B-15 | Minor | `screens/EditBookingScreen.kt:586` | Bitcoin-Kauf, Menge aus Kurs übernehmen: roher `TextButton`. | `FormAction`. | BL-089 | aus altem Audit, unbestätigt |
| B-16 | Minor | `screens/SetupScreen.kt:201` | Einrichtung, «Zurück»: roher `TextButton`. | `FormDismiss` neben «Weiter», wie in den Masken. | BL-089 | aus altem Audit, unbestätigt |
| B-17 | Minor | `screens/SetupScreen.kt:202` | Einrichtung, «Überspringen»: roher `TextButton`. | Wie eben. | BL-089 | aus altem Audit, unbestätigt |
| B-18 | Minor | `screens/SettingsScreen.kt:478` | Mitteilungen, «Uhrzeit»: einziges Android-Aufklappmenü der App. Sonst öffnet jede Auswahl ein Fenster von unten. | `InputSheet` mit den acht Uhrzeiten. | BL-089 | aus altem Audit, unbestätigt |
| B-19 | Minor | `screens/FixedDetailScreen.kt:94` | Fixkost, «Buchen» unten: 48 dp hoch, die Hauptknöpfe in Masken 52 dp (`Form.kt:478`). | 52 dp. | BL-089 | aus altem Audit, unbestätigt |
| B-20 | Minor | `screens/SettingsScreen.kt:231` | Einstellungen, «Daten sichern»: 48 statt 52 dp. | 52 dp. | BL-089 | aus altem Audit, unbestätigt |
| B-21 | Minor | `screens/SettingsScreen.kt:235` | Einstellungen, «Sicherung wiederherstellen»: 48 statt 52 dp. | 52 dp. | BL-089 | aus altem Audit, unbestätigt |
| B-22 | Minor | `screens/SettingsScreen.kt:256` | Einstellungen, «Passwort ändern»: 40 dp, die Knöpfe derselben Karte 48 dp. | Gleiche Höhe. | BL-089 | aus altem Audit, unbestätigt |
| B-23 | Minor | `screens/SettingsScreen.kt:269` | Einstellungen, «Ordner wählen»: 48 statt 52 dp. | 52 dp. | BL-089 | aus altem Audit, unbestätigt |
| B-24 | Minor | `screens/SetupScreen.kt:179` | Einrichtung, «Ordner wählen»: 48 dp, die Knöpfe darunter 52 dp. | 52 dp. | BL-089 | aus altem Audit, unbestätigt |
| B-25 | Minor | `screens/ProjectionScreen.kt:115` | Sparprojektion, «Monatslohn eintragen»: 48 statt 52 dp. | 52 dp. | BL-089 | aus altem Audit, unbestätigt |
| B-26 | Minor | `screens/Common.kt:259` | «Monat wählen»: «Schliessen» ist der kräftige Hauptknopf, obwohl er nichts bestätigt. | Überall der helle Zweitknopf (`FormDismiss`). | BL-089 | aus altem Audit, unbestätigt |
| B-27 | Minor | `screens/Common.kt:292` | Monat ohne Jahr wählen: ebenso. | `FormDismiss`. | BL-089 | aus altem Audit, unbestätigt |
| B-28 | Minor | `screens/Common.kt:311` | Tag wählen (Lohntag): ebenso. | `FormDismiss`. | BL-089 | aus altem Audit, unbestätigt |
| B-29 | Minor | `screens/SettingsScreen.kt:385` | «Stand vor SpendSense»: ebenso. In der Währungsauswahl (`CurrencySheets.kt:54`) und Fixkost-Auswahl (`EditBookingScreen.kt:906`) ist «Schliessen» dagegen hell. | `FormDismiss`. | BL-089 | aus altem Audit, unbestätigt |
| B-30 | Minor | `screens/ProjectionScreen.kt:179` | Sparprojektion, Jahre: eigener drehender Pfeil statt `FoldChevron`. | `FoldChevron`. | BL-090 | aus altem Audit, unbestätigt |
| B-31 | Minor | `screens/SavingsScreen.kt:182` | Lohnmonat, Hauptzahl: eigener drehender Pfeil statt `FoldChevron`. | `FoldChevron` mit Farbe für den Kopf. | BL-090 | aus altem Audit, unbestätigt |
| B-32 | Minor | `screens/OverviewScreen.kt:159` | Übersicht, Hauptzahl: ebenso. | `FoldChevron` mit Farbe für den Kopf. | BL-090 | aus altem Audit, unbestätigt |
| B-33 | Minor | `screens/Common.kt:380` | Rechnungszeilen: eigener Klapp-Pfeil (`CalcChevron`) statt `FoldChevron`. | `FoldChevron`. | BL-090 | aus altem Audit, unbestätigt |
| B-34 | Minor | `screens/EditBookingScreen.kt:531` | Favoriten: dynamische Liste ohne `key`. Beim Entfernen eines Favoriten kann der falsche kurz aufleuchten. | `items(favorites, key = { it.id })` oder gleichwertig. | BL-094 | aus altem Audit, unbestätigt |
| B-35 | Minor | `screens/SavingsScreen.kt:310` | Monatsbudgets: Zeilen mit eigenem Zustand (wachsender Balken) ohne `key`. Regel in `CLAUDE.md`: «Listen mit Zustand pro Zeile immer mit `key`». | `key(c.id) { … }`. | BL-094 | aus altem Audit, unbestätigt |
| B-36 | Minor | `screens/SavingsScreen.kt:323` | Jahresbudgets: ebenso ohne `key`. | `key(c.id) { … }`. | BL-094 | aus altem Audit, unbestätigt |
| B-37 | Minor | `screens/SavingsScreen.kt:346` | Anlässe mit Budgetbalken: ebenso ohne `key`. | `key(o.id) { … }`. | BL-094 | aus altem Audit, unbestätigt |
| B-38 | Minor | `screens/Common.kt:41` | `ScreenTitle` wird nirgends mehr benutzt. | Entfernen. | BL-095 | aus altem Audit, unbestätigt |
| B-39 | Minor | `screens/Charts.kt:58` | Farbliste mit sieben Farben, benutzt werden nur Nr. 1 und 3 (Zeilen 119, 120, 185). Darin steckt auch ein ungenutztes Gold, das gegen die Goldregel wäre. | Zwei benannte Farben in die Tokens, Rest entfernen. | BL-093 | aus altem Audit, unbestätigt |
| B-40 | Minor | `screens/YearScreen.kt:277` | Kommentar spricht von einem goldenen Strich, den es nicht mehr gibt. | Kommentar anpassen. | BL-095 | aus altem Audit, unbestätigt |
| C-01 | Minor | `theme/Type.kt:27` | Gleich breite Ziffern gelten für jeden Text. In Inter wird dadurch auch der Bindestrich breit: «Bitcoin - Kauf», «App - Sperre», «Bank - App», «US - Dollar» sehen aus wie mit Leerschlägen. | `tnum` nur für Beträge. | BL-087 | aus altem Audit, unbestätigt |
| C-02 | Minor | `screens/SettingsScreen.kt:103` | Einstellungen: «App-Sperre» in der grösseren, fetten Schrift, «Stand vor SpendSense» und «Mein Plan» (Zeile 396) in der normalen. | Eine Schrift für alle Zeilentitel. | BL-087 | aus altem Audit, unbestätigt |
| C-03 | Minor | `screens/SettingsScreen.kt:500` | Einstellungen: «Mitteilungen» fett, die Schalter darunter normal. | Wie eben. | BL-087 | aus altem Audit, unbestätigt |
| C-04 | Minor | `screens/SavingsScreen.kt:476` | Dieselben Links «Mein Plan» und «Kategorien und Budgets» sind unter Vermögen fett, in den Einstellungen normal. | Eine Schrift. | BL-087 | aus altem Audit, unbestätigt |
| C-05 | Minor | `screens/OverviewScreen.kt:165` | Hauptzahl auf der Übersicht in der grössten Stufe, … | Eine Grösse für alle vier Bereiche oder bewusst festhalten. | BL-087 | aus altem Audit, unbestätigt |
| C-06 | Minor | `screens/OverviewScreen.kt:192` | … ebenso ohne Lohntag, … | Wie eben. | BL-087 | aus altem Audit, unbestätigt |
| C-07 | Minor | `screens/SavingsScreen.kt:381` | … ebenso unter Vermögen, … | Wie eben. | BL-087 | aus altem Audit, unbestätigt |
| C-08 | Minor | `screens/SavingsScreen.kt:186` | … im Lohnmonat aber eine Stufe kleiner, … | Wie eben. | BL-087 | aus altem Audit, unbestätigt |
| C-09 | Minor | `screens/BookingsScreen.kt:193` | … ebenso unter Buchungen. Beim Wechsel zwischen den Bereichen springt die Zahl. | Wie eben. | BL-087 | aus altem Audit, unbestätigt |
| C-10 | Minor | `screens/EditBookingScreen.kt:500` | Steht im Betragsfeld etwas Unlesbares, meldet die App «Betrag fehlt», obwohl etwas dasteht. | «Ungültiger Betrag», wie in den anderen Fenstern. | BL-082 | aus altem Audit, unbestätigt |
| C-11 | Minor | `screens/SavingsScreen.kt:369` | Der Link sagt «Geschäft», der Umschalter auf der Seite «Zahlung an» (`AnalysisScreen.kt:113`). | Überall «Zahlung an». | BL-032 | aus altem Audit, unbestätigt |
| C-12 | Minor | `screens/ProjectionScreen.kt:107` | «Trage zuerst deinen Monatslohn ein» hier, … | Eine Form. | BL-079 | aus altem Audit, unbestätigt |
| C-13 | Minor | `screens/PlanScreen.kt:78` | … «Trag zuerst deinen Monatslohn ein» dort. | Eine Form. | BL-079 | aus altem Audit, unbestätigt |
| C-14 | Minor | `screens/SavingsScreen.kt:716` | Fixkosten im Lohnmonat: «Bezahlt am … · Details» mit Punkt aneinandergereiht. Erlaubt ist das nur in der zweiten Zeile einer Buchung. | Eigene Zeile. | BL-084 | aus altem Audit, unbestätigt |
| C-15 | Minor | `screens/MonthBookings.kt:352` | Kategorie, Fixkosten: «Monatlich · Details» mit Punkt aneinandergereiht. | Eigene Zeile. | BL-084 | aus altem Audit, unbestätigt |
| C-16 | Minor | `screens/BookingFilter.kt:166` | Suche: «Filter · 2» mit Punkt. | «Filter (2)». | BL-084 | aus altem Audit, unbestätigt |
| C-17 | Minor | `screens/OverviewScreen.kt:563` | Übersicht, «Fällig»: Datum und Details auf einer Zeile verbunden. Grenzfall, weil die Zeile wie eine Buchung aussieht. | Als Ausnahme festhalten oder trennen. | BL-084 | aus altem Audit, unbestätigt |
| C-18 | Minor | `screens/MonthBookings.kt:339` | Kategorie, Monatsliste: Beträge mit «CHF», in allen anderen Listen ohne. | Ohne «CHF». | BL-085 | aus altem Audit, unbestätigt |
| C-19 | Minor | `screens/BackupPassword.kt:42` | Passwort setzen: Einleitung in der Hauptfarbe, in allen anderen Fenstern grau. | Grau (`onSurfaceVariant`). | BL-088 | aus altem Audit, unbestätigt |
| C-20 | Minor | `screens/BackupPassword.kt:72` | Passwort eingeben: ebenso. | Grau. | BL-088 | aus altem Audit, unbestätigt |
| C-21 | Minor | `screens/RepaymentsScreen.kt:67` | Leere Seite ohne Erklärzeile, nur ein Titel. Der Baustein lässt trotzdem Platz für die zweite Zeile. | `EmptyState` ohne zweiten Text erlauben. | BL-045 | aus altem Audit, unbestätigt |
| C-22 | Minor | `screens/SavingsAccountScreen.kt:59` | «Kein Sparkonto»: ebenso. | Wie eben. | BL-045 | aus altem Audit, unbestätigt |
| C-23 | Minor | `screens/OccasionScreens.kt:115` | «Anlass gelöscht»: ebenso. | Wie eben. | BL-045 | aus altem Audit, unbestätigt |
| C-24 | Minor | `screens/BookingsScreen.kt:157` | Suche und Filter: Die Summe steht als «+CHF 12'362.53», im Minus als «CHF -1'721.20». Das Vorzeichen wechselt den Platz, in Listen steht es direkt vor der Zahl. | Immer direkt vor der Zahl: «CHF +12'362.53». | BL-085 | aus altem Audit, unbestätigt |
| C-25 | Minor | `screens/ProjectionScreen.kt:131` | Komma fehlt: «mehr aus als du verdienst». | «mehr aus, als du verdienst». | BL-080 | aus altem Audit, unbestätigt |
| C-26 | Minor | `screens/OverviewScreen.kt:669` | «Gespart in 2026» und «Mehr ausgegeben in 2026» sind Englisch gedacht. Auf der Jahresübersicht steht richtig «Gespart im Jahr 2026». | «im Jahr 2026» oder ohne «in». | BL-080 | aus altem Audit, unbestätigt |
| C-27 | Minor | `screens/YearScreen.kt:192` | Dieselbe Zahl heisst je nach Lage «Gespart im Jahr 2026», «Bisher gespart 2026» und «Gespart 2026, voraussichtlich». | Eine Bauart. | BL-080 | aus altem Audit, unbestätigt |
| C-28 | Minor | `BudgetApp.kt:679` | Meldung nach einer missglückten Sicherung aus der Ersteinrichtung: «Die Einrichtung findest du danach unter Zahnrad → Sicherung wiederherstellen.» Dort liegt nicht die Einrichtung, sondern nur das Einlesen. | «Eine Sicherung kannst du später in den Einstellungen einlesen.». | BL-049 | aus altem Audit, unbestätigt |
| C-29 | Minor | `screens/SetupScreen.kt:182` | Pfeil im Text als Wegbeschreibung. | «Fixkosten später in «Mein Plan» eintragen.». | BL-080 | aus altem Audit, unbestätigt |
| C-30 | Minor | `app/src/main/java/ch/privat/budget/notify/Reminders.kt:60` | Mitteilung: «Zum Erfassen antippen.» ist eine Tipp-Anleitung, gegen die Regel. Es ist die einzige in der App. | «Bereit zum Erfassen.» oder weglassen. | BL-081 | aus altem Audit, unbestätigt |
| C-31 | Minor | `screens/BookingsScreen.kt:311` | Suchfeld «Bezeichnung oder Betrag»: Die Felder heissen seit dem 28.12.2026 «Zahlung an» und «Wofür», eine «Bezeichnung» gibt es bei Ausgaben nicht mehr. | «Text oder Betrag». | BL-032 | aus altem Audit, unbestätigt |
| C-32 | Minor | `screens/OccasionScreens.kt:79` | Anlass: ebenso «mit diesem Wort in der Bezeichnung». | «mit diesem Wort in «Zahlung an» oder «Wofür»». | BL-032 | aus altem Audit, unbestätigt |
| C-33 | Minor | `screens/OccasionScreens.kt:139` | Leerer Anlass: «Bezeichnung mit «…» im Zeitraum» ist zudem kein verständlicher Satz. | «Keine Buchung mit «…» in diesem Zeitraum». | BL-032 | aus altem Audit, unbestätigt |
| C-34 | Minor | `screens/AnalysisScreen.kt:88` | Auswertung nach «Zahlung an»: Rest heisst «Ohne Bezeichnung». | «Ohne «Zahlung an»». | BL-032 | aus altem Audit, unbestätigt |
| C-35 | Minor | `screens/MonthBookings.kt:92` | Titel der Liste dazu: ebenso. | Wie eben. | BL-032 | aus altem Audit, unbestätigt |
| C-36 | Minor | `screens/EditBookingScreen.kt:524` | Zweitknopf «Und nächste» sagt nicht, dass er speichert. Englisch steht «Save and next». | «Speichern, nächste» oder «Noch eine». | BL-082 | aus altem Audit, unbestätigt |
| C-37 | Minor | `screens/Goals.kt:109` | Drei Wörter für dasselbe Ende eines Sparziels: «eingelöst» in der Liste, … | Ein Wort, z. B. «abgeschlossen». | BL-077 | aus altem Audit, unbestätigt |
| C-38 | Minor | `screens/Goals.kt:144` | … «Eingelöst» als Stand, … | Wie eben. | BL-077 | aus altem Audit, unbestätigt |
| C-39 | Minor | `screens/Goals.kt:300` | … «Ziel abschliessen» als Knopf … | Wie eben. | BL-077 | aus altem Audit, unbestätigt |
| C-40 | Minor | `BudgetViewModel.kt:1595` | … und «abgeschlossen» in der Meldung. Auf Spanisch gemischt «cumplida» und «cerrada». | Wie eben. | BL-077 | aus altem Audit, unbestätigt |
| C-41 | Minor | `screens/PlanScreen.kt:206` | Der Zielbetrag pro Monat heisst in Mein Plan «Sparziel pro Monat», … | Überall «Sparziel pro Monat», damit es sich von den Sparzielen (Ferien usw.) abhebt. | BL-078 | aus altem Audit, unbestätigt |
| C-42 | Minor | `screens/CategoriesScreen.kt:200` | … unter Kategorien und Budgets «Monats-Sparziel», … | Wie eben. | BL-078 | aus altem Audit, unbestätigt |
| C-43 | Minor | `screens/OverviewScreen.kt:728` | … in «Frei bis zum Lohn» «Monats-Sparziel, noch offen», … | Wie eben. | BL-078 | aus altem Audit, unbestätigt |
| C-44 | Minor | `screens/SavingsScreen.kt:207` | … im Lohnmonat nur «Ziel». | Wie eben. | BL-078 | aus altem Audit, unbestätigt |
| C-45 | Minor | `screens/PlanScreen.kt:96` | «13. Lohn» in der Zeile, sonst überall «13. Monatslohn» (auch die Kategorie). | Einheitlich «13. Monatslohn», falls die Breite reicht. | BL-079 | aus altem Audit, unbestätigt |
| C-46 | Minor | `screens/PlanScreen.kt:97` | Ebenso bei der Änderung ab einem Monat. | Wie eben. | BL-079 | aus altem Audit, unbestätigt |
| C-47 | Minor | `screens/SetupScreen.kt:139` | Derselbe Kontostand: «laut E-Banking» bei der Einrichtung, … | Ein Ausdruck, z. B. «laut Bank». | BL-079 | aus altem Audit, unbestätigt |
| C-48 | Minor | `screens/BalanceDialog.kt:87` | … «laut Bank-App» beim Abgleichen, … | Wie eben. | BL-079 | aus altem Audit, unbestätigt |
| C-49 | Minor | `screens/SavingsAccountScreen.kt:126` | … «laut Bank» beim Sparkonto. | Wie eben. | BL-079 | aus altem Audit, unbestätigt |
| C-50 | Minor | `screens/AnalysisScreen.kt:84` | «ohne Budget» hier, «kein Budget» unter Kategorien (`screens/CategoriesScreen.kt:314`). | Ein Ausdruck. | BL-079 | aus altem Audit, unbestätigt |
| C-51 | Minor | `screens/CategoriesScreen.kt:314` | Kategorien: «/ Mt.» neben dem Budget. Daneben steht auf anderen Zeilen ausgeschrieben «pro Monat», «/ Jahr» ist nicht gekürzt. | «/ Monat», falls die Breite reicht. | BL-079 | aus altem Audit, unbestätigt |
| C-52 | Minor | `screens/CategoriesScreen.kt:342` | Kategorien: «Fixkosten … / Mt.». Daneben steht auf anderen Zeilen ausgeschrieben «pro Monat», «/ Jahr» ist nicht gekürzt. | «/ Monat», falls die Breite reicht. | BL-079 | aus altem Audit, unbestätigt |
| C-53 | Minor | `screens/CategoriesScreen.kt:487` | Budget ändern: «/ Mt.» beim bisherigen Betrag. Daneben steht auf anderen Zeilen ausgeschrieben «pro Monat», «/ Jahr» ist nicht gekürzt. | «/ Monat», falls die Breite reicht. | BL-079 | aus altem Audit, unbestätigt |
| C-54 | Minor | `screens/SavingsScreen.kt:416` | Vermögen, «Mein Plan»: «/ Mt.». Daneben steht auf anderen Zeilen ausgeschrieben «pro Monat», «/ Jahr» ist nicht gekürzt. | «/ Monat», falls die Breite reicht. | BL-079 | aus altem Audit, unbestätigt |
| C-55 | Minor | `screens/PlanScreen.kt:196` | Mein Plan, Sparplan: «/ Mt.». Daneben steht auf anderen Zeilen ausgeschrieben «pro Monat», «/ Jahr» ist nicht gekürzt. | «/ Monat», falls die Breite reicht. | BL-079 | aus altem Audit, unbestätigt |
| C-56 | Minor | `screens/YearScreen.kt:218` | Warnkarte: «Gleichmässig verteilt. Termin in Mein Plan eintragen» endet ohne Punkt, der erste Satz hat einen. | Punkt oder zweite Zeile als Knopf. | BL-080 | aus altem Audit, unbestätigt |
| C-57 | Minor | `screens/YearScreen.kt:227` | Warnkarte: «… Budget entfernen» ohne Punkt, wirkt wie ein abgebrochener Satz. | Wie eben. | BL-080 | aus altem Audit, unbestätigt |
| C-58 | Minor | `screens/YearScreen.kt:228` | Dieselbe Karte bei mehreren Kategorien. | Wie eben. | BL-080 | aus altem Audit, unbestätigt |
| C-59 | Minor | `screens/YearScreen.kt:236` | Warnkarte: «… Mein Plan öffnen» ohne Punkt. | Wie eben. | BL-080 | aus altem Audit, unbestätigt |
| C-60 | Minor | `screens/OverviewScreen.kt:193` | «Lohntag in Mein Plan eintragen»: Mein Plan ohne «», in anderen Hinweisen mit. | Einheitlich mit «». | BL-080 | aus altem Audit, unbestätigt |
| C-61 | Minor | `BudgetViewModel.kt:1233` | «Sicherungs-Passwort» mit Bindestrich, im Deutschen ein Wort. | «Passwort der Sicherung». | BL-080 | aus altem Audit, unbestätigt |
| C-62 | Minor | `screens/SettingsScreen.kt:339` | «Passwort-Schutz» ebenso. | «Passwortschutz». | BL-080 | aus altem Audit, unbestätigt |
| C-63 | Minor | `screens/BitcoinScreen.kt:113` | Die Bitcoin-Seite zeigt Gewinn und Durchschnittspreis, sagt aber nirgends, dass Gebühren nicht eingerechnet sind. Mein Plan, Projektion, Jahresübersicht und Budgets haben dafür «So wird gerechnet». | «So wird gerechnet» am Seitenende. | BL-083 | aus altem Audit, unbestätigt |
| Q-01 | Major | `screens/BitpandaKeyDialog.kt:56` | Das Feld für den Bitpanda-Schlüssel heisst auf Englisch «Spanner» und auf Spanisch «Llave de tuercas», also Schraubenschlüssel. Das Feld und das Kategorie-Symbol teilen sich denselben Eintrag (`app/src/main/java/ch/privat/budget/util/Texts.kt:218`). | Eigener Text, z. B. «Bitpanda-Schlüssel» / «API key» / «Clave API». | BL-027 | aus altem Audit, unbestätigt |
| Q-02 | Minor | `CategoryIcons.kt:42` | Gegenstück dazu: Das Symbol heisst «Schlüssel», gezeigt wird ein Schraubenschlüssel. Auf Deutsch ist das zweideutig. | Beschriftung «Schraubenschlüssel». | BL-027 | aus altem Audit, unbestätigt |
| Q-03 | Minor | `screens/OverviewScreen.kt:171` | Spanisch am Tag vor dem Lohn: «faltan 1 día». Richtig ist «falta 1 día», das Verb steht fest im ersten Satzteil. | Zwei ganze Sätze, für 1 Tag und für mehrere. | BL-028 | aus altem Audit, unbestätigt |
| Q-04 | Minor | `components/Form.kt:284` | Spanisch: «Todo» für alle Kategorien. Richtig ist «Todas». | Eigener Eintrag je Stelle. | BL-028 | aus altem Audit, unbestätigt |
| Q-05 | Minor | `screens/OverviewScreen.kt:317` | Spanisch: «Todo» neben «Letzte Bewegungen». Richtig ist «Todos». | Eigener Eintrag je Stelle. | BL-028 | aus altem Audit, unbestätigt |
| Q-06 | Minor | `screens/BookingFilter.kt:58` | Spanisch: Filter «Todo» neben «Gastos» und «Ingresos». Verständlich, aber «Todos» passt zur Reihe. | Eigener Eintrag je Stelle. | BL-028 | aus altem Audit, unbestätigt |
| Q-07 | Minor | `screens/EditBookingScreen.kt:713` | Spanisch: Bei «Gasto fijo» steht «Ninguna». Das Wort ist männlich, richtig ist «Ninguno». | Eigener Eintrag für die Fixkost. | BL-028 | aus altem Audit, unbestätigt |
| Q-08 | Minor | `screens/EditBookingScreen.kt:896` | Dasselbe in der Auswahlliste der Fixkosten. | Eigener Eintrag für die Fixkost. | BL-028 | aus altem Audit, unbestätigt |
| Q-09 | Minor | `screens/OverviewScreen.kt:209` | Alter Name des Bereichs in allen drei Sprachen («Zum Monat», «Go to Month», «Ir a Mes»). Der Bereich heisst «Lohnmonat». Nur als Vorlesetext vorhanden. | «Zum Lohnmonat». | BL-086 | aus altem Audit, unbestätigt |
| Q-10 | Minor | `screens/Common.kt:352` | Einzelne Posten in «Frei bis zum Lohn» und anderen Rechnungen zeigen das Datum immer ohne Jahr. Ende Dezember steht «21. Jan.» statt «21. Jan. 2027», auf derselben Seite schreibt die App das Jahr sonst dazu. | `Dates.dayMonth` benutzen. | BL-086 | aus altem Audit, unbestätigt |
| Q-11 | Minor | `screens/YearScreen.kt:153` | Jahresübersicht: «Voraussichtlich am 21. Jan.» beim Dezember, obwohl das Datum im nächsten Jahr liegt. | `Dates.dayMonth` benutzen. | BL-086 | aus altem Audit, unbestätigt |
| Q-12 | Minor | `screens/YearScreen.kt:160` | Jahresübersicht: «Stand am …» ebenso ohne Jahr, auch wenn ein vergangenes Jahr offen ist. | `Dates.dayMonth` benutzen. | BL-086 | aus altem Audit, unbestätigt |
| Q-13 | Minor | `app/src/main/java/ch/privat/budget/util/PayPeriod.kt:53` | Zeitraum des Lohnmonats immer ohne Jahr («22. Dez. – 21. Jan.»). Der Monat mit Jahr steht darüber, darum nur ein Grenzfall. | Als Ausnahme festhalten oder Jahr am Ende ergänzen. | BL-086 | aus altem Audit, unbestätigt |
| J-01 | Minor | `screens/OverviewScreen.kt:171` | «bis …, noch 5» + « Tage» + «etwa … pro Tag». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-02 | Minor | `screens/OverviewScreen.kt:182` | Betrag + « unter deinen Rücklagen» / « fehlen bis zum Lohn». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-03 | Minor | `screens/OverviewScreen.kt:504` | «Kurs …» + « (USD …)». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-04 | Minor | `screens/OverviewScreen.kt:515` | Kurszeile + « (offline)». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-05 | Minor | `screens/OverviewScreen.kt:563` | Datum + «Danach noch … weitere». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-06 | Minor | `screens/OverviewScreen.kt:783` | «Sparquote … %» + « (im November … %)». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-07 | Minor | `app/src/main/java/ch/privat/budget/notify/Reminders.kt:52` | «Lohn, 2 Zahlungen» + « und » + «fällig». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-08 | Minor | `BudgetViewModel.kt:1421` | Betrag + « als Einnahme gebucht». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-09 | Minor | `BudgetViewModel.kt:1421` | Betrag + « als Ausgabe gebucht». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-10 | Minor | `BudgetViewModel.kt:1595` | «Sparziel «…» » + «abgeschlossen» / «wieder offen». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-11 | Minor | `BudgetViewModel.kt:1844` | Betrag + « aufs Sparkonto übertragen». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-12 | Minor | `BudgetViewModel.kt:1844` | Betrag + « aufs Lohnkonto übertragen». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-13 | Minor | `screens/BalanceDialog.kt:85` | drei Sätze + «Stand laut Bank-App heute.». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-14 | Minor | `screens/BalanceDialog.kt:86` | «SpendSense zeigt … » + «Stand laut Bank-App heute.». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-15 | Minor | `screens/BitcoinScreen.kt:127` | Titel + «, Verkauf». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-16 | Minor | `screens/CategoriesScreen.kt:314` | Betrag + « / Jahr» / « / Mt.». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-17 | Minor | `screens/CategoriesScreen.kt:487` | Betrag + « / Jahr» / « / Mt.». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-18 | Minor | `screens/Charts.kt:139` | «Bisher gespart » / «Gespart » + Betrag. | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-19 | Minor | `screens/FixedDetailScreen.kt:74` | «Mein Anteil, » + Rhythmus. | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-20 | Minor | `screens/MonthBookings.kt:297` | Vorlesetext aus drei Teilen. | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-21 | Minor | `screens/PlanScreen.kt:84` | «Lohn» + « mit 13. Monatslohn» + « und Bonus». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-22 | Minor | `screens/PlanScreen.kt:96` | «13. Lohn im …» + «, wie Monatslohn». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-23 | Minor | `screens/PlanScreen.kt:158` | «Ab …: …» + « von …». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-24 | Minor | `screens/PlanScreen.kt:194` | «Dauerauftrag am Lohntag» + «Ab …». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-25 | Minor | `screens/ProjectionScreen.kt:120` | «Vermögen …» + «, mit deinen Annahmen». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-26 | Minor | `screens/ProjectionScreen.kt:384` | «Im … . » / «In 5 Jahren. » + Betrag. | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-27 | Minor | `screens/ProjectionScreen.kt:915` | «Am Wochenende: Freitag davor.» + « Diesmal …». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-28 | Minor | `screens/SavingsScreen.kt:179` | «Gespart im …» + «, erwartet». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-29 | Minor | `screens/SavingsScreen.kt:207` | «Ziel …» + « voraussichtlich erreicht» / « erreicht». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-30 | Minor | `screens/SavingsScreen.kt:590` | «Noch …» + « übrig» / « übrig bis Ende Jahr». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-31 | Minor | `screens/SavingsScreen.kt:591` | Zeile darüber + «Fixkosten aus Mein Plan». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-32 | Minor | `screens/SavingsScreen.kt:711` | «Bezahlt » / «Vorerfasst » + «… statt …». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-33 | Minor | `screens/SettingsScreen.kt:202` | «Jeden » + Wochentag. | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| J-34 | Minor | `screens/YearScreen.kt:351` | Name + « (verteilt)». | Ganze Sätze mit Platzhaltern je Fall. | BL-096 | aus altem Audit, unbestätigt |
| K-01 | Minor | `theme/Theme.kt:27` | Fehlerfall in Eingabefenstern: Die Feldbeschriftung wird rot auf hellgrauem Feld, 4.34 (hell). Die eigentliche Meldung darunter steht auf Weiss und ist mit 4.95 gut. | Rot minimal dunkler, z. B. `#A94B33` (4.92 auf dem Feld, 5.61 auf Weiss). | BL-074 | aus altem Audit, unbestätigt |
| K-02 | Minor | `theme/Color.kt:15` | Goldschrift auf hellgrauem Feld 4.43 (hell), auf Weiss 5.06 und Blattgrau 4.68 gut. | Goldschrift nur auf Weiss oder Blattgrau. | BL-074 | aus altem Audit, unbestätigt |
| K-03 | Minor | `theme/Theme.kt:58` | Dunkel: Nebentext auf Tonknopf-Fläche 4.49, praktisch am Richtwert. | Nur beobachten. | BL-103 | aus altem Audit, unbestätigt |
| K-04 | Minor | `screens/Goals.kt:171` | Sparziel: goldener Balken 2.10 auf Weiss und 1.84 auf seiner Spur (hell). Wie weit man ist, erkennt man am Balken schlecht. Der Betrag steht daneben, darum Minor. | Spur etwas dunkler oder feine Kontur in `GoldInk`. | BL-073 | aus altem Audit, unbestätigt |
| K-05 | Minor | `screens/Charts.kt:172` | Auswertung, nicht gewählte Monate mit 45 % Deckkraft: 2.79 hell, 2.97 dunkel. | 60 % Deckkraft. | BL-073 | aus altem Audit, unbestätigt |
| K-06 | Minor | `screens/MonthBookings.kt:314` | Kategorie, nicht gewählte Monate: ebenso 2.79 / 2.97. | 60 % Deckkraft. | BL-073 | aus altem Audit, unbestätigt |
| K-07 | Minor | `screens/SettingsScreen.kt:192` | Einstellungen, Tageskreise: Rand 1.14 auf Weiss, praktisch unsichtbar. Die Tage sehen aus wie loser Text. | Rand `outline` oder graue Füllung. | BL-069 | aus altem Audit, unbestätigt |
| K-08 | Minor | `screens/EditBookingScreen.kt:620` | Erfassen, Vorschläge: Rand der Chips 1.05 auf dem Blatt, praktisch unsichtbar. | Gleiche Form wie die Favoriten darüber. | BL-069 | aus altem Audit, unbestätigt |
| K-09 | Minor | `screens/EditBookingScreen.kt:630` | Erfassen, «Anlass: …»: ebenso. | Wie eben. | BL-069 | aus altem Audit, unbestätigt |
| K-10 | Minor | `screens/ProjectionScreen.kt:903` | Fixkost, Rhythmus: Rand nicht gewählter Chips 1.14 auf Weiss. | Graue Füllung wie die Kategorie-Kacheln. | BL-069 | aus altem Audit, unbestätigt |
| K-11 | Minor | `screens/BookingFilter.kt:241` | Filter, Zeitraum: ebenso 1.14. | Wie eben. | BL-069 | aus altem Audit, unbestätigt |
| K-12 | Minor | `theme/Theme.kt:33` | Allgemeine Randfarbe 1.37 auf Weiss (Favoriten, `EditBookingScreen.kt:537`). Die Schrift darin ist gut lesbar, nur die Form ist schwach. | Graue Füllung statt Rand. | BL-069 | aus altem Audit, unbestätigt |
| K-13 | Minor | `components/Form.kt:411` | Leeres Betragsfeld «0.00»: 3.80 hell, 3.53 dunkel. Für grosse Schrift genügend, der Platzhalter ist aber bewusst schwach. | So lassen. | BL-103 | aus altem Audit, unbestätigt |
| H-01 | Major | `screens/OverviewScreen.kt:343` | Übersicht, Warnzeile: Warnsymbol in Hellgold. Eine Warnung sieht damit aus wie Gespartes, direkt darunter steht «… gespart» ebenfalls in Gold. | Eigene Warnfarbe in den Tokens, z. B. `onHeaderNegative` (7.00). | BL-024 | aus altem Audit, unbestätigt |
| H-02 | Major | `screens/OverviewScreen.kt:344` | Dieselbe Zeile: Warntext in Hellgold. | Wie eben. | BL-024 | aus altem Audit, unbestätigt |
| H-03 | Major | `screens/OverviewScreen.kt:345` | Dieselbe Zeile: Pfeil in Hellgold. | Wie eben. | BL-024 | aus altem Audit, unbestätigt |
| H-04 | Minor | `screens/OverviewScreen.kt:363` | Dieses Hellgold ist als Hex-Wert mitten in der Seite festgelegt. | Entfernen oder in die Tokens. | BL-024 | aus altem Audit, unbestätigt |
| H-05 | Major | `screens/ProjectionScreen.kt:132` | Sparprojektion: Auch «Du gibst … pro Monat mehr aus als du verdienst» steht in Gold. Minus sieht aus wie Gespartes. | Bei Minus `onHeaderNegative`. | BL-025 | aus altem Audit, unbestätigt |
| H-06 | Minor | `screens/ProjectionScreen.kt:134` | Sparprojektion: Zeile «Ab … : …» steht immer in Gold, auch wenn der Betrag negativ ist (aus dem Code, nicht im Bild). | Bei Minus `onHeaderNegative`. | BL-025 | aus altem Audit, unbestätigt |
| H-07 | Minor | `screens/LockScreen.kt:102` | Sperrbildschirm: «Entsperren» als goldener Knopf. Gold ist sonst nur für «+». | Weisser Knopf wie `ProjectionScreen.kt:114`. | BL-071 | aus altem Audit, unbestätigt |
| H-08 | Minor | `screens/Charts.kt:59` | Diagrammfarben dunkel als Hex-Werte in der Seite. | In die Tokens. | BL-093 | aus altem Audit, unbestätigt |
| H-09 | Minor | `screens/Charts.kt:61` | Diagrammfarben hell als Hex-Werte in der Seite. | In die Tokens. | BL-093 | aus altem Audit, unbestätigt |
| H-10 | Minor | `screens/OverviewScreen.kt:673` | Jahresrückblick: «Gespart» in Grün, im Kopf derselben Seite ist Gespartes Gold. | `GoldInk`. | BL-072 | aus altem Audit, unbestätigt |
| H-11 | Minor | `screens/OverviewScreen.kt:777` | Monatsrückblick: ebenso. | `GoldInk`. | BL-072 | aus altem Audit, unbestätigt |
| H-12 | Minor | `screens/YearScreen.kt:303` | Jahresübersicht, Spalte «Gespart»: Grün. | `GoldInk`, oder Grün als Ausnahme festhalten. | BL-072 | aus altem Audit, unbestätigt |
| X-01 | Minor | `components/Form.kt:169` | Umschalter im Kopf. | `Brand.colors.onHeader`. | BL-093 | aus altem Audit, unbestätigt |
| X-02 | Minor | `screens/OverviewScreen.kt:135` | Titel. | `Brand.colors.onHeader`. | BL-093 | aus altem Audit, unbestätigt |
| X-03 | Minor | `screens/OverviewScreen.kt:143` | Auge-Symbol. | `Brand.colors.onHeader`. | BL-093 | aus altem Audit, unbestätigt |
| X-04 | Minor | `screens/OverviewScreen.kt:147` | Einstellungen-Symbol. | `Brand.colors.onHeader`. | BL-093 | aus altem Audit, unbestätigt |
| X-05 | Minor | `screens/OverviewScreen.kt:166` | Hauptzahl. | `Brand.colors.onHeader`. | BL-093 | aus altem Audit, unbestätigt |
| X-06 | Minor | `screens/OverviewScreen.kt:192` | Hauptzahl ohne Lohntag. | `Brand.colors.onHeader`. | BL-093 | aus altem Audit, unbestätigt |
| X-07 | Minor | `screens/OverviewScreen.kt:358` | Vermögen. | `Brand.colors.onHeader`. | BL-093 | aus altem Audit, unbestätigt |
| X-08 | Minor | `screens/SavingsScreen.kt:186` | Lohnmonat, Hauptzahl. | `Brand.colors.onHeader`. | BL-093 | aus altem Audit, unbestätigt |
| X-09 | Minor | `screens/SavingsScreen.kt:193` | Sparquote, 80 % Weiss. | `onHeaderMuted`. | BL-093 | aus altem Audit, unbestätigt |
| X-10 | Minor | `screens/SavingsScreen.kt:213` | Sparziel, 80 % Weiss. | `onHeaderMuted`. | BL-093 | aus altem Audit, unbestätigt |
| X-11 | Minor | `screens/SavingsScreen.kt:227` | Aus Sparzielen, 80 % Weiss. | `onHeaderMuted`. | BL-093 | aus altem Audit, unbestätigt |
| X-12 | Minor | `screens/SavingsScreen.kt:228` | Pfeil dazu, 80 % Weiss. | `onHeaderMuted`. | BL-093 | aus altem Audit, unbestätigt |
| X-13 | Minor | `screens/SavingsScreen.kt:381` | Vermögen, Hauptzahl. | `Brand.colors.onHeader`. | BL-093 | aus altem Audit, unbestätigt |
| X-14 | Minor | `screens/SavingsScreen.kt:529` | Kleine Zahlen, Titel in 70 % Weiss. | `onHeaderMuted`. | BL-093 | aus altem Audit, unbestätigt |
| X-15 | Minor | `screens/SavingsScreen.kt:530` | Kleine Zahlen. | `Brand.colors.onHeader`. | BL-093 | aus altem Audit, unbestätigt |
| X-16 | Minor | `screens/BookingsScreen.kt:176` | Suchsymbol. | `Brand.colors.onHeader`. | BL-093 | aus altem Audit, unbestätigt |
| X-17 | Minor | `screens/BookingsScreen.kt:193` | Hauptzahl. | `Brand.colors.onHeader`. | BL-093 | aus altem Audit, unbestätigt |
| X-18 | Minor | `screens/ProjectionScreen.kt:107` | Hinweis im Kopf. | `Brand.colors.onHeader`. | BL-093 | aus altem Audit, unbestätigt |
| X-19 | Minor | `screens/ProjectionScreen.kt:114` | Knopf im Kopf. | `Brand.colors.onHeader`. | BL-093 | aus altem Audit, unbestätigt |
| X-20 | Minor | `screens/PlanScreen.kt:78` | Hinweis im Kopf. | `Brand.colors.onHeader`. | BL-093 | aus altem Audit, unbestätigt |
| X-21 | Minor | `screens/LockScreen.kt:77` | Name. | `Brand.colors.onHeader`. | BL-093 | aus altem Audit, unbestätigt |
| N-01 | Major | `app/src/main/java/ch/privat/budget/util/BtcStanding.kt:25` | Der Rest bei Bitpanda ist «Anzahl Überweisungen × heutiger Betrag». Wird der Sparplan geändert und «Ab» bleibt stehen, gilt der neue Betrag rückwirkend für alle Monate. Im Test (7 Überweisungen à CHF 500, alles gekauft) springt der Rest nach Erhöhung auf CHF 600 von 0 auf CHF 700. Um so viel sinken «Lohnkonto» und «Frei bis zum Lohn». | Frühere Beträge wie bei Lohn und Fixkosten merken (`AmountSteps`). Regel: neue Beträge gelten erst ab ihrem Monat. | BL-004 | aus altem Audit, unbestätigt |
| N-02 | Major | `screens/ProjectionScreen.kt:272` | Das Fenster «Bitcoin-Sparplan» füllt «Ab» mit dem alten Startmonat aus und sagt nicht, dass ein neuer Betrag rückwirkend gilt. Wählt man stattdessen den neuen Monat, vergisst die App den noch nicht gekauften Rest davor (Test: CHF 500 fehlen, angezeigt werden 0). | «Gilt ab» wie beim Lohn, alter Rest bleibt. | BL-004 | aus altem Audit, unbestätigt |
| N-03 | Major | `app/src/main/java/ch/privat/budget/util/PayPeriod.kt:35` | Lohntag 1. oder 2. und der Tag fällt aufs Wochenende: Der Lohn kommt am Freitag im Vormonat, die App ordnet diese Tage aber noch dem alten Lohnmonat zu. Test Lohntag 1, August 2027: Beginn 30.7., `of(30.7.)` und `of(31.7.)` liefern trotzdem Juli. Lohntage ab dem 3. sind nicht betroffen. | Auch den nächsten Lohnmonat prüfen (`d >= start(m + 1)`). | BL-005 | aus altem Audit, unbestätigt |
| N-04 | Major | `BudgetViewModel.kt:970` | Gleicher Fall: «Überspringen» merkt den Monat des Zahltags (Juli) statt den Lohnmonat (August). Test: «Lohn» ist am 1.8. wieder fällig, obwohl Juli als erledigt gilt, und lässt sich so nicht abhaken. | Lohnmonat im `DueItem` mitgeben statt aus dem Datum ableiten. | BL-005 | aus altem Audit, unbestätigt |
| N-05 | Minor | `BudgetViewModel.kt:865` | Speichert nur einen Betrag und einen Startmonat, der frühere Betrag geht verloren (Ursache der zwei Funde oben). | Früheren Betrag mitspeichern. | BL-004 | aus altem Audit, unbestätigt |
| N-06 | Minor | `BudgetViewModel.kt:971` | Gleicher Fall beim 13. Monatslohn im Januar mit Lohntag 1 oder 2: gemerkt wird das Vorjahr, die Erinnerung kommt wieder. | Jahr des Lohnmonats merken. | BL-005 | aus altem Audit, unbestätigt |
| N-07 | Minor | `DueList.kt:91` | Der Vorschlag fürs Sparziel nimmt den Kalendermonat des Lohns statt den Lohnmonat. Kommt der Lohn am Wochenende im Vormonat, gilt der Vorschlag als schon erledigt oder zählt zum falschen Monat. | `PayPeriods.of` verwenden. | BL-005 | aus altem Audit, unbestätigt |
| N-08 | Minor | `app/src/main/java/ch/privat/budget/util/Recurring.kt:47` | Gleicher Fall: Am Freitag vor dem 1. ist der Lohn noch nicht «Fällig», weil nur der laufende Kalendermonat geprüft wird (Test 30.7.2027: leer). Er erscheint erst am 1. | Nächsten Monat mitprüfen. | BL-005 | aus altem Audit, unbestätigt |
| N-09 | Minor | `screens/EditBookingScreen.kt:291` | Betrag in EUR oder MXN eingetippt, danach oben auf «Bitcoin» gewechselt: Die Währung fällt still weg, aus «MXN 500» wird «CHF 500». Nur die Beschriftung des Feldes ändert sich. | Beim Wechsel den Betrag umrechnen oder leeren. | BL-033 | aus altem Audit, unbestätigt |
| N-10 | Minor | `app/src/main/java/ch/privat/budget/util/Fx.kt:30` | Buchung vor dem ältesten bekannten Tag (Liste der EZB: 90 Tage): Es gilt still der älteste Kurs, egal wie weit weg. Sichtbar nur am Datum «Kurs vom …». | Ab einigen Tagen Abstand als «ungefähr» kennzeichnen. | BL-035 | aus altem Audit, unbestätigt |
| N-11 | Minor | `app/src/main/java/ch/privat/budget/util/Fx.kt:30` | Umgekehrt gilt ohne Internet auch ein sehr alter Kurs für heute (Test: Kurs vom 1.1.2025 für den 30.12.2026) ohne Warnung. | Hinweis, wenn der Kurs älter als eine Woche ist. | BL-035 | aus altem Audit, unbestätigt |
| N-12 | Minor | `BudgetViewModel.kt:1633` | «Heute nochmals» bei einer Fremdwährung ohne bekannten Kurs übernimmt den alten CHF-Betrag, die Meldung sagt nur «Kopie für heute erstellt». | In der Meldung erwähnen. | BL-035 | aus altem Audit, unbestätigt |
| N-13 | Minor | `app/src/main/java/ch/privat/budget/util/PriceCheck.kt:36` | Springt der Bitcoin-Kurs um mehr als 30 % und nur eine Quelle antwortet, bleibt der alte Kurs beliebig lange stehen (Test bestätigt). Angezeigt wird «(offline)», obwohl ein Kurs geliefert wurde. | Eigener Text «neuer Kurs nicht bestätigt». | BL-036 | aus altem Audit, unbestätigt |
| N-14 | Minor | `app/src/main/java/ch/privat/budget/util/PriceCheck.kt:29` | Der allererste Kurs wird ungeprüft übernommen (Test: 1 Rappen pro Bitcoin wird akzeptiert). | Erstkurs mit zweiter Quelle vergleichen. | BL-036 | aus altem Audit, unbestätigt |
| N-15 | Minor | `app/src/main/java/ch/privat/budget/util/Btc.kt:70` | Ein Verkauf mit einem Datum vor dem Startbestand oder vor dem ersten Kauf wird im Bestand ganz ignoriert (Test: Bestand bleibt 0.01 statt 0.006), auf dem Lohnkonto zählt der Erlös aber. | Beim Speichern prüfen, ob es an diesem Datum genug Bestand gab. | BL-034 | aus altem Audit, unbestätigt |
| N-16 | Minor | `screens/EditBookingScreen.kt:377` | «Du hast …» beim Verkauf prüft den Bestand von heute, nicht den am gewählten Datum (Ursache des Funds oben). | Bestand am Datum rechnen. | BL-034 | aus altem Audit, unbestätigt |
| N-17 | Minor | `screens/OverviewScreen.kt:397` | Gewinn in Prozent wird abgeschnitten statt gerundet: 9.99 % erscheinen als 9.9 %. Sparquoten werden dagegen gerundet. | Überall runden. | BL-037 | aus altem Audit, unbestätigt |
| N-18 | Minor | `screens/BitcoinScreen.kt:111` | Gleiches Abschneiden auf der Bitcoin-Seite. | Überall runden. | BL-037 | aus altem Audit, unbestätigt |
| N-19 | Minor | `screens/SavingsScreen.kt:626` | Ist ein Konto im Minus, fehlt es in der Aufteilung des Vermögens. Die Prozente ergeben 100, die Beträge daneben aber nicht das Gesamtvermögen darüber. | Minus-Konto als eigene Zeile ohne Prozent zeigen. | BL-038 | aus altem Audit, unbestätigt |
| N-20 | Minor | `screens/SavingsScreen.kt:516` | Vermögenskurve: Es gibt nur Punkte für Monate, in denen die App einen Kurs geladen hat. Fehlt ein Monat, rücken die Nachbarn zusammen, als läge kein Monat dazwischen. | Lücken auf der Zeitachse stehen lassen. | BL-039 | aus altem Audit, unbestätigt |
| N-21 | Minor | `BudgetViewModel.kt:1375` | Der «Monatsendkurs» der Kurve ist der letzte Kurs, der im Monat beim Öffnen geladen wurde. Wer die App zuletzt am 5. öffnet, sieht unter «Ende <Monat>» den Kurs vom 5. | «Ende …» weglassen oder Datum des Kurses nennen. | BL-039 | aus altem Audit, unbestätigt |
| N-22 | Minor | `screens/Charts.kt:217` | Die Vermögenskurve beginnt nicht bei null, kleine Schwankungen wirken gross. Mit sichtbaren Beträgen erklärt das die Beschriftung, bei verborgenen Beträgen fehlt sie. | So lassen oder Nulllinie nur bei verborgenen Beträgen. | BL-101 | aus altem Audit, unbestätigt |
| N-23 | Minor | `screens/ProjectionScreen.kt:757` | Beim Monatslohn lässt sich ein Minusbetrag speichern (Test: −5000 landet in den Einstellungen). Danach gilt der Lohn als fehlend. | Nur Beträge über 0 zulassen. | BL-040 | aus altem Audit, unbestätigt |
| N-24 | Minor | `screens/ProjectionScreen.kt:694` | Ebenso beim Betrag des 13. Monatslohns: Minus wird angenommen und dann still wie «leer» behandelt. | Nur Beträge über 0 zulassen. | BL-040 | aus altem Audit, unbestätigt |
| N-25 | Minor | `screens/ProjectionScreen.kt:786` | Ebenso bei «Übrige Ausgaben»: Eine Reserve von −100 wird gespeichert und erhöht das geplante Sparen. | Nur Beträge ab 0 zulassen. | BL-040 | aus altem Audit, unbestätigt |
| N-26 | Minor | `screens/SetupScreen.kt:90` | Ebenso in der Ersteinrichtung beim Lohn. | Nur Beträge über 0 zulassen. | BL-040 | aus altem Audit, unbestätigt |
| N-27 | Minor | `screens/SetupScreen.kt:98` | Ebenso beim bezahlten Betrag für Bitcoin: Minus wird angenommen. | Nur Beträge ab 0 zulassen. | BL-040 | aus altem Audit, unbestätigt |
| N-28 | Minor | `screens/SetupScreen.kt:98` | «Dafür bezahlt» leer gelassen: Hier wird 0 gespeichert (zählt nicht beim Gewinn), im Fenster «Bitcoin-Startbestand» zählt dagegen der heutige Wert. Zwei Regeln für dieselbe Angabe. | Eine Regel für beide Stellen. | BL-041 | aus altem Audit, unbestätigt |
| N-29 | Minor | `screens/BtcOpeningDialog.kt:36` | Ein ohne Kaufbetrag gespeicherter Bestand öffnet mit «0.00» statt leer; der Hinweis «Leer lassen: Es zählt der heutige Wert» erscheint darum nicht. | Bei 0 leer anzeigen. | BL-041 | aus altem Audit, unbestätigt |
| N-30 | Minor | `app/src/main/java/ch/privat/budget/util/Money.kt:42` | Keine Obergrenze: Eine überlange Zahl läuft über und wird zu einem falschen Betrag (Test mit 17 Neunen). Nur bei Tippfehlern oder Einfügen möglich. | Höchstens z. B. 9 Stellen zulassen. | BL-042 | aus altem Audit, unbestätigt |
| N-31 | Minor | `app/src/main/java/ch/privat/budget/util/Btc.kt:29` | Dasselbe bei der Bitcoin-Menge. | Höchstens 21 Millionen zulassen. | BL-042 | aus altem Audit, unbestätigt |
| S-01 | Major | `BudgetViewModel.kt:581` | Ein unlesbarer Monat im Kursverlauf (aus einer beschädigten Sicherung) wird beim Einlesen angenommen und wirft danach bei jeder Abfrage einen Fehler (Test: `DateTimeParseException`). Die App würde ab dann beim Öffnen abstürzen. | Unlesbare Monate überspringen, wie es `Entities.kt` bei Fixkosten und Zielen tut. | BL-006 | aus altem Audit, unbestätigt |
| S-02 | Major | `DueList.kt:73` | Ein ungültiger Kauftag in den Einstellungen (z. B. 8, aus einer beschädigten Sicherung) wirft beim Rechnen von «Fällig» einen Fehler (Test: `DateTimeException`), auch im täglichen Erinnerungslauf. | Nur 1 bis 7 übernehmen, wie beim Monat des 13. Lohns. | BL-006 | aus altem Audit, unbestätigt |
| S-03 | Minor | `BudgetViewModel.kt:602` | Bleibt die App über Mitternacht offen, rechnen Kontostand und «Vorerfasst» weiter mit gestern, bis sich etwas ändert. Der Tag wird nur beim Zurückkehren neu gesetzt (`BudgetApp.kt:222`). | `today` in die Berechnung aufnehmen und um Mitternacht erneuern. | BL-043 | aus altem Audit, unbestätigt |
| S-04 | Minor | `BudgetViewModel.kt:611` | Ebenso der laufende Lohnmonat am Lohntag. | Wie oben. | BL-043 | aus altem Audit, unbestätigt |
| S-05 | Minor | `BudgetViewModel.kt:689` | Ebenso der Plan am Monatswechsel. | Wie oben. | BL-043 | aus altem Audit, unbestätigt |
| S-06 | Minor | `screens/OverviewScreen.kt:193` | Der Kopf zeigt «Lohntag in Mein Plan eintragen», solange «Frei bis zum Lohn» noch nicht gerechnet ist. Beim Öffnen kann das kurz aufblitzen, obwohl der Lohntag eingetragen ist. | Eigenen Zustand «wird gerechnet» unterscheiden. | BL-044 | aus altem Audit, unbestätigt |
| S-07 | Minor | `screens/Goals.kt:204` | Gibt es das Ziel nicht (mehr), erscheint eine leere Seite ohne Text. Bei Anlass und Sparkonto steht dort ein Satz. | `EmptyState` wie bei `OccasionScreens.kt:115`. | BL-045 | aus altem Audit, unbestätigt |
| S-08 | Minor | `screens/FixedDetailScreen.kt:60` | Ebenso bei einer gelöschten Fixkost. | `EmptyState`. | BL-045 | aus altem Audit, unbestätigt |
| S-09 | Minor | `screens/EditBookingScreen.kt:514` | Fremdwährung ohne Internet: Es steht «Noch kein Kurs geladen», ob gerade geladen wird, ob die Verbindung fehlt oder ob es fehlschlug, ist nicht erkennbar. | «Kurs wird geladen …» und «Kein Kurs (keine Verbindung)» wie beim Bitcoin. | BL-046 | aus altem Audit, unbestätigt |
| S-10 | Minor | `app/src/main/java/ch/privat/budget/data/FxService.kt:21` | Ursache: «noch frisch» und «keine Verbindung» liefern dieselbe Antwort. | Ergebnis unterscheiden. | BL-046 | aus altem Audit, unbestätigt |
| S-11 | Minor | `screens/EditBookingScreen.kt:292` | Schlägt das Laden fehl, gibt es keinen Knopf für einen zweiten Versuch. Man muss die Währung wechseln oder den Betrag von Hand eintragen. | Antippen der Kurszeile lädt neu. | BL-046 | aus altem Audit, unbestätigt |
| S-12 | Minor | `screens/BookingFilter.kt:210` | Ungültiger Betrag im Filter («abc», «12.345») wird still ignoriert, die Treffer sehen wie ungefiltert aus. | Feld rot mit «Ungültiger Betrag». | BL-047 | aus altem Audit, unbestätigt |
| S-13 | Minor | `screens/BookingFilter.kt:104` | «Ab» grösser als «Bis» ergibt einfach 0 Treffer ohne Erklärung. Beim Datum wird die andere Grenze angepasst. | Gleich lösen wie beim Datum. | BL-047 | aus altem Audit, unbestätigt |
| S-14 | Minor | `screens/BackupPassword.kt:76` | «Wiederherstellen» ohne Passwort macht nichts und sagt nichts. | Knopf erst mit Eingabe aktiv. | BL-048 | aus altem Audit, unbestätigt |
| S-15 | Minor | `screens/BtcOpeningDialog.kt:84` | Ohne Kurs und ohne Kaufbetrag bleibt «Speichern» grau; die Ersteinrichtung erlaubt dasselbe. | Eine Regel für beide. | BL-041 | aus altem Audit, unbestätigt |
| S-16 | Minor | `screens/SetupScreen.kt:74` | Wiederherstellen in der Ersteinrichtung beendet diese sofort. Schlägt das Einlesen fehl oder bricht man beim Passwort ab, steht man in der leeren App ohne Einrichtung. | Erst nach erfolgreichem Einlesen beenden. | BL-049 | aus altem Audit, unbestätigt |
| S-17 | Minor | `BudgetViewModel.kt:1332` | Jeder Fehler der automatischen Sicherung meldet «Ordner nicht mehr erreichbar», auch voller Speicher. | Speicherplatz und Ordner unterscheiden. | BL-050 | aus altem Audit, unbestätigt |
| S-18 | Minor | `app/src/main/java/ch/privat/budget/data/PriceService.kt:136` | Ein gesperrter Bitpanda-Schlüssel mit Antwort 403 löst keinen Hinweis aus, die App nimmt still die Ersatzquelle. Beim Prüfen gelten 401 und 403 als abgelehnt (`PriceService.kt:108`). | 403 gleich behandeln. | BL-051 | aus altem Audit, unbestätigt |
| S-19 | Minor | `app/src/main/java/ch/privat/budget/data/PriceService.kt:103` | «Abbrechen» während «Wird geprüft …»: Die laufende Prüfung kann den Schlüssel trotzdem noch speichern. | Vor dem Speichern prüfen, ob abgebrochen wurde. | BL-051 | aus altem Audit, unbestätigt |
| V-01 | Major | `screens/BalanceDialog.kt:85` | Kontostand abgleichen: Kontostand, Rest bei Bitpanda und Banksaldo stehen im Klartext. | `money()`. | BL-003 | aus altem Audit, unbestätigt |
| V-02 | Major | `screens/BalanceDialog.kt:86` | Ebenso ohne Sparplan: Kontostand im Klartext. | `money()`. | BL-003 | aus altem Audit, unbestätigt |
| V-03 | Major | `screens/SavingsAccountScreen.kt:160` | «Laut SpendSense: …» zeigt den Stand des Sparkontos. | `money()`. | BL-003 | aus altem Audit, unbestätigt |
| V-04 | Major | `screens/SavingsAccountScreen.kt:153` | Stand des Sparkontos zusätzlich vorausgefüllt im Feld. Beim Lohnkonto ist dasselbe Feld leer (`BalanceDialog.kt:74`). | Feld leer lassen wie beim Lohnkonto. | BL-003 | aus altem Audit, unbestätigt |
| V-05 | Major | `screens/ProjectionScreen.kt:746` | Schnitt der letzten Löhne im Klartext. | `money()`. | BL-003 | aus altem Audit, unbestätigt |
| V-06 | Major | `screens/ProjectionScreen.kt:721` | «Bis …»: bisheriger Lohn im Klartext. | `money()`. | BL-003 | aus altem Audit, unbestätigt |
| V-07 | Major | `screens/ProjectionScreen.kt:739` | Bisheriger 13. Monatslohn im Klartext. | `money()`. | BL-003 | aus altem Audit, unbestätigt |
| V-08 | Major | `screens/ProjectionScreen.kt:333` | Schnitt der Boni im Klartext. | `money()`. | BL-003 | aus altem Audit, unbestätigt |
| V-09 | Major | `screens/EditBookingScreen.kt:577` | Verkauf: ganzer Bitcoin-Bestand im Klartext. | «•••• BTC». | BL-003 | aus altem Audit, unbestätigt |
| V-10 | Major | `screens/EditBookingScreen.kt:578` | Ebenso der Hinweis «Du hast …». | «•••• BTC». | BL-003 | aus altem Audit, unbestätigt |
| V-11 | Major | `screens/EditBookingScreen.kt:738` | Stand des Sparziels («Verfügbar in …») im Klartext. | `money()` in `ShareLine`. | BL-003 | aus altem Audit, unbestätigt |
| V-12 | Major | `screens/Goals.kt:338` | «Höchstens …» nennt den ganzen Stand des Sparziels. | `money()`. | BL-003 | aus altem Audit, unbestätigt |
| V-13 | Major | `screens/BtcOpeningDialog.kt:72` | Heutiger Wert des Bestands im Klartext. | `money()`. | BL-003 | aus altem Audit, unbestätigt |
| V-14 | Minor | `screens/BalanceDialog.kt:101` | Unterschied zur Bank im Klartext. | `money()`. | BL-029 | aus altem Audit, unbestätigt |
| V-15 | Minor | `screens/BalanceDialog.kt:33` | Startsaldo als vorausgefülltes Feld. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-16 | Minor | `screens/ProjectionScreen.kt:886` | Bisheriger Betrag einer Fixkost im Klartext. | `money()`. | BL-029 | aus altem Audit, unbestätigt |
| V-17 | Minor | `screens/ProjectionScreen.kt:141` | Sparprojektion: Bitcoin-Menge am Ende («≈ … BTC») bleibt im Kopf sichtbar, während der Betrag daneben verborgen ist. | «•••• BTC» wie auf der Bitcoin-Seite. | BL-029 | aus altem Audit, unbestätigt |
| V-18 | Minor | `screens/ProjectionScreen.kt:397` | Einmalige Ausgabe der Annahme im Klartext. | `moneyWhole()`. | BL-029 | aus altem Audit, unbestätigt |
| V-19 | Minor | `screens/ProjectionScreen.kt:389` | Selbst angenommener Bitcoin-Kurs im Klartext (Annahme, kein eigenes Geld). | So lassen oder verbergen. | BL-100 | aus altem Audit, unbestätigt |
| V-20 | Minor | `screens/EditBookingScreen.kt:551` | Favoriten zeigen beim Öffnen von «Neue Buchung» ihre Beträge. | `money()`. | BL-029 | aus altem Audit, unbestätigt |
| V-21 | Minor | `screens/EditBookingScreen.kt:784` | «Es fehlen …» im Klartext. | `money()`. | BL-029 | aus altem Audit, unbestätigt |
| V-22 | Minor | `screens/EditBookingScreen.kt:875` | Gemeinsamer Baustein `ShareLine`: «Mein Anteil», «Rückzahlung», «Aus dem Sparziel», «Zählt als Ausgabe». | `money()`. | BL-029 | aus altem Audit, unbestätigt |
| V-23 | Minor | `screens/EditBookingScreen.kt:674` | Aufteilen: Restbetrag im Klartext. | `money()`. | BL-029 | aus altem Audit, unbestätigt |
| V-24 | Minor | `screens/EditBookingScreen.kt:688` | Aufteilen: «Zusammen …» im Klartext. | `money()`. | BL-029 | aus altem Audit, unbestätigt |
| V-25 | Minor | `screens/EditBookingScreen.kt:512` | Umgerechneter CHF-Betrag im Kopf. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-26 | Minor | `screens/EditBookingScreen.kt:831` | Titel des Fensters nennt den Originalbetrag. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-27 | Minor | `screens/Goals.kt:343` | Monatsbetrag des Sparziels im Klartext. | `money()`. | BL-029 | aus altem Audit, unbestätigt |
| V-28 | Minor | `screens/CategoriesScreen.kt:487` | Bisheriges Budget im Klartext. | `money()`. | BL-029 | aus altem Audit, unbestätigt |
| V-29 | Minor | `screens/BookingFilter.kt:125` | Chip «von – bis» im Kopf der Suche: selbst eingetippte Grenze. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-30 | Minor | `screens/BookingFilter.kt:126` | Chip «ab …», wie oben. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-31 | Minor | `screens/BookingFilter.kt:127` | Chip «bis …», wie oben. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-32 | Minor | `screens/BookingsScreen.kt:72` | Suche nach Betrag funktioniert auch bei verborgenen Beträgen: Wer «5200» sucht, sieht am Treffer den Betrag. | So lassen oder Betragssuche dann ausschalten. | BL-100 | aus altem Audit, unbestätigt |
| V-33 | Minor | `screens/EditBookingScreen.kt:177` | Übertrag bearbeiten: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-34 | Minor | `screens/EditBookingScreen.kt:185` | Buchung bearbeiten: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-35 | Minor | `screens/EditBookingScreen.kt:194` | Buchung in Fremdwährung bearbeiten: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-36 | Minor | `screens/EditBookingScreen.kt:212` | Bitcoin-Kauf bearbeiten: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-37 | Minor | `screens/EditBookingScreen.kt:213` | Bitcoin-Menge bearbeiten: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-38 | Minor | `screens/EditBookingScreen.kt:238` | «Erhalten»: Summe der offenen Rückzahlungen: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-39 | Minor | `screens/EditBookingScreen.kt:250` | «Fällig» ändern: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-40 | Minor | `screens/EditBookingScreen.kt:264` | Neuer Bitcoin-Kauf: Betrag des letzten Kaufs, ohne dass man etwas eingetippt hat: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-41 | Minor | `screens/EditBookingScreen.kt:160` | Fester Anteil: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-42 | Minor | `screens/CategoriesScreen.kt:375` | Budget: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-43 | Minor | `screens/CategoriesScreen.kt:379` | «Rechne mit»: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-44 | Minor | `screens/Goals.kt:258` | Zielbetrag: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-45 | Minor | `screens/Goals.kt:259` | «Schon zurückgelegt»: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-46 | Minor | `screens/OccasionScreens.kt:66` | Budget eines Anlasses: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-47 | Minor | `screens/PlanScreen.kt:244` | Sparziel pro Monat: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-48 | Minor | `screens/ProjectionScreen.kt:269` | Bitcoin-Sparplan: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-49 | Minor | `screens/ProjectionScreen.kt:319` | Bonus: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-50 | Minor | `screens/ProjectionScreen.kt:410` | Angenommener Kurs: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-51 | Minor | `screens/ProjectionScreen.kt:441` | Einmalige Ausgabe: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-52 | Minor | `screens/ProjectionScreen.kt:501` | Vermögensziel: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-53 | Minor | `screens/ProjectionScreen.kt:688` | Monatslohn: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-54 | Minor | `screens/ProjectionScreen.kt:690` | 13. Monatslohn: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-55 | Minor | `screens/ProjectionScreen.kt:769` | Übrige Ausgaben: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-56 | Minor | `screens/ProjectionScreen.kt:819` | Betrag der Fixkost: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-57 | Minor | `screens/ProjectionScreen.kt:827` | Anteil an der Fixkost: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-58 | Minor | `screens/OverviewScreen.kt:636` | Betrag fürs Sparziel unter «Fällig»: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-59 | Minor | `screens/BtcOpeningDialog.kt:35` | Bitcoin-Startbestand: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-60 | Minor | `screens/BtcOpeningDialog.kt:36` | Kaufbetrag des Startbestands: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-61 | Minor | `screens/CurrencySheets.kt:61` | CHF-Betrag laut Karte: vorausgefülltes Feld im Klartext. | Siehe Entscheidfrage über der Tabelle. | BL-097 | aus altem Audit, unbestätigt |
| V-62 | Minor | `screens/OverviewScreen.kt:398` | Gewinn oder Verlust von Bitcoin in % (Karte Konten) bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. | BL-098 | aus altem Audit, unbestätigt |
| V-63 | Minor | `screens/OverviewScreen.kt:677` | Sparquote im Jahresrückblick bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. | BL-098 | aus altem Audit, unbestätigt |
| V-64 | Minor | `screens/OverviewScreen.kt:678` | Sparquote des Vorjahrs bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. | BL-098 | aus altem Audit, unbestätigt |
| V-65 | Minor | `screens/OverviewScreen.kt:783` | Sparquote im Monatsrückblick, mit Vormonat bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. | BL-098 | aus altem Audit, unbestätigt |
| V-66 | Minor | `screens/OverviewScreen.kt:788` | Sparziel in % bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. | BL-098 | aus altem Audit, unbestätigt |
| V-67 | Minor | `screens/BitcoinScreen.kt:114` | Gewinn oder Verlust seit Start in % bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. | BL-098 | aus altem Audit, unbestätigt |
| V-68 | Minor | `screens/SavingsScreen.kt:191` | Sparquote im Kopf des Lohnmonats bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. | BL-098 | aus altem Audit, unbestätigt |
| V-69 | Minor | `screens/SavingsScreen.kt:197` | Sparziel in % bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. | BL-098 | aus altem Audit, unbestätigt |
| V-70 | Minor | `screens/SavingsScreen.kt:647` | Aufteilung des Vermögens in % bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. | BL-098 | aus altem Audit, unbestätigt |
| V-71 | Minor | `screens/PlanScreen.kt:215` | Sparziel in % bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. | BL-098 | aus altem Audit, unbestätigt |
| V-72 | Minor | `BudgetViewModel.kt:1705` | Meldung nach dem Speichern: «… % vom Budget gebraucht» (offenbar so gewollt, als Ersatz für den Betrag) bleibt sichtbar. | Siehe Entscheidfrage über der Tabelle. | BL-098 | aus altem Audit, unbestätigt |
| V-73 | Minor | `screens/SavingsScreen.kt:566` | Budgetbalken: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. | BL-099 | aus altem Audit, unbestätigt |
| V-74 | Minor | `screens/SavingsScreen.kt:632` | Balken der Vermögensaufteilung: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. | BL-099 | aus altem Audit, unbestätigt |
| V-75 | Minor | `screens/SavingsScreen.kt:688` | Balken der bezahlten Fixkosten: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. | BL-099 | aus altem Audit, unbestätigt |
| V-76 | Minor | `screens/CategoriesScreen.kt:107` | Balken «Noch zu verteilen»: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. | BL-099 | aus altem Audit, unbestätigt |
| V-77 | Minor | `screens/Goals.kt:136` | Balken der Sparziele: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. | BL-099 | aus altem Audit, unbestätigt |
| V-78 | Minor | `screens/OccasionScreens.kt:130` | Balken des Anlasses: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. | BL-099 | aus altem Audit, unbestätigt |
| V-79 | Minor | `screens/Charts.kt:90` | Balken der Rangliste: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. | BL-099 | aus altem Audit, unbestätigt |
| V-80 | Minor | `screens/Charts.kt:173` | Säulen Einnahmen und Ausgaben: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. | BL-099 | aus altem Audit, unbestätigt |
| V-81 | Minor | `screens/Charts.kt:247` | Vermögenskurve: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. | BL-099 | aus altem Audit, unbestätigt |
| V-82 | Minor | `screens/ProjectionScreen.kt:610` | Kurve der Sparprojektion: Länge oder Form bleibt sichtbar (Verhältnis, kein Betrag). | Siehe Entscheidfrage über der Tabelle. | BL-099 | aus altem Audit, unbestätigt |
| U-01 | Major | `screens/ProjectionScreen.kt:878` | Neue Fixkost: kein Schutz vor zweimaligem Antippen. Im Test legen zwei schnelle Aufrufe zwei gleiche Fixkosten an, beide zählen in jeder Planung. Beim Verlassen bleibt die Seite während der Animation (220 bis 260 ms, `BudgetApp.kt:320`) noch antippbar. Der zweite Tipp schliesst zudem noch eine Seite. | `saving`-Sperre wie in `EditBookingScreen.kt:419`. | BL-009 | aus altem Audit, unbestätigt |
| U-02 | Major | `BudgetViewModel.kt:932` | «Zurücklegen» unter «Fällig»: Kein Schutz vor zweimaligem Antippen, nur Fixkosten haben ihn (Zeile 976). Mit Sparkonto legt laut Code jeder Aufruf einen eigenen Übertrag an, «Rückgängig» nimmt nur den letzten zurück. Getestet ist nur der Weg ohne Sparkonto, dort blieb es bei einer Einzahlung. | Marke prüfen, bevor gebucht wird. | BL-009 | aus altem Audit, unbestätigt |
| U-03 | Major | `BudgetViewModel.kt:1436` | Sparkonto einrichten: Die Prüfung schaut auf die Anzeige statt in die Datenbank, zwei schnelle Aufrufe legen zwei Sparkonten an (Test). Das zweite wäre in der App unsichtbar und nicht löschbar. | In der Datenbank prüfen, alles in einer Transaktion. | BL-009 | aus altem Audit, unbestätigt |
| U-04 | Major | `BudgetViewModel.kt:1455` | Sparkonto abgleichen mit «Startsaldo anpassen» überschreibt den alten Wert ohne «Rückgängig» und ohne Meldung. Den alten Startsaldo zeigt die App nirgends. | «Rückgängig» wie beim Buchen des Unterschieds. | BL-010 | aus altem Audit, unbestätigt |
| U-05 | Major | `screens/ProjectionScreen.kt:816` | Fixkost erfassen: Alle Felder überleben einen Neuaufbau der Seite nicht (Wechsel Hell/Dunkel mit «System», andere Schriftgrösse, Android beendet die App im Hintergrund). Das Formular ist danach still leer. `EditBookingScreen` und der Filter merken sich alles (`rememberSaveable`). | `rememberSaveable` für alle Felder. | BL-011 | aus altem Audit, unbestätigt |
| U-06 | Minor | `BudgetViewModel.kt:1409` | Kontostand abgleichen: zwei schnelle Aufrufe buchen den Unterschied zweimal (Test). | Sperre bis gespeichert. | BL-009 | aus altem Audit, unbestätigt |
| U-07 | Minor | `BudgetViewModel.kt:1836` | Einzahlen ins Sparziel: Mit Sparkonto legt laut Code jeder Aufruf einen eigenen Übertrag an. Ohne Sparkonto blieb es im Test bei einer Einzahlung. | Sperre bis gespeichert. | BL-009 | aus altem Audit, unbestätigt |
| U-08 | Minor | `screens/EditBookingScreen.kt:812` | «Heute nochmals»: ohne Sperre, zwei schnelle Tipps ergeben zwei Kopien (Test des Modells). Beim Verlassen bleibt die Seite während der Animation (220 bis 260 ms, `BudgetApp.kt:320`) noch antippbar. | `saving` setzen. | BL-009 | aus altem Audit, unbestätigt |
| U-09 | Minor | `components/Form.kt:476` | Der gemeinsame Speichern-Knopf hat selbst keinen Schutz. Die Eingabefenster verlassen sich darauf, dass sie nach dem ersten Tipp sofort verschwinden. | Schutz einmal hier einbauen. | BL-009 | aus altem Audit, unbestätigt |
| U-10 | Minor | `BudgetViewModel.kt:1319` | «Jetzt sichern» (`SettingsScreen.kt:279`) startet bei zweimaligem Antippen zwei Sicherungen gleichzeitig und meldet Erfolg nur über das geänderte Datum. | Sperre und kurze Meldung. | BL-009 | aus altem Audit, unbestätigt |
| U-11 | Minor | `BudgetViewModel.kt:964` | «Rückgängig» nach «Zurücklegen» (ohne Sparkonto) löscht die Marke des Vormonats, statt sie wiederherzustellen (Test). Die zwei anderen Wege machen es richtig (Zeilen 938 und 950). | `oldDone ?: ""` einsetzen. | BL-052 | aus altem Audit, unbestätigt |
| U-12 | Minor | `BudgetViewModel.kt:962` | Gleiche Stelle: Wurde inzwischen etwas aus dem Ziel entnommen, stimmt der Stand nach «Rückgängig» nicht genau. | Alten Stand wiederherstellen. | BL-052 | aus altem Audit, unbestätigt |
| U-13 | Minor | `BudgetViewModel.kt:1402` | Ebenso der Startsaldo des Lohnkontos. | «Rückgängig». | BL-010 | aus altem Audit, unbestätigt |
| U-14 | Minor | `BudgetViewModel.kt:1743` | Bitcoin-Startbestand «Entfernen» löscht ohne «Rückgängig» (Käufe haben es, Zeile 1783). Regel: Löschen immer mit «Rückgängig». | «Rückgängig». | BL-053 | aus altem Audit, unbestätigt |
| U-15 | Minor | `BudgetViewModel.kt:1747` | Startbestand ändern: alter Wert ohne «Rückgängig» weg. | «Rückgängig». | BL-053 | aus altem Audit, unbestätigt |
| U-16 | Minor | `BudgetViewModel.kt:1775` | Kategorie ausblenden: keine Meldung, kein «Rückgängig». Umkehrbar über «Ausgeblendet», aber ihr Budget fällt sofort aus dem Plan. | Meldung mit «Rückgängig». | BL-053 | aus altem Audit, unbestätigt |
| U-17 | Minor | `BudgetViewModel.kt:1850` | Einzahlen und Abheben ohne Sparkonto: keine Meldung, kein «Rückgängig». Mit Sparkonto gibt es beides (Zeile 1843). | Gleich behandeln. | BL-053 | aus altem Audit, unbestätigt |
| U-18 | Minor | `screens/ProjectionScreen.kt:405` | «Zurücksetzen auf «wie heute»» verwirft alle Annahmen ohne «Rückgängig». | «Rückgängig». | BL-053 | aus altem Audit, unbestätigt |
| U-19 | Minor | `screens/CategoriesScreen.kt:514` | «Kategorie ausblenden» im Bearbeiten-Fenster verwirft still, was man darin schon geändert hat (Name, Budget). | Änderungen mitspeichern. | BL-054 | aus altem Audit, unbestätigt |
| U-20 | Minor | `screens/Goals.kt:300` | «Ziel abschliessen» verwirft ebenso still Änderungen an Name, Betrag und Termin. | Änderungen mitspeichern. | BL-054 | aus altem Audit, unbestätigt |
| U-21 | Minor | `screens/PlanScreen.kt:258` | Sparziel: Umschalten zwischen «In Prozent» und «In CHF» löscht die Eingabe, auch beim Zurückschalten. | Beide Werte merken. | BL-055 | aus altem Audit, unbestätigt |
| U-22 | Minor | `screens/ProjectionScreen.kt:932` | Anteil einer Fixkost: von % auf CHF und zurück ergibt immer 50 %, auch wenn vorher 30 % stand. | Prozentwert merken. | BL-055 | aus altem Audit, unbestätigt |
| U-23 | Minor | `screens/ProjectionScreen.kt:927` | «Kosten teilen» aus und wieder ein: Der eigene Anteil ist weg. | Letzten Wert merken. | BL-055 | aus altem Audit, unbestätigt |
| U-24 | Minor | `screens/EditBookingScreen.kt:721` | Dasselbe beim Erfassen einer Ausgabe. | Prozentwert merken. | BL-055 | aus altem Audit, unbestätigt |
| U-25 | Minor | `screens/EditBookingScreen.kt:490` | Ausgabe, Einnahme und zurück: Die gewählte Kategorie ist weg (nötig, weil jede Art eigene Kategorien hat). | Kategorie pro Art merken. | BL-055 | aus altem Audit, unbestätigt |
| U-26 | Minor | `screens/CategoriesScreen.kt:431` | «Pro Monat» auf «Pro Jahr» umgeschaltet behält die Zahl: Aus 500 im Monat werden 500 im Jahr. | Betrag mal oder durch 12 vorschlagen. | BL-056 | aus altem Audit, unbestätigt |
| U-27 | Minor | `screens/BalanceDialog.kt:74` | Kontostand abgleichen (gerade hier wechselt man zur Bank-App): Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-28 | Minor | `screens/BalanceDialog.kt:33` | Startsaldo: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-29 | Minor | `screens/SavingsAccountScreen.kt:153` | Sparkonto abgleichen: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-30 | Minor | `screens/SavingsAccountScreen.kt:118` | Sparkonto einrichten: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-31 | Minor | `screens/BtcOpeningDialog.kt:35` | Bitcoin-Startbestand: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-32 | Minor | `screens/CategoriesScreen.kt:374` | Kategorie bearbeiten: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-33 | Minor | `screens/Goals.kt:257` | Sparziel bearbeiten: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-34 | Minor | `screens/Goals.kt:317` | Einzahlen und Abheben: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-35 | Minor | `screens/OccasionScreens.kt:63` | Anlass: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-36 | Minor | `screens/PlanScreen.kt:243` | Sparziel pro Monat: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-37 | Minor | `screens/ProjectionScreen.kt:688` | Monatslohn: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-38 | Minor | `screens/ProjectionScreen.kt:319` | Bonus: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-39 | Minor | `screens/ProjectionScreen.kt:269` | Bitcoin-Sparplan: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-40 | Minor | `screens/ProjectionScreen.kt:769` | Übrige Ausgaben: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-41 | Minor | `screens/ProjectionScreen.kt:501` | Vermögensziel: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-42 | Minor | `screens/ProjectionScreen.kt:441` | Einmalige Ausgabe: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-43 | Minor | `screens/ProjectionScreen.kt:410` | Angenommener Bitcoin-Kurs: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-44 | Minor | `screens/OverviewScreen.kt:636` | Betrag fürs Sparziel: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-45 | Minor | `screens/CurrencySheets.kt:61` | CHF-Betrag laut Karte: Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-46 | Minor | `screens/BitpandaKeyDialog.kt:34` | Bitpanda-Schlüssel (aus der Bitpanda-App kopiert): Eingabe geht bei einem Neuaufbau still verloren. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-47 | Minor | `screens/EditBookingScreen.kt:171` | Fälliger Posten beim Erfassen: Die Felder bleiben, aber die Verbindung zu «Fällig» geht verloren, der Posten wird nach dem Speichern nicht direkt abgehakt. | `rememberSaveable`. | BL-057 | aus altem Audit, unbestätigt |
| U-48 | Minor | `components/InputSheet.kt:45` | Hinunterwischen oder daneben tippen schliesst jedes Eingabefenster ohne Rückfrage, auch mit Eingaben. Ganze Seiten fragen nach («Änderungen verwerfen?»). | Bei geänderten Feldern nachfragen, mindestens bei Kategorie, Lohn und Sparziel. | BL-058 | aus altem Audit, unbestätigt |
| U-49 | Minor | `screens/EditBookingScreen.kt:439` | Aufgeteilter Einkauf: Die zwei Buchungen entstehen in zwei getrennten Schritten. Wird die App dazwischen beendet, fehlt eine Hälfte. | Beide in einer Transaktion. | BL-059 | aus altem Audit, unbestätigt |
| D-01 | Major | `app/src/main/java/ch/privat/budget/data/Backup.kt:155` | Monate im Kursverlauf werden nicht geprüft: Eine Sicherung mit «2026-13» wird angenommen und macht die App danach unbrauchbar (siehe Zustände, `BudgetViewModel.kt:581`). | Beim Einlesen prüfen und Unlesbares weglassen. | BL-006 | aus altem Audit, unbestätigt |
| D-02 | Minor | `app/src/main/java/ch/privat/budget/data/Backup.kt:173` | Einstellungen werden ungeprüft übernommen (Test: Kauftag 8). | Bekannte Werte prüfen. | BL-006 | aus altem Audit, unbestätigt |
| D-03 | Minor | `app/src/main/java/ch/privat/budget/data/Backup.kt:122` | Unbekannte Art einer Buchung wird angenommen (Test: «XYZ»). Sie zählt dann weder als Einnahme noch als Ausgabe. | Ablehnen mit klarer Meldung. | BL-061 | aus altem Audit, unbestätigt |
| D-04 | Minor | `app/src/main/java/ch/privat/budget/data/Backup.kt:122` | Negative Beträge werden angenommen (Test: −5 Rappen), aus einer Ausgabe wird rechnerisch eine Einnahme. | Ablehnen. | BL-061 | aus altem Audit, unbestätigt |
| D-05 | Minor | `app/src/main/java/ch/privat/budget/data/Backup.kt:128` | Verweis auf ein Sparziel, das es in der Datei nicht gibt, wird übernommen (Test: 999). Kategorien und Rückzahlungen werden dagegen bereinigt. | Wie `categoryId` bereinigen. | BL-061 | aus altem Audit, unbestätigt |
| D-06 | Minor | `app/src/main/java/ch/privat/budget/data/Backup.kt:134` | Ebenso der Verweis auf eine Fixkost. | Bereinigen. | BL-061 | aus altem Audit, unbestätigt |
| D-07 | Minor | `app/src/main/java/ch/privat/budget/data/Backup.kt:196` | Ebenso der Verweis eines Übertrags auf eine Buchung. | Bereinigen. | BL-061 | aus altem Audit, unbestätigt |
| D-08 | Minor | `app/src/main/java/ch/privat/budget/data/Backup.kt:94` | Fehlt der Teil «accounts» ganz, erscheint eine englische Fachmeldung statt «Die Sicherung enthält kein Konto.» (Test). | `optJSONArray` wie bei den anderen. | BL-062 | aus altem Audit, unbestätigt |
| D-09 | Minor | `BudgetViewModel.kt:1358` | Andere Fehler zeigen den englischen Text von Android oder der Datenbank (Test: doppelte Nummer). | Verständlicher Satz, Fachtext klein darunter. | BL-062 | aus altem Audit, unbestätigt |
| D-10 | Minor | `BudgetViewModel.kt:1255` | Dasselbe beim Einlesen mit Passwort, z. B. bei einer unvollständigen geschützten Datei (Test: «No value for salt»). | Wie oben. | BL-062 | aus altem Audit, unbestätigt |
| D-11 | Minor | `app/src/main/java/ch/privat/budget/data/Backup.kt:228` | Nach dem Einlesen nennt die App nur Buchungen und Bitcoin. Ob Fixkosten, Sparziele und Überträge dabei waren, sieht man nicht. | Zahlen ergänzen. | BL-063 | aus altem Audit, unbestätigt |
| D-12 | Minor | `BudgetViewModel.kt:1229` | Neues Passwort: Es entsteht eine geschützte Sicherung, die älteren ungeschützten (bis 7) bleiben im Ordner liegen. Das Fenster sagt «Alle Sicherungen werden verschlüsselt». | Hinweis oder alte Dateien nach der ersten geschützten Sicherung löschen. | BL-064 | aus altem Audit, unbestätigt |
| D-13 | Minor | `BudgetViewModel.kt:1227` | Schlägt das Ändern eines bestehenden Passworts fehl, gilt der Schutz bis zum Neustart als aus. Eine Sicherung in dieser Zeit wäre unverschlüsselt. | Alten Zustand behalten. | BL-064 | aus altem Audit, unbestätigt |
| D-14 | Minor | `BudgetViewModel.kt:1306` | Gibt Android den Ordner nicht dauerhaft frei, wird der Fehler verschluckt. Die erste Sicherung klappt, spätere scheitern (dann mit Hinweis auf der Übersicht). | Fehler gleich melden. | BL-050 | aus altem Audit, unbestätigt |
| D-15 | Minor | `app/src/test/java/ch/privat/budget/flows/BackupRoundTripTest.kt:37` | Kein Test liest eine beschädigte oder eine echte alte Sicherungsdatei ein. Ältere Fassungen sind nur durch die `has`- und `isNull`-Abfragen im Code gedeckt. | Je eine alte und eine beschädigte Datei als Test ablegen. | BL-065 | aus altem Audit, unbestätigt |
| A-01 | Major | `screens/Common.kt:71` | Aktionen neben Titeln («Alle», «Bearbeiten», «Mein Plan», «Neues Ziel», «Hinzufügen», «Neu», «Schliessen»): gleiche Farbe und fast gleiche Schrift wie der Titel links. Man liest zwei Überschriften nebeneinander. | Aktion mit Pfeil oder als kleiner Tonknopf; Varianten siehe Entwurf 2. | BL-026 | aus altem Audit, unbestätigt |
| A-02 | Major | `screens/YearScreen.kt:374` | Jahresübersicht, Einzelheiten: antippbare Zeilen sehen genau gleich aus wie die nicht antippbaren darüber (Zeile 325). | Pfeil an antippbaren Zeilen. | BL-022 | aus altem Audit, unbestätigt |
| A-03 | Minor | `screens/YearScreen.kt:284` | Jahresübersicht, Monatszeilen klappen auf, zeigen das aber nicht. | `FoldChevron`. | BL-022 | aus altem Audit, unbestätigt |
| A-04 | Minor | `screens/SavingsScreen.kt:540` | Budgetzeilen im Lohnmonat, auf der Kategorie-Seite (`MonthBookings.kt:247`, `:251`) und bei Anlässen öffnen eine Seite, ohne Pfeil. | Pfeil neben dem Namen. | BL-067 | aus altem Audit, unbestätigt |
| A-05 | Minor | `screens/SavingsScreen.kt:353` | Anlass ohne Budget: Zeile ohne Pfeil. | Pfeil. | BL-067 | aus altem Audit, unbestätigt |
| A-06 | Minor | `screens/SavingsScreen.kt:301` | «… mehr verteilt als verfügbar»: roter Text ohne Pfeil. | Pfeil. | BL-067 | aus altem Audit, unbestätigt |
| A-07 | Minor | `screens/SavingsScreen.kt:461` | «1 Budget überschritten» öffnet die Kategorie, bei mehreren klappt es auf: beides ohne Zeichen. | Pfeil oder `FoldChevron`. | BL-067 | aus altem Audit, unbestätigt |
| A-08 | Minor | `screens/SavingsScreen.kt:528` | Lohnmonat, Kopf: Einnahmen, Ausgaben und Bitcoin sind antippbar, sehen aber aus wie reine Zahlen. | Kleiner Pfeil. | BL-067 | aus altem Audit, unbestätigt |
| A-09 | Minor | `screens/SavingsScreen.kt:642` | Vermögen, Kopf: Aufteilung antippbar ohne Pfeil. | Kleiner Pfeil. | BL-067 | aus altem Audit, unbestätigt |
| A-10 | Minor | `screens/BookingsScreen.kt:190` | Buchungen, Kopf: «Ausgaben bisher» öffnet die Liste, ohne Pfeil. Auf der Übersicht hat die Hauptzahl einen. | Kleiner Pfeil. | BL-067 | aus altem Audit, unbestätigt |
| A-11 | Minor | `screens/BookingsScreen.kt:195` | Buchungen, Kopf: «Einnahmen» und «in Bitcoin» ohne Pfeil. | Kleiner Pfeil. | BL-067 | aus altem Audit, unbestätigt |
| A-12 | Minor | `components/SubPage.kt:163` | Unterseiten: Hauptzahl kann antippbar sein, ohne Zeichen. | Kleiner Pfeil, wenn antippbar. | BL-067 | aus altem Audit, unbestätigt |
| A-13 | Minor | `screens/CategoriesScreen.kt:195` | Kategorien und Budgets: Fixkosten-Zeilen öffnen die Fixkost, ohne Pfeil. | Pfeil. | BL-067 | aus altem Audit, unbestätigt |
| A-14 | Minor | `screens/OverviewScreen.kt:437` | Karte Konten: Nur eine allein stehende Kachel hat einen Pfeil, die Kacheln zu zweit nicht. | Alle oder keine. Empfehlung: keine, die Kachelform genügt. | BL-067 | aus altem Audit, unbestätigt |
| A-15 | Minor | `screens/EditBookingScreen.kt:801` | Einnahme, «Entlastet Kategorie … Keine»: klappt auf, ohne Zeichen. | `FormRow`. | BL-067 | aus altem Audit, unbestätigt |
| A-16 | Minor | `screens/CategoriesScreen.kt:497` | Kategorie, «Symbol … Ändern»: Wort statt Pfeil, einzige Zeile dieser Art. | `FoldChevron`. | BL-067 | aus altem Audit, unbestätigt |
| A-17 | Minor | `screens/SettingsScreen.kt:472` | Mitteilungen, «Uhrzeit … 18:00»: antippbar ohne Pfeil. | `FormRow`. | BL-067 | aus altem Audit, unbestätigt |
| A-18 | Minor | `screens/ProjectionScreen.kt:212` | Sparprojektion, «Gerechnet wird mit»: Die ganze Karte ist antippbar, der Pfeil steht nur in der letzten Zeile. | Nur die letzte Zeile antippbar machen. | BL-067 | aus altem Audit, unbestätigt |
| A-19 | Minor | `screens/OverviewScreen.kt:265` | «Fällig»: «Alle 5 anzeigen» mit «+2» rechts, ohne Klapp-Pfeil. | Ein gemeinsamer Baustein mit `FoldChevron`. | BL-067 | aus altem Audit, unbestätigt |
| A-20 | Minor | `screens/Charts.kt:105` | Auswertung: «Alle 20 anzeigen» ohne Zahl rechts und ohne Pfeil, also andere Machart als «Fällig». | Wie eben. | BL-067 | aus altem Audit, unbestätigt |
| E-01 | Minor | `screens/EditBookingScreen.kt:534` | Erfassen: Favoriten sind weisse Felder mit 12 dp Ecken und 48 dp Höhe, … | Eine Form für alle Vorschläge. | BL-068 | aus altem Audit, unbestätigt |
| E-02 | Minor | `screens/EditBookingScreen.kt:620` | … Vorschläge aus früheren Buchungen Android-Chips mit 32 dp Höhe, … | Wie eben. | BL-068 | aus altem Audit, unbestätigt |
| E-03 | Minor | `screens/ProjectionScreen.kt:903` | … Rhythmus bei Fixkosten Filter-Chips mit Haarlinie, … | Eine Form für «eines aus wenigen». | BL-068 | aus altem Audit, unbestätigt |
| E-04 | Minor | `screens/SettingsScreen.kt:188` | … Wochentage in den Einstellungen runde Kreise, … | Wie eben. | BL-068 | aus altem Audit, unbestätigt |
| E-05 | Minor | `screens/SetupScreen.kt:169` | … dieselben Wochentage in der Einrichtung aber Filter-Chips. | Gleicher Baustein an beiden Orten. | BL-068 | aus altem Audit, unbestätigt |
| E-06 | Minor | `screens/ProjectionScreen.kt:635` | Sparprojektion: «Ziel» ist in der Legende eine durchgezogene Linie, im Diagramm (Zeile 593) eine gepunktete. | Legende gepunktet. | BL-070 | aus altem Audit, unbestätigt |
| E-07 | Minor | `screens/ProjectionScreen.kt:634` | Sparprojektion: «wie heute» ist in der Legende durchgezogen, im Diagramm (Zeile 608) gestrichelt. | Legende gestrichelt. | BL-070 | aus altem Audit, unbestätigt |
| E-08 | Minor | `screens/LockScreen.kt:102` | Sperrbildschirm: «Entsperren» ist ein Text mit Farbfläche statt eines echten Knopfs, die Fläche beim Drücken ist eckig statt rund, Höhe nicht festgelegt. | Normaler `Button`, 52 dp. | BL-071 | aus altem Audit, unbestätigt |
| F-01 | Major | `BudgetApp.kt:685` | Ein offenes Eingabefenster bleibt trotz App-Sperre bedienbar. Im Test war «Kontostand abgleichen» offen, die App lag gut 2 Minuten im Hintergrund: Der Sperrbildschirm erscheint, das Fenster mit dem Kontostand liegt aber darüber und nimmt weiter Eingaben an. | Beim Sperren offene Fenster verdecken: Sperrbildschirm in ein eigenes Fenster darüber legen oder Eingabefenster beim Sperren schliessen. | BL-001 | aus altem Audit, unbestätigt |
| F-02 | Major | `screens/EditBookingScreen.kt:812` | «Heute nochmals» in der Bearbeitung: Wer vorher etwas geändert hat, verliert die Änderung ohne Rückfrage, und kopiert wird die alte gespeicherte Buchung. Sonst fragt die Maske bei jedem Verlassen nach. | Bei Änderungen zuerst nachfragen oder die geänderten Werte kopieren. | BL-007 | aus altem Audit, unbestätigt |
| F-03 | Major | `BudgetApp.kt:116` | App-Sperre wird nach einem Neuaufbau übergangen: «entsperrt» wird gemerkt, die Zeit im Hintergrund (Zeile 118) nicht. Im Test ist die Sperre eingeschaltet, nach dem Neuaufbau aber offen, ohne Fingerabdruck. Derselbe Weg gilt laut Code, wenn Android die App im Hintergrund beendet und man sie über den App-Wechsler wieder öffnet, auch nach Stunden (auf dem Handy nicht nachgestellt). | Beim Neuaufbau immer gesperrt beginnen oder den Zeitpunkt mitspeichern. | BL-002 | aus altem Audit, unbestätigt |
| F-04 | Minor | `components/InputSheet.kt:44` | Ursache dazu: Alle Eingabefenster (auch `AskSheet`, `DateSheet`) liegen in einem eigenen Fenster über dem App-Inhalt, der Sperrbildschirm liegt im App-Inhalt. | Eine Lösung hier wirkt für alle Fenster. | BL-001 | aus altem Audit, unbestätigt |
| F-05 | Minor | `screens/SettingsScreen.kt:478` | Auswahl der Uhrzeit für Mitteilungen: liegt ebenfalls in einem eigenen Fenster über der Sperre. Zeigt nur Uhrzeiten, nichts Privates. | Wie eben. | BL-001 | aus altem Audit, unbestätigt |
| F-06 | Minor | `screens/LockScreen.kt:41` | Der Sperrbildschirm fängt «Zurück» nicht ab. Beim erneuten Sperren wirkt die Geste auf die Seite darunter: Sie wird verlassen, oder «Eingaben verwerfen?» geht über der Sperre auf. | «Zurück» bei gesperrter App abfangen. | BL-001 | aus altem Audit, unbestätigt |
| F-07 | Minor | `screens/EditBookingScreen.kt:522` | Fälliger Posten, «Überspringen»: Schon eingetippte Änderungen gehen ohne Rückfrage verloren. «Rückgängig» holt nur den Posten zurück. | Bei Änderungen nachfragen. | BL-008 | aus altem Audit, unbestätigt |
| F-08 | Minor | `BudgetViewModel.kt:1683` | Alte Ausgabe ohne Kategorie bearbeiten: Nach dem Speichern kommt keine Bestätigung (neue Ausgaben brauchen eine Kategorie). | Kurze Meldung «Gespeichert». | BL-030 | aus altem Audit, unbestätigt |
| F-09 | Minor | `BudgetViewModel.kt:1684` | Ausgabe in einer Kategorie ohne Budget: ebenso keine Bestätigung. Mit «Und nächste» leeren sich nur die Felder, man sieht nicht, ob gespeichert wurde. | Wie eben, vor allem bei «Und nächste». | BL-030 | aus altem Audit, unbestätigt |
| F-10 | Minor | `screens/EditBookingScreen.kt:371` | Aufteilen geht nur beim Erfassen. Eine gespeicherte Buchung aufzuteilen heisst: Betrag verkleinern, zweite Buchung von Hand anlegen, Zahlung an, Datum und Betrag nochmals tippen. | Aufteilen auch beim Bearbeiten anbieten (ergibt weiterhin zwei Buchungen). | BL-060 | aus altem Audit, unbestätigt |
| F-11 | Minor | `screens/OverviewScreen.kt:238` | «Sicherung fehlgeschlagen», Knopf «Beheben»: öffnet die Einstellungen ganz oben. Die Datensicherung ist der siebte Abschnitt (`screens/SettingsScreen.kt:213`), man muss suchen. | Direkt zum Abschnitt springen. | BL-031 | aus altem Audit, unbestätigt |
| F-12 | Minor | `screens/OverviewScreen.kt:249` | «Daten sichern»: ebenso. Der Knopf sagt «Sichern», sichert aber nicht. | Direkt die Sicherung starten oder zum Abschnitt springen. | BL-031 | aus altem Audit, unbestätigt |
| F-13 | Minor | `screens/OverviewScreen.kt:185` | Hinweis zum Bitpanda-Schlüssel: ebenso, der Abschnitt «Bitcoin-Kurs» liegt weiter unten. | Direkt zum Abschnitt springen. | BL-031 | aus altem Audit, unbestätigt |
| F-14 | Minor | `BudgetViewModel.kt:1524` | Einnahme gespeichert: keine Bestätigung, weder neu noch geändert. | Kurze Meldung «Gespeichert». | BL-030 | aus altem Audit, unbestätigt |
