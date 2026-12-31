<!-- START STECKBRIEF FÜR GEMINI -->
## Domänen-Steckbrief SpendSense (Stand 31.12.2026)

**Entwurf, noch nicht bestätigt.** Private Budget-App für Android, eine Person. Herkunft: E = `docs/entscheidungen.md`, C = `CLAUDE.md`, «Yannic» = Entscheid des Nutzers. **Neu** = geändert gegenüber dem am 30.12.2026 bestätigten Steckbrief.

1. **Objekte:** Buchung (Ausgabe, Einnahme), Übertrag, Bitcoin-Kauf und -Verkauf, Kategorie, Budget, Fixkost, Sparziel, Rückzahlung, Anlass, Favorit; Lohnkonto, höchstens ein Sparkonto. **Neu:** höchstens ein Konto Bitpanda. [Doku: E, C]
2. **Hauptzahlen:** «Frei bis zum Lohn», «Gespart» (laufend «erwartet»), Sparquote, Kontostände, Gesamtvermögen, «Noch zu verteilen», Bitcoin-Gewinn ohne Gebühren. **Neu:** «… weggelegt, Sparziel …» im Lohnmonat; «Gespart, erwartet» fehlt, solange Angaben fehlen. [Doku: E, C]
3. **Frei bis zum Lohn:** Lohnkonto minus offene Fixkosten, Vorerfasstes und reserviertes Geld, plus erwartete Rückzahlungen geteilter Fixkosten. **Neu:** auch minus die fällige Einzahlung an Bitpanda. [Doku: E, C]
4. **Frei, Zusatz:** Der noch nicht weggelegte Teil des Sparziels geht ab, höchstens das Sparziel selbst. Die Zahl wird nie negativ; was fehlt, steht als «unter deinen Rücklagen». [Yannic, 18.12.2026; Doku: E]
5. **Ziele und Limiten:** Budget pro Monat oder Kalenderjahr als Maximum mit «Rechne mit», Sparziel pro Monat in % oder CHF, Sparziele mit Termin, Vermögensziel. Keine Durchschnitte in der Planung, ausser freiwillig bei Lohn und Bonus. [Doku: E, C]
6. **Hauptlisten:** Buchungen nach Tag, «Letzte Bewegungen» (5, bis heute), «Fällig», Fixkosten im Lohnmonat, offene Rückzahlungen, Auswertung, Jahresübersicht. **Neu:** Bewegungen bei Bitpanda. Am selben Tag steht das zuletzt Erfasste oben. [Doku: E]
7. **Perioden:** Lohnmonat vom gebuchten Lohn bis zum Tag vor dem nächsten. **Neu:** Kommt der Lohn wegen des Wochenendes schon Ende Vormonat, zählt er zu seinem Monat. Kalendermonat und -jahr nur bei den festgelegten Ausnahmen. [Doku: C, E]
8. **Status Fixkost:** offen → vorerfasst → bezahlt, daneben übersprungen und beendet. **Neu:** Wird der letzte erledigte Termin gelöscht (Fixkost, Lohn, 13., Bitcoin-Kauf, Einzahlung an Bitpanda), ist er wieder fällig. [Doku: E, C]
9. **Status Rückzahlung und Sparziel:** Rückzahlung offen → teilweise → erledigt (oder «Rest übernehme ich»). Sparziel offen → gefüllt → abgeschlossen. [Doku: E]
10. **Rollen und Berechtigungen:** N/A, eine Person. App-Sperre freiwillig, beim Start und nach 2 Minuten im Hintergrund; **neu:** Eingetipptes ist verdeckt und nach dem Entsperren noch da. «Beträge verbergen» gilt für fertige Texte, nicht für Kurse, Prozente, Balken und Eingaben. [Doku: E, C]
11. **Netzgrenzen:** Daten nur auf dem Handy. Internet nur für Kurse, ohne Netz gilt der letzte Kurs. [Doku: C]
12. **Invarianten Geld:** Kontostand = Startsaldo + alle Bewegungen bis heute. Gespart = Einnahmen − Ausgaben. Überträge und Bitcoin-Käufe ändern «Gespart» nicht. [Doku: E, C]
13. **Neu, Bitpanda:** Einen Kauf zahlt zuerst das Guthaben bei Bitpanda, den Rest das Lohnkonto; ein Verkauf kommt dorthin. Auszahlen lässt sich höchstens das Guthaben. Zum Sparziel zählt, was das Lohnkonto Richtung Bitpanda verlässt. [Doku: E, C] Das Guthaben fällt auch durch späteres Löschen oder Ändern nie unter 0. [Aus Code abgeleitet, Frage 2]
14. **Invarianten Anteile:** Eigener Anteil liegt zwischen 0 und dem Betrag, Anteil + Rückzahlung = bezahlter Betrag, Prozente der Aufteilung ergeben 100. [Doku: E] **Neu:** Aufteilen und Kosten teilen gehen zusammen, beide Buchungen bekommen den Anteil. [Doku: C] Ein fester Anteil in CHF verteilt sich nach den Beträgen auf beide. [Aus Code abgeleitet, Frage 3]
15. **Invarianten Buchung:** Betrag grösser als 0, höchstens 1 Milliarde Franken. Eine Kategorie mit Buchungen wird ausgeblendet, nie gelöscht; **neu:** ein Name kommt pro Art nur einmal vor. [Doku: E]
16. **Invariante Bitcoin:** Ein Verkauf ist höchstens so gross wie der Bestand am gewählten Tag. **Neu:** Ein Kauf, von dem schon verkauft ist, lässt sich nicht löschen oder verkleinern. [Doku: E]
17. **Zeitgesteuert:** «Fällig» beim Öffnen, Verpasstes wird nachgeholt, nichts wird automatisch gebucht. Höchstens eine Mitteilung pro Tag, ohne Beträge und Namen. Automatische Sicherung alle 7 Tage beim Öffnen. **Neu:** Bleibt die App über Mitternacht offen, rechnet sie mit dem neuen Tag. [Doku: E]
18. **Kauf und Abo, Sync-Konflikte:** N/A. **Hardware:** nur Fingerabdruck oder Displaysperre und Vibration. [Doku: E]
19. **Sicherung:** Datei ersetzt beim Einlesen alles, ältere Dateien bleiben lesbar. **Neu:** Format 4, eine ältere App weist neuere Dateien ab, unlesbare Einträge werden weggelassen und gemeldet. [Doku: C, E]
20. **Region, Sprachen, Währung:** Schweiz; de-CH, en-GB, es-MX («tú»). Beträge im Schweizer Format, alle Summen in CHF; EUR, MXN und USD nur als Zusatz an der Buchung. [Doku: C]
<!-- ENDE STECKBRIEF FÜR GEMINI -->

