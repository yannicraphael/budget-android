# Funktions-, Logik-, Listen- & Wording-Audit — SpendSense (Gemini)

## Pflicht-Output 1: End-to-End Funktions- & Prüfmatrix

### Abdeckungs-Übersicht

* **Geprüfte Screens & Overlays (22):** `OverviewScreen`, `BookingsScreen` (inkl. `BookingFilterPage`), `SavingsScreen` (`MONTH` & `WEALTH`), `EditBookingScreen`, `SavingsAccountScreen`, `BitcoinScreen`, `GoalScreen`, `RepaymentsScreen`, `ProjectionScreen`, `PlanScreen`, `FixedDetailScreen`, `FixedCostScreen`, `AnalysisScreen`, `YearScreen`, `FilteredBookingsScreen`, `CategoryScreen`, `OccasionScreen`, `CategoriesScreen`, `SettingsScreen`, `SetupScreen`, `LockScreen`
* **Geprüfte Sheets & Dialoge (24):** `AskSheet`, `DateSheet`, `DateRangeSheet`, `MonthPickerSheet`, `YearMonthSheet`, `DayOfMonthSheet`, `OpeningBalanceDialog`, `BalanceAdjustDialog`, `SavingsSetupSheet`, `SavingsBalanceSheet`, `BtcOpeningDialog`, `BitpandaKeyDialog`, `SetBackupPasswordDialog`, `ImportPasswordDialog`, `StartValuesSheet`, `CurrencySheet`, `ChfAmountSheet`, `FixedPickSheet`, `CategoryDialog`, `SuggestionSheet`, `GoalDialog`, `GoalMoveDialog`, `GoalAmountDialog`, `OccasionSheet`, `SalaryDialog`, `BonusDialog`, `BtcPlanDialog`, `VariableDialog`, `SavingsTargetDialog`, `OneOffSheet`, `WealthGoalSheet` sowie `DropdownMenu` (Uhrzeit)
* **Geprüfte ViewModels, Datenquellen & Services:** `BudgetViewModel`, `AppDatabase` (v22, 11 Tabellen, `Daos.kt`, `Entities.kt`), `Backup`, `BackupCrypto`, `BackupKeyStore`, `AutoBackupFolder`, `PriceService`, `BitpandaApi`, `FxService`, `ReminderScheduler`, `ReminderWorker`, `Reminders`, `DueList`, `PayAccount`, `AppLock`
* **Geprüfte Rechen- & Hilfsmodule:** `AmountSteps`, `BookingName`, `Btc`, `BtcStanding`, `BudgetPlan`, `BudgetStatus`, `BudgetSteps`, `Dates`, `FixedMonth`, `FixedSchedule`, `FreeToSpend`, `Fx`, `Lang`, `Money`, `MonthReview`, `NoteSuggest`, `Occasions`, `PayPeriod`, `PriceCheck`, `Projection`, `Recurring`, `Refund`, `SavingsAccount`, `SavingsTarget`, `Share`, `Shares`, `ShopRanking`, `YearPlan`, `YearReview`
* **Geprüfte Sprachdateien & Ressourcen:** `util/Texts.kt` (`de-CH`, `en-GB`, `es-MX`), `res/values*/strings.xml`, `res/xml/shortcuts.xml`, `AndroidManifest.xml`

### Core-Journey-Matrix

| Journey | Start -> Schritte -> Ziel | Ergebnis | Fund-IDs |
|---|---|---|---|
| **1. Ersteinrichtung & Kaltstart** | App-Start -> `SetupScreen` (Konto, Lohn, BTC, Auto-Backup oder Sicherung wiederherstellen) -> `OverviewScreen` | Teilweise | `FG-008`, `FG-022`, `FG-032`, `FG-034`, `FG-051`, `FG-059`, `FG-064` |
| **2. Alltags-Ausgabe erfassen** | FAB «+» -> `EditBookingScreen` (Betrag, Zahlung an/Wofür, Kategorie, optional Teilen/Aufteilen/Fremdwährung/Sparziel) -> Speichern -> Aktualisierung in Übersicht, Buchungen, Lohnmonat | Fehlerhaft | `FG-003`, `FG-010`, `FG-011`, `FG-012`, `FG-017`, `FG-021`, `FG-024`, `FG-037`, `FG-045`, `FG-052`, `FG-060`, `FG-063` |
| **3. Lohntag & «Fällig» abarbeiten** | App öffnen -> `OverviewScreen` -> «Fällig» (Lohn, Fixkosten einzeln/«Alle buchen», Sparziel zurücklegen/überspringen) -> «Rückgängig» -> Aktualisierung «Frei bis zum Lohn» & Lohnmonat | Fehlerhaft | `FG-004`, `FG-014`, `FG-017`, `FG-019`, `FG-025`, `FG-026`, `FG-027`, `FG-036`, `FG-061` |
| **4. Geteilte Ausgabe & Rückzahlung** | Ausgabe mit «Kosten teilen» -> Übersicht -> Konten -> `RepaymentsScreen` -> Auswählen -> «Erhalten» -> `EditBookingScreen` (Einnahme, optional «Rest übernehme ich») -> Speichern | Teilweise | `FG-010`, `FG-011`, `FG-043`, `FG-060` |
| **5. Bitcoin-Kauf/-Verkauf & Kursabruf** | Vermögen -> FAB «+» oder `BitcoinScreen` -> Kauf/Verkauf erfassen -> Bestand, Ø Kaufkurs, Gewinn & Gesamtvermögen; Pull-to-Refresh / Bitpanda-Schlüssel | Fehlerhaft | `FG-010`, `FG-012`, `FG-020`, `FG-023`, `FG-028`, `FG-029`, `FG-032`, `FG-035`, `FG-038`, `FG-054`, `FG-062` |
| **6. Planung, Budgets & Jahresübersicht** | Vermögen -> `PlanScreen` (Lohn, 13., Bonus, Fixkosten, BTC-Sparplan, Sparziel) -> `CategoriesScreen` -> `YearScreen` & `ProjectionScreen` | Fehlerhaft | `FG-006`, `FG-009`, `FG-010`, `FG-011`, `FG-013`, `FG-014`, `FG-015`, `FG-016`, `FG-018`, `FG-020`, `FG-028`, `FG-030`, `FG-031`, `FG-034`, `FG-045`, `FG-050`, `FG-057`, `FG-058`, `FG-059`, `FG-064`, `FG-065` |
| **7. Suche, Filter & Auswertung** | `BookingsScreen` -> Lupe -> Suchtext & `BookingFilterPage` -> Treffer öffnen; alternativ Lohnmonat -> `AnalysisScreen` -> `CategoryScreen` / `FilteredBookingsScreen` | Fehlerhaft | `FG-040`, `FG-041`, `FG-042`, `FG-043`, `FG-044`, `FG-056`, `FG-063`, `FG-065` |
| **8. Privatsphäre & Datensicherung** | Übersicht -> Auge («Beträge verbergen») & `SettingsScreen` -> App-Sperre (Start + 2 Min. Hintergrund) + Manuelle/Automatische verschlüsselte Sicherung exportieren & importieren | Fehlerhaft | `FG-001`, `FG-002`, `FG-005`, `FG-007`, `FG-010`, `FG-011`, `FG-017`, `FG-018`, `FG-027`, `FG-039`, `FG-046`, `FG-047`, `FG-048`, `FG-049`, `FG-053` |

### Explizit entkräftet / Sauber gelöst

* **Pre-Scan `[Empty Handler]` (`Goals.kt:128`, `SavingsAccountScreen.kt:106`):** `onDelete = {}` gilt nur beim Neuanlegen eines Ziels (Lösch-Aktion ausgeblendet); `onDuplicate = {}` gilt nur für Transfers (Duplizieren in `SwipeBookingRow` deaktiviert).
* **Pre-Scan `[Force-Unwrap Kotlin]` (24 Treffer):** Alle 24 Stellen sind unmittelbar davor durch Null-Prüfungen, Filter oder konstante Icon-Schlüssel abgesichert.
* **Pre-Scan `[Implizite Locale]` (`SettingsScreen.kt:476, 481`):** Reine UI-Formatierung der Erinnerungs-Uhrzeit (`"%02d:00"`), kein Locale-Leak in Persistenz oder JSON.
* **Pre-Scan `[SZ]`, `[Plural Hack]`, `[Hardcoded UI Text]`:** 0 `ß`-Treffer in `de-CH`-Texten; die 3 Plural-Hack-Treffer sind Kotlin-Funktionsaufrufe; die 11 Hardcoded-Text-Treffer sind Eigennamen, Zahlenformat-Platzhalter oder XML-Referenzen.
* **OS-Einstiege & Berechtigungen:** App-Shortcuts (`add`, `btc`, `search`) warten sauber auf `!locked && state.loaded` mit `Tab.Overview` im Back-Stack; abgelehnte `POST_NOTIFICATIONS`-Berechtigung zeigt Hinweis und Sprung in `ACTION_APP_NOTIFICATION_SETTINGS`.
* **CRUD-Kaskaden:** `deleteBooking` bereinigt verknüpfte `repayments` (`ON DELETE CASCADE`) sowie Sparziel-Transfers (`moveGoalMoney`) und stellt beides bei «Rückgängig» sauber wieder her; Ausblenden einer Kategorie belässt bestehende Buchungen intakt.

### Blinde Flecken

* **Keine Testdateien im Export:** `EXPORT-MANIFEST` exportiert nur `app/src/main` (`TEST-COVERAGE-INDEX`: keine Testdateien gefunden). Bestehende Unit- und UI-Tests (`AppFlowTest`, `BackupRoundTripTest`, `MigrationTest`, `LangTest`, `DueList`-Tests usw.) konnten nicht ausgeführt oder eingesehen werden.
* **Laufzeit-, OS- & API-Verhalten:** Echte Android-Prozessbeendigung (Process Death), WorkManager-Verzögerungen durch Doze-Mode, SAF-Ordnerberechtigungen auf realen Geräten sowie Live-Antworten von Bitpanda, CoinGecko, Kraken und der EZB sind statisch nicht abschliessend verifizierbar.

---

## Pflicht-Output 2: Seitenübergreifender Zahlen-, Listen- & Klartext-Formel-Spiegel

| Kennzahl / Liste | Klartext-Formel (Was der Code buchstäblich rechnet/filtert) | 4-Fälle-Check (Leer / Normal / >100 % / Gegenbewegung) | Konsistenz über Screens | Fund-IDs |
|---|---|---|---|---|
| **Frei bis zum Lohn** (`FreeToSpend.compute`, `BudgetViewModel.freeToSpend`) | `raw = bankBalance - offene Fixkosten vor payday (eigener Anteil) - reserved (0 mit Sparkonto, sonst sum(goals.saved)) - vorerfasste Abgänge bis payday (ohne BTC bei Dauerauftrag & ohne Sparziel-Anteil) - max(0, saveTarget - setAside) (0 falls salaryPending) + refundDue`; `free = max(0, raw)`, `shortfall = max(0, -raw)`, `perDay = free / max(1, Tage)` | **Leer:** ohne `salaryDay` -> `null`; bei `balance = 0` -> `free = 0`. **Normal:** korrekt. **>100 %:** `setAside > saveTarget` -> `missing = 0`; `raw < 0` -> `free = 0`, `shortfall = -raw`. **Grenze:** Lohn am Lohntag offen -> rechnet bis heute; aber Lohntag 1./2. am Wochenende ordnet Tage falsch zu (`FG-036`) und BTC-Sparplan-Änderung verfälscht `bankBalance` (`FG-028`). | Konsistent zwischen Kopf und `FreeDetails`; abhängig von `bankBalance` (`FG-028`) und `PayPeriods` (`FG-036`). | `FG-025`, `FG-026`, `FG-028`, `FG-036` |
| **Gespart (laufend «erwartet»)** (`SavingsScreen`, `YearPlan.rest`, `OverviewScreen`) | `saved = sum(savingsIncome) - sum(savingsExpense)` im Lohnmonat. Laufend mit Plan: `expected = saved + offener Lohn/13./Bonus - offene & überfällige Fixkosten (eigener Anteil, abzgl. Fixkosten-Rückzahlung) - sum(Monatsbudgets * Resttage / Gesamttage, gedeckelt auf Budget-Rest)`. | **Leer:** `saved = 0`, `expected = null`, `rate = null`. **Normal:** korrekt. **>100 %:** überzogenes Budget zählt mit `0` Rest; Rückerstattung > Ausgaben -> `expenses < 0`. **Gegenbewegung:** Sparziel-Ausgabe (`fromGoal`) und BTC-Kauf mindern «Gespart» nicht. | Konsistent zwischen Übersicht (goldene Zeile), Lohnmonat und Jahresübersicht (laufender Monat). | `FG-026`, `FG-036` |
| **Kontostände & Gesamtvermögen** (`UiState.balance`, `bankBalance`, `savingsBalance`, `netWorth`, `WealthSplit`) | `balance = opening + sum(ledger mit date <= heute: signed)`; `bankBalance = balance - btcAppRest`; `savingsBalance = savings.opening - sum(transfers mit date <= heute: signed)`; `netWorth = balance + savingsBalance + (btcValue ?: btcInvested)`. | **Leer:** alle `0`. **Normal:** Überträge vermögensneutral. **>100 % / Minus:** Konto im Minus fehlt in `WealthSplit` (`FG-030`). **Gegenbewegung:** Vorerfasstes zählt erst ab Datum; BTC-Sparplan-Änderung verfälscht `btcAppRest`/`bankBalance` rückwirkend (`FG-028`). | `WealthSplit` weicht bei negativem Konto von `netWorth` ab (`FG-030`); Vermögenskurve ohne Lücken und mit ungenauem Kursdatum (`FG-031`). | `FG-026`, `FG-028`, `FG-030`, `FG-031` |
| **Bitcoin-Bestand, Ø Kaufkurs & Gewinn** (`Btc.position`, `BitcoinHeader`, `OverviewScreen.btcChange`) | Chronologisch nach `(date, id)`: Kauf addiert `sats` & `chf` (falls `chf > 0` zu `costSats`/`cost`, sonst `free`). Verkauf kürzt anteilig (`sold = min(m.sats, total)`), `realized += anteiliger Erlös - anteilige Kosten`. `gain = value(costSats, kurs) - cost`; `% = abs(gain) * 1000 / invested`. | **Leer:** `sats = 0`, `gain = null`, keine Div/0. **Normal:** korrekt. **>100 %:** Prozent wird abgeschnitten statt gerundet (`FG-029`). **Gegenbewegung:** Verkauf vor erstem Kauf wird in `Btc.position` ignoriert, zählt aber als CHF-Erlös (`FG-038`). | Duplizierte Prozentrechnung in `OverviewScreen` & `BitcoinScreen` (`FG-029`); Startbestand-Regel widersprüchlich zwischen `SetupScreen` & `BtcOpeningDialog` (`FG-032`). | `FG-029`, `FG-032`, `FG-033`, `FG-035`, `FG-038` |
| **Noch zu verteilen (Budgetplan)** (`BudgetPlan.compute`, `CategoriesScreen`) | `income = salary + salary13/12 + bonus/12`; `distributable = income - sum(aktive Fixkosten ownPerMonth) - btcPerMonth - max(0, goal - btcPerMonth)`; `rest = distributable - (monthlyBudgets + yearlyBudgetsPerMonth)`. | **Leer:** ohne Lohn -> `null`. **Normal:** korrekt. **>100 %:** `rest < 0` zeigt «Zu viel verteilt» (kein Clamping). **Gegenbewegung:** Änderungen gelten ab gewähltem Monat (`budgetAt`). | Konsistent zwischen `CategoriesScreen` und Warnung im Lohnmonat. | `FG-050` |
| **Buchungen nach Tag & Suche/Filter** (`BookingsScreen`, `BookingFilter`) | Monatsansicht: `ledger` nach Kalendermonat (`onBookingsPage`), Seite nach laufendem Monat bündelt alles `> thisMonth`. Gebucht `date DESC, id DESC`; Vorerfasst `date ASC`. Suche über alle Monate (`matches` AND `matchesQuery`). | **Leer:** sauber getrennt zwischen «Noch keine Buchungen» und «Nichts gefunden». **Normal:** korrekt. **Extrem:** `minAmount > maxAmount` ergibt still 0 Treffer (`FG-040`). **Gegenbewegung:** In Suche zählt Kopfsumme BTC (`ALL`) bzw. schliesst Rückerstattungen aus (`INCOME`), während Tages-/Monatssummen anders rechnen (`FG-041`, `FG-043`). | Kopfsumme vs. Gruppen-Zwischensummen in der Suche inkonsistent (`FG-041`, `FG-043`); Sprung zu `FilteredBookingsScreen` weicht bei Sparziel-Ausgaben ab (`FG-042`). | `FG-040`, `FG-041`, `FG-042`, `FG-043`, `FG-065` |
| **Letzte Bewegungen** (`OverviewScreen`) | `state.ledger.filter { it.date <= today }.take(5)` (neueste zuerst, inkl. Überträge & BTC, ohne Vorerfasstes). | **Leer:** Abschnitt ausgeblendet. **Normal:** max. 5 Einträge bis heute. **Gegenbewegung:** nach Mitternacht ohne Neustart noch alter Tag (`FG-026`). | Konsistent mit `BookingsScreen` (bis heute). | `FG-026` |
| **Fällig** (`DueList.compute`, `OverviewScreen`) | Lohn (bis 3 Mt.), 13. Lohn (2 Mt. Fenster), aktive Fixkosten mit `payDate(nextDue) <= today`, BTC-Kauftag (bis 4 Wo.), abzgl. bereits erkannter Buchungen (`matched`); sortiert `date ASC`, danach offene Sparziel-Vorschläge nach letztem Lohn. | **Leer:** Abschnitt ausgeblendet. **Normal:** Top 3, Rest aufklappbar. **Extrem:** `BTC_WEEKDAY` ausserhalb `1..7` crasht (`FG-027`). **Grenze:** Lohntag 1./2. am Wochenende bricht Abhaken/Fälligkeit (`FG-025`). | Identische Rechnung für Übersicht und `ReminderWorker`. | `FG-004`, `FG-017`, `FG-019`, `FG-025`, `FG-027` |
| **Fixkosten im Lohnmonat** (`FixedMonth.items`, `SavingsScreen`) | Aktive Fixkosten in `[pay.start(m), pay.end(m)]` (ohne im Nachbarmonat gebuchte), max. 1 Buchung pro Fixkost (`pinned` -> `NAME` -> `EXACT` -> `CLOSE` -> `LOOSE_NAME` -> `LOOSE`). Sortiert nach `mine DESC`. | **Leer:** Link zu «Mein Plan». **Normal:** bezahlt/vorerfasst/offen sauber getrennt. **Abweichung:** bietet «Betrag übernehmen» / «Nein». **Grenze:** Lohntag 1./2. am Wochenende verschiebt Periode (`FG-036`). | Konsistent mit `FreeToSpend` (`FixedMonth.settled`) und `FixedDetailScreen`. | `FG-036` |
| **Offene Rückzahlungen** (`RepaymentsScreen`) | `entries.filter { it.openRefund > 0 && it.date <= today }`, sortiert `date ASC, id ASC`. | **Leer:** `EmptyState`. **Normal:** Einzelne offene vorausgewählt. **Gegenbewegung:** Teilrückzahlung reduziert `openRefund`; «Rest übernehme ich» erhöht eigenen Anteil. | Konsistent mit Kontenkachel auf Übersicht. | `FG-026` |
| **Auswertung** (`AnalysisScreen`) | Lohnmonat oder Kalenderjahr; nach Kategorie (`spentByCategory() > 0`) oder nach «Zahlung an» (`ShopRanking.compute > 0`), sortiert `amount DESC`, Top 10 + «Alle N anzeigen». | **Leer:** «Keine Ausgaben». **Normal:** korrekt. **Gegenbewegung:** Netto negative Kategorien/Geschäfte werden ausgeblendet; Kopf zeigt stets `byCategory`-Summe auch in der «Zahlung an»-Ansicht (`FG-044`). | Kopfsumme kann von sichtbarer «Zahlung an»-Rangliste abweichen (`FG-044`). | `FG-044`, `FG-056` |
| **Jahresübersicht** (`YearScreen`, `YearPlan.compute`, `YearPlan.balances`) | 12 Lohnmonate (`Jan`–`Dez`): vergangen gebucht, laufend gebucht + `Rest`, kommend Plan (`inMonth`, Jahresbudgets bei 13./Bonus, Sparkonto-Übertrag mit 12-Monats-Vorausschau). | **Leer:** leere Monate vor erster Buchung abgeschnitten. **Normal:** korrekt. **Minus:** Warnkarte «Im <Monat> fehlen …». **Grenze:** Lohntag 1./2. am Wochenende (`FG-036`). | Rechnet wie Lohnmonat und Projektion (mit `YearPlan.Plan`). | `FG-036`, `FG-065` |

