package melons.innocent.demos.town;

import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The town's figure on a spiral ramp, flown and walked with no window, the ramp being walked for no more reason
 * than that it is a road: nothing says a spiral is walkable. Set down at its foot and run round with it, the figure
 * climbs a turn and a half, on the ramp at every step and never at a jump, and is then over where it was half a
 * turn up, a turn's rise higher. Sunk between two turns, it lands on the one under it, with the next overhead.
 */
class SpiralWalkedTest {

    private static final String ON = "The one flown is on its feet on ";

    private final Town town = new Town(new Flats());

    /**
     * Where the figure's feet are at the end, flown as {@code script} says from {@code first}; having been, once on
     * the ramp, on nothing else, and never having gone up or down by more than {@code jump} centimetres in a step.
     */
    private Vec3 walked(final Aloft first, final String script, final double jump) {
        final InScene setting = new InScene(new TownScene(town).scene());
        final SurfaceWalk walking = new SurfaceWalk(setting);
        final Flown flown = new Flown(new Scripted(script), Optional.empty(), Optional.empty(), (x, z) -> 0,
                new Bot(), first, new KeptOut(setting), walking);
        boolean reached = false;
        double last = Double.NaN;
        while (!flown.over()) {
            flown.stepped(1.0 / 120);
            final String said = walking.said();
            final boolean onIt = said.startsWith(ON + "spiral ramp 1 / ");
            final double high = flown.shown(1).feet().y();
            if (reached) {
                assertTrue(onIt, "on the ramp at every step once on it: " + said);
                assertTrue(Math.abs(high - last) < jump, "never at a jump: from " + last + " to " + high);
            }
            reached = reached || onIt;
            last = high;
        }
        assertTrue(reached, "it came onto the ramp: " + walking.said());
        System.out.println("SPIRAL ending at " + flown.shown(1).feet() + ": " + walking.said());
        return flown.shown(1).feet();
    }

    @Test
    void setDownAtItsFootAndRunRoundWithItTheFigureClimbsATurnAndAHalf() {
        // three metres along the ramp from its foot, facing as the ramp heads there; a turn is 88 m, 11.6 s at a run
        final Vec3 feet = walked(new Aloft(new Vec3(-9_368, 150, -29_703), 12.3, 3),
                ":0.3;CONTROL:1;W+@540:17.4;:0.3", 8);
        assertEquals(24 + 1.5 * 700, feet.y(), 120, "a turn and a half up: " + feet);
        assertTrue(Math.abs(Math.hypot(feet.x() + 8_000, feet.z() + 30_000) - 1_400) < 225,
                "still on the ramp's width: " + feet);
        assertTrue(feet.x() > -8_000, "on the far side of it from its foot: " + feet);
    }

    @Test
    void sunkBetweenTwoTurnsItLandsOnTheOneUnderItWithTheNextOverhead() {
        // half a turn round, where the ramp is 3.5 m up and its next turn 10.5 m up
        final Vec3 feet = walked(new Aloft(new Vec3(-6_600, 600, -30_000), 180, 3), ":0.3;CONTROL:2;:0.5", 20);
        assertEquals(350, feet.y(), 15, "on the lower turn: " + feet);
    }
}
