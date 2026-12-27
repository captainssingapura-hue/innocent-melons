package melons.innocent.extended.rear;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Shapes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * An independent rear axle's differential, hung in the subframe: its case round the crown wheel, a side bearing's
 * housing each side, a cover behind, and its nose ahead round the pinion, with the flange the propeller shaft is bolted
 * to. Held by one mount up through the tube cross member, over its nose, and two down through the pressed one, on lugs
 * from its cover. What turns in it is not drawn. Every size chosen, about a light pickup's.
 *
 * @param points   the rear axle's points
 * @param subframe the lines of the subframe it is in
 * @param shapes   what it is shaped with
 */
record Differential(FiveLinkPoints points, SubframeLines subframe, Shapes shapes) {

    private static final Making CAST = new Making(new Made(Material.IRON, true));
    private static final Vec3 ACROSS = new Vec3(1, 0, 0);
    private static final Vec3 UP = new Vec3(0, 1, 0);
    /** How high its middle is over the wheels', and how far under that the pinion is. */
    private static final double OVER = 2.5;
    private static final double PINION = 3.2;
    private static final double NOSE = 27;
    /** How far its nose is tipped up toward the gearbox, in degrees, so its shaft bends alike at both ends. */
    private static final double TIPPED = 3;
    /** How far out its sides are, where the half shafts go in. */
    private static final double SIDE = 14;
    /** How far a mount's bolt stands out past its sleeve; half as long as each sleeve is. */
    private static final double PAST = 0.8;
    private static final double FRONT_HALF = 4.55;
    private static final double REAR_HALF = 3.05;
    private static final double BOLT = 0.8;

    /** What the propeller shaft is bolted to. */
    Flange flange() {
        return new Flange(nose(NOSE), nose(NOSE).minus(nose(0)).unit());
    }

    /** Where a half shaft goes into it, on the right. */
    Vec3 side() {
        return points.at(SIDE, OVER, 0);
    }

    /** It. */
    Part part() {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("front mount", subframe.diffTube());
        named.put("rear mount, right", subframe.diffPlateAt());
        named.put("rear mount, left", mirrored(subframe.diffPlateAt()));
        named.put("side, right", side());
        named.put("side, left", mirrored(side()));
        named.put("propeller shaft", flange().at());
        return CAST.part(points.called() + "differential", Group.DRIVELINE, false, named, form())
                .as(new DriveParts.Differential());
    }

    private Mesh form() {
        final List<Mesh> made = new ArrayList<>();
        final Vec3 middle = points.at(0, OVER, 0);
        made.add(shapes.drum(middle.minus(ACROSS.times(7.5)), middle.plus(ACROSS.times(7.5)), 10.5));
        for (final int side : List.of(1, -1)) {
            made.add(shapes.drum(middle.plus(ACROSS.times(side * 7.4)), middle.plus(ACROSS.times(side * 10)), 7.5));
            made.add(shapes.drum(middle.plus(ACROSS.times(side * 9.9)), middle.plus(ACROSS.times(side * SIDE)), 4.4));
        }
        made.add(shapes.drum(points.at(0, OVER, -13), points.at(0, OVER, -8), 8.5));
        made.add(shapes.drum(nose(6), nose(14), 5.6));
        made.add(shapes.drum(nose(13.9), nose(24.5), 3.9));
        made.add(shapes.drum(nose(24.4), nose(NOSE), 4.3));
        made.addAll(mounts());
        return shapes.joined(made);
    }

    /** The place {@code along} ahead on its pinion's line, tipped about its middle. */
    private Vec3 nose(final double along) {
        final double tipped = Math.toRadians(TIPPED);
        return points.at(0, OVER - PINION * Math.cos(tipped) + along * Math.sin(tipped),
                PINION * Math.sin(tipped) + along * Math.cos(tipped));
    }

    /** What its three mounts' sleeves are met by, and the bolts through them. */
    private List<Mesh> mounts() {
        final List<Mesh> made = new ArrayList<>();
        final Vec3 tube = subframe.diffTube();
        made.add(shapes.drum(new Vec3(tube.x(), nose(22).y(), tube.z()), tube.minus(UP.times(FRONT_HALF)), 2.6));
        made.add(shapes.drum(tube.minus(UP.times(FRONT_HALF)), tube.plus(UP.times(FRONT_HALF + PAST)), BOLT));
        for (final int side : List.of(1, -1)) {
            final Vec3 plate = side > 0 ? subframe.diffPlateAt() : mirrored(subframe.diffPlateAt());
            final Vec3 lug = plate.plus(UP.times(REAR_HALF));
            made.add(shapes.drum(lug, lug.plus(UP.times(3.2)), 2.8));
            made.add(shapes.capsule(points.at(side * 6, OVER - 2, -11), lug.plus(UP.times(2.2)), 1.9));
            made.add(shapes.drum(plate.minus(UP.times(REAR_HALF + PAST)), lug, BOLT));
        }
        return made;
    }

    private Vec3 mirrored(final Vec3 p) {
        return new Vec3(-p.x(), p.y(), p.z());
    }
}
