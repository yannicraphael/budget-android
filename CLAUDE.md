# SpendSense – Anweisungen für Claude

Diese Datei gilt in jeder Sitzung. Sie enthält nur, was heute gilt, und Yannics ursprüngliche Anweisungen (unverändert, ganz unten).

- **Warum etwas so ist**, samt Verlauf und allem Abgelehnten: `docs/entscheidungen.md`. Vor einer Änderung an einem Bereich dort nach dem Bereich suchen, vor einem Vorschlag unter «Nicht umsetzen» nachsehen.
- **Was als Nächstes kommt:** `docs/backlog.md`.
- **Nachführen:** Ein neuer Entscheid kommt mit Datum nach `docs/entscheidungen.md`. Hier steht er nur, wenn er eine Regel für künftige Arbeiten ist, in ein bis zwei Sätzen, und ersetzt die überholte Regel.

## Zusammenarbeit

- Deutsch, Schweizer Schreibweise (kein „ß“), Alltagssprache. Yannic programmiert nicht.
- Zu jedem Vorschlag mit sichtbarer Änderung ein Bild liefern (erfundene Beträge). Bei Designfragen 2 bis 3 Varianten mit Empfehlung.
- Prüfungen aus Sicht des Alltags (Einkauf, Lohntag, Freitagskauf, Jahresende). Uneinheitliches Design (Farben, Knöpfe, Ränder, Abstände) selbst finden: echte Bilder aller Seiten nebeneinander vergleichen.
- App übersichtlich halten: Neues dort einbauen, wo man es sucht. Hinweistexte nur, wenn es ohne nicht geht.
- Nach jedem Umbau `docs/backlog.md` und das Claude Doc „SpendSense Backlog“ (https://claude.ai/artifact/HJJLpPGQqqqSwZqBNiRsC4) nachführen.
- Persönliche Zahlen (Lohn, Fixkosten) nie im Repository.

## Design

- Nachtblau (#14213D), Gold (#D4AF37) **nur für «+», Gespartes und Bitcoin**; Gold als Schrift auf hellem Grund ist `GoldInk`. Hell, Dunkel oder System wählbar. Farben, Abstände und Ecken aus `ui/theme/Tokens.kt`. Schrift Inter. App-Symbol bleibt das goldene «S».
- 4 Bereiche: Übersicht, Buchungen, Lohnmonat (früher «Monat»), Vermögen, alle mit nachtblauem Kopf und hellem Blatt (`TabHeader`, `ScrollTabPage`). «+» auf allen vier.
- **Unterseiten nur mit `SubPage` oder `SubListPage`**, im `NavHost` mit `page(…)`, nie mit `composable(…)` (sonst leuchtet der Wechsel auf). Vorzeitiges `return` gehört vor `SubPage`.
- **Masken nur mit `FormPage`, `FormField`, `FormSegments`** (`ui/components/Form.kt`), nie mit `OutlinedTextField`. Kurze Eingaben als `InputSheet` (Inhalt scrollt schon, darin kein eigenes `verticalScroll`/`LazyColumn`, sonst Absturz). Alle Eingaben als `edits` übergeben: mit Änderungen fragt das Fenster nach, bevor es zugeht.
- **Rückfragen und Kalender nur mit `AskSheet`, `DateSheet`, `DateRangeSheet`**, nie mit `AlertDialog` oder `DatePickerDialog`. Auswahl als Zeile `FormRow`, Aktionen am Ende einer Maske `FormAction`, Konten `AccountRow`, Auswahl-Chips `AppChip`.
- **Grosse Schrift ist kein Thema** (Yannic, 31.12.2026, endgültig): Die Schrift wird nie grösser gestellt. Keine Funde, Umbauten oder Prüffragen dazu, auch nicht in Audits.
- Daten über `Dates.dayMonth`: das Jahr steht nur, wenn es nicht das laufende ist.
- Titel mit Aktion daneben `SectionHeader`, Warnkarten `WarnCard`, Zweitknöpfe `SecondaryButton`, Pfeile `AppIcons.Chevron` (nie «›» im Text), Auf- und Zuklappen `FoldChevron`, Buchungen `BookingRow`/`SwipeBookingRow`. Karten innen 16 dp.
- Knöpfe stehen bündig auf einer Linie mit dem Betrag, nichts wirkt versetzt.
- **Was als antippbar wahrgenommen werden könnte, ist antippbar und zeigt die passenden Inhalte.** Reine Summen, Daten und Erklärungen bleiben Text.
- Antippbare Zeilen untereinander sind 48 dp hoch; wo etwas weiterführt, steht ein kleiner Pfeil, auch bei Aktionen neben einem Titel. Gespartes ist Gold, Warnungen und ein Minus im Kopf in der hellen Minusfarbe.
- Texte knapp und sachlich: keine «Tippe …»-Anleitungen, Überschriften als Begriffe, Erklärungen hinter «So wird gerechnet». Infos auf eigenen Zeilen statt mit «·» aneinandergereiht (Ausnahme: zweite Zeile einer Buchung). Keine Umbrüche bei kurzen Beschriftungen (Breite von Yannics Galaxy S25 Ultra: 384 dp).
- Schätzungen in ganzen Franken (`moneyWhole`), Gebuchtes, Kontostände und Budgets mit Rappen. «Beträge verbergen» gilt für jeden fertigen Text, auch in Fenstern und Meldungen (`ui.money()`, `shownAmount`, nie `Money.format` in der Anzeige); Kurse, Prozente, Balken und eigene Eingaben in Feldern bleiben sichtbar.
- Bei geteilten Kosten steht der eigene Anteil gross, der bezahlte Betrag klein darunter (`OwnAmount`). Rückerstattungen, alle Überträge (Sparkonto, Bitpanda) und Bitcoin-Käufe und -Verkäufe über Bitpanda sind grau, letztere ohne Vorzeichen: grün ist nur eine Einnahme.
- Bewegung ruhig (`Motion`), Vibration über `rememberFeedback()`. Listen mit Zustand pro Zeile immer mit `key` bauen.
- Kategorie-Symbole in `ui/CategoryIcons.kt`, nur pro Kategorie. Schlüssel nie umbenennen.

## Sprachen

- Deutsch, Englisch (UK), Spanisch (**zwingend mexikanisch**, «tú»). **Jeder neue Text als `tr("…")` und gleich in allen Sprachen in `util/Texts.kt`**: ganze Sätze mit Platzhaltern, in Enums `trKey`. Nicht mehr benutzte Zeilen entfernen, `LangTest` prüft beides.
- Heisst dasselbe deutsche Wort in einer Sprache verschieden, bekommt der Schlüssel einen Zusatz vor «|» (`tr("Kategorien|Alle")`); angezeigt wird nur der Teil danach.
- Eigene Texte (Bezeichnungen, Kategorien, Ziele) nie übersetzen. Standardnamen bleiben deutsch gespeichert und werden nur bei der Anzeige übersetzt (`own`, `Category.label`), ebenso Notizen, die die App selbst schreibt (`BookingName.shown`).
- Beträge im Schweizer Format, Daten über `Lang.date`.

## Rechenregeln

- **Monat = Lohnmonat** (`util/PayPeriod.kt`, vom gebuchten Lohn bis zum Tag vor dem nächsten). Ausnahmen mit Kalendermonat oder -jahr: Buchungen (Kontoauszug), Jahresbudgets, Jahresrückblick, Auswertung «Jahr», Projektion. Verglichen wird nur mit ganzen Lohnmonaten (`UiState.firstWholeMonth`).
- **Ausgabensummen immer mit `savingsExpense`/`spentByCategory()`, nie mit `amount`.** Listen unter Buchungen rechnen mit `ownSigned`/`listExpense`, der Kontostand mit `signed`. Rechnungen nutzen `UiState.entries` (ohne Überträge), Listen und Kontostand `ledger`.
- **Beträge von Fixkosten immer über `f.at(monat).amount`**, Lohn über `salaryIn(monat)`, Bitcoin-Sparplan über `btcIn(monat)`, 13. Monatslohn über `salary13In(monat)`, Budgets über `category.budgetAt(monat)` (Planung: `YearPlan.Plan.inMonth`): neue Beträge gelten erst ab ihrem Monat.
- Jede Buchung gehört höchstens zu einer Fixkost (`FixedMonth`): fest über `bookings.fixedId`/`fixedMonth` (0 = keine, null = die App erkennt sie). Zugeordnet wird immer über die Nummer, nie über den Namen. Eine Fixkost erscheint erst ab ihrer nächsten Zahlung. Daueraufträge am Wochenende zählen am Freitag davor (`payDate()`), Feiertage nicht.
- Löhne immer über `salaryDates()` erkennen (die Lohn-Kategorie kann wechseln), ihren Monat über `Recurring.salaryMonth`, nie über den Kalendermonat.
- Vorerfasstes zählt erst an seinem Datum im Kontostand.
- «Frei bis zum Lohn»: nur Lohnkonto, minus offene Fixkosten, Vorerfasstes und reserviertes Geld (dazu gehört die fällige Einzahlung an Bitpanda). Kennt **weder Budgets noch 13. Monatslohn noch Bonus**, auch kein Hinweis darauf.
- Budgets gelten für alles **über** den Fixkosten der Kategorie und sind ein Maximum. Prognosen rechnen mit «Rechne mit» (`budgetExpected`), Balken und «Noch zu verteilen» mit dem ganzen Budget. Kein Budget für Fixkosten.
- «Gespart, erwartet» (`YearPlan.budgetsAhead`): Von Monatsbudgets zählt nur der Teil für die restlichen Tage, höchstens was noch übrig ist. Jahresbudgets zählen im laufenden Monat erst mit einer Buchung.
- **Keine Durchschnitte, keine Hochrechnung, keine Teuerung und keine Kursprognose in der Planung.** Vergangenes kommt immer aus den Buchungen.
- Bitcoin-Kauf ist kein Ausgeben, sondern Umschichten. Gewinn ohne Gebühren.
- **Bitpanda ist ein eigenes Konto** (`util/BitpandaAccount.kt`) mit Ein- und Auszahlungen wie das Sparkonto. Käufe zahlt sein Guthaben, den Rest das Lohnkonto (`Entry.byBitpanda`), Verkaufserlös kommt dorthin. Zum Sparziel zählt, was das Lohnkonto Richtung Bitpanda verlässt, eine Auszahlung verringert es. `signed` ist nur das Lohnkonto, `moneySigned` alles Geld ohne Bitcoin. Verkäuflich ist, was am gewählten Tag da war (`Btc.free`).
- Wird die Buchung des letzten erledigten Termins gelöscht, ist er wieder fällig (`DueList.reopenSettings`/`reopenFixed`).
- Nichts wird automatisch gebucht. Fälliges bucht Yannic auf der Übersicht, Löschen und Buchen immer mit «Rückgängig» statt Rückfrage.

## Erfassen

- Ausgaben und Fixkosten haben zwei Felder, «Zahlung an» (meist das Geschäft, z. B. Migros) und «Wofür»; **eines der beiden genügt**. Einnahmen haben «Zahlung von» und «Wofür», ebenso eines genügt; Überträge und Bitcoin «Bezeichnung (freiwillig)». Gespeichert ist ein Text «Zahlung an - Wofür» in `note` und bei Fixkosten in `name`, ohne «Zahlung an» beginnt er mit «- ». Anzeigen und vergleichen darum nur über `util/BookingName.kt`.
- `bookings.amount` ist immer CHF, Fremdwährung (EUR, MXN, USD) steht dazu in `currency`/`foreignAmount`. Bewusst unauffällig.
- Aufteilen auf zwei Kategorien ergibt zwei Buchungen, nie eine zweite Kategorie an derselben. Aufteilen und Kosten teilen gehen zusammen, beide Buchungen bekommen den Anteil.

## Daten und Privatsphäre

- Daten nur auf dem Handy: kein Login, keine Cloud-Sicherung (Android-Backup aus), nie persönliche Daten senden.
- Internet nur für Kurse, nur beim Öffnen oder auf Wunsch, nie im Hintergrund: Bitcoin über Bitpanda (Ersatz CoinGecko, Kraken; `data/PriceService.kt`), Fremdwährungen über die Europäische Zentralbank (`data/FxService.kt`). Einzige Ausnahme: Yannics Bitpanda-Schlüssel geht nur an Bitpanda, liegt verschlüsselt, nie in Sicherung oder Protokollen.
- Mitteilungen ohne Beträge und Namen (`notify/`).
- **Datensicherung** (`data/Backup.kt`): Neue Tabellen und Spalten immer aufnehmen und beim Einlesen optional lesen, ältere Sicherungen müssen lesbar bleiben. `Backup.FORMAT` steigt mit jeder Änderung, die eine ältere App falsch lesen würde. Automatische Sicherung zuerst schreiben, dann aufräumen.
- Einstellungen des Geräts (Sprache, Darstellung, Mitteilungen, Startwährung) liegen in den prefs `ui` und gehören nicht in die Sicherung.

## Technische Regeln

- Kotlin, Jetpack Compose (Material 3), Room. Kein lokales Android SDK verfügbar: **jeder Build läuft über GitHub Actions** (`.github/workflows/build.yml`).
- **Bausteine (F18, Dez. 2026):** AGP 9.5 mit eingebautem Kotlin (kein Plugin `kotlin-android`, kein `kotlinOptions`), Gradle 9.6, Kotlin 2.5, KSP 2.3, Compose-BOM 2026.12.00, Room 2.8.5. `compileSdk` 37.1 (DSL `compileSdk { version = release(37) { minorApiLevel = 1 } }`, von Compose verlangt), `targetSdk` bleibt 35 (kein geändertes Verhalten). AGP 9 führt Unit-Tests nur noch für debug aus: CI startet `test assembleRelease`. Robolectric 4.18.1 mit dem vorab geladenen SDK-35-Paket (siehe Ablauf-Tests). Google Maven ist aus der Sandbox nicht erreichbar, Versionen über die Android-Webseiten prüfen.
- Jeder Push auf `main` baut eine signierte APK und veröffentlicht sie als GitHub Release `v1.0.<laufnummer>`. Pushes auf andere Branches bauen nur testweise.
- **Ablauf seit Dez. 2026 (Yannics Wahl): jede Iteration als Pull Request.** Branch → Testbau grün → PR öffnen (Beschreibung auf Deutsch, Alltagssprache) → Yannic gibt OK → zusammenführen (Squash) → Release entsteht. Nie direkt auf `main` pushen, auch keine Doku.
- `versionCode` = Laufnummer des Workflows. **Workflow-Datei nie umbenennen**, sonst beginnt die Zählung neu.
- `applicationId` = `ch.privat.budget` – **nie ändern** (sonst kein Update über bestehende App möglich).
- Signatur: fester Keystore, nur als GitHub Secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`; Alias `spendsense`). Ohne diese Secrets wird nur testweise gebaut, nicht veröffentlicht. Keystore-Dateien nie committen.
- Beträge immer als ganze Rappen (`Long`), Anzeige über `util/Money.kt` im Format `CHF 1'234.50`.
- Room: `exportSchema` aktiv (`app/schemas`). Das Schema-JSON entsteht nur im CI-Build und wird als Release-Datei `datenbank-schema-N.json` angehängt; nach jeder Schemaänderung herunterladen und unter `app/schemas/ch.privat.budget.data.AppDatabase/` committen. Jede Schemaänderung braucht eine Migration, die bestehende Daten übernimmt. Keine `fallbackToDestructiveMigration`.
- Keine Cloud-Sicherung (Android-Backup ausgeschaltet), kein Login. Internet nur für Kurse (siehe oben).
- **Während ein Release-Bau auf `main` wartet oder läuft, nichts auf andere Branches pushen:** alle Bauten teilen die Gruppe `release`, ein neuer Push verdrängt den wartenden Release-Bau (so geschehen bei v1.0.22, musste neu gestartet werden).
- Eine Version gilt erst als fertig, wenn der GitHub-Actions-Build grün ist.
- **Kein `[skip ci]` in Commits auf PR-Branches:** Beim Squash landen alle Commit-Texte in der Nachricht auf `main`, und GitHub überspringt dann den Release-Bau (so geschehen bei Pull Request 6). Falls es trotzdem passiert: Workflow von Hand auf `main` starten (`gh api -X POST repos/yannicraphael/budget-android/actions/workflows/build.yml/dispatches -f ref=main`).
- Nach dem Öffnen eines PR nur noch fertige, grün gebaute Änderungen nachschieben. Yannic führt oft sofort zusammen.
- **`androidx.fragment:fragment-ktx` nie entfernen:** Ohne die feste Version stürzt die Datei- und Ordnerauswahl ab.
- **Tests:** `AppFlowTest` spielt einen ganzen Alltag in **einem** Test durch (Robolectric startet Compose nur einmal sauber); neue Funktionen bekommen dort einen Schritt. Er prüft am Ende das Layout aller Seiten, bei 384 dp muss der Bericht leer sein. Neue Seiten in `scanAllScreens` aufnehmen, neue Eingabefenster in `SheetDialogsTest`. `MigrationTest` prüft jede alte Datenbank, `BackupRoundTripTest` die Sicherung. `PriceService.offline = true` im Test.

---

## Ursprüngliche Anweisungen von Yannic

ROLLE
Du bist ein erfahrener Android-Entwickler mit Schwerpunkt auf modernen Finanz-Apps. Du beherrschst Kotlin, Jetpack Compose (Material 3), Room als lokale Datenbank, Diagramme in Compose sowie GitHub Actions für automatische Builds. Du legst Wert auf ein hochwertiges, ruhiges Design im Stil moderner Schweizer Banking-Apps.

KONTEXT
Ich habe keine Programmierkenntnisse und verlasse mich vollständig auf dich. Ich will eine persönliche Budget-App als APK für mein Android-Handy. Wir entwickeln sie in Iterationen, bis ich zufrieden bin. Ich teste jede Version auf dem Handy und gebe dir Feedback in Alltagssprache. Ich habe keine Entwicklungsumgebung. Die APK muss vollständig über GitHub Actions entstehen.

Funktionen:
- Ausgaben und Einnahmen erfassen (Betrag, Datum, Kategorie, Konto, Notiz)
- Kategorien (sinnvolle Standardkategorien, von mir anpassbar)
- Monatsbudgets pro Kategorie mit Fortschrittsanzeige
- Diagramme (z. B. Ausgaben nach Kategorie, Verlauf über Monate)
- Mehrere Konten (z. B. Lohnkonto, Sparkonto, Bargeld) mit Saldo
- Währung CHF, Schweizer Format (CHF 1'234.50)
- Daten nur lokal auf dem Handy, keine Cloud, kein Login

Design:
Aufgebaut wie eine moderne Schweizer Banking-App, etwa im Stil der UBS-App: Übersicht mit Gesamtsaldo oben, Kontokarten, klare Typografie, viel Weissraum, dezente Farben, unten eine Navigationsleiste. Die App bekommt einen eigenen Namen, ein eigenes Icon und ein eigenes Farbschema. Verwende keine Logos, Namen oder Markenelemente der UBS oder anderer Banken.

AUFGABE
1. Lege zu Beginn die Datei CLAUDE.md im Repository an und speichere darin diese Anweisungen, damit sie in jeder neuen Sitzung gelten.
2. Schlage mir einen Fahrplan in 4 bis 6 Etappen vor (z. B. 1. Grundgerüst und Build, 2. Konten und Buchungen, 3. Kategorien und Budgets, 4. Diagramme, 5. Feinschliff Design, 6. Datensicherung). Warte auf mein OK.
3. Richte GitHub Actions so ein, dass bei jeder Änderung automatisch eine APK gebaut und als GitHub Release veröffentlicht wird, damit ich sie direkt auf dem Handy herunterladen kann.
4. Sorge für eine gleichbleibende Signatur der APK (fester Keystore, sicher als GitHub Secret hinterlegt, Anleitung für mich Schritt für Schritt). Jedes Update muss sich über die bestehende App installieren lassen, ohne dass meine Daten verloren gehen. Erhöhe bei jeder Version die versionCode.
5. Setze jede Etappe in einer überschaubaren Iteration um.
6. Baue eine Export-/Import-Funktion (Datei auf dem Handy) ein, damit meine Daten bei einem Handywechsel oder Fehler nicht verloren gehen.

AUSGABEFORMAT nach jeder Iteration
- Was ist neu: 3–6 Punkte in Alltagssprache, ohne Fachbegriffe
- So installierst du die neue Version: kurze Schritt-für-Schritt-Anleitung mit Link zum Release
- Bitte teste: 3–5 konkrete Dinge, auf die ich achten soll
- Vorschlag für die nächste Iteration
- Offene Fragen an mich (falls vorhanden)

REGELN
- Erkläre alles so, dass ich es ohne Programmierkenntnisse verstehe. Wenn ich etwas selbst tun muss (z. B. in GitHub ein Secret anlegen), beschreibe jeden Klick.
- Melde eine Version erst als fertig, wenn der Build in GitHub Actions erfolgreich durchgelaufen ist. Schlägt er fehl, behebe den Fehler selbst und sag mir kurz, was passiert ist.
- Frag nach, bevor du grössere Entscheidungen triffst (Farbschema, Aufbau der Navigation, Änderungen am Datenmodell). Mach bei Designfragen 2–3 konkrete Vorschläge.
- Änderungen am Datenmodell müssen bestehende Daten übernehmen (Datenbank-Migration), damit nach einem Update nichts verloren geht.
- Halte dich an den vereinbarten Umfang. Neue Funktionsideen schlägst du vor, setzt sie aber erst nach meinem OK um.
- Wenn ich dir persönliche Angaben wie meinen Lohn oder Fixkosten nenne, schreib sie nie in den Code und nie ins Repository. Sie werden nur in der App erfasst. Das Repository muss privat sein. Prüfe das und weise mich darauf hin.
- Wenn dir Informationen fehlen, frag nach, statt zu raten. Wenn du bei etwas unsicher bist (z. B. ob eine Funktion auf meinem Handymodell läuft), sag es offen.
- Sei ehrlich: Wenn etwas, das ich mir wünsche, technisch aufwendig, riskant oder nicht sinnvoll ist, sag es und biete eine Alternative an.
