package melons.innocent.building.scenes;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Laws;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.doors.swing.Ajar;
import melons.innocent.testkit.umbrella.AtWork;
import melons.innocent.testkit.umbrella.Stand;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The house's front door worked with no window, as on the bench, by the bot and by the robot dog, the house standing
 * square and turned by 30 degrees: shut it stops them, opened it lets them in, it waits for who stands in its way, and
 * shut behind them it has no state and holds them in.
 */
@Tag("slow")
class DoorWorkedTest {

    private final Path door = new Path("the house", "ground floor", "front wall door");
    private final List<Frame> stood = List.of(new Frame(), new Frame(new Spot(-400, 0, 250), 30));

    /** Where the figure is in the house's frame, and the scene, once {@code script} has been gone through. */
    private record Ended(Spot feet, Scene scene, double microseconds) {

        double open(final Path door) {
            return scene.state(door).map(state -> ((Ajar) state).swung().degrees()).orElse(0.0);
        }
    }

    /** {@code figure} 0, the bot, or 1, the robot dog, from three metres before the door, facing it. */
    private Ended gone(final Frame stands, final int figure, final String script) {
        final Stand stand = new Stand(new BuildingScenes().subjects().getFirst());
        stand.standing(stands);
        final InScene setting = new InScene(stand.scene());
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        engines.chosen(figure);
        final Spot at = stands.outward(new Spot(0, 0, 650));
        final Spot ahead = stands.outward(new Spot(0, 0, 0)).minus(stands.outward(new Spot(0, 0, 1)));
        final String from = String.format(Locale.ENGLISH, "%.6f,%.6f,%.6f,0.3", at.across() / 100, at.along() / 100,
                Math.toDegrees(Math.atan2(ahead.across(), ahead.along())));
        final Roaming going = new AtWork(stand, setting, engines).told(new Flying((x, z) -> 0, from,
                new KeptOut(setting), engines)).roaming(new Scripted(script), Optional.empty(),
                new Skies(new Asked(0)));
        final long began = System.nanoTime();
        int steps = 0;
        while (!going.over()) {
            going.stepped(1.0 / 120);
            steps++;
        }
        final Ended ended = new Ended(stands.inward(going.motion().orElseThrow().at()), stand.scene(),
                (System.nanoTime() - began) / 1e3 / steps);
        System.out.printf("DOOR %d %s to %s, %.1f open, %.0f us a step%n", figure, script, ended.feet(),
                ended.open(door), ended.microseconds());
        return ended;
    }

    private String land(final int figure) {
        return figure == 0 ? "CONTROL:0.6;" : "F;:0.8;";
    }

    /** At a walk up to the door, for either. */
    private String upTo(final int figure) {
        return land(figure) + "SHIFT+W:" + (figure == 0 ? "1;" : "2.6;");
    }

    @Test
    void shutItStopsThemAndOpenedItLetsThemIn() {
        for (final Frame stands : stood) {
            for (int figure = 0; figure < 2; figure++) {
                final Ended shut = gone(stands, figure, upTo(figure) + "W:2");
                assertTrue(shut.feet().along() > 350, "outside: " + shut.feet());
                final Ended in = gone(stands, figure, upTo(figure) + "T;:1.5;W:1.2;:0.3");
                assertEquals(95, in.open(door), 1e-9);
                assertEquals(Optional.of(new Path("the house", "ground floor", "room")),
                        in.scene().space(stands.outward(in.feet().plus(new Spot(0, 50, 0)))), "in: " + in.feet());
            }
        }
    }

    @Test
    void shutBehindThemItHasNoStateAndHoldsThemIn() {
        for (final Frame stands : stood) {
            for (int figure = 0; figure < 2; figure++) {
                // in, round, back toward the door, which is shut, and then at it
                final String in = upTo(figure) + "T;:1.5;" + (figure == 0 ? "SHIFT+W:0.5" : "SHIFT+W:2")
                        + ";@90:0.4;@90:0.4;T;:1.6";
                final Ended shut = gone(stands, figure, in);
                assertEquals(0, shut.open(door), "shut from " + shut.feet());
                assertTrue(shut.scene().stated().isEmpty(), "shut, it is as it was designed");
                assertTrue(gone(stands, figure, in + ";W:2").feet().along() < 340, "held in");
            }
        }
    }

    @Test
    void itWaitsForWhoStandsInItsWay() {
        // in past the door, worked shut while in the doorway: the leaf comes as far as them, and on when they are gone
        final String doorway = upTo(0) + "T;:1.5;SHIFT+W:0.27;:0.3;@90:0.4;T;:2";
        final Ended held = gone(new Frame(), 0, doorway);
        assertTrue(held.open(door) > 5 && held.open(door) < 95, held.open(door) + " open, at " + held.feet());
        assertTrue(held.scene().stated().contains(door));
        final Ended on = gone(new Frame(), 0, doorway + ";@-90:0.4;SHIFT+W:0.8;:1.2");
        assertEquals(0, on.open(door), "gone on in, it shuts: " + on.feet());
    }

    @Test
    void inWhateverStateTheWholeHouseHoldsToTheLaws() {
        assertEquals(List.of(), new Laws(new BuildingScenes().subjects().getFirst().umbrella(), 20).problems());
    }
}
