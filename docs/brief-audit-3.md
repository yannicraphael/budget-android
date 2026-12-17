# Brief: Umsetzung drittes Audit (Dezember 2026)

Grundlage: `docs/audit-2026-12-3.md` (PR 73) mit Yannics Entscheiden vom 17.12.2026 (alle drei Mal Variante a), `docs/ui-standards.md`, `CLAUDE.md`. Vorlage `docs/vorlagen/implementation-brief.md`.
**Keine Datenbankänderung.** Neue Einstellungen kommen in die bestehende Tabelle `settings` bzw. SharedPreferences `ui`.
Kennzeichen: `[ASSUMPTION]` = Annahme, `[VERIFY IN CODE]` = vor dem Bau im Code nachsehen, `[VERIFY ON DEVICE]` = nur auf dem Handy prüfbar.

Entscheide:
1. Erfassen: Betrag gross ohne Rahmen, Kategorien mit Symbol; dieselbe Buchungszeile mit Symbol überall (hebt «Symbole nur auf der Buchungsseite» auf).
2. Mitteilungen an Lohntag, Bitcoin-Kauftag, Fixkosten-Zahltag, Monatsrückblick; ohne Beträge; einzeln abschaltbar; keine tägliche.
3. App-Verknüpfungen (lange Drücken aufs Symbol) und Rechnen im Betragsfeld.

---

## 1. Leitplanken

**Pakete**
- `ui/theme/Tokens.kt`: neu `Motion` (Dauern, Kurven).
- `ui/components/`: neu `Feedback.kt` (Vibration), `BookingRow.kt` (eine Zeile für alle Buchungslisten), `AmountField.kt` (grosser Betrag mit Rechnen), `CategoryPicker.kt` (Knöpfe mit Symbol).
- `util/AmountExpr.kt` (neu, reine Funktion mit Test): Rechenausdruck → Rappen.
- `notify/` (neu): `Reminders.kt` (was ist heute fällig, reine Funktion), `ReminderWorker.kt` (WorkManager), `Notifier.kt` (Kanal, Mitteilung bauen).
- `res/xml/shortcuts.xml` (neu), Manifest-Einträge.

**Zustand**
- Bleibt: ein `BudgetViewModel`, `StateFlow`s, Bildschirme bekommen Zustand und Rückrufe.
- Neue Rechnungen nur als reine Funktionen in `util/` bzw. `notify/Reminders.kt` mit Unit-Test.
- Der Worker nutzt **dieselbe** Fälligkeitsrechnung wie die Übersicht (`DueList.compute`), damit Mitteilung und «Fällig» nie widersprechen.

**Zahlen, Farben, Bedienung**
- Beträge über `money()`/`amountText()`, `tnum`, `maxLines = 1`, `softWrap = false`. Minuszeichen «-».
- Tippflächen ≥ 48 dp. Häufige Aktionen unten (Speichern fest unten, «+» unten rechts).
- Vibration nur über `rememberFeedback()` (ein Ort, damit Arten einheitlich bleiben).
- Animationen kurz und ruhig (≤ 400 ms), keine Federn, kein Überschwingen (Yannic: «nicht verspielt»).
- Mitteilungen enthalten **nie Beträge oder Namen von Fixkosten** (Sperrbildschirm), nur Art und Anzahl.

---

## 2. Design-System-Tokens (Ergänzungen)

Farben, Schrift, Abstände und Radien bleiben wie in `Tokens.kt`/`Type.kt`. Neu:

```kotlin
// ui/theme/Tokens.kt
object Motion {
    const val quick = 150      // Ziffernwechsel, Chip-Auswahl
    const val medium = 250     // Ein-/Ausblenden
    const val slow = 400       // Balken wachsen
    val ease = FastOutSlowInEasing
}
```

```kotlin
// ui/theme/Type.kt: Rolle für den Betrag beim Erfassen (gleich wie Hauptzahl)
// Kein neuer Typography-Slot; AmountField nutzt displayMedium (38 sp Medium, tnum).
```

**Komponenten-Richtlinien (neu/geändert)**