---

## Pflicht-Output 3: Priorisiertes Funktions-, Logik- & Wording-Backlog

| ID | Prio | Nachweis | Kategorie | Wo (Screen & Datei) | Heute (Ist-Verhalten) | Soll (Beabsichtigtes Verhalten) | Aufwand |
|---|---|---|---|---|---|---|---|
| `FG-001` | P0 | `[Belegt]` | Verdrahtung | App-Sperre: `BudgetApp.kt`, `InputSheet.kt`, `LockScreen.kt` (bekannt: BL-001) | Offene Eingabefenster (`ModalBottomSheet`) und Menüs bleiben über dem Sperrbildschirm sichtbar und bedienbar; «Zurück» wirkt auf die Seite darunter. | Sperrbildschirm überdeckt alle Fenster/Menüs und fängt die Zurück-Geste ab. | Mittel |
| `FG-002` | P0 | `[Belegt]` | Verdrahtung | App-Sperre: `BudgetApp.kt` (bekannt: BL-002) | `locked` überlebt Neuaufbau als `false`, `stoppedAt` geht verloren (`0L`): App öffnet nach Process Death entsperrt. | Bei aktiver App-Sperre nach jedem Neuaufbau gesperrt starten oder `stoppedAt` persistent sichern. | Klein |
| `FG-010` | P0 | `[Belegt]` | Sync | «Beträge verbergen»: `SavingsAccountScreen.kt`, `BalanceDialog.kt`, `ProjectionScreen.kt`, `EditBookingScreen.kt`, `Goals.kt`, `BtcOpeningDialog.kt` (bekannt: BL-003) | Kontostände, Lohn-/Bonus-Schnitt, BTC-Bestand und Sparziel-Stände stehen in fertigen Texten im Klartext; Sparkonto-Feld ist vorausgefüllt. | Fertige Texte über `money()` / `•••• BTC` verbergen; Sparkonto-Stand-Feld leer lassen. | Mittel |
| `FG-028` | P0 | `[Belegt]` | Zahlen | Bitcoin-Sparplan: `util/BtcStanding.kt`, `ProjectionScreen.kt`, `BudgetViewModel.kt` (bekannt: BL-004) | Neuer Monatsbetrag gilt rückwirkend für alle Monate seit `from` und verfälscht `btcAppRest`, `bankBalance` und «Frei bis zum Lohn»; neues `from` löscht alten Rest. | «Gilt ab» wie beim Lohn (`AmountSteps`); bisheriger Rest bleibt erhalten. | Mittel |
| `FG-003` | P1 | `[Belegt]` | Verdrahtung | Buchung bearbeiten: `EditBookingScreen.kt` (bekannt: BL-007) | «Heute nochmals» verwirft ungespeicherte Änderungen ohne Rückfrage und kopiert die alte Buchung. | Bei `dirty` zuerst nachfragen, ob Änderungen verworfen werden sollen. | Klein |
| `FG-004` | P1 | `[Belegt]` | Verdrahtung | Fälliger Posten: `EditBookingScreen.kt` (bekannt: BL-008) | «Überspringen» verwirft eingetippte Änderungen ohne Rückfrage. | Bei `dirty` zuerst nachfragen. | Klein |
| `FG-007` | P1 | `[Belegt]` | Verdrahtung | Übersicht -> Einstellungen: `OverviewScreen.kt`, `SettingsScreen.kt` (bekannt: BL-031) | «Beheben», «Sichern» und Bitpanda-Schlüssel-Hinweis öffnen `SettingsScreen` ganz oben. | Direkt zum jeweiligen Abschnitt (Datensicherung / Auto-Backup / Bitcoin-Kurs) scrollen. | Klein |
| `FG-011` | P1 | `[Belegt]` | Sync | «Beträge verbergen»: `BalanceDialog.kt`, `ProjectionScreen.kt`, `EditBookingScreen.kt`, `Goals.kt`, `CategoriesScreen.kt` (bekannt: BL-029) | Sekundäre fertige Texte (Unterschied zur Bank, BTC-Menge in 5 Jahren, Favoriten, Anteile, Aufteilen, bisherige Beträge) bleiben im Klartext sichtbar. | Alle fertigen Texte mit Beträgen/BTC-Mengen bei aktivem Masking verbergen. | Mittel |
| `FG-012` | P1 | `[Belegt]` | Sync | Buchung erfassen: `EditBookingScreen.kt` (bekannt: BL-033) | Wechsel von Fremdwährung (z. B. MXN 500) auf «Bitcoin» übernimmt still «CHF 500». | Betrag beim Wechsel auf Bitcoin umrechnen oder Feld leeren. | Klein |
| `FG-013` | P1 | `[Belegt]` | Sync | Fixkost erfassen: `ProjectionScreen.kt` (`FixedCostScreen`) (bekannt: BL-011) | Alle Felder nutzen `remember` statt `rememberSaveable`; bei Neuaufbau (z. B. Theme-Wechsel) sind Eingaben weg. | Alle Eingabefelder mit `rememberSaveable` sichern. | Klein |
| `FG-015` | P1 | `[Belegt]` | Verdrahtung | Fixkost erfassen: `ProjectionScreen.kt` (`FixedCostScreen`) (bekannt: BL-009) | Kein Doppelklick-Schutz auf «Speichern»; zwei schnelle Tipps legen zwei Fixkosten an und rufen zweimal `onBack()` auf. | `saving`-Sperre wie in `EditBookingScreen` einbauen. | Klein |
| `FG-016` | P1 | `[Belegt]` | Daten | Sparkonto einrichten: `BudgetViewModel.kt` (`setupSavings`) (bekannt: BL-009) | Prüft nur gegen `state.value.savings != null`; zwei schnelle Aufrufe legen zwei `SAVINGS`-Konten an. | In einer DB-Transaktion prüfen, dass noch kein `SAVINGS`-Konto existiert. | Klein |
| `FG-017` | P1 | `[Belegt]` | Verdrahtung | Schreiben/Aktionen: `BudgetViewModel.kt`, `EditBookingScreen.kt` (bekannt: BL-009) | Kein Doppelklick-Schutz bei `DueKind.GOAL`, `bookDifference`, `addToGoal`, `autoBackupIfDue` und «Heute nochmals». | Schreibvorgänge gegen doppelte Auslösung absichern. | Mittel |
| `FG-018` | P1 | `[Belegt]` | Daten | Kontostand abgleichen: `BudgetViewModel.kt` (`setOpeningBalance`, `setSavingsBalance`) (bekannt: BL-010) | «Startsaldo anpassen» überschreibt den alten Wert ohne Bestätigung und ohne «Rückgängig». | Snackbar mit «Rückgängig» wie beim Buchen des Unterschieds. | Klein |
| `FG-025` | P1 | `[Belegt]` | Zahlen | Fällig / Lohntag: `BudgetViewModel.kt` (`handleDue`), `Recurring.kt`, `DueList.kt` (bekannt: BL-005) | Bei Lohntag 1./2. am Wochenende speichert «Überspringen» den Vormonat; Lohn/13./Sparziel-Vorschlag bleiben fällig oder zählen falsch. | Ziel-Lohnmonat im `DueItem` mitführen; `openSalaryMonths` prüft auch den nächsten Monat. | Mittel |
| `FG-027` | P1 | `[Belegt]` | Daten | Fällig / Mitteilungen: `DueList.kt` (`compute`) (bekannt: BL-006) | Ungültiger `BTC_WEEKDAY` (ausserhalb `1..7`) wirft unbehandelte `DateTimeException` beim App-Start und im `ReminderWorker`. | Wert auf `1..7` prüfen (`takeIf { it in 1..7 }`), ungültige Werte ignorieren. | Klein |
| `FG-036` | P1 | `[Belegt]` | Zahlen | Lohnmonat: `util/PayPeriod.kt` (`of`) (bekannt: BL-005) | Fällt Lohntag 1./2. aufs Wochenende (Start am Freitag im Vormonat), ordnet `of(d)` diese Tage fälschlich dem alten Lohnmonat zu. | Auch `start(m.plusMonths(1))` prüfen (`if (!d.isBefore(start(m.plusMonths(1)))) m.plusMonths(1)`). | Klein |
| `FG-038` | P1 | `[Belegt]` | Zahlen | Bitcoin-Verkauf: `util/Btc.kt`, `EditBookingScreen.kt` (bekannt: BL-034) | Prüft Verkaufsmenge nur gegen heutigen Bestand statt Bestand am gewählten Tag; Verkauf vor erstem Kauf wird ignoriert, CHF zählt aber. | Bestand am gewählten Datum `dateEpoch` prüfen; Verkauf darf Bestand an diesem Tag nicht übersteigen. | Mittel |
| `FG-039` | P1 | `[Belegt]` | Daten | Vermögenskurve: `BudgetViewModel.kt` (`monthPrices`) (bekannt: BL-006) | Unlesbarer Monat in `btc_month_prices` (beschädigte Sicherung) wirft `DateTimeParseException` beim App-Start. | `runCatching { YearMonth.parse(it.month) }.getOrNull()` nutzen und beim Import validieren. | Klein |
| `FG-041` | P1 | `[Belegt]` | Listen | Buchungen Suche: `BookingsScreen.kt` (`sumText`) | Bei `TypeFilter.ALL` zählt die Kopfsumme Bitcoin-Käufe als negativ (`ownSigned`), während Monats- und Tagessummen darunter Bitcoin ausschliessen. | Bitcoin-Behandlung zwischen Kopfsumme und Gruppen-Zwischensummen angleichen. | Klein |
| `FG-043` | P1 | `[Belegt]` | Listen | Buchungen Suche: `BookingsScreen.kt` (`sumText`, `monthSums`, `daySum`) | Bei `TypeFilter.INCOME` listet die Suche Rückerstattungen auf; Kopfsumme rechnet `savingsIncome` (0), Gruppen-Zwischensummen rechnen `ownSigned` (positiv). | Filter, Kopfsumme und Gruppen-Zwischensummen bei «Einnahmen» auf dieselbe Logik bringen. | Klein |
| `FG-046` | P1 | `[Belegt]` | Daten | Datensicherung Import: `data/Backup.kt` (`import`) (bekannt: BL-061) | Import übernimmt `amount <= 0`, ungültige `BookingKind`-Werte sowie verwaiste `goalId`/`fixedId`/`bookingId`-Referenzen ungeprüft. | Invarianten (`amount > 0`, gültiges `kind`) prüfen und fehlende Referenzen bereinigen. | Mittel |
| `FG-048` | P1 | `[Belegt]` | Daten | Backup-Passwort: `BudgetViewModel.kt` (`setBackupPassword`) (bekannt: BL-064) | Schlägt das Ändern des Passworts fehl, wird `_passwordOn` bis zum Neustart `false` (unverschlüsselte Backups); alte ungeschützte Auto-Backups bleiben im Ordner. | Bei Fehler alten Status beibehalten; Hinweis oder Aufräumen alter ungeschützter Dateien. | Klein |
| `FG-050` | P1 | `[Belegt]` | Wording | Mein Plan & Projektion: `PlanScreen.kt`, `ProjectionScreen.kt` | «So wird gerechnet» behauptet pauschal, Ausgaben in Kategorien mit Fixkost zählten nicht noch einmal als übrige Ausgaben (veraltet; Monatsbudgets zählen zusätzlich). | Erklärung an die tatsächliche Budget-Regel (Monatsbudget zusätzlich, Jahresbudget abzüglich Fixkosten) anpassen. | Klein |
| `FG-051` | P1 | `[Belegt]` | Wording | Ersteinrichtung Import-Fehler: `BudgetApp.kt` (bekannt: BL-049) | Fehlermeldung nennt «Die Einrichtung findest du danach unter Zahnrad → Sicherung wiederherstellen» (dort liegt nur das Einlesen). | Text korrigieren: «Eine Sicherung kannst du später in den Einstellungen wiederherstellen.» | Klein |
| `FG-056` | P1 | `[Belegt]` | Wording | Mehrere Screens: `SavingsScreen.kt`, `BookingsScreen.kt`, `OccasionScreens.kt`, `AnalysisScreen.kt`, `MonthBookings.kt` (bekannt: BL-032) | Alte Begriffe «Geschäft» und «Bezeichnung» statt der neuen Feldnamen «Zahlung an» und «Wofür». | Einheitlich auf die aktuellen Feldnamen umstellen. | Klein |
| `FG-060` | P1 | `[Belegt]` | Wording | Buchung speichern: `BudgetViewModel.kt` (`saveBooking`, `budgetHint`) (bekannt: BL-030) | Keine Bestätigung nach dem Speichern von Einnahmen oder Ausgaben ohne Budget (besonders unklar bei «Und nächste»). | Kurze Bestätigung «Gespeichert» anzeigen, wenn kein Budget-Hinweis erscheint. | Klein |
| `FG-062` | P1 | `[Belegt]` | Wording | Bitpanda-Schlüssel: `BitpandaKeyDialog.kt`, `CategoryIcons.kt`, `Texts.kt` (bekannt: BL-027) | Feld «Schlüssel» teilt sich den Key mit dem Werkzeug-Symbol und heisst auf Englisch «Spanner» / Spanisch «Llave de tuercas». | Eigener Schlüssel für das API-Key-Feld; Symbol in `CategoryIcons` als «Schraubenschlüssel» benennen. | Klein |
| `FG-063` | P1 | `[Belegt]` | Wording | Spanisch (`es-MX`): `Texts.kt`, `OverviewScreen.kt`, `Form.kt`, `BookingFilter.kt`, `EditBookingScreen.kt` (bekannt: BL-028) | Grammatik-/Genusfehler auf Spanisch: «faltan 1 día», «Todo» statt «Todas/Todos», «Ninguna» für männliches «Gasto fijo». | Eigene ganze Sätze / passende Genusformen pro Kontext in `Texts.kt` anlegen. | Klein |
| `FG-005` | P2 | `[Belegt]` | Verdrahtung | Passwort-Import: `BackupPassword.kt` (`ImportPasswordDialog`) (bekannt: BL-048) | «Wiederherstellen» ist bei leerem Passwort aktiv, tut beim Antippen aber nichts. | `enabled = pw.isNotEmpty()` am `FormConfirm` setzen. | Klein |
| `FG-006` | P2 | `[Belegt]` | Verdrahtung | Kategorie & Sparziel: `CategoriesScreen.kt`, `Goals.kt` (bekannt: BL-054) | «Ausblenden» / «Ziel abschliessen» schliessen das Fenster und verwerfen still zuvor geänderte Felder. | Änderungen mitspeichern oder vorab sichern. | Klein |
| `FG-008` | P2 | `[Belegt]` | Verdrahtung | Ersteinrichtung: `SetupScreen.kt` (bekannt: BL-049) | «Sicherung wiederherstellen» ruft `onDone()` sofort auf, bevor der Import gelingt; bei Abbruch/Fehler landet man in der leeren App. | Einrichtung erst nach `BackupResult.Imported` beenden. | Klein |
| `FG-009` | P2 | `[Belegt]` | Verdrahtung | Sparziel & Fixkost: `Goals.kt`, `FixedDetailScreen.kt` (bekannt: BL-045) | Gelöschtes/fehlendes Objekt zeigt eine leere Seite ohne Text. | `EmptyState` anzeigen wie in `OccasionScreen`. | Klein |
| `FG-014` | P2 | `[Belegt]` | Sync | Eingabefenster & Fällig: alle `InputSheet`-Dialoge, `EditBookingScreen.kt` (bekannt: BL-057) | Felder in Bottom-Sheets und `fromDue` nutzen `remember` statt `rememberSaveable` und gehen bei Neuaufbau verloren. | Auf `rememberSaveable` umstellen. | Mittel |
| `FG-019` | P2 | `[Belegt]` | Daten | Fällig (Sparziel): `BudgetViewModel.kt` (`handleDue`) (bekannt: BL-052) | «Rückgängig» ohne Sparkonto setzt `GOAL_DONE_PREFIX` auf `""` statt auf `oldDone ?: ""`. | Vorherigen Wert `oldDone ?: ""` wiederherstellen. | Klein |
| `FG-020` | P2 | `[Belegt]` | Daten | Rückgängig: `BudgetViewModel.kt`, `ProjectionScreen.kt` (bekannt: BL-053) | Kein «Rückgängig» bei BTC-Startbestand entfernen/ändern, Kategorie ausblenden, Einzahlen ohne Sparkonto und Szenario zurücksetzen. | Snackbar mit «Rückgängig» ergänzen. | Mittel |
| `FG-021` | P2 | `[Belegt]` | Daten | Einkauf aufteilen: `EditBookingScreen.kt` (bekannt: BL-059) | Zwei getrennte `saveBooking`-Aufrufe statt einer atomaren Transaktion. | Beide Buchungen in einer `db.withTransaction`-Methode speichern. | Klein |
| `FG-022` | P2 | `[Belegt]` | Sync | Übersicht Kopf: `OverviewScreen.kt` (bekannt: BL-044) | «Lohntag in Mein Plan eintragen» kann beim Start kurz aufblitzen, bevor `freeToSpend` erstmals emittiert hat. | Ladezustand von `freeToSpend` sauber vom Zustand «kein Lohntag» trennen. | Klein |
| `FG-023` | P2 | `[Belegt]` | Sync | Bitpanda-Schlüssel: `PriceService.kt`, `BitpandaKeyDialog.kt` (bekannt: BL-051) | HTTP 403 im Betrieb setzt `bpRejected` nicht; «Abbrechen» während «Wird geprüft …» bricht das Speichern nicht ab. | 403 wie 401 behandeln; Abbruch-Flag vor dem Speichern prüfen. | Klein |
| `FG-024` | P2 | `[Belegt]` | Sync | Fremdwährung offline: `FxService.kt`, `EditBookingScreen.kt` (bekannt: BL-046) | `refresh()` unterscheidet «frisch» nicht von «offline/Fehler»; kein Lade-/Fehlerstatus und kein erneuter Versuch im UI. | Status unterscheiden und Antippen der Kurszeile zum Neuladen anbieten. | Mittel |
| `FG-026` | P2 | `[Belegt]` | Sync | Mitternacht-Wechsel: `BudgetViewModel.kt` (`state`, `plan`) (bekannt: BL-043) | `state` und `plan` beobachten `today` nicht; bleibt die App über Mitternacht offen, rechnen Kontostand, Lohnmonat und Plan mit gestern weiter. | `today`-Flow in `state` und `plan` einbinden und um Mitternacht aktualisieren. | Mittel |
| `FG-029` | P2 | `[Belegt]` | Zahlen | Bitcoin-Gewinn %: `OverviewScreen.kt` (`btcChange`), `BitcoinScreen.kt` (`BitcoinHeader`) (bekannt: BL-037) | Prozentrechnung ist an zwei Stellen dupliziert und schneidet ab statt zu runden (9.99 % -> 9.9 %). | Gemeinsame Hilfsfunktion mit kaufmännischer Rundung verwenden. | Klein |
| `FG-030` | P2 | `[Belegt]` | Zahlen | Vermögensaufteilung: `SavingsScreen.kt` (`WealthSplit`) (bekannt: BL-038) | Ein Konto im Minus wird ausgefiltert; die Teilbeträge addieren sich nicht mehr zum Gesamtvermögen darüber. | Konto im Minus als eigene Zeile ohne Prozent anzeigen. | Klein |
| `FG-031` | P2 | `[Belegt]` | Zahlen | Vermögenskurve: `SavingsScreen.kt` (`netWorthByMonth`), `Charts.kt` (`NetWorthLine`), `BudgetViewModel.kt` (bekannt: BL-039) | Fehlende Kurs-Monate rücken auf der X-Achse zusammen; «Ende <Monat>» kann einen Kurs von Anfang Monat zeigen. | Zeitliche Lücken erhalten und Kursdatum klar benennen. | Mittel |
| `FG-032` | P2 | `[Belegt]` | Zahlen | Bitcoin-Startbestand: `SetupScreen.kt`, `BtcOpeningDialog.kt` (bekannt: BL-041) | Zwei Regeln für leeres Kaufbetrag-Feld (`0L` in `SetupScreen`, heutiger Kurswert in `BtcOpeningDialog`); `0` öffnet als «0.00» statt leer. | Eine einheitliche Regel an beiden Orten; `0` als leeres Feld anzeigen. | Klein |
| `FG-033` | P2 | `[Belegt]` | Zahlen | Betrags-/BTC-Parser: `util/Money.kt` (`parse`), `util/Btc.kt` (`parse`) (bekannt: BL-042) | Keine Obergrenze vor der Multiplikation; überlange Eingaben führen still zu `Long`-Overflow. | Plausible Obergrenze prüfen (z. B. 9 Stellen CHF, 21 Mio. BTC) und sonst `null` liefern. | Klein |
| `FG-034` | P2 | `[Belegt]` | Zahlen | Eingaben Lohn/Reserve/Setup: `ProjectionScreen.kt` (`SalaryDialog`, `VariableDialog`), `SetupScreen.kt` (bekannt: BL-040) | Negative Beträge werden ohne Fehler akzeptiert (negative Reserve erhöht geplantes Sparen). | Nur Beträge `> 0` (Lohn) bzw. `>= 0` (Reserve, BTC-Kaufbetrag) zulassen. | Klein |
| `FG-035` | P2 | `[Belegt]` | Zahlen | Bitcoin-Kurs-Check: `util/PriceCheck.kt` (`choose`) (bekannt: BL-036) | Allerster Kurs wird ungeprüft übernommen; bei >30 %-Sprung mit nur einer Quelle zeigt das UI «(offline)». | Erstkurs mit zweiter Quelle abgleichen; unbestätigten Sprung als eigenen Status melden. | Mittel |
| `FG-037` | P2 | `[Belegt]` | Zahlen | Fremdwährungskurs-Alter: `util/Fx.kt` (`rate`), `BudgetViewModel.kt` (`duplicateBooking`) (bekannt: BL-035) | Sehr alte oder weit entfernte EZB-Kurse gelten stillschweigend ohne Hinweis; auch beim Duplizieren ohne Kurs. | Veralteten Kurs als «ungefähr» kennzeichnen und beim Duplizieren in der Meldung nennen. | Klein |
| `FG-040` | P2 | `[Belegt]` | Listen | Buchungen Filter: `BookingFilter.kt` (`BookingFilterPage`) (bekannt: BL-047) | Ungültige Beträge werden still ignoriert; «Ab CHF» > «Bis CHF» liefert kommentarlos 0 Treffer. | Fehler am Feld anzeigen und Grenzen wie beim Datum gegenseitig anpassen. | Klein |
| `FG-042` | P2 | `[Belegt]` | Listen | Buchungen -> Teilansicht: `MonthBookings.kt` (`FilteredBookingsScreen`), `BookingsScreen.kt` | Kopf von `BookingsScreen` zählt `listExpense` (inkl. Sparziel-Anteil), `FilteredBookingsScreen` zeigt als Hauptzahl nur `savingsExpense` (Zahl springt). | Einheitliche Hauptzahl zwischen `BookingsScreen` und `FilteredBookingsScreen(part = EXPENSE)`. | Klein |
| `FG-044` | P2 | `[Belegt]` | Listen | Auswertung: `AnalysisScreen.kt` | Kopf zeigt immer `byCategory.sumOf { it.amount }`, auch in der «Zahlung an»-Ansicht; netto negative Einträge werden ausgeblendet. | Kopfsumme an die aktive Ansicht anpassen oder netto negative Kategorien/Geschäfte konsistent behandeln. | Klein |
| `FG-045` | P2 | `[Belegt]` | Daten | Umschalter in Formularen: `PlanScreen.kt`, `ProjectionScreen.kt`, `EditBookingScreen.kt`, `CategoriesScreen.kt` (bekannt: BL-055, BL-056) | Wechsel zwischen `%` und `CHF` löscht Eingaben; Wechsel «Pro Monat» / «Pro Jahr» behält dieselbe Zahl. | Eingaben pro Modus merken; bei Monat/Jahr Betrag ×12 bzw. ÷12 vorschlagen. | Mittel |
| `FG-047` | P2 | `[Belegt]` | Daten | Datensicherung Import-Fehler: `data/Backup.kt` (`import`), `BudgetViewModel.kt` (bekannt: BL-062) | Fehlendes `"accounts"`-Feld und andere JSON-/DB-Fehler zeigen rohe englische Exception-Texte. | `optJSONArray("accounts")` nutzen und technische Fehler in verständliche deutsche Meldungen übersetzen. | Klein |
| `FG-049` | P2 | `[Belegt]` | Daten | Automatische Sicherung: `BudgetViewModel.kt` (`setAutoFolder`, `autoBackupIfDue`) (bekannt: BL-050) | Fehlgeschlagene persistente Ordner-Freigabe wird verschluckt; jeder Schreibfehler heisst pauschal «Ordner nicht mehr erreichbar». | Freigabe-Fehler sofort melden; Speicherplatz- und Ordnerfehler unterscheiden. | Klein |
| `FG-052` | P2 | `[Belegt]` | Wording | Buchung erfassen: `EditBookingScreen.kt` (bekannt: BL-082) | Ungültige Betragseingabe meldet «Betrag fehlt»; Zweitknopf «Und nächste» nennt «Speichern» nicht. | Bei nicht-leerem ungültigem Text «Ungültiger Betrag» zeigen; Knopf klarer benennen. | Klein |
| `FG-053` | P2 | `[Belegt]` | Wording | Import-Bestätigung: `SettingsScreen.kt`, `BudgetApp.kt`, `Backup.kt` (bekannt: BL-063) | Meldung nach Wiederherstellung nennt nur Buchungen und Bitcoin-Einträge. | Auch Fixkosten, Sparziele und Überträge in `Backup.Summary` und Bestätigung nennen. | Klein |
| `FG-054` | P2 | `[Belegt]` | Wording | Bitcoin-Seite: `BitcoinScreen.kt` (bekannt: BL-083) | Keine Erklärung, dass Gewinn und Ø Kaufkurs ohne Gebühren und ohne unbewerteten Startbestand gerechnet sind. | «So wird gerechnet» am Seitenende ergänzen. | Klein |
| `FG-055` | P2 | `[Belegt]` | Wording | Übersicht Kopf: `OverviewScreen.kt` (bekannt: BL-086) | Screenreader-Text nennt noch den alten Namen «Zum Monat» (EN: «Go to Month», ES: «Ir a Mes»). | Auf «Zum Lohnmonat» / «Go to Pay month» / «Ir a Mes de pago» aktualisieren. | Klein |
| `FG-057` | P2 | `[Belegt]` | Wording | Sparziele: `Goals.kt`, `BudgetViewModel.kt` (bekannt: BL-077) | Vermischung von «eingelöst» / «Eingelöst» und «abschliessen» / «abgeschlossen» (ES: «cumplidas» / «cerrada»). | Durchgehend einen Begriff in allen Sprachen verwenden. | Klein |
| `FG-058` | P2 | `[Belegt]` | Wording | Monats-Sparziel: `PlanScreen.kt`, `CategoriesScreen.kt`, `OverviewScreen.kt`, `SavingsScreen.kt` (bekannt: BL-078) | Drei Namen für dasselbe Konzept: «Sparziel pro Monat», «Monats-Sparziel», «Ziel». | Einheitlich «Sparziel pro Monat» verwenden. | Klein |
| `FG-059` | P2 | `[Belegt]` | Wording | Mehrere Screens: `PlanScreen.kt`, `ProjectionScreen.kt`, `SetupScreen.kt`, `BalanceDialog.kt`, `SavingsAccountScreen.kt`, `AnalysisScreen.kt`, `CategoriesScreen.kt`, `SavingsScreen.kt` (bekannt: BL-079) | Uneinheitliche Ausdrücke: «13. Lohn» vs. «13. Monatslohn», «E-Banking/Bank-App/Bank», «ohne/kein Budget», «/ Mt.» vs. «pro Monat», «Trag/Trage». | Je einen einheitlichen Ausdruck festlegen. | Klein |
| `FG-061` | P2 | `[Belegt]` | Wording | Mitteilungen: `notify/Reminders.kt` (bekannt: BL-081) | «Zum Erfassen antippen.» verstösst gegen die Regel «keine Tipp-Anleitungen». | Durch «Bereit zum Erfassen.» ersetzen oder weglassen. | Klein |
| `FG-064` | P2 | `[Belegt]` | Wording | Rechtschreibung & Satzstücke: `ProjectionScreen.kt`, `OverviewScreen.kt`, `YearScreen.kt`, `SetupScreen.kt`, `SettingsScreen.kt`, `BudgetViewModel.kt`, `Texts.kt` (bekannt: BL-080, BL-096) | Einzelne Komma-/Stilfehler («mehr aus als…», «Gespart in 2026», Pfeil `→`, fehlende Punkte) und >30 zusammengesetzte Satzstücke. | Rechtschreibung bereinigen und bei Änderungen auf ganze Sätze mit Platzhaltern umstellen. | Mittel |
| `FG-065` | P2 | `[Belegt]` | Wording | Zahlen- & Datumsformate: `BookingsScreen.kt`, `MonthBookings.kt`, `Common.kt`, `YearScreen.kt`, `PayPeriod.kt` (bekannt: BL-085, BL-086) | Vorzeichen in Suche vor «CHF» (`+CHF`), sonst danach (`CHF -`); «CHF» in `CategoryScreen`-Liste; Daten im Folge-/Vorjahr ohne Jahr (`Lang.date("d. MMM")`). | Einheitliche Vorzeichen- und Listenformatierung sowie `Dates.dayMonth` verwenden. | Klein |

