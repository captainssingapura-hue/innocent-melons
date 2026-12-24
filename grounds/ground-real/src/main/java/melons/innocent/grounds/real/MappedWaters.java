package melons.innocent.grounds.real;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * The water of a place as OpenStreetMap has it, a first draft of where water lies: read from a file kept outside the
 * repository, in {@code ~/.innocent-melons/waters/osm-water} unless {@code -Dwaters.cache=} says another folder, which
 * {@link WatersFetch} fills. Each is an outline or a line as the map has drawn it, what the map calls it and its name
 * where it has one, in whatever script. The map says where water is and not how high it stands nor how deep it is;
 * those are the land's to say. The map's data is its contributors', under the Open Database Licence; nothing of it is
 * in the repository.
 */
public final class MappedWaters {

    /** A spot of the map, in degrees. */
    public record At(double north, double east) {
    }

    /** Whether a water stands, as a lake or a pond does, or runs along a line, as a river or a stream does. */
    public enum Lies { STANDING, RUNNING }

    /**
     * A water of the map.
     *
     * @param lies   whether it stands or runs
     * @param sort   what the map calls it: lake, pond, reservoir, river, stream; nothing where it does not say
     * @param name   its name as the map writes it; nothing where it has none
     * @param points its outline going round, or its line from end to end
     */
    public record Water(Lies lies, String sort, String name, List<At> points) {

        public Water {
            points = List.copyOf(points);
        }

        /** The middle of the box round it. */
        public At middle() {
            return new At((points.stream().mapToDouble(At::north).min().orElse(0) + points.stream().mapToDouble(
                    At::north).max().orElse(0)) / 2, (points.stream().mapToDouble(At::east).min().orElse(0) + points
                    .stream().mapToDouble(At::east).max().orElse(0)) / 2);
        }

        /** How long its line or its outline is, in metres, at {@code place}. */
        public double length(final Place place) {
            double length = 0;
            for (int at = 1; at < points.size(); at++) {
                length += Math.hypot((points.get(at).north() - points.get(at - 1).north()) * place.northward(),
                        (points.get(at).east() - points.get(at - 1).east()) * place.eastward());
            }
            return length;
        }

        /** How much ground its outline takes up, in square metres, at {@code place}: nothing, for a line. */
        public double area(final Place place) {
            double twice = 0;
            for (int at = 0; lies == Lies.STANDING && at < points.size(); at++) {
                final At here = points.get(at);
                final At next = points.get((at + 1) % points.size());
                twice += here.east() * place.eastward() * next.north() * place.northward() - next.east() * place
                        .eastward() * here.north() * place.northward();
            }
            return Math.abs(twice) / 2;
        }
    }

    private static final String TYPE = "\"type\"";
    private static final String LAT = "\"lat\"";
    /** How a letter said by its number begins, and how many figures the number has. */
    private static final String NUMBERED = "\\u";
    private static final int FIGURES = 4;

    private final Place place;
    private final Path cache = Path.of(System.getProperty("waters.cache", Path.of(System.getProperty("user.home"),
            ".innocent-melons", "waters", "osm-water").toString()));

    public MappedWaters(final Place place) {
        this.place = place;
    }

    /** The file this place's waters are kept in: named by its corners, to a thousandth of a degree. */
    public Path file() {
        return cache.resolve(String.format(Locale.ROOT, "water_%.3f_%.3f_%.3f_%.3f.json", south(), west(), north(),
                east()));
    }

    double south() {
        return place.north(-place.deep() / 2);
    }

    double north() {
        return place.north(place.deep() / 2);
    }

    double west() {
        return place.east(-place.wide() / 2);
    }

    double east() {
        return place.east(place.wide() / 2);
    }

    /** Whether the file is there. */
    public boolean had() {
        return Files.isRegularFile(file());
    }

    /** Every water the file holds; none, where there is no file. */
    public List<Water> all() {
        if (!had()) {
            return List.of();
        }
        try {
            return read(Files.readString(file(), StandardCharsets.UTF_8));
        } catch (final IOException failed) {
            throw new IllegalStateException("the waters' file could not be read: " + file(), failed);
        }
    }

