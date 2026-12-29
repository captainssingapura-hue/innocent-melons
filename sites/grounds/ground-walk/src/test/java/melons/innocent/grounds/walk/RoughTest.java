package melons.innocent.grounds.walk;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.Test;

import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** How far off a block is seen to be too coarse, on an even slope and on one with a wall in it. */
class RoughTest {

    /** Heights as something says, and grass. */
    private record Shaped(DoubleBinaryOperator shape) implements Heights {

        @Override
        public double high(final double across, final double along) {
            return shape.applyAsDouble(across, along);
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    private Relief land(final DoubleBinaryOperator shape) {
        return new Relief(new Shaped(shape), 80_000, 80_000, 20_000, 2_500);
    }

    private Block tile() {
        return new Block(1, 0, 0, 20_000, 0);
    }

    @Test
    void anEvenSlopeHoweverSteepIsAsGoodInLargePieces() {
        final Relief even = land((across, along) -> 40_000 + 0.9 * across + 0.4 * along);
        assertEquals(0, new Rough(even, 0, 600).seen(tile()), 1);
    }

    @Test
    void theMoreCraggyGroundIsFromTheFurtherOffItIsSeen() {
        final Relief low = land((across, along) -> 40_000 + 100 * Math.sin(across / 570) * Math.cos(along / 500));
        final Relief high = land((across, along) -> 40_000 + 200 * Math.sin(across / 570) * Math.cos(along / 500));
        final double seen = new Rough(low, 0, 600).seen(tile());
        assertTrue(seen > 0, "a crag between the points is lost");
        assertEquals(2 * seen, new Rough(high, 0, 600).seen(tile()), seen / 100);
        assertEquals(0, new Rough(high, 0, 0).seen(tile()), "and none of it counts where that is not asked");
    }

    @Test
    void noneIsSeenFromFurtherThanTilesAreDrawn() {
        final Relief wild = land((across, along) -> 40_000 + 9_000 * Math.sin(across / 570) * Math.cos(along / 500));
        assertEquals(300_000, new Rough(wild, 0, 600).seen(tile()), 1e-6);
    }

    @Test
    void itIsNotOpenedIntoPiecesTooFineToWearThePicture() {
        final Relief wild = land((across, along) -> 40_000 + 9_000 * Math.sin(across / 570) * Math.cos(along / 500));
        assertTrue(new Rough(wild, 1_250, 600).seen(tile()) > 0);
        assertEquals(0, new Rough(wild, 1_251, 600).seen(tile()));
    }

    @Test
    void aBlockIsReckonedOnce() {
        final Block tile = tile();
        assertEquals(5, tile.rough(block -> 5));
        assertEquals(5, tile.rough(block -> 7));
    }
}
