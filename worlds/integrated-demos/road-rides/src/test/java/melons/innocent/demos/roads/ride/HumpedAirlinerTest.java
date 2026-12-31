package melons.innocent.demos.roads.ride;

import java.util.List;

import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Jets;
import melons.innocent.core.flying.Rolls;
import melons.innocent.core.onboard.Moved;
import melons.innocent.core.onboard.Phase;
import melons.innocent.core.onboard.Readings;
import melons.innocent.core.vehicles.Leg;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The airliner with four engines and a hump, on four main legs. */
class HumpedAirlinerTest extends AirlinerFlights {

    HumpedAirlinerTest() {
        super("747");
    }

    /** What it burns is about what its fuel and how far it goes on that come to, an hour, as far as is remembered. */
    @Test
    void itCruisesAsFastAsKnownOnAboutItsFuel() {
        final Flight now = flown(going(252, HIGH), new Moved(), List.of(), 40);
        assertEquals(0.855, new Readings(now).mach(), 0.01);
        assertEquals(SEA, now.nought().up(), 8);
        assertEquals(10_800, ((Jets) now.supply()).burnt() * 3_600, 800);
    }

    @Test
    void itFliesAWholeFlightByItselfAsHeavyAsItMayBe() {
        final Flight up = until(ready(sheet.laden()), now -> !new Readings(now).rolling() && now.nought().along() > 200,
                90);
        assertTrue(new Readings(up).at().along() < 3_100, () -> "off at " + up.nought());
        final Flight low = until(up, now -> phase() == Phase.FLARES, 900);
        final double sinks = new Readings(until(low, now -> new Readings(now).under().far() < 0.3, 40)).climbs();
        assertTrue(sinks > -1.5 && sinks < 0, "at " + sinks);
        stood(until(low, now -> phase() == Phase.STANDS, 90), 2_300);
    }

    /** With three left it flies as before, only slower to climb. */
    @Test
    void anOuterEngineFailingAsItLiftsOffItGoesOnAsBeforeButClimbsSlower() {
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
    void theLegsUnderItsBodyTurnAgainstItsNoseWheel() {
        final List<Rolls> rolls = flown(ready(sheet), new Moved(0, 0, 1, 0), List.of(), 3).rolls();
        final double nose = rolls.getLast().steered();
        assertTrue(Math.abs(nose) > 0.1, "turned by " + nose);
        assertEquals(0, rolls.getFirst().steered(), 1e-9);
        assertTrue(rolls.get(2).steered() * nose < 0 && rolls.get(3).steered() * nose < 0);
        assertTrue(Math.abs(rolls.get(2).steered()) < 0.5 * Math.abs(nose));
    }

    @Test
    void allItsWheelsAreFoldedAway() {
        final Flight up = flown(going(130, 0), new Moved(), List.of(), 15);
        final Leg wing = up.craft().legs().getFirst().leg();
        final double hinge = 100 * (wing.folds().orElseThrow().hinge().up() - wing.at().up());
        assertEquals(hinge, up("left wheels", up), 25);
        final Leg body = up.craft().legs().get(2).leg();
        final double higher = 100 * (body.folds().orElseThrow().hinge().up() - body.at().up());
        assertTrue(up("left body wheels", up) > higher - 90, "up by " + up("left body wheels", up) + " of " + higher);
    }
}
