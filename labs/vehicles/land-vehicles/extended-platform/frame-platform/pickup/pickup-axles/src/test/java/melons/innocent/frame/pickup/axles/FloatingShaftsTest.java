package melons.innocent.frame.pickup.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.axles.AxleGears;
import melons.innocent.frame.axles.FullFloat;
import melons.innocent.frame.axles.GearCase;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.frame.pickup.spec.RearKind;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Shared;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.moving.Moved;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What drives the heavy pickup's rear wheels: a shaft each side from the gears to the hub's face, clear of the axle,
 * the wheel's carrier, the hub and all else as the axle goes up, down and leans; its gears meeting, geared as is
 * published and turning the wheels ahead; the propeller shaft bolted on where it was; and none of it in the light one.
 */
@Tag("slow")
class FloatingShaftsTest {

    private static final double FINE = 0.2;
    private static final double NONE = 0.05;
    private static final List<String> INSIDE = List.of("right rear axle shaft", "left rear axle shaft", "rear pinion",
            "rear crown wheel");

    private final LeafPoints points = new LeafPoints(new PickupFrame(FrameSize.HEAVY));
    private final FullFloat size = points.drive().orElseThrow();
    private final Shapes shapes = new Shapes(24);
    private final AxleGears gears = new AxleGears(points.geared(size), shapes);
    private final RollingFrame rolling = new RollingFrame(new PickupFrame(FrameSize.HEAVY));
    private final Map<String, Mesh> standing = standing();

    private Map<String, Mesh> standing() {
        final Map<String, Mesh> all = new LinkedHashMap<>();
        rolling.assembled().placed().forEach((p, at) -> {
            if (at.z() < -200) {
                all.put(p.said(), moved(p.shape().form(), new Moved(q -> q.plus(at))));
            }
        });
        return all;
    }

    @Test
    void fromTheGearsToTheHubsFace() {
        final Part shaft = new FloatingShafts(points, size, shapes).shaft();
        final Vec3 along = shaft.point("hub").at().minus(shaft.point("gears").at());
        final Vec3 whole = points.hubFace().minus(points.middle());
        assertEquals(0, along.plus(new Vec3(size.inner(), 0, 0)).minus(whole).length(), 1e-9);
        assertTrue(standing.keySet().containsAll(INSIDE), standing.keySet().toString());
    }

    /** Its wheels are bolted 40 mm out, front and rear, so its shafts are as long as the right one is listed. */
    @Test
    void asLongAsListedToHubsAsFarOutAsTheFactorys() {
        final LiveFrontPoints front = new LiveFrontPoints(new PickupFrame(FrameSize.HEAVY));
        assertEquals(4, points.hubFace().x() - points.wheel().x(), 1e-9);
        assertEquals(4, front.hubFace().x() - front.wheel().x(), 1e-9);
        final Part shaft = new FloatingShafts(points, size, shapes).shaft();
        assertEquals(87.6, shaft.point("hub").at().minus(shaft.point("gears").at()).length(), 0.2);
    }

    @Test
    void eachClosed() {
        Stream.of(new FloatingShafts(points, size, shapes).shaft(), gears.pinion(), gears.crown(),
                new LiveAxle(points, shapes).part())
                .forEach(p -> assertEquals(0, new Closing().open(p.form()), p.name()));
    }

    @ParameterizedTest
    @CsvSource({"0,0", "-10,-10", "10,10", "8,-8", "-8,8"})
    void clearAsTheAxleGoesUpAndDown(final double left, final double right) {
        final Map<String, Mesh> now = new LinkedHashMap<>(standing);
        rolling.rear().posed(left, right).parts().forEach((name, at) -> {
            assertTrue(standing.containsKey(name), name);
            now.put(name, moved(at.form().orElseGet(() -> standing.get(name)), at.moved()));
        });
        assertEquals(List.of(), INSIDE.parallelStream().flatMap(a -> now.keySet().stream()
                .filter(b -> !INSIDE.contains(b) || a.compareTo(b) < 0)
                .filter(b -> new Shared(now.get(a), now.get(b), FINE).volume() > NONE)
                .map(b -> a + " in " + b)).toList());
    }

    /** The propeller shaft goes round as the engine does, its top to the left: it pushes the crown wheel down. */
    @Test
    void itsGearsMeetingAndTurningItsWheelsAhead() {
        assertEquals(3.73, size.gears().ratio(), 0.01);
        final Mesh pinion = standing.get("rear pinion");
        final Mesh crown = standing.get("rear crown wheel");
        assertEquals(0, new Shared(pinion, crown, FINE).volume(), 1e-9);
        final double rim = crown.points().stream().filter(p -> p.minus(points.middle()).z() > 12.9)
                .mapToDouble(Vec3::x).average().orElseThrow();
        final Vec3 meet = new Vec3(Math.signum(rim), 0, 0);
        final Mesh nearer = moved(crown, new Moved(p -> p.minus(meet.times(0.3))));
        assertTrue(new Shared(pinion, nearer, 0.1).volume() > 0, "a gap between them as wide as their teeth");
        final Vec3 pushed = new Vec3(0, 0, 1).cross(meet);
        final Vec3 ahead = new Vec3(1, 0, 0).cross(new Vec3(0, 0, 1));
        assertTrue(pushed.dot(ahead) > 0, "the crown wheel's front goes down as the wheels roll ahead");
    }

    @Test
    void thePropellerShaftBoltedToItsPinion() {
        final Flange held = rolling.rear().flange(0);
        final Part pinion = gears.pinion();
        final Vec3 along = pinion.point("propeller shaft").at().minus(pinion.point("case").at());
        final Vec3 from = new GearCase(points.geared(size), shapes).held();
        assertEquals(0, from.plus(along).minus(held.at()).length(), 1e-9);
        assertEquals("rear pinion", rolling.rear().driven());
    }

    @Test
    void noneInTheLightOne() {
        final PickupFrame light = new PickupFrame(RearKind.LEAF);
        assertTrue(new LeafPoints(light).drive().isEmpty());
        assertTrue(new RollingFrame(light).assembled().placed().keySet().stream()
                .noneMatch(p -> INSIDE.contains(p.said())));
    }

    private Mesh moved(final Mesh mesh, final Moved by) {
        return new Mesh(mesh.points().stream().map(by::of).toList(), mesh.facings().stream().map(by::turned).toList(),
                mesh.corners());
    }
}
