package melons.innocent.extended.cooling;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.BentPipe;
import melons.innocent.vehiclelab.forms.Bends;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A pipe that an engine's air goes through on its way to or from its cooler.
 *
 * @param name    what it is called
 * @param corners where it begins, where it turns, and where it ends
 * @param out     how far round it is outside
 * @param wall    how thick its wall is
 * @param bent    how round it bends
 */
public record ChargePipe(String name, List<Vec3> corners, double out, double wall, double bent) {

    public ChargePipe {
        corners = List.copyOf(corners);
    }

    /** It. Its points: "from" and "to", its ends. */
    public Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("from", corners.getFirst());
        named.put("to", corners.getLast());
        return new Making(new Made(Material.ALUMINIUM, true)).part(name, Group.COOLING, false, named,
                new BentPipe(new Bends(corners, bent).course(), out, wall, 40).mesh())
                .as(new ServiceParts.ChargePipe());
    }
}