# Funktions-Audit 2027-q1-2 (Claude), Folgeaudit

Nach `docs/vorlagen/functional-audit-playbook.md` (v4.1), auf Auftrag von Yannic vom 31.12.2026. Ohne Gemini, **die Zweitprüfung fehlt**. App-Code unverändert.

- **Geprüfter Stand:** `main`, Commit `4ace55c` (v1.0.626).
- **Vergleichsstand:** Commit `49d94b3`, App-Code gleich wie v1.0.518. Das ist der Stand, den das Funktions-Audit 2027-q1 geprüft hat. **Einen Tag `audit-*` gibt es nicht** (lokal und auf GitHub gesucht), darum dieser Ersatz.
- **Umfang:** nur die Änderungen dazwischen und was direkt davon abhängt: `git diff 49d94b3..4ace55c -- app`.
- **Fund-IDs:** ab `FC-192`. `FC-001` bis `FC-191` sind im Audit 2027-q1 vergeben und in Backlog und Entscheiden zitiert.
- **Nicht im Umfang:** grosse Schrift (Yannic, 31.12.2026, endgültig), Layout und Farben (Guide 1), unveränderter Code.

## Pass 0

### 0.1 Aufräumen

- Branch `audit/func-2027-q1-2` neu ab `origin/main`.
- Aus dem Master-Bericht 2027-q1 übertragen: 6 offene Gerätetests nach `docs/backlog.md`, 8 entkräftete Funde nach `docs/entscheidungen.md`. Paket 10 (5 Punkte) stand schon im Backlog, die 6 abgewählten Punkte in den Entscheiden. Sonst ist kein Punkt offen (per Skript gegen FM-27Q1-001 bis 217 geprüft).
- Danach gelöscht: `docs/func-audit-claude.md`, `docs/func-audit-gemini.md`, `docs/func-audit-master.md`. Letzter Stand: Commit `4ace55c`.

