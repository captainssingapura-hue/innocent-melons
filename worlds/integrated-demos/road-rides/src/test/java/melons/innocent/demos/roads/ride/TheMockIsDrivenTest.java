package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Replayed;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import melons.innocent.core.driving.four.Gripped;
import melons.innocent.parts.core.PartAt;
import melons.innocent.vehicles.mocks.Shape;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** No engine can tell the SUV's mock from the SUV: it goes through a run the SUV was kept in, step for step. */
class TheMockIsDrivenTest {

    private static final double SECONDS = 20;

    private final GlmCar suv = new GlmCar(false);
    private final MockCar mock = new MockCar(suv);

    @Test
    void theMockGoesThroughARunTheSuvWasKeptInAsTheSuvDid(@TempDir final Path folder) {
        final Path kept = folder.resolve("the-suv.run");
        final Steered hands = new Steered((long) (SECONDS * Ridable.RATE));
        hands.by(this::told);
        final List<Gripped> driven;
        try (Keeping keeping = new Keeping(kept, "the road")) {
            driven = run(hands, Optional.of(keeping), suv);
        }
        // told by the file, which has where the SUV was: it stops where the mock is anywhere else
        final List<Gripped> again = run(new Replayed(kept), Optional.empty(), mock);
        assertEquals(driven.size(), again.size());
        assertEquals(driven.getLast().going(), again.getLast().going(), "to the last figure");
        assertTrue(driven.getLast().own().along() > 150, "and it went somewhere: " + driven.getLast().own().along());
    }

    /** Off, round to either side, braked and off again. */
    private Step told(final long step) {
        final double at = (double) step / Ridable.RATE;
        final Set<String> held = at < 7 ? Set.of("W") : at < 8 ? Set.of("W", "D") : at < 9.2 ? Set.of("W", "A")
                : at < 12 ? Set.of("S") : Set.of("W");
        return new Step(held, List.of(), 0, 0, false, 0, 0, false);
    }

    private List<Gripped> run(final Source source, final Optional<Keeping> keeping, final CarOnRoad car) {
        final Ridable road = new Ridge().road();
        final CarRiding riding = new CarRiding(road, road.read(), car);
        final List<Gripped> stood = new ArrayList<>();
        final CarDriven driven = new CarDriven(source, keeping, Optional.empty(), riding, riding.first(100),
                stood::add, (x, z) -> -1e7);
        while (!driven.over()) {
            driven.stepped(1.0 / 60);
        }
        return stood;
    }

    @Test
    void itsWheelsTurnWhereTheyAreAndTheFrontOnesAreSteered() {
        final Function<PartAt, Mat4> moved = mock.wheels().moved(30, 77);
        mock.parts().shapes().forEach((part, shape) -> {
            final Mat4 by = moved.apply(part);
            assertEquals(shape.turns().isPresent(), mock.wheels().stays(part), shape.name());
            final Vec3 middle = at(by, shape.at());
            assertEquals(0, middle.minus(shape.at()).length(), 1e-9, shape.name() + " stays where it is");
            if (shape.sort() == Shape.Sort.WHEEL) {
                final Vec3 out = at(by, shape.at().plus(new Vec3(1, 0, 0))).minus(middle);
                assertEquals(shape.turns().orElseThrow().steers() ? Math.cos(Math.toRadians(30)) : 1, out.x(), 1e-9);
                final Vec3 top = at(by, shape.at().plus(new Vec3(0, 1, 0))).minus(middle);
                assertTrue(top.z() > 0, "its top goes ahead as it does");
            }
        });
    }

    @Test
    void theMockIsRunIntoWhereTheSuvIs() {
        assertEquals(suv.filled(), mock.filled());
    }

    private Vec3 at(final Mat4 by, final Vec3 point) {
        final Mat4 there = by.times(new Mat4(point));
        return new Vec3(there.at(0, 3), there.at(1, 3), there.at(2, 3));
    }
}
