package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Stack;
import melons.innocent.grounds.core.TileAt;
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.grounds.core.growing.GroundBlocks;
import melons.innocent.grounds.core.growing.Grounds;
import melons.innocent.grounds.core.growing.Part;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A land whose woods' heights are known: as high as its treetops far off, and near by the ground with its trees. */
class SightedOnTheCardTest {

    private static final double STEP = 900;

    private final Stacked grove = land(true);
    private final Sighted sighted = new Sighted(grove, STEP, 3);

    private Stacked land(final boolean wooded) {
        return new Stacked(new Relief(new Grove(wooded), 80_000, 80_000, 20_000, 2_500));
    }

    private Block block(final int finer, final double across, final double along) {
        return finer == 0 ? new Block(1, across, along, 20_000, 0) : new Block(block(finer - 1, across, along), across,
                along);
    }

    @Test
    void aBlockIsUpToTheTreetopsOrIsTheGroundAndTheFirstThatIsCarriesTheTrees() {
        final Relief far = sighted.shape(block(1, -20_000, 0));
        assertEquals(new Grove(true).high(-9_000, 700) + 0.8 * Grove.TALL, far.natural(-9_000, 700), 1e-6);
        assertEquals(new Grove(true).high(9_000, 700), far.natural(9_000, 700), 1e-6);
        assertSame(grove, sighted.of(block(2, -20_000, 0)));
        assertTrue(sighted.planted(block(1, -20_000, 0)).isEmpty(), "far off there is no tree");
        assertTrue(sighted.planted(block(2, -20_000, 0)).isPresent());
        assertTrue(sighted.planted(block(3, -20_000, 0)).isEmpty(), "those of a smaller block are in the larger");
        assertSame(grove, new Sighted(grove, STEP, 1).of(block(0, -20_000, 0)),
                "never drawn so near that there are trees, a wood is not raised either");
    }

    private Set<Cover> grounds(final Sighted land, final Block block) {
        return land.grounds(block, land.layers(block), new Spot(0, 0, 0)).keySet();
    }

    @Test
    void whereTreesStandTheGroundUnderThemIsTheWoodsFloorAndFarOffItIsTheirTops() {
        assertEquals(Set.of(Ground.FOREST.floor()), grounds(sighted, block(2, -20_000, 0)));
        assertEquals(Set.of(Ground.FOREST.floor()), grounds(sighted, block(3, -20_000, 0)), "a smaller block's too");
        assertEquals(Set.of(Ground.FOREST.cover()), grounds(sighted, block(1, -20_000, 0)));
        assertEquals(Set.of(Ground.GRASS.cover()), grounds(sighted, block(2, 5_000, 0)), "all else is as it was");
        assertEquals(Set.of(Ground.FOREST.cover()), grounds(new Sighted(land(false), STEP, 3), block(2, -20_000, 0)),
                "a wood whose trees are not drawn is still seen by its tops");
    }

    @Test
    void aBlocksWoodsComeDownToTheGroundOutsideItAndNowhereElse() {
        final Block block = block(1, -10_000, 0);
        final Spot base = new Spot(0, 0, 0);
        final List<Patch> verge = sighted.verge(block, base);
        final Heights ground = new Grove(true);
        // all along the west side, and as far along the two others as the wood goes; the east has none
        assertEquals(8 + 2 * 8, verge.size());
        for (final Patch patch : verge) {
            for (int corner = 0; corner < 4; corner++) {
                final Spot at = patch.corners().get(corner);
                final double over = at.up() - ground.high(at.across(), at.along());
                final boolean within = at.across() > -10_000 - 1e-6 && at.across() < 1e-6 && at.along() > -1e-6 && at
                        .along() < 10_000 + 1e-6;
                assertEquals(corner >= 2 && at.across() < 0 ? 0.8 * Grove.TALL : 0, Math.max(0, over), 1e-6);
                assertTrue(within == (corner >= 2 || at.across() == 0), at.toString());
                assertTrue(patch.facings().get(corner).up() > 0.7, "as light as the wood it is of");
            }
        }
        assertEquals(List.of(), sighted.verge(block(2, -10_000, 0), base), "the ground has none");
    }

