package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Dampers;
import melons.innocent.core.vehicles.Handling;
import melons.innocent.core.vehicles.Lump;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Springs;
import melons.innocent.core.vehicles.Tyre;
import melons.innocent.core.vehicles.Weight;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** How a vehicle's wheels are held to it, and where in it its weight is. */
class HungTest {

    private static final double BUMP = 0.08;

    private Sheet hung(final Springs back, final List<Lump> lumps) {
        final Tyre tyre = new Tyre(0.3, 0.2);
        return new Sheet(new Weight(1_400, 0.6, 2_000, 0.7).with(lumps), new Carried.OnWheels(List.of(
                new Axle(0, 1.4, tyre, new Springs(Springs.Hung.APART, 25_000, 0, 0.12, 0.12)),
                new Axle(2.5, 1.4, tyre, back).driven(false)), 0.5, new Handling(0.9, 9), false),
                Optional.of(new Power(50_000, 4, 0.8, 0.012)), List.of(new Block(Block.Sort.BODY, "body", 1.5, 0.3, 1.8,
                        -3, 0.7)));
    }

    private Springs springs(final Springs.Hung hung) {
        return new Springs(hung, 25_000, 0, 0.12, 0.12);
    }

    /** One standing with only its back wheel on the right on a block. */
    private Rough raised(final Springs.Hung hung) {
        final Scene scene = Driven.box(Driven.level(), "block", new Spot(0.25, BUMP / 2, 0.3), new Spot(0.7, BUMP / 2,
                -2.5), new Turn(), false);
        return new Driven(scene, hung(springs(hung), List.of()), new Spot(0, 0.05, 0)).told(new Asked(), 3).now();
    }

    @Test
    void aStiffAxleTiltsWithTheWheelThatIsRaised() {
        final List<Wheel> beam = raised(Springs.Hung.TOGETHER).wheels();
        assertTrue(beam.get(3).up() - beam.get(2).up() > BUMP / 2, "the one goes up beside the other: " + beam);
    }

    /** Held apart, the one opposite is only let down as the vehicle is lifted; on a beam it is thrown down besides. */
    @Test
    void whatThrowsOneWheelUpThrowsTheOtherDownOnABeam() {
        final double beam = thrown(Springs.Hung.TOGETHER);
        final double apart = thrown(Springs.Hung.APART);
        assertTrue(beam < 2 * apart && apart < 0, beam + " and " + apart);
    }

    /** How fast the back wheel on the left goes up just after the one on the right has hit a step, beside before. */
    private double thrown(final Springs.Hung hung) {
        final Driven driven = new Driven(Driven.level(), hung(springs(hung), List.of()), new Spot(0, 0.02, 0)).told(
                new Asked(), 3);
        final double before = driven.now().wheels().get(2).rising();
        driven.on(Driven.box(Driven.level(), "step", new Spot(0.25, 0.02, 0.3), new Spot(0.7, 0.02, -2.5), new Turn(),
                false)).told(new Asked(0, 0, 0.001, 0), 2.0 / Driven.RATE);
        return driven.now().wheels().get(2).rising() - before;
    }

    @Test
    void aHeavyEngineOverAnEndMakesItHarderToTurnAndMovesItsMiddleNowhere() {
        final Build plain = new FromSheet(hung(springs(Springs.Hung.APART), List.of())).build();
        final Build ahead = new FromSheet(hung(springs(Springs.Hung.APART), List.of(new Lump("engine", 200, new Spot(0,
                0.6, 0.3))))).build();
        final Build amid = new FromSheet(hung(springs(Springs.Hung.APART), List.of(new Lump("engine", 200, new Spot(0,
                0.6, -1.25))))).build();
        assertEquals(plain.middle(), ahead.middle());
        assertTrue(ahead.turning().up() > 1.1 * plain.turning().up(), "over its front axle");
        assertTrue(amid.turning().up() < plain.turning().up(), "in its middle");
    }

    /** Dropped, it comes up again less with dampers that hold its wheels as they fall. */
    @Test
    void itBouncesLessWithItsDampersSetHard() {
        assertTrue(bounced(new Dampers(0.7, 0.9)) < 0.6 * bounced(new Dampers(0.1, 0.1)));
    }

    /** How high it comes up at the most after it has landed from a little way up. */
    private double bounced(final Dampers dampers) {
        final Sheet sheet = hung(springs(Springs.Hung.APART).on(dampers), List.of());
        final Driven driven = new Driven(Driven.level(), sheet, new Spot(0, 0.25, 0)).told(new Asked(), 0.45);
        double most = 0;
        for (int k = 0; k < 2 * Driven.RATE; k++) {
            driven.told(new Asked(), 1.0 / Driven.RATE);
            most = Math.max(most, driven.now().wheels().get(2).rising() < 0 ? -driven.now().wheels().get(2).up() : 0);
        }
        return most;
    }

    /** Pushed up a little, a spring of leaves that rubs stays nearer where it was. */
    @Test
    void leavesThatRubHoldALittlePush() {
        final Damper rubs = new Damper(0, 0, 300);
        assertEquals(300, rubs.held(0.2), 1e-9);
        assertEquals(-300, rubs.held(-0.2), 1e-9);
        assertEquals(0, rubs.held(0), 1e-9);
    }
}
