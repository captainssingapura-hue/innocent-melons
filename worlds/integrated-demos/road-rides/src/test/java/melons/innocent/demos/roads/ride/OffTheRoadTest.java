package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.texture.touch.Touches;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.offroad.Wheel;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.parts.core.PartAt;
import melons.innocent.vehicles.mocks.Shape;
import org.junit.jupiter.api.Test;

/** The SUV's mock driven by the off-road engine from the keys, on level ground made for it far from any road. */
class OffTheRoadTest {

    private static final double CM = 100;

    private final MockCar mock = new MockCar(new GlmCar(false));
    private final Ridable road = new Ridge().road();
    private final CarRiding riding = new CarRiding(road, road.read(), mock);
    private final Controls controls = new Controls(new Garage(mock));
    private final GroundIs on = new GroundIs("dry");
    private final Scene ground = level();

    /** Level ground under where the road begins, and nothing else: no road and no edge. */
    private Scene level() {
        final Spot under = new SetDown(mock, riding.lying(100, 0), true, around(new Scene()), (x, z) -> 0).first()
                .nought().times(CM);
        final Bounds box = new Bounds(new Spot(-50_000, -500, -50_000), new Spot(50_000, 0, 50_000));
        return new Scene().changes().rooted("ground", new Plain(box), new Frame(under)).scene();
    }

    private Around around(final Scene scene) {
        return new Around(() -> scene, new Touches().table(), controls, on);
    }

    /** All it was at each step, told {@code keys} one after another, each for its seconds. */
    private List<Rough> driven(final Held... keys) {
        double all = 0;
        for (final Held held : keys) {
            all += held.seconds();
        }
        final Steered hands = new Steered((long) (all * Ridable.RATE));
        hands.by(step -> told((double) step / Ridable.RATE, keys));
        final List<Rough> stood = new ArrayList<>();
        final RoughDriven driven = new RoughDriven(hands, Optional.empty(), Optional.empty(), new SetDown(mock,
                riding.lying(100, 0), true, around(ground), (x, z) -> -1e7), controls, stood::add);
        while (!driven.over()) {
            driven.stepped(1.0 / 60);
        }
        return stood;
    }

    private Step told(final double at, final Held... keys) {
        double till = 0;
        for (final Held held : keys) {
            till += held.seconds();
            if (at <= till) {
                return new Step(held.keys(), List.of(), 0, 0, false, 0, 0, false);
            }
        }
        return new Step();
    }

    /** Keys held for so many seconds. */
    private record Held(double seconds, Set<String> keys) {

        private Held(final double seconds, final String... keys) {
            this(seconds, Set.of(keys));
        }
    }

    @Test
    void itGoesWhereNoRoadIs() {
        final List<Rough> all = driven(new Held(3, "W"), new Held(2, "W", "D"));
        final Rough last = all.getLast();
        assertTrue(last.speed() > 10, "it goes " + last.speed());
        assertEquals(4, last.standing());
        final Spot turned = all.getFirst().ahead().cross(last.ahead());
        assertTrue(turned.up() > 0.2, "D turns it to the right: " + turned.up());
    }

    @Test
    void sBrakesItAndHeldOnStillOnlyBrakes() {
        final Rough last = driven(new Held(2, "W"), new Held(6, "S")).getLast();
        assertEquals(0, last.speed(), 0.05);
    }

    @Test
    void sPressedAgainAsItStandsDrivesItBack() {
        final Rough last = driven(new Held(2, "W"), new Held(4, "S"), new Held(1), new Held(2, "S")).getLast();
        assertTrue(last.speed() < -1, "it goes " + last.speed());
    }

    /** How hard it brakes to a stand as things are set, in metres a second each second, over all the way it takes. */
    private double brakes() {
        final List<Rough> all = driven(new Held(4, "W"), new Held(12, "S"));
        final Rough begun = all.get(4 * Ridable.RATE);
        assertEquals(0, all.getLast().speed(), 0.05, "it has stopped");
        return begun.speed() * begun.speed() / 2 / all.getLast().nought().minus(begun.nought()).length();
    }

    @Test
    void itBrakesLessInTheWetAndHardlyAtAllOnIce() {
        final double dry = brakes();
        on.dial().set(1);
        final double wet = brakes();
        on.dial().set(2);
        final double icy = brakes();
        assertTrue(wet < 0.8 * dry && wet > 0.5 * dry, "dry " + dry + ", wet " + wet);
        assertTrue(icy < 0.25 * wet, "wet " + wet + ", icy " + icy);
    }

