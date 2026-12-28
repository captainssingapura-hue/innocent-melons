package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.coupling.FifthWheelCoupling;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What the truck draws its trailer by: as high as trailers are, over all that is behind the cab; free to rock as far as
 * a hump asks; and none of the trailer's weight behind the driven axles' middle, to lift the front one.
 */
class TruckCouplingTest {

    /** How far it must rock either way, in degrees, and how closely what it meets is looked at. */
    private static final double ROCKS = 10;
    private static final double FINE = 0.5;
    private static final Set<String> STANDING = Set.of("fifth wheel bracket", "fifth wheel rocking pin");
    private final DrivenTruck truck = new DrivenTruck();
    private final FifthWheelCoupling wheel = truck.coupling().fifthWheel().orElseThrow();
    private final Map<PartAt, Vec3> placed = truck.assembled().placed();

    /** Between 47 and 48 inches over the ground, and nothing behind the cab as high. */
    @Test
    void asHighAsATrailersNoseAndOverAllBehindTheCab() {
        assertTrue(wheel.at().y() > 47 * 2.54 && wheel.at().y() < 48 * 2.54, "up " + wheel.at().y());
        placed.forEach((part, at) -> part.shape().form().points().stream().map(p -> p.plus(at))
                .filter(p -> p.z() < -300).forEach(p -> assertTrue(p.y() < wheel.at().y() + 1e-6, part.said())));
    }

    /** The pin ahead of the middle of the two axles, so little that hardly any of what lies on it is in front. */
    @Test
    void noneOfTheTrailersWeightLiftingTheFrontAxle() {
        final TruckFrame frame = truck.rolling().frame();
        final double share = (wheel.at().z() + frame.wheelbase()) / frame.wheelbase();
        assertTrue(share > 0 && share < 0.03, "share " + share);
    }

    @Test
    void rockingBothWaysClearOfTheTruck() {
        final Vec3 pivot = new Vec3(0, wheel.at().y() - wheel.size().pivot(), wheel.at().z());
        final List<PartAt> rocking = placed.keySet().stream().filter(this::rocks).toList();
        assertEquals(7, rocking.size());
        for (final double angle : new double[] {-ROCKS, ROCKS}) {
            final List<String> wrong = new ArrayList<>();
            for (final PartAt part : rocking) {
                final Mesh made = turned(part, pivot, Math.toRadians(angle));
                placed.keySet().stream().filter(p -> !rocks(p) && near(p)).filter(p -> new Shared(made,
                        turned(p, pivot, 0), FINE).volume() > 0.5).forEach(p -> wrong.add(part.said() + " in "
                        + p.said()));
            }
            assertEquals(List.of(), wrong, angle + " degrees");
        }
    }

    @Test
    void noneOverASingleAxle() {
        assertTrue(new TruckCoupling(new TruckFrame(370, 0)).fifthWheel().isEmpty());
    }

    private boolean rocks(final PartAt part) {
        return part.part().group() == Group.COUPLING && !STANDING.contains(part.part().name());
    }

    private boolean near(final PartAt part) {
        return part.shape().form().points().stream().map(p -> p.plus(placed.get(part)))
                .anyMatch(p -> p.y() > 95 && p.z() < -450);
    }

    /** {@code part} where it is, turned nose up by {@code angle} about the line through {@code pivot}. */
    private Mesh turned(final PartAt part, final Vec3 pivot, final double angle) {
        final Mesh form = part.shape().form();
        final double sin = Math.sin(angle);
        final double cos = Math.cos(angle);
        final List<Vec3> points = form.points().stream().map(p -> p.plus(placed.get(part)).minus(pivot))
                .map(p -> new Vec3(p.x(), p.y() * cos + p.z() * sin, p.z() * cos - p.y() * sin).plus(pivot)).toList();
        return new Mesh(points, form.facings(), form.corners());
    }
}
