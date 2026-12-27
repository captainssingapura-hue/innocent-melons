package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Lifted;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.SharedAir;
import melons.innocent.extended.travel.Spinning;
import melons.innocent.extended.travel.Springing;
import melons.innocent.parts.core.PartAt;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A truck riding on its axles: its springs carry it as it stands, both driven axles on the same air; every part said to
 * move or turn is one of its own, and with nothing moved each is where it was made.
 */
class TruckRidingTest {

    private static final double STANDING = 4_500;
    private static final Lifted NONE = new Lifted(0, 0);

    private final RollingTruck truck = new RollingTruck();
    private final TruckRiding riding = new TruckRiding(truck);
    private final Set<String> parts = truck.assembled().placed().keySet().stream().map(PartAt::said)
            .collect(Collectors.toSet());

    @Test
    void standingAsItIsDrawn() {
        final Springing.Pushed front = riding.frontSprings(20_000).at(0, 0);
        assertEquals(20_000, front.left(), 1e-6);
        assertEquals(20_000, front.right(), 1e-6);
        final List<Springing.Pushed> air = riding.air(STANDING).at(List.of(NONE, NONE, NONE));
        assertEquals(List.of(0.0, STANDING, STANDING), air.stream().map(p -> Math.rint(p.left() * 1e6) / 1e6).toList());
        assertEquals(new Springing.Pushed(0, 0), riding.drivenSprings(0).at(0, 0));
    }

    /** The valve is on the first of them: that alone says how hard all four springs are pressed. */
    @Test
    void bothDrivenAxlesOnTheSameAir() {
        final SharedAir air = riding.air(STANDING);
        final List<Springing.Pushed> low = air.at(List.of(NONE, new Lifted(0.4, 0.2), new Lifted(-5, -3)));
        assertEquals(low.get(1), low.get(2));
        assertEquals(low.get(1).left(), low.get(1).right());
        assertTrue(low.get(1).left() > 1.5 * STANDING, "more let in: " + low);
        assertEquals(STANDING, air.at(List.of(NONE, NONE, new Lifted(6, 6))).get(2).left(), 1e-6);
        assertTrue(air.at(List.of(NONE, new Lifted(-6, -6), NONE)).get(2).left() < 1, "all let out");
    }

    /** Each axle is made for 9 t: its share of that, less what does not stand on its air, is within what there is. */
    @Test
    void airEnoughForWhatItsAxlesAreMadeFor() {
        final TandemAir air = (TandemAir) riding.air(STANDING);
        final double laden = (18_144 / 4.0 - 600) * 9.81;
        System.out.println("at most " + air.most() + " N a wheel; laden " + air.pressure(laden) + " bar, empty "
                + air.pressure(STANDING));
        assertTrue(air.most() > 1.1 * laden, "at most " + air.most());
    }

    @Test
    void itsLeaningResistedByItsAxles() {
        final Springing.Pushed leant = riding.drivenSprings(1).at(-3, 3);
        assertEquals(0, leant.left() + leant.right(), 1e-6);
        assertTrue(leant.right() > 5_000, "pushed back: " + leant);
    }

    @Test
    void whatMovesAndTurnsIsItsOwn() {
        final List<Lifted> none = List.of(NONE, NONE, NONE);
        final Posture still = riding.posed(none).with(riding.between(none, 0));
        still.parts().forEach((name, placed) -> {
            assertTrue(parts.contains(name), name);
            if (placed.form().isEmpty()) {
                final Vec3 any = new Vec3(40, 30, -500);
                assertEquals(0, placed.moved().of(any).minus(any).length(), 0.02, name);
            }
        });
        final List<Spinning> turning = riding.turning("shaft");
        turning.forEach(s -> assertTrue(parts.contains(s.part()), s.part()));
        assertEquals(turning.size(), turning.stream().map(Spinning::part).distinct().count());
        assertEquals(List.of("front", "first rear", "second rear"), riding.axles());
        assertEquals(0, riding.flange(none).at().minus(truck.flange().at()).length(), 1e-6);
    }
}
