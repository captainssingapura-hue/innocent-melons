package melons.innocent.bodyshop.existences;

import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** What a bumper is broken down into: nothing wrong with the tree, and every node with its meaning. */
class BumperPartsTest {

    @Test
    void nothingWrongWithTheTreeEveryNodeWithItsMeaning() {
        final Taxonomy tree = new BumperParts().tree();
        assertEquals(List.of(), tree.problems());
        assertEquals(5, tree.leaves().size());
        assertEquals(8, tree.nodes().size(), "the root, two groups and their kinds");
    }
}
