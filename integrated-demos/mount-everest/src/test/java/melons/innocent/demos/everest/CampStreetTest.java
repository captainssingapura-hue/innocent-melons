package melons.innocent.demos.everest;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.attributes.Ask;
import melons.innocent.core.attributes.Plan;
import melons.innocent.core.attributes.Resolver;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.real.Place;
import melons.innocent.grounds.real.RealLand;
import melons.innocent.grounds.works.Borne;
import melons.innocent.grounds.works.Filled;
import melons.innocent.grounds.works.Sited;
import melons.innocent.shophouses.core.Fronts;
import melons.innocent.shophouses.core.ShopHouse;
import melons.innocent.shophouses.core.Signs;
import melons.innocent.towers.core.Tower;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The commercial street at Everest's base camp, with no window: six rows of shop houses beside the glass tower, every
 * row at one level on an earthwork of its own whose piers reach the solid layer, no two earthworks in each other's
 * way or the tower's, every shop's name on one board and reading rightly from the street, and a shop walked into from
 * the gap. It is passed over where the elevation cache has not the files.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CampStreetTest {

    private OnEverest built;
    private Sited sited;
    private Scene scene;

    @BeforeAll
    void sitedOnce() {
        Assumptions.assumeTrue(Files.isRegularFile(Path.of(System.getProperty("elevation.cache", System.getProperty(
                "user.home") + "/.innocent-melons/elevation/copernicus-glo30"),
                "Copernicus_DSM_COG_10_N27_00_E086_00_DEM.tif")), "the elevation cache has not the files");
        built = new OnEverest(new RealLand(new Place("everest")), new Tower());
        sited = new Sited(built.camp().real().relief(), built.kinds(), built.composed());
        scene = sited.scene();
    }

    private List<Sited.Plot> street() {
        return sited.plots().stream().filter(plot -> plot.stood().existence().id().kind().equals(
                built.street().kind().kind())).toList();
    }

    /** Where a plot's groundwork lies on the land, across and along. */
    private Bounds laid(final Sited.Plot plot) {
        final Bounds block = sited.block(plot);
        final Spot at = new Spot(plot.site().across(), 0, plot.site().along());
        return new Bounds(block.least().plus(at), block.most().plus(at));
    }

    @Test
    void everyRowOfTheStreetStandsAtTheOneLevelOnAnEarthworkOfItsOwnWhosePiersReachTheSolidLayer() {
        final List<Sited.Plot> rows = street();
        assertEquals(6, rows.size());
        final double level = built.street().level();
        double tallest = 0;
        for (final Sited.Plot row : rows) {
            assertEquals(level, row.site().foot(), 1e-9, row.name());
            assertTrue(row.filled().orElseThrow() instanceof Filled.Earth, row.name());
            assertEquals(List.of(), new Borne(sited.bears(row), sited.anchors(row), sited.relief(), row.site())
                    .problems(), row.name());
            tallest = Math.max(tallest, -sited.block(row).least().up());
        }
        System.out.printf("the street's level %.1f m over the map's base; its tallest earthwork wall %.1f m%n",
                level / 100, tallest / 100);
        // the rows' walls go down as far as the land under each asks, so not all alike
        assertTrue(rows.stream().map(row -> sited.block(row).least().up()).distinct().count() > 1);
    }

    @Test
    void noTwoEarthworksApronsAndAllLieInEachOthersWayNorInTheTowersGroundworks() {
        final List<Sited.Plot> all = sited.plots();
        assertEquals(7, all.size());
        for (int one = 0; one < all.size(); one++) {
            for (int other = one + 1; other < all.size(); other++) {
                final Bounds a = laid(all.get(one));
                final Bounds b = laid(all.get(other));
                final boolean apart = a.most().across() <= b.least().across() || b.most().across() <= a.least()
                        .across() || a.most().along() <= b.least().along() || b.most().along() <= a.least().along();
                assertTrue(apart, all.get(one).name() + " and " + all.get(other).name());
            }
        }
    }

    @Test
    void everyShopOfTheListIsNamedOnExactlyOneBoardAndEveryNameReadsRightlyFromTheGap() {
        final ShopHouse kind = built.street().kind();
        final List<String> named = new ArrayList<>();
        for (final Sited.Plot row : street()) {
            final Signs.Named signs = (Signs.Named) row.stood().existence().given().get(kind.signs());
            final Faces faces = new Resolver(new Plan(kind.all()), wanted -> Map.of(row.stood().existence().id(),
                    row.stood().existence())).resolved(List.of(new Ask(row.stood().existence().id(), kind.faces())))
                    .value(new Ask(row.stood().existence().id(), kind.faces()), Faces.class).orElseThrow();
            assertEquals(signs.boards().size(), faces.sheets().size(), "a board's name to each shop of " + row.name());
            signs.boards().forEach(board -> named.add(board.name()));
            final boolean south = row.stood().existence().given().get(kind.fronts()) instanceof Fronts.TowardMore;
            // the names face the gap, and the first is on the left as one faces the row from the gap
            final double toward = south ? 1 : -1;
            faces.sheets().forEach(sheet -> sheet.patches().forEach(patch -> assertEquals(toward, patch.facings()
                    .getFirst().along(), 1e-9)));
            final double first = middle(faces.sheets().getFirst());
            final double last = middle(faces.sheets().getLast());
            assertTrue(south ? first > last : first < last, row.name() + " named from the street's left");
        }
        final List<String> listed = List.of("MIXUE", "GUMING", "CHABAIDAO", "AUNTEA JENNY", "SHUYI", "YIHETANG",
                "COCO", "CHAGEE", "LUCKIN COFFEE", "COTTI COFFEE", "LUCKY CUP", "DQ", "WALLACE", "TASTIEN", "KFC",
                "MCDONALDS", "MEIYIJIA", "LAWSON", "FAMILYMART", "7-ELEVEN", "STINKY TOFU", "CHANGSHA SAUSAGE",
                "GIANT SQUID", "CHICKEN WING RICE", "ONE METRE SKEWER");
        listed.forEach(name -> assertEquals(1, named.stream().filter(name::equals).count(), name));
        assertEquals(named.size(), named.stream().distinct().count(), "no name twice");
        assertEquals(30, named.size(), "the listed shops and five for outdoor clothes and gear");
    }

    private double middle(final Sheet sheet) {
        return sheet.patches().stream().flatMap(patch -> patch.corners().stream()).mapToDouble(spot -> spot.across())
                .average().orElseThrow();
    }

    @Test
    void aFigureGoesFromTheGapIntoAShopByItsWayInOnEitherSideAndStandsOnItsFloor() {
        final KeptOut kept = new KeptOut(new InScene(scene, false));
        final Underneath below = new Underneath(new InScene(scene, false), -1_000_000);
        for (final Sited.Plot row : List.of(street().get(0), street().get(4))) {
            final boolean south = row.stood().existence().given().get(built.street().kind().fronts())
                    instanceof Fronts.TowardMore;
            final double front = row.site().along() + (south ? 600 : -600);
            final double inward = south ? -1 : 1;
            // the shop at the row's least across: its way in is the first 110 cm beside its wall
            final double door = row.site().across() - sited.skeleton(row).wide() + 10 + 55;
            final double up = row.site().foot() + 2;
            final Vec3 inTheGap = new Vec3(door, up, front - inward * 140);
            final Vec3 inside = new Vec3(door, up, front + inward * 200);
            assertEquals(inside.z(), kept.allowed(inTheGap, inside).z(), 1e-6, "into a shop of " + row.name());
            assertEquals(row.site().foot(), below.under(door, front + inward * 200, up + 100), 1, "on its floor");
            assertEquals(row.site().foot(), below.under(door, front - inward * 100, up + 100), 1,
                    "and on its earthwork's apron before it");
        }
        assertFalse(scene.things().isEmpty());
    }
}
