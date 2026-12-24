package melons.innocent.plants.tree;

import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What of a view a tree's boughs fill, by arithmetic: a bar as much as it is long and thick as it is seen, one behind
 * another no more than one, and a grown tree no more than all of its boughs one by one, shared out by height.
 */
class ScreenTest {

    private Bough bar(final Vec3 from, final Vec3 to, final double thick) {
        return new Bough(List.of(from, to), List.of(thick, thick), 0, -1);
    }

    @Test
    void anUprightBarFillsAllOfItsSideFromLevelAndLessTheHigherItIsSeenFrom() {
        final Screen post = new Screen(List.of(bar(new Vec3(0, 0, 0), new Vec3(0, 1_000, 0), 1)));
        assertEquals(2_000, post.from(0), 40);
        assertEquals(1_000, post.from(60), 40);
        assertEquals(0, post.from(90), 1);
    }

    @Test
    void aBarRightBehindAnotherAddsLittleAndOneBesideItAllItIs() {
        final Bough one = bar(new Vec3(0, 500, 0), new Vec3(0, 1_500, 0), 10);
        final double alone = new Screen(List.of(one)).from(0);
        assertEquals(alone, new Screen(List.of(one, one)).from(0), 0.05 * alone);
        assertEquals(2 * alone, new Screen(List.of(one, bar(new Vec3(0, 2_500, 0), new Vec3(0, 3_500, 0), 10))).from(0),
                0.01 * alone);
    }

    @Test
    void anOaksBandsComeToWhatItFillsFromLevelWhichIsLessThanAllItsBoughs() {
        final Screen oak = new Screen(Kind.OAK.tree(1).boughs());
        final double level = oak.from(0);
        assertEquals(level, Arrays.stream(oak.bands(40, 50)).sum(), 1e-6 * level);
        assertTrue(level < 1.3 * new SideOn(oak.boughs()).area() && level > 0.6 * new SideOn(oak.boughs()).area(),
                level + " of " + new SideOn(oak.boughs()).area());
    }
}
