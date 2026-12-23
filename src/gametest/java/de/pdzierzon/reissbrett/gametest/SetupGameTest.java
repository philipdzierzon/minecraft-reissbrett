package de.pdzierzon.reissbrett.gametest;

import de.pdzierzon.reissbrett.Reissbrett;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Proves that the GameTest setup works. */
@GameTestHolder(Reissbrett.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SetupGameTest {
    private SetupGameTest() {
    }

    @GameTest(template = "empty")
    public static void succeedsImmediately(GameTestHelper helper) {
        helper.succeed();
    }
}
