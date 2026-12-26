package melons.innocent.lifts.scene;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Machinery;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.working.Answering;
import melons.innocent.lifts.motion.Going;
import melons.innocent.lifts.spec.Bank;
import melons.innocent.lifts.spec.Deriving;
import melons.innocent.lifts.spec.Landing;
import melons.innocent.lifts.spec.Lift;
import melons.innocent.lifts.spec.Shaft;
import melons.innocent.lifts.spec.Stated;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.TreeSet;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A lift in a scene, called and sent by nobody in particular: whoever asks is answered, and no door opens on an empty
 * shaft.
 */
class LiftMoverTest {

    private static final double TICK = 1.0 / 120;
    private static final Path LIFT = new Path("the lift");
    private final Lift lift = new Deriving(new Bank(new Shaft(280, 230), IntStream.range(0, 8).mapToObj(at ->
            new Landing(String.valueOf(at + 1), 20 + at * 320)).toList(), 1, new Stated())).lifts().getFirst().lift();
    private final LiftInScene made = new LiftInScene(lift);
    private final Machinery machinery = new Machinery(Map.of("the lift", made.mover()));

    private Scene called(final Scene scene, final int at) {
        final Answering.Answer answer = ((Answering) scene.umbrella(LIFT)).asked(new Spot(0, 150 + at * 320, 170), "");
        return scene.changes().state(LIFT, answer.state()).scene();
    }

    @Test
    void whoeverAsksIsAnsweredAndNoDoorIsOpenWhereNoCarStands() {
        final Random chance = new Random(9);
        Scene now = new Scene().changes().rooted("the lift", made, new Frame()).scene();
        assertSame(now, machinery.ticked(now, TICK), "nothing is kept of one nobody has asked");
        final TreeSet<Integer> wanted = new TreeSet<>();
        for (int tick = 0; tick < 60_000; tick++) {
            if (tick < 40_000 && chance.nextInt(500) == 0) {
                final int at = chance.nextInt(8);
                wanted.add(at);
                now = called(now, at);
            }
            now = machinery.ticked(now, TICK);
            if (now.state(LIFT).isEmpty()) {
                continue;
            }
            final LiftState state = (LiftState) now.state(LIFT).get();
            for (int at = 0; at < 8; at++) {
                final double open = state.pose().of("landing " + (at + 1) + ", left leaf");
                if (open > 0) {
                    assertEquals(at * 320, state.pose().of("car"), 1e-9);
                    wanted.remove(at);
                }
            }
        }
        assertTrue(wanted.isEmpty(), "not come to: " + wanted);
        assertEquals(now, machinery.ticked(now, TICK), "at rest again");
    }

    @Test
    void inTheCarAFloorIsAskedForByItsNameAndOneItDoesNotStopAtIsRefused() {
        final Answering.Answer five = made.asked(new Spot(0, 150, 0), "5");
        assertEquals(java.util.List.of(4), ((LiftState) five.state().orElseThrow()).requests().landings());
        final Answering.Answer none = made.asked(new Spot(0, 150, 0), "12");
        assertEquals(Optional.empty(), none.state());
        assertTrue(none.said().startsWith("IT STOPS AT 1 2 3"), none.said());
        assertTrue(made.at(new Spot(0, 150, 0)).orElseThrow().typed());
        assertEquals(Optional.empty(), made.at(new Spot(900, 150, 170)));
        assertTrue(((LiftState) five.state().get()).going() instanceof Going.Standing);
    }
}
