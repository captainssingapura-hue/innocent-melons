package melons.innocent.rack.vehicles;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.travel.Hinge;
import melons.innocent.extended.travel.Moved;
import melons.innocent.extended.travel.Posture;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Side;
import melons.innocent.rack.loads.OnPosts;
import melons.innocent.rack.loads.Resting;
import melons.innocent.rack.loads.Weighed;
import melons.innocent.rack.model.Rack;
import melons.innocent.rack.spec.Heights;
import melons.innocent.rack.spec.RackFigures;
import melons.innocent.rack.spec.RackSet;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A vehicle at rest on the rack however its posts stand: what each of its wheels presses with, and where every part of
 * it and of the rack is. Its frame leans and rises as {@link OnPosts} finds, its wheels go as its own axles let them,
 * and its tyres are as flat where they meet their pans as what they carry makes them. It is put together once, and
 * asked as often as is wanted.
 */
public final class StoodOn {

    /** How near its bottom a tyre fills out: the more, the nearer. */
    private static final double ROUNDER = 4;

    private final Moving vehicle;
    private final RackSet level;
    private final Assembled own;
    private final List<String> names;

    /** {@code vehicle} on {@code rack}. */
    public StoodOn(final Moving vehicle, final RackFigures rack) {
        this.vehicle = vehicle;
        this.level = new RackSet(rack, vehicle.stance());
        this.own = vehicle.assembled();
        this.names = own.placed().keySet().stream().map(PartAt::said).toList();
    }

    /** How the posts stand, whether its frame is held, and what is loaded on it. */
    public record Tried(Heights heights, boolean held, Weighed.Cargo cargo) {
    }

    /** What it comes to: how it rests, and where all of it and of the rack is. */
    public record Found(Resting resting, Posture posture) {
    }

    /** It and the rack put together, every post level and its frame held. */
    public Assembled assembled() {
        return new Rack(level.holding(true)).carrying(own);
    }

    /** How it rests, {@code tried} so, and where everything is then, against {@link #assembled}. */
    public Found found(final Tried tried) {
        final OnPosts posts = new OnPosts(vehicle.weighed().with(tried.cargo()));
        final Resting resting = tried.held() ? posts.held(tried.heights()) : posts.free(tried.heights());
        final Posture stood = vehicle.posed(resting).carried(names, body(resting));
        final Posture rack = new Rack(level.at(tried.heights()).holding(tried.held())).posture();
        return new Found(resting, stood.with(flattened(stood, tried.heights())).raised(level.rack().ground())
                .with(rack));
    }

    /** Where {@code parts}, said against its body, are as it rests so. */
    Posture carried(final Resting resting, final Posture parts) {
        return parts.carried(List.copyOf(parts.parts().keySet()), body(resting)).raised(level.rack().ground());
    }

    /** How its body has moved: leant and tipped about where its middle line meets the ground, and up. */
    private Moved body(final Resting resting) {
        final Vec3 middle = new Vec3(0, 0, 0);
        final Hinge ahead = new Hinge(middle, new Vec3(0, 0, 1));
        final Hinge across = new Hinge(middle, new Vec3(1, 0, 0));
        final Vec3 up = new Vec3(0, resting.up(), 0);
        return new Moved(p -> ahead.turned(across.turned(p, -Math.toRadians(resting.pitch())),
                Math.toRadians(resting.roll())).plus(up));
    }

    /**
     * Its tyres as they are pressed now. They are drawn as they stand on level ground with the empty vehicle on them:
     * with less on it, one is rounder underneath, as far down as its pan or as it is with nothing on it; with more, it
     * is flat on its pan.
     */
    private Posture flattened(final Posture stood, final Heights heights) {
        final Map<String, Posture.Placed> all = new LinkedHashMap<>();
        own.placed().forEach((part, at) -> {
            if (part.part().group() == Group.TYRES) {
                final Moved moved = stood.parts().get(part.said()).moved();
                final int axle = nearest(at);
                final Mesh form = part.shape().form();
                final List<Vec3> now = form.points().stream().map(p -> moved.of(p.plus(at))).toList();
                all.put(part.said(), new Posture.Placed(new Mesh(pressed(now, (part.side() == Side.LEFT
                        ? heights.left() : heights.right()).get(axle), vehicle.weighed().axles().get(axle).pressed()),
                        form.facings().stream().map(moved::turned).toList(), form.corners(), form.ons())));
            }
        });
        return new Posture(all);
    }

    /** A tyre's points over a pan {@code pan} high, {@code most} the furthest it fills out with nothing on it. */
    private List<Vec3> pressed(final List<Vec3> points, final double pan, final double most) {
        final double low = points.stream().mapToDouble(Vec3::y).min().orElseThrow();
        final double middle = (low + points.stream().mapToDouble(Vec3::y).max().orElseThrow()) / 2;
        final double out = Math.clamp(low - pan, 0, most);
        final List<Vec3> all = new ArrayList<>(points.size());
        for (final Vec3 p : points) {
            final double under = Math.max(0, (middle - p.y()) / (middle - low));
            all.add(new Vec3(p.x(), Math.max(pan, p.y() - out * Math.pow(under, ROUNDER)), p.z()));
        }
        return all;
    }

    /** Which axle a tyre at {@code at} is on. */
    private int nearest(final Vec3 at) {
        int nearest = 0;
        for (int k = 1; k < level.stance().feet().size(); k++) {
            if (off(k, at) < off(nearest, at)) {
                nearest = k;
            }
        }
        return nearest;
    }

    private double off(final int axle, final Vec3 at) {
        return Math.abs(level.stance().feet().get(axle).along() - at.z());
    }
}
