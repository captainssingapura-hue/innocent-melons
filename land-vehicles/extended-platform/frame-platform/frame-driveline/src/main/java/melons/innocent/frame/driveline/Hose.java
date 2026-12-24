package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.extended.rear.Flange;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Bends;
import melons.innocent.vehiclelab.forms.BentPipe;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A radiator hose, over a neck of the water pump at one end and one of the radiator at the other.
 *
 * @param name    what it is called
 * @param from    the pump's neck
 * @param to      the radiator's
 * @param corners where it turns between them
 * @param bore    how far round inside it is
 * @param bent    how round it bends
 */
record Hose(String name, Flange from, Flange to, List<Vec3> corners, double bore, double bent) {

    private static final double WALL = 0.45;
    /** How far it reaches over a neck. */
    private static final double OVER = 3;

    Part part() {
        final List<Vec3> all = new ArrayList<>(List.of(from.at().minus(from.way().times(OVER))));
        all.addAll(corners);
        all.add(to.at().minus(to.way().times(OVER)));
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("pump", from.at());
        named.put("radiator", to.at());
        return new Making(new Made(Material.RUBBER, true)).part(name, Group.COOLING, false, named,
                new BentPipe(new Bends(all, bent).course(), bore + WALL, WALL, 24).mesh())
                .as(new ServiceParts.RadiatorHose());
    }

    /** How it is joined to the pump at its {@code neck}, and to the radiator's tanks at theirs. */
    List<Connection> joined(final Part pump, final String neck, final Part tanks, final String other) {
        final Part hose = part();
        return List.of(new Connection(name + ", pump", pump, neck, hose, "pump", Joining.SEATED),
                new Connection(name + ", radiator", tanks, other, hose, "radiator", Joining.SEATED));
    }
}