### 0.2 Neue verbindliche Regeln seit dem Vergleichsstand

1. Bitpanda ist ein eigenes Konto. `signed` ist nur das Lohnkonto, `moneySigned` alles Geld ohne Bitcoin.
2. Der Bitcoin-Sparplan gilt ab einem Monat wie der Lohn (`btcIn(monat)`).
3. Löhne werden über `salaryDates()` erkannt, ihr Monat über `Recurring.salaryMonth`.
4. Gelöschtes ist wieder fällig, wenn es der letzte erledigte Termin war.
5. «Beträge verbergen» gilt für jeden fertigen Text, auch in Fenstern und Meldungen.
6. Alle Überträge und Bitcoin über Bitpanda sind grau, Käufe und Verkäufe dort ohne Vorzeichen. Grün ist nur eine Einnahme.
7. Eingabefenster fragen bei Änderungen nach, bevor sie zugehen; «Abbrechen» schliesst direkt.
8. Aufteilen geht auch beim Bearbeiten und zusammen mit Kosten teilen.
9. Nach einem Wechsel zwischen den 4 Bereichen beginnt die Seite oben, nach «Zurück» aus einer Unterseite bleibt die Stelle.

**Nicht wieder vorschlagen:** FM-27Q1-078, 141, 149, 160, 161, 162 (abgewählt), Paket 10 (zurückgestellt), Erklärung zum Bitcoin-Gewinn, grosse Schrift, «·» unter «Fällig», dazu alles unter «Nicht umsetzen» in `docs/entscheidungen.md`.

### 0.3 Umfang der Änderungen

70 Dateien im App-Code und 29 Testdateien. Quelle: Pull Requests 145 bis 153, 155 und 157 bis 160.

| Bereich | Was sich geändert hat | Wichtigste Dateien (ab `app/src/main/java/ch/privat/budget/`) |
|---|---|---|
| Bitpanda | Neues Konto, Seite, Umwandlung alter Daten, «Fällig», Abgleich | `util/BitpandaAccount.kt`, `util/BtcStanding.kt`, `ui/screens/BitpandaScreen.kt`, `ui/BudgetViewModel.kt` |
| Rechnungen | Frei, Lohnmonat am Monatsanfang, Sparplan ab Monat, Lohn-Kategorie, Bitcoin-Bestand pro Tag | `util/FreeToSpend.kt`, `Recurring.kt`, `PayPeriod.kt`, `SalaryCategory.kt`, `Btc.kt`, `YearPlan.kt`, `ui/DueList.kt`, `ui/PayAccount.kt` |
| Erfassen | Aufteilen mit Teilen, Anteil 0 %, Rückfragen, Gespeichert-Meldung | `ui/screens/EditBookingScreen.kt`, `ProjectionScreen.kt`, `ui/components/Form.kt`, `InputSheet.kt`, `util/Share.kt` |
| Sicherung | Format 4, Prüfung beim Einlesen, Fehlertexte | `data/Backup.kt`, `ui/screens/BackupPassword.kt`, `SettingsScreen.kt` |
| Sperre und Navigation | Sperre über allem, Bereiche beginnen oben, Sprung in Einstellungen | `ui/BudgetApp.kt`, `ui/Privacy.kt`, `ui/screens/LockScreen.kt`, `ui/components/TabHeader.kt` |
| Listen | Suche, Auswertung, Reihenfolge am selben Tag, Anlässe | `ui/screens/BookingFilter.kt`, `BookingsScreen.kt`, `AnalysisScreen.kt`, `MonthBookings.kt`, `util/Occasions.kt`, `ShopRanking.kt` |
| Kurse und Mitteilungen | Unbestätigter Kurs, nochmals laden, gesperrte Mitteilungen | `data/PriceService.kt`, `FxService.kt`, `notify/ReminderWorker.kt` |
| Anzeige | Übersicht, Lohnmonat, Vermögen, Jahresübersicht | `ui/screens/OverviewScreen.kt`, `SavingsScreen.kt`, `YearScreen.kt`, `Charts.kt` |
| Texte | Deutsch, Englisch, Spanisch | `util/Texts.kt`, `util/Lang.kt`, `util/BookingName.kt` |

