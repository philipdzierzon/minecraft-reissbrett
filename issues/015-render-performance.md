# 015: Render-Performance

**Meilenstein:** M1 Blockhäuschen · **Hängt ab von:** 014

## Ziel

Auch ein Bauplan mit 64 × 64 × 64 Blöcken lässt sich ohne spürbaren Einbruch der Bildrate anzeigen. Blöcke mit eigener Darstellung (Truhe, Bett, Schild) sehen als Ghost-Blöcke richtig aus.

## Aufgaben

1. Ghost-Rendering auf gecachte Meshes umstellen: Die Baustelle in Abschnitte von 16 × 16 × 16 teilen, je Abschnitt ein `VertexBuffer` für die neutralen Ghost-Blöcke und einer für die Markierungen. Neu aufbauen nur für Abschnitte, deren Abgleich oder Ansicht sich geändert hat.
2. Mesh-Aufbau außerhalb des Render-Threads vorbereiten, wo es ohne großen Aufwand geht, und auf wenige Abschnitte je Frame begrenzen.
3. Abschnitte außerhalb des Sichtkegels und der Sichtweite nicht zeichnen.
4. Abgleich inkrementell: Statt alle 10 Ticks alles zu vergleichen, je Tick nur einen Teil der Baustelle im Umlauf prüfen und zusätzlich sofort die Position, an der der Spieler gerade einen Block gesetzt oder abgebaut hat (Client-seitige Block-Updates).
5. Sortierung: Die Abschnitte von hinten nach vorn zeichnen. Innerhalb eines Abschnitts reicht die feste Reihenfolge, solange keine sichtbaren Fehler auftreten. Falls doch: nur den Abschnitt, in dem die Kamera steht, je Frame sortieren.
6. Blöcke mit Block-Entity-Renderer (Truhe, Bett, Schild, Banner, Glocke): über den jeweiligen Renderer mit Alpha zeichnen, wenn das zuverlässig geht. Sonst das Item-Modell des Blocks als Ghost-Block verwenden. Diese wenigen Blöcke dürfen je Frame gezeichnet werden.
7. Netzwerk für große Baupläne: Beim Einloggen nur die Übersicht senden (ID, Name, Größe, Blockzahl, Materialliste, Prüfsumme). Der Inhalt wird bei Bedarf angefordert (`RequestBlueprintPayload`), in Teilen übertragen und auf dem Client nach Prüfsumme zwischengespeichert.
8. Testbauplan-Generator als Befehl `/reissbrett debug generate <größe>` (Stufe 2): erzeugt einen Bauplan aus gemischten Blöcken in `config/reissbrett/blueprints/`.
9. Messung dokumentieren: `docs/performance.md` mit Bildrate vor und nach dem Umbau für das Blockhäuschen und für 32³ und 64³, jeweils Gesamtansicht und Schichtansicht. Die Zahlen trägt der Mensch aus dem manuellen Test ein.

## Technische Hinweise

- `BlueprintMeshBuilder` aus Issue 013 wiederverwenden.
- Nach einem Wechsel der Ressourcenpakete (`F3 + T`) alle Meshes verwerfen.
- Puffer beim Verlassen der Welt und beim Entfernen der Baustelle freigeben.
- Kompatibilität mit Shader- und Render-Mods (Sodium, Iris, Embeddium) ist kein Ziel dieses Issues, aber der Code soll nur öffentliche Render-Typen und keine Eingriffe in den Welt-Renderer nutzen, damit die Chancen gut stehen.

## Nicht Teil dieses Issues

Baupläne größer als 64³, verteilte Baustellen über viele Chunks.

## Akzeptanzkriterien

- [ ] Ein voll besetzter 64³-Bauplan in der Gesamtansicht kostet auf dem Testrechner höchstens ein Viertel der Bildrate gegenüber ausgeblendeten Ghost-Blöcken.
- [ ] Das Setzen eines Blocks aktualisiert die Anzeige ohne sichtbare Verzögerung.
- [ ] Truhe und Bett sind als Ghost-Blöcke erkennbar und richtig gedreht.
- [ ] Kein Speicherleck: Nach zehnmaligem Betreten und Verlassen der Welt wächst der Speicher nicht stetig.

## Automatische Tests

- Unit-Tests: Aufteilung in Abschnitte, „welche Abschnitte sind nach Änderung an Position p neu aufzubauen“ (auch Nachbarabschnitte an Kanten).
- Unit-Test: Die Übertragung in Teilen setzt einen 64³-Bauplan wieder identisch zusammen, die Prüfsumme stimmt.

## Manueller Test

1. `/reissbrett debug generate 64` ausführen, den erzeugten Bauplan wählen.
2. `F3` öffnen, Bildrate mit eingeblendeten und ausgeblendeten Ghost-Blöcken notieren, in `docs/performance.md` eintragen.
3. Durch die Baustelle fliegen. Erwartet: kein Ruckeln beim Betreten neuer Abschnitte.
4. In der Schichtansicht schnell durch alle Schichten schalten. Erwartet: flüssig.
5. Blockhäuschen wählen, Galerie ansehen. Erwartet: Truhen sehen wie Truhen aus.
6. `F3 + T` drücken. Erwartet: Die Ghost-Blöcke sind danach wieder da.
