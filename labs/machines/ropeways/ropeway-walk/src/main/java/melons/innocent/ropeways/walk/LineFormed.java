package melons.innocent.ropeways.walk;

import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.grounds.walk.Standing;
import melons.innocent.ropeways.machine.Ropeway;

import java.util.ArrayList;
import java.util.List;

/**
 * What of a ropeway stands still and is steel: every tower and the great wheel at each end, each as the ropeway has it
 * drawn, stood where it is and all merged into one mesh. In the frame of its lower end, so the numbers stay small on a
 * land kilometres across.
 *
 * @param ropeway the ropeway
 * @param heading a frame turned as the line goes from its lower end, wherever it is
 */
record LineFormed(Ropeway ropeway, Frame heading) {

    /** {@code own}, a spot of a thing's own frame that stands at {@code at} facing as the line goes. */
    private Mat4 stood(final Spot at, final boolean turnedBack) {
        final Spot lower = ropeway.lower();
        final Frame frame = new Frame(new Spot(at.across() - lower.across(), at.up() - lower.up(), at.along()
                - lower.along()), heading.turned());
        final Mat4 placed = new Standing(frame).matrix();
        return turnedBack ? placed.times(new Turned(new Vec3(0, 1, 0), 180).matrix()) : placed;
    }

    /** The towers and the two great wheels, each stood where it is. */
    Mesh steel() {
        final List<Merged.Placed> all = new ArrayList<>();
        for (int tower = 0; tower < ropeway.towers(); tower++) {
            all.add(new Merged.Placed(ropeway.drawn(tower), stood(ropeway.tower(tower).foot(), false)));
        }
        all.add(new Merged.Placed(ropeway.wheel(true), stood(hub(ropeway.lower()), false)));
        all.add(new Merged.Placed(ropeway.wheel(false), stood(hub(ropeway.upper()), true)));
        return new Merged(all).mesh();
    }

    /** The hub of a wheel whose middle on the ground is {@code ground}: at the rope's height. */
    private Spot hub(final Spot ground) {
        return new Spot(ground.across(), ground.up() + ropeway.lift().rope(), ground.along());
    }
}
