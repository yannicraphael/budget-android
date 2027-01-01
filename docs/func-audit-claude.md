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

| Pass | Stand |
|---|---|
| 0 | erledigt, Steckbrief am 1.1.2027 bestätigt |
| 1, 2A, 2B, 3 | erledigt, je mit frischem Kontext |
| 4 | erledigt am 1.1.2027 |

> **Die Zweitprüfung fehlt.** Zu diesem Folgeaudit gibt es keinen Gemini-Bericht und keinen Pass 5. Alle Funde stammen nur von Claude. In Pass 4 wurden alle Funde mit P0 bis P2 nochmals am Code nachgelesen, das ersetzt keine zweite, unabhängige Prüfung.

## Pflicht-Output 1: End-to-End Funktions- und Prüfmatrix

32 Funde (FC-192 bis FC-223). Alles beruht auf dem Lesen des Codes, dazu einzelne Rechenfälle in einem kleinen Nachbau. Die App wurde nicht ausgeführt. Die vorhandenen Tests waren für diesen Stand grün (Lauf 626), sie wurden nicht neu gestartet. Pfade ab `app/src/main/java/ch/privat/budget/`. Beträge sind erfunden.

### Abdeckungs-Übersicht

Geprüft sind nur die Änderungen von `49d94b3` bis `4ace55c` und was direkt davon abhängt.

| Bereich | Geprüft |
|---|---|
| Seiten | Übersicht, Buchungen, Lohnmonat, Vermögen, Erfassen und Ändern, Bitpanda (neu), Sparkonto, Bitcoin, Sparziel, Mein Plan, Jahresübersicht, Sparprojektion, Auswertung, Anlass, Kategorien, Einstellungen, Ersteinrichtung, Sperre |
| Eingabefenster | «Bitpanda abgleichen» (neu) und die geänderten Fenster samt Rückfrage beim Schliessen |
| Zustand und Rechnen | `ui/BudgetViewModel.kt`, `ui/DueList.kt`, `ui/PayAccount.kt`, `ui/Privacy.kt`, die geänderten Bausteine in `util/` |
| Daten, Netz, Mitteilungen | `data/Backup.kt`, `data/Daos.kt`, `data/Entities.kt`, `data/PriceService.kt`, `data/FxService.kt`, `notify/` |
| Sprachen | neue und geänderte Texte in `util/Texts.kt`, `util/Lang.kt` |
| Nicht geprüft | unveränderter Code, Layout und Farben, grosse Schrift |

### Core-Journey-Matrix

| Journey | Start -> Schritte -> Ziel | Ergebnis | Fund-IDs |
|---|---|---|---|
| D1 Lohntag | «Fällig: An Bitpanda» buchen -> Frei, Lohnkonto, Bitpanda, «weggelegt» stimmen | Fehlerhaft, wenn vor dem Lohn gebucht, übersprungen, geändert oder von Hand ergänzt wird | FC-196, FC-197, FC-201, FC-204, FC-205, FC-207, FC-212 |
| D2 Bitcoin und Bitpanda | Kauf mit und ohne Guthaben -> Verkauf -> Auszahlen -> Abgleichen | Fehlerhaft: Das Guthaben kann unter 0 fallen | FC-192, FC-193, FC-194, FC-195, FC-199, FC-206, FC-214, FC-222, FC-223 |
| D3 Alte Daten | Dauerauftrag oder ältere Sicherung -> Umwandlung -> gleiche Kontostände | OK, aber nur am Code. Kein Test liest eine ältere Sicherung mit Dauerauftrag ein | keine |
| D4 Aufteilen und teilen | Zwei Kategorien, Kosten teilen -> Rückzahlung -> Summen | Teilweise: Randfälle bei Rundung, Meldung und Anteil 0 | FC-200, FC-202, FC-210 |
| D5 Löschen | Lohn, Fixkost, Kauf oder Einzahlung löschen -> wieder fällig -> «Rückgängig» | Teilweise: nur bei der Einzahlung an Bitpanda falsch | FC-198 |
| D6 Sperre | Mit offenem Fenster sperren -> entsperren -> weiterschreiben | OK am Code | keine |
| D7 Lohn-Kategorie | Umbenennen, ausblenden, wechseln -> frühere Lohnmonate bleiben | Teilweise: Ausblenden im laufenden Lohnmonat | FC-203 |
| D8 Suchen und auswerten | Suche, Filter, Auswertung -> gleiche Summen wie in den Listen | Teilweise: Summen stimmen, Suche auf Englisch und Spanisch nicht ganz | FC-213 |

Ausserhalb dieser Reisen: Projektion, Jahresübersicht und Mein Plan (FC-208, FC-209, FC-211), Anlass (FC-215), Texte (FC-216 bis FC-220).

### Explizit entkräftet

| ID | Fund | Grund |
|---|---|---|
| FC-221 | «Ohne Zahlung an» meint Buchungen ganz ohne Text | Den Namen hat Yannic am 31.12.2026 festgelegt (`docs/entscheidungen.md`, Umsetzung von Paket 8, «Begriffe»). Dass ohne «Zahlung an» nach «Wofür» gruppiert wird, passt zur Regel «eines der beiden genügt». |

### Sauber gelöst

- Das Guthaben bei Bitpanda wird der Reihe nach geführt; ein zu grosser Kauf geht mit dem Rest aufs Lohnkonto. «Auszahlen» in der Maske rechnet auch mit vorerfassten Bewegungen.
- Vermögen, Kopf, Aufteilung und Vermögenskurve zählen Bitpanda je genau einmal.
- Die Umwandlung alter Daten lässt die Summe aus Lohnkonto und Bitpanda gleich und läuft nur einmal.
- Bitcoin, die schon verkauft sind, lassen sich nicht durch Löschen oder Verkleinern eines Kaufs entfernen.
- Sicherung Format 4 enthält alle Felder, ältere Dateien bleiben lesbar.
- Buchungen, Suche, Auswertung und Anlässe: Kopf und Zeilen ergeben dieselben Summen.
- Lohnmonat am Monatsanfang (Lohntag 1 oder 2, Wochenende) rechnet richtig.
- Sperre liegt über offenen Fenstern, Eingetipptes bleibt.

### Blinde Flecken

| Was | Warum offen |
|---|---|
| Umwandlung des Dauerauftrags auf Yannics echten Daten | Nur am Handy prüfbar: Kontostände vor und nach dem Update vergleichen |
| FC-204 im Alltag | Hängt davon ab, welches Datum der gebuchte Lohn bekommt |
| Sperre, Vibration, Mitteilungen | Nur am Gerät prüfbar |
| Testlücken | Keine Tests für Löschen einer Einzahlung nach einer Auszahlung, «Ändern» bei der fälligen Einzahlung, die Liste der Bitpanda-Bewegungen |

## Pflicht-Output 2: Zahlen-, Listen- und Klartext-Formel-Spiegel

Die Zahlenbeispiele stehen im Anhang, Pass 2A, «Klartext-Formeln mit 4 Fällen».

### Kennzahlen

