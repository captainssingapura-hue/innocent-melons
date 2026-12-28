package melons.innocent.grounds.works;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.core.Facing;
import melons.innocent.grounds.core.Pad;
import melons.innocent.grounds.core.Relief;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.towers.core.Skeleton;
import melons.innocent.towers.core.Tower;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Buildings sited facing any way: the house on the plateau's rim turned a quarter and turned some way between, and a
 * row of shop houses beside it turned the same way. Each stands, with its groundwork, turned about its middle as it is
 * told; its pit is dug turned with it, its piers reach the solid layer where they are turned to, and it is joined to
 * its groundwork and to nothing else.
 */
class TurnedSiteTest {

    private final Relief natural = new Relief();
    private final Tower tower = new Tower();
    private final ShopHouse rows = new ShopHouse();
    private final Facing some = new Facing(0.6, 0.8);

    private Sited.Asked house(final Facing facing) {
        final Sited.Asked usual = new Rim().asked();
        return new Sited.Asked(usual.building(), usual.said(), usual.across(), usual.along(), usual.filled(),
                usual.level(), facing);
    }

    private Sited sited(final Facing facing) {
        final Sited.Asked house = house(facing);
        final Sited.Asked row = new Sited.Asked(rows.existence("a row", Map.of()), "a row beside it", house.across()
                + 4_000, house.along(), Optional.of(new Filled.Pillars(20)), house.level(), facing);
        return new Sited(natural, List.of(tower, rows), List.of(house, row));
    }

    @Test
    void aSquareHouseTurnedAQuarterStandsAtTheSameLevelOnTheSameLand() {
        final Site usual = new Sited(natural, tower, List.of(house(new Facing()))).plots().getFirst().site();
        final Site turned = new Sited(natural, tower, List.of(house(new Facing(1, 0)))).plots().getFirst().site();
        assertEquals(usual.foot(), turned.foot());
        assertEquals(new Facing(1, 0), turned.facing());
    }

    @Test
    void turnedAnyWayEachStandsTurnedAboutItsMiddleWithItsGroundworkAndIsJoinedToItAndToNothingElse() {
        final Sited sited = sited(some);
        final Scene scene = sited.scene();
        for (final Sited.Plot plot : sited.plots()) {
            assertEquals(some, plot.site().facing());
            final Skeleton frame = sited.skeleton(plot);
            final Frame building = scene.frame(new Path(plot.name()));
            final Spot corner = building.outward(new Spot(frame.wide(), 0, frame.deep()));
            final Spot told = plot.site().onLand(frame.wide(), frame.deep());
            assertEquals(0, corner.minus(told).length(), 1e-6, plot.name() + "'s corner where it is turned to");
            final Spot ahead = building.outward(new Spot(0, 0, 100)).minus(building.at());
            assertEquals(60, ahead.across(), 1e-9, "its front facing as it is told");
            assertEquals(80, ahead.along(), 1e-9);
            assertEquals(0, scene.frame(new Path(plot.work())).at().minus(building.at()).length(), 1e-9,
                    "its groundwork with it");
            assertEquals(List.of(), new Borne(sited.bears(plot), sited.anchors(plot), sited.relief(), plot.site())
                    .problems(), "every pier down to the solid layer, under where it is turned to");
        }
        assertEquals(List.of(), new Joined(sited).problems());
    }

    @Test
    void everyFloorAndStepOfItAndOfItsGroundworkSaysWhatItIsMadeOf() {
        assertEquals(List.of(), new Saying(new Composed(sited(some))).nothing());
    }

    @Test
    void itsPitIsDugTurnedWithItAndWhatItPutsIsWhereItIsTurnedTo() {
        final Sited sited = sited(some);
        final Sited.Plot plot = sited.plots().getFirst();
        final Pad pit = sited.cut(plot);
        assertEquals(some, pit.facing());
        final Bounds block = sited.block(plot);
        for (final double x : new double[] {block.least().across(), block.most().across()}) {
            for (final double z : new double[] {block.least().along(), block.most().along()}) {
                final Spot on = plot.site().onLand(x, z);
                assertEquals(plot.site().foot(), pit.high(on.across(), on.along()), 1e-6,
                        "the block's corner over the pit's floor");
            }
        }
        final Work work = sited.work(plot);
        for (final Bounds pier : sited.solid(plot)) {
            final Spot middle = plot.site().frame().outward(new Spot((pier.least().across() + pier.most().across())
                    / 2, (pier.least().up() + pier.most().up()) / 2, (pier.least().along() + pier.most().along()) / 2));
            assertEquals(Does.ADDS, work.at(middle), "a pier where it is turned to");
        }
        final Bounds first = sited.solid(plot).getFirst();
        final Spot unturned = new Spot(plot.site().across() + first.middle().across(), plot.site().foot() + first
                .middle().up(), plot.site().along() + first.middle().along());
        assertTrue(work.at(unturned) != Does.ADDS, "and not where it would be unturned");
    }

    @Test
    void aRowTurnedFrontsTheWayItIsToldItsShopfrontsAtTheMostAlongOfItsOwnFrame() {
        final Sited sited = sited(some);
        final Sited.Plot row = sited.plots().getLast();
        final Frame frame = sited.scene().frame(new Path(row.name()));
        final Spot front = frame.outward(new Spot(0, 0, sited.skeleton(row).deep())).minus(frame.at());
        assertEquals(0.6, front.across() / front.length(), 1e-9, "its front toward its facing");
        assertEquals(0.8, front.along() / front.length(), 1e-9);
    }
}
