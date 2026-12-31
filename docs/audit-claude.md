# UX/UI-Audit 2027-q1 (Claude)

- **Playbook:** `docs/vorlagen/audit-playbook.md` (v4.1)
- **App-Stand:** Commit `c909d285042db3637670e1db6cb32fd0ce661f17` (`origin/main`, Pull Request 155)
- **Datum:** 31. Dezember 2026
- **Branch:** `audit/ux-2027-q1`
- **Fund-IDs:** `UC-001` und folgende, zuletzt vergeben: `UC-172`. Der Master-Bericht nutzt `UM-27Q1-001` und folgende.

| Pass | Inhalt | Stand |
|---|---|---|
| 0 | Aufräumen und Branch vorbereiten | erledigt, 31.12.2026 |
| 1 | Layout, Design-System, 360/384 dp, grosse Schrift | erledigt, 31.12.2026 |
| 2 | Barrierefreiheit, Tastatur, Zustände, System-Leisten | erledigt, 31.12.2026 |
| 3 | Hierarchie, Ersterlebnis, Schriftbild, Alltag | erledigt, 31.12.2026 |
| 4 | Bericht mit Pflicht-Outputs 1 bis 3 | erledigt, 31.12.2026 |

## Übersicht

**App-Stand:** Commit `c909d28` (Pull Request 155). Geprüft wurden Pass 1 bis 3 getrennt, darum melden zwei Passes manchmal dasselbe. Beide Zeilen bleiben und verweisen aufeinander.

| Pass | Funde | P0 | P1 | P2 | P3 | Gelesene App-Dateien |
|---|---|---|---|---|---|---|
| 1 | 115 | 0 | 9 | 32 | 74 | 49 |
| 2 | 27 | 0 | 2 | 10 | 15 | 53 (davon 5 Beschreibungsdateien) |
| 3 | 30 | 0 | 1 | 11 | 18 | 47 |
| **Vorläufig** | **172** | **0** | **12** | **53** | **107** | **58 verschiedene** |
| **Nach Pass 4** | **164 im Backlog, 8 entkräftet oder bewusst so gelassen** | **0** | **15** | **52** | **97** | |

58 verschiedene Dateien: 53 Kotlin- und 5 Beschreibungsdateien, 41 davon hat jeder Pass gelesen. Einzelne wurden nur teilweise gelesen, siehe Dateilisten im Anhang. Von den Dateien der Oberfläche fehlt eine: `ui/PayAccount.kt` (Rechnung der Karte «Lohnkonto»).

**Kurz gesagt:** Bei normaler Schrift auf 384 dp ist die App ruhig, aufgeräumt und verständlich. Kein Fund blockiert einen Kernablauf. Vier wichtige Punkte treffen den Alltag heute schon: UC-007, UC-116, UC-140 und UC-148. Die übrigen elf P1 entstehen erst bei grosser Schrift.

## Pflicht-Output 1: Kompaktes UI/UX-Audit

### Stärken

- **Klares Gerüst:** Vier Bereiche mit gleichem nachtblauem Kopf und genau einer grossen Zahl. Man weiss immer, wo man ist.
- **Schnelles Erfassen:** Ein Einkauf in einem bekannten Geschäft braucht drei Tipps, eine Fixkost einen. «Speichern» bleibt über der Tastatur sichtbar.
- **Verzeihend:** Löschen und Buchen haben «Rückgängig», eingetippte Angaben gehen beim Schliessen nicht still verloren.
- **Ruhig und einheitlich:** Eine Schrift, wenige Farben, eine Buchungszeile überall, durchgehend dunkle Darstellung. Texte sind in beiden Darstellungen gut lesbar.
- **«Beträge verbergen» hält:** Auf allen erreichten Seiten bleiben nur Kurs, Prozente, Balken und eigene Eingaben sichtbar, so ist es geregelt. Einzige Ausnahme ist die Umrechnung in UC-142.

### Mängel und Reibung

Es gibt keinen Blocker (P0). «Major» entspricht P1, «Minor» P2 und P3. Die Einzelheiten jedes Funds stehen im Backlog.

**Layout und Geometrie**
- Major, grosse Schrift, Zahlen oder Wörter fehlen: UC-001, UC-002, UC-003, UC-004, UC-006, UC-008, UC-009, UC-012, UC-017, UC-021. «Nein» ist nicht erreichbar: UC-005.
- Major, normale Schrift: Jahr bei «Gilt ab» fehlt: UC-007.
- Minor, grosse Schrift: UC-010, UC-011, UC-013 bis UC-016, UC-018 bis UC-020, UC-022 bis UC-030.
- Minor, Ränder und Abstände: UC-032 bis UC-034, UC-036 bis UC-041, UC-044, UC-045.
- Minor, kleine Tippflächen: UC-048 bis UC-071.

**Karten-Symmetrie und Hierarchie**
- Minor, doppelt oder ungleich: UC-043, UC-078, UC-087, UC-109, UC-110, UC-113, UC-114, UC-155.
- Minor, antippbar oder nicht: UC-072 bis UC-077, UC-079 bis UC-084, UC-168, UC-169.
- Minor, Knöpfe und Bausteine: UC-097 bis UC-108, UC-115, UC-153, UC-156 bis UC-158.

**Kontrast und Barrierefreiheit**
- Major: Uhr und Akku unlesbar nach dem Scrollen: UC-140.
- Minor: UC-085, UC-086, UC-088 bis UC-096, UC-127, UC-135, UC-141.

**Tastatur und Zustände**
- Major: Fehler ausserhalb des Bildes: UC-116. Kategorie hinter der Tastatur: UC-148.
- Minor: UC-117 bis UC-122, UC-130 bis UC-134, UC-136 bis UC-139, UC-142, UC-149 bis UC-152.

**Onboarding und Abläufe**
- Minor: UC-143 bis UC-147, UC-154, UC-167, UC-170 bis UC-172.

**Schriftbild**
- Minor: UC-031, UC-035, UC-042, UC-111, UC-112, UC-159 bis UC-166.

### Geänderte Prioritäten

Massstab: P1 sind falsch lesbare Beträge, fehlende entscheidende Angaben, unerreichbare Knöpfe, Bausteine auf fast jeder Maske und Störungen im täglichen Ablauf. Verstümmelte, aber verständliche Texte bei grosser Schrift sind P2.

| ID | Bisher | Neu | Grund |
|---|---|---|---|
| UC-007 | P2 | P1 | Einziger Fall, in dem die gewählte Angabe schon bei normaler Schrift auf 384 dp fehlt. Dieselbe Zeile ist in UC-006 P1. |
| UC-017 | P2 | P1 | Das fehlende Wort ist die ganze Aussage. |
| UC-021 | P2 | P1 | «1'456.147 %» ist eine falsch lesbare Zahl wie in UC-001. |
| UC-031 | P3 | P2 | Dieselbe Stelle und Ursache wie UC-159 (P2). |
| UC-122 | P3 | P2 | Gleiche Wirkung wie UC-116, aber nur bei der Einrichtung. |

### Widersprüche zwischen den Passes

- **Platzhalter «0.00» im Kopf:** Pass 1 nennt 3.04 (hell) und 2.80 (dunkel), Pass 2 3.80 und 3.53. Nachgerechnet mit den heutigen Farben und 60 % Deckkraft: 3.79 und 3.54. Pass 2 stimmt, beide Darstellungen genügen für grosse Schrift. Kein Fund, BL-103 (K-13) ist damit überholt.
- **Haarlinien «nur Zierde» (Pass 1) und Schalter fast unsichtbar (UC-135):** Beides stimmt. Dieselbe Farbe ist als Trennlinie in Ordnung, beim Schalter trägt sie die Bedeutung. Die blassen Ränder in UC-089 bleiben P3, weil dort die Schrift gut lesbar ist.
- **Umrechnung bei Fremdwährung (UC-142):** Verletzt den Wortlaut der Regel zu «Beträge verbergen» und wäre nach Skala P0. Es bleibt P3: Die Zahl verrät nichts, was nicht als eigene Eingabe direkt darüber steht.
- **Zurückkehren auf die Übersicht:** Pass 2 meldet einen Fund (UC-130), Pass 3 vier einzelne (UC-149 bis UC-152). Es ist überall dieselbe Ursache.

### Explizit entkräftet oder bewusst so lassen

**Funde mit Nummer (8).** Bei allen stimmt die Beobachtung. Sie kommen nicht ins Backlog, weil Code oder Entscheid dafür sprechen.

| ID | Prio bisher | Fund | Warum nicht im Backlog |
|---|---|---|---|
| UC-046 | P3 | Leere Fläche im Zeitraum-Kalender | Die feste Höhe ist nötig, weil die Monatsliste selbst scrollt (`AskSheet.kt`: «Feste Höhe: die Monatsliste scrollt selbst»). Der Rohfund empfiehlt selbst «So lassen». |
| UC-047 | P3 | Querformat und breite Bildschirme gestreckt | Entscheid vom 25.12.2026, Nr. 6: kein eigenes Querformat, Yannics Handy ist im Hochformat fixiert. Alles bleibt erreichbar. |
| UC-123 | P3 | Vorlesen: Gewähltes nur an der Farbe erkennbar | Entscheid: «Ausbau der Vorlesefunktion» ist abgelehnt (`docs/entscheidungen.md`, «Nicht umsetzen», und 23.12.2026). |
| UC-124 | P3 | Vorlesen: Schalter und Kästchen ohne Namen | Derselbe Entscheid. |
| UC-125 | P3 | Vorlesen: Fehler nach «Speichern» nicht angesagt | Derselbe Entscheid. Der sichtbare Teil ist UC-116. |
| UC-126 | P3 | Vorlesen: keine Überschriften | Derselbe Entscheid. |
| UC-128 | P3 | Vorlesen: Diagramme nur mit dem Finger bedienbar | Derselbe Entscheid. |
| UC-129 | P3 | Vorlesen: gleichnamige «Buchen»-Knöpfe, Punkte ohne Text | Derselbe Entscheid. |

Wer die App mit Vorlesefunktion nutzen müsste, hätte mit UC-123 bis UC-129 echte Hürden. Ändert sich das, gehören die sechs Punkte zurück ins Backlog. UC-127 bleibt dort: Es ist ein falscher Text, kein Ausbau.

**Verdacht ohne Nummer.** Diese Punkte haben die Passes selbst geprüft und verworfen, Begründungen im Anhang:

- Pass 1: Goldschrift auf Grau, Rechnen im Betragsfeld, kleine Symbolknöpfe, Kalender mit Sonntag zuerst, schwarze Schrift im Zeitraum-Fenster, stehende Meldung, Knopf «Wählen», weisses Blatt, keine dritte Zeile, kein Querformat.
- Pass 2: Wischen als einziger Weg, still verworfene Änderungen, Navigationsleiste nach dem System, Beträge in Filterfeldern, «+» nach dem Scrollen, Sperre, zweimal Passwort, Zurück in der Einrichtung, graue Monatspfeile.
- Pass 3: Einrichtung nicht fortsetzbar, «Überspringen», Bitcoin-Schritt, «+» unter Vermögen, Lage der Konten, «Buchung löschen», Lohnkonto ohne Seite, doppelte Hauptzahl der Projektion, Rechnen im Betragsfeld, Datum unter den Kategorien.

### Blinde Flecken und Abdeckung

- **Kein echtes Handy:** Die Bilder stammen aus dem Testprogramm. Samsung-Tastatur (mit 300 dp nachgestellt), Vorlesefunktion, Vibration, Bewegung und die Zurück-Geste mit Vorschau sind nicht geprüft.
- **Eingestellte Schriftgrösse unbekannt:** Davon hängt die Dringlichkeit von elf der 15 P1 ab (Challenge 1).
- **Englisch und Spanisch** wurden in keinem Pass abgebildet. Längere Wörter könnten schon bei normaler Schrift umbrechen.
- **Nur aus dem Code beurteilt:** Sperrbildschirm, aufgeklappte Mitteilungen, kommende Buchungen, «Rückzahlung erfassen», Kursabruf ohne Verbindung, ausgeschaltete Animationen, dazu UC-152, UC-154, UC-160, UC-162 bis UC-165 und UC-169.
- **Fenster:** Abdunklung, Griff und Uhr über einem offenen Fenster sind gerechnet, nicht fotografiert (UC-141).
- **Januar:** Jahres- und Monatsrückblick zusammen wurden nicht gesehen.
- **Fehlende Dateien:** `audit-config.json` gibt es nicht. `ui/PayAccount.kt` hat kein Pass gelesen.
- **Pass 4** hat alle P1 nochmals am Code geprüft und acht Bilder angesehen, aber keine neuen Bilder erstellt. P2 und P3 wurden nur bei Widersprüchen nachgeprüft.

## Pflicht-Output 2: Challenge-Punkte

Fünf Fragen, die nur Yannic entscheiden kann. Reihenfolge nach Wirkung.

**1. Welche Schriftgrösse ist auf dem Handy eingestellt, und wie weit soll die App mitwachsen?**
Elf der fünfzehn P1 treten bei doppelt so grosser Schrift auf (UC-001 bis UC-006, UC-008, UC-009, UC-012, UC-017, UC-021), einzelne Mängel schon ab 130 %. Bei normaler Schrift sieht man keinen davon.
- A: Nur diese elf beheben, damit auch bei grosser Schrift nie ein falscher Betrag dasteht.
- B: Alles bis 200 % sauber machen, auch die unschönen Umbrüche.
- C: Nur bis 130 % beheben. Bei 200 % bliebe z. B. «12'00» statt «12'000» stehen.
- **Empfehlung: A.** Die meisten Korrekturen sind klein, und eine Geld-App darf keine Beträge abschneiden. Steht das Handy auf normaler Schrift, reicht «bei Gelegenheit», und UC-007, UC-116, UC-140 und UC-148 kommen zuerst.

**2. Woran erkennt man, dass etwas antippbar ist?** (Frage 3 im Backlog, UC-072, UC-073, UC-075, UC-077)
«Bearbeiten» und «Alle» sehen heute aus wie eine zweite Überschrift.
- A: Kleiner Pfeil dahinter, wie in den Listen.
- B: Kleiner hellblauer Knopf.
- C: So lassen.
- **Empfehlung: A.** Der Pfeil bedeutet in der App schon überall «hier geht es weiter» und bleibt ruhig.

**3. Grössere Tippflächen oder kürzere Seiten?** (Frage 4 im Backlog, UC-048 bis UC-064)
Eine Rechnung mit acht Zeilen wird mit 48 statt 40 dp um rund 64 dp länger, das ist etwas mehr als eine Zeile.
- A: 48 dp überall.
- B: 48 dp nur, wo antippbare Zeilen direkt untereinander stehen.
- C: So lassen.
- **Empfehlung: B.** Dort tippt man daneben. Einzelne Zeilen mit 40 oder 44 dp trifft man auch so.

**4. Vermögen: Wo sollen die Beträge der Konten stehen?** (UC-155, dazu UC-021 und UC-050)
Heute stehen sie im Kopf und direkt darunter unter «Konten» nochmals.
- A: Im Kopf nur Balken, Name und Prozent, nicht antippbar. Die Beträge stehen unter «Konten».
- B: Die Prozente kommen in die Karte «Konten», im Kopf bleibt nur der Balken.
- C: So lassen.
- **Empfehlung: A.** Die Aufteilung bleibt auf einen Blick sichtbar, und UC-021 und UC-050 lösen sich gleich mit. Vor dem Umbau gibt es ein Bild dazu.

**5. Soll die goldene Zahl «gespart, erwartet» fehlen, solange Angaben fehlen?** (UC-144, UC-145)
Nur mit einem Lohn von CHF 5'000 verspricht die App heute CHF 5'000 Gespartes. Wer mitten im Lohnmonat beginnt, sieht bis zum nächsten Lohn eine falsche Zahl.
- A: Zahl weglassen und «Fixkosten fehlen noch» zeigen. Im ersten angebrochenen Lohnmonat gar keine Erwartung.
- B: Zahl zeigen, mit Hinweis daneben.
- C: So lassen.
- **Empfehlung: A.** Keine Zahl ist besser als eine falsche. Yannic selbst sieht das nur nach einem Neubeginn ohne Sicherung, darum eilt es nicht.

### Übrige offene Fragen

- **A. Gold oder Grün für Gespartes** (Frage 5 im Backlog, UC-087): Empfehlung Gold, Minus weiterhin Rot.
- **B. Tastatur gleich öffnen in Fenstern mit einem Feld** (UC-118): Empfehlung ja, ausser beim blossen Nachsehen.
- **C. Umrechnung «= CHF 15.10» verbergen** (UC-142): Empfehlung ja. Die Regel sagt es schon, ohne Einwand wird es so umgesetzt.
- **D. Soll die App auch für andere Personen taugen?** Davon hängt ab, wie viel UC-143, UC-146, UC-147 und UC-171 wert sind. Empfehlung: nur die kleinen Punkte bei Gelegenheit.
- **E. «22. Dez. · Wofür» unter «Fällig»** (UC-164): Empfehlung als Ausnahme festhalten, weil die Zeile wie eine Buchung aussieht.
- **F. Kategorie bei offener Tastatur** (UC-148): unter «Zahlung an» nennen oder dorthin scrollen? Empfehlung: nennen, dann springt nichts. Mit Bild vor dem Umbau.

Frage 1 im Backlog (offenes Fenster beim Sperren) ist seit dem 30.12.2026 entschieden, Frage 2 (Prozente und Balken bei verborgenen Beträgen) ebenso.

## Pflicht-Output 3: Backlog «Heute vs. Neu»

164 Funde, keiner davon umgesetzt oder gewählt. Neue Ideen stehen hier keine.

- **Nachweis:** aus dem Rohfund übernommen. `[Belegt]` heisst nachgewiesen, `[Wahrscheinlich]` heisst abgeleitet.
- **Wo:** Dateien unter `app/src/main/java/ch/privat/budget/`, mit der ersten Zeile aus dem Rohfund. Alle weiteren Stellen stehen dort.
- **Grosse Schrift:** 200 % bei 360 dp Breite, wenn nichts anderes steht. 130 % wurde bei 384 dp geprüft.
- **Aufwand:** Schätzung. Klein ist eine Stelle oder ein Baustein, Mittel sind mehrere Seiten oder eine neue Regel.
- **«Gehört zu» und «Umfasst»:** dieselbe Ursache, eine Umsetzung genügt.

### P0: Sofort beheben (0)

Kein Fund.

### P1: Wichtig (15)

| ID | Prio | Nachweis | Wo | Heute | Neu | Aufwand |
|---|---|---|---|---|---|---|
| UC-001 | P1 | [Belegt] | Übersicht, Konten: `OverviewScreen.kt:444` | Bei doppelt so grosser Schrift fehlt das Ende des Betrags: «3'500.» statt «3'500.00», ohne Zeichen dafür. (bekannt: BL-012) | Der Betrag wird kleiner statt abgeschnitten. | Klein |
| UC-002 | P1 | [Belegt] | Jahresübersicht: `YearScreen.kt:292` | Bei doppelt so grosser Schrift steht «12'00» statt «12'000». Aus zwölftausend wird zwölfhundert. | Alle drei Spalten werden kleiner, notfalls stehen sie untereinander. | Klein |
| UC-003 | P1 | [Belegt] | Bitcoin, Liste der Käufe: `BitcoinScreen.kt:126` | Bei doppelt so grosser Schrift steht «0.001» statt «0.00126460 BTC», vom Datum bleibt «Fr.,». | Menge und Kurs bekommen bei wenig Platz eigene Zeilen. | Klein |
| UC-004 | P1 | [Belegt] | Kategorien und Budgets: `CategoriesScreen.kt:348` | Bei doppelt so grosser Schrift steht «Fixkosten CHF 1'74» statt «Fixkosten CHF 1'745 / Mt.». | Die Zeile darf umbrechen. | Klein |
| UC-005 | P1 | [Belegt] | Lohnmonat, Fixkosten: `SavingsScreen.kt:774` | Weicht eine Zahlung ab, stehen «Betrag übernehmen» und «Nein» nebeneinander. Bei doppelt so grosser Schrift liegt «Nein» ausserhalb: Ablehnen geht dort nicht mehr. | «Nein» rutscht auf die nächste Zeile. | Klein |
| UC-006 | P1 | [Belegt] | Lohn, Fixkost, Kategorie, Filter: `Form.kt:324` | Bei doppelt so grosser Schrift bleibt von «Nächste Zahlung» nur «…», bei «Gilt ab» und «Lohntag» fehlen Wert und Pfeil ganz. (bekannt: BL-015) | Der Wert rutscht bei wenig Platz auf eine eigene Zeile, der Pfeil hat immer Platz. | Mittel |
| UC-007 | P1 | [Belegt] | Fenster «Monatslohn»: `ProjectionScreen.kt:701` | Schon bei normaler Schrift auf 384 dp steht unter «Gilt ab» nur «Januar …». Das Jahr fehlt, also genau die gewählte Angabe. (bekannt: BL-015, dort nur für grosse Schrift) | Der Wert bekommt zuerst Platz, der Zusatz «Bis Dezember 2026 …» bricht um. Gleiche Stelle wie UC-006. | Klein |
| UC-008 | P1 | [Belegt] | Fast alle Eingabeseiten, Umschalter: `Form.kt:174` | Bei doppelt so grosser Schrift enden Wörter am Rand: «Ausgab», «Gester», «Aufs Sparko». (bekannt: BL-014) | Die Schrift im Umschalter wird bei Platzmangel kleiner, in allen Feldern gleich. | Klein |
| UC-009 | P1 | [Belegt] | Einstellungen, Datensicherung: `SettingsScreen.kt:249` | Bei doppelt so grosser Schrift bleibt von «Sicherung wiederherstellen» nur «Sicherung», direkt unter «Daten sichern». Die zwei Knöpfe tun das Gegenteil. (bekannt: BL-089) | Der Knopf wächst mit dem Text. | Klein |
| UC-012 | P1 | [Belegt] | Rückfragen, z. B. «Eingaben verwerfen?»: `AskSheet.kt:37` | Bei doppelt so grosser Schrift steht «Verwerf» und «Weiter bearl». Hier können Eingaben verloren gehen. | Schrift verkleinern oder Knöpfe untereinander. | Klein |
| UC-017 | P1 | [Belegt] | Lohnmonat, Kopf: `SavingsScreen.kt:214` | Bei doppelt so grosser Schrift steht nur «Ziel 20 % voraussichtlich». Das entscheidende Wort «erreicht» fehlt. | Die Zeile darf umbrechen, wie die Sparquote darüber. | Klein |
| UC-021 | P1 | [Belegt] | Vermögen, Aufteilung im Kopf: `SavingsScreen.kt:664` | Betrag und Prozent rücken zusammen: ab 130 % Schrift berühren sie sich, bei 200 % steht «1'456.147 %» statt «1'456.14» und «7 %». (bekannt: BL-017) | Mindestens 12 dp Abstand, die Prozentspalte wächst mit. Hängt mit UC-155 zusammen. | Klein |
| UC-116 | P1 | [Belegt] | Buchung und Fixkost erfassen: `EditBookingScreen.kt:510`, `ProjectionScreen.kt` | Fehlt etwas, vibriert «Speichern» nur. Ist man nach unten gescrollt, liegt «Betrag fehlt» ausserhalb des Bildes. Bei der Fixkost ist dann gar kein Hinweis zu sehen. | Die Seite springt zum obersten fehlenden Feld und setzt den Cursor hinein. Die Texte bleiben. | Mittel |
| UC-140 | P1 | [Belegt] | Übersicht, Lohnmonat, Vermögen (helle Darstellung): `BudgetApp.kt:218`, `TabHeader.kt`, `OverviewScreen.kt` | Nach dem Scrollen stehen Uhr, Empfang und Akku weiss auf fast weissem Grund und sind unlesbar. Unter Buchungen ist es gelöst. | Derselbe nachtblaue Streifen hinter der Uhr wie unter Buchungen. | Klein |
| UC-148 | P1 | [Belegt] | Erfassen: `EditBookingScreen.kt:445` | Betrag und «Migros» eingetippt: Die App wählt die Kategorie selbst, sie steht aber hinter der Tastatur. Man speichert, ohne sie gesehen zu haben. Bei neuen Geschäften sieht man nicht, dass sie fehlt. | Die gewählte Kategorie klein unter «Zahlung an» nennen, z. B. «Lebensmittel», oder nach «Weiter» bis zur Kategorie scrollen. | Mittel |

### P2: Verbesserungen (52)

