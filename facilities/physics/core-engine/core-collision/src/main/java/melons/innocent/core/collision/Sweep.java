package melons.innocent.core.collision;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Standing;

/**
 * A body swept along its way, turning as it goes however it turns: spun round, pitched or rolled over. The one box
 * round all of it is looked at first, then each of its boxes, and only what of them may come to a solid is halved and
 * looked at closer, till it is small. A solid that bulges is all behind a plane, and what is before that plane where
 * the way begins and where it ends, by more than it swings out between the two, never comes to it: so what goes along
 * a thing, however fast, is not near it.
 *
 * @param body the body
 * @param way  its way
 */
record Sweep(Body body, Way way) {

    /** What comes no nearer than this does not touch, in centimetres. */
    private static final double CLEAR = 1;
    /** How much of that is clear still, where a wall bends a little from length to length. */
    private static final double ALMOST = 0.8;
    /** How much less than another is less, in centimetres. */
    private static final double LESS = 0.005;
    /** How much deeper it would be in a solid than it is to be going into it; nearer than that it is up against it. */
    private static final double DEEPER = 0.05;
    /** How far it goes on at the least before it is looked again, in centimetres. */
    private static final double SLICE = 0.5;
    /** Half as long as the longest that is not halved again. */
    private static final double SMALL = 17.5;
    /** How far from a solid's surface is on it; how deep in it is buried there. */
    private static final double ON = 0.5;
    private static final double BURIED = 1;
    /** How often the nearest of a part and of a solid are found from each other, and what is no nearer. */
    private static final int NEARER = 8;
    private static final double SAME = 1e-3;
    /** How much nearer each time is no nearer. */
    private static final double HAIR = 1e-6;
    /** How little aslant a side is square to a push; and how little one end of it is nearer, that it lies along it. */
    private static final double SQUARE = 0.02;
    private static final double LEVEL = 0.02;

    /** Some of the body: a box in its frame, and the box of the body it is of. */
    private record Part(Spot middle, Spot half, Bounds of) {

        private Part(final Bounds box) {
            this(box.middle(), box.most().minus(box.middle()), box);
        }

        /** How far it reaches from its middle in a way of the body's own. */
        private double toward(final Spot out) {
            return Math.abs(out.across()) * half.across() + Math.abs(out.up()) * half.up() + Math.abs(out.along())
                    * half.along();
        }

        /** Whether any side of it is one of the body's box: what is within that touches nothing first. */
        private boolean outer() {
            final Spot least = middle.minus(half).minus(of.least());
            final Spot most = of.most().minus(middle.plus(half));
            return Math.min(Math.min(Math.min(least.across(), least.up()), least.along()), Math.min(Math.min(most
                    .across(), most.up()), most.along())) < SAME;
        }

        private double longest() {
            return Math.max(half.across(), Math.max(half.up(), half.along()));
        }

        private List<Part> halves() {
            final double longest = longest();
            final Spot step = longest == half.along() ? new Spot(0, 0, longest / 2) : longest == half.across()
                    ? new Spot(longest / 2, 0, 0) : new Spot(0, longest / 2, 0);
            return List.of(new Part(middle.minus(step), half.minus(step), of), new Part(middle.plus(step), half.minus(
                    step), of));
        }

        private Spot clamped(final Spot spot) {
            return new Spot(Math.clamp(spot.across(), middle.across() - half.across(), middle.across() + half
                    .across()), Math.clamp(spot.up(), middle.up() - half.up(), middle.up() + half.up()), Math.clamp(
                            spot.along(), middle.along() - half.along(), middle.along() + half.along()));
        }

        /**
         * The spot of it that is furthest against {@code out}: a corner; where a side lies along that, the end of the
         * body's box, if it is at one, and else its middle.
         */
        private Spot furthest(final Spot out) {
            return new Spot(one(out.across(), middle.across(), half.across(), of.least().across(), of.most()
                    .across()), one(out.up(), middle.up(), half.up(), of.least().up(), of.most().up()), one(out.along(),
                            middle.along(), half.along(), of.least().along(), of.most().along()));
        }

        /**
         * Whether the body's box may be pushed {@code out} at a spot of it: on a side of it only square to that, on an
         * edge or at a corner aslant. Else that is only where this part was cut from the next, which touches instead.
         */
        private boolean pushed(final Spot spot, final Spot out) {
            return pushed(spot.across(), out.across(), of.least().across(), of.most().across()) && pushed(spot.up(), out
                    .up(), of.least().up(), of.most().up()) && pushed(spot.along(), out.along(), of.least().along(), of
                            .most().along());
        }

        private boolean pushed(final double at, final double out, final double least, final double most) {
            return Math.abs(out) < SQUARE || at - least < SAME || most - at < SAME;
        }

