package melons.innocent.powertrain.petrol.running;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Carrying;
import melons.innocent.powertrain.alone.Burning;
import melons.innocent.powertrain.alone.EngineAlone;
import melons.innocent.powertrain.petrol.EngineFigures;
import melons.innocent.powertrain.petrol.Firing;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An engine's charges: each burning as its cylinder fires, within the engine, brightest first and then dying down. */
class ChargesTest {

    @ParameterizedTest
    @EnumSource(RangeAlone.class)
    void oneBurnsAsItsCylinderFiresAndDiesDown(final RangeAlone which) {
        final EngineFigures figures = which.figures();
        final Firing firing = new Firing(figures);
        final EngineAlone<?> engine = which.alone();
        for (final int n : firing.order()) {
            final double fires = firing.fires(firing.bank(n), firing.k(n));
            assertEquals(1, brightest(engine.burning(fires)), 1e-9, "cylinder " + n);
            assertTrue(brightest(engine.burning(fires + 5)) < 1, "dying down");
        }
        final double gap = 720.0 / firing.order().size();
        assertEquals(2 * (int) Math.ceil(100 / gap), engine.burning(firing.fires(0, 0)).size(), 2);
    }

    /** Sent to a card once: the same forms whenever it is asked. */
    @ParameterizedTest
    @EnumSource(RangeAlone.class)
    void allWithinTheEngine(final RangeAlone which) {
        final EngineAlone<?> engine = which.alone();
        final List<Vec3> all = engine.built().placed().entrySet().stream().flatMap(e -> e.getKey().shape().form()
                .points().stream().map(p -> p.plus(e.getValue()))).toList();
        final Vec3 low = new Vec3(least(all, 0), least(all, 1), least(all, 2));
        final Vec3 high = new Vec3(-least(all, 3), -least(all, 4), -least(all, 5));
        for (double degrees = 0; degrees < 720; degrees += 45) {
            for (final Burning one : engine.burning(degrees)) {
                one.form().points().stream().map(new Carrying(one.at())::at).forEach(p -> assertTrue(p.x() > low.x()
                        && p.y() > low.y() && p.z() > low.z() && p.x() < high.x() && p.y() < high.y()
                        && p.z() < high.z(), p + " not between " + low + " and " + high));
            }
        }
        final double fires = new Firing(which.figures()).fires(0, 0);
        assertSame(engine.burning(fires).getFirst().form(), engine.burning(fires).getFirst().form());
    }

    private double least(final List<Vec3> all, final int way) {
        return all.stream().mapToDouble(p -> switch (way) {
            case 0 -> p.x();
            case 1 -> p.y();
            case 2 -> p.z();
            case 3 -> -p.x();
            case 4 -> -p.y();
            default -> -p.z();
        }).min().orElseThrow();
    }

    private double brightest(final List<Burning> all) {
        return all.stream().mapToDouble(Burning::bright).max().orElse(0);
    }
}
