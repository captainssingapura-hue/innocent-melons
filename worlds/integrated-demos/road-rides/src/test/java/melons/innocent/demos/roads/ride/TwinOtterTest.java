package melons.innocent.demos.roads.ride;

import java.util.List;

import melons.innocent.core.air.Air;
import melons.innocent.core.flying.Craft;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Flying;
import melons.innocent.core.flying.FromSheet;
import melons.innocent.core.flying.Switched;
import melons.innocent.core.flying.Supply;
import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Round;
import melons.innocent.core.free.Solids;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.onboard.By;
import melons.innocent.core.onboard.Held;
import melons.innocent.core.onboard.Moved;
import melons.innocent.core.onboard.Onboard;
import melons.innocent.core.tick.Tick;
import melons.innocent.core.touch.Hold;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An aeroplane with two engines, high up, with both of them and with one. */
class TwinOtterTest {

    private static final int RATE = 120;
    private static final double CLIMBS = 52;

    /** As it is after so many seconds, told to go up, with those of its engines failed. */
    private Flight after(final int seconds, final List<Integer> failed) {
        final Sheet sheet = ((Aircraft) new CarAsked().offRoad("twin-otter")).sheet();
        final Craft craft = new FromSheet(sheet).craft();
        final Round round = new Solids(new Scene(), new Spot(0, 0, 0), 1, "land"::equals, of -> new Hold(1, 0.1, 0.8,
                0.1, 0.012, 0));
        Flight now = new Flight(craft, new Spot(0, 0, 0), new Turn(), 9.81, round).set(new Moves(new Spot(0, 500, 0),
                new Turn(), new Spot(0, 0, CLIMBS), new Spot(0, 0, 0)), new Supply.Full(((Carried.OnWings) sheet
                        .carried()).fed()).supply(), 9.81, round).in(round, new Air());
        Onboard onboard = new Onboard(now).set(new Held(0, 5_000, CLIMBS));
        for (int k = 0; k < seconds * RATE; k++) {
            onboard = onboard.stepped(By.ITSELF, new Moved(), new melons.innocent.core.onboard.Readings(now), 1.0
                    / RATE);
            now = new Flying().simulated(now, new Tick(k, RATE), List.of(new Switched(true, failed), onboard
                    .controls())).state();
        }
        return now;
    }

    @Test
    void withOneOfItsEnginesFailedItStillClimbsStraightOnButSlower() {
        final double both = after(30, List.of()).moves().at().up();
        for (final int k : List.of(0, 1)) {
            final Flight now = after(30, List.of(k));
            assertTrue(now.moves().at().up() > 530 && now.moves().at().up() < both - 50, () -> "at " + now.moves()
                    .at());
            assertEquals(0, new melons.innocent.core.onboard.Readings(now).heading(), 0.1);
            assertEquals(CLIMBS, now.moves().goes().length(), 4);
        }
    }
}
