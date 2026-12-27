package melons.innocent.rack.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.travel.Hinge;
import melons.innocent.extended.travel.Spinning;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.rack.existences.RackParts;
import melons.innocent.rack.spec.Belt;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What runs under a tyre on one of the rack's posts, on the right: a frame on the pan, a drum in it at each end, a belt
 * round both, and a motor on the end of the one behind, outside. The road the vehicle would have gone goes back under
 * it.
 *
 * @param post what its post is called: "front post"
 * @param belt its figures
 * @param at   the middle of the pan's top
 */
record BeltParts(String post, Belt belt, Vec3 at) {

    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final int ROUND = 32;
    private static final int HEXAGON = 6;
    private static final double GAP = 0.03;
    /** A drum: how thick its shell is; the holes in its ends; its shaft, and what is on that beside the frame. */
    private static final double SHELL = 0.6;
    private static final double END = 0.8;
    private static final double SHAFT = 1.4;
    private static final double COLLAR = 2.3;
    private static final double COLLAR_LONG = 1.2;
    /** The frame's sides: how far past the drums' middles they reach; the plate under the belt, how thick. */
    private static final double PAST = 3.2;
    private static final double PLATE = 1.4;
    /** The motor: how far round, how long; its foot's bracket. */
    private static final double MOTOR = 5;
    private static final double MOTOR_LONG = 13;
    private static final double FLANGE = 0.8;

    /** What its parts are called. */
    List<String> named() {
        return List.of(post + " belt frame", drum(true), drum(false), post + " belt", post + " belt motor");
    }

    private String drum(final boolean ahead) {
        return post + (ahead ? " drum, ahead" : " drum, behind");
    }

    /** How it is joined on {@code pan}. */
    List<Connection> joined(final Part pan) {
        final Part frame = frame();
        final Part ahead = turned(true);
        final Part behind = turned(false);
        return List.of(new Connection(frame.name() + " on its pan", pan, "top", frame, "under", Joining.BOLTED),
                new Connection(ahead.name(), frame, "ahead", ahead, "middle", Joining.HINGE),
                new Connection(behind.name(), frame, "behind", behind, "middle", Joining.HINGE),
                new Connection(post + " belt on its drums", ahead, "middle", band(), "ahead", Joining.SEATED),
                new Connection(post + " belt motor on its frame", frame, "motor", motor(), "frame", Joining.BOLTED));
    }

    /** Its drums, both sides, going round as the belt on them runs: the belt's top backward for a wheel going ahead. */
    List<Spinning> spinning(final String axle) {
        final List<Spinning> all = new ArrayList<>();
        for (final boolean ahead : new boolean[] {true, false}) {
            final Vec3 on = middle(ahead);
            all.add(new Spinning("right " + drum(ahead), new Hinge(on, ACROSS), "right " + axle + " belt", -1));
            all.add(new Spinning("left " + drum(ahead), new Hinge(new Vec3(-on.x(), on.y(), on.z()), ACROSS),
                    "left " + axle + " belt", -1));
        }
        return all;
    }

    private Vec3 middle(final boolean ahead) {
        return at.plus(new Vec3(0, Belt.OVER + belt.thick() + belt.drum(), (ahead ? 1 : -1) * belt.between() / 2));
    }

    private double side() {
        return belt.wide() / 2 + Belt.BESIDE + Belt.SIDE / 2;
    }

    private Part frame() {
        final double axle = middle(true).y() - at.y();
        final double long2 = belt.between() / 2;
        final double top = axle + belt.drum() - GAP;
        final Outlines outlines = new Outlines(ROUND);
        final List<Spot> outline = List.of(new Spot(-long2 - PAST, 0), new Spot(long2 + PAST, 0),
                new Spot(long2 + PAST, axle + PAST - 1), new Spot(long2 + PAST - 1, axle + PAST),
                new Spot(-long2 - PAST + 1, axle + PAST), new Spot(-long2 - PAST, axle + PAST - 1));
        final List<List<Spot>> bores = List.of(outlines.circle(new Spot(long2, axle), SHAFT + GAP),
                outlines.circle(new Spot(-long2, axle), SHAFT + GAP));
        final List<Mesh> made = new ArrayList<>();
        for (final int way : List.of(1, -1)) {
            made.add(new Plate(outline, bores, at.plus(ACROSS.times(way * side())), new Vec3(0, 0, 1), UP, Belt.SIDE)
                    .mesh());
        }
        // close under the belt, from side to side, and what holds that up between the belt's two runs
        final double flat = belt.between() - 2 * belt.drum() - 1;
        made.add(new Shapes(4).box(at.plus(UP.times(top - PLATE / 2)), 2 * side() - Belt.SIDE + 0.1, PLATE, flat));
        for (final int way : List.of(1, -1)) {
            made.add(new Shapes(4).box(at.plus(new Vec3(way * (side() - Belt.SIDE / 2 - 0.25), (axle + top) / 2 - 1,
                    0)), 0.6, top - axle, flat));
        }
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("under", at);
        named.put("ahead", middle(true));
        named.put("behind", middle(false));
        named.put("motor", middle(false).plus(ACROSS.times(side() + Belt.SIDE / 2)));
        return steel(false).part(post + " belt frame", Group.RACK, true, named, new Shapes(ROUND).joined(made))
                .as(new RackParts.BeltFrame());
    }

