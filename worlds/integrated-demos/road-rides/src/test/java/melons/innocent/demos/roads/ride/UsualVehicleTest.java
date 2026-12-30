package melons.innocent.demos.roads.ride;

import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.texture.touch.Touches;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.offroad.Wheel;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.vehicles.mocks.Design;
import melons.innocent.vehicles.mocks.Drawn;
import melons.innocent.vehicles.mocks.Shape;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What there is no model of yet is driven from what is usual of its kind: it stands, goes, turns and stops. */
class UsualVehicleTest {

    private static final double CM = 100;
    /** Each kind, and about how fast it goes at the most, in metres a second. */
    private final Map<Leaf<?>, Double> kinds = Map.of(new Vehicles.Truck(), 25.0, new Vehicles.Bus(), 22.0,
            new Vehicles.FarmTractor(), 14.0, new Vehicles.Quad(), 30.0, new Vehicles.Motorcycle(), 61.0,
            new Vehicles.SidecarOutfit(), 45.0, new Vehicles.MicroVan(), 39.0, new Vehicles.Trike(), 50.0);

    /** Whoever holds those keys for so many seconds each, one after the other. */
    private record Holding(List<Set<String>> keys, double each) implements Source {

        @Override
        public Step step(final long step, final int left) {
            final int now = (int) Math.min(keys.size() - 1, (step - 1) / (each * Ridable.RATE));
            return new Step(keys.get(now), List.of(), 0, 0, false, 0, 0, false);
        }

        @Override
        public boolean over(final long steps) {
            return steps >= length();
        }

        @Override
        public long length() {
            return Math.round(keys.size() * each * Ridable.RATE);
        }

        @Override
        public boolean ends() {
            return true;
        }
    }

    /** One of {@code kind} on level ground, once each of {@code keys} has been held so many seconds. */
    private Rough driven(final Leaf<?> kind, final double each, final List<Set<String>> keys) {
        return driven(new UsualVehicle(kind), each, keys);
    }

    private Rough driven(final Driveable one, final double each, final List<Set<String>> keys) {
        final Scene level = new Scene().changes().rooted(Stacked.LAND, new Plain(new Bounds(new Spot(-3e5, -1e3, -3e5),
                new Spot(3e5, 0, 3e5))), new Frame()).scene();
        final Controls controls = new Controls(new Garage(one));
        final SetDown down = new SetDown(one, new Frame(), false, new Around(() -> level,
                new Touches().table(), controls, new GroundIs("dry")), (x, z) -> 0);
        final RoughDriven run = new RoughDriven(new Holding(keys, each), Optional.empty(), Optional.empty(), down,
                controls, now -> { });
        while (!run.over()) {
            run.stepped(1.0 / 60);
        }
        return run.now();
    }

    @Test
    void eachStandsOnAllItsWheels() {
        kinds.keySet().forEach(kind -> {
            final Rough it = driven(kind, 3, List.of(Set.of()));
            assertTrue(it.wheels().stream().allMatch(Wheel::stands), kind.title());
            assertEquals(1, it.over().up(), 1e-3, kind.title());
            assertEquals(0, it.moves().goes().length(), 0.02, kind.title());
        });
    }

    @Test
    void eachGoesAsFastAsItsKindIsLetAndStops() {
        kinds.forEach((kind, most) -> {
            final double fast = driven(kind, 40, List.of(Set.of("W"))).speed();
            assertTrue(fast > 0.8 * most && fast <= 1.01 * most, kind.title() + " at " + fast);
            assertEquals(0, driven(kind, 10, List.of(Set.of("W"), Set.of("S"), Set.of())).speed(), 0.05, kind
                    .title());
        });
    }

    @Test
    void eachTurnedHardAtSpeedStaysOnItsWheels() {
        kinds.keySet().stream().filter(kind -> !kind.equals(new Vehicles.Motorcycle())).forEach(kind -> {
            // for long enough that a tail sliding out slowly would have come round
            final Rough it = driven(kind, 12, List.of(Set.of("W"), Set.of("W", "D")));
            assertTrue(it.over().up() > 0.95, () -> kind.title() + " leans " + it.over());
            assertTrue(it.nought().across() > 10, () -> kind.title() + " went to its right: " + it.nought());
            assertTrue(it.speed() > 0.9 * it.moves().goes().length() && it.speed() > 10, () -> kind.title()
                    + " goes where it points: " + it.speed() + " of " + it.moves().goes().length());
        });
    }

    @Test
    void whatTipsSoonIsNotSteeredOver() {
        for (final Design design : Design.values()) {
            if (design.proxy().sheet().carried() instanceof Carried.OnWings) {
                continue;
            }
            final Rough it = driven(new UsualVehicle(design.proxy()), 8, List.of(Set.of("W"), Set.of("W", "D"), Set.of(
                    "W", "A")));
            assertTrue(it.over().up() > 0.95, () -> design.title() + " leans " + it.over());
            assertTrue(Math.hypot(it.nought().across(), it.nought().along()) > 50 && it.speed() > 10, () ->
                    design.title() + " went to " + it.nought());
        }
    }

    /** Its keys take it up, hold it there and bring it down again, the same as anything else is driven by. */
    @Test
    void aGyroplaneIsFlownByTheSameKeys() {
        final Leaf<?> kind = new Vehicles.Gyroplane();
        assertTrue(driven(kind, 3, List.of(Set.of())).wheels().stream().allMatch(Wheel::stands));
        final Rough up = driven(kind, 13, List.of(Set.of("W"), Set.of("W"), Set.of("D")));
        assertTrue(up.nought().up() > 5 && up.standing() == 0, () -> "up at " + up.nought());
        assertTrue(up.ahead().across() > 0.5 || up.ahead().along() < 0, () -> "turned to " + up.ahead());
        final Rough down = driven(kind, 12, List.of(Set.of("W"), Set.of("W"), Set.of("S"), Set.of("S"), Set.of("S")));
        assertEquals(0, down.nought().up(), 0.1);
        assertEquals(1, down.over().up(), 1e-2);
        assertEquals(0, down.moves().goes().length(), 0.05);
    }

