package de.pdzierzon.reissbrett.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import de.pdzierzon.reissbrett.block.DraftingTableBlockEntity;
import de.pdzierzon.reissbrett.block.ModBlocks;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.client.ClientBlueprintCache;
import de.pdzierzon.reissbrett.network.SelectBlueprintPayload;
import de.pdzierzon.reissbrett.network.TakeBlueprintPayload;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The GUI of a drafting table: a list of all blueprints, and the details of the one that is marked in it. Marking is
 * only for looking. The chosen blueprint is stored in the table, so it changes when the server confirms it.
 */
public final class DraftingTableScreen extends Screen {
    private static final int MARGIN = 8;
    private static final int SPACING = 8;
    private static final int MAX_CONTENT_WIDTH = 480;
    private static final int TITLE_Y = 8;
    private static final int CONTENT_Y = 22;
    private static final int SEARCH_HEIGHT = 16;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_PADDING = 4;
    private static final int BUTTON_ROW_SPACING = 4;
    private static final int MAX_BUTTON_WIDTH = 150;

    private final BlockPos pos;

    private Optional<ResourceLocation> chosen = Optional.empty();
    private List<BlueprintListEntry> entries = List.of();
    @Nullable
    private ResourceLocation marked;
    /** Content of the marked blueprint as shown in the details. */
    private Optional<Blueprint> shownBlueprint = Optional.empty();
    private String searchText = "";

    // Created by init, again after each change of the window size.
    private EditBox search;
    private BlueprintSelectionList list;
    private BlueprintDetailsPanel details;
    private Button selectButton;
    private Button clearButton;
    private Button takeButton;

    private DraftingTableScreen(BlockPos pos, DraftingTableBlockEntity table) {
        super(ModBlocks.DRAFTING_TABLE.get().getName());
        this.pos = pos;
        chosen = table.blueprintId();
        entries = createEntries(chosen);
        marked = chosen.orElse(null);
    }

    /** Opens the screen for the drafting table at a position. */
    public static void open(BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        DraftingTableBlockEntity.findInReach(minecraft.player, pos)
                .ifPresent(table -> minecraft.setScreen(new DraftingTableScreen(pos.immutable(), table)));
    }

    private static List<BlueprintListEntry> createEntries(Optional<ResourceLocation> chosen) {
        return BlueprintListEntry.createAll(
                ClientBlueprintCache.summaries(), chosen, ClientBlueprintCache.brokenFiles());
    }

    @Override
    protected void init() {
        boolean firstTime = list == null;
        double listScroll = firstTime ? 0 : list.getScrollAmount();
        double detailsScroll = firstTime ? 0 : details.scrollPosition();

        int contentWidth = Math.min(width - 2 * MARGIN, MAX_CONTENT_WIDTH);
        int left = (width - contentWidth) / 2;
        List<Button> buttons = createButtons();
        int widestLabel = buttons.stream().mapToInt(button -> font.width(button.getMessage())).max().orElseThrow();
        // With a large GUI scale the labels would not fit side by side.
        boolean oneRow =
                buttons.size() * (widestLabel + 2 * BUTTON_PADDING + SPACING) - SPACING <= contentWidth;
        int buttonsPerRow = oneRow ? buttons.size() : buttons.size() / 2;
        int buttonY = height - MARGIN - BUTTON_HEIGHT - (oneRow ? 0 : BUTTON_HEIGHT + BUTTON_ROW_SPACING);
        int contentBottom = buttonY - SPACING;
        int listWidth = Mth.clamp(contentWidth * 9 / 20, 100, 190);
        int listY = CONTENT_Y + SEARCH_HEIGHT + 6;
        int detailsX = left + listWidth + SPACING;
        int detailsWidth = left + contentWidth - detailsX - BlueprintDetailsPanel.SCROLLBAR_WIDTH;

        search = new EditBox(font, left, CONTENT_Y, listWidth, SEARCH_HEIGHT, GuiTexts.translate("search"));
        search.setHint(GuiTexts.translate("search").withColor(GuiTexts.GRAY));
        search.setMaxLength(100);
        search.setValue(searchText);
        search.setResponder(this::onSearch);
        addRenderableWidget(search);

        boolean withStatusLine =
                entries.stream().anyMatch(entry -> entry.status() == BlueprintListEntry.Status.OUTDATED);
        list = new BlueprintSelectionList(
                minecraft, left, listY, listWidth, contentBottom - listY, withStatusLine, this::mark);
        addRenderableWidget(list);

        details = new BlueprintDetailsPanel(font, detailsX, CONTENT_Y, detailsWidth, contentBottom - CONTENT_Y);
        addRenderableWidget(details);

        int buttonWidth =
                Math.min((contentWidth - (buttonsPerRow - 1) * SPACING) / buttonsPerRow, MAX_BUTTON_WIDTH);
        int buttonX = (width - buttonsPerRow * (buttonWidth + SPACING) + SPACING) / 2;
        for (int i = 0; i < buttons.size(); i++) {
            Button button = buttons.get(i);
            button.setWidth(buttonWidth);
            button.setPosition(
                    buttonX + i % buttonsPerRow * (buttonWidth + SPACING),
                    buttonY + i / buttonsPerRow * (BUTTON_HEIGHT + BUTTON_ROW_SPACING));
            addRenderableWidget(button);
        }

        showEntries();
        showDetails();
        if (firstTime) {
            list.scrollToMarked();
        } else {
            list.setScrollAmount(listScroll);
            details.scrollTo(detailsScroll);
        }
    }

