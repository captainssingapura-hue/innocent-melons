package melons.innocent.plants.tree;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.function.ToIntFunction;

/**
 * The needles of an evergreen as one mesh at a stage, worked out from its tufts and never written beside them. As it
 * is grown each tuft is a brush of slender blades, each a few needles lying together and seen from both its sides; with
 * the twigs gone, the same brush of fewer and broader blades; and coarser, solid green pads, one to each side bough,
 * then one to each bough, and at the last the same as plainly as a pad can be. All of it is solid:
 * nothing is seen through and no point of it is thrown away.
 *
 * <p>A pad is an egg along the ways its tufts lie, as big as they fill and not as big as would hold the furthest of
 * them, with its edge drawn in and out so it is not smooth. Each point says of itself, for the needles' surface: how
 * far along its needle it is; a number of its tuft's own; and how deep in the crown it is, all in centimetres.
 */
public record Needled(List<Tuft> tufts, Stage stage) {

    /** How many blades a tuft has as grown and with the twigs gone; and how wide a blade is at its root, by half. */
    private static final int BLADES = 20;
    private static final int FEWER = 12;
    private static final double SLENDER = 1.6;
    private static final double BROAD = 2.7;
    /** How many a tuft is reckoned as, as much needle in them as in those. */
    private static final int RECKONED = 4;
    /** How far from the way a tuft points its blades stand, from the first to the last, in degrees. */
    private static final double LEAST = 14;
    private static final double MOST = 100;
    private static final double GOLDEN = 2.399963;
    /** How deep in the crown a blade's root is, more than its tip; and how much deeper a thing facing down is. */
    private static final double ROOTED = 20;
    private static final double UNDER = 16;
    /** How far a pad reaches beyond how its tufts are spread, of how far their needles reach. */
    private static final double BEYOND = 0.45;
    /** How deep a pad is taken as standing, on the whole, being a mass of tufts and the shade between them. */
    private static final double MASSED = 13;
    /** How many forks from the trunk a needle is said to be: further than any wood. */
    public static final int NEEDLE = 99;
    /** How far apart in the surface's second number two tufts are. */
    private static final double APART = 37;
    private static final int AGAIN = 97;

    public Needled {
        tufts = List.copyOf(tufts);
    }

    /**
     * How a stage's pads are made: {@code round} points round each of {@code rings} rings; reaching so many times as
     * far as its tufts are spread ({@code spread}); so many times as thick as that gives ({@code thick}); and its edge
     * drawn in and out by so much of its reach ({@code ragged}). Spread and thickness are set so that a stage hides as
     * much of the sky as the tufts it stands for.
     */
    private record Pad(int round, int rings, double spread, double thick, double ragged) {
    }

    /** The needles of {@code tree} at {@code stage}. */
    public Needled(final Tree tree, final Stage stage) {
        this(tree.tufts(), stage);
    }

    /** The mesh: of no triangles for a tree with no needles. */
    public Mesh formed() {
        return switch (stage) {
            case FINE -> brushed(BLADES, SLENDER);
            case TWIGS_GONE -> brushed(FEWER, BROAD);
            case BOUGHS -> padded(Tuft::side, new Pad(9, 2, 1.25, 1, 0.42));
            case LIMBS -> padded(Tuft::bough, new Pad(9, 2, 1.4, 1.1, 0.3));
            case WHOLE -> padded(Tuft::bough, new Pad(5, 1, 1.6, 1.6, 0.16));
        };
    }

    /** Every tuft as a brush of {@code blades}, each {@code wide} to either side at its root. */
    private Mesh brushed(final int blades, final double wide) {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        for (int tuft = 0; tuft < tufts.size(); tuft++) {
            final double own = tuft % AGAIN * APART;
            for (final Blade blade : blades(tuft, blades, wide)) {
                bladed(forming, tufts.get(tuft), blade, own);
            }
        }
        return forming.formed();
    }

