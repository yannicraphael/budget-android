# Audit SpendSense (Claude)

Grundlage: `docs/vorlagen/audit-playbook.md`. Branch `audit/full-review`, App-Stand `main` bei Commit `04ec297` (Pull Request 141). Während Pass 0 bis 5 wird kein App-Code geändert.

Kennzeichen: `[Belegt]`, `[Wahrscheinlich / abgeleitet]`, `[Nicht beurteilbar]`.

## Stand

| Pass | Inhalt | Stand |
|---|---|---|
| 0 | Aufräumen, Branch vorbereiten | erledigt am 30.12.2026 |
| 1 | Layout, Geometrie, Design-System, 384 dp und 130 % Schrift | offen |
| 2 | Daten, Rechenlogik, States, Privacy-Masking | offen |
| 3 | Typografie, Copy, Sprachen, Alltags-Flows | offen |
| 4 | Konsolidierte Pflicht-Outputs 1 bis 5 | offen |

## Grundlagen-Dateien (Pass 0)

| Datei | Stand |
|---|---|
| `CLAUDE.md` | vorhanden |
| `docs/ui-standards.md` | vorhanden, aber nur allgemeine Standards |
| `docs/entscheidungen.md` | vorhanden, am 30.12.2026 ergänzt |
| `docs/backlog.md` | vorhanden |
| `docs/quellen.md`, `docs/icon.svg`, `docs/backlog-erledigt.md` | gibt es in diesem Repo nicht |
| Ordner `assets/`, `lizenzen/` | gibt es in diesem Repo nicht; Lizenztexte liegen unter `app/src/main/assets/` |

Hinweis für Pass 1: Die verbotenen Bausteine (`OutlinedTextField`, `AlertDialog`, `DatePickerDialog`, `composable(…)`, «›» im Text), die Farbregeln und die Schrift Inter stehen in `CLAUDE.md`, nicht in `docs/ui-standards.md`. Geprüft wird darum gegen beide Dateien.

---

# Pflicht-Output 1: UI/UX-Audit

## Stärken

_Offen._

## Mängel und Reibung

Jeder Fund einzeln, mit Einstufung (Blocker, Major, Minor), Kennzeichen, Dateipfad und Zeile.

### Layout und Geometrie

_Offen (Pass 1)._

### Typografie und Copy

_Offen (Pass 1 und 3)._

### Kontrast und Accessibility

_Offen (Pass 1)._

### Daten, Logik und States

_Offen (Pass 2)._

### Flow und Interaktion

_Offen (Pass 1 und 3)._

## Explizit entkräftet / Bewusst so lassen

_Offen._

## Blinde Flecken und Abdeckung

_Offen. Bereits bekannt: In der Arbeitsumgebung gibt es kein Android SDK, Bauten und Tests laufen nur über GitHub Actions._
