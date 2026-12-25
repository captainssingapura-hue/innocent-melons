package melons.innocent.grounds.winter;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.walk.WoodDrawn;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.DoubleStream;

/**
 * Trees that stand together, of which some are drawn one way ({@link Ring}): which of them those are is found again
 * only when it may have changed, and handed on to whoever keeps them on the card.
 */
final class Chosen {

    /** How far the eye goes, of how far off the mass begins, before the trees about there are looked at again. */
    private static final double STEP = 0.02;
    /** The cosine of how far round them the eye goes before they are put in order again. */
    private static final double ROUND = Math.cos(Math.toRadians(12));
    /** How many bits a tree's number among them takes. */
    private static final int NUMBERED = 20;

    private final Vec3 middle;
    /** Where each tree is, three numbers to each; and where among the rest it changes. */
    private final double[] stands;
    private final double[] own;
    private final Ring.As as;
    private final boolean ordered;
    private final Consumer<int[]> put;
    private final double reaches;
    private Optional<Ring> ring = Optional.empty();
    private Optional<Ring.As> all = Optional.empty();
    private Vec3 from = new Vec3(0, 0, 0);

    /**
     * Those of {@code trees}, about {@code middle}, drawn {@code as}, handed to {@code put} by their numbers among
     * them: the furthest first, if they are to be {@code ordered}.
     */
    Chosen(final Vec3 middle, final List<WoodDrawn.Planted> trees, final Ring.As as, final boolean ordered, final
            Consumer<int[]> put) {
        this.middle = middle;
        this.as = as;
        this.ordered = ordered;
        this.put = put;
        final Ring any = new Ring(0, 0);
        this.reaches = trees.stream().mapToDouble(tree -> any.far(tree, middle)).max().orElse(0);
        this.own = trees.stream().mapToDouble(any::own).toArray();
        this.stands = trees.stream().map(any::stands).flatMapToDouble(at -> DoubleStream.of(at.x(), at.y(), at.z()))
                .toArray();
    }

    Vec3 middle() {
        return middle;
    }

    /** How far {@code eye} is from the nearest of them at the least. */
    double least(final Vec3 eye) {
        return Math.max(0, middle.minus(eye).length() - reaches);
    }

    private Optional<Ring.As> all(final Ring now, final Vec3 eye) {
        return now.all(least(eye), middle.minus(eye).length() + reaches);
    }

    /** Whether they have never been looked at. */
    boolean blank() {
        return ring.isEmpty();
    }

    /** Whether, seen from {@code eye}, which of them are drawn so may be others than were last found, or in order. */
    boolean stale(final Ring now, final Vec3 eye) {
        if (ring.isEmpty() || !ring.get().equals(now)) {
            return true;
        }
        final Optional<Ring.As> whole = all(now, eye);
        if (!whole.equals(all)) {
            return whole.isEmpty() || all.isEmpty() || whole.get() == as || all.get() == as;
        }
        if (whole.isPresent() && whole.get() != as) {
            return false;
        }
        return whole.isEmpty() && eye.minus(from).length() > STEP * now.cards()
                || ordered && eye.minus(middle).unit().dot(from.minus(middle).unit()) < ROUND;
    }

    /** They are found again, for {@code eye}, and handed on. */
    void found(final Ring now, final Vec3 eye) {
        ring = Optional.of(now);
        all = all(now, eye);
        from = eye;
        put.accept(all.isPresent() && all.get() != as ? new int[0] : found(now, eye, all.isPresent()));
    }

    private int[] found(final Ring now, final Vec3 eye, final boolean every) {
        final long[] keys = new long[own.length];
        int many = 0;
        for (int tree = 0; tree < own.length; tree++) {
            final double x = stands[3 * tree] - eye.x();
            final double y = stands[3 * tree + 1] - eye.y();
            final double z = stands[3 * tree + 2] - eye.z();
            final double far = Math.sqrt(x * x + y * y + z * z);
            if (every || now.as(far, own[tree]) == as) {
                // so sorted, the least of these is the furthest; a hundredth of a millimetre is near enough
                keys[many++] = (ordered ? Long.MAX_VALUE - (long) (far * 1_000) << NUMBERED : 0) | tree;
            }
        }
        if (ordered) {
            Arrays.sort(keys, 0, many);
        }
        final int[] found = new int[many];
        for (int one = 0; one < many; one++) {
            found[one] = (int) (keys[one] & (1L << NUMBERED) - 1);
        }
        return found;
    }
}
