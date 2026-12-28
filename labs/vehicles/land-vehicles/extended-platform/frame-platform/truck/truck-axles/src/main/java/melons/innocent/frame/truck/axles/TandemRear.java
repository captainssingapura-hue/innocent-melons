package melons.innocent.frame.truck.axles;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.driveline.JointSize;
import melons.innocent.extended.driveline.PropellerShaft;
import melons.innocent.extended.driveline.ShaftSize;
import melons.innocent.extended.driveline.Tubing;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.frame.axles.AxleGears;
import melons.innocent.frame.axles.EyedDamper;
import melons.innocent.frame.axles.GearCase;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.truck.model.RailStud;
import melons.innocent.frame.truck.model.RodEars;
import melons.innocent.frame.truck.model.ShelfPlate;
import melons.innocent.frame.truck.spec.TandemMounts;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.moving.Moved;
import melons.innocent.parts.moving.Spinning;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One of a truck's driven rear axles joined to its frame part to part: each side its leaves hinged in their hanger, the
 * axle clamped under them, an air spring on their ends and a damper; a rod across to keep it from going aside; its
 * gears, and before the first axle's what shares the turning with the second; and at its ends the hubs, the brakes and
 * the twin wheels.
 *
 * @param points its points
 */
record TandemRear(TandemPoints points) {

    /** What some of its parts are called, after which axle's they are. */
    static final String LEAF = "trailing leaf spring";
    static final String PISTON = "air spring piston";
    static final String BELLOWS = "air spring";
    static final String DAMPER = "damper";
    /** The shaft from the first axle to the second. */
    static final String BETWEEN = "inter-axle propeller shaft";
    private static final Shapes SHAPES = new Shapes(24);

    /** How its parts are joined to {@code frame}'s, in the order they are walked. */
    List<Connection> joined(final Platform frame) {
        final Part axle = new BoxAxle(points, SHAPES).part();
        final List<Connection> joined = new ArrayList<>(sprung(new InFrame(frame), axle));
        final AxleGears gears = gears();
        final Part pinion = gears.pinion();
        final Part crown = gears.crown();
        joined.addAll(gears.joined(axle, pinion, crown));
        if (points.first()) {
            joined.addAll(divider().joined(axle, pinion));
        }
        joined.addAll(new TwinEnds(points, SHAPES).joined(axle, crown));
        return joined;
    }

    /** The shaft from this, the first, to the {@code second}, what drives it and what it drives in what is joined. */
    List<Connection> to(final TandemRear second, final List<Connection> joined) {
        final Part shaft = between(second).part(BETWEEN);
        return List.of(new Connection(BETWEEN, named(joined, points.called() + Divider.THROUGH), "flange", shaft,
                        "driven by", Joining.BOLTED),
                new Connection(BETWEEN + ", back", named(joined, second.points.called() + AxleGears.PINION),
                        "propeller shaft", shaft, "drives", Joining.BOLTED));
    }

    /** The shaft itself, standing. */
    PropellerShaft between(final TandemRear second) {
        return new PropellerShaft(divider().out(), new GearCase(second.points.geared(), SHAPES).flange(),
                new ShaftSize(new JointSize(8.3, 7.6, 1.9, 2.9, 1.6, 8.5, 7.4, 7.5), new Tubing(5.1, 0.45), 20, 2.7,
                        23), SHAPES);
    }

    /** What the propeller shaft from the gearbox turns, standing: the first axle's divider, or the one's pinion. */
    Flange flange() {
        return points.first() ? divider().in() : new GearCase(points.geared(), SHAPES).flange();
    }

    /** The part that has it, by its point {@link AxleGears#DRIVEN}. */
    String driven() {
        return points.called() + (points.first() ? Divider.NAME : AxleGears.PINION);
    }

