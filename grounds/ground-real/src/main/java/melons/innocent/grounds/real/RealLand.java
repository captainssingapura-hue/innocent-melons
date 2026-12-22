package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Smoothed;
import melons.innocent.grounds.walk.Stacked;

/**
 * A place of the Earth as it is measured, stacked in tiles as any land: Mount Everest and 30 km round it unless
 * another is said, in tiles of a kilometre, a point of its surface every 31.25 m, which is about as fine as the data
 * is. Where {@code -Dland.fine=} says so many halvings, or whoever makes it asks for them, its heights are made smooth
 * between those points and the land is drawn near the eye and walked on that many halvings finer (5: points 98 cm
 * apart); with none it is exactly as measured.
 *
 * @param place   where it is
 * @param heights its heights as they are measured
 * @param shape   its shape: those heights, or those heights made smooth and finer
 */
public record RealLand(Place place, Sampled heights, Heights shape) {

    private static final double TILE = 100_000;
    private static final double APART = 3_125;

    public RealLand() {
        this(new Place());
    }

    /** As fine as {@code -Dland.fine=} says; else exactly as measured. */
    public RealLand(final Place place) {
        this(place, 0);
    }

    /** As fine as {@code -Dland.fine=} says; else {@code usual} halvings finer than its points. */
    public RealLand(final Place place, final int usual) {
        this(place, new Sampled(place, APART, new Elevation()), Integer.getInteger("land.fine", usual));
    }

    /** {@code heights} made as fine as {@code -Dland.fine=} says; else exactly as measured. */
    public RealLand(final Place place, final Sampled heights) {
        this(place, heights, Integer.getInteger("land.fine", 0));
    }

    /** {@code heights} made {@code fine} halvings finer than its points; none, the land exactly as measured. */
    public RealLand(final Place place, final Sampled heights, final int fine) {
        this(place, heights, fine > 0 ? new Smoothed(heights, APART, place.wide() * 100, place.deep() * 100, fine)
                : heights);
    }

    public Relief relief() {
        return new Relief(shape, place.wide() * 100, place.deep() * 100, TILE, APART);
    }

    public Stacked land() {
        return new Stacked(relief());
    }

    /** What is said of it. */
    public String said() {
        return String.format("%s as it is measured, its highest point %.0f m over the sea; heights are over %.0f m",
                place.name(), heights.most(), heights.base());
    }
}
