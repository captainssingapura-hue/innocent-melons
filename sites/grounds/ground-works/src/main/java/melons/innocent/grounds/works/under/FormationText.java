package melons.innocent.grounds.works.under;

import java.util.Locale;
import java.util.Optional;

/**
 * A formation as it is written down, a line to each thing said of it: what it is called, as a {@code formation}; what
 * it {@code supports}; how its side goes where it is {@code dug} in and where it is {@code banked} up, so steep and so
 * far out; and how {@code deep} its earth is. In metres.
 */
public record FormationText() {

    public Formation read(final String text) {
        final Reading reading = new Reading("a formation");
        Optional<String> name = Optional.empty();
        Optional<String> supports = Optional.empty();
        Optional<Sides.Side> dug = Optional.empty();
        Optional<Sides.Side> banked = Optional.empty();
        Optional<Double> deep = Optional.empty();
        for (final Said line : reading.lines(text)) {
            switch (line.word()) {
                case "formation" -> name = reading.once(name, line, line.rest());
                case "supports" -> supports = reading.once(supports, line, line.rest());
                case "dug" -> dug = reading.once(dug, line, line.side());
                case "banked" -> banked = reading.once(banked, line, line.side());
                case "deep" -> deep = reading.once(deep, line, line.number());
                default -> throw reading.refused(line);
            }
            line.ended();
        }
        return new Formation(reading.had(name, "its name"), reading.had(supports, "what it supports"), reading.had(dug,
                "how it is dug in"), reading.had(banked, "how it is banked up"), reading.had(deep, "how deep it is"));
    }

    /** {@code work} as it is written, {@code said} of it first. */
    public String text(final Formation work, final String said) {
        return "# " + said + "\nformation " + work.name() + "\nsupports " + work.of() + "\n" + String.format(
                Locale.ROOT, "dug %.3f %.1f\nbanked %.3f %.1f\ndeep %.1f\n", work.dug().steep(), work.dug().out(), work
                        .banked().steep(), work.banked().out(), work.deep());
    }
}
