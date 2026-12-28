package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Still;
import java.util.function.DoubleBinaryOperator;
import java.util.List;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Snowfall;

/**
 * A square of the Earth's heights taken once from the elevation files, as a land's shape: a point every so far each
 * way, in centimetres over a base level a whole number of kilometres over the sea, so the land's lowest is a little
 * over nothing. Between points it is the four round a spot weighed by how near each is. What covers it is its
 * place's to say, by how high over the sea and how steep.
 */
public final class Sampled implements Heights {

    private final int columns;
    private final int rows;
    private final double apart;
    private final double wide;
    /** How much upward a slope must face to keep trees on it, and to keep grass, earth or scree. */
    private static final double CLIFF = 0.5;
    private static final double STEEP = 0.62;

    private final double deep;
    private final double base;
    private final float[] high;
    private final double most;
    private final Covering covering;
    private final BareRock rock;
    private final Place place;
    private final LandCover seen = new LandCover();
    private final Edged edged;
    /** Whether the woods are bare: what lies under them is what fell from them, and no canopy. */
    private final boolean bare = "winter".equals(System.getProperty("land.growth.woods"));
    private final boolean mapped = !"rule".equals(System.getProperty("land.cover"));
    /** Whether snow lies: then all that is not too steep for it is under snow, but where there is water. */
    private final boolean snowed = new Snowfall().lies();