    @Test
    void onIceWinterTyresBrakeItBetterThanOffRoadOnes() {
        on.dial().set(2);
        final double offRoad = brakes();
        dial("Its tyres").set(2);
        final double winter = brakes();
        assertTrue(winter > 1.4 * offRoad, "off-road " + offRoad + ", winter " + winter);
    }

    private Dial dial(final String name) {
        return controls.panel().dials().stream().filter(one -> one.name().equals(name)).findFirst().orElseThrow();
    }

    @Test
    void backToTheStartAskedInTheConsoleTakesItThereOnce() {
        final Steered hands = new Steered(6L * Ridable.RATE);
        hands.by(step -> new Step(Set.of("W"), List.of(), 0, 0, false, 0, 0, false));
        final List<Rough> stood = new ArrayList<>();
        final RoughDriven driven = new RoughDriven(hands, Optional.empty(), Optional.empty(), new SetDown(mock, riding
                .lying(100, 0), true, around(ground), (x, z) -> -1e7), controls, stood::add);
        while (!driven.over()) {
            if (stood.size() == 3 * Ridable.RATE) {
                dial("The car").chosen(2);
            }
            driven.stepped(1.0 / Ridable.RATE);
        }
        final Spot start = stood.getFirst().nought();
        assertTrue(stood.get(3 * Ridable.RATE - 1).nought().minus(start).length() > 10, "it had gone some way");
        assertTrue(stood.get(3 * Ridable.RATE + 1).nought().minus(start).length() < 1, "it is back");
        assertTrue(stood.getLast().nought().minus(start).length() > 10, "and goes off again");
    }

    @Test
    void thePanelReadsTheCarAsItGoes() {
        assertEquals(1, controls.panel().reads().get().size(), "nothing is read of one not driven yet");
        final Rough last = driven(new Held(3, "W")).getLast();
        assertTrue(controls.panel().reads().get().getFirst().startsWith(Math.round(last.speed() * 3.6) + " km/h"),
                controls.panel().reads().get().getFirst());
    }

    @Test
    void howFarItTookToStopIsReadOnceItStands() {
        final List<Rough> all = driven(new Held(4, "W"), new Held(2, "S"), new Held(3, "W"), new Held(12, "S"));
        final Rough begun = all.get(9 * Ridable.RATE);
        final double within = all.getLast().nought().minus(begun.nought()).length();
        final Optional<Stops.Stop> last = all.stream().reduce(new Stops(), Stops::stepped, (one, other) -> other)
                .last();
        assertEquals(begun.moves().goes().length(), last.orElseThrow().speed(), 0.2, "from when it was last put on");
        assertEquals(within, last.orElseThrow().within(), 0.5);
        assertTrue(controls.panel().reads().get().getLast().startsWith("Last stop: from "), "and the panel says so");
    }

    @Test
    void groundInNoStateThereIsIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new GroundIs("purple"));
    }

    @Test
    void whatIsDrawnOfAWheelGoesUpWithIt() {
        final Rough now = driven(new Held(1, "W")).getLast();
        final List<Wheel> wheels = new ArrayList<>(now.wheels());
        final Wheel first = wheels.getFirst();
        wheels.set(0, new Wheel(first.up() + 0.1, first.rising(), first.spins(), first.round(), first.along(), first
                .aside(), first.load(), first.slides(), first.hold()));
        final Rough bumped = new Rough(now.build(), now.moves(), wheels, now.steered(), now.asked(), now.still(), now
                .gravity(), now.round(), now.through());
        final RoughPlacing placing = new RoughPlacing(mock, mock.wheels());
        final Function<PartAt, Mat4> flat = placing.parts(new RoughShown.Between(now, now, 1).shown());
        final Function<PartAt, Mat4> up = placing.parts(new RoughShown.Between(bumped, bumped, 1).shown());
        int wheel = 0;
        for (final var each : mock.parts().shapes().entrySet()) {
            final Shape shape = each.getValue();
            final Vec3 rose = at(up.apply(each.getKey()), shape.at()).minus(at(flat.apply(each.getKey()), shape.at()));
            final boolean its = shape.turns().isPresent() && shape.at().x() < 0 && shape.at().z() > -100;
            assertEquals(its ? 10 : 0, rose.y(), 1e-6, shape.name());
            wheel += its ? 1 : 0;
        }
        assertTrue(wheel > 0, "it has such a wheel");
    }

    private Vec3 at(final Mat4 by, final Vec3 point) {
        final Mat4 there = by.times(new Mat4(point));
        return new Vec3(there.at(0, 3), there.at(1, 3), there.at(2, 3));
    }
}
