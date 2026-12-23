# 004: Reißbrett-Block

**Meilenstein:** M0 PoC · **Hängt ab von:** 003

## Ziel

Das Reißbrett lässt sich herstellen, aufstellen und abbauen. Es merkt sich einen gewählten Bauplan und berechnet daraus die Baustelle hinter sich.

## Aufgaben

1. Block `reissbrett:drafting_table` mit Eigenschaft `facing` (horizontal). `facing` zeigt zu dem Spieler, der den Block setzt. Holz-Eigenschaften, mit der Axt abbaubar, lässt sich selbst fallen.
2. Block-Item, Eintrag im Kreativ-Tab „Funktionsblöcke“, Rezept laut Annahme A12, Loot-Tabelle, Sprachtexte.
3. Blockmodell: schräge Tischplatte auf vier Beinen als JSON-Modell, Platzhalter-Texturen 16 × 16.
4. `DraftingTableBlockEntity` speichert:
   - `blueprintId` (optional),
   - `offset` (Standard `0, 0, 0`) und `extraRotation` (Standard keine), beide erst ab Issue 014 änderbar.
   Speichern und Laden über NBT, Synchronisation zum Client über Update-Tag und Update-Paket. Bei jeder Änderung `setChanged()` und Block-Update senden.
5. `Site` im Paket `site` als reine Datenklasse: Bauplan-ID, Ursprung in der Welt, Drehung, Grenzen (`BoundingBox`). Funktionen: Bauplan-Koordinate nach Welt-Koordinate und zurück, gedrehter Soll-Zustand an einer Welt-Position.
6. `SitePlacement.compute(boardPos, boardFacing, blueprint, offset, extraRotation)` nach dieser Regel:
   - Drehung so, dass die `front`-Seite des Bauplans in Richtung `boardFacing` zeigt.
   - Die Vorderkante des gedrehten Bauplans liegt zwei Blöcke hinter dem Reißbrett (ein Block Abstand).
   - Quer zur Blickrichtung ist der Bauplan auf das Reißbrett zentriert. Bei gerader Breite liegt die Mitte einen halben Block links, also abrunden.
   - Die Schicht `ground_level` liegt auf der Höhe des Reißbretts.
7. Rechtsklick auf das Reißbrett: vorerst Chat-Nachricht „Gewählter Bauplan: …“ oder „Kein Bauplan gewählt“. Das GUI kommt in Issue 005.
8. Befehl `/reissbrett set <pos> <blueprint>` (Stufe 2) setzt den Bauplan eines Reißbretts, als Testhilfe bis das GUI steht.

## Nicht Teil dieses Issues

GUI, Rendering, Blaupause.

## Akzeptanzkriterien

- [ ] Das Reißbrett lässt sich im Überlebensmodus herstellen, setzen, abbauen und wieder aufheben.
- [ ] Der gewählte Bauplan übersteht Speichern und Neuladen der Welt.
- [ ] `runServer` startet weiterhin ohne Absturz.

## Automatische Tests

- Unit-Tests für `SitePlacement` mit dem Steinwürfel: für jede der vier Blickrichtungen stimmen Ursprung und Grenzen. Beispiel: Reißbrett bei `(0, 64, 0)`, `facing = south`, Würfel `front = south`. Erwartete Grenzen: x von −1 bis 1, y von 64 bis 66, z von −4 bis −2.
- Unit-Test mit dem Blockhäuschen (`ground_level = 1`, Breite 9, Tiefe 14): Schicht 0 liegt bei y = 63, die Mitte der Breite liegt auf der x-Koordinate des Reißbretts.
- Unit-Test: Welt-Koordinate nach Bauplan-Koordinate und zurück ist für alle vier Drehungen die Identität.
- GameTest: Reißbrett setzen, Bauplan per Code zuweisen, Block-Entity speichern und laden, ID ist erhalten.

## Manueller Test

1. Überlebenswelt: zwei Papier, zwei Bretter, zwei Stöcke in die Werkbank legen (Papier oben, Bretter Mitte, Stöcke unten).
2. Erwartet: ein Reißbrett als Ergebnis.
3. Reißbrett setzen. Erwartet: Die schräge Platte zeigt zu dir.
4. `/reissbrett set ~ ~ ~1 reissbrett:stone_cube` mit der Position des Blocks ausführen, Rechtsklick auf das Reißbrett.
5. Erwartet: Chat zeigt „Gewählter Bauplan: Steinwürfel“.
6. Welt verlassen, neu laden, Rechtsklick. Erwartet: gleiche Meldung.