    /** The heights of {@code place}, a point every {@code apart} centimetres, read from {@code elevation} now. */
    public Sampled(final Place place, final double apart, final Elevation elevation) {
        this.apart = apart;
        this.covering = place.covering();
        this.rock = new BareRock(covering.stone());
        this.place = place;
        this.edged = new Edged(place, seen);
        this.wide = place.wide() * 100;
        this.deep = place.deep() * 100;
        this.columns = (int) Math.round(wide / apart) + 1;
        this.rows = (int) Math.round(deep / apart) + 1;
        final float[] metres = new float[columns * rows];
        double least = Double.MAX_VALUE;
        double top = -Double.MAX_VALUE;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                final double one = elevation.metres(place.north((row * apart - deep / 2) / 100), place.east(
                        (column * apart - wide / 2) / 100));
                metres[row * columns + column] = (float) one;
                least = Math.min(least, one);
                top = Math.max(top, one);
            }
        }
        this.base = 1_000 * Math.floor(least / 1_000);
        this.most = top;
        this.high = new float[metres.length];
        for (int point = 0; point < metres.length; point++) {
            high[point] = (float) ((metres[point] - base) * 100);
        }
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
        return most;
    }

    /** Where its highest point is, across and along, and how high over its base, in centimetres. */
    public double[] summit() {
        int best = 0;
        for (int point = 1; point < high.length; point++) {
            best = high[point] > high[best] ? point : best;
        }
        return new double[] {(best % columns) * apart - wide / 2, high[best], (best / columns) * apart - deep / 2};
    }

    @Override
    public double high(final double across, final double along) {
        final double x = Math.clamp((across + wide / 2) / apart, 0, columns - 1);
        final double z = Math.clamp((along + deep / 2) / apart, 0, rows - 1);
        final int column = Math.min((int) x, columns - 2);
        final int row = Math.min((int) z, rows - 2);
        final double fx = x - column;
        final double fz = z - row;
        final int at = row * columns + column;
        return (1 - fz) * ((1 - fx) * high[at] + fx * high[at + 1])
                + fz * ((1 - fx) * high[at + columns] + fx * high[at + columns + 1]);
    }

    @Override
    public Ground cover(final double over, final double upward) {
        return covering.cover(base + over / 100, upward);
    }

    /**
     * The water of the place as sheets lying where {@code high} says the land is: what the land-cover map marks, and
     * the rivers and streams the map of the world has, laid in our own valleys ({@code -Dland.streams=false}, none).
     */
    @Override
    public List<Still.Lying> waters(final DoubleBinaryOperator high) {
        final List<Still.Lying> waters = new java.util.ArrayList<>(standing(high));
        if (!"false".equals(System.getProperty("land.streams"))) {
            waters.addAll(running(high));
        }
        return waters;
    }

    /** The water the land-cover map marks, alone. */
    public List<Still.Lying> standing(final DoubleBinaryOperator high) {
        return mapped ? new SeenWaters(place, seen).waters(high) : List.of();
    }

    /** The rivers and streams the map of the world has, alone. */
    public List<Still.Lying> running(final DoubleBinaryOperator high) {
        return new Streams(place, new MappedWaters(place).all()).waters(high);
    }

    /** A stand-in house for every few squares the cover map has as built on ({@code -Dland.houses=false}, none). */
    @Override
    public List<melons.innocent.grounds.core.Housed> houses(final DoubleBinaryOperator high) {
        return housed() ? new Villages(place, seen).houses(high) : List.of();
    }

    @Override
    public List<melons.innocent.grounds.core.Housed> houses(final double across, final double along,
                                                            final double reach, final DoubleBinaryOperator high) {
        return housed() ? new Villages(place, seen).houses(across, along, reach, high) : List.of();
    }

    private boolean housed() {
        return mapped && !"false".equals(System.getProperty("land.houses"));
    }

    /**
     * Stand-ins for what grows, by the land-cover map: where {@code -Dland.growth=true}, or, that unsaid, where the
     * place is small enough for a tree to each ten metres of its woods, 64 square kilometres at most.
     */
    @Override
    public List<melons.innocent.grounds.core.Grown> grown(final DoubleBinaryOperator high) {
        return grows() ? new Fields(place, seen, base).grown(high) : List.of();
    }

    @Override
    public boolean grows() {
        return mapped && Boolean.parseBoolean(System.getProperty("land.growth", Boolean.toString(place.wide() * place
                .deep() <= 64e6)));
    }

    @Override
    public List<melons.innocent.grounds.core.Grown> grown(final double across, final double along, final double reach,
                                                          final DoubleBinaryOperator high) {
        return grows() ? new Fields(place, seen, base).grown(across, along, reach, high) : List.of();
    }

    /**
     * What covers the very spot, as the land-cover map has it where its file is in the cache, its edges made to wander
     * as they do on the ground: forest where it has
     * trees, grass where grass or shrub, earth where crops, scree where it is bare, built on or water, snow where
     * snow; and bare rock wherever the land is too steep for any of it, or where its kind of rock stands bare. Where
     * the map says nothing, or {@code -Dland.cover=rule}, by height and steepness, and by its rock again.
     */
    @Override
    public Ground cover(final double across, final double along, final double over, final double upward) {
        final Cover said = mapped ? edged.at(across, along) : Cover.NONE;
        if (snowed && said != Cover.NONE && said != Cover.WATER) {
            return upward >= (said == Cover.TREES || said == Cover.MANGROVE ? CLIFF : STEEP) ? Ground.SNOW
                    : Ground.ROCK;
        }
        final Ground covers = covered(said, over, upward);
        final boolean slope = covers == Ground.FOREST || covers == Ground.GRASS || covers == Ground.SCREE;
        return slope && said != Cover.BUILT && said != Cover.WATER && said != Cover.WETLAND && rock.at(across, along,
                upward, covers == Ground.FOREST, this::high) ? Ground.ROCK : covers;
    }

    /** What covers a spot the map has as {@code said}, but for where its rock stands bare. */
    private Ground covered(final Cover said, final double over, final double upward) {
        return switch (said) {
            case NONE -> cover(over, upward);
            case TREES, MANGROVE -> upward >= CLIFF ? bare ? Ground.SOIL : Ground.FOREST : Ground.ROCK;
            case GRASS, SHRUB, WETLAND -> upward >= STEEP ? Ground.GRASS : Ground.ROCK;
            case CROPS -> upward >= STEEP ? Ground.SOIL : Ground.ROCK;
            case SNOW -> Ground.SNOW;
            case BARE, BUILT, WATER, MOSS -> upward >= STEEP ? Ground.SCREE : Ground.ROCK;
        };
    }
}
