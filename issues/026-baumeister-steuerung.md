# 026: Baumeister: Anzeige, Steuerung, Randfälle

**Meilenstein:** M3 Baumeister · **Hängt ab von:** 025

## Ziel

Der Spieler sieht jederzeit, was seine Baumeister tun und warum sie gerade nicht arbeiten, und kann sie steuern.

## Aufgaben

1. Reiter „Baumeister“ im Reißbrett-GUI ausbauen (Liste und „Entlassen“ gibt es seit Issue 023):
   - Je Baumeister eine Zeile: Zustand in Worten, aktueller Auftrag („setzt Fichtenholztreppe, Dach, Schicht 5“), Energie als Balken („noch 7 Blöcke“), neuer Knopf „Pause“ neben „Entlassen“. Wird ein Baumeister mitten in der Arbeit entlassen, werden seine Gerüste über die Buchführung abgebaut und das Material ins Lager gelegt.
   - Darunter die Sammelmeldung der Baustelle: fehlendes Material, fehlende Nahrung, fehlendes Gerüstmaterial, Hindernisse mit Anzahl, nicht erreichbare Blöcke mit Anzahl.
   - Knopf „Hindernisse zeigen“: blendet für 30 Sekunden Markierungen an den gemeldeten Positionen ein.
2. Steuerung je Reißbrett:
   - „Alle pausieren“ und „Alle weiter“.
   - „Bauen bis einschließlich Phase …“: Die Baumeister hören nach der gewählten Phase auf. Standard: alle Phasen.
   - „Dekoration mitbauen“ an oder aus (optionale Blöcke).
3. Statusfenster am Baumeister: Rechtsklick öffnet ein kleines Fenster mit Zustand, Auftrag, Energie und Inventar (nur ansehen). Ersetzt die Statuszeile aus Issue 023.
4. Über dem Kopf des Baumeisters ein kleines Symbol je Zustand, sichtbar bis 16 Blöcke: Möhre für hungrig, Kiste für Material fehlt, Ausrufezeichen für blockiert, Pausezeichen.
5. Materialübersicht anpassen (Reißbrett und Unterwegs-Ansicht der Blaupause): zusätzliche Zeilen für Nahrung („Nahrung für noch n Blöcke nötig, im Lager reicht es für m Blöcke“, dazu als Beispiel die Zahl in Möhren und in Broten) und Gerüstmaterial (Schätzung: höchste Gerüsthöhe mal Zahl der Baumeister).
6. Baustellenvorbereitung (Issue 020) um Punkte ergänzen, sobald mindestens ein Baumeister angeworben ist: „Nahrung einlagern, für etwa n Blöcke“, „Gerüstmaterial einlagern“, „Lager für Baumeister erreichbar“.
7. Randfälle, jeweils mit Test:

   | Fall | Verhalten |
   |---|---|
   | Bauplan wird gewechselt | Baumeister brechen ab, bauen Gerüste ab, bringen Material zurück, beginnen neu. |
   | Platzierung wird verschoben | Wie Bauplanwechsel. |
   | Bauplan fertig | Gerüste weg, Material zurück, Zustand `IDLE`, einmalige Meldung „Bauplan fertig“. |
   | Lager wird abgebaut, während er Material trägt | Er behält es und sucht ein anderes Lager. Gibt es keines: `WAITING_FOR_MATERIAL`. |
   | Spieler setzt den Block, den er gerade holen wollte | Auftrag verfällt, Material geht zurück. |
   | Spieler baut einen von ihm gesetzten Block ab | Die Position ist wieder `MISSING` und wird erneut gebaut. |
   | Baumeister in nicht geladenem Chunk | Er ruht. Beim Laden macht er weiter. |
   | Reißbrett nicht mehr vorhanden beim Laden | Baumeister wird entlassen, Vertrag fällt zu Boden. |
   | Baumeister per Befehl getötet oder in die Leere gefallen | Eintrag am Reißbrett wird entfernt, seine Gerüste werden abgebaut. |
   | Friedlicher Modus, Befehl zum Entfernen aller Wesen | Er ist kein Monster und bleibt. |

8. Leistung: Auftragswahl je Baumeister höchstens alle 10 Ticks, Abgleich je Reißbrett geteilt. Messen mit 3 Baumeistern am 64³-Testbauplan, Ergebnis in `docs/performance.md`.
9. Konfiguration zusammenfassen und kommentieren: an oder aus, Obergrenze je Reißbrett, Tempo, Blöcke je Nahrung, Gerüstgrenzen, Reichweite, Meldungen im Chat an oder aus.
10. Spieleranleitung `docs/anleitung.md` um das Kapitel „Baumeister“ ergänzen: anwerben, füttern, Lager, Gerüstmaterial, Bedeutung der Symbole.

## Nicht Teil dieses Issues

Abtragen von Gelände durch Baumeister, Herstellen von Bauteilen, Baumeister mit eigenem Namen, Stufen oder Lohn. Als Ideen in `docs/ideen.md` notieren.

## Akzeptanzkriterien

- [ ] Für jeden Grund, aus dem ein Baumeister stillsteht, nennt das Reißbrett die Ursache in einem Satz.
- [ ] Pause, Weiter, Phasengrenze und Entlassen wirken sofort.
- [ ] Jeder Randfall der Tabelle verhält sich wie beschrieben.

## Automatische Tests

- GameTests für jeden Randfall der Tabelle, soweit ohne Client möglich.
- GameTest: Phasengrenze „bis Fundament“ am Blockhäuschen, danach `IDLE` und keine Wandblöcke gesetzt.
- Unit-Test: Der Nahrungsbedarf ist die Zahl der fehlenden Blöcke minus die vorhandene Energie aller Baumeister. Die Reichweite des Lagers ist die Summe aus Hungerpunkte mal 3 über alle zulässigen Nahrungs-Items.

## Manueller Test

1. Reißbrett mit Blockhäuschen, Lager nur mit Fundament-Material und ohne Nahrung, einen Baumeister anwerben.
2. Reiter „Baumeister“ öffnen. Erwartet: Zustand „hungrig“, Meldung „Nahrung fehlt“, über seinem Kopf eine Möhre.
3. Möhren einlagern, „Bauen bis einschließlich Phase Fundament“ wählen. Erwartet: Er baut das Fundament und hört dann auf, obwohl Material für mehr vorhanden wäre.
4. „Pause“ klicken, während er arbeitet. Erwartet: Er bleibt sofort stehen, Pausezeichen über dem Kopf. „Weiter“: Er arbeitet weiter.
5. Einen Block auf eine Soll-Position der Wand setzen, Phasengrenze aufheben. Erwartet: Meldung „1 Hindernis“, „Hindernisse zeigen“ markiert die Stelle.
6. Rechtsklick auf den Baumeister. Erwartet: Statusfenster mit Auftrag, Energie und Inventar.
7. Während der Arbeit den Bauplan auf den Steinwürfel wechseln. Erwartet: Er räumt Gerüste ab, bringt Material zurück und beginnt mit dem Würfel.
8. Mit der Blaupause weit weggehen, Unterwegs-Ansicht öffnen. Erwartet: Zeilen für Nahrung und Gerüstmaterial.
