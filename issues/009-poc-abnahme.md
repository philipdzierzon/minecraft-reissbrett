# 009: Haltepunkt: PoC-Abnahme

**Meilenstein:** M0 PoC · **Hängt ab von:** 008

## Ziel

Der PoC ist als Jar baubar und wird im Spiel von einem Menschen durchgetestet. Die Rückmeldung zur Bedienung fließt in die Issues ab 010 ein.

## Aufgaben für Claude Code

1. Alle Akzeptanzkriterien der Issues 001 bis 008 noch einmal prüfen und offene Punkte schließen.
2. `./gradlew clean build runGameTestServer` ausführen, Ergebnis dokumentieren.
3. `docs/testprotokoll.md` um den Abschnitt „PoC-Abnahme“ mit den Schritten unten ergänzen, jeweils mit leerem Feld für das Ergebnis.
4. `docs/poc-feedback.md` anlegen mit den Fragen unten.
5. Version auf `0.1.0-poc` setzen, Jar bauen, Pfad des Jars nennen.
6. **Anhalten.** Erst nach Rückmeldung mit Issue 010 beginnen. Änderungswünsche aus der Rückmeldung zuerst als Liste zusammenfassen und bestätigen lassen, dann in den betroffenen Issues vermerken.

## Manueller Test: vollständiger Durchlauf im Überlebensmodus

Neue Welt, Überlebensmodus, Cheats an (für die Vorbereitung).

1. Mit `/give @s minecraft:paper 2`, `oak_planks 2`, `stick 2` und `stone 27` Material holen, dazu `cobblestone 3`.
2. Reißbrett herstellen und auf eine halbwegs ebene Fläche setzen.
3. Rechtsklick, „Steinwürfel“ wählen. Erwartet: Materialliste „Stein, 27“, der Ghost-Würfel erscheint hinter dem Reißbrett.
4. Prüfen, ob Gelände im Weg ist. Erwartet: Erde oder Stein an Soll-Positionen ist rot markiert.
5. Die Fläche planieren. Erwartet: Die roten Markierungen verschwinden Block für Block.
6. Blaupause nehmen, Schichtansicht einschalten.
7. Schicht 1 bauen, dabei absichtlich einen Bruchstein setzen. Erwartet: Der Bruchstein ist rot.
8. Bruchstein ersetzen, Schicht 2 und 3 bauen.
9. Erwartet am Ende: kein Ghost-Block und keine Markierung mehr, in allen Ansichten.
10. Ghost-Blöcke aus- und wieder einblenden, Welt neu laden, Reißbrett abbauen. Erwartet: Zustand bleibt erhalten, beim Abbau verschwindet alles.

## Fragen für `docs/poc-feedback.md`

1. Sind die Ghost-Blöcke gut erkennbar? Zu durchsichtig, zu kräftig?
2. Sind Rot, Orange und Violett verständlich, ohne dass man es erklärt bekommt?
3. Stören die überlagerten Markierungen beim Abbauen falscher Blöcke?
4. Passt die Position hinter dem Reißbrett, oder soll das Gebäude woanders stehen (zum Beispiel direkt angrenzend, oder vor dem Reißbrett)?
5. Ist die Bedienung der Blaupause (Rechtsklick, Schleichen, Mausrad) eingängig?
6. Soll in der Schichtansicht die nächste Schicht schon schwach angedeutet werden?
7. Was hat gefehlt, um ohne Nachdenken bauen zu können?

## Akzeptanzkriterien

- [ ] Build und GameTests sind grün.
- [ ] Das Testprotokoll und die Feedback-Datei liegen im Repository.
- [ ] Die Rückmeldung des Menschen liegt vor und ist in die Issues eingearbeitet.
