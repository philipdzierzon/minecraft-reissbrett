# 011: Phasen und Schichten

**Meilenstein:** M1 Blockhäuschen · **Hängt ab von:** 010

## Ziel

Der Spieler baut wahlweise nach Schichten, nach Phasen oder mit Gesamtansicht. Die Blaupause bekommt ein Auswahlfenster und frei belegbare Tasten.

## Aufgaben

1. Ansichtsmodi in `ViewFilter` vervollständigen:

   | Modus | Zeigt |
   |---|---|
   | `ALL` | alle Soll-Blöcke |
   | `LAYER` | Soll-Blöcke der gewählten Schicht, alle Phasen |
   | `PHASE` | Soll-Blöcke der gewählten Phase, alle Schichten |
   | `PHASE_LAYER` | Soll-Blöcke der gewählten Phase in der gewählten Schicht |

   In jedem Modus gilt: Abweichungen in bereits „abgeschlossenen“ Bereichen bleiben sichtbar (Schichten unter der gewählten, Phasen vor der gewählten). Bereiche danach sind ausgeblendet.
2. In `PHASE_LAYER` läuft die Schichtwahl nur über Schichten, in denen die Phase Blöcke hat.
3. Option „Nächste Schicht andeuten“ (Standard aus, je nach PoC-Rückmeldung): zeigt die folgende Schicht mit sehr geringem Alpha.
4. Automatisches Weiterschalten, abschaltbar: Ist die aktuelle Schicht oder Phase vollständig korrekt, erscheint der Text „Schicht 3 fertig“ und die Ansicht springt nach zwei Sekunden weiter.
5. `BlueprintItemScreen`: öffnet sich beim Rechtsklick mit der Blaupause in die Luft (ersetzt das Ein- und Ausblenden per Rechtsklick aus Issue 008). Inhalt:
   - Schalter „Ghost-Blöcke anzeigen“.
   - Modus als vier Knöpfe.
   - Liste der Phasen mit Name, Beschreibung und Fortschritt („18 von 55“), anklickbar.
   - Schichtwahl mit Minus, Plus und Schieberegler, dazu Name und Beschreibung der Schicht aus `layers`.
   - Materialliste für die aktuelle Auswahl (Schicht, Phase oder alles), nur noch fehlende Stückzahlen.
   - **Unterwegs-Ansicht:** Das Fenster öffnet sich auch außerhalb der Baustelle und in anderen Dimensionen. Dort zeigt es die Materialliste des Bauplans (gesamt und je Phase), damit der Spieler beim Sammeln nachsehen kann, was er braucht. Die Regler für Ansicht, Schicht und Phase sind dort ausgegraut. Das ersetzt den Text „Du bist nicht auf der Baustelle“ aus Issue 008 für den Rechtsklick. In diesem Issue zeigt die Unterwegs-Ansicht den Gesamtbedarf, die Spalten „verbaut“ und „im Lager“ kommen in den Issues 013 und 018.
6. Tastenbelegung über `RegisterKeyMappingsEvent`, in den Steuerungsoptionen unter der Kategorie „Reißbrett“:

   | Aktion | Standard |
   |---|---|
   | Ghost-Blöcke ein oder aus | `G` |
   | Modus wechseln | `M` |
   | Schicht oder Phase hoch | Bild auf |
   | Schicht oder Phase runter | Bild ab |

   Die Tasten wirken nur, wenn eine gebundene Blaupause im Inventar ist und der Spieler auf der Baustelle steht. Schleichen und Mausrad bleibt zusätzlich erhalten. In `PHASE` schaltet das Rad die Phase, in `PHASE_LAYER` die Schicht.
7. Die Komponente `view` um `PHASE_LAYER` und die Optionen erweitern. Alte Items aus dem PoC müssen weiter lesbar sein (Standardwerte für fehlende Felder).

## Nicht Teil dieses Issues

HUD-Anzeige, 3D-Vorschau im Reißbrett.

## Akzeptanzkriterien

- [ ] Alle vier Modi zeigen am Blockhäuschen genau die erwarteten Blöcke.
- [ ] Phasen erscheinen in der Reihenfolge aus der Datei: Fundament, Wände und Giebel, Innenausbau und Kamin, Dach und Vordach, Vorgarten.
- [ ] Alle Tasten sind in den Steuerungsoptionen änderbar.

## Automatische Tests

- Unit-Tests für `ViewFilter` am Blockhäuschen: Phase „fundament“ zeigt 55 Blöcke, „waende“ 92, „innenausbau“ 45, „dach“ 101, „garten“ 36. Schicht 0 zeigt 59 Blöcke (55 Fundament plus 4 Trampelpfad).
- Unit-Test: In `PHASE_LAYER` mit Phase „dach“ ist die unterste wählbare Schicht die mit Index 1 (Pfosten des Vordachs), Schicht 0 wird übersprungen.
- Unit-Test: Eine Komponente ohne die neuen Felder wird mit Standardwerten gelesen.

## Manueller Test

1. Blockhäuschen wählen, Blaupause nehmen, auf die Baustelle stellen.
2. Rechtsklick in die Luft. Erwartet: Fenster mit fünf Phasen und Schichtwahl.
3. Modus „Phase“, Phase „Dach und Vordach“ wählen. Erwartet: Nur Dach, Firstbalken und Vordach sind zu sehen.
4. Modus „Schicht“, Schicht 1 („Boden“). Erwartet: nur der Boden, im Fenster steht die Beschreibung der Schicht.
5. Modus „Phase und Schicht“, Phase „Wände“, mit Bild auf durch die Schichten gehen. Erwartet: Die Schichtwahl überspringt Schichten ohne Wandblöcke.
6. Taste `G` drücken. Erwartet: alles aus, noch einmal: alles an.
7. Schicht 1 vollständig bauen. Erwartet: Text „Schicht 1 fertig“, danach springt die Ansicht auf Schicht 2.
8. In den Steuerungsoptionen die Taste für „Schicht hoch“ ändern und testen.
9. 100 Blöcke von der Baustelle weggehen, Rechtsklick mit der Blaupause. Erwartet: Fenster mit der Materialliste des Blockhäuschens, die Regler für die Ansicht sind ausgegraut.
