package melons.innocent.extended.stores;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A box of sheet steel that a row of batteries stands in along the vehicle, each with its longer side across it; and a
 * lid over it.
 *
 * @param name  what it is called
 * @param foot  the middle of its underside
 * @param count how many batteries stand in it
 * @param size  how big each is
 * @param wall  how thick its sheet is
 * @param room  how much room there is round the batteries, and over them
 */
public record BatteryBox(String name, Vec3 foot, int count, Battery.Size size, double wall, double room) {

    /** The points its batteries stand at begin so, and where its lid is. */
    public static final String BATTERY = "battery ";
    public static final String LID = "lid";
    private static final int ROUND = 8;
    /** How far the lid comes down round it, and how far that is off it. */
    private static final double RIM = 3;
    private static final double OFF = 0.05;

    /** Its batteries, from the front. */
    public List<Battery> batteries() {
        final List<Battery> all = new ArrayList<>();
        for (int k = 0; k < count; k++) {
            all.add(new Battery(BATTERY + (k + 1), foot.plus(new Vec3(0, wall, ((count - 1) / 2.0 - k)
                    * size.along())), size));
        }
        return all;
    }

    /** How wide it is outside, how high with its lid on, and how long along the vehicle. */
    public Vec3 outside() {
        return new Vec3(size.across() + 2 * (room + wall), size.high() + room + 2 * wall,
                count * size.along() + 2 * (room + wall));
    }

    /** Its sheets, each a closed form. */
    List<Mesh> meshes() {
        final Vec3 out = outside();
        return new Walls(foot, out.x(), out.y() - wall, out.z(), wall, false).meshes();
    }

    /** Its lid's. */
    List<Mesh> lid() {
        final Shapes shapes = new Shapes(ROUND);
        final Vec3 out = outside();
        final double wide = out.x() + 2 * (wall + OFF);
        final double along = out.z() + 2 * (wall + OFF);
        final Vec3 top = foot.plus(new Vec3(0, out.y() - wall / 2, 0));
        final double down = (wall + RIM) / 2;
        final List<Mesh> all = new ArrayList<>(List.of(shapes.box(top, wide, wall, along)));
        for (final int way : List.of(1, -1)) {
            all.add(shapes.box(top.plus(new Vec3(way * (wide - wall) / 2, -down, 0)), wall, RIM, along));
            all.add(shapes.box(top.plus(new Vec3(0, -down, way * (along - wall) / 2)), wide - 2 * wall, RIM, wall));
        }
        return all;
    }

    /** It, its points {@code held} where it is held. */
    public Part part(final Map<String, Vec3> held) {
        final Map<String, Vec3> named = new LinkedHashMap<>(held);
        batteries().forEach(b -> named.put(b.name(), b.foot()));
        named.put(LID, rim());
        return steel(name, named, meshes()).as(new ServiceParts.BatteryBox());
    }

    /** Its lid. */
    public Part lidPart() {
        return steel(name + "'s lid", Collections.singletonMap(LID, rim()), lid()).as(new ServiceParts.BatteryBoxLid());
    }

    private Vec3 rim() {
        return foot.plus(new Vec3(0, outside().y() - wall, 0));
    }

    private Part steel(final String called, final Map<String, Vec3> named, final List<Mesh> made) {
        return new Making(new Made(Material.STEEL, false)).part(called, Group.ENGINE, false, named,
                new Shapes(ROUND).joined(made));
    }
}