| ID | Prio | Nachweis | Wo | Heute | Neu | Aufwand |
|---|---|---|---|---|---|---|
| UC-010 | P2 | [Belegt] | Ersteinrichtung: `SetupScreen.kt:194` | Knöpfe haben eine feste Höhe. Bei doppelt so grosser Schrift steht nur «Sicherung wiederher-». | Die vier Knöpfe wachsen mit dem Text. Gleiche Ursache wie UC-009. | Klein |
| UC-011 | P2 | [Wahrscheinlich] | Fixkost, Rückzahlungen: `FixedDetailScreen.kt:94`, `RepaymentsScreen.kt` | «Zahlung vom … buchen» und «… erhalten» haben ebenfalls eine feste Höhe und nur eine Zeile. Bei grosser Schrift fehlt wohl das Ende. | Knopf wächst mit dem Text. Gleiche Ursache wie UC-009. | Klein |
| UC-013 | P2 | [Belegt] | Fast alle Eingabefenster: `InputSheet.kt:99` | Bei doppelt so grosser Schrift steht «Abbre-/chen» neben einem niedrigeren «Speichern». (bekannt: BL-076) | Beide Knöpfe gleich hoch, Schrift kleiner oder Knöpfe untereinander. Zusammen mit UC-012. | Klein |
| UC-014 | P2 | [Belegt] | Sparziel: `Goals.kt:223` | Drei Knöpfe auf einer Zeile: bei doppelt so grosser Schrift «Einzahl», «Bezahl», «Abhebe». | Umbruch auf eine zweite Zeile oder kleinere Schrift. | Klein |
| UC-015 | P2 | [Belegt] | Rückblick, Erfassen, Filter: `OverviewScreen.kt:828`, `EditBookingScreen.kt`, `BookingFilter.kt` | Bei doppelt so grosser Schrift: «Abgleic», «Und nächs», «Zurücksetz», «136 anzeig». | Ein gemeinsamer Baustein für zwei Knöpfe, der verkleinert oder stapelt. Zusammen mit UC-013. | Mittel |
| UC-016 | P2 | [Belegt] | Lohnmonat, Monatswahl: `Common.kt:216` | Bei doppelt so grosser Schrift fehlt das Jahr: «22. Dez. – 21. Jan.» statt «… 2027». | Zwei Zeilen erlauben. | Klein |
| UC-018 | P2 | [Belegt] | Lohnmonat, Kopf: `SavingsScreen.kt:544` | Ab 130 % Schrift wird «Bitcoin gekauft» zu «Bitcoin» und liest sich wie ein Bestand. (bekannt: BL-018) | Zwei Zeilen erlauben, die drei Beträge unten ausrichten. | Klein |
| UC-019 | P2 | [Belegt] | Lohnmonat, Kopf: `SavingsScreen.kt:545` | Bei doppelt so grosser Schrift schrumpft jede Zahl für sich: «100.00» ist grösser als «6'200.00» daneben. | Alle drei Zahlen gleich gross. | Klein |
| UC-020 | P2 | [Belegt] | Lohnmonat, Fixkosten: `SavingsScreen.kt:733` | Ab 130 % Schrift endet die Zeile mit «Bezahlt 429.00 statt 3…». Der geplante Betrag fehlt, obwohl man darüber entscheiden soll. (bekannt: BL-016) | Die Zeile darf zweizeilig werden. Zusammen mit UC-162. | Klein |
| UC-022 | P2 | [Belegt] | Lohnmonat, Budgets: `SavingsScreen.kt:564` | Bei doppelt so grosser Schrift wird «Alle Jahresbudgets» in eine Spalte von ein bis zwei Buchstaben gedrückt. (bekannt: BL-076) | Bei Platzmangel steht der Betrag unter dem Namen. | Klein |
| UC-023 | P2 | [Belegt] | Vermögen, Sparziele: `Goals.kt:163` | Bei doppelt so grosser Schrift steht «V…» statt «Velo». | Gleiche Lösung wie UC-022. | Klein |
| UC-024 | P2 | [Belegt] | Übersicht, goldene Zeile: `OverviewScreen.kt:218` | Ab 130 % Schrift verschwindet der Pfeil neben «… gespart». Man sieht nicht mehr, dass man tippen kann. (bekannt: BL-013) | Der Pfeil behält seinen Platz, der Text bricht um. | Klein |
| UC-025 | P2 | [Belegt] | Übersicht, «Vermögen» im Kopf: `OverviewScreen.kt:367` | Bei doppelt so grosser Schrift fällt der Pfeil neben «CHF 21'185.29» aus dem Bild. | Betrag kleiner oder auf eigener Zeile. Zusammen mit UC-024. | Klein |
| UC-026 | P2 | [Belegt] | Erfassen, Kategorie-Kacheln: `Form.kt:253` | Auf 360 dp bricht «Nebeneinkünft/e» schon bei normaler Schrift mitten im Wort, auf 384 dp erst bei grosser. (bekannt: BL-019) | Name etwas kleiner oder mit Trennstrich. | Klein |
| UC-027 | P2 | [Belegt] | Buchung bearbeiten: `Form.kt:474` | Bei doppelt so grosser Schrift stösst der Titel an den Stern. | Gleiche Titelzeile wie auf den Unterseiten, die mit «…» kürzt. | Klein |
| UC-031 | P2 | [Belegt] | Mein Plan: `PlanScreen.kt:103` | Bei normaler Schrift steht «13. Monatslohn im Dezember: CHF» und erst auf der nächsten Zeile «5'800». (bekannt: BL-076) | Währung und Betrag bleiben überall zusammen. Dieselbe Stelle wie UC-159. | Klein |
| UC-159 | P2 | [Belegt] | Überall, wo ein Betrag in einem Satz steht: `Money.kt:18`, `PlanScreen.kt` | Die Zeile darf zwischen «CHF» und dem Betrag brechen. Sichtbar in Mein Plan (UC-031). (bekannt: BL-076) | Einmal an der zentralen Stelle lösen, die alle Beträge schreibt. | Klein |
| UC-032 | P2 | [Belegt] | Einstellungen, App-Sperre: `SettingsScreen.kt:123` | Der Erklärtext stösst auf 384 dp direkt an den Schalter. (bekannt: BL-021) | 16 dp Abstand. | Klein |
| UC-035 | P2 | [Belegt] | Erfassen, aufteilen: `EditBookingScreen.kt:936` | «Zweite Ka…» ist abgeschnitten, obwohl daneben die halbe Zeile leer ist. (bekannt: BL-020) | Der Text nutzt die ganze freie Breite. | Klein |
| UC-048 | P2 | [Belegt] | Jahresübersicht, aufgeklappter Monat: `YearScreen.kt:367` | Bis zu elf antippbare Zeilen sind nur 26 dp hoch. Man trifft leicht die falsche. (bekannt: BL-022) | 48 dp hoch und mit Pfeil (Challenge 3). | Mittel |
| UC-049 | P2 | [Wahrscheinlich] | Kategorien und Budgets, «Noch zu verteilen»: `CategoriesScreen.kt:230` | Die aufgeklappten Fixkosten sind rund 24 dp hoch und ohne Pfeil. (bekannt: BL-023) | 48 dp hoch und mit Pfeil (Challenge 3). | Klein |
| UC-050 | P2 | [Belegt] | Vermögen, Aufteilung im Kopf: `SavingsScreen.kt:658` | Drei bis vier Zeilen zu 36 dp ohne Abstand. Danebentippen öffnet das falsche Konto. (bekannt: BL-023) | Reine Anzeige ohne Antippen oder 48 dp. Erst nach Challenge 4 umsetzen (UC-155). | Klein |
| UC-051 | P2 | [Belegt] | Übersicht, Rückblick: `OverviewScreen.kt:713` | Antippbare Zeilen zu 36 dp direkt untereinander. (bekannt: BL-023) | 48 dp (Challenge 3). | Klein |
| UC-052 | P2 | [Belegt] | Rechnungen «Frei» und «Gespart»: `Common.kt:374` | Bis zu acht antippbare Zeilen zu 40 dp ohne Abstand. (bekannt: BL-023) | 48 dp, die Rechnung wird etwas länger (Challenge 3). | Klein |
| UC-054 | P2 | [Belegt] | Auswertung, Legende: `Charts.kt:269` | «Einnahmen» und «Ausgaben» sind rund 30 dp hoch und stehen direkt untereinander. (bekannt: BL-023) | 48 dp hoch (Challenge 3). | Klein |
| UC-055 | P2 | [Belegt] | Buchungen, Kopf: `BookingsScreen.kt:199` | «Einnahmen» und «in Bitcoin» sind 32 dp hoch, ohne Pfeil, direkt unter der antippbaren Hauptzahl. (bekannt: BL-023) | 48 dp und mit Pfeil (Challenge 3). | Klein |
| UC-056 | P2 | [Belegt] | Übersicht, Warnzeile im Kopf: `OverviewScreen.kt:349` | Die Warnung ist 32 dp hoch und liegt zwischen zwei anderen antippbaren Zeilen. (bekannt: BL-023) | 48 dp (Challenge 3). | Klein |
| UC-072 | P2 | [Belegt] | Alle Seiten mit Aktion neben dem Titel: `Common.kt:72` | «Alle», «Bearbeiten», «Neues Ziel» sehen aus wie eine zweite Überschrift. (bekannt: BL-026) | Mit Pfeil oder als kleiner Knopf (Challenge 2). | Mittel |
| UC-074 | P2 | [Belegt] | Jahresübersicht: `YearScreen.kt:282` | Ein Monat klappt beim Antippen auf, zeigt das aber nicht. In der Sparprojektion gibt es dafür einen Pfeil. (bekannt: BL-022) | Derselbe Klapp-Pfeil. | Klein |
| UC-085 | P2 | [Belegt] | Übersicht, Kopf: `OverviewScreen.kt:352` | «1 Fixkost ohne Termin» steht in Hellgold, kurz darunter «CHF 7'083 gespart» in Gold. (bekannt: BL-024) | Warnung in der hellen Minusfarbe, das Warnsymbol bleibt. | Klein |
| UC-086 | P2 | [Belegt] | Sparprojektion, Kopf: `ProjectionScreen.kt:134` | Auch «Du gibst CHF 200 mehr aus» steht in Gold wie Gespartes. (bekannt: BL-025) | Minus in der hellen Minusfarbe. | Klein |
| UC-117 | P2 | [Belegt] | Lange Eingabefenster: `InputSheet.kt:68` | Bei offener Tastatur liegt «Speichern» unter dem Rand, z. B. bei «Kategorie bearbeiten» und «Monatslohn» mit 13. Monatslohn. | Die Knöpfe stehen im Fenster fest unten, über der Tastatur. | Mittel |
| UC-118 | P2 | [Belegt] | Neue Fixkost, Eingabefenster: `ProjectionScreen.kt:904` | Beim Öffnen ist kein Feld aktiv. Jedes Mal ist ein zusätzlicher Tipp nötig, auch bei nur einem Feld. | Cursor gleich setzen bei «Neue Fixkost» und in Fenstern mit einem Feld (offene Frage B). | Mittel |
| UC-119 | P2 | [Belegt] | Buchungen, Suche: `Form.kt:297` | Die Lupe öffnet das Feld ohne Cursor. Es gibt kein ✕ zum Leeren, und die Suchtaste schliesst die Tastatur wohl nicht. | Cursor ins Feld, ✕ bei vorhandenem Text, Suchtaste schliesst die Tastatur. | Klein |
| UC-122 | P2 | [Belegt] | Ersteinrichtung, Lohn: `SetupScreen.kt:185` | Lohntag 45 und «Weiter»: Der Fehler steht am Ende der Seite, bei offener Tastatur unsichtbar. «Weiter» scheint nichts zu tun. | Fehler direkt am betroffenen Feld. Verwandt mit UC-116. | Klein |
| UC-130 | P2 | [Belegt] | Übersicht, Auswertung, Sparziele: `OverviewScreen.kt:117`, `Charts.kt`, `Goals.kt` | Wer etwas aufklappt, eine Unterseite öffnet und zurückkommt, findet es zugeklappt, und die Stelle ist verschoben. | Offenes bleibt offen, wie im Lohnmonat. Umfasst UC-149 bis UC-152, eine Umsetzung genügt. | Klein |
| UC-149 | P2 | [Belegt] | Übersicht, «Rechnung bis zum Lohn»: `OverviewScreen.kt:117` | Nach jedem angesehenen Posten ist die Rechnung wieder zu. | Bleibt offen. Gehört zu UC-130. | Klein |
| UC-150 | P2 | [Belegt] | Übersicht, «Fällig»: `OverviewScreen.kt:118` | «Alle 4 anzeigen» ist nach dem Speichern eines Postens wieder zu. Stört vor allem am Lohntag. | Bleibt offen. Gehört zu UC-130. | Klein |
| UC-131 | P2 | [Belegt] | Vermögen, nach unten ziehen: `SavingsScreen.kt:381`, `OverviewScreen.kt` | Ohne Verbindung verschwindet der Ladekreis wie bei Erfolg. Ein alter Bitcoin-Wert wirkt aktuell. | Kurze Meldung, z. B. «Kein neuer Kurs, Stand 30. Dez., 18:04», nur wenn man selbst aktualisiert. | Klein |
| UC-132 | P2 | [Belegt] | Bitcoin, Kurszeile: `OverviewScreen.kt:527` | Bei normaler Schrift steht «(neuer Kurs». Das Wort «unbestätigt» fehlt, der halbe Satz sagt das Gegenteil. Selten, nur nach einem grossen Kurssprung. | Hinweis auf eine eigene Zeile. | Klein |
| UC-133 | P2 | [Belegt] | Sparziel, Anlass, Kategorie, Bitcoin-Startbestand: `Goals.kt:273`, `OccasionScreens.kt`, `CategoriesScreen.kt`, `BtcOpeningDialog.kt` | «Speichern» ist grau, ohne zu sagen, was fehlt. Beim Erfassen ist der Knopf dagegen aktiv und zeigt den Fehler. (bekannt: BL-041) | In Fenstern mit mehreren Pflichtfeldern: Knopf aktiv, Fehler am Feld. | Mittel |
| UC-134 | P2 | [Belegt] | Sparziel, Bitcoin-Startbestand, «zurücklegen»: `Goals.kt:290`, `BtcOpeningDialog.kt`, `OverviewScreen.kt` | Bei einer ungültigen Eingabe wird nur die Beschriftung rot. Ein Text fehlt. | «Ungültiger Betrag» darunter, wie in den anderen Feldern. | Klein |
| UC-135 | P2 | [Belegt] | Alle Schalter: `Theme.kt:33` | Ein ausgeschalteter Schalter ist fast unsichtbar und wirkt gesperrt (Kontrast 1.37 statt 3, dunkel 1.52). | Rand und Punkt in kräftigerem Grau, einmal für alle Schalter. | Klein |
| UC-141 | P2 | [Belegt] | Eingabefenster, helle Darstellung: `InputSheet.kt:59` | Beim Öffnen wechselt die Uhr von Weiss zu Schwarz auf Nachtblau und ist nicht mehr lesbar. | Uhr und Symbole bleiben hell. | Klein |
| UC-143 | P2 | [Belegt] | Erfassen, erste Buchung: `Form.kt:199` | Ohne Buchungen zeigt die Auswahl sechs Kategorien nach Alphabet. «Lebensmittel» liegt hinter «Alle». | Solange weniger als vier Kategorien benutzt sind, alle zeigen. | Klein |
| UC-144 | P2 | [Belegt] | Übersicht, Lohnmonat, Sparprojektion nach der Einrichtung: `BudgetViewModel.kt:460` | Nur mit CHF 5'000 Lohn, ohne Fixkosten, steht in Gold «CHF 5'000 gespart … erwartet» und «Sparquote 100 %». | Statt der Zahl «Fixkosten fehlen noch» mit Pfeil zu Mein Plan (Challenge 5). | Mittel |
| UC-145 | P2 | [Belegt] | Übersicht nach der Einrichtung mitten im Lohnmonat: `BudgetApp.kt:362` | Der Lohn steckt schon im eingetragenen Kontostand, die App erwartet ihn trotzdem noch. Die goldene Zahl ist bis zum nächsten Lohn falsch. | Für diesen Monat keine erwartete Zahl zeigen (Challenge 5). | Mittel |
| UC-146 | P2 | [Belegt] | Übersicht ohne Buchungen: `OverviewScreen.kt:325`, `SetupScreen.kt` | Unter zwei Kontokacheln ist die halbe Seite leer. Kein Hinweis auf Fixkosten oder den nächsten Schritt. | Eine Karte mit «Fixkosten eintragen» und «Noch keine Buchungen», verschwindet von selbst. | Klein |
| UC-147 | P2 | [Belegt] | Ersteinrichtung, Lohn: `SetupScreen.kt:147`, `OverviewScreen.kt` | Der Lohntag heisst «freiwillig». Lässt man ihn weg, warnt die Übersicht, und «Frei bis zum Lohn» fehlt. | «Nötig für «Frei bis zum Lohn»» darunter schreiben. Die Warnung öffnet direkt die Eingabe. | Klein |
| UC-153 | P2 | [Belegt] | Sparziel: `Goals.kt:221` | Beim erreichten Ziel (1'800 von 1'800) bleibt «Einzahlen» der kräftige Knopf. | Bei erreichtem Ziel ist «Bezahlen» der kräftige Knopf. | Klein |
| UC-154 | P2 | [Belegt] | Einstellungen, automatische Sicherung: `SettingsScreen.kt:299`, `BudgetViewModel.kt` | Ein Tipp auf «Ausschalten» vergisst den Ordner, ohne Rückfrage und ohne Meldung. Die Sicherung ist das einzige Netz. | Kurze Rückfrage wie beim Passwortschutz. | Klein |
| UC-155 | P2 | [Belegt] | Vermögen: `SavingsScreen.kt:388` | Lohnkonto, Sparkonto und Bitcoin stehen mit Betrag im Kopf und gleich darunter nochmals unter «Konten». | Beträge nur einmal zeigen (Challenge 4). | Mittel |

### P3: Feinschliff und Prüfung (97)

| ID | Prio | Nachweis | Wo | Heute | Neu | Aufwand |
|---|---|---|---|---|---|---|
| UC-028 | P3 | [Belegt] | Vermögen, Verlauf: `Charts.kt:262` | Ab 130 % Schrift bricht der Monat unter der Kurve um, bei 200 % läuft er senkrecht. | Kurz schreiben: «Sep. 26». | Klein |
| UC-029 | P3 | [Belegt] | Sparprojektion, Diagramm: `ProjectionScreen.kt:653` | Bei doppelt so grosser Schrift liegen «300'000» und «200'000» übereinander. | Zahlen auslassen, die sich berühren, oder Diagramm höher. | Klein |
| UC-030 | P3 | [Belegt] | Fenster «Währung»: `CurrencySheets.kt:47` | Bei doppelt so grosser Schrift bricht «MX/N» um. | Kürzel bleibt auf einer Zeile. | Klein |
| UC-033 | P3 | [Belegt] | Einstellungen, «Mit Passwort schützen»: `SettingsScreen.kt:271` | Auch hier fehlt der Abstand zwischen Text und Schalter. (bekannt: BL-021) | 16 dp Abstand, gemeinsame Schalterzeile mit UC-032. | Klein |
| UC-034 | P3 | [Belegt] | Fenster «Sparkonto einrichten»: `SavingsAccountScreen.kt:138` | Der Text steht dicht am Schalter. | Gleiche Schalterzeile wie UC-032. | Klein |
| UC-036 | P3 | [Belegt] | Erfassen, Kategorie: `Form.kt:285` | «Alle» endet 8 dp vor dem Rand der Kacheln. (bekannt: BL-075) | Rechts bündig. Zusammen mit UC-066. | Klein |
| UC-037 | P3 | [Belegt] | Erfassen, aufteilen: `EditBookingScreen.kt:733` | «Nicht aufteilen» endet 8 dp vor dem Rand. (bekannt: BL-075) | Rechts bündig. Zusammen mit UC-068. | Klein |
| UC-038 | P3 | [Belegt] | Erfassen, Bitcoin: `EditBookingScreen.kt:652` | «Mit aktuellem Kurs schätzen» beginnt 4 dp neben den Feldern. (bekannt: BL-089) | Auf die gleiche Linie. | Klein |
| UC-039 | P3 | [Belegt] | Alle Seiten mit Aktion neben dem Titel: `Common.kt:71` | «Alle» und «Neu» enden 3 bis 4 dp weiter links als «Bearbeiten». | Gleiche rechte Kante. Zusammen mit UC-072. | Klein |
| UC-040 | P3 | [Belegt] | Erfassen, Übertrag, Fixkost, Filter: `Form.kt:483` | Der Umschalter im Kopf hat 20 dp Rand, in der Auswertung 24 dp. | Überall 24 dp. | Klein |
| UC-041 | P3 | [Belegt] | Ersteinrichtung: `SetupScreen.kt:189` | Felder stehen 24 dp vom Rand, «Weiter» 16 dp. | Alles auf 16 dp. | Klein |
| UC-042 | P3 | [Belegt] | Anlass, «Letzte Bewegungen»: `BookingRow.kt:95` | Neben «von 480.00» steht nur «Ferien & Reis…». | Datum in diesen Zeilen kürzer. Dieselbe Stelle wie UC-161, keine dritte Zeile. | Klein |
| UC-161 | P3 | [Belegt] | Buchungszeile bei geteilten Zahlungen und Fremdwährung: `BookingRow.kt:95` | «Mo., 21. Dez. · Ferien & Reis…» ist abgeschnitten. | Wochentag weglassen: «21. Dez. · Ferien & Reisen». Dieselbe Stelle wie UC-042. | Klein |
| UC-043 | P3 | [Belegt] | Übersicht, Kachel Bitcoin: `OverviewScreen.kt:436` | Auf 360 dp rutscht «+4.0 %» unter den Namen, die Reihe wird höher. Auf 384 dp passt es. | Eigener Platz für die Prozente. | Klein |
| UC-044 | P3 | [Belegt] | Mehrere Eingabefenster: `BalanceDialog.kt:53`, `Goals.kt`, `CategoriesScreen.kt` | Unter dem Feld ist Platz für einen Hinweis frei, auch wenn keiner da steht. Der Abstand ist je Fenster anders. (bekannt: BL-075) | Platz nur, wenn etwas darin steht. | Klein |
| UC-045 | P3 | [Belegt] | Sparprojektion: `ProjectionScreen.kt:425` | Der letzte Hinweis steht 8 dp vom Kartenrand statt 16 dp. | 16 dp. | Klein |
| UC-053 | P3 | [Belegt] | Sparkonto, Sparziel, Fixkost: `Common.kt:417` | Zeilen wie «Nächste Zahlung» sind 40 dp hoch. (bekannt: BL-023) | 48 dp (Challenge 3). | Klein |
| UC-057 | P3 | [Belegt] | Übersicht, «Vermögen» im Kopf: `OverviewScreen.kt:362` | Die Zeile ist 40 dp hoch. (bekannt: BL-066) | 48 dp (Challenge 3). | Klein |
| UC-058 | P3 | [Belegt] | Übersicht, Lohnmonat: `OverviewScreen.kt:639`, `SavingsScreen.kt` | «Buchen», «Betrag übernehmen» und «Nein» sind sichtbar 36 dp hoch, andere Zweitknöpfe 40 dp. Treffen lassen sie sich gut. (bekannt: BL-066) | Gleiche Höhe. Zusammen mit UC-101. | Klein |
| UC-059 | P3 | [Belegt] | Rechnung zu «Frei»: `OverviewScreen.kt:759` | «Fixkost ohne Termin fehlt» ist 40 dp hoch. (bekannt: BL-066) | 48 dp (Challenge 3). | Klein |
| UC-060 | P3 | [Wahrscheinlich] | Lohnmonat, Kopf: `SavingsScreen.kt:228` | «Aus Sparzielen bezahlt» ist rund 36 dp hoch. (bekannt: BL-066) | 48 dp (Challenge 3). | Klein |
| UC-061 | P3 | [Wahrscheinlich] | Lohnmonat, rote Budgetzeilen: `SavingsScreen.kt:466` | «Budget überschritten» und die Zeilen darunter sind rund 40 dp hoch. (bekannt: BL-066, BL-023) | 48 dp (Challenge 3). | Klein |
| UC-062 | P3 | [Belegt] | Jahresübersicht: `YearScreen.kt:333` | «Buchungen ansehen» ist 40 dp hoch. (bekannt: BL-022) | 48 dp. Zusammen mit UC-048. | Klein |
| UC-063 | P3 | [Belegt] | Jahresübersicht: `YearScreen.kt:277` | Die Monatszeilen sind 44 dp hoch. (bekannt: BL-022) | 48 dp. Zusammen mit UC-074. | Klein |
| UC-064 | P3 | [Wahrscheinlich] | Buchungen, kommende: `BookingsScreen.kt:225` | Der antippbare Monatstitel ist rund 40 dp hoch. (bekannt: BL-066) | 48 dp (Challenge 3). | Klein |
| UC-065 | P3 | [Belegt] | Alle Umschalter: `Form.kt:168` | Am Rand des Umschalters (3 dp oben und unten) passiert beim Tippen nichts. (bekannt: BL-066) | Die ganze Höhe reagiert. | Klein |
| UC-066 | P3 | [Belegt] | Erfassen, Kategorie: `Form.kt:284` | «Alle» ist 32 dp hoch, direkt über den Kacheln. (bekannt: BL-066) | 48 dp. Zusammen mit UC-036. | Klein |
| UC-067 | P3 | [Belegt] | Erfassen, Währung: `Form.kt:417` | «CHF» ist mit 32 dp klein zum Antippen. (bekannt: BL-066) | Grössere Fläche, gleiches Aussehen: Die Wahl bleibt bewusst unauffällig. | Klein |
| UC-068 | P3 | [Belegt] | Erfassen, aufteilen: `EditBookingScreen.kt:733` | «Nicht aufteilen» ist 32 dp hoch und wird beim Drücken eckig. (bekannt: BL-066) | Gleicher Baustein wie «Alle» (UC-066). | Klein |
| UC-069 | P3 | [Belegt] | Erfassen: `EditBookingScreen.kt:719` | «Auf zweite Kategorie aufteilen» ist 44 dp hoch. (bekannt: BL-066) | 48 dp. | Klein |
| UC-070 | P3 | [Belegt] | Einstellungen, Wochentage: `SettingsScreen.kt:207` | Die sieben Kreise sind 40 dp gross. (bekannt: BL-066) | Zusammen mit der gemeinsamen Auswahlform (UC-108). | Klein |
| UC-071 | P3 | [Wahrscheinlich] | Kategorie, Symbolauswahl: `CategoriesScreen.kt:541` | Die Felder sind 40 dp gross. (bekannt: BL-066) | 48 dp. | Klein |
| UC-073 | P3 | [Belegt] | Fixkost, Bitcoin: `FixedDetailScreen.kt:104`, `BitcoinScreen.kt` | «2026: 1'585.20» steht neben dem Titel wie sonst «Bearbeiten», löst aber nichts aus. | Summe in grauer Nebenschrift. Zusammen mit UC-072. | Klein |
| UC-075 | P3 | [Belegt] | Lohnmonat, Kategorie, Anlass: `SavingsScreen.kt:555`, `MonthBookings.kt` | Budgetzeilen öffnen eine Seite, sehen aber aus wie eine Anzeige. (bekannt: BL-067) | Kleiner Pfeil, wo der Platz reicht (Challenge 2). | Klein |
| UC-076 | P3 | [Belegt] | Lohnmonat, rote Hinweise: `SavingsScreen.kt:303` | «CHF 150 mehr verteilt als verfügbar» öffnet eine Seite, «Budget überschritten» klappt auf. Beides ohne Zeichen. (bekannt: BL-067) | Pfeil beziehungsweise Klapp-Pfeil. | Klein |
| UC-077 | P3 | [Belegt] | Lohnmonat und Buchungen, Kopf: `SavingsScreen.kt:543`, `BookingsScreen.kt` | Die Kopfzahlen sind antippbar, nur auf der Übersicht zeigt das ein Pfeil. (bekannt: BL-067) | Kleiner Pfeil wie auf der Übersicht (Challenge 2). | Klein |
| UC-078 | P3 | [Belegt] | Übersicht, Konten: `OverviewScreen.kt:446` | «Rückzahlungen» allein auf einer Zeile hat einen Pfeil, die anderen Kacheln nicht. (bekannt: BL-067) | Überall gleich, am ehesten ohne. | Klein |
| UC-079 | P3 | [Wahrscheinlich] | Erfassen, Rückerstattung: `EditBookingScreen.kt:877` | «Entlastet Kategorie» klappt auf, ohne Zeichen. (bekannt: BL-067) | Klapp-Pfeil. | Klein |
| UC-080 | P3 | [Belegt] | Kategorie bearbeiten: `CategoriesScreen.kt:531` | Beim Symbol steht «Ändern», eine Zeile höher ein Pfeil. (bekannt: BL-067) | Klapp-Pfeil statt Wort. | Klein |
| UC-081 | P3 | [Belegt] | Einstellungen, Uhrzeit: `SettingsScreen.kt:501` | Die Uhrzeit öffnet als einzige Auswahl ein Android-Menü und hat keinen Pfeil. (bekannt: BL-067, BL-089) | Zeile mit Pfeil und Fenster von unten. | Klein |
| UC-082 | P3 | [Belegt] | Sparprojektion, «Gerechnet wird mit»: `ProjectionScreen.kt:214` | Tippt man auf eine Zahl, landet man in Mein Plan. Der Pfeil steht nur auf der letzten Zeile. (bekannt: BL-067) | Nur die letzte Zeile ist antippbar. | Klein |
| UC-083 | P3 | [Belegt] | Übersicht, Auswertung: `OverviewScreen.kt:283`, `Charts.kt` | Neben «Alle 4 anzeigen» steht «+1» wie ein Betrag, in der Auswertung steht nichts. (bekannt: BL-067) | Beide mit Klapp-Pfeil, ohne «+1». | Klein |
| UC-084 | P3 | [Wahrscheinlich] | Vermögen, abgeschlossene Ziele: `Goals.kt:116` | Die Zeile öffnet das Ziel, hat aber keinen Pfeil. | Pfeil ergänzen. | Klein |
| UC-087 | P3 | [Belegt] | Übersicht, Jahresübersicht, Sparziele: `OverviewScreen.kt:685`, `YearScreen.kt`, `Goals.kt` | Gespartes ist im Kopf golden, im Rückblick und in der Tabelle grün. (bekannt: BL-072) | Eine Farbe (offene Frage A). | Klein |
| UC-088 | P3 | [Belegt] | Sperrbildschirm: `LockScreen.kt:139` | «Entsperren» ist ein goldener Text statt eines Knopfs. Gold ist sonst für Gespartes. (bekannt: BL-071) | Weisser Knopf, 52 dp hoch. | Klein |
| UC-089 | P3 | [Belegt] | Fixkost, Filter, Einstellungen: `Form.kt:346`, `SettingsScreen.kt`, `EditBookingScreen.kt` | Nicht gewählte Felder wie «monatlich» haben einen kaum sichtbaren Rand (Kontrast 1.14). Die Schrift ist gut lesbar. (bekannt: BL-069) | Graue Füllung statt Rand. Zusammen mit UC-108. | Klein |
| UC-090 | P3 | [Belegt] | Vermögen, Sparziele: `Goals.kt:172` | Der goldene Balken ist auf Weiss schwach (Kontrast 2.10). Der Betrag steht daneben. (bekannt: BL-073) | Dunkleres Gold auf hellem Grund prüfen. | Klein |
| UC-091 | P3 | [Belegt] | Auswertung, Kategorie: `Charts.kt:174`, `MonthBookings.kt` | Nicht gewählte Säulen sind etwas zu blass (2.78 hell, 2.99 dunkel statt 3). (bekannt: BL-073) | Etwas kräftiger. | Klein |
| UC-092 | P3 | [Belegt] | Sparprojektion: `ProjectionScreen.kt:663` | «Ziel» ist in der Legende durchgezogen, im Diagramm gepunktet. (bekannt: BL-070) | Legende mit demselben Muster. | Klein |
| UC-093 | P3 | [Belegt] | Sparprojektion: `ProjectionScreen.kt:652` | Die Zahl «0» deckt den Anfang der Kurven zu. (bekannt: BL-070) | Zahlen links neben das Diagramm, wie in der Auswertung. | Klein |
| UC-094 | P3 | [Belegt] | Passwort-Fenster: `BackupPassword.kt:44` | Die Einleitung ist schwarz, in allen anderen Fenstern grau. (bekannt: BL-088) | Grau. | Klein |
| UC-095 | P3 | [Belegt] | Buchungen, Wischen zum Löschen: `SwipeBookingRow.kt:88` | Das Rosa beim Löschen kommt von Android, nicht aus den Farben der App. Lesbar ist es. | Eigenes helles Rot festlegen. | Klein |
| UC-096 | P3 | [Belegt] | Eingabefenster: `Form.kt:118` | Rote Beschriftung auf grauem Feld liegt knapp unter dem Richtwert (4.34 statt 4.5). (bekannt: BL-074) | Rot minimal dunkler. | Klein |
| UC-097 | P3 | [Belegt] | Kategorien, Lohnmonat, Einstellungen: `CategoriesScreen.kt:324`, `SavingsScreen.kt`, `SettingsScreen.kt` | Sechs Karten sind anders gebaut als die übrigen. Heute sieht man es nicht. (bekannt: BL-091) | Überall derselbe Baustein. | Klein |
| UC-098 | P3 | [Belegt] | Mehrere Seiten, nur im Code: `OverviewScreen.kt:158`, `SavingsScreen.kt`, `Common.kt`, `BookingsScreen.kt` und weitere | Rundungen der Ecken sind einzeln eingetragen, nur 6 dp unter Kategorien weicht sichtbar ab. (bekannt: BL-092) | Werte aus dem Design-System. | Klein |
| UC-099 | P3 | [Belegt] | Mehrere Seiten, nur im Code: `OverviewScreen.kt:139`, `SavingsScreen.kt`, `BookingsScreen.kt`, `ProjectionScreen.kt` und weitere | Weiss ist einzeln eingetragen, im Kopf gibt es dadurch drei Grautöne. (bekannt: BL-093) | Farben aus dem Design-System. | Klein |
| UC-100 | P3 | [Belegt] | Auswertung, nur im Code: `Charts.kt:60` | Zwei Listen mit je sieben Diagrammfarben, die meisten unbenutzt. (bekannt: BL-093) | Nur die benutzten Farben, am richtigen Ort. | Klein |
| UC-101 | P3 | [Belegt] | Sparziel, Übersicht, Lohnmonat: `Goals.kt:222`, `OverviewScreen.kt`, `SavingsScreen.kt` | Sechs Zweitknöpfe sind von Hand gebaut und weichen leicht ab. (bekannt: BL-089) | Der gemeinsame Zweitknopf. | Klein |
| UC-102 | P3 | [Belegt] | Mehrere Seiten: `FixedDetailScreen.kt:94`, `SettingsScreen.kt`, `SetupScreen.kt`, `ProjectionScreen.kt` und weitere | Gleich wichtige Knöpfe sind 52, 48 oder 40 dp hoch. (bekannt: BL-089) | Eine Höhe für Hauptknöpfe, eine für Zweitknöpfe. Verwandt mit UC-156. | Mittel |
| UC-103 | P3 | [Belegt] | Auswahlfenster: `Common.kt:259`, `SettingsScreen.kt` | «Schliessen» ist in vier Fenstern dunkel, in «Währung» und «Fixkost» hell. (bekannt: BL-089) | Überall hell. Umfasst UC-158. | Klein |
| UC-158 | P3 | [Belegt] | Fenster «Stand vor SpendSense»: `SettingsScreen.kt:402` | «Schliessen» ist das Auffälligste, obwohl der Knopf nichts bestätigt. (bekannt: BL-089) | Heller Knopf. Gehört zu UC-103. | Klein |
| UC-104 | P3 | [Belegt] | Sparprojektion, Einstellungen, Einrichtung: `ProjectionScreen.kt:430`, `SettingsScreen.kt`, `SetupScreen.kt` | Aktionen am Ende einer Karte sehen dreimal verschieden aus. (bekannt: BL-089) | Eine Form. | Klein |
| UC-105 | P3 | [Belegt] | Mehrere Seiten: `Common.kt:404`, `OverviewScreen.kt`, `SavingsScreen.kt`, `BookingsScreen.kt` und weitere | Pfeile sind 12, 14 oder 16 dp gross, mit sechs verschiedenen Abständen. (bekannt: BL-090) | Zwei feste Grössen. | Mittel |
| UC-106 | P3 | [Belegt] | Lohnmonat, Übersicht, Sparprojektion: `SavingsScreen.kt:184`, `OverviewScreen.kt`, `ProjectionScreen.kt`, `Common.kt` | Klapp-Pfeile sind viermal eigens gebaut: Einer dreht sich, die anderen springen. (bekannt: BL-090) | Der gemeinsame Klapp-Pfeil. | Klein |
| UC-107 | P3 | [Wahrscheinlich] | Lohnmonat, Erfassen: `SavingsScreen.kt:315`, `EditBookingScreen.kt` | Fällt ein Budget weg, wächst wohl kurz der falsche Balken. (bekannt: BL-094) | Jede Zeile fest ihrem Eintrag zuordnen. | Klein |
| UC-108 | P3 | [Belegt] | Einstellungen, Einrichtung, Erfassen: `SettingsScreen.kt:210`, `SetupScreen.kt`, `ProjectionScreen.kt`, `EditBookingScreen.kt` | Wochentage sind einmal Kreise, einmal Felder mit Rand. (bekannt: BL-068) | Eine Form für «eines aus wenigen». | Mittel |
| UC-109 | P3 | [Belegt] | Alle vier Bereiche: `OverviewScreen.kt:169`, `SavingsScreen.kt`, `BookingsScreen.kt` | Die Hauptzahl ist auf Übersicht und Vermögen grösser als unter Lohnmonat und Buchungen und springt beim Wechsel. (bekannt: BL-087) | Überall gleich gross. | Klein |
| UC-110 | P3 | [Belegt] | Einstellungen, Vermögen: `SettingsScreen.kt:121`, `SavingsScreen.kt` | «App-Sperre» ist grösser und fetter als «Mit Passwort schützen» daneben. (bekannt: BL-087) | Eine Schrift für alle Zeilentitel. | Klein |
| UC-111 | P3 | [Belegt] | Ganze App: `Type.kt:27` | Der Bindestrich ist zu breit: «App - Sperre» statt «App-Sperre». (bekannt: BL-087) | Gleich breite Zeichen nur bei Beträgen. | Mittel |
| UC-112 | P3 | [Belegt] | Lohnmonat, Kategorie, Filter, Fällig: `SavingsScreen.kt:732`, `MonthBookings.kt`, `BookingFilter.kt`, `OverviewScreen.kt` | Angaben sind mit «·» aneinandergereiht, obwohl die Regel das nur in Buchungszeilen erlaubt. (bekannt: BL-084) | Eigene Zeile. Umfasst UC-162 bis UC-165. | Klein |
| UC-162 | P3 | [Belegt] | Lohnmonat, Fixkosten: `SavingsScreen.kt:732` | Datum und «Wofür» stehen mit «·» in einer Zeile, die abgeschnitten wird. (bekannt: BL-084) | «Wofür» auf eigener Zeile. Gehört zu UC-112, zusammen mit UC-020. | Klein |
| UC-163 | P3 | [Belegt] | Kategorie, Fixkosten: `MonthBookings.kt:358` | «monatlich · Wofür» in einer Zeile. (bekannt: BL-084) | Zwei Zeilen. Gehört zu UC-112. | Klein |
| UC-164 | P3 | [Belegt] | Übersicht, «Fällig»: `OverviewScreen.kt:572` | «22. Dez. · Wofür»: ein Grenzfall, weil die Zeile wie eine Buchung aussieht. (bekannt: BL-084) | Als Ausnahme festhalten (offene Frage E). Gehört zu UC-112. | Klein |
| UC-165 | P3 | [Belegt] | Buchungen, Filter: `BookingFilter.kt:179` | «Filter · 2» liest sich nicht als Anzahl. (bekannt: BL-084) | «Filter (2)». Gehört zu UC-112. | Klein |
| UC-113 | P3 | [Belegt] | Sparkonto, Bitpanda, Sparziel, Fixkost: `SavingsAccountScreen.kt:59` | Leere Seiten zeigen ihren Satz mal in einer Karte, mal ohne. (bekannt: BL-045) | Immer in der Karte, die sonst die Liste enthält. | Klein |
| UC-114 | P3 | [Belegt] | Vermögen, Konten: `OccasionScreens.kt:162` | «Sparkonto einrichten» hat als einzige Zeile kein Symbol und beginnt weiter links. | Symbol davor. | Klein |
| UC-115 | P3 | [Belegt] | Nur im Code: `Common.kt:41`, `YearScreen.kt`, `Form.kt` | Ein unbenutzter Titel-Baustein und zwei veraltete Kommentare. (bekannt: BL-095) | Entfernen. | Klein |
| UC-120 | P3 | [Wahrscheinlich] | Masken mit mehreren Feldern: `Form.kt:104` | Ob die Tastatur «Weiter» oder «Fertig» zeigt, legt die App nur beim Erfassen fest. | «Weiter» bis zum vorletzten Feld, «Fertig» beim letzten. Auf dem Handy prüfen. | Klein |
| UC-121 | P3 | [Belegt] | Sicherung mit Passwort: `BackupPassword.kt:93`, `BitpandaKeyDialog.kt` | Beim Eintippen stehen nur Punkte, ein Tippfehler ist nicht zu erkennen. | Auge zum Anzeigen im Feld. | Klein |
| UC-127 | P3 | [Belegt] | Jahresübersicht, Auswertung «Jahr»: `Common.kt:206` | Vorgelesen heissen die Pfeile «Vorheriger Monat», obwohl sie Jahre wechseln. Ein falscher Text, kein Ausbau der Vorlesefunktion. | «Vorheriges Jahr», «Nächstes Jahr». | Klein |
| UC-136 | P3 | [Belegt] | Erfassen, Favoriten: `EditBookingScreen.kt:611` | Ein Favorit lässt sich nur durch langes Drücken entfernen. Das steht nirgends. | Gefüllter Stern in der Buchung entfernt ihn auch. Langes Drücken bleibt. | Mittel |
| UC-137 | P3 | [Belegt] | Ersteinrichtung: `SetupScreen.kt:154` | «13. Monatslohn» reagiert nur auf dem Schalter, nicht auf dem Text. | Die ganze Zeile schaltet. | Klein |
| UC-138 | P3 | [Belegt] | Fixkost nach einem Neustart durch Android: `BudgetApp.kt:550` | Gibt es die Fixkost nicht mehr, bleibt die Seite leer. | «Fixkost gelöscht» anzeigen. | Klein |
| UC-139 | P3 | [Wahrscheinlich] | App-Sperre, Bitcoin, wenn Animationen im Handy aus sind: `BudgetApp.kt:134`, `OverviewScreen.kt` | Die Fingerabdruck-Abfrage wartet trotzdem 1.9 Sekunden, und beim Laden des Kurses bewegt sich nichts. | In diesem Fall ohne Wartezeit und mit «Kurs wird geladen …». Sonst bleiben die 1.9 Sekunden wie entschieden. | Klein |
| UC-142 | P3 | [Belegt] | Erfassen, Fremdwährung: `EditBookingScreen.kt:568` | «= CHF 15.10» bleibt bei «Beträge verbergen» lesbar. Der selbst eingetippte Betrag steht direkt darüber ebenfalls. | Verbergen wie jeden fertigen Text (offene Frage C). | Klein |
| UC-151 | P3 | [Belegt] | Auswertung: `Charts.kt:75` | «Alle … anzeigen» ist nach dem Öffnen eines Geschäfts wieder zu. | Bleibt offen. Gehört zu UC-130. | Klein |
| UC-152 | P3 | [Belegt] | Vermögen, abgeschlossene Ziele: `Goals.kt:80` | Nach dem Ansehen eines Ziels ist die Liste wieder zu. | Bleibt offen. Gehört zu UC-130. | Klein |
| UC-156 | P3 | [Belegt] | Einstellungen: `SettingsScreen.kt:287` | «Daten sichern» und «Ordner wählen» sind beide dunkel und gleich stark. | «Ordner wählen» hell, wie in der Einrichtung. | Klein |
| UC-157 | P3 | [Belegt] | Erfassen: `EditBookingScreen.kt:586` | «Und nächste» ist gleich breit wie «Speichern» und sagt nicht, dass gespeichert wird. (bekannt: BL-082) | «Speichern» breiter, klarerer Text auf dem anderen Knopf. | Klein |
| UC-160 | P3 | [Wahrscheinlich] | Kategorie: `SubPage.kt:63`, `MonthBookings.kt` | «Krankenkasse & Gesundheit» neben «Budget ändern» braucht rechnerisch 390 dp und endet auf 384 dp wohl mit «…». | Aktion kurz «Budget» nennen. | Klein |
| UC-166 | P3 | [Belegt] | Jahresübersicht, Sparprojektion, Budgets: `YearScreen.kt:256`, `ProjectionScreen.kt`, `CategoriesScreen.kt` | «So wird gerechnet» ist ein einziger Absatz, in der Jahresübersicht rund 20 Zeilen. | Absätze mit fettem Anfang, gleicher Inhalt. | Klein |
| UC-167 | P3 | [Belegt] | Vermögen, Verlauf: `Charts.kt:197` | Ohne Kurs steht «Kurve ab dem ersten Bitcoin-Kurs», auch ohne Bitcoin. | «Kurve ab nächstem Monat». | Klein |
| UC-168 | P3 | [Belegt] | Mein Plan ohne Fixkosten: `PlanScreen.kt:137` | Die leere Karte nennt Beispiele, reagiert aber nicht auf Antippen. | Ganze Karte antippbar, wie beim leeren Sparziel. | Klein |
| UC-169 | P3 | [Belegt] | Mein Plan ohne Lohn: `PlanScreen.kt:77` | «Trage zuerst deinen Monatslohn ein» ist antippbar, sieht aber aus wie Text. | Weisser Knopf wie in der Sparprojektion. | Klein |
| UC-170 | P3 | [Belegt] | Mein Plan, Buchungen, Jahresübersicht ohne Angaben: `PlanScreen.kt:196` | Es steht «-0», «-0.00» oder grün «+0.00». | «–» oder 0.00 ohne Vorzeichen. | Klein |
| UC-171 | P3 | [Belegt] | Erster Start: `Lang.kt:30` | Die App startet immer deutsch, umstellen geht erst nach der Einrichtung. | Sprache des Handys übernehmen, falls Englisch oder Spanisch (offene Frage D). | Klein |
| UC-172 | P3 | [Belegt] | Buchungen, dann «+»: `EditBookingScreen.kt:96` | Wer den November ansieht und eine Buchung nachträgt, muss im Kalender nochmals zurückblättern. | «Heute» bleibt vorgewählt, der Kalender öffnet im angesehenen Monat. | Klein |

## Anhang: Rohfunde Pass 1–3

### Pass 0: Vorbereitung

**Quartal:** `2027-q1` wie beim Funktions-Audit vom 30.12.2026, damit beide Audits zusammengehören. Nach Kalender wäre es noch `2026-q4`.

**Grundlagen**

| Datei | Vorhanden |
|---|---|
| `CLAUDE.md` | ja |
| `docs/ui-standards.md` | ja |
| `docs/entscheidungen.md` (mit «Nicht umsetzen») | ja |
| `audit-config.json` | **nein**, in Pass 1 unter «Blinde Flecken» vermerken |

**Alte UX-Berichte:** `docs/audit-master.md`, `docs/audit-claude.md` und `docs/audit-gemini.md` gab es auf `main` nicht mehr. Es war nichts zu übertragen und nichts zu löschen. Die Funde des abgebrochenen Audits stehen in `docs/backlog.md` unter «Aus dem alten Audit, unbestätigt» (BL-Nummern und Einzelfunde, App-Stand `04ec297`).

**Andere alte Dokumente:** `docs/brief-*`, `docs/erweiterungen-*`, `docs/optimierung-*` und `docs/backlog-erledigt.md` gibt es nicht. Die drei Berichte `docs/func-audit-*.md` gehören zum Funktions-Audit und bleiben unberührt.

**Hinweise für Pass 1**

- Alte Funde neu prüfen und mit «bekannt: BL-…» vermerken. Seit `04ec297` hat sich der App-Code in 64 Dateien geändert (Pull Requests 142 bis 155), Zeilennummern und Funde können überholt sein.
- Die Tests stellen 384 dp und 411 dp Breite ein. Tests mit 360 dp oder grosser Schrift gibt es nicht, ebenso keine Screenshot-Tests (weder Paparazzi noch Roborazzi).
- In der Sandbox ist kein Android SDK eingerichtet. Bilder entstehen über GitHub Actions auf dem Wegwerf-Branch `tmp/screenshots`, der nie zusammengeführt wird.
- Offene Fragen im Backlog, die diesen Bereich betreffen und nicht entschieden sind: Aktionen neben Titeln (Frage 3), 48-dp-Zeilen (Frage 4), Gold oder Grün für Gespartes (Frage 5).

### Pass 1: Layout, Geometrie, Design-System

**Ergebnis:** 115 Rohfunde (`UC-001` bis `UC-115`), davon 0 P0, 9 P1, 32 P2, 74 P3. 84 davon waren schon als BL-Nummer im Backlog und sind hier am heutigen Code neu geprüft, 31 sind neu. Die Prioritäten sind vorläufig, Pass 4 fasst zusammen.

**Das Wichtigste vorweg:** Bei 384 dp und normaler Schrift ist die App aufgeräumt. Alle neun P1-Funde entstehen bei 200 % Schrift. Wie dringend sie sind, hängt davon ab, welche Schriftgrösse auf dem Handy eingestellt ist (siehe «Offene Fragen»).

#### Messergebnisse

**Bilder:** 630 Bilder mit erfundenen Beträgen, erstellt mit Robolectric über GitHub Actions auf dem Wegwerf-Branch `tmp/screenshots` (Seiten: Lauf 52944635693, Fenster: Lauf 52947320645). Ablage: Projektordner `audit-ux-2027-q1/pass-1/`. Die Bildnamen in den Funden beziehen sich darauf.

| Kürzel | Breite | Schrift | Darstellung | Bilder |
|---|---|---|---|---|
| `H384` / `D384` | 384 dp | 100 % | hell / dunkel, ganze Seite | 49 / 49 |
| `H360` | 360 dp | 100 % | hell, ganze Seite | 49 |
| `H384F130` | 384 dp | 130 % | hell, ganze Seite | 49 |
| `H360F200` | 360 dp | 200 % | hell, ganze Seite | 49 |
| `S384`, `D360`, `S360F200` | 384 / 360 dp | 100 / 100 / 200 % | nur der sichtbare Bildschirm | je 20 |
| `B600`, `B840`, `Q832` | 600, 840, 832 dp quer | 100 % | nur der sichtbare Bildschirm | je 20 |
| `FH384`, `FD384` | 384 dp | 100 % | Eingabefenster hell / dunkel | je 53 |
| `FH360F130`, `FH360F200` | 360 dp | 130 / 200 % | Eingabefenster | je 53 |
| `FQ832` | 832 dp quer | 100 % | Eingabefenster | 53 |

In den Reihen `S384`, `D360`, `S360F200`, `B600`, `B840` und `Q832` zeigen die Bilder «Einstellungen» in Wahrheit die Übersicht (falsche Beschriftung im Test).

**Kontrast, hell** (gerechnet nach WCAG aus den Farbwerten in `ui/theme/`, Richtwert 4.5 für Text, 3 für grosse Schrift und Bedienelemente)

| Paar | Kontrast | Urteil |
|---|---|---|
| Haupttext auf Karte | 15.97 | gut |
| Nebentext auf Karte / Seite / grauem Feld | 5.93 / 5.49 / 5.20 | gut |
| Rot auf Karte / Seite / grauem Feld | 4.95 / 4.58 / 4.34 | auf dem Feld knapp darunter |
| Grün auf Karte / Seite | 5.32 / 4.92 | gut |
| Goldschrift (`GoldInk`) auf Karte / Seite | 5.06 / 4.68 | gut |
| Im Kopf: Nebentext, Gold, Warnung, Grün, Rot | 8.01, 7.60, 9.88, 9.20, 7.00 | gut |
| Zweitknopf, Schrift | 12.99 | gut |
| Platzhalter «0.00» im Kopf | 3.04 | grosse Schrift, genügt |
| Goldbalken auf Spur, Goldlinie auf Karte | 1.84, 2.10 | zu schwach |
| Nicht gewählte Säulen, Ziellinie | 2.78 | knapp zu schwach |
| Haarlinien (`outline`) auf Karte / Seite | 1.37 / 1.27 | nur Zierde |
| Diagramm: zweite Farbe, Linie «wie heute» | 5.55, 3.10 | gut |

**Kontrast, dunkel**

| Paar | Kontrast | Urteil |
|---|---|---|
| Nebentext auf Karte / Seite / grauem Feld | 6.86 / 8.21 / 5.78 | gut |
| Rot, Grün, Gold auf Karte | 6.92, 7.94, 7.44 | gut |
| Knopfschrift, Zweitknopf | 10.64, 8.35 | gut |
| Platzhalter «0.00» im Kopf | 2.80 | knapp unter 3, bekannt als BL-103 (K-13), bewusst schwach |
| Nicht gewählte Säulen | 2.99 | praktisch am Richtwert |
| Goldbalken, zweite Diagrammfarbe | 6.27, 6.11 | gut |

**Tippflächen:** Wo «Gemessen» steht, stammt die Grösse aus dem Layout-Lauf bei 384 dp. «Rund» heisst aus dem Code gerechnet. Richtwert 48 dp, unter 24 dp liegt nichts eindeutig.

#### A. Grosse Schrift: Zahlen und Knöpfe gehen verloren

**UC-001 · Kontokacheln zeigen bei grosser Schrift falsche Beträge**  
`[Belegt]` · **P1** · bekannt: BL-012 (G-01)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:444`, `AccountGrid`
- **Zitat:** `Text(fmt(t.amount, withCurrency = false), style = MaterialTheme.typography.bodyLarge`
- **Bild:** `H360F200-Übersicht.jpg`
- **Heute:** Bei 200 % Schrift und 360 dp steht «16'229» statt «16'229.15», «3'500.» und «1'456.». Der Text darf nicht umbrechen und wird ohne Zeichen abgeschnitten.
- **Warum es stört:** Ein abgeschnittener Kontostand sieht aus wie eine richtige Zahl. Das ist der schlimmste Fall bei einer Geld-App.
- **Vorschlag:** Den Betrag mit `FitText` verkleinern statt abschneiden, oder ab 130 % Schrift eine Kachel pro Zeile.

**UC-002 · Jahresübersicht schneidet Tausender ab**  
`[Belegt]` · **P1** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/YearScreen.kt:292`, `MonthLine`
- **Zitat:** `Text(fr(inc), style = st, color = color, modifier = Modifier.weight(1f), textAlign = TextAlign.End, maxLines = 1)`
- **Weitere Stellen:** `YearScreen.kt:293`, `YearScreen.kt:295`
- **Bild:** `H360F200-Jahr.jpg`
- **Heute:** Bei 200 % steht «12'00» statt «12'000», ohne «…». Der Monatsname belegt fest 48 dp, für drei Spalten bleibt zu wenig.
- **Warum es stört:** Aus zwölftausend wird optisch zwölfhundert.
- **Vorschlag:** `FitText` für alle drei Spalten, bei sehr grosser Schrift die Werte untereinander.

**UC-003 · Bitcoin-Liste schneidet Menge und Datum ab**  
`[Belegt]` · **P1** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/BitcoinScreen.kt:126`, `MoveRow`
- **Zitat:** `if (LocalHideAmounts.current) "•••• BTC" else Btc.format(sats), style = MaterialTheme.typography.bodySmall`
- **Weitere Stellen:** `BitcoinScreen.kt:125`
- **Bild:** `H360F200-Bitcoin.jpg`
- **Heute:** Bei 200 % steht «0.001» statt «0.00126460 BTC» und «Fr.,» statt «Fr., 25. Dez.».
- **Warum es stört:** Die Menge ist falsch lesbar, das Datum fehlt ganz.
- **Vorschlag:** Bei wenig Platz Menge und Kurs auf eigene Zeilen über die ganze Breite.

**UC-004 · Kategorienliste schneidet Fixkosten-Beträge ab**  
`[Belegt]` · **P1** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt:348`, `CategoryCard`
- **Zitat:** `color = MaterialTheme.colorScheme.onSurfaceVariant, softWrap = false)`
- **Bild:** `H360F200-Kategorien.jpg`
- **Heute:** Bei 200 % steht «Fixkosten CHF 1'74» statt «Fixkosten CHF 1'745 / Mt.».
- **Warum es stört:** Wieder ein Betrag, der falsch gelesen wird.
- **Vorschlag:** Den Umbruch erlauben (`softWrap = false` weglassen).

**UC-005 · «Nein» verschwindet bei grosser Schrift ganz**  
`[Belegt]` · **P1** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:774`, `FixedMonthCard`
- **Zitat:** `onClick = { onKeep(it.cost.id, it.amount, it.month ?: month) }, contentPadding = pad`
- **Bild:** `H360F200-Lohnmonat.jpg`
- **Heute:** Bei einer abweichenden Fixkost stehen «Betrag übernehmen» und «Nein» nebeneinander. Bei 200 % und 360 dp ist nur noch «Betrag übernehme» zu sehen, «Nein» liegt ausserhalb.
- **Warum es stört:** Man kann den neuen Betrag nur noch annehmen, nicht mehr ablehnen.
- **Vorschlag:** `FlowRow` statt `Row`: «Nein» rutscht auf die nächste Zeile.

**UC-006 · Eingabezeilen verlieren den Wert, teils auch den Pfeil**  
`[Belegt]` · **P1** · bekannt: BL-015 (G-05, G-06)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/Form.kt:324`, `FormRow`
- **Zitat:** `overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(start = 12.dp)`
- **Weitere Stellen:** `Form.kt:320`
- **Bild:** `FH360F200-F01-Gilt_ab.jpg`, `FH360F200-F12-Gilt_ab.jpg`, `FH360F200-F07-Fixkost.jpg`, `FH360F200-F52-Anlass.jpg`
- **Heute:** Bei 200 % steht unter «Nächste Zahlung» nur «…», unter «Letzte Zahlung» «Un…». Mit einer Zusatzzeile fehlt der Wert ganz: Bei «Gilt ab» und «Lohntag» sind Wert und Pfeil weg, der Zusatz läuft über den Rand («Bis Dezember 2026: 100.0»).
- **Warum es stört:** Man sieht nicht, ab wann ein Betrag gilt oder an welchem Tag der Lohn kommt.
- **Vorschlag:** Beschriftung und Zusatz dürfen umbrechen, der Wert rutscht bei wenig Platz auf eine eigene Zeile, der Pfeil hat immer Platz.

**UC-007 · «Gilt ab» ist schon bei normaler Schrift abgeschnitten**  
`[Belegt]` · **P2** · bekannt: BL-015 (dort nur für grosse Schrift)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt:701`, `ValidFrom`
- **Zitat:** `sub = from?.let { tr("Bis {0}: {1}", Dates.month(it.minusMonths(1)), before(it)) },`
- **Bild:** `FH384-F12-Gilt_ab.jpg`
- **Heute:** Im Fenster «Monatslohn» steht bei 384 dp und normaler Schrift «Gilt ab … Januar …», das Jahr fehlt. Der Zusatz «Bis Dezember 2026: wie Monatslohn» nimmt den Platz weg.
- **Warum es stört:** Genau die Angabe, die man hier wählt, ist nicht lesbar. Betroffen ist Yannics Bildschirmbreite.
- **Vorschlag:** Wie im vorherigen Fund, der Wert bekommt zuerst Platz, der Zusatz bricht um.

**UC-008 · Umschalter schneiden Wörter ab**  
`[Belegt]` · **P1** · bekannt: BL-014 (G-03, G-04)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/Form.kt:174`, `FormSegments`
- **Zitat:** `label, style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false,`
- **Bild:** `S360F200-Erfassen-oben.jpg`, `H360F200-Uebertrag.jpg`, `H360F200-Fixkost-Formular.jpg`
- **Heute:** Bei 200 %: «Ausgab», «Einnahn», «Gester», «Andere», «Deutsc», «Karte / Las», «Aufs Sparko». Es gibt kein «…», der Text endet am Feldrand.
- **Warum es stört:** Der Baustein steckt auf fast jeder Eingabeseite. «Vom Sparko» und «Aufs Sparko» sind kaum zu unterscheiden.
- **Vorschlag:** Schrift im Umschalter bei Platzmangel verkleinern (`FitText`), alle Felder gleich.

**UC-009 · «Sicherung wiederherstellen» wird zu «Sicherung»**  
`[Belegt]` · **P1** · bekannt: BL-089 (dort nur wegen der Höhe)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt:249`, `SettingsScreen`
- **Zitat:** `modifier = Modifier.fillMaxWidth().height(48.dp),`
- **Weitere Stellen:** `SettingsScreen.kt:253`
- **Bild:** `H360F200-Einstellungen.jpg`
- **Heute:** Der Knopf ist fest 48 dp hoch. Bei 200 % bricht der Text um, die zweite Zeile ist unsichtbar: Es bleibt «Sicherung», direkt unter «Daten sichern».
- **Warum es stört:** Zwei Knöpfe, die fast gleich heissen, aber das Gegenteil tun. Beim Wiederherstellen werden Daten ersetzt.
- **Vorschlag:** `heightIn(min = 52.dp)` statt `height(48.dp)`.

**UC-010 · Einrichtung: Knöpfe mit fester Höhe schneiden Text ab**  
`[Belegt]` · **P2** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SetupScreen.kt:194`, `SetupScreen`
- **Zitat:** `modifier = Modifier.fillMaxWidth().height(52.dp),`
- **Weitere Stellen:** `SetupScreen.kt:191`, `SetupScreen.kt:194`, `SetupScreen.kt:197`, `SetupScreen.kt:179`
- **Bild:** `S360F200-Einrichtung-1.jpg`
- **Heute:** Bei 200 % steht auf der ersten Seite «Sicherung wiederher-», der Rest ist abgeschnitten.
- **Warum es stört:** Wer das Handy wechselt, braucht genau diesen Knopf.
- **Vorschlag:** `heightIn(min = 52.dp)` für alle vier Knöpfe.

**UC-011 · Weitere Knöpfe mit fester Höhe**  
`[Wahrscheinlich]` · **P2** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/FixedDetailScreen.kt:94`, `FixedDetailScreen`
- **Zitat:** `vertical = 12.dp).height(48.dp)) {`
- **Weitere Stellen:** `RepaymentsScreen.kt:62`
- **Heute:** Die Knöpfe «Zahlung vom … buchen» (Fixkost) und «… erhalten» (Rückzahlungen) haben eine feste Höhe und eine Zeile ohne Umbruch.
- **Warum es stört:** Bei grosser Schrift fehlt das Ende des Texts, beim zweiten Knopf der Betrag.
- **Vorschlag:** `heightIn(min = 52.dp)` und Umbruch erlauben.

**UC-012 · «Verwerfen» und «Weiter bearbeiten» sind abgeschnitten**  
`[Belegt]` · **P1** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/AskSheet.kt:37`, `AskSheet`
- **Zitat:** `maxLines = 1, softWrap = false`
- **Bild:** `FH360F200-F45-Eingaben_verwerfen_.jpg`
- **Heute:** Bei 200 % steht «Verwerf» und «Weiter bearl».
- **Warum es stört:** Es ist die Rückfrage, bei der Eingaben verloren gehen können.
- **Vorschlag:** Knöpfe bei Platzmangel untereinander oder Schrift verkleinern.

**UC-013 · Fenster-Knöpfe brechen mitten im Wort und werden ungleich hoch**  
`[Belegt]` · **P2** · bekannt: BL-076 (G-11)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/InputSheet.kt:99`, `SheetBody`
- **Zitat:** `Box(Modifier.weight(1f), propagateMinConstraints = true) { dismissButton() }`
- **Bild:** `FH360F200-F00-Bitcoin_Sparplan.jpg`, `FH360F200-F28-Ferien_zurücklegen.jpg`
- **Heute:** Bei 200 % steht «Abbre-/chen» neben einem niedrigeren «Speichern». «Übersprin-gen» braucht drei Zeilen und stösst oben und unten an, «Überneh-men» ebenso.
- **Warum es stört:** Betrifft fast jedes Eingabefenster. Die Knöpfe wirken beschädigt und stehen nicht mehr auf einer Linie.
- **Vorschlag:** Zeile mit `IntrinsicSize.Min` für gleiche Höhe, Beschriftung mit `FitText`, sonst Knöpfe untereinander.

**UC-014 · Sparziel: «Einzahlen», «Bezahlen», «Abheben» abgeschnitten**  
`[Belegt]` · **P2** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt:223`, `GoalScreen`
- **Zitat:** `enabled = goal.saved > 0, contentPadding = pad, modifier = Modifier.weight(1f)) { Text(tr("Abheben")`
- **Weitere Stellen:** `Goals.kt:221`, `Goals.kt:222`
- **Bild:** `H360F200-Sparziel.jpg`
- **Heute:** Drei Knöpfe teilen sich eine Zeile, bei 200 % steht «Einzahl», «Bezahl», «Abhebe».
- **Warum es stört:** Die Hauptaktionen der Seite sind verstümmelt.
- **Vorschlag:** `FlowRow` oder `FitText`.

**UC-015 · Weitere abgeschnittene Knöpfe bei grosser Schrift**  
`[Belegt]` · **P2** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:828`, `ReviewCard`
- **Zitat:** `Text(tr("Abgleichen"), maxLines = 1, softWrap = false)`
- **Weitere Stellen:** `OverviewScreen.kt:829`, `EditBookingScreen.kt:586`, `BookingFilter.kt:252`
- **Bild:** `H360F200-Übersicht.jpg`, `S360F200-Erfassen-oben.jpg`, `H360F200-Filter.jpg`
- **Heute:** Bei 200 %: «Abgleic» im Rückblick, «Und nächs» beim Erfassen, «Zurücksetz» und «136 anzeig» im Filter.
- **Warum es stört:** Jeder dieser Texte endet ohne «…» am Rand.
- **Vorschlag:** Gemeinsamer Baustein für zwei Knöpfe nebeneinander, der bei Platzmangel verkleinert oder stapelt.

**UC-016 · Monatswahl verliert das Jahr**  
`[Belegt]` · **P2** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Common.kt:216`, `MonthSwitcher`
- **Zitat:** `if (sub != null) Text(sub, style = MaterialTheme.typography.bodySmall, color = muted, maxLines = 1)`
- **Bild:** `S360F200-Lohnmonat-oben.jpg`
- **Heute:** Bei 200 % steht «22. Dez. – 21. Jan.» statt «… 2027».
- **Warum es stört:** Die Zeitspanne überspannt zwei Jahre, das Jahr ist nötig.
- **Vorschlag:** Zwei Zeilen erlauben.

**UC-017 · «Ziel 20 % voraussichtlich» ohne Schluss**  
`[Belegt]` · **P2** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:214`, `SavingsScreen`
- **Zitat:** `style = MaterialTheme.typography.bodyMedium, maxLines = 1,`
- **Weitere Stellen:** `SavingsScreen.kt:229`
- **Bild:** `S360F200-Lohnmonat-oben.jpg`
- **Heute:** Bei 200 % fehlt das letzte Wort «erreicht». Bei «verfehlt» wäre es dasselbe Bild.
- **Warum es stört:** Ob das Ziel erreicht oder verfehlt ist, steht genau im fehlenden Wort.
- **Vorschlag:** Umbruch erlauben, wie bei der Sparquote darüber.

**UC-018 · «Bitcoin gekauft» wird zu «Bitcoin»**  
`[Belegt]` · **P2** · bekannt: BL-018 (G-09)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:544`, `MiniStat`
- **Zitat:** `color = Color.White.copy(alpha = 0.7f), maxLines = 1)`
- **Bild:** `H384F130-Lohnmonat.jpg`, `S360F200-Lohnmonat-oben.jpg`
- **Heute:** Schon bei 130 % und 384 dp fehlt «gekauft», bei 200 % auch der Schluss von «Einnah-» und «Ausga-».
- **Warum es stört:** «Bitcoin 100.00» liest sich wie ein Bestand.
- **Vorschlag:** Zwei Zeilen erlauben, alle drei Beträge unten ausrichten.

**UC-019 · Kleine Zahlen im selben Kopf werden verschieden gross**  
`[Belegt]` · **P2** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:545`, `MiniStat`
- **Zitat:** `FitText(ch.privat.budget.ui.money(amount, withCurrency = false), style = MaterialTheme.typography.titleMedium`
- **Bild:** `S360F200-Lohnmonat-oben.jpg`
- **Heute:** Jede Zahl schrumpft für sich: Bei 200 % sind «6'200.00» und «2'611.38» deutlich kleiner als «100.00» daneben.
- **Warum es stört:** Der kleinste Betrag wirkt am wichtigsten.
- **Vorschlag:** Gemeinsame Schriftgrösse für alle drei.

**UC-020 · «Bezahlt 429.00 statt …» ohne den geplanten Betrag**  
`[Belegt]` · **P2** · bekannt: BL-016 (G-07)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:733`, `FixedMonthCard`
- **Zitat:** `style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellip`
- **Bild:** `H384F130-Lohnmonat.jpg`
- **Heute:** Schon bei 130 % endet die Zeile mit «statt 3…».
- **Warum es stört:** Gefragt wird, ob der neue Betrag gelten soll. Der alte ist dafür nötig.
- **Vorschlag:** Diese Zeile darf zweizeilig werden.

**UC-021 · Betrag und Prozent kleben zusammen**  
`[Belegt]` · **P2** · bekannt: BL-017 (G-08)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:664`, `SplitRow`
- **Zitat:** `modifier = Modifier.width(52.dp), textAlign = androidx.compose.ui.text.style.TextAlign.End)`
- **Bild:** `H384F130-Vermögen.jpg`, `H360F200-Vermögen.jpg`
- **Heute:** Die Prozentspalte ist fest 52 dp breit. Bei 130 % berühren sich «16'229.15» und «77 %», bei 200 % steht «1'456.147 %».
- **Warum es stört:** «1'456.147 %» ist unlesbar und wirkt wie eine andere Zahl.
- **Vorschlag:** `widthIn(min = 52.dp)` und 12 dp Abstand.

**UC-022 · Budgetnamen werden senkrecht zusammengedrückt**  
`[Belegt]` · **P2** · bekannt: BL-076 (G-14)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:564`, `BudgetRow`
- **Zitat:** `ch.privat.budget.ui.money(spent, withCurrency = false) + " / " + ch.privat.budget.ui.money(budget, withCurrency = fals`
- **Bild:** `H360F200-Lohnmonat.jpg`, `H384F130-Lohnmonat.jpg`
- **Heute:** Der Betrag nimmt immer seine volle Breite. Bei 200 % bleibt für «Alle Jahresbudgets» nur eine Spalte von ein bis zwei Buchstaben, bei 130 % bricht «Alle Monatsbud-gets».
- **Warum es stört:** Der Name ist nicht mehr lesbar und die Karte wird sehr hoch.
- **Vorschlag:** Bei Platzmangel den Betrag unter den Namen setzen (`FlowRow`).

**UC-023 · Sparziel-Namen schrumpfen auf einen Buchstaben**  
`[Belegt]` · **P2** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt:163`, `GoalProgress`
- **Zitat:** `money(p.done, withCurrency = false) + " / " + money(p.whole, withCurrency = false),`
- **Bild:** `H360F200-Vermögen.jpg`
- **Heute:** Bei 200 % steht unter Vermögen «V…» und «N» statt «Velo» und «Notgroschen».
- **Warum es stört:** Man erkennt das Ziel nicht mehr.
- **Vorschlag:** Gleiche Lösung wie bei den Budgetzeilen.

**UC-024 · Pfeil neben «… gespart» schrumpft weg**  
`[Belegt]` · **P2** · bekannt: BL-013 (G-02)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:218`, `OverviewScreen`
- **Zitat:** `Icon(AppIcons.Chevron, contentDescription = tr("Zum Lohnmonat"), tint = if (saved >= 0) Gold else OnNavyMuted,`
- **Bild:** `H384F130-Übersicht.jpg`, `S360F200-Übersicht-oben.jpg`
- **Heute:** Der Text hat keine Breitenbegrenzung. Ab 130 % füllt er die Zeile, der Pfeil verschwindet.
- **Warum es stört:** Das einzige Zeichen, dass die Zeile antippbar ist, fehlt.
- **Vorschlag:** Text mit `weight(1f, fill = false)`.

**UC-025 · Pfeil neben «Vermögen» fällt aus dem Bild**  
`[Belegt]` · **P2** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:367`, `HeaderLink`
- **Zitat:** `Text(amount, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = Color.White, softW`
- **Bild:** `S360F200-Übersicht-oben.jpg`
- **Heute:** Bei 200 % reicht «Vermögen CHF 21'185.29» bis zum Rand, der Pfeil fehlt. Bei einem sechsstelligen Vermögen würde auch der Betrag angeschnitten.
- **Warum es stört:** Der Link sieht aus wie reiner Text.
- **Vorschlag:** `FlowRow` oder `FitText` für den Betrag.

**UC-026 · Kategorie-Kacheln trennen mitten im Wort**  
`[Belegt]` · **P2** · bekannt: BL-019 (G-10, G-17), dort nur für grosse Schrift
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/Form.kt:253`, `CategoryTile`
- **Zitat:** `c.label, style = MaterialTheme.typography.bodySmall.copy(hyphens = Hyphens.None), fontWeight = FontWeight.Medium,`
- **Bild:** `H360-Erfassen-Einnahme.jpg`, `S360F200-Erfassen-unten.jpg`
- **Heute:** Bei 360 dp passiert es schon mit normaler Schrift: «Nebeneinkünft/e», «Rückerstattun/g». Bei 200 %: «Lebens/mittel», «Wohne/n», «Restaur/ant & …». Der Kommentar darüber sagt «nie mitten im Wort».
- **Warum es stört:** Ein einzelner Buchstabe auf der zweiten Zeile wirkt wie ein Fehler. Trennstriche fehlen, weil sie hier ausgeschaltet sind.
- **Vorschlag:** Name mit `FitText` verkleinern, sonst Silbentrennung mit Strich erlauben. Ab etwa 160 % eine Spalte.

**UC-027 · Formulartitel läuft in die Knöpfe**  
`[Belegt]` · **P2** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/Form.kt:474`, `FormPage`
- **Zitat:** `color = colors.onHeader, maxLines = 1)`
- **Bild:** `H360F200-BuchungBearbeiten.jpg`
- **Heute:** Der Titel liegt mittig über der ganzen Breite, die Knöpfe liegen darüber. Bei 200 % stösst «Buchung bearbeiten» an den Stern.
- **Warum es stört:** Titel und Knopf überdecken sich.
- **Vorschlag:** Gleiche Titelzeile wie die Unterseiten (`SubTopBar`), die kürzt mit «…».

**UC-028 · Monate unter dem Vermögensverlauf brechen Buchstabe für Buchstabe**  
`[Belegt]` · **P3** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Charts.kt:262`, `NetWorthLine`
- **Zitat:** `Text(Dates.month(points.last().first), style = MaterialTheme.typography.bodySmall, color = muted)`
- **Bild:** `H384F130-Vermögen.jpg`, `H360F200-Vermögen.jpg`
- **Heute:** Unter dem Verlauf des Vermögens steht bei 130 % «September / 2026», bei 200 % läuft der Monat senkrecht («S e p t em b e r»).
- **Warum es stört:** Die Achse ist nicht lesbar und das Diagramm wird höher.
- **Vorschlag:** Bei Platzmangel kurze Monate («Sep. 26»).

**UC-029 · Achsenzahlen der Projektion überdecken sich**  
`[Belegt]` · **P3** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt:653`, `ProjectionChart`
- **Zitat:** `drawText(t, topLeft = Offset(0f, top))`
- **Weitere Stellen:** `ProjectionScreen.kt:593`
- **Bild:** `S360F200-Projektion-oben.jpg`
- **Heute:** Das Diagramm ist fest 200 dp hoch. Bei 200 % liegen «300'000» und «200'000» übereinander.
- **Warum es stört:** Beide Zahlen sind unlesbar.
- **Vorschlag:** Beschriftung auslassen, wenn sie die vorige berührt, oder Höhe mit der Schrift wachsen lassen.

**UC-030 · Währungskürzel bricht im Fenster «Währung»**  
`[Belegt]` · **P3** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/CurrencySheets.kt:47`, `CurrencySheet`
- **Zitat:** `fontWeight = FontWeight.SemiBold, modifier = Modifier.width(60.dp))`
- **Bild:** `FH360F200-F43-Währung.jpg`
- **Heute:** Bei 200 % steht «MX/N», bei «CHF», «EUR» und «USD» fehlt der Abstand zum Namen.
- **Warum es stört:** Ein Kürzel aus drei Buchstaben soll nie umbrechen.
- **Vorschlag:** Mindestbreite statt fester Breite, einzeilig.

**UC-031 · «Mein Plan» trennt CHF und Betrag**  
`[Belegt]` · **P3** · bekannt: BL-076 (G-16 für die Jahresübersicht)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/PlanScreen.kt:103`, `PlanScreen`
- **Zitat:** `tr("13. Monatslohn im {0}: {1}", monthName(plan.month13)`
- **Bild:** `H384-MeinPlan.jpg`
- **Heute:** Schon bei normaler Schrift steht «13. Monatslohn im Dezember: CHF» und auf der nächsten Zeile «5'800».
- **Warum es stört:** Währung und Betrag gehören zusammen.
- **Vorschlag:** Geschütztes Leerzeichen in `Money.format`, dann ist es überall gelöst.


#### B. Normale Schrift: Umbrüche, Abstände, Bündigkeit

**UC-032 · App-Sperre: Erklärung stösst an den Schalter**  
`[Belegt]` · **P2** · bekannt: BL-021 (L-02)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt:123`, `SettingsScreen`
- **Zitat:** `tr("Beim Öffnen und nach 2 Minuten im Hintergrund. Im App-Wechsler sind die Beträge verborgen, Bildschirmfotos gesperr`
- **Bild:** `H384-Einstellungen.jpg`, `H360-Einstellungen.jpg`
- **Heute:** Zwischen Text und Schalter ist kein Abstand, bei 384 dp berührt «Hinter-» den Schalter, bei 360 dp «sind die».
- **Warum es stört:** Sofort sichtbar und auf Yannics Bildschirm so.
- **Vorschlag:** 16 dp Abstand vor dem Schalter.

**UC-033 · «Mit Passwort schützen»: gleiche Zeile ohne Abstand**  
`[Belegt]` · **P3** · bekannt: BL-021 (L-03)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt:271`, `SettingsScreen`
- **Zitat:** `onCheckedChange = { if (it) setPassword = true else confirmPasswordOff = true },`
- **Bild:** `H384-Einstellungen.jpg`
- **Heute:** Text und Schalter haben auch hier keinen Abstand. Nur der zufällige Umbruch hält sie auseinander.
- **Warum es stört:** Mit dem längeren Text bei eingeschaltetem Passwort oder grosser Schrift berühren sie sich.
- **Vorschlag:** Gleicher Abstand wie oben, am besten eine gemeinsame Schalterzeile.

**UC-034 · «Sparkonto einrichten»: Erklärung dicht am Schalter**  
`[Belegt]` · **P3** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsAccountScreen.kt:138`, `SavingsSetupSheet`
- **Zitat:** `Switch(`
- **Bild:** `FH384-F25-Sparkonto_einrichten.jpg`
- **Heute:** Im Fenster steht «… heute vom» nur wenige dp vor dem Schalter.
- **Warum es stört:** Gleicher Fehler wie bei der App-Sperre.
- **Vorschlag:** Gemeinsame Schalterzeile mit 16 dp Abstand.

**UC-035 · «Zweite Ka…» obwohl daneben Platz ist**  
`[Belegt]` · **P2** · bekannt: BL-020 (L-01, G-12)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt:936`, `SplitRow`
- **Zitat:** `modifier = Modifier.weight(1f, fill = false),`
- **Bild:** `H384-Erfassen-aufgeteilt.jpg`, `H360-Erfassen-aufgeteilt.jpg`
- **Heute:** Text und leerer Abstandhalter teilen sich die Breite je zur Hälfte. Bei 384 dp steht «Zweite Ka…», bei 360 dp «Zweite …».
- **Warum es stört:** Beim Aufteilen eines Einkaufs ist nicht lesbar, was zu wählen ist.
- **Vorschlag:** Abstandhalter weglassen, der Text bekommt die ganze freie Breite.

**UC-036 · «Alle» in der Kategorie-Karte ist eingerückt**  
`[Belegt]` · **P3** · bekannt: BL-075 (L-04)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/Form.kt:285`, `ShowAll`
- **Zitat:** `modifier = Modifier.clip(RoundedCornerShape(Radius.chip)).clickable(onClick = onClick).padding(horizontal = 8.dp, vert`
- **Bild:** `H384-Erfassen.jpg`
- **Heute:** Das Wort endet 8 dp vor dem Rand der Kacheln darunter.
- **Warum es stört:** Regel: nichts wirkt versetzt.
- **Vorschlag:** Rechts bündig, Tippfläche nach links und oben vergrössern.

**UC-037 · «Nicht aufteilen» ist eingerückt**  
`[Belegt]` · **P3** · bekannt: BL-075 (L-05)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt:733`, `EditBookingScreen`
- **Zitat:** `splitCategory = null; splitPick = 0 }.padding(horizontal = 8.dp, vertical = 6.dp),`
- **Bild:** `H384-Erfassen-aufgeteilt.jpg`
- **Heute:** Endet 8 dp vor dem Rand der Zeilen darunter.
- **Warum es stört:** Wie beim vorherigen Fund.
- **Vorschlag:** Gleicher Baustein wie «Alle».

**UC-038 · «Mit aktuellem Kurs schätzen» steht auf keiner Linie**  
`[Belegt]` · **P3** · bekannt: BL-089 (B-15, nur der Knopftyp)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt:652`, `EditBookingScreen`
- **Zitat:** `Text(tr("Mit aktuellem Kurs schätzen ({0})", Money.format(livePrice.rappenPerBtc)))`
- **Bild:** `H384-Erfassen-Bitcoin.jpg`
- **Heute:** Der Text beginnt 28 dp vom Rand, die Felder darüber und darunter bei 32 dp.
- **Warum es stört:** Kleiner Versatz, den man auf der ruhigen Seite sieht.
- **Vorschlag:** `flushPadding` nutzen wie die anderen Textknöpfe im Formular.

**UC-039 · Aktionen neben Titeln enden an verschiedenen Rändern**  
`[Belegt]` · **P3** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Common.kt:71`, `SectionHeader`
- **Zitat:** `androidx.compose.material3.TextButton(onClick = onAction, modifier = Modifier.alignByBaseline()) {`
- **Bild:** `H384-Übersicht.jpg`, `H384-Lohnmonat.jpg`
- **Heute:** «Alle» und «Neu» enden 3 bis 4 dp weiter links als «Bearbeiten» oder «Mein Plan». Android gibt kurzen Textknöpfen eine Mindestbreite und zentriert das Wort.
- **Warum es stört:** Rechts entsteht keine gerade Kante.
- **Vorschlag:** `defaultMinSize(minWidth = 1.dp)` oder rechtsbündig ohne Mindestbreite.

**UC-040 · Kopf beim Erfassen hat einen anderen Rand**  
`[Belegt]` · **P3** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/Form.kt:483`, `FormPage`
- **Zitat:** `Modifier.fillMaxWidth().background(colors.header).padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 12.dp),`
- **Bild:** `H384-Erfassen.jpg`, `H384-Auswertung.jpg`
- **Heute:** Umschalter im Kopf sitzen bei Erfassen, Übertrag, Fixkost und Filter 20 dp vom Rand, bei Auswertung und Kategorien 24 dp.
- **Warum es stört:** Derselbe Baustein springt zwischen den Seiten.
- **Vorschlag:** `Space.headerText` (24 dp) überall.

**UC-041 · Einrichtung: Felder und Knöpfe auf verschiedenen Linien**  
`[Belegt]` · **P3** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SetupScreen.kt:189`, `SetupScreen`
- **Zitat:** `Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {`
- **Bild:** `H384-Einrichtung-3.jpg`
- **Heute:** Felder und «Ordner wählen» stehen 24 dp vom Rand, der Knopf «Weiter» 16 dp. «Zurück» und «Überspringen» enden wieder woanders.
- **Warum es stört:** Der erste Eindruck der App hat drei Kanten.
- **Vorschlag:** Alles auf 16 dp, wie in den übrigen Masken.

**UC-042 · Buchung mit Anteil kürzt den Kategorienamen**  
`[Belegt]` · **P3** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/BookingRow.kt:95`, `BookingRow`
- **Zitat:** `Text(sub, style = small, color = muted, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)`
- **Bild:** `H384-Anlass.jpg`
- **Heute:** Steht rechts «von 480.00», bleibt links «… Ferien & Reis…».
- **Warum es stört:** Beim Anlass und unter «Letzte Bewegungen» fehlt der Schluss der Kategorie.
- **Vorschlag:** So lassen oder das Datum in Listen mit Anteil kürzer schreiben. Eine dritte Zeile ist laut `docs/entscheidungen.md` nicht gewünscht.

**UC-043 · Bitcoin-Kachel wird bei 360 dp höher als die andere Reihe**  
`[Belegt]` · **P3** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:436`, `AccountGrid`
- **Zitat:** `append(if (t.extraColor != null) " " else if (pair.size == 2) "\n" else ", ")`
- **Bild:** `H360-Übersicht.jpg`
- **Heute:** Bei 360 dp rutscht «+4.0 %» unter «Bitcoin». Die zweite Reihe der Konten wird dadurch höher als die erste.
- **Warum es stört:** Titel und wechselnder Wert teilen sich eine Zeile, das Raster hängt vom Prozentwert ab.
- **Vorschlag:** Prozentwert in einen eigenen Platz rechts neben dem Betrag. Auf 384 dp passt es heute.

**UC-044 · Leere Hilfszeile vergrössert den Abstand unter dem Feld**  
`[Belegt]` · **P3** · bekannt: BL-075 (L-06 bis L-10)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/BalanceDialog.kt:53`, `BalanceDialog`
- **Zitat:** `supportingText = { if (text.isNotBlank() && parsed == null) Text(tr("Ungültiger Betrag")) },`
- **Weitere Stellen:** `BalanceDialog.kt:53`, `BalanceDialog.kt:97`, `Goals.kt:348`, `CategoriesScreen.kt:467`
- **Bild:** `FH384-F06-Kontostand_abgleichen.jpg`, `FH384-F29-Sparziel_pro_Monat.jpg`, `FH384-F50-Neue_Kategorie.jpg`
- **Heute:** Die Hilfszeile ist reserviert, auch wenn nichts darin steht. Sichtbar bei «Kontostand abgleichen», «Startsaldo», «Für … zurücklegen», «Kategorie bearbeiten», «Sparziel pro Monat».
- **Warum es stört:** Der Abstand zu den Knöpfen ist je nach Fenster verschieden.
- **Vorschlag:** Hilfszeile nur anlegen, wenn sie Text hat.

**UC-045 · Hinweis klebt am Kartenrand**  
`[Belegt]` · **P3** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt:425`, `ScenarioCard`
- **Zitat:** `Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)) {`
- **Bild:** `H384-Projektion.jpg`
- **Heute:** «Annahme, keine Prognose …» hat unten 8 dp Luft, Karten haben sonst 16 dp.
- **Warum es stört:** Regel: Karten innen 16 dp.
- **Vorschlag:** Unten 16 dp, wenn kein Knopf folgt.

**UC-046 · Kalender lässt eine leere Fläche**  
`[Belegt]` · **P3** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/AskSheet.kt:84`, `DateRangeSheet`
- **Zitat:** `.height(400.dp), title = null`
- **Bild:** `FH384-F47-Zeitraum_wählen.jpg`
- **Heute:** Der Zeitraum-Kalender ist fest 400 dp hoch. Im Bild bleibt unter dem Dezember eine Lücke.
- **Warum es stört:** Kleiner Schönheitsfehler. Die feste Höhe ist nötig, weil die Monatsliste selbst scrollt.
- **Vorschlag:** So lassen.

**UC-047 · Querformat und breite Bildschirme: alles gestreckt**  
`[Belegt]` · **P3** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/SubPage.kt:110`, `SubPage`
- **Zitat:** `Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)) {`
- **Bild:** `B840-Übersicht-oben.jpg`, `Q832-Übersicht-oben.jpg`
- **Heute:** Bei 600 und 840 dp laufen Zeilen, Balken und Knöpfe über die ganze Breite, im Querformat füllt der Kopf den ganzen Bildschirm.
- **Warum es stört:** Zeilen sind lang, Name und Betrag weit auseinander. Alles bleibt erreichbar.
- **Vorschlag:** Nur beobachten: Yannic nutzt ein Handy im Hochformat, ein eigenes Querformat ist unter «Nicht umsetzen» abgelehnt.


#### C. Tippflächen

**UC-048 · Einzelheiten der Jahresübersicht: 26 dp hoch**  
`[Belegt]` · **P2** · bekannt: BL-022 (T-01, A-02)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/YearScreen.kt:367`, `DetailLine`
- **Zitat:** `Modifier.clickable(onClick = onClick) else Modifier).padding(vertical = 5.dp)) {`
- **Bild:** `H384-Jahr.jpg`
- **Heute:** Gemessen 272 × 26 dp, bis zu elf Zeilen direkt untereinander.
- **Warum es stört:** Kleinste Tippfläche der App, Danebentippen ist wahrscheinlich.
- **Vorschlag:** 48 dp hoch, mit Pfeil.

**UC-049 · Fixkosten in «Noch zu verteilen»: rund 24 dp hoch**  
`[Wahrscheinlich]` · **P2** · bekannt: BL-023 (T-02, A-13)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt:230`, `PlanLine`
- **Zitat:** `.padding(vertical = 3.dp),`
- **Heute:** Kleine Schrift mit 3 dp Luft oben und unten, direkt untereinander, ohne Pfeil.
- **Warum es stört:** Kaum zu treffen, zudem nicht als antippbar erkennbar.
- **Vorschlag:** 48 dp hoch, mit Pfeil.

**UC-050 · Aufteilung im Kopf von Vermögen: 36 dp**  
`[Belegt]` · **P2** · bekannt: BL-023 (T-03, A-09)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:658`, `SplitRow`
- **Zitat:** `.clickable(onClick = onClick).heightIn(min = 36.dp), verticalAlignment`
- **Bild:** `H384-Vermögen.jpg`
- **Heute:** Gemessen 336 × 36 dp, drei bis vier Zeilen ohne Abstand, ohne Pfeil.
- **Warum es stört:** Danebentippen öffnet das falsche Konto. Die Karte «Konten» direkt darunter führt an dieselben Orte.
- **Vorschlag:** 48 dp oder als reine Anzeige ohne Antippen.

**UC-051 · Rückblick: Zeilen mit 36 dp**  
`[Belegt]` · **P2** · bekannt: BL-023 (T-04)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:713`, `YearLine`
- **Zitat:** `Modifier.clickable(onClick = onClick) else Modifier).heightIn(min = 36.dp),`
- **Bild:** `H384-Übersicht.jpg`
- **Heute:** Gemessen 320 × 36 dp, direkt untereinander.
- **Warum es stört:** Zu eng für sicheres Tippen.
- **Vorschlag:** 48 dp.

**UC-052 · Rechnungen «Frei» und «Gespart»: Zeilen mit 40 dp**  
`[Belegt]` · **P2** · bekannt: BL-023 (T-05, T-06), Frage 4 im Backlog ist offen
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Common.kt:374`, `CalcLine`
- **Zitat:** `.heightIn(min = 40.dp).padding(horizontal = 16.dp),`
- **Weitere Stellen:** `Common.kt:385`
- **Bild:** `H384-Rechnung-Frei.jpg`, `H384-Rechnung-Gespart.jpg`
- **Heute:** Gemessen 352 × 40 dp, aufgeklappte Einzelposten ebenso.
- **Warum es stört:** Bis zu acht Zeilen ohne Abstand.
- **Vorschlag:** 48 dp.

