package melons.innocent.grounds.roads;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Blocks;
import melons.innocent.grounds.walk.Called;
import melons.innocent.tenancies.lettings.Lettings;
import melons.innocent.grounds.works.Furniture;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Pad;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import melons.innocent.grounds.works.Earthly;
import melons.innocent.grounds.works.Sited;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;
import melons.innocent.grounds.works.Undrawn;
import melons.innocent.grounds.works.under.Earthwork;
import melons.innocent.grounds.works.under.Fitted;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.grounds.works.under.Proposed;
import melons.innocent.grounds.works.under.Sides;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Run;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A part of a section of road that bends and climbs across a hillside, partly in it and partly over it, laid on an
 * earthwork that is specified apart from it and has its surface from it.
 */
class LaidRoadTest {

    /** How high over the sea the land's height of nothing is. */
    private static final double DATUM = 20_000;

    /** A hillside that leans two metres in ten, and is not quite even. */
    private record Hillside() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 5_000 - 0.2 * along + 60 * Math.sin(across / 900);
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    private final Relief land = new Relief(new Hillside(), 400_000, 400_000, 100_000, 1_000);
    private final Lanes lanes = new Lanes(1, 350, 150);
    private final End begins = new End(new Pose(0, 0, DATUM + 4_960, 80), new Grade(3), new Crossfall(2.5),
            new Curvature(1.0 / 19_000), lanes);
    private final PlainSection section = new PlainSection("a bend on the hillside", begins, new Run(4_400,
            new Curvature(1.0 / 19_000), new Grade(3), new Crossfall(2.5)), lanes);
    private final List<Part> part = List.of(new Part(section.name(), 4, 40));
    private final Earthwork work = new Proposed("a bank and a cutting", part, road(any()).undersides(), land, DATUM)
            .found();

    /** One whose sides nothing is said of yet. */
    private Earthwork any() {
        final Sides sides = new Sides(List.of(new Sides.At(0, new Sides.Side(1, 1), new Sides.Side(1, 1))));
        return new Earthwork("a bank and a cutting", part, Optional.empty(), sides, sides, 1);
    }

    private LaidRoad road(final Earthwork under) {
        return new LaidRoad(under, List.of(new LaidRoad.Of(section, new Dressing())), DATUM);
    }

    @Test
    void anEarthworkIsProposedForAPartOfItThatFitsItAndTheLand() {
        assertEquals(List.of(), new Fitted(work, road(work).undersides(), land, DATUM).problems());
        assertThrows(IllegalArgumentException.class, () -> new LaidRoad(work, List.of(), DATUM));
    }

    @Test
    void whatIsStoodOnIsTheRoadAndBesideItWhatTheGroundworkMakesOfTheLand() {
        final Stretch road = road(work).on(land);
        assertTrue(road.dug().size() > 2, "in lengths: " + road.dug().size());
        final Composed composed = new Composed(new Sited(land.with(road.dug()), List.of(), List.of()), List.of(road));
        final Underneath below = new Underneath(new InScene(composed.scene(), false), -100_000);
        final Earthly earthly = new Composed(new Sited(land, List.of(), List.of()), List.of(road)).earthly();
        final Random chance = new Random(9);
        int dug = 0;
        int banked = 0;
        int on = 0;
        for (int k = 0; k < 6_000; k++) {
            final double x = -1_500 + 7_500 * chance.nextDouble();
            final double z = -3_000 + 5_500 * chance.nextDouble();
            final double top = below.under(x, z);
            final double natural = land.made(x, z);
            final double dugTo = road.dug().stream().mapToDouble(one -> one.high(x, z)).min().orElseThrow();
            final var deck = section.works().height(x, z);
            if (deck.isPresent() && Math.abs(top - 20 - dugTo) < 2) {
                // straight from place to place along it, where the section itself bends
                assertEquals(deck.getAsDouble() - DATUM, top, 2, "on the road, at " + x + ", " + z);
                on++;
            } else if (top < natural - 1) {
                dug++;
            } else if (top > natural + 1) {
                banked++;
            }
            if (Math.abs(top - 20 - dugTo) > 2) {
                assertTrue(earthly.at(new Spot(x, top - 1, z)).solid());
                assertFalse(earthly.at(new Spot(x, top + 1, z)).solid());
            }
        }
        assertTrue(on > 300 && dug > 100 && banked > 100, on + " on the road, " + dug + " dug, " + banked + " banked");
    }

    @Test
    void ofItsEarthOnlyWhatIsAboveTheLandIsSeen() {
        final Stretch road = road(work).on(land);
        final List<Patch> seen = road.banked().faces().sheets().stream().flatMap(sheet -> sheet.patches().stream())
                .toList();
        assertFalse(seen.isEmpty());
        for (final Patch patch : seen) {
            for (final Spot own : patch.corners()) {
                final Spot spot = own.plus(road.banked().at());
                assertTrue(spot.up() >= land.made(spot.across(), spot.along()) - 1e-3);
            }
        }
    }

    @Test
    void whereAnotherDigsTheLandAwayFromItsEarthThatIsSeenAsWell() {
        final Stretch alone = road(work).on(land);
        // a pit beside the road and partly under it, as deep as a man, that knows of no road and that no road knows of
        final Spot middle = alone.earth().get(alone.earth().size() / 2).corners().getFirst();
        final Pad pit = new Pad(middle.across(), middle.along(), 400, 400, middle.up() - 180, 2, 200);
        final Laying another = natural -> new Stretch("a pit", List.of(pit), new Stretch.Body(middle, new Blocks(
                List.of(new Bounds(new Spot(-10, -200, -10), new Spot(10, -180, 10)))), new Faces(List.of(), List
                        .of())), List.of());
        final Composed both = new Composed(new Base("a hillside", "a hillside", land, List.of(), List.of(),
                new Lettings(), new Furniture(), new Called(), below -> below, "", List.of(road(work), another)));
        assertEquals(List.of(), new Undrawn(both).all());
        // without what the pit bares, there is earth there that nobody sees
        assertFalse(new Undrawn(new Composed(both.sited(), List.of(alone))).all().isEmpty());
    }
}
