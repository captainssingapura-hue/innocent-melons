package melons.innocent.parts.core;

import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * What parts weigh: a litre of steel as much as a litre of steel does, its mirror the same; both sides counted; and of
 * aluminium instead, as much as that.
 */
class WeighingTest {

    private final Part litre = new Part("litre", Group.FRAME, true, List.of(), new Cuboid(10, 10, 10).formed(),
            new Made(Material.STEEL, false));

    @Test
    void aLitreOfSteelAndItsMirror() {
        assertEquals(1_000, new Weighing().volume(litre.form()), 1e-9);
        assertEquals(7.85, new Weighing().kilograms(litre), 1e-9);
        assertEquals(7.85, new Weighing().kilograms(litre.mirrored()), 1e-9);
    }

    @Test
    void bothSidesCountedAndAnotherMetalWeighingAsItDoes() {
        final Assembled both = new Assembled(Map.of(new PartAt(litre, Side.RIGHT), new Vec3(5, 0, 0),
                new PartAt(litre, Side.LEFT), new Vec3(-5, 0, 0)), List.of(), List.of());
        assertEquals(15.7, new Weighing().kilograms(both), 1e-9);
        assertEquals(5.4, new Weighing(designed -> Material.ALUMINIUM).kilograms(both), 1e-9);
    }
}
