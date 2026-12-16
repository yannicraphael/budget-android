# Brief: Umsetzung zweites Audit (Dezember 2026)

Grundlage: `docs/audit-2026-12-2.md` (PR 62), Yannics Entscheide vom 16.12.2026 23:00 («Alles nach deinen Empfehlungen»), `docs/ui-standards.md`, `CLAUDE.md`. Vorlage `docs/vorlagen/implementation-brief.md`.
**Keine Datenbankänderung.** Alle Schritte betreffen Oberfläche und reine Rechenfunktionen in `util/`.
Befund A1 (Absturz in den Fenstern von unten) wird separat behoben und ist hier vorausgesetzt.

Kennzeichen: `[ASSUMPTION]` = Annahme, `[VERIFY IN CODE]` = vor dem Bau im Code nachsehen, `[VERIFY ON DEVICE]` = nur auf dem Handy prüfbar.

---

## 1. Leitplanken

**Pakete**
- `ui/theme/`: `Color.kt`, `Theme.kt`, `Type.kt`, neu `Tokens.kt` (Abstände, Formen, Rollen).
- `ui/components/` (neu): `TabHeader.kt`, `HeroCard.kt`, `ListRow.kt`, `InputSheet.kt` (ersetzt `screens/Sheets.kt`). Bestehende Bausteine aus `screens/Common.kt` (`AppCard`, `SectionLabel`, `AppTopBar`, `MonthSwitcher`, `FitText`, `EmptyState`) ziehen dorthin um, Namen bleiben.
- Bildschirme bleiben in `ui/screens/`. `SavingsScreen` wird in `MonthScreen.kt` und `WealthScreen.kt` geteilt.

**Zustand**
- Bleibt: ein `BudgetViewModel`, `StateFlow`s, Bildschirme bekommen Zustand und Rückrufe als Parameter (einseitiger Datenfluss).
- Neue Rechnungen nur als reine Funktionen in `util/` mit Test (`FreeToSpend`, `YearPlan`).
- Teure Ableitungen im Bildschirm mit `remember(<Eingaben>)` (Monat: Buchungen, Lohnmonat, Plan).
- Rückgängig immer über `Snack(text, undo)` im ViewModel. Kein Rückfragefenster für umkehrbare Aktionen.

**Zahlen, Farben, Bedienung**
- Beträge über `money()`/`amountText()` (verbergen, `tnum` über `Type.kt`), `maxLines = 1`, `softWrap = false`. Minuszeichen bleibt «-» (Yannics Entscheid).
- Farbe nie allein: Einnahme «+» und grün, Ausgabe «-» in Textfarbe, überschritten rot **mit** Wort.
- Tippflächen ≥ 48 dp (`minimumInteractiveComponentSize()` oder `heightIn(min = 48.dp)`).
- Häufige Aktionen unten: «+» unten rechts, «Speichern» unten fest, Fenster von unten.

---

## 2. Design-System-Tokens

### 2.1 Farben

Basisfarben in `Color.kt` bleiben. Neu: Rollen für Kopf und Hauptkarte, damit der Dunkelmodus die Ebenen trennt (Audit C1, G11).

```kotlin
// ui/theme/Tokens.kt
@Immutable
data class BrandColors(
    val header: Color,          // Kopf der vier Bereiche
    val sheet: Color,           // graues Blatt unter dem Kopf (= background)
    val hero: Color,            // Hauptkarte in Unterseiten (Plan, Jahr, Projektion)
    val onHeader: Color,        // Schrift auf Kopf/Hauptkarte
    val onHeaderMuted: Color,
    val onHeaderIncome: Color,
    val onHeaderNegative: Color,// ersetzt Color(0xFFFF8A80) im Übersichtskopf
    val headerLine: Color,
    val accent: Color,          // Gold: Marke und Sparen
)

val LightBrand = BrandColors(
    header = Navy, sheet = Paper, hero = Navy,
    onHeader = Color.White, onHeaderMuted = OnNavyMuted, onHeaderIncome = PositiveOnNavy,
    onHeaderNegative = Color(0xFFFF8A80), headerLine = NavyLine, accent = Gold,
)
val DarkBrand = BrandColors(
    header = Color(0xFF1B2A4A), sheet = Color(0xFF111B30), hero = Color(0xFF24365C),
    onHeader = Color.White, onHeaderMuted = OnNavyMuted, onHeaderIncome = PositiveOnNavy,
    onHeaderNegative = Color(0xFFFF8A80), headerLine = Color(0xFF3A4A6B), accent = Gold,
)
val LocalBrand = staticCompositionLocalOf { LightBrand }
object Brand { val colors: BrandColors @Composable @ReadOnlyComposable get() = LocalBrand.current }
```

