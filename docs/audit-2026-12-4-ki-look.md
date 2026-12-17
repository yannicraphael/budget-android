# Viertes Audit SpendSense: Wirkt die App «KI-mässig»? (Dezember 2026)

Auftrag: Yannic, 17.12.2026: «Sieht die App nach dir nicht KI-mässig aus?»
Rahmen: Der moderne Schweizer Banking-Stil bleibt (Nachtblau und Gold, Schrift Inter, nachtblauer Kopf, graues Blatt).
Code-Stand: `main` nach Pull Request 76 (drittes Audit umgesetzt, Web-Vorschau nachgeführt).
Grundlage: Code unter `app/src/main/java`, alle sichtbaren Texte, Bildschirmfotos der Web-Vorschau bei 412 px Breite.
**Nicht im Input sichtbar:** Bildschirmfotos vom Handy. Dieses Dokument ändert keinen Code.

| Zeichen | Bedeutung |
|---|---|
| **[B]** | Beobachtung, im Code oder in der Vorschau nachgeprüft |
| **[U]** | Einschätzung |
| **[V]** | Vorschlag |

Aufwand: XS = unter 1 Stunde, S = halber Tag, M = 1–2 Tage.

---

## 0. Kurze Antwort

**Auf den ersten Blick nicht mehr.** Die typischen Erkennungszeichen von KI-Apps hat SpendSense nicht: keine Farbverläufe (im Code kein einziger), keine Emoji, keine Glitzer-Symbole, keine Begeisterungs-Texte («Super!», «Weiter so!»), keine lila-blauen Standardfarben. Nachtblau mit Gold, echte Schweizer Beträge und der nachtblaue Kopf wirken eigenständig.

**Auf den zweiten Blick ja, an fünf Stellen.** Wer viele generierte Apps gesehen hat, erkennt sie an Kleinigkeiten:

