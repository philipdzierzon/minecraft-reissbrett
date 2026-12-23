# Reißbrett

Eine Minecraft-Mod, die Spielern hilft, Baupläne exakt umzusetzen. Ein Reißbrett-Block stellt einen Bauplan bereit, zeigt die Materialliste und blendet das Gebäude als teiltransparente Blöcke in die Welt ein. Mit der Blaupause in der Hand wechselt der Spieler Schicht, Phase und Ansicht und sieht unterwegs, was noch zu sammeln ist. Als Bonus setzen angeworbene Baumeister die Blöcke selbst.

Für Minecraft 1.21.1 mit NeoForge 21.1.x. Die Mod ist in Entwicklung. Bisher gibt es das Reißbrett, die Ghost-Blöcke mit Abgleich und die Blaupause mit Gesamt- und Schichtansicht. Phasen, die Unterwegs-Ansicht und die Baumeister folgen.

## Bauen

Nötig ist ein JDK 21. Gradle lädt der mitgelieferte Wrapper, der erste Lauf dauert einige Minuten.

| Zweck | Befehl |
|---|---|
| Bauen und Unit-Tests, das Jar liegt danach in `build/libs/` | `./gradlew build` |
| GameTests ohne Fenster | `./gradlew runGameTestServer` |
| Spiel mit der Mod starten | `./gradlew runClient` |
| Server starten, vorher die EULA in `run/eula.txt` akzeptieren | `./gradlew runServer` |

Unit-Tests liegen in `src/test`, GameTests und ihre Strukturvorlagen in `src/gametest`. Beides kommt nicht ins Jar. Manuelle Tests stehen in [`docs/testprotokoll.md`](docs/testprotokoll.md).

Meilensteine, Entscheidungen und Annahmen stehen im [Implementierungsplan](docs/implementierungsplan.md).

## Lizenz

Reißbrett steht unter der [PolyForm Noncommercial License 1.0.0](LICENSE). In einfachen Worten:

- Der Quellcode ist offen: Du darfst ihn lesen, verändern und weitergeben.
- Kommerzielle Nutzung ist nicht erlaubt.
- Die Aufnahme in kostenlose Modpacks ist ausdrücklich erlaubt. Kostenlos heißt: Spieler zahlen nichts für das Modpack. Das gilt auch, wenn die Autoren des Modpacks von der Plattform Werbeanteile erhalten, zum Beispiel bei CurseForge oder Modrinth.

Verbindlich ist der Text in [`LICENSE`](LICENSE). Hintergründe stehen unter [Hinweis zur Lizenz](docs/implementierungsplan.md#hinweis-zur-lizenz), Regeln für Beiträge in [`CONTRIBUTING.md`](CONTRIBUTING.md). Die Build-Grundlage stammt aus der NeoForge-Vorlage, deren MIT-Lizenz in [`TEMPLATE_LICENSE.txt`](TEMPLATE_LICENSE.txt) steht.