    /**
     * The needles as if each blade of the brushes were a bough of its own, as thick as it is wide on the mean of its
     * length and of whichever way it is seen from: for a wood to be reckoned up from its trees' boughs, needles and
     * all, by one rule ({@link Screen}).
     */
    public List<Bough> reckoned() {
        final List<Bough> all = new ArrayList<>();
        for (int tuft = 0; tuft < tufts.size(); tuft++) {
            for (final Blade blade : blades(tuft, RECKONED, BROAD * FEWER / RECKONED)) {
                final double thick = blade.wide() / Math.PI;
                all.add(new Bough(List.of(blade.root(), blade.root().plus(blade.way().times(blade.reach()))),
                        List.of(thick, thick), NEEDLE, 0));
            }
        }
        return all;
    }

    /** The blades of one tuft, by its number: the same every time. */
    private List<Blade> blades(final int tuft, final int blades, final double wide) {
        final Tuft one = tufts.get(tuft);
        final Random chance = new Random(tuft);
        final Vec3 across = square(one.along());
        final Vec3 other = one.along().cross(across);
        final double turned = chance.nextDouble() * 2 * Math.PI;
        final List<Blade> all = new ArrayList<>();
        for (int blade = 0; blade < blades; blade++) {
            final double share = (blade + 0.5) / blades;
            final double off = Math.toRadians(LEAST + (MOST - LEAST) * Math.sqrt(share));
            final double round = turned + blade * GOLDEN;
            final Vec3 way = one.along().times(Math.cos(off)).plus(across.times(Math.sin(off) * Math.cos(round)))
                    .plus(other.times(Math.sin(off) * Math.sin(round))).unit();
            final Vec3 root = one.at().minus(one.along().times(one.reach() * 0.6 * share));
            final double reach = one.reach() * (1 - 0.3 * share) * (0.85 + 0.15 * chance.nextDouble());
            all.add(new Blade(root, way, reach, wide, chance.nextDouble() * Math.PI));
        }
        return all;
    }

    /**
     * A few needles lying together: where their root is, which way they go, how long and how wide by half, and how far
     * they are turned about themselves.
     */
    private record Blade(Vec3 root, Vec3 way, double reach, double wide, double round) {
    }

    /** One blade added: a slender triangle from its root to its tip, and its back. */
    private void bladed(final Forming forming, final Tuft tuft, final Blade blade, final double own) {
        final Vec3 square = square(blade.way());
        final Vec3 across = square.times(Math.cos(blade.round()))
                .plus(blade.way().cross(square).times(Math.sin(blade.round())));
        final Vec3 face = across.cross(blade.way());
        final double deep = tuft.deep() + UNDER * Math.max(0, -blade.way().y());
        final Vec3 tip = blade.root().plus(blade.way().times(blade.reach()));
        for (final int side : new int[] {1, -1}) {
            // facing out from the tuft more than from the blade, so a tuft is lit as one soft thing
            final Vec3 out = face.times(0.35 * side).plus(blade.way()).unit();
            final int end = forming.point(tip, out, new Vec3(blade.reach(), own, deep));
            final int left = forming.point(blade.root().minus(across.times(blade.wide() * side)), out,
                    new Vec3(0, own, deep + ROOTED));
            final int right = forming.point(blade.root().plus(across.times(blade.wide() * side)), out,
                    new Vec3(0, own, deep + ROOTED));
            forming.faced(end, left, right);
        }
    }

    /** The tufts of each side bough or each bough, as {@code by} says, as one pad. */
    private Mesh padded(final ToIntFunction<Tuft> by, final Pad pad) {
        final Map<Integer, List<Tuft>> gathered = new TreeMap<>();
        tufts.forEach(tuft -> gathered.computeIfAbsent(by.applyAsInt(tuft), key -> new ArrayList<>()).add(tuft));
        final List<Merged.Placed> pads = new ArrayList<>();
        gathered.forEach((number, these) -> pads.add(new Merged.Placed(pad(number, these, pad), new Mat4())));
        return new Merged(pads).mesh();
    }

