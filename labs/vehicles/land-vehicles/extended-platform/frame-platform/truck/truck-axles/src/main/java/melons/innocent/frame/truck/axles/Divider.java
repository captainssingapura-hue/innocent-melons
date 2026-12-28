package melons.innocent.frame.truck.axles;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.frame.axles.AxleGears;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Lathed;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Spot;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Spinning;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What shares the propeller shaft's turning between a truck's two driven axles, on the first of them: the divider in
 * its case ahead, on the shaft the propeller shaft is bolted to; the two gears that take the first axle's half down to
 * its pinion, turning that backwards; and the shaft that takes the other half through, over the gears, to the second
 * axle. The divider's own gears are not drawn, nor any teeth.
 *
 * @param points the first axle's points
 * @param shapes what it is shaped with
 */
record Divider(TandemPoints points, Shapes shapes) {

    /** What its parts are called, after which axle's they are. */
    static final String NAME = "power divider";
    static final String UPPER = "upper drop gear";
    static final String LOWER = "lower drop gear";
    static final String THROUGH = "through shaft";
    private static final Making STEEL = new Making(new Made(Material.STEEL, true));
    private static final double GAP = 0.1;
    /** How long the gears are; how far round the shafts are, and the flanges on them, and how thick those are. */
    private static final double LONG = 5.4;
    private static final double SHAFT = 2.2;
    private static final double FLANGED = 7.5;
    private static final double THICK = 2.1;
    /** The cage of the divider's own gears. */
    private static final double CAGE = 6.6;

    /** The case it is in. */
    ThroughCase around() {
        return new ThroughCase(points.geared(), points.axle().through(), shapes);
    }

    /** Where the housing holds its parts. */
    Map<String, Vec3> held() {
        final Map<String, Vec3> held = new LinkedHashMap<>();
        held.put("divider", place(nose() + LONG + 1));
        held.put("through", place(around().behind()));
        return held;
    }

    /** What the propeller shaft is bolted to; and what the shaft to the second axle is. */
    Flange in() {
        return new Flange(place(around().ahead() + THICK), way());
    }

    Flange out() {
        return new Flange(place(around().behind() - THICK), way().times(-1));
    }

    /** How its parts are joined to the {@code axle} and its {@code pinion}. */
    List<Connection> joined(final Part axle, final Part pinion) {
        final Vec3 end = points.geared().nose(nose());
        final Part divider = made(NAME, new DriveParts.PowerDivider(), shapes.joined(List.of(
                shapes.drum(place(nose() + GAP), place(around().ahead() + GAP), SHAFT),
                shapes.drum(place(nose() + LONG + 0.2), place(nose() + LONG + 1.9), CAGE),
                shapes.drum(place(around().ahead() + GAP), in().at(), FLANGED))), "axle", held().get("divider"),
                "gear", place(nose() + LONG / 2), AxleGears.DRIVEN, in().at());
        final Part upper = made(UPPER, new DriveParts.DropGear(), gear(place(0)), "divider", place(nose() + LONG / 2),
                "teeth", place(nose()));
        final Part lower = made(LOWER, new DriveParts.DropGear(), gear(points.geared().nose(0)), "pinion", end,
                "teeth", end);
        final Part through = made(THROUGH, new DriveParts.ThroughShaft(), shapes.joined(List.of(
                shapes.drum(place(around().behind() - GAP), place(nose() - GAP), SHAFT),
                shapes.drum(out().at(), place(around().behind() - GAP), FLANGED))), "axle", held().get("through"),
                "flange", out().at());
        return List.of(new Connection(divider.name(), axle, "divider", divider, "axle", Joining.HINGE),
                new Connection(upper.name(), divider, "gear", upper, "divider", Joining.HINGE),
                new Connection(lower.name(), pinion, "propeller shaft", lower, "pinion", Joining.SPLINED),
                new Connection(through.name(), axle, "through", through, "axle", Joining.HINGE));
    }

    /** They as they turn with the propeller {@code shaft}, none slipping. */
    List<Spinning> turning(final String shaft) {
        final Hinge over = new Hinge(place(0), way());
        return List.of(new Spinning(points.called() + NAME, over, shaft, 1),
                new Spinning(points.called() + UPPER, over, shaft, 1),
                new Spinning(points.called() + LOWER, new Hinge(points.geared().nose(0), way()), shaft, -1),
                new Spinning(points.called() + THROUGH, over, shaft, 1));
    }

    /** A gear about the shaft past {@code from}, a hole through it for that. */
    private Mesh gear(final Vec3 from) {
        final double reach = (points.axle().housing().pinion() - points.axle().through()) / 2 - GAP;
        final double low = nose() + GAP;
        final double high = nose() + LONG;
        return new Lathed(from, way(), List.of(new Spot(low, SHAFT + 0.1), new Spot(high, SHAFT + 0.1),
                new Spot(high, SHAFT + 2), new Spot(high - 1.6, SHAFT + 2), new Spot(high - 1.6, reach - 1.8),
                new Spot(high, reach - 1.8), new Spot(high, reach), new Spot(low, reach), new Spot(low, reach - 1.8),
                new Spot(low + 1.6, reach - 1.8), new Spot(low + 1.6, SHAFT + 2), new Spot(low, SHAFT + 2)), 48)
                .mesh();
    }

    private Part made(final String name, final Leaf<?> kind, final Mesh form, final String at, final Vec3 where,
                      final String other, final Vec3 there) {
        return made(name, kind, form, at, where, other, there, other, there);
    }

    private Part made(final String name, final Leaf<?> kind, final Mesh form, final String at, final Vec3 where,
                      final String other, final Vec3 there, final String last, final Vec3 then) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(at, where);
        named.put(other, there);
        named.put(last, then);
        return STEEL.part(points.called() + name, Group.DRIVELINE, false, named, form).as(kind);
    }

    private double nose() {
        return points.axle().housing().nose();
    }

    /** The place {@code off} ahead on the line of the shaft through. */
    private Vec3 place(final double off) {
        return points.geared().at(off, points.axle().through(), 0);
    }

    private Vec3 way() {
        return place(1).minus(place(0)).unit();
    }
}
