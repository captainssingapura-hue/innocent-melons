package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Closing;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Weighing;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.parts.StarterMotor;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What is outside the truck's diesel: each part closed, of its kind and on the rest of the engine; as large and about
 * as heavy as is published or listed; its flywheel turning clear of what it is in; and nothing of it in anything else.
 */
class OutsideTest {

    private final DieselFigures six = new TruckDiesels().six();
    private final OutsideFigures figures = new TruckOutsides().six();
    private final GearLayout layout = new GearLayout(new HeadPlan(six, new TruckHeads().six()),
            new TruckGears().six());
    private final DieselSoFar whole = new DieselSoFar(new TruckBuilds().six());
    private final Assembled built = new Assembly(whole.platform()).assembled();
    private final List<Part> parts = built.placed().keySet().stream().map(PartAt::part).toList();
    private final List<Part> outside = parts.stream().filter(whole.outside()::has).toList();

    @Test
    void elevenPartsOnTheRestOfItClosedAndOfAKind() {
        assertEquals(List.of(), built.problems(1e-6));
        built.placed().values().forEach(at -> assertEquals(0, at.length(), 1e-9));
        assertEquals(11, outside.size());
        for (final Part part : outside) {
            assertTrue(part.kind().isPresent(), part.name() + " of no kind");
            assertEquals(0, new Closing().open(part.form()), part.name() + " open");
        }
        assertEquals(2, outside.stream().filter(whole::moves).count(), "its flywheel and its ring");
    }

    @Test
    void aboutAsHeavyAsSuchPartsAreListed() {
        for (final Map.Entry<String, List<Double>> listed : Map.ofEntries(Map.entry("flywheel", List.of(35.0, 43.0)),
                Map.entry("flywheel housing", List.of(21.0, 27.0)), Map.entry("oil pan", List.of(12.0, 19.0)),
                Map.entry("air compressor", List.of(15.0, 22.0)), Map.entry("fuel pump", List.of(13.0, 18.0)),
                Map.entry("oil pump", List.of(2.0, 6.0)),
                Map.entry("starter", List.of(14.0, 16.4))).entrySet()) {
            final double weighs = new Weighing().kilograms(named(listed.getKey()));
            assertTrue(weighs > listed.getValue().getFirst() && weighs < listed.getValue().getLast(),
                    listed.getKey() + " " + weighs);
        }
    }

    @Test
    void asLargeAsIsPublished() {
        final double low = size(parts, Vec3::y, -1);
        assertEquals(137.3, size(parts, Vec3::y, 1) + low, 3, "how high it is");
        assertTrue(size(parts, Vec3::x, 1) + size(parts, Vec3::x, -1) < 110.7, "no wider than with its turbine");
        assertEquals(360, figures.driven().air().swept(), 2, "a compressor's air");
        assertEquals(48.58, 2 * figures.wheel().ring().reach(), 1e-9);
        final List<Part> pan = List.of(named("oil pan"));
        assertEquals(111.1, size(pan, Vec3::z, 1) + size(pan, Vec3::z, -1), 1.5);
        assertEquals(41.1, size(pan, Vec3::x, 1) + size(pan, Vec3::x, -1), 0.1);
        assertEquals(38.1, size(pan, Vec3::y, -1) + size(pan, Vec3::y, 1), 0.01);
    }

    /** At rest its small gear is short of the ring; pushed on it meets that tooth to tooth, in the housing's pocket. */
    @Test
    void itsStarterReachesTheRing() {
        final Part starter = named("starter");
        final Part ring = named("starter ring");
        final RearCasting.Seat seat = figures.rear().seat();
        final Vec3 gear = starter.point("gear").at();
        final StarterMotor.Gear made = figures.start().gear();
        assertEquals((160 + 12) * figures.wheel().ring().module() / 2, Math.hypot(gear.x(), gear.y()), 1e-9);
        final double short1 = gear.z() - made.wide() / 2 - ring.point("front").at().z();
        assertTrue(short1 > 0.1 && short1 < 1, "short of it by " + short1);
        assertTrue(seat.pocket().v() < ring.point("front").at().z() - made.wide(), "room to go on");
        assertTrue(seat.pocket().u() > made.reach() + 0.3);
        assertEquals(42, figures.start().motor().v() + figures.start().ears().thick() + made.end(), 1e-9);
        assertTrue(!whole.moves(starter));
    }

    @Test
    void theFlywheelTurnsInItsHousing() {
        final RearCasting.Bell bell = figures.rear().bell();
        assertTrue(figures.wheel().ring().reach() < bell.bore() - 0.5);
        final Part wheel = named("flywheel");
        final double disc = wheel.point("ring").at().z() + figures.wheel().set();
        assertTrue(disc < figures.rear().deep() - figures.rear().rear() - 0.2, "behind the case's rear");
        assertTrue(wheel.point("clutch").at().z() > bell.to(), "inside the bell");
        assertTrue(figures.wheel().boss().u() < figures.rear().hole());
        for (final double turned : List.of(40.0, 400.0)) {
            final Mat4 bolt = whole.moved(wheel, turned).times(new Mat4(new Vec3(10, 0, 0)));
            assertEquals(10 * Math.cos(Math.toRadians(turned)), bolt.at(0, 3), 1e-9);
            assertEquals(10 * Math.sin(Math.toRadians(turned)), bolt.at(1, 3), 1e-9);
        }
    }

    @Test
    void everyGearInsideTheCaseAsFarFromItAsItShouldBe() {
        final GearRound round = new GearRound(layout);
        for (final Gearing gear : List.of(layout.crank(), layout.oil(), layout.first(), layout.compressor(),
                layout.second(), layout.fuel(), layout.third())) {
            within(gear, round.inside(round.lower()), 0.2);
        }
        for (final Gearing gear : List.of(layout.camshaft(true), layout.camshaft(false))) {
            within(gear, round.inside(round.upper()), 0.2);
        }
    }

    private void within(final Gearing gear, final List<Spot> inside, final double clear) {
        final double tip = gear.toothed(0, 0.4, 24).tip();
        for (int i = 0; i < inside.size(); i++) {
            final Spot a = inside.get(i);
            final Spot b = inside.get((i + 1) % inside.size());
            assertTrue(a.turn(b, gear.at()) / a.distance(b) > tip + clear, gear + " by " + a);
        }
    }

    @Test
    void nothingOfItInAnythingElse() {
        assertEquals(List.of(), new Clashing(whole, parts, outside).found());
    }

    /** How far {@code some} reach the way {@code along} says, or the other way ({@code side} -1). */
    private double size(final List<Part> some, final ToDoubleFunction<Vec3> along, final int side) {
        return some.stream().flatMap(p -> p.form().points().stream()).mapToDouble(p -> side * along.applyAsDouble(p))
                .max().orElseThrow();
    }

    private Part named(final String called) {
        return parts.stream().filter(p -> p.name().equals(six.name() + " " + called)).findFirst().orElseThrow();
    }
}
