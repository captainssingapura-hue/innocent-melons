package melons.innocent.ropeways.walk;

import com.example.fxsuite.vulkan.form.Block;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.form.Tube;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import com.example.fxsuite.vulkan.space.Turned;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.glm.core.Assembly;
import melons.innocent.glm.core.Platform;
import melons.innocent.grounds.walk.Standing;
import melons.innocent.ropeways.carriers.GreatWheel;
import melons.innocent.ropeways.carriers.LineTower;
import melons.innocent.ropeways.machine.Line;
import melons.innocent.ropeways.machine.Ropeway;

import java.util.ArrayList;
import java.util.List;

/**
 * What of a ropeway stands still: the rope round its loop, every tower and the great wheel at each end, each put
 * together of its parts as the carriers are and all merged into one mesh. All in the frame of its lower end, so the
 * numbers stay small on a land kilometres across.
 *
 * @param ropeway the ropeway
 * @param heading a frame turned as the line goes from its lower end, wherever it is
 */
record LineFormed(Ropeway ropeway, Frame heading) {

    private static final double ROPE = 2.6;
    private static final double SHAFT = 45;
    private static final double ARM = 30;

    private Vec3 from(final Spot spot) {
        final Spot lower = ropeway.lower();
        return new Vec3(spot.across() - lower.across(), spot.up() - lower.up(), spot.along() - lower.along());
    }

    private Spot aside(final double far, final double side, final double up) {
        final Line line = ropeway.line();
        final Spot goes = line.goes();
        final Spot ground = line.ground(far);
        return new Spot(ground.across() + goes.along() * side, up, ground.along() - goes.across() * side);
    }

    /** The rope: a thin round bar from each spot of its loop to the next, and back to the first. */
    Mesh rope() {
        final List<Spot> course = ropeway.course().course();
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        for (int at = 0; at < course.size(); at++) {
            final Vec3 one = from(course.get(at));
            final Vec3 next = from(course.get((at + 1) % course.size()));
            if (next.minus(one).length() > 1) {
                new Tube(one, next, ROPE, 5).formed(forming);
            }
        }
        return forming.formed();
    }

    /** Where each tower's shaft stands, as a box in the world: what is in anybody's way. */
    List<Bounds> shafts() {
        final Line line = ropeway.line();
        final List<Bounds> all = new ArrayList<>();
        for (final Line.Tower tower : line.towers()) {
            final Spot foot = line.ground(tower.far());
            all.add(new Bounds(new Spot(foot.across() - SHAFT, foot.up() - 100, foot.along() - SHAFT), new Spot(
                    foot.across() + SHAFT, foot.up() + tower.high(), foot.along() + SHAFT)));
        }
        return all;
    }

    /** One thing put together of parts, as one mesh in its own frame. */
    private Mesh built(final Platform platform) {
        final List<Merged.Placed> parts = new ArrayList<>();
        new Assembly(platform).assembled().placed().forEach((part, at) -> parts.add(new Merged.Placed(part.shape()
                .form(), new Mat4(at))));
        return new Merged(parts).mesh();
    }

    /** {@code own}, a spot of a thing's own frame that stands at {@code at} facing as the line goes. */
    private Mat4 stood(final Spot at, final boolean turnedBack) {
        final Spot lower = ropeway.lower();
        final Frame frame = new Frame(new Spot(at.across() - lower.across(), at.up() - lower.up(), at.along()
                - lower.along()), heading.turned());
        final Mat4 placed = new Standing(frame).matrix();
        return turnedBack ? placed.times(new Turned(new Vec3(0, 1, 0), 180).matrix()) : placed;
    }

    /** The towers and the two great wheels, each put together of its parts and stood where it is. */
    Mesh steel() {
        final Line line = ropeway.line();
        final List<Merged.Placed> all = new ArrayList<>();
        for (final Line.Tower tower : line.towers()) {
            all.add(new Merged.Placed(built(new LineTower(Math.max(200, tower.high()), ropeway.lift().gauge())
                    .platform()), stood(line.ground(tower.far()), false)));
        }
        final double rope = ropeway.lift().rope();
        final Spot low = ropeway.lower();
        final Spot high = ropeway.upper();
        all.add(new Merged.Placed(built(new GreatWheel(ropeway.lift().gauge(), true).platform()), stood(new Spot(
                low.across(), low.up() + rope, low.along()), false)));
        all.add(new Merged.Placed(built(new GreatWheel(ropeway.lift().gauge(), false).platform()), stood(new Spot(
                high.across(), high.up() + rope, high.along()), true)));
        return new Merged(all).mesh();
    }
}
