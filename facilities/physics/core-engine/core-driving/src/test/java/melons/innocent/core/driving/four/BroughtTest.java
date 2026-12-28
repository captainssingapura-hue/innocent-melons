package melons.innocent.core.driving.four;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import melons.innocent.core.driving.Brought;
import melons.innocent.core.driving.Told;
import melons.innocent.core.driving.Open;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.step.Explained;
import melons.innocent.core.tick.Tick;
import org.junit.jupiter.api.Test;

/** A car whose step the core found something in the way of: it is where it was brought to, and goes on from there. */
class BroughtTest {

    private final Drove drove = new Drove(new Car());
    private final Grip engine = new Grip();
    private final Gripped going = drove.driven(new Open(), 20, new Told(0.3, 0, 0.4), 2).getLast().car();
    private final Tick tick = new Tick(0, 120);
    private final Explained<?, Gripped, Why> stepped = engine.simulated(going, tick, List.of(new Told()));

    @Test
    void broughtSomewhereItIsThereOnItsRoadHeadingSoWithWhatSpeedItKept() {
        final Spot at = stepped.state().going().at().plus(new Spot(-7, 0, -11));
        final Gripped after = engine.correctionS1(going, tick, engine.simulated(going, tick, List.of(new Told())), List
                .of(new Brought(at, stepped.state().going().heading() - 3, 0.25, -0.5))).state();
        assertEquals(at.across(), after.going().at().across(), 0.01);
        assertEquals(at.along(), after.going().at().along(), 0.01);
        assertEquals(0, Math.IEEEremainder(stepped.state().going().heading() - 3 - after.going().heading(), 360), 1e-6);
        assertEquals(stepped.state().speed() / 4, after.speed(), 1e-9);
        assertEquals(-0.5, after.own().yaw());
    }

    @Test
    void whereNothingWasFoundItsStepStands() {
        assertEquals(stepped.state(), engine.correctionS1(going, tick, engine.simulated(going, tick, List.of(
                new Told())), List.of()).state());
    }
}