---

### ID-Prüfung (Gemini)

* **Alle vergebenen IDs aus Pass 1–3:** `FG-001`, `FG-002`, `FG-003`, `FG-004`, `FG-005`, `FG-006`, `FG-007`, `FG-008`, `FG-009`, `FG-010`, `FG-011`, `FG-012`, `FG-013`, `FG-014`, `FG-015`, `FG-016`, `FG-017`, `FG-018`, `FG-019`, `FG-020`, `FG-021`, `FG-022`, `FG-023`, `FG-024`, `FG-025`, `FG-026`, `FG-027`, `FG-028`, `FG-029`, `FG-030`, `FG-031`, `FG-032`, `FG-033`, `FG-034`, `FG-035`, `FG-036`, `FG-037`, `FG-038`, `FG-039`, `FG-040`, `FG-041`, `FG-042`, `FG-043`, `FG-044`, `FG-045`, `FG-046`, `FG-047`, `FG-048`, `FG-049`, `FG-050`, `FG-051`, `FG-052`, `FG-053`, `FG-054`, `FG-055`, `FG-056`, `FG-057`, `FG-058`, `FG-059`, `FG-060`, `FG-061`, `FG-062`, `FG-063`, `FG-064`, `FG-065` (alle 65 IDs lückenlos im Backlog enthalten).
* **Fehlende IDs (weder im Backlog noch unter «Explizit entkräftet»):** keine.

