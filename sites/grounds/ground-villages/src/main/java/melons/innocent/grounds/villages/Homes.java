package melons.innocent.grounds.villages;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.index.Bounds;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Still;
import melons.innocent.grounds.core.Words;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Which houses stand on a land, by rule from where its heights say that houses are: each stand-in there is a house of
 * one of the {@link HouseKinds}, fronting whichever of its two ways is nearer south, its floor just over the highest
 * land under it. It is left out where the land falls too much under it, where water runs through it, where the ground
 * is kept for something else, or where it would stand in another's way: of two that would, the one stands whose chance
 * is the greater. So whether a house stands goes by what is round it and by nothing further, and what stands near a
 * spot is worked out for that ground alone; what has been worked out is kept, and would come out the same.
 */
public final class Homes {

    /** The least room between two houses' grounds. */
    static final double LANE = 90;
    /** How far from a house's middle its ground reaches at the most. */
    static final double REACH = 1_300;
    private static final double LOOKED = 100;
    private static final double SQUARE = 2_500;
    /** How far over the highest land under it a plinth's top is, and how near it water may run. */
    private static final double OVER = 3;
    private static final double SHORE = 500;

    /** Why a stand-in has no house, or that it has. */
    public enum Came { STANDS, TOO_STEEP, IN_WATER, KEPT, IN_ANOTHERS_WAY }

    /** A square of ground, by its column and row from the land's middle. */
    private record Square(long column, long row) {
    }

    /** A stand-in as the house it would be, and whether it may stand but for the others. */
    private record Would(Home home, Came came, long chance) {
    }

    private final Relief land;
    private final Heights heights;
    private final HouseKinds kinds;
    private final List<Oblong> kept;
    private final List<Spot> wet;
    private final Map<Spot, Would> would = new ConcurrentHashMap<>();
    private final Map<Spot, Came> settled = new ConcurrentHashMap<>();
    private final Map<Square, List<Home>> standing = new ConcurrentHashMap<>();

    /** Those of {@code land}, whose heights say where houses are, none standing on any of the ground {@code kept}. */
    public Homes(final Relief land, final HouseKinds kinds, final List<Oblong> kept) {
        this.land = land;
        this.heights = land.heights().orElseThrow();
        this.kinds = kinds;
        this.kept = List.copyOf(kept);
        this.wet = new Still(land).waters().stream().flatMap(water -> water.pieces().stream()).flatMap(piece -> piece
                .corners().stream()).toList();
    }

    public HouseKinds kinds() {
        return kinds;
    }

    List<Oblong> kept() {
        return kept;
    }

    /** Every house of the land. */
    public List<Home> all() {
        return stand(heights.houses(land::high));
    }

    /**
     * Those whose stand-ins' middles are within {@code reach} of a spot, across or along. They are found a square of
     * ground at a time, and which stand on a square is kept: a figure among them asks this many times a step.
     */
    public List<Home> near(final double across, final double along, final double reach) {
        final List<Home> near = new ArrayList<>();
        for (long row = square(along - reach); row <= square(along + reach); row++) {
            for (long column = square(across - reach); column <= square(across + reach); column++) {
                for (final Home home : standing.computeIfAbsent(new Square(column, row), this::standing)) {
                    if (Math.abs(home.stands().at().across() - across) <= reach && Math.abs(home.stands().at().along()
                            - along) <= reach) {
                        near.add(home);
                    }
                }
            }
        }
        return near;
    }

    private long square(final double at) {
        return (long) Math.floor(at / SQUARE);
    }

    /** Those on one square, each on one alone. */
    private List<Home> standing(final Square on) {
        return stand(heights.houses((on.column() + 0.5) * SQUARE, (on.row() + 0.5) * SQUARE, SQUARE / 2, land::high)
                .stream().filter(one -> square(one.foot().across()) == on.column() && square(one.foot().along()) == on
                        .row()).toList());
    }

    private List<Home> stand(final List<Housed> all) {
        return all.stream().filter(one -> came(one) == Came.STANDS).map(one -> would(one).home()).toList();
    }

