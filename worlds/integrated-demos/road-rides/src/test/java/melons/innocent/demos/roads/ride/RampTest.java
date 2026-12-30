package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.Set;

import com.example.fxsuite.vulkan.bench.play.Step;
import melons.innocent.core.flying.Craft;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.Flying;
import melons.innocent.core.flying.FromSheet;
import melons.innocent.core.flying.Supply;
import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Round;
import melons.innocent.core.free.Solids;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.tick.Tick;
import melons.innocent.core.touch.Hold;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Sheet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The ramp of an aeroplane that carries vehicles: down to the ground as it stands, level as it flies, shut if fast. */
class RampTest {

    private static final int RATE = 120;
    private final Aircraft craft = (Aircraft) new CarAsked().offRoad("hercules");
    private final Step told = new Step(Set.of("H"), List.of("H"), 0, 0, false, 0, 0, false);

    /** It, {@code high} over how it stands, going so fast. */
    private Flight it(final double high, final double fast) {
        final Sheet sheet = craft.sheet();
        final Craft made = new FromSheet(sheet).craft();
        final Scene level = new Scene().changes().rooted("land", new Plain(new Bounds(new Spot(-1e6, -1e3, -1e6), new
                Spot(1e6, 0, 1e6))), new Frame()).scene();
        final Round round = new Solids(level, new Spot(0, 0, 0), 9_000, "land"::equals, of -> new Hold(1, 0.1, 0.8, 0.1,
                0.012, 0));
        final Craft.Standing stands = made.standing();
        return new Flight(made, new Spot(0, 0, 0), new Turn(), 9.81, round).set(new Moves(new Spot(0, stands.high()
                + high, 0), stands.turned(), new Spot(0, 0, fast), new Spot(0, 0, 0)), new
                        Supply.Full(((Carried.OnWings) sheet.carried()).fed()).supply(), 9.81, round);
    }

    private Ramp after(final Ramp from, final Flight now, final double seconds) {
        Ramp ramp = from.stepped(told, now, 1.0 / RATE);
        for (int k = 0; k < seconds * RATE; k++) {
            ramp = ramp.stepped(new Step(), now, 1.0 / RATE);
        }
        return ramp;
    }

    @Test
    void standingItIsLetDownToTheGroundAndShutAgain() {
        Flight now = it(0, 0);
        for (int k = 0; k < RATE; k++) {
            now = new Flying().simulated(now, new Tick(k, RATE), List.of()).state();
        }
        final Ramp down = after(new Ramp(), now, 10);
        assertEquals(1, down.open(), 1e-9);
        final Spot hinge = craft.of().gates().getFirst().at();
        final RoughShown.Fanned let = craft.let(down.open()).getFirst();
        final Spot ends = hinge.plus(new Turn(let.faces(), let.round()).turned(new Spot(0, 2.51, -9.4).minus(new Spot(0,
                hinge.up(), hinge.along()))));
        assertEquals(0, ends.up(), 0.15);
        assertEquals(0, after(down, now, 10).open(), 1e-9);
    }

    @Test
    void flyingItIsOpenedNoFurtherThanLevelAndTooFastNotAtAll() {
        final Ramp level = after(new Ramp(), it(500, 60), 10);
        assertTrue(level.open() > 0.5 && level.open() < 0.8, () -> "open " + level.open());
        assertEquals(0, after(level, it(500, 120), 10).open(), 1e-9);
    }
}
