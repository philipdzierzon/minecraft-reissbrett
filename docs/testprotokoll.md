# Testprotokoll

Manuelle Tests im Spiel. Neue Schritte stehen auf „offen, wartet auf Test im Spiel“, bis ein Mensch sie geprüft hat. Danach kommen Ergebnis und Datum dazu.

| Issue | Schritt | Ergebnis | Datum |
|---|---|---|---|
| 001 | `./gradlew runClient` ausführen, im Hauptmenü auf „Mods“ klicken. Erwartet: „Reißbrett“ steht mit Version 0.1.0 in der Liste. | offen, wartet auf Test im Spiel | |
| 003 | Welt im Kreativmodus mit aktivierten Cheats starten, `/reissbrett list` eingeben. Erwartet: eine Zeile „Steinwürfel, reissbrett:stone_cube, 3 × 3 × 3, 27 Blöcke“. | offen, wartet auf Test im Spiel | |
| 003 | `docs/blueprints/kleines_blockhaeuschen.json` nach `run/config/reissbrett/blueprints/` kopieren, `/reissbrett reload` eingeben, dann `/reissbrett list`. Erwartet: zusätzlich „Kleines Blockhäuschen, local:kleines_blockhaeuschen, 9 × 9 × 14, 329 Blöcke“. | offen, wartet auf Test im Spiel | |
