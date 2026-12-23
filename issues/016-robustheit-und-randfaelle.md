# 016: Robustheit und Randfälle

**Meilenstein:** M1 Blockhäuschen · **Hängt ab von:** 015

## Ziel

Die Mod verhält sich in ungewöhnlichen Situationen vorhersehbar und stürzt nicht ab.

## Aufgaben

Jeden Fall umsetzen, mit einem Test absichern und das Verhalten in `docs/verhalten.md` festhalten.

| Fall | Verhalten |
|---|---|
| Reißbrett wird abgebaut | Baustelle endet, Ghost-Blöcke verschwinden. Gebundene Blaupausen zeigen im Tooltip „Reißbrett nicht mehr vorhanden“ und lassen sich an einem Reißbrett per Rechtsklick neu binden. |
| Reißbrett wird von einem Kolben verschoben | Nicht verschiebbar (`PushReaction.BLOCK`). |
| Reißbrett wird gesprengt oder verbrennt | Wie abgebaut. |
| Gewählter Bauplan existiert nach `/reload` nicht mehr | Reißbrett behält die ID, zeigt im GUI „Bauplan ‚x‘ nicht gefunden“ und keine Ghost-Blöcke. Kommt der Bauplan zurück, geht es weiter. |
| Bauplan ändert sich nach `/reload` | Baustelle und Blaupausen nutzen die neue Fassung. Schicht- und Phasenindex der Blaupause werden auf gültige Werte begrenzt. |
| Blaupause in einer anderen Dimension | Wirkungslos, Tooltip nennt die Dimension der Baustelle. |
| Blaupause weit weg von der Baustelle | Wirkungslos, kein HUD. |
| Zwei Reißbretter mit überlappenden Baustellen | Beide werden gezeichnet. Die Blaupause in der Hand bestimmt, welche Baustelle HUD und Tasten steuern. |
| Baustelle ragt über die Bauhöhe oder unter die Welt | Positionen außerhalb werden nicht gezeichnet, das GUI warnt. |
| Baustelle liegt teilweise in nicht geladenen Chunks | Dort kein Abgleich und keine Ghost-Blöcke, bis die Chunks geladen sind. |
| Bauplan enthält Blöcke aus einer fehlenden Mod | Platzhalter-Würfel mit Fragezeichen, Materialliste nennt die ID, Abgleich meldet dort immer `MISSING`. |
| Blaupause im Kreativmodus kopiert (mittlere Maustaste) | Kopie ist gleichwertig gebunden. |
| Spieler stirbt oder wechselt die Dimension | Client-Zustand (Meshes, Abgleich) wird sauber verworfen und neu aufgebaut. |
| Zuschauermodus | Ghost-Blöcke sichtbar, keine Tasten. |
| Sehr viele Reißbretter in Sichtweite | Obergrenze für gleichzeitig gezeichnete Baustellen (Standard 8, die nächsten zuerst), konfigurierbar. |
| Reißbrett in Abenteuer-Modus oder geschütztem Bereich | Auswahl ändern nur, wenn der Spieler dort Blöcke verändern darf (`player.mayBuild()` und das NeoForge-Event für Block-Interaktion). |

Zusätzlich:

1. Alle Handler für Nachrichten vom Client auf fehlende Prüfungen durchsehen (Entfernung, Dimension, Typ des Blocks, Wertebereiche).
2. Alle Stellen, an denen der Client auf Bauplan oder Block-Entity zugreift, gegen „noch nicht da“ absichern.
3. Logging: Fehler mit Bauplan-ID und Position, keine Wiederholung derselben Meldung in jedem Tick.

## Nicht Teil dieses Issues

Multiplayer-Rechteverwaltung (Issue 023).

## Akzeptanzkriterien

- [ ] Jeder Fall der Tabelle verhält sich wie beschrieben.
- [ ] Kein Fall erzeugt einen Absturz oder eine Fehlermeldung in jedem Tick.

## Automatische Tests

- GameTests für: Reißbrett abbauen, Kolben, fehlender Bauplan, geänderter Bauplan mit kleinerer Höhe, Bauhöhe, Auswahl ohne Baurecht.
- Unit-Tests für das Begrenzen der Ansicht bei geändertem Bauplan.

## Manueller Test

1. Blaupause nehmen, Reißbrett abbauen. Erwartet: Ghost-Blöcke weg, Tooltip „Reißbrett nicht mehr vorhanden“.
2. Neues Reißbrett setzen, mit der alten Blaupause rechtsklicken. Erwartet: neu gebunden.
3. Eine Bauplan-Datei im Config-Ordner umbenennen, `/reissbrett reload`. Erwartet: Hinweis im GUI, kein Absturz. Zurückbenennen und neu laden: alles wieder da.
4. Mit der Blaupause in den Nether gehen. Erwartet: kein HUD, Tooltip nennt die Oberwelt.
5. Zwei Reißbretter so setzen, dass sich die Baustellen überlappen. Erwartet: beide sichtbar, das HUD folgt der Blaupause in der Hand.
6. Reißbrett auf Höhe 315 setzen, Blockhäuschen wählen. Erwartet: Warnung, abgeschnittene Darstellung, kein Absturz.
