package de.pdzierzon.reissbrett.client.gui;

import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.material.MaterialList;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractScrollWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Details and materials of the marked blueprint. Everything scrolls together and long texts wrap, so that nothing is cut
 * off in small windows.
 */
final class BlueprintDetailsPanel extends AbstractScrollWidget {
    /** The scrollbar is outside of the widget. */
    static final int SCROLLBAR_WIDTH = 8;

    private static final int LINE_HEIGHT = 10;
    private static final int PARAGRAPH_SPACING = 4;
    private static final int ICON_SIZE = 16;
    private static final int ICON_SPACING = 4;

    private final Font font;
    private final List<Element> elements = new ArrayList<>();
    private int contentHeight;

    BlueprintDetailsPanel(Font font, int x, int y, int width, int height) {
        super(x, y, width, height, Component.empty());
        this.font = font;
    }

    /** Shows a message instead of a blueprint. */
    void showMessage(Component message) {
        clear();
        addText(message, GuiTexts.GRAY);
        setMessage(message);
    }

    /** @param blueprint empty if the content is not available */
    void show(BlueprintListEntry entry, Optional<Blueprint> blueprint) {
        clear();
        addText(entry.name(), GuiTexts.WHITE);
        setMessage(entry.name());
        if (entry.chosen()) {
            addText(GuiTexts.CHOSEN, GuiTexts.GREEN);
        }
        if (entry.status() != BlueprintListEntry.Status.CURRENT) {
            Component notice = GuiTexts.notice(entry.status());
            addText(notice, GuiTexts.RED);
            setMessage(CommonComponents.joinForNarration(entry.name(), notice));
        }
        blueprint.ifPresent(this::addBlueprint);
    }

    double scrollPosition() {
        return scrollAmount();
    }

    void scrollTo(double position) {
        setScrollAmount(position);
    }

    private void clear() {
        elements.clear();
        contentHeight = 0;
        setScrollAmount(0);
    }

    private void addBlueprint(Blueprint blueprint) {
        blueprint.description().ifPresent(description -> addText(description, GuiTexts.GRAY));
        blueprint.author().ifPresent(author -> addText(GuiTexts.translate("author", author), GuiTexts.GRAY));
        addText(
                GuiTexts.translate("size_and_blocks", GuiTexts.size(blueprint.size()), blueprint.blockCount()),
                GuiTexts.GRAY);

        MaterialList materials = MaterialList.of(blueprint, MaterialList.Filter.ALL);
        addHeading(GuiTexts.translate("materials"));
        if (materials.required().isEmpty()) {
            addText(GuiTexts.translate("materials.none"), GuiTexts.GRAY);
        }
        addMaterials(materials.required());
        if (!materials.optional().isEmpty()) {
            addHeading(GuiTexts.translate("materials.optional"));
            addMaterials(materials.optional());
        }
    }

    private void addHeading(Component heading) {
        contentHeight += PARAGRAPH_SPACING;
        addText(heading.copy().withStyle(style -> style.withUnderlined(true)), GuiTexts.WHITE);
    }

    private void addMaterials(Map<ResourceLocation, Long> materials) {
        for (Map.Entry<ResourceLocation, Long> material : MaterialList.byCount(materials)) {
            ResourceLocation id = material.getKey();
            ItemStack stack = BuiltInRegistries.ITEM.getOptional(id).map(ItemStack::new).orElse(ItemStack.EMPTY);
            boolean known = !stack.isEmpty();
            Component name = known ? stack.getHoverName() : Component.literal(id.toString());
            OptionalInt maxStackSize = known ? OptionalInt.of(stack.getMaxStackSize()) : OptionalInt.empty();

            int width = textWidth() - ICON_SIZE - ICON_SPACING;
            List<Line> lines = new ArrayList<>(wrap(name, width, GuiTexts.WHITE));
            lines.addAll(wrap(GuiTexts.count(material.getValue(), maxStackSize), width, GuiTexts.GRAY));
            add(new Element(contentHeight, known ? stack : new ItemStack(Items.BARRIER), List.copyOf(lines)));
        }
    }

    private void addText(Component text, int color) {
        add(new Element(contentHeight, null, wrap(text, textWidth(), color)));
    }

    private void add(Element element) {
        elements.add(element);
        contentHeight += element.height() + PARAGRAPH_SPACING;
    }

    private List<Line> wrap(Component text, int width, int color) {
        return font.split(text, width).stream().map(line -> new Line(line, color)).toList();
    }

    private int textWidth() {
        return getWidth() - totalInnerPadding();
    }

    @Override
    protected int getInnerHeight() {
        return contentHeight + innerPadding();
    }

    @Override
    protected double scrollRate() {
        return 2 * LINE_HEIGHT;
    }

    @Override
    protected void renderContents(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int left = getX() + innerPadding();
        for (Element element : elements) {
            int top = getY() + innerPadding() + element.y();
            if (!withinContentAreaTopBottom(top, top + element.height())) {
                continue;
            }
            int textLeft = left;
            if (element.icon() != null) {
                graphics.renderItem(element.icon(), left, top + 1);
                textLeft += ICON_SIZE + ICON_SPACING;
            }
            for (int i = 0; i < element.lines().size(); i++) {
                Line line = element.lines().get(i);
                graphics.drawString(font, line.text(), textLeft, top + i * LINE_HEIGHT, line.color());
            }
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, getMessage());
    }

    private record Line(FormattedCharSequence text, int color) {
    }

    /** @param y distance from the top of the content */
    private record Element(int y, @Nullable ItemStack icon, List<Line> lines) {
        int height() {
            return Math.max(lines.size() * LINE_HEIGHT, icon == null ? 0 : ICON_SIZE + 2);
        }
    }
}
