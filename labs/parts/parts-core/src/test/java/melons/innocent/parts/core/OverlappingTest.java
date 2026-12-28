package melons.innocent.parts.core;

import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.space.Vec3;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Parts in each other: found where nothing joins them, not where something does, and one pair for its mirror too. */
class OverlappingTest {

    private Part box(final String name, final boolean paired, final double wide) {
        return new Part(name, Group.FRAME, paired, List.of(new Point("middle", new Vec3(0, 0, 0)),
                new Point("by, right",
                new Vec3(10, 0, 0)), new Point("by, left", new Vec3(-10, 0, 0))), new Cuboid(wide, 4, 4).formed(),
                new Made(Material.STEEL, true));
    }

    private List<Overlapping.Pair> found(final double wide) {
        final Part root = box("root", false, 30);
        final Part arm = box("arm", true, 6);
        final Part tip = box("tip", true, wide);
        final Platform platform = new Platform("three", root, List.of(new Connection("arm", root, "by, right", arm,
                "middle", Joining.WELDED), new Connection("tip", arm, "by, right", tip, "middle", Joining.WELDED)));
        return new Overlapping(platform, new Assembly(platform).assembled(), 0.25).found(0.05);
    }

    @Test
    void foundOnlyWhereNothingJoinsThem() {
        assertEquals(List.of(), found(8), "the arm in the root it is welded to, the tip well out");
        final List<Overlapping.Pair> pairs = found(14);
        assertEquals(2, pairs.size(), "the right tip in the root and the left one: " + pairs);
        assertTrue(pairs.stream().allMatch(p -> Math.abs(p.volume() - 2 * 4 * 4) < 4), pairs.toString());
    }
}
