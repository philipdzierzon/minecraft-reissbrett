# 019: Crafting-Auflösung

**Meilenstein:** M2 Bonus · **Hängt ab von:** 018

## Ziel

Das Reißbrett rechnet die Bauteile auf Rohmaterial zurück und zeigt, was womit herzustellen ist: von Stämmen über Bretter bis zur Holztreppe.

## Aufgaben

1. `RecipeResolver` im Paket `material`: Eingabe ist eine Materialliste (Item, Anzahl), Ausgabe ist
   - eine Liste von Herstellungsschritten: Rezeptart, Zutaten, Ergebnis, Anzahl der Durchgänge,
   - eine Rohstoffliste: alles, wofür es kein Rezept gibt oder was als Rohstoff gilt.
2. Rezeptquellen aus dem `RecipeManager`: Werkbank (geformt und formlos), Ofen, Schmelzofen, Räucherofen, Steinsäge. Andere Rezeptarten ignorieren.
3. Rezeptwahl, wenn mehrere Rezepte dasselbe Item liefern, in dieser Reihenfolge:
   1. Rezepte, deren Zutaten schon im Lager liegen (aus Issue 018).
   2. Steinsäge vor Werkbank bei Steinbauteilen, weil sie weniger Material kostet, sofern eine Steinsäge im Bauplan oder Lager vorkommt. Sonst Werkbank.
   3. Das Rezept mit den wenigsten verschiedenen Zutaten.
   4. Alphabetisch nach Rezept-ID, damit das Ergebnis stabil ist.
4. Zutaten mit Auswahl (Tags, zum Beispiel „beliebige Bretter“): Zuerst nehmen, was im Lager liegt. Sonst die Variante, die im Bauplan selbst am häufigsten vorkommt. Sonst die erste des Tags.
5. Abbruchregeln:
   - Rohstoff ist, was im Item-Tag `reissbrett:raw_materials` steht (Standard: Stämme, Bruchstein, Sand, Erde, Kohle, Lehm, Eisenerz und Ähnliches) oder kein Rezept hat.
   - Zyklen erkennen (Eisenblock und Barren, Bretter und Stämme über Umwege) und abbrechen.
   - Tiefe höchstens 8.
6. Reste berücksichtigen: Ein Rezept liefert vier Treppen aus sechs Brettern. Braucht man 55 Treppen, sind es 14 Durchgänge und 84 Bretter, ein Rest von einer Treppe. Überschüsse eines Schritts stehen späteren Schritten zur Verfügung (aus einem Stamm werden vier Bretter, der Rest wird weiterverwendet).
7. Brennstoff: Die Zahl der Schmelzvorgänge summieren und als eigene Zeile „Brennstoff für n Schmelzvorgänge (zum Beispiel m Kohle)“ ausgeben.
8. Vorhandenes abziehen: Was im Lager oder Inventar liegt, wird vor der Auflösung abgezogen, auf jeder Stufe (liegen schon Bretter im Lager, braucht man weniger Stämme).
9. Anzeige im Reißbrett, neuer Reiter „Herstellung“:
   - Oben die Rohstoffliste: „Das musst du sammeln“.
   - Darunter die Schritte, gruppiert nach Station (Ofen, Werkbank, Steinsäge), in sinnvoller Reihenfolge von Rohstoff zu Bauteil. Je Schritt: Zutaten-Symbole, Pfeil, Ergebnis, Anzahl der Durchgänge.
   - Klick auf eine Zeile der Materialliste springt zum passenden Schritt.
10. Wo gerechnet wird: auf dem Client, weil Rezepte in 1.21.1 dort vorliegen. Lagerbestände kommen wie bisher vom Server.

## Technische Hinweise

- `RecipeResolver` arbeitet gegen eine kleine eigene Schnittstelle „Rezeptquelle“, damit Unit-Tests mit festen Rezepten laufen und nicht vom Spielstand abhängen.
- Rezepte mit Werkzeugen, die erhalten bleiben, oder mit Eimern sind selten und dürfen ungenau sein. Solche Zutaten als „wird nicht verbraucht“ markieren, wenn das Rezept ein Rest-Item zurückgibt.

## Nicht Teil dieses Issues

Automatisches Herstellen, Anbindung an JEI, REI oder EMI (als spätere Idee notieren), Werkzeugbedarf.

## Akzeptanzkriterien

- [ ] Für das Blockhäuschen ohne Lager entsteht eine Rohstoffliste aus Fichtenstämmen, Eichenstämmen, Bruchstein, Sand, Erde und Kohle. Die Zahlen sind nachvollziehbar und liegen nahe an: 80 Fichtenstämme, 38 Eichenstämme, 93 Bruchstein, 6 Sand, 2 Erde. Abweichungen durch bessere Restverwertung sind in Ordnung und werden im Pull Request erklärt.
- [ ] Liegen Bretter im Lager, sinkt der Bedarf an Stämmen.
- [ ] Kein Rezeptzyklus führt zu einer Endlosschleife.

## Automatische Tests (Unit, mit festen Rezepten)

- 55 Treppen: 14 Durchgänge, 84 Bretter, 21 Stämme.
- Reste: 3 Zäune und 1 Zauntor teilen sich Stöcke und Bretter richtig.
- Schmelzen: 30 Steinziegel ergeben Stein und Bruchstein in der richtigen Menge plus Brennstoffzeile.
- Zyklus: Eisenblock und Barren brechen sauber ab.
- Lager: 20 Bretter im Lager senken den Stammbedarf um 5.
- Tag-Zutat: „beliebige Bretter“ wählt die im Lager vorhandene Sorte.

## Manueller Test

1. Reißbrett mit Blockhäuschen öffnen, Reiter „Herstellung“.
2. Erwartet: oben die Rohstoffe, darunter Schritte wie „Fichtenstamm zu Fichtenholzbrettern“, „Fichtenholzbretter zu Fichtenholztreppe, 14 Durchgänge“, „Bruchstein im Ofen zu Stein“, „Stein zu Steinziegeln“.
3. 64 Fichtenholzbretter in die Kiste neben dem Reißbrett legen. Erwartet: Der Bedarf an Fichtenstämmen sinkt um 16.
4. In der Materialliste auf „Glasscheibe“ klicken. Erwartet: Sprung zu den Schritten „Sand zu Glas“ und „Glas zu Glasscheiben“.
