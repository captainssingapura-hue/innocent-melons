package melons.innocent.earth.cities;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.shapefiles.Shapefile;
import melons.innocent.earth.shapefiles.Table;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The cities as they are on a published map, Natural Earth's at one to ten million, which is in the public domain. What
 * is a capital is as the map has it, by who governs there. Its file is fetched by hand and read as it is published,
 * but for the few places it miscounts.
 *
 * @param folder where it is kept
 */
public record CityMap(Path folder) {

    private static final String FILE = "ne_10m_populated_places_simple.zip";

    /** That in the folder {@code -Dearth.cities=} says, or in the user's home. */
    public CityMap() {
        this(Path.of(System.getProperty("earth.cities", System.getProperty("user.home")
                + "/.innocent-melons/places/natural-earth-cities")));
    }

    /** All the cities on it; none, where it is not here. */
    public List<City> cities() {
        final Path file = folder.resolve(FILE);
        if (!Files.isRegularFile(file)) {
            return List.of();
        }
        final Table table = new Shapefile(file).table();
        final Miscounts miscounts = new Miscounts();
        final List<City> all = new ArrayList<>();
        for (int one = 0; one < table.rows(); one++) {
            final int row = one;
            final String number = table.said(row, "ne_id");
            if (!miscounts.twice(number)) {
                kind(table.said(row, "featurecla")).ifPresent(kind -> all.add(new City(table.said(row, "name"), kind,
                        miscounts.people(number, (int) number(table, row, "pop_max")), new Spot(number(table, row,
                        "latitude"), number(table, row, "longitude")))));
            }
        }
        return all;
    }

    private double number(final Table table, final int row, final String column) {
        return Double.parseDouble(table.said(row, column));
    }

    /** What a place is; nothing, for one where nobody lives any more. */
    private Optional<City.Kind> kind(final String said) {
        return switch (said) {
            case "Admin-0 capital" -> Optional.of(City.Kind.CAPITAL);
            case "Admin-0 capital alt", "Admin-0 region capital", "Admin-1 capital", "Admin-1 region capital" ->
                    Optional.of(City.Kind.SEAT);
            case "Scientific station", "Meteorological Station" -> Optional.of(City.Kind.STATION);
            case "Historic place" -> Optional.empty();
            default -> Optional.of(City.Kind.TOWN);
        };
    }
}
