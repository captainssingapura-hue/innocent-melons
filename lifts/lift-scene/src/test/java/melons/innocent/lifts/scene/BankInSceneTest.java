package melons.innocent.lifts.scene;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Machinery;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Laws;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.working.Answering;
import melons.innocent.lifts.spec.Bank;
import melons.innocent.lifts.spec.Deriving;
import melons.innocent.lifts.spec.Landing;
import melons.innocent.lifts.spec.Shaft;
import melons.innocent.lifts.spec.Stated;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeSet;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Three lifts side by side, called together and sent one by one. */
@Tag("slow")
class BankInSceneTest {

    private static final double TICK = 1.0 / 120;
    private static final Path BANK = new Path("the lifts");
    private final BankInScene made = new BankInScene(new Deriving(new Bank(new Shaft(870, 230), IntStream.range(0, 10)
            .mapToObj(at -> new Landing(String.valueOf(at + 1), at * 400)).toList(), 3, new Stated())).lifts());
    private final Machinery machinery = new Machinery(Map.of("the lifts", made.mover()));

    private Scene asked(final Scene scene, final Spot spot, final String word) {
        final Answering.Answer answer = ((Answering) scene.umbrella(BANK)).asked(spot, word);
        return scene.changes().state(BANK, answer.state()).scene();
    }

    private Scene gone(final Scene from, final double seconds) {
        Scene scene = from;
        for (int tick = 0; tick < seconds / TICK; tick++) {
            scene = machinery.ticked(scene, TICK);
        }
        return scene;
    }

    private BankState state(final Scene scene) {
        return (BankState) scene.state(BANK).orElseThrow();
    }

    private Scene first() {
        return new Scene().changes().rooted("the lifts", made, new Frame()).scene();
    }

    @Test
    void itHoldsToTheLawsOfAnyUmbrellaObject() {
        assertEquals(List.of(), new Laws(made, 30).problems());
    }

    @Test
    void oneOfThemComesToWhoeverCallsAndTheOthersStay() {
        final Scene come = gone(asked(first(), new Spot(290, 2_150, 170), ""), 25);
        final List<LiftState> lifts = state(come).lifts();
        assertEquals(1, lifts.stream().filter(lift -> lift.pose().of("car") == 2_000).count());
        assertEquals(2, lifts.stream().filter(lift -> lift.pose().of("car") == 0).count());
    }

    @Test
    void theNearestComesAndOneCalledTwiceComesOnce() {
        // the first is sent up to the eighth, and from then on it is nearer to the seventh than those below
        final Scene up = gone(asked(first(), new Spot(-295, 100, 0), "8"), 40);
        assertEquals(2_800, state(up).lifts().getFirst().pose().of("car"), 1e-9);
        final Scene called = asked(asked(up, new Spot(0, 2_500, 170), ""), new Spot(295, 2_500, 170), "");
        assertEquals(List.of(6), state(called).lifts().getFirst().requests().landings());
        assertTrue(state(called).lifts().subList(1, 3).stream().allMatch(lift -> lift.requests().landings().isEmpty()));
    }

    @Test
    void whoeverIsInACarSendsThatOne() {
        final Scene sent = asked(first(), new Spot(295, 100, 0), "5");
        assertEquals(List.of(4), state(sent).lifts().getLast().requests().landings());
        assertEquals(1, state(sent).lifts().stream().filter(lift -> !lift.requests().landings().isEmpty()).count());
        assertTrue(made.at(new Spot(295, 100, 0)).orElseThrow().of().startsWith("LIFT 3 IS AT 1"));
    }

    @Test
    void everybodyIsComeToInTheEndAndThenAllAreAtRest() {
        final Random chance = new Random(4);
        Scene now = first();
        final TreeSet<Integer> wanted = new TreeSet<>();
        for (int tick = 0; tick < 40_000; tick++) {
            if (tick < 25_000 && chance.nextInt(200) == 0) {
                final int at = chance.nextInt(10);
                wanted.add(at);
                now = asked(now, new Spot(0, 100 + at * 400, 170), "");
            }
            now = machinery.ticked(now, TICK);
            if (now.state(BANK).isPresent()) {
                state(now).lifts().forEach(lift -> wanted.removeIf(at -> lift.pose().of("landing " + (at + 1)
                        + ", left leaf") > 0));
            }
        }
        assertTrue(wanted.isEmpty(), "not come to: " + wanted);
        assertEquals(now, machinery.ticked(now, TICK), "at rest again");
    }
}
