<!-- START STECKBRIEF FÜR GEMINI -->
## Domänen-Steckbrief SpendSense (Stand 31.12.2026)

Vom Nutzer bestätigt am 1.1.2027, alles gilt als Soll. Private Budget-App für Android, eine Person. Herkunft: E = `docs/entscheidungen.md`, C = `CLAUDE.md`, «Yannic» = Entscheid des Nutzers. **Neu** = geändert gegenüber dem am 30.12.2026 bestätigten Steckbrief.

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
13. **Neu, Bitpanda:** Einen Kauf zahlt zuerst das Guthaben bei Bitpanda, den Rest das Lohnkonto; ein Verkauf kommt dorthin. Auszahlen lässt sich höchstens das Guthaben. Zum Sparziel zählt, was das Lohnkonto Richtung Bitpanda verlässt. [Doku: E, C] Das Guthaben fällt auch durch späteres Löschen oder Ändern nie unter 0. [Yannic, 1.1.2027]
14. **Invarianten Anteile:** Eigener Anteil liegt zwischen 0 und dem Betrag, Anteil + Rückzahlung = bezahlter Betrag, Prozente der Aufteilung ergeben 100. [Doku: E] **Neu:** Aufteilen und Kosten teilen gehen zusammen, beide Buchungen bekommen den Anteil. [Doku: C] Ein fester Anteil in CHF verteilt sich nach den Beträgen auf beide. [Yannic, 1.1.2027]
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

## Pass 1 – Verdrahtung

Geprüft ist nur der Diff `49d94b3..4ace55c -- app` samt direkt Abhängigem, durch Lesen des Codes (nichts gebaut oder ausgeführt). Pfade ab `app/src/main/java/ch/privat/budget/`. Beträge sind erfunden.

FC-192 bis FC-194 haben dieselbe Ursache: Ob das Guthaben bei Bitpanda reicht, prüft die App nur beim Auszahlen. Eine gemeinsame Prüfung für Speichern und Löschen würde alle drei lösen.

#### FC-192 – Einzahlung an Bitpanda löschen oder verkleinern: Guthaben fällt unter 0

- **Nachweis:** [Belegt] · **Prio vorläufig:** P0 · **Kategorie:** Zahlen
- **Wo:** Seite Bitpanda und Buchungen (Wischen), Maske «Übertrag», `ui/BudgetViewModel.kt:1822` `deleteTransfer`, `ui/screens/EditBookingScreen.kt:425` `overdrawn`
- **Zitat:** `val overdrawn = isTransfer && bitpanda && !toSavings && amount != null`
- **Heute:** Gelöscht wird ohne jede Prüfung. Beim Ändern wird nur eine Auszahlung geprüft, nicht eine Einzahlung, die kleiner oder später wird. Beispiel: 500 eingezahlt, 400 ausgezahlt, dann die Einzahlung gelöscht: Bitpanda steht auf -400, das Lohnkonto um 500 höher.
- **Soll:** Das Guthaben fällt nie unter 0, auch nicht durch späteres Löschen oder Ändern. Meldung und alles bleibt, wie es war (wie bei schon verkauften Bitcoin).
- **Bekannt:** Klärung vom 1.1.2027, `docs/entscheidungen.md:56` («noch nichts umgesetzt»).

#### FC-193 – Nachgetragener Bitcoin-Kauf vor einer Auszahlung: Guthaben fällt unter 0

- **Nachweis:** [Belegt] · **Prio vorläufig:** P0 · **Kategorie:** Zahlen
- **Wo:** Maske «Bitcoin», `util/BitpandaAccount.kt:39` `run`
- **Zitat:** `Kind.OUT -> balance -= m.amount`
- **Heute:** Ein Kauf nimmt, was an seinem Tag da ist. Eine spätere Auszahlung wird danach ungeprüft abgezogen. Beispiel: Am 1.12. 500 eingezahlt, am 20.12. 500 ausgezahlt. Nun wird ein Kauf über 300 vom 10.12. nachgetragen: Die Maske sagt «Geht vom Guthaben bei Bitpanda ab», danach steht Bitpanda auf -300. Dasselbe, wenn ein bestehender Kauf vordatiert oder vergrössert wird.
- **Soll:** Ein Kauf nimmt höchstens das, was nicht schon für spätere Auszahlungen gebraucht wird; den Rest zahlt das Lohnkonto. Oder die App lehnt ihn ab.
- **Bekannt:** Regel aus der Klärung vom 1.1.2027; dieser Weg ist noch nirgends notiert.

#### FC-194 – Verkauf löschen oder verkleinern nach dem Auszahlen: Guthaben fällt unter 0

- **Nachweis:** [Belegt] · **Prio vorläufig:** P1 · **Kategorie:** Zahlen
- **Wo:** Buchungen, Bitcoin-Seite, Maske «Bitcoin», `ui/BudgetViewModel.kt:2151` `deleteBtc`, ebenso `saveBtc`
- **Zitat:** `if (uncovers(all, all.filter { it.id != id })) return@launch`
- **Heute:** Geprüft wird nur, ob genug Bitcoin bleiben, nicht ob genug Franken bleiben. Beispiel: Verkauf für 1'000, die 1'000 aufs Lohnkonto ausgezahlt, dann den Verkauf gelöscht (z. B. um ihn neu zu erfassen): Bitpanda steht auf -1'000.
- **Soll:** Wie FC-192.
- **Bekannt:** Klärung vom 1.1.2027.

