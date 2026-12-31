package melons.innocent.core.flying;

import java.util.List;
import java.util.Optional;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Solids;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.step.Event;
import melons.innocent.core.tick.Tick;
import melons.innocent.core.touch.Hold;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A load on a helicopter's hook: picked up, carried, set down and let go. */
class SlungTest {

    private static final int RATE = 120;
    private static final double G = 9.81;
    private static final double ROPE = 14;
    private static final Asked UP = new Asked(0, 0, 0.6, 0);
    private static final Asked DOWN = new Asked(0, 0, -0.6, 0);
    private static final Asked NOTHING = new Asked();
    private static final Asked AHEAD = new Asked(0.4, 0, 0, 0);

    private final Flying engine = new Flying();
    private final Scene scene = new Scene().changes().rooted("land", new Plain(new Bounds(new Spot(-1e6, -2_000, -1e6),
            new Spot(1e6, 0, 1e6))), new Frame()).scene();
    private long ticks;

    private Solids round(final Spot at, final double far) {
        return new Solids(scene, at, far, "land"::equals, of -> new Hold(1, 0.1, 0.72, 0.1, 0.015, 0));
    }

    private Flight told(final Flight from, final Event<Machine> asked, final double seconds) {
        Flight now = from;
        for (int k = 0; k < Math.round(seconds * RATE); k++) {
            now = engine.simulated(now.in(round(now.moves().at(), 14)).carrying(now.slung().map(one -> one.in(round(
                    one.moves().at(), one.asks())))), new Tick(ticks++, RATE), List.of(asked)).state();
        }
        return now;
    }

    /** A helicopter standing, a load so heavy on its hook standing beside it. */
    private Flight beside(final double mass) {
        final Load load = new Boxed(mass, new Spot(1.6, 1.2, 2)).load();
        final Flight set = new MainAndTailTest().set();
        return set.carrying(Optional.of(new Slung(load, new Spot(0, -1.4, 0), ROPE, new Moves(new Spot(10, load.foot(),
                0), new Turn()), true, round(new Spot(0, 0, 0), 14))));
    }

    /** How far from straight under the hook it hangs, in degrees. */
    private double swings(final Flight now) {
        final Slung slung = now.slung().orElseThrow();
        final Spot off = slung.ring().minus(slung.from(now.moves()));
        return Math.toDegrees(Math.atan2(Math.hypot(off.across(), off.along()), -off.up()));
    }

    private Slung hung(final Flight now) {
        return now.slung().orElseThrow();
    }

    @Test
    void whatItsRopeReachesIsLiftedAndHangsStraightDown() {
        final Flight up = told(told(beside(1_500), UP, 12), NOTHING, 45);
        assertTrue(hung(up).hangs(G));
        assertEquals(1_500 * G, hung(up).pulls().length(), 0.03 * 1_500 * G);
        assertEquals(0, swings(up), 2);
        assertEquals(ROPE, hung(up).ring().minus(hung(up).from(up.moves())).length(), 0.1);
        assertTrue(hung(up).high() > 5, "it is off the ground");
        assertEquals((7_300 + 1_500) * G, up.spins().getFirst().lifts(), 0.06 * 8_800 * G);
        assertEquals(up.nought().up(), told(up, NOTHING, 5).nought().up(), 0.3);
    }

    /** It trails behind for what the air does to it, and stopped, it swings no longer than a while. */
    @Test
    void itTrailsBehindAndSoonSwingsNoMore() {
        final Flight along = told(told(told(beside(1_500), UP, 14), NOTHING, 8), AHEAD, 25);
        final Spot off = hung(along).moves().at().minus(along.moves().at());
        assertTrue(along.moves().goes().along() > 25, () -> "it goes " + along.moves().goes());
        assertTrue(off.along() < -0.5, () -> "it hangs at " + off);
        assertEquals(0, swings(told(along, NOTHING, 30)), 3);
    }

    @Test
    void setDownAndLetGoItStandsThereAndTheHelicopterFliesOn() {
        Flight now = told(told(beside(1_500), UP, 12), NOTHING, 8);
        for (int k = 0; k < 60 && hung(now).hangs(G); k++) {
            now = told(now, DOWN, 0.5);
        }
        assertFalse(now.stands());
        final Flight let = told(now, new Hooked(false), 1);
        assertFalse(hung(let).on());
        final Flight away = told(let, UP, 6);
        assertEquals(0, hung(away).high(), 0.02);
        assertEquals(0, hung(away).moves().goes().length(), 0.02);
        assertTrue(away.nought().up() > let.nought().up() + 10);
        assertFalse(hung(told(away, new Hooked(true), 0.1)).on(), "it is out of the rope's reach");
    }

    @Test
    void whatIsTooHeavyIsNotLifted() {
        final Flight now = told(beside(9_000), UP, 20);
        // tugged at, it may hop, and no more
        assertTrue(hung(now).high() < 0.3, () -> "it is up " + hung(now).high());
        assertEquals(0, hung(told(now, NOTHING, 5)).high(), 0.02);
        assertTrue(now.over().up() > 0.9, "the helicopter stays upright");
    }
}
