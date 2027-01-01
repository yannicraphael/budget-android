# Folgeaudit 2027-q1-2: Master-Bericht (nur Claude)

> **Die Zweitprüfung durch Gemini fehlt.** Geprüft hat ein zweiter Claude-Durchgang mit frischem Kontext. Er hat den Verlauf der ersten Prüfung nicht gekannt, ist aber dasselbe Modell und darum **nicht unabhängig**: Fehler, die Claude grundsätzlich übersieht, fehlen wahrscheinlich auch hier.

Quelle: `docs/func-audit-claude.md`. Geprüfter App-Stand: `4ace55c` (v1.0.626). Nur Änderungen seit `49d94b3` (v1.0.518). App-Code unverändert, nichts gebaut oder ausgeführt. Pfade ab `app/src/main/java/ch/privat/budget/`. Beträge sind erfunden.

## Ergebnis

32 Funde einzeln am Code geprüft: **28 `[VERIFIZIERT]`, 1 `[ENTKRÄFTET]`, 3 `[OFFEN – Entscheid]`, 0 `[OFFEN – Gerätetest]`.**

Prioritäten: P0 0, P1 2, P2 15, P3 14, dazu 1 entkräftet.

Das Wichtigste:

- **FM-27Q1-218:** Wer eine Einzahlung löscht oder verkleinert, deren Geld schon wieder ausgezahlt ist, bringt Bitpanda unter 0. Das hat Yannic am 1.1.2027 ausgeschlossen.
- **FM-27Q1-222:** Die Jahresübersicht zeigt den Bitcoin-Sparplan als «noch offen», obwohl er schon an Bitpanda gegangen ist.

Grenzen: Die Rechenfälle stammen aus einem kleinen Nachbau in Python, nicht aus der App. Die vorhandenen Tests wurden gelesen, nicht gestartet; keiner deckt die P1-Funde ab.

## Challenge-Fragen (5)

1. **Nachgetragener Kauf (FM-27Q1-219):** Am 1.12. zahlst du 500 ein und hebst sie am 20.12. wieder ab. Dann trägst du einen Kauf über 300 vom 10.12. nach. Soll das Lohnkonto ihn bezahlen oder die App ihn ablehnen? *Empfehlung: Das Lohnkonto zahlt. Der Kauf hat ja stattgefunden.*
2. **Abgleich bei Bitpanda (FM-27Q1-232):** Dein Sparziel von 500 ist mit der Einzahlung erreicht. Dann gleichst du 50 Gebühren ab. Soll «weggelegt» auf 450 sinken und «Frei bis zum Lohn» um 50? *Empfehlung: nein, ein Abgleich ändert beides nicht.*
3. **Abgleich-Zeilen (FM-27Q1-225):** Ein Abgleich legt eine Buchung und einen Übertrag an. Wenn du die eine löschst, soll die andere mitgehen, auch beim Sparkonto? *Empfehlung: ja.*
4. **Ein Wort (FM-27Q1-249):** Bei Bitpanda steht «Auszahlen», beim Sparkonto «Abheben». *Empfehlung: überall «Abheben».*
5. **Zusätzliche Einzahlung (FM-27Q1-231):** Der Dauerauftrag von 500 steht noch unter «Fällig», und du zahlst von Hand 200 ein. Kommen die 200 dazu? *Empfehlung: ja, die 500 bleiben offen.*

## Offene Gerätetests

Kein Fund hat den Status `[OFFEN – Gerätetest]`, alle liessen sich am Code entscheiden. Nur am Handy prüfbar bleiben diese Kontrollen ohne Fund:

| Testschritt | Erwartet |
|---|---|
| Falls noch nicht geschehen: Kontostände vor und nach dem Update auf das Konto Bitpanda vergleichen (Lohnkonto plus Bitpanda). | Die Summe ist gleich. |
| App-Sperre ein, eine Maske halb ausfüllen, App über 2 Minuten verlassen, zurückkehren und entsperren. | Das Eingetippte ist noch da und war vorher verdeckt. |

Die 6 älteren Gerätetests aus dem Audit 2027-q1 stehen in `docs/backlog.md`.

## PR-Pakete (nur Vorschlag)

### Paket 1: Guthaben bei Bitpanda nie unter 0

FM-27Q1-218, FM-27Q1-219, FM-27Q1-220, FM-27Q1-221

