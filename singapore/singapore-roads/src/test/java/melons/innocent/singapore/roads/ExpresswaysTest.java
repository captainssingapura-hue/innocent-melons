package melons.innocent.singapore.roads;

import melons.innocent.road.design.Forked;
import melons.innocent.road.design.Layout;
import melons.innocent.road.mapping.Likeness;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Network;
import melons.innocent.road.standard.Standards;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Singapore's expressways as specifications: a network nothing is wrong with and every road of which has a standard;
 * every expressway there, as long as it is; each road laid out from what it says and nothing else, its
 * lanes agreeing with those it leaves and joins, and near the real one; and the text they are kept as
 * read and written again the same.
 */
@Tag("slow")
class ExpresswaysTest {

    private static final double KILOMETRE = 100_000;

    private final Expressways expressways = new Expressways();
    private final Network network = expressways.network();
    private final Standards standards = new SingaporeDefaults().standards();
    private final Likeness likeness = new Likeness();
    private final Layout layout = new Layout(network, standards);

    @Test
    void nothingWrongWithThemAsANetworkAndEachOfAClassThereIsAStandardFor() {
        assertEquals(List.of(), network.problems());
        assertEquals(List.of(), standards.problems(network));
        assertEquals(expressways.roads().size() + expressways.forks().size(), network.order().orElseThrow()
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
        assertEquals(323.3, main / KILOMETRE, 2);
    }

    @Test
    void eachNearTheRealOneAllAlongIt() {
        final List<Double> misses = expressways.roads().parallelStream().flatMap(road -> likeness.misses(road,
                layout.lines().get(road.road().name())).stream()).sorted().toList();
        assertTrue(misses.get(misses.size() / 2) < 60, "at the middle " + misses.get(misses.size() / 2));
        assertTrue(misses.get(misses.size() * 95 / 100) < 250, "at 95 " + misses.get(misses.size() * 95 / 100));
    }

    @Test
    void everyRoadLaidOutFromWhatTheySayAloneAndTheForksLanesAgreeing() {
        assertEquals(expressways.roads().size(), layout.lines().size());
        // one of them does not: two roads join the KJE at once, where the map has a lane end for neither
        final List<Fork> wrong = expressways.forks().stream().filter(fork -> {
            final Forked forked = layout.forked(fork).orElseThrow();
            return forked.shared() < 0 || forked.shared() > forked.lanes();
        }).toList();
        assertTrue(wrong.size() <= 1, wrong.toString());
        final List<Double> off = layout.joined().stream().map(Layout.Joined::off).sorted().toList();
        assertTrue(off.get(off.size() / 2) < 2, "at the middle " + off.get(off.size() / 2));
        assertTrue(off.get(off.size() * 9 / 10) < 400, "at 90 " + off.get(off.size() * 9 / 10));
    }

    @Test
    void readAndWrittenAgainTheSame() {
        final RoadText text = new RoadText();
        final List<String> written = text.written(expressways);
        assertEquals(written, text.written(text.read(written)));
    }
}