| Baustein | Regel |
|---|---|
| `BookingRow` | Symbolfeld 40 dp (`CategoryIconBox`), Titel = Notiz oder Kategorie (15 sp Medium), Untertitel = Kategorie (falls Notiz) · BTC-Menge · Zusatz (z. B. relatives Datum), Betrag rechts 15 sp. Eine Zeile für alle Listen |
| `AmountField` | rahmenlos, zentriert, «CHF» 15 sp grau vor der Zahl, Zahl `displayMedium`; bei Rechenausdruck darunter «= 37.30» 15 sp grau; Fehler 13 sp `error` darunter; Unterstrich 1 dp `outline`, bei Fokus 2 dp `primary` |
| `CategoryPicker` | `FilterChip` mit `leadingIcon` (Kategorie-Symbol 18 dp), Höhe 40 dp + Tippfläche 48 dp; zuletzt benutzte 4 zuerst, Rest hinter «Alle» (wie heute) |
| Fällig-Zeile | Titel, Datum, Betrag rechts, darunter rechts **ein** gefüllter kleiner Knopf (`FilledTonalButton`, 36 dp hoch, Tippfläche 48 dp) «Buchen»/«Erfassen»/«Zurücklegen»; Zeile antippen = Ändern; Menü ⋮ = Überspringen |
| Swipe in Buchungen | `SwipeToDismissBox`; links (EndToStart) = Löschen, Grund `errorContainer`, Symbol Papierkorb; rechts (StartToEnd) = Heute nochmals, Grund `secondaryContainer`, Symbol Kopieren; Schwelle 40 % |

---

## 3. Screen-Spezifikationen

### 3.1 Neue Buchung (`EditBookingScreen`)

```
┌──────────────────────────────┐
│ ✕        Neue Buchung        │  ✕ = Abbrechen (IconButton, Beschreibung «Abbrechen»)
│ [ Ausgabe | Einnahme | ₿ ]   │
│ Kaffee 4.50 · Migros 62 · …  │  Favoriten-LazyRow (wie heute)
│                              │
│        CHF  24.80+12.50|     │  AmountField, Fokus beim Öffnen
│           = 37.30            │  nur wenn Ausdruck
│ ──────────────────────────── │
│ Kategorie                    │
│ [🛒 Lebensmittel] [🍴 Rest.] │  CategoryPicker
│ [🏠 Wohnen] [🚌 Verkehr] Alle│
│ [Heute] [Gestern] [Datum]    │
│ Notiz                        │
│ … Als Favorit merken …       │
│ ┌──────── Speichern ───────┐ │  fest unten, über der Tastatur
└──────────────────────────────┘
```

- **Tap-Budget:** unverändert 3 (Plus, Kategorie, Speichern) bei getipptem Betrag.
- **Rechnen:** erlaubt `+ - × ÷` sowie `*` `/` `x`, Komma und Punkt als Dezimaltrenner, Apostroph wird ignoriert. Keine Klammern, Punkt vor Strich. Ergebnis auf Rappen gerundet (kaufmännisch). Gespeichert wird nur das Ergebnis. Ergebnis ≤ 0 oder ungültig → Fehler «Bitte einen Betrag grösser als 0 eingeben». Tastatur: `KeyboardType.Decimal` hat auf manchen Tastaturen kein «+»; darum rechts im Feld zwei kleine Knöpfe «+» und «−» (je 48 dp, nur sichtbar bei Fokus). `[VERIFY ON DEVICE]` Samsung-Tastatur.
- **Bitcoin:** Rechnen nur im CHF-Feld, nicht bei der BTC-Menge.
- **Bearbeiten:** gleicher Aufbau, Titel «Buchung bearbeiten», Betrag ohne Fokus.
- **Zustände:** neu (Fokus Betrag), aus «Fällig» (vorbelegt, Fokus Betrag), Bearbeiten (geladen, kein Fokus), Fehler (Betrag/Kategorie, Vibration `Reject`), Speichern läuft (Knopf gesperrt).
- **Edge Cases:** sehr grosser Betrag → `FitText`-Verhalten (Schrift verkleinert sich bis 26 sp); «Beträge verbergen» gilt hier **nicht** (Eingabe); Dunkelmodus: Unterstrich `outline`; 130 % Schrift: «CHF» und Zahl in einer Zeile, sonst `FitText`.