    /** In the order in which they are shown. They get their size and position later. */
    private List<Button> createButtons() {
        selectButton = Button.builder(GuiTexts.translate("select"), button -> selectMarked()).build();
        clearButton = Button.builder(GuiTexts.translate("clear"), button -> select(Optional.empty())).build();
        takeButton = Button.builder(
                        GuiTexts.translate("take"),
                        button -> PacketDistributor.sendToServer(new TakeBlueprintPayload(pos)))
                .build();
        Button closeButton = Button.builder(GuiTexts.translate("close"), button -> onClose()).build();
        return List.of(selectButton, clearButton, takeButton, closeButton);
    }

    /** Without a marked blueprint nothing has the focus, because focusing the list would mark its first row. */
    @Override
    protected void setInitialFocus() {
        if (list.getSelected() != null) {
            setInitialFocus(list);
        }
    }

    @Override
    public void setFocused(@Nullable GuiEventListener listener) {
        if (list != null && listener != list) {
            // The list would remember its focused row and then ignore that it gets the focus again.
            list.setFocused(null);
        }
        super.setFocused(listener);
    }

    @Override
    public void tick() {
        DraftingTableBlockEntity table = DraftingTableBlockEntity.findInReach(minecraft.player, pos).orElse(null);
        if (table == null) {
            // Broken by someone, or the player was moved away.
            onClose();
            return;
        }
        Optional<ResourceLocation> newChosen = table.blueprintId();
        List<BlueprintListEntry> newEntries = createEntries(newChosen);
        // By identity, each message from the server creates new objects.
        boolean contentChanged = markedBlueprint().orElse(null) != shownBlueprint.orElse(null);
        if (newEntries.equals(entries) && !contentChanged) {
            return;
        }
        if (newChosen.isEmpty() && chosen.equals(Optional.ofNullable(marked))) {
            marked = null;
        }
        chosen = newChosen;
        entries = newEntries;
        if (findMarked().isEmpty()) {
            marked = null;
        }
        boolean searching = getFocused() == search;
        int cursor = search.getCursorPosition();
        rebuildWidgets();
        if (searching) {
            setInitialFocus(search);
            search.moveCursorTo(cursor, false);
        }
    }

    private void onSearch(String text) {
        searchText = text;
        showEntries();
        if (marked != null && list.getSelected() == null) {
            // Otherwise the buttons would act on a blueprint that is not in the list.
            mark(null);
        }
    }

    private void mark(@Nullable ResourceLocation id) {
        if (!Optional.ofNullable(id).equals(Optional.ofNullable(marked))) {
            marked = id;
            showDetails();
        }
    }

    private void showEntries() {
        list.show(entries.stream().filter(entry -> entry.matches(searchText)).toList(), marked);
    }

    private void showDetails() {
        BlueprintListEntry entry = findMarked().orElse(null);
        shownBlueprint = markedBlueprint();
        if (entry == null) {
            details.showMessage(GuiTexts.translate(entries.isEmpty() ? "list.empty" : "list.hint"));
        } else {
            details.show(entry, shownBlueprint);
        }
        selectButton.active = canSelectMarked();
        clearButton.active = chosen.isPresent();
        // Belongs to the chosen blueprint, whatever is marked. The server refuses it if the blueprint is not available.
        takeButton.active = chosen.flatMap(ClientBlueprintCache::get).isPresent();
    }

    private Optional<BlueprintListEntry> findMarked() {
        return entries.stream().filter(entry -> entry.id().equals(marked)).findFirst();
    }

    private Optional<Blueprint> markedBlueprint() {
        return Optional.ofNullable(marked).flatMap(ClientBlueprintCache::get);
    }

    private boolean canSelectMarked() {
        return findMarked().filter(entry -> entry.status().isAvailable() && !entry.chosen()).isPresent();
    }

    private void selectMarked() {
        if (canSelectMarked()) {
            select(Optional.of(marked));
        }
    }

    private void select(Optional<ResourceLocation> blueprintId) {
        PacketDistributor.sendToServer(new SelectBlueprintPayload(pos, blueprintId));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean enter = keyCode == InputConstants.KEY_RETURN || keyCode == InputConstants.KEY_NUMPADENTER;
        if (enter && !(getFocused() instanceof AbstractButton)) {
            selectMarked();
            return true;
        }
        boolean upOrDown = keyCode == InputConstants.KEY_UP || keyCode == InputConstants.KEY_DOWN;
        if (upOrDown && (getFocused() == null || getFocused() == search) && !list.children().isEmpty()) {
            setInitialFocus(list);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, title, width / 2, TITLE_Y, GuiTexts.WHITE);
        if (list.children().isEmpty() && !entries.isEmpty()) {
            graphics.drawWordWrap(
                    font,
                    GuiTexts.translate("list.no_match"),
                    list.getX() + 4,
                    list.getY() + 4,
                    list.getWidth() - 8,
                    GuiTexts.GRAY);
        }
    }

    /** The server has to process the selection, also in singleplayer. */
    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