---

## Pflicht-Output 4: Terminologie- & Wording-Korrekturtabelle

| ID | Wo (Screen & Datei/Key) | Aktuelles Wording | Problem / Abweichung zum Code | Exakter Textvorschlag (DE + weitere Sprachen) |
|---|---|---|---|---|
| `FG-050` | Mein Plan & Sparprojektion: `PlanScreen.kt`, `ProjectionScreen.kt` (`Texts.kt` `t33`, `t34`) | «… Ausgaben in Kategorien mit Fixkost zählen nicht noch einmal als übrige Ausgaben.» | Widerspricht `BudgetViewModel.budgetMap` / `plannedBudget`: Monatsbudgets gelten *zusätzlich* zu Fixkosten; nur Jahresbudgets ziehen Fixkosten ab. | **DE:** «Ein Monatsbudget in einer Kategorie mit Fixkost gilt zusätzlich zu den Fixkosten; bei Jahresbudgets werden die Fixkosten abgezogen.»<br>**EN:** “A monthly budget in a category with a fixed cost applies on top of the fixed costs; for yearly budgets, fixed costs are deducted.”<br>**ES:** “Un presupuesto mensual en una categoría con gasto fijo se suma a los gastos fijos; en los anuales, los gastos fijos se descuentan.” |
| `FG-051` | Ersteinrichtung (Import-Fehler): `BudgetApp.kt` (`Texts.kt` `t6`) | «{0} Die Einrichtung findest du danach unter Zahnrad → Sicherung wiederherstellen.» | Irreführend: Dort liegt nur das Einlesen einer Sicherung, nicht die Ersteinrichtung; zudem Pfeil im Fliesstext. | **DE:** «{0} Eine Sicherung kannst du später in den Einstellungen wiederherstellen.»<br>**EN:** “{0} You can restore a backup later in Settings.”<br>**ES:** “{0} Puedes restaurar un respaldo más adelante en Configuración.” |
| `FG-052` | Buchung erfassen: `EditBookingScreen.kt` (`Texts.kt` `t26`) | «Betrag fehlt» (auch bei unlesbarer Eingabe); Zweitknopf «Und nächste» | Bei nicht-leerem, ungültigem Text ist der Betrag nicht fehlend, sondern ungültig; «Und nächste» nennt im Deutschen das Speichern nicht. | **DE:** «Ungültiger Betrag» (wenn Text nicht leer); Knopf: «Speichern, nächste»<br>**EN:** “Invalid amount”; Button: “Save and next”<br>**ES:** “Monto inválido”; Botón: “Guardar y otro” |
| `FG-053` | Einstellungen & Ersteinrichtung (Import): `SettingsScreen.kt`, `BudgetApp.kt`, `Backup.kt` (`Texts.kt` `t6`) | «{0} Buchungen und {1} Bitcoin-Einträge wurden eingelesen.» | Verschweigt eingelesene Fixkosten, Sparziele und Überträge. | **DE:** «{0} Buchungen, {1} Bitcoin-Einträge, {2} Fixkosten, {3} Sparziele und {4} Überträge wurden eingelesen.»<br>**EN:** “{0} transactions, {1} Bitcoin entries, {2} fixed costs, {3} savings goals and {4} transfers were imported.”<br>**ES:** “Se importaron {0} movimientos, {1} registros de Bitcoin, {2} gastos fijos, {3} metas de ahorro y {4} transferencias.” |
| `FG-054` | Bitcoin-Seite: `BitcoinScreen.kt` | *(kein «So wird gerechnet» vorhanden)* | Seite nennt nicht, dass Gewinn und Ø Kaufkurs ohne Gebühren und ohne unbewerteten Startbestand gerechnet werden. | **DE:** «Gewinn und Ø Kaufkurs rechnen ohne Gebühren. Ein Startbestand ohne Kaufbetrag zählt zum Bestand, aber nicht zum Gewinn.»<br>**EN:** “Profit and avg. purchase price exclude fees. An opening balance without a purchase amount counts towards holdings, not profit.”<br>**ES:** “La ganancia y el precio promedio no incluyen comisiones. Un saldo inicial sin monto pagado cuenta en tu saldo, pero no en la ganancia.” |
| `FG-055` | Übersicht Kopf (Screenreader): `OverviewScreen.kt` (`Texts.kt` `t32`) | «Zum Monat» | Alter Tab-Name; der Bereich heisst seit 28.12.2026 «Lohnmonat». | **DE:** «Zum Lohnmonat»<br>**EN:** “Go to Pay month”<br>**ES:** “Ir a Mes de pago” |
| `FG-056a` | Lohnmonat -> Auswertung: `SavingsScreen.kt` (`Texts.kt` `t37`) | «Nach Kategorie oder Geschäft» | Alter Feldname «Geschäft»; auf der Zielseite heisst der Umschalter «Zahlung an». | **DE:** «Nach Kategorie oder Zahlung an»<br>**EN:** “By category or paid to”<br>**ES:** “Por categoría o pagado a” |
| `FG-056b` | Buchungen Suche: `BookingsScreen.kt` (`Texts.kt` `t20`) | «Bezeichnung oder Betrag» | Alter Feldname «Bezeichnung»; Ausgaben/Einnahmen haben «Zahlung an/von» und «Wofür». | **DE:** «Text oder Betrag»<br>**EN:** “Text or amount”<br>**ES:** “Texto o monto” |
| `FG-056c` | Anlass: `OccasionScreens.kt` (`Texts.kt` `t31`) | «Gehört zu jeder Buchung mit diesem Wort in der Bezeichnung» / «Bezeichnung mit «{0}» im Zeitraum» | Alter Feldname «Bezeichnung»; zweiter Text ist kein vollständiger Satz. | **DE:** «Gehört zu jeder Buchung mit diesem Wort in «Zahlung an» oder «Wofür».» / «Keine Buchung mit «{0}» in diesem Zeitraum.»<br>**EN:** “Includes every transaction with this word in ‘Paid to’ or ‘What for’.” / “No transaction with ‘{0}’ in this period.”<br>**ES:** “Incluye cada movimiento con esta palabra en “Pagado a” o “Para qué”.” / “Sin movimientos con “{0}” en este periodo.” |
| `FG-056d` | Auswertung & Teilansicht: `AnalysisScreen.kt`, `MonthBookings.kt` (`Texts.kt` `t26`) | «Ohne Bezeichnung» | Alter Feldname «Bezeichnung» in der Ansicht «Zahlung an». | **DE:** «Ohne «Zahlung an»»<br>**EN:** “Without ‘Paid to’”<br>**ES:** “Sin “Pagado a”” |
| `FG-057` | Sparziele: `Goals.kt`, `BudgetViewModel.kt` (`Texts.kt` `t7`, `t28`) | «eingelöst» / «Eingelöst» vs. «Ziel abschliessen» / «abgeschlossen» | Zwei Begriffe für denselben Endzustand (auf Spanisch ebenso gemischt: «cumplidas» vs. «cerrada»). | **DE:** Einheitlich «abgeschlossen» / «{0} abgeschlossen» / «Ziel abschliessen»<br>**EN:** “Closed” / “{0} closed” / “Close goal”<br>**ES:** “Cerrada” / “{0} cerradas” / “Cerrar meta” |
| `FG-058` | Kategorien, Übersicht, Lohnmonat: `CategoriesScreen.kt`, `OverviewScreen.kt`, `SavingsScreen.kt` (`Texts.kt` `t22`, `t32`, `t37`) | «Monats-Sparziel» / «Monats-Sparziel, noch offen» / «Ziel {0}» | Drei Namen für dasselbe Konzept aus «Mein Plan» («Sparziel pro Monat»). | **DE:** «Sparziel pro Monat» / «Sparziel pro Monat, noch offen»<br>**EN:** “Monthly savings goal” / “Monthly savings goal, still open”<br>**ES:** “Meta de ahorro al mes” / “Meta de ahorro al mes, pendiente” |
| `FG-059` | Mein Plan, Einrichtung, Abgleichen, Auswertung, Kategorien: `PlanScreen.kt`, `ProjectionScreen.kt`, `SetupScreen.kt`, `BalanceDialog.kt`, `SavingsAccountScreen.kt`, `AnalysisScreen.kt`, `CategoriesScreen.kt` | «13. Lohn», «laut E-Banking» / «laut Bank-App», «ohne Budget» / «kein Budget», «/ Mt.», «Trag zuerst…» | Uneinheitliche Ausdrücke für identische Konzepte. | **DE:** Einheitlich «13. Monatslohn», «laut Bank», «kein Budget», «/ Monat» (oder «pro Monat»), «Trage zuerst…»<br>**EN:** “13th salary”, “according to the bank”, “no budget”, “/ month”, “First enter…”<br>**ES:** “Aguinaldo”, “según el banco”, “sin presupuesto”, “/ mes”, “Primero ingresa…” |
| `FG-060` | Buchung speichern: `BudgetViewModel.kt` (`saveBooking`) | *(keine Meldung bei Einnahmen oder Ausgaben ohne Budget)* | Nutzer erhält keine Rückmeldung, dass gespeichert wurde (besonders kritisch bei «Und nächste»). | **DE:** «Gespeichert»<br>**EN:** “Saved”<br>**ES:** “Guardado” |
| `FG-061` | Mitteilungen: `notify/Reminders.kt` (`Texts.kt` `t5`) | «Zum Erfassen antippen.» | Verstösst gegen `CLAUDE.md` («keine «Tippe …»-Anleitungen»). | **DE:** «Bereit zum Erfassen.»<br>**EN:** “Ready to record.”<br>**ES:** “Listo para registrar.” |
| `FG-062a` | Bitpanda-Schlüssel: `BitpandaKeyDialog.kt` (`Texts.kt` `t8`) | «Schlüssel» (geteilt mit Werkzeug-Symbol -> EN «Spanner», ES «Llave de tuercas») | Falschübersetzung durch Schlüssel-Kollision in `Texts.kt`. | **DE:** «API-Schlüssel» (eigener Key)<br>**EN:** “API key”<br>**ES:** “Clave API” |
| `FG-062b` | Kategorie-Symbole: `CategoryIcons.kt` (`Texts.kt` `t8`) | «Schlüssel» (für Schraubenschlüssel-Icon `wrench`) | Auf Deutsch zweideutig und Ursache der Kollision mit `BitpandaKeyDialog`. | **DE:** «Schraubenschlüssel»<br>**EN:** “Spanner”<br>**ES:** “Llave de tuercas” |
| `FG-063a` | Übersicht Kopf (1 Tag vor Lohn): `OverviewScreen.kt` (`Texts.kt` `t32`) | «bis {0}, noch {1}{2}{3}» -> ES «hasta el {0}, faltan 1 día» | Pluralverb «faltan» bei Singular «1 día» auf Spanisch; zudem Satzstück-Zusammensetzung. | Zwei getrennte Sätze für 1 Tag vs. mehrere Tage:<br>**DE:** «bis {0}, noch 1 Tag» / «bis {0}, noch {1} Tage»<br>**EN:** “until {0}, 1 day left” / “until {0}, {1} days left”<br>**ES:** “hasta el {0}, falta 1 día” / “hasta el {0}, faltan {1} días” |
| `FG-063b` | Kategorien, Übersicht, Filter: `Form.kt`, `OverviewScreen.kt`, `BookingFilter.kt` (`Texts.kt` `t12`) | «Alle» -> ES «Todo» | Falsches Genus/Numerus auf Spanisch für Kategorien («Todas») und Buchungen/Filter («Todos»). | Eigene Keys pro Kontext:<br>**ES:** «Todas» (Kategorien), «Todos» (Letzte Bewegungen & Filter-Art) |
| `FG-063c` | Fixkost bei Buchung: `EditBookingScreen.kt` (`Texts.kt` `t26`) | «Keine» -> ES «Ninguna» | Falsches Genus für männliches «Gasto fijo» auf Spanisch. | Eigener Key für Fixkost:<br>**DE:** «Keine Fixkost» (oder eigener Kontext-Key)<br>**EN:** “None”<br>**ES:** “Ninguno” |
| `FG-064` | Projektion, Übersicht, Jahresübersicht, Einrichtung, Einstellungen: `ProjectionScreen.kt`, `OverviewScreen.kt`, `YearScreen.kt`, `SetupScreen.kt`, `SettingsScreen.kt`, `BudgetViewModel.kt` | «mehr aus als du verdienst»; «Gespart in {0}»; Warnkarten ohne Schlusspunkt; «Vermögen → Mein Plan»; «Sicherungs-Passwort» / «Passwort-Schutz» | Kommafehler, Anglizismus, fehlende Punkte, Pfeil im Text, überflüssige Bindestriche; >30 zusammengesetzte Satzstücke. | **DE:** «mehr aus, als du verdienst»; «Gespart im Jahr {0}»; Schlusspunkte in Warnkarten ergänzen; «Fixkosten später in «Mein Plan» eintragen.»; «Passwort der Sicherung» / «Passwortschutz» (EN/ES unverändert korrekt) |
| `FG-065` | Buchungen Suche, Kategorie-Seite, Rechnungen, Jahresübersicht: `BookingsScreen.kt`, `MonthBookings.kt`, `Common.kt`, `YearScreen.kt`, `PayPeriod.kt` | «+CHF 1'234.50» vs. «CHF -1'234.50»; «CHF» in `CategoryScreen`-Liste; Daten im Folge-/Vorjahr ohne Jahr | Uneinheitliche Vorzeichen-/Währungsposition und fehlendes Jahr entgegen `Dates.dayMonth`-Regel. | Einheitlich «CHF +1'234.50» / «CHF -1'234.50»; in `CategoryScreen`-Monatsliste `withCurrency = false`; überall `Dates.dayMonth(...)` verwenden |

---

## Pflicht-Output 5: Produkt- & Logik-Challenge-Fragen (noch kein Code!)

1. **App-Sperre bei offenen Eingabefenstern (`FG-001`):** Wenn die App nach 2 Minuten im Hintergrund sperrt, während ein Eingabefenster (`InputSheet`, z. B. «Kontostand abgleichen» oder «Kategorie bearbeiten») offen ist: Soll der Sperrbildschirm das offene Fenster in einem eigenen Overlay-Fenster verdecken (Eingaben bleiben nach dem Entsperren erhalten), oder sollen offene Fenster beim Sperren geschlossen werden?
2. **Suche unter Buchungen — Bitcoin und Rückerstattungen (`FG-041`, `FG-043`):** Bei aktiver Suche mit Filter «Alle» zählt die Kopfsumme Bitcoin-Käufe als Minus mit, während die Monats- und Tagessummen darunter Bitcoin ausschliessen. Bei Filter «Einnahmen» erscheinen Rückerstattungen in der Trefferliste, zählen im Kopf aber mit `0` (`savingsIncome`) und in den Tagessummen positiv (`ownSigned`). Soll die Kopfsumme exakt mit den Gruppen-Zwischensummen darunter übereinstimmen (Bitcoin in «Alle» ausschliessen; Rückerstattungen unter «Einnahmen» entweder gar nicht listen oder überall einheitlich zählen)?
3. **Ausgaben aus Sparzielen in Buchungen vs. Teilansicht (`FG-042`):** Im Kopf von «Buchungen» zählt «Ausgaben bisher» auch Zahlungen aus Sparzielen mit (`listExpense`). Tippt man darauf, zeigt `FilteredBookingsScreen` als Hauptzahl nur `savingsExpense` ohne den Sparziel-Anteil (und nennt diesen erst klein darunter). Soll die Hauptzahl in der Teilansicht exakt der angetippten Zahl entsprechen (`listExpense`) oder bewusst nur `savingsExpense` zeigen?
4. **Bitcoin-Startbestand ohne Kaufbetrag (`FG-032`):** In der Ersteinrichtung (`SetupScreen`) speichert ein leeres Feld «Dafür bezahlt» den Wert `0` (zählt beim Bestand, aber nicht beim Gewinn). Im Fenster «Bitcoin-Startbestand» (`BtcOpeningDialog`) übernimmt ein leeres Feld dagegen den heutigen Kurswert als «investiert» und blockiert das Speichern ohne Kurs. Welche der beiden Regeln soll künftig an beiden Orten gelten?
5. **Auswertung — Kopfsumme bei netto negativen Kategorien/Geschäften (`FG-044`):** Übersteigt eine Rückerstattung in einer Kategorie oder bei einem Geschäft die Ausgaben desselben Zeitraums, wird der Eintrag aus der Rangliste gefiltert (`amount > 0`). Der Kopf der Auswertung zeigt ausserdem immer die Summe der positiven *Kategorien*, selbst wenn unten auf «Zahlung an» umgeschaltet ist. Soll der Kopf den echten Netto-Ausgabenbetrag des Zeitraums zeigen (identisch mit dem Lohnmonat-Kopf) oder exakt die Summe der jeweils sichtbaren Rangliste?

