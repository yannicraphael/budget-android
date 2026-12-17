# Mögliche Erweiterungen für SpendSense (Dezember 2026)

Auftrag: Yannic, 17.12.2026: mögliche Funktionen prüfen, welche die App sinnvoll aufwerten.
Code-Stand: `main` nach Pull Request 78 (viertes Audit umgesetzt), Datenbank-Version 14.
Grundlage: CLAUDE.md, Backlog (Stand 17.12.), die vier Audits unter `docs/`, der Code unter `app/src/main/java`.
**Dieses Dokument ändert keinen Code.** Gebaut wird erst nach deinem OK.

Aufwand: XS = unter 1 Stunde, S = halber Tag, M = 1–2 Tage.
Risiko: **Datenbank** heisst, die gespeicherten Daten müssen umgebaut werden (Migration, braucht dein OK). **Datenschutz** heisst, es würde etwas das Handy verlassen oder die App bekäme mehr Rechte.

---

## 0. Kurze Antwort

SpendSense deckt den Alltag schon sehr breit ab: Erfassen, Lohnmonat, Fixkosten, Budgets, Sparziele, Bitcoin, Projektion, Mitteilungen, Sicherung. Grosse Lücken gibt es keine mehr. Was noch fehlt, sind kleinere Dinge, die **Vertrauen** (funktioniert meine Sicherung wirklich?) und **Planung** (wann erreiche ich mein Ziel, was wäre wenn ich etwas Grosses kaufe?) stärken.

Meine Empfehlung: zuerst die zwei kleinen Punkte E1 und E2 (zusammen etwa ein halber Tag), dann E3 und E4 als Paket «Planen». Keiner dieser vier Punkte braucht eine Datenbank-Umstellung, und nichts verlässt das Handy.

---

## 1. Was ich bewusst nicht wieder vorschlage

Damit nichts doppelt kommt, habe ich diese Punkte ausgeklammert:

- **Schon gebaut:** Suche mit Summe der Treffer, Notiz-Vorschläge, Favoriten, Monats- und Jahresrückblick mit Vergleich, Mitteilungen, Verknüpfungen auf dem App-Symbol, Rechnen im Betragsfeld, automatische Sicherung (die neusten 8 werden behalten), Sicherung mit Passwort, Sperre in der App-Übersicht, vorerfasste Buchungen (zählen auch in der Projektion).
- **Von dir gestrichen:** weitere Konten, Steuerübersicht, CSV-Export, Widget, Abos erkennen, Kauf-App-Guthaben und die übrigen unter «Von dir gestrichen» im Backlog.
- **Zurückgestellt (nicht mehr nachfragen):** B36 Auslagen, B40 Notgroschen, B41 Buchung als Fixkost, B42 Säule 3a, B45 Euro, B51 Steuern als Sparziel. Sie bleiben im Backlog, bis du sie hervorholst.
- **Grundsätze:** kein Internet im Hintergrund, kein Kurs-Alarm, keine Cloud, kein Login, keine Bitcoin-Prognose als feste Zahl, keine Teuerung, kein Durchschnitt als Hochrechnung.

---

## 2. Die Vorschläge

### E1 Sicherung prüfen (Nutzen hoch, XS–S, kein Risiko)

- **Heute:** Die App schreibt jede Woche eine Sicherung in deinen Ordner und meldet «Letzte automatische Sicherung: …». Ob sich diese Datei wieder einlesen lässt, merkst du erst im Ernstfall, also beim Handywechsel oder nach einem Fehler. Bei der Sicherung mit Passwort kommt dazu: Stimmt das Passwort noch?
- **Vorschlag:** Direkt nach jeder Sicherung liest die App die Datei zurück, entschlüsselt sie und vergleicht sie mit den Daten in der App. Unter Einstellungen → Automatisch sichern steht dann zum Beispiel:
  - «Geprüft: 1'234 Buchungen, letzte vom 16. Dez.»
  - oder bei einem Problem kurz «Sicherung unlesbar» mit Knopf «Neu sichern».
  - Dazu ein Knopf «Sicherung prüfen» für eine Datei, die du selbst wählst (zum Beispiel die Kopie auf dem PC).
- **Warum:** Die Sicherung ist dein einziger Schutz vor Datenverlust (bewusst keine Cloud). Eine Sicherung, die nie geprüft wurde, ist ein Versprechen ohne Beleg.
- **Risiko:** keines. Es wird nur gelesen, nichts geändert, nichts verlässt das Handy.

### E2 Mitteilung öffnet direkt den richtigen Posten (Nutzen mittel, XS, kein Risiko)

