# 025: Baumeister: Gerüste

**Meilenstein:** M3 Baumeister · **Hängt ab von:** 024

## Ziel

Der Baumeister erreicht auch hohe Stellen. Er baut sich selbstständig Gerüste aus Erdblöcken und Leitern, arbeitet von dort und räumt sie wieder ab.

Dieses Issue ist das technisch riskanteste im Plan. Deshalb in zwei Schritten bauen und nach Schritt A einen Zwischenstand zeigen.

## Schritt A: Erdsäulen

1. `ScaffoldPlanner` im Paket `site`, reine Logik. Eingabe: Zielposition, Bauplan, Welt (als `BlockGetter`), bestehende Gerüste. Ausgabe: ein Gerüstplan (Liste von Positionen mit Block) und der Standplatz darauf, oder „nicht möglich“.
2. Regeln für Gerüstpositionen:
   - Bevorzugt Zellen, die im Bauplan leer sind und außerhalb des Gebäudes liegen (von außen an die Wand).
   - Erlaubt sind auch leere Zellen im Inneren und ein Rand von 2 Blöcken um die Baustelle.
   - Nie auf einer Soll-Position, die noch gesetzt werden muss, außer es geht nicht anders. Dann muss das Gerüst dort vor dem Setzen wieder weg, und der Plan vermerkt das.
   - Das Gerüst braucht festen Grund: Boden oder bereits gebaute Blöcke.
3. Form in Schritt A: eine Säule aus Erde, auf der der Baumeister steht. Er baut sie unter sich hoch (Block unter die eigenen Füße setzen und dabei einen Block steigen) und baut sie von oben ab, um herunterzukommen.
4. Von einem Standplatz aus erledigt er alle Aufträge in Reichweite, bevor er umzieht. `BuildPlanner` bekommt dafür die Option „nur Aufträge in Reichweite von Standplatz x“.
5. Buchführung: Das Reißbrett speichert alle Gerüstblöcke (Position, Block). Der Abgleich kennt dafür den neuen Status `SCAFFOLD`: kein Hindernis, eigene dezente Darstellung (grauer Umriss), zählt nicht als falscher Block.
6. Abbau: Ein Gerüst wird abgebaut, wenn von ihm aus nichts mehr zu tun ist oder wenn es einer Soll-Position im Weg steht, die als Nächstes dran ist. Am Ende des Bauplans, beim Entlassen und beim Abbau des Reißbretts werden alle Gerüste dieses Reißbretts entfernt. Abgebautes Gerüstmaterial geht zurück ins Lager.
7. Material: Gerüstblöcke kommen aus dem Lager, aus dem Item-Tag `reissbrett:scaffold_blocks` (Standard: Erde, grobe Erde, Bruchstein). Fehlt Gerüstmaterial: Zustand `WAITING_FOR_MATERIAL` mit der Meldung „Gerüstmaterial fehlt: n Erde“.
8. Gerüstbau kostet keine Energie (Annahme A23). Nur Blöcke des Bauplans zählen für die Nahrung.

## Schritt B: Leitern

9. Säulen ab 3 Blöcken Höhe bekommen eine Leiter an einer freien Seite, damit der Baumeister sie mehrfach benutzen kann, ohne sie jedes Mal ab- und aufzubauen. Leitern kommen aus dem Lager (`minecraft:ladder`). Ohne Leitern im Lager arbeitet er weiter wie in Schritt A.
10. Leitern an bereits gebauten Wänden des Gebäudes sind erlaubt, wenn die Zelle im Bauplan leer ist. Auch sie stehen in der Buchführung und werden wieder entfernt.
11. Klettern: Der Vanilla-Wegfinder plant keine Leitern ein. Lösung: eigene Bewegungsphase „Klettern“. Der Baumeister geht zum Fuß der Leiter, wird dann gesteuert nach oben bewegt und oben auf den Standplatz gesetzt. Herunter entsprechend. Ein eigener Wegfinder ist ausdrücklich nicht verlangt.
12. Bereits im Bauplan vorhandene Leitern und Treppen des Gebäudes nutzt er auf dieselbe Weise, sobald sie gebaut sind.