    private List<WithTrailer> drawing() {
        return List.of(new WithTrailer(Design.AMERICAN_TRACTOR, Drawn.AMERICAN_TRAILER), new WithTrailer(
                Design.EUROPEAN_TRACTOR, Drawn.EUROPEAN_TRAILER), new WithTrailer(Design.AMERICAN_TRUCK,
                        Drawn.DECK_TRAILER));
    }

    @Test
    void aTrailerStandsStraightBehindWhatDrawsIt() {
        for (final WithTrailer one : drawing()) {
            final Rough it = driven(one, 3, List.of(Set.of()));
            it.all().forEach(each -> {
                assertTrue(each.wheels().stream().allMatch(Wheel::stands), () -> one + " " + each.nought());
                assertEquals(1, each.over().up(), 1e-3);
                assertEquals(0, each.moves().goes().length(), 0.02);
            });
            assertEquals(0, it.behind().orElseThrow().swung(it), 0.01);
        }
    }

    /** Round a bend as hard as its keys ask, and then its brakes full on in it. */
    @Test
    void aTrailerFollowsRoundABendAndDoesNotComeRoundWhenBraked() {
        for (final WithTrailer one : drawing()) {
            final Rough bent = driven(one, 8, List.of(Set.of("W"), Set.of("W", "D")));
            bent.all().forEach(each -> assertTrue(each.over().up() > 0.98, () -> "leans " + each.over()));
            assertTrue(bent.speed() > 10 && bent.nought().across() > 20, () -> "went to " + bent.nought());
            final Rough stopped = driven(one, 8, List.of(Set.of("W"), Set.of("W", "D"), Set.of("S")));
            assertEquals(0, stopped.speed(), 0.1);
            assertTrue(Math.abs(stopped.behind().orElseThrow().swung(stopped)) < Math.toRadians(20), () -> "folded to "
                    + stopped.behind().orElseThrow().swung(stopped));
        }
    }

    @Test
    void aMotorcycleLeansIntoItsTurnAndComesUpOutOfIt() {
        final List<Set<String>> into = List.of(Set.of("W"), Set.of("W", "D"));
        final Rough bent = driven(new Vehicles.Motorcycle(), 5, into);
        final double right = bent.over().dot(new Spot(0, 1, 0).cross(bent.ahead()).unit());
        assertTrue(right > 0.15 && right < 0.55, () -> "leant to the side it turns to: " + right);
        assertEquals(1, driven(new Vehicles.Motorcycle(), 5, List.of(Set.of("W"), Set.of("W", "D"), Set.of("W"))).over()
                .up(), 0.02);
    }

    @Test
    void aSidecarIsHeldAgainstWhatPullsItAside() {
        final Rough it = driven(new Vehicles.SidecarOutfit(), 3, List.of(Set.of("W")));
        assertTrue(Math.abs(it.nought().across()) < 0.12 * it.nought().along(), () -> "went to " + it.nought());
    }

    /** Where a rider is drawn, their eyes are what is seen from; of a crew, those of whoever flies it. */
    @Test
    void aRiderSeesFromTheirOwnEyes() {
        final List<UsualVehicle> all = new ArrayList<>(kinds.keySet().stream().map(UsualVehicle::new).toList());
        List.of(Design.values()).forEach(design -> all.add(new UsualVehicle(design.proxy())));
        List.of(new Vehicles.Helicopter(), new Vehicles.TandemHelicopter(), new Vehicles.CoaxialHelicopter(), new
                Vehicles.Aeroplane(), new Vehicles.TiltRotor(), new Vehicles.Airship()).forEach(kind -> all.add(new UsualVehicle(kind)));
        int ridden = 0;
        for (final UsualVehicle one : all) {
            final List<Vec3> drawn = one.parts().shapes().values().stream().filter(shape -> shape.sort() == Shape.Sort
                    .EYES).map(shape -> shape.mesh().points().stream().reduce(new Vec3(0, 0, 0), Vec3::plus).times(1.0
                            / shape.mesh().points().size()).plus(shape.at())).toList();
            if (!drawn.isEmpty()) {
                assertEquals(0, drawn.stream().mapToDouble(eyes -> eyes.minus(one.eyes().ahead()).length()).min()
                        .orElseThrow(), 3, one.kind().title());
                ridden++;
            }
        }
        assertEquals(14, ridden);
    }

    @Test
    void whoeverDrivesItSitsInItsCabOrOnIt() {
        kinds.keySet().forEach(kind -> {
            final UsualVehicle it = new UsualVehicle(kind);
            final Vec3 eyes = it.eyes().ahead();
            final Bounds seat = it.sheet().blocks().stream().filter(block -> block.sort() == Block.Sort.CABIN || block
                    .sort() == Block.Sort.RIDER).findFirst().orElseThrow().bounds();
            assertTrue(eyes.x() > seat.least().across() && eyes.x() < seat.most().across() && eyes.y() > seat.least()
                    .up() && eyes.y() < seat.most().up() && eyes.z() > seat.least().along() && eyes.z() <= seat.most()
                            .along(), kind.title() + ": " + eyes);
            assertTrue(it.followed() > -it.sheet().least().along() * CM, "it is followed from behind it");
        });
    }
}
