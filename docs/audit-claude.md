# UX/UI-Audit 2027-q1 (Claude)

- **Playbook:** `docs/vorlagen/audit-playbook.md` (v4.1)
- **App-Stand:** Commit `c909d285042db3637670e1db6cb32fd0ce661f17` (`origin/main`, Pull Request 155)
- **Datum:** 31. Dezember 2026
- **Branch:** `audit/ux-2027-q1`
- **Fund-IDs:** `UC-001` und folgende, zuletzt vergeben: keine. Der Master-Bericht nutzt `UM-27Q1-001` und folgende.

| Pass | Inhalt | Stand |
|---|---|---|
| 0 | Aufräumen und Branch vorbereiten | erledigt, 31.12.2026 |
| 1 | Layout, Design-System, 360/384 dp, grosse Schrift | offen |
| 2 | Barrierefreiheit, Tastatur, Zustände, System-Leisten | offen |
| 3 | Hierarchie, Ersterlebnis, Schriftbild, Alltag | offen |
| 4 | Bericht mit Pflicht-Outputs 1 bis 3 | offen |

## Pflicht-Output 1: Kompaktes UI/UX-Audit

Folgt in Pass 4.

## Pflicht-Output 2: Challenge-Punkte

Folgt in Pass 4.

## Pflicht-Output 3: Backlog «Heute vs. Neu»

Folgt in Pass 4.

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