| Kennzahl | Klartext-Formel | 4-Fälle-Check (Leer / Normal / Extrem / Gegenbewegung) | Konsistenz über Screens | Fund-IDs |
|---|---|---|---|---|
| Guthaben bei Bitpanda | Startstand, dann nach Datum; am selben Tag Einzahlung, Verkauf, Kauf, Auszahlung. Ein Kauf nimmt höchstens, was da ist | OK / OK / OK / **Fehler: Löschen, Ändern, Nachtragen oder Abgleichen führt unter 0** | gleich | FC-192 bis FC-195 |
| Auszahlbar an einem Tag | Tiefster Stand ab diesem Tag, mindestens 0 | OK / OK / OK / OK | nur die Meldung sagt etwas anderes | FC-222 |
| Frei bis zum Lohn | Lohnkonto − offene Fixkosten − Reserviertes − Vorerfasstes − (offene Einzahlungen − was Käufe davon schon übernehmen) − (Sparziel − weggelegt, zwischen 0 und Sparziel) + erwartete Rückzahlungen, mindestens 0 | OK / OK / OK / **Fehler an der Monatsgrenze** | offene Einzahlungen anders als im Lohnmonat | FC-204 bis FC-207 |
| Bitcoin noch offen | Sparplan des Monats − Einzahlungen und direkt bezahlte Käufe, mindestens 0 | OK / OK / OK / **Fehler bei Überspringen, Teilbetrag, Zusatzeinzahlung** | **Verschieden** zu «Fällig» und Jahresübersicht | FC-196, FC-197, FC-205, FC-207 |
| Weggelegt | Einzahlungen − Auszahlungen + direkt bezahlte Käufe, plus Sparkonto und Sparziele | OK / OK / OK / OK | Abgleich zählt mit | FC-206, FC-212, FC-217 |
| Gespart, erwartet | Gespart + erwartete Einnahmen − offene Fixkosten − Budgetrest | OK / OK / OK / **Fehler bei ausgeblendeter Lohn-Kategorie** | alle Seiten gleich falsch | FC-203 |
| Lohnmonat eines Datums | Kalendermonat, ausser ab dem Lohntag des Folgemonats | OK / OK / OK / OK | gleich | FC-204, FC-212 |
| Anteil beim Aufteilen | %: jeder Teil abgerundet. CHF: nach den Beträgen, der erste bekommt den Rest | OK (Anteil 0) / OK / OK / **1 Rappen bei %** | Maske zeigt anderen Wert als gespeichert | FC-210, FC-202 |
| Projektion, «Heute» | Alle Konten samt Bitpanda | OK / **falsche Beschriftung** / OK / OK | verschieden zur Übersicht | FC-208 |
| Stand am Monatsende (Jahresübersicht) | Lohnkonto und Sparkonto, ohne Bitpanda | OK / **Bitpanda fehlt** / – / – | verschieden zu «Stand heute» | FC-209 |

### Listen

Alle: Datum absteigend, am selben Tag das zuletzt Erfasste oben.

| Liste | Filter, Gruppen, Summen | Urteil | Fund-IDs |
|---|---|---|---|
| Buchungen (Monat) und «Letzte Bewegungen» | Lohnkonto samt Bitpanda; Vorerfasstes oben, Summen ohne Überträge und Bitcoin; «Letzte» = 5 bis heute | richtig | – |
| Suche | Text und alle Filter zusammen; Kopf, Monat und Tag ergeben dasselbe | richtig, ausser übersetzte Notizen der App | FC-213 |
| Bewegungen bei Bitpanda | Überträge, Käufe nur mit dem Teil vom Guthaben, Verkäufe; Startstand + Zeilen = Stand | Summe richtig, Darstellung unklar | FC-214 |
| Auswertung | Kategorie: Lohnmonat oder Jahr bis heute; «Zahlung an» ohne Gross/klein; Kopf = Summe der Zeilen | richtig | – |
| Anlass, Teillisten, Bitcoin-Käufe | Summen aus den sichtbaren Zeilen | richtig | FC-215 (Eingabe) |

### Vorzeichen und Farben

Überträge und Bitcoin über Bitpanda sind grau, Käufe und Verkäufe ohne Vorzeichen, grün ist nur eine Einnahme. Im geprüften Bereich kein Verstoss gefunden.

## Pflicht-Output 3: Priorisiertes Funktions-, Logik- und Wording-Backlog

**So sind die Prioritäten vergeben:** P0 heisst, eine Hauptzahl ist in einem alltäglichen Ablauf ohne Hinweis falsch, oder etwas geht ohne Rückweg verloren. Gegenüber «Prio vorläufig» im Anhang sind drei Funde tiefer gestuft: FC-193 auf P1 (braucht eine Auszahlung und einen nachgetragenen Kauf), FC-203 auf P2 (die Lohn-Kategorie wird kaum je ausgeblendet), FC-216 auf P2 (ein fehlendes Wort in EN und ES).

**Nachgeprüft in Pass 4:** alle P0 bis P2 sowie FC-201, 202, 209, 210, 211, 221, 222, 223 an der genannten Stelle. FC-200, 213, 214, 215 sind aus den Pässen übernommen.

**Verteilung:** P0 1, P1 6, P2 13, P3 11, zusammen 31 Punkte. Entkräftet: 1. Zusammen 32 Funde.

FC-192 bis FC-194 haben dieselbe Ursache und gehören in eine gemeinsame Prüfung.

### P0: sofort beheben (1)

| ID | Prio | Nachweis | Kategorie | Wo (Screen & Datei) | Heute | Soll | Aufwand |
|---|---|---|---|---|---|---|---|
| FC-192 | P0 | [Belegt] | Zahlen | Bitpanda, Buchungen, Maske «Übertrag»; `ui/BudgetViewModel.kt` `deleteTransfer` | Einzahlung löschen oder verkleinern: Bitpanda fällt unter 0, z. B. auf -400 | Nie unter 0; Meldung, und alles bleibt, wie es war | Mittel |

### P1: wichtig (6)

| ID | Prio | Nachweis | Kategorie | Wo (Screen & Datei) | Heute | Soll | Aufwand |
|---|---|---|---|---|---|---|---|
| FC-193 | P1 | [Belegt] | Zahlen | Maske «Bitcoin»; `util/BitpandaAccount.kt` `run` | Nachgetragener Kauf vor einer Auszahlung: Bitpanda fällt unter 0 | Den Rest zahlt das Lohnkonto oder die App lehnt ab (Frage 1) | Mittel |
| FC-194 | P1 | [Belegt] | Zahlen | Buchungen, Bitcoin; `deleteBtc`, `saveBtc` | Verkauf löschen nach dem Auszahlen: Bitpanda fällt unter 0 | Wie FC-192 | Klein |
| FC-195 | P1 | [Belegt] | Verdrahtung | «Bitpanda abgleichen»; `ui/screens/BitpandaScreen.kt` | «-100» zeigt «Ungültiger Betrag», «Speichern» bucht trotzdem | Unter 0 bucht nichts | Klein |
| FC-196 | P1 | [Belegt] | Sync | Jahresübersicht, laufender Monat; `ui/screens/YearScreen.kt` | «Noch offen» kennt die Einzahlung an Bitpanda nicht | Dasselbe offen wie im Lohnmonat und bei den Kontoständen | Mittel |
| FC-204 | P1 | [Belegt] | Zahlen | «Fällig»; `handleDue` | Einzahlung vor dem Lohn gebucht, Lohn trägt ein späteres Datum: zählt zum Vormonat, «Frei» falsch | Gehört immer zum Monat ihres Termins | Mittel |
| FC-205 | P1 | [Belegt] | Zahlen | Lohnmonat, Jahresübersicht; `util/YearPlan.kt` `rest` | Zusatzeinzahlung verkleinert den Plan, «Fällig» und «Frei» nicht | Überall dasselbe offen | Mittel |

### P2: Verbesserungen (13)