    /** A drum: a shell, two ends with holes in them, and its shaft out through the frame's sides to a collar each. */
    private Part turned(final boolean ahead) {
        final Vec3 on = middle(ahead);
        final double half = belt.wide() / 2;
        final double out = side() + Belt.SIDE / 2 + GAP;
        final Shapes shapes = new Shapes(ROUND);
        final Outlines outlines = new Outlines(ROUND);
        final List<Mesh> made = new ArrayList<>(List.of(new Sleeve(on, ACROSS, belt.wide(), belt.drum() - GAP,
                belt.drum() - SHELL, ROUND).mesh(), shapes.drum(on.minus(ACROSS.times(out + COLLAR_LONG)),
                on.plus(ACROSS.times(out + COLLAR_LONG)), SHAFT)));
        final List<List<Spot>> holes = new ArrayList<>(List.of(outlines.circle(new Spot(0, 0), SHAFT)));
        final double away = (belt.drum() - SHELL + SHAFT) / 2;
        for (int k = 0; k < HEXAGON; k++) {
            final double turn = 2 * Math.PI * k / HEXAGON;
            holes.add(outlines.circle(new Spot(away * Math.cos(turn), away * Math.sin(turn)), 0.9));
        }
        for (final int way : List.of(1, -1)) {
            made.add(new Plate(outlines.circle(new Spot(0, 0), belt.drum() - SHELL + 0.05), holes,
                    on.plus(ACROSS.times(way * (half - END / 2))), new Vec3(0, 0, 1), UP, END).mesh());
            made.add(new Shapes(HEXAGON).drum(on.plus(ACROSS.times(way * out)),
                    on.plus(ACROSS.times(way * (out + COLLAR_LONG))), COLLAR));
        }
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("middle", on);
        return steel(true).part(drum(ahead), Group.RACK, true, named, shapes.joined(made)).as(new RackParts.Drum());
    }

    private Part band() {
        final Vec3 on = middle(true).minus(new Vec3(0, 0, belt.between() / 2));
        final double tall = 2 * (belt.drum() + belt.thick());
        final Outlines outlines = new Outlines(2 * ROUND);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("ahead", middle(true));
        named.put("tyre", at.plus(UP.times(belt.high())));
        return steel(true).part(post + " belt", Group.RACK, true, named, new Plate(
                outlines.slot(new Spot(0, 0), belt.length(), tall), List.of(outlines.slot(new Spot(0, 0),
                belt.length() - 2 * belt.thick(), tall - 2 * belt.thick())), on, new Vec3(0, 0, 1), UP, belt.wide())
                .mesh()).as(new RackParts.RoadBelt());
    }

    /** The motor, a flange round the drum's collar and its body beyond. */
    private Part motor() {
        final Vec3 from = middle(false).plus(ACROSS.times(side() + Belt.SIDE / 2));
        final double past = COLLAR_LONG + 3 * GAP;
        final Vec3 body = from.plus(ACROSS.times(past));
        final Shapes shapes = new Shapes(ROUND);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("frame", from);
        return new Making(new Made(Material.ALUMINIUM, false)).part(post + " belt motor", Group.RACK, true, named,
                shapes.joined(List.of(new Sleeve(from.plus(ACROSS.times(past / 2)), ACROSS, past, MOTOR - 0.6,
                        COLLAR + 0.4, ROUND).mesh(), shapes.drum(body, body.plus(ACROSS.times(FLANGE)), MOTOR),
                        shapes.drum(body.plus(ACROSS.times(FLANGE)), body.plus(ACROSS.times(MOTOR_LONG)), MOTOR - 0.6),
                        shapes.drum(body.plus(ACROSS.times(MOTOR_LONG)), body.plus(ACROSS.times(MOTOR_LONG + 1)),
                                MOTOR - 1.6)))).as(new RackParts.BeltMotor());
    }

    private Making steel(final boolean bare) {
        return new Making(new Made(Material.STEEL, bare));
    }
}
