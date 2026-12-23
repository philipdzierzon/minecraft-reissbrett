package de.pdzierzon.reissbrett.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;

import de.pdzierzon.reissbrett.block.DraftingTableBlock;
import de.pdzierzon.reissbrett.block.DraftingTableBlockEntity;
import de.pdzierzon.reissbrett.block.ModBlocks;
import de.pdzierzon.reissbrett.blueprint.Blueprint;
import de.pdzierzon.reissbrett.blueprint.TestBlueprints;
import de.pdzierzon.reissbrett.client.ClientSiteTracker.TrackedSite;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ClientSiteTrackerTest {
    private final Blueprint cube = TestBlueprints.parseCleanly(TestBlueprints.stoneCubeJson());
    private final DraftingTableBlockEntity table =
            new DraftingTableBlockEntity(new BlockPos(0, 64, 0), ModBlocks.DRAFTING_TABLE.get().defaultBlockState());

    @AfterEach
    void clear() {
        ClientSiteTracker.clear();
    }

    @Test
    void tableHasASiteOnlyWhileABlueprintIsSelected() {
        ClientSiteTracker.add(table);
        update(cube);
        assertEquals(List.of(), sites());

        table.setBlueprintId(Optional.of(cube.id()));
        update(cube);
        assertEquals(List.of(new TrackedSite(table.getBlockPos(), cube, table.computeSite(cube))), sites());

        table.setBlueprintId(Optional.empty());
        update(cube);
        assertEquals(List.of(), sites());
    }

    @Test
    void siteAppearsWhenTheBlueprintArrivesLater() {
        table.setBlueprintId(Optional.of(cube.id()));
        ClientSiteTracker.add(table);
        ClientSiteTracker.update(id -> Optional.empty());
        assertEquals(List.of(), sites());

        update(cube);
        assertEquals(1, sites().size());
    }

    @Test
    void siteIsOnlyReplacedWhenSomethingChanged() {
        table.setBlueprintId(Optional.of(cube.id()));
        ClientSiteTracker.add(table);
        update(cube);
        TrackedSite first = sites().getFirst();

        update(cube);
        assertSame(first, sites().getFirst());

        update(TestBlueprints.parseCleanly(TestBlueprints.stoneCubeJson()));
        TrackedSite reloaded = sites().getFirst();
        assertNotSame(first, reloaded);

        table.setBlockState(table.getBlockState().setValue(DraftingTableBlock.FACING, Direction.EAST));
        update(reloaded.blueprint());
        assertEquals(table.computeSite(cube), sites().getFirst().site());
        assertNotSame(reloaded, sites().getFirst());
    }

    @Test
    void removedTableLosesItsSiteAtOnce() {
        table.setBlueprintId(Optional.of(cube.id()));
        ClientSiteTracker.add(table);
        update(cube);

        ClientSiteTracker.remove(table);

        assertEquals(List.of(), sites());
    }

    private static void update(Blueprint available) {
        ClientSiteTracker.update(id -> Optional.of(available).filter(blueprint -> blueprint.id().equals(id)));
    }

    private static List<TrackedSite> sites() {
        return List.copyOf(ClientSiteTracker.sites());
    }
}
