package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Brake;
import melons.innocent.extended.corner.WheelEnd;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A pickup's brake: a vented disc, two rings with vanes between, on a hat; and a sliding caliper bent round the
 * disc's edge, a cheek and a pad each side of it and two pistons in the inner one.
 *
 * @param round  how far round the disc is
 * @param thick  how thick it is
 * @param piston how far across each piston is
 */
record VentedBrake(double round, double thick, double piston) implements Brake {

    private static final int ROUND = 24;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    /**
     * The disc: how thick each of its rings is, at most and of a thin one; how far in
     * they reach; its hat's reach, the hub's in it; its vanes.
     */
    private static final double RING = 1.15;
    private static final double THIN = 0.34;
    private static final double RING_IN = 10;
    private static final double HAT = 8.6;
    private static final double FLANGE = 7.9;
    private static final int VANES = 36;
    /** The caliper: how far round it reaches each way, its bridge, its pads, its cheeks. */
    private static final double SPAN = 30;
    private static final double GAP = 0.3;
    private static final double BRIDGE = 1.3;
    private static final double PAD = 1;
    private static final double OUTER = 1.5;
    private static final double INNER = 4;
    private static final double CHEEK_IN = 12.2;
    private static final double LUG = 1.7;
    private static final double SHIELD = 0.5;

    /** The light pickup's front one: 350 mm across and 34 mm thick, on pistons of 51 mm. */
    VentedBrake() {
        this(17.5, 3.4, 5.1);
    }

    /** How far in from the disc's middle the caliper's inner cheek ends. */
    double inner() {
        return thick / 2 + 0.05 + PAD + INNER;
    }

    /** Close behind the disc, clear of the links' outer ends. */
    @Override
    public double shielded() {
        return thick / 2 + SHIELD;
    }

    /** The disc is the size it is; refused in a wheel its caliper does not go in. */
    @Override
    public double round(final double inside) {
        if (round + GAP + BRIDGE >= inside) {
            throw new IllegalArgumentException("no room in a wheel " + inside + " round inside for a brake of " + round);
        }
        return round;
    }

    @Override
    public Mesh disc(final Vec3 at, final double reach, final Shapes shapes) {
        final List<Mesh> made = new ArrayList<>();
        final double ring = Math.min(RING, thick * THIN);
        final double off = (thick - ring) / 2;
        for (final int side : List.of(1, -1)) {
            made.add(new Sleeve(at.plus(ACROSS.times(side * off)), ACROSS, ring, reach, RING_IN, 2 * ROUND).mesh());
        }
        for (int k = 0; k < VANES; k++) {
            final double turn = 2 * Math.PI * k / VANES;
            final Vec3 out = new Vec3(0, Math.sin(turn), Math.cos(turn));
            made.add(new Shapes(6).drum(at.plus(out.times(RING_IN + 0.4)), at.plus(out.times(reach - 0.4)),
                    thick / 2 - ring + 0.05));
        }
        made.add(new Sleeve(at.plus(ACROSS.times(off / 2)), ACROSS, thick, RING_IN + 0.3, HAT, 2 * ROUND).mesh());
        made.add(new Sleeve(at.plus(ACROSS.times(thick / 2 + 0.2)), ACROSS, 0.8, HAT + 0.4, FLANGE, 2 * ROUND).mesh());
        return shapes.joined(made);
    }

    @Override
    public Mesh caliper(final WheelEnd points, final double reach, final Shapes shapes) {
        final Vec3 disc = points.disc();
        final Vec3 off = points.caliper().minus(points.wheel());
        final double middle = Math.toDegrees(Math.atan2(off.y(), off.z()));
        final double face = thick / 2 + 0.05;
        final double left = -(face + PAD + INNER);
        final double right = face + PAD + OUTER;
        final double top = reach + GAP + BRIDGE;
        final List<Mesh> made = new ArrayList<>();
        made.add(shapes.band(disc.plus(ACROSS.times((left + right) / 2)), reach + GAP, BRIDGE, right - left,
                middle - SPAN * 0.7, middle + SPAN * 0.7));
        made.add(sector(disc.plus(ACROSS.times(left + INNER / 2)), middle, SPAN, CHEEK_IN, top, INNER));
        made.add(sector(disc.plus(ACROSS.times(right - OUTER / 2)), middle, SPAN * 0.8, CHEEK_IN, top, OUTER));
        for (final int side : List.of(1, -1)) {
            made.add(sector(disc.plus(ACROSS.times(side * (face + PAD / 2))), middle, SPAN * 0.9, CHEEK_IN - 0.6,
                    reach - 0.3, PAD));
            final double turn = Math.toRadians(middle + side * SPAN * 0.45);
            final Vec3 at = disc.plus(new Vec3(left, Math.sin(turn) * (CHEEK_IN + reach) / 2,
                    Math.cos(turn) * (CHEEK_IN + reach) / 2));
            made.add(shapes.drum(at.minus(ACROSS.times(1)), at.plus(ACROSS), piston / 2 + 0.3));
            final Vec3 lug = points.caliper().plus(new Vec3(0, side * 4.5, 0));
            made.add(shapes.drum(new Vec3(disc.x() + left + 0.5, lug.y(), lug.z()), lug.plus(ACROSS.times(1.55)), LUG));
        }
        return shapes.joined(made);
    }

    /** Sheet {@code wide} thick, a stretch of a ring round the axle, {@code span} degrees each way of {@code middle}. */
    private Mesh sector(final Vec3 at, final double middle, final double span, final double in, final double out,
                        final double wide) {
        final List<Spot> outline = new ArrayList<>();
        final int steps = 12;
        for (int k = 0; k <= steps; k++) {
            outline.add(spot(middle - span + 2 * span * k / steps, out));
        }
        for (int k = steps; k >= 0; k--) {
            outline.add(spot(middle - span + 2 * span * k / steps, in));
        }
        return new Plate(outline, List.of(), at, new Vec3(0, 0, 1), new Vec3(0, 1, 0), wide).mesh();
    }

    private Spot spot(final double degrees, final double reach) {
        return new Spot(reach * Math.cos(Math.toRadians(degrees)), reach * Math.sin(Math.toRadians(degrees)));
    }
}
