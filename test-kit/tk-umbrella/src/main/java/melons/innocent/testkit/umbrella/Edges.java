package melons.innocent.testkit.umbrella;

import com.example.fxsuite.texture.materials.Materials;
import com.example.fxsuite.texture.materials.Shades;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.render.Looked;
import com.example.fxsuite.vulkan.render.Shaped;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.shade.Look;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Place;
import melons.innocent.core.scene.Plain;

/**
 * A box of any size, turned any way, shown by its twelve edges as glowing bars. They stand for no ray, so they cast
 * nothing. One bar is kept on the card and drawn as long as each edge is.
 */
final class Edges implements AutoCloseable {

    private Looked look;
    private Shaped bar;

    Edges(final Card card, final Laid laid) {
        try {
            this.look = new Looked(card, new Look(laid, new Shades().of(new Materials.LitPaper())));
            this.bar = new Shaped(card, laid, new Cuboid(1, 1, 1).formed(), false);
        } catch (final RuntimeException refused) {
            close();
            throw refused;
        }
    }

    /** The edges of {@code place}, each a bar {@code thick} centimetres thick, glowing in {@code colour}. */
    void drawn(final Pass pass, final Camera camera, final Place place, final double thick, final Vec3 colour) {
        final Spot size = place.box().most().minus(place.box().least());
        final Mat4 stands = new Solids(new Plain(place.box())).matrix(
                place.stands().with(new Frame(place.box().middle())));
        for (int one = -1; one < 2; one += 2) {
            for (int other = -1; other < 2; other += 2) {
                bar(pass, camera, stands, new Vec3(0, one * size.up() / 2, other * size.along() / 2),
                        new Vec3(size.across() + thick, thick, thick), colour);
                bar(pass, camera, stands, new Vec3(one * size.across() / 2, 0, other * size.along() / 2),
                        new Vec3(thick, size.up() + thick, thick), colour);
                bar(pass, camera, stands, new Vec3(one * size.across() / 2, other * size.up() / 2, 0),
                        new Vec3(thick, thick, size.along() + thick), colour);
            }
        }
    }

    private void bar(final Pass pass, final Camera camera, final Mat4 stands, final Vec3 at, final Vec3 size,
                     final Vec3 colour) {
        look.drawn(pass, bar, stands.times(new Mat4(at)).times(new Mat4(new Vec3(size.x(), 0, 0),
                new Vec3(0, size.y(), 0), new Vec3(0, 0, size.z()))), camera, 1, colour);
    }

    @Override
    public void close() {
        if (bar != null) {
            bar.close();
            bar = null;
        }
        if (look != null) {
            look.close();
            look = null;
        }
    }
}
