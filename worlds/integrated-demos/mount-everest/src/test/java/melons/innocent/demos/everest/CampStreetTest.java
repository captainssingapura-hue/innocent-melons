package melons.innocent.demos.everest;

import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.works.Borne;
import melons.innocent.grounds.works.Filled;
import melons.innocent.grounds.works.Sited;
import melons.innocent.tenancies.brands.Brands;
import melons.innocent.tenancies.core.Signage;
import melons.innocent.tenancies.core.Standard;
import melons.innocent.tenancies.core.Tenancy;
import melons.innocent.tenancies.lettings.Tenanted;
import melons.innocent.tenancies.lettings.Tenants;
import melons.innocent.towers.core.Matrix;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The commercial street at Everest's base camp, with no window: six rows of shop houses beside the glass tower, every
 * row at one level on an earthwork of its own whose piers reach the solid layer, no two earthworks in each other's
 * way or the tower's; every shop let as the map says, its brand on one sign facing the gap and reading from its
 * left, no real chain named;
 * and a figure walked from the apron into the McDaniels and up its stair, upstairs being in the restaurant, which is
 * in its row, which stands on its groundwork. It is passed over where the elevation cache has not the files.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CampStreetTest {

    private static final String RESTAURANT = "McDaniels at the camp street";
    /** In, a turn to the left, along to the stair at the left side, a turn back, and up. */
    private static final String UP = "CONTROL:0.3;SHIFT+W:0.6;@-90:0.5;SHIFT+W:1.8;@90:0.5;SHIFT+W:3.2;:1";

    private Street street;

    @BeforeAll
    void sitedOnce() {
        Assumptions.assumeTrue(new Cached().has(), "the elevation cache has not the files");
        street = new Street();
    }

    private List<Sited.Plot> rows() {
        return street.sited().plots().stream().filter(plot -> plot.stood().existence().id().kind().equals(
                street.built().street().kind().kind())).toList();
    }

    /** Where a plot's groundwork lies on the land, across and along. */
    private Bounds laid(final Sited.Plot plot) {
        final Bounds block = street.sited().block(plot);
        final Spot at = new Spot(plot.site().across(), 0, plot.site().along());
        return new Bounds(block.least().plus(at), block.most().plus(at));
    }

    @Test
    void everyRowOfTheStreetStandsAtTheOneLevelOnAnEarthworkOfItsOwnWhosePiersReachTheSolidLayer() {
        final List<Sited.Plot> rows = rows();
        assertEquals(6, rows.size());
        final double level = street.built().street().level();
        for (final Sited.Plot row : rows) {
            assertEquals(level, row.site().foot(), 1e-9, row.name());
            assertTrue(row.filled().orElseThrow() instanceof Filled.Earth, row.name());
            assertEquals(List.of(), new Borne(street.sited().bears(row), street.sited().anchors(row),
                    street.sited().relief(), row.site()).problems(), row.name());
        }
        assertTrue(rows.stream().map(row -> street.sited().block(row).least().up()).distinct().count() > 1);
    }

    @Test
    void noTwoEarthworksApronsAndAllLieInEachOthersWayNorInTheTowersGroundworks() {
        final List<Sited.Plot> all = street.sited().plots();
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
    void everyBrandIsOnExactlyOneSignFacingTheGapAndReadingFromItsLeftAndNoRealChainIsNamed() {
        final Tenants tenants = street.sited().tenants().orElseThrow();
        final List<String> named = new ArrayList<>();
        for (final Matrix.Stood one : tenants.stand().matrix().stood()) {
            final Tenanted tenanted = tenants.all().stream().filter(it -> it.tenancy().equals(one.existence()))
                    .findFirst().orElseThrow();
            final Faces faces = tenants.stand().faces(one);
            final Signage signage = (Signage) one.existence().given().get(new Tenancy().sign());
            // the street's own signs, and not the boards on the camp's tower
            if (faces.sheets().isEmpty() || signage.said().isBlank() || !tenanted.letting().host().startsWith(
                    "the camp street")) {
                continue;
            }
            named.add(signage.said());
            final Frame frame = street.frame(tenanted);
            final Sheet name = faces.sheets().getFirst();
            final boolean south = street.plot(tenanted.letting().host()).site().along() < street.plot(
                    street.built().street().name("north", "tea")).site().along();
            final double toward = south ? 1 : -1;
            name.patches().forEach(patch -> assertEquals(toward, frame.outward(patch.facings().getFirst()).minus(
                    frame.outward(new Spot(0, 0, 0))).along(), 1e-9, signage.said() + " faces the gap"));
            final double first = frame.outward(name.patches().getFirst().corners().getFirst()).across();
            final double last = frame.outward(name.patches().getLast().corners().getFirst()).across();
            // from the gap, looking north the street's left is the west, looking south the east
            assertTrue(south ? first > last : first < last, signage.said() + " reads from its left");
        }
        final List<String> listed = new Brands().all().stream().map(brand -> brand.design().wording().main())
                .toList();
        listed.forEach(one -> assertEquals(1, named.stream().filter(one::equals).count(), one));
        assertEquals(listed.size(), named.size(), "no other name: " + named);
        final List<String> real = List.of("MIXUE", "GUMING", "CHABAIDAO", "AUNTEA", "LUCKIN", "COTTI", "CHAGEE",
                "WALLACE", "TASTIEN", "KFC", "MCDONALD", "LAWSON", "FAMILYMART", "7-ELEVEN", "MEIYIJIA");
        street.built().lettings().all().forEach(letting -> real.forEach(chain -> assertFalse((letting.address() + " "
                + letting.standard().map(Standard::said).orElse("")).toUpperCase(Locale.ROOT).contains(chain), letting.said())));
    }

    @Test
    void aFigureWalksFromTheApronIntoTheMcDanielsAndUpItsStairAndUpstairsIsInItInItsRowOnItsGroundwork() {
        final Tenanted mcdonalds = street.tenancy(RESTAURANT);
        final double face = mcdonalds.room().least().along();
        final List<Scene> each = new ArrayList<>();
        street.walked(0, mcdonalds, new Spot(0, 0, face - 60), UP, stepped -> each.add(stepped.scene()));
        final Spot began = street.within(each.getFirst(), mcdonalds);
        assertTrue(began.along() < face, "before its front, on the apron: " + began);
        final Scene last = each.getLast();
        final Spot is = street.within(last, mcdonalds);
        assertEquals(420, is.up(), 3, "upstairs: " + is);
        final Path path = new Path(RESTAURANT);
        assertEquals(Optional.of(path), last.space(last.frame(path).outward(new Spot(300, 550, 300))));
        assertEquals(Optional.of(path), last.space(last.frame(path).outward(new Spot(300, 150, 0))), "downstairs");
        final Sited.Plot row = street.plot(mcdonalds.letting().host());
        assertEquals(Optional.of(new Path(row.name())), last.thing(RESTAURANT).attached().parent(), "in its row");
        assertEquals(Optional.empty(), last.thing(row.name()).attached().parent(), "its row at the top level");
        assertTrue(last.roots().contains(row.work()), "and its groundwork beside it");
        assertTrue(last.thing("the figure").attached().parent().orElseThrow().thing().equals(RESTAURANT),
                "standing on the restaurant's own floor: " + last.thing("the figure").attached());
    }
}