**UC-053 · Zeilen «Bezeichnung … Wert»: 40 dp**  
`[Belegt]` · **P3** · bekannt: BL-023 (T-07)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Common.kt:417`, `DetailRow`
- **Zitat:** `Modifier.clickable(onClick = onClick).heightIn(min = 40.dp) else Modifier).padding(vertical = 3.dp),`
- **Bild:** `H384-Sparkonto.jpg`
- **Heute:** Gemessen 320 × 40 dp auf Sparkonto, Sparziel und Fixkost.
- **Warum es stört:** Knapp unter der Empfehlung.
- **Vorschlag:** 48 dp.

**UC-054 · Legende der Auswertung: rund 30 dp**  
`[Belegt]` · **P2** · bekannt: BL-023 (T-08)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Charts.kt:269`, `Legend`
- **Zitat:** `Row(Modifier.clickable(onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {`
- **Bild:** `H384-Auswertung.jpg`
- **Heute:** «Einnahmen» und «Ausgaben» sind antippbar, stehen direkt untereinander und sind rund 30 dp hoch.
- **Warum es stört:** Zu klein, zu nah beieinander.
- **Vorschlag:** 48 dp hoch.

**UC-055 · Kopf von Buchungen: «Einnahmen» und «in Bitcoin» 32 dp**  
`[Belegt]` · **P2** · bekannt: BL-023 (T-09, A-11)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/BookingsScreen.kt:199`, `BookingsScreen`
- **Zitat:** `val part = { p: String -> Modifier.clip(RoundedCornerShape(8.dp)).clickable { openPart(p) }.padding(vertical = 8.dp) }`
- **Bild:** `H384-Buchungen.jpg`
- **Heute:** Gemessen 109 × 32 dp, direkt unter der ebenfalls antippbaren Hauptzahl, ohne Pfeil.
- **Warum es stört:** Zu klein und nicht erkennbar.
- **Vorschlag:** 48 dp, mit Pfeil.

**UC-056 · Warnzeile im Kopf der Übersicht: 32 dp**  
`[Belegt]` · **P2** · bekannt: BL-023 (T-10)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:349`, `HeaderWarning`
- **Zitat:** `.clickable(onClick = onClick).heightIn(min = 32.dp),`
- **Bild:** `H384-Übersicht.jpg`
- **Heute:** Gemessen 177 × 32 dp, zwischen zwei anderen antippbaren Zeilen.
- **Warum es stört:** Eine Warnung soll man leicht treffen.
- **Vorschlag:** 48 dp.

