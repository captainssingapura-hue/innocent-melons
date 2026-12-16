package melons.innocent.singapore.roads;

import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The expressways kept with their heights are those there are, all of each, and lie where they lie level: so text left
 * behind by a change to the others is found out. They are written as they are read.
 */
class RaisedTest {

    private final Standards standards = new Standards(List.of(new CommonStandard()));
    private final Expressways expressways = new Expressways();
    private final Layout whole = new Layout(expressways.network(), standards);
    private final Network level = new Entire(List.of("CTE")).of(expressways, whole);
    private final RoadText text = new RoadText();
    private final Network raised = text.raised();

    @Test
    void theSameRoadsWhereTheyLieLevel() {
        assertEquals(level.roads().stream().map(Road::name).toList(), raised.roads().stream().map(Road::name)
                .toList());
        assertEquals(level.forks(), raised.forks());
        final Layout high = new Layout(raised, standards);
        for (final Alignment line : high.lines().values()) {
            final Alignment flat = whole.lines().get(line.road().road().name());
            assertEquals(flat.end().x(), line.end().x(), 5, line.road().road().name());
            assertEquals(flat.end().z(), line.end().z(), 5, line.road().road().name());
        }
        assertTrue(high.lines().get("CTE 1").at(1_250_000).up() < -1_000, "not under the ground in its tunnel");
    }

    @Test
    void everySlipRoadOfItAndNoWayThroughAJunction() {
        final List<String> names = level.roads().stream().map(Road::name).toList();
        assertTrue(names.containsAll(List.of("CTE 1", "CTE 2", "PIE 1", "AYE 2", "SLE 1")));
        assertFalse(names.stream().anyMatch(name -> name.startsWith("KPE") || name.startsWith("MCE")));
        assertEquals(71, names.stream().filter(name -> name.startsWith("slip ")).count());
        assertThrows(IllegalArgumentException.class, () -> new Entire(List.of("XYZ")).of(expressways, whole));
    }

    @Test
    void writtenAsTheyAreRead() {
        assertEquals(text.written(raised), text.written(text.raised(text.written(raised))));
    }
}