`DarkColors` in `Theme.kt`: `background = DarkBrand.sheet`, `surface = Color(0xFF18233B)`, `surfaceContainer* ` entsprechend. `BudgetTheme` stellt `LocalBrand` bereit.
`[ASSUMPTION]` Dunkelwerte vor dem Bau messen: Kopf/Blatt, Blatt/Karte, Karte/Hauptkarte je ≥ 1.2:1; Text auf allen ≥ 4.5:1.

**Gold-Regel (G5):** `accent` nur für «+», «gespart», Sparziel-Balken, Bitcoin-Anteil. Laufender Monat (Jahr, Kategorie-Säulen) = `primary` plus Text «heute»; Vorerfasst-Rahmen = `outline` gestrichelt.

**Navigation (G6):** `indicatorColor = MaterialTheme.colorScheme.secondaryContainer`, Beschriftung gewählt `FontWeight.SemiBold`.

### 2.2 Schrift

`Type.kt` bleibt (Inter, `tnum`, Worttrennung). Feste Rollen:

| Rolle | Stil | Änderung |
|---|---|---|
| Hauptzahl im Kopf | `displayMedium` 38 sp | Buchungen, Monat, Vermögen von `displaySmall` auf `displayMedium` |
| Kennzahl Hauptkarte | `displaySmall` 32 sp | bleibt |
| Abschnitt | `titleSmall` 14 sp SemiBold, `onBackground` | `SectionLabel` statt `labelMedium` grau (G3) |
| Listenzeile | `bodyLarge` 15 sp Medium | `titleMedium` in Zeilen ersetzen (G4) |
| Nebentext | `bodySmall` 13 sp, `onSurfaceVariant` | bleibt |

### 2.3 Abstände, Formen, Erhöhung

```kotlin
object Space { val xs = 4.dp; val s = 8.dp; val m = 12.dp; val l = 16.dp; val xl = 24.dp; val xxl = 32.dp
    val headerText = 24.dp; val listFoot = 96.dp }
object Radius { val chip = 8.dp; val field = 12.dp; val card = 16.dp; val sheet = 28.dp }
val CardShape = RoundedCornerShape(Radius.card)                 // war 14 dp
val SheetTopShape = RoundedCornerShape(topStart = Radius.sheet, topEnd = Radius.sheet) // war 24 dp
```
Erhöhung: flach (0 dp); «+» Standard des FAB. Tiefe über Farbe.
Inhalt in Karten: immer 16 dp links und rechts (G2). Rohe `Card(... padding 20.dp)` in Monat entfällt.

### 2.4 Komponenten-Richtlinien

| Komponente | Regel |
|---|---|
| Karte | nur `AppCard` (16 dp Rand aussen, 16 dp innen, `CardShape`) |
| Kopf Bereich | nur `TabHeader` |
| Kopf Unterseite | nur `AppTopBar` |
| Kennzahl Unterseite | `HeroCard` (`Brand.colors.hero`) |
| Eingabe 1–3 Felder | `InputSheet` (Fenster von unten); Inhalt **ohne** eigenes `verticalScroll` |
| Lange Eingabe | eigene Unterseite (Fixkost) |
| Bestätigung | `material3.AlertDialog` mittig |
| «+» | goldener FAB, auf Vermögen mit Bitcoin vorgewählt |
| Navigation | 4 Bereiche, Pille + halbfett |

---

## 3. Screen-Spezifikationen

