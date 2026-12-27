package melons.innocent.frame.axles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.AxleParts;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Profiled;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A truck's front axle beam: an I forged whole, low and level between its springs and rising past them to a boss at
 * each end with the king pin through it; a pad on it under each spring, drilled for the bolts that clamp it, and behind
 * that the stud a damper's foot is on. And the king pins, held in it.
 *
 * @param points the axle's points
 * @param shapes what it is shaped with
 */
record SteerBeam(SteerPoints points, Shapes shapes) {

    /** What they are called. */
    static final String NAME = "front axle beam";
    static final String PIN = "front king pin";
    private static final Making MADE = new Making(new Made(Material.STEEL, false));
    private static final Vec3 OUT = new Vec3(1, 0, 0);
    private static final double GAP = 0.05;
    /** How far under its pads' tops its own top is; how far past its springs' middles it is level. */
    private static final double UNDER = 0.4;
    private static final double LEVEL = 9;
    /** How far in from its pins it ends, inside their bosses, and how much slimmer it is there. */
    private static final double SHORT = 4;
    private static final double SLIM = 0.8;
    /** The stud's arm: how thick and how wide; and the boss and the nut on the stud. */
    private static final double ARM = 2.5;
    private static final double WIDE = 5;
    private static final double BOSS = 2;
    private static final double NUT = 1.5;

    /** The beam. */
    Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("middle", points.at(0, middle(), 0));
        both(named, "king pin", points.pin());
        both(named, "pad", points.seat());
        both(named, "damper", points.damperFoot());
        return MADE.part(NAME, Group.LINKS, false, named, shapes.joined(meshes())).as(new AxleParts.AxleBeam());
    }

    /** It, its pads, its bosses and its dampers' studs, each a closed form. */
    List<Mesh> meshes() {
        final List<Mesh> made = new ArrayList<>(List.of(beam()));
        final KingPins pins = points.axle().pins();
        for (final int side : List.of(1, -1)) {
            final Vec3 pin = sided(points.pin(), side);
            made.add(new Sleeve(pin, sided(points.upright(), side), pins.high(), pins.boss(), pins.round() + GAP,
                    shapes.round()).mesh());
            made.add(pad(side));
            made.addAll(stud(side));
        }
        return made;
    }

    /** The king pin, from the top of the carrier's upper ear to the bottom of its lower. */
    Part pin() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("beam", points.pin());
        final KingPins pins = points.axle().pins();
        return new Making(new Made(Material.STEEL, true)).part(PIN, Group.CARRIERS, true, named, shapes.drum(
                points.pin(-pins.bottom() + GAP), points.pin(pins.top() - GAP), pins.round()))
                .as(new AxleParts.KingPin());
    }

    /** How far over the wheels' middles its own middle line is between its springs: less than nought. */
    private double middle() {
        return -points.axle().beam().drop() - UNDER - points.axle().beam().high() / 2;
    }

    private Mesh beam() {
        final double spring = points.seat().x() + LEVEL;
        final double end = points.pin().x() - SHORT;
        final double low = middle();
        final List<Vec3> right = List.of(points.at(spring - 2 * LEVEL, low, 0), points.at(spring, low, 0),
                points.at(spring + (end - spring) * 0.42, low * 0.62, 0),
                points.at(spring + (end - spring) * 0.76, low * 0.18, 0), points.at(end, 0, 0));
        final List<Vec3> line = new ArrayList<>();
        final List<List<Spot>> sections = new ArrayList<>();
        for (int k = right.size() - 1; k >= 0; k--) {
            line.add(points.mirrored(right.get(k)));
            sections.add(section(k < 2 ? 1 : 1 - (1 - SLIM) * (k - 1) / (right.size() - 2)));
        }
        for (int k = 0; k < right.size(); k++) {
            line.add(right.get(k));
            sections.add(sections.get(right.size() - 1 - k));
        }
        return new Profiled(new Course(line, 8), sections, new Vec3(0, 0, 1)).mesh();
    }

    private List<Spot> section(final double share) {
        final BeamSize beam = points.axle().beam();
        return new Outlines(shapes.round()).ibeam(beam.wide() * share, beam.high() * share, beam.web(),
                beam.flange());
    }

    /** The pad under a spring, a hole through it at each corner. */
    private Mesh pad(final int side) {
        final BeamSize beam = points.axle().beam();
        final Clamped clamps = new Clamped(points, shapes);
        final double half = beam.half();
        final List<List<Spot>> holes = new ArrayList<>();
        for (final int x : List.of(1, -1)) {
            for (final int z : List.of(1, -1)) {
                holes.add(new Outlines(shapes.round()).circle(new Spot(x * clamps.leg(), z * clamps.apart()),
                        clamps.wire() + GAP));
            }
        }
        return new Plate(List.of(new Spot(-half, -half), new Spot(half, -half), new Spot(half, half),
                new Spot(-half, half)), holes, sided(points.seat(), side).minus(new Vec3(0, beam.pad() / 2, 0)),
                OUT, new Vec3(0, 0, 1), beam.pad()).mesh();
    }

    /** An arm back and out from the pad with a stud out of it, for the damper's lower eye. */
    private List<Mesh> stud(final int side) {
        final Vec3 foot = points.damperFoot();
        final double eye = points.axle().damper().wide() / 2 + 0.3;
        final double in = foot.x() - eye;
        final double half = points.axle().beam().half();
        final double face = in - 1;
        final double beside = points.seat().x() + new Clamped(points, shapes).leg() - points.axle().held().nut() - 0.1;
        final double back = foot.z() - ARM;
        return List.of(shapes.box(sided(new Vec3(beside - WIDE / 2, points.seat().y() - ARM / 2, (back - half + 1) / 2),
                        side), WIDE, ARM - 0.2, -half + 1 - back),
                shapes.drum(sided(new Vec3(beside - 1, foot.y(), foot.z()), side),
                        sided(new Vec3(in, foot.y(), foot.z()), side), BOSS),
                shapes.drum(sided(new Vec3(face, foot.y(), foot.z()), side), sided(foot.plus(OUT.times(eye + NUT)),
                        side), points.axle().damper().bolt() - GAP),
                new Shapes(6).drum(sided(foot.plus(OUT.times(eye)), side), sided(foot.plus(OUT.times(eye + NUT - 0.2)),
                        side), 1.9));
    }

    private Vec3 sided(final Vec3 right, final int side) {
        return side > 0 ? right : points.mirrored(right);
    }

    private void both(final Map<String, Vec3> named, final String name, final Vec3 at) {
        named.put(name + ", right", at);
        named.put(name + ", left", points.mirrored(at));
    }
}
