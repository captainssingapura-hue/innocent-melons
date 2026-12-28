package melons.innocent.core.collision;

import java.util.List;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Frame;

/**
 * The way a thing goes over a tick, or over what is left of one: from how it stands to how it would stand, straight and
 * turning evenly.
 *
 * @param from how it stands to begin with
 * @param to   how it would stand, were nothing in its way
 */
public record Way(Frame from, Frame to) {

    /** How it stands {@code share} of the way on. */
    public Frame at(final double share) {
        final Turn a = from.turned();
        final Turn b = to.turned();
        // the same turning is said by four numbers and by all four the other way round: the nearer of the two
        final double near = a.w() * b.w() + a.x() * b.x() + a.y() * b.y() + a.z() * b.z() < 0 ? -share : share;
        final double left = 1 - share;
        return new Frame(from.at().plus(goes().times(share)), new Turn(left * a.w() + near * b.w(), left * a.x() + near
                * b.x(), left * a.y() + near * b.y(), left * a.z() + near * b.z()));
    }

    /** How far it goes, and which way. */
    Spot goes() {
        return to.at().minus(from.at());
    }

    /** About what line it turns, as long as it turns, in radians. */
    Spot turns() {
        final Turn turned = from.turned().back().then(to.turned());
        final double side = turned.w() < 0 ? -1 : 1;
        final Spot line = new Spot(turned.x(), turned.y(), turned.z()).times(side);
        final double length = line.length();
        return length < 1e-12 ? new Spot(0, 0, 0) : line.times(2 * Math.atan2(length, side * turned.w()) / length);
    }

    /** The upright box of the world round everywhere {@code body} is on it, and {@code more} every way. */
    Bounds round(final Body body, final double more) {
        final Bounds box = body.round();
        // between the two it bulges out of the box round both by no more than its reach's share of half its turning
        final double out = more + body.reaches() * (1 - Math.cos(Math.min(Math.PI, turns().length()) / 2));
        final Bounds both = List.of(from, to).stream().map(stands -> stands.outward(box)).reduce(Bounds::and)
                .orElseThrow();
        final Spot spare = new Spot(out, out, out);
        return new Bounds(both.least().minus(spare), both.most().plus(spare));
    }
}
