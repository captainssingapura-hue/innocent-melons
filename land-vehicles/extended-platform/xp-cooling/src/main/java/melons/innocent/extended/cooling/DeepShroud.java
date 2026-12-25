package melons.innocent.extended.cooling;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * What leads the air from all of a radiator to one fan that an engine turns: a plastic box as wide and as high as the
 * core, a sheet across its back, and a ring through that round the fan, far enough from the blades for the engine to
 * rock.
 *
 * @param radiator what it is on
 * @param fan      the middle of the fan's blades
 * @param ring     how far round the inside of its ring is
 * @param deep     how deep its box is
 */
public record DeepShroud(Radiator radiator, Vec3 fan, double ring, double deep) {

    public static final String SHROUD = "fan shroud";
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    private static final double WALL = 0.3;
    /** How far from the core it begins. */
    private static final double GAP = 0.05;
    private static final int ROUND = 64;

    public Part part() {
        final double half = radiator.out() - 0.3;
        final double high = radiator.up();
        final Vec3 core = radiator.middle();
        final double open = core.z() - radiator.size().deep() / 2 - GAP;
        final Shapes shapes = new Shapes(ROUND);
        final List<Mesh> made = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            made.add(shapes.box(new Vec3(side * (half - WALL / 2), core.y(), open - deep / 2), WALL, 2 * high, deep));
            made.add(shapes.box(new Vec3(0, core.y() + side * (high - WALL / 2), open - deep / 2),
                    2 * (half - WALL), WALL, deep));
        }
        final Spot hole = new Spot(fan.x(), fan.y() - core.y());
        final double back = open - deep;
        made.add(new Plate(List.of(new Spot(-half, -high), new Spot(half, -high), new Spot(half, high),
                new Spot(-half, high)), List.of(new Outlines(ROUND).circle(hole, ring)),
                new Vec3(0, core.y(), back - WALL / 2), ACROSS, UP, WALL).mesh());
        final double end = fan.z();
        made.add(new Sleeve(new Vec3(fan.x(), fan.y(), (back - WALL + end) / 2), AHEAD, back - WALL - end,
                ring + WALL, ring, ROUND).mesh());
        return new Making(new Made(Material.PLASTIC, true)).part(SHROUD, Group.COOLING, false,
                Collections.singletonMap("radiator", core), shapes.joined(made)).as(new ServiceParts.FanShroud());
    }
}
