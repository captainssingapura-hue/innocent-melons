package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.texture.touch.Touches;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.flight.Below;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.walk.Stacked;
import org.junit.jupiter.api.Test;

/** Another vehicle is chosen while one is driven, and goes on in its place. */
class AnotherVehicleTest {

    private static final int BEFORE = 4 * Ridable.RATE;
    private final Garage garage = new Garage(new CarAsked());
    private final Controls controls = new Controls(garage);
    private final List<Rough> all = new ArrayList<>();

    private Dial vehicle() {
        return controls.panel().dials().getFirst();
    }

    private int called(final String name) {
        return vehicle().steps().indexOf(name);
    }

    /** Driven round to the right for so long, then as {@code other} for as long again. */
    private void driven(final String other, final Below below) {
        final Scene level = new Scene().changes().rooted(Stacked.LAND, new Plain(new Bounds(new Spot(-1e5, -1e3, -1e5),
                new Spot(1e5, 0, 1e5))), new Frame()).scene();
        final Steered hands = new Steered(2L * BEFORE);
        hands.by(step -> new Step(Set.of("W", "D"), List.of(), 0, 0, false, 0, 0, false));
        final RoughDriven run = new RoughDriven(hands, Optional.empty(), Optional.empty(), new SetDown(garage.first(),
                new Frame(), false, new Around(() -> level, new Touches().table(), controls, new GroundIs("dry")),
                below), controls, all::add);
        while (!run.over()) {
            if (all.size() == BEFORE) {
                vehicle().set(called(other));
            }
            run.stepped(1.0 / Ridable.RATE);
        }
    }

    @Test
    void itStandsWhereTheOtherWasHeadingAsThatDidAndDrivesOn() {
        driven("A bus", (x, z) -> 0);
        final Rough last = all.get(BEFORE - 1);
        final Rough next = all.get(BEFORE + 1);
        assertEquals(6, next.wheels().size(), "a bus stands on six");
        assertTrue(next.nought().minus(last.nought()).length() < 0.5, () -> last.nought() + ", then " + next.nought());
        assertTrue(next.ahead().dot(last.ahead()) > 0.999, "it heads as that did");
        assertTrue(next.moves().goes().length() < 0.5, "it begins at rest");
        assertTrue(all.getLast().nought().minus(next.nought()).length() > 5, "and goes off from there");
    }

    @Test
    void backToTheFirstItIsAsItWas() {
        final int first = vehicle().step();
        driven("A quad", (x, z) -> 0);
        assertTrue(all.getLast().build().mass() < 1_000, "a quad is light");
        vehicle().set(first);
        final Step step = controls.with(new Step());
        assertEquals(garage.first().sheet(), controls.other(step).orElseThrow().sheet());
        assertTrue(controls.other(controls.with(new Step())).isEmpty(), "it is asked for once");
    }

    @Test
    void aViewChosenInTheConsoleIsAskedForOnce() {
        final Dial views = controls.panel().dials().stream().filter(dial -> dial.steps().contains(View.DASH.said()))
                .findFirst().orElseThrow();
        views.chosen(View.DASH.ordinal());
        final Looking looked = new Looking(garage.first()).stepped(controls.with(new Step()), 1);
        assertEquals(View.DASH, looked.view());
        assertTrue(controls.with(new Step()).pressed().isEmpty());
        assertEquals(View.DASH, looked.of(garage.of(called("A quad"))).view(), "and stays, another vehicle driven");
    }

    @Test
    void withNoRoomForItThereItStandsWhereThereIs() {
        // walls either side of where the first goes, near enough for it and for nothing wider or longer
        driven("A bus", (x, z) -> all.size() < BEFORE || Math.hypot(x, z) > 3_500 ? 0 : 400 * Math.floorMod(Math.round(
                z / 150), 2));
        assertTrue(all.get(BEFORE + 1).nought().minus(all.get(BEFORE - 1).nought()).length() > 3);
        assertEquals(0, all.get(BEFORE + 1).nought().up(), 0.3, "not on a wall");
    }
}