        private double one(final double out, final double at, final double reach, final double least,
                           final double most) {
            if (Math.abs(out) * reach >= LEVEL) {
                return at - Math.signum(out) * reach;
            }
            final boolean first = at - reach - least < SAME;
            final boolean last = most - at - reach < SAME;
            return first == last ? at : first ? least : most;
        }
    }

    /**
     * How a part lies to a solid as the body stands: the touch it is, how far off yet, where on the solid, and whether
     * that is so near where another joins it that its side was told from the part's middle.
     */
    private record Lies(Touch touch, double far, Spot on, Frame now, boolean joined) {
    }

    /**
     * A part come to a solid: how it lies to it there, how much of the way on, how much is a hair more, and whether it
     * would go on into it.
     */
    private record Comes(Standing solid, Lies lies, double gone, double slice, boolean into) {
    }

    /** All the places where it would touch any of {@code solids}. */
    List<Touch> touches(final List<Standing> solids) {
        final List<Touch> found = new ArrayList<>();
        final Bounds round = way.round(body, CLEAR);
        final List<Standing> near = near(new Part(body.round()), solids.stream().filter(solid -> solid.round()
                .overlaps(round)).flatMap(solid -> solid.within(round).pieces().stream()).toList());
        if (!near.isEmpty()) {
            body.boxes().forEach(box -> looked(new Part(box), near, found));
        }
        return new Fewest(way.from()).of(found);
    }

    private void looked(final Part part, final List<Standing> solids, final List<Touch> found) {
        final List<Standing> near = near(part, solids);
        if (near.isEmpty()) {
            return;
        }
        if (part.longest() > SMALL) {
            part.halves().forEach(half -> looked(half, near, found));
        } else if (part.outer()) {
            touched(part, near, found);
        }
    }

    private List<Standing> near(final Part part, final List<Standing> solids) {
        final Spot begins = way.from().outward(part.middle());
        final Spot goes = way.to().outward(part.middle()).minus(begins);
        final double turned = way.turns().length();
        final double furthest = part.middle().length() + part.half().length();
        // on a straight line between where it begins and where it ends, but for so much that it swings out
        final double swings = furthest * (1 - Math.cos(Math.min(Math.PI, turned) / 2));
        final List<Standing> near = new ArrayList<>();
        for (final Standing solid : solids) {
            final Form.Off off = solid.off(begins);
            final double room = off.far() - swings - CLEAR;
            final boolean clear = solid.form().bulges()
                    ? room > part.toward(way.from().turned().back().turned(off.out())) && room + goes.dot(off.out())
                            > part.toward(way.to().turned().back().turned(off.out()))
                    : room > goes.length() + turned * part.half().length() + part.half().length();
            if (off.far() <= 0 || !clear) {
                near.add(solid);
            }
        }
        return near;
    }

    /**
     * Where a small part would touch any of {@code solids}. What it would come to only by going on into what it touches
     * first is left out: it will not get there, and is looked at again as it goes instead.
     */
    private void touched(final Part part, final List<Standing> solids, final List<Touch> found) {
        final List<Comes> all = solids.stream().flatMap(solid -> comes(part, solid, solids).stream()).toList();
        final double first = all.stream().filter(Comes::into).mapToDouble(Comes::gone).min().orElse(1);
        for (final Comes one : all) {
            if (one.gone() <= first + one.slice() && solids.stream().noneMatch(other -> other != one.solid() && hidden(
                    part, one, other, solids))) {
                found.add(one.lies().touch());
            }
        }
    }

    /**
     * Where a small part first comes to a solid: gone along its way each time as far as there is room for, however it
     * turns on it. Nothing, where it never does, or is up against it and goes away.
     */
    private Optional<Comes> comes(final Part part, final Standing solid, final List<Standing> solids) {
        final double most = Math.max(SLICE, way.goes().length() + way.turns().length() * (part.middle().length() + part
                .half().length()));
        double gone = 0;
        while (true) {
            final Lies lies = lies(part, solid, solids, way.at(gone));
            if (lies.far() < CLEAR) {
                final Spot own = lies.touch().own();
                final Spot out = lies.touch().out();
                final double ends = lies.far() + way.to().outward(own).minus(lies.now().outward(own)).dot(out);
                final Spot inward = lies.now().turned().back().turned(out);
                if (ends >= CLEAR || lies.far() >= DEEPER && !part.pushed(own, inward)) {
                    return Optional.empty();
                }
                final boolean into = ends < Math.min(0, lies.far()) - DEEPER;
                return Optional.of(new Comes(solid, lies, gone, CLEAR / most, into));
            }
            if (gone >= 1) {
                return Optional.empty();
            }
            gone = Math.min(1, gone + Math.max(SLICE, lies.far() - CLEAR / 2) / most);
        }
    }

