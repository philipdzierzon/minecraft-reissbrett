# 012: Baustelle und HUD

**Meilenstein:** M1 Blockhäuschen · **Hängt ab von:** 011

## Ziel

Der Spieler sieht, wo die Baustelle beginnt und endet, was als Nächstes zu setzen ist und welcher Block genau an die anvisierte Stelle gehört.

## Aufgaben

1. Grenzen der Baustelle als dünner Linienrahmen um die `BoundingBox`. Sichtbar mit Blaupause in der Hand, abschaltbar in der Konfiguration.
2. `SiteLookup`, gemeinsame Logik: „In welcher Baustelle steht der Spieler?“ (Grenzen plus 8 Blöcke Rand). Bei überlappenden Baustellen gewinnt die, an die die Blaupause in der Hand gebunden ist. Die Prüfungen aus Issue 008 und 011 auf diese Klasse umstellen.
3. HUD-Ebene über `RegisterGuiLayersEvent`, sichtbar mit gebundener Blaupause in Haupt- oder Nebenhand auf der Baustelle. Inhalt, oben links, kompakt:
   - Name des Bauplans.
   - Aktuelle Ansicht: „Schicht 3 von 9: Fenster“ oder „Phase 4 von 5: Dach und Vordach“.
   - Fortschritt der Ansicht: „12 von 31 gesetzt“, Balken.
   - Zähler für Abweichungen, nur wenn größer null: „2 falsch, 1 falsch gedreht, 5 im Weg“.
   - Die drei häufigsten noch fehlenden Materialien der Ansicht mit Symbol und Stückzahl.
4. Fadenkreuz-Hinweis: Zielt der Spieler auf einen Ghost-Block oder eine markierte Stelle, erscheint neben dem Fadenkreuz:
   - bei `MISSING`: Item-Symbol, Name, wichtige Eigenschaften in Worten („Fichtenholztreppe, hohe Seite nach Osten“, „Fichtenstamm, liegend Nord-Süd“), dazu `hint` aus der Palette.
   - bei `WRONG_BLOCK`: „Hier gehört Eichenholzbretter hin, nicht Bruchstein.“
   - bei `WRONG_STATE`: „Falsch gedreht: soll nach Osten zeigen, zeigt nach Norden.“
   - bei `OBSTRUCTED`: „Im Weg. Dieser Block muss weg.“
5. Ghost-Blöcke anvisieren: Ein eigener Strahltest gegen die sichtbaren Ghost-Positionen der Ansicht (Voxel-Durchlauf entlang der Blickrichtung, Reichweite wie die Block-Reichweite des Spielers). Echte Blöcke davor verdecken.
6. Eigenschaften in Worte fassen: `StateDescriber` mit Sprachschlüsseln für `facing`, `axis`, `half`, `type`, `open`, `hinge`. Unbekannte Eigenschaften als `name=wert`.
7. Konfiguration: HUD an oder aus, Position (vier Ecken), Fadenkreuz-Hinweis an oder aus.

## Technische Hinweise

- Der Voxel-Durchlauf und `StateDescriber` sind reine Logik mit Unit-Tests.
- Das HUD liest fertige Zähler aus dem Abgleich und rechnet nichts selbst.
- Das HUD verschwindet bei `F1` und bei geöffnetem Debug-Bildschirm wie die Vanilla-Anzeigen.

## Nicht Teil dieses Issues

Anzeige von Rezepten, Inventar-Abgleich.

## Akzeptanzkriterien

- [ ] Das HUD zeigt am Blockhäuschen in jeder Ansicht stimmige Zahlen.
- [ ] Der Fadenkreuz-Hinweis nennt für Treppen, Stämme, Türen und Falltüren die Ausrichtung verständlich.
- [ ] Ohne Blaupause in der Hand ist kein HUD zu sehen.

## Automatische Tests

- Unit-Tests für den Voxel-Durchlauf: trifft den ersten Ghost-Block auf der Linie, wird von einem echten Block davor verdeckt, endet an der Reichweite.
- Unit-Tests für `StateDescriber` mit Treppe, Stamm, Stufe oben, offener Falltür.
- Unit-Tests für `SiteLookup` mit zwei überlappenden Baustellen.

## Manueller Test

1. Blockhäuschen wählen, Blaupause in die Hand, auf die Baustelle gehen.
2. Erwartet: Linienrahmen um die ganze Baustelle, HUD oben links mit Name, Ansicht und Fortschritt.
3. Auf einen Ghost-Block der Dachtreppe zielen. Erwartet: „Fichtenholztreppe“ mit Richtung der hohen Seite.
4. Auf den Ghost-Block des Trampelpfads zielen. Erwartet: zusätzlich der Hinweis mit der Schaufel.
5. Einen falschen Block setzen und anvisieren. Erwartet: der Satz „Hier gehört … hin, nicht …“.
6. Blaupause aus der Hand nehmen. Erwartet: HUD und Rahmen verschwinden, die Ghost-Blöcke bleiben.
7. `F1` drücken. Erwartet: Das HUD ist weg.
