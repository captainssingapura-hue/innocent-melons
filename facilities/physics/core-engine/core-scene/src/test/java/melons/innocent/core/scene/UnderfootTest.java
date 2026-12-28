package melons.innocent.core.scene;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A yard of stone with a step of wood on it, turned and set down off the middle: what is stood on is the uppermost
 * there, a part that says nothing of itself is of what its whole says, and both are asked in their own frames.
 */
class UnderfootTest {

    private record Stone() implements Node {
    }

    private record Slate() implements Node {
    }

    private record Wood() implements Node {
    }

    /** The yard: slate on its left half, stone on its right, but for the step, which is of wood. */
    private Scene yard(final double degrees) {
        final Umbrella slab = new Plain(new Bounds(new Spot(-300, -20, -300), new Spot(300, 0, 300)));
        final Umbrella step = new Clad(new Plain(new Bounds(new Spot(-50, 0, -50), new Spot(50, 15, 50))),
                any -> Optional.of(new Wood()));
        final Umbrella both = new Clad(new Made(Map.of("slab", new Umbrella.Fitted(new Frame(), slab), "step",
                new Umbrella.Fitted(new Frame(new Spot(200, 0, 0)), step))), spot -> Optional.of(spot.across() < 0
                        ? new Slate() : new Stone()));
        return new Scene().changes().rooted("the yard", both, new Frame(new Spot(1_000, 40, 0), degrees)).scene();
    }

    private Underfoot.On on(final Scene scene, final double across, final double along) {
        final Spot feet = scene.frame(new Path("the yard")).outward(new Spot(across, 1, along));
        return new Underfoot(scene).at(feet).orElseThrow();
    }

    @Test
    void aPartIsOfWhatItSaysItselfAndElseOfWhatItsWholeSaysThere() {
        for (final double degrees : new double[] {0, 30, 180}) {
            final Scene scene = yard(degrees);
            assertEquals(Optional.of(new Slate()), on(scene, -100, 40).of());
            assertEquals(Optional.of(new Stone()), on(scene, 100, 40).of());
            assertEquals(new Path("the yard", "slab"), on(scene, 100, 40).path());
            assertEquals(Optional.of(new Wood()), on(scene, 200, 40).of());
            assertEquals(55, on(scene, 200, 40).spot().up(), 0.01, "on the step, not on the slab under it");
        }
    }

    @Test
    void whatSaysNothingIsStoodOnAndOfNothingKnownAndOverNothingNothingIs() {
        final Scene bare = new Scene().changes().rooted("a block", new Plain(new Bounds(new Spot(0, 0, 0), 100)),
                new Frame()).scene();
        assertEquals(Optional.empty(), new Underfoot(bare).at(new Spot(0, 100, 0)).orElseThrow().of());
        assertTrue(new Underfoot(bare).at(new Spot(0, 400, 0)).isEmpty(), "in the air over it");
        assertTrue(new Underfoot(bare).at(new Spot(300, 100, 0)).isEmpty(), "beside it");
    }
}
