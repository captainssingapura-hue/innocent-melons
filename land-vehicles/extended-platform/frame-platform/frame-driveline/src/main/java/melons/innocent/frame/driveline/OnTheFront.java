package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.belts.Pulley;
import melons.innocent.extended.corner.Making;
import melons.innocent.glm.core.Carrying;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * How what is on the engine's front is made: in the belt's own frame, and carried to where the engine is.
 *
 * @param ahead what carries it there
 */
record OnTheFront(Carrying ahead) {

    static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final double RIM = 2.7;

    /** A part of {@code material}, bare or painted, its points and its form in the belt's frame. */
    Part part(final String name, final Material material, final boolean bare, final Map<String, Vec3> points,
              final Mesh form) {
        return ahead.carried(new Making(new Made(material, bare)).root(name, Group.ENGINE, points, form));
    }

    /** Points by name, two and two. */
    Map<String, Vec3> named(final Object... pairs) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        for (int k = 0; k < pairs.length; k += 2) {
            named.put((String) pairs[k], (Vec3) pairs[k + 1]);
        }
        return named;
    }

    /** The place at {@code spot}, {@code along} ahead. */
    Vec3 at(final Spot spot, final double along) {
        return new Vec3(spot.u(), spot.v(), along);
    }

    /** The pulley for {@code turned}, bored {@code bore}. */
    Mesh pulley(final BeltLayout.Turned turned, final double bore) {
        return new Pulley(turned.round(), RIM, bore, !turned.backed()).mesh(at(turned.at(), BeltLayout.AHEAD), AHEAD);
    }
}
