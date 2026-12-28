package melons.innocent.grounds.walk;

import com.example.fxsuite.taxonomy.Node;
import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Path;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Underfoot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Pad;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.TileAt;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What a land says it is made of where it is stood on is what it is drawn with there; in a wood, what is trodden. */
class LandSaysTest {

    private static final double TILE = 10_000;

    /** In the middle of every patch its tiles are drawn in, and near the patch's first corner: what is said there. */
    private Set<Node> asDrawn(final Stacked land, final List<TileAt> tiles) {
        final Scene scene = land.scene();
        final Set<Node> met = new HashSet<>();
        for (final TileAt tile : tiles) {
            for (final Sheet sheet : land.faces(tile).sheets()) {
                final Node drawn = sheet.cover().material();
                final Node trodden = drawn.equals(new Materials.Canopy()) ? new Materials.ForestFloor() : drawn;
                for (final Patch patch : sheet.patches()) {
                    // the tile's own top: not what hangs straight down from its edge
                    if (level(patch) > 1) {
                        for (final double toward : new double[] {0.5, 0.9}) {
                            final Spot spot = land.stack().corner(tile).plus(within(patch, toward));
                            assertEquals(Optional.of(trodden), scene.madeOf(new Path(Stacked.LAND), spot), tile + " at "
                                    + spot);
                        }
                        met.add(trodden);
                    }
                }
            }
        }
        return met;
    }

    /** How much ground a patch lies over. */
    private double level(final Patch patch) {
        final Spot one = patch.corners().get(2).minus(patch.corners().get(0));
        final Spot other = patch.corners().get(3).minus(patch.corners().get(1));
        return Math.abs(one.across() * other.along() - one.along() * other.across()) / 2;
    }

    /** On the first of the two triangles a patch is drawn as: at its middle, or so far from there to its corner. */
    private Spot within(final Patch patch, final double toward) {
        final Spot middle = patch.corners().get(0).plus(patch.corners().get(1)).plus(patch.corners().get(2)).times(1.0
                / 3);
        return middle.plus(patch.corners().get(0).minus(middle).times(toward - 0.5));
    }

    @Test
    void aLandOfMeadowRockAndWoodSaysWhatIsSeen() {
        final Stacked hills = new Stacked(new Relief(new Steps(), 40_000, 40_000, TILE, 1_000));
        assertEquals(Set.of(new Materials.Turf(), new Materials.Bedrock(), new Materials.ForestFloor()), asDrawn(hills,
                hills.tiles()));
    }

    @Test
    void whereSomethingIsDugItSaysWhatIsSeenOfThatAndRoundItWhatWasThere() {
        final Relief flat = new Relief(new Steps(), 40_000, 40_000, TILE, 1_000);
        // a pit with sides as steep as rock is, off the points of the land's surface
        final Pad pit = new Pad(13_456, 13_333, 1_111, 988, 2_600, 3, 200);
        final Stacked dug = new Stacked(flat.with(List.of(pit)));
        assertTrue(asDrawn(dug, dug.tiles()).contains(new Materials.Bedrock()));
        assertEquals(2_600, dug.relief().high(13_000, 13_000), 1e-6, "and it is dug");
    }

    @Test
    void whoeverStandsOnItIsToldOfTheVerySpotUnderThem() {
        final Stacked hills = new Stacked(new Relief(new Steps(), 40_000, 40_000, TILE, 1_000));
        final Underfoot on = new Underfoot(hills.scene());
        final double high = hills.relief().made(-15_250, 10_250);
        assertEquals(Optional.of(new Materials.ForestFloor()), on.at(new Spot(-15_250, high, 10_250)).orElseThrow()
                .of());
        assertEquals(Optional.of(new Materials.Turf()), on.at(new Spot(15_250, high, 10_250)).orElseThrow().of());
    }

    /** Level in the east, a wood on it in the west, and a bank between two levels, too steep for grass. */
    private record Steps() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 3_000 + Math.clamp((-along - 5_000) * 1.5, 0, 6_000);
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return upward < 0.7 ? Ground.ROCK : Ground.GRASS;
        }

        @Override
        public Ground cover(final double across, final double along, final double high, final double upward) {
            final Ground open = cover(high, upward);
            return open == Ground.GRASS && across < -5_000 ? Ground.FOREST : open;
        }
    }
}
