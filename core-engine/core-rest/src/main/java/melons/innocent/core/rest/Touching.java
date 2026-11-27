package melons.innocent.core.rest;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Where a thing is touched from below by what could hold it up: the ground, or another thing. Two boxes touch where
 * a corner of one lies on or just within a face of the other; edges crossing edges are not looked for. A touch holds
 * only where the thing is pushed upward by it, at least a little: a corner of the thing on a face of the other that
 * looks up, or a corner of the other in a face of the thing that looks down.
 *
 * @param slack how far apart two may be and still touch, in centimetres
 * @param skin  how far within a face a corner may be and still be on it: deeper, it is in the thing and not on it
 * @param steep how much of a push must be upward for it to hold, of one
 */
public record Touching(double slack, double skin, double steep) {

    /** How many times as far as counts as touching two things with corners must be run in to bar a path. */
    private static final double BARS = 2;

    /** A face a corner lies on: which way it pushes whatever is on it, and how far in the corner is. */
    private record Face(Spot pushes, double deep) {
    }

    /** Touching within a hundredth of a centimetre, a skin of twenty, and a push at least half upward. */
    public Touching() {
        this(0.01, 20, 0.5);
    }

    /** Where a thing of {@code shape} placed so touches the {@code ground}. */
    public List<Touch> grounded(final ShapeImpl<?> shape, final Placed placed, final Ground ground) {
        return switch (shape) {
            case Ellipsoid round -> new RoundTouch(slack, skin).grounded(round, placed, ground);
            case Box box -> cornered(box, placed, ground);
            case Slab slab -> cornered(slab.box(), placed, ground);
            default -> List.of();
        };
    }

    /**
     * Where a thing of {@code shape} placed so is touched by {@code other}, called {@code on}, standing as said:
     * from below, for a thing with corners; wherever it meets it, for a round one. Nothing rests on a round thing
     * yet, so none touches it.
     */
    public List<Touch> held(final ShapeImpl<?> shape, final Placed placed, final String on,
                            final ShapeImpl<?> other, final Placed stands) {
        if (other instanceof Ellipsoid || !known(other)
                || placed.at().minus(stands.at()).length() > shape.reaches() + other.reaches() + slack) {
            return List.of();
        }
        return switch (shape) {
            case Ellipsoid round -> new RoundTouch(slack, skin).met(round, placed, on, boxed(other), stands);
            case Box box -> cornered(box, placed, on, boxed(other), stands);
            case Slab slab -> cornered(slab.box(), placed, on, boxed(other), stands);
            default -> List.of();
        };
    }

    /**
     * Where a thing of {@code shape} placed so meets {@code other}, called {@code on}, standing as said, when what
     * is asked is whether its path is barred and not what holds it up. Whichever way it is met, and by whatever:
     * two round things where they meet; a round thing by a face of one with corners, as {@link #held} has it; a
     * thing with corners by a round one, the same touch the other way about; and two things with corners where
     * they are run into each other by more than counts as touching, parted the way they are least run in
     * ({@link Overlap}).
     */
    public List<Touch> met(final ShapeImpl<?> shape, final Placed placed, final String on,
                           final ShapeImpl<?> other, final Placed stands) {
        if (placed.at().minus(stands.at()).length() > shape.reaches() + other.reaches() + slack) {
            return List.of();
        }
        if (!known(shape)) {
            return List.of();
        }
        if (!known(other)) {
            // a shape from outside the core is only asked: whether spots of what moves are within it
            final Probed probed = new Probed(BARS * slack);
            return shape instanceof Ellipsoid round ? probed.rounded(round, placed, on, other, stands)
                    : probed.boxed(boxed(shape), placed, on, other, stands);
        }
        if (shape instanceof Ellipsoid round) {
            return other instanceof Ellipsoid ball
                    ? new RoundTouch(slack, skin).rounds(round, placed, on, ball, stands)
                    : held(shape, placed, on, other, stands);
        }
        if (other instanceof Ellipsoid ball) {
            final List<Touch> met = new ArrayList<>(new RoundTouch(slack, skin)
                    .met(ball, stands, on, boxed(shape), placed).stream()
                    .map(touch -> new Touch(touch.at(), touch.pushes().times(-1), touch.deep(), on)).toList());
            met.addAll(new RoundTouch(BARS * slack, skin).cornered(ball, stands, on, boxed(shape), placed));
            return met;
        }
        final Overlap overlap = new Overlap(boxed(shape), placed, boxed(other), stands);
        return overlap.parting().filter(parting -> parting.deep() > BARS * slack)
                .map(parting -> List.of(new Touch(overlap.meets(parting.pushes()), parting.pushes(),
                        parting.deep(), on))).orElse(List.of());
    }