### 3.2 Eine Buchungszeile überall

- `ui/components/BookingRow.kt` = heutiges `BookingsScreen.BookingRow`, öffentlich, Parameter siehe Abschnitt 4.
- Ersetzt `EntryRow` in: `OverviewScreen` («Letzte Bewegungen», Zusatz = relatives Datum), `MonthBookings.kt`, `FilteredBookingsScreen`. `EntryRow` danach löschen `[VERIFY IN CODE]` (keine weiteren Nutzer).
- Leerzustand und Vorerfasst-Kennzeichen wie heute («Vorerfasst» als Zusatz).

### 3.3 Buchungen: Wischen

- Nur in `BookingsScreen` (auch bei Suche) und `FilteredBookingsScreen`, nicht auf der Übersicht.
- Links = `vm.deleteBooking`/`deleteBtc` mit bestehendem Rückgängig. Rechts = `vm.duplicateBooking(id)` mit Rückgängig; bei Bitcoin nur Links.
- Vibration `Confirm` beim Auslösen. Zeile springt nach Rechts-Wischen zurück.
- Beschreibung für Screenreader: `customActions` «Löschen», «Heute nochmals».

### 3.4 Übersicht

- «Fällig»-Zeile nach Tabelle oben. `GoalDueRow` analog («Zurücklegen» als Knopf).
- `HintCard` (Sicherung): ein Satz + Knopf «Jetzt sichern». Texte: «Noch nie gesichert.» / «Letzte Sicherung vor über 30 Tagen.» / «Lege eine Kopie ausserhalb des Handys ab.»
- `HeaderWarning`: Symbol `AppIcons.Warning` (Kreis mit «!», 16 dp) statt Textzeichen «!» `[VERIFY IN CODE]` ob Symbol existiert, sonst neu in `Icons.kt`.
- «etwa CHF 1'870 pro Tag»: `perDay` auf ganze Franken abrunden (Anzeige, Rechnung unverändert).
- Hauptzahl: Ziffernwechsel weich (`AnimatedContent` pro Zeichen, nach oben bei grösser, nach unten bei kleiner, `Motion.quick`). Gilt für `FitText` im Kopf aller vier Bereiche (`HeaderAmount`).

### 3.5 Monat und Vermögen

- Budget-Balken wachsen beim ersten Anzeigen von 0 (`animateFloatAsState`, `Motion.slow`); beim Monatswechsel gleiten sie vom alten zum neuen Wert.
- Vermögen: `PullToRefreshBox` um den Inhalt, löst `onRefreshPrice` aus; Pfeil in der Bitcoin-Karte bleibt.

### 3.6 Einstellungen → Erinnerungen

```
Erinnerungen
  Mitteilungen                     [ Schalter ]   ← Hauptschalter, fragt Berechtigung
  Lohn eingegangen?                [ Schalter ]
  Bitcoin-Kauf          Fr         [ Schalter ]   ← Tag wie heute wählbar
  Fixkosten am Zahltag             [ Schalter ]
  Monatsrückblick                  [ Schalter ]
  Uhrzeit                          18:00 ›
```

- Standard: alles aus, bis Yannic den Hauptschalter einschaltet; dann die vier an. `[ASSUMPTION]` Uhrzeit 18:00.
- Berechtigung abgelehnt → Hauptschalter zurück auf aus, Text darunter «In den Android-Einstellungen erlauben», Knopf öffnet `Settings.ACTION_APP_NOTIFICATION_SETTINGS`.
- Die bestehende Bitcoin-Wochentag-Wahl bleibt die Quelle für den Bitcoin-Tag (keine zweite Einstellung).

### 3.7 Mitteilungen

| Art | Bedingung (aus `DueList.compute` für heute) | Titel | Text |
|---|---|---|---|
| Lohn | Lohn-Posten mit Datum = heute offen | «Lohn eingegangen?» | «Jetzt erfassen, damit ‹Frei bis zum Lohn› stimmt.» |
| Bitcoin | Bitcoin-Posten mit Datum = heute offen | «Bitcoin-Kauf» | «Heute ist dein Kauftag.» |
| Fixkosten | ≥ 1 Fixkost mit Zahltag = heute offen | «1 Zahlung fällig» / «N Zahlungen fällig» | «Zum Buchen antippen.» |
| Rückblick | `MonthReview` wird heute erstmals sichtbar | «Rückblick <Monat>» | «Wie lief der Monat?» |

