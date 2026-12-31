package melons.innocent.core.onboard;

import java.util.List;

/**
 * The places an aeroplane's flaps are let down to, one after another: far enough down for how it is flown, and up again
 * only once it is well past needing them there, so that they do not go to and fro.
 *
 * @param stops how far down each is, from the first; none, where they stand anywhere
 */
record Stages(List<Double> stops) {

    /** How much less than the one before is enough, they are to be down before they are brought up to it. */
    private static final double PAST = 0.04;

    /** How far down they are let, told {@code told}, as fast as it goes bearing so far and no more; {@code was} last.
     * */
    double borne(final double told, final double bears, final double was) {
        final double most = was <= told && was < bears + PAST ? Math.max(was, bears) : bears;
        return told <= most ? told : stops.stream().filter(stop -> stop <= most).reduce(0.0, Math::max);
    }

    /** How far they are to be down, {@code wanted} so far, and having been told {@code was}. */
    double down(final double wanted, final double was) {
        if (stops.isEmpty() || wanted <= 0) {
            return wanted;
        }
        final double before = stops.stream().filter(stop -> stop < was).reduce(0.0, Math::max);
        return stops.contains(was) && wanted <= was && wanted > before - PAST ? was : stops.stream().filter(stop -> stop
                >= wanted).findFirst().orElse(1.0);
    }
}
