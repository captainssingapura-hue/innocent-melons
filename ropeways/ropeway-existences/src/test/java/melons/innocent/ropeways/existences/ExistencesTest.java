package melons.innocent.ropeways.existences;

import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** What exists in a ropeway: nothing wrong with its trees, every node with its meaning. */
class ExistencesTest {

    @Test
    void nothingWrongWithItsTreesEveryNodeWithItsMeaning() {
        assertEquals(List.of(), new Existences().problems());
        final Taxonomy ropeways = new Ropeways().tree();
        final Taxonomy parts = new RopewayParts().tree();
        assertEquals(8, ropeways.leaves().size());
        assertEquals(16, ropeways.nodes().size());
        assertEquals(23, parts.leaves().size());
        assertEquals(35, parts.nodes().size());
        assertEquals("An open seat for a few, side by side, with a bar let down before them.", ropeways.meaning(
                new Ropeways.Chair()));
        assertEquals("The clamp that holds the rope, fixed for good or sprung so it can let go.", parts.meaning(
                new RopewayParts.Grip()));
    }
}
