package melons.innocent.frame.truck.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.axles.EyedDamper;
import melons.innocent.frame.axles.LeafTravel;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.moving.Moved;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Posture.Placed;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Where every part of a truck's front axle has got to, its wheels up or down and turned or not. How its springs twist
 * as it leans is not drawn.
 *
 * @param points the axle's points
 */
record SteerPosed(SteerPoints points) {

    private static final int ROUND = 24;
    private static final String RIGHT = "right ";
    private static final String LEFT = "left ";
    private static final List<String> TURNING = List.of("front wheel carrier", SteerKnuckle.TIE_ARM, "front hub",
            "front brake disc", "front brake caliper", SteerFront.CHAMBER, "front wheel", "front tyre");

    /**
     * The left wheel {@code left} up from where it stands, the right one {@code right}, the steering gear's arm swung
     * {@code steered} radians.
     */
    Posture at(final double left, final double right, final double steered) {
        final SteerTravel.Pose pose = new SteerTravel(points).at(left, right, steered);
        final Moved axle = pose.springs().axle();
        return turned(pose).with(side(pose.springs().right(), axle))
                .with(side(pose.springs().left(), axle.mirrored()).mirrored());
    }

    /** Where all but what is between the axle and the frame is, the axle being so. */
    Posture turned(final SteerTravel.Pose pose) {
        final Moved axle = pose.springs().axle();
        final Map<String, Placed> all = new LinkedHashMap<>();
        all.put(SteerBeam.NAME, new Placed(axle));
        for (final String side : List.of(RIGHT, LEFT)) {
            all.put(side + SteerBeam.PIN, new Placed(axle));
            all.put(side + Clamped.NAME, new Placed(axle));
            TURNING.forEach(name -> all.put(side + name, new Placed(side.equals(RIGHT) ? pose.right()
                    : pose.left())));
        }
        all.put(SteerKnuckle.ARM, new Placed(pose.left()));
        all.put(SteerGear.TIE, new Placed(pose.tie()));
        all.put(SteerGear.DRAG, new Placed(pose.drag()));
        all.put(SteerGear.PITMAN, new Placed(pose.pitman()));
        return new Posture(all);
    }

    /** What is between the axle and the frame, on the right. */
    private Posture side(final LeafTravel.Pose pose, final Moved axle) {
        final Shapes shapes = new Shapes(ROUND);
        final Map<String, Placed> all = new LinkedHashMap<>();
        all.put(RIGHT + SteerFront.SPRING, new Placed(points.spring().mesh(pose.spring())));
        all.put(RIGHT + SteerFront.SHACKLE, new Placed(pose.shackle()));
        final Clamped clamped = new Clamped(points, shapes);
        all.put(RIGHT + Clamped.STOP, new Placed(Optional.of(clamped.rubber(clamped.room(axle.of(clamped.post())))),
                axle));
        final Vec3 foot = axle.of(points.damperFoot());
        all.put(RIGHT + SteerFront.DAMPER, new Placed(Optional.of(new EyedDamper(foot, points.damperTop(),
                points.axle().damper(), shapes).part(SteerFront.DAMPER).form()), new Moved(p -> p.plus(foot))));
        return new Posture(all);
    }
}
