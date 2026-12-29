package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * A solid where it stands in the world, and all that an engine wants to know of it, worked out from the one question
 * its shape answers. What bars a body and what bears it come of the same answers, so they cannot disagree.
 *
 * @param path   which solid it is
 * @param form   its shape
 * @param frame  how its frame lies in the world
 * @param round  the upright box of the world round it: what is outside that is told at once
 */
public record Standing(Path path, Form form, Frame frame, Bounds round) {

    /** How far a body may be in it and only touch it, in centimetres. */
    private static final double TOUCHES = 0.01;
    /** How far apart the balls are that fill a body, of their reach, and at the least and the most, in centimetres. */
    private static final double APART = 0.6;
    private static final double LEAST = 3;
    private static final double MOST = 10;
    /** How near its surface is come to be at it, how far one goes on at the least, and how often. */
    private static final double AT = 1e-5;
    private static final double ON = 0.02;
    private static final int STEPS = 400;
    /** How often the nearest of two solids is looked for, from the one to the other and back. */
    private static final int NEARER = 60;
    /** How often the nearest of an edge is gone nearer to, and how near is on it. */
    private static final int BESIDE = 8;
    private static final double ONTO = 0.05;
    /** How much a top faces upward at the least: less, and it is a side. */
    private static final double UPWARD = 0.05;
    /** How deep it is under a top at the least, come on beside an edge: less, and it is the tip of a corner. */
    private static final double SLIVER = 0.2;

    /** The solid of the shape {@code form}, all within {@code bounds} of its {@code frame}. */
    Standing(final Path path, final Form form, final Bounds bounds, final Frame frame) {
        this(path, form, frame, frame.outward(bounds));
    }

    /**
     * What of it is uppermost at some place.
     *
     * @param high  how high its surface is there
     * @param faces which way that faces
     */
    public record Top(double high, Spot faces) {
    }

    /** The one question, about a {@code spot} of the world, answered in the world. */
    public Form.Off off(final Spot spot) {
        final Form.Off off = form.off(frame.inward(spot));
        return new Form.Off(off.far(), frame.turned().turned(off.out()));
    }

    /**
     * The same, and of a {@code spot} out of it truly the nearest of it. A shape never says it is further off than it
     * is, so beside an edge it may say it is nearer: then what it calls its nearest is not on it, and is gone nearer
     * to.
     */
    public Form.Off nearest(final Spot spot) {
        final Form.Off off = off(spot);
        if (off.far() <= 0) {
            return off;
        }
        Spot on = spot.minus(off.out().times(off.far()));
        boolean moved = false;
        for (int step = 0; step < BESIDE; step++) {
            final Form.Off again = off(on);
            if (again.far() < ONTO) {
                break;
            }
            on = on.minus(again.out().times(again.far()));
            moved = true;
        }
        final Spot way = spot.minus(on);
        final double far = way.length();
        return !moved || far < ONTO ? off : new Form.Off(far, way.times(1 / far));
    }

    /** It as far as {@code box} of the world goes, quicker to ask of one place ({@link Form#within}). */
    public Standing within(final Bounds box) {
        return new Standing(path, form.within(frame.within(new Frame()).outward(box)), frame, round);
    }

    /** Each of the pieces it is made of ({@link Form#pieces}), standing as it does. */
    public List<Standing> pieces() {
        return form.pieces().stream().map(piece -> new Standing(path, piece, frame, round)).toList();
    }

    /** Whether it and the body that fills {@code box} run into each other at all. */
    public boolean meets(final Bounds box) {
        return meets(box, any -> true);
    }

    /**
     * Whether it and the body that fills {@code box} run into each other where that {@code counts}, told of the spot of
     * its surface that is nearest to what of the body is in it. A body is round: it is filled with balls as big as it
     * is narrow, near enough together that nothing slips between them by a centimetre, and a ball is in a solid
     * wherever the solid is nearer to its middle than it reaches.
     */
    public boolean meets(final Bounds box, final Predicate<Spot> counts) {
        if (!round.overlaps(box)) {
            return false;
        }
        final Spot middle = box.middle();
        final Spot half = box.most().minus(middle);
        if (off(middle).far() >= half.length()) {
            return false;
        }
        final double reach = Math.min(half.across(), Math.min(half.up(), half.along()));
        final double apart = Math.clamp(reach * APART, LEAST, MOST);
        final Spot from = middle.minus(half).plus(new Spot(reach, reach, reach));
        final int across = balls(half.across() - reach, apart);
        final int along = balls(half.along() - reach, apart);
        final int up = balls(half.up() - reach, apart);
        for (int x = 0; x < across; x++) {
            for (int z = 0; z < along; z++) {
                int y = 0;
                while (y < up) {
                    final Spot ball = from.plus(new Spot(at(x, across, half.across() - reach),
                            at(y, up, half.up() - reach), at(z, along, half.along() - reach)));
                    final Form.Off off = off(ball);
                    if (off.far() < reach - TOUCHES && counts.test(ball.minus(off.out().times(off.far())))) {
                        return true;
                    }
                    // the balls over it that are nearer to it than the solid is are in nothing either
                    y += 1 + (int) Math.max(0, (off.far() - reach) / apart);
                }
            }
        }
        return false;
    }

