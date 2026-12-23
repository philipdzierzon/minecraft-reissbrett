# 008: Blaupause-Item

**Meilenstein:** M0 PoC · **Hängt ab von:** 007

## Ziel

Das Reißbrett gibt dem Spieler eine Blaupause. Mit ihr blendet er auf der Baustelle die Ghost-Blöcke ein und aus und wechselt zwischen Gesamtansicht und Schichtansicht.

## Aufgaben

1. Item `reissbrett:blueprint`, nicht stapelbar. Daten als Data Components (eigene Komponententypen, persistent und netzwerksynchron):
   - `site_ref`: Dimension und Position des Reißbretts, dazu die Bauplan-ID zum Zeitpunkt der Entnahme.
   - `view`: `mode` (`ALL`, `LAYER`, später `PHASE`), `layer`, `phase`, `visible`.
2. Im Reißbrett-GUI ein Knopf „Blaupause nehmen“, aktiv sobald ein Bauplan gewählt ist. `TakeBlueprintPayload` an den Server, der prüft wie in Issue 005 und legt das Item ins Inventar (oder lässt es fallen, wenn das Inventar voll ist).
3. Tooltip des Items: Name des Bauplans, Position des Reißbretts, aktuelle Ansicht. Ungebundene Blaupause (aus dem Kreativ-Tab): „Nicht gebunden. Am Reißbrett entnehmen.“
4. Bedienung mit der Blaupause in der Haupt- oder Nebenhand, wenn der Spieler innerhalb der Baustelle steht (Grenzen plus 8 Blöcke Rand):
   - Rechtsklick in die Luft: Ghost-Blöcke ein oder aus.
   - Schleichen und Rechtsklick: Ansicht wechseln, Gesamt und Schicht.
   - Schleichen und Mausrad: Schicht hoch oder runter (nur in der Schichtansicht, das Rad wechselt dann nicht den Hotbar-Slot).
   Jede Aktion zeigt kurz einen Text über der Hotbar, zum Beispiel „Schicht 2 von 3“.
   Außerhalb der Baustelle: Text „Du bist nicht auf der Baustelle“.
5. Änderungen der Ansicht laufen über `UpdateViewPayload` an den Server, der die Komponente auf dem Item setzt (Werte auf gültige Bereiche begrenzen).
6. `ViewFilter` im Paket `site`, reine Logik: entscheidet für jede Position, ob sie in der aktuellen Ansicht gezeigt wird.
   - `ALL`: alles.
   - `LAYER`: nur Soll-Blöcke der aktuellen Schicht. Abweichungen (`WRONG_BLOCK`, `WRONG_STATE`) in Schichten darunter bleiben sichtbar, Schichten darüber sind ausgeblendet.
7. `GhostScene` berücksichtigt die Ansicht: Hat der Spieler eine an diese Baustelle gebundene Blaupause im Inventar, gilt deren Ansicht (bei mehreren die in der Hand, sonst die erste). Ohne Blaupause gilt `ALL`, sichtbar (Annahme A6).

## Technische Hinweise

- Mausrad über `InputEvent.MouseScrollingEvent` abfangen und das Event abbrechen, wenn die Bedingungen erfüllt sind.
- Die Tasten in diesem Issue sind vorläufig. Issue 011 ergänzt ein Auswahlfenster und frei belegbare Tasten.

## Nicht Teil dieses Issues

Phasenansicht, Auswahlfenster der Blaupause, HUD, Verhalten bei abgebautem Reißbrett (Issue 016).

## Akzeptanzkriterien

- [ ] Die Blaupause lässt sich nur mit gewähltem Bauplan entnehmen.
- [ ] Ein- und Ausblenden, Ansichtswechsel und Schichtwechsel funktionieren und bleiben nach dem Neuladen der Welt erhalten.
- [ ] Zwei Blaupausen desselben Reißbretts können unterschiedliche Schichten zeigen.

## Automatische Tests

- Unit-Tests für `ViewFilter`: Gesamt zeigt 27, Schicht 0 zeigt 9, Schicht 2 zeigt 9. Ein falscher Block in Schicht 0 bleibt in Schichtansicht 1 sichtbar.
- GameTest: `TakeBlueprintPayload` ohne gewählten Bauplan gibt kein Item. `UpdateViewPayload` mit Schicht 99 wird auf die oberste Schicht begrenzt.

## Manueller Test

1. Reißbrett setzen, Steinwürfel wählen, „Blaupause nehmen“ klicken.
2. Erwartet: eine Blaupause im Inventar, Tooltip nennt „Steinwürfel“.
3. Blaupause in die Hand, neben den Würfel stellen, Rechtsklick in die Luft. Erwartet: Würfel verschwindet, Text „Bauplan ausgeblendet“. Noch einmal: Würfel ist zurück.
4. Schleichen und Rechtsklick. Erwartet: Nur die unterste Schicht (9 Blöcke) ist sichtbar, Text „Schicht 1 von 3“.
5. Schleichen und Mausrad nach oben. Erwartet: Schicht 2, dann 3, der Hotbar-Slot wechselt nicht.
6. Die unterste Schicht vollständig mit Stein bauen, einen Block davon mit Bruchstein. Auf Schicht 2 wechseln. Erwartet: Schicht 2 als Ghost-Blöcke, der Bruchstein in Schicht 1 weiter rot.
7. 30 Blöcke weggehen, Rechtsklick. Erwartet: Text „Du bist nicht auf der Baustelle“, nichts ändert sich.
8. Welt neu laden. Erwartet: Die Blaupause zeigt noch dieselbe Schicht.
