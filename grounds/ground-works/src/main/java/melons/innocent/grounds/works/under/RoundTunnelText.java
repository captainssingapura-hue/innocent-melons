package melons.innocent.grounds.works.under;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * A round tunnel as it is written down, a line to each thing said of it: what it is called, as a {@code round}; each
 * part of something that it {@code supports}; how {@code wide} it is from its middle, and how high over its surface
 * that is; how thick its {@code lining} is, and its {@code floor}; and the wall at its {@code mouth}, how high that is
 * open and how thick it is. In metres.
 */
public record RoundTunnelText() {

    /** How wide it is from its middle, and how high that is. */
    private record Wide(double wide, double middle) {
    }

    public RoundTunnel read(final String text) {
        final Reading reading = new Reading("a round tunnel");
        Optional<String> name = Optional.empty();
        final List<Part> supports = new ArrayList<>();
        Optional<Wide> wide = Optional.empty();
        Optional<Double> lining = Optional.empty();
        Optional<Double> floor = Optional.empty();
        Optional<RoundTunnel.Mouth> mouth = Optional.empty();
        for (final Said line : reading.lines(text)) {
            switch (line.word()) {
                case "round" -> name = reading.once(name, line, line.rest());
                case "supports" -> supports.add(line.part());
                case "wide" -> wide = reading.once(wide, line, new Wide(line.number(), line.number()));
                case "lining" -> lining = reading.once(lining, line, line.number());
                case "floor" -> floor = reading.once(floor, line, line.number());
                case "mouth" -> mouth = reading.once(mouth, line, new RoundTunnel.Mouth(line.number(), line.number()));
                default -> throw reading.refused(line);
            }
            line.ended();
        }
        final Wide goes = reading.had(wide, "how wide it is");
        return new RoundTunnel(reading.had(name, "its name"), supports, goes.wide(), goes.middle(), reading.had(lining,
                "its lining"), reading.had(floor, "its floor"), reading.had(mouth, "its mouth"));
    }

    /** {@code tunnel} as it is written, {@code said} of it first. */
    public String text(final RoundTunnel tunnel, final String said) {
        final StringBuilder text = new StringBuilder("# " + said + "\nround " + tunnel.name() + "\n");
        tunnel.supports().forEach(part -> text.append(String.format(Locale.ROOT, "supports %.3f %.3f %s\n", part.from(),
                part.to(), part.of())));
        return text.append(String.format(Locale.ROOT, "wide %.2f %.2f\nlining %.2f\nfloor %.2f\nmouth %.2f %.2f\n",
                tunnel.wide(), tunnel.middle(), tunnel.lining(), tunnel.floor(), tunnel.mouth().high(), tunnel.mouth()
                        .thick())).toString();
    }
}
