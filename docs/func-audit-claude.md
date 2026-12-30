<!-- START STECKBRIEF FÜR GEMINI -->
## Domänen-Steckbrief SpendSense (Stand 30.12.2026)

Private Budget-App für Android, eine Person. Herkunft: E = `docs/entscheidungen.md`, C = `CLAUDE.md`, «Yannic» = Entscheid des Nutzers. Vom Nutzer bestätigt am 30.12.2026, alles gilt als Soll.

1. **Objekte:** Buchung (Ausgabe, Einnahme), Übertrag, Bitcoin-Kauf und -Verkauf, Kategorie, Budget, Fixkost, Sparziel, Rückzahlung, Anlass, Favorit; Lohnkonto und höchstens ein Sparkonto. [Doku: E]
2. **Hauptzahlen:** «Frei bis zum Lohn», «Gespart» (laufend «erwartet»), Sparquote, Kontostände, Gesamtvermögen, «Noch zu verteilen», Bitcoin-Gewinn ohne Gebühren. [Doku: E, C]
3. **Frei bis zum Lohn:** Lohnkonto minus offene Fixkosten, Vorerfasstes und reserviertes Geld, plus erwartete Rückzahlungen geteilter Fixkosten. [Doku: E, C]
4. **Frei, Zusatz:** Der noch nicht weggelegte Teil des Sparziels pro Monat geht ab, und die Zahl wird nie negativ; was fehlt, steht als «unter deinen Rücklagen». [Yannic, 18.12.2026]
5. **Ziele und Limiten:** Budget pro Monat oder Kalenderjahr als Maximum mit «Rechne mit», Sparziel pro Monat in % oder CHF, Sparziele mit Termin, Vermögensziel. Die Planung rechnet ohne Durchschnitte; einzige, freiwillige Ausnahme sind der Durchschnitt der letzten 3 Löhne und der Bonus aus früheren Boni. [Doku: E, C; Ausnahme: Yannic, 30.12.2026]
6. **Hauptlisten:** Buchungen nach Tag, «Letzte Bewegungen» (5, bis heute), «Fällig», Fixkosten im Lohnmonat, offene Rückzahlungen, Auswertung, Jahresübersicht. [Doku: E]
7. **Perioden:** Lohnmonat vom gebuchten Lohn bis zum Tag vor dem nächsten. Ausnahmen mit Kalendermonat oder -jahr sind festgelegt. [Doku: C]
8. **Status Fixkost:** offen → vorerfasst → bezahlt, daneben übersprungen und beendet; ein abweichender Betrag wird übernommen oder abgelehnt. [Doku: E]
9. **Status Rückzahlung und Sparziel:** Rückzahlung offen → teilweise → erledigt (oder «Rest übernehme ich»). Sparziel offen → gefüllt → eingelöst. [Doku: E]
10. **Rollen und Berechtigungen:** N/A, eine Person. App-Sperre freiwillig, sperrt beim Start und nach 2 Minuten im Hintergrund. [Doku: E] «Beträge verbergen» gilt für fertige Texte mit Beträgen, nicht für Prozente, Balken und vorausgefüllte Felder. Ausnahme: Das Feld für den Stand des Sparkontos ist dann leer. [Yannic, 30.12.2026]
11. **Netzgrenzen:** Daten nur auf dem Handy. Internet nur für Kurse (Bitpanda, Ersatz CoinGecko und Kraken; Europäische Zentralbank), ohne Netz gilt der letzte Kurs. [Doku: C]
12. **Invarianten Geld:** Kontostand = Startsaldo + alle Bewegungen bis heute. Gespart = Einnahmen − Ausgaben. Überträge und Bitcoin-Käufe ändern «Gespart» nicht. [Doku: E, C]
13. **Invarianten Anteile:** Eigener Anteil liegt zwischen 0 und dem Betrag. Anteil + Rückzahlung = bezahlter Betrag. Teil aus dem Sparziel höchstens so gross wie der eigene Anteil und das Geld im Ziel. Prozente der Aufteilung ergeben 100. [Doku: E]
14. **Invarianten Buchung:** Betrag immer grösser als 0, die Richtung kommt aus der Art. Eine Kategorie mit Buchungen wird ausgeblendet, nie gelöscht. [Doku: E zum Ausblenden; Betrag: Yannic, 30.12.2026]
15. **Invariante Bitcoin:** Ein Verkauf ist höchstens so gross wie der Bestand am gewählten Tag. Der Bestand fällt nie unter 0. [Yannic, 30.12.2026]
16. **Zeitgesteuert:** «Fällig» beim Öffnen, Verpasstes wird nachgeholt (Lohn bis 3 Monate, Bitcoin bis 4 Wochen). Höchstens eine Mitteilung pro Tag, ohne Beträge und Namen. Automatische Sicherung beim Öffnen. [Doku: E] Abstand der Sicherung: 7 Tage. [Yannic, 30.12.2026]
17. **Kauf und Abo:** N/A. **Sync-Konflikte:** N/A. **Hardware:** nur Fingerabdruck oder Displaysperre und Vibration. [Doku: E]
18. **Sicherung:** Datei ersetzt beim Einlesen alles, ältere Dateien bleiben lesbar. Sprache, Darstellung, Mitteilungen und Startwährung gehören nicht hinein. [Doku: C]
19. **Region und Sprachen:** Schweiz; Deutsch (de-CH), Englisch (en-GB), Spanisch (es-MX, «tú»). Beträge immer im Schweizer Format. [Doku: C]
20. **Währung:** Alle Summen in CHF, EUR, MXN und USD nur als Zusatz an der Buchung. [Doku: C]
<!-- ENDE STECKBRIEF FÜR GEMINI -->

# Funktions-Audit 2027-q1 (Claude)

Nach `docs/vorlagen/functional-audit-playbook.md` (v4.1). Geprüfter Stand: `main`, Commit `ef013f5`. Der App-Code ist gleich wie in v1.0.518 (Commit `4b837a9`), seither kam nur Dokumentation dazu.

| Pass | Stand |
|---|---|
| 0 | erledigt am 30.12.2026, Steckbrief bestätigt |
| 1 | erledigt am 30.12.2026 |
| 2A | erledigt am 30.12.2026 |
| 2B | erledigt am 30.12.2026 |
| 3 | erledigt am 30.12.2026 |
| 4 | erledigt am 30.12.2026 |

Pass 0 vergibt keine Fund-IDs. Pass 1 beginnt mit `FC-001`.

## Pflicht-Output 1: End-to-End Funktions- und Prüfmatrix

Pass 4 fasst die 191 Funde aus Pass 1 bis 3 zusammen. Jeder P1- und P2-Fund wurde nochmals am Code nachgeprüft, P0 gab es vorher keinen. Die P3-Funde sind aus den Pässen übernommen und nur teilweise nochmals angeschaut. Es lief kein Test und keine App, alles beruht auf dem Lesen des Codes. Pfade in allen Tabellen ab `app/src/main/java/ch/privat/budget/`, ausser wenn etwas anderes dasteht.

### Abdeckungs-Übersicht

| Bereich | Geprüft |
|---|---|
| Seiten (20) | Übersicht, Buchungen, Lohnmonat, Vermögen, Erfassen und Ändern, Buchungen eines Zeitraums, Kategorie, Kategorien und Budgets, Auswertung, Mein Plan, Jahresübersicht, Sparprojektion, Fixkost, Fixkost bearbeiten, Sparkonto, Bitcoin, Sparziel, Rückzahlungen, Anlass, Einstellungen |
| Ohne eigene Adresse (3) | Filter der Buchungen, Ersteinrichtung, Sperrbildschirm |
| Eingabefenster | Kontostand und Sparkonto abgleichen, Startsaldo, Stand vor SpendSense, Startwährung, Währung und CHF-Betrag, Fixkost wählen, Monat, Lohntag, Datum, Zeitraum, Kategorie, Budgets vorschlagen, Monatslohn, Bonus, Bitcoin-Sparplan, übrige Ausgaben, Sparziel pro Monat, Vermögensziel, einmalige Ausgabe, Annahme zum Kurs, Sparziel, Einzahlen und Abheben, Zurücklegen, Sparkonto einrichten, Anlass, Bitcoin-Startbestand, Bitpanda-Schlüssel, Passwort, alle Rückfragen |
| Zustand | `ui/BudgetViewModel.kt` (das einzige ViewModel), `ui/DueList.kt`, `ui/PayAccount.kt`, `ui/Privacy.kt` |
| Rechnen | alle Bausteine in `util/` |
| Listen (15) | siehe Output 2 |
| Netz | `data/PriceService.kt`, `data/BitpandaApi.kt`, `data/FxService.kt` |
| Daten | `data/AppDatabase.kt`, `data/Daos.kt`, `data/Entities.kt`, `data/Backup.kt`, `data/BackupCrypto.kt`, `data/BackupKeyStore.kt`, `data/AutoBackupFolder.kt` |
| Mitteilungen | `notify/ReminderScheduler.kt`, `notify/ReminderWorker.kt`, `notify/Reminders.kt` |
| Sprachen | `util/Texts.kt`, `util/Lang.kt`, `app/src/main/res/values`, `values-en`, `values-es` |
| In keinem Pass als geprüft aufgeführt | `Color.kt`, `Icons.kt`, `Theme.kt`, `Tokens.kt`, `Type.kt` (nur Aussehen) |

### Core-Journey-Matrix

| Journey | Start -> Schritte -> Ziel | Ergebnis | Fund-IDs |
|---|---|---|---|
| J1 Einkauf | «+» -> Betrag, «Zahlung an», Kategorie -> Speichern -> «Frei», Budget und Buchungen stimmen | Teilweise: Der gerade Weg stimmt, «Heute nochmals», Währungswechsel und Ändern haben Fehler | FC-015, FC-016, FC-020, FC-021, FC-029, FC-170, FC-172, FC-173 |
| J2 Lohntag | Mitteilung oder «Fällig: Lohn» -> Erfassen -> neuer Lohnmonat -> Sparziele füllen | Teilweise: Mit Lohntag am 22. stimmt der Ablauf. Fehler beim Löschen, bei Lohntag 1 oder 2 und bei anderer Kategorie | FC-042, FC-043, FC-045, FC-048, FC-083, FC-094, FC-120, FC-152 |
| J3 Fixkosten bezahlen | «Fällig» -> «Buchen» oder «Alle buchen» -> Haken -> «Frei» unverändert | Teilweise: Buchen stimmt. Nach dem Löschen oder bei zwei offenen Zahlungen nicht | FC-044, FC-047 |
| J4 Anderer Betrag | Buchen -> Lohnmonat -> «Betrag übernehmen» oder «Nein» -> Plan ab diesem Monat | OK. Nur beim Bearbeiten von Hand gibt es Randfälle | FC-030, FC-034, FC-072, FC-171 |
| J5 Geteilte Zahlung | «Kosten teilen» -> Rückzahlungen -> «Erhalten» -> Einnahme -> erledigt | OK. Rechnung stimmt, zwei Texte und ein Eingabefeld nicht | FC-026, FC-147, FC-170 |
| J6 Freitagskauf Bitcoin | «Fällig» oder «+» -> Kauf -> Bestand, Rest bei Bitpanda, Sparziel | Fehlerhaft, sobald sich der Sparplan ändert, mehr gekauft oder verkauft wird | FC-018, FC-022, FC-023, FC-024, FC-046, FC-068, FC-081, FC-082, FC-084, FC-085, FC-086, FC-087, FC-088, FC-089, FC-090 |
| J7 Sparziel füllen und bezahlen | Übertrag -> Ziel -> «Bezahlen» -> Ausgabe -> eingelöst | Fehlerhaft, wenn Geld vom Sparkonto zurückkommt | FC-040, FC-042, FC-069, FC-070, FC-080, FC-096, FC-098, FC-099, FC-134, FC-135, FC-154 |
| J8 Budget ändern | Budgets -> neuer Betrag «gilt ab» -> Lohnmonat, Jahresübersicht, Projektion | Teilweise: Die Rechnung stimmt, drei Erklärungen nicht | FC-035, FC-078, FC-100, FC-139, FC-140, FC-141 |
| J9 Fehler korrigieren | Suchen -> ändern oder löschen -> «Rückgängig» -> Summen stimmen | Teilweise: «Rückgängig» stimmt, wo es eines gibt. Gelöschtes wird nicht wieder fällig | FC-015, FC-024, FC-037, FC-038, FC-039, FC-044, FC-045, FC-046, FC-122, FC-123, FC-124 |
| J10 Handywechsel | Sichern -> neue Installation -> Wiederherstellen -> gleiche Zahlen | Teilweise: Alle Tabellen und Spalten kommen mit. Ein Fehlversuch beendet die Einrichtung | FC-010, FC-011, FC-058, FC-059, FC-137, FC-138, FC-142, FC-143, FC-165, FC-169, FC-177 |

### Explizit entkräftet

| ID | Fund | Grund |
|---|---|---|
| FC-155 | Gleiche Zahl heisst «Vermögen» und «Gesamtvermögen» | So entschieden: Der Link «Vermögen ›» im Kopf (16.12.2026) führt in den Bereich, «Vermögen mit Bitcoin» in der Jahresübersicht ist Yannics Wunsch. Beide stehen in `docs/entscheidungen.md`. |
| FC-160 | Suche spricht von «Bezeichnung» | Entscheid vom 28.12.2026: «Suche, Anlässe, Überträge und Bitcoin behalten das Wort «Bezeichnung».» |
| FC-161 | Anlass: Hilfetext verweist auf die «Bezeichnung» | Derselbe Entscheid vom 28.12.2026. |
| FC-162 | Anlass ohne Buchungen: gleicher alter Feldname | Derselbe Entscheid vom 28.12.2026. |

FC-163 und FC-164 bleiben offen: Der Entscheid nennt für die Auswertung ausdrücklich «Zahlung an». BL-032 in `docs/backlog.md` verlangt für Suche und Anlässe noch das Gegenteil des Entscheids.

### Sauber gelöst

- «Gespart, erwartet» ist auf Übersicht und Lohnmonat dieselbe Rechnung, das Gesamtvermögen auf Übersicht, Vermögen und Sparprojektion dieselbe Zahl.
- Rückerstattungen, eigene Anteile und Zahlungen aus einem Sparziel zählen einmal und mindern «Gespart» nicht doppelt.
- «Buchen» und «Alle buchen» bei Fixkosten sind gegen den Doppeltipp geschützt, Speichern einer Buchung ebenso.
- Budget, Sparziel und Sparquote werden über 100 % nicht gekappt, nur der gezeichnete Balken.
- Monatsende, Schaltjahr, Sommerzeit und Jahreswechsel stimmen.
- Beträge sind durchgehend ganze Rappen, es wird nirgends durch 0 geteilt.
- Löschen mit «Rückgängig» bringt Rückzahlungen und Überträge vollständig zurück.
- Die Sicherung enthält alle 11 Tabellen mit allen Spalten. Bei einem Fehler bleibt der alte Stand.
- Der Bitpanda-Schlüssel geht nur an Bitpanda, die Mitteilungen nennen keine Beträge und Namen.
- Alle Texte sind in drei Sprachen vorhanden, in Spanisch durchgehend mit «tú».

### Blinde Flecken

- Keine laufende App und kein Android-Baukasten: Tests sind gelesen, nicht ausgeführt.
- Nur auf dem Handy zu klären: Tempo beim Doppeltipp (FC-005, FC-016, FC-033, FC-042), Abbruch der Fingerabdruck-Abfrage (FC-004), Vergabe neuer Nummern nach dem Einlesen (FC-137), kurzes Aufblitzen beim Start (FC-051).
- Zustellung der Mitteilungen, Verhalten einzelner Ordner-Anbieter und Vorlesen mit TalkBack.
- Antworten von Bitpanda, CoinGecko, Kraken und der Europäischen Zentralbank wurden nicht abgerufen.
- Englische und spanische Vorschläge in Output 4 hat niemand mit dieser Muttersprache gelesen.

## Pflicht-Output 2: Zahlen-, Listen- und Klartext-Formel-Spiegel

Die Zahlenbeispiele zu den vier Fällen stehen im Anhang, Pass 2A, «Stresstest mit vier Fällen».

### Kennzahlen

| Kennzahl | Klartext-Formel | 4-Fälle-Check (Leer / Normal / >100% / Gegenbewegung) | Konsistenz über Screens | Fund-IDs |
|---|---|---|---|---|
| Frei bis zum Lohn | Lohnkonto − offene Fixkosten − Vorerfasstes − reserviertes Geld − (Sparziel pro Monat − schon weggelegt, mindestens 0) + erwartete Rückzahlungen, mindestens 0 | OK / OK / OK, Fehlbetrag steht daneben / **Fehler: Rückzug vom Sparkonto wird wieder abgezogen** | Nur eine Rechnung, aber abhängig vom Rest bei Bitpanda | FC-044, FC-080, FC-081, FC-082, FC-083, FC-084, FC-086, FC-135 |
| Frei pro Tag | Frei ÷ Tage bis zum Lohn, abgerundet | OK / OK / OK / wie «Frei» | gleich | FC-050 |
| Kontostand Lohnkonto | Startsaldo + alle Bewegungen bis heute − Rest bei Bitpanda | OK / OK / OK / **Fehler bei Verkauf mit Dauerauftrag** | Vergangene Monate in der Jahresübersicht ohne Abzug des Rests | FC-084, FC-086, FC-087, FC-097 |
| Rest bei Bitpanda | Anzahl Überweisungen seit «Ab» × heutiger Betrag − (Käufe − Verkäufe), mindestens 0 | OK / OK / **Fehler: Mehrkauf wird mit der nächsten Überweisung verrechnet** / **Fehler: neuer Betrag und neuer Beginn wirken zurück** | Zwei Rechenwege | FC-084, FC-085, FC-086, FC-087, FC-089 |
| Erwarteter Stand vor dem nächsten Lohn | Lohnmonat: Stand vor dem Lohn + Rückzahlungen + was vom Gesparten bleibt. Jahresübersicht: zusätzlich minus geplanter Übertrag aufs Sparkonto | OK / **zwei Zahlen** / OK / **geplanter Rückweg nach einem Rückzug** | **Verschieden** | FC-096, FC-098 |
| Gespart | eigene Einnahmen − eigener Anteil der Ausgaben, ohne Überträge und Bitcoin | OK / OK / OK / OK | gleich, aber mehrfach ausprogrammiert | FC-118, FC-119 |
| Gespart, erwartet | Gespart + erwartete Einnahmen − offene Fixkosten − Budgetrest | OK / OK / OK / OK | gleich | kein Fund |
| Sparquote | Gespart ÷ Einnahmen × 100, gerundet | OK (keine Angabe) / OK / OK / OK | gleich, an vier Orten ausprogrammiert | FC-116 |
| Sparziel pro Monat, weggelegt | Bitcoin des Monats (mit Dauerauftrag das Grössere von Käufen und Monatsbetrag) + Überträge − Rückzüge + Zurückgelegtes | OK / OK / OK / **siehe «Frei»** | gleich | FC-080, FC-082, FC-135 |
| Budgetbalken | Ausgaben der Kategorie − bezahlte Fixkosten, geteilt durch das Budget; beim Jahresbudget sind die Fixkosten enthalten | OK / OK / OK / OK | Meldung nach dem Speichern weicht ab | FC-100, FC-117, FC-139 |
| Noch zu verteilen | Lohn + 13. ÷ 12 + übrige Einnahmen − Fixkosten − Bitcoin − Rest vom Sparziel − Monatsbudgets − Jahresbudgets ÷ 12 (ohne ihre Fixkosten) | OK / OK / OK, wird negativ gezeigt / OK | gleich | kein Fund |
| Gespart im Jahr, Jahresübersicht | Vergangenes aus Buchungen + laufender Monat erwartet + Planwerte | OK / OK / OK / **Rückzug wird zurückgeplant** | Minus anders gerundet | FC-088, FC-096, FC-104, FC-115 |
| Sparprojektion | heutiges Vermögen + Monat für Monat geplantes Gespartes, ohne Zins und Teuerung | OK / OK / OK / **negative Eingabe wird angenommen** | Sparplan zählt vor seinem Beginn | FC-088, FC-110, FC-111, FC-151 |
| Durchschnittslohn (freiwillig) | Schnitt der letzten bis zu 3 Lohnmonate, ohne den 13. | OK / OK / OK / vorerfasste Löhne zählen mit | Text sagt immer 3 | FC-103, FC-150 |
| Gesamtvermögen | Lohnkonto + Rest bei Bitpanda + Sparkonto + Bitcoin × letzter Kurs | OK / OK / OK / Minus fehlt in der Aufteilung | gleich, Verlauf mit anderem Kurs | FC-050, FC-105, FC-106, FC-107 |
| Bitcoin-Gewinn | Menge × Kurs − bezahlter Betrag, Verkauf nimmt den Kaufpreis anteilig weg | OK / OK / OK / **Verkauf vor dem Startbestand fällt weg** | Prozente abgeschnitten statt gerundet | FC-022, FC-023, FC-024, FC-090, FC-091, FC-092, FC-093, FC-145 |
| Stand der Sparziele | Sparkonto der Reihe nach auf die Ziele verteilt, minus Zahlungen aus dem Ziel | OK / OK / OK / **Vorerfasstes zählt zu früh** | gleich | FC-099, FC-134, FC-136, FC-137 |
| Jahresrückblick | Kalenderjahr, «erfasst ab» aus der Anzahl Monate mit Buchungen | OK / OK / OK / **leerer Monat ergibt falschen Beginn** | Antippen führt in den laufenden Monat | FC-007, FC-102, FC-148 |

### Hauptlisten

| Liste | Klartext-Regel | 4-Fälle-Check | Konsistenz über Screens | Fund-IDs |
|---|---|---|---|---|
| 1 Letzte Bewegungen | die 5 neusten bis heute, Datum neu zuerst | OK | Überträge am selben Tag zuunterst | FC-126, FC-128 |
| 2 Fällig | Offenes nach Datum, Sparziele am Schluss | Leer OK, Gelöschtes fehlt | Lohnmonat bucht den ältesten statt den gezeigten Termin | FC-044, FC-045, FC-046, FC-047, FC-120, FC-121 |
| 3 Buchungen nach Tagen | Kalendermonat, Vorerfasstes oben | OK | Reihenfolge am selben Tag verschieden | FC-126, FC-127, FC-131 |
| 4 Suche und Filter | alle Monate, alle Bedingungen gelten zusammen | ungültige Eingaben still übergangen | Kategorie zeigt andere Summe als ihre Seite | FC-061, FC-062, FC-122, FC-123, FC-124 |
| 5 «Ab …» | alles nach dem laufenden Kalendermonat, alt zuerst | OK | wie Liste 3 | FC-127 |
| 6 Fixkosten im Lohnmonat | jede Zahlung, die in den Lohnmonat fällt | OK, ausser ohne eingetragenen Lohntag am Wochenende | Knopf siehe Liste 2 | FC-047, FC-095 |
| 7 Budgets Monat und Jahr | Kategorien mit Budget über 0 | OK | gleich | kein Fund |
| 8 Auswertung | nur Kategorien mit Summe über 0, Betrag gross zuerst | Gegenbewegung fehlt | **Total weicht vom Lohnmonat ab** | FC-101, FC-125, FC-163, FC-164 |
| 9 Kategorie | Ausgaben und entlastende Rückerstattungen des Lohnmonats | OK | andere Regel als der Filter | FC-122, FC-127 |
| 10 Jahresübersicht | Januar bis Dezember als Lohnmonate | OK | Stand vergangener Monate siehe oben | FC-097, FC-104 |
| 11 Rückzahlungen | geteilte Ausgaben mit offenem Rest, alt zuerst | OK | gleich | kein Fund |
| 12 Sparkonto | alle Überträge samt vorerfassten | OK | gleich | kein Fund |
| 13 Bitcoin | Käufe und Verkäufe, Startbestand am Schluss | OK | Startbestand wirkt wie ein Kauf | FC-129 |
| 14 Sparziele | offen, danach eingelöst | OK | Abgeschlossenes nicht zu öffnen | FC-134, FC-137, FC-154 |
| 15 Mein Plan | Fixkosten nach Rhythmus, dann «Beendet» | OK | gleich | FC-144 |

### Vorzeichen-Konventionen

| Vorgang | Konvention | Konsistenz | Fund-IDs |
|---|---|---|---|
| Ausgabe | Minus vom Lohnkonto mit vollem Betrag, in Summen nur der eigene Anteil | gleich | kein Fund |
| Einnahme | Plus, grün | gleich | kein Fund |
| Rückerstattung | grau, mindert Ausgaben | in Auswertung und Filter nicht überall | FC-122, FC-125 |
| Übertrag | weder Einnahme noch Ausgabe, verschiebt Geld | grünes Plus bei «vom Sparkonto» | FC-128 |
| Bitcoin-Kauf und -Verkauf | Umschichten, zählt zum Sparziel | Verkauf grün, Startbestand mit Minus | FC-128, FC-129 |
| Eingaben | Betrag immer grösser als 0, Richtung aus der Art | mehrere Felder nehmen ein Minus an oder machen still 0 daraus | FC-110, FC-111, FC-112, FC-113, FC-136 |

## Pflicht-Output 3: Priorisiertes Funktions-, Logik- und Wording-Backlog

**So sind die Prioritäten vergeben:** P0 heisst, eine Hauptzahl ist in einem alltäglichen Ablauf ohne Hinweis falsch, oder etwas geht ohne Rückweg verloren. Danach zählt die wirkliche Auswirkung im Alltag. Darum stehen einzelne falsche Übersetzungen (FC-175, FC-176) unter P2, obwohl das Playbook sie unter P1 nennt.

**Lesehilfe:** «Heute» ist gekürzt, der volle Wortlaut mit Zitat und bekannten Nummern steht im Anhang. Aufwand: Klein = wenige Zeilen, Mittel = mehrere Stellen oder ein eigener Test, Gross = neue Daten mit Übernahme der alten.

**Verteilung:** P0 2, P1 10, P2 55, P3 120, zusammen 187 Punkte. Entkräftet: 4. Zusammen 191 Funde.

#### P0: sofort beheben (2)

| ID | Prio | Nachweis | Kategorie | Wo (Screen & Datei) | Heute | Soll | Aufwand |
|---|---|---|---|---|---|---|---|
| FC-080 | P0 | [Belegt] | Zahlen | Übersicht, «Frei bis zum Lohn», `util/FreeToSpend.kt`, `compute` | **Geld vom Sparkonto zurückholen macht nicht freier.** Ein Rückzug zählt als «minus weggelegt» und wird wieder abgezogen, auch wenn kein Sparziel gesetzt ist. Lohnkonto 3'000, kein Sparziel, 1'500 vom Sparkonto geholt: Das Lohnkonto steigt auf 4'500, abgezogen werden aber «Monats-Sparziel, noch offen 1'500», frei bleiben 3'000. Mit Sparziel 1'000 sind es 2'500 «noch offen», also mehr als das ganze Ziel, und frei bleiben 2'000 statt 3'500. | Abgezogen wird höchstens das gesetzte Sparziel, ohne Ziel nichts (Steckbrief Nr. 3 und 4: «noch nicht weggelegter Teil des Sparziels»). Richtig wären 4'500 und 3'500. Kein Test deckt einen Rückzug ab. | Klein |
| FC-084 | P0 | [Belegt] | Zahlen | Sparprojektion, Sparplan; Wirkung auf Übersicht und Vermögen, `util/BtcStanding.kt`, `rest` | **Neuer Sparplan-Betrag gilt rückwirkend.** 7 Überweisungen zu 500, alles gekauft, Rest bei Bitpanda 0. Betrag auf 600 geändert, das Fenster schlägt den alten Beginn vor: Die App rechnet 7 × 600 − 3'500 = 700 bei Bitpanda. Lohnkonto und «Frei» sind sofort 700 zu tief. | Neue Beträge gelten erst ab ihrem Monat (`CLAUDE.md`, Rechenregeln). Richtig bleibt 0. | Gross |

#### P1: wichtig (10)

| ID | Prio | Nachweis | Kategorie | Wo (Screen & Datei) | Heute | Soll | Aufwand |
|---|---|---|---|---|---|---|---|
| FC-001 | P1 | [Belegt] | Verdrahtung | App-Sperre, `ui/BudgetApp.kt`, `BudgetApp` | **Nach einem Neuaufbau öffnet die App ohne Fingerabdruck.** «Gesperrt» wird beim Neuaufbau als «entsperrt» wiederhergestellt, der Zeitpunkt des Verlassens aber geht verloren (0). Die Prüfung verlangt einen Wert grösser als 0 und sperrt darum nie. Betroffen: Wechsel von Hell zu Dunkel im Hintergrund und eine App, die Android im Hintergrund beendet hat. Beispiel: App um 12.00 Uhr verlassen, Android beendet sie, um 18.00 Uhr öffnet sie über die letzten Apps ohne Fingerabdruck. | Nach Ablauf der Frist wird immer gesperrt, auch nach einem Neuaufbau (Zweck der App-Sperre, Pass 0, Punkt 0.4). | Mittel |
| FC-002 | P1 | [Belegt] | Verdrahtung | App-Sperre, alle Eingabefenster, `ui/BudgetApp.kt`, `BudgetApp` | **Ein offenes Fenster liegt vor dem Sperrbildschirm und bleibt bedienbar.** Der Sperrbildschirm ist nur eine Fläche innerhalb der App. Eingabefenster, Rückfragen und das Menü der Uhrzeit sind eigene Android-Fenster und liegen darüber. Beispiel: «Kontostand abgleichen» offen lassen, App verlassen, nach Ablauf der Frist zurück: Das Fenster mit dem Kontostand ist sichtbar und lässt sich speichern, ohne Fingerabdruck. Gegenprobe: Nirgends werden Fenster beim Sperren geschlossen. | Gesperrt ist nichts sichtbar und nichts bedienbar. | Mittel |
| FC-004 | P1 | [Wahrscheinlich] | Verdrahtung | Sperrbildschirm, `ui/BudgetApp.kt`, `LaunchedEffect(locked)` | **Gesperrt ohne Knopf «Entsperren», wenn man die App während der Anfangsanimation verlässt.** Die Abfrage des Fingerabdrucks startet einmal, sobald gesperrt wird, nach der kurzen Animation. Liegt die App in diesem Moment im Hintergrund, bricht Android die Abfrage still ab. Es kommt keine Meldung, und der Knopf «Entsperren» erscheint nur mit einer Meldung. Beim Zurückkehren bleibt `locked` gleich, also startet nichts neu. Beispiel: App öffnen, sofort zu TWINT wechseln, zurück: nur das «S», kein Knopf. | Beim Zurückkehren fragt die App erneut, oder der Knopf ist immer da. | Klein |
| FC-033 | P1 | [Wahrscheinlich] | Daten | Fixkost erfassen, `ui/screens/ProjectionScreen.kt`, `FixedCostScreen` | **Doppeltipp auf «Speichern» legt eine neue Fixkost zweimal an.** Der Knopf hat keine Sperre wie beim Erfassen einer Buchung. Während die Seite ausblendet, legt ein zweiter Tipp nochmals an. Beispiel: Krankenkasse 380.00 steht zweimal im Plan, «Frei bis zum Lohn» ist 380.00 zu tief, und beide werden fällig. Auf dem Gerät nicht geprüft. | Ein Vorgang, eine Fixkost (Schutz wie in der Buchungsmaske). | Klein |
| FC-044 | P1 | [Belegt] | Daten | Buchung löschen, Lohnmonat, «Frei bis zum Lohn», `ui/BudgetViewModel.kt`, `deleteBooking` | **Zahlung einer Fixkost gelöscht: sie wird nicht wieder fällig.** Beim Buchen rückt der Termin um einen Rhythmus vor. Beim Löschen der Buchung bleibt er dort. Beispiel: Miete 1'500.00 versehentlich gebucht, am nächsten Tag gelöscht: Der Termin steht auf dem nächsten Monat, unter «Fällig» kommt nichts, und die Miete dieses Monats fehlt bei den offenen Fixkosten. «Frei bis zum Lohn» ist um 1'500.00 zu hoch. | Nach dem Löschen ist die Zahlung wieder offen, oder die App weist darauf hin (J9: alle Summen stimmen wieder). | Mittel |
| FC-063 | P1 | [Belegt] | Sync | Übersicht, Einstellungen, `ui/screens/BalanceDialog.kt`, `BalanceAdjustDialog` | **Kontostand abgleichen zeigt den Kontostand trotz «Beträge verbergen».** Bei verdeckten Beträgen steht hier «SpendSense zeigt CHF 5'000.00», samt Bitpanda-Rest und Unterschied. Der Text nutzt `Money.format` statt `money()`. | Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026). | Klein |
| FC-064 | P1 | [Belegt] | Sync | Sparkonto abgleichen, `ui/screens/SavingsAccountScreen.kt`, `SavingsBalanceSheet` | **Sparkonto abgleichen zeigt den Stand im Text trotz «Beträge verbergen».** Die Zeile «Laut SpendSense: CHF 8'000.00» bleibt lesbar. | Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026). | Klein |
| FC-066 | P1 | [Belegt] | Sync | Mein Plan, Monatslohn, `ui/screens/ProjectionScreen.kt`, `SalaryDialog` | **Fenster «Monatslohn» zeigt früheren Lohn und Durchschnitt trotz «Beträge verbergen».** Lesbar bleiben der Durchschnitt, der bisherige Lohn und der bisherige 13. Monatslohn, zum Beispiel «6'000.00». | Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026). | Klein |
| FC-085 | P1 | [Belegt] | Zahlen | Sparprojektion, Sparplan «Ab», `ui/screens/ProjectionScreen.kt`, `BtcPlanDialog` | **Neuer Beginn beim Sparplan löscht den Rest bei Bitpanda.** 500 überwiesen, noch nicht gekauft. Wird für den neuen Betrag «Ab» nächster Monat gewählt, vergisst die App die alten Überweisungen: Der Rest fällt von 500 auf 0, das Lohnkonto steht 500 zu hoch. | Der bisherige Betrag bleibt bis zum neuen Beginn gespeichert, der Rest bleibt 500 (`CLAUDE.md`: neue Beträge gelten erst ab ihrem Monat). | Mittel |
| FC-086 | P1 | [Belegt] | Zahlen | Vermögen, Bitpanda und Lohnkonto, `util/BtcStanding.kt`, `rest` | **Mehr gekauft als überwiesen: Der Überschuss frisst die nächste Überweisung.** Lohnkonto 5'000, Dauerauftrag 300, im ersten Monat für 500 gekauft (200 zusätzlich vom Lohnkonto). Rest 0, richtig. Nach der nächsten Überweisung rechnet die App 600 − 500 = 100 statt 300. Das Lohnkonto zeigt 4'400, auf der Bank sind 4'200. | Der Rest wird der Reihe nach geführt und nie unter 0 vorgetragen: 300 − 500 ergibt 0, plus 300 ergibt 300 (Steckbrief Nr. 12: Der Kontostand entspricht allen Bewegungen). | Mittel |

#### P2: Verbesserungen (55)

| ID | Prio | Nachweis | Kategorie | Wo (Screen & Datei) | Heute | Soll | Aufwand |
|---|---|---|---|---|---|---|---|
| FC-003 | P2 | [Belegt] | Verdrahtung | Sperrbildschirm, `ui/screens/LockScreen.kt`, `LockScreen` | **Die Zurück-Geste wirkt hinter dem Sperrbildschirm.** Der Sperrbildschirm fängt «Zurück» nicht ab (kein `BackHandler` in dieser Datei). Die Geste geht an die verdeckte Seite: Sie schliesst eine Unterseite oder öffnet «Eingaben verwerfen?» vor der Sperre. | Gesperrt führt «Zurück» aus der App und ändert dahinter nichts. | Klein |
| FC-005 | P2 | [Wahrscheinlich] | Verdrahtung | Alle Unterseiten, `ui/BudgetApp.kt`, `NavHost` | **Doppeltipp auf Zurück oder ✕ springt zwei Seiten zurück oder leert die Anzeige.** Alle 16 Rückwege rufen `popBackStack` ohne Schutz auf, `dropUnlessResumed` kommt nirgends vor. Während der Übergangs-Animation bleibt die alte Seite kurz antippbar. Ein zweiter Tipp entfernt noch eine Seite: Aus Übersicht → Einstellungen wird eine leere Fläche, weil auch die Übersicht verschwindet. Gegenprobe: Die Animation ist kurz (rund 0,25 Sekunden), auf dem Gerät nicht geprüft. | Ein Rückweg schliesst genau eine Seite, die Startseite bleibt. | Mittel |
| FC-006 | P2 | [Belegt] | Verdrahtung | Mitteilung, `notify/ReminderWorker.kt`, `ReminderWorker` | **Eine Mitteilung antippen verwirft eine offene Eingabe.** Mit diesen Angaben und ohne besonderen Startmodus im Manifest schliesst Android die laufende App-Ansicht und baut sie neu auf. Beispiel: Ausgabe mit 84.50 halb erfasst, um 18.00 Uhr kommt eine Mitteilung, antippen: Die Übersicht erscheint, die Eingabe ist weg, ohne «Eingaben verwerfen?». | Die Mitteilung holt die offene App nur nach vorn (Entscheid: Sie öffnet nur die App, ohne Ziel). | Mittel |
| FC-007 | P2 | [Belegt] | Verdrahtung | Übersicht, Jahresrückblick, `ui/screens/OverviewScreen.kt`, `YearReviewCard` | **Jahresrückblick: «Grösste Ausgaben» öffnen den laufenden Lohnmonat statt das Jahr.** Die Karte zeigt Jahressummen, der Tipp übergibt aber keinen Zeitraum. Beispiel: «Ferien 4'200.00» im Rückblick 2026, antippen im Januar 2027: Die Kategorie zeigt den laufenden Lohnmonat mit 0.00. Gegenprobe: Die Seite `month` kann Jahr und Kategorie zusammen, der Weg fehlt nur hier. | Antippbares zeigt die passenden Inhalte (`CLAUDE.md`, Design), hier die Buchungen der Kategorie im Jahr. | Klein |
| FC-011 | P2 | [Belegt] | Verdrahtung | Ersteinrichtung, `ui/screens/SetupScreen.kt`, `SetupScreen` | **«Wiederherstellen» beendet die Einrichtung, bevor das Ergebnis feststeht.** Nach der Dateiwahl gilt die Einrichtung sofort als erledigt. Wählt man die falsche Datei oder bricht beim Passwort ab, steht man in einer leeren App, und die Einrichtung kommt nicht wieder. | Beendet wird erst nach erfolgreichem Einlesen. | Mittel |
| FC-015 | P2 | [Belegt] | Daten | Buchung bearbeiten, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | **«Heute nochmals» verwirft Änderungen und kopiert den alten Stand.** Kopiert wird die gespeicherte Buchung, danach schliesst die Seite. Beispiel: Betrag von 20.00 auf 25.00 geändert, «Heute nochmals»: Die Kopie hat 20.00, die Änderung ist weg, ohne Rückfrage. | Bei Änderungen zuerst fragen, wie beim ✕. | Klein |
| FC-016 | P2 | [Wahrscheinlich] | Daten | Buchung bearbeiten, `ui/BudgetViewModel.kt`, `duplicateBooking` | **Doppeltipp auf «Heute nochmals» erstellt zwei Kopien.** Anders als «Speichern» hat dieser Knopf keine Sperre (`saving`). Während die Seite ausblendet, wirkt ein zweiter Tipp nochmals. «Rückgängig» nimmt nur die letzte Kopie zurück. Auf dem Gerät nicht geprüft. | Ein Vorgang, eine Buchung. | Klein |
| FC-017 | P2 | [Belegt] | Daten | Fälliges erfassen, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | **«Überspringen» verwirft Eingetipptes ohne Rückfrage.** Der Knopf prüft nicht, ob etwas eingetippt wurde. Beispiel: Lohn mit Zuschlägen eingetippt, daneben getroffen: Der Lohn gilt als übersprungen, der Betrag ist weg. «Rückgängig» holt nur den fälligen Posten zurück. | Bei Änderungen zuerst fragen, wie beim ✕. | Klein |
| FC-018 | P2 | [Belegt] | Daten | Bitcoin erfassen, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | **Bitcoin-Kauf: der eingetippte Betrag springt nach einem Neuaufbau auf den letzten Kauf zurück.** Die Vorbelegung läuft bei jedem Aufbau der Seite und schaut nicht, ob schon etwas im Feld steht. Beispiel: letzter Kauf 100.00, neu 250.00 getippt, zur Bitpanda-App gewechselt, Android baut SpendSense neu auf: Im Feld steht wieder 100.00. Die Menge bleibt, gespeichert würde ein falscher Kaufpreis. | Eingetipptes bleibt, Vorbelegung nur beim ersten Öffnen. | Klein |
| FC-020 | P2 | [Belegt] | Daten | Buchung bearbeiten, `ui/screens/EditBookingScreen.kt`, `categoryOk` | **Eine bestehende Ausgabe lässt sich ohne Kategorie speichern.** Die Pflicht gilt nur für neue Ausgaben. Ein zweiter Tipp auf die gewählte Kategorie wählt sie ab, ebenso der Wechsel Ausgabe → Einnahme → Ausgabe. Beispiel: Einkauf 60.00 unter Lebensmittel geöffnet, Kachel aus Versehen nochmals berührt, Datum geändert, gespeichert: Die 60.00 fehlen im Budget Lebensmittel, ohne Hinweis. | Hatte die Ausgabe eine Kategorie, bleibt sie Pflicht, wie beim Erfassen. | Klein |
| FC-021 | P2 | [Belegt] | Zahlen | Erfassen, `ui/screens/EditBookingScreen.kt`, `foreign` | **Von Fremdwährung zu Bitcoin: aus MXN 500 wird CHF 500.** Beim Wechsel der Art auf Bitcoin gilt die Währung nicht mehr, die Zahl im Feld bleibt aber stehen. Beispiel: 500 mexikanische Pesos (rund CHF 23) getippt, dann auf Bitcoin gewechselt: Das Feld bedeutet jetzt CHF 500. | Beim Wechsel wird umgerechnet oder das Feld geleert. | Klein |
| FC-022 | P2 | [Belegt] | Zahlen | Bitcoin-Verkauf, `ui/screens/EditBookingScreen.kt`, `available` | **Bitcoin-Verkauf mit früherem Datum prüft den heutigen Bestand.** Beispiel: Am 1. März 0.010 BTC im Bestand, heute 0.050. Ein Verkauf von 0.030 mit Datum 1. März wird angenommen, obwohl damals nur 0.010 da waren. | Es gilt der Bestand am gewählten Tag (Entscheid von Yannic, 30.12.2026). | Klein |
| FC-023 | P2 | [Belegt] | Zahlen | Bitcoin bearbeiten, `ui/screens/EditBookingScreen.kt`, `ownSaleSats` | **Ein Kauf lässt sich in einen Verkauf umwandeln, der nicht gedeckt ist.** Beim Bearbeiten wird nur ein eigener Verkauf herausgerechnet, ein eigener Kauf nicht. Beispiel: einziger Kauf 0.010 BTC, auf «Verkauf» umgestellt: Die App hält 0.010 für verfügbar, obwohl genau dieser Kauf damit wegfällt. Gespeichert ist ein Verkauf ohne Bestand, das Lohnkonto erhält trotzdem den Erlös. | Der bearbeitete Kauf zählt bei der Prüfung nicht mit. | Klein |
| FC-024 | P2 | [Belegt] | Zahlen | Bitcoin, `util/Btc.kt`, `position` | **Einen Kauf löschen oder verkleinern, dessen Bitcoin schon verkauft sind, geht ohne Hinweis.** `deleteBtc`, `saveBtc` und `saveBtcOpening` prüfen spätere Verkäufe nicht. Die Rechnung kappt den Verkauf dann still. Beispiel: Kauf 0.020 BTC, später Verkauf 0.015 für CHF 1'200, Kauf auf 0.010 geändert: Vom Verkauf zählen im Bestand nur 0.010, das Lohnkonto behält die ganzen CHF 1'200. Bestand und Gewinn stimmen nicht mehr mit den Buchungen überein. | Hinweis oder Sperre, wenn spätere Verkäufe nicht mehr gedeckt sind (gleiche Regel wie beim Verkauf). | Klein |
| FC-030 | P2 | [Belegt] | Daten | Fixkost erfassen und ändern, `ui/screens/ProjectionScreen.kt`, `FixedCostScreen` | **Fixkost erfassen: Android baut neu auf, alles Eingetippte ist weg.** Alle Felder dieser ganzen Seite werden nur im Speicher gehalten, beim Erfassen einer Buchung dagegen gesichert. Beispiel: Versicherung mit Betrag, Rhythmus und Termin eingetippt, beim Nachsehen in der Bank-App wechselt das Handy auf Dunkel: Die Seite ist leer. Beim Bearbeiten steht wieder der alte Stand. Lädt der Plan nach einem Neustart erst später, können die Felder auch beim Bearbeiten leer bleiben. | Eingaben überleben den Neuaufbau wie beim Erfassen einer Buchung. | Mittel |
| FC-034 | P2 | [Belegt] | Daten | Fixkost bearbeiten, `ui/screens/ProjectionScreen.kt`, `onEnd` | **«Fixkost beenden» verwirft ungespeicherte Änderungen still.** Gespeichert wird nur das Ende, auf Basis des alten Stands. Beispiel: Betrag von 49.00 auf 59.00 geändert, dann beendet per März: Bis März wird weiter mit 49.00 gerechnet, ohne Hinweis. | Änderungen mitspeichern oder zuerst fragen. | Klein |
| FC-037 | P2 | [Belegt] | Daten | Kontostand abgleichen, `ui/BudgetViewModel.kt`, `setOpeningBalance` | **Startsaldo des Lohnkontos wird ohne «Rückgängig» überschrieben.** Beispiel: Beim Abgleichen 1'250 statt 12'500 getippt, «Startsaldo anpassen»: Kontostand und Vermögen aller Tage sind verschoben, der alte Wert ist nirgends mehr sichtbar. | Meldung mit «Rückgängig», wie beim Buchen des Unterschieds. | Klein |
| FC-038 | P2 | [Belegt] | Daten | Sparkonto abgleichen, `ui/BudgetViewModel.kt`, `setSavingsBalance` | **Startsaldo des Sparkontos wird ohne «Rückgängig» überschrieben.** Gleicher Fall wie beim Lohnkonto: Ein Tippfehler verschiebt auch das Geld, das den Sparzielen zugeteilt ist, ohne Weg zurück. | Meldung mit «Rückgängig». | Klein |
| FC-039 | P2 | [Belegt] | Daten | Bitcoin-Startbestand, `ui/BudgetViewModel.kt`, `saveBtcOpening` | **Bitcoin-Startbestand «Entfernen» ohne «Rückgängig».** Der Bestand und sein Kaufpreis werden sofort gelöscht, ohne Meldung. Beim Löschen eines Kaufs gibt es «Rückgängig». | Löschen immer mit «Rückgängig» (`CLAUDE.md`, Rechenregeln). | Klein |
| FC-042 | P2 | [Wahrscheinlich] | Daten | Übersicht, Fällig, `ui/BudgetViewModel.kt`, `handleDue` | **Doppeltipp auf «Zurücklegen» legt zweimal zurück.** Bei Fixkosten prüft die App, ob der Termin schon abgehakt ist, bei Sparzielen nicht. Beispiel: 200.00 zurücklegen, zwei schnelle Tipps: zwei Überträge zu 200.00, «Rückgängig» entfernt nur den letzten. Auf dem Gerät nicht geprüft. | Schon Erledigtes kein zweites Mal ausführen, wie bei Fixkosten. | Klein |
| FC-043 | P2 | [Belegt] | Zahlen | Übersicht, Fällig, `ui/BudgetViewModel.kt`, `handleDue` | **Lohntag am 1. oder 2. und Wochenende: «Fällig» wird im falschen Monat abgehakt.** Gemerkt wird der Monat des Zahltags statt der Lohnmonat. Beispiel: Lohntag 1., der 1. November 2026 ist ein Sonntag, bezahlt wird am Freitag, 30. Oktober. «Überspringen» merkt Oktober, der Novemberlohn bleibt fällig, beliebig oft. Beim 13. Monatslohn im Januar trifft es das Jahr. Gegenprobe: Mit einem Lohntag ab dem 3. tritt der Fall nicht auf. Beim Nachprüfen zusätzlich gesehen [Wahrscheinlich]: Ist der Lohn schon gebucht, hakt die App von selbst den falschen Monat ab, und jedes Schreiben löst die Rechnung erneut aus. Das könnte sich endlos wiederholen. | Gemerkt wird der Monat, zu dem der Lohn gehört. | Mittel |
| FC-045 | P2 | [Belegt] | Daten | Buchung löschen, Übersicht, `ui/BudgetViewModel.kt`, `deleteBooking` | **Lohnbuchung gelöscht: der Lohn wird nicht wieder fällig.** Der Vermerk «Lohn dieses Monats erledigt» bleibt nach dem Löschen stehen. Beispiel: Lohn beim falschen Datum gebucht, gelöscht, um ihn neu zu erfassen: Er fehlt unter «Fällig», und nichts erinnert mehr daran. Der Lohnmonat beginnt wieder am üblichen Lohntag. Dasselbe gilt beim 13. Monatslohn. | Ohne Lohnbuchung ist der Lohn wieder fällig. | Mittel |
| FC-047 | P2 | [Belegt] | Verdrahtung | Lohnmonat, Fixkosten, `ui/screens/SavingsScreen.kt`, `dueItem` | **Lohnmonat: «Buchen» neben dem Dezember bucht die offene Zahlung vom November.** Die Zeile sucht den fälligen Posten nur nach der Fixkost, nicht nach dem Monat. Sind zwei Zahlungen offen, liefert «Fällig» die ältere. Beispiel: Internet vom 25. November nie gebucht. In der Zeile «Fällig am 25. Dez.» «Buchen» antippen: Gebucht wird der 25. November, die Zeile vom Dezember bleibt offen und wirkt wie nicht ausgeführt. | Der Knopf bucht die Zahlung, neben der er steht. | Klein |
| FC-048 | P2 | [Belegt] | Verdrahtung | Mitteilungen, `notify/Reminders.kt`, `forToday` | **Keine Mitteilung am Fälligkeitstag, wenn ein älterer Posten noch offen ist.** «Fällig» führt pro Lohn, Kauftag und Fixkost nur den ältesten offenen Posten mit dem Zusatz «und weitere». Gemeldet wird nur, was das Datum von heute trägt. Beispiel: Bitcoin-Kauf vom letzten Freitag weder erfasst noch übersprungen: Diesen Freitag kommt keine Mitteilung, bis der alte erledigt ist. Gegenprobe: Verpasstes wird bewusst nicht gemeldet, hier geht es aber um den heutigen Termin. | Ist heute etwas fällig, kommt die Mitteilung, unabhängig von älteren Posten. | Klein |
| FC-050 | P2 | [Belegt] | Sync | Übersicht und alle Bereiche, `ui/BudgetViewModel.kt`, `state` | **App über Mitternacht offen: Vermögen und Kontostand rechnen mit gestern.** Der heutige Tag wird nur beim Berechnen gelesen und beim Zurückkehren in die App aufgefrischt. Bleibt sie sichtbar offen, stimmt er nicht mehr. Beispiel: Vorerfasste Ausgabe von 90.00 für morgen: Um 00.05 Uhr fehlt sie im Kontostand, bis etwas gebucht oder die App gewechselt wird. | Beim Tageswechsel rechnen alle Seiten mit dem neuen Tag. | Mittel |
| FC-058 | P2 | [Belegt] | Daten | Sicherung mit Passwort, `ui/BudgetViewModel.kt`, `setBackupPassword` | **Passwort ändern schlägt fehl: bis zum Neustart wird ohne Schutz gesichert.** Misslingt das Ändern, steht der Schutz auf «aus», obwohl das alte Passwort noch gespeichert ist. Sicherungen entstehen bis zum Neustart unverschlüsselt. Danach gilt wieder das alte Passwort. Selten, aber die Datei enthält alle Finanzdaten. | Bei einem Fehler bleibt der bisherige Schutz bestehen. | Klein |
| FC-065 | P2 | [Belegt] | Sync | Sparkonto abgleichen, `ui/screens/SavingsAccountScreen.kt`, `SavingsBalanceSheet` | **Sparkonto abgleichen: das Feld ist mit dem Stand vorausgefüllt.** Das Feld zeigt den ganzen Kontostand, auch wenn Beträge verborgen sind. Beim Lohnkonto startet dasselbe Feld leer. | Verdeckt oder leer. Es ist die einzige Ausnahme bei vorausgefüllten Feldern (Entscheid vom 30.12.2026). | Klein |
| FC-067 | P2 | [Belegt] | Sync | Mein Plan, Bonus, `ui/screens/ProjectionScreen.kt`, `BonusDialog` | **Fenster «Bonus» zeigt den Durchschnitt trotz «Beträge verbergen».** Der Bonus pro Jahr steht offen im Hinweistext. | Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026). | Klein |
| FC-068 | P2 | [Belegt] | Sync | Bitcoin-Verkauf, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | **Bitcoin-Verkauf zeigt den Bestand trotz «Beträge verbergen».** Die ganze Menge steht unter dem Feld, auch in der Warnung «Du hast nur …». | Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026). | Klein |
| FC-069 | P2 | [Belegt] | Sync | Erfassen, Bezahlen aus Sparziel, `ui/screens/EditBookingScreen.kt`, `ShareLine` | **Sparziel bezahlen zeigt den gesparten Betrag trotz «Beträge verbergen».** Die Zeilen mit dem Anteil aus dem Ziel und dem eigenen Anteil sind lesbar. | Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026). | Klein |
| FC-070 | P2 | [Belegt] | Sync | Sparziel, Einzahlen und Abheben, `ui/screens/Goals.kt`, `GoalMoveDialog` | **Sparziel: «Höchstens» und Monatsbetrag bleiben trotz «Beträge verbergen» lesbar.** Beim Abheben steht der ganze gesparte Betrag da, beim Einzahlen der Monatsbetrag. | Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026). | Klein |
| FC-071 | P2 | [Belegt] | Sync | Bitcoin-Startbestand, `ui/screens/BtcOpeningDialog.kt`, `BtcOpeningDialog` | **Bitcoin-Startbestand zeigt den heutigen Wert trotz «Beträge verbergen».** Der Wert des Bestands in CHF steht offen im Hinweistext. | Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026). | Klein |
| FC-081 | P2 | [Belegt] | Zahlen | Übersicht, «Frei bis zum Lohn», `ui/BudgetViewModel.kt`, `setAsideIn` | **Vorerfasster Bitcoin-Kauf wird doppelt abgezogen.** Ohne Dauerauftrag: Lohnkonto 4'000, Sparziel 1'000, Kauf von 200 auf nächste Woche vorerfasst. Abgezogen werden die 200 als Vorerfasstes und zusätzlich das ganze Sparziel: frei 2'800. Am Kauftag springt die Zahl ohne Zutun auf 3'000. Ein vorerfasster Übertrag aufs Sparkonto über 200 ergibt dagegen sofort 3'000. | Vorerfasste Käufe vor dem nächsten Lohn zählen wie vorerfasste Überträge schon als weggelegt, frei wären durchgehend 3'000 (Steckbrief Nr. 3 und 4; `docs/entscheidungen.md`: der Bitcoin-Kauf zählt zum Sparziel). | Mittel |
| FC-082 | P2 | [Belegt] | Zahlen | Übersicht, «Frei bis zum Lohn», `ui/BudgetViewModel.kt`, `setAsideIn` | **Käufe aus dem Bitpanda-Guthaben des Vormonats zählen nochmals als weggelegt.** Dauerauftrag 300 pro Monat, aus dem Vormonat liegen noch 100 bei Bitpanda, diesen Monat werden 400 gekauft. Vom Lohn gingen nur 300 weg, die App zählt 400. Lohnkonto 4'000, Sparziel 1'000: noch offen 600 statt 700, frei 3'400 statt 3'300. | Es zählt, was wirklich vom Lohnkonto abging: der Monatsbetrag plus Käufe über das Guthaben hinaus, wie in der Karte «Lohnkonto» (Entscheid vom 28.12.2026, `PayAccount.btc`). Im Beispiel 300 statt 400. | Mittel |
| FC-087 | P2 | [Belegt] | Zahlen | Bitcoin verkaufen, Übersicht, Vermögen, `ui/BudgetViewModel.kt`, `btcRest` | **Bitcoin-Verkauf mit Dauerauftrag: Der Erlös erscheint bei Bitpanda statt auf dem Lohnkonto.** Lohnkonto 4'700, Bitpanda 300, Verkauf für 1'000. Das Lohnkonto bleibt bei 4'700, Bitpanda steigt auf 1'300. Ohne Dauerauftrag stiege das Lohnkonto auf 5'700. | Das Formular fragt «Was aufs Lohnkonto kommt», und `docs/entscheidungen.md` hält fest, dass das Geld aufs Lohnkonto kommt: 5'700 und 300. Ob der Erlös in Wirklichkeit zuerst bei Bitpanda bleibt, muss Yannic sagen. | Mittel |
| FC-088 | P2 | [Belegt] | Zahlen | Jahresübersicht, Sparprojektion, `util/YearPlan.kt`, `compute` | **Später beginnender Sparplan wird in der Planung schon ab jetzt abgezogen.** Im Januar einen Dauerauftrag von 300 ab Mai eingetragen. Die Jahresübersicht plant ihn auch von Januar bis April, das erwartete Lohnkonto Ende April ist 4 × 300 = 1'200 zu tief und Bitcoin um gleich viel zu hoch. «Gespart» bleibt richtig, weil es nur umgeschichtet wird. | Der Betrag zählt erst ab seinem Beginn (`CLAUDE.md`: neue Beträge gelten erst ab ihrem Monat). | Mittel |
| FC-090 | P2 | [Belegt] | Zahlen | Vermögen, Bitcoin, `util/Btc.kt`, `position` | **Verkauf vor dem Datum des Startbestands wird im Bestand übergangen.** Der Startbestand trägt den Tag der Eingabe. Startbestand 0.5 BTC am 20.12. eingetragen, danach Verkauf von 0.1 BTC mit Datum 10.12. erfasst: Der Bestand bleibt 0.5 statt 0.4, der Erlös kommt trotzdem dazu. Die Vermögenskurve rechnet mit 0.4. | Der Startbestand gilt vor allen Käufen und Verkäufen, der Bestand ist 0.4 (Steckbrief Nr. 15). | Klein |
| FC-094 | P2 | [Belegt] | Zahlen | Lohnmonat, alle Monatszahlen, `util/PayPeriod.kt`, `of` | **Lohntag am 1. oder 2. und Wochenende: Der Lohn landet im alten Lohnmonat.** Lohntag 1. Der 1.5.2027 ist ein Samstag, der Lohn kommt am 30.4. Der Mai beginnt laut App am 30.4., der 30.4. selbst wird aber dem April zugeordnet. Der April erhält zwei Löhne (10'000 statt 5'000), der Mai keinen. 2027 betrifft das Lohntag 1 im Mai und August, Lohntag 2 im Mai. | Der Lohnmonat geht vom gebuchten Lohn bis zum Tag vor dem nächsten (Steckbrief Nr. 7): Der 30.4. gehört zum Mai. Nur von Belang, falls der Lohntag je auf den 1. oder 2. fällt. | Mittel |
| FC-096 | P2 | [Belegt] | Zahlen | Jahresübersicht, «Aufs Sparkonto», `util/YearPlan.kt`, `wantedTransfer` | **Jahresübersicht plant einen Rückzug vom Sparkonto wieder zurück.** Kein Sparziel, 1'500 vom Sparkonto geholt: Geplant werden 1'500 «Aufs Sparkonto», das erwartete Lohnkonto ist 1'500 zu tief und das Sparkonto 1'500 zu hoch. | Geplant wird höchstens das gesetzte Ziel, ohne Ziel 0. Gleiche Ursache wie FC-080, eigene Stelle. | Klein |
| FC-097 | P2 | [Belegt] | Zahlen | Jahresübersicht, Monat aufgeklappt, `ui/screens/YearScreen.kt`, `balanceLines` | **«Stand am …» für vergangene Monate zeigt das Lohnkonto ohne Abzug des Bitpanda-Guthabens.** 300 liegen Ende Monat noch bei Bitpanda. Die Jahresübersicht zeigt Lohnkonto 5'000, die Karte im Lohnmonat für denselben Zeitpunkt «Vor dem Lohn» 4'700. | Eine Zahl für denselben Tag: 4'700 (Steckbrief Nr. 12; das Bitpanda-Guthaben ist überall sonst vom Lohnkonto getrennt). | Klein |
| FC-098 | P2 | [Belegt] | Zahlen | Lohnmonat, Karte «Lohnkonto»; Jahresübersicht, `ui/PayAccount.kt`, `end` | **Zwei verschiedene erwartete Kontostände vor dem nächsten Lohn.** Vor dem Lohn 1'000, erwartet gespart 1'200, Bitcoin 300, Sparziel 1'000, noch nichts überwiesen. Der Lohnmonat erwartet am Ende 1'000 + 1'200 − 300 = 1'900. Die Jahresübersicht zieht auch die noch geplanten 700 aufs Sparkonto ab und zeigt 1'200. | Beide Seiten nennen für denselben Tag denselben Betrag oder sagen, dass der geplante Übertrag fehlt (Prüfpunkt seitenübergreifender Abgleich, Steckbrief Nr. 12). | Mittel |
| FC-099 | P2 | [Belegt] | Zahlen | Vermögen, Sparziele, `ui/BudgetViewModel.kt`, `goalSpent` | **Vorerfasste Zahlung aus einem Sparziel macht andere Ziele vorübergehend voller.** Sparkonto 3'000, Ziel A 2'000 (voll), Ziel B 3'000 mit 1'000. Für nächste Woche ist eine Zahlung von 1'500 aus A vorerfasst. A sinkt sofort, das Sparkonto noch nicht: B springt von 1'000 auf 2'500 und fällt am Zahltag wieder auf 1'000. | Vorerfasstes zählt erst an seinem Datum (`CLAUDE.md`, Rechenregeln), oder das Geld bleibt bis dahin für A reserviert. B zeigt durchgehend 1'000. | Mittel |
| FC-110 | P2 | [Belegt] | Zahlen | Sparprojektion, übrige Ausgaben, `ui/screens/ProjectionScreen.kt`, `VariableDialog` | **«Übrige Ausgaben» nimmt negative Beträge an.** −100 statt 100 eingetippt: Die Planung rechnet jeden Monat 100 mehr Gespartes statt 100 weniger, im Jahr 2'400 Unterschied, ohne Hinweis. | Nur Beträge ab 0 zulassen, sonst «Ungültiger Betrag» wie bei den anderen Feldern. | Klein |
| FC-120 | P2 | [Belegt] | Semantik | alle Seiten mit Lohnmonat, «Fällig», `ui/BudgetViewModel.kt`, `salaryCategoryId`, `rememberSalaryCategory` | **Eine andere Lohn-Kategorie verschiebt alle früheren Lohnmonate.** Die App kennt immer nur eine Lohn-Kategorie, und sie gilt rückwirkend. Welche es ist, bestimmt die letzte Wahl bei «Fällig: Lohn», sonst der Name. Wer den Lohn einmal unter «Bonus & 13. Monatslohn» bucht, die Kategorie «Lohn» ausblendet oder sie ohne gemerkte Wahl in «Gehalt» umbenennt, ändert damit die Lohn-Kategorie. Alle früheren Löhne zählen dann nicht mehr als Lohn. | Umbenennen, Ausblenden oder eine einmalige andere Wahl ändert Vergangenes nicht (Regel «Vergangenes kommt immer aus den Buchungen», `CLAUDE.md`; Umbenennen und Ausblenden sind laut `docs/entscheidungen.md` normale Aktionen). | Mittel |
| FC-122 | P2 | [Belegt] | Listen | Buchungen, Suche und Filter, `ui/screens/BookingFilter.kt`, `BookingFilter.matches` | **Suche nach Kategorie lässt entlastende Rückerstattungen weg.** Kleider für 200 gekauft, 80 für die Rücksendung zurück, der Kategorie «Kleider» zugeordnet. Die Kategorie-Seite zeigt zwei Buchungen und 120. Der Filter «Kleider» zeigt eine Buchung und 200, auch bei «Alle» Arten. Der Filter schaut nur auf die eigene Kategorie der Einnahme, die Seiten hinter der Auswertung auch auf die entlastete. | Dieselbe Kategorie ergibt überall dieselben Buchungen und dieselbe Summe. Rückerstattungen mit Kategorie entlasten diese (`docs/entscheidungen.md`, `refundCategoryId`). | Mittel |
| FC-125 | P2 | [Belegt] | Listen | Auswertung, Kopf «Ausgaben» und Rangliste, `ui/screens/AnalysisScreen.kt`, `byCategory` | **Auswertung zählt nur Kategorien im Plus.** Essen 600, dazu 80 für eine Rücksendung aus dem Vormonat (Kategorie «Kleider»): Unter Lohnmonat stehen 520 Ausgaben, in der Auswertung 600. Kategorien mit Minus fallen weg, ebenso jede Rückerstattung ohne Kategorie. Der Wechsel auf «Zahlung an» filtert nochmals anders, die Zeilen dort können deshalb ein anderes Total ergeben als der Kopf. Antippen eines Balkens darunter («Letzte 12 Monate») zeigt für denselben Monat wieder 520. | «Ausgaben» eines Lohnmonats ist überall dieselbe Zahl. Was entlastet, aber keinen Balken haben kann, ist als eigene Zeile sichtbar. | Mittel |
| FC-137 | P2 | [Wahrscheinlich] | Daten | Datensicherung einlesen, `data/Backup.kt`, `Backup.import` | **Nach dem Einlesen auf einem neuen Handy erbt ein neues Sparziel alte Zahlungen.** Buchungen behalten die Nummer eines gelöschten Sparziels oder einer gelöschten Fixkost. Auf dem alten Handy ist das harmlos, denn die Datenbank vergibt eine Nummer nie zweimal. Auf einem neuen Handy beginnt die Zählung bei der höchsten eingelesenen Nummer. Beispiel: Ziele 1 und 2, das Ziel 3 «Laptop» ist nach einer Zahlung von 1'200 gelöscht. | Verweise auf nicht vorhandene Ziele und Fixkosten fallen beim Einlesen weg, wie es für Kategorien schon geschieht, oder die Zählung beginnt nach der höchsten je benutzten Nummer. Bezahltes aus einem gelöschten Ziel muss dabei «aus Sparziel bezahlt» bleiben. | Mittel |
| FC-139 | P2 | [Belegt] | Wording | Budgets, Fenster einer Kategorie, `ui/screens/CategoriesScreen.kt`, `CategoryDialog` | **Jahresbudget: «Zusätzlich zu den Fixkosten» stimmt nicht.** Der Zweig für Fixkosten steht vor dem Zweig für Jahresbudgets. Beispiel: Kategorie «Versicherungen» mit CHF 100 Fixkosten pro Monat und CHF 3'000 Jahresbudget. Der Text sagt, die 3'000 kämen zu den Fixkosten hinzu. Gerechnet wird umgekehrt: Drei Zeilen weiter unten zieht die Restanzeige die Fixkosten vom Zwölftel ab (250 − 100 = 150). Der passende Hinweis «Gilt vom 1. Januar bis 31. Dezember» fehlt dann ganz. | Beim Jahresbudget steht, dass die Fixkosten darin enthalten sind, samt Zeitraum (Kommentar zu `budgetMap` in `BudgetViewModel.kt`, Yannic 23.12.2026: «Ein Jahresbudget umfasst alle Ausgaben der Kategorie, auch die Fixkosten»). | Klein |
| FC-140 | P2 | [Belegt] | Wording | Mein Plan, «So wird gerechnet», `ui/screens/PlanScreen.kt`, `PlanScreen` | **Mein Plan: Erklärung zu Kategorien mit Fixkost ist überholt.** Der Satz sagt, in einer Kategorie mit Fixkost zähle nichts als übrige Ausgabe. `budgetMap` nimmt das Monatsbudget einer solchen Kategorie aber ganz dazu. Beispiel: «Verkehr» mit Abo CHF 80 als Fixkost und CHF 100 Budget für Benzin: Der Plan rechnet mit 180, nach dem Text wären es 80. | Text wie die Regel: Budgets gelten für alles über den Fixkosten der Kategorie (CLAUDE.md, Rechenregeln). | Klein |
| FC-141 | P2 | [Belegt] | Wording | Sparprojektion, «So wird gerechnet», `ui/screens/ProjectionScreen.kt`, `ProjectionScreen` | **Sparprojektion: gleiche überholte Erklärung zu Kategorien mit Fixkost.** Auch hier heisst es, solche Ausgaben zählten nicht noch einmal als übrige Ausgaben. Die Projektion nutzt `plan.variable`, also die Summe der Budgets samt dem Budget in Kategorien mit Fixkost. Beispiel wie beim Fund davor: 180 statt der 80, die der Text erwarten lässt. | Gleicher, richtiger Satz wie in Mein Plan (CLAUDE.md, Rechenregeln). | Klein |
| FC-142 | P2 | [Belegt] | Wording | Einstellungen, Mit Passwort schützen, `ui/screens/SettingsScreen.kt`, `SettingsScreen` | **«Alle Sicherungen sind verschlüsselt» gilt nicht für ältere Dateien.** Nach dem Festlegen des Passworts schreibt `setBackupPassword` eine neue automatische Sicherung, sofern ein Ordner gewählt ist. `AutoBackupStore.save` ersetzt nur die Datei vom selben Tag. Bis zu 7 ältere automatische Dateien und alle von Hand gespeicherten bleiben ohne Passwort lesbar. Beispiel: 7 Wochensicherungen liegen offen im Ordner, die App meldet «Alle Sicherungen sind verschlüsselt». | Nur neue Sicherungen versprechen und auf ältere hinweisen. Beim Ausschalten macht es die App schon richtig («Neue Sicherungen sind unverschlüsselt …»). | Klein |
| FC-143 | P2 | [Belegt] | Wording | Einstellungen, Passwort ändern, `ui/screens/BackupPassword.kt`, `SetBackupPasswordDialog` | **Passwort ändern: kein Hinweis, dass ältere Sicherungen das alte Passwort brauchen.** «Passwort ändern» öffnet dasselbe Fenster wie das erste Festlegen. Dass Dateien von vorher weiterhin das alte Passwort verlangen, steht nur beim Ausschalten. Wer das alte Passwort nach dem Ändern wegwirft, kann die bisherigen Sicherungen nicht mehr öffnen. | Derselbe Hinweis wie beim Ausschalten: «Ältere brauchen weiterhin das alte Passwort.» (Playbook 3.3, Folge nennen). | Klein |
| FC-165 | P2 | [Belegt] | Wording | Einstellungen, Sicherung wiederherstellen, `ui/BudgetViewModel.kt`, `importFrom` | **Sicherung einlesen: technische Meldung auf Englisch.** Jede unerwartete Ausnahme landet im Wortlaut auf dem Bildschirm. Fehlt in der Datei der Teil «accounts», wirft `getJSONArray` in `Backup.kt` eine JSONException: «Einlesen fehlgeschlagen: No value for accounts». Dieselbe Zeile steht in `importWithPassword`. | Verständlicher Satz, was mit der Datei nicht stimmt und dass die bisherigen Daten bleiben (Playbook 3.3). | Klein |
| FC-175 | P2 | [Belegt] | Wording | Fixkost bearbeiten, `ui/screens/ProjectionScreen.kt`, `FixedCostScreen` | **Rhythmus der Fixkost bleibt in Englisch und Spanisch deutsch.** `label` kommt aus `trKey("monatlich")`, das nur markiert und den deutschen Text zurückgibt. Auf Englisch stehen die Knöpfe «Monatlich», «Vierteljährlich», «Halbjährlich», «Jährlich» in einer sonst englischen Maske. `LangTest` merkt es nicht, weil die Zeilen in `Texts.kt` vorhanden sind. | `tr(label)` wie in `intervalName` (CLAUDE.md, Sprachen). | Klein |
| FC-176 | P2 | [Belegt] | Wording | Einstellungen, Bitpanda-Schlüssel, `ui/screens/BitpandaKeyDialog.kt`, `BitpandaKeyDialog` | **Bitpanda-Schlüssel heisst «Spanner» und «Llave de tuercas».** Das Feld nutzt dieselbe Zeile wie das Symbol «Schlüssel» (Werkzeug). Auf Englisch soll man einen «Spanner» eingeben, auf Spanisch eine «Llave de tuercas». | Eigener Text: «Key», «Clave», wie in den übrigen Texten des Fensters. | Klein |

#### P3: Prüfung und Feinschliff (120)

| ID | Prio | Nachweis | Kategorie | Wo (Screen & Datei) | Heute | Soll | Aufwand |
|---|---|---|---|---|---|---|---|
| FC-008 | P3 | [Belegt] | Verdrahtung | Übersicht, `ui/BudgetApp.kt`, `OverviewScreen` | **«Beheben», «Sichern» und der Hinweis zum Bitpanda-Schlüssel öffnen nur den Anfang der Einstellungen.** Alle drei Hinweise führen auf dieselbe Seite ganz oben. Den betroffenen Teil muss man selbst suchen. | Der Weg führt direkt zur Sicherung oder zum Schlüssel (`CLAUDE.md`: Antippbares zeigt die passenden Inhalte). | Klein |
| FC-009 | P3 | [Belegt] | Verdrahtung | Buchungen, `ui/screens/BookingsScreen.kt`, `BookingsScreen` | **Verknüpfung «Suchen» ohne Buchungen: das erste Zurück bewirkt nichts.** Die Lupe ist ohne Buchungen ausgeblendet, die Verknüpfung schaltet die Suche trotzdem ein. Sichtbar ist nur die leere Seite. Das erste Zurück schliesst die unsichtbare Suche, erst das zweite führt weiter. | Ohne Buchungen startet keine Suche, gleiche Bedingung wie bei der Lupe. | Klein |
| FC-010 | P3 | [Belegt] | Semantik | Ergebnis-Fenster der Sicherung, `ui/BudgetApp.kt`, `BackupResult` | **Nach dem Sichern ausserhalb der Einstellungen steht «Wiederhergestellt».** Verlässt man die Einstellungen, bevor das Sichern fertig ist, erscheint das Ergebnis im allgemeinen Fenster. Dieses kennt nur «fehlgeschlagen» und «wiederhergestellt». Eine erfolgreiche Sicherung heisst dort also «Wiederhergestellt». | Der Titel nennt, was wirklich geschah, wie in den Einstellungen. | Klein |
| FC-012 | P3 | [Belegt] | Verdrahtung | Ersteinrichtung, `ui/BudgetApp.kt`, `setupActive` | **Einrichtung unterbrochen: die restlichen Schritte kommen nie wieder.** Nach dem ersten gespeicherten Schritt gilt die App nicht mehr als frisch. Wird sie danach ganz beendet, hält der nächste Start sie für eine bestehende Installation und setzt die Einrichtung auf erledigt. Beispiel: Kontostand eingegeben, App weggewischt: Lohn und Bitcoin werden nie mehr gefragt. | Bis «Fertig» oder «Überspringen» geht die Einrichtung weiter. | Mittel |
| FC-013 | P3 | [Belegt] | Verdrahtung | Ersteinrichtung, `ui/screens/SetupScreen.kt`, `SetupScreen` | **Die Zurück-Geste verlässt in der Einrichtung die App.** Die Seite behandelt die Geste nicht (kein `BackHandler`). In Schritt 3 führt sie darum aus der App statt zu Schritt 2. | Zurück führt zum vorigen Schritt, wie überall in der App. | Klein |
| FC-014 | P3 | [Belegt] | Daten | Ersteinrichtung, `ui/screens/SetupScreen.kt`, `save` | **In der Einrichtung lässt sich ein gespeicherter Wert nicht mehr leeren.** Jeder Schritt speichert nur ausgefüllte Felder. Beispiel: Kontostand 5'000 eingegeben, weiter, zurück, Feld geleert, weiter: Der Startsaldo bleibt 5'000. Dasselbe beim Kauftag: Zurück auf keine Auswahl lässt die gespeicherte Erinnerung bestehen (`btcDay?.let`). | Gespeichert ist, was am Schluss auf der Seite steht. | Mittel |
| FC-019 | P3 | [Belegt] | Daten | Fälliges erfassen, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | **Fälliges erfassen: nach einem Neuaufbau bleibt der Posten offen.** Die Verbindung zum fälligen Posten wird nicht gesichert, die übrigen Eingaben schon. Nach einem Neuaufbau fehlt «Überspringen», und das Speichern hakt den Posten nicht direkt ab. Gegenprobe: Lohn und Fixkosten erkennt die App meist an der Buchung selbst, darum nur P3. | Die Verbindung überlebt den Neuaufbau wie die Eingaben. | Klein |
| FC-025 | P3 | [Belegt] | Daten | Aufteilen, `ui/screens/EditBookingScreen.kt`, `save` | **Aufteilen auf zwei Kategorien speichert in zwei getrennten Schritten.** Die beiden Teile werden nacheinander und unabhängig gespeichert. Endet die App dazwischen, fehlt der eine Teil. Beispiel: 80.00 aufgeteilt in 50.00 und 30.00, gebucht sind nur 50.00. Sehr selten. | Beide Teile oder keiner. | Klein |
| FC-026 | P3 | [Belegt] | Daten | Erfassen, Kosten teilen, `ui/screens/EditBookingScreen.kt`, `shareText` | **Buchung: «Kosten teilen» und %/CHF löschen den eingegebenen Anteil.** Beispiel: Anteil 30 % eingegeben, auf CHF und zurück auf % gewechselt: Es steht 50 statt 30. | Der Anteil bleibt beim Umschalten gleich. | Klein |
| FC-027 | P3 | [Belegt] | Daten | Fixkost bearbeiten, `ui/screens/ProjectionScreen.kt`, `shareText` | **Fixkost: «Kosten teilen» aus und ein setzt den Anteil auf 50 %.** Beispiel: Anteil 40 %, Schalter versehentlich aus und wieder ein: Es steht 50. Wer es nicht bemerkt, speichert einen falschen Anteil. | Der vorige Anteil kommt wieder. | Klein |
| FC-028 | P3 | [Belegt] | Daten | Mein Plan, `ui/screens/PlanScreen.kt`, `SavingsTargetDialog` | **Sparziel pro Monat: Umschalten zwischen % und CHF leert das Feld.** Beispiel: 20 % eingegeben, kurz auf CHF und zurück: Das Feld ist leer. | Der Wert bleibt oder wird umgerechnet. | Klein |
| FC-029 | P3 | [Belegt] | Semantik | Erfassen, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | **Nach dem Speichern fehlt eine Bestätigung, bei «Und nächste» leeren sich nur die Felder.** Beim Erfassen mehrerer Belege ist nicht zu erkennen, ob der letzte gespeichert wurde. Man erfasst ihn womöglich doppelt. | Kurze Rückmeldung, dass die Buchung gespeichert ist. | Klein |
| FC-031 | P3 | [Belegt] | Daten | Alle Eingabefenster, z. B. Kontostand abgleichen, `ui/screens/BalanceDialog.kt`, `BalanceAdjustDialog` | **Eingabefenster verlieren beim Neuaufbau ihre Eingaben.** Beim Wechsel von Hell zu Dunkel oder nach einem Neustart durch Android schliesst sich das Fenster oder ist leer. Es sind meist nur ein bis zwei Felder. | Eingaben bleiben erhalten. | Mittel |
| FC-032 | P3 | [Belegt] | Daten | Alle Eingabefenster, `ui/components/InputSheet.kt`, `InputSheet` | **Eingabefenster: Hinunterwischen verwirft ohne Rückfrage.** Eine Wischbewegung beim Scrollen im Fenster schliesst es, die Eingaben sind weg. Ganze Seiten fragen in diesem Fall nach. | Bei grösseren Fenstern mit Änderungen nachfragen oder die Eingabe behalten. | Mittel |
| FC-035 | P3 | [Belegt] | Daten | Kategorie bearbeiten, `ui/screens/CategoriesScreen.kt`, `CategoryDialog` | **«Kategorie ausblenden» verwirft Änderungen im selben Fenster.** Beispiel: Name geändert, dann ausgeblendet: Der neue Name ist weg. | Änderungen mitspeichern oder zuerst fragen. | Klein |
| FC-036 | P3 | [Belegt] | Daten | Sparziel bearbeiten, `ui/screens/Goals.kt`, `GoalDialog` | **«Ziel abschliessen» verwirft Änderungen im selben Fenster.** Beispiel: Zielbetrag von 2'000 auf 1'800 angepasst, dann abgeschlossen: Gespeichert bleibt 2'000. | Änderungen mitspeichern oder zuerst fragen. | Klein |
| FC-040 | P3 | [Belegt] | Daten | Sparziel, `ui/BudgetViewModel.kt`, `addToGoal` | **Einzahlen und Abheben ohne Sparkonto: keine Meldung, kein «Rückgängig».** Mit Sparkonto erscheint «Rückgängig», ohne Sparkonto geschieht die Änderung still. | Gleiche Meldung in beiden Fällen. | Klein |
| FC-041 | P3 | [Belegt] | Daten | Sparkonto einrichten, `ui/BudgetViewModel.kt`, `Sparkonto eingerichtet` | **Sparkonto einrichten lässt sich nicht rückgängig machen.** Die Meldung hat kein «Rückgängig», und einen Weg, das Konto wieder zu entfernen, gibt es nicht. Beispiel: Aus Neugier eingerichtet mit Stand 0: Zurücklegen läuft ab dann über Überträge, zurück geht es nur über eine alte Sicherung. | «Rückgängig» direkt nach dem Einrichten. | Klein |
| FC-046 | P3 | [Belegt] | Daten | Bitcoin löschen, Übersicht, `ui/BudgetViewModel.kt`, `deleteBtc` | **Bitcoin-Kauf gelöscht: der Kauftag wird nicht wieder fällig.** Der Kauftag bleibt als erledigt vermerkt. Beispiel: Freitagskauf falsch erfasst und gelöscht: Die Erinnerung für diesen Freitag kommt nicht wieder. | Ohne Kauf ist der Kauftag wieder fällig. | Mittel |
| FC-049 | P3 | [Belegt] | Sync | Einstellungen, Mitteilungen, `ui/screens/SettingsScreen.kt`, `ReminderCard` | **Der Schalter «Mitteilungen» zeigt «ein», obwohl Android sie gesperrt hat.** Der Hinweis mit dem Weg in die Android-Einstellungen erscheint nur, wenn die Erlaubnis beim Einschalten verweigert wird. Wer sie später in Android entzieht, sieht weiter «ein», der tägliche Lauf bricht still ab (`areNotificationsEnabled`). | Eingeschaltet, aber gesperrt: Hinweis mit «Einstellungen öffnen». | Klein |
| FC-051 | P3 | [Wahrscheinlich] | Sync | Übersicht, Kopf, `ui/screens/OverviewScreen.kt`, `HeaderWarning` | **Beim Start blitzt «Lohntag in Mein Plan eintragen» auf.** «Frei bis zum Lohn» wird etwas später fertig als die übrigen Daten. Dazwischen kann der Hinweis kurz erscheinen, obwohl der Lohntag eingetragen ist. Wie lange, ist nur auf dem Gerät messbar. | Der Hinweis erscheint nur, wenn der Lohntag wirklich fehlt. | Klein |
| FC-052 | P3 | [Belegt] | Sync | Bitcoin-Kurs, `data/PriceService.kt`, `PriceService` | **Gesperrter Bitpanda-Schlüssel (Antwort 403) gibt keinen Hinweis.** Beim Eintragen behandelt die App 401 und 403 gleich, beim täglichen Abruf nur 401. Bei 403 holt sie den Kurs still von CoinGecko, und man erfährt nie, dass der Schlüssel nicht mehr gilt. | Beide Antworten zeigen denselben Hinweis. | Klein |
| FC-053 | P3 | [Belegt] | Verdrahtung | Bitpanda-Schlüssel, `ui/screens/BitpandaKeyDialog.kt`, `BitpandaKeyDialog` | **«Abbrechen» während «Wird geprüft …» speichert den Schlüssel trotzdem.** Die Prüfung speichert den Schlüssel bei Erfolg selbst und wird beim Abbrechen nicht sicher angehalten. Die Einstellungen zeigen ihn erst beim nächsten Öffnen. | Abbrechen speichert nichts. | Klein |
| FC-054 | P3 | [Belegt] | Sync | Bitcoin-Kurs, `util/PriceCheck.kt`, `PriceCheck` | **Starker Kurssprung mit nur einer Quelle zeigt «offline».** Weicht der neue Kurs um mehr als 30 % ab und antwortet keine zweite Quelle, bleibt der alte Kurs. Das ist sinnvoll, die Anzeige sagt aber «offline», obwohl die Verbindung steht. Beispiel: letzter Kurs vor 3 Monaten 100'000, heute 65'000. | Der Grund wird richtig genannt. | Klein |
| FC-055 | P3 | [Belegt] | Sync | Erfassen in Fremdwährung, `ui/screens/EditBookingScreen.kt`, `refreshFx` | **Fremdwährung ohne Netz: kein Unterschied zwischen Laden und Fehler, kein zweiter Versuch.** Der Kurs wird genau einmal abgefragt, wenn man die Währung wählt. Kommt das Netz danach zurück, geschieht nichts, bis man die Währung wechselt. Der Betrag in CHF lässt sich von Hand eingeben, darum P3. | Laden und Fehler unterscheiden, mit einem Weg zum erneuten Versuch. | Mittel |
| FC-056 | P3 | [Belegt] | Semantik | Automatische Sicherung, `ui/BudgetViewModel.kt`, `autoBackupIfDue` | **Jeder Fehler der automatischen Sicherung heisst «Ordner nicht mehr erreichbar».** Auch bei vollem Speicher lautet der Rat, den Ordner neu zu wählen. Das hilft dann nicht. Gegenprobe: Nur ein verlorener Passwortschlüssel hat eine eigene Meldung. | Die Meldung nennt den wirklichen Grund. | Klein |
| FC-057 | P3 | [Belegt] | Daten | Automatische Sicherung, `ui/BudgetViewModel.kt`, `takePersistableUriPermission` | **Eine Ordner-Freigabe, die nicht dauerhaft gilt, wird verschluckt.** Verweigert der Anbieter des Ordners die dauerhafte Freigabe, läuft die erste Sicherung noch, nach einem Neustart keine mehr. Der Grund wird beim Wählen nicht gemeldet. | Direkt beim Wählen sagen, dass sich dieser Ordner nicht eignet. | Klein |
| FC-059 | P3 | [Belegt] | Verdrahtung | Passwort eingeben, `ui/screens/BackupPassword.kt`, `ImportPasswordDialog` | **Sicherungs-Passwort leer: «Wiederherstellen» tut nichts.** Der Knopf sieht aktiv aus, reagiert aber ohne Eingabe nicht und sagt nicht, warum. | Knopf inaktiv oder Hinweis am Feld. | Klein |
| FC-060 | P3 | [Belegt] | Verdrahtung | Einstellungen, Sicherung, `ui/screens/SettingsScreen.kt`, `autoBackupIfDue` | **«Jetzt sichern»: zwei Tipps starten zwei Läufe, eine Bestätigung fehlt.** Der Knopf ist während des Laufs nicht gesperrt, und nach Erfolg ändert sich nur die Zeitangabe. Wer nichts bemerkt, tippt nochmals und startet eine zweite Sicherung. | Während des Laufs gesperrt, danach kurz bestätigt. | Klein |
| FC-061 | P3 | [Belegt] | Listen | Filter der Buchungen, `ui/screens/BookingFilter.kt`, `draft` | **Ungültiger Betrag im Filter wird still übergangen.** Beispiel: «50..» als kleinster Betrag: Der Filter gilt ohne Untergrenze, im Feld steht weiter «50..». | Fehler am Feld zeigen, wie in den übrigen Masken. | Klein |
| FC-062 | P3 | [Belegt] | Listen | Filter der Buchungen, `ui/screens/BookingFilter.kt`, `maxText` | **Filter mit «ab» grösser als «bis» zeigt 0 Treffer ohne Grund.** Beispiel: ab 100, bis 20: keine Treffer, kein Hinweis auf die vertauschten Beträge. | Hinweis am Feld oder Beträge tauschen. | Klein |
| FC-072 | P3 | [Belegt] | Sync | Fixkost bearbeiten, «Gilt ab», `ui/screens/ProjectionScreen.kt`, `ValidFrom` | **Fixkost: der bisherige Betrag bleibt trotz «Beträge verbergen» lesbar.** Der Text zum neuen Betrag nennt den alten offen. | Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026). | Klein |
| FC-073 | P3 | [Belegt] | Sync | Sparprojektion, `ui/screens/ProjectionScreen.kt`, `ProjectionScreen` | **Sparprojektion zeigt die Bitcoin-Menge trotz «Beträge verbergen».** Der Betrag in CHF ist verdeckt, die Menge daneben nicht. Mit dem Kurs lässt sich der Wert ausrechnen. | Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026). | Klein |
| FC-074 | P3 | [Belegt] | Sync | Sparprojektion, `ui/screens/ProjectionScreen.kt`, `ProjectionScreen` | **Sparprojektion zeigt die einmalige Ausgabe trotz «Beträge verbergen».** Die Zeile der Annahme zeigt den Betrag offen, zum Beispiel «-10'000». | Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026). | Klein |
| FC-075 | P3 | [Belegt] | Sync | Erfassen, Favoriten, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | **Favoriten beim Erfassen zeigen Beträge trotz «Beträge verbergen».** Auf den Chips steht zum Beispiel «Kaffee 4.50». Sie füllen kein Feld, sondern sind fertiger Text. | Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026). | Mittel |
| FC-076 | P3 | [Belegt] | Sync | Erfassen, Rückzahlung, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | **«Es fehlen …» bleibt trotz «Beträge verbergen» lesbar.** Der offene Rest der Rückzahlung steht offen da. | Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026). | Klein |
| FC-077 | P3 | [Belegt] | Sync | Erfassen, Aufteilen, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | **Aufteilen: Rest und Summe bleiben trotz «Beträge verbergen» lesbar.** Beim Bearbeiten einer gespeicherten Buchung stehen beide Beträge offen da. | Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026). | Klein |
| FC-078 | P3 | [Belegt] | Sync | Kategorie bearbeiten, «Gilt ab», `ui/screens/CategoriesScreen.kt`, `CategoryDialog` | **Kategorie: das bisherige Budget bleibt trotz «Beträge verbergen» lesbar.** Der Text zum neuen Budget nennt das alte offen. | Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026). | Klein |
| FC-079 | P3 | [Belegt] | Verdrahtung | Übersicht, `ui/screens/OverviewScreen.kt`, `OverviewScreen` | **Übersicht: zwei übergebene Aktionen sind an nichts angeschlossen.** «Kurs aktualisieren» und «Buchung erfassen» werden an die Übersicht übergeben, dort aber nie benutzt. Für Yannic ohne Wirkung: «+» und die Kursaktualisierung laufen über andere Wege. Es ist nur toter Code. | Beide Übergaben entfernen. | Klein |
| FC-083 | P3 | [Belegt] | Zahlen | Übersicht, «Frei bis zum Lohn», `ui/BudgetViewModel.kt`, `setAsideIn` | **Lohn einige Tage früher gebucht: «Frei» ist bis zum Lohntag zu hoch.** Der Dauerauftrag gilt schon ab dem gebuchten Lohn als weggelegt, vom Lohnkonto abgezogen wird er erst am eingestellten Lohntag. Lohnkonto 5'000, Sparziel 1'000, Dauerauftrag 300, Lohn einen Tag früher gebucht: heute frei 4'300, morgen 4'000. | Beide Rechnungen verwenden denselben Stichtag, frei wären an beiden Tagen 4'000 (Steckbrief Nr. 7: Der Lohnmonat beginnt mit dem gebuchten Lohn). | Klein |
| FC-089 | P3 | [Belegt] | Zahlen | Lohnmonat, Karte «Lohnkonto»; Vermögen, `util/BtcStanding.kt`, `restAfter` | **Der Rest bei Bitpanda wird auf zwei Arten gerechnet.** `rest` zählt die Überweisungen nach dem Lohntag, `restAfter` nach Lohnmonaten. Meist gleich, um einen früher gebuchten Lohn herum verschieden: Bei 300 pro Monat zeigt die eine Rechnung noch 0, die andere schon 300. | Eine gemeinsame Rechnung, damit eine Korrektur (FC-084, FC-085, FC-086) nicht nur an einer Stelle greift. | Mittel |
| FC-091 | P3 | [Belegt] | Zahlen | Ersteinrichtung; Bitcoin, Startbestand, `ui/screens/BtcOpeningDialog.kt`, `BtcOpeningDialog` | **Startbestand ohne Kaufbetrag: je nach Eingabeort eine andere Regel.** 0.01 BTC ohne Kaufbetrag bei Kurs 80'000: In der Ersteinrichtung wird «bezahlt 0» gespeichert, im Fenster auf der Bitcoin-Seite «bezahlt 800». Steigt der Kurs auf 90'000, zeigt der eine Weg keinen Gewinn und der andere +100. Das Fenster sagt es immerhin («Es zählt der heutige Wert»), die Ersteinrichtung rechnet anders. | Ein Startbestand ohne Kaufbetrag zählt weder für den Kaufkurs noch für den Gewinn (`docs/entscheidungen.md`), auf beiden Wegen gleich. | Klein |
| FC-092 | P3 | [Belegt] | Zahlen | Übersicht, Kachel Bitcoin, `ui/screens/OverviewScreen.kt`, `btcChange` | **Übersicht: Bitcoin-Prozente werden abgeschnitten statt gerundet.** Bezahlt 10'000, Wert 10'299: +2.99 % erscheint als +2.9 %. Bei Wert 9'996 (−0.04 %) steht «-0.0 %». | Kaufmännisch gerundet: +3.0 % und 0.0 % ohne Vorzeichen, wie bei den gerundeten Sparquoten. | Klein |
| FC-093 | P3 | [Belegt] | Zahlen | Bitcoin, Gewinn, `ui/screens/BitcoinScreen.kt`, `BitcoinScreen` | **Bitcoin-Seite: gleiche abgeschnittene Prozente.** Bezahlt 1'600, Gewinn 47.90 (2.99 %): angezeigt wird 2.9 %. | Eine gemeinsame, gerundete Prozentrechnung für beide Seiten: 3.0 %. | Klein |
| FC-095 | P3 | [Belegt] | Zahlen | Lohnmonat, Fixkosten, `util/FixedMonth.kt`, `items` | **Ohne Lohntag: Dauerauftrag am 1. fehlt, wenn der 1. auf ein Wochenende fällt.** Ohne eingetragenen Lohn gilt der Kalendermonat. Miete 1'500 am 1.5.2027 (Samstag) wird am 30.4. bezahlt. Sie erscheint weder im April noch im Mai, die offenen Fixkosten sind 1'500 zu tief. `FixedSchedule.amountInPeriod` zählt sie dagegen mit. | Jede Zahlung erscheint in genau einem Monat, hier im April, weil sie dann abgeht (`CLAUDE.md`: Daueraufträge am Wochenende zählen am Freitag davor). | Klein |
| FC-100 | P3 | [Belegt] | Zahlen | Erfassen, Meldung; Lohnmonat, Jahresbudget, `ui/BudgetViewModel.kt`, `budgetHint` | **Jahresbudget: Meldung nach dem Speichern und Balken zeigen verschiedene Beträge.** Jahresbudget 2'400, gebraucht 900, vorerfasst 600, neu 100. Die Meldung rechnet mit 1'600 und nennt 800 übrig, der Balken mit 1'000 und zeigt 1'400 übrig. | Meldung und Balken zählen dasselbe (`CLAUDE.md`: Vorerfasstes zählt erst an seinem Datum). | Klein |
| FC-101 | P3 | [Wahrscheinlich] | Zahlen | Auswertung «Jahr», `ui/screens/AnalysisScreen.kt`, `AnalysisScreen` | **Auswertung «Jahr» zählt Vorerfasstes mit, das Jahresbudget nicht.** Ferien: 900 ausgegeben, 600 für November vorerfasst. Die Auswertung zeigt für das laufende Jahr 1'500, der Jahresbudget-Balken 900. Dass künftige Buchungen enthalten sind, steht nirgends. | Gleicher Stichtag wie beim Budget oder das Vorerfasste erkennbar machen. Eine ausdrückliche Regel für diese Ansicht fehlt. | Klein |
| FC-102 | P3 | [Belegt] | Zahlen | Übersicht, Jahresrückblick, `util/YearReview.kt`, `compute` | **Jahresrückblick: «erfasst ab» stimmt nicht, wenn ein Monat leer blieb.** Von Januar bis Dezember erfasst, im August nichts. Die App zählt 11 Monate und folgert daraus «erfasst ab Februar». | Der erste Monat mit einer Buchung: Januar, also kein Hinweis. | Klein |
| FC-103 | P3 | [Belegt] | Zahlen | Mein Plan, Monatslohn «Durchschnitt», `ui/BudgetViewModel.kt`, `plan` | **Durchschnittslohn zählt auch vorerfasste Löhne.** Löhne 5'000, 5'200, 4'800 ergeben 5'000. Mit einem für Januar vorerfassten Lohn von 6'000 rechnet die App (5'200 + 4'800 + 6'000) / 3 = 5'333.33. | Der Durchschnitt nimmt nur Löhne bis heute (`CLAUDE.md`: Vorerfasstes zählt erst an seinem Datum). | Klein |
| FC-104 | P3 | [Belegt] | Zahlen | Jahresübersicht, `ui/screens/YearScreen.kt`, `fr` | **Jahresübersicht rundet Minusbeträge anders als der Rest der App.** −0.50 wird hier 0 und auf anderen Seiten −1, −1.50 wird −1 statt −2. Die Tausender-Trennung ist ebenfalls ein zweites Mal gebaut. | Überall `Money.formatWhole` verwenden. Betrifft nur Beträge genau auf 50 Rappen, der Unterschied beträgt 1 Franken. | Klein |
| FC-105 | P3 | [Belegt] | Zahlen | Vermögen, Aufteilung, `ui/screens/SavingsScreen.kt`, `WealthSplit` | **Aufteilung des Vermögens lässt ein Konto im Minus weg.** Lohnkonto −400, Sparkonto 3'000, Bitcoin 1'000: Gesamtvermögen 3'600, die Teile darunter ergeben 4'000. | Der Balken kann das Minus nicht zeichnen, die Zeile «Lohnkonto −400» soll aber stehen, damit die Summe stimmt. | Klein |
| FC-106 | P3 | [Belegt] | Zahlen | Vermögen, Verlauf, `ui/BudgetViewModel.kt`, `refreshPrice` | **Vermögenskurve «Ende …» nimmt den zuletzt geladenen Kurs, nicht den vom Monatsende.** 0.02 BTC, App zuletzt am 12. geöffnet bei Kurs 80'000, am Monatsende stand er bei 90'000. Die Kurve zeigt 1'600 statt 1'800 und beschriftet es mit «Ende». | Kurs vom Monatsende nachladen oder das Datum des Kurses nennen. | Mittel |
| FC-107 | P3 | [Belegt] | Zahlen | Vermögen, Verlauf, `ui/screens/Charts.kt`, `NetWorthLine` | **Vermögenskurve: Fehlende Monate rücken zusammen.** Kurse für Januar, Februar und Juni: Der Juni steht gleich neben dem Februar. Ein Anstieg von 2'000 in vier Monaten sieht aus wie einer in einem Monat. | Der Abstand entspricht der Zeit oder die Lücke ist sichtbar. | Mittel |
| FC-108 | P3 | [Belegt] | Zahlen | alle Betragsfelder, `util/Money.kt`, `parse` | **Sehr grosse Beträge werden zu einem falschen Betrag.** 184467440737095517 ergibt 0.84, siebzehn Neunen ergeben einen negativen Betrag. Im Alltag nur durch langes Halten einer Taste. | Ab einer Obergrenze, zum Beispiel 1 Milliarde, als ungültig ablehnen. | Klein |
| FC-109 | P3 | [Belegt] | Zahlen | Bitcoin, Menge, `util/Btc.kt`, `Btc.parse` | **Sehr grosse Bitcoin-Mengen laufen ebenfalls über.** 200000000000 BTC × 100'000'000 passt nicht mehr in die Zahl und ergibt eine falsche Menge. | Mehr als 21 Millionen BTC gibt es nicht: darüber ablehnen. | Mittel |
| FC-111 | P3 | [Belegt] | Zahlen | Mein Plan, Monatslohn, `ui/screens/ProjectionScreen.kt`, `SalaryDialog` | **Monatslohn nimmt negative Beträge an.** −5'000 lässt sich speichern, danach behandelt die App den Lohn als nicht eingetragen. | «Ungültiger Betrag» und Speichern gesperrt. | Klein |
| FC-112 | P3 | [Belegt] | Zahlen | Mein Plan, 13. Monatslohn, `ui/screens/ProjectionScreen.kt`, `SalaryDialog` | **Negativer 13. Monatslohn wird still zu «wie Monatslohn».** Lohn 5'000, 13. Monatslohn −4'000 eingetippt: Kein Fehler, geplant werden 5'000. | «Ungültiger Betrag» und Speichern gesperrt. | Klein |
| FC-113 | P3 | [Belegt] | Zahlen | Ersteinrichtung, Lohn, `ui/screens/SetupScreen.kt`, `saveStep` | **Ersteinrichtung nimmt einen negativen Lohn an.** −5'000 geht ohne Hinweis zum nächsten Schritt, danach fehlt der Lohn in der Planung. | Nur Beträge ab 0, sonst «Ungültiger Betrag». | Klein |
| FC-114 | P3 | [Belegt] | Zahlen | Erfassen, Fremdwährung, `util/Fx.kt`, `rate` | **Alte Buchung in Fremdwährung nimmt still einen Kurs von einem anderen Tag.** Die App kennt rund 90 Tage. Eine Ausgabe von 100 EUR von vor einem halben Jahr (Kurs damals 0.96) wird mit dem ältesten bekannten Kurs 0.92 gerechnet: 92 statt 96. Sichtbar ist nur «Kurs vom …». | Kurs des Buchungstags (`docs/entscheidungen.md`), sonst ein klarer Hinweis, den Betrag laut Karte einzutragen. | Mittel |
| FC-115 | P3 | [Belegt] | Zahlen | Sparprojektion, Jahresübersicht, `ui/screens/YearScreen.kt`, `yearPlanOf` | **Der Jahresplan wird an zwei Stellen zusammengestellt.** `yearPlanOf` und das ViewModel (`val yPlan = YearPlan.Plan(`) füllen dieselben Angaben getrennt ein. Heute gleiche Ergebnisse; ein neues Feld, das nur an einer Stelle dazukommt, ergäbe zwei verschiedene Prognosen. | Eine gemeinsame Funktion für beide. | Mittel |
| FC-116 | P3 | [Belegt] | Zahlen | Lohnmonat, Monatsabschluss, Jahresrückblick, `ui/screens/SavingsScreen.kt`, `SavingsScreen` | **Die Sparquote ist an vier Orten ausprogrammiert.** Dieselbe Formel steht zweimal im Lohnmonat, dazu in `util/MonthReview.kt` und `util/YearReview.kt`. Heute überall gleich: 1'000 von 6'000 ergibt 17 %. | Eine gemeinsame Funktion. | Mittel |
| FC-117 | P3 | [Belegt] | Zahlen | Lohnmonat, Auswertung, Budget-Meldung, `ui/screens/SavingsScreen.kt`, `paidFixedByCategory` | **Bezahlte Fixkosten pro Kategorie werden dreimal gerechnet.** Weitere Fassungen sind `YearPlan.fixedPaidByCategory` und `fixedPaidInPeriod` im ViewModel. Der Betrag entscheidet, wie viel eines Budgets gebraucht ist. Heute bei normalen Buchungen gleich. | Eine gemeinsame Funktion, damit Balken, Prognose und Meldung nicht auseinanderlaufen. | Mittel |
| FC-118 | P3 | [Belegt] | Zahlen | Übersicht, Lohnmonat, Monatsvergleich, `ui/screens/SavingsScreen.kt`, `lastMonths` | **Einnahmen und Ausgaben eines Lohnmonats werden mehrfach einzeln zusammengezählt.** Dieselbe Auswahl und Summe steht auch in `SavingsScreen`, in `UiState.thisMonth` und in `util/MonthReview.kt`. Die Ergebnisse stimmen heute überein. | Eine Funktion «Zahlen eines Lohnmonats» für alle Seiten. | Mittel |
| FC-119 | P3 | [Belegt] | Zahlen | Erfassen, Fixkosten, `data/Entities.kt`, `FixedCost.own` | **Der eigene Anteil wird für Buchungen und Fixkosten getrennt gerechnet.** `Share.own` lässt 0 % zu, `FixedCost.own` behandelt 0 % als «nicht geteilt». Eine Rechnung von 80 mit Anteil 0 % kostet als Buchung 0, als Fixkost 80. Ab 1 % sind beide gleich. | Eine gemeinsame Funktion mit derselben Grenze (Steckbrief Nr. 13). | Mittel |
| FC-121 | P3 | [Belegt] | Semantik | «Fällig: 13. Monatslohn», Mein Plan, `ui/DueList.kt`, `DueList.compute`; gleich in `BudgetViewModel.kt`, `plan` | **Umbenannte Bonus-Kategorie wird nicht mehr erkannt.** Bonus und 13. Monatslohn hängen am Wortanfang «Bonus». Heisst die Kategorie neu «13. Monatslohn und Bonus», schlägt «Fällig» für den 13. die Lohn-Kategorie vor. Ein vorerfasster 13. von 5'000 in der umbenannten Kategorie ersetzt den geplanten nicht mehr und zählt in der Jahresübersicht doppelt. | Umbenennen ändert nur den Namen (`docs/entscheidungen.md`: Kategorien umbenennen; Zuordnung bei Fixkosten ebenfalls «über die Nummer, nie über den Namen»). | Klein |
| FC-123 | P3 | [Belegt] | Listen | Buchungen, Suche und Filter, `ui/screens/BookingsScreen.kt`, `sumText`, `monthSums` | **In der Suche passen Summe oben und Monatssummen nicht zusammen.** Art «Einnahmen», ein Monat mit Lohn 5'000 und Rücksendung 80: Oben steht 5'000, in der einzigen Monatszeile +5'080. Die Rücksendung steht in der Liste, zählt oben aber nicht. Bei «Alle» zählt ein Bitcoin-Kauf oben mit, in Monats- und Tagessumme nicht; bei «Bitcoin» fehlen die Monatssummen ganz. | Die Monatssummen ergeben zusammen die Summe oben, solange nichts Vorerfasstes dabei ist. Oben gilt schon die Regel «Rückerstattungen sind keine Einnahme» (`docs/entscheidungen.md`, 23.12.2026). | Klein |
| FC-124 | P3 | [Belegt] | Listen | Buchungen, Suchfeld, `ui/screens/BookingsScreen.kt`, `matchesQuery` | **Suche mit geschwungenem Tausenderzeichen findet nichts.** «1'234» findet die Buchung über 1'234.50, «1’234» (aus einer E-Rechnung oder von der Tastatur) und «1 234» finden nichts. Im Betragsfeld liest `Money.parse` alle drei Schreibweisen richtig. | Dieselben Schreibweisen wie beim Erfassen. | Klein |
| FC-126 | P3 | [Belegt] | Listen | «Letzte Bewegungen», Buchungen, `ui/BudgetViewModel.kt`, `state` (`ledger`), `buildEntries` | **Am selben Tag steht ein neuer Übertrag oder Bitcoin-Kauf zuunterst.** Innerhalb eines Tages entscheidet die Nummer. Buchungen, Überträge und Bitcoin haben aber je eine eigene Zählung. Wer 300 Buchungen und 12 Überträge hat, sieht den eben erfassten Übertrag (Nummer 13) unter allen Buchungen des Tages. Am Lohntag mit 6 Buchungen fehlt er in «Letzte Bewegungen» (5 Zeilen) ganz und wirkt wie nicht gespeichert. | Das zuletzt Erfasste steht innerhalb des Tages oben. Der Zeitpunkt des Erfassens (`createdAt`) ist in allen drei Tabellen gespeichert und ungenutzt. | Klein |
| FC-127 | P3 | [Belegt] | Listen | Buchungen «Vorerfasst» und «Ab …», Kategorie-Seite, `ui/screens/BookingsScreen.kt`, `upcoming`; `MonthBookings.kt`, `later` | **Vorerfasstes am selben Tag steht je nach Seite umgekehrt.** Zwei Zahlungen für den 5. März, zuerst A, dann B erfasst: Unter Buchungen steht B vor A, auf der Kategorie-Seite A vor B. | Dieselbe Reihenfolge auf beiden Seiten. | Klein |
| FC-128 | P3 | [Wahrscheinlich] | Semantik | «Letzte Bewegungen», Buchungen, Suche, `ui/components/BookingRow.kt`, `BookingRow` | **Übertrag vom Sparkonto und Bitcoin-Verkauf sehen aus wie Einnahmen.** 1'000 vom Sparkonto zurückgeholt: Die Zeile zeigt grün «+1'000.00», genau wie der Lohn. Kopf und Tagessumme zählen sie nicht. Umgekehrt steht «Aufs Sparkonto» wie eine Ausgabe da. Ein Entscheid zur Farbe von Überträgen steht nirgends, darum nur «Wahrscheinlich». | Grün nur für Einnahmen. Überträge sind weder Einnahme noch Ausgabe (`docs/entscheidungen.md`), Rückerstattungen sind aus demselben Grund grau; `docs/ui-standards.md` verlangt feste Farben je Bedeutung. | Klein |
| FC-129 | P3 | [Belegt] | Semantik | Bitcoin, «Vor SpendSense», `ui/screens/BitcoinScreen.kt`, `BitcoinScreen` | **Bitcoin-Startbestand steht wie ein bezahlter Kauf mit Minus.** Startbestand mit Kaufbetrag 2'000 zeigt «-2'000.00», wie die Käufe darüber, die wirklich vom Lohnkonto abgingen. Vom Lohnkonto ging hier nichts weg. | Betrag ohne Vorzeichen. «Startbestand wird nicht vom Lohnkonto abgezogen» (`docs/entscheidungen.md`). | Klein |
| FC-130 | P3 | [Belegt] | Semantik | Anlass, `util/Occasions.kt`, `Occasions.matches` | **Anlass sammelt auch Buchungen mit einem längeren Wort.** Anlass «Rom» vom 1. bis 14. Mai: Auch «Romantikhotel» und «Kromer AG» zählen dazu, denn gesucht wird die Buchstabenfolge. Im Fenster steht «jede Buchung mit diesem Wort». | Nur ganze Wörter, wie es das Fenster sagt. | Mittel |
| FC-131 | P3 | [Belegt] | Listen | Buchung bearbeiten, `ui/screens/EditBookingScreen.kt`, `visibleCategories` | **Buchung mit ausgeblendeter Kategorie wirkt wie ohne Kategorie.** «Hobby» ausgeblendet, danach eine alte Hobby-Buchung über 45 geöffnet: Keine Kachel ist gewählt, auch unter «Alle» steht «Hobby» nicht. Beim Speichern bleibt die Kategorie erhalten, nach dem Antippen einer anderen lässt sich «Hobby» in der Maske nicht mehr wählen, nur noch alles verwerfen. | Die Kategorie der Buchung ist immer dabei und gewählt. | Klein |
| FC-132 | P3 | [Belegt] | Listen | Erfassen, Favoriten, `ui/screens/EditBookingScreen.kt`, Favoriten-Zeile | **Favorit bucht weiter in eine ausgeblendete Kategorie.** Favorit «Coiffeur 40» in der ausgeblendeten Kategorie «Pflege»: Antippen setzt «Pflege», ohne dass eine Kachel gewählt aussieht. Die neue Buchung landet in einer Kategorie, die man nicht mehr nutzen wollte. Hat der Favorit keine Bezeichnung, heisst er «Ausgabe», und dieses Wort wird als «Zahlung an» übernommen. | Eine ausgeblendete Kategorie wird für neue Buchungen nicht mehr gewählt; der Favorit lässt sie offen. | Klein |
| FC-133 | P3 | [Belegt] | Daten | Kategorien und Budgets, `ui/BudgetViewModel.kt`, `saveCategory` | **Zwei Kategorien mit gleichem Namen sind möglich.** Geprüft wird nur, ob der Name leer ist. Wer «Ferien» ausgeblendet hat und neu anlegt, hat danach zwei «Ferien»: eine mit den alten Buchungen, eine mit dem neuen Budget. Auswertung, Filter und Jahresrückblick zeigen beide getrennt mit gleichem Namen, zusammenführen kann man sie nicht. | Gleicher Name in derselben Art wird erkannt, bei einer ausgeblendeten wird das Wiedereinblenden angeboten. | Klein |
| FC-134 | P3 | [Belegt] | Semantik | Sparziel bearbeiten, `ui/screens/Goals.kt`, `GoalDialog` | **Ganz bezahltes Sparziel lässt sich «abschliessen» und danach nicht öffnen.** Ziel «Velo» 1'500, ganz bezahlt: Es steht unter «eingelöst», im Fenster heisst die Aktion trotzdem «Ziel abschliessen». Danach steht dort «Ziel wieder öffnen», die Meldung sagt «wieder offen», das Ziel bleibt aber eingelöst, weil es ganz bezahlt ist. | Bei einem ganz bezahlten Ziel fehlt diese Aktion. Eingelöst ist, was abgeschlossen oder ganz bezahlt ist (`SavingsAccount.closed`). | Klein |
| FC-135 | P3 | [Belegt] | Zahlen | Sparziel löschen ohne Sparkonto, «Frei bis zum Lohn», `ui/BudgetViewModel.kt`, `deleteGoal` | **Gelöschtes Sparziel zählt im Lohnmonat weiter als weggelegt.** Sparziel pro Monat 1'000, davon 500 ins Ziel «Velo» gelegt, dann das Ziel gelöscht: Die 500 sind nicht mehr reserviert, gelten aber weiter als weggelegt. «Frei bis zum Lohn» steigt um 500, obwohl nun wieder 1'000 fehlen. «Abheben» macht es richtig und zieht die 500 ab. Mit Sparkonto tritt es nicht auf. | Löschen wirkt auf den laufenden Lohnmonat wie Abheben. | Klein |
| FC-136 | P3 | [Belegt] | Daten | Neues Sparziel ohne Sparkonto, `ui/screens/Goals.kt`, `GoalDialog` | **Negatives «Schon zurückgelegt» wird still zu 0.** «-500» gilt als gültig, «Speichern» ist aktiv, gespeichert wird 0. Kein Hinweis. | Fehler am Feld, wie beim Zielbetrag. | Klein |
| FC-138 | P3 | [Belegt] | Daten | Datensicherung einlesen, `data/Backup.kt`, `Backup.FORMAT` | **Warnung «neuere App-Version» kann nie erscheinen.** Die Zahl steht seit der ersten Version auf 1, obwohl seither viele Felder dazukamen. Liest eine ältere App eine neuere Sicherung, prüft sie zwar darauf, sieht aber keinen Unterschied und lässt Unbekanntes still weg, zum Beispiel Überträge: Bei 3'000 auf dem Sparkonto stimmen dann beide Kontostände nicht. Das kommt nur vor, wenn auf einem Gerät noch eine alte APK liegt. | Die Zahl steigt mit jeder Änderung, die eine ältere App falsch lesen würde. | Klein |
| FC-144 | P3 | [Belegt] | Wording | Mein Plan, Fixkosten, `ui/screens/PlanScreen.kt`, `PlanScreen` | **Warnung «zählen doppelt, sobald du sie auch buchst» ist meist falsch.** Eine Buchung aus «Fällig» trägt die Nummer der Fixkost (`fixedId`) und gilt als deren Zahlung. Auch eine von Hand erfasste mit gleichem Namen und höchstens 10 % Unterschied wird in `FixedMonth.fits` ohne Kategorie erkannt. Beispiel: «Verein» CHF 50 ohne Kategorie, unter «Fällig» gebucht: Sie zählt einmal. Doppelt zählt nur eine Buchung, die die App nicht zuordnen kann. | Den Fall nennen, in dem es wirklich doppelt zählt, z. B. «werden nur am Namen erkannt». | Klein |
| FC-145 | P3 | [Belegt] | Wording | Bitcoin-Startbestand, `ui/screens/BtcOpeningDialog.kt`, `BtcOpeningDialog` | **Startbestand: «Wird für Gewinn/Verlust verwendet» steht auch bei CHF 0.00.** Wer in der Einrichtung den bezahlten Betrag leer lässt, speichert 0. Das Fenster zeigt später «0.00» und darunter diesen Satz. `Btc.position` behandelt einen Betrag von 0 aber als unbekannt: Die Menge zählt weder beim Ø Kaufkurs noch beim Gewinn. | Bei 0 sagen, dass der Startbestand nicht zum Gewinn zählt (E: «Startbestand ohne Kaufbetrag zählt weder beim Kurs noch beim Gewinn»). | Klein |
| FC-146 | P3 | [Belegt] | Wording | Bitcoin-Startbestand, `ui/screens/BtcOpeningDialog.kt`, `BtcOpeningDialog` | **Startbestand: «Ohne aktuellen Kurs …» erscheint, obwohl der Kurs da ist.** `fallback` ist auch dann leer, wenn nur die Menge noch fehlt. Beim Öffnen eines neuen Startbestands steht darum sofort, es gebe keinen aktuellen Kurs, auch wenn er gerade geladen wurde. Nach dem Eintippen der Menge wechselt der Text. | Den Hinweis nur zeigen, wenn wirklich kein Kurs vorhanden ist (`priceRappenPerBtc == null`). | Klein |
| FC-147 | P3 | [Belegt] | Wording | Übersicht, Rechnung bis zum Lohn, `ui/screens/OverviewScreen.kt`, `FreeDetails` | **«Bis zum Lohn nichts geplant» neben einer erwarteten Rückzahlung.** Die Bedingung prüft `f.refund` nicht. Sind alle Fixkosten bezahlt und fehlt noch der fremde Anteil an der Miete, steht «Rückzahlung erwartet +750.00» in der Rechnung und direkt darunter «Bis zum Lohn nichts geplant.» | Der Satz erscheint nur, wenn die Rechnung ausser dem Kontostand keine Zeile hat. | Klein |
| FC-148 | P3 | [Belegt] | Wording | Übersicht, Jahresrückblick, `ui/screens/OverviewScreen.kt`, `YearReviewCard` | **Jahresrückblick: «erfasst ab …» kann den falschen Monat nennen.** `r.months` zählt die Monate mit Buchungen (`YearReview.compute`), nicht den ersten Monat. Beispiel: von Januar an gebucht, nur im Juli nichts. Das ergibt 11 Monate, und die Karte sagt «erfasst ab Februar». | Den Monat der ersten Buchung im Jahr nennen. | Klein |
| FC-149 | P3 | [Belegt] | Wording | Einstellungen, Bitpanda-Schlüssel, `ui/screens/BitpandaKeyDialog.kt`, `BitpandaKeyDialog` | **Bitpanda-Schlüssel: «Umrechnung in CHF: CoinGecko» ist geraten.** `PriceService.chfPerEur` nimmt zuerst CoinGecko, sonst Kraken, sonst den letzten Wert bis 7 Tage. Die Anzeige sagt in allen drei Fällen «CoinGecko». | Die wirklich benutzte Quelle nennen, bei einem gespeicherten Wert mit Datum (E, Bitpanda-Schlüssel: gleiche Reihenfolge der Quellen). | Klein |
| FC-150 | P3 | [Belegt] | Wording | Mein Plan, Lohn, `ui/screens/ProjectionScreen.kt`, `SalaryDialog` | **«Schnitt deiner letzten 3 Lohnmonate» auch bei weniger Monaten.** `averageSalary` nimmt bis zu 3 Monate. Ist erst ein Lohn von CHF 5'200 gebucht, steht «Schnitt deiner letzten 3 Lohnmonate: CHF 5'200.00». | Die wirkliche Anzahl nennen, mit eigener Form für einen Monat. | Klein |
| FC-151 | P3 | [Belegt] | Wording | Sparprojektion, `ui/screens/ProjectionScreen.kt`, `ProjectionScreen` | **«Gerechnet wird mit» verschweigt den 13. Monatslohn.** Die Karte listet Monatslohn, Bonus, Fixkosten, übrige Ausgaben und Sparplan. Der 13. Monatslohn fehlt, obwohl er in der Planung zählt. Beispiel: Lohn 5'000 mit 13. Monatslohn: Im Jahr fliessen 5'000 mehr ein, als die Karte erklärt. | Eigene Zeile wie beim Bonus, wenn er eingeschaltet ist. | Klein |
| FC-152 | P3 | [Belegt] | Semantik | Mitteilung im Januar, `notify/ReminderWorker.kt`, `ReminderWorker` | **Mitteilung kündigt den Monatsrückblick an, die App zeigt den Jahresrückblick.** Die App zeigt im Januar zuerst den Jahresrückblick und hält den Monatsrückblick zurück, bis jener erledigt ist (`review` in `BudgetViewModel.kt`, `yr != null`). Die Mitteilung prüft das nicht. Lohn am 25. Januar, Jahresrückblick noch offen: Am 26. meldet das Handy «Der Monatsrückblick ist bereit.», auf der Übersicht steht er nicht. | Die Mitteilung kommt nur, wenn die Karte auch erscheint, oder nennt den Jahresrückblick. | Klein |
| FC-153 | P3 | [Belegt] | Wording | Übersicht, Rechnung bis zum Lohn, `ui/screens/OverviewScreen.kt`, `FreeDetails` | **Sparbetrag pro Monat heisst auch «Monats-Sparziel».** In Mein Plan heisst derselbe Wert «Sparziel pro Monat», unter Budgets und hier «Monats-Sparziel», in den Rückblicken nur «Sparziel». Daneben gibt es «Sparziele» wie «Ferien», die etwas anderes sind. | Überall «Sparziel pro Monat» (Vorschlag in BL-078). | Klein |
| FC-154 | P3 | [Belegt] | Wording | Sparziele, `ui/screens/Goals.kt`, `GoalState` | **Ende eines Sparziels: «abgeschlossen» und «Eingelöst» für dasselbe.** Der Knopf heisst «Ziel abschliessen», die Meldung sagt «abgeschlossen», danach steht am Ziel «Eingelöst» mit vollem Balken. Das gilt auch, wenn nichts daraus bezahlt wurde, z. B. ein Velo für CHF 1'200, das man nicht mehr will. | Ein Wort für Knopf, Meldung und Stand. Dokumentierter Status ist «eingelöst» (Steckbrief 9). | Klein |
| FC-156 | P3 | [Belegt] | Wording | Mein Plan, `ui/screens/PlanScreen.kt`, `PlanScreen` | **«Trag» und «Trage» für denselben Hinweis.** Mein Plan schreibt «Trag zuerst deinen Monatslohn ein», die Sparprojektion «Trage zuerst deinen Monatslohn ein». | Eine Form für beide Seiten. | Klein |
| FC-157 | P3 | [Belegt] | Wording | Mein Plan, Zeile Lohn, `ui/screens/PlanScreen.kt`, `PlanScreen` | **«13. Lohn» neben «13. Monatslohn».** Die Zeile sagt «13. Lohn im Dezember», das Fenster dahinter und «Fällig» sagen «13. Monatslohn». | Überall «13. Monatslohn» (CLAUDE.md, Rechenregeln). | Klein |
| FC-158 | P3 | [Belegt] | Wording | Sparkonto abgleichen, `ui/screens/SavingsAccountScreen.kt`, `SavingsBalanceSheet` | **«laut Bank» neben «laut Bank-App».** Beim Sparkonto heisst das Feld «Stand heute laut Bank», beim Lohnkonto steht für dieselbe Eingabe «Stand laut Bank-App heute.» | Gleiche Worte in beiden Fenstern. | Klein |
| FC-159 | P3 | [Belegt] | Wording | Übersicht, Pfeil neben «gespart», `ui/screens/OverviewScreen.kt`, `OverviewScreen` | **Vorlesetext sagt noch «Zum Monat».** Der Bereich heisst «Lohnmonat», der Vorlesetext des Pfeils nennt den alten Namen. | «Zum Lohnmonat» (CLAUDE.md, Design: Lohnmonat, früher «Monat»). | Klein |
| FC-163 | P3 | [Belegt] | Wording | Auswertung, Zahlung an, `ui/screens/AnalysisScreen.kt`, `AnalysisScreen` | **«Ohne Bezeichnung» in Auswertung und Liste.** Der Umschalter heisst «Zahlung an», der Sammelposten darunter «Ohne Bezeichnung». Die Liste dahinter trägt denselben alten Titel (`BookingsPart.title`). | «Ohne Zahlung an» oder ein anderer Ausdruck mit dem heutigen Feldnamen. | Klein |
| FC-164 | P3 | [Belegt] | Wording | Lohnmonat, Auswertung, `ui/screens/SavingsScreen.kt`, `SavingsScreen` | **Link sagt «Geschäft», die Seite sagt «Zahlung an».** Der Link verspricht «Nach Kategorie oder Geschäft», auf der Seite steht «Kategorie» und «Zahlung an». | Gleicher Ausdruck an beiden Orten. | Klein |
| FC-166 | P3 | [Belegt] | Wording | Einstellungen, Jetzt sichern, `ui/BudgetViewModel.kt`, `exportTo` | **Sicherung speichern: technische Meldung des Systems.** Auch hier steht der Wortlaut der Ausnahme da, z. B. bei vollem Speicher oder fehlender Berechtigung ein englischer Satz von Android. | Ursache in Alltagssprache und was zu tun ist, z. B. «Wähle einen anderen Ort». | Klein |
| FC-167 | P3 | [Belegt] | Wording | Einstellungen, Automatisch sichern, `ui/BudgetViewModel.kt`, `autoBackupIfDue` | **Automatische Sicherung: jede Ursache heisst «Ordner nicht mehr erreichbar».** Der Text steht für jede Ausnahme ausser dem verlorenen Passwort-Schlüssel, auch bei vollem Speicher. Ordner neu wählen hilft dann nicht. | Nur bei fehlendem Zugriff so melden, sonst die wirkliche Ursache. | Klein |
| FC-168 | P3 | [Belegt] | Wording | Einstellungen, Bitpanda-Schlüssel, `data/PriceService.kt`, `checkKey` | **Bitpanda: Fehlermeldung mit HTTP-Code.** Bei einer Störung steht «Bitpanda antwortet nicht richtig (Fehler 503)». Die Zahl hilft im Alltag nicht, und es fehlt, was zu tun ist. | Ohne Code, dafür «Versuche es später nochmals», wie bei der Meldung zum Euro-Kurs. | Klein |
| FC-169 | P3 | [Belegt] | Wording | Ersteinrichtung, Sicherung wiederherstellen, `ui/BudgetApp.kt`, `BudgetApp` | **Gescheiterte Wiederherstellung verweist für die Einrichtung auf den falschen Ort.** Die Einrichtung ist dann schon beendet und lässt sich nirgends mehr öffnen. Unter dem Zahnrad liegt nur das erneute Einlesen, Lohn und Startwerte stehen an anderen Orten. | Sagen, wo man die Sicherung nochmals einliest und wo man Startwerte und Lohn einträgt. | Klein |
| FC-170 | P3 | [Belegt] | Wording | Buchung, Kosten teilen, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | **Buchung: Anteil leer oder unlesbar meldet «muss kleiner als der Betrag sein».** `shareOk` ist auch falsch, wenn das Feld leer ist. Bei CHF 80.00 und gelöschtem Anteil steht der Satz sofort da, obwohl nichts zu gross ist. | «Anteil fehlt» bei leerem Feld, «Ungültiger Betrag» bei Unlesbarem. | Klein |
| FC-171 | P3 | [Belegt] | Wording | Fixkost bearbeiten, `ui/screens/ProjectionScreen.kt`, `FixedCostScreen` | **Fixkost: falscher Anteil ohne jeden Text.** Bei 150 % oder einem Anteil über dem Betrag färbt sich das Feld rot, und «Speichern» macht nichts ausser einer Vibration. `ShareInput` zeigt keinen Text, die Buchung dagegen schon. | Kurzer Text unter dem Feld wie bei der Buchung. | Klein |
| FC-172 | P3 | [Belegt] | Wording | Buchung, Einkauf aufteilen, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | **Aufteilen: Unlesbares meldet «Muss kleiner als der Betrag sein».** Auch bei «0» oder «12..5» kommt dieser Satz, obwohl 0 kleiner als der Betrag ist. | «Ungültiger Betrag» bei Unlesbarem oder 0. | Klein |
| FC-173 | P3 | [Belegt] | Wording | Buchung erfassen, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | **Buchung: Unlesbarer Betrag heisst «Betrag fehlt».** Nach «Speichern» mit «12.50.3» steht «Betrag fehlt», obwohl etwas im Feld steht. | «Ungültiger Betrag», wie in den anderen Fenstern. | Klein |
| FC-174 | P3 | [Belegt] | Wording | Fixkost bearbeiten, `ui/screens/ProjectionScreen.kt`, `FixedCostScreen` | **Fixkost: Unlesbarer Betrag heisst «Betrag fehlt».** Gleich wie bei der Buchung: Auch «0» oder «12..5» gilt als fehlend. | «Ungültiger Betrag», wenn etwas im Feld steht. | Klein |
| FC-177 | P3 | [Belegt] | Wording | Meldung nach dem Wiederherstellen, `ui/screens/SettingsScreen.kt`, `SettingsScreen` | **«1 Buchungen und 1 Bitcoin-Einträge».** Es gibt keine Einzahl. Mit einem Startbestand und 240 Buchungen steht «240 Buchungen und 1 Bitcoin-Einträge wurden eingelesen.» Dieselbe Zeile steht in `BudgetApp.kt`. | Einzahl für beide Zahlen, wie bei «1 Buchung». | Klein |
| FC-178 | P3 | [Belegt] | Wording | Übersicht, Kopf, `ui/screens/OverviewScreen.kt`, `OverviewScreen` | **Spanisch: «faltan 1 día».** Nur das Wort für den Tag wechselt, das Verb davor bleibt in der Mehrzahl. Am Tag vor dem Lohn steht «faltan 1 día». | «falta 1 día»: zwei ganze Sätze mit Platzhaltern (CLAUDE.md, Sprachen). | Klein |
| FC-179 | P3 | [Belegt] | Wording | Übersicht, Letzte Bewegungen, `ui/screens/OverviewScreen.kt`, `OverviewScreen` | **Spanisch: «Todo» statt «Todos» bei den Bewegungen.** «Alle» ist immer mit «Todo» übersetzt. Neben «Últimos movimientos» ist das die falsche Form. | «Todos». | Klein |
| FC-180 | P3 | [Belegt] | Wording | Erfassen und Filter, Kategorien, `ui/components/Form.kt`, `ShowAll` | **Spanisch: «Todo» statt «Todas» bei den Kategorien.** Der Knopf über den Kacheln klappt alle «Categorías» auf und heisst «Todo». | «Todas». | Klein |
| FC-181 | P3 | [Belegt] | Wording | Filter der Buchungen, `ui/screens/BookingFilter.kt`, `TypeFilter` | **Spanisch: «Todo» statt «Todos» im Filter.** Neben «Gastos» und «Ingresos» steht «Todo» für alle Buchungen («movimientos»). | «Todos». | Klein |
| FC-182 | P3 | [Belegt] | Wording | Buchung, Zeile Fixkost, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | **Spanisch: Fixkost «Ninguna» in der Buchung.** Neben «Gasto fijo» steht «Ninguna». «Gasto» ist männlich, die gleiche Zeile passt nur zur Kategorie. | «Ninguno». | Klein |
| FC-183 | P3 | [Belegt] | Wording | Buchung, Fenster Fixkost, `ui/screens/EditBookingScreen.kt`, `FixedPickSheet` | **Spanisch: Fixkost «Ninguna» im Auswahlfenster.** Die erste Wahl im Fenster «Gasto fijo» heisst «Ninguna». | «Ninguno». | Klein |
| FC-184 | P3 | [Belegt] | Wording | Mein Plan, Fenster Lohn, `ui/screens/ProjectionScreen.kt`, `SalaryDialog` | **Lohntag «22.» mit deutschem Punkt in Englisch und Spanisch.** Der Punkt ist fest eingetragen. Auf Englisch steht «Payday 22.», in Mein Plan dagegen übersetzt ohne Punkt. | Die Schreibweise läuft über `tr`, wie in Mein Plan. | Klein |
| FC-185 | P3 | [Belegt] | Wording | Budgets, Rechnung, `util/Texts.kt`, `Texts` | **Spanisch: «Disponible» für zwei verschiedene Beträge.** «Frei» (bis zum Lohn) und «Verteilbar» (für Budgets) heissen beide «Disponible», obwohl die Beträge ganz verschieden sind, z. B. 640 und 2'100. | Eigener Ausdruck für «Verteilbar», z. B. «Por repartir». | Klein |
| FC-186 | P3 | [Belegt] | Wording | Navigation, Planung, Rückblick, `util/Texts.kt`, `Texts` | **Spanisch: «Resumen» für Übersicht, Jahresübersicht und Rückblicke.** Der Bereich heisst «Resumen», die Jahresübersicht «Resumen del año» und der Jahresrückblick «Resumen de 2026». Die letzten zwei sind kaum zu unterscheiden, eines plant, das andere blickt zurück. | Verschiedene Wörter wie im Deutschen und Englischen (Overview, Year overview, Review). | Mittel |
| FC-187 | P3 | [Belegt] | Wording | Übersicht, Fällig, `util/Texts.kt`, `Texts` | **Englisch und Spanisch: «Buchen» und «Erfassen» heissen gleich.** Unter «Fällig» bucht «Buchen» sofort, «Erfassen» öffnet das Formular (Lohn). Auf Englisch heissen beide «Record», auf Spanisch «Registrar». | Zwei verschiedene Wörter, z. B. «Enter» und «Ingresar» für das Formular. | Klein |
| FC-188 | P3 | [Belegt] | Wording | Abgleichen, Unterschied buchen, `ui/BudgetViewModel.kt`, `bookDifference` | **Notiz «Abgleich» wird in der gewählten Sprache gespeichert.** Auf Englisch gebucht, steht die übersetzte Notiz fest in der Buchung. Nach dem Wechsel auf Deutsch bleibt sie englisch, denn die Liste zeigt sie als eigenen Text. | Deutsch speichern und nur bei der Anzeige übersetzen (CLAUDE.md, Sprachen: Standardnamen). | Mittel |
| FC-189 | P3 | [Belegt] | Wording | Sparkonto einrichten, `ui/BudgetViewModel.kt`, `setupSavings` | **Notiz «Rücklagen Sparziele» wird in der gewählten Sprache gespeichert.** Gleich wie bei «Abgleich»: Der Übertrag trägt den übersetzten Text auf Dauer. | Deutsch speichern und nur bei der Anzeige übersetzen (CLAUDE.md, Sprachen). | Mittel |
| FC-190 | P3 | [Belegt] | Wording | Übersicht, Jahresrückblick, `ui/screens/OverviewScreen.kt`, `YearReviewCard` | **«Gespart in 2026».** «in 2026» ist kein gutes Deutsch. Die Jahresübersicht schreibt «Gespart im Jahr 2026». | «Gespart im Jahr 2026» an beiden Orten. | Klein |
| FC-191 | P3 | [Belegt] | Wording | Mitteilung zu Fälligem, `notify/Reminders.kt`, `Reminders` | **Mitteilung enthält eine Tipp-Anleitung.** Unter dem Titel steht «Zum Erfassen antippen.» | Sachlich und ohne Anleitung (CLAUDE.md, Design: keine «Tippe …»-Anleitungen). | Klein |

### Geänderte Prioritäten gegenüber Pass 1 bis 3

| ID | Vorher | Jetzt | Grund |
|---|---|---|---|
| FC-080 | P1 | P0 | «Frei bis zum Lohn» ist nach jedem Rückzug vom Sparkonto zu tief, auch ohne Sparziel. Kein Test deckt einen Rückzug ab. |
| FC-084 | P1 | P0 | Ein neuer Sparplan-Betrag verfälscht Lohnkonto und «Frei» sofort. Das Fenster schlägt den alten Beginn vor und fragt nicht, ab wann der neue Betrag gilt. |
| FC-085 | P2 | P1 | Gleiche Ursache wie FC-084, der Stand der Konten ist danach falsch. |
| FC-086 | P2 | P1 | Kommt bei jedem Mehrkauf vor, das Lohnkonto bleibt falsch. |
| FC-044 | P2 | P1 | «Frei» ist um die ganze Fixkost zu hoch, also in die gefährliche Richtung. |
| FC-043 | P1 | P2 | Tritt nur bei Lohntag 1 oder 2 auf. Der dokumentierte Lohntag ist der 22. |

Der Nachweis blieb bei allen Funden gleich. Bei FC-082 ist das Soll genauer gefasst, bei FC-043 kam eine Beobachtung dazu.

### Funde mit gemeinsamer Ursache

Diese Funde lassen sich zusammen beheben. Jeder bleibt oben einzeln stehen.

| Gruppe | Fund-IDs |
|---|---|
| Rückzug vom Sparkonto | FC-080, FC-096 |
| Sparplan ohne Verlauf der Beträge | FC-084, FC-085, FC-086, FC-089 |
| Lohntag 1 oder 2 | FC-043, FC-094 |
| Gelöschtes wird nicht wieder fällig | FC-044, FC-045, FC-046 |
| App-Sperre | FC-001, FC-002, FC-003, FC-004 |
| Doppeltipp | FC-005, FC-016, FC-033, FC-042, FC-060 |
| Bitcoin-Bestand am Datum prüfen | FC-022, FC-023, FC-024, FC-090 |
| Startbestand ohne Kaufbetrag | FC-091, FC-145 |
| Prozente abgeschnitten | FC-092, FC-093 |
| «Beträge verbergen» | FC-063, FC-064, FC-065, FC-066, FC-067, FC-068, FC-069, FC-070, FC-071, FC-072, FC-073, FC-074, FC-075, FC-076, FC-077, FC-078 |
| Startwerte ohne «Rückgängig» | FC-037, FC-038, FC-039 |
| Negative Eingaben | FC-110, FC-111, FC-112, FC-113, FC-136 |
| Überlange Zahlen | FC-108, FC-109 |
| «erfasst ab» im Jahresrückblick | FC-102, FC-148 |
| Meldungen der Sicherung | FC-010, FC-056, FC-165, FC-166, FC-167 |
| Wiederherstellen in der Einrichtung | FC-011, FC-169 |
| Passwort der Sicherung | FC-142, FC-143 |
| Erklärung zu Fixkosten und Budgets | FC-139, FC-140, FC-141 |
| «Betrag fehlt» bei Unlesbarem | FC-173, FC-174 |
| Spanisch: Geschlecht | FC-179, FC-180, FC-181, FC-182, FC-183 |
| Übersetzt gespeicherte Notizen | FC-188, FC-189 |

## Pflicht-Output 4: Terminologie- und Wording-Korrekturtabelle

EN ist britisches Englisch, ES mexikanisches Spanisch mit «tú». Platzhalter wie {0} bleiben stehen. Wo ein deutscher Text gleich bleibt, die Übersetzung aber nicht, braucht `util/Texts.kt` einen eigenen Eintrag.

| ID | Wo (Screen & Datei/Key) | Aktuelles Wording | Problem / Abweichung zum Code | Exakter Textvorschlag (DE + weitere Sprachen) |
|---|---|---|---|---|
| FC-010 | Ergebnis-Fenster der Sicherung, `ui/BudgetApp.kt`, `BackupResult` | «Wiederhergestellt» | Titel erscheint auch nach einer geglückten Sicherung. | DE «Gesichert» · EN «Backed up» · ES «Respaldado» (Zeile besteht schon) |
| FC-054 | Bitcoin-Kurs, `util/PriceCheck.kt`, `PriceCheck` | « (offline)» | Verbindung steht, der neue Kurs ist nur nicht bestätigt. | DE « (nicht bestätigt)» · EN « (unconfirmed)» · ES « (sin confirmar)» |
| FC-056 | Automatische Sicherung, `ui/BudgetViewModel.kt`, `autoBackupIfDue` | «Der Ordner ist nicht mehr erreichbar. Bitte wähle ihn neu.» | Steht auch bei vollem Speicher. | Für alle anderen Ursachen: DE «Automatische Sicherung fehlgeschlagen. Prüfe den freien Speicher.» · EN «Automatic backup failed. Check the free storage.» · ES «El respaldo automático falló. Revisa el espacio libre.» |
| FC-139 | Budgets, Fenster einer Kategorie, `ui/screens/CategoriesScreen.kt`, `CategoryDialog` | «Zusätzlich zu den Fixkosten von {0} / Mt.» | Beim Jahresbudget sind die Fixkosten enthalten. | Nur beim Jahresbudget: DE «Gilt vom 1. Januar bis 31. Dezember, Fixkosten von {0} / Mt. enthalten» · EN «Applies from 1 January to 31 December, including fixed costs of {0} / mo.» · ES «Vale del 1 de enero al 31 de diciembre, incluye los gastos fijos de {0} / mes» |
| FC-140 | Mein Plan, «So wird gerechnet», `ui/screens/PlanScreen.kt`, `PlanScreen` | «Ausgaben in Kategorien mit Fixkost zählen nicht noch einmal als übrige Ausgaben.» | Das Monatsbudget zählt ganz dazu. | DE «Monatsbudgets zählen zusätzlich zu den Fixkosten der Kategorie, in Jahresbudgets sind die Fixkosten enthalten.» · EN «Monthly budgets count on top of the category’s fixed costs; yearly budgets include them.» · ES «Los presupuestos mensuales se suman a los gastos fijos de la categoría; los anuales ya los incluyen.» |
| FC-141 | Sparprojektion, «So wird gerechnet», `ui/screens/ProjectionScreen.kt`, `ProjectionScreen` | «Ausgaben in Kategorien, die einer Fixkost zugeordnet sind, zählen nicht noch einmal als übrige Ausgaben.» | Wie FC-140. | Gleicher Satz wie bei FC-140 in allen drei Sprachen |
| FC-142 | Einstellungen, Mit Passwort schützen, `ui/screens/SettingsScreen.kt`, `SettingsScreen` | «Alle Sicherungen sind verschlüsselt.» | Ältere Dateien bleiben offen lesbar. | DE «Neue Sicherungen sind verschlüsselt. Ältere bleiben, wie sie sind.» · EN «New backups are encrypted. Older ones stay as they are.» · ES «Los respaldos nuevos están cifrados. Los anteriores se quedan como están.» |
| FC-143 | Einstellungen, Passwort ändern, `ui/screens/BackupPassword.kt`, `SetBackupPasswordDialog` | «Alle Sicherungen werden verschlüsselt, auch die automatischen.» | Beim Ändern fehlt die Folge für ältere Dateien. | Beim Ändern: DE «Gilt für neue Sicherungen, auch die automatischen. Ältere brauchen weiterhin das alte Passwort.» · EN «Applies to new backups, including the automatic ones. Older ones still need the old password.» · ES «Vale para los respaldos nuevos, también los automáticos. Los anteriores siguen necesitando la contraseña de antes.» |
| FC-144 | Mein Plan, Fixkosten, `ui/screens/PlanScreen.kt`, `PlanScreen` | «Fixkosten ohne Kategorie zählen doppelt, sobald du sie auch buchst.» | Meist erkennt die App die Zahlung. | DE «Fixkosten ohne Kategorie: Von Hand erfasste Zahlungen erkennt die App nur bei gleichem Namen und ähnlichem Betrag.» · EN «Fixed costs without a category: the app only recognises payments entered by hand if the name matches and the amount is similar.» · ES «Gastos fijos sin categoría: la app solo reconoce los pagos que registras a mano si el nombre coincide y el monto es parecido.» |
| FC-145 | Bitcoin-Startbestand, `ui/screens/BtcOpeningDialog.kt`, `BtcOpeningDialog` | «Wird für Gewinn/Verlust verwendet» | Stimmt bei 0.00 nicht. | Bei 0: DE «Betrag unbekannt: zählt nicht zum Gewinn/Verlust» · EN «Amount unknown: not included in profit/loss» · ES «Monto desconocido: no cuenta para ganancia/pérdida» |
| FC-146 | Bitcoin-Startbestand, `ui/screens/BtcOpeningDialog.kt`, `BtcOpeningDialog` | «Ohne aktuellen Kurs bitte den bezahlten Betrag eintragen» | Erscheint, solange nur die Menge fehlt. | Text bleibt, nur ohne Kurs zeigen. Fehlt die Menge, steht kein Hinweis |
| FC-147 | Übersicht, Rechnung bis zum Lohn, `ui/screens/OverviewScreen.kt`, `FreeDetails` | «Bis zum Lohn nichts geplant.» | Steht unter einer erwarteten Rückzahlung. | Text bleibt, nur zeigen, wenn auch keine Rückzahlung erwartet wird |
| FC-148 | Übersicht, Jahresrückblick, `ui/screens/OverviewScreen.kt`, `YearReviewCard` | «erfasst ab {0}» | Nennt den falschen Monat. | Text bleibt, {0} = Monat der ersten Buchung im Jahr |
| FC-149 | Einstellungen, Bitpanda-Schlüssel, `ui/screens/BitpandaKeyDialog.kt`, `BitpandaKeyDialog` | «CoinGecko» | Die Quelle ist geraten. | Wirkliche Quelle «CoinGecko» oder «Kraken», sonst DE «Letzter Kurs vom {0}» · EN «Last rate from {0}» · ES «Última cotización del {0}» |
| FC-150 | Mein Plan, Lohn, `ui/screens/ProjectionScreen.kt`, `SalaryDialog` | «Schnitt deiner letzten 3 Lohnmonate: {0}. Gut, wenn dein Lohn schwankt.» | Auch bei einem oder zwei Löhnen. | DE «Schnitt deiner letzten {0} Lohnmonate: {1}. Gut, wenn dein Lohn schwankt.» · EN «Average of your last {0} salary months: {1}. Useful if your salary varies.» · ES «Promedio de tus últimos {0} meses de sueldo: {1}. Útil si tu sueldo varía.»<br>Bei einem Monat: DE «Bisher ein Lohn gebucht: {0}» · EN «One salary recorded so far: {0}» · ES «Hasta ahora un sueldo registrado: {0}» |
| FC-151 | Sparprojektion, `ui/screens/ProjectionScreen.kt`, `ProjectionScreen` | Karte «Gerechnet wird mit» ohne 13. Monatslohn | Er zählt mit, steht aber nicht da. | Neue Zeile: DE «13. Monatslohn» · EN «13th salary» · ES «Aguinaldo» (Zeile besteht schon) |
| FC-152 | Mitteilung im Januar, `notify/ReminderWorker.kt`, `ReminderWorker` | «Der Monatsrückblick ist bereit.» | Die App zeigt zuerst den Jahresrückblick. | Dann: DE «Der Jahresrückblick ist bereit.» · EN «Your yearly review is ready.» · ES «Tu repaso del año está listo.» |
| FC-153 | Übersicht, Rechnung bis zum Lohn, `ui/screens/OverviewScreen.kt`, `FreeDetails` | «Monats-Sparziel», «Monats-Sparziel, noch offen» | In Mein Plan heisst es «Sparziel pro Monat». | DE «Sparziel pro Monat», «Sparziel pro Monat, noch offen» · EN «Savings goal per month», «Savings goal per month, still open» · ES «Meta de ahorro al mes», «Meta de ahorro al mes, pendiente» |
| FC-154 | Sparziele, `ui/screens/Goals.kt`, `GoalState` | «Ziel abschliessen», «abgeschlossen», «Eingelöst» | Zwei Wörter für denselben Stand. | Knopf DE «Als eingelöst markieren» · EN «Mark as redeemed» · ES «Marcar como cumplida»<br>Meldung DE «Sparziel «{0}» eingelöst» · EN «Savings goal ‘{0}’ redeemed» · ES «Meta de ahorro “{0}” cumplida» |
| FC-156 | Mein Plan, `ui/screens/PlanScreen.kt`, `PlanScreen` | «Trag zuerst deinen Monatslohn ein» und «Trage zuerst …» | Zwei Formen. | DE «Trag zuerst deinen Monatslohn ein» an beiden Orten · EN und ES bleiben |
| FC-157 | Mein Plan, Zeile Lohn, `ui/screens/PlanScreen.kt`, `PlanScreen` | «13. Lohn im {0}{1}», «Ohne 13. Lohn», «13. Lohn ab {0}: {1}» | Sonst «13. Monatslohn». | DE «13. Monatslohn im {0}{1}», «Ohne 13. Monatslohn», «13. Monatslohn ab {0}: {1}» · EN und ES bleiben |
| FC-158 | Sparkonto abgleichen, `ui/screens/SavingsAccountScreen.kt`, `SavingsBalanceSheet` | «Stand heute laut Bank» | Beim Lohnkonto «laut Bank-App». | DE «Stand heute laut Bank-App» · EN «Today’s balance in your banking app» · ES «Saldo de hoy en la app del banco» |
| FC-159 | Übersicht, Pfeil neben «gespart», `ui/screens/OverviewScreen.kt`, `OverviewScreen` | «Zum Monat» | Der Bereich heisst «Lohnmonat». | DE «Zum Lohnmonat» · EN «Go to Pay month» · ES «Ir a Mes de pago» |
| FC-163 | Auswertung, Zahlung an, `ui/screens/AnalysisScreen.kt`, `AnalysisScreen` | «Ohne Bezeichnung» | Der Umschalter heisst «Zahlung an». | DE «Ohne «Zahlung an»» · EN «Without ‘Paid to’» · ES «Sin “Pagado a”» |
| FC-164 | Lohnmonat, Auswertung, `ui/screens/SavingsScreen.kt`, `SavingsScreen` | «Nach Kategorie oder Geschäft» | Die Seite sagt «Zahlung an». | DE «Nach Kategorie oder «Zahlung an»» · EN «By category or ‘Paid to’» · ES «Por categoría o “Pagado a”» |
| FC-165 | Einstellungen, Sicherung wiederherstellen, `ui/BudgetViewModel.kt`, `importFrom` | «Einlesen fehlgeschlagen: No value for accounts» | Technischer Wortlaut auf Englisch. | DE «Diese Datei ist keine vollständige SpendSense-Sicherung. Deine bisherigen Daten sind unverändert.» · EN «This file is not a complete SpendSense backup. Your existing data is unchanged.» · ES «Este archivo no es un respaldo completo de SpendSense. Tus datos actuales no cambiaron.» |
| FC-166 | Einstellungen, Jetzt sichern, `ui/BudgetViewModel.kt`, `exportTo` | «Speichern fehlgeschlagen: {0}» | Technischer Wortlaut von Android. | DE «Speichern fehlgeschlagen. Wähle einen anderen Ort oder prüfe den freien Speicher.» · EN «Saving failed. Choose another location or check the free storage.» · ES «No se pudo guardar. Elige otro lugar o revisa el espacio libre.» |
| FC-167 | Einstellungen, Automatisch sichern, `ui/BudgetViewModel.kt`, `autoBackupIfDue` | «Der Ordner ist nicht mehr erreichbar. Bitte wähle ihn neu.» | Gleiche Ursache wie FC-056. | Nur bei fehlendem Zugriff, sonst der Text von FC-056 |
| FC-168 | Einstellungen, Bitpanda-Schlüssel, `data/PriceService.kt`, `checkKey` | «Bitpanda antwortet nicht richtig (Fehler {0})» | Zahl hilft nicht, nächster Schritt fehlt. | DE «Bitpanda antwortet gerade nicht. Versuche es später nochmals.» · EN «Bitpanda is not responding right now. Try again later.» · ES «Bitpanda no responde en este momento. Intenta más tarde.» |
| FC-169 | Ersteinrichtung, Sicherung wiederherstellen, `ui/BudgetApp.kt`, `BudgetApp` | «{0} Die Einrichtung findest du danach unter Zahnrad → Sicherung wiederherstellen.» | Dort ist nur das Einlesen. | DE «{0} Sicherung nochmals einlesen: Zahnrad → Sicherung wiederherstellen. Lohn eintragen: Vermögen → Mein Plan.» · EN «{0} Import the backup again: gear icon → Restore backup. Enter your salary: Wealth → My plan.» · ES «{0} Importar el respaldo otra vez: engrane → Restaurar respaldo. Ingresar tu sueldo: Patrimonio → Mi plan.» |
| FC-170 | Buchung, Kosten teilen, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | «Anteil muss kleiner als der Betrag sein» | Steht auch bei leerem Feld. | Leer: DE «Anteil fehlt» · EN «Share missing» · ES «Falta tu parte»<br>Unlesbar: DE «Ungültiger Betrag» · EN «Invalid amount» · ES «Monto inválido» |
| FC-171 | Fixkost bearbeiten, `ui/screens/ProjectionScreen.kt`, `FixedCostScreen` | kein Text | Feld wird nur rot. | DE «Anteil muss kleiner als der Betrag sein» · EN «Your share must be less than the amount» · ES «Tu parte debe ser menor que el monto», leer oder unlesbar wie bei FC-170 |
| FC-172 | Buchung, Einkauf aufteilen, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | «Muss kleiner als der Betrag sein» | Kommt auch bei 0 und Unlesbarem. | Dann: DE «Ungültiger Betrag» · EN «Invalid amount» · ES «Monto inválido» |
| FC-173 | Buchung erfassen, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | «Betrag fehlt» | Es steht etwas im Feld. | Bei Unlesbarem: DE «Ungültiger Betrag» · EN «Invalid amount» · ES «Monto inválido» |
| FC-174 | Fixkost bearbeiten, `ui/screens/ProjectionScreen.kt`, `FixedCostScreen` | «Betrag fehlt» | Wie FC-173. | Bei Unlesbarem oder 0: DE «Ungültiger Betrag» · EN «Invalid amount» · ES «Monto inválido» |
| FC-175 | Fixkost bearbeiten, `ui/screens/ProjectionScreen.kt`, `FixedCostScreen` | «Monatlich», «Vierteljährlich», «Halbjährlich», «Jährlich» in allen Sprachen | Die Übersetzung wird nicht abgerufen. | DE bleibt · EN «Monthly», «Quarterly», «Half-yearly», «Yearly» · ES «Mensual», «Trimestral», «Semestral», «Anual» |
| FC-176 | Einstellungen, Bitpanda-Schlüssel, `ui/screens/BitpandaKeyDialog.kt`, `BitpandaKeyDialog` | EN «Spanner», ES «Llave de tuercas» | Übersetzung des Werkzeug-Symbols. | DE «Bitpanda-Schlüssel» · EN «Bitpanda key» · ES «Clave de Bitpanda» |
| FC-177 | Meldung nach dem Wiederherstellen, `ui/screens/SettingsScreen.kt`, `SettingsScreen` | «{0} Buchungen und {1} Bitcoin-Einträge wurden eingelesen.» | Keine Einzahl. | DE «Eingelesen: Buchungen {0}, Bitcoin-Einträge {1}» · EN «Imported: transactions {0}, Bitcoin entries {1}» · ES «Importado: movimientos {0}, registros de Bitcoin {1}» |
| FC-178 | Übersicht, Kopf, `ui/screens/OverviewScreen.kt`, `OverviewScreen` | ES «hasta el {0}, faltan 1 día» | Verb bleibt in der Mehrzahl. | Zwei ganze Sätze. Ein Tag: DE «bis {0}, noch 1 Tag{1}» · EN «until {0}, 1 day left{1}» · ES «hasta el {0}, falta 1 día{1}»<br>Mehrere: DE «bis {0}, noch {1} Tage{2}» · EN «until {0}, {1} days left{2}» · ES «hasta el {0}, faltan {1} días{2}» |
| FC-179 | Übersicht, Letzte Bewegungen, `ui/screens/OverviewScreen.kt`, `OverviewScreen` | ES «Todo» | Es geht um «movimientos». | DE «Alle» · EN «All» · ES «Todos» (braucht einen eigenen Eintrag) |
| FC-180 | Erfassen und Filter, Kategorien, `ui/components/Form.kt`, `ShowAll` | ES «Todo» | Es geht um «categorías». | DE «Alle» · EN «All» · ES «Todas» (braucht einen eigenen Eintrag) |
| FC-181 | Filter der Buchungen, `ui/screens/BookingFilter.kt`, `TypeFilter` | ES «Todo» | Es geht um «movimientos». | DE «Alle» · EN «All» · ES «Todos» (Eintrag wie FC-179) |
| FC-182 | Buchung, Zeile Fixkost, `ui/screens/EditBookingScreen.kt`, `EditBookingScreen` | ES «Ninguna» | «Gasto fijo» ist männlich. | DE «Keine» · EN «None» · ES «Ninguno» (braucht einen eigenen Eintrag) |
| FC-183 | Buchung, Fenster Fixkost, `ui/screens/EditBookingScreen.kt`, `FixedPickSheet` | ES «Ninguna» | Wie FC-182. | DE «Keine» · EN «None» · ES «Ninguno» (Eintrag wie FC-182) |
| FC-184 | Mein Plan, Fenster Lohn, `ui/screens/ProjectionScreen.kt`, `SalaryDialog` | «22.» in allen Sprachen | Deutscher Punkt in EN und ES. | DE «{0}.» · EN «Day {0}» · ES «Día {0}» |
| FC-185 | Budgets, Rechnung, `util/Texts.kt`, `Texts` | ES «Disponible», «Disponible al mes» | Auch «Frei» heisst «Disponible». | DE «Verteilbar», «Verteilbar pro Monat» · EN «To allocate», «To allocate per month» · ES «Por repartir», «Por repartir al mes» |
| FC-186 | Navigation, Planung, Rückblick, `util/Texts.kt`, `Texts` | ES «Resumen del año», «Resumen de {0}», «Resumen del mes» | Planung und Rückblick sind kaum zu unterscheiden. | DE und EN bleiben · ES Jahresübersicht «Panorama del año», Rückblicke «Repaso de {0}» und «Repaso del mes» |
| FC-187 | Übersicht, Fällig, `util/Texts.kt`, `Texts` | EN «Record», ES «Registrar» für «Buchen» und «Erfassen» | Eines bucht sofort, das andere öffnet das Formular. | DE bleibt · «Erfassen»: EN «Enter» · ES «Ingresar» |
| FC-188 | Abgleichen, Unterschied buchen, `ui/BudgetViewModel.kt`, `bookDifference` | «Abgleich», «Abgleich Sparkonto» | Wird übersetzt gespeichert. | Texte bleiben, gespeichert wird immer der deutsche Text, übersetzt nur in der Anzeige |
| FC-189 | Sparkonto einrichten, `ui/BudgetViewModel.kt`, `setupSavings` | «Rücklagen Sparziele» | Wie FC-188. | Texte bleiben, Lösung wie FC-188 |
| FC-190 | Übersicht, Jahresrückblick, `ui/screens/OverviewScreen.kt`, `YearReviewCard` | «Gespart in {0}» (Jahr) | Kein gutes Deutsch. | DE «Gespart im Jahr {0}», «Mehr ausgegeben im Jahr {0}» · EN und ES bleiben |
| FC-191 | Mitteilung zu Fälligem, `notify/Reminders.kt`, `Reminders` | «Zum Erfassen antippen.» | Anleitung statt Aussage. | DE «Noch nicht gebucht.» · EN «Not recorded yet.» · ES «Aún sin registrar.» |

## Pflicht-Output 5: Produkt- und Logik-Fragen

`docs/entscheidungen.md` beantwortet keine dieser Fragen.

1. **Gelöschte Zahlung (FC-044, FC-045, FC-046):** Du buchst die Miete, den Lohn oder den Bitcoin-Kauf und löschst die Buchung am nächsten Tag wieder. Soll der Posten von selbst wieder unter «Fällig» erscheinen? *Empfehlung: ja. Sonst zeigt «Frei bis zum Lohn» bei der Miete zu viel an.*
2. **Mehr Bitcoin verkauft als gekauft (FC-024):** Du löschst oder verkleinerst einen Kauf, von dem du schon Bitcoin verkauft hast. Soll die App das verhindern oder nur warnen? *Empfehlung: verhindern, mit einem kurzen Satz, welcher Verkauf im Weg steht. Der Bestand soll nie unter 0 fallen.*
3. **Kontostand am Monatsende (FC-098):** Der Lohnmonat und die Jahresübersicht zeigen für denselben Tag zwei verschiedene Beträge. Soll das Geld, das du laut Plan noch aufs Sparkonto überweist, beim erwarteten Lohnkonto schon weg sein? *Empfehlung: ja, auf beiden Seiten, mit einer eigenen Zeile für diesen Übertrag.*
4. **Auswertung «Jahr» (FC-101):** Du hast die Ferien vom November schon im Voraus eingetragen. Sollen sie in der Auswertung des Jahres sofort mitzählen oder erst im November? *Empfehlung: erst an ihrem Datum, wie beim Jahresbudget.*
5. **Farbe von Umbuchungen (FC-128):** Geld vom Sparkonto und der Erlös aus einem Bitcoin-Verkauf stehen in den Listen grün mit Plus, wie der Lohn. Soll das grau sein, weil es kein neues Geld ist? *Empfehlung: grau, wie bei Rückerstattungen.*

## ID-Prüfung per Skript

```text
Rohfunde im Anhang: 191 | lückenlos FC-001 bis FC-191: True
Backlog-Punkte: 187 | P0 2, P1 10, P2 55, P3 120
Explizit entkräftet: 4 | FC-155, FC-160, FC-161, FC-162
Weder im Backlog noch entkräftet: keine
In beiden: keine
Doppelt im Backlog: keine
Erfundene IDs vor dem Anhang: keine
Anhang wortgleich mit dem Stand vor Pass 4: True
Steckbrief-Block unverändert: True
Eszett im neuen Text: 0
```

## Anhang: Rohfunde Pass 0–3

## Pass 0

### 0.1 Aufräumen

- Branch `audit/func-2027-q1` neu ab `origin/main` erstellt, es gab ihn noch nicht.
- `docs/func-audit-master.md`, `docs/func-audit-claude.md` und `docs/func-audit-gemini.md` gab es nicht. Es war nichts zu übertragen und nichts zu löschen.
- App-Code unverändert.

### 0.2 Verbindliche Regeln (Soll)

Gelesen: `CLAUDE.md`, `docs/entscheidungen.md`, `docs/ui-standards.md`, `README.md` ganz. In `docs/backlog.md` die 103 zusammengefassten Punkte (BL-001 bis BL-103), Fragen und Ideen; die 546 Einzelfunde dahinter sind nicht einzeln gelesen. Pass 1 bis 3 schlagen sie pro Bereich nach.

**Geld und Zeit**
1. Beträge sind ganze Rappen. Schätzungen erscheinen in ganzen Franken, Gebuchtes, Kontostände und Budgets mit Rappen.
2. Monat heisst Lohnmonat. Kalendermonat oder Kalenderjahr gelten nur bei Buchungen, Jahresbudgets, Jahresrückblick, Auswertung «Jahr» und Projektion.
3. Verglichen wird nur mit ganzen Lohnmonaten.
4. Neue Beträge (Lohn, 13., Fixkosten, Budgets) gelten erst ab ihrem Monat. Vergangenes kommt immer aus den Buchungen.
5. Vorerfasstes zählt erst an seinem Datum im Kontostand.

**Was als was zählt**
1. Ausgaben zählen mit dem eigenen Anteil und ohne den Teil aus einem Sparziel. Der Kontostand rechnet mit dem vollen Betrag.
2. Rückerstattungen mindern die Ausgaben, sind grau und nie grün.
3. Bitcoin-Käufe und Überträge sind Umschichten, kein Ausgeben. Der Bitcoin-Kauf zählt zum Sparziel.
4. Eine Buchung gehört höchstens zu einer Fixkost, zugeordnet über die Nummer.
5. Budgets sind ein Maximum und gelten für alles über den Fixkosten der Kategorie.
6. «Frei bis zum Lohn» kennt weder Budgets noch 13. Monatslohn noch Bonus.

**Verhalten**
1. Nichts wird automatisch gebucht. Buchen und Löschen gehen mit «Rückgängig» statt Rückfrage.
2. Beim Wechsel des Bereichs beginnen Buchungen und Lohnmonat wieder beim laufenden Monat, Suche und Filter sind zu.
3. Was antippbar wirkt, ist antippbar.
4. Kategorie ist bei neuen Ausgaben Pflicht. Von «Zahlung an/von» und «Wofür» genügt eines.
5. «Beträge verbergen» gilt überall, auch in Meldungen.

**Grenzen («Nicht umsetzen»)**
- Kein Login, keine Cloud, kein Internet im Hintergrund, keine Teuerung und keine Kursprognose.
- Keine weiteren Konten, Steuerübersicht, CSV-Export, Budgets pro einzelnem Monat, Widget, Abo-Erkennung, Leseseite für Buchungen, Lohnkonto-Seite oder «Was kommt»-Seite.
- «Rückgängig» bleibt bei etwa 4 Sekunden. Über Mitternacht verschobene Mitteilungen werden nicht nachgeholt. Feiertage zählt die App nicht.
- Der Jahresrückblick bleibt beim Kalenderjahr. Abweichungen zur Jahresübersicht sind gewollt.

### 0.3 Domänen-Steckbrief

Steht zuoberst in dieser Datei. Yannic hat am 30.12.2026 die drei Fragen beantwortet, alle gemäss Vorschlag:

1. **Durchschnitte in der Planung:** Lohn (letzte 3 Löhne) und Bonus (frühere Boni) bleiben als freiwillige Ausnahme.
2. **Bitcoin-Verkauf mit früherem Datum:** Es gilt der Bestand am gewählten Tag. (berührt BL-034)
3. **«Beträge verbergen»:** Prozente, Balken und vorausgefüllte Felder bleiben sichtbar, ausser dem Feld beim Sparkonto. (berührt BL-003, BL-097 bis BL-099)

Danach hat er den ganzen Steckbrief bestätigt. Auch die drei aus dem Code abgeleiteten Regeln gelten damit als Soll: Betrag immer grösser als 0, Bitcoin-Bestand nie unter 0, automatische Sicherung alle 7 Tage.

### 0.4 Tests

**Ergebnis:** Grün. Die Läufe [520](https://github.com/yannicraphael/budget-android/actions/runs/52753979364) (geprüfter Stand) und [518](https://github.com/yannicraphael/budget-android/actions/runs/52751630479) (v1.0.518) auf `main` vom 30.12.2026 führten `test assembleRelease` ohne Fehler aus. Hier gibt es kein Android SDK, Tests laufen darum nur über GitHub Actions. Weil sich der App-Code seither nicht geändert hat, wurde nichts von Hand neu gestartet; der Push dieses Branches löst ohnehin einen Testbau aus.

**Umfang:** 47 Testklassen mit 273 Testfällen (gezählt nach `@Test`), keine ausgeschaltet. Dazu gehören `AppFlowTest` (ein ganzer Alltag in einem Test, mit Layout-Prüfung in drei Sprachen), `SheetDialogsTest` (öffnet die Eingabefenster), `MigrationTest` und `BackupRoundTripTest`.

**Layout-Bericht:** Bei 384 dp und normaler Schrift keine Meldung. Die übrigen Meldungen betreffen andere Breiten, Englisch, Spanisch und 130 % Schrift. Das Layout gehört zu Guide 1.

**Lücken** (gesucht mit Volltextsuche in `app/src/test`):

| Bereich | Was kein Test prüft |
|---|---|
| App-Sperre | Sperren, Entsperren, Neuaufbau, offenes Fenster beim Sperren (`ui/Privacy.kt`, `BudgetApp.kt`) |
| Einstieg von aussen | App-Verknüpfungen Ausgabe, Bitcoin, Suchen (`MainActivity.kt`, `res/xml/shortcuts.xml`) |
| Sicherung | Alte oder beschädigte Datei einlesen; `importFrom` und `exportTo` im ViewModel; Wiederherstellen aus der Ersteinrichtung |
| Mitternacht | App bleibt über den Tageswechsel offen (`refreshToday`) |
| Fremdwährungs-Kurse | Abruf bei der Europäischen Zentralbank, Verhalten ohne Netz (`data/FxService.kt`); die Umrechnung selbst ist getestet |
| «Frei bis zum Lohn» | Die Rechnung ist getestet, das Zusammentragen der Werte im ViewModel nur über den Ablauf-Test |
| Eingabefenster | Werden geöffnet, aber im Ablauf-Test nicht ausgefüllt und gespeichert; er ruft stattdessen die Speicher-Funktion auf |
| Mitteilungen | Abgelehnte Berechtigung, Neustart des Handys, Zeitumstellung |

### 0.5 App-Inventar

#### Hauptbereiche und Seiten

Alle Pfade ab `app/src/main/java/ch/privat/budget/`. Routen stehen in `ui/BudgetApp.kt`.

| Route | Parameter | Seite | Datei |
|---|---|---|---|
| `overview` | – | Übersicht (Startseite) | `ui/screens/OverviewScreen.kt` |
| `bookings` | – | Buchungen mit Suche | `ui/screens/BookingsScreen.kt` |
| `monat` | – | Lohnmonat | `ui/screens/SavingsScreen.kt` (`SavingsSection.MONTH`) |
| `vermoegen` | – | Vermögen | `ui/screens/SavingsScreen.kt` (`SavingsSection.WEALTH`), `Goals.kt` |
| `edit` | `id`, `btc`, `newBtc`, `transfer`, `newTransfer` (1 = aufs, 2 = vom Sparkonto) | Buchung, Bitcoin oder Übertrag erfassen und ändern | `ui/screens/EditBookingScreen.kt` |
| `month` | `m`, `cat`, `p` (1 = Lohnmonat), `t` (Teil), `later`, `y`, `shop` | Buchungen eines Zeitraums | `ui/screens/MonthBookings.kt` (`FilteredBookingsScreen`) |
| `category/{id}` | `m` | Kategorie | `ui/screens/MonthBookings.kt` (`CategoryScreen`) |
| `categories` | – | Kategorien und Budgets | `ui/screens/CategoriesScreen.kt` |
| `analysis` | `m` | Auswertung | `ui/screens/AnalysisScreen.kt` |
| `plan` | – | Mein Plan | `ui/screens/PlanScreen.kt` |
| `year` | `y`, `m` | Jahresübersicht | `ui/screens/YearScreen.kt` |
| `projection` | – | Sparprojektion | `ui/screens/ProjectionScreen.kt` |
| `fixed/{id}` | – | Fixkost mit Zahlungen | `ui/screens/FixedDetailScreen.kt` |
| `fixedEdit/{id}` | `askDate`, `id` −1 = neu | Fixkost erfassen und ändern | `ui/screens/ProjectionScreen.kt` (`FixedCostScreen`) |
| `savings` | – | Sparkonto | `ui/screens/SavingsAccountScreen.kt` |
| `bitcoin` | – | Bitcoin | `ui/screens/BitcoinScreen.kt` |
| `goal/{id}` | – | Sparziel | `ui/screens/Goals.kt` (`GoalScreen`) |
| `repayments` | – | Rückzahlungen | `ui/screens/RepaymentsScreen.kt` |
| `occasion/{id}` | – | Anlass | `ui/screens/OccasionScreens.kt` |
| `settings` | – | Einstellungen | `ui/screens/SettingsScreen.kt` |

Ohne eigene Route:

- Filter der Buchungen: `BookingFilterPage` in `ui/screens/BookingFilter.kt`, ganze Seite innerhalb von `bookings`
- Ersteinrichtung: `ui/screens/SetupScreen.kt`, liegt über der App
- Sperrbildschirm: `ui/screens/LockScreen.kt`, liegt über der App

Teile für `t` bei `month` (`BookingsPart`): `in`, `out`, `btc`, `goal`, `nocat`, `noname`.

Einstiege von aussen:

- App-Symbol
- App-Verknüpfungen `add`, `btc` und `search` (Extra `route`, wirkt erst nach dem Entsperren)
- Mitteilung (öffnet nur die App, kein Ziel; so entschieden)
- Kein Widget und keine Web-Links

#### Eingabefenster, Auswahlen und Rückfragen

| Bereich | Fenster | Datei |
|---|---|---|
| Übersicht, Einstellungen | Kontostand abgleichen (`BalanceAdjustDialog`) | `BalanceDialog.kt` |
| Übersicht | Für Sparziel zurücklegen (`GoalAmountDialog`) | `OverviewScreen.kt` |
| Buchung | Datum, Währung (`CurrencySheet`), Betrag in CHF (`ChfAmountSheet`), Fixkost wählen (`FixedPickSheet`), «Eingaben verwerfen?», «Favorit entfernen?» | `EditBookingScreen.kt`, `CurrencySheets.kt` |
| Buchungen, Lohnmonat, Auswertung, Kategorie | Monat wählen (`MonthPickerSheet`) | `Common.kt` |
| Filter | Von, Bis (`DateSheet`) | `BookingFilter.kt` |
| Kategorien | Kategorie neu und bearbeiten (`CategoryDialog`), Budgets vorschlagen (`SuggestionSheet`) | `CategoriesScreen.kt` |
| Mein Plan | Monatslohn (`SalaryDialog`), Bonus (`BonusDialog`), Bitcoin-Sparplan (`BtcPlanDialog`), Übrige Ausgaben (`VariableDialog`), Sparziel pro Monat (`SavingsTargetDialog`) | `ProjectionScreen.kt`, `PlanScreen.kt` |
| Auswahl darin | Monat im Jahr (`YearMonthSheet`), Lohntag (`DayOfMonthSheet`) | `Common.kt` |
| Fixkost | Nächste Zahlung, letzte Zahlung, «Gilt ab», Verwerfen | `ProjectionScreen.kt` |
| Sparprojektion | Vermögensziel (`WealthGoalSheet`), einmalige Ausgabe (`OneOffSheet`), Annahme zum Bitcoin-Kurs (`InputSheet`) | `ProjectionScreen.kt` |
| Vermögen, Sparziel | Sparziel neu und bearbeiten (`GoalDialog`), Einzahlen und Entnehmen (`GoalMoveDialog`) | `Goals.kt` |
| Vermögen, Sparkonto | Sparkonto einrichten (`SavingsSetupSheet`), abgleichen (`SavingsBalanceSheet`) | `SavingsAccountScreen.kt` |
| Lohnmonat, Anlass | Anlass (`OccasionSheet`) mit Zeitraum (`DateRangeSheet`) | `OccasionScreens.kt` |
| Bitcoin, Einstellungen | Bitcoin-Startbestand (`BtcOpeningDialog`) | `BtcOpeningDialog.kt` |
| Einstellungen | Stand vor SpendSense (`StartValuesSheet`), Startsaldo (`OpeningBalanceDialog`), Startwährung, Bitpanda-Schlüssel (`BitpandaKeyDialog`), Uhrzeit der Mitteilung (Menü) | `SettingsScreen.kt`, `BalanceDialog.kt`, `CurrencySheets.kt`, `BitpandaKeyDialog.kt` |
| Sicherung | Passwort setzen (`SetBackupPasswordDialog`), Passwort eingeben (`ImportPasswordDialog`), Einlesen bestätigen, Schutz ausschalten, Ergebnis | `BackupPassword.kt`, `SettingsScreen.kt`, `BudgetApp.kt` |

Bausteine dafür: `ui/components/InputSheet.kt`, `AskSheet.kt` (`AskSheet`, `DateSheet`, `DateRangeSheet`) und `Form.kt`.

Fenster von Android: Datei speichern, Datei öffnen, Ordner wählen, Fingerabdruck, Erlaubnis für Mitteilungen, Android-Einstellungen für Mitteilungen.

#### Daten und Rechnung

| Art | Bestand |
|---|---|
| Datenbank | Room, Version 22, 21 Migrationen (1 bis 22), `data/AppDatabase.kt` |
| Tabellen (11) | `accounts`, `categories`, `bookings`, `repayments`, `btc_purchases`, `btc_month_prices`, `transfers`, `savings_goals`, `favorites`, `fixed_costs`, `settings` |
| Gerätespeicher (prefs) | `ui` (Darstellung, Sprache, verbergen, Startwährung, Mitteilungen, erledigte Rückblicke), `security` (Sperre), `backup` (Ordner, letzte Sicherung, Passwortschutz), `btc_price` (Kurs, Schlüssel), `fx` (Währungskurse) |
| ViewModel | Nur eines: `ui/BudgetViewModel.kt` |
| Abgeleitete Zustände | `state`, `plan`, `goals`, `goalHistory`, `due`, `freeToSpend`, `budgetPlan`, `budgetPlanNext`, `review`, `yearReview`, `occasions`, `favorites` |
| Übergaben ausserhalb der Route | `vm.prefill` (Fälliges), `vm.prefillGoal` (Bezahlen aus Ziel), `vm.prefillRefund` (Erhalten) |
| Rechenbausteine | `util/`: `PayPeriod`, `FreeToSpend`, `YearPlan`, `Projection`, `BudgetPlan`, `FixedMonth`, `FixedSchedule`, `Recurring`, `Share`, `Shares`, `SavingsTarget`, `SavingsAccount`, `Btc`, `BtcStanding`, `AmountSteps`, `BudgetSteps`, `BudgetStatus`, `MonthReview`, `YearReview`, `Occasions`, `ShopRanking`, `NoteSuggest`, `BookingName`, `Refund`, `Fx`, `PriceCheck`, `Money`, `Dates`; dazu `ui/DueList.kt` und `ui/PayAccount.kt` |
| Netz | `data/PriceService.kt`, `data/BitpandaApi.kt`, `data/FxService.kt` |
| Export und Import | `data/Backup.kt` (JSON, Format 1), `BackupCrypto.kt`, `BackupKeyStore.kt`, `AutoBackupFolder.kt` |
| Hintergrund | `notify/ReminderScheduler.kt`, `ReminderWorker.kt`, `Reminders.kt` (ein Lauf pro Tag, nur wenn eingeschaltet) |
| Texte | `util/Texts.kt` und `util/Lang.kt`; App-Verknüpfungen in `res/values`, `values-en`, `values-es` |

#### Wichtigste Listen für Pass 2B

1. Übersicht: «Letzte Bewegungen»
2. Übersicht: «Fällig»
3. Buchungen nach Tagen, dazu Vorerfasstes
4. Suche und Filter
5. Seite «Ab …» mit allem Kommenden
6. Lohnmonat: Fixkosten
7. Lohnmonat: Budgets pro Monat und pro Jahr
8. Auswertung nach Kategorie und nach «Zahlung an»
9. Kategorie: Buchungen und 12 Monate
10. Jahresübersicht: Monate und Einzelheiten
11. Rückzahlungen
12. Sparkonto: Überträge
13. Bitcoin: Käufe pro Jahr
14. Sparziele, offen und eingelöst
15. Mein Plan: Fixkosten nach Rhythmus

#### Core Journeys

| Nr. | Reise | Weg |
|---|---|---|
| J1 | Einkauf erfassen | «+» → Betrag, «Zahlung an», Kategorie → Speichern → «Frei», Budget und Buchungen stimmen |
| J2 | Lohntag | Mitteilung oder Übersicht → «Fällig: Lohn» → Erfassen → neuer Lohnmonat → Sparziele füllen |
| J3 | Fixkosten bezahlen | «Fällig» → «Buchen» oder «Alle buchen» → Haken im Lohnmonat → «Frei» unverändert, weil schon abgezogen |
| J4 | Fixkost mit anderem Betrag | Buchen → Lohnmonat → «Betrag übernehmen» oder «Nein» → Plan ab diesem Monat |
| J5 | Geteilte Zahlung | Ausgabe mit «Kosten teilen» → Rückzahlungen → «Erhalten» → Einnahme → erledigt |
| J6 | Freitagskauf Bitcoin | «Fällig» oder «+» unter Vermögen → Kauf → Bestand, Bitpanda-Rest, Sparziel des Monats |
| J7 | Sparziel füllen und daraus bezahlen | Übertrag aufs Sparkonto → Ziel → «Bezahlen» → Ausgabe ohne Belastung des Monats → eingelöst |
| J8 | Budget ändern | Kategorien und Budgets → neuer Betrag «gilt ab» → Lohnmonat, Jahresübersicht, Projektion |
| J9 | Fehler korrigieren | Buchung suchen → ändern oder löschen → «Rückgängig» → alle Summen stimmen wieder |
| J10 | Handywechsel | Daten sichern → neue Installation → Ersteinrichtung → Wiederherstellen → gleiche Zahlen |

## Pass 1 – Klick zu Wirkung, Seitenwechsel, Gleichstand, Einstiege, Netz und Zeit

Stand 30.12.2026. Geprüft durch Lesen des Codes von jedem Knopf über das ViewModel bis zur Datenbank und zurück. Tests und App liefen dabei nicht. Die Nummern der alten Funde (BL, F, U, S, N, V, D, C) stammen aus `docs/backlog.md`; jeder Punkt ist im Code neu geprüft.

### Sperre, Einstiege von aussen und Seitenwechsel

#### FC-001 – Nach einem Neuaufbau öffnet die App ohne Fingerabdruck
- **Nachweis:** [Belegt] · **Prio vorläufig:** P1 · **Kategorie:** Verdrahtung
- **Wo:** App-Sperre, `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt`, `BudgetApp`
- **Zitat:** `var stoppedAt by androidx.compose.runtime.remember { androidx.compose.runtime.mutableLongStateOf(0L) }`
- **Heute:** «Gesperrt» wird beim Neuaufbau als «entsperrt» wiederhergestellt, der Zeitpunkt des Verlassens aber geht verloren (0). Die Prüfung verlangt einen Wert grösser als 0 und sperrt darum nie. Betroffen: Wechsel von Hell zu Dunkel im Hintergrund und eine App, die Android im Hintergrund beendet hat. Beispiel: App um 12.00 Uhr verlassen, Android beendet sie, um 18.00 Uhr öffnet sie über die letzten Apps ohne Fingerabdruck. Gegenprobe: Ein ganz neuer Start sperrt richtig, weil dort kein alter Zustand vorliegt.
- **Soll:** Nach Ablauf der Frist wird immer gesperrt, auch nach einem Neuaufbau (Zweck der App-Sperre, Pass 0, Punkt 0.4).
- **Bekannt:** BL-002 / F-03

#### FC-002 – Ein offenes Fenster liegt vor dem Sperrbildschirm und bleibt bedienbar
- **Nachweis:** [Belegt] · **Prio vorläufig:** P1 · **Kategorie:** Verdrahtung
- **Wo:** App-Sperre, alle Eingabefenster, `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt`, `BudgetApp`
- **Zitat:** `if (locked) ch.privat.budget.ui.screens.LockScreen(lockMessage) { unlock() }`
- **Heute:** Der Sperrbildschirm ist nur eine Fläche innerhalb der App. Eingabefenster, Rückfragen und das Menü der Uhrzeit sind eigene Android-Fenster und liegen darüber. Beispiel: «Kontostand abgleichen» offen lassen, App verlassen, nach Ablauf der Frist zurück: Das Fenster mit dem Kontostand ist sichtbar und lässt sich speichern, ohne Fingerabdruck. Gegenprobe: Nirgends werden Fenster beim Sperren geschlossen.
- **Soll:** Gesperrt ist nichts sichtbar und nichts bedienbar.
- **Bekannt:** BL-001 / F-01, F-04, F-05

#### FC-003 – Die Zurück-Geste wirkt hinter dem Sperrbildschirm
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Verdrahtung
- **Wo:** Sperrbildschirm, `app/src/main/java/ch/privat/budget/ui/screens/LockScreen.kt`, `LockScreen`
- **Zitat:** `if (message != null) {`
- **Heute:** Der Sperrbildschirm fängt «Zurück» nicht ab (kein `BackHandler` in dieser Datei). Die Geste geht an die verdeckte Seite: Sie schliesst eine Unterseite oder öffnet «Eingaben verwerfen?» vor der Sperre.
- **Soll:** Gesperrt führt «Zurück» aus der App und ändert dahinter nichts.
- **Bekannt:** BL-001 / F-06

#### FC-004 – Gesperrt ohne Knopf «Entsperren», wenn man die App während der Anfangsanimation verlässt
- **Nachweis:** [Wahrscheinlich] · **Prio vorläufig:** P1 · **Kategorie:** Verdrahtung
- **Wo:** Sperrbildschirm, `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt`, `LaunchedEffect(locked)`
- **Zitat:** `androidx.compose.runtime.LaunchedEffect(locked) {`
- **Heute:** Die Abfrage des Fingerabdrucks startet einmal, sobald gesperrt wird, nach der kurzen Animation. Liegt die App in diesem Moment im Hintergrund, bricht Android die Abfrage still ab. Es kommt keine Meldung, und der Knopf «Entsperren» erscheint nur mit einer Meldung. Beim Zurückkehren bleibt `locked` gleich, also startet nichts neu. Beispiel: App öffnen, sofort zu TWINT wechseln, zurück: nur das «S», kein Knopf. Ausweg ist nur, die App ganz zu schliessen. Auf dem Gerät nicht geprüft.
- **Soll:** Beim Zurückkehren fragt die App erneut, oder der Knopf ist immer da.
- **Bekannt:** nein

#### FC-005 – Doppeltipp auf Zurück oder ✕ springt zwei Seiten zurück oder leert die Anzeige
- **Nachweis:** [Wahrscheinlich] · **Prio vorläufig:** P2 · **Kategorie:** Verdrahtung
- **Wo:** Alle Unterseiten, `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt`, `NavHost`
- **Zitat:** `onClose = { navController.popBackStack() },`
- **Heute:** Alle 16 Rückwege rufen `popBackStack` ohne Schutz auf, `dropUnlessResumed` kommt nirgends vor. Während der Übergangs-Animation bleibt die alte Seite kurz antippbar. Ein zweiter Tipp entfernt noch eine Seite: Aus Übersicht → Einstellungen wird eine leere Fläche, weil auch die Übersicht verschwindet. Gegenprobe: Die Animation ist kurz (rund 0,25 Sekunden), auf dem Gerät nicht geprüft.
- **Soll:** Ein Rückweg schliesst genau eine Seite, die Startseite bleibt.
- **Bekannt:** teilweise U-01 / BL-009 (nur für Fixkosten beschrieben)

#### FC-006 – Eine Mitteilung antippen verwirft eine offene Eingabe
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Verdrahtung
- **Wo:** Mitteilung, `app/src/main/java/ch/privat/budget/notify/ReminderWorker.kt`, `ReminderWorker`
- **Zitat:** `Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),`
- **Heute:** Mit diesen Angaben und ohne besonderen Startmodus im Manifest schliesst Android die laufende App-Ansicht und baut sie neu auf. Beispiel: Ausgabe mit 84.50 halb erfasst, um 18.00 Uhr kommt eine Mitteilung, antippen: Die Übersicht erscheint, die Eingabe ist weg, ohne «Eingaben verwerfen?».
- **Soll:** Die Mitteilung holt die offene App nur nach vorn (Entscheid: Sie öffnet nur die App, ohne Ziel).
- **Bekannt:** nein

#### FC-007 – Jahresrückblick: «Grösste Ausgaben» öffnen den laufenden Lohnmonat statt das Jahr
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Verdrahtung
- **Wo:** Übersicht, Jahresrückblick, `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`, `YearReviewCard`
- **Zitat:** `YearReviewCard(r, onOpenCategory = { onOpenCategory(it, null) }`
- **Heute:** Die Karte zeigt Jahressummen, der Tipp übergibt aber keinen Zeitraum. Beispiel: «Ferien 4'200.00» im Rückblick 2026, antippen im Januar 2027: Die Kategorie zeigt den laufenden Lohnmonat mit 0.00. Gegenprobe: Die Seite `month` kann Jahr und Kategorie zusammen, der Weg fehlt nur hier.
- **Soll:** Antippbares zeigt die passenden Inhalte (`CLAUDE.md`, Design), hier die Buchungen der Kategorie im Jahr.
- **Bekannt:** nein

#### FC-008 – «Beheben», «Sichern» und der Hinweis zum Bitpanda-Schlüssel öffnen nur den Anfang der Einstellungen
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Verdrahtung
- **Wo:** Übersicht, `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt`, `OverviewScreen`
- **Zitat:** `onOpenSettings = { navController.navigate("settings") },`
- **Heute:** Alle drei Hinweise führen auf dieselbe Seite ganz oben. Den betroffenen Teil muss man selbst suchen.
- **Soll:** Der Weg führt direkt zur Sicherung oder zum Schlüssel (`CLAUDE.md`: Antippbares zeigt die passenden Inhalte).
- **Bekannt:** BL-031 / F-11, F-12, F-13

#### FC-009 – Verknüpfung «Suchen» ohne Buchungen: das erste Zurück bewirkt nichts
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Verdrahtung
- **Wo:** Buchungen, `app/src/main/java/ch/privat/budget/ui/screens/BookingsScreen.kt`, `BookingsScreen`
- **Zitat:** `LaunchedEffect(startSearch) { if (startSearch) { searchOpen = true; onSearchStarted() } }`
- **Heute:** Die Lupe ist ohne Buchungen ausgeblendet, die Verknüpfung schaltet die Suche trotzdem ein. Sichtbar ist nur die leere Seite. Das erste Zurück schliesst die unsichtbare Suche, erst das zweite führt weiter.
- **Soll:** Ohne Buchungen startet keine Suche, gleiche Bedingung wie bei der Lupe.
- **Bekannt:** nein

#### FC-010 – Nach dem Sichern ausserhalb der Einstellungen steht «Wiederhergestellt»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Semantik
- **Wo:** Ergebnis-Fenster der Sicherung, `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt`, `BackupResult`
- **Zitat:** `title = if (r is BudgetViewModel.BackupResult.Failed) tr("Hat nicht geklappt") else tr("Wiederhergestellt")`
- **Heute:** Verlässt man die Einstellungen, bevor das Sichern fertig ist, erscheint das Ergebnis im allgemeinen Fenster. Dieses kennt nur «fehlgeschlagen» und «wiederhergestellt». Eine erfolgreiche Sicherung heisst dort also «Wiederhergestellt».
- **Soll:** Der Titel nennt, was wirklich geschah, wie in den Einstellungen.
- **Bekannt:** teilweise BL-049 / C-28

### Ersteinrichtung

#### FC-011 – «Wiederherstellen» beendet die Einrichtung, bevor das Ergebnis feststeht
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Verdrahtung
- **Wo:** Ersteinrichtung, `app/src/main/java/ch/privat/budget/ui/screens/SetupScreen.kt`, `SetupScreen`
- **Zitat:** `if (uri != null) { vm.importFrom(uri); onDone() }`
- **Heute:** Nach der Dateiwahl gilt die Einrichtung sofort als erledigt. Wählt man die falsche Datei oder bricht beim Passwort ab, steht man in einer leeren App, und die Einrichtung kommt nicht wieder.
- **Soll:** Beendet wird erst nach erfolgreichem Einlesen.
- **Bekannt:** BL-049 / S-16

#### FC-012 – Einrichtung unterbrochen: die restlichen Schritte kommen nie wieder
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Verdrahtung
- **Wo:** Ersteinrichtung, `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt`, `setupActive`
- **Zitat:** `if (freshApp) setupActive = true else vm.finishSetup() // bestehende Installation: nie zeigen`
- **Heute:** Nach dem ersten gespeicherten Schritt gilt die App nicht mehr als frisch. Wird sie danach ganz beendet, hält der nächste Start sie für eine bestehende Installation und setzt die Einrichtung auf erledigt. Beispiel: Kontostand eingegeben, App weggewischt: Lohn und Bitcoin werden nie mehr gefragt.
- **Soll:** Bis «Fertig» oder «Überspringen» geht die Einrichtung weiter.
- **Bekannt:** nein

#### FC-013 – Die Zurück-Geste verlässt in der Einrichtung die App
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Verdrahtung
- **Wo:** Ersteinrichtung, `app/src/main/java/ch/privat/budget/ui/screens/SetupScreen.kt`, `SetupScreen`
- **Zitat:** `fun next() { error = null; if (step < STEPS - 1) step++ else onDone() }`
- **Heute:** Die Seite behandelt die Geste nicht (kein `BackHandler`). In Schritt 3 führt sie darum aus der App statt zu Schritt 2.
- **Soll:** Zurück führt zum vorigen Schritt, wie überall in der App.
- **Bekannt:** nein

#### FC-014 – In der Einrichtung lässt sich ein gespeicherter Wert nicht mehr leeren
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Ersteinrichtung, `app/src/main/java/ch/privat/budget/ui/screens/SetupScreen.kt`, `save`
- **Zitat:** `1 -> if (balance.isNotBlank()) {`
- **Heute:** Jeder Schritt speichert nur ausgefüllte Felder. Beispiel: Kontostand 5'000 eingegeben, weiter, zurück, Feld geleert, weiter: Der Startsaldo bleibt 5'000. Dasselbe beim Kauftag: Zurück auf keine Auswahl lässt die gespeicherte Erinnerung bestehen (`btcDay?.let`).
- **Soll:** Gespeichert ist, was am Schluss auf der Seite steht.
- **Bekannt:** nein

### Erfassen und Bearbeiten

#### FC-015 – «Heute nochmals» verwirft Änderungen und kopiert den alten Stand
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Daten
- **Wo:** Buchung bearbeiten, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `EditBookingScreen`
- **Zitat:** `FormAction(tr("Heute nochmals"), AppIcons.Copy) { vm.duplicateBooking(bookingId); onClose() }`
- **Heute:** Kopiert wird die gespeicherte Buchung, danach schliesst die Seite. Beispiel: Betrag von 20.00 auf 25.00 geändert, «Heute nochmals»: Die Kopie hat 20.00, die Änderung ist weg, ohne Rückfrage.
- **Soll:** Bei Änderungen zuerst fragen, wie beim ✕.
- **Bekannt:** BL-007 / F-02

#### FC-016 – Doppeltipp auf «Heute nochmals» erstellt zwei Kopien
- **Nachweis:** [Wahrscheinlich] · **Prio vorläufig:** P2 · **Kategorie:** Daten
- **Wo:** Buchung bearbeiten, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `duplicateBooking`
- **Zitat:** `fun duplicateBooking(`
- **Heute:** Anders als «Speichern» hat dieser Knopf keine Sperre (`saving`). Während die Seite ausblendet, wirkt ein zweiter Tipp nochmals. «Rückgängig» nimmt nur die letzte Kopie zurück. Auf dem Gerät nicht geprüft.
- **Soll:** Ein Vorgang, eine Buchung.
- **Bekannt:** BL-009 / U-08

#### FC-017 – «Überspringen» verwirft Eingetipptes ohne Rückfrage
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Daten
- **Wo:** Fälliges erfassen, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `EditBookingScreen`
- **Zitat:** `onClick = { if (!saving) { saving = true; vm.handleDue(skip, book = false, undoable = true); onClose() } }`
- **Heute:** Der Knopf prüft nicht, ob etwas eingetippt wurde. Beispiel: Lohn mit Zuschlägen eingetippt, daneben getroffen: Der Lohn gilt als übersprungen, der Betrag ist weg. «Rückgängig» holt nur den fälligen Posten zurück.
- **Soll:** Bei Änderungen zuerst fragen, wie beim ✕.
- **Bekannt:** BL-008 / F-07

#### FC-018 – Bitcoin-Kauf: der eingetippte Betrag springt nach einem Neuaufbau auf den letzten Kauf zurück
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Daten
- **Wo:** Bitcoin erfassen, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `EditBookingScreen`
- **Zitat:** `if (kind == EntryType.BTC) state.lastBtcAmount?.let { amountText = Money.format(it, withCurrency = false) }`
- **Heute:** Die Vorbelegung läuft bei jedem Aufbau der Seite und schaut nicht, ob schon etwas im Feld steht. Beispiel: letzter Kauf 100.00, neu 250.00 getippt, zur Bitpanda-App gewechselt, Android baut SpendSense neu auf: Im Feld steht wieder 100.00. Die Menge bleibt, gespeichert würde ein falscher Kaufpreis.
- **Soll:** Eingetipptes bleibt, Vorbelegung nur beim ersten Öffnen.
- **Bekannt:** nein

#### FC-019 – Fälliges erfassen: nach einem Neuaufbau bleibt der Posten offen
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Fälliges erfassen, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `EditBookingScreen`
- **Zitat:** `var fromDue by remember { mutableStateOf(if (isNew) vm.prefill else null) }`
- **Heute:** Die Verbindung zum fälligen Posten wird nicht gesichert, die übrigen Eingaben schon. Nach einem Neuaufbau fehlt «Überspringen», und das Speichern hakt den Posten nicht direkt ab. Gegenprobe: Lohn und Fixkosten erkennt die App meist an der Buchung selbst, darum nur P3.
- **Soll:** Die Verbindung überlebt den Neuaufbau wie die Eingaben.
- **Bekannt:** BL-057 / U-47

#### FC-020 – Eine bestehende Ausgabe lässt sich ohne Kategorie speichern
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Daten
- **Wo:** Buchung bearbeiten, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `categoryOk`
- **Zitat:** `val categoryOk = !isNew || kind != BookingKind.EXPENSE || categoryId != null`
- **Heute:** Die Pflicht gilt nur für neue Ausgaben. Ein zweiter Tipp auf die gewählte Kategorie wählt sie ab, ebenso der Wechsel Ausgabe → Einnahme → Ausgabe. Beispiel: Einkauf 60.00 unter Lebensmittel geöffnet, Kachel aus Versehen nochmals berührt, Datum geändert, gespeichert: Die 60.00 fehlen im Budget Lebensmittel, ohne Hinweis. Gegenprobe: Alte Buchungen ohne Kategorie müssen speicherbar bleiben; dafür genügt die Ausnahme, wenn sie schon vorher keine hatten.
- **Soll:** Hatte die Ausgabe eine Kategorie, bleibt sie Pflicht, wie beim Erfassen.
- **Bekannt:** nein (verwandt: U-25 / BL-055)

#### FC-021 – Von Fremdwährung zu Bitcoin: aus MXN 500 wird CHF 500
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Erfassen, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `foreign`
- **Zitat:** `val foreign = currency != ch.privat.budget.util.Fx.HOME && (kind == BookingKind.EXPENSE || kind == BookingKind.INCOME)`
- **Heute:** Beim Wechsel der Art auf Bitcoin gilt die Währung nicht mehr, die Zahl im Feld bleibt aber stehen. Beispiel: 500 mexikanische Pesos (rund CHF 23) getippt, dann auf Bitcoin gewechselt: Das Feld bedeutet jetzt CHF 500.
- **Soll:** Beim Wechsel wird umgerechnet oder das Feld geleert.
- **Bekannt:** BL-033 / N-09

#### FC-022 – Bitcoin-Verkauf mit früherem Datum prüft den heutigen Bestand
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Bitcoin-Verkauf, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `available`
- **Zitat:** `val available = state.btcSats + ownSaleSats`
- **Heute:** Beispiel: Am 1. März 0.010 BTC im Bestand, heute 0.050. Ein Verkauf von 0.030 mit Datum 1. März wird angenommen, obwohl damals nur 0.010 da waren.
- **Soll:** Es gilt der Bestand am gewählten Tag (Entscheid von Yannic, 30.12.2026).
- **Bekannt:** BL-034 / N-15, N-16

#### FC-023 – Ein Kauf lässt sich in einen Verkauf umwandeln, der nicht gedeckt ist
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Bitcoin bearbeiten, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `ownSaleSats`
- **Zitat:** `val ownSaleSats = remember(btcId, state.entries)`
- **Heute:** Beim Bearbeiten wird nur ein eigener Verkauf herausgerechnet, ein eigener Kauf nicht. Beispiel: einziger Kauf 0.010 BTC, auf «Verkauf» umgestellt: Die App hält 0.010 für verfügbar, obwohl genau dieser Kauf damit wegfällt. Gespeichert ist ein Verkauf ohne Bestand, das Lohnkonto erhält trotzdem den Erlös.
- **Soll:** Der bearbeitete Kauf zählt bei der Prüfung nicht mit.
- **Bekannt:** nein

#### FC-024 – Einen Kauf löschen oder verkleinern, dessen Bitcoin schon verkauft sind, geht ohne Hinweis
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Bitcoin, `app/src/main/java/ch/privat/budget/util/Btc.kt`, `position`
- **Zitat:** `val sold = minOf(m.sats, total)`
- **Heute:** `deleteBtc`, `saveBtc` und `saveBtcOpening` prüfen spätere Verkäufe nicht. Die Rechnung kappt den Verkauf dann still. Beispiel: Kauf 0.020 BTC, später Verkauf 0.015 für CHF 1'200, Kauf auf 0.010 geändert: Vom Verkauf zählen im Bestand nur 0.010, das Lohnkonto behält die ganzen CHF 1'200. Bestand und Gewinn stimmen nicht mehr mit den Buchungen überein.
- **Soll:** Hinweis oder Sperre, wenn spätere Verkäufe nicht mehr gedeckt sind (gleiche Regel wie beim Verkauf).
- **Bekannt:** nein

#### FC-025 – Aufteilen auf zwei Kategorien speichert in zwei getrennten Schritten
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Aufteilen, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `save`
- **Zitat:** `if (splitAmount != null) vm.saveBooking(null, kind, splitAmount`
- **Heute:** Die beiden Teile werden nacheinander und unabhängig gespeichert. Endet die App dazwischen, fehlt der eine Teil. Beispiel: 80.00 aufgeteilt in 50.00 und 30.00, gebucht sind nur 50.00. Sehr selten.
- **Soll:** Beide Teile oder keiner.
- **Bekannt:** BL-059 / U-49

#### FC-026 – Buchung: «Kosten teilen» und %/CHF löschen den eingegebenen Anteil
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Erfassen, Kosten teilen, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `shareText`
- **Zitat:** `shareText = if (chf) ownShare?.let { Money.format(it, withCurrency = false) } ?: "" else "50"; shareChf = chf`
- **Heute:** Beispiel: Anteil 30 % eingegeben, auf CHF und zurück auf % gewechselt: Es steht 50 statt 30.
- **Soll:** Der Anteil bleibt beim Umschalten gleich.
- **Bekannt:** BL-055 / U-22, U-23

#### FC-027 – Fixkost: «Kosten teilen» aus und ein setzt den Anteil auf 50 %
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Fixkost bearbeiten, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `shareText`
- **Zitat:** `shareText = if (on) "50" else ""`
- **Heute:** Beispiel: Anteil 40 %, Schalter versehentlich aus und wieder ein: Es steht 50. Wer es nicht bemerkt, speichert einen falschen Anteil.
- **Soll:** Der vorige Anteil kommt wieder.
- **Bekannt:** BL-055 / U-24

#### FC-028 – Sparziel pro Monat: Umschalten zwischen % und CHF leert das Feld
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Mein Plan, `app/src/main/java/ch/privat/budget/ui/screens/PlanScreen.kt`, `SavingsTargetDialog`
- **Zitat:** `if (it != percent) { percent = it; text = "" }`
- **Heute:** Beispiel: 20 % eingegeben, kurz auf CHF und zurück: Das Feld ist leer.
- **Soll:** Der Wert bleibt oder wird umgerechnet.
- **Bekannt:** BL-055 / U-21

#### FC-029 – Nach dem Speichern fehlt eine Bestätigung, bei «Und nächste» leeren sich nur die Felder
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Semantik
- **Wo:** Erfassen, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `EditBookingScreen`
- **Zitat:** `FormDismiss(onClick = { save(true) }, modifier = Modifier.weight(1f)) { Text(tr("Und nächste")`
- **Heute:** Beim Erfassen mehrerer Belege ist nicht zu erkennen, ob der letzte gespeichert wurde. Man erfasst ihn womöglich doppelt.
- **Soll:** Kurze Rückmeldung, dass die Buchung gespeichert ist.
- **Bekannt:** BL-030 / F-08, F-09, F-14

#### FC-030 – Fixkost erfassen: Android baut neu auf, alles Eingetippte ist weg
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Daten
- **Wo:** Fixkost erfassen und ändern, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `FixedCostScreen`
- **Zitat:** `var shop by remember { mutableStateOf(`
- **Heute:** Alle Felder dieser ganzen Seite werden nur im Speicher gehalten, beim Erfassen einer Buchung dagegen gesichert. Beispiel: Versicherung mit Betrag, Rhythmus und Termin eingetippt, beim Nachsehen in der Bank-App wechselt das Handy auf Dunkel: Die Seite ist leer. Beim Bearbeiten steht wieder der alte Stand. Lädt der Plan nach einem Neustart erst später, können die Felder auch beim Bearbeiten leer bleiben.
- **Soll:** Eingaben überleben den Neuaufbau wie beim Erfassen einer Buchung.
- **Bekannt:** BL-011 / U-05

#### FC-031 – Eingabefenster verlieren beim Neuaufbau ihre Eingaben
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Alle Eingabefenster, z. B. Kontostand abgleichen, `app/src/main/java/ch/privat/budget/ui/screens/BalanceDialog.kt`, `BalanceAdjustDialog`
- **Zitat:** `var text by remember { mutableStateOf("") }`
- **Heute:** Beim Wechsel von Hell zu Dunkel oder nach einem Neustart durch Android schliesst sich das Fenster oder ist leer. Es sind meist nur ein bis zwei Felder.
- **Soll:** Eingaben bleiben erhalten.
- **Bekannt:** BL-057 / U-27 bis U-46

#### FC-032 – Eingabefenster: Hinunterwischen verwirft ohne Rückfrage
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Alle Eingabefenster, `app/src/main/java/ch/privat/budget/ui/components/InputSheet.kt`, `InputSheet`
- **Zitat:** `onDismissRequest = onDismissRequest,`
- **Heute:** Eine Wischbewegung beim Scrollen im Fenster schliesst es, die Eingaben sind weg. Ganze Seiten fragen in diesem Fall nach.
- **Soll:** Bei grösseren Fenstern mit Änderungen nachfragen oder die Eingabe behalten.
- **Bekannt:** BL-058 / U-48

#### FC-033 – Doppeltipp auf «Speichern» legt eine neue Fixkost zweimal an
- **Nachweis:** [Wahrscheinlich] · **Prio vorläufig:** P1 · **Kategorie:** Daten
- **Wo:** Fixkost erfassen, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `FixedCostScreen`
- **Zitat:** `onSave(current?.id, name, amount, interval, categoryId, nextDue, endMonth, standingOrder`
- **Heute:** Der Knopf hat keine Sperre wie beim Erfassen einer Buchung. Während die Seite ausblendet, legt ein zweiter Tipp nochmals an. Beispiel: Krankenkasse 380.00 steht zweimal im Plan, «Frei bis zum Lohn» ist 380.00 zu tief, und beide werden fällig. Auf dem Gerät nicht geprüft.
- **Soll:** Ein Vorgang, eine Fixkost (Schutz wie in der Buchungsmaske).
- **Bekannt:** BL-009 / U-01

#### FC-034 – «Fixkost beenden» verwirft ungespeicherte Änderungen still
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Daten
- **Wo:** Fixkost bearbeiten, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `onEnd`
- **Zitat:** `onPick = { if (ending && current != null) { onEnd(current, it); onBack() } else endMonth = it }`
- **Heute:** Gespeichert wird nur das Ende, auf Basis des alten Stands. Beispiel: Betrag von 49.00 auf 59.00 geändert, dann beendet per März: Bis März wird weiter mit 49.00 gerechnet, ohne Hinweis.
- **Soll:** Änderungen mitspeichern oder zuerst fragen.
- **Bekannt:** nein (BL-054 nennt nur Kategorie und Sparziel)

#### FC-035 – «Kategorie ausblenden» verwirft Änderungen im selben Fenster
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Kategorie bearbeiten, `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt`, `CategoryDialog`
- **Zitat:** `{ onToggleHidden(); onDismiss() }`
- **Heute:** Beispiel: Name geändert, dann ausgeblendet: Der neue Name ist weg.
- **Soll:** Änderungen mitspeichern oder zuerst fragen.
- **Bekannt:** BL-054 / U-19

#### FC-036 – «Ziel abschliessen» verwirft Änderungen im selben Fenster
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Sparziel bearbeiten, `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt`, `GoalDialog`
- **Zitat:** `onClose(current.id, current.closedAt == null); onDismiss()`
- **Heute:** Beispiel: Zielbetrag von 2'000 auf 1'800 angepasst, dann abgeschlossen: Gespeichert bleibt 2'000.
- **Soll:** Änderungen mitspeichern oder zuerst fragen.
- **Bekannt:** BL-054 / U-20

### Rückgängig und Wiederherstellen

#### FC-037 – Startsaldo des Lohnkontos wird ohne «Rückgängig» überschrieben
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Daten
- **Wo:** Kontostand abgleichen, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `setOpeningBalance`
- **Zitat:** `viewModelScope.launch { db.accounts().setOpeningBalance(acc.id, rappen) }`
- **Heute:** Beispiel: Beim Abgleichen 1'250 statt 12'500 getippt, «Startsaldo anpassen»: Kontostand und Vermögen aller Tage sind verschoben, der alte Wert ist nirgends mehr sichtbar.
- **Soll:** Meldung mit «Rückgängig», wie beim Buchen des Unterschieds.
- **Bekannt:** BL-010 / U-13

#### FC-038 – Startsaldo des Sparkontos wird ohne «Rückgängig» überschrieben
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Daten
- **Wo:** Sparkonto abgleichen, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `setSavingsBalance`
- **Zitat:** `db.accounts().setOpeningBalance(acc.id, acc.openingBalance + (balanceToday - st.savingsBalance))`
- **Heute:** Gleicher Fall wie beim Lohnkonto: Ein Tippfehler verschiebt auch das Geld, das den Sparzielen zugeteilt ist, ohne Weg zurück.
- **Soll:** Meldung mit «Rückgängig».
- **Bekannt:** BL-010 / U-04

#### FC-039 – Bitcoin-Startbestand «Entfernen» ohne «Rückgängig»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Daten
- **Wo:** Bitcoin-Startbestand, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `saveBtcOpening`
- **Zitat:** `sats <= 0 -> old?.let { db.btc().delete(it.id) }`
- **Heute:** Der Bestand und sein Kaufpreis werden sofort gelöscht, ohne Meldung. Beim Löschen eines Kaufs gibt es «Rückgängig».
- **Soll:** Löschen immer mit «Rückgängig» (`CLAUDE.md`, Rechenregeln).
- **Bekannt:** BL-053 / U-14

#### FC-040 – Einzahlen und Abheben ohne Sparkonto: keine Meldung, kein «Rückgängig»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Sparziel, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `addToGoal`
- **Zitat:** `val after = (old.saved + delta).coerceAtLeast(0)`
- **Heute:** Mit Sparkonto erscheint «Rückgängig», ohne Sparkonto geschieht die Änderung still.
- **Soll:** Gleiche Meldung in beiden Fällen.
- **Bekannt:** BL-053 / U-17

#### FC-041 – Sparkonto einrichten lässt sich nicht rückgängig machen
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Sparkonto einrichten, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `Sparkonto eingerichtet`
- **Zitat:** `_snack.value = Snack(tr("Sparkonto eingerichtet"))`
- **Heute:** Die Meldung hat kein «Rückgängig», und einen Weg, das Konto wieder zu entfernen, gibt es nicht. Beispiel: Aus Neugier eingerichtet mit Stand 0: Zurücklegen läuft ab dann über Überträge, zurück geht es nur über eine alte Sicherung.
- **Soll:** «Rückgängig» direkt nach dem Einrichten.
- **Bekannt:** nein

### Fälliges, Fixkosten und Zeit

#### FC-042 – Doppeltipp auf «Zurücklegen» legt zweimal zurück
- **Nachweis:** [Wahrscheinlich] · **Prio vorläufig:** P2 · **Kategorie:** Daten
- **Wo:** Übersicht, Fällig, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `handleDue`
- **Zitat:** `DueKind.GOAL -> {`
- **Heute:** Bei Fixkosten prüft die App, ob der Termin schon abgehakt ist, bei Sparzielen nicht. Beispiel: 200.00 zurücklegen, zwei schnelle Tipps: zwei Überträge zu 200.00, «Rückgängig» entfernt nur den letzten. Auf dem Gerät nicht geprüft.
- **Soll:** Schon Erledigtes kein zweites Mal ausführen, wie bei Fixkosten.
- **Bekannt:** BL-009 / U-02

#### FC-043 – Lohntag am 1. oder 2. und Wochenende: «Fällig» wird im falschen Monat abgehakt
- **Nachweis:** [Belegt] · **Prio vorläufig:** P1 · **Kategorie:** Zahlen
- **Wo:** Übersicht, Fällig, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `handleDue`
- **Zitat:** `DueKind.SALARY -> db.settings().put(Setting(SettingKeys.SALARY_DONE, YearMonth.from(item.date).toString()))`
- **Heute:** Gemerkt wird der Monat des Zahltags statt der Lohnmonat. Beispiel: Lohntag 1., der 1. November 2026 ist ein Sonntag, bezahlt wird am Freitag, 30. Oktober. «Überspringen» merkt Oktober, der Novemberlohn bleibt fällig, beliebig oft. Beim 13. Monatslohn im Januar trifft es das Jahr. Gegenprobe: Mit einem Lohntag ab dem 3. tritt der Fall nicht auf.
- **Soll:** Gemerkt wird der Monat, zu dem der Lohn gehört.
- **Bekannt:** BL-005 / N-03, N-04, N-06, N-07

#### FC-044 – Zahlung einer Fixkost gelöscht: sie wird nicht wieder fällig
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Daten
- **Wo:** Buchung löschen, Lohnmonat, «Frei bis zum Lohn», `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `deleteBooking`
- **Zitat:** `db.bookings().delete(id)`
- **Heute:** Beim Buchen rückt der Termin um einen Rhythmus vor. Beim Löschen der Buchung bleibt er dort. Beispiel: Miete 1'500.00 versehentlich gebucht, am nächsten Tag gelöscht: Der Termin steht auf dem nächsten Monat, unter «Fällig» kommt nichts, und die Miete dieses Monats fehlt bei den offenen Fixkosten. «Frei bis zum Lohn» ist um 1'500.00 zu hoch. Gegenprobe: «Rückgängig» direkt nach dem Buchen setzt den Termin richtig zurück, das spätere Löschen nicht.
- **Soll:** Nach dem Löschen ist die Zahlung wieder offen, oder die App weist darauf hin (J9: alle Summen stimmen wieder).
- **Bekannt:** nein

#### FC-045 – Lohnbuchung gelöscht: der Lohn wird nicht wieder fällig
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Daten
- **Wo:** Buchung löschen, Übersicht, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `deleteBooking`
- **Zitat:** `_snack.value = Snack(tr("Buchung gelöscht"), undo = {`
- **Heute:** Der Vermerk «Lohn dieses Monats erledigt» bleibt nach dem Löschen stehen. Beispiel: Lohn beim falschen Datum gebucht, gelöscht, um ihn neu zu erfassen: Er fehlt unter «Fällig», und nichts erinnert mehr daran. Der Lohnmonat beginnt wieder am üblichen Lohntag. Dasselbe gilt beim 13. Monatslohn.
- **Soll:** Ohne Lohnbuchung ist der Lohn wieder fällig.
- **Bekannt:** nein

#### FC-046 – Bitcoin-Kauf gelöscht: der Kauftag wird nicht wieder fällig
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Bitcoin löschen, Übersicht, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `deleteBtc`
- **Zitat:** `Snack(if (old.isSale) tr("Verkauf gelöscht") else tr("Kauf gelöscht"), undo = { db.btc().insert(old) })`
- **Heute:** Der Kauftag bleibt als erledigt vermerkt. Beispiel: Freitagskauf falsch erfasst und gelöscht: Die Erinnerung für diesen Freitag kommt nicht wieder.
- **Soll:** Ohne Kauf ist der Kauftag wieder fällig.
- **Bekannt:** nein

#### FC-047 – Lohnmonat: «Buchen» neben dem Dezember bucht die offene Zahlung vom November
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Verdrahtung
- **Wo:** Lohnmonat, Fixkosten, `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt`, `dueItem`
- **Zitat:** `dueFixed.firstOrNull { d -> d.fixedCostId == it.cost.id }`
- **Heute:** Die Zeile sucht den fälligen Posten nur nach der Fixkost, nicht nach dem Monat. Sind zwei Zahlungen offen, liefert «Fällig» die ältere. Beispiel: Internet vom 25. November nie gebucht. In der Zeile «Fällig am 25. Dez.» «Buchen» antippen: Gebucht wird der 25. November, die Zeile vom Dezember bleibt offen und wirkt wie nicht ausgeführt.
- **Soll:** Der Knopf bucht die Zahlung, neben der er steht.
- **Bekannt:** nein

#### FC-048 – Keine Mitteilung am Fälligkeitstag, wenn ein älterer Posten noch offen ist
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Verdrahtung
- **Wo:** Mitteilungen, `app/src/main/java/ch/privat/budget/notify/Reminders.kt`, `forToday`
- **Zitat:** `val todays = open.filter { it.date == today }`
- **Heute:** «Fällig» führt pro Lohn, Kauftag und Fixkost nur den ältesten offenen Posten mit dem Zusatz «und weitere». Gemeldet wird nur, was das Datum von heute trägt. Beispiel: Bitcoin-Kauf vom letzten Freitag weder erfasst noch übersprungen: Diesen Freitag kommt keine Mitteilung, bis der alte erledigt ist. Gegenprobe: Verpasstes wird bewusst nicht gemeldet, hier geht es aber um den heutigen Termin.
- **Soll:** Ist heute etwas fällig, kommt die Mitteilung, unabhängig von älteren Posten.
- **Bekannt:** nein

#### FC-049 – Der Schalter «Mitteilungen» zeigt «ein», obwohl Android sie gesperrt hat
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Sync
- **Wo:** Einstellungen, Mitteilungen, `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt`, `ReminderCard`
- **Zitat:** `if (denied && !prefs.enabled) {`
- **Heute:** Der Hinweis mit dem Weg in die Android-Einstellungen erscheint nur, wenn die Erlaubnis beim Einschalten verweigert wird. Wer sie später in Android entzieht, sieht weiter «ein», der tägliche Lauf bricht still ab (`areNotificationsEnabled`).
- **Soll:** Eingeschaltet, aber gesperrt: Hinweis mit «Einstellungen öffnen».
- **Bekannt:** nein

#### FC-050 – App über Mitternacht offen: Vermögen und Kontostand rechnen mit gestern
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Sync
- **Wo:** Übersicht und alle Bereiche, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `state`
- **Zitat:** `val todayEpoch = LocalDate.now().toEpochDay()`
- **Heute:** Der heutige Tag wird nur beim Berechnen gelesen und beim Zurückkehren in die App aufgefrischt. Bleibt sie sichtbar offen, stimmt er nicht mehr. Beispiel: Vorerfasste Ausgabe von 90.00 für morgen: Um 00.05 Uhr fehlt sie im Kontostand, bis etwas gebucht oder die App gewechselt wird.
- **Soll:** Beim Tageswechsel rechnen alle Seiten mit dem neuen Tag.
- **Bekannt:** BL-043 / S-03, S-04, S-05

#### FC-051 – Beim Start blitzt «Lohntag in Mein Plan eintragen» auf
- **Nachweis:** [Wahrscheinlich] · **Prio vorläufig:** P3 · **Kategorie:** Sync
- **Wo:** Übersicht, Kopf, `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`, `HeaderWarning`
- **Zitat:** `if (state.loaded) HeaderWarning(tr("Lohntag in Mein Plan eintragen"), onOpenPlan)`
- **Heute:** «Frei bis zum Lohn» wird etwas später fertig als die übrigen Daten. Dazwischen kann der Hinweis kurz erscheinen, obwohl der Lohntag eingetragen ist. Wie lange, ist nur auf dem Gerät messbar.
- **Soll:** Der Hinweis erscheint nur, wenn der Lohntag wirklich fehlt.
- **Bekannt:** BL-044 / S-06

### Netzwerk und Sicherung

#### FC-052 – Gesperrter Bitpanda-Schlüssel (Antwort 403) gibt keinen Hinweis
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Sync
- **Wo:** Bitcoin-Kurs, `app/src/main/java/ch/privat/budget/data/PriceService.kt`, `PriceService`
- **Zitat:** `if (e.code == 401) prefs.edit().putBoolean("bpRejected", true).apply()`
- **Heute:** Beim Eintragen behandelt die App 401 und 403 gleich, beim täglichen Abruf nur 401. Bei 403 holt sie den Kurs still von CoinGecko, und man erfährt nie, dass der Schlüssel nicht mehr gilt.
- **Soll:** Beide Antworten zeigen denselben Hinweis.
- **Bekannt:** BL-051 / S-18

#### FC-053 – «Abbrechen» während «Wird geprüft …» speichert den Schlüssel trotzdem
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Verdrahtung
- **Wo:** Bitpanda-Schlüssel, `app/src/main/java/ch/privat/budget/ui/screens/BitpandaKeyDialog.kt`, `BitpandaKeyDialog`
- **Zitat:** `scope.launch { result = onCheck(key); checking = false }`
- **Heute:** Die Prüfung speichert den Schlüssel bei Erfolg selbst und wird beim Abbrechen nicht sicher angehalten. Die Einstellungen zeigen ihn erst beim nächsten Öffnen.
- **Soll:** Abbrechen speichert nichts.
- **Bekannt:** BL-051 / S-19

#### FC-054 – Starker Kurssprung mit nur einer Quelle zeigt «offline»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Sync
- **Wo:** Bitcoin-Kurs, `app/src/main/java/ch/privat/budget/util/PriceCheck.kt`, `PriceCheck`
- **Zitat:** `return null // nicht bestätigt: lieber den letzten Kurs behalten`
- **Heute:** Weicht der neue Kurs um mehr als 30 % ab und antwortet keine zweite Quelle, bleibt der alte Kurs. Das ist sinnvoll, die Anzeige sagt aber «offline», obwohl die Verbindung steht. Beispiel: letzter Kurs vor 3 Monaten 100'000, heute 65'000.
- **Soll:** Der Grund wird richtig genannt.
- **Bekannt:** BL-036 / N-13

#### FC-055 – Fremdwährung ohne Netz: kein Unterschied zwischen Laden und Fehler, kein zweiter Versuch
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Sync
- **Wo:** Erfassen in Fremdwährung, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `refreshFx`
- **Zitat:** `LaunchedEffect(foreign) { if (foreign) vm.refreshFx() }`
- **Heute:** Der Kurs wird genau einmal abgefragt, wenn man die Währung wählt. Kommt das Netz danach zurück, geschieht nichts, bis man die Währung wechselt. Der Betrag in CHF lässt sich von Hand eingeben, darum P3.
- **Soll:** Laden und Fehler unterscheiden, mit einem Weg zum erneuten Versuch.
- **Bekannt:** BL-046 / S-09, S-10, S-11

#### FC-056 – Jeder Fehler der automatischen Sicherung heisst «Ordner nicht mehr erreichbar»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Semantik
- **Wo:** Automatische Sicherung, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `autoBackupIfDue`
- **Zitat:** `tr("Der Ordner ist nicht mehr erreichbar. Bitte wähle ihn neu.")`
- **Heute:** Auch bei vollem Speicher lautet der Rat, den Ordner neu zu wählen. Das hilft dann nicht. Gegenprobe: Nur ein verlorener Passwortschlüssel hat eine eigene Meldung.
- **Soll:** Die Meldung nennt den wirklichen Grund.
- **Bekannt:** BL-050 / S-17

#### FC-057 – Eine Ordner-Freigabe, die nicht dauerhaft gilt, wird verschluckt
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Automatische Sicherung, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `takePersistableUriPermission`
- **Zitat:** `runCatching { resolver.takePersistableUriPermission(tree, flags) }`
- **Heute:** Verweigert der Anbieter des Ordners die dauerhafte Freigabe, läuft die erste Sicherung noch, nach einem Neustart keine mehr. Der Grund wird beim Wählen nicht gemeldet.
- **Soll:** Direkt beim Wählen sagen, dass sich dieser Ordner nicht eignet.
- **Bekannt:** BL-050 / D-14

#### FC-058 – Passwort ändern schlägt fehl: bis zum Neustart wird ohne Schutz gesichert
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Daten
- **Wo:** Sicherung mit Passwort, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `setBackupPassword`
- **Zitat:** `_passwordOn.value = stored`
- **Heute:** Misslingt das Ändern, steht der Schutz auf «aus», obwohl das alte Passwort noch gespeichert ist. Sicherungen entstehen bis zum Neustart unverschlüsselt. Danach gilt wieder das alte Passwort. Selten, aber die Datei enthält alle Finanzdaten.
- **Soll:** Bei einem Fehler bleibt der bisherige Schutz bestehen.
- **Bekannt:** BL-064 / D-13

#### FC-059 – Sicherungs-Passwort leer: «Wiederherstellen» tut nichts
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Verdrahtung
- **Wo:** Passwort eingeben, `app/src/main/java/ch/privat/budget/ui/screens/BackupPassword.kt`, `ImportPasswordDialog`
- **Zitat:** `FormConfirm(onClick = { if (pw.isNotEmpty()) onSubmit(pw) })`
- **Heute:** Der Knopf sieht aktiv aus, reagiert aber ohne Eingabe nicht und sagt nicht, warum.
- **Soll:** Knopf inaktiv oder Hinweis am Feld.
- **Bekannt:** BL-048 / S-14

#### FC-060 – «Jetzt sichern»: zwei Tipps starten zwei Läufe, eine Bestätigung fehlt
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Verdrahtung
- **Wo:** Einstellungen, Sicherung, `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt`, `autoBackupIfDue`
- **Zitat:** `FormAction(tr("Jetzt sichern"), AppIcons.Download) { vm.autoBackupIfDue(force = true) }`
- **Heute:** Der Knopf ist während des Laufs nicht gesperrt, und nach Erfolg ändert sich nur die Zeitangabe. Wer nichts bemerkt, tippt nochmals und startet eine zweite Sicherung.
- **Soll:** Während des Laufs gesperrt, danach kurz bestätigt.
- **Bekannt:** BL-009 / U-10

### Filter

#### FC-061 – Ungültiger Betrag im Filter wird still übergangen
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Listen
- **Wo:** Filter der Buchungen, `app/src/main/java/ch/privat/budget/ui/screens/BookingFilter.kt`, `draft`
- **Zitat:** `val draft = f.copy(minAmount = Money.parse(minText)?.takeIf { it >= 0 }`
- **Heute:** Beispiel: «50..» als kleinster Betrag: Der Filter gilt ohne Untergrenze, im Feld steht weiter «50..».
- **Soll:** Fehler am Feld zeigen, wie in den übrigen Masken.
- **Bekannt:** BL-047 / S-12

#### FC-062 – Filter mit «ab» grösser als «bis» zeigt 0 Treffer ohne Grund
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Listen
- **Wo:** Filter der Buchungen, `app/src/main/java/ch/privat/budget/ui/screens/BookingFilter.kt`, `maxText`
- **Zitat:** `maxAmount = Money.parse(maxText)?.takeIf { it >= 0 })`
- **Heute:** Beispiel: ab 100, bis 20: keine Treffer, kein Hinweis auf die vertauschten Beträge.
- **Soll:** Hinweis am Feld oder Beträge tauschen.
- **Bekannt:** BL-047 / S-13

### «Beträge verbergen» wirkt nicht überall

#### FC-063 – Kontostand abgleichen zeigt den Kontostand trotz «Beträge verbergen»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P1 · **Kategorie:** Sync
- **Wo:** Übersicht, Einstellungen, `app/src/main/java/ch/privat/budget/ui/screens/BalanceDialog.kt`, `BalanceAdjustDialog`
- **Zitat:** `else tr("SpendSense zeigt {0}. ", Money.format(balance))`
- **Heute:** Bei verdeckten Beträgen steht hier «SpendSense zeigt CHF 5'000.00», samt Bitpanda-Rest und Unterschied. Der Text nutzt `Money.format` statt `money()`.
- **Soll:** Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026).
- **Bekannt:** BL-003 / V-01, V-02; BL-029 / V-14

#### FC-064 – Sparkonto abgleichen zeigt den Stand im Text trotz «Beträge verbergen»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P1 · **Kategorie:** Sync
- **Wo:** Sparkonto abgleichen, `app/src/main/java/ch/privat/budget/ui/screens/SavingsAccountScreen.kt`, `SavingsBalanceSheet`
- **Zitat:** `Text(tr("Laut SpendSense: {0}", Money.format(current))`
- **Heute:** Die Zeile «Laut SpendSense: CHF 8'000.00» bleibt lesbar.
- **Soll:** Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026).
- **Bekannt:** BL-003 / V-03

#### FC-065 – Sparkonto abgleichen: das Feld ist mit dem Stand vorausgefüllt
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Sync
- **Wo:** Sparkonto abgleichen, `app/src/main/java/ch/privat/budget/ui/screens/SavingsAccountScreen.kt`, `SavingsBalanceSheet`
- **Zitat:** `var text by remember { mutableStateOf(Money.format(current, withCurrency = false)) }`
- **Heute:** Das Feld zeigt den ganzen Kontostand, auch wenn Beträge verborgen sind. Beim Lohnkonto startet dasselbe Feld leer.
- **Soll:** Verdeckt oder leer. Es ist die einzige Ausnahme bei vorausgefüllten Feldern (Entscheid vom 30.12.2026).
- **Bekannt:** BL-003 / V-04

#### FC-066 – Fenster «Monatslohn» zeigt früheren Lohn und Durchschnitt trotz «Beträge verbergen»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P1 · **Kategorie:** Sync
- **Wo:** Mein Plan, Monatslohn, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `SalaryDialog`
- **Zitat:** `tr("Schnitt deiner letzten 3 Lohnmonate: {0}. Gut, wenn dein Lohn schwankt.", Money.format(it))`
- **Heute:** Lesbar bleiben der Durchschnitt, der bisherige Lohn und der bisherige 13. Monatslohn, zum Beispiel «6'000.00».
- **Soll:** Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026).
- **Bekannt:** BL-003 / V-05, V-06, V-07

#### FC-067 – Fenster «Bonus» zeigt den Durchschnitt trotz «Beträge verbergen»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Sync
- **Wo:** Mein Plan, Bonus, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `BonusDialog`
- **Zitat:** `Text(tr("Leer: Schnitt deiner gebuchten Boni, {0} pro Jahr", Money.format(it))`
- **Heute:** Der Bonus pro Jahr steht offen im Hinweistext.
- **Soll:** Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026).
- **Bekannt:** BL-003 / V-08

#### FC-068 – Bitcoin-Verkauf zeigt den Bestand trotz «Beträge verbergen»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Sync
- **Wo:** Bitcoin-Verkauf, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `EditBookingScreen`
- **Zitat:** `sale -> tr("Wie in deiner App angezeigt. Du hast {0}.", Btc.format(available))`
- **Heute:** Die ganze Menge steht unter dem Feld, auch in der Warnung «Du hast nur …».
- **Soll:** Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026).
- **Bekannt:** BL-003 / V-09, V-10

#### FC-069 – Sparziel bezahlen zeigt den gesparten Betrag trotz «Beträge verbergen»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Sync
- **Wo:** Erfassen, Bezahlen aus Sparziel, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `ShareLine`
- **Zitat:** `Text(Money.format(amount), style = MaterialTheme.typography.bodyMedium, softWrap = false)`
- **Heute:** Die Zeilen mit dem Anteil aus dem Ziel und dem eigenen Anteil sind lesbar.
- **Soll:** Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026).
- **Bekannt:** BL-003 / V-11; BL-029 / V-22

#### FC-070 – Sparziel: «Höchstens» und Monatsbetrag bleiben trotz «Beträge verbergen» lesbar
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Sync
- **Wo:** Sparziel, Einzahlen und Abheben, `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt`, `GoalMoveDialog`
- **Zitat:** `if (!isIn) Text(tr("Höchstens {0}", Money.format(g.saved)))`
- **Heute:** Beim Abheben steht der ganze gesparte Betrag da, beim Einzahlen der Monatsbetrag.
- **Soll:** Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026).
- **Bekannt:** BL-003 / V-12; BL-029 / V-27

#### FC-071 – Bitcoin-Startbestand zeigt den heutigen Wert trotz «Beträge verbergen»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Sync
- **Wo:** Bitcoin-Startbestand, `app/src/main/java/ch/privat/budget/ui/screens/BtcOpeningDialog.kt`, `BtcOpeningDialog`
- **Zitat:** `tr("Leer lassen: Es zählt der heutige Wert ({0})", Money.format(fallback))`
- **Heute:** Der Wert des Bestands in CHF steht offen im Hinweistext.
- **Soll:** Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026).
- **Bekannt:** BL-003 / V-13

#### FC-072 – Fixkost: der bisherige Betrag bleibt trotz «Beträge verbergen» lesbar
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Sync
- **Wo:** Fixkost bearbeiten, «Gilt ab», `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `ValidFrom`
- **Zitat:** `before = { m -> Money.format(current.at(m.minusMonths(1)).amount, withCurrency = false) }`
- **Heute:** Der Text zum neuen Betrag nennt den alten offen.
- **Soll:** Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026).
- **Bekannt:** BL-029 / V-16

#### FC-073 – Sparprojektion zeigt die Bitcoin-Menge trotz «Beträge verbergen»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Sync
- **Wo:** Sparprojektion, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `ProjectionScreen`
- **Zitat:** `"≈ " + ch.privat.budget.util.Btc.formatShort(it) + " BTC"`
- **Heute:** Der Betrag in CHF ist verdeckt, die Menge daneben nicht. Mit dem Kurs lässt sich der Wert ausrechnen.
- **Soll:** Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026).
- **Bekannt:** BL-029 / V-17

#### FC-074 – Sparprojektion zeigt die einmalige Ausgabe trotz «Beträge verbergen»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Sync
- **Wo:** Sparprojektion, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `ProjectionScreen`
- **Zitat:** `plan.scenarioOneOff?.let { "-" + Money.formatWhole(it, withCurrency = false) }`
- **Heute:** Die Zeile der Annahme zeigt den Betrag offen, zum Beispiel «-10'000».
- **Soll:** Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026).
- **Bekannt:** BL-029 / V-18

#### FC-075 – Favoriten beim Erfassen zeigen Beträge trotz «Beträge verbergen»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Sync
- **Wo:** Erfassen, Favoriten, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `EditBookingScreen`
- **Zitat:** `Text(label + " " + Money.format(f.amount, withCurrency = false)`
- **Heute:** Auf den Chips steht zum Beispiel «Kaffee 4.50». Sie füllen kein Feld, sondern sind fertiger Text.
- **Soll:** Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026).
- **Bekannt:** BL-029 / V-20

#### FC-076 – «Es fehlen …» bleibt trotz «Beträge verbergen» lesbar
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Sync
- **Wo:** Erfassen, Rückzahlung, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `EditBookingScreen`
- **Zitat:** `Text(tr("Es fehlen {0}", Money.format(restOpen))`
- **Heute:** Der offene Rest der Rückzahlung steht offen da.
- **Soll:** Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026).
- **Bekannt:** BL-029 / V-21

#### FC-077 – Aufteilen: Rest und Summe bleiben trotz «Beträge verbergen» lesbar
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Sync
- **Wo:** Erfassen, Aufteilen, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `EditBookingScreen`
- **Zitat:** `tr("Zusammen {0}", Money.format(amount, withCurrency = false))`
- **Heute:** Beim Bearbeiten einer gespeicherten Buchung stehen beide Beträge offen da.
- **Soll:** Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026).
- **Bekannt:** BL-029 / V-23, V-24

#### FC-078 – Kategorie: das bisherige Budget bleibt trotz «Beträge verbergen» lesbar
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Sync
- **Wo:** Kategorie bearbeiten, «Gilt ab», `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt`, `CategoryDialog`
- **Zitat:** `old.monthlyBudget?.let { Money.format(it, withCurrency = false)`
- **Heute:** Der Text zum neuen Budget nennt das alte offen.
- **Soll:** Fertige Texte mit Beträgen sind bei «Beträge verbergen» verdeckt (`CLAUDE.md`, Design; Entscheid vom 30.12.2026).
- **Bekannt:** BL-029 / V-28

### Hygiene

#### FC-079 – Übersicht: zwei übergebene Aktionen sind an nichts angeschlossen
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Verdrahtung
- **Wo:** Übersicht, `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`, `OverviewScreen`
- **Zitat:** `onRefreshPrice: () -> Unit,`
- **Heute:** «Kurs aktualisieren» und «Buchung erfassen» werden an die Übersicht übergeben, dort aber nie benutzt. Für Yannic ohne Wirkung: «+» und die Kursaktualisierung laufen über andere Wege. Es ist nur toter Code.
- **Soll:** Beide Übergaben entfernen.
- **Bekannt:** nein

### Geprüft: kein Fund

Pfade ab `app/src/main/java/ch/privat/budget/`.

**Interaktionen**
- Leere Knöpfe: keine gefunden. Alle Übergaben von `ui/BudgetApp.kt` an Lohnmonat, Vermögen, Jahr, Auswertung, Kategorie, Sparziel, Sparkonto, Rückzahlungen, Anlass, Mein Plan und Sparprojektion führen zu einer Aktion.
- Speichern einer Buchung: Der Knopf ist nach dem ersten Tipp gesperrt (`ui/screens/EditBookingScreen.kt`).
- «Buchen» und «Alle buchen» bei Fixkosten: Ein zweiter Tipp wird erkannt und bucht nichts (`ui/BudgetViewModel.kt`).
- Doppeltipp in Eingabefenstern (alte Funde U-03, U-06, U-07, U-09): Das Fenster verschwindet mit dem nächsten Bild, ein zweiter Tipp trifft es im normalen Ablauf nicht (`ui/components/InputSheet.kt`). Auf dem Gerät nicht geprüft.
- Wischen in Listen: Zeilen haben feste Schlüssel, Überträge und Bitcoin lassen sich bewusst nicht duplizieren (`ui/components/SwipeBookingRow.kt`).

**Seitenwechsel und Einstiege**
- Monat, Jahr, Kategorie, Geschäft und Teil werden richtig übergeben und gelesen, Sonderzeichen im Geschäftsnamen sind geschützt (`ui/BudgetApp.kt`, `ui/screens/MonthBookings.kt`).
- Gelöschte Fixkost oder gelöschtes Sparziel: Die Detailseite schliesst sich mit. Die leere Seite aus S-07 und S-08 ist nur flüchtig (`ui/screens/FixedDetailScreen.kt`, `ui/screens/Goals.kt`).
- App-Verknüpfungen wirken erst nach dem Entsperren und Laden, nur einmal, und Zurück führt zur Übersicht (`MainActivity.kt`, `ui/BudgetApp.kt`).
- Mitteilungen dauerhaft abgelehnt: Beim Einschalten erscheinen ein Hinweis und der Weg in die Android-Einstellungen (`ui/screens/SettingsScreen.kt`).
- Datei- und Ordnerauswahl abgebrochen: Es geschieht nichts (`ui/screens/SettingsScreen.kt`).

**Gleichstand zwischen Seiten**
- Alle Seiten lesen aus demselben ViewModel und der Datenbank. Neue Namen, Kategorien, Budgets und Beträge erscheinen sofort (`ui/BudgetViewModel.kt`, `data/Daos.kt`).
- Sprache: Die App baut sich neu auf, Standardkategorien werden erst bei der Anzeige übersetzt (`util/Lang.kt`).
- Suche, Filter und Monat setzen sich beim Wechsel des Bereichs zurück, wie entschieden (`ui/BudgetApp.kt`, `ui/screens/BookingsScreen.kt`).
- Selbst angenommener Bitcoin-Kurs und Suche nach Betrag bei verborgenen Beträgen (V-19, V-32): offene Vorschläge in BL-100, kein Fehler. Vorausgefüllte Eingabefelder: durch den Entscheid vom 30.12.2026 gedeckt.

**Fehler korrigieren und Start ohne Daten**
- Art, Betrag, Datum, Kategorie und Bezeichnung sind änderbar. Beim Wechsel von Ausgabe zu Einnahme werden Rückzahlungen und Geld aus Sparzielen bereinigt (`ui/BudgetViewModel.kt`).
- Löschen einer Buchung mit Rückzahlung oder Übertrag: «Rückgängig» stellt alles wieder her (`ui/BudgetViewModel.kt`).
- Kategorie ausblenden (U-16) lässt sich über «Ausgeblendet» umkehren, ein ausdrückliches Zurücksetzen (U-18) ist kein Fehler (`ui/screens/CategoriesScreen.kt`).
- «Rückgängig» nach dem Zurücklegen löscht den Vermerk des Vormonats (U-11): ohne sichtbare Wirkung (`ui/BudgetViewModel.kt`).
- Leere App: Übersicht, Buchungen, Lohnmonat und Vermögen zeigen einen Leerzustand (`ui/screens/OverviewScreen.kt`, `ui/screens/BookingsScreen.kt`, `ui/screens/SavingsScreen.kt`).

**Netzwerk**
- Kurse: Jeder Fehler wird abgefangen, «Kurs wird geladen» bleibt nicht hängen. Reihenfolge Bitpanda, CoinGecko, Kraken, höchstens alle 5 Minuten, ausser auf Wunsch (`data/PriceService.kt`, `data/FxService.kt`).
- Der Schlüssel geht nur an Bitpanda, Umleitungen sind ausgeschaltet. Hinweis zum Ablauf 14 Tage vorher, bei 401 ein Hinweis, der nach einem Erfolg verschwindet (`data/BitpandaApi.kt`, `data/PriceService.kt`).
- Doppelte Datensätze durch Wiederholungen: nicht möglich, die App schreibt nichts ins Netz.
- Login, Seitenweises Nachladen, mehrere Browser-Tabs, Kauf und Abo: nicht vorhanden, N/A.

**Zeitgesteuertes**
- 3 Monate nicht geöffnet: Fixkosten werden Zahlung für Zahlung nachgeholt, Lohn bis 3 Monate, Kauftage bis 4 Wochen, ohne Doppel (`ui/DueList.kt`, `util/Recurring.kt`).
- Neustart und Update: Android behält den geplanten Lauf. Sommerzeit: höchstens ein Lauf eine Stunde verschoben. Höchstens eine Mitteilung pro Tag (`notify/ReminderScheduler.kt`, `notify/ReminderWorker.kt`). Verschiebung über Mitternacht: bewusst nicht umgesetzt (`docs/entscheidungen.md`).
- Kalenderfenster rechnen durchgehend in derselben Zeitzone, das Datum verschiebt sich nicht (`ui/components/AskSheet.kt`).
- Automatische Sicherung: schreibt zuerst und räumt dann auf, versucht es nach einem Fehler beim nächsten Öffnen erneut (`data/AutoBackupFolder.kt`, `ui/BudgetViewModel.kt`).

**Nicht beurteilbar ohne Gerät:** Zeitpunkt der Fingerabdruck-Abfrage, Beenden durch Android im Hintergrund, Tempo beim Doppeltippen, Zustellung der Mitteilungen, Verhalten einzelner Ordner-Anbieter.

### Pre-Scan

`AUTO-FUNC-PRESCAN` fehlt im Repository, darum eigene Suche über `app/src/main/java`.

| Muster | Treffer | Urteil |
|---|---|---|
| `onClick = {}` | 0 | in Ordnung |
| `= { }` und `= {}` | 66 | Vorgabewerte und bewusst leere Aktionen, harmlos |
| `{ _ -> }` | 18 | Vorgabewerte, harmlos |
| `catch` | 17 | keiner leer; einer in `PriceService.kt` liefert absichtlich nichts (nächste Quelle) |
| `runCatching` | 29 | einer verschluckt einen wichtigen Fehler: Ordner-Freigabe, siehe Fund dazu |
| `TODO`, `FIXME`, `XXX`, `HACK` | 0 | in Ordnung |
| `!!` | 24 Zeilen | alle vorher geprüft |
| `GlobalScope`, `runBlocking` | 0 | in Ordnung |
| `Toast`, `Log.`, `println` | 0 | in Ordnung |
| `enabled = false` | 0 | in Ordnung |
| `NotImplementedError` | 0 | in Ordnung |
| `popBackStack` | 16 | alle ohne Schutz vor Doppeltipp, siehe FC-005 |
| `dropUnlessResumed` | 0 | fehlt, siehe FC-005 |
| `BackHandler` | 4 in 3 Dateien | fehlt in Sperrbildschirm und Einrichtung, siehe FC-003 und FC-013 |
| `YearMonth.parse` | 18 | Prüfung beschädigter Sicherungen gehört zu Pass 2B |

### Geprüfte Dateien

- `app/src/main/AndroidManifest.xml`
- `app/src/main/res/xml/shortcuts.xml`
- `app/src/main/java/ch/privat/budget/BudgetApplication.kt`
- `app/src/main/java/ch/privat/budget/MainActivity.kt`
- `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt`
- `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`
- `app/src/main/java/ch/privat/budget/ui/DueList.kt`
- `app/src/main/java/ch/privat/budget/ui/PayAccount.kt`
- `app/src/main/java/ch/privat/budget/ui/Privacy.kt`
- `app/src/main/java/ch/privat/budget/ui/components/AskSheet.kt`
- `app/src/main/java/ch/privat/budget/ui/components/BookingRow.kt`
- `app/src/main/java/ch/privat/budget/ui/components/Feedback.kt`
- `app/src/main/java/ch/privat/budget/ui/components/Form.kt`
- `app/src/main/java/ch/privat/budget/ui/components/InputSheet.kt`
- `app/src/main/java/ch/privat/budget/ui/components/SubPage.kt`
- `app/src/main/java/ch/privat/budget/ui/components/SwipeBookingRow.kt`
- `app/src/main/java/ch/privat/budget/ui/components/TabHeader.kt`
- `app/src/main/java/ch/privat/budget/ui/theme/ThemeFade.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/AnalysisScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BackupPassword.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BalanceDialog.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BitcoinScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BitpandaKeyDialog.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BookingFilter.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BookingsScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BtcOpeningDialog.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/Common.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/CurrencySheets.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/FixedDetailScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/LockScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/MonthBookings.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/OccasionScreens.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/PlanScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/RepaymentsScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/SavingsAccountScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/SetupScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/YearScreen.kt`
- `app/src/main/java/ch/privat/budget/data/AutoBackupFolder.kt`
- `app/src/main/java/ch/privat/budget/data/Backup.kt`
- `app/src/main/java/ch/privat/budget/data/BackupCrypto.kt`
- `app/src/main/java/ch/privat/budget/data/BackupKeyStore.kt`
- `app/src/main/java/ch/privat/budget/data/BitpandaApi.kt`
- `app/src/main/java/ch/privat/budget/data/Daos.kt`
- `app/src/main/java/ch/privat/budget/data/FxService.kt`
- `app/src/main/java/ch/privat/budget/data/PriceService.kt`
- `app/src/main/java/ch/privat/budget/notify/ReminderScheduler.kt`
- `app/src/main/java/ch/privat/budget/notify/ReminderWorker.kt`
- `app/src/main/java/ch/privat/budget/notify/Reminders.kt`
- `app/src/main/java/ch/privat/budget/util/Btc.kt`
- `app/src/main/java/ch/privat/budget/util/Lang.kt`
- `app/src/main/java/ch/privat/budget/util/Recurring.kt`
- `app/src/main/java/ch/privat/budget/util/SavingsAccount.kt`
- `app/src/main/java/ch/privat/budget/util/FixedMonth.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/util/FreeToSpend.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/util/PriceCheck.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/util/PayPeriod.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/util/Money.kt` (teilweise)

## Pass 2A – Zahlen, Formeln, Kappungen und Stresstest

Alle Beträge sind erfunden. Die Beispiele sind mit einem Skript ausserhalb des Repositorys nachgerechnet, das die Formeln des Codes nachbildet. Die App selbst und ihre Tests liefen dabei nicht (kein Android-Baukasten vorhanden). «[Belegt]» heisst: im Code gelesen und nachgerechnet.

### «Frei bis zum Lohn»

#### FC-080 – Geld vom Sparkonto zurückholen macht nicht freier
- **Nachweis:** [Belegt] · **Prio vorläufig:** P1 · **Kategorie:** Zahlen
- **Wo:** Übersicht, «Frei bis zum Lohn», `app/src/main/java/ch/privat/budget/util/FreeToSpend.kt`, `compute`
- **Zitat:** `val missing = if (open != null) 0L else (saveTarget - setAside).coerceAtLeast(0)`
- **Heute:** Ein Rückzug zählt als «minus weggelegt» und wird wieder abgezogen, auch wenn kein Sparziel gesetzt ist. Lohnkonto 3'000, kein Sparziel, 1'500 vom Sparkonto geholt: Das Lohnkonto steigt auf 4'500, abgezogen werden aber «Monats-Sparziel, noch offen 1'500», frei bleiben 3'000. Mit Sparziel 1'000 sind es 2'500 «noch offen», also mehr als das ganze Ziel, und frei bleiben 2'000 statt 3'500.
- **Soll:** Abgezogen wird höchstens das gesetzte Sparziel, ohne Ziel nichts (Steckbrief Nr. 3 und 4: «noch nicht weggelegter Teil des Sparziels»). Richtig wären 4'500 und 3'500. Kein Test deckt einen Rückzug ab.
- **Bekannt:** nein

#### FC-081 – Vorerfasster Bitcoin-Kauf wird doppelt abgezogen
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Übersicht, «Frei bis zum Lohn», `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `setAsideIn`
- **Zitat:** `it.isBtcBuy && st.pay.of(it.date) == period && it.date <= until.toEpochDay()`
- **Heute:** Ohne Dauerauftrag: Lohnkonto 4'000, Sparziel 1'000, Kauf von 200 auf nächste Woche vorerfasst. Abgezogen werden die 200 als Vorerfasstes und zusätzlich das ganze Sparziel: frei 2'800. Am Kauftag springt die Zahl ohne Zutun auf 3'000. Ein vorerfasster Übertrag aufs Sparkonto über 200 ergibt dagegen sofort 3'000.
- **Soll:** Vorerfasste Käufe vor dem nächsten Lohn zählen wie vorerfasste Überträge schon als weggelegt, frei wären durchgehend 3'000 (Steckbrief Nr. 3 und 4; `docs/entscheidungen.md`: der Bitcoin-Kauf zählt zum Sparziel).
- **Bekannt:** nein

#### FC-082 – Käufe aus dem Bitpanda-Guthaben des Vormonats zählen nochmals als weggelegt
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Übersicht, «Frei bis zum Lohn», `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `setAsideIn`
- **Zitat:** `maxOf(bought, settings[SettingKeys.BTC_MONTHLY]?.toLongOrNull() ?: 0)`
- **Heute:** Dauerauftrag 300 pro Monat, aus dem Vormonat liegen noch 100 bei Bitpanda, diesen Monat werden 400 gekauft. Vom Lohn gingen nur 300 weg, die App zählt 400. Lohnkonto 4'000, Sparziel 1'000: noch offen 600 statt 700, frei 3'400 statt 3'300.
- **Soll:** Mit Dauerauftrag zählt der Monatsbetrag (`docs/entscheidungen.md`, 28.12.2026). Die Karte «Lohnkonto» im Lohnmonat rechnet bereits so (`PayAccount.btc`).
- **Bekannt:** nein

#### FC-083 – Lohn einige Tage früher gebucht: «Frei» ist bis zum Lohntag zu hoch
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Übersicht, «Frei bis zum Lohn», `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `setAsideIn`
- **Zitat:** `if (st.btcStandingActive && period == st.currentPeriod)`
- **Heute:** Der Dauerauftrag gilt schon ab dem gebuchten Lohn als weggelegt, vom Lohnkonto abgezogen wird er erst am eingestellten Lohntag. Lohnkonto 5'000, Sparziel 1'000, Dauerauftrag 300, Lohn einen Tag früher gebucht: heute frei 4'300, morgen 4'000.
- **Soll:** Beide Rechnungen verwenden denselben Stichtag, frei wären an beiden Tagen 4'000 (Steckbrief Nr. 7: Der Lohnmonat beginnt mit dem gebuchten Lohn).
- **Bekannt:** nein

### Bitcoin-Sparplan und Guthaben bei Bitpanda

#### FC-084 – Neuer Sparplan-Betrag gilt rückwirkend
- **Nachweis:** [Belegt] · **Prio vorläufig:** P1 · **Kategorie:** Zahlen
- **Wo:** Sparprojektion, Sparplan; Wirkung auf Übersicht und Vermögen, `app/src/main/java/ch/privat/budget/util/BtcStanding.kt`, `rest`
- **Zitat:** `return (t.size * monthly - bought).coerceAtLeast(0)`
- **Heute:** 7 Überweisungen zu 500, alles gekauft, Rest bei Bitpanda 0. Betrag auf 600 geändert, das Fenster schlägt den alten Beginn vor: Die App rechnet 7 × 600 − 3'500 = 700 bei Bitpanda. Lohnkonto und «Frei» sind sofort 700 zu tief.
- **Soll:** Neue Beträge gelten erst ab ihrem Monat (`CLAUDE.md`, Rechenregeln). Richtig bleibt 0.
- **Bekannt:** BL-004 / N-01, N-05

#### FC-085 – Neuer Beginn beim Sparplan löscht den Rest bei Bitpanda
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Sparprojektion, Sparplan «Ab», `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `BtcPlanDialog`
- **Zitat:** `plan.btcMonthlyFrom?.let { java.time.YearMonth.from(it) }`
- **Heute:** 500 überwiesen, noch nicht gekauft. Wird für den neuen Betrag «Ab» nächster Monat gewählt, vergisst die App die alten Überweisungen: Der Rest fällt von 500 auf 0, das Lohnkonto steht 500 zu hoch.
- **Soll:** Der bisherige Betrag bleibt bis zum neuen Beginn gespeichert, der Rest bleibt 500 (`CLAUDE.md`: neue Beträge gelten erst ab ihrem Monat).
- **Bekannt:** BL-004 / N-02

#### FC-086 – Mehr gekauft als überwiesen: Der Überschuss frisst die nächste Überweisung
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Vermögen, Bitpanda und Lohnkonto, `app/src/main/java/ch/privat/budget/util/BtcStanding.kt`, `rest`
- **Zitat:** `val bought = buys.filter { (d, _) -> !d.isBefore(t.first()) && !d.isAfter(today) }.sumOf { it.second }`
- **Heute:** Lohnkonto 5'000, Dauerauftrag 300, im ersten Monat für 500 gekauft (200 zusätzlich vom Lohnkonto). Rest 0, richtig. Nach der nächsten Überweisung rechnet die App 600 − 500 = 100 statt 300. Das Lohnkonto zeigt 4'400, auf der Bank sind 4'200.
- **Soll:** Der Rest wird der Reihe nach geführt und nie unter 0 vorgetragen: 300 − 500 ergibt 0, plus 300 ergibt 300 (Steckbrief Nr. 12: Der Kontostand entspricht allen Bewegungen).
- **Bekannt:** nein

#### FC-087 – Bitcoin-Verkauf mit Dauerauftrag: Der Erlös erscheint bei Bitpanda statt auf dem Lohnkonto
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Bitcoin verkaufen, Übersicht, Vermögen, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `btcRest`
- **Zitat:** `LocalDate.ofEpochDay(it.date) to (if (it.sale) -it.amount else it.amount)`
- **Heute:** Lohnkonto 4'700, Bitpanda 300, Verkauf für 1'000. Das Lohnkonto bleibt bei 4'700, Bitpanda steigt auf 1'300. Ohne Dauerauftrag stiege das Lohnkonto auf 5'700.
- **Soll:** Das Formular fragt «Was aufs Lohnkonto kommt», und `docs/entscheidungen.md` hält fest, dass das Geld aufs Lohnkonto kommt: 5'700 und 300. Ob der Erlös in Wirklichkeit zuerst bei Bitpanda bleibt, muss Yannic sagen.
- **Bekannt:** nein

#### FC-088 – Später beginnender Sparplan wird in der Planung schon ab jetzt abgezogen
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Jahresübersicht, Sparprojektion, `app/src/main/java/ch/privat/budget/util/YearPlan.kt`, `compute`
- **Zitat:** `btc = (plan.btcPerMonth - bought).coerceAtLeast(0),`
- **Heute:** Im Januar einen Dauerauftrag von 300 ab Mai eingetragen. Die Jahresübersicht plant ihn auch von Januar bis April, das erwartete Lohnkonto Ende April ist 4 × 300 = 1'200 zu tief und Bitcoin um gleich viel zu hoch. «Gespart» bleibt richtig, weil es nur umgeschichtet wird.
- **Soll:** Der Betrag zählt erst ab seinem Beginn (`CLAUDE.md`: neue Beträge gelten erst ab ihrem Monat).
- **Bekannt:** nein

#### FC-089 – Der Rest bei Bitpanda wird auf zwei Arten gerechnet
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Lohnmonat, Karte «Lohnkonto»; Vermögen, `app/src/main/java/ch/privat/budget/util/BtcStanding.kt`, `restAfter`
- **Zitat:** `val count = ChronoUnit.MONTHS.between(first, through) + 1`
- **Heute:** `rest` zählt die Überweisungen nach dem Lohntag, `restAfter` nach Lohnmonaten. Meist gleich, um einen früher gebuchten Lohn herum verschieden: Bei 300 pro Monat zeigt die eine Rechnung noch 0, die andere schon 300.
- **Soll:** Eine gemeinsame Rechnung, damit eine Korrektur (FC-084 bis FC-086) nicht nur an einer Stelle greift.
- **Bekannt:** nein

### Bitcoin-Bestand und Gewinn

#### FC-090 – Verkauf vor dem Datum des Startbestands wird im Bestand übergangen
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Vermögen, Bitcoin, `app/src/main/java/ch/privat/budget/util/Btc.kt`, `position`
- **Zitat:** `if (total <= 0) return@forEach`
- **Heute:** Der Startbestand trägt den Tag der Eingabe. Startbestand 0.5 BTC am 20.12. eingetragen, danach Verkauf von 0.1 BTC mit Datum 10.12. erfasst: Der Bestand bleibt 0.5 statt 0.4, der Erlös kommt trotzdem dazu. Die Vermögenskurve rechnet mit 0.4.
- **Soll:** Der Startbestand gilt vor allen Käufen und Verkäufen, der Bestand ist 0.4 (Steckbrief Nr. 15).
- **Bekannt:** BL-034 / N-15, verwandt mit FC-022

#### FC-091 – Startbestand ohne Kaufbetrag: je nach Eingabeort eine andere Regel
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Ersteinrichtung; Bitcoin, Startbestand, `app/src/main/java/ch/privat/budget/ui/screens/BtcOpeningDialog.kt`, `BtcOpeningDialog`
- **Zitat:** `if (sats != null) onSave(sats, chf ?: fallback ?: 0)`
- **Heute:** 0.01 BTC ohne Kaufbetrag bei Kurs 80'000: In der Ersteinrichtung wird «bezahlt 0» gespeichert, im Fenster auf der Bitcoin-Seite «bezahlt 800». Steigt der Kurs auf 90'000, zeigt der eine Weg keinen Gewinn und der andere +100. Das Fenster sagt es immerhin («Es zählt der heutige Wert»), die Ersteinrichtung rechnet anders.
- **Soll:** Ein Startbestand ohne Kaufbetrag zählt weder für den Kaufkurs noch für den Gewinn (`docs/entscheidungen.md`), auf beiden Wegen gleich.
- **Bekannt:** BL-041 / N-28

#### FC-092 – Übersicht: Bitcoin-Prozente werden abgeschnitten statt gerundet
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Übersicht, Kachel Bitcoin, `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`, `btcChange`
- **Zitat:** `val pct = kotlin.math.abs(diff * 1000 / state.btcInvested)`
- **Heute:** Bezahlt 10'000, Wert 10'299: +2.99 % erscheint als +2.9 %. Bei Wert 9'996 (−0.04 %) steht «-0.0 %».
- **Soll:** Kaufmännisch gerundet: +3.0 % und 0.0 % ohne Vorzeichen, wie bei den gerundeten Sparquoten.
- **Bekannt:** BL-037 / N-17

#### FC-093 – Bitcoin-Seite: gleiche abgeschnittene Prozente
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Bitcoin, Gewinn, `app/src/main/java/ch/privat/budget/ui/screens/BitcoinScreen.kt`, `BitcoinScreen`
- **Zitat:** `val pct = abs(g) * 1000 / invested`
- **Heute:** Bezahlt 1'600, Gewinn 47.90 (2.99 %): angezeigt wird 2.9 %.
- **Soll:** Eine gemeinsame, gerundete Prozentrechnung für beide Seiten: 3.0 %.
- **Bekannt:** BL-037 / N-18

### Lohnmonat, Jahresübersicht und Rückblick

#### FC-094 – Lohntag am 1. oder 2. und Wochenende: Der Lohn landet im alten Lohnmonat
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Lohnmonat, alle Monatszahlen, `app/src/main/java/ch/privat/budget/util/PayPeriod.kt`, `of`
- **Zitat:** `return if (d.isBefore(start(m))) m.minusMonths(1) else m`
- **Heute:** Lohntag 1. Der 1.5.2027 ist ein Samstag, der Lohn kommt am 30.4. Der Mai beginnt laut App am 30.4., der 30.4. selbst wird aber dem April zugeordnet. Der April erhält zwei Löhne (10'000 statt 5'000), der Mai keinen. 2027 betrifft das Lohntag 1 im Mai und August, Lohntag 2 im Mai.
- **Soll:** Der Lohnmonat geht vom gebuchten Lohn bis zum Tag vor dem nächsten (Steckbrief Nr. 7): Der 30.4. gehört zum Mai. Nur von Belang, falls der Lohntag je auf den 1. oder 2. fällt.
- **Bekannt:** BL-005 / N-03; FC-043 betrifft nur «Fällig»

#### FC-095 – Ohne Lohntag: Dauerauftrag am 1. fehlt, wenn der 1. auf ein Wochenende fällt
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Lohnmonat, Fixkosten, `app/src/main/java/ch/privat/budget/util/FixedMonth.kt`, `items`
- **Zitat:** `if (date.isBefore(from) || date.isAfter(to)) null else Due(`
- **Heute:** Ohne eingetragenen Lohn gilt der Kalendermonat. Miete 1'500 am 1.5.2027 (Samstag) wird am 30.4. bezahlt. Sie erscheint weder im April noch im Mai, die offenen Fixkosten sind 1'500 zu tief. `FixedSchedule.amountInPeriod` zählt sie dagegen mit.
- **Soll:** Jede Zahlung erscheint in genau einem Monat, hier im April, weil sie dann abgeht (`CLAUDE.md`: Daueraufträge am Wochenende zählen am Freitag davor).
- **Bekannt:** nein

#### FC-096 – Jahresübersicht plant einen Rückzug vom Sparkonto wieder zurück
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Jahresübersicht, «Aufs Sparkonto», `app/src/main/java/ch/privat/budget/util/YearPlan.kt`, `wantedTransfer`
- **Zitat:** `return (wanted - done).coerceAtLeast(0)`
- **Heute:** Kein Sparziel, 1'500 vom Sparkonto geholt: Geplant werden 1'500 «Aufs Sparkonto», das erwartete Lohnkonto ist 1'500 zu tief und das Sparkonto 1'500 zu hoch.
- **Soll:** Geplant wird höchstens das gesetzte Ziel, ohne Ziel 0. Gleiche Ursache wie FC-080, eigene Stelle.
- **Bekannt:** nein

#### FC-097 – «Stand am …» für vergangene Monate zeigt das Lohnkonto ohne Abzug des Bitpanda-Guthabens
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Jahresübersicht, Monat aufgeklappt, `app/src/main/java/ch/privat/budget/ui/screens/YearScreen.kt`, `balanceLines`
- **Zitat:** `tr("Lohnkonto") to opening + state.ledger.filter { it.date <= end }.sumOf { it.signed },`
- **Heute:** 300 liegen Ende Monat noch bei Bitpanda. Die Jahresübersicht zeigt Lohnkonto 5'000, die Karte im Lohnmonat für denselben Zeitpunkt «Vor dem Lohn» 4'700.
- **Soll:** Eine Zahl für denselben Tag: 4'700 (Steckbrief Nr. 12; das Bitpanda-Guthaben ist überall sonst vom Lohnkonto getrennt).
- **Bekannt:** nein

#### FC-098 – Zwei verschiedene erwartete Kontostände vor dem nächsten Lohn
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Lohnmonat, Karte «Lohnkonto»; Jahresübersicht, `app/src/main/java/ch/privat/budget/ui/PayAccount.kt`, `end`
- **Zitat:** `fun end(left: Long): Long = start + backTotal - fromGoals + left`
- **Heute:** Vor dem Lohn 1'000, erwartet gespart 1'200, Bitcoin 300, Sparziel 1'000, noch nichts überwiesen. Der Lohnmonat erwartet am Ende 1'000 + 1'200 − 300 = 1'900. Die Jahresübersicht zieht auch die noch geplanten 700 aufs Sparkonto ab und zeigt 1'200.
- **Soll:** Beide Seiten nennen für denselben Tag denselben Betrag oder sagen, dass der geplante Übertrag fehlt (Prüfpunkt seitenübergreifender Abgleich, Steckbrief Nr. 12).
- **Bekannt:** nein

#### FC-099 – Vorerfasste Zahlung aus einem Sparziel macht andere Ziele vorübergehend voller
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Vermögen, Sparziele, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `goalSpent`
- **Zitat:** `entries.filter { it.goalId != null && it.fromGoal > 0 }.groupBy { it.goalId!! }`
- **Heute:** Sparkonto 3'000, Ziel A 2'000 (voll), Ziel B 3'000 mit 1'000. Für nächste Woche ist eine Zahlung von 1'500 aus A vorerfasst. A sinkt sofort, das Sparkonto noch nicht: B springt von 1'000 auf 2'500 und fällt am Zahltag wieder auf 1'000.
- **Soll:** Vorerfasstes zählt erst an seinem Datum (`CLAUDE.md`, Rechenregeln), oder das Geld bleibt bis dahin für A reserviert. B zeigt durchgehend 1'000.
- **Bekannt:** nein

#### FC-100 – Jahresbudget: Meldung nach dem Speichern und Balken zeigen verschiedene Beträge
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Erfassen, Meldung; Lohnmonat, Jahresbudget, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `budgetHint`
- **Zitat:** `(if (cat.budgetYearly) LocalDate.ofEpochDay(it.date).year == date.year else st.pay.of(it.date) == m)`
- **Heute:** Jahresbudget 2'400, gebraucht 900, vorerfasst 600, neu 100. Die Meldung rechnet mit 1'600 und nennt 800 übrig, der Balken mit 1'000 und zeigt 1'400 übrig.
- **Soll:** Meldung und Balken zählen dasselbe (`CLAUDE.md`: Vorerfasstes zählt erst an seinem Datum).
- **Bekannt:** nein

#### FC-101 – Auswertung «Jahr» zählt Vorerfasstes mit, das Jahresbudget nicht
- **Nachweis:** [Wahrscheinlich] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Auswertung «Jahr», `app/src/main/java/ch/privat/budget/ui/screens/AnalysisScreen.kt`, `AnalysisScreen`
- **Zitat:** `if (byYear) LocalDate.ofEpochDay(it.date).year == year else pay.of(it.date) == month`
- **Heute:** Ferien: 900 ausgegeben, 600 für November vorerfasst. Die Auswertung zeigt für das laufende Jahr 1'500, der Jahresbudget-Balken 900. Dass künftige Buchungen enthalten sind, steht nirgends.
- **Soll:** Gleicher Stichtag wie beim Budget oder das Vorerfasste erkennbar machen. Eine ausdrückliche Regel für diese Ansicht fehlt.
- **Bekannt:** nein

#### FC-102 – Jahresrückblick: «erfasst ab» stimmt nicht, wenn ein Monat leer blieb
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Übersicht, Jahresrückblick, `app/src/main/java/ch/privat/budget/util/YearReview.kt`, `compute`
- **Zitat:** `months = now.map { LocalDate.ofEpochDay(it.date).monthValue }.distinct().size,`
- **Heute:** Von Januar bis Dezember erfasst, im August nichts. Die App zählt 11 Monate und folgert daraus «erfasst ab Februar».
- **Soll:** Der erste Monat mit einer Buchung: Januar, also kein Hinweis.
- **Bekannt:** nein

#### FC-103 – Durchschnittslohn zählt auch vorerfasste Löhne
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Mein Plan, Monatslohn «Durchschnitt», `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `plan`
- **Zitat:** `.let { averageSalary(it, salaryLatest, salary13, month13, salary13Latest, salary13Earlier) }`
- **Heute:** Löhne 5'000, 5'200, 4'800 ergeben 5'000. Mit einem für Januar vorerfassten Lohn von 6'000 rechnet die App (5'200 + 4'800 + 6'000) / 3 = 5'333.33.
- **Soll:** Der Durchschnitt nimmt nur Löhne bis heute (`CLAUDE.md`: Vorerfasstes zählt erst an seinem Datum).
- **Bekannt:** nein

#### FC-104 – Jahresübersicht rundet Minusbeträge anders als der Rest der App
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Jahresübersicht, `app/src/main/java/ch/privat/budget/ui/screens/YearScreen.kt`, `fr`
- **Zitat:** `val f = Math.round(rappen / 100.0)`
- **Heute:** −0.50 wird hier 0 und auf anderen Seiten −1, −1.50 wird −1 statt −2. Die Tausender-Trennung ist ebenfalls ein zweites Mal gebaut.
- **Soll:** Überall `Money.formatWhole` verwenden. Betrifft nur Beträge genau auf 50 Rappen, der Unterschied beträgt 1 Franken.
- **Bekannt:** nein

### Vermögen

#### FC-105 – Aufteilung des Vermögens lässt ein Konto im Minus weg
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Vermögen, Aufteilung, `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt`, `WealthSplit`
- **Zitat:** `).filter { it.second > 0 }`
- **Heute:** Lohnkonto −400, Sparkonto 3'000, Bitcoin 1'000: Gesamtvermögen 3'600, die Teile darunter ergeben 4'000.
- **Soll:** Der Balken kann das Minus nicht zeichnen, die Zeile «Lohnkonto −400» soll aber stehen, damit die Summe stimmt.
- **Bekannt:** BL-038 / N-19

#### FC-106 – Vermögenskurve «Ende …» nimmt den zuletzt geladenen Kurs, nicht den vom Monatsende
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Vermögen, Verlauf, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `refreshPrice`
- **Zitat:** `ch.privat.budget.data.BtcMonthPrice(YearMonth.now().toString(), fresh.rappenPerBtc, fresh.fetchedAt)`
- **Heute:** 0.02 BTC, App zuletzt am 12. geöffnet bei Kurs 80'000, am Monatsende stand er bei 90'000. Die Kurve zeigt 1'600 statt 1'800 und beschriftet es mit «Ende».
- **Soll:** Kurs vom Monatsende nachladen oder das Datum des Kurses nennen.
- **Bekannt:** BL-039 / N-21

#### FC-107 – Vermögenskurve: Fehlende Monate rücken zusammen
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Vermögen, Verlauf, `app/src/main/java/ch/privat/budget/ui/screens/Charts.kt`, `NetWorthLine`
- **Zitat:** `val p = Offset(gutter + i * stepX, y(v))`
- **Heute:** Kurse für Januar, Februar und Juni: Der Juni steht gleich neben dem Februar. Ein Anstieg von 2'000 in vier Monaten sieht aus wie einer in einem Monat.
- **Soll:** Der Abstand entspricht der Zeit oder die Lücke ist sichtbar.
- **Bekannt:** BL-039 / N-20

### Eingaben und Grenzwerte

#### FC-108 – Sehr grosse Beträge werden zu einem falschen Betrag
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** alle Betragsfelder, `app/src/main/java/ch/privat/budget/util/Money.kt`, `parse`
- **Zitat:** `val total = francs * 100 + cents`
- **Heute:** 184467440737095517 ergibt 0.84, siebzehn Neunen ergeben einen negativen Betrag. Im Alltag nur durch langes Halten einer Taste.
- **Soll:** Ab einer Obergrenze, zum Beispiel 1 Milliarde, als ungültig ablehnen.
- **Bekannt:** BL-042 / N-30

#### FC-109 – Sehr grosse Bitcoin-Mengen laufen ebenfalls über
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Bitcoin, Menge, `app/src/main/java/ch/privat/budget/util/Btc.kt`, `Btc.parse`
- **Zitat:** `return whole * SATS_PER_BTC + frac`
- **Heute:** 200000000000 BTC × 100'000'000 passt nicht mehr in die Zahl und ergibt eine falsche Menge.
- **Soll:** Mehr als 21 Millionen BTC gibt es nicht: darüber ablehnen.
- **Bekannt:** BL-042 / N-31

#### FC-110 – «Übrige Ausgaben» nimmt negative Beträge an
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Sparprojektion, übrige Ausgaben, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `VariableDialog`
- **Zitat:** `onClick = { onSave(if (text.isBlank()) null else parsed); onDismiss() },`
- **Heute:** −100 statt 100 eingetippt: Die Planung rechnet jeden Monat 100 mehr Gespartes statt 100 weniger, im Jahr 2'400 Unterschied, ohne Hinweis.
- **Soll:** Nur Beträge ab 0 zulassen, sonst «Ungültiger Betrag» wie bei den anderen Feldern.
- **Bekannt:** BL-040 / N-25

#### FC-111 – Monatslohn nimmt negative Beträge an
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Mein Plan, Monatslohn, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `SalaryDialog`
- **Zitat:** `FormConfirm(enabled = (text.isBlank() || parsed != null) && ok13, onClick = {`
- **Heute:** −5'000 lässt sich speichern, danach behandelt die App den Lohn als nicht eingetragen.
- **Soll:** «Ungültiger Betrag» und Speichern gesperrt.
- **Bekannt:** BL-040 / N-23

#### FC-112 – Negativer 13. Monatslohn wird still zu «wie Monatslohn»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Mein Plan, 13. Monatslohn, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `SalaryDialog`
- **Zitat:** `val ok13 = !thirteenth || text13.isBlank() || parsed13 != null`
- **Heute:** Lohn 5'000, 13. Monatslohn −4'000 eingetippt: Kein Fehler, geplant werden 5'000.
- **Soll:** «Ungültiger Betrag» und Speichern gesperrt.
- **Bekannt:** BL-040 / N-24

#### FC-113 – Ersteinrichtung nimmt einen negativen Lohn an
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Ersteinrichtung, Lohn, `app/src/main/java/ch/privat/budget/ui/screens/SetupScreen.kt`, `saveStep`
- **Zitat:** `val v = if (salary.isBlank()) 0L else Money.parse(salary)`
- **Heute:** −5'000 geht ohne Hinweis zum nächsten Schritt, danach fehlt der Lohn in der Planung.
- **Soll:** Nur Beträge ab 0, sonst «Ungültiger Betrag».
- **Bekannt:** BL-040 / N-26

#### FC-114 – Alte Buchung in Fremdwährung nimmt still einen Kurs von einem anderen Tag
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Erfassen, Fremdwährung, `app/src/main/java/ch/privat/budget/util/Fx.kt`, `rate`
- **Zitat:** `usable.minByOrNull { it.date } ?: return null`
- **Heute:** Die App kennt rund 90 Tage. Eine Ausgabe von 100 EUR von vor einem halben Jahr (Kurs damals 0.96) wird mit dem ältesten bekannten Kurs 0.92 gerechnet: 92 statt 96. Sichtbar ist nur «Kurs vom …».
- **Soll:** Kurs des Buchungstags (`docs/entscheidungen.md`), sonst ein klarer Hinweis, den Betrag laut Karte einzutragen.
- **Bekannt:** BL-035 / N-10

### Doppelte Rechenlogik

#### FC-115 – Der Jahresplan wird an zwei Stellen zusammengestellt
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Sparprojektion, Jahresübersicht, `app/src/main/java/ch/privat/budget/ui/screens/YearScreen.kt`, `yearPlanOf`
- **Zitat:** `return YearPlan.Plan(`
- **Heute:** `yearPlanOf` und das ViewModel (`val yPlan = YearPlan.Plan(`) füllen dieselben Angaben getrennt ein. Heute gleiche Ergebnisse; ein neues Feld, das nur an einer Stelle dazukommt, ergäbe zwei verschiedene Prognosen.
- **Soll:** Eine gemeinsame Funktion für beide.
- **Bekannt:** nein

#### FC-116 – Die Sparquote ist an vier Orten ausprogrammiert
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Lohnmonat, Monatsabschluss, Jahresrückblick, `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt`, `SavingsScreen`
- **Zitat:** `val rate = if (income > 0) (saved * 100.0 / income).roundToInt() else null`
- **Heute:** Dieselbe Formel steht zweimal im Lohnmonat, dazu in `util/MonthReview.kt` und `util/YearReview.kt`. Heute überall gleich: 1'000 von 6'000 ergibt 17 %.
- **Soll:** Eine gemeinsame Funktion.
- **Bekannt:** nein

#### FC-117 – Bezahlte Fixkosten pro Kategorie werden dreimal gerechnet
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Lohnmonat, Auswertung, Budget-Meldung, `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt`, `paidFixedByCategory`
- **Zitat:** `internal fun paidFixedByCategory(items: List<ch.privat.budget.util.FixedMonth.Item>): Map<Long, Long> =`
- **Heute:** Weitere Fassungen sind `YearPlan.fixedPaidByCategory` und `fixedPaidInPeriod` im ViewModel. Der Betrag entscheidet, wie viel eines Budgets gebraucht ist. Heute bei normalen Buchungen gleich.
- **Soll:** Eine gemeinsame Funktion, damit Balken, Prognose und Meldung nicht auseinanderlaufen.
- **Bekannt:** nein

#### FC-118 – Einnahmen und Ausgaben eines Lohnmonats werden mehrfach einzeln zusammengezählt
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Übersicht, Lohnmonat, Monatsvergleich, `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt`, `lastMonths`
- **Zitat:** `MonthBar(m, l.sumOf { it.savingsIncome }, l.sumOf { it.savingsExpense })`
- **Heute:** Dieselbe Auswahl und Summe steht auch in `SavingsScreen`, in `UiState.thisMonth` und in `util/MonthReview.kt`. Die Ergebnisse stimmen heute überein.
- **Soll:** Eine Funktion «Zahlen eines Lohnmonats» für alle Seiten.
- **Bekannt:** nein

#### FC-119 – Der eigene Anteil wird für Buchungen und Fixkosten getrennt gerechnet
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Erfassen, Fixkosten, `app/src/main/java/ch/privat/budget/data/Entities.kt`, `FixedCost.own`
- **Zitat:** `shareAmount == null && sharePct in 1..99 -> a * sharePct / 100`
- **Heute:** `Share.own` lässt 0 % zu, `FixedCost.own` behandelt 0 % als «nicht geteilt». Eine Rechnung von 80 mit Anteil 0 % kostet als Buchung 0, als Fixkost 80. Ab 1 % sind beide gleich.
- **Soll:** Eine gemeinsame Funktion mit derselben Grenze (Steckbrief Nr. 13).
- **Bekannt:** nein

### Stresstest mit vier Fällen

A = leer oder null, B = normal, C = extrem, D = Gegenbewegung oder Grenze.

**1. Frei bis zum Lohn**

| Fall | Rechnung | Ergebnis |
|---|---|---|
| A | alles 0 | 0, in Ordnung |
| B | Lohnkonto 4'200 − Fixkosten 1'650 − Vorerfasst 250 − Sparziel offen (1'000 − 300 = 700) + erwartete Rückzahlung 400 | 2'000; bei 14 Tagen 142.85 pro Tag, in Ordnung |
| C | 1'200 − 1'650 − 250 − Reserve 500 − Sparziel offen 700 = −1'900 | 0, daneben «unter deinen Rücklagen» 1'900: Der Fehlbetrag geht nicht verloren, in Ordnung |
| D | Mehr weggelegt als das Ziel (1'400 von 1'000): offen 0; 4'200 − 1'650 | 2'550, pro Tag 182.14, in Ordnung |
| D2 | Rückzug 1'500 vom Sparkonto ohne Ziel: 4'500 − 1'500 | 3'000 statt 4'500, **Fehler, FC-080** |

**2. Gespart, erwartet (laufender Lohnmonat)**

Budgetrest = das Kleinere von «Budget − gebraucht» und «Budget × restliche Tage ÷ Tage des Monats», mindestens 0.

| Fall | Rechnung | Ergebnis |
|---|---|---|
| A | keine Einnahmen und Ausgaben | 0, keine Sparquote, in Ordnung |
| B | 6'000 − 2'200 − offene Fixkosten 800 − Budgetrest (kleiner von 400 und 900 × 10 ÷ 31 = 290.32) | 2'709.68, Quote 45 %, in Ordnung |
| C | 6'000 − 8'500 − 800 − 0 (Budget 900 überzogen mit 1'400) | −3'300, Quote −55 %, ungekappt und richtig |
| D | Mehr Rückerstattungen als Ausgaben (−300), letzter Tag: 6'000 + 300 − 0 − 29.03 | 6'270.97, Quote 105 %, rechnerisch richtig |

**3. Kontostand und Gesamtvermögen**

| Fall | Rechnung | Ergebnis |
|---|---|---|
| A | alles 0 | 0, in Ordnung |
| B | Lohnkonto 2'000 + 5'000 − 1'650 − 300 (Bitcoin) − 500 (Übertrag) = 4'550; Sparkonto 500; 0.01 BTC × 80'000 = 800 | 5'850, in Ordnung |
| C | 500 − 900 | Lohnkonto und Vermögen −400, richtig; in der Aufteilung fehlt die Zeile, FC-105 |
| D | 2'000 + Verkauf 500 − 200 + Rückerstattung 120 = 2'420; 0.02 BTC × 40'000 = 800 | 3'220 ohne Dauerauftrag in Ordnung; mit Dauerauftrag siehe FC-087 |

**4. Noch zu verteilen (Budgetplan, pro Monat)**

| Fall | Rechnung | Ergebnis |
|---|---|---|
| A | nur Lohn 5'000 | 5'000, in Ordnung |
| B | Lohn 5'000 + 13. Monatslohn 416.66 = 5'416.66; − Fixkosten 2'100 − Bitcoin 300 − Rest vom Sparziel (20 % = 1'083.33, minus 300 = 783.33) = 2'233.33; − Budgets 1'200 und 300 | 733.33, in Ordnung |
| C | 5'000 − 3'200 − 300 − (1'500 − 300) = 300; − Budgets 900 | −600, wird als Minus gezeigt, in Ordnung |
| D | Bitcoin 1'200 höher als Ziel 1'000: Rest vom Ziel 0; 5'000 − 2'100 − 1'200 = 1'700; − Budgets 1'000 | 700, in Ordnung |

**5. Bitcoin-Gewinn**

| Fall | Rechnung | Ergebnis |
|---|---|---|
| A | kein Bestand | keine Angabe, in Ordnung |
| B | 0.02 BTC für 1'600, Kurs 90'000: Wert 1'800 | +200, +12.5 %, in Ordnung |
| C | 0.01 BTC für 100: Wert 900 | +800, +800 %, ungekappt und richtig |
| D | Aus B 0.005 BTC für 450 verkauft (Anteil Kaufpreis 400, realisiert +50): 0.015 BTC, bezahlt 1'200, Kurs 70'000, Wert 1'050 | −150, −12.5 %, in Ordnung |
| D2 | alles verkauft | Bestand 0, realisierter Gewinn oder Verlust bleibt stehen, in Ordnung |

### Klartext-Formeln

Was der Code buchstäblich rechnet:

- **Kontostand Lohnkonto:** Startsaldo + alle Bewegungen mit Datum bis heute (Einnahmen plus, Ausgaben und Bitcoin-Käufe minus, Verkäufe plus, Überträge je nach Richtung) − Rest bei Bitpanda, falls ein Dauerauftrag läuft.
- **Rest bei Bitpanda:** Anzahl Überweisungen seit «Ab» × heutiger Monatsbetrag − (Käufe − Verkäufe) seit der ersten Überweisung, mindestens 0.
- **Frei bis zum Lohn:** Lohnkonto − offene Fixkosten bis zum nächsten Lohn − Vorerfasstes bis dahin − reserviertes Geld − (Monats-Sparziel − schon weggelegt, mindestens 0) + erwartete Rückzahlungen, mindestens 0. Schon weggelegt = Bitcoin des Lohnmonats (mit Dauerauftrag das Grössere von Käufen und Monatsbetrag) + Überträge aufs Sparkonto − Rückzüge. Pro Tag: geteilt durch die Tage bis zum Lohn, abgerundet.
- **Gespart (Lohnmonat):** eigene Einnahmen − eigener Anteil der Ausgaben. Rückerstattungen mindern die Ausgaben. Überträge und Bitcoin zählen nicht.
- **Gespart, erwartet:** Gespart bis heute + noch erwartete Einnahmen − offene Fixkosten − Budgetrest. Budgetrest siehe Stresstest 2, gerechnet mit «Rechne mit», wo eingetragen.
- **Sparquote:** Gespart ÷ Einnahmen × 100, auf ganze Prozent gerundet. Ohne Einnahmen keine Angabe.
- **Budgetbalken:** eigene Ausgaben der Kategorie − ihre bezahlten Fixkosten, geteilt durch das Budget. Nur der gezeichnete Balken hört bei 100 % auf, der Betrag nicht.
- **Noch zu verteilen:** Lohn + 13. Monatslohn ÷ 12 + übrige Einnahmen − Fixkosten pro Monat − Bitcoin − (Sparziel − Bitcoin, mindestens 0) − Monatsbudgets − Jahresbudgets ÷ 12.
- **Gespart im Jahr:** Gespart aus den Buchungen der vergangenen Monate + laufender Monat, erwartet + Planwerte der restlichen Monate.
- **Sparprojektion:** heutiges Vermögen + Monat für Monat das geplante Gesparte, ohne Zins, Teuerung und Kursänderung.
- **Gesamtvermögen:** Lohnkonto + Rest bei Bitpanda + Sparkonto + Bitcoin-Menge × letzter Kurs (ohne Kurs: der bezahlte Betrag).
- **Bitcoin-Gewinn:** Menge × Kurs − bezahlter Betrag. Ein Verkauf nimmt den Kaufpreis im Verhältnis zur verkauften Menge weg, der Rest ist realisierter Gewinn.
- **Sparziele:** Sparkonto wird der Reihe nach auf die Ziele verteilt, abzüglich der Zahlungen aus dem jeweiligen Ziel (auch vorerfasster, FC-099).

### Geprüft: kein Fund

Pfade ab `app/src/main/java/ch/privat/budget/`.

**Seitenübergreifender Abgleich**
- «Gespart, erwartet» auf der Übersicht und im Lohnmonat kommen aus derselben Rechnung (`ui/BudgetViewModel.kt`, `ui/screens/SavingsScreen.kt`).
- Gesamtvermögen auf Übersicht, Vermögen und Start der Sparprojektion ist dieselbe Zahl (`ui/screens/OverviewScreen.kt`, `util/Projection.kt`).
- «Kontostand abgleichen» vergleicht mit dem Bankstand ohne den Rest bei Bitpanda (`ui/screens/BalanceDialog.kt`).
- Mitteilungen und Übersicht nutzen dieselbe Liste für Fälliges (`notify/ReminderWorker.kt`, `ui/DueList.kt`).

**Rechnen und Runden**
- Beträge sind durchgehend ganze Rappen. Kommazahlen kommen nur bei Kursen, Prozenten und Zeichnungen vor und werden am Ende gerundet (`util/Money.kt`, `util/Fx.kt`, `util/Btc.kt`).
- Anteile in Prozent ergeben zusammen immer 100 (`util/Shares.kt`). Anteil + Rückzahlung ergibt den Betrag (`util/Share.kt`).
- Teilen durch 0: überall abgefangen, zum Beispiel ohne Einnahmen, ohne Budget und ohne Kaufpreis (`util/MonthReview.kt`, `util/YearReview.kt`, `ui/screens/BitcoinScreen.kt`).
- Aufteilen auf zwei Kategorien: Der Rest geht vollständig auf, kein Rappen fehlt (`ui/screens/EditBookingScreen.kt`).
- Zahlenformat hängt nicht von der Sprache des Handys ab (`util/Money.kt`, `util/Lang.kt`).
- Differenzen von 1 Franken zwischen gerundeten Zeilen und Summe sowie der abgerundete eigene Anteil sind so entschieden.

**Datum und Perioden**
- Monatsende: Eine Fixkost am 31. fällt im Februar auf den 28. oder 29. und danach wieder auf den 31. Jahreswechsel und 29.2.2028 stimmen (`util/Recurring.kt`, `util/FixedSchedule.kt`).
- Sommerzeit: Gerechnet wird mit Kalendertagen, vom 22.3. bis 22.4. sind es 31 Tage (`util/PayPeriod.kt`, `util/Dates.kt`).
- Neue Beträge von Lohn, Fixkosten und Budgets gelten ab ihrem Monat (`util/AmountSteps.kt`, `util/BudgetSteps.kt`). Ausnahme ist der Sparplan, FC-084.
- Kalenderjahr bei Jahresbudget und Jahresrückblick sowie Zwölftel in Budgetplan und Projektion sind so entschieden (`util/YearReview.kt`, `util/BudgetPlan.kt`).

**Kappungen**
- Budget, Sparziel und Monatsziel: Nur der Balken ist bei 100 % begrenzt, Betrag und Prozentzahl nicht (`ui/screens/SavingsScreen.kt`, `ui/screens/Goals.kt`, `util/BudgetStatus.kt`).
- «Frei» wird nie negativ, der Fehlbetrag steht daneben (`util/FreeToSpend.kt`).
- Ausgaben über den Fixkosten einer Kategorie werden nicht unter 0 gerechnet (`util/YearPlan.kt`).
- Zielzeitpunkt der Projektion: Ohne Fortschritt erscheint kein Datum statt eines falschen (`util/Projection.kt`).

**Netto und Gegenbewegung**
- Rückerstattungen mindern Ausgaben, zählen nicht als Einnahme und werden nicht doppelt gezählt (`util/Refund.kt`, `util/Share.kt`).
- Zahlung aus einem Sparziel belastet «Gespart» nicht ein zweites Mal (`util/SavingsAccount.kt`).
- Bitcoin-Teilverkauf: Kaufpreis und realisierter Gewinn stimmen, siehe Stresstest 5 (`util/Btc.kt`).
- Anlässe: Summe über den Zeitraum mit eigenem Anteil (`util/Occasions.kt`).

**Nicht beurteilbar:** Verhalten der laufenden App und der Tests (kein Android-Baukasten vorhanden). Bitpandas eigener Wert wird nur gelesen, seine Rundung liess sich nicht vergleichen.

### Pre-Scan

`AUTO-FUNC-PRESCAN` fehlt im Repository, darum eigene Suche über `app/src/main` (`*.kt`).

| Muster | Treffer | Dateien | Urteil |
|---|---|---|---|
| `coerceAtMost`, `coerceAtLeast`, `coerceIn`, `minOf(`, `maxOf(` | 140 | 33 | Kappungen von Zahlen mit Folgen: FC-080, FC-082, FC-084, FC-086, FC-096; sonst Zeichnung oder gewollte Untergrenze 0 |
| `toDouble`, `toFloat`, `Double`, `roundToInt`, `Math.round`, `roundToLong` | 90 | 22 | Kurse, Prozente, Zeichnung; abweichende Rundung in FC-104 |
| `.format(` | 98 | 28 | eigene Formatierung, kein `String.format` |
| `Locale.` | 1 | 1 | nur Sprachwahl in `Lang.kt`, kein Einfluss auf Beträge |
| `LocalDate.now`, `YearMonth.now` | 92 | 24 | durchgehend Ortszeit; Tageswechsel bei offener App gehört nicht zu diesem Pass |
| `/ 100`, `* 100` | 20 | 13 | Rappen und Prozente, in Ordnung; Überlauf in FC-108 |
| `/ 12` | 9 | 5 | Zwölftel in Budgetplan und Projektion, so entschieden |
| `abs(` | 49 | 19 | Anzeige von Vorzeichen; abgeschnittene Prozente in FC-092 und FC-093 |

### Geprüfte Dateien

- `app/src/main/java/ch/privat/budget/util/AmountSteps.kt`
- `app/src/main/java/ch/privat/budget/util/BookingName.kt`
- `app/src/main/java/ch/privat/budget/util/Btc.kt`
- `app/src/main/java/ch/privat/budget/util/BtcStanding.kt`
- `app/src/main/java/ch/privat/budget/util/BudgetPlan.kt`
- `app/src/main/java/ch/privat/budget/util/BudgetStatus.kt`
- `app/src/main/java/ch/privat/budget/util/BudgetSteps.kt`
- `app/src/main/java/ch/privat/budget/util/Dates.kt`
- `app/src/main/java/ch/privat/budget/util/FixedMonth.kt`
- `app/src/main/java/ch/privat/budget/util/FixedSchedule.kt`
- `app/src/main/java/ch/privat/budget/util/FreeToSpend.kt`
- `app/src/main/java/ch/privat/budget/util/Fx.kt`
- `app/src/main/java/ch/privat/budget/util/Money.kt`
- `app/src/main/java/ch/privat/budget/util/MonthReview.kt`
- `app/src/main/java/ch/privat/budget/util/Occasions.kt`
- `app/src/main/java/ch/privat/budget/util/PayPeriod.kt`
- `app/src/main/java/ch/privat/budget/util/PriceCheck.kt`
- `app/src/main/java/ch/privat/budget/util/Projection.kt`
- `app/src/main/java/ch/privat/budget/util/Recurring.kt`
- `app/src/main/java/ch/privat/budget/util/Refund.kt`
- `app/src/main/java/ch/privat/budget/util/SavingsAccount.kt`
- `app/src/main/java/ch/privat/budget/util/SavingsTarget.kt`
- `app/src/main/java/ch/privat/budget/util/Share.kt`
- `app/src/main/java/ch/privat/budget/util/Shares.kt`
- `app/src/main/java/ch/privat/budget/util/ShopRanking.kt`
- `app/src/main/java/ch/privat/budget/util/YearPlan.kt`
- `app/src/main/java/ch/privat/budget/util/YearReview.kt`
- `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`
- `app/src/main/java/ch/privat/budget/ui/DueList.kt`
- `app/src/main/java/ch/privat/budget/ui/PayAccount.kt`
- `app/src/main/java/ch/privat/budget/ui/components/BookingRow.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/AnalysisScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BalanceDialog.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BitcoinScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BookingFilter.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BookingsScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BtcOpeningDialog.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/Charts.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/CurrencySheets.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/FixedDetailScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/MonthBookings.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/OccasionScreens.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/PlanScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/RepaymentsScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/SavingsAccountScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/YearScreen.kt`
- `app/src/main/java/ch/privat/budget/notify/ReminderScheduler.kt`
- `app/src/main/java/ch/privat/budget/notify/ReminderWorker.kt`
- `app/src/main/java/ch/privat/budget/notify/Reminders.kt`
- `app/src/main/java/ch/privat/budget/data/BitpandaApi.kt`
- `app/src/main/java/ch/privat/budget/data/Entities.kt`
- `app/src/main/java/ch/privat/budget/data/FxService.kt`
- `app/src/main/java/ch/privat/budget/data/PriceService.kt`
- `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/ui/Privacy.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/ui/screens/Common.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/ui/screens/SetupScreen.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/util/Lang.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/data/Daos.kt` (teilweise)

## Pass 2B – Listen, Semantik, Anlegen und Löschen, Eingaben, Sicherung

Alle Beträge und Namen in den Beispielen sind erfunden. Geprüft ist der Code, weder App noch Tests liefen dabei. «[Belegt]» heisst: Der Weg steht so im Code. Rechenformeln, Texte und Übergänge gehören zu anderen Passes.

### Listen und Filter

#### FC-120 – Eine andere Lohn-Kategorie verschiebt alle früheren Lohnmonate
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Semantik
- **Wo:** alle Seiten mit Lohnmonat, «Fällig», `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `salaryCategoryId`, `rememberSalaryCategory`
- **Zitat:** `?: income.firstOrNull { it.name == "Lohn" }?.id`
- **Heute:** Die App kennt immer nur eine Lohn-Kategorie, und sie gilt rückwirkend. Welche es ist, bestimmt die letzte Wahl bei «Fällig: Lohn», sonst der Name. Wer den Lohn einmal unter «Bonus & 13. Monatslohn» bucht, die Kategorie «Lohn» ausblendet oder sie ohne gemerkte Wahl in «Gehalt» umbenennt, ändert damit die Lohn-Kategorie. Alle früheren Löhne zählen dann nicht mehr als Lohn. Beispiel: Lohntag 25., Lohn am 20. gebucht, Einkauf von 180 am 21.: Der Einkauf wechselt in den Vormonat, und ein von Hand erfasster Lohn gilt bei «Fällig» als nicht erfasst. Gibt es keine passende Kategorie mehr, nimmt die App still die erste Einnahmekategorie. Dafür zählt in der App das Alphabet, in der Mitteilung die gespeicherte Reihenfolge; beide können also verschiedene wählen.
- **Soll:** Umbenennen, Ausblenden oder eine einmalige andere Wahl ändert Vergangenes nicht (Regel «Vergangenes kommt immer aus den Buchungen», `CLAUDE.md`; Umbenennen und Ausblenden sind laut `docs/entscheidungen.md` normale Aktionen).
- **Bekannt:** nein

#### FC-121 – Umbenannte Bonus-Kategorie wird nicht mehr erkannt
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Semantik
- **Wo:** «Fällig: 13. Monatslohn», Mein Plan, `app/src/main/java/ch/privat/budget/ui/DueList.kt`, `DueList.compute`; gleich in `BudgetViewModel.kt`, `plan`
- **Zitat:** `val bonusCat = income.firstOrNull { it.name.startsWith("Bonus") }?.id ?: lohnCat`
- **Heute:** Bonus und 13. Monatslohn hängen am Wortanfang «Bonus». Heisst die Kategorie neu «13. Monatslohn und Bonus», schlägt «Fällig» für den 13. die Lohn-Kategorie vor. Ein vorerfasster 13. von 5'000 in der umbenannten Kategorie ersetzt den geplanten nicht mehr und zählt in der Jahresübersicht doppelt.
- **Soll:** Umbenennen ändert nur den Namen (`docs/entscheidungen.md`: Kategorien umbenennen; Zuordnung bei Fixkosten ebenfalls «über die Nummer, nie über den Namen»).
- **Bekannt:** nein

#### FC-122 – Suche nach Kategorie lässt entlastende Rückerstattungen weg
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Listen
- **Wo:** Buchungen, Suche und Filter, `app/src/main/java/ch/privat/budget/ui/screens/BookingFilter.kt`, `BookingFilter.matches`
- **Zitat:** `(categoryIds.isEmpty() || e.categoryId in categoryIds) &&`
- **Heute:** Kleider für 200 gekauft, 80 für die Rücksendung zurück, der Kategorie «Kleider» zugeordnet. Die Kategorie-Seite zeigt zwei Buchungen und 120. Der Filter «Kleider» zeigt eine Buchung und 200, auch bei «Alle» Arten. Der Filter schaut nur auf die eigene Kategorie der Einnahme, die Seiten hinter der Auswertung auch auf die entlastete.
- **Soll:** Dieselbe Kategorie ergibt überall dieselben Buchungen und dieselbe Summe. Rückerstattungen mit Kategorie entlasten diese (`docs/entscheidungen.md`, `refundCategoryId`).
- **Bekannt:** nein

#### FC-123 – In der Suche passen Summe oben und Monatssummen nicht zusammen
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Listen
- **Wo:** Buchungen, Suche und Filter, `app/src/main/java/ch/privat/budget/ui/screens/BookingsScreen.kt`, `sumText`, `monthSums`
- **Zitat:** `val sum = if (f.type == TypeFilter.INCOME) list.sumOf { it.savingsIncome } else`
- **Heute:** Art «Einnahmen», ein Monat mit Lohn 5'000 und Rücksendung 80: Oben steht 5'000, in der einzigen Monatszeile +5'080. Die Rücksendung steht in der Liste, zählt oben aber nicht. Bei «Alle» zählt ein Bitcoin-Kauf oben mit, in Monats- und Tagessumme nicht; bei «Bitcoin» fehlen die Monatssummen ganz.
- **Soll:** Die Monatssummen ergeben zusammen die Summe oben, solange nichts Vorerfasstes dabei ist. Oben gilt schon die Regel «Rückerstattungen sind keine Einnahme» (`docs/entscheidungen.md`, 23.12.2026).
- **Bekannt:** nein

#### FC-124 – Suche mit geschwungenem Tausenderzeichen findet nichts
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Listen
- **Wo:** Buchungen, Suchfeld, `app/src/main/java/ch/privat/budget/ui/screens/BookingsScreen.kt`, `matchesQuery`
- **Zitat:** `val digits = q.replace("'", "").replace(",", ".")`
- **Heute:** «1'234» findet die Buchung über 1'234.50, «1’234» (aus einer E-Rechnung oder von der Tastatur) und «1 234» finden nichts. Im Betragsfeld liest `Money.parse` alle drei Schreibweisen richtig.
- **Soll:** Dieselben Schreibweisen wie beim Erfassen.
- **Bekannt:** nein

#### FC-125 – Auswertung zählt nur Kategorien im Plus
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Listen
- **Wo:** Auswertung, Kopf «Ausgaben» und Rangliste, `app/src/main/java/ch/privat/budget/ui/screens/AnalysisScreen.kt`, `byCategory`
- **Zitat:** `SubFigure(tr("Ausgaben"), money(byCategory.sumOf { it.amount }))`
- **Heute:** Essen 600, dazu 80 für eine Rücksendung aus dem Vormonat (Kategorie «Kleider»): Unter Lohnmonat stehen 520 Ausgaben, in der Auswertung 600. Kategorien mit Minus fallen weg, ebenso jede Rückerstattung ohne Kategorie. Der Wechsel auf «Zahlung an» filtert nochmals anders, die Zeilen dort können deshalb ein anderes Total ergeben als der Kopf. Antippen eines Balkens darunter («Letzte 12 Monate») zeigt für denselben Monat wieder 520.
- **Soll:** «Ausgaben» eines Lohnmonats ist überall dieselbe Zahl. Was entlastet, aber keinen Balken haben kann, ist als eigene Zeile sichtbar.
- **Bekannt:** nein

#### FC-126 – Am selben Tag steht ein neuer Übertrag oder Bitcoin-Kauf zuunterst
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Listen
- **Wo:** «Letzte Bewegungen», Buchungen, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `state` (`ledger`), `buildEntries`
- **Zitat:** `val ledger = (entries + transfers).sortedWith(compareByDescending<Entry> { it.date }.thenByDescending { it.id })`
- **Heute:** Innerhalb eines Tages entscheidet die Nummer. Buchungen, Überträge und Bitcoin haben aber je eine eigene Zählung. Wer 300 Buchungen und 12 Überträge hat, sieht den eben erfassten Übertrag (Nummer 13) unter allen Buchungen des Tages. Am Lohntag mit 6 Buchungen fehlt er in «Letzte Bewegungen» (5 Zeilen) ganz und wirkt wie nicht gespeichert.
- **Soll:** Das zuletzt Erfasste steht innerhalb des Tages oben. Der Zeitpunkt des Erfassens (`createdAt`) ist in allen drei Tabellen gespeichert und ungenutzt.
- **Bekannt:** nein

#### FC-127 – Vorerfasstes am selben Tag steht je nach Seite umgekehrt
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Listen
- **Wo:** Buchungen «Vorerfasst» und «Ab …», Kategorie-Seite, `app/src/main/java/ch/privat/budget/ui/screens/BookingsScreen.kt`, `upcoming`; `MonthBookings.kt`, `later`
- **Zitat:** `val upcoming = shown.filter { it.date > todayDay }.sortedBy { it.date }`
- **Heute:** Zwei Zahlungen für den 5. März, zuerst A, dann B erfasst: Unter Buchungen steht B vor A, auf der Kategorie-Seite A vor B.
- **Soll:** Dieselbe Reihenfolge auf beiden Seiten.
- **Bekannt:** nein

### Semantik

#### FC-128 – Übertrag vom Sparkonto und Bitcoin-Verkauf sehen aus wie Einnahmen
- **Nachweis:** [Wahrscheinlich] · **Prio vorläufig:** P3 · **Kategorie:** Semantik
- **Wo:** «Letzte Bewegungen», Buchungen, Suche, `app/src/main/java/ch/privat/budget/ui/components/BookingRow.kt`, `BookingRow`
- **Zitat:** `val income = e.type == EntryType.INCOME || e.sale || e.incoming`
- **Heute:** 1'000 vom Sparkonto zurückgeholt: Die Zeile zeigt grün «+1'000.00», genau wie der Lohn. Kopf und Tagessumme zählen sie nicht. Umgekehrt steht «Aufs Sparkonto» wie eine Ausgabe da. Ein Entscheid zur Farbe von Überträgen steht nirgends, darum nur «Wahrscheinlich».
- **Soll:** Grün nur für Einnahmen. Überträge sind weder Einnahme noch Ausgabe (`docs/entscheidungen.md`), Rückerstattungen sind aus demselben Grund grau; `docs/ui-standards.md` verlangt feste Farben je Bedeutung.
- **Bekannt:** nein

#### FC-129 – Bitcoin-Startbestand steht wie ein bezahlter Kauf mit Minus
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Semantik
- **Wo:** Bitcoin, «Vor SpendSense», `app/src/main/java/ch/privat/budget/ui/screens/BitcoinScreen.kt`, `BitcoinScreen`
- **Zitat:** `MoveRow(tr("Startbestand"), o.sats, if (o.chfAmount > 0) "-" + money(o.chfAmount, withCurrency = false) else "",`
- **Heute:** Startbestand mit Kaufbetrag 2'000 zeigt «-2'000.00», wie die Käufe darüber, die wirklich vom Lohnkonto abgingen. Vom Lohnkonto ging hier nichts weg.
- **Soll:** Betrag ohne Vorzeichen. «Startbestand wird nicht vom Lohnkonto abgezogen» (`docs/entscheidungen.md`).
- **Bekannt:** nein

#### FC-130 – Anlass sammelt auch Buchungen mit einem längeren Wort
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Semantik
- **Wo:** Anlass, `app/src/main/java/ch/privat/budget/util/Occasions.kt`, `Occasions.matches`
- **Zitat:** `!item.btc && o.covers(item.date) && o.name.isNotBlank() && item.note.contains(o.name.trim(), ignoreCase = true)`
- **Heute:** Anlass «Rom» vom 1. bis 14. Mai: Auch «Romantikhotel» und «Kromer AG» zählen dazu, denn gesucht wird die Buchstabenfolge. Im Fenster steht «jede Buchung mit diesem Wort».
- **Soll:** Nur ganze Wörter, wie es das Fenster sagt.
- **Bekannt:** nein (BL-032 betrifft nur den Hinweistext)

### Anlegen, Bearbeiten, Löschen

#### FC-131 – Buchung mit ausgeblendeter Kategorie wirkt wie ohne Kategorie
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Listen
- **Wo:** Buchung bearbeiten, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `visibleCategories`
- **Zitat:** `val ofKind = categories.filter { it.kind == kind }`
- **Heute:** «Hobby» ausgeblendet, danach eine alte Hobby-Buchung über 45 geöffnet: Keine Kachel ist gewählt, auch unter «Alle» steht «Hobby» nicht. Beim Speichern bleibt die Kategorie erhalten, nach dem Antippen einer anderen lässt sich «Hobby» in der Maske nicht mehr wählen, nur noch alles verwerfen.
- **Soll:** Die Kategorie der Buchung ist immer dabei und gewählt.
- **Bekannt:** nein

#### FC-132 – Favorit bucht weiter in eine ausgeblendete Kategorie
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Listen
- **Wo:** Erfassen, Favoriten, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, Favoriten-Zeile
- **Zitat:** `categoryId = f.categoryId`
- **Heute:** Favorit «Coiffeur 40» in der ausgeblendeten Kategorie «Pflege»: Antippen setzt «Pflege», ohne dass eine Kachel gewählt aussieht. Die neue Buchung landet in einer Kategorie, die man nicht mehr nutzen wollte. Hat der Favorit keine Bezeichnung, heisst er «Ausgabe», und dieses Wort wird als «Zahlung an» übernommen.
- **Soll:** Eine ausgeblendete Kategorie wird für neue Buchungen nicht mehr gewählt; der Favorit lässt sie offen.
- **Bekannt:** nein

#### FC-133 – Zwei Kategorien mit gleichem Namen sind möglich
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Kategorien und Budgets, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `saveCategory`
- **Zitat:** `val n = name.trim()`
- **Heute:** Geprüft wird nur, ob der Name leer ist. Wer «Ferien» ausgeblendet hat und neu anlegt, hat danach zwei «Ferien»: eine mit den alten Buchungen, eine mit dem neuen Budget. Auswertung, Filter und Jahresrückblick zeigen beide getrennt mit gleichem Namen, zusammenführen kann man sie nicht.
- **Soll:** Gleicher Name in derselben Art wird erkannt, bei einer ausgeblendeten wird das Wiedereinblenden angeboten.
- **Bekannt:** nein

#### FC-134 – Ganz bezahltes Sparziel lässt sich «abschliessen» und danach nicht öffnen
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Semantik
- **Wo:** Sparziel bearbeiten, `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt`, `GoalDialog`
- **Zitat:** `FormAction(if (current.closedAt == null) tr("Ziel abschliessen") else tr("Ziel wieder öffnen"),`
- **Heute:** Ziel «Velo» 1'500, ganz bezahlt: Es steht unter «eingelöst», im Fenster heisst die Aktion trotzdem «Ziel abschliessen». Danach steht dort «Ziel wieder öffnen», die Meldung sagt «wieder offen», das Ziel bleibt aber eingelöst, weil es ganz bezahlt ist.
- **Soll:** Bei einem ganz bezahlten Ziel fehlt diese Aktion. Eingelöst ist, was abgeschlossen oder ganz bezahlt ist (`SavingsAccount.closed`).
- **Bekannt:** nein (BL-077 betrifft nur die drei Wörter)

#### FC-135 – Gelöschtes Sparziel zählt im Lohnmonat weiter als weggelegt
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Sparziel löschen ohne Sparkonto, «Frei bis zum Lohn», `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `deleteGoal`
- **Zitat:** `db.goals().delete(id)`
- **Heute:** Sparziel pro Monat 1'000, davon 500 ins Ziel «Velo» gelegt, dann das Ziel gelöscht: Die 500 sind nicht mehr reserviert, gelten aber weiter als weggelegt. «Frei bis zum Lohn» steigt um 500, obwohl nun wieder 1'000 fehlen. «Abheben» macht es richtig und zieht die 500 ab. Mit Sparkonto tritt es nicht auf.
- **Soll:** Löschen wirkt auf den laufenden Lohnmonat wie Abheben.
- **Bekannt:** nein

### Eingaben

#### FC-136 – Negatives «Schon zurückgelegt» wird still zu 0
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Neues Sparziel ohne Sparkonto, `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt`, `GoalDialog`
- **Zitat:** `val saved = if (savedText.isBlank()) 0L else Money.parse(savedText)`
- **Heute:** «-500» gilt als gültig, «Speichern» ist aktiv, gespeichert wird 0. Kein Hinweis.
- **Soll:** Fehler am Feld, wie beim Zielbetrag.
- **Bekannt:** nein (BL-040 nennt dasselbe Muster für Lohn und Reserve, dieses Feld nicht)

### Sicherung und Migration

#### FC-137 – Nach dem Einlesen auf einem neuen Handy erbt ein neues Sparziel alte Zahlungen
- **Nachweis:** [Wahrscheinlich] · **Prio vorläufig:** P2 · **Kategorie:** Daten
- **Wo:** Datensicherung einlesen, `app/src/main/java/ch/privat/budget/data/Backup.kt`, `Backup.import`
- **Zitat:** `goalId = if (it.isNull("goalId")) null else it.getLong("goalId"),`
- **Heute:** Buchungen behalten die Nummer eines gelöschten Sparziels oder einer gelöschten Fixkost. Auf dem alten Handy ist das harmlos, denn die Datenbank vergibt eine Nummer nie zweimal. Auf einem neuen Handy beginnt die Zählung bei der höchsten eingelesenen Nummer. Beispiel: Ziele 1 und 2, das Ziel 3 «Laptop» ist nach einer Zahlung von 1'200 gelöscht. Nach dem Einlesen erhält das neue Ziel «Ferien» über 1'000 die Nummer 3 und steht sofort unter «eingelöst», bezahlt 1'200. Bei Fixkosten erben die neuen genauso alte Zahlungen und Reste in den Einstellungen (`goalDone.`, `amountKept.`). «Wahrscheinlich», weil das Verhalten der Zählung nicht auf einem Gerät geprüft ist.
- **Soll:** Verweise auf nicht vorhandene Ziele und Fixkosten fallen beim Einlesen weg, wie es für Kategorien schon geschieht, oder die Zählung beginnt nach der höchsten je benutzten Nummer. Bezahltes aus einem gelöschten Ziel muss dabei «aus Sparziel bezahlt» bleiben.
- **Bekannt:** nein

#### FC-138 – Warnung «neuere App-Version» kann nie erscheinen
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Daten
- **Wo:** Datensicherung einlesen, `app/src/main/java/ch/privat/budget/data/Backup.kt`, `Backup.FORMAT`
- **Zitat:** `const val FORMAT = 1`
- **Heute:** Die Zahl steht seit der ersten Version auf 1, obwohl seither viele Felder dazukamen. Liest eine ältere App eine neuere Sicherung, prüft sie zwar darauf, sieht aber keinen Unterschied und lässt Unbekanntes still weg, zum Beispiel Überträge: Bei 3'000 auf dem Sparkonto stimmen dann beide Kontostände nicht. Das kommt nur vor, wenn auf einem Gerät noch eine alte APK liegt.
- **Soll:** Die Zahl steigt mit jeder Änderung, die eine ältere App falsch lesen würde.
- **Bekannt:** nein

### Die 15 Hauptlisten in Klartext

| Nr. | Liste | Was steht darin | Reihenfolge, bei Gleichstand | Gruppen, Summe, Zähler | Leer | Urteil |
|---|---|---|---|---|---|---|
| 1 | Letzte Bewegungen | die 5 neusten Buchungen, Überträge und Bitcoin bis heute | Datum neu zuerst, dann Nummer | keine | Block fehlt | FC-126, FC-128 |
| 2 | Fällig | offener Lohn, 13., Fixkosten, Bitcoin-Kauf, nach dem Lohn Sparziele; schon Gebuchtes fällt weg | Datum alt zuerst, Sparziele am Schluss | zuerst 3, «Alle N anzeigen»; «Alle buchen» nur Fixkosten mit Betrag | Block fehlt | FC-120, FC-121 |
| 3 | Buchungen nach Tagen | Kalendermonat, alle Arten; Vorerfasstes oben separat | Tage neu zuerst, dann Nummer; Vorerfasstes alt zuerst | Tagessumme mit eigenem Anteil, ohne Bitcoin und Überträge | «Keine Buchungen im …» | FC-126, FC-127 |
| 4 | Suche und Filter | alle Monate; Art, Zeitraum, Kategorien, Betrag und Text gelten zusammen | wie 3 | Zahl der Treffer, Summe, Monatssummen | «Nichts gefunden» | FC-122 bis FC-124 |
| 5 | «Ab …» | alles nach dem laufenden Kalendermonat | Datum alt zuerst | nach Monat mit Summe, nur Monate mit Inhalt | Seite fehlt | FC-127 |
| 6 | Fixkosten im Lohnmonat | jede Zahlung, die in den Lohnmonat fällt, samt vorerfassten | eigener Anteil gross zuerst, dann ganzer Betrag und Name | «Bezahlt X / Y»; mehrere Erledigte zugeklappt, geänderte bleiben sichtbar | «Planen» mit Mein Plan | kein Fund |
| 7 | Budgets Monat und Jahr | Kategorien mit Budget über 0; ausgeblendete nur mit Ausgaben | Alphabet, ausgeblendete am Schluss | Gesamtzeile ab 2, Monat und Kalenderjahr getrennt | «Noch keine Budgets» mit Knopf | kein Fund |
| 8 | Auswertung | Ausgaben mit Summe über 0, nach Kategorie oder «Zahlung an» | Betrag gross zuerst, sonst Reihenfolge der neusten Buchung | zuerst 10, «Alle N anzeigen»; Total im Kopf | «Keine Ausgaben» | FC-125 |
| 9 | Kategorie | Ausgaben und entlastende Rückerstattungen des Lohnmonats; Späteres in eigenem Block | Datum neu zuerst, Späteres alt zuerst, je dann Nummer | Total im Kopf, 12 Monate mit Durchschnitt ganzer Monate | «Keine Buchungen» | FC-127 |
| 10 | Jahresübersicht | Januar bis Dezember als Lohnmonate; gebucht, geplant, vorerfasst | Monate; Geplantes gross zuerst, Vorerfasstes nach Datum | je Monat Einnahmen, Ausgaben, Gespart; Vergangenes ohne Buchung als Strich | Strich | kein Fund |
| 11 | Rückzahlungen | geteilte Ausgaben bis heute mit offenem Rest | Datum alt zuerst, dann Nummer | Anzahl und offene Summe, gewählte Summe im Knopf | «Keine offenen Rückzahlungen» | kein Fund |
| 12 | Sparkonto | alle Überträge samt vorerfassten, aus Sicht des Sparkontos | Reihenfolge der Datenbank, Datum neu zuerst | Stand heute, Vorerfasstes separat | «Noch keine Überträge» | kein Fund |
| 13 | Bitcoin | Käufe und Verkäufe, Startbestand am Schluss | Datum neu zuerst, dann Nummer | pro Kalenderjahr «Gekauft» ohne Verkäufe | nur Kopf und Startbestand | FC-129 |
| 14 | Sparziele | offen: weder abgeschlossen noch ganz bezahlt; eingelöst zugeklappt | mit Sparkonto frühester Termin zuerst, sonst wie angelegt | «N eingelöst» | «Noch kein Sparziel» | FC-134, FC-137 |
| 15 | Mein Plan | alle Fixkosten, laufende nach Rhythmus, dann «Beendet» | fehlender Termin zuerst, dann nächste Zahlung | Summe je Rhythmus ab 2, Total pro Monat umgerechnet | Beispiele als Text | kein Fund |

### Sicherung: Tabellen und Spalten

Jede Spalte aus `Entities.kt` ist mit Ausgabe und Einlesen in `Backup.kt` verglichen.

| Tabelle | Spalten | Gesichert | Eingelesen | Später dazugekommen, darum freiwillig |
|---|---|---|---|---|
| `accounts` | 6 | alle | alle | Tabelle Pflicht, mindestens ein Konto |
| `categories` | 11 | alle | alle | Budget samt `budgetYearly`, `budgetExpected`, `budgetEarlier`, `icon`, `isRefund` (sonst am Namen erkannt) |
| `bookings` | 17 | alle | alle | Anteil, `refundCategoryId`, Sparziel, Fremdwährung, `fixedId`, `fixedMonth` |
| `repayments` | 4 | alle | alle, ohne Buchung weggelassen | ganze Tabelle |
| `btc_purchases` | 9 | alle | alle | `isOpening`, `isSale` |
| `btc_month_prices` | 3 | alle | alle | ganze Tabelle |
| `fixed_costs` | 13 | alle | alle | Termin, Ende, `standingOrder`, Anteil, `earlier` |
| `settings` | 2 | alle | alle | ganze Tabelle |
| `savings_goals` | 8 | alle | alle | ganze Tabelle, `closedAt` |
| `transfers` | 8 | alle | alle | ganze Tabelle, `bookingId` |
| `favorites` | 6 | alle | alle | ganze Tabelle |

Das Einlesen liest zuerst alles und ersetzt die Daten dann in einem Schritt; bei einem Fehler bleibt der alte Stand. Eine Buchung, ein Kauf oder ein Übertrag ohne Konto bricht ab. Unbekannte Kategorien werden entfernt, unbekannte Ziele und Fixkosten nicht (FC-137). Die Migrationen von 1 bis 22 sind lückenlos eingetragen und ergänzen nur Tabellen und Spalten; ob sie auf dem Gerät durchlaufen, gehört nicht zu diesem Pass.

### Geprüft: kein Fund

- **Löschen und «Rückgängig»:** Buchung samt Rückzahlungen, Übertrag und Geld im Ziel; Übertrag, Bitcoin, Fixkost, Sparziel, Anlass, Favorit kommen mit derselben Nummer zurück. `BudgetViewModel.kt`. Fehlendes «Rückgängig» bei Startbestand und Ausblenden ist bekannt (BL-053), der ungenaue Stand nach «Zurücklegen» auch (BL-052).
- **Übertrag zu einer Zahlung aus einem Sparziel:** Antippen öffnet die Zahlung, nicht den Übertrag, darum können beide nicht auseinanderlaufen. `BudgetApp.kt`, `openEntry`.
- **Fixkost löschen oder beenden:** «Beenden» behält Vergangenes, «Löschen» nicht; das ist so entschieden (27.12.2026). `ProjectionScreen.kt`, `BudgetViewModel.kt`.
- **Rückerstattungs-Schalter gilt rückwirkend:** Folge des Entscheids «Schalter der Einnahmekategorie». `Entities.kt`, `BudgetViewModel.kt`.
- **Ausgaben im Kopf der Buchungen samt Sparziel-Teil:** Die Seite dahinter zeigt den Teil als eigene Zeile. `MonthBookings.kt`, `BookingsScreen.kt`.
- **Beträge lesen:** leer, nur Leerzeichen, Komma, Punkt, `1'000`, `1’000`, `1 000`, «CHF 12» richtig; Emoji, drei Nachkommastellen und `1.234,50` ergeben einen Fehler am Feld statt einer falschen Zahl. Überlange Zahlen siehe Pass 2A. `Money.kt`, `Btc.kt`.
- **Namen:** Leerzeichen am Rand fallen weg, leere Namen werden abgelehnt, bei Buchungen genügt eines der beiden Felder. Umbruch und Tabulator in Anlässen werden ersetzt. Sehr lange Namen sind erlaubt und werden in Listen gekürzt. `BookingName.kt`, `Occasions.kt`, `EditBookingScreen.kt`, `CategoriesScreen.kt`.
- **Passwort der Sicherung:** Falsches Passwort fragt neu, eine beschädigte Datei ergibt eine Meldung, der Datenbestand bleibt. `BackupCrypto.kt`, `BackupPassword.kt`. Wiederherstellen ohne Passwort: BL-048.
- **Automatische Sicherung:** zuerst schreiben, dann aufräumen, höchstens 8, halbe Dateien werden entfernt. `AutoBackupFolder.kt`.
- **Beschädigte Werte in einer Sicherung** (ungültiger Monat oder Kauftag): bekannt als BL-006, nicht nochmals vergeben.
- **Zusammenfassung nach dem Einlesen nennt nicht alles:** bekannt als BL-063.
- **Doppeltes Speichern bei schnellem Tippen:** bekannt als BL-009.

### Pre-Scan

`AUTO-FUNC-PRESCAN` fehlt im Repository, darum eigene Suche über `app/src/main/java/ch/privat/budget`. Treffer sind Zeilen, ohne `util/Texts.kt`.

| Muster | Treffer | Urteil |
|---|---|---|
| `sortedBy`, `sortedWith`, `sortedByDescending` | 43 in 30 Dateien | Reihenfolgen einzeln geprüft: FC-126, FC-127 |
| `ORDER BY` | 22 in 1 Datei | feste Reihenfolge in allen Abfragen für Listen |
| `.take(` | 18 in 13 Dateien | gekürzte Listen haben «Alle N anzeigen» oder sind so entschieden (5 Zeilen) |
| `archived` | 25 in 8 Dateien | ausgeblendete Kategorien: FC-120, FC-131 bis FC-133 |
| `name == "`, `startsWith("Bonus` | 5 in 2 Dateien | Erkennung am Namen: FC-120, FC-121 |
| `Money.parse(` | 33 in 13 Dateien | Prüfung auf Vorzeichen fehlt in FC-136, sonst BL-040 |
| `.replace("'"` | 6 in 4 Dateien | eigene Behandlung von Tausenderzeichen: FC-124 |
| `amount > 0 }` | 8 in 7 Dateien | weggelassene Minusbeträge: FC-125 |
| `.delete(` | 15 in 1 Datei | Folgen und «Rückgängig» geprüft: FC-135 |

### Geprüfte Dateien

- `app/src/main/java/ch/privat/budget/data/AppDatabase.kt`
- `app/src/main/java/ch/privat/budget/data/AutoBackupFolder.kt`
- `app/src/main/java/ch/privat/budget/data/Backup.kt`
- `app/src/main/java/ch/privat/budget/data/BackupCrypto.kt`
- `app/src/main/java/ch/privat/budget/data/Daos.kt`
- `app/src/main/java/ch/privat/budget/data/Entities.kt`
- `app/src/main/java/ch/privat/budget/notify/ReminderWorker.kt`
- `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`
- `app/src/main/java/ch/privat/budget/ui/DueList.kt`
- `app/src/main/java/ch/privat/budget/ui/components/BookingRow.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/AnalysisScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BackupPassword.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BalanceDialog.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BitcoinScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BookingFilter.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BookingsScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BtcOpeningDialog.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/CurrencySheets.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/FixedDetailScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/MonthBookings.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/OccasionScreens.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/PlanScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/RepaymentsScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/SavingsAccountScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt`
- `app/src/main/java/ch/privat/budget/util/AmountSteps.kt`
- `app/src/main/java/ch/privat/budget/util/BookingName.kt`
- `app/src/main/java/ch/privat/budget/util/Btc.kt`
- `app/src/main/java/ch/privat/budget/util/BudgetSteps.kt`
- `app/src/main/java/ch/privat/budget/util/Dates.kt`
- `app/src/main/java/ch/privat/budget/util/FixedMonth.kt`
- `app/src/main/java/ch/privat/budget/util/Fx.kt`
- `app/src/main/java/ch/privat/budget/util/Lang.kt`
- `app/src/main/java/ch/privat/budget/util/Money.kt`
- `app/src/main/java/ch/privat/budget/util/MonthReview.kt`
- `app/src/main/java/ch/privat/budget/util/NoteSuggest.kt`
- `app/src/main/java/ch/privat/budget/util/Occasions.kt`
- `app/src/main/java/ch/privat/budget/util/PayPeriod.kt`
- `app/src/main/java/ch/privat/budget/util/Recurring.kt`
- `app/src/main/java/ch/privat/budget/util/Refund.kt`
- `app/src/main/java/ch/privat/budget/util/SavingsAccount.kt`
- `app/src/main/java/ch/privat/budget/util/Share.kt`
- `app/src/main/java/ch/privat/budget/util/ShopRanking.kt`
- `app/src/main/java/ch/privat/budget/util/YearPlan.kt`
- `app/src/main/java/ch/privat/budget/util/YearReview.kt`
- `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/ui/PayAccount.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/ui/components/Form.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/ui/components/SwipeBookingRow.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/ui/screens/Charts.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/ui/screens/Common.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/ui/screens/YearScreen.kt` (teilweise)

## Pass 3 – Texte, Begriffe, Meldungen, Sprachen

Geprüft ist jede Zeile in `util/Texts.kt` auf Deutsch, Englisch und Spanisch, dazu der Code, der die Behauptungen ausführt. Alle Beträge in den Beispielen sind erfunden.

### 3.1 Text gegen Code

#### FC-139 – Jahresbudget: «Zusätzlich zu den Fixkosten» stimmt nicht
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Wording
- **Wo:** Budgets, Fenster einer Kategorie, `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt`, `CategoryDialog`
- **Zitat:** `fixedPerMonth > 0 -> Text(tr("Zusätzlich zu den Fixkosten von {0} / Mt."`
- **Heute:** Der Zweig für Fixkosten steht vor dem Zweig für Jahresbudgets. Beispiel: Kategorie «Versicherungen» mit CHF 100 Fixkosten pro Monat und CHF 3'000 Jahresbudget. Der Text sagt, die 3'000 kämen zu den Fixkosten hinzu. Gerechnet wird umgekehrt: Drei Zeilen weiter unten zieht die Restanzeige die Fixkosten vom Zwölftel ab (250 − 100 = 150). Der passende Hinweis «Gilt vom 1. Januar bis 31. Dezember» fehlt dann ganz.
- **Soll:** Beim Jahresbudget steht, dass die Fixkosten darin enthalten sind, samt Zeitraum (Kommentar zu `budgetMap` in `BudgetViewModel.kt`, Yannic 23.12.2026: «Ein Jahresbudget umfasst alle Ausgaben der Kategorie, auch die Fixkosten»).
- **Bekannt:** nein

#### FC-140 – Mein Plan: Erklärung zu Kategorien mit Fixkost ist überholt
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Wording
- **Wo:** Mein Plan, «So wird gerechnet», `app/src/main/java/ch/privat/budget/ui/screens/PlanScreen.kt`, `PlanScreen`
- **Zitat:** `Ausgaben in Kategorien mit Fixkost zählen nicht noch einmal als übrige Ausgaben.`
- **Heute:** Der Satz sagt, in einer Kategorie mit Fixkost zähle nichts als übrige Ausgabe. `budgetMap` nimmt das Monatsbudget einer solchen Kategorie aber ganz dazu. Beispiel: «Verkehr» mit Abo CHF 80 als Fixkost und CHF 100 Budget für Benzin: Der Plan rechnet mit 180, nach dem Text wären es 80.
- **Soll:** Text wie die Regel: Budgets gelten für alles über den Fixkosten der Kategorie (CLAUDE.md, Rechenregeln).
- **Bekannt:** nein

#### FC-141 – Sparprojektion: gleiche überholte Erklärung zu Kategorien mit Fixkost
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Wording
- **Wo:** Sparprojektion, «So wird gerechnet», `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `ProjectionScreen`
- **Zitat:** `Ausgaben in Kategorien, die einer Fixkost zugeordnet sind`
- **Heute:** Auch hier heisst es, solche Ausgaben zählten nicht noch einmal als übrige Ausgaben. Die Projektion nutzt `plan.variable`, also die Summe der Budgets samt dem Budget in Kategorien mit Fixkost. Beispiel wie beim Fund davor: 180 statt der 80, die der Text erwarten lässt.
- **Soll:** Gleicher, richtiger Satz wie in Mein Plan (CLAUDE.md, Rechenregeln).
- **Bekannt:** nein

#### FC-142 – «Alle Sicherungen sind verschlüsselt» gilt nicht für ältere Dateien
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Wording
- **Wo:** Einstellungen, Mit Passwort schützen, `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt`, `SettingsScreen`
- **Zitat:** `if (passwordOn) tr("Alle Sicherungen sind verschlüsselt.")`
- **Heute:** Nach dem Festlegen des Passworts schreibt `setBackupPassword` eine neue automatische Sicherung, sofern ein Ordner gewählt ist. `AutoBackupStore.save` ersetzt nur die Datei vom selben Tag. Bis zu 7 ältere automatische Dateien und alle von Hand gespeicherten bleiben ohne Passwort lesbar. Beispiel: 7 Wochensicherungen liegen offen im Ordner, die App meldet «Alle Sicherungen sind verschlüsselt».
- **Soll:** Nur neue Sicherungen versprechen und auf ältere hinweisen. Beim Ausschalten macht es die App schon richtig («Neue Sicherungen sind unverschlüsselt …»).
- **Bekannt:** BL-064 / D-12

#### FC-143 – Passwort ändern: kein Hinweis, dass ältere Sicherungen das alte Passwort brauchen
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Wording
- **Wo:** Einstellungen, Passwort ändern, `app/src/main/java/ch/privat/budget/ui/screens/BackupPassword.kt`, `SetBackupPasswordDialog`
- **Zitat:** `tr("Alle Sicherungen werden verschlüsselt, auch die automatischen."),`
- **Heute:** «Passwort ändern» öffnet dasselbe Fenster wie das erste Festlegen. Dass Dateien von vorher weiterhin das alte Passwort verlangen, steht nur beim Ausschalten. Wer das alte Passwort nach dem Ändern wegwirft, kann die bisherigen Sicherungen nicht mehr öffnen.
- **Soll:** Derselbe Hinweis wie beim Ausschalten: «Ältere brauchen weiterhin das alte Passwort.» (Playbook 3.3, Folge nennen).
- **Bekannt:** nein

#### FC-144 – Warnung «zählen doppelt, sobald du sie auch buchst» ist meist falsch
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Mein Plan, Fixkosten, `app/src/main/java/ch/privat/budget/ui/screens/PlanScreen.kt`, `PlanScreen`
- **Zitat:** `tr("Fixkosten ohne Kategorie zählen doppelt, sobald du sie auch buchst."),`
- **Heute:** Eine Buchung aus «Fällig» trägt die Nummer der Fixkost (`fixedId`) und gilt als deren Zahlung. Auch eine von Hand erfasste mit gleichem Namen und höchstens 10 % Unterschied wird in `FixedMonth.fits` ohne Kategorie erkannt. Beispiel: «Verein» CHF 50 ohne Kategorie, unter «Fällig» gebucht: Sie zählt einmal. Doppelt zählt nur eine Buchung, die die App nicht zuordnen kann.
- **Soll:** Den Fall nennen, in dem es wirklich doppelt zählt, z. B. «werden nur am Namen erkannt».
- **Bekannt:** nein

#### FC-145 – Startbestand: «Wird für Gewinn/Verlust verwendet» steht auch bei CHF 0.00
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Bitcoin-Startbestand, `app/src/main/java/ch/privat/budget/ui/screens/BtcOpeningDialog.kt`, `BtcOpeningDialog`
- **Zitat:** `else -> tr("Wird für Gewinn/Verlust verwendet")`
- **Heute:** Wer in der Einrichtung den bezahlten Betrag leer lässt, speichert 0. Das Fenster zeigt später «0.00» und darunter diesen Satz. `Btc.position` behandelt einen Betrag von 0 aber als unbekannt: Die Menge zählt weder beim Ø Kaufkurs noch beim Gewinn.
- **Soll:** Bei 0 sagen, dass der Startbestand nicht zum Gewinn zählt (E: «Startbestand ohne Kaufbetrag zählt weder beim Kurs noch beim Gewinn»).
- **Bekannt:** BL-041 / S-15

#### FC-146 – Startbestand: «Ohne aktuellen Kurs …» erscheint, obwohl der Kurs da ist
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Bitcoin-Startbestand, `app/src/main/java/ch/privat/budget/ui/screens/BtcOpeningDialog.kt`, `BtcOpeningDialog`
- **Zitat:** `chf == null -> tr("Ohne aktuellen Kurs bitte den bezahlten Betrag eintragen")`
- **Heute:** `fallback` ist auch dann leer, wenn nur die Menge noch fehlt. Beim Öffnen eines neuen Startbestands steht darum sofort, es gebe keinen aktuellen Kurs, auch wenn er gerade geladen wurde. Nach dem Eintippen der Menge wechselt der Text.
- **Soll:** Den Hinweis nur zeigen, wenn wirklich kein Kurs vorhanden ist (`priceRappenPerBtc == null`).
- **Bekannt:** nein

#### FC-147 – «Bis zum Lohn nichts geplant» neben einer erwarteten Rückzahlung
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Übersicht, Rechnung bis zum Lohn, `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`, `FreeDetails`
- **Zitat:** `f.fixedCount == 0 && f.reserved == 0L && f.plannedCount == 0 && f.saveMissing == 0L`
- **Heute:** Die Bedingung prüft `f.refund` nicht. Sind alle Fixkosten bezahlt und fehlt noch der fremde Anteil an der Miete, steht «Rückzahlung erwartet +750.00» in der Rechnung und direkt darunter «Bis zum Lohn nichts geplant.»
- **Soll:** Der Satz erscheint nur, wenn die Rechnung ausser dem Kontostand keine Zeile hat.
- **Bekannt:** nein

#### FC-148 – Jahresrückblick: «erfasst ab …» kann den falschen Monat nennen
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Übersicht, Jahresrückblick, `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`, `YearReviewCard`
- **Zitat:** `java.time.YearMonth.of(r.year, 13 - r.months)`
- **Heute:** `r.months` zählt die Monate mit Buchungen (`YearReview.compute`), nicht den ersten Monat. Beispiel: von Januar an gebucht, nur im Juli nichts. Das ergibt 11 Monate, und die Karte sagt «erfasst ab Februar».
- **Soll:** Den Monat der ersten Buchung im Jahr nennen.
- **Bekannt:** nein

#### FC-149 – Bitpanda-Schlüssel: «Umrechnung in CHF: CoinGecko» ist geraten
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Einstellungen, Bitpanda-Schlüssel, `app/src/main/java/ch/privat/budget/ui/screens/BitpandaKeyDialog.kt`, `BitpandaKeyDialog`
- **Zitat:** `KeyRow(tr("Umrechnung in CHF"), if (ok.direct) "Bitpanda" else "CoinGecko")`
- **Heute:** `PriceService.chfPerEur` nimmt zuerst CoinGecko, sonst Kraken, sonst den letzten Wert bis 7 Tage. Die Anzeige sagt in allen drei Fällen «CoinGecko».
- **Soll:** Die wirklich benutzte Quelle nennen, bei einem gespeicherten Wert mit Datum (E, Bitpanda-Schlüssel: gleiche Reihenfolge der Quellen).
- **Bekannt:** nein

#### FC-150 – «Schnitt deiner letzten 3 Lohnmonate» auch bei weniger Monaten
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Mein Plan, Lohn, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `SalaryDialog`
- **Zitat:** `tr("Schnitt deiner letzten 3 Lohnmonate: {0}. Gut, wenn dein Lohn schwankt."`
- **Heute:** `averageSalary` nimmt bis zu 3 Monate. Ist erst ein Lohn von CHF 5'200 gebucht, steht «Schnitt deiner letzten 3 Lohnmonate: CHF 5'200.00».
- **Soll:** Die wirkliche Anzahl nennen, mit eigener Form für einen Monat.
- **Bekannt:** nein

#### FC-151 – «Gerechnet wird mit» verschweigt den 13. Monatslohn
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Sparprojektion, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `ProjectionScreen`
- **Zitat:** `SectionLabel(tr("Gerechnet wird mit"))`
- **Heute:** Die Karte listet Monatslohn, Bonus, Fixkosten, übrige Ausgaben und Sparplan. Der 13. Monatslohn fehlt, obwohl er in der Planung zählt. Beispiel: Lohn 5'000 mit 13. Monatslohn: Im Jahr fliessen 5'000 mehr ein, als die Karte erklärt.
- **Soll:** Eigene Zeile wie beim Bonus, wenn er eingeschaltet ist.
- **Bekannt:** nein

#### FC-152 – Mitteilung kündigt den Monatsrückblick an, die App zeigt den Jahresrückblick
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Semantik
- **Wo:** Mitteilung im Januar, `app/src/main/java/ch/privat/budget/notify/ReminderWorker.kt`, `ReminderWorker`
- **Zitat:** `val review = hadMonth && pay.start(cur).plusDays(1) == today && dismissed != prev.toString()`
- **Heute:** Die App zeigt im Januar zuerst den Jahresrückblick und hält den Monatsrückblick zurück, bis jener erledigt ist (`review` in `BudgetViewModel.kt`, `yr != null`). Die Mitteilung prüft das nicht. Lohn am 25. Januar, Jahresrückblick noch offen: Am 26. meldet das Handy «Der Monatsrückblick ist bereit.», auf der Übersicht steht er nicht.
- **Soll:** Die Mitteilung kommt nur, wenn die Karte auch erscheint, oder nennt den Jahresrückblick.
- **Bekannt:** nein

### 3.2 Begriffe

#### FC-153 – Sparbetrag pro Monat heisst auch «Monats-Sparziel»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Übersicht, Rechnung bis zum Lohn, `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`, `FreeDetails`
- **Zitat:** `CalcLine(tr("Monats-Sparziel, noch offen")`
- **Heute:** In Mein Plan heisst derselbe Wert «Sparziel pro Monat», unter Budgets und hier «Monats-Sparziel», in den Rückblicken nur «Sparziel». Daneben gibt es «Sparziele» wie «Ferien», die etwas anderes sind.
- **Soll:** Überall «Sparziel pro Monat» (Vorschlag in BL-078).
- **Bekannt:** BL-078 / C-41 bis C-44

#### FC-154 – Ende eines Sparziels: «abgeschlossen» und «Eingelöst» für dasselbe
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Sparziele, `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt`, `GoalState`
- **Zitat:** `closed -> tr("Eingelöst")`
- **Heute:** Der Knopf heisst «Ziel abschliessen», die Meldung sagt «abgeschlossen», danach steht am Ziel «Eingelöst» mit vollem Balken. Das gilt auch, wenn nichts daraus bezahlt wurde, z. B. ein Velo für CHF 1'200, das man nicht mehr will.
- **Soll:** Ein Wort für Knopf, Meldung und Stand. Dokumentierter Status ist «eingelöst» (Steckbrief 9).
- **Bekannt:** BL-077 / C-37 bis C-40

#### FC-155 – Gleiche Zahl heisst «Vermögen» und «Gesamtvermögen»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Übersicht, Kopf, `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`, `OverviewScreen`
- **Zitat:** `HeaderLink(tr("Vermögen"), fmt(state.netWorth), tr("Zu Vermögen"), onOpenWealth)`
- **Heute:** Mit Lohntag steht `netWorth` im Kopf als «Vermögen», ohne Lohntag dieselbe Zahl als «Gesamtvermögen», ebenso unter Vermögen. In der Jahresübersicht heisst die Grösse «Vermögen mit Bitcoin».
- **Soll:** «Gesamtvermögen» für die Zahl, «Vermögen» nur für den Bereich (Steckbrief 2).
- **Bekannt:** nein

#### FC-156 – «Trag» und «Trage» für denselben Hinweis
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Mein Plan, `app/src/main/java/ch/privat/budget/ui/screens/PlanScreen.kt`, `PlanScreen`
- **Zitat:** `Text(tr("Trag zuerst deinen Monatslohn ein")`
- **Heute:** Mein Plan schreibt «Trag zuerst deinen Monatslohn ein», die Sparprojektion «Trage zuerst deinen Monatslohn ein».
- **Soll:** Eine Form für beide Seiten.
- **Bekannt:** BL-079

#### FC-157 – «13. Lohn» neben «13. Monatslohn»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Mein Plan, Zeile Lohn, `app/src/main/java/ch/privat/budget/ui/screens/PlanScreen.kt`, `PlanScreen`
- **Zitat:** `if (plan.salary13) tr("13. Lohn im {0}{1}"`
- **Heute:** Die Zeile sagt «13. Lohn im Dezember», das Fenster dahinter und «Fällig» sagen «13. Monatslohn».
- **Soll:** Überall «13. Monatslohn» (CLAUDE.md, Rechenregeln).
- **Bekannt:** BL-079

#### FC-158 – «laut Bank» neben «laut Bank-App»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Sparkonto abgleichen, `app/src/main/java/ch/privat/budget/ui/screens/SavingsAccountScreen.kt`, `SavingsBalanceSheet`
- **Zitat:** `tr("Stand heute laut Bank")`
- **Heute:** Beim Sparkonto heisst das Feld «Stand heute laut Bank», beim Lohnkonto steht für dieselbe Eingabe «Stand laut Bank-App heute.»
- **Soll:** Gleiche Worte in beiden Fenstern.
- **Bekannt:** BL-079

#### FC-159 – Vorlesetext sagt noch «Zum Monat»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Übersicht, Pfeil neben «gespart», `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`, `OverviewScreen`
- **Zitat:** `contentDescription = tr("Zum Monat")`
- **Heute:** Der Bereich heisst «Lohnmonat», der Vorlesetext des Pfeils nennt den alten Namen.
- **Soll:** «Zum Lohnmonat» (CLAUDE.md, Design: Lohnmonat, früher «Monat»).
- **Bekannt:** BL-086

#### FC-160 – Suche spricht von «Bezeichnung», ein Feld dieses Namens gibt es bei Ausgaben nicht
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Buchungen, Suchen, `app/src/main/java/ch/privat/budget/ui/screens/BookingsScreen.kt`, `BookingsScreen`
- **Zitat:** `HeaderSearchField(query, tr("Bezeichnung oder Betrag"))`
- **Heute:** Beim Erfassen von Ausgaben heissen die Felder «Zahlung an» und «Wofür».
- **Soll:** Die heutigen Feldnamen verwenden (CLAUDE.md, Erfassen).
- **Bekannt:** BL-032

#### FC-161 – Anlass: Hilfetext verweist auf die «Bezeichnung»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Anlass bearbeiten, `app/src/main/java/ch/privat/budget/ui/screens/OccasionScreens.kt`, `OccasionSheet`
- **Zitat:** `tr("Gehört zu jeder Buchung mit diesem Wort in der Bezeichnung")`
- **Heute:** Wer eine Ausgabe für «Sardinien» erfasst, findet kein Feld «Bezeichnung» und muss raten, ob das Wort unter «Zahlung an» oder «Wofür» gehört. Beides geht.
- **Soll:** Die heutigen Feldnamen nennen (CLAUDE.md, Erfassen).
- **Bekannt:** BL-032

#### FC-162 – Anlass ohne Buchungen: gleicher alter Feldname
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Anlass, leere Seite, `app/src/main/java/ch/privat/budget/ui/screens/OccasionScreens.kt`, `OccasionScreen`
- **Zitat:** `tr("Bezeichnung mit «{0}» im Zeitraum", occasion.name)`
- **Heute:** Die leere Seite sagt «Bezeichnung mit «Sardinien» im Zeitraum». Das Feld gibt es bei Ausgaben nicht, und der Satz sagt nicht, was zu tun ist.
- **Soll:** Ganzer Satz mit den heutigen Feldnamen.
- **Bekannt:** BL-032

#### FC-163 – «Ohne Bezeichnung» in Auswertung und Liste
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Auswertung, Zahlung an, `app/src/main/java/ch/privat/budget/ui/screens/AnalysisScreen.kt`, `AnalysisScreen`
- **Zitat:** `it.name.ifEmpty { tr("Ohne Bezeichnung") }`
- **Heute:** Der Umschalter heisst «Zahlung an», der Sammelposten darunter «Ohne Bezeichnung». Die Liste dahinter trägt denselben alten Titel (`BookingsPart.title`).
- **Soll:** «Ohne Zahlung an» oder ein anderer Ausdruck mit dem heutigen Feldnamen.
- **Bekannt:** BL-032

#### FC-164 – Link sagt «Geschäft», die Seite sagt «Zahlung an»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Lohnmonat, Auswertung, `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt`, `SavingsScreen`
- **Zitat:** `PlanLink(tr("Auswertung"), tr("Nach Kategorie oder Geschäft"), null)`
- **Heute:** Der Link verspricht «Nach Kategorie oder Geschäft», auf der Seite steht «Kategorie» und «Zahlung an».
- **Soll:** Gleicher Ausdruck an beiden Orten.
- **Bekannt:** BL-032

### 3.3 Fehler- und Hinweistexte

#### FC-165 – Sicherung einlesen: technische Meldung auf Englisch
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Wording
- **Wo:** Einstellungen, Sicherung wiederherstellen, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `importFrom`
- **Zitat:** `BackupResult.Failed(tr("Einlesen fehlgeschlagen: {0}", e.message ?: tr("unbekannter Fehler")))`
- **Heute:** Jede unerwartete Ausnahme landet im Wortlaut auf dem Bildschirm. Fehlt in der Datei der Teil «accounts», wirft `getJSONArray` in `Backup.kt` eine JSONException: «Einlesen fehlgeschlagen: No value for accounts». Dieselbe Zeile steht in `importWithPassword`.
- **Soll:** Verständlicher Satz, was mit der Datei nicht stimmt und dass die bisherigen Daten bleiben (Playbook 3.3).
- **Bekannt:** BL-062

#### FC-166 – Sicherung speichern: technische Meldung des Systems
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Einstellungen, Jetzt sichern, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `exportTo`
- **Zitat:** `BackupResult.Failed(tr("Speichern fehlgeschlagen: {0}", e.message ?: tr("unbekannter Fehler")))`
- **Heute:** Auch hier steht der Wortlaut der Ausnahme da, z. B. bei vollem Speicher oder fehlender Berechtigung ein englischer Satz von Android.
- **Soll:** Ursache in Alltagssprache und was zu tun ist, z. B. «Wähle einen anderen Ort».
- **Bekannt:** nein, BL-062 betrifft nur das Einlesen

#### FC-167 – Automatische Sicherung: jede Ursache heisst «Ordner nicht mehr erreichbar»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Einstellungen, Automatisch sichern, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `autoBackupIfDue`
- **Zitat:** `tr("Der Ordner ist nicht mehr erreichbar. Bitte wähle ihn neu.")`
- **Heute:** Der Text steht für jede Ausnahme ausser dem verlorenen Passwort-Schlüssel, auch bei vollem Speicher. Ordner neu wählen hilft dann nicht.
- **Soll:** Nur bei fehlendem Zugriff so melden, sonst die wirkliche Ursache.
- **Bekannt:** BL-050 / S-17

#### FC-168 – Bitpanda: Fehlermeldung mit HTTP-Code
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Einstellungen, Bitpanda-Schlüssel, `app/src/main/java/ch/privat/budget/data/PriceService.kt`, `checkKey`
- **Zitat:** `tr("Bitpanda antwortet nicht richtig (Fehler {0})", e.code)`
- **Heute:** Bei einer Störung steht «Bitpanda antwortet nicht richtig (Fehler 503)». Die Zahl hilft im Alltag nicht, und es fehlt, was zu tun ist.
- **Soll:** Ohne Code, dafür «Versuche es später nochmals», wie bei der Meldung zum Euro-Kurs.
- **Bekannt:** nein

#### FC-169 – Gescheiterte Wiederherstellung verweist für die Einrichtung auf den falschen Ort
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Ersteinrichtung, Sicherung wiederherstellen, `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt`, `BudgetApp`
- **Zitat:** `Die Einrichtung findest du danach unter Zahnrad → Sicherung wiederherstellen.`
- **Heute:** Die Einrichtung ist dann schon beendet und lässt sich nirgends mehr öffnen. Unter dem Zahnrad liegt nur das erneute Einlesen, Lohn und Startwerte stehen an anderen Orten.
- **Soll:** Sagen, wo man die Sicherung nochmals einliest und wo man Startwerte und Lohn einträgt.
- **Bekannt:** BL-049 / C-28

#### FC-170 – Buchung: Anteil leer oder unlesbar meldet «muss kleiner als der Betrag sein»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Buchung, Kosten teilen, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `EditBookingScreen`
- **Zitat:** `else if (!shareOk) Text(tr("Anteil muss kleiner als der Betrag sein")`
- **Heute:** `shareOk` ist auch falsch, wenn das Feld leer ist. Bei CHF 80.00 und gelöschtem Anteil steht der Satz sofort da, obwohl nichts zu gross ist.
- **Soll:** «Anteil fehlt» bei leerem Feld, «Ungültiger Betrag» bei Unlesbarem.
- **Bekannt:** nein

#### FC-171 – Fixkost: falscher Anteil ohne jeden Text
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Fixkost bearbeiten, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `FixedCostScreen`
- **Zitat:** `if (sharing) ShareInput(shareText, shareChf, error = !shareOk`
- **Heute:** Bei 150 % oder einem Anteil über dem Betrag färbt sich das Feld rot, und «Speichern» macht nichts ausser einer Vibration. `ShareInput` zeigt keinen Text, die Buchung dagegen schon.
- **Soll:** Kurzer Text unter dem Feld wie bei der Buchung.
- **Bekannt:** nein

#### FC-172 – Aufteilen: Unlesbares meldet «Muss kleiner als der Betrag sein»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Buchung, Einkauf aufteilen, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `EditBookingScreen`
- **Zitat:** `splitText.isNotBlank() && amount != null && splitAmount == null -> tr("Muss kleiner als der Betrag sein")`
- **Heute:** Auch bei «0» oder «12..5» kommt dieser Satz, obwohl 0 kleiner als der Betrag ist.
- **Soll:** «Ungültiger Betrag» bei Unlesbarem oder 0.
- **Bekannt:** nein

#### FC-173 – Buchung: Unlesbarer Betrag heisst «Betrag fehlt»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Buchung erfassen, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `EditBookingScreen`
- **Zitat:** `if (typed != null) tr("CHF-Betrag fehlt") else tr("Betrag fehlt"),`
- **Heute:** Nach «Speichern» mit «12.50.3» steht «Betrag fehlt», obwohl etwas im Feld steht.
- **Soll:** «Ungültiger Betrag», wie in den anderen Fenstern.
- **Bekannt:** BL-082

#### FC-174 – Fixkost: Unlesbarer Betrag heisst «Betrag fehlt»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Fixkost bearbeiten, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `FixedCostScreen`
- **Zitat:** `error = if (tried && amount == null) tr("Betrag fehlt") else null,`
- **Heute:** Gleich wie bei der Buchung: Auch «0» oder «12..5» gilt als fehlend.
- **Soll:** «Ungültiger Betrag», wenn etwas im Feld steht.
- **Bekannt:** nein, BL-082 nennt nur die Buchung

### 3.4 Sprachen, Mehrzahl und Formate

#### FC-175 – Rhythmus der Fixkost bleibt in Englisch und Spanisch deutsch
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Wording
- **Wo:** Fixkost bearbeiten, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `FixedCostScreen`
- **Zitat:** `label = { Text(label.replaceFirstChar { it.uppercase() }, softWrap = false) }`
- **Heute:** `label` kommt aus `trKey("monatlich")`, das nur markiert und den deutschen Text zurückgibt. Auf Englisch stehen die Knöpfe «Monatlich», «Vierteljährlich», «Halbjährlich», «Jährlich» in einer sonst englischen Maske. `LangTest` merkt es nicht, weil die Zeilen in `Texts.kt` vorhanden sind.
- **Soll:** `tr(label)` wie in `intervalName` (CLAUDE.md, Sprachen).
- **Bekannt:** nein

#### FC-176 – Bitpanda-Schlüssel heisst «Spanner» und «Llave de tuercas»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Wording
- **Wo:** Einstellungen, Bitpanda-Schlüssel, `app/src/main/java/ch/privat/budget/ui/screens/BitpandaKeyDialog.kt`, `BitpandaKeyDialog`
- **Zitat:** `label = { Text(if (isSet) tr("Neuer Schlüssel") else tr("Schlüssel")) },`
- **Heute:** Das Feld nutzt dieselbe Zeile wie das Symbol «Schlüssel» (Werkzeug). Auf Englisch soll man einen «Spanner» eingeben, auf Spanisch eine «Llave de tuercas».
- **Soll:** Eigener Text: «Key», «Clave», wie in den übrigen Texten des Fensters.
- **Bekannt:** BL-027 / Q-01, Q-02

#### FC-177 – «1 Buchungen und 1 Bitcoin-Einträge»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Meldung nach dem Wiederherstellen, `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt`, `SettingsScreen`
- **Zitat:** `tr("{0} Buchungen und {1} Bitcoin-Einträge wurden eingelesen."`
- **Heute:** Es gibt keine Einzahl. Mit einem Startbestand und 240 Buchungen steht «240 Buchungen und 1 Bitcoin-Einträge wurden eingelesen.» Dieselbe Zeile steht in `BudgetApp.kt`.
- **Soll:** Einzahl für beide Zahlen, wie bei «1 Buchung».
- **Bekannt:** nein

#### FC-178 – Spanisch: «faltan 1 día»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Übersicht, Kopf, `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`, `OverviewScreen`
- **Zitat:** `if (free.days == 1L) tr(" Tag") else tr(" Tage")`
- **Heute:** Nur das Wort für den Tag wechselt, das Verb davor bleibt in der Mehrzahl. Am Tag vor dem Lohn steht «faltan 1 día».
- **Soll:** «falta 1 día»: zwei ganze Sätze mit Platzhaltern (CLAUDE.md, Sprachen).
- **Bekannt:** BL-028 / Q-03

#### FC-179 – Spanisch: «Todo» statt «Todos» bei den Bewegungen
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Übersicht, Letzte Bewegungen, `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`, `OverviewScreen`
- **Zitat:** `SectionHeader(tr("Letzte Bewegungen"), tr("Alle"), onShowAll)`
- **Heute:** «Alle» ist immer mit «Todo» übersetzt. Neben «Últimos movimientos» ist das die falsche Form.
- **Soll:** «Todos».
- **Bekannt:** BL-028

#### FC-180 – Spanisch: «Todo» statt «Todas» bei den Kategorien
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Erfassen und Filter, Kategorien, `app/src/main/java/ch/privat/budget/ui/components/Form.kt`, `ShowAll`
- **Zitat:** `if (all) tr("Weniger") else tr("Alle")`
- **Heute:** Der Knopf über den Kacheln klappt alle «Categorías» auf und heisst «Todo».
- **Soll:** «Todas».
- **Bekannt:** BL-028

#### FC-181 – Spanisch: «Todo» statt «Todos» im Filter
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Filter der Buchungen, `app/src/main/java/ch/privat/budget/ui/screens/BookingFilter.kt`, `TypeFilter`
- **Zitat:** `ALL(trKey("Alle"), null)`
- **Heute:** Neben «Gastos» und «Ingresos» steht «Todo» für alle Buchungen («movimientos»).
- **Soll:** «Todos».
- **Bekannt:** BL-028

#### FC-182 – Spanisch: Fixkost «Ninguna» in der Buchung
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Buchung, Zeile Fixkost, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `EditBookingScreen`
- **Zitat:** `FormRow(tr("Fixkost"), fixedMatch?.first?.let`
- **Heute:** Neben «Gasto fijo» steht «Ninguna». «Gasto» ist männlich, die gleiche Zeile passt nur zur Kategorie.
- **Soll:** «Ninguno».
- **Bekannt:** BL-028

#### FC-183 – Spanisch: Fixkost «Ninguna» im Auswahlfenster
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Buchung, Fenster Fixkost, `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`, `FixedPickSheet`
- **Zitat:** `Text(f?.let { ch.privat.budget.util.BookingName.inline(it.name) } ?: tr("Keine")`
- **Heute:** Die erste Wahl im Fenster «Gasto fijo» heisst «Ninguna».
- **Soll:** «Ninguno».
- **Bekannt:** BL-028

#### FC-184 – Lohntag «22.» mit deutschem Punkt in Englisch und Spanisch
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Mein Plan, Fenster Lohn, `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `SalaryDialog`
- **Zitat:** `FormRow(tr("Lohntag"), day?.let { "$it." } ?: tr("Wählen")`
- **Heute:** Der Punkt ist fest eingetragen. Auf Englisch steht «Payday 22.», in Mein Plan dagegen übersetzt ohne Punkt.
- **Soll:** Die Schreibweise läuft über `tr`, wie in Mein Plan.
- **Bekannt:** nein

#### FC-185 – Spanisch: «Disponible» für zwei verschiedene Beträge
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Budgets, Rechnung, `app/src/main/java/ch/privat/budget/util/Texts.kt`, `Texts`
- **Zitat:** `t("Verteilbar", "Available", "Disponible")`
- **Heute:** «Frei» (bis zum Lohn) und «Verteilbar» (für Budgets) heissen beide «Disponible», obwohl die Beträge ganz verschieden sind, z. B. 640 und 2'100.
- **Soll:** Eigener Ausdruck für «Verteilbar», z. B. «Por repartir».
- **Bekannt:** nein

#### FC-186 – Spanisch: «Resumen» für Übersicht, Jahresübersicht und Rückblicke
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Navigation, Planung, Rückblick, `app/src/main/java/ch/privat/budget/util/Texts.kt`, `Texts`
- **Zitat:** `t("Jahresübersicht", "Year overview", "Resumen del año")`
- **Heute:** Der Bereich heisst «Resumen», die Jahresübersicht «Resumen del año» und der Jahresrückblick «Resumen de 2026». Die letzten zwei sind kaum zu unterscheiden, eines plant, das andere blickt zurück.
- **Soll:** Verschiedene Wörter wie im Deutschen und Englischen (Overview, Year overview, Review).
- **Bekannt:** nein

#### FC-187 – Englisch und Spanisch: «Buchen» und «Erfassen» heissen gleich
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Übersicht, Fällig, `app/src/main/java/ch/privat/budget/util/Texts.kt`, `Texts`
- **Zitat:** `t("Erfassen", "Record", "Registrar")`
- **Heute:** Unter «Fällig» bucht «Buchen» sofort, «Erfassen» öffnet das Formular (Lohn). Auf Englisch heissen beide «Record», auf Spanisch «Registrar».
- **Soll:** Zwei verschiedene Wörter, z. B. «Enter» und «Ingresar» für das Formular.
- **Bekannt:** nein

#### FC-188 – Notiz «Abgleich» wird in der gewählten Sprache gespeichert
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Abgleichen, Unterschied buchen, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `bookDifference`
- **Zitat:** `val note = if (savings) tr("Abgleich Sparkonto") else tr("Abgleich")`
- **Heute:** Auf Englisch gebucht, steht die übersetzte Notiz fest in der Buchung. Nach dem Wechsel auf Deutsch bleibt sie englisch, denn die Liste zeigt sie als eigenen Text.
- **Soll:** Deutsch speichern und nur bei der Anzeige übersetzen (CLAUDE.md, Sprachen: Standardnamen).
- **Bekannt:** nein

#### FC-189 – Notiz «Rücklagen Sparziele» wird in der gewählten Sprache gespeichert
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Sparkonto einrichten, `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt`, `setupSavings`
- **Zitat:** `note = tr("Rücklagen Sparziele")`
- **Heute:** Gleich wie bei «Abgleich»: Der Übertrag trägt den übersetzten Text auf Dauer.
- **Soll:** Deutsch speichern und nur bei der Anzeige übersetzen (CLAUDE.md, Sprachen).
- **Bekannt:** nein

#### FC-190 – «Gespart in 2026»
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Übersicht, Jahresrückblick, `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`, `YearReviewCard`
- **Zitat:** `if (r.saved >= 0) tr("Gespart in {0}", r.year)`
- **Heute:** «in 2026» ist kein gutes Deutsch. Die Jahresübersicht schreibt «Gespart im Jahr 2026».
- **Soll:** «Gespart im Jahr 2026» an beiden Orten.
- **Bekannt:** BL-080

#### FC-191 – Mitteilung enthält eine Tipp-Anleitung
- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Mitteilung zu Fälligem, `app/src/main/java/ch/privat/budget/notify/Reminders.kt`, `Reminders`
- **Zitat:** `else -> tr("Zum Erfassen antippen.")`
- **Heute:** Unter dem Titel steht «Zum Erfassen antippen.»
- **Soll:** Sachlich und ohne Anleitung (CLAUDE.md, Design: keine «Tippe …»-Anleitungen).
- **Bekannt:** BL-081 / C-30

### Geprüft: kein Fund

- **Mitteilungen:** ohne Beträge und Namen, Einzahl und Mehrzahl richtig, höchstens eine pro Tag. `Reminders.kt`, `ReminderWorker.kt`. Ausnahmen: FC-152 und die Tipp-Anleitung am Ende von 3.4.
- **App-Sperre:** «nach 2 Minuten im Hintergrund» und gesperrte Bildschirmfotos stimmen mit `GRACE_MS` und `FLAG_SECURE` überein. `Privacy.kt`, `BudgetApp.kt`.
- **Automatische Sicherung:** «Die letzten 8 bleiben» und der Abstand von 7 Tagen stimmen (`KEEP = 8`). Nach dem Wählen des Ordners oder des Passworts sichert die App zusätzlich sofort. `AutoBackupFolder.kt`, `BudgetViewModel.kt`.
- **Grenzen in Prüftexten:** Passwort mindestens 6 Zeichen, Lohntag 1 bis 31, Prozent 1 bis 100, Vermögensziel höchstens 30 Jahre, Hinweis nach 30 Tagen ohne Sicherung: Text und Code gleich. `BackupPassword.kt`, `SetupScreen.kt`, `PlanScreen.kt`, `ProjectionScreen.kt`, `OverviewScreen.kt`.
- **Rückfragen:** Wiederherstellen nennt, dass alles ersetzt wird. Passwort ausschalten nennt die Folge. Löschen geht ohne Rückfrage, dafür mit «Rückgängig» (so entschieden). `SettingsScreen.kt`, `BudgetViewModel.kt`.
- **«So wird gerechnet» bei Budgets und in der Jahresübersicht:** stimmt mit `BudgetPlan.kt` und `YearPlan.kt` überein.
- **Budgetvorschlag:** «Mittlerer Wert der letzten … Monate, ohne Fixkosten» passt zum Median in `BudgetPlan.suggest`, mit eigener Form für einen Monat. `CategoriesScreen.kt`.
- **«Kontostand heute» in der Rechnung bis zum Lohn:** gleiche Zahl wie die Kachel Lohnkonto (`bankBalance`). `BudgetViewModel.kt`, `OverviewScreen.kt`.
- **Privatsphäre-Text in den Einstellungen:** Die genannten Kursquellen entsprechen `PriceService.kt` und `FxService.kt`.
- **Leere Seiten:** Buchungen, Suche, Anlass und Zeitraum haben einen verständlichen Text. Leere zweite Zeilen sind bekannt als BL-045.
- **«ß» und Anrede:** kein «ß», durchgehend «du», in Spanisch durchgehend «tú». `Texts.kt`.
- **Übersetzungsschlüssel:** 1050 Zeilen, keine fehlt, keine ist doppelt oder verwaist, die Platzhalter sind in allen Sprachen gleich. `Texts.kt`.
- **Formate:** Beträge laufen über `Money.kt`, Daten über `Dates.kt` und `Lang.kt`. Ausnahme ist der Lohntag im Fenster Lohn (3.4).
- **Texte aus Satzstücken** (z. B. «{0} gespart» mit Zusätzen): heute sprachlich richtig ausser «faltan 1 día», bekannt als BL-096 und nicht nochmals vergeben.

### Pre-Scan

`AUTO-FUNC-PRESCAN` fehlt im Repository, darum eigene Suche über `app/src/main/java/ch/privat/budget`. Treffer ohne `util/Texts.kt`, wo nicht anders vermerkt.

| Muster | Treffer | Urteil |
|---|---|---|
| `ß` (mit `Texts.kt`) | 0 | in Ordnung |
| `Sie`, `Ihr`, `Ihre`, `Ihnen` (nur `Texts.kt`) | 0 | in Ordnung |
| `usted`, `ustedes`, `vosotros`, `ordenador`, `móvil` (nur `Texts.kt`) | 0 | in Ordnung |
| `Tippe` | 0 | aber «Zum Erfassen antippen.» in der Mitteilung, siehe 3.4 |
| `tr(` | 1005 Zeilen in 45 Dateien | Schlüssel per Skript mit der Tabelle verglichen, keiner fehlt |
| `trKey(` | 136 Zeilen in 6 Dateien | nur der Rhythmus der Fixkost wird ohne `tr` angezeigt, siehe 3.4 |
| `contentDescription = "` | 0 | keine festen Vorlesetexte |
| `Text("…")` mit festem Wort | 1 | «Bitcoin», in allen Sprachen gleich |
| `"$it."` | 1 | deutscher Punkt beim Lohntag, siehe 3.4 |
| `e.message` | 7 Zeilen in 1 Datei | 3 zeigen den Wortlaut der Ausnahme, siehe 3.3; 4 zeigen eigene Texte |
| `{0}` vor Mehrzahlwort ohne Einzahl | 1 von 20 | «Buchungen und Bitcoin-Einträge», siehe 3.4; die übrigen haben eine eigene Einzahl oder kommen nur ab 2 vor |

### Geprüfte Dateien

- `app/src/main/java/ch/privat/budget/MainActivity.kt`
- `app/src/main/java/ch/privat/budget/BudgetApplication.kt`
- `app/src/main/java/ch/privat/budget/data/AutoBackupFolder.kt`
- `app/src/main/java/ch/privat/budget/data/Backup.kt`
- `app/src/main/java/ch/privat/budget/data/BackupKeyStore.kt`
- `app/src/main/java/ch/privat/budget/data/BitpandaApi.kt`
- `app/src/main/java/ch/privat/budget/data/FxService.kt`
- `app/src/main/java/ch/privat/budget/notify/ReminderScheduler.kt`
- `app/src/main/java/ch/privat/budget/notify/ReminderWorker.kt`
- `app/src/main/java/ch/privat/budget/notify/Reminders.kt`
- `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt`
- `app/src/main/java/ch/privat/budget/ui/PayAccount.kt`
- `app/src/main/java/ch/privat/budget/ui/Privacy.kt`
- `app/src/main/java/ch/privat/budget/ui/components/BookingRow.kt`
- `app/src/main/java/ch/privat/budget/ui/components/Form.kt`
- `app/src/main/java/ch/privat/budget/ui/components/SwipeBookingRow.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/AnalysisScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BackupPassword.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BalanceDialog.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BitcoinScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BitpandaKeyDialog.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BookingFilter.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BookingsScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/BtcOpeningDialog.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/Common.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/CurrencySheets.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/FixedDetailScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/LockScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/MonthBookings.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/OccasionScreens.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/PlanScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/RepaymentsScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/SavingsAccountScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/SetupScreen.kt`
- `app/src/main/java/ch/privat/budget/ui/screens/YearScreen.kt`
- `app/src/main/java/ch/privat/budget/util/Btc.kt`
- `app/src/main/java/ch/privat/budget/util/BudgetPlan.kt`
- `app/src/main/java/ch/privat/budget/util/BudgetStatus.kt`
- `app/src/main/java/ch/privat/budget/util/BudgetSteps.kt`
- `app/src/main/java/ch/privat/budget/util/Dates.kt`
- `app/src/main/java/ch/privat/budget/util/FreeToSpend.kt`
- `app/src/main/java/ch/privat/budget/util/Fx.kt`
- `app/src/main/java/ch/privat/budget/util/Lang.kt`
- `app/src/main/java/ch/privat/budget/util/Money.kt`
- `app/src/main/java/ch/privat/budget/util/MonthReview.kt`
- `app/src/main/java/ch/privat/budget/util/Occasions.kt`
- `app/src/main/java/ch/privat/budget/util/PriceCheck.kt`
- `app/src/main/java/ch/privat/budget/util/Projection.kt`
- `app/src/main/java/ch/privat/budget/util/SavingsAccount.kt`
- `app/src/main/java/ch/privat/budget/util/SavingsTarget.kt`
- `app/src/main/java/ch/privat/budget/util/Share.kt`
- `app/src/main/java/ch/privat/budget/util/Texts.kt`
- `app/src/main/java/ch/privat/budget/util/YearReview.kt`
- `app/src/main/res/values/strings.xml`
- `app/src/main/res/values-en/strings.xml`
- `app/src/main/res/values-es/strings.xml`
- `app/src/main/res/xml/shortcuts.xml`
- `app/src/main/java/ch/privat/budget/data/BackupCrypto.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/data/PriceService.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/ui/CategoryIcons.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/ui/DueList.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/ui/screens/Charts.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/util/FixedMonth.kt` (teilweise)
- `app/src/main/java/ch/privat/budget/util/YearPlan.kt` (teilweise)
- `app/src/main/AndroidManifest.xml` (teilweise)
