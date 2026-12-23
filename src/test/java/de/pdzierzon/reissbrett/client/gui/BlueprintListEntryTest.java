package de.pdzierzon.reissbrett.client.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.pdzierzon.reissbrett.Reissbrett;
import de.pdzierzon.reissbrett.blueprint.BlueprintSummary;
import de.pdzierzon.reissbrett.client.gui.BlueprintListEntry.Status;
import java.util.List;
import java.util.Optional;
import java.util.SortedSet;
import java.util.TreeSet;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

class BlueprintListEntryTest {
    private static final Vec3i SIZE = new Vec3i(3, 3, 3);
    private static final BlueprintSummary CUBE = summary("stone_cube", "Steinwürfel", false);
    private static final BlueprintSummary OLD_HUT = summary("hut", "Kleines Blockhäuschen", true);
    private static final ResourceLocation LOST = Reissbrett.id("lost");

    private static BlueprintSummary summary(String path, String name, boolean outdated) {
        return new BlueprintSummary(Reissbrett.id(path), Component.literal(name), SIZE, 27, outdated);
    }

    private static List<BlueprintListEntry> createAll(Optional<ResourceLocation> chosen, boolean lostFileIsBroken) {
        return BlueprintListEntry.createAll(List.of(OLD_HUT, CUBE), chosen, brokenFiles(lostFileIsBroken));
    }

    /** The file of the outdated blueprint is always broken, too. */
    private static SortedSet<ResourceLocation> brokenFiles(boolean lostFileIsBroken) {
        return new TreeSet<>(lostFileIsBroken ? List.of(OLD_HUT.id(), LOST) : List.of(OLD_HUT.id()));
    }

    @Test
    void brokenFilesWithoutContentComeLastIfNotChosen() {
        List<BlueprintListEntry> entries = createAll(Optional.of(CUBE.id()), true);

        assertEquals(
                List.of(OLD_HUT.id(), CUBE.id(), LOST),
                entries.stream().map(BlueprintListEntry::id).toList());
        assertEquals(
                new BlueprintListEntry(
                        LOST, Component.literal("reissbrett:lost"), Optional.empty(), Status.BROKEN, false),
                entries.get(2));
    }

    @Test
    void marksChosenAndOutdatedBlueprints() {
        assertEquals(
                List.of(
                        new BlueprintListEntry(
                                OLD_HUT.id(), OLD_HUT.name(), Optional.of(SIZE), Status.OUTDATED, false),
                        new BlueprintListEntry(CUBE.id(), CUBE.name(), Optional.of(SIZE), Status.CURRENT, true)),
                createAll(Optional.of(CUBE.id()), false));
        assertTrue(createAll(Optional.empty(), false).stream().noneMatch(BlueprintListEntry::chosen));
    }

    @Test
    void chosenBlueprintWithoutContentComesFirst() {
        List<BlueprintListEntry> broken = createAll(Optional.of(LOST), true);
        List<BlueprintListEntry> missing = createAll(Optional.of(LOST), false);

        assertEquals(3, broken.size());
        assertEquals(
                new BlueprintListEntry(
                        LOST, Component.literal("reissbrett:lost"), Optional.empty(), Status.BROKEN, true),
                broken.get(0));
        assertEquals(Status.MISSING, missing.get(0).status());
        assertFalse(Status.BROKEN.isAvailable() || Status.MISSING.isAvailable());
    }

    @Test
    void searchIgnoresCaseAndFindsNamesAndIds() {
        BlueprintListEntry cube = createAll(Optional.empty(), false).get(1);

        for (String text : List.of("", " ", "WÜRFEL", " stein ", "stone_", "reissbrett:")) {
            assertTrue(cube.matches(text), text);
        }
        assertFalse(cube.matches("haus"));
    }
}
