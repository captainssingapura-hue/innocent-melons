package melons.innocent.singapore.roads;

import melons.innocent.road.design.Checks;
import melons.innocent.road.design.Fault;
import melons.innocent.road.design.Finding;
import melons.innocent.road.design.Soundness;
import melons.innocent.road.spec.Network;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Nothing is wrong between the expressways as their spec has them: what builds them has nothing to decide and nothing
 * to put right, and refuses them if it had.
 */
class SoundTest {

    private static final Set<Finding.Kind> BETWEEN = Set.of(Finding.Kind.ASTRAY, Finding.Kind.LANES);

    private final Standards standards = new Standards(List.of(new CommonStandard()));

    @Test
    void nothingWrongBetweenThem() {
        final Network network = new RoadText().raised();
        assertEquals("", String.join("\n", Stream.concat(new Soundness(standards).faults(network).stream()
                .map(Fault::said), new Checks(standards).findings(network).stream().filter(finding -> BETWEEN.contains(
                finding.kind())).map(Finding::toString)).toList()));
    }
}
