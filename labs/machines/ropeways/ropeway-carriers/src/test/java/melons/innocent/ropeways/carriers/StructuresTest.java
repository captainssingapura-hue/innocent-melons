package melons.innocent.ropeways.carriers;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.core.Side;
import melons.innocent.ropeways.existences.RopewayParts;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A line's tower and its great wheels, put together of parts that the ropeways' parts tree says. */
class StructuresTest {

    private final List<Platform> all = List.of(new LineTower(1_200, 600).platform(), new LineTower(450, 420)
            .platform(), new GreatWheel(600, true).platform(), new GreatWheel(520, false).platform());

    @Test
    void eachIsPutTogetherWithNothingApartAndEveryPartOfAKind() {
        final RopewayParts.RopewayPart root = new RopewayParts.RopewayPart();
        for (final Platform platform : all) {
            assertEquals(List.of(), platform.problems(), platform.name());
            final Assembled assembled = new Assembly(platform).assembled();
            assertEquals(List.of(), assembled.problems(0.01), platform.name());
            for (final Part part : platform.parts()) {
                assertEquals(0, assembled.at(new PartAt(part, Side.MIDDLE)).length(), 1e-6, part.name());
                assertTrue(part.is(root), platform.name() + ": " + part.name() + " is of no kind");
            }
        }
    }

    @Test
    void aTowerIsSixPartsItsSheavesUnderTheRopeAndAWheelThreeWithTheDriveOrTheCarriage() {
        final Platform tower = all.getFirst();
        assertEquals(6, tower.parts().size());
        final Part sheaves = tower.parts().stream().filter(part -> part.name().equals("right sheaves")).findFirst()
                .orElseThrow();
        assertEquals(new Vec3(300, 1_200, 0), sheaves.points().stream().filter(point -> point.name().equals("rope"))
                .findFirst().orElseThrow().at());
        assertEquals(3, all.get(2).parts().size());
        assertTrue(all.get(2).parts().stream().anyMatch(part -> part.is(new RopewayParts.DriveUnit())));
        assertTrue(all.get(3).parts().stream().anyMatch(part -> part.is(new RopewayParts.TensionCarriage())));
    }
}
