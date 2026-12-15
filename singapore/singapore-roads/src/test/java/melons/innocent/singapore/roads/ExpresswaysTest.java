package melons.innocent.singapore.roads;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.spec.Network;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Singapore's expressways as specifications: a network nothing is wrong with and every road of which has a standard;
 * every expressway there, as long as it is; each road near the real one all along it; and the text they are kept as
 * read and written again the same.
 */
class ExpresswaysTest {

    private static final double KILOMETRE = 100_000;

    private final Expressways expressways = new Expressways();
    private final Network network = expressways.network();
    private final Standards standards = new Standards(List.of(new CommonStandard()));
    private final Likeness likeness = new Likeness(standards);

    @Test
    void nothingWrongWithThemAsANetworkAndEachOfAClassThereIsAStandardFor() {
        assertEquals(List.of(), network.problems());
        assertEquals(List.of(), standards.problems(network));
        assertEquals(expressways.roads().size() + expressways.junctions().size(), network.order().orElseThrow()
                .size());
    }

    @Test
    void everyExpresswayThereBothWaysAndAsLongAsTheyAre() {
        final Set<String> names = expressways.roads().stream().map(r -> r.road().name()).collect(Collectors.toSet());
        for (final String name : List.of("AYE", "BKE", "CTE", "ECP", "KJE", "KPE", "MCE", "PIE", "SLE", "TPE")) {
            assertTrue(names.contains(name + " 1") && names.contains(name + " 2"), name);
        }
        final double main = expressways.roads().stream().filter(r -> !r.road().name().startsWith("slip"))
                .mapToDouble(r -> r.road().length().orElseThrow()).sum();
        // 323.3 km of carriageway on the map
        assertEquals(323.3, main / KILOMETRE, 0.5);
    }

    @Test
    void eachNearTheRealOneAllAlongIt() {
        final List<Double> misses = expressways.roads().parallelStream().flatMap(road -> {
            final Alignment line = likeness.line(road, network);
            return likeness.misses(road, line).stream();
        }).sorted().toList();
        assertTrue(misses.get(misses.size() / 2) < 60, "at the middle " + misses.get(misses.size() / 2));
        assertTrue(misses.get(misses.size() * 95 / 100) < 250, "at 95 " + misses.get(misses.size() * 95 / 100));
        assertTrue(misses.getLast() < 1_500, "at most " + misses.getLast());
    }

    @Test
    void readAndWrittenAgainTheSame() {
        final RoadText text = new RoadText();
        final List<String> written = text.written(expressways);
        assertEquals(written, text.written(text.read(written)));
    }
}
