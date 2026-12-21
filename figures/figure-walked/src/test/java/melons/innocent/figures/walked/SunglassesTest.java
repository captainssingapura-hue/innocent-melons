package melons.innocent.figures.walked;

import com.example.fxsuite.life.body.Paint;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.vulkan.lineup.Avatar;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.figures.drawn.EyeBar;
import melons.innocent.figures.drawn.Eyes;
import melons.innocent.figures.drawn.Sunglasses;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The sunglasses on both of the Life unit's robots, with no window: every point of them a few millimetres out from the
 * head's own surface and none inside it; the two lenses each other's mirror image across the head's middle; the pair
 * within the head's width; and the bar brought back when it is asked for.
 */
class SunglassesTest {

    @Test
    void theSunglassesLieJustOutsideEachHeadMirroredAndWithinItsWidth() {
        for (final String kind : List.of("shelled", "framed")) {
            final Avatar avatar = new Made(kind).avatar();
            final Mesh glasses = new Sunglasses(avatar, new EyeBar(avatar).middle().orElseThrow()).mesh();
            final List<Mesh> head = avatar.pieces().stream()
                    .filter(p -> p.part() == Part.HEAD && p.paint() != Paint.VISOR).map(Avatar.Piece::mesh).toList();
            double nearest = Double.MAX_VALUE;
            double furthest = 0;
            double halfWide = 0;
            for (final Mesh mesh : head) {
                for (final Vec3 at : mesh.points()) {
                    halfWide = Math.max(halfWide, Math.abs(at.x()));
                }
            }
            for (final Vec3 at : glasses.points()) {
                final double off = new Nearest(head).distance(at);
                nearest = Math.min(nearest, off);
                furthest = Math.max(furthest, off);
                assertTrue(off >= 0.1 && off <= 0.6, kind + ": a point of the glasses " + off + " cm off the head");
                assertTrue(new Nearest(head).outside(at), kind + ": a point of the glasses inside the head");
                assertTrue(Math.abs(at.x()) < halfWide, kind + ": the glasses within the head's width");
                assertTrue(mirrored(glasses, at), kind + ": a point of the glasses with no mirror image");
            }
            System.out.printf(Locale.ROOT, "%s: the glasses lie %.2f to %.2f cm off the head, %d points, %d triangles,"
                    + " the head %.1f cm wide%n", kind, nearest, furthest, glasses.points().size(),
                    glasses.triangles(), 2 * halfWide);
        }
    }

    @Test
    void theBarIsBroughtBackWhenItIsAskedForAndAnythingElseIsRefused() {
        assertTrue(new Eyes("glasses").glasses());
        assertFalse(new Eyes("bar").glasses());
        try {
            new Eyes("monocle").glasses();
            throw new AssertionError("a monocle was taken");
        } catch (final IllegalArgumentException refused) {
            assertTrue(refused.getMessage().contains("monocle"));
        }
    }

    /** Whether some point of {@code glasses} lies where {@code at} would, mirrored across the head's middle. */
    private boolean mirrored(final Mesh glasses, final Vec3 at) {
        final Vec3 image = new Vec3(-at.x(), at.y(), at.z());
        return glasses.points().stream().anyMatch(other -> other.minus(image).length() < 0.05);
    }
}