### 3.1 Übersicht

Ziel: «Wie viel darf ich bis zum Lohn ausgeben, und was ist fällig?» ohne Scrollen.

```
┌ TabHeader ──────────────────────────┐
│ SpendSense                Auge  Rad │  48 dp
│ Frei bis zum Lohn                 › │  Antippen: Rechnung auf/zu
│ CHF 1'240.00                        │  displayMedium, FitText
│ bis 22. Dez. · 6 Tage · etwa 206/Tag│
│ ! Lohn noch nicht gebucht           │  nur bei Lücke (gold, 13 sp)
│ Vermögen CHF 48'200            ›    │  → Tab Vermögen
│ ● 820 gespart im November      ›    │  → Tab Monat
├ Blatt ──────────────────────────────┤
│ Rechnung bis zum Lohn (wenn offen)  │
│ Fällig (3 + «Alle N»)               │
│ Hinweise (Sicherung, Rückblick)     │
│ Konten · Bitcoin kompakt · Letzte 5 │
└─────────────────────────────────(+)─┘
```
- Schnellaktionen entfallen (Entscheid 1). `onOpenPlan`, `onOpenYear`, `onAddBtc` aus `OverviewScreen` entfernen; Bitcoin-Zeile bleibt (→ Vermögen).
- Warnzeile, Priorität: «Lohn noch nicht gebucht» vor «N Fixkosten ohne Termin». Nur eine Zeile.
- Rechnung (`FreeRow` ohne doppelten Titel und Betrag) als erste Karte im Blatt.
- Zustände: nicht geladen → nichts (wie heute, `appear`); kein Lohntag → Gesamtvermögen als Hauptzahl + Zeile «Lohntag in Mein Plan eintragen ›»; `free < 0` → `onHeaderNegative` mit «-»; Beträge verborgen → `••••`.
- Tap-Budget: Hauptzahl 0, Rechnung 1, Buchen eines Fälligen 1.
- Abnahme: bei 384 dp und normaler Schrift ist der erste «Fällig»-Posten ohne Scrollen sichtbar `[VERIFY ON DEVICE]`; Layout-Prüfung im Ablauf-Test leer.

**«Frei bis zum Lohn» am Lohntag (Entscheid 2, Audit B1)**
```kotlin
// util/FreeToSpend.kt
fun compute(
    today: LocalDate, balance: Long, salaryDay: Int, fixed: List<FixedCost>, btcWeekday: Int?, btcDone: LocalDate?,
    btcAmount: Long?, reserved: Long, planned: List<Pair<LocalDate, Long>> = emptyList(), refundDue: Long = 0,
    /** Lohn dieses Monats ist fällig (Datum ≤ heute), aber noch nicht gebucht */
    salaryOpen: LocalDate? = null,
): Result
data class Result(..., val salaryPending: Boolean = false)
```
- Mit `salaryOpen != null`: `payday = salaryOpen`, Fixkosten und Bitcoin nur vor diesem Datum (= keine), `days` = 1, `salaryPending = true`.
- ViewModel: `salaryOpen` = Datum des `DueItem` mit `kind == SALARY` und `date <= today` aus `due` (`combine` um `due` erweitern). `[VERIFY IN CODE]` dass `DueList` das Lohn-Item am Lohntag schon liefert (F9 hakt nach Buchung ab).
- Tests in `FreeToSpendTest`: Lohntag ohne Buchung, Lohntag mit Buchung, Lohn verspätet (23.), Wochenende (Lohn am Freitag).

### 3.2 Buchungen

```
┌ TabHeader ───────────────────┐
│ Buchungen               Lupe │
│ ‹    Dezember 2026        ›  │  MonthSwitcher(onHeader), Wischen links/rechts
│ Ausgaben bisher              │
│ CHF 2'310.40                 │  displayMedium
│ +6'120 Einnahmen · 500 in BTC│
├ Blatt ───────────────────────┤
│ Vorerfasst (grau gestrichelt)│
│ Tagesgruppen …               │
└──────────────────────────(+)─┘
```
- Eingeklappt (wie heute): eine Zeile Monat + Ausgaben.
- Suche: Trefferliste mit Monatstrennern («November 2026»), Kopf zeigt «23 Treffer» und Summe (F3).
- Wischen: `HorizontalDragGesture` auf dem Kopf, nicht auf der Liste (Liste hat vertikales Scrollen) `[ASSUMPTION]`.
- Zustände: leer (wie heute), Monat ohne Buchungen, Suche ohne Treffer.

