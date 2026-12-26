package melons.innocent.bodyshop.existences;

import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** What a cab's inside is broken down into: nothing wrong with the tree, and every node with its meaning. */
class InsidePartsTest {

    @Test
    void nothingWrongWithTheTreeEveryNodeWithItsMeaning() {
        final Taxonomy tree = new InsideParts().tree();
        assertEquals(List.of(), tree.problems());
        assertEquals(33, tree.leaves().size());
        assertEquals(39, tree.nodes().size(), "the root, five groups and their kinds");
    }
}
