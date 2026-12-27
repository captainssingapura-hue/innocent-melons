package melons.innocent.extended.controls;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Pieced;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** A steering wheel turned: clockwise to its driver as the road wheels go right, about its shaft. */
class HandWheelTest {

    private final SteeringLines lines = new SteeringSizes().car(new Vec3(40, 90, -100));

    @Test
    void itsTopGoesRightAsTheRoadWheelsDoOnEitherSide() {
        final HandWheel right = new HandWheel(lines, 18);
        final Vec3 top = lines.at(0, 0, 19);
        final Vec3 side = moved(right.turned(5), top);
        assertEquals(0, side.minus(lines.at(19, 0, 0)).length(), 1e-9, "a quarter turn for five degrees");
        assertEquals(0, moved(right.turned(5), lines.at(0, 30, 0)).minus(lines.at(0, 30, 0)).length(), 1e-9,
                "its shaft's middle stays");
        final OnTheLeft left = new OnTheLeft();
        final Vec3 other = moved(right.onTheLeft().turned(5), left.of(top));
        assertEquals(left.of(lines.middle()).x() + 19, other.x(), 1e-9, "to the right for a driver on the left too");
    }

    @Test
    void theWheelItsPadAndItsShaftTurnAndTheRestStays() {
        final SteeringMade made = new SteeringMade(lines, new SteeringWalls()::of);
        final Pieced all = new Pieced("steering", SteeringMade.COLUMN, made.pieces(), made.joints(), List.of());
        final List<String> turning = all.assembled().placed().keySet().stream().map(PartAt::part)
                .filter(new HandWheel(lines, 18)::turns).map(Part::name).sorted().toList();
        assertEquals(List.of("horn pad", "steering shaft", "steering wheel rim", "steering wheel spokes"), turning);
    }

    private Vec3 moved(final Mat4 by, final Vec3 point) {
        final Mat4 there = by.times(new Mat4(point));
        return new Vec3(there.at(0, 3), there.at(1, 3), there.at(2, 3));
    }
}