- **Heute:** Antippen einer Mitteilung («Lohn eingegangen?», «Bitcoin-Kauftag», «Zahlung heute fällig») öffnet die Übersicht. Dort suchst du den Posten unter «Fällig» und tippst ihn noch einmal an.
- **Vorschlag:** Die Mitteilung öffnet nach dem Entsperren gleich die passende Seite:
  - Lohn → Erfassen-Seite mit Kategorie Lohn und heutigem Datum
  - Bitcoin → Bitcoin-Kauf mit dem gewohnten Betrag
  - eine Fixkost → ihre Seite mit «Buchen»; mehrere → die Übersicht wie heute
  - Monatsrückblick → die Übersicht wie heute (dort steht der Rückblick zuoberst)
- **Warum:** Spart pro Erinnerung zwei Schritte. Die Verknüpfungen auf dem App-Symbol funktionieren schon so, der Weg ist also gebaut.
- **Risiko:** keines. Die Mitteilung zeigt weiterhin weder Beträge noch Namen.

### E3 Vermögensziel mit Datum (Nutzen mittel bis hoch, S, kein Risiko)

- **Heute:** Die Sparprojektion zeigt, wie viel du in 5 Jahren hast. Die umgekehrte Frage «Wann habe ich CHF 100'000?» musst du aus der Kurve ablesen.
- **Vorschlag:** In der Sparprojektion ein Feld «Ziel» (Betrag in Franken). Darunter:
  - «Voraussichtlich erreicht: Mai 2029»
  - mit «Was wäre, wenn» zusätzlich das Datum im Szenario
  - liegt das Ziel ausserhalb von 5 Jahren, rechnet die App still weiter (bis 30 Jahre) und zeigt nur den Monat, ohne längere Kurve.
- **Warum:** Ein Ziel mit Datum motiviert mehr als eine Zahl in 5 Jahren, und es passt zum Grundsatz «Was will der Nutzer wirklich wissen?».
- **Abgrenzung:** Sparziele (Ferien, Velo) bleiben, wie sie sind. Das hier ist ein Ziel fürs **Gesamtvermögen** (Konto plus Bitcoin zum heutigen Kurs bzw. zum Kurs aus dem Szenario).
- **Risiko:** keines. Gespeichert wie die anderen Projektionswerte in den Einstellungen, ist in der Sicherung automatisch dabei.

### E4 Grössere Anschaffung durchspielen (Nutzen mittel, S, kein Risiko)

- **Heute:** Willst du wissen, was ein neues Auto im Mai für dein Vermögen heisst, musst du eine vorerfasste Buchung anlegen. Die steht dann aber als echte Buchung in der Liste und zählt bei «Frei bis zum Lohn», obwohl du nur nachdenkst.
- **Vorschlag:** Unter «Was wäre, wenn» eine Zeile «Einmalige Ausgabe»: Betrag und Monat. Die Kurve zeigt das Szenario, die gestrichelte Linie «wie heute» bleibt zum Vergleich. Zusammen mit E3 siehst du zum Beispiel: «Ziel erreicht im Mai 2029, mit Auto im März 2030».
- **Warum:** Beantwortet die häufigste Planungsfrage («kann ich mir das leisten, und was kostet es mich an Zeit?») ohne echte Buchung.
- **Risiko:** keines, wie E3.

### E5 Ausgaben für ein Ereignis zusammenzählen (Nutzen mittel, M, kein Risiko bei Variante a)

- **Heute:** Ferien, Umzug oder ein Fest verteilen sich auf viele Kategorien (Reisen, Essen, Einkaufen). Die Suche findet sie über ein Wort in der Notiz und zeigt die Summe, aber ohne Budget und nur, wenn du jedes Mal dasselbe Wort schreibst.
- **Vorschlag:** Ein «Anlass» mit Namen, Zeitraum und optionalem Budget, zum Beispiel «Sardinien 2027, 5.–19. Juli, CHF 2'500». Unter Monat erscheint er als eigene Karte mit Balken wie ein Budget. Welche Buchungen dazugehören:
  - **a)** alle Buchungen mit dem Namen in der Notiz (zum Beispiel «Sardinien»); beim Erfassen schlägt die App den laufenden Anlass als Notiz vor. Kein Datenbank-Umbau.
  - **b)** ein eigenes Feld «Anlass» an jeder Buchung. Genauer, aber Datenbank-Umbau und mehr Bedienung beim Erfassen.
- **Empfehlung:** a), weil es die App einfach hält und Notiz-Vorschläge schon so arbeiten.
- **Risiko:** a) keines; b) Datenbank.

### E6 Bitcoin-Bestand am 31. Dezember (Nutzen klein, XS, kein Risiko)

- **Heute:** Für die Steuererklärung brauchst du die Bitcoin-Menge am 31.12. Die App zeigt nur den Bestand von heute.
- **Vorschlag:** Im Jahresrückblick (im Januar) eine Zeile «Bitcoin am 31.12.: 0.1234 BTC». Den Steuerwert in Franken legt die Steuerverwaltung mit ihrer Kursliste fest, den rechnet die App bewusst nicht.
- **Warum gerade jetzt:** Für die Steuererklärung 2026 brauchst du die Zahl schon im Frühling.
- **Abgrenzung:** Das ist keine Steuerübersicht (B9, von dir gestrichen), nur eine Zahl, die die App schon kennt. Siehe Entscheid 3.

