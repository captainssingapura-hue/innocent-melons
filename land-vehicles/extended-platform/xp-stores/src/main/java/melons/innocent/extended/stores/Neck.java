package melons.innocent.extended.stores;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.List;

/**
 * An opening of a tank's: a round neck out of its skin, and a cap a little wider on it, or none.
 *
 * @param at     where its middle is on the skin
 * @param way    which way it stands out
 * @param round  how far round it is
 * @param high   how far it stands out, its cap too
 * @param capped whether there is a cap on it
 */
public record Neck(Vec3 at, Vec3 way, double round, double high, boolean capped) {

    /** How far into the tank it reaches; and how much of it the cap covers, and how much wider that is. */
    private static final double IN = 0.6;
    private static final double CAP = 0.6;
    private static final double WIDER = 1.15;
    private static final int ROUND = 32;

    public Neck {
        way = way.unit();
    }

    /** It and its cap, each a closed form. */
    List<Mesh> meshes() {
        final Shapes shapes = new Shapes(ROUND);
        final Vec3 from = at.minus(way.times(IN));
        final Vec3 top = at.plus(way.times(high));
        if (!capped) {
            return List.of(shapes.drum(from, top, round));
        }
        return List.of(shapes.drum(from, top.minus(way.times(0.1)), round),
                shapes.drum(top.minus(way.times(CAP * high)), top, WIDER * round));
    }
}
