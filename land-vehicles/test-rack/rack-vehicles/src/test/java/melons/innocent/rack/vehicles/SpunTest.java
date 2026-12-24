package melons.innocent.rack.vehicles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Driver;
import melons.innocent.extended.running.Going;
import melons.innocent.extended.running.Lever;
import melons.innocent.extended.running.Works;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Spinning;
import melons.innocent.extended.travel.Turns;
import melons.innocent.frame.driveline.Chassis;
import melons.innocent.frame.driveline.Offered;
import melons.innocent.frame.driveline.RearDrive;
import melons.innocent.frame.driveline.TurningParts;
import melons.innocent.frame.spec.FrameSize;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.PartAt;
import melons.innocent.rack.loads.Weighed;
import melons.innocent.rack.spec.Heights;
import melons.innocent.rack.spec.RackFigures;
import melons.innocent.rack.spec.RackSize;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Either pickup's turning parts on the rack: each about its own middle, as fast as what turns it has it. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SpunTest {

    private static final double STEP = 1.0 / 120;
    private static final Weighed.Cargo NONE = new Weighed.Cargo(0, 0, 0);

    private final Map<FrameSize, On> made = new EnumMap<>(FrameSize.class);

    /** A pickup of one size on the rack, made once. */
    private record On(PickupOnRack pickup, StoodOn on, Assembled built, Spun spun, OnBelts belts) {
    }

    private On on(final FrameSize size) {
        return made.computeIfAbsent(size, s -> {
            final RackFigures figures = RackSize.LIGHT.figures();
            final PickupOnRack pickup = new PickupOnRack(new Chassis(new PickupFrame(s), new Offered(s).engines()
                    .getLast(), new Offered(s).springs().getFirst()).made());
            final StoodOn on = new StoodOn(pickup, figures);
            return new On(pickup, on, on.assembled(), new Spun(pickup, on, figures), new OnBelts(pickup, figures));
        });
    }

    /** What turns is there, and goes round itself: as far from its axis after as before, its middle where it was. */
    @ParameterizedTest
    @EnumSource(FrameSize.class)
    void eachAboutItsOwnMiddle(final FrameSize size) {
        final On is = on(size);
        final Map<String, PartAt> parts = new HashMap<>();
        is.built().placed().keySet().forEach(p -> parts.put(p.said(), p));
        assertEquals(size == FrameSize.LIGHT ? 7 + 2 + 12 + 8 : 8 + 2 + 4 + 4 + 12 + 8, is.spun().spinning().size());
        for (final Spinning each : is.spun().spinning()) {
            final PartAt part = parts.get(each.part());
            assertTrue(part != null, each.part() + " is a part of it");
            final Vec3 at = is.built().at(part);
            final Vec3 way = each.about().way().unit();
            final Mesh form = part.shape().form();
            // a round part's furthest points are all round its axis, so what is as far each way is about it
            for (final Vec3 across : List.of(square(way), way.cross(square(way)))) {
                double most = -1e9;
                double least = 1e9;
                for (final Vec3 p : form.points()) {
                    final double off = p.plus(at).minus(each.about().at()).dot(across);
                    most = Math.max(most, off);
                    least = Math.min(least, off);
                }
                assertEquals(0, most + least, 0.04 * (most - least) + 0.05, each.part() + " round its middle");
            }
        }
    }

    /** Each wheel up another way: a part that has turned is still where the axle has let it to. */
    @ParameterizedTest
    @EnumSource(FrameSize.class)
    void turnedWhereItsWheelHasGot(final FrameSize size) {
        final On is = on(size);
        final StoodOn.Found found = found(is, new Heights(2).left(0, 10).right(1, -8));
        final Posture still = is.spun().turned(found, new Turns());
        still.parts().forEach((name, placed) -> {
            if (placed.form().isEmpty()) {
                final Vec3 any = new Vec3(3, 40, -7);
                assertEquals(0, placed.moved().of(any).minus(found.posture().parts().containsKey(name)
                        ? found.posture().parts().get(name).moved().of(any) : any).length(), 1e-6, name);
            } else {
                assertEquals(0, furthest(points(is, name, placed), points(is, name, found.posture().parts()
                        .get(name))), 0.01, name);
            }
        });
        final Turns quarter = new Turns(Map.of("left front wheel", 0.25, RearDrive.SHAFT, 0.25));
        final Posture turned = is.spun().turned(found, quarter);
        final Vec3 middle = is.spun().spinning().stream().filter(s -> s.part().equals("left front wheel")).findFirst()
                .orElseThrow().about().at();
        final Vec3 top = middle.plus(new Vec3(0, 20, 0));
        final Posture.Placed was = still.parts().get("left front wheel");
        final Posture.Placed now = turned.parts().get("left front wheel");
        assertEquals(0, was.moved().of(middle).minus(now.moved().of(middle)).length(), 1e-6);
        assertTrue(now.moved().of(top).z() > now.moved().of(middle).z() + 19, "its top goes ahead");
    }

    /**
     * Gears, shafts, wheels and belts agree: so many turns of the engine for each of a wheel, as the gear in has it.
     */
    @ParameterizedTest
    @EnumSource(FrameSize.class)
    void theEngineAndItsWheelsAsItsGearHasThem(final FrameSize size) {
        final On is = on(size);
        final StoodOn.Found found = found(is, new Heights(2));
        for (final Axles axles : Axles.values()) {
            final Going going = driven(is, found, axles, 12);
            final Works works = is.pickup().works();
            final Map<String, Double> speeds = is.belts().speeds(going, found.resting());
            assertTrue(going.box().locked() && !going.box().changing() && going.kmh() > 20, going.toString());
            final double wheel = speeds.get("right rear wheel");
            assertEquals(works.gearing().ratio(going.box().next()) * works.gearing().behind(axles),
                    speeds.get("crank") / wheel, 0.02, "through the gear it is in, and " + axles);
            final double rear = size == FrameSize.LIGHT ? 4.10 : 41.0 / 11;
            assertEquals(rear, speeds.get(RearDrive.SHAFT) / wheel, 1e-9);
            assertEquals(axles == Axles.REAR ? 0 : wheel, speeds.get("left front" + TurningParts.INNER), 1e-9);
            assertEquals(axles == Axles.REAR ? 0 : speeds.get(RearDrive.SHAFT), speeds.get("front propeller shaft"));
            assertEquals(wheel, speeds.get("left front wheel"), 1e-9, "the belts all go together");
            assertEquals(is.pickup().stance().feet().getLast().radius() / 5.1, speeds.get("left front belt") / wheel,
                    1e-6);
            System.out.printf(Locale.ROOT, "%s: gear %s, %.0f km/h, engine %.0f, shaft %.0f, wheels %.0f a minute%n",
                    axles, going.box().shown(), going.kmh(), speeds.get("crank"), speeds.get(RearDrive.SHAFT), wheel);
        }
    }

    /**
     * One rear wheel of the light one, on its coils, let off its belt: it turns twice as fast in the air. The heavy
     * one's live axles keep all of its wheels down.
     */
    @Test
    void aWheelOffItsBelt() {
        final On is = on(FrameSize.LIGHT);
        final StoodOn.Found found = found(is, new Heights(2).left(1, -20).right(0, -20));
        assertTrue(found.resting().left().getLast().lifted(), "off it");
        final Going going = driven(is, found, Axles.REAR, 3);
        final Map<String, Double> speeds = is.belts().speeds(going, found.resting());
        final double axle = is.pickup().works().wheels(going.speed());
        assertEquals(2 * axle, speeds.get("left rear wheel"), 1e-9);
        assertEquals(0, speeds.get("right rear wheel"));
        assertEquals(0, speeds.get("right rear belt"));
        assertEquals(0, speeds.get("left front wheel"));
        assertTrue(axle > 100, "nothing holds it back");
    }

    /** Found often enough to be asked for each frame. */
    @ParameterizedTest
    @EnumSource(FrameSize.class)
    void quickEnoughForEachFrame(final FrameSize size) {
        final On is = on(size);
        final StoodOn.Found found = found(is, new Heights(2));
        long least = Long.MAX_VALUE;
        for (int k = 0; k < 200; k++) {
            final long began = System.nanoTime();
            is.spun().turned(found, new Turns(Map.of(RearDrive.SHAFT, k * 0.01, TurningParts.CRANK, k * 0.01)));
            least = Math.min(least, System.nanoTime() - began);
        }
        System.out.printf(Locale.ROOT, "turned in %.2f ms%n", least / 1e6);
        assertTrue(least < 5e6, "a frame's worth: " + least);
    }

    private StoodOn.Found found(final On is, final Heights heights) {
        return is.on().found(new StoodOn.Tried(heights, false, NONE));
    }

    private Going driven(final On is, final StoodOn.Found found, final Axles axles, final double seconds) {
        final Works works = is.pickup().works();
        Going going = new Going();
        for (int k = 0; k < (seconds + 3) / STEP || going.box().changing(); k++) {
            final double now = k * STEP;
            going = works.stepped(going, new Driver(true, now < 3 ? 0 : 0.4, now < 3 ? 1 : 0, now < 1.5 ? Lever.P
                    : Lever.D, 0, axles), is.belts().road(found.resting(), NONE, going.box().axles()), STEP);
        }
        return going;
    }

    /** Where the points of part {@code name} are, {@code placed} so. */
    private List<Vec3> points(final On is, final String name, final Posture.Placed placed) {
        final PartAt part = is.built().placed().keySet().stream().filter(p -> p.said().equals(name)).findFirst()
                .orElseThrow();
        final Vec3 at = placed.form().isPresent() ? new Vec3(0, 0, 0) : is.built().at(part);
        return placed.form().orElseGet(() -> part.shape().form()).points().stream().map(p -> placed.moved().of(
                p.plus(at))).toList();
    }

    /** How far the furthest of {@code now}'s points is from where it was. */
    private double furthest(final List<Vec3> now, final List<Vec3> was) {
        double off = 0;
        assertEquals(was.size(), now.size());
        for (int k = 0; k < was.size(); k++) {
            off = Math.max(off, now.get(k).minus(was.get(k)).length());
        }
        return off;
    }

    private Vec3 square(final Vec3 way) {
        return way.cross(Math.abs(way.y()) < 0.9 ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0)).unit();
    }
}