## Anhang: Rohfunde Pass 1–3

# Pass 1: Klick-zu-Wirkung, Seiten-Übergänge, State-Sync, OS-Einstiege & Resilienz

## 1. Auswertung `AUTO-FUNC-PRESCAN` (Handler, Catches, TODOs, Force-Unwraps)

* **`[TODO / FIXME / HACK]`:** 0 Treffer.
* **`[Empty Catch]`:** 0 Treffer.
* **`[Empty Handler]` (2 Treffer — beide explizit entkräftet):**
  * `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt:128` (`GoalsSection`): `onDelete = {}` wird nur bei `current = null` (neues Ziel) übergeben; `GoalDialog` zeigt «Ziel löschen» nur bei `if (current != null)`. Korrekt.
  * `app/src/main/java/ch/privat/budget/ui/screens/SavingsAccountScreen.kt:106` (`SavingsAccountScreen`): `onDuplicate = {}` wird nur für `EntryType.TRANSFER` übergeben; `SwipeBookingRow` deaktiviert Duplizieren für Transfers (`val canDuplicate = e.type != EntryType.BTC && e.type != EntryType.TRANSFER`). Korrekt.
* **`[Force-Unwrap Kotlin]` (24 Treffer — alle explizit entkräftet):**
  * Alle 24 Stellen (`Entities.kt:316`, `BudgetViewModel.kt:420, 557, 618, 650, 1568, 1632`, `BookingRow.kt:42`, `DueList.kt:82`, `BookingFilter.kt:120`, `EditBookingScreen.kt:477`, `OverviewScreen.kt:389`, `PlanScreen.kt:276`, `SavingsScreen.kt:450, 712, 713`, `SettingsScreen.kt:164`, `BudgetPlan.kt:39`, `Projection.kt:113`, `YearPlan.kt:323, 437, 444, 445`, `YearReview.kt:26`) sind unmittelbar vorher durch Null-Prüfungen, Filter oder konstante Schlüssel abgesichert.

---

## 2. Funde Pass 1 (`FG-001` bis `FG-027`)

### Tote, halbe & fehlerhafte Interaktionen / App-Sperre

* **`FG-001` | P0 | `[Belegt]` | bekannt: BL-001 (F-01, F-04, F-05, F-06)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt` (`BudgetApp`), `app/src/main/java/ch/privat/budget/ui/components/InputSheet.kt` (`InputSheet`), `app/src/main/java/ch/privat/budget/ui/screens/LockScreen.kt` (`LockScreen`)
  * **Zitat:** `if (locked) ch.privat.budget.ui.screens.LockScreen(lockMessage) { unlock() }`
  * **Befund:** `LockScreen` wird als normales Composable innerhalb der Root-`Box` gerendert, während alle `InputSheet`/`AskSheet`/`DateSheet`-Fenster (`ModalBottomSheet`) und das `DropdownMenu` in `SettingsScreen` in einem eigenen Android-Fenster darüber liegen. Ist beim Sperren ein Fenster offen, bleibt es über dem Sperrbildschirm sichtbar und bedienbar. Zudem fängt `LockScreen` die System-Zurück-Geste nicht ab (`BackHandler` fehlt), sodass «Zurück» auf die Seite darunter wirkt.

* **`FG-002` | P0 | `[Belegt]` | bekannt: BL-002 (F-03)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt` (`BudgetApp`)
  * **Zitat:** `var stoppedAt by androidx.compose.runtime.remember { androidx.compose.runtime.mutableLongStateOf(0L) }`
  * **Befund:** `locked` wird mit `rememberSaveable` gespeichert (bleibt nach Entsperren `false`), während `stoppedAt` nur mit `remember` gehalten wird. Bei einem Activity-Neuaufbau (z. B. nach Process Death im Hintergrund) ist `stoppedAt == 0L`, die Bedingung `stoppedAt > 0 && System.currentTimeMillis() - stoppedAt > AppLock.GRACE_MS` greift nicht und die App öffnet trotz aktiver App-Sperre entsperrt.

* **`FG-003` | P1 | `[Belegt]` | bekannt: BL-007 (F-02)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt` (`EditBookingScreen`)
  * **Zitat:** `if (plain && bookingId != null) FormAction(tr("Heute nochmals"), AppIcons.Copy) { vm.duplicateBooking(bookingId); onClose() }`
  * **Befund:** Beim Bearbeiten einer Buchung prüft «Heute nochmals» nicht `dirty`. Ungespeicherte Änderungen werden ohne Rückfrage verworfen und die alte gespeicherte Buchung wird kopiert.

* **`FG-004` | P1 | `[Belegt]` | bekannt: BL-008 (F-07)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt` (`EditBookingScreen`)
  * **Zitat:** `if (skip != null) FormDismiss(onClick = { if (!saving) { saving = true; vm.handleDue(skip, book = false, undoable = true); onClose() } }`
  * **Befund:** Wird ein fälliger Posten geöffnet, bearbeitet und danach auf «Überspringen» getippt, gehen die eingetippten Änderungen ohne Rückfrage verloren (`dirty` wird nicht geprüft).

* **`FG-005` | P2 | `[Belegt]` | bekannt: BL-048 (S-14)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/BackupPassword.kt` (`ImportPasswordDialog`)
  * **Zitat:** `confirmButton = { FormConfirm(onClick = { if (pw.isNotEmpty()) onSubmit(pw) }) { Text(tr("Wiederherstellen")) } }`
  * **Befund:** Der Knopf «Wiederherstellen» ist bei leerem Passwortfeld nicht deaktiviert (`enabled = pw.isNotEmpty()` fehlt), reagiert beim Antippen aber stumm gar nicht.

* **`FG-006` | P2 | `[Belegt]` | bekannt: BL-054 (U-19, U-20)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt` (`CategoryDialog`), `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt` (`GoalDialog`)
  * **Zitat:** `FormAction(if (category.archived) tr("Wieder einblenden") else tr("Kategorie ausblenden"), ...) { onToggleHidden(); onDismiss() }`
  * **Befund:** Sowohl «Kategorie ausblenden»/«Wieder einblenden» als auch «Ziel abschliessen»/«Ziel wieder öffnen» (`Goals.kt`) schliessen das Eingabefenster sofort und verwerfen stillschweigend alle vorher im selben Fenster geänderten Felder (Name, Budget, Termin).

---

### Seiten-Übergänge, Parameter, Rückkehr-Pfad & OS-Einstiege

* **`FG-007` | P1 | `[Belegt]` | bekannt: BL-031 (F-11, F-12, F-13)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt` (`OverviewScreen`)
  * **Zitat:** `state.price.keyHint != null -> HeaderWarning(state.price.keyHint, onOpenSettings)`
  * **Befund:** Die Hinweise «Sicherung fehlgeschlagen» («Beheben»), «Daten sichern» («Sichern») und der Bitpanda-Schlüssel-Hinweis öffnen `SettingsScreen` immer ganz oben am Seitenanfang, statt direkt zum jeweiligen Abschnitt (Datensicherung / Automatisch sichern / Bitcoin-Kurs) zu springen.

* **`FG-008` | P2 | `[Belegt]` | bekannt: BL-049 (S-16)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SetupScreen.kt` (`SetupScreen`)
  * **Zitat:** `if (uri != null) { vm.importFrom(uri); onDone() }`
  * **Befund:** «Sicherung wiederherstellen» beendet die Ersteinrichtung sofort nach der Dateiauswahl, noch bevor `vm.importFrom(uri)` abgeschlossen ist. Schlägt das Einlesen fehl oder wird der Passwort-Dialog abgebrochen, landet man in der leeren App ohne Einrichtung.

* **`FG-009` | P2 | `[Belegt]` | bekannt: BL-045 (S-07, S-08)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt` (`GoalScreen`), `app/src/main/java/ch/privat/budget/ui/screens/FixedDetailScreen.kt` (`FixedDetailScreen`)
  * **Zitat:** `if (goal == null) { SubPage(tr("Sparziel"), onBack) {}; return }`
  * **Befund:** Ist ein Sparziel oder eine Fixkost nicht (mehr) vorhanden, zeigen `GoalScreen` und `FixedDetailScreen` eine komplett leere Seite statt eines `EmptyState`-Hinweises wie bei `OccasionScreen` oder `SavingsAccountScreen`.

* *(Explizit entkräftet — OS-Einstiege & Berechtigungen: App-Shortcuts `add`/`btc`/`search` in `MainActivity.kt` & `BudgetApp.kt` warten sauber auf `!locked && state.loaded` mit `Tab.Overview` im Back-Stack; `POST_NOTIFICATIONS`-Ablehnung in `SettingsScreen.kt` (`ReminderCard`) zeigt Erklärung und Sprung in `ACTION_APP_NOTIFICATION_SETTINGS`.)*

---

### Seitenübergreifende State- & Einstellungs-Synchronisation

* **`FG-010` | P0 | `[Belegt]` | bekannt: BL-003 (V-01 bis V-13)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsAccountScreen.kt` (`SavingsBalanceSheet`), `BalanceDialog.kt` (`BalanceAdjustDialog`), `ProjectionScreen.kt` (`SalaryDialog`, `BonusDialog`), `EditBookingScreen.kt` (`EditBookingScreen`, `ShareLine`), `Goals.kt` (`GoalMoveDialog`), `BtcOpeningDialog.kt` (`BtcOpeningDialog`)
  * **Zitat:** `var text by remember { mutableStateOf(Money.format(current, withCurrency = false)) }`
  * **Befund:** Trotz aktivem «Beträge verbergen» (`LocalHideAmounts`) geben diese Fenster Kontostand, Bitpanda-Rest, Lohn-/Bonus-Schnitt, Bitcoin-Bestand und Sparziel-Stände über `Money.format`/`Btc.format` im Klartext aus. In `SavingsBalanceSheet` ist zudem das Eingabefeld mit dem aktuellen Sparkonto-Stand vorausgefüllt (Widerspruch zu Steckbrief Punkt 10).

* **`FG-011` | P1 | `[Belegt]` | bekannt: BL-029 (V-14, V-16–V-18, V-20–V-24, V-27, V-28)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/BalanceDialog.kt` (`BalanceAdjustDialog`), `ProjectionScreen.kt` (`ProjectionScreen`, `ScenarioCard`, `FixedCostScreen`), `EditBookingScreen.kt` (`EditBookingScreen`), `Goals.kt` (`GoalMoveDialog`), `CategoriesScreen.kt` (`CategoryDialog`)
  * **Zitat:** `note = end.sats?.takeIf { it > 0 }?.let { "≈ " + ch.privat.budget.util.Btc.formatShort(it) + " BTC" }`
  * **Befund:** Auch sekundäre fertige Texte (Unterschied zur Bank, BTC-Menge in 5 Jahren, einmalige Ausgabe, Favoriten-Beträge, «Es fehlen …», Aufteilen-Rest/Summe, Monatsbetrag im Sparziel, bisheriger Fixkosten-/Budget-Betrag) bleiben bei «Beträge verbergen» im Klartext sichtbar.

* **`FG-012` | P1 | `[Belegt]` | bekannt: BL-033 (N-09)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt` (`EditBookingScreen`)
  * **Zitat:** `val foreign = currency != ch.privat.budget.util.Fx.HOME && (kind == BookingKind.EXPENSE || kind == BookingKind.INCOME)`
  * **Befund:** Tippt man bei einer Ausgabe einen Fremdwährungsbetrag (z. B. MXN 500) ein und wechselt danach oben auf «Bitcoin», wird `foreign` false, aber `amountText` bleibt «500» und wird still als CHF 500 übernommen.

* **`FG-013` | P1 | `[Belegt]` | bekannt: BL-011 (U-05)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt` (`FixedCostScreen`)
  * **Zitat:** `var text by remember { mutableStateOf(current?.let { Money.format(it.amount, withCurrency = false) } ?: "") }`
  * **Befund:** Alle Eingabefelder in `FixedCostScreen` nutzen `remember` statt `rememberSaveable`. Bei einem Configuration Change (z. B. Hell/Dunkel-Wechsel) gehen alle Eingaben still verloren.

* **`FG-014` | P2 | `[Belegt]` | bekannt: BL-057 (U-27 bis U-47)**
  * **Ort:** Alle `InputSheet`-Dialoge (`BalanceDialog.kt`, `SavingsAccountScreen.kt`, `BtcOpeningDialog.kt`, `CategoriesScreen.kt`, `Goals.kt`, `OccasionScreens.kt`, `PlanScreen.kt`, `ProjectionScreen.kt`, `OverviewScreen.kt`, `CurrencySheets.kt`, `BitpandaKeyDialog.kt`) sowie `EditBookingScreen.kt` (`fromDue`)
  * **Zitat:** `var fromDue by remember { mutableStateOf(if (isNew) vm.prefill else null) }`
  * **Befund:** Sämtliche Eingabefelder in Bottom-Sheets sowie die `fromDue`-Referenz beim Erfassen eines fälligen Postens nutzen `remember` statt `rememberSaveable`. Nach einem Activity-Neuaufbau sind Eingaben bzw. die Verknüpfung zu «Fällig» verloren.

---

### Fehler-Korrektur (Mistake Recovery), Kaltstart & Nebenläufigkeit

* **`FG-015` | P1 | `[Belegt]` | bekannt: BL-009 (U-01)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt` (`FixedCostScreen`)
  * **Zitat:** `onSave(current?.id, name, amount, interval, categoryId, nextDue, endMonth, standingOrder, newPct, newShare, earlier); onBack()`
  * **Befund:** Kein Doppelklick-Schutz (`saving`-Flag fehlt). Zwei schnelle Tipps auf «Speichern» legen zwei identische Fixkosten an und rufen zweimal `onBack()` auf.

* **`FG-016` | P1 | `[Belegt]` | bekannt: BL-009 (U-03)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (`setupSavings`)
  * **Zitat:** `if (state.value.savings != null) return@launch`
  * **Befund:** Die Prüfung auf ein bestehendes Sparkonto schaut nur auf den asynchronen UI-State statt in einer DB-Transaktion. Zwei schnelle Aufrufe legen zwei `SAVINGS`-Konten an (Verstoss gegen Steckbrief Punkt 1).

* **`FG-017` | P1 | `[Belegt]` | bekannt: BL-009 (U-02, U-06, U-07, U-08, U-10)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (`handleDue` für `DueKind.GOAL`, `bookDifference`, `addToGoal`, `autoBackupIfDue`) und `EditBookingScreen.kt` («Heute nochmals»)
  * **Zitat:** `fun bookDifference(diff: Long, savings: Boolean = false) {`
  * **Befund:** Keiner dieser Schreibvorgänge hat einen Schutz vor schnellem Doppeltipp (im Gegensatz zu `handleDue` bei `DueKind.FIXED` oder `save` in `EditBookingScreen`). Doppeltipps erzeugen doppelte Überträge, doppelte Abgleich-Buchungen oder parallele Auto-Backups.

* **`FG-018` | P1 | `[Belegt]` | bekannt: BL-010 (U-04, U-13)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (`setOpeningBalance`, `setSavingsBalance`)
  * **Zitat:** `viewModelScope.launch { db.accounts().setOpeningBalance(acc.id, acc.openingBalance + (balanceToday - st.savingsBalance)) }`
  * **Befund:** «Startsaldo anpassen» bei Lohnkonto und Sparkonto überschreibt den alten Startsaldo ohne Snackbar-Bestätigung und ohne «Rückgängig» (anders als «Als Ausgabe/Einnahme buchen» im selben Dialog).

* **`FG-019` | P2 | `[Belegt]` | bekannt: BL-052 (U-11, U-12)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (`handleDue`)
  * **Zitat:** `db.settings().put(Setting(SettingKeys.GOAL_DONE_PREFIX + id, ""))`
  * **Befund:** Bei `DueKind.GOAL` ohne Sparkonto löscht «Rückgängig» den `GOAL_DONE_PREFIX`-Eintrag komplett (`""`), statt `oldDone ?: ""` wiederherzustellen (im Gegensatz zum Weg mit Sparkonto wenige Zeilen darüber).