Regressionstests:
- `BitpandaAccountTest`: Einzahlung löschen und verkleinern nach Auszahlung wird abgelehnt; Kauf vor Auszahlung nachgetragen (Lohnkonto zahlt 300); Verkauf löschen nach Auszahlung abgelehnt.
- `AppFlowTest`: dieselben Wege über die App, auch mit vorerfasster Auszahlung und Abgleich nach unten.
- `SheetDialogsTest`/`AppFlowTest`: Abgleich mit «-100» bucht nichts.

### Paket 2: Offene Einzahlung überall gleich

FM-27Q1-222, FM-27Q1-223, FM-27Q1-224, FM-27Q1-227, FM-27Q1-230, FM-27Q1-231, FM-27Q1-233, FM-27Q1-238

Regressionstests:
- `YearPlanTest`: gebuchte, übersprungene, kleinere, zusätzliche und alte offene Einzahlung; Jahresübersicht und Lohnmonat zeigen dasselbe offen.
- `DueListTest`: «wieder fällig» nur für die erledigende Einzahlung (Zeile 268 anpassen); «Von Bitpanda» hakt nichts ab.
- `AppFlowTest`: Lohn nach dem Lohntag, «Buchen» und «Ändern» ergeben denselben Lohnmonat, in beiden Reihenfolgen.

### Paket 3: Abgleich, Kontostände, kleine Rechenfehler (nach Frage 2 und 3)

FM-27Q1-225, FM-27Q1-226, FM-27Q1-228, FM-27Q1-229, FM-27Q1-232, FM-27Q1-234, FM-27Q1-235, FM-27Q1-236, FM-27Q1-237, FM-27Q1-241

Regressionstests:
- `AppFlowTest`: Abgleich ändert weder «weggelegt» noch «Frei»; eine Zeile löschen nimmt die andere mit.
- `YearPlanTest`: ausgeblendete Lohn-Kategorie erwartet keinen zweiten Lohn.
- `ShareBookingTest`: 60.05 + 39.95 zu 50 % ergibt 50.00; Anteil 0 bleibt 0.

### Paket 4: Texte und Darstellung

FM-27Q1-239, FM-27Q1-240, FM-27Q1-242, FM-27Q1-243, FM-27Q1-244, FM-27Q1-245, FM-27Q1-246, FM-27Q1-248, FM-27Q1-249

Regressionstests:
- `LangTest` (keine verwaisten Schlüssel); `BookingSearchTest`: Suche nach übersetzter Notiz; `AppFlowTest`: «von 500.00» auf der Bitpanda-Seite.

## Master-Backlog

Zeilenangaben beziehen sich auf `4ace55c`.

### P0: sofort beheben (0)

Keine.

### P1: wichtig (2)

| ID | Quellen | Status | Kategorie | Was | Heute | Soll | Nachweis | Aufwand |
|---|---|---|---|---|---|---|---|---|
| FM-27Q1-218 | FC-192 | [VERIFIZIERT] | Zahlen | Einzahlung an Bitpanda löschen oder verkleinern | Wurde das Geld schon wieder ausgezahlt (oder wegabgeglichen), fällt Bitpanda beim Löschen oder Verkleinern der Einzahlung unter 0 | Nie unter 0: Meldung, alles bleibt | `ui/BudgetViewModel.kt:1813-1822` (löscht ohne Prüfung), `ui/screens/EditBookingScreen.kt:425` (prüft nur «Von Bitpanda»), `util/BitpandaAccount.kt:39`; Skript: +500, -400, Einzahlung weg = -400 | Mittel |
| FM-27Q1-222 | FC-196 | [VERIFIZIERT] | Zahlen | Jahresübersicht: «Noch offen» kennt die Einzahlung an Bitpanda nicht | Nach gebuchter Einzahlung steht weiter «Bitcoin-Sparplan 500» offen | Gleich wie Lohnmonat | `ui/screens/YearScreen.kt:142` (nur Käufe) gegenüber `:87` und `:107` (mit Überträgen), Anzeige `:358`; Skript: 500 statt 0 | Mittel |

### P2: Verbesserungen (15)

