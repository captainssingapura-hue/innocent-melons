package melons.innocent.rack.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.rack.existences.RackParts;
import melons.innocent.rack.spec.Hold;
import melons.innocent.rack.spec.Stand;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One of the rack's stands, on the right, holding what it is there to hold: its column with a clamp round its top, the
 * riser up out of it and the jaw on that, round a rail's bottom or, where there is no rail, flat.
 *
 * @param name   what it is called: "front stand"
 * @param stand  its figures
 * @param hold   what it holds
 * @param at     the middle of its saddle's top
 * @param ground how high the vehicle's own ground is over the floor
 */
record StandParts(String name, Stand stand, Hold hold, Vec3 at, double ground) {

    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final int ROUND = 32;
    private static final double LOOSE = 0.05;
    /** Its foot; the clamp at the column's top, how far out, how high, and its screw. */
    private static final double FOOT = 3;
    private static final double FOOT_THICK = 2;
    private static final double CLAMP = 1.6;
    private static final double CLAMP_HIGH = 6;
    private static final double SCREW = 0.9;
    private static final double SCREW_OUT = 5;
    /** The room between a rail and each of the jaw's cheeks, and how wide a flat jaw is. */
    private static final double PLAY = 0.1;
    private static final double PAD = 10;

    /** How it is joined, up from {@code saddle}. */
    List<Connection> joined(final Part saddle) {
        final Part column = column();
        final Part riser = riser();
        return List.of(new Connection(column.name() + " on its saddle", saddle, "top", column, "foot", Joining.BOLTED),
                new Connection(riser.name() + " in its column", column, "foot", riser, "foot", Joining.SLIDING),
                new Connection(name + " jaw on its riser", riser, "top", jaw(), "under", Joining.WELDED));
    }

    /** Which of its parts are let down when it lets go. */
    List<String> moving() {
        return List.of(name + " riser", name + " jaw");
    }

    private Part column() {
        final Shapes shapes = new Shapes(ROUND);
        final double top = stand.column(ground - at.y() + stand.saddle().thick());
        final double bore = stand.round() - stand.wall();
        final Vec3 screw = up(top - CLAMP_HIGH / 2);
        final double out = stand.round() + CLAMP;
        return made(name + " column", points(at, up(top)), shapes.joined(List.of(
                new Sleeve(up(FOOT_THICK / 2), UP, FOOT_THICK, stand.round() + FOOT, bore, ROUND).mesh(),
                new Sleeve(up((FOOT_THICK + top) / 2), UP, top - FOOT_THICK, stand.round(), bore, ROUND).mesh(),
                new Sleeve(screw, UP, CLAMP_HIGH, out, stand.round(), ROUND).mesh(),
                shapes.drum(screw.plus(new Vec3(0, 0, out)), screw.plus(new Vec3(0, 0, out + SCREW_OUT)), SCREW))),
                false).as(new RackParts.Column());
    }

    private Part riser() {
        final double top = jawUnder() - at.y();
        final double round = stand.round() - stand.wall() - LOOSE;
        return made(name + " riser", points(at, up(top)), new Sleeve(up(top - stand.riser() / 2), UP, stand.riser(),
                round, round - stand.wall(), ROUND).mesh(), true).as(new RackParts.Riser());
    }

    private Part jaw() {
        final Vec3 under = up(jawUnder() - at.y());
        final List<Mesh> made = new ArrayList<>();
        final double inside = hold.wide() / 2 + PLAY;
        final double floor = Stand.FLOOR;
        final double high = floor + Stand.CHEEK_HIGH;
        final double outside = inside + Stand.CHEEK;
        final List<Spot> section = hold.wide() > 0
                ? List.of(new Spot(-outside, 0), new Spot(outside, 0), new Spot(outside, high), new Spot(inside, high),
                        new Spot(inside, floor), new Spot(-inside, floor), new Spot(-inside, high),
                        new Spot(-outside, high))
                : List.of(new Spot(-PAD / 2, 0), new Spot(PAD / 2, 0), new Spot(PAD / 2, floor),
                        new Spot(-PAD / 2, floor));
        made.add(new Plate(section, List.of(), under, new Vec3(1, 0, 0), UP, Stand.LONG).mesh());
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("under", under);
        named.put("held", under.plus(UP.times(floor)));
        return made(name + " jaw", named, new Shapes(ROUND).joined(made), false).as(new RackParts.Jaw());
    }

    /** How high the jaw's underside is over the floor, holding. */
    private double jawUnder() {
        return ground + hold.up() - Stand.FLOOR;
    }

    private Part made(final String called, final Map<String, Vec3> points, final Mesh form, final boolean bare) {
        return new Making(new Made(Material.STEEL, bare)).part(called, Group.RACK, true, points, form);
    }

    private Map<String, Vec3> points(final Vec3 foot, final Vec3 top) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("foot", foot);
        named.put("top", top);
        return named;
    }

    private Vec3 up(final double by) {
        return at.plus(UP.times(by));
    }
}
