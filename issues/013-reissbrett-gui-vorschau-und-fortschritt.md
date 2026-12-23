# 013: Reißbrett-GUI: Vorschau und Fortschritt

**Meilenstein:** M1 Blockhäuschen · **Hängt ab von:** 012

## Ziel

Das Reißbrett zeigt den Bauplan als drehbares 3D-Modell, die Phasen und Schichten, die Materialliste je Auswahl und den Baufortschritt der Baustelle.

## Aufgaben

1. Fenster in drei Bereiche gliedern:
   - Links: Liste der Baupläne mit Suche (wie bisher).
   - Mitte: 3D-Vorschau des markierten Bauplans. Mit gedrückter Maustaste drehen, mit dem Mausrad zoomen. Unter der Vorschau: Schieberegler „bis Schicht n“ und Knöpfe je Phase, die Phasen ein- und ausblenden.
   - Rechts: Reiter „Material“, „Phasen“, „Schichten“.
2. Reiter „Material“: Umschalter „Gesamt“, „Aktuelle Phase“, „Aktuelle Schicht“. Spalten: Symbol, Name, benötigt, bereits verbaut, fehlt. „Bereits verbaut“ und „fehlt“ nur, wenn dieser Bauplan am Reißbrett gewählt ist.
3. Reiter „Phasen“ und „Schichten“: Name, Beschreibung, Fortschritt als Balken. Klick setzt die Vorschau auf diese Auswahl.
4. Kopfzeile bei gewähltem Bauplan: Gesamtfortschritt in Prozent, Zähler der Abweichungen.
5. Fortschritt kommt vom Server: `SiteProgressPayload` (Server an Client) beim Öffnen und danach alle 20 Ticks, solange das Fenster offen ist. Der Server berechnet mit `SiteDiff`. Optionale Blöcke zählen nicht zum Fortschritt.
6. Stand für unterwegs: Der Server speichert je Reißbrett den zuletzt berechneten Stand (verbaut je Material, Fortschritt, Zeitpunkt) in den Weltdaten (`SavedData`), aktualisiert bei jeder Berechnung. Öffnet ein Spieler die Unterwegs-Ansicht der Blaupause (Issue 011), fragt der Client diesen Stand an (`RequestSiteSnapshotPayload`). Ist die Baustelle geladen, wird frisch gerechnet. Sonst kommt der gespeicherte Stand mit dem Hinweis „Stand von vor n Minuten“. Die Blaupause zeigt damit die Spalten „benötigt“, „verbaut“ und „fehlt“.
7. Wechsel des Bauplans, wenn schon gebaut wurde (Fortschritt größer null): Rückfrage „Die Baustelle wechselt den Bauplan. Bereits gesetzte Blöcke bleiben stehen.“
8. Vorschau-Rendering: die Blockmodelle des Bauplans in eine Ansicht im GUI zeichnen, mit eigener Kamera-Matrix und eingeschaltetem Tiefentest, begrenzt auf den Vorschau-Bereich (Scissor). Verdeckte Innenflächen weglassen. Mesh je Bauplan und Filter einmal bauen und wiederverwenden.

## Technische Hinweise

- Der Server muss die Chunks der Baustelle nicht eigens laden. Sind sie nicht geladen, meldet er „Fortschritt unbekannt“.
- Der Mesh-Aufbau der Vorschau und der des Ghost-Renderings (Issue 015) sollen denselben Code nutzen. Plane die gemeinsame Klasse hier (`BlueprintMeshBuilder`), auch wenn Issue 015 sie erst voll ausnutzt.
- Das Fenster wird breiter. Bei schmalen Fenstern (GUI-Größe 4 auf 1280 × 720) die Liste links einklappbar machen.

## Nicht Teil dieses Issues

Material aus Kisten, Rezepte, Platzierung ändern.

## Akzeptanzkriterien

- [ ] Die Vorschau zeigt das Blockhäuschen erkennbar, drehbar und zoombar, ohne Einbruch der Bildrate.
- [ ] Der Schichtregler schneidet das Haus von oben auf, die Phasenknöpfe blenden Bauabschnitte aus.
- [ ] Die Spalte „fehlt“ sinkt, wenn Blöcke gesetzt werden.

## Automatische Tests

- GameTest: `SiteProgress` für das leere Blockhäuschen ist 0 von 327 (329 minus 2 optionale Blumen), nach vollständigem Setzen 327 von 327.
- Unit-Test: Die Materialliste „fehlt“ ist benötigt minus verbaut, nie negativ.
- GameTest: Der gespeicherte Stand übersteht Speichern und Laden der Weltdaten und wird beim Abbau des Reißbretts gelöscht.

## Manueller Test

1. Reißbrett öffnen, „Kleines Blockhäuschen“ markieren.
2. Erwartet: In der Mitte dreht sich nichts von selbst, das Haus ist von schräg vorn zu sehen.
3. Mit der Maus drehen und zoomen. Erwartet: flüssig, das Modell bleibt im Vorschau-Bereich.
4. Schichtregler auf 3 ziehen. Erwartet: Man sieht von oben in das Erdgeschoss mit Ofen, Werkbank und Esstisch.
5. Phase „Dach und Vordach“ ausblenden. Erwartet: Haus ohne Dach, die Galerie ist sichtbar.
6. Bauplan wählen, das Fundament bauen, Fenster wieder öffnen. Erwartet: Phase „Fundament“ bei 100 Prozent, Materialspalte „verbaut“ entsprechend.
7. Bei begonnenem Bau einen anderen Bauplan wählen. Erwartet: Rückfrage.
8. Mit der Blaupause 300 Blöcke weggehen (Baustelle nicht mehr geladen), Rechtsklick. Erwartet: Materialliste mit „verbaut“ und „fehlt“ und dem Hinweis auf das Alter des Stands.