| ID | Quellen | Status | Kategorie | Was | Heute | Soll | Nachweis | Aufwand |
|---|---|---|---|---|---|---|---|---|
| FM-27Q1-219 | FC-193 | [VERIFIZIERT] | Zahlen | Nachgetragener Kauf vor einer Auszahlung | Die spätere Auszahlung wird ungeprüft abgezogen: Bitpanda fällt unter 0 | Lohnkonto zahlt den Rest (Frage 1) | `util/BitpandaAccount.kt:39-40`, `ui/BudgetViewModel.kt:2083` (keine Franken-Prüfung); Skript: -300 | Mittel |
| FM-27Q1-220 | FC-194 | [VERIFIZIERT] | Zahlen | Verkauf löschen oder ändern nach dem Auszahlen | Bitpanda fällt unter 0 | Wie FM-27Q1-218 | `ui/BudgetViewModel.kt:2147` und `:2077` (prüft nur Bitcoin-Menge), `:2083`; Skript: -1000 | Klein |
| FM-27Q1-221 | FC-195 | [VERIFIZIERT] | Verdrahtung | Abgleich nimmt «-100» an | Feld zeigt «Ungültiger Betrag», «Speichern» bucht trotzdem | Unter 0 bucht nichts | `ui/screens/BitpandaScreen.kt:106` und `:123` | Klein |
| FM-27Q1-223 | FC-197 | [VERIFIZIERT] | Zahlen | Übersprungene oder kleinere Einzahlung wird weiter eingeplant | Das erwartete Lohnkonto ist zu tief | Erledigter Termin ist erledigt | `util/YearPlan.kt:233` (kennt «erledigt» nicht), `ui/BudgetViewModel.kt:1148`ff.; Skript: 500 bzw. 200 offen | Klein |
| FM-27Q1-225 | FC-199 | [OFFEN – Entscheid] | Daten | Abgleich: eine der zwei Zeilen löschen | Lohnkonto verschiebt sich um den Betrag (Sparkonto gleich, schon länger) | Frage 3 | `ui/BudgetViewModel.kt:1735` (zwei Zeilen ohne Verbindung) | Mittel |
| FM-27Q1-229 | FC-203 | [VERIFIZIERT] | Zahlen | Lohn-Kategorie ausgeblendet: Lohn nochmals erwartet | «Gespart, erwartet» um einen Lohn zu hoch; selten, weil kaum je ausgeblendet | Kategorie vom Buchungstag | `util/YearPlan.kt:188-194` (nur die neueste Kategorie) | Klein |
| FM-27Q1-230 | FC-204 | [VERIFIZIERT] | Zahlen | Einzahlung vor dem Lohn gebucht, Lohn mit späterem Datum | Einzahlung zählt zum Vormonat | Gehört zum Monat ihres Termins | `ui/BudgetViewModel.kt:1148`; Skript: Sparziel 1000, «Frei» zieht 1000 statt 500 ab | Mittel |
| FM-27Q1-231 | FC-205 | [VERIFIZIERT] | Zahlen | Zusätzliche Einzahlung: Plan und «Fällig» verschieden | Erwartetes Lohnkonto zu hoch, bis «Fällig» gebucht ist | Zusatz lässt den Dauerauftrag stehen (Frage 5 bestätigt) | `util/YearPlan.kt:233` gegenüber `ui/DueList.kt:201` (Absicht steht dort: Zusatz ist nicht der Dauerauftrag); Skript: 500 gegen 300 | Mittel |
| FM-27Q1-232 | FC-206 | [OFFEN – Entscheid] | Zahlen | Abgleich bei Bitpanda zählt für das Sparziel | 50 Gebühren senken «weggelegt» und «Frei» um 50 | Frage 2 | `ui/BudgetViewModel.kt:1735`, `ui/BudgetViewModel.kt:175`ff.; Skript: weggelegt 450 statt 500 | Mittel |
| FM-27Q1-233 | FC-207 | [VERIFIZIERT] | Zahlen | Offene Einzahlung eines früheren Monats fehlt im Plan | Zwei erwartete Stände | Alles Fällige geht ab | `ui/BudgetViewModel.kt:2313` («Frei» nimmt sie mit), `util/YearPlan.kt:233` (Plan nicht) | Klein |
| FM-27Q1-234 | FC-208 | [VERIFIZIERT] | Zahlen | Sparprojektion: «Lohnkonto» enthält Bitpanda | Ohne Sparkonto: «Lohnkonto 3500» statt 3000 | «Konten» oder getrennt | `ui/BudgetViewModel.kt:935`, `ui/screens/ProjectionScreen.kt:162` | Klein |
| FM-27Q1-238 | FC-212 | [VERIFIZIERT] | Daten | «Ändern» schlägt den Lohntag vor | Einzahlung kann im Vormonat landen | Gleiches Datum wie «Buchen» | `ui/screens/EditBookingScreen.kt:241` gegenüber `ui/BudgetViewModel.kt:1148` | Klein |
| FM-27Q1-243 | FC-217 | [VERIFIZIERT] | Wording | «Bitcoin-Käufe zählen als gespart» | Gezählt wird die Einzahlung | Text nennt die Einzahlung | `ui/screens/PlanScreen.kt:273`, `ui/screens/YearScreen.kt:264`, `ui/BudgetViewModel.kt:175`ff. | Klein |
| FM-27Q1-244 | FC-218 | [VERIFIZIERT] | Wording | Zeile «Bitcoin» enthält Bitpanda | «Bitcoin 500» ohne einen Kauf | «Bitcoin und Bitpanda» | `ui/screens/SavingsScreen.kt:250-257` | Klein |
| FM-27Q1-245 | FC-219 | [VERIFIZIERT] | Wording | «eingelöst» und «Abgeschlossen» | Zwei Wörter für dasselbe | «abgeschlossen» | `ui/screens/Goals.kt:107` und `:143` | Klein |

