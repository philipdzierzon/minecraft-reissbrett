package de.pdzierzon.reissbrett.blueprint;

import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;

/** A construction phase. Its blocks keep the order of the file. */
public record Phase(String id, Component name, Optional<Component> description, List<BlueprintBlock> blocks) {
    public Phase {
        blocks = List.copyOf(blocks);
    }
}
