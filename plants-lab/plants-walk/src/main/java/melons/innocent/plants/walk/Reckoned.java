package melons.innocent.plants.walk;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.space.Clip;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.tree.Bough;
import melons.innocent.plants.tree.Needled;
import melons.innocent.plants.tree.Screen;
import melons.innocent.plants.tree.Stage;
import melons.innocent.plants.tree.Wooded;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.IntStream;

/**
 * A square block of wood reckoned up from its trees, as far as one mesh of it needs: how much of a view its trees fill
 * for each like piece of the ground it stands on, from level up to straight above; how that is shared out by height;
 * how much wood stands over each spot of it; and what colour its bark comes to. All of it is worked out from each
 * grown tree's boughs ({@link Screen}) and from where and how big each tree stands, and none of it from a picture.
 */
final class Reckoned {

    /** From how many degrees over level it is reckoned: closer together low, where it changes the most. */
    static final double[] UP = {0, 10, 25, 45, 90};
    /** How many bands of height it is shared out by, and how high each of a tree's own is, in centimetres. */
    static final int BANDS = 10;
    private static final double FINELY = 50;
    private static final int MANY = 80;
    /** How far apart the spots are that how much wood stands over is told of, and the squares it is counted in. */
    static final double APART = 125;
    private static final double SQUARE = 25;
    private static final double STEP = 12.5;
    /** One grown tree's own figures. */
    private record Own(List<Bough> boughs, double[] from, double[] bands, double top, double wide, Vec3 hue) {
    }

    private final double half;
    private final double top;
    private final double[] from = new double[UP.length];
    private final double[] bands = new double[BANDS];
    private final int across;
    private final double[] over;
    private final Vec3 hue;

    /**
     * The block {@code across} centimetres each way that {@code planted} stand in, about its middle, of the boughs
     * {@code counted} says.
     */
    Reckoned(final List<WoodDrawn.Grown> grown, final List<WoodDrawn.Planted> planted, final double across,
             final Predicate<Bough> counted) {
        // each grown tree by itself, many at once; one that stands nowhere is passed over
        final List<Own> own = java.util.Arrays.asList(IntStream.range(0, grown.size()).parallel().mapToObj(one ->
                planted
                .stream().anyMatch(tree -> tree.grown() == one) ? own(grown.get(one), counted) :
                        null).toArray(Own[]::new));
        this.top = planted.stream().mapToDouble(tree -> own.get(tree.grown()).top() * tree.times()).max().orElseThrow();
        // past the feet of its outermost trees by as far as their wood is from them, on the mean
        this.half = across / 2 + planted.stream().mapToDouble(tree -> own.get(tree.grown()).wide() * tree
                .times()).average().orElseThrow();
        final double ground = across * across;
        Vec3 colour = new Vec3(0, 0, 0);
        double all = 0;
        for (final WoodDrawn.Planted tree : planted) {
            final Own of = own.get(tree.grown());
            final double times = tree.times() * tree.times() / ground;
            for (int up = 0; up < UP.length; up++) {
                from[up] += of.from()[up] * times;
            }
            for (int band = 0; band < MANY; band++) {
                shared((band + 0.5) * FINELY * tree.times(), of.bands()[band] * times);
            }
            colour = colour.plus(of.hue().times(of.from()[0] * times));
            all += of.from()[0] * times;
        }
        this.hue = colour.times(1 / all);
        this.across = (int) Math.ceil(2 * half / APART);
        this.over = through(planted, own);
    }

    private Own own(final WoodDrawn.Grown grown, final Predicate<Bough> counted) {
        final List<Bough> boughs = grown.tree().reckoned().stream().filter(counted).toList();
        final Screen screen = new Screen(boughs);
        final double[] seen = new double[UP.length];
        for (int up = 0; up < UP.length; up++) {
            seen[up] = screen.from(UP[up]);
        }
        double aside = 0;
        double all = 0;
        for (final Bough bough : boughs) {
            final double wood = bough.length() * bough.thick().getFirst();
            aside += wood * Math.abs(bough.ends().x());
            all += wood;
        }
        final double wide = aside / all;
        return new Own(boughs, seen, screen.bands(MANY, FINELY), screen.top(), wide, hue(grown, boughs));
    }

