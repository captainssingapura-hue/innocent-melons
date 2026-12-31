package melons.innocent.maps.airfield;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.onboard.Airstrip;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Stretch;
import org.junit.jupiter.api.Test;

class PortLandTest {

    private final PortLand land = new PortLand();

    /** How high the land is over the field at a spot, in metres. */
    private double high(final double across, final double along) {
        return (land.high(across * 100, along * 100) + land.datum()) / 100;
    }

    @Test
    void everySlabLiesOnTheLandAndTheLandIsNowhereOverIt() {
        for (final Slab slab : land.slabs()) {
            for (double on = 0; on <= slab.far(); on += 10) {
                for (double right = -slab.wide() / 2; right <= slab.wide() / 2; right += slab.wide() / 8) {
                    final Spot at = slab.at(right, on);
                    final double over = Laid.OVER / 100 - high(at.across(), at.along());
                    assertTrue(over > 0.02 && over < 0.4, () -> slab.called() + " is " + over + " over it at " + at);
                }
            }
        }
    }

    @Test
    void noTwoSlabsLieOverEachOther() {
        for (final Slab one : land.slabs()) {
            for (final Slab other : land.slabs()) {
                for (double on = 1; one != other && on < one.far(); on += 5) {
                    for (final double right : new double[] {1 - one.wide() / 2, 0, one.wide() / 2 - 1}) {
                        final Spot at = one.at(right, on);
                        assertTrue(other.outside(at.across(), at.along()) > 0, one.called() + " and " + other.called());
                    }
                }
            }
        }
    }

    @Test
    void whoeverComesInFromSixHundredMetresUpOrClimbsOutHasTheLandWellUnderHim() {
        for (final Airstrip strip : land.strips()) {
            for (final Airstrip.Way way : List.of(strip.way(true), strip.way(false))) {
                for (double out = 100; out < 11_500; out += 20) {
                    final Spot in = way.at(-out);
                    final double glides = Math.tan(way.use().glides()) * (out + 25);
                    assertTrue(glides - high(in.across(), in.along()) > 0.6 * Math.min(100, glides), "coming in " +
                            out);
                    final Spot on = way.at(way.far() + out);
                    assertTrue(0.04 * out > high(on.across(), on.along()), "climbing out " + out);
                }
            }
        }
    }

    @Test
    void itsLightsStandOnLevelLandBesideTheRunwayAndNotOnIt() {
        final List<Lights> all = new Lighted(PortLaid.RUNWAY, PortLaid.WIDE, 0).all();
        final Slab runway = new PortLaid().runway();
        all.forEach(lights -> lights.lamps().forEach(lamp -> {
            assertEquals(0, high(lamp.across(), lamp.along()), 1e-9, lights.called());
            assertTrue(runway.outside(lamp.across(), lamp.along()) > 0.5, lights.called());
        }));
    }

    @Test
    void allThatIsLaidIsMadeAndEachIsCalledSomethingElse() {
        final Relief relief = land.relief();
        final List<Stretch> all = land.laid().stream().map(one -> one.on(relief)).toList();
        assertEquals(all.size(), all.stream().map(Stretch::name).distinct().count());
    }
}
