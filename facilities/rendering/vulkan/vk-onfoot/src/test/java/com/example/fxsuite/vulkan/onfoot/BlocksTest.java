package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.avatar.sim.Block;
import com.example.fxsuite.avatar.sim.Obstacles;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Box;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.rest.Slab;
import melons.innocent.core.rest.State;
import melons.innocent.core.tick.Ticker;
import melons.innocent.core.walk.Standing;
import melons.innocent.core.walk.Wish;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A place's blocks, handed to the core, and the core's walker among them. A block is a thing of the core's that
 * never moves, as wide, as deep and as high as it is, standing where it stands and turned as it is turned; only the
 * blocks near a spot are handed over; a ramp is a slab whose top is the ramp's. A wall of blocks stops the walker,
 * a low block it steps onto, a ramp it walks up; and a wall far beyond what was first handed over stops it too,
 * the blocks being handed afresh as it goes.
 */
class BlocksTest {

    private final Wish ahead = new Wish(1, 0, 0, true, false);

    /** A place of {@code blocks}, the walker set down at its middle facing ahead. */
    private OnBlocks place(final Block... blocks) {
        final OnBlocks stage = new OnBlocks();
        stage.inTheWay(new Obstacles(List.of(blocks)));
        stage.set(new Spot(0, 0, 0), 0);
        return stage;
    }

    private Standing after(final OnBlocks stage, final int ticks, final Wish wish) {
        for (int tick = 0; tick < ticks; tick++) {
            stage.ticked(wish);
        }
        return stage.standing();
    }

    @Test
    void aBlockIsAThingThatNeverMovesAsBigAsItIsWhereItStandsAndTurnedAsItIs() {
        final Blocks blocks = new Blocks(List.of(new Block(100, 200, 30, 50, 90, 20, 200)));
        final State state = blocks.near(new Spot(0, 0, 0), 6_000, new Ticker().at(7));
        final String name = blocks.name(0);
        assertEquals("block 0", name);
        final Slab slab = assertInstanceOf(Slab.class, state.thing(name).shape());
        assertEquals(new Box(60, 180, 100), slab.box());
        assertTrue(state.thing(name).unmoving() && state.dirty().isEmpty(), "never checked, never let go");
        final Placed placed = state.placed(name).orElseThrow();
        assertEquals(0, placed.at().minus(new Spot(100, 110, 200)).length(), 1e-9, "its middle");
        assertEquals(0, placed.turned().turned(new Spot(0, 0, 1)).minus(new Spot(1, 0, 0)).length(), 1e-9,
                "turned a quarter round, its depth lies across");
        assertEquals(7, state.tick().count(), "and the world's tick is kept");
    }

    @Test
    void onlyTheBlocksNearASpotAreHandedOver() {
        final Blocks blocks = new Blocks(List.of(new Block(0, 500, 50, 50, 0, 0, 100),
                new Block(0, 20_000, 50, 50, 0, 0, 100)));
        assertEquals(List.of("block 0"), List.copyOf(blocks.near(new Spot(0, 0, 0), 6_000,
                new Ticker().first()).things().keySet()));
        assertEquals(List.of("block 1"), List.copyOf(blocks.near(new Spot(0, 0, 19_000), 6_000,
                new Ticker().first()).things().keySet()), "each still by its own name");
    }

    @Test
    void aWallStopsTheWalkerAndALowBlockItStepsOnto() {
        final OnBlocks walled = place(new Block(0, 300, 200, 10, 0, 0, 250));
        final Standing stopped = after(walled, 600, ahead);
        // the wall's near face is at 290, and the walker reaches 32 before its middle
        assertEquals(258, stopped.feet().along(), 0.1, "against the wall");
        assertEquals(Optional.of("the ground"), stopped.on());
        final OnBlocks stepped = place(new Block(0, 300, 200, 100, 0, 0, 15));
        final Standing up = after(stepped, 60, ahead);
        assertEquals(15, up.feet().up(), 0, "up on the low block: " + up.feet());
        assertEquals(Optional.of("block 0"), up.on());
    }

    @Test
    void aRampItWalksUpItsFeetOnTheRampsOwnTop() {
        // from its foot two metres ahead, on the ground, up to a metre high four metres further on
        final OnBlocks ramped = place(Block.ramp(0, 200, 0, 0, 600, 100, 300));
        double highest = 0;
        for (int tick = 0; tick < 240; tick++) {
            final Standing standing = ramped.ticked(new Wish(1, 0, 0, false, false));
            final double along = standing.feet().along();
            if (along > 220 && along < 580 && standing.afoot()) {
                assertEquals((along - 200) / 4, standing.feet().up(), 1, "on the slope, at " + along);
                highest = Math.max(highest, standing.feet().up());
            }
        }
        assertTrue(highest > 80, "nearly to its head: " + highest);
    }

    @Test
    void aWallFarBeyondWhatWasFirstHandedOverStopsItTooTheBlocksHandedAfreshAsItGoes() {
        final OnBlocks far = place(new Block(0, 12_000, 200, 10, 0, 0, 250));
        assertTrue(far.state().things().isEmpty(), "at first the wall is too far off to be handed over");
        final Standing stopped = after(far, 2_400, ahead);
        assertEquals(12_000 - 10 - 32, stopped.feet().along(), 0.1, "twenty seconds' run on, against it");
        assertEquals(2_400, far.state().tick().count(), "and the world has counted every tick through it");
    }

    @Test
    void whenThePlaceSaysWhatIsInTheWayHasChangedTheCoreIsHandedThat() {
        final OnBlocks stage = place();
        after(stage, 10, new Wish());
        stage.inTheWay(new Obstacles(List.of(new Block(0, 300, 200, 10, 0, 0, 250))));
        assertEquals(258, after(stage, 600, ahead).feet().along(), 0.1, "stopped by the wall that has come");
    }
}