* **`FG-020` | P2 | `[Belegt]` | bekannt: BL-053 (U-14 bis U-18)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (`saveBtcOpening`, `setCategoryHidden`, `addToGoal`), `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt` (`ScenarioCard`)
  * **Zitat:** `sats <= 0 -> old?.let { db.btc().delete(it.id) }`
  * **Befund:** Das Entfernen/Ändern des Bitcoin-Startbestands, das Ausblenden einer Kategorie, Einzahlen/Abheben ohne Sparkonto sowie «Zurücksetzen auf «wie heute»» bieten kein «Rückgängig» (Widerspruch zur Regel «Löschen immer mit Rückgängig»).

* **`FG-021` | P2 | `[Belegt]` | bekannt: BL-059 (U-49)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt` (`EditBookingScreen`)
  * **Zitat:** `if (splitAmount != null) vm.saveBooking(null, kind, splitAmount, LocalDate.ofEpochDay(dateEpoch), splitCategory, note)`
  * **Befund:** Ein aufgeteilter Einkauf startet zwei getrennte `vm.saveBooking(...)`-Coroutinen statt einer atomaren DB-Transaktion. Bei Abbruch dazwischen bleibt nur eine Teilbuchung bestehen.

* **`FG-022` | P2 | `[Belegt]` | bekannt: BL-044 (S-06)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt` (`OverviewScreen`)
  * **Zitat:** `if (state.loaded) HeaderWarning(tr("Lohntag in Mein Plan eintragen"), onOpenPlan)`
  * **Befund:** `freeToSpend` startet mit `null`, auch wenn `state.loaded` bereits `true` ist. Beim Öffnen kann kurz die Warnung «Lohntag in Mein Plan eintragen» aufblitzen, bis `freeToSpend` erstmals emittiert hat.

---

### Netzwerk-, Auth- & Sync-Resilienz (Kurs-APIs; Login/Kauf/Abo: N/A)

* **`FG-023` | P2 | `[Belegt]` | bekannt: BL-051 (S-18, S-19)**
  * **Ort:** `app/src/main/java/ch/privat/budget/data/PriceService.kt` (`withKey`, `checkKey`)
  * **Zitat:** `if (e.code == 401) prefs.edit().putBoolean("bpRejected", true).apply()`
  * **Befund:** Ein gesperrter Bitpanda-Schlüssel mit HTTP 403 löst im laufenden Betrieb keinen Hinweis (`bpRejected`) aus, obwohl `checkKey` sowohl 401 als auch 403 als abgelehnt wertet. Zudem bricht `BitpandaKeyDialog` eine laufende `checkKey`-Prüfung beim Schliessen nicht ab, sodass der Schlüssel nach «Abbrechen» noch gespeichert werden kann.

* **`FG-024` | P2 | `[Belegt]` | bekannt: BL-046 (S-09, S-10, S-11)**
  * **Ort:** `app/src/main/java/ch/privat/budget/data/FxService.kt` (`refresh`), `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt` (`EditBookingScreen`)
  * **Zitat:** `if (PriceService.offline || System.currentTimeMillis() - prefs.getLong("at", 0) in 0 until MAX_AGE_MS) return@withContext null`
  * **Befund:** `FxService.refresh()` liefert bei «Cache frisch» und «keine Verbindung / Fehler» identisch `null`. In `EditBookingScreen` ist bei fehlendem Kurs nicht erkennbar, ob gerade geladen wird oder keine Verbindung besteht, und es gibt keine Möglichkeit für einen erneuten Versuch.

---

### Zeitgesteuertes & Hintergrund-Verhalten

* **`FG-025` | P1 | `[Belegt]` | bekannt: BL-005 (N-04, N-06, N-07, N-08)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (`handleDue`), `app/src/main/java/ch/privat/budget/util/Recurring.kt` (`openSalaryMonths`), `app/src/main/java/ch/privat/budget/ui/DueList.kt` (`compute`)
  * **Zitat:** `DueKind.SALARY -> db.settings().put(Setting(SettingKeys.SALARY_DONE, YearMonth.from(item.date).toString()))`
  * **Befund:** Fällt ein Lohntag am 1. oder 2. auf ein Wochenende, liegt das tatsächliche Zahlungsdatum (`item.date`) am Freitag im Vormonat. `handleDue` speichert `YearMonth.from(item.date)` (Vormonat) als erledigt, sodass «Lohn» (und analog `SALARY13` im Januar sowie `DueKind.GOAL`) am 1. erneut fällig wird und sich nicht abhaken lässt. Zudem prüft `openSalaryMonths` nur bis `YearMonth.from(now)` und zeigt den Lohn am vorgezogenen Freitag im Vormonat noch nicht an.

* **`FG-026` | P2 | `[Belegt]` | bekannt: BL-043 (S-03, S-04, S-05)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (`state`, `plan`)
  * **Zitat:** `val todayEpoch = LocalDate.now().toEpochDay()`
  * **Befund:** `state` und `plan` beobachten den `today`-Flow nicht, sondern lesen `LocalDate.now()` / `YearMonth.now()` nur bei DB-Änderungen. Bleibt die App über Mitternacht im Vordergrund offen, rechnen Kontostand, Vorerfasstes, Lohnmonat und Plan mit dem Vortag weiter.

* **`FG-027` | P1 | `[Belegt]` | bekannt: BL-006 (S-02)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/DueList.kt` (`compute`)
  * **Zitat:** `val open = Recurring.openWeekdays(now, DayOfWeek.of(weekday), done)`
  * **Befund:** Enthält `BTC_WEEKDAY` (z. B. nach Import einer beschädigten Sicherung) eine Zahl ausserhalb `1..7`, wirft `DayOfWeek.of(weekday)` eine unbehandelte `DateTimeException` beim Öffnen der App und im täglichen `ReminderWorker`.

---

# Pass 2A: Zahlen-Konsistenz, Arithmetik, Clamping, 4-Fälle-Stresstest & Formel-Spiegel

## 1. Auswertung `AUTO-FUNC-PRESCAN` (Locale & Clamping)

* **`[Implizite Locale (Zahl/Datum)]` (2 Treffer — explizit entkräftet):**
  * `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt:476` & `:481`: `"%02d:00".format(prefs.hour)` bzw. `"%02d:00".format(h)`. Reine UI-Anzeige von Uhrzeiten im Erinnerungs-Menü, keine JSON-/SQL-Serialisierung; kein Locale-Leak.
* **`[Clamping / Capping]` (148 Treffer):**
  * Visuelle Balken-Deckelungen (`coerceIn(0f, 1f)` in `SubPage.kt:180`, `Goals.kt:136`, `SavingsScreen.kt:560`, `BudgetStatus.kt:16`), Index-/Grenzwert-Absicherungen (`coerceIn(0, lastIndex)`, `coerceAtLeast(1)`) sowie die im Steckbrief bestätigten Fachregeln (`FreeToSpend.free = raw.coerceAtLeast(0)` mit `shortfall = (-raw).coerceAtLeast(0)`, `BudgetPlan.beyondFixed`, `fromGoal = minOf(goalAmount, cost)`) sind fachlich korrekt.
  * Kritische Treffer: `Btc.kt:71` (`val sold = minOf(m.sats, total)`) -> `FG-038`; `BtcStanding.kt:25` (`(t.size * monthly - bought).coerceAtLeast(0)`) -> `FG-028`.

---

## 2. Funde Pass 2A (`FG-028` bis `FG-039`)

### Seitenübergreifender Zahlen-Abgleich & Duplizierte Logik

* **`FG-028` | P0 | `[Belegt]` | bekannt: BL-004 (N-01, N-02, N-05)**
  * **Ort:** `app/src/main/java/ch/privat/budget/util/BtcStanding.kt:25` (`rest`, `Order.restAfter`), `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt` (`BtcPlanDialog`), `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (`setBtcPlan`)
  * **Zitat:** `return (t.size * monthly - bought).coerceAtLeast(0)`
  * **Befund:** Der noch nicht gekaufte Bitpanda-Rest multipliziert alle bisherigen Überweisungen seit `from` mit dem aktuellen Monatsbetrag `monthly`. Wird der Betrag erhöht und `from` bleibt unverändert, gilt der neue Betrag rückwirkend für alle früheren Monate und verfälscht `btcAppRest`, `bankBalance` und «Frei bis zum Lohn». Verschiebt man `from` stattdessen auf den neuen Monat, geht ein allfälliger offener Rest aus Vormonaten verloren.

* **`FG-029` | P2 | `[Belegt]` | bekannt: BL-037 (N-17, N-18)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt` (`btcChange`), `app/src/main/java/ch/privat/budget/ui/screens/BitcoinScreen.kt` (`BitcoinHeader`)
  * **Zitat:** `val pct = abs(g) * 1000 / invested`
  * **Befund:** Die Berechnung des Bitcoin-Gewinns in Prozent ist an zwei Stellen dupliziert (`OverviewScreen.kt` und `BitcoinScreen.kt`) und schneidet durch Ganzzahldivision ab statt zu runden (z. B. 9.99 % -> 9.9 %), während Sparquoten überall über `.roundToInt()` gerundet werden.

* **`FG-030` | P2 | `[Belegt]` | bekannt: BL-038 (N-19)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt` (`WealthSplit`)
  * **Zitat:** `).filter { it.second > 0 }`
  * **Befund:** Ist ein Konto im Minus (z. B. Lohnkonto überzogen), wird es aus der Vermögensaufteilung im Kopf von «Vermögen» ausgefiltert. Die angezeigten Teilbeträge addieren sich dann nicht mehr zum `state.netWorth` direkt darüber.

* **`FG-031` | P2 | `[Belegt]` | bekannt: BL-039 (N-20, N-21)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:518` (`netWorthByMonth`), `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (`refreshPrice`), `app/src/main/java/ch/privat/budget/ui/screens/Charts.kt` (`NetWorthLine`)
  * **Zitat:** `val end = minOf(m.atEndOfMonth(), LocalDate.now()).toEpochDay()`
  * **Befund:** Die Vermögenskurve enthält nur Monate, in denen mindestens ein Kurs gespeichert wurde (`prices.keys.sorted()`). Fehlende Monate werden nicht als Lücke dargestellt, sondern rücken auf der X-Achse zusammen. Zudem zeigt `NetWorthLine` für frühere Monate «Ende <Monat>», obwohl der gespeicherte Kurs von einem beliebigen früheren Tag jenes Monats stammen kann.

* **`FG-032` | P2 | `[Belegt]` | bekannt: BL-041 (N-28, N-29, S-15)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SetupScreen.kt` (`SetupScreen`), `app/src/main/java/ch/privat/budget/ui/screens/BtcOpeningDialog.kt` (`BtcOpeningDialog`)
  * **Zitat:** `val chf = if (btcInvested.isBlank()) 0L else Money.parse(btcInvested) ?: return false.also { error = tr("Ungültiger Betrag") }`
  * **Befund:** Zwei widersprüchliche Regeln für denselben Wert (Bitcoin-Startbestand ohne Kaufbetrag): `SetupScreen` speichert `0L` (zählt nicht bei Gewinn/Ø-Kurs), `BtcOpeningDialog` ersetzt ein leeres Feld durch den heutigen Kurswert (`fallback`) und blockiert das Speichern ohne Kurs. Wird ein Bestand mit `chfAmount = 0` später in `BtcOpeningDialog` geöffnet, steht «0.00» im Feld statt leer.

---

### Arithmetik, Rundung & Sonderwerte

* **`FG-033` | P2 | `[Belegt]` | bekannt: BL-042 (N-30, N-31)**
  * **Ort:** `app/src/main/java/ch/privat/budget/util/Money.kt` (`parse`), `app/src/main/java/ch/privat/budget/util/Btc.kt` (`parse`)
  * **Zitat:** `val total = francs * 100 + cents`
  * **Befund:** Weder `Money.parse` noch `Btc.parse` prüfen auf eine Obergrenze vor der Multiplikation mit `100` bzw. `100_000_000L`. Überlange Eingaben (z. B. durch Einfügen) führen stillschweigend zu einem `Long`-Overflow und damit zu einem falschen oder negativen Betrag.

* **`FG-034` | P2 | `[Belegt]` | bekannt: BL-040 (N-23 bis N-27)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt` (`SalaryDialog`, `VariableDialog`), `app/src/main/java/ch/privat/budget/ui/screens/SetupScreen.kt` (`SetupScreen`)
  * **Zitat:** `val parsed = Money.parse(text)`
  * **Befund:** `Money.parse` erlaubt ein führendes Minuszeichen. In `VariableDialog` wird eine negative Reserve gespeichert und erhöht das geplante Sparen; in `SalaryDialog` (Lohn und 13. Monatslohn) sowie in `SetupScreen` (Lohn und BTC-Kaufbetrag) werden negative Zahlen ohne Fehler akzeptiert.

* **`FG-035` | P2 | `[Belegt]` | bekannt: BL-036 (N-13, N-14)**
  * **Ort:** `app/src/main/java/ch/privat/budget/util/PriceCheck.kt` (`choose`)
  * **Zitat:** `if (old == null || old <= 0 || diff(first.rappen, old) <= JUMP) return first`
  * **Befund:** Der allererste Kurs (`old == null`) wird ohne Plausibilitätsprüfung durch eine zweite Quelle übernommen. Springt ein späterer Kurs um mehr als 30 % und antwortet nur eine Quelle, liefert `choose` `null` und das UI meldet «(offline)», obwohl ein Kurs empfangen wurde.

---

### Datum, Zeit & Periodengrenzen

* **`FG-036` | P1 | `[Belegt]` | bekannt: BL-005 (N-03)**
  * **Ort:** `app/src/main/java/ch/privat/budget/util/PayPeriod.kt` (`of`)
  * **Zitat:** `return if (d.isBefore(start(m))) m.minusMonths(1) else m`
  * **Befund:** Fällt ein Lohntag am 1. oder 2. eines Monats `m + 1` auf ein Wochenende, liegt `start(m + 1)` am Freitag davor und damit im Kalendermonat `m` (z. B. 30. Juli für August). Für Tage `d >= start(m + 1)` im Monat `m` prüft `of(d)` nur `start(m)` und ordnet diese Tage fälschlich dem Lohnmonat `m` statt `m + 1` zu.

* **`FG-037` | P2 | `[Belegt]` | bekannt: BL-035 (N-10, N-11, N-12)**
  * **Ort:** `app/src/main/java/ch/privat/budget/util/Fx.kt` (`rate`), `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (`duplicateBooking`)
  * **Zitat:** `val day = usable.filter { !it.date.isAfter(date) }.maxByOrNull { it.date } ?: usable.minByOrNull { it.date } ?: return null`
  * **Befund:** Liegt eine Buchung vor dem 90-Tage-Fenster der EZB oder ist der Cache offline stark veraltet, übernimmt `Fx.rate` stillschweigend den ältesten bzw. letzten Kurs ohne Alterswarnung. Auch `duplicateBooking` übernimmt bei fehlendem Kurs still den alten CHF-Betrag.

---

### Domänenlogik, Clamping & Harte Invarianten

* **`FG-038` | P1 | `[Belegt]` | bekannt: BL-034 (N-15, N-16)**
  * **Ort:** `app/src/main/java/ch/privat/budget/util/Btc.kt:71` (`position`), `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt` (`EditBookingScreen`)
  * **Zitat:** `val sold = minOf(m.sats, total)`
  * **Befund:** Verstoss gegen Steckbrief Punkt 15 («Ein Verkauf ist höchstens so gross wie der Bestand am gewählten Tag»). `EditBookingScreen` prüft `tooMuch` nur gegen den heutigen Gesamtbestand (`state.btcSats + ownSaleSats`) statt gegen den Bestand am gewählten Tag `dateEpoch`. Ein Verkauf mit Datum vor dem ersten Kauf trifft in `Btc.position` auf `total <= 0` und wird komplett ignoriert, während der CHF-Betrag dem Lohnkonto gutgeschrieben wird.

* **`FG-039` | P1 | `[Belegt]` | bekannt: BL-006 (S-01)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (`monthPrices`)
  * **Zitat:** `.map { list -> list.associate { YearMonth.parse(it.month) to it.rappenPerBtc } }`
  * **Befund:** Enthält `btc_month_prices` nach dem Import einer beschädigten Sicherung einen unlesbaren Monat (z. B. `"2026-13"`), wirft `YearMonth.parse(it.month)` beim Start eine unbehandelte `DateTimeParseException`.

---

## 3. Konkreter 4-Fälle-Zahlen-Stresstest & Klartext-Formel-Spiegel

### 1. «Frei bis zum Lohn» (`FreeToSpend.compute` + `BudgetViewModel.freeToSpend`)
* **Klartext-Formel:**
  `raw = bankBalance - sum(offene Fixkosten vor payday, eigener Anteil) - reserved (0 mit Sparkonto, sonst sum(goals.saved)) - sum(vorerfasste Abgänge nach heute und vor payday, ohne BTC bei Dauerauftrag und ohne Sparziel-Anteil) - max(0, saveTarget - setAside) (0 falls salaryPending) + refundDue`
  `free = max(0, raw)`, `shortfall = max(0, -raw)`, `perDay = if (free > 0) free / max(1, Tage bis payday) else 0`
* **Fall A (Leer/Null):** Kein `salaryDay` -> `null` (Übersicht zeigt Gesamtvermögen). Mit `salaryDay`, `balance = 0`, keine Fixkosten/Ziele -> `free = 0`, `shortfall = 0`, `perDay = 0`. **OK.**
* **Fall B (Normalfall):** `balance = 5'000`, offene Fixkosten `1'200`, `reserved = 500`, `saveTarget = 1'000`, `setAside = 400` (`missing = 600`), `refundDue = 200` -> `raw = 5000 - 1200 - 500 - 600 + 200 = 2'900` -> `free = 2'900`, `shortfall = 0`. **OK.**
* **Fall C (Übererfüllung/Extremwert):** `setAside = 1'500 > saveTarget = 1'000` -> `missing = 0` (kein fälschlicher Bonus). `balance = 500`, Fixkosten `1'200` -> `raw = -700` -> `free = 0`, `shortfall = 700` («CHF 700 fehlen bis zum Lohn»). **OK.**
* **Fall D (Gegenbewegung/Grenze):** Lohn am Lohntag noch nicht gebucht (`salaryOpen = heute`) -> `payday = heute`, `days = 1`, `missing = 0`, `salaryPending = true`. Fixkost am Vortag des Lohns gebucht -> in `fixedBooked`, geht nicht doppelt ab. **OK** (Ausnahme: Lohntag 1./2. am Wochenende -> `FG-036` / `FG-025`).

