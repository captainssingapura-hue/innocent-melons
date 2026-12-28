package melons.innocent.frame.truck.spec;

import melons.innocent.frame.existences.FrameParts;

import java.util.ArrayList;
import java.util.List;

/**
 * Where the crossmembers of a truck's frame are that are bolted by plates over and under them: one behind the gearbox;
 * one ahead of each rear axle; as many between, and behind the last, as leave none too far from the next.
 *
 * @param axles where its rear axles are along it, the first first
 * @param back  where its rails end
 */
record TruckCrossmembers(List<Double> axles, double back) {

    private static final double GEARBOX = -320;
    /** How far over the rails' middle those are that a propeller shaft runs under, and how high. */
    private static final double RAISED = 3.5;
    private static final double SHALLOW = 12;
    /** How high the others are, and how wide all of them. */
    private static final double DEEP = 19;
    private static final double WIDE = 13;
    /** How far ahead of each rear axle the one that its springs' hangers are bolted by is. */
    private static final double HANGERS = 60.1;
    /** The least one is ahead of the next, or it is left out; and the most any is from the next. */
    private static final double CLOSE = 60;
    private static final double FAR = 150;
    private static final GussetSize SMALL = new GussetSize(23.3, 13, 19.7, 2, 3.7);
    private static final GussetSize LARGE = new GussetSize(33.5, 13, 23.2, 3, 2.5);

    /** They, from the front. */
    List<GussetedCrossmember> all() {
        final double hangers = axles.getFirst() + HANGERS;
        final List<GussetedCrossmember> all = new ArrayList<>();
        if (GEARBOX - hangers >= CLOSE) {
            all.add(new GussetedCrossmember(TruckFrame.BEHIND_GEARBOX, new FrameParts.GearboxCrossmember(), GEARBOX,
                    RAISED, WIDE, SHALLOW, SMALL));
            between(GEARBOX, hangers).stream().skip(1).forEach(along -> all.add(new GussetedCrossmember(
                    TruckFrame.MIDDLE + all.size(), new FrameParts.MiddleCrossmember(), along, RAISED, WIDE, SHALLOW,
                    SMALL)));
        }
        all.add(new GussetedCrossmember("first axle crossmember", new FrameParts.AxleCrossmember(), hangers, RAISED,
                WIDE, SHALLOW, SMALL));
        if (axles.size() > 1) {
            all.add(new GussetedCrossmember("second axle crossmember", new FrameParts.AxleCrossmember(),
                    axles.getLast() + HANGERS, 0, WIDE, DEEP, LARGE));
        }
        final double clear = axles.getLast() - TruckTail.LEAST;
        if (clear - back >= CLOSE) {
            final List<Double> behind = between(clear, back);
            for (int k = 0; k < behind.size(); k++) {
                all.add(new GussetedCrossmember("overhang crossmember " + (k + 1), new FrameParts.MiddleCrossmember(),
                        behind.get(k), 0, WIDE, DEEP, LARGE));
            }
        }
        return all;
    }

    /** As many as leave none too far from the next, evenly from the one at {@code from}, that too, to {@code to}. */
    private List<Double> between(final double from, final double to) {
        final int gaps = (int) Math.ceil((from - to) / FAR);
        final List<Double> all = new ArrayList<>();
        for (int k = 0; k < gaps; k++) {
            all.add(from + (to - from) * k / gaps);
        }
        return all;
    }
}
