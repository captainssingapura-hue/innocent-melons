package melons.innocent.grounds.pictures;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Open ground searched the way a skier goes. */
class SoughtTest {

    /**
     * A hillside falling to the south, a metre in ten: a run straight down its middle, a branch off it to the east
     * that goes level and then climbs, and the rest wood.
     */
    private Open hillside() {
        final boolean[] open = new boolean[40 * 40];
        for (int row = 0; row < 40; row++) {
            open[row * 40 + 20] = true;
        }
        for (int column = 21; column < 30; column++) {
            open[20 * 40 + column] = true;
        }
        for (int row = 21; row < 36; row++) {
            open[row * 40 + 29] = true;
        }
        return new Open(0, 0, 10, 40, 40, open);
    }

    private Set<Integer> reached(final Sought sought, final double east, final double north) {
        final Set<Integer> all = new HashSet<>();
        sought.waves(List.of(new double[] {east, north})).forEach(wave -> {
            for (final int tile : wave) {
                all.add(tile);
            }
        });
        return all;
    }

    @Test
    void aSearchDownwardFollowsTheRunAndLeavesTheBranchWhereItClimbs() {
        final Set<Integer> down = reached(new Sought(hillside(), (east, north) -> north / 10, true, 1.5, 5, 10), 205,
                395);
        assertTrue(down.contains(30 * 40 + 20));
        assertTrue(down.contains(20 * 40 + 28), "the level branch is skied along");
        assertFalse(down.contains(30 * 40 + 29), "but not up where it climbs");
        assertTrue(down.contains(5 * 40 + 20));
        assertFalse(down.contains(4 * 40 + 20), "nor below the level it stops at");
    }

    @Test
    void aSearchUpwardFromTheFootFindsWhatCouldHaveBeenSkiedDownToIt() {
        final Set<Integer> up = reached(new Sought(hillside(), (east, north) -> north / 10, false, 1.5, 39, 10), 205,
                5);
        assertTrue(up.contains(38 * 40 + 20));
        assertTrue(up.contains(34 * 40 + 29), "the branch too, which comes down to the run");
        assertFalse(up.contains(39 * 40 + 20), "nothing above the level it stops at");
    }

    @Test
    void wavesGoOutAStepAtATime() {
        final List<int[]> waves = new Sought(hillside(), (east, north) -> north / 10, true, 1.5, 0, 10).waves(List.of(
                new double[] {205, 395}));
        assertTrue(waves.size() >= 40);
        assertTrue(waves.getFirst().length == 1 && waves.get(5).length <= 2);
    }

    @Test
    void aGapNoWiderThanAStepMayReachIsCrossedAndAWiderOneIsNot() {
        final Open broken = hillside();
        broken.open()[30 * 40 + 20] = false;
        broken.open()[29 * 40 + 20] = false;
        assertTrue(reached(new Sought(broken, (east, north) -> north / 10, true, 1.5, 0, 30), 205, 395).contains(
                10 * 40 + 20));
        assertFalse(reached(new Sought(broken, (east, north) -> north / 10, true, 1.5, 0, 10), 205, 395).contains(
                10 * 40 + 20));
    }
}