### 3.3 Monat

```
┌ TabHeader ───────────────────────┐
│ Monat                            │
│ ‹ November · 22.11.–21.12.     › │
│ Gespart                          │
│ CHF 820.00                       │
│ Sparquote 13 % · Ziel 15 %       │
│ Ein 6'120   Aus 4'800   BTC 500  │
│ Buchungen ansehen ›              │
├ Blatt ───────────────────────────┤
│ Monatsbudgets         Bearbeiten │
│ Jahresbudgets 2026               │
│ Fixkosten im November            │
│  ○ Krankenkasse  25. Dez  Buchen │
│ Ausgaben ohne Budget             │
│ Wofür ging das Geld weg?         │
│ Letzte 12 Monate                 │
└──────────────────────────────(+)─┘
```
- Inhalt der heutigen nachtblauen Karte wandert in den Kopf.
- Budgetzeile: «Über Plan» in dieselbe Zeile wie «Noch X übrig» (`Noch 180 übrig · über Plan`), Detail per Antippen in `CategoryYearScreen`.
- Fixkosten-Zeile (Audit D2): Antippen öffnet `fixed/{id}` (neue Unterseite), offene Posten mit Zahltag ≤ heute haben Knopf «Buchen» (gleiche Funktion wie «Fällig», mit Rückgängig).
- Zustände: kein Lohn gebucht → Kalendermonat (wie heute); künftiger Monat → «nur vorerfasste Buchungen»; keine Budgets → Leerzustand mit «Budgets festlegen».

### 3.4 Vermögen

```
┌ TabHeader ───────────────────────┐
│ Vermögen                         │
│ Gesamtvermögen                   │
│ CHF 48'200.00                    │
│ ████████░░░  Konto 62 % · BTC 38 │
├ Blatt ───────────────────────────┤
│ Bitcoin (BitcoinCard)            │
│ Verlauf (Linie)                  │
│ Sparziele            Neues Ziel  │
│ Planen: Mein Plan · Jahr · Proj. │
└────────────────────────────(+₿)─┘
```
- `WealthSplit` wandert in den Kopf (Farben `onHeader`/`accent`).
- «+» öffnet `edit?newBtc=true`.

### 3.5 Unterseite Fixkost (neu, Audit E3)

Route `fixed/{id}` (`id = -1` neu). Kopf `AppTopBar` («Fixkost» / «Neue Fixkost»), Inhalt scrollt, «Speichern» unten fest wie beim Erfassen.
Felder in dieser Reihenfolge: Bezeichnung, Betrag pro Zahlung, Wie oft (Chips), Nächste Zahlung (Chip-Zeile + Kalender), Zahlungsart (nur mit Termin), Kategorie (`LazyRow` Chips, zuletzt benutzte zuerst), Mein Anteil (% / CHF), Befristet bis. Hilfetexte je ein Satz. «Löschen» unten mit Rückgängig.
Mit `askDate = true` (Termin fehlt): Kalender öffnet sofort.
Zurück mit geänderten Feldern: mittiger Dialog «Änderungen verwerfen?».
`FixedCostDialog` entfällt; `PlanScreen` und `FixedMonthCard` navigieren hierher.

### 3.6 Erfassen

- Favoriten als eine waagrechte `LazyRow` (E1), Reihenfolge: Typ, Betrag, Kategorie, Datum, Notiz, Favoriten-Zeile darüber nur wenn `favorites.size ≤ 3`, sonst unter der Notiz `[ASSUMPTION]`.
- Meldungen auf dieser Seite (Favorit) über dem «Speichern»-Knopf: `SnackbarHost` mit `Modifier.padding(bottom = 88.dp)` wenn Route `edit` (E2).

