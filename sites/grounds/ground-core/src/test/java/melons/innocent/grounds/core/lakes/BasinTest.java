package melons.innocent.grounds.core.lakes;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Still;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BasinTest {

    private static final double LEVEL = 50_000;

    /** A valley 300 m wide at its floor, steep to the west and gentle to the east, falling away to the north. */
    private final class Valley implements Heights {

        @Override
        public double high(final double across, final double along) {
            final double side = across < -15_000 ? (-15_000 - across) * 0.8 : Math.max(0, across - 15_000) * 0.1;
            return LEVEL + side - Math.max(0, along - 42_000) * 0.3;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }

        @Override
        public List<Still.Lying> waters(final DoubleBinaryOperator high) {
            return List.of(sheet(0, 0), sheet(0, 90_000));
        }

        private Still.Lying sheet(final double across, final double along) {
            final Spot corner = new Spot(across, LEVEL, along);
            return new Still.Lying(corner, List.of(new Still.Wet(List.of(corner, corner.plus(new Spot(1_000, 0, 0)),
                    corner.plus(new Spot(0, 0, 1_000))), List.of(1.0, 1.0, 1.0))));
        }
    }

    private final Shore shore = new Shore(List.of(new Spot(-15_000, 0, -40_000), new Spot(15_000, 0, -40_000), new Spot(
            15_000, 0, 40_000), new Spot(-15_000, 0, 40_000), new Spot(-15_000, 0, -40_000)));
    private final Valley valley = new Valley();
    private final Basin basin = new Basin(shore, 3_000, valley::high);
    private final Laked laked = new Laked(valley, List.of(basin));

    @Test
    void aShoreSaysHowFarWithinItASpotIsWhicheverWayRoundItIsDrawn() {
        assertEquals(30_000.0 * 80_000, shore.area(), 1);
        assertEquals(15_000, shore.within(0, 0), 1e-6);
        assertEquals(-5_000, shore.within(20_000, 0), 1e-6);
        final Shore other = new Shore(shore.corners().reversed());
        assertEquals(15_000, other.within(0, 0), 1e-6);
        final Shore.Step step = other.steps(1_000).stream().filter(one -> one.spot().across() > 14_999 && Math.abs(one
                .spot().along()) < 1_000).findFirst().orElseThrow();
        assertEquals(1, step.out().across(), 1e-9, "out of the lake is east on its east shore");
        assertThrows(IllegalArgumentException.class, () -> new Shore(List.of(new Spot(0, 0, 0), new Spot(1, 0, 0))));
    }

    @Test
    void itsWaterStandsWhereTheLandWasMeasuredAndItIsAsDeepAsIsKnownAndDeeperOffTheSteepShore() {
        assertEquals(LEVEL, basin.level(), 1);
        double most = 0;
        for (double across = -15_000; across <= 15_000; across += 200) {
            for (double along = -40_000; along <= 40_000; along += 200) {
                most = Math.max(most, basin.deep(across, along));
            }
        }
        assertEquals(3_000, most, 60);
        assertTrue(basin.deep(-12_000, 0) > 2 * basin.deep(12_000, 0));
        assertEquals(LEVEL - basin.deep(0, 0), laked.high(0, 0), 1e-6);
        assertTrue(basin.volume() > 0.2 * 3_000 * shore.area() && basin.volume() < 0.9 * 3_000 * shore.area());
    }

    @Test
    void theLandMeetsTheWaterAtTheShoreStandsOverItAllRoundAndIsAsItWasFurtherOff() {
        for (final Shore.Step step : shore.steps(1_000)) {
            final Spot by = step.spot();
            assertEquals(LEVEL, laked.high(by.across(), by.along()), 30, "at the shore");
            for (double out = 500; out <= 1_500; out += 250) {
                final Spot there = by.plus(step.out().times(out));
                assertTrue(laked.high(there.across(), there.along()) > LEVEL, "the lake runs out at " + there);
            }
        }
        final Spot off = new Spot(0, 0, 47_000);
        assertEquals(valley.high(off.across(), off.along()), laked.high(off.across(), off.along()), 1e-6);
        assertEquals(valley.high(-19_000, 0), laked.high(-19_000, 0), 1e-6);
    }

    @Test
    void nothingGrowsInItItsBedIsBareAndTheOtherWaterDrawnThereIsLeftOut() {
        assertEquals(Ground.SCREE, laked.cover(0, 0, 0, 1));
        assertEquals(Ground.GRASS, laked.cover(30_000, 0, 0, 1));
        assertTrue(laked.holds(0, 0, 0));
        assertFalse(laked.holds(0, 60_000, 0));
        assertEquals(List.<Grown>of(), laked.grown(laked::high));
        final Relief land = new Relief(laked, 200_000, 200_000, 20_000, 1_000);
        final List<Still.Lying> waters = new Still(land).waters();
        assertEquals(2, waters.size(), "the lake, and the sheet beyond it");
        assertEquals(1, new Still(land).pools().size());
        assertTrue(waters.getFirst().pieces().stream().flatMap(piece -> piece.corners().stream()).allMatch(
                corner -> corner.up() == basin.level()), "level");
        assertEquals(1, new Still(land).outside(valley.waters(laked::high)).size());
    }
}
