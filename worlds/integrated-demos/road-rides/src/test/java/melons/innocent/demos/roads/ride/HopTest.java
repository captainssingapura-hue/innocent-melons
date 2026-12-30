package melons.innocent.demos.roads.ride;

import com.example.fxsuite.texture.touch.Touches;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.play.Sticks;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Slung;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.onboard.Leg;
import melons.innocent.core.onboard.Trip;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.tick.Tick;
import melons.innocent.grounds.walk.Stacked;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A helicopter sent off by itself: over what is in its way, and down where there is room. */
class HopTest {

    private static final int RATE = 120;
    private static final double CM = 100;

    /** How high a flight was over the ridge at the lowest, and how it ended. */
    private record Gone(double lowest, Aloft last) {

        Flight flight() {
            return last.now();
        }

        Trip trip() {
            return ((Flier) last.flier()).hop().orElseThrow().trip();
        }
    }

    /** It gone until {@code over} says, {@code pressed} at the start and {@code held} from {@code from} seconds on. */
    private Gone gone(final Set<String> pressed, final double from, final Set<String> held, final Predicate<
            Aloft> over) {
        return gone("helicopter", 150, pressed, from, held, over);
    }

    private Gone gone(final String kind, final double most, final Set<String> pressed, final double from, final Set<
            String> held, final Predicate<Aloft> over) {
        final Aircraft craft = (Aircraft) new CarAsked().offRoad(kind);
        final Controls controls = new Controls(new Garage(craft));
        // a ridge eighty metres high across its way half a kilometre on, and trees where it is sent
        final LooksDown lies = new LooksDown((across, along) -> Math.max(0, 80 - Math.abs(along / CM - 500)) * CM,
                (across, along) -> along / CM > 920 && along / CM < 1_060 ? 20 * CM : 0, (across, along) -> false);
        final Scene level = new Scene().changes().rooted(Stacked.LAND, new Plain(new Bounds(new Spot(-1e6, -1e3, -1e6),
                new Spot(1e6, 0, 1e6))), new Frame()).scene();
        final Around around = new Around(() -> level, new Touches().table(), controls, new GroundIs("dry"), new Winds(),
                lies);
        Aloft now = new Aloft(craft, new SetDown(craft, new Frame(), false, around, (x, z) -> 0).first());
        double lowest = Double.MAX_VALUE;
        for (int k = 0; k < most * RATE && !over.test(now); k++) {
            final Set<String> keys = k == RATE ? pressed : k > from * RATE ? held : Set.of();
            now = now.stepped(new Step(keys, List.copyOf(k == RATE ? pressed : Set.of()), 0, 0, false, 0, 0, false,
                    new Sticks()), around, new Tick(k, RATE));
            final Spot at = now.now().nought();
            if (Math.abs(at.along() - 500) < 80) {
                lowest = Math.min(lowest, at.up() - lies.tops(at));
            }
        }
        return new Gone(lowest, now);
    }

    private boolean stands(final Aloft now) {
        return ((Flier) now.flier()).hop().filter(one -> one.trip().leg() == Leg.STANDS).isPresent();
    }

    @Test
    void itGoesOverARidgeAndComesDownBesideTheTreesWhereItWasSent() {
        final Gone gone = gone(Set.of("P"), 200, Set.of(), this::stands);
        final Spot at = gone.flight().nought();
        assertTrue(gone.lowest() > 25, () -> "over the ridge by " + gone.lowest());
        assertEquals(Leg.STANDS, gone.trip().leg());
        assertEquals(0, at.up(), 0.6);
        assertTrue(at.along() > 850 && at.along() < 912 || at.along() > 1_068 && at.along() < 1_130, () -> "at " + at);
        assertTrue(Math.hypot(at.across() - gone.trip().to().across(), at.along() - gone.trip().to().along()) < 2,
                () -> "at " + at + ", and not " + gone.trip().to());
    }

    /** Heavy to stop, and pushed aside by nothing, it still comes to its spot. */
    @Test
    void anAirshipGoesThereToo() {
        final Gone gone = gone("airship", 300, Set.of("P"), 400, Set.of(), this::stands);
        assertTrue(gone.lowest() > 20, () -> "over the ridge by " + gone.lowest());
        assertEquals(Leg.STANDS, gone.trip().leg());
        final Spot off = gone.flight().nought().minus(gone.trip().to());
        assertTrue(Math.hypot(off.across(), off.along()) < 6, () -> "it is off by " + off);
    }

    @Test
    void anyKeyTakesItBack() {
        final Gone gone = gone(Set.of("P"), 12, Set.of("W"), now -> now.now().nought().up() > 5 && ((Flier) now
                .flier()).hop().isEmpty());
        assertTrue(((Flier) gone.last().flier()).hop().isEmpty());
        assertTrue(gone.flight().nought().up() > 20);
    }

    @Test
    void withNoEngineItGlidesDownAndStandsUpright() {
        final Gone gone = gone(Set.of("P"), 22, Set.of("ENGINE-OFF"), this::stands);
        assertEquals(Leg.STANDS, gone.trip().leg());
        assertEquals(1, gone.flight().over().up(), 0.01);
        assertTrue(gone.flight().supply().steady() <= 0);
    }

    @Test
    void withItsTailRotorGoneItShutsItsEnginesDownAndGlides() {
        final Gone gone = gone(Set.of("P"), 22, Set.of("TAIL-OFF"), this::stands);
        assertEquals(Leg.STANDS, gone.trip().leg());
        assertEquals(1, gone.flight().over().up(), 0.01);
        assertTrue(gone.flight().supply().steady() <= 0);
    }

    @Test
    void withItsTailRotorGoneAndItsEnginesOnItIsTurnedRound() {
        final Predicate<Aloft> later = now -> now.now().nought().up() > 14;
        final Set<String> up = Set.of("W");
        assertEquals(0, gone(up, 1, up, later).flight().moves().spins().length(), 0.05);
        assertTrue(Math.abs(gone(up, 1, Set.of("W", "TAIL-OFF"), later).flight().moves().spins().up()) > 1);
    }

    @Test
    void whatItCarriesItSetsDownWhereItWasSentAndLetsGo() {
        final Set<String> load = Set.of("SLING-2");
        final Gone gone = gone(Set.of("SLING-2", "P"), 0, load, now -> now.now().slung().filter(one -> !one.on())
                .isPresent());
        final Slung slung = gone.flight().slung().orElseThrow();
        final Spot at = slung.moves().at();
        assertFalse(slung.on());
        assertTrue(slung.high() < 0.1, () -> "it is up " + slung.high());
        assertTrue(at.along() > 850 && at.along() < 912 || at.along() > 1_068 && at.along() < 1_130, () -> "at " + at);
        assertTrue(gone.lowest() > 35, () -> "over the ridge by " + gone.lowest());
    }
}
