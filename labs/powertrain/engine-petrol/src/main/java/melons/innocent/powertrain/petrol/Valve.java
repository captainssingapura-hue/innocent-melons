package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.powertrain.parts.PoppetValve;
import melons.innocent.powertrain.parts.Squeezed;
import melons.innocent.powertrain.parts.ValveSpring;

import java.util.Optional;

/**
 * One of a cylinder's valves, laid out as {@link HeadFigures} says, and what works it: the valve, its head seated
 * flush in its chamber's roof, its stem up its guide to its tip, the spring's retainer held on it a little under the
 * tip, and the bucket over the tip that its cam presses on, all moving as one, in titanium as all that turns and runs
 * is designed in; and its spring, a coil of steel wire from its seat on the head up to the retainer, squeezed shorter
 * as the valve opens. Its points: the valve's seat, where it slides in its guide; the spring's seat on the head.
 *
 * @param figures the engine's figures
 * @param bank    its bank, from nought
 * @param k       its cylinder in its bank, from nought at the front
 * @param inlet   an inlet valve, or an exhaust
 * @param side    the front one of its pair (-1) or the rear (1)
 */
record Valve(EngineFigures figures, int bank, int k, boolean inlet, int side) {

    private static final int ROUND = 16;
    /** How thick a valve's head is, its stem, its retainer and its bucket; the spring's coil, wire and turns. */
    private static final double HEAD = 0.2;
    private static final double STEM = 0.3;
    private static final double RETAINER = 1.15;
    private static final double COIL = 1.05;
    private static final double WIRE = 0.16;
    private static final int TURNS = 6;
    /** How far under its tip its retainer is, and the spring's seat on the head. */
    private static final double HELD = 0.8;
    private static final double SEATED = 4.6;

    /** What it is called, after its cylinder and its place: inlet valve 1.2, front. */
    String called() {
        return (inlet ? "inlet" : "exhaust") + " valve " + (bank + 1) + "." + (k + 1) + (side < 0 ? ", front"
                : ", rear");
    }

    /** The valve, with its retainer and its bucket. */
    Part valve() {
        final HeadFigures head = new HeadFigures(figures);
        final double r = head.valve(inlet) / 2;
        final double stem = head.stem();
        final double cup = head.cam(inlet).minus(head.seat(inlet, 0)).length() - head.journal() * 1.1;
        return new PoppetValve(r, HEAD, new PoppetValve.Step(r * 0.55, 0.35), STEM, stem,
                new PoppetValve.Collar(stem - HELD - 0.25, stem - HELD, RETAINER),
                Optional.of(new PoppetValve.Collar(stem - 0.3, cup, bucket())), ROUND,
                new Made(Material.TITANIUM, true)).part(figures.name() + " " + called(), this::along);
    }

    /** Its spring, from its seat on the head up to the retainer, as fitted with the valve shut. */
    Part spring() {
        return new ValveSpring(COIL, WIRE, TURNS, fitted(), new Made(Material.STEEL, true))
                .part(figures.name() + " " + called().replace("valve", "valve spring"), this::along, springSeat(),
                        way());
    }

    /** How far round its bucket is. */
    double bucket() {
        return figures.bore() * 0.17;
    }

    /** Where its seat is, in the block's frame. */
    Vec3 seat() {
        return along(0);
    }

    /** Where its spring sits on the head, in the block's frame. */
    Vec3 springAt() {
        return along(springSeat());
    }

    /** The way up its stem, from its seat to its tip, in the block's frame. */
    Vec3 way() {
        return new HeadFigures(figures).way(bank, new HeadFigures(figures).axis(inlet)).unit();
    }

    /** How far its valve has moved, lifted {@code lift} off its seat. */
    Mat4 lifted(final double lift) {
        return new Mat4(way().times(-lift));
    }

    /** How far its spring has been squeezed, its valve lifted {@code lift}: shorter along its stem, from its seat. */
    Mat4 squeezed(final double lift) {
        return new Squeezed(springAt(), way(), fitted()).by(lift);
    }

    /** How long its spring is as fitted, the valve shut: from its seat to the retainer's underside. */
    double fitted() {
        return SEATED - HELD - 0.25;
    }

    private double springSeat() {
        return new HeadFigures(figures).stem() - SEATED;
    }

    /** The point {@code s} up its stem from its seat, in the block's frame. */
    private Vec3 along(final double s) {
        final HeadFigures head = new HeadFigures(figures);
        return head.at(bank, k, head.seat(inlet, side).plus(head.axis(inlet).times(s)));
    }
}
