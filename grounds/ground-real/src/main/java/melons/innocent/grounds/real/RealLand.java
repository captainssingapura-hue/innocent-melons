package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.walk.Stacked;

import java.util.List;

/**
 * A place of the Earth as it is measured, stacked in tiles as any land: Mount Everest and 30 km round it unless
 * another is said, in tiles of a kilometre, a point of its surface every 31.25 m, which is about as fine as the data
 * is; and under the water of its lakes their beds, which what is measured from above does not see.
 *
 * @param place   where it is
 * @param heights its heights as they are measured
 * @param lakes   the lakes of it whose beds are known
 */
public record RealLand(Place place, Sampled heights, List<Lake> lakes) {

    private static final double TILE = 100_000;
    private static final double APART = 3_125;

    public RealLand() {
        this(new Place());
    }

    public RealLand {
        lakes = List.copyOf(lakes);
    }

    public RealLand(final Place place) {
        this(place, List.of());
    }

    public RealLand(final Place place, final List<Lake> lakes) {
        this(place, new Sampled(place, APART, new Elevation()), lakes);
    }

    public Relief relief() {
        return new Relief(heights, place.wide() * 100, place.deep() * 100, TILE, APART).with(lakes.stream().map(
                lake -> lake.bed(place, heights.base())).toList());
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