    /** Its parts that turn with the propeller {@code shaft}, the truck standing. */
    List<Spinning> turning(final String shaft) {
        final List<Spinning> all = new ArrayList<>(geared(shaft));
        final Spinning crown = gears().turning(shaft).getLast();
        for (final String side : List.of("right ", "left ")) {
            TwinEnds.TURNING.forEach(name -> all.add(new Spinning(side + points.called() + name, crown.about(), shaft,
                    crown.per())));
        }
        return all;
    }

    /** Its gears alone, and the divider's. */
    List<Spinning> geared(final String shaft) {
        final List<Spinning> all = new ArrayList<>(gears().turning(shaft));
        if (points.first()) {
            all.addAll(divider().turning(shaft));
        }
        return all;
    }

    private Divider divider() {
        return new Divider(points, SHAPES);
    }

    private AxleGears gears() {
        return new AxleGears(points.geared(), SHAPES);
    }

    private List<Connection> sprung(final InFrame in, final Part axle) {
        final String called = points.called();
        final TandemMounts by = points.mounts();
        final Part leaf = leaf();
        final Part piston = made(PISTON, Material.PLASTIC, new AxleParts.AirSpringPiston(),
                points.axle().air().stood(points.base()), "leaf", points.base(), "bellows", top());
        final Part bellows = made(BELLOWS, Material.RUBBER, new AxleParts.AirSpring(),
                points.axle().air().bellows(top(), new Moved(), points.shelf()), "piston", top(), "top",
                points.shelf());
        final Part damper = new EyedDamper(points.damperFoot(), points.damperTop(), points.axle().damper(), SHAPES)
                .part(called + DAMPER);
        final Part clamps = new SeatClamps(points, SHAPES).part();
        final Part rod = new CrossRod(points.rodHeld(), points.rodFoot(), by.rod().apart(), 1.2).part(called);
        return List.of(
                new Connection(leaf.name(), in.named(by.hanger().name()), "bolt", leaf, "eye", Joining.BUSHED),
                new Connection(axle.name() + " on its springs", leaf, "pad", axle, "pad, right", Joining.BOLTED),
                new Connection(clamps.name(), axle, "pad, right", clamps, "pad", Joining.BOLTED),
                new Connection(piston.name(), leaf, "air spring", piston, "leaf", Joining.BOLTED),
                new Connection(bellows.name(), piston, "bellows", bellows, "piston", Joining.BOLTED),
                new Connection(bellows.name() + ", top", in.named(by.shelf().name()), ShelfPlate.SPRING, bellows,
                        "top", Joining.BOLTED),
                new Connection(damper.name() + ", foot", axle, "damper, right", damper, "foot", Joining.BUSHED),
                new Connection(damper.name() + ", top", in.named(by.damper().name()), RailStud.STUD, damper, "top",
                        Joining.BUSHED),
                new Connection(rod.name(), in.named(by.rod().name()), RodEars.BOLT, rod, "held", Joining.BUSHED),
                new Connection(rod.name() + ", foot", axle, "rod", rod, "axle", Joining.BUSHED));
    }

    private Part leaf() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("eye", points.eye());
        named.put("pad", points.seat());
        named.put("air spring", points.base());
        return new Making(new Made(Material.STEEL, false)).part(points.called() + LEAF, Group.SPRINGS, true, named,
                points.axle().leaf().mesh(points)).as(new AxleParts.LeafSpring());
    }

    private Part made(final String name, final Material of, final Leaf<?> kind, final Mesh form, final String at,
                      final Vec3 where, final String other, final Vec3 there) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(at, where);
        named.put(other, there);
        return new Making(new Made(of, true)).part(points.called() + name, Group.SPRINGS, true, named, form).as(kind);
    }

    /** The top of the air spring's piston. */
    Vec3 top() {
        return points.base().plus(new Vec3(0, points.axle().air().piston(), 0));
    }

    private Part named(final List<Connection> joined, final String name) {
        return joined.stream().map(Connection::carried).filter(p -> p.name().equals(name)).findFirst().orElseThrow();
    }
}
