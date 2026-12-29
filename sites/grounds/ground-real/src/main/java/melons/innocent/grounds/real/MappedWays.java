package melons.innocent.grounds.real;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * What OpenStreetMap has in a place that is built and is no house: its roads and railways, the runways and aprons of
 * its airfields, and the grounds of its racing circuits; and beside those its plantations of oil palms. Read from a
 * file kept outside the repository, in {@code ~/.innocent-melons/ways/osm-ways} unless {@code -Dways.cache=} says
 * another folder, which {@link WaysFetch} fills. It is not what a road is built from: only enough to know where one is,
 * so that nothing else is put there. How wide each is taken to be goes by what the map calls it, and is a rough figure.
 * The map's data is its contributors', under the Open Database Licence; nothing of it is in the repository.
 */
public final class MappedWays {

    /**
     * What is there: a road or a railway, what aircraft roll on or an airfield's own ground, a racing circuit's ground,
     * or a plantation of oil palms.
     */
    public enum Sort { ROAD, AIRFIELD, CIRCUIT, PALMS }

    /**
     * One of them.
     *
     * @param sort   what it is
     * @param half   half of how wide it is, in metres, about its line; nothing, where its points are its outline
     * @param points its line from end to end, or its outline going round
     */
    public record Way(Sort sort, double half, List<MappedWaters.At> points) {

        public Way {
            points = List.copyOf(points);
        }

        /** Whether its points go round it. */
        public boolean outlined() {
            return half == 0;
        }
    }

    private static final double RAILWAY = 4;
    private static final double RUNWAY = 30;
    private static final double TAXIWAY = 15;

    private final Place place;
    private final Path cache = Path.of(System.getProperty("ways.cache", Path.of(System.getProperty("user.home"),
            ".innocent-melons", "ways", "osm-ways").toString()));

    public MappedWays(final Place place) {
        this.place = place;
    }

    /** The place's corners, south, west, north and east, in degrees, written as {@code each} says. */
    String corners(final String each) {
        return String.format(Locale.ROOT, each, place.north(-place.deep() / 2), place.east(-place.wide() / 2), place
                .north(place.deep() / 2), place.east(place.wide() / 2));
    }

    /** The file this place's ways are kept in: named by its corners, to a thousandth of a degree. */
    public Path file() {
        return cache.resolve(corners("ways_%.3f_%.3f_%.3f_%.3f.json"));
    }

    /** Whether the file is there. */
    public boolean had() {
        return Files.isRegularFile(file());
    }

    /** Every way the file holds; none, where there is no file. */
    public List<Way> all() {
        if (!had()) {
            return List.of();
        }
        try {
            return read(Files.readString(file(), StandardCharsets.UTF_8));
        } catch (final IOException failed) {
            throw new IllegalStateException("the ways' file could not be read: " + file(), failed);
        }
    }

    /** The ways in what the map answered. */
    List<Way> read(final String answered) {
        final Answered map = new Answered(answered);
        final List<Way> all = new ArrayList<>();
        for (final String thing : map.things()) {
            final Optional<String> flown = map.said(thing, "aeroway");
            final double half = flown.map(this::rolled).orElseGet(() -> map.said(thing, "highway").map(this::driven)
                    .orElseGet(() -> map.said(thing, "railway").filter("rail"::equals).map(rail -> RAILWAY).orElse(
                            0.0)));
            if (half > 0) {
                all.add(new Way(flown.isPresent() ? Sort.AIRFIELD : Sort.ROAD, half, map.points(thing)));
            } else if (flown.isPresent()) {
                map.outlines(thing).forEach(round -> all.add(new Way(Sort.AIRFIELD, 0, round)));
            } else if (raced(map, thing)) {
                map.outlines(thing).forEach(round -> all.add(new Way(Sort.CIRCUIT, 0, round)));
            } else if (palms(map, thing)) {
                map.outlines(thing).forEach(round -> all.add(new Way(Sort.PALMS, 0, round)));
            }
        }
        return all;
    }

    /** Whether a thing is the ground of a racing circuit. */
    private boolean raced(final Answered map, final String thing) {
        return map.said(thing, "landuse").filter("raceway"::equals).isPresent() || map.said(thing, "leisure").filter(
                "sports_centre"::equals).isPresent() && map.said(thing, "sport").filter(sport -> sport.contains("motor")
                        || sport.contains("karting")).isPresent();
    }

    private boolean palms(final Answered map, final String thing) {
        return map.said(thing, "landuse").filter("orchard"::equals).isPresent() && map.said(thing, "trees").filter(
                trees -> trees.contains("oil_palm")).isPresent();
    }

    /** Half the width of what aircraft roll along; nothing, for what of an airfield is no line. */
    private double rolled(final String kind) {
        return switch (kind) {
            case "runway", "stopway" -> RUNWAY;
            case "taxiway" -> TAXIWAY;
            default -> 0;
        };
    }

    /** Half the width of a road, each way of a divided one being a road to the map; nothing, for a path. */
    private double driven(final String kind) {
        return switch (kind) {
            case "motorway", "trunk" -> 9;
            case "primary", "motorway_link", "trunk_link", "raceway" -> 7;
            case "secondary", "tertiary", "primary_link", "secondary_link", "tertiary_link", "construction" -> 5;
            case "unclassified", "residential", "service" -> 3;
            default -> 0;
        };
    }
}
