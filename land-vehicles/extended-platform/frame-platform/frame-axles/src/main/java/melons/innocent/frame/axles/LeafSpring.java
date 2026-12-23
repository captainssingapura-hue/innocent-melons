package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Profiled;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A pack of leaf springs: the longest leaf rolled to an eye at each end, the others under it each shorter than the
 * last, and under them a thick flat one that only carries once the load is heavy; bolted through their middle, and
 * clipped together ahead and behind. The bushes in its eyes are drawn as one with them.
 *
 * @param wide    how wide its leaves are
 * @param thick   how thick each is
 * @param leaves  how many there are, without the flat one
 * @param flat    how thick that is
 * @param clamped how far from its middle it is clamped flat to the axle
 * @param eye     how far round its eyes are outside
 * @param hole    how far round the holes in them are, for the bolts
 * @param ahead   how far along its longest leaf it is from its middle to the middle of its front eye
 * @param behind  how far to the rear one's
 */
record LeafSpring(double wide, double thick, int leaves, double flat, double clamped, double eye, double hole,
                  double ahead, double behind) {

    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final int ROUND = 24;
    /** How far out toward the eyes each shorter leaf reaches, as a share of the way; and the flat one. */
    private static final double SHORTER = 0.92;
    private static final double SHORTER_STILL = 0.3;
    private static final double FLAT_REACH = 0.38;
    /** Its clips: how far out, how wide a strap, how thick. */
    private static final double CLIP = 0.45;
    private static final double CLIP_LONG = 2.5;
    private static final double CLIP_THICK = 0.4;
    private static final double GAP = 0.05;
    private static final double STEP = 4;
    /** How stiff steel is in stretching, in newtons to the square millimetre. */
    private static final double STEEL = 206_000;

    /** The light pickup's, before it is known how far ahead it reaches. */
    LeafSpring() {
        this(7.62, 0.95, 3, 2.2, 7, 2.6, 0.8, 0, 80.3);
    }

    /** The same, {@code far} from its middle to its front eye. */
    LeafSpring reaching(final double far) {
        return new LeafSpring(wide, thick, leaves, flat, clamped, eye, hole, far, behind);
    }

    /** How far the middle line of its longest leaf is over what it stands on. */
    double deep() {
        return thick * (leaves - 0.5) + flat;
    }

    /**
     * How stiff it is before the flat leaf carries, in newtons to the millimetre at the axle: as a pack of leaves
     * graded to bend evenly is, clamped in its middle.
     */
    double stiffness() {
        return stiffness(10 * (ahead + behind - 2 * clamped));
    }

    /** How stiff it is once its leaves lie on the flat one, so much the thicker that they give only beyond its ends. */
    double stiffnessFlat() {
        return stiffness(10 * (ahead + behind) * (1 - FLAT_REACH));
    }

    /** With so much of it free to bend, in millimetres. */
    private double stiffness(final double free) {
        final double sheet = 10 * thick;
        return 8 * STEEL * leaves * 10 * wide * sheet * sheet * sheet / (3 * free * free * free);
    }

    /** It, lying as {@code bent} says. */
    Mesh mesh(final Bent bent) {
        final List<Mesh> made = new ArrayList<>();
        made.add(leaf(bent, ahead - eye + 0.3, behind - eye + 0.3, 0, thick));
        for (int k = 1; k < leaves; k++) {
            final double reach = SHORTER - (k - 1) * SHORTER_STILL;
            made.add(leaf(bent, ahead * reach, behind * reach, k * thick, thick));
        }
        made.add(leaf(bent.curved(Math.min(0, bent.curve())), ahead * FLAT_REACH, behind * FLAT_REACH,
                deep() - flat / 2, flat));
        for (final double at : new double[] {ahead, -behind}) {
            made.add(new Sleeve(bent.place(at, 0), ACROSS, wide, eye, hole, ROUND).mesh());
        }
        made.add(clip(bent, ahead * CLIP));
        made.add(clip(bent, -behind * CLIP));
        made.add(new Shapes(6).drum(bent.place(0, -thick / 2), bent.place(0, -thick / 2 - 0.8), 1.2));
        return new Shapes(ROUND).joined(made);
    }

    /** One leaf, from {@code back} behind its middle to {@code front} ahead, {@code under} the longest one's line. */
    private Mesh leaf(final Bent bent, final double front, final double back, final double under, final double high) {
        final List<Vec3> line = new ArrayList<>();
        final int behind = (int) Math.ceil((back - clamped) / STEP);
        for (int k = 0; k <= behind; k++) {
            line.add(bent.place(-back + (back - clamped) * k / behind, under));
        }
        line.add(bent.place(0, under));
        final int before = (int) Math.ceil((front - clamped) / STEP);
        for (int k = 0; k <= before; k++) {
            line.add(bent.place(clamped + (front - clamped) * k / before, under));
        }
        final List<Spot> section = rounded(wide / 2, high / 2);
        return new Profiled(new Course(line, 1), line.stream().map(p -> section).toList(), ACROSS).mesh();
    }

    /** A strap round the leaves but the flat one, {@code along} the pack. */
    private Mesh clip(final Bent bent, final double along) {
        final double high = leaves * thick / 2 + GAP;
        final double out = wide / 2 + GAP;
        return new Plate(rounded(out + CLIP_THICK, high + CLIP_THICK), List.of(rounded(out, high)),
                bent.place(along, (leaves - 1) * thick / 2), ACROSS, bent.up(along), CLIP_LONG).mesh();
    }

    private List<Spot> rounded(final double out, final double high) {
        return List.of(new Spot(-out, -high), new Spot(out, -high), new Spot(out, high), new Spot(-out, high));
    }
}
