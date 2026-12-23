# Testprotokoll

Manuelle Tests im Spiel. Neue Schritte stehen auf „offen, wartet auf Test im Spiel“, bis ein Mensch sie geprüft hat. Danach kommen Ergebnis und Datum dazu.

| Issue | Schritt | Ergebnis | Datum |
|---|---|---|---|
| 001 | `./gradlew runClient` ausführen, im Hauptmenü auf „Mods“ klicken. Erwartet: „Reißbrett“ steht mit Version 0.1.0 in der Liste. | offen, wartet auf Test im Spiel | |
| 003 | Welt im Kreativmodus mit aktivierten Cheats starten, `/reissbrett list` eingeben. Erwartet: eine Zeile „Steinwürfel, reissbrett:stone_cube, 3 × 3 × 3, 27 Blöcke“. | offen, wartet auf Test im Spiel | |
| 003 | `docs/blueprints/kleines_blockhaeuschen.json` nach `run/config/reissbrett/blueprints/` kopieren, `/reissbrett reload` eingeben, dann `/reissbrett list`. Erwartet: zusätzlich „Kleines Blockhäuschen, local:kleines_blockhaeuschen, 9 × 9 × 14, 329 Blöcke“. | offen, wartet auf Test im Spiel | |
| 004 | Überlebenswelt mit aktivierten Cheats: zwei Papier, zwei Bretter, zwei Stöcke in die Werkbank legen (Papier oben, Bretter Mitte, Stöcke unten). Erwartet: ein Reißbrett als Ergebnis. | offen, wartet auf Test im Spiel | |
| 004 | Reißbrett aus allen vier Richtungen setzen. Erwartet: Die schräge Platte zeigt immer zu dir, keine fehlenden Texturen, auch nicht in Hand und Inventar. | offen, wartet auf Test im Spiel | |
| 004 | Rechtsklick auf ein neues Reißbrett. Erwartet: Das Fenster aus Issue 005 geht auf, kein Bauplan ist markiert, der Chat bleibt leer. (Angepasst mit Issue 005, vorher Chat-Meldung.) | offen, wartet auf Test im Spiel | |
| 004 | `/reissbrett set <Position des Reißbretts> reissbrett:stone_cube` eingeben (die Position schlägt das Spiel beim Anvisieren vor), dann Rechtsklick. Erwartet: Im Fenster ist „Steinwürfel“ mit einem grünen Haken als gewählt markiert. (Angepasst mit Issue 005.) | offen, wartet auf Test im Spiel | |
| 004 | Welt verlassen, neu laden, Rechtsklick. Erwartet: „Steinwürfel“ ist weiter als gewählt markiert. (Angepasst mit Issue 005.) | offen, wartet auf Test im Spiel | |
| 004 | Reißbrett im Überlebensmodus mit der Axt abbauen. Erwartet: geht schneller als mit der Hand, das Reißbrett fällt heraus und lässt sich aufheben. | offen, wartet auf Test im Spiel | |
| 004 | Kreativ-Inventar, Tab „Funktionsblöcke“ öffnen. Erwartet: Das Reißbrett ist enthalten. | offen, wartet auf Test im Spiel | |
| 005 | Reißbrett setzen, Rechtsklick. Erwartet: Fenster mit „Steinwürfel“ in der Liste (und „Kleines Blockhäuschen“, falls aus Issue 003 noch im Config-Ordner). | offen, wartet auf Test im Spiel | |
| 005 | „Steinwürfel“ anklicken. Erwartet: rechts „3 × 3 × 3, 27 Blöcke“ und unter „Material“ die Zeile „Stein“ mit der Anzahl 27. | offen, wartet auf Test im Spiel | |
| 005 | „Bauplan wählen“ klicken, Fenster schließen und wieder öffnen. Erwartet: „Steinwürfel“ ist als gewählt markiert (grüner Haken, rechts „Am Reißbrett gewählt“). | offen, wartet auf Test im Spiel | |
| 005 | GUI-Größe in den Videoeinstellungen nacheinander auf 2, 3, 4 und „Auto“ stellen, jeweils das Fenster öffnen. Erwartet: nichts überlappt, nichts ragt aus dem Bild. | offen, wartet auf Test im Spiel | |
| 005 | „Auswahl aufheben“ klicken. Erwartet: kein Bauplan mehr markiert. | offen, wartet auf Test im Spiel | |
| 005 | Tastatur: ins Suchfeld „stein“ tippen, Pfeil nach unten, Enter. Erwartet: „Steinwürfel“ wird gewählt. Escape schließt das Fenster. | offen, wartet auf Test im Spiel | |
| 005 | Einen Bauplan aus dem Config-Ordner wählen, seine Datei beschädigen (zum Beispiel die letzte Klammer löschen), `/reissbrett reload`, Fenster öffnen. Erwartet: Bauplan noch da, in der Liste „Kaputt, alter Stand“, rechts der Hinweis auf die kaputte Datei und den alten Stand. Dasselbe mit `/reload`. | offen, wartet auf Test im Spiel | |
| 005 | Danach die Welt verlassen und neu laden, Fenster öffnen. Erwartet: Oben in der Liste steht die ID des Bauplans mit „Datei kaputt“, rechts der Hinweis, dass es keine ältere Fassung mehr gibt. | offen, wartet auf Test im Spiel | |
| 005 | Die Datei reparieren, `/reissbrett reload`, Fenster öffnen. Erwartet: Der Bauplan ist wieder normal da und noch gewählt, der Hinweis ist weg. | offen, wartet auf Test im Spiel | |
| 005 | Eine neue, fehlerhafte Datei `kaputt.json` in den Config-Ordner legen, `/reissbrett reload`, Fenster öffnen. Erwartet: `local:kaputt` steht am Ende der Liste mit „Datei kaputt“ und lässt sich nicht wählen. | offen, wartet auf Test im Spiel | |
| 006 | Flache Kreativwelt. Reißbrett setzen, „Steinwürfel“ wählen. Erwartet: Hinter dem Reißbrett, mit einem Block Abstand, steht ein halbtransparenter Steinwürfel 3 × 3 × 3, mittig zum Reißbrett, unterste Schicht auf Höhe des Reißbretts. | offen, wartet auf Test im Spiel | |
| 006 | Um den Würfel herumgehen und hineinfliegen. Erwartet: kein Flackern, die Steintextur ist erkennbar, man sieht hindurch. Hinweis: Wer ganz im Würfel steht, sieht seine Wände nicht, weil nur Außenflächen gezeichnet werden. | offen, wartet auf Test im Spiel | |
| 006 | Einen Steinblock an eine Ecke des Ghost-Würfels setzen. Erwartet: Dort steht jetzt der echte Block ohne Schleier. | offen, wartet auf Test im Spiel | |
| 006 | Den Block wieder abbauen. Erwartet: Der Ghost-Block kommt zurück, spätestens nach einer Viertelsekunde. | offen, wartet auf Test im Spiel | |
| 006 | `/time set midnight` eingeben. Erwartet: Der Würfel ist weiter gut sichtbar. | offen, wartet auf Test im Spiel | |
| 006 | Reißbrett in alle vier Richtungen neu setzen und jeweils „Steinwürfel“ wählen. Erwartet: Der Würfel steht immer hinter dem Reißbrett. | offen, wartet auf Test im Spiel | |
| 006 | Am Reißbrett „Auswahl aufheben“ klicken. Erwartet: Der Würfel verschwindet sofort. Danach wieder „Steinwürfel“ wählen. | offen, wartet auf Test im Spiel | |
| 006 | Reißbrett abbauen. Erwartet: Der Würfel verschwindet sofort. | offen, wartet auf Test im Spiel | |
| 006 | „Kleines Blockhäuschen“ wählen (Datei wie in Issue 003 in den Config-Ordner legen). Erwartet: Das Haus erscheint halbtransparent, die Blöcke sind richtig gedreht. Die beiden Truhen auf der Galerie sind hellgraue Würfel, das ändert erst Issue 015. | offen, wartet auf Test im Spiel | |
| 006 | Im laufenden Spiel in `run/config/reissbrett-client.toml` nacheinander `alpha`, `view_distance` und `show` ändern und speichern. Erwartet: Durchsichtigkeit, Sichtweite und Anzeige ändern sich nach wenigen Sekunden. | offen, wartet auf Test im Spiel | |
