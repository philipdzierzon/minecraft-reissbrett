# Testprotokoll

Manuelle Tests im Spiel. Neue Schritte stehen auf „offen, wartet auf Test im Spiel“, bis ein Mensch sie geprüft hat. Danach kommen Ergebnis und Datum dazu.

| Issue | Schritt | Ergebnis | Datum |
|---|---|---|---|
| 001 | `./gradlew runClient` ausführen, im Hauptmenü auf „Mods“ klicken. Erwartet: „Reißbrett“ steht mit Version 0.1.0 in der Liste. | offen, wartet auf Test im Spiel | |
| 003 | Welt im Kreativmodus mit aktivierten Cheats starten, `/reissbrett list` eingeben. Erwartet: eine Zeile „Steinwürfel, reissbrett:stone_cube, 3 × 3 × 3, 27 Blöcke“. | offen, wartet auf Test im Spiel | |
| 003 | `docs/blueprints/kleines_blockhaeuschen.json` nach `run/config/reissbrett/blueprints/` kopieren, `/reissbrett reload` eingeben, dann `/reissbrett list`. Erwartet: zusätzlich „Kleines Blockhäuschen, local:kleines_blockhaeuschen, 9 × 9 × 14, 329 Blöcke“. | offen, wartet auf Test im Spiel | |
| 004 | Überlebenswelt mit aktivierten Cheats: zwei Papier, zwei Bretter, zwei Stöcke in die Werkbank legen (Papier oben, Bretter Mitte, Stöcke unten). Erwartet: ein Reißbrett als Ergebnis. | offen, wartet auf Test im Spiel | |
| 004 | Reißbrett aus allen vier Richtungen setzen. Erwartet: Die schräge Platte zeigt immer zu dir, keine fehlenden Texturen, auch nicht in Hand und Inventar. | offen, wartet auf Test im Spiel | |
| 004 | Rechtsklick auf ein neues Reißbrett. Erwartet: Chat zeigt „Kein Bauplan gewählt“. | offen, wartet auf Test im Spiel | |
| 004 | `/reissbrett set <Position des Reißbretts> reissbrett:stone_cube` eingeben (die Position schlägt das Spiel beim Anvisieren vor), dann Rechtsklick. Erwartet: Chat zeigt „Gewählter Bauplan: Steinwürfel“. | offen, wartet auf Test im Spiel | |
| 004 | Welt verlassen, neu laden, Rechtsklick. Erwartet: gleiche Meldung. | offen, wartet auf Test im Spiel | |
| 004 | Reißbrett im Überlebensmodus mit der Axt abbauen. Erwartet: geht schneller als mit der Hand, das Reißbrett fällt heraus und lässt sich aufheben. | offen, wartet auf Test im Spiel | |
| 004 | Kreativ-Inventar, Tab „Funktionsblöcke“ öffnen. Erwartet: Das Reißbrett ist enthalten. | offen, wartet auf Test im Spiel | |
