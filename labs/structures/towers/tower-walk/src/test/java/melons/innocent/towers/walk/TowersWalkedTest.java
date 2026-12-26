package melons.innocent.towers.walk;

import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.interaction.Action;
import melons.innocent.core.interaction.Handled;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.working.Working;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The towers gone about on foot by the surface move engine, with no window and nothing written for towers: on the tower
 * half built, which stands at the middle, closed in to its seventh floor and its frame up to its thirteenth. A figure
 * is set on a floor beside the core and walks at the side toward the start, 15 m from the tower's middle.
 */
@Tag("slow")
class TowersWalkedTest {

    private static final String TOWER = "being built 3";
    private static final double EDGE = -1_500;

    private final Stand stand = new Stand();

    /** Ahead held down, at a walk, for so many steps. */
    private record Ahead(int steps) implements Source {

        @Override
        public Step step(final long step, final int left) {
            return new Step(Set.of("W", "SHIFT"), List.of(), 0, 0, false, 0, 0, false);
        }

        @Override
        public boolean over(final long taken) {
            return taken >= steps;
        }

        @Override
        public long length() {
            return steps;
        }

        @Override
        public boolean ends() {
            return true;
        }
    }

    /** Where a figure set on the floor {@code high} up ends, having walked at the edge for {@code seconds}. */
    private Vec3 walked(final Scene scene, final double high, final double seconds) {
        return walked(scene, high, seconds, false);
    }

    private Vec3 walked(final Scene scene, final double high, final double seconds, final boolean dog) {
        final InScene setting = new InScene(scene);
        final Engines engines = new Engines(setting, List.of(dog ? new FourWalk(setting) : new SurfaceWalk(setting)));
        final Vec3 start = new Vec3(750, high + 2, -1_000);
        engines.sent(start, 180);
        final Flown flown = new Flown(new Ahead((int) (120 * seconds)), Optional.empty(), Optional.empty(),
                (x, z) -> 0, new Bot(), new Aloft(start, 180, 3), new KeptOut(setting), engines);
        while (!flown.over()) {
            flown.stepped(1.0 / 120);
        }
        final Vec3 feet = flown.shown(1).feet();
        System.out.println(String.format(Locale.ENGLISH, "TOWERS from %.0f cm up, %.0f s: %s; %s", high, seconds,
                feet, engines.said().lines().findFirst().orElse("")));
        return feet;
    }

    @Test
    void onAFloorThatNothingClosesInItWalksToTheEdgeAndOffItAndComesDownOnTheGround() {
        final Vec3 partway = walked(stand.scene(), 2_790, 1);
        assertEquals(2_790, partway.y(), 1, "on the floor");
        assertTrue(partway.z() < -1_000 && partway.z() > EDGE, "and going: " + partway);
        final Vec3 ended = walked(stand.scene(), 2_790, 8);
        assertTrue(ended.z() < EDGE, "past the edge: " + ended);
        assertEquals(0, ended.y(), 1, "and down on the ground");
    }

    @Test
    void aHundredTowersVariedByChanceAllFitEveryAskerAndStandInOneSceneWithNothingWrittenForAny() {
        final Stand many = new Stand(100);
        assertEquals(100, many.matrix().stood().size());
        assertEquals(100, many.matrix().stood().stream().map(one -> many.faces(one)).distinct().count(),
                "no two alike");
        assertEquals(100, many.scene().roots().size(), "having fitted what goes about on foot");
        many.look();
        assertEquals(many.matrix().stood(), new Stand(100).matrix().stood(), "and the same every time");
    }

    @Test
    void theRobotDogGoesAboutThemTooStoppedByAPanelAndOffAnOpenEdgeToTheGround() {
        final Vec3 stopped = walked(stand.scene(), 2_400, 10, true);
        assertEquals(2_400, stopped.y(), 1, "still on its floor");
        assertTrue(stopped.z() > EDGE && stopped.z() < EDGE + 200, "before the panel: " + stopped);
        final Vec3 ended = walked(stand.scene(), 2_790, 14, true);
        assertTrue(ended.z() < EDGE, "past the edge: " + ended);
        assertEquals(0, ended.y(), 2, "and down on the ground");
    }

    @Test
    void onAFloorThatIsClosedInAPanelStopsItUntilThatPanelIsCrushed() {
        final Vec3 stopped = walked(stand.scene(), 2_400, 8);
        assertEquals(2_400, stopped.y(), 1, "still on its floor");
        assertTrue(stopped.z() > EDGE && stopped.z() < EDGE + 120, "before the panel: " + stopped);
        final Scene crushed = new Working(new Handled().bindings()).worked(stand.scene(),
                new Path(TOWER, "pane back 6 4"),
                Action.CRUSH);
        final Vec3 through = walked(crushed, 2_400, 8);
        assertTrue(through.z() < EDGE, "through where it was: " + through);
        assertEquals(0, through.y(), 1, "and down on the ground");
    }
}