- Höchstens **eine** Mitteilung pro Tag; mehrere Arten werden zusammengefasst («Lohn und 2 Zahlungen fällig»).
- Antippen öffnet die Übersicht (mit App-Sperre zuerst Fingerabdruck, wie beim normalen Start).
- `VISIBILITY_PRIVATE` mit öffentlicher Version «SpendSense: Erinnerung».
- Bereits Erledigtes (von Hand erfasst, F9) erzeugt keine Mitteilung, weil `DueList.compute` es abhakt.
- Verpasst (Handy aus): kein Nachholen am Folgetag; «Fällig» in der App zeigt es ohnehin.

### 3.8 App-Verknüpfungen

| Id | Beschriftung kurz / lang | Ziel |
|---|---|---|
| `add` | «Ausgabe» / «Ausgabe erfassen» | `edit` |
| `btc` | «Bitcoin» / «Bitcoin-Kauf erfassen» | `edit?newBtc=true` |
| `search` | «Suchen» / «Buchungen suchen» | Buchungen mit offener Suche |

- Statisch in `res/xml/shortcuts.xml`, Intent an `MainActivity` mit Extra `route`. `MainActivity` gibt die Route an `BudgetApp` weiter (`onNewIntent` + Start). Navigation erst nach Entsperren und nach `state.loaded`; während Ersteinrichtung ignorieren.
- Symbole: einfarbige Vektoren (Plus, Bitcoin-Logo, Lupe) in Nachtblau auf Weiss `[VERIFY ON DEVICE]` Darstellung One UI.

### 3.9 Zurück-Geste und Vibration

- Manifest `android:enableOnBackInvokedCallback="true"` an `<application>`. Prüfen: Fixkost-Seite «Änderungen verwerfen?», Sperrbildschirm (Zurück darf nicht hinter die Sperre führen), Ersteinrichtung, Fenster von unten.
- Vibration (`rememberFeedback()`):

| Moment | Art |
|---|---|
| Speichern (Buchung, Fixkost, Plan-Werte) | `Confirm` |
| Fehler beim Speichern | `Reject` |
| «Buchen»/«Erfassen»/«Zurücklegen» unter Fällig, Wischen ausgelöst | `Confirm` |
| Rückgängig | `Confirm` |
| Favorit merken/entfernen (lange Drücken) | `LongPress` |
| Ausgabe/Einnahme/Bitcoin, Kauf/Verkauf, Monat wechseln | `SegmentTick` |
| Beträge verbergen, Schalter in Einstellungen | `ToggleOn`/`ToggleOff` |

### 3.10 Kleinkram

- Navigationsbeschriftung `maxLines = 1`, `softWrap = false` (Layout-Bericht 130 %).
- Projektion: «+120'420.40 seit heute» als zwei Zeilen gewollt (Betrag, darunter «seit heute»), damit der Bericht es nicht als Umbruch zählt.

---

## 4. Wiederverwendbare Composables und State-Verträge

```kotlin
// ui/components/Feedback.kt
class Feedback(private val haptic: HapticFeedback) {
    fun confirm() = haptic.performHapticFeedback(HapticFeedbackType.Confirm)
    fun reject() = haptic.performHapticFeedback(HapticFeedbackType.Reject)
    fun longPress() = haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    fun tick() = haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
    fun toggle(on: Boolean) = haptic.performHapticFeedback(if (on) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
}
@Composable fun rememberFeedback(): Feedback
```
Rückmeldungen aus dem ViewModel (z. B. nach erfolgreichem Speichern) laufen über das bestehende `Snack`; für Vibration ohne Meldung bekommt `UiEvent` einen Typ `Haptic(kind)` `[VERIFY IN CODE]` ob ein Ereigniskanal existiert, sonst im Bildschirm beim Rückruf auslösen.

