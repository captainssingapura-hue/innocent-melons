package melons.innocent.grounds.works;

import melons.innocent.core.attributes.Existence;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Path;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Standable;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;

import java.util.List;
import java.util.Optional;

/**
 * What stands on the land and is no building, all of one kind: a street lamp, say. Each is set on the land itself
 * where it is said to stand, its foot at the level it is said to stand at, with no groundwork, no skeleton and nothing
 * let in it; what it is made of and how it is drawn and met is its kind's, as anything's is.
 *
 * @param kind     the kind they all are, where there are any
 * @param standing each, and where it stands
 */
public record Furniture(Optional<Standable> kind, List<Standing> standing) {

    /**
     * One of them: the thing, what it is said to be, and where its foot is, across, along and how high, in
     * centimetres in the land's frame.
     */
    public record Standing(Existence thing, String said, double across, double along, double foot) {

        /** Its name in the scene. */
        public String name() {
            return thing.id().address();
        }
    }

    public Furniture {
        standing = List.copyOf(standing);
        if (kind.isEmpty() && !standing.isEmpty()) {
            throw new IllegalArgumentException("what stands is of some kind");
        }
    }

    /** None. */
    public Furniture() {
        this(Optional.empty(), List.of());
    }

    /** Each of {@code standing}, all of {@code kind}. */
    public Furniture(final Standable kind, final List<Standing> standing) {
        this(Optional.of(kind), standing);
    }

    /** Their stand, where there are any: their kind's existences, made into what is drawn and met. */
    Optional<Stand> stand() {
        if (standing.isEmpty()) {
            return Optional.empty();
        }
        return kind.map(of -> new Stand(of, new Matrix(new Tower(), standing.stream().map(one -> new Matrix.Stood(
                one.thing(), "furniture", one.said(), one.across(), one.along())).toList())));
    }

    /** {@code changes} with each of them, as {@code stand} has it, set on the land where it stands. */
    Changes into(final Changes changes, final Stand stand) {
        Changes now = changes;
        for (final Matrix.Stood one : stand.matrix().stood()) {
            final Standing at = standing.stream().filter(it -> it.thing().equals(one.existence())).findFirst()
                    .orElseThrow();
            now = now.set(at.name(), stand.umbrella(one), new Path(Stacked.LAND), new Frame(new Spot(at.across(),
                    at.foot(), at.along())));
        }
        return now;
    }
}
