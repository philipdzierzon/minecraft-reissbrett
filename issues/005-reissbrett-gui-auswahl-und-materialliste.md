# 005: Reißbrett-GUI: Auswahl und Materialliste

**Meilenstein:** M0 PoC · **Hängt ab von:** 004

## Ziel

Rechtsklick auf das Reißbrett öffnet ein Fenster. Der Spieler sieht die Liste der Baupläne, wählt einen aus und bekommt dessen Materialliste angezeigt.

## Aufgaben

1. `DraftingTableScreen` im Paket `client.gui`, ein einfacher `Screen` ohne Container-Menü (das Fenster hat keine Item-Slots). Geöffnet auf dem Client beim Rechtsklick, mit der Position des Reißbretts.
2. Aufbau, zwei Spalten:
   - Links: scrollbare Liste aller Baupläne aus dem `ClientBlueprintCache` mit Name und Größe. Suchfeld darüber. Der aktuell gewählte Bauplan ist markiert.
   - Rechts: Name, Beschreibung, Autor, Größe, Blockzahl des markierten Bauplans. Darunter die Materialliste: Item-Symbol, Name, Anzahl, zusätzlich in Stacks (zum Beispiel „80 = 1 Stack + 16“). Sortiert nach Anzahl absteigend. Optionale Materialien in einem eigenen Abschnitt.
   - Unten: Knöpfe „Bauplan wählen“, „Auswahl aufheben“, „Schließen“.
3. `SelectBlueprintPayload` (Client an Server): Position des Reißbretts, Bauplan-ID oder leer. Der Server prüft: Spieler ist höchstens 8 Blöcke entfernt, an der Position steht ein Reißbrett, die ID existiert. Dann speichert er die Auswahl in der Block-Entity.
4. Nach der Bestätigung durch den Server (Update der Block-Entity) zeigt das Fenster die neue Auswahl.
5. Tastatur: Pfeiltasten in der Liste, Enter wählt, Escape schließt.
6. Den Chat-Text aus Issue 004 beim Rechtsklick entfernen.

## Technische Hinweise

- Liste mit `ObjectSelectionList` oder einem eigenen scrollbaren Widget.
- Layout an die Fenstergröße anpassen, getestet mit GUI-Größe 2, 3 und „Auto“.
- Alle Texte über Sprachdateien.

## Nicht Teil dieses Issues

3D-Vorschau, Phasen, Fortschritt, Blaupause entnehmen, Platzierung ändern.

## Akzeptanzkriterien

- [ ] Auswahl und Aufheben der Auswahl funktionieren und überstehen einen Neustart der Welt.
- [ ] Eine manipulierte Nachricht mit unbekannter ID oder zu großer Entfernung ändert nichts.
- [ ] Die Materialliste stimmt mit `MaterialList` überein.

## Automatische Tests

- GameTest: Der Server-Handler von `SelectBlueprintPayload` setzt eine gültige ID, lehnt eine unbekannte ID ab und lehnt einen zu weit entfernten Spieler ab.

## Manueller Test

1. Reißbrett setzen, Rechtsklick.
2. Erwartet: Fenster mit „Steinwürfel“ in der Liste (und „Kleines Blockhäuschen“, falls aus Issue 003 noch im Config-Ordner).
3. „Steinwürfel“ anklicken. Erwartet: rechts „3 × 3 × 3, 27 Blöcke“ und die Zeile „Stein, 27“.
4. „Bauplan wählen“ klicken, Fenster schließen und wieder öffnen. Erwartet: „Steinwürfel“ ist als gewählt markiert.
5. GUI-Größe in den Videoeinstellungen auf 2 und auf 4 stellen. Erwartet: nichts überlappt, nichts ragt aus dem Bild.
6. „Auswahl aufheben“ klicken. Erwartet: kein Bauplan mehr markiert.
