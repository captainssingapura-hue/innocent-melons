package melons.innocent.grounds.works.under;

import java.util.ArrayList;
import java.util.List;

/** Groundworks of any kind as they are written down, one after another: which kind is the first thing said of each. */
public record SupportingText() {

    /** How each kind begins. */
    private static final List<String> KINDS = List.of("earthwork ", "formation ", "bridge ", "box ", "round ",
            "tower ");

    /** All that are written in {@code text}, each beginning where its kind and its name are said. */
    public List<Supporting> all(final String text) {
        final List<StringBuilder> each = new ArrayList<>();
        text.lines().filter(line -> !line.isBlank() && !line.startsWith("#")).forEach(line -> {
            if (KINDS.stream().anyMatch(line::startsWith)) {
                each.add(new StringBuilder());
            }
            if (each.isEmpty()) {
                throw new IllegalArgumentException("said of no groundwork: " + line);
            }
            each.getLast().append(line).append('\n');
        });
        return each.stream().map(StringBuilder::toString).map(this::read).toList();
    }

    public Supporting read(final String text) {
        final String first = text.lines().filter(line -> !line.isBlank() && !line.startsWith("#")).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("nothing is written")).trim();
        if (first.startsWith("formation ")) {
            return new FormationText().read(text);
        }
        if (first.startsWith("box ")) {
            return new BoxTunnelText().read(text);
        }
        if (first.startsWith("round ")) {
            return new RoundTunnelText().read(text);
        }
        if (first.startsWith("tower ")) {
            return new SpiralTowerText().read(text);
        }
        return first.startsWith("bridge ") ? new BridgeText().read(text) : new EarthworkText().read(text);
    }

    /** {@code work} as it is written, {@code said} of it first. */
    public String text(final Supporting work, final String said) {
        return switch (work) {
            case Earthwork earthwork -> new EarthworkText().text(earthwork, said);
            case Formation formation -> new FormationText().text(formation, said);
            case Bridge bridge -> new BridgeText().text(bridge, said);
            case BoxTunnel box -> new BoxTunnelText().text(box, said);
            case RoundTunnel round -> new RoundTunnelText().text(round, said);
            case SpiralTower tower -> new SpiralTowerText().text(tower, said);
        };
    }
}
