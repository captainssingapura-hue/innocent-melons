package melons.innocent.grounds.works.under;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * A round tunnel as it is written down, a line to each thing said of it: what it is called, as a {@code round}; each
 * part of something that it {@code supports}; how {@code wide} it is from its middle, and how high over its surface
 * that is; how thick its {@code lining} is, and its {@code floor}; and the wall at its {@code mouth}, how high that is
 * open and how thick it is. In metres.
 */
public record RoundTunnelText() {

    public RoundTunnel read(final String text) {
        String name = "";
        final List<Part> supports = new ArrayList<>();
        final Map<String, double[]> said = new HashMap<>();
        for (final String line : text.lines().filter(one -> !one.isBlank() && !one.startsWith("#")).toList()) {
            final String[] words = line.trim().split("\\s+", 2);
            switch (words[0]) {
                case "round" -> name = words[1];
                case "supports" -> {
                    final String[] part = words[1].split("\\s+", 3);
                    supports.add(new Part(part[2], Double.parseDouble(part[0]), Double.parseDouble(part[1])));
                }
                case "wide", "lining", "floor", "mouth" -> said.put(words[0], Arrays.stream(words[1].split("\\s+"))
                        .mapToDouble(Double::parseDouble).toArray());
                default -> throw new IllegalArgumentException("not said of a round tunnel: " + line);
            }
        }
        return new RoundTunnel(name, supports, told(said, "wide", 0), told(said, "wide", 1), told(said, "lining", 0),
                told(said, "floor", 0), new RoundTunnel.Mouth(told(said, "mouth", 0), told(said, "mouth", 1)));
    }

    private double told(final Map<String, double[]> said, final String what, final int which) {
        if (!said.containsKey(what) || said.get(what).length <= which) {
            throw new IllegalArgumentException("not said of a round tunnel: its " + what);
        }
        return said.get(what)[which];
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
