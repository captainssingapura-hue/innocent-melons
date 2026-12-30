package melons.innocent.grounds.core.growing;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;

import java.util.Optional;

/** The ground that is a block's own, whichever kind of block it is: it alone answers for what grows there. */
public sealed interface Its extends Scalar {

    /** Whose the ground is, its own and all about it. */
    Grounds grounds();

    /** What it leaves at a spot for something to grow in, the land lying so high; nothing, where it is not its. */
    Optional<Left> left(double across, double along, double land);

    /**
     * A terrain block's: all of a square that no groundwork takes, up to but not with its far edges, which are the
     * next one's.
     *
     * @param square  the square, seen from over it
     * @param grounds whose the ground is
     */
    record Terrain(Bounds square, Grounds grounds) implements Its {

        @Override
        public Optional<Left> left(final double across, final double along, final double land) {
            final boolean in = across >= square.least().across() && across < square.most().across() && along >= square
                    .least().along() && along < square.most().along();
            return in && grounds.at(across, along, land).isEmpty() ? Optional.of(new Left(land,
                    Double.POSITIVE_INFINITY, true)) : Optional.empty();
        }
    }

    /**
     * A groundwork's: all that it takes and that no other leaves less of.
     *
     * @param name    the groundwork's name
     * @param grounds whose the ground is
     */
    record Groundwork(String name, Grounds grounds) implements Its {

        @Override
        public Optional<Left> left(final double across, final double along, final double land) {
            return grounds.at(across, along, land).filter(owned -> owned.of().equals(name)).map(Grounds.Owned::left);
        }
    }
}