    /** The house called {@code name}, if one is. */
    Optional<Home> called(final String name) {
        final List<String> said = new Words(name).all();
        return said.size() != 3 || !"house".equals(said.getFirst()) ? Optional.empty() : near(Double.parseDouble(said
                .get(1)), Double.parseDouble(said.get(2)), 2).stream().filter(home -> home.name().equals(name))
                .findFirst();
    }

    /** Whether a stand-in has a house, or why not. */
    public Came came(final Housed one) {
        final Came known = settled.get(one.foot());
        if (known != null) {
            return known;
        }
        final Would mine = would(one);
        Came came = mine.came();
        if (came == Came.STANDS) {
            for (final Housed other : heights.houses(one.foot().across(), one.foot().along(), 2 * REACH + LANE,
                    land::high)) {
                final Would theirs = would(other);
                if (!other.foot().equals(one.foot()) && theirs.came() == Came.STANDS && theirs.chance() > mine.chance()
                        && theirs.home().ground().meets(mine.home().ground(), LANE)) {
                    came = Came.IN_ANOTHERS_WAY;
                }
            }
        }
        settled.put(one.foot(), came);
        return came;
    }

    private Would would(final Housed one) {
        return would.computeIfAbsent(one.foot(), foot -> worked(one));
    }

    private Would worked(final Housed one) {
        final long chance = chance(one.foot());
        final int kind = kinds.of(one, (int) (chance % 100), (int) (chance >>> 20 & 0xFFFF));
        final Plinth plinth = kinds.plinth(kind);
        final Bounds block = plinth.block();
        final Frame as = facing(one);
        final Oblong under = new Oblong(as, block.least(), block.most());
        double least = Double.MAX_VALUE;
        double most = -Double.MAX_VALUE;
        for (final Spot spot : under.spots(LOOKED)) {
            most = Math.max(most, land.high(spot.across(), spot.along()));
        }
        final double floor = most + OVER + Plinth.UNDER;
        final Oblong ground = new Oblong(as, block.least(), new Spot(block.most().across(), 0, plinth.before(far -> {
            final Spot before = as.outward(new Spot(0, 0, far));
            return floor - land.high(before.across(), before.along());
        })));
        for (final Spot spot : ground.spots(LOOKED)) {
            least = Math.min(least, land.high(spot.across(), spot.along()));
        }
        final Came came = most - least > Plinth.FALLS ? Came.TOO_STEEP : wet.stream().anyMatch(spot -> ground.off(spot)
                < SHORE) ? Came.IN_WATER : kept.stream().anyMatch(other -> other.meets(ground, LANE)) ? Came.KEPT
                        : Came.STANDS;
        final Spot foot = one.foot();
        return new Would(new Home(String.format("house %d %d", Math.round(foot.across()), Math.round(foot.along())),
                new Frame(new Spot(foot.across(), floor, foot.along()), as.turned()), kind, under, ground), came,
                chance);
    }

    /** How a house lies: its ridge as its stand-in's does, and its front whichever way of the two is nearer south. */
    private Frame facing(final Housed one) {
        final Spot foot = new Spot(one.foot().across(), 0, one.foot().along());
        final Frame way = new Frame(foot, one.turned() + 90);
        return way.turned().turned(new Spot(0, 0, 1)).along() <= 0 ? way : new Frame(foot, one.turned() - 90);
    }

    /** A number worked out from where a house is, unlike its neighbours'. */
    private long chance(final Spot foot) {
        long mixed = Math.round(foot.across()) * 0x9E3779B97F4A7C15L ^ Math.round(foot.along()) * 0xC2B2AE3D27D4EB4FL;
        mixed = (mixed ^ mixed >>> 30) * 0xBF58476D1CE4E5B9L;
        mixed = (mixed ^ mixed >>> 27) * 0x94D049BB133111EBL;
        return (mixed ^ mixed >>> 31) & Long.MAX_VALUE;
    }
}
