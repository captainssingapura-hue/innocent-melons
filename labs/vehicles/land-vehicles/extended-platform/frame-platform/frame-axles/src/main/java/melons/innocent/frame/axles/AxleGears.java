package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Lathed;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Sleeve;
import melons.innocent.parts.forms.Spot;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Spinning;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The gears in a live axle's case: the pinion, its bearings on its shaft and the flange the propeller shaft is bolted
 * to at its end; and the crown wheel, on whichever side of the pinion turns the wheels ahead as the engine turns, on a
 * cage round the four gears that share the turning between the two shafts: to the pinion's right in a front axle, whose
 * propeller shaft comes from behind, to its left in a rear one; and the other way where gears before the pinion turn it
 * backwards. They are drawn as cones, their teeth not drawn.
 *
 * @param in     where they are
 * @param shapes what they are shaped with
 */
public record AxleGears(Geared in, Shapes shapes) {

    /** Where the one that a propeller shaft turns is bolted to it. */
    public static final String DRIVEN = "propeller shaft";
    /** What they are called, after which axle's they are. */
    public static final String PINION = "pinion";
    public static final String CROWN = "crown wheel";
    /** Where the axle holds them, as it calls it. */
    public static final String HELD = "pinion";
    public static final String MIDDLE = "gears";
    private static final Making STEEL = new Making(new Made(Material.STEEL, true));
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    /** How far a gear stands off the one it turns, and how long the pinion's bearings are. */
    private static final double OFF = 0.12;
    private static final double BEARING = 2.6;
    /** How far round the flange on it is. */
    private static final double FLANGED = 6;
    /** How far to its side of the pinion the crown wheel's back is. */
    private static final double THICK = 6.4;
    /**
     * The cage: how far out it is and how thick, how far to each side it goes, and what the journals
     * beyond stand off the case. */
    private static final double CAGE = 6.6;
    private static final double SHELL = 0.9;
    private static final double SIDE = 6.1;
    private static final double JOURNAL = 0.1;

    private AxleDrive.Gears size() {
        return in.gears();
    }

    private GearCase around() {
        return new GearCase(in, shapes);
    }

    /** How far along the pinion's line it is {@code reach} from the crown wheel's. */
    private double along(final double reach) {
        final double up = in.housing().pinion();
        return Math.sqrt(reach * reach - up * up);
    }

    /** The pinion. */
    public Part pinion() {
        final GearCase around = around();
        final double small = along(size().face());
        final double big = along(size().crown()) - 0.1;
        final double end = in.housing().nose();
        final Vec3 way = around.flange().way();
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("case", around.held());
        named.put("propeller shaft", around.flange().at());
        final Mesh form = shapes.joined(List.of(
                new Lathed(in.nose(0), way, List.of(new Spot(small, 0.3), new Spot(small, size().small()),
                        new Spot(big, size().big()), new Spot(big, 0.3)), shapes.round()).mesh(),
                shapes.drum(in.nose(big - 0.1), in.nose(end - 0.1), size().bar()),
                bearing(around.back() + 0.1), bearing(around.neck() - BEARING - 0.2),
                shapes.drum(in.nose(end - GearCase.FLANGE), in.nose(end), FLANGED * in.big())));
        return STEEL.part(in.called() + PINION, Group.DRIVELINE, false, named, form).as(new DriveParts.Pinion());
    }

    private Mesh bearing(final double from) {
        final Vec3 a = in.nose(from);
        final Vec3 b = in.nose(from + BEARING);
        return new Sleeve(a.plus(b).times(0.5), b.minus(a), BEARING, around().seat() - 0.1, size().bar(),
                shapes.round()).mesh();
    }

    /** The crown wheel with all that turns with it. */
    public Part crown() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("middle", in.middle());
        for (final int side : List.of(1, -1)) {
            named.put(shaft(side), in.middle().plus(ACROSS.times(side * in.inner())));
        }
        final double big = in.big();
        final double faced = size().small() + OFF;
        final double cage = CAGE * big;
        final double wide = SIDE * big;
        final Vec3 pin = UP.times(cage - 0.8);
        final List<Mesh> made = new ArrayList<>(List.of(
                turned(ACROSS.times(in.hand()), new Spot(faced, size().face()),
                        new Spot(size().big() + OFF, size().crown()), new Spot(THICK * big, size().crown()),
                        new Spot(THICK * big, cage), new Spot(faced, cage)),
                turned(ACROSS, new Spot(-wide, cage - SHELL), new Spot(-wide, cage), new Spot(wide, cage),
                        new Spot(wide, cage - SHELL)),
                shapes.drum(in.middle().minus(pin), in.middle().plus(pin), 1.1)));
        for (final int side : List.of(1, -1)) {
            made.addAll(sharing(side, cage, wide));
        }
        return STEEL.part(in.called() + CROWN, Group.DRIVELINE, false, named, shapes.joined(made))
                .as(new DriveParts.CrownWheel());
    }

    /** The cage's end on one side with its journal, the gear on that side's shaft, and one of the two between. */
    private List<Mesh> sharing(final int side, final double cage, final double wide) {
        final double big = in.big();
        final Vec3 out = ACROSS.times(side);
        final double hole = in.round() + 0.06;
        final double journal = in.housing().side() - GearCase.WALL - JOURNAL;
        return List.of(turned(out, new Spot(wide - 0.6, hole), new Spot(wide - 0.6, cage - 0.5),
                        new Spot(wide, cage - 0.5), new Spot(wide, 3 * big), new Spot(journal, 3 * big),
                        new Spot(journal, hole)),
                turned(out, new Spot(1.6 * big, hole), new Spot(1.6 * big, 2.5 * big), new Spot(3 * big, 4.7 * big),
                        new Spot(4 * big, 4.7 * big), new Spot(5.4 * big, 3 * big), new Spot(5.4 * big, hole)),
                turned(UP.times(side), new Spot(2.6 * big, 1.1), new Spot(2.6 * big, 1.5 * big),
                        new Spot(4.7 * big, 2.75 * big), new Spot(5.1 * big, 2.2 * big), new Spot(5.1 * big, 1.1)));
    }

    /** How the {@code pinion} and the {@code crown} wheel are held in their {@code axle}. */
    public List<Connection> joined(final Part axle, final Part pinion, final Part crown) {
        return List.of(new Connection(pinion.name(), axle, HELD, pinion, "case", Joining.HINGE),
                new Connection(crown.name(), axle, MIDDLE, crown, "middle", Joining.HINGE));
    }

    /** Both as they turn with the propeller {@code shaft}, the axle standing. */
    public List<Spinning> turning(final String shaft) {
        return List.of(new Spinning(in.called() + PINION, new Hinge(in.nose(0), around().flange().way()), shaft,
                -in.hand()), new Spinning(in.called() + CROWN, new Hinge(in.middle(), ACROSS), shaft,
                1 / size().ratio()));
    }

    /** What the crown wheel calls where a shaft goes into it, on the right or the left. */
    public String shaft(final int side) {
        return side > 0 ? "shaft, right" : "shaft, left";
    }

    private Mesh turned(final Vec3 way, final Spot... outline) {
        return new Lathed(in.middle(), way, List.of(outline), shapes.round()).mesh();
    }
}
