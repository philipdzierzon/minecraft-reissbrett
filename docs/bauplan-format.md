# Bauplan-Format, Version 1

Ein Bauplan ist eine JSON-Datei in UTF-8. Beispiele liegen in `docs/blueprints/`.

## Ablageorte und IDs

| Quelle | Pfad | ID |
|---|---|---|
| Mod und Datapacks | `data/<namespace>/reissbrett/blueprint/<pfad>.json` | `<namespace>:<pfad>` |
| Lokaler Ordner, auch Unterordner | `config/reissbrett/blueprints/<pfad>.json` | `local:<pfad>` |

Dateinamen bestehen aus `a-z`, `0-9`, `_`, `-`, `/`. Bei gleicher ID gewinnt das Datapack mit der höheren Priorität, wie bei Vanilla-Ressourcen. Der Namensraum `local` ist für den lokalen Ordner reserviert, deshalb können sich lokale Baupläne und Datapacks nicht überschneiden. Baupläne eines Datapacks unter `local` werden abgelehnt, jedes Datapack nutzt einen eigenen Namensraum.

Ist eine Datei beim Neuladen (`/reissbrett reload` oder `/reload`) nicht mehr gültig, gilt bis zum Neustart ihre letzte gültige Fassung weiter, und das Reißbrett weist darauf hin. Eine gelöschte Datei entfernt den Bauplan. Eine kaputte Datei ohne gültige Fassung steht in der Liste am Reißbrett als „Datei kaputt“ und ist nicht wählbar.

## Koordinaten

- Alle Koordinaten sind ganzzahlig und liegen im Bereich `0 … size − 1`.
- `x` wächst nach Osten, `y` nach oben, `z` nach Süden, wie in Minecraft.
- Der Bauplan ist auf `[0, 0, 0]` normalisiert: In jeder Achse gibt es mindestens einen Block bei 0.
- Eine Schicht ist die Menge aller Blöcke mit gleichem `y`. Schicht 0 ist die unterste.

## Felder

```json
{
  "format_version": 1,
  "name": "Kleines Blockhäuschen",
  "description": "7 × 7 Blöcke, mit Galerie unterm Dach.",
  "author": "Claude",
  "size": [9, 9, 14],
  "front": "south",
  "ground_level": 1,
  "palette": [
    "minecraft:oak_planks",
    "minecraft:spruce_stairs[facing=east,half=bottom]",
    { "state": "minecraft:dirt_path", "item": "minecraft:dirt", "hint": "Mit der Schaufel klopfen." },
    { "state": "minecraft:poppy", "optional": true }
  ],
  "layers": [
    { "y": 0, "name": "Boden", "description": "Den Grundriss eine Schicht tief ausheben." }
  ],
  "phases": [
    {
      "id": "fundament",
      "name": "Fundament",
      "description": "Boden und Terrasse.",
      "blocks": [[1,0,1,0], [2,0,1,0]]
    }
  ]
}
```

| Feld | Pflicht | Bedeutung |
|---|---|---|
| `format_version` | ja | Immer `1`. Unbekannte Versionen werden mit klarer Fehlermeldung abgelehnt. |
| `name` | ja | Anzeigename. Text oder Vanilla-Textkomponente, zum Beispiel `{"translate": "…"}`. |
| `description` | nein | Kurzbeschreibung, gleiche Form wie `name`. |
| `author` | nein | Freitext. |
| `size` | ja | `[x, y, z]`, jeweils 1 bis 64 (Obergrenze konfigurierbar). |
| `front` | nein | Vorderseite des Gebäudes: `north`, `south`, `east`, `west`. Standard `south`. Diese Seite zeigt zum Reißbrett. |
| `ground_level` | nein | Index der Schicht, die auf Höhe des Reißbretts liegt. Standard `0`. Bei `1` liegt Schicht 0 im Boden. |
| `palette` | ja | Liste der vorkommenden Blockzustände, siehe unten. |
| `layers` | nein | Namen und Hinweise zu einzelnen Schichten. Schichten ohne Eintrag heißen „Schicht n“. |
| `phases` | ja | Mindestens eine Phase. Die Reihenfolge ist die Baureihenfolge. |
| `phases[].id` | ja | Eindeutig im Bauplan, `a-z`, `0-9`, `_`. |
| `phases[].name` | ja | Anzeigename. |
| `phases[].description` | nein | Hinweis zur Phase. |
| `phases[].blocks` | ja | Liste aus `[x, y, z, p]`. `p` ist der Index in `palette`. |