### P3: Feinschliff (14)

| ID | Quellen | Status | Kategorie | Was | Heute | Soll | Nachweis | Aufwand |
|---|---|---|---|---|---|---|---|---|
| FM-27Q1-224 | FC-198 | [VERIFIZIERT] | Verdrahtung | «Wieder fällig» hängt an irgendeiner Einzahlung | Nur bei zusätzlichen Einzahlungen von Hand: fälschlich wieder fällig oder nicht | Nur die Einzahlung, die den Termin erledigt hat | `ui/DueList.kt:173-174`; der Test `DueListTest.kt:268` schreibt Beispiel 2 sogar fest | Mittel |
| FM-27Q1-226 | FC-200 | [VERIFIZIERT] | Zahlen | Aufteilen beim Bearbeiten: Budgetmeldung zählt doppelt | Nur die Meldung ist falsch | Alte Buchung nie mitzählen | `ui/BudgetViewModel.kt:1858` (zweiter Teil ohne `replacingId`); Rechnung: 60 statt 160 übrig | Klein |
| FM-27Q1-227 | FC-201 | [VERIFIZIERT] | Verdrahtung | Fällige Einzahlung auf «Von Bitpanda» umgestellt gilt als erledigt | Auszahlung gespeichert, Posten verschwindet | Richtung hier fest | `ui/screens/EditBookingScreen.kt:493` (hakt ohne Blick auf die Richtung ab) | Klein |
| FM-27Q1-228 | FC-202 | [VERIFIZIERT] | Zahlen | Anteil «CHF 0» wird in Prozent zu 1 | Beim Umschalten steht 1 statt 0 | 0 bleibt 0 | `util/Share.kt:16`, `ui/components/Form.kt:396`ff. | Klein |
| FM-27Q1-235 | FC-209 | [VERIFIZIERT] | Zahlen | Vergangene Monate nennen Bitpanda nicht | «Stand am» ohne Bitpanda | Dieselben Konten wie heute | `ui/screens/YearScreen.kt:162` | Klein |
| FM-27Q1-236 | FC-210 | [VERIFIZIERT] | Zahlen | Aufteilen mit %: 1 Rappen weniger | 49.99 statt 50.00 | Summe wie angezeigt | `ui/BudgetViewModel.kt:1857`; Skript: 4999 statt 5000 | Klein |
| FM-27Q1-237 | FC-211 | [VERIFIZIERT] | Zahlen | Sparplan mit späterem Beginn steht schon als Abzug | Mein Plan nennt 500, gerechnet wird mit 0 | Beginn nennen oder 0 | `ui/BudgetViewModel.kt:901`, `ui/screens/PlanScreen.kt:99` und `:212` | Klein |
| FM-27Q1-239 | FC-213 | [VERIFIZIERT] | Listen | Suche findet Notizen der App nur deutsch | EN/ES: «Nichts gefunden» | Auch angezeigten Text suchen | `ui/screens/BookingsScreen.kt:66-69`, `util/BookingName.kt:28-31` | Klein |
| FM-27Q1-240 | FC-214 | [VERIFIZIERT] | Semantik | Teilbezahlter Kauf ohne ganzen Betrag | Nur der Teil, neben der ganzen Bitcoin-Menge | Klein «von 500.00» | `ui/screens/BitpandaScreen.kt:41`, `ui/components/BookingRow.kt:96` | Klein |
| FM-27Q1-241 | FC-215 | [VERIFIZIERT] | Verdrahtung | Anlass mit Budget 0: «Speichern» tut nichts | Kein Fehlertext | Fehler am Feld oder wie leer | `ui/screens/OccasionScreens.kt:69` | Klein |
| FM-27Q1-242 | FC-216 | [VERIFIZIERT] | Wording | EN/ES: «Saved so far 2027» ohne «in» | Nur ohne Lohn in Mein Plan, nur EN/ES | Eigener Schlüssel | `ui/screens/YearScreen.kt:193`, `ui/screens/Charts.kt:142` | Klein |
| FM-27Q1-246 | FC-220 | [VERIFIZIERT] | Wording | Spanisch: alte Namen | Zwei Namen für Jahresübersicht und Rückblick | Neue Namen überall | `util/Texts.kt:123, 135, 503, 965` gegenüber `:131, 1132` | Klein |
| FM-27Q1-248 | FC-222 | [VERIFIZIERT] | Wording | «Bei Bitpanda sind nur CHF 0.00» | Nennt das Auszahlbare als Guthaben | «Auszahlbar an diesem Tag» | `ui/screens/EditBookingScreen.kt:587`, `util/BitpandaAccount.kt:28`; Skript: Stand 500, frei 0 | Klein |
| FM-27Q1-249 | FC-223 | [OFFEN – Entscheid] | Wording | «Auszahlen» gegen «Abheben» | Zwei Wörter | Frage 4 | `ui/screens/BitpandaScreen.kt:74`, `util/Texts.kt:1084` und `:1095` | Klein |

