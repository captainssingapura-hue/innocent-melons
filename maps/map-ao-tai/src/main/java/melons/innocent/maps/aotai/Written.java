package melons.innocent.maps.aotai;

import melons.innocent.grounds.real.Names;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The peaks of a place by their names as they are written there, in whatever letters: from what OpenStreetMap answered
 * for the place, the same the signs over the peaks are named from, which have only Latin letters to write with.
 *
 * @param answered what it answered
 */
record Written(String answered) {

    private static final Pattern NODE = Pattern.compile("\"type\"\\s*:\\s*\"node\"");

    /** The peaks that have a name. */
    List<Names.Peak> peaks() {
        final List<Names.Peak> all = new ArrayList<>();
        final String[] nodes = NODE.split(answered);
        for (int node = 1; node < nodes.length; node++) {
            final Optional<String> north = number(nodes[node], "lat");
            final Optional<String> east = number(nodes[node], "lon");
            final Optional<String> name = quoted(nodes[node], "name").filter(one -> !one.isBlank());
            if (north.isPresent() && east.isPresent() && name.isPresent()) {
                all.add(new Names.Peak(Double.parseDouble(north.get()), Double.parseDouble(east.get()), name.get(),
                        quoted(nodes[node], "ele").filter(said -> said.matches("-?[0-9]+(\\.[0-9]+)?")).map(said ->
                        OptionalDouble.of(Double.parseDouble(said))).orElse(OptionalDouble.empty())));
            }
        }
        return all;
    }

    private Optional<String> number(final String node, final String key) {
        return found(node, "\"" + key + "\"\\s*:\\s*(-?[0-9.]+)");
    }

    private Optional<String> quoted(final String node, final String key) {
        return found(node, "\"" + key + "\"\\s*:\\s*\"([^\"\\\\]*)\"");
    }

    private Optional<String> found(final String node, final String said) {
        final Matcher matcher = Pattern.compile(said).matcher(node);
        return matcher.find() ? Optional.of(matcher.group(1)) : Optional.empty();
    }
}
