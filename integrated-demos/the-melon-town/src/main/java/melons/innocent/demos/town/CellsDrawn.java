package melons.innocent.demos.town;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.form.Tube;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.index.Bounds;

/**
 * The index's cells shown: the metre cell and the ten-metre cell, each the twelve edges of its box as glowing bars,
 * the smaller amber and the larger blue-green. They stand for no ray, so they cast nothing.
 */
final class CellsDrawn implements AutoCloseable {

    /** How big the two cells are, and how thick their edges are drawn, in centimetres. */
    static final double SMALL = 100;
    static final double LARGE = 1_000;
    private static final double THIN = 1.5;
    private static final double THICK = 5;

    private Looked look;
    private Shaped small;
    private Shaped large;

    CellsDrawn(final Card card, final Laid laid) {
        try {
            this.look = new Looked(card, new Look(laid, new Shades().of(new Materials.LitPaper())));
            this.small = new Shaped(card, laid, frame(SMALL, THIN), false);
            this.large = new Shaped(card, laid, frame(LARGE, THICK), false);
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /** A ten-metre cell drawn where it is. */
    void large(final Pass pass, final Camera camera, final Bounds cell) {
        look.drawn(pass, large, at(cell), camera, 1, new Vec3(0.2, 0.9, 0.8));
    }

    /** A metre cell drawn where it is: red where something has a block in it. */
    void small(final Pass pass, final Camera camera, final Bounds cell, final boolean held) {
        look.drawn(pass, small, at(cell), camera, 1, held ? new Vec3(1.0, 0.1, 0.1) : new Vec3(1.0, 0.7, 0.1));
    }

    private Mat4 at(final Bounds cell) {
        return new Mat4(new Vec3(cell.least().across(), cell.least().up(), cell.least().along()));
    }

    /** The twelve edges of a cube {@code side} across, one corner where nothing is, as bars {@code thick} thick. */
    private Mesh frame(final double side, final double thick) {
        final Forming forming = new Forming(new Vec3(side / 2, side / 2, side / 2));
        for (int one = 0; one < 2; one++) {
            for (int other = 0; other < 2; other++) {
                final double a = one * side;
                final double b = other * side;
                new Tube(new Vec3(0, a, b), new Vec3(side, a, b), thick, 6).formed(forming);
                new Tube(new Vec3(a, 0, b), new Vec3(a, side, b), thick, 6).formed(forming);
                new Tube(new Vec3(a, b, 0), new Vec3(a, b, side), thick, 6).formed(forming);
            }
        }
        return forming.formed();
    }

    @Override
    public void close() {
        if (large != null) {
            large.close();
            large = null;
        }
        if (small != null) {
            small.close();
            small = null;
        }
        if (look != null) {
            look.close();
            look = null;
        }
    }
}