    @Test
    void treesAreDrawnAsFarOffAsIsSaidAndSmallerBlocksOpenAsNearAsEver() {
        final TreesOut out = new TreesOut();
        out.dial().set(2_000);
        assertEquals(200_000, out.opens(sighted, block(1, -20_000, 0), 15_000), "it opens into blocks with trees");
        assertEquals(200_000, out.opens(sighted, block(0, -20_000, 0), 30_000), "or into one that does");
        assertEquals(300_000, out.opens(sighted, block(0, -20_000, 0), 300_000), "but no nearer than it did");
        assertEquals(7_500, out.opens(sighted, block(2, -20_000, 0), 7_500));
        out.dial().set(400);
        assertEquals(40_000, out.opens(sighted, block(1, -20_000, 0), 75_000));
        assertEquals(15_000, out.opens(new Sighted(land(false), STEP, 3), block(1, -20_000, 0), 15_000), "no woods");
    }

    @Test
    void theWindowHasASliderForItWhereTheLandKnowsItsWoods() {
        final Laid laid = new Laid();
        try (Card card = new Card(); LandPlace wooded = new LandPlace(card, laid, grove, Optional.empty(), "a grove");
             LandPlace bare = new LandPlace(card, laid, land(false), Optional.empty(), "a slope")) {
            assertTrue(wooded.dials().stream().anyMatch(dial -> dial.name().startsWith("Trees shown as trees")));
            assertTrue(bare.dials().stream().noneMatch(dial -> dial.name().startsWith("Trees shown as trees")));
        }
    }

    /** All of the land over again, level so high. */
    private List<Flat> level(final double up) {
        return List.of(new Flat(List.of(new Spot(-40_000, up, -40_000), new Spot(40_000, up, -40_000), new Spot(40_000,
                up, 40_000), new Spot(-40_000, up, 40_000))));
    }

    /** The grove's ground, where one groundwork takes so much of it. */
    private GroundBlocks taken(final Claim claim) {
        return new Stacked(grove.relief(), new Grounds(Map.of("a work", claim))).ground();
    }

    @Test
    void everyTreeIsOfOneBlock() {
        try (Card card = new Card(); Stands stands = new Stands(card, new Laid())) {
            int trees = 0;
            for (int column = 0; column < 4; column++) {
                for (int row = 0; row < 4; row++) {
                    trees += stands.standing(grove.ground(), block(2, -20_000 + column * 5_000, row * 5_000))
                            .values().stream().mapToInt(List::size).sum();
                }
            }
            assertEquals(20 * 20, trees);
            final Block one = block(2, -20_000, 0);
            final int all = stands.standing(grove.ground(), one).values().stream().mapToInt(List::size).sum();
            assertEquals(0, stands.standing(taken(new Claim().and(Part.Is.DUG, level(-1e6))), one).size(),
                    "where a road has all the ground there is none");
            assertEquals(all, stands.standing(taken(new Claim().and(Part.Is.SPANNED, level(1e6))), one).values()
                    .stream().mapToInt(List::size).sum(), "and under a bridge as many as ever");
            assertEquals(Map.of(), stands.standing(grove.ground(), block(2, 5_000, 0)));
            assertEquals(Optional.empty(), stands.put(Map.of(), block(2, 5_000, 0)));
        }
    }

    @Test
    void whatHangsFromABlockFacesOutOfItWhicheverWayTheGroundLeans() {
        final Relief shape = sighted.shape(block(0, 0, 0));
        final double wide = shape.tile();
        for (final TileAt at : new Stack(shape).near(1, 1, wide)) {
            grove.faces(at, shape).sheets().stream().flatMap(sheet -> sheet.patches().stream()).forEach(patch -> {
                assertTrue(faces(patch, new Spot(-1, 0, 0), 0) && faces(patch, new Spot(1, 0, 0), wide) && faces(patch,
                        new Spot(0, 0, -1), 0) && faces(patch, new Spot(0, 0, 1), wide), patch.toString());
            });
        }
    }

