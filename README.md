# Reißbrett

Eine Minecraft-Mod, die Spielern hilft, Baupläne exakt umzusetzen. Ein Reißbrett-Block stellt einen Bauplan bereit, zeigt die Materialliste und blendet das Gebäude als teiltransparente Blöcke in die Welt ein. Mit der Blaupause in der Hand wechselt der Spieler Schicht, Phase und Ansicht und sieht unterwegs, was noch zu sammeln ist. Als Bonus setzen angeworbene Baumeister die Blöcke selbst.

Für Minecraft 1.21.1 mit NeoForge 21.1.x. Die Mod ist in Entwicklung, bisher steht nur das Grundgerüst.

## Bauen

Nötig ist ein JDK 21. Gradle lädt der mitgelieferte Wrapper, der erste Lauf dauert einige Minuten.

| Zweck | Befehl |
|---|---|
| Bauen und Unit-Tests, das Jar liegt danach in `build/libs/` | `./gradlew build` |
| GameTests ohne Fenster | `./gradlew runGameTestServer` |
| Spiel mit der Mod starten | `./gradlew runClient` |
| Server starten, vorher die EULA in `run/eula.txt` akzeptieren | `./gradlew runServer` |

Unit-Tests liegen in `src/test`, GameTests und ihre Strukturvorlagen in `src/gametest`. Beides kommt nicht ins Jar. Manuelle Tests stehen in [`docs/testprotokoll.md`](docs/testprotokoll.md).

## Lizenz

Reißbrett steht unter der [PolyForm Noncommercial License 1.0.0](LICENSE). In einfachen Worten:

- Der Quellcode ist offen: Du darfst ihn lesen, verändern und weitergeben.
- Kommerzielle Nutzung ist nicht erlaubt.
- Die Aufnahme in kostenlose Modpacks ist ausdrücklich erlaubt.

