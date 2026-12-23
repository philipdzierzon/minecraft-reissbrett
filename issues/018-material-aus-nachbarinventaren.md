# 018: Material aus Nachbarinventaren

**Meilenstein:** M2 Bonus · **Hängt ab von:** 017

## Ziel

Das Reißbrett zeigt, wie viel des benötigten Materials schon in benachbarten Kisten und im Inventar des Spielers liegt.

## Aufgaben

1. `InventoryScan` auf dem Server: liest alle Inventare, die direkt an das Reißbrett grenzen (sechs Seiten), über die Item-Handler-Capability für Blöcke. Doppelkisten zählen einmal. Dazu optional das Inventar des Spielers, der das Fenster offen hat.
2. Erweiterter Suchbereich, einstellbar am Reißbrett (Knopf „Lager“): „nur angrenzend“ (Standard) oder „Umkreis 5 Blöcke“. Der Umkreis ist in der Server-Konfiguration begrenzbar (Standard 5, höchstens 16) und abschaltbar.
3. Shulker-Kisten und Bündel in den Inventaren werden mitgezählt (eine Ebene tief).
4. Materialliste im Reißbrett um Spalten erweitern: benötigt, verbaut, im Lager, im Inventar, fehlt noch. `fehlt noch = benötigt − verbaut − Lager − Inventar`, nie negativ. Zeilen mit „fehlt noch = 0“ grün abhaken.
5. Knopf „Nur Fehlendes zeigen“ und „Als Text kopieren“ (Einkaufsliste in die Zwischenablage).
6. Die Daten kommen mit `SiteProgressPayload` vom Server, aktualisiert alle 20 Ticks bei offenem Fenster.
7. Unterwegs-Ansicht der Blaupause: Der gespeicherte Stand aus Issue 013 enthält zusätzlich die Lagerbestände. Die Blaupause zeigt „noch zu sammeln“ als `benötigt − verbaut − Lager − eigenes Inventar`. Das eigene Inventar wird dabei immer live gezählt, der Rest stammt aus dem Stand. So sieht der Spieler beim Sammeln jederzeit, was noch fehlt.
8. Gleichwertige Items: Verlangt der Bauplan Erde und im Lager liegt Erde, zählt das. Keine automatische Umrechnung von Rohstoffen in Bauteile, das macht Issue 019.

## Technische Hinweise

- Nur lesen. Die Mod entnimmt nie etwas.
- Inventare ohne Capability oder mit verweigertem Zugriff überspringen.
- Die Zählung läuft nur, solange ein Spieler das Fenster offen hat.

## Nicht Teil dieses Issues

Rezepte, automatisches Umlagern, Anbindung an Lagersysteme anderer Mods über deren eigene APIs.

## Akzeptanzkriterien

- [ ] Eine Kiste neben dem Reißbrett mit 20 Fichtenholztreppen senkt „fehlt noch“ um 20.
- [ ] Eine Doppelkiste wird nicht doppelt gezählt.
- [ ] Bei abgeschaltetem Umkreis in der Server-Konfiguration ist der Knopf „Lager“ nicht wählbar.

## Automatische Tests

- GameTests: Kiste angrenzend, Doppelkiste, Fass, Shulker-Kiste in Kiste, Kiste im Umkreis 5 mit und ohne erweiterten Suchbereich, Kiste in Entfernung 6.
- Unit-Test: Rechenregel für „fehlt noch“.

## Manueller Test

1. Reißbrett mit Blockhäuschen, daneben eine Kiste mit 64 Fichtenstämmen und 10 Eichenholzbrettern.
2. Reißbrett öffnen. Erwartet: Spalte „im Lager“ zeigt 64 und 10, „fehlt noch“ ist entsprechend kleiner (bei Fichtenstämmen 0, da nur 44 gebraucht werden, mit Haken).
3. 10 Glasscheiben ins eigene Inventar nehmen. Erwartet: Spalte „im Inventar“ zeigt 10.
4. Eine zweite Kiste drei Blöcke entfernt aufstellen und füllen. Erwartet: zählt erst nach Umschalten auf „Umkreis 5 Blöcke“.
5. Mit der Blaupause weit weggehen, Rechtsklick, dann 16 Sand aufheben und das Fenster erneut öffnen. Erwartet: „noch zu sammeln“ berücksichtigt Kiste und eigenes Inventar, der Bedarf an Sand ist gesunken.
6. „Als Text kopieren“ klicken und in einen Texteditor einfügen. Erwartet: lesbare Liste der fehlenden Materialien.
