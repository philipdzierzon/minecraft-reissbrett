# 024: Baumeister: Material holen, bauen, essen

**Meilenstein:** M3 Baumeister · **Hängt ab von:** 023

## Ziel

Ein Baumeister holt Material aus den Lagerkisten des Reißbretts, geht zur Baustelle und setzt die Blöcke an die richtigen Stellen, richtig gedreht. Dafür braucht er Nahrung. Wie viele Blöcke ein Nahrungs-Item wert ist, richtet sich nach seinem Sättigungswert: Eine Möhre reicht für 9 Blöcke, ein Brot für 15. Ohne Nahrung ruht die Arbeit.

In diesem Issue baut er nur, was er vom Boden oder von bereits gebauten Blöcken aus erreicht. Gerüste kommen in Issue 025.

## Aufgaben

### Auftragswahl

1. `BuildPlanner` im Paket `site`, reine Logik: liefert den nächsten Auftrag (Position, Soll-Zustand, benötigtes Item) aus Bauplan, Abgleich und einer Menge reservierter Positionen.
   - Nur Positionen mit Status `MISSING`.
   - Reihenfolge: Phasen in der Reihenfolge der Datei, darin Schichten von unten nach oben, darin die Position, die dem Baumeister am nächsten ist.
   - Optionale Blöcke (Dekoration) zuletzt.
   - Ein Block, der Halt braucht (Fackel, Leiter, Tür, Falltür, Druckplatte, Blume, Zauntor an Zaun), wird erst gewählt, wenn er an der Stelle bestehen kann. Prüfung über `BlockState.canSurvive` gegen die Welt.
   - Positionen mit `WRONG_BLOCK` oder `OBSTRUCTED` werden übersprungen und als Hindernis gemeldet. Der Baumeister baut nichts ab (Annahme A21).
2. Reservierung: Das Reißbrett hält die gerade vergebenen Positionen, damit zwei Baumeister nicht denselben Block setzen. Reservierungen verfallen nach 60 Sekunden.

### Material

3. Lager sind dieselben Inventare wie in Issue 018 (angrenzend oder Umkreis, je nach Einstellung des Reißbretts). Der Baumeister entnimmt wirklich: Das Material wird verbraucht.
4. Holvorgang: Der Baumeister plant die nächsten Aufträge voraus (bis sein Inventar voll ist oder 64 Blöcke), geht zu einem Lager, an das er herankommt, und nimmt die Items. Er nimmt nur fertige Bauteile. Er stellt nichts her (Annahme A20).
5. Fehlt Material für den nächsten Auftrag, nimmt er den nächsten Auftrag, für den Material da ist, auch aus einer späteren Schicht derselben Phase. Gibt es in der aktuellen Phase nichts Baubares mehr, wechselt er nicht in die nächste Phase, sondern wartet (`WAITING_FOR_MATERIAL`) und meldet, was fehlt. So bleibt die Baureihenfolge der Phasen erhalten.
6. Übrig gebliebenes Material bringt er zurück ins Lager, wenn er in `IDLE` oder `WAITING_FOR_MATERIAL` wechselt.

### Setzen

7. Er geht zu einem Standplatz, von dem die Zielposition höchstens 4 Blöcke von seinen Augen entfernt ist, schaut hin, schwingt den Arm und setzt den Block.
8. Gesetzt wird genau der Soll-Zustand der Baustelle (gedreht, mit den genannten Eigenschaften). Verbindungen zu Nachbarn (Zaun, Glasscheibe, Treppenecke) entstehen über die normale Nachbar-Aktualisierung.
9. Zweiteilige Blöcke (Tür, Bett) werden in einem Schritt gesetzt und kosten ein Item.
10. Blöcke mit abweichendem `item` in der Palette (Trampelpfad aus Erde): Er verbraucht das angegebene Item und setzt den Soll-Zustand direkt.
11. Vor dem Setzen das NeoForge-Ereignis für das Platzieren durch ein Wesen auslösen und ein Veto respektieren, damit Schutz-Mods greifen. Bei Veto: Position als Hindernis melden.
12. Tempo: ein Block je 20 Ticks (Server-Konfiguration `builder_place_interval`). Passendes Platzier-Geräusch des Blocks abspielen.
13. Er stellt sich nie auf eine Position, an die er gerade setzen will, und setzt keinen Block in den Raum, in dem er oder ein Spieler steht. In dem Fall erst zur Seite gehen.

