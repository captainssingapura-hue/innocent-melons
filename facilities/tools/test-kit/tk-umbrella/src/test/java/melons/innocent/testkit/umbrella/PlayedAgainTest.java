package melons.innocent.testkit.umbrella;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Replayed;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/**
 * A walk on what moves of itself, played again from its beginning while it stands still part of the way through: that
 * goes as the walk went, step for step, changing from one figure to another where that did; and the walk then goes on
 * as one that nothing was played again in.
 */
class PlayedAgainTest {

    private static final double TICK = 1.0 / 120;
    private static final int BEFORE = 540;
    private static final int SWAPPED = 300;
    private static final String SCRIPT = "CONTROL:0.6;:1;SHIFT+W:0.5;SPACE;:1;SHIFT+S:0.4;:2;SPACE;SHIFT+W:0.3;:9";

    /** A figure on the rising deck. */
    private static final class World {

        private final InScene setting;
        private final Roamer roamer;
        /** Which figure it is: the list a place has it chosen in. */
        private int figure;

        World() {
            final Stand stand = new Stand(new Machines().all().getFirst());
            setting = new InScene(stand.scene());
            final Engines engines = new Engines(setting, () -> List.of(new SurfaceWalk(setting), new FourWalk(
                    setting)));
            engines.asking(() -> figure);
            roamer = new AtWork(setting, engines, scene -> { }, () -> stand.subject().motions()).told(new Flying((x,
                    z) -> 0, "0.4,0.3,20,0.5", new KeptOut(setting), engines));
        }

        Roaming going(final Source source, final Optional<Keeping> keeping) {
            return roamer.roaming(source, keeping, new Skies(new Asked(1)));
        }

        /** So many steps of {@code going} after {@code from}, where the figure was after each. */
        List<Spot> gone(final Roaming going, final int from, final int to) {
            final List<Spot> were = new ArrayList<>();
            for (int step = from + 1; step <= to; step++) {
                figure = step >= SWAPPED ? 1 : 0;
                going.stepped(TICK);
                were.add(setting.scene().frame(new Path(AtWork.FIGURE)).at());
            }
            return were;
        }
    }

    @TempDir
    private java.nio.file.Path folder;

    @Test
    void itGoesAsItWentAndTheWalkGoesOnAsIfItHadNotBeen() {
        final World world = new World();
        final java.nio.file.Path file = folder.resolve("kept.walk");
        final java.nio.file.Path take = folder.resolve("one.take");
        final List<Spot> all = new ArrayList<>();
        try (Keeping keeping = new Keeping(file, "the rising deck")) {
            final Roaming walk = world.going(new Scripted(SCRIPT), Optional.of(keeping));
            all.addAll(world.gone(walk, 0, BEFORE));
            keeping.saved(take, "the rising deck", 0, BEFORE);
            final Runnable back = world.roamer.aside();
            assertEquals(all, world.gone(world.going(new Replayed(take), Optional.empty()), 0, BEFORE));
            back.run();
            all.addAll(world.gone(walk, BEFORE, 2 * BEFORE));
        }
        final World other = new World();
        assertEquals(other.gone(other.going(new Scripted(SCRIPT), Optional.empty()), 0, 2 * BEFORE), all);
        assertNotEquals(all.getFirst(), all.getLast());
    }
}
