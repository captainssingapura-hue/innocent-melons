package melons.innocent.frame.driveline;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.taxonomy.Taxonomy;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.extended.existences.VehicleParts;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.pickup.axles.SprungOn;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.powertrain.belts.WaterPump;
import melons.innocent.powertrain.existences.EngineParts;
import melons.innocent.powertrain.existences.GearboxParts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The pickup's parts of their kinds, whichever way its chassis is chosen: none without one, each in the frame's tree,
 * the engine's or the vehicle's; the same kind at the front and the back; and as many of each as a pickup has.
 */
class PartKindsTest {

    private final List<Taxonomy> trees = List.of(new FrameParts().tree(), new EngineParts().tree(),
            new GearboxParts().tree(), new VehicleParts().tree());

    @ParameterizedTest
    @CsvSource({"V6,COILS", "V6,AIR", "V6,LEAVES", "V8,COILS", "V8,AIR", "V8,LEAVES"})
    void everyPartOfAKindInOneOfTheTrees(final PickupEngine engine, final SprungOn springs) {
        assertEquals(List.of(), placed(engine, springs).stream().map(PartAt::part).distinct()
                .filter(p -> !known(p)).map(Part::name).toList());
    }

    @Test
    void asManyOfEachKindAsAPickupHasFrontAndBackTogether() {
        final Collection<PartAt> coils = placed(PickupEngine.V6, SprungOn.COILS);
        assertEquals(4, count(coils, new AxleParts.Tyre()));
        assertEquals(4, count(coils, new AxleParts.BrakeDisc()));
        assertEquals(4, count(coils, new AxleParts.CoilSpring()));
        assertEquals(4, count(coils, new AxleParts.Damper()));
        assertEquals(2, count(coils, new DriveParts.PropellerShaft()));
        assertEquals(2, count(coils, new DriveParts.Differential()));
        assertEquals(4, count(coils, new DriveParts.HalfShaft()));
        assertEquals(1, count(coils, new EngineParts.WaterPump()));
        assertEquals(2, count(placed(PickupEngine.V6, SprungOn.AIR), new AxleParts.AirSpring()));
        final Collection<PartAt> leaves = placed(PickupEngine.V8, SprungOn.LEAVES);
        assertEquals(2, count(leaves, new AxleParts.LeafSpring()));
        assertEquals(2, count(leaves, new AxleParts.CoilSpring()), "its front ones");
        assertEquals(1, count(leaves, new DriveParts.LiveAxle()));
        assertEquals(0, count(leaves, new AxleParts.Subframes()), "none under a live axle");
    }

    private boolean known(final Part part) {
        return part.kind().filter(kind -> trees.stream().anyMatch(tree -> tree.has(kind))).isPresent();
    }

    private Collection<PartAt> placed(final PickupEngine engine, final SprungOn springs) {
        return new Chassis(new PickupFrame(), engine, springs).made().assembled().placed().keySet();
    }

    /** How many are of the kind {@code kind}, or of a kind under it, each side its own. */
    private long count(final Collection<PartAt> parts, final Node kind) {
        return parts.stream().filter(p -> p.part().is(kind)).count();
    }
}