    /** Whether a patch faces {@code out}, or is no face of that side at all, which lies {@code at} so far. */
    private boolean faces(final Patch patch, final Spot out, final double at) {
        return !patch.corners().stream().allMatch(corner -> Math.abs(corner.across() * Math.abs(out.across()) + corner
                .along() * Math.abs(out.along()) - at) < 1e-6) || patch.facings().stream().allMatch(way -> way.dot(out)
                        > 0);
    }

    /** A place whose trees are drawn no further off than they must be, for speed. */
    private LandPlace near(final LandPlace place) {
        place.dials().stream().filter(dial -> dial.name().startsWith("Trees")).forEach(dial -> dial.set(0));
        return place;
    }

    private int[] drawn(final Card card, final Canvas canvas, final Stacked land, final Camera camera) {
        final Laid laid = new Laid();
        try (LandPlace place = near(new LandPlace(card, laid, land, Optional.empty(), "a grove"))) {
            return drawn(canvas, laid, place, camera);
        }
    }

    private int[] drawn(final Canvas canvas, final Laid laid, final LandPlace place, final Camera camera) {
        place.loaded(camera);
        while (!place.settled()) {
            Thread.onSpinWait();
            place.loaded(camera);
        }
        canvas.drawn(new Vec3(0, 0, 0), new Framed(laid, camera, new Daylight().light()).filling(1.6), pass -> place
                .drawn(pass, camera));
        return canvas.pixels();
    }

    @Test
    void whatIsMadeAgainWhileTheEyeGoesOnIsDrawnAllTheWhile() {
        final Laid laid = new Laid();
        try (Card card = new Card(); Canvas canvas = card.canvas(320, 200);
             LandPlace place = near(new LandPlace(card, laid, grove, Optional.empty(), "a grove"))) {
            for (int step = 0; step < 240; step++) {
                final Camera camera = new Orbit(new Vec3(-30_000 + step * 200, 16_000, 0), 90, 30, 4_000).camera(48, 10);
                if (step % 40 == 20) {
                    place.covered(step % 80 == 20 ? land(false) : grove);
                }
                place.loaded(camera);
                canvas.drawn(new Vec3(0, 0, 0), new Framed(laid, camera, new Daylight().light()).filling(1.6),
                        pass -> place.drawn(pass, camera));
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void theTreesOfABlockThatIsOpenAreOfTheLandAsItIsCoveredNow() {
        final Laid laid = new Laid();
        final Camera camera = new Orbit(new Vec3(-6_000, 15_500, 0), 90, 30, 4_000).camera(48, 10);
        try (Card card = new Card(); Canvas canvas = card.canvas(320, 200);
             LandPlace place = new LandPlace(card, laid, land(false), Optional.empty(), "a grove")) {
            final int[] bare = drawn(canvas, laid, place, camera);
            place.covered(grove);
            assertTrue(other(bare, drawn(canvas, laid, place, camera)) > 0.2, "its trees have come");
            place.covered(land(false));
            assertEquals(0, other(bare, drawn(canvas, laid, place, camera)), "and gone");
        }
    }

    /** What share of a picture's points is another than in the other. */
    private double other(final int[] one, final int[] two) {
        int other = 0;
        for (int pixel = 0; pixel < one.length; pixel++) {
            other += one[pixel] == two[pixel] ? 0 : 1;
        }
        return (double) other / one.length;
    }

    @Test
    void itsWoodsAreSeenFromFarAndNearAndTheCardHasNothingToSay() {
        try (Card card = new Card(); Canvas canvas = card.canvas(320, 200)) {
            final Camera far = new Orbit(new Vec3(0, 15_000, 0), 90, 12, 90_000).camera(48, 10);
            assertTrue(other(drawn(card, canvas, grove, far), drawn(card, canvas, land(false), far)) > 0.01);
            final Camera near = new Orbit(new Vec3(-6_000, 15_500, 0), 90, 30, 4_000).camera(48, 10);
            assertTrue(other(drawn(card, canvas, grove, near), drawn(card, canvas, land(false), near)) > 0.2);
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }
}
