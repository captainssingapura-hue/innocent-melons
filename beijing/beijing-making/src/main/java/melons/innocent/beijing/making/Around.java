package melons.innocent.beijing.making;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Pose;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

/**
 * What is round a roundabout over the ring: what it is made of and what comes to it, what goes on under it, other roads
 * said to be round it, and the roads those leave and join; each as far as it is near.
 *
 * @param rounded it
 */
record Around(Rounded rounded) implements Scalar {

    /** How far round it roads are, in centimetres. */
    private static final double ROUND = 45_000;
    private static final double EVERY = 500;

    /** Them, by name, in {@code with}, which has it in place. */
    Set<String> wanted(final Network with) {
        final Set<String> wanted = new TreeSet<>(rounded.under());
        rounded.over().bridges().forEach(bridge -> wanted.add(bridge.name()));
        rounded.comes().forEach(come -> wanted.add(come.piece()));
        wanted.addAll(rounded.also());
        List.copyOf(wanted).stream().map(road -> with.road(road).orElseThrow()).flatMap(road -> Stream.of(road.start(),
                road.finish())).filter(End.Gate.class::isInstance).map(End.Gate.class::cast).forEach(gate -> with.fork(
                        gate.piece()).ifPresent(fork -> wanted.add(fork.road())));
        return wanted;
    }

    /** From where to where along {@code line} it is near, about where it is nearest; nothing much, if it is not. */
    double[] near(final Alignment line) {
        final Pose middle = rounded.over().middle();
        final double length = line.road().length();
        double best = 0;
        for (double s = 0; s <= length; s += EVERY) {
            best = far(line, s, middle) < far(line, best, middle) ? s : best;
        }
        double from = best;
        double to = best;
        while (from > 0 && far(line, from, middle) < ROUND) {
            from = Math.max(0, from - EVERY);
        }
        while (to < length && far(line, to, middle) < ROUND) {
            to = Math.min(length, to + EVERY);
        }
        return new double[] {from, to};
    }

    /** Whether a part of a road is long enough to be round it: what only begins or ends far off is not. */
    boolean some(final double[] part) {
        return part[1] - part[0] > EVERY;
    }

    private double far(final Alignment line, final double s, final Pose middle) {
        return Math.hypot(line.at(s).x() - middle.x(), line.at(s).z() - middle.z());
    }
}