### 2. «Gespart, erwartet» im laufenden Lohnmonat (`SavingsScreen` + `YearPlan.rest`)
* **Klartext-Formel:**
  `saved = sum(savingsIncome im Lohnmonat) - sum(savingsExpense im Lohnmonat)`
  `expected = saved + sum(offener Lohn/13./Bonus) - sum(offene & überfällige Fixkosten, eigener Anteil, abzgl. erwarteter Fixkosten-Rückzahlung) - sum(Monatsbudgets * restlicheTage / gesamtTage, gedeckelt auf Budget-Rest)`
* **Fall A (Leer/Null):** 0 Buchungen, kein Plan -> `expected = null`, angezeigt `saved = 0.00`, `rate = null`. **OK.**
* **Fall B (Normalfall):** Lohn `6'000` gebucht, Ausgaben `1'500`, offene Fixkosten `1'000`, Budget-Rest anteilig `800` -> `expected = 4'500 - 1'000 - 800 = 2'700`. **OK.**
* **Fall C (Übererfüllung/Extremwert):** Monatsbudget `500`, bereits `700` ausgegeben -> `b - whole = -200` -> `.coerceAtLeast(0) = 0` (zieht nicht nochmals ab, Überzug steckt schon in `saved`). Rückerstattung übersteigt Ausgaben -> `expenses < 0`, `saved > income` (korrekt). **OK.**
* **Fall D (Gegenbewegung/Grenze):** Ausgabe aus Sparziel bezahlt -> `fromGoal` reduziert `savingsExpense`, mindert «Gespart» nicht. Bitcoin-Kauf -> `savingsExpense = 0`, ändert «Gespart» nicht. **OK.**

### 3. Kontostand & Gesamtvermögen (`UiState.balance`, `bankBalance`, `savingsBalance`, `netWorth`)
* **Klartext-Formel:**
  `balance = account.openingBalance + sum(ledger mit date <= heute: signed)`
  `bankBalance = balance - btcAppRest`
  `savingsBalance = savings.openingBalance - sum(transfers mit date <= heute: signed)`
  `netWorth = balance + savingsBalance + (btcValue ?: btcInvested)`
* **Fall A (Leer/Null):** 0 Buchungen, Startsaldo 0 -> alle Werte `0`. **OK.**
* **Fall B (Normalfall):** Startsaldo `2'000`, Lohn `+5'000`, Ausgabe `-1'000`, Übertrag aufs Sparkonto `-500` -> `balance = 5'500`, `savingsBalance = 500`, `netWorth = 6'000` (Übertrag vermögensneutral). **OK.**
* **Fall C (Übererfüllung/Extremwert):** Überzogenes Lohnkonto (`balance = -200`), Sparkonto `1'000` -> `netWorth = 800` korrekt, aber `WealthSplit` blendet `-200` aus (`FG-030`).
* **Fall D (Gegenbewegung/Grenze):** Vorerfasste Buchung (`date = heute + 1`) -> nicht in `balance`, sondern in `upcoming`. Änderung des BTC-Sparplan-Betrags -> `btcAppRest` springt rückwirkend (`FG-028`).

### 4. Bitcoin-Bestand & Gewinn (`Btc.position` + `BitcoinHeader`)
* **Klartext-Formel:**
  Chronologisch nach `(date, id)`: Kauf addiert `sats` und `chf` (falls `chf > 0` zu `costSats`/`cost`, sonst zu `free`). Verkauf reduziert `costSats`, `free` und `cost` proportional zum verkauften Anteil (`sold = min(m.sats, total)`), `realized += anteiliger Erlös - anteilige Kosten`.
  `gain = valueRappen(costSats, kurs) - cost`
* **Fall A (Leer/Null):** 0 Bewegungen -> `sats = 0`, `cost = 0`, `gain = null`, `averagePrice = null` (keine Division durch 0). **OK.**
* **Fall B (Normalfall):** Kauf 0.01 BTC für CHF 800, Kurs CHF 100'000/BTC -> `value = 1'000`, `gain = +200` (+25.0 %). **OK.**
* **Fall C (Übererfüllung/Extremwert):** Gewinn 9.99 % -> `abs(g) * 1000 / invested` zeigt `9.9 %` statt `10.0 %` (`FG-029`).
* **Fall D (Gegenbewegung/Grenze):** Verkauf am 1. Jan., erster Kauf am 10. Jan. -> in `Btc.position` ist am 1. Jan. `total = 0`, Verkauf wird ignoriert (`FG-038`).

---

# Pass 2B: Listen-Logik, Entitäten-Semantik, CRUD-Kaskaden, Eingaben & Backup/Migration

## 1. Klartext-Filter- & Sortier-Regeln aller Hauptlisten

| Liste / Screen | Klartext-Filter- & Sortier-Regel | Tie-Breaker / Stabilität |
|---|---|---|
| **Buchungen nach Tag** (`BookingsScreen`) | Quelle: `state.ledger` (`entries` + `transfers`). Monatsansicht: Kalendermonat (`onBookingsPage`), Seite nach laufendem Monat bündelt alles Spätere (`> thisMonth`). Vorerfasst (`date > today`) separat oben, aufsteigend nach `date`. Gebucht (`date <= today`) gruppiert nach `date` absteigend, innerhalb des Tages absteigend nach `id`. Suche/Filter gilt über alle Monate (`BookingFilter.matches` AND `matchesQuery`). | Stabil via `date DESC, id DESC` (bei `upcoming` nach `date ASC`, Tag-intern `id DESC`). |
| **Letzte Bewegungen** (`OverviewScreen`) | Quelle: `state.ledger.filter { it.date <= today }.take(5)`. Schliesst Vorerfasstes aus; enthält Ausgaben, Einnahmen, Bitcoin und Überträge. | Stabil (`date DESC, id DESC` aus `ledger`). |
| **Fällig** (`OverviewScreen` / `DueList`) | Lohn (bis 3 Monate zurück), 13. Monatslohn (2 Monate Fenster), aktive Fixkosten mit `payDate(nextDue) <= today`, BTC-Kauftag (bis 4 Wochen zurück), abzüglich bereits erkannter Buchungen (`matched`). Sortiert nach `date ASC`, gefolgt von offenen Sparziel-Vorschlägen nach dem letzten Lohn (40 Tage Fenster). Übersicht zeigt die ersten 3, Rest aufklappbar. | Nach `date ASC`, danach Reihenfolge der Generierung (`open` + `goalItems`). |
| **Fixkosten im Lohnmonat** (`SavingsScreen` – `FixedMonthCard`) | Aktive Fixkosten im Zeitraum `[pay.start(m), pay.end(m)]` (ohne im Nachbarmonat gebuchte), zugeordnet zu max. 1 Ausgabe (`FixedMonth.items`). Sortiert absteigend nach `mine` (eigener Anteil). Erledigte ohne Betragsabweichung ab 2 Stück unter «N bezahlt» zugeklappt. | Erbt sekundär `cost.name.lowercase()` aus `FixedMonth.items`. |
| **Offene Rückzahlungen** (`RepaymentsScreen`) | `state.entries.filter { it.openRefund > 0 && it.date <= today }` (Vorerfasstes erst ab Zahltag). Sortiert nach `date ASC, id ASC` (älteste zuerst). | Stabil (`date ASC, id ASC`). |
| **Auswertung** (`AnalysisScreen`) | Lohnmonat (`pay.of(date) == month`) oder Kalenderjahr (`year`). Nach Kategorie: `spentByCategory()` mit `amount > 0`, sortiert nach `amount DESC`. Nach «Zahlung an»: `ShopRanking.compute` (gruppiert nach `BookingName.key`, `amount > 0`), sortiert nach `amount DESC`. Zeigt zuerst Top 10, Rest über «Alle N anzeigen». | Stabil innerhalb gleicher Sortierung (Kotlin TimSort). |
| **Jahresübersicht** (`YearScreen`) | 12 Lohnmonate (`Jan`–`Dez`) des gewählten Jahres (`YearPlan.compute`). Vergangene leere Monate vor der ersten Buchung werden abgeschnitten (`months.drop(from)`). | Fix chronologisch `1..12`. |
| **Weitere Listen** (`CategoriesScreen`, `PlanScreen`, `BitcoinScreen`, `SavingsAccountScreen`, `GoalsSection`) | Kategorien: nach `kind`, `archived`, alphabetisch (`Collator(Lang.locale)`). Fixkosten in «Mein Plan»: nach Rhythmus gruppiert, fehlender Termin zuerst, dann `nextDue ASC`. Bitcoin: nach Jahr gruppiert, `date DESC, id DESC`. Überträge: `date DESC, id DESC` (Richtung fürs Sparkonto invertiert). Sparziele: mit Sparkonto nach `month == null, month, sortOrder, id`, sonst `sortOrder, id`. | Alle stabil definiert. |

---

## 2. Funde Pass 2B (`FG-040` bis `FG-049`)

### Listen-, Gruppier- & Filter-Logik

* **`FG-040` | P2 | `[Belegt]` | bekannt: BL-047 (S-12, S-13)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/BookingFilter.kt` (`BookingFilterPage`, `BookingFilter.matches`)
  * **Zitat:** `val draft = f.copy(minAmount = Money.parse(minText)?.takeIf { it >= 0 }, maxAmount = Money.parse(maxText)?.takeIf { it >= 0 })`
  * **Befund:** Ungültige Betragseingaben in «Ab CHF» / «Bis CHF» (z. B. Buchstaben oder negative Zahlen) liefern `null` und werden stillschweigend ignoriert, ohne Fehlerzustand (`isError`) am Feld. Ist «Ab CHF» grösser als «Bis CHF», zeigt der Filter kommentarlos 0 Treffer statt die Gegengrenze anzupassen wie beim Datumsfilter derselben Seite.

* **`FG-041` | P1 | `[Belegt]`**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/BookingsScreen.kt` (`BookingsScreen`)
  * **Zitat:** `val sum = if (f.type == TypeFilter.INCOME) list.sumOf { it.savingsIncome } else list.filter { !it.isTransfer }.sumOf { it.ownSigned }`
  * **Befund:** Bei aktiver Suche mit `TypeFilter.ALL` widerspricht die Gesamtsumme im Kopf den Gruppen-Zwischensummen darunter: `sumText` rechnet Bitcoin-Käufe über `ownSigned` (`-amount`) als negativen Posten in «Summe» ein, während sowohl `monthSums` als auch `daySum` (und der Block «Vorerfasst») Bitcoin ausdrücklich ausschliessen (`it.type != EntryType.BTC`). Beispiel: Ein einzelner Bitcoin-Kauf von CHF 500 erscheint als Treffer ohne Tages- und Monatssumme, aber im Kopf steht «Summe -500.00».

* **`FG-042` | P2 | `[Belegt]`**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/MonthBookings.kt` (`FilteredBookingsScreen`), `app/src/main/java/ch/privat/budget/ui/screens/BookingsScreen.kt` (`BookingsScreen`)
  * **Zitat:** `val out = shown.sumOf { it.savingsExpense } + (-btc).coerceAtLeast(0)`
  * **Befund:** Im Kopf von `BookingsScreen` zählen «Ausgaben bisher» mit `listExpense` (inkl. aus Sparzielen bezahlter Ausgaben). Tippt man darauf, öffnet `FilteredBookingsScreen` mit `part = EXPENSE`: Existieren im Monat sowohl normale Ausgaben als auch Ausgaben aus einem Sparziel, zeigt der Kopf von `FilteredBookingsScreen` als Hauptzahl nur `savingsExpense` (ohne Sparziel-Anteil) und den Rest separat darunter — die Hauptzahl springt dadurch gegenüber dem angetippten Wert.

* **`FG-043` | P1 | `[Belegt]`**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/BookingsScreen.kt` (`BookingsScreen`)
  * **Zitat:** `val sum = if (f.type == TypeFilter.INCOME) list.sumOf { it.savingsIncome } else list.filter { !it.isTransfer }.sumOf { it.ownSigned }`
  * **Befund:** Filtert man in der Suche nach `TypeFilter.INCOME` («Einnahmen»), listet `BookingFilter.matches` alle Buchungen mit `type == INCOME` auf — einschliesslich Rückerstattungen (`isRefund == true`). Im Kopf rechnet `sumText` jedoch mit `savingsIncome` (wo Rückerstattungen `0` sind), während die Monats- und Tagessummen darunter mit `ownSigned` rechnen (wo nicht verknüpfte Rückerstattungen positiv zählen). Kopfsumme und Gruppen-Zwischensummen widersprechen sich dadurch.

* **`FG-044` | P2 | `[Belegt]`**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/AnalysisScreen.kt` (`AnalysisScreen`)
  * **Zitat:** `SubFigure(tr("Ausgaben"), money(byCategory.sumOf { it.amount }))`
  * **Befund:** Der Kopf der Auswertung zeigt immer `byCategory.sumOf { it.amount }`, auch wenn der Nutzer unten auf «Zahlung an» (`byShop`) umschaltet. Zudem werden in beiden Ranglisten Einträge mit `amount <= 0` (z. B. Rücksendung ohne Kauf im selben Monat) ausgeblendet, sodass die Kopfsumme bei netto negativen Kategorien/Geschäften von den Ausgaben im Lohnmonat-Kopf abweichen kann und beim Umschalten zwischen «Kategorie» und «Zahlung an» nicht zwingend zur sichtbaren Rangliste passt.

---

### Eingabe-Randfälle & CRUD-Kaskaden

* **`FG-045` | P2 | `[Belegt]` | bekannt: BL-055, BL-056 (U-21 bis U-26)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/PlanScreen.kt` (`SavingsTargetDialog`), `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt` (`FixedCostScreen`), `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt` (`EditBookingScreen`), `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt` (`CategoryDialog`)
  * **Zitat:** `FormSegments(listOf(true to tr("In Prozent"), false to tr("In CHF")), percent) { if (it != percent) { percent = it; text = "" } }`
  * **Befund:** Das Hin- und Herschalten zwischen `%` und `CHF` (Sparziel pro Monat, Kosten teilen bei Buchung und Fixkost) verwirft den vorher eingegebenen Wert bzw. setzt den Prozentsatz fest auf `50`. In `CategoryDialog` bleibt beim Wechsel zwischen «Pro Monat» und «Pro Jahr» derselbe Betrag stehen (aus CHF 500/Mt. wird CHF 500/Jahr ohne Umrechnungsvorschlag).

*(Explizit entkräftet — CRUD-Kaskaden: `deleteBooking` entfernt verknüpfte `repayments` via `ON DELETE CASCADE` sowie Sparziel-Transfers via `moveGoalMoney` und stellt beides beim Undo sauber wieder her; Ausblenden einer Kategorie belässt bestehende Buchungen intakt; Löschen einer Fixkost oder eines Sparziels führt dank defensiver Lookups in `FixedMonth.pinned` und `EditBookingScreen` nicht zu Abstürzen.)*

---

### Backup, Export, Import & Migration

* **`FG-046` | P1 | `[Belegt]` | bekannt: BL-061 (D-03 bis D-07)**
  * **Ort:** `app/src/main/java/ch/privat/budget/data/Backup.kt` (`import`)
  * **Zitat:** `kind = it.getString("kind"), amount = it.getLong("amount"), date = it.getLong("date"),`
  * **Befund:** Beim Import einer Sicherung werden zentrale Domänen-Invarianten nicht geprüft: Buchungen mit unbekanntem `kind` oder `amount <= 0` (Verstoss gegen Steckbrief Punkt 14) sowie negative `sats`/`chfAmount`/`transfers.amount` werden ohne Fehler übernommen. Zudem werden verwaiste Referenzen in `bookings.goalId`, `bookings.fixedId` und `transfers.bookingId` nicht bereinigt (anders als `categoryId` und `repayments`).

* **`FG-047` | P2 | `[Belegt]` | bekannt: BL-062 (D-08 bis D-10)**
  * **Ort:** `app/src/main/java/ch/privat/budget/data/Backup.kt` (`import`), `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (`importFrom`, `importWithPassword`)
  * **Zitat:** `val accounts = root.getJSONArray("accounts").objects().map {`
  * **Befund:** Fehlt das Feld `"accounts"` im JSON, wirft `getJSONArray` eine rohe englische `JSONException("No value for accounts")` statt der vorgesehenen `InvalidBackup`-Meldung «Die Sicherung enthält kein Konto.». Auch andere JSON- oder DB-Fehler landen als rohe englische Exception-Texte (`e.message`) im UI.

