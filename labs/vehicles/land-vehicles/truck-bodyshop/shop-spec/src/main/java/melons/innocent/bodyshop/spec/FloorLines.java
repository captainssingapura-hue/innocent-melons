package melons.innocent.bodyshop.spec;

import java.util.List;

/**
 * Where what the floor lies on runs, in centimetres; all estimated, round an engine set low enough that only its back
 * end comes in under the hoop.
 *
 * @param rail   how far out the floor rails are, just outside the truck's own
 * @param front  how far ahead they end
 * @param across how far along each crossmember is, the back one first
 * @param foot   how far along the beams at the feet are
 * @param hoop   how far along the engine's hoop is
 * @param over   how high the middle of its top is
 * @param strut  how far out the struts over it are, and how far along
 * @param mount  how far along the floor rails stand on the cab's front mounts
 */
public record FloorLines(double rail, double front, List<Double> across, double foot, double hoop, double over,
                         Strut strut, double mount) {

    /**
     * Where a strut is.
     *
     * @param out   how far out
     * @param along how far along
     */
    public record Strut(double out, double along) {
    }

    public FloorLines {
        across = List.copyOf(across);
    }

    /** The day cab's. */
    FloorLines() {
        this(56.5, 153, List.of(4.0, 15.0, 62.0, 108.0), 146, 149, 66, new Strut(30, 149.5), 146.6);
    }
}