#### FC-195 – «Bitpanda abgleichen» nimmt ein negatives Guthaben an, obwohl das Feld «Ungültiger Betrag» zeigt

- **Nachweis:** [Belegt] · **Prio vorläufig:** P1 · **Kategorie:** Verdrahtung
- **Wo:** Fenster «Bitpanda abgleichen», `ui/screens/BitpandaScreen.kt:106` und `:123` `BitpandaBalanceSheet`
- **Zitat:** `confirmButton = { FormConfirm(enabled = parsed != null, onClick = { if (diff != 0L) onBook(diff); onDismiss() })`
- **Heute:** Bei «-100» ist das Feld rot mit «Ungültiger Betrag», darunter steht «… als Ausgabe von heute», «Speichern» ist aktiv und bucht. Bitpanda steht danach auf -100.
- **Soll:** Unter 0 ist ungültig, «Speichern» bucht nichts.

#### FC-196 – Jahresübersicht zeigt die gebuchte Einzahlung an Bitpanda weiter als «Noch offen»

- **Nachweis:** [Belegt] · **Prio vorläufig:** P1 · **Kategorie:** Sync
- **Wo:** Jahresübersicht, laufender Monat, `ui/screens/YearScreen.kt:142` (Tabelle) gegenüber `:107` (Kontostände)
- **Zitat:** `val bookings = remember(state.entries) { ch.privat.budget.ui.yearBookings(state.entries) }`
- **Heute:** Die Kontostände rechnen mit den Überträgen an Bitpanda (`accountBookings`), die Monatszeile darunter nur mit den Käufen (`yearBookings`). Beispiel: Sparplan 500, «Fällig: An Bitpanda» gebucht, noch nichts gekauft: Unter «Noch offen» steht weiter «Bitcoin-Sparplan 500». Umgekehrt: 500 aus altem Guthaben gekauft, Einzahlung noch fällig: Die Zeile fehlt, obwohl das Geld noch vom Lohnkonto geht.
- **Soll:** «Noch offen» zeigt, was vom Lohnkonto noch an Bitpanda geht, gleich wie «Lohnmonat» und die Kontostände.

#### FC-197 – Übersprungene oder kleiner gebuchte Einzahlung wird weiter eingeplant

- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Lohnmonat (Karten «Bitcoin/Lohnkonto» und «Lohnkonto»), Jahresübersicht, `util/YearPlan.kt:233` `rest`
- **Zitat:** `btc = (plan.btcIn(m) - bought).coerceAtLeast(0),`
- **Heute:** Die Rechnung kennt den Vermerk «erledigt» (`BITPANDA_DONE`) nicht, «Frei bis zum Lohn» schon. Beispiel: Sparplan 500, diesen Monat «Überspringen»: Lohnmonat und Jahresübersicht ziehen die 500 trotzdem ab, das erwartete Lohnkonto ist um 500 zu tief. Mit 300 statt 500 gebucht bleiben 200 eingeplant.
- **Soll:** Ein erledigter Termin (gebucht oder übersprungen) wird für diesen Monat nicht mehr eingeplant.

#### FC-198 – «Wieder fällig» hängt an irgendeiner Einzahlung um den Lohntag

- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Verdrahtung
- **Wo:** Einzahlung löschen, `ui/DueList.kt:173` und `:174` `reopenBitpanda`
- **Zitat:** `fun paid(e: Entry) = !e.incoming && kotlin.math.abs(e.date - payday) <= 12`
- **Heute:** Der Betrag zählt nicht. Beispiel 1: Dauerauftrag 500 diesen Monat übersprungen, ein paar Tage später 50 von Hand eingezahlt und wieder gelöscht: «Fällig: An Bitpanda 500» ist zurück. Beispiel 2: Die 500 gebucht, dazu 50 von Hand, dann die 500 gelöscht: Sie werden nicht wieder fällig.
- **Soll:** Wieder fällig wird der Termin genau dann, wenn die Einzahlung gelöscht wird, die ihn erledigt hat.

#### FC-199 – «Abgleich Bitpanda»: Wer eine der zwei Zeilen löscht, verschiebt das Lohnkonto

- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Daten
- **Wo:** Buchungen und Seite Bitpanda nach dem Abgleichen, `ui/BudgetViewModel.kt:1735` `bookDifference`
- **Zitat:** `val transfer = if (savings || bitpanda) insertTransfer(diff > 0, amount + short, today, note, bitpanda)`
- **Heute:** Es entstehen eine Buchung und ein Übertrag ohne Verbindung. Beispiel: 50 Gebühren abgeglichen. Später wird die Ausgabe «Abgleich Bitpanda» gelöscht: Der Übertrag bleibt, das Lohnkonto zeigt 50 zu viel. Nur den Übertrag gelöscht: 50 zu wenig. «Rückgängig» direkt nach dem Abgleichen nimmt dagegen beide zurück.
- **Soll:** Löschen oder Ändern der einen Zeile nimmt die andere mit.
- **Bekannt:** nein. Beim Sparkonto verhält es sich seit früher gleich.

