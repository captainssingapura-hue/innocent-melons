package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.Cover;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

/**
 * Lists the water the land-cover map has in the place asked for, whoever else has drawn it:
 * {@code -Dground.main=WaterListed}, with the options a real place's walk takes. It looks every 10 m, gathers the
 * squares of water that touch into waters, and says of each how much ground it takes up, where its middle is, how
 * long and wide the box round it is, and whether OpenStreetMap has a standing water or a running one there. It
 * fetches nothing: the files are to be in the cache already.
 */
public final class WaterListed {

    private static final double APART = 10;
    private static final double NEAR = 60;

    private final Place place = new Place();
    private final int columns = (int) (place.wide() / APART);
    private final int rows = (int) (place.deep() / APART);

    private WaterListed() {
    }

    /** A water of the land-cover map: its squares' number, and the box round them in squares. */
    private record Seen(int squares, int west, int east, int south, int north) {
    }

    public static void main(final String[] args) {
        new WaterListed().listed();
    }

    private void listed() {
        final LandCover cover = new LandCover();
        final boolean[] wet = new boolean[columns * rows];
        int all = 0;
        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                wet[row * columns + column] = cover.at(north(row), east(column)) == Cover.WATER;
                all += wet[row * columns + column] ? 1 : 0;
            }
        }
        final List<Seen> waters = gathered(wet);
        final List<MappedWaters.Water> mapped = new MappedWaters(place).all();
        System.out.println(String.format(Locale.ROOT, "%.1f ha of water in %d waters", all * APART * APART / 10_000,
                waters.size()));
        for (final Seen water : waters) {
            final double north = north((water.south() + water.north()) / 2);
            final double east = east((water.west() + water.east()) / 2);
            System.out.println(String.format(Locale.ROOT, "%7.0f m2  %.5f N %.5f E  E %+6.1f km N %+6.1f km  %4.0f by"
                    + " %4.0f m  %s", water.squares() * APART * APART, north, east, (east - place.east()) * place
                            .eastward() / 1_000, (north - place.north()) * place.northward() / 1_000, (water.east()
                                    - water.west() + 1) * APART, (water.north() - water.south() + 1) * APART, known(
                                            mapped, north, east, water)));
        }
    }

    private double north(final int row) {
        return place.north((row + 0.5) * APART - place.deep() / 2);
    }

    private double east(final int column) {
        return place.east((column + 0.5) * APART - place.wide() / 2);
    }

    /** The squares of water that touch, side to side or corner to corner, gathered into waters: the largest first. */
    private List<Seen> gathered(final boolean[] wet) {
        final List<Seen> waters = new ArrayList<>();
        final boolean[] taken = new boolean[wet.length];
        final Deque<Integer> next = new ArrayDeque<>();
        for (int first = 0; first < wet.length; first++) {
            if (wet[first] && !taken[first]) {
                int squares = 0;
                int west = columns;
                int east = 0;
                int south = rows;
                int north = 0;
                taken[first] = true;
                next.push(first);
                while (!next.isEmpty()) {
                    final int at = next.pop();
                    squares++;
                    west = Math.min(west, at % columns);
                    east = Math.max(east, at % columns);
                    south = Math.min(south, at / columns);
                    north = Math.max(north, at / columns);
                    for (int beside = 0; beside < 9; beside++) {
                        final int column = at % columns + beside % 3 - 1;
                        final int row = at / columns + beside / 3 - 1;
                        if (column >= 0 && row >= 0 && column < columns && row < rows && wet[row * columns + column]
                                && !taken[row * columns + column]) {
                            taken[row * columns + column] = true;
                            next.push(row * columns + column);
                        }
                    }
                }
                waters.add(new Seen(squares, west, east, south, north));
            }
        }
        waters.sort(Comparator.comparingInt((Seen water) -> -water.squares()));
        return waters;
    }

    /** What OpenStreetMap has where a water of the land-cover map is: within its box and 60 m round it. */
    private String known(final List<MappedWaters.Water> mapped, final double north, final double east,
                         final Seen water) {
        final double up = ((water.north() - water.south() + 1) * APART / 2 + NEAR) / place.northward();
        final double out = ((water.east() - water.west() + 1) * APART / 2 + NEAR) / place.eastward();
        String known = "not in the map";
        for (final MappedWaters.Water one : mapped) {
            if (one.points().stream().anyMatch(at -> Math.abs(at.north() - north) <= up && Math.abs(at.east() - east)
                    <= out)) {
                if (one.lies() == MappedWaters.Lies.STANDING) {
                    return "the map's " + (one.sort().isEmpty() ? "water" : one.sort()) + " " + one.name();
                }
                known = "on the map's " + one.sort() + " " + one.name();
            }
        }
        return known;
    }
}
