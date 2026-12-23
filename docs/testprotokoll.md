# Testprotokoll

Manuelle Tests im Spiel. Neue Schritte stehen auf „offen, wartet auf Test im Spiel“, bis ein Mensch sie geprüft hat. Danach kommen Ergebnis und Datum dazu.

| Issue | Schritt | Ergebnis | Datum |
|---|---|---|---|
| 001 | `./gradlew runClient` ausführen, im Hauptmenü auf „Mods“ klicken. Erwartet: „Reißbrett“ steht mit Version 0.1.0-poc in der Liste. (Angepasst mit Issue 009, vorher 0.1.0.) | offen, wartet auf Test im Spiel | |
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
| 006 | Den Block wieder abbauen. Erwartet: Der Ghost-Block kommt zurück, spätestens nach einer halben Sekunde. (Angepasst mit Issue 007, vorher Viertelsekunde.) | offen, wartet auf Test im Spiel | |
| 006 | `/time set midnight` eingeben. Erwartet: Der Würfel ist weiter gut sichtbar. | offen, wartet auf Test im Spiel | |
| 006 | Reißbrett in alle vier Richtungen neu setzen und jeweils „Steinwürfel“ wählen. Erwartet: Der Würfel steht immer hinter dem Reißbrett. | offen, wartet auf Test im Spiel | |
| 006 | Am Reißbrett „Auswahl aufheben“ klicken. Erwartet: Der Würfel verschwindet sofort. Danach wieder „Steinwürfel“ wählen. | offen, wartet auf Test im Spiel | |
| 006 | Reißbrett abbauen. Erwartet: Der Würfel verschwindet sofort. | offen, wartet auf Test im Spiel | |
| 006 | „Kleines Blockhäuschen“ wählen (Datei wie in Issue 003 in den Config-Ordner legen). Erwartet: Das Haus erscheint halbtransparent, die Blöcke sind richtig gedreht. Die beiden Truhen auf der Galerie sind hellgraue Würfel, das ändert erst Issue 015. | offen, wartet auf Test im Spiel | |
| 006 | Im laufenden Spiel in `run/config/reissbrett-client.toml` nacheinander `alpha`, `view_distance` und `show` ändern und speichern. Erwartet: Durchsichtigkeit, Sichtweite und Anzeige ändern sich nach wenigen Sekunden. | offen, wartet auf Test im Spiel | |
| 007 | Flache Kreativwelt, Reißbrett setzen, „Steinwürfel“ wählen, einen Bruchsteinblock an eine Ghost-Position setzen. Erwartet: Spätestens nach einer halben Sekunde ist der Bruchstein rot überlagert, mit durchgezogenem rotem Rahmen, die Steintextur des Solls scheint durch. | offen, wartet auf Test im Spiel | |
| 007 | Den Bruchstein durch Stein ersetzen. Erwartet: keine Überlagerung mehr. | offen, wartet auf Test im Spiel | |
| 007 | Einen Erdhügel bauen, davor ein neues Reißbrett aufstellen, sodass der Würfel im Hügel steht, „Steinwürfel“ wählen. Erwartet: Erde an Soll-Positionen ist rot überlagert. | offen, wartet auf Test im Spiel | |
| 007 | `docs/blueprints/abgleich_test.json` nach `run/config/reissbrett/blueprints/` kopieren, `/reissbrett reload`, an einem neuen Reißbrett „Abgleich-Test“ wählen. Erwartet: zwei liegende Eichenstämme mit einem leeren Feld dazwischen, die Stämme liegen quer zur Blickrichtung. | offen, wartet auf Test im Spiel | |
| 007 | Dort an einer Soll-Position einen Eichenstamm falsch herum setzen und einen Erdblock ins leere Feld. Erwartet: Der Stamm ist orange mit gestricheltem Rahmen, die Erde violett mit einem Kreuz auf jeder Seite. | offen, wartet auf Test im Spiel | |
| 007 | Den Stamm richtig herum setzen (liegend, quer zur Blickrichtung) und die Erde durch Mohn auf Gras ersetzen. Erwartet: keine Überlagerung mehr. | offen, wartet auf Test im Spiel | |
| 007 | Rot, Orange und Violett auf Stein, Holz, Gras und Glas ansehen, aus der Nähe und aus etwa 50 Blöcken. Erwartet: Farben und Linienmuster klar unterscheidbar, kein Flackern beim Bewegen. | offen, wartet auf Test im Spiel | |
| 007 | In `run/config/reissbrett-client.toml` `show_obstructions = false` setzen und speichern. Erwartet: Nach wenigen Sekunden verschwindet Violett, Rot und Orange bleiben. | offen, wartet auf Test im Spiel | |
| 007 | In derselben Datei unter `[colors]` eine Farbe ändern, zum Beispiel `wrong_block = "#00FFFF"`. Erwartet: Fläche und Rahmen haben nach wenigen Sekunden die neue Farbe. | offen, wartet auf Test im Spiel | |
| 007 | „Kleines Blockhäuschen“ auf unebenem Gelände wählen. Erwartet: Auch in den Boden ragende Teile sind markiert, Rot an Soll-Positionen, Violett in leeren Feldern. Gras, Blumen und Schnee sind nicht markiert. Der Grasboden im Garten (Schicht 0) ist nicht markiert, die vier Felder des Trampelpfads sind orange. | offen, wartet auf Test im Spiel | |
| 007 | Mit der Schaufel die vier orangen Grasfelder vor dem Blockhäuschen zum Trampelpfad klopfen. Erwartet: Die Markierung verschwindet. | offen, wartet auf Test im Spiel | |
| 007 | Im Hauptmenü oder Pausenmenü „Mods“ öffnen, „Reißbrett“ wählen, „Konfiguration“ klicken. Deckkraft, eine Farbe und „Blöcke im Weg anzeigen“ ändern, zurück ins Spiel. Erwartet: Alle Texte sind deutsch, eine ungültige Farbe wird nicht angenommen, die Änderungen sind sofort zu sehen. | offen, wartet auf Test im Spiel | |
| 008 | Reißbrett setzen, „Steinwürfel“ wählen, „Blaupause nehmen“ klicken. Erwartet: eine Blaupause im Inventar, der Tooltip nennt „Steinwürfel“, die Position des Reißbretts und die Ansicht „Gesamtansicht“. | offen, wartet auf Test im Spiel | |
| 008 | Fenster eines Reißbretts ohne gewählten Bauplan öffnen. Erwartet: „Blaupause nehmen“ ist ausgegraut. | offen, wartet auf Test im Spiel | |
| 008 | Das Fenster bei GUI-Größe 2, 3, 4 und „Auto“ öffnen. Erwartet: Alle vier Knöpfe sind ganz lesbar, bei wenig Platz stehen sie in zwei Reihen. | offen, wartet auf Test im Spiel | |
| 008 | Blaupause in die Hand, neben den Würfel stellen, Rechtsklick in die Luft. Erwartet: Der Würfel verschwindet, Text „Bauplan ausgeblendet“. Noch einmal: Der Würfel ist zurück, Text „Bauplan eingeblendet“. Gedrückt halten schaltet nur einmal um. | offen, wartet auf Test im Spiel | |
| 008 | Schleichen und Rechtsklick. Erwartet: Nur die unterste Schicht (9 Blöcke) ist sichtbar, Text „Schicht 1 von 3“. | offen, wartet auf Test im Spiel | |
| 008 | Schleichen und Mausrad nach oben. Erwartet: Schicht 2, dann 3, der Hotbar-Slot wechselt nicht. | offen, wartet auf Test im Spiel | |
| 008 | Die unterste Schicht vollständig mit Stein bauen, einen Block davon mit Bruchstein. Auf Schicht 2 wechseln. Erwartet: Schicht 2 als Ghost-Blöcke, der Bruchstein in Schicht 1 weiter rot. | offen, wartet auf Test im Spiel | |
| 008 | „Abgleich-Test“ wie bei 007 wählen, eine neue Blaupause nehmen, Schichtansicht einschalten und einen Erdblock ins leere Feld setzen. Erwartet: Die Erde ist auch in der Schichtansicht violett mit Kreuz. | offen, wartet auf Test im Spiel | |
| 008 | 30 Blöcke weggehen, Rechtsklick. Erwartet: Text „Du bist nicht auf der Baustelle“, nichts ändert sich. | offen, wartet auf Test im Spiel | |
| 008 | Welt neu laden. Erwartet: Die Blaupause zeigt noch dieselbe Schicht. | offen, wartet auf Test im Spiel | |
| 008 | Eine zweite Blaupause desselben Reißbretts nehmen, dort eine andere Schicht einstellen, zwischen beiden wechseln. Erwartet: Sichtbar ist immer die Schicht der Blaupause in der Hand. | offen, wartet auf Test im Spiel | |
| 008 | Blaupause in die Nebenhand nehmen (Taste F), Schleichen und Mausrad. Erwartet: Die Schicht wechselt wie in der Haupthand. | offen, wartet auf Test im Spiel | |
| 008 | Blaupause aus dem Kreativ-Tab „Werkzeuge & Hilfsmittel“ nehmen. Erwartet: Tooltip und Rechtsklick zeigen „Nicht gebunden. Am Reißbrett entnehmen.“ | offen, wartet auf Test im Spiel | |