### 3.7 Kleinere Seiten

| Seite | Änderung |
|---|---|
| Jahresübersicht | «Bis Ende <Monat> gebucht» aus `state.currentPeriod.minusMonths(1)` (F1); Jahreswahl mit `MonthSwitcher`-Pfeilen, erstes Jahr = Jahr der ersten Buchung (F2); «Buchungen ansehen» als `TextButton` |
| Projektion | «Monatslohn eintragen» als `Button` (48 dp) |
| Kategorie übers Jahr | `semantics { contentDescription }` für das Säulendiagramm (F4) |
| Einstellungen | neue Zeile «Kategorien und Budgets» unter «Darstellung» (D3) |
| Navigation | Symbol «Monat» = Kalenderblatt ohne Tage (G7) |
| Hinweistexte | «Tippe …» nur noch in Leerzuständen; Rechenerklärungen in Jahr und Projektion hinter «So wird gerechnet» zum Aufklappen (G8) |

---

## 4. Composables und State-Verträge

```kotlin
// ui/components/TabHeader.kt
@Composable
fun TabHeader(
    title: String,
    collapsed: Boolean,
    actions: @Composable RowScope.() -> Unit = {},
    switcher: (@Composable () -> Unit)? = null,     // MonthSwitcher in Weiss
    collapsedContent: @Composable RowScope.() -> Unit = {}, // eine Zeile eingeklappt
    content: @Composable ColumnScope.() -> Unit,    // Hauptzahl und Nebenzahlen
)

// Wrapper für alle vier Bereiche: Kopf + Blatt mit runden Ecken + LazyColumn
@Composable
fun TabScaffold(
    header: @Composable (collapsed: Boolean) -> Unit,
    listState: LazyListState = rememberLazyListState(),
    content: LazyListScope.() -> Unit,              // endet immer mit 96-dp-Fuss
)

@Composable
fun MonthSwitcher(label: String, sub: String?, canPrev: Boolean, canNext: Boolean,
    onPrev: () -> Unit, onNext: () -> Unit, onHeader: Boolean = false, note: String? = null, modifier: Modifier = Modifier)

@Composable
fun HeroCard(label: String, amount: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit = {})

@Composable
fun ListRow(title: String, modifier: Modifier = Modifier, subtitle: String? = null, amount: String? = null,
    amountColor: Color = Color.Unspecified, leading: (@Composable () -> Unit)? = null, chevron: Boolean = false,
    onClick: (() -> Unit)? = null)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputSheet(onDismissRequest: () -> Unit, title: String, confirmLabel: String, confirmEnabled: Boolean,
    onConfirm: () -> Unit, dismissLabel: String = "Abbrechen", content: @Composable ColumnScope.() -> Unit)
```
Einklappen: `collapsed` aus `listState` mit Hysterese wie heute in `BookingsScreen` (aus `pos > 300` und `total ≥ 8`, ein bei `pos == 0`). Statusleiste: auf allen vier Bereichen helle Symbole (`BudgetApp`: `onOverview` → `onMainTab`).

**Rückgängig bei «Fällig» (A3)**
```kotlin
// BudgetViewModel
fun handleDue(item: DueItem, book: Boolean, amount: Long? = null)  // bleibt
// neu innen: vorherigen Zustand merken und Snack mit undo setzen
private suspend fun dueSnapshot(item: DueItem): DueUndo
data class DueUndo(val settingKey: String?, val oldSetting: String?, val fixedId: Long?, val oldNextDue: Long?, val bookingId: Long?)
```
Texte: «Miete gebucht», «Miete übersprungen», «Lohn als erledigt markiert». Nur bei Aufruf aus der Oberfläche, nicht beim automatischen Abhaken (F9: `handleDue(..., book = false)` aus `due`): neuer Parameter `silent: Boolean = false`.

