package melons.innocent.bodyshop.existences;

import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** What a tipping bonnet is broken down into: nothing wrong with the tree, and every node with its meaning. */
class BonnetPartsTest {

    @Test
    void nothingWrongWithTheTreeEveryNodeWithItsMeaning() {
        final Taxonomy tree = new BonnetParts().tree();
        assertEquals(List.of(), tree.problems());
        assertEquals(7, tree.leaves().size());
        assertEquals(11, tree.nodes().size(), "the root, three groups and their kinds");
    }
}
