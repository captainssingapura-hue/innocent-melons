package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.spec.BodyMount;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What holds the radiator up over the rails, it being wider than they are apart: a steel frame round it, standing on a
 * rubber on each rail's front body mount, with four small rubbers for the radiator's pins. The front of the body will
 * be bolted to it. Every size chosen.
 *
 * @param frame the frame it stands on
 */
record RadiatorSupport(PickupFrame frame) {

    static final String NAME = "radiator support";
    static final String MOUNT = "front body mount rubber";
    static final String RUBBERS = "radiator rubbers";
    private static final Making SOFT = new Making(new Made(Material.RUBBER, true));
    private static final int ROUND = 24;
    private static final double GAP = 0.03;
    /** The rubber on the rail's arm: how high, how round. */
    private static final double RUBBER = 4.3;
    private static final double RUBBER_ROUND = 2.8;
    /** Its bars: how high, how deep; its uprights' width, and how far out their middles are. */
    private static final double BAR = 3.4;
    private static final double DEEP = 5;
    private static final double UPRIGHT = 3;
    private static final double OUT = 56.5;
    private static final double WALL = 0.2;
    /** The rubbers round the pins: how round, how high. */
    private static final double SMALL = 1.4;
    private static final double SMALL_HIGH = 1.7;

    /** The radiator it is made round, a little ahead of its mounts. */
    Radiator radiator() {
        return new Radiator(low() + BAR + SMALL_HIGH + 2 * GAP, frame.frontBodyMount().along() + 1);
    }

    /** How high the bottom of its lower bar is. */
    private double low() {
        return frame.frontBodyMount().up() + RUBBER + 2 * GAP;
    }

    private Vec3 foot() {
        final BodyMount mount = frame.frontBodyMount();
        return new Vec3(mount.out(), mount.up(), mount.along());
    }

    /** The rubber it stands on, said as the right one. */
    Part mount() {
        final Vec3 up = new Vec3(0, 1, 0);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("arm", foot());
        named.put("support", foot().plus(up.times(RUBBER + 2 * GAP)));
        return SOFT.part(MOUNT, Group.COOLING, true, named, new Sleeve(foot().plus(up.times(RUBBER / 2 + GAP)), up,
                RUBBER, RUBBER_ROUND, 0.7, ROUND).mesh()).as(new ServiceParts.BodyMount());
    }

    /** It: two bars across and two uprights, all square tube. */
    Part part() {
        final Radiator radiator = radiator();
        final double high = 2 * BAR + 2 * (SMALL_HIGH + 2 * GAP) + Radiator.TANK_HIGH;
        final double along = radiator.along();
        final List<Mesh> made = new ArrayList<>();
        for (final double at : List.of(low() + BAR / 2, low() + high - BAR / 2)) {
            made.addAll(tube(new Vec3(0, at, along), true, 2 * OUT - UPRIGHT, BAR));
        }
        for (final int side : List.of(1, -1)) {
            made.addAll(tube(new Vec3(side * OUT, low() + high / 2, along), false, high, UPRIGHT));
        }
        final Map<String, Vec3> named = new LinkedHashMap<>();
        final Vec3 right = foot().plus(new Vec3(0, RUBBER + 2 * GAP, 0));
        named.put("mount, right", right);
        named.put("mount, left", new Vec3(-right.x(), right.y(), right.z()));
        named.put("radiator", new Vec3(radiator.tank(), low() + BAR, along));
        return new Making(new Made(Material.STEEL, false)).part(NAME, Group.COOLING, false, named,
                new Shapes(12).joined(made)).as(new ServiceParts.RadiatorSupport());
    }

    /** Four sheets, a tube {@code reach} long, across or upright, {@code thick} the other way and as deep as all. */
    private List<Mesh> tube(final Vec3 at, final boolean across, final double reach, final double thick) {
        final Shapes shapes = new Shapes(12);
        final List<Mesh> made = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            final double off = side * (thick - WALL) / 2;
            made.add(shapes.box(at.plus(across ? new Vec3(0, off, 0) : new Vec3(off, 0, 0)), across ? reach : WALL,
                    across ? WALL : reach, DEEP));
            made.add(shapes.box(at.plus(new Vec3(0, 0, side * (DEEP - WALL) / 2)), across ? reach : thick - 2 * WALL,
                    across ? thick - 2 * WALL : reach, WALL));
        }
        return made;
    }

    /** The four round the radiator's pins, said together. */
    Part rubbers() {
        final Radiator radiator = radiator();
        final Vec3 up = new Vec3(0, 1, 0);
        final List<Mesh> made = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            for (final int end : List.of(1, -1)) {
                final Vec3 pin = radiator.pin(end > 0);
                made.add(new Sleeve(new Vec3(side * pin.x(), pin.y() + end * (GAP + SMALL_HIGH / 2), pin.z()), up,
                        SMALL_HIGH, SMALL, Radiator.PIN + 0.02, ROUND).mesh());
            }
        }
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("support", new Vec3(radiator.tank(), low() + BAR, radiator.along()));
        named.put("pin", radiator.pin(false));
        return SOFT.part(RUBBERS, Group.COOLING, false, named, new Shapes(ROUND).joined(made))
                .as(new ServiceParts.RadiatorRubbers());
    }
}
