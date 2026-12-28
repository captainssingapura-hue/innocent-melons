package melons.innocent.glm.existences;

import com.example.fxsuite.taxonomy.Branch;
import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What exists in the GLM platform: nothing wrong with its tree, every node with its meaning. The motorcycle parts in
 * eleven groups, each of any motorcycle's kinds, the V2's bike's own beside them where it is made otherwise: its
 * frames and its bodywork.
 */
class ExistencesTest {

    private final Taxonomy bike = new MotorcycleParts().tree();

    @Test
    void nothingWrongWithItsTreeEveryNodeWithItsMeaning() {
        assertEquals(List.of(), new Existences().problems());
        assertEquals(List.of("motorcycle parts"),
                new Existences().trees().stream().map(Taxonomy::name).toList());
        assertEquals(46, bike.leaves().size());
        assertEquals(71, bike.nodes().size());
        assertEquals("The fuel tank under the seat, low, so the bike's weight is lower.",
                bike.meaning(new MotorcycleParts.UnderseatTank()));
    }

    @Test
    void elevenGroupsOfAnyMotorcyclesKindsTheV2sBikesOwnBesideThemWhereItDiffers() {
        final List<Branch> groups = groups(bike);
        assertEquals(List.of("Frames", "Suspension", "Controls", "Wheels", "Brakes", "FinalDrives", "Bodywork",
                "Intakes", "Exhausts", "Cooling", "Lamps"), groups.stream().map(Branch::title).toList());
        for (final Branch group : groups) {
            final boolean own = group.equals(new MotorcycleParts.Frames())
                    || group.equals(new MotorcycleParts.Bodywork());
            assertEquals(own ? List.of("Moto" + group.title(), "V2" + group.title()) : List.of("Moto"
                    + group.title()), split(bike, group), group.title());
        }
        assertEquals(List.of(new MotorcycleParts.TrellisFrame(), new MotorcycleParts.MidStructure()),
                bike.under(new MotorcycleParts.V2Frames()));
        assertEquals(List.of(new MotorcycleParts.AirboxCover(), new MotorcycleParts.UnderseatTank()),
                bike.under(new MotorcycleParts.V2Bodywork()));
    }

    /** The groups of {@code tree}: its branches under its root. */
    private List<Branch> groups(final Taxonomy tree) {
        return tree.branches().stream().filter(branch -> branch.lineage().size() == 2).toList();
    }

    /** What {@code group} is split into, in {@code tree}. */
    private List<String> split(final Taxonomy tree, final Branch group) {
        return tree.branches().stream()
                .filter(branch -> branch.lineage().size() == 3 && branch.lineage().get(1).equals(group))
                .map(Branch::title).toList();
    }
}
