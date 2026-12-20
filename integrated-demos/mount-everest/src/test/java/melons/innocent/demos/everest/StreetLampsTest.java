package melons.innocent.demos.everest;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Place;
import melons.innocent.core.scene.Scene;

import melons.innocent.grounds.works.Furniture;
import melons.innocent.grounds.works.Sited;
import melons.innocent.tenancies.core.Front;
import melons.innocent.tenancies.core.Tenancy;
import melons.innocent.tenancies.lettings.Tenanted;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The camp street's lamps, with no card: each stands at the street's level on the stone paving of a row's earthwork,
 * before no shop's way in, overlapping nothing that is solid but what it stands on, 14.5 to 18.5 m from the next on
 * its side and the two sides staggered; and none where a walk of the map begins. Passed over where the elevation cache
 * has not the files.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class StreetLampsTest {

    /** How far a lamp is to stand clear of a way in, beyond its edge, and of where a walk begins, centimetres. */
    private static final double CLEAR = 60;
    private static final double START = 300;

    private Street street;
    private List<Furniture.Standing> lamps;

    @BeforeAll
    void sitedOnce() {
        Assumptions.assumeTrue(new Cached().has(), "the elevation cache has not the files");
        street = new Street();
        lamps = street.built().furniture().standing();
    }

    private Optional<Sited.Plot> under(final Furniture.Standing lamp) {
        return street.sited().plots().stream().filter(plot -> {
            final Bounds block = street.sited().block(plot);
            final double across = lamp.across() - plot.site().across();
            final double along = lamp.along() - plot.site().along();
            return across > block.least().across() && across < block.most().across()
                    && along > block.least().along() && along < block.most().along();
        }).findFirst();
    }

    /** Whether {@code thing} is solid within a centimetre of {@code spot}. */
    private boolean meets(final String thing, final Spot spot) {
        final Bounds box = new Bounds(spot.minus(new Spot(1, 1, 1)), spot.plus(new Spot(1, 1, 1)));
        return street.scene().solids(new Place(box), 0).stream().filter(path -> path.thing().equals(thing))
                .anyMatch(path -> street.scene().standing(path).meets(box));
    }

    @Test
    void everyLampStandsAtTheStreetsLevelOnTheStonePavingOfARowsEarthwork() {
        assertTrue(lamps.size() >= 8, "lamps along both sides: " + lamps.size());
        final double level = street.built().street().level();
        for (final Furniture.Standing lamp : lamps) {
            assertEquals(level, lamp.foot(), 1e-9, lamp.name());
            final Sited.Plot plot = under(lamp).orElseThrow(() -> new AssertionError(lamp.name() + " on no paving"));
            assertTrue(plot.name().startsWith("the camp street's"), lamp.name() + " on " + plot.name());
            final Spot foot = new Spot(lamp.across(), lamp.foot(), lamp.along());
            assertTrue(meets(plot.work(), foot.plus(new Spot(0, -3, 0))), lamp.name() + " on its earthwork");
            assertFalse(meets(plot.work(), foot.plus(new Spot(0, 3, 0))), lamp.name() + " not sunk in it");
            assertTrue(street.scene().things().containsKey(lamp.name()), lamp.name() + " is in the scene");
        }
    }

    @Test
    void noLampStandsBeforeAWayIn() {
        final Tenancy kind = new Tenancy();
        for (final Tenanted tenanted : street.sited().tenants().orElseThrow().all()) {
            if (tenanted.letting().storey() != 0) {
                continue;
            }
            final Front front = (Front) tenanted.tenancy().given().get(kind.front());
            final double at = switch (front) {
                case Front.Glazed glazed -> glazed.at();
                case Front.Shuttered shut -> shut.at();
                default -> Double.NaN;
            };
            if (Double.isNaN(at)) {
                continue;
            }
            final Spot door = street.frame(tenanted).outward(new Spot(at, 0, 0));
            for (final Furniture.Standing lamp : lamps) {
                final boolean near = Math.abs(lamp.along() - door.along()) < 1_000;
                assertFalse(near && Math.abs(lamp.across() - door.across()) < front.way() / 2 + CLEAR,
                        lamp.name() + " before the way in of " + tenanted.letting().address());
            }
        }
    }

    @Test
    void noLampOverlapsAnythingSolidButWhatItStandsOn() {
        final Scene scene = street.scene();
        for (final Furniture.Standing lamp : lamps) {
            final double reach = lamp.name().contains("north") ? -150 : 150;
            for (final Bounds box : List.of(box(lamp, -7, 7, 1, 630, -7, 7), box(lamp, -34, 34, 601, 611,
                    reach - 19, reach + 19), box(lamp, -4, 4, 613, 621, Math.min(0, reach), Math.max(0, reach)))) {
                for (final Path other : scene.solids(new Place(box), 0)) {
                    if (!other.thing().equals(lamp.name())) {
                        assertFalse(scene.standing(other).meets(box), lamp.name() + " meets " + other);
                    }
                }
            }
        }
    }

    private Bounds box(final Furniture.Standing lamp, final double west, final double east, final double low,
                       final double high, final double south, final double north) {
        return new Bounds(new Spot(lamp.across() + west, lamp.foot() + low, lamp.along() + south),
                new Spot(lamp.across() + east, lamp.foot() + high, lamp.along() + north));
    }

    @Test
    void theLampsOfASideAreSomeSixteenMetresApartAndTheTwoSidesStaggered() {
        final List<Double> firsts = new ArrayList<>();
        for (final String side : List.of("north", "south")) {
            final List<Double> at = lamps.stream().filter(lamp -> lamp.name().contains(side)).map(
                    Furniture.Standing::across).sorted().toList();
            assertTrue(at.size() >= 4, side + ": " + at.size());
            for (int one = 1; one < at.size(); one++) {
                final double apart = at.get(one) - at.get(one - 1);
                assertTrue(apart >= 1_450 && apart <= 1_850, side + " lamps " + apart + " cm apart");
            }
            firsts.add(at.getFirst());
        }
        assertTrue(firsts.get(1) - firsts.get(0) >= 600, "staggered: " + firsts);
    }

    @Test
    void noLampStandsWhereAWalkOfTheMapBegins() {
        final String[] start = street.built().camp().start().split(",");
        final double across = Double.parseDouble(start[0]) * 100;
        final double along = Double.parseDouble(start[1]) * 100;
        for (final Furniture.Standing lamp : lamps) {
            assertTrue(Math.hypot(lamp.across() - across, lamp.along() - along) > START, lamp.name());
        }
    }
}
