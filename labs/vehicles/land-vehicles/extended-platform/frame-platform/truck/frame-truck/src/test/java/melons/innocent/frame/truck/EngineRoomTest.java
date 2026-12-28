package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.existences.FrameParts;
import melons.innocent.frame.truck.spec.TruckKind;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.forms.Spot;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The room a truck's engine has, low between its rails: to rock on its mounts without touching the frame, the exhaust
 * or the hood of its fan; under a bonnet that slopes down to the nose; and over the road.
 */
@Tag("slow")
class EngineRoomTest {

    private static final double FINE = 0.4;
    private static final double NONE = 0.3;
    /** How far it is let rock, down, up and to either side, in centimetres. */
    private static final double ROCKS = 1.2;
    /** The top of the bonnet of the long tractor it is after: how far ahead of the front axle, how high. */
    private static final List<Spot> BONNET = List.of(new Spot(110, 165.5), new Spot(98, 171.1), new Spot(88.5, 174.4),
            new Spot(2.1, 199.8), new Spot(-12, 204), new Spot(-27, 202.4));

    @ParameterizedTest
    @EnumSource(TruckKind.class)
    void rocksWithoutTouchingWhatIsFixed(final TruckKind kind) {
        final Assembled made = new TruckChassis(kind).made().assembled();
        final Predicate<PartAt> engine = p -> p.said().startsWith("Diesel six ")
                || p.said().startsWith("Truck gearbox ") || p.part().is(new ServiceParts.CoolingFan());
        final List<PartAt> its = made.placed().keySet().stream().filter(engine).toList();
        final List<PartAt> fixed = made.placed().keySet().stream().filter(p -> p.part().group() == Group.FRAME
                || p.said().equals(TruckExhaust.DOWN) || p.part().is(new ServiceParts.FanShroud())).toList();
        for (final Vec3 way : List.of(new Vec3(0, -ROCKS, 0), new Vec3(0, ROCKS, 0), new Vec3(ROCKS, 0, 0),
                new Vec3(-ROCKS, 0, 0))) {
            assertEquals(List.of(), its.parallelStream().flatMap(a -> {
                final Mesh rocked = form(made, a, way);
                return fixed.stream().map(b -> new Told(a.said() + " in " + b.said(),
                        new Shared(rocked, form(made, b, new Vec3(0, 0, 0)), FINE).volume()));
            }).filter(t -> t.volume() > NONE).toList(), "gone " + way);
        }
    }

    /** What two parts share. */
    private record Told(String said, double volume) {
    }

    @ParameterizedTest
    @EnumSource(TruckKind.class)
    void underABonnetThatSlopesAndOverTheRoad(final TruckKind kind) {
        final Assembled made = new TruckChassis(kind).made().assembled();
        double least = Double.MAX_VALUE;
        for (final PartAt part : made.placed().keySet()) {
            for (final Vec3 p : form(made, part, new Vec3(0, 0, 0)).points()) {
                if (p.z() < BONNET.getFirst().u() && p.z() > BONNET.getLast().u()) {
                    least = Math.min(least, bonnet(p.z()) - p.y());
                }
            }
        }
        assertTrue(least > 2, "under the bonnet by " + least);
        final double low = made.placed().keySet().stream().filter(p -> p.said().endsWith("six oil pan")
                        || p.part().is(new FrameParts.EngineCrossmember()) || p.part().is(new FrameParts
                        .RadiatorCrossmember())).flatMap(p -> form(made, p, new Vec3(0, 0, 0)).points().stream())
                .mapToDouble(Vec3::y).min().orElseThrow();
        assertTrue(low > 35, "over the road by " + low);
    }

    /** How high its top is {@code ahead} of the front axle. */
    private double bonnet(final double ahead) {
        for (int k = 1; k < BONNET.size(); k++) {
            final Spot from = BONNET.get(k - 1);
            final Spot to = BONNET.get(k);
            if (ahead >= to.u()) {
                return to.v() + (from.v() - to.v()) * (ahead - to.u()) / (from.u() - to.u());
            }
        }
        throw new IllegalArgumentException("no bonnet there: " + ahead);
    }

    private Mesh form(final Assembled made, final PartAt part, final Vec3 gone) {
        final Vec3 at = made.at(part).plus(gone);
        final Mesh form = part.shape().form();
        return new Mesh(form.points().stream().map(p -> p.plus(at)).toList(), form.facings(), form.corners(),
                form.ons());
    }
}
