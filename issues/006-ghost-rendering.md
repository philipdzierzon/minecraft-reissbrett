# 006: Ghost-Rendering

**Meilenstein:** M0 PoC · **Hängt ab von:** 005

## Ziel

Sobald an einem Reißbrett ein Bauplan gewählt ist, erscheint das Gebäude hinter dem Reißbrett als teiltransparente Blöcke in der Welt. Jeder Ghost-Block sieht aus wie der Block, der dort hingehört.

## Aufgaben

1. `ClientSiteTracker`: kennt alle geladenen Reißbretter mit gewähltem Bauplan (Registrierung beim Laden und Entfernen der Block-Entity auf dem Client) und hält je Reißbrett die berechnete `Site`.
2. `GhostRenderer` im Paket `client.render`, aufgerufen in `RenderLevelStageEvent` nach den transluzenten Blöcken:
   - Für jede Baustelle im Umkreis von 64 Blöcken um die Kamera alle Soll-Blöcke zeichnen.
   - Blockmodell über den `BlockRenderDispatcher` holen und mit einem transluzenten Render-Typ zeichnen, Alpha etwa 0,55. Dafür einen `VertexConsumer`-Wrapper verwenden, der Alpha und Farbe multipliziert.
   - Ghost-Blöcke leicht verkleinern (Skalierung 0,998 um die Blockmitte), damit nichts flackert, wenn ein echter Block angrenzt.
   - Volle Helligkeit verwenden, damit Ghost-Blöcke auch nachts und in Höhlen lesbar sind.
3. Blöcke ohne normales Blockmodell (Truhe, Bett, Schild, Banner) vorerst als halbtransparenten Würfel in neutraler Farbe zeichnen. Die saubere Darstellung kommt in Issue 015.
4. Ist an der Welt-Position schon exakt der Soll-Block gesetzt, keinen Ghost-Block zeichnen. Der vollständige Abgleich mit Farben kommt in Issue 007, hier reicht ein Vergleich von Block und genannten Eigenschaften.
5. Client-Konfiguration (`reissbrett-client.toml`): Alpha, Sichtweite, Ghost-Blöcke global an oder aus.
6. Zeichenreihenfolge: von hinten nach vorn relativ zur Kamera sortieren, damit Glas und überlappende Ghost-Blöcke richtig aussehen.

## Technische Hinweise

- Für den PoC ist Zeichnen in jedem Frame ohne Zwischenspeicher in Ordnung, der Würfel hat 27 Blöcke. Die Architektur muss aber den Wechsel auf gecachte Meshes in Issue 015 erlauben: `GhostRenderer` bekommt eine fertige Liste „Position, Zustand, Farbe“ von einer Klasse `GhostScene`, die bei Änderungen neu berechnet wird.
- `GhostScene` ist reine Logik und hat Unit-Tests. `GhostRenderer` enthält nur das Zeichnen.
- Verdeckte Innenflächen zwischen zwei benachbarten Ghost-Vollblöcken weglassen, sonst wirkt ein massiver Würfel milchig.

## Nicht Teil dieses Issues

Farben für falsche Blöcke, Schichten, Phasen, Blaupause, Performance für große Baupläne.

## Akzeptanzkriterien

- [ ] Der Steinwürfel erscheint an der in Issue 004 berechneten Stelle.
- [ ] Wird ein Steinblock an eine Ghost-Position gesetzt, verschwindet dort der Ghost-Block.
- [ ] Wird das Reißbrett abgebaut oder die Auswahl aufgehoben, verschwinden alle Ghost-Blöcke.
- [ ] `runServer` startet weiterhin ohne Absturz.

## Automatische Tests

- Unit-Tests für `GhostScene`: 27 Einträge für den leeren Würfel, 26 nach einem korrekt gesetzten Block, 0 ohne Auswahl. Innenflächen: Der mittlere Block des Würfels hat keine sichtbare Fläche.

## Manueller Test

1. Flache Kreativwelt. Reißbrett setzen, Steinwürfel wählen.
2. Erwartet: Hinter dem Reißbrett, mit einem Block Abstand, steht ein halbtransparenter Steinwürfel 3 × 3 × 3, mittig zum Reißbrett, unterste Schicht auf Höhe des Reißbretts.
3. Um den Würfel herumgehen und hineinfliegen. Erwartet: kein Flackern, die Steintextur ist erkennbar, man sieht hindurch.
4. Einen Steinblock an eine Ecke des Ghost-Würfels setzen. Erwartet: Dort steht jetzt der echte Block ohne Schleier.
5. Den Block wieder abbauen. Erwartet: Der Ghost-Block kommt zurück.
6. Nacht einstellen (`/time set midnight`). Erwartet: Der Würfel ist weiter gut sichtbar.
7. Reißbrett in alle vier Richtungen neu setzen und jeweils wählen. Erwartet: Der Würfel steht immer hinter dem Reißbrett.
8. Reißbrett abbauen. Erwartet: Der Würfel verschwindet sofort.
