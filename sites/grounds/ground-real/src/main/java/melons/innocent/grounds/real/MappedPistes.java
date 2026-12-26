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
 * The ski runs and lifts of a place as OpenStreetMap has them: read from a file kept outside the repository, in
 * {@code ~/.innocent-melons/pistes/osm-pistes} unless {@code -Dpistes.cache=} says another folder, which
 * {@link PistesFetch} fills. A run is the line the map has drawn down its middle, with the name and the grade the map
 * gives it; a lift is its cable's line; a station is the outline of its building. The map says where they are and not
 * how wide a run is nor how high anything stands. Its data is its contributors', under the Open Database Licence;
 * nothing of it is in the repository.
 */
public final class MappedPistes {

    /** What a thing of the map is: a run skied down, a lift's cable, or a lift's station. */
    public enum Sort { RUN, LIFT, STATION }

    /**
     * A thing of the map.
     *
     * @param sort   what it is
     * @param kind   what the map calls it: a run's grade (novice, easy, intermediate, advanced, expert), a lift's
     *               kind (gondola, chair_lift, magic_carpet); nothing where it does not say
     * @param name   its name as the map writes it; nothing where it has none
     * @param points its line from end to end, or a station's outline going round
     */
    public record Mapped(Sort sort, String kind, String name, List<MappedWaters.At> points) {

        public Mapped {
            points = List.copyOf(points);
        }

        /** The middle of the box round it. */
        public MappedWaters.At middle() {
            return new MappedWaters.At((points.stream().mapToDouble(MappedWaters.At::north).min().orElse(0) + points
                    .stream().mapToDouble(MappedWaters.At::north).max().orElse(0)) / 2, (points.stream().mapToDouble(
                            MappedWaters.At::east).min().orElse(0) + points.stream().mapToDouble(
                                    MappedWaters.At::east).max().orElse(0)) / 2);
        }

        /** How long its line is, in metres, at {@code place}. */
        public double length(final Place place) {
            double length = 0;
            for (int at = 1; at < points.size(); at++) {
                length += Math.hypot((points.get(at).north() - points.get(at - 1).north()) * place.northward(),
                        (points.get(at).east() - points.get(at - 1).east()) * place.eastward());
            }
            return length;
        }
    }

    private final Place place;
    private final Path cache = Path.of(System.getProperty("pistes.cache", Path.of(System.getProperty("user.home"),
            ".innocent-melons", "pistes", "osm-pistes").toString()));

    public MappedPistes(final Place place) {
        this.place = place;
    }

    /** The file this place's runs and lifts are kept in: named by its corners, to a thousandth of a degree. */
    public Path file() {
        return cache.resolve(String.format(Locale.ROOT, "pistes_%.3f_%.3f_%.3f_%.3f.json", south(), west(), north(),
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

    /** Every run, lift and station the file holds whose middle is within the place; none, where there is no file. */
    public List<Mapped> all() {
        if (!had()) {
            return List.of();
        }
        try {
            return read(Files.readString(file(), StandardCharsets.UTF_8)).stream().filter(mapped -> mapped.middle()
                    .north() >= south() && mapped.middle().north() <= north() && mapped.middle().east() >= west()
                    && mapped.middle().east() <= east()).toList();
        } catch (final IOException failed) {
            throw new IllegalStateException("the runs' file could not be read: " + file(), failed);
        }
    }

    /** Those of one sort. */
    public List<Mapped> of(final Sort sort) {
        return all().stream().filter(mapped -> mapped.sort() == sort).toList();
    }

    /** What the map answered, each way that says it is a run or part of a lift. */
    List<Mapped> read(final String answered) {
        final Answered map = new Answered(answered);
        final List<Mapped> all = new ArrayList<>();
        for (final String thing : map.things()) {
            final Optional<String> run = map.said(thing, "piste:type");
            final Optional<String> lift = map.said(thing, "aerialway");
            final List<MappedWaters.At> points = map.points(thing);
            final String name = map.said(thing, "name").map(map::unescaped).orElse("");
            if (points.size() < 2) {
                continue;
            }
            if (lift.isPresent()) {
                all.add(new Mapped("station".equals(lift.get()) ? Sort.STATION : Sort.LIFT, lift.get(), name,
                        points));
            } else if (run.isPresent()) {
                all.add(new Mapped(Sort.RUN, map.said(thing, "piste:difficulty").orElse(""), name, points));
            }
        }
        return all;
    }
}
