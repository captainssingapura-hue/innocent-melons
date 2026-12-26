package melons.innocent.grounds.works.under;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * A bridge as it is written down, a line to each thing said of it: what it is called, as a {@code bridge}; each part of
 * something that it {@code supports}; how thick its {@code slab} is; how wide its {@code girder}, and how {@code deep},
 * at each place so far along; each {@code pier}, how far along it, how wide and thick its head, how far down, and how
 * far its sides go out for each metre down; and how the land is dug where it {@code clears} that, so steep and so far
 * out. In metres.
 */
public record BridgeText() {

    public Bridge read(final String text) {
        final Reading reading = new Reading("a bridge");
        Optional<String> name = Optional.empty();
        final List<Part> supports = new ArrayList<>();
        Optional<Double> slab = Optional.empty();
        Optional<Double> girder = Optional.empty();
        final List<Bridge.Deep> deeps = new ArrayList<>();
        final List<Bridge.Pier> piers = new ArrayList<>();
        Optional<Sides.Side> clears = Optional.empty();
        for (final Said line : reading.lines(text)) {
            switch (line.word()) {
                case "bridge" -> name = reading.once(name, line, line.rest());
                case "supports" -> supports.add(line.part());
                case "slab" -> slab = reading.once(slab, line, line.number());
                case "girder" -> girder = reading.once(girder, line, line.number());
                case "deep" -> deeps.add(new Bridge.Deep(line.number(), line.number()));
                case "pier" -> piers.add(new Bridge.Pier(line.number(), line.number(), line.number(), line.number(),
                        line.number()));
                case "clears" -> clears = reading.once(clears, line, line.side());
                default -> throw reading.refused(line);
            }
            line.ended();
        }
        return new Bridge(reading.had(name, "its name"), supports, reading.had(slab, "its slab"), new Bridge.Girder(
                reading.had(girder, "its girder"), deeps), piers, reading.had(clears, "how it clears the land"));
    }

    /** {@code bridge} as it is written, {@code said} of it first. */
    public String text(final Bridge bridge, final String said) {
        final StringBuilder text = new StringBuilder("# " + said + "\nbridge " + bridge.name() + "\n");
        bridge.supports().forEach(part -> text.append(String.format(Locale.ROOT, "supports %.3f %.3f %s\n", part.from(),
                part.to(), part.of())));
        text.append(String.format(Locale.ROOT, "slab %.2f\ngirder %.2f\n", bridge.slab(), bridge.girder().wide()));
        bridge.girder().deeps().forEach(deep -> text.append(String.format(Locale.ROOT, "deep %.2f  %.2f\n", deep
                .along(), deep.deep())));
        bridge.piers().forEach(pier -> text.append(String.format(Locale.ROOT, "pier %.1f  %.2f %.2f  %.1f  %.4f\n", pier
                .along(), pier.wide(), pier.thick(), pier.down(), pier.spread())));
        return text.append(String.format(Locale.ROOT, "clears %.3f %.1f\n", bridge.clears().steep(), bridge.clears()
                .out())).toString();
    }
}
