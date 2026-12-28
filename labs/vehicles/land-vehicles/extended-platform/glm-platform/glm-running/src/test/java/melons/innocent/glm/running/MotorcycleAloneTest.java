package melons.innocent.glm.running;

import melons.innocent.parts.core.PartAt;
import melons.innocent.powertrain.alone.EngineRuns;
import melons.innocent.powertrain.running.EngineStand;
import melons.innocent.powertrain.running.StandAsked;
import melons.innocent.powertrain.running.StandLoad;
import melons.innocent.powertrain.running.Stood;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The motorcycle's twin by itself, through the motorcycle's own pipes: started and measured on the test stand. */
class MotorcycleAloneTest {

    private static final double STEP = 1.0 / 120;

    private final EngineRuns<?> engine = new MotorcycleAlone().runs();

    private Stood run(final StandLoad load, final double throttle) {
        final EngineStand stand = new EngineStand(engine.motor(), engine.brake());
        Stood now = new Stood();
        for (int k = 0; k < 6 / STEP; k++) {
            now = stand.stepped(now, new StandAsked(true, throttle, 0, load), STEP);
        }
        return now;
    }

    @Test
    void itStartsIdlesAndPullsAsWhatItIsAfter() {
        final Stood idling = run(new StandLoad(), 0);
        assertTrue(idling.engine().fires());
        assertEquals(engine.motor().idle(), idling.engine().revs(), 15);
        assertEquals(100, run(new StandLoad(StandLoad.Way.HELD, 7_750), 1).kilowatts(), 2);
        assertEquals(new MotorcycleAlone().voice().spec(), engine.spec());
    }

    /** The belt to the back wheel is the motorcycle's; what drives that, out of the crankcase, is the engine's. */
    @Test
    void itHasNothingOfTheMotorcycles() {
        final List<String> names = new MotorcycleAlone().alone().built().placed().keySet().stream().map(PartAt::said)
                .toList();
        assertTrue(names.contains("V2 output pulley"));
        assertFalse(names.contains("V2 rear pulley"));
        assertFalse(names.contains("V2 drive belt"));
    }
}
