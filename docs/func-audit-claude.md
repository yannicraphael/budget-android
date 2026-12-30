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
| 2A bis 4 | offen, erst auf Abruf |

Pass 0 vergibt keine Fund-IDs. Pass 1 beginnt mit `FC-001`.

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