    /**
     * Whether it and {@code other} come together, touching or further: told by going from the nearest of the one to the
     * nearest of the other, over and over, which comes to a spot of both where they bulge outward and there is one. Of
     * two that are hollowed out it may miss that they touch, and never says so of two that are apart.
     */
    public boolean touches(final Standing other) {
        if (!round.overlaps(other.round)) {
            return false;
        }
        Spot spot = onto(other.round.middle());
        for (int step = 0; step < NEARER; step++) {
            if (other.off(spot).far() <= TOUCHES) {
                return true;
            }
            spot = onto(other.onto(spot));
        }
        return false;
    }

    /** The nearest of it to {@code spot}: that spot itself, within it. */
    private Spot onto(final Spot spot) {
        final Form.Off off = off(spot);
        return off.far() <= 0 ? spot : spot.minus(off.out().times(off.far()));
    }

    /** How many balls stand in a row whose middles go {@code half} to each side of its middle. */
    private int balls(final double half, final double apart) {
        return half < 1e-9 ? 1 : 1 + (int) Math.ceil(2 * half / apart);
    }

    private double at(final int ball, final int balls, final double half) {
        return balls == 1 ? half : 2 * half * ball / (balls - 1);
    }

    /**
     * How far a ball that reaches so far goes from {@code from} straight to {@code to} before it meets this, as a
     * share of the way: one, where it meets none of it. Told by going as far as there is room for, over and over, so
     * nothing however thin is gone through.
     */
    public double clear(final Spot from, final Spot to, final double reach) {
        final Spot way = to.minus(from);
        final double length = way.length();
        double gone = 0;
        for (int step = 0; step < STEPS && gone < length; step++) {
            final double room = off(from.plus(way.times(gone / length))).far() - reach;
            if (room <= TOUCHES) {
                return gone / length;
            }
            gone += Math.max(ON, room);
        }
        return 1;
    }

    /** Where its surface is crossed going down from {@code over}, out of it, to {@code under}, in it, if by a top. */
    private Optional<Top> crossed(final double across, final double along, final double over, final double under) {
        double out = over;
        double in = under;
        while (out - in > AT) {
            final double middle = (out + in) / 2;
            if (off(new Spot(across, middle, along)).far() <= AT) {
                in = middle;
            } else {
                out = middle;
            }
        }
        final Spot faces = off(new Spot(across, out, along)).out();
        return faces.up() > UPWARD && off(new Spot(across, out - SLIVER, along)).far() <= AT
                ? Optional.of(new Top(out, faces)) : Optional.empty();
    }

    /**
     * The highest of its tops over or under a place, no higher than {@code from} and no more than {@code reach} under
     * that: going down, each time as far as it says there is nothing, through it where one begins within it, till its
     * surface is come to from outside.
     */
    public Optional<Top> top(final double across, final double along, final double from, final double reach) {
        if (across < round.least().across() - AT || across > round.most().across() + AT || along < round.least().along()
                - AT || along > round.most().along() + AT || from < round.least().up()
                // all of it lower than is looked: nothing of it is come to, so it is not gone down to at all
                || from - reach > round.most().up() + ON) {
            return Optional.empty();
        }
        double high = Math.max(from - reach, Math.min(from, round.most().up() + ON));
        boolean within = false;
        double last = high;
        for (int step = 0; step < STEPS && high >= from - reach; step++) {
            final Form.Off off = off(new Spot(across, high, along));
            final boolean upward = off.out().up() > UPWARD;
            if (Math.abs(off.far()) <= AT && upward && !(within && step > 0)) {
                return Optional.of(new Top(Math.min(from, high - off.far() / off.out().up()), off.out()));
            }
            // exactly on a side of it counts as in it, or one who stands on the join of two would be on neither
            if (off.far() <= AT) {
                if (!within && step > 0 && upward) {
                    // come into it over its edge by the least that is gone on: its top is just over
                    return Optional.of(new Top(Math.min(from, high - off.far() / off.out().up()), off.out()));
                }
                // come into it beside an edge it is nearer to a side of it than to its top, which is just over
                final Optional<Top> crossed = within || step == 0 ? Optional.empty()
                        : crossed(across, along, last, high);
                if (crossed.isPresent()) {
                    return crossed;
                }
                within = true;
            } else {
                within = false;
            }
            last = high;
            high -= Math.max(ON, Math.abs(off.far()));
        }
        return Optional.empty();
    }
}
