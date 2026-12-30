# Backlog

Gewählte und offene Punkte aus dem Optimierungsbericht vom 25. Dezember 2026 (am 30. Dezember 2026 gelöscht, liegt im Git-Verlauf). Stand: 28. Dezember 2026. Ältere Ideen stehen im Claude Doc «SpendSense Backlog». Abgelehntes steht in `docs/entscheidungen.md`.

## Gewählt von Yannic

| Nr. | Was | Vorgabe von Yannic | Aufwand |
|---|---|---|---|
| 1 | Kategorie-Kacheln: nur Buchungen bis heute zählen als «zuletzt benutzt» | «Alltag zuerst» wie im Entwurf | klein |
| 2 | Kategorie wählt sich selbst, wenn die Bezeichnung bekannt ist | mit dem Entwurf zu Nr. 1 gutgeheissen | klein |
| 4 | Übersicht meldet eine gescheiterte automatische Sicherung, neue Datei zuerst schreiben, dann alte löschen | wie im Entwurf | klein |
| 5 | Monatsvergleich, Rückblick und Durchschnitt nur mit ganzen Lohnmonaten | wie empfohlen | klein |
| 7 | Meldungen in Nachtblau, hell und dunkel | «unbedingt», Dauer bleibt bei etwa 4 Sekunden | klein |
| 9 | Tests für Mitteilungs-Lauf, Ordner-Sicherung und Reihenfolge der Kursquellen | wie empfohlen | mittel |
| 10 | Alle fälligen Fixkosten auf einmal buchen, gemeinsames «Rückgängig» | **Knopf unterhalb der Liste**, ruhiger als im ersten Entwurf und klar getrennt von der untersten Fixkost | klein |
| 11 | Auswertung nach Bezeichnung | genau wie im Entwurf | klein |
| 13 | Auswertung übers ganze Jahr, Umschalter Monat / Jahr | gewählt, obwohl als «Später» eingestuft | klein |
| 15 | «Buchungen ansehen» im Kopf von Monat entfernen | wie im Entwurf | klein |
| 16 | «Ausgaben ohne Budget» als Vermerk in der Rangliste | genau wie im Entwurf | klein |
| 17 | «Kontostand abgleichen» unter Planung, einmalige Startwerte hinter eine Zeile | wie im Entwurf | klein |
| 18 | Web-Vorschau beenden (`preview/`, Regeln in `CLAUDE.md`) | «brauche ich wirklich nicht» | klein |
| 19 | Entscheide aus `CLAUDE.md` nach `docs/entscheidungen.md` verschieben, in `CLAUDE.md` nur gültige Regeln | «unbedingt» | mittel |
| 20 | Bezeichnung in zwei Felder teilen: «Bezeichnung» (Pflicht) und «Details» (freiwillig) | wie im Entwurf | mittel |
| 21 | Einkauf auf eine zweite Kategorie aufteilen, ergibt zwei Buchungen | wie im Entwurf | mittel |
| 22 | Symbole auch auf der Seite Kategorien und Budgets | wie im Entwurf | klein |
| 23 | Zweitknöpfe überall gleich: hellblau statt teils mit Rand | wie im Entwurf | klein |
| 24 | Umschalter in den Einstellungen wie auf den anderen Seiten (`FormSegments`) | wie im Entwurf | klein |
| 25 | Ränder und Abstände angleichen, Textpfeile «›» durch das Pfeil-Symbol ersetzen | wie im Entwurf | mittel |

**Zu Nr. 20:** Gespeichert wird weiterhin ein Text in `note` («Bezeichnung - Details»), getrennt am ersten « - ». Keine Datenbank-Änderung, Sicherung und Suche bleiben gleich, bestehende Buchungen in dieser Form funktionieren sofort. Vorschläge, Kategorie-Vorwahl (Nr. 2) und Auswertung (Nr. 11) rechnen mit dem Geschäft. Heute vergleicht `NoteSuggest` den ganzen Text, darum gilt «Migros - Brot» als etwas anderes als «Migros - Kuchen». Beim Umsetzen prüfen: Abgleich der Fixkosten über den Namen, Anlässe, Rückzahlungen, Favoriten, Bezeichnungen, die selbst « - » enthalten.

