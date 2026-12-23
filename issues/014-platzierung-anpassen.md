# 014: Platzierung anpassen

**Meilenstein:** M1 Blockhäuschen · **Hängt ab von:** 013

## Ziel

Der Spieler kann die Baustelle verschieben und drehen, bevor er zu bauen beginnt, und sieht dabei, wie viel Gelände im Weg ist.

## Aufgaben

1. Im Reißbrett-GUI ein Bereich „Platzierung“:
   - Verschieben: links, rechts, vor, zurück, hoch, runter, jeweils um einen Block (mit Umschalttaste um fünf). „Vor“ und „zurück“ sind aus Sicht des Spielers vor dem Reißbrett gemeint.
   - Drehen: um 90 Grad im Uhrzeigersinn und dagegen.
   - „Zurücksetzen“ auf die Standardlage.
   - Anzeige: Grenzen der Baustelle in Weltkoordinaten, Zahl der Blöcke im Weg („148 Blöcke abtragen“), Zahl fehlender Bodenblöcke unter der untersten Schicht („23 Stellen ohne Untergrund“).
2. `UpdatePlacementPayload` (Client an Server) mit Versatz und Zusatzdrehung. Der Server prüft und begrenzt: Versatz höchstens ±32 je Achse, die Baustelle bleibt innerhalb der Bauhöhe der Welt.
3. Die Welt-Ansicht folgt sofort: Während das Fenster offen ist, sieht man durch den halbtransparenten Hintergrund, wie die Ghost-Blöcke wandern. Dafür den Fensterhintergrund in diesem Bereich nicht abdunkeln oder einen Knopf „Fenster ausblenden“ anbieten, der das Fenster auf eine schmale Leiste mit den Pfeilknöpfen reduziert.
4. Sperre: Sobald mindestens ein Soll-Block korrekt gesetzt ist, verlangt eine Änderung der Platzierung eine Rückfrage.
5. Schutz gegen Überschneidung: Überschneidet die neue Lage die Baustelle eines anderen Reißbretts, erscheint eine Warnung. Verboten wird es nicht.
6. Das Reißbrett selbst darf nicht in der Baustelle stehen. Würde eine Verschiebung das bewirken, wird sie abgelehnt und der Grund angezeigt.

## Technische Hinweise

- Versatz und Zusatzdrehung liegen seit Issue 004 in der Block-Entity. `SitePlacement.compute` wendet sie nach der Standardregel an: erst Standardlage, dann Zusatzdrehung um die Mitte der Grundfläche, dann Versatz.
- Die Zähler „im Weg“ und „ohne Untergrund“ kommen aus `SiteDiff` auf dem Server und werden mit `SiteProgressPayload` mitgeschickt.

## Nicht Teil dieses Issues

Frei wählbarer Ankerpunkt, Spiegeln des Bauplans.

## Akzeptanzkriterien

- [ ] Verschieben und Drehen wirken sofort und überstehen das Neuladen der Welt.
- [ ] Gebundene Blaupausen folgen der neuen Lage ohne neue Entnahme.
- [ ] Unzulässige Werte in der Nachricht werden auf dem Server begrenzt oder abgelehnt.

## Automatische Tests

- Unit-Tests für `SitePlacement` mit Versatz und Zusatzdrehung: Grenzen für das Blockhäuschen bei Versatz `(3, 0, −2)` und einer Vierteldrehung, für alle vier Blickrichtungen des Reißbretts.
- Unit-Test: Eine Lage, in der das Reißbrett in den Grenzen stünde, wird abgelehnt.
- GameTest: `UpdatePlacementPayload` mit Versatz 100 wird auf 32 begrenzt.

## Manueller Test

1. Reißbrett an einen Hang setzen, Blockhäuschen wählen.
2. Erwartet: Die Platzierung zeigt eine größere Zahl bei „Blöcke abtragen“.
3. Baustelle um drei Blöcke nach hinten und einen nach oben schieben. Erwartet: Die Ghost-Blöcke wandern mit, die Zahlen ändern sich.
4. Um 90 Grad drehen. Erwartet: Das Haus steht quer, die Tür zeigt zur Seite.
5. „Zurücksetzen“. Erwartet: Standardlage.
6. So weit nach vorn schieben, dass das Haus das Reißbrett erreichen würde. Erwartet: Ablehnung mit Begründung.
7. Einen Block des Fundaments setzen, dann verschieben. Erwartet: Rückfrage.