1. **Die Texte erklären zu viel**, in einem freundlich-belehrenden Ton («Das Geld bleibt auf deinem Konto. Es wird für das Ziel reserviert …», «Tippe hier, um …», «Niemand kann Lohn oder Bitcoin-Kurs vorhersagen»). Das ist heute das deutlichste KI-Merkmal.
2. **Alles ist dieselbe weisse Karte** mit grauer Überschrift darüber, Bereich für Bereich. Echte Banking-Apps mischen: Listen direkt aufs Blatt, nur Wichtiges in Karten.
3. **Gold ist überall** (Punkt, Zeile, Knöpfe, Balken, Links, «+»). Dadurch ist es kein Akzent mehr, sondern Dekoration.
4. **Zu genaue Zahlen**, wo niemand Rappen braucht (Sparprojektion in 5 Jahren auf den Rappen, «CHF 2'603.33 / Mt.»). Das wirkt wie aus einer Tabelle gerechnet statt für Menschen gemacht.
5. **Die Symbole stammen aus Lucide**, dem Symbol-Satz, den fast alle KI-Baukästen für Apps verwenden. Einzeln sehen sie gut aus, aber sie sind wiedererkennbar.

Alles fünf lässt sich beheben, ohne den Stil zu ändern. Am meisten bringt Punkt 1 (Texte), am wenigsten kostet Punkt 4 (Zahlen).

---

## 1. Was schon gut ist (bleibt so)

- [B] Keine Verläufe, keine Schatten-Orgie, kein Glas-Effekt (`grep Brush|Gradient` leer).
- [B] Keine Emoji in Texten oder Knöpfen, eigene Linien-Symbole (`ui/Icons.kt`).
- [B] Beträge im Schweizer Format mit bündigen Ziffern, Farbe ist nie das einzige Signal.
- [B] Ruhige Bewegung (höchstens 400 ms, keine Federn, `Motion` in `Tokens.kt`).
- [B] Das goldene «S» als App-Symbol und Startbildschirm ist eigenständig.
- [U] Die Inhalte sind echt persönlich (Lohntag am 22., Freitagskauf, 65/35-Teilung, «Frei bis zum Lohn»). Generierte Apps sind generisch, diese hier nicht. Das ist der stärkste Schutz gegen den KI-Eindruck.

---

## 2. Befunde

| # | Befund | Wirkung | Aufwand |
|---|---|---|---|
| 1 | Erklärende Sätze und «Tippe …»-Hinweise | stark | S |
| 2 | Gleichförmige Karten in allen Bereichen | mittel | M |
| 3 | Gold an zu vielen Stellen | mittel | S |
| 4 | Rappen, wo niemand sie braucht | mittel | XS |
| 5 | Lucide-Symbole | mittel | M |
| 6 | Infos mit «·» aneinandergereiht | klein | S |
| 7 | Frage-Überschrift «Wofür ging das Geld weg?» | klein | XS |
| 8 | Name «SpendSense» und Kopf ohne Marke | klein | XS |
| 9 | Web-Vorschau: Vermögen hat das Haus-Symbol der Übersicht | klein | XS |
| 10 | Abstände: Raster vorhanden, aber nicht benutzt | unsichtbar, langfristig | S |

### 1. Texte erklären zu viel (stark, S)

- [B] Beispiele aus der App:
  - Sparziele: «Das Geld bleibt auf deinem Konto. Es wird für das Ziel reserviert und bei «Frei bis zum Lohn» abgezogen.» (steht dauerhaft unter der Liste, `Goals.kt`)
  - Projektion: «Annahmen, keine Prognose. Niemand kann Lohn oder Bitcoin-Kurs vorhersagen. Die gestrichelte Linie zeigt «wie heute».» (`ProjectionScreen.kt`)
  - Leerzustand Buchungen: «Tippe auf den goldenen Knopf mit dem Plus, um deine erste Einnahme, Ausgabe oder einen Bitcoin-Kauf zu erfassen.»
  - Bitcoin ohne Kauf: «Noch keine Käufe. Tippe hier, um deinen ersten Kauf zu erfassen. Bitcoin von vor SpendSense trägst du unter Zahnrad → Startwerte ein.»
  - Ersteinrichtung: «In wenigen Schritten richtest du die App ein. Jeden Schritt kannst du überspringen und später ändern. Deine Daten bleiben nur auf diesem Handy.» und «… So geht bei einem Fehler nichts verloren.»
  - Fehler: «Bitte einen gültigen Betrag eingeben, z. B. 1250.50»
  - Vermögen-Verlauf: «Gesamtvermögen Dezember 2026: CHF 11'621.95. Ab nächstem Monat siehst du hier die Entwicklung als Kurve.»
- [U] Jeder Satz für sich ist richtig. Zusammen ergeben sie den Ton, an dem man KI-Texte erkennt: vollständige, höfliche Sätze, die beruhigen und erklären, oft mit «So …», «Einfach …», «Niemand kann …». Banking-Apps schreiben knapp und sachlich, erklären einmal (beim ersten Mal) und dann nie wieder.
- [V] Faustregeln für alle Texte:
  - Eine Zeile statt zwei Sätze. Erklärung nur beim ersten Mal oder hinter «So wird gerechnet».
  - Kein «Tippe …», kein «z. B.» in Fehlermeldungen, keine Beruhigung.
  - Zustand statt Anleitung: «Noch keine Käufe» + Knopf «Kauf erfassen».
- [V] Beispiele vorher → nachher:

| Vorher | Nachher |
|---|---|
| Das Geld bleibt auf deinem Konto. Es wird für das Ziel reserviert und bei «Frei bis zum Lohn» abgezogen. | *(weg; einmal beim ersten Ziel als Hinweis)* |
| Annahmen, keine Prognose. Niemand kann Lohn oder Bitcoin-Kurs vorhersagen. … | Annahme, keine Prognose |
| Tippe auf den goldenen Knopf mit dem Plus, um … zu erfassen. | Noch keine Buchungen |
| Noch keine Käufe. Tippe hier, um deinen ersten Kauf zu erfassen. … | Noch keine Käufe · Knopf «Kauf erfassen» |
| Bitte einen gültigen Betrag eingeben, z. B. 1250.50 | Betrag fehlt |
| In wenigen Schritten richtest du die App ein. … | Einrichten · 4 Schritte, alle überspringbar |
| Ab nächstem Monat siehst du hier die Entwicklung als Kurve. | Kurve ab Januar |

### 2. Alles ist dieselbe Karte (mittel, M)

- [B] Jeder Bereich hat denselben Aufbau: graue Überschrift klein, darunter weisse Karte mit Radius 16, dann die nächste Überschrift, die nächste Karte. Übersicht: Hinweis, Fällig, Rückblick, Konten, Bitcoin, Letzte Bewegungen. Vermögen: Verlauf, Sparziele, Planen. `AppCard` in `Common.kt` ist überall dieselbe.
- [U] Generierte Oberflächen stapeln gleich grosse Kästen, weil das immer «aufgeräumt» aussieht. Echte Banking-Apps haben eine klare Rangfolge: ein starkes Modul, dann Listen ohne Rahmen. Bei SpendSense hat der Hinweis «Daten sichern» dasselbe Gewicht wie die Konten.
- [V] Drei Ebenen statt einer:
  - **Listen ohne Karte:** «Letzte Bewegungen» und die Buchungen-Liste direkt aufs Blatt, nur feine Trennlinien (wie ein Kontoauszug).
  - **Normale Karte:** Konten, Budgets, Fixkosten, Sparziele (wie heute).
  - **Hinweise als schmales Band** statt Karte: eine Zeile mit Symbol und Knopf rechts («Noch nie gesichert · Sichern»), zum Wegwischen.

### 3. Gold an zu vielen Stellen (mittel, S)

- [B] Gold steht für: «+»-Knopf, Spar-Zeile im Kopf mit goldenem Punkt, Knöpfe «Jetzt sichern», «Buchen», «Erfassen» (goldene Pillen), Sparziel-Balken, Säulen im Diagramm, Ring-Anteil, «Buchungen ansehen ›», «· 200.00 in Bitcoin» in Buchungen, «heute» in der Jahresübersicht. Rund 50 Stellen im Code.
- [U] Ein Akzent wirkt nur, wenn er selten ist. Überall Gold ist das, was Generatoren tun, wenn sie «Akzentfarbe» hören.
- [V] Gold nur noch für drei Dinge: den «+»-Knopf, das Gesparte (Spar-Zeile, Sparziele) und Bitcoin. Knöpfe wie «Buchen» und «Jetzt sichern» nachtblau umrandet oder als Text, Links weiss. Der goldene Punkt vor der Spar-Zeile fällt weg.

### 4. Rappen, wo niemand sie braucht (mittel, XS)

- [B] «Sparprojektion 171'974.3…» (5 Jahre in die Zukunft, auf den Rappen), «Mein Plan 2'603.33 / Mt.», Budget «1'982.40 / 2'650.00», «Noch CHF 0.00 übrig», Kurs «CHF 85'000.00 · USD 106'250.00».
- [U] Rappen bei einer Schätzung für 2031 sind eine Scheingenauigkeit, die nach Tabellenrechnung aussieht. Echte Apps runden alles, was geplant oder geschätzt ist.
- [V] Rappen nur bei echten Buchungen und Kontoständen. Gerundet auf ganze Franken: Projektion, Mein Plan, Jahresübersicht (Zukunft), Budget-Grenzen, Bitcoin-Kurs. «Noch CHF 0.00 übrig» → «Aufgebraucht».

### 5. Lucide-Symbole (mittel, M)

- [B] Die 32 Kategorie-Symbole basieren auf Lucide (`ui/CategoryIcons.kt`, Lizenz `assets/lucide-license.txt`). Die Navigation zeichnet eigene, sehr einfache Formen (`ui/Icons.kt`).
- [U] Lucide ist der Standard-Symbolsatz der bekannten KI-App-Baukästen. Einkaufskorb, Besteck und Haus in genau dieser Form erkennt man aus hunderten generierter Apps. Auf Android ist das weniger bekannt als im Web, darum nur «mittel».
- [V] Zwei Wege, ich empfehle a:
  - a) **Material Symbols «Rounded»** (Google, frei): Sie sind die Symbole von Android selbst. Die App wirkt dadurch wie für Android gemacht statt wie aus einem Web-Baukasten. Ganzer Satz, auch für Navigation und Kopf.
  - b) Lucide behalten, aber eigenständiger machen: Strich 1.75, eckigere Enden, Feld nachtblau statt hellgrau.

