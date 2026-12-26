package melons.innocent.core.loose;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Asked;
import melons.innocent.core.rest.Box;
import melons.innocent.core.rest.Core;
import melons.innocent.core.rest.Ellipsoid;
import melons.innocent.core.rest.Ground;
import melons.innocent.core.rest.Moved;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.Rigid;
import melons.innocent.core.rest.State;
import melons.innocent.core.tick.Ticker;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A mound: a great ball fixed in place with most of it under the ground, so that a dome of it stands above. It is
 * a regular round thing and nothing more, and loose things meet it as they meet any round thing: a melon let go
 * over its flank comes down on it and goes off down it, never into it; a crate let go over it is kept out of it;
 * and whatever comes against it, it does not move, for it is fixed.
 */
class MoundTest {

    private final Core<Why> core = new Core<>(new Loose());
    private final Spot middle = new Spot(0, -1_004, 0);
    private final Rigid mound = new Rigid("the mound", new Ellipsoid(2_448), 2_400).anchored();
    private final State bare = new State(new Ground(), new Ticker()).stood(mound, new Placed(middle));

    /** How near the mound's middle a thing called {@code name} comes over {@code ticks}, and where it ends. */
    private double[] run(final State from, final String name, final int ticks, final Map<String, Moved> thrown) {
        State state = from;
        double nearest = Double.POSITIVE_INFINITY;
        for (int tick = 0; tick < ticks; tick++) {
            state = core.ticked(state, new Asked(List.of(), List.of(), tick == 0 ? thrown : Map.of(), Map.of(),
                    Map.of())).state();
            nearest = Math.min(nearest, state.placed(name).orElseThrow().at().minus(middle).length());
            assertEquals(middle, state.placed("the mound").orElseThrow().at(), "the mound stays where it is");
            assertTrue(state.resting().containsKey("the mound"), "and at rest");
        }
        final Spot ends = state.placed(name).orElseThrow().at();
        return new double[] {nearest, ends.across(), ends.up(), ends.along()};
    }

    @Test
    void aThingFixedInPlaceNeverMovesWhateverItsShape() {
        assertTrue(mound.unmoving(), "fixed, though a ball rolls");
        assertFalse(new Rigid("a ball", new Ellipsoid(2_448), 2_400).unmoving());
        assertTrue(new Rigid("a block", new Box(50, 50, 50), 600).anchored().unmoving());
    }

    @Test
    void aMelonLetGoOverItsFlankComesDownOnItAndGoesOffDownItNeverIntoIt() {
        final Rigid melon = new Rigid("the melon", new Ellipsoid(25), 950);
        final double[] went = run(bare.stood(melon, new Placed(new Spot(350, 260, 0))), "the melon", 1_200, Map.of());
        assertTrue(went[0] >= 1_224 + 12.5 - 1.5, "never into the mound: " + (went[0] - 1_224 - 12.5));
        assertTrue(went[1] > 500, "it has gone on down the flank, away from the top: " + went[1]);
    }

    @Test
    void aCrateLetGoOverItIsKeptOutOfIt() {
        final Rigid crate = new Rigid("the crate", new Box(40, 40, 40), 600);
        final double[] went = run(bare.stood(crate, new Placed(new Spot(0, 300, 0))), "the crate", 600, Map.of());
        // its middle is half its height over the top of the mound, and no nearer
        assertTrue(went[0] >= 1_224 + 20 - 3, "its floor not through the top: " + (went[0] - 1_224 - 20));
        final double[] flank = run(bare.stood(crate, new Placed(new Spot(350, 260, 0))), "the crate", 900, Map.of());
        assertTrue(flank[0] >= 1_224 + 20 - 12, "nor a corner far through the flank: " + (flank[0] - 1_224 - 20));
    }

    @Test
    void aMelonThrownAtItsSideIsStoppedByItAndDoesNotMoveIt() {
        final Rigid melon = new Rigid("the melon", new Ellipsoid(25), 950);
        final double[] went = run(bare.stood(melon, new Placed(new Spot(900, 12.5, 0))), "the melon", 600,
                Map.of("the melon", new Moved(new Spot(-900, 0, 0), new Spot(0, 0, 0))));
        assertTrue(went[0] >= 1_224 + 12.5 - 1.5, "never into the mound: " + (went[0] - 1_224 - 12.5));
        assertTrue(went[1] > 600, "it has not gone through to the other side: " + went[1]);
    }
}
