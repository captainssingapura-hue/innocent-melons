package melons.innocent.grounds.works.earth;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Strip;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * An earthwork as it is written down, a line to each thing said of it: what it is called, as an {@code earthwork}; each
 * part of something that it {@code supports}, from where to where and of what; its surface {@code across} from left to
 * right at each place along it, if that is stated; how it goes on the {@code left} and on the {@code right} at places
 * along it, dug so steep and so far out, and banked; and how {@code deep} its earth is. In metres.
 */
public record EarthworkText() {

    private static final double METRE = 100;

    public Earthwork read(final String text) {
        Optional<String> name = Optional.empty();
        final List<Earthwork.Part> supports = new ArrayList<>();
        final List<double[]> across = new ArrayList<>();
        final List<Sides.At> left = new ArrayList<>();
        final List<Sides.At> right = new ArrayList<>();
        Optional<Double> deep = Optional.empty();
        for (final String line : text.lines().filter(one -> !one.isBlank() && !one.startsWith("#")).toList()) {
            final String[] said = line.trim().split("\\s+", 2);
            switch (said[0]) {
                case "earthwork" -> name = Optional.of(said[1]);
                case "supports" -> {
                    final String[] part = said[1].split("\\s+", 3);
                    supports.add(new Earthwork.Part(part[2], Double.parseDouble(part[0]), Double.parseDouble(part[1])));
                }
                case "across" -> across.add(told(said[1], 6));
                case "left" -> left.add(at(told(said[1], 5)));
                case "right" -> right.add(at(told(said[1], 5)));
                case "deep" -> deep = Optional.of(told(said[1], 1)[0]);
                default -> throw new IllegalArgumentException("not said of an earthwork: " + line);
            }
        }
        return new Earthwork(name.orElseThrow(), supports, across.isEmpty() ? Optional.empty() : Optional.of(new Strip(
                across.stream().map(one -> spot(one, 0)).toList(), across.stream().map(one -> spot(one, 3)).toList())),
                new Sides(left), new Sides(right), deep.orElseThrow());
    }

    private double[] told(final String said, final int many) {
        final double[] told = Arrays.stream(said.split("\\s+")).mapToDouble(Double::parseDouble).toArray();
        if (told.length != many) {
            throw new IllegalArgumentException(many + " numbers, and not: " + said);
        }
        return told;
    }

    /** A place said east, north and up. */
    private Spot spot(final double[] told, final int first) {
        return new Spot(told[first] * METRE, told[first + 2] * METRE, told[first + 1] * METRE);
    }

    private Sides.At at(final double[] told) {
        return new Sides.At(told[0], new Sides.Side(told[1], told[2]), new Sides.Side(told[3], told[4]));
    }

    /** {@code work} as it is written, {@code said} of it first. */
    public String text(final Earthwork work, final String said) {
        final StringBuilder text = new StringBuilder("# " + said + "\nearthwork " + work.name() + "\n");
        work.supports().forEach(part -> text.append(String.format(Locale.ROOT, "supports %.3f %.3f %s\n", part.from(),
                part.to(), part.of())));
        work.surface().ifPresent(strip -> {
            for (int k = 0; k < strip.left().size(); k++) {
                text.append("across ").append(told(strip.left().get(k))).append("  ").append(told(strip.right().get(
                        k))).append('\n');
            }
        });
        work.left().all().forEach(at -> text.append("left ").append(told(at)));
        work.right().all().forEach(at -> text.append("right ").append(told(at)));
        return text.append(String.format(Locale.ROOT, "deep %.1f\n", work.deep())).toString();
    }

    private String told(final Spot spot) {
        return String.format(Locale.ROOT, "%.3f %.3f %.3f", spot.across() / METRE, spot.along() / METRE, spot.up()
                / METRE);
    }

    private String told(final Sides.At at) {
        return String.format(Locale.ROOT, "%.1f  %.3f %.1f  %.3f %.1f\n", at.along(), at.dug().steep(), at.dug().out(),
                at.banked().steep(), at.banked().out());
    }
}