```kotlin
// ui/components/BookingRow.kt
@Composable
fun BookingRow(
    e: Entry,
    categories: List<Category>,   // state.allCategories
    extra: String? = null,        // z. B. «Heute», «Vorerfasst»
    onClick: () -> Unit,
)

// ui/components/AmountField.kt
@Composable
fun AmountField(
    text: String,
    onTextChange: (String) -> Unit,
    error: String?,
    focusRequester: FocusRequester,
    allowMath: Boolean = true,
    onDone: () -> Unit = {},
)

// ui/components/CategoryPicker.kt
@Composable
fun CategoryPicker(
    categories: List<Category>,   // schon sortiert: zuletzt benutzte zuerst
    selected: Long?,
    onSelect: (Long) -> Unit,
    error: Boolean,
    collapsedCount: Int = 4,
)

// util/AmountExpr.kt
object AmountExpr {
    /** «24.80+12,50» → 3730; null bei ungültig. Einzelzahl = Money.parse. */
    fun eval(input: String): Long?
    /** true, wenn mehr als eine Zahl (Anzeige «= …») */
    fun isExpression(input: String): Boolean
}

// notify/Reminders.kt
enum class ReminderKind { SALARY, BTC, FIXED, REVIEW }
data class ReminderPrefs(val enabled: Boolean, val kinds: Set<ReminderKind>, val hour: Int, val minute: Int)
data class Reminder(val kinds: Map<ReminderKind, Int>)   // Art → Anzahl, leer = nichts
object Reminders {
    fun forToday(open: List<DueItem>, reviewDueToday: Boolean, prefs: ReminderPrefs, today: LocalDate): Reminder
    fun title(r: Reminder): String
    fun text(r: Reminder): String
}

// notify/ReminderWorker.kt
class ReminderWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params)
object ReminderScheduler {
    fun schedule(context: Context, prefs: ReminderPrefs)   // täglich, erste Ausführung zur Uhrzeit; ersetzt bestehende Arbeit (UNIQUE «reminders», REPLACE)
    fun cancel(context: Context)
}
```

- Worker liest die Datenbank über `BudgetApplication.database`, baut `entries`, `categories`, `settings`, `fixedCosts`, `goals` wie das ViewModel und ruft `DueList.compute(...)` auf. `[VERIFY IN CODE]` Wie `UiState.entries` im ViewModel entsteht; falls nur dort, die Umwandlung in eine reine Funktion (`util/Entries.kt`) auslagern, damit beide sie nutzen.
- Abhängigkeit `androidx.work:work-runtime-ktx` (aktuelle stabile Version über die Android-Webseiten prüfen, Google Maven ist aus der Sandbox nicht erreichbar). Kein `RECEIVE_BOOT_COMPLETED` nötig (WorkManager plant nach Neustart selbst neu).
- Speicherung: SharedPreferences `ui` (`remindersOn`, `remindKinds`, `remindTime`). Nicht in die Datensicherung (gerätebezogen, Berechtigung muss neu erteilt werden).

---

## 5. Umsetzungspaket (jeder Schritt = ein Pull Request)

