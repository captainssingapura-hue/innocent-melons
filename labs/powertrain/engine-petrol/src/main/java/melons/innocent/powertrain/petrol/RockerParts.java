package melons.innocent.powertrain.petrol;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.existences.EngineParts;
import melons.innocent.powertrain.parts.PoppetValve;
import melons.innocent.powertrain.parts.RockerArm;
import melons.innocent.powertrain.parts.ValveSpring;

import java.util.List;
import java.util.Optional;

/**
 * What one of a pushrod engine's valves is made as, and what works it: the valve, its retainer on it; its spring; the
 * lifter, a body with a roller across its foot and a cup in its top; the pushrod, narrower at its top where the rocker
 * swings on it; and the rocker, two arms from a hub on its pivot, its nose a roller on the valve's tip. All in steel.
 *
 * @param valve which valve
 */
record RockerParts(PushrodValve valve) {
    private static final int ROUND = 16;
    /** How thick a valve's head and its stem are; its retainer, how far under the tip; its spring's coil and wire. */
    private static final double HEAD = 0.25;
    static final double STEM = 0.4;
    private static final double RETAINER = 1.4;
    private static final double HELD = 0.7;
    private static final double COIL = 1.35;
    private static final double WIRE = 0.21;
    private static final int TURNS = 6;
    /**
     * How far round a pushrod is, and its tip, and how long that is; a rocker's hub, its pivot's hole and its cup; how
     * thick it is and its hub.
     */
    static final double ROD = 0.42;
    private static final double TIP = 0.22;
    private static final double NECK = 0.6;
    private static final double HUB = 0.85;
    static final double PIVOT = 0.5;
    private static final double CUP = 0.6;
    private static final double THICK = 1.1;
    static final double HUB_THICK = 1.8;
    /** How far parts that push on each other are drawn apart, so they do not meet. */
    private static final double APART = 0.03;

    /** The valve. */
    Part poppet() {
        final double r = valve.head().pushrod().valve(valve.inlet()) / 2;
        final double tip = PushrodHead.STEM;
        return new PoppetValve(r, HEAD, new PoppetValve.Step(r * 0.5, 0.45), STEM, tip - APART,
                new PoppetValve.Collar(tip - HELD - 0.3, tip - HELD, RETAINER), Optional.empty(), ROUND,
                new Made(Material.STEEL, true)).part(called("valve"), valve::up);
    }

    /** Its spring, from its seat on the head to the retainer. */
    Part spring() {
        return new ValveSpring(COIL, WIRE, TURNS, fitted(), new Made(Material.STEEL, true))
                .part(called("valve spring"), valve::up, foot(), valve.way());
    }

    /** How far up the stem the spring's seat is, and how long the spring is with its valve shut. */
    double foot() {
        return PushrodHead.STEM - PushrodHead.SEATED;
    }

    double fitted() {
        return PushrodHead.SEATED - HELD - 0.3;
    }

    /** The lifter. */
    Part lifter() {
        final Shapes shapes = new Shapes(ROUND + 8);
        final Vec3 up = valve.head().way(valve.bank(), new Vec3(0, 1, 0));
        final Vec3 cup = valve.at(valve.line().foot(0));
        final Vec3 roller = cup.minus(up.times(RockerLine.CUP));
        final Vec3 wide = new Vec3(0, 0, 0.6);
        return new Part(called("lifter"), Group.ENGINE, false, List.of(new Point("bore", cup), new Point("cup", cup)),
                shapes.joined(List.of(
                shapes.drum(roller.plus(up.times(-0.2)), cup.minus(up.times(ROD + APART)),
                        valve.head().pushrod().lifter()),
                shapes.drum(roller.minus(wide), roller.plus(wide), RockerLine.ROLLER - APART))),
                new Made(Material.STEEL, true)).as(new EngineParts.RollerLifter());
    }

    /** The pushrod. */
    Part pushrod() {
        final Vec3 foot = valve.at(valve.line().foot(0));
        final Vec3 top = valve.at(valve.line().top(0));
        final Vec3 neck = top.minus(top.minus(foot).unit().times(NECK));
        final Shapes shapes = new Shapes(ROUND);
        return part("pushrod", "foot", foot, shapes.joined(List.of(shapes.drum(foot, neck, ROD),
                shapes.drum(neck, top, TIP)))).as(new EngineParts.Pushrod());
    }

    /** The rocker. */
    Part rocker() {
        final RockerLine line = valve.line();
        final Spot nose = line.nose(0);
        final Spot top = line.top(0);
        final Spot pivot = line.pivot();
        final Spot cup = new Spot(top.u(), top.v() + CUP / 2 + APART);
        return new RockerArm(new RockerArm.Hub(pivot, HUB, PIVOT + APART, HUB_THICK), List.of(
                new RockerArm.Arm(new Spot(nose.u(), nose.v() + 0.1), RockerLine.NOSE * 0.8, THICK, 0),
                new RockerArm.Arm(new Spot(cup.u(), cup.v() + 0.35), CUP * 0.75, THICK, 0)),
                List.of(new RockerArm.Roller(nose, RockerLine.NOSE, THICK * 0.45)), ROUND,
                new Made(Material.STEEL, true)).part(called("rocker"), valve::at,
                valve.head().way(valve.bank(), new Vec3(1, 0, 0)), valve.head().way(valve.bank(), new Vec3(0, 1, 0)));
    }

    private Part part(final String what, final String point, final Vec3 at, final Mesh mesh) {
        return new Part(called(what), Group.ENGINE, false, List.of(new Point(point, at)), mesh,
                new Made(Material.STEEL, true));
    }

    private String called(final String what) {
        return valve.head().figures().name() + " " + valve.called(what);
    }
}
