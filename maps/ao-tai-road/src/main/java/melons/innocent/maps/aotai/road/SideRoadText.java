package melons.innocent.maps.aotai.road;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.StringTokenizer;

/**
 * A road to a lake as it is written down, a line to each thing said of it: on which winding road its {@code forks} are,
 * and how far along that the one where the slip comes back on begins and ends, and the one where the slip goes off;
 * how far round the slip off goes, its {@code hook}, and which way it heads then; how far the road {@code leaves}
 * straight from there, each {@code corner}, how far it is {@code straight} before where it {@code ends}; and each
 * {@code height} it comes to. This is the specification; what found it is not.
 */
public record SideRoadText() {

    /** What is told of it so far, as it is read. */
    private static final class Told {

        private List<Double> forks = List.of();
        private List<Double> hook = List.of();
        private double leaves;
        private double straight;
        private final List<Carriageway.Place> corners = new ArrayList<>();
        private Optional<Winding.Stand> to = Optional.empty();
        private final List<Carriageway.Height> heights = new ArrayList<>();
    }

    /** The one written in the file called {@code file} beside this, called {@code name}, its junction {@code at}. */
    public SideRoad read(final String file, final String name, final String at) {
        try (InputStream in = SideRoadText.class.getResourceAsStream(file)) {
            if (in == null) {
                throw new IllegalStateException("no road to a lake is written in " + file);
            }
            return told(new String(in.readAllBytes(), StandardCharsets.UTF_8), name, at);
        } catch (final IOException failed) {
            throw new IllegalStateException("it could not be read: " + file, failed);
        }
    }

    public SideRoad told(final String text, final String name, final String at) {
        final Told told = new Told();
        text.lines().filter(line -> !line.isBlank() && !line.startsWith("#")).forEach(line -> {
            final StringTokenizer words = new StringTokenizer(line);
            final String first = words.nextToken();
            final List<Double> said = new ArrayList<>();
            while (words.hasMoreTokens()) {
                said.add(Double.parseDouble(words.nextToken()));
            }
            told(told, first, said, line);
        });
        if (told.forks.size() != 5 || told.hook.size() != 2) {
            throw new IllegalArgumentException(name + " is said to leave by no forks, or no slip round to it");
        }
        final List<Double> forks = told.forks;
        return new SideRoad(name, at, (int) Math.round(forks.get(0)), forks.get(1), forks.get(2), forks.get(3), forks
                .get(4), told.hook.get(0), told.hook.get(1), new Winding.Leg(told.leaves, told.corners, told.straight),
                told.to.orElseThrow(), told.heights);
    }

    private void told(final Told told, final String what, final List<Double> said, final String line) {
        switch (what) {
            case "forks" -> told.forks = List.copyOf(said);
            case "hook" -> told.hook = List.copyOf(said);
            case "leaves" -> told.leaves = said.getFirst();
            case "corner" -> told.corners.add(new Carriageway.Place(said.get(0), said.get(1)));
            case "straight" -> told.straight = said.getFirst();
            case "ends" -> told.to = Optional.of(new Winding.Stand(said.get(0), said.get(1), said.get(2), said.get(3),
                    said.get(4)));
            case "height" -> told.heights.add(new Carriageway.Height(said.get(0), said.get(1)));
            default -> throw new IllegalArgumentException("not said of a road to a lake: " + line);
        }
    }

    /** {@code road} as it is written, {@code said} of it first. */
    public String text(final SideRoad road, final String said) {
        final StringBuilder text = new StringBuilder("# " + said + "\n");
        text.append(String.format(Locale.ROOT, "forks %d %.1f %.1f %.1f %.1f\n", road.winding(), road.on(), road
                .onTo(), road.off(), road.offTo()));
        text.append(String.format(Locale.ROOT, "hook %.1f %.3f\n", road.round(), road.heads()));
        text.append(String.format(Locale.ROOT, "leaves %.1f\n", road.leg().after()));
        road.leg().corners().forEach(corner -> text.append(String.format(Locale.ROOT, "corner %.1f %.1f\n", corner
                .x(), corner.z())));
        text.append(String.format(Locale.ROOT, "straight %.1f\n", road.leg().before()));
        final Winding.Stand to = road.to();
        text.append(String.format(Locale.ROOT, "ends %.3f %.3f %.4f %.3f %.3f\n", to.x(), to.z(), to.way(), to.up(),
                to.rises()));
        road.heights().forEach(height -> text.append(String.format(Locale.ROOT, "height %.1f %.2f\n", height.along(),
                height.up())));
        return text.toString();
    }
}
