# 007: Abgleich und Einfärbung

**Meilenstein:** M0 PoC · **Hängt ab von:** 006

## Ziel

Die Mod vergleicht für jede Position der Baustelle den Soll-Zustand mit der Welt und färbt Abweichungen ein: falsches Material, falsche Ausrichtung, Block im Weg.

## Aufgaben

1. `BlockStatus` im Paket `site`:

   | Status | Bedingung | Darstellung |
   |---|---|---|
   | `MISSING` | Soll: Block. Welt: Luft oder ersetzbarer Block (Gras, Schnee, Wasser). | Ghost-Block, neutral |
   | `CORRECT` | Block gleich, alle genannten Eigenschaften gleich. | nichts |
   | `WRONG_STATE` | Block gleich, mindestens eine genannte Eigenschaft abweichend. | Ghost-Block des Solls, orange getönt, über dem echten Block |
   | `WRONG_BLOCK` | Soll: Block. Welt: anderer, nicht ersetzbarer Block. | Ghost-Block des Solls, rot getönt, über dem echten Block |
   | `OBSTRUCTED` | Soll: leer. Welt: nicht ersetzbarer Block innerhalb der Grenzen. | violetter halbtransparenter Würfel um den störenden Block |
   | `EMPTY` | Soll: leer. Welt: Luft oder ersetzbar. | nichts |

2. `SiteDiff.compute(Site, Blueprint, BlockGetter)` liefert den Status jeder Position und Zähler je Status. Reine Funktion, nutzt nur `BlockGetter`.
3. „Ersetzbar“ über `BlockState.canBeReplaced()` bestimmen, zusätzlich ein Block-Tag `reissbrett:ignored_obstructions` für Dinge, die nicht stören sollen (Standard: Blumen, kleine Pflanzen, Schneeschicht).
4. Überlagernde Ghost-Blöcke (`WRONG_STATE`, `WRONG_BLOCK`, `OBSTRUCTED`) um 0,002 größer als der Block zeichnen, damit sie den echten Block sichtbar umhüllen.
5. Aktualisierung: Den Abgleich aller Baustellen im Umkreis alle 10 Ticks neu berechnen und `GhostScene` nur bei Änderung neu aufbauen.
6. Farben und Schalter in der Client-Konfiguration: je Status eine Farbe, „Blöcke im Weg anzeigen“ an oder aus.
7. Farbenblindheit: Zusätzlich zur Farbe bekommt jeder Status ein Muster am Blockumriss (rot: durchgezogene Linie, orange: gestrichelt, violett: gepunktet oder Kreuz). Einfache Linien im Linien-Render-Typ reichen.

## Technische Hinweise

- Der Vergleich nutzt die genannten Eigenschaften aus `PaletteEntry`, nach der Drehung der Baustelle.
- Der Boden unter der Baustelle wird nicht geprüft (Annahme A8).
- Der Abgleich ist die Grundlage für Fortschritt (Issue 013) und HUD (Issue 012), deshalb gehört er ins gemeinsame Paket und nicht in den Client-Code.

## Nicht Teil dieses Issues

HUD-Texte, Fortschrittsanzeige, Performance für große Baupläne.

## Akzeptanzkriterien

- [ ] Alle sechs Status werden richtig erkannt.
- [ ] Die Farben sind auf Stein, Holz, Gras und Glas klar unterscheidbar.
- [ ] Nach dem Setzen oder Abbauen eines Blocks stimmt die Anzeige nach spätestens einer halben Sekunde.

## Automatische Tests

- Unit-Tests oder GameTests für `SiteDiff` mit dem Steinwürfel: leere Fläche ergibt 27 × `MISSING`. Bruchstein an einer Soll-Position ergibt `WRONG_BLOCK`. Hohes Gras an einer Soll-Position ergibt `MISSING`.
- Mit einem Testbauplan aus einem Eichenstamm `axis=x` und einem leeren Nachbarfeld: Stamm mit `axis=z` ergibt `WRONG_STATE`, Stamm mit `axis=x` ergibt `CORRECT`, Erde im leeren Feld ergibt `OBSTRUCTED`, Mohn im leeren Feld ergibt `EMPTY`.
- Gleiche Tests für alle vier Drehungen der Baustelle.

## Manueller Test

1. Flache Kreativwelt, Reißbrett setzen, Steinwürfel wählen.
2. Einen Bruchsteinblock an eine Ghost-Position setzen. Erwartet: Der Bruchstein ist rot überlagert, die Steintextur des Solls scheint durch.
3. Den Bruchstein durch Stein ersetzen. Erwartet: keine Überlagerung mehr.
4. Vor dem Aufstellen eines neuen Reißbretts einen Erdhügel dahinter bauen, dann Steinwürfel wählen. Erwartet: Erde an Soll-Positionen ist rot überlagert.
5. Zum Prüfen von „im Weg“ und „falsche Ausrichtung“ den Testbauplan aus den automatischen Tests nach `run/config/reissbrett/blueprints/` legen, wählen, einen Stamm quer setzen und einen Block ins leere Feld. Erwartet: orange am Stamm, violett am störenden Block.
6. In der Konfiguration „Blöcke im Weg anzeigen“ ausschalten. Erwartet: Violett verschwindet, Rot und Orange bleiben.
