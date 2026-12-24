package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Profiled;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A truck's air sprung axle's leaves, one over the other: the upper from the bolt it is hinged on ahead of the axle,
 * over that and down behind it to a flat end the air spring stands on; the lower under it from near the eye to just
 * behind the axle, to help it. In centimetres.
 *
 * @param wide  how wide they are
 * @param thick how thick each is
 * @param liner how thick what is between them is
 * @param eye   how far round its eye is, outside
 * @param bolt  how far round the bolt through that is
 * @param level how far each way of the axle they are clamped, and level
 * @param from  how far behind the axle the upper one begins to go down
 * @param to    how far behind it is down
 * @param end   how far behind it ends
 * @param drop  how much lower it is there than over the axle
 */
record TrailingLeaf(double wide, double thick, double liner, double eye, double bolt, double level, double from,
                    double to, double end, double drop) {

    /** How thick what they stand on over the axle's arm is, and the plate under the air spring. */
    static final double PAD = 1;
    static final double PLATE = 0.8;
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final int ROUND = 24;
    private static final int STEPS = 12;
    /** How far from the eye's middle the lower one begins; how far behind the axle it ends. */
    private static final double SHORT = 9;
    private static final double BEHIND = 13;
    /** How long the plate under the air spring is, and how wide; how far beyond the hanger's cheeks its bolt goes. */
    private static final double LONG = 15;
    private static final double BROAD = 13;
    private static final double PAST = 1.35;

    /** The long sleeper tractor's: 3 inches wide, as listed; the rest chosen. */
    TrailingLeaf() {
        this(7.62, 1.9, 0.2, 3.4, 1.3, 8, 13, 29, 46, 13.4);
    }

    /** How high the middle of the upper one is over what they stand on; and its top. */
    double deep() {
        return 1.5 * thick + liner;
    }

    double high() {
        return 2 * thick + liner;
    }

    /** How high the top of the plate at its end is, what they stand on being {@code seat} high. */
    double base(final double seat) {
        return seat + deep() - drop + thick / 2 + PLATE;
    }

    /** They, of an axle's {@code points}, standing. */
    Mesh mesh(final TandemPoints points) {
        final Vec3 eyed = points.eye();
        final double ahead = eyed.z() - points.at(0, 0, 0).z();
        final double cheeks = points.mounts().hanger().between() / 2
                + points.frame().thick().of(new FrameParts.SpringHanger());
        final Shapes shapes = new Shapes(ROUND);
        final Vec3 bolted = ACROSS.times(cheeks + 0.05);
        final Vec3 past = bolted.plus(ACROSS.times(PAST));
        final Vec3 base = points.base();
        return shapes.joined(List.of(leaf(points, ahead - eye + 0.3, -end, 0),
                leaf(points, ahead - SHORT, -BEHIND, thick + liner),
                shapes.box(points.seat().plus(new Vec3(0, thick + liner / 2, 0)), wide, liner + 0.1, 2 * level),
                new Sleeve(eyed, ACROSS, points.mounts().hanger().between() - 0.2, eye, bolt - 0.05, ROUND).mesh(),
                shapes.drum(eyed.minus(past), eyed.plus(past), bolt),
                new Shapes(6).drum(eyed.plus(bolted), eyed.plus(past), 1.8 * bolt),
                new Shapes(6).drum(eyed.minus(past), eyed.minus(bolted), 1.8 * bolt),
                shapes.box(base.minus(new Vec3(0, PLATE / 2 + 0.02, 0)), BROAD, PLATE, LONG)));
    }

    /** One, from {@code front} ahead of the axle to {@code back}, {@code under} the upper one's line. */
    private Mesh leaf(final TandemPoints points, final double front, final double back, final double under) {
        final List<Vec3> line = new ArrayList<>();
        final List<Double> places = new ArrayList<>(List.of(back));
        if (back < -to) {
            for (int k = 0; k <= STEPS; k++) {
                places.add(-to + (to - from) * k / STEPS);
            }
        }
        places.add(-level);
        for (int k = 0; k <= STEPS; k++) {
            places.add(level + (front - level) * k / STEPS);
        }
        places.forEach(along -> line.add(new Vec3(points.seat().x(), height(points, along) - under,
                points.seat().z() + along)));
        final List<Spot> section = List.of(new Spot(-wide / 2, -thick / 2), new Spot(wide / 2, -thick / 2),
                new Spot(wide / 2, thick / 2), new Spot(-wide / 2, thick / 2));
        return new Profiled(new Course(line, 1), line.stream().map(p -> section).toList(), ACROSS).mesh();
    }

    /** How high the upper one's middle line is {@code along} ahead of the axle. */
    private double height(final TandemPoints points, final double along) {
        final double over = points.seat().y() + deep();
        if (along >= 0) {
            final double ahead = points.eye().z() - points.seat().z();
            return over + (points.eye().y() - over) * eased((along - level) / (ahead - level));
        }
        return over - drop * eased((-along - from) / (to - from));
    }

    private double eased(final double share) {
        final double s = Math.clamp(share, 0, 1);
        return s * s * (3 - 2 * s);
    }
}
