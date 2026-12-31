package melons.innocent.grounds.real;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import melons.innocent.core.motion.Spot;

/**
 * The ways OpenStreetMap has in a file kept outside the repository, asked for by their numbers: for laying a path or a
 * road along what the map has as many short ways. The map's data is its contributors', under the Open Database
 * Licence.
 *
 * @param place where they are
 * @param file  what the map answered, as it was fetched
 */
public record WaysByNumber(Place place, Path file) {

    private static final double METRE = 100;
    /** How far apart two ways may be drawn that go on from one another, in centimetres: the width of a yard. */
    private static final double GAP = 1_300;
    /** Points nearer than this to one another are one, in centimetres. */
    private static final double SAME = 30;

    /** Those of {@code place} as they were fetched with its shore. */
    public WaysByNumber(final Place place, final String called) {
        this(place, Path.of(System.getProperty("user.home"), ".innocent-melons", "places", "osm-shores", called
                + ".json"));
    }

    /** Whether the file is there. */
    public boolean had() {
        return Files.isRegularFile(file);
    }

    /**
     * One line along the ways of these numbers, one after another, each gone along whichever way round goes on from
     * the one before: its points on the place's land, in centimetres and at no height.
     */
    public List<Spot> along(final List<Long> numbers) {
        final Map<Long, List<Spot>> ways = ways();
        final List<Spot> line = new ArrayList<>();
        for (final long number : numbers) {
            final List<Spot> way = Optional.ofNullable(ways.get(number)).orElseThrow(() -> new IllegalStateException(
                    "the map's file has no way " + number + ": " + file));
            final boolean back = !line.isEmpty() && line.getLast().minus(way.getLast()).length() < line.getLast().minus(
                    way.getFirst()).length();
            final List<Spot> onward = back ? way.reversed() : way;
            if (!line.isEmpty() && line.getLast().minus(onward.getFirst()).length() > GAP) {
                throw new IllegalStateException("way " + number + " does not go on from the one before it");
            }
            // one drawn from beyond where the other ends is joined where it has come back
            final boolean past = !line.isEmpty() && line.getLast().minus(onward.get(1)).length() < onward.getFirst()
                    .minus(onward.get(1)).length();
            for (final Spot spot : past ? onward.subList(1, onward.size()) : onward) {
                if (line.isEmpty() || line.getLast().minus(spot).length() > SAME) {
                    line.add(spot);
                }
            }
        }
        return line;
    }

    private Map<Long, List<Spot>> ways() {
        final Answered map = new Answered(text());
        final Map<Long, List<Spot>> ways = new HashMap<>();
        for (final String thing : map.things()) {
            final Reading here = new Reading(thing, 0);
            final Optional<String> number = here.passes(":") ? here.number() : Optional.empty();
            final List<Spot> points = map.points(thing).stream().map(this::spot).toList();
            // a relation may bear a way's number: the way is told first
            if (number.isPresent() && points.size() > 1) {
                ways.putIfAbsent(Long.parseLong(number.get()), points);
            }
        }
        return ways;
    }

    private Spot spot(final MappedWaters.At at) {
        return new Spot((at.east() - place.east()) * place.eastward() * METRE, 0, (at.north() - place.north()) * place
                .northward() * METRE);
    }

    private String text() {
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (final IOException failed) {
            throw new IllegalStateException("the ways' file could not be read: " + file, failed);
        }
    }
}
