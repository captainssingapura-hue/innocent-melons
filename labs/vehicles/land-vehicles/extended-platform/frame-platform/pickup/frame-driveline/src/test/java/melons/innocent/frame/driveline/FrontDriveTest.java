package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.driveline.PropellerShaft;
import melons.innocent.extended.rear.HalfShaft;
import melons.innocent.frame.pickup.axles.FrontPoints;
import melons.innocent.frame.pickup.axles.FrontTravel;
import melons.innocent.frame.pickup.axles.RollingFrame;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Side;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Moved;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What drives the light pickup's front wheels: a half shaft clear of all that is round it, on either side, with its
 * wheel up, down and turned as far as it goes, bent no more than its joints may be and held in its inner one; and the
 * shaft from the transfer case bent alike at both its joints and far from whirling.
 */
@Tag("slow")
class FrontDriveTest {

    private static final double FINE = 0.25;
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final Set<String> TURNED = Set.of("front wheel carrier", "front hub", "front brake shield",
            "front brake disc", "front brake caliper", "front wheel", "front tyre");
    private final PickupFrame frame = new PickupFrame();
    private final FrontPoints points = new FrontPoints(frame);
    private final DrivenFrame driven = new DrivenFrame(new RollingFrame(frame));

    @ParameterizedTest
    @CsvSource({"V6,0,0", "V6,0,6", "V6,0,-6", "V6,10,0", "V6,10,6", "V6,10,-6", "V6,-10,0", "V6,-10,6", "V6,-10,-6",
        "V8,0,0", "V8,0,6", "V8,0,-6", "V8,10,0", "V8,10,6", "V8,10,-6", "V8,-10,0", "V8,-10,6", "V8,-10,-6"})
    void aHalfShaftClearWithItsWheelUpDownAndTurned(final PickupEngine engine, final double up, final double rack) {
        final Assembled made = new DrivenFrame(new RollingFrame(frame), engine.figures()).assembled();
        final FrontTravel.Pose pose = new FrontTravel(points).at(up, rack);
        final Mesh half = driven.front().half().to(pose.wheel().of(points.hub()), pose.wheel().turned(OUT));
        final Map<String, Mesh> round = round(made, pose, rack);
        assertEquals(List.of(), round.entrySet().parallelStream().map(e -> met(half, e.getKey(), e.getValue()))
                .filter(s -> !s.isEmpty()).sorted().toList());
    }

    @Test
    void aHalfShaftBentNoMoreThanItsJointsMayBeAndHeldInItsInnerOne() {
        final HalfShaft half = driven.front().half();
        final double standing = half.length(points.hub(), OUT);
        for (int up = -10; up <= 10; up++) {
            for (int rack = -6; rack <= 6; rack += 3) {
                final Moved wheel = new FrontTravel(points).at(up, rack).wheel();
                final Vec3 hub = wheel.of(points.hub());
                final double[] bent = half.bent(hub, wheel.turned(OUT));
                final String at = " at " + up + ", " + rack;
                assertTrue(bent[0] < 23, "its inner joint bent " + bent[0] + at);
                assertTrue(bent[1] < 47, "its outer joint bent " + bent[1] + at);
                assertEquals(standing, half.length(hub, wheel.turned(OUT)), 2.5, "in its inner joint" + at);
            }
        }
    }

    /** At 180 km/h, its wheels 87.3 cm across, its axle geared 4.1 to 1. */
    @Test
    void itsPropellerShaftBentAlikeAtBothJointsAndFarFromWhirling() {
        final PropellerShaft shaft = driven.front().shaft();
        final double[] bent = shaft.bent(shaft.to());
        assertEquals(bent[0], bent[1], 0.5);
        assertTrue(bent[0] < 5, "bent " + bent[0]);
        assertTrue(shaft.whirls() > 1.15 * 50 / (Math.PI * 0.873) * 60 * 4.1);
    }

    /** All that is round a half shaft on the right, where it is now; and round the left one, seen in the mirror. */
    private Map<String, Mesh> round(final Assembled made, final FrontTravel.Pose pose, final double rack) {
        final Moved damper = swung(points.damperFoot(), points.damperTop(), pose.lower().of(points.damperFoot()),
                points.damperTop());
        final Moved rod = swung(points.rackEnd(), points.tieRodOuter(), points.rackEnd().plus(OUT.times(rack)),
                pose.wheel().of(points.tieRodOuter()));
        final Map<String, Mesh> all = new TreeMap<>();
        made.placed().forEach((p, at) -> {
            final String name = p.part().name();
            if (p.side() == Side.LEFT || name.equals(FrontDrive.HALF)) {
                return;
            }
            final Mesh is = placed(p.shape().form(), new Mat4(at));
            all.put(name, TURNED.contains(name) ? placed(is, pose.wheel().placing()) : switch (name) {
                case "front lower wishbone", "front damper bolt" -> placed(is, pose.lower().placing());
                case "front upper wishbone" -> placed(is, pose.upper().placing());
                case "front damper", "front coil spring" -> placed(is, damper.placing());
                case "front tie rod" -> placed(is, rod.placing());
                default -> is;
            });
            if (p.side() != Side.RIGHT) {
                all.put(name + ", from the left", placed(is, new Moved(v -> new Vec3(-v.x(), v.y(), v.z())).placing()));
            }
        });
        assertTrue(all.keySet().containsAll(Set.of("front tie rod", "front damper", "front damper bolt",
                "front lower wishbone", "front upper wishbone")), "all that moves is there");
        return all;
    }

    /** What went from {@code a} to {@code b}, now with that end at {@code c} and pointing at {@code d}. */
    private Moved swung(final Vec3 a, final Vec3 b, final Vec3 c, final Vec3 d) {
        final Vec3 about = b.minus(a).unit().cross(d.minus(c).unit());
        if (about.length() < 1e-9) {
            return new Moved(p -> p.minus(a).plus(c));
        }
        final Hinge tip = new Hinge(new Vec3(0, 0, 0), about.unit());
        return new Moved(p -> tip.turned(p.minus(a), Math.asin(about.length())).plus(c));
    }

    private String met(final Mesh half, final String name, final Mesh other) {
        final double both = new Shared(half, other, FINE).volume();
        return both <= 0.05 ? "" : name + ": " + Math.round(both * 10) / 10.0;
    }

    private Mesh placed(final Mesh mesh, final Mat4 to) {
        return new Merged(List.of(new Merged.Placed(mesh, to))).mesh();
    }
}
