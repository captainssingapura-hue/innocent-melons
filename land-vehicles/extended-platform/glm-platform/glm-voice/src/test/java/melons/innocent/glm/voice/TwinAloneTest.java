package melons.innocent.glm.voice;

import melons.innocent.extended.running.EngineStand;
import melons.innocent.extended.running.StandAsked;
import melons.innocent.extended.running.StandLoad;
import melons.innocent.extended.running.Stood;
import melons.innocent.extended.travel.Posture;
import melons.innocent.glm.core.PartAt;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The motorcycle's twin by itself: started and measured on the test stand, and its parts turning. */
class TwinAloneTest {

    private static final double STEP = 1.0 / 120;
    private final TwinAlone twin = new TwinAlone();

    private Stood run(final StandLoad load, final double throttle) {
        final EngineStand stand = new EngineStand(twin.motor(), twin.brake());
        Stood now = new Stood();
        for (int k = 0; k < 6 / STEP; k++) {
            now = stand.stepped(now, new StandAsked(true, throttle, 0, load), STEP);
        }
        return now;
    }

    @Test
    void itStartsIdlesAndPulls() {
        final Stood idling = run(new StandLoad(), 0);
        assertTrue(idling.engine().fires());
        assertEquals(1_100, idling.engine().revs(), 15);
        assertEquals(100, run(new StandLoad(StandLoad.Way.HELD, 7_750), 1).kilowatts(), 2);
        assertEquals(twin.spec().idle(), twin.motor().idle());
        assertEquals(twin.spec().limit(), twin.motor().limit());
    }

    /** The belt to the back wheel is the motorcycle's; what drives that, out of the crankcase, is the engine's. */
    @Test
    void itHasNothingOfTheMotorcycles() {
        final List<String> names = twin.built().placed().keySet().stream().map(PartAt::said).toList();
        assertTrue(names.contains("V2 output pulley"));
        assertFalse(names.contains("V2 rear pulley"));
        assertFalse(names.contains("V2 drive belt"));
    }

    @Test
    void whatTurnsTurnsAndWhatClosesItInDoesNot() {
        final Posture rest = twin.turned(0, 0);
        final Posture some = twin.turned(100, 0);
        // all but its valves: one or another of those is open however it stands
        rest.parts().entrySet().stream().filter(e -> !e.getKey().contains("valve"))
                .forEach(e -> assertTrue(e.getValue().moved().at().length() < 1e-9, e.getKey()));
        assertTrue(some.parts().size() > 10);
        assertFalse(twin.built().placed().keySet().stream().filter(p -> twin.closing(p.part()))
                .anyMatch(p -> some.parts().containsKey(p.said())));
    }
}
