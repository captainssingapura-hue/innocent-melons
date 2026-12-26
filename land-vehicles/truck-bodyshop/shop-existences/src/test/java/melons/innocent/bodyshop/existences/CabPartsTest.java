package melons.innocent.bodyshop.existences;

import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** What a cab is broken down into: nothing wrong with the tree, and every node with its meaning. */
class CabPartsTest {

    private final Taxonomy tree = new CabParts().tree();

    @Test
    void nothingWrongWithTheTreeEveryNodeWithItsMeaning() {
        assertEquals(List.of(), tree.problems());
        assertEquals(43, tree.leaves().size());
        assertEquals(55, tree.nodes().size(), "the root, eleven groups and their kinds");
    }

    @Test
    void sixKindsOfBarRoundADoor() {
        assertEquals(6, tree.under(new CabParts.SideFrame()).size());
    }
}
