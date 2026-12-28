package melons.innocent.core.collision;

import java.util.Comparator;
import java.util.PriorityQueue;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Standing;

/**
 * The second look: how much room there is between a body's boxes and a solid's true shape. The solid is asked how far
 * its surface is from the middle of a box, which says how near any of that box can be; and where that may be nearer
 * than what is known, the box is halved and each half asked again. So only the part of the body that is near the solid
 * is ever looked at closely.
 *
 * @param solid the solid
 */
record Between(Standing solid) {

    /** How exactly the room is told, in centimetres, and as a share of it, the coarser of the two. */
    private static final double EXACT = 0.1;
    private static final double SHARE = 0.1;
    /** How many boxes are asked about at the most: more, and the least the room can be is what is told. */
    private static final int MOST = 3_000;
    /** How often the nearest of the one and of the other are found from each other, once they are known to be apart. */
    private static final int NEARER = 6;
    /** How many places each side of its middle a side that lies against the solid is asked at. */
    private static final int PARTS = 8;
    /** How much further off than the nearest is against the solid still, and how little aslant a side lies along it. */
    private static final double AGAINST = 0.5;
    private static final double SQUARE = 0.02;

    /** A part of the body: a box in the body's frame, and how near the solid any of it can be at the least. */
    private record Part(Spot middle, Spot half, double least) {
    }

    /** A spot of the body, and how the solid's surface lies to it, all in the body's frame. */
    private record Asked(Spot spot, Form.Off off) {
    }

    /** Between it and {@code body} as it {@code stands}, looked at no closer once it is known to be over {@code enough}. */
    Room room(final Body body, final Frame stands, final double enough) {
        final Frame from = solid.frame().within(stands);
        final PriorityQueue<Part> parts = new PriorityQueue<>(Comparator.comparingDouble(Part::least));
        Asked best = new Asked(new Spot(0, 0, 0), new Form.Off(Double.POSITIVE_INFINITY, new Spot(0, 1, 0)));
        for (final Bounds box : body.boxes()) {
            final Asked near = looked(from, box.middle(), box.most().minus(box.middle()), parts);
            best = near.off().far() < best.off().far() ? near : best;
        }
        int looks = 0;
        while (looks++ < MOST && parts.peek().least() <= enough
                && best.off().far() - parts.peek().least() > Math.max(EXACT, SHARE * best.off().far())) {
            final Part part = parts.poll();
            final Spot step = longest(part.half());
            for (final double side : new double[] {-1, 1}) {
                final Asked near = looked(from, part.middle().plus(step.times(side)), part.half().minus(step), parts);
                best = near.off().far() < best.off().far() ? near : best;
            }
        }
        final double least = Math.min(best.off().far(), parts.peek().least());
        final Asked at = least > 0 ? polished(from, holding(body, best.spot()), best) : best;
        return new Room(least, stands.outward(at.spot()), stands.turned().turned(at.off().out()));
    }

    /**
     * The middle of where {@code body} as it {@code stands} touches it, {@code nearest} being the nearest of the two: a
     * corner, where a corner does; where a side of it lies against the solid, the middle of as much of that as does.
     */
    Spot touched(final Body body, final Frame stands, final Room nearest) {
        final Frame from = solid.frame().within(stands);
        final Bounds box = holding(body, stands.inward(nearest.spot()));
        final Spot out = stands.turned().back().turned(nearest.out());
        final Spot half = box.most().minus(box.middle());
        final Spot at = stands.inward(nearest.spot());
        Bounds touching = new Bounds(at, at);
        for (int part = -PARTS; part <= PARTS; part++) {
            final double share = (double) part / PARTS;
            final Spot spot = box.middle().plus(new Spot(half.across() * side(out.across(), share), at.up() - box
                    .middle().up(), half.along() * side(out.along(), share)));
            if (asked(from, spot).off().far() <= nearest.far() + AGAINST) {
                touching = touching.and(new Bounds(spot, spot));
            }
        }
        return stands.outward(touching.middle());
    }

    /** Which side of a box is against the solid one way: the one toward it; or any {@code share}, where it lies along. */
    private double side(final double out, final double share) {
        return Math.abs(out) < SQUARE ? share : -Math.signum(out);
    }

    /** The box of {@code body} that {@code spot} is in: the one it is least far from. */
    private Bounds holding(final Body body, final Spot spot) {
        return body.boxes().stream().min(Comparator.comparingDouble(box -> clamped(box, spot).minus(spot).length()))
                .orElseThrow();
    }

    /** Asks about a box of the body, puts it with the {@code parts} and gives the nearest spot of it that was asked. */
    private Asked looked(final Frame from, final Spot middle, final Spot half, final PriorityQueue<Part> parts) {
        final Asked at = asked(from, middle);
        final Spot out = at.off().out();
        final Spot toward = new Spot(Math.copySign(half.across(), out.across()), Math.copySign(half.up(), out.up()), Math
                .copySign(half.along(), out.along()));
        // a solid that bulges everywhere is all behind the plane it is nearest by; of another only the distance is known
        parts.add(new Part(middle, half, at.off().far() - (solid.form().bulges() ? toward.dot(out) : half.length())));
        final Asked corner = asked(from, middle.minus(toward));
        return corner.off().far() < at.off().far() ? corner : at;
    }

    private Asked asked(final Frame from, final Spot spot) {
        final Form.Off off = solid.form().off(from.outward(spot));
        return new Asked(spot, new Form.Off(off.far(), from.turned().back().turned(off.out())));
    }

    /** Half of the longest way of a box, so that it is cut across the middle of that. */
    private Spot longest(final Spot half) {
        if (half.along() >= half.across() && half.along() >= half.up()) {
            return new Spot(0, 0, half.along() / 2);
        }
        return half.across() >= half.up() ? new Spot(half.across() / 2, 0, 0) : new Spot(0, half.up() / 2, 0);
    }

    /** {@code near} brought to the very nearest: from it to the solid, back to the {@code box}, and so on. */
    private Asked polished(final Frame from, final Bounds box, final Asked near) {
        Asked at = near;
        for (int step = 0; step < NEARER && at.off().far() > 0; step++) {
            final Asked next = asked(from, clamped(box, at.spot().minus(at.off().out().times(at.off().far()))));
            if (next.off().far() >= at.off().far()) {
                return at;
            }
            at = next;
        }
        return at;
    }

    private Spot clamped(final Bounds box, final Spot spot) {
        return new Spot(Math.clamp(spot.across(), box.least().across(), box.most().across()), Math.clamp(spot.up(), box
                .least().up(), box.most().up()), Math.clamp(spot.along(), box.least().along(), box.most().along()));
    }
}
