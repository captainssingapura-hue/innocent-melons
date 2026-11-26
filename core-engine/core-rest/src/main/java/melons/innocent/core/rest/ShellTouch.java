package melons.innocent.core.rest;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.sheet.Lift;

import java.util.List;
import java.util.Optional;

/**
 * Where a box that stands upright meets a shell: a shell taken as the thing with room that it is, its sheet and
 * all that is under the sheet as deep as the shell is thick. The box is looked at over spots of its floor, and at
 * each the shell is there from its top down by its thickness; where that and the box's own height run into each
 * other, the two have met.
 *
 * <p>Which way the box is pushed is the way out that is shortest. Upward, where its foot has only dipped into the
 * shell's top: pushed as the top faces there. Downward, where its head has only come up into the shell's underside:
 * pushed as the underside faces. Along the ground, where it has come in over the shell's edge and that edge is the
 * nearest way out: pushed square away from the edge. So whoever is handed the touch can tell a surface come onto
 * from a side run into and from a ceiling.
 *
 * <p>Only a box upright in the shell's own frame is looked for; one that leans or tumbles meets no shell yet.
 *
 * @param least how far the two must be run into each other to have met, in centimetres
 */
record ShellTouch(double least) {

    /** How many spots each way from its middle the box's floor is looked at. */
    private static final int EACH = 2;
    /** How nearly upright in the shell's frame the box must be, as the cosine of its lean. */
    private static final double UPRIGHT = 0.999;
    /** How far aside the shell's edge is felt for, in centimetres; and how near in height a pass is the same one. */
    private static final double FELT = 1;
    private static final double SAME = 25;

    /** A spot of the box's floor where the shell and the box run into each other. */
    private record In(Spot at, Lift lift, double top, double foot) {
    }

    /** Where {@code box} placed so meets {@code shell}, called {@code on}, standing as said: one touch, or none. */
    List<Touch> met(final Box box, final Placed placed, final String on, final Shell shell, final Placed stands) {
        final Spot upright = stands.lying(placed.turned().turned(new Spot(0, 1, 0)));
        if (upright.up() < UPRIGHT) {
            return List.of();
        }
        final Spot middle = stands.within(placed.at());
        final Spot across = stands.lying(placed.turned().turned(new Spot(1, 0, 0)))
                .times(box.half().across() / EACH);
        final Spot along = stands.lying(placed.turned().turned(new Spot(0, 0, 1))).times(box.half().along() / EACH);
        Optional<In> over = Optional.empty();
        Optional<In> under = Optional.empty();
        Optional<In> inward = Optional.empty();
        for (int right = -EACH; right <= EACH; right++) {
            for (int ahead = -EACH; ahead <= EACH; ahead++) {
                final Spot at = middle.plus(across.times(right)).plus(along.times(ahead));
                for (final Lift lift : shell.sheet().over(at.across(), at.along())) {
                    final In in = new In(at, lift, lift.high() - (middle.up() - box.half().up()),
                            middle.up() + box.half().up() - (lift.high() - shell.thick()));
                    if (in.top() > least && in.foot() > least) {
                        over = over.filter(most -> most.top() >= in.top()).or(() -> Optional.of(in));
                        under = under.filter(most -> most.foot() >= in.foot()).or(() -> Optional.of(in));
                        inward = inward.filter(most -> most.lift().within() >= lift.within())
                                .or(() -> Optional.of(in));
                    }
                }
            }
        }
        return over.isEmpty() ? List.of()
                : List.of(out(over.get(), under.get(), inward.get(), middle, shell, on, stands));
    }

    /** The touch by the shortest way out: over the top, out under the underside, or back over the edge. */
    private Touch out(final In over, final In under, final In inward, final Spot middle, final Shell shell,
                      final String on, final Placed stands) {
        final Optional<Spot> edge = edgeward(inward, middle, shell);
        final double aside = edge.isPresent() ? inward.lift().within() : Double.POSITIVE_INFINITY;
        if (aside <= over.top() && aside <= under.foot()) {
            return touch(inward, edge.get(), aside, on, stands);
        }
        return over.top() <= under.foot()
                ? touch(over, over.lift().faces(), over.top() * over.lift().faces().up(), on, stands)
                : touch(under, under.lift().faces().times(-1), under.foot() * under.lift().faces().up(), on,
                        stands);
    }

    /** A touch at a spot of the shell's top, pushed a way of the shell's frame, put into the world. */
    private Touch touch(final In in, final Spot pushes, final double deep, final String on, final Placed stands) {
        final Spot at = new Spot(in.at().across(), in.lift().high(), in.at().along());
        return new Touch(stands.at().plus(stands.turned().turned(at)), stands.turned().turned(pushes), deep, on);
    }

    /**
     * Which way along the ground the shell's nearest edge is from a spot of it, one long: found by feeling how far
     * the edge is a little to each side. Where that tells nothing, the way from the spot to the box's middle;
     * and no way at all, where the shell has no edge near or the spot is the box's middle.
     */
    private Optional<Spot> edgeward(final In in, final Spot middle, final Shell shell) {
        if (Double.isInfinite(in.lift().within())) {
            return Optional.empty();
        }
        final double across = felt(in, shell, FELT, 0);
        final double along = felt(in, shell, 0, FELT);
        final Spot inwards = new Spot(across, 0, along);
        final Spot back = new Spot(middle.across() - in.at().across(), 0, middle.along() - in.at().along());
        return inwards.length() > 0.5 ? Optional.of(inwards.unit().times(-1))
                : back.length() > 1e-6 ? Optional.of(back.unit()) : Optional.empty();
    }

    /** How much further from its edge the shell is a centimetre on, the way given: nothing, where it cannot say. */
    private double felt(final In in, final Shell shell, final double across, final double along) {
        final Optional<Double> on = within(in, shell, across, along);
        final Optional<Double> back = within(in, shell, -across, -along);
        final double here = in.lift().within();
        final double span = on.isPresent() && back.isPresent() ? 2 * FELT : FELT;
        return on.isEmpty() && back.isEmpty() ? 0 : (on.orElse(here) - back.orElse(here)) / span;
    }

    /** How far from its edge the same pass of the shell is, so far off a spot of it: nothing said, off the shell. */
    private Optional<Double> within(final In in, final Shell shell, final double across, final double along) {
        return shell.sheet().over(in.at().across() + across, in.at().along() + along).stream()
                .filter(lift -> Math.abs(lift.high() - in.lift().high()) < SAME).map(Lift::within).findFirst();
    }
}
