package melons.innocent.grounds.works.under;

import java.util.ArrayList;
import java.util.Arrays;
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
        Optional<String> name = Optional.empty();
        final List<Part> supports = new ArrayList<>();
        Optional<Double> slab = Optional.empty();
        Optional<Double> girder = Optional.empty();
        final List<Bridge.Deep> deeps = new ArrayList<>();
        final List<Bridge.Pier> piers = new ArrayList<>();
        Optional<Sides.Side> clears = Optional.empty();
        for (final String line : text.lines().filter(one -> !one.isBlank() && !one.startsWith("#")).toList()) {
            final String[] said = line.trim().split("\\s+", 2);
            switch (said[0]) {
                case "bridge" -> name = Optional.of(said[1]);
                case "supports" -> {
                    final String[] part = said[1].split("\\s+", 3);
                    supports.add(new Part(part[2], Double.parseDouble(part[0]), Double.parseDouble(part[1])));
                }
                case "slab" -> slab = Optional.of(told(said[1], 1)[0]);
                case "girder" -> girder = Optional.of(told(said[1], 1)[0]);
                case "deep" -> deeps.add(new Bridge.Deep(told(said[1], 2)[0], told(said[1], 2)[1]));
                case "pier" -> {
                    final double[] told = told(said[1], 5);
                    piers.add(new Bridge.Pier(told[0], told[1], told[2], told[3], told[4]));
                }
                case "clears" -> clears = Optional.of(new Sides.Side(told(said[1], 2)[0], told(said[1], 2)[1]));
                default -> throw new IllegalArgumentException("not said of a bridge: " + line);
            }
        }
        return new Bridge(name.orElseThrow(), supports, slab.orElseThrow(), new Bridge.Girder(girder.orElseThrow(),
                deeps), piers, clears.orElseThrow());
    }

    private double[] told(final String said, final int many) {
        final double[] told = Arrays.stream(said.split("\\s+")).mapToDouble(Double::parseDouble).toArray();
        if (told.length != many) {
            throw new IllegalArgumentException(many + " numbers, and not: " + said);
        }
        return told;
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
