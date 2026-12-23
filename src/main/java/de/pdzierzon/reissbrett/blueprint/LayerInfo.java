package de.pdzierzon.reissbrett.blueprint;

import java.util.Optional;
import net.minecraft.network.chat.Component;

/** Optional name and description of the layer at height {@code y}. */
public record LayerInfo(int y, Optional<Component> name, Optional<Component> description) {
}
