package melons.innocent.frame.existences;

import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What a ladder frame is broken down into: nothing wrong with the tree, every node with its meaning; twenty-two kinds in
 * six groups, a rail in three pieces.
 */
class FramePartsTest {

    private final Taxonomy tree = new FrameParts().tree();

    @Test
    void nothingWrongWithTheTreeEveryNodeWithItsMeaning() {
        assertEquals(List.of(), tree.problems());
        assertEquals(22, tree.leaves().size());
        assertEquals(29, tree.nodes().size(), "the root, six groups and their kinds");
    }

    @Test
    void aRailInThreePieces() {
        assertEquals(List.of(new FrameParts.FrontRail(), new FrameParts.MiddleRail(), new FrameParts.RearRail()),
                tree.under(new FrameParts.Rails()));
    }
}
