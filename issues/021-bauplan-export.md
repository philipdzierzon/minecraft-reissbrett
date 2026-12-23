# 021: Bauplan-Export

**Meilenstein:** M2 Bonus · **Hängt ab von:** 020

## Ziel

Der Spieler stellt ein Reißbrett vor ein vorhandenes Gebäude, legt einen Bereich fest und speichert ihn als Bauplan.

## Aufgaben

1. Im Reißbrett-GUI ein Modus „Aufnehmen“ neben „Bauen“. Im Aufnahme-Modus zeigt das Reißbrett keinen Bauplan, sondern einen Auswahlquader hinter sich.
2. Auswahlquader: Standard 9 × 9 × 9, gleiche Lage wie eine Baustelle (hinter dem Reißbrett, mittig). Einstellbar im GUI: Breite, Höhe, Tiefe (1 bis Maximalgröße), Versatz in drei Achsen. Der Quader wird in der Welt als Linienrahmen mit eingefärbten Flächen gezeichnet und folgt den Eingaben sofort.
3. Zweiter Weg, die Auswahl zu setzen: Mit der Blaupause in der Hand im Aufnahme-Modus zwei Ecken anklicken (Linksklick erste Ecke, Rechtsklick zweite Ecke).
4. Optionen vor dem Speichern:
   - Name, Beschreibung, Autor (vorbelegt mit dem Spielernamen).
   - „Boden mit aufnehmen“: legt `ground_level` fest (unterste Schicht im Boden oder nicht).
   - „Natürliches Gelände weglassen“: lässt Blöcke aus dem Tag `reissbrett:export_ignored` weg (Standard: Gras, Erde, Stein, Sand, Wasser, Pflanzen). Standard aus.
   - „Automatisch auf Inhalt zuschneiden“: verkleinert den Quader auf die äußersten Blöcke. Standard an.
5. `BlueprintExporter` auf dem Server:
   - Liest die Blöcke, lässt Luft weg, dreht so zurück, dass `front` gleich `south` ist und zum Reißbrett zeigt.
   - Schreibt in die Palette nur die Eigenschaften, die der Spieler beeinflusst. Dafür eine Liste der „bedeutsamen Eigenschaften“ (`facing`, `axis`, `half`, `type` bei Stufen, `open`, `hinge`, `lit`, `rotation`, `part`, `attachment`, `face`), alles andere weglassen.
   - Eine Phase „Gesamt“. Phasen lassen sich später in der Datei von Hand aufteilen.
   - Speichert nach `config/reissbrett/blueprints/<name>.json`. Der Dateiname entsteht aus dem Namen (Kleinbuchstaben, Umlaute umschreiben, Sonderzeichen zu `_`). Existiert die Datei, Rückfrage zum Überschreiben.
   - Lädt die Baupläne neu und synchronisiert, sodass der neue Bauplan sofort wählbar ist.
6. Inhalte von Kisten, Schildertexte und andere Block-Entity-Daten werden nicht exportiert. Wesen werden nicht exportiert.
7. Rechte: Export nur für Spieler mit Berechtigungsstufe 2 oder im Einzelspieler, einstellbar in der Server-Konfiguration (`export_permission`: `everyone`, `operators`, `nobody`).
8. Einfache Phasen-Zuordnung beim Export (optional, wenn der Aufwand klein bleibt): „Phasen nach Höhe“ teilt in „Fundament“ (unter `ground_level`), „Erdgeschoss“ und „Darüber“.
9. Dokumentation `docs/bauplaene-erstellen.md`: Export, Datei von Hand in Phasen aufteilen, Schichtnamen ergänzen, als Datapack weitergeben.

## Technische Hinweise

- Schreiben mit `BlueprintWriter` aus Issue 002. Die geschriebene Datei muss vom Parser ohne Warnung gelesen werden.
- Dateinamen streng prüfen, damit kein Pfad außerhalb des Config-Ordners entsteht.
- Der Lesevorgang läuft auf dem Server-Thread, die Maximalgröße begrenzt die Dauer.

## Nicht Teil dieses Issues

Phasen-Editor im Spiel, Export in Fremdformate, Hochladen oder Teilen.

## Akzeptanzkriterien

- [ ] Ein nach Bauplan gebautes Blockhäuschen lässt sich exportieren. Wählt man den Export an einem zweiten Reißbrett und setzt alle Blöcke, meldet der Abgleich 100 Prozent.
- [ ] Der Export aus allen vier Blickrichtungen ergibt denselben Bauplan.
- [ ] Ein Name wie `../../test` erzeugt keine Datei außerhalb des Ordners.

## Automatische Tests

- GameTest: Blockhäuschen per Code setzen, exportieren, Ergebnis mit dem Original vergleichen (gleiche Positionen, gleiche Blöcke, gleiche genannte Eigenschaften, abgesehen von der Phasenzuordnung).
- GameTest: dasselbe aus den drei anderen Richtungen.
- Unit-Tests: Dateiname aus Name, Zuschneiden auf Inhalt, Filter für natürliches Gelände.

## Manueller Test

1. Ein kleines eigenes Gebäude bauen (oder das fertige Blockhäuschen nehmen), Reißbrett davorstellen.
2. Modus „Aufnehmen“. Erwartet: Auswahlquader hinter dem Reißbrett.
3. Größe und Versatz so einstellen, dass das Gebäude ganz im Quader liegt. Erwartet: Der Rahmen folgt sofort.
4. Namen „Mein Testhaus“ eingeben, speichern. Erwartet: Meldung mit Dateiname und Blockzahl.
5. Zweites Reißbrett an anderer Stelle, „Mein Testhaus“ wählen. Erwartet: Das Gebäude erscheint als Ghost-Gebäude mit der Seite zum Reißbrett, die beim Export zum Reißbrett zeigte.
6. Datei in `config/reissbrett/blueprints/` öffnen. Erwartet: gut lesbares JSON nach Spezifikation.