## Explizit entkräftet

| ID | Quellen | Fund | Gegenbeweis |
|---|---|---|---|
| FM-27Q1-247 | FC-221 | [ENTKRÄFTET] «Ohne Zahlung an» meint Buchungen ohne jeden Text | `docs/entscheidungen.md:226` (Name von Yannic festgelegt), `ui/screens/MonthBookings.kt:105`. Dass nach «Wofür» gruppiert wird, passt zu «eines der beiden genügt». |

## Geänderte Prioritäten

Verglichen mit dem Backlog in `docs/func-audit-claude.md`.

| ID | Quellen | Vorher | Jetzt | Grund |
|---|---|---|---|---|
| FM-27Q1-218 | FC-192 | P0 | P1 | Unter 0 geht es nur, wenn das Geld vorher ausgezahlt oder wegabgeglichen wurde (Käufe nehmen nie mehr, als da ist). Das ist kein Alltagsablauf, der Fehler ist sichtbar. |
| FM-27Q1-219 | FC-193 | P1 | P2 | Braucht eine Auszahlung und danach einen nachgetragenen Kauf. |
| FM-27Q1-220 | FC-194 | P1 | P2 | Braucht Verkauf, Auszahlung und dann Löschen. |
| FM-27Q1-221 | FC-195 | P1 | P2 | Man muss das Minus selbst tippen, und «Rückgängig» gibt es. |
| FM-27Q1-224 | FC-198 | P2 | P3 | Nur mit zusätzlichen Einzahlungen von Hand. |
| FM-27Q1-230 | FC-204 | P1 | P2 | Wer den Lohn über «Fällig» erfasst, bekommt den Lohntag als Datum. Es braucht ein späteres Lohndatum und eine vorher gebuchte Einzahlung. |
| FM-27Q1-231 | FC-205 | P1 | P2 | Zusätzliche Einzahlung, während der Dauerauftrag offen ist, ist selten; nach dem Buchen stimmt alles. |
| FM-27Q1-242 | FC-216 | P2 | P3 | Nur EN/ES und nur ohne Lohn in Mein Plan. |
| FM-27Q1-246 | FC-220 | P2 | P3 | Nur Spanisch, Sinn bleibt klar. |

## ID-Prüfung per Skript

```text
Rohfunde: 32 | FC-192 bis FC-223
Master-Backlog: 31 | entkräftet: 1
Fehlend: keine
Doppelt: keine
Master-IDs lückenlos 218 bis 249: True
Zuordnung FM = FC + 26: True
In den Paketen: 31 | fehlt: keine | doppelt: 0
Eszett: 0
```