## Sicherheit

13. Er fällt nicht: Bewegung auf Säulen nur über die gesteuerten Phasen, kein freies Umherlaufen auf Gerüsten.
14. Er sperrt sich nicht ein: Vor dem Setzen eines Blocks prüfen, ob danach noch ein Weg oder ein Gerüstabbau nach unten möglich ist. Greift die Notlösung aus Issue 024 (Versetzen zum Reißbrett), werden seine Gerüste trotzdem über die Buchführung abgebaut.
15. Höchstgrenzen in der Server-Konfiguration: Gerüsthöhe 32, Gerüstblöcke je Reißbrett 256.
16. Spieler können Gerüstblöcke abbauen. Die Buchführung bemerkt das beim nächsten Abgleich und streicht den Eintrag. Steht der Baumeister darauf, steigt er ab oder wird zum Reißbrett versetzt.

## Technische Hinweise

- `ScaffoldPlanner` gegen feste kleine Testwelten prüfen, bevor die Entity ihn benutzt.
- Zwei Baumeister teilen sich Gerüste nicht. Jedes Gerüst hat einen Besitzer in der Buchführung.
- Das Dach des Blockhäuschens ist der Prüfstein: Dachreihen liegen schräg übereinander, die Standplätze wechseln oft.

## Nicht Teil dieses Issues

Vanilla-Gerüstblöcke (`minecraft:scaffolding`) als Material: als spätere Erweiterung in `docs/ideen.md` notieren. Brücken, Arbeiten über Wasser oder Lava.

## Akzeptanzkriterien

- [ ] Ein Baumeister baut den Steinwürfel vollständig.
- [ ] Ein Baumeister baut das Blockhäuschen vollständig, einschließlich Dach, First und Lagerfeuer auf dem Schornstein, sofern Material, Nahrung und Gerüstmaterial im Lager liegen.
- [ ] Nach Abschluss steht kein Gerüstblock mehr. Das Gerüstmaterial liegt wieder im Lager.
- [ ] In keinem Testlauf bleibt ein Baumeister dauerhaft auf einem Gerüst stehen oder eingesperrt.

## Automatische Tests

- Unit-Tests für `ScaffoldPlanner`: Säule von außen an eine Wand, Ziel in 6 Blöcken Höhe, kein fester Grund, Ausweichen auf Innenzelle, Gerüst auf späterer Soll-Position mit Abbauvermerk.
- GameTests (mit erhöhtem Tempo):
  - Turm 1 × 8 × 1 aus Stein: vollständig gebaut, kein Gerüstblock übrig, Erde zurück in der Kiste.
  - Wand 5 × 6 × 1: vollständig gebaut.
  - Steinwürfel: vollständig gebaut.
  - Blockhäuschen: vollständig gebaut, `SiteDiff` meldet alles `CORRECT` (langer Test, darf als „optional“ markiert sein, muss aber lokal und im nächtlichen Lauf grün sein).
  - Ohne Erde im Lager: Zustand `WAITING_FOR_MATERIAL` mit Gerüstmeldung.

## Manueller Test

1. Reißbrett mit Blockhäuschen, Lager mit dem gesamten Material, 40 Möhren (reicht für 360 Blöcke), 64 Erde und 16 Leitern. Einen Baumeister anwerben.
2. Zusehen, wie er die Wände hochzieht. Erwartet: Ab der dritten Schicht baut er Erdsäulen außen an der Wand, arbeitet von oben und baut sie wieder ab.
3. Beim Dach zusehen. Erwartet: Leitern an höheren Säulen, er klettert hoch und runter, ohne zu fallen.
4. Einen Gerüstblock unter ihm wegschlagen. Erwartet: Er kommt sicher herunter oder steht kurz darauf am Reißbrett.
5. Warten, bis das Haus fertig ist. Erwartet: Fortschritt 100 Prozent, kein Erdblock und keine fremde Leiter mehr am Haus, Erde und Leitern wieder in der Kiste.
6. Dasselbe mit zwei Baumeistern. Erwartet: schneller fertig, keine Blockade.