    /** What colour a tree comes to: its bark's; or, its needles kept, theirs and its bark's by how much each shows. */
    private Vec3 hue(final WoodDrawn.Grown grown, final List<Bough> boughs) {
        final List<Bough> wood = boughs.stream().filter(bough -> bough.forks() != Needled.NEEDLE).toList();
        final Vec3 bark = new Afar(new Shades().of(new Barks().of(grown.kind()))).over(new Wooded(wood).formed());
        if (!grown.kind().evergreen()) {
            return bark;
        }
        final double all = new Screen(boughs).from(0);
        // what the needles hide of the wood is not seen: the wood is only what more is filled for it
        final double green = new Screen(boughs.stream().filter(bough -> bough.forks() == Needled.NEEDLE).toList())
                .from(0) / all;
        return new Afar(new Shades().of(new Materials.PineNeedles())).over(new Needled(grown.tree(),
                Stage.TWIGS_GONE).formed()).times(green).plus(bark.times(1 - green));
    }

    /** What stands at a height, put in its band: shared between the two whose middles it lies between. */
    private void shared(final double high, final double much) {
        final double at = Math.clamp(high / top * BANDS - 0.5, 0, BANDS - 1);
        final int band = Math.min((int) at, BANDS - 2);
        bands[band] += much * (1 - (at - band));
        bands[band + 1] += much * (at - band);
    }

    /**
     * How much of what lies under each spot is let by to straight above, on the mean of the ground about it: every
     * bough of every tree counted where it stands.
     */
    private double[] through(final List<WoodDrawn.Planted> planted, final List<Own> own) {
        final int fine = (int) Math.round(APART / SQUARE);
        final int side = across * fine;
        final float[] wood = new float[side * side];
        for (final WoodDrawn.Planted tree : planted) {
            for (final Bough bough : own.get(tree.grown()).boughs()) {
                Vec3 last = placed(tree.placed(), bough.points().getFirst());
                for (int point = 1; point < bough.points().size(); point++) {
                    final Vec3 next = placed(tree.placed(), bough.points().get(point));
                    laid(wood, side, last, next, (bough.thick().get(point - 1) + bough.thick().get(point)) * tree
                            .times());
                    last = next;
                }
            }
        }
        final double[] left = new double[across * across];
        for (int spot = 0; spot < left.length; spot++) {
            double through = 0;
            for (int row = 0; row < fine; row++) {
                for (int column = 0; column < fine; column++) {
                    through += Math.exp(-wood[(spot / across * fine + row) * side + spot % across * fine + column]);
                }
            }
            left[spot] = through / (fine * fine);
        }
        return left;
    }

    private void laid(final float[] wood, final int side, final Vec3 from, final Vec3 to, final double wide) {
        final double length = Math.hypot(to.x() - from.x(), to.z() - from.z());
        final int pieces = Math.max(1, (int) Math.ceil(length / STEP));
        for (int piece = 0; piece < pieces; piece++) {
            final double far = (piece + 0.5) / pieces;
            final int column = (int) Math.floor((from.x() + (to.x() - from.x()) * far + half) / SQUARE);
            final int row = (int) Math.floor((from.z() + (to.z() - from.z()) * far + half) / SQUARE);
            if (column >= 0 && row >= 0 && column < side && row < side) {
                wood[row * side + column] += (float) (length * wide / pieces / (SQUARE * SQUARE));
            }
        }
    }

    private Vec3 placed(final Mat4 by, final Vec3 point) {
        final Clip at = by.clip(point);
        return new Vec3(at.x(), at.y(), at.z());
    }

    /** How far it reaches from its middle, each way. */
    double half() {
        return half;
    }

    /** How high its highest tree is. */
    double top() {
        return top;
    }

    /** What its trees fill of a view from {@link #UP} so many degrees, of each like piece of ground: from each. */
    double[] from() {
        return from.clone();
    }

    /** What they fill of a level view in each band of height, of each like piece of ground. */
    double[] bands() {
        return bands.clone();
    }

    /** How many spots there are each way. */
    int across() {
        return across;
    }

    /** What of the light from straight above each spot is let by to it, row after row from the least along. */
    double[] over() {
        return over.clone();
    }

    /** What its bark comes to. */
    Vec3 hue() {
        return hue;
    }
}
