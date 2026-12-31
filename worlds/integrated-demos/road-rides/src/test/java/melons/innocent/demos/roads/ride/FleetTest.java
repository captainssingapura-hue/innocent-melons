package melons.innocent.demos.roads.ride;

import com.example.fxsuite.texture.touch.Touches;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.play.Sticks;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.onboard.Airstrip;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.walk.Stacked;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A figure on level land, and vehicles and aircraft it walks up to, gets into, goes about in and leaves. */
class FleetTest {

    private static final int SECOND = Ridable.RATE;

    @BeforeEach
    void silent() {
        System.setProperty("ride.sound", "false");
    }

    private Hands hands(final Strips strips, final Machine... machines) {
        return hands(strips, new Controls(new Garage(strips)), Stream.of(machines).map(one -> new Fleet.Called(one.name(),
                made(one, strips))).toList());
    }

    private Hands hands(final Strips strips, final Controls controls, final List<Fleet.Called> cars) {
        final Steered steered = new Steered(Long.MAX_VALUE);
        final InScene setting = new InScene(new Scene().changes().rooted(Stacked.LAND, new Plain(new Bounds(new Spot(
                -200_000, -1_000, -200_000), new Spot(200_000, 0, 200_000))), new Frame()).scene(), false);
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        final Underneath below = new Underneath(setting, -30_000);
        final SetDown begins = new SetDown(cars.getFirst().car(), new Frame(), false, new Around(setting::scene, new
                Touches().table(), controls, new GroundIs("dry")), below);
        return new Hands(new Fleet(begins, cars, controls, strips, (across, along) -> 0, setting, engines, below,
                Optional.empty(), () -> { }, Optional.empty()).together(steered, Optional.empty(), Optional.empty()), steered);
    }

    private Driveable made(final Machine machine, final Strips strips) {
        final Driveable made = new CarAsked().offRoad(machine.asked().orElseThrow());
        return made instanceof Aircraft craft ? craft.among(strips).standing() : made;
    }

    private Strips strip() {
        final Airstrip.Use use = new Airstrip.Use(0.06, true, true);
        return new Strips(List.of(new Airstrip("Main", new Spot(0, 0, -300), new Spot(0, 0, 900), 30, use, use)));
    }

    /** The figure set down beside {@code mount}, and come down there. */
    private Hands at(final Mount mount, final Hands hands) {
        hands.run().figure().setDown(mount.beside(60), 0);
        return hands.held(SECOND);
    }

    private double apart(final Vec3 one, final Vec3 other) {
        return one.minus(other).length();
    }

    @Test
    void theFigureGetsIntoWhatItStandsBesideDrivesItAndGetsOutWhereItHasComeToAStand() {
        final Hands hands = hands(new Strips(), Machine.QUAD, Machine.TRUCK);
        final Together run = hands.held(SECOND).run();
        final Mount quad = run.mounts().getFirst();
        assertEquals("", run.hint(), "it begins a few steps behind it");
        hands.walked(quad.at(), 220, 8 * SECOND);
        final Vec3 truck = run.mounts().getLast().at();
        assertEquals("the figure", run.inHand());
        assertEquals("[T] TAKE QUAD", run.hint());
        final Vec3 began = quad.at();
        hands.pressed("T").held(3 * SECOND, "W");
        assertEquals("QUAD", run.inHand());
        assertTrue(apart(quad.at(), began) > 500, "driven off: " + apart(quad.at(), began));
        hands.pressed("T");
        assertEquals("QUAD", run.inHand(), "not at speed");
        hands.stopped(quad, 10 * SECOND);
        final Vec3 left = quad.at();
        hands.pressed("T").held(2 * SECOND);
        assertEquals("the figure", run.inHand());
        assertTrue(apart(run.figure().feet(), left) < 300, "beside it: " + run.figure().feet() + " by " + left);
        assertEquals(0, apart(quad.at(), left), 1, "it stands where it was left");
        assertEquals(0, apart(run.mounts().getLast().at(), truck), 1e-9, "the other never went");
    }

    @Test
    void whatStandsThereIsInTheFiguresWayAndNoneStandsInAnother() {
        final Hands hands = hands(new Strips(), Machine.TRUCK, Machine.BUS, Machine.HELICOPTER);
        final List<Mount> all = hands.held(SECOND).run().mounts();
        assertTrue(apart(all.get(0).at(), all.get(1).at()) > 400, "side by side");
        assertTrue(apart(all.get(1).at(), all.get(2).at()) > 1_000, "clear of the rotor");
        final Vec3 truck = all.getFirst().at();
        hands.walked(new Vec3(truck.x(), 0, truck.z() - 150), 60, 6 * SECOND);
        assertTrue(hands.off(new Vec3(truck.x(), 0, truck.z() - 150)) > 60, "it does not walk through the truck");
    }

