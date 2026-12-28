package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.driving.Driven;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.tick.Tick;
import melons.innocent.maps.testroads.TestRoads;
import melons.innocent.road.sections.MapWorks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

/** The machines on the made-up map's roads run into what stands there: a car left on the road, a block, a thin post. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class InItsWayTest {

    private static final double FROM = 4_000;
    private static final double STEP = 1.0 / Ridable.RATE;
    private final TestRoads roads = new TestRoads();
    private final MapWorks map = new MapWorks(roads.map());
    private final Riding tour = new Riding(new Ridable(map, roads.tour(map), new Works(roads.works()), 0, 80));
    private final CarRiding suv = new CarRiding(tour.road(), tour.read(), new GlmCar(false));
    private final Lying lying = new Lying();

    @BeforeAll
    void unheard() {
        System.setProperty("ride.sound", "false");
    }

    private Lie lie(final double further) {
        return tour.read().sampled().at(FROM + further);
    }

    /** The scene with a box on the line {@code further} metres on, so wide and so deep, in centimetres. */
    private Scene blocked(final double further, final double wide, final double deep) {
        final Bounds box = new Bounds(new Spot(-wide / 2, -100, -deep / 2), new Spot(wide / 2, 250, deep / 2));
        return new Scene().changes().rooted("a block", new Plain(box), lying.frame(lie(further))).scene();
    }

    /** The SUV from {@code FROM} on, among what is in {@code scene}, and whoever is at its keys. */
    private final class Drive {

        private final Steered steered = new Steered(Long.MAX_VALUE);
        private final CarDriven car;

        private Drive(final Scene scene) {
            car = new CarDriven(steered, Optional.empty(), Optional.empty(), suv, suv.first(FROM), now -> { }, (x, z)
                    -> -1e7, new InItsWay(() -> scene, any -> true));
        }

        private Drive held(final double seconds, final String... keys) {
            steered.by(step -> new Step(Set.of(keys), List.of(), 0, 0, false, 0, 0, false));
            for (int step = 0; step < seconds * Ridable.RATE; step++) {
                car.stepped(STEP);
            }
            return this;
        }

        private Drive pressed(final String key) {
            steered.by(step -> new Step(Set.of(), List.of(key), 0, 0, false, 0, 0, false));
            car.stepped(STEP);
            return this;
        }

        /** How far on it has come, in metres. */
        private double gone() {
            return car.now().own().along() - FROM;
        }
    }

    private double front(final Filled filled) {
        return filled.body().round().most().along() / 100;
    }

    @Test
    void aCarDrivenAtABlockStopsAtItAndIsHeldThere() {
        final Drive drive = new Drive(blocked(60, 600, 100)).held(12, "W");
        assertEquals(60 - 0.5 - front(drive.car.filled()), drive.gone(), 0.1);
        assertTrue(drive.car.now().speed() < 0.2, "it does not go: " + drive.car.now().speed());
    }

    @Test
    void theSameRoadWithNothingOnItIsDrivenOn() {
        assertTrue(new Drive(new Scene()).held(12, "W").gone() > 120);
    }

    @Test
    void aThinPostIsNotGoneThroughAtSpeed() {
        final Drive drive = new Drive(blocked(110, 8, 8)).held(20, "W");
        assertEquals(110 - 0.04 - front(drive.car.filled()), drive.gone(), 0.2);
    }

    @Test
    void aCarLeftInTheWayIsRunInto() {
        final Filled filled = suv.car().filled();
        final Changes changes = new Scene().changes().rooted("another", filled.standing(), lying.frame(lie(60)));
        final Drive drive = new Drive(changes.scene()).held(12, "W");
        assertEquals(60 + filled.body().round().least().along() / 100 - front(filled), drive.gone(), 0.1);
    }

    @Test
    void aFigureRunningAtACarThatStandsIsNeverWithinIt() {
        final Filled filled = suv.car().filled();
        final InScene setting = new InScene(new Scene().changes().rooted("a car", filled.standing(), new Frame())
                .scene());
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting)));
        final Vec3 start = new Vec3(0, 2, -900);
        engines.sent(start, 0);
        final Steered ahead = new Steered(5 * Ridable.RATE);
        ahead.by(step -> new Step(Set.of("W"), List.of(), 0, 0, false, 0, 0, false));
        final Flown flown = new Flown(ahead, Optional.empty(), Optional.empty(), new Underneath(setting, -1e5), new Bot(),
                new Aloft(start, 0, 3), new KeptOut(setting), engines);
        boolean stopped = false;
        while (!flown.over()) {
            flown.stepped(STEP);
            final Vec3 feet = flown.shown(1).feet();
            final Spot at = new Spot(feet.x(), feet.y() + 5, feet.z());
            assertTrue(filled.body().boxes().stream().noneMatch(box -> box.overlaps(new Bounds(at, 0.1))), "in the car: " + feet);
            stopped |= feet.y() > 50 && feet.z() < -266;
        }
        assertTrue(stopped, "it came up against the back of it, and had to climb");
    }

    @Test
    void setOnTheRoadAgainItIsPutBackWhereThereIsRoomToGoOn() {
        final Drive drive = new Drive(blocked(60, 200, 100)).held(12, "W").pressed("R");
        assertTrue(drive.gone() < 60 - 0.5 - front(drive.car.filled()) - 7, "room ahead: " + drive.gone());
        assertTrue(drive.gone() > 40, "and no further back than that: " + drive.gone());
        final double before = drive.gone();
        drive.pressed("R");
        assertEquals(before, drive.gone(), 0.1, "having room it stays there");
    }

    @Test
    void theMotorcycleIsStoppedOnItsLineAndOffIt() {
        final Scene scene = blocked(60, 600, 100);
        for (final boolean self : new boolean[] {true, false}) {
            final Rolling rolling = new Rolling(tour, tour.first(FROM), new InItsWay(() -> scene, any -> true));
            for (int step = 0; step < 15 * Ridable.RATE; step++) {
                rolling.stepped(new Keys(self ? 0 : 0.3, 0, 0, false, 0, self, false), false, new Tick(step, Ridable
                        .RATE));
            }
            final Driven now = rolling.now();
            final Frame block = lying.frame(lie(60));
            final double off = block.inward(now.going().at()).along() / 100;
            assertEquals(-0.5 - front(rolling.filled()), off, 0.15, self ? "by its rider" : "from the keys");
        }
    }
}
