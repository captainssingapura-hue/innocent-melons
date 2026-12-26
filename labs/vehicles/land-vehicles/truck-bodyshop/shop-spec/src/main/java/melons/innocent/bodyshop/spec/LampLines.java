package melons.innocent.bodyshop.spec;

import java.util.List;

/**
 * The right headlamp, let into a bonnet's wing: its outline as it is seen from the side, along and up in the truck's
 * frame, which is off the reference's side drawing; what is in it, chosen: a beam for the road near by and, further in,
 * one for far off, and along its lower edge an amber lamp for turning, that is seen from ahead and from the side.
 *
 * @param outline its outline's corners, and those of the wing's opening
 * @param cup     how it is let in
 * @param near    the beam for near by
 * @param far     the one for far off
 * @param turn    the outline of the amber lamp
 */
public record LampLines(Traced outline, LampCup cup, Beam near, Beam far, Traced turn) {

    /**
     * What throws light straight ahead.
     *
     * @param along where the middle of it is, seen from the side
     * @param up    and how high
     * @param round how far round it is
     * @param size  how long
     * @param in    how far under the panel its middle is
     */
    public record Beam(double along, double up, double round, double size, double in) {
    }

    /** The day cab's. */
    LampLines() {
        this(new Traced(List.of(115.9, 109.4, 99.0, 85.5, 69.4, 74.9, 80.9, 95.5),
                        List.of(95.8, 112.0, 121.4, 128.1, 131.0, 121.4, 111.0, 100.8)),
                new LampCup(1.5, 0.3, 1.5, 1.2, 0.25, 0.35, 3.5), new Beam(93, 114, 3.6, 3.2, 4.2),
                new Beam(104, 109.7, 3.2, 3, 3.8),
                new Traced(List.of(84.5, 97.0, 109.0, 108.0, 98.0, 86.5),
                        List.of(112.0, 104.0, 100.6, 103.4, 106.8, 114.2)));
    }
}