## Palette

Ein Eintrag ist entweder ein Blockzustand als Text oder ein Objekt.

**Blockzustand** in Vanilla-Schreibweise, wie im Befehl `/setblock`: `minecraft:oak_stairs[facing=east,half=bottom]`.

- Eigenschaften, die **nicht** genannt sind, werden beim Abgleich **nicht verglichen**. Für die Darstellung gilt der Standardwert des Blocks.
- Deshalb nennt ein Bauplan nur, was der Spieler beeinflusst: `facing`, `axis`, `half`, `type`, `open`, `hinge`, `lit`. Nicht nennen: `shape` bei Treppen, `north/east/south/west` bei Zäunen und Glasscheiben, `waterlogged`, `powered`, `type` bei Truhen.
- Luft steht nie in der Palette. Leere Zellen sind Luft.

**Objekt** mit zusätzlichen Angaben:

| Feld | Bedeutung |
|---|---|
| `state` | Blockzustand, Pflicht. |
| `item` | Item für die Materialliste, wenn es vom Block abweicht. Beispiel: Trampelpfad braucht `minecraft:dirt`. |
| `item_count` | Anzahl Items pro Block, Standard `1`. `0` nimmt den Block aus der Materialliste. |
| `optional` | `true`: Dekoration. Zählt nicht zum Fortschritt, steht in der Materialliste unter „Optional“. |
| `hint` | Kurzer Hinweis, den das HUD beim Anvisieren zeigt. |

## Automatische Materialregeln

Ohne Angabe in der Palette gilt:

1. Material ist das Item des Blocks (`Block.asItem()`), ein Stück pro Block.
2. Obere Hälfte von Türen und hohen Pflanzen (`half=upper`): 0 Stück.
3. Kopfteil von Betten (`part=head`): 0 Stück.
4. Doppelstufen (`type=double`): 2 Stück.
5. Wandvarianten zählen als das Standitem, zum Beispiel `wall_torch` als `torch`.
6. Hat ein Block kein Item und fehlt `item`, meldet der Parser eine Warnung mit Dateiname und Palette-Index.

## Gültigkeit

Der Parser lehnt einen Bauplan ab, wenn:

- ein Pflichtfeld fehlt oder `format_version` nicht `1` ist,
- eine Koordinate außerhalb von `size` liegt,
- eine Position mehrfach vorkommt, auch über Phasen hinweg,
- ein Palette-Index nicht existiert,
- eine Phasen-ID doppelt ist oder keine Phase existiert,
- ein `layers[].y` außerhalb der Höhe liegt oder doppelt vorkommt,
- ein Wert den falschen Typ hat oder außerhalb des erlaubten Bereichs liegt (`size`, `front`, `ground_level`, `phases[].id`, `item_count`),
- ein Blockzustand falsch geschrieben ist (zum Beispiel fehlende Klammer), NBT enthält oder Luft ist.

Der Parser warnt, lädt aber, wenn:

- ein Block, eine Eigenschaft oder ihr Wert unbekannt ist (zum Beispiel aus einer nicht installierten Mod). Der Block wird als Platzhalter „Unbekannter Block“ dargestellt und in der Materialliste mit seiner ID geführt.
- die Normalisierung auf `[0, 0, 0]` nicht stimmt oder `size` größer ist als nötig,
- das Item unter `item` unbekannt ist,
- der Bauplan keine Blöcke enthält.

Fehlermeldungen nennen immer Bauplan-ID, Feld und Grund.

## Drehung und Platzierung

Die Datei beschreibt den Bauplan ungedreht. Die Baustelle dreht ihn um die y-Achse so, dass `front` zum Reißbrett zeigt. Blockzustände werden mit `BlockState.rotate(Rotation)` mitgedreht. Die Regel für den Ursprung steht in Issue 004, einstellbarer Versatz in Issue 014.

## Künftige Versionen

Neue Pflichtfelder oder geänderte Bedeutung erhöhen `format_version`. Die Mod liest ältere Versionen weiter und schreibt beim Export immer die neueste.
