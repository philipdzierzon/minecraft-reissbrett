# Arbeitsregeln für dieses Repository

Mod „Reißbrett“ für Minecraft 1.21.1 auf NeoForge 21.1.x, Java 21, Build mit ModDevGradle. Überblick und Annahmen stehen in `docs/implementierungsplan.md`, das Bauplan-Format in `docs/bauplan-format.md`.

## Ablauf

- Arbeite die [GitHub-Issues](https://github.com/philipdzierzon/minecraft-reissbrett/issues) 001 bis 028 streng in Nummernreihenfolge ab. Ein Issue, ein Branch `issue/NNN-kurzname`, ein Pull Request.
- Lies vor jedem Issue die Abschnitte „Hängt ab von“ und „Nicht Teil dieses Issues“. Baue nichts, was ein späteres Issue liefert.
- Ein Issue ist fertig, wenn alle Akzeptanzkriterien erfüllt sind, `./gradlew build` und `./gradlew runGameTestServer` grün sind und die manuellen Testschritte in `docs/testprotokoll.md` als „offen, wartet auf Test im Spiel“ eingetragen sind.
- Issues mit dem Wort **Haltepunkt** im Titel: Baue das Jar, fasse zusammen, was zu testen ist, und halte an. Arbeite erst nach Rückmeldung weiter.
- Du kannst das Spielfenster nicht sehen. Alles Sichtbare (Rendering, GUI, HUD) prüft der Mensch. Sichere deshalb so viel Logik wie möglich über Unit-Tests und GameTests ab und halte Rendering-Code dünn.
- Wenn eine Anforderung unklar ist oder einer Annahme aus `docs/implementierungsplan.md` widerspricht: nachfragen, nicht raten.

## Befehle

| Zweck | Befehl |
|---|---|
| Bauen und Unit-Tests | `./gradlew build` |
| GameTests ohne Fenster | `./gradlew runGameTestServer` |
| Spiel starten (nur für den Menschen) | `./gradlew runClient` |
| Server starten | `./gradlew runServer` |
| Datengenerierung, falls genutzt | `./gradlew runData` |

## Technische Leitplanken

- **Versionen nicht raten.** Nimm NeoForge-, ModDevGradle- und Parchment-Versionen aus der aktuellen Vorlage `NeoForgeMDKs/MDK-1.21.1-ModDevGradle` und prüfe API-Namen gegen `https://docs.neoforged.net/docs/1.21.1/`. Die API-Namen in den Issues sind Hinweise aus dem Gedächtnis des Planers, keine Garantie.
- **Client und Server trennen.** Klassen unter `de.pdzierzon.reissbrett.client` dürfen nur vom Client geladen werden (`@EventBusSubscriber(value = Dist.CLIENT)` oder Aufruf aus Client-Setup). Gemeinsamer Code referenziert nie `net.minecraft.client.*`. Ein Start von `runServer` muss ohne Absturz durchlaufen.
- **Der Server ist die Wahrheit** für: welcher Bauplan an welchem Reißbrett gewählt ist, Platzierung der Baustelle, Inhalt der Baupläne. Der Client ist die Wahrheit für: Ansicht, Schicht, Phase, Sichtbarkeit (liegen auf dem Item).
- **Kernlogik ohne Welt testbar halten.** Parser, Drehung, Materialzählung, Abgleich und Ansichtsfilter sind reine Funktionen über Datenklassen und haben Unit-Tests.
- **Pakete** unter `de.pdzierzon.reissbrett`: `blueprint` (Datenmodell, Parser, Verwaltung), `site` (Platzierung, Abgleich), `block`, `item`, `network`, `client.render`, `client.gui`, `material` (Zählung, Rezepte), `io` (Export, Import), `entity` (Baumeister, ab Issue 023).
- **Sprache:** Code, Bezeichner und Kommentare auf Englisch. Texte im Spiel über Sprachdateien `de_de.json` und `en_us.json`, nie fest im Code.
- **Netzwerk:** Jede Nachricht vom Client wird auf dem Server geprüft (Entfernung zum Block, gültige Bauplan-ID, Wertebereiche).
- **Die Mod setzt für den Spieler keine Blöcke.** Reißbrett und Blaupause sind reine Sichthilfen. Die einzige Ausnahme sind die Baumeister ab Issue 023, die echtes Material aus Kisten verbrauchen.
- **Keine Mixins**, solange NeoForge-Events reichen. Falls doch eines nötig scheint: erst nachfragen.

## Begriffe

| Deutsch | Im Code | Bedeutung |
|---|---|---|
| Reißbrett | `DraftingTableBlock`, `DraftingTableBlockEntity` | Block, der einen Bauplan bereitstellt |
| Bauplan | `Blueprint` | Unveränderliche Vorlage aus einer Datei |
| Baustelle | `Site` | Ein Bauplan, in der Welt platziert: Ursprung, Drehung, Grenzen |
| Blaupause | `BlueprintItem` | Item, mit dem der Spieler die Ansicht steuert |
| Ghost-Block | `GhostRenderer` | Teiltransparente Darstellung eines Soll-Blocks |
| Schicht | `layer` | Alle Blöcke einer Höhe y |
| Phase | `phase` | Bauabschnitt, zum Beispiel „Dach“ |
| Abgleich | `SiteDiff`, `BlockStatus` | Vergleich Soll gegen Welt |
| Baumeister | `BuilderEntity` | NPC, der Blöcke aus dem Lager nach Bauplan setzt |
| Arbeitsvertrag | `WorkContractItem` | Item, mit dem ein Baumeister angeworben wird |
| Gerüst | `Scaffold` | Erde und Leitern, die ein Baumeister vorübergehend setzt |