| ID | Prio | Nachweis | Kategorie | Wo (Screen & Datei) | Heute | Soll | Aufwand |
|---|---|---|---|---|---|---|---|
| FC-197 | P2 | [Belegt] | Zahlen | Lohnmonat, Jahresübersicht; `YearPlan.rest` | Übersprungene oder kleiner gebuchte Einzahlung wird weiter eingeplant | Erledigter Termin ist erledigt | Klein |
| FC-198 | P2 | [Belegt] | Verdrahtung | Einzahlung löschen; `ui/DueList.kt` `reopenBitpanda` | «Wieder fällig» hängt an irgendeiner Einzahlung um den Lohntag | Nur die, die den Termin erledigt hat | Mittel |
| FC-199 | P2 | [Belegt] | Daten | «Abgleich Bitpanda»; `bookDifference` | Eine der zwei Zeilen gelöscht: Lohnkonto verschoben (Sparkonto gleich) | Beide zusammen | Mittel |
| FC-203 | P2 | [Belegt] | Zahlen | Übersicht, Lohnmonat; `YearPlan.openIncome` | Lohn-Kategorie ausgeblendet: gebuchter Lohn wird nochmals erwartet | Es gilt die Kategorie vom Buchungstag | Klein |
| FC-206 | P2 | [Belegt] | Zahlen | «Bitpanda abgleichen» | Abgleich ändert «Frei», «weggelegt» und den offenen Sparplan | Ändert nichts davon (Frage 2) | Mittel |
| FC-207 | P2 | [Belegt] | Zahlen | Lohnmonat, Jahresübersicht | Offene Einzahlung eines früheren Monats fehlt im Plan | Alles Fällige geht ab | Klein |
| FC-208 | P2 | [Belegt] | Zahlen | Sparprojektion | «Lohnkonto» enthält das Guthaben bei Bitpanda | «Konten» oder Guthaben beim Bitcoin | Klein |
| FC-212 | P2 | [Belegt] | Daten | «Fällig», «Ändern»; `ui/screens/EditBookingScreen.kt` | Schlägt den Lohntag vor, die Einzahlung kann im Vormonat landen | Gleiches Datum wie «Buchen» | Klein |
| FC-216 | P2 | [Belegt] | Wording | Jahresübersicht, Kopf | EN und ES: «Saved so far 2027» ohne «in» | Eigener Schlüssel | Klein |
| FC-217 | P2 | [Belegt] | Wording | Sparziel-Fenster, «So wird gerechnet» | «Bitcoin-Käufe zählen als gespart» stimmt nicht mehr | Nennt die Einzahlung | Klein |
| FC-218 | P2 | [Belegt] | Wording | Lohnmonat, Zeile «Bitcoin» | Enthält Geld, das noch bei Bitpanda liegt | «Bitcoin und Bitpanda» | Klein |
| FC-219 | P2 | [Belegt] | Wording | Vermögen, Sparziele | «eingelöst» und «Abgeschlossen» für dasselbe | «abgeschlossen» | Klein |
| FC-220 | P2 | [Belegt] | Wording | Spanisch, mehrere Stellen | Alte Namen für Jahresübersicht und Rückblick | «Panorama del año», «Repaso» | Klein |

### P3: Feinschliff (11)

| ID | Prio | Nachweis | Kategorie | Wo (Screen & Datei) | Heute | Soll | Aufwand |
|---|---|---|---|---|---|---|---|
| FC-200 | P3 | [Belegt] | Zahlen | Aufteilen beim Bearbeiten; `saveBooking` | Budgetmeldung kann den alten Betrag doppelt zählen | Nie doppelt | Klein |
| FC-201 | P3 | [Belegt] | Verdrahtung | «Fällig», «Ändern» | Auf «Von Bitpanda» gestellt gilt die Einzahlung als erledigt | Richtung fest oder nicht abhaken | Klein |
| FC-202 | P3 | [Belegt] | Zahlen | «Mein Anteil»; `util/Share.kt` | «CHF 0» wird in Prozent zu 1 | 0 bleibt 0 | Klein |
| FC-209 | P3 | [Belegt] | Zahlen | Jahresübersicht, vergangene Monate | Bitpanda fehlt beim «Stand am» | Dieselben Konten wie heute | Klein |
| FC-210 | P3 | [Belegt] | Zahlen | Aufteilen mit % | 1 Rappen weniger gespeichert als angezeigt | Summe wie angezeigt | Klein |
| FC-211 | P3 | [Belegt] | Zahlen | Mein Plan | Sparplan mit späterem Beginn steht schon als Abzug | Vorher 0 oder Beginn nennen | Klein |
| FC-213 | P3 | [Belegt] | Listen | Suche, EN und ES | Notizen der App nur deutsch auffindbar | Auch der angezeigte Text | Klein |
| FC-214 | P3 | [Belegt] | Semantik | Seite Bitpanda | Teilbezahlter Kauf ohne ganzen Betrag | Klein «von 500.00» | Klein |
| FC-215 | P3 | [Belegt] | Verdrahtung | Fenster «Anlass» | Budget «0»: «Speichern» tut nichts, ohne Grund | Fehler am Feld oder wie leer | Klein |
| FC-222 | P3 | [Belegt] | Wording | Maske «Übertrag» | «Bei Bitpanda sind nur CHF 0.00», obwohl Guthaben da ist | Sagt, was auszahlbar ist | Klein |
| FC-223 | P3 | [Belegt] | Wording | Seite Bitpanda | «Auszahlen», beim Sparkonto «Abheben» | Ein Wort (Frage 4) | Klein |

## Pflicht-Output 4: Terminologie- und Wording-Korrekturtabelle

EN ist britisches Englisch, ES mexikanisches Spanisch mit «tú».

| ID | Wo (Screen & Datei/Key) | Aktuelles Wording | Problem / Abweichung zum Code | Exakter Textvorschlag (DE + weitere Sprachen) |
|---|---|---|---|---|
| FC-214 | Seite Bitpanda, `BitpandaScreen.kt` | nur «-300.00» | ganzer Kaufbetrag fehlt | DE «von {0}» · EN «of {0}» · ES «de {0}» (Zeile besteht schon) |
| FC-216 | Jahresübersicht, `YearScreen.kt` | «Bisher gespart {0}» | in EN und ES fehlt «in» | Neuer Schlüssel für das Jahr: DE «Bisher gespart im Jahr {0}» · EN «Saved so far in {0}» · ES «Ahorrado hasta hoy en {0}» |
| FC-217 | Sparziel-Fenster, `PlanScreen.kt` | «… Bitcoin-Käufe zählen als gespart.» | gezählt wird die Einzahlung | DE «Quote: wächst mit den Einnahmen. Betrag: bleibt fix. Was an Bitpanda geht, zählt als gespart.» · EN «Rate: grows with your income. Amount: stays fixed. Money sent to Bitpanda counts as saved.» · ES «Tasa: crece con tus ingresos. Monto: queda fijo. Lo que envías a Bitpanda cuenta como ahorro.» |
| FC-217 | Jahresübersicht, «So wird gerechnet», letzte Zeile | «Bitcoin: Käufe zählen als gespart, mit Sparkonto als Teil des Sparziels.» | ebenso; muss auch ohne Konto Bitpanda stimmen | DE «Bitcoin: Was vom Lohnkonto an Bitpanda oder in Käufe geht, zählt als gespart, mit Sparkonto als Teil des Sparziels.» · EN «Bitcoin: money from the current account to Bitpanda or into purchases counts as saved; with a savings account, as part of the savings goal.» · ES «Bitcoin: lo que sale de la cuenta de nómina a Bitpanda o a compras cuenta como ahorro; con cuenta de ahorro, como parte de la meta.» |
| FC-218 | Lohnmonat, `SavingsScreen.kt` | «Bitcoin» | Zeile enthält Bitpanda | Mit Konto Bitpanda: DE «Bitcoin und Bitpanda» · EN «Bitcoin and Bitpanda» · ES «Bitcoin y Bitpanda» |
| FC-219 | Vermögen, `Goals.kt` | «{0} eingelöst» | überall sonst «Abgeschlossen» | DE «{0} abgeschlossen» · EN «{0} closed» · ES «{0} cerradas» |
| FC-220 | `Texts.kt`, «In der Jahresübersicht zeigen» | «Ver en el resumen del año» | alter Name | ES «Ver en el panorama del año» |
| FC-220 | `Texts.kt`, Erklärung in Mein Plan | «el resumen del año» | alter Name | ES «el panorama del año», Rest unverändert |
| FC-220 | `Texts.kt`, Mitteilung Rückblick | «Tu resumen del mes está listo.» | alter Name | ES «Tu repaso del mes está listo.» |
| FC-220 | `Texts.kt`, Einstellung Mitteilungen | «… y resumen del mes» | alter Name | ES «Día de pago, compra de Bitcoin, pagos pendientes y repaso del mes» |
| FC-222 | Maske «Übertrag», `EditBookingScreen.kt` | «Bei Bitpanda sind nur {0}» | genannt wird das Auszahlbare, nicht das Guthaben | DE «Auszahlbar an diesem Tag: {0}» · EN «Available to withdraw on this day: {0}» · ES «Disponible para retirar ese día: {0}» |
| FC-223 | Seite Bitpanda, `BitpandaScreen.kt` | «Auszahlen» | Sparkonto sagt «Abheben» | DE «Abheben» · EN «Withdraw» · ES «Retirar» |

