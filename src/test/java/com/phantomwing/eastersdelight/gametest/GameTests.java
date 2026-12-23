package com.phantomwing.eastersdelight.gametest;

import net.minecraft.gametest.framework.GameTestHelper;

import java.util.List;
import java.util.function.Consumer;

/**
 * Every game test on this line. A test is its body and its entry here, and both read the same on
 * every line: how the list is registered changed at 1.21.5 and belongs to {@link GameTestRegistration}
 * alone, so porting a test never touches a registration class or a JSON.
 */
public final class GameTests {
    public static final List<Test> ALL = List.of(
            test("dyed_egg_blockstate_lists_only_what_picks_a_model", DyedEggGameTest::blockstateListsOnlyWhatPicksAModel),
            test("dyed_egg_item_model_lists_no_dyes", DyedEggGameTest::itemModelListsNoDyes),
            test("saved_dyed_eggs_keep_their_design", DyedEggGameTest::savedDyedEggsKeepTheirDesign),
            test("a_broken_dyed_egg_keeps_its_design", DyedEggGameTest::aBrokenDyedEggKeepsItsDesign));

    private GameTests() {
    }

    /** A required test in the mod's {@code empty} structure, with vanilla's default of 100 ticks. */
    private static Test test(String name, Consumer<GameTestHelper> body) {
        return new Test(name, body, "empty", 100);
    }

    /** One test: its id in the mod's namespace, its body, the structure it runs in and its time limit. */
    public record Test(String name, Consumer<GameTestHelper> body, String structure, int maxTicks) {
        public Test maxTicks(int ticks) {
            return new Test(name, body, structure, ticks);
        }
    }
}
