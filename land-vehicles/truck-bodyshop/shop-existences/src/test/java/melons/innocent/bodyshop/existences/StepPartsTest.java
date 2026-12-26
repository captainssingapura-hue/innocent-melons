package melons.innocent.bodyshop.existences;

import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** What a truck's steps are broken down into: nothing wrong with the tree, and every node with its meaning. */
class StepPartsTest {

    @Test
    void nothingWrongWithTheTreeEveryNodeWithItsMeaning() {
        final Taxonomy tree = new StepParts().tree();
        assertEquals(List.of(), tree.problems());
        assertEquals(2, tree.leaves().size());
        assertEquals(5, tree.nodes().size(), "the root, two groups and their kinds");
    }
}