### Nahrung

14. Energie als Zähler am Baumeister. Jeder gesetzte Block kostet 1. Ein Nahrungs-Item gibt `Hungerpunkte × 3` Energie. Die Hungerpunkte sind der Nährwert aus den Nahrungseigenschaften des Items (halbe Keulen in der Hungerleiste), der Faktor steht in der Server-Konfiguration (`builder_blocks_per_food_point`, Standard 3). Beispiele: Kartoffel 3, Möhre 9, Apfel 12, Brot 15, Ofenkartoffel 15, Steak 24.
15. Als Nahrung zählt jedes essbare Item, auch aus anderen Mods. Ausgenommen ist der Item-Tag `reissbrett:builder_food_excluded`. Standard: verrottetes Fleisch, Spinnenauge, giftige Kartoffel, Kugelfisch, rohes Hähnchen, Chorusfrucht, goldener Apfel, verzauberter goldener Apfel, seltsame Suppe. Effekte der Nahrung wirken auf den Baumeister nicht.
16. Bei Energie 0 holt er sich Nahrung aus dem Lager, isst ein Item (Ess-Animation und Geräusch, etwa 1,5 Sekunden) und arbeitet weiter. Er nimmt bis zu 8 Stück auf Vorrat mit und greift zuerst zur Nahrung mit dem niedrigsten Wert. Suppen und Eintöpfe lassen die leere Schüssel im Lager zurück.
17. Ist keine Nahrung im Lager: Zustand `HUNGRY`. Er geht zum Reißbrett, setzt sich oder steht still und zeigt gelegentlich ein Partikel-Symbol. Alle 5 Sekunden prüft er das Lager erneut.

### Sonstiges

18. Er arbeitet nur, solange die Chunks der Baustelle und des Lagers geladen sind. Die Mod lädt keine Chunks selbst.
19. Er arbeitet Tag und Nacht (Annahme A22).
20. Meldungen: Wechselt er in `HUNGRY`, `WAITING_FOR_MATERIAL` oder `BLOCKED`, bekommt der Anwerber einmalig eine Chat-Zeile, sofern er höchstens 64 Blöcke entfernt ist („Dein Baumeister wartet: 12 Fichtenholztreppen fehlen“). Dieselbe Meldung höchstens einmal je Minute.
21. Kommt er 30 Sekunden lang nicht voran (kein Weg zum Lager oder Standplatz), wird er neben das Reißbrett versetzt und die Position für 5 Minuten zurückgestellt. Passiert das dreimal in Folge: `BLOCKED`.

## Technische Hinweise

- `BuildPlanner` und die Nahrungsrechnung sind reine Logik mit Unit-Tests. Die Zustände nutzen sie nur.
- Die Erreichbarkeit eines Standplatzes zuerst billig prüfen (fester Boden, zwei Blöcke Luft, Abstand), dann erst den Wegfinder fragen.
- Der Abgleich für die Auftragswahl läuft auf dem Server gegen die echte Welt, nicht gegen Daten vom Client.
- Aufträge, die er nicht erreicht, bleiben in diesem Issue einfach liegen. Er meldet am Ende „n Blöcke nicht erreichbar“. Issue 025 löst das mit Gerüsten.

## Nicht Teil dieses Issues

Gerüste, Abtragen von Gelände, Herstellen von Bauteilen, Statusfenster.

## Akzeptanzkriterien

