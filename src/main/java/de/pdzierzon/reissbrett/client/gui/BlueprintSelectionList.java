package de.pdzierzon.reissbrett.client.gui;

import java.util.List;
import java.util.function.Consumer;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;

/** The list of blueprints on the left side of the drafting table screen. */
final class BlueprintSelectionList extends ObjectSelectionList<BlueprintSelectionList.Row> {
    private static final ResourceLocation CHECKMARK = ResourceLocation.withDefaultNamespace("icon/checkmark");
    private static final int CHECKMARK_WIDTH = 9;
    private static final int CHECKMARK_HEIGHT = 8;
    private static final int LINE_HEIGHT = 10;
    /** Space around the text of a row: 4 between the rows and 2 inside. */
    private static final int ROW_PADDING = 6;

    private final Font font;
    private final Consumer<ResourceLocation> onMarked;

    /** @param withStatusLine whether the rows need a third line for the status */
    BlueprintSelectionList(
            Minecraft minecraft,
            int x,
            int y,
            int width,
            int height,
            boolean withStatusLine,
            Consumer<ResourceLocation> onMarked) {
        super(minecraft, width, height, y, (withStatusLine ? 3 : 2) * LINE_HEIGHT + ROW_PADDING);
        setX(x);
        this.font = minecraft.font;
        this.onMarked = onMarked;
    }

    /** Replaces the rows and highlights the one with the given id, if it is there. */
    void show(List<BlueprintListEntry> entries, @Nullable ResourceLocation marked) {
        replaceEntries(entries.stream().map(Row::new).toList());
        for (Row row : children()) {
            if (row.entry.id().equals(marked)) {
                super.setSelected(row);
            }
        }
        clampScrollAmount();
    }

    void scrollToMarked() {
        if (getSelected() != null) {
            centerScrollOn(getSelected());
        }
    }

    /** Called for clicks and for the arrow keys. */
    @Override
    public void setSelected(@Nullable Row row) {
        super.setSelected(row);
        if (row != null) {
            onMarked.accept(row.entry.id());
        }
    }

    @Override
    public int getRowWidth() {
        // Rows are always centered, so the space for the scrollbar is needed on both sides.
        return getWidth() - 2 * SCROLLBAR_WIDTH;
    }

    @Override
    protected int getScrollbarPosition() {
        return getRight() - SCROLLBAR_WIDTH;
    }

    final class Row extends ObjectSelectionList.Entry<Row> {
        private final BlueprintListEntry entry;

        private Row(BlueprintListEntry entry) {
            this.entry = entry;
        }

        @Override
        public Component getNarration() {
            Component narration = entry.name();
            if (entry.size().isPresent()) {
                narration = CommonComponents.joinForNarration(narration, GuiTexts.size(entry.size().get()));
            }
            if (entry.status() != BlueprintListEntry.Status.CURRENT) {
                narration = CommonComponents.joinForNarration(narration, GuiTexts.status(entry.status()));
            }
            if (entry.chosen()) {
                narration = CommonComponents.joinForNarration(narration, GuiTexts.CHOSEN);
            }
            return Component.translatable("narrator.select", narration);
        }

        @Override
        public void render(
                GuiGraphics graphics,
                int index,
                int top,
                int left,
                int width,
                int height,
                int mouseX,
                int mouseY,
                boolean hovered,
                float partialTick) {
            // The highlight reaches 2 to the left of the row and 2 less to the right.
            int textWidth = width - 4;
            int y = top + 1;
            drawLine(graphics, entry.name(), left, y, textWidth, GuiTexts.WHITE);
            y += LINE_HEIGHT;
            if (entry.chosen()) {
                graphics.blitSprite(
                        CHECKMARK, left + textWidth - CHECKMARK_WIDTH, y, CHECKMARK_WIDTH, CHECKMARK_HEIGHT);
            }
            int secondLineWidth = entry.chosen() ? textWidth - CHECKMARK_WIDTH - 2 : textWidth;
            if (entry.size().isPresent()) {
                drawLine(graphics, GuiTexts.size(entry.size().get()), left, y, secondLineWidth, GuiTexts.GRAY);
                y += LINE_HEIGHT;
                secondLineWidth = textWidth;
            }
            if (entry.status() != BlueprintListEntry.Status.CURRENT) {
                drawLine(graphics, GuiTexts.status(entry.status()), left, y, secondLineWidth, GuiTexts.RED);
            }
        }

        /** Shortens the text if it does not fit. The details on the right show it completely. */
        private void drawLine(GuiGraphics graphics, Component text, int x, int y, int maxWidth, int color) {
            FormattedText line = text;
            if (font.width(text) > maxWidth) {
                line = FormattedText.composite(
                        font.substrByWidth(text, maxWidth - font.width(CommonComponents.ELLIPSIS)),
                        CommonComponents.ELLIPSIS);
            }
            graphics.drawString(font, Language.getInstance().getVisualOrder(line), x, y, color);
        }
    }
}
