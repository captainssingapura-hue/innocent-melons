package melons.innocent.extended.coupling;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Weighing;
import melons.innocent.vehiclelab.forms.Shapes;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A fifth wheel: closed, as big and as heavy as is published, and holding a trailer's pin that can run in and out. */
class FifthWheelCouplingTest {

    private static final double FINE = 0.4;
    private final Vec3 at = new Vec3(0, 120, -550);
    private final FifthWheelCoupling coupling = new FifthWheelCoupling(at, 103.5);
    private final FifthWheelSize size = coupling.size();
    private final FifthWheel wheel = new FifthWheel(at, size);
    private final JawLock lock = new JawLock(at, size);
    private final LockJaw jaw = new LockJaw(at, coupling.holds());
    private final Rocker rocker = new Rocker(at, size, 103.5);

    @Test
    void everyFormClosedAndFacingOut() {
        final List<Mesh> all = new ArrayList<>(wheel.meshes());
        all.addAll(jaw.meshes());
        all.addAll(lock.yoke());
        all.addAll(lock.lever());
        all.addAll(rocker.bracket());
        all.addAll(coupling.holds().meshes(at));
        all.addAll(List.of(lock.spring(), lock.handle(), rocker.pin()));
        for (int k = 0; k < all.size(); k++) {
            assertEquals(0, new Closing().open(all.get(k)), "form " + k);
            assertTrue(new Weighing().volume(all.get(k)) > 0, "form " + k);
        }
    }

    /** 977 mm over its ears, 826 long, its pins 343 behind its front. */
    @Test
    void asBigAsItsMakerDrawsIt() {
        final Mesh made = new Shapes(8).joined(wheel.meshes());
        assertEquals(97.7, most(made, Vec3::x) - least(made, Vec3::x), 0.01);
        assertEquals(34.3, most(made, Vec3::z) - at.z(), 0.1);
        assertEquals(48.3, at.z() - least(made, Vec3::z), 0.5);
        assertEquals(at.y(), most(made, Vec3::y), 1e-9);
    }

    /** 226 pounds with its rocking pins, its jaws and what shuts them. */
    @Test
    void asHeavyAsIsListed() {
        final Weighing weighing = new Weighing();
        final double kilograms = weighing.kilograms(coupling.wheel()) + 2 * weighing.kilograms(coupling.jaw())
                + weighing.kilograms(coupling.yoke()) + weighing.kilograms(coupling.spring())
                + weighing.kilograms(coupling.lever()) + weighing.kilograms(coupling.handle())
                + 2 * weighing.kilograms(coupling.pin());
        assertEquals(103, kilograms, 4);
    }

    /** Its jaws shut round the neck, touching neither that nor the wide parts over and under it. */
    @Test
    void theTrailersPinHeldAndNothingInIt() {
        for (final Mesh pin : coupling.holds().meshes(at)) {
            assertEquals(List.of(), in(pin, wheel.meshes()));
            assertEquals(List.of(), in(pin, jaw.meshes()));
            assertEquals(List.of(), in(pin, lock.yoke()));
        }
        assertTrue(!in(coupling.holds().meshes(at.plus(new Vec3(0, 0, -3))).get(1), jaw.meshes()).isEmpty(),
                "it cannot run back out");
    }

    /** The jaws open, nothing else is in the pin's way from behind. */
    @Test
    void theTrailersPinRunsInThroughTheThroat() {
        for (double behind = 0; behind < size.behind() + 5; behind += 2) {
            for (final Mesh pin : coupling.holds().meshes(at.plus(new Vec3(0, 0, -behind)))) {
                assertEquals(List.of(), in(pin, wheel.meshes()), behind + " behind");
                assertEquals(List.of(), in(pin, lock.yoke()), behind + " behind");
            }
        }
    }

    @Test
    void noRoomForItTooLow() {
        assertThrows(IllegalArgumentException.class, () -> new FifthWheelCoupling(at, 112));
    }

    /** Which of {@code others} share room with {@code one}. */
    private List<Integer> in(final Mesh one, final List<Mesh> others) {
        final List<Integer> all = new ArrayList<>();
        for (int k = 0; k < others.size(); k++) {
            if (new Shared(one, others.get(k), FINE).volume() > 0) {
                all.add(k);
            }
        }
        return all;
    }

    private double most(final Mesh made, final ToDoubleFunction<Vec3> way) {
        return made.points().stream().mapToDouble(way).max().orElseThrow();
    }

    private double least(final Mesh made, final ToDoubleFunction<Vec3> way) {
        return made.points().stream().mapToDouble(way).min().orElseThrow();
    }
}
