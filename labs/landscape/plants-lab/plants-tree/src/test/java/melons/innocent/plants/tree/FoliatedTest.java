package melons.innocent.plants.tree;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.leaf.Leaves;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * An oak in leaf, with no card: it has leaves in their thousands, every one within its crown and off the ground,
 * running one long with its upper side square to that and mostly toward the sky; and the same oak has the same
 * leaves.
 */
class FoliatedTest {

    @Test
    void anOakHasItsLeavesOnItsTwigsFacingTheSkyAndTheSameEachTime() {
        final Tree oak = Kind.OAK.tree(1);
        final List<Foliated.Hung> leaves = new Foliated(oak, new Leaves().oak().sheet()).leaves();
        System.out.println("an oak in leaf: " + leaves.size() + " leaves");
        assertTrue(leaves.size() > 50_000, "leaves in their tens of thousands: " + leaves.size());
        // a tree is grown afresh at each asking: asked once
        final double high = oak.height();
        final double reach = oak.reach();
        int skyward = 0;
        for (final Foliated.Hung leaf : leaves) {
            assertEquals(1, leaf.along().length(), 1e-9);
            assertEquals(1, leaf.faces().length(), 1e-9);
            assertEquals(0, leaf.along().dot(leaf.faces()), 1e-9, "its upper side square to the way it runs");
            assertTrue(leaf.at().y() > 100 && leaf.at().y() < high + 50, "in its crown: " + leaf.at());
            assertTrue(Math.hypot(leaf.at().x(), leaf.at().z()) < reach + 50);
            skyward += leaf.faces().dot(new Vec3(0, 1, 0)) > 0 ? 1 : 0;
        }
        assertTrue(skyward > leaves.size() * 0.9, "mostly toward the sky");
        assertEquals(leaves, new Foliated(oak, new Leaves().oak().sheet()).leaves(), "the same oak, the same leaves");
    }
}
