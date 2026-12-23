# 001: Projekt aufsetzen

**Meilenstein:** M0 PoC · **Hängt ab von:** nichts

## Ziel

Ein leeres, baubares NeoForge-Mod-Projekt für Minecraft 1.21.1, in dem Bauen, Unit-Tests und GameTests per Kommandozeile laufen.

## Aufgaben

1. Projekt aus der Vorlage `NeoForgeMDKs/MDK-1.21.1-ModDevGradle` erzeugen. Versionen von NeoForge, ModDevGradle und Parchment aus der Vorlage übernehmen.
2. In `gradle.properties` setzen: `mod_id=reissbrett`, `mod_name=Reißbrett`, `mod_group_id=de.pdzierzon.reissbrett`, Version `0.1.0`, Autor `phdzrn`, Lizenz `PolyForm-Noncommercial-1.0.0`.
3. Beispielcode der Vorlage entfernen. Hauptklasse `de.pdzierzon.reissbrett.Reissbrett` mit `@Mod("reissbrett")`, Konstante `MOD_ID` und Hilfsmethode `id(String path)` für `ResourceLocation`.
4. Client-Einstieg `de.pdzierzon.reissbrett.client.ReissbrettClient`, nur auf dem Client geladen.
5. Paketstruktur laut `CLAUDE.md` anlegen (leere Pakete mit `package-info.java`).
6. Unit-Tests einrichten: JUnit 5 und der `unitTest`-Block von ModDevGradle, damit Tests Minecraft-Register nutzen können. Ein Beispieltest prüft, dass `Blocks.STONE` in der Registry auflösbar ist.
7. GameTests einrichten: Run `gameTestServer` in `build.gradle`, eine leere Strukturvorlage und ein trivialer GameTest, der sofort besteht.
8. Sprachdateien `assets/reissbrett/lang/de_de.json` und `en_us.json` anlegen.
9. Lizenz: Datei `LICENSE` mit dem unveränderten Originaltext der PolyForm Noncommercial License 1.0.0 (von polyformproject.org holen, nicht aus dem Gedächtnis schreiben). `CONTRIBUTING.md`: Beiträge stehen unter derselben Lizenz, der Projektinhaber darf Spenden annehmen. In der `README.md` ein Abschnitt „Lizenz“ in einfachen Worten: Quellcode offen, keine kommerzielle Nutzung, Aufnahme in kostenlose Modpacks erlaubt. Die Lizenz nicht ohne Rückfrage ändern.
10. `.gitignore`, `README.md` (kurz: was die Mod ist, wie man baut), `docs/testprotokoll.md` mit Tabellenkopf (Issue, Schritt, Ergebnis, Datum).
11. GitHub-Workflow `.github/workflows/build.yml`: führt bei jedem Push und jedem Pull Request `./gradlew build runGameTestServer` mit Java 21 aus und lädt das Jar als Artefakt hoch.
12. Vorlage für Pull Requests (`.github/pull_request_template.md`): Issue-Nummer, erfüllte Akzeptanzkriterien, offene manuelle Tests.

## Nicht Teil dieses Issues

Blöcke, Items, Inhalte jeder Art.

## Akzeptanzkriterien

- [ ] `./gradlew build` läuft durch, das Jar liegt in `build/libs/`.
- [ ] `./gradlew runGameTestServer` läuft durch und beendet sich mit Code 0.
- [ ] `./gradlew runServer` startet ohne Absturz (EULA in `run/eula.txt` akzeptieren) und lässt sich mit `stop` beenden.
- [ ] Im Projekt steht kein Beispielcode der Vorlage mehr.
- [ ] `LICENSE` enthält den Originaltext, die Lizenzangabe in `neoforge.mods.toml` und `gradle.properties` stimmt damit überein.
- [ ] Der GitHub-Workflow läuft für den ersten Pull Request grün durch.

## Manueller Test

1. `./gradlew runClient` ausführen.
2. Im Hauptmenü auf „Mods“ klicken.
3. Erwartet: „Reißbrett“ steht mit Version 0.1.0 in der Liste.
