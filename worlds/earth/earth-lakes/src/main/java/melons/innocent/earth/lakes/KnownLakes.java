package melons.innocent.earth.lakes;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.shapefiles.Shapefile;
import melons.innocent.earth.shapefiles.Table;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;

/**
 * How large the lakes of the Earth are and how high they stand, as published in HydroLAKES (Messager and others, 2016),
 * which may be used by whoever names it, under CC BY 4.0. Its file of points is fetched by hand and read as it is
 * published.
 *
 * @param folder where it is kept
 */
public record KnownLakes(Path folder) {

    private static final String FILE = "HydroLAKES_points_v10_shp.zip";
    /** Those smaller are on no map we have. */
    private static final double LEAST = 3;

    /** Those in the folder {@code -Dearth.lakes.known=} says, or in the user's home. */
    public KnownLakes() {
        this(Path.of(System.getProperty("earth.lakes.known", System.getProperty("user.home")
                + "/.innocent-melons/waters/hydrolakes-points")));
    }

    /** All of them but the smallest; none, where the file is not here. */
    public List<Known> all() {
        final Path file = folder.resolve(FILE);
        if (!Files.isRegularFile(file)) {
            return List.of();
        }
        final Table table = new Shapefile(file).table("lake_area", LEAST);
        return IntStream.range(0, table.rows()).mapToObj(row -> new Known(new Spot(number(table, row, "pour_lat"),
                number(table, row, "pour_long")), number(table, row, "lake_area"), number(table, row, "elevation")))
                .toList();
    }

    private double number(final Table table, final int row, final String column) {
        return Double.parseDouble(table.said(row, column));
    }
}
