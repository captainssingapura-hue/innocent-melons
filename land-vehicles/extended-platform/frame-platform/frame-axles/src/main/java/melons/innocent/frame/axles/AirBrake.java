package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A truck's disc brake, worked by air: a thick vented disc on a deep hat; a caliper astride it behind the axle, its
 * inner side deep, for the levers in it; and on that a round chamber the air pushes in. In centimetres.
 *
 * @param round   how far round the disc is
 * @param thick   how thick it is
 * @param in      how far in the rings its pads grip reach
 * @param pad     how thick its pads are
 * @param inner   how deep its caliper is on the inner side
 * @param outer   how deep on the outer
 * @param bridge  how thick over the disc's edge
 * @param turn    where round the axle its middle is, in degrees: nought ahead, ninety over it
 * @param span    how far round it reaches each way of that
 * @param chamber how far round the chamber is
 * @param deep    how deep that is
 */
record AirBrake(double round, double thick, double in, double pad, double inner, double outer, double bridge,
                double turn, double span, double chamber, double deep) {

    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final int ROUND = 48;
    private static final int VANES = 40;
    private static final double RING = 1.5;
    private static final double GAP = 0.05;
    private static final double OVER = 0.3;
    /** How far its bridge stands out over its two sides. */
    private static final double PROUD = 0.2;
    /** How thick its chamber is. */
    private static final double SHEET = 0.35;
    /** How far round its axle its chamber's middle is out, as a share from the pads' inside to the disc's edge. */
    private static final double OUT = 0.6;

    /** How far its caliper reaches from its disc's middle, inboard. */
    double inboard() {
        return thick / 2 + GAP + pad + inner;
    }

    /** The disc about {@code at}, its hat out as far as {@code hub}, on which its flange lies: {@code seat} round. */
    Mesh disc(final Vec3 at, final double hub, final double seat) {
        final List<Mesh> made = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            made.add(new Sleeve(at.plus(ACROSS.times(side * (thick - RING) / 2)), ACROSS, RING, round, in, ROUND)
                    .mesh());
        }
        for (int k = 0; k < VANES; k++) {
            final double angle = 2 * Math.PI * k / VANES;
            final Vec3 out = new Vec3(0, Math.sin(angle), Math.cos(angle));
            made.add(new Shapes(6).drum(at.plus(out.times(in + 0.6)), at.plus(out.times(round - 0.6)),
                    thick / 2 - RING + GAP));
        }
        final double back = -thick / 2;
        final double wall = in - 1.2;
        made.add(new Turned(List.of(new Spot(back, wall), new Spot(hub - 1.2, wall), new Spot(hub - 1.2, seat),
                new Spot(hub, seat), new Spot(hub, in + GAP), new Spot(back, in + GAP)), at, ROUND).mesh());
        return new Shapes(ROUND).joined(made);
    }

    /** The caliper with its pads, astride a disc about {@code at}. */
    Mesh caliper(final Vec3 at, final Shapes shapes) {
        final double face = thick / 2 + GAP;
        final double left = -inboard();
        final double right = face + pad + outer;
        final double top = round + OVER + bridge;
        final List<Mesh> made = new ArrayList<>();
        made.add(shapes.band(at.plus(ACROSS.times((left / 2 + right) / 2)), round + OVER, bridge + PROUD,
                right - left / 2,
                turn - span * 0.8, turn + span * 0.8));
        made.add(sector(at.plus(ACROSS.times(left + inner / 2)), span, in + OVER, top, inner));
        made.add(sector(at.plus(ACROSS.times(right - outer / 2)), span * 0.9, in + OVER, top, outer));
        for (final int side : List.of(1, -1)) {
            made.add(sector(at.plus(ACROSS.times(side * (face + pad / 2))), span * 0.85, in + OVER, round - OVER,
                    pad));
        }
        return shapes.joined(made);
    }

    /** Where on the caliper's inner side the chamber is bolted. */
    Vec3 chamber(final Vec3 at) {
        final double out = in + (round - in) * OUT;
        final double angle = Math.toRadians(turn);
        return at.plus(new Vec3(-inboard(), out * Math.sin(angle), out * Math.cos(angle)));
    }

    /** The chamber, from there in: two dished halves and the ring that clamps them, and where the air comes in. */
    Mesh chambered(final Vec3 at, final Shapes shapes) {
        final double full = chamber - 0.6;
        final double half = -deep / 2;
        final double in = full - SHEET;
        return shapes.joined(List.of(new Turned(List.of(new Spot(-SHEET, 0), new Spot(0, 0), new Spot(0, full * 0.6),
                        new Spot(-1.6, full * 0.92), new Spot(half + 0.9, full), new Spot(half + 0.9, chamber),
                        new Spot(half - 0.9, chamber), new Spot(half - 0.9, full), new Spot(-deep + 1.6, full * 0.92),
                        new Spot(-deep, full * 0.6), new Spot(-deep, 0), new Spot(-deep + SHEET, 0),
                        new Spot(-deep + SHEET, in * 0.6), new Spot(-deep + 1.6 + SHEET, in * 0.92),
                        new Spot(half - 0.9, in), new Spot(half + 0.9, in), new Spot(-1.6 - SHEET, in * 0.92),
                        new Spot(-SHEET, in * 0.6)), at, ROUND).mesh(),
                shapes.drum(at.plus(new Vec3(-deep - 1.6, 0, 0)), at.plus(new Vec3(-deep + 0.3, 0, 0)), 1.1)));
    }

    /** Sheet {@code wide} thick, a stretch of a ring round the axle, {@code far} degrees each way of its middle. */
    private Mesh sector(final Vec3 at, final double far, final double inside, final double outside,
                        final double wide) {
        final List<Spot> outline = new ArrayList<>();
        final int steps = 12;
        for (int k = 0; k <= steps; k++) {
            outline.add(spot(turn - far + 2 * far * k / steps, outside));
        }
        for (int k = steps; k >= 0; k--) {
            outline.add(spot(turn - far + 2 * far * k / steps, inside));
        }
        return new Plate(outline, List.of(), at, new Vec3(0, 0, 1), new Vec3(0, 1, 0), wide).mesh();
    }

    private Spot spot(final double degrees, final double reach) {
        return new Spot(reach * Math.cos(Math.toRadians(degrees)), reach * Math.sin(Math.toRadians(degrees)));
    }
}
