package melons.innocent.bodyshop.existences;

import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** What a cargo bed and what holds one are broken down into: nothing wrong with either tree, every node explained. */
class BedPartsTest {

    @Test
    void nothingWrongWithTheBedsTree() {
        final Taxonomy tree = new BedParts().tree();
        assertEquals(List.of(), tree.problems());
        assertEquals(15, tree.leaves().size());
        assertEquals(20, tree.nodes().size(), "the root, four groups and their kinds");
    }

    @Test
    void norWithTheMounts() {
        final Taxonomy tree = new MountParts().tree();
        assertEquals(List.of(), tree.problems());
        assertEquals(4, tree.leaves().size());
        assertEquals(7, tree.nodes().size(), "the root, two groups and their kinds");
    }
}
