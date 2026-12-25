package melons.innocent.frame.existences;

import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What a ladder frame is broken down into: nothing wrong with the tree, every node with its meaning; 67
 * kinds in six groups, a pickup's rail in three pieces, a truck's in one and a trailer's in two, welded.
 */
class FramePartsTest {

    private final Taxonomy tree = new FrameParts().tree();

    @Test
    void nothingWrongWithTheTreeEveryNodeWithItsMeaning() {
        assertEquals(List.of(), tree.problems());
        assertEquals(68, tree.leaves().size());
        assertEquals(75, tree.nodes().size(), "the root, six groups and their kinds");
    }

    @Test
    void aPickupsRailInThreePiecesATrucksInOneATrailersWeldedUp() {
        assertEquals(List.of(new FrameParts.FrontRail(), new FrameParts.MiddleRail(), new FrameParts.RearRail(),
                new FrameParts.ChannelRail(), new FrameParts.IBeamRail(), new FrameParts.NeckRail(),
                new FrameParts.NeckStrap(), new FrameParts.NeckJoint(), new FrameParts.RailStiffener(),
                new FrameParts.HoleStrip()),
                tree.under(new FrameParts.Rails()));
    }
}
