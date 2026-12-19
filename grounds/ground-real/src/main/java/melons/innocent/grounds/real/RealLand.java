package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.walk.Stacked;

/**
 * A place of the Earth as it is measured, stacked in tiles as any land: Mount Everest and 30 km round it unless
 * another is said, in tiles of a kilometre, a point of its surface every 31.25 m, which is about as fine as the data
 * is.
 */
public record RealLand(Place place, Sampled heights) {

    private static final double TILE = 100_000;
    private static final double APART = 3_125;

    public RealLand() {
        this(new Place());
    }

    public RealLand(final Place place) {
        this(place, new Sampled(place, APART, new Elevation()));
    }

    public Relief relief() {
        return new Relief(heights, place.wide() * 100, place.deep() * 100, TILE, APART);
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