| Schritt | Ziel | Dateien | Akzeptanz | Risiko |
|---|---|---|---|---|
| **1 Tokens und Bausteine** | `Motion`, `Feedback`, `AmountExpr` (mit Test), `BookingRow` nach `ui/components` verschieben; **keine sichtbare Änderung** | `Tokens.kt`, `components/Feedback.kt`, `components/BookingRow.kt`, `util/AmountExpr.kt`, Test `AmountExprTest` | Bau grün, `AmountExprTest` deckt `+ - × ÷`, Komma, Apostroph, Punkt vor Strich, Rundung, ungültig, ≤ 0 | keins |
| **2 Gefühl** | Vibration (Tabelle 3.9), Zurück-Vorschau, Ziffernwechsel, Balken wachsen, Ziehen zum Aktualisieren, Nav-Beschriftung, Betrag pro Tag in Franken, Warnsymbol | `AndroidManifest.xml`, `BudgetApp.kt`, `OverviewScreen.kt`, `SavingsScreen.kt`, `Common.kt`, `EditBookingScreen.kt`, `SettingsScreen.kt` | Layout-Bericht 130 %: kein Eintrag «Buchungen»; Ablauf-Test grün; Abnahme-Liste ergänzt (Vibration, Zurück-Geste) | Zurück-Geste mit Sperre `[VERIFY ON DEVICE]` |
| **3 Eine Buchungszeile** | `BookingRow` überall, `EntryRow` entfernt | `OverviewScreen.kt`, `MonthBookings.kt`, `BookingsScreen.kt`, `BookingRow.kt` | Ablauf-Test findet Buchungen auf Übersicht weiter über Notiz/Kategorie `[VERIFY IN CODE]` Testsuche nach Text anpassen | Testtexte |
| **4 Erfassen neu** | `AmountField` mit Rechnen, `CategoryPicker` mit Symbolen, ✕ statt «Abbrechen» | `EditBookingScreen.kt`, `components/AmountField.kt`, `components/CategoryPicker.kt` | 3 Taps bleiben; «24.80+12.50» speichert 37.30; Ablauf-Schritt «Ausgabe» angepasst + neuer Schritt «Rechnen»; Layout-Bericht 384 dp leer | Fokus/Tastatur `[VERIFY ON DEVICE]` |
| **5 Alltag** | Wischen in Buchungen, «Fällig» mit einem Knopf + Menü, Hinweiskarte kurz | `BookingsScreen.kt`, `MonthBookings.kt`, `OverviewScreen.kt` | Wischen löscht mit Rückgängig, dupliziert mit Rückgängig; Ablauf-Test «Fällig buchen/überspringen» angepasst | Wisch- vs. Scroll-Konflikt `[VERIFY ON DEVICE]` |
| **6 App-Verknüpfungen** | drei Verknüpfungen | `res/xml/shortcuts.xml`, `AndroidManifest.xml`, `MainActivity.kt`, `BudgetApp.kt` | Robolectric: Start mit Extra `route=edit` öffnet «Neue Buchung» nach dem Laden; mit Sperre erst nach Entsperren | Start mit Sperre |
| **7 Mitteilungen** | Einstellungen, Worker, Mitteilung | `notify/*`, `SettingsScreen.kt`, `BudgetViewModel.kt`, `AndroidManifest.xml` (`POST_NOTIFICATIONS`), `gradle/libs.versions.toml`, `app/build.gradle.kts` | `RemindersTest` (Lohn heute, schon erfasst = nichts, mehrere Arten zusammengefasst, keine Beträge im Text); Worker-Test mit `WorkManagerTestInitHelper` `[ASSUMPTION]` | neue Abhängigkeit; Akku-Optimierung von One UI kann verzögern `[VERIFY ON DEVICE]` |
| **8 Abschluss** | Web-Vorschau (Erfassen, Zeile, Fällig; Mitteilungen/Gesten nur als Hinweis), `CLAUDE.md` nachführen (Symbole überall, Mitteilungen, Verknüpfungen, Rechnen), Backlog und Abnahme-Liste nachführen | `preview/index.html`, `CLAUDE.md` | Artefakt neu veröffentlicht | keins |

Reihenfolge fest: 1 → 2 → 3 → 4 (4 braucht 1 und 3), 5, 6, 7 unabhängig voneinander nach 3. Nach jedem Schritt: Bau grün, PR, Yannics OK, Squash. Kein Push, solange ein Release-Bau auf `main` wartet.

**Checkliste pro Schritt**
- [ ] Hell und Dunkel: Kontraste unverändert (Symbolfelder, Wischgrund, Unterstrich)
- [ ] Beträge bündig (`tnum`), «Beträge verbergen» gilt in allen Listen (nicht im Eingabefeld)
- [ ] Tippflächen ≥ 48 dp, «Speichern» und «+» unten erreichbar
- [ ] Layout-Bericht: 384 dp leer, 130 % nicht schlechter als vorher
- [ ] Ablauf-Test und `SheetDialogsTest` grün, neue Funktion als Ablauf-Schritt
- [ ] Handy-Abnahme-Liste um Vibration, Zurück-Geste, Wischen, Verknüpfungen, Mitteilungen ergänzt

**Abweichungen von `docs/ui-standards.md`:** keine. Die Mitteilung nennt bewusst keine Beträge (strenger als nötig, wegen Sperrbildschirm).
