package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.plants.mocks.Guise;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Woods;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * What a wood is coloured from so far off that its trees are not told apart: the crowns of the very sorts of trees that
 * stand there, as many of each as there are, and between them the wood's floor. So a wood far off is of the colours it
 * has near by, whatever trees grow in it. The trees are asked about here and there, a few at a time, and not one by
 * one: a land may have millions.
 */
final class WoodShades {

    /** How far apart the woods are asked what trees they have, and how far about each such spot, in centimetres. */
    private static final double APART = 50_000;
    private static final double ABOUT = 6_000;
    /**
     * How much of what is seen of a wood is crowns, the rest being the floor between them: about what crowns of eight
     * metres, one to each ten metres each way, cover of the ground; and by it a hillside is as green drawn far off as
     * drawn tree by tree.
     */
    private static final double CROWNS = 0.5;
    /**
     * The same where snow lies on the floor. A floor of needles is nearly as dark as the crowns, so that how much of it
     * is seen hardly matters; snow is not, and a hillside is looked at aslant, from where crowns hide most of it. So a
     * snowed wood is as light drawn far off as drawn tree by tree.
     */
    private static final double SNOWED = 0.8;
    /**
     * How light a wood is, of the colours in it, for the shade its crowns give each other and the floor. It is so under
     * a high sun; under a low one, which lights the crowns' sides, a wood is lighter by about a tenth.
     */
    private static final double SHADED = 0.88;
    /** How much lighter or darker than its colour a crown is at the most, or the floor, for the light it has. */
    private static final double UNEVEN = 0.25;
    /** How wide a point of a picture may be and have one crown in it or none, in centimetres; a wider one evens out. */
    private static final double ALONE = 500;

    /** What share of the trees about a spot each sort in each look is, and the colour of them all and the floor. */
    private record Mix(Map<Guise, Double> shares, Vec3 mean) {
    }

    private final Relief land;
    private final Optional<Woods> woods;
    private final Vec3 floor;
    private final double step;
    private final double covered;
    private final double grain;
    private final Map<Guise, FarCrown> crowns = new ConcurrentHashMap<>();
    private final TreesFormed formed = new TreesFormed();
    private final Map<List<Long>, Optional<Mix>> mixes = new ConcurrentHashMap<>();

    /** Those of {@code land}, whose woods' floor is so coloured, for a picture so many centimetres to a point. */
    WoodShades(final Relief land, final Vec3 floor, final double step) {
        this(land, floor, CROWNS, step);
    }

    /** The same woods with {@code snow} on their floor, so coloured. */
    WoodShades snowed(final Vec3 snow) {
        return new WoodShades(land, snow, SNOWED, step);
    }

    private WoodShades(final Relief land, final Vec3 floor, final double covered, final double step) {
        this.covered = covered;
        this.step = step;
        this.land = land;
        this.woods = land.heights().flatMap(heights -> heights.woods());
        this.floor = floor.times(SHADED);
        this.grain = Math.min(1, ALONE / step);
    }

    /**
     * Where the trees of a point are asked about, by two chances: near enough by, so that where one answer ends and
     * the next begins the two are mixed, and no line is seen.
     */
    Spot asked(final Spot at, final double one, final double other) {
        return new Spot(at.across() + (one - 0.5) * APART, 0, at.along() + (other - 0.5) * APART);
    }

    /** The colour of the wood about a spot, on the whole; nothing, where it is not known what trees stand there. */
    Optional<Vec3> mean(final Spot at) {
        return mix(at).map(Mix::mean);
    }

    /**
     * How far from that the wood is at one point of the picture, by two chances: a crown of one sort or another, light
     * or dark, or the floor.
     */
    Vec3 off(final Spot at, final double which, final double light) {
        return mix(at).map(mix -> one(mix, which).times(1 + UNEVEN * (2 * light - 1)).minus(mix.mean()).times(
                grain)).orElse(new Vec3(0, 0, 0));
    }

    private Vec3 one(final Mix mix, final double which) {
        double left = which / covered;
        for (final Map.Entry<Guise, Double> sort : mix.shares().entrySet()) {
            left -= sort.getValue() * crown(sort.getKey()).covers();
            if (left < 0) {
                return crown(sort.getKey()).colour();
            }
        }
        return floor;
    }

    private FarCrown crown(final Guise tree) {
        return crowns.computeIfAbsent(tree, one -> new FarCrown(one.look().leaf(), formed.parts(one)).lit(SHADED));
    }

    private Optional<Mix> mix(final Spot at) {
        return woods.isEmpty() ? Optional.empty() : mixes.computeIfAbsent(List.of((long) Math.floor(at.across() / APART),
                (long) Math.floor(at.along() / APART)), this::mixed);
    }

    /** The trees about the middle of a square of the land, or, where none stand there, those of the whole square. */
    private Optional<Mix> mixed(final List<Long> square) {
        final double across = (square.getFirst() + 0.5) * APART;
        final double along = (square.getLast() + 0.5) * APART;
        final List<Grown> few = standing(across, along, ABOUT);
        final List<Grown> trees = few.isEmpty() ? standing(across, along, APART / 2) : few;
        if (trees.isEmpty()) {
            return Optional.empty();
        }
        final Map<Guise, Double> shares = new LinkedHashMap<>();
        Vec3 mean = floor;
        for (final Grown tree : trees) {
            final FarCrown crown = crown(tree.guise());
            shares.merge(tree.guise(), 1.0 / trees.size(), Double::sum);
            mean = mean.plus(crown.colour().minus(floor).times(covered * crown.covers() / trees.size()));
        }
        return Optional.of(new Mix(shares, mean));
    }

    private List<Grown> standing(final double across, final double along, final double reach) {
        return woods.orElseThrow().standing(across, along, reach, land::high);
    }
}
