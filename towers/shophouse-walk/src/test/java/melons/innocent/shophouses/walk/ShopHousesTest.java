package melons.innocent.shophouses.walk;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Rows of shop houses are stood as towers are, by the same stand, and are what they are said to be: as wide, deep
 * and high as their shops and storeys make them; a shop is walked into by its way in and not through its window;
 * and under an arcade there is a covered walk before the shops.
 */
class ShopHousesTest {

    private final Variations rows = new Variations();
    private final Stand stand = new Stand(rows.kind(), new Matrix(new Tower(), rows.stood()));
    private final Scene scene = stand.scene();

    private Matrix.Stood called(final String said) {
        return rows.stood().stream().filter(one -> one.said().equals(said)).findFirst().orElseThrow();
    }

    private Bounds whole(final Matrix.Stood one) {
        return scene.full(new Path(one.existence().id().address()));
    }

    @Test
    void whatSurfaceMovesNeedIsOfferedAndEveryRowIsInTheScene() {
        stand.fits(stand.moves());
        assertEquals(20, rows.stood().size());
        rows.stood().forEach(one -> assertTrue(scene.things().containsKey(one.existence().id().address())));
    }

    @Test
    void aRowIsAsWideDeepAndHighAsItsShopsAndStoreysMakeIt() {
        final Bounds usual = whole(called("no arcade"));
        assertEquals(6 * 450, usual.most().across() - usual.least().across(), 1);
        assertEquals(1_200 + 8, usual.most().along() - usual.least().along(), 1, "and its boards before it");
        assertEquals(420 + 3 * 300 + 100, usual.most().up(), 1, "to its parapet's top");
        final Bounds low = whole(called("2 storeys"));
        final Bounds high = whole(called("6 storeys"));
        assertEquals(4 * 300, high.most().up() - low.most().up(), 1);
        final Bounds small = whole(called("three wide shops"));
        assertEquals(3 * 600, small.most().across() - small.least().across(), 1);
    }

    @Test
    void aShopIsWalkedIntoByItsWayInAndNotThroughItsWindowAndUnderAnArcadeThereIsAWalkBeforeIt() {
        final KeptOut kept = new KeptOut(new InScene(scene));
        final Matrix.Stood usual = called("no arcade");
        final double front = usual.along() - 600;
        // the first shop: its way in is the first 110 cm beside its left wall, its window the rest
        final double door = usual.across() - 3 * 450 + 10 + 55;
        final double window = usual.across() - 3 * 450 + 280;
        final Vec3 atTheDoor = new Vec3(door, 2, front - 150);
        assertEquals(front + 150, kept.allowed(atTheDoor, new Vec3(door, 2, front + 150)).z(), 1e-6, "in by the door");
        // a step that would end in the pane is not taken: a flight is tried where each step ends
        final Vec3 atTheWindow = new Vec3(window, 2, front - 40);
        assertEquals(front - 40, kept.allowed(atTheWindow, new Vec3(window, 2, front + 8)).z(), 1e-6,
                "stopped by the glass");
        final Matrix.Stood arcaded = called("an arcade 3.6 m deep");
        final double under = arcaded.along() - 600 + 180;
        final double between = arcaded.across() - 3 * 450 + 225;
        assertEquals(under, kept.allowed(new Vec3(between, 2, arcaded.along() - 600 - 150), new Vec3(between, 2,
                under)).z(), 1e-6, "under the arcade, between two piers");
    }
}
