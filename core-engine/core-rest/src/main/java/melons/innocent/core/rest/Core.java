package melons.innocent.core.rest;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.step.Explanation;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Set;
import java.util.TreeSet;

/**
 * The core: what works out a tick. It holds no state of any world. It is the rules a world goes by, the engine
 * that steps what nothing drives and the figures the check is made with, the same at every tick; and handed a
 * world's state and what is asked of it, it gives the state a tick on and what happened ({@link #ticked}). The same
 * state and the same things asked give the same state after, every time: nothing is read but what is handed, and
 * the tick is the state's own.
 *
 * @param loose     the engine that steps whatever nothing drives
 * @param touching  how near counts as touching
 * @param reckoning the check of a thing's forces
 * @param <E>       that engine's explanation of what it worked out
 */
public record Core<E extends Explanation<Rigid>>(Simulator<E> loose, Touching touching, Reckoning reckoning) {

    /** How much further than its reach a thing is taken to be near, so the first round never misses; cm. */
    private static final double SLACK = 2;

    /** A core on the Earth, whatever nothing drives stepped by {@code loose}. */
    public Core(final Simulator<E> loose) {
        this(loose, new Touching(), new Reckoning());
    }

    /**
     * The state a tick on from {@code before}, what is {@code asked} done first: the tick taken is the one
     * {@code before} says is next, and what happened in it is given back stamped with it.
     */
    public Next ticked(final State before, final Asked asked) {
        return new Working<>(this, before).ticked(asked);
    }

    /**
     * What something that is not a thing of the world met, going from {@code from} to {@code to} as a box, while
     * the world went from {@code before} to {@code after}: one collision to each thing it met, each thing where
     * it was at the same moment of the tick and going as it goes. It is how a walker, which another engine steps,
     * finds what stood in its path.
     */
    public List<Collision> met(final State before, final State after, final String name, final Box box,
                               final Placed from, final Placed to) {
        return met(before, after, name, box, from, to, after.things().keySet());
    }

    /** The same, of the things called {@code among} alone: those a first, coarser round found near. */
    public List<Collision> met(final State before, final State after, final String name, final Box box,
                               final Placed from, final Placed to, final Set<String> among) {
        final Map<String, Blocker> blockers = new TreeMap<>();
        for (final String with : among) {
            final Placed stands = after.placed(with).orElseThrow();
            blockers.put(with, new Blocker(after.things().get(with).shape(), before.placed(with).orElse(stands),
                    stands, after.moved(with).velocity()));
        }
        return new InThePath(touching).of(name, box, from, to, blockers);
    }

    /**
     * The first round, coarse and quick: which things anything within {@code reach} of the straight way from
     * {@code from} to {@code to} could meet. Each thing is asked only whether that is near it, so most are let
     * go at once; it may name a thing that is then not met, and never leaves out one that is.
     */
    public Set<String> near(final State before, final State after, final double reach, final Spot from,
                            final Spot to) {
        final Set<String> near = new TreeSet<>();
        final Spot middle = from.plus(to.minus(from).times(0.5));
        final double round = reach + to.minus(from).length() / 2 + SLACK;
        after.things().forEach((with, rigid) -> {
            final Placed stands = after.placed(with).orElseThrow();
            final double gone = before.placed(with).map(was -> stands.at().minus(was.at()).length()).orElse(0.0);
            if (rigid.shape().near(stands.within(middle), round + gone)) {
                near.add(with);
            }
        });
        return near;
    }
}
