package melons.innocent.core.faces;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * What of a thing's faces gives light, as oblongs: the patches of a glowing sheet that lie in one plane and face
 * alike, one oblong round them all and filled as they fill it; patches facing apart, an oblong each way; a glowing
 * flat piece, its two broadest faces, one each way; and what does not glow, nothing.
 */
class ShiningTest {

    /** A material that glows, and one that does not. */
    private record Lit() implements Node {
    }

    private record Dull() implements Node {
    }

    private final Cover lit = new Cover(new Lit());

    /** A patch of a sign's face in the plane {@code along}, from {@code left} to {@code right}, facing less along. */
    private Patch patch(final double left, final double right, final double along, final double facing) {
        final Spot toward = new Spot(0, 0, facing);
        return new Patch(List.of(new Spot(left, 0, along), new Spot(right, 0, along), new Spot(right, 100, along),
                new Spot(left, 100, along)), List.of(toward, toward, toward, toward));
    }

    @Test
    void patchesInOnePlaneFacingAlikeAreOneOblongFilledAsTheyFillIt() {
        final Faces faces = new Faces(List.of(), List.of(new Sheet(List.of(patch(0, 100, 0, -1), patch(300, 400, 0,
                -1)), lit)));
        final List<Shining> shining = faces.shining(material -> material instanceof Lit);
        assertEquals(1, shining.size(), "one oblong");
        final Shining one = shining.getFirst();
        assertEquals(200, one.middle().across(), 1e-9);
        assertEquals(50, one.middle().up(), 1e-9);
        assertEquals(200, one.across().length(), 1e-9, "half of four metres across");
        assertEquals(50, one.up().length(), 1e-9, "half of a metre up");
        assertEquals(0.5, one.share(), 1e-9, "the two patches fill half of it");
        assertTrue(one.across().cross(one.up()).along() < 0, "facing as the patches face");
    }

    @Test
    void patchesFacingApartAreAnOblongEachWayAndWhatIsDullIsNothing() {
        final Faces faces = new Faces(List.of(), List.of(new Sheet(List.of(patch(0, 100, 0, -1), patch(0, 100, 5, 1)),
                lit), new Sheet(List.of(patch(0, 100, 50, -1)), new Cover(new Dull()))));
        final List<Shining> shining = faces.shining(material -> material instanceof Lit);
        assertEquals(2, shining.size(), "a disc's two faces, and nothing of what is dull");
        assertTrue(shining.get(0).across().cross(shining.get(0).up()).along() < 0);
        assertTrue(shining.get(1).across().cross(shining.get(1).up()).along() > 0);
    }

    @Test
    void aGlowingFlatPieceGivesItsTwoBroadestFacesOneEachWay() {
        final Faces faces = new Faces(List.of(new Panel(new Bounds(new Spot(0, 300, 0), new Spot(120, 302, 60)),
                lit)));
        final List<Shining> shining = faces.shining(material -> material instanceof Lit);
        assertEquals(2, shining.size());
        assertEquals(302, shining.get(0).middle().up(), 1e-9, "its top");
        assertTrue(shining.get(0).across().cross(shining.get(0).up()).up() > 0, "facing up");
        assertEquals(300, shining.get(1).middle().up(), 1e-9, "its underside");
        assertTrue(shining.get(1).across().cross(shining.get(1).up()).up() < 0, "facing down");
        assertEquals(60 * 30, shining.get(1).across().cross(shining.get(1).up()).length(), 1e-9);
    }
}
