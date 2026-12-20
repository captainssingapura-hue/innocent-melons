package melons.innocent.shophouses.core;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.vulkan.form.Lettering;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A shop's name written on its board, as thin glowing strokes a centimetre before the board's face toward the street:
 * the engine's own stroke letters, as large as fit the board's height and width, in its middle. The board is said as
 * it lies in the usual row, its face toward the least along; where the row is to be mirrored, the name is written the
 * other way across, so it reads rightly once the row is turned front for back. A sheet of the row's faces, and so
 * neither met nor counted among its boxes.
 */
public record Lettered(Signs.Board board, Bounds box, boolean mirrored) {

    /** How much of a board's height and width its name may take at the most. */
    private static final double HIGH = 0.6;
    private static final double WIDE = 0.88;
    /** How far before the board's face the strokes lie. */
    private static final double BEFORE = 1;
    /** How high a letter's own grid is, of its height, and how wide. */
    private static final double LETTER = 4.0 / 6;
    /** How bright a board is past which its letters are dark. */
    private static final double PALE = 0.6;

    /** The name as a sheet; nothing where it has no letter that is written. */
    public Sheet sheet() {
        final Lettering lettering = new Lettering();
        final String name = board.name().strip();
        final int count = name.length();
        final List<Patch> patches = new ArrayList<>();
        if (count > 0) {
            final double span = (count - 1) * lettering.set() + LETTER;
            final double wide = box.most().across() - box.least().across();
            final double tall = box.most().up() - box.least().up();
            final double high = Math.min(HIGH * tall, WIDE * wide / span);
            final double middle = (box.least().across() + box.most().across()) / 2;
            final double low = (box.least().up() + box.most().up()) / 2 - high / 2;
            final double at = box.least().along() - BEFORE;
            for (int which = 0; which < count; which++) {
                final char letter = name.charAt(which);
                if (lettering.has(letter)) {
                    final double from = (which * lettering.set() - span / 2) * high;
                    patches.addAll(strokes(lettering.form(letter), from, high, middle, low, at));
                }
            }
        }
        return new Sheet(patches, cover());
    }

    /** One letter's strokes as patches, each stroke's two triangles one patch. */
    private List<Patch> strokes(final Mesh form, final double from, final double high, final double middle,
                                final double low, final double at) {
        final List<Patch> patches = new ArrayList<>();
        final List<Spot> facings = List.of(facing(), facing(), facing(), facing());
        for (int triangle = 0; triangle + 1 < form.triangles(); triangle += 2) {
            final List<Vec3> one = List.of(form.corner(triangle, 0), form.corner(triangle, 1), form.corner(triangle,
                    2));
            final List<Vec3> two = List.of(form.corner(triangle + 1, 0), form.corner(triangle + 1, 1),
                    form.corner(triangle + 1, 2));
            final List<Vec3> shared = one.stream().filter(two::contains).toList();
            final List<Vec3> corners = shared.size() == 2 ? List.of(shared.get(0), alone(one, two), shared.get(1),
                    alone(two, one)) : List.of(one.get(0), one.get(1), one.get(2), one.get(2));
            patches.add(new Patch(corners.stream().map(point -> placed(point, from, high, middle, low, at)).toList(),
                    facings));
        }
        return patches;
    }

    /** The corner of {@code of} that is not in {@code other}. */
    private Vec3 alone(final List<Vec3> of, final List<Vec3> other) {
        return of.stream().filter(point -> !other.contains(point)).findFirst().orElseThrow();
    }

    /** A point of a letter's own grid where it lies on the board, written the other way across where mirrored. */
    private Spot placed(final Vec3 point, final double from, final double high, final double middle,
                        final double low, final double at) {
        final double along = from + point.x() * high;
        return new Spot(middle + (mirrored ? -along : along), low + point.y() * high, at);
    }

    private Spot facing() {
        return new Spot(0, 0, -1);
    }

    /** Glowing pale on a dark board, dark on a pale one. */
    private Cover cover() {
        final double bright = 0.3 * board.red() + 0.59 * board.green() + 0.11 * board.blue();
        return bright > PALE ? new Cover(new Materials.LitPanel(), 0.08, 0.08, 0.1, false)
                : new Cover(new Materials.LitPanel(), 1, 0.97, 0.88, false);
    }
}