### 6. Infos mit «·» aneinandergereiht (klein, S)

- [B] Noch rund 10 Stellen, z. B. Kopf der Übersicht «bis 22. Dezember · 5 Tage · etwa CHF 1'870 pro Tag», Bitcoin «Beispielkurs · 17.12. · Bitpanda», Buchungen «0.00121500 BTC · Di., 15. Dez.», «Ziel CHF … · erwartet …».
- [U] Du hast schon entschieden: lieber eigene Zeilen. Diese Reste sind genau das Muster, das generierte Apps überall verwenden.
- [V] Kopf: «bis 22. Dezember» als eine Zeile, «CHF 1'870 pro Tag» rechts davon als eigene Zahl. Kurs-Quelle nur noch klein «Bitpanda, 17.12.». Die Buchungszeile behält ein «·» (dort ist es üblich).

### 7. Frage-Überschrift (klein, XS)

- [B] Monat: «Wofür ging das Geld weg?» über dem Ring. Alle anderen Überschriften sind Begriffe.
- [U] Fragen als Überschrift sind ein typisches Generator-Muster («Wie sieht dein Monat aus?»).
- [V] «Ausgaben nach Kategorie».

### 8. Name und Kopf ohne Marke (klein, XS)

- [B] Der Kopf der Übersicht zeigt «SpendSense» als normalen Text. Das goldene «S» erscheint nur im Startbildschirm.
- [U] «SpendSense» klingt wie viele generierte Namen (englisches Kunstwort aus zwei Begriffen, gleicher Anlaut). Ein Umbenennen ist nicht nötig, aber der Name trägt allein wenig Eigenständigkeit. Das «S» tut es.
- [V] Kleines goldenes «S» (20 dp) links vor «SpendSense» im Kopf der Übersicht. Name bleibt. (Falls du doch einen anderen Namen willst: geht jederzeit, deine Daten und Updates sind davon nicht betroffen.)

