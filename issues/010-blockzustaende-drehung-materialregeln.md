# 010: Blockzustände, Drehung, Materialregeln

**Meilenstein:** M1 Blockhäuschen · **Hängt ab von:** 009

## Ziel

Das Blockhäuschen ist als mitgelieferter Bauplan wählbar und wird in allen vier Ausrichtungen des Reißbretts richtig dargestellt und abgeglichen. Die Materialliste stimmt auch für Türen, Fackeln und Trampelpfad.

## Aufgaben

1. `docs/blueprints/kleines_blockhaeuschen.json` nach `data/reissbrett/reissbrett/blueprint/` übernehmen. Sprachschlüssel für Name und Beschreibung, wenn gewünscht.
2. Drehung der Blockzustände prüfen und absichern: `facing` bei Treppen, Türen, Falltüren, Leitern, Wandfackeln, Öfen, Truhen, Zauntoren. `axis` bei Stämmen. Die Liste der genannten Eigenschaften bleibt nach der Drehung gleich.
3. Automatische Materialregeln 2 bis 6 aus `docs/bauplan-format.md` in `MaterialList` umsetzen: obere Türhälfte, Bett-Kopfteil, Doppelstufen, Wandvarianten, Blöcke ohne Item.
4. Abgleich für zweiteilige Blöcke: Die obere Türhälfte ist `CORRECT`, wenn die Tür steht. Eine fehlende Tür zeigt zwei Ghost-Blöcke. Der Fortschritt zählt Positionen, also beide Hälften, die Materialliste zählt eine Tür.
5. Abgleich großzügig, wo der Spieler nichts falsch machen kann:
   - Brennender und nicht brennender Ofen gelten als gleich, sofern `lit` nicht genannt ist.
   - Erde mit Gras bewachsen: `minecraft:dirt` im Bauplan akzeptiert auch `grass_block`. Dafür ein Block-Tag-Paar oder eine kleine Tabelle „gleichwertige Blöcke“ (`reissbrett:equivalent/dirt`).
6. Blöcke mit eigenem Hinweis (`hint`) vormerken: Der Text wird in Issue 012 im HUD gezeigt.
7. Platzhalter-Darstellung aus Issue 006 für die Truhe prüfen: Sie muss als Truhe erkennbar sein. Reicht der Würfel nicht, das Item-Symbol der Truhe auf den Würfel legen.

## Technische Hinweise

- `BlockState.rotate(Rotation)` deckt die Vanilla-Blöcke ab. Für den Test eine Tabelle mit erwarteten Ergebnissen je Block und Drehung anlegen.
- Zäune, Glasscheiben und Treppenecken verbinden sich im Ghost-Rendering nicht von selbst, weil die Verbindungseigenschaften nicht genannt sind. Berechne sie für die Darstellung aus den Nachbarn im Bauplan (`Block.updateShape` oder `updateFromNeighbourShapes` gegen einen `BlockGetter`, der den Bauplan liefert). Der Abgleich ignoriert diese Eigenschaften weiterhin.

## Nicht Teil dieses Issues

Phasenansicht, HUD, Rezepte.

## Akzeptanzkriterien

- [ ] Das Blockhäuschen ist im GUI wählbar. Materialliste: 55 Fichtenholztreppen, 47 Eichenholzbretter, 44 Fichtenstämme, 1 Fichtenholztür, 7 Fackeln, 6 Erde (2 für die Blumenkästen, 4 für den Trampelpfad). Mohn und Löwenzahn stehen unter „Optional“.
- [ ] Zäune, Glasscheiben und der Dachrand sind als Ghost-Blöcke miteinander verbunden.
- [ ] In allen vier Ausrichtungen zeigt die Tür zum Reißbrett und das Dach sieht gleich aus.

## Automatische Tests

- Unit-Tests: Drehtabelle für Treppe, Tür, Falltür, Leiter, Wandfackel, Stamm, Zauntor über alle vier Drehungen.
- Unit-Tests: Materialregeln 2 bis 6 mit je einem Mini-Bauplan.
- GameTest: Das Blockhäuschen per Code vollständig setzen (für alle vier Drehungen), danach liefert `SiteDiff` für jeden Soll-Block `CORRECT`. Dieser Test ist der wichtigste Beweis, dass Drehung und Abgleich zusammenpassen.
- GameTest: Eine Treppe mit falschem `facing` ergibt `WRONG_STATE`. Eine Treppenecke mit anderem `shape` ergibt `CORRECT`.

## Manueller Test

1. Flache Kreativwelt, Reißbrett setzen, „Kleines Blockhäuschen“ wählen.
2. Erwartet: Das Haus steht als Ghost-Gebäude hinter dem Reißbrett, der Weg führt auf das Reißbrett zu, der Boden liegt eine Schicht im Erdreich (dort ist Gras rot markiert).
3. Um das Haus gehen. Erwartet: Zaun durchgehend verbunden, Fensterscheiben in der Wand, Fensterläden außen an der Wand, Leiter innen an der Rückwand, Lagerfeuer auf dem Schornstein.
4. Die Tür richtig setzen. Erwartet: beide Hälften verschwinden als Ghost-Blöcke. Eine Tür falsch herum setzen. Erwartet: orange.
5. Einen Fichtenstamm der liegenden Balken (Schicht 4) senkrecht setzen. Erwartet: orange.
6. Das Reißbrett in die drei anderen Richtungen setzen und wählen. Erwartet: Das Haus steht jedes Mal mit der Tür zum Reißbrett.