## Pflicht-Output 5: Produkt- und Logik-Fragen

Dass Bitpanda nie unter 0 fallen darf, ist entschieden. Offen ist:

1. **Nachgetragener Kauf (FC-193):** Du hast alles von Bitpanda abgehoben und trägst danach einen älteren Bitcoin-Kauf nach. Soll das Lohnkonto ihn bezahlen oder die App ihn ablehnen? *Empfehlung: Das Lohnkonto zahlt, was bei Bitpanda schon für das Abheben gebraucht wurde.*
2. **Abgleich bei Bitpanda (FC-206):** Du gleichst 50 Gebühren ab. Soll «weggelegt» fürs Sparziel dadurch um 50 sinken? *Empfehlung: nein, ein Abgleich ändert weder «weggelegt» noch «Frei».*
3. **Zusätzliche Einzahlung (FC-205):** Der Dauerauftrag von 500 steht noch unter «Fällig», und du zahlst von Hand 200 ein. Kommen die 200 dazu oder sind sie ein Teil der 500? *Empfehlung: Sie kommen dazu, die 500 bleiben offen.*
4. **Ein Wort fürs Zurückholen (FC-223):** «Abheben» oder «Auszahlen» bei Bitpanda und Sparkonto? *Empfehlung: «Abheben».*
5. **Abgleich-Zeilen (FC-199):** Ein Abgleich legt eine Buchung und einen Übertrag an. Soll das Löschen der einen die andere mitnehmen, auch beim Sparkonto? *Empfehlung: ja.*

## ID-Prüfung per Skript

```text
Rohfunde im Anhang: 32 | lückenlos FC-192 bis FC-223: True
Backlog-Punkte: 31 | P0 1, P1 6, P2 13, P3 11
Explizit entkräftet: 1 | FC-221
Weder im Backlog noch entkräftet: keine
In beiden: keine
Doppelt im Backlog: keine
Erfundene IDs vor dem Anhang: keine
Anhang wortgleich mit dem Stand vor Pass 4: True
Steckbrief-Block unverändert: True
Eszett im neuen Text: 0
```


## Anhang: Rohfunde Pass 0–3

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

## Pass 2A – Zahlen, Formeln, Kappungen

Geprüft ist der Diff `49d94b3..4ace55c -- app` samt direkt Abhängigem, durch Lesen des Codes; einzelne Rechenfälle mit einem kleinen Nachbau in Python (Guthaben-Rechnung, Lohnmonat, Aufteilen). Nichts gebaut oder in der App ausgeführt. Pfade ab `app/src/main/java/ch/privat/budget/`. Beträge sind erfunden. Funde aus Pass 1 sind nicht wiederholt.

#### FC-203 – Lohn-Kategorie im Lohnmonat ausgeblendet: Der gebuchte Lohn wird nochmals erwartet

- **Nachweis:** [Belegt] · **Prio vorläufig:** P1 · **Kategorie:** Zahlen
- **Wo:** Übersicht («… gespart erwartet»), Lohnmonat, Jahresübersicht, `util/YearPlan.kt:194` `openIncome`, `ui/BudgetViewModel.kt:1321` `changingCategories`
- **Zitat:** `income.filter { if (plan.salaryCategoryId == null) bonusCat == null || it.categoryId != bonusCat else it.categoryId == plan.salaryCategoryId }.sumOf { it.counted },`
- **Heute:** Beim Ausblenden merkt sich die App, dass die alte Kategorie bis heute galt. `salaryDates()` beachtet das, `openIncome` kennt aber nur die neueste Kategorie. Beispiel: Lohn 5'000 am 22. in «Lohn» gebucht, am 28. «Lohn» ausgeblendet: Im Lohnmonat steht wieder «Lohn, noch offen 5'000», «Gespart, erwartet» und das erwartete Lohnkonto sind um 5'000 zu hoch.
- **Soll:** Ein gebuchter Lohn zählt in der Kategorie, die an seinem Tag galt (wie bei `salaryDates()`).
- **Bekannt:** FM-27Q1-119, für diese Rechnung nicht umgesetzt.

#### FC-204 – Einzahlung an Bitpanda vor dem Lohn gebucht, Lohn trägt ein späteres Datum: Sie zählt zum Vormonat

- **Nachweis:** [Belegt] · **Prio vorläufig:** P1 · **Kategorie:** Zahlen
- **Wo:** «Fällig: An Bitpanda», «Frei bis zum Lohn», Lohnmonat, `ui/BudgetViewModel.kt:1148` `handleDue`
- **Zitat:** `val date = maxOf(item.date, minOf(state.value.pay.start(month), LocalDate.now()))`
- **Heute:** Das Datum der Einzahlung wird nur angepasst, wenn der Lohn beim Buchen schon erfasst ist. Beispiel: Lohntag 25., Einzahlung 500 am 25.11. gebucht, der Lohn kommt am 26.11. Der Lohnmonat November beginnt dann am 26., die 500 liegen im Oktober. Bei Sparziel 1'000 zieht «Frei» 1'000 statt 500 ab (500 zu wenig, das Geld ist schon weg), der Lohnmonat plant die 500 nochmals ein, und das erwartete Lohnkonto ist 500 zu tief. Der Oktober zeigt 1'000 statt 500 weggelegt.
- **Soll:** Die Einzahlung gehört zum Monat ihres Termins, egal in welcher Reihenfolge Lohn und Einzahlung gebucht werden.
- **Bekannt:** FM-27Q1-099, nur für die Reihenfolge «zuerst Lohn» gelöst.

#### FC-205 – Zusätzliche Einzahlung verkleinert den geplanten Sparplan, «Fällig» und «Frei» aber nicht

- **Nachweis:** [Belegt] · **Prio vorläufig:** P1 · **Kategorie:** Zahlen
- **Wo:** Lohnmonat und Jahresübersicht gegenüber Übersicht, `util/YearPlan.kt:224` `rest`, `ui/DueList.kt:201` `alreadyRecorded`
- **Zitat:** `val bought = inRange.filter { it.btc && !it.sale }.sumOf { it.amount }`
- **Heute:** Für den Plan zählt jede Einzahlung des Monats als Teil des Sparplans, für «Fällig» nur eine mit genau dem Betrag. Beispiel: Sparplan 500 noch fällig, dazu 200 von Hand eingezahlt: «Fällig» und «Frei» rechnen weiter mit 500 (zusammen 700), Lohnmonat und Jahresübersicht nur noch mit 300 (zusammen 500). Das erwartete Lohnkonto ist 200 zu hoch und fällt nach dem Buchen.
- **Soll:** Alle Stellen sehen dasselbe als offen. Eine zusätzliche Einzahlung lässt den Dauerauftrag ganz stehen.

#### FC-206 – «Bitpanda abgleichen» zählt als Einzahlung bzw. Auszahlung

- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Seite Bitpanda, danach «Frei», «… weggelegt», Lohnmonat, `ui/BudgetViewModel.kt:1735` `bookDifference`
- **Zitat:** `val transfer = if (savings || bitpanda) insertTransfer(diff > 0, amount + short, today, note, bitpanda) ?: return@launch else null`
- **Heute:** Der Hilfsübertrag wirkt wie ein echter. Beispiel 1: Sparziel 500 ist mit der Einzahlung erreicht, dann 50 Gebühren abgeglichen: Das Lohnkonto bleibt gleich, «weggelegt» sinkt auf 450 und «Frei» um 50. Beispiel 2: Sparplan 500 noch fällig, 50 Gutschrift abgeglichen: Der Plan erwartet nur noch 450, «Fällig» weiter 500.
- **Soll:** Ein Abgleich ändert weder «Frei» noch den offenen Sparplan. Ob er beim Sparziel mitzählen soll, ist ein Entscheid.
- **Bekannt:** nein. Verwandt mit FC-199 (andere Ursache: dort das Löschen).

#### FC-207 – Nicht gebuchte Einzahlung eines früheren Monats fehlt in Lohnmonat und Jahresübersicht

- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Karte «Lohnkonto» im Lohnmonat und Jahresübersicht gegenüber «Frei bis zum Lohn», `ui/BudgetViewModel.kt:2313`, `util/YearPlan.kt:233`
- **Zitat:** `val (older, current) = openBitpanda.partition { it.month < period }`
- **Heute:** «Frei» zieht alle offenen Einzahlungen ab, der Plan nur die des laufenden Monats. Beispiel: September und Oktober je 500 offen: «Frei» rechnet mit -1'000, «Am 21. erwartet» nur mit -500. Überfällige Fixkosten rechnet der Plan dagegen mit (`overdue`).
- **Soll:** Alles, was unter «Fällig» offen ist, geht auch im Plan noch ab.

#### FC-208 – Sparprojektion: «Lohnkonto» enthält das Guthaben bei Bitpanda

- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Zahlen
- **Wo:** Sparprojektion, Werte über dem Verlauf, `ui/BudgetViewModel.kt:935`, `ui/screens/ProjectionScreen.kt:162`
- **Zitat:** `cashLabel = if (state.savings != null) tr("Konten") else tr("Lohnkonto")) }`
- **Heute:** Der Wert ist `cashTotal` (samt Bitpanda). Beispiel ohne Sparkonto: Lohnkonto 3'000, Bitpanda 500: Übersicht «Lohnkonto 3'000», Projektion «Heute, Lohnkonto 3'500».
- **Soll:** Mit Guthaben bei Bitpanda heisst es «Konten», oder das Guthaben steht beim Bitcoin wie in der Jahresübersicht.

#### FC-209 – Jahresübersicht: Vergangene Monate nennen Bitpanda nicht

- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Jahresübersicht, aufgeklappter Monat, `ui/screens/YearScreen.kt:162`
- **Zitat:** `state.savings?.let { s -> tr("Sparkonto") to s.openingBalance - state.transfers.filter { it.date <= end }.sumOf { it.signed } },`
- **Heute:** «Stand heute» zeigt Lohnkonto, Sparkonto und Bitpanda, «Stand am …» nur die ersten zwei. Beispiel: 500 am Monatsende bei Bitpanda: Sie fehlen beim Lohnkonto und stehen nirgends.
- **Soll:** Dieselben Konten wie beim heutigen Stand.

#### FC-210 – Aufteilen mit Anteil in %: Gespeichert ist 1 Rappen weniger als angezeigt

- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Maske «Ausgabe», «Kosten teilen» mit zweiter Kategorie, `ui/BudgetViewModel.kt:1857`
- **Zitat:** `val splitPct = sharePct.takeIf { expense && shareAmount == null }`
- **Heute:** Jeder Teil wird für sich abgerundet. Beispiel: 60.05 und 39.95, Anteil 50 %: Die Maske zeigt «Mein Anteil 50.00», gespeichert sind 30.02 + 19.97 = 49.99.
- **Soll:** Die zwei Anteile ergeben zusammen den angezeigten (wie beim festen Betrag in CHF).

#### FC-211 – Sparplan mit Beginn in der Zukunft: Mein Plan nennt ihn schon als Abzug

- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Zahlen
- **Wo:** Mein Plan, unter «gespart pro Monat», `ui/BudgetViewModel.kt:901`, `ui/screens/PlanScreen.kt:99`
- **Zitat:** `btcPerMonth = ch.privat.budget.util.AmountSteps.at(btcEarlier, now)?.amount ?: btcPerMonth,`
- **Heute:** Der Beginn (`btcFirst`) wird hier nicht beachtet. Beispiel: Sparplan 500 ab März, im Januar steht «Davon gehen 500 in den Bitcoin-Sparplan», «Noch zu verteilen» rechnet dagegen mit 0.
- **Soll:** Vor dem Beginn 0, oder der Text nennt den Beginn.

### Klartext-Formeln mit 4 Fällen

#### F1 Guthaben bei Bitpanda (`BitpandaAccount.run`, `Result.free`)

**Formel:** Startstand, dann nach Datum und am selben Tag in der Reihenfolge Einzahlung, Verkauf, Kauf, Auszahlung. Ein Kauf nimmt `min(Betrag, max(Guthaben, 0))`, den Rest zahlt das Lohnkonto. Auszahlbar am Tag X = tiefster Stand ab X, nie unter 0.

| Fall | Eingabe | Ergebnis | Urteil |
|---|---|---|---|
| A leer | keine Bewegung | 0, auszahlbar 0 | richtig |
| B normal | +500, Kauf 200, Verkauf 100, -300 | 100, Kauf ganz vom Guthaben | richtig |
| C zu grosser Kauf | +500, Kauf 700.55 | Guthaben 0, Lohnkonto 200.55 | richtig |
| D selber Tag, Gegenbewegung | +500 und Kauf 300 am selben Tag, am Folgetag -200 | 0, Einzahlung zählt vor dem Kauf | richtig; Gegenbewegungen durch Löschen: FC-192 bis 194 |

#### F2 «Frei bis zum Lohn», neue Posten (`FreeToSpend.compute`, `bitpandaCost`)

**Formel:** Lohnkonto - offene Fixkosten - Reserviertes - Vorerfasstes - (offene Einzahlungen - Teil der Käufe, den sie übernehmen) - `begrenzt(Sparziel - weggelegt, 0, Sparziel)` + erwartete Rückzahlung; Anzeige nie unter 0.

