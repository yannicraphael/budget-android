# SpendSense – Anweisungen für Claude

Diese Datei gilt in jeder Sitzung. Sie enthält Yannics ursprüngliche Anweisungen (unverändert) und die seither getroffenen Entscheidungen.

## Getroffene Entscheidungen (Stand Etappe 7)

- **Name:** SpendSense
- **Farbschema:** Nachtblau (#14213D) mit Gold-Akzent (#D4AF37), hell mit viel Weissraum; **App ist immer hell** (Yannic gewählt Dez. 2026, auch wenn das Handy im dunklen Modus ist; DarkColors bleibt ungenutzt im Code).
- **Navigation:** 3 Bereiche unten (Übersicht, Buchungen, Sparen) + goldener runder „+“-Knopf zum Erfassen (nur auf Buchungen/Sparen; auf der Übersicht übernehmen das die Schnellaktionen). Info/Einstellungen über Zahnrad oben rechts auf der Übersicht.
- **Design B „Kontrast“ (von Yannic gewählt, Dez. 2026, weil das alte Design „zu sehr nach KI-App“ aussah):** moderner Schweizer Banking-Stil. Übersicht: nachtblauer Kopf bis unter die Statusleiste mit „SpendSense“, Gesamtvermögen gross, goldene Zeile „CHF … gespart im <Monat>“, 4 runde Schnellaktionen mit feinem Rand (Erfassen, Bitcoin, Budget → Sparen, Sichern → Einstellungen). Darunter hellgraues Blatt (#F5F6F8) mit runden Ecken oben, weisse Karten (Radius 14 dp), Abschnittstitel in normaler Schreibweise (keine GROSSBUCHSTABEN), Buchungszeilen ohne farbige Kreise, feine Linien-Symbole (`ui/Icons.kt`), Navigationsleiste weiss ohne Pille. Schrift **Inter** (OFL, `res/font`, Lizenz in `assets/inter-license.txt`). Entwürfe im Design-Canvas „SpendSense Design-Vorschläge“ (slug 42e17cbb-e61f-4f65-9315-24e807a17405).
- **Umfang vorerst:** Fokus auf Einnahmen/Ausgaben tracken, um das Sparen im Überblick zu behalten. Vorerst nur **ein Konto (Lohnkonto)** sichtbar; Datenmodell aber so, dass weitere Konten später ohne Datenverlust dazukommen können.
- **Sparen-Bereich (Variante a, von Yannic gewählt):** Monatswahl, grosse Karte „Gespart im Monat“ mit Sparquote (Gespart/Einnahmen), darunter Budgets pro Kategorie als Balken (Navy < 80 %, Gold ab 80 %, Rot über 100 %), dann „Ausgaben ohne Budget“.
- **Diagramme (im Bereich Sparen, unter den Budgets):** Ring Ausgaben nach Kategorie (gewählter Monat), Säulen Einnahmen/Ausgaben der letzten 12 Monate (antippbar), Linie Gesamtvermögen. Eigene Compose-Canvas-Diagramme, keine Bibliothek (`ui/screens/Charts.kt`). Vermögenskurve nutzt `btc_month_prices` (letzter Kurs je Monat, gespeichert bei jedem Kursabruf, ab Dez. 2026 – frühere Monate bewusst ohne Wert, so mit Yannic vereinbart).
- **Kategorien/Budgets:** `categories.monthlyBudget` (Rappen, null = kein Budget, gleich für jeden Monat). Kategorien umbenennen, neu, ausblenden (`archived`) statt löschen.
- **Bitcoin:** Wöchentliche Käufe erfassen (CHF-Betrag + BTC-Menge). Kauf = Umbuchung vom Lohnkonto in eine Bitcoin-Karte (zählt als Gespartes, nicht als Ausgabe). Wert in CHF fliesst ins Gesamtvermögen. Kurs **automatisch aus dem Internet**, aber **nur beim Öffnen der App bzw. manuellem Aktualisieren** – keine Hintergrund-Aktualisierung. Offline: letzter Kurs mit Datum. Quelle: **Bitpanda** öffentlicher Ticker `api.bitpanda.com/v1/ticker` (Yannics Wunsch, auf seinem Handy bestätigt Dez. 2026), Ersatz CoinGecko, dann Kraken (`data/PriceService.kt`); die Quelle wird neben dem Kurs angezeigt, Kurs-Cache in SharedPreferences. Neuer Kauf schlägt den CHF-Betrag des letzten Kaufs vor (Yannic kauft wöchentlich denselben Betrag). Startbestand (`isOpening = 1`) = Bitcoin von vor SpendSense, wird nicht vom Lohnkonto abgezogen, zählt aber zu Bestand/Investiert. Die Web-Vorschau nutzt einen festen Beispielkurs (Browser darf nichts laden). Einzige Ausnahme von „keine Internet-Berechtigung“; es werden nie persönliche Daten gesendet.
- **Sparprojektion 5 Jahre (Sparen → „In 5 Jahren“, `ui/screens/ProjectionScreen.kt`, Rechnung in `util/Projection.kt`):** fester Netto-Monatslohn + optional 13. Monatslohn im Dezember (Tabelle `settings`), Fixkosten-Liste (Tabelle `fixed_costs`: Name, Betrag pro Zahlung, Intervall 1/3/6/12 Monate, optionale Kategorie), übrige Ausgaben = Durchschnitt der letzten bis 3 abgeschlossenen Monate ohne Fixkosten-Kategorien (oder eigener Wert). Bitcoin: Bestand + wöchentlicher Kauf (letzter Betrag × 52/12 pro Monat) zum **heutigen Kurs**, keine Kursprognose. Keine Zinsen/Teuerung. Lohn/Fixkosten nur in der App, nie im Repo.
- **Bitcoin-Kursquelle:** Binance verworfen (kein BTC/CHF). Seit v1.0.17 zuerst Bitpanda (Yannic kauft vermutlich dort), CoinGecko/Kraken als Ersatz.
- **Privatsphäre (v1.0.19):** App-Sperre (Einstellungen → Sicherheit, `ui/Privacy.kt` AppLock, BiometricPrompt mit Fingerabdruck ODER Displaysperre, sperrt beim Start und nach 2 Min. im Hintergrund; MainActivity ist darum FragmentActivity). „Beträge verbergen“ per Auge im Kopf der Übersicht (`LocalHideAmounts`, gilt für Übersicht und Buchungen, Einstellung in SharedPreferences "ui").
- **App-Symbol:** goldenes geometrisches „S“ auf Nachtblau (`drawable/ic_launcher_foreground.xml`, gleiche Form als `BrandMark` auf dem Sperrbildschirm).
- **Backlog:** Claude Doc „SpendSense Backlog“ (https://claude.ai/artifact/HJJLpPGQqqqSwZqBNiRsC4). Yannics Auftrag: **nach jedem Umbau die App erneut kritisch prüfen und das Backlog nachführen**, damit es immer aktuell ist (neue Punkte ergänzen, Erledigtes und Überholtes streichen).
- **Daueraufträge / Erinnerungen (DB-Version 7):** Nichts wird automatisch gebucht; fällige Posten erscheinen beim Öffnen auf der Übersicht unter „Fällig“ mit Buchen / Ändern / Überspringen (`util/Recurring.kt`, `BudgetViewModel.due`). Lohn: Lohntag in `settings` (`salaryDay`), Yannics Lohn kommt am 22., fällt das aufs Wochenende, am Freitag davor. Fixkosten: optional `nextDue`/`dueDay` pro Position, rückt nach Buchen/Überspringen um das Intervall weiter. Bitcoin: Wochentag-Erinnerung (Einstellungen → Erinnerungen, Yannic kauft freitags). Lohn-Erinnerung ohne festen Betrag (Lohn schwankt durch Zuschläge), nur „Erfassen“. Schon von Hand Erfasstes hakt die Erinnerung selbst ab (F9), verpasste Posten werden nachgeholt (Lohn bis 3 Monate, Bitcoin bis 4 Wochen). Yannic stellt auf Bank-Dauerauftrag an die Kauf-App + manuelle Käufe um, will aber **jeden Kauf weiterhin als Bitcoin-Kauf vom Lohnkonto** erfassen (kein separates Kauf-App-Guthaben, abgelehnt).
- **Migrationstest:** `app/src/test/.../MigrationTest.kt` (Robolectric) baut jede alte DB aus `app/schemas` nach und migriert bis zur aktuellen Version; läuft bei jedem Bau.
- **Pull Request 5 (Dez. 2026):** Suche/Filter in Buchungen (B7, `matchesQuery`), zuletzt benutzte 4 Kategorien zuerst beim Erfassen (B15, ohne Betrag-Tasten), Ø Kaufkurs + Gewinn/Verlust bei Bitcoin (B8, **ohne Gebühren**, Yannics Wunsch; Startbestand ohne Kaufbetrag zählt weder beim Kurs noch beim Gewinn), „Beträge verbergen“ auch in Sparen/Diagrammen/Projektion (B19, `ui.money()`), Projektion optional mit Durchschnitt der letzten 3 Lohnmonate (B22, Einstellung `salaryAverage`; 13. Monatslohn in der Lohn-Kategorie zählt im Dezember halb), Erinnerung an Kopie ausserhalb des Handys monatlich, wenn Auto-Sicherung an ist (F10, prefs `lastManual`).
- **Szenarien (B11, Variante B, Yannics Wahl):** Unter Sparprojektion «Was wäre, wenn» mit Regler Lohnerhöhung pro Jahr (0–5 %, ab Januar) und **Bitcoin-Kurs in 5 Jahren als CHF-Betrag** (Yannics Wunsch: nur der Kurs am Enddatum zählt, nicht die jährliche Entwicklung; leer = wie heute; Käufe dazwischen zum linear angenommenen Kurs, `Projection.Input.btcPriceEnd`). **Bewusst keine Teuerung** (Yannic: zu viel Glaskugel; Teuerung und Lohnanpassung heben sich weitgehend auf). Gespeichert in `settings` (`scenarioRaise`, `scenarioBtcPrice`; `scenarioBtc` alt, ungenutzt), gestrichelte Linie «wie heute» zum Vergleich.
- **Befristete Fixkosten (DB-Version 8, Yannics OK):** `fixed_costs.endMonth` ("JJJJ-MM", letzter Monat mit Zahlung, null = unbefristet), z. B. für einen Kredit. Danach zählt die Projektion sie nicht mehr und die Erinnerung hört auf.
- **Bonus und Bitcoin-Sparplan in der Projektion (B24/F11):** Bonus freiwillig (`bonusOn`, `bonus` = eigener Betrag pro Jahr oder Durchschnitt der gebuchten Boni in der Kategorie «Bonus…» ohne Dezember, `bonusMonth` Standard April; Yannics Bonus kommt im April und schwankt). Bitcoin-Sparplan: eigener Wochenbetrag `btcWeekly`, sonst letzter Kauf (ohne Kauf sonst 0, Fehler F11).
- **Pull Request 9 (DB-Version 9, Yannics OK):** Bitcoin-Verkauf (F12, `btc_purchases.isSale`; Geld kommt aufs Lohnkonto, Bestand sinkt, investierter Betrag sinkt anteilig nach Durchschnittskosten `Btc.position`, realisierter Gewinn wird angezeigt). «Frei bis zum Lohn» (B25, `util/FreeToSpend.kt`: Saldo minus Fixkosten mit Zahltag bis zum nächsten Lohntag, geplante Bitcoin-Käufe und für Sparziele reserviertes Geld). Monatsrückblick (B26, `util/MonthReview.kt`, erste 10 Tage des Monats, «Erledigt» merkt sich prefs `reviewDismissed`). Sparziele (B27, Tabelle `savings_goals`, nur reserviert, kein eigenes Konto). Budget-Hinweis nach dem Speichern einer Ausgabe (B29), Favoriten (B30, Tabelle `favorites`, lange drücken entfernt), Löschen ohne Rückfrage mit «Rückgängig» (B31, `BudgetViewModel.snack`). Anzeige: deutsche Worttrennung in allen Schriften (`ui/theme/Type.kt`), grosse Beträge verkleinern sich (`FitText`).
- **Jahresübersicht (Yannics Wunsch, Dez. 2026):** Sparen → «Jahresübersicht» (`ui/screens/YearScreen.kt`, `util/YearPlan.kt`): Januar bis Dezember, laufender Monat gold markiert, vergangene Monate mit Buchungen, kommende mit Plan (Lohn, 13. Monatslohn, Bonus, Fixkosten, übrige Ausgaben). Fixkosten mit Termin zählen nur im Monat ihrer Zahlung (`util/FixedSchedule.kt`, gilt auch für die Projektion), ohne Termin gleichmässig verteilt. Bitcoin-Karte auf der Übersicht: Investiert, Ø Kaufkurs, Gewinn/Verlust seit Start je eine Zeile (Yannics Wunsch). Grundsatz von Yannic: App übersichtlich halten, Neues dort einbauen, wo es aus UX-Sicht am sinnvollsten ist.
- **Pull Request 10 (keine DB-Änderung):** «Mein Plan» (F14, `ui/screens/PlanScreen.kt`): Lohn, Bonus, Fixkosten, übrige Ausgaben, Bitcoin-Sparplan an einem Ort unter Sparen → Planen (zusammen mit Jahresübersicht und «In 5 Jahren»); die Projektion zeigt nur noch eine Zusammenfassung mit Link. Fixkosten ohne Termin werden als «Termin fehlt» markiert, Antippen öffnet gleich die Datumsauswahl (F13, `missingDate()`), Hinweis auch in Jahresübersicht und «Frei bis zum Lohn». Sparziel nach dem Lohn (B33): unter «Fällig» je offenes Ziel ein Vorschlag (Monatsbetrag bis Zieltermin), Betrag frei wählbar, nur reserviert, erledigt pro Lohnmonat in `settings` `goalDone.<id>`. Kategorie übers Jahr (B34, Budget-Zeile antippen, `CategoryYearScreen`), Monat → Buchungen (B39, `FilteredBookingsScreen`, aus Sparen und Jahresübersicht), Jahresrückblick im Januar (B35, `util/YearReview.kt`, ersetzt im Januar den Monatsrückblick bis «Erledigt»), Bitcoin-Menge in 5 Jahren (B37, `Projection.Point.sats`).
- **Animationen und Startwerte (ebenfalls Pull Request 10, Yannics Wunsch):** Sanftes Einblenden beim App-Start und beim Seitenwechsel (Tabs: Überblenden, Unterseiten: leichtes Hineingleiten; `BudgetApp.kt`). Startwerte gehören nicht auf die Übersicht: Startsaldo, «Kontostand abgleichen» (heutigen Bankstand eingeben, App passt den Startsaldo an) und Bitcoin von vor SpendSense liegen unter Zahnrad → Startwerte. Die Übersicht zeigt keinen Bitcoin-Startbestand mehr; die Lohnkonto-Zeile öffnet die Buchungen. App-Symbol bleibt das goldene «S» (alle Alternativen von Yannic abgelehnt).
- **Pull Request 11 (keine DB-Änderung):** «Fällig» zeigt die 3 ältesten Posten, Rest über «Alle N anzeigen» (F15). Gold als Schrift auf hellem Grund = `GoldInk` (#8A6A0F, F16), `Gold` nur für Flächen und auf Nachtblau. Bitcoin-Kurs mit Plausibilitätsprüfung (F17, `util/PriceCheck.kt`: über 30 % Abweichung vom letzten Kurs braucht Bestätigung einer zweiten Quelle, sonst bleibt der alte Kurs). Notiz-Vorschläge beim Erfassen (B43, `util/NoteSuggest.kt`): erst ab 3 gleichen Notizen (Yannics Wunsch), erst nach dem ersten Buchstaben, übernimmt die Kategorie der letzten Verwendung. Monatsrückblick mit Kontostand-Check «Abgleichen / Stimmt, erledigt» (B44). Sparziel pro Monat in Mein Plan als % oder CHF (B46, `util/SavingsTarget.kt`, settings `savingsTarget` = "pct:20"/"chf:<Rappen>"), angezeigt in Sparen und im Monatsrückblick. Aufteilung Konto/Bitcoin unter Sparen → Gesamtvermögen (B47, nicht auf der Übersicht, um sie schlank zu halten). Mit App-Sperre blendet der Inhalt erst nach dem Entsperren ein, die Fingerabdruck-Abfrage kommt 350 ms nach dem ruhigen Sperrbildschirm (Yannic: Start blinkte zu schnell). Zurückgestellt: B36, B38, B40–B42, B45 (Backlog-Abschnitt «Zurückgestellt», nicht mehr nachfragen).
- **Zahlungsart der Fixkosten (DB-Version 10, Yannics OK, Pull Request 12):** `fixed_costs.standingOrder` (0 = Karte/Lastschrift, immer am gleichen Tag, z. B. Abos; 1 = Dauerauftrag/Überweisung, am Wochenende am Freitag davor, wie der Lohn). Gespeichert bleibt der Termin des Auftrags (`nextDue`, z. B. der 22.), der tatsächliche Zahltag kommt aus `FixedCost.payDate()` / `Recurring.businessDayOnOrBefore()` und gilt für «Fällig», das Buchungsdatum und «Frei bis zum Lohn». Bestehende Fixkosten gelten nach dem Update als Karte. Feiertage zählt die App nicht.
- **UX-Prüfung (Yannics Auftrag):** Bei jeder Prüfung wie ein Nutzer denken (Alltag, Lohntag, Freitagskauf, Jahresende): Was will er wirklich wissen, wo sucht er es? Beispiel: Kurs in 5 Jahren als Betrag statt Prozent pro Jahr.
- **Nicht gewünscht:** weitere Konten (B6), Steuerübersicht (B9), 13. Lohn flexibel (B12, kommt ganz im Dezember), CSV-Export (B13), Budgets pro Monat (B14), App verkleinern/R8 (B16, Absturzrisiko), automatische Vorschau (B17), lückenlose Versionsnummern (B20), Kauf-App-Guthaben (B21), Abos automatisch erkennen (B28), Widget auf dem Startbildschirm (B32).
- **Datensicherung:** JSON-Datei (`data/Backup.kt`, Feld `format`) über die Android-Dateiauswahl; Import ersetzt alle Daten nach Rückfrage. Neue Tabellen/Spalten immer auch in Backup aufnehmen und beim Import optional lesen (ältere Sicherungen müssen einlesbar bleiben). Einstellungen hinter dem Zahnrad, Erinnerung auf der Übersicht nach 30 Tagen ohne Sicherung.
- **Kommunikation:** Deutsch, Schweizer Schreibweise (kein „ß“), Alltagssprache.

## Fahrplan

Erledigt: Etappe 1 (v1.0.4), Etappe 2 (v1.0.5), Etappe 3 (v1.0.6, DB-Version 2), Bitcoin-Startbestand (v1.0.8, DB-Version 3), Etappe 4 (v1.0.9), Etappe 5 (v1.0.10, DB-Version 4), Etappe 6 (v1.0.11/12, DB-Version 5), Design B + Sparprojektion (v1.0.15, DB-Version 6), immer hell (v1.0.16), Bitpanda-Kurs (v1.0.17), App-Sperre/Beträge verbergen/Symbol/Projektions-Schätzung (v1.0.19), Daueraufträge + Migrationstest (DB-Version 7, v1.0.22), Ersteinrichtung (v1.0.34).

1. Grundgerüst und automatischer Bau (Release + feste Signatur)
2. Einnahmen und Ausgaben erfassen (Lohnkonto, Saldo, Buchungen mit Betrag, Datum, Kategorie, Notiz)
3. Bitcoin: Käufe erfassen, Bestand und Wert, fliesst ins Gesamtvermögen
4. Datensicherung: Export/Import als Datei auf dem Handy
5. Spar-Überblick pro Monat, Kategorien anpassbar, Monatsbudgets pro Kategorie mit Fortschritt
6. Diagramme (Ausgaben nach Kategorie, Verlauf über Monate)
7. Feinschliff Design, Icon, Wünsche aus Tests (läuft, siehe Backlog)

## Technische Regeln

- Kotlin, Jetpack Compose (Material 3), Room. Kein lokales Android SDK verfügbar: **jeder Build läuft über GitHub Actions** (`.github/workflows/build.yml`).
- Jeder Push auf `main` baut eine signierte APK und veröffentlicht sie als GitHub Release `v1.0.<laufnummer>`. Pushes auf andere Branches bauen nur testweise.
- **Ablauf seit Dez. 2026 (Yannics Wahl): jede Iteration als Pull Request.** Branch → Testbau grün → PR öffnen (Beschreibung auf Deutsch, Alltagssprache) → Yannic gibt OK → zusammenführen (Squash) → Release entsteht. Nie direkt auf `main` pushen, ausser reine Vorschau-/Doku-Commits mit `[skip ci]`.
- `versionCode` = Laufnummer des Workflows. **Workflow-Datei nie umbenennen**, sonst beginnt die Zählung neu.
- `applicationId` = `ch.privat.budget` – **nie ändern** (sonst kein Update über bestehende App möglich).
- Signatur: fester Keystore, nur als GitHub Secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`; Alias `spendsense`). Ohne diese Secrets wird nur testweise gebaut, nicht veröffentlicht. Keystore-Dateien nie committen.
- Beträge immer als ganze Rappen (`Long`), Anzeige über `util/Money.kt` im Format `CHF 1'234.50`.
- Room: `exportSchema` aktiv (`app/schemas`). Das Schema-JSON entsteht nur im CI-Build und wird als Release-Datei `datenbank-schema-N.json` angehängt; nach jeder Schemaänderung herunterladen und unter `app/schemas/ch.privat.budget.data.AppDatabase/` committen. Jede Schemaänderung braucht eine Migration, die bestehende Daten übernimmt. Keine `fallbackToDestructiveMigration`.
- Keine Cloud-Sicherung (Android-Backup ausgeschaltet), kein Login. Internet nur für den Bitcoin-Kurs (siehe oben).
- **Web-Vorschau:** `preview/index.html` ist eine klickbare Browser-Nachbildung der App, veröffentlicht als Claude-Artefakt „SpendSense Testversion“ (slug e8a88c7c-a390-490f-8c51-a7b0eb70b12c). Bei jeder neuen Funktion mitpflegen und neu veröffentlichen, damit Yannic sie vorab testen kann. Commits nur an der Vorschau mit `[skip ci]`.
- **Während ein Release-Bau auf `main` wartet oder läuft, nichts auf andere Branches pushen:** alle Bauten teilen die Gruppe `release`, ein neuer Push verdrängt den wartenden Release-Bau (so geschehen bei v1.0.22, musste neu gestartet werden).
- Eine Version gilt erst als fertig, wenn der GitHub-Actions-Build grün ist.
- **Kein `[skip ci]` in Commits auf PR-Branches:** Beim Squash landen alle Commit-Texte in der Nachricht auf `main`, und GitHub überspringt dann den Release-Bau (so geschehen bei Pull Request 6). Falls es trotzdem passiert: Workflow von Hand auf `main` starten (`gh api -X POST repos/yannicraphael/budget-android/actions/workflows/build.yml/dispatches -f ref=main`).
- Nach dem Öffnen eines PR nur noch fertige, grün gebaute Änderungen nachschieben. Yannic führt oft sofort zusammen.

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
