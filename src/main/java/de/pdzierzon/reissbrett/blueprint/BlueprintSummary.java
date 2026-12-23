package de.pdzierzon.reissbrett.blueprint;

import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * What lists show about a blueprint, without its content.
 *
 * @param outdated the file is broken, this is its last valid version
 */
public record BlueprintSummary(ResourceLocation id, Component name, Vec3i size, int blockCount, boolean outdated) {
    public static BlueprintSummary of(Blueprint blueprint, boolean outdated) {
        return new BlueprintSummary(
                blueprint.id(), blueprint.name(), blueprint.size(), blueprint.blockCount(), outdated);
    }
}