**Test für Fenster-Inhalte (A2)**: `app/src/test/.../ui/SheetContentTest.kt` (Robolectric, Compose-Test): zeichnet den Inhalt jedes `InputSheet` in `Column(Modifier.verticalScroll(rememberScrollState()))` ohne `ModalBottomSheet` und prüft, dass der Titel sichtbar ist. Dafür Inhalt jedes Fensters als eigene `@Composable ...Content(...)`-Funktion herauslösen.

---

## 5. Umsetzungspaket

Jeder Schritt ein Pull Request, Testbau grün vor dem Öffnen, Beschreibung auf Deutsch. Ablauf-Test und Layout-Prüfung in jedem Schritt mitziehen; Web-Vorschau nachführen.

| Schritt | Ziel | Dateien | Akzeptanz | Risiko |
|---|---|---|---|---|
| **1 Tokens und Theme** | `Tokens.kt` (`BrandColors`, `Space`, `Radius`), `LocalBrand` in `BudgetTheme`, Dunkelwerte, Navigation mit Pille, `SectionLabel` stärker | `ui/theme/*`, `BudgetApp.kt`, `Common.kt` | Hell sieht bis auf Abschnittstitel, Radien 16 und Tab-Pille gleich aus; Dunkel: Kontrastwerte aus 2.1 gemessen | gering |
| **2 Sicherheit** | Rückgängig bei «Fällig» (A3), Fenster-Inhalt-Test (A2), `InputSheet` mit eigenem Namen | `BudgetViewModel.kt`, `screens/*Dialog*`, `ui/components/InputSheet.kt`, Test | Fehltipp auf «Überspringen» lässt sich mit einem Tipp zurücknehmen; Test öffnet alle Fensterinhalte | mittel (viele Fenster) |
| **3 Übersicht** | Schnellaktionen weg, Kopf mit Lohndatum und Warnzeile, Rechnung oben, Vermögen antippbar, Lohntag-Logik (B1) | `OverviewScreen.kt`, `FreeToSpend.kt`, `BudgetViewModel.kt`, `FreeToSpendTest` | Abnahme 3.1; vier neue Tests grün | gering |
| **4 Gemeinsamer Kopf** | `TabHeader`, `TabScaffold`, `MonthSwitcher` hell auf Nachtblau; Buchungen umstellen | `ui/components/*`, `BookingsScreen.kt` | Buchungen sehen aus wie heute, nur mit gemeinsamem Baustein; Wischen zwischen Monaten | mittel |
| **5 Monat und Vermögen** | `SavingsScreen` teilen, beide mit `TabHeader`, `remember` für Berechnungen, «+» auf Vermögen = Bitcoin | `MonthScreen.kt`, `WealthScreen.kt`, `BudgetApp.kt` | Jede Funktion aus Audit 1.2 erreichbar; vier Bereiche gleich aufgebaut | **hoch** (Umzug) |
| **6 Fixkost als Seite** | Route `fixed/{id}`, Fixkosten-Zeile in Monat öffnet sie, «Buchen» in der Zeile | `FixedCostScreen.kt` (neu), `PlanScreen.kt`, `MonthScreen.kt` | Fixkost anlegen, ändern, löschen über die Seite; Wischen verwirft nichts | mittel |
| **7 Feinschliff** | Favoriten-Zeile, Meldung über «Speichern», Jahr F1/F2, Suche mit Monatstrennern, Tippflächen, Diagramm-Beschreibung, Kategorien in Einstellungen, Monat-Symbol, Hinweistexte kürzen | diverse | Checkliste unten | gering |

**Prüfung nach jedem Schritt**
- [ ] Hell und Dunkel angesehen (Screenshots von Yannic oder Web-Vorschau)
- [ ] Beträge bündig, kein Umbruch in Betragszeilen, Layout-Bericht bei 384 dp leer
- [ ] «+», «Speichern», Fenster-Knöpfe im unteren Drittel
- [ ] `./gradlew test assembleRelease` grün, `AppFlowTest` um neue Wege ergänzt
- [ ] Keine Datenbank- oder Sicherungsänderung (`BackupRoundTripTest` grün)
- [ ] `CLAUDE.md` nachgeführt (Entscheide 1–3, neue Bausteine)
