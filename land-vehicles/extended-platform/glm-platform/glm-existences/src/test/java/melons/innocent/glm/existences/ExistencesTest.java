package melons.innocent.glm.existences;

import com.example.fxsuite.taxonomy.Branch;
import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.taxonomy.Taxonomy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What exists in the GLM platform: nothing wrong with its trees, every node with its meaning. The engine parts in
 * seven groups, a branch in one only where a part has a second kind, and none called after a vehicle; the twin's
 * primary drive, clutch and gearbox each a group of its own among its drives. The motorcycle parts in eleven groups,
 * each of any motorcycle's kinds, the V2's bike's own beside them where it is made otherwise: its frames and its
 * bodywork.
 */
class ExistencesTest {

    private final Taxonomy parts = new EngineParts().tree();
    private final Taxonomy bike = new MotorcycleParts().tree();

    @Test
    void nothingWrongWithItsTreesEveryNodeWithItsMeaning() {
        assertEquals(List.of(), new Existences().problems());
        assertEquals(List.of("engine parts", "motorcycle parts"),
                new Existences().trees().stream().map(Taxonomy::name).toList());
        assertEquals(120, parts.leaves().size());
        assertEquals(147, parts.nodes().size());
        assertEquals(46, bike.leaves().size());
        assertEquals(71, bike.nodes().size());
        assertEquals("What turns one head's cams from the crank, up its own cylinder's side.",
                parts.meaning(new EngineParts.CamChain()));
        assertEquals("The fuel tank under the seat, low, so the bike's weight is lower.",
                bike.meaning(new MotorcycleParts.UnderseatTank()));
    }

    @Test
    void sevenGroupsAndInEachABranchOnlyWhereAPartHasASecondKind() {
        assertEquals(List.of(new EngineParts.Blocks(), new EngineParts.Cranks(), new EngineParts.Heads(),
                new EngineParts.Covers(), new EngineParts.Electrics(), new EngineParts.Drives(),
                new EngineParts.Fluids()), groups(parts));
        assertEquals(List.of("InlineBlocks", "Crankshafts", "CylinderHeads", "Camshafts", "Valves", "RockerArms",
                "EngineBrake", "HeadCovers", "TimingCovers", "TimingChains", "TimingGears", "PrimaryDrive", "WetClutch",
                "Gearbox", "InletManifolds", "Turbocharger", "Injection", "GasCooling", "PipeJoints"),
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
