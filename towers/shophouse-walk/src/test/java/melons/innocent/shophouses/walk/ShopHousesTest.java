package melons.innocent.shophouses.walk;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.tenancies.lettings.Tenants;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Rows of shop houses are stood as towers are, by the same stand, every unit of each let and set in it: a row is as
 * wide, deep and high as its bays and storeys make it; a shop is walked into by its way in and not through its window;
 * a spot within a shop is in the shop; and under an arcade there is a covered walk before the shops.
 */
class ShopHousesTest {

    private final Variations rows = new Variations();
    private final Stand stand = new Stand(rows.kind(), new Matrix(new Tower(), rows.stood()));
    private final Tenants tenants = rows.tenants();
    private final Scene scene = tenants.into(stand.scene().changes()).scene();

    private Matrix.Stood called(final String said) {
        return rows.stood().stream().filter(one -> one.said().equals(said)).findFirst().orElseThrow();
    }

    @Test
    void whatSurfaceMovesNeedIsOfferedAndEveryRowAndEveryTenancyIsInTheScene() {
        stand.fits(stand.moves());
        tenants.stand().fits(tenants.stand().moves());
        assertEquals(19, rows.stood().size());
        rows.stood().forEach(one -> assertTrue(scene.things().containsKey(one.existence().id().address())));
        tenants.all().forEach(one -> assertEquals(Optional.of(new Path(one.letting().host())), scene.thing(
                one.letting().address()).attached().parent(), one.letting().address()));
        assertTrue(tenants.all().size() > 19 * 6, "every unit let: " + tenants.all().size());
    }

    @Test
    void aRowIsAsWideDeepAndHighAsItsBaysAndStoreysMakeIt() {
        final Bounds usual = scene.full(new Path(called("no arcade").existence().id().address()));
        assertEquals(6 * 450, usual.most().across() - usual.least().across(), 1);
        assertEquals(1_200, usual.most().along() - usual.least().along(), 1);
        assertEquals(420 + 3 * 300 + 100, usual.most().up(), 1, "to its parapet's top");
        final Bounds low = scene.full(new Path(called("2 storeys").existence().id().address()));
        final Bounds high = scene.full(new Path(called("6 storeys").existence().id().address()));
        assertEquals(4 * 300, high.most().up() - low.most().up(), 1);
        final Bounds small = scene.full(new Path(called("three wide bays").existence().id().address()));
        assertEquals(3 * 600, small.most().across() - small.least().across(), 1);
    }

    @Test
    void aShopIsWalkedIntoByItsWayInAndNotThroughItsWindowAndUnderAnArcadeThereIsAWalkBeforeIt() {
        final KeptOut kept = new KeptOut(new InScene(scene));
        final Matrix.Stood usual = called("no arcade");
        // the row fronts the most along, as everything is made, its street's left its most across
        final double front = usual.along() + 600;
        // the first shop lies from 20 cm in from the row's end to 10 cm short of the next line; its way in mid-way
        final double door = usual.across() + (1_330 + 910) / 2.0;
        final double window = door - 130;
        assertEquals(front - 150, kept.allowed(new Vec3(door, 2, front + 150), new Vec3(door, 2, front - 150)).z(),
                1e-6, "in by the way in");
        assertEquals(Optional.of(new Path(usual.existence().id().address() + ": bay 1 of storey 1")), scene.space(
                new melons.innocent.core.motion.Spot(door, 150, front - 300)), "and in the shop");
        assertEquals(front + 40, kept.allowed(new Vec3(window, 2, front + 40), new Vec3(window, 2, front - 20)).z(),
                1e-6, "stopped by the glass");
        final Matrix.Stood arcaded = called("an arcade 3.6 m deep");
        final double under = arcaded.along() + 600 - 180;
        final double between = arcaded.across() + 3 * 450 - 225;
        assertEquals(under, kept.allowed(new Vec3(between, 2, arcaded.along() + 600 + 150), new Vec3(between, 2,
                under)).z(), 1e-6, "under the arcade, between two piers");
    }
}
