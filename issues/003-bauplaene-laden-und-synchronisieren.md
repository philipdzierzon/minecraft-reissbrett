# 003: Baupläne laden und synchronisieren

**Meilenstein:** M0 PoC · **Hängt ab von:** 002

## Ziel

Der Server lädt alle Baupläne beim Start und bei `/reload`. Der Client kennt danach dieselben Baupläne.

## Aufgaben

1. `BlueprintManager` als Reload-Listener auf dem Server (Registrierung über `AddReloadListenerEvent`). Er liest alle Dateien unter `data/*/reissbrett/blueprint/**/*.json` und zusätzlich `config/reissbrett/blueprints/*.json` mit dem Namensraum `local`.
2. Fehlerhafte Dateien überspringen, Fehler und Warnungen ins Log schreiben. Ein kaputter Bauplan darf das Laden der anderen nicht verhindern.
3. Zugriff: `BlueprintManager.get(level)` liefert die Verwaltung, `get(id)`, `all()`.
4. Netzwerk im Paket `network`:
   - `BlueprintListPayload` (Server an Client): alle Baupläne vollständig. Gesendet beim Einloggen und nach `/reload` (über `OnDatapackSyncEvent`).
   - Registrierung über `RegisterPayloadHandlersEvent`, Kodierung mit `StreamCodec`.
5. `ClientBlueprintCache` im Paket `client`: hält die empfangenen Baupläne, wird beim Verlassen der Welt geleert.
6. Befehl `/reissbrett list` (Berechtigungsstufe 0): listet ID, Name, Größe und Blockzahl aller Baupläne im Chat. Befehl `/reissbrett reload` (Stufe 2): lädt nur die Baupläne neu und synchronisiert.

## Technische Hinweise

- Die Größe einer einzelnen Nachricht ist begrenzt. Prüfe in der NeoForge-Doku, ob große Nachrichten automatisch geteilt werden. Für den PoC reicht eine Nachricht. Issue 015 stellt auf „Übersicht sofort, Inhalt bei Bedarf“ um, plane die Klassen so, dass das ohne Umbau der Aufrufer geht (der Cache liefert den Bauplan asynchron oder „noch nicht da“).
- Der Client darf nie direkt auf `BlueprintManager` zugreifen, auch nicht im Einzelspieler.

## Nicht Teil dieses Issues

Export, Import von Fremdformaten, Nachladen einzelner Baupläne bei Bedarf.

## Akzeptanzkriterien

- [ ] Nach dem Start enthält die Verwaltung `reissbrett:stone_cube`.
- [ ] Eine Datei in `config/reissbrett/blueprints/test.json` erscheint als `local:test`.
- [ ] Eine kaputte Datei erzeugt genau eine verständliche Fehlermeldung im Log und sonst keine Folgen.

## Automatische Tests

- GameTest: `BlueprintManager` enthält `reissbrett:stone_cube` mit 27 Blöcken.
- Unit-Test: `BlueprintListPayload` übersteht Kodieren und Dekodieren ohne Änderung (mit Steinwürfel und Blockhäuschen).

## Manueller Test

1. Welt im Kreativmodus starten, `/reissbrett list` eingeben.
2. Erwartet: eine Zeile „Steinwürfel, reissbrett:stone_cube, 3 × 3 × 3, 27 Blöcke“.
3. `docs/blueprints/kleines_blockhaeuschen.json` nach `run/config/reissbrett/blueprints/` kopieren, `/reissbrett reload` eingeben, dann `/reissbrett list`.
4. Erwartet: zusätzlich „Kleines Blockhäuschen, local:kleines_blockhaeuschen, 9 × 9 × 14, 329 Blöcke“.
