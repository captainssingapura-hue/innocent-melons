package melons.innocent.demos.roads.ride;

import java.util.List;

import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Jets;
import melons.innocent.core.onboard.Moved;
import melons.innocent.core.onboard.Phase;
import melons.innocent.core.onboard.Readings;
import melons.innocent.core.vehicles.Leg;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The heaviest airliner, with two decks from end to end, of whose four engines only the inner two push back. */
class TwoDeckedTest extends AirlinerFlights {

    TwoDeckedTest() {
        super("380");
    }

    @Test
    void itCruisesAsFastAsKnown() {
        final Flight now = flown(going(251, HIGH), new Moved(), List.of(), 40);
        assertEquals(0.85, new Readings(now).mach(), 0.01);
        assertEquals(SEA, now.nought().up(), 8);
    }

    /** As heavy as it may be, off within the 3,000 m that are published; and down again, its outer engines idling. */
    @Test
    void itFliesAWholeFlightByItselfAsHeavyAsItMayBe() {
        final Flight up = until(ready(sheet.laden()), now -> !new Readings(now).rolling() && now.nought().along() > 200,
                90);
        assertTrue(new Readings(up).at().along() < 3_000, () -> "off at " + up.nought());
        final Flight low = until(up, now -> phase() == Phase.FLARES, 900);
        final double sinks = new Readings(until(low, now -> new Readings(now).under().far() < 0.3, 40)).climbs();
        assertTrue(sinks > -1.5 && sinks < 0, "at " + sinks);
        final double[] works = {0, 0};
        stood(until(low, now -> {
            if (now.controls().pushes() == 1) {
                works[0] = Math.max(works[0], ((Jets) now.supply()).works().get(1));
                works[1] = ((Jets) now.supply()).works().get(3);
            }
            return phase() == Phase.STANDS;
        }, 90), 2_300);
        assertTrue(works[0] > 0.3 && works[1] < 0.1, () -> "inner at " + works[0] + ", outer at " + works[1]);
    }

    @Test
    void anOuterEngineFailingAsItLiftsOffItKeepsStraightAndComesBack() {
        final Flight up = until(ready(sheet.laden()), now -> !new Readings(now).rolling() && now.nought().along() > 200,
                90);
        failed = List.of(0);
        final double[] aside = {0};
        final Flight on = until(up, now -> {
            aside[0] = Math.max(aside[0], Math.abs(now.nought().across()));
            return phase() == Phase.GOES;
        }, 240);
        assertEquals(Phase.GOES, phase());
        assertTrue(aside[0] < 10, () -> "aside by " + aside[0]);
        stood(until(on, now -> phase() == Phase.STANDS, 1_200), 2_300);
    }

    /** Coming in it leans no more one way and then the other than to stay on its line. */
    @Test
    void itComesStraightIn() {
        final Flight in = until(ready(sheet), now -> phase() == Phase.COMES_IN, 900);
        final Flight on = until(in, now -> new Readings(now).high() < 200, 60);
        final double[] leans = {0};
        until(on, now -> {
            leans[0] = Math.max(leans[0], Math.abs(new Readings(now).bank()));
            return phase() == Phase.FLARES;
        }, 90);
        assertEquals(Phase.FLARES, phase());
        assertTrue(Math.toDegrees(leans[0]) < 4, "leaning by " + Math.toDegrees(leans[0]));
    }

    @Test
    void allTwentyOfItsMainWheelsAreFoldedAway() {
        final Flight up = flown(going(130, 0), new Moved(), List.of(), 15);
        final Leg wing = up.craft().legs().getFirst().leg();
        assertEquals(100 * (wing.folds().orElseThrow().hinge().up() - wing.at().up()), up("left 2 wheels", up), 25);
        final Leg body = up.craft().legs().get(2).leg();
        final double higher = 100 * (body.folds().orElseThrow().hinge().up() - body.at().up());
        for (final String called : List.of("left body wheels", "left body 2 wheels", "left body 3 wheels")) {
            assertEquals(higher, up(called, up), 200, called);
        }
    }
}
