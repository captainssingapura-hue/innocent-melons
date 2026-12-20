package melons.innocent.grounds.works.under;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * A formation as it is written down, a line to each thing said of it: what it is called, as a {@code formation}; what
 * it {@code supports}; how its side goes where it is {@code dug} in and where it is {@code banked} up, so steep and so
 * far out; and how {@code deep} its earth is. In metres.
 */
public record FormationText() {

    private static final List<String> SAID = List.of("formation", "supports", "dug", "banked", "deep");

    public Formation read(final String text) {
        final Map<String, String> told = new HashMap<>();
        for (final String line : text.lines().filter(one -> !one.isBlank() && !one.startsWith("#")).toList()) {
            final String[] said = line.trim().split("\\s+", 2);
            if (!SAID.contains(said[0]) || told.put(said[0], said[1]) != null) {
                throw new IllegalArgumentException("not said of a formation, or said twice: " + line);
            }
        }
        return new Formation(said(told, "formation"), said(told, "supports"), side(said(told, "dug")), side(said(told,
                "banked")), Double.parseDouble(said(told, "deep")));
    }

    private String said(final Map<String, String> told, final String what) {
        return Optional.ofNullable(told.get(what)).orElseThrow(() -> new IllegalArgumentException(
                "nothing is said of what it is: " + what));
    }

    private Sides.Side side(final String said) {
        final String[] told = said.split("\\s+");
        return new Sides.Side(Double.parseDouble(told[0]), Double.parseDouble(told[1]));
    }

    /** {@code work} as it is written, {@code said} of it first. */
    public String text(final Formation work, final String said) {
        return "# " + said + "\nformation " + work.name() + "\nsupports " + work.of() + "\n" + String.format(
                Locale.ROOT, "dug %.3f %.1f\nbanked %.3f %.1f\ndeep %.1f\n", work.dug().steep(), work.dug().out(), work
                        .banked().steep(), work.banked().out(), work.deep());
    }
}
