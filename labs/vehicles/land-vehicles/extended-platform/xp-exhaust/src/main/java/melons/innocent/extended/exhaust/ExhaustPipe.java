package melons.innocent.extended.exhaust;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.engine.BandJoint;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Bends;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A pipe burnt gas goes through, bent of one tube, a rim at each end that a band holds to the next; or none at its far
 * one, where that is open to the air.
 *
 * @param name    what it is called
 * @param corners where it begins, where it turns, and where it ends
 * @param out     how far round it is outside
 * @param wall    how thick its wall is
 * @param bent    how round it bends
 * @param joint   what it is held by at its ends
 * @param open    whether its far end is open to the air
 */
public record ExhaustPipe(String name, List<Vec3> corners, double out, double wall, double bent, BandJoint joint,
                          boolean open) {

    /** Its points, at its ends. */
    public static final String FROM = "from";
    public static final String TO = "to";
    private static final int ROUND = 48;

    public ExhaustPipe {
        corners = List.copyOf(corners);
    }

    /** It, a {@code kind} of part, held on the way at each of {@code held}, points of its own by those names. */
    public Part part(final Leaf<?> kind, final Map<String, Vec3> held) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(FROM, corners.getFirst());
        named.put(TO, corners.getLast());
        named.putAll(held);
        return new Making(new Made(Material.STEEL, true)).part(name, Group.EXHAUST, false, named,
                new Shapes(ROUND).joined(meshes())).as(kind);
    }

    /** How long it is along its middle. */
    public double length() {
        final List<Vec3> path = new Bends(corners, bent).course().through();
        double length = 0;
        for (int k = 1; k < path.size(); k++) {
            length += path.get(k).minus(path.get(k - 1)).length();
        }
        return length;
    }

    /** Which way it runs at its beginning, and at its end. */
    public Vec3 begins() {
        return corners.get(1).minus(corners.getFirst()).unit();
    }

    public Vec3 ends() {
        return corners.getLast().minus(corners.get(corners.size() - 2)).unit();
    }

    /** It and its rims, each a closed form. */
    List<Mesh> meshes() {
        final List<Mesh> all = new ArrayList<>(List.of(new BentPipe(new Bends(corners, bent).course(), out, wall, ROUND)
                .mesh(), joint.rim(corners.getFirst(), begins(), out)));
        if (!open) {
            all.add(joint.rim(corners.getLast(), ends().times(-1), out));
        }
        return all;
    }
}
