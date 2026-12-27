package melons.innocent.extended.travel;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.rear.FiveLinkPoints;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Moved;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * How an independent rear axle of five links moves, on its right: its wheel up and down. Each link keeps its length
 * between its bush on the subframe and where it meets the carrier; five lengths leave the carrier one way to go, so
 * where the wheel's height is said, everything else follows. The bushes' own give is left out. The left is its mirror.
 *
 * @param points the axle's points
 */
public record FiveLinkTravel(FiveLinkPoints points) {

    /**
     * How it stands.
     *
     * @param wheel  the carrier and all on it, the wheel too
     * @param links  each link, by what the subframe's clevis for it is called
     * @param damper how long the damper is, from its foot to its top
     * @param spring how long the spring is, from its seat to its top
     */
    public record Pose(Moved wheel, Map<String, Moved> links, double damper, double spring) {

        /** How far the wheel leans in at its top, in degrees. */
        public double leaned() {
            return Math.toDegrees(Math.asin(wheel.right().y()));
        }

        /** How far it is turned to the right, in degrees. */
        public double turned() {
            return Math.toDegrees(Math.atan2(-wheel.right().z(), wheel.right().x()));
        }
    }

    /** One link: its bush on the subframe, and where it meets the carrier. */
    private record Link(String name, Vec3 inner, Vec3 outer) {
    }

    /** With the wheel's middle {@code up} over where it stands. */
    public Pose at(final double up) {
        final List<Link> links = links();
        final double[] found = new Solved(q -> off(links, q, up)).from(new double[] {0, 0, 0, 0, up, 0});
        final Moved wheel = moved(found);
        final Map<String, Moved> all = new LinkedHashMap<>();
        links.forEach(l -> all.put(l.name(), new Tipped(l.inner(), l.outer(), wheel.of(l.outer())).moved()));
        final Moved carrying = all.get("spring link");
        return new Pose(wheel, all, points.damperTop().minus(carrying.of(points.damperFoot())).length(),
                points.springTop().minus(carrying.of(points.springSeat())).length());
    }

    private List<Link> links() {
        return List.of(new Link("spring link", points.springInner(), points.springOuter()),
                new Link("upper front link", points.upperFrontInner(), points.upperFrontOuter()),
                new Link("upper rear link", points.upperRearInner(), points.upperRearOuter()),
                new Link("lower front link", points.lowerFrontInner(), points.lowerFrontOuter()),
                new Link("toe link", points.toeInner(), points.toeOuter()));
    }

    /** How much too long each link would be with the carrier moved by {@code q}, and how much too high the wheel. */
    private double[] off(final List<Link> links, final double[] q, final double up) {
        final Moved moved = moved(q);
        final double[] off = new double[links.size() + 1];
        for (int k = 0; k < links.size(); k++) {
            final Link link = links.get(k);
            off[k] = moved.of(link.outer()).minus(link.inner()).length() - link.outer().minus(link.inner()).length();
        }
        off[links.size()] = q[4] - up;
        return off;
    }

    /** The carrier turned about the wheel's middle, about the way ahead, up and across, and moved on. */
    private Moved moved(final double[] q) {
        final Vec3 middle = points.wheel();
        final Hinge across = new Hinge(middle, new Vec3(1, 0, 0));
        final Hinge up = new Hinge(middle, new Vec3(0, 1, 0));
        final Hinge ahead = new Hinge(middle, new Vec3(0, 0, 1));
        final Vec3 on = new Vec3(q[3], q[4], q[5]);
        return new Moved(p -> ahead.turned(up.turned(across.turned(p, q[0]), q[1]), q[2]).plus(on));
    }
}
