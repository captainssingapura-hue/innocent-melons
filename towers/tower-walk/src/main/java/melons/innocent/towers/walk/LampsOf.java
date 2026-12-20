package melons.innocent.towers.walk;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.render.Looks;
import com.example.fxsuite.vulkan.shade.Lamp;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.faces.Faces;
import melons.innocent.core.faces.Shining;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;

import java.util.ArrayList;
import java.util.List;

/**
 * The lights a thing gives, from its faces alone ({@link Faces#shining}), where the scene has it: each oblong of its
 * faces that glows, moved and turned as the thing is, as bright as its look glows on it ({@code
 * com.example.fxsuite.vulkan.render.Looked#glowing}) and as much of that as its faces fill. So the light a sign gives
 * and the glow it is seen with are one: nothing of either is said twice.
 */
record LampsOf(Looks looks, Surfaced surfaces) {

    /** The lights of a thing whose faces are {@code faces}, standing where {@code frame} has it. */
    List<Lamp> of(final Faces faces, final Frame frame) {
        final List<Lamp> all = new ArrayList<>();
        for (final Shining one : faces.shining(material -> surfaces.of((Material) material).glows())) {
            final Vec3 bright = looks.of(surfaces.of((Material) one.cover().material())).glowing(new Vec3(
                    one.cover().red(), one.cover().green(), one.cover().blue())).times(one.share());
            final Spot middle = frame.outward(one.middle());
            all.add(new Lamp(vec(middle), vec(frame.outward(one.middle().plus(one.across())).minus(middle)),
                    vec(frame.outward(one.middle().plus(one.up())).minus(middle)), bright));
        }
        return all;
    }

    private Vec3 vec(final Spot spot) {
        return new Vec3(spot.across(), spot.up(), spot.along());
    }
}
