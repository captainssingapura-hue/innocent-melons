package melons.innocent.frame.existences;

import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What a ladder frame is broken down into: nothing wrong with the tree, every node with its meaning; forty
 * kinds in six groups, a pickup's rail in three pieces and a truck's in one.
 */
class FramePartsTest {

    private final Taxonomy tree = new FrameParts().tree();

    @Test
    void nothingWrongWithTheTreeEveryNodeWithItsMeaning() {
        assertEquals(List.of(), tree.problems());
        assertEquals(40, tree.leaves().size());
        assertEquals(47, tree.nodes().size(), "the root, six groups and their kinds");
    }

    @Test
    void aPickupsRailInThreePiecesATrucksInOne() {
        assertEquals(List.of(new FrameParts.FrontRail(), new FrameParts.MiddleRail(), new FrameParts.RearRail(),
                new FrameParts.ChannelRail()),
                tree.under(new FrameParts.Rails()));
    }
}