- [ ] Ein Baumeister baut den Steinwürfel so weit, wie er vom Boden aus reicht, und das Blockhäuschen mindestens in den Phasen „Fundament“ und „Vorgarten“ vollständig und richtig gedreht.
- [ ] Jeder gesetzte Block fehlt danach im Lager. Der Nahrungsverbrauch entspricht dem Sättigungswert: 9 Blöcke je Möhre, 15 je Brot.
- [ ] Ohne Nahrung setzt er keinen Block. Legt man Nahrung nach, arbeitet er innerhalb von 5 Sekunden weiter.
- [ ] Zwei Baumeister setzen nie denselben Block und stehen sich nicht dauerhaft im Weg.

## Automatische Tests

- Unit-Tests für `BuildPlanner`: Reihenfolge Phase, Schicht, Nähe. Fackel erst nach der Wand. Optionale Blöcke zuletzt. Reservierte Positionen werden ausgelassen. Bei fehlendem Material wird in der Phase weitergesucht, aber nicht in die nächste Phase gewechselt.
- Unit-Tests für die Nahrungsrechnung: 27 Blöcke kosten 3 Möhren oder 2 Brote (Rest 3 Energie), bei 2 Möhren ist nach 18 Blöcken Schluss. Items aus dem Ausschluss-Tag geben keine Energie und werden nicht genommen.
- GameTests (mit erhöhtem Tempo über die Konfiguration):
  - Flacher Testbauplan 5 × 1 × 5 aus Eichenbrettern, Kiste mit 25 Brettern und 3 Möhren: nach Ablauf vollständig gebaut, Kiste leer bis auf 0 Bretter, Möhren verbraucht.
  - Dieselbe Lage mit 2 Möhren: genau 18 Blöcke gesetzt, Zustand `HUNGRY`.
  - Dieselbe Lage mit 1 Brot und 5 Kartoffeln: Er isst zuerst Kartoffeln, am Ende sind 25 Blöcke gesetzt.
  - Nur verrottetes Fleisch im Lager: Zustand `HUNGRY`, das Fleisch bleibt liegen.
  - Dieselbe Lage mit 10 Brettern: 10 Blöcke gesetzt, Zustand `WAITING_FOR_MATERIAL`.
  - Bauplan mit Treppe, Stamm und Tür: alle Zustände danach `CORRECT`.
  - Ein Erdblock auf einer Soll-Position: wird nicht entfernt, Position als Hindernis gemeldet.

## Manueller Test

1. Flache Überlebenswelt. Reißbrett mit Blockhäuschen, daneben eine Kiste mit dem Material für das Fundament (30 Steinziegel, 25 Eichenholzbretter) und 10 Möhren.
2. Einen Baumeister anwerben. Erwartet: Er geht zur Kiste, nimmt Material und eine Möhre, isst, geht zur Baustelle und setzt die Blöcke des Fundaments einen nach dem anderen.
3. Zusehen, bis das Fundament fertig ist. Erwartet: Danach wartet er, im Chat steht, welches Material für die Wände fehlt.
4. In die Kiste schauen. Erwartet: Steinziegel und Bretter sind verbraucht, 7 Möhren fehlen (55 Blöcke, 9 je Möhre).
5. Alle Möhren herausnehmen, Material für die Wände hineinlegen. Erwartet: Er setzt höchstens noch die Blöcke, für die seine Energie reicht, dann ruht er am Reißbrett.
6. Kartoffeln in die Kiste legen. Erwartet: Er arbeitet weiter, braucht aber nach je 3 Blöcken eine neue Kartoffel.
7. Brot dazulegen. Erwartet: Er isst erst die Kartoffeln auf, mit einem Brot schafft er dann 15 Blöcke.
8. Einen zweiten Baumeister anwerben. Erwartet: Beide arbeiten, ohne denselben Block zu setzen.
9. Einen Erdblock mitten auf eine Soll-Position setzen. Erwartet: Er lässt ihn stehen und meldet ein Hindernis.
