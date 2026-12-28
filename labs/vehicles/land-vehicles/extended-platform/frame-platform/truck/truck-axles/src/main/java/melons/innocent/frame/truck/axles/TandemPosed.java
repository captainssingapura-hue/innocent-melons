package melons.innocent.frame.truck.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.axles.AxleGears;
import melons.innocent.frame.axles.EyedDamper;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.moving.Moved;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Posture.Placed;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Where every part of one of a truck's driven rear axles has got to, its wheels up or down.
 *
 * @param points the axle's points
 */
record TandemPosed(TandemPoints points) {

    private static final String RIGHT = "right ";
    private static final String LEFT = "left ";
    private static final Shapes SHAPES = new Shapes(24);
    /** What is fast to the axle, in its middle and at each side. */
    private static final List<String> MIDDLE = List.of(BoxAxle.NAME, AxleGears.PINION, AxleGears.CROWN);
    private static final List<String> DIVIDED = List.of(Divider.NAME, Divider.UPPER, Divider.LOWER, Divider.THROUGH);
    private static final List<String> SIDES = List.of(TwinEnds.CALIPER, TwinEnds.CHAMBER, SeatClamps.NAME);

    /** The left wheels {@code left} up from where they stand, the right ones {@code right}. */
    Posture at(final double left, final double right) {
        final TandemTravel.Pose pose = new TandemTravel(points).at(left, right);
        final Map<String, Placed> all = new LinkedHashMap<>();
        final String called = points.called();
        MIDDLE.forEach(name -> all.put(called + name, new Placed(pose.axle())));
        if (points.first()) {
            DIVIDED.forEach(name -> all.put(called + name, new Placed(pose.axle())));
        }
        for (final String side : List.of(RIGHT, LEFT)) {
            SIDES.forEach(name -> all.put(side + called + name, new Placed(pose.axle())));
            TwinEnds.TURNING.forEach(name -> all.put(side + called + name, new Placed(pose.axle())));
        }
        all.put(called + CrossRod.NAME, new Placed(pose.rod()));
        return new Posture(all).with(side(pose.right(), pose.axle()))
                .with(side(pose.left().mirrored(), pose.axle().mirrored()).mirrored());
    }

    /** What is between the axle and the frame, on the right. */
    private Posture side(final Moved leaf, final Moved axle) {
        final Map<String, Placed> all = new LinkedHashMap<>();
        final String called = RIGHT + points.called();
        final Vec3 top = leaf.of(new TandemRear(points).top());
        all.put(called + TandemRear.LEAF, new Placed(leaf));
        all.put(called + TandemRear.PISTON, new Placed(leaf));
        all.put(called + TandemRear.BELLOWS, new Placed(points.axle().air().bellows(top, leaf, points.shelf())));
        final Vec3 foot = axle.of(points.damperFoot());
        all.put(called + TandemRear.DAMPER, new Placed(Optional.of(new EyedDamper(foot, points.damperTop(),
                points.axle().damper(), SHAPES).part(TandemRear.DAMPER).form()), new Moved(p -> p.plus(foot))));
        return new Posture(all);
    }

    /** The shaft from this, the first, to the {@code second}, each where it is. */
    Placed between(final TandemPoints second, final Moved here, final Moved there) {
        return between(second, here, there, 0);
    }

    /** The same, turned {@code turn} radians as a screw going from the one to the other is. */
    Placed between(final TandemPoints second, final Moved here, final Moved there, final double turn) {
        final TandemRear first = new TandemRear(points);
        final Flange back = new TandemRear(second).flange();
        final Flange now = new Flange(from(here, there.of(back.at())), from(here, there.turned(back.way()).plus(
                here.at())));
        return new Placed(Optional.of(first.between(new TandemRear(second)).mesh(now, turn)), here);
    }

    /** Where {@code p} is as seen from what has moved {@code here}. */
    private Vec3 from(final Moved here, final Vec3 p) {
        final Vec3 off = p.minus(here.at());
        return new Vec3(off.dot(here.right()), off.dot(here.up()), off.dot(here.ahead()));
    }
}
