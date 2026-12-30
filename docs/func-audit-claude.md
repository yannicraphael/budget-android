<!-- START STECKBRIEF FÜR GEMINI -->
## Domänen-Steckbrief SpendSense (Stand 30.12.2026)

Private Budget-App für Android, eine Person. Herkunft: E = `docs/entscheidungen.md`, C = `CLAUDE.md`, «Yannic» = Entscheid des Nutzers. «Unbestätigt» gilt nicht als Soll.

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
14. **Invarianten Buchung:** Betrag immer grösser als 0, die Richtung kommt aus der Art. Eine Kategorie mit Buchungen wird ausgeblendet, nie gelöscht. [Doku: E zum Ausblenden; Betrag aus Code abgeleitet, unbestätigt]
15. **Invariante Bitcoin:** Ein Verkauf ist höchstens so gross wie der Bestand am gewählten Tag. [Yannic, 30.12.2026] Der Bestand fällt nie unter 0. [Aus Code abgeleitet, unbestätigt]
16. **Zeitgesteuert:** «Fällig» beim Öffnen, Verpasstes wird nachgeholt (Lohn bis 3 Monate, Bitcoin bis 4 Wochen). Höchstens eine Mitteilung pro Tag, ohne Beträge und Namen. Automatische Sicherung beim Öffnen. [Doku: E] Abstand der Sicherung: 7 Tage. [Aus Code abgeleitet, unbestätigt]
17. **Kauf und Abo:** N/A. **Sync-Konflikte:** N/A. **Hardware:** nur Fingerabdruck oder Displaysperre und Vibration. [Doku: E]
18. **Sicherung:** Datei ersetzt beim Einlesen alles, ältere Dateien bleiben lesbar. Sprache, Darstellung, Mitteilungen und Startwährung gehören nicht hinein. [Doku: C]
19. **Region und Sprachen:** Schweiz; Deutsch (de-CH), Englisch (en-GB), Spanisch (es-MX, «tú»). Beträge immer im Schweizer Format. [Doku: C]
20. **Währung:** Alle Summen in CHF, EUR, MXN und USD nur als Zusatz an der Buchung. [Doku: C]
<!-- ENDE STECKBRIEF FÜR GEMINI -->

# Funktions-Audit 2027-q1 (Claude)

Nach `docs/vorlagen/functional-audit-playbook.md` (v4.1). Geprüfter Stand: `main`, Commit `ef013f5`. Der App-Code ist gleich wie in v1.0.518 (Commit `4b837a9`), seither kam nur Dokumentation dazu.

| Pass | Stand |
|---|---|
| 0 | erledigt am 30.12.2026, drei Fragen beantwortet, drei abgeleitete Regeln unbestätigt |
| 1 bis 4 | offen, erst auf Abruf |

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

Noch nicht ausdrücklich bestätigt, darum kein Massstab: Betrag immer grösser als 0, Bitcoin-Bestand nie unter 0, automatische Sicherung alle 7 Tage.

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
