package melons.innocent.earth.cities;

import melons.innocent.earth.globe.Spot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** All the cities there are, those that count for most first, and found quickly from where they are. */
public final class Cities {

    private static final int ROUND = 360;

    private final List<City> all;
    private final Map<Integer, List<City>> squares = new HashMap<>();

    /** These. */
    public Cities(final List<City> cities) {
        all = cities.stream().sorted(Comparator.comparingDouble(City::weight).reversed()).toList();
        all.forEach(city -> squares.computeIfAbsent(square(row(city.spot()), column(city.spot())), none ->
                new ArrayList<>()).add(city));
    }

    /** All of them, those that count for most first. */
    public List<City> all() {
        return all;
    }

    /**
     * The one nearest to a spot, where one is near enough.
     *
     * @param spot   the spot
     * @param km     how many kilometres off it may be, no more than a hundred
     * @param weight the least it is to count for
     */
    public Optional<City> near(final Spot spot, final double km, final double weight) {
        // a degree is over a hundred kilometres from north to south, and from west to east fewer the nearer a pole is
        final int across = (int) Math.min(ROUND / 2 - 1, Math.ceil(1 / Math.max(1e-3, Math.cos(Math.toRadians(spot
                .north())))));
        City best = null;
        double nearest = km;
        for (int row = row(spot) - 1; row <= row(spot) + 1; row++) {
            for (int column = column(spot) - across; column <= column(spot) + across; column++) {
                for (final City city : squares.getOrDefault(square(row, column), List.of())) {
                    if (city.weight() >= weight && city.spot().km(spot) <= nearest) {
                        nearest = city.spot().km(spot);
                        best = city;
                    }
                }
            }
        }
        return Optional.ofNullable(best);
    }

    private int row(final Spot spot) {
        return (int) Math.floor(90 - spot.north());
    }

    private int column(final Spot spot) {
        return (int) Math.floor(spot.east() + ROUND / 2.0);
    }

    private int square(final int row, final int column) {
        return row * ROUND + Math.floorMod(column, ROUND);
    }
}
