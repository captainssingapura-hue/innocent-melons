package melons.innocent.rack.existences;

import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What a test rack is made of: nothing wrong with the tree, every node with its meaning; fourteen kinds in four groups.
 */
class RackPartsTest {

    private final Taxonomy tree = new RackParts().tree();

    @Test
    void aTreeWithAMeaningForEveryNode() {
        assertEquals(List.of(), tree.problems());
        assertEquals(14, tree.leaves().size());
    }
}
