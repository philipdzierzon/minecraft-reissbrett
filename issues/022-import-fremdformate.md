# 022: Import von Fremdformaten

**Meilenstein:** M2 Bonus · **Hängt ab von:** 021

## Ziel

Vorhandene Bauvorlagen aus Vanilla-Strukturdateien und aus Litematica lassen sich als Baupläne nutzen.

## Aufgaben

1. Ordner `config/reissbrett/import/`. Dateien dort werden beim Laden der Baupläne erkannt und als Baupläne mit dem Namensraum `import` bereitgestellt, ohne dass die Originaldatei verändert wird.
2. **Vanilla `.nbt`** (Konstruktionsblock): mit den Vanilla-Klassen für komprimiertes NBT und `StructureTemplate` lesen. Palette und Blockliste übernehmen, Konstruktionsblöcke, Konstruktionsleere und Luft weglassen.
3. **Litematica `.litematic`**: komprimiertes NBT mit Regionen, je Region eine Palette und ein bitgepacktes Feld der Blockzustände. Eigener Leser, keine Abhängigkeit zur Litematica-Mod.
   - Mehrere Regionen werden zu einem Bauplan zusammengeführt, jede Region wird eine Phase mit dem Namen der Region.
   - Negative Regionsgrößen und Versätze richtig behandeln.
   - Format vor der Umsetzung anhand der öffentlichen Litematica-Quellen und zwei echter Beispieldateien prüfen, die Erkenntnisse in `docs/import.md` festhalten.
4. Gemeinsame Nachbearbeitung `ImportNormalizer`:
   - Auf `[0, 0, 0]` normalisieren, `size` bestimmen.
   - Nur bedeutsame Eigenschaften behalten (gleiche Liste wie beim Export in Issue 021).
   - `front` gleich `south`, `ground_level` gleich 0, eine Phase „Gesamt“, sofern das Format nichts Besseres hergibt.
   - Blöcke aus fehlenden Mods als unbekannte Blöcke übernehmen.
   - Zu große Vorlagen mit klarer Meldung ablehnen.
5. Begleitdatei: Liegt neben `haus.litematic` eine `haus.meta.json`, überschreibt sie `name`, `description`, `front`, `ground_level` und kann Phasen nach Höhenbereichen oder Quadern festlegen. Format in `docs/import.md` beschreiben.
6. Befehl `/reissbrett convert <datei>` (Stufe 2): schreibt die importierte Vorlage als eigenes JSON nach `config/reissbrett/blueprints/`, damit man sie von Hand in Phasen aufteilen kann.
7. Versionsunterschiede: Alte Vorlagen enthalten Blöcke und Eigenschaften älterer Minecraft-Versionen. Über die Datenversion der Datei die Vanilla-Datenkonvertierung anwenden, wenn das mit vertretbarem Aufwand geht. Sonst nicht auflösbare Blöcke als unbekannt führen und die Zahl melden.

## Technische Hinweise

- Die Leser liefern ein neutrales Zwischenmodell (Größe, Liste aus Position und Blockzustand-Text, Regionsname). `ImportNormalizer` macht daraus einen `Blueprint`. So bleiben die Leser ohne Spielstand testbar.
- Testdateien für `.litematic` selbst erzeugen oder nur solche mit passender Lizenz ins Repository legen.
- `.schem` (Sponge, WorldEdit) ist nicht Teil des Plans. Der Aufbau hier soll einen dritten Leser später leicht machen.

## Nicht Teil dieses Issues

Export in Fremdformate, Import von Wesen und Kisteninhalten.

## Akzeptanzkriterien

- [ ] Eine mit dem Konstruktionsblock gespeicherte Struktur erscheint als Bauplan und lässt sich vollständig nachbauen (Abgleich 100 Prozent).
- [ ] Eine `.litematic`-Datei mit zwei Regionen erscheint als Bauplan mit zwei Phasen.
- [ ] Eine beschädigte Datei erzeugt eine verständliche Fehlermeldung und stört die anderen Baupläne nicht.

## Automatische Tests

- Unit-Tests für das Entpacken des bitgepackten Felds mit verschiedenen Bitbreiten, auch über Wortgrenzen.
- Unit-Tests für Regionen mit negativer Größe.
- GameTest: Blockhäuschen setzen, als Vanilla-Struktur speichern, importieren, mit dem Original vergleichen.
- Unit-Test: Begleitdatei überschreibt Name und teilt Phasen nach Höhe.

## Manueller Test

1. Im Kreativmodus ein kleines Gebäude mit dem Konstruktionsblock speichern, die `.nbt`-Datei aus dem Weltordner nach `config/reissbrett/import/` kopieren, `/reissbrett reload`.
2. Erwartet: Der Bauplan steht in der Liste des Reißbretts.
3. Eine `.litematic`-Datei aus dem Netz in den Import-Ordner legen, neu laden.
4. Erwartet: wählbar, Vorschau sieht richtig aus, Treppen und Türen sind richtig gedreht.
5. `/reissbrett convert <datei>` ausführen. Erwartet: JSON-Datei im Blueprints-Ordner, wählbar als `local:…`.
