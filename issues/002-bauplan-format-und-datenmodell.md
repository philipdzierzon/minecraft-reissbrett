# 002: Bauplan-Format und Datenmodell

**Meilenstein:** M0 PoC · **Hängt ab von:** 001

## Ziel

Baupläne im Format aus `docs/bauplan-format.md` lassen sich einlesen, prüfen und als unveränderliches Datenmodell nutzen. Der Steinwürfel ist als erster Bauplan dabei.

## Aufgaben

1. Datenklassen im Paket `blueprint`:
   - `Blueprint`: ID, Name, Beschreibung, Autor, `size`, `front`, `groundLevel`, Palette, Schichtinfos, Phasen.
   - `PaletteEntry`: `BlockState state`, Menge der **ausdrücklich genannten** Eigenschaften, optionales Item, `itemCount`, `optional`, `hint`.
   - `Phase`: ID, Name, Beschreibung, Blöcke.
   - `BlueprintBlock`: Position, Palette-Index, Phasen-Index.
   - `LayerInfo`: y, Name, Beschreibung.
2. Parser `BlueprintParser.parse(ResourceLocation id, JsonElement json, HolderLookup<Block> blocks)` mit Ergebnis „Bauplan plus Warnungen“ oder „Fehler“. Blockzustände mit dem Vanilla-`BlockStateParser` lesen und daraus die genannten Eigenschaften übernehmen.
3. Alle Gültigkeitsregeln aus dem Abschnitt „Gültigkeit“ der Spezifikation umsetzen. Fehlermeldungen nennen Bauplan-ID, Feld und Grund.
4. Schnelle Zugriffe auf `Blueprint`: Block an Position, alle Blöcke einer Schicht, alle Blöcke einer Phase, Anzahl Schichten, Anzahl Blöcke.
5. `MaterialList.of(Blueprint, Filter)`: Zählt Items nach Regel 1 (ein Item pro Block) und berücksichtigt `item`, `item_count` und `optional`. Die übrigen automatischen Regeln folgen in Issue 010. Filter: alles, eine Schicht, eine Phase.
6. Serialisierung zurück nach JSON (`BlueprintWriter`), wird für Netzwerk-Tests und später für den Export gebraucht.
7. `docs/blueprints/stone_cube.json` nach `src/main/resources/data/reissbrett/reissbrett/blueprint/stone_cube.json` kopieren.

## Technische Hinweise

- Die Daten im Speicher dürfen dicht gepackt sein (zum Beispiel ein `short[]` über das Volumen mit Palette-Index plus Phasen-Index), die öffentliche API bleibt davon unabhängig.
- `name` und `description` mit dem Vanilla-Codec für Textkomponenten lesen, damit einfacher Text und `{"translate": …}` beide gehen.
- Unbekannte Blöcke nicht als Fehler behandeln, sondern als Platzhalter-Eintrag mit der Original-ID (siehe Spezifikation).

## Nicht Teil dieses Issues

Laden aus Ressourcen, Drehung, Materialregeln für Türen und Doppelstufen, Rezepte.

## Akzeptanzkriterien

- [ ] Der Steinwürfel wird fehlerfrei gelesen: 27 Blöcke, 3 Schichten, 1 Phase, Materialliste = 27 × `minecraft:stone`.
- [ ] `docs/blueprints/kleines_blockhaeuschen.json` wird fehlerfrei gelesen: 329 Blöcke, 9 Schichten, 5 Phasen.
- [ ] Lesen, Schreiben und erneutes Lesen ergibt einen gleichen Bauplan.

## Automatische Tests (Unit)

- Je ein Test pro Gültigkeitsregel mit einer kaputten Datei: fehlendes Pflichtfeld, falsche Version, Koordinate außerhalb, doppelte Position, falscher Palette-Index, doppelte Phasen-ID, keine Phase.
- Genannte Eigenschaften: `minecraft:oak_stairs[facing=east]` enthält genau `facing` als genannte Eigenschaft.
- Palette-Objekt: `item`, `item_count: 0` und `optional` wirken auf die Materialliste.
- Unbekannter Block erzeugt eine Warnung und keinen Fehler.
- Materialliste des Blockhäuschens, Filter „alles“: 55 × Fichtenholztreppe, 47 × Eichenholzbretter, 44 × Fichtenstamm.