Verbindlich ist der Text in [`LICENSE`](LICENSE). Hintergründe stehen unter [Hinweis zur Lizenz](#hinweis-zur-lizenz), Regeln für Beiträge in [`CONTRIBUTING.md`](CONTRIBUTING.md). Die Build-Grundlage stammt aus der NeoForge-Vorlage, deren MIT-Lizenz in [`TEMPLATE_LICENSE.txt`](TEMPLATE_LICENSE.txt) steht.

# Implementierungsplan

## Festgelegt

| Thema | Entscheidung |
|---|---|
| Minecraft | 1.21.1, Java 21 |
| Mod-Loader | NeoForge 21.1.x, Build mit ModDevGradle |
| Mod-ID und Paket | `reissbrett`, `de.pdzierzon.reissbrett` |
| Lizenz | PolyForm Noncommercial 1.0.0: Quellcode offen, keine kommerzielle Nutzung. Aufnahme in kostenlose Modpacks erlaubt. |
| Repository | GitHub, mit automatischem Build bei jedem Push |
| Multiplayer | Erst Einzelspieler. Der Code trennt Client und Server von Anfang an sauber, der Test auf einem eigenen Server kommt in Issue 027. |
| Bauplan-Format | Eigenes JSON-Format, siehe `docs/bauplan-format.md` |
| Fremdformate | Vanilla `.nbt` und Litematica `.litematic` in Issue 022, kein `.schem` |
| Blaupause | Kostenlos, an ein Reißbrett gebunden, zeigt auch unterwegs den Materialbedarf |
| Ghost-Blöcke | Auch ohne Blaupause sichtbar |
| Blöcke setzen | Reißbrett und Blaupause sind Sichthilfen. Blöcke setzen nur die Baumeister (Issues 023 bis 026). |
| Erster Meilenstein | PoC mit 3 × 3 × 3 Steinwürfel (Issues 001 bis 009) |

## So arbeitet Claude Code mit diesem Plan

1. `CLAUDE.md` ins Wurzelverzeichnis des Repositorys legen, den Ordner `docs/` ebenfalls.
2. Die [GitHub-Issues](https://github.com/philipdzierzon/minecraft-reissbrett/issues) der Reihe nach abarbeiten: ein Issue, ein Branch, ein Pull Request. Kein Vorgriff auf spätere Issues.
3. Jedes Issue endet mit grünem `./gradlew build` und grünem `./gradlew runGameTestServer`.
4. Die Issues 009 und 017 sind Haltepunkte. Dort testest du im Spiel und gibst Rückmeldung, bevor es weitergeht.

## Meilensteine

### M0: PoC mit Steinwürfel

| Nr. | Issue | Manueller Test |
|---|---|---|
| 001 | Projekt aufsetzen | Spiel startet |
| 002 | Bauplan-Format und Datenmodell | nein |
| 003 | Baupläne laden und synchronisieren | Befehl im Spiel |
| 004 | Reißbrett-Block | ja |
| 005 | Reißbrett-GUI: Auswahl und Materialliste | ja |
| 006 | Ghost-Rendering | ja |
| 007 | Abgleich und Einfärbung | ja |
| 008 | Blaupause-Item | ja |
| 009 | **Haltepunkt:** PoC-Abnahme | vollständiges Protokoll |

### M1: Das Blockhäuschen

| Nr. | Issue | Manueller Test |
|---|---|---|
| 010 | Blockzustände, Drehung, Materialregeln | ja |
| 011 | Phasen und Schichten, Unterwegs-Ansicht der Blaupause | ja |
| 012 | Baustelle und HUD | ja |
| 013 | Reißbrett-GUI: Vorschau und Fortschritt | ja |
| 014 | Platzierung anpassen | ja |
| 015 | Render-Performance | ja |
| 016 | Robustheit und Randfälle | ja |
| 017 | **Haltepunkt:** Abnahme Blockhäuschen | vollständiges Protokoll |

### M2: Bonus rund ums Material

| Nr. | Issue | Manueller Test |
|---|---|---|
| 018 | Material aus Nachbarinventaren | ja |
| 019 | Crafting-Auflösung | ja |
| 020 | Baustellenvorbereitung | ja |
| 021 | Bauplan-Export | ja |
| 022 | Import von Fremdformaten | ja |

### M3: Baumeister

| Nr. | Issue | Manueller Test |
|---|---|---|
| 023 | Baumeister: Entity und Anwerben | ja |
| 024 | Baumeister: Material holen, bauen, essen | ja |
| 025 | Baumeister: Gerüste | ja, langer Test |
| 026 | Baumeister: Anzeige, Steuerung, Randfälle | ja |

### M4: Abschluss

| Nr. | Issue | Manueller Test |
|---|---|---|
| 027 | Multiplayer | ja, mit Server |
| 028 | Release | ja |

## Annahmen

Diese Punkte standen nicht in den Anforderungen. Ich habe sie so festgelegt, dass der Plan vollständig ist. Jede lässt sich ändern, die betroffenen Issues stehen dabei. Von dir bestätigte Punkte sind markiert.

### Reißbrett und Blaupause

| Nr. | Annahme | Betrifft |
|---|---|---|
| A1 | **Bestätigt.** Mod-ID `reissbrett`, Anzeigename „Reißbrett“, Paket `de.pdzierzon.reissbrett`. Autor `phdzrn`. | 001 |
| A2 | **Geändert.** Reißbrett und Blaupause setzen keine Blöcke. Baumeister setzen Blöcke und verbrauchen dabei echtes Material. | 023 bis 026 |
| A3 | Ein Reißbrett ist genau eine Baustelle mit genau einem gewählten Bauplan. Der Zustand liegt im Block. | 004 |
| A4 | Ansicht, Schicht, Phase und Sichtbarkeit liegen auf der Blaupause, also pro Spieler und nicht pro Reißbrett. | 008, 011 |
| A5 | **Bestätigt und erweitert.** Die Blaupause gibt es kostenlos per Knopf im Reißbrett, gebunden an dieses Reißbrett, es darf mehrere geben. Sie zeigt überall, auch fern der Baustelle, was noch zu sammeln ist. | 008, 011, 013, 018 |
| A6 | **Bestätigt.** Ghost-Blöcke sieht jeder in der Nähe, auch ohne Blaupause, in der Gesamtansicht. Wer eine Blaupause dabeihat, sieht deren Ansicht. | 006, 008 |
| A7 | Das Gebäude steht hinter dem Reißbrett, mittig, mit der Vorderseite zum Reißbrett und einem Block Abstand. Versatz und Drehung sind ab Issue 014 einstellbar. | 004, 014 |
| A8 | Leere Zellen im Volumen des Bauplans müssen frei sein. Steht dort etwas, wird es als „im Weg“ markiert. Gras, Blumen und Schnee zählen nicht. Der Boden unter dem Bauplan wird nicht geprüft. | 007 |
| A9 | Eigenschaften eines Blocks, die der Bauplan nicht nennt, werden nicht verglichen. So spielen Zaunverbindungen oder Treppenecken keine Rolle. | 002, 010 |
| A10 | Baupläne kommen aus drei Quellen: aus der Mod selbst, aus Datapacks und aus dem Ordner `config/reissbrett/blueprints/`. Exporte landen im Config-Ordner. | 003, 021 |
| A11 | Maximalgröße eines Bauplans in Version 1: 64 × 64 × 64 Blöcke, in der Konfiguration änderbar. | 002, 015 |
| A12 | Rezept für das Reißbrett: oben zwei Papier, Mitte zwei Bretter, unten zwei Stöcke. | 004 |
| A13 | Texturen sind zunächst einfache Platzhalter, die Claude Code erzeugt. | 004, 028 |
| A14 | Sprachen: Deutsch und Englisch. | alle |
| A15 | Farben: fehlt = neutral, falscher Block = rot, falsche Ausrichtung = orange, im Weg = violett. Richtig gesetzte Blöcke werden nicht überlagert. | 007 |

### Baumeister

| Nr. | Annahme | Betrifft |
|---|---|---|
| A16 | **Bestätigt und erweitert.** Ein Baumeister wird mit dem Item „Arbeitsvertrag“ angeworben (Rezept: Papier, Brot, Feder), per Rechtsklick auf ein Reißbrett mit gewähltem Bauplan. Entlassen wird er im Reißbrett per Knopf, der Vertrag kommt zurück. | 023, 026 |
| A17 | Höchstens 3 Baumeister je Reißbrett, in der Konfiguration änderbar. | 023 |
| A18 | **Bestätigt.** Baumeister nehmen keinen Schaden und werden von Monstern nicht angegriffen. | 023 |
| A19 | **Bestätigt.** Nahrung zählt nach Sättigungswert: Hungerpunkte des Items mal 3 Blöcke (Kartoffel 3, Möhre 9, Brot 15, Steak 24), Faktor konfigurierbar. Jedes essbare Item zählt, außer schädlichen und goldenen Äpfeln (per Tag änderbar). | 024, 026 |
| A20 | **Bestätigt.** Baumeister setzen nur fertige Bauteile aus dem Lager. Sie stellen nichts her und schmelzen nichts. | 024 |
| A21 | **Bestätigt.** Baumeister tragen kein Gelände ab und entfernen keine falschen Blöcke. Sie melden Hindernisse. | 024, 026 |
| A22 | Baumeister arbeiten Tag und Nacht, aber nur in geladenen Chunks. | 024 |
| A23 | Gerüstbau kostet keine Nahrung. Gerüstmaterial (Erde, Leitern) kommt aus dem Lager und geht nach dem Abbau dorthin zurück. | 025 |
| A24 | Das Lager der Baumeister sind dieselben Kisten, die das Reißbrett für die Materialübersicht liest. | 018, 024 |

## Offene Fragen an dich

Keine. Alle Annahmen ohne Markierung „Bestätigt“ gelten, bis du sie änderst.

## Hinweis zur Lizenz

Dein Wunsch: Der Quellcode bleibt offen, niemand außer dir darf das Projekt kommerziell nutzen. Gewählt ist PolyForm Noncommercial 1.0.0. Das ist keine Rechtsberatung, zur Einordnung:

- „Open Source“ im strengen Sinn (Definition der Open Source Initiative) erlaubt kommerzielle Nutzung immer. Eine Lizenz mit Verbot kommerzieller Nutzung heißt deshalb meist „source available“. Der Code ist trotzdem öffentlich, lesbar und veränderbar.
- **PolyForm Noncommercial 1.0.0** ist für Software geschrieben und verbietet kommerzielle Nutzung. Sie ist die Lizenz dieses Projekts (SPDX-Kennung `PolyForm-Noncommercial-1.0.0`).
- **CC BY-NC-SA 4.0** verbietet kommerzielle Nutzung und verlangt, dass Abwandlungen unter derselben Lizenz bleiben. Creative Commons selbst rät für Software davon ab, einige Mods nutzen sie trotzdem.
- **GPL-3.0** ist echtes Open Source und hält Abwandlungen offen, erlaubt aber kommerzielle Nutzung.
- Als alleiniger Urheber bist du an deine eigene Lizenz nicht gebunden. Ein Spendenknopf ist für dich also möglich. Sobald andere Code beitragen, sollte `CONTRIBUTING.md` regeln, dass ihre Beiträge unter derselben Lizenz stehen und du Spenden annehmen darfst.
- Modpacks: Die Aufnahme in kostenlose Modpacks ist ausdrücklich erlaubt. Issue 001 schreibt das in die README des Repositorys.

## Dateien in diesem Paket

- `CLAUDE.md`: Arbeitsregeln für Claude Code.
- `docs/bauplan-format.md`: Spezifikation des Bauplan-Formats, Version 1.
- `docs/blueprints/stone_cube.json`: der Steinwürfel für den PoC.
- `docs/blueprints/kleines_blockhaeuschen.json`: dein Haus als Bauplan, mit 5 Phasen, 9 Schichten und 329 Blöcken.

Die Issues 001 bis 028 liegen als [GitHub-Issues](https://github.com/philipdzierzon/minecraft-reissbrett/issues) im Repository, die GitHub-Nummern stimmen mit den Plannummern überein.