**UC-057 · «Vermögen» im Kopf der Übersicht: 40 dp**  
`[Belegt]` · **P3** · bekannt: BL-066 (T-11)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:362`, `HeaderLink`
- **Zitat:** `.clickable(onClickLabel = description, onClick = onClick).heightIn(min = 40.dp),`
- **Bild:** `H384-Übersicht.jpg`
- **Heute:** Gemessen 193 × 40 dp.
- **Warum es stört:** Knapp unter der Empfehlung.
- **Vorschlag:** 48 dp.

**UC-058 · Knöpfe «Buchen», «Betrag übernehmen», «Nein»: 36 dp sichtbar**  
`[Belegt]` · **P3** · bekannt: BL-066 (T-12, T-18, T-19, T-20)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:639`, `DueRowLayout`
- **Zitat:** `modifier = Modifier.widthIn(min = 120.dp).heightIn(min = 36.dp),`
- **Weitere Stellen:** `SavingsScreen.kt:658`, `SavingsScreen.kt:759`, `SavingsScreen.kt:771`, `SavingsScreen.kt:774`
- **Bild:** `H384-Übersicht.jpg`, `H384-Lohnmonat.jpg`
- **Heute:** Sichtbar 36 dp hoch. Android reserviert unsichtbar mehr Tippfläche, darum treffbar.
- **Warum es stört:** Die übrigen Zweitknöpfe sind 40 dp hoch.
- **Vorschlag:** Gleiche Höhe wie `SecondaryButton`.

**UC-059 · «Fixkost ohne Termin fehlt»: 40 dp**  
`[Belegt]` · **P3** · bekannt: BL-066 (T-13)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:759`, `FreeDetails`
- **Zitat:** `else onOpenPlan() }.heightIn(min = 40.dp).padding(horizontal = 16.dp), verticalAlignment`
- **Bild:** `H384-Rechnung-Frei.jpg`
- **Heute:** Gemessen 352 × 40 dp.
- **Warum es stört:** Knapp unter der Empfehlung.
- **Vorschlag:** 48 dp.

**UC-060 · «Aus Sparzielen bezahlt»: 36 dp**  
`[Wahrscheinlich]` · **P3** · bekannt: BL-066 (T-14)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:228`, `SavingsScreen`
- **Zitat:** `.clickable { onOpenPart(month, BookingsPart.GOAL) }.padding(vertical = 8.dp), verticalAlignment`
- **Heute:** Kleine Zeile mit 8 dp Luft, rund 36 dp hoch.
- **Warum es stört:** Unter der Empfehlung.
- **Vorschlag:** 48 dp.

