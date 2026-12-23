# 027: Multiplayer

**Meilenstein:** M4 Abschluss · **Hängt ab von:** 026

## Ziel

Die Mod läuft auf einem eigenständigen Server mit mehreren Spielern stabil und sicher.

## Aufgaben

1. Start auf dem eigenständigen Server prüfen: keine Client-Klasse wird geladen. Dazu einen automatischen Lauf einrichten, der `runServer` startet, auf „Done“ wartet und sauber beendet.
2. Alle Nachrichten vom Client noch einmal gegen Missbrauch prüfen: Entfernung, Dimension, Blocktyp, Wertebereiche, Häufigkeit (höchstens 10 Nachrichten je Sekunde und Spieler, danach verwerfen).
3. Gemeinsame Nutzung eines Reißbretts:
   - Auswahl und Platzierung gelten für alle. Ändert ein Spieler sie, sehen es alle sofort.
   - Jeder Spieler hat mit seiner Blaupause seine eigene Ansicht.
   - Haben zwei Spieler das Fenster offen, aktualisiert sich das Fenster des anderen bei einer Änderung.
4. Besitz und Rechte, einstellbar in der Server-Konfiguration:
   - `board_access`: `everyone` (Standard) oder `owner_and_ops`. Bei `owner_and_ops` darf nur der Aufsteller oder ein Operator Bauplan und Platzierung ändern. Ansehen und Blaupause nehmen darf jeder.
   - Der Aufsteller wird in der Block-Entity gespeichert (UUID).
5. Schutz-Mods respektieren: Vor jeder Änderung das NeoForge-Event für Block-Interaktion beachten, wie in Issue 016 begonnen.
6. Synchronisation prüfen:
   - Spieler tritt bei, während Baustellen existieren.
   - `/reload` bei verbundenen Spielern.
   - Baupläne aus Datapacks des Servers erscheinen bei allen Clients, ohne dass die Clients die Dateien haben.
   - Der Ordner `config/reissbrett/blueprints/` des Servers zählt, der des Clients wird auf einem Server ignoriert.
7. Fortschritt und Lagerbestände (`SiteProgressPayload`) nur an Spieler senden, die das Fenster offen haben.
8. Serverlast: Abgleich für den Fortschritt je Reißbrett höchstens einmal je Sekunde, Ergebnis für alle Betrachter teilen.
9. Mod-Version beim Verbinden prüfen: Client und Server brauchen dieselbe Netzwerk-Version. Die Version in der Registrierung der Nachrichten setzen.
10. Baumeister: Jeder Spieler mit Zugriff auf das Reißbrett darf Baumeister anwerben, pausieren und entlassen, bei `owner_and_ops` nur Aufsteller und Operatoren. Die Obergrenze je Reißbrett gilt für alle Spieler zusammen. Zusätzlich eine Obergrenze je Server in der Konfiguration (Standard 32).
11. Sprachtexte: Meldungen vom Server als übersetzbare Textkomponenten senden, damit jeder Client seine Sprache sieht.

## Nicht Teil dieses Issues

Teams, geteilte Ansicht für eine Gruppe, Server-seitige Baupläne mit Freischaltung.

## Akzeptanzkriterien

- [ ] Der eigenständige Server startet und läuft mit der Mod.
- [ ] Zwei Spieler bauen gemeinsam am Blockhäuschen und sehen jeweils ihre eigene Schicht.
- [ ] Ein Spieler ohne Recht kann bei `owner_and_ops` die Auswahl nicht ändern, auch nicht mit einer selbst gebauten Nachricht.

## Automatische Tests

- Automatischer Server-Start im Build.
- GameTests mit zwei simulierten Spielern: Rechteprüfung für Auswahl, Platzierung und Export. Begrenzung der Nachrichtenhäufigkeit.

## Manueller Test (zwei Clients, ein Server)

1. `./gradlew runServer` starten, zwei Clients verbinden (zweiter Client mit anderem Benutzernamen starten).
2. Spieler A setzt ein Reißbrett und wählt das Blockhäuschen. Erwartet: Spieler B sieht die Ghost-Blöcke sofort.
3. Beide nehmen eine Blaupause. A stellt Schicht 2 ein, B Phase „Dach“. Erwartet: Jeder sieht nur seine Ansicht.
4. A setzt einen Block. Erwartet: Bei B verschwindet der Ghost-Block.
5. Beide öffnen das Reißbrett, A verschiebt die Baustelle. Erwartet: Bei B aktualisieren sich Fenster und Welt.
6. `board_access` auf `owner_and_ops` stellen, Server neu starten. B versucht, den Bauplan zu wechseln. Erwartet: abgelehnt mit Meldung.
7. A wirbt einen Baumeister an. Erwartet: B sieht ihn arbeiten, die gesetzten Blöcke erscheinen bei beiden.
8. B trennt die Verbindung und verbindet neu. Erwartet: alles wie vorher.