    /**
     * Whether what a part comes to is no side it can touch: it is within {@code other}; or it is where two lengths of a
     * wall join, and backed off the other length the part is off this one too, but not as well the other way about. In
     * a corner, where two walls meet, off the one it still touches the other, and both hold it.
     */
    private boolean hidden(final Part part, final Comes one, final Standing other, final List<Standing> solids) {
        final Lies lies = one.lies();
        final double far = other.off(lies.on()).far();
        if (far < -BURIED || far >= ON) {
            return far < -BURIED;
        }
        if (lies.joined()) {
            // so near a join either length may be the one it touches: the one its middle is nearer to
            final Spot middle = lies.now().outward(part.middle());
            return other.nearest(middle).far() < one.solid().nearest(middle).far() - SAME;
        }
        final Lies its = lies(part, other, solids, lies.now());
        final double left = lies(part, one.solid(), solids, backed(its)).far();
        return left > ALMOST * CLEAR && left > lies(part, other, solids, backed(lies)).far() + LESS;
    }

    /** How the body stands once it is backed off what it lies to so, till it no longer touches that. */
    private Frame backed(final Lies lies) {
        return new Frame(lies.now().at().plus(lies.touch().out().times(Math.max(0, CLEAR - lies.far()))), lies.now()
                .turned());
    }

    /** How a part lies to one of {@code solids}, by a side that is open: no way out of the one leads into another. */
    private Lies lies(final Part part, final Standing solid, final List<Standing> solids, final Frame now) {
        final Lies lies = lies(part, solid, now);
        if (lies.far() > DEEPER) {
            return lies;
        }
        final Spot over = lies.on().plus(lies.touch().out().times(CLEAR));
        if (solids.stream().noneMatch(other -> other != solid && other.off(over).far() < ON)) {
            return lies;
        }
        // so near a join its end is the nearest: seen from the middle of the part it is its side again
        final Spot middle = now.outward(part.middle());
        final Form.Off off = solid.nearest(middle);
        final Spot own = part.furthest(now.turned().back().turned(off.out()));
        final Spot stands = now.outward(own);
        final double far = off.far() + stands.minus(middle).dot(off.out());
        final Spot on = middle.minus(off.out().times(off.far()));
        return new Lies(new Touch(solid.path(), own, off.out(), stands.dot(off.out()) - far), far, on, now, true);
    }

    /** A spot of a part, and how a solid lies to it. */
    private record Pair(Spot at, Form.Off off) {
    }

    /** The nearest of a part and of a solid, the body standing as {@code now}. */
    private Lies lies(final Part part, final Standing solid, final Frame now) {
        final Pair near = pair(part, solid, now, part.middle());
        final Spot furthest = part.furthest(now.turned().back().turned(near.off().out()));
        final double far = near.off().far() + now.outward(furthest).minus(now.outward(near.at())).dot(near.off().out());
        if (solid.nearest(now.outward(furthest)).far() <= far + ON) {
            return lies(solid, now, near, furthest, far);
        }
        // a side lies along the solid, or nearly, but its end is beyond where that ends: looked for from there too
        final Pair other = pair(part, solid, now, furthest);
        final Pair nearer = other.off().far() < near.off().far() ? other : near;
        return lies(solid, now, nearer, nearer.at(), nearer.off().far());
    }

    private Lies lies(final Standing solid, final Frame now, final Pair pair, final Spot own, final double far) {
        final Spot out = pair.off().out();
        return new Lies(new Touch(solid.path(), own, out, now.outward(own).dot(out) - far), far, now.outward(pair.at())
                .minus(out.times(pair.off().far())), now, false);
    }

    /**
     * From a spot of a part to the nearest of a solid, back to the nearest of the part, and so on. Where two edges are
     * nearly level with each other each step is a short one, however far there is to go: so each is gone on with, twice
     * as far every time, while that is nearer.
     */
    private Pair pair(final Part part, final Standing solid, final Frame now, final Spot start) {
        Pair pair = new Pair(start, solid.nearest(now.outward(start)));
        for (int step = 0; step < NEARER && pair.off().far() > 0; step++) {
            final Spot from = pair.at();
            final Spot goes = part.clamped(now.inward(now.outward(from).minus(pair.off().out().times(pair.off()
                    .far())))).minus(from);
            Pair best = on(part, solid, now, from.plus(goes));
            Pair next = best;
            for (double far = 2; next.off().far() > 0 && next.off().far() <= best.off().far(); far *= 2) {
                best = next;
                next = on(part, solid, now, from.plus(goes.times(far)));
                if (next.at().minus(best.at()).length() < SAME) {
                    break;
                }
            }
            if (best.off().far() > pair.off().far() - HAIR) {
                break;
            }
            pair = best;
        }
        return pair;
    }

    private Pair on(final Part part, final Standing solid, final Frame now, final Spot spot) {
        final Spot at = part.clamped(spot);
        return new Pair(at, solid.nearest(now.outward(at)));
    }
}