#### FC-200 – Aufteilen beim Bearbeiten: Budgetmeldung kann den alten Betrag doppelt zählen

- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Maske «Ausgabe» beim Bearbeiten, `ui/BudgetViewModel.kt:1858` `saveBooking`
- **Zitat:** `var hinted = split != null && budgetHint(split.second, date,`
- **Heute:** Für den zweiten Teil zählt die bisherige Buchung noch mit vollem Betrag mit. Sichtbar, wenn ihre bisherige Kategorie zur zweiten wird und die erste kein Budget hat. Beispiel: 100 in «Haushalt» (Budget 200) werden zu 60 ohne Budget und 40 «Haushalt»: Die Meldung sagt «noch 60 übrig», richtig sind 160.
- **Soll:** Die bearbeitete Buchung zählt in keinem der beiden Teile doppelt.

#### FC-201 – Fällige Einzahlung «Ändern» und auf «Von Bitpanda» stellen: gilt als erledigt

- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Verdrahtung
- **Wo:** «Fällig: An Bitpanda», «Ändern», `ui/screens/EditBookingScreen.kt:493`
- **Zitat:** `fromDue?.let { vm.handleDue(it, book = false) }`
- **Heute:** Die Richtung lässt sich umstellen. Gespeichert wird dann eine Auszahlung, und die fällige Einzahlung verschwindet trotzdem.
- **Soll:** Abgehakt wird nur eine Einzahlung, oder die Richtung ist hier fest.

#### FC-202 – Anteil «CHF 0» wird beim Wechsel auf Prozent zu 1 %

- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** «Mein Anteil» in Buchung und Fixkost, `util/Share.kt:16` `percent`
- **Zitat:** `fun percent(amount: Long, own: Long): Int = if (amount <= 0) 50 else Math.round(own * 100.0 / amount).toInt().coerceIn(1, 99)`
- **Heute:** «0» in CHF getippt und auf «%» gestellt: Im Feld steht 1. Anteil 0 ist seit diesem Stand gültig.
- **Soll:** 0 bleibt 0.

### Geprüft: kein Fund

- Neue Wege und Parameter: `bitpanda`, `edit?newTransfer=3/4`, `plan?salary=true`, `settings?s=…` sind verdrahtet; die Vergleiche mit dem Routennamen passen zu den neuen Mustern.
- Sperre über offenen Fenstern: «Zurück» verlässt die App, nach Neuaufbau innerhalb derselben Sitzung und Frist bleibt offen, nach Beenden durch Android wird gesperrt.
- Umwandlung alter Daten: läuft beim Start, beim Einlesen einer Sicherung und im Mitteilungs-Lauf; Lohnkonto plus Bitpanda ergeben dasselbe wie vorher (Rechnung nachvollzogen).
- Doppeltes Antippen: Speichern der Masken, fällige Fixkosten und Einzahlung sind gesperrt bzw. erkennen «schon erledigt».
- Auszahlen in der Maske: rechnet auch mit späteren (vorerfassten) Bewegungen.
- Löschen eines Kaufs oder Verkleinern, wenn davon schon verkauft ist: wird abgelehnt.
- Mitteilungen: Für «An Bitpanda» gibt es keine eigene. Vorher gab es den Posten nicht, darum kein Rückschritt.
- Eingabefenster mit Rückfrage, «Abbrechen» direkt; Ersteinrichtung mit Wiederherstellen (falsche Datei oder Passwort beendet die Einrichtung nicht).
- Kategorienamen doppelt, Wiedereinblenden, Ausblenden mit geänderten Feldern; «Fixkost beenden» und «Ziel abschliessen» nehmen Änderungen mit.
- Suche, Filter, Auswertung «Jahr» mit Vorerfasstem, Rückerstattungen ohne Kategorie, Anlässe als ganzes Wort.
- Offline und Netz: kein Login; Kurs und Fremdwährung ohne Verbindung haben Hinweis bzw. «Nochmals laden».

### Geprüfte Dateien

Diff gelesen (ab `app/src/main/`): `AndroidManifest.xml`; `MainActivity.kt`; `data/` Backup, Daos, Entities, FxService, PriceService; `notify/` ReminderWorker, Reminders; `ui/` BudgetApp, BudgetViewModel, CategoryIcons, DueList, PayAccount, Privacy; `ui/components/` AskSheet, BookingRow, Form, InputSheet, SwipeBookingRow, TabHeader; `ui/theme/` Color, Theme; `ui/screens/` alle geänderten; `util/` alle geänderten ausser `Texts.kt` (Texte sind Pass 3).

Grosse Diffs wurden in Abschnitten gelesen; einzelne reine Anordnungs- und Farbänderungen darin wurden nicht Zeile für Zeile verfolgt. Testdateien nicht geprüft (Pass 2B).
