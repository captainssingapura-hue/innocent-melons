package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Tipped;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.core.Side;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.moving.Moved;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The front anti-roll bar and the front bump stops: the bar's links as long as they are wherever the wheels go, it and
 * they clear of all that moves near them; and each stop left alone in ordinary travel and squeezed at the end of it.
 */
class FrontBarTest {

    private static final double FINE = 0.25;
    /** How much of a link's pin is let into the rubber it turns in, which gives as the wishbone leans. */
    private static final Map<String, Double> GIVEN = Map.of("front anti-roll bar link in front lower wishbone", 0.7,
            "front anti-roll bar in front anti-roll bar link", 0.2);
    private static final String BAR = "front anti-roll bar";
    private static final String LINK = "front anti-roll bar link";
    private static final Set<String> TURNED = Set.of("front wheel carrier", "front hub", "front brake shield",
            "front brake disc", "front brake caliper", "front wheel", "front tyre");
    private final FrontPoints points = new FrontPoints(new PickupFrame());
    private final AntiRollBar bar = new AntiRollBar(points);
    private final Assembled made = new RollingFrame(new PickupFrame()).assembled();

    @Test
    void itsLinksAsLongAsTheyAre() {
        for (int up = -10; up <= 10; up++) {
            final Moved lower = new FrontTravel(points).at(up, 0).lower();
            final Vec3 top = bar.arm(lower).of(bar.end());
            final Vec3 foot = lower.of(points.antiRollLink());
            assertEquals(13, top.minus(foot).length(), 1e-9);
            assertEquals(0, bar.linked(lower).of(bar.end()).minus(top).length(), 1e-6);
            assertTrue(foot.minus(top).unit().y() < -0.95, "hanging nearly straight down");
        }
    }

    @ParameterizedTest
    @CsvSource({"0,0", "0,6", "0,-6", "10,0", "10,6", "10,-6", "-10,0", "-10,6", "-10,-6"})
    void clearOfEverythingWithTheWheelUpDownAndTurned(final double up, final double rack) {
        final Map<String, Mesh> now = posed(up, rack);
        assertEquals(List.of(), now.keySet().parallelStream().filter(n -> !n.equals(BAR) && !n.equals(LINK))
                .flatMap(n -> Stream.of(met(now, BAR, n), met(now, LINK, n))).filter(Objects::nonNull).sorted()
                .toList());
        assertNull(met(now, BAR, LINK));
    }

    @Test
    void itsStopsSqueezedOnlyAtTheEndOfTheTravel() {
        final CoilOver over = new CoilOver(points, new Shapes(12));
        final FrontTravel travel = new FrontTravel(points);
        for (int up = -10; up <= 7; up++) {
            assertEquals(0, over.squeezed(travel.at(up, 0).damper()), "left alone at " + up);
        }
        final double most = over.squeezed(travel.at(10, 0).damper());
        assertTrue(most > 0.1 && most < 0.4, "squeezed by " + most);
    }

    /** Every part near the front axle on the right, where it is now. */
    private Map<String, Mesh> posed(final double up, final double rack) {
        final FrontTravel.Pose pose = new FrontTravel(points).at(up, rack);
        final Moved rod = swung(points.rackEnd(), points.tieRodOuter(), points.rackEnd().plus(new Vec3(rack, 0, 0)),
                pose.wheel().of(points.tieRodOuter()));
        final Moved damper = swung(points.damperFoot(), points.damperTop(), pose.lower().of(points.damperFoot()),
                points.damperTop());
        final Map<String, Mesh> all = new TreeMap<>();
        made.placed().forEach((p, at) -> {
            final String name = p.part().name();
            if (p.side() == Side.LEFT || at.z() < -60) {
                return;
            }
            final Mesh is = moved(p.shape().form(), new Mat4(at));
            all.put(name, TURNED.contains(name) ? moved(is, pose.wheel().placing()) : switch (name) {
                case "front lower wishbone", "front damper bolt" -> moved(is, pose.lower().placing());
                case "front upper wishbone" -> moved(is, pose.upper().placing());
                case "front damper", "front coil spring" -> moved(is, damper.placing());
                case "front tie rod" -> moved(is, rod.placing());
                case BAR -> moved(is, bar.arm(pose.lower()).placing());
                case LINK -> moved(is, bar.linked(pose.lower()).placing());
                default -> is;
            });
        });
        assertTrue(all.keySet().containsAll(Set.of(BAR, LINK, "front tie rod", "front lower wishbone")));
        return all;
    }

    /** What went from {@code a} to {@code b}, now with that end at {@code c} and pointing at {@code d}. */
    private Moved swung(final Vec3 a, final Vec3 b, final Vec3 c, final Vec3 d) {
        final Vec3 on = c.minus(a);
        final Moved tipped = new Tipped(a, b, d.minus(on)).moved();
        return new Moved(p -> tipped.of(p).plus(on));
    }

    private String met(final Map<String, Mesh> now, final String a, final String b) {
        final double both = new Shared(now.get(a), now.get(b), FINE).volume();
        return both <= GIVEN.getOrDefault(a + " in " + b, 0.05) ? null : a + " in " + b + ": "
                + Math.round(both * 10) / 10.0;
    }

    private Mesh moved(final Mesh mesh, final Mat4 to) {
        return new Merged(List.of(new Merged.Placed(mesh, to))).mesh();
    }
}
