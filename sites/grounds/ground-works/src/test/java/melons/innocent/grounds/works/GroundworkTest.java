package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Boxes;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.towers.core.Tower;
import melons.innocent.grounds.core.growing.Grounds;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A low house on the plateau's rim, 20 m square, where the land falls some 10 m across it, with no window: on a
 * groundwork of piers, on the same as a solid block, and on none.
 */
class GroundworkTest {

    private final Sited piers = new Rim().sited();
    private final Sited block = new Rim().sited(new Filled.Solid());
    private final Sited.Plot plot = piers.plots().getFirst();
    private final Relief natural = new Relief();
    /** The same house, asked to stand with no groundwork. */
    private final Sited bare = new Sited(natural, new Tower(), List.of(new Sited.Asked(new Rim().asked().building(),
            "bare", plot.site().across(), plot.site().along(), Optional.empty())));

    @Test
    void theLandFallsAwayUnderTheHouseAndItsFootIsPutLevelBetweenTheHighSideAndTheLow() {
        double least = Double.MAX_VALUE;
        double most = -Double.MAX_VALUE;
        for (double x = -1_000; x <= 1_000; x += 500) {
            for (double z = -1_000; z <= 1_000; z += 500) {
                final double high = natural.natural(plot.site().across() + x, plot.site().along() + z);
                least = Math.min(least, high);
                most = Math.max(most, high);
            }
        }
        assertTrue(most - least > 600, "the land falls " + (most - least) + " cm under it");
        assertTrue(plot.site().foot() < most - 150 && plot.site().foot() > least + 150, "its foot "
                + plot.site().foot() + " between " + least + " and " + most);
    }

    @Test
    void everyPlaceTheHouseBearsHasAPierUnderItThatGoesDownToTheSolidLayer() {
        for (final Sited sited : List.of(piers, block)) {
            final Sited.Plot one = sited.plots().getFirst();
            assertEquals(20, sited.bears(one).feet().size(), "sixteen columns and four core walls");
            assertEquals(List.of(), new Borne(sited.bears(one), sited.anchors(one), sited.relief(), one.site())
                    .problems());
            // and a pier that stopped short would be found
            final List<Bounds> shorter = sited.anchors(one).piers().stream().map(pier -> new Bounds(
                    pier.least().plus(new Spot(0, 300, 0)), pier.most())).toList();
            assertFalse(new Borne(sited.bears(one), new Anchors(sited.anchors(one).block(), shorter), sited.relief(),
                    one.site()).problems().isEmpty());
        }
    }

    @Test
    void inTheBoxModelTheGroundworkIsOneBlockAsWideAsTheHouseWhateverItIsFilledWith() {
        final Bounds solid = block.block(block.plots().getFirst());
        assertEquals(solid, piers.block(plot), "the same block either way");
        assertEquals(2_000, solid.most().across() - solid.least().across(), 1e-9);
        assertEquals(2_000, solid.most().along() - solid.least().along(), 1e-9);
        assertEquals(0, solid.most().up(), 1e-9, "its top is the house's foot");
        assertTrue(solid.least().up() < -1_200, "and it goes down past the low side to the solid layer: " + solid);
        // met and seen, one is the block and the other its piers, with room between them
        assertEquals(List.of(solid), block.solid(block.plots().getFirst()));
        assertEquals(20, piers.solid(plot).size());
        assertTrue(new Boxes(List.of(solid)).hold(new Boxes(piers.solid(plot)).round()), "the block holds every pier");
    }

    @Test
    void theLandIsCutToTheGroundworksPadAndNowhereElse() {
        for (double x = -1_000; x <= 1_000; x += 250) {
            for (double z = -1_000; z <= 1_000; z += 250) {
                assertTrue(piers.relief().high(plot.site().across() + x, plot.site().along() + z)
                        <= plot.site().foot() + 1e-9, "no land over its foot");
            }
        }
        assertEquals(natural.natural(plot.site().across() + 3_000, plot.site().along()), piers.relief().high(
                plot.site().across() + 3_000, plot.site().along()), 1e-9, "and 30 m off the land is as it lay");
    }

    @Test
    void whatIsCutOutOfTheLandIsTheGroundworksOwnAndGoesWithItsBlock() {
        for (final Sited sited : List.of(piers, block, new Rim().sited(new Filled.Earth(20, 150)))) {
            assertEquals(sited.plots().stream().map(sited::cut).toList(), sited.relief().pads());
            for (final Sited.Plot one : sited.plots()) {
                assertEquals(sited.block(one).most().across() + 150, sited.cut(one).wide(), 1e-9);
                assertEquals(sited.block(one).most().along() + 150, sited.cut(one).deep(), 1e-9);
                assertEquals(one.site().foot(), sited.cut(one).level(), 1e-9);
            }
        }
        // a building with no groundwork has nothing cut for it
        assertEquals(List.of(), bare.relief().pads());
    }