**UC-061 · Rote Budgetzeilen im Lohnmonat: rund 40 dp**  
`[Wahrscheinlich]` · **P3** · bekannt: BL-066 (T-15, T-16), BL-023 (T-17)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:466`, `OverBudgetLine`
- **Zitat:** `.clickable { if (over.size == 1) onOpenCategory(over[0].id) else open = !open }.padding(horizontal = 16.dp`
- **Weitere Stellen:** `SavingsScreen.kt:306`, `SavingsScreen.kt:469`
- **Heute:** «… mehr verteilt als verfügbar», «Budget überschritten» und die aufgeklappten Kategorien haben 10 dp Luft.
- **Warum es stört:** Unter der Empfehlung, direkt untereinander.
- **Vorschlag:** 48 dp.

**UC-062 · «Buchungen ansehen»: 40 dp**  
`[Belegt]` · **P3** · bekannt: BL-022 (T-21)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/YearScreen.kt:333`, `MonthDetails`
- **Zitat:** `Row(Modifier.fillMaxWidth().clickable(onClick = onOpenMonth).padding(vertical = 10.dp)`
- **Bild:** `H384-Jahr.jpg`
- **Heute:** Gemessen 272 × 40 dp, zwischen den 26-dp-Zeilen.
- **Warum es stört:** Unter der Empfehlung.
- **Vorschlag:** 48 dp.

**UC-063 · Monatszeilen der Jahresübersicht: 44 dp**  
`[Belegt]` · **P3** · bekannt: BL-022 (T-22)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/YearScreen.kt:277`, `MonthLine`
- **Zitat:** `Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).clickable(onClick = onClick)) {`
- **Bild:** `H384-Jahr.jpg`
- **Heute:** Gemessen 352 × 44 dp.
- **Warum es stört:** Knapp unter der Empfehlung.
- **Vorschlag:** 48 dp.

**UC-064 · Monatstitel bei kommenden Buchungen: 40 dp**  
`[Wahrscheinlich]` · **P3** · bekannt: BL-066 (T-23)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/BookingsScreen.kt:225`, `BookingsScreen`
- **Zitat:** `.clickable(onClickLabel = tr("In der Jahresübersicht zeigen")) { onOpenYearMonth(ym) }`
- **Heute:** Titelzeile mit 10 dp Luft, rund 40 dp hoch.
- **Warum es stört:** Knapp unter der Empfehlung.
- **Vorschlag:** 48 dp.

**UC-065 · Umschalter: Felder 42 dp**  
`[Belegt]` · **P3** · bekannt: BL-066 (T-24)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/Form.kt:168`, `FormSegments`
- **Zitat:** `Modifier.weight(1f).heightIn(min = 42.dp).clip(RoundedCornerShape(Radius.field - 2.dp))`
- **Bild:** `H384-Erfassen.jpg`
- **Heute:** Mit Rahmen 48 dp hoch, der Rahmen reagiert nicht.
- **Warum es stört:** 6 dp daneben passiert nichts.
- **Vorschlag:** Innenhöhe 48 dp oder Rahmen in die Tippfläche.

**UC-066 · «Alle» in der Kategorie-Karte: 42 × 32 dp**  
`[Belegt]` · **P3** · bekannt: BL-066 (T-25)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/Form.kt:284`, `ShowAll`
- **Zitat:** `if (all) tr("Weniger") else tr("Kategorien|Alle"), style = MaterialTheme.typography.labelLarge`
- **Bild:** `H384-Fixkost-Formular.jpg`
- **Heute:** Direkt über den Kacheln, 32 dp hoch.
- **Warum es stört:** Danebentippen wählt die Kategorie darunter.
- **Vorschlag:** 48 dp hoch, siehe Einrückung oben.

**UC-067 · Währung im Betragsfeld: 73 × 32 dp**  
`[Belegt]` · **P3** · bekannt: BL-066 (T-26)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/Form.kt:417`, `HeaderAmountField`
- **Zitat:** `.padding(horizontal = 12.dp, vertical = 6.dp),`
- **Bild:** `H384-Erfassen.jpg`
- **Heute:** Kleine Fläche mit 12-dp-Pfeil.
- **Warum es stört:** Wird in den Ferien oft gebraucht. Laut `CLAUDE.md` bewusst unauffällig, die Fläche kann trotzdem grösser sein.
- **Vorschlag:** 48 dp hoch, Aussehen gleich.

**UC-068 · «Nicht aufteilen»: 116 × 32 dp**  
`[Belegt]` · **P3** · bekannt: BL-066 (T-27)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt:733`, `EditBookingScreen`
- **Zitat:** `modifier = Modifier.clickable { split = false; splitText = ""; splitCategory = null`
- **Bild:** `H384-Erfassen-aufgeteilt.jpg`
- **Heute:** 32 dp hoch, und die Fläche beim Drücken hat eckige Kanten.
- **Warum es stört:** Unter der Empfehlung.
- **Vorschlag:** Gleicher Baustein wie «Alle».

**UC-069 · «Auf zweite Kategorie aufteilen»: 44 dp**  
`[Belegt]` · **P3** · bekannt: BL-066 (T-28)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt:719`, `EditBookingScreen`
- **Zitat:** `Modifier.fillMaxWidth().heightIn(min = 44.dp).clickable { split = true`
- **Bild:** `H384-Erfassen-ausgefuellt.jpg`
- **Heute:** Gemessen 320 × 44 dp.
- **Warum es stört:** Knapp unter der Empfehlung.
- **Vorschlag:** 48 dp.

**UC-070 · Wochentage in den Einstellungen: 40 dp**  
`[Belegt]` · **P3** · bekannt: BL-066 (T-29)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt:207`, `SettingsScreen`
- **Zitat:** `Modifier.size(40.dp)`
- **Bild:** `H384-Einstellungen.jpg`
- **Heute:** Sieben Kreise zu 40 dp nebeneinander.
- **Warum es stört:** Eng, aber selten benutzt.
- **Vorschlag:** Mit gemeinsamer Auswahlform lösen (siehe Gruppe F).

**UC-071 · Symbolauswahl: Felder 40 dp**  
`[Wahrscheinlich]` · **P3** · bekannt: BL-066 (T-30)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt:541`, `CategoryDialog`
- **Zitat:** `Box(Modifier.clip(RoundedCornerShape(12.dp)).clickable { iconKey = item.key }) {`
- **Heute:** Felder 40 × 40 dp mit 8 dp Abstand.
- **Warum es stört:** Knapp unter der Empfehlung, selten benutzt.
- **Vorschlag:** 48 dp.


#### D. Antippbar oder nicht?

**UC-072 · Titelaktionen sehen aus wie eine zweite Überschrift**  
`[Belegt]` · **P2** · bekannt: BL-026 (A-01)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Common.kt:72`, `SectionHeader`
- **Zitat:** `Text(action, maxLines = 1, softWrap = false)`
- **Bild:** `H384-Lohnmonat.jpg`, `H384-MeinPlan.jpg`
- **Heute:** «Alle», «Bearbeiten», «Mein Plan», «Neues Ziel», «Hinzufügen», «Neu» stehen in derselben dunklen Farbe und fast gleich fett wie der Titel daneben.
- **Warum es stört:** Man erkennt nicht, dass man tippen kann.
- **Vorschlag:** Mit Pfeil oder als kleiner Knopf. Frage 3 im Backlog ist noch offen.

**UC-073 · Umgekehrt: Summen sehen aus wie Titelaktionen**  
`[Belegt]` · **P3** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/FixedDetailScreen.kt:104`, `FixedDetailScreen`
- **Zitat:** `"$year: " + money(paidThisYear, withCurrency = false), style = MaterialTheme.typography.titleSmall`
- **Weitere Stellen:** `BitcoinScreen.kt:64`
- **Bild:** `H384-Fixkost.jpg`, `H384-Bitcoin.jpg`
- **Heute:** «2026: 1'585.20» (Fixkost) und «Gekauft 1'400.00» (Bitcoin) stehen genau dort und so, wie sonst «Bearbeiten» oder «Alle». Sie lösen nichts aus.
- **Warum es stört:** Solange Aktionen gleich aussehen, tippt man auf reine Summen.
- **Vorschlag:** Summe in der grauen Nebenschrift, oder die Aktionen bekommen einen Pfeil (voriger Fund).

**UC-074 · Monate der Jahresübersicht klappen auf, ohne es zu zeigen**  
`[Belegt]` · **P2** · bekannt: BL-022 (A-03)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/YearScreen.kt:282`, `MonthLine`
- **Zitat:** `name, style = MaterialTheme.typography.bodyMedium,`
- **Bild:** `H384-Jahr.jpg`, `H384-Projektion.jpg`
- **Heute:** Es gibt keinen Pfeil. In der Sparprojektion haben die gleichen Zeilen einen.
- **Warum es stört:** Die Einzelheiten findet nur, wer probiert.
- **Vorschlag:** `FoldChevron` am Zeilenende.

**UC-075 · Budgetzeilen öffnen die Kategorie, ohne Pfeil**  
`[Belegt]` · **P3** · bekannt: BL-067 (A-04, A-05)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:555`, `BudgetRow`
- **Zitat:** `Modifier.clickable(onClick = onClick) else Modifier).padding(horizontal = 16.dp, vertical = 12.dp)) {`
- **Weitere Stellen:** `MonthBookings.kt:252`, `MonthBookings.kt:256`
- **Bild:** `H384-Lohnmonat.jpg`
- **Heute:** Monats- und Jahresbudgets, Budget auf der Kategorieseite und Anlässe sind antippbar, sehen aber wie eine Anzeige aus.
- **Warum es stört:** Regel: Antippbares ist erkennbar.
- **Vorschlag:** Pfeil neben dem Betrag, sofern der Platz reicht.

**UC-076 · Rote Hinweiszeilen ohne Pfeil**  
`[Belegt]` · **P3** · bekannt: BL-067 (A-06, A-07)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:303`, `SavingsScreen`
- **Zitat:** `tr("{0} mehr verteilt als verfügbar", ch.privat.budget.ui.moneyWhole(-budgetPlan.rest)),`
- **Weitere Stellen:** `SavingsScreen.kt:464`
- **Heute:** «… mehr verteilt als verfügbar» und «Budget überschritten» sind nur roter Text. Eines öffnet eine Seite, das andere klappt auf.
- **Warum es stört:** Zwei Wirkungen, kein Zeichen.
- **Vorschlag:** Pfeil nach rechts beziehungsweise `FoldChevron`.

**UC-077 · Kopfzahlen im Lohnmonat und unter Buchungen ohne Zeichen**  
`[Belegt]` · **P3** · bekannt: BL-067 (A-08, A-10)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:543`, `MiniStat`
- **Zitat:** `.clickable(onClickLabel = tr("Buchungen ansehen"), onClick = onClick).padding(vertical = 4.dp)) {`
- **Weitere Stellen:** `BookingsScreen.kt:194`
- **Bild:** `H384-Lohnmonat.jpg`, `H384-Buchungen.jpg`
- **Heute:** Einnahmen, Ausgaben, Bitcoin und die Hauptzahl von Buchungen sind antippbar. Auf der Übersicht hat die Hauptzahl einen Pfeil, hier nicht.
- **Warum es stört:** Gleiche Stelle, anderes Zeichen.
- **Vorschlag:** Kleiner Pfeil wie auf der Übersicht.

**UC-078 · Nur eine allein stehende Kontokachel hat einen Pfeil**  
`[Belegt]` · **P3** · bekannt: BL-067 (A-14)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:446`, `AccountGrid`
- **Zitat:** `if (pair.size == 1) Icon(AppIcons.Chevron, contentDescription = null, tint = muted, modifier = Modifier.size(16.dp))`
- **Bild:** `H384-Übersicht.jpg`
- **Heute:** «Rückzahlungen» zeigt einen Pfeil, Lohnkonto, Sparkonto, Bitpanda und Bitcoin nicht.
- **Warum es stört:** Geschwisterkarten verhalten sich gleich, sehen aber verschieden aus.
- **Vorschlag:** Bei allen gleich, aus Platzgründen am ehesten ohne.

**UC-079 · «Entlastet Kategorie» klappt auf, ohne Zeichen**  
`[Wahrscheinlich]` · **P3** · bekannt: BL-067 (A-15)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/EditBookingScreen.kt:877`, `EditBookingScreen`
- **Zitat:** `Text(target?.label ?: tr("Keine"), style = MaterialTheme.typography.bodyLarge`
- **Heute:** Zeile mit Wert, aber ohne Pfeil.
- **Warum es stört:** Alle anderen Auswahlzeilen (`FormRow`) haben einen.
- **Vorschlag:** `FoldChevron` anhängen.

**UC-080 · «Symbol … Ändern» ist die einzige Zeile mit einem Wort statt Pfeil**  
`[Belegt]` · **P3** · bekannt: BL-067 (A-16)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt:531`, `CategoryDialog`
- **Zitat:** `Text(if (showIcons) tr("Fertig") else tr("Ändern"), style = MaterialTheme.typography.labelLarge`
- **Bild:** `FH384-F11-Gilt_ab.jpg`, `FD384-F11-Gilt_ab.jpg`
- **Heute:** Im Fenster «Kategorie bearbeiten» steht «Ändern», eine Zeile höher bei «Gilt ab» ein Pfeil.
- **Warum es stört:** Zwei Schreibweisen im selben Fenster.
- **Vorschlag:** `FoldChevron`.

**UC-081 · «Uhrzeit» ohne Pfeil und mit fremdem Menü**  
`[Belegt]` · **P3** · bekannt: BL-067 (A-17), BL-089 (B-18)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt:501`, `ReminderCard`
- **Zitat:** `androidx.compose.material3.DropdownMenu(expanded = hourMenu, onDismissRequest = { hourMenu = false }) {`
- **Heute:** Einzige Auswahl der App als Android-Aufklappmenü, und die Zeile hat keinen Pfeil.
- **Warum es stört:** Regel: Auswahl als `FormRow`, Fenster von unten.
- **Vorschlag:** `FormRow` und ein kleines Fenster.

**UC-082 · «Gerechnet wird mit»: ganze Karte antippbar**  
`[Belegt]` · **P3** · bekannt: BL-067 (A-18)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt:214`, `ProjectionScreen`
- **Zitat:** `AppCard(onClick = onOpenPlan) {`
- **Bild:** `H384-Projektion.jpg`
- **Heute:** Der Pfeil steht nur in der letzten Zeile, reagieren tut die ganze Karte.
- **Warum es stört:** Wer eine Zahl antippt, landet unerwartet in «Mein Plan».
- **Vorschlag:** Nur die letzte Zeile antippbar, die Zahlen bleiben Text.

**UC-083 · «Alle … anzeigen» gibt es in zwei Arten**  
`[Belegt]` · **P3** · bekannt: BL-067 (A-19, A-20)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:283`, `OverviewScreen`
- **Zitat:** `if (!showAllDue) Text("+${due.size - DUE_VISIBLE}", style = MaterialTheme.typography.bodySmall,`
- **Weitere Stellen:** `Charts.kt:105`
- **Bild:** `H384-Übersicht.jpg`
- **Heute:** Unter «Fällig» steht rechts «+1», in der Auswertung nichts. Beide ohne Klapp-Pfeil.
- **Warum es stört:** Das gleiche Verhalten sieht verschieden aus, «+1» neben Beträgen kann man für Geld halten.
- **Vorschlag:** Beide mit `FoldChevron`, ohne «+1».

**UC-084 · Eingelöste Sparziele ohne Pfeil**  
`[Wahrscheinlich]` · **P3** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt:116`, `GoalsSection`
- **Zitat:** `Row(Modifier.fillMaxWidth().clickable { onOpen(g.id) }.padding(16.dp), verticalAlignment = Alignment.CenterVertically)`
- **Heute:** Die Zeile öffnet das Ziel, hat aber nur «Bezahlt …» rechts.
- **Warum es stört:** Gleiches Problem wie bei den Budgets.
- **Vorschlag:** Pfeil ergänzen.


#### E. Farben und Kontrast

**UC-085 · Warnzeile sieht aus wie Gespartes**  
`[Belegt]` · **P2** · bekannt: BL-024 (H-01 bis H-04)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:352`, `HeaderWarning`
- **Zitat:** `Icon(AppIcons.Warning, contentDescription = null, tint = GoldOnNavy, modifier`
- **Weitere Stellen:** `OverviewScreen.kt:353`, `OverviewScreen.kt:354`, `OverviewScreen.kt:372`
- **Bild:** `H384-Übersicht.jpg`
- **Heute:** «1 Fixkost ohne Termin» steht in Hellgold, zwei Zeilen darunter «CHF 7'083 gespart» in Gold. Das Hellgold ist als Hex-Wert in der Seite festgelegt.
- **Warum es stört:** Regel: Gold nur für «+», Gespartes und Bitcoin.
- **Vorschlag:** Helle Minusfarbe (`onHeaderNegative`, Kontrast 7.00), das Warnsymbol bleibt als zweites Signal.

**UC-086 · «Du gibst … mehr aus» steht in Gold**  
`[Belegt]` · **P2** · bekannt: BL-025 (H-05, H-06)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt:134`, `ProjectionScreen`
- **Zitat:** `Gold, Modifier.padding(top = 4.dp),`
- **Weitere Stellen:** `ProjectionScreen.kt:136`
- **Heute:** Die Zeile ist immer golden, auch beim Minus. Die Zeile «Ab …» darunter ebenso.
- **Warum es stört:** Ein Minus sieht aus wie Gespartes.
- **Vorschlag:** Bei Minus `onHeaderNegative`.

**UC-087 · Gespartes ist mal Gold, mal Grün**  
`[Belegt]` · **P3** · bekannt: BL-072 (H-10 bis H-12)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:685`, `YearReviewCard / ReviewCard`
- **Zitat:** `color = if (r.saved >= 0) Positive else MaterialTheme.colorScheme.error,`
- **Weitere Stellen:** `OverviewScreen.kt:790`, `YearScreen.kt:296`, `Goals.kt:171`
- **Bild:** `H384-Übersicht.jpg`, `H384-Jahr.jpg`, `H384-Vermögen.jpg`
- **Heute:** Im Kopf golden, im Rückblick und in der Jahresübersicht grün. Erreichte Sparziele sind ebenfalls grün, angefangene golden.
- **Warum es stört:** Dieselbe Grösse hat zwei Farben.
- **Vorschlag:** Eine Farbe. Frage 5 im Backlog ist offen.

**UC-088 · Goldener Knopf auf dem Sperrbildschirm**  
`[Belegt]` · **P3** · bekannt: BL-071 (E-08, H-07, R-25)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/LockScreen.kt:139`, `LockScreen`
- **Zitat:** `modifier = Modifier.background(Gold, RoundedCornerShape(50)).clickable(onClick = onUnlock)`
- **Heute:** «Entsperren» ist ein Text mit goldener Fläche, kein Knopf. Er erscheint nur nach einem Abbruch. Die Fläche beim Drücken ist nicht rund zugeschnitten.
- **Warum es stört:** Gold ist sonst nur für «+», Gespartes und Bitcoin.
- **Vorschlag:** Weisser Knopf, 52 dp hoch.

**UC-089 · Rand der Auswahl-Chips ist kaum sichtbar**  
`[Belegt]` · **P3** · bekannt: BL-069 (K-07 bis K-12)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/Form.kt:346`, `chipColors`
- **Zitat:** `fun chipColors() = androidx.compose.material3.FilterChipDefaults.filterChipColors(`
- **Weitere Stellen:** `SettingsScreen.kt:210`, `EditBookingScreen.kt:685`, `EditBookingScreen.kt:695`, `EditBookingScreen.kt:599`
- **Bild:** `H384-Filter.jpg`, `H384-Fixkost-Formular.jpg`
- **Heute:** Nicht gewählte Chips (Rhythmus, Zeitraum im Filter, Wochentage) haben einen Rand mit Kontrast 1.14 auf Weiss.
- **Warum es stört:** Sie sehen aus wie loser Text. Die Schrift selbst ist gut lesbar.
- **Vorschlag:** Graue Füllung statt Haarlinie, wie bei den Kategorie-Kacheln.

**UC-090 · Goldener Balken ist auf Weiss schwach**  
`[Belegt]` · **P3** · bekannt: BL-073 (K-04)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt:172`, `GoalProgress`
- **Zitat:** `trackColor = MaterialTheme.colorScheme.surfaceVariant,`
- **Bild:** `H384-Vermögen.jpg`
- **Heute:** Kontrast 1.84 auf seiner Spur und 2.10 auf der Karte (hell), dunkel 6.27.
- **Warum es stört:** Der Balken allein zeigt den Stand schlecht. Der Betrag steht daneben, darum nur Feinschliff.
- **Vorschlag:** `GoldInk` für Balken auf hellem Grund prüfen.

**UC-091 · Nicht gewählte Säulen sind blass**  
`[Belegt]` · **P3** · bekannt: BL-073 (K-05, K-06)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Charts.kt:174`, `MonthBars`
- **Zitat:** `val alpha = if (i == selected) 1f else 0.45f`
- **Weitere Stellen:** `MonthBookings.kt:319`
- **Bild:** `H384-Auswertung.jpg`, `D384-Kategorie-Jahr.jpg`
- **Heute:** 45 % Deckkraft ergibt 2.78 (hell) und 2.99 (dunkel).
- **Warum es stört:** Knapp unter dem Richtwert 3.0 für Grafiken.
- **Vorschlag:** 55 bis 60 % Deckkraft.

**UC-092 · Legende und Diagramm stimmen nicht überein**  
`[Belegt]` · **P3** · bekannt: BL-070 (E-06, E-07)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt:663`, `ProjectionChart`
- **Zitat:** `LegendItem({ Box(Modifier.size(width = 14.dp, height = 1.dp).background(navy.copy(alpha = 0.45f)))`
- **Weitere Stellen:** `ProjectionScreen.kt:662`
- **Bild:** `H384-Projektion.jpg`
- **Heute:** «Ziel» ist in der Legende durchgezogen, im Diagramm gepunktet. «wie heute» ist durchgezogen, im Diagramm gestrichelt. Die Ziellinie hat zudem nur Kontrast 2.78.
- **Warum es stört:** Man sucht die falsche Linie.
- **Vorschlag:** Legende mit demselben Strichmuster zeichnen.

**UC-093 · Achsenzahlen liegen über den Kurven**  
`[Belegt]` · **P3** · bekannt: BL-070 (L-11)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt:652`, `ProjectionChart`
- **Zitat:** `drawRect(surface.copy(alpha = 0.85f), Offset(0f, top)`
- **Bild:** `H384-Projektion.jpg`
- **Heute:** «0» deckt den Anfang beider Kurven zu, «100'000» steht halb auf der Ziellinie. In der Auswertung stehen die Zahlen links daneben.
- **Warum es stört:** Der Startpunkt «heute» ist verdeckt.
- **Vorschlag:** Eigene Spalte links wie in `Charts.kt`.

**UC-094 · Einleitung im Passwort-Fenster ist schwarz statt grau**  
`[Belegt]` · **P3** · bekannt: BL-088 (C-19, C-20)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/BackupPassword.kt:44`, `SetBackupPasswordDialog`
- **Zitat:** `else tr("Alle Sicherungen werden verschlüsselt, auch die automatischen."),`
- **Weitere Stellen:** `BackupPassword.kt:75`
- **Bild:** `FH384-F34-Sicherung_mit_Passwort.jpg`, `FH384-F38-Passwort_eingeben.jpg`
- **Heute:** Alle anderen Fenster haben eine graue Einleitung.
- **Warum es stört:** Kleine Abweichung.
- **Vorschlag:** `onSurfaceVariant`.

**UC-095 · Wisch-Löschen nutzt Farben, die nicht aus dem Design-System stammen**  
`[Belegt]` · **P3** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/SwipeBookingRow.kt:88`, `SwipeBookingRow`
- **Zitat:** `val bg = if (delete) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer`
- **Heute:** `errorContainer` ist im Theme nicht gesetzt, es gilt das Rosa von Android. Lesbar ist es (12.77 hell, 7.17 dunkel).
- **Warum es stört:** Einzige Fläche mit fremder Farbe.
- **Vorschlag:** Eigenes helles Rot in `Color.kt` festlegen.

**UC-096 · Rote Feldbeschriftung in Eingabefenstern knapp unter dem Richtwert**  
`[Belegt]` · **P3** · bekannt: BL-074 (K-01), nachgerechnet
- **Ort:** `app/src/main/java/ch/privat/budget/ui/components/Form.kt:118`, `FormField`
- **Zitat:** `disabledContainerColor = container, errorContainerColor = container,`
- **Heute:** Bei einer falschen Eingabe wird die kleine Beschriftung rot auf hellgrauem Feld: Kontrast 4.34 statt 4.5 (hell), dunkel 5.83. Die Meldung darunter steht auf Weiss und ist mit 4.95 gut.
- **Warum es stört:** Knapp zu schwach, die eigentliche Meldung bleibt lesbar.
- **Vorschlag:** Rot minimal dunkler. `#A94B33` ergibt auf dem Feld 4.92.


#### F. Bausteine und Design-System

**UC-097 · Rohe `Card` statt `AppCard`**  
`[Belegt]` · **P3** · bekannt: BL-091 (B-01 bis B-06)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/CategoriesScreen.kt:324`, `CategoryCard`
- **Zitat:** `colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),`
- **Weitere Stellen:** `SavingsScreen.kt:279`, `SavingsScreen.kt:499`, `SavingsScreen.kt:691`, `SettingsScreen.kt:235`, `SettingsScreen.kt:314`
- **Heute:** Sechs Karten nutzen den Android-Baustein mit von Hand gesetzter Farbe und Ecke.
- **Warum es stört:** Sieht heute gleich aus, läuft bei der nächsten Änderung auseinander.
- **Vorschlag:** `AppCard`.

**UC-098 · Ecken als feste Zahlen**  
`[Belegt]` · **P3** · bekannt: BL-092 (R-01 bis R-24)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:158`, `mehrere Stellen`
- **Zitat:** `RoundedCornerShape(8.dp)`
- **Weitere Stellen:** `OverviewScreen.kt:208`, `OverviewScreen.kt:349`, `OverviewScreen.kt:362`, `SavingsScreen.kt:179`, `SavingsScreen.kt:228`, `SavingsScreen.kt:543`, `SavingsScreen.kt:658`, `Common.kt:209`, `Common.kt:270`, `BookingsScreen.kt:194`, `BookingsScreen.kt:199`, `CategoriesScreen.kt:229`, `CategoriesScreen.kt:274`, `CategoriesScreen.kt:448`, `CategoriesScreen.kt:526`, `CategoriesScreen.kt:541`, `CategoriesScreen.kt:569`, `CategoriesScreen.kt:570`, `EditBookingScreen.kt:597`, `EditBookingScreen.kt:599`, `EditBookingScreen.kt:926`
- **Heute:** Feste Werte 8 und 12 dp statt `Radius.chip` und `Radius.field`. 6 dp (`CategoriesScreen`) gibt es im Design-System nicht.
- **Warum es stört:** Kein sichtbarer Unterschied ausser bei 6 dp.
- **Vorschlag:** Werte aus `Tokens.kt`.

**UC-099 · Weiss und durchscheinendes Weiss fest eingetragen**  
`[Belegt]` · **P3** · bekannt: BL-093 (X-01 bis X-21)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:139`, `mehrere Stellen`
- **Zitat:** `color = Color.White`
- **Weitere Stellen:** `OverviewScreen.kt:201`, `OverviewScreen.kt:367`, `OverviewScreen.kt:147`, `OverviewScreen.kt:151`, `OverviewScreen.kt:170`, `SavingsScreen.kt:188`, `SavingsScreen.kt:195`, `SavingsScreen.kt:215`, `SavingsScreen.kt:229`, `SavingsScreen.kt:230`, `SavingsScreen.kt:386`, `SavingsScreen.kt:544`, `SavingsScreen.kt:545`, `BookingsScreen.kt:180`, `BookingsScreen.kt:197`, `ProjectionScreen.kt:109`, `ProjectionScreen.kt:116`, `PlanScreen.kt:78`, `LockScreen.kt:114`, `Form.kt:169`
- **Heute:** Statt `Brand.colors.onHeader`. Im Lohnmonat kommen 70 % und 80 % Weiss dazu, sonst gilt `onHeaderMuted`: drei Grautöne im Kopf.
- **Warum es stört:** Kontrast ist überall gut, die Töne sind uneinheitlich.
- **Vorschlag:** Farben aus `Brand.colors`.

**UC-100 · Diagrammfarben als Hex-Werte, die meisten ungenutzt**  
`[Belegt]` · **P3** · bekannt: BL-093 (H-08, H-09, B-39)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Charts.kt:60`, `chartPalette`
- **Zitat:** `listOf(Color(0xFF14213D), Gold, Color(0xFF4C6A92), Color(0xFFB08D57), Color(0xFF8FA9C9)`
- **Weitere Stellen:** `Charts.kt:58`
- **Heute:** Zwei Listen mit je sieben Farben, darunter Gold, das laut Regel nicht für Kategorien steht.
- **Warum es stört:** Farbwerte gehören ins Theme.
- **Vorschlag:** Nur die benutzten Farben, in `theme/Color.kt`.

**UC-101 · Zweitknöpfe teils von Hand gebaut**  
`[Belegt]` · **P3** · bekannt: BL-089 (B-07 bis B-12)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Goals.kt:222`, `GoalScreen`
- **Zitat:** `FilledTonalButton(onClick = { onPay(goal.id) }, enabled = goal.saved > 0`
- **Weitere Stellen:** `Goals.kt:223`, `OverviewScreen.kt:636`, `SavingsScreen.kt:756`, `SavingsScreen.kt:770`, `SavingsScreen.kt:773`
- **Heute:** Sechs Stellen nutzen `FilledTonalButton` statt `SecondaryButton`.
- **Warum es stört:** Regel in `CLAUDE.md`: Zweitknöpfe `SecondaryButton`.
- **Vorschlag:** `SecondaryButton` mit Parametern für Abstand und «aktiv».

**UC-102 · Hauptknöpfe in drei Höhen**  
`[Belegt]` · **P3** · bekannt: BL-089 (B-19 bis B-25)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/FixedDetailScreen.kt:94`, `FixedDetailScreen`
- **Zitat:** `if (due != null) Button(onClick = { onBook(due) }, modifier = Modifier.fillMaxWidth()`
- **Weitere Stellen:** `SettingsScreen.kt:249`, `SettingsScreen.kt:253`, `SettingsScreen.kt:287`, `SetupScreen.kt:179`, `ProjectionScreen.kt:117`, `SavingsAccountScreen.kt:77`, `BitpandaScreen.kt:73`, `Goals.kt:221`, `SettingsScreen.kt:274`
- **Bild:** `H384-Einstellungen.jpg`, `H384-Sparkonto.jpg`
- **Heute:** 52 dp in Masken und Einrichtung, 48 dp in Einstellungen, Fixkost und «Ordner wählen», 40 dp bei «Einzahlen» (Sparkonto, Bitpanda, Sparziel), «Neue Kategorie» und «Passwort ändern».
- **Warum es stört:** Gleich wichtige Knöpfe wirken verschieden wichtig.
- **Vorschlag:** Eine Höhe für Hauptknöpfe, eine für Zweitknöpfe in Karten.

**UC-103 · «Schliessen» ist mal Haupt-, mal Zweitknopf**  
`[Belegt]` · **P3** · bekannt: BL-089 (B-26 bis B-29)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Common.kt:259`, `MonthPickerSheet`
- **Zitat:** `FormConfirm(onClick = onDismiss) { Text(tr("Schliessen")) }`
- **Weitere Stellen:** `Common.kt:292`, `Common.kt:311`, `SettingsScreen.kt:402`
- **Bild:** `FH384-F48-Monat_wählen.jpg`, `FH384-F43-Währung.jpg`
- **Heute:** Dunkel in «Monat wählen», «Lohntag», «Letzte Zahlung» und «Stand vor SpendSense», hell in «Währung» und «Fixkost».
- **Warum es stört:** Schliessen bestätigt nichts und muss nicht auffallen.
- **Vorschlag:** Überall `FormDismiss`.

**UC-104 · Textknöpfe ohne gemeinsamen Baustein**  
`[Belegt]` · **P3** · bekannt: BL-089 (B-13 bis B-17)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/ProjectionScreen.kt:430`, `ScenarioCard`
- **Zitat:** `if (plan.scenarioActive) TextButton(onClick = { onReset() }) { Text(tr("Zurücksetzen auf «wie heute»")) }`
- **Weitere Stellen:** `SettingsScreen.kt:468`, `SetupScreen.kt:201`, `SetupScreen.kt:202`
- **Heute:** Aktionen in Karten sind mal `TextButton`, mal `FormAction`, mal eine Zeile mit Pfeil.
- **Warum es stört:** Ränder und Farben unterscheiden sich.
- **Vorschlag:** `FormAction` für Aktionen am Ende einer Karte.

**UC-105 · Pfeile in drei Grössen und vielen Abständen**  
`[Belegt]` · **P3** · bekannt: BL-090 (P-01 bis P-22)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Common.kt:404`, `CalcChevron`
- **Zitat:** `modifier = Modifier.padding(start = 6.dp).size(14.dp).rotate(rotation),`
- **Weitere Stellen:** `OverviewScreen.kt:163`, `OverviewScreen.kt:219`, `OverviewScreen.kt:354`, `OverviewScreen.kt:368`, `OverviewScreen.kt:721`, `OverviewScreen.kt:762`, `OverviewScreen.kt:446`, `SavingsScreen.kt:184`, `SavingsScreen.kt:230`, `BookingsScreen.kt:230`, `YearScreen.kt:335`, `AnalysisScreen.kt:150`, `Charts.kt:98`, `Charts.kt:273`, `CategoriesScreen.kt:353`, `CategoriesScreen.kt:219`, `Form.kt:421`, `SettingsScreen.kt:418`, `OccasionScreens.kt:163`, `ProjectionScreen.kt:224`, `ProjectionScreen.kt:185`
- **Heute:** 12, 14 und 16 dp gross, Abstand 0, 2, 4, 6, 8 oder 10 dp.
- **Warum es stört:** In derselben Karte oder auf Nachbarseiten stehen verschieden grosse Pfeile.
- **Vorschlag:** Zwei Bausteine: Pfeil in Zeilen (16 dp, 6 dp Abstand) und klein neben Text (14 dp, 2 dp).

**UC-106 · Klapp-Pfeile von Hand statt `FoldChevron`**  
`[Belegt]` · **P3** · bekannt: BL-090 (B-30 bis B-33)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:184`, `SavingsScreen`
- **Zitat:** `.size(14.dp).rotate(if (showCalc) -90f else 90f),`
- **Weitere Stellen:** `OverviewScreen.kt:163`, `ProjectionScreen.kt:181`, `Common.kt:400`
- **Heute:** Vier eigene Umsetzungen, eine davon dreht sich bewegt, die anderen springen.
- **Warum es stört:** Regel in `CLAUDE.md`: `FoldChevron`.
- **Vorschlag:** `FoldChevron` mit Grösse als Parameter.

**UC-107 · Listen mit Zustand ohne `key`**  
`[Wahrscheinlich]` · **P3** · bekannt: BL-094 (B-34 bis B-37)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:315`, `SavingsScreen`
- **Zitat:** `monthBudgets.forEach { c ->`
- **Weitere Stellen:** `SavingsScreen.kt:328`, `SavingsScreen.kt:351`, `EditBookingScreen.kt:593`
- **Heute:** Budgetbalken merken sich ihre Länge pro Platz. Favoriten beim Erfassen sind ebenfalls ohne `key`.
- **Warum es stört:** Fällt ein Budget weg, wächst kurz der falsche Balken. Regel in `CLAUDE.md`.
- **Vorschlag:** `key(c.id) { … }`.

**UC-108 · Mehrere Formen für die gleiche Art Auswahl**  
`[Belegt]` · **P3** · bekannt: BL-068 (E-01 bis E-05)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt:210`, `SettingsScreen`
- **Zitat:** `.border(1.dp, if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant`
- **Weitere Stellen:** `SetupScreen.kt:169`, `ProjectionScreen.kt:939`, `EditBookingScreen.kt:685`, `EditBookingScreen.kt:695`
- **Bild:** `H384-Einstellungen.jpg`, `H384-Einrichtung-4.jpg`
- **Heute:** Wochentage sind in den Einstellungen Kreise, in der Einrichtung Chips. Favoriten sind Felder mit 12 dp Ecken, Vorschläge darunter Android-Chips.
- **Warum es stört:** Gleiche Wahl, anderes Bild.
- **Vorschlag:** Eine Form für «eines aus wenigen».

**UC-109 · Hauptzahl springt beim Wechsel der Bereiche**  
`[Belegt]` · **P3** · bekannt: BL-087 (C-05 bis C-09)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OverviewScreen.kt:169`, `OverviewScreen`
- **Zitat:** `style = MaterialTheme.typography.displayMedium,`
- **Weitere Stellen:** `OverviewScreen.kt:201`, `SavingsScreen.kt:386`, `SavingsScreen.kt:188`, `BookingsScreen.kt:197`
- **Bild:** `H384-Übersicht.jpg`, `H384-Lohnmonat.jpg`
- **Heute:** Übersicht und Vermögen 38 sp, Lohnmonat und Buchungen 32 sp.
- **Warum es stört:** Beim Wechsel über die Navigation ändert sich die Grösse derselben Stelle.
- **Vorschlag:** Eine Grösse in allen vier Bereichen.

**UC-110 · Zeilentitel mal gross, mal normal**  
`[Belegt]` · **P3** · bekannt: BL-087 (C-02 bis C-04)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SettingsScreen.kt:121`, `SettingsScreen`
- **Zitat:** `Text(tr("App-Sperre"), style = MaterialTheme.typography.titleMedium)`
- **Weitere Stellen:** `SavingsScreen.kt:481`
- **Bild:** `H384-Einstellungen.jpg`, `H384-Vermögen.jpg`
- **Heute:** «App-Sperre» und «Mitteilungen» sind grösser und fetter als «Mein Plan» und «Mit Passwort schützen». Unter Vermögen steht «Mein Plan» wieder fett.
- **Warum es stört:** Gleichrangige Zeilen wirken verschieden wichtig.
- **Vorschlag:** `bodyLarge` für alle Zeilentitel.

**UC-111 · Bindestriche wirken wie Lücken**  
`[Belegt]` · **P3** · bekannt: BL-087 (C-01)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/theme/Type.kt:27`, `inter`
- **Zitat:** `fontFeatureSettings = "tnum",`
- **Bild:** `H384-Buchungen.jpg`, `FH384-F00-Bitcoin_Sparplan.jpg`
- **Heute:** Gleich breite Ziffern gelten für jeden Text. In Inter wird dadurch auch der Bindestrich breit: «Bitcoin - Kauf», «App - Sperre», «Bank - App».
- **Warum es stört:** Zusammengesetzte Wörter wirken getrennt.
- **Vorschlag:** `tnum` nur für Beträge.

**UC-112 · Infos mit «·» aneinandergereiht**  
`[Belegt]` · **P3** · bekannt: BL-084 (C-14 bis C-17)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsScreen.kt:732`, `FixedMonthCard`
- **Zitat:** `" · $w"`
- **Weitere Stellen:** `MonthBookings.kt:358`, `BookingFilter.kt:179`, `OverviewScreen.kt:572`
- **Heute:** Fixkosten im Lohnmonat und auf der Kategorieseite, «Filter · 2» in der Suche und die zweite Zeile unter «Fällig».
- **Warum es stört:** Regel: eigene Zeile, Ausnahme nur die zweite Zeile einer Buchung.
- **Vorschlag:** Eigene Zeile, «Filter (2)». «Fällig» kann als Buchungszeile gelten.

**UC-113 · Leere Zustände mal mit, mal ohne Karte**  
`[Belegt]` · **P3** · bekannt: BL-045 (Inhalt der Texte)
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/SavingsAccountScreen.kt:59`, `SavingsAccountScreen`
- **Zitat:** `EmptyState(`
- **Bild:** `H384-Sparziel.jpg`, `H384-Bitpanda.jpg`
- **Heute:** «Noch nichts bezahlt» (Sparziel) und «Noch keine Zahlung gebucht» (Fixkost) stehen in einer Karte, die leeren Seiten von Sparkonto und Bitpanda ohne.
- **Warum es stört:** Gleiche Aussage, anderes Bild.
- **Vorschlag:** Leere Liste immer in der Karte, die sonst die Liste enthält.

**UC-114 · «Sparkonto einrichten» ohne Symbol zwischen Zeilen mit Symbol**  
`[Belegt]` · **P3** · neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/OccasionScreens.kt:162`, `NewRow`
- **Zitat:** `Text(label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWe`
- **Bild:** `H384-leer-Vermögen.jpg`
- **Heute:** In der Karte «Konten» haben alle Zeilen ein Symbolfeld, diese beginnt am Kartenrand.
- **Warum es stört:** Der Text steht nicht auf der Linie der anderen Namen.
- **Vorschlag:** Symbolfeld mit «+» oder Sparschwein davor.

**UC-115 · Veraltete Kommentare und unbenutzter Baustein**  
`[Belegt]` · **P3** · bekannt: BL-095 (B-38, B-40), der Hinweis in `Form.kt` ist neu
- **Ort:** `app/src/main/java/ch/privat/budget/ui/screens/Common.kt:41`, `ScreenTitle`
- **Zitat:** `fun ScreenTitle(title: String, modifier: Modifier = Modifier, action: @Composable () -> Unit = {}) {`
- **Weitere Stellen:** `YearScreen.kt:270`, `Form.kt:389`
- **Heute:** `ScreenTitle` wird nirgends benutzt. `YearScreen` spricht von einem goldenen Strich (er ist nachtblau), `Form` von «Rechnen erlaubt», das es nicht mehr gibt.
- **Warum es stört:** Führt bei der nächsten Änderung in die Irre.
- **Vorschlag:** Entfernen beziehungsweise berichtigen.

#### Geprüft: kein Fund

- **384 dp, 100 % Schrift:** keine überdeckten oder aus dem Bild laufenden Elemente auf den Hauptseiten. Ausnahmen stehen in Gruppe B und in «Gilt ab».
- **«+» und Listenende:** Die letzte Zeile bleibt auf allen vier Bereichen erreichbar, die Meldung mit «Rückgängig» sitzt über der Navigation.
- **Navigationsleiste:** Die vier Namen bleiben auch bei 200 % lesbar.
- **Dunkel:** Alle betrachteten Seiten und Fenster sind durchgehend dunkel, keine vergessene helle Fläche.
- **Beträge verbergen:** Auf Übersicht und Vermögen ist jeder Betrag verborgen, auch an den Achsen. Sichtbar bleiben Prozente und Balken, so ist es geregelt.
- **Regeln aus `CLAUDE.md`:** kein `OutlinedTextField`, `AlertDialog` oder `DatePickerDialog`. `composable(` nur einmal, innerhalb von `page`. Kein «›» in Texten. Keine Liste im Fenster mit eigenem senkrechtem Rollen (der Zeitraum-Kalender hat eine feste Höhe).
- **Symbolknöpfe:** Keiner ohne Beschreibung (`contentDescription`).
- **600 dp, 840 dp und Querformat:** Alles ist erreichbar, nur gestreckt.

#### Explizit entkräftet

- **K-02 (BL-074), Goldschrift auf grauem Feld 4.43:** Der Wert stimmt, kommt aber nicht vor. `GoldInk` wird nur einmal benutzt (`OverviewScreen.kt:577`), nicht auf einem grauen Feld.
- **«24.80+12.50» meldet «Ungültiger Betrag»:** Rechnen im Betragsfeld wurde bewusst entfernt (`docs/entscheidungen.md`).
- **Symbolknöpfe 40 dp, Chips 32 dp, Kontrollkästchen 24 dp:** Android reserviert selbst 48 dp.
- **Englischer Kalender mit Sonntag zuerst (Bilder der Fenster):** nur im Test, in der App setzt `MainActivity` die Sprache.
- **Schwarze Schrift auf Dunkel im Zeitraum-Fenster (`FD384-F41`):** Im Test fehlt der Hintergrund des Fensters. Die Filterseite in `D384` ist richtig.
- **Meldung «Als Favorit gespeichert» bleibt stehen:** Folge der Testuhr, nicht der App.
- **Knopf «Wählen» bei der Fixkost ohne Datum:** liegt an den Testdaten.
- **Weisses Blatt unter Buchungen, keine dritte Zeile in «Letzte Bewegungen», kein eigenes Querformat:** bewusst so entschieden.

#### Blinde Flecken

- `audit-config.json` fehlt, wie in Pass 0 vermerkt. Es galten die Vorgaben aus dem Playbook, `CLAUDE.md` und `docs/ui-standards.md`.
- Die Bilder sind kein echtes Handy: keine Tastatur, keine echte Status- und Navigationsleiste, keine Bewegung, keine Vibration.
- Eingabefenster wurden auf dem Wegwerf-Branch ohne Android-Fensterrahmen gezeichnet. Griff, Abdunkelung und Rollen des Fensters sind darum nicht beurteilt.
- Englisch und Spanisch wurden nicht abgebildet. Längere Wörter könnten dort schon bei normaler Schrift umbrechen.
- Nicht abgebildet: Sperrbildschirm, aufgeklappte Mitteilungen mit «Uhrzeit», kommende Buchungen als eigene Seite, «Rückzahlung erfassen», Meldung mit «Rückgängig», Filter in den Reihen mit sichtbarem Bildschirm. Funde dazu stammen nur aus dem Code.
- Fenster bei 130 % und im Querformat sowie die Reihen 600 und 840 dp wurden nicht Bild für Bild, sondern höchstens in Übersichten angeschaut.

#### Offene Fragen an Yannic

1. Welche Schriftgrösse ist auf dem Handy eingestellt? Bei normaler Schrift sinken die neun P1-Funde auf «bei Gelegenheit».
2. Fragen 3 (Aktionen neben Titeln), 4 (48-dp-Zeilen) und 5 (Gold oder Grün) aus `docs/backlog.md` sind weiter offen. Davon hängen die Gruppen C und D sowie «Gespartes ist mal Gold, mal Grün» ab.

#### Gelesene App-Dateien: 49

- **Ganz gelesen (46):** `ui/BudgetApp.kt`, `ui/Privacy.kt`, `MainActivity.kt`; `ui/theme/`: Color, Theme, ThemeFade, Tokens, Type; `ui/components/`: AskSheet, BookingRow, Feedback, Form, InputSheet, SubPage, SwipeBookingRow, TabHeader; `ui/screens/`: alle 28 Dateien (AnalysisScreen, BackupPassword, BalanceDialog, BitcoinScreen, BitpandaKeyDialog, BitpandaScreen, BookingFilter, BookingsScreen, BtcOpeningDialog, CategoriesScreen, Charts, Common, CurrencySheets, EditBookingScreen, FixedDetailScreen, Goals, LockScreen, MonthBookings, OccasionScreens, OverviewScreen, PlanScreen, ProjectionScreen, RepaymentsScreen, SavingsAccountScreen, SavingsScreen, SettingsScreen, SetupScreen, YearScreen); `res/values/themes.xml`, `res/values-v31/themes.xml`.
- **Teilweise (3):** `ui/Icons.kt`, `ui/CategoryIcons.kt`, `util/Money.kt`.

### Pass 2: Accessibility, Tastatur, Zustände, System-Chrome

**App-Stand:** `c909d28`. Dateipfade ohne Vorspann liegen unter `app/src/main/java/ch/privat/budget/`. Bilder unter `audit-ux-2027-q1/pass-2/` im Projektordner, erfundene Beträge.

**Ergebnis:** 27 Funde (UC-116 bis UC-142): P0 0, P1 2, P2 10, P3 15.

#### 1. Tastatur und Formulare

##### UC-116: Speichern scheitert, der Grund steht ausserhalb des Bildes

- **Nachweis:** [Belegt]. Bilder `pass-2/PH-Buchung-Fehler-unten.jpg`, `PH-Buchung-nurBetrag-Tastatur.jpg`, `PH-Fixkost-Fehler-unten.jpg`
- **Ort und Zitat:** `ui/screens/EditBookingScreen.kt:510`, `save`: `} else feedback.reject()`; `ui/screens/ProjectionScreen.kt:915`, `FixedCostScreen`: `} else feedback.reject()`. Ebenso: `ui/screens/EditBookingScreen.kt:469` und `:477` (Übertrag und Bitcoin)
- **Heute:** «Speichern» vibriert bei einem Fehler nur. Die Seite springt nicht zum ersten Fehler und setzt den Cursor nicht dorthin. Gemessen bei 384 x 832 dp: Nach unten gescrollt liegt «Betrag fehlt» bei y = -69 dp (Buchung) und -89 dp (Fixkost), also unsichtbar. Bei der Fixkost ist auch «Eines der beiden Felder ausfüllen» unsichtbar (19 dp, hinter der Titelzeile): kein einziger Hinweis im Bild. Mit offener Tastatur (300 dp) und nur einem Betrag liegt «Kategorie fehlt» bei 668 dp, der sichtbare Teil endet bei rund 430 dp.
- **Warum es stört:** Man drückt «Speichern», es vibriert, und auf der Seite ist nichts zu sehen. An der Kasse wirkt das wie ein Fehler der App.
- **Vorschlag:** Bei einem Fehler zum obersten fehlenden Feld scrollen und den Cursor dorthin setzen, bei der Kategorie nur scrollen. Die Texte bleiben.
- **Vorläufige Priorität:** P1

##### UC-117: Eingabefenster: «Speichern» liegt bei offener Tastatur unter dem Rand

- **Nachweis:** [Belegt]. Messung `AuditP2SheetTest`: echte Fenster bei 384 x 500 dp, das entspricht dem Platz über einer 300 dp hohen Tastatur
- **Ort und Zitat:** `ui/components/InputSheet.kt:68`, `InputSheet`: `.verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 12.dp),`. Ebenso: alle Fenster mit `InputSheet`; betroffen sind die langen: Kategorie bearbeiten, Monatslohn mit 13. Monatslohn, Sparziel bearbeiten
- **Heute:** Die Knöpfe gehören zum scrollbaren Inhalt. Bei 500 dp Höhe ist «Speichern» in «Kategorie bearbeiten» (3 von 3 Zuständen mit Budget) und im «Monatslohn» mit 13. Monatslohn (2 von 3 Zuständen) nicht sichtbar, im dritten und in «Sparziel bearbeiten» angeschnitten. In den übrigen Fenstern mit Tastatur ist er ganz zu sehen.
- **Warum es stört:** Nach dem Tippen muss man zuerst die Tastatur schliessen oder scrollen. Auf den Erfassungsseiten steht «Speichern» dagegen immer fest unten.
- **Vorschlag:** Knöpfe aus dem scrollbaren Teil nehmen und unten im Fenster fest anzeigen, über der Tastatur. Eine Änderung in `InputSheet` genügt für alle Fenster.
- **Vorläufige Priorität:** P2

##### UC-118: Fenster und neue Fixkost öffnen ohne Cursor im ersten Feld

- **Nachweis:** [Belegt]. Messung der Fokus-Angabe in 40 Fensterzuständen und zwei Seiten
- **Ort und Zitat:** `ui/screens/ProjectionScreen.kt:904`, `FixedCostScreen`: `focusRequester = remember { androidx.compose.ui.focus.FocusRequester() },`. Ebenso: alle Eingabefenster mit Feldern
- **Heute:** In keinem der 40 geprüften Fensterzustände mit Textfeld ist beim Öffnen ein Feld aktiv, auch nicht in Fenstern mit nur einem Feld (Vermögensziel, Übrige Ausgaben, Sparkonto abgleichen, Passwort eingeben). «Neue Fixkost» öffnet ebenfalls ohne Cursor: Der `FocusRequester` wird angelegt, aber nie benutzt. «Neue Buchung» setzt den Cursor richtig in den Betrag.
- **Warum es stört:** Jedes Mal ein zusätzlicher Tipp. `docs/ui-standards.md` verlangt «Fokus direkt im ersten Feld».
- **Vorschlag:** Cursor setzen bei «Neue Fixkost» und in Fenstern mit genau einem leeren oder zu ändernden Feld. In Fenstern mit mehreren Feldern und Auswahlen beim Bearbeiten nicht, dort würde die Tastatur den Inhalt verdecken.
- **Vorläufige Priorität:** P2

##### UC-119: Suche: Cursor fehlt, kein Löschen, Suchtaste ohne Wirkung

- **Nachweis:** [Belegt]. Bilder `pass-2/PZ-Suche-offen.jpg`, `PZ-Suche.jpg`. Cursor und fehlendes ✕ gemessen; Wirkung der Suchtaste nur aus dem Code: [Wahrscheinlich]
- **Ort und Zitat:** `ui/components/Form.kt:297`, `HeaderSearchField`: `keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),`
- **Heute:** Die Lupe öffnet die Suche, das Feld ist aber nicht aktiv (gemessen). Bei eingegebenem Text gibt es keinen Knopf zum Leeren. Die Tastatur zeigt eine Suchtaste, für die keine Aktion hinterlegt ist: Ohne Angabe schliesst Compose die Tastatur nur bei «Fertig», nicht bei «Suchen». Sie verdeckt weiter die Treffer.
- **Warum es stört:** Wer die Lupe antippt, will schreiben. Danach stehen Tastatur und Treffer einander im Weg.
- **Vorschlag:** Beim Öffnen Cursor ins Feld, ✕ rechts bei vorhandenem Text, Suchtaste schliesst die Tastatur. Nach der Rückkehr aus einer Buchung nicht wieder aufklappen.
- **Vorläufige Priorität:** P2

##### UC-120: Mehrere Felder im Fenster: Taste «Weiter» nicht festgelegt

- **Nachweis:** [Wahrscheinlich]
- **Ort und Zitat:** `ui/components/Form.kt:104`, `FormField`: `keyboardOptions: KeyboardOptions = KeyboardOptions.Default,`. Ebenso: Sparziel, Bitcoin-Startbestand, Monatslohn, Passwort festlegen, Ersteinrichtung, Anlass
- **Heute:** Nur Betrag, «Zahlung an» und «Wofür» beim Erfassen legen die Taste der Tastatur fest. Alle anderen Felder überlassen sie dem Handy. Welche Taste die Samsung-Tastatur zeigt und ob sie ins nächste Feld führt, liess sich hier nicht prüfen.
- **Warum es stört:** Bei zwei Feldern (Passwort zweimal) muss man das zweite wohl antippen.
- **Vorschlag:** In Masken mit mehreren Feldern «Weiter» bis zum vorletzten, «Fertig» beim letzten Feld.
- **Vorläufige Priorität:** P3

##### UC-121: Passwort der Sicherung lässt sich beim Eintippen nicht anzeigen

- **Nachweis:** [Belegt]
- **Ort und Zitat:** `ui/screens/BackupPassword.kt:93`, `PasswordField`: `visualTransformation = PasswordVisualTransformation(),`. Ebenso: `ui/screens/BitpandaKeyDialog.kt` (dort wird meist eingefügt)
- **Heute:** Festlegen, Wiederholen und Eingeben zeigen nur Punkte, ohne Auge zum Anzeigen. Einfügen aus einem Passwort-Manager ist möglich.
- **Warum es stört:** Direkt darüber steht «Ohne Passwort ist die Sicherung unbrauchbar». Ein Tippfehler beim Wiederherstellen ist nicht zu erkennen.
- **Vorschlag:** Auge rechts im Feld, das die Zeichen zeigt. Das Symbol gibt es schon (`AppIcons.Eye`).
- **Vorläufige Priorität:** P3

##### UC-122: Ersteinrichtung: Fehler steht am Ende der Seite, unter der Tastatur

- **Nachweis:** [Belegt]. Bilder `pass-2/PSETUP-Lohn-Fehler.jpg`, `PSETUP-Zurueck.jpg`
- **Ort und Zitat:** `ui/screens/SetupScreen.kt:185`, `SetupScreen`: `error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }`
- **Heute:** Lohntag 45, dann «Weiter»: «Tag von 1 bis 31» steht nicht beim Feld, sondern unter dem Schalter «13. Monatslohn», bei offener Tastatur bei y = 450 dp und damit unsichtbar. Das Feld wird nicht rot, es gibt keine Vibration. Bei zwei Feldern sagt «Ungültiger Betrag» nicht, welches gemeint ist.
- **Warum es stört:** «Weiter» scheint nichts zu tun.
- **Vorschlag:** Fehlertext und roter Rahmen direkt am betroffenen Feld, wie auf den anderen Masken.
- **Vorläufige Priorität:** P3
- **Vermerk:** Betrifft nur die erste Benutzung oder ein neues Handy. Nicht Teil der abgewählten Punkte FM-27Q1-160 bis 162.

#### 2. Vorlesefunktion und WCAG 2.2

##### UC-123: Vorlesen: Gewähltes ist nur an der Farbe erkennbar

- **Nachweis:** [Belegt]
- **Ort und Zitat:** `ui/screens/Common.kt:272`, `PickCell`: `.clickable(enabled = enabled, onClick = onClick),`; `ui/screens/SettingsScreen.kt:211`, `SettingsScreen`: `.clickable { vm.setBtcReminder(if (on) null else d) },`. Ebenso: Symbolwahl in «Kategorie bearbeiten» (`ui/screens/CategoriesScreen.kt`)
- **Heute:** Monat, Tag, Wochentag und Symbol melden der Vorlesefunktion keinen Zustand «ausgewählt». Die Bausteine `FormSegments` und die Kategoriekacheln tun es.
- **Warum es stört:** Mit Vorlesefunktion ist die Auswahl nicht zu erkennen (WCAG 4.1.2).
- **Vorschlag:** `selectable(selected, role = Role.RadioButton)` statt `clickable`.
- **Vorläufige Priorität:** P3
- **Vermerk:** Entscheid in `docs/entscheidungen.md`: «Ausbau der Vorlesefunktion» ist abgelehnt. Nur dokumentiert, darum höchstens P3.

##### UC-124: Vorlesen: Zeilen mit Schalter oder Kästchen sind doppelt und teils ohne Namen

- **Nachweis:** [Belegt]. Semantik-Messung: «OHNE-NAMEN» bei Einstellungen (Rolle Switch) und Offene Rückzahlungen (Rolle Checkbox)
- **Ort und Zitat:** `ui/screens/SettingsScreen.kt:526`, `ReminderSwitch`: `androidx.compose.material3.Switch(checked = checked, onCheckedChange = onChange)`; `ui/screens/RepaymentsScreen.kt:87`, `RefundRow`: `Checkbox(checked = checked, onCheckedChange = if (onOpen != null) onChange else null)`. Ebenso: App-Sperre und Passwortschutz in den Einstellungen, «Rücklagen übertragen» (`ui/screens/SavingsAccountScreen.kt`), Budgetvorschläge (`ui/screens/CategoriesScreen.kt`)
- **Heute:** Zeile und Schalter sind zwei getrennte Ziele, der Schalter hat keinen Namen. Bei den Rückzahlungen heisst das Kästchen gar nicht, obwohl es die Auswahl trägt.
- **Warum es stört:** Vorgelesen wird nur «Schalter, aus» (WCAG 4.1.2).
- **Vorschlag:** `toggleable` auf der ganzen Zeile wie in `FormSwitch`; beim Kästchen die Bezeichnung der Zahlung als Beschreibung.
- **Vorläufige Priorität:** P3
- **Vermerk:** Entscheid in `docs/entscheidungen.md`: «Ausbau der Vorlesefunktion» ist abgelehnt. Nur dokumentiert, darum höchstens P3.

##### UC-125: Vorlesen: Fehler nach «Speichern» werden nicht gemeldet

- **Nachweis:** [Belegt]. Suche im Code: kein `liveRegion`, kein `error()` in `ui/`
- **Ort und Zitat:** `ui/components/Form.kt:440`, `HeaderAmountField`: `error ?: hint.orEmpty(), style = MaterialTheme.typography.bodySmall, color = if (error != null)`. Ebenso: Fehlertexte in `SetupScreen`, `CategoryPicker` und bei der Sicherung
- **Heute:** Fehler im Kopf und unter der Kategorie sind gewöhnlicher Text ohne Ansage. Die Felder selbst melden bei `isError` nur «Fehler». Meldungen unten (Snackbar) sagt Material selbst an.
- **Warum es stört:** WCAG 4.1.3 verlangt eine Ansage ohne Fokuswechsel.
- **Vorschlag:** Fehlertexte als Live-Region auszeichnen. Mit dem Sprung zum Feld aus UC-116 wäre der grösste Teil erledigt.
- **Vorläufige Priorität:** P3
- **Vermerk:** Entscheid in `docs/entscheidungen.md`: «Ausbau der Vorlesefunktion» ist abgelehnt. Nur dokumentiert, darum höchstens P3.

##### UC-126: Vorlesen: keine Seite hat Überschriften

- **Nachweis:** [Belegt]. Semantik-Messung: 0 Überschriften auf 34 gemessenen Seiten und Zuständen
- **Ort und Zitat:** `ui/screens/Common.kt:54`, `SectionLabel`: `fun SectionLabel(text: String, modifier: Modifier = Modifier) {`
- **Heute:** Seitentitel und Abschnittstitel sind für die Vorlesefunktion normaler Text.
- **Warum es stört:** Man kann nicht von Abschnitt zu Abschnitt springen (WCAG 1.3.1).
- **Vorschlag:** `heading()` in `SectionLabel`, `TabHeader` und `SubPage`: drei Stellen.
- **Vorläufige Priorität:** P3
- **Vermerk:** Entscheid in `docs/entscheidungen.md`: «Ausbau der Vorlesefunktion» ist abgelehnt. Nur dokumentiert, darum höchstens P3.

##### UC-127: Vorlesen: Pfeile der Jahreswahl heissen «Vorheriger Monat»

- **Nachweis:** [Belegt]. Semantik-Messung auf `Jahr` und `Auswertung-Jahr`
- **Ort und Zitat:** `ui/screens/Common.kt:206`, `MonthSwitcher`: `Icon(AppIcons.Back, contentDescription = tr("Vorheriger Monat"), tint = if (canPrev) main else off)`. Ebenso: Jahresübersicht und Auswertung «Jahr»
- **Heute:** Der gleiche Baustein wechselt dort Jahre, vorgelesen wird «Monat».
- **Warum es stört:** Falsche Angabe (WCAG 2.4.6).
- **Vorschlag:** Beschreibung als Parameter: «Vorheriges Jahr», «Nächstes Jahr».
- **Vorläufige Priorität:** P3
- **Vermerk:** Entscheid in `docs/entscheidungen.md`: «Ausbau der Vorlesefunktion» ist abgelehnt. Nur dokumentiert, darum höchstens P3.

##### UC-128: Vorlesen: Diagramme lassen sich nur durch Antippen der Zeichnung bedienen

- **Nachweis:** [Belegt]
- **Ort und Zitat:** `ui/screens/Charts.kt:155`, `MonthBars`: `detectTapGestures { o -> selected = ((o.x - gutter) / ((size.width - gutter) / bars.size)).toInt()`. Ebenso: Vermögensverlauf (`ui/screens/Charts.kt`), Sparprojektion, 12 Monate einer Kategorie
- **Heute:** Jede Zeichnung hat eine gute Beschreibung des gewählten Monats. Einen anderen Monat wählen geht nur mit dem Finger auf der Zeichnung. Bei Kategorie und Projektion stehen dieselben Werte zusätzlich in einer Liste, bei den 12 Monaten der Auswertung und beim Vermögensverlauf nicht.
- **Warum es stört:** Mit Vorlesefunktion oder Tastatur sind frühere Monate nicht erreichbar (WCAG 2.1.1).
- **Vorschlag:** Aktionen «Vorheriger Monat» und «Nächster Monat» an der Zeichnung.
- **Vorläufige Priorität:** P3
- **Vermerk:** Entscheid in `docs/entscheidungen.md`: «Ausbau der Vorlesefunktion» ist abgelehnt. Nur dokumentiert, darum höchstens P3.

##### UC-129: Vorlesen: gleichnamige «Buchen»-Knöpfe und Punkte ohne Text

- **Nachweis:** [Belegt]
- **Ort und Zitat:** `ui/screens/OverviewScreen.kt:640`, `DueRowLayout`: `) { Text(primary, maxLines = 1, softWrap = false) }`; `ui/screens/SetupScreen.kt:113`, `SetupScreen`: `Box(Modifier.size(if (i == step) 10.dp else 8.dp).background(`
- **Heute:** Unter «Fällig» heissen alle Knöpfe «Buchen», ohne den Posten zu nennen. In der Ersteinrichtung gibt es zum Fortschritt nur Punkte, ohne «Schritt 2 von 5».
- **Warum es stört:** Ohne Blick auf die Zeile ist unklar, was gebucht wird.
- **Vorschlag:** Beschreibung «Miete buchen»; Punkte mit «Schritt {0} von {1}».
- **Vorläufige Priorität:** P3
- **Vermerk:** Entscheid in `docs/entscheidungen.md`: «Ausbau der Vorlesefunktion» ist abgelehnt. Nur dokumentiert, darum höchstens P3.

#### 3. Zustände

##### UC-130: Zurück zur Übersicht: Aufgeklapptes ist zu, die Stelle ist weg

- **Nachweis:** [Belegt]. Bilder `pass-2/PH-Rueckkehr-vorher.jpg`, `PH-Rueckkehr-nachher.jpg`. Übersicht gemessen, Ziele und Auswertung nur aus dem Code
- **Ort und Zitat:** `ui/screens/OverviewScreen.kt:117`, `OverviewScreen`: `var showFreeDetails by remember { mutableStateOf(false) }`; `ui/screens/OverviewScreen.kt:118`, `OverviewScreen`: `var showAllDue by remember { mutableStateOf(false) }`; `ui/screens/Charts.kt:75`, `ExpenseRanking`: `var showAll by remember { mutableStateOf(false) }`. Ebenso: «Abgeschlossene Ziele» (`ui/screens/Goals.kt`), «Alle anzeigen» in der Auswertung (`ui/screens/Charts.kt`)
- **Heute:** Rechnung «Frei bis zum Lohn» und «Alle 4 anzeigen» öffnen, nach unten scrollen, eine Unterseite öffnen, zurück: Beides ist zugeklappt. Die Scrollzahl bleibt gleich (1020 px), der Inhalt darüber ist aber kürzer: Statt «Fixkosten bis dahin» steht der Posten «Internet und Handy» im Bild.
- **Warum es stört:** Die Zeilen der Rechnung führen selbst auf Unterseiten. Wer mehrere nacheinander prüft, muss jedes Mal neu aufklappen und suchen. Der Lohnmonat merkt sich den Zustand.
- **Vorschlag:** `rememberSaveable` wie im Lohnmonat.
- **Vorläufige Priorität:** P2

##### UC-131: Aktualisieren unter Vermögen ohne Verbindung: kein Hinweis

- **Nachweis:** [Belegt]. Suche im Code: `price.failed` wird nur auf der Seite Bitcoin angezeigt
- **Ort und Zitat:** `ui/screens/SavingsScreen.kt:381`, `SavingsScreen`: `ScrollTabPage(refreshing = refreshing, onRefresh = onRefreshPrice, header = {`; `ui/screens/OverviewScreen.kt:524`, `BitcoinCard`: `if (price.failed) tr(" (offline)") else if (price.unconfirmed) tr(" (neuer Kurs unbestätigt)") else ""`
- **Heute:** Vermögen lässt sich nach unten ziehen. Klappt der Abruf nicht, verschwindet der Kreis wie bei Erfolg. Ob der Wert von heute oder von letzter Woche ist, steht nur auf der Seite Bitcoin.
- **Warum es stört:** Man hält einen alten Bitcoin-Wert und damit das Gesamtvermögen für aktuell.
- **Vorschlag:** Wer selbst aktualisiert und keine Verbindung hat, bekommt eine kurze Meldung, z. B. «Kein neuer Kurs, Stand 30. Dez., 18:04». Beim automatischen Abruf bleibt es still.
- **Vorläufige Priorität:** P2

##### UC-132: Hinweis «neuer Kurs unbestätigt» ist abgeschnitten

- **Nachweis:** [Belegt]. Bilder `pass-2/PKURS-unbestaetigt.jpg`, `PKURS-unbestaetigt-CoinGecko.jpg`, 384 dp
- **Ort und Zitat:** `ui/screens/OverviewScreen.kt:527`, `BitcoinCard`: `color = muted, maxLines = 1,`
- **Heute:** Zu lesen ist «Bitpanda, 31. Dez., 06:53 (neuer Kurs». Das entscheidende Wort «unbestätigt» fehlt, ohne Auslassungspunkte. «(offline)» passt.
- **Warum es stört:** Der halbe Satz sagt das Gegenteil: Er klingt, als sei der Kurs neu.
- **Vorschlag:** Hinweis auf eine eigene Zeile, z. B. «Neuer Kurs unbestätigt».
- **Vorläufige Priorität:** P2

##### UC-133: Graue Knöpfe sagen nicht, was fehlt

- **Nachweis:** [Belegt]
- **Ort und Zitat:** `ui/screens/Goals.kt:273`, `GoalDialog`: `val ok = name.isNotBlank() && target != null && saved != null`; `ui/screens/Goals.kt:223`, `GoalScreen`: `FilledTonalButton(onClick = { moving = false }, enabled = goal.saved > 0,`. Ebenso: `ui/screens/OccasionScreens.kt` (Name), `ui/screens/CategoriesScreen.kt` (Name), `ui/screens/BtcOpeningDialog.kt` (Menge), «Bezahlen» und «Abheben» bei leerem Sparziel
- **Heute:** Auf den Erfassungsseiten ist «Speichern» immer aktiv und zeigt danach, was fehlt. In Eingabefenstern ist der Knopf grau, solange etwas fehlt, ohne Angabe. Beim Sparziel gibt es die rote Markierung am Namen sogar, sie erscheint aber nur über «Ziel abschliessen», weil «Speichern» gesperrt ist.
- **Warum es stört:** Zwei Verhalten für dasselbe. Bei Fenstern mit nur einem leeren Feld ist der Grund klar, bei Sparziel und Anlass mit mehreren Feldern nicht.
- **Vorschlag:** In Fenstern mit mehreren Pflichtangaben wie auf den Seiten: Knopf aktiv, Fehlertext am Feld. Fenster mit einem Feld bleiben, wie sie sind. Bei leerem Sparziel «Bezahlen» und «Abheben» weglassen, bis Geld darin liegt.
- **Vorläufige Priorität:** P2
- **Vermerk:** Teilweise bekannt: BL-041 (Bitcoin-Startbestand).

##### UC-134: Vier Felder werden rot, ohne zu sagen warum

- **Nachweis:** [Belegt]
- **Ort und Zitat:** `ui/screens/Goals.kt:290`, `GoalDialog`: `isError = (tried || targetText.isNotBlank()) && target == null`; `ui/screens/BtcOpeningDialog.kt:58`, `BtcOpeningDialog`: `isError = satsText.isNotBlank() && sats == null,`; `ui/screens/OverviewScreen.kt:662`, `GoalAmountDialog`: `isError = text.isNotBlank() && amount == null, modifier = Modifier.fillMaxWidth(),`. Ebenso: Zielbetrag und «Schon zurückgelegt» (`ui/screens/Goals.kt`), Menge in BTC (`ui/screens/BtcOpeningDialog.kt`), Betrag im Fenster «zurücklegen» (`ui/screens/OverviewScreen.kt`)
- **Heute:** Bei einer ungültigen Eingabe wird nur die Beschriftung rot. Alle Felder mit `AmountField` zeigen dazu «Ungültiger Betrag». Das Feld hat keinen roten Rand, weil `FormField` alle Linien ausblendet.
- **Warum es stört:** Fehler nur über die Farbe (WCAG 1.4.1 und 3.3.1).
- **Vorschlag:** `AmountField` verwenden, bei der Menge «Bitte die Menge so eingeben: 0.05» wie in der Einrichtung.
- **Vorläufige Priorität:** P2

##### UC-135: Ausgeschaltete Schalter sind fast unsichtbar

- **Nachweis:** [Belegt]. Bild `pass-2/PH-Buchung-Fehler-unten.jpg` («Kosten teilen»), Kontrast per Skript aus den Farbwerten
- **Ort und Zitat:** `ui/theme/Theme.kt:33`, `LightColors`: `outline = Color(0xFFD9DCE2),`; `ui/theme/Theme.kt:64`, `DarkColors`: `outline = Color(0xFF34405C),`. Ebenso: alle Schalter, hell und dunkel
- **Heute:** Rand und Punkt eines ausgeschalteten Schalters nutzen `outline`: hell 1.37:1 zur Karte und 1.20:1 zur Spur, dunkel 1.52:1 und 1.24:1. Nötig sind 3:1.
- **Warum es stört:** Der Schalter sieht gesperrt aus (WCAG 1.4.11).
- **Vorschlag:** Eigene Schalterfarben mit `onSurfaceVariant` für Rand und Punkt im ausgeschalteten Zustand, an einer Stelle für alle Schalter.
- **Vorläufige Priorität:** P2
- **Vermerk:** Kontraste gehören auch zu Pass 1: In Pass 4 auf Überschneidung prüfen.

##### UC-136: Favorit entfernen: nur durch langes Drücken, ohne Hinweis

- **Nachweis:** [Belegt]
- **Ort und Zitat:** `ui/screens/EditBookingScreen.kt:611`, `EditBookingScreen`: `onLongClick = { feedback.longPress(); removeFavorite = f },`
- **Heute:** Ein Favorit lässt sich nur mit langem Drücken entfernen. Weder in der App noch für die Vorlesefunktion steht das irgendwo.
- **Warum es stört:** Wer einen falschen Favoriten speichert, findet den Weg nicht.
- **Vorschlag:** Stern in der Buchung schaltet um: Ist der Inhalt schon Favorit, ist er gefüllt und entfernt ihn. Langes Drücken bleibt.
- **Vorläufige Priorität:** P3

##### UC-137: Ersteinrichtung: «13. Monatslohn» reagiert nur auf den Schalter

- **Nachweis:** [Belegt]
- **Ort und Zitat:** `ui/screens/SetupScreen.kt:154`, `SetupScreen`: `Switch(checked = thirteenth, onCheckedChange = { thirteenth = it })`
- **Heute:** Der Text daneben ist nicht antippbar. Überall sonst schaltet die ganze Zeile.
- **Warum es stört:** Uneinheitlich, kleineres Ziel.
- **Vorschlag:** `FormSwitch` verwenden.
- **Vorläufige Priorität:** P3

##### UC-138: Fixkost nach Neustart: leere Seite statt Ladezustand

- **Nachweis:** [Belegt]
- **Ort und Zitat:** `ui/BudgetApp.kt:550`, `BudgetApp`: `ch.privat.budget.ui.components.SubPage(tr("Fixkost"), { navController.popBackStack() }) {}`
- **Heute:** Baut Android die Seite neu auf, steht nur «Fixkost» über einem leeren Blatt, bis der Plan geladen ist. Normal ist das sehr kurz. Fehlt die Fixkost inzwischen, bleibt die Seite leer.
- **Warum es stört:** Im zweiten Fall eine Sackgasse ohne Erklärung.
- **Vorschlag:** Nach dem Laden «Fixkost gelöscht» zeigen wie in `FixedDetailScreen`.
- **Vorläufige Priorität:** P3
- **Vermerk:** Verwandt mit BL-045 (leere Seiten), dort ist diese Stelle nicht genannt.

##### UC-139: Animationen aus: Sperre wartet trotzdem, Kurs-Pfeil steht still

- **Nachweis:** [Wahrscheinlich]
- **Ort und Zitat:** `ui/BudgetApp.kt:134`, `BudgetApp`: `kotlinx.coroutines.delay(ch.privat.budget.ui.screens.LOCK_PROMPT_DELAY_MS)`; `ui/screens/OverviewScreen.kt:539`, `BitcoinCard`: `} while (loading)`
- **Heute:** Sind Animationen im Handy ausgeschaltet, laufen alle Übergänge der App sofort ab (Compose übernimmt die Einstellung). Die feste Wartezeit von 1.9 Sekunden vor der Fingerabdruck-Abfrage bleibt aber, und beim Laden des Kurses ist kein Zeichen mehr zu sehen, weil nur der drehende Pfeil es zeigt.
- **Warum es stört:** 1.9 Sekunden vor einem fertigen Bild.
- **Vorschlag:** Bei ausgeschalteten Animationen ohne Wartezeit abfragen, beim Laden «Kurs wird geladen …» zeigen.
- **Vorläufige Priorität:** P3
- **Vermerk:** Die 1.9 Sekunden selbst sind gewollt (Entscheid), es geht nur um den Fall ohne Animationen.

#### 4. System-Leisten, Zurück, Beträge verbergen

##### UC-140: Uhr und Akku verschwinden nach dem Scrollen auf drei der vier Hauptseiten

- **Nachweis:** [Belegt]. Bilder `pass-2/PH-Status-Übersicht.jpg`, `PH-Status-Buchungen.jpg`, `PH-Status-Lohnmonat.jpg`, `PH-Status-Vermögen.jpg`, mit 32 dp Statusleiste; Kontrast am Bild gemessen
- **Ort und Zitat:** `ui/BudgetApp.kt:218`, `BudgetApp`: `c.isAppearanceLightStatusBars = false`; `ui/components/TabHeader.kt:158`, `ScrollTabColumn`: `Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState())) {`; `ui/screens/OverviewScreen.kt:123`, `OverviewScreen`: `Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {`. Ebenso: Übersicht, Lohnmonat und Vermögen im hellen Modus
- **Heute:** Die App stellt die Symbole der Statusleiste fest auf Weiss. Auf Übersicht, Lohnmonat und Vermögen scrollt der dunkle Kopf weg, danach liegen Weiss auf Hellgrau oder Weiss: 1.00:1 bis 1.08:1. Zusätzlich läuft der Inhalt unter die Uhr. Buchungen hat dafür einen nachtblauen Streifen: 16.0:1. Im dunklen Modus ist alles lesbar (über 15:1).
- **Warum es stört:** Uhrzeit, Empfang und Akku sind unlesbar, sobald man auf der meistgenutzten Seite scrollt. Der Code nennt das Problem bei `ScrollTabList` selbst und löst es nur dort.
- **Vorschlag:** Denselben Streifen wie in `ScrollTabList` auch in `ScrollTabColumn` und auf der Übersicht einsetzen, am besten als ein Baustein.
- **Vorläufige Priorität:** P1

##### UC-141: Offenes Eingabefenster: Uhr dunkel auf abgedunkeltem Nachtblau

- **Nachweis:** [Belegt]. Einstellung der Statusleiste am offenen Fenster gemessen (dunkle Symbole = ja); Kontrast aus Farbwerten gerechnet
- **Ort und Zitat:** `ui/components/InputSheet.kt:59`, `InputSheet`: `ModalBottomSheet(`. Ebenso: alle Fenster aus `InputSheet`, nur heller Modus
- **Heute:** Das Fenster von Material stellt im hellen Modus dunkle Symbole ein. Hinter der Statusleiste liegt meist der abgedunkelte nachtblaue Kopf (#0E1629): 1.17:1. Beim Öffnen wechselt die Uhr von Weiss zu Schwarz und verschwindet. Die Einstellung folgt der Darstellung der App, auch wenn das Handy anders eingestellt ist (gemessen). Im dunklen Modus sind die Symbole hell und lesbar.
- **Warum es stört:** Kurzes Flackern bei jedem Fenster, danach keine Uhrzeit.
- **Vorschlag:** Dem Fenster (z. B. über `ModalBottomSheetProperties`) helle Symbole für die Statusleiste vorgeben, die Navigationsleiste bleibt wie heute.
- **Vorläufige Priorität:** P2

##### UC-142: Beträge verborgen: Umrechnung einer Fremdwährung bleibt lesbar

- **Nachweis:** [Belegt]
- **Ort und Zitat:** `ui/screens/EditBookingScreen.kt:568`, `EditBookingScreen`: `converted = if (foreign && amount != null) "= " + Money.format(amount) else null,`
- **Heute:** Bei Euro, Peso und Dollar steht «= CHF 15.10» auch bei verborgenen Beträgen. Es ist ein fertiger Text, kein Eingabefeld.
- **Warum es stört:** Widerspricht der Regel in `CLAUDE.md`. Der Schaden ist klein, weil der eingegebene Betrag direkt darüber ebenfalls sichtbar ist.
- **Vorschlag:** `ui.money()` verwenden, oder die Ausnahme in der Regel festhalten: Umrechnung der eigenen Eingabe bleibt sichtbar.
- **Vorläufige Priorität:** P3
- **Vermerk:** Passt zu BL-029 (kleinere Beträge bleiben lesbar), diese Stelle steht dort nicht in der Beschreibung.

#### Messergebnisse

Vier Läufe über GitHub Actions auf dem Wegwerf-Branch `tmp/screenshots` (nie zusammenführen), App-Code unverändert (für diese Läufe auch `InputSheet` wieder im Original), erfundene Beträge. Bilder: `pass-2/` im Projektordner `audit-ux-2027-q1`.

| Messung | Ergebnis |
|---|---|
| Statusleiste nach Scrollen, hell (weiss gegen Bild) | Übersicht 1.08:1, Lohnmonat 1.00 bis 1.08:1, Vermögen 1.00 bis 1.13:1, Buchungen 16.0:1 |
| Statusleiste bei offenem Fenster, hell | dunkle Symbole, gegen #0E1629 gerechnet 1.17:1 |
| Navigationsleiste | hell: dunkle Symbole, dunkel: helle Symbole; folgt der Darstellung der App, auch wenn das System anders steht (vier Kombinationen) |
| Schalter aus, Rand | hell 1.37:1 (Karte), 1.20:1 (Spur); dunkel 1.52:1, 1.24:1 |
| Platzhalter «0.00» im Kopf (grosse Schrift, Soll 3:1) | hell 3.80:1, dunkel 3.53:1 |
| Tastatur 300 dp, «Speichern» beim Erfassen | bleibt sichtbar (Text bei y = 460 bis 480 dp von 832) |
| Hauptknopf in Fenstern, 384 x 500 dp | 5 Zustände unsichtbar, 2 angeschnitten (ohne Kalender, die keine Tastatur brauchen) |
| Cursor beim Öffnen | Neue Buchung ja; Neue Fixkost, Suche und 40 Fensterzustände nein |
| Scrollstelle nach Unterseite und zurück | Buchungen, Suche, Lohnmonat, Vermögen, Auswertung und Bereichswechsel unverändert; Übersicht siehe UC-130 |
| Zurück bei Fenster und Maske | schliesst das Fenster, nicht die Seite; mit Änderung kommt die Rückfrage (Eingabefenster, Fixkost, Buchung) |
| Beträge verborgen | alle erreichten Seiten nach Beträgen durchsucht: sichtbar nur Kurs und eigene Eingaben |
| Vorlesefunktion | 34 Seiten und Zustände: 0 Überschriften, 2 bedienbare Elemente ohne Namen |

#### Geprüft: kein Fund

- **Erfassen mit Tastatur:** «Speichern» und «Und nächste» stehen fest über der Tastatur, Betrag hat den Cursor und die Zifferntastatur, «Fertig» führt zu «Zahlung an», dann zu «Wofür».
- **Tastaturtypen:** Beträge mit Dezimaltastatur, Tage und Prozente mit Ziffern, Passwörter ohne Vorschläge, Namen mit grossem Anfang.
- **Ladezeichen und Kurs offline:** Seite Bitcoin zeigt «Kurs wird geladen …», «Kein Kurs (keine Verbindung)» und «(offline)». Fremdwährung zeigt Laden, fehlende Verbindung und «Nochmals laden» (BL-046 ist im Code umgesetzt). Der Bitpanda-Schlüssel zeigt «Wird geprüft …».
- **Leere Zustände:** Buchungen, Suche, Budgets, Sparziele, Anlass und Zeitraum haben einen Text. Leere zweite Zeilen bleiben bekannt als BL-045.
- **Zurück:** Suche, Filter, Fenster und Masken fangen die Geste ab. Der Sperrbildschirm verlässt die App, statt dahinter etwas zu schliessen.
- **Beträge verbergen:** Seiten, Köpfe, Diagrammachsen, Vorlesetexte der Diagramme und Meldungen zeigen «••••». Meldung zum Budget nennt dann nur Prozente. Mitteilungen enthalten keine Beträge, auf dem Sperrbildschirm steht nur «Erinnerung».
- **Bewegung:** Übergänge 220 bis 300 ms, kein Blinken, keine Dauerbewegung ausser dem Kurs-Pfeil beim Laden.

#### Explizit entkräftet

- **Wischen als einziger Weg (WCAG 2.5.7):** Löschen und Kopieren gibt es auch in der Buchung und als Aktion der Vorlesefunktion, der Monatswechsel hat Pfeile.
- **Zurück mit Änderungen verwirft still:** In einem ersten Lauf erschien die Rückfrage nicht. Nachmessung mit Wartezeit: Sie kommt in allen drei Fällen, der erste Lauf hatte zu früh gemessen.
- **Navigationsleiste oder Fenster richtet sich nach dem System statt nach der App:** nein, gemessen in vier Kombinationen.
- **Filter-Chips mit Beträgen bei «Beträge verbergen»:** eigene Eingabe, laut Regel sichtbar. Ebenso vorausgefüllte Felder.
- **«+» kommt nach dem Scrollen nicht wieder:** Es verschwindet beim Hinunterscrollen und kommt beim Hinaufscrollen, so gewollt.
- **Sperre (WCAG 3.3.8):** Fingerabdruck oder Gerätesperre, nichts zu merken. Passwortfelder erlauben Einfügen.
- **Erneute Eingabe (WCAG 3.3.7):** Nur das Passwort wird zweimal verlangt, das ist als Ausnahme erlaubt.
- **Zurück-Geste in der Ersteinrichtung verlässt die App:** gemessen und richtig, aber als FM-27Q1-161 abgewählt. Kein Fund.
- **Graue Monatspfeile ohne Erklärung:** Anfang und Ende der Daten, selbsterklärend.

#### Blinde Flecken

- `audit-config.json` fehlt.
- Kein echtes Gerät: Die Tastatur ist als 300 dp hoher Bereich nachgestellt. Samsung-Tastatur, ihre Tasten «Weiter» und «Suchen», TalkBack und das Aussehen der prädiktiven Zurück-Geste sind nicht geprüft.
- WCAG 2.4.11 (Fokus nicht verdeckt) mit externer Tastatur ist nicht gemessen.
- Das Bild eines offenen Fensters samt Abdunklung lässt sich im Test nicht aufnehmen: Bei UC-141 sind Symbolfarbe gemessen und Kontrast gerechnet.
- «Alle anzeigen» in der Auswertung und «Abgeschlossene Ziele» (UC-130) nur aus dem Code, die Testdaten hatten weniger als 11 Einträge und kein abgeschlossenes Ziel.
- Bei verborgenen Beträgen nicht erreicht: aufgeklappter Monat der Jahresübersicht, gesetzter Filter, kommende Buchungen, Rückzahlung erfassen, Fenster. Dort nur Code gelesen.
- Animationen aus und Kursabruf ohne Verbindung nur aus dem Code.
- Beim Prüfen der eigenen Notizen für «bekannt: …» sind aus dem Abschnitt «Pass 1» unbeabsichtigt eine einzelne Vorschlagszeile, Abschnittstitel und die letzte Zeile der Dateiliste angezeigt worden. Kein Fund stützt sich darauf.

#### Offene Fragen an Yannic

1. Soll in Fenstern mit nur einem Feld die Tastatur gleich aufgehen (UC-118)? Empfehlung: ja, ausser beim blossen Nachsehen.
2. Die Umrechnung «= CHF …» bei Fremdwährung (UC-142): verbergen oder als Teil der eigenen Eingabe sichtbar lassen? Empfehlung: verbergen, dann gilt eine Regel.

#### Gelesene App-Dateien: 45

- **Vollständig (45):** `MainActivity.kt`, `ui/BudgetApp.kt`, `ui/Privacy.kt`, `ui/Icons.kt`, `ui/components/Form.kt`, `ui/components/AskSheet.kt`, `ui/components/Feedback.kt`, `ui/components/InputSheet.kt`, `ui/components/TabHeader.kt`, `ui/components/SubPage.kt`, `ui/components/BookingRow.kt`, `ui/components/SwipeBookingRow.kt`, `ui/theme/Color.kt`, `ui/theme/Theme.kt`, `ui/theme/ThemeFade.kt`, `ui/theme/Tokens.kt`, `ui/theme/Type.kt`, `ui/screens/AnalysisScreen.kt`, `ui/screens/BackupPassword.kt`, `ui/screens/BalanceDialog.kt`, `ui/screens/BitcoinScreen.kt`, `ui/screens/BitpandaKeyDialog.kt`, `ui/screens/BitpandaScreen.kt`, `ui/screens/BookingFilter.kt`, `ui/screens/BookingsScreen.kt`, `ui/screens/BtcOpeningDialog.kt`, `ui/screens/CategoriesScreen.kt`, `ui/screens/Charts.kt`, `ui/screens/Common.kt`, `ui/screens/CurrencySheets.kt`, `ui/screens/EditBookingScreen.kt`, `ui/screens/FixedDetailScreen.kt`, `ui/screens/Goals.kt`, `ui/screens/LockScreen.kt`, `ui/screens/MonthBookings.kt`, `ui/screens/OccasionScreens.kt`, `ui/screens/OverviewScreen.kt`, `ui/screens/PlanScreen.kt`, `ui/screens/ProjectionScreen.kt`, `ui/screens/RepaymentsScreen.kt`, `ui/screens/SavingsAccountScreen.kt`, `ui/screens/SavingsScreen.kt`, `ui/screens/SettingsScreen.kt`, `ui/screens/SetupScreen.kt`, `ui/screens/YearScreen.kt`.
- **Teilweise (3):** `ui/BudgetViewModel.kt` (Meldungen, `shownAmount`, `PriceState`), `notify/ReminderWorker.kt`, `data/PriceService.kt`.
- **Weitere:** `AndroidManifest.xml`, `res/values*/themes.xml`, `res/values/colors.xml`, `res/xml/shortcuts.xml`.

### Pass 3: Hierarchie, Onboarding, Typografie, Alltag

Geprüft am 31.12.2026 am Code und an Bildern mit erfundenen Beträgen (384 dp, leere App, eingerichtete App, gefüllte App). Die Abschnitte von Pass 1 und 2 wurden nicht gelesen, Überschneidungen löst Pass 4. Pfade ohne Vorspann liegen unter `app/src/main/java/ch/privat/budget/`. 30 Funde: 1 P1, 11 P2, 18 P3.

##### UC-143: Beim ersten Einkauf fehlt «Lebensmittel» in der Auswahl

- [Belegt]
- **Stelle:** `ui/components/Form.kt:199`, `CategoryPicker`
- **Zitat:** ``val head = categories.take(first)``
- **Bild:** PL-Erfassen, PE-Alle
- **Heute:** Ohne Buchungen zeigt die Maske die ersten sechs Kategorien nach Alphabet: Abos & Telefon, Diverses, Ferien & Reisen, Freizeit & Hobby, Geschenke, Kleidung. Lebensmittel, Restaurant & Ausgang, Verkehr und Wohnen liegen hinter «Alle».
- **Warum es stört:** Die allererste Buchung ist fast immer ein Einkauf. Genau dafür braucht es einen Umweg, und die sichtbaren sechs sind die seltenen. Nach der ersten Buchung rückt nur die eine benutzte Kategorie nach vorne, die fünf anderen bleiben zufällig.
- **Vorschlag:** Solange weniger als vier Kategorien benutzt sind, alle Kacheln aufgeklappt zeigen. So bleibt das Alphabet, wie entschieden, und nichts ist versteckt.
- **Vorläufige Priorität:** P2

##### UC-144: Nur mit dem Lohn verspricht die App, dass der ganze Lohn gespart wird

- [Belegt]
- **Stelle:** `ui/BudgetViewModel.kt:460`, `PlanState.ready`
- **Zitat:** ``val ready: Boolean get() = (effectiveSalary ?: 0) > 0``
- **Bild:** PL-Übersicht, PL-Lohnmonat, PL-Projektion
- **Heute:** Nach der Einrichtung mit CHF 5'000 Lohn, ohne Fixkosten und Budgets, steht auf der Übersicht in Gold «CHF 5'000 gespart im Dezember erwartet», im Lohnmonat «Sparquote 100 % deiner Einnahmen», in der Sparprojektion CHF 305'000 in 5 Jahren.
- **Warum es stört:** Das ist der erste Eindruck der App, und die Zahlen sind offensichtlich falsch. Nirgends auf diesen Seiten steht, dass Fixkosten und übrige Ausgaben noch fehlen.
- **Vorschlag:** Solange weder eine Fixkost noch ein Budget noch eine Reserve erfasst ist, statt der erwarteten Zahl die Zeile «Fixkosten fehlen noch» mit Pfeil zu Mein Plan zeigen.
- **Vorläufige Priorität:** P2

##### UC-145: Nach der Einrichtung mitten im Lohnmonat zählt ein Lohn, der schon auf dem Konto ist

- [Belegt]
- **Stelle:** `ui/BudgetApp.kt:362`, `expectedSaved`
- **Zitat:** ``state.thisMonth.saved + it.income - it.fixed - it.variable``
- **Bild:** PE-Übersicht-eingerichtet, PE1-Lohnmonat
- **Heute:** Test: am 31. Dezember eingerichtet, Kontostand 3'000, Lohn 5'000, Lohntag 22. Der Lohnmonat läuft seit dem 22. Dezember, Einnahmen 0.00, unter «Fällig» steht kein Lohn. Trotzdem heisst es «CHF 5'000 gespart im Dezember erwartet», nach der ersten Ausgabe 4'975.
- **Warum es stört:** Der Lohn vom 22. steckt schon im eingetragenen Kontostand und wird nie mehr gebucht. Die goldene Zahl bleibt bis zum nächsten Lohn falsch, ohne dass man etwas tun kann.
- **Vorschlag:** Ist der Lohn des laufenden Lohnmonats bei der Einrichtung schon vorbei, für diesen Monat keine erwartete Zahl zeigen, erst ab dem nächsten Lohn. Betrifft die Rechnung, darum mit Test absichern.
- **Vorläufige Priorität:** P2

##### UC-146: Die leere Übersicht sagt nicht, was als Nächstes kommt

- [Belegt]
- **Stelle:** `ui/screens/OverviewScreen.kt:325`, `OverviewScreen`
- **Zitat:** ``if (recent.isNotEmpty()) {``
- **Stelle:** `ui/screens/SetupScreen.kt:182`, `SetupScreen, Schritt 5`
- **Zitat:** ``Body(tr("Fixkosten trägst du später unter Vermögen in Mein Plan ein."))``
- **Bild:** PL-Übersicht, PE-Übersicht-eingerichtet, PL-Setup-Ende
- **Heute:** Ist alles eingerichtet, zeigt die Startseite zwei Kontokacheln und darunter eine leere Fläche von rund der halben Bildhöhe. «Letzte Bewegungen» fehlt ganz. Auf Fixkosten weist nur ein Satz im letzten Schritt der Einrichtung hin, danach nichts mehr.
- **Warum es stört:** Die anderen drei Bereiche haben einen Leerzustand mit Text oder Knopf, die Startseite nicht. Die Fixkosten sind für «Frei bis zum Lohn» die wichtigste Angabe, und der Weg dorthin (Vermögen, Mein Plan, Hinzufügen) muss man sich merken.
- **Vorschlag:** Leerzustand anstelle von «Letzte Bewegungen»: eine Karte mit «Fixkosten eintragen» (öffnet Mein Plan) und «Noch keine Buchungen». Verschwindet mit der ersten Buchung und der ersten Fixkost.
- **Vorläufige Priorität:** P2

##### UC-147: «Lohntag (freiwillig)», obwohl die Hauptzahl der App daran hängt

- [Belegt]
- **Stelle:** `ui/screens/SetupScreen.kt:147`, `SetupScreen, Schritt 3`
- **Zitat:** ``label = { Text(tr("Lohntag im Monat (freiwillig)")) },``
- **Stelle:** `ui/screens/OverviewScreen.kt:202`, `OverviewScreen`
- **Zitat:** ``if (state.loaded) HeaderWarning(tr("Lohntag in Mein Plan eintragen"), onOpenPlan)``
- **Bild:** S384-Einrichtung-3, PL-Übersicht, PL-MeinPlan
- **Heute:** In der Einrichtung ist der Lohntag freiwillig, ohne Erklärung. Lässt man ihn weg, begrüsst einen die Übersicht mit einer Warnung, und statt «Frei bis zum Lohn» steht das Gesamtvermögen. Die Warnung öffnet Mein Plan, erst ein weiterer Tipp die Eingabe.
- **Warum es stört:** Die App nennt etwas freiwillig und rügt es zwei Schritte später. Wer es auslässt, sieht die wichtigste Zahl nie und weiss nicht, warum.
- **Vorschlag:** Beschriftung «Lohntag im Monat», darunter «Nötig für «Frei bis zum Lohn»». Auslassen bleibt möglich. Die Warnung öffnet direkt das Fenster «Monatslohn».
- **Vorläufige Priorität:** P2

##### UC-148: Mit offener Tastatur sieht man weder Kategorien noch die automatisch gewählte

- [Belegt]
- **Stelle:** `ui/screens/EditBookingScreen.kt:445`, `EditBookingScreen`
- **Zitat:** ``categoryAuto = known != null``
- **Bild:** PE-zweite-Tastatur, PE-zweite-ohne-Tastatur, PL-Erfassen-Migros
- **Heute:** Betrag und «Zahlung an» eingetippt: Die App wählt bei einem bekannten Geschäft die Kategorie selbst, zeigt es aber nur in den Kacheln weiter unten. Gemessen bei 384 x 832 dp mit nachgestellter Tastatur von 300 dp: Die Kategorie beginnt bei 448 dp und liegt hinter den Knöpfen, nicht sichtbar. «Speichern» ist sichtbar.
- **Warum es stört:** Der häufigste Ablauf der App. Bei bekannten Geschäften speichert man eine Kategorie, die man nicht gesehen hat. Bei neuen muss man jedes Mal zuerst die Tastatur schliessen oder scrollen, um überhaupt zu sehen, dass etwas fehlt.
- **Vorschlag:** Die gewählte Kategorie klein unter dem Feld «Zahlung an» nennen, z. B. «Lebensmittel», sobald sie sich selbst gewählt hat. Alternative: nach «Weiter» auf der Tastatur bis zur Kategorie scrollen.
- **Vorläufige Priorität:** P1

##### UC-149: «Rechnung bis zum Lohn» ist nach «Zurück» wieder zu

- [Belegt]
- **Stelle:** `ui/screens/OverviewScreen.kt:117`, `OverviewScreen`
- **Zitat:** ``var showFreeDetails by remember { mutableStateOf(false) }``
- **Bild:** PB-Rechnung-offen, PB-Rechnung-nach-Zurueck
- **Heute:** Rechnung öffnen, eine Unterseite aufmachen, «Zurück»: Die Rechnung ist zugeklappt (gemessen: vorher offen, nachher zu). Die gleiche Rechnung im Lohnmonat bleibt offen (gemessen).
- **Warum es stört:** Die Rechnung lädt dazu ein, mehrere Posten nacheinander anzusehen. Nach jedem muss man sie neu öffnen und die Stelle suchen. Zwei gleich gebaute Rechnungen verhalten sich verschieden.
- **Vorschlag:** Wie im Lohnmonat mit `rememberSaveable` merken.
- **Vorläufige Priorität:** P2

##### UC-150: Die aufgeklappte Liste «Fällig» ist nach dem Bearbeiten eines Postens wieder zu

- [Belegt]
- **Stelle:** `ui/screens/OverviewScreen.kt:118`, `OverviewScreen`
- **Zitat:** ``var showAllDue by remember { mutableStateOf(false) }``
- **Bild:** H384-Übersicht (zugeklappt), Messung im Log
- **Heute:** «Alle 4 anzeigen» aufklappen, eine andere Seite öffnen, zurück: wieder nur drei Posten (gemessen).
- **Warum es stört:** Trifft den Lohntag: Mehrere Posten sind fällig, Lohn und schwankende Beträge öffnen die Maske. Nach jedem Speichern steht die Liste wieder auf drei, und der nächste Posten ist weg.
- **Vorschlag:** Mit `rememberSaveable` merken.
- **Vorläufige Priorität:** P2

##### UC-151: Lange Rangliste der Auswertung klappt nach «Zurück» zu

- [Belegt]
- **Stelle:** `ui/screens/Charts.kt:75`, `ExpenseRanking`
- **Zitat:** ``var showAll by remember { mutableStateOf(false) }``
- **Bild:** Messung im Log, H384-Auswertung-ZahlungAn
- **Heute:** Jahr, «Zahlung an», «Alle … anzeigen», ein Geschäft öffnen, zurück: Die Liste zeigt wieder nur die zehn grössten (gemessen).
- **Warum es stört:** Wer die kleineren Geschäfte der Reihe nach ansieht, muss die Liste nach jedem neu aufklappen.
- **Vorschlag:** Mit `rememberSaveable` merken. Das Zurücksetzen beim Wechsel der Ansicht bleibt über den vorhandenen Schlüssel.
- **Vorläufige Priorität:** P3

##### UC-152: Eingelöste Sparziele klappen nach «Zurück» zu

- [Belegt]
- **Stelle:** `ui/screens/Goals.kt:80`, `GoalsSection`
- **Zitat:** ``var showClosed by remember { mutableStateOf(false) }``
- **Bild:** kein Bild
- **Heute:** Dieselbe Bauart wie bei «Fällig»: Der Zustand liegt in `remember` und geht verloren, sobald man die Seite eines eingelösten Ziels öffnet. Am Code belegt, nicht eigens gemessen.
- **Warum es stört:** Zurück unter Vermögen steht man vor der zugeklappten Zeile statt bei der Liste, aus der man kam.
- **Vorschlag:** Mit `rememberSaveable` merken.
- **Vorläufige Priorität:** P3

##### UC-153: Erreichtes Sparziel wirbt weiter fürs Einzahlen

- [Belegt]
- **Stelle:** `ui/screens/Goals.kt:221`, `GoalScreen`
- **Zitat:** ``Button(onClick = { moving = true }, contentPadding = pad, modifier = Modifier.weight(1f))``
- **Bild:** H384-Sparziel, PB-Sparziel
- **Heute:** Beim Ziel «Velo» steht «Ziel erreicht», 1'800 von 1'800. Der kräftige Knopf bleibt «Einzahlen», «Bezahlen» ist einer von zwei hellen.
- **Warum es stört:** Ist das Geld beisammen, folgt als Nächstes der Kauf. Der Hauptknopf zeigt auf das Einzige, was nicht mehr nötig ist.
- **Vorschlag:** Ist das Ziel erreicht, ist «Bezahlen» der kräftige Knopf und «Einzahlen» hell. Reihenfolge bleibt.
- **Vorläufige Priorität:** P2

##### UC-154: Automatische Sicherung geht mit einem Tipp aus, ohne Rückfrage und ohne Meldung

- [Belegt]
- **Stelle:** `ui/screens/SettingsScreen.kt:299`, `SettingsScreen`
- **Zitat:** ``FormAction(tr("Ausschalten"), AppIcons.Close) { vm.setAutoFolder(null) }``
- **Stelle:** `ui/BudgetViewModel.kt:1572`, `setAutoFolder`
- **Zitat:** ``backupPrefs.edit().remove("autoFolder").remove("autoFolderName").remove("autoError").apply()``
- **Bild:** kein Bild
- **Heute:** «Ausschalten» steht direkt unter «Anderer Ordner», in derselben Farbe. Ein Tipp vergisst den Ordner und gibt die Freigabe zurück. Es erscheint weder «Rückgängig» noch eine Meldung. Der Passwortschutz auf derselben Seite fragt dagegen nach.
- **Warum es stört:** Die Daten liegen nur auf dem Handy, die Sicherung ist das einzige Netz. Vertippt man sich, muss man den Ordner neu suchen, falls man es überhaupt merkt.
- **Vorschlag:** Kurze Rückfrage mit `AskSheet` wie beim Passwortschutz. «Rückgängig» ginge nur, wenn die Freigabe des Ordners erst danach zurückgegeben wird.
- **Vorläufige Priorität:** P2

##### UC-155: Vermögen zeigt dieselben Beträge zweimal direkt untereinander

- [Belegt]
- **Stelle:** `ui/screens/SavingsScreen.kt:388`, `SavingsScreen`
- **Zitat:** ``WealthSplit(state, onOpenAccount, onOpenSavingsAccount, onOpenBitpanda, onOpenBitcoin)``
- **Bild:** S384-Vermögen-oben
- **Heute:** Im Kopf stehen Lohnkonto, Sparkonto und Bitcoin mit Betrag und Prozent, gleich darunter in der Karte «Konten» dieselben Namen und Beträge noch einmal. Beide Listen führen auf dieselben Seiten. Der Verlauf beginnt dadurch erst am unteren Bildrand.
- **Warum es stört:** Der erste Bildschirm enthält sieben Zeilen, davon drei doppelt. Neu ist im Kopf nur der Anteil in Prozent.
- **Vorschlag:** Im Kopf nur Balken und eine Zeile mit Name und Prozent, die Beträge stehen in der Karte. Alternative: Prozent in die Karte nehmen und die Liste im Kopf weglassen. Die Aufteilung selbst (B47) bleibt.
- **Vorläufige Priorität:** P2

##### UC-156: Zwei kräftige Hauptknöpfe zur Sicherung auf derselben Seite

- [Belegt]
- **Stelle:** `ui/screens/SettingsScreen.kt:287`, `SettingsScreen`
- **Zitat:** ``Button(onClick = { folderLauncher.launch(null) }, modifier = Modifier.fillMaxWidth().height(48.dp))``
- **Bild:** H384-Einstellungen, PL-Einstellungen-unten
- **Heute:** «Daten sichern» und «Ordner wählen» sind beide dunkel gefüllt und auf einem Bildschirm sichtbar. In der Einrichtung ist derselbe Knopf «Ordner wählen» hell.
- **Warum es stört:** Zwei gleich starke Knöpfe nehmen einander das Gewicht, und dieselbe Aktion sieht an zwei Orten verschieden aus.
- **Vorschlag:** «Ordner wählen» auch in den Einstellungen als `SecondaryButton`.
- **Vorläufige Priorität:** P3

##### UC-157: «Und nächste» ist gleich breit wie «Speichern» und sagt nicht, dass gespeichert wird

- [Belegt]
- **Stelle:** `ui/screens/EditBookingScreen.kt:586`, `EditBookingScreen`
- **Zitat:** ``Text(tr("Und nächste"), maxLines = 1, softWrap = false)``
- **Bild:** S384-Erfassen-oben
- **Heute:** Beide Knöpfe teilen sich die Fusszeile je zur Hälfte. In Eingabefenstern ist der Hauptknopf dagegen breiter (1 zu 1.4).
- **Warum es stört:** Die seltene Aktion bekommt gleich viel Platz wie die tägliche und liegt links, wo in allen Fenstern «Abbrechen» steht.
- **Vorschlag:** Verhältnis 1 zu 1.4 wie in `InputSheet`, Text gemäss Backlog.
- **Vorläufige Priorität:** P3
- **bekannt: BL-082**

##### UC-158: Auswahlfenster ohne Eingabe haben «Schliessen» als kräftigen Hauptknopf

- [Belegt]
- **Stelle:** `ui/screens/SettingsScreen.kt:402`, `StartValuesSheet`
- **Zitat:** ``confirmButton = { ch.privat.budget.ui.components.FormConfirm(onClick = onDismiss) { Text(tr("Schliessen")) } },``
- **Bild:** FH384-F31-Stand_vor_SpendSense
- **Heute:** Im Fenster «Stand vor SpendSense» ist «Schliessen» das Auffälligste, die zwei Zeilen darüber sind das, worum es geht. In der Währungsauswahl ist derselbe Knopf hell.
- **Warum es stört:** Der Blick geht auf den Knopf, der nichts tut.
- **Vorschlag:** `FormDismiss` wie in der Währungsauswahl.
- **Vorläufige Priorität:** P3
- **bekannt: BL-089**

##### UC-159: Zwischen «CHF» und dem Betrag kann die Zeile brechen

- [Belegt]
- **Stelle:** `util/Money.kt:18`, `Money.format, Money.formatWhole`
- **Zitat:** ``return if (withCurrency) "CHF $signed" else signed``
- **Stelle:** `ui/screens/PlanScreen.kt:103`, `PlanScreen`
- **Zitat:** ``tr("13. Monatslohn im {0}: {1}", monthName(plan.month13), ch.privat.budget.ui.moneyWhole(it))``
- **Bild:** H384-MeinPlan
- **Heute:** In Mein Plan steht bei normaler Schrift «13. Monatslohn im Dezember: CHF» und auf der nächsten Zeile allein «5'800».
- **Warum es stört:** Der Betrag verliert seine Währung und wirkt wie eine eigene Angabe. Es kann überall passieren, wo ein Betrag in einem Satz steht.
- **Vorschlag:** Geschütztes Leerzeichen an der einen Stelle in `Money`, statt an einzelnen Orten. Tests, die Beträge als Text vergleichen, müssen mitziehen.
- **Vorläufige Priorität:** P2
- **bekannt: BL-076 (dort nur einzelne Stellen, die Ursache liegt zentral)**

##### UC-160: Titel «Krankenkasse & Gesundheit» passt mit Budget nicht in die Titelzeile

- [Wahrscheinlich]
- **Stelle:** `ui/components/SubPage.kt:63`, `SubTopBar`
- **Zitat:** ``maxLines = 1, overflow = TextOverflow.Ellipsis) },``
- **Stelle:** `ui/screens/MonthBookings.kt:235`, `CategoryScreen`
- **Zitat:** ``SubAction(if (budget != null) tr("Budget ändern") else tr("Budget")) { editing = true }``
- **Bild:** H384-Kategorie-Jahr (kürzerer Name, schon aus der Mitte geschoben)
- **Heute:** Mit der Schriftdatei der App nachgerechnet: Titel 218 dp, «Budget ändern» 124 dp, Pfeil 48 dp, zusammen 390 dp bei 384 dp Breite, noch ohne Ränder. Der Titel endet dann mit «…». Nicht im Bild geprüft.
- **Warum es stört:** Der Name der Seite ist die einzige Angabe, wo man ist, und es ist eine der Standardkategorien.
- **Vorschlag:** Aktion kurz «Budget» nennen, auch wenn eines gesetzt ist, oder einen Stift als Symbol.
- **Vorläufige Priorität:** P3

##### UC-161: Kategorie in der Buchungszeile endet bei geteilten Zahlungen mit «…»

- [Belegt]
- **Stelle:** `ui/components/BookingRow.kt:95`, `BookingRow`
- **Zitat:** ``Text(sub, style = small, color = muted, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))``
- **Bild:** H384-Anlass
- **Heute:** «Mo., 21. Dez. · Ferien & Reis…» neben «von 480.00», bei normaler Schrift und 384 dp.
- **Warum es stört:** Der Umbau vom 28. Dezember sollte abgeschnittene Kategorien beseitigen. Bei geteilten Zahlungen und Fremdwährungen bleibt es so, weil die zweite Zeile den Platz teilt.
- **Vorschlag:** In diesen Fällen den Wochentag weglassen («21. Dez. · Ferien & Reisen»).
- **Vorläufige Priorität:** P3

##### UC-162: Fixkosten im Lohnmonat: Datum und «Wofür» mit «·» in einer abgeschnittenen Zeile

- [Belegt]
- **Stelle:** `ui/screens/SavingsScreen.kt:732`, `FixedMonthCard`
- **Zitat:** ``if (w.isEmpty()) "" else " · $w" },``
- **Bild:** kein Bild
- **Heute:** Status und «Wofür» sind mit «·» verbunden, auf eine Zeile begrenzt und enden mit «…», wenn es nicht reicht.
- **Warum es stört:** Gegen die eigene Regel, und das «Wofür» unterscheidet oft zwei Zahlungen ans gleiche Geschäft.
- **Vorschlag:** «Wofür» auf eine eigene Zeile, wie in Mein Plan.
- **Vorläufige Priorität:** P3
- **bekannt: BL-084**

##### UC-163: Fixkosten auf der Kategorie-Seite: Rhythmus und «Wofür» mit «·» verbunden

- [Belegt]
- **Stelle:** `ui/screens/MonthBookings.kt:358`, `CategoryScreen`
- **Zitat:** ``ch.privat.budget.util.BookingName.detail(f.name)).filter { it.isNotEmpty() }.joinToString(" · ")``
- **Bild:** kein Bild
- **Heute:** «monatlich · Wofür» steht in einer Zeile.
- **Warum es stört:** Gegen die eigene Regel, die nur Buchungszeilen ausnimmt.
- **Vorschlag:** Zeilenwechsel statt «·», wie in Mein Plan.
- **Vorläufige Priorität:** P3
- **bekannt: BL-084**

##### UC-164: «Fällig» verbindet Datum und «Wofür» mit «·»

- [Belegt]
- **Stelle:** `ui/screens/OverviewScreen.kt:572`, `DueRow`
- **Zitat:** ``ch.privat.budget.util.BookingName.detail(d.title)).filter { it.isNotEmpty() }.joinToString(" · ")``
- **Bild:** kein Bild
- **Heute:** «22. Dez. · Wofür» in der zweiten Zeile.
- **Warum es stört:** Grenzfall: sieht aus wie eine Buchungszeile, ist aber keine. Die Regel nennt nur Buchungen als Ausnahme.
- **Vorschlag:** Als Ausnahme festhalten oder eigene Zeile.
- **Vorläufige Priorität:** P3
- **bekannt: BL-084**

##### UC-165: Filterknopf «Filter · 2»

- [Belegt]
- **Stelle:** `ui/screens/BookingFilter.kt:179`, `ActiveFilterChips`
- **Zitat:** ``tr("Filter · {0}", filter.activeCount)``
- **Bild:** kein Bild
- **Heute:** Die Anzahl der Filter hängt mit «·» am Wort.
- **Warum es stört:** Gegen die eigene Regel, und «· 2» liest sich nicht als Anzahl.
- **Vorschlag:** «Filter (2)».
- **Vorläufige Priorität:** P3
- **bekannt: BL-084**

##### UC-166: «So wird gerechnet» öffnet eine Textwand

- [Belegt]
- **Stelle:** `ui/screens/YearScreen.kt:256`, `YearScreen`
- **Zitat:** ``tr("Jeder Monat läuft von Lohn zu Lohn. Vergangene Monate: deine Buchungen.``
- **Stelle:** `ui/screens/ProjectionScreen.kt:229`, `ProjectionScreen`
- **Zitat:** ``tr("Lohn minus Fixkosten minus übrige Ausgaben, Monat für Monat.``
- **Stelle:** `ui/screens/CategoriesScreen.kt:211`, `CategoriesScreen`
- **Zitat:** ``tr("Lohn aus Mein Plan; 13. Monatslohn und Bonus``
- **Bild:** PL-Jahr (zugeklappt)
- **Heute:** Jahresübersicht 962 Zeichen, Sparprojektion 551, Kategorien und Budgets 506, je ein einziger Absatz in 13er-Schrift. Bei etwa 50 Zeichen pro Zeile ergibt die Jahresübersicht rund 20 Zeilen ohne Gliederung.
- **Warum es stört:** Wer eine Zahl nicht versteht, sucht eine bestimmte Antwort und muss dafür alles lesen.
- **Vorschlag:** Absätze mit fettem Anfang, z. B. «Vergangene Monate», «Laufender Monat», «Kommende Monate», «Sparkonto». Der Text bleibt gleich.
- **Vorläufige Priorität:** P3

##### UC-167: Leerer Verlauf spricht von einem Bitcoin-Kurs

- [Belegt]
- **Stelle:** `ui/screens/Charts.kt:197`, `NetWorthLine`
- **Zitat:** ``if (points.isEmpty()) tr("Kurve ab dem ersten Bitcoin-Kurs")``
- **Bild:** PL-Vermögen
- **Heute:** Ohne geladenen Kurs steht unter «Verlauf» nur dieser Satz, auch wenn man gar keine Bitcoin hat.
- **Warum es stört:** Es klingt, als brauche man Bitcoin, um den Verlauf des Vermögens zu sehen.
- **Vorschlag:** «Kurve ab nächstem Monat», wie es die Karte mit einem Monat schon macht.
- **Vorläufige Priorität:** P3

##### UC-168: Leere Fixkosten: Die Karte zeigt Beispiele, lässt sich aber nicht antippen

- [Belegt]
- **Stelle:** `ui/screens/PlanScreen.kt:137`, `PlanScreen`
- **Zitat:** ``tr("Miete, Krankenkasse, Versicherungen, Abos, Steuern"),``
- **Bild:** PL-MeinPlan
- **Heute:** Die Karte enthält nur die Aufzählung in kleiner grauer Schrift. Erfassen geht allein über «Hinzufügen» rechts über der Karte. Das leere Sparziel daneben ist dagegen als ganze Karte antippbar.
- **Warum es stört:** Hier soll man am Anfang fünf bis zehn Einträge machen. Man tippt auf die Karte, und nichts geschieht, gegen die Regel «Was antippbar wirkt, ist antippbar».
- **Vorschlag:** Leere Karte antippbar machen, wie beim Sparziel: Titel «Noch keine Fixkosten», darunter die Beispiele.
- **Vorläufige Priorität:** P3

##### UC-169: Mein Plan ohne Lohn: antippbare Überschrift ohne Zeichen dafür

- [Belegt]
- **Stelle:** `ui/screens/PlanScreen.kt:77`, `PlanScreen`
- **Zitat:** ``if (!plan.ready) Column(Modifier.fillMaxWidth().clip(CardShape).clickable { editSalary = true }``
- **Bild:** kein Bild
- **Heute:** «Trage zuerst deinen Monatslohn ein» steht als Titel im Kopf und öffnet die Eingabe, sieht aber aus wie Text. Die Sparprojektion zeigt im gleichen Zustand einen weissen Knopf «Monatslohn eintragen».
- **Warum es stört:** Dieselbe Aufforderung, einmal als Knopf, einmal versteckt.
- **Vorschlag:** Derselbe weisse Knopf wie in der Sparprojektion.
- **Vorläufige Priorität:** P3

##### UC-170: «-0» und «+0.00» in leeren Zeilen

- [Belegt]
- **Stelle:** `ui/screens/PlanScreen.kt:196`, `PlanScreen, Übrige Ausgaben`
- **Zitat:** ``"-" + ch.privat.budget.ui.moneyWhole(plan.variable, withCurrency = false),``
- **Bild:** PL-MeinPlan, PL-Buchungen, PL-Jahr
- **Heute:** Ohne Angaben steht bei den übrigen Ausgaben «-0». Unter Buchungen steht grün «+0.00 Einnahmen», in der Jahresübersicht «-0.00».
- **Warum es stört:** Ein Vorzeichen vor null wirkt wie ein Fehler. In Mein Plan steht bei Bonus und Bitcoin-Sparplan im gleichen Fall «–».
- **Vorschlag:** In Mein Plan «–», sonst 0.00 ohne Vorzeichen und ohne Grün.
- **Vorläufige Priorität:** P3

##### UC-171: Beim ersten Start gibt es keine Wahl der Sprache

- [Belegt]
- **Stelle:** `util/Lang.kt:30`, `Lang.load`
- **Zitat:** ``getString("language", DE))``
- **Bild:** S384-Einrichtung-1
- **Heute:** Die App startet immer deutsch, auch auf einem Handy in Englisch oder Spanisch. Umstellen kann man erst nach der Einrichtung unter Einstellungen, Darstellung.
- **Warum es stört:** Wer kein Deutsch liest, muss fünf deutsche Schritte schaffen, um zur Sprachwahl zu kommen. Für Yannic selbst ohne Folgen.
- **Vorschlag:** Ohne gespeicherte Wahl die Sprache des Handys nehmen, falls Englisch oder Spanisch, sonst Deutsch.
- **Vorläufige Priorität:** P3

##### UC-172: Vergessene Buchung im Vormonat: Der Kalender beginnt trotzdem bei heute

- [Belegt]
- **Stelle:** `ui/screens/EditBookingScreen.kt:96`, `EditBookingScreen`
- **Zitat:** ``var dateEpoch by rememberSaveable { mutableStateOf(LocalDate.now().toEpochDay()) }``
- **Bild:** PB-Erfassen-im-Vormonat
- **Heute:** Unter Buchungen den November ansehen, «+» antippen: Datum steht auf heute, und der Kalender hinter «Anderes» öffnet den laufenden Monat.
- **Warum es stört:** Man blättert denselben Weg zweimal zurück. Vergisst man es, landet die Buchung im falschen Monat und erscheint nicht in der Liste, die man vor sich hatte.
- **Vorschlag:** «Heute» bleibt vorgewählt, aber der Kalender öffnet im angesehenen Monat.
- **Vorläufige Priorität:** P3

#### Pass 3: Geprüft, kein Fund

- **Hauptzahl zuoberst:** Alle vier Bereiche und alle Unterseiten mit Betrag zeigen genau eine grosse Zahl im ersten Bild (S384-…-oben).
- **Daumenreichweite:** «+», «Speichern», Fenster-Knöpfe und Navigation liegen im unteren Drittel. Oben liegen nur seltene Aktionen (Einstellungen, Suche, «Bearbeiten», «Abgleichen»).
- **Löschen:** Buchung, Übertrag, Bitcoin, Sparziel, Fixkost, Anlass, Favorit, Startbestand und Kategorie ausblenden haben im ViewModel eine Meldung mit «Rückgängig». Ausnahme siehe Fund zur automatischen Sicherung.
- **Wiederherstellen:** fragt vorher und nennt die Folge.
- **Leerzustände:** Buchungen («Noch keine Buchungen»), Budgets (mit Knopf), Sparziel (ganze Karte antippbar), Anlass («Neuer Anlass»), Bitcoin («Noch keine Käufe»), Jahresübersicht. Suche und Auswertung sind ohne Buchungen ausgeblendet.
- **Voreinstellungen:** Datum heute, CHF, Art «Ausgabe», Betrag mit Ziffernblock, Kategorie bei bekanntem Geschäft.
- **Meldung nach dem Speichern:** «Gespeichert» erscheint auf der Seite, von der man kam (PE-nach-erster-Ausgabe).
- **Verbotene Zeichen:** kein «›» in angezeigten Texten, keine «Tippe …»-Anleitung in `tr("…")`. «·» ausserhalb der Buchungszeile nur an den vier Stellen der Funde.
- **Schnellzugriffe am App-Symbol:** Erfassen, Bitcoin, Suche; während der Einrichtung ohne Wirkung.

#### Pass 3: Explizit entkräftet

- **Einrichtung nicht fortsetzbar, Zurück-Geste, Wert nicht leerbar:** von Yannic abgewählt (FM-27Q1-160, 161, 162).
- **«Überspringen» verwirft Eingetipptes:** Das ist die Bedeutung des Knopfs, «Weiter» steht grösser darüber.
- **Bitcoin-Schritt für alle:** persönliche App, der Schritt lässt sich mit einem Tipp auslassen.
- **«+» unter Vermögen erfasst Bitcoin, «+» verschwindet beim Scrollen, «Fällig» zeigt drei Posten:** entschieden.
- **Konten auf der Übersicht erst unter «Fällig» und Rückblick:** Reihenfolge nach Dringlichkeit, beide verschwinden nach dem Erledigen.
- **«Buchung löschen» direkt unter «Heute nochmals»:** rot, mit Symbol, beides mit «Rückgängig».
- **Lohnkonto ohne eigene Seite und ohne «Abgleichen»:** eigene Seite abgelehnt, «Kontostand abgleichen» liegt auf Wunsch unter Planung.
- **Hauptzahl der Sparprojektion doppelt (Kopf und Diagramm):** Die zweite wechselt beim Antippen eines Monats.
- **Rechnen im Betragsfeld geht nicht** (H384-Erfassen-ausgefuellt zeigt «Ungültiger Betrag»): auf Wunsch entfernt, nur der Kommentar in `Form.kt` ist veraltet.
- **Datum erst unter den Kategorien, unten angeschnitten:** Reihenfolge entschieden, der Anschnitt zeigt, dass es weitergeht.

#### Pass 3: Messergebnisse

Tipps ab geöffneter App auf der Übersicht, ohne die Zeichen auf der Tastatur, aus dem Code gezählt:

| Ablauf | Tipps | Weg |
|---|---|---|
| Favorit | 3 | «+», Favorit, Speichern |
| Einkauf, bekanntes Geschäft | 3 | «+», «Fertig» auf der Tastatur, Speichern |
| Einkauf, neues Geschäft | 5 | dazu Tastatur schliessen, Kategorie |
| Derselbe Einkauf in der leeren App | 6 | dazu «Alle» |
| Fixkost mit festem Betrag buchen | 1 | «Buchen» |
| Lohn buchen | 2 | «Buchen», Speichern |
| Bitcoin-Kauf | 3 | Vermögen, «+», Speichern (Menge eintippen) |
| Betrag einer der letzten fünf Buchungen ändern | 3 | Buchung, Betrag, Speichern |
| Vormonat ansehen | 2 | Buchungen, Pfeil |
| Budgetstand | 1 | Lohnmonat |
| Aufs Sparkonto einzahlen | 3 | Sparkonto, Einzahlen, Speichern |
| Kontostand abgleichen | 3 | Zahnrad, Zeile, Übernehmen |
| Einrichtung ohne Angaben | 5 | «Neu beginnen», 3 x «Weiter», «Fertig» |

Erfassen bei 384 x 832 dp, nachgestellte Tastatur 300 dp: «Zahlung an» bei 308 dp, «Wofür» bei 376 dp, «Speichern» sichtbar bei 460 dp, Kategorie erst ab 448 dp (nicht sichtbar), Datum bei 774 dp.

Zustand nach «Zurück» (gemessen im Test): Rechnung der Übersicht zu, «Fällig» zu, Rangliste zu, Rechnung im Lohnmonat offen.

Eigene Bilder (46: 28 leere App, 11 erste Schritte, 7 Rückwege und Alltag) liegen in `/mnt/project-files/audit-ux-2027-q1/pass-3/`, Kürzel `PL`, `PE`, `PB`.

#### Pass 3: Offene Fragen an Yannic

1. Soll die App auch für andere Personen taugen? Davon hängt ab, wie viel die Funde zum ersten Start (Sprache, leere Übersicht, Lohn ohne Fixkosten) wert sind. Yannic selbst sieht sie nur nach einer Neuinstallation ohne Sicherung.
2. Soll die erwartete Zahl ausgeblendet werden, solange Angaben fehlen (UC-144, UC-145)? Das ist auch ein Entscheid zur Rechnung.
3. Vermögen: Beträge im Kopf weglassen oder die Prozente in die Karte «Konten» nehmen?

#### Pass 3: Blinde Flecken

- UC-160 ist nur aus der Schriftbreite gerechnet; UC-152, 154, 162 bis 165 und 169 sind nur am Code belegt, ohne eigenes Bild.
- Englisch und Spanisch nicht geprüft.
- Keine echte Tastatur: 300 dp sind nachgestellt, auf dem Galaxy S25 Ultra kann die Höhe abweichen.
- Januar mit Jahresrückblick und Monatsrückblick zusammen, weil das Datum im Test nicht verstellt wurde.
- System-Fenster (Ordnerauswahl, Fingerabdruck, Mitteilungen) nicht bedient.
- Die leere Seite «Anlass», «Fixkost gelöscht» und «Keine offenen Rückzahlungen» nur im Code gelesen (BL-045).
- Zeit bis zur ersten Buchung nicht mit einer Person gemessen.

#### Pass 3: Gelesene App-Dateien (47)

Unter `app/src/main/java/ch/privat/budget/`: `MainActivity.kt`; `ui/`: `BudgetApp.kt`, `DueList.kt` (grösster Teil), `Privacy.kt`; `ui/screens/`: `AnalysisScreen.kt`, `BackupPassword.kt`, `BalanceDialog.kt`, `BitcoinScreen.kt`, `BitpandaKeyDialog.kt`, `BitpandaScreen.kt`, `BookingFilter.kt`, `BookingsScreen.kt`, `BtcOpeningDialog.kt`, `CategoriesScreen.kt`, `Charts.kt` (grösster Teil), `Common.kt`, `CurrencySheets.kt`, `EditBookingScreen.kt`, `FixedDetailScreen.kt`, `Goals.kt`, `LockScreen.kt`, `MonthBookings.kt`, `OccasionScreens.kt`, `OverviewScreen.kt`, `PlanScreen.kt`, `ProjectionScreen.kt`, `RepaymentsScreen.kt`, `SavingsAccountScreen.kt`, `SavingsScreen.kt`, `SettingsScreen.kt`, `SetupScreen.kt`, `YearScreen.kt`; `ui/components/`: `AskSheet.kt`, `BookingRow.kt`, `Feedback.kt`, `Form.kt`, `InputSheet.kt`, `SubPage.kt`, `SwipeBookingRow.kt`, `TabHeader.kt`; `ui/theme/`: `Tokens.kt`, `Type.kt`; `notify/`: `ReminderWorker.kt` (Anfang), `Reminders.kt`; `util/`: `AmountSteps.kt`, `Money.kt`; dazu `app/src/main/res/xml/shortcuts.xml` (46 Kotlin-Dateien, 1 XML). Nur per Suche getroffen: `BudgetViewModel.kt`, `AppDatabase.kt`, `Lang.kt`, `Texts.kt`, `PriceService.kt`, `Icons.kt`.

## ID-Prüfung (Pass 4)

Per Skript am 31.12.2026: alle Überschriften im Anhang gegen alle Zeilen in Pflicht-Output 3 und «Explizit entkräftet», dazu der Anhang gegen die Sicherungskopie vor Pass 4.

```
IDs in den Rohfunden:       172 verschieden: 172 (UC-001 bis UC-172)
Zeilen im Backlog:          164 {'P1': 15, 'P2': 52, 'P3': 97}
Explizit entkräftet:        8 UC-046, UC-047, UC-123, UC-124, UC-125, UC-126, UC-128, UC-129
Summe:                      172
Fehlend:                    keine
Doppelt:                    keine
Zu viel:                    keine
Zeilen ohne 7 Spalten:      keine
Nachweis abweichend:        keine
Output 1, nicht erwähnt:    keine | zu viel: keine | doppelt: keine
Anhang gegen Kopie:         gleich, 0 abweichende Zeilen
ß im neuen Text:            0
```

Eindeutige Dateien aus den drei Dateilisten:

```
Pass 1 49 davon xml 2
Pass 2 53 davon xml 5
Pass 3 47 davon xml 1
eindeutig 58 | in allen drei 41
```
