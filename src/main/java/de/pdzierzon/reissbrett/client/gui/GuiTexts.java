package de.pdzierzon.reissbrett.client.gui;

import de.pdzierzon.reissbrett.material.StackCount;
import java.util.OptionalInt;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Texts and colors of the drafting table screen. */
final class GuiTexts {
    static final int WHITE = 0xFFFFFF;
    static final int GRAY = 0xA0A0A0;
    static final int GREEN = 0x80FF80;
    static final int RED = 0xFF7070;

    static final Component CHOSEN = translate("chosen");

    private GuiTexts() {
    }

    static MutableComponent translate(String key, Object... args) {
        return Component.translatable("gui.reissbrett.drafting_table." + key, args);
    }

    static Component size(Vec3i size) {
        return translate("size", size.getX(), size.getY(), size.getZ());
    }

    /** The short status for the list. */
    static Component status(BlueprintListEntry.Status status) {
        return switch (status) {
            case CURRENT -> Component.empty();
            case OUTDATED -> translate("status.outdated");
            case BROKEN -> translate("status.broken");
            case MISSING -> translate("status.missing");
        };
    }

    /** Explains the status in the details. */
    static Component notice(BlueprintListEntry.Status status) {
        return switch (status) {
            case CURRENT -> Component.empty();
            case OUTDATED -> translate("notice.outdated");
            case BROKEN -> translate("notice.broken");
            case MISSING -> translate("notice.missing");
        };
    }

    /**
     * For example "80 = 1 stack + 16".
     *
     * @param maxStackSize empty if the item is unknown
     */
    static Component count(long count, OptionalInt maxStackSize) {
        // For items that do not stack, the number of stacks says nothing new.
        if (maxStackSize.isEmpty() || maxStackSize.getAsInt() <= 1 || count < maxStackSize.getAsInt()) {
            return Component.literal(Long.toString(count));
        }
        StackCount split = StackCount.of(count, maxStackSize.getAsInt());
        Component stacks = split.stacks() == 1
                ? translate("count.one_stack")
                : translate("count.stacks", split.stacks());
        return split.rest() == 0
                ? translate("count.with_stacks", count, stacks)
                : translate("count.with_stacks_and_rest", count, stacks, split.rest());
    }
}
