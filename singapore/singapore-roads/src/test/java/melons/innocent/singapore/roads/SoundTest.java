package melons.innocent.singapore.roads;

import melons.innocent.road.design.Checks;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Finding;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.Network;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What is wrong between the expressways as their spec has them is known, and grows no longer: {@code known-faults.txt}
 * says each, and how bad. One that is put right is to be taken off it, and one that is new, or worse than it was, is to
 * be put right. When nothing is on it, nothing that builds the roads need put anything right.
 */
class SoundTest {

    private static final double METRE = 100;
    /** How much worse something may come out than is known, in metres, and be the same. */
    private static final double SAME = 0.1;
    private static final Set<Finding.Kind> BETWEEN = Set.of(Finding.Kind.ASTRAY, Finding.Kind.LANES);

    private final Standards standards = new Standards(List.of(new CommonStandard()));

    @Test
    void nothingWrongThatIsNotKnown() throws IOException {
        final Map<String, Double> known = known();
        final List<String> wrong = new ArrayList<>();
        final Map<String, Double> found = found(new RoadText().raised());
        found.forEach((what, by) -> {
            if (!known.containsKey(what)) {
                wrong.add("new: " + what + String.format(Locale.ROOT, "\t%.1f", by));
            } else if (by > known.get(what) + SAME) {
                wrong.add(String.format(Locale.ROOT, "worse: %s, %.1f, and was %.1f", what, by, known.get(what)));
            }
        });
        known.keySet().stream().filter(what -> !found.containsKey(what)).forEach(what ->
                wrong.add("put right, and to be taken off the list: " + what));
        assertEquals("", String.join("\n", wrong));
    }

    /** Each thing wrong, by what it is and whose, the second and third between the same two numbered; and how bad. */
    private Map<String, Double> found(final Network network) {
        final Map<String, Double> found = new TreeMap<>();
        Stream.concat(new Soundness(standards).faults(network).stream().map(fault -> Map.entry(fault.kind() + "\t"
                + fault.road() + "\t" + fault.other(), bad(fault))), new Checks(standards).findings(network).stream()
                .filter(finding -> BETWEEN.contains(finding.kind())).map(finding -> Map.entry(finding.kind() + "\t"
                        + finding.road() + "\t-", finding.kind() == Finding.Kind.LANES ? finding.worst()
                        : finding.worst() / METRE))).forEach(one -> {
                            int number = 1;
                            while (found.containsKey(one.getKey() + "\t" + number)) {
                                number++;
                            }
                            found.put(one.getKey() + "\t" + number, one.getValue());
                        });
        return found;
    }

    /** How bad it is, in metres: what is wanting of the room there should be, or more than may be. */
    private double bad(final Fault fault) {
        return Math.abs(fault.allowed() - fault.worst()) / METRE;
    }

    private Map<String, Double> known() throws IOException {
        final Map<String, Double> known = new TreeMap<>();
        try (InputStream text = SoundTest.class.getResourceAsStream("known-faults.txt")) {
            new String(text.readAllBytes(), StandardCharsets.UTF_8).lines().filter(line -> !line.startsWith("#")
                    && !line.isBlank()).forEach(line -> known.put(line.substring(0, line.lastIndexOf('\t')),
                            Double.parseDouble(line.substring(line.lastIndexOf('\t') + 1))));
        }
        return known;
    }
}
