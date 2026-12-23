# 020: Baustellenvorbereitung

**Meilenstein:** M2 Bonus · **Hängt ab von:** 019

## Ziel

Bevor der Spieler loslegt, sagt ihm das Reißbrett, was er vorbereiten sollte: welche Stationen er braucht, was am Gelände zu tun ist und welches Werkzeug hilft.

## Aufgaben

1. `SitePreparation` im Paket `material`: leitet aus Bauplan, Herstellungsschritten (Issue 019), Lager (Issue 018) und Abgleich eine Checkliste ab. Jeder Punkt hat Text, Zustand (offen, erledigt) und eine Begründung.
2. Regeln für die Checkliste:

   | Punkt | Erscheint, wenn | Erledigt, wenn |
   |---|---|---|
   | Werkbank bereitstellen | mindestens ein Werkbank-Schritt nötig | Werkbank im Umkreis von 8 Blöcken um das Reißbrett |
   | Ofen bauen, n Schmelzvorgänge | mindestens ein Schmelz-Schritt nötig | Ofen im Umkreis |
   | Zweiten Ofen erwägen | mehr als 64 Schmelzvorgänge | zwei Öfen im Umkreis |
   | Brennstoff besorgen | Schmelz-Schritte nötig | genug Brennstoff im Lager (Brennwert über das Item abfragen) |
   | Steinsäge bauen | mehr als 16 Steinbauteile, die es in der Steinsäge günstiger gibt | Steinsäge im Umkreis |
   | Lagerkiste aufstellen | keine Kiste am Reißbrett | Kiste angrenzend |
   | Gelände abtragen, n Blöcke | `OBSTRUCTED` oder `WRONG_BLOCK` größer null vor Baubeginn | Zähler null |
   | Untergrund auffüllen, n Stellen | unter der untersten Schicht fehlt Boden | Zähler null |
   | Schaufel bereithalten | Bauplan enthält Trampelpfad | nie automatisch, nur Hinweis |
   | Gerüstmaterial einplanen | Bauplan höher als 6 Blöcke | nie automatisch, nur Hinweis |
   | Bett in der Nähe aufstellen | Blockzahl über 500 | nie automatisch, nur Hinweis |

3. Anzeige im Reißbrett, Reiter „Vorbereitung“: Checkliste mit Haken, offene Punkte oben. Die Kopfzeile des Fensters zeigt „Vorbereitung: 3 von 5 erledigt“, solange noch kein Soll-Block gesetzt ist.
4. Die Stationen-Erkennung läuft auf dem Server und kommt mit `SiteProgressPayload`.
5. Die Regeln liegen als Daten vor (eine Liste von Regelobjekten im Code, mit Schwellenwerten in der Konfiguration), damit sie leicht zu ergänzen sind.

## Technische Hinweise

- „Ofen“ meint jeden Block mit Schmelzrezept-Unterstützung: Ofen, Schmelzofen, Räucherofen passend zur Rezeptart.
- Die Hinweise sind Empfehlungen. Nichts davon sperrt das Bauen.

## Nicht Teil dieses Issues

Ghost-Vorschläge, wo Ofen oder Kiste stehen sollen. Werkzeugverschleiß berechnen.

## Akzeptanzkriterien

- [ ] Für das Blockhäuschen erscheinen mindestens: Werkbank, Ofen mit Zahl der Schmelzvorgänge, Brennstoff, Lagerkiste, Schaufel, Gerüstmaterial.
- [ ] Für den Steinwürfel erscheinen: Ofen (Bruchstein zu Stein), Brennstoff, Lagerkiste. Keine Werkbank.
- [ ] Punkte haken sich ab, wenn die Bedingung erfüllt ist.

## Automatische Tests

- Unit-Tests je Regel mit festem Eingang (Schritte, Lager, Zähler).
- GameTest: Ofen im Umkreis 8 hakt „Ofen bauen“ ab, Ofen in Entfernung 9 nicht.

## Manueller Test

1. Reißbrett mit Blockhäuschen an einem Hang, ohne Kiste und Ofen. Reiter „Vorbereitung“ öffnen.
2. Erwartet: offene Punkte für Werkbank, Ofen, Brennstoff, Lagerkiste, Gelände, dazu die Hinweise.
3. Kiste neben das Reißbrett, Ofen und Werkbank in die Nähe stellen, Kohle in die Kiste legen. Erwartet: Die Punkte haken sich innerhalb einer Sekunde ab.
4. Gelände planieren. Erwartet: Der Zähler bei „Gelände abtragen“ sinkt bis zum Haken.