    /** One pad, made as {@code made} says, its rings about the way it is least spread. */
    private Mesh pad(final int number, final List<Tuft> these, final Pad made) {
        final int round = made.round();
        final int rings = made.rings();
        final List<Vec3> points = these.stream().map(Tuft::at).toList();
        final Lying lying = new Lying(points);
        final Vec3 middle = lying.middle();
        // a mesh of its own, so that each of its faces is turned away from its own middle
        final Forming forming = new Forming(middle);
        final Vec3 least = lying.ways().get(2);
        final Vec3 top = least.y() < 0 ? least.times(-1) : least;
        final List<Vec3> ways = List.of(lying.ways().get(0), top.cross(lying.ways().get(0)), top);
        final double needle = these.stream().mapToDouble(Tuft::reach).average().orElse(0) * BEYOND;
        final double[] reach = new double[3];
        for (int way = 0; way < 3; way++) {
            double sum = 0;
            for (final Vec3 point : points) {
                sum += Math.pow(point.minus(middle).dot(ways.get(way)), 2);
            }
            reach[way] = (made.spread() * Math.sqrt(sum / points.size()) + needle) * (way == 2 ? made.thick() : 1);
        }
        final Random chance = new Random(number);
        final double own = number % AGAIN * APART;
        final int[][] at = new int[rings][round];
        for (int ring = 0; ring < rings; ring++) {
            final double polar = Math.PI * (ring + 1) / (rings + 1);
            for (int one = 0; one < round; one++) {
                final double turned = 2 * Math.PI * (one + 0.5 * ring) / round;
                final double ragged = 1 + made.ragged() * (one % 2 == 0 ? 1 : -1) * (0.4 + 0.6 * chance.nextDouble());
                at[ring][one] = padPoint(forming, middle, ways, new double[] {
                        reach[0] * Math.sin(polar) * Math.cos(turned) * ragged,
                        reach[1] * Math.sin(polar) * Math.sin(turned) * ragged, reach[2] * Math.cos(polar)}, reach,
                                own);
            }
        }
        final int high = padPoint(forming, middle, ways, new double[] {0, 0, reach[2]}, reach, own);
        final int low = padPoint(forming, middle, ways, new double[] {0, 0, -reach[2]}, reach, own);
        for (int one = 0; one < round; one++) {
            final int next = (one + 1) % round;
            forming.triangle(high, at[0][one], at[0][next]);
            forming.triangle(low, at[rings - 1][one], at[rings - 1][next]);
            for (int ring = 0; ring + 1 < rings; ring++) {
                forming.triangle(at[ring][one], at[ring + 1][one], at[ring][next]);
                forming.triangle(at[ring][next], at[ring + 1][one], at[ring + 1][next]);
            }
        }
        return forming.formed();
    }

    /** A point of a pad, {@code off} its middle along its three ways, facing out as an egg does. */
    private int padPoint(final Forming forming, final Vec3 middle, final List<Vec3> ways, final double[] off,
                         final double[] reach, final double own) {
        Vec3 where = middle;
        Vec3 facing = new Vec3(0, 0, 0);
        for (int way = 0; way < 3; way++) {
            where = where.plus(ways.get(way).times(off[way]));
            facing = facing.plus(ways.get(way).times(off[way] / (reach[way] * reach[way])));
        }
        final Vec3 out = facing.unit();
        return forming.point(where, out, new Vec3(8, own, MASSED + UNDER * Math.max(0, -out.y())));
    }

    /** A way square to {@code way}. */
    private Vec3 square(final Vec3 way) {
        final Vec3 was = Math.abs(way.y()) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0);
        return was.minus(way.times(was.dot(way))).unit();
    }
}
