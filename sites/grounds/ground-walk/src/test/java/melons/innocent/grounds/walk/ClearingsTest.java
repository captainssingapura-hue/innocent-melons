package melons.innocent.grounds.walk;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.grounds.core.growing.Grounds;
import melons.innocent.grounds.core.growing.Part;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/** A wood drawn as high as its treetops gives way to what is built in it, however far apart its points are. */
class ClearingsTest {

    private static final double SEEN = 0.8 * Grove.TALL;
    private static final double METRE = 100;

    private final Grove grove = new Grove(true);

    /** The grove with a strip through its wood, eight metres wide and so high over the ground, that a work has. */
    private Sighted with(final Part.Is is, final double over) {
        final Flat strip = new Flat(List.of(at(-10_400, -40_000, over), at(-9_600, -40_000, over), at(-9_600, 40_000,
                over), at(-10_400, 40_000, over)));
        return new Sighted(new Stacked(new Relief(grove, 80_000, 80_000, 20_000, 2_500), new Grounds(Map.of("a work",
                new Claim().and(is, List.of(strip))))), 9 * METRE, 3);
    }

    private Spot at(final double across, final double along, final double over) {
        return new Spot(across, grove.high(across, along) + over, along);
    }

    private Block block(final int finer) {
        return finer == 0 ? new Block(1, -20_000, 0, 20_000, 0) : new Block(block(finer - 1), -20_000, 0);
    }

    /** How high over the ground the points of a block's shape are, one after another across the strip. */
    private List<Double> points(final Sighted land, final int finer) {
        final Relief shape = land.shape(block(finer));
        final double step = shape.apart();
        return List.of(-2, -1, 0, 1, 2).stream().map(point -> -10_000 + point * step).map(across -> (double) Math.round(
                shape.natural(across, 5_000) - grove.high(across, 5_000))).toList();
    }

    @Test
    void everyPieceOfTheShapeOverARoadIsTheGroundAndTheNextPointsAreTheTreetops() {
        final Sighted road = with(Part.Is.RAISED, METRE);
        assertEquals(List.of(SEEN, 0.0, 0.0, 0.0, SEEN), points(road, 0), "narrower than its points are apart");
        assertEquals(List.of(SEEN, 0.0, 0.0, 0.0, SEEN), points(road, 1), "and a finer shape is cleared less wide");
        assertEquals(List.of(SEEN, 0.0, 0.0, 0.0, SEEN), points(with(Part.Is.DUG, -METRE), 0));
        assertSame(road.land(), road.of(block(2)), "near the eye it is the ground, as ever");
    }

    @Test
    void underABridgeAWoodIsAsHighAsThereIsRoomFor() {
        assertEquals(List.of(SEEN, 5 * METRE, 5 * METRE, 5 * METRE, SEEN), points(with(Part.Is.SPANNED, 6 * METRE), 0));
        assertEquals(List.of(SEEN, SEEN, SEEN, SEEN, SEEN), points(with(Part.Is.SPANNED, 60 * METRE), 0));
    }

    @Test
    void aWorkThatHasNoGroundThereAndALandWithNoneLeaveTheWoodAsItIs() {
        assertEquals(List.of(SEEN, SEEN, SEEN, SEEN, SEEN), points(with(Part.Is.RAISED, -METRE), 0), "under the land");
        assertEquals(List.of(SEEN, SEEN, SEEN, SEEN, SEEN), points(new Sighted(new Stacked(new Relief(grove, 80_000,
                80_000, 20_000, 2_500)), 9 * METRE, 3), 0));
    }
}