**Zu Nr. 21:** Zwei Buchungen mit gleichem Geschäft und Datum, keine zweite Kategorie an derselben Buchung (sonst zählt der Betrag doppelt). Keine Datenbank-Änderung. Vorerst nicht kombinierbar mit Kosten teilen, Sparziel und Fremdwährung.

**Zu Nr. 25:** Aktionen neben Titeln («Bearbeiten», «Neues Ziel») stehen zu weit rechts und nicht auf der Höhe des Titels. Karten haben innen teils 16, teils 20 dp Rand. Im aufgeklappten Monat der Jahresübersicht sind die Zeilenabstände ungleich.

## Vorerst nicht

| Nr. | Was | Wieder ansehen |
|---|---|---|
| 12 | Erinnerung, wenn 3 Tage nichts erfasst ist | falls Ausgaben vergessen gehen |
| 14 | Fehlerbericht nach einem Absturz | falls wieder ein Absturz vorkommt |

## Reihenfolge und Stand

1. Kleine Mängel und Design: 1, 4, 5, 7, 9, 15, 17, 22 bis 25 (**umgesetzt**)
2. Erfassen: 2, 20, 21 (**umgesetzt**)
3. Fixkosten zusammen buchen: 10 (**umgesetzt**, ohne die drei Punkte; «Überspringen» steht beim Erfassen)
4. Auswertung: 11, 13, 16 (**umgesetzt**)
5. Dokumente: 18, 19 (**umgesetzt**)
6. Nachtrag vom 26. Dezember 2026: Strich auf den Budgetbalken mit «Heute» beschriftet, Zeile «Über Plan» entfernt (**umgesetzt**)

## Abschliessendes Audit (27. Dezember 2026)

Alle 25 Punkte sind von Yannic freigegeben, je Paket ein Pull Request. Nummern wie im Claude Doc https://claude.ai/artifact/J4yjC9UuMUR8vSWvDVdA6a.

1. Rechnungen: 1 bis 11 (**umgesetzt**)
2. Beträge ab einem Monat: 12 Budgets und 13. Monatslohn «ab Monat», 13 «Fixkost beenden» (**umgesetzt**)
3. Darstellung: 14 bis 25 (**umgesetzt**)

## Rückmeldungen vom Handy

1. Suche und Filter unter Buchungen schliessen beim Wechsel des Bereichs (28. Dezember 2026, **umgesetzt**)
2. «Zahlung an» und «Wofür» statt «Bezeichnung» und «Details» bei Ausgaben und Fixkosten, eines der Felder genügt, «Zahlung von» bei Einnahmen (28. Dezember 2026, **umgesetzt**)
3. Fixkosten in «Mein Plan»: «Wofür» und Datum je auf einer Zeile, der ganze Betrag klein unter dem eigenen Anteil (28. Dezember 2026, **umgesetzt**)
4. «Wofür» auch bei Einnahmen, bei Rückzahlungen aus der angekreuzten Ausgabe ausgefüllt, in der Liste «Anteil» statt der Kategorie (28. Dezember 2026, **umgesetzt**)
5. Rechnung zu «Gespart»: Karte «Lohnkonto» vom Stand vor dem Lohn bis zum nächsten Lohn samt Rückzahlungen, Bitcoin, Sparkonto und Lohnkonto öffnen ihre Seite (28. Dezember 2026, **umgesetzt**)
6. Der Bereich «Monat» heisst «Lohnmonat», unten und als Seitentitel (28. Dezember 2026, **umgesetzt**)
7. «Kategorien und Budgets» auch unter Vermögen → Planen, direkt unter «Mein Plan» (28. Dezember 2026, **umgesetzt**)
8. Aus dem externen Audit: Prozente ergeben 100, Buchungszeile ohne abgeschnittene Kategorie, «kein Budget» nur ohne Fixkosten, «Fixkosten im Lohnmonat», Rechnen im Betragsfeld entfernt, Konten mit Symbolen, auf der Übersicht als Raster 2×2 (28. Dezember 2026, **umgesetzt**)
