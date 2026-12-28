package melons.innocent.ropeways.machine;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Tube;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Platform;
import melons.innocent.ropeways.carriers.GreatWheel;
import melons.innocent.ropeways.carriers.LineTower;

import java.util.ArrayList;
import java.util.List;

/**
 * What of a ropeway stands still, being drawn: a tower and a great wheel, each put together of its parts as the
 * carriers are and in its own frame, and the rope round its loop.
 *
 * @param gauge how far apart the rope's two sides are
 */
record Drawn(double gauge) {

    /** How thick the rope is, from its middle, and into how many sides it is cut. */
    private static final double ROPE = 2.6;
    private static final int SIDES = 5;
    /** How tall a tower is drawn, at the least. */
    private static final double LEAST = 200;

    /** A tower that holds the rope so {@code high} over its foot, which is at the origin, the line running ahead. */
    Meshed tower(final double high) {
        return built(new LineTower(Math.max(LEAST, high), gauge).platform());
    }

    /** A great wheel, its hub at the origin at the rope's height, the line leaving ahead. */
    Meshed wheel(final boolean drives) {
        return built(new GreatWheel(gauge, drives).platform());
    }

    private Meshed built(final Platform platform) {
        final List<Merged.Placed> parts = new ArrayList<>();
        new Assembly(platform).assembled().placed().forEach((part, at) -> parts.add(new Merged.Placed(part.shape()
                .form(), new Mat4(at))));
        return new Meshed(new Merged(parts).mesh());
    }

    /**
     * The rope: a thin round bar from each spot of its {@code loop} to the next, and back to the first. In the frame of
     * the line's lower end, so that the numbers stay small on a land kilometres across.
     */
    Meshed rope(final Ends ends, final Loop loop) {
        final List<Spot> course = loop.course().course();
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        for (int at = 0; at < course.size(); at++) {
            final Vec3 one = from(ends.lower(), course.get(at));
            final Vec3 next = from(ends.lower(), course.get((at + 1) % course.size()));
            if (next.minus(one).length() > 1) {
                new Tube(one, next, ROPE, SIDES).formed(forming);
            }
        }
        return new Meshed(forming.formed());
    }

    private Vec3 from(final Spot lower, final Spot spot) {
        return new Vec3(spot.across() - lower.across(), spot.up() - lower.up(), spot.along() - lower.along());
    }
}
