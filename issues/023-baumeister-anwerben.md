# 023: Baumeister: Entity und Anwerben

**Meilenstein:** M3 Baumeister · **Hängt ab von:** 022 (fachlich nötig: 018)

## Ziel

Der Spieler kann an einem Reißbrett einen Baumeister anwerben. Der Baumeister existiert als eigenes Wesen, gehört zu genau einem Reißbrett und wartet dort. Bauen kann er noch nicht.

## Aufgaben

1. Entity `reissbrett:builder` (`BuilderEntity`, ein `PathfinderMob`), Paket `entity`:
   - Menschengroß, läuft so schnell wie ein Dorfbewohner, kann Türen öffnen und über Zäune nicht springen.
   - Verschwindet nie von selbst (persistent).
   - Unverwundbar: nimmt keinen Schaden außer durch die Leere und den Befehl `/kill`. Monster greifen ihn nicht an.
   - Eigenes Inventar mit 9 Plätzen, wird gespeichert.
   - Gespeicherte Daten: Position und Dimension des Reißbretts, Zustand, Energie (für Issue 024), UUID des Anwerbers.
2. Darstellung: Humanoid-Modell mit eigener Platzhalter-Textur (Arbeitskleidung), Gegenstand in der Hand sichtbar, Namensschild „Baumeister“. Renderer nur auf dem Client registrieren.
3. Item `reissbrett:work_contract` („Arbeitsvertrag“), stapelbar bis 16. Rezept formlos: Papier, Brot, Feder (Annahme A16).
4. Anwerben: Rechtsklick mit dem Arbeitsvertrag auf ein Reißbrett mit gewähltem Bauplan. Der Vertrag wird verbraucht, der Baumeister erscheint neben dem Reißbrett. Obergrenze je Reißbrett: 3 (Server-Konfiguration, Annahme A17). Ohne gewählten Bauplan oder bei erreichter Obergrenze: Meldung, kein Verbrauch.
5. Entlassen am Reißbrett: Das Reißbrett-GUI bekommt einen Reiter „Baumeister“ mit einer Zeile je Baumeister (Nummer, Zustand) und einem Knopf „Entlassen“, dazu „Alle entlassen“. `DismissBuilderPayload` an den Server, geprüft wie die anderen Nachrichten des Reißbretts. Der Baumeister verschwindet, auch wenn er gerade weit weg oder nicht erreichbar ist. Sein Inventar wandert ins Lager des Reißbretts, was nicht hineinpasst, fällt am Reißbrett zu Boden. Der Spieler bekommt den Arbeitsvertrag ins Inventar zurück. Der Reiter zeigt auch, wie viele Plätze frei sind („2 von 3“). Issue 026 baut diesen Reiter aus.
   Zusätzlich als Abkürzung: Schleichen und Rechtsklick mit leerer Hand auf den Baumeister entlässt ihn ebenfalls.
6. Rechtsklick ohne Schleichen: kurze Statusmeldung über der Hotbar („Baumeister, wartet auf Arbeit“). Das Statusfenster kommt in Issue 026.
7. Zustandsautomat als Gerüst: `BuilderState` mit `IDLE`, `FETCHING`, `WALKING`, `PLACING`, `SCAFFOLDING`, `HUNGRY`, `WAITING_FOR_MATERIAL`, `BLOCKED`, `PAUSED`. In diesem Issue gibt es nur `IDLE`: Der Baumeister hält sich im Umkreis von 6 Blöcken um das Reißbrett auf, schaut Spieler an und schlendert gelegentlich.
8. Das Reißbrett führt eine Liste seiner Baumeister (UUIDs) in der Block-Entity. Wird das Reißbrett abgebaut, werden seine Baumeister entlassen wie in Punkt 5, Inventar und Verträge fallen dabei zu Boden.
9. Spawn-Ei für den Kreativmodus. Ein so erzeugter Baumeister ist ungebunden und bindet sich an das nächste Reißbrett im Umkreis von 16 Blöcken, sofern dort noch Platz ist.
10. Server-Konfiguration: Baumeister insgesamt an oder aus. Bei „aus“ gibt es weder Rezept noch Anwerben.

## Technische Hinweise

- Attribute über das dafür vorgesehene NeoForge-Event registrieren, Renderer über das Client-Event für Entity-Renderer.
- Die Zustände als eigene, einzeln testbare Klassen oder Vanilla-Goals. Wichtig ist, dass Issue 024 und 025 Zustände ergänzen können, ohne diesen Code umzubauen.
- Die Bindung prüft bei jedem Laden, ob das Reißbrett noch existiert.

## Nicht Teil dieses Issues

Material holen, Blöcke setzen, Nahrung, Gerüste, Statusfenster, Pause und weitere Angaben im Reiter „Baumeister“.

## Akzeptanzkriterien

- [ ] Anwerben und Entlassen funktionieren, der Vertrag wird richtig verbraucht und zurückgegeben.
- [ ] Der Baumeister übersteht Speichern und Neuladen der Welt und bleibt an sein Reißbrett gebunden.
- [ ] Beim Abbau des Reißbretts bleiben keine herrenlosen Baumeister zurück.
- [ ] `runServer` startet weiterhin ohne Absturz.

## Automatische Tests

- GameTests: Anwerben mit und ohne gewählten Bauplan, Obergrenze, Entlassen über die Nachricht des Reißbretts gibt den Vertrag zurück und legt das Inventar ins Lager, Entlassen eines Baumeisters in 50 Blöcken Entfernung, Entlassen durch einen zu weit entfernten Spieler wird abgelehnt, Reißbrett abbauen entlässt alle, Speichern und Laden erhält die Bindung.

## Manueller Test

1. Überlebenswelt: Papier, Brot und Feder in die Werkbank. Erwartet: ein Arbeitsvertrag.
2. Reißbrett ohne Bauplan, Rechtsklick mit dem Vertrag. Erwartet: Meldung, Vertrag bleibt.
3. Steinwürfel wählen, Rechtsklick mit dem Vertrag. Erwartet: Ein Baumeister erscheint neben dem Reißbrett und bleibt in dessen Nähe.
4. Drei weitere Verträge benutzen. Erwartet: Beim vierten Baumeister erscheint die Meldung zur Obergrenze.
5. Welt neu laden. Erwartet: Die Baumeister sind noch da.
6. Reißbrett öffnen, Reiter „Baumeister“. Erwartet: drei Zeilen, „3 von 3“. Bei einem auf „Entlassen“ klicken. Erwartet: Er verschwindet, der Vertrag ist im Inventar, die Liste zeigt „2 von 3“.
7. Schleichen und Rechtsklick mit leerer Hand auf einen Baumeister. Erwartet: Auch er ist entlassen.
8. Reißbrett abbauen. Erwartet: Alle Baumeister verschwinden, je ein Vertrag liegt am Boden.
