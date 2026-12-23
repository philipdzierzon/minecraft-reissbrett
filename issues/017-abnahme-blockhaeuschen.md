# 017: Haltepunkt: Abnahme Blockhäuschen

**Meilenstein:** M1 Blockhäuschen · **Hängt ab von:** 016

## Ziel

Das Blockhäuschen wird im Überlebensmodus einmal vollständig nach Bauplan gebaut. Danach steht fest, ob die Kernfunktionen tragen, bevor die Bonus-Funktionen dazukommen.

## Aufgaben für Claude Code

1. Akzeptanzkriterien der Issues 010 bis 016 prüfen, offene Punkte schließen.
2. `./gradlew clean build runGameTestServer` ausführen, Ergebnis dokumentieren.
3. `docs/testprotokoll.md` um den Abschnitt „Abnahme Blockhäuschen“ ergänzen.
4. `docs/anleitung.md` schreiben: kurze Spieleranleitung mit Reißbrett, Blaupause, Ansichten, Farben, Tasten.
5. Version auf `0.2.0` setzen, Jar bauen.
6. **Anhalten** und auf Rückmeldung warten.

## Manueller Test: das Haus bauen

Neue Welt, Überlebensmodus. Material darf per `/give` beschafft werden, gebaut wird von Hand.

1. Reißbrett herstellen, an einer leicht unebenen Stelle aufstellen, Blockhäuschen wählen.
2. Platzierung so anpassen, dass möglichst wenig abzutragen ist. Notieren: War die Anzeige „Blöcke abtragen“ hilfreich?
3. Blaupause nehmen. Im Modus „Phase“ nacheinander bauen: Fundament, Wände und Giebel, Innenausbau und Kamin, Dach und Vordach, Vorgarten.
4. Dabei mindestens einmal in den Modus „Schicht“ wechseln und eine Schicht über alle Phasen hinweg prüfen.
5. Absichtlich Fehler einbauen und prüfen, ob sie auffallen: eine Treppe falsch herum, ein Stamm senkrecht statt liegend, Bruchstein statt Steinziegel, eine Falltür an der falschen Seite, ein Block mitten im Wohnraum.
6. Die Spalte „fehlt“ im Reißbrett zwischendurch mit dem eigenen Inventar vergleichen.
7. Erwartet am Ende: Fortschritt 100 Prozent, keine Ghost-Blöcke, keine Markierung. Das Haus sieht aus wie die Vorlage.
8. Welt mehrfach neu laden, zwischendurch weit weggehen und zurückkommen.

## Fragen an den Menschen

1. Welche Blöcke waren schwer richtig zu setzen, trotz Anzeige?
2. Hat der Fadenkreuz-Hinweis gereicht, um Treppen und Falltüren richtig zu drehen?
3. War die Reihenfolge der Phasen sinnvoll?
4. Gab es Stellen, an denen Ghost-Blöcke die Sicht auf das Bauteil verdeckt haben, das gerade gesetzt werden sollte?
5. Wie war die Bildrate?
6. Welche Bonus-Funktion ist dir am wichtigsten? Die Reihenfolge der Issues 018 bis 026 lässt sich danach ändern, mit zwei Einschränkungen: 020 baut auf 019 auf, und die Baumeister (023 bis 026) bauen auf 018 auf.

## Akzeptanzkriterien

- [ ] Build und GameTests sind grün.
- [ ] Das Haus wurde vollständig nach Bauplan gebaut, das Protokoll ist ausgefüllt.
- [ ] Die Rückmeldung ist in die folgenden Issues eingearbeitet.