## PoC-Abnahme

Vollständiger Durchlauf im Überlebensmodus für [Issue 009](https://github.com/philipdzierzon/minecraft-reissbrett/issues/9), Version 0.1.0-poc. „Ergebnis“ und „Datum“ füllt der Mensch aus, der testet. Eindrücke zur Bedienung kommen in [`poc-feedback.md`](poc-feedback.md).

**Starten:** entweder `./gradlew runClient` im Repository oder das Jar `reissbrett-0.1.0-poc.jar` in den Ordner `mods` einer Installation mit Minecraft 1.21.1 und NeoForge 21.1.268 oder neuer legen.

**Welt:** neue Welt, Überlebensmodus, Cheats an (für die Vorbereitung).

| Nr. | Schritt | Erwartet | Ergebnis | Datum |
|---|---|---|---|---|
| 1 | Material holen: `/give @s minecraft:paper 2`, ebenso `oak_planks 2`, `stick 2`, `stone 27` und `cobblestone 3`. Zusätzlich `crafting_table`, `iron_shovel` und `iron_pickaxe`, denn das Rezept passt nicht ins 2 × 2-Feld des Inventars, und zum Planieren und Ersetzen hilft Werkzeug. | Alles liegt im Inventar. | | |
| 2 | Reißbrett an der Werkbank herstellen (Papier oben, Bretter Mitte, Stöcke unten) und auf eine halbwegs ebene Fläche setzen. | Das Reißbrett steht, die schräge Platte zeigt zu dir. | | |
| 3 | Rechtsklick auf das Reißbrett, „Steinwürfel“ anklicken, „Bauplan wählen“ klicken. | Rechts steht unter „Material“ die Zeile „Stein“ mit der Anzahl 27. Der Ghost-Würfel erscheint hinter dem Reißbrett, mit einem Block Abstand. | | |
| 4 | Prüfen, ob Gelände im Weg ist. Auf ganz flachem Boden vorher einen Erdblock an eine Ghost-Position setzen. | Erde, Grasblöcke und andere falsche Blöcke an Soll-Positionen sind rot markiert. Natürlicher Stein gilt als richtig gesetzt und ist nicht markiert. Gras und Blumen zählen als „fehlt“, dort ist der normale Ghost-Block zu sehen. | | |
| 5 | Die Fläche planieren. | Die roten Markierungen verschwinden Block für Block, spätestens nach einer halben Sekunde. An ihrer Stelle erscheint der normale Ghost-Block. | | |
| 6 | Am Reißbrett „Blaupause nehmen“ klicken, Blaupause in die Hand nehmen, schleichen und Rechtsklick in die Luft. | Text „Schicht 1 von 3“, nur die unterste Schicht ist zu sehen. | | |
| 7 | Schicht 1 bauen, dabei absichtlich einen Bruchstein setzen. | Richtig gesetzte Steine haben keine Markierung, der Bruchstein ist rot. | | |
| 8 | Bruchstein durch Stein ersetzen. Mit Schleichen und Mausrad auf Schicht 2 und danach auf Schicht 3 wechseln und beide bauen. | Die rote Markierung verschwindet. Zu sehen ist nur die gewählte Schicht, dazu Fehler in den Schichten darunter. Der Hotbar-Slot wechselt beim Drehen nicht. | | |
| 9 | Den fertigen Würfel in allen Ansichten ansehen: Schicht 1, 2 und 3, dann Gesamtansicht. | Kein Ghost-Block und keine Markierung mehr, in allen Ansichten. | | |
| 10 | Einen Stein wieder abbauen, damit etwas zu sehen ist. Mit Rechtsklick in die Luft aus- und wieder einblenden, dann noch einmal ausblenden. Welt verlassen und neu laden, danach einblenden. Zum Schluss das Reißbrett abbauen. | Der Ghost-Block verschwindet und kommt zurück. Nach dem Neuladen ist er noch ausgeblendet, Bauplan und Ansicht sind erhalten. Beim Abbau des Reißbretts verschwindet alles. | | |
