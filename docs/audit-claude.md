# UX/UI-Folgeaudit 2027-q1-2 (Claude)

- **Playbook:** `docs/vorlagen/audit-playbook.md` (v4.1)
- **App-Stand:** Commit `a3932501` (`origin/main`, v1.0.645, Pull Request 164)
- **Verglichen mit:** Commit `c909d28` (Pull Request 155), dem Stand des letzten Design-Audits 2027-q1
- **Datum:** 1. Januar 2027
- **Branch:** `audit/ux-2027-q1-2`
- **Fund-IDs:** ab `UC-173` (die Nummern bis `UC-172` gehören zum letzten Audit)
- **Zweitprüfung:** keine, es gibt keinen Gemini-Bericht

| Pass | Inhalt | Stand |
|---|---|---|
| 0 | Aufräumen, Umfang, Branch vorbereiten | erledigt, 1.1.2027 |
| 1 | Layout, Design-System, 384 dp | offen |
| 2 | Barrierefreiheit, Tastatur, Zustände, System-Leisten | offen |
| 3 | Hierarchie, Ersterlebnis, Schriftbild, Alltag | offen |
| 4 | Bericht mit Pflicht-Outputs 1 bis 3 | offen |

## Anhang: Rohfunde Pass 1–3

### Pass 0: Vorbereitung

**Umfang.** `git tag -l "audit-*"` ergibt nichts, es wurde nie ein Audit-Tag gesetzt. Als Vergleich dient darum der App-Stand des letzten Design-Audits (`c909d28`). Seither kamen die Pull Requests 157 bis 164 dazu: 51 Dateien unter `app/`, davon 44 im App-Code und 7 Tests. Geprüft wird nur, was sich darin geändert hat, samt direkter Auswirkung auf dieselbe Seite.

| Geändert und geprüft | Dateien |
|---|---|
| Übersicht, «Fällig», Rückblick | `ui/screens/OverviewScreen.kt`, `ui/DueList.kt` |
| Buchungen, Suche, Filter | `ui/screens/BookingsScreen.kt`, `BookingFilter.kt`, `ui/components/BookingRow.kt` |
| Lohnmonat, Kategorie, Anlass, Vermögen | `ui/screens/SavingsScreen.kt`, `MonthBookings.kt`, `OccasionScreens.kt`, `Goals.kt` |
| Erfassen und Bearbeiten | `ui/screens/EditBookingScreen.kt`, `CurrencySheets.kt`, `ui/components/Form.kt` |
| Auswertung und Diagramme | `ui/screens/AnalysisScreen.kt`, `Charts.kt` |
| Planen: Mein Plan, Kategorien, Jahr, Projektion, Fixkost | `ui/screens/PlanScreen.kt`, `CategoriesScreen.kt`, `YearScreen.kt`, `ProjectionScreen.kt`, `FixedDetailScreen.kt` |
| Konten: Sparkonto, Bitpanda, Abgleich | `ui/screens/SavingsAccountScreen.kt`, `BitpandaScreen.kt`, `BalanceDialog.kt`, `BtcOpeningDialog.kt`, `BitpandaKeyDialog.kt` |
| Einstellungen, Einrichtung, Sperre | `ui/screens/SettingsScreen.kt`, `SetupScreen.kt`, `LockScreen.kt`, `BackupPassword.kt` |
| Gemeinsames | `ui/BudgetApp.kt`, `MainActivity.kt`, `ui/BudgetViewModel.kt` (Meldungen), `ui/screens/Common.kt`, `ui/components/AskSheet.kt`, `InputSheet.kt`, `TabHeader.kt`, `ui/CategoryIcons.kt`, `ui/theme/Color.kt`, `Theme.kt`, `util/Lang.kt`, `util/Texts.kt` |

**Nicht geprüft, weil unverändert:** `ui/screens/BitcoinScreen.kt`, `RepaymentsScreen.kt`, `ui/PayAccount.kt`, `ui/Privacy.kt`, `ui/Icons.kt`, `ui/components/SubPage.kt`, `SwipeBookingRow.kt`, `Feedback.kt`, `ui/theme/Tokens.kt`, `Type.kt`, `ThemeFade.kt` und alle Ressourcen. Sie werden nur gelesen, wo ein geänderter Baustein sie berührt.

**Dazu:** Nachprüfung, ob die im letzten Audit bestätigten Punkte (`UM-27Q1-…`, Backlog «umgesetzt») am Code wirklich gelöst sind.

**Grundlagen**

| Datei | Vorhanden |
|---|---|
| `CLAUDE.md`, `docs/ui-standards.md`, `docs/entscheidungen.md` (mit «Nicht umsetzen») | ja |
| `audit-config.json` | **nein** |

**Aufgeräumt.** Aus dem alten Master-Bericht nach `docs/backlog.md` übertragen: 4 offene Gerätetests (UM-27Q1-062, 073, 074, 153). UM-27Q1-136 stand schon dort. UM-27Q1-033 entfällt (grosse Schrift). Die 13 entkräfteten Funde stehen in `docs/entscheidungen.md`. Danach gelöscht: `docs/audit-claude.md`, `docs/audit-gemini.md`, `docs/audit-master.md`, letzter Stand `a393250`. Andere alte Dokumente wie `docs/brief-*` gibt es nicht.

**Grosse Schrift:** nicht geprüft, auch wo das Playbook sie verlangt (Entscheid von Yannic vom 31.12.2026, endgültig). Ebenso entfällt der Ausbau der Vorlesefunktion.

**Bilder:** Robolectric über GitHub Actions auf dem Wegwerf-Branch `tmp/screenshots`, weil es in der Sandbox kein Android SDK gibt.
