package melons.innocent.bodyshop.spec;

import java.util.List;

/**
 * A cab's roof cap from outside, by where its ribs' ends are along: each goes up from the seam it is bonded on over the
 * door to its edge, round, and over the middle, that further ahead than its ends toward the front, as the windscreen's
 * top is. In the cab's own frame, in centimetres. The seam and the middle are off the reference's side drawings.
 *
 * @param middle how high its middle is, by how far ahead that is itself
 * @param edge   how high its edges are
 * @param seam   how high its lower edges are
 * @param lead   how much further ahead its middle is
 * @param full   how full it is across
 * @param round  how far from its edge it begins to go round
 * @param front  where its first rib's ends are
 */
public record RoofLines(Flowing middle, Flowing edge, Flowing seam, Flowing lead, double full, double round,
                        double front) {

    /** How a rib is counted, out from nought at its middle: to where it begins to go round, where it has, its end. */
    public static final double TURNS = 80;
    public static final double TURNED = 100;
    public static final double ENDS = 160;

    /** That over a {@code cell}: a day cab's, or a sleeper's raised roof. */
    RoofLines(final SafetyCell cell) {
        this(cell.sleeper().isPresent()
                ? new Flowing(List.of(-131.0, -87.0, -59.0, -31.0, -9.0, 14.0, 50.0, 75.0, 97.0, 117.0, 131.4, 133.0),
                        List.of(289.0, 285.8, 281.8, 275.2, 267.6, 258.2, 237.8, 218.8, 201.6, 180.3, 159.4, 157.0))
                : new Flowing(List.of(-1.0, 15.8, 92.0, 107.0, 116.0, 122.5, 131.4, 133.0),
                        List.of(180.2, 180.4, 178.9, 177.8, 176.2, 172.8, 159.2, 156.8)),
                cell.sleeper().isPresent()
                ? new Flowing(List.of(-131.0, -86.0, -63.0, -32.0, 4.0, 43.0, 72.6, 88.0, 109.5, 118.2, 119.0),
                        List.of(259.5, 256.8, 253.2, 245.8, 232.8, 211.8, 188.1, 174.5, 173.0, 157.7, 156.3))
                : new Flowing(List.of(-1.0, 95.0, 109.5, 118.2, 119.0), List.of(174.0, 174.0, 173.0, 157.7, 156.3)),
                new Flowing(List.of(-131.0, 90.0, 97.0, 103.8, 107.9, 113.3, 118.2, 119.0),
                        List.of(167.5, 167.5, 166.2, 163.6, 160.5, 154.0, 152.0, 151.7)),
                new Flowing(List.of(60.0, 95.0, 118.2, 119.0), List.of(0.0, 7.0, 13.2, 13.4)), 2.2, 3, 118.2);
    }

    /** Where the rib at {@code along} is, {@code out} as it is counted, on the right or, less than nought, the left. */
    Place at(final double along, final double out, final CabSkins skins, final double thick) {
        final double far = Math.abs(out);
        final double high = edge.of(along);
        final Place corner = new Place(skins.out(high) + thick, high, along);
        final Place lower = new Place(skins.out(high - round) + thick, high - round, along);
        final Place place;
        if (far <= TURNS) {
            place = over(along, far / TURNS * (1 - round / corner.across()), corner);
        } else if (far < TURNED) {
            final double t = (far - TURNS) / (TURNED - TURNS);
            place = over(along, 1 - round / corner.across(), corner).times((1 - t) * (1 - t))
                    .plus(corner.times(2 * t * (1 - t))).plus(lower.times(t * t));
        } else {
            final double up = lower.up() + (far - TURNED) / (ENDS - TURNED) * (seam.of(along) - lower.up());
            place = new Place(skins.out(up) + thick, up, along);
        }
        return out < 0 ? place.mirrored() : place;
    }

    /** How a rib at {@code along} is counted where it is {@code up}, on its side. */
    double counted(final double along, final double up) {
        final double from = edge.of(along) - round;
        return TURNED + (ENDS - TURNED) * (from - up) / (from - seam.of(along));
    }

    private Place over(final double along, final double share, final Place corner) {
        final double ahead = along + lead.of(along) * (1 - share * share);
        return new Place(share * corner.across(), corner.up() + (middle.of(ahead) - corner.up())
                * (1 - Math.pow(share, full)), ahead);
    }
}
