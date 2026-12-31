package melons.innocent.core.vehicles;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import melons.innocent.core.motion.Spot;

/**
 * A wing, half a tail or a fin, straight from its root to its tip, in metres and radians, from the aircraft's own
 * nought.
 *
 * @param root    where a quarter of its depth is, from its front edge, at its root
 * @param tip     and at its tip
 * @param deep    how deep it is at its root
 * @param tapers  and at its tip
 * @param set     how much higher its front edge is than its hind one, the aircraft level
 * @param section what it is seen cut across
 * @param both    whether there is another like it on the other side
 * @param behind  whether it flies in what the wings push down
 * @param hinges  what is hinged to it
 * @param turns   how far the whole of it can be turned either way, slowly, for the aircraft to be in balance; nought,
 * it
 *                is fixed
 * @param spoils  the plates on it that are opened to lift less, if it has any
 * @param bends   how it bends as it bears, if it is seen to
 */
public record Wing(Spot root, Spot tip, double deep, double tapers, double set, Section section, boolean both,
                   boolean behind, List<Hinge> hinges, double turns, Optional<Spoilers> spoils,
                   Optional<Bends> bends) {

    /** One that is fixed. */
    public Wing(final Spot root, final Spot tip, final double deep, final double tapers, final double set,
                final Section section, final boolean both, final boolean behind, final List<Hinge> hinges) {
        this(root, tip, deep, tapers, set, section, both, behind, hinges, 0);
    }

    /** One with nothing on it to spoil its lift. */
    public Wing(final Spot root, final Spot tip, final double deep, final double tapers, final double set,
                final Section section, final boolean both, final boolean behind, final List<Hinge> hinges,
                final double turns) {
        this(root, tip, deep, tapers, set, section, both, behind, hinges, turns, Optional.empty(), Optional.empty());
    }

    /** The same with these on it. */
    public Wing spoiled(final Spoilers by) {
        return new Wing(root, tip, deep, tapers, set, section, both, behind, hinges, turns, Optional.of(by), bends);
    }

    /** The same, seen to bend so. */
    public Wing bending(final Bends by) {
        return new Wing(root, tip, deep, tapers, set, section, both, behind, hinges, turns, spoils, Optional.of(by));
    }

    public Wing {
        hinges = List.copyOf(hinges);
        if (!(deep > 0 && tapers > 0 && tip.minus(root).length() > 0)) {
            throw new IllegalArgumentException("a wing has some length and depth: " + root + " to " + tip + ", "
                    + deep);
        }
    }

    /** Where a quarter of its depth is, so much of the way from its root to its tip. */
    public Spot at(final double share) {
        return root.plus(tip.minus(root).times(share));
    }

    /** How deep it is there. */
    public double deep(final double share) {
        return deep + (tapers - deep) * share;
    }

    /** Which way its edge points, one long. */
    public Spot ahead() {
        return new Spot(0, Math.sin(set), Math.cos(set));
    }

    /** Which way it lifts, one long: up, or a fin to the right. */
    public Spot faces() {
        final Spot square = ahead().cross(tip.minus(root)).unit();
        return square.up() + square.across() < 0 ? square.times(-1) : square;
    }

    /** {@code right}, which is of this one, as it is on the {@code side} said: less one, of the one on the left. */
    public Spot sided(final Spot right, final int side) {
        return new Spot(side * right.across(), right.up(), right.along());
    }

    /** All that is hinged to it, and to the one like it on the other side: where it bends, a piece on each length. */
    public List<Hung> hung() {
        return sides().flatMap(side -> Stream.concat(hinges.stream().flatMap(hinge -> cut(hinge).map(
                one -> hung(one, 1 - one.deep(), side))), spoils.stream().flatMap(one -> cut(one.hinge()).map(
                        piece -> hung(piece, one.starts(), side))))).toList();
    }

    /** The lengths it bends in, from the innermost, and those of the one like it on the other side; none, if stiff. */
    public List<Bent> bent() {
        return sides().flatMap(side -> bends.stream().flatMap(one -> IntStream.range(0, one.lengths()).mapToObj(
                k -> new Bent(side, k, sided(at(one.starts(k)), side))))).toList();
    }

    private Stream<Integer> sides() {
        return both ? Stream.of(1, -1) : Stream.of(1);
    }

    /** It as it lies on each length of a wing that bends. */
    private Stream<Hinge> cut(final Hinge all) {
        final List<Double> ends = Stream.concat(Stream.of(all.from(), all.to()), bends.stream().flatMap(
                one -> IntStream.range(0, one.lengths()).mapToObj(one::starts)).filter(at -> at > all.from() && at < all
                        .to())).sorted().toList();
        return IntStream.range(1, ends.size()).mapToObj(k -> new Hinge(all.by(), ends.get(k - 1), ends.get(k), all
                .deep(), all.more(), all.less()));
    }

    /** It hinged so far back on it, along the line there, swept as that is. */
    private Hung hung(final Hinge hinge, final double back, final int side) {
        final Spot in = sided(back(hinge.from(), back), side);
        final Spot out = sided(back(hinge.to(), back), side);
        final Spot line = out.minus(in).unit();
        return new Hung(hinge, side, bends.map(one -> one.on(hinge.from())).orElse(-1), in.plus(out).times(0.5),
                line.times(Math.signum(line.dot(ahead().cross(sided( faces(), side))))));
    }

    /** Where it is so far out, and so much of its depth back from its front edge. */
    private Spot back(final double out, final double back) {
        return at(out).minus(ahead().times((back - 0.25) * deep(out)));
    }

    /** How far it is from its root to its tip, square to the way it goes: swept back it is longer, and no wider. */
    public double span() {
        final Spot line = tip.minus(root);
        return line.minus(ahead().times(line.dot(ahead()))).length();
    }

    /** How far it is swept, as the share of its own length that it is wide: one, not at all. */
    public double swept() {
        return span() / tip.minus(root).length();
    }

    /** How large it is, this one alone. */
    public double area() {
        return span() * (deep + tapers) / 2;
    }

    /** How long it is for its depth, as the air has it: with its like, or standing on what it grows out of. */
    public double slender() {
        return (both ? 2 : 1.6) * span() * span() / area();
    }
}
