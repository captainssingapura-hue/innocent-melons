package melons.innocent.frame.truck.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.axles.Bent;
import melons.innocent.parts.forms.Course;
import melons.innocent.parts.forms.Profiled;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A truck's spring of two leaves, each thickest where it is clamped and thinner toward its ends, so that it gives alike
 * all along; the upper one rolled to an eye at each end, the lower held off it by a liner in the middle and a pad near
 * each end. In centimetres.
 *
 * @param wide    how wide its leaves are
 * @param thick   how thick each is where it is clamped
 * @param liner   how thick what is between them is
 * @param clamped how far from its middle it is clamped flat to the axle
 * @param eye     how far round its eyes are outside
 * @param hole    how far round the holes in them are
 * @param ahead   how far along it it is from its middle to the middle of its front eye
 * @param behind  how far to the rear one's
 */
record TaperLeaf(double wide, double thick, double liner, double clamped, double eye, double hole, double ahead,
                 double behind) {

    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final int ROUND = 24;
    /** How thick a leaf's ends are left, as a share of its middle; how far short of the eyes the lower one ends. */
    private static final double LEAST = 0.55;
    private static final double SHORT = 5;
    private static final double PAD = 6;
    private static final double STEP = 4;
    /** How stiff steel is in stretching, in newtons to the square millimetre. */
    private static final double STEEL = 206_000;

    /** The same, {@code far} from its middle to its front eye. */
    TaperLeaf reaching(final double far) {
        return new TaperLeaf(wide, thick, liner, clamped, eye, hole, far, behind);
    }

    /** How far the middle line of its upper leaf is over what it stands on. */
    double deep() {
        return 1.5 * thick + liner;
    }

    /** How high its top is over that, where it is clamped. */
    double high() {
        return 2 * thick + liner;
    }

    /**
     * How stiff it is at the axle, in newtons to the millimetre: each end of each leaf held at the clamp, and giving
     * twice what it would if it were as thick all along.
     */
    double stiffness() {
        final double sheet = 10 * thick;
        final double bends = STEEL * 10 * wide * sheet * sheet * sheet / 12;
        final double front = 10 * (ahead - clamped);
        final double back = 10 * (behind - clamped);
        final double along = (front + back) / 2;
        return 2 * 2 * 3 * bends / (2 * along * along * along);
    }

    /** It, lying as {@code bent} says. */
    Mesh mesh(final Bent bent) {
        final double under = thick + liner;
        final List<Mesh> made = new ArrayList<>();
        made.add(leaf(bent, ahead - eye + 0.3, behind - eye + 0.3, 0));
        made.add(leaf(bent, ahead - SHORT, behind - SHORT, under));
        made.add(between(bent, -clamped, clamped));
        made.add(between(bent, ahead - SHORT - PAD - 1, ahead - SHORT - 1));
        made.add(between(bent, -behind + SHORT + 1, -behind + SHORT + PAD + 1));
        for (final double at : new double[] {ahead, -behind}) {
            made.add(new Sleeve(bent.place(at, 0), ACROSS, wide, eye, hole, ROUND).mesh());
        }
        return new Shapes(ROUND).joined(made);
    }

    /** One leaf, from {@code back} behind its middle to {@code front} ahead, {@code under} the upper one's line. */
    private Mesh leaf(final Bent bent, final double front, final double back, final double under) {
        final List<Double> places = new ArrayList<>();
        final int behindSteps = (int) Math.ceil((back - clamped) / STEP);
        for (int k = 0; k <= behindSteps; k++) {
            places.add(-back + (back - clamped) * k / behindSteps);
        }
        places.add(0.0);
        final int aheadSteps = (int) Math.ceil((front - clamped) / STEP);
        for (int k = 0; k <= aheadSteps; k++) {
            places.add(clamped + (front - clamped) * k / aheadSteps);
        }
        return new Profiled(new Course(places.stream().map(at -> bent.place(at, under)).toList(), 1),
                places.stream().map(at -> section(thick(at))).toList(), ACROSS).mesh();
    }

    /** What fills the room between the two, from {@code from} to {@code to}, at either end of it thinner leaves. */
    private Mesh between(final Bent bent, final double from, final double to) {
        final double middle = (thick + liner) / 2;
        final double high = thick + liner - thick((from + to) / 2) + 0.1;
        return new Profiled(new Course(List.of(bent.place(from, middle), bent.place((from + to) / 2, middle),
                bent.place(to, middle)), 1), List.of(section(high), section(high), section(high)), ACROSS).mesh();
    }

    /** How thick a leaf is {@code along} it from its middle. */
    private double thick(final double along) {
        final double far = along > 0 ? ahead : behind;
        final double left = (far - Math.max(clamped, Math.abs(along))) / (far - clamped);
        return thick * Math.max(LEAST, Math.sqrt(Math.max(0, left)));
    }

    private List<Spot> section(final double high) {
        return List.of(new Spot(-wide / 2, -high / 2), new Spot(wide / 2, -high / 2), new Spot(wide / 2, high / 2),
                new Spot(-wide / 2, high / 2));
    }
}
