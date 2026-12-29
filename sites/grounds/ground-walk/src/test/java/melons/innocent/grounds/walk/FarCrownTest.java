package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.plants.mocks.Guise;
import melons.innocent.plants.mocks.InLeaf;
import melons.innocent.plants.mocks.Look;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A crown far off is of the colour of the tree as it looks. */
class FarCrownTest {

    private final TreesFormed formed = new TreesFormed();

    private FarCrown crown(final Growing tree, final InLeaf leaf, final boolean snowed) {
        return new FarCrown(leaf, formed.parts(new Guise(tree, new Look(leaf, snowed))));
    }

    private double light(final Vec3 colour) {
        return (colour.x() + colour.y() + colour.z()) / 3;
    }

    @Test
    void aLarchIsGreenInSummerAndGoldInAutumn() {
        final Vec3 summer = crown(Growing.LARCH, InLeaf.FULL, false).colour();
        final Vec3 autumn = crown(Growing.LARCH, InLeaf.TURNING, false).colour();
        assertTrue(summer.y() > summer.x() && autumn.x() > autumn.y(), summer + ", " + autumn);
    }

    @Test
    void aBareCrownHidesLessThanOneInLeaf() {
        assertEquals(1, crown(Growing.BROADLEAF, InLeaf.FULL, false).covers());
        assertTrue(crown(Growing.BROADLEAF, InLeaf.BARE, false).covers() < 1);
    }

    @Test
    void withSnowOnItItIsLighter() {
        for (final Growing tree : Growing.values()) {
            if (tree.tree()) {
                assertTrue(light(crown(tree, InLeaf.FULL, true).colour()) > light(crown(tree, InLeaf.FULL, false)
                        .colour()) + 0.1, tree.title());
            }
        }
    }
}