    /** Whether two things are run well into each other where they stand; never said of a round one. */
    public boolean overlapping(final ShapeImpl<?> shape, final Placed placed, final ShapeImpl<?> other,
                               final Placed stands) {
        return known(shape) && known(other) && !(shape instanceof Ellipsoid) && !(other instanceof Ellipsoid)
                && overlapping(boxed(shape), placed, boxed(other), stands);
    }

    /** Whether a shape is one the core knows the inside of: a box, a slab or a round thing. */
    private boolean known(final ShapeImpl<?> shape) {
        return shape instanceof Box || shape instanceof Slab || shape instanceof Ellipsoid;
    }

    /** The box a shape with corners meets other things as. */
    private Box boxed(final ShapeImpl<?> shape) {
        return switch (shape) {
            case Box box -> box;
            case Slab slab -> slab.box();
            case Ellipsoid round -> throw new IllegalArgumentException("a round thing has no corners");
            default -> throw new IllegalArgumentException("a shape the core does not know has no corners here");
        };
    }

    /** Where a {@code box} placed so touches the {@code ground}: each corner on it or under it. */
    private List<Touch> cornered(final Box box, final Placed placed, final Ground ground) {
        final List<Touch> touches = new ArrayList<>();
        for (final Spot corner : placed.corners(box)) {
            final double deep = ground.level() - corner.up();
            if (deep >= -slack) {
                touches.add(new Touch(corner, new Spot(0, 1, 0), deep, ground.name()));
            }
        }
        return touches;
    }

    /** Where a {@code box} placed so is touched from below by {@code other}, called {@code on}, standing as said. */
    private List<Touch> cornered(final Box box, final Placed placed, final String on, final Box other,
                                 final Placed stands) {
        final List<Touch> touches = new ArrayList<>();
        for (final Spot corner : placed.corners(box)) {
            faced(corner, other, stands, 1).ifPresent(face ->
                    touches.add(new Touch(corner, face.pushes(), face.deep(), on)));
        }
        for (final Spot corner : stands.corners(other)) {
            faced(corner, box, placed, -1).ifPresent(face ->
                    touches.add(new Touch(corner, face.pushes(), face.deep(), on)));
        }
        return touches;
    }

    /**
     * Whether two boxes are run well into each other: more than a centimetre, whichever way they are looked along.
     * Two that do not overlap can be told apart along a face of one, a face of the other, or a line square to an
     * edge of each.
     */
    private boolean overlapping(final Box box, final Placed placed, final Box other, final Placed stands) {
        return new Overlap(box, placed, other, stands).parting().map(parting -> parting.deep() > 1).orElse(false);
    }

    /**
     * The face of a {@code box} that {@code corner} lies on, where it lies on one that pushes upward: of the faces
     * on the corner's side of the box, the one whose way out, {@code turned} about (1 as it is, -1 the other way),
     * is most upward. None, where the corner is clear of the box, too deep in it, or on no such face.
     */
    private Optional<Face> faced(final Spot corner, final Box box, final Placed placed, final double turned) {
        final Spot in = placed.within(corner);
        final double[] within = {in.across(), in.up(), in.along()};
        final Spot half = box.half();
        final double[] halves = {half.across(), half.up(), half.along()};
        Optional<Face> best = Optional.empty();
        for (int axis = 0; axis < 3; axis++) {
            if (Math.abs(within[axis]) > halves[axis] + slack) {
                return Optional.empty();
            }
            final double side = within[axis] < 0 ? -turned : turned;
            final Spot out = placed.turned().turned(new Spot(axis == 0 ? side : 0, axis == 1 ? side : 0,
                    axis == 2 ? side : 0));
            final double deep = halves[axis] - Math.abs(within[axis]);
            if (out.up() > steep && deep <= skin && (best.isEmpty() || out.up() > best.get().pushes().up())) {
                best = Optional.of(new Face(out, deep));
            }
        }
        return best;
    }
}
