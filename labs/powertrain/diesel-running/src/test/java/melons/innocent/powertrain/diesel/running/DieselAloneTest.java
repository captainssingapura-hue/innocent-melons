package melons.innocent.powertrain.diesel.running;

import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.moving.Moved;
import melons.innocent.parts.moving.Posture;
import melons.innocent.powertrain.diesel.TruckBuilds;
import melons.innocent.powertrain.running.EngineStand;
import melons.innocent.powertrain.running.StandAsked;
import melons.innocent.powertrain.running.StandLoad;
import melons.innocent.powertrain.running.Stood;
import melons.innocent.sound.voices.EngineFacts;
import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The truck's diesel by itself: its parts turning together, and measured on the test stand. */
class DieselAloneTest {

    private static final double STEP = 1.0 / 120;
    private static final double HORSES = 0.7457;
    private final DieselAlone six = new DieselAlone(new TruckBuilds().six(), new DieselMotor().motor());

    private Stood measured(final double revs, final double throttle, final double braking) {
        final EngineStand stand = new EngineStand(six.motor(), six.brake());
        Stood now = new Stood();
        for (int k = 0; k < 8 / STEP; k++) {
            now = stand.stepped(now, new StandAsked(true, throttle, braking, new StandLoad(StandLoad.Way.HELD, revs)),
                    STEP);
        }
        return now;
    }

    @Test
    void theStandReadsWhatItsMakerSays() {
        assertEquals(505, measured(1_625, 1, 0).kilowatts() / HORSES, 2);
        assertEquals(2_508, measured(975, 1, 0).taken(), 1);
    }

    /** Its brake holds the harder the faster, and half of it half as hard: some 210 horsepower at its limit. */
    @Test
    void itsBrakeHoldsAsItsLobesHaveIt() {
        double before = 0;
        for (final double revs : new double[] {1_000, 1_300, 1_600, 1_900, 2_090}) {
            final double held = measured(revs, 0, 0).taken() - measured(revs, 0, 1).taken();
            final double horses = held * revs * Math.PI / 30 / 1_000 / HORSES;
            System.out.printf(Locale.ROOT, "braked at %.0f: %.0f newton metres, %.0f horsepower%n", revs, held, horses);
            assertTrue(horses > before, "more the faster");
            before = horses;
            assertEquals(held / 2, measured(revs, 0, 0).taken() - measured(revs, 0, 0.5).taken(), 1e-6);
        }
        assertEquals(211, before, 15);
    }

    /** Its crank goes once round, and its camshafts half; after two, every part but its accessories' is back. */
    @Test
    void itsPartsTurnTogether() {
        final Map<String, PartAt> parts = six.built().placed().keySet().stream().collect(Collectors.toMap(PartAt::said,
                p -> p));
        final Posture rest = six.turned(0, 0);
        final Posture twice = six.turned(720, 0);
        final Posture some = six.turned(100, 0);
        assertTrue(rest.parts().size() > 150 && parts.keySet().containsAll(rest.parts().keySet()));
        for (final String name : some.parts().keySet()) {
            final Moved at = rest.parts().get(name).moved();
            if (name.contains("six piston ") || name.contains("camshaft") || name.contains("crankshaft")) {
                assertTrue(at.at().length() < 1e-6, name);
            }
            // a valve open as the crank rests is as far open twice round
            if (!name.contains("gear") && !name.contains("pulley")) {
                assertTrue(twice.parts().get(name).moved().at().minus(at.at()).length() < 1e-6, name);
            }
        }
        assertTrue(some.parts().values().stream().filter(p -> p.moved().at().length() > 0.01).count() > 60);
        assertTrue(six.built().placed().keySet().stream().filter(p -> six.closing(p.part()))
                .noneMatch(p -> rest.parts().containsKey(p.said())), "what closes it in stands still");
    }

    @Test
    void itsBoostComesWithItsWork() {
        assertEquals(1, six.boost(new EngineFacts(1_400, 1, 1)).orElseThrow(), 1e-9);
        assertEquals(0, six.boost(new EngineFacts(600)).orElseThrow(), 1e-9);
        assertEquals(six.motor().idle(), six.spec().idle());
    }
}