    @Test
    void nobodyGetsOutOfWhatIsInTheAir() {
        final Hands hands = hands(new Strips(), Machine.HELICOPTER);
        final Together run = hands.held(SECOND).run();
        at(run.mounts().getFirst(), hands).pressed("T").held(14 * SECOND, "W");
        final Mount helicopter = run.mounts().getFirst();
        assertTrue(helicopter.at().y() > 300, "it flies: " + helicopter.at());
        hands.pressed("T");
        assertEquals("HELICOPTER", run.inHand());
        assertEquals("LAND AND STOP TO GET OUT", run.hint());
    }

    @Test
    void anAeroplaneOffTheStripRollsToItsEndByItselfOnceSomeoneIsInItAndSaysSo() {
        final Hands hands = hands(strip(), Machine.PORTER, Machine.AEROBATIC);
        final Together run = hands.held(SECOND).run();
        final Mount first = run.mounts().getFirst();
        final Mount other = run.mounts().getLast();
        assertEquals(-28_500, first.at().z(), 400, "lined up at the strip's end");
        assertEquals(0, first.at().x(), 50);
        assertTrue(other.at().x() > 1_900, "the other beside the strip: " + other.at());
        assertTrue(first.at().y() < 60 && other.at().y() < 60, "both on their wheels");
        at(other, hands).pressed("T");
        assertEquals("AEROBATIC", run.inHand());
        final Vec3 stood = other.at();
        hands.pressed("P").pressed("P").held(5 * SECOND);
        assertTrue(apart(other.at(), stood) > 300, "it taxies");
        assertTrue(other.at().y() < 60, "on the ground");
    }

    @Test
    void aControllerWalksTheFigureAndGetsItIn() {
        final Step pushed = new Step(Set.of("PAD-A"), List.of("PAD-Y"), 0, 0, false, 0, 0, false, new Sticks(0, 1, 0.5,
                0, 0, 0));
        final Step keyed = new Padded(pushed).keyed();
        assertEquals(Set.of("W", "SPACE", "PAD-A"), keyed.held());
        assertTrue(keyed.turn() > 0 && keyed.flies());
        final Hands hands = hands(new Strips(), Machine.QUAD);
        assertEquals("QUAD", at(hands.run().mounts().getFirst(), hands).pressed("PAD-BACK").run().inHand());
    }

    @Test
    void whatStandsInASlotIsChangedForAnotherOfItsTypeAndSoIsWhatIsDriven() {
        final Strips strips = strip();
        final Slots slots = new Slots(Set.of(Machine.CHINOOK, Machine.SALOON), strips);
        final Controls controls = new Controls(new Garage(strips, slots));
        final Hands hands = hands(strips, controls, slots.cars());
        final Together run = hands.held(1).run();
        assertEquals(Set.of("THE TURBO PORTER AEROPLANE", "THE MOTORCYCLE", "THE RETRO SALOON", "THE TRUCK",
                "THE CHINOOK HELICOPTER", "THE MANNED QUADROTOR"), names(run));
        assertFalse(run.waits());
        chosen(controls, Slot.HELICOPTERS, Machine.KA_52);
        assertTrue(run.waits(), "stopped, it is to take a step for it to be seen");
        final Mount helicopter = named(run, "THE CHINOOK HELICOPTER");
        final Vec3 stood = helicopter.at();
        hands.held(1);
        assertFalse(run.waits());
        assertEquals("THE KA-52 HELICOPTER", helicopter.name());
        assertTrue(apart(helicopter.at(), stood) < 300, "where the other stood");
        final Mount car = named(run, "THE RETRO SALOON");
        at(car, hands).pressed("T");
        assertEquals("THE RETRO SALOON", run.inHand());
        chosen(controls, Slot.CARS, Machine.BUGGY);
        final Vec3 began = hands.held(SECOND).run().foot(1);
        assertEquals("THE DUNE BUGGY", run.inHand(), "whoever sat in the one sits in the other");
        hands.held(3 * SECOND, "W");
        assertTrue(apart(run.foot(1), began) > 500, "and drives it");
    }

    private Set<String> names(final Together run) {
        return run.mounts().stream().map(Mount::name).collect(Collectors.toSet());
    }

    private Mount named(final Together run, final String name) {
        return run.mounts().stream().filter(one -> one.name().equals(name)).findFirst().orElseThrow();
    }

    private void chosen(final Controls controls, final Slot slot, final Machine machine) {
        controls.panel().dials().stream().filter(dial -> dial.name().equals(slot.called())).findFirst().orElseThrow().set(
                slot.all().indexOf(machine));
    }

    @Test
    void everyMachineHasASlotAndOnlyOne() {
        assertEquals(List.of(Machine.values()), Stream.of(Slot.values()).flatMap(slot -> slot.all().stream()).sorted()
                .toList());
    }
}
