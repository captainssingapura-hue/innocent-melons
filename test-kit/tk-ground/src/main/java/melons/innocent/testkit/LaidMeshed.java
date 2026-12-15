package melons.innocent.testkit;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.laid.Laid;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.sheet.Line;

import java.util.ArrayList;
import java.util.List;

/**
 * A solid laid along a line as a mesh, made from the solid's own answers and nothing else: its cross-section, the
 * two sides of its top meeting at its crown, its two sides and its underside, taken at places along its line near
 * enough together that a bend reads as round, joined place to place and closed at each end. So what is drawn is
 * the very shape that is walked on. Each face is flat and faces outward.
 *
 * @param laid the solid
 */
public record LaidMeshed(Laid laid) {

    /** How far apart the places along a straight line are, and how far a line may turn between two, in degrees. */
    private static final double APART = 2_000;
    private static final double TURNED = 4;

    /** The solid as a mesh, in its own frame. */
    public Mesh formed() {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        final Line line = laid.line();
        final double bends = Math.abs(line.bends(laid.from()));
        final double apart = bends == 0 ? APART : Math.min(APART, Math.toRadians(TURNED) / bends);
        final int parts = (int) Math.max(1, Math.ceil((laid.to() - laid.from()) / apart));
        final List<List<Vec3>> rings = new ArrayList<>();
        for (int part = 0; part <= parts; part++) {
            rings.add(ring(laid.from() + (laid.to() - laid.from()) * part / parts));
        }
        for (int part = 0; part < parts; part++) {
            final List<Vec3> here = rings.get(part);
            final List<Vec3> next = rings.get(part + 1);
            final Vec3 middle = middle(here).plus(middle(next)).times(0.5);
            for (int side = 0; side < here.size(); side++) {
                final int on = (side + 1) % here.size();
                faced(forming, List.of(here.get(side), here.get(on), next.get(on), next.get(side)), middle);
            }
        }
        faced(forming, rings.getFirst(), middle(rings.get(1)));
        faced(forming, rings.getLast(), middle(rings.get(parts - 1)));
        return forming.formed();
    }

    /** The solid's cross-section so far along its line: top left, crown, top right, bottom right, bottom left. */
    private List<Vec3> ring(final double far) {
        final double middle = (laid.left() + laid.right()) / 2;
        return List.of(at(far, laid.left(), laid.top(far, laid.left())), at(far, middle, laid.top(far, middle)),
                at(far, laid.right(), laid.top(far, laid.right())), at(far, laid.right(), laid.bottom(far)),
                at(far, laid.left(), laid.bottom(far)));
    }

    /** The spot so far along the line, so far aside of it, at a height. */
    private Vec3 at(final double far, final double aside, final double high) {
        final Spot on = laid.line().at(far);
        final double way = laid.line().heading(far);
        return new Vec3(on.across() + aside * Math.cos(way), high, on.along() - aside * Math.sin(way));
    }

    private Vec3 middle(final List<Vec3> ring) {
        Vec3 sum = new Vec3(0, 0, 0);
        for (final Vec3 corner : ring) {
            sum = sum.plus(corner);
        }
        return sum.times(1.0 / ring.size());
    }

    /** A flat face through {@code corners}, facing away from {@code inside}: a fan from its first corner. */
    private void faced(final Forming forming, final List<Vec3> corners, final Vec3 inside) {
        Vec3 facing = new Vec3(0, 0, 0);
        for (int corner = 1; corner + 1 < corners.size(); corner++) {
            facing = facing.plus(corners.get(corner).minus(corners.getFirst())
                    .cross(corners.get(corner + 1).minus(corners.getFirst())));
        }
        if (facing.length() == 0) {
            return;
        }
        final Vec3 out = facing.dot(middle(corners).minus(inside)) < 0 ? facing.unit().times(-1) : facing.unit();
        final List<Integer> points = corners.stream().map(corner -> forming.point(corner, out)).toList();
        for (int corner = 1; corner + 1 < points.size(); corner++) {
            forming.faced(points.getFirst(), points.get(corner), points.get(corner + 1));
        }
    }
}
