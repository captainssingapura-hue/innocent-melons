package melons.innocent.maps.airfield;

import java.util.List;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.onboard.Airstrip;
import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The airfield: what is laid lies on the land, and whoever comes in to a strip has nothing in the way. */
class AirfieldLandTest {

    private final AirfieldLand land = new AirfieldLand();

    /** How high the land is at a spot, in metres. */
    private double high(final Spot at) {
        return land.high(at.across() * 100, at.along() * 100) / 100;
    }

    @Test
    void everySlabLiesOnTheLandAndTheLandIsNowhereOverIt() {
        for (final Slab slab : new Laidout().all()) {
            for (double on = 0; on <= slab.far(); on += 5) {
                for (double right = -slab.wide() / 2; right <= slab.wide() / 2; right += slab.wide() / 8) {
                    final Spot at = slab.at(right, on);
                    final double over = at.up() - land.datum() / 100 + Laid.OVER / 100 - high(at);
                    assertTrue(over > 0.02 && over < 0.4, () -> slab.called() + " is " + over + " over the land at " +
                            at);
                }
            }
        }
    }

    @Test
    void whoeverComesInToAStripOrLeavesItHasTheLandWellUnderHim() {
        for (final Airstrip strip : land.strips()) {
            for (final Airstrip.Way way : List.of(strip.way(true), strip.way(false))) {
                for (double out = 100; way.use().landed() && out < 3_000; out += 20) {
                    final double glides = Math.min(150, Math.tan(way.use().glides()) * (out + 25));
                    final Spot at = way.at(-out);
                    final double over = at.up() + glides - high(at);
                    assertTrue(over > Math.min(40, 0.6 * glides), way.called() + ", " + out + " out: only " + over);
                }
                for (double out = 100; way.use().left() && out < 2_000; out += 20) {
                    final Spot at = way.at(way.far() + out);
                    assertTrue(at.up() + 0.06 * out > high(at), way.called() + ", climbing out");
                }
            }
        }
    }

    @Test
    void theFieldIsLevelAndTheHillsAreNoHigherThanAFlightRoundItGoes() {
        double most = 0;
        for (double x = -4_700; x <= 4_700; x += 50) {
            for (double z = -6_300; z <= 6_300; z += 50) {
                most = Math.max(most, high(new Spot(x, 0, z)) + land.datum() / 100);
            }
        }
        assertTrue(most > 150 && most < 285, "as high as " + most);
        assertEquals(0, high(new Spot(400, 0, 1_200)) + land.datum() / 100, 1e-9);
    }

    @Test
    void whatIsPaintedAndWhatIsNotCoverASlabOnce() {
        final Slab runway = new Laidout().runway();
        double all = 0;
        for (final boolean painted : new boolean[] {true, false}) {
            all += runway.pieces(0, runway.far(), painted).stream().mapToDouble(one -> (one.right() - one.left()) * (one
                    .far() - one.near())).sum();
        }
        assertEquals(runway.far() * runway.wide(), all, 1e-6);
    }

    @Test
    void itIsMadeAsItIsSaidWhereItIsWalkedOn() {
        final Relief relief = land.relief();
        final Spot at = new Spot(3_600, 0, 2_100);
        assertEquals(high(at), relief.made(at.across() * 100, at.along() * 100) / 100, 0.5);
    }
}