* **`FG-048` | P1 | `[Belegt]` | bekannt: BL-064 (D-12, D-13)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (`setBackupPassword`)
  * **Zitat:** `_passwordOn.value = stored`
  * **Befund:** Schlägt das *Ändern* eines bereits eingerichteten Backup-Passworts fehl (`stored == false`), setzt `setBackupPassword` `_passwordOn.value = false`, obwohl der alte Schlüssel in `backupPrefs` erhalten bleibt. Nachfolgende Sicherungen bis zum Neustart werden dadurch stillschweigend unverschlüsselt gespeichert. Ausserdem bleiben beim Einschalten des Passworts ältere unverschlüsselte Auto-Backup-Dateien (bis zu 7) im Ordner liegen.

* **`FG-049` | P2 | `[Belegt]` | bekannt: BL-050 (S-17, D-14)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (`setAutoFolder`, `autoBackupIfDue`)
  * **Zitat:** `runCatching { resolver.takePersistableUriPermission(tree, flags) }`
  * **Befund:** Verweigert Android die dauerhafte Ordner-Freigabe, wird der Fehler still verschluckt und fällt erst bei der nächsten automatischen Sicherung auf. In `autoBackupIfDue` meldet der Catch-Block jeden Fehler pauschal als «Der Ordner ist nicht mehr erreichbar. Bitte wähle ihn neu.», auch bei vollem Speicher oder anderen Schreibfehlern.

---

# Pass 3: Wording, Bedeutungs-Wahrheit, Terminologie, Schweizer «ss» & Lokalisierung

## 1. Auswertung `AUTO-FUNC-PRESCAN` (Schweizer «ss», Plural-Hacks & Hardcoded UI-Text)

* **`[SZ (Eszett, inkl. Escapes)]`:** 0 Treffer (alle deutschen Texte im Code und in `util/Texts.kt` nutzen konsequent Schweizer «ss»).
* **`[Plural Hack (e)/(n) in Texten]` (3 Treffer — alle explizit entkräftet):**
  * `PlanScreen.kt:159`, `YearScreen.kt:350`, `YearScreen.kt:351`: Alle drei Treffer stammen aus Kotlin-Ausdrücken (`activeIn(now)`, `own(n)`), nicht aus sichtbaren UI-Texten.
* **`[Hardcoded UI Text]` (11 Treffer — alle explizit entkräftet):**
  * `Form.kt:235, 411` (`"0.00"`), `Common.kt:246` (`"$y"`), `FixedDetailScreen.kt:103` (`"$year: "`), `LockScreen.kt:74` & `OverviewScreen.kt:131` (`"SpendSense"`), `OverviewScreen.kt:274` (`"+${due.size - DUE_VISIBLE}"`), `OverviewScreen.kt:466` (`"Bitcoin"`), `SettingsScreen.kt:476, 481` (`"%02d:00"`), `AndroidManifest.xml:16` (`@string/app_name`). Alles Eigennamen, Zahlenformate oder XML-String-Referenzen.

---

## 2. Funde Pass 3 (`FG-050` bis `FG-065`)

### Wording-vs.-Code Wahrheitsprüfung

* **`FG-050` | P1 | `[Belegt]`**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/PlanScreen.kt` (`PlanScreen`), `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt` (`ProjectionScreen`)
  * **Zitat:** `tr("... Ausgaben in Kategorien mit Fixkost zählen nicht noch einmal als übrige Ausgaben.")`
  * **Befund:** Die «So wird gerechnet»-Texte in `PlanScreen` und `ProjectionScreen` behaupten pauschal, Ausgaben in Kategorien mit Fixkost zählten nicht noch einmal als übrige Ausgaben. Das stammt aus der früheren Durchschnittsrechnung. Heute rechnet die Planung ohne Durchschnitte mit Budgets (`BudgetViewModel.budgetMap`): Ein *Monatsbudget* in einer Kategorie mit Fixkosten gilt ausdrücklich *zusätzlich* zu den Fixkosten (`plannedBudget`: `if (!c.budgetYearly) perMonth`), nur bei *Jahresbudgets* werden die Fixkosten abgezogen.

* **`FG-051` | P1 | `[Belegt]` | bekannt: BL-049 (C-28)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt` (`BudgetApp`)
  * **Zitat:** `is BudgetViewModel.BackupResult.Failed -> tr("{0} Die Einrichtung findest du danach unter Zahnrad → Sicherung wiederherstellen.", r.message)`
  * **Befund:** Schlägt das Wiederherstellen in der Ersteinrichtung fehl, behauptet die Meldung, man finde «die Einrichtung» später unter «Zahnrad → Sicherung wiederherstellen». Dort liegt jedoch nur das Einlesen einer Sicherung, nicht die Ersteinrichtung.

* **`FG-052` | P2 | `[Belegt]` | bekannt: BL-082 (C-10, C-36)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt` (`EditBookingScreen`)
  * **Zitat:** `error = if (!triedSave || amount != null) null else if (typed != null) tr("CHF-Betrag fehlt") else tr("Betrag fehlt"),`
  * **Befund:** Steht im Betragsfeld eine ungültige Eingabe (z. B. `12..5` oder `-10`), ist `typed == null` und der Text meldet wahrheitswidrig «Betrag fehlt» statt «Ungültiger Betrag». Zudem lässt der Zweitknopf `tr("Und nächste")` im Deutschen nicht erkennen, dass er zuerst speichert (Englisch: «Save and next»).

* **`FG-053` | P2 | `[Belegt]` | bekannt: BL-063 (D-11)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt` (`SettingsScreen`), `app/src/main/java/ch/privat/budget/ui/BudgetApp.kt` (`BudgetApp`)
  * **Zitat:** `is BackupResult.Imported -> tr("{0} Buchungen und {1} Bitcoin-Einträge wurden eingelesen.", r.summary.bookings, r.summary.btc)`
  * **Befund:** Die Bestätigung nach dem Wiederherstellen einer Sicherung nennt nur Buchungen und Bitcoin-Einträge und verschweigt eingelesene Fixkosten, Sparziele und Überträge (`Backup.Summary` zählt diese nicht mit).

* **`FG-054` | P2 | `[Belegt]` | bekannt: BL-083 (C-63)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/BitcoinScreen.kt` (`BitcoinScreen`)
  * **Zitat:** `SubStat(if (up) tr("Gewinn seit Start") else tr("Verlust seit Start"), ...)`
  * **Befund:** Die Bitcoin-Seite zeigt «Ø Kaufkurs» und «Gewinn seit Start», enthält aber keinen Hinweis («So wird gerechnet»), dass Gebühren nicht eingerechnet sind und ein Startbestand ohne Kaufbetrag ausgeschlossen bleibt.

* **`FG-055` | P2 | `[Belegt]` | bekannt: BL-086 (Q-09)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt` (`OverviewScreen`)
  * **Zitat:** `Icon(AppIcons.Chevron, contentDescription = tr("Zum Monat"), ...)`
  * **Befund:** Der Screenreader-Text nennt in allen drei Sprachen noch den alten Bereichsnamen «Zum Monat» («Go to Month» / «Ir a Mes»), obwohl der Bereich am 28.12.2026 in «Lohnmonat» («Pay month» / «Mes de pago») umbenannt wurde.

---

### Terminologie-Konsistenz über alle Screens

* **`FG-056` | P1 | `[Belegt]` | bekannt: BL-032 (C-11, C-31 bis C-35)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt`, `BookingsScreen.kt`, `OccasionScreens.kt`, `AnalysisScreen.kt`, `MonthBookings.kt`
  * **Zitat:** `AppCard { PlanLink(tr("Auswertung"), tr("Nach Kategorie oder Geschäft"), null) { onOpenAnalysis(month) } }`
  * **Befund:** Mehrere Screens nutzen noch die alten Begriffe «Geschäft» und «Bezeichnung», obwohl die Felder bei Ausgaben, Einnahmen und Fixkosten auf «Zahlung an» / «Zahlung von» und «Wofür» umgestellt wurden: «Nach Kategorie oder Geschäft» (`SavingsScreen`) vs. «Zahlung an» (`AnalysisScreen`), «Bezeichnung oder Betrag» (`BookingsScreen`), «mit diesem Wort in der Bezeichnung» / «Bezeichnung mit «{0}» im Zeitraum» (`OccasionScreens`) sowie «Ohne Bezeichnung» (`AnalysisScreen`, `BookingsPart`).

* **`FG-057` | P2 | `[Belegt]` | bekannt: BL-077 (C-37 bis C-40)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt` (`GoalsSection`, `GoalState`, `GoalDialog`), `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (`closeGoal`)
  * **Zitat:** `FormAction(if (current.closedAt == null) tr("Ziel abschliessen") else tr("Ziel wieder öffnen"), ...)`
  * **Befund:** Für den abgeschlossenen Zustand eines Sparziels werden zwei Begriffe vermischt: «eingelöst» / «Eingelöst» in Liste und Kopf vs. «Ziel abschliessen» im Dialog und «abgeschlossen» in der Bestätigung (ebenso auf Spanisch: «cumplidas» vs. «Cerrar meta» / «cerrada»).

* **`FG-058` | P2 | `[Belegt]` | bekannt: BL-078 (C-41 bis C-44)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/PlanScreen.kt`, `CategoriesScreen.kt`, `OverviewScreen.kt`, `SavingsScreen.kt`
  * **Zitat:** `if (f.saveMissing > 0) CalcLine(tr("Monats-Sparziel, noch offen"), f.saveMissing, onClick = onOpenPlan)`
  * **Befund:** Das monatliche Sparziel trägt drei verschiedene Namen: «Sparziel pro Monat» (`PlanScreen`), «Monats-Sparziel» (`CategoriesScreen`, `OverviewScreen`) und «Ziel» (`SavingsScreen`).

* **`FG-059` | P2 | `[Belegt]` | bekannt: BL-079 (C-12, C-13, C-45 bis C-55)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/PlanScreen.kt`, `ProjectionScreen.kt`, `SetupScreen.kt`, `BalanceDialog.kt`, `SavingsAccountScreen.kt`, `AnalysisScreen.kt`, `CategoriesScreen.kt`, `SavingsScreen.kt`
  * **Zitat:** `if (plan.salary13) tr("13. Lohn im {0}{1}", monthName(plan.month13), ...)`
  * **Befund:** Mehrere uneinheitliche Ausdrücke für dasselbe Konzept: «13. Lohn» vs. «13. Monatslohn»; «laut E-Banking» (`SetupScreen`) vs. «laut Bank-App» (`BalanceDialog`) vs. «laut Bank» (`SavingsAccountScreen`); «ohne Budget» (`AnalysisScreen`) vs. «kein Budget» (`CategoriesScreen`); «/ Mt.» vs. «pro Monat» / «/ Jahr»; «Trag zuerst…» (`PlanScreen`) vs. «Trage zuerst…» (`ProjectionScreen`).

---

### Fehler-, Bestätigungs- & Leerzustands-Texte

* **`FG-060` | P1 | `[Belegt]` | bekannt: BL-030 (F-08, F-09, F-14)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/BudgetViewModel.kt` (`saveBooking`, `budgetHint`)
  * **Zitat:** `val budget = cat.monthlyBudget?.takeIf { it > 0 } ?: return`
  * **Befund:** Nach dem Speichern einer Einnahme oder einer Ausgabe ohne Budget erscheint keinerlei Bestätigung. Besonders beim Ablauf «Und nächste» leeren sich nur still die Felder, ohne sichtbare Rückmeldung, dass gespeichert wurde.

* **`FG-061` | P2 | `[Belegt]` | bekannt: BL-081 (C-30)**
  * **Ort:** `app/src/main/java/ch/privat/budget/notify/Reminders.kt` (`text`)
  * **Zitat:** `else -> tr("Zum Erfassen antippen.")`
  * **Befund:** Einzige verbliebene Tipp-Anleitung in der App — verstösst gegen die Regel in `CLAUDE.md` («keine «Tippe …»-Anleitungen»).

---

### Sprachen, Übersetzungen, Pluralisierung & Formate

* **`FG-062` | P1 | `[Belegt]` | bekannt: BL-027 (Q-01, Q-02)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/BitpandaKeyDialog.kt` (`BitpandaKeyDialog`), `app/src/main/java/ch/privat/budget/ui/CategoryIcons.kt` (`groups`), `app/src/main/java/ch/privat/budget/util/Texts.kt` (`t8`)
  * **Zitat:** `t("Schlüssel", "Spanner", "Llave de tuercas")`
  * **Befund:** Das Eingabefeld für den Bitpanda-API-Schlüssel (`BitpandaKeyDialog`: `tr("Schlüssel")`) und das Werkzeug-Symbol (`CategoryIcons`: `Item("wrench", trKey("Schlüssel"), ...)`) teilen sich denselben deutschen Übersetzungsschlüssel. Auf Englisch heisst das API-Key-Feld dadurch «Spanner» und auf Spanisch «Llave de tuercas» (Schraubenschlüssel).

* **`FG-063` | P1 | `[Belegt]` | bekannt: BL-028 (Q-03 bis Q-08)**
  * **Ort:** `app/src/main/java/ch/privat/budget/util/Texts.kt` (`t12`, `t26`, `t32`), `OverviewScreen.kt`, `Form.kt`, `BookingFilter.kt`, `EditBookingScreen.kt`
  * **Zitat:** `t("bis {0}, noch {1}{2}{3}", "until {0}, {1}{2} left{3}", "hasta el {0}, faltan {1}{2}{3}")`
  * **Befund:** Mehrere Grammatik- und Genusfehler auf Spanisch (`es-MX`): Am Tag vor dem Lohn entsteht «faltan 1 día» (Pluralverb statt «falta 1 día»); der gemeinsame Schlüssel `tr("Alle")` -> `"Todo"` passt weder zu «Categorías» («Todas») noch zu «Movimientos» («Todos»); `tr("Keine")` -> `"Ninguna"` wird für männliches «Gasto fijo» verwendet (korrekt: «Ninguno»).

* **`FG-064` | P2 | `[Belegt]` | bekannt: BL-080, BL-096 (C-25 bis C-27, C-29, C-56 bis C-62, J-01 bis J-34)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt`, `OverviewScreen.kt`, `YearScreen.kt`, `SetupScreen.kt`, `SettingsScreen.kt`, `BudgetViewModel.kt`, `util/Texts.kt`
  * **Zitat:** `tr("Du gibst {0} pro Monat mehr aus als du verdienst", ...)`
  * **Befund:** Einzelne Rechtschreib-, Zeichensetzungs- und Stilfehler im Deutschen: fehlendes Komma vor «als» (`ProjectionScreen`), Anglizismus «Gespart in 2026» (`OverviewScreen`), fehlende Schlusspunkte in Warnkarten (`YearScreen`), Pfeil `→` im Fliesstext (`SetupScreen`), überflüssige Bindestriche («Sicherungs-Passwort», «Passwort-Schutz»). Zudem werden über 30 Texte aus Satzstücken zusammengesetzt (Verstoss gegen `CLAUDE.md`: «ganze Sätze mit Platzhaltern»).

* **`FG-065` | P2 | `[Belegt]` | bekannt: BL-085, BL-086 (C-18, C-24, Q-10 bis Q-13)**
  * **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/BookingsScreen.kt` (`sumText`), `MonthBookings.kt` (`CategoryScreen`), `Common.kt` (`calcDate`), `YearScreen.kt` (`dayFmt`), `util/PayPeriod.kt` (`fmt`)
  * **Zitat:** `return (if (f.type == TypeFilter.ALL && value > 0) "+" else "") + ch.privat.budget.ui.amountText(hide, value)`
  * **Befund:** Uneinheitliche Betrags- und Datumsformate: In der Suche steht das Pluszeichen *vor* «CHF» (`+CHF 1'234.50`), während `Money.format` das Minuszeichen *nach* «CHF» setzt (`CHF -1'234.50`). In `CategoryScreen` zeigt die 12-Monats-Liste Beträge mit «CHF», alle anderen Listen ohne. `calcDate` (`Common.kt`), `dayFmt` (`YearScreen.kt`) und `PayPeriods.fmt` formatieren über `Lang.date("d. MMM")` statt `Dates.dayMonth(...)`, sodass Daten im Folge- oder Vorjahr ohne Jahreszahl erscheinen.