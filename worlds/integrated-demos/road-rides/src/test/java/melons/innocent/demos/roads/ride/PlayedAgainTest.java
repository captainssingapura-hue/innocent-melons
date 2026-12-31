package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.example.fxsuite.texture.touch.Touches;
import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Roamer;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Replayed;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.walk.Stacked;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A drive is played again as it went, with what was chosen for it as it went; and the drive it was of is let be. */
class PlayedAgainTest {

    private static final int SWAPPED = 3 * Ridable.RATE;
    private static final int LONG = 8 * Ridable.RATE;
    private final Controls controls = new Controls(new Garage(new CarAsked()));
    private final List<Spot> went = new ArrayList<>();
    private final RoughCars cars = cars();

    @TempDir
    private Path folder;

    private RoughCars cars() {
        final Scene level = new Scene().changes().rooted(Stacked.LAND, new Plain(new Bounds(new Spot(-1e5, -1e3, -1e5),
                new Spot(1e5, 0, 1e5))), new Frame()).scene();
        return new RoughCars(new SetDown(new Garage(new CarAsked()).first(), new Frame(), false, new Around(() -> level,
                new Touches().table(), controls, new GroundIs("icy")), (x, z) -> 0), controls, now -> went.add(now
                        .nought()), () -> () -> { });
    }

    private Dial dial(final String called) {
        return controls.panel().dials().stream().filter(one -> one.name().equals(called)).findFirst().orElseThrow();
    }

    /** All of where a run by {@code roamer} went, told by {@code source}; {@code swapped} part of the way through. */
    private List<Spot> gone(final Roamer roamer, final Source source, final Optional<Keeping> keeping,
                            final Runnable swapped) {
        went.clear();
        final Roaming run = roamer.roaming(source, keeping, new Skies(new Asked(1)));
        for (int step = 0; step < LONG; step++) {
            if (step == SWAPPED) {
                swapped.run();
            }
            run.stepped(1.0 / Ridable.RATE);
        }
        return List.copyOf(went);
    }

    private Steered hands() {
        final Steered hands = new Steered(LONG);
        hands.by(step -> new Step(Set.of("W", "D"), List.of(), 0, 0, false, 0, 0, false));
        return hands;
    }

    @Test
    void onTheTyresItWasChangedToAndNotOnThoseTheDriveIsOnNow() {
        final Path file = folder.resolve("drive.walk");
        final List<Spot> first;
        try (Keeping keeping = new Keeping(file, "level ground")) {
            first = gone(cars, hands(), Optional.of(keeping), () -> dial("Its tyres").set(2));
        }
        dial("Its tyres").set(1);
        assertEquals(first, gone(cars.again(), new Replayed(file), Optional.empty(), () -> { }));
        assertEquals(1, dial("Its tyres").step(), "what is chosen for the drive itself is let be");
        assertNotEquals(first, gone(cars.again(), hands(), Optional.empty(), () -> { }), "the tyres told");
    }
}
