package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Housed;
import melons.innocent.grounds.core.Still;
import melons.innocent.grounds.core.Woods;
import melons.innocent.grounds.leaves.CoverGrid;
import melons.innocent.grounds.leaves.Figures;
import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.leaves.Points;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.DoubleBinaryOperator;

/**
 * A square of the Earth's heights as a land's shape, by the leaves of that land and nothing else: a point every so far
 * each way, in centimetres over a base level a whole number of kilometres over the sea, so the land's lowest is a
 * little over nothing. Between points it is the four round a spot weighed by how near each is. What covers it, what
 * grows and stands on it and what water is there come of the other leaves, each by a rule of its own.
 */
public final class Sampled implements Heights {

    private final LandLeaves leaves;
    private final Place place;
    private final Covering covering;
    private final CoverGrid seen;
    private final Points points;
    private final Figures high;
    private final double base;
    private final Optional<Canopy> canopy;
    private final Plantations palms;
    /** Whether the woods are bare: what lies under them is what fell from them, and no canopy. */
    private final boolean bare = "winter".equals(System.getProperty("land.growth.woods"));
    private final Covers covers;

    /** As {@code leaves} have it. */
    public Sampled(final LandLeaves leaves) {
        this.leaves = leaves;
        this.place = new Place(leaves);
        this.covering = place.covering();
        this.seen = leaves.cover();
        this.points = leaves.ground().points();
        this.high = leaves.ground().high();
        this.base = leaves.ground().over();
        this.canopy = woodsOver();
        this.palms = new Plantations(place, leaves.planted());
        this.covers = new Covers(place, seen, base, bare);
    }

    /**
     * How high its trees are: as they were measured; or by a rule where they were not, over its own heights, or by
     * neither with {@code -Dland.woods=none}.
     */
    private Optional<Canopy> woodsOver() {
        if (leaves.trees().known()) {
            return Optional.of(new Canopy(leaves.trees()));
        }
        if (bare || !seen.known() || "none".equals(System.getProperty("land.woods"))) {
            return Optional.empty();
        }
        final Tallness ruled = new RuledTallness(covering.trees(), (east, north) -> base + high(east * 100, north * 100)
                / 100);
        return Optional.of(new Canopy(new TopsOfTrees(place, seen, ruled).tops(), Optional.of(ruled)));
    }

    /** All that is known of it, which is what it was made of. */
    public LandLeaves leaves() {
        return leaves;
    }

    /** Whether it is the heights of {@code other}, all of it and no more. */
    boolean of(final Place other) {
        return place.equals(other);
    }

    /** How high over the sea its base level is, in metres. */
    public double base() {
        return base;
    }

    /** How high over the sea its highest point is, in metres. */
    public double most() {
        return base + summit()[1] / 100;
    }

    /** Where its highest point is, across and along, and how high over its base, in centimetres. */
    public double[] summit() {
        int best = 0;
        for (int point = 1; point < high.count(); point++) {
            best = high.at(point) > high.at(best) ? point : best;
        }
        return new double[] {best % points.columns() * points.apart() + points.west(), high.at(best), best / points
                .columns() * points.apart() + points.south()};
    }

    @Override
    public double high(final double across, final double along) {
        final int columns = points.columns();
        final double x = Math.clamp((across - points.west()) / points.apart(), 0, columns - 1);
        final double z = Math.clamp((along - points.south()) / points.apart(), 0, points.rows() - 1);
        final int column = Math.min((int) x, columns - 2);
        final int row = Math.min((int) z, points.rows() - 2);
        final double fx = x - column;
        final double fz = z - row;
        final int at = row * columns + column;
        return (1 - fz) * ((1 - fx) * high.at(at) + fx * high.at(at + 1)) + fz * ((1 - fx) * high.at(at + columns) + fx
                * high.at(at + columns + 1));
    }

    @Override
    public Ground cover(final double over, final double upward) {
        return covers.at(over, upward);
    }

    /**
     * The water of the place as sheets lying where {@code high} says the land is: what the land-cover map marks, and
     * the rivers and streams the map of the world has, laid in our own valleys ({@code -Dland.streams=false}, none).
     */
    @Override
    public List<Still.Lying> waters(final DoubleBinaryOperator high) {
        final List<Still.Lying> waters = new ArrayList<>(standing(high));
        if (!"false".equals(System.getProperty("land.streams"))) {
            waters.addAll(running(high));
        }
        return waters;
    }

    /** The water the land-cover map marks, alone. */
    public List<Still.Lying> standing(final DoubleBinaryOperator high) {
        return new SeenWaters(place, seen).waters(high);
    }

    /** The rivers and streams the map of the world has, alone. */
    public List<Still.Lying> running(final DoubleBinaryOperator high) {
        return new Streams(place, leaves.running().all()).waters(high);
    }

    /** A stand-in house for every few squares the cover map has as built on ({@code -Dland.houses=false}, none). */
    @Override
    public List<Housed> houses(final DoubleBinaryOperator high) {
        return housed() ? new Villages(place, seen).houses(high) : List.of();
    }

    @Override
    public List<Housed> houses(final double across, final double along, final double reach,
                               final DoubleBinaryOperator high) {
        return housed() ? new Villages(place, seen).houses(across, along, reach, high) : List.of();
    }

    private boolean housed() {
        return !"false".equals(System.getProperty("land.houses"));
    }

    /**
     * Stand-ins for what grows, by the land-cover map: where {@code -Dland.growth=true}, or, that unsaid, where the
     * place is small enough for a tree to each ten metres of its woods, 64 square kilometres at most.
     */
    @Override
    public List<Grown> grown(final DoubleBinaryOperator high) {
        return grows() ? fields().grown(high) : List.of();
    }

    @Override
    public boolean grows() {
        return seen.known() && Boolean.parseBoolean(System.getProperty("land.growth", Boolean.toString(place.wide()
                * place.deep() <= 64e6)));
    }

    @Override
    public List<Grown> grown(final double across, final double along, final double reach,
                             final DoubleBinaryOperator high) {
        return grows() ? fields().grown(across, along, reach, high) : List.of();
    }

    private Fields fields() {
        return new Fields(place, seen, base, canopy, new LowPlants(place, seen, this::bears, bare), Optional.of(
                palms));
    }

    /** Whether anything low grows on what covers a spot: not on bare rock, nor under snow. */
    private boolean bears(final double across, final double along, final double over, final double upward) {
        final Ground there = cover(across, along, over, upward);
        return there != Ground.ROCK && there != Ground.SNOW;
    }

    /** Its woods, where it is known how tall they are; none in winter, whose bare woods are drawn otherwise. */
    @Override
    public Optional<Woods> woods() {
        return bare ? Optional.empty() : canopy.map(known -> new MappedWoods(known, fields()));
    }

    /** What covers the very spot: as the land-cover map has it, and its rock ({@link Covers}). */
    @Override
    public Ground cover(final double across, final double along, final double over, final double upward) {
        return covers.at(across, along, over, upward, this::high);
    }

    /** Whether the land-cover map has water at the spot, where there can be any. */
    @Override
    public boolean wet(final double across, final double along, final double over, final double upward) {
        return covers.wet(across, along, over, upward);
    }

    /** Its rock, and what falls from it, as the kind of rock it is said to be of. */
    @Override
    public Ground ofItsRock(final Ground what) {
        return covering.stone().of(what);
    }
}
