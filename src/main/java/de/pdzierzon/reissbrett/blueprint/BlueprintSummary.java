package de.pdzierzon.reissbrett.blueprint;

import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** What lists show about a blueprint, without its content. */
public record BlueprintSummary(ResourceLocation id, Component name, Vec3i size, int blockCount) {
    public static BlueprintSummary of(Blueprint blueprint) {
        return new BlueprintSummary(blueprint.id(), blueprint.name(), blueprint.size(), blueprint.blockCount());
    }
}
