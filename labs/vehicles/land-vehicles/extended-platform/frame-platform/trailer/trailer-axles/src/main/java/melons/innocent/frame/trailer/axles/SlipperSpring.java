package melons.innocent.frame.trailer.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.axles.Bent;
import melons.innocent.parts.forms.Course;
import melons.innocent.parts.forms.Profiled;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A trailer's leaf spring: no eye at either end, but plain ends that slide under round shoes as it gives. Its leaves
 * are each thickest where they are clamped and thinner toward their ends, held apart there by liners. In centimetres.
 *
 * @param wide    how wide its leaves are
 * @param thick   how thick each is where it is clamped
 * @param leaves  how many there are
 * @param liner   how thick what is between them is
 * @param clamped how far each way of its middle it is clamped flat
 * @param reach   how far along it its longest leaf's ends are from its middle
 * @param shorter how much shorter each way each next leaf is
 */
record SlipperSpring(double wide, double thick, int leaves, double liner, double clamped, double reach,
                     double shorter) {

    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final double LEAST = 0.55;
    private static final double STEP = 4;
    private static final int HALVINGS = 50;
    private static final double MOST_BENT = 0.02;
    /** How stiff steel is in stretching, in newtons to the square millimetre. */
    private static final double STEEL = 206_000;

    /** A trailer axle's: three leaves 3 inches wide, as listed; how thick they are chosen. */
    SlipperSpring() {
        this(7.62, 1.9, 3, 0.3, 8, 52, 5.5);
    }

    /** How high its top is over what it stands on, where it is clamped; and its longest leaf's middle line. */
    double high() {
        return leaves * thick + (leaves - 1) * liner;
    }

    double deep() {
        return high() - thick / 2;
    }

    /**
     * How stiff it is, in newtons to the millimetre, borne {@code far} each way of its middle: each end of each leaf
     * held at the clamp, and giving twice what it would if it were as thick all along.
     */
    double stiffness(final double far) {
        final double sheet = 10 * thick;
        final double free = 10 * (far - clamped);
        return 2 * leaves * 3 * STEEL * 10 * wide * sheet * sheet * sheet / 12 / (2 * free * free * free);
    }

    /**
     * How it lies on {@code seat}, bent up so far that it just touches two shoes as high as each other, {@code away}
     * ahead of its middle and behind, their middles {@code up} over the seat, each {@code round}.
     */
    Bent under(final Vec3 seat, final double away, final double up, final double round) {
        final Vec3 shoe = seat.plus(new Vec3(0, up, away));
        double less = 0;
        double more = MOST_BENT;
        for (int k = 0; k < HALVINGS; k++) {
            final double curve = (less + more) / 2;
            if (off(lying(seat, curve), shoe) > round) {
                less = curve;
            } else {
                more = curve;
            }
        }
        return lying(seat, less);
    }

    /** How far its top is from {@code shoe} at the nearest. */
    double off(final Bent bent, final Vec3 shoe) {
        double least = Double.POSITIVE_INFINITY;
        for (double along = reach / 2; along <= reach; along += 0.05) {
            least = Math.min(least, bent.place(along, -thick(along) / 2).minus(shoe).length());
        }
        return least;
    }

    private Bent lying(final Vec3 seat, final double curve) {
        return new Bent(seat.plus(new Vec3(0, deep(), 0)), 0, curve, clamped);
    }

    /** It, lying as {@code bent} says. */
    Mesh mesh(final Bent bent) {
        final Shapes shapes = new Shapes(8);
        final List<Mesh> made = new ArrayList<>();
        for (int k = 0; k < leaves; k++) {
            final double under = k * (thick + liner);
            made.add(leaf(bent, k == 0 ? reach : reach - 6 - k * shorter, under));
            if (k > 0) {
                made.add(shapes.box(bent.place(0, under - (thick + liner) / 2), wide, liner, 2 * clamped));
            }
        }
        return shapes.joined(made);
    }

    /** One leaf, {@code far} each way, {@code under} the longest one's line. */
    private Mesh leaf(final Bent bent, final double far, final double under) {
        final int steps = (int) Math.ceil((far - clamped) / STEP);
        final List<Double> places = new ArrayList<>();
        for (int k = 0; k <= steps; k++) {
            places.add(-far + (far - clamped) * k / steps);
        }
        places.add(0.0);
        for (int k = 0; k <= steps; k++) {
            places.add(clamped + (far - clamped) * k / steps);
        }
        return new Profiled(new Course(places.stream().map(at -> bent.place(at, under)).toList(), 1),
                places.stream().map(at -> section(thick(at))).toList(), ACROSS).mesh();
    }

    /** How thick a leaf is {@code along} it from its middle. */
    private double thick(final double along) {
        final double left = (reach - Math.max(clamped, Math.abs(along))) / (reach - clamped);
        return thick * Math.max(LEAST, Math.sqrt(Math.max(0, left)));
    }

    private List<Spot> section(final double high) {
        return List.of(new Spot(-wide / 2, -high / 2), new Spot(wide / 2, -high / 2), new Spot(wide / 2, high / 2),
                new Spot(-wide / 2, high / 2));
    }
}
