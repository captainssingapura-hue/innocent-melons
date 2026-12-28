package melons.innocent.powertrain.existences;

import com.example.fxsuite.taxonomy.Branch;
import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The kinds of part an engine needs: nothing wrong with their tree, every node with its meaning. In eight groups, a
 * branch in one only where a part has a second kind, and none called after a vehicle; the twin's primary drive, clutch
 * and gearbox each a group of its own among its drives.
 */
class EnginePartsTest {

    private final Taxonomy parts = new EngineParts().tree();

    @Test
    void nothingWrongWithTheTreeEveryNodeWithItsMeaning() {
        assertEquals(List.of(), parts.problems());
        assertEquals("engine parts", parts.name());
        assertEquals(133, parts.leaves().size());
        assertEquals(162, parts.nodes().size());
        assertEquals("What turns one head's cams from the crank, up its own cylinder's side.",
                parts.meaning(new EngineParts.CamChain()));
    }

    @Test
    void eightGroupsAndInEachABranchOnlyWhereAPartHasASecondKind() {
        assertEquals(List.of(new EngineParts.Blocks(), new EngineParts.Cranks(), new EngineParts.Heads(),
                new EngineParts.Covers(), new EngineParts.Electrics(), new EngineParts.Drives(),
                new EngineParts.Fluids(), new AccessoryParts.Accessories()), groups(parts));
        assertEquals(List.of("InlineBlocks", "Crankshafts", "CylinderHeads", "Camshafts", "Valves", "RockerArms",
                "EngineBrake", "HeadCovers", "TimingCovers", "TimingChains", "TimingGears", "PrimaryDrive", "WetClutch",
                "Gearbox", "InletManifolds", "Turbocharger", "Injection", "GasCooling", "PipeJoints",
                "ExhaustManifolds"),
                groups(parts).stream().flatMap(group -> split(parts, group).stream()).toList());
        for (final Branch branch : parts.branches()) {
            assertTrue(parts.under(branch).size() > 1, branch.title() + " has one kind, so needs no branch");
        }
    }

    @Test
    void noPartIsCalledAfterTheVehicleItIsIn() {
        for (final Node node : parts.nodes()) {
            for (final String vehicle : List.of("Glm", "V2", "Truck", "Pickup", "Car", "Moto")) {
                assertFalse(node.title().startsWith(vehicle) || node.title().endsWith("For" + vehicle), node.title());
            }
        }
    }

    @Test
    void aSecondKindOfAPartBesideTheOneItIsAKindOf() {
        assertEquals(List.of(new EngineParts.InlineBlock(), new EngineParts.InlineBlockForDiesel()),
                parts.under(new EngineParts.InlineBlocks()));
        assertEquals(List.of(new EngineParts.Crankshaft(), new EngineParts.SplitPinCrankshaft()),
                parts.under(new EngineParts.Crankshafts()));
        assertEquals(List.of(new EngineParts.Valve(), new EngineParts.SodiumValve()),
                parts.under(new EngineParts.Valves()));
        assertEquals(List.of(new EngineParts.Piston(), new EngineParts.Cranks(), new EngineParts.EnginePart()),
                new EngineParts.Piston().lineage());
        assertEquals("inline-block-for-diesel", new EngineParts.InlineBlockForDiesel().name());
    }

    @Test
    void theTwinsPrimaryDriveClutchAndGearboxEachAGroupAmongItsDrives() {
        assertEquals(List.of(new Transmission.Mainshaft(), new Transmission.Gearbox(), new EngineParts.Drives(),
                new EngineParts.EnginePart()), new Transmission.Mainshaft().lineage());
        assertEquals(2, parts.under(new Transmission.PrimaryDrive()).size());
        assertEquals(7, parts.under(new Transmission.WetClutch()).size());
        assertEquals(9, parts.under(new Transmission.Gearbox()).size());
        assertEquals(18 + 4 + 5, parts.under(new EngineParts.Drives()).size(), "and what turns the cams");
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
