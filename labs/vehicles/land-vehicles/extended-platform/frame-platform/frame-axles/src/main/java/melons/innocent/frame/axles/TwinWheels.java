package melons.innocent.frame.axles;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.moving.Moved;
import melons.innocent.vehiclelab.wheels.WheelSize;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Two wheels back to back on one hub, the outer one turned round, with their tyres.
 *
 * @param called what their names begin with, after which axle's they are
 * @param wheel  one of them
 * @param mount  how far out of its middle its disc's near face is
 * @param of     what they are made of
 * @param size   their tyres' size
 * @param ribs   those
 */
public record TwinWheels(String called, DiscWheel wheel, double mount, Material of, WheelSize size, RibTyre ribs) {

    /** What they are called, after which axle's they are. */
    public static final String INNER = "inner wheel";
    public static final String OUTER = "outer wheel";
    public static final String INNER_TYRE = "inner tyre";
    public static final String OUTER_TYRE = "outer tyre";

    /** How far apart their middles are. */
    double apart() {
        return 2 * (mount + wheel.disc());
    }

    /** How they are joined to the {@code hub}, the inner one's middle {@code at}. */
    public List<Connection> joined(final Part hub, final Vec3 at) {
        final Vec3 face = at.plus(out(mount));
        return Stream.concat(shod(hub, INNER, INNER_TYRE, at, face, 1).stream(),
                shod(hub, OUTER, OUTER_TYRE, at.plus(out(apart())), between(at), -1).stream())
                .toList();
    }

    /** Where their discs lie on each other, the inner one's middle {@code at}. */
    public Vec3 between(final Vec3 at) {
        return at.plus(out(mount + wheel.disc()));
    }

    /** One wheel on the {@code hub}, its disc {@code out} of its middle or, turned round, in; and its tyre on it. */
    private List<Connection> shod(final Part hub, final String name, final String shoe, final Vec3 middle,
                                  final Vec3 on, final int out) {
        final Moved placed = new Moved(p -> middle.plus(new Vec3(out * p.x(), p.y(), out * p.z())));
        final Part one = part(name, of, Group.WHEELS, new AxleParts.RoadWheel(), new Merged(List.of(new Merged.Placed(
                wheel.mesh(size, mount), placed.placing()))).mesh(), Map.entry("hub", on), Map.entry("tyre", middle));
        final Part tyre = part(shoe, Material.RUBBER, Group.TYRES, new AxleParts.Tyre(), ribs.mesh(middle),
                Map.entry("rim", middle));
        return List.of(new Connection(one.name(), hub, name, one, "hub", Joining.BOLTED),
                new Connection(tyre.name(), one, "tyre", tyre, "rim", Joining.SEATED));
    }

    @SafeVarargs
    private Part part(final String name, final Material made, final Group group, final Leaf<?> kind, final Mesh form,
                      final Map.Entry<String, Vec3>... at) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        for (final Map.Entry<String, Vec3> one : at) {
            named.put(one.getKey(), one.getValue());
        }
        return new Making(new Made(made, made == Material.ALUMINIUM || made == Material.RUBBER)).part(called + name,
                group, true, named, form).as(kind);
    }

    private Vec3 out(final double far) {
        return new Vec3(far, 0, 0);
    }
}
