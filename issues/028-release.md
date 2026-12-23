# 028: Release

**Meilenstein:** M4 Abschluss · **Hängt ab von:** 027

## Ziel

Die Mod ist als Version 1.0.0 veröffentlichungsfähig: richtige Texturen, vollständige Texte, Dokumentation, sauberes Jar.

## Aufgaben

1. Texturen und Modelle: Platzhalter für Reißbrett, Blaupause, Arbeitsvertrag und Baumeister durch endgültige Texturen ersetzen. Das Reißbrett zeigt auf der Platte ein Blatt mit Linien, sobald ein Bauplan gewählt ist (zweites Modell über eine Blockeigenschaft `has_blueprint`). Mod-Logo für die Mod-Liste.
2. Sprachdateien: `de_de` und `en_us` vollständig und gleich im Umfang. Ein Test vergleicht die Schlüssel beider Dateien.
3. Metadaten in `neoforge.mods.toml`: Name, Beschreibung, Autor, Lizenz (wie in `LICENSE`, auf Modrinth und CurseForge als eigene Lizenz mit Link eintragen), Links, optional ein Spendenlink, Abhängigkeiten mit Versionsbereich für NeoForge 21.1.
4. Konfiguration durchsehen: jede Option mit Kommentar, sinnvolle Grenzen, getrennt nach Client und Server.
5. Dokumentation:
   - `README.md`: was die Mod kann, Bilder, Installation, Kurzanleitung.
   - `docs/anleitung.md` aus Issue 017 aktualisieren.
   - `docs/bauplaene-erstellen.md` und `docs/bauplan-format.md` auf Stand bringen.
   - `CHANGELOG.md`.
6. Mitgelieferte Baupläne: Steinwürfel in einen Namensraum `reissbrett:debug/` verschieben und nur im Entwicklungsmodus oder per Konfiguration zeigen. Das Blockhäuschen bleibt als Beispiel.
7. Erfolge (Advancements), klein gehalten: „Erster Entwurf“ (Reißbrett hergestellt), „Maßarbeit“ (ersten Bauplan zu 100 Prozent gebaut), „Viele Hände“ (ersten Baumeister angeworben). Dafür ein eigener Auslöser, den der Server feuert, wenn der Fortschritt 100 Prozent erreicht.
8. Rezeptbuch: Das Rezept des Reißbretts wird freigeschaltet, sobald der Spieler Papier hat.
9. Aufräumen: Debug-Befehle hinter Stufe 2 oder Entwicklungsmodus, keine Log-Ausgaben im Normalbetrieb, keine ungenutzten Klassen.
10. Verträglichkeit kurz prüfen und in `docs/kompatibilitaet.md` festhalten: Start zusammen mit Sodium oder Embeddium, mit einem Shader-Paket über Iris, mit JEI. Bekannte Einschränkungen notieren, nichts verbiegen.
11. Veröffentlichung vorbereiten: Gradle-Aufgabe oder Workflow für Modrinth und CurseForge, ausgelöst von Hand. Texte und Bilder für die Projektseiten als Entwurf in `docs/store/`. Die Veröffentlichung selbst macht der Mensch.
12. Version `1.0.0`.

## Nicht Teil dieses Issues

Portierung auf andere Minecraft-Versionen oder Fabric.

## Akzeptanzkriterien

- [ ] Ein frischer NeoForge-1.21.1-Client und -Server starten nur mit dem Jar dieser Mod.
- [ ] Keine fehlenden Texturen (schwarz-violett) und keine rohen Sprachschlüssel im Spiel.
- [ ] Build, Unit-Tests und GameTests sind grün.

## Automatische Tests

- Unit-Test: gleiche Schlüsselmengen in `de_de.json` und `en_us.json`.
- GameTest: Der Auslöser für „Maßarbeit“ feuert, wenn der Steinwürfel vollständig gesetzt ist.

## Manueller Test

1. Das Jar in eine frische NeoForge-Installation außerhalb der Entwicklungsumgebung legen (Launcher-Profil mit NeoForge 21.1), Spiel starten.
2. Neue Überlebenswelt, Papier aufsammeln. Erwartet: Das Rezept erscheint im Rezeptbuch.
3. Reißbrett herstellen. Erwartet: Erfolg „Erster Entwurf“, neue Textur.
4. Bauplan wählen. Erwartet: Auf der Platte des Reißbretts liegt ein Blatt.
5. Sprache auf Englisch stellen. Erwartet: alle Texte englisch, kein Schlüssel im Klartext.
6. Den gesamten Ablauf aus Issue 017 in Kurzform wiederholen.
7. Mit Sodium oder Embeddium und einem Shader starten. Ergebnis in `docs/kompatibilitaet.md` eintragen.
