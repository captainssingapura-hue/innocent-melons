package melons.innocent.frame.spec;

import com.example.fxsuite.taxonomy.Leaf;

import java.util.List;

/**
 * A crossmember: a closed section run across from one rail to the other, level by the rails, halfway up them, and lower
 * between if it dips, or higher if it arches. In centimetres.
 *
 * @param name  what it is called
 * @param kind  what kind of part it is
 * @param along where its middle is along the frame, ahead of the front axle; behind it less than nought
 * @param wide  how wide it is, along the frame
 * @param high  how high it is
 * @param round how round its corners are outside; half as much as it is high, and it is a tube
 * @param dip   how far it dips between the rails; less than nought, and it arches as far
 * @param slope over how long it comes down, each side
 * @param level how much of it is level by each rail
 * @param holes the holes through its top and its bottom, seen from above: each so far along to the right of the middle,
 *              and so far up ahead of its own
 * @param met   how it meets the rails
 */
public record Crossmember(String name, Leaf<?> kind, double along, double wide, double high, double round, double dip,
                          double slope, double level, List<Hole> holes, Met met) {

    /** How much of one is level by each rail unless it is said. */
    private static final double LEVEL = 4;

    /** How a crossmember meets the rails. */
    public enum Met {
        /** Cut to fit against each rail's inner side, and welded round. */
        WELDED,
        /** Run through both sides of each rail, and welded round at both. */
        THROUGH,
        /** A plate at each end bolted to the rail's inner side. */
        BOLTED
    }

    public Crossmember {
        holes = List.copyOf(holes);
        if (round <= 0 || 2 * round > high || high > wide || dip != 0 && slope <= 0) {
            throw new IllegalArgumentException(name + ": a closed section at least as wide as it is high");
        }
    }

    /** One level by each rail for no longer than most. */
    public Crossmember(final String name, final Leaf<?> kind, final double along, final double wide, final double high,
                       final double round, final double dip, final double slope, final List<Hole> holes,
                       final Met met) {
        this(name, kind, along, wide, high, round, dip, slope, LEVEL, holes, met);
    }

    /** A straight one, with no holes. */
    public Crossmember(final String name, final Leaf<?> kind, final double along, final double wide, final double high,
                       final double round, final Met met) {
        this(name, kind, along, wide, high, round, 0, 0, List.of(), met);
    }

    /** The hole a rail has where it goes through. */
    public Hole through() {
        return new Hole(along, 0, wide, high);
    }
}
