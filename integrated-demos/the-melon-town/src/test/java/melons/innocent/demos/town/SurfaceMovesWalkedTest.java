package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.Doing;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The core's surface moves in the town, with no window: its ramps and spirals gone up by figures of any size. */
class SurfaceMovesWalkedTest {

    private final Town town = new Town(new Flats());

    private Vec3 walked(final double size, final Aloft first, final String script) {
        final InScene setting = new InScene(new TownScene(town).scene());
        setting.sized(size);
        final SurfaceWalk walking = new SurfaceWalk(setting);
        final Flown flown = new Flown(new Scripted(script), Optional.empty(), Optional.empty(), (x, z) -> 0,
                new Bot(), first, new KeptOut(setting), walking);
        final long began = System.nanoTime();
        while (!flown.over()) {
            flown.stepped(1.0 / 120);
        }
        System.out.println("TOWN at " + size + " to " + flown.shown(1).feet() + ", " + (System.nanoTime() - began)
                / flown.steps() / 1_000 + " millionths of a second a step: " + walking.said());
        assertEquals(Doing.ON_ITS_FEET, walking.doing(), walking.said());
        return flown.shown(1).feet();
    }

    @Test
    void aFigureOfAnySizeGoesUpTheElevatedRoadsRamp() {
        for (final double size : new double[] {1, 0.6, 0.4, 0.3}) {
            final Vec3 feet = walked(size, new Aloft(new Vec3(300, 150, -39_500), 0, 3), ":0.3;CONTROL:1;W:8;:0.5");
            assertEquals(0.08 * (feet.z() + 40_000) + 19.5, feet.y(), 2, "on the ramp: " + feet);
            assertTrue(feet.z() > -39_500 + 5_500 * size, "and well up it: " + feet);
        }
    }

    @Test
    void aFigureRunsATurnAndAHalfUpTheSpiral() {
        final Vec3 feet = walked(1, new Aloft(new Vec3(-9_368, 150, -29_703), 12.3, 3),
                ":0.3;CONTROL:1;W+@540:17.4;:0.3");
        assertEquals(24 + 1.5 * 700, feet.y(), 120, "a turn and a half up: " + feet);
    }
}