    /**
     * The waters in what the map answered: one to each way or relation that says it is water, read by its own words
     * and not as a whole. A relation's outline is its first outer way's, a draft's reading: an island in a lake is
     * not taken out.
     */
    List<Water> read(final String answered) {
        final List<Water> all = new ArrayList<>();
        for (final String thing : things(answered)) {
            final Optional<String> running = said(thing, "waterway");
            final boolean standing = said(thing, "natural").filter("water"::equals).isPresent();
            final List<At> points = points(thing);
            if ((standing || running.isPresent()) && points.size() >= 2) {
                all.add(new Water(standing ? Lies.STANDING : Lies.RUNNING, standing ? said(thing, "water").orElse("")
                        : running.get(), said(thing, "name").map(this::unescaped).orElse(""), points));
            }
        }
        return all;
    }

    /** What is said of each way and each relation, from its number on to where the next one's begins. */
    private List<String> things(final String answered) {
        final List<String> things = new ArrayList<>();
        int began = -1;
        for (int at = answered.indexOf(TYPE); at >= 0; at = answered.indexOf(TYPE, at + 1)) {
            final Reading here = new Reading(answered, at);
            final String sort = here.passes(TYPE, ":") ? here.quoted().orElse("") : "";
            if (("way".equals(sort) || "relation".equals(sort)) && here.passes(",", "\"id\"")) {
                if (began >= 0) {
                    things.add(answered.substring(began, at));
                }
                began = here.at();
            }
        }
        if (began >= 0) {
            things.add(answered.substring(began));
        }
        return things;
    }

    /** The points of a thing's first run of them: a way's own, or a relation's first member's. */
    private List<At> points(final String thing) {
        final int from = thing.indexOf("\"geometry\"");
        if (from < 0) {
            return List.of();
        }
        final int to = thing.indexOf(']', from);
        final String run = thing.substring(from, to < 0 ? thing.length() : to);
        final List<At> points = new ArrayList<>();
        for (int at = run.indexOf(LAT); at >= 0; at = run.indexOf(LAT, at + 1)) {
            final Reading here = new Reading(run, at);
            final Optional<String> north = here.passes(LAT, ":") ? here.number() : Optional.empty();
            final Optional<String> east = north.isPresent() && here.passes(",", "\"lon\"", ":") ? here.number()
                    : Optional.empty();
            if (east.isPresent()) {
                points.add(new At(Double.parseDouble(north.get()), Double.parseDouble(east.get())));
            }
        }
        return points;
    }

    /** What a thing's tags say under {@code key}, between quotes. */
    private Optional<String> said(final String thing, final String key) {
        final String quoted = "\"" + key + "\"";
        for (int at = thing.indexOf(quoted); at >= 0; at = thing.indexOf(quoted, at + 1)) {
            final Reading here = new Reading(thing, at);
            final Optional<String> said = here.passes(quoted, ":") ? here.quoted() : Optional.empty();
            if (said.isPresent()) {
                return said;
            }
        }
        return Optional.empty();
    }

    /** What is written with the escapes of a quoted text taken out: a letter said by its number, as the letter. */
    private String unescaped(final String quoted) {
        final StringBuilder plain = new StringBuilder();
        int at = 0;
        while (at < quoted.length()) {
            final int figures = at + NUMBERED.length();
            if (quoted.startsWith(NUMBERED, at) && numbered(quoted, figures)) {
                plain.append((char) HexFormat.fromHexDigits(quoted, figures, figures + FIGURES));
                at = figures + FIGURES;
            } else {
                plain.append(quoted.charAt(at));
                at++;
            }
        }
        return plain.toString();
    }

    /** Whether the whole number of a letter is at {@code from}. */
    private boolean numbered(final String quoted, final int from) {
        return from + FIGURES <= quoted.length() && quoted.substring(from, from + FIGURES).chars().allMatch(
                HexFormat::isHexDigit);
    }
}
