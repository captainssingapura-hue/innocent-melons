package melons.innocent.glm.model;

import com.example.fxsuite.taxonomy.Taxonomy;
import melons.innocent.extended.existences.VehicleParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.powertrain.existences.EngineParts;
import melons.innocent.powertrain.existences.GearboxParts;
import melons.innocent.powertrain.petrol.EngineRange;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * A GLM car's parts of their kinds, the platform bare and the Santana, an engine in each: all it runs on of a kind, in
 * the vehicle's tree, the same as the pickup's, or in the engine's. What its body is made of has no tree yet.
 */
class PartKindsTest {

    /** What a body is made of. */
    private static final Set<Group> BODY = EnumSet.of(Group.UNDERBODY, Group.BODYWORK, Group.GLASS, Group.ROOF,
            Group.TRIM, Group.LAMPS, Group.TAIL_LAMPS, Group.SIGNALS, Group.PLATES, Group.BADGES);

    private final List<Taxonomy> trees = List.of(new VehicleParts().tree(), new EngineParts().tree(),
            new GearboxParts().tree());

    @Test
    void allItRunsOnOfAKindInOneOfTheTrees() {
        final EngineBay bay = new EngineBay(new EngineRange().v6(), true);
        assertEquals(List.of(), without(new GlmPlatform(new Proportions(), new BodyFigures(), bay).platform()));
        assertEquals(List.of(), without(new Santana().platform(bay).platform()));
    }

    /** What {@code car} runs on that is of no kind, or of one in neither tree. */
    private List<String> without(final Platform car) {
        return car.parts().stream().filter(p -> !BODY.contains(p.group())).filter(p -> !known(p)).map(Part::name)
                .toList();
    }

    private boolean known(final Part part) {
        return part.kind().filter(kind -> trees.stream().anyMatch(tree -> tree.has(kind))).isPresent();
    }
}
