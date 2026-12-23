package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.frame.spec.Thicknesses;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.PartAt;
import melons.innocent.glm.core.Side;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * No part of the frame with its steel where another's is, every part against every other, however thick the steel; and
 * what looks for it finds it where there is some.
 */
class ApartTest {

    @ParameterizedTest
    @ValueSource(doubles = {Thicknesses.THINNEST, 0.35, 0.5, Thicknesses.THICKEST})
    void noSteelOfOneWhereAnothersIs(final double thick) {
        final PickupFrame said = new PickupFrame();
        final PickupFrame frame = new PickupFrame(said.wheelbase(), said.ground(), said.pressed(),
                new Thicknesses(thick));
        final Map<PartAt, Vec3> placed = new FrameSoFar(frame).assembled().placed();
        final List<PartAt> parts = new ArrayList<>(placed.keySet());
        parts.removeIf(p -> p.side() == Side.LEFT);
        final List<String> wrong = IntStream.range(0, parts.size()).parallel().boxed()
                .flatMap(i -> IntStream.range(i + 1, parts.size()).mapToObj(j -> {
                    final PartAt a = parts.get(i);
                    final PartAt b = parts.get(j);
                    final int both = new Overlap(a, placed.get(a), b, placed.get(b)).places();
                    return both == 0 ? null : a.said() + " in " + b.said() + ": " + both;
                }).filter(Objects::nonNull)).toList();
        assertEquals(List.of(), wrong);
    }

    @Test
    void whatLooksForItFindsIt() {
        final PartAt a = new PartAt(block(), Side.RIGHT);
        final PartAt b = new PartAt(block(), Side.RIGHT);
        assertEquals(0, new Overlap(a, new Vec3(0, 0, 0), b, new Vec3(2.05, 0, 0)).places(), "side by side");
        assertEquals(6 * 20 * 5, new Overlap(a, new Vec3(0, 0, 0), b, new Vec3(1.5, 0, 0)).places(), 130, "in it");
    }

    private Part block() {
        return new Part("block", Group.FRAME, true, List.of(), new Cuboid(2, 2, 2).formed(),
                new Made(Material.STEEL, false));
    }
}
