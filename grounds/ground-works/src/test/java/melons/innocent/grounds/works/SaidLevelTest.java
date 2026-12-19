package melons.innocent.grounds.works;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A building may be asked to stand at a level said, in place of the mean of the land under it: its foot is there,
 * its groundwork reaches down from there to the solid layer, and its piers are proved to as before; and asked so
 * again with its groundwork filled otherwise, it keeps the level.
 */
class SaidLevelTest {

    @Test
    void aBuildingAskedToStandAtALevelStandsThereOnAGroundworkThatStillReachesTheSolidLayer() {
        final Rim rim = new Rim();
        final Sited.Asked usual = rim.asked();
        final double mean = new Sited(rim.natural(), rim.tower(), List.of(usual)).plots().getFirst().site().foot();
        final double said = mean + 300;
        final Sited raised = new Sited(rim.natural(), rim.tower(), List.of(new Sited.Asked(usual.building(),
                usual.said(), usual.across(), usual.along(), usual.filled(), OptionalDouble.of(said))));
        final Sited.Plot plot = raised.plots().getFirst();
        assertEquals(said, plot.site().foot(), 1e-9);
        assertEquals(List.of(), new Borne(raised.bears(plot), raised.anchors(plot), raised.relief(), plot.site())
                .problems());
        assertTrue(raised.block(plot).least().up() < -300, "down past where it would have stood");
        final Sited earth = new Sited(rim.natural(), rim.tower(), List.of(new Sited.Asked(usual.building(),
                usual.said(), usual.across(), usual.along(), Optional.of(new Filled.Earth(20, 150)), OptionalDouble.of(
                        said))));
        assertEquals(said, earth.plots().getFirst().site().foot(), 1e-9, "the level as said, filled otherwise");
    }
}
