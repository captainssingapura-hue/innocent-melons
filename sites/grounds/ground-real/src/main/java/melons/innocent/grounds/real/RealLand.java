package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.Pool;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Smoothed;
import melons.innocent.grounds.core.lakes.Basin;
import melons.innocent.grounds.core.lakes.Laked;
import melons.innocent.grounds.walk.Stacked;

import java.util.List;

/**
 * A place of the Earth as it is measured, stacked in tiles as any land: Mount Everest and 30 km round it unless
 * another is said, in tiles of a kilometre, a point of its surface every 31.25 m, which is about as fine as the data
 * is. Where {@code -Dland.fine=} says so many halvings, or whoever makes it asks for them, its heights are made smooth
 * between those points and the land is drawn near the eye and walked on that many halvings finer (5: points 98 cm
 * apart); with none it is exactly as measured. And under the water of its lakes their beds, which what is measured
 * from above does not see: dug into its shape, smooth or not, after it is made.
 *
 * @param place   where it is
 * @param heights its heights as they are measured
 * @param shape   its shape: those heights, or those heights made smooth and finer
 * @param lakes   the lakes of it whose beds are known
 * @param cut     what else is cut in it: level ground for what is to stand on it, say
 */
public record RealLand(Place place, Sampled heights, Heights shape, List<Lake> lakes, List<Dug> cut) {

    private static final double TILE = 100_000;
    private static final double APART = 3_125;
    /** How many times nearer the points of a country's own survey are kept than those: 1.95 m apart. */
    private static final double SURVEYED = 16;

    public RealLand {
        lakes = List.copyOf(lakes);
        cut = List.copyOf(cut);
    }

    /** With nothing cut in it but its lakes' beds. */
    public RealLand(final Place place, final Sampled heights, final Heights shape, final List<Lake> lakes) {
        this(place, heights, shape, lakes, List.of());
    }

    /** The same land with {@code more} cut in it as well: level ground for what is to stand, say. */
    public RealLand cutting(final List<Dug> more) {
        final List<Dug> all = new java.util.ArrayList<>(cut);
        all.addAll(more);
        return new RealLand(place, heights, shape, lakes, all);
    }

    /** The same land as finely as its country has surveyed it, wherever the cache has a file of that. */
    public RealLand refined() {
        return new RealLand(place, heights, new FineSurveys().in(shape, place, heights.base(), APART / SURVEYED), lakes,
                cut);
    }

    /**
     * The same land with the {@code sounded} lakes in its shape, as many as the map of its waters has: each with its
     * own shore, its water level, and a bed.
     */
    public RealLand laked(final List<Sounded> sounded) {
        final List<Basin> basins = sounded.stream().flatMap(lake -> lake.in(place, shape).stream()).toList();
        return basins.isEmpty() ? this : new RealLand(place, heights, new Laked(shape, basins), lakes, cut);
    }

    public RealLand() {
        this(new Place());
    }

    /** As fine as {@code -Dland.fine=} says; else exactly as measured. No lake's bed is known. */
    public RealLand(final Place place) {
        this(place, 0);
    }

    /** As fine as {@code -Dland.fine=} says; else {@code usual} halvings finer than its points. */
    public RealLand(final Place place, final int usual) {
        this(place, List.of(), usual);
    }

    /** With the beds of {@code lakes}; as fine as {@code -Dland.fine=} says, else exactly as measured. */
    public RealLand(final Place place, final List<Lake> lakes) {
        this(place, lakes, 0);
    }

    /** With the beds of {@code lakes}; as fine as {@code -Dland.fine=} says, else {@code usual} halvings finer. */
    public RealLand(final Place place, final List<Lake> lakes, final int usual) {
        this(place, new Sampled(place, APART, new Elevation()), lakes, Integer.getInteger("land.fine", usual));
    }

    /** {@code heights} made as fine as {@code -Dland.fine=} says; else exactly as measured. */
    public RealLand(final Place place, final Sampled heights) {
        this(place, heights, Integer.getInteger("land.fine", 0));
    }

    /** {@code heights} made {@code fine} halvings finer than its points; none, the land exactly as measured. */
    public RealLand(final Place place, final Sampled heights, final int fine) {
        this(place, heights, List.of(), fine);
    }

    private RealLand(final Place place, final Sampled heights, final List<Lake> lakes, final int fine) {
        this(place, heights, fine > 0 ? new Smoothed(heights, APART, place.wide() * 100, place.deep() * 100, fine)
                : heights, lakes);
    }

    /** It as a land: in tiles of a kilometre, or as large as itself, with as many points each, where it is smaller. */
    public Relief relief() {
        final double tile = Math.min(TILE, 100 * Math.min(place.wide(), place.deep()));
        return new Relief(shape, place.wide() * 100, place.deep() * 100, tile, APART * tile / TILE).with(lakes.stream()
                .map(
                lake -> (Dug) new Pool(lake.bed(place, heights.base()), (lake.surface() - heights.base()) * 100))
                .toList()).with(cut);
    }

    public Stacked land() {
        return new Stacked(relief());
    }

    /** What is said of it. */
    public String said() {
        return String.format("%s as it is measured, its highest point %.0f m over the sea; heights are over %.0f m",
                place.name(), heights.of(place) ? heights.most() : most(), heights.base());
    }

    /** How high over the sea the highest of its points is, where it is a piece of what was measured. */
    private double most() {
        double most = -Double.MAX_VALUE;
        for (double x = -50 * place.wide(); x <= 50 * place.wide(); x += APART) {
            for (double z = -50 * place.deep(); z <= 50 * place.deep(); z += APART) {
                most = Math.max(most, shape.high(x, z));
            }
        }
        return heights.base() + most / 100;
    }
}
