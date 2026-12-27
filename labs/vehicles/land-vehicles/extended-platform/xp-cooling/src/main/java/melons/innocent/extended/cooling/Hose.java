package melons.innocent.extended.cooling;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.extended.rear.Flange;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Bends;
import melons.innocent.vehiclelab.forms.BentPipe;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A radiator hose, over a neck of the engine at one end and one of the radiator at the other.
 *
 * @param name    what it is called
 * @param from    the engine's neck
 * @param to      the radiator's
 * @param corners where it turns between them
 * @param bore    how far round inside it is
 * @param bent    how round it bends
 */
public record Hose(String name, Flange from, Flange to, List<Vec3> corners, double bore, double bent) {

    public static final double WALL = 0.45;
    /** How far it reaches over a neck. */
    private static final double OVER = 3;

    /** It. Its points: the ends of the necks, "engine" and "radiator", and where clamps go, "clamp 1" and "clamp 2". */
    public Part part() {
        final List<Vec3> all = new ArrayList<>(List.of(from.at().minus(from.way().times(OVER))));
        all.addAll(corners);
        all.add(to.at().minus(to.way().times(OVER)));
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("engine", from.at());
        named.put("radiator", to.at());
        named.put("clamp 1", from.at().minus(from.way().times(OVER / 2)));
        named.put("clamp 2", to.at().minus(to.way().times(OVER / 2)));
        return new Making(new Made(Material.RUBBER, true)).part(name, Group.COOLING, false, named,
                new BentPipe(new Bends(all, bent).course(), bore + WALL, WALL, 24).mesh())
                .as(new ServiceParts.RadiatorHose());
    }

    /** How it is joined to the engine's part at its {@code neck}, and to the radiator's tanks at theirs. */
    public List<Connection> joined(final Part engine, final String neck, final Part tanks, final String other) {
        final Part hose = part();
        return List.of(new Connection(name + ", engine", engine, neck, hose, "engine", Joining.SEATED),
                new Connection(name + ", radiator", tanks, other, hose, "radiator", Joining.SEATED));
    }
}