### 0.4 Tests

**Ergebnis:** Grün. [Lauf 626](https://github.com/yannicraphael/budget-android/actions/runs/53011873786) auf `main` führte am 31.12.2026 für genau diesen Stand `test assembleRelease` ohne Fehler aus. Hier gibt es kein Android SDK, Tests laufen nur über GitHub Actions; der Lauf wurde darum nicht wiederholt.

**Umfang:** 320 Testfälle (gezählt nach `@Test`), vorher 273. Keiner ist ausgeschaltet.

**Lücken im geänderten Bereich:** `BitpandaAccountTest` hat nur 3 Testfälle. Ob Randfälle (Einzahlung löschen nach einer Auszahlung, rückdatierte Einzahlung, Umwandlung alter Daten) anderswo geprüft sind, klärt Pass 2B.

### 0.5 App-Inventar: Änderungen

Alles Übrige gilt wie im Inventar vom 30.12.2026 (`git show 4ace55c:docs/func-audit-claude.md`, Abschnitt 0.5).

- **Neue Seite:** `bitpanda` (`BitpandaScreen.kt`) mit Fenster «Bitpanda abgleichen» (`BitpandaBalanceSheet`).
- **Neue Parameter:** `edit?newTransfer=3` (an Bitpanda) und `4` (von Bitpanda), `plan?salary=true` (öffnet den Monatslohn), `settings?s=…` (springt zum Abschnitt).
- **Geänderte Sperre:** eigenes Fenster `LockWindow` über allem.
- **Neuer Posten unter «Fällig»:** `DueKind.BITPANDA`.
- **Datenbank:** weiter Version 22. Neuer Kontotyp `BITPANDA`, neue Einstellungen `bitpandaDone`, `btcMonthlyEarlier`, `salaryCategoryEarlier`, `bonusCategory`.
- **Neue Liste:** Bewegungen bei Bitpanda (`bitpandaStatement`).

**Reisen für Pass 1 bis 3** (geändert oder neu):

| Nr. | Reise |
|---|---|
| D1 | Lohntag → «Fällig: An Bitpanda» buchen → Frei, Lohnkonto, Bitpanda, «weggelegt» stimmen |
| D2 | Bitcoin kaufen mit und ohne genug Guthaben, verkaufen, auszahlen, abgleichen |
| D3 | Alte Daten oder ältere Sicherung → Umwandlung des Dauerauftrags → gleiche Kontostände |
| D4 | Einkauf auf zwei Kategorien aufteilen und Kosten teilen → Rückzahlung → Summen |
| D5 | Lohn, Fixkost, Kauf oder Einzahlung löschen → wieder fällig → «Rückgängig» |
| D6 | App sperren mit offenem Fenster → entsperren → weiterschreiben |
| D7 | Lohn- oder Bonus-Kategorie umbenennen, ausblenden, wechseln → frühere Lohnmonate bleiben |
| D8 | Suche, Filter und Auswertung → gleiche Summen wie in den Listen |