### E7 Bitcoin-Käufe im Verlauf (Nutzen klein, S, kein Risiko)

- **Heute:** Die Bitcoin-Karte zeigt Ø Kaufkurs und Gewinn/Verlust als Zahlen.
- **Vorschlag:** Unter Vermögen ein kleines Diagramm: jeder Kauf als Punkt (Kaufkurs), dazu die Linie deines Ø Kaufkurses. So siehst du, wie das regelmässige Kaufen den Durchschnitt glättet.
- **Warum erst später:** Bis genug Käufe da sind (etwa 3 Monate), sagt das Diagramm wenig.

### E8 Kategorie mit Vorjahr vergleichen (Nutzen klein, XS, kein Risiko, erst ab 2028)

- **Vorschlag:** In «Kategorie übers Jahr» den gleichen Monat des Vorjahrs grau daneben (Dezember 2027 neben Dezember 2026). Hilft bei saisonalen Ausgaben wie Weihnachten oder Heizung, ohne Durchschnitt.
- **Warum erst später:** Deine Buchungen beginnen im Dezember 2026, ein Vergleich hat erst ab Ende 2027 Inhalt. Ich nehme ihn nur als Merkposten ins Backlog.

---

## 3. Geprüft und nicht empfohlen

| Idee | Warum nicht |
|---|---|
| **Eine Zahlung auf zwei Kategorien aufteilen** | Datenbank-Umbau, berührt Budgets, Suche, Sicherung und Rückblicke. Bei deinen Abläufen (Mein Anteil, Rückerstattungen) selten nötig, und mit dem Rechnen im Betragsfeld ist eine zweite Buchung schnell erfasst. Bleibt so (wie im dritten Audit). |
| **Unverbrauchtes Budget in den nächsten Monat übertragen** | Datenbank-Umbau, und für unregelmässige Ausgaben gibt es schon Jahresbudgets. Ein Übertrag würde «Frei bis zum Lohn» und die Jahresübersicht schwerer verständlich machen. |
| **Mitteilungen der Bank- oder TWINT-App mitlesen und als Buchung vorschlagen** | Die App müsste alle Mitteilungen auf dem Handy lesen dürfen, auch fremde Nachrichten. Das widerspricht dem Grundsatz «nur das Nötigste» und dem bewussten Erfassen. |
| **Kontoauszug der Bank einlesen** | Gross (jede Bank ein anderes Format, Doppelte erkennen) und gegen das bewusste Erfassen. Wie im dritten Audit: erst, wenn Erfassen zur Last wird. |
| **Mehrere Handys abgleichen** | Geht nur über Cloud oder Internet, ausgeschlossen. Die Sicherung deckt den Handywechsel ab. |
| **Tagesbetrag mit «heute ausgegeben» auf der Übersicht** | Wäre schnell gebaut, macht die Übersicht aber wieder voller. «Frei bis zum Lohn» und «etwa CHF X pro Tag» sagen dasselbe. |

---

## 4. Empfohlene Reihenfolge

| Schritt | Inhalt | Aufwand | Datenbank | Datenschutz |
|---|---|---|---|---|
| 1 | **E1** Sicherung prüfen + **E2** Mitteilung öffnet den Posten | etwa ½ Tag | nein | nichts verlässt das Handy |
| 2 | Paket «Planen»: **E3** Vermögensziel + **E4** Anschaffung durchspielen | etwa 1 Tag | nein | nein |
| 3 | **E5** Anlass (Variante a) | 1–2 Tage | nein | nein |
| 4 | **E6** Bitcoin am 31.12., falls gewünscht, vor dem Jahresrückblick im Januar | unter 1 Stunde | nein | nein |
| später | **E7** Bitcoin-Verlauf (ab etwa März 2027), **E8** Vorjahr (ab Ende 2027) | je klein | nein | nein |

Jeder Schritt kommt wie gewohnt als eigener Pull Request mit grünem Testbau, Ablauf-Test um einen Schritt ergänzt, Web-Vorschau nachgeführt.

---

## 5. Entscheide für dich

1. **Schritt 1 (Sicherung prüfen, Mitteilung öffnet den Posten) bauen?** Empfehlung: ja.
2. **Paket «Planen» (Vermögensziel mit Datum, Anschaffung durchspielen) bauen?** Empfehlung: ja.
3. **Bitcoin-Bestand am 31.12. im Jahresrückblick (E6)?** Das ist nah an der gestrichenen Steuerübersicht, darum frage ich. Empfehlung: ja, nur diese eine Zeile.
4. **Anlass (E5): a) über die Notiz, b) eigenes Feld (Datenbank), c) nicht bauen?** Empfehlung: a).
5. **E7 und E8 als Merkposten ins Backlog?** Empfehlung: ja, ohne Termin.
