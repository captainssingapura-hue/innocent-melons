package melons.innocent.demos.roads.ride;

import com.example.fxsuite.texture.touch.Touches;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.play.Step;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.tick.Tick;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.sound.core.Part;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An aircraft flown by the keys in the same drive that anything on wheels is driven in. */
class AloftTest {

    private final Garage garage = new Garage(new Aircraft());
    private final Controls controls = new Controls(garage);

    /** It once each of {@code keys} has been held so many seconds, over level ground; "N" and the like are pressed. */
    private Rough flown(final int each, final List<Set<String>> keys) {
        final Steered hands = new Steered((long) keys.size() * each * Ridable.RATE);
        hands.by(step -> {
            final Set<String> held = keys.get((int) Math.min(keys.size() - 1, (step - 1) / (each * Ridable.RATE)));
            final boolean first = (step - 1) % (each * Ridable.RATE) == 0;
            return new Step(held, first ? new ArrayList<>(held) : List.of(), 0, 0, false, 0, 0, false);
        });
        final RoughDriven run = new RoughDriven(hands, Optional.empty(), Optional.empty(), new SetDown(garage.first(),
                new Frame(), false, around(),
                (x, z) -> 0), controls, now -> { });
        while (!run.over()) {
            run.stepped(1.0 / Ridable.RATE);
        }
        return run.now();
    }

    /** Level ground, and nothing on it. */
    private Around around() {
        final Scene level = new Scene().changes().rooted(Stacked.LAND, new Plain(new Bounds(new Spot(-1e5, -1e3, -1e5),
                new Spot(1e5, 0, 1e5))), new Frame()).scene();
        return new Around(() -> level, new Touches().table(), controls, new GroundIs("dry"));
    }

    private double fast(final Rough it) {
        return it.moves().goes().length();
    }

    @Test
    void setDownItStandsOnItsSkidsUpright() {
        final Rough it = flown(3, List.of(Set.of()));
        assertEquals(0, it.nought().up(), 0.02);
        assertEquals(1, it.over().up(), 1e-4);
        assertEquals(0, fast(it), 1e-3);
    }

    @Test
    void climbedAndLetGoItStandsStillInTheAir() {
        final Rough it = flown(4, List.of(Set.of("W"), Set.of()));
        assertTrue(it.nought().up() > 5, () -> "up at " + it.nought());
        assertEquals(0, fast(it), 0.1);
        assertEquals(1, it.over().up(), 1e-3);
    }

    @Test
    void theArrowsTakeItAheadAndAsideAndTheTurnIsAnothers() {
        final Rough ahead = flown(4, List.of(Set.of("W"), Set.of("UP")));
        assertTrue(ahead.nought().along() > 10 && Math.abs(ahead.nought().across()) < 1, () -> "at " + ahead.nought());
        final Rough aside = flown(4, List.of(Set.of("W"), Set.of("RIGHT")));
        assertTrue(aside.nought().across() > 5 && aside.ahead().along() > 0.99, () -> "at " + aside.nought());
        final Rough turned = flown(4, List.of(Set.of("W"), Set.of("D"), Set.of()));
        assertTrue(turned.ahead().along() < 0.9, () -> "turned to " + turned.ahead());
        final Spot off = turned.moves().at().minus(flown(4, List.of(Set.of())).moves().at());
        assertTrue(Math.hypot(off.across(), off.along()) < 0.1, () -> "about where it stood, but for " + off);
    }

    @Test
    void broughtDownItStandsWhereItCameDown() {
        final Rough it = flown(4, List.of(Set.of("W"), Set.of("S"), Set.of("S"), Set.of("S"), Set.of("S"), Set.of()));
        assertEquals(0, it.nought().up(), 0.02);
        assertEquals(0, fast(it), 1e-3);
        assertEquals(1, it.over().up(), 1e-3);
    }