| Fall | Eingabe (Lohnkonto 3'000) | Ergebnis | Urteil |
|---|---|---|---|
| A leer | kein Sparplan, kein Sparziel | 3'000 | richtig |
| B normal | Einzahlung 500 fällig, Sparziel 800 | 3'000 - 500 - 300 = 2'200 | richtig |
| C über dem Ziel | 1'500 eingezahlt (Lohnkonto 1'500), Sparziel 800 | fehlt 0, frei 1'500 | richtig, kein Bonus |
| D Kauf vor dem Buchen | Einzahlung 500 fällig, Kauf 200 schon vom Lohnkonto (2'800) | 2'800 - 300 = 2'500 | richtig; Monatsgrenze: FC-204 |

#### F3 «Bitcoin noch offen» und «weggelegt» (`YearPlan.rest`, `setAsideIn`)

**Formel:** offen = `max(0, Sparplan des Monats - Einzahlungen und direkt bezahlte Käufe im Lohnmonat)`; Auszahlungen zählen hier nicht. Weggelegt = Einzahlungen - Auszahlungen + direkt bezahlte Käufe, plus Sparkonto und Sparziele.

| Fall | Eingabe (Sparplan 500) | offen / weggelegt Bitcoin | Urteil |
|---|---|---|---|
| A leer | nichts gebucht | 500 / 0 | richtig |
| B normal | 500 eingezahlt | 0 / 500 | richtig |
| C mehr | 800 eingezahlt | 0 / 800 | richtig |
| D zurück | 500 ein, 500 aus | 0 / 0 | vertretbar (Dauerauftrag ist ausgeführt); übersprungen: FC-197, Teilbetrag von Hand: FC-205 |

#### F4 Lohnmonat am Monatsanfang (`Recurring.salaryMonth`, `PayPeriods.of`)

**Formel:** Lohnmonat = Kalendermonat des Datums, ausser der Tag liegt am oder nach dem Lohntag des Folgemonats (Wochenende auf Freitag davor).

| Fall | Eingabe | Ergebnis | Urteil |
|---|---|---|---|
| A ohne Lohn | kein Lohntag | Kalendermonat | richtig |
| B normal | Lohntag 25., 25.11.2026 | November | richtig |
| C Wochenende | Lohntag 1., 30.10.2026 (1.11. ist Sonntag) | November | richtig |
| D Grenze | Lohntag 1., 29.10.2026; Lohntag 1., 31.12.2026 | Oktober; Dezember (Feiertage zählen bewusst nicht) | richtig |

#### F5 Anteil beim Aufteilen (`Share.own`, `saveBooking`)

**Formel:** %: jeder Teil `Betrag × % / 100`, abgerundet. CHF: Anteil des zweiten Teils = `Anteil × zweiter / Gesamt`, abgerundet, der erste bekommt den Rest.

| Fall | Eingabe | Ergebnis | Urteil |
|---|---|---|---|
| A Anteil 0 | 60 + 40, 0 % oder CHF 0 | 0 + 0 | richtig (Feld beim Umschalten: FC-202) |
| B normal | 60 + 40, CHF 50 | 30 + 20 | richtig (von Yannic bestätigt) |
| C gross, 99 % | 1'000'000'000 + 0.01 | 990'000'000, kein Überlauf | richtig |
| D Rundung | 60.05 + 39.95, 50 % | 49.99 statt 50.00 | FC-210 |

### Geprüft: kein Fund

- Gesamtvermögen, Kopf unter Vermögen, Aufteilung und Vermögenskurve rechnen Bitpanda je einmal mit (`cashTotal`, `moneySigned`); Überträge ändern das Vermögen nicht.
- «Gespart» auf Übersicht, Lohnmonat und Jahresübersicht: gleiche Einnahmen, Ausgaben, Fixkosten und Budgets; Bitcoin und Überträge ändern es nicht (Ausnahme FC-203 trifft alle gleich).
- Karte «Lohnkonto» und «Erwartet am» der Jahresübersicht: Überträge, Auszahlungen, Verkäufe und teilweise vom Guthaben bezahlte Käufe werden auf beiden Wegen gleich behandelt.
- `FreeToSpend.nextPayday` und `openSalaryMonths` bei Lohntag 1/2 und am Wochenende; Sparziel nach Rückzug auf höchstens das Ziel gekappt (`coerceIn`), in `wantedTransfer` ebenso.
- Bitcoin-Bestand pro Tag (`Btc.free`, `Btc.missing`): Startbestand zuerst, Käufe vor Verkäufen am selben Tag, spätere Verkäufe reservieren Menge.
- Prozent beim Bitcoin-Gewinn (`changeTenths`): kaufmännisch gerundet, bei 0 investiert keine Teilung durch 0.
- Sparplan «Betrag ab Monat»: erster Monat auch bei Zahltag im Vormonat richtig (`firstMonth`), frühere Monate behalten ihren Betrag.
- `BudgetPlan.otherUnit` (Monat/Jahr umrechnen), obere Grenzen für Beträge und Bitcoin.
- Umwandlung alter Daten: Lohnkonto und Bitpanda verteilen sich nach Zeitfolge, die Summe bleibt (Pass 1).

### Nicht beurteilbar

- Verhalten auf echten Daten, vor allem FC-204 (hängt davon ab, welches Datum der Lohn bekommt).

Nächste freie ID: **FC-212**.

## Pass 2B – Listen, Semantik, CRUD, Eingaben, Sicherung

Geprüft ist der Diff `49d94b3..4ace55c -- app` samt direkt Abhängigem, durch Lesen des Codes (nichts gebaut oder ausgeführt). Pfade ab `app/src/main/java/ch/privat/budget/`. Beträge sind erfunden. Funde aus Pass 1 und 2A sind nicht wiederholt.

#### FC-212 – Fällige Einzahlung über «Ändern» gebucht: Sie bekommt den Lohntag und kann im Vormonat landen

- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** CRUD
- **Wo:** «Fällig: An Bitpanda», «Ändern», `ui/screens/EditBookingScreen.kt:241`
- **Zitat:** `vm.prefill?.let { p -> amountText = Money.format(p.amount, withCurrency = false); dateEpoch = p.date.toEpochDay() }`
- **Heute:** «Buchen» schiebt das Datum auf den Beginn des Lohnmonats, wenn der Lohn erst nach dem Lohntag gebucht ist (`handleDue`). «Ändern» füllt stur den Lohntag ein. Beispiel: Lohntag 25., Lohn am 26. gebucht, «Ändern» (Betrag 400 statt 500), «Speichern»: Die Einzahlung steht am 25. und zählt zum Vormonat. Der Termin gilt trotzdem als erledigt.
- **Soll:** «Ändern» schlägt dasselbe Datum vor, das «Buchen» verwenden würde.
- **Bekannt:** FM-27Q1-099, für diesen Weg nicht umgesetzt. Verwandt mit FC-204 (dort Buchen vor dem Lohn).

#### FC-213 – Englisch und Spanisch: Die Suche findet die Notizen der App nicht so, wie sie dastehen

- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Listen
- **Wo:** Buchungen, Suche, `ui/screens/BookingsScreen.kt:69` `matchesQuery`
- **Zitat:** `if (e.title.lowercase().contains(q) || own(e.title).lowercase().contains(q) || e.note.lowercase().contains(q)) return true`
- **Heute:** «Abgleich», «Abgleich Sparkonto», «Abgleich Bitpanda» und «Rücklagen Sparziele» werden deutsch gespeichert und übersetzt angezeigt (`BookingName.shown`). Gesucht wird nur im deutschen Text. Wer auf Englisch oder Spanisch das Wort eintippt, das er liest, bekommt «Nichts gefunden».
- **Soll:** Die Suche findet auch den angezeigten Text.

#### FC-214 – Seite Bitpanda: Teilweise vom Guthaben bezahlter Kauf zeigt nur den Teil, ohne Hinweis

- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Semantik
- **Wo:** Seite Bitpanda, «Bewegungen», `ui/screens/BitpandaScreen.kt:41` `bitpandaStatement`
- **Zitat:** `state.entries.filter { it.type == EntryType.BTC && it.byBitpanda > 0 }.map { it.copy(amount = it.byBitpanda, byBitpanda = 0) }).sortedWith(newestFirst)`
- **Heute:** Kauf für 500, Guthaben 300: Die Zeile heisst «Bitcoin-Kauf», zeigt «-300.00» neben der ganzen Bitcoin-Menge der 500 und nennt die 500 nirgends. Wegwischen löscht den ganzen Kauf.
- **Soll:** Wie bei anderen Teilbeträgen steht klein «von 500.00» darunter.

#### FC-215 – Anlass mit Budget «0»: «Speichern» tut nichts und sagt nicht warum

- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Eingabe
- **Wo:** Fenster «Anlass», `ui/screens/OccasionScreens.kt:69` und `:97` `OccasionSheet`
- **Zitat:** `val budgetOk = budgetText.isBlank() || budget != null`
- **Heute:** «0» ist kein gültiges Budget, das Feld zeigt aber keinen Fehler (0 gilt dort als Betrag). «Speichern» vibriert nur, das Fenster bleibt stehen.
- **Soll:** Fehler am Feld, oder 0 zählt wie leer.

### Klartext-Regeln der geänderten Listen

Für alle gilt `newestFirst`: Datum absteigend, am selben Tag Erfassungszeit, dann Nummer. Aufsteigend sortierte Blöcke («Vorerfasst») behalten am selben Tag «zuletzt Erfasstes oben».

| Liste | Filter | Sortierung / Gruppen | Zähler und Summen | Urteil |
|---|---|---|---|---|
| Buchungen, Monat | Buchungen, Bitcoin und Überträge des Lohnkontos samt Bitpanda im Kalendermonat; Seite nach dem laufenden Monat: alles Spätere | Vorerfasstes oben (aufsteigend), dann Tage absteigend | Tag und «Vorerfasst» ohne Überträge und Bitcoin | richtig |
| Suche | wie oben über alle Monate, Suchtext UND Art, Zeitraum, Kategorie, Betrag; Rückerstattung auch bei der entlasteten Kategorie | Monats- und Tagestrenner | Kopf, Monat, Tag rechnen mit `sumOf` und ergeben zusammen den Kopf; Anzahl zählt auch Überträge | richtig, ausser FC-213 |
| Letzte Bewegungen | wie Buchungen, Datum bis heute, erste 5 | `newestFirst` | keine | richtig |
| Bewegungen Bitpanda | alle Überträge gedreht, Käufe nur mit dem Teil vom Guthaben (0 = fehlt), Verkäufe über Bitpanda | `newestFirst`, Vorerfasstes oben markiert | Startstand + Zeilen bis heute = «Stand heute»; Rest = «Vorerfasst» | richtig, Darstellung FC-214 |
| Bitcoin-Käufe | alle Käufe und Verkäufe | `newestFirst` | Bestand | richtig |
| Auswertung Kategorie | Monat = Lohnmonat samt Vorerfasstem; Jahr bis heute | Betrag absteigend, Rückerstattungen ohne Kategorie als eigene Zeile | Kopf = Summe der Zeilen; Antippen zeigt dieselben Buchungen | richtig |
| Auswertung Zahlung an | Ausgaben und alle Rückerstattungen, Gruppen nach Name ohne Gross/klein | Betrag absteigend, Gleichstand: neueste Gruppe zuerst | Kopf = Summe | richtig |
| Anlass | im Zeitraum, Name als ganzes Wort, ohne Bitcoin | Datum absteigend (stabil) | «Ausgegeben» = Zeilen, nie unter 0 | richtig |
| Teilliste Monat / Jahr | Teil, Kategorie oder Geschäft; laufendes Jahr bis heute | `newestFirst` | Anzahl und Betrag aus den sichtbaren Zeilen | richtig |

### CRUD, Kaskaden, Sicherung

| Fall | Ergebnis |
|---|---|
| Löschen mit «Rückgängig»: Buchung, Übertrag, Kauf, Verkauf | Nummer und Erfassungszeit bleiben, Termin wird zurückgesetzt und wiederhergestellt. Guthaben bei Bitpanda: FC-192, 194; Abgleich: FC-199 (auch «Heute nochmals» auf der Abgleich-Buchung kopiert nur die eine Hälfte) |
| Aufteilen beim Bearbeiten | gesperrt bei Fremdwährung, Sparziel, fälligem Posten und schon Zurückbezahltem; beide Teile bekommen den Anteil; «Zahlung an» zählt als ein Mal. Budgetmeldung: FC-200 |
| Kategorie umbenennen | Lohn- und Bonus-Kategorie bleiben; doppelter Name wird abgelehnt |
| Kategorie ausblenden, «Rückgängig», wieder einblenden | Änderungen gehen mit, Budget und Symbol bleiben, frühere Löhne bleiben Löhne. Lohn im laufenden Monat: FC-203 |
| Sicherung Format 4, Export und Einlesen | alle Felder der Tabellen sind dabei, auch Konto Bitpanda, neue Einstellungen und Erfassungszeit; ungültige Einträge werden weggelassen und gemeldet |
| Alte Sicherung (Format 1 bis 3) | fehlende Felder sind freiwillig; der Dauerauftrag wird im selben Schritt zum Konto, bei Fehlern bleibt alles, wie es war |
| App-Stände vor und nach | ältere App weist Format 4 ab; Umwandlung läuft nur, solange es kein Konto Bitpanda gibt, also einmal |
| Eingaben | leer und nur Leerzeichen, Komma, ’ und Leerschlag als Tausenderzeichen, Obergrenzen, doppelte Namen: in Ordnung. Negatives Guthaben: FC-195. Anteil 0: FC-202 |

### Testlücken

- Kein Test liest eine ältere Sicherung mit Dauerauftrag ein und prüft die Umwandlung (`ensure` ist nur direkt geprüft).
- Kein Test für Löschen oder Ändern einer Einzahlung nach einer Auszahlung (FC-192), für «Ändern» bei der fälligen Einzahlung und für die Liste `bitpandaStatement` (im Testordner nicht gefunden).

### Nicht beurteilbar

- Umwandlung auf Yannics echten Daten (Gerät).

Nächste freie ID: **FC-216**.

## Pass 3 – Wording, Terminologie, Sprachen

Geprüft sind die neuen und geänderten Texte im Diff `49d94b3..4ace55c -- app` und geändertes Verhalten, dessen Text gleich blieb, durch Lesen des Codes (nichts gebaut oder ausgeführt). Pfade ab `app/src/main/java/ch/privat/budget/`. Beträge sind erfunden. Funde aus Pass 1 bis 2B sind nicht wiederholt.

#### FC-216 – Englisch und Spanisch: «Saved so far 2027» ohne «in»

- **Nachweis:** [Belegt] · **Prio vorläufig:** P1 · **Kategorie:** Wording
- **Wo:** Jahresübersicht ohne Plan mit Vorerfasstem, Kopf, `ui/screens/YearScreen.kt:193`, Schlüssel «Bisher gespart {0}»
- **Zitat:** `if (!hasFuture) tr("Gespart im Jahr {0}", year) else if (p == null) tr("Bisher gespart {0}", year)`
- **Heute:** Derselbe Schlüssel steht auch über dem Monatsdiagramm mit einem Betrag (`ui/screens/Charts.kt:142`). Das «in»/«en» wurde dafür entfernt. Im Jahreskopf steht darum «Saved so far 2027» bzw. «Ahorrado hasta hoy 2027». Vorher stimmte es.
- **Soll:** Eigener Schlüssel für das Jahr. Das Diagramm behält den heutigen.
- **Textvorschlag:** Schlüssel «Bisher gespart im Jahr {0}»: DE «Bisher gespart im Jahr {0}», EN «Saved so far in {0}», ES «Ahorrado hasta hoy en {0}».

#### FC-217 – «Bitcoin-Käufe zählen als gespart» beschreibt das Sparziel nicht mehr richtig

- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Wording
- **Wo:** Fenster «Sparziel pro Monat» (`ui/screens/PlanScreen.kt:273`) und Erklärung der Jahresübersicht (`ui/screens/YearScreen.kt:264`), gegenüber `ui/BudgetViewModel.kt:177` `setAsideIn`
- **Zitat:** `// An Bitpanda minus Auszahlungen, dazu was das Lohnkonto an Käufen direkt zahlt`
- **Heute:** Zum Sparziel zählt, was das Lohnkonto Richtung Bitpanda verlässt. Beispiel: 500 an Bitpanda, noch nichts gekauft: schon «500 weggelegt». Nächsten Monat für 500 aus dem Guthaben gekauft: zählt nicht nochmals. Die Texte sagen «Bitcoin-Käufe zählen als gespart» bzw. «Bitcoin: Käufe zählen als gespart, mit Sparkonto als Teil des Sparziels».
- **Soll:** Der Text nennt die Einzahlung und stimmt auch ohne Konto Bitpanda.
- **Textvorschlag Fenster:** DE «Quote: wächst mit den Einnahmen. Betrag: bleibt fix. Was an Bitpanda geht, zählt als gespart.» EN «Rate: grows with your income. Amount: stays fixed. Money sent to Bitpanda counts as saved.» ES «Tasa: crece con tus ingresos. Monto: queda fijo. Lo que envías a Bitpanda cuenta como ahorro.»
- **Textvorschlag letzte Zeile Jahresübersicht:** DE «Bitcoin: Was vom Lohnkonto an Bitpanda oder in Käufe geht, zählt als gespart, mit Sparkonto als Teil des Sparziels.» EN «Bitcoin: money from the current account to Bitpanda or into purchases counts as saved; with a savings account, as part of the savings goal.» ES «Bitcoin: lo que sale de la cuenta de nómina a Bitpanda o a compras cuenta como ahorro; con cuenta de ahorro, como parte de la meta.»

#### FC-218 – Lohnmonat: Zeile «Bitcoin» zeigt Geld, das noch bei Bitpanda liegt

- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Wording
- **Wo:** Lohnmonat, Rechnung zu «Gespart», Karte darunter, `ui/screens/SavingsScreen.kt:257`, Wert aus `ui/PayAccount.kt`
- **Zitat:** `if (coins != 0L) CalcLine("Bitcoin", kotlin.math.abs(coins), sign(coins)) { onOpenBitcoin() }`
- **Heute:** Der Wert enthält Einzahlungen an Bitpanda, auch die noch ausstehende. Beispiel: 500 eingezahlt, nichts gekauft: «Bitcoin 500.00», Antippen öffnet die Bitcoin-Seite ohne passenden Kauf.
- **Soll:** Die Zeile nennt auch Bitpanda.
- **Textvorschlag:** Mit Konto Bitpanda DE «Bitcoin und Bitpanda», EN «Bitcoin and Bitpanda», ES «Bitcoin y Bitpanda»; ohne Konto bleibt «Bitcoin».

#### FC-219 – Sparziele: «eingelöst» und «Abgeschlossen» für denselben Zustand

- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Wording
- **Wo:** Vermögen, Liste der Sparziele (`ui/screens/Goals.kt:107`) gegenüber Seite des Ziels (`ui/screens/Goals.kt:143`)
- **Zitat:** `Text(tr("{0} eingelöst", closed.size), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))`
- **Heute:** Die Zeile heisst «2 eingelöst» («2 redeemed», «2 cumplidas»). Auf der Seite steht seit diesem Stand «Abgeschlossen» («Closed», «Cerrada»), ebenso in «Ziel abschliessen» und in der Meldung.
- **Soll:** Überall «abgeschlossen».
- **Textvorschlag:** Schlüssel «{0} abgeschlossen»: DE «{0} abgeschlossen», EN «{0} closed», ES «{0} cerradas».

#### FC-220 – Spanisch: Jahresübersicht und Rückblick heissen an zwei Orten verschieden

- **Nachweis:** [Belegt] · **Prio vorläufig:** P2 · **Kategorie:** Wording
- **Wo:** `util/Texts.kt`: «Jahresübersicht» (`:1132`), «Monatsrückblick» (`:131`) gegenüber `:503`, `:965`, `:135`, `:123`
- **Zitat:** `t("Jahresübersicht", "Year overview", "Panorama del año")`
- **Heute:** Der Titel heisst «Panorama del año», der Link «Ver en el resumen del año» und die Erklärung in Mein Plan «el resumen del año». Der Rückblick heisst «Repaso del mes», die Mitteilung «Tu resumen del mes está listo» und die Einstellung «resumen del mes».
- **Soll:** Die neuen Namen überall.
- **Textvorschlag (DE und EN unverändert):** «In der Jahresübersicht zeigen» ES «Ver en el panorama del año»; Erklärung Mein Plan ES «… “Pendiente”, el panorama del año y la proyección de ahorro …»; «Der Monatsrückblick ist bereit.» ES «Tu repaso del mes está listo.»; Einstellung ES «Día de pago, compra de Bitcoin, pagos pendientes y repaso del mes».

#### FC-221 – Auswertung: «Ohne Zahlung an» meint Buchungen ganz ohne Text

- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Auswertung «Zahlung an» (`ui/screens/AnalysisScreen.kt:97`) und die Liste dahinter (`ui/screens/MonthBookings.kt:93`), Regel in `util/ShopRanking.kt`
- **Zitat:** `NO_NAME -> e.inExpenses && e.note.isBlank()`
- **Heute:** Eine Buchung ohne «Zahlung an», aber mit «Wofür» («Kaffee»), steht unter «Kaffee». In «Ohne Zahlung an» sind nur Buchungen, denen beides fehlt. Die Gruppe ist also kleiner als ihr Name verspricht.
- **Soll:** Der Name sagt, dass nichts eingetragen ist.
- **Textvorschlag:** DE «Ohne Angabe», EN «No details», ES «Sin datos».

#### FC-222 – «Bei Bitpanda sind nur CHF 0.00», obwohl an dem Tag Guthaben da ist

- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Maske «Übertrag», Von Bitpanda, `ui/screens/EditBookingScreen.kt:587`
- **Zitat:** `error = if (overdrawn) tr("Bei Bitpanda sind nur {0}", ch.privat.budget.ui.money(atBitpanda?.free(dateEpoch) ?: 0))`
- **Heute:** Genannt wird nicht das Guthaben, sondern was ab diesem Tag frei ist. Beispiel: Am 1.12. 500 eingezahlt, am 20.12. 500 ausgezahlt. Eine Auszahlung am 10.12. meldet «Bei Bitpanda sind nur CHF 0.00», obwohl am 10.12. 500 dort waren.
- **Soll:** Der Text sagt, was sich auszahlen lässt. Die Prüfung selbst ist richtig.
- **Textvorschlag:** DE «Auszahlbar an diesem Tag: {0}», EN «Available to withdraw on this day: {0}», ES «Disponible para retirar ese día: {0}».

#### FC-223 – «Auszahlen» bei Bitpanda, «Abheben» beim Sparkonto

- **Nachweis:** [Belegt] · **Prio vorläufig:** P3 · **Kategorie:** Wording
- **Wo:** Seite Bitpanda (`ui/screens/BitpandaScreen.kt:74`) gegenüber Seite Sparkonto (`ui/screens/SavingsAccountScreen.kt:78`) und Sparziel (`ui/screens/Goals.kt:226`)
- **Zitat:** `SecondaryButton(onClick = { onTransfer(false) }, modifier = Modifier.weight(1f)) { Text(tr("Auszahlen"), softWrap = false) }`
- **Heute:** Zwei Seiten mit gleichem Aufbau und Knopf «Einzahlen» benennen den Gegenknopf verschieden. Englisch und Spanisch sagen beide Male «Withdraw» bzw. «Retirar».
- **Soll:** Ein Wort.
- **Textvorschlag:** DE «Abheben», EN «Withdraw», ES «Retirar» (Schlüssel «Auszahlen» entfällt).

### Geprüft: kein Fund

- Platzhalter, fehlende und übrige Schlüssel sind durch `LangTest` abgedeckt; neue Sätze sind ganze Sätze statt zusammengesetzter Teile.
- Kein «ß» in den neuen deutschen Texten; Spanisch mit «tú» und mexikanischen Wörtern («celular», «engrane», «renta»); Englisch britisch.
- Einzahl und Mehrzahl: Einlese-Meldung, «noch 1 Tag», «1 Mal», Lohn-Durchschnitt mit einem Monat.
- Erklärungen gegen den Code: Fixkosten ohne Kategorie (gleicher Name, höchstens 10 % Abweichung), Monats- und Jahresbudget samt Fixkosten, Passwortschutz für neue und ältere Sicherungen, automatische Sicherung ausschalten, Fehlertexte beim Sichern, Startbestand ohne Kaufbetrag, «Davon ist schon verkauft».
- Fertige Texte mit Beträgen beachten «Beträge verbergen» in den geänderten Fenstern.
- «Bezeichnung» bei Suche, Anlässen, Überträgen und Bitcoin ist entschieden. «Ir a Mes de sueldo» (neben «Mes de pago») hört nur die Vorlesefunktion, darum nicht gemeldet.

Nächste freie ID: **FC-224**.
