package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Strip;

import java.util.ArrayList;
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
        final Reading reading = new Reading("an earthwork");
        Optional<String> name = Optional.empty();
        final List<Part> supports = new ArrayList<>();
        final List<Spot> across = new ArrayList<>();
        final List<Spot> over = new ArrayList<>();
        final List<Sides.At> left = new ArrayList<>();
        final List<Sides.At> right = new ArrayList<>();
        Optional<Double> deep = Optional.empty();
        for (final Said line : reading.lines(text)) {
            switch (line.word()) {
                case "earthwork" -> name = reading.once(name, line, line.rest());
                case "supports" -> supports.add(line.part());
                case "across" -> {
                    across.add(spot(line));
                    over.add(spot(line));
                }
                case "left" -> left.add(new Sides.At(line.number(), line.side(), line.side()));
                case "right" -> right.add(new Sides.At(line.number(), line.side(), line.side()));
                case "deep" -> deep = reading.once(deep, line, line.number());
                default -> throw reading.refused(line);
            }
            line.ended();
        }
        return new Earthwork(reading.had(name, "its name"), supports, across.isEmpty() ? Optional.empty()
                : Optional.of(new Strip(across, over)), new Sides(left), new Sides(right), reading.had(deep,
                        "how deep it is"));
    }

    /** A place said east, north and up. */
    private Spot spot(final Said line) {
        final double east = line.number();
        final double north = line.number();
        return new Spot(east * METRE, line.number() * METRE, north * METRE);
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