    @Test
    void askedBackToTheStartItIsThereAgainAndFliesOff() {
        final Rough back = flown(4, List.of(Set.of("W"), Set.of("UP"), Set.of("B")));
        assertEquals(0, back.nought().length(), 0.1);
        final Rough off = flown(4, List.of(Set.of("W"), Set.of("UP"), Set.of("B"), Set.of("W")));
        assertTrue(off.nought().up() > 5, () -> "up at " + off.nought());
    }

    /** Its engine failed in the air, it stands there on its battery, and is brought down on it. */
    @Test
    void itsEngineFailedItIsLandedOnItsBattery() {
        final String off = Aloft.ENGINE_OFF;
        final Rough up = flown(4, List.of(Set.of("W"), Set.of(off)));
        assertTrue(up.nought().up() > 5 && fast(up) < 0.2, () -> "up at " + up.nought());
        assertTrue(controls.panel().reads().get().contains("Engine stopped"), "and the panel says so");
        final Rough down = flown(4, List.of(Set.of("W"), Set.of(off, "S"), Set.of(off, "S"), Set.of(off, "S"), Set.of(
                off, "S"), Set.of(off)));
        assertEquals(0, down.nought().up(), 0.02);
        assertEquals(1, down.over().up(), 1e-3);
    }

    /** Its rotors are heard over its engine, each by how it turns; and with that failed, they alone. */
    @Test
    void itIsHeardByItsRotorsAndItsEngine() {
        final Aircraft craft = new Aircraft();
        final Voiced voiced = craft.voices().heard(craft.drive());
        final Aloft up = held(new Aloft(craft, flown(1, List.of(Set.of()))), Set.of("W"), 3);
        final double[] flying = levels(voiced, up);
        assertEquals(5, flying.length, "an engine and four rotors");
        assertTrue(Arrays.stream(flying).allMatch(level -> level > 0.02), () -> Arrays.toString(flying));
        final double[] failed = levels(voiced, held(up, Set.of(Aloft.ENGINE_OFF), 6));
        assertTrue(failed[0] < 0.002 && failed[1] > 0.02, () -> Arrays.toString(failed));
    }

    private Aloft held(final Aloft from, final Set<String> keys, final int seconds) {
        Aloft now = from;
        for (int step = 0; step < seconds * Ridable.RATE; step++) {
            now = now.stepped(new Step(keys, List.of(), 0, 0, false, 0, 0, false), around(), new Tick(step,
                    Ridable.RATE));
        }
        return now;
    }

    /** How loud each part of it is as {@code now} is: over the second of two halves of a second. */
    private double[] levels(final Voiced voiced, final Aloft now) {
        final double[] sums = new double[5];
        for (int step = 0; step < 120; step++) {
            final List<Part> parts = voiced.parts(now.running().drive(), new Tick(step, Ridable.RATE));
            for (int k = 0; k < parts.size() && step >= 60; k++) {
                sums[k] += Math.pow(parts.get(k).block().level(), 2) / 60;
            }
        }
        return Arrays.stream(sums).map(Math::sqrt).toArray();
    }

    @Test
    void failedInTheConsoleItsEngineIsOffAtEveryStepTillItIsNot() {
        final Dial engine = controls.panel().dials().stream().filter(dial -> dial.steps().contains("failed"))
                .findFirst().orElseThrow();
        engine.set(1);
        assertTrue(controls.with(new Step()).held().contains(Aloft.ENGINE_OFF));
        assertTrue(controls.with(new Step()).held().contains(Aloft.ENGINE_OFF));
        engine.set(0);
        assertTrue(controls.with(new Step()).held().isEmpty());
    }

    @Test
    void theArrowsFlyItAndTurnNoCamera() {
        final Aloft it = new Aloft(new Aircraft(), new SetDown(garage.first(), new Frame(), false, new
                Around(Scene::new, new Touches().table(), controls, new GroundIs("dry")), (x, z) -> 0).first());
        final Step step = new Step(Set.of("UP", "LEFT", "W"), List.of("V"), 3, 1, false, 0, 0, false);
        assertEquals(new Step(Set.of("W"), List.of("V"), 3, 1, false, 0, 0, false), it.looks(step));
    }
}
