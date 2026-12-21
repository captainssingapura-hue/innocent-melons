package melons.innocent.demos.roads.ride;

import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.V3;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.flight.Chasing;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.glm.rider.Ride;

import java.util.Optional;

/**
 * The rider in the saddle, as the cameras follow it: its head, which the camera behind looks at, and its own eyes,
 * which the view from the saddle is taken from; both as the rider is drawn at a moment, seated as it sits at the
 * bars' present turn and carried with the motorcycle, leaned as it leans. Where nobody is seated yet, or the
 * motorcycle is ridden bare, they are where a seated rider's would be: over the machine's middle, as high.
 *
 * <p>The view from the saddle leans with the motorcycle by only a share of its lean, {@code -Dride.eyes.lean=} (0.4
 * unless said): a rider keeps its head nearer level than its machine.
 *
 * @param placing where the motorcycle is drawn
 * @param aboard  the rider on board
 * @param leaning how much of the motorcycle's lean the view from the saddle takes
 */
record Saddle(Placing placing, Aboard aboard, double leaning) {

    /** How high over the ground a seated rider's head and eyes are, where none is seated to say. */
    private static final double HEAD = 150;
    private static final double EYES = 145;
    /** Where the eyes are in the head's own frame: before it and a little up from where it turns. */
    private static final V3 OWN_EYES = new V3(0, 7, 8);
    /** How far further down the view from the saddle looks than a walker's, over the bars and the instruments. */
    private static final double OVER_THE_BARS = 16;

    /** As {@code -Dride.eyes.lean=} says. */
    Saddle(final Placing placing, final Aboard aboard) {
        this(placing, aboard, Double.parseDouble(System.getProperty("ride.eyes.lean", "0.4")));
    }

    /** Where the rider's head is, the motorcycle as {@code it} has it. */
    Vec3 head(final Shown it) {
        return seated(it).map(ride -> placed(ride, ride.rig().frame(Part.HEAD).at()))
                .orElse(it.at().plus(new Vec3(0, HEAD, 0)));
    }

    /** Where the rider's eyes are, the motorcycle as {@code it} has it. */
    Vec3 eyes(final Shown it) {
        return seated(it).map(ride -> placed(ride, ride.rig().place(Part.HEAD, OWN_EYES)))
                .orElse(it.at().plus(new Vec3(0, EYES, 0)));
    }

    /**
     * The camera behind, {@code looked}, as the view from the saddle has it: looking a little further down than a
     * walker's own view, as a rider looks over the bars, and as far again up or down as the mouse tilts it.
     */
    Chasing over(final Chasing looked) {
        return new Chasing(looked.round(), looked.down() + OVER_THE_BARS, looked.distance());
    }

    /** {@code camera}, the view from the saddle, leaned with the motorcycle as {@code it} leans by its share. */
    Camera leaned(final Camera camera, final Shown it) {
        // leaning right, the head tips right: up turns toward the right about the way it looks
        final double turned = it.lean() * leaning;
        final Vec3 right = camera.right().times(Math.cos(turned)).minus(camera.up().times(Math.sin(turned)));
        final Vec3 up = camera.up().times(Math.cos(turned)).plus(camera.right().times(Math.sin(turned)));
        return new Camera(camera.eye(), right, up, camera.ahead(), camera.fieldOfView(), camera.near());
    }

    /** The rider as seated on the motorcycle {@code it}, whether drawn or not; none until it is sat. */
    private Optional<Ride> seated(final Shown it) {
        return aboard.seated(placing.carried(it), part -> placing.moved(part, it), it.bars());
    }

    /** {@code at}, in the seated body's frame, in the world. */
    private Vec3 placed(final Ride ride, final V3 at) {
        final Mat4 to = ride.leaned().times(ride.placed());
        return new Vec3(to.at(0, 0) * at.x() + to.at(0, 1) * at.y() + to.at(0, 2) * at.z() + to.at(0, 3),
                to.at(1, 0) * at.x() + to.at(1, 1) * at.y() + to.at(1, 2) * at.z() + to.at(1, 3),
                to.at(2, 0) * at.x() + to.at(2, 1) * at.y() + to.at(2, 2) * at.z() + to.at(2, 3));
    }
}