    @Test
    void theGroundworkAndTheHouseStandAtTheTopLevelWhereTheyAreInTheWorldAttachedToNothing() {
        for (final Sited sited : List.of(piers, block)) {
            final Scene scene = sited.scene();
            // what is stacked is attached to nothing: it is found by the index of what stands at the top level
            assertEquals(Optional.empty(), scene.thing(plot.work()).attached().parent());
            assertEquals(Optional.empty(), scene.thing(Rim.HOUSE).attached().parent());
            assertTrue(scene.roots().containsAll(List.of(Stacked.LAND, plot.work(), Rim.HOUSE)));
            assertEquals(plot.site().foot(), scene.frame(new Path(plot.work())).outward(new Spot(0, 0, 0)).up(), 1e-9);
            assertEquals(plot.site().foot(), scene.frame(new Path(Rim.HOUSE)).outward(new Spot(0, 0, 0)).up(), 1e-9);
        }
        final Scene alone = bare.scene();
        assertEquals(Optional.empty(), alone.thing(Rim.HOUSE).attached().parent());
        assertFalse(alone.things().containsKey(plot.work()), "and no groundwork is in the scene");
        assertEquals(plot.site().foot(), alone.frame(new Path(Rim.HOUSE)).outward(new Spot(0, 0, 0)).up(), 1e-9);
    }

    @Test
    void theSceneIsChangedForAnotherWhileItIsWalkedAndWhatIsUnderASpotFollows() {
        final InScene setting = new InScene(piers.scene(), false);
        final Underneath below = new Underneath(setting, -100_000);
        final double roof = plot.site().foot() + 450 + 3 * 390;
        // a spot under the house's low corner, between two piers: open to the land with piers, solid with the block
        final double x = plot.site().across() - 750;
        final double z = plot.site().along() - 750;
        for (final Sited sited : List.of(piers, block, bare)) {
            setting.become(sited.scene());
            assertEquals(roof, below.under(plot.site().across() + 700, plot.site().along()), 40, "its roof");
            assertEquals(sited.relief().high(x - 2_000, z), below.under(x - 2_000, z), 60, "the land beside");
        }
    }

    @Test
    void whatIsBelowAFlightInsideTheHouseIsTheFloorItIsOverAndNotTheRoof() {
        final Underneath below = new Underneath(new InScene(piers.scene(), false), -100_000);
        final double x = plot.site().across() + 700;
        final double z = plot.site().along();
        final double foot = plot.site().foot();
        assertEquals(foot + 450 + 3 * 390, below.under(x, z), 40, "from over everything, its roof");
        assertEquals(foot + 450, below.under(x, z, foot + 450 + 150), 1, "a metre and a half up in its first storey");
        assertEquals(foot + 450 + 390, below.under(x, z, foot + 450 + 390 + 150), 1, "and in the storey over that");
        assertEquals(foot, below.under(x, z, foot + 150), 1, "and on its ground floor");
    }

    @Test
    void theGroundUnderTheHouseAndAllThatIsDugRoundItIsTheGroundworksAndOnlyOnThePitsSidesGrowsAnything() {
        final Grounds grounds = new Composed(piers).blocks().grounds();
        int floor = 0;
        int sides = 0;
        for (double x = -3_000; x <= 3_000; x += 200) {
            for (double z = -3_000; z <= 3_000; z += 200) {
                final double across = plot.site().across() + x;
                final double along = plot.site().along() + z;
                final double land = natural.natural(across, along);
                final boolean its = Math.abs(x) <= 1_000 && Math.abs(z) <= 1_000 || piers.relief().high(across, along)
                        < land - 0.1;
                final Optional<Grounds.Owned> whose = grounds.at(across, along, land);
                assertEquals(its, whose.isPresent(), x + ", " + z);
                whose.ifPresent(one -> assertTrue(one.of().equals(plot.work()) && !one.left().woods() && one.left()
                        .leans().isPresent() == one.left().under() > one.left().up()));
                floor += whose.filter(one -> one.left().leans().isEmpty()).isPresent() ? 1 : 0;
                sides += whose.filter(one -> one.left().leans().isPresent()).isPresent() ? 1 : 0;
            }
        }
        assertTrue(floor >= 11 * 11 && sides > 0, floor + " of its floor, " + sides + " of its sides");
        assertEquals(Optional.empty(), new Composed(bare).blocks().grounds().at(plot.site().across(), plot.site()
                .along(), 0), "one with no groundwork takes nothing");
    }
}
