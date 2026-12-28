package melons.innocent.powertrain.existences;

import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The kinds of part a gearbox is made of: nothing wrong with their tree, every node with its meaning. */
class GearboxPartsTest {

    private final Taxonomy parts = new GearboxParts().tree();

    @Test
    void nothingWrongWithTheTreeEveryNodeWithItsMeaning() {
        assertEquals(List.of(), parts.problems());
        assertEquals("gearbox parts", parts.name());
        assertEquals(23, parts.leaves().size());
        assertEquals(29, parts.nodes().size(), "the root, five groups and their kinds");
    }

    @Test
    void anAutomaticAndWhatJoinsItToItsEngineTogether() {
        assertEquals(List.of(new GearboxParts.AutomaticGearbox(), new GearboxParts.TorqueConverter()),
                parts.under(new GearboxParts.Automatics()));
    }
}
