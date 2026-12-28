package melons.innocent.earth.lakes;

import melons.innocent.earth.globe.Spot;
import melons.innocent.earth.shapefiles.Shapefile;
import melons.innocent.earth.shapefiles.Table;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * The large lakes as they are on a published map, Natural Earth's at one to ten million, which is in the public domain:
 * those of the whole Earth, and more of Europe, North America and Australia. Its files are fetched by hand and read as
 * they are published.
 *
 * @param folder where they are kept
 */
public record LakeMap(Path folder) {

    private static final List<String> FILES = List.of("ne_10m_lakes", "ne_10m_lakes_europe",
            "ne_10m_lakes_north_america", "ne_10m_lakes_australia");

    /** Those in the folder {@code -Dearth.lakes=} says, or in the user's home. */
    public LakeMap() {
        this(Path.of(System.getProperty("earth.lakes", System.getProperty("user.home")
                + "/.innocent-melons/waters/natural-earth-lakes")));
    }

    /** All the lakes on it, the files that are not here left out. */
    public List<Outline> outlines() {
        final List<Outline> all = new ArrayList<>();
        for (final String name : FILES) {
            final Path file = folder.resolve(name + ".zip");
            if (Files.isRegularFile(file)) {
                all.addAll(read(new Shapefile(file)));
            }
        }
        return all;
    }

    private List<Outline> read(final Shapefile file) {
        final List<List<List<Spot>>> shapes = file.shapes();
        final Table table = file.table();
        if (shapes.size() != table.rows()) {
            throw new IllegalStateException(shapes.size() + " shapes and " + table.rows() + " rows in " + file);
        }
        final List<Outline> all = new ArrayList<>();
        for (int one = 0; one < shapes.size(); one++) {
            if (!shapes.get(one).isEmpty()) {
                all.add(new Outline(table.said(one, "name"), kind(table.said(one, "featurecla"), shapes.get(one)
                        .getFirst().getFirst()), shapes.get(one)));
            }
        }
        return all;
    }

    private Outline.Kind kind(final String said, final Spot at) {
        return switch (said) {
            case "Reservoir" -> Outline.Kind.RESERVOIR;
            // the map calls salt lakes one thing, wet or dry; nearly all that are dry in most years are Australia's
            case "Alkaline Lake" -> australian(at) ? Outline.Kind.DRY : Outline.Kind.SALT;
            case "Lake (Intermittent)" -> Outline.Kind.DRY;
            default -> Outline.Kind.LAKE;
        };
    }

    private boolean australian(final Spot at) {
        return at.north() > -45 && at.north() < -10 && at.east() > 112 && at.east() < 155;
    }
}
