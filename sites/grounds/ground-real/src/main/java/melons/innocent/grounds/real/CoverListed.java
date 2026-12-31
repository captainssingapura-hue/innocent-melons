package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.Cover;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * Lists what the land-cover map says covers the place asked for: {@code -Dground.main=CoverListed}, with the options
 * a real place's walk takes. It says how much of the place is of each kind, looking every 20 m, and, for each standing
 * water OpenStreetMap has there, what the land-cover map has at its middle and how much water within the box round
 * it. It fetches nothing: the files are to be in the cache already.
 */
public final class CoverListed {

    private static final double APART = 20;
    private static final double FINE = 10;

    private CoverListed() {
    }

    public static void main(final String[] args) {
        final Place place = new Place();
        final LandCover cover = new LandCover();
        if (!cover.had(place.north(), place.east())) {
            System.out.println("not in the cache: " + cover.file(place.north(), place.east()));
            return;
        }
        final Map<Cover, Long> counted = new EnumMap<>(Cover.class);
        long all = 0;
        for (double north = -place.deep() / 2; north < place.deep() / 2; north += APART) {
            for (double east = -place.wide() / 2; east < place.wide() / 2; east += APART) {
                counted.merge(cover.at(place.north(north), place.east(east)), 1L, Long::sum);
                all++;
            }
        }
        for (final Map.Entry<Cover, Long> one : counted.entrySet()) {
            System.out.println(String.format(Locale.ROOT, "%6.2f%%  %9.1f ha  %s", 100.0 * one.getValue() / all, one
                    .getValue() * APART * APART / 10_000, one.getKey().called()));
        }
        for (final MappedWaters.Water water : new MappedWaters(place).all()) {
            if (water.lies() == MappedWaters.Lies.STANDING) {
                final MappedWaters.At middle = water.middle();
                System.out.println(String.format(Locale.ROOT, "%.5f N %.5f E  the map %7.0f m2, the cover %7.0f m2 of"
                        + " water in its box, %s at its middle", middle.north(), middle.east(), water.area(place),
                        new CoverListed().water(cover, place, water), cover.at(middle.north(), middle.east())
                                .called()));
            }
        }
    }

    /** How much of the box round a water the land-cover map has as water, in square metres, looking every 10 m. */
    private double water(final LandCover cover, final Place place, final MappedWaters.Water water) {
        final double south = water.points().stream().mapToDouble(MappedWaters.At::north).min().orElse(0);
        final double north = water.points().stream().mapToDouble(MappedWaters.At::north).max().orElse(0);
        final double west = water.points().stream().mapToDouble(MappedWaters.At::east).min().orElse(0);
        final double east = water.points().stream().mapToDouble(MappedWaters.At::east).max().orElse(0);
        int wet = 0;
        for (double up = south; up <= north; up += FINE / place.northward()) {
            for (double across = west; across <= east; across += FINE / place.eastward()) {
                wet += cover.at(up, across) == Cover.WATER ? 1 : 0;
            }
        }
        return wet * FINE * FINE;
    }
}