### 9. Web-Vorschau: falsches Symbol (klein, XS)

- [B] In der Web-Vorschau haben «Übersicht» und «Vermögen» unten beide das Haus-Symbol (`preview/index.html`). In der App hat Vermögen ein Portemonnaie.
- [V] Vorschau korrigieren.

### 10. Abstände (für später, S)

- [B] In `Tokens.kt` gibt es ein Raster (4, 8, 12, 16, 24, 32 dp), es wird aber an keiner Stelle benutzt. Die Bildschirme setzen Abstände von Hand (4, 6, 8, 10, 12, 16, 20, 24 dp gemischt).
- [U] Sieht man kaum einzeln, aber es macht Abstände leicht ungleich zwischen den Bereichen. Kein KI-Merkmal im engeren Sinn, eher das Gegenteil von «überall gleich».
- [V] Beim nächsten Umbau der Karten (Befund 2) gleich aufs Raster umstellen.

---

## 3. Bewusst nicht vorgeschlagen

- **Andere Schrift als Inter:** Inter ist zwar auch die häufigste Schrift generierter Apps, aber du willst sie behalten, und mit bündigen Ziffern passt sie gut zu Beträgen. Eigenständigkeit kommt besser über Texte, Gold-Einsatz und Symbole.
- **Illustrationen oder Maskottchen:** passen nicht zum ruhigen Banking-Stil.
- **Farben ändern:** Nachtblau und Gold sind nicht KI-typisch, nur zu oft eingesetzt (Befund 3).

---

## 4. Vorschlag zur Reihenfolge

1. **Paket «Texte und Zahlen»** (Befunde 1, 4, 6, 7, 9): alle Texte kürzen, Rappen runden, «·» auflösen, Überschrift, Vorschau-Symbol. Kein Umbau, grösste Wirkung. Etwa 1 Tag.
2. **Paket «Gold und Karten»** (Befunde 2, 3, 8, 10): drei Ebenen, Gold nur noch für Sparen, Bitcoin und «+», «S» im Kopf, Raster. Etwa 1–2 Tage.
3. **Paket «Symbole»** (Befund 5): nur wenn du nach 1 und 2 noch findest, dass es generiert wirkt.

## 5. Entscheide für Yannic

1. Texte kürzen wie in der Tabelle unter Befund 1? (Empfehlung: ja)
2. Gold nur noch für «+», Gespartes und Bitcoin? (Empfehlung: ja)
3. Geschätzte Beträge auf ganze Franken runden? (Empfehlung: ja)
4. Symbole: a) Material Symbols, b) Lucide anpassen, c) so lassen? (Empfehlung: erst nach Paket 1 und 2 entscheiden)
5. Goldenes «S» im Kopf der Übersicht? (Empfehlung: ja)
