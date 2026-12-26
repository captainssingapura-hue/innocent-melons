package melons.innocent.plants.walk;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Real;
import melons.innocent.plants.tree.Stage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * What a wood of certain grown trees, mixed in certain shares, is on the whole, reckoned from a sample of it
 * ({@link Reckoned}): how its wood is shared out by height, how much more or less of a view it fills from one way than
 * from straight above, how high it is and what colour. How much of it stands at a spot is not its to say.
 */
final class Grove {

    /** How many trees the sample has each way, how far apart, and how much smaller or bigger they are. */
    private static final int MANY = 24;
    private static final double APART = 1_000;
    private static final double SMALLEST = 0.75;
    private static final double BIGGEST = 1.3;
    private static final long CHANCE = 20261224L;

    private final Reckoned wood;
    /** How much wood is at each of so many heights evenly up it, from the ground to its top: all of it, one. */
    private final double[] heights;
    private final double amount;

    /** Of {@code grown}, as many of each as {@code shares} says. */
    Grove(final List<WoodDrawn.Grown> grown, final List<Double> shares) {
        this(new Reckoned(grown, new Sampled(shares).planted(), MANY * APART, bough -> true), Optional.empty());
    }

    /** The same without what the coarsest stage of a tree keeps, of {@code whole}, which has all of it. */
    Grove(final List<WoodDrawn.Grown> grown, final List<Double> shares, final Grove whole) {
        this(new Reckoned(grown, new Sampled(shares).planted(), MANY * APART, bough -> !Stage.WHOLE.keeps(bough)),
                Optional
                .of(whole));
    }

    private Grove(final Reckoned wood, final Optional<Grove> whole) {
        this.wood = wood;
        final int above = new Steeps().count() - 1;
        this.amount = whole.map(all -> wood.from()[above] / all.wood.from()[above]).orElse(1.0);
        final double[] bands = wood.bands();
        this.heights = new double[bands.length + 1];
        for (int height = 0; height < bands.length; height++) {
            heights[height] = (bands[Math.max(0, height - 1)] + bands[height]) / 2;
        }
        // none at its top; and shared out so that all of it, from the ground up, is one
        final double each = wood.top() / bands.length;
        final double sum = each * (Arrays.stream(heights).sum() - heights[0] / 2);
        for (int height = 0; height < heights.length; height++) {
            heights[height] /= sum;
        }
    }

    /** A square of the wood, its trees chosen, turned and sized by chance, the same every time. */
    private record Sampled(List<Double> shares) {

        private List<WoodDrawn.Planted> planted() {
            final Random chance = new Random(CHANCE);
            final List<WoodDrawn.Planted> planted = new ArrayList<>();
            for (int tree = 0; tree < MANY * MANY; tree++) {
                double share = chance.nextDouble();
                int which = 0;
                while (which < shares.size() - 1 && share >= shares.get(which)) {
                    share -= shares.get(which++);
                }
                final double times = SMALLEST + chance.nextDouble() * (BIGGEST - SMALLEST);
                final Vec3 at = new Vec3((tree % MANY + 0.5 - MANY / 2.0) * APART, 0, (tree / MANY + 0.5 - MANY / 2.0)
                        * APART);
                planted.add(new WoodDrawn.Planted(which, new Mat4(at).times(new Turned(new Vec3(0, 1, 0), chance
                        .nextDouble() * 360).matrix()).times(new Sized(times).matrix()), times));
            }
            return planted;
        }
    }

    /** How high its highest tree is. */
    double top() {
        return wood.top();
    }

    /** What its bark comes to. */
    Vec3 hue() {
        return wood.hue();
    }

    /** How much of all its wood this is, seen from straight above. */
    double amount() {
        return amount;
    }

    /** How much of its wood is in each centimetre at {@code height}, of one. */
    Real at(final Real height) {
        Real sum = new Real(heights[0]);
        double was = 0;
        for (int step = 0; step < heights.length - 1; step++) {
            final double now = (heights[step + 1] - heights[step]) / each();
            sum = sum.plus(height.less(new Real(step * each())).most(new Real(0)).times(now - was));
            was = now;
        }
        return sum.most(new Real(0));
    }

    /** How much of its wood is under {@code height}, of one. */
    Real under(final Real height) {
        final Real held = height.held(0, top());
        Real sum = held.times(heights[0]);
        double was = 0;
        for (int step = 0; step < heights.length - 1; step++) {
            final double now = (heights[step + 1] - heights[step]) / each();
            final Real over = held.less(new Real(step * each())).most(new Real(0));
            sum = sum.plus(over.times(over).times((now - was) / 2));
            was = now;
        }
        return sum.held(0, 1);
    }

    /** How much of its wood is between two heights, each a share of its own, of one. */
    double share(final double low, final double high) {
        final int fine = 200;
        double sum = 0;
        for (int step = 0; step < fine; step++) {
            final double at = (low + (high - low) * (step + 0.5) / fine) * (heights.length - 1);
            final int under = Math.min((int) at, heights.length - 2);
            sum += heights[under] + (heights[under + 1] - heights[under]) * (at - under);
        }
        return sum / fine * (high - low) * wood.top();
    }

    private double each() {
        return wood.top() / (heights.length - 1);
    }

    /** What it fills of a view from {@code up}, the sine of how steep, of what it does from straight above. */
    Real fills(final Real up) {
        final Steeps steeps = new Steeps();
        final double[] from = wood.from();
        final double above = from[from.length - 1];
        Real sum = new Real(from[0] / above);
        double was = 0;
        for (int one = 1; one < from.length; one++) {
            final double low = Math.sin(Math.toRadians(steeps.degrees(one - 1)));
            final double now = (from[one] - from[one - 1]) / above / (Math.sin(Math.toRadians(steeps.degrees(one)))
                    - low);
            sum = sum.plus(up.less(new Real(low)).most(new Real(0)).times(now - was));
            was = now;
        }
        return sum;
    }
}
