package melons.innocent.demos.roads.ride;

import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.vehicles.Sheet;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** All of a vehicle is in a picture of it: what it draws and what its rotors reach too. */
class LargeTest {

    private final Sheet bus = new UsualVehicle(new Vehicles.Bus()).sheet();
    private final double alone = new Large(bus, Optional.empty(), List.of()).metres();

    @Test
    void itIsAsLongAsItIsWithWhatItDraws() {
        assertEquals(bus.most().along() - bus.least().along(), alone, 1e-9);
        assertEquals(2 * alone, new Large(bus, Optional.of(bus), List.of()).metres(), 1e-9);
    }

    @Test
    void itsMiddleIsThatOfItAndWhatItDraws() {
        final double length = 100 * alone;
        final RoughShown behind = shown(-length, Optional.empty());
        final Large both = new Large(bus, Optional.of(bus), List.of());
        final Vec3 one = both.middle(shown(0, Optional.of(shown(0, Optional.empty()))));
        final Vec3 train = both.middle(shown(0, Optional.of(behind)));
        assertEquals(one.z() - length / 2, train.z(), 1e-6);
        assertEquals(one.y(), train.y(), 1e-6);
    }

    private RoughShown shown(final double along, final Optional<RoughShown> behind) {
        final Vec3 at = new Vec3(0, 0, along);
        return new RoughShown(at, at, new Turn(), List.of(), 0, behind, Optional.empty());
    }

    @Test
    void itsRotorsReachPastIt() {
        final RoughShown.Fanned over = new RoughShown.Fanned(new Vec3(0, 300, 0), new Spot(0, 1, 0), 0, 9000);
        assertEquals(180, new Large(bus, Optional.empty(), List.of(over)).metres(), 1e-9);
    }
}
