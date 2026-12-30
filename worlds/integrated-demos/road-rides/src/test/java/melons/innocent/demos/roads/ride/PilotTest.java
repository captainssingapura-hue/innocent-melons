package melons.innocent.demos.roads.ride;

import java.util.List;
import java.util.Set;

import com.example.fxsuite.existence.Vehicles;
import com.example.fxsuite.texture.touch.Touches;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.play.Sticks;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.offroad.Rough;
import melons.innocent.core.onboard.Airstrip;
import melons.innocent.core.onboard.By;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.tick.Tick;
import melons.innocent.grounds.walk.Stacked;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** An aeroplane begun in the air in the same drive, flown by its own system and by hand. */
class PilotTest {

    private final Aircraft craft = new Aircraft(new Vehicles.Aeroplane());
    private final Controls controls = new Controls(new Garage(craft));
    private Aloft now = new Aloft(craft, new SetDown(craft, new Frame(), false, around(), (x, z) -> 0).first());

    private Around around() {
        final Scene level = new Scene().changes().rooted(Stacked.LAND, new Plain(new Bounds(new Spot(-1e6, -1e3, -1e6),
                new Spot(1e6, 0, 1e6))), new Frame()).scene();
        return new Around(() -> level, new Touches().table(), controls, new GroundIs("dry"));
    }

    private void flown(final int seconds, final Set<String> held, final List<String> pressed, final Sticks sticks) {
        for (int step = 0; step < seconds * Ridable.RATE; step++) {
            now = now.stepped(controls.with(new Step(held, step == 0 ? pressed : List.of(), 0, 0, false, 0, 0, false,
                    sticks)), around(), new Tick(step, Ridable.RATE));
        }
    }

    private void flown(final int seconds, final String... held) {
        flown(seconds, Set.of(held), List.of(), new Sticks());
    }

    private double heading() {
        final Spot ahead = now.it().ahead();
        return Math.toDegrees(Math.atan2(ahead.across(), ahead.along()));
    }

    private By by() {
        return ((Pilot) now.flier()).onboard().by();
    }

    @Test
    void begunInTheAirItFliesItselfStraightOn() {
        flown(12);
        final Rough it = now.it();
        assertEquals(300, it.nought().up(), 8);
        assertEquals(0, heading(), 1);
        assertTrue(it.nought().along() > 500 && by() == By.ITSELF);
    }

    @Test
    void theKeysTakeItAndLetGoItGoesOnThatWayTillItIsGivenBack() {
        flown(8, "D", "W");
        assertEquals(By.HELPED, by());
        final double turned = heading();
        final double high = now.it().nought().up();
        assertTrue(turned > 30 && high > 310, () -> "turned to " + turned + " at " + high);
        flown(10);
        final double kept = heading();
        flown(6);
        assertEquals(kept, heading(), 2);
        assertEquals(By.HELPED, by());
        flown(1, Set.of(), List.of("P"), new Sticks());
        assertEquals(By.ITSELF, by());
    }

    @Test
    void aControllersStickLeansItAndLetGoItStaysSo() {
        flown(1, Set.of(), List.of(), new Sticks(0, 0, 1, 0, 0, 0));
        flown(3);
        assertEquals(By.EASED, by());
        final double leans = now.now().moves().turned().turned(new Spot(1, 0, 0)).up();
        assertTrue(leans < -0.3, () -> "leaning " + leans);
        flown(3);
        assertEquals(leans, now.now().moves().turned().turned(new Spot(1, 0, 0)).up(), 0.05);
    }

    @Test
    void onAStripItBeginsStandingAndGivenTheFlightItTakesOff() {
        final Airstrip.Use use = new Airstrip.Use(0.06, true, true);
        final Aircraft there = craft.among(new Strips(List.of(new Airstrip("Main", new Spot(0, 0, 0), new Spot(0, 0,
                900), 30, use, use))));
        now = new Aloft(there, new SetDown(there, new Frame(), false, around(), (x, z) -> 0).first());
        flown(3);
        assertTrue(now.it().nought().up() < 3 && now.now().moves().goes().length() < 0.2);
        final Spot stood = now.it().nought();
        flown(24, Set.of(), List.of("P"), new Sticks());
        assertEquals(By.WHOLE, by());
        assertTrue(now.it().nought().up() > 30 && now.it().nought().along() > stood.along() + 400);
        flown(1, "D");
        assertEquals(By.HELPED, by());
    }

    @Test
    void itsAutopilotIsSetInTheConsole() {
        flown(2, "D");
        controls.panel().dials().stream().filter(dial -> dial.name().contains("heading")).findFirst().orElseThrow().set(
                270);
        flown(30);
        assertEquals(By.ITSELF, by());
        assertEquals(-90, heading(), 3);
    }
}
