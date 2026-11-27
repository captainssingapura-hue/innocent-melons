package melons.innocent.core.surface;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Ellipsoid;
import melons.innocent.physics.existences.Conditions;
import melons.innocent.physics.existences.Shapes;
import melons.innocent.physics.existences.Surfaces;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A round thing as a provider. Its surface is its own outside, worked out from its shape: under a spot it is where
 * the way down first meets the ball, as high as the ball is there, facing as the ball faces; level at its very
 * top and a slope everywhere else, steeper the further out; and there is none beside it, or further under the
 * spot than is reached. A great ball mostly under the ground is a mound, and this is the dome it shows.
 */
class RoundedTest {

    private final Facts dry = new Facts() {

        @Override
        public Node material(final String provider, final Spot spot) {
            return new Shapes.Ellipsoid();
        }

        @Override
        public Node condition(final String provider, final Spot spot) {
            return new Conditions.Dry();
        }
    };
    private final Rounded mound = new Rounded("the mound", new Ellipsoid(2_448), dry);
    private final Spot down = new Spot(0, -1, 0);

    @Test
    void underASpotItIsAsHighAsTheBallIsThereAndFacesAsTheBallDoes() {
        final Patch top = mound.under(new Spot(0, 1_300, 0), down, 200).orElseThrow();
        assertEquals(new Spot(0, 1_224, 0), top.at());
        assertEquals(76, top.below(), 1e-9);
        assertEquals(new Surfaces.Level(), top.form());
        assertEquals(1_224, top.within(), 1e-6, "as far to its outline as it is wide, from the top");
        final Patch flank = mound.under(new Spot(600, 1_200, 0), down, 400).orElseThrow();
        assertEquals(Math.sqrt(1_224.0 * 1_224 - 600.0 * 600), flank.at().up(), 1e-9, "on the ball");
        assertEquals(new Surfaces.Slope(), flank.form());
        assertEquals(Math.toDegrees(Math.asin(600.0 / 1_224)), flank.steep(), 1e-9, "as steep as the ball is there");
        assertTrue(flank.faces().across() > 0 && flank.faces().along() == 0, "facing outward: " + flank.faces());
        assertEquals(624, flank.within(), 1e-6);
    }

    @Test
    void twoSpotsHoweverNearDifferByJustAsMuchAsTheBallDoes() {
        final double first = mound.under(new Spot(400, 1_300, 0), down, 400).orElseThrow().at().up();
        final double second = mound.under(new Spot(400.001, 1_300, 0), down, 400).orElseThrow().at().up();
        assertEquals(-0.001 * 400 / Math.sqrt(1_224.0 * 1_224 - 400.0 * 400), second - first, 1e-9);
    }

    @Test
    void thereIsNoneBesideItOrFurtherUnderTheSpotThanIsReached() {
        assertTrue(mound.under(new Spot(1_300, 500, 0), down, 2_000).isEmpty(), "beside it");
        assertTrue(mound.under(new Spot(0, 1_500, 0), down, 200).isEmpty(), "too far under the spot");
        assertTrue(mound.under(new Spot(0, 0, 0), down, 2_000).isEmpty(), "from inside it, its outside is not under");
    }
}
