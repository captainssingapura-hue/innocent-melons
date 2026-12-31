package melons.innocent.grounds.real;

import melons.innocent.grounds.leaves.HeightGrid;
import melons.innocent.grounds.leaves.LandLeaves;
import melons.innocent.grounds.leaves.Points;
import org.junit.jupiter.api.Test;

import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** The leaves of a real place gathered from what has been fetched of it: passed over where that is not there. */
class GatheringTest {

    private final Place valley = new Valley().place();

    @Test
    void whereNobodyMeasuredTheTreesTheGroundIsAsItWasMeasured() {
        assumeTrue(new Surveyed(valley).had() && !new TreeHeights().had(valley), "the heights are not in the cache");
        final LandLeaves leaves = new Gathering(valley).leaves();
        assertFalse(leaves.trees().known());
        final HeightGrid ground = leaves.ground();
        final Points points = ground.points();
        final DoubleBinaryOperator measured = new Surveyed(valley).heights();
        for (int at = 0; at < points.count(); at += 97) {
            assertEquals(measured.applyAsDouble((points.west() + at % points.columns() * points.apart()) / 100, (points
                    .south() + at / points.columns() * points.apart()) / 100), ground.over() + ground.high().at(at)
                            / 100, 0.001);
        }
        assertEquals(valley, new Place(leaves), "it is the place that was asked for");
    }

    @Test
    void onlyWhatRunsIsRunningWater() {
        final MappedWaters map = new MappedWaters(valley);
        assumeTrue(map.had(), "the map of waters is not in the cache");
        final LandLeaves leaves = new Gathering(valley).leaves();
        assertEquals(map.all().stream().filter(water -> water.lies() == MappedWaters.Lies.RUNNING).count(), leaves
                .running().all().size());
        assertTrue(leaves.standing().lakes().isEmpty(), "how deep a lake is nobody has said");
    }
}
