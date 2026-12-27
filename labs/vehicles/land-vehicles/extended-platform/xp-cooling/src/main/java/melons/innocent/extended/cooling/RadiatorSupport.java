package melons.innocent.extended.cooling;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What holds a radiator up: a steel frame round it, standing on a rubber on either side, with four small rubbers for
 * the radiator's pins. Where what it stands on is not under it, it has a foot on each side that reaches back to there.
 *
 * @param radiator what it is round
 * @param size     how big it is
 * @param foot     the middle of what its rubber on the right stands on
 */
public record RadiatorSupport(Radiator radiator, SupportSize size, Vec3 foot) {

    public static final String NAME = "radiator support";
    public static final String RUBBERS = "radiator rubbers";
    /** Its points: what is bolted on its front, half as high as the radiator. */
    public static final String FACE = "face, right";
    private static final Making SOFT = new Making(new Made(Material.RUBBER, true));
    private static final int ROUND = 24;
    private static final double WALL = 0.2;
    /** How thick a foot is that reaches back. */
    private static final double FOOT = 1;
    private static final Vec3 UP = new Vec3(0, 1, 0);

    /** How far from what holds a pin the tank that has it is. */
    private double held() {
        return SupportSize.SMALL_HIGH + 2 * SupportSize.GAP;
    }

    /** Where the right one of its rubbers meets it. */
    private Vec3 stands() {
        return foot.plus(UP.times(size.low()));
    }

    /** The rubber it stands on, said as the right one, called {@code name} and of {@code kind}. */
    public Part mount(final String name, final Leaf<?> kind) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("arm", foot);
        named.put("support", stands());
        final Sleeve rubber = new Sleeve(foot.plus(UP.times(size.rubber() / 2 + SupportSize.GAP)), UP, size.rubber(),
                size.round(), 0.7, ROUND);
        return SOFT.part(name, Group.COOLING, true, named, rubber.mesh()).as(kind);
    }

    /** Where, on the right, the middle of its front is. */
    public Vec3 face() {
        final double out = radiator.down() ? radiator.size().tankHigh() / 2 + held() + size.bar() / 2 : size.out();
        return radiator.middle().plus(new Vec3(out, 0, size.deep() / 2));
    }

    /** It: two bars that hold the pins, and two between them, all square tube. */
    public Part part() {
        final double high = 2 * size.bar() + 2 * held() + radiator.size().tankHigh();
        final List<Mesh> made = new ArrayList<>();
        for (final int side : List.of(-1, 1)) {
            made.addAll(tube(radiator.middle().plus(radiator.stack().times(side * (high - size.bar()) / 2)),
                    radiator.run(), 2 * size.out() - size.upright(), size.bar()));
        }
        for (final int side : List.of(1, -1)) {
            made.addAll(tube(radiator.middle().plus(radiator.run().times(side * size.out())), radiator.stack(), high,
                    size.upright()));
        }
        final double back = radiator.middle().z() - size.deep() / 2;
        if (foot.z() < back) {
            made.addAll(feet(back));
        }
        final Map<String, Vec3> named = new LinkedHashMap<>();
        final Vec3 right = stands();
        named.put("mount, right", right);
        named.put("mount, left", new Vec3(-right.x(), right.y(), right.z()));
        named.put("radiator", pinned());
        named.put(FACE, face());
        return new Making(new Made(Material.STEEL, false)).part(NAME, Group.COOLING, false, named,
                new Shapes(12).joined(made)).as(new ServiceParts.RadiatorSupport());
    }

    /** Its feet, from over their rubbers ahead to {@code back}. */
    private List<Mesh> feet(final double back) {
        final double from = foot.z() - size.round();
        final double out = face().x() + size.bar() / 2;
        final double in = foot.x() - size.round();
        return List.of(1, -1).stream().map(side -> new Shapes(12).box(new Vec3(side * (in + out) / 2,
                stands().y() + FOOT / 2, (from + back) / 2), out - in, FOOT, back - from)).toList();
    }

    /** Where the rubber round the lower pin on the right is held. */
    private Vec3 pinned() {
        return radiator.pin(false).plus(radiator.stack().times((radiator.down() ? 1 : -1) * held()));
    }

    /** Four sheets, a tube {@code reach} long {@code way}, {@code thick} square to that and as deep as all. */
    private List<Mesh> tube(final Vec3 at, final Vec3 way, final double reach, final double thick) {
        final Shapes shapes = new Shapes(12);
        final boolean across = way.x() > 0.5;
        final Vec3 off = across ? UP : new Vec3(1, 0, 0);
        final List<Mesh> made = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            made.add(shapes.box(at.plus(off.times(side * (thick - WALL) / 2)), across ? reach : WALL,
                    across ? WALL : reach, size.deep()));
            made.add(shapes.box(at.plus(new Vec3(0, 0, side * (size.deep() - WALL) / 2)),
                    across ? reach : thick - 2 * WALL, across ? thick - 2 * WALL : reach, WALL));
        }
        return made;
    }

    /**
     * How it, on {@code mount} on {@code on} at {@code at}, and the radiator in it are joined: its tanks are what the
     * last of these is carried by.
     */
    public List<Connection> joined(final Part on, final String at, final Part mount) {
        final Part support = part();
        final Part rubbers = rubbers();
        final Part tanks = radiator.tanks();
        return List.of(new Connection(mount.name(), on, at, mount, "arm", Joining.SEATED),
                new Connection(NAME + " on its mounts", mount, "support", support, "mount, right", Joining.BOLTED),
                new Connection(RUBBERS, support, "radiator", rubbers, "support", Joining.SEATED),
                new Connection("radiator in its rubbers", rubbers, "pin", tanks, "lower pin, right", Joining.SEATED),
                new Connection(Radiator.CORE + " in its tanks", tanks, "middle", radiator.core(), "middle",
                        Joining.SEATED));
    }

    /** The four round the radiator's pins, said together. */
    Part rubbers() {
        final Vec3 along = radiator.stack();
        final List<Mesh> made = new ArrayList<>();
        for (final int side : List.of(1, -1)) {
            for (final int end : List.of(1, -1)) {
                made.add(new Sleeve(radiator.pin(side, end).plus(along.times(end * (SupportSize.GAP
                        + SupportSize.SMALL_HIGH / 2))), along, SupportSize.SMALL_HIGH, SupportSize.SMALL,
                        Radiator.PIN + 0.02, ROUND).mesh());
            }
        }
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("support", pinned());
        named.put("pin", radiator.pin(false));
        return SOFT.part(RUBBERS, Group.COOLING, false, named, new Shapes(ROUND).joined(made))
                .as(new ServiceParts.RadiatorRubbers());
    }
}
