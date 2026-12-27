package melons.innocent.extended.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.extended.rear.Flange;
import melons.innocent.parts.core.Group;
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
 * An independent front axle's differential, off to the left beside the engine's line, in the way of nothing over it:
 * its case round the crown wheel, a tube from it across to the right, so both half shafts are as long, and its nose
 * behind round the pinion, with the flange the front propeller shaft is bolted to. Hung by three eyes, two on arms
 * from the case and the tube and one over the nose. What turns in it is not drawn. Every size chosen, about a light
 * pickup's.
 *
 * @param middle the middle of the axle's line in it, on the vehicle's middle
 * @param pinion how far to the right of that its pinion's line is; to the left less than nought
 * @param tipped how far its nose is tipped up behind, in degrees
 * @param eyes   the middles of its eyes, by name: left, right and rear
 * @param shapes what it is shaped with
 */
public record FrontDifferential(Vec3 middle, double pinion, double tipped, Map<String, Vec3> eyes, Shapes shapes) {

    /** What it is called. */
    public static final String NAME = "front differential";
    private static final Making CAST = new Making(new Made(Material.ALUMINIUM, true));
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    /** How far out each half shaft goes in; the case, from where to where to the right of the pinion, and how round. */
    private static final double SIDE = 29;
    private static final double CASE_FROM = -4.5;
    private static final double CASE_TO = 12.5;
    private static final double CASE = 10;
    private static final double TUBE = 3.5;
    /** How high its pinion's line is over the axle's, there, and how far behind it its flange is. */
    private static final double OVER = 1.6;
    private static final double NOSE = 31;
    /** The eyes: how long, how round, and their bore. */
    private static final double EYE_LONG = 4.4;
    private static final double EYE = 1.85;
    private static final double BORE = 0.75;

    /** What the front propeller shaft is bolted to. */
    public Flange flange() {
        return new Flange(nose(NOSE), nose(NOSE).minus(nose(0)).unit());
    }

    /** Where a half shaft goes into it, on the right. */
    public Vec3 side() {
        return middle.plus(ACROSS.times(SIDE));
    }

    /** It. */
    public Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>(eyes);
        named.put("side, right", side());
        named.put("side, left", middle.minus(ACROSS.times(SIDE)));
        named.put("propeller shaft", flange().at());
        return CAST.part(NAME, Group.DRIVELINE, false, named, form()).as(new DriveParts.Differential());
    }

    private Mesh form() {
        final double from = pinion + CASE_FROM;
        final double to = pinion + CASE_TO;
        final List<Mesh> made = new ArrayList<>(List.of(across(from, to, CASE), across(to - 5, to - 3.6, CASE + 0.6),
                across(from - 1.2, from + 0.1, 7), across(-SIDE, from, 4.3), across(to - 0.1, to + 5, 6.4),
                across(to + 4.9, SIDE - 3.9, TUBE), across(SIDE - 4, SIDE, 4.3),
                shapes.drum(nose(6), nose(11), 5), shapes.drum(nose(10.9), nose(NOSE - 2.4), 2.9),
                shapes.drum(nose(NOSE - 2.5), nose(NOSE), 4.3)));
        eyes.forEach((name, eye) -> {
            made.add(new Sleeve(eye, ACROSS, EYE_LONG, EYE, BORE, 24).mesh());
            made.add(arm(name, eye));
        });
        return shapes.joined(made);
    }

    /** What holds an eye: from the axle's line under it, or up from the nose. */
    private Mesh arm(final String name, final Vec3 eye) {
        final Vec3 from = "rear".equals(name) ? nose(middle.z() - eye.z()) : new Vec3(eye.x(), middle.y(), middle.z());
        final Vec3 way = eye.minus(from).unit();
        return shapes.drum(from.plus(way.times(2)), eye.minus(way.times(EYE - 0.4)), 1.6);
    }

    private Mesh across(final double from, final double to, final double round) {
        return shapes.drum(middle.plus(ACROSS.times(from)), middle.plus(ACROSS.times(to)), round);
    }

    /** The place {@code behind} the axle on its pinion's line. */
    private Vec3 nose(final double behind) {
        final double up = Math.toRadians(tipped);
        return middle.plus(new Vec3(pinion, OVER + behind * Math.sin(up), -behind * Math.cos(up)));
    }
}
