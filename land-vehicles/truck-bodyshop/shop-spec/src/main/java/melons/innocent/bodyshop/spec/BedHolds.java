package melons.innocent.bodyshop.spec;

import java.util.List;

/**
 * What of a truck's frame a bed is held by, and the brackets it is bolted down by at the first of it.
 *
 * @param feet  the frame's brackets, that it can shift on
 * @param welds the frame's plates, that its sills are welded to
 * @param foot  its own brackets, over the frame's
 */
public record BedHolds(List<Hold> feet, List<Hold> welds, Foot foot) {

    public BedHolds {
        feet = List.copyOf(feet);
        welds = List.copyOf(welds);
        if (feet.isEmpty() || welds.isEmpty()) {
            throw new IllegalArgumentException("a bed is bolted down in front and welded behind");
        }
    }

    /**
     * One place that the frame holds it.
     *
     * @param name  what the frame's part there is called
     * @param up    how high its top is over the rails
     * @param along where it is along the bed
     */
    public record Hold(String name, double up, double along) {
    }

    /**
     * A bracket on a sill's side: a plate, a ledge out from its foot with a hole in it, and a rib over each end of
     * that.
     *
     * @param low   how high its ledge's underside is over the rails
     * @param top   how high its plate reaches
     * @param wide  how wide it is along the sill
     * @param reach how far out from that its ledge goes
     * @param bolt  how far out the hole is
     * @param round how far round the bolt is
     */
    public record Foot(double low, double top, double wide, double reach, double bolt, double round) {
    }

    /** What the foot numbered {@code k}, from nought, is called. */
    public String foot(final int k) {
        return "bed foot " + (k + 1);
    }
}
